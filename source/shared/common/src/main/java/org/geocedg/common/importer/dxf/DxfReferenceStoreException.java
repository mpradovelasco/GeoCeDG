/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.importer.dxf;

import java.util.Objects;

import javax.annotation.CheckForNull;

/**
 * A typed rejection of a store ({@code cedg-reference-store/v1} section 10), raised by the
 * codec, the reader branch and the budget checks of the store mutations. For
 * {@link DxfReferenceStoreCause#STORE_BUDGET_EXCEEDED} it carries the required and the
 * admitted values when they are known (section 5.3).
 */
public final class DxfReferenceStoreException extends Exception {

	private static final long serialVersionUID = 1L;

	/** Value meaning "not known" for the required counts. */
	public static final long UNKNOWN = -1;

	private final DxfReferenceStoreCause cause;
	private final String location;
	private final long requiredReferences;
	private final long requiredValues;
	private final long requiredBytes;
	private final @CheckForNull DxfReferenceStorePolicy policy;

	/**
	 * @param cause typed cause
	 * @param location where the failure was found (reference index, element, attribute)
	 * @param message technical detail
	 */
	public DxfReferenceStoreException(DxfReferenceStoreCause cause, String location,
			String message) {
		this(cause, location, message, UNKNOWN, UNKNOWN, UNKNOWN, null);
	}

	/**
	 * A budget rejection with the required values (section 5.3).
	 *
	 * @param location where the budget was exceeded
	 * @param requiredReferences references required, or {@link #UNKNOWN}
	 * @param requiredValues serialized values required, or {@link #UNKNOWN}
	 * @param requiredBytes entry bytes required (a lower bound for the byte counter), or
	 *            {@link #UNKNOWN}
	 * @param policy the budget that rejected them
	 * @return the exception
	 */
	public static DxfReferenceStoreException budget(String location, long requiredReferences,
			long requiredValues, long requiredBytes, DxfReferenceStorePolicy policy) {
		return new DxfReferenceStoreException(DxfReferenceStoreCause.STORE_BUDGET_EXCEEDED,
				location, "store above the budget (" + policy + "): references "
						+ requiredReferences + ", values " + requiredValues + ", bytes "
						+ requiredBytes,
				requiredReferences, requiredValues, requiredBytes, policy);
	}

	private DxfReferenceStoreException(DxfReferenceStoreCause cause, String location,
			String message, long requiredReferences, long requiredValues, long requiredBytes,
			@CheckForNull DxfReferenceStorePolicy policy) {
		super(cause + " at " + location + ": " + message);
		this.cause = Objects.requireNonNull(cause, "cause");
		this.location = location;
		this.requiredReferences = requiredReferences;
		this.requiredValues = requiredValues;
		this.requiredBytes = requiredBytes;
		this.policy = policy;
	}

	/**
	 * @return the typed cause
	 */
	public DxfReferenceStoreCause storeCause() {
		return cause;
	}

	/**
	 * @return where the failure was found
	 */
	public String location() {
		return location;
	}

	/**
	 * @return references required by a budget rejection, or {@link #UNKNOWN}
	 */
	public long requiredReferences() {
		return requiredReferences;
	}

	/**
	 * @return serialized values required by a budget rejection, or {@link #UNKNOWN}
	 */
	public long requiredValues() {
		return requiredValues;
	}

	/**
	 * @return entry bytes required by a budget rejection, or {@link #UNKNOWN}
	 */
	public long requiredBytes() {
		return requiredBytes;
	}

	/**
	 * @return the budget of a budget rejection, or {@code null}
	 */
	public @CheckForNull DxfReferenceStorePolicy policy() {
		return policy;
	}

	/**
	 * @param failure any failure
	 * @return the first store rejection in its cause chain, or {@code null}
	 */
	public static @CheckForNull DxfReferenceStoreException find(@CheckForNull Throwable failure) {
		Throwable current = failure;
		for (int depth = 0; current != null && depth < 32; depth++) {
			if (current instanceof DxfReferenceStoreException) {
				return (DxfReferenceStoreException) current;
			}
			for (Throwable suppressed : current.getSuppressed()) {
				if (suppressed instanceof DxfReferenceStoreException) {
					return (DxfReferenceStoreException) suppressed;
				}
			}
			current = current.getCause();
		}
		return null;
	}
}
