/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.importer.dxf;

import java.security.SecureRandom;
import java.util.Objects;
import java.util.function.Predicate;

import javax.annotation.CheckForNull;

/**
 * Durable document identifier of one stored reference ({@code cedg-reference-store/v1}
 * section 6): 128 random bits from a cryptographically strong source, written as 32
 * lowercase hexadecimal digits (the {@code id} attribute of section 5.1). It is minted when a
 * record is admitted into the store, never drawn from the spatial identity registry and never
 * derived from coordinates, digests, DXF handle or layer, file name, labels, ordinals, XML
 * position or order. It identifies external data of the document only: it is not CeDG
 * geometric identity, not a graph node and never an input of a command. Equality is equality
 * of the 32 digits.
 */
public final class DxfReferenceId {

	/** Number of hexadecimal digits of the written form (section 5.1). */
	public static final int HEX_LENGTH = 32;
	/** Number of random bytes behind one identifier (128 bits, section 6). */
	public static final int RANDOM_BYTES = 16;

	private static final char[] HEX_DIGITS = "0123456789abcdef".toCharArray();

	private final String hex;

	private DxfReferenceId(String hex) {
		this.hex = hex;
	}

	/**
	 * Mints a new identifier (section 6): 128 bits drawn from {@code random}, redrawn while
	 * {@code inUse} reports a collision with an identifier of the store.
	 *
	 * @param random cryptographically strong source
	 * @param inUse whether a candidate is already used in the store
	 * @return a fresh identifier not reported in use
	 */
	public static DxfReferenceId mint(SecureRandom random,
			Predicate<? super DxfReferenceId> inUse) {
		Objects.requireNonNull(random, "random");
		Objects.requireNonNull(inUse, "inUse");
		byte[] bits = new byte[RANDOM_BYTES];
		while (true) {
			random.nextBytes(bits);
			char[] text = new char[HEX_LENGTH];
			for (int i = 0; i < RANDOM_BYTES; i++) {
				text[2 * i] = HEX_DIGITS[(bits[i] >> 4) & 0xF];
				text[2 * i + 1] = HEX_DIGITS[bits[i] & 0xF];
			}
			DxfReferenceId candidate = new DxfReferenceId(new String(text));
			if (!inUse.test(candidate)) {
				return candidate;
			}
		}
	}

	/**
	 * Strict reading of the written form (section 5.1): exactly 32 characters, each a digit
	 * {@code 0-9} or a lowercase letter {@code a-f}.
	 *
	 * @param text candidate identifier
	 * @return the identifier, or {@code null} when {@code text} is not that form
	 */
	public static @CheckForNull DxfReferenceId parse(CharSequence text) {
		Objects.requireNonNull(text, "text");
		if (text.length() != HEX_LENGTH) {
			return null;
		}
		for (int i = 0; i < HEX_LENGTH; i++) {
			char c = text.charAt(i);
			if (!(c >= '0' && c <= '9' || c >= 'a' && c <= 'f')) {
				return null;
			}
		}
		return new DxfReferenceId(text.toString());
	}

	/**
	 * @return the 32 lowercase hexadecimal digits
	 */
	public String hex() {
		return hex;
	}

	@Override
	public boolean equals(Object other) {
		return other instanceof DxfReferenceId && hex.equals(((DxfReferenceId) other).hex);
	}

	@Override
	public int hashCode() {
		return hex.hashCode();
	}

	/**
	 * @return {@link #hex()}
	 */
	@Override
	public String toString() {
		return hex;
	}
}
