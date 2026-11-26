/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.importer.dxf;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Test;

/**
 * PRE-G9B-MAINT-A-DXF0-RC-M: the pure model types of {@code cedg-reference-store/v1}
 * (identifier section 6 and RC-16, export preference section 5.2 item 7, resource policy
 * section 5.3 and RC-23, snapshot and lookup by identifier sections 5.2 item 9 and 6), over
 * real admitted import records.
 */
final class PreG9BMaintADxf0RcModelTest {

	private static final Pattern WRITTEN_ID = Pattern.compile("[0-9a-f]{32}");
	private static final String ID_A = "0123456789abcdef0123456789abcdef";
	private static final String ID_B = "fedcba9876543210fedcba9876543210";

	/** A source that returns the given byte patterns in turn, one per draw. */
	private static final class ScriptedRandom extends SecureRandom {
		private static final long serialVersionUID = 1L;
		private final byte[][] draws;
		private int next;

		ScriptedRandom(byte[]... draws) {
			this.draws = draws;
		}

		@Override
		public void nextBytes(byte[] bytes) {
			System.arraycopy(draws[next++], 0, bytes, 0, bytes.length);
		}
	}

	private static byte[] filled(int value) {
		byte[] bytes = new byte[DxfReferenceId.RANDOM_BYTES];
		Arrays.fill(bytes, (byte) value);
		return bytes;
	}

	private static List<DxfSplineReference> admittedRecords() {
		DxfImportReport report = DxfSplineReader.read(
				DxfTestFiles.file(4, DxfTestFiles.quarter(), DxfTestFiles.cubic()), "plan.dxf",
				DxfAffineTransform.IDENTITY, "mm", DxfImportLimits.DEFAULT);
		assertNull(report.fileCause());
		assertEquals(2, report.records().size());
		return report.records();
	}

	private static DxfReferenceId id(String hex) {
		DxfReferenceId id = DxfReferenceId.parse(hex);
		assertNotNull(id, hex);
		return id;
	}

	@Test
	void identifierWrittenFormIsStrict() {
		DxfReferenceId id = id(ID_A);
		assertEquals(ID_A, id.hex());
		assertEquals(ID_A, id.toString());
		assertEquals(id, DxfReferenceId.parse(new StringBuilder(ID_A)));
		assertEquals(id.hashCode(), id(ID_A).hashCode());
		assertNotEquals(id, id(ID_B));
		for (String illegible : new String[] {"", ID_A.substring(1), ID_A + "0",
			ID_A.toUpperCase(Locale.ROOT), "0123456789abcdeg0123456789abcdef",
			" 123456789abcdef0123456789abcdef", "0123456789abcdef-123456789abcdef"}) {
			assertNull(DxfReferenceId.parse(illegible), illegible);
		}
		assertThrows(NullPointerException.class, () -> DxfReferenceId.parse(null));
	}

	@Test
	void mintedIdentifiersAreRandomAndDistinct() {
		SecureRandom random = new SecureRandom();
		Set<DxfReferenceId> minted = new HashSet<>();
		for (int i = 0; i < 1000; i++) {
			DxfReferenceId id = DxfReferenceId.mint(random, minted::contains);
			assertTrue(WRITTEN_ID.matcher(id.hex()).matches(), id.hex());
			assertEquals(id, DxfReferenceId.parse(id.hex()));
			assertTrue(minted.add(id));
		}
	}

	@Test
	void mintingRedrawsOnCollision() {
		DxfReferenceId taken = id("11111111111111111111111111111111");
		ScriptedRandom random = new ScriptedRandom(filled(0x11), filled(0x11), filled(0xA5));
		DxfReferenceId id = DxfReferenceId.mint(random, taken::equals);
		assertEquals("a5a5a5a5a5a5a5a5a5a5a5a5a5a5a5a5", id.hex());
		assertEquals(3, random.next);
		DxfReferenceId zero = DxfReferenceId.mint(new ScriptedRandom(filled(0)), any -> false);
		assertEquals("00000000000000000000000000000000", zero.hex());
	}

	@Test
	void sameFileImportedTwiceGivesDifferentIdentifiers() {
		SecureRandom random = new SecureRandom();
		List<DxfStoredReference> stored = new ArrayList<>();
		for (int i = 0; i < 2; i++) {
			for (DxfSplineReference record : admittedRecords()) {
				DxfReferenceId id = DxfReferenceId.mint(random, candidate -> stored.stream()
						.anyMatch(existing -> existing.id().equals(candidate)));
				stored.add(DxfStoredReference.admitted(id, record));
			}
		}
		DxfReferenceStoreSnapshot snapshot = DxfReferenceStoreSnapshot.of(stored);
		assertEquals(4, snapshot.size());
		assertEquals(stored.get(0).reference().dataDigest(),
				stored.get(2).reference().dataDigest());
		assertNotEquals(stored.get(0).id(), stored.get(2).id());
	}

	@Test
	void exportPreferenceTokensAndDefault() {
		assertArrayEquals(new String[] {"AUTO", "INCLUDE", "EXCLUDE"},
				Arrays.stream(DxfReferenceExportPreference.values()).map(Enum::name)
						.toArray(String[]::new));
		assertSame(DxfReferenceExportPreference.AUTO, DxfReferenceExportPreference.DEFAULT);
	}

	@Test
	void initialPolicyIsTheAdoptedProvisionalBudget() {
		DxfReferenceStorePolicy initial = DxfReferenceStorePolicy.INITIAL;
		assertEquals(10_000, initial.maxReferences());
		assertEquals(DxfImportLimits.SPLINE_ENTITIES_MAX, initial.maxReferences());
		assertEquals(1_500_000L, initial.maxValues());
		assertEquals(17L * 1_500_000L + 1024L * 10_000L, initial.maxEntryBytes());
		assertEquals(35_740_000L, initial.maxEntryBytes());
		assertEquals("cedg.references.store.budget", DxfReferenceStorePolicy.CONFIGURATION_KEY);
		assertEquals(initial, DxfReferenceStorePolicy.of(10_000, 1_500_000L));
		assertEquals(initial.hashCode(), DxfReferenceStorePolicy.of(10_000, 1_500_000L)
				.hashCode());
		assertEquals("maxReferences=10000 maxValues=1500000 maxEntryBytes=35740000",
				initial.toString());
	}

	@Test
	void readerSafetyBoundsFollowTheContract() {
		assertEquals(1032, DxfReferenceStorePolicy.MAX_KNOTS_PER_REFERENCE);
		assertEquals(17 * 1032 - 1, DxfReferenceStorePolicy.NUMERIC_LIST_MAX_BYTES);
		assertEquals(1024, DxfReferenceStorePolicy.STRING_MAX_BYTES);
		assertEquals(1024, DxfReferenceStorePolicy.DIAGNOSTIC_CODES_MAX_BYTES);
		assertEquals(1072, DxfReferenceStorePolicy.UNRECOGNIZED_CODES_MAX_COUNT);
		assertEquals(5360, DxfReferenceStorePolicy.UNRECOGNIZED_CODES_MAX_BYTES);
		assertEquals(64, DxfReferenceStorePolicy.OTHER_ATTRIBUTE_MAX_BYTES);
		assertEquals(17, DxfReferenceStorePolicy.BYTES_PER_VALUE);
		assertEquals(1024, DxfReferenceStorePolicy.ALLOWANCE_BYTES_PER_REFERENCE);
		// section 5.2 item 12: K + (4 + e) c + 7 + g at K = 1032, c = 1024, e = 1, g = 3
		assertEquals(1032 + 5 * 1024 + 7 + 3, DxfReferenceStorePolicy.MAX_VALUES_PER_REFERENCE);
		assertEquals(6162, DxfReferenceStorePolicy.MAX_VALUES_PER_REFERENCE);
	}

	@Test
	void budgetIsConfigurableFiniteAndInclusive() {
		DxfReferenceStorePolicy raised = DxfReferenceStorePolicy.of(20_000, 2_000_000L);
		assertEquals(17L * 2_000_000L + 1024L * 20_000L, raised.maxEntryBytes());
		assertNotEquals(DxfReferenceStorePolicy.INITIAL, raised);
		DxfReferenceStorePolicy small = DxfReferenceStorePolicy.of(1, 1);
		assertEquals(17 + 1024, small.maxEntryBytes());
		for (DxfReferenceStorePolicy policy : new DxfReferenceStorePolicy[] {
			DxfReferenceStorePolicy.INITIAL, raised, small}) {
			assertTrue(policy.admitsReferences(0));
			assertTrue(policy.admitsReferences(policy.maxReferences()));
			assertFalse(policy.admitsReferences(policy.maxReferences() + 1L));
			assertFalse(policy.admitsReferences(-1));
			assertTrue(policy.admitsValues(policy.maxValues()));
			assertFalse(policy.admitsValues(policy.maxValues() + 1));
			assertFalse(policy.admitsValues(-1));
			assertTrue(policy.admitsEntryBytes(policy.maxEntryBytes()));
			assertFalse(policy.admitsEntryBytes(policy.maxEntryBytes() + 1));
			assertFalse(policy.admitsEntryBytes(-1));
		}
		long largest = (Long.MAX_VALUE - 1024L * Integer.MAX_VALUE - 1) / 17;
		DxfReferenceStorePolicy huge = DxfReferenceStorePolicy.of(Integer.MAX_VALUE, largest);
		assertTrue(huge.maxEntryBytes() < Long.MAX_VALUE);
		assertFalse(huge.admitsEntryBytes(huge.maxEntryBytes() + 1));
		assertThrows(IllegalArgumentException.class, () -> DxfReferenceStorePolicy.of(0, 1));
		assertThrows(IllegalArgumentException.class, () -> DxfReferenceStorePolicy.of(1, 0));
		assertThrows(IllegalArgumentException.class, () -> DxfReferenceStorePolicy.of(-1, 1));
		assertThrows(IllegalArgumentException.class,
				() -> DxfReferenceStorePolicy.of(1, Long.MAX_VALUE));
		assertThrows(IllegalArgumentException.class,
				() -> DxfReferenceStorePolicy.of(Integer.MAX_VALUE, largest + 1));
	}

	@Test
	void storedReferenceKeepsTheImportRecordAndMutatesByCopy() {
		DxfSplineReference record = admittedRecords().get(0);
		DxfStoredReference admitted = DxfStoredReference.admitted(id(ID_A), record);
		assertSame(record, admitted.reference());
		assertEquals(id(ID_A), admitted.id());
		assertNull(admitted.name());
		assertTrue(admitted.visible());
		assertSame(DxfReferenceExportPreference.AUTO, admitted.exportPreference());

		DxfStoredReference renamed = admitted.withName("South profile");
		DxfStoredReference hidden = renamed.withVisible(false);
		DxfStoredReference excluded = hidden
				.withExportPreference(DxfReferenceExportPreference.EXCLUDE);
		assertNull(admitted.name());
		assertTrue(renamed.visible());
		assertEquals("South profile", excluded.name());
		assertFalse(excluded.visible());
		assertSame(DxfReferenceExportPreference.EXCLUDE, excluded.exportPreference());
		assertSame(DxfReferenceExportPreference.AUTO, hidden.exportPreference());
		assertNull(excluded.withName(null).name());
		for (DxfStoredReference copy : List.of(renamed, hidden, excluded)) {
			assertSame(record, copy.reference());
			assertEquals(admitted.id(), copy.id());
		}

		DxfStoredReference read = DxfStoredReference.of(id(ID_B), record, "n", false,
				DxfReferenceExportPreference.INCLUDE);
		assertEquals("n", read.name());
		assertFalse(read.visible());
		assertSame(DxfReferenceExportPreference.INCLUDE, read.exportPreference());
		assertThrows(NullPointerException.class, () -> DxfStoredReference.admitted(null, record));
		assertThrows(NullPointerException.class,
				() -> DxfStoredReference.admitted(id(ID_A), null));
		assertThrows(NullPointerException.class, () -> admitted.withExportPreference(null));
	}

	@Test
	void storedReferenceExposesTheDataTheExportNeeds() {
		DxfSplineReference record = admittedRecords().get(0);
		DxfSplineReference exposed = DxfStoredReference.admitted(id(ID_A), record).reference();
		assertSame(record.sourceData(), exposed.sourceData());
		assertSame(record.data(), exposed.data());
		assertSame(record.transform(), exposed.transform());
		assertSame(record.file(), exposed.file());
		assertEquals(record.dataDigest(), exposed.dataDigest());
		assertEquals(record.sourceDigest(), exposed.sourceDigest());
		assertEquals(Double.doubleToRawLongBits(record.planeZ()),
				Double.doubleToRawLongBits(exposed.planeZ()));
	}

	@Test
	void snapshotKeepsListOrderAndFindsByIdentifier() {
		List<DxfSplineReference> records = admittedRecords();
		DxfStoredReference first = DxfStoredReference.admitted(id(ID_B), records.get(0));
		DxfStoredReference second = DxfStoredReference.admitted(id(ID_A), records.get(1));
		List<DxfStoredReference> source = new ArrayList<>(List.of(first, second));
		DxfReferenceStoreSnapshot snapshot = DxfReferenceStoreSnapshot.of(source);
		source.clear();
		assertEquals(2, snapshot.size());
		assertFalse(snapshot.isEmpty());
		assertEquals(List.of(first, second), snapshot.references());
		assertSame(first, snapshot.find(id(ID_B)));
		assertSame(second, snapshot.find(id(ID_A)));
		assertNull(snapshot.find(id("00000000000000000000000000000000")));
		assertThrows(UnsupportedOperationException.class,
				() -> snapshot.references().add(first));
		assertThrows(NullPointerException.class, () -> snapshot.find(null));

		DxfReferenceStoreSnapshot reordered = DxfReferenceStoreSnapshot
				.of(List.of(second, first));
		assertEquals(List.of(second, first), reordered.references());
		assertSame(first, reordered.find(id(ID_B)));
	}

	@Test
	void snapshotRejectsDuplicateIdentifiersAndNulls() {
		List<DxfSplineReference> records = admittedRecords();
		DxfStoredReference one = DxfStoredReference.admitted(id(ID_A), records.get(0));
		DxfStoredReference other = DxfStoredReference.admitted(id(ID_A), records.get(1));
		assertThrows(IllegalArgumentException.class,
				() -> DxfReferenceStoreSnapshot.of(List.of(one, other)));
		assertThrows(IllegalArgumentException.class,
				() -> DxfReferenceStoreSnapshot.of(List.of(one, one)));
		assertThrows(NullPointerException.class,
				() -> DxfReferenceStoreSnapshot.of(Arrays.asList(one, null)));
	}

	@Test
	void emptySnapshotAndContractNames() {
		assertTrue(DxfReferenceStoreSnapshot.EMPTY.isEmpty());
		assertEquals(0, DxfReferenceStoreSnapshot.EMPTY.size());
		assertSame(DxfReferenceStoreSnapshot.EMPTY, DxfReferenceStoreSnapshot.of(List.of()));
		assertNull(DxfReferenceStoreSnapshot.EMPTY.find(id(ID_A)));
		assertEquals("cedg-reference-store/v1", DxfReferenceStoreSnapshot.CONTRACT);
		assertEquals("geocedg_references.xml", DxfReferenceStoreSnapshot.ENTRY_NAME);
	}

	@Test
	void providerLookupReadsTheCurrentSnapshot() {
		List<DxfSplineReference> records = admittedRecords();
		DxfStoredReference stored = DxfStoredReference.admitted(id(ID_A), records.get(0));
		DxfReferenceStoreSnapshot[] current = {DxfReferenceStoreSnapshot.EMPTY};
		DxfReferenceStoreSnapshotProvider provider = () -> current[0];
		DxfReferenceLookup lookup = provider;
		assertNull(lookup.find(id(ID_A)));
		current[0] = DxfReferenceStoreSnapshot.of(List.of(stored));
		assertSame(stored, lookup.find(id(ID_A)));
		assertSame(current[0], provider.snapshot());
	}
}
