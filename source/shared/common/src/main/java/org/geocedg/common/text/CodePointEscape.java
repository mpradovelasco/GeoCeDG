/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.text;

import java.util.Locale;

import javax.annotation.CheckForNull;

/**
 * The code-point escape of {@code cedg-reference-store/v1} section 5.2 item 6, the rule that
 * {@code dxf-spline-approximation/v1} section 10.1 cites for the strings of the provenance
 * block: the backslash and every character that XML 1.0 cannot carry in an attribute (every
 * control below U+0020, U+FFFE, U+FFFF and an unpaired surrogate) become a backslash, the
 * letter u and one to six uppercase hexadecimal digits in braces; everything else, a valid
 * surrogate pair included, is kept. XML entities are left to the XML writer and reader.
 *
 * <p>The single implementation of the rule (PRE-G9B-MAINT-A-DXF1), shared by the reference
 * store codec and by the {@code BSpline} provenance block. It is pure: it uses no kernel,
 * importer, view or Desktop type and holds no state. Reading is strict: only this escape is
 * accepted, any other backslash sequence is refused, and the text must be the canonical escape
 * of its value (no leading zeros, nothing escaped that the rule keeps).</p>
 */
public final class CodePointEscape {
	private static final int MAX_DIGITS = 6;

	private CodePointEscape() {
	}

	/**
	 * @param text decoded string
	 * @return its canonical code-point escaped form
	 */
	public static String escape(String text) {
		StringBuilder out = new StringBuilder(text.length());
		for (int i = 0; i < text.length(); i++) {
			char c = text.charAt(i);
			if (Character.isHighSurrogate(c) && i + 1 < text.length()
					&& Character.isLowSurrogate(text.charAt(i + 1))) {
				out.append(c).append(text.charAt(i + 1));
				i++;
			} else if (needsEscape(c)) {
				out.append('\\').append('u').append('{')
						.append(Integer.toHexString(c).toUpperCase(Locale.ROOT)).append('}');
			} else {
				out.append(c);
			}
		}
		return out.toString();
	}

	/**
	 * @param text code-point escaped string, XML entities already decoded
	 * @return the decoded string, or null when an escape is invalid or the text is not the
	 *         canonical escape of its value
	 */
	public static @CheckForNull String decode(String text) {
		StringBuilder decoded = new StringBuilder(text.length());
		for (int i = 0; i < text.length(); i++) {
			char c = text.charAt(i);
			if (c != '\\') {
				decoded.append(c);
				continue;
			}
			int close = text.indexOf('}', i);
			int digits = close - i - 3;
			if (i + 2 >= text.length() || text.charAt(i + 1) != 'u'
					|| text.charAt(i + 2) != '{' || close < 0 || digits < 1
					|| digits > MAX_DIGITS) {
				return null;
			}
			int codePoint = 0;
			for (int j = i + 3; j < close; j++) {
				char h = text.charAt(j);
				int digit = h >= '0' && h <= '9' ? h - '0'
						: h >= 'A' && h <= 'F' ? h - 'A' + 10 : -1;
				if (digit < 0) {
					return null;
				}
				codePoint = codePoint * 16 + digit;
			}
			if (codePoint > Character.MAX_CODE_POINT) {
				return null;
			}
			decoded.appendCodePoint(codePoint);
			i = close;
		}
		String result = decoded.toString();
		return escape(result).equals(text) ? result : null;
	}

	/**
	 * @param c one UTF-16 unit outside a valid surrogate pair
	 * @return whether the rule escapes it
	 */
	public static boolean needsEscape(char c) {
		return c < 0x20 || c == '\\' || c == 0xFFFE || c == 0xFFFF || Character.isSurrogate(c);
	}
}
