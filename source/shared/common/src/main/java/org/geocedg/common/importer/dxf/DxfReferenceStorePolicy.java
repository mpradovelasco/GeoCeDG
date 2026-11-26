/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.importer.dxf;

import javax.annotation.CheckForNull;

/**
 * Resource policy of {@code cedg-reference-store/v1} section 5.3, as one immutable value.
 *
 * <p>The instance holds the configurable document storage budget (kind 4): {@code
 * maxReferences}, {@code maxValues} and the derived {@code maxEntryBytes = 17 * maxValues +
 * 1 KiB * maxReferences}. Its initial values ({@link #INITIAL}) are the provisional product
 * configuration measured in R3 and adopted by the author on 2026-11-26; they are a
 * configuration, not a permanent geometric limit, and are measured again by C-4 (section
 * 14). Raising them is an explicit administrative action; every value is finite, so no
 * setting makes a read unbounded.</p>
 *
 * <p>The reader-safety bounds (kind 3) are constants that no configuration changes: the
 * per-attribute bounds while an attribute is read and the per-reference value maximum of
 * section 5.2 item 12. Geometric admission (kind 1) stays the importer's
 * ({@link DxfImportLimits}).</p>
 */
public final class DxfReferenceStorePolicy {

	/** Name of the budget configuration (section 5.3, decision RC-D15). */
	public static final String CONFIGURATION_KEY = "cedg.references.store.budget";

	/**
	 * Initial {@code maxReferences}: the importer's {@code SPLINE_ENTITIES_MAX}, so that the
	 * number of references is never bounded below the importer's (section 5.3).
	 */
	public static final int INITIAL_MAX_REFERENCES = DxfImportLimits.SPLINE_ENTITIES_MAX;
	/** Initial {@code maxValues}: serialized binary64 values (section 5.3, R4). */
	public static final long INITIAL_MAX_VALUES = 1_500_000L;
	/** Bytes of one serialized value: 16 hexadecimal digits and one separator (5.2 item 2). */
	public static final int BYTES_PER_VALUE = 17;
	/** Aggregate allowance per reference for fixed attributes and strings (section 5.3). */
	public static final int ALLOWANCE_BYTES_PER_REFERENCE = 1024;

	/**
	 * Largest knot count of one admissible reference: {@code (n + 1) + p + 1} with
	 * {@code n + 1 <= 1024} and {@code p <= 7}.
	 */
	public static final int MAX_KNOTS_PER_REFERENCE = DxfImportLimits.N_MAX_IMPORT
			+ DxfImportLimits.P_MAX_IMPORT + 1;
	/** Kind 3: bound of one numeric-list attribute, {@code 17 * 1032 - 1} bytes. */
	public static final int NUMERIC_LIST_MAX_BYTES = BYTES_PER_VALUE * MAX_KNOTS_PER_REFERENCE
			- 1;
	/** Kind 3 and section 5.2 item 6: bound of one string attribute after escaping. */
	public static final int STRING_MAX_BYTES = 1024;
	/** Kind 3 and section 5.2 item 10: bound of {@code diagnostics codes}. */
	public static final int DIAGNOSTIC_CODES_MAX_BYTES = 1024;
	/** Section 5.2 item 10: most unrecognized group codes, {@code 0..1071}. */
	public static final int UNRECOGNIZED_CODES_MAX_COUNT = 1072;
	/** Kind 3 and section 5.2 item 10: bound of {@code diagnostics unrecognized}. */
	public static final int UNRECOGNIZED_CODES_MAX_BYTES = 5360;
	/** Kind 3: bound of every other attribute. */
	public static final int OTHER_ATTRIBUTE_MAX_BYTES = 64;
	/**
	 * Section 5.2 item 12: most serialized values of one admissible reference,
	 * {@code 1032 + 5 * 1024 + 7 + 3}.
	 */
	public static final int MAX_VALUES_PER_REFERENCE = MAX_KNOTS_PER_REFERENCE
			+ 5 * DxfImportLimits.N_MAX_IMPORT + 7 + 3;

	/** The initial budget: 10 000 references, 1 500 000 values. */
	public static final DxfReferenceStorePolicy INITIAL =
			new DxfReferenceStorePolicy(INITIAL_MAX_REFERENCES, INITIAL_MAX_VALUES);

	private final int maxReferences;
	private final long maxValues;
	private final long maxEntryBytes;

	private DxfReferenceStorePolicy(int maxReferences, long maxValues) {
		this.maxReferences = maxReferences;
		this.maxValues = maxValues;
		this.maxEntryBytes = BYTES_PER_VALUE * maxValues
				+ (long) ALLOWANCE_BYTES_PER_REFERENCE * maxReferences;
	}

	/**
	 * A configured budget (section 5.3 kind 4). The entry byte budget is always derived, and
	 * every value stays finite: the byte counter of kind 3 can reach {@code maxEntryBytes}
	 * plus one without overflow.
	 *
	 * @param maxReferences largest number of references, at least 1
	 * @param maxValues largest number of serialized binary64 values, at least 1
	 * @return the policy
	 * @throws IllegalArgumentException when a value is not positive or the derived byte
	 *             budget would not be finite
	 */
	public static DxfReferenceStorePolicy of(int maxReferences, long maxValues) {
		if (maxReferences < 1 || maxValues < 1) {
			throw new IllegalArgumentException("store budget values must be positive");
		}
		long bytes;
		try {
			bytes = Math.addExact(Math.multiplyExact(BYTES_PER_VALUE, maxValues),
					(long) ALLOWANCE_BYTES_PER_REFERENCE * maxReferences);
		} catch (ArithmeticException overflow) {
			throw new IllegalArgumentException("store entry byte budget is not finite",
					overflow);
		}
		if (bytes == Long.MAX_VALUE) {
			throw new IllegalArgumentException("store entry byte budget is not finite");
		}
		return new DxfReferenceStorePolicy(maxReferences, maxValues);
	}

	/**
	 * The written form of a configured budget (decision RC-D15): two canonical decimal
	 * integers {@code maxReferences,maxValues}, both positive and finite; the byte budget is
	 * always derived.
	 *
	 * @param text configured value
	 * @return the policy, or {@code null} when the text is absent or not that form
	 */
	public static @CheckForNull DxfReferenceStorePolicy parse(@CheckForNull String text) {
		if (text == null) {
			return null;
		}
		String[] parts = text.trim().split(",", -1);
		if (parts.length != 2 || !canonical(parts[0]) || !canonical(parts[1])
				|| parts[0].length() > 9 || parts[1].length() > 18) {
			return null;
		}
		try {
			return of(Integer.parseInt(parts[0]), Long.parseLong(parts[1]));
		} catch (IllegalArgumentException invalid) {
			return null;
		}
	}

	/**
	 * Section 5.3: the budget of the station. An explicit administrative override (the
	 * system property {@link #CONFIGURATION_KEY}) wins over the GeoCeDG preference; an
	 * absent or invalid value falls back to the next source and finally to {@link #INITIAL}.
	 * Every result is finite.
	 *
	 * @param administrative the system property value, or {@code null}
	 * @param preference the GeoCeDG preference value, or {@code null}
	 * @return the station budget
	 */
	public static DxfReferenceStorePolicy resolve(@CheckForNull String administrative,
			@CheckForNull String preference) {
		DxfReferenceStorePolicy policy = parse(administrative);
		if (policy == null) {
			policy = parse(preference);
		}
		return policy == null ? INITIAL : policy;
	}

	/**
	 * @return the written form {@code maxReferences,maxValues}
	 */
	public String format() {
		return maxReferences + "," + maxValues;
	}

	private static boolean canonical(String text) {
		if (text.isEmpty() || text.length() > 1 && text.charAt(0) == '0') {
			return false;
		}
		for (int i = 0; i < text.length(); i++) {
			if (text.charAt(i) < '0' || text.charAt(i) > '9') {
				return false;
			}
		}
		return true;
	}

	/**
	 * @return largest number of references of one store
	 */
	public int maxReferences() {
		return maxReferences;
	}

	/**
	 * @return largest number of serialized binary64 values of one store (section 5.2 item 12)
	 */
	public long maxValues() {
		return maxValues;
	}

	/**
	 * @return derived entry byte budget, {@code 17 * maxValues + 1024 * maxReferences}
	 */
	public long maxEntryBytes() {
		return maxEntryBytes;
	}

	/**
	 * @param count a reference count (declared or resulting from a mutation)
	 * @return whether it is within {@link #maxReferences()}
	 */
	public boolean admitsReferences(long count) {
		return count >= 0 && count <= maxReferences;
	}

	/**
	 * @param values a serialized value count (declared or resulting from a mutation)
	 * @return whether it is within {@link #maxValues()}
	 */
	public boolean admitsValues(long values) {
		return values >= 0 && values <= maxValues;
	}

	/**
	 * @param bytes an entry size in bytes
	 * @return whether it is within {@link #maxEntryBytes()}
	 */
	public boolean admitsEntryBytes(long bytes) {
		return bytes >= 0 && bytes <= maxEntryBytes;
	}

	@Override
	public boolean equals(Object other) {
		if (!(other instanceof DxfReferenceStorePolicy)) {
			return false;
		}
		DxfReferenceStorePolicy policy = (DxfReferenceStorePolicy) other;
		return maxReferences == policy.maxReferences && maxValues == policy.maxValues;
	}

	@Override
	public int hashCode() {
		return 31 * maxReferences + Long.hashCode(maxValues);
	}

	/**
	 * @return the three budget values, for diagnostics
	 */
	@Override
	public String toString() {
		return "maxReferences=" + maxReferences + " maxValues=" + maxValues
				+ " maxEntryBytes=" + maxEntryBytes;
	}
}
