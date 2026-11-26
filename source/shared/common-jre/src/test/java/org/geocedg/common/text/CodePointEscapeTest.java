/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.common.text;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.geocedg.common.importer.dxf.DxfReferenceStoreCodec;
import org.junit.jupiter.api.Test;

/**
 * PRE-G9B-MAINT-A-DXF1: the single implementation of the code-point escape of
 * {@code cedg-reference-store/v1} section 5.2 item 6 (cited by
 * {@code dxf-spline-approximation/v1} section 10.1): canonical escaping, strict reading, the
 * store codec built on it with unchanged results, and the package boundaries (the escape is
 * pure; the {@code BSpline} family code never imports the importer).
 */
public class CodePointEscapeTest {
	private static final Pattern IMPORT = Pattern.compile("(?m)^import\\s+(static\\s+)?([\\w.]+)");

	@Test
	void escapesExactlyTheCharactersXmlCannotCarryAndTheBackslash() {
		assertEquals("plain text 😀", CodePointEscape.escape("plain text 😀"),
				"a valid surrogate pair is kept");
		assertEquals("a\\u{5C}b", CodePointEscape.escape("a\\b"));
		assertEquals("\\u{9}\\u{A}\\u{D}\\u{0}\\u{1F}",
				CodePointEscape.escape("\t\n\r\u0000\u001f"), "every control is escaped");
		assertEquals("\\u{FFFE}\\u{FFFF}\\u{D800}x\\u{DC00}",
				CodePointEscape.escape("￾￿\ud800x\udc00"), "unpaired surrogates");
		assertEquals("& < > \" '", CodePointEscape.escape("& < > \" '"),
				"XML entities are left to the XML writer");
	}

	@Test
	void decodingIsStrictAndCanonical() {
		for (String text : new String[] {"", "plain", "a\\u{5C}b", "\\u{9}\\u{A}\\u{D}",
			"\\u{D800}", "😀", "\\u{FFFF}"}) {
			String decoded = CodePointEscape.decode(text);
			assertEquals(text, CodePointEscape.escape(decoded), text);
		}
		for (String bad : new String[] {"\\", "a\\nb", "\\u", "\\u{", "\\u{}", "\\u{5c}",
			"\\U{5C}", "\\u{1234567}", "\\u{110000}", "\\u{G}", "\\u{05C}", "\\u{41}",
			"\\u{1F600}", "tab\there"}) {
			assertNull(CodePointEscape.decode(bad), bad);
		}
		assertTrue(CodePointEscape.needsEscape('\\'));
		assertFalse(CodePointEscape.needsEscape('A'));
	}

	@Test
	void theStoreCodecUsesTheSameRule() {
		String value = "plan & <x> \"q\" \\ \t \ud800 😀";
		assertEquals(CodePointEscape.escape(value).replace("&", "&amp;").replace("<", "&lt;")
				.replace(">", "&gt;").replace("\"", "&quot;"),
				DxfReferenceStoreCodec.escape(value));
	}

	private static List<Path> sources(String... segments) throws IOException {
		Path directory = Paths.get("..", "common", "src", "main", "java", "org", "geocedg",
				"common").resolve(Paths.get("", segments));
		assertTrue(Files.isDirectory(directory), directory.toAbsolutePath().toString());
		try (Stream<Path> files = Files.list(directory)) {
			return files.filter(path -> path.toString().endsWith(".java")).sorted()
					.collect(Collectors.toList());
		}
	}

	@Test
	void packageBoundaries() throws IOException {
		for (Path source : sources("text")) {
			Matcher imports = IMPORT.matcher(Files.readString(source, StandardCharsets.UTF_8));
			while (imports.find()) {
				String name = imports.group(2);
				assertTrue(name.startsWith("java.") || "javax.annotation.CheckForNull".equals(name),
						source.getFileName() + " imports " + name);
			}
		}
		for (Path source : sources("kernel", "bspline")) {
			Matcher imports = IMPORT.matcher(Files.readString(source, StandardCharsets.UTF_8));
			while (imports.find()) {
				assertFalse(imports.group(2).startsWith("org.geocedg.common.importer."),
						source.getFileName() + " imports " + imports.group(2));
			}
		}
	}
}
