/* GeoCeDG
 * Copyright (c) 2026 GeoCeDG contributors
 * SPDX-License-Identifier: EUPL-1.2
 */

package org.geocedg.desktop.export;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.geocedg.common.export.DxfReferenceExportRequest;
import org.geocedg.common.export.GeometryExportService;
import org.geocedg.common.main.settings.config.AppConfigGeoCeDG;
import org.geogebra.common.AppCommonFactory;
import org.geogebra.common.BaseUnitTest;
import org.geogebra.common.jre.headless.AppCommon;
import org.junit.jupiter.api.Test;

/**
 * PRE-G9B-MAINT-A-DXF0-EXP, RX-1 ({@code cedg-reference-export/v1} section 0): with the
 * reference option off, or with the option and no reference in the document, the DXF bytes
 * and the sidecar are exactly those of the approved route. The digests below were produced on
 * the base tree {@code 32fdeed11} (base API only, same cases helper, two identical runs) with
 * the product's Java runtime; the sidecar digest is taken after setting every
 * {@code source_revision} (derived from the random identities of a fresh construction) to 0.
 */
class PreG9BMaintADxf0ExpByteIdentityTest extends BaseUnitTest {

	private static final Map<String, String> BASE = new LinkedHashMap<>();

	static {
		BASE.put("exact-complete",
				"ffeafd2ea5d6741c8a696810b69c82bc9d01d819b92605c890a8aa61cf6f85c2 -");
		BASE.put("exact-sidecar-requested",
				"ffeafd2ea5d6741c8a696810b69c82bc9d01d819b92605c890a8aa61cf6f85c2 "
						+ "d16117853dc7a4f7efc3b2d8e4020fd3112b32acf962c6c3eaee32086b4a21ab");
		BASE.put("approximate-all",
				"93b3b464f185bfe732cb1f95cfea00b7114929559340cfbc59274944f9ede185 "
						+ "aeb70cd50bf86bb24725b28014485936190fc58d36545a7497499a93ebbdbd8f");
		BASE.put("selection",
				"40f087bdc671710458badd30ef72dc93e49830c8f7a2445877d1623c1cea3d87 "
						+ "ee44c4fa4f74a3c7fd412e4a1c7bb23bdfbcb13ad9cbfab5aa011d6128ff72ae");
		BASE.put("mm-hidden-layer",
				"7a77a347ee362d233669b63d7bae1eddceb6f07dd0d1625630eb1d41ea89c2ea -");
		BASE.put("export-area",
				"5f5378cad1d092b524cf87f78f994e6d6316b873cc1a6113c69b46234bf5aac1 "
						+ "177a17fefcaef4ae10306b72ebfcf5b66a40c7fbb020936f825e05a9c7d6c642");
	}

	@Override
	public AppCommon createAppCommon() {
		return AppCommonFactory.create(new AppConfigGeoCeDG(true));
	}

	@Test
	void ordinaryExportBytesEqualTheBaseWithTheOptionOffOrWithoutReferences() {
		List<PreG9BMaintADxf0ExpByteIdentityCases.Case> cases =
				PreG9BMaintADxf0ExpByteIdentityCases.build(getConstruction(), this::add);
		GeometryExportService service = new GeometryExportService();
		PreG9BMaintADxf0ExpDesktopFixtures.Store empty =
				new PreG9BMaintADxf0ExpDesktopFixtures.Store();
		PreG9BMaintADxf0ExpByteIdentityCases.Route optionOff = (exportService, exportCase) ->
				exportService.preflight(exportCase.sources, exportCase.mode,
						exportCase.request, () -> exportCase.context, null);
		PreG9BMaintADxf0ExpByteIdentityCases.Route noReference = (exportService, exportCase) ->
				exportService.preflight(exportCase.sources, exportCase.mode,
						exportCase.request, () -> exportCase.context,
						DxfReferenceExportRequest.of(empty, getConstruction(), null, 0x963caa));
		assertEquals(BASE, PreG9BMaintADxf0ExpByteIdentityCases.digests(service,
				PreG9BMaintADxf0ExpByteIdentityCases.APPROVED, cases), "approved overload");
		assertEquals(BASE, PreG9BMaintADxf0ExpByteIdentityCases.digests(service, optionOff,
				cases), "option off");
		assertEquals(BASE, PreG9BMaintADxf0ExpByteIdentityCases.digests(service, noReference,
				cases), "option on, no reference in the document");
	}
}
