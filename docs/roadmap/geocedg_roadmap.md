# GeoCeDG — Living Technical Roadmap

| Campo | Valor |
|---|---|
| Carácter | Roadmap vivo y normativo de fases; no sustituye las especificaciones ni los ADR aceptados |
| Versión documental | 5.117 |
| Fecha de revisión | 2 de diciembre de 2026 |
| Disposición CU5/CU6 vigente | CU5 **PASS — AUTHOR APPROVED**. CU6 **PASS — AUTHOR APPROVED WITH EXPLICIT LIMITATION**. El clic sobre un deslizador en Gráficos 1 no introduce su nombre en M07. La deuda abierta OBS-CU6-M07-GV1-SLIDER-PICK es no bloqueante por decisión autoral. [Cierre conjunto](../validation/pre_g9b_cu5_cu6_closeout_record.md) |
| Disposición CU7 vigente | El autor aprobó el cierre reducido sobre R5 el 2026-11-05, con smoke `PASS — AUTHOR REPORTED`. El candidato R5 y la resolución `1c3893f53` están integrados en el baseline publicado `b84216573`. D1 adopta la excepción XML acotada. U2 queda como deuda de interfaz. F8 sigue diferido y desactivado. M08-S-R2 conserva su cierre canónico del 2026-11-02. M08-D, M09/I2, I2G e I3 quedan fuera del cierre reducido. CU10/guía/E1 y deuda científica conservan su disposición. [Resolución y perímetro](../validation/pre_g9b_cu7_r5_author_decision_record.md) |
| Baseline GeoGebra | 5.4.928.0, commit `9b93256b7df401ff056c37b502d82df4d72b1522`, tag `geogebra-baseline-5.4.928.0` |
| Versión publicada y `main` | GeoCeDG 1.2.3 **publicada** el 2026-12-02 (13:34:05 UTC): etiqueta anotada `v1.2.3` (objeto `a5a5329e56cbd92c09de664bc0ce069fc76d397f`) sobre el commit construido `503994b68553940b33b800d0281214eedbbfe8e6` (árbol `3408f843952cd2f40f0c071e47de916dc2429521`), fecha de versión 2026-12-01, distribución Windows x64 sólo PROFILE NC; `main` publicado `0829c196019c6380e2384273cbc6807ea10628ae` (árbol `f732c2217eef196099e5e65253e091018021e368`; registro de release y registro de publicación), descendiente exclusivamente documental de la etiqueta, promovido por avance rápido directo desde `2b1df18ddd62931c09ff44cf788838782e8105c1` (árbol `70488ae8dfd9172f4ca4bd38819537ffed805d63`), primera promoción de la publicación. `FINAL` no se ejecutó, por decisión del autor. [Release v1.2.3](https://github.com/mpradovelasco/GeoCeDG/releases/tag/v1.2.3), [registro de publicación](../validation/geocedg_1_2_3_publication_record.md) y [registro de release](../releases/v1.2.3.release.json). Anterior: Candidato GeoCeDG 1.2.3 `503994b68553940b33b800d0281214eedbbfe8e6` (árbol `3408f843952cd2f40f0c071e47de916dc2429521`), **APROBADO POR EL AUTOR** el 2026-12-02 y **NO PUBLICADO**: la publicación no está autorizada; la etiqueta `v1.2.3` se creará sobre ese commit cuando el autor la autorice ([registro de aprobación](../validation/geocedg_1_2_3_author_approval_record.md)). `main` publicado vigente: `b834585fef608dcea9273eb2dd82571505656069` (árbol `6686c5db8c2c5ebcafd6defc99383f67bf844ac7`, 2026-12-01). Contiene, sobre `v1.2.2`, la línea PRE-G9B-MAINT publicada (primera y segunda ola, contratos A-N2, INTEROP + INTEROP-UX-R1 y DXF-BATCH) sin cambiar la versión configurada `1.2.2`. [Estado consolidado de 1.2.3](../validation/geocedg_1_2_3_consolidated_status_record.md). Última versión publicada: GeoCeDG 1.2.2 — Conditioned Locus V2 Support está publicada (2026-11-23): etiqueta anotada `v1.2.2` (objeto `7a8e12b8fb6ea2aa2641597ed5918dd90da99edd`) sobre `1b54ff95dc1d72e3acef29035b2defd1ed8658e1`, árbol `76f84c1769799a6b1434e0c60fc6aa12ba613f12`, descendiente exclusivamente documental del candidato técnico `a6562fa30dc7a468b8e62e16843f1ae2f440285b`, con fecha de versión designada por el autor 2026-11-22 y distribución binaria Windows x64 solo PROFILE NC. `FINAL` no se ejecutó, por excepción autoral expresa. `main` se promovió a ese commit por fast-forward directo. [Release v1.2.2](https://github.com/mpradovelasco/GeoCeDG/releases/tag/v1.2.2), [registro de release](../releases/v1.2.2.release.json) y [autorización de publicación](../validation/geocedg_1_2_2_publication_authorization_record.md). Anterior: GeoCeDG 1.2.1 está publicada (2026-11-20): etiqueta anotada `v1.2.1` (objeto `085d71439784512e1ff6011cfeaf51e66be79519`) sobre `4267cff35129ea743d911a61e97b3d189d66e4d2`, árbol `bb7adf0653d7d89a77259d41b8b149c7db4cb407`, con fecha de versión designada por el autor 2026-11-20 y distribución binaria Windows x64 solo PROFILE NC. Es la versión correctiva de 1.2.0 que publica el mantenimiento de interacción con puntos sobre Locus V2 aprobado el 2026-11-19, sin nuevas funcionalidades. `main` se promovió a ese commit por fast-forward directo. `v1.2.0` (`4f6a0a9e3`) y su release se conservan sin cambios. [Release v1.2.1](https://github.com/mpradovelasco/GeoCeDG/releases/tag/v1.2.1). [Detalle](#2026-11-20--geocedg-121-publicada) |
| Estado actual | Síntesis vigente en el [§0](#0-estado-consolidado-del-proyecto-tras-geocedg-123-r4) (2026-12-02). Versión publicada 1.2.3 (2026-12-02; `v1.2.3` → `503994b6`); `main` publicado `0829c196`. Ciclo de mantenimiento GeoCeDG 1.2.4 abierto el 2026-12-02 (P0; bloques A, B y C; [entrada](#2026-12-02--apertura-del-ciclo-de-mantenimiento-geocedg-124-p0)). Las fases y tracks ejecutados hasta `PRE-G9B-MAINT-A-DXF-BATCH` están cerrados por el autor, con las excepciones y limitaciones de sus registros. G9B y G9C `DESIGNED — NOT AUTHORIZED`; G9U2 `BLOCKED ON GLOBAL G9 APPROVAL`; G10 productivo no autorizado (G10P sólo planificación); G11, G12 y G15 `PENDING — REVISED FUTURE SCOPE`; G13, G14 y G16 sin iniciar. Ninguna fase de producto está autorizada. Locus V2 conserva madurez `experimental` y está activada por defecto sólo en GeoCeDG; la semántica espacial sigue experimental y desactivada por defecto. PROFILE COMMERCIAL `PENDING EXTERNAL TERMS / NOT AUTHORIZED`. Deudas: [registro de deudas](geocedg_debt_register.md). Texto de esta fila hasta la versión 5.115: [apéndice C.1](#c1-estado-actual) |
| Última fase cerrada | PRE-G9B-MAINT-A-DXF-BATCH, «DXF-BATCH — CLOSED: DOCUMENTARY CLOSEOUT COMPLETED UNDER THE AUTHOR'S AUTHORIZATION OF 2026-12-01», con la corrección D-CHK, publicado en `main` `b834585f` el 2026-12-01. [Registro de cierre](../validation/pre_g9b_maint_a_dxf_batch_closeout_record.md) y [registro D-CHK](../validation/pre_g9b_maint_a_dxf_batch_dchk_corrective_record.md). La aprobación del candidato GeoCeDG 1.2.3 (2026-12-02) es la de una versión, no el cierre de una fase. Cierres anteriores: [apéndice C.2](#c2-última-fase-cerrada) |
| Última fase ejecutada | Apertura del ciclo de mantenimiento GeoCeDG 1.2.4, P0 (2026-12-02): comprobación del baseline `Q`, reconciliación documental del cierre de 1.2.3, inscripción de BUNDLE-GEN-1…4 y planificación de los bloques A (DT-2), B (D-CU2 e inventarios `FINAL`) y C (mantenimiento operativo) ([entrada](#2026-12-02--apertura-del-ciclo-de-mantenimiento-geocedg-124-p0)). Anterior: cierre operativo definitivo de GeoCeDG 1.2.3 (2026-12-02): `main` promovido por avance rápido a `Q` `0829c196` (registro de release y registro de publicación); etiqueta, release y activos intactos; B4/B6, D1, D16, D17 y seis ejecutables de `%TEMP%\g123s` conservados por sus atributos de sólo lectura; D8 diferido (auditoría no versionada `artifacts/agent/geocedg-1.2.3-publication-audit/13-final-closure.txt` del checkout principal). Anterior: Publicación de GeoCeDG 1.2.3 (2026-12-02): promoción de `main` a `P` `2b1df18d`, etiqueta `v1.2.3` sobre `T`, GitHub Release con los nueve activos verificados, auditoría remota anónima y limpieza posterior ([registro de publicación](../validation/geocedg_1_2_3_publication_record.md)). Anterior: GeoCeDG 1.2.3, cierre de R5 y preparación de la publicación (2026-12-02): grupo A de limpieza ejecutado con salvaguardas (unos 1,7 GiB; [registro R5](../validation/geocedg_1_2_3_r5_operational_closure_record.md) §10) y candidato documental `P` con la [autorización de publicación](../validation/geocedg_1_2_3_publication_authorization_record.md), a falta de su confirmación exacta. Anterior: GeoCeDG 1.2.3 R5 (2026-12-02), alcance no destructivo: inventario del entorno, clasificación, copia verificada al checkout principal de la evidencia que sólo vivía en worktrees retirables y plan de eliminaciones agrupado para autorización; ninguna eliminación ejecutada ([registro R5](../validation/geocedg_1_2_3_r5_operational_closure_record.md)). Anterior: GeoCeDG 1.2.3 R4 (2026-12-02): consolidación documental en un descendiente exclusivamente documental de `T` (aprobación autoral registrada, política de etiquetas, §0 de este roadmap, registro de deudas, revisión de reanudación de G9B y ficha de transición editorial), con `STATIC` y `documentary-descendant` `DOCUMENTARY_ONLY` y sin campañas nuevas. [Registro R4](../validation/geocedg_1_2_3_r4_consolidation_record.md). Anterior: GeoCeDG 1.2.3 R1–R3 sobre el candidato `503994b6`: seis perfiles `ACCEPTED / COMPLETE`, paquetes NC, D-PKG-VERIFY, smoke del paquete y actualización desde 1.2.2 en Windows Sandbox ([registro del candidato](../validation/geocedg_1_2_3_release_candidate_record.md)). Ejecuciones anteriores: [apéndice C.3](#c3-última-fase-ejecutada) |
| Mantenimiento de verificación | `VERIFICATION RECONCILIATION — PASS — AUTHOR APPROVED`; corrección redefine/currentness `3654b7bd2bb82bee0257cbf7105445fd8130ae53` también `PASS — AUTHOR APPROVED`; candidato técnico `5531239d25844a74da6545026e8f399e86630062`, tree `3302ec16414d62f26183f3a97a4e31560344fb53`; [informe de cierre](../validation/verification_reconciliation_closeout_report.md); `selfApproved=false`. `GOV-R POST_RUN_DETERMINISTIC_CATALOG_RECONCILIATION`: `PASS — AUTHOR APPROVED` (decisión autoral de 2026-09-29, [registro de cierre](../validation/pre_g9b_r3_x1_closeout_record.md)); adopción `8e4218dbfac89e9aca0e1f45c5635cb159b0ee1b` como hijo directo de `8ab7dddc726c044b6e019e007bca5af938e834d1` ([ADR 0030](../adr/0030-post-run-deterministic-verification-catalog-reconciliation.md), [registro de adopción](../validation/gov_r_post_run_catalog_reconciliation_bootstrap_report.md)); `selfApproved=false` |
| Evidencia FINAL de reconciliación | Reemplazo autor-autorizado `verification-403d5931a36d488aa8df153b2a255da2`, `ACCEPTED / COMPLETE`, 40/40 checks; los rechazos anteriores permanecen evidencia histórica. El resultado válido no emitió un receipt separado y esa deuda operativa no bloquea este cierre |
| Siguiente puerta | GeoCeDG 1.2.4 **publicada** el 2026-12-03 ([registro de publicación](../validation/geocedg_1_2_4_publication_record.md), [registro de release](../releases/v1.2.4.release.json)): `v1.2.4` (objeto `1f60b55f`) → `T2` `b1cdd454b44da1214c3e0b370e15b5e5c859fa4e`; `main` = `P` `afbfedb8`; release `latest`, PROFILE NC. Pendientes: promoción del descendiente documental que contiene los registros de publicación y de release (autorización exacta), bundles definitivos sobre el `main` publicado y, con autorización específica, retirada de worktrees y ramas de 1.2.4. Después, suspensión temporal del desarrollo: ninguna fase de producto está autorizada; G9B `DESIGNED — NOT AUTHORIZED`; la adopción de 1.2.4 por el libro es una decisión editorial separada. Disposición anterior: GeoCeDG 1.2.4 aprobada por el autor el 2026-12-03 ([registro de la aprobación autoral](../validation/geocedg_1_2_4_author_approval_record.md); smoke autoral y RA-1 satisfactorios según el autor): candidato técnico `T2` `b1cdd454b44da1214c3e0b370e15b5e5c859fa4e`; publicación autorizada bajo confirmación exacta de `T2` y del descendiente documental `P` ([expediente de publicación](../validation/geocedg_1_2_4_publication_dossier.md)); después, registro canónico de release en un candidato documental posterior y bundles definitivos sobre el baseline publicado. Estado: `GEOCEDG 1.2.4 — AUTHOR APPROVED — PUBLICATION PENDING EXACT CONFIRMATION`. No autorizados: reconstruir paquetes, modificar `T2`, otra campaña `FINAL`, cambios en `geocedg_book` y nuevas fases; G9B `DESIGNED — NOT AUTHORIZED`. Disposición anterior: Ciclo GeoCeDG 1.2.4, corrección R1 ejecutada ([registro del candidato](../validation/geocedg_1_2_4_release_candidate_record.md) §22, 2026-12-03): por las autorizaciones del autor de 2026-12-03 (sustitución del modelo de referencia y regla permanente de autosuficiencia de las verificaciones), candidato técnico corregido `T2` = `b1cdd454b44da1214c3e0b370e15b5e5c859fa4e`, descendiente de `D` `90e98d29`; segunda campaña `FINAL` sobre `T2` `ACCEPTED / COMPLETE` con recibo; paquetes NC reconstruidos desde `T2` y validados (`PACKAGING`, D-PKG-VERIFY, smoke empaquetado, instalación y actualización desde 1.2.3 en Windows Sandbox). Estado: `GEOCEDG 1.2.4 — RELEASE CANDIDATE STAGED AND VERIFIED — PENDING AUTHOR APPROVAL AND PUBLICATION AUTHORIZATION`. Faltan la aprobación del autor y la autorización de publicación con el SHA exacto (`v1.2.4` → `T2`). No autorizados: publicación, promoción de `main`, etiquetas, GitHub Release, bundles definitivos y cambios en `geocedg_book`. Ninguna fase de producto está autorizada; G9B `DESIGNED — NOT AUTHORIZED`. Disposición anterior: Ciclo GeoCeDG 1.2.4, segunda sesión ejecutada ([registro del candidato](../validation/geocedg_1_2_4_release_candidate_record.md), 2026-12-03): A, B y C2 integrados; candidato técnico `T` = `61aff08c80e82aa8fdd01a045de75ffc432d7385`; la campaña `FINAL` única quedó `REJECTED_VERIFICATION_CORE / INCOMPLETE` sólo por cobertura (5 identidades de `Maintenance120ConeInteractionDesktopTest` omitidas por la ausencia del modelo del autor; 43/43 contratos satisfechos, ninguna prueba fallida); paquetes NC locales construidos y validados (`PACKAGING` ACCEPTED, D-PKG-VERIFY, smoke empaquetado, instalación y actualización desde 1.2.3 en Windows Sandbox); bundles candidatos v2 verificados. Falta la decisión agrupada del autor sobre `FINAL` (registro §21), su aprobación y la autorización de publicación; no se declara `STAGED AND VERIFIED`. No autorizados: publicación, promoción de `main`, etiquetas, GitHub Release, bundles definitivos y cambios en `geocedg_book`. Ninguna fase de producto está autorizada; G9B `DESIGNED — NOT AUTHORIZED`. Disposición anterior: Ciclo GeoCeDG 1.2.4, segunda sesión ([resolución autoral](../validation/geocedg_1_2_4_author_resolution_record.md), 2026-12-02): decisiones D-A1…5, D-B1…5 y D-C1…8 resueltas; autorizadas la implementación, la validación y la integración local de A (DT-2, opción R), B (D-CU2, corrección B-1, e inventarios `FINAL`) y C (política de bundles, frontera upstream y mantenimiento), una única campaña `FINAL` condicionada sobre el candidato integrado, la versión 1.2.4, los paquetes NC locales y el expediente local de publicación. No autorizados: publicación, promoción de `main`, etiquetas, GitHub Release, bundles definitivos y cambios en `geocedg_book`. Ninguna fase de producto está autorizada; G9B `DESIGNED — NOT AUTHORIZED`. Disposición anterior: Ciclo GeoCeDG 1.2.4 en curso ([entrada](#2026-12-02--apertura-del-ciclo-de-mantenimiento-geocedg-124-p0)): investigación de DT-2 (bloque A) y diagnóstico de D-CU2 e inventarios `FINAL` (bloque B) autorizados sin corregir el producto, oráculos, tolerancias, modelos ni selecciones; correcciones focales inequívocas de mantenimiento operativo sin cambio funcional (bloque C) autorizadas. Siguen las puertas A y B (expedientes y diseños para la decisión del autor) y C (candidato local). No autorizados: implementación de A y B, `FINAL`, versión 1.2.4, paquetes definitivos, publicación, etiquetas y cambios en `geocedg_book`. Ninguna fase de producto está autorizada; G9B `DESIGNED — NOT AUTHORIZED`. Disposición anterior (cumplida el 2026-12-02: `Q` promovido; B4/B6 conservados): GeoCeDG 1.2.3 `PUBLISHED`. Falta la autorización exacta del autor para promover a `main` el descendiente documental con el [registro de publicación](../validation/geocedg_1_2_3_publication_record.md) y el registro de release; después, B4 y B6 de la limpieza. Bundles bloqueados (BUNDLE-GEN; actuación focal pendiente). Siguiente actuación técnica que el autor desea considerar: la investigación de DT-2, con instrucción propia ([registro de deudas](geocedg_debt_register.md) §13). Ninguna fase de producto está autorizada; G9B `DESIGNED — NOT AUTHORIZED`. Disposición anterior: GeoCeDG 1.2.3: `CANDIDATE APPROVED — PUBLICATION AUTHORIZED, PENDING EXACT CONFIRMATION OF P`. Falta la confirmación breve del autor que nombre el SHA y el árbol completos de `P` (`AGENTS.md` §8.1). Después: publicación según el [expediente](../validation/geocedg_1_2_3_publication_dossier.md) §7 (`main` → `P`, `v1.2.3` → `503994b6`, GitHub Release `GeoCeDG 1.2.3`), registro de release, grupo B de limpieza y bundles. Siguiente actuación técnica que el autor desea considerar: la investigación específica de DT-2, con instrucción propia ([registro de deudas](geocedg_debt_register.md) §13). Ninguna fase de producto está autorizada; G9B `DESIGNED — NOT AUTHORIZED`. Disposición anterior: GeoCeDG 1.2.3: `CANDIDATE APPROVED BY THE AUTHOR — PUBLICATION NOT AUTHORIZED`. R4 y la parte no destructiva de R5 están completas. Siguen las autorizaciones expresas del autor para la publicación (`main` → descendiente documental `P`, etiqueta `v1.2.3` → `503994b6`, GitHub Release; [expediente](../validation/geocedg_1_2_3_publication_dossier.md) §7) y para cada grupo de eliminaciones del [plan de R5](../validation/geocedg_1_2_3_r5_operational_closure_record.md) §6. Ninguna fase de producto está autorizada; G9B `DESIGNED — NOT AUTHORIZED`; el endurecimiento posterior a 1.2.3 (pruebas de DXF-BATCH y D-BT74-REG) no se inicia automáticamente. Disposiciones anteriores: [apéndice C.4](#c4-siguiente-puerta) |
| Primer cliente | Aplicación de escritorio de la familia Classic 5 |
| Núcleo | Java compartido de GeoGebra, extendido solo cuando la semántica lo requiere |

Este roadmap gobierna el orden, estado y puertas de las fases. Las
especificaciones de `geocedg/specs/` son la autoridad técnica normativa de cada
capacidad; los ADR aceptados registran decisiones y alternativas; y los informes
de `docs/validation/` conservan evidencia histórica de ejecución. Cuando una
especificación o un ADR posterior aceptado contradice una propuesta anterior de
este documento, prevalece la autoridad posterior y el roadmap debe registrar la
supersesión. Las guías de usuario oficiales
([inglés](../user/geocedg_user_guide_en.md),
[español](../user/geocedg_user_guide_es.md)) describen las capacidades
observables vigentes.

## 0. Estado consolidado del proyecto tras GeoCeDG 1.2.3 (R4)

Síntesis de navegación revisada el 2 de diciembre de 2026, en la etapa R4 de GeoCeDG 1.2.3. No cambia
ningún estado ni alcance: prevalecen las secciones de este roadmap, las especificaciones de
`geocedg/specs/`, los ADR aceptados y los registros que cita. Permite entender el proyecto y sus líneas
futuras sin recorrer la historia. La historia de las filas de cabecera hasta la versión 5.115 está en
el [apéndice C](#apéndice-c-valores-de-las-filas-de-cabecera-hasta-la-versión-5115).

### 0.1 Versión, candidato y política de publicación

| Elemento | Situación |
|---|---|
| Versión publicada | GeoCeDG 1.2.3, publicada el 2026-12-02: etiqueta `v1.2.3` → `503994b6`, `main` `0829c196` (primera promoción `2b1df18d`) ([registro de publicación](../validation/geocedg_1_2_3_publication_record.md)). Anterior: GeoCeDG 1.2.2 (2026-11-23), etiqueta `v1.2.2`. `main` publicado `b834585f` contiene además la línea PRE-G9B-MAINT, sin cambiar la versión configurada |
| Candidato 1.2.3 | `503994b68553940b33b800d0281214eedbbfe8e6` (árbol `3408f843…`), versión `1.2.3` con fecha `2026-12-01`, PROFILE NC: verificado, empaquetado, congelado y **aprobado por el autor** el 2026-12-02. **Publicado el 2026-12-02**, tras la confirmación exacta de `P` por el autor ([autorización de publicación](../validation/geocedg_1_2_3_publication_authorization_record.md), [registro de aprobación](../validation/geocedg_1_2_3_author_approval_record.md), [expediente de publicación](../validation/geocedg_1_2_3_publication_dossier.md)) |
| Política de etiquetas | desde `v1.2.3`, la etiqueta anotada apunta al commit fuente construido (`source_revision`); `main` puede avanzar a descendientes exclusivamente documentales ([política de identidad de release](../releases/README.md)) |
| Distribución | sólo PROFILE NC, Windows x64. PROFILE COMMERCIAL `PENDING EXTERNAL TERMS / NOT AUTHORIZED` |
| Baseline editorial del libro | `PUBLIC_RELEASE:v1.2.2`; la adopción de 1.2.3 es una decisión editorial posterior a su publicación ([ficha de transición](../validation/geocedg_1_2_3_book_transition_sheet.md)) |

### 0.2 Capacidades implementadas y aprobadas

Las guías de usuario ([EN](../user/geocedg_user_guide_en.md), [ES](../user/geocedg_user_guide_es.md))
describen el comportamiento observable vigente. Por familia:

| Familia | Fases que la entregan (estado en §15) | Situación |
|---|---|---|
| Perfil GeoCeDG, frontend, temas de presentación y documento nativo `.cedg` | G2, G9U0-R2, PRE-G9B-P0/P1, PRE-G9B-R6-plus | comportamiento por defecto de GeoCeDG |
| Herramientas heredadas y biblioteca GGT curada | G3, PRE-G9B-R6-plus-E1-P | integración controlada; la biblioteca se distribuye según su registro de derechos |
| Empaquetado Windows (app-image, ZIP, MSI, EXE) | G4/G4R, PRE-G9B-D1/P1, PRE-G9B-R6-plus-G | PROFILE NC distribuible y publicado (1.2.0–1.2.2) |
| Exportación DXF 2D y extendida | G5, G9X1 | por defecto en GeoCeDG desde P1; el `SPLINE` exacto de G9X1 no está implementado |
| Referencias DXF `SPLINE`: importación, gestión, conversión exacta, aproximación, exportación e importación por lotes | PRE-G9B-MAINT (A-DXF0, RC, EXP, A-DXF1, INTEROP, DXF-BATCH) | en `main` publicado; primera versión que las incluye: 1.2.3 |
| Locus V2: entidad, métricas, intersecciones, superficie pública e interacción con puntos | G6, G7, G8, G9U0 y R1–R6, mantenimiento posterior a 1.2.0 | madurez `experimental`, activada por defecto sólo en GeoCeDG desde P1 |
| Uso condicionado de Locus V2 y comprobación de saltos | 1.2.2 (ADR 0042, bloque 3B), PRE-G9B-MAINT-B5a | con las limitaciones residuales declaradas de 1.2.2 |
| Curvas semánticas `SplineV2` y `BSpline` | G9S1, G9S1-R1, PRE-G9B-MAINT-A2 | `BSpline` se distribuye por primera vez en 1.2.3 |
| Workspace CeDG Construction | G9U1, POST-G9U1 A1–A7 | cerrados por el autor |
| Estabilización, corrección y usabilidad | PRE-G9B-S1–S4/D1/P0/P1, PRE-G9B-R, PRE-G9B-CU | cerrados por el autor, con las excepciones y limitaciones de sus registros |
| Identidad espacial, piloto de punto y ciclo de vida | G9A1–G9A3 | `POINT PILOT — AUTHOR APPROVED`; semántica espacial experimental y desactivada por defecto |
| Cortes de capas, unidades y escala, y exportación de imagen, PDF, SVG y LaTeX | POST-G9U1-A7, PRE-G9B-R6-plus | cortes acotados; G11, G12 y G15 siguen sin cerrar |

### 0.3 Fases cerradas y baselines

El estado de cada puerta está en la tabla [«Estado consolidado» de §15](#estado-consolidado), que R4
completa con los tracks posteriores a P1.

| Baseline | Identidad |
|---|---|
| GeoGebra upstream | 5.4.928.0, commit `9b93256b7df401ff056c37b502d82df4d72b1522`, etiqueta `geogebra-baseline-5.4.928.0` |
| `main` publicado | `0829c196019c6380e2384273cbc6807ea10628ae` (2026-12-02, registro de release y registro de publicación); anteriores `2b1df18d` y `b834585f` |
| Versiones publicadas | `v1.2.0` → `4f6a0a9e`, `v1.2.1` → `4267cff3`, `v1.2.2` → `1b54ff95`, `v1.2.3` → `503994b6` ([registros de release](../releases/README.md)) |
| Última versión | 1.2.3: etiqueta sobre el commit construido `503994b6`; `main` en su descendiente documental `0829c196` |
| Fase cerrada más reciente | PRE-G9B-MAINT-A-DXF-BATCH con D-CHK, publicada en `b834585f` |

### 0.4 Diseñado o propuesto, no autorizado

| Elemento | Estado | Fuente |
|---|---|---|
| G9B — proyecciones canónicas de primitivas | `DESIGNED — NOT AUTHORIZED` | [G9B](#g9b---proyecciones-canónicas-de-primitivas); revisión de reanudación en el [registro R4](../validation/geocedg_1_2_3_r4_consolidation_record.md) §6 |
| G9C — objetos compuestos y frontera proyectiva | `DESIGNED — NOT AUTHORIZED`; dependencia dura de G9B | [G9C](#g9c---objetos-compuestos-y-frontera-proyectiva) |
| G10A, G10B, G10C1, G10C2, G10U, G10R | `PROPOSED — NOT AUTHORIZED — NOT STARTED`; G10P es sólo planificación | [G10](#g10---dsl-estudios-geométrico-funcionales-optimización-y-workbench) |
| Resto de G11, G12 y G15 | `PENDING — REVISED FUTURE SCOPE` | §15 y [paquete de revisión R7](../architecture/pre_g9b_r7_g11_g12_g15_roadmap_review.md) |
| PROFILE COMMERCIAL | `PENDING EXTERNAL TERMS / NOT AUTHORIZED` | `geocedg/specs/packaging/windows-packaging.md`, «Release gate» |
| Línea futura de B-splines, representaciones derivadas y DXF | requisito registrado, sin fase | [entrada del 2026-11-21](#2026-11-21--requisito-registrado-para-la-línea-futura-de-b-splines-representaciones-derivadas-y-dxf) y [nota de planificación](bspline_semantic_curves_planning_note.md) |
| CU7 fuera del cierre reducido (M08-D, M09/I2, I2G, I3) y F8 | diferidos | fila «Disposición CU7 vigente» de la cabecera |
| Endurecimiento posterior a 1.2.3 (pruebas de DXF-BATCH y D-BT74-REG) | aplazado por el autor; sin identificador ni autorización | [registro de deudas](geocedg_debt_register.md) |
| Investigación de DT-2 (splines cerradas guardadas por AutoCAD con `70 = 15`) | investigación aprobada por el autor el 2026-12-02; corrección focal en el adaptador DXF (opción R) autorizada para 1.2.4 por la [resolución autoral](../validation/geocedg_1_2_4_author_resolution_record.md), implementada e integrada en el candidato `T` `61aff08c` y en su corrección `T2` `b1cdd454` (pendiente de aprobación del autor); independiente de G9B y del endurecimiento general | [registro de deudas](geocedg_debt_register.md) §13 |
| Ciclo de mantenimiento GeoCeDG 1.2.4 (bloques A, B y C) | P0 y primera sesión aprobados por el autor; segunda sesión autorizada el 2026-12-02 y ejecutada: candidato `T` `61aff08c`, primera `FINAL` rechazada por cobertura incompleta de origen ambiental; corrección R1 de 2026-12-03: candidato `T2` `b1cdd454`, segunda `FINAL` aceptada con recibo y paquetes NC de `T2` validados ([registro del candidato](../validation/geocedg_1_2_4_release_candidate_record.md)); aprobado por el autor el 2026-12-03 ([registro de la aprobación autoral](../validation/geocedg_1_2_4_author_approval_record.md)); **publicado el 2026-12-03** ([registro de publicación](../validation/geocedg_1_2_4_publication_record.md)); bloques A, B y C cerrados salvo los bundles definitivos | [resolución autoral](../validation/geocedg_1_2_4_author_resolution_record.md), [entrada del 2026-12-02](#2026-12-02--apertura-del-ciclo-de-mantenimiento-geocedg-124-p0) y [registro de deudas](geocedg_debt_register.md) §14 |

### 0.5 Fases bloqueadas y sus dependencias

| Elemento | Bloqueo | Se desbloquea con |
|---|---|---|
| G9C | `G9A3 → G9B → G9C` | cierre de las familias de G9B que G9C consuma |
| Cierre global de G9 | requiere G9B y G9C, los tracks U0/U0-R1/X1/U0-R2/U1 aprobados, evidencia G9O1, la aceptación vigente y aprobación autoral | [puerta global G9](#puerta-global-g9-y-g9u2); el riesgo `G9-R4-PERIODIC-QUARANTINE-NATIVE-ROUNDTRIP` que esa sección cita como pendiente ya está `RESOLVED` (`PRE-G9B-R1-R1`) |
| G9U2 — procedimientos diédricos | `BLOCKED ON GLOBAL G9 APPROVAL` | `G9 PASS — AUTHOR APPROVED` |
| G10 productivo | espera `G9 PASS — AUTHOR APPROVED`, G10P aprobado, especificaciones y prompt propios | cierre global de G9 |
| G13 y G14 | sin dependencia escrita en sus secciones; consumen la semántica espacial de G9 (`AGENTS.md` §4 y §12.7; inferido) | avance de G9B/G9C |
| Un `FINAL` de cualquier candidato | D-CU2: `final.desktop` no se puede refrescar; selecciones `final.*` desfasadas (FINAL-INVENTORY-STALE) | bloque B del ciclo 1.2.4 (diagnóstico autorizado; corrección y regeneración a la puerta B) |

### 0.6 Deudas técnicas y de validación

El [registro de deudas](geocedg_debt_register.md) reúne, con identificador estable, origen,
naturaleza, evidencia, estado, impacto, condiciones de reapertura, dependencias y ubicación
propuesta, todas las deudas y limitaciones abiertas. La autoridad de cada obligación sigue siendo su
registro de origen. Riesgos principales:

| Riesgo | Naturaleza | Ubicación propuesta |
|---|---|---|
| Endurecimiento de pruebas de DXF-BATCH aplazado (D-P0-1): 28 casos parciales, entre ellos cinco obligaciones críticas, ninguno `PASS` | deuda de validación | incremento de endurecimiento posterior a 1.2.3 |
| D-BT74-REG: sin prueba registrada del lanzador empaquetado del verificador O1-B (cobertura pendiente 74.1, 74.4 y 74.8) | deuda de validación | mismo incremento |
| D-MEM-PHYS: memoria física conjunta de las dos JVM sin caracterizar | deuda de validación | próximo incremento que toque la admisión (propuesta) |
| D-CU2: `PreG9BCu2AuthorModelConsumerTest` falla e impide refrescar `final.desktop` | deuda de validación | bloque B del ciclo 1.2.4; bloquea cualquier `FINAL` |
| OBS-123-1: la apertura en el arranque cambia atributos de presentación de auxiliares ocultos | limitación conocida (deuda funcional diferida) | después de 1.2.3 |
| Distribución comercial | restricción de distribución | `PENDING EXTERNAL TERMS / NOT AUTHORIZED` |

### 0.7 Líneas de investigación y desarrollo futuro

| Línea | Situación | Fuente |
|---|---|---|
| Estudios geométrico-funcionales, optimización, DSL y workbench | planificación G10P aprobada; producto no autorizado | [G10](#g10---dsl-estudios-geométrico-funcionales-optimización-y-workbench) |
| Visibilidad geométrica en proyecciones | `PENDING` | [G13](#g13---visibilidad-geométrica-en-proyecciones) |
| Puente a la vista 3D | `PENDING` | [G14](#g14---puente-a-la-vista-3d) |
| Rendimiento y escalabilidad global | `PENDING` | [G16](#g16---rendimiento-y-escalabilidad) |
| Curvas semánticas: NURBS nativas, representaciones derivadas, DXF de B-splines | requisito registrado | §0.4 |
| Trabajo CU7 no publicado (creación general de puntos y reevaluación integrada) | trabajo exclusivo sin integrar ni decidir | ramas locales `codex/pre-g9b-cu7-general-point-creation` y `research/pre-g9b-cu7-integrated-reassessment`; inventario de R5 |
| Libro `geocedg_book` | prioridad del autor tras publicar 1.2.3 | [ficha de transición](../validation/geocedg_1_2_3_book_transition_sheet.md) |

### 0.8 Dependencias entre las fases restantes

```text
G9A3 (cerrada) ──► G9B (por familia, cada una con su stage aprobado) ──► G9C ──► cierre global G9 ──► G9U2
                                                                                        └──────────► G10A…G10R (además: G10P, specs/ADR, prompts)
G9B/G9C ─(semántica espacial)─► G13, G14                     G11, G12, G15: alcance revisado, sin dependencia de G9 escrita
G16: rendimiento global, transversal            endurecimiento posterior a 1.2.3: independiente de G9B
```

El orden de ejecución entre líneas independientes lo elige el autor; la precedencia de los tracks
pre-G9B sobre G9B fue de ejecución, no semántica.

### 0.9 Condiciones de reanudación del desarrollo

1. (Cumplida el 2026-12-02.) Publicación de 1.2.3 según el [expediente](../validation/geocedg_1_2_3_publication_dossier.md) §7,
   con la autorización expresa del autor, y registro posterior de la release.
2. (Cumplida el 2026-12-02, con los elementos conservados del cierre operativo.) Limpieza R5 sólo en los grupos que el autor autorice.
3. Ninguna fase de producto está autorizada. Cada fase futura exige la autorización expresa del autor,
   su prompt canónico y el perímetro de verificación de `geocedg/specs/operations/verification-levels.md`.
4. El autor eligió el 2026-12-02 el ciclo de mantenimiento 1.2.4 ([entrada](#2026-12-02--apertura-del-ciclo-de-mantenimiento-geocedg-124-p0)), que incluye la investigación de DT-2; las demás candidatas quedan fuera de él. Candidatas a primera fase al reanudar, a elección del autor: la investigación específica de DT-2, que el
   autor ha señalado como la siguiente actuación técnica que desea considerar (registro de deudas §13); el incremento de endurecimiento
   posterior a 1.2.3 (pruebas de DXF-BATCH y D-BT74-REG), la entrada a G9B (expediente documental E.5 `G9B-ENTRY-DOSSIER`, que plantea D-123-6; registro R4
   §6) o un
   incremento de mantenimiento que resuelva deudas del [registro](geocedg_debt_register.md).
5. Entrada de una sesión nueva: `AGENTS.md`, `CLAUDE.md`, los prompts canónicos de
   `.github/prompts/canonical/`, este §0 y el registro de deudas.

### 0.10 Documentos parciales, históricos o supersedidos

| Documento | Relación con la autoridad vigente |
|---|---|
| §1–§14 y §20 de este roadmap | propuesta de diseño original; prevalecen las especificaciones y ADR aceptados posteriores |
| Apéndices A y B | historia del arranque G0 |
| [`FIRST_AGENT_TASK.md`](../../FIRST_AGENT_TASK.md) | misión G0 cerrada; evidencia de origen |
| Planes [G6](g6_locus_v2_plan.md), [G7](g7_locus_v2_metrics_plan.md), [G8](g8_locus_v2_intersections_plan.md) y [diseño G8C](g8c_locus_v2_extended_intersections_design.md) | planes de fases cerradas; la autoridad técnica es la especificación normativa de cada una |
| [Plan A–E del programa 1.2.3](../architecture/geocedg_1_2_3_program_plan_candidate.md) | `PLANNING SEQUENCE — AUTHOR APPROVED` (sólo planificación); su ejecución siguió el plan P0 y la secuencia R1–R5 del autor |
| [Plan operativo P0](../validation/geocedg_1_2_3_release_operations_plan.md) | nombres y contenido de etapas sustituidos por la secuencia del autor ([registro R1](../validation/geocedg_1_2_3_release_consolidation_record.md) §2) |
| [Registro de estado P0](../validation/geocedg_1_2_3_consolidated_status_record.md) §6 | tabla de deudas de P0, sustituida como registro vivo por el [registro de deudas](geocedg_debt_register.md); se conserva |
| Expediente de prepublicación en su versión R3 (`D` `95966281`) | sustituido por su revisión R4 (etiqueta sobre `T`) |
| Prompts de `.github/prompts/tasks/` de fases cerradas | historia de ejecución; un prompt sólo rige cuando el autor autoriza su fase. La vigencia del prompt de G9B está en el registro R4 §6 |
| Filas de cabecera hasta 5.115 | [apéndice C](#apéndice-c-valores-de-las-filas-de-cabecera-hasta-la-versión-5115) |

## Registros G9S1-R1 conservados

### G9S1-R1 — cronología técnica preservada

Estado publicado actual: `PASS — AUTHOR APPROVED`, smoke autoral `PASS`,
tag `geocedg-g9s1-r1-pass` -> `af459d856f1cdc384805f3035203acce8e6f6104`.
El sucesor operacional publicado es `f8a21a087234b18fc13741a0ac2baf80608e9022`.
Los párrafos siguientes conservan su estado/evidencia histórica, no sustituyen
esta decisión posterior ni afirman reejecución de FULL.

**Estado técnico final, 3 de septiembre:** las correcciones A/B superan PHASE
A/B (192 casos cada una, SHA-256 idéntico
`59793eef3641d8c93b012998c0a795fb949f5cefdb54d30ebcd337542ab155dd`),
COMPOSED (1281 casos, cero fallos/omisiones) y FULL clean (7781 casos: 7770
pasan, 11 omisiones upstream, cero fallos), todas con código de salida 0.
`implementationComplete=true`; `manualAuthorSmoke=PENDING`. Los 76 archivos
del conjunto de fuentes probado están archivados; esta reconciliación de estado
documental es posterior y no reemplaza sus hashes ni recibos. Los bloqueos de
la cronología siguiente no son fallos de estas ejecuciones finales. No hay
aprobación de fase ni autovalidación autoral.

La decisión autoral posterior acepta el contrato B y la reactivación del mismo
slot semántico, y autoriza la implementación productiva acotada. El
[ADR 0021](../adr/0021-spline-pair-singleton-germ-materialization.md) y la
[especificación R1](../../geocedg/specs/curves/spline-v2-pair-materialization.md)
registran esta decisión sin modificar los 13 documentos/tests/evidencias de D2,
salvo estas autoridades vivas. La palabra pendiente en los archivos D2 describe
su checkpoint histórico, no revoca la aprobación posterior.

`G9S1-R1-D2 DESIGN=AUTHOR APPROVED`;
`DISPOSITION C=AUTHOR ACCEPTED`;
`IMPLEMENTABILITY=B — PARTIAL IMPLEMENTATION CONTRACT — AUTHOR APPROVED`;
`implementationStarted=true`, `implementationAuthorized=true`,
`selfApproved=false`, `authorApprovedPhase=false`, `passClaimed=false`.
La [ejecución canónica](../../.github/prompts/tasks/g9s1-r1-spline-pair-intersection-materialization.prompt.md)
y [matriz productiva](../validation/g9s1_r1_spline_pair_materialization_validation_matrix.md)
exigen PHASE A/B, COMPOSED y FULL con limpieza de outputs; no se declara ningún
resultado por la mera existencia del código o del diseño aprobado.

La prueba positiva nativa de cruce de nudo expuso saltos C0/C1 no nulos en los
polinomios binarios independientes. La negativa del certificador fue correcta
bajo D2; se conserva ese fallo, la condición de parada aplicada y el
[informe del bloqueo](../validation/g9s1_r1_implementation_blocker_report.md)
y su [evidencia durable](../../geocedg/validation/g9s1-r1/g9s1-r1-implementation-blocker-evidence.json)
sin reescribirlos como éxito. La decisión posterior autoriza la corrección
acotada del [ADR 0022](../adr/0022-structural-spline-continuity.md): base directa
equivalente con continuidad estructural, eliminación periódica exacta y puente
de intervalos sobre esa misma función. Conserva las ecuaciones originales,
la familia bounded Classic-compatible y validación numérica sin elevar tolerancias.
La [arquitectura](../architecture/g9s1_r1_structural_spline_continuity.md) y
[nota de investigación sucesora](../research/g9s1_r1_structural_spline_numerics.md)
separan derivación, igualdad estructural, aproximación y evidencia.

**Cronología histórica del conjunto bloqueado anterior a A/B (no estado actual):**

`G9S1-R1=BLOCKED — AUTHORIZED CORRECTIVE CONTINUATION`.
`implementationComplete=false`. COMPOSED y diagnóstico dirigido reproducen dos
regresiones científicas actuales: rechazo de la spline quíntica histórica de 25
puntos y raíces transversales materializables espurias en una tangencia implícita.
Se conservan como fallos obligatorios; FULL continúa requerido, no ejecutado e
incompleto. La corrección acotada del orden de filtros R6 no resuelve estos dos
bloqueos. La disposición autoral posterior autoriza A (construcción con precisión
superior acotada, mismas ecuaciones y admisión) y B (certificación univariada de
la composición estructural con la implícita). No declara resuelto ninguno.
Se conservan PHASE 153/153, COMPOSED 1137 con seis fallos y diagnóstico A/B 132
con cuatro fallos como conjuntos históricos diferentes; R6 49/49 y lifecycle
22/22 no sustituyen los fallos científicos. Se reanuda DEV antes de PHASE,
COMPOSED y FULL del nuevo conjunto de fuentes, sin reducir ningún requisito.
La finalización técnica requiere los recibos completados PHASE A/B, COMPOSED y FULL
del mismo conjunto de fuentes; este registro no declara PASS ni aprobación manual.
El caso nativo, 20 casos estructurales y la costura periódica independiente deben
validarse junto con todos los requisitos previos de R1.

**Disposición técnica actual:** esos requisitos se ejecutaron con los resultados
finales indicados arriba. Se conservan los recibos fallidos y el conjunto probado
final por separado; solo está pendiente la revisión/smoke del autor.

El alcance es SplineV2 x SplineV2 autenticado y transformaciones certificables,
no pares LocusV2 genéricos. Una clase de germen transversal única certificada por
producto completo de componentes puede materializarse; `+,+,-` puede admitir
solo la clase singleton. Rangos proyectados, nudos, cajas e historial no son
identidad. La recurrencia es del slot estructural, no de una trayectoria física
a través de singularidades. Grupos same-germ y el testigo monodrómico conservan
rich-only. No se implementa G9U1 ni se modifica su checkpoint protegido.

Orden vigente: `G9S1 PASS -> R6 PASS -> R1 structural correction + complete validation -> R1 author closeout ->
G9U1 design reconciliation -> separate G9U1 implementation authorization`.
El riesgo `G9-R4-PERIODIC-QUARANTINE-NATIVE-ROUNDTRIP` permanece OPEN / TRACKED;
la persistencia de cuarentena de pares R1 no sustituye su evidencia nativa R4.

### G9S1-R1-D2 — registro conservado previo a aprobación productiva

El siguiente texto conserva la cronología del checkpoint D2 anterior a la
decisión autoral registrada arriba; no es el estado actual de autorización.

El autor acepta `G9S1-R1 DESIGN FINDING = DISPOSITION C — AUTHOR ACCEPTED`
para la monodromía periódica demostrada. No es PASS de R1 ni autorización
productiva. `generalRegularPairInvalidation=REJECTED`;
`productiveImplementationStarted=false`,
`productiveImplementationAuthorized=false`, `selfApproved=false`,
`authorApprovedPhase=false`, `passClaimed=false`.

El [contrato final D2](../architecture/g9s1_r1_d2_pair_sheet_contract.md) propone
**B — PARTIAL IMPLEMENTATION CONTRACT**: selector simétrico de clase de germen
transversal única certificada en el producto completo de componentes, sin
parámetros, cajas, rangos proyectados ni historial en la identidad. Como máximo
dos raíces elegibles por par de componentes; grupos con varias raíces del mismo
germen permanecen rich-only, incluido el testigo periódico aceptado. La pérdida
temporal de certificado conserva el selector; su recurrencia única reactiva el
mismo punto, sin afirmar una trayectoria histórica a través de singularidades.
Este alcance parcial y la recurrencia del slot estructural requieren revisión
autoral explícita antes de cualquier implementación. Las transiciones de carta,
nudo o rango certificadas no invalidan por sí mismas.

`G9S1-R1-D2 = FINAL DESIGN CANDIDATE — PENDING AUTHOR REVIEW`.
G9U1 DESIGN sigue aprobado en el checkpoint protegido, sin cambios; su
implementación permanece no autorizada y bloqueada hasta disposición autoral
R1 y reconciliación separada. No se abre otra fase de investigación. La
[evidencia D2](../../geocedg/validation/g9s1-r1/g9s1-r1-d2-design-evidence.json)
es DEV, no aceptación productiva. El riesgo R4 periódico nativo sigue abierto.

### Registro conservado de entrada G9S1-R1 (3 de septiembre de 2026)

El texto de las iteraciones anteriores queda conservado como cronología; la
aceptación posterior del hallazgo y el contrato actual son los de D2 arriba.

**Iteración de diseño 2 — decisión autoral posterior:** los contraejemplos de
rango proyectado se aceptan como evidencia, pero el fallback que invalidaba por
cambio de rango/región durante movimiento transversal regular **NO está
aprobado**. `G9S1-R1 DESIGN = NOT APPROVED — CONTINUE DESIGN`;
`implementationStarted=false`, `selfApproved=false`, `authorApproved=false`,
`passClaimed=false`. La [continuación de atlas y monodromía](../architecture/g9s1_r1_symmetric_atlas_design.md)
separa certificados numéricos, cartas actuales y selector durable. Las
transiciones certificadas únicas no invalidan por cruzar cajas, rangos o cartas.
Una familia exacta de splines cúbicas periódicas recorridas dos veces demuestra
una permutación tras un bucle regular; esto justifica estudiar cortes/alcances
con monodromía, no cuarentena indiscriminada ni una implementación aprobada.
Disposición de diseño **C — MONODROMY-AWARE ATLAS / QUARANTINE REQUIRED** en ese
alcance demostrado; el esquema general y su política de cortes siguen sujetos
a revisión. La evidencia diagnóstica anterior se conserva como primera iteración.

Esta actualización sustituye el estado prospectivo pre-reconciliación de G9U1
que conservan las secciones históricas de R6 más abajo. El diseño post-R6 está
`PASS — AUTHOR APPROVED` en el checkpoint independiente
`00982e7e148a634cd57ed928f322774df267d5e3`, rama
`feature/g9u1-construction-workspace-planning-after-r6`. No se integra esa rama
ni se ejecuta G9U1. El main de entrada es `109f077fc5e2a40bcde45d3271eb928ee66fdfcc`;
los descendientes de verificación/workstation de R6 no son fases geométricas.

La secuencia autorizada queda `G9S1 PASS -> G9U0-R6 PASS -> G9S1-R1 -> G9U1`.
Esta continuación autoriza **solo diseño, sin implementación productiva**:
los rangos de ambas proyecciones paramétricas no garantizan por sí solos un
selector estable de raíces del dominio producto. La
[primera revisión matemática y de código](../architecture/g9s1_r1_pair_materialization_design_review.md)
se conserva como evidencia histórica. Su alternativa de invalidación por
cambio de carta/rango fue rechazada; no es la propuesta actual. La nueva
iteración demuestra una obstrucción monodrómica en un alcance explícito, no
una imposibilidad general ni materialización lograda.

Dependencia semántica: G9U1 no puede materializar pares mediante proximidad para
eludir R1. Orden recomendado: tras disposición autoral de R1, revisión acotada separada del diseño
G9U1 protegido y autorización explícita de implementación. Puerta global:
`G9-R4-PERIODIC-QUARANTINE-NATIVE-ROUNDTRIP` permanece `OPEN / TRACKED`, con su
disposición exigida antes del cierre global G9; esta revisión no aporta el
round-trip nativo pendiente. R1 no tiene aprobación ni PASS.

---

## 1. Conclusión ejecutiva

La estrategia recomendable no es convertir inmediatamente toda la distribución de GeoGebra en un producto distinto, ni introducir todas las herramientas CeDG existentes en el núcleo. Conviene construir GeoCeDG en cinco movimientos controlados:

1. **Congelar y caracterizar una línea base reproducible de GeoGebra.**
2. **Crear un perfil de aplicación GeoCeDG**, con frontend, perspectivas, barras de herramientas, recursos y funciones experimentales independientes del perfil Classic.
3. **Separar las extensiones por madurez**: modelos/herramientas heredadas, investigación, funciones experimentales y funciones estables.
4. **Modificar el kernel únicamente cuando cambie la semántica geométrica**, empezando por un rediseño de `Locus` que separe el objeto geométrico de su muestreo gráfico.
5. **Introducir, antes del DSL, una semántica espacial CeDG nativa** que asocie cada objeto 3D con sus proyecciones, verifique qué conjunto de proyecciones lo define completamente y permita componer objetos complejos mediante primitivas, superficies, caras y relaciones constructivas.

La plataforma útil se construye por incrementos sobre el kernel común de
GeoGebra. Tras G6A y la implementación candidata G6B ya dispone de interfaz
propia, laboratorio legacy, packaging técnico Windows, exportación DXF 2D
experimental y una entidad semántica Locus V2 interna validada; los siguientes
elementos combinan capacidades cerradas y objetivos explícitamente futuros:

- interfaz GeoCeDG propia (`PASS`, G2);
- carga optativa de herramientas CeDG legacy (`PASS`, G3);
- prompt files y verificación ejecutable (`PASS`, G1/G1R);
- packaging e instaladores Windows generados desde fuentes (`TECHNICAL PASS`,
  G4/G4R; redistribución pública bloqueada);
- corpus y modelos de regresión CeDG (`PASS` para la infraestructura G3/G5,
  ampliación continua);
- exportación DXF 2D como servicio externo al kernel (`PASS`, G5; feature
  experimental);
- contrato matemático y arquitectura de `Locus V2` (`PASS`, G6A), con entidad
  experimental interna, evaluator, composición anidada y render derivado
  implementados y validados en G6B (`PASS`);
- métricas internas Locus V2 implementadas y validadas en G7B, con G7A-R1,
  G7A y G7B aprobadas por el autor, spec normativa y ADR 0007 Accepted;
- arquitectura y fases de planificación G8 aprobadas por el autor; G8A,
  G8B-R1 y G8B son `PASS — AUTHOR APPROVED`, la spec G8 es normativa, ADR 0008
  está Accepted con la aclaración R1, el diseño G8C y G8C1 son `PASS — AUTHOR
  APPROVED`; el contrato G8C2 es normativo, ADR 0009 está Accepted y el
  kernel interno G8C2 y cierre global G8 son `PASS — AUTHOR APPROVED`;
- un modelo semántico `SpatialObject3D`–proyecciones (`PENDING`, G9);
- criterios verificables de suficiencia y degeneración de proyecciones
  canónicas (`PENDING`, G9).

Este orden permite obtener pronto un producto reconocible sin arriesgar la estabilidad del kernel y prepara una evolución científica mantenible. El primer hito de producto se alcanza en G2; el primer hito de plataforma CeDG con semántica espacial completa se alcanza en G9.

---

## 2. Qué representa CeDG y qué debe preservar GeoCeDG

CeDG organiza un modelo como una secuencia de entidades gráfico-matemáticas relacionadas por dependencias constructivas. Los parámetros se propagan dinámicamente y las proyecciones, procedimientos de geometría descriptiva y relaciones funcionales forman parte del modelo; no son una mera visualización posterior.

Por tanto, GeoCeDG debe preservar:

- trazabilidad del procedimiento;
- parámetros y dominios explícitos;
- dependencia dinámica;
- coherencia entre proyecciones;
- separación entre procedimiento y resultado;
- integridad geométrica de curvas y superficies;
- tratamiento explícito de degeneraciones;
- distinción entre resultado exacto, simbólico, numérico y discretizado.

Los resultados existentes muestran ya una base científica prometedora:

- intersecciones de superficies formuladas mediante funciones locus;
- desarrollos de superficies radiadas y comparación favorable con CAD;
- modelos con variables discretas, como el número de virolas;
- primer tratamiento de superficies desarrollables generales y aristas de retroceso;
- herramientas GeoGebraScript para medición y operaciones CeDG;
- identificación experimental de las limitaciones del `Locus` actual.

El objetivo de GeoCeDG no es imitar un CAD, sino convertir esa metodología en una plataforma propia, verificable y extensible.

La versión CeDG existente presenta, sin embargo, una carencia semántica explícita: las proyecciones representan objetos espaciales, pero el software no conserva todavía una identidad 3D nativa que las agrupe ni un certificado de que las vistas disponibles son suficientes para determinar el objeto. La prueba de concepto basada en listas y JavaScript demuestra la viabilidad de la asociación jerárquica vista–objeto, pero no debe convertirse sin más en la arquitectura de producción. GeoCeDG debe elevar esa relación al kernel, integrarla en el grafo de dependencias y serializarla de forma estable antes de definir el DSL de alto nivel.

---

## 3. Hallazgos relevantes sobre el diseño actual de GeoGebra

### 3.1 Organización del repositorio

El repositorio público actual es un espejo del repositorio principal de desarrollo. Usa una construcción Gradle compuesta con grandes familias:

- `source/shared/common`: kernel común, objetos, algoritmos, comandos y contratos compartidos;
- `source/shared/*`: módulos auxiliares compartidos;
- `source/desktop/*`: aplicación de escritorio;
- `source/web/*`: aplicaciones web;
- `source/build-logic`: lógica de construcción;
- `doc/dev`: documentación de extensión y pruebas.

La entrada canónica comprobada desde la raíz del composite build es:

```powershell
.\gradlew.bat :desktop:desktop:runGeoCeDG
.\gradlew.bat :desktop:desktop:run
```

El primer comando arranca GeoCeDG y el segundo conserva GeoGebra Classic como
referencia diagnóstica. La indicación
histórica `:desktop:run` del README upstream no refleja la ruta del composite
actual; se conserva literalmente solo en la
[copia archivada del README upstream](../upstream/GEOGEBRA_README.md). La JVM
validada que ejecuta Gradle es JDK 22 y la tarea Desktop solicita y utiliza un
toolchain JDK 25. La autoridad operativa sigue siendo el wrapper y
`tools/agent/verify.ps1`, no documentación histórica sobre Java 8.

### 3.2 Perfil de aplicación

GeoGebra ya dispone de una abstracción `AppConfig` y de configuraciones especializadas, como `AppConfigGeometry`. Estas clases controlan aspectos como:

- código y nombre de aplicación;
- perspectiva forzada;
- distribución de paneles;
- tipos de herramientas;
- filtros de comandos;
- vistas disponibles;
- preferencias;
- etiquetado, sliders y comportamiento algebraico.

Esto favorece crear `AppConfigGeoCeDG` o una extensión equivalente, en lugar de alterar de forma global `AppConfigGeometry` o `AppConfigDefault`.

### 3.3 Barra de herramientas

La barra clásica se representa mediante una cadena de definición con identificadores de modo. La infraestructura:

- agrupa modos en menús;
- admite separadores;
- incorpora herramientas de usuario/macros;
- analiza la cadena para construir la barra.

Por ello, el frontend inicial puede generarse desde un manifiesto GeoCeDG que compile a la definición de toolbar existente. A medio plazo, el manifiesto debe ser la fuente estable y la cadena solo un formato de adaptación.

### 3.4 Incorporación de comandos

La documentación de desarrollo de GeoGebra confirma un flujo coherente:

1. registro/localización del comando;
2. algoritmo en el kernel común;
3. declaración explícita de entradas, salidas y dependencias;
4. método `compute`;
5. procesador y dispatcher;
6. pruebas.

GeoCeDG debe seguir este mecanismo. Un comando no debe añadirse únicamente como botón o script si su semántica debe pertenecer al kernel.

### 3.5 Estado interno de `Locus`

El diseño actual muestra el problema central:

- `GeoLocusND` almacena una lista `myPointList`;
- el rango del parámetro de camino es `0 ... N-1`;
- un punto del camino se interpola entre muestras consecutivas;
- la búsqueda de pertenencia usa segmentos de esa polilínea;
- el algoritmo de generación usa tolerancias de distancia expresadas inicialmente en píxeles;
- esas tolerancias se transforman a unidades del mundo mediante la escala de la vista;
- existe además un límite temporal por paso.

En consecuencia, el muestreo gráfico interviene hoy en la identidad práctica del camino. Esta arquitectura no puede ser la autoridad para medir longitudes científicas ni para encontrar intersecciones independientes del zoom.

La modificación requerida es estructural y pertenece al kernel.

---

## 4. Licencias: decisión crítica de arranque

La situación actual difiere de la descrita en algunos trabajos previos, que reflejaban la licencia vigente cuando fueron escritos.

A fecha de esta planificación:

- **el código fuente de GeoGebra está bajo EUPL 1.2**;
- la EUPL permite usar, modificar y redistribuir código, también en contextos comerciales, con obligaciones de atribución, conservación de avisos, identificación de cambios y reciprocidad;
- **los instaladores de GeoGebra no se distribuyen con esa misma libertad**;
- los ficheros de idioma, documentación, imágenes de interfaz, estilos, iconos y logotipos están sujetos a CC BY-NC-SA u otras condiciones indicadas por GeoGebra;
- la marca GeoGebra no se concede con la EUPL;
- un producto que combine el código con los materiales restringidos puede continuar sujeto a limitaciones no comerciales.

### Consecuencia

Crear un instalador propio es necesario, pero **no suficiente** para obtener una distribución completamente libre. GeoCeDG debe disponer de:

1. nombre y marca propios;
2. instalador propio;
3. iconos, estilos y recursos propios;
4. inventario de traducciones y decisión explícita sobre su sustitución;
5. matriz componente/licencia;
6. preservación de avisos EUPL;
7. registro de modificaciones.

Durante el desarrollo interno se pueden conservar provisionalmente recursos heredados, siempre identificados. Para una distribución pública sin restricción no comercial, esos recursos deben sustituirse o someterse a revisión específica.

Esta planificación no constituye asesoramiento jurídico. La liberación pública o comercial debe incluir una revisión legal final.

---

## 5. Arquitectura propuesta

```text
┌─────────────────────────────────────────────────────────────┐
│ Aplicación GeoCeDG de escritorio                            │
│ perfil, perspectivas, toolbar, capas, navegación            │
├─────────────────────────────────────────────────────────────┤
│ Capa externa de estudios posterior a la puerta global G9    │
│ DSL, análisis, optimización, solvers, informes y workbench   │
├─────────────────────────────────────────────────────────────┤
│ Servicios compartidos de documento, evaluación e intercambio│
│ evaluación aislada, aplicación atómica, DXF, PDF/SVG y CLI  │
├─────────────────────────────────────────────────────────────┤
│ Semántica espacial CeDG en Java                             │
│ objetos 3D, asociaciones, proyecciones canónicas,           │
│ composición por superficies/caras, visibilidad y puente 3D  │
├─────────────────────────────────────────────────────────────┤
│ Extensiones geométricas CeDG del kernel Java                │
│ Locus V2, métrica, incidencia e intersecciones 2D           │
├─────────────────────────────────────────────────────────────┤
│ Kernel común de GeoGebra                                    │
│ objetos, algoritmos, grafo de dependencias, evaluación      │
└─────────────────────────────────────────────────────────────┘
```

La semántica espacial no debe residir en Python ni en el workbench. El DSL y
el runtime de estudios consumirán objetos y evaluaciones definidos por el
kernel; no reconstruirán informalmente geometría a partir de nombres,
coincidencias gráficas ni un segundo grafo de dependencias. El servicio
compartido de evaluación/aplicación solo podrá reutilizar el `Construction` y
su DAG normal; no contendrá un optimizador genérico.

### Regla de colocación

| Funcionalidad | Capa recomendada |
|---|---|
| Perfil y GUI GeoCeDG | aplicación desktop |
| Reorganización de botones | manifiesto de UI + adaptador toolbar |
| Herramientas ya desarrolladas | paquetes no permanentes en `models/legacy` |
| Instalador | `packaging/` + `tools/release/` |
| Prompt files | `.github/prompts/` |
| Ejecución/verificación de agentes | `tools/agent/` |
| Exportación DXF | servicio externo sobre DTO geométrico |
| Asociación objeto 3D–proyecciones | kernel/semántica compartida Java |
| Criterios de proyección canónica | kernel/semántica compartida Java |
| Objetos compuestos, caras y sólidos proyectivos | kernel/semántica compartida Java |
| Caracterización G10P de estudios | documentación/validación; puede diseñarse durante G9 sin código productivo |
| Evaluación aislada y aplicación atómica de candidatos | servicio compartido Java de construcción/documento, después de la puerta global G9 |
| DSL, estudios, sweeps, optimización y adapters de solver | runtime externo solver-neutral, después de la puerta global G9 |
| Medición e intersección de Locus | kernel Java |
| Visibilidad geométrica en proyecciones | servicio geométrico compartido Java |
| Capas jerárquicas, bloqueo y estados de vista | modelo de documento/aplicación compartido |
| Zoom, navegación y escalas de pantalla | capa de vista/desktop; nunca autoridad métrica |
| Conversión a vista 3D | adaptador compartido desde la semántica espacial al kernel/vista 3D existente |
| PDF/SVG y hojas de dibujo | servicio de documento/exportación |
| Benchmarks y validación | tests + modelos + herramientas de rendimiento |
| Workbench de estudios futuro | cliente del runtime y del kernel, sin lógica geométrica propia |

---


## 6. Estructura de carpetas

El siguiente árbol fue la **topología objetivo inicial**. Se conserva como
registro de intención y no debe interpretarse como una lista de directorios que
haya que crear por adelantado:

```text
GeoCeDG/
├─ AGENTS.md
├─ README.md
├─ UPSTREAM.md
├─ LICENSE
├─ NOTICE.md
├─ THIRD_PARTY.md
├─ LICENSES/
│  ├─ EUPL-1.2.txt
│  └─ third-party/
├─ source/                         # estructura GeoGebra heredada
├─ gradle/
├─ doc/dev/                        # documentación upstream
├─ geocedg/
│  ├─ specs/
│  │  ├─ commands/
│  │  ├─ objects/
│  │  ├─ spatial/
│  │  ├─ projections/
│  │  ├─ visibility/
│  │  ├─ layers/
│  │  ├─ drawing/
│  │  ├─ performance/
│  │  ├─ ui/
│  │  ├─ exports/
│  │  └─ serialization/
│  ├─ features/
│  │  ├─ stable.yml
│  │  └─ experimental.yml
│  ├─ resources/
│  │  ├─ icons/
│  │  ├─ styles/
│  │  ├─ translations/
│  │  └─ assets-manifest.yml
│  └─ validation/
│     ├─ invariants/
│     ├─ tolerances/
│     ├─ analytic/
│     ├─ projection-certificates/
│     ├─ visibility/
│     └─ baselines/
├─ models/
│  ├─ canonical/
│  ├─ research/
│  ├─ regression/
│  ├─ legacy/
│  └─ manifests/
├─ apps/
│  ├─ geocedg-desktop/
│  ├─ workbench/
│  └─ python/
├─ python/
│  ├─ pyproject.toml
│  ├─ src/geocedg/
│  └─ tests/
├─ tools/
│  ├─ agent/
│  ├─ build/
│  ├─ release/
│  ├─ dxf/
│  ├─ benchmark/
│  └─ upstream/
├─ packaging/
│  ├─ common/
│  ├─ windows/
│  ├─ macos/
│  └─ linux/
├─ .github/
│  ├─ prompts/
│  │  ├─ canonical/
│  │  ├─ tasks/
│  │  └─ reviews/
│  └─ workflows/
├─ ai-shell/
│  └─ prompts/
│     ├─ ask.md
│     ├─ plan.md
│     ├─ verify.md
│     ├─ refactor.md
│     └─ architect.md
├─ docs/
│  ├─ architecture/
│  ├─ adr/
│  ├─ licensing/
│  ├─ research/
│  ├─ roadmap/
│  ├─ upstream/
│  └─ validation/
├─ tests/
│  ├─ geometry/
│  ├─ spatial/
│  ├─ projections/
│  ├─ visibility/
│  ├─ regression/
│  ├─ integration/
│  └─ golden/
├─ benchmarks/
│  ├─ kernel/
│  ├─ rendering/
│  └─ models/
└─ artifacts/                      # generado; ignorado por Git
```

G0–G5 adoptaron una estructura incremental y más pequeña: el contrato del
producto reside en `apps/geocedg/application-profile.yml`; los puntos Java de
perfil, launcher e integración permanecen localizados en los módulos shared y
Desktop existentes; las especificaciones están agrupadas por capacidad bajo
`geocedg/specs/`; los recursos legacy se preservan en `models/legacy/`; y la
automatización propia se distribuye entre `tools/agent/`, `tools/bootstrap/`,
`tools/benchmark/`, `tools/legacy/` y `tools/release/`. El packaging validado es
exclusivamente Windows y reside en `packaging/windows/`; no se han creado aún
clientes Python, macOS o Linux. Esta estructura adoptada prevalece sobre los
directorios hipotéticos del árbol anterior y solo debe ampliarse cuando una fase
aprobada lo necesite.

---

## 7. Gestión de las adiciones CeDG no permanentes

Las herramientas actuales no deben incorporarse directamente a la barra estable. Se propone:

### 7.1 Paquete de herramienta

Cada herramienta o grupo tendrá:

```text
models/legacy/<identificador>/
├─ model.ggb o tool.ggt
├─ manifest.yml
├─ README.md
├─ expected/
└─ screenshots/            # solo evidencia, no autoridad
```

### 7.2 Manifiesto mínimo

```yaml
id: cedg.example
maturity: legacy
source: original-location-or-publication
loaded_by_default: false
inputs: []
outputs: []
validity_domain: ""
known_degeneracies: []
reference_models: []
expected_metrics: {}
license: ""
```

### 7.3 Estados

- `legacy`: conservación y caracterización;
- `research`: experimento activo;
- `experimental`: integrado bajo feature flag;
- `stable`: API y comportamiento aprobados;
- `deprecated`: conservado por compatibilidad.

### 7.4 Laboratorio CeDG

El perfil GeoCeDG incluirá un modo de laboratorio que cargue paquetes experimentales. De este modo se conserva la flexibilidad de GeoGebraScript y las herramientas de usuario sin convertirlas en comandos permanentes.

---

## 8. Frontend inicial

### 8.1 Estrategia

G2 creó un perfil `GeoCeDG` basado en la infraestructura `AppConfig`, con:

- identidad de producto, launcher y namespace de preferencias propios, conservando
  el `app_code` de serialización Classic por compatibilidad;
- perspectiva inicial;
- distribución de paneles;
- base explícita para filtros de comandos futuros, sin filtro activo en G2;
- seis grupos conservadores de toolbar sin operaciones geométricas nuevas;
- branding textual provisional y recursos propios mínimos;
- acceso opcional a una perspectiva Classic para diagnóstico.

No conviene borrar funciones de GeoGebra. Es preferible ocultarlas en el perfil GeoCeDG y conservarlas en el modo diagnóstico, facilitando validación y sincronización upstream.

### 8.2 Arquitectura objetivo de barra

1. Construcción y selección
2. Proyecciones diédricas
3. Cambios de plano, giros y abatimientos
4. Primitivas e incidencia
5. Curvas y superficies
6. Intersecciones y Locus
7. Desarrollos y verdaderas magnitudes
8. Medición y validación
9. Herramientas CeDG
10. Importación y exportación

La lista anterior sigue siendo una arquitectura objetivo para fases posteriores;
no describe la toolbar reducida actualmente visible. G2 implementó únicamente
los grupos seguros que podían sostenerse sin cambiar semántica ni anticipar
herramientas CeDG.

### 8.3 Fuente de verdad adoptada

La fuente adoptada es `apps/geocedg/application-profile.yml`, validada contra el
contrato UI. Un adaptador la traduce a la cadena de modos de GeoGebra; no se
mantienen varias cadenas manuales divergentes. Véanse el
[ADR 0001](../adr/0001-geocedg-product-profile.md), la
[especificación del perfil](../../geocedg/specs/ui/application-profile.md) y el
[informe G2](../validation/g2_frontend_foundation_report.md).

---

## 9. Packaging e instalador propio

La propuesta inicial recomendó `jpackage` por su runtime autocontenido y por la
posibilidad de generar instaladores nativos. G4/G4R concretaron y validaron el
siguiente pipeline para Windows:

```text
installDist
-> filtro determinista de binarios nativos Windows
-> jpackage app-image
-> ZIP autocontenido / MSI / EXE
-> manifest, hashes y SBOM
```

La asociación nativa `.cedg` se incluye solo en MSI/EXE; `.ggb` no se reclama. El toolchain validado utiliza
JDK 25 con `jpackage`, .NET SDK y WiX Toolset 5.0.2. Linux y macOS no están
validados ni deben presentarse como plataformas soportadas. El perfil por
defecto del repositorio es `INTERNAL` y etiqueta sus outputs
`INTERNAL EVALUATION — NOT FOR REDISTRIBUTION`; el perfil `NC` etiqueta los
suyos `NON-COMMERCIAL DISTRIBUTION — PROFILE NC`.

`PACKAGING TECHNICAL STATUS = PASS`; PROFILE NC está aprobado (`PRE-G9B-D1`) y se empaqueta como
perfil `NC` (`PRE-G9B-P1`); PROFILE COMMERCIAL no está autorizado. Construir un paquete, `INTERNAL` o
`NC`, no es publicar una release pública, que requiere una decisión autoral separada. Véanse el
[ADR 0004](../adr/0004-standalone-windows-packaging.md), la
[especificación Windows](../../geocedg/specs/packaging/windows-packaging.md) y el
[informe G4](../validation/g4_standalone_packaging_report.md).

El primer instalador no debe reutilizar el instalador oficial de GeoGebra ni sus recursos de marca.

---

## 10. Sistema de prompt files y capa operativa

### 10.1 Autoridades

- `AGENTS.md`: reglas duraderas del repositorio;
- `.github/prompts/canonical/`: prompts comunes;
- `.github/prompts/tasks/`: solicitudes ejecutables;
- `.github/prompts/reviews/`: auditorías;
- `ai-shell/prompts/`: perfiles breves;
- `tools/agent/`: autoridad ejecutable.

Los prompts no deben duplicar especificaciones. Deben referenciarlas.

### 10.2 Plantilla de tarea

```markdown
# Objective

# Authority and evidence hierarchy

# Scope

# Explicitly forbidden scope

# Architectural placement

# Required design/specification

# Geometric invariants and degeneracies

# Compatibility and serialization

# Required tests and commands

# Required artifacts

# Stop conditions
```

### 10.3 Autoridad ejecutable adoptada

La autoridad ejecutable viva es `tools/agent/verify.ps1` junto con el registro
tipado y sus schemas. Sus perfiles canónicos son `STATIC`, `INFRA_UNIT`,
`WORKSTATION`, `OPERATIONAL`, `DEV`, `PHASE`, `INTEGRATION` y `FINAL`.
`COMPOSED` se conserva como alias histórico de `INTEGRATION`; `FULL` y
`FullTests`, como aliases históricos de `FINAL`. La aceptación técnica, los
diagnósticos y la aprobación autoral son estados distintos. Esta reconciliación
`AUTHOR_DIRECT` no ejecuta ningún perfil ni crea selecciones futuras de fase.

Los verificadores de capacidad permanecen subordinados y se incorporan solo al
existir una fase que los justifique. A cierre de G5, la estructura histórica
relevante era:

```text
tools/agent/
├─ verify.ps1
├─ verify-baseline.ps1
├─ verify-operational.ps1
├─ verify-frontend.ps1
├─ verify-legacy.ps1
├─ verify-packaging.ps1
└─ verify-dxf.ps1
```

El onboarding reside separadamente en `tools/bootstrap/bootstrap-windows.ps1` y
los benchmarks en `tools/benchmark/run.ps1`. Los informes resumen evidencia; no
sustituyen el resultado de los verificadores.

---

## 11. Diseño de `Locus V2`

> **Antecedente conceptual, no implementación actual.** La
> [caracterización G6A](g6_locus_v2_plan.md), su
> [modelo semántico](../architecture/locus_v2_semantic_model.md), el
> [contrato normativo](../../geocedg/specs/locus/locus-v2-semantics.md) y
> [ADR 0006 Accepted](../adr/0006-parallel-locus-v2-semantic-entity.md)
> superseden cualquier detalle incompatible de esta formulación histórica.

## 11.1 Definición

Sea el dominio del objeto conductor:

\[
\Omega = \bigcup_{j=1}^{m} I_j,
\]

y sea la construcción dependiente:

\[
F_j : I_j \setminus D_j \rightarrow \mathbb{R}^{2}.
\]

Entonces:

\[
L = \bigcup_{j=1}^{m} F_j(I_j \setminus D_j).
\]

Históricamente, los intervalos \(I_j\) se describieron aquí como componentes o
ramas orientadas. El contrato normativo G6 ya no identifica ambos conceptos:
una rama es una solución constructiva semántica y su subconjunto válido puede
tener varios componentes separados por \(D_j\).

La lista de puntos mostrada en pantalla es solo una aproximación de \(L\).

## 11.2 Componentes internas

```text
LocusDefinition2D
  ├─ driver/domain
  ├─ branches and orientation
  ├─ invalid intervals
  └─ dependency provenance

LocusEvaluator2D
  ├─ evaluate(branch, parameter)
  ├─ derivative/tangent if available
  └─ symbolic/analytic metadata

LocusMetricIndex
  ├─ adaptive world-space partition
  ├─ cumulative length
  ├─ error estimates
  ├─ branch bounding boxes
  └─ spatial index

LocusRenderCache
  └─ viewport-specific tessellation

LocusIntersectionSolver
  └─ candidate isolation and parameter refinement
```

La caché de render no puede ser usada como autoridad métrica.

## 11.3 Longitud

Para una rama absolutamente continua:

\[
s_j(a,b)=\int_a^b \|F'_j(\omega)\|\,d\omega.
\]

Casos:

- derivada e integral analíticas disponibles: solución analítica/simbólica;
- derivada evaluable: cuadratura adaptativa;
- solo evaluación puntual: subdivisión adaptativa con estimación de error;
- discontinuidad o rama no acotada: longitud parcial o estado indefinido explícito.

### Superficie experimental disponible

```text
LocusLength(L)
LocusLength(L, A, B)
LocusLength(L, A, B, "direction", "boundary", "same-position")
```

El recorrido predeterminado usa `"forward","strict","zero-length"`. `Length`
devuelve un número cuando el resultado admite uso numérico. Las opciones
implementadas están en el [contrato métrico](../../geocedg/specs/locus/locus-v2-metrics.md)
y en la [guía de usuario](../user/geocedg_user_guide.md).

### Ambigüedades obligatorias

- curva cerrada: recorrido orientado, con ciclo completo explícito cuando procede;
- auto-intersección: un punto geométrico puede tener varios parámetros;
- varias ramas: A y B deben identificar rama;
- puntos arbitrarios: no se proyectan silenciosamente;
- punto creado sobre Locus: conserva rama y parámetro;
- dominio infinito: la longitud total puede no existir.

## 11.4 Intersecciones

Para un objeto implícito \(G(x,y)=0\):

\[
h_j(\omega)=G(F_j(\omega))=0.
\]

Para otro objeto paramétrico \(Q(v)\):

\[
F_j(\omega)-Q(v)=0.
\]

### Algoritmo

1. detección gruesa con cajas por rama/BVH;
2. aislamiento de candidatos;
3. refinamiento en los parámetros originales;
4. verificación del residuo;
5. clasificación: transversal, tangente, múltiple, solapada;
6. asignación de identidad dinámica estable.

No basta buscar cambios de signo: una tangencia puede tener raíz de multiplicidad par.

### Fases

- L1: recta, segmento, semirrecta, circunferencia y cónica;
- L2: función y curva implícita;
- L3: locus-locus y `Path` genérico;
- L4: tramos coincidentes/solapados.

## 11.5 Compatibilidad

- feature flag `cedg.locus.v2`;
- modo legacy para ficheros anteriores;
- serialización de versión semántica;
- ejecución dual para diagnóstico;
- migración documentada;
- ninguna variación silenciosa de resultados.

## 11.6 Pruebas

### Geometría analítica

- recta y segmento;
- circunferencia;
- elipse;
- parábola;
- curva trascendente;
- cúspide;
- lazo y auto-intersección;
- varias ramas;
- discontinuidad;
- tangencia casi doble;
- solape;
- rama no acotada.

### Modelos CeDG

- mordedura/penetración cono-cilindro;
- iluminación focal de esfera;
- desarrollo de cono oblicuo por curva soporte esférica;
- codos cilíndricos y cónicos con número discreto de virolas;
- helicoide desarrollable;
- convoluta con zonas propias y no propias.

### Invariantes

- independencia de zoom, DPI y tamaño de ventana;
- determinismo;
- longitud acumulada monótona;
- residuo de intersección dentro de tolerancia;
- identidad estable mientras no cambie la topología;
- invalidación correcta de cachés;
- fallo explícito en degeneraciones.

---

## 12. Exportación DXF

### Decisión adoptada en G5

La exportación permanece fuera del kernel y consume una representación neutral
de solo lectura. La frontera implementada es:

```text
GeoElement
-> GeoElementGeometryExportAdapter
-> GeometryExportModel
-> DxfExporter
-> ASCII DXF AC1015
```

El exportador no resuelve ni reinterpreta geometría. G5 exporta la construcción
2D completa mediante una API independiente de los diálogos Desktop, con unidad
DXF `UNITLESS`, coordenadas de modelo invariantes frente al zoom y normalización
determinista de layers y estilos soportados.

### Alcance G5 validado

- representación exacta: puntos, segmentos, rectas, semirrectas,
  circunferencias, arcos circulares, elipses, arcos elípticos, polígonos y
  polilíneas;
- no soportado en G5: parábolas, hipérbolas, curvas generales, texto y `Locus`
  legacy;
- sin recorte implícito por viewport y sin aproximaciones silenciosas.

La propuesta inicial de exportar un `Locus` general como curva paramétrica o
polilínea adaptativa queda **superseded by
[ADR 0005](../adr/0005-neutral-2d-geometry-export.md)**. El `Locus` legacy no
constituye una autoridad geométrica independiente de su muestreo y G5 no lo
exporta. La futura exportación de locus deberá consumir la semántica aprobada de
`Locus V2`; toda representación aproximada deberá declarar expresamente su
naturaleza, tolerancia y error.

La variante, los mappings, pérdidas de estilo, invariantes y tipos no soportados
están definidos en la
[especificación G5](../../geocedg/specs/export/geometry-export-foundation.md) y
registrados en el
[informe de validación G5](../validation/g5_native_2d_dxf_export_report.md).

---

## 13. Semántica espacial CeDG y proyecciones canónicas

Esta capacidad constituye una extensión estructural de CeDG y debe preceder al DSL. La prueba de concepto existente asocia vistas y objetos mediante listas y eventos JavaScript; GeoCeDG debe transformar esa idea en objetos y relaciones nativas, tipadas, serializables y dependientes del kernel.

### 13.1 Entidades mínimas

```text
SpatialObject3D
├─ stableId y semanticVersion
├─ tipo geométrico y dimensionalidad
├─ parámetros y dominio de validez
├─ dependencias constructivas
├─ estado exacto/numérico/discreto
├─ ProjectionSet
└─ definición primitiva o composición espacial

ProjectionFrame
├─ stableId
├─ plano y triedro de referencia
├─ operador de proyección
├─ tipo de proyección
└─ unidades y orientación geométrica

ProjectionBinding
├─ spatialObjectId
├─ projectionFrameId
├─ uno o varios GeoElement 2D
├─ rol: defining | derived | auxiliary | analysis | presentation
├─ correspondencia paramétrica/topológica
├─ procedencia constructiva
└─ validez y degeneraciones

CanonicalProjectionCertificate
├─ schemaId y versión
├─ conjunto de bindings usados
├─ predicados de suficiencia
├─ predicados de no degeneración
├─ ambigüedades y equivalencias permitidas
└─ revisión del grafo para la que es válido
```

La identidad espacial será `SpatialObject3D`. Las proyecciones serán representaciones geométricas de primer nivel vinculadas a esa identidad, no simples etiquetas ni objetos 2D visualmente coincidentes.

### 13.2 Definición formal de suficiencia

Sea \(X_T\) el espacio de configuraciones válidas de un tipo geométrico \(T\), y sea un conjunto de operadores de proyección conocidos

\[
\Pi = \{\pi_1,\ldots,\pi_k\}.
\]

La aplicación conjunta es

\[
\Phi_{T,\Pi}:X_T\rightarrow Y_1\times\cdots\times Y_k,
\qquad
\Phi_{T,\Pi}(x)=\bigl(\pi_1(x),\ldots,\pi_k(x)\bigr).
\]

Un conjunto de proyecciones será **canónico y definitorio** para \(T\) en un dominio \(U\subseteq X_T\) cuando:

1. sea completo: \(\Phi_{T,\Pi}(x)=\Phi_{T,\Pi}(y)\) implique \(x\sim_T y\), donde \(\sim_T\) representa únicamente las equivalencias geométricas expresamente admitidas;
2. exista un procedimiento constructivo de reconstrucción \(R_{T,\Pi}\) sobre los datos válidos;
3. la reproyección de \(R_{T,\Pi}\) sea coherente con las proyecciones de entrada;
4. se satisfagan los predicados de no degeneración y correspondencia del esquema;
5. la reconstrucción y sus restricciones formen parte del grafo de dependencias CeDG.

Para objetos con topología discreta, la suficiencia se evaluará dentro de una clase topológica declarada. No se aceptará una reconstrucción que cambie silenciosamente de rama, conectividad u orientación.

### 13.3 Proyecciones canónicas de primitivas

La fase empezará con esquemas tipados, no con una regla universal basada solo en el número de vistas.

- **Punto.** Dos proyecciones ortogonales en planos no paralelos, con triedros conocidos y correspondencia explícita, definen el punto.
- **Recta.** Deben existir vistas y correspondencias suficientes para reconstruir posición y dirección. Si una recta es de punta a un plano, su proyección sobre ese plano degenera en un punto; ese binding conserva valor representativo, pero no puede ser la única proyección direccional definitoria. El esquema exigirá otra vista no colapsada o una primitiva equivalente que aporte la dirección perdida.
- **Plano.** Se definirá mediante primitivas suficientes —por ejemplo, tres puntos no colineales o dos rectas incidentes— y sus bindings canónicos; no mediante una silueta sin correspondencia espacial.
- **Circunferencia, cónica y curvas espaciales.** Se preferirá su definición por centro, plano, radio, focos, directrices, generatrices u otras primitivas constructivas. Dos curvas proyectadas solo definen una curva 3D cuando existe correspondencia entre puntos; un parámetro común, especialmente el proporcionado por Locus V2, constituye una correspondencia válida.
- **Esfera, cilindro, cono y cuádricas.** Sus esquemas canónicos se basarán en los elementos geométricos que las determinan: centro, eje, vértice, directriz, radio, secciones o parámetros equivalentes. Las curvas de contorno serán proyecciones derivadas, no necesariamente la definición primaria.

Cada tipo tendrá un `CanonicalProjectionSchema<T>` versionado con precondiciones, degeneraciones y procedimiento inverso.

### 13.4 Objetos compuestos, superficies y sólidos

GeoCeDG no debe copiar un flujo CAD de extrusión/booleanas como fundamento. Se propone un **modelo de frontera proyectiva CeDG**, construido en tres niveles:

1. **Primitivas y curvas espaciales**, definidas por construcciones y bindings canónicos.
2. **Superficies y caras**, donde cada cara contiene una superficie soporte, bucles de contorno orientados, incidencias y sus proyecciones asociadas.
3. **Objeto compuesto o sólido**, definido por una agregación jerárquica de componentes y, cuando proceda, por una frontera cerrada, orientada y topológicamente válida.

```text
ProjectiveBoundaryObject3D
├─ components: SpatialObject3D[]
├─ vertices / spatial curves / edges
├─ faces
│  ├─ supportingSurface
│  ├─ orientedBoundaryLoops
│  ├─ projectionBindings
│  └─ validityDomain
├─ adjacency and incidence relations
├─ orientation / inside-outside policy
└─ closure and manifold diagnostics
```

Esta estructura toma de B-Rep la utilidad de vértices, aristas, caras y orientación, pero conserva como autoridades CeDG las construcciones, las dependencias y las proyecciones enlazadas. Las operaciones CSG podrán añadirse después como procedimientos constructivos, nunca como sustitución automática de esa trazabilidad.

Un objeto complejo será canónico cuando lo sean sus primitivas definitorias y, además, sean suficientes sus relaciones de incidencia, orientación, correspondencia de bordes y topología. La mera coincidencia visual de contornos no será una prueba de identidad.

### 13.5 Flujo dinámico y compatibilidad

El flujo deberá ser bidireccional en sentido semántico, aunque no necesariamente editable en ambos sentidos durante la primera implementación:

```text
proyecciones definitorias
    -> reconstrucción/actualización de SpatialObject3D
    -> validación y certificado
    -> generación de proyecciones derivadas
    -> comparación de coherencia
```

Reglas:

- cambios en cualquier proyección definitoria propagan al objeto y a las proyecciones derivadas;
- una vista degenerada cambia el estado del certificado, no elimina silenciosamente el objeto;
- una contradicción entre vistas produce `INCONSISTENT_PROJECTIONS` con diagnóstico;
- una definición insuficiente produce `UNDERDETERMINED`;
- varias soluciones admisibles producen `AMBIGUOUS`, salvo que el esquema incorpore una regla constructiva que seleccione una rama;
- los ficheros heredados permanecen sin asociaciones hasta que exista una migración o asociación explícita;
- los vínculos se serializan por identificadores estables, nunca por etiquetas visibles.

La primera versión puede ofrecer edición autoritativa desde las proyecciones canónicas y tratar la vista 3D como derivada. La edición 3D bidireccional se estudiará después, cuando exista una política no ambigua de propagación hacia las construcciones CeDG.

### 13.6 API interna propuesta

Nombres provisionales, sujetos a inspección del código real:

```text
SpatialObject3D
ProjectionFrame
ProjectionBinding
ProjectionAssociationService
CanonicalProjectionSchema<T>
CanonicalProjectionValidator
SpatialReconstructionService
ReprojectionService
SpatialCompositionBuilder
ProjectiveBoundaryObject3D
ProjectionConsistencyReport
```

La prueba de concepto previa con `ListAssociations3DViews`, `ObjectViewCouple` y listeners JavaScript se conservará como evidencia de investigación y caso de regresión, no como API final.

### 13.7 Validación de G9

Casos mínimos:

- punto general y punto sobre plano de proyección;
- recta general y recta de punta a cada plano;
- plano general y plano proyectante;
- circunferencia en plano general;
- curva espacial con parámetro común en dos proyecciones;
- tetraedro reconstruido desde vistas ortográficas;
- cilindro y cono definidos por primitivas;
- objeto compuesto con caras y orientación;
- cambios dinámicos que atraviesan una degeneración;
- contradicción deliberada entre vistas;
- serialización y reapertura sin pérdida de identidad.

Propiedades exigidas:

- reconstrucción–reproyección dentro de tolerancia;
- independencia de zoom y DPI;
- identidad estable mientras no cambie la topología;
- diagnóstico explícito de suficiencia, ambigüedad y degeneración;
- determinismo;
- compatibilidad con el grafo de dependencias;
- ausencia de inferencias basadas solo en nombres, etiquetas o proximidad visual.

---

## 14. Capacidades posteriores a la semántica espacial

### 14.1 Capas mejoradas

La capa actual de GeoGebra es insuficiente como sistema de organización técnica. GeoCeDG debe incorporar un modelo jerárquico y serializable con:

- grupos y subcapas;
- nombre, rol y orden explícitos;
- visibilidad por vista;
- bloqueo de selección y edición;
- indicadores `print`, `export` y `construction`;
- estilos y filtros por rol;
- estados de capa guardables;
- compatibilidad con la capa numérica heredada.

Roles iniciales: `reference`, `construction`, `auxiliary`, `result`, `hidden`, `dimension`, `annotation`, `layout` y `experimental`.

La pertenencia a una capa no cambia la existencia geométrica ni la validez del objeto. Se distinguirán tres conceptos: existencia, visibilidad geométrica y visibilidad de interfaz.

### 14.2 Zoom, navegación y sistemas de escala extendidos

Debe separarse rigurosamente:

```text
coordenadas del modelo
!= transformación de la vista
!= escala de dibujo
!= escala física de impresión
```

Funciones objetivo:

- zoom centrado en el cursor;
- factor común y teclas configurables para zoom inmediato de entrada/salida
  anclado en el cursor vigente o en el centro real de la vista;
- `ZoomPrevious`, `FitSelection`, `FitLayer` y vistas nombradas; el
  `ZoomWindow` básico requerido por el workspace Construction se adelanta a
  G9U1 mediante el seam de rectángulo de vista existente;
- navegación precisa por teclado;
- perfiles de escala muy grandes o muy pequeños;
- conservación del centro y escala por vista;
- ausencia de influencia del zoom en métricas, intersecciones o certificados canónicos.

### 14.3 Visibilidad propia en proyecciones

No se reducirá a ocultar objetos completos. Para una dirección de proyección, el motor debe poder particionar una curva o arista en subdominios:

```text
VISIBLE | HIDDEN | SILHOUETTE | COINCIDENT | AMBIGUOUS
```

La visibilidad depende de la geometría espacial, las caras orientadas y la dirección de proyección. Por ello se implementará en un servicio compartido Java conectado al modelo espacial de G9. La salida será una `VisibilityPartition` con puntos de transición, residuos/tolerancias y procedencia. La GUI solo aplicará estilos a esa partición.

Se empezará por poliedros y superficies primitivas, y se ampliará después a superficies y loci espaciales generales.

### 14.4 Conversión a la vista 3D

La primera versión será unidireccional:

```text
SpatialObject3D CeDG -> adaptador -> objetos/vista 3D de GeoGebra
```

La vista 3D será una representación derivada y diagnóstica. La prueba de coherencia consistirá en reproyectar el objeto mostrado en 3D y comparar el resultado con sus bindings canónicos. La cobertura se ampliará desde puntos, rectas y planos a curvas, superficies y objetos compuestos.

No se mantendrán dos verdades geométricas independientes. La edición directa de la vista 3D quedará deshabilitada o limitada hasta que exista una política de actualización inequívoca hacia las construcciones CeDG.

### 14.5 Hojas, PDF y formatos gráficos

Se añadirá un espacio de presentación separado del espacio del modelo:

```text
DrawingSheet
├─ tamaño físico y orientación
├─ marco y cajetín
├─ unidades y escala
├─ Viewport[]
├─ estilos de impresión
├─ capas incluidas
└─ metadatos de publicación
```

La salida PDF deberá respetar exactamente el tamaño físico de la hoja y del marco, con geometría vectorial siempre que sea posible. Las pruebas comprobarán `MediaBox`, márgenes, escala y longitudes físicas conocidas. Se incorporarán además SVG y PNG de alta resolución; DXF permanece en G5 como exportación geométrica. Otros formatos se añadirán mediante adaptadores, no mediante lógica duplicada.

### 14.6 Rendimiento y escalabilidad

El rendimiento no se pospone hasta la última puerta. Desde G0 se registrarán benchmarks y cada fase tendrá presupuesto de regresión. La fase final de optimización solo aplicará cambios sustentados por perfiles.

Métricas mínimas:

- tiempo de arranque;
- latencia de actualización del grafo;
- evaluación y teselación de Locus V2;
- intersecciones;
- reconstrucción/reproyección 3D;
- visibilidad;
- render 2D/3D;
- serialización;
- memoria y tamaño de cachés.

La optimización priorizará, según evidencia: invalidación incremental, cachés por revisión del grafo, índices espaciales, reducción de objetos temporales, evaluación perezosa y partición segura de tareas. No se introducirá C++ ni paralelismo complejo sin demostrar primero un cuello de botella estable y un contrato claro de integración.

G10R medirá específicamente el pipeline de estudios: coste por candidato,
recomputaciones del DAG, ausencia de render y efectos laterales, memoria,
cancelación, determinismo y cachés acotadas por revisión coherente. G16 conserva
la responsabilidad distinta de optimizar el sistema completo sobre todos los
benchmarks acumulados. La optimización matemática de un diseño en G10 no es
optimización de rendimiento del software.

---

## 15. Roadmap por puertas

### Panorama G0–G16

Esta tabla es una síntesis de navegación. Los estados y condiciones detallados
de las secciones siguientes, las especificaciones y los ADR aceptados siguen
siendo la autoridad aplicable.

| Programa | Alcance resumido | Estado de alto nivel |
|---|---|---|
| G0 | Línea base | `PASS` |
| G1 | Autoridad operacional y onboarding | `PASS` |
| G2 | Frontend y perfil GeoCeDG | `PASS` |
| G3 | Integración legacy controlada | `PASS` |
| G4 | Packaging | `TECHNICAL PASS`; redistribución pública `BLOCKED` por licencia/assets en su cierre; PROFILE NC aprobado después por `PRE-G9B-D1`/`P1` y publicado desde 1.2.0; COMMERCIAL no autorizado |
| G5 | Fundación DXF nativa/read-only | `PASS`; capacidad experimental |
| G6 | Entidad semántica y kernel Locus V2 | `PASS`; capacidad experimental |
| G7 | Métricas Locus V2 | `PASS` |
| G8 | Intersecciones Locus V2 | `PASS — AUTHOR APPROVED` |
| G9 | Semántica espacial/proyecciones e integración pública Locus/Spline/producto | `IN PROGRESS`; G9U1 y track post-U1 cerrados, tracks pre-G9B (S/D/P, R, CU y MAINT) cerrados, G9B/G9C no autorizadas y cierre global pendiente |
| G10 | Estudios, optimización, DSL y workbench | G10P `PASS — AUTHOR APPROVED — PLANNING ONLY`; producto no autorizado hasta el cierre global G9 |
| G11 | Capas y estados de vista | `PENDING — REVISED FUTURE SCOPE`; cortes acotados de capa numérica plana entregados por `PRE-G9B-R6-plus` (A-1, A-2, C), que no son una jerarquía; reconciliación de alcance preparada el 2026-10-15 ([informe](../architecture/pre_g9b_r6_plus_g11_g12_g15_roadmap_reconciliation.md)) y alcance futuro revisado por decisión autoral de `PRE-G9B-R7` ([paquete de revisión](../architecture/pre_g9b_r7_g11_g12_g15_roadmap_review.md)) |
| G12 | Navegación, zoom y escalas extendidas | `PENDING — REVISED FUTURE SCOPE`; slice A7 `PASS — AUTHOR APPROVED` y cortes de unidades y escala física (D0, D1, C), resto de G12 no autorizado; reconciliación de alcance preparada el 2026-10-15 ([informe](../architecture/pre_g9b_r6_plus_g11_g12_g15_roadmap_reconciliation.md)) y alcance futuro revisado por decisión autoral de `PRE-G9B-R7` ([paquete de revisión](../architecture/pre_g9b_r7_g11_g12_g15_roadmap_review.md)) |
| G13 | Visibilidad geométrica | `PENDING` |
| G14 | Puente a vista 3D | `PENDING` |
| G15 | Hojas de dibujo, PDF y gráficos | `PENDING — REVISED FUTURE SCOPE`; cortes de exportación entregados (B, C, E3, POST-E2-P1-R2, F4-D); `IsoABorder != DrawingSheet`; reconciliación de alcance preparada el 2026-10-15 ([informe](../architecture/pre_g9b_r6_plus_g11_g12_g15_roadmap_reconciliation.md)) y alcance futuro revisado por decisión autoral de `PRE-G9B-R7` ([paquete de revisión](../architecture/pre_g9b_r7_g11_g12_g15_roadmap_review.md)) |
| G16 | Rendimiento y escalabilidad global | `PENDING` |

### Estado consolidado

| Puerta | Estado | Evidencia / condición |
|---|---|---|
| G0 | `PASS` | [Baseline](../validation/baseline_report.md) |
| G1/G1R | `PASS` | [G1](../validation/g1_operational_layer_report.md) y [G1R](../validation/g1r_repository_onboarding_report.md) |
| G2 | `PASS` | [Frontend foundation](../validation/g2_frontend_foundation_report.md) |
| G3 | `PASS` | [Controlled legacy integration](../validation/g3_controlled_legacy_integration_report.md) |
| G4/G4R | `TECHNICAL PASS` | [Packaging](../validation/g4_standalone_packaging_report.md); redistribución pública `BLOCKED` pendiente de licencia/assets en su cierre; PROFILE NC aprobado después por `PRE-G9B-D1`/`P1` y publicado desde 1.2.0; COMMERCIAL no autorizado |
| G5 | `PASS` | [Native 2D DXF export](../validation/g5_native_2d_dxf_export_report.md); feature integrada con estado experimental |
| G6A | `PASS — AUTHOR APPROVED` | [Informe G6A](../validation/g6a_locus_v2_characterization_report.md), [contrato normativo](../../geocedg/specs/locus/locus-v2-semantics.md) y [ADR 0006 Accepted](../adr/0006-parallel-locus-v2-semantic-entity.md) |
| G6B | `PASS` | [Informe G6B](../validation/g6b_locus_v2_kernel_report.md); entidad experimental interna, sin superficie pública |
| G6R | `PASS` | [Informe G6R](../validation/g6r_locus_v2_hardening_report.md); hardening, laboratorio developer-only y optimización de render medida |
| G7 | `PASS` | [G7A reejecutado](../validation/g7a_locus_v2_metric_characterization_report.md), [R1 acotado](../validation/g7a_r1_locus_v2_metric_refinement_report.md) y G7B `PASS — AUTHOR APPROVED`; spec normativa y ADR 0007 Accepted |
| G8 planning | `PASS — AUTHOR APPROVED` | [Plan G8](g8_locus_v2_intersections_plan.md); cerrado antes de G8A |
| G8A | `PASS — AUTHOR APPROVED` | [Informe y decisiones G8A](../validation/g8a_locus_v2_intersection_characterization_report.md); 65 probes test-private, referencias independientes, spec normativa y ADR 0008 Accepted, sin implementación productiva |
| G8B-R1 | `PASS — AUTHOR APPROVED` | [Refinamiento de admisibilidad local](../validation/g8b_r1_locus_v2_intersection_point_admissibility_report.md); Option B normativa, completitud global preservada, sin superficie pública ni Level C |
| G8B | `PASS — AUTHOR APPROVED` | [Núcleo interno y evidencia G8B](../validation/g8b_locus_v2_intersection_kernel_report.md); mínimo line/segment/ray/circle aprobado como implementación interna |
| G8C design | `PASS — AUTHOR APPROVED` | [Diseño G8C](g8c_locus_v2_extended_intersections_design.md); subdivisión G8C1/G8C2 aprobada; contratos de ambas fases normativos |
| G8C1 | `PASS — AUTHOR APPROVED` | Kernel interno tipado: cónicas no degeneradas, funciones reales explícitamente acotadas e implícitas polinómicas regulares; 38 pruebas focales |
| G8C2 | `PASS — AUTHOR APPROVED` | Kernel interno Locus V2 × Locus V2; 34 pruebas focales, evidencia y verificación canónica aprobadas |
| G8 | `PASS — AUTHOR APPROVED` | Arquitectura nativa 2D Locus V2 y cobertura tipada G8B/G8C1/G8C2 cerradas; capacidad todavía interna/experimental |
| G9P-R1 / G9P | `PASS — AUTHOR APPROVED` / `PASS — AUTHOR APPROVED` | [Plan integrado](../architecture/g9p_integrated_plan.md), seis especificaciones normativas, ADR 0010–0015 Accepted y [decisiones D1–D8](../validation/g9p_author_decisions.md); ninguna implementación productiva |
| G9O1 | `PASS — AUTHOR APPROVED` | Precedente operacional cerrado; no es dependencia semántica de G9A1 |
| G9A1 | `PASS — AUTHOR APPROVED` | Identidad/persistencia durable sin solving espacial cerrada; no autoriza A2 |
| G9A2 | `PASS — AUTHOR APPROVED` | Núcleo espacial y piloto projection-defined de punto cerrados; 64 pruebas focales y repetición determinista sin fallos; su cierre no autorizó A3 por sí solo |
| G9A3 | `PASS — AUTHOR APPROVED` | Hardening de ciclo de vida, migración explícita, copy closure, redefine y recuperación cerrados; completa el track G9A |
| G9A | `PASS — AUTHOR APPROVED` | Identidad/persistencia durable, piloto POINT y ciclo de vida/migración cerrados en G9A1–G9A3 |
| G9U0 | `PASS — AUTHOR APPROVED` | Superficie pública Locus V2 experimental, desactivada por defecto en su propio cierre y promovida después a default GeoCeDG por `PRE-G9B-P1`; 93 pruebas focales y repetición determinista sin fallos; candidato de 114 rutas preservado |
| G9U0-R1 | `PASS — AUTHOR APPROVED` | Hardening correctivo de preview, creación pública Desktop, handoff secuencial vacío y reconstrucción aislada de constantes canónicas; 6/6 pruebas R1, smoke manual autoral y autoridad compuesta completas |
| G9X1 | `PASS — AUTHOR APPROVED` | DXF extendido externo al kernel; 62/62 escenarios focales y 10/10 regresiones G5, repetición determinista, sidecar condicional obligatorio y escritura pareada validados; experimental y default-off en su propio cierre, promovido después a default GeoCeDG por `PRE-G9B-P1` bajo su gate independiente; no implementa DXF `SPLINE` exacto |
| G9U0-R2 planning/design | `PASS — AUTHOR APPROVED` | Autoridad normativa para la puerta pre-G9U1 de presentación/continuidad Locus V2 e identidad documental nativa `.cedg`; no afirma comportamiento implementado |
| G9U0-R2 implementation | `PASS — AUTHOR APPROVED` | El smoke original R2-L11 se conserva; corrección, 31+31, regresiones, gates auxiliares, composed y re-smoke autoral pasan; `selfApproved=false`, `authorApproved=true`, `passClaimed=true`; MSI/registro real `NOT_REQUESTED` |
| G9U0-R3 | `PASS — AUTHOR APPROVED` | Hardening frontend acotado: ciclo de vida del menú, invisibilidad Euclidian del auxiliar exacto y etiquetas compactas que desacoplan layout e identidad; conserva el smoke que halló el ancho y registra la corrección, reemplazo automatizado y re-smoke PASS; no cambia kernel/XML/identidad ni implementa markers |
| G9U0-R4 | `PASS — AUTHOR APPROVED` | Correctivo kernel acotado: determinismo > continuidad; selector durable de componente/germen enriquecido solo ante colisión con orientación, tipo de dominio, cardinalidad y fase/rango intrínseco; certificado topológico periódico adaptativo separado del selector, sin `span / 256`. Ledger v4 conserva claims dormant/quarantined y reactiva el mismo `GeoPoint` únicamente bajo el mismo selector actual; no auto-crea puntos. Se preservan tres fallos intermedios; los re-smokes finales de cuatro raíces y recurrencia/reactivación pasan. Autoridad 27+28+3 = 58 y 54 rutas/31 bajo `source/`; A/B deterministas y composed PASS; checkpoint `4ef2c9d` es evidencia pre-correctiva; `selfApproved=false`, `authorApproved=true`, `passClaimed=true` |
| G9U0-R5 | `PASS — AUTHOR APPROVED` | Siete formas ordinarias `Translate`/`Rotate`/`Reflect`/`Mirror`/`Dilate` crean un nuevo Locus V2 semántico con ID/DAG propios; Option A `k=0` conserva `FINITE`/`UNBOUNDED` y añade `COLLAPSED_IMAGE`; smoke dinámico aceptado con limitación de entrada libre G9A caracterizada; `selfApproved=false`, `authorApproved=true`, `passClaimed=true`; no autoriza G9U1 |
| G9S1 | `PASS — AUTHOR APPROVED` | Option B: `SplineV2` crea un nuevo `GeoLocusV2` semántico con dominio, spans y knots explícitos; Classic `Spline` permanece intacto; total/parcial scalar `Length` y autoridad rica `LocusLength` validadas; `selfApproved=false`, `authorApproved=true`, `passClaimed=true` |
| G9U0-R6 | `PASS — AUTHOR APPROVED` | Puerta kernel acotada entre G9S1 y G9U1: request geométrica transitoria -> resultado tipado con cero/uno/varios preimages -> selección explícita -> punto ordinario con address semántica editable en DAG. Incluye Locus V2, SplineV2 y transformadas R5, además del cruce periódico bidireccional/path-independent del mismo punto y el negativo unresolved sin mutación; no implementa `Path`, Point-tool/frontend ni comando paralelo. ADR 0019 está Accepted y la spec es normativa; `manualGuiSmoke=DEFERRED TO G9U1 BY DESIGN`, `kernelDiagnosticAcceptance=PASS`, `selfApproved=false`, `authorApproved=true`, `passClaimed=true` |
| G9U1 | `PASS — AUTHOR APPROVED` | Checkpoint post-R6 `00982e7e148a634cd57ed928f322774df267d5e3` inmutable; R1 publicado satisface la capacidad de pares certificada. El cierre autoral posterior sobre el SHA técnico revisado conserva 11 familias, 18 clusters, 110 acciones y 163 escenarios, sin autoaprobación. Los candidatos y smokes intermedios permanecen como historia, no como estado vigente |
| G9U1 Round 3 + presentación final | `HISTORICAL CANDIDATE — SUPERSEDED BY G9U1 AUTHOR CLOSEOUT` | Round 3 fue publicado en `56cf32c922baefeb30c7dff02dbdd5091107ea1a`; el checkpoint técnico `34ffdd9af5f94ded2765e7d495ee66543d4d751f` permanece inmutable. Sus requisitos y evidencia describen el camino al cierre posterior, no una reapertura de G9U1 |
| Post-G9U1 A1–A7 | `COMPLETE — AUTHOR APPROVED`; A1, A2, A3, A3-FRONTEND, A5, A6 y A7 `PASS — AUTHOR APPROVED`; A4 investigación/diseño completos y autor-aprobados | A7 conserva propiedad G12 y el track precedió la futura continuación G9B por decisión de ejecución, no por dependencia semántica; la extensión separada S1–S4/D1/P1 tiene diseño autor-aprobado |
| PRE-G9B-S1–S4 / D1 / P0 / P1 | `COMPLETE — AUTHOR APPROVED`; todas las puertas del track están `PASS — AUTHOR APPROVED`. La publicación de binarios, el tag y cualquier release siguen no autorizados | [Diseño pre-G9B](../architecture/pre_g9b_stabilization_deployability_design.md) aprobado en `1b7a7a43a3789d928f44d294364b159c14e6af59`, árbol `1700772eef774d79e6bd2c4d801476466ad996b6`: estabilización/DXF -> Text/property -> Text zoom -> tamaños de presentación -> licencias/assets/deployability -> promoción pública/1.0; orden autoral, no nueva dependencia semántica de G9B |
| PRE-G9B-R (R0–R7, GOV-R) y mini-track PRE-G9B-R6-plus | cerrados por el autor; `PRE-G9B-R7` `PASS — AUTHOR APPROVED` (2026-10-15) | Estados por fase en el [apéndice C](#apéndice-c-valores-de-las-filas-de-cabecera-hasta-la-versión-5115) y en sus registros; `PRE-G9B-R6-plus-G` fija la versión `1.1.0`; publicación `372da89f` con la etiqueta `geocedg-pre-g9b-r7-pass` ([registro de cierre R7](../validation/pre_g9b_r7_closeout_record.md)) |
| PRE-G9B-CU (CU0–CU10) | `CLOSED — AUTHOR APPROVED WITH EXPLICIT FINAL VERIFICATION EXCEPTION` (2026-11-11) | CU7 con cierre reducido; [registro de cierre CU10](../validation/pre_g9b_cu10_closeout_record.md) y [plan consolidado](../architecture/pre_g9b_cu_corrective_usability_plan.md) |
| PRE-G9B-MAINT (P0, primera y segunda ola, A-N2, INTEROP + INTEROP-UX-R1, DXF-BATCH + D-CHK) | cerrada por el autor; publicada en `main` `b834585f` (2026-12-01) | [Registro de estado 1.2.3-P0](../validation/geocedg_1_2_3_consolidated_status_record.md) §1–§2 y registros de cada incremento |
| Versiones publicadas | 1.2.0 (2026-11-19), 1.2.1 (2026-11-20), 1.2.2 (2026-11-23) y 1.2.3 (2026-12-02), PROFILE NC | [Registros de release](../releases/README.md) |
| GeoCeDG 1.2.3 | `PUBLISHED` (2026-12-02); candidato aprobado por el autor el mismo día | [Registro de publicación](../validation/geocedg_1_2_3_publication_record.md) y [registro de release](../releases/v1.2.3.release.json). Anterior: `CANDIDATE APPROVED BY THE AUTHOR — NOT PUBLISHED`;  [Registro de aprobación](../validation/geocedg_1_2_3_author_approval_record.md); la publicación exige una autorización separada |
| G9B / G9C | `DESIGNED — NOT AUTHORIZED` | Hard dependency `G9A3 -> G9B -> G9C`; el track post-U1 es un predecesor de ejecución seleccionado por el autor, no un gate semántico |
| G9U2 | `BLOCKED ON GLOBAL G9 APPROVAL` | Workspace de procedimientos diédrico solo tras `G9 PASS — AUTHOR APPROVED` |
| G9 spatial solving | `POINT PILOT — AUTHOR APPROVED` | G9A2 se limita a frames/sistemas/mapas/relaciones y reconstrucción projection-defined de punto; no hay primitivas generales, objetos compuestos ni autoridad 3D |
| G10P | `PASS — AUTHOR APPROVED — PLANNING/CHARACTERIZATION ONLY` | Corpus y dirección de estudios/optimización aprobados como planificación; no autoriza producto ni altera G9 |
| G10A/G10B/G10C1/G10C2/G10U/G10R | `PROPOSED — NOT AUTHORIZED — NOT STARTED` | Toda implementación espera `G9 PASS — AUTHOR APPROVED`, G10P aprobado y prompts separados |
| G11, G12, G15 | `PENDING — REVISED FUTURE SCOPE` | Cortes acotados entregados por `POST-G9U1-A7` y `PRE-G9B-R6-plus` sin mover su propiedad; ninguna `PASS` ni autorización; alcance futuro revisado por decisión autoral de `PRE-G9B-R7` (2026-10-15) ([paquete de revisión](../architecture/pre_g9b_r7_g11_g12_g15_roadmap_review.md)) |
| G13, G14, G16 | `NOT STARTED` | Conservan sus alcances y puertas posteriores; G16 sigue siendo rendimiento global |

Los estados `experimental` describen madurez de una capacidad, no una puerta
fallida. Un gate solo se marca `PASS` cuando satisface sus validaciones; un
blocker de alcance parcial debe quedar visible, como la redistribución pública
de G4.

### Reglas de mantenimiento y cierre documental

Este roadmap debe actualizarse cuando una fase cambie de estado, se subdivida o
modifique su alcance. Un ADR aceptado puede superseder una propuesta anterior y
el roadmap debe registrar esa supersesión. Las specs son la autoridad técnica
normativa de cada capacidad; los informes de validación son evidencia histórica
de ejecución; y la user guide describe las capacidades observables actuales.
Estas funciones documentales no deben convertirse en autoridades concurrentes.

Antes de que una fase pueda cerrarse como `PASS`, se debe revisar
`docs/user/geocedg_user_guide.md`. Si la fase cambia capacidades observables,
comandos de ejecución, instalación o workflow de usuario, la guía debe
actualizarse para reflejar los comandos, la interfaz, los manifiestos de
funciones, las capacidades disponibles, las limitaciones y el estado realmente
validados. El manual no debe anticipar como implementada ninguna capacidad que
siga pendiente en esta planificación.

## G0 - Gobierno, licencia y línea base

**Estado:** `PASS`

**Trabajo**

- crear fork y remotos;
- congelar SHA;
- reproducir build;
- mapear módulos;
- inventariar licencias;
- introducir `AGENTS.md`;
- crear `tools/agent/verify-baseline.ps1`;
- registrar una línea base inicial de rendimiento sin optimizar.

**Salida**

- build desktop reproducible;
- informe de línea base;
- matriz de licencias;
- mapa de extensiones 2D, 3D, vistas, capas y exportación;
- repositorio limpio;
- ninguna modificación funcional.

## G1/G1R - Esqueleto operativo y onboarding reproducible

**Estado:** `PASS`

**Trabajo**

- carpetas;
- prompt files;
- ADR;
- manifiestos de modelos;
- verificadores;
- CI básica;
- harness de benchmarks y modelos de estrés.

**Salida**

- flujo de agente reproducible;
- autoridad de fuentes definida;
- presupuestos de regresión inicialmente informativos;
- importación todavía no realizada.

## G2 - Perfil GeoCeDG y frontend

**Estado:** `PASS`

**Trabajo**

- launcher/config;
- perspectiva;
- toolbar desde manifiesto;
- recursos iniciales;
- modo Classic diagnóstico;
- feature flags.

**Salida**

- aplicación identificada como GeoCeDG;
- sin cambio semántico en el kernel;
- pruebas de arranque y layout.

## G3 - Herramientas heredadas no permanentes

**Estado:** `PASS`

**Trabajo**

- inventario de `.ggb`, `.ggt`, GGBScript;
- manifiestos;
- carga en laboratorio;
- métricas y casos degenerados.

**Salida**

- herramientas reproducibles y optativas;
- ninguna promoción automática a estable.

## G4/G4R - Packaging e instalador propio

**Estado:** `TECHNICAL PASS`; redistribución pública `BLOCKED` pendiente de
aprobación de licencia y assets

**Trabajo**

- `jpackage app-image`;
- EXE/MSI Windows;
- recursos propios;
- asociación de fichero;
- manifiesto/SBOM.

**Salida**

- instalación y desinstalación limpia;
- aplicación arranca sin instalación Java externa;
- no se usa instalador oficial.

## G5 - Infraestructura de exportación geométrica 2D y DXF

**Estado:** `PASS` (capacidad DXF `experimental`)

**Trabajo**

- representación neutral de solo lectura;
- adaptador GeoElement y servicio exportador independiente de la GUI;
- escritor ASCII DXF AC1015;
- layers, unidades y estilos con políticas explícitas;
- UI Desktop GeoCeDG y validación semántica del resultado.

**Salida**

- exportación reproducible de entidades 2D soportadas;
- tipos no soportados y pérdidas declarados sin aproximación silenciosa;
- invariancia frente al zoom y regresión estructural/geométrica.

## G6 - Locus V2

**Estado:** `G6 PASS`; G6A `PASS — AUTHOR APPROVED`; G6B `PASS`; G6R `PASS`

La [planificación ejecutable detallada](g6_locus_v2_plan.md) incorporó la
primera revisión del autor y G6A ejecutó la caracterización autorizada. La
segunda revisión aprobó el
[contrato normativo](../../geocedg/specs/locus/locus-v2-semantics.md), fixtures,
mediciones y mapa de impacto, y aceptó
[ADR 0006](../adr/0006-parallel-locus-v2-semantic-entity.md). El autor autorizó
después G6B mediante el prompt canónico endurecido y fijado por hash.

Los dos modelos de intersección cono-cilindro suministrados por el autor
reproducen el límite legacy con roles distintos. El modelo `TwoLevels` es el
control funcional (aproximadamente 125–127 ms). En el modelo patológico, el
estado previo a `Flatten` midió aproximadamente 31.9 ms; las tres creaciones de
tercer nivel tardaron aproximadamente 6.03, 5.95 y 5.67 s, terminaron
indefinidas al superar el guard legacy de 500 ms por paso y dejaron una
recomputación posterior de aproximadamente 21.0 s. La instrumentación muestra
que `AlgoLocusSliderND` actualiza por muestra un dependency slice con dos loci
interiores y dos `AlgoPerimeterLocus`, regenerando trabajo upstream. Esta causa
se limita a los artefactos medidos. Los originales están fijados por hash bajo
`models/legacy/`; no son autoridad semántica V2 ni están autorizados para
redistribución pública.

- **G6A — mathematical/semantic characterization and contract:** definición,
  parámetro semántico proporcionado por el provider, ramas/componentes válidos,
  degeneraciones, garantía numérica, composición anidada, clasificación,
  compatibilidad y diseño de validación; caracterización cerrada `PASS` sin
  implementación productiva del kernel.
- **G6B — minimal Locus V2 kernel implementation:** implementación mínima
  productiva pero interna/experimental. Añade clasificación V2 distinta,
  definiciones/ramas/evaluator, providers estrechos, algoritmos con dependencias
  normales, evaluación anidada recursiva con sesión compartida acotada y un
  drawable derivado. El fixture controlado demuestra tres niveles y mide
  también profundidad cinco sin regeneración upstream.
- **G6R — hardening and developer laboratory:** endurece value/lifecycle/session
  contracts, conserva los gates funcionales anidados, adopta teselación
  adaptativa exclusivamente visual tras medición, y añade un laboratorio
  opt-in con preferencias temporales. No registra comando, `Path`, XML,
  métrica, intersección ni UI pública.

El paquete incluye el
[modelo semántico](../architecture/locus_v2_semantic_model.md), el
[mapa de impacto upstream](../architecture/locus_v2_upstream_impact.md), la
[matriz de validación](../validation/g6_locus_v2_validation_matrix.md), el
[plan de benchmarks](../validation/g6_locus_v2_benchmark_plan.md) y el
[ADR 0006 Accepted](../adr/0006-parallel-locus-v2-semantic-entity.md). Las
secciones conceptuales previas de este roadmap siguen siendo material de
partida; la spec enlazada es la autoridad normativa. El resultado se documenta en el
[informe G6A](../validation/g6a_locus_v2_characterization_report.md) y el
[informe G6B](../validation/g6b_locus_v2_kernel_report.md). Existe una entidad
V2 productiva interna, pero no un comando, workflow de usuario, persistencia,
`Path`, métrica, intersección, exportación o comportamiento 3D. Classic y el
comando público `Locus[...]` de GeoCeDG continúan usando exclusivamente el
locus legacy.

G6R añade únicamente un workflow **developer-only** y explícito mediante
`tools/locus-v2/open-locus-v2-laboratory.ps1`; no cambia la disponibilidad
pública. Su arquitectura, API, trazabilidad y evidencia se registran en el
[mapa de implementación](../architecture/locus_v2_implementation.md), la
[referencia API](../developer/locus_v2_api.md), la
[matriz G6R](../validation/g6r_locus_v2_traceability_matrix.md) y el
[informe G6R](../validation/g6r_locus_v2_hardening_report.md).

## G7 - Métricas nativas Locus V2

**Estado:** `PASS — G7A AND G7B AUTHOR APPROVED`

El [paquete G7 restaurado](g7_locus_v2_metrics_plan.md) incorpora las decisiones
conceptuales revisadas por el autor. La
[spec métrica](../../geocedg/specs/locus/locus-v2-metrics.md) es normativa y el
[ADR 0007](../adr/0007-revision-scoped-locus-v2-metric-index.md) está Accepted.
G7A midió y el autor aceptó `LAZY_COMPONENT_REVISION` con
`DEDICATED_SHARED_OWNER`. Solo se comparte estado métrico inmutable de
componente; las contributions de ruta se derivan después. G7B implementa ahora
esa arquitectura como API productiva interna, sin superficie métrica pública.

### G7A - Caracterización métrica

**Estado:** `PASS — AUTHOR APPROVED`

**Trabajo reejecutado**

- medir tolerancias absolutas/relativas, integración, error y límites
  impropios con referencias independientes;
- auditar `GeoLocusMetricResult`, un `GeoClass` append-only y su lifecycle
  completo;
- comparar no-reuse, índice eager por revisión e índice lazy por componente;
- resolver participación numérica, admisibilidad escalar y efectos en Algebra
  View, algoritmos genéricos y CAS;
- ejecutar traces 1/10/100 y composición métrica anidada con contadores
  funcionales;
- ejecutar el refinement R1 con valores/errores sin sentinels, reutilización
  directa de `NumericGuarantee` G6, work ceilings independientes y ownership
  multi-consumer N=1/3/10/100;
- preparar spec, ADR y presupuestos G7B para revisión final de autor.

G7A usó únicamente probes/tests privados y evidencia versionada. El
[informe](../validation/g7a_locus_v2_metric_characterization_report.md), el
[informe R1](../validation/g7a_r1_locus_v2_metric_refinement_report.md), la
[API candidata](../developer/locus_v2_metric_api.md) y la
[trazabilidad](../validation/g7a_locus_v2_metric_traceability_matrix.md)
registran las 42 decisiones originales y 22 recomendaciones R1 aprobadas por el
autor, además de las tres normalizaciones API finales. Los 51 probes
test-private pasan; no se creó implementación productiva.

### G7B - Kernel métrico mínimo

**Estado:** `PASS — AUTHOR APPROVED`

Las puertas documentales se satisficieron antes de ejecutar G7B: G7A es
`PASS — AUTHOR APPROVED`, la spec es normativa y ADR 0007 está Accepted. El
kernel productivo interno aprobado implementa esta arquitectura:

```text
LocusMetricResult2D
    immutable semantic metric value

GeoLocusMetricResult
    GeoElement publishing the rich result in the normal kernel DAG

AlgoLocusMetricV2
    AlgoElement registering dependencies and updating GeoLocusMetricResult
```

Las operaciones `BetweenPositionsMetricQuery` y `TotalLocusMetricQuery` son
distintas. La primera usa un resolver de ruta con `FORWARD`, `REVERSE`,
`ZERO_LENGTH`/`FULL_CYCLE` y `STOP_AT_END`/`WRAP_TO_START`/`STRICT`; la segunda
suma una vez cada componente válido y un ciclo fundamental de cada rama
periódica, sin fabricar conexiones. La longitud usa variación total y
multiplicidad constructiva.

Desde el primer candidato G7B incluye valores cerrados sin sentinels,
`MetricErrorAmount2D` cerrado, traversal estructuralmente ausente en resultados
total, evidencia de error tipada y alineada con G6, work ceilings deterministas,
resultado rico en el DAG, lifecycle completo, keys completas, índice acotado,
owner compartido que conserva solo `LocusMetricComponentState2D`, eviction determinista, publicación P1 atómica,
exception safety, igualdad index ON/OFF y gates funcionales repetidos,
multi-consumer y anidados. Las 62 pruebas productivas y las tres pruebas del
laboratorio constituyen la evidencia focalizada aprobada por el autor; G7 queda
`PASS` sin ampliar la superficie pública.

El [modelo semántico](../architecture/locus_v2_metric_semantic_model.md), la
[arquitectura](../architecture/locus_v2_metric_architecture.md), la
[matriz](../validation/g7_locus_v2_metric_validation_matrix.md), el
[plan de benchmarks](../validation/g7_locus_v2_metric_benchmark_plan.md) y los
prompts [G7A](../../.github/prompts/tasks/g7a-locus-v2-metric-characterization.prompt.md)
y [G7B](../../.github/prompts/tasks/g7b-locus-v2-metric-kernel.prompt.md)
definen los gates.

**Frontera pública efectiva G7B**

- API Java interna;
- `GeoLocusMetricResult`;
- laboratorio developer-only;
- sin comando, cambios en `Length`/`Perimeter`, `Path`, XML, persistencia, 3D,
  G8 o G9.

```text
G7A-R1 = PASS — AUTHOR APPROVED
G7A = PASS — AUTHOR APPROVED
G7B = PASS — AUTHOR APPROVED
G7 = PASS
G7B CAPACITY 64 = PROVISIONAL NON-NORMATIVE IMPLEMENTATION DEFAULT
G8 PLANNING = PASS — AUTHOR APPROVED
G8A = PASS — AUTHOR APPROVED
G8B-R1 = PASS — AUTHOR APPROVED
G8B = PASS — AUTHOR APPROVED
G8 PRODUCTIVE IMPLEMENTATION = INTERNAL MINIMUM KERNEL — AUTHOR APPROVED
G8C DESIGN = PASS — AUTHOR APPROVED
G8C1 = PASS — AUTHOR APPROVED
G8C2 CONTRACT = NORMATIVE — AUTHOR APPROVED
ADR 0009 = ACCEPTED
G8C2 = PASS — AUTHOR APPROVED
G8 = PASS — AUTHOR APPROVED
HISTORICAL G8 CLOSEOUT SNAPSHOT (NOT THE CURRENT G9 STATE):
G9 DESIGN = AUTHORIZED — NOT STARTED
G9 IMPLEMENTATION = NOT AUTHORIZED — NOT STARTED
HISTORICAL G9 SNAPSHOT AT THIS CHECKPOINT (SUPERSEDED BY LATER CLOSEOUTS):
G9P DESIGN = PASS — AUTHOR APPROVED
G9A1 = PASS — AUTHOR APPROVED
G9A2 = PASS — AUTHOR APPROVED
G9A3 = PASS — AUTHOR APPROVED
G9A = PASS — AUTHOR APPROVED
G9U0 = PASS — AUTHOR APPROVED
G9U0-R1 = PASS — AUTHOR APPROVED
G9X1 = PASS — AUTHOR APPROVED
G9U0-R2 PLANNING / DESIGN = PASS — AUTHOR APPROVED
G9U0-R2 IMPLEMENTATION = PASS — AUTHOR APPROVED
G9U0-R3 = PASS — AUTHOR APPROVED
G9U0-R4 = PASS — AUTHOR APPROVED
authorDecision = INTRINSIC_SEMANTIC_PHASE_RANK_AUTHORIZED
historicalAuthorSmoke1 = FAILED_POINT_INVALIDATED_DURING_REGULAR_MOTION
historicalAuthorSmoke2 = IMPROVED_BUT_FOUR_SOLUTIONS_NOT_MATERIALIZABLE
historicalAuthorSmoke3 = TWO_ROOT_PASS_FOUR_ROOT_REGULAR_MOTION_FAILURE
manualAuthorFinalSmokeFourRoot = PASS
manualAuthorFinalSmokeReactivation = PASS
selfApproved = false
authorApproved = true
passClaimed = true
protectiveCheckpoint = 4ef2c9df433aec7c6385a488a02581358da83f60 (PRE_CURRENT_CORRECTION)
G9U0-R5 DESIGN = PASS — AUTHOR APPROVED
G9U0-R5 IMPLEMENTATION = PASS — AUTHOR APPROVED
G9S1 = PASS — AUTHOR APPROVED
G9U0-R6 = PASS — AUTHOR APPROVED
G9U1 = DESIGN CANDIDATE — PROTECTED / NOT AUTHORIZED
G9B / G9C = DESIGNED — NOT AUTHORIZED
G10 PRODUCTIVE IMPLEMENTATION = NOT AUTHORIZED — NOT STARTED
```

## G8 - Intersecciones 2D

**Estado:** G8A, G8B-R1, G8B, G8C design, G8C1, G8C2 y global G8 `PASS —
AUTHOR APPROVED`; contratos normativos y ADR 0008/0009 `Accepted`; capacidad
interna, experimental y sin superficie pública.

El autor aprueba la arquitectura de planificación, cierra el diseño G8C y
autoriza las ejecuciones separadas de G8C1 y, tras su cierre, G8C2:

1. **G8A — caracterización y decisiones de autor:** probes exclusivamente
   test-private, referencias independientes y medición de solver, tangencia,
   tolerancias, completitud, resultado rico, identidad/topología y trabajo
   acotado. La ejecución separada y la revisión de autor han terminado; la
   puerta está cerrada en `PASS — AUTHOR APPROVED`;
2. **G8B — kernel interno 2D mínimo:** prompt canónico ejecutado; implementación,
   R1, pruebas y evidencia cerrados en `PASS — AUTHOR APPROVED`;
3. **G8C — diseño de incidencia 2D extendida:** `PASS — AUTHOR APPROVED`. La
   auditoría y 32 probes test-private delimitan cónicas no
   degeneradas, funciones reales explícitamente acotadas, curvas implícitas
   polinómicas regulares y Locus V2 × Locus V2. La subdivisión queda aprobada:
   G8C1 (objetivos uniparamétricos) está cerrado en `PASS — AUTHOR APPROVED`;
   el contrato G8C2 (solver biparamétrico) es normativo y su ejecución separada
   está cerrada en `PASS — AUTHOR APPROVED`.

Locus V2 × Locus V2 requiere resolver `F(t) = Q(u)` y por ello introduce un
problema genuinamente bidimensional de parámetros, topología dual, overlap e
identidad. La revisión final contra la implementación G8C1 no encontró
contradicción: el contrato biparamétrico es normativo, ADR 0009 está Accepted y
la tarea canónica G8C2 está cerrada en `PASS — AUTHOR APPROVED`. G8 está cerrado
globalmente; G9 avanzó después mediante sus puertas y autorizaciones separadas.

**Capacidad CeDG fundamental**

Las proyecciones definidas mediante Locus V2 son resultados geométricos CeDG y
deben poder participar como entidades de primera clase en intersecciones con
las familias 2D ordinarias soportadas. Cada solución finita debe mantener
identidad semántica y alimentar construcciones posteriores mediante el DAG
normal cuando la continuación sea inequívoca:

```text
construcción CeDG -> proyección Locus V2 -> intersección 2D identificada
    -> construcción CeDG posterior -> propagación dinámica normal
```

Una coordenada anónima calculada en un instante no satisface esta capacidad.
Debe conservar trazabilidad constructiva, rama/componente/preimagen,
parametrización semántica, identidad dinámica y cambios topológicos explícitos.
Este carácter fundamental no amplía por sí mismo la familia inicial: cada
familia se promueve incrementalmente mediante evidencia.

**Mínimo productivo autorizado para G8B**

- recta, segmento, semirrecta y circunferencia;
- cónicas completas diferidas: G8A confirmó la representación de ecuación,
  pero no un contrato uniforme cerrado de completitud/degeneración;
- aislamiento por componente semántico, refinamiento y verificación residual;
- tangencia de multiplicidad par sin depender solo de cambios de signo;
- resultado rico inmutable con ejes separados de cómputo, completitud
  (`COMPLETE`/`INCOMPLETE`/`NOT_ESTABLISHED`), tipo geométrico, garantía,
  identidad y lifecycle;
- `GeoElement` rico no numérico como autoridad y un consumidor interno
  obligatorio de un punto seleccionado por token semántico; queda indefinido
  sin retargeting si la solución falta, está stale o es ambigua y solo recupera
  el mismo token conforme al contrato;
- completitud global y admisibilidad de una solución son ortogonales: un root
  finito, verificado, localmente aislado y sin ambigüedad puede alimentar ese
  punto con padre `INCOMPLETE` o `NOT_ESTABLISHED`, conservando visible esa
  procedencia y sin afirmar exhaustividad;
- identidad duradera basada en el par de fuentes, linaje constructivo/de rama y
  contexto topológico; parámetro, intervalo aislante, residuo y certificado son
  evidencia numérica ligada a una revisión, nunca identidad fundamental;
- genealogía merge/split caracterizada: no existe herencia universal en los
  casos simétricos; se usan tokens de evento, relaciones candidatas y
  ambigüedad o discontinuidad explícita si la continuación no es única; y
- política `g8b-initial-normalized/v1`: residuo de significado geométrico común
  o contrato tipado por familia, parámetros en el espacio semántico del
  provider, tangencia normalizada y coordenadas solo como verificación;
- presupuestos funcionales iniciales aprobados provisionalmente desde G8A; y
- estado local a la consulta; no hay índice métrico G7, owner compartido ni
  índice de intersecciones en el mínimo.

**Frontera mantenida**

- `GeoLocus` legacy y Classic no cambian;
- no comando/dispatcher público, `Path`, punto arbitrario sobre V2, XML,
  persistencia o migración;
- no exportación G5, 3D, semántica espacial G9 ni DSL Python;
- `LocusRenderCache2D`, vértices, `myPointList`, viewport, zoom, DPI y
  tolerancias de píxel están prohibidos como autoridad.

El paquete incluye el
[modelo semántico](../architecture/locus_v2_intersection_semantic_model.md), la
[arquitectura](../architecture/locus_v2_intersection_architecture.md), el
[impacto upstream](../architecture/locus_v2_intersection_upstream_impact.md),
la [spec normativa](../../geocedg/specs/locus/locus-v2-intersections.md), la
[matriz de validación](../validation/g8_locus_v2_intersection_validation_matrix.md),
el [plan de contadores](../validation/g8_locus_v2_intersection_benchmark_plan.md),
la [trazabilidad científica](../validation/g8_locus_v2_intersection_scientific_traceability.md),
el [ADR 0008 Accepted](../adr/0008-locus-v2-intersection-result-and-continuation.md)
y los prompts canónicos
[G8A](../../.github/prompts/tasks/g8a-locus-v2-intersection-characterization.prompt.md)
y [G8B](../../.github/prompts/tasks/g8b-locus-v2-intersection-kernel.prompt.md),
además del [informe G8A](../validation/g8a_locus_v2_intersection_characterization_report.md),
su [matriz de trazabilidad](../validation/g8a_locus_v2_intersection_traceability_matrix.md),
el [informe G8B](../validation/g8b_locus_v2_intersection_kernel_report.md), la
[trazabilidad productiva G8B](../validation/g8b_locus_v2_intersection_traceability_matrix.md)
y el [informe enfocado G8B-R1](../validation/g8b_r1_locus_v2_intersection_point_admissibility_report.md).
La extensión dividida se documenta en el
[plan G8C](g8c_locus_v2_extended_intersections_design.md), la
[spec G8C1/G8C2 normativa](../../geocedg/specs/locus/locus-v2-extended-intersections.md),
el [informe de caracterización](../validation/g8c_locus_v2_extended_intersection_characterization_report.md),
el [ADR 0009 Accepted](../adr/0009-locus-v2-locus-intersection-pair-semantics.md),
la [revisión final del contrato G8C2](../validation/g8c2_locus_v2_locus_intersection_contract_review.md),
el prompt histórico ya ejecutado
[G8C1](../../.github/prompts/tasks/g8c1-locus-v2-extended-target-intersections.prompt.md)
y el prompt canónico aún no ejecutado
[G8C2](../../.github/prompts/tasks/g8c2-locus-v2-locus-intersections.prompt.md).

G8A se ejecutó después del cierre de planificación y añadió solo
caracterización test-private. El autor aprobó D1–D17, la spec es normativa y
ADR 0008 está Accepted. El prompt G8B produjo el kernel interno autorizado y
G8B-R1 aplicó Option B, separando la admisibilidad local de una solución de la
completitud global. La revisión final del autor aprueba tanto G8B-R1 como G8B;
ello no abre una superficie pública ni cierra G8 globalmente. La revisión del
15 de agosto de 2026 cierra el diseño G8C, aprueba su subdivisión y promueve el
contrato G8C1. Esa ejecución y su revisión final están cerradas en `PASS —
AUTHOR APPROVED`. La revisión posterior contra el kernel real hace normativo el
contrato G8C2, acepta ADR 0009 y autoriza G8C2. La ejecución posterior, sus 34
pruebas focales, evidencia y verificación completa han recibido aprobación
autoral. El conjunto G8A/G8B/G8C1/G8C2 satisface el gate fundamental de
incidencia 2D y cierra G8 globalmente sin ampliar la superficie pública.

La siguiente instantánea conserva literalmente el estado histórico del cierre
G9A1; no describe el estado actual de G9A2, que se registra en la sección G9.

```text
G8 PLANNING = PASS — AUTHOR APPROVED
G8A = PASS — AUTHOR APPROVED
G8B-R1 = PASS — AUTHOR APPROVED
G8B = PASS — AUTHOR APPROVED
G8 SPEC = NORMATIVE / AUTHOR-APPROVED R1 REFINEMENT APPLIED
ADR 0008 = ACCEPTED — R1 CLARIFICATION APPLIED
G8 PRODUCTIVE IMPLEMENTATION = INTERNAL MINIMUM KERNEL — AUTHOR APPROVED
G8C DESIGN = PASS — AUTHOR APPROVED
G8C1 = PASS — AUTHOR APPROVED
G8C2 CONTRACT = NORMATIVE — AUTHOR APPROVED
ADR 0009 = ACCEPTED
G8C2 = PASS — AUTHOR APPROVED
G8 = PASS — AUTHOR APPROVED
G9P-R1 = PASS — AUTHOR APPROVED
G9P = PASS — AUTHOR APPROVED
G9 SPECIFICATIONS = NORMATIVE / AUTHOR APPROVED
ADR 0010–0015 = ACCEPTED
G9O1 = PASS — AUTHOR APPROVED
G9A1 = PASS — AUTHOR APPROVED
G9A2 = PASS — AUTHOR APPROVED
G9A3 = PASS — AUTHOR APPROVED
G9A = PASS — AUTHOR APPROVED
G9U0 = PASS — AUTHOR APPROVED
G9U0-R1 = PASS — AUTHOR APPROVED
G9X1 = PASS — AUTHOR APPROVED
G9U0-R2 PLANNING / DESIGN = PASS — AUTHOR APPROVED
G9U0-R2 IMPLEMENTATION = PASS — AUTHOR APPROVED
G9U0-R3 = PASS — AUTHOR APPROVED
G9U0-R4 = PASS — AUTHOR APPROVED
authorDecision = INTRINSIC_SEMANTIC_PHASE_RANK_AUTHORIZED
historicalAuthorSmoke1 = FAILED_POINT_INVALIDATED_DURING_REGULAR_MOTION
historicalAuthorSmoke2 = IMPROVED_BUT_FOUR_SOLUTIONS_NOT_MATERIALIZABLE
historicalAuthorSmoke3 = TWO_ROOT_PASS_FOUR_ROOT_REGULAR_MOTION_FAILURE
manualAuthorFinalSmokeFourRoot = PASS
manualAuthorFinalSmokeReactivation = PASS
selfApproved = false
authorApproved = true
passClaimed = true
protectiveCheckpoint = 4ef2c9df433aec7c6385a488a02581358da83f60 (PRE_CURRENT_CORRECTION)
G9U0-R5 DESIGN = PASS — AUTHOR APPROVED
G9U0-R5 IMPLEMENTATION = PASS — AUTHOR APPROVED
G9S1 = PASS — AUTHOR APPROVED
G9U0-R6 = PASS — AUTHOR APPROVED
G9U1 DESIGN = PASS — AUTHOR APPROVED — POST-R6 RECONCILED
G9U1 IMPLEMENTATION = IMPLEMENTATION CANDIDATE — PENDING AUTHOR REVIEW
G9U1 implementationStarted = true
G9U1 implementationAuthorized = true
G9U1 selfApproved = false
G9U1 authorApprovedDesign = true
G9U1 passClaimedImplementation = false
G9U1 DETERMINISTIC_CONTINUITY_OFF_REQUIRED
G9U1 INTRINSIC_PHASE_RANK_TOKEN_AUTHORITY_REQUIRED
G9U1 MULTI_MATERIALIZATION_REQUIRED
G9U1 PERSISTENT_INSPECTOR_SESSION_REQUIRED
G9U1 AUTO_REACTIVATION_EXISTING_POINTS_KERNEL
G9U1 AUTO_MATERIALIZATION_FRONTEND_ONLY
G9B = DESIGNED — NOT AUTHORIZED
G9C = DESIGNED — NOT AUTHORIZED
G9U2 = BLOCKED ON THE APPROVED G9 GATE
G9 SPATIAL SOLVING = POINT PILOT — AUTHOR APPROVED; GENERAL PRIMITIVES NOT STARTED
```

## G9 - Semántica espacial y proyecciones canónicas

**Estado:** G9P-R1, G9P, G9O1, G9A1, G9A2, G9A3, el track G9A, G9U0,
G9U0-R1, G9X1, G9U0-R2, G9U0-R3, G9U0-R4, G9U0-R5, G9S1, G9U0-R6,
G9S1-R1 y G9U1 `PASS — AUTHOR APPROVED`. Option B publica `SplineV2` como
nuevo Locus V2 semántico y conserva Classic `Spline`. G9U1 es autoridad cerrada;
los estados previos preservados en esta sección son cronología, no su estado vivo.
G9A cierra identidad/persistencia durable, el piloto projection-defined de punto
y su ciclo de vida/migración; G9U0 cierra la superficie pública Locus V2
experimental. G9X1 está cerrado en `PASS — AUTHOR APPROVED`, con exportación
externa, experimental y desactivada por defecto. La planificación/diseño
G9U0-R2 planning/design e implementación están en `PASS — AUTHOR APPROVED` y
sus contratos son normativos. El smoke autoral original falló R2-L11 y se
conserva como evidencia histórica; la corrección acotada, toda la automatización
incluida composed y el re-smoke autoral pasan. `.cedg` es comportamiento nativo
de GeoCeDG, `.ggb` queda como entrada de compatibilidad y el refinamiento visual
R2 está cerrado. R3 conserva esa autoridad y cierra la exposición pública
frontend del menú/inspector, del auxiliar visual de token y del selector acotado
tras smoke y re-smoke autorales. R4 conserva tres smokes históricos: el primero
materializó dos raíces pero invalidó un punto durante movimiento regular; el
segundo encontró cuatro raíces que todavía no podían materializarse y el tercero
materializó cuatro pero perdió definedness durante movimiento regular. El
correctivo adaptativo y ledger-v4 supera A/B 58/58 y la autoridad composed
completa; los re-smokes finales de cuatro raíces y
reactivación del mismo punto pasan y el autor cierra R4. G9B y G9C siguen sin
autorización; G9U2 permanece bloqueada por la aprobación global G9. El
[plan integrado G9P](../architecture/g9p_integrated_plan.md) y el
[paquete de decisiones](../validation/g9p_author_decisions.md) gobiernan el
contrato. A1 implementa identidad/persistencia durable y A2 activa únicamente
el piloto espacial projection-defined de punto. El
[diseño aprobado G9U0-R2](../architecture/g9u0_r2_product_refinement_design.md)
registra la inserción posterior sin reescribir el cierre histórico G9P.

### Dependencias, puertas y orden de ejecución posteriores a G9P

```text
track kernel:   G9A1 --> G9A2 --> G9A3 --> G9B --> G9C

track producto: G9A3 --> G9U0 --> G9U0-R1 --+
                                               +--> G9U0-R2 --> G9U0-R3 --> G9U0-R4 --> G9U0-R5 --> G9S1 --> G9U0-R6 --> G9U1
                G5 + autoridad G6-G8 --> G9X1 -+

checkpoint editorial programado: G9U0-R4 --> BOOK-P1 --> G9U0-R5
                                (track independiente; no arista semántica software)

G9C + G9U1 + evidencia G9O1 + disposición G9-R4 --> cierre global G9 --> G9U2

G9O1: primero por recomendación operacional; sin arista semántica hacia G9A1.
```

El diagrama expresa dependencias semánticas/contractuales, no un calendario.
La lectura vigente distingue `HARD_DEPENDENCY`,
`AUTHOR_SELECTED_EXECUTION_PREDECESSOR`, `GLOBAL_CLOSEOUT_GATE` y
`FUTURE/DEFERRED_TRACK`. La trayectoria kernel dura permanece
`G9A3 -> G9B -> G9C`. El autor selecciona ahora el track post-G9U1 A1–A7 como
predecesor de ejecución de G9B, sin añadir una arista semántica. U0 sí requiere
A3 para publicar objetos persistentes. X1 puede
consumir snapshots internos G6-G8 y declarar su `id_scope`; ejecutar U0 antes
de X1 sigue recomendado para la integración pública. R2 requiere como puerta de
entrada el cierre ya aprobado de U0-R1 y X1, pero X1 no se convierte en
autoridad semántica de estilos o documentos. R3 es un correctivo público
frontend separado que ya cerró `PASS — AUTHOR APPROVED`. R4 ya cerró la
admisibilidad/continuación pública. BOOK-P1 es una revisión editorial
independiente intencionalmente programada antes de R5, no una dependencia del
software. R5 ya cerró las transformaciones semánticas 2D como `PASS — AUTHOR
APPROVED`; G9S1 también cerró `PASS — AUTHOR APPROVED`. U1 integró las acciones
aprobadas y cerró posteriormente `PASS — AUTHOR APPROVED`.

### G9O1 - Bundles de conocimiento y guías operativas

**Estado:** `PASS — AUTHOR APPROVED`

Implementa el generador determinista y los perfiles aprobados, con
clasificación de propiedad, exclusión de material restringido, hashes raw/
canónicos, política de árbol sucio, budgets y guías reproducibles. No cambia
geometría. Su evidencia participa en el cierre operacional global. G9O1 no es
una dependencia semántica de G9A1 y su cierre no aprobó por sí mismo A1; la
aprobación posterior de G9A1 queda registrada en su propia puerta.

### G9A1 - Fundamento de identidad y persistencia

**Estado:** `PASS — AUTHOR APPROVED`

G9A1 añade IDs tipados durables y registro por construcción para geos,
objetos, frames, sistemas de proyección, mapas de diagrama, relaciones de frame
y bindings; XML versionado, copy/remap, undo/reopen, colisiones y transacción
explícita de redefine compatible. No resuelve geometría espacial y no reutiliza
`ceID`, etiquetas, orden o coordenadas.

El cierre de autor confirma 62 pruebas focales G9A1 y las 55 pruebas upstream
de redefine sin fallos, errores ni omisiones, Checkstyle limpio, verificación
estática/evidencial sellada y autoridad compuesta sin `-SkipBuild`. Se revisó
`docs/user/geocedg_user_guide.md`: no requiere cambio porque A1 no añade ningún
comando, UI, flujo de usuario ni capacidad activada por defecto. La evidencia
del candidato conserva su significado histórico y su hash canónico-LF. Este
cierre no autoriza ni ejecuta G9A2 ni ninguna fase posterior.

### G9A2 - Núcleo espacial y piloto de punto

**Estado:** `PASS — AUTHOR APPROVED`

La ejecución separada autorizada implementa frames, roles, bindings, evaluación
del sistema de proyecciones y el piloto projection-defined para punto. Separa
`q_i = pi_i(x)` de la colocación geométrica diédrica
`p_i = delta_i(q_i)`, con relaciones de charnela/cambio de plano,
reconstrucción intrínseca, reproyección intrínseca+diagrama, estados
independientes y publicación atómica en el DAG. La vista 3D sigue derivada y no
existe bucle bidireccional. La feature permanece experimental y desactivada por
defecto.

El cierre de autor confirma 64 pruebas focales sin fallos, errores ni omisiones,
una repetición determinista completa, persistencia real, referencias analíticas
vigentes, Checkstyle limpio, verificación estática/evidencial sellada y
autoridad compuesta sin `-SkipBuild`. Se aceptan los límites documentados:
piloto solo de punto, residuales binary64 como evidencia numérica, adaptador 3D
unidireccional sin smoke dedicado de renderer y restauración determinista del
adaptador transitorio por la siguiente publicación normal del DAG.

Se revisó `docs/user/geocedg_user_guide.md`: no requiere cambio porque G9A2 no
añade comandos, GUI, flujo de usuario ni capacidad activada por defecto. El
informe y la evidencia del candidato conservan su significado histórico y el
hash canónico-LF de la evidencia
`28ea3021c7b6bc191407a8c7a0138d8b5fc12c9c512cbc2c2b5ff4bc93f7e77c`.
Este cierre no autoriza ni ejecuta G9A3 ni ninguna fase posterior.

### G9A3 - Ciclo de vida y migración

**Estado:** `PASS — AUTHOR APPROVED`

La ejecución autorizada endurece mutaciones de bindings/sistemas/mapas/
relaciones, copy closure, undo/reopen y las rutas hostiles de redefine.
Recomputación conserva ID; redefine explícito y semánticamente compatible solo
puede transferirlo mediante la transacción tipada aprobada; reemplazo real o
incompatible, delete+recreate y copy crean IDs nuevos. También cubre referencias
rotas, ficheros heredados no asociados, migración explícita y recuperación
determinista sin inferencia por etiqueta, coordenadas, proximidad, orden, posición
XML ni referencia Java.

El camino diagnóstico GeoCeDG Classic preserva y recomputa tipos nativos e
identidades sin downgrade; la apertura en un upstream externo que desconozca
esos tipos permanece fuera de garantía. Dos ejecuciones enfocadas deterministas
cerraron 72 escenarios G9A3 más 181 regresiones heredadas, 253/253 sin fallos,
errores ni skips; Checkstyle main/test, la autoridad compuesta sin `-SkipBuild` y
la verificación estática/inventario terminaron limpias. La auditoría independiente
no encontró P0/P1 bloqueantes.

El [informe del candidato](../validation/g9a3_spatial_lifecycle_migration_report.md)
y su evidencia máquina conservan históricamente el inventario de 81 rutas y sus
afirmaciones originales `authorApproved=false` y `passClaimed=false`; el cierre
autoral posterior no reescribe esa evidencia. La guía de usuario fue revisada y
no cambia porque G9A3 no añade comandos, GUI, flujos observables ni capacidad
activada por defecto. Este cierre completa formalmente G9A. En el momento de
ese cierre, G9U0, G9X1, G9U1, G9B, G9C y cualquier implementación productiva
G10 seguían sin autorizar y sin ejecutar; G9U2 continuaba bloqueada por la
puerta G9 aprobada. El cierre posterior de G9U0 se registra a continuación.

### G9U0 - Superficie pública experimental Locus V2

**Estado:** `PASS — AUTHOR APPROVED`

Implementa un generador semántico 1D reconstructible con un único driver/
dominio explícito: estado escalar `u -> t(u)` o punto con preimagen sobre
segmento, circunferencia, arco circular o rama/componente Locus V2. Incluye
`L1 -> punto -> L2`, continuidad, seams periódicos, ciclos rechazados por el
DAG, creación V2 sin redirigir `Locus`, métrica rica con adaptador escalar
guardado obligatorio para `Length[GeoLocusV2]`, Intersect general, token-punto,
persistencia, ayuda y política Classic. G9U0 inspeccionó las convenciones reales
de overload y la revisión autoral aceptó la sintaxis mapped-scalar elegida.
GeoCeDG Classic conserva objetos V2/rich nativos y nunca los degrada
silenciosamente para un upstream externo.

El candidato aprobado queda preservado en
`f5904c6138e24889642ca5c9648096c4784adcf5`, con 114 rutas exactas, 93/93
pruebas focales en dos ejecuciones deterministas, Checkstyle y autoridad
compuesta completos, y todos los contadores hard-zero y de exclusión de alcance
a cero. La capacidad conserva madurez `experimental` y permanece desactivada
por defecto. Los commits operacionales concurrentes de `main` se integraron como
historia independiente y no forman parte del alcance G9U0. No se ejecutó ninguna
fase posterior G9 ni implementación G10.

#### G9U0-R1 — Hardening correctivo de creación pública y ciclo de vida

**Estado:** `PASS — AUTHOR APPROVED`

R1 conserva íntegros la matemática, la API pública experimental, la identidad
durable y la política default-off aprobadas en G9U0. Aísla el preview de la
publicación durable, admite únicamente el merge vacío de instrumentación en un
handoff secuencial bootstrap/EDT —sin relajar el confinamiento de evidencia no
vacía— y evita reconstruir constantes canónicas como `yAxis` dentro del
evaluador aislado. Las 6/6 regresiones R1, las 93/93 históricas G9U0, las
autoridades G9A/legacy, Checkstyle y la verificación compuesta pasaron. El autor
reprodujo manualmente el caso original círculo → `C` → `D` en `yAxis` →
`E = Midpoint(C,D)` → `LocusV2(E,C)`, incluida su manipulación dinámica, sin
falso error CAS, y aprobó el cierre. La incidencia separada de guardado quedó
fuera de alcance de R1; el diseño aprobado G9U0-R2 la trata solo después
del cierre G9X1 y sin reinterpretar el PASS histórico. Este cierre no autoriza G9X1, G9U1, G9B, G9C, G9U2 ni ninguna
implementación productiva G10.

### G9X1 - DXF extendido exacto/aproximado

**Estado:** `PASS — AUTHOR APPROVED`

El candidato preserva el corpus exacto G5 y añade outcomes por componente,
preflight, sidecar obligatorio para toda reducción de fidelidad y escritura
pareada cuando corresponde, antes de aproximaciones acotadas por dominio
semántico. Toda aproximación es export-only, determinista y ajena al
Construction/render. El modo parcial rechaza por defecto; una opción futura
exigiría intención explícita, aviso y sidecar. El muestreo solo establece
`ESTIMATED_ERROR`; `SPLINE` e implícitas siguen diferidas. Las coordenadas
continúan sin unidad física, los IDs ordinarios conservan alcance de revisión de
construcción y la escritura pareada no declara atomicidad universal de dos
ficheros. Su dependencia dura es G5 más los contratos internos G6-G8; U0 fue el
precedente de integración recomendado. La
[evidencia de cierre](../validation/g9x1_extended_dxf_implementation_candidate_report.md)
registra 62/62 pruebas G9X1, 10/10 regresiones G5, repetición determinista,
21 contadores de autoridad prohibida a cero y verificación compuesta completa.
El cierre retiene los riesgos documentados, mantiene el gate experimental
`cedg.export.dxf.extended` desactivado por defecto y no autoriza G9U1, G9B,
G9C, G9U2 ni implementación productiva G10.

### G9U0-R2 — PRE-G9U1 PRODUCT / DOCUMENT REFINEMENT

**Estado de planificación/diseño:** `PASS — AUTHOR APPROVED`

**Estado de implementación:** `PASS — AUTHOR APPROVED`; el smoke autoral
original falló R2-L11 y se conserva, mientras la corrección acotada, toda la
automatización incluida composed y el re-smoke interactivo pasan;
`implementationAuthorized=true`, `implementationStarted=true`,
`selfApproved=false`, `authorApproved=true` y `passClaimed=true`. El smoke real
de MSI/registro queda `NOT_REQUESTED`.

**Racional de nombre:** R2 es el siguiente refinamiento acotado de la familia
G9U0 después de G9U0-R1. Conserva la convención `-R<n>` ya usada por G7A,
G8B, G9P y G9U0, evita ocupar el `G9U1A` ya reservado para el futuro
schema/compiler de workspace y no crea una familia paralela. Pese al sufijo,
R2 es una puerta de ejecución independiente con prompt, verifier, evidencia y
aprobación propios. El
[diseño aprobado](../architecture/g9u0_r2_product_refinement_design.md)
documenta la comparación completa.

**Entrada ejecutada:** el autor invocó por separado el prompt canónico R2 sobre
el commit aprobado `ce022b756b51fe12497e1932ba3ae58093dd1405`; G9U0-R1 y
G9X1 conservan `PASS — AUTHOR APPROVED`, ADR 0016 y las dos specs normativas
permanecen como autoridad. Esta autorización inició únicamente R2 y no
constituyó por sí sola PASS ni autorización de otra fase; el PASS llegó mediante
la decisión autoral final registrada en este cierre.

**Alcance aprobado:** (1) integrar Locus V2 con color, grosor, tipo de línea,
show/hide, presentación de etiqueta aplicable, Properties, selección/highlight,
estilo persistente, copy y undo/redo ordinarios sin tocar semántica;
(2) demostrar continuidad de render equivalente a una curva ordinaria cuando
una línea, circunferencia o cónica cruza el locus, sin crear gap, componente o
subpath artificial; y (3) establecer `.cedg` como extensión documental nativa
de GeoCeDG, con `.ggb` como entrada de compatibilidad no destructiva, manteniendo
el ZIP/XML validado y `app_code: classic` mientras no exista evidencia separada
que justifique otra decisión.

**Exclusiones:** R2 no convierte Locus V2 en `Path`, no cambia identidad,
revisión, generador, dominio, ramas/componentes, métricas, intersecciones,
solution tokens ni autoridad del DAG semántico, no crea un
modelo paralelo de estilos, no serializa teselación y no implementa workspace
v2, G9B, G9C, G9U2 ni G10. Tampoco promete que un upstream externo pueda abrir
tipos GeoCeDG desconocidos ni autoriza exportación `.ggb` con downgrade.

**Política documental aprobada:** en GeoCeDG normal, Save/Save As nativos terminan en `.cedg`;
una extensión omitida añade `.cedg`; Save sobre un `.ggb` abierto deriva a Save
As nativo y nunca sobrescribe el origen; reopen, recientes, drag/drop y apertura
directa admiten `.cedg` y `.ggb`. GeoCeDG Classic abre y preserva `.cedg` sin
downgrade ni creación habilitada, pero esa capacidad no cambia por sí sola su
identidad predeterminada de documento nuevo. Un `.cedg` corrupto falla cerrado;
MSI/EXE Windows asocian `.cedg` mediante ProgID propio y los formatos portables
no crean asociación. No se congela MIME arbitrario ni se reclama validación de
asociación fuera de Windows. La extensión enruta I/O pero nunca infiere
semántica o migración desde el nombre.

**Validación/salida:** la corrección R2-L11 amplía el inventario a
51 rutas/26 `source/` y mantiene 31+31 tests. Focused A/B deterministas,
regresiones G9U0-R1/G9U0/G9X1/G5/G9A/legacy Locus, packaging, Checkstyle,
checks Git y `R2-R07` composed pasan. El smoke autoral fallido se conserva y el
re-smoke correctivo fue aceptado por el autor. El resultado es
`PASS — AUTHOR APPROVED`; no se reclama smoke instalado MSI/registro.

**Relación histórica con G9U1 y fases retenidas en el checkpoint R2:** G9U1 pasó
a ser la siguiente puerta del roadmap, pero no era entonces una ejecución
autorizada. El PASS de R2 satisfizo su prerequisito de orden; otra decisión
explícita del autor autorizó y cerró posteriormente G9U1. G9B y G9C permanecen
independientes de este track de producto y no están autorizadas; G9U2 conserva
su bloqueo global y G10 productivo sigue sin autorización.

```text
G9U0-R2 PLANNING / DESIGN = PASS — AUTHOR APPROVED
planningSelfApproved = false
planningAuthorApproved = true

G9U0-R2 IMPLEMENTATION = PASS — AUTHOR APPROVED
implementationAuthorized = true
implementationStarted = true
selfApproved = false
authorApproved = true
passClaimed = true
manualAuthorSmoke = PASS
installedMsiRegistrySmoke = NOT_REQUESTED

G9U1 = DESIGNED — NOT AUTHORIZED
G9B = NOT AUTHORIZED
G9C = NOT AUTHORIZED
G9U2 = BLOCKED
PRODUCTIVE G10 = NOT AUTHORIZED
```

### G9U0-R3 — PUBLIC LOCUS V2 UI EXPOSURE HARDENING

**Estado:** `PASS — AUTHOR APPROVED`

**Entrada y continuidad:** R3 parte de
`88801ba540cceeaeb1c2366be3c3a8d705f1b09d`. El tag anotado
`geocedg-g9u0-r2-pass` conserva como peel
`9694dd4c3c274f627839d0eb5d2827a7910bf0ca`, ancestro de esa entrada. El único
commit intermedio, `Consolidate BOOK-P0-post operations`, modifica el puente del
libro, guías y tooling operacional/editorial ya documentado; no reemplaza la
autoridad de producto R2 ni introduce una línea competidora.
El verificador R2 conserva ahora ese mismo encadenamiento mediante el patrón
operacional `TAGGED_DESCENDANT` ya usado por R1/G9X1: fija tag, peel, forma de
commit, ascendencia e inventario R2 51/26, y ejecuta las regresiones sobre la
fuente actual sin relajar la evidencia histórica.

**Alcance:** el `JMenu` propio se poblaba correctamente al inicio, pero el ciclo
heredado `updateFonts()` vaciaba todos los menús y solo los `BaseMenu` upstream
se reconstruían de forma lazy. R3 reutiliza un único método de población tanto
en init/rebuild como después del clear heredado. Conserva el gate DXF
independiente y hace accesibles las cinco acciones Locus V2 con el único opt-in
`--enableLocusV2=true`, incluido el inspector real de resultados ricos. Además,
el `GeoText` auxiliar que mantiene el token exacto del punto materializado sigue
siendo dependencia normal, persistente y remapeable, pero deja de ser visible en
Graphics.

**Exclusiones:** no cambia semántica Locus/intersección, solver, identidad,
contenido/ledger de token, XML, render, `Path`, workspace ni política de
materialización. `Intersect(L,T)` continúa creando cero puntos persistentes; un
punto requiere confirmación explícita. R3 no implementa candidate markers: el
overlay transitorio del resultado activo pertenece al diseño futuro G9U1.

**Corrección de re-smoke:** el primer smoke fue funcionalmente satisfactorio,
pero `TokenChoice.toString()` exponía el token opaco completo y Swing lo usaba
para dimensionar el selector y el diálogo. El candidato conserva ese token
íntegro como entrada exacta, muestra solo ordinal transitorio localizado y
clasificación, y mantiene el diagnóstico completo en un área acotada con wrap.
El ordinal no es identidad ni dato persistente.

**Cierre:** los 22 escenarios R3 más 17 regresiones frontend pasan en dos
ejecuciones deterministas idénticas, junto con las autoridades históricas y
composed. Se conserva `MANUAL SMOKE — FUNCTIONALLY PASSING, UI WIDTH DEFECT
FOUND`; la corrección acotada posterior y el re-smoke autoral pasan.
`implementationStarted=true`, `selfApproved=false`, `authorApproved=true`,
`passClaimed=true`, `manualAuthorSmoke=PASS` y `manualAuthorReSmoke=PASS`.

### G9U0-R4 — PUBLIC LOCUS V2 INTERSECTION INITIAL ADMISSIBILITY AND CONTINUATION CORRECTION

**Estado:** `PASS — AUTHOR APPROVED`

**Entrada y reproducción:** R4 parte del `main` publicado
`ce7f15c70d50b0639c264fc1cd3356a0d4eb5e2b`, que es a la vez el peel del tag
anotado `geocedg-g9u0-r3-pass`. La autoridad primaria de reproducción es el
fixture byte-exacto `locusFromMidpoint.cedg` de 13 301 bytes y SHA-256
`47280a65aeec2d4f3f8edb969a934bbb40e1974c22dfe7e121011feae47abc7c`.
`Intersect(a,c)` produce dos raíces finitas, actuales, transversales,
localmente aisladas y sin candidatos irresueltos, pero el baseline R3 las
publicaba como `NOT_ESTABLISHED` porque ambas pertenecen al mismo componente y
la capability histórica solo emitía clave cuando había una única raíz por
componente.

**Interpretación normativa:** admisibilidad local no equivale a completitud
global. Una raíz individual puede alimentar una construcción mientras el
resultado conserva `INCOMPLETE` o `NOT_ESTABLISHED`, siempre que su aislamiento,
revisión, contexto constructivo, componente y ausencia de ambigüedad sean
coherentes. La primera publicación correcta usa
`NEW_TOPOLOGICAL_SOLUTION`/`APPEARED`, no una continuación ficticia.
Las secciones 6.2 y 8.2 de la
[especificación normativa de intersecciones](../../geocedg/specs/locus/locus-v2-intersections.md)
registran la refinación R4 determinista sin debilitar las reglas G8.

**Corrección candidata:** el ledger asigna una nueva encarnación opaca a cada
raíz pública inicial actual, transversal, localmente aislada, no ambigua y
no-pair. La asignación se vincula con el contexto durable del resultado y una
dirección semántica exacta de la revisión; el token no codifica coordenadas,
parámetro, ordinal de solver, índice de muestreo ni viewport.

El smoke autoral de ese primer candidato confirmó la admisión y materialización
inicial, pero falló porque un punto quedó indefinido tras un movimiento pequeño
sin transición topológica aparente. La igualdad exacta de parámetro entre
revisiones era una condición incorrecta: una raíz transversal regular cambia
normalmente su parámetro.

La decisión autoral correctiva establece `deterministic semantic selection >
continuity heuristic`. Cada snapshot actual forma primero un selector base con
contexto durable, rama/componente y germen transversal orientado. Si el selector
base es único, se conserva sin rango. Si varias raíces aisladas lo comparten, la
decisión autoral posterior `INTRINSIC_SEMANTIC_PHASE_RANK_AUTHORIZED`, formalizada
en [ADR 0017](../adr/0017-deterministic-intersection-phase-rank-identity.md),
permite enriquecerlo con orientación declarada, tipo de dominio,
cardinalidad verificada del grupo y fase/rango inducido por los intervalos
semánticos canónicos disjuntos. Esto no es identidad por orden de enumeración:
el solver puede devolver las raíces en cualquier permutación y la asociación
semántica permanece igual.

El ledger v4 resuelve el token exacto sin usar el parámetro anterior ni la
historia de movimiento, importa estado canónico phase-v3 y estados auténticos
pre-phase v2/v1, rechaza reetiquetados o estados claimed incompatibles y no
cambia el envelope público `locus-root/v3`. El selector durable queda separado
del certificado topológico de la revisión. Una asignación reclamada por un punto
materializado que ordinariamente no es actual se conserva `CLAIMED_DORMANT`: el
mismo `GeoPoint` queda indefinido y el kernel lo reactiva automáticamente, sin
reemplazarlo, solo cuando el mismo selector vuelve a resolver de forma única y
admisible. Liberar el último claim permite podar la asignación. Ninguna
reactivación crea un punto nuevo.

Para un grupo ranked periódico, el correctivo construye un certificado
intrínseco adaptativo de tubos/celdas de fase entre snapshots. Los tubos del
mismo rango deben conservar el selector, permanecer disjuntos y respetar la
separación cíclica; el certificado solo guarda reuse y nunca selecciona la raíz
actual. El umbral fijo `component span / 256` era una cota de actualización, no
evidencia topológica, y fue retirado de esta autoridad. La ausencia de una
relación diagnóstica acotada en un grupo no periódico tampoco se convierte en
identidad ni invalida por sí misma su selector actual único.

En el caso periódico, selector durable y certificado topológico de la revisión
son autoridades separadas. Evidencia cíclica insuficiente o no única conserva
el grupo previo no actual en cuarentena durable; un offset único cero lo libera
y permite reactivar los mismos puntos; un offset único no-cero probado lo
retira permanentemente. Copy exacto conserva la cuarentena pero no puede
certificar su liberación, y liberar el último claim permite podar el grupo.

En un componente no periódico, dos intervalos aislados no pueden intercambiar
su rango orientado sin colisión, pérdida de aislamiento o transición de
topología. En un componente periódico, el intervalo fundamental explícito
define el marco de fase; una raíz cuyo intervalo toca el seam no se etiqueta por
proximidad ni por winding mutable. Una costura/monodromía intrínsecamente
no-reactivable y probada publica `IDENTITY_DISCONTINUITY` y retira de forma
permanente solo los tokens del grupo afectado; los grupos independientemente
certificados permanecen actuales. Este límite preserva la precedencia
determinista aunque no garantice continuidad de token a través del seam. Cambio
de cardinalidad, orientación o componente,
tangencia, merge/split, overlap, candidato irresuelto, stale/revision mismatch
o pair sin aislamiento también falla de forma cerrada y nunca retargetea un
token por coordenada u orden.

La evidencia `unresolved` queda acotada al componente semántico en el que no se
pudo excluir o verificar un candidato; no invalida raíces justificadas de otros
componentes. La orientación canónica del contacto hace invariantes las
representaciones homogéneas/proyectivas equivalentes de rectas, cónicas e
implícitas polinómicas regulares. El rayo conserva deliberadamente su dirección
como semántica y no se reduce a su recta soporte no orientada.

**Exclusiones:** R4 no cambia solving geométrico, completitud, residual,
garantía numérica, estructura XML/ZIP, render, inspector, candidate markers,
`Path`, workspace ni G9U1. El ledger v4 añade únicamente estado durable de claim
active/dormant/quarantined dentro del XML ya autorizado. No introduce la política
`DETERMINISTIC_LOCAL`: las cuatro raíces ya satisfacen la admisibilidad local y
solo estaban bloqueadas por colisión de identidad. Locus V2 × Locus V2 conserva
la autoridad simétrica independiente de aislamiento en dos parámetros y no
recibe rango unilateral.

```text
implementationStarted = true
selfApproved = false
authorApproved = true
passClaimed = true
manualAuthorFinalSmokeFourRoot = PASS
manualAuthorFinalSmokeReactivation = PASS
```

La fuente actual declara 27 pruebas públicas, 28 de ledger y 3 Desktop de
archivo nativo (58 en total). Además de la autoridad previa, cubre el update
directo del tamaño observado en UI, la recurrencia 2→4→2 por varias trayectorias
incluido reopen en dormancia, el mismo `GeoPoint` reactivado con el mismo token,
ausencia de auto-creación, claims active/dormant con conteo de referencias,
cuarentena periódica durable, liberación por offset cero, retiro por offset
no-cero probado y copy que no libera la cuarentena. La serialización
emite ledger v4 e importa v3/v2/v1 bajo sus contratos exactos.
La cuarentena `q`/`r` está cubierta en recompute/export-import/copy del ledger;
el tercer test Desktop cubre por separado dormancia `2→4→2`, reactivación del
mismo punto y reopen `.cedg` posterior a la reactivación, no un round-trip
nativo de cuarentena periódica.

El checkpoint protector actual es
`4ef2c9df433aec7c6385a488a02581358da83f60`, creado antes del correctivo
adaptativo/dormant. Sus corridas 50/50 y SHA-256
`f909aaa28aedc63aa35d01325aa3f84d893ab8a92da64c04e9eb7a661898681c`, así como
el SHA pre-final `c1d76e86d5174e406ac7bdddd4862f4ccc607d6a68df2ec23c365b9084cce83e`, son
evidencia histórica y no validan la fuente actual. La autoridad productiva de
cierre A/B pasó 58/58 con summary SHA-256 histórico pre-checkout
`3e9ea0aa20d511f2828eae61e491c1b3b5d9cb86a0f02166503ee5093d6000fb`;
composed salió 0 y terminó con `All GeoCeDG verification gates passed.`. Esa
evidencia automatizada no constituyó por sí misma aprobación autoral; los dos
re-smokes finales aportaron la decisión separada del autor. La autoridad de
producto permanece en `63c291464111a5bcdbca488d6639662e46c389c4`, designada
por el tag anotado inmutable `geocedg-g9u0-r4-pass` (objeto
`0f9b303057b00d23722ad1f9d3594b4609d668a7`).

Un correctivo operativo posterior al cierre, sin cambio productivo, endurece
la evidencia de fuente: el hash R4 anterior usaba bytes físicos del worktree y
dependía de la conversión LF/CRLF de `core.autocrlf`. Siguiendo el precedente R3,
las fuentes tracked se leen ahora de los Git blobs sellados por el PASS, el
texto UTF-8 se canoniza a LF y los fixtures `.cedg` conservan hash binario
byte-exacto. La regresión controlada exige LF = CRLF y contenido real distinto
!= hash. La autoridad operacional A/B pasa 58/58 con summary canónico
`1bda6e3b2d3efa350f945ecb1e8e51b7007dba3ea5fce0d97654cade33ceefd9`;
el tag PASS no se mueve y no se modifica Java, geometría, identidad, ledger,
persistencia, frontend ni comandos públicos.

Los smokes históricos permanecen registrados como
`FAILED_POINT_INVALIDATED_DURING_REGULAR_MOTION` e
`IMPROVED_BUT_FOUR_SOLUTIONS_NOT_MATERIALIZABLE`; el tercer smoke pasó la parte
de dos raíces y la materialización inicial de cuatro, pero falló después durante
movimiento regular ordinario. Ese fallo demostró que el
guard fijo `span / 256` no era evidencia de topología y motivó el certificado
adaptativo actual. El autor ejecutó después Case 1 de movimiento regular de
cuatro raíces y Case 2 de recurrencia/reactivación, y aceptó ambos como `PASS`.

La ejecución composed de reemplazo expuso la ausencia de localización pública
para `DETERMINISTIC_SELECTION_ESTABLISHED`. La corrección acotada añadió la
misma clave a los bundles base, inglés y español, sin cambiar semántica. El
inventario fuente candidato comprende 54 rutas exactas, 31 bajo `source/`,
incluidos el consumidor de punto materializado y el rich result que gestionan el
claim durable, sin logs ni evidencia generada versionados. El mismo punto puede
reactivarse por recompute del kernel; crear un punto nuevo, marker o acción
create-all permanece exclusivamente frontend, explícito y futuro en G9U1, que
solo podrá consumir tokens actuales. R5 sí se ha ejecutado hasta candidato sin
PASS; G9U1 no se ha ejecutado.

El resolver incremental ordena `R` raíces una vez y valida `P` puntos
materializados por lookup directo: `O(R log R + P)` sin un solve adicional por
hijo ni replay de historia. Los diagnósticos legacy de transición completa
pueden conservar peor caso `O(R²)` porque no seleccionan ni reactivan tokens.

**Riesgo de validación transversal retenido:**
`G9-R4-PERIODIC-QUARANTINE-NATIVE-ROUNDTRIP` (`RETAINED NONBLOCKING`). Su origen
es R4 y su área es el ciclo de vida/persistencia de tokens periódicos. Falta un
round trip nativo `.cedg` dedicado del estado de cuarentena; sí existen pruebas
de recompute/export-import/copy del ledger, dormancia/reactivación no periódica
en `.cedg` y reopen posterior a reactivación. G9U1 debe revisitarlo porque su UX
consume esta autoridad persistida; deberá resolverse o recibir disposición
autoral explícita no más tarde del cierre global G9. No se convierte en requisito
geométrico implícito de R5.

### BOOK-P1 — revisión editorial independiente programada

**Estado:** checkpoint editorial posterior a R4 y anterior a la decisión R5.

BOOK-P1 pertenece al track independiente del libro. Su posición deliberada en
el calendario es `G9U0-R4 PASS -> BOOK-P1 -> G9U0-R5`, pero no es una arista de
dependencia del software, no altera semántica geométrica y no autoriza ni bloquea
por sí mismo una implementación GeoCeDG.

### G9U0-R5 — LOCUS V2 2D SIMILARITY TRANSFORMATIONS

**Estado de diseño:** `PASS — AUTHOR APPROVED`

**Estado productivo:** `PASS — AUTHOR APPROVED`

R5 hace que los comandos ordinarios `Translate`, `Rotate`,
`Reflect`/`Mirror` —solo simetría axial/central, no inversión— y `Dilate`
acepten `GeoLocusV2` y produzcan un nuevo Locus V2 semántico de DAG normal,
conceptualmente `L'(u)=T(L(u))`. El resultado obtiene identidad durable nueva,
mantiene el dominio, branches, componentes, parámetro, orientación y seam
periódico de la fuente, y puede alimentar Point-on-Locus, métricas,
intersecciones, transformaciones posteriores, persistencia, copy y undo/redo.
Las intersecciones transformadas consumirán el selector determinista del
snapshot actual cerrado por R4; covariancia geométrica no reutiliza tokens ni
convierte la historia de movimiento en identidad.

El [diseño aprobado](../architecture/g9u0_r5_locus_v2_similarity_transformations.md),
la [especificación normativa](../../geocedg/specs/locus/locus-v2-similarity-transformations.md),
la [matriz de implementación](../validation/g9u0_r5_locus_v2_similarity_transformations_validation_matrix.md)
y el [prompt canónico](../../.github/prompts/tasks/g9u0-r5-locus-v2-similarity-transformations.prompt.md)
gobiernan la implementación autorizada. No autorizan G9U1.

La escala uniforme `k=0` usa la **Option A — AUTHOR APPROVED**: un locus
semántico degenerado válido que conserva dominio, `FINITE`/`UNBOUNDED`, branches,
componentes, orientación y direcciones inválidas de la fuente, y añade
`COLLAPSED_IMAGE`. Esa propiedad semántica prueba longitud rica cero sobre cada
componente válido sin sanar gaps ni fabricar una raíz de intersección aislada.
No se convierte en un `GeoPoint`; la Option B queda rechazada para R5.

Las siete formas públicas producen un objeto nuevo con ID durable y dependencias
DAG normales. La evaluación consulta primero la fuente. Los interceptores 3D
rechazan fail-closed ejes, planos y centros 3D; la reflexión axial normaliza
coeficientes finitos sin overflow; y un transform R5 rechazado antes de su propia
publicación/redefine revierte sus etiquetas, parent y reservas. Esto no cambia
la regla host que conserva un subcomando anidado ya exitoso si falla después un
comando externo no relacionado. R5 no
modifica `Path`, formato ZIP/XML, solver de intersección, renderer ni G9U1.

El smoke final autoral acepta el deslizador, la edición explícita del numérico
existente en Algebra, transiciones positivas/negativas/cero repetidas y
save/reopen. La expresión libre `k=0.25` se rechaza antes de R5 como G9A
`REDEFINE_CONTEXT_MISSING`; el rechazo es atómico y no corrompe la construcción.
La limitación queda diferida a la UX prospectiva de G9U1 y no es un fallo de
`Dilate`; R5 no amplía G9A. `selfApproved=false`, `authorApproved=true`,
`passClaimed=true`.

### G9S1 — SEMANTIC SPLINE 2D CAPABILITY

**Estado:** `PASS — AUTHOR APPROVED`

```text
implementationStarted = true
selfApproved = false
authorApproved = true
passClaimed = true
```

La decisión aprobada es Option B: el nuevo comando experimental `SplineV2`
posee una definición semántica explícita —familia/grado, fuentes, dominio
orientado, spans, knots, continuidad y degeneraciones— y publica un nuevo
`GeoLocusV2` de DAG normal. `Spline` clásico conserva su comando, tipo, XML y
comportamiento upstream; no existe conversión ni migración implícita.

El resultado reutiliza Point-on-Locus, longitud rica total/parcial y el escalar
ordinario guardado `Length(L)` / `Length(L,P,Q)`,
intersecciones ricas, tokens y lifecycle R4, transformaciones R5,
copy/undo/redo y persistencia `.cedg`. La intersección separa descubrimiento,
aislamiento local, clasificación, selector semántico, admisibilidad y
completitud global. Los knots tienen ownership canónico; coordenadas, orden del
solver/lista, samples, viewport, proximidad e historia siguen prohibidos como
identidad. La ruta polinómica unilateral puede alimentar el selector/token R4
solo para una celda transversal localmente aislada; mantiene error estimado y
completitud global `NOT_ESTABLISHED`. La ruta polinómica spline×spline aporta
evidencia rica simétrica mediante cajas Bernstein y refinamiento dual, pero no
prueba todavía unicidad rectangular: no crea continuation key pública, entrada
ledger activa ni punto materializable.

La [ADR 0018 aceptada](../adr/0018-semantic-spline-2d-capability.md),
la [especificación normativa](../../geocedg/specs/curves/semantic-spline-2d.md),
la [arquitectura](../architecture/g9s1_semantic_spline_2d_capability.md),
la [revisión de métodos](../research/g9s1_semantic_spline_numerical_methods.md),
la [matriz](../validation/g9s1_semantic_spline_2d_capability_validation_matrix.md)
y el [prompt canónico](../../.github/prompts/tasks/g9s1-semantic-spline-2d-capability.prompt.md)
gobiernan la implementación cerrada. El prompt tiene canonical-LF SHA-256
`2e940ff75e20113975e02e5a46db0fbd6f57bffd21e22550dca07ee678d2a324`.

El candidato implementa el solver denso flotante compatible con la familia
Classic, sustitución polinómica por span y partición por raíces de la derivada
para targets unilaterales, subdivisión/exclusión Bernstein más Newton dual para
pares ricos y Simpson adaptativo sobre la derivada para longitud. No implementa
Sturm/Descartes ni aritmética intervalar certificada, y no se inventa una cita:
cualquier teorema o garantía superior requiere fuente académica verificada.

El primer smoke autoral pasó salvo la longitud parcial. La caracterización
probó que `LocusLength(L,P,Q)` ya contenía el valor rico correcto, pero el
subarco evaluator-only seguía publicando evidencia
`FLOATING_POINT_UNCERTIFIED` basada en interpolación de coordenada de arco y
`CmdLength` carecía de la ruta V2 de tres argumentos. El candidato reemplazado
integra adaptativamente el intervalo semántico exacto para producir evidencia
local estimada con supuestos explícitos y publica `Length(L,P,Q)` solo mediante
padre rico oculto más el adaptador escalar existente. El re-smoke reducido
pasó: el control Spline V2 publicó `M = 4` y `MP = 2`; el control Locus V2
publicó `LM = 2` usando la clave pública real `generator.main`. La indicación
previa `scalar-locus/main` era una instrucción de smoke errónea, no un defecto
del producto.

**Exclusiones:** no modifica `Spline` clásico, no hace `Path` a
`GeoLocusV2`, no usa render como autoridad, no implementa superficies/3D/CAD,
no ejecuta G9U1 y no cierra por sí sola
`G9-R4-PERIODIC-QUARANTINE-NATIVE-ROUNDTRIP`.

**Salida:** G9S1 y R6 están cerrados por decisión autoral. G9U1 sigue protegido
y sin ejecutar; su requisito kernel R6 está satisfecho, pero aún requiere
reconciliación post-R6, revisión y autorización propias.

### G9U0-R6 — SEMANTIC LOCUS POINT INTERACTION SUPPORT

**Estado:** `PASS — AUTHOR APPROVED`

```text
implementationStarted = true
selfApproved = false
authorApproved = true
passClaimed = true
manualGuiSmoke = DEFERRED TO G9U1 BY DESIGN
kernelDiagnosticAcceptance = PASS
```

R6 es la puerta kernel necesaria para que un futuro Point-tool pueda crear y
arrastrar puntos ordinarios sobre Locus V2, SplineV2 y sus imágenes de similitud
R5 sin convertir a `GeoLocusV2` en `Path`. La dirección forward ya aprobada
evalúa una address exacta `(source, branch/component, u)`. R6 añade la dirección
de interacción inversa y acotada:

```text
source semántica + request geométrica transitoria
  -> resultado tipado: ninguno / único / varios / unresolved / invalid /
     degenerate / unsupported
  -> selección explícita de una address
  -> GeoPoint ordinario con estado semántico editable en DAG normal
```

Distancia y proximidad pueden limitar, sembrar o ordenar candidatos para
presentación; nunca constituyen identidad durable. Branch, component,
canonical parameter, orientación y política periódica pertenecen al proveedor.
No se persisten píxeles, click, segmento render, índice de lista/solver ni
historia de movimiento. Un self-intersection devuelve preimages distintos y no
elige silenciosamente.

La ruta estructural afín certificada cubre por completo los componentes finitos
solicitados y puede justificar `none/unique` sin ajustar muestras. El fallback
evaluator-only recorre dominios/componentes mediante subdivisión/refinamiento
deterministas y acotados, pero cero o un candidato local sigue `unresolved`
porque no excluye un mínimo estrecho no muestreado. La especialización SplineV2
reutiliza spans polinómicos G9S1 y los puntos estacionarios de distancia al
request, con ownership canónico de knots. Sus coeficientes x/y se obtienen como
par coherente, la profundidad capturada es O(1), la propagación por similitudes
es lineal en profundidad y tanto la consulta como el techo común 128 limitan la
composición. Toda respuesta candidata se verifica forward; ni coeficientes ni
residuos floating declaran aritmética exacta.

La edición escribe address y parámetro, publica el cascade y comprueba la
postcondición dentro del snapshot/restore normal de `Construction`. Así falla
cerrada sin estado parcial. El snapshot cuesta O(N) por edición, no crea por sí
mismo una entrada undo y un rollback puede reconstruir instancias Java: el
cliente futuro deberá agrupar el gesto válido y abandonar/reobtener objetos tras
un fallo. El estado persistido conserva component lineage exacto; un endpoint
compartido sin match único falla cerrado. Los auxiliares quedan ocultos solo si
coinciden el rol estable `LOCUS_INTERACTION_POINT` y ownership estructural
exclusivo, y esa presentación se restaura tras adjuntar identidad al reabrir.

El cierre técnico añade el gate que faltaba para dominio periódico: un mismo
punto de interacción cruza el seam de un SplineV2 cerrado en ambos sentidos,
mantiene ID/source/branch/component, no duplica candidato y alcanza la misma
address final por ruta directa o incremental. La address versionada conserva
los bits canónicos exactos; el numérico oculto solo reconstruye exactamente
`canonical + lift * period`, evitando una falsa pérdida por round-trip modular
floating. El control periódico evaluator-only sigue `UNRESOLVED` y no muta el
punto, por lo que no se introduce una heurística de proximidad.

Una similitud R5 invertible puede mapear el request hacia la fuente como
aceleración, pero el punto final pertenece al locus transformado. En
`COLLAPSED_IMAGE`, un point query nuevo es normalmente degenerado/no único;
un punto existente conserva su address exacta, colapsa geométricamente y se
recupera al volver `k != 0`.

La [ADR 0019 Accepted](../adr/0019-semantic-locus-point-interaction-support.md),
la [spec normativa](../../geocedg/specs/locus/locus-v2-point-interaction.md), la
[arquitectura aprobada](../architecture/g9u0_r6_semantic_locus_point_interaction_support.md),
la [matriz aprobada de 72 escenarios](../validation/g9u0_r6_semantic_locus_point_interaction_validation_matrix.md)
y el [prompt canónico](../../.github/prompts/tasks/g9u0-r6-semantic-locus-point-interaction-support.prompt.md)
gobiernan el cierre. Los 72 escenarios y 55 métodos focales incluyen las
negativas de cobertura, atomicidad, ownership, lineage y composición. La
aprobación autoral es independiente de la evidencia automatizada y no es
self-approval.

El diseño G9U1 de 17 rutas se preserva en la rama independiente
`feature/g9u1-construction-workspace-planning`, checkpoint
`857de6628489bda0b65a5ba5145e62ca0795fc32`. Su prompt tiene hash canonical-LF
`2319df211f5ea17880b7041844122afca0f2ddced4c6db1fabddce0d53dfa322`.
R6 no lo mergea ni lo ejecuta. Con R6 cerrado, otra tarea debe reconciliar sus
hipótesis con el API publicado y solicitar revisión y autorización propias para
G9U1.

R6 no tiene consumidor Desktop productivo; por decisión autoral su aceptación
diagnóstica es el test-host/API. El smoke GUI queda reservado a G9U1 y deberá
recorrer: Point tool -> click LocusV2/SplineV2 -> create -> drag -> seam crossing
-> ambiguity chooser -> transformed source -> `k=0` -> save/reopen.

El riesgo `G9-R4-PERIODIC-QUARANTINE-NATIVE-ROUNDTRIP` permanece
`OPEN / TRACKED`: persistencia ordinaria de puntos R6 no equivale al round trip
nativo pendiente del estado de cuarentena del ledger de intersección.

### G9U1 - Workspace CeDG Construction

**Estado del diseño:** `PASS — AUTHOR APPROVED`; checkpoint post-R6 inmutable;
reconciliación post-R1 sin novedad material bajo autorización explícita actual.

**Estado de implementación:** `PASS — AUTHOR APPROVED`

Los candidatos, fallos, smokes y requisitos intermedios que siguen se conservan
como cronología de cierre. No revocan el estado vigente ni convierten los
refinamientos post-G9U1 en defectos de la fase aceptada.

Revisión autoral 1: **COMPLETED WITH FINDINGS — NOT PASS**. El checkpoint
`geocedg-g9u1-author-review-checkpoint-1` conserva `b492194082f1adc9f981d85d92a58ef57490196f`.
La estabilización autorizada trabaja en `codex/g9u1-author-review-stabilization-1`,
sin promoción a main ni tag PASS. Menús normales, barra curada, herramientas
propias persistentes y correcciones del productor documental/presentación métrica
se describen en [la revisión](../validation/g9u1_author_manual_review_round1.md).
La salida prevista es **FRONTEND REVIEW CANDIDATE — PENDING AUTHOR RE-SMOKE**;
ninguna ejecución técnica sustituye ese re-smoke.

Revisión autoral 2: el candidato sucesor parte del commit publicado e inmutable
`fa6339204b87385af79331e434778ca16cd8dcf0`. El checklist completo
`docs/validation/g9u1_author_resmoke_checklist.md` es input autoral y no se
reescribe como evidencia del agente; su contenido quedó fijado en el commit de
procedencia de un solo path `01c0bec77a30b43b7ebcf75acacdd098840fa2fe`.
La disposición acotada vive en
`docs/validation/g9u1_author_review_round2.md`: persistencia documental nativa
de invocaciones de user tools, helpers semánticos no visibles por defecto,
edición algebraica ordinaria, enmienda de siete menús, ayuda específica,
pin/group/order de user tools, versión/About central y discoverability de la
dirección semántica. `U1-RV06` conserva exactamente la afirmación histórica de
seis menús como `SUPERSEDED_BY_AUTHOR_ROUND2_AMENDMENT`; `U1-R2-01`–`U1-R2-10`
representan la autoridad vigente. Este sucesor sigue siendo
**IMPLEMENTATION CANDIDATE — PENDING AUTHOR REVIEW**, sin promoción a `main`,
sin tag `geocedg-g9u1-pass` y con re-smoke autoral pendiente.

La ejecución `final-composed` de esta segunda estabilización completó 1.480
tests y dejó verdes los resúmenes canónicos de fase, pero el resultado compuesto
final se conserva como **FAILED**: el check heredado de whitespace del baseline
interpretó como whitespace inválido los 28 hard breaks CommonMark de dos espacios
del checklist. El input autoral byte-exacto no cambia en su commit de procedencia
`01c0bec77a30b43b7ebcf75acacdd098840fa2fe` (SHA-256 canonical-LF
`b87a74b6a1e421e6909c6949a442bd3e935920b57a60f9a571a7ec34f6b89f02`, blob
`b4a2cbb5cca0176be43e1d0c5dad4705683a31ea`). La representación viva sustituye
de forma mecánica y reversible solo esos 28 hard breaks por `<br>` (SHA-256
canonical-LF `ba036c052dfc8e03837c1bae2672623b3e0a813b529f1a87c4ecf6647f0ec26b`, blob
`b253da52983049938dfdb74571b89bc76e112ee4`), sin cambiar afirmaciones ni estados
autorales. Los hashes canónicos del cohort round 2 quedan congelados en la
autoridad versionada. Las ejecuciones técnicas aplicables se conservan como
receipts externos y se reportan en el handoff final; no sustituyen el re-smoke
autoral ni declaran PASS.

Revisión autoral 3: la rama sucesora
`codex/g9u1-author-review-stabilization-3` publicó el candidato técnico
`56cf32c922baefeb30c7dff02dbdd5091107ea1a`, que parte byte-exactamente del candidato
Round 2 publicado. Conserva la evidencia fallida y el checklist autoral. La
corrección acotada identifica el rechazo real de `Revision3.cedg` como una
inicialización de la Construction/metric owner de GeoCeDG en el launcher thread
antes de los gestos Álgebra del Swing EDT. El overload de arranque exclusivo de
GeoCeDG crea e inicializa frame/aplicación sincrónicamente en el EDT, después de
preparar el splash; Classic, Dilate, G9A, `GeoNumeric` y el confinamiento kernel
no cambian. El fixture autoral y el fallback limpio cubren ROW, DOUBLE_CLICK, F2
y FREE_INPUT. Los recursos `helixTopBar.png`/`helixSnapshot.png` se promueven
con provenance y derivados deterministas para frame/package y splash,
respectivamente; el gate de redistribución pública permanece bloqueado.

El catálogo mantiene 11 familias, 18 clusters y 110 acciones. Una nueva
proyección declarativa dentro del mismo perfil —28 grupos de presentación, 12
grupos primarios de toolbar y entries de menú tipadas— organiza
**File, Edit, View, Construction, Options, Automation, Help** sin duplicar
autoridad. File/Edit quedan planos con separadores; Construction contiene
Rectas y vectores, Polígonos, Construcciones derivadas, Círculos y cónicas,
Curvas semánticas y Anotaciones y medios; View/Options reutilizan estado host.
La navegación es view-specific y las preferencias globales no seleccionan un
objeto implícito.

La biblioteca de tools usa store v3: digest crudo del `.ggt`, digest normalizado
por definición (solo `showInToolBar` se neutraliza) y, opcionalmente, PNG acotado
con derivado 64×64 app-only. Una macro embebida equivalente sigue siendo
autoridad de reconstrucción documental mientras la entrada instalada conserva
la presentación; diferencia o conjunto parcial falla cerrado. No se implementa
otro motor Macro ni se hace depender `.cedg` de preferencias externas.

La revisión funcional del autor sobre el checkpoint de producto permanece
separada de la evidencia técnica histórica. Una decisión posterior sobre el SHA
técnico exacto cierra G9U1 como **PASS — AUTHOR APPROVED** mediante un descendiente
exclusivamente de estado; la fase permanece sin autoaprobación.

La última iteración autorizada es exclusivamente de presentación. Conserva los
110 IDs y la única autoridad schema-v2, reduce el splash mediante un nuevo
derivado determinista y añade foreground solo al arranque GeoCeDG. La toolbar
pasa a 11 grupos: completa Move, Punto/Intersección, tres flyouts lineales y
Parámetros; agrupa Curvas semánticas (`Locus V2`, `Spline V2`, Punto sobre curva
semántica) y Navegación (Pan, Zoom por ventana, Acercar, Alejar y Copiar estilo)
mediante las mismas acciones registradas. No cambia kernel, persistencia,
macros, G9A, R6/R1, Continuity ni Classic. El sucesor necesita PHASE/COMPOSED/
FULL propios y un nuevo commit técnico exacto antes de la aprobación autoral por
SHA exigida por ADR 0023.

```text
implementationStarted = true
implementationAuthorized = true
implementationComplete = true
selfApproved = false
authorApprovedDesign = true
authorApprovedImplementation = true
passClaimedImplementation = true
manualAuthorSmoke = PASS
```

**Entradas obligatorias satisfechas:** G9U0-R2 implementation, G9U0-R3,
G9U0-R4, G9U0-R5, G9S1 y G9U0-R6 cerraron `PASS — AUTHOR APPROVED`. Ninguno de
esos cierres autoriza U1 automáticamente. El checkpoint pre-R6 permanece
inmutable y esta rama sucesora reconcilia su contenido contra las APIs R6
publicadas. El diseño sucesor fue aprobado por el autor y la implementación
quedó después cerrada mediante aprobación autoral explícita del SHA técnico.

La revisión post-G9S1 descubrió una dependencia kernel que no cabía en un gate
frontend: la interacción gráfica ordinaria `Point` sobre un Locus V2 necesitaba
una resolución inversa determinista desde un objetivo geométrico hasta una
dirección semántica exacta. G9U0-R6 ya cerró esa dependencia como `PASS — AUTHOR
APPROVED`. G9U1 consumirá `LocusPointInteractionQuery2D`, el resultado tipado de
`LocusPointInteractionResolver2D.resolve(...)` y las operaciones públicas de
creación/movimiento interaction-owned; no reimplementará el resolver ni inferirá
identidad desde render, píxeles, proximidad u orden. La forma exacta
`Point(L, branch, u)` sigue siendo la autoridad de comando/GGBScript y no se
convierte en una API de ratón sintética.

Los prompts históricos G9P, post-R3 y post-R5 permanecen inmutables. El prompt
post-G9S1 de entrada tenía canonical-LF SHA-256
`6451f15d5e0ecb9cadf8e17160a41606b5c8c27924455d1ee08326cad9b74fb4`.
El checkpoint protegido conserva esas 17 rutas en
`feature/g9u1-construction-workspace-planning` con prompt canonical-LF SHA-256
`2319df211f5ea17880b7041844122afca0f2ddced4c6db1fabddce0d53dfa322`.
La autoridad canónica sucesora post-R6 vive en
`.github/prompts/tasks/g9u1-construction-workspace-after-g9s1-r1.prompt.md`;
su hash canonical-LF se congela en la evidencia de esta reconciliación. El
diseño base está aprobado; el sucesor post-R1 está autorizado para producir
un candidato sin autoaprobación. El prompt post-R6 conserva su hash exacto
`561546019efc1e1d5e4367ddde73e9a2b0a0d767343eb9348b46d9e9c06f12df`.

El perfil vivo `apps/geocedg/application-profile.yml` usa schema-v2 en el
candidato implementado; `application-profile-v2.candidate.*` preserva el diseño
histórico. Un catálogo declarativo único alimenta menús, toolbar y help. Las once
familias profesionales aceptadas siguen siendo la taxonomía de alto nivel; el
manifiesto las desarrolla en dieciocho clusters operativos sin crear otra
autoridad. La matriz de completitud clasifica cada acción como `MUST HAVE`,
`SHOULD HAVE`, `DEFERRED` u `OUT OF SCOPE / REQUIRES NEW KERNEL PHASE`; conserva
110 acciones estables. La reconciliación post-R1 preservó 118 escenarios post-R6
y añadió 20 `U1-PAIR` (138); la primera estabilización añadió 15 `U1-RV` (153)
y la segunda añade diez `U1-R2` (163), sin eliminar esa historia. El perímetro
round 2 contiene 204 métodos focales en 21 clases (190 Desktop y 14 shared), con
inventario exacto en la evidencia G9U1 vigente. La enmienda de presentación
proyecta los mismos 110 IDs en siete menús normales; no crea acciones nuevas.
Se retienen `U1-PNT-01`–`U1-PNT-20` para el flujo Point real.

La reconciliación asigna cada defecto observado a su seam normal:

- hit testing de Locus V2 contra el stroke visible, nunca contra el interior
  cerrado/relleno del path y sin tocar la semántica del locus;
- preview Algebra de `SplineV2(...)` en el lifecycle normal de preview de
  comandos, sin construir durante tecleo incompleto;
- inspección de Definition como vista de solo lectura de la definición real;
- indicador radio/check correcto para Description Mode usando el estado del
  árbol Algebra existente, sin preferencia paralela;
- `ZoomWindow` obligatorio mediante el rectángulo de vista existente, accesible
  por menú, toolbar y teclado; pan, zoom in/out, vista estándar y mostrar todos
  son acompañantes acotados, mientras `ZoomPrevious`, `FitSelection`,
  `FitLayer`, vistas nombradas y escala/navegación avanzada siguen en G12;
- entrada libre compatible como `k=0.25` exclusivamente por la transacción
  redefine atómica G9A: el label localiza el objetivo explícito en el contexto
  de comando, pero nunca es identidad durable;
- `Continuity = OFF` mediante el ajuste host existente y un clamp del lifecycle
  GeoCeDG que prevalece sobre preferencias, restart, workspace y carga
  `.cedg`/`.ggb`; no existe segundo ajuste y Classic sigue configurable;
- help/autocomplete/tooltip/status y GGBScript usan los mismos comandos y
  action IDs, con inglés y español completos y fallback explícito a inglés;
- accesibilidad por teclado, nombres accesibles, escala/DPI, errores localizados
  y límites de rendimiento forman parte del mismo gate.

Las acciones Locus V2 y Spline V2 consumen las autoridades G9U0–R5/G9S1.
Transformadas, `COLLAPSED_IMAGE`, métricas total/parcial y rich-result se exponen
sin comandos paralelos. Spline V2 × Spline V2 consume ahora los tokens R1 de roots localmente
certificadas y slots singleton-germ. Varias raíces distintas/opposite-germ pueden
ser elegibles incluso en un span pair; colisiones same-germ, tangencias/contactos
múltiples, monodromía y evidencia insuficiente permanecen rich-only. La
simetría gobierna pair/slot/evidence, no igualdad de tokens opacos entre owners
independientes. No se amplía el caso Locus genérico.

El resultado rico determinista sigue siendo autoridad de intersección. Markers
transitorios solo representan tokens actuales del resultado activo; no son
GeoElement/XML/DAG/Protocol/undo. Crear uno, varios seleccionados o todos los
puntos elegibles es explícito y deshacible; la multi-creación es una transacción
compuesta. El inspector queda abierto para materializaciones repetidas e indica
cuáles ya existen sin usar tokens opacos como labels de layout. La reactivación
de un punto existente pertenece al recompute kernel; crear puntos nunca vistos
por política automática es una acción frontend explícita, visible y opt-in, y
no ocurre durante recompute.

El riesgo `G9-R4-PERIODIC-QUARANTINE-NATIVE-ROUNDTRIP` sigue `OPEN / TRACKED`.
La futura validación U1 debe intentar cerrarlo con un round trip `.cedg` nativo
real de la cuarentena periódica; una referencia de planificación, XML fabricado
o export/import aislado del ledger no basta. Si no se cierra, requiere
disposición autoral explícita antes del cierre global G9. El autor permite
continuar el candidato G9U1 si el experimento es inconcluso sin corrupción ni
violación real del contrato kernel/persistencia; una violación real exige STOP.

La identidad visual es solo frontend y permanece revisable por el autor. Los
roles lógicos futuros `geocedg.brand.topbar` y `geocedg.brand.startup` conservan
una autoridad de procedencia cada uno; esta planificación no integra, copia ni
fabrica `helixTopBar.png` o `helixSnapshot.png`. GeoCeDG Classic sigue siendo
un proceso/ruta diagnóstica visualmente distinto, con preferencias separadas y
la misma preservación semántica compartida.

### Track de refinamiento post-G9U1

```text
TRACK_STATUS = COMPLETE — AUTHOR APPROVED
A6_PRODUCT_IMPLEMENTATION = PASS — AUTHOR APPROVED
A1_PRODUCT_IMPLEMENTATION = PASS — AUTHOR APPROVED
A2_PRODUCT_IMPLEMENTATION = PASS — AUTHOR APPROVED
A4_RESEARCH_DESIGN = COMPLETE / AUTHOR APPROVED
A3_PRODUCT_IMPLEMENTATION = PASS — AUTHOR APPROVED
A3_CLASSIC_FRONTEND = PASS — AUTHOR APPROVED
A5_IMPLEMENTATION = PASS — AUTHOR APPROVED
A7_RESEARCH_DESIGN = AUTHOR APPROVED
A7_PRODUCT_IMPLEMENTATION = PASS — AUTHOR APPROVED
REMAINING_PRODUCT_IMPLEMENTATION_AUTHORIZED = false
G9B_HARD_DEPENDENCY = false
```

Este track recoge trabajo deliberadamente excluido del alcance acotado de G9U1
o identificado después de su cierre. `DEFERRED BEYOND G9U1` significa fuera de
G9U1, no necesariamente después de G9B, y ningún ítem reabre ni invalida
`G9U1 = PASS — AUTHOR APPROVED`.

| ID | Disposición viva | Acción futura | Alcance y capa esperada |
|---|---|---|---|
| A1 | `PASS — AUTHOR APPROVED` | `CLOSED` | Proveniencia de constructor de `SplineV2`: cada ocurrencia fuente/interpolación aporta cero, una o varias addresses semánticas exactas a `Length`/`LocusLength`. La definición ordenada directa, el slot y los IDs durables forman la clave relativa; no hay inferencia por coordenadas o proximidad. Kernel compartido, specs spline/métrica y persistencia |
| A2 | `PASS — AUTHOR APPROVED` | `CLOSED` | `LocusLength(L,A,B,"direction","boundary","same-position")` selecciona explícitamente dirección, borde abierto y política de misma address. Conserva magnitud no negativa, autoridad rica y defaults previos; no introduce signo algebraico, shortest ni nueva autoridad de endpoints. Kernel compartido y contrato métrico público |
| A3 | `PASS — AUTHOR APPROVED`; frontend Classic `PASS — AUTHOR APPROVED` | `CLOSED` | Especializa la transacción G9A3 mediante contrato constructor V2 versionado, mapa completo de roles estables, evolución de dependencias/revisiones y P3-R1. `RETAIN` conserva identidad y permite solo recolocación mínima forzada por DAG; el fallback legacy exige selección explícita, IDs frescos e informe de impacto completo. El slice Classic 5 consume la evaluación tipada mediante confirmación localizada sin duplicar semántica; Web no cambia |
| A4 | `RESEARCH COMPLETE / DESIGN AUTHOR APPROVED` | `CLOSED AS A3 INPUT` | La decisión autoral acepta P3 y su refinamiento/enmienda explícita P3-R1: se conserva el intervalo previo si sigue siendo legal; si nuevas dependencias lo impiden, solo se admite la recolocación mínima determinista forzada por el DAG. El rollback actual restaura identidad/DAG/orden XML; no conserva referencias Java ni convierte navegación del Construction Protocol en autoridad. A3 implementa en candidato el mecanismo kernel acotado para el éxito compatible, no un nuevo rollback |
| A5 | `PASS — AUTHOR APPROVED` | `CLOSED` | Conserva la identidad del paquete por digest crudo y la equivalencia exacta por digest versionado. Ante definiciones distintas con el mismo comando, el binding documental explícito gobierna comando y toolbar; la entrada persistente queda deshabilitada solo en ese documento, sin desinstalarse ni sustituir la macro embebida. El cierre incluye las correcciones B/C de reconstrucción Tool Manager y rollback de carga `.ggb`; expand/detach y equivalencia cross-version quedan como capacidades opcionales futuras, no deuda A5 |
| A6 | `PASS — AUTHOR APPROVED` | `CLOSED` | `Point(L,u)` omite solo `branchKey` cuando la definición válida/determinista contiene exactamente una rama y `u` pertenece a exactamente un componente. Cero, varias o elegibilidad cambiante fallan explícitamente; se persisten la rama, el linaje de componente y el contrato proveedor concretos, sin orden, coordenadas ni proximidad. Kernel compartido y superficie pública Locus V2 |
| A7 | `PASS — AUTHOR APPROVED`; ownership G12 | `CLOSED AS BOUNDED G12 SLICE` | El candidato inicial `b249a62...` estableció cursor vigente/stale y centro no cuadrado; los sucesores `ee0f6acd...` y `ff45382...` conservaron los hallazgos de los smokes intermedios. El candidato final autor-aprobado `ed3f19a...` separa vigencia del cursor de estado interactivo, arma ZoomWindow sin temporización, sincroniza selección menú/toolbar y mantiene feedback en filas propias con editores expansibles. Conserva Zoom In/Out heredado, Escape, relación X/Y y factor común 10 con bindings independientes. La [matriz A7](../validation/post_g9u1_a7_navigation_design_matrix.md) mantiene fuera ZoomPrevious, FitSelection/FitLayer, vistas nombradas, escalas generales/impresión, 3D, Web y rediseño global. Capa view/workspace; viewport, cámara, DPI y navegación nunca determinan coordenadas, métrica, identidad ni proveniencia geométrica |

#### Orden seleccionado por el autor

```text
AUTHOR_SELECTED_EXECUTION_ORDER
NOT_A_SEMANTIC_DEPENDENCY_CHAIN

G9U1 PASS
  -> A6
  -> A1
  -> A2
  -> A4
  -> A3
  -> A5 PASS
  -> A7 bounded G12 navigation slice PASS
  -> PRE-G9B-S1 stabilization/DXF (R1/R2 PASS — AUTHOR APPROVED)
  -> PRE-G9B-S2 construction Text/property correctness (PASS — AUTHOR APPROVED)
  -> PRE-G9B-S3 construction Text view-zoom behavior (PASS — AUTHOR APPROVED)
  -> PRE-G9B-S4/R1/R2 independent presentation sizing (PASS — AUTHOR APPROVED)
  -> PRE-G9B-D1 licensing/assets/deployability (PASS — AUTHOR APPROVED; PROFILE NC APPROVED)
  -> PRE-G9B-P0 presentation themes / Preferences consolidation / 1.0.0 baseline
     (PASS — AUTHOR APPROVED)
  -> PRE-G9B-P1 public surface / G9X1 default / PROFILE NC packaging
     (PASS — AUTHOR APPROVED; author smoke PASS)
  -> POST-P1 ROADMAP / TECHNICAL-DEBT DISPOSITION (planning only)
  -> separate later author decision on the next productive gate, G9B included
  -> G9C
  -> G9 global closeout
  -> G9U2
```

El candidato A5 inicial `8b4464feac5759fc6ca086adf79aadad0d968ef7`
se conserva como evidencia histórica: la auditoría final confirmó dos defectos
de lifecycle en la reconstrucción Tool Manager y en el rollback de carga
`.ggb`. El candidato corregido
`a3c8831b0569f72d1ccaf1d2eaf18e9417975377`, árbol
`f6828ce18726710e8c2b6823d6fd638dc54106ba`, resolvió ambos y fue aprobado
explícitamente por el autor. Su `INFRA_UNIT`
`verification-f5f4730dfa4f4819b95ea874fc6038da` y su `PHASE`
`verification-45904ab9782247b19f22c90b7d23b34c` resultaron `ACCEPTED / COMPLETE`;
la selección A5 ejecutó 58 pruebas sin fallos, errores, omisiones ni
diagnósticos. La aprobación cierra A5, no autoriza A7 ni altera las puertas de
G9B, G9C, G9U2 o G10.

El orden A4 antes de A3 evita diseñar compatibilidad V2 sobre supuestos todavía
no caracterizados de rollback/orden. A7 conserva ownership G12 aunque se adelante
como slice de ejecución. Tras cerrar ese track, el autor pidió la extensión
pre-G9B descrita más abajo. Solo una decisión autoral posterior a S1/D1/P1 podrá
volver a seleccionar y autorizar el primer slice productivo G9B; aquí no se
selecciona ninguna familia ni se autoriza implementación.

#### POST-G9U1-A1 — proveniencia de ocurrencias SplineV2 aprobada

El candidato A1 admite `Length(S,A,C)` y `LocusLength(S,A,C)` cuando `A` y
`C` tienen exactamente una ocurrencia actual en la definición ordenada directa
del constructor `SplineV2`. La clave versionada es relativa a source raíz e
imagen R5, lista constructora, slot e identidad durable del punto. Cada slot se
mapea al knot canónico, componente y seam/lift vigentes; un nudo compartido por
spans no duplica la address. Repetir el mismo punto en varios slots produce
ambigüedad explícita, mientras dos puntos distintos con coordenadas iguales
siguen siendo ocurrencias distintas.

La métrica rica conserva la autoridad G7 y el escalar sigue siendo un adaptador
guardado. A1 no cambia signo, recorrido, wrap ni política de misma posición, no
añade `Path` o un comando `Point`, y no proyecta puntos arbitrarios. Recompute
ordinario conserva la relación; invalidez temporal falla cerrada; save/reopen,
undo/redo y copy/remap reconstruyen la proveniencia desde DAG e IDs durables.
Solo las imágenes de similitud R5 con linaje fuente explícito heredan la
address; otras familias permanecen no admitidas. El candidato
`1f862dccba6a1f685b718f8e43bf92153fc22f12` fue aprobado expresamente por el
autor y publicado como fast-forward; `selfApproved=false`. La matriz y recibos
del candidato se preservan como evidencia histórica de esa aceptación.

#### POST-G9U1-A2 — política explícita de recorrido aprobada

El candidato A2 añade solo la sobrecarga rica
`LocusLength(L,A,B,"direction","boundary","same-position")`. Los vocabularios
públicos estables son `forward|reverse`, `strict|stop-at-end|wrap-to-start` y
`zero-length|full-cycle`; no serializan nombres u ordinales de enums internos.
La forma rica previa conserva el default `forward/strict/zero-length` y ningún
`Length` cambia: el escalar sigue siendo magnitud no negativa guardada.

Dirección selecciona ruta, nunca signo. `strict` rechaza un destino
inalcanzable; `stop-at-end` conserva valor parcial y cobertura incompleta;
`wrap-to-start` suma solo ambos lados del borde global, sin chord conector y con
conectividad geométrica falsa. Ninguna política atraviesa gaps internos. En
periodicidad, el seam canónico y el dominio fundamental siguen siendo
autoridad; `full-cycle` solo se admite para una componente periódica aprobada.
El resultado rico retiene dirección, segmentos ordenados, borde, wrap,
alcanzabilidad, conectividad, estado y outcome. Los textos de política son
inputs DAG normales, reconstruibles por save/reopen, undo/redo y copy/remap.
A2 reutiliza sin cambios los endpoints semánticos y la proveniencia A1; no
añade coordenadas, proximidad, `Path`, shortest o una nueva familia de comandos.
El candidato `c0a018ab01c0b44a7ed1fb33010bf2481e30ac2a` fue aprobado
expresamente por el autor y publicado como fast-forward; `selfApproved=false`.
La matriz y los recibos del candidato se preservan como evidencia histórica de
esa aceptación.

#### POST-G9U1-A4 — posición de construcción y rollback

La [caracterización A4](../architecture/post_g9u1_a4_construction_position_rollback_characterization.md)
y su [matriz reproducible](../validation/post_g9u1_a4_construction_position_characterization_matrix.md)
separan identidad durable, DAG, orden de evaluación, `ceList`, índice mutable,
orden XML, presentación/navegación del Construction Protocol, referencia Java y
snapshots undo/redo. El autor aprobó investigación, diseño y P3 en
`b12d9ad04a766e893b120f3155250d5f1654c19b`, árbol
`930e58379dfe2e87e80d1ac81963636809274c41`; A4 no cambió producto y esa
decisión no autorizó por sí sola A3.

El candidato de diseño selecciona P3: una redefinición V2 compatible debe
preservar el intervalo procedimental relativo entre anchors supervivientes no
afectados, siempre dentro de los límites de predecesores/dependientes. El mismo
índice numérico no es identidad y la sola equivalencia topológica es
insuficiente: el host actual puede mover una salida compatible de nueva
instancia a través de un vecino independiente. El rollback existente sí
reconstruye el XML de entrada y con ello identidad durable, DAG y orden de
construcción exactos; puede reemplazar instancias Java y no restaura el paso de
navegación del Protocolo como estado semántico.

A3 recibió autorización separada y su candidato R1 reemplazante implementa el
mecanismo kernel acotado de captura/validación de anchors y recolocación mínima
forzada por DAG para la ruta compatible exitosa. No rediseña el rollback XML
existente. El Construction Protocol sigue siendo una
consecuencia de la construcción kernel y nunca un mecanismo de redefinición,
rollback o identidad.

#### POST-G9U1-A3-R1 — redefinición avanzada y fallback legacy explícito

El [diseño A3](../architecture/post_g9u1_a3_v2_compatible_redefine.md), la
[enmienda V2](../../geocedg/specs/locus/locus-v2-public-surface.md) y la
[matriz](../validation/post_g9u1_a3_v2_compatible_redefine_matrix.md) forman la
autoridad A3 `PASS — AUTHOR APPROVED`. El candidato aprobado sustituyó, sin
apilarse, al candidato revisado
`4373c81b4961d0ab802eff0d77e28fc577586d75`.
La compatibilidad exige contrato
provider/family/schema/role/cardinality completo y un identificador versionado
de constructor semántico V2; el cambio admitido de dependencias publica el DAG
candidato y evoluciona revisiones, revalidando bindings A1/A2/V2.

Los grupos multi-output se identifican por la relación completa
`stableOutputRole -> PersistentGeoId` de un único productor, nunca por ordinal;
su orden canónico solo hace determinista comparación/serialización. P3-R1 usa
exclusivamente evidencia precapturada, incluidos elementos GeoGebra ordinarios
como witnesses locales de transacción sin identidad durable. Mantiene el
intervalo anterior cuando es legal y, si el DAG lo impide, recoloca solo el
grupo hasta la cota legal más cercana, preservando el orden no afectado. P3-R1
es una enmienda/refinamiento explícito de P3 aprobada por el autor, no mera
equivalencia topológica: `destination = clamp(oldSlot,
requiredPredecessorBound, requiredDependentBound)` y nunca cualquier orden
topológico válido.

Fallo de `RETAIN` no autoriza `FRESH`. El preflight tipado solo ofrece fallback
legacy cuando el redefine host es válido, el proveedor clasifica reemplazo real
y el cierre downstream CeDG tiene impacto completo. Ejecutarlo exige modo legacy
explícito, retira el cierre antiguo y usa identidades frescas en una sola
operación undoable. Ciclo, plan stale, impacto incompleto o estructura host
inválida no ofrecen fallback. El kernel nunca pregunta al usuario y reutiliza la
transacción y rollback XML G9A3; no cambia Construction Protocol.

El [handoff frontend](../architecture/post_g9u1_a3_r1_frontend_handoff.md)
registra el slice Classic 5 `PASS — AUTHOR APPROVED`. La ruta compatible ejecuta solo
`ADVANCED_RETAIN`; el fallback host-válido exige confirmación explícita y muestra
todo el impacto tipado completo. Cancelar no muta; aceptar selecciona exactamente
`LEGACY_REPLACEMENT` como una única operación Undo. Estados inválidos, ambiguos,
no admitidos o stale no ofrecen fallback; Web permanece fuera de alcance y la
autoridad semántica continúa en el kernel.

#### A6-OP1 — hardening de interpretación del exit code de `ripgrep`

La inspección A6 no encontró scripts/wrappers ejecutables del repositorio que
invoquen `rg` o interpreten su exit code. La regla queda codificada una sola vez
en la autoridad raíz de agentes para PowerShell y otros workstations:

```text
rg exit 0 = búsqueda válida con una o más coincidencias
rg exit 1 = búsqueda válida sin coincidencias
rg exit >= 2 = error real de ejecución

A6-OP1_PRODUCT_PHASE_EFFECT = NONE
A6-OP1_IS_NOT_A6_GEOMETRIC_SEMANTICS = true
A6-OP1_IS_NOT_A_G9B_DEPENDENCY = true
```

No se duplicó la regla entre prompts ni se cambió tooling. A6-OP1 queda resuelto
como cambio documental/operacional sin efecto de fase productiva, geometría o
dependencia G9B.

### Track PRE-G9B — estabilización, deployability y promoción pública

**Estado:** track `COMPLETE — AUTHOR APPROVED`; S1, R1, R2, S2, S3, S4, S4-R1,
S4-R2, D1, P0 y P1 están `PASS — AUTHOR APPROVED`. D1 conserva como historia su
audit/disposition y su checkpoint de licensing framework/payload closure; aprobó
PROFILE NC para la composición auditada exacta sin crear ni publicar binario
alguno. P0 cierra los tres temas de presentación cerrados, la consolidación de
Preferences en `Layout & Presentation` y la versión canónica visible `1.0.0`, con
smoke autoral **PASS** y `selfApproved=false`. P1 está `PASS — AUTHOR APPROVED`
con smoke autoral **PASS**: promueve la superficie pública, deja PROFILE NC
técnicamente empaquetable y no publica nada. Generar un paquete NC no es
publicarlo: el tag, la release y cualquier distribución de binarios siguen
requiriendo una decisión autoral separada, y la distribución comercial sigue
bloqueada por términos externos. El cierre registra cuatro deudas abiertas en la
disposición post-P1 de más abajo.

El [diseño de la extensión](../architecture/pre_g9b_stabilization_deployability_design.md)
define esta secuencia de puertas autorales de calendario:

| ID | Alcance | Estado vivo |
|---|---|---|
| `PRE-G9B-S1` | reproducir/corregir DXF contra G5/G9X1 y estabilización acotada, separando los contratos UI no triviales | `PASS — AUTHOR APPROVED`; integra R1/R2, evidencia automática final y smoke autoral sin autorizar S2+ |
| `PRE-G9B-S1-R1` | población DXF geométrica tipada y consumo de componentes continuos certificados | `PASS — AUTHOR APPROVED`; `geocedg-dxf-geometric-2d/v1` preservado; evidencia en [informe S1](../validation/pre_g9b_s1_dxf_stabilization_candidate_report.md) y [caracterización R1](../architecture/pre_g9b_s1_periodic_locus_and_complete_population_characterization.md) |
| `PRE-G9B-S1-R2` | existencia Locus V2 y certificación de componentes continuos válidos en kernel compartido | `PASS — AUTHOR APPROVED`; [arquitectura](../architecture/pre_g9b_s1_r2_locus_existence_components_design.md), [spec normativa](../../geocedg/specs/locus/locus-v2-existence-components.md), [ADR 0027 aceptado](../adr/0027-locus-v2-existence-and-continuous-valid-components.md) y [matriz](../validation/pre_g9b_s1_r2_locus_existence_validation_matrix.md) |
| `PRE-G9B-S2` | corrección de transacción Text Properties y fuente de objeto de construcción hasta al menos 10 pt, con contratos internos separados | `PASS — AUTHOR APPROVED`; [informe de cierre](../validation/pre_g9b_s2_text_property_font_candidate_report.md); `selfApproved=false`, sin autorizar S3+ |
| `PRE-G9B-S3` | comportamiento visual de Text de construcción ante zoom, sin autoridad geométrica del viewport | `PASS — AUTHOR APPROVED`; [informe de cierre](../validation/pre_g9b_s3_text_view_scaling_candidate_report.md) y contrato normativo en [construction-text-view-scaling.md](../../geocedg/specs/ui/construction-text-view-scaling.md); `selfApproved=false`, sin autorizar S4+ |
| `PRE-G9B-S4` | tamaños independientes de UI general, menú, iconos, Algebra, Construction Protocol, Graphics y Graphics2 | `PASS — AUTHOR APPROVED`; integra R1/R2, PHASE de reemplazo aceptada y smoke autoral final; [informe de cierre](../validation/pre_g9b_s4_application_presentation_sizing_candidate_report.md); `selfApproved=false` |
| `PRE-G9B-D1` | inventario, investigación primaria, disposición humana, remediación autorizada y verificación de deployability | `PASS — AUTHOR APPROVED`; PROFILE NC `APPROVED`; 39/39 JAR externos y 46/46 fonts trazados; revisión profesional aceptada; word mark OEPM `M4403138` presentada/pendiente; PROFILE COMMERCIAL no autorizado; [informe final](../validation/pre_g9b_d1_closeout_report.md); `selfApproved=false` |
| `PRE-G9B-P0` | temas de presentación cerrados, consolidación de Preferences en `Layout & Presentation` y fijación de la versión canónica `1.0.0` | `PASS — AUTHOR APPROVED`; smoke autoral **PASS** (corrección de versión visible `1.0` -> `1.0.0` aplicada e integrada); candidato técnico `14b4eb135b090a412154a9b2fbfbef85f6705bc5`, tree `7eef19e2251361637b64377e72993311fd31301a`; PHASE `PRE-G9B-P0` `verification-d919002ce43b413e9172751205af4ac4` `ACCEPTED / COMPLETE`; [informe de candidato](../validation/pre_g9b_p0_presentation_theme_candidate_report.md) y [contrato normativo](../../geocedg/specs/ui/application-presentation-theme.md); `selfApproved=false`; no promociona package/distribution state ni autoriza P1 |
| `PRE-G9B-P1` | promoción de la superficie pública LocusV2/SplineV2 y del DXF extendido G9X1, compatibilidad Classic/archivos históricos, generalización del packaging y preparación de release PROFILE NC | `PASS — AUTHOR APPROVED`; smoke autoral **PASS**; candidato técnico `cac345ae2ba29bb983613f7fb66461b4d063c87b`, tree `71153c3b95b974225c16e52fd177501ec7537663`; PACKAGING NC `verification-938fbfcbbd514c58b12caca2653d10ac`, PACKAGING INTERNAL `verification-9e2f073dcb8847729255c5dc634ae553`, PHASE `verification-1f875e6221f34f0f8b6026ae5c093359` y FINAL `verification-13530e3b53634771b0796cabb9910c07`, todos `ACCEPTED / COMPLETE`; LocusV2/SplineV2 y `cedg.export.dxf.extended` pasan a default GeoCeDG de forma independiente; `--enableLocusV2` se conserva como override bidireccional; perfiles `INTERNAL`/`NC`/`COMMERCIAL` con COMMERCIAL fail-closed; set NC completo generado y verificado; [informe de candidato](../validation/pre_g9b_p1_public_surface_and_nc_packaging_candidate_report.md) y [matriz](../validation/pre_g9b_p1_validation_matrix.md); `selfApproved=false`; no publica, no etiqueta y no autoriza distribución comercial. Continuación correctiva acotada: legal bundle reconciliado a documentos generales profile-neutrales con la condición de distribución en el notice del perfil, evidencia D1 fechada preservada, identidad INTERNAL conservada y auditoría de la guía de usuario frente a los defaults promovidos. Deudas abiertas registradas en el cierre: `TD-P1-SEMANTIC-LENGTH-INTERSECTION` y `TD-P1-PACKAGING-SUMMARY` |

El cierre D1 vigente está documentado en el [informe final](../validation/pre_g9b_d1_closeout_report.md), con índices compactos para [PROFILE NC](../licensing/geocedg_profile_nc.md) y [PROFILE COMMERCIAL](../licensing/geocedg_profile_commercial.md). Conserva como historia el [informe de cierre de payload](../validation/pre_g9b_d1_six_payload_closure_continuation.md), el [audit factual](../validation/pre_g9b_d1_licensing_assets_deployability_research_audit.md), el [informe de licensing/disposition y remediación acotada](../validation/pre_g9b_d1_licensing_disposition_and_bounded_remediation_candidate.md) y el [plan de remediación](../validation/pre_g9b_d1_remediation_plan_candidate.md). Las autoridades vivas son la [matriz machine-readable](../../geocedg/validation/pre-g9b-d1/component-disposition.json), el [docket humano](../validation/pre_g9b_d1_human_decision_docket.md), la [matriz de componentes](../licensing/component-matrix.md), el [asset manifest](../../geocedg/resources/assets-manifest.yml), el [source-access manifest](../../geocedg/resources/source-access-manifest.json) y la [evidencia de solicitud de marca](../licensing/trademark-registration/README.md).

PACKAGING `verification-368265e284424ff788917717f271c28d` y STATIC
`verification-ef12293ff46d48cba5d7ea3c280fecd5` están `ACCEPTED / COMPLETE`
sobre `bd378db3…`. La asociación `.cedg` ya estaba correctamente materializada
en el MSI; el defecto era un falso negativo del verificador anterior, corregido
para decompilar el modelo WiX 5 y validar determinísticamente extensión, MIME,
ProgId, verbo open y destino `GeoCeDG.exe`.

Los cuatro originales del autor permanecen fuera de la autoridad versionada en
`artifacts/GeoCeDG-author-inbox/PRE-G9B-S1-DXF/`; tras registrar su tamaño y
SHA-256, solo las copias byte-exactas de las dos construcciones fuente pasaron
al corpus de regresión. Los DXF observados y las regeneraciones siguen sin
versionarse, sin convertir `artifacts/` en autoridad. La elipse
se reproduce primero contra su mapping G5 exacto. LocusV2 se traza por el
preflight G9X1 semántico. SplineV2 consume ese mismo contrato mientras resulte
suficiente; un nuevo contrato de fidelidad o entidad DXF `SPLINE` requeriría una
subfase separada, no una ampliación silenciosa del bugfix.

S1 precede los slices obligatorios S2, S3 y S4; solo entonces siguen D1, P0 y P1
por decisión autoral. La disposición humana exigida por D1 precede a P0, que fija
la versión canónica `1.0.0` sin promocionar el package/distribution state. P1
conserva la decisión de superficie pública y de release, ya sin cambio de versión. Ninguna de estas relaciones
añade una dependencia semántica a G9B, reabre G9U1/A1–A7, amplía G12 ni autoriza
G10 productivo. Después de P1 seguirá siendo necesaria otra decisión explícita
del autor para volver a G9B.

El testigo `m = LocusV2(U,R)` demuestra una inconsistencia acotada del modelo
actual: `[-pi,pi)` es dominio canónico periódico legítimo, pero el punto
seleccionado `S` y el midpoint `U` son `DEPENDENCY_UNDEFINED` en un intervalo
interno. R2 no adivina sus fronteras a partir de muestras. Propone que el
generador publique dominio y hechos estructurales, que la capacidad de raíz
aporte evidencia intervalar del selector exacto y que un certificador compartido
ensamble existencia, componentes continuos y `COMPLETE | NOT_ESTABLISHED` por
revisión. Rendering, métricas, intersecciones, Point/Path y DXF deberán declarar
por separado cuándo un resultado local es admisible y cuándo pueden afirmar
completitud global. El diseño no cambia producto ni registra un selector PHASE.

### POST-P1 ROADMAP / TECHNICAL-DEBT DISPOSITION

**Estado:** `PLANNING ACTION — NOT AN IMPLEMENTATION AUTHORIZATION`. Ejecutada
como candidato por `PRE-G9B-R0`; su disposición vigente está en el
[track PRE-G9B-R](#track-pre-g9b-r--estabilización-final-deuda-semántica-y-preparación-de-autoría)
más abajo. Las cuatro filas de esta tabla conservan su origen y su redacción
original; `PRE-G9B-R0` corrige el alcance de dos de ellas sin eliminar ninguna.

Cerrada `PRE-G9B-P1`, la siguiente acción del roadmap es una disposición de
planificación, no una puerta productiva. Su finalidad es decidir dónde se
resuelve cada deuda abierta y solo después qué gate productivo corresponde. No
se presupone que la siguiente implementación sea G9B.

| ID | Origen | Tipo | Estado |
|---|---|---|---|
| `TD-P1-SEMANTIC-LENGTH-INTERSECTION` | P1-D1, smoke autoral de P1 | kernel semantic / provenance / metric endpoint | `OBSERVED — REQUIRES CHARACTERIZATION/DESIGN` |
| `TD-P1-PACKAGING-SUMMARY` | P1-D2, smoke autoral de P1 | external tooling / reporting | `OBSERVED — SMALL BOUNDED MAINTENANCE` |
| `TD-VERIFY-RECEIPT-RECOVERY` | anterior a P1 | verification infrastructure | `PRE-EXISTING — NON-BLOCKING` |
| `TD-G9X1-HISTORICAL-PIN` | anterior a P1 | verification / historical authority reconciliation | `PRE-EXISTING — NON-BLOCKING` |

`TD-P1-SEMANTIC-LENGTH-INTERSECTION`. `Length(S,P,Q)` puede quedar indefinido
cuando `S` es una `SplineV2` y un extremo es un punto materializado desde una
intersección `SplineV2` × `SplineV2`. No es error numérico de la spline: la
resolución métrica actual admite puntos semánticos cuyo source es `S` y
occurrences únicas de puntos constructores, mientras que un punto de
`Intersect[R,"token"]` porta provenance de intersección y no es consumido por esa
resolución. La evidencia de intersección spline-pair ya conserva por lado
identidad de locus, revisión semántica, branch, componente, parámetro semántico y
evidencia de token/currentness. Cualquier solución futura debe consumir
provenance semántica explícita, nunca coordenadas ni proximidad, y caracterizar
al menos selección inequívoca del lado correspondiente a `S`, currentness,
token retention/reactivation, copy/reopen, autointersecciones, source A/B,
ambigüedad, redefine, persistencia y tests focales con regresiones. Requiere
caracterización y contrato semántico antes de elegir fase; no es un arreglo
rápido y no está autorizada su implementación.

`TD-P1-PACKAGING-SUMMARY`. El resumen de consola del build sigue emitiendo
`PUBLIC REDISTRIBUTION = BLOCKED PENDING LICENSE/ASSET APPROVAL` también para un
paquete NC correcto. Composición, legal bundle, manifest, installers e identidad
PROFILE NC son correctos; el defecto se limita al reporting. La corrección
debería derivar el resumen del distribution profile en lugar de mantener una
frase global histórica. Es candidata a una tarea pequeña e independiente
posterior a P1; no se corrigió en el cierre porque habría invalidado el candidato
ya sometido a FINAL y al smoke autoral.

`TD-VERIFY-RECEIPT-RECOVERY`. El flujo vigente produce evidencia FINAL
reproducible, pero no siempre emite un artifact separado conforme a
`verification-receipt.schema.json`. No deben fabricarse receipts ni hashes. No
bloquea P1 y no es defecto geométrico ni productivo; necesita una tarea acotada
de infraestructura de verificación.

`TD-G9X1-HISTORICAL-PIN`. `tools/agent/verify-g9x1-extended-dxf.ps1` conserva un
hash histórico cuya autoridad evolucionó legítimamente en `PRE-G9B-S1-R1`. La
reconciliación futura debe distinguir snapshot histórico, autoridad viva sucesora
y relación de supersesión o blob congelado, en lugar de sustituir el hash. No
reabre G9X1: `G9X1 = PASS — AUTHOR APPROVED` se mantiene.

El riesgo `G9-R4-PERIODIC-QUARANTINE-NATIVE-ROUNDTRIP` sigue `OPEN / TRACKED` y
requiere disposición autoral explícita antes del cierre global G9; esta
disposición post-P1 debe decidir también cómo se relaciona con las cuatro deudas
anteriores. Ninguna de estas entradas autoriza G9B, G9C, G9U2, G10 productivo,
G12 adicional, DXF `SPLINE` exacto, PROFILE COMMERCIAL ni contactos con
GeoGebra/OpenGeoProver.

### Track PRE-G9B-R — estabilización final, deuda semántica y preparación de autoría

**Estado:** `PRE-G9B-R0` está `PASS — AUTHOR APPROVED` (decisión autoral de
2026-09-17, con un cambio de planificación requerido ya aplicado). `R1` está
`AUTHOR APPROVED FOR PROMOTION — RETAINED PRE-EXISTING BASELINE DEFECT`;
`R1-R1`, `R2`, `R2-E0/E1` y `R3` están `PASS — AUTHOR APPROVED`, con sus
registros de cierre enlazados en la secuencia; `R3` se aprobó sobre su
descendiente correctivo `PRE-G9B-R3-R1` (decisión autoral de 2026-09-28).
`R3-C1` está `PASS — AUTHOR APPROVED` (decisión autoral de 2026-09-29);
`R3-C1-U1` está `PASS — AUTHOR APPROVED` (decisión autoral de 2026-09-29);
`R3-X1` está `PASS — AUTHOR APPROVED` (decisión autoral de 2026-09-29);
`R3-X2` es `NOT NEEDED`, porque `R3-X1` resuelve las dos deudas del evaluador; `R4` está `PASS — AUTHOR APPROVED` (decisión autoral de 2026-09-30)
sobre su descendiente correctivo `13d1192b5`; `R5-A` está `PASS — AUTHOR APPROVED` (decisión autoral de 2026-09-30)
sobre `4804f505`; `R5-B` está `PASS — AUTHOR APPROVED` (decisión autoral de 2026-10-01) sobre `a1d96746` (`R5-B-R2`); `R6` está `PASS — AUTHOR APPROVED` (decisión autoral de 2026-10-01) sobre `4333d032`;
`PRE-G9B-R6-plus` está `PASS — AUTHOR APPROVED — PUBLISHED` (cierre global autoral de 2026-10-15, [registro de cierre](../validation/pre_g9b_r6_plus_g_closeout_record.md), publicado como `main` `b9bdb1e1`; todas sus subfases cerradas, véase la secuencia); historial anterior: `PLANNING PASS — AUTHOR APPROVED / PRODUCT IMPLEMENTATION NOT AUTHORIZED` (alcance definido y [plan](../architecture/pre_g9b_r6_plus_minitrack_plan.md) aprobado por el autor el 2026-10-01, [registro de cierre](../validation/pre_g9b_r6_plus_planning_closeout_record.md); `PRE-G9B-R6-plus-P0` está `PASS — AUTHOR APPROVED — PUBLISHED`, [registro de cierre](../validation/pre_g9b_r6_plus_p0_closeout_record.md); `A` dividida en `A-1` (`PASS — AUTHOR APPROVED — PUBLISHED`, [registro de cierre](../validation/pre_g9b_r6_plus_a1_closeout_record.md); paquete de preparación `PASS — AUTHOR APPROVED`, [registro de cierre](../validation/pre_g9b_r6_plus_a1_prompt_closeout_record.md)) y `A-2` (`PASS — AUTHOR APPROVED — PUBLISHED`, [registro de cierre](../validation/pre_g9b_r6_plus_a2_closeout_record.md); revisión 3, [informe de candidato](../validation/pre_g9b_r6_plus_a2_candidate_report.md); [prompt canónico](../../.github/prompts/tasks/pre-g9b-r6-plus-a2-layer-domain-and-hidden-layer-persistence.prompt.md) `AUTHORIZED FOR IMPLEMENTATION`, [registro de decisiones autorales de la preparación](../validation/pre_g9b_r6_plus_a2_author_decisions_record.md), [informe de caracterización](../validation/pre_g9b_r6_plus_a2_preparation_characterization_report.md); paquete de preparación `PASS — AUTHOR APPROVED`, [registro de cierre y autorización](../validation/pre_g9b_r6_plus_a2_prompt_closeout_record.md)), [registro de decisiones autorales de `A`](../validation/pre_g9b_r6_plus_a_author_decisions_record.md); `B` (`PASS — AUTHOR APPROVED — PUBLISHED`, [registro de cierre](../validation/pre_g9b_r6_plus_b_closeout_record.md); [informe de candidato](../validation/pre_g9b_r6_plus_b_candidate_report.md); [prompt canónico](../../.github/prompts/tasks/pre-g9b-r6-plus-b-export-surface-and-export-area.prompt.md) `AUTHORIZED`, [registro de decisiones autorales de `B`](../validation/pre_g9b_r6_plus_b_author_decisions_record.md); paquete de preparación `PASS — AUTHOR APPROVED`, [registro de cierre](../validation/pre_g9b_r6_plus_b_prompt_closeout_record.md)); `D0` (`PASS — AUTHOR APPROVED — PUBLISHED`, [registro de cierre](../validation/pre_g9b_r6_plus_d0_closeout_record.md); [informe de candidato](../validation/pre_g9b_r6_plus_d0_candidate_report.md); [prompt canónico](../../.github/prompts/tasks/pre-g9b-r6-plus-d0-normative-unit-system-design.prompt.md) `AUTHORIZED`, [registro de decisiones autorales de `D0`](../validation/pre_g9b_r6_plus_d0_author_decisions_record.md); paquete de preparación `PASS — AUTHOR APPROVED`, [registro de cierre y autorización](../validation/pre_g9b_r6_plus_d0_prompt_closeout_record.md)); `D1` (`PASS — AUTHOR APPROVED — PUBLISHED`, [registro de cierre](../validation/pre_g9b_r6_plus_d1_closeout_record.md); [informe de candidato](../validation/pre_g9b_r6_plus_d1_candidate_report.md); [prompt canónico](../../.github/prompts/tasks/pre-g9b-r6-plus-d1-unit-system-implementation-and-status.prompt.md) `AUTHORIZED`, [registro de decisiones autorales de `D1`](../validation/pre_g9b_r6_plus_d1_author_decisions_record.md); paquete de preparación `PASS — AUTHOR APPROVED`, [registro de cierre y autorización](../validation/pre_g9b_r6_plus_d1_prompt_closeout_record.md)); deuda `DEBT-R6PLUS-FILE-INSERT-SURFACE` (superficie Archivo → Insertar con Insertar archivo y Aplicar plantilla para `.cedg` y `.ggb`, sin presentar archivos OFF; registrada el 2026-10-03) asignada por decisión autoral de planificación de 2026-10-03 a `F3` (`PLANNED — AUTHOR APPROVED — PUBLISHED — IMPLEMENTATION NOT AUTHORIZED`, [registro de decisiones autorales de `F3`](../validation/pre_g9b_r6_plus_f3_author_decisions_record.md); debe cerrarse antes del cierre global de `PRE-G9B-R6-plus`); `C` (`PASS — AUTHOR APPROVED — PUBLISHED`, smoke autoral `PASS WITH ACCEPTED PRE-EXISTING DEBT`, [registro de cierre](../validation/pre_g9b_r6_plus_c_closeout_record.md); revisión 1, [informe de candidato](../validation/pre_g9b_r6_plus_c_candidate_report.md); [prompt canónico](../../.github/prompts/tasks/pre-g9b-r6-plus-c-2d-export-completion.prompt.md) `AUTHORIZED FOR IMPLEMENTATION`, [informe de caracterización](../validation/pre_g9b_r6_plus_c_preparation_characterization_report.md), [registro de decisiones autorales de la preparación](../validation/pre_g9b_r6_plus_c_author_decisions_record.md); paquete de preparación `PASS — AUTHOR APPROVED`, [registro de cierre y autorización](../validation/pre_g9b_r6_plus_c_prompt_closeout_record.md)); la actividad correctiva posterior a `C` `PRE-G9B-R6-plus-C-X1` (`PASS — AUTHOR APPROVED — PUBLISHED`, smoke autoral `PASS`, [registro de cierre](../validation/pre_g9b_r6_plus_c_x1_closeout_record.md)) resuelve `OBS-R6PLUS-CLASSIC-PICTURE-DIALOG-OFF-EDT` sin cambiar el orden operativo; `E1` dividida por el autor en `E1-L` (`PASS — AUTHOR APPROVED — PUBLISHED`, [registro de cierre](../validation/pre_g9b_r6_plus_e1_l_closeout_record.md)) y `E1-P` (`PASS — AUTHOR APPROVED — PUBLISHED`, [registro de cierre](../validation/pre_g9b_r6_plus_e1_p_closeout_record.md)), con lo que `E1` queda `PASS — AUTHOR APPROVED — PUBLISHED`; `OBS-R6PLUS-PACKAGED-CLASSIC-DIAGNOSTIC-LAUNCHER` abierta y preexistente; ninguna otra subfase autorizada);
`R7` está `PASS — AUTHOR APPROVED — PUBLISHED` (decisión autoral de 2026-10-15 sobre el candidato `0120cc40`, [registro de cierre](../validation/pre_g9b_r7_closeout_record.md); publicado el 2026-10-15 como `main` `372da89f` con la etiqueta anotada `geocedg-pre-g9b-r7-pass`); antes `EXECUTION AUTHORIZED — TECHNICAL CANDIDATE PENDING AUTHOR REVIEW` (autorización autoral de 2026-10-15 sobre la base publicada `b9bdb1e1`, [registro de entrada](../validation/pre_g9b_r7_phase_entry_record.md); antes `DESIGNED — NOT AUTHORIZED`, bloqueada hasta el cierre de `PRE-G9B-R6-plus`); el ADR de compatibilidad de `R5-B` (ADR 0031) está
`ACCEPTED — AUTHOR APPROVED` (decisión autoral de 2026-09-30 sobre `c459de9a`), y el prerrequisito
de `Dot`/XML de `R5-B` está satisfecho por el mantenimiento `PASS — AUTHOR APPROVED`. `selfApproved=false`.

`PRE-G9B-R0` ejecuta la acción de planificación declarada arriba como
`POST-P1 ROADMAP / TECHNICAL-DEBT DISPOSITION`. No es una puerta productiva
nueva y no presupone que la siguiente implementación sea G9B. `PRE-G9B-R` es el
identificador propuesto para el trabajo que esa disposición ordena; la familia
`R` significa *readiness/remediation* y, como `S`, `D` y `P`, no ocupa un
identificador semántico G9 ni es todavía una fase de verificación registrada.

Las autoridades del candidato son el
[diseño escalonado](../architecture/pre_g9b_r_final_stabilization_and_authoring_readiness_design.md),
la [matriz de disposición](../validation/pre_g9b_r0_technical_debt_disposition_matrix.md),
el [informe de candidato](../validation/pre_g9b_r0_characterization_candidate_report.md)
y la [evidencia machine-readable](../../geocedg/validation/pre-g9b-r0/pre-g9b-r0-disposition.json).

El testigo autoral `artifacts/author-input/post-p1-defects/SeveralDefects.cedg`
(SHA-256 `c0cbdb8e…`) permanece inalterado y sin versionar, conforme a la
política de `artifacts/`.

#### Caracterización de las tres observaciones

| ID | Observación | Clasificación | Capa | Fase propietaria |
|---|---|---|---|---|
| `D1` | no se materializan puntos de intersección entre `LocusV2 a` y `SplineV2 d` | `INTENTIONALLY UNSUPPORTED CURRENT CAPABILITY` — **no es un defecto** | kernel, solo si el autor autoriza una extensión | ninguna; requiere `AD-R0-1` |
| `D2` | `SplineV2` no da ayuda contextual, abre la ventana genérica de ayuda de entrada y es incómodo de construir | `MISSING FRONTEND EXPOSURE AND INCORRECT CONTEXTUAL HELP`; **no requiere extensión del kernel** en las formas abiertas | Desktop/frontend y localización | `R4` |
| `D3-a` | `Midpoint(D, C + (1, 0))` se rechaza como ambiguo al redefinir | `INCORRECTLY REJECTED` | kernel compartido | `R3` |
| `D3-b` | nueve causas distintas colapsan en un único estado `AMBIGUOUS` | `INCORRECTLY REPORTED` | tipado de estado en kernel + presentación Desktop | `R3` |

`D1` es conformidad con
`geocedg/specs/curves/spline-v2-pair-materialization.md` §1,
`semantic-spline-2d.md` §5.2, ADR 0018 y ADR 0021 Decisión 1: los pares
`LocusV2 × LocusV2` genéricos siguen siendo rich-only. La evidencia decisiva es
el propio ledger persistido del testigo: `e = Intersect(d, a)` se serializa con
la versión de formato **no-par** `4`, `nextIncarnation = 1`, linaje
`g9u0-public-locus-pair-intersection/v1` y **0** entradas durables, mientras
`g = Intersect(a, c)` lleva `nextIncarnation = 5`, linaje
`g9u0-public-intersection/v1` y **4** entradas — los cuatro tokens exactos con
los que el autor materializó `I`, `J`, `K` y `L`. El exportador emite la versión
de par si y solo si existe un binding de par, de modo que la versión `4` de `e`
prueba que nunca se asignó ninguno. Queda una hipótesis acotada sin resolver: si
`e` es un resultado `SUCCESS` con aislamiento de par no establecido o un estado
`UNSUPPORTED`. Cualquier extensión futura exige un ADR nuevo que enmiende ADR
0021 Decisión 1 y una enmienda normativa; no forma parte de `PRE-G9B-R`.

`D3-a` es una asimetría de código, no un problema de la expresión: publicación y
evaluación de redefine usan **la misma proyección directa** sobre las entradas
del algoritmo padre **con manejo opuesto de nulos** — la publicación descarta
las entradas sin identidad persistente y la evaluación lanza. El registro
persistido de `E` lo prueba: sus dependencias son `geo:0ec40b8a…` (`C`) porque
`D` no participa y se descartó al publicar. Corolario: cualquier redefine de
`E`, incluso reintroducir `Midpoint(D, C)`, toma el mismo lanzamiento. Un
arreglo ingenuo no basta; solo una clausura transitiva a través del auxiliar no
registrado restituye `{C}`, y esa clausura es una tercera regla nueva que debe
adoptarse en ambos lados a la vez. Ningún documento en disco enuncia hoy la
regla normativa de proyección de dependencias durables: `R3` debe escribirla.

#### Decisión autoral sobre D1 y extensión del track

La revisión autoral confirma la caracterización de R0 y, en particular, mantiene
`D1` como `INTENTIONALLY UNSUPPORTED CURRENT CAPABILITY`. **`D1` no es un defecto
y no se reescribe como deuda técnica.** El comportamiento rich-only actual de los
pares semánticos genéricos no soportados sigue siendo conforme a los contratos
aprobados vigentes.

El autor decide además que la materialización de puntos por token exacto entre
curvas semánticas es una capacidad importante de GeoCeDG y debe incorporarse
explícitamente al track `PRE-G9B-R` antes de su cierre. Esta decisión sustituye
**únicamente** la conclusión de planificación de R0 según la cual la extensión
quedaba fuera de `PRE-G9B-R`. No invalida la caracterización factual de `D1`, ni
los contratos históricos, ni la aprobación vigente de `G9S1`/`G9S1-R1`, ni
ninguna evidencia existente.

Deben mantenerse separadas dos afirmaciones:

| | Afirmación |
|---|---|
| **Hecho de producto vigente** | los pares semánticos genéricos no soportados siguen siendo rich-only |
| **Decisión autoral de roadmap** | `PRE-G9B-R` incluirá una extensión diseñada por separado para ampliar la materialización por token exacto hasta donde la prueba semántica lo permita |

`AD-R0-1 = AUTHOR DECIDED — INCLUDE LOCUS V2 PAIR MATERIALIZATION AS A
PRE-G9B-R CAPABILITY EXTENSION`. El objetivo es más amplio que el par mixto
observado: `R2-E0` debe investigar y, donde sea semánticamente defendible,
habilitar la materialización para `SplineV2 × SplineV2` certificado (línea base
de referencia aprobada), `SplineV2 × LocusV2` genérico, `LocusV2` genérico
`× SplineV2`, `LocusV2` genérico `× LocusV2` genérico, e imágenes y
composiciones semánticas soportadas de esas familias cuya provenance siga siendo
certificable. La elegibilidad debe basarse en capacidad y provenance semánticas
explícitas, nunca en el nombre de clase Java. `SeveralDefects.cedg` es fixture
objetivo obligatorio cuando `R2-E1` llegue a autorizarse.

Ni el ADR ni la especificación normativa de la extensión se crean aquí: son
salidas de `R2-E0` tras autorización separada. Este cierre **no autoriza** `E0`
ni `E1`.

#### Disposición de deuda

| ID | Disposición R0 | Fase propietaria |
|---|---|---|
| `TD-P1-SEMANTIC-LENGTH-INTERSECTION` | `RETAIN — RESCOPED`; no es un problema de materialización de intersecciones y es independiente de `D1` (`PARTIALLY_COUPLED`, sin dirección de dependencia) | `R2` |
| `TD-P1-PACKAGING-SUMMARY` | `RETAIN`; sigue abierto y sin guarda de perfil; tres acoplamientos deben moverse en el mismo candidato | `R1` |
| `TD-VERIFY-RECEIPT-RECOVERY` | `RETAIN — RESCOPED`; el flujo **nunca** emite receipt, no "no siempre"; el gating del factory ya está completo y faltan productores para tres entradas | `R1` |
| `TD-G9X1-HISTORICAL-PIN` | `RETAIN`; exactamente un pin obsoleto, medido: `e5de67f5…` histórico frente a `f2a0cacc…` vivo, superado por `e5260fc7d` en `PRE-G9B-S1-R1` | `R1` |
| `G9-R4-PERIODIC-QUARANTINE-NATIVE-ROUNDTRIP` | `RETAIN`; cierre **propuesto** en `R1-R1` sujeto a `AD-R0-3`; el residuo son tres ítems, no dos | `R1-R1` |
| `TD-R0-SPLINEV2-TOOLTIP-INVALID-SYNTAX` | `NEW`; el único texto contextual que el producto muestra anuncia un grado 2 que la propia validación rechaza | `R4` |
| `TD-R0-REDEFINE-AMBIGUOUS-VOCABULARY` | `NEW`; nueve causas colapsan en `AMBIGUOUS`, incluido un rechazo correcto por cambio de familia | `R3` |
| `TD-R0-GGBSCRIPT-STRATEGY-RESTORE` | `NEW`; `catch (Throwable)` por línea y restauración de la estrategia de lookup fuera de todo `finally` | `R6` |
| `TD-R0-G9U1-Q02-BINDING` | `NEW`; `U1-Q02` está ligado a un test que no ejecuta su procedimiento declarado | `R1-R1` |

Nada se elimina del roadmap: cada identificador preexistente conserva su origen
y su estado registrado.

#### Secuencia propuesta

| ID | Alcance | Estado |
|---|---|---|
| `PRE-G9B-R0` | caracterización, disposición de deuda y diseño escalonado | `PASS — AUTHOR APPROVED`; `DOCUMENTATION_STATUS_ONLY`; `selfApproved=false` |
| `PRE-G9B-R1` | deuda de verificación y operacional acotada (receipt, resumen de packaging, pin G9X1) | `AUTHOR APPROVED FOR PROMOTION — RETAINED PRE-EXISTING BASELINE DEFECT`; publicado en `main` como fast-forward limpio: commit `8cc42981e5cf37ecfd9306f706a836abbe9cd33c`, tree `425669b77d8abd1324c0bca2081b79fe60f4ab95`; candidato técnico congelado `36c8d754a05b8394428ffb9505ec4e541fdf93eb`, tree `7cab60ab1c76578fba6ec2ecbac193905a19eae3`, base `78983cab36ca0cafbb63b3b1bec7392bce5c0424`; clase `OPERATIONAL_VERIFICATION_INFRASTRUCTURE`; única campaña FINAL autorizada `verification-8763e250d1be413f83e54429b5923ca3`, plan hash `defe8ab4692af05430464974c3d5e8e029ff7d64ecbc1822c07ff91593c744e0`, cobertura `COMPLETE` (40/40) pero veredicto `REJECTED_SEMANTIC` (no `ACCEPTED`), sin receipt emitido ni fabricado; cierra `TD-VERIFY-RECEIPT-RECOVERY`, `TD-P1-PACKAGING-SUMMARY` y `TD-G9X1-HISTORICAL-PIN`; retiene `BASELINE-GUIDE-RESOURCE-LF-MATERIALIZATION` como deuda base preexistente ajena al delta de R1, para resolución antes de congelar la siguiente fase; excepción autoral explícita a la exigencia normal de cierre FINAL en verde; `selfApproved=false`; no autoriza ninguna fase sucesora — ver [registro de cierre](../validation/pre_g9b_r1_closeout_record.md) y [informe de candidato](../validation/pre_g9b_r1_verification_and_operational_debt_candidate_report.md) |
| `PRE-G9B-R1-R1` | cierre del round trip nativo de cuarentena periódica | `PASS — AUTHOR APPROVED`; candidato técnico congelado `183fe18d14b4cbf3ae84a485f7feeabd63304f1c`, tree `af00ab4caf0a71c6edcb6706def3f836d9b94ebf`, base `d0c4bef1e9bd4677c90659598d60443a298caf2d`; aceptación congelada `PHASE G9U1` `verification-0908f63196844d359bd212e997450ee9` `ACCEPTED / COMPLETE` (13/13); cierra `TD-R0-G9U1-Q02-BINDING` y resuelve `G9-R4-PERIODIC-QUARANTINE-NATIVE-ROUNDTRIP`; retiene `BASELINE-G9U1-BRANDING-EVIDENCE-PIN`; registro de cierre `51a6b096335938bb2580eb3b8e1101db0f2f1575` en `main`; `selfApproved=false` — ver [registro de cierre](../validation/pre_g9b_r1_r1_closeout_record.md) |
| `PRE-G9B-R2` | provenance semántica del extremo métrico (`Length`/`LocusLength`) | `PASS — AUTHOR APPROVED`; candidato técnico congelado `f451f603cb4c9e7f887cbfef3ad6cf90800f98a5`, tree `c82d0e4a869b3c094b2cf802216573257e0db240`, base `51a6b096335938bb2580eb3b8e1101db0f2f1575`; `PHASE -Phase G9S1-R1` `verification-9b8743ca78714821ac4eb9810cc76139`, `PHASE -Phase G9U0-R6` `verification-eed461f5907c4bedb055b6ce6887ec5b` e `INTEGRATION` `verification-df533754a9c94fe6b51e0f52e7ef0f1c`, todas `ACCEPTED / COMPLETE`; cierra `TD-P1-SEMANTIC-LENGTH-INTERSECTION`; registro de cierre `a222b82aad821e3e0c0aa93145a57b7050f024c8` en `main`; `selfApproved=false` — ver [registro de cierre](../validation/pre_g9b_r2_closeout_record.md) |
| `PRE-G9B-R2-E0` | diseño de la extensión de materialización por token exacto para pares Locus V2 | `PASS — AUTHOR APPROVED` dentro del cierre conjunto `PRE-G9B-R2-E0/E1` (fila siguiente); tipo `SEMANTIC CAPABILITY EXTENSION DESIGN`; capa kernel compartido / contrato geométrico normativo |
| `PRE-G9B-R2-E1` | implementación de la materialización por token exacto para pares Locus V2 | `PASS — AUTHOR APPROVED` (cierre conjunto `PRE-G9B-R2-E0/E1`); candidato aprobado `60cb1a2aa14cec3b700b492f94ba01ad449ba962`, tree `a3f4778df434e61f4238727c1f1cc49461d28852`, descendiente correctivo acotado de `3d13ea72f64c241d11759617dbdff70e373e6a50`, base `a222b82aad821e3e0c0aa93145a57b7050f024c8`; `PHASE -Phase G9S1-R1` `verification-faad72ceb5bc4c22aadf4268b5ddc373` e `INTEGRATION` `verification-0370524a1e244559818a964777485f77`, ambas `ACCEPTED / COMPLETE`; retiene `TD-LOCUS-EVALUATOR-SEGMENT-DRIVER-UPDATE`, `TD-LOCUS-EVALUATOR-INLINE-LITERAL-DEPENDENCY` y `TD-UPSTREAM-RECORD-E0-E1-PURPOSE` y registra la política de deuda `Ri`; registro de cierre `ef120a54f035b85df014e89c3916cb3a26f5f933` en `main`; `selfApproved=false` — ver [registro de cierre](../validation/pre_g9b_r2_e0_e1_closeout_record.md) |
| `PRE-G9B-R3` | corrección de redefine (`D3-a` y `D3-b`) | `PASS — AUTHOR APPROVED` (decisión autoral de 2026-09-28); candidato técnico aprobado `89fab9d1ee09f95f5c21f61bced46a102366b2ef`, tree `e3ff7c34a6cf3ad40cdd737e463ced5a9f3066e5`, descendiente correctivo `PRE-G9B-R3-R1`; FINAL `verification-f363f882a106457e839d05e0ac40becb` (40/40, receipt `c4d9a8bf0a8ab86df40faf0971ef1fa0d625684ba8dc92a78275be06eab3e0fa`); registro de cierre en `main`. Historia: candidato técnico congelado `c1f3ed61691eb351c06caf2283e90bcc28152d76`, tree `ca913cb23f5303c8b802fbfd5eea9b9d403358e9`, base `ef120a54f035b85df014e89c3916cb3a26f5f933`; clase escalada a `GLOBAL_IMPACT` por la disposición autoral de reanudación de `AD-R0-6`; FINAL `verification-deda408e65c24e5091e6a54fe9c99922` (40/40, con receipt) y `PHASE -Phase POST-G9U1-A3` `verification-daed7b6949f2494687263f3fa40afca4`; `PRE_G9B_R3_AUTHOR_SMOKE = PASS`, evidencia aportada por el autor; `selfApproved=false` — ver [registro de cierre](../validation/pre_g9b_r3_closeout_record.md), [informe de candidato](../validation/pre_g9b_r3_candidate_report.md) e [informe correctivo](../validation/pre_g9b_r3_r1_corrective_candidate_report.md) |
| `PRE-G9B-R3-C1` | corrección del rollback atómico y de la clausura de predecesores del portapapeles | `PASS — AUTHOR APPROVED` (decisión autoral de 2026-09-29); candidato técnico aprobado `aeb40e16a334cdd6eaa52b8182c71e9743f715fe`, tree `0776268095f385606f22664420d082d6d945fb98`, base `89d481b1b3eef36c429f920178d5e5de6c0149e3`; clase `GLOBAL_IMPACT`; FINAL `verification-1c5cc16a60db4937a1be29ae69cd4749` (40/40, receipt `b078e1b878d91d3e8f11263c3e675b9b9ad34149371cd5345ea36a7b2c099da9`); smoke autoral **PASS**; severidad `HIGH`; resuelve `TD-CLIPBOARD-ATOMIC-ROLLBACK-PROTOCOL` y `TD-CLIPBOARD-CONSTANT-INPUT-PREDECESSOR-CLOSURE`; `selfApproved=false` — ver [registro de cierre](../validation/pre_g9b_r3_c1_closeout_record.md) e [informe de candidato](../validation/pre_g9b_r3_c1_candidate_report.md) |
| `PRE-G9B-R3-C1-U1` | corrección de la clausura constructiva ordinaria del portapapeles | `PASS — AUTHOR APPROVED` (decisión autoral de 2026-09-29); candidato técnico aprobado `c595adc5ff5a8cc1b1df0b77850b633fad942926`, tree `270d1cfb0ad4076b119040a87e5cb7db14fef2c9`, base `68169dc0f026eb43b3bdae41fb69c3796cc41ad0`; clase `GLOBAL_IMPACT`; FINAL `verification-bff478802c8d464095428ac5f8768988` (40/40, receipt `e48ca6971b777750df6f32dd36b87137b5394b4205e7fc7ee61c0d4ff9d2326e`); resuelve `TD-CLIPBOARD-UPSTREAM-CONSTANT-INPUT-DEGRADATION`; `selfApproved=false` — ver [registro de cierre](../validation/pre_g9b_r3_c1_u1_closeout_record.md) e [informe de candidato](../validation/pre_g9b_r3_c1_u1_candidate_report.md) |
| `PRE-G9B-R3-X1` | extensión certificada de puntos de expresión en el modelo de construcción | `PASS — AUTHOR APPROVED` (decisión autoral de 2026-09-29, smoke autoral **PASS**); candidato técnico aprobado `8ab7dddc726c044b6e019e007bca5af938e834d1`, tree `7f75e3c669609be6369ddc0651e082370c96760f`, base `78134aa8bc6ac30b65ffd916713fd3ca0502e6c6`, reconciliación aceptada `a624e4ad21d1b073c1153c55ae01c46cb491728a` (recibo `7a4c4825447a9966e82268ecd09e4f9aba4f293f36493705d2310b57c5454400`); clase `GLOBAL_IMPACT`; FINAL `verification-ecdb8e4845064b46af2ec1df49963418` históricamente `REJECTED_VERIFICATION_CORE / UNTRUSTED` por inventario derivado obsoleto, reconciliado por `GOV-R` sin nueva campaña pesada; resuelve `TD-LOCUS-CERTIFIED-CONSTRUCTION-EXPRESSION-POINT` (`certified-construction-program/v2`, gramática acotada `P+V`, `V+P`, `P-V`) y, bajo la política `Ri`, `TD-LOCUS-EVALUATOR-SEGMENT-DRIVER-UPDATE` y `TD-LOCUS-EVALUATOR-INLINE-LITERAL-DEPENDENCY`; `selfApproved=false` — ver [registro de cierre](../validation/pre_g9b_r3_x1_closeout_record.md), [informe de candidato](../validation/pre_g9b_r3_x1_candidate_report.md) y [registro de reconciliación](../validation/pre_g9b_r3_x1_catalog_reconciliation_record.md) |
| `PRE-G9B-R3-X2` | corrección del evaluador reconstruible | `NOT NEEDED` (decisión autoral de 2026-09-29): el autor aprobó `R3-X1`, que resuelve ambas deudas del evaluador bajo la política `Ri` (`RESOLVED_IN_X1` para las dos); sin autorización de implementación |
| `PRE-G9B-R4` | herramienta `SplineV2` y herramienta de lista ordenada | `PASS — AUTHOR APPROVED` (decisión autoral de 2026-09-30, smoke autoral **PASS**); candidato aprobado `13d1192b573656ab032df5d54f4372c3f32a2849`, tree `3bda0491c9990c418d232a6ac963597ac2b1ad26`, descendiente correctivo del candidato inicial `558c15c9537fdde8c1915fd34e810d7ade969f93` (técnicamente aceptado, superado, no aprobado); clase congelada `BOUNDED_PHASE`, `PHASE -Phase PRE-G9B-R4` `verification-ffc495c4fcbf467082bbaf75d8e54a06` `ACCEPTED / COMPLETE`; `selfApproved=false` — ver [registro de cierre](../validation/pre_g9b_r4_closeout_record.md) |
| `PRE-G9B-R5-A` | índice, esquema y navegación de la guía bilingüe | `PASS — AUTHOR APPROVED` (decisión autoral de 2026-09-30, smoke autoral **PASS**); candidato aprobado `4804f5057082f6eb233263bf8635e2754875f3cc`, tree `52b24a3d3d433d44f8cd186f925e2b443b12b277`, base `cfed55fad3f8b3fb5b55954f72fe43fe9ec2ab4e`; clase congelada `BOUNDED_PHASE`, `PHASE -Phase PRE-G9B-R5-A` `verification-a9ffbed6632a47538c601149f4bd0483` y `STATIC` `verification-407c9036a9db4e0282866c13038d63c3`, ambas `ACCEPTED / COMPLETE`; `selfApproved=false` — ver [registro de cierre](../validation/pre_g9b_r5_a_closeout_record.md) |
| `PRE-G9B-R5-B` | superficie canónica de comandos en inglés | `PASS — AUTHOR APPROVED` (decisión autoral de 2026-10-01, smoke autoral **PASS**); candidato final aprobado `a1d96746a42c5ba7fc83d8909647083f11616009`, tree `61af3ce965cf279924ab44486d93ca87886229e6` (`R5-B-R2`), sobre `919adc8e` (`R5-B-R1`) y `7bc113af` (inicial), ambos técnicamente aceptados, superados y no aprobados; base `504a19f7e655ef50c4bfa8095a07f94c11b27a01`; clase congelada `INTEGRATED_PHASE`, `INTEGRATION` `verification-c23ef3bd3b8146f6a7ac64517e469dd1` `ACCEPTED / COMPLETE` 19/19; implementa [ADR 0031](../adr/0031-canonical-english-command-surface-compatibility.md) (`ACCEPTED — AUTHOR APPROVED`); `selfApproved=false` — ver [registro de cierre](../validation/pre_g9b_r5_b_closeout_record.md); **no es un cambio solo de frontend** |
| `PRE-G9B-R6` | puerta de compatibilidad GGBScript con matriz machine-readable | `PASS — AUTHOR APPROVED` (decisión autoral de 2026-10-01, smoke autoral **PASS**); candidato técnico aprobado `4333d032f2e3b309ef9a22913686609c951b6f52`, tree `a781559e72ce4b56f6d6b3b871689fcf4e893c78`, base `e7401734b4ef76d8f79dd4b0535845304937e4f7`; reconciliación documental `D_R6_DOC` `dd486b594a86b4853575e61e872d65325d05647e` (cohorte técnica `T_R6`, sin delta de producto); clase congelada `OPERATIONAL_VERIFICATION_INFRASTRUCTURE`, impacto `PHASE_LOCAL`, `INFRA_UNIT` `verification-2968b49a32834743a361e5511b544d1a`, `STATIC` `verification-09701faa95f3447db42ab47c657b1295` y `PHASE -Phase PRE-G9B-R6` `verification-0115a60739804474b1c1bba79b132f0c`, todas `ACCEPTED / COMPLETE`, sin `FINAL`; matriz de capacidades de 162 filas sobre `ALGEBRA_INPUT`, `GGBSCRIPT` y `GGBSCRIPT_EXECUTE` en EN/ES; `TD-R0-GGBSCRIPT-STRATEGY-RESTORE` resuelta; se publica en `main` con este cierre por avance rápido ordinario sin force; `selfApproved=false` — ver [registro de cierre](../validation/pre_g9b_r6_closeout_record.md) |
| `PRE-G9B-R6-plus` | refinamiento final de esta versión de GeoCeDG (mini-track) | `PASS — AUTHOR APPROVED — PUBLISHED` (cierre global autoral de 2026-10-15, [registro de cierre](../validation/pre_g9b_r6_plus_g_closeout_record.md); todas las subfases cerradas; publicado el 2026-10-15 como `main` `b9bdb1e1`); anterior: `PLANNING PASS — AUTHOR APPROVED / PRODUCT IMPLEMENTATION NOT AUTHORIZED` (decisión autoral de 2026-10-01; a nivel del mini-track significa ausencia de autorización general: cada subfase se autoriza por separado, véanse sus filas; aclarado por G el 2026-10-14, `DQ-G-8`); candidato de planificación `147dac8d838df9ee62c0ae9c4fa296b28b9b9b8f`, tree `4122e5626a26d5e039e97d33def6ea9b1993c8b8`, sobre `9b8bc5b10a7ef61da0095853ea4c572ca06bfa72`; reconciliación documental `D_R6PLUS_PLAN` `af2aa1133620e49d68ac469ee8d10d273498cd95`, tree `b6bd75cd0f1eea5dbb2910b4a2a962ee8f239620`, sin delta de producto; clase `DOCUMENTATION_STATUS_ONLY`, `STATIC` `verification-9a3a79ecf3314e6fa58b3ad6fdff4dad` y `verification-a9163ec657c14298beb729dbad266eec`, ambas `ACCEPTED / COMPLETE`; [plan del mini-track](../architecture/pre_g9b_r6_plus_minitrack_plan.md), [informe](../validation/pre_g9b_r6_plus_planning_candidate_report.md) y [registro de cierre](../validation/pre_g9b_r6_plus_planning_closeout_record.md); entrega cortes acotados sin mover el ownership de G11, G12 ni G15; la aprobación cubre solo la planificación y no autoriza `P0` ni ninguna subfase; se publica en `main` con este cierre por avance rápido ordinario sin force; `selfApproved=false` |
| `PRE-G9B-R6-plus-P0` | caracterización integrada y candidatos de diseño normativo | `PASS — AUTHOR APPROVED — PUBLISHED` (decisión autoral de 2026-10-02 sobre `T_R6PLUS_P0` `6b7fd5de343b6556b384e71a9345907e7944d1e5`, tree `cfff3a016956e32dd9503ca6c666a49ea794c2dc`; [registro de cierre](../validation/pre_g9b_r6_plus_p0_closeout_record.md); autorizada solo para caracterización y diseño; sin implementación de producto; decisiones abiertas sin resolver); [prompt](../../.github/prompts/tasks/pre-g9b-r6-plus-p0-integrated-characterization-and-design.prompt.md) enmendado como contrato de ejecución; base `babf20c7c03d0454e2da6760bf5d1fc3fa546f6b` (`P_R6PLUS_PLAN`), tree `3f7abded9163324a3142ad7446fb4e6c85407809`; [informe de candidato](../validation/pre_g9b_r6_plus_p0_characterization_design_candidate_report.md) con los candidatos de diseño de `A` a `F2`; dependencia dura: aprobación autoral de la planificación, ya registrada; predecesor recomendado: ninguno; puerta global: ninguna propia; clase congelada `DOCUMENTATION_STATUS_ONLY`, aceptación `STATIC` |
| `PRE-G9B-R6-plus-A-1` | espacio de trabajo de capas: capa de trabajo de sesión, modo de un solo uso en el grupo Mover, barra de estado, orden numérico en la Vista Algebraica y ocultación efectiva en las vistas normales (pintado y hit-testing) con estado `SESSION`; sin ampliación de dominio, sin serialización nueva y sin cambios en los exportadores | `PASS — AUTHOR APPROVED — PUBLISHED` (decisión autoral de 2026-10-02, smoke autoral **PASS**, sobre `T_R6PLUS_A1` `2a71133ad622e18e9963b04a466a92665a784722`, tree `e9bf297f4307b8ab027c64b6e791870ac1d55e93`; [registro de cierre](../validation/pre_g9b_r6_plus_a1_closeout_record.md); implementación autorizada el 2026-10-02 sobre `069c7a03da92f2c30f015815a0aa278e7356b356` (tree `707c0b557ed93de3aaf4fea7d76bb643fb20411a`); [informe de candidato](../validation/pre_g9b_r6_plus_a1_candidate_report.md); [prompt canónico](../../.github/prompts/tasks/pre-g9b-r6-plus-a1-layer-workspace-session.prompt.md) sobre `562e2bb1e77b249b9c97c2e6e06e8b123d6de900`, tree `9f578093f2f3cba481f5630fe827fd3ef08cff61`; decisiones autorales de 2026-10-02 en el [registro](../validation/pre_g9b_r6_plus_a_author_decisions_record.md); paquete documental de preparación `PASS — AUTHOR APPROVED` sobre `T_R6PLUS_A1_PROMPT` `3c5aba19b2efd4b65d6f7b7deba6d3b19611630b`, [registro de cierre](../validation/pre_g9b_r6_plus_a1_prompt_closeout_record.md); aceptación `PHASE -Phase PRE-G9B-R6-plus-A-1` + `INTEGRATION` sobre el mismo commit, sin `FINAL`); dependencia dura: `P0`; predecesor recomendado: `P0`; puerta global: cierre del mini-track en `G`; clase aceptada por el autor `INTEGRATED_PHASE` (`PHASE` registrada + `INTEGRATION`), congelada al autorizarse |
| `PRE-G9B-R6-plus-A-2` | ampliación del dominio de capas a `0..99` y persistencia de las capas ocultas, con su impacto de serialización y compatibilidad (pérdida aceptada de compatibilidad hacia lectores antiguos, `AQ-L1c`) | `PASS — AUTHOR APPROVED — PUBLISHED` (decisión autoral de 2026-10-04, smoke autoral **PASS**, sobre `T_R6PLUS_A2` `06a2ea6b4523a71f9f84fefca39e7d3b2b717e64`, tree `a05d84fd0e4ddcff27e15b2e09757ae28d36debb`; `FINAL` `verification-814f89fabe834b78ad29f08d78729081` `ACCEPTED / COMPLETE`; [registro de cierre](../validation/pre_g9b_r6_plus_a2_closeout_record.md); `OBS-R6PLUS-NEW-DOCUMENT-PREFERENCE-NUMERIC-SAVE-PROMPT` cerrada; revisión 3 sobre `c1c08e9016c7c52446a3b6cd51856cdf7e67e20d`, cuyo `FINAL` `verification-e81bd96094fc47f080a3b234448834a9` queda como evidencia histórica de ese candidato: un `File → New` completado es la línea base guardada, corrección focal autorizada por el autor del defecto preexistente `OBS-R6PLUS-NEW-DOCUMENT-PREFERENCE-NUMERIC-SAVE-PROMPT`, reproducido en `P_R6PLUS_D1` `2941ddf2` y no causado por `A-2`; quedan registradas sin implementar `OBS-R6PLUS-EXPORT-PREVIEW-ABSENT` (no probada como regresión de `A-2`; a caracterizar antes o durante `C`) y la mejora `ENH-R6PLUS-WORKING-LAYER-DIRECT-ENTRY` (propietario preferente `F2`; implementación no autorizada); revisión 2 tras la caracterización focal de las rutas Base64 y URL no nativas sobre `e3cbdc60743b9f91490f7bb6a80f789d87a8f814`, cuyo `FINAL` `verification-b7942a8be41c44728a1a6b6289ecf08a` queda como evidencia histórica de ese candidato: esas sustituciones completas del documento confirman ahora las capas ocultas del documento cargado; la observación `OBS-R6PLUS-NONNATIVE-DOCUMENT-REPLACEMENT-SESSION-RESET` queda registrada, sin corregir y pendiente de disposición antes del cierre global de `PRE-G9B-R6-plus`; [prompt canónico](../../.github/prompts/tasks/pre-g9b-r6-plus-a2-layer-domain-and-hidden-layer-persistence.prompt.md) preparado sobre `f467eb4563de7a7eb162da1b74954f9f847fa9d3`, tree `ece51c96117d6cbd55bc200d29c5240686516da9` (planificación local de `F3`, sin delta de producto respecto de `P_R6PLUS_D1`); decisiones autorales de la instrucción de preparación de 2026-10-03 en el [registro](../validation/pre_g9b_r6_plus_a2_author_decisions_record.md); [informe de caracterización](../validation/pre_g9b_r6_plus_a2_preparation_characterization_report.md); paquete de preparación `PASS — AUTHOR APPROVED` sobre `T_R6PLUS_A2_PROMPT` `0e50626f70107376e691df6dea7bfcfe06de5c0a` con las disposiciones `DQ-A2-1`–`DQ-A2-11` ([registro de cierre y autorización](../validation/pre_g9b_r6_plus_a2_prompt_closeout_record.md)); implementación autorizada por el autor el 2026-10-03; [informe de candidato](../validation/pre_g9b_r6_plus_a2_candidate_report.md)); dependencia dura: `A-1`; condición previa: resolución autoral explícita de la interacción entre Open y las capas ocultas persistentes (`AQ-L7`), resuelta por `DQ-A2-1`; predecesor recomendado: `D1`; puerta global: cierre en `G`; clase aceptada por el autor `GLOBAL_IMPACT` (`FINAL`), congelada al autorizarse |
| `PRE-G9B-R6-plus-B` | superficie de exportación y autoridad `ExportArea` | `PASS — AUTHOR APPROVED — PUBLISHED` (decisión autoral de 2026-10-02, smoke autoral **PASS**, sobre `T_R6PLUS_B` `848206c413eb4f78694c9149e153f6e867eb9525`, tree `b611506131b3d751627f87a31e3f3502e7ea6810`; [registro de cierre](../validation/pre_g9b_r6_plus_b_closeout_record.md); `PHASE` `verification-7f186595655b4640beb14fcaeb9f5c39` e `INTEGRATION` `verification-fea933f1c0344f5f95830aab1bc80f2d` `ACCEPTED / COMPLETE`; implementación autorizada el 2026-10-02 sobre la base exacta `f6194f09358de9c5f8ac5051c31b3a9dc8a9491b` (tree `9ac09c5371bce7d9b093541f232b43464073118b`); [informe de candidato](../validation/pre_g9b_r6_plus_b_candidate_report.md); [prompt canónico](../../.github/prompts/tasks/pre-g9b-r6-plus-b-export-surface-and-export-area.prompt.md) `AUTHORIZED`, preparado sobre `d32ad608ba8821bc18c9d4dc783c1b700a165ff2`, tree `9b123be7ed8c7176b5a7e19f74be5946f0164c8b`; decisiones autorales `AQ-X1`–`AQ-X7` de 2026-10-02 en el [registro](../validation/pre_g9b_r6_plus_b_author_decisions_record.md); paquete documental de preparación `PASS — AUTHOR APPROVED` (decisión autoral de 2026-10-02 sobre `T_R6PLUS_B_PROMPT` `7e00e451167b0d915b061655c478c2faac99e51c`, tree `2f1b535ed593508f3471b8d9944231024652a2b9`, con las disposiciones autorales sobre `DQ-B1`–`DQ-B9`, que prevalecen sobre los defaults del prompt; [registro de cierre](../validation/pre_g9b_r6_plus_b_prompt_closeout_record.md)); aceptación `PHASE -Phase PRE-G9B-R6-plus-B` + `INTEGRATION` sobre el mismo commit, sin `FINAL`); dependencia dura: `P0`; predecesor recomendado: `A-1`; puerta global: cierre en `G`; clase propuesta por el autor `INTEGRATED_PHASE` (`PHASE` registrada + `INTEGRATION` sobre el mismo commit y tree), congelada al autorizarse |
| `PRE-G9B-R6-plus-D0` | diseño normativo del sistema de unidades (candidatos de ADR y especificación) | `PASS — AUTHOR APPROVED — PUBLISHED` (decisión autoral de 2026-10-02 sobre `T_R6PLUS_D0` `8383a153dc2228fc08b4e00a0c92ef8025608916`, tree `442e27fcafea223af426b4ee65102a8a5d90be8c`; [registro de cierre](../validation/pre_g9b_r6_plus_d0_closeout_record.md); `STATIC` `verification-1e336856b96b41b5b0dd41ae58556af0` `ACCEPTED / COMPLETE`; `PRODUCT CHANGE = NONE`; `SERIALIZATION IMPLEMENTATION CHANGE = NONE`; ejecución autorizada por el autor el 2026-10-02 sobre el paquete no publicado `8814468101e3caef45d9f6cbad4bf563523c3478`, tree `edbe623604330e62db11ff3d3b05b7d73671dbd0`; [informe de candidato](../validation/pre_g9b_r6_plus_d0_candidate_report.md); [ADR 0032](../adr/0032-unit-system-semantics-and-persistence-ownership.md) `ACCEPTED — AUTHOR APPROVED`; [especificación](../../geocedg/specs/units/unit-system.md) `NORMATIVE / AUTHOR APPROVED`; [prompt canónico](../../.github/prompts/tasks/pre-g9b-r6-plus-d0-normative-unit-system-design.prompt.md) `AUTHORIZED`, preparado sobre `0ef616bb7bb8efd3e4f19762f38936ff4742d1c3`, tree `be7ef7acbc3503002f3dac2bc33f047795f7a644`; decisiones autorales `AQ-U2`–`AQ-U6`, semántica de deshacer, invariante de independencia de unidades y objetivo de persistencia de 2026-10-02 en el [registro](../validation/pre_g9b_r6_plus_d0_author_decisions_record.md); paquete de preparación `PASS — AUTHOR APPROVED` (decisión autoral de 2026-10-02 sobre `T_R6PLUS_D0_PROMPT` `8814468101e3caef45d9f6cbad4bf563523c3478`) con las disposiciones `DQ-D0-1`–`DQ-D0-13` en el [registro de cierre y autorización](../validation/pre_g9b_r6_plus_d0_prompt_closeout_record.md)); dependencia dura: `P0`; predecesor recomendado: `P0` (orden autoral: tras `B`; puede ir en paralelo con `A` o `B`); puerta global: cierre en `G`; clase `DOCUMENTATION_STATUS_ONLY` congelada por el autor (aceptación futura `STATIC`) |
| `PRE-G9B-R6-plus-D1` | implementación de unidades e integración en la barra de estado | `PASS — AUTHOR APPROVED — PUBLISHED` (decisión autoral de 2026-10-03, smoke autoral **PASS**, sobre `T_R6PLUS_D1` `6e1d845902f534b9d45b533ac265089cbc01e689`, tree `3eb4ca454f22fb596fc1972552db2ab9e359d24b`; `FINAL` `verification-9cf1a0af85fd42abada05105aacf3d89` `ACCEPTED / COMPLETE`; [registro de cierre](../validation/pre_g9b_r6_plus_d1_closeout_record.md); el primer candidato `b55aa817` quedó sustituido tras el smoke autoral (aviso de pegado invisible en ventanas estrechas); implementación autorizada el 2026-10-03 sobre la base exacta `3fb7542af3ef36db150291ca77e03b0bf4b6f888` (tree `de71421e6adbd9a9b5e6acc8051dd5154f6a5f63`); [informe de candidato](../validation/pre_g9b_r6_plus_d1_candidate_report.md); [prompt canónico](../../.github/prompts/tasks/pre-g9b-r6-plus-d1-unit-system-implementation-and-status.prompt.md) preparado sobre `3268f9b99d20c5d9cf62f25d8066ee0a8e47765c`, tree `83b32b6cb579dc28162f990160c3eef0b1928be6`, y `AUTHORIZED`; decisiones autorales de 2026-10-02 en el [registro](../validation/pre_g9b_r6_plus_d1_author_decisions_record.md); [informe de caracterización](../validation/pre_g9b_r6_plus_d1_preparation_characterization_report.md); paquete de preparación `PASS — AUTHOR APPROVED` y disposiciones `DQ-D1-1`–`DQ-D1-11` en el [registro de cierre y autorización](../validation/pre_g9b_r6_plus_d1_prompt_closeout_record.md)); dependencia dura: `D0` aceptado por el autor (solo la integración en la barra de estado depende además de `A-1`; la semántica y la serialización de unidades no); predecesor recomendado: `D0`; puerta global: cierre en `G`; clase `GLOBAL_IMPACT` congelada por el autor (aceptación futura `FINAL`) |
| `PRE-G9B-R6-plus-C` | exportación 2D completa y exportadores de curvas semánticas | `PASS — AUTHOR APPROVED — PUBLISHED` (decisión autoral de 2026-10-06, smoke autoral **PASS WITH ACCEPTED PRE-EXISTING DEBT**, sobre `T_R6PLUS_C` `6248bf0fc4208540de09d26a7755d4163055ac76`, tree `03038ae305716408aa404fd15dd40e71bf7f5f51`; `PHASE` `verification-a198a69b95cf4fb69e7f3c13818f19b3` e `INTEGRATION` `verification-0bcf970971c74d1e9cb329b81b8aa0dc` `ACCEPTED / COMPLETE`; [registro de cierre](../validation/pre_g9b_r6_plus_c_closeout_record.md); deuda previa aceptada `OBS-R6PLUS-CLASSIC-PICTURE-DIALOG-OFF-EDT` (diálogo vacío y bloqueo del diagnóstico Classic reproducidos por el autor; previa, no causada por `C`, no bloqueante para `C`, diferida a una actividad posterior a `C` con su propia caracterización y autorización, no autorizada; sin cambios en código Classic ni upstream; la aceptación de `C` no implica que el defecto esté resuelto); revisión 1 del 2026-10-06 tras el smoke autoral de `T_R6PLUS_C_R1` `b981f8eac9dd7b320376e07345b8c1c483de927a`, cuyos `PHASE` e `INTEGRATION` quedan como evidencia histórica de ese árbol: el círculo oculto en DXF es lo esperado por `DQ-C3` (`60 = 1`), el diálogo de imagen de Classic es un defecto previo no causado por `C` (`OBS-R6PLUS-CLASSIC-PICTURE-DIALOG-OFF-EDT`), nota no física compacta y nombre DXF derivado del documento; implementación autorizada por el autor el 2026-10-04 con las disposiciones `DQ-C1`–`DQ-C17` (`DQ-C13`: elección `B1`) del [registro de cierre de la preparación y autorización](../validation/pre_g9b_r6_plus_c_prompt_closeout_record.md), registrado en `75a2cf06b62afbd20f6e3a3fc0e079579a3cab2a`; rama de implementación desde `6cb09d55e1ce9b18ef046f445da5494288fd8ecd`; [informe de candidato](../validation/pre_g9b_r6_plus_c_candidate_report.md); antecedentes de la preparación: [prompt canónico](../../.github/prompts/tasks/pre-g9b-r6-plus-c-2d-export-completion.prompt.md) preparado el 2026-10-04 sobre `P_R6PLUS_A2` `e613502831e3b412780d69424d4a1e433a4ae688`, tree `48b00681a727ea4bd8768c3e9b0159bc01573ff0`; [informe de caracterización](../validation/pre_g9b_r6_plus_c_preparation_characterization_report.md); [registro de decisiones autorales de la preparación](../validation/pre_g9b_r6_plus_c_author_decisions_record.md), con las preguntas `DQ-C1`–`DQ-C17`, decididas después por el autor; reconciliación documental del 2026-10-04 en un descendiente lineal de `5ad96304ae9718c296db753b4822130cf3d99b61` (que se mantiene intacto): `DQ-C5` y `DQ-C7` con dirección autoral, `DQ-C13` re-caracterizada y pendiente, restricciones de `DQ-C9` y la observación `OBS-R6PLUS-TOOL-REPLACE-DOCUMENT-COMMIT` registrada sin asignar a `C`); dependencias duras: `A-1`, `B` y `D1`; predecesor recomendado: `A-2`; puerta global: cierre en `G`; clase `INTEGRATED_PHASE` (`PHASE` registrada + `INTEGRATION`), re-caracterizada y confirmada por la preparación, congelada al autorizarse |
| `PRE-G9B-R6-plus-C-X1` | corrección del lanzamiento del diálogo Classic «Graphics View as Picture» en el EDT (`OBS-R6PLUS-CLASSIC-PICTURE-DIALOG-OFF-EDT`); actividad correctiva posterior a `C`, que no sustituye a `E1` ni cambia el orden operativo del mini-track | `PASS — AUTHOR APPROVED — PUBLISHED` (decisión autoral de 2026-10-06, smoke autoral **PASS**, sobre `T_R6PLUS_C_X1` `eabe6368f9e012d8186aa668a68a5bcc48cdcc17`, tree `fc8dfb290594d62cfc5240490ad5e1ee38cbc321`; `PHASE` `verification-f07334b6440446dea412df7dc82ed95e` `ACCEPTED / COMPLETE`; [registro de cierre](../validation/pre_g9b_r6_plus_c_x1_closeout_record.md); preparación `50baef73e784f764e95c9faf33d50188986ec3ed` e [informe de caracterización](../validation/pre_g9b_r6_plus_c_x1_preparation_characterization_report.md); autorización `7a88a491104ecd3c75809d0b84fd1e7dcb3c0968` y [registro de cierre de la preparación y autorización](../validation/pre_g9b_r6_plus_c_x1_prompt_closeout_record.md); [informe de candidato](../validation/pre_g9b_r6_plus_c_x1_candidate_report.md); [prompt canónico](../../.github/prompts/tasks/pre-g9b-r6-plus-c-x1-classic-picture-dialog-edt.prompt.md); un solo archivo de producción (`FileMenuD.java`), invariante `INV-X1`; `SERIALIZATION CHANGE = NONE`; `OBS-R6PLUS-CLASSIC-PICTURE-DIALOG-OFF-EDT` = `RESOLVED IN PRE-G9B-R6-plus-C-X1 — AUTHOR APPROVED`; `OBS-R6PLUS-DESKTOP-ADJACENT-OFF-EDT-SITES` conservada sin corregir; `selfApproved=false`) |
| `PRE-G9B-R6-plus-E1` | biblioteca GGT, recursos y packaging | `PASS — AUTHOR APPROVED — PUBLISHED` (agregado de 2026-10-07: `E1-L` y `E1-P` cerradas, [registro de cierre de `E1-P` y de `E1`](../validation/pre_g9b_r6_plus_e1_p_closeout_record.md); no reabierta por `OBS-R6PLUS-PACKAGED-CLASSIC-DIAGNOSTIC-LAUNCHER`, preexistente y ajena a `E1-L`/`E1-P`); antecedente: `SPLIT INTO E1-L AND E1-P` (decisión autoral de 2026-10-07 sobre el candidato de preparación congelado `T_R6PLUS_E1_PREP` `0ce52a965bcf8b9de37a1572738c0ad79db52354`, tree `e500e80fddf957078249383ae61e28e6f707d455`, preparado sobre `P_R6PLUS_C_X1` `23b971f5a967958f93e745ca8c39fce1162706e6`; [registro de cierre de la preparación, decisiones autorales y autorización de `E1-L`](../validation/pre_g9b_r6_plus_e1_prompt_closeout_record.md) con `DQ-E1-1`–`DQ-E1-16` decididas; [informe de caracterización](../validation/pre_g9b_r6_plus_e1_preparation_characterization_report.md); el [prompt combinado](../../.github/prompts/tasks/pre-g9b-r6-plus-e1-ggt-library-and-packaging.prompt.md) queda como evidencia histórica de la preparación; [registro de derechos y procedencia, versión 1](../licensing/curated-ggt-library-rights-record.md): el autor es titular único de las doce definiciones seleccionadas, `INTERNAL` y `NC` autorizados, `COMMERCIAL` no autorizado / pendiente; ninguna conclusión legal; restricción entre fases `OBS-R6PLUS-E2-LEGACY-DIMENSION-MACRO-NAME-COLLISION`, propietario `E2`); dependencia dura: `P0`; puertas globales: registro de derechos (cumplido para `INTERNAL`/`NC`) y cierre en `G`; `G` depende de `E1-L` y de `E1-P` salvo nueva decisión autoral |
| `PRE-G9B-R6-plus-E1-L` | biblioteca GGT curada, iconos propios y catálogo integrado de solo lectura: doce herramientas generadas de forma determinista desde `Templatev7.ggb` inmutable, negro y grosor GeoGebra 3, iconos SVG propios con PNG 32 × 32 reproducible, catálogo relativo a la instalación sin siembra ni mutación del almacén del usuario | `PASS — AUTHOR APPROVED — PUBLISHED` (decisión autoral de 2026-10-07, smoke autoral **PASS** (funcional de R0 y R1), sobre `T_R6PLUS_E1_L` `5f34d181b4f03412acfbdbeedb3fd7931de02ed9`, tree `f1f060703804ca99a7e8522de97a123becaabae6`; `PHASE` `verification-1c7d88a3c63f4b8aacd6ae29d5b3a32a` `ACCEPTED / COMPLETE`; [registro de cierre](../validation/pre_g9b_r6_plus_e1_l_closeout_record.md); ADR 0033 y especificación aprobados por el autor; antecedentes: revisión 1, corrección focal de UX autorizada por el autor el 2026-10-07 tras el smoke funcional **PASS** de R0 `1aa05d677910b2d88101f11958d3d15b5f21960b`: textos emergentes bilingües y específicos de las doce herramientas, matizaciones en ayuda extendida, refinamiento de `DQ-E1-15`; sin cambios de macros, geometría, serialización ni packaging; R0 queda técnicamente aceptado y superado; implementación autorizada por el autor el 2026-10-07 sobre la autorización `904778b34704d1f395e70e27f265914dc3ffb500` y el commit de gobierno `942aebe0f9c83afb3952d62e87783e92a7125bd7` (enmienda de `AGENTS.md` §3.2), rama local `phase/pre-g9b-r6-plus-e1-l-curated-ggt-library`; [informe de candidato](../validation/pre_g9b_r6_plus_e1_l_candidate_report.md); doce `.ggt` curados reproducibles byte a byte, iconos propios, catálogo integrado de solo lectura y relativo a la instalación; sin cambios de kernel, formato de documento, catálogo de acciones ni packaging; [prompt canónico](../../.github/prompts/tasks/pre-g9b-r6-plus-e1-l-curated-ggt-library.prompt.md); enmienda mínima de `AGENTS.md` §3.2 para `models/curated/` autorizada como commit propio previo a la implementación; especificación `geocedg/specs/legacy/curated-ggt-library.md` y ADR 0033 como entregables, aprobados en el cierre autoral; característica `cedg.library.curated-ggt` experimental y activa por defecto; sin packaging); dependencia dura: `P0` y el registro de derechos; puerta global: cierre en `G`; clase congelada por el autor `BOUNDED_PHASE` (un `PHASE` registrado `PRE-G9B-R6-PLUS-E1-L`) |
| `PRE-G9B-R6-plus-E1-P` | packaging de la biblioteca curada: admisión de `.ggt` solo bajo `app/ggt-library/`, solo miembros enviados del manifiesto con hash exacto y disposición de derechos aprobada; resto de `.ggt` y todo `.ggb` prohibidos; perfiles `INTERNAL` y `NC` con la biblioteca, `COMMERCIAL` sin ella | `PASS — AUTHOR APPROVED — PUBLISHED` (decisión autoral de 2026-10-07, smoke autoral `PASS WITH ACCEPTED PRE-EXISTING DEBT`, sobre `T_R6PLUS_E1_P` `dcda4075843766e8c384c176007c5edb776357c2`, tree `90eb1c73a11b423c6e08352f3b31702f627bfb18`; `PHASE` `verification-81ffec9c231b4bc197d4c9ae964d59e9` `ACCEPTED / COMPLETE`, `INFRA_UNIT`, `PACKAGING -CheckToolchain` y artefactos `INTERNAL`/`NC` aceptados; [registro de cierre](../validation/pre_g9b_r6_plus_e1_p_closeout_record.md); `OBS-R6PLUS-PACKAGED-CLASSIC-DIAGNOSTIC-LAUNCHER` = `OPEN — PRE-EXISTING — CHARACTERIZATION AUTHORIZED NEXT` (reproducido por el autor en una compilación de mediados de septiembre; no causado por `E1-P` ni por `E1-L`; no bloquea `E1-P`; no resuelto: en el producto empaquetado la sesión de diagnóstico Classic falla al lanzar el proceso hijo con `CreateProcess error=2`, porque `GeoCeDGActionRegistry.openDiagnostic` deriva el lanzador de `java.home/bin/javaw.exe` con respaldo `java.home/bin/java`; solo su caracterización focal está autorizada como siguiente actividad, ninguna corrección); antecedentes: implementación y verificación técnica autorizadas por la instrucción autoral de 2026-10-07 sobre la base publicada `P_R6PLUS_E1_L` `47b39e5f6d51e51b8d08ec5622305f11c1dab10f`; [informe del candidato técnico](../validation/pre_g9b_r6_plus_e1_p_candidate_report.md); `AUTHOR_SMOKE` pendiente; `E1` no cerrado; paquetes construidos solo localmente, sin publicación; `PACKAGING CHANGE = YES`, `SERIALIZATION CHANGE = NONE`, `GEOMETRIC SEMANTICS CHANGE = NONE`, `DOCUMENT FORMAT CHANGE = NONE`, `E1-L LIBRARY CONTENT CHANGE = NONE`; clase congelada `OPERATIONAL_VERIFICATION_INFRASTRUCTURE` `PHASE_LOCAL`; `INTERNAL` y `NC` con la misma biblioteca, `COMMERCIAL` excluido y no autorizado; registro de derechos versión 1 sin cambios; sin `FINAL` salvo escalado; [prompt canónico](../../.github/prompts/tasks/pre-g9b-r6-plus-e1-p-ggt-library-packaging.prompt.md); sin inspección arbitraria de JAR); dependencia dura: `E1-L` `PASS — AUTHOR APPROVED`; puerta global: cierre en `G`; clase planificada `OPERATIONAL_VERIFICATION_INFRASTRUCTURE` `PHASE_LOCAL` (`PHASE` registrado, `INFRA_UNIT`, `PACKAGING -CheckToolchain`, `PACKAGING -VerifyPackagingArtifacts`, smoke de packaging; sin `FINAL` previsto) |
| `PRE-G9B-R6-plus-E1-X1` | caracterización focal del lanzador empaquetado del diagnóstico Classic (`OBS-R6PLUS-PACKAGED-CLASSIC-DIAGNOSTIC-LAUNCHER`) | `PASS — AUTHOR APPROVED — PUBLISHED` (decisión autoral de 2026-10-07, smoke autoral **PASS**, sobre `T_R6PLUS_E1_X1` `b12ab32c3a4dcf42941617e95d06a92bfb3b2955`, tree `34fa96d9ddb37ea5a3a8addeb04e4b920d322b43`; [registro de cierre](../validation/pre_g9b_r6_plus_e1_x1_closeout_record.md); `DQ-E1X1-4` aceptada por el autor (marcador privado `--classic-diagnostic`); `OBS-R6PLUS-PACKAGED-CLASSIC-DIAGNOSTIC-LAUNCHER` = `RESOLVED IN PRE-G9B-R6-plus-E1-X1 — AUTHOR APPROVED`; `OBS-R6PLUS-E1L-STALE-NO-PACKAGING-ASSERTION` abierta; antecedente: `TECHNICAL CANDIDATE PENDING AUTHOR REVIEW`, implementación y verificación técnica autorizadas por el autor el 2026-10-07 con el diseño `CANDIDATE C — PRIMARY LAUNCHER EARLY CLASSIC DISPATCH`, [registro de autorización](../validation/pre_g9b_r6_plus_e1_x1_authorization_record.md) en `51bb677e8b61c149dd3ae1e1c6a491e53732d5dc`; rama de implementación desde `b3c78e6d6564b0400d1fea7cda55bb480778716c`; clase `BOUNDED_PHASE` congelada, aceptación con un `PHASE` registrado `PRE-G9B-R6-PLUS-E1-X1`, sin `INTEGRATION` ni `FINAL`; [informe de candidato](../validation/pre_g9b_r6_plus_e1_x1_candidate_report.md): despacho temprano `--classic-diagnostic` en `GeoCeDG.main` hacia `GeoGebra3D.main`, lanzador empaquetado `jpackage.app-path` sin respaldo a `java.home`, respaldo de desarrollo con las opciones de acceso a módulos de la JVM en curso, flujos del hijo descartados; `PACKAGING PRODUCT CHANGE = NONE`; deuda previa registrada: la aserción de `PreG9BR6PlusE1LCuratedLibraryTest` sobre el builder falla desde `E1-P` `dcda4075`; antecedentes: caracterización `CHARACTERIZED / IMPLEMENTATION PREPARED`, instrucción autoral de 2026-10-07, que autoriza solo la caracterización y la preparación del diseño; [informe de caracterización](../validation/pre_g9b_r6_plus_e1_x1_preparation_characterization_report.md); [prompt canónico](../../.github/prompts/tasks/pre-g9b-r6-plus-e1-x1-packaged-classic-diagnostic-launcher.prompt.md) `PREPARED — NOT AUTHORIZED` sobre `P_R6PLUS_E1` `fdc1ade6e7ab707bbc919d337bc48d1abce90a1b`, tree `cc613c0337d3d75fdf14e55d20db5cb896af2b52`; causa caracterizada: `GeoCeDGActionRegistry.openDiagnostic` (desde `b49219408`) supone `java.home/bin/javaw.exe` o `java`, inexistentes en el runtime de jpackage, que `jlink` genera con `--strip-native-commands`; reproducido en el app-image, el ZIP portable y una imagen con metadatos `NC`, para «Open Classic diagnostic session» y «Legacy laboratory»; además, en la misma ruta y previos: tuberías del proceso hijo sin vaciar que bloquean una sesión Classic con mucho registro (`X1-F2`) y opciones JVM no transmitidas en desarrollo (`X1-F3`); candidato recomendado: lanzador adicional de jpackage (`--add-launcher`) descubierto como hermano de `jpackage.app-path`, con respaldo explícito de desarrollo; limitación de JDK 25.0.4: los instaladores derivados del app-image crean accesos directos del lanzador adicional; clase propuesta `OPERATIONAL_VERIFICATION_INFRASTRUCTURE`, `PHASE_LOCAL`; decisiones pendientes `DQ-E1X1-1` a `DQ-E1X1-9`; `OBS-R6PLUS-PACKAGED-CLASSIC-DIAGNOSTIC-LAUNCHER` = `CHARACTERIZED — UNRESOLVED`; implementación no autorizada; `E1` no se reabre; microcaracterización `PRE-G9B-R6-plus-E1-X1-R1` = `CHARACTERIZATION COMPLETE` (instrucción autoral de 2026-10-07; [informe de comparación de lanzadores](../validation/pre_g9b_r6_plus_e1_x1_r1_launcher_comparison_report.md)): un prototipo temporal de despacho temprano a Classic en `GeoCeDG.main` (`GeoCeDG.exe --classic-diagnostic …` → `GeoGebra3D.main`) cumple las condiciones `C1`–`C11` en desarrollo, app-image y ZIP `INTERNAL`/`NC`, con el builder y el verificador de packaging sin modificar (inventario de lanzadores idéntico a `E1-P`, contrato de packaging 42/42, sin accesos directos adicionales ni cambio del ADR 0004); preferido el candidato C, el candidato A queda como alternativa documentada; política de flujos `Redirect.DISCARD`; opciones JVM de desarrollo reenviadas desde la propia JVM; el prompt canónico se reconcilia con C y sigue `PREPARED — NOT AUTHORIZED`; clase propuesta `BOUNDED_PHASE`; decisiones pendientes `DQ-E1X1-1` a `DQ-E1X1-8`; `OBS-R6PLUS-PACKAGED-CLASSIC-DIAGNOSTIC-LAUNCHER` = `CHARACTERIZED — IMPLEMENTATION PREPARED`; implementación no autorizada; `E1` no se reabre) |
| `PRE-G9B-R6-plus-E1-P-X1` | reconciliación de verificación solo de pruebas de `OBS-R6PLUS-E1L-STALE-NO-PACKAGING-ASSERTION`: la cláusula «sin ruta de packaging» de `PreG9BR6PlusE1LCuratedLibraryTest.e1l09`, superada por `E1-P`, pasa a comprobar la ruta controlada que posee la especificación de packaging | `PASS — AUTHOR APPROVED — PUBLISHED` (decisión autoral de 2026-10-07, `AUTHOR_REVIEW = PASS`, `AUTHOR_SMOKE = NOT REQUIRED — NO PRODUCT BEHAVIOR CHANGE`, sobre `T_R6PLUS_E1_P_X1` `44b90156786bce4ec5fca0466e7b8f81ea5bb358`, tree `e02daecdd86e8d791e0f00fd6e49d684d2ca0fd6`; [registro de cierre](../validation/pre_g9b_r6_plus_e1_p_x1_closeout_record.md); `PHASE` `verification-1a8e1e045dc44fd2a979389710637e12` `ACCEPTED / COMPLETE` 4/4; `PRODUCT CHANGE = NONE`; `FINAL.DESKTOP = CLEAN`; `OBS-R6PLUS-E1L-STALE-NO-PACKAGING-ASSERTION` = `RESOLVED IN PRE-G9B-R6-plus-E1-P-X1 — AUTHOR APPROVED`; `E1-L`, `E1-P`, `E1` y `E1-X1` siguen `PASS — AUTHOR APPROVED — PUBLISHED`; antecedente: candidato técnico y de verificación ([informe del candidato](../validation/pre_g9b_r6_plus_e1_p_x1_candidate_report.md)); `E2` no iniciada; `selfApproved=false`) |
| `PRE-G9B-R6-plus-E2` | herramientas nativas de cota (`AlignedDimension`, `LinearDimension`) | `PASS — AUTHOR APPROVED — PUBLISHED` (decisión autoral de 2026-10-08 sobre `T_R6PLUS_E2` revisado `3a7246614a6ef040d84a1440c4c10b3f93be5776`, tree `00b5230d19debea5598299906f846f52b4d6e9d7`, `AUTHOR_SMOKE = PASS WITH ACCEPTED NON-BLOCKING OBSERVATIONS`; [registro de cierre](../validation/pre_g9b_r6_plus_e2_closeout_record.md); `PHASE` `verification-ca5dd07b67854be5ad2115671a1bc1c9` 7/7 e `INTEGRATION` `verification-48829d5691c4408f83f6b0dc07f4310f` 19/19, `ACCEPTED / COMPLETE`; `OBS-E2-1` (separación y prolongación en `mm`), `OBS-E2-2` (arrastre de cotas escritas), `OBS-E2-3` (zoom inesperado en la entrada algebraica) y `OBS-E2-4` (`OBS-R6PLUS-E2-DOCUMENT-MACRO-DISCOVERY-UX`) aceptadas como no bloqueantes; POST-E2 con observaciones registradas e implementación `NOT AUTHORIZED`; `selfApproved=false`); antes: `REVISED TECHNICAL CANDIDATE PENDING AUTHOR REVIEW` (seguimiento del smoke autoral de 2026-10-08: `AUTHOR_SMOKE = PASS WITH OBSERVATIONS` sobre `878ff66b`; [registro de decisiones autorales](../validation/pre_g9b_r6_plus_e2_smoke_followup_author_decisions_record.md); [informe del seguimiento](../validation/pre_g9b_r6_plus_e2_smoke_followup_report.md); `OBS-R6PLUS-E2-SMOKE-LEGACY-DOCUMENT-MACROS` = `A-INTENTIONAL-PROFILE-BEHAVIOR`; `OBS-R6PLUS-E2-DOCUMENT-MACRO-DISCOVERY-UX` abierta; grosor inicial 2 y sufijo de unidad configurable; re-smoke autoral focalizado de B1/B2 pendiente; `selfApproved=false`); antecedente: `TECHNICAL CANDIDATE PENDING AUTHOR REVIEW` (implementación y verificación técnica autorizadas por el autor el 2026-10-08, [registro de autorización](../validation/pre_g9b_r6_plus_e2_authorization_record.md); [informe del candidato](../validation/pre_g9b_r6_plus_e2_candidate_report.md); [especificación](../../geocedg/specs/dimensions/native-dimensions.md) y [ADR 0034](../adr/0034-native-dimension-representation-and-presentation-seams.md) `PROPOSED`; β con tipos existentes, `AlignedDimension`/`LinearDimension` con alias `CotaAlineada`/`CotaLineal`, valor alineado implementado (`DQ-E2-6`), DXF solo segmentos (`OBS-R6PLUS-E2-DXF-DIMENSION-SUBSET`); fase `PRE-G9B-R6-PLUS-E2` registrada; `PHASE` + `INTEGRATION` sobre el commit candidato, informados fuera del informe; `AUTHOR_SMOKE = PENDING`; `selfApproved=false`; antecedente: `PREPARED — AUTHOR DECISIONS FROZEN — IMPLEMENTATION NOT AUTHORIZED` (segunda instrucción autoral de 2026-10-07 sobre el candidato documental `T_R6PLUS_E2_PREP` `6ad853c618da8f07a279b266c83002c145c6292c`, tree `8fb6517b2519a6fa636b473a95432e5af7036483`, `STATIC` `verification-b355b147258849beb498a541293a4fd9` `ACCEPTED / COMPLETE`; [registro de decisiones autorales](../validation/pre_g9b_r6_plus_e2_author_decisions_record.md) con `DQ-E2-1`–`DQ-E2-11` congeladas: β aprobada para el diseño, comandos `AlignedDimension`/`LinearDimension` con alias `CotaAlineada`/`CotaLineal` (los nombres heredados `DirectDimension`/`AxisDimension`/`directDimension`/`axisDimension` no se registran), offset obligatorio, lado fijado por entradas explícitas (B1), valor numérico en unidades del modelo y texto de presentación dependiente de unidades, clase `INTEGRATED_PHASE` aprobada para el diseño; [adenda focal de `DQ-E2-6`](../validation/pre_g9b_r6_plus_e2_dq6_aligned_text_addendum.md): valor de cota alineado de estilo normativo `FEASIBLE WITH β` mediante una costura acotada de dibujo, sin nuevo `GeoElement` ni elemento XML, pendiente de revisión autoral; [candidato de diseño reconciliado](../architecture/pre_g9b_r6_plus_e2_native_dimensions_reconciled_design_candidate.md) y [prompt canónico](../../.github/prompts/tasks/pre-g9b-r6-plus-e2-native-dimensions.prompt.md) actualizados, `PREPARED — NOT AUTHORIZED`; DXF: solo el subconjunto de segmentos, limitación duradera registrada; implementación `NOT AUTHORIZED`; antes: `PREPARED — NOT AUTHORIZED` con [informe de caracterización](../validation/pre_g9b_r6_plus_e2_preparation_characterization_report.md)); dependencia dura: `D1` (solo los iconos de herramienta Desktop dependen además de `E1`; los comandos del kernel no); predecesor recomendado: `E1`; puerta global: cierre en `G`; clase `INTEGRATED_PHASE` aprobada para el diseño (`DQ-E2-8`) |
| `PRE-G9B-R6-plus-E3` | `IsoABorder` e integración con `ExportArea` | `PASS — AUTHOR APPROVED — PUBLISHED` (publicada primero con el cierre de `E3`/`E3-R1` en `P_POST_E3` `31286a23` y después en `POST-E3-INTEGRATION` `00b525fd`; reconciliado por G el 2026-10-14; decisión autoral de 2026-10-10 sobre el sucesor correctivo `T_R6PLUS_E3_R1` `7cd501167c856eef356888ca87ed3a0c97cea55c`, tree `3c51c9d3635c22939df6cab60259521f885eff92`, `AUTHOR_SMOKE = PASS WITH ACCEPTED NON-BLOCKING VERIFICATION LIMITATION`; [registro de cierre](../validation/pre_g9b_r6_plus_e3_closeout_record.md); `PHASE` `verification-c4853de46301459bafd4801a98dd6365` 4/4 e `INTEGRATION` `verification-cf79b0af0a244c5f9bf8f1f4be5d2c0f` 19/19, `ACCEPTED / COMPLETE`; especificación ISO A y ADR 0036 aprobadas; Asymptote con etiqueta `UNAVAILABLE — NOT CLAIMED PASS`; POST-E3 preparadas y no ejecutadas: caracterización de la búsqueda de comandos en español, caracterización del ángulo PSTricks de las cotas E2 y corrección acotada del inventario legacy; publicación no autorizada); antecedente: `TECHNICAL CANDIDATE PENDING AUTHOR REVIEW` con corrección acotada `PRE-G9B-R6-plus-E3-R1` (smoke autoral del candidato `257c854a`: `PASS WITH TWO BLOCKING EXPORT OBSERVATIONS`, DXF y LaTeX; [informe del candidato correctivo](../validation/pre_g9b_r6_plus_e3_r1_candidate_report.md), [caracterización](../validation/pre_g9b_r6_plus_e3_r1_characterization_report.md); `INTEGRATED_PHASE`; smoke autoral focalizado pendiente; publicación no autorizada); antecedente: `TECHNICAL CANDIDATE PENDING AUTHOR REVIEW` (implementación de la etapa B sobre la reconciliación documental de la etapa A `3a577ea44a0bc93492a0d74c6f6c68b561b3ff63`; [informe del candidato](../validation/pre_g9b_r6_plus_e3_candidate_report.md); [especificación](../../geocedg/specs/sheets/iso-a-border.md) y [ADR 0036](../adr/0036-iso-a-border-representation-and-export-area-producers.md) `PROPOSED`; catálogo 127 → 130; productores `ISO_A_SELECTION` e `ISO_A_BORDER`; `PHASE` y `INTEGRATION` sobre el commit candidato, informados fuera del informe; smoke autoral pendiente; publicación no autorizada; `selfApproved=false`); antecedente: implementación `AUTHORIZED` (instrucción autoral de 2026-10-10, `PRE-G9B-R6-plus-E3-IMPLEMENTATION`, sobre `ff56099184544e5988c63e0ea3339e3d0fe01fac`: `OTQ-E3-1` resuelta —comando compartido disponible en GeoCeDG y Classic, interfaz y orquestación de `ExportArea` solo en GeoCeDG—, contrato numérico corregido, clase `INTEGRATED_PHASE` congelada, prompt canónico `AUTHORIZED FOR IMPLEMENTATION`, publicación de la implementación no autorizada; [registro de decisiones autorales](../validation/pre_g9b_r6_plus_e3_author_decisions_record.md) §5); antecedente: diseño `DESIGN — AUTHOR APPROVED — PUBLISHED` y prompt canónico `PREPARED — NOT AUTHORIZED — PUBLISHED`; implementación `NOT AUTHORIZED` (decisión autoral de 2026-10-10, `PRE-G9B-R6-plus-E3-PREP-CLOSEOUT`, sobre `DQ-E3-1` a `DQ-E3-16`: [registro de decisiones autorales](../validation/pre_g9b_r6_plus_e3_author_decisions_record.md); [diseño reconciliado](../architecture/pre_g9b_r6_plus_e3_iso_a_border_reconciled_design_candidate.md); borde de papel ISO 216 oculto como rectángulo autoritativo y de `ExportArea`, marco interior opcional 20/10/10/10 mm, A0–A10, comando de siete argumentos, coherencia física y de escala como comprobaciones independientes, enlace de sesión validado por identidad, `IsoABorder` / `MarcoISOA`, catálogo 127 → 130, sin migración de macros, clase futura `INTEGRATED_PHASE`; `OTQ-E3-1` pendiente para la autorización de implementación; siguiente actividad: revisión autoral del paquete publicado; antecedente: `PREPARED — NOT AUTHORIZED`, instrucción autoral de 2026-10-09, que autoriza solo la caracterización, la reconciliación del diseño, la preparación de decisiones autorales y el prompt canónico, actividad `PRE-G9B-R6-plus-E3-PREP`; [informe de caracterización](../validation/pre_g9b_r6_plus_e3_preparation_characterization_report.md); [candidato de diseño reconciliado](../architecture/pre_g9b_r6_plus_e3_iso_a_border_reconciled_design_candidate.md); [prompt canónico](../../.github/prompts/tasks/pre-g9b-r6-plus-e3-iso-a-border-and-export-area.prompt.md) `PREPARED — NOT AUTHORIZED` sobre `P_R6PLUS_POST_E2_P4` `13e08ac1fe1c6c931a88985b97df93d8445812b9`, tree `dd2ba17c483a18b8931e1848f38616edfa98b06a`; `CHARACTERIZATION = COMPLETE`; decisiones `DQ-E3-1` a `DQ-E3-16` pendientes; clase propuesta `INTEGRATED_PHASE` no congelada; clase de la preparación `DOCUMENTATION_STATUS_ONLY`; implementación y publicación no autorizadas; `selfApproved=false`); dependencia dura: `D1` (solo el enlace con `ExportArea` depende además de `B`; el comando no); predecesores recomendados: `E1` y `E2`; puerta global: cierre en `G`; clase propuesta `INTEGRATED_PHASE` |
| `PRE-G9B-R6-plus-F1` | visualización de la orientación | `PASS — AUTHOR APPROVED — PUBLISHED` (decisión autoral de 2026-10-11, `PRE-G9B-R6-plus-F1-AUTHOR-CLOSEOUT`, `AUTHOR_SMOKE = PASS`, sobre `T_F1` `1cea3c89e34d32ab6321a434e7bb873bc1a33f83`, tree `0901ef120a8f945ff70e94d00f21cdd7eb10b58f`; [registro de cierre](../validation/pre_g9b_r6_plus_f1_closeout_record.md); `PHASE` `verification-207719610a7042d4bf25814f78354b5a` 4/4, `STATIC` `verification-46fb0a7ec50d400aa101b2d10cf0b334` e `INFRA_UNIT` `verification-f260f621cdb748bfabf0f0014926d362`, todos `ACCEPTED / COMPLETE`; [especificación](../../geocedg/specs/presentation/orientation-cue.md) `NORMATIVE / AUTHOR APPROVED`; la aprobación no cubre las rutas excluidas ni Gráficos 2; `OBS-R6PLUS-F1-G9U1-SEMANTIC-DRAG-UNDO-INTERMITTENT` abierta, no bloqueante; `selfApproved=false`); antes: `TECHNICAL CANDIDATE PENDING AUTHOR REVIEW` (implementación acotada autorizada por el autor el 2026-10-11 sobre `c52f565e9f2c4c3515a68f6ac120ffc9c393dfbc`, tree `fdfbc327983a18d6761411591daf606942f15fda`; clase `BOUNDED_PHASE` congelada, `PHASE` registrada `PRE-G9B-R6-PLUS-F1`; [informe del candidato](../validation/pre_g9b_r6_plus_f1_candidate_report.md); [especificación](../../geocedg/specs/presentation/orientation-cue.md) `PROPOSED`; `AUTHOR_SMOKE = PENDING`; publicación no autorizada; `selfApproved=false`); antes: preparación `PRE-G9B-R6-plus-F1-PREP` = `PASS — AUTHOR APPROVED — PUBLISHED`; diseño `DESIGN — AUTHOR APPROVED`; prompt canónico `PREPARED — NOT AUTHORIZED`; implementación `NOT AUTHORIZED` (decisión autoral final de 2026-10-11, `PRE-G9B-R6-plus-F1-PREP-FINAL`, que aprueba la preparación y el diseño, decide `OTQ-F1-1` a `OTQ-F1-4` y autoriza la publicación de la cadena documental exacta `732292e6` → `d57d077d` → reconciliación final por avance rápido ordinario sin force: macros admitidas solo con la cadena de orientación establecida por API existente, si no se suprime la indicación; supresión v1 solo con los tres estilos de flecha en el punto medio del segmento; punta de 10 píxeles de dispositivo de longitud y 4 de base (semiancho 2); casilla en `GeoCeDGPresentationOptionsPanel` mediante `AppGeoCeDG.newProductPresentationOptionsPanel()`, sincronizada con `presentation.orientation-cue` sobre `geocedg.view.orientation-cue.v1`; clase `BOUNDED_PHASE` finalizada para la planificación y condicionada a la puerta de entrada; [registro de decisiones autorales](../validation/pre_g9b_r6_plus_f1_author_decisions_record.md) v1.1; [diseño reconciliado](../architecture/pre_g9b_r6_plus_f1_orientation_cue_reconciled_design_candidate.md); [prompt canónico](../../.github/prompts/tasks/pre-g9b-r6-plus-f1-orientation-cue.prompt.md); `selfApproved=false`); antecedente: decisiones `DQ-F1-1` a `DQ-F1-9` de 2026-10-11 (`PRE-G9B-R6-plus-F1-PREP-CLOSEOUT`, cierre documental `d57d077d7cc4c58c12198f95f68fed8566b20c3d`, tree `7a15c931c30e1ad65449ae55c249b4ad5fd8214b`, `STATIC` `verification-647bf1a87ae3439597300c528a39c7a3` `ACCEPTED / COMPLETE`): opción global de presentación, solo Vista Gráfica 1, solo pantalla, triángulo hueco en el color del objeto, matriz positiva de elegibilidad de orientaciones constructivas o heredadas demostrables (`A1`–`A17`; rutas definidas por ecuación, por convención o por configuración excluidas, `X1`–`X10`), autoridad `GeoLine.getDirection`, preferencia desactivada por defecto, superposición de presentación en `GeoCeDGEuclidianView`, una acción de menú y un control sincronizado en Layout & Presentation, catálogo 130 → 131; ninguna especificación ni ADR promovidos; candidato de preparación `732292e6cb9bf3a0f29367e43eb39bdc6b4ad22b`, tree `0839dd764ffceefc2fb009155b25f6495becaae1`, `STATIC` `verification-38ff592383c64c3fbac46cb3c5023dd3` `ACCEPTED / COMPLETE` (`PRE-G9B-R6-plus-F1-PREP`, sobre `P_C1` `bde2827bb21e4a28e080db6a65b4abc892071cf8`; [informe de caracterización](../validation/pre_g9b_r6_plus_f1_preparation_characterization_report.md)); dependencia dura: `P0`; predecesor recomendado: `E3` en el orden autoral, sin acoplamiento técnico (puede adelantarse); puerta global: cierre en `G`; clase `BOUNDED_PHASE` aceptada por el autor |
| `PRE-G9B-R6-plus-F2` | refinamientos de memoria de autoría | `PASS — AUTHOR APPROVED — PUBLISHED` junto con su corrección `PRE-G9B-R6-plus-F2-R1` (decisión autoral conjunta de 2026-10-12, `AUTHOR_SMOKE = PASS`; implementación aprobada `488f1e991fee641b9ec521059edc318df7271bdd`, tree `9673d9afca483dbd8129c92c76639711596cf13b`; `PHASE` `verification-3a1ac4a636834a32b11baf7d71fbbbd9` 3/3, `STATIC` `verification-d21879b09b5e471ea05ca9fc5aa612df` e `INFRA_UNIT` `verification-19556b4d051c4b50b291e57b9b298daa`, todos `ACCEPTED / COMPLETE`; [especificación](../../geocedg/specs/ui/authoring-memory.md) `NORMATIVE / AUTHOR APPROVED`; candidato F2 original congelado como evidencia histórica; `FR-2` `RESOLVED BY AUTHOR-APPROVED O1 REPLACEMENT`; [registro de cierre conjunto](../validation/pre_g9b_r6_plus_f2_f2r1_closeout_record.md); `selfApproved=false`); antes: `TECHNICAL CANDIDATE PENDING AUTHOR REVIEW` — candidato original `6af85ee3dc2cbb82ab95aeb070e765d2fbdaa873` congelado y no aprobado por el autor (evidencia técnica histórica); corrección `PRE-G9B-R6-plus-F2-R1` (activación dual `NORMAL` / `MEMORY_ENABLED` de Paralela y Perpendicular: Ctrl en la activación de la barra en Windows, leído del propio evento; otras activaciones en `NORMAL`; indicación en la barra de estado) con diseño `DESIGN — AUTHOR APPROVED` ([diseño reconciliado](../architecture/pre_g9b_r6_plus_f2_r1_dual_activation_reconciled_design_candidate.md); [registro de decisiones F2-R1](../validation/pre_g9b_r6_plus_f2_r1_author_decisions_record.md) v1.1; puntos de viabilidad `FR-1` a `FR-4` abiertos), [prompt correctivo](../../.github/prompts/tasks/pre-g9b-r6-plus-f2-r1-dual-activation.prompt.md) autorizado para la implementación condicional (instrucción autoral «PRE-G9B-R6-plus-F2-R1 Implementation Authorization» sobre `e13bfbd2`; puerta de viabilidad `FR-1` a `FR-4`; detenida en `FR-2` porque el sandbox de JavaScript rechaza la subclase de `GgbAPID` ([informe de la puerta](../validation/pre_g9b_r6_plus_f2_r1_feasibility_gate_report.md), evidencia histórica); disposición autoral «PRE-G9B-R6-plus-F2-R1-FR2-AUTHOR-DISPOSITION» ([registro de decisiones F2-R1](../validation/pre_g9b_r6_plus_f2_r1_author_decisions_record.md) v1.3 §7): la memoria de referencias es solo interactiva, sin interfaz de scripting; opción O1 (la ruta `setMode(int)` de un argumento sin marca es una petición genuina `NORMAL`; `GgbAPID` y el sandbox sin cambios) sujeta a una puerta `FR-2` revisada; puerta revisada `FR-2 = PASS (REVISED O1 CONTRACT)` ([informe de la puerta revisada](../validation/pre_g9b_r6_plus_f2_r1_fr2_o1_gate_report.md)), clase `BOUNDED_PHASE` congelada y fase registrada `PRE-G9B-R6-PLUS-F2-R1`; candidato técnico F2-R1 `TECHNICAL CANDIDATE PENDING AUTHOR REVIEW` ([informe del candidato](../validation/pre_g9b_r6_plus_f2_r1_candidate_report.md); [especificación](../../geocedg/specs/ui/authoring-memory.md) v1.1 §11 `PROPOSED`; `AUTHOR_SMOKE = PENDING`)); publicación no autorizada; `selfApproved=false`; antes: `TECHNICAL CANDIDATE PENDING AUTHOR REVIEW` (implementación acotada autorizada por el autor el 2026-10-11 sobre `6d9bafb04235a71c8dfadef9631cd6057964b1f9`, tree `6bc65715cd37f5872b804eea7949d2f9fea96092`; clase `BOUNDED_PHASE` congelada, `PHASE` registrada `PRE-G9B-R6-PLUS-F2`; [informe del candidato](../validation/pre_g9b_r6_plus_f2_candidate_report.md); [especificación](../../geocedg/specs/ui/authoring-memory.md) `PROPOSED`; `AUTHOR_SMOKE = PENDING`; publicación no autorizada; `selfApproved=false`); antes: `AUTHORIZED FOR IMPLEMENTATION` — implementación acotada en curso; publicación de la implementación `NOT AUTHORIZED` (instrucción autoral de 2026-10-11, «PRE-G9B-R6-plus-F2 Implementation Authorization», sobre la preparación publicada `6d9bafb04235a71c8dfadef9631cd6057964b1f9`, tree `6bc65715cd37f5872b804eea7949d2f9fea96092`; `PRE-G9B-R6-plus-F2-PREP` = `PASS — AUTHOR APPROVED — PUBLISHED` por avance rápido sin forzar de la cadena `24985f14` → `09bb6302` → `6d9bafb0` (`PRE-G9B-R6-plus-F2-PREP-FINAL`); puerta de entrada con `OTQ-F2-1` a `OTQ-F2-3` resueltos y dominio de funciones lineales verificado (las funciones constantes no son trazables por la ruta del núcleo y no se recuerdan) en el [registro de decisiones autorales](../validation/pre_g9b_r6_plus_f2_author_decisions_record.md) v1.1 §8; clase `BOUNDED_PHASE` congelada, fase registrada `PRE-G9B-R6-PLUS-F2`; [prompt canónico](../../.github/prompts/tasks/pre-g9b-r6-plus-f2-authoring-memory.prompt.md) `AUTHORIZED FOR IMPLEMENTATION`; `selfApproved=false`); antes: diseño `DESIGN — AUTHOR APPROVED` y prompt canónico `PREPARED — NOT AUTHORIZED`; implementación y publicación `NOT AUTHORIZED` (decisión autoral de 2026-10-11, `PRE-G9B-R6-plus-F2-PREP-CLOSEOUT`, sobre `DQ-F2-1` a `DQ-F2-10`: [registro de decisiones autorales](../validation/pre_g9b_r6_plus_f2_author_decisions_record.md) v1.0; [diseño reconciliado](../architecture/pre_g9b_r6_plus_f2_authoring_memory_reconciled_design_candidate.md); memorias de sesión independientes de Paralela y Perpendicular en la Vista Gráfica 1 de GeoCeDG, que sobreviven a los cambios de herramienta, no se serializan y solo se actualizan tras una construcción confirmada (algoritmo creado y su `input[1]`, nunca la etiqueta); referencias 2D admitidas (rectas, segmentos, semirrectas, lados de polígono, vectores 2D, funciones lineales); vigencia por pertenencia de la instancia exacta, suspensión mientras es indefinida u oculta, borrado al eliminar o reemplazar el objeto, al deshacer o rehacer y en Nuevo, Abrir o sustitución del documento; inyección en la liberación sin alterar el gesto heredado de punto sobre camino ni el doble clic; sin vista previa ni indicador; Ángulo de amplitud dada con el ángulo oculto por la visibilidad ordinaria mediante una sustitución de `createAngle` en un compañero del controlador propio de GeoCeDG, antes del registro de deshacer, con el punto girado visible y el comando `Angle` sin cambios; Vista Gráfica 2 y Classic sin cambios; `ENH-R6PLUS-WORKING-LAYER-DIRECT-ENTRY` sigue separada y no autorizada; `OTQ-F2-1` a `OTQ-F2-3` no bloqueantes; clase futura `BOUNDED_PHASE` condicionada a la puerta de entrada; ninguna especificación ni ADR promovidos; candidato de preparación `09bb63022c649cb6882440120aa121e8ecbb799f`, tree `31d436733a71f626b412092515d23bcd87b30b0d`, `STATIC` `verification-d61c1adb78414a2ab4608ddabfd078a7` `ACCEPTED / COMPLETE`; [informe de caracterización](../validation/pre_g9b_r6_plus_f2_preparation_characterization_report.md); [prompt canónico](../../.github/prompts/tasks/pre-g9b-r6-plus-f2-authoring-memory.prompt.md); `selfApproved=false`); antecedente: `PREPARED — NOT AUTHORIZED` (`PRE-G9B-R6-plus-F2-PREP`, 2026-10-11, sobre `P_F1` `24985f14c565b9ba6282ec80fa0cb7be20a2e459`); dependencia dura: `P0`; predecesor recomendado: `F1` en el orden autoral, sin acoplamiento técnico (puede adelantarse); puerta global: cierre en `G`; clase `BOUNDED_PHASE` aceptada por el autor |
| `PRE-G9B-R6-plus-F3` | superficie Archivo → Insertar y compatibilidad de inserción de documentos (`DEBT-R6PLUS-FILE-INSERT-SURFACE`): Insertar archivo y Aplicar plantilla en Archivo → Insertar, ambas con `.cedg` y `.ggb` y su semántica propia; archivos OFF fuera de la UI de GeoCeDG, sin retirar el soporte OFF upstream | `PASS — AUTHOR APPROVED — PUBLISHED` con sus correcciones `PRE-G9B-R6-plus-F3-R1` y `PRE-G9B-R6-plus-F3-R2` (decisión autoral conjunta de 2026-10-13, `AUTHOR_SMOKE = PASS WITH ACCEPTED CONTRACT CLARIFICATION`; implementación aprobada `2d7b2cae23d5229f889877f22924b3669f98b755`, tree `667308b912c73e63d9b02c9a96b0ab1beab7cd50`; `PHASE` `verification-41757b11983946cd814dd2e5d2a2d3f2` 3/3 e `INTEGRATION` `verification-50b2fb42133c42edacbdce4920ebb86f` 19/19 `ACCEPTED / COMPLETE`; Aplicar estilos copia los estilos predeterminados de construcción por tipo de objeto; especificación `NORMATIVE / AUTHOR APPROVED`; `DEBT-R6PLUS-FILE-INSERT-SURFACE` cerrada; publicado, `main` remoto `847bb20a`; [registro de cierre conjunto](../validation/pre_g9b_r6_plus_f3_f3r1_f3r2_closeout_record.md)). Anterior: `PLANNED — AUTHOR APPROVED — PUBLISHED — PREPARED — DESIGN — AUTHOR APPROVED (2026-10-13) — IMPLEMENTATION AUTHORIZED (2026-10-13) — ORIGINAL TECHNICAL CANDIDATE FROZEN — AUTHOR SMOKE FAIL — BLOCKING — F3-R1 CORRECTIVE TECHNICAL CANDIDATE FROZEN — F3-R1 LIFECYCLE SMOKE PASS (AUTHOR OBSERVATION) — T0 AUTHOR SMOKE FAIL — BLOCKING — F3-R2 CORRECTIVE TECHNICAL CANDIDATE PENDING AUTHOR REVIEW — T0 CONTRACT DISCREPANCY: AUTHOR DECISION REQUIRED — INTEGRATED_PHASE FROZEN — F3-R2 AUTHOR SMOKE PENDING — PRODUCT CLOSEOUT NOT AUTHORIZED — PUBLICATION NOT AUTHORIZED` (decisión autoral de planificación de 2026-10-03, aprobada por el autor el mismo día y publicada con la cadena de `A-2` el 2026-10-04, [registro de cierre y autorización de `A-2`](../validation/pre_g9b_r6_plus_a2_prompt_closeout_record.md); [registro de decisiones autorales de `F3`](../validation/pre_g9b_r6_plus_f3_author_decisions_record.md); preparación `PRE-G9B-R6-plus-F3-PREP` por instrucción autoral de 2026-10-12, que autoriza solo la caracterización, la reconciliación del diseño, la preparación de decisiones autorales y el prompt canónico: [informe de caracterización](../validation/pre_g9b_r6_plus_f3_preparation_characterization_report.md); [candidato de diseño reconciliado](../architecture/pre_g9b_r6_plus_f3_file_insert_reconciled_design_candidate.md) `PROPOSED — CANDIDATE — NOT AUTHOR APPROVED`; [registro de preparación de decisiones autorales](../validation/pre_g9b_r6_plus_f3_author_decision_preparation_record.md); [prompt canónico](../../.github/prompts/tasks/pre-g9b-r6-plus-f3-file-insert.prompt.md) `PREPARED — NOT AUTHORIZED` sobre `P_F2_F2R1_CLOSEOUT` `e70718fec3612814144cd405d46f6c08864ceadd`, tree `26817bfc6a72b378e4babc1cd08efd0d734473c9`; `CHARACTERIZATION = COMPLETE`; decisiones `DQ-F3-1` a `DQ-F3-12` pendientes; el re-etiquetado de capas de Aplicar plantilla queda caracterizado y pendiente de `DQ-F3-9`; clase planificada `INTEGRATED_PHASE` no congelada; clase de la preparación `DOCUMENTATION_STATUS_ONLY`; implementación y publicación no autorizadas; `selfApproved=false`; reconciliación conservadora `PRE-G9B-R6-plus-F3-AUTHOR-RECONCILIATION` por instrucción autoral de 2026-10-12 (dirección autoral registrada: solo inserción y plantillas cuya corrección, integridad y reversibilidad se demuestren; fallo cerrado), sobre el candidato de preparación `480c972972e90514e88421194a792898c916834e`, tree `166caf6c7802c37db03060a2fd07cd71d28daa17`: [evaluación de alcance conservador](../validation/pre_g9b_r6_plus_f3_conservative_scope_assessment.md); [informe de viabilidad](../validation/pre_g9b_r6_plus_f3_reconciliation_feasibility_report.md); [candidato de diseño conservador](../architecture/pre_g9b_r6_plus_f3_conservative_insertion_design_candidate.md) `PROPOSED — PENDING AUTHOR REVIEW`; [registro de reconciliación de decisiones autorales](../validation/pre_g9b_r6_plus_f3_author_decision_reconciliation_record.md) v2.0, `DQ-F3-1` a `DQ-F3-20` pendientes, con enmiendas propuestas de `F3-D2` (puntos 4 y 5) y de `DQ-D1-7`, no aplicadas; prompt canónico reconciliado `PREPARED — NOT AUTHORIZED`; clase planificada `INTEGRATED_PHASE` no congelada; clase de la reconciliación `DOCUMENTATION_STATUS_ONLY`; implementación y publicación no autorizadas; `selfApproved=false`; caracterización focal de riesgos `PRE-G9B-R6-plus-F3-FOCUSED-RISK-CLOSEOUT` por instrucción autoral de 2026-10-12 (direcciones autorales registradas, no aprobaciones: R, M1, L1, búfer de inserción independiente, objetos especializados, T0, U0), sobre `T_F3_RECONCILIATION` `0eb50311d55a099de70e3f222b885b31685ac0df`, tree `061e08f1a9d821cf642827afaf52d802629b940a`: [informe de viabilidad focal](../validation/pre_g9b_r6_plus_f3_focused_feasibility_report.md); [registro de riesgos](../validation/pre_g9b_r6_plus_f3_risk_closeout_candidate.md) (2 cerrados, 8 cerrados con restricción explícita, 1 abierto: `F3R-ATOMICITY-COMMIT`); [candidato de diseño de inserción restringida](../architecture/pre_g9b_r6_plus_f3_restricted_insertion_design_candidate.md) `PROPOSED — PENDING AUTHOR REVIEW`; [registro de preparación de decisiones](../validation/pre_g9b_r6_plus_f3_focused_author_decision_preparation_record.md) v3.0, `DQ-F3-1` a `DQ-F3-24` pendientes, enmiendas propuestas de `F3-D2` y `DQ-D1-7` no aplicadas; prompt canónico `PREPARED — NOT AUTHORIZED`; clase `INTEGRATED_PHASE` no congelada; clase de la actividad `DOCUMENTATION_STATUS_ONLY`; implementación y publicación no autorizadas; `selfApproved=false`; reconciliación de decisiones autorales `PRE-G9B-R6-plus-F3-AUTHOR-DECISION-RECONCILIATION` por instrucción autoral de 2026-10-12, sobre `T_F3_RISK` `8b41af11316f90d7a068ce6af4859213240ce6a6`, tree `8be60e86e09f957f1735990b966190bd44ffab2a`: [informe de reconciliación](../validation/pre_g9b_r6_plus_f3_author_decision_reconciliation_report.md) (`DQ-F3-1` a `DQ-F3-24`, todas pendientes); [evaluación de `DQ-F3-21`](../validation/pre_g9b_r6_plus_f3_dq21_option_assessment.md) (opciones K1 refinada, K2 y S sin seleccionar; el procedimiento de restauración inmediata deja reaparecer una inserción fallida, corrección `ER-F3R-1`); [registro de riesgos reconciliado](../validation/pre_g9b_r6_plus_f3_risk_register_reconciliation.md) (`F3R-ATOMICITY-COMMIT` abierto pendiente de disposición autoral; `F3R-RECOVERY-FAILURE` abierto no establecido); [propuestas de enmienda normativa](../validation/pre_g9b_r6_plus_f3_normative_amendment_proposals.md) `P1`–`P6` no aprobadas ni aplicadas; [registro final de preparación de decisiones](../validation/pre_g9b_r6_plus_f3_final_author_decision_preparation_record.md) v4.0 con hoja de decisión Q1–Q7; [diseño sucesor](../architecture/pre_g9b_r6_plus_f3_restricted_insertion_design_successor_candidate.md) `PROPOSED — PENDING AUTHOR REVIEW`; prompt canónico `PREPARED — DECISION-RECONCILED — NOT AUTHORIZED`; clase `INTEGRATED_PHASE` no congelada (revisión de reclasificación si K2); clase de la actividad `DOCUMENTATION_STATUS_ONLY`; implementación y publicación no autorizadas; `selfApproved=false`; puerta de seguridad de recuperación `PRE-G9B-R6-plus-F3-DQ21-FOCUSED-RECOVERY-SAFETY-GATE` por instrucción autoral de 2026-10-12, sobre `T_F3_DECISION_RECONCILIATION` `3e24ed3aca422eef4e844a6c1230a3a3fc599c21`, tree `65e282431a6ece824c783e8217bed74b85b79e68`: [informe de seguridad de recuperación](../validation/pre_g9b_r6_plus_f3_dq21_recovery_safety_report.md) (el almacenamiento de deshacer propio del pegado elimina las ramas de rehacer previas, de modo que K1-R con deshacer y poda queda retirado, corrección `ER-F3R-2`; K1-S certificado con restauración del UUID del documento; recarga con historial aislado K1-R-H certificada con historial completo de deshacer/rehacer; identificación por contenido del almacenamiento y puerta de quietud previa); [evaluación actualizada de `DQ-F3-21`](../validation/pre_g9b_r6_plus_f3_dq21_recovery_option_assessment.md) (recomendación, no decisión); [matriz de preservación](../../geocedg/validation/pre-g9b-r6-plus/pre-g9b-r6-plus-f3-dq21-recovery-state-matrix.json); [actualización del registro de riesgos](../validation/pre_g9b_r6_plus_f3_risk_register_recovery_gate_update.md) (`F3R-ATOMICITY-COMMIT` y `F3R-DOCUMENT-IDENTITY-SUCCESS` abiertos pendientes de disposición autoral; `F3R-RECOVERY-FAILURE` y `F3R-UNDO-EQUAL-CONTENT-PENDING` abiertos no establecidos); [actualización de la hoja de decisión](../validation/pre_g9b_r6_plus_f3_author_decision_sheet_recovery_update.md) v4.1; `DQ-F3-1` a `DQ-F3-24` pendientes; prompt canónico `PREPARED — DECISION-RECONCILED — RECOVERY-GATED — NOT AUTHORIZED`; clase `INTEGRATED_PHASE` no congelada; clase de la actividad `DOCUMENTATION_STATUS_ONLY`; implementación y publicación no autorizadas; `selfApproved=false`; puerta de viabilidad correctiva `PRE-G9B-R6-plus-F3-DQ21-RECOVERY-CORRECTIVE-FEASIBILITY-GATE` por instrucción autoral de 2026-10-12, sobre `T_F3_RECOVERY_SAFETY` `6c07e01a834e0a3ecd7af7290bc7d2ddef50ceb6`, tree `8f2e141bcb1311051b14d8efb3d7289b15e95212`: [informe de viabilidad correctiva](../validation/pre_g9b_r6_plus_f3_dq21_corrective_feasibility_report.md) (una barrera de generación con API heredada pública cancela todo almacenamiento de deshacer pendiente, también de contenido igual, y conserva el historial completo; recarga protegida sin el reintento recursivo heredado; contención especificada pero no implementada; el UUID del documento es un identificador de linaje y puede conservarse en una inserción correcta); [evaluación corregida de `DQ-F3-21`](../validation/pre_g9b_r6_plus_f3_dq21_corrected_option_assessment.md) (recomendación, no decisión: K1 en forma de barrera, U0, `INTEGRATED_PHASE`, K2 no necesario); [matriz correctiva](../../geocedg/validation/pre-g9b-r6-plus/pre-g9b-r6-plus-f3-dq21-corrective-state-matrix.json); [actualización de riesgos](../validation/pre_g9b_r6_plus_f3_risk_register_corrective_update.md) (`F3R-UNDO-EQUAL-CONTENT-PENDING` y `F3R-DOCUMENT-IDENTITY-SUCCESS` cerrados con restricción explícita; `F3R-RECOVERY-FAILURE` abierto solo en contención; `F3R-ATOMICITY-COMMIT` pendiente de disposición autoral); [hoja de decisión](../validation/pre_g9b_r6_plus_f3_author_decision_sheet_corrective_update.md) v4.2 (`DQ-F3-21` lista para disposición final); `DQ-F3-1` a `DQ-F3-24` pendientes; prompt canónico `PREPARED — DECISION-RECONCILED — RECOVERY-CORRECTED — NOT AUTHORIZED`; clase `INTEGRATED_PHASE` no congelada; clase de la actividad `DOCUMENTATION_STATUS_ONLY`; implementación y publicación no autorizadas; `selfApproved=false`; puerta de integridad semántica del historial de deshacer `PRE-G9B-R6-plus-F3-UNDO-HISTORY-SEMANTIC-INTEGRITY-GATE` por instrucción autoral de 2026-10-12, sobre `T_F3_RECOVERY_CORRECTIVE` `6e41bf4426b9bdcb137f42e783038b02827ff3bd`, tree `8b614863de45a7fccb93ec751871498c8ee7bbd1`: [informe de integridad del historial](../validation/pre_g9b_r6_plus_f3_undo_history_semantic_integrity_report.md) (la copia heredada del historial pierde etiquetas y agrupación de las acciones de deshacer, observable tras arrastres ordinarios, corrección `ER-F3R-3`; mover los comandos originales mediante una subclase GeoCeDG del gestor de deshacer los conserva; contador de almacenamientos pendientes; aislamiento modal tras un fallo grave); [evaluación final de `DQ-F3-21`](../validation/pre_g9b_r6_plus_f3_dq21_final_option_assessment.md) (recomendación, no decisión; U0, sin cambio compartido); [adenda de diseño](../architecture/pre_g9b_r6_plus_f3_recovery_design_addendum_candidate.md) `PROPOSED — PENDING AUTHOR REVIEW`; [actualización de riesgos](../validation/pre_g9b_r6_plus_f3_risk_register_history_integrity_update.md); [hoja final de decisión autoral F3](../validation/pre_g9b_r6_plus_f3_final_author_decision_sheet.md) v5.0 (Q1–Q7, `DQ-F3-1` a `DQ-F3-24` pendientes); puerta técnica final `READY FOR AUTHOR DISPOSITION` (no implica implementación, verificación ni aprobación); prompt canónico `PREPARED — DECISION-RECONCILED — RECOVERY-CORRECTED — HISTORY-INTEGRITY-GATED — NOT AUTHORIZED`; clase `INTEGRATED_PHASE` no congelada; clase de la actividad `DOCUMENTATION_STATUS_ONLY`; implementación y publicación no autorizadas; `selfApproved=false`; reconciliación de la auditoría independiente `PRE-G9B-R6-plus-F3-INDEPENDENT-AUDIT-RECONCILIATION` por instrucción autoral de 2026-10-12, sobre `T_F3_UNDO_HISTORY_INTEGRITY` `e479b76d47c4e62baf9a4cf511ec06268c5b5ab3`, tree `749005c525af0d54724fa9acc1608bde2420253a`: [auditoría independiente](../validation/pre_g9b_r6_plus_f3_independent_final_design_safety_audit.md) (`GO WITH CONDITIONS`, 0 bloqueos, puertas G1–G7, observaciones N1–N5, NE1–NE2; copia byte a byte) e [informe de reconciliación](../validation/pre_g9b_r6_plus_f3_independent_audit_reconciliation_report.md) (instantánea nativa de recuperación completa y verificada, distinta del archivo de deshacer; contabilidad conservadora de almacenamientos pendientes C1; reanexión del historial solo en quietud; aislamiento con tres salidas y sin exportación del estado no certificado; UUID conservado); [adenda de diseño sucesora](../architecture/pre_g9b_r6_plus_f3_recovery_design_addendum_successor_candidate.md) `PROPOSED — PENDING AUTHOR REVIEW`; [registro de riesgos](../validation/pre_g9b_r6_plus_f3_risk_register_audit_reconciliation.md); [propuestas normativas reconciliadas](../validation/pre_g9b_r6_plus_f3_normative_amendment_proposals_reconciled.md) `P1`–`P7`; [hoja final de decisión autoral F3](../validation/pre_g9b_r6_plus_f3_final_author_decision_sheet_v6.md) v6.0 (Q1–Q7, `DQ-F3-1` a `DQ-F3-24` pendientes; preferencias autorales registradas, no ratificadas); prompt canónico `PREPARED — DECISION-RECONCILED — RECOVERY-CORRECTED — HISTORY-INTEGRITY-GATED — AUDIT-RECONCILED — NOT AUTHORIZED` con condiciones de parada FR-F3-1 a FR-F3-8; clase `INTEGRATED_PHASE` no congelada; clase de la actividad `DOCUMENTATION_STATUS_ONLY`; implementación y publicación no autorizadas; `selfApproved=false`; cierre autoral del diseño `PRE-G9B-R6-plus-F3-AUTHOR-DESIGN-CLOSEOUT` por decisión autoral de 2026-10-13 sobre la base de diseño aprobada `9d130b43fbeb731a25d5dcf6413ed0dd0439f61e`, tree `daec52cd9f2cfe395bfac26b9556a11276323a9f`: [registro de cierre autoral del diseño F3](../validation/pre_g9b_r6_plus_f3_author_design_closeout_record.md) (diseño F3 `DESIGN — AUTHOR APPROVED`: Q1–Q7 aprobadas, disposición final de `DQ-F3-1` a `DQ-F3-24`, `P1`–`P7` aprobadas con `F3-D2` ítems 1–5 enmendados por `P1` y `DQ-D1-7` enmendado por `P2`, condiciones de parada FR-F3-1 a FR-F3-8 vinculantes, clase objetivo `INTEGRATED_PHASE` (PHASE + INTEGRATION) a congelar en la autorización de implementación, política de deuda C20-1 con elementos diferidos nombrados); [registro de riesgos del cierre](../validation/pre_g9b_r6_plus_f3_risk_register_design_closeout.md); prompt canónico `F3 DESIGN AUTHOR APPROVED — PREPARED — IMPLEMENTATION NOT AUTHORIZED`; implementación, verificación técnica, smoke autoral, cierre de producto y publicación no realizados ni autorizados; `DEBT-R6PLUS-FILE-INSERT-SURFACE` sigue abierta; `authorApproved=true` solo para el diseño; `selfApproved=false`; autorización de implementación `PRE-G9B-R6-plus-F3-IMPLEMENTATION-AUTHORIZATION` por instrucción autoral de 2026-10-13 sobre la base exacta `108d9cb6591aef92135a95ec9bf71482fcd78e7f`, tree `45644a6fabdb5e3b4cb23df063761f57d3fdf133`: [registro de autorización de implementación](../validation/pre_g9b_r6_plus_f3_implementation_authorization_record.md) (puerta de entrada PASS; clase `INTEGRATED_PHASE` congelada con la fase `PRE-G9B-R6-PLUS-F3`, comprobaciones `compile.desktop.semantic`, `workspace-profile.product` y `junit.desktop.pre-g9b-r6-plus-f3.semantic`, más `INTEGRATION`; sin `FINAL`; rama local `phase/pre-g9b-r6-plus-f3-implementation`; condiciones FR-F3-1 a FR-F3-8 vinculantes; prompt canónico no enmendado); candidato técnico local de implementación con [informe de candidato técnico](../validation/pre_g9b_r6_plus_f3_candidate_report.md) (inserción restringida R con L1, M1/MU-1, búfer de inserción propio con procedencia `D1`, T0 «Aplicar estilos…», gestor de deshacer GeoCeDG con contabilidad C1, barrera de generación, instantánea nativa verificada, K1-S, K1-R-H y aislamiento con tres salidas; especificación `geocedg/specs/ui/document-insertion.md` `PROPOSED`; fase registrada `PRE-G9B-R6-PLUS-F3`; PHASE e INTEGRATION sobre el commit congelado notificadas fuera del informe); smoke autoral pendiente; cierre de producto y publicación no autorizados; `DEBT-R6PLUS-FILE-INSERT-SURFACE` abierta; `selfApproved=false`; smoke autoral del candidato original `165471154cd16e8875994a21eb49fbc2f828216b` **FAIL — BLOCKING** (ventanas auxiliares ocultas registradas por cada inserción, Abrir reciente redirigido, título «(1)», el proceso no termina; rechazo de un Locus V2 que depende de los ejes); corrección acotada `PRE-G9B-R6-plus-F3-R1` autorizada el 2026-10-13: [informe de causa raíz](../validation/pre_g9b_r6_plus_f3_r1_smoke_failure_root_cause_report.md), [informe del candidato correctivo](../validation/pre_g9b_r6_plus_f3_r1_corrective_candidate_report.md) (liberación de las ventanas de los auxiliares, ejes como constantes de construcción en el cierre, diagnósticos con etapa y causa; selección F3 ampliada); recibos del candidato original conservados y no reutilizados; smoke autoral de F3-R1 pendiente; cierre de producto y publicación no autorizados; después, smoke autoral de F3-R1: ciclo de vida PASS (observación autoral) y Aplicar estilos (T0) **FAIL — BLOCKING**; corrección acotada `PRE-G9B-R6-plus-F3-R2` autorizada el 2026-10-13: [informe de causa raíz](../validation/pre_g9b_r6_plus_f3_r2_apply_styles_root_cause_report.md), [informe del candidato correctivo](../validation/pre_g9b_r6_plus_f3_r2_corrective_candidate_report.md) (el ámbito ignora los objetos de un documento cerrado que la selección heredada conserva tras Abrir, Abrir reciente o Nuevo; la ayuda y la guía aclaran que se copian los estilos predeterminados del documento, no los de sus objetos; `P5` sin cambios; la expectativa de copiar los estilos de los objetos correspondientes queda pendiente de decisión autoral); recibos de F3-R1 conservados y no reutilizados; smoke autoral de F3-R2 pendiente; cierre de producto y publicación no autorizados); dependencia dura: `D1` (Insertar archivo conserva el contrato de unidades y procedencia de `D1`); sin dependencia con `A-2` ni con `C` en ningún sentido; predecesor recomendado: `F2` en el orden autoral; puerta global: cierre antes del cierre global de `PRE-G9B-R6-plus`, dentro de `G`; clase planificada `INTEGRATED_PHASE` (`PHASE` registrada + `INTEGRATION`), congelada al autorizarse |
| `PRE-G9B-R6-plus-F4` | entrada compacta del grosor en la barra de estilo (`F4-A`), recomprobación DXF con AutoCAD 2026 (`F4-B`), tamaño físico del texto en PDF (`F4-C`) y PDF con fuentes Type 1 incrustadas (`F4-D`); añadida por la decisión autoral de planificación de 2026-10-09 | `COMPLETE — AUTHOR APPROVED — PUBLISHED` (cierre documental agregado de 2026-10-14, `19f8f206`, publicado en el `main` `abe12893`; `F4-A` `6baa66a5` y `F4-D` `6214d15a` `PASS — AUTHOR APPROVED — PUBLISHED`; `F4-B` cerrada solo para AutoCAD 2026; `F4-C` aplazada como `TD-PDF-1`; `OBS-F4P-FREEHEP-XREF-SIZE` abierta; [registro del cierre agregado](../validation/pre_g9b_r6_plus_f4_aggregate_closeout_record.md); fila añadida por la reconciliación de G el 2026-10-14); dependencia dura hacia `G`: ninguna; predecesor operativo recomendado de `G` entre `F3` y `G` (decisión autoral de 2026-10-09); puerta global: cierre de `PRE-G9B-R6-plus` en `G` |
| `PRE-G9B-R6-plus-G` | ayuda, verificación integrada y cierre de `PRE-G9B-R6-plus` | `PASS — AUTHOR APPROVED — PUBLISHED` (2026-10-15, [registro de cierre](../validation/pre_g9b_r6_plus_g_closeout_record.md): candidato técnico G-R1 T' `da1a0952`, árbol `6e02685b`, `AUTHOR SMOKE = PASS`, versión `1.1.0` / `2026-10-15` adoptada; publicado el 2026-10-15 como `main` `b9bdb1e1`); anterior: `IMPLEMENTATION AUTHORIZED — G-R1 TECHNICAL CANDIDATE PENDING AUTHOR REVIEW` (implementación autorizada el 2026-10-14 sobre la base exacta publicada `ceb5a7e9`, [registro de autorización](../validation/pre_g9b_r6_plus_g_implementation_authorization_record.md); caracterización SC-01 a SC-27 con violaciones de contrato SC-01, SC-02 y SC-11; integración correctiva G-R1 autorizada el 2026-10-15 ([registro G-R1](../validation/pre_g9b_r6_plus_g_r1_authorization_record.md)): candidato original T `dd3937cf` verificado y sustituido para la revisión final, D-1 aceptada, corrección acotada de SC-01, SC-02 y SC-11 ([informe de corrección](../validation/pre_g9b_r6_plus_g_r1_correction_report.md)), [hoja de decisiones autorales](../validation/pre_g9b_r6_plus_g_r1_author_decision_sheet.md); candidato técnico T' con `1.1.0` / `2026-10-15`, no aprobado ni publicado, [informe de candidato](../validation/pre_g9b_r6_plus_g_candidate_report.md); [registro estructurado de deuda](../validation/pre_g9b_r6_plus_g_structured_debt_register.md); disposiciones autorales pendientes antes del cierre global); anterior: `NOT AUTHORIZED`; preparación `PREPARED — PENDING AUTHOR REVIEW` (2026-10-14; [paquete de preparación](../architecture/pre_g9b_r6_plus_g_readiness_package.md), prompt canónico candidato no autorizado); reconciliación de decisiones autorales `PREPARED — PENDING AUTHOR REVIEW` (2026-10-14, sobre el `main` publicado `abe12893`; [registro de reconciliación](../architecture/pre_g9b_r6_plus_g_author_decision_reconciliation.md); contrato de metadatos de producto candidato; prompt candidato revisión 2 no autorizado; `DQ-G-1` a `DQ-G-9` pendientes del autor, `DQ-G-10` resuelta); reconciliación final del diseño autoral (2026-10-14; [registro de decisiones de diseño](../validation/pre_g9b_r6_plus_g_author_design_decision_record.md): versión objetivo `1.1.0`, fecha de versión `2026-10-15` designada por el autor, direcciones de `DQ-G-1` a `DQ-G-10` aceptadas, decisiones pendientes enumeradas; prompt revisión 3 `NOT AUTHORIZED`); **diseño `AUTHOR APPROVED`** (2026-10-14, [registro de cierre del diseño](../validation/pre_g9b_r6_plus_g_author_design_closeout_record.md); contrato de metadatos `AUTHOR APPROVED — DESIGN`; prompt `DESIGN AUTHOR APPROVED — IMPLEMENTATION NOT AUTHORIZED`; implementación no autorizada); dependencias duras: `A-1`, `A-2`, `B`, `C`, `D1`, `E1` (`E1-L` y `E1-P`), `E2`, `E3`, `F1`, `F2` y `F3`; predecesor recomendado: `F3`; puerta global: su `PASS — AUTHOR APPROVED` desbloquea `PRE-G9B-R7`; entrada obligatoria: requisito autoral `ENH-R6PLUS-G-ABOUT-PRODUCT-METADATA` (2026-10-07: «Acerca de» propio de GeoCeDG con nombre, versión canónica, fecha de versión distinta de la fecha de compilación y ruta de licencias que distingue EUPL-1.2, CC BY 4.0, términos heredados y la condición `INTERNAL`/`NC`/`COMMERCIAL`; versión visible `1.0.0` hasta el cierre de `G` y `1.1.0` al alcanzar `G = PASS — AUTHOR APPROVED`, con su fecha de versión; sin cambio del «Acerca de» de Classic); publicación, tag y release siguen siendo decisiones autorales separadas; clase propuesta `INTEGRATED_PHASE` (`INTEGRATION`) |
| `PRE-G9B-R7` | preparación integrada y cierre PRE-G9B | `PASS — AUTHOR APPROVED — PUBLISHED` (decisión autoral de 2026-10-15, `AUTHOR SMOKE = PASS`, [registro de cierre](../validation/pre_g9b_r7_closeout_record.md): candidato aprobado `0120cc40c4c49bc159e930dc42d1fe252467c7bf`, árbol `21d563cf`; `FINAL` `verification-58826f64bff64fbd991d20df1e480174` `ACCEPTED / COMPLETE` 41/41, recibo `bbef47fa`; `DEC-R7-D1`–`D6` y `DEC-R7-G1`–`G9` adoptadas; `TD-R3-CONSTRUCTION-PROTOCOL-MINIMAL-REORDER = OPEN — CORRECTION DEFERRED — AUTHOR DECIDED`; `COMMERCIAL POLICY STATUS RECONCILIATION = AUTHOR ACCEPTED — DOCUMENTARY ONLY`; publicado el 2026-10-15 como `main` `372da89f` con la etiqueta anotada `geocedg-pre-g9b-r7-pass`, registrado por `PRE-G9B-CU0` el 2026-10-19; la decisión no autorizó nada posterior); anterior: `EXECUTION AUTHORIZED — TECHNICAL CANDIDATE PENDING AUTHOR REVIEW` (autorización autoral de 2026-10-15 sobre la base publicada exacta `b9bdb1e119fcc6d8f5bcdf3e1dea43c1a9a64513`, árbol `3aef929b0b5939854d9ccd736a919b496172a30e`; `CHANGE_ROUTE = ORDINARY`, clase `GLOBAL_IMPACT` congelada por el autor, aceptación primaria `FINAL`, cierre `AUTHOR_OPERATED`; [registro de entrada](../validation/pre_g9b_r7_phase_entry_record.md), [prompt](../../.github/prompts/tasks/pre-g9b-r7-readiness-closeout.prompt.md) enmendado como contrato de ejecución; smoke autoral requerido; G9B no autorizada); anterior: `DESIGNED — NOT AUTHORIZED`; el requisito `PRE-G9B-R6-plus = PASS — AUTHOR APPROVED` quedó registrado el 2026-10-15 (pendiente de publicación; declaración de entrada en el [registro de cierre de G](../validation/pre_g9b_r6_plus_g_closeout_record.md) §9); anterior: **BLOCKED UNTIL PRE-G9B-R6-plus IS PASS — AUTHOR APPROVED**; clase congelada al iniciar la fase |

Se adoptó la secuencia propuesta por el autor con cuatro cambios. El primero es
la decisión autoral de revisión: se insertan `R2-E0` y `R2-E1` entre `R2` y `R3`
para llevar la materialización generalizada por token exacto entre curvas
semánticas (`AD-R0-1`). Los otros tres están justificados por evidencia: `R2` se reduce a provenance del extremo métrico, porque `D1` es
conformidad y cualquier extensión es una capacidad nueva con su propio ADR; se
añade `R1-R1` porque el cierre del riesgo R4 es un test de producto Desktop bajo
el perímetro `G9U1` y no puede compartir la clase congelada de `R1`; y `R5` se
divide en `R5-A`/`R5-B` porque la superficie canónica de comandos exige un ADR
de compatibilidad propio, alcanza costuras de localización del kernel
compartido y arrastra un riesgo de identidad semántica que la navegación de la
guía no tiene.

#### Fases previas a `R4` registradas por `PRE-G9B-R3-R1` (decisión autoral de 2026-09-25)

El autor fija este orden de ejecución:

```text
cierre de PRE-G9B-R3
        |
        v
PRE-G9B-R3-C1
        |
        v
PRE-G9B-R3-C1-U1
        |
        v
PRE-G9B-R3-X1
        |
        v
PRE-G9B-R3-X2   (solo si R3-X1 no repara las deudas del evaluador)
        |
        v
PRE-G9B-R4
```

El orden es deliberado y es solo una decisión de orden de ejecución. No implica
que `R3-C1` y `R3-X1` sean la misma fase, ni que `R3-C1` sea prerrequisito
semántico de la certificación de puntos de expresión, ni que `R4` dependa
matemáticamente de la semántica del portapapeles. Son tareas separadas, con
autorización y verificación separadas; cada implementación exige una
autorización autoral explícita y un commit base exacto. Registrarlas aquí no
inicia ninguna de las dos. `R4` conserva su objetivo (autoría de `SplineV2`,
creación de listas ordenadas, frontend y localización) y no absorbe ni `R3-C1`
ni `R3-X1`.

##### `PRE-G9B-R3-C1` — rollback atómico del portapapeles y corrección de la clausura de predecesores

- **Estado:** `PASS — AUTHOR APPROVED` (decisión autoral de 2026-09-29) sobre el
  candidato técnico `aeb40e16a334cdd6eaa52b8182c71e9743f715fe`; clase `GLOBAL_IMPACT`, FINAL
  `ACCEPTED / COMPLETE` ([registro de cierre](../validation/pre_g9b_r3_c1_closeout_record.md),
  [informe de candidato](../validation/pre_g9b_r3_c1_candidate_report.md),
  [diseño](../architecture/pre_g9b_r3_c1_clipboard_atomicity_and_closure_design.md)).
- **Deudas principales:** `TD-CLIPBOARD-ATOMIC-ROLLBACK-PROTOCOL` y
  `TD-CLIPBOARD-CONSTANT-INPUT-PREDECESSOR-CLOSURE`, resueltas por el
  candidato aprobado: el rollback externo sigue el protocolo de runtime y conserva el
  fallo original, la política de scripts previa vuelve en toda salida fallida, la
  carga útil con identidad incluye los algoritmos padre con entradas constantes y
  una importación con identidad que el host no puede reconstruir se rechaza
  (`INCOMPLETE_CLOSURE`) en lugar de degradar a geometría libre.
- **Deuda registrada por el candidato:**
  `TD-CLIPBOARD-UPSTREAM-CONSTANT-INPUT-DEGRADATION`: en documentos sin identidad
  durable, la copia upstream sigue degradando a libre un objeto cuyo predecesor
  tiene una entrada constante. Disposición autoral (2026-09-29): se corrige antes
  de `R3-X1` en la fase planificada `PRE-G9B-R3-C1-U1`, no dentro del candidato
  congelado de `R3-C1`.

##### `PRE-G9B-R3-C1-U1` — corrección de la clausura constructiva ordinaria del portapapeles

- **Estado:** `PASS — AUTHOR APPROVED` (decisión autoral de 2026-09-29) sobre el
  candidato técnico `c595adc5ff5a8cc1b1df0b77850b633fad942926`; clase `GLOBAL_IMPACT`, FINAL
  `ACCEPTED / COMPLETE` ([registro de cierre](../validation/pre_g9b_r3_c1_u1_closeout_record.md),
  [informe de candidato](../validation/pre_g9b_r3_c1_u1_candidate_report.md),
  [diseño](../architecture/pre_g9b_r3_c1_u1_ordinary_clipboard_closure_design.md)).
- **Deuda:** `TD-CLIPBOARD-UPSTREAM-CONSTANT-INPUT-DEGRADATION`, `RESOLVED`
  por el candidato aprobado: la copia completa el algoritmo padre de cada objeto
  copiado cuya entrada es una constante de construcción (por ejemplo un eje) siempre
  que sus demás entradas estén copiadas, de modo que un objeto dependiente ya no se
  pega como geometría libre. El comportamiento heredado se reproduce en la base
  upstream fijada; la reparación no introduce identidad durable, formato de
  archivo ni migración. Observación retenida, no deuda de producto:
  `OBS-U1-PLAIN-XML-PASTE-TOLERATES-COMMAND-ERRORS`; `R3-C1-U1` no establece una
  política genérica de errores de pegado XML.
- **Objetivo:** corregir la clausura constructiva ordinaria del portapapeles sin
  introducir identidad durable CeDG en la geometría ordinaria del host: en un
  documento sin identidad durable, un objeto dependiente cuyo algoritmo definidor
  usa una constante o un eje del host no debe reconstruirse como geometría libre.
- **Separación:** la semántica de construcción ordinaria del host y la semántica
  de identidad durable CeDG permanecen separadas. La identidad durable no depende
  de esta reparación; el orden es solo una decisión de orden de ejecución.
- **Ubicación arquitectónica esperada:** copia genérica de GeoGebra (`CopyPaste`,
  `InternalClipboard`, `CopyPasteD`), con cambios upstream mínimos; cualquier
  cambio de semántica genérica requiere su propio diseño previo.
- **Momento:** por orden autoral, después de `PRE-G9B-R3-C1` y antes de
  `PRE-G9B-R3-X1`.
- **Objetivo:** restaurar la garantía de atomicidad del portapapeles ya aprobada
  y completar la clausura de copia que exigen los participantes CeDG con
  identidad durable.
- **Defectos conocidos registrados:**
  1. clausura de predecesores incompleta cuando un comando requerido tiene una
     entrada constante o de eje;
  2. desajuste del protocolo de rollback: el rollback externo del portapapeles
     entra en modo de restauración sin el protocolo de runtime
     `beginRollbackRestore()`;
  3. fallo de seguridad ante excepciones que deja los scripts bloqueados
     globalmente;
  4. `<scripting blocked="true">` sobrevive al guardado nativo y a la reapertura;
  5. casos relacionados pueden degradar en silencio auxiliares copiados en lugar
     de rechazarlos.
- **Ubicación arquitectónica esperada:** integración del kernel/runtime GeoCeDG
  compartido y costura de portapapeles, importación y serialización, con cambios
  upstream mínimos solo donde sean inevitables. Esta entrada no resuelve el
  defecto.
- **Severidad:** `HIGH`, porque vulnera la atomicidad y la persistencia y puede
  alterar en silencio el comportamiento del documento.
- **Momento:** por orden autoral, antes de `PRE-G9B-R3-X1` y de `PRE-G9B-R4`. Es
  una decisión de orden de ejecución, no una afirmación de que `R4` dependa
  matemáticamente de la semántica del portapapeles.
- **Caracterización:** [informe correctivo](../validation/pre_g9b_r3_r1_corrective_candidate_report.md)
  e [informe de candidato de `R3`](../validation/pre_g9b_r3_candidate_report.md) §5.7.

##### `PRE-G9B-R3-X1` — extensión certificada de puntos de expresión en el modelo de construcción

- **Estado:** autorizada por instrucción autoral explícita de 2026-09-29 desde
  `78134aa8bc6ac30b65ffd916713fd3ca0502e6c6`; `PASS — AUTHOR APPROVED` (decisión autoral de
  2026-09-29, smoke autoral **PASS**) sobre el candidato técnico `8ab7dddc726c044b6e019e007bca5af938e834d1` y la
  reconciliación aceptada `a624e4ad21d1b073c1153c55ae01c46cb491728a`; clase `GLOBAL_IMPACT`; su FINAL
  `verification-ecdb8e4845064b46af2ec1df49963418` permanece `REJECTED_VERIFICATION_CORE / UNTRUSTED`
  por el inventario derivado `final.shared` obsoleto y queda reconciliado por `GOV-R` sin
  nueva campaña pesada
  ([registro de cierre](../validation/pre_g9b_r3_x1_closeout_record.md),
  [registro de reconciliación](../validation/pre_g9b_r3_x1_catalog_reconciliation_record.md),
  [informe de candidato](../validation/pre_g9b_r3_x1_candidate_report.md),
  [diseño](../architecture/pre_g9b_r3_x1_certified_expression_point_design.md),
  [matriz](../validation/pre_g9b_r3_x1_validation_matrix.md)).
- **Resultado técnico del candidato:** `certified-construction-program/v2` añade una
  única operación, la traslación de punto de expresión (`P+V`, `V+P` o `P-V`, con
  `P` un punto dependiente del conductor y `V` un `GeoVector` constante finito o un
  literal cartesiano de dos números), evaluada exactamente con la fórmula existente
  de `TRANSLATE` sobre la lectura unitaria `(PX, PY, 1)` de `P`. Los programas solo
  v1 conservan versión y firma; cualquier otra expresión sigue sin programa y solo
  rica. Selector, token, ledger, completitud y familias métricas no cambian.
  Disposición de las deudas del evaluador: `TD-LOCUS-EVALUATOR-SEGMENT-DRIVER-UPDATE
  = RESOLVED_IN_X1` y `TD-LOCUS-EVALUATOR-INLINE-LITERAL-DEPENDENCY =
  RESOLVED_IN_X1`, aceptadas por el autor; `PRE-G9B-R3-X2` es `NOT NEEDED`.
- **Identificador de deuda/capacidad:** `TD-LOCUS-CERTIFIED-CONSTRUCTION-EXPRESSION-POINT`.
- **Objetivo:** extender el modelo certificado de construcción de Locus e
  intersecciones para que una familia acotada y matemáticamente certificable de
  puntos dependientes o de expresión participe en la certificación exacta de
  raíces semánticas y en la materialización. Los ejemplos motivadores son
  `C + (1,0)` y `C + u`, que hoy se evalúan geométricamente bien pero quedan fuera
  de `certified-construction-program/v1`.
- **Clasificación:** extensión de capacidad, no reparación de una regresión. El
  comportamiento v1 actual es intencional: construcción certificada no soportada
  → `CAPABILITY_NOT_AVAILABLE` → resultado solo rico → ningún token semántico de
  par → materialización inadmisible.
- **Arquitectura prevista:** kernel Java compartido, `org.geocedg.common.kernel.locus`.
  La dirección candidata es `certified-construction-program/v2`, pero la futura
  tarea `R3-X1` debe diseñar y aprobar el contrato exacto antes de implementarlo.
  La implementación nunca debe aceptar un `AlgoDependentPoint` arbitrario solo
  porque tenga coordenadas numéricas: la admisión debe ser estructural y
  certificable (tipo de operación reconocido, programas de operandos
  certificados, identidades y provenance autoritativas de los operandos,
  reproducción determinista, modelo de intervalos y coherencia, tratamiento
  explícito de las degeneraciones, sin recurso a coordenadas ni proximidad). Las
  clases de expresión no soportadas siguen `CAPABILITY_NOT_AVAILABLE`, solo ricas
  y fail-closed.
- **Controles de aceptación futuros:** `C+(1,0)` y `C+u` certificados y admisibles
  cuando pertenezcan a la familia v2 aprobada; `Translate(C,u)` conserva el
  comportamiento soportado actual. Las salidas matemáticamente equivalentes
  pueden compararse como evidencia de validación, pero la igualdad de
  coordenadas nunca establece identidad semántica.
- **Tests futuros:** punto de expresión certificado en un lugar reconstruible;
  raíces de intersección semántica; emisión del token exacto; materialización;
  redefine compatible; deshacer y rehacer; guardado y reapertura nativos;
  copia y remapeo; expresión no soportada → solo rica; expresión ambigua o no
  certificable → fail-closed; y preservación de
  `local admissibility != global completeness`.
- **Momento:** por orden autoral, después de `PRE-G9B-R3-C1-U1` y antes de
  `PRE-G9B-R4`.
- **Política de deudas del evaluador (decisión autoral de 2026-09-28):** al
  iniciar `R3-X1` se inspecciona explícitamente si
  `TD-LOCUS-EVALUATOR-SEGMENT-DRIVER-UPDATE` y
  `TD-LOCUS-EVALUATOR-INLINE-LITERAL-DEPENDENCY`, defectos reales del evaluador,
  pueden repararse de forma sinérgica dentro de `R3-X1`. No se absorben en
  silencio: solo se reparan dentro de `R3-X1` si se cumplen todas las
  condiciones de la política `Ri` (mismo subsistema de evaluación y
  certificación ya modificado, sin ampliar el propósito científico de `R3-X1`,
  sin una decisión arquitectónica adicional y con verificación compartida de
  forma natural). Si una o ambas no pueden repararse limpiamente, se registra
  `PRE-G9B-R3-X2 — evaluator correctness` como fase planificada separada,
  después de `R3-X1` y antes de `R4`. Ni `R3-X1` ni `R3-X2` se implementan
  durante `R3-C1`.

#### Clases de dependencia

**Dependencias semánticas o de contrato duras.** `R2` exige primero la enmienda
normativa del extremo métrico; `R3` exige decidir qué proyección de dependencias
durables es canónica y si cambian las firmas persistidas; `R5-B` exige un ADR de
compatibilidad aceptado; la dimensión de locale de `R6` depende del resultado de
`R5-B`; el slice de receipt de `R1` depende de `AD-R0-2`; el alcance de forma
cerrada de `R4` depende de `AD-R0-8`. **Nada de este track es dependencia dura
de G9B**: la única dependencia de fase de G9B sigue siendo el cierre
autor-aprobado de G9A3 y el contrato de primitivas.

**Predecesores de ejecución recomendados.** `R1` primero, para que las fases
posteriores puedan producir evidencia canónica de closeout; `R1-R1` pronto, por
su bajo coste y porque el riesgo se propaga a todas las etapas de familia G9B;
`R3` antes de `R4`, con `R3-C1`, `R3-C1-U1` y `R3-X1` intercaladas por la decisión autoral de
orden de ejecución registrada arriba; `R5-B` antes de `R6`. Por decisión autoral de 2026-10-01 la secuencia sigue `R6` → `PRE-G9B-R6-plus` → `R7`, y `R7` exige `PRE-G9B-R6-plus` = `PASS — AUTHOR APPROVED`. Dentro del mini-track, el [plan](../architecture/pre_g9b_r6_plus_minitrack_plan.md) §3.1 separa las tres clases: dependencias duras (`P0` → todas las subfases; `D0` → `D1`; `A-1` → `A-2`; `A-1`, `B` y `D1` → `C`; `D1` → `E2`, `E3` y `F3`; `A-1`, `A-2`, `B`, `C`, `D1`, `E1`, `E2`, `E3`, `F1`, `F2` y `F3` → `G`; y, limitadas a la parte frontend de la subfase dependiente, `A-1` → `D1` para la barra de estado, `E1` → `E2` para los iconos de herramienta y `B` → `E3` para el enlace con `ExportArea`), orden de ejecución recomendado, aceptado por el autor el 2026-10-02 al dividir `A` en `A-1` y `A-2` y ampliado el 2026-10-03 con `F3` antes de `G` (`P0` → `A-1` → `B` → `D0` → `D1` → `A-2` → `C` → `E1` → `E2` → `E3` → `F1` → `F2` → `F3` → `G`; orden operativo elegido por el autor, no una dependencia: `D0` es técnicamente independiente y puede programarse en paralelo con `A-1` o `B`, y `F3` no depende de `A-2` ni de `C` ni condiciona a `C`) y puertas globales (`PRE-G9B-R7` exige `PRE-G9B-R6-plus` = `PASS — AUTHOR APPROVED`; revisión de derechos de las definiciones GGT y de los iconos antes de distribuirlos; publicación, tag y release separados; G11, G12 y G15 conservan su ownership). Ningún cliente frontend es prerrequisito de la semántica que consume. Nada de `PRE-G9B-R6-plus` es dependencia dura de `G9B`.

**Puertas globales/de release.** `G9-R4-PERIODIC-QUARANTINE-NATIVE-ROUNDTRIP`
requiere resolución o disposición autoral explícita antes del cierre global G9 y
no es puerta de entrada de G9B. Publicación, tag, release y PROFILE COMMERCIAL
siguen siendo disposiciones autorales separadas.

#### Decisiones autorales (todas decididas el 2026-09-17)

`AD-R0-1` incluir la materialización de pares Locus V2 como extensión de
capacidad de `PRE-G9B-R` (`R2-E0` diseño, `R2-E1` implementación), con alcance
más amplio que el par mixto observado. `AD-R0-2` resolver `checker_identity_hash`,
`input_identity_hash` y `accepted_profiles` **dentro de `R1`**, reutilizando la
semántica de aceptación existente, sin crear un segundo sistema de aceptación y
sin fabricar hashes. `AD-R0-3` planificar el cierre del riesgo R4 en `R1-R1` con
evidencia real de ciclo de vida nativo `.cedg`, evitando ampliar la API del
kernel solo para habilitar un test cuando la evidencia durable basta. `AD-R0-4`
adoptar la presentación canónica en inglés de los nombres de comando,
conservando los nombres localizados como alias de compatibilidad en la entrada
ordinaria donde la compatibilidad vigente lo permita, sin cambiar XML ni
serialización y manteniendo GGBScript canónico inglés/interno; se formaliza en el
ADR de compatibilidad de `R5-B`. `AD-R0-5` corregir el tooltip inválido de
`SplineV2` dentro de `R4`, no como microfase independiente. `AD-R0-6` `R3` se
planifica como fase integrada, sin migración silenciosa y anticipada de firmas
persistidas históricas: si la proyección canónica exige migración, se diseña
explícitamente y se detiene para revisión autoral antes de implementarla.
`AD-R0-7` no crear por ahora un segundo ledger global de deuda técnica.
`AD-R0-8` el Desktop puede construir la forma cerrada canónica solo mediante una
acción de usuario explícita de forma cerrada, y puede sintetizar el miembro
primero/último repetido que exige la representación del kernel; nunca inferir el
cierre por proximidad de coordenadas, coincidencia visual o un clic repetido
ambiguo. `AD-R0-9` autorizar, **después del cierre de R0**, una tarea separada de
capa de gobierno que añada stubs de prompt, que deben permanecer
`PROPOSED / UNEXECUTED / NOT AUTHORIZED` hasta su autorización separada y cuyo
inventario debe incluir `R2-E0` y `R2-E1`; `PRE-G9B-R0` no los creó porque
`CLAUDE.md` prohíbe editar `.github/prompts/**` como efecto colateral de otra
tarea.

La aprobación autoral de `PRE-G9B-R0` cubre la caracterización, la disposición
de deuda, `AD-R0-1`…`AD-R0-9` y el diseño escalonado revisado incluidos `R2-E0`
y `R2-E1`. **No autoriza la ejecución** de `R1`, `R1-R1`, `R2`, `R2-E0`, `R2-E1`,
`R3`–`R7`, G9B, G9C, G9U2, G10 productivo, G12 adicional, DXF `SPLINE` exacto,
PROFILE COMMERCIAL, distribución comercial, publicación de binarios, tag, release
ni contactos con GeoGebra/OpenGeoProver. Registrar `R2-E0`/`R2-E1` en el roadmap
no inicia ninguna de las dos fases.

### Track PRE-G9B-CU — corrección y usabilidad

**Antecedentes:** marco de planificación `PLANNING FRAMEWORK — AUTHOR APPROVED WITH
AMENDMENTS` (instrucción autoral «PRE-G9B-CU — Author Plan Approval, Architectural
Refinements and CU0 Authorization» de 2026-10-19). `PRE-G9B-CU0` está
`PASS — AUTHOR APPROVED` (decisión autoral de 2026-10-20 sobre el candidato técnico
`636a0070` y su descendiente documental `d684e740`, publicados para revisión en la rama
`phase/pre-g9b-cu0-candidate`; [registro de verificación](../validation/pre_g9b_cu0_verification_record.md),
[registro de cierre](../validation/pre_g9b_cu0_closeout_record.md)). `PRE-G9B-CU1` está
`PASS — AUTHOR APPROVED`, con smoke autoral `PASS` (decisión autoral de 2026-10-20 sobre el
candidato técnico correctivo `143f5d37` y su descendiente documental `2fe8ed19`, publicados
para revisión en la rama `phase/pre-g9b-cu1-implementation`;
[registro de cierre](../validation/pre_g9b_cu1_closeout_record.md)). La arquitectura de `CU2`
está `AUTHOR APPROVED` con la precisión D-CU2-20-R y su implementación está autorizada,
condicionada, sobre la base exacta `070af6f9` (decisión autoral de 2026-10-21;
[registro de aprobación](../validation/pre_g9b_cu2_author_architecture_approval_record.md)); la preparación, su
revisión focalizada y su cierre de coherencia se publicaron en la rama
`phase/pre-g9b-cu2-preparation` ([informe](../validation/pre_g9b_cu2_preparation_candidate_report.md),
[propuesta normativa](../architecture/pre_g9b_cu2_normative_proposal.md),
[hoja de decisiones](../validation/pre_g9b_cu2_author_decision_sheet.md)). La implementación T0–T13 es un candidato técnico local en la rama `phase/pre-g9b-cu2-implementation` ([informe del candidato](../validation/pre_g9b_cu2_implementation_candidate_report.md), [registro de verificación](../validation/pre_g9b_cu2_verification_record.md)); su descendiente correctivo, en la rama local `phase/pre-g9b-cu2-corrective`, aplica las decisiones D-CU2-T13-R1, D-CU2-T13-R2, D-CU2-T13-R4, D-CU2-T13-R6 y D-CU2-T13-R7 y el mandato autoral de autonomía correctiva controlada de 2026-10-23, y su candidato correctivo `2856f246` quedó verificado ([registro de la corrección autónoma](../validation/pre_g9b_cu2_corrective_autonomy_record.md)); la resolución autoral consolidada de 2026-10-23 aprobó sus doce decisiones de nivel C, y el candidato final `6ff1ddf7` ([paquete de revisión final](../validation/pre_g9b_cu2_final_review_package.md)) se publicó para auditoría en la rama `phase/pre-g9b-cu2-corrective` y el autor lo aprobó el 2026-10-24 con su comprobación manual ([registro de cierre de `CU2`](../validation/pre_g9b_cu2_closeout_record.md)); con su cierre se integra en `main`. `PRE-G9B-CU2` está `PASS — AUTHOR APPROVED`; antes del cierre no estaba
`PASS`. La preparación de `PRE-G9B-CU3` (2026-10-24, base `main` = `e6c908f2`; [expediente](../validation/pre_g9b_cu3_preparation_candidate_report.md)) se publicó en la rama `phase/pre-g9b-cu3-preparation` en `80d72a50`; el autor aprobó su diseño y autorizó la implementación en dos incrementos con puertas bloqueantes sobre esa base exacta ([registro de aprobación](../validation/pre_g9b_cu3_author_design_approval_record.md)). La implementación, en la rama `phase/pre-g9b-cu3-implementation` (publicada en `1a0903aa` para su auditoría), está detenida en el paso T2 porque la puerta G-M3 no se supera en la autoridad del objetivo ([informe de la puerta](../validation/pre_g9b_cu3_m3_gate_report.md)). El autor confirmó el bloqueo y autorizó un estudio de la autoridad geométrica constructiva, publicado para su auditoría en la rama `phase/pre-g9b-cu3-authority-study` en `da7ca96a` ([estudio](../architecture/pre_g9b_cu3_constructive_authority_study.md)); tras revisarlo favorablemente, adoptó A2, B2, C y D como dirección de desarrollo normativo y autorizó una consolidación focal, entregada en esa rama como propuesta normativa candidata única ([propuesta](../architecture/pre_g9b_cu3_constructive_authority_normative_proposal.md)) y publicada para su auditoría en `18740956`; tras revisarla favorablemente, aceptó A2+B2+C+D como dirección arquitectónica de referencia y pidió una conciliación final con cuatro precisiones, entregada en la misma rama, local, con una recomendación consolidada única; la evolución hacia la autoridad constructiva predeterminada y la continuidad editorial de `CU10` quedan registradas como planificación futura. La conciliación se publicó en `3cd0f710`; el autor aprobó la autoridad constructiva y su normativa y reanudó la implementación desde T2 sobre esa base, en los incrementos E0 a E4 con puertas bloqueantes ([registro de aprobación](../validation/pre_g9b_cu3_constructive_authority_approval_record.md)); E1 está entregado como candidato parcial y E2 como candidato, con sus puertas registradas ([registro de E1](../validation/pre_g9b_cu3_e1_gate_record.md), [registro de E2](../validation/pre_g9b_cu3_e2_gate_record.md)); E3 completa `CU3-A` y el candidato técnico de `CU3` está congelado con `CU3-B` pendiente ([registro de E3](../validation/pre_g9b_cu3_e3_gate_record.md), [informe del candidato](../validation/pre_g9b_cu3_implementation_candidate_report.md)) y verificado con `INTEGRATED_PHASE` ([registro de verificación](../validation/pre_g9b_cu3_verification_record.md)); la rama se publicó en `735c55c6`, y el autor aceptó provisionalmente `CU3-A`, condicionado a su prueba manual y a la conciliación del censo, con `CU3-B` pendiente ([registro de la disposición](../validation/pre_g9b_cu3_author_disposition_record.md)); tras el smoke autoral, funcionalmente correcto, el rendimiento interactivo no se acepta ([registro del smoke](../validation/pre_g9b_cu3_author_smoke_record.md)), y la optimización focal autorizada (T1 a T4) se entregó como candidato optimizado ([registro de la optimización](../validation/pre_g9b_cu3_performance_optimization_record.md)), se publicó con auditoría independiente favorable y se completó con T6 en un candidato pendiente de revisión autoral ([registro de T6](../validation/pre_g9b_cu3_enclosure_reuse_record.md)), y la caracterización de T7-a, autorizada sin implementación, se entregó para decisión autoral ([registro de T7-a](../validation/pre_g9b_cu3_t7a_characterization_record.md)), y T7-a, aprobada como dirección, se implementó tras su puerta normativa en un candidato pendiente de revisión autoral ([registro de la implementación](../validation/pre_g9b_cu3_t7a_implementation_record.md)), y la estabilización de `CU3-A` dejó el candidato listo salvo la decisión D1 sobre el presupuesto de la comprobación acelerada y el smoke autoral; tras D1-A y el smoke funcionalmente satisfactorio, el candidato definitivo `f61f2954` está verificado, y `CU3-A` está `PASS — AUTHOR APPROVED` ([registro de cierre](../validation/pre_g9b_cu3_a_closeout_record.md)), con `CU3-B1` autorizado ([registro de estabilización](../validation/pre_g9b_cu3_a_stabilization_record.md)); `CU3` no está aprobado y `CU4`–`CU10` no están autorizados.
`selfApproved=false`. Historia de `CU1`: tras la preparación
([informe](../validation/pre_g9b_cu1_preparation_candidate_report.md),
[propuesta normativa revisada](../architecture/pre_g9b_cu1_normative_proposal.md),
[hoja de decisiones](../validation/pre_g9b_cu1_author_decision_sheet.md)), la implementación se
autorizó sobre la base exacta `e66ae4c0`; `INTEGRATION` rechazó dos veces el candidato
`8ee19667` por una prueba inestable preexistente
([registro de verificación](../validation/pre_g9b_cu1_verification_record.md)), y el candidato
correctivo `143f5d37` de la decisión D-CU1-R6 completó la verificación
([registro de verificación correctivo](../validation/pre_g9b_cu1_corrective_verification_record.md);
[informe del candidato](../validation/pre_g9b_cu1_implementation_candidate_report.md),
[informe correctivo](../validation/pre_g9b_cu1_corrective_candidate_report.md)).

El track procede de la aportación autoral «GeoCeDG — Corrective and Usability Track»
de 2026-10-19 (B01–B12, M01–M10) y de los hallazgos H01–H12 de su caracterización.
Autoridades del track: el
[plan consolidado](../architecture/pre_g9b_cu_corrective_usability_plan.md), el
[plan candidato revisado](../architecture/pre_g9b_cu_corrective_usability_plan_candidate.md),
el [informe de caracterización](../validation/pre_g9b_cu_characterization_evidence_report.md),
el [informe del candidato `CU0`](../validation/pre_g9b_cu0_baseline_candidate_report.md)
y la [hoja de decisiones](../validation/pre_g9b_cu0_author_decision_sheet.md). La
línea principal es `CU0` → `CU1` → `CU2` → `CU3`; cada paquete exige autorización
autoral con commit base exacto. Durante el track el libro permanece en pausa tras
BOOK-FIGPOL-PILOT y no se modifica.
Obligación de cierre del track (mandato editorial E1, instrucción autoral de 2026-10-20):
transferir los métodos científicos de GeoCeDG a apéndices técnicos del libro, con rigor y
generalidad. Mandato editorial del autor: aprobado. Diseño detallado de los apéndices:
pendiente de preparación y revisión. Redacción e incorporación a `geocedg_book`: no
autorizadas todavía. `CU10` entrega el expediente `SCIENTIFIC_METHODS_EDITORIAL_HANDOFF`
a partir del registro vivo del
[plan de transferencia científica](../architecture/pre_g9b_cu_scientific_methods_editorial_handoff_plan.md);
no inicia ninguna fase editorial, que exigirá autorización propia.

**Estado vigente (2026-11-11).** **PRE-G9B-CU — CLOSED — AUTHOR APPROVED WITH EXPLICIT FINAL VERIFICATION EXCEPTION**.
**PRE-G9B-CU10 — PASS — AUTHOR APPROVED WITH EXPLICIT FINAL VERIFICATION EXCEPTION**.
La campaña histórica conserva el rechazo técnico de `FINAL` (39/41, sin
recibo). Las tres correcciones se aplicaron después de la campaña y quedaron
sin reverificación por dispensa expresa. Se mantienen las limitaciones de
CU1–CU9 y la versión `1.1.0` del `2026-10-15`. E1 queda recibido para
una futura fase editorial sujeta a autorización propia.
**PUBLICATION — PENDING EXACT-COMMIT AUTHORIZATION**.
[Registro de cierre](../validation/pre_g9b_cu10_closeout_record.md).

### G9B - Proyecciones canónicas de primitivas

**Estado:** `DESIGNED — NOT AUTHORIZED`

Implementará por etapas esquemas tipados para recta, segmento, rayo, vector,
plano, circunferencia, cónica y curva espacial soportada sobre la base del piloto
de punto. Cada familia define datos mínimos por configuración, frames admisibles,
correspondencia, ecuaciones, garantías, degeneraciones y certificado dinámico;
el número de vistas nunca basta por sí solo.
Su única dependencia semántica de fase es el cierre autor-aprobado de G9A3 y el
contrato de primitivas. G9U1 es un cliente y no constituye gate de entrada.
Tampoco A1–A7 ni PRE-G9B-S1–S4/D1/P1 son dependencias duras de G9B: su precedencia
es exclusivamente el orden de ejecución seleccionado por el autor. Cada familia —recta, segmento,
rayo, vector, plano, circunferencia, cónica o curva espacial soportada— requerirá
su stage canónico individualmente aprobado. Tras el track pre-G9B, otra decisión
autoral seleccionará el primer slice. Su perímetro de verificación se fijará
entonces con los perfiles canónicos vigentes y el registro tipado; este roadmap
no inventa ahora una selección `PHASE`.

**Revisión de reanudación (R4 de GeoCeDG 1.2.3, 2026-12-02).** No cambia el estado:
`DESIGNED — NOT AUTHORIZED`. La dependencia G9A3 está satisfecha (`geocedg-g9a3-pass`, antecesora de
`main`); «el contrato de primitivas» está pendiente de identificar y, en su caso, aprobar (D-123-6).
El prompt `g9b-canonical-primitive-projections.prompt.md` es anterior a las autoridades vigentes y su
hash lo fija el verificador histórico de G9P; reconciliarlo es una tarea de gobierno con autorización
propia. Primera actuación razonable, sólo por encargo expreso del autor: el expediente documental E.5
`G9B-ENTRY-DOSSIER` del [plan A–E](../architecture/geocedg_1_2_3_program_plan_candidate.md), que
plantea D-123-6 como pregunta cerrada y no selecciona slice. Detalle en el
[registro R4](../validation/geocedg_1_2_3_r4_consolidation_record.md) §6.

### G9C - Objetos compuestos y frontera proyectiva

**Estado:** `DESIGNED — NOT AUTHORIZED`

**Hard dependency:** G9B cerrado con las familias y contratos que G9C consuma.

Cubrirá solo colecciones de puntos, curvas/arcos espaciales, aristas, bucles
orientados, caras, superficies soporte/regladas/desarrollables, objetos
poliédricos, incidencia, adyacencia, orientación, ownership de frontera y
componentes conexas necesarios para CeDG. No será un feature tree ni una copia
genérica de B-Rep CAD.

### Puerta global G9 y G9U2

El cierre global exige round-trip proyección–objeto–proyección, serialización y
migración estables, casos canónicos/dinámicos/degenerados, los tracks B/C y
U0/U0-R1/X1/U0-R2/U1 aprobados, evidencia operacional G9O1, counters y la
aceptación exigida por la arquitectura de verificación vigente, seguido de
aprobación autoral explícita. El riesgo
`G9-R4-PERIODIC-QUARANTINE-NATIVE-ROUNDTRIP` requiere resolución o disposición
autoral explícita antes de este cierre global, pero no es un ítem A1–A7 ni un
gate de entrada G9B. Solo entonces G9U2 podrá
implementar el workspace `CeDG Dihedral Procedures` y sus procedimientos
constructivos consumiendo sistemas/mapas/charnelas tipados; hasta ese momento
está `BLOCKED ON GLOBAL G9 APPROVAL`.
El cierre es una acción de revisión autor/verificador sin semántica nueva, no una
fase productiva ni un prompt de implementación independiente.

## G10 - DSL, estudios geométrico-funcionales, optimización y workbench

**Estado de planificación:** G10P `PASS — AUTHOR APPROVED —
PLANNING/CHARACTERIZATION ONLY`. G10A, G10B, G10C1, G10C2, G10U y G10R
permanecen `PROPOSED — NOT AUTHORIZED — NOT STARTED`. No existe todavía una
capacidad de producto G10.

La [caracterización G10P](../validation/g10p-study-optimization/g10p_study_optimization_roadmap_analysis.md)
se apoya en el cierre publicado G9A1 y en modelos canónicos suministrados,
propiedad del autor y autorizados para su inclusión y publicación. Se cerró
durante G9 porque solo cambia planificación. Cualquier
implementación G10A o posterior requiere antes `G9 PASS — AUTHOR APPROVED`,
G10P aprobado, especificaciones/ADR propios y un prompt canónico invocado de
forma separada. G10P deberá revalidar sus seams contra el G9 finalmente cerrado.

El modelo conceptual distingue variables de diseño `d`, variables de operación
`u` y escenarios `e`. La construcción autoritativa evalúa `G(d,u,e)` mediante
el DAG normal; el modelo funcional `F` añade supuestos declarados; y el solver
consume objetivos/restricciones sin reconstruir geometría. Validez geométrica,
factibilidad funcional, terminación del solver y garantía de optimalidad son
ejes independientes. Un candidato válido o una factibilidad muestreada no es
un óptimo global establecido.

### G10P - Caracterización de arquitectura de estudios y optimización

Fija taxonomía, corpus canónico, variables/dominios/unidades, supuestos,
objetivos, restricciones puntuales y de trayectoria, estados de resultado,
separación kernel/exterior, alternativas de evaluación aislada, persistencia,
benchmarks y artefactos normativos futuros. Es documentación no productiva y no
autoriza ninguna fase.

El cierre autoral aprueba como dirección de planificación el corpus y la
descomposición P/A/B/C1/C2/U/R; los ejes independientes de currentness fuente,
validez geométrica, factibilidad funcional, cobertura de dominio, terminación,
garantía de optimalidad y evidencia numérica; y el requisito de un token fuente
coherente. Los identificadores y la implementación de ese token quedan diferidos
a especificaciones futuras y a G10A tras el cierre global G9.

### G10A - Fundamento de evaluación determinista de estudios

Después de la puerta global G9, podrá implementar el mínimo servicio compartido
para evaluar candidatos en un contexto aislado y sin render, ligado a una
revisión coherente, con política explícita de scripts/eventos, límites,
cancelación, descarte/restauración y lectura tipada de validez/resultados. Una
aplicación seleccionada será una transacción explícita, multi-parámetro,
atómica, undoable y revalidada contra la revisión fuente. No habrá solver ni
DSL dentro del kernel.

### G10B - Modelo de estudio y DSL solver-neutral

Declarará referencias durables, variables continuas/discretas/categóricas,
intervalos de operación, escenarios, unidades, supuestos, cantidades
funcionales, objetivos y restricciones. La persistencia inicial será un
artefacto externo versionado que referencia IDs durables; introducir objetos de
estudio en XML `.ggb` exigiría evidencia y otra decisión explícita.

### G10C1 - Orquestación y solver mínimo robusto

Cubrirá análisis directo, sweeps, diseño inverso escalar, optimización escalar
acotada, enumeración discreta finita, combinación discreta-finita con un
continuo escalar, búsqueda del peor caso sobre un dominio operativo y
clasificación conservadora de garantía. Usará adapters a bibliotecas maduras y
mantendrá el contrato compartido independiente de cualquier solver.

### G10C2 - Optimización avanzada

Quedan detrás de otra puerta: optimización no lineal multidimensional,
multiobjetivo/Pareto, mixed-integer general, incertidumbre, diseño robusto,
sensibilidad, muestreo adaptativo y métodos certificados/globales cuando su
evidencia lo justifique. G10C2 no es requisito para un primer G10 útil. No se
añadirán optimizadores genéricos ni diferenciación automática al kernel por
conveniencia.

### G10U - Workbench de estudios

Será un cliente para configurar, ejecutar/cancelar, inspeccionar candidatos
inválidos y garantías, representar respuestas, comparar alternativas y pedir
la aplicación explícita de un resultado. No mantendrá geometría ni un grafo de
dependencias propio y el runtime no dependerá de un workspace concreto.

### G10R - Cierre de validación y rendimiento del estudio

Validará corpus, determinismo, equivalencia de reruns, ausencia de mutación del
documento vivo, coste/recomputaciones por evaluación, cero render, memoria,
cancelación, caché acotada e invalidación por revisión. Es distinto de G16, que
optimiza transversalmente la plataforma completa.

```text
G9A1 PASS --> G10P (planificación no productiva)

tracks G9 restantes --> G9 GLOBAL PASS
G9 GLOBAL PASS + G10P aprobado --> G10A --> G10B --> G10C1 --> G10U --> G10R
                                                    +--> G10C2 (puerta posterior separada)
```

El cierre mínimo G10 v1 requiere P/A/B/C1/U/R aprobados; G10C2 puede permanecer
posterior. Los estudios espaciales consumen certificados G9 para los tipos que
usen; la aplicación atómica consume el ciclo de vida G9A3; y los estudios
públicos sobre Locus V2 consumen G9U0. Ningún cliente GUI constituye autoridad
semántica ni gate inverso para el runtime.

## G11 - Capas y estados de vista

**Estado:** `PENDING — REVISED FUTURE SCOPE` (alcance futuro revisado por decisión autoral de `PRE-G9B-R7`, 2026-10-15); implementación no autorizada

Reconciliación de alcance (2026-10-15): el [informe de reconciliación de G11, G12 y G15](../architecture/pre_g9b_r6_plus_g11_g12_g15_roadmap_reconciliation.md) clasifica cada elemento de trabajo frente a las fases ya aprobadas para la revisión de `PRE-G9B-R7`; no cambia el alcance ni el estado de esta fase hasta una decisión autoral.

Revisión `PRE-G9B-R7` (2026-10-15): cortes acotados entregados y aprobados —dominio numérico de capas `0..99`, capa de trabajo de sesión, ocultación plana con persistencia documental del conjunto oculto, orden numérico y presentación en la barra de estado y en la Vista Algebraica (`PRE-G9B-R6-plus-A-1`, `A-2`), y correspondencia plana con DXF y omisión de las capas ocultas en las exportaciones de imagen, PDF, SVG y LaTeX (`B`, `C`)—. La capa numérica plana no es una jerarquía. La revisión de alcance propuesta y sus decisiones están en el [paquete de revisión de G11, G12 y G15](../architecture/pre_g9b_r7_g11_g12_g15_roadmap_review.md) §2, §6 y §9; el autor adoptó la revisión el 2026-10-15 ([registro de cierre de R7](../validation/pre_g9b_r7_closeout_record.md)) y el «Trabajo» y la «Salida» siguientes son el alcance futuro revisado. Deudas asignadas a G11: B-2, P-2 (`ENH-R6PLUS-WORKING-LAYER-DIRECT-ENTRY`), P-5, P-6 y P-8. Implementación no autorizada.

**Trabajo** (alcance futuro revisado, `DEC-R7-G2`; no elimina ningún requisito pendiente)

- jerarquía de capas (grupos, subcapas, nombre y orden explícitos) construida sobre la capa
  numérica plana `0..99` de `PRE-G9B-R6-plus-A-1/A-2`, que no es una jerarquía;
- roles de capa con la lista inicial de §14.1 y estilos por rol;
- bloqueo de selección y edición por capa (incluida `OBS-A1-NON-HIT-SELECTION`) y filtros
  por rol y por capa; la ordenación `Sort by Layer` y la ocultación plana no son filtros;
- visibilidad de capa por vista (Gráficos 1, Gráficos 2 y 3D) sobre el conjunto oculto
  documental único de `A-2`;
- estados de capa y de vista con nombre y guardables, con indicadores `print`/`export`/
  `construction`, que amplían la persistencia del conjunto oculto entregada por `A-2`;
- semántica de exportación jerárquica: proyección de la jerarquía a DXF, PDF/SVG y
  documentos heredados, partiendo de la correspondencia plana aprobada en `C`;
- propietarios asignados a G11: B-2, P-2 (`ENH-R6PLUS-WORKING-LAYER-DIRECT-ENTRY`), P-5,
  P-6 y P-8 (`DEC-R7-G8`).

**Salida**

- organización técnica comparable a herramientas de dibujo profesional;
- preservar la compatibilidad con la capa numérica de GeoGebra al introducir la jerarquía.

## G12 - Navegación, zoom y escalas extendidas

**Estado:** `PENDING — REVISED FUTURE SCOPE`; slice A7 `PASS — AUTHOR APPROVED`; resto de G12 no
autorizado

El slice acotado A7 de zoom centrado en cursor y teclas/configuración se agenda
antes de G9B por orden de ejecución autoral, sin mover su ownership fuera de G12,
sin convertirlo en dependencia semántica G9. Su
[diseño autor-aprobado](../architecture/post_g9u1_a7_navigation_design.md)
reutiliza el `ZoomWindow` G9U1 y el transform de vista heredado. El smoke del
candidato inicial `b249a62...` exigió preservar relación X/Y en ZoomWindow,
cancelación Escape, validación corregible sin cerrar el diálogo y dos acciones
configurables de zoom por factor; no reabrió el resto de G12.
El sucesor `ee0f6acd...` pasó la verificación automatizada, pero un segundo smoke
autoral encontró dos defectos acotados: ausencia de feedback inmediato de
validación y activación no operativa desde los controles reales de menú/toolbar.
El sucesor `ff45382...` corrigió y verificó esos dos puntos, pero el smoke repetido
halló la autocancelación tardía por pérdida de foco y el colapso del layout ante
mensajes largos. El candidato final `ed3f19a095ce661307dbd6d9a24e70f6569cc4cf`,
árbol `9b4385b7c7d7da4cf381068fd0c245d66be9a8c8`, conserva el contrato, elimina la dependencia
temporal, mantiene una herramienta interactiva persistente y estabiliza el layout
sin ampliar G12. Su PHASE final fue `ACCEPTED / COMPLETE` con 91 pruebas y cero
fallos, errores, omisiones o diagnósticos; el smoke interactivo final fue ejecutado
y aceptado por el autor. Esa evidencia separada cierra A7, no el resto de G12.

Reconciliación de alcance (2026-10-15): el [informe de reconciliación de G11, G12 y G15](../architecture/pre_g9b_r6_plus_g11_g12_g15_roadmap_reconciliation.md) clasifica cada elemento de trabajo frente a las fases ya aprobadas para la revisión de `PRE-G9B-R7`; no cambia el alcance ni el estado de esta fase hasta una decisión autoral.

Revisión `PRE-G9B-R7` (2026-10-15): cortes acotados entregados y aprobados —zoom centrado en cursor, `ZoomWindow` explícito y zoom por factor con teclas configurables en la vista Gráficos principal de Desktop (G9U1, `POST-G9U1-A7`, `POST-E2-P2-R1`); unidades de construcción y de presentación del documento (`PRE-G9B-R6-plus-D0`/`D1`); escala de dibujo de sesión y escala física de exportación para imagen, impresión y LaTeX, y trazos y marcadores físicos en PDF (`C`, `POST-E2-P1-R2`)—. Hoy la escala de dibujo y la escala física de impresión son un único valor de sesión. La revisión de alcance propuesta y sus decisiones están en el [paquete de revisión de G11, G12 y G15](../architecture/pre_g9b_r7_g11_g12_g15_roadmap_review.md) §3, §6 y §9; el autor adoptó la revisión el 2026-10-15 ([registro de cierre de R7](../validation/pre_g9b_r7_closeout_record.md)); lo ya entregado no se reimplementa y el «Trabajo» y la «Salida» siguientes son el alcance futuro revisado. Deuda asignada a G12: D-10 (ayuda de zoom físico). Implementación no autorizada.

**Trabajo** (alcance futuro revisado, `DEC-R7-G2`; no elimina ningún requisito pendiente)

- cerrado solo para la vista Gráficos principal de Desktop por `POST-G9U1-A7` y
  `POST-E2-P2-R1` (`DEC-R7-G3`): zoom centrado en cursor, `ZoomWindow` explícito y zoom por
  factor con teclas configurables; queda su extensión a vistas 2D secundarias, cámara 3D y
  Web, fuera de esa afirmación de cierre;
- vistas nombradas que conserven centro y escala por vista, con su clase de persistencia
  por decidir, e historial de zoom (`ZoomPrevious`, `FitSelection`, `FitLayer`); `FitLayer`
  pertenece a G12 y consume la futura semántica de capas de G11 (`DEC-R7-G6`);
- navegación precisa por teclado;
- distinguir explícitamente unidades del modelo, transformaciones de vista, escala de
  dibujo, escala física de salida y la futura escala de viewport en espacio papel; el modelo
  de unidades y la escala física de salida ya son normativos (`unit-system.md`;
  `D0`/`D1`/`C`) y hoy un único `drawingScale` de sesión sirve de escala de dibujo y de
  salida; la independencia entre escala de dibujo, escala física de impresión y escala de
  viewport requiere un contrato futuro aprobado (`DEC-R7-G4`) y esta revisión no crea
  ninguna autoridad de escala nueva;
- completar en el lado de la vista esa separación, incluida la ayuda de zoom físico (D-10);
- batería sistemática de escalas extremas que demuestre la invariancia de métricas,
  intersecciones y certificados, con perfiles de escala extendidos que se definirán en el
  diseño de la puerta y no se eliminan (`DEC-R7-G7`);
- el texto obsoleto de A7 y de escalas de impresión en `cedg-workspaces.md` queda para una
  enmienda normativa separada (`DEC-R7-G9`).

**Salida**

- navegación precisa y reproducible;
- las magnitudes geométricas del modelo no dependen de zoom, DPI, cámara ni transformaciones
  de presentación de viewport; la independencia de textos y estilos fuera del PDF físico
  queda contratada.

## G13 - Visibilidad geométrica en proyecciones

**Estado:** `PENDING`

**Trabajo**

- partición visible/oculta/silueta;
- poliedros y primitivas primero;
- transición dinámica y estilos;
- ampliación posterior a curvas y superficies generales.

**Salida**

- representación de visibilidad derivada de la geometría espacial y de la dirección de proyección;
- no se confunde con ocultación por capa.

## G14 - Puente a la vista 3D

**Estado:** `PENDING`

**Trabajo**

- adaptador desde `SpatialObject3D`;
- cobertura incremental de tipos;
- reproyección diagnóstica;
- política de solo lectura inicial.

**Salida**

- el sistema CeDG se visualiza en la vista 3D existente sin crear una segunda verdad geométrica.

## G15 - Hojas, PDF y formatos gráficos

**Estado:** `PENDING — REVISED FUTURE SCOPE` (alcance futuro revisado por decisión autoral de `PRE-G9B-R7`, 2026-10-15); implementación no autorizada

Reconciliación de alcance (2026-10-15): el [informe de reconciliación de G11, G12 y G15](../architecture/pre_g9b_r6_plus_g11_g12_g15_roadmap_reconciliation.md) clasifica cada elemento de trabajo frente a las fases ya aprobadas para la revisión de `PRE-G9B-R7`; no cambia el alcance ni el estado de esta fase hasta una decisión autoral. `ENH-B-MANUAL-EXPORT-AREA-DRAG` sigue `OPEN — ENHANCEMENT — NOT IMPLEMENTED — OWNER G15` (gesto interactivo de selección rectangular que actualiza el `ExportArea(MANUAL)` existente junto al editor numérico, sin segunda autoridad de área de exportación; implementación no autorizada).

Revisión `PRE-G9B-R7` (2026-10-15): cortes acotados entregados y aprobados —autoridad única de sesión `ExportArea` (`PRE-G9B-R6-plus-B`, `E3`); exportación gráfica física y PDF, SVG, PNG y EMF del área exacta, con página PDF de tamaño exacto donde se admite (`B`, `C`); trazos y marcadores físicos en PDF (`POST-E2-P1-R2`); fuentes Type 1 incrustadas (`F4-D`); borde ISO A `IsoABorder` en espacio modelo (`E3`/`E3-R1`); pruebas dimensionales de exportación existentes—. `IsoABorder != DrawingSheet`: el borde ISO A es una construcción de espacio modelo, no una hoja de espacio papel. Quedan `DrawingSheet` y las colecciones de hojas, los viewports de espacio papel, los cajetines, la publicación de hoja, el contrato de tamaño físico del texto (`TD-PDF-1`), las observaciones PDF/FreeHEP pendientes y las pruebas dimensionales de hoja. La revisión de alcance propuesta y sus decisiones están en el [paquete de revisión de G11, G12 y G15](../architecture/pre_g9b_r7_g11_g12_g15_roadmap_review.md) §4, §6 y §9; el autor adoptó la revisión el 2026-10-15 ([registro de cierre de R7](../validation/pre_g9b_r7_closeout_record.md)) y el «Trabajo» y la «Salida» siguientes son el alcance futuro revisado. Deudas asignadas a G15: P-3 (`ENH-B-MANUAL-EXPORT-AREA-DRAG`) y D-8 (`TD-PDF-1`). Implementación no autorizada.

**Trabajo** (alcance futuro revisado, `DEC-R7-G2`; no elimina ningún requisito pendiente)

- `DrawingSheet` en espacio papel con marco y cajetín como servicio de documento, y
  colecciones de hojas (sheet sets, cuyo contrato se definirá en el diseño y no se
  eliminan, `DEC-R7-G7`); `IsoABorder` (`E3`) es una anotación de espacio modelo y no se
  amplía a hoja: `IsoABorder != DrawingSheet`;
- viewports de espacio papel con escala física propia sobre la autoridad única `ExportArea`
  (`B`/`E3`) y la escala física de `C`;
- `ENH-B-MANUAL-EXPORT-AREA-DRAG` (`OPEN — ENHANCEMENT — NOT IMPLEMENTED — OWNER G15`): un
  botón o control explícito del diálogo existente de coordenadas del área de exportación
  inicia un gesto rectangular con el puntero que actualiza la misma autoridad
  `ExportArea(MANUAL)`; los campos numéricos siguen disponibles y editables; no se introduce
  una segunda autoridad de área de exportación;
- persistencia documental de hoja y de la presentación de exportación (área, enlace ISO y
  escala): decisión normativa futura del diseño de G15 con su ADR (`DEC-R7-G5`); la
  semántica de sesión actual no cambia;
- publicación de hoja (PDF de tamaño exacto, SVG y PNG de alta resolución con tamaño
  físico) reutilizando la página exacta, los anchos físicos y las fuentes incrustadas ya
  entregados, y resolviendo `TD-PDF-1` tras su diseño de contrato y las observaciones
  PDF/FreeHEP retenidas;
- pruebas dimensionales de hoja, ampliando las existentes de `B`, `C`, `E3`, `E3-R1` y
  `POST-E2-P1-R2`;
- propietarios asignados a G15: P-3, D-8, O-4, O-10, O-22, O-25 y el seguimiento de L-7
  (`DEC-R7-G8`, `DEC-R7-D5`).

**Salida**

- publicación reproducible desde el documento —no solo desde el estado de sesión— que
  respeta marco, tamaño físico, escala y capas.

## G16 - Rendimiento y escalabilidad

**Estado:** `PENDING`

**Trabajo**

- perfiles reproducibles sobre benchmarks acumulados;
- selección de cuellos de botella;
- invalidación incremental, cachés, índices y reducción de asignaciones donde proceda;
- presupuestos de rendimiento convertidos en gates.

**Salida**

- mejoras cuantificadas frente a G0;
- ausencia de regresiones geométricas;
- decisiones Java/C++ o paralelismo sustentadas por evidencia, no por intuición.

G16 conserva el rendimiento global y no absorbe el contrato G10R de evaluación
de candidatos ni la optimización matemática de diseños.

---

## Apéndice A. Historical bootstrap record (G0)

> **Registro histórico, superseded y no operativo.** Esta sección conserva las
> instrucciones que originaron G0 para explicar la evolución del proyecto; no
> debe ejecutarse como onboarding actual. La línea base finalmente adoptada es
> GeoGebra 5.4.928.0, commit
> `9b93256b7df401ff056c37b502d82df4d72b1522`, y las rutas/comandos históricos
> que siguen en este apéndice pueden estar obsoletos. Para clonar, preparar y
> ejecutar el repositorio se deben usar [README.md](../../README.md), la
> [guía de usuario](../user/geocedg_user_guide.md) y
> `tools/bootstrap/bootstrap-windows.ps1`.

### 16.1 Repositorio remoto

1. Crear un **fork de `geogebra/geogebra`** en GitHub.
2. Renombrar el fork a `GeoCeDG`.
3. No crear inicialmente un repositorio vacío con una copia de archivos, porque se perdería trazabilidad de commits y facilitaría errores de licencia.
4. Mantener el fork privado durante la fase de inventario de recursos si se desea, pero conservar siempre los avisos de licencia.

### 16.2 Carpeta local recomendada

En coherencia con el resto de proyectos:

```text
C:\DESARROLLOYDATOS\Areas\ProyectosNoFinanciados\GeoCeDG
```

### 16.3 Clonado y remotos

```powershell
Set-Location C:\DESARROLLOYDATOS\Areas\ProyectosNoFinanciados

git clone https://github.com/<CUENTA>/GeoCeDG.git
Set-Location .\GeoCeDG

git remote -v
git remote add upstream https://github.com/geogebra/geogebra.git
git fetch --all --tags --prune
git remote -v
```

Si el fork ya incluye `upstream`, no repetir el alta.

### 16.4 Congelar línea base

```powershell
New-Item -ItemType Directory -Force .\docs\upstream | Out-Null

$baseline = git rev-parse HEAD
$baseline | Set-Content -Encoding utf8 .\docs\upstream\BASELINE_COMMIT.txt

git tag -a geogebra-baseline-2026-08-09 `
  -m "GeoCeDG baseline from current GeoGebra source: $baseline"

git push origin geogebra-baseline-2026-08-09
```

El agente completará `UPSTREAM.md` con fecha, rama, SHA, toolchain y estado del build.

### 16.5 Comprobar toolchain y Gradle

```powershell
java --version
.\gradlew.bat --version
.\gradlew.bat projects
.\gradlew.bat :desktop:tasks --all
```

El commit actual inspeccionado solicita Java 25 para el `run` desktop. Si Gradle no aprovisiona automáticamente el toolchain, instalar un JDK 25 compatible y repetir.

### 16.6 Primera compilación

```powershell
.\gradlew.bat :desktop:run
```

Después de comprobar visualmente el arranque, ejecutar las pruebas que el mapa de tareas confirme. Como primera hipótesis:

```powershell
.\gradlew.bat :desktop:test
```

No añadir GeoCeDG hasta que la línea base arranque y las pruebas seleccionadas pasen.

### 16.7 Añadir los documentos iniciales

Copiar:

- `AGENTS.md` a la raíz;
- `FIRST_AGENT_TASK.md` a la raíz;
- este roadmap a `docs/roadmap/geocedg_roadmap.md`;
- `SPATIAL_PROJECTION_SEMANTICS_PROPOSAL.md` a `docs/architecture/proposed_spatial_projection_semantics.md`.

El último documento es una propuesta no normativa: G9 deberá convertirla, tras inspeccionar el código real, en especificaciones y ADR aprobadas.

Después:

```powershell
git switch -c bootstrap/geocedg-baseline
git add AGENTS.md FIRST_AGENT_TASK.md `
  docs/roadmap/geocedg_roadmap.md `
  docs/architecture/proposed_spatial_projection_semantics.md
git commit -m "docs: define GeoCeDG bootstrap architecture and agent policy"
git push -u origin bootstrap/geocedg-baseline
```

Abrir una pull request hacia `integration` o, si aún no existe, hacia `main` exclusivamente para estos documentos.

### 16.8 No hacer todavía

- no renombrar paquetes Java;
- no borrar módulos web;
- no sustituir masivamente la marca;
- no importar herramientas CeDG;
- no modificar `Locus`;
- no implementar todavía la asociación 3D–proyecciones;
- no crear objetos espaciales a partir de etiquetas o coincidencias visuales;
- no crear el instalador;
- no añadir DXF;
- no aplicar formateo global;
- no sincronizar a mano archivos sueltos desde otra copia de GeoGebra.

La primera tarea del agente es solo caracterización y scaffold.

---

## 17. Estrategia de ramas vigente

```text
main                         fases cerradas y promovidas
feature/gN-<capacidad>       implementación aislada de una fase
planning/gN-<capacidad>      planificación previa explícita
research/<capacidad>         experimentos no promovidos
sync/geogebra-YYYYMMDD       sincronización upstream aislada
```

La sincronización upstream se hará en rama específica desde el estado de
integración aprobado que corresponda y terminará en revisión antes de alcanzar
`main`. No se prescribe aquí una rama `integration` permanente:

```powershell
git fetch upstream --tags --prune
git switch -c sync/geogebra-2026MMDD main
git merge --no-ff upstream/main
.\tools\agent\verify.ps1
```

Resolver, validar y abrir PR. No mezclar una sincronización upstream con una función nueva.

---

## Apéndice B. Historical G0 decision package

> Esta lista fue la entrada de G0 y está completada. Sus resultados se conservan
> en el [informe de baseline](../validation/baseline_report.md) y documentos
> enlazados; no constituye trabajo pendiente.

1. SHA y build reproducible.
2. Mapa Gradle real.
3. Punto exacto de creación del launcher GeoCeDG.
4. Mecanismo exacto de selección de `AppConfig`.
5. Origen de la perspectiva y toolbar.
6. Inventario de recursos no EUPL.
7. Clases exactas implicadas en Locus e Intersect.
8. Contrato de serialización actual de Locus.
9. Clases y módulos de objetos 3D, sistemas de coordenadas y vistas 2D/3D.
10. Mecanismos existentes de proyección, reproyección y enlace entre `GeoElement` 2D/3D.
11. Contratos actuales de capa, estilo, visibilidad, impresión y exportación.
12. Puntos de instrumentación y benchmark del kernel y render.
13. Estrategia de módulo para `jpackage`.
14. Primer `verify-baseline.ps1`.
15. Estructura de directorios mínima, sin duplicar upstream.
16. Riesgos y decisiones pendientes.

Ese informe permitió ajustar el roadmap al commit real antes de empezar la implementación.

---

## Apéndice C. Valores de las filas de cabecera hasta la versión 5.115

En la versión 5.116 (R4 de GeoCeDG 1.2.3, 2026-12-02) las filas «Estado actual», «Última fase cerrada»,
«Última fase ejecutada» y «Siguiente puerta» de la cabecera se redujeron a su valor vigente. Su texto
completo hasta la versión 5.115, con la historia «Anterior:» que acumulaban, se conserva aquí sin cambios,
como párrafo. Es historia: cada frase conserva el estado de su fecha y no describe el estado vigente.

### C.1 «Estado actual»

G7 y G8 `PASS`; G9P-R1, G9P, G9O1, G9A1–G9A3, el track G9A, G9U0 y sus refinamientos R1–R6, G9X1, G9S1, G9S1-R1, G9U1 y POST-G9U1-A6, A1, A2, A3, A3-FRONTEND, A5 y A7 `PASS — AUTHOR APPROVED`. POST-G9U1-A4 tiene investigación/diseño completos y `AUTHOR APPROVED`; P3-R1 es su refinamiento autor-aprobado. El track post-G9U1 está `COMPLETE — AUTHOR APPROVED`. La extensión pre-G9B está `DESIGN — AUTHOR APPROVED`; `PRE-G9B-S1`, R1, R2, `PRE-G9B-S2`, `PRE-G9B-S3`, `PRE-G9B-S4`, S4-R1, S4-R2 y `PRE-G9B-D1` están `PASS — AUTHOR APPROVED`. D1 aprueba deployability para la composición exacta PROFILE NC: 39/39 JAR externos aplicables y 46/46 fonts trazados, con PACKAGING/STATIC aceptados y revisión profesional completada. PROFILE COMMERCIAL permanece `PENDING EXTERNAL TERMS / NOT AUTHORIZED`. La solicitud OEPM denominativa `GeoCeDG` M4403138 está presentada y pendiente de registro; no existe evidencia de solicitud figurativa. `selfApproved=false`. `PRE-G9B-P0` está `PASS — AUTHOR APPROVED`: añade los tres temas de presentación cerrados (`Original` histórico y por defecto, `Scientific Paper` y `Cool Geometry`), consolida Preferences en `Layout & Presentation` con los `presentation sizes` trasladados desde `Advanced`, y fija la versión canónica visible en `1.0.0`. El package por defecto sigue `INTERNAL` (`internal-evaluation`) y ninguna versión equivale por sí sola a una release pública. `PRE-G9B-P1` está `PASS — AUTHOR APPROVED` con smoke autoral **PASS** sobre el candidato `cac345ae2ba29bb983613f7fb66461b4d063c87b`, tree `71153c3b95b974225c16e52fd177501ec7537663`: promueve LocusV2/SplineV2 y el DXF extendido G9X1 a comportamiento normal GeoCeDG de forma independiente, conserva `--enableLocusV2` como override, generaliza el packaging en perfiles `INTERNAL`/`NC`/`COMMERCIAL` con COMMERCIAL fail-closed, y deja PROFILE NC técnicamente empaquetable. No cambia la versión `1.0.0`, no publica binarios, no crea tag ni release y no autoriza distribución comercial. Una continuación correctiva acotada de P1 reconcilió después el wording de distribución: `LICENSE`, `NOTICE.md`, `THIRD_PARTY.md`, `LICENSES/README.md` y `LICENSES/manifest.json` pasan a ser profile-neutrales y delegan la condición de distribución en el notice del perfil, la evidencia D1 fechada se conserva verbatim, `legal_bundle.public_profile` deja de declarar `PROFILE NC` en builds INTERNAL, y la guía de usuario se auditó contra los defaults promovidos (incluyendo `G9X1 exact DXF SPLINE = NOT IMPLEMENTED` y la representación `LWPOLYLINE` aproximada de SplineV2). El cierre registra cuatro deudas abiertas no bloqueantes —`TD-P1-SEMANTIC-LENGTH-INTERSECTION`, `TD-P1-PACKAGING-SUMMARY`, `TD-VERIFY-RECEIPT-RECOVERY` y `TD-G9X1-HISTORICAL-PIN`— y no autoriza ninguna implementación productiva nueva; `PRE-G9B-R1` cerró después `TD-P1-PACKAGING-SUMMARY`, `TD-VERIFY-RECEIPT-RECOVERY` y `TD-G9X1-HISTORICAL-PIN`, y `PRE-G9B-R2` cerró `TD-P1-SEMANTIC-LENGTH-INTERSECTION`. En el track `PRE-G9B-R`, `R0`, `R1-R1`, `R2`, `R2-E0/E1` y `R3` están `PASS — AUTHOR APPROVED` y `R1` está `AUTHOR APPROVED FOR PROMOTION — RETAINED PRE-EXISTING BASELINE DEFECT`; `R3-C1` y `R3-C1-U1` están `PASS — AUTHOR APPROVED`; `R3-X1` está `PASS — AUTHOR APPROVED` (candidato `8ab7dddc726c044b6e019e007bca5af938e834d1` más su reconciliación `a624e4ad21d1b073c1153c55ae01c46cb491728a` por `GOV-R`, sin nueva campaña pesada) y `GOV-R` está `PASS — AUTHOR APPROVED`. G9B/G9C permanecen diseñadas y no autorizadas; G9U2 sigue bloqueada por la aprobación global G9; G10P es solo planificación aprobada y ninguna implementación productiva G10 está autorizada. El riesgo `G9-R4-PERIODIC-QUARANTINE-NATIVE-ROUNDTRIP` quedó `RESOLVED` por decisión autoral explícita en el cierre de `PRE-G9B-R1-R1` ([registro de cierre](../validation/pre_g9b_r1_r1_closeout_record.md)). El mini-track `PRE-G9B-R6-plus` y su fase final `PRE-G9B-R6-plus-G` están `PASS — AUTHOR APPROVED` (2026-10-15, candidato G-R1 `da1a0952`, versión `1.1.0` / `2026-10-15`; [registro de cierre](../validation/pre_g9b_r6_plus_g_closeout_record.md)), publicados el 2026-10-15 como `main` `b9bdb1e1`; `PRE-G9B-R7` está `PASS — AUTHOR APPROVED` (decisión autoral de 2026-10-15 sobre el candidato `0120cc40`, `AUTHOR SMOKE = PASS`, `FINAL` `ACCEPTED / COMPLETE` 41/41 con recibo canónico autenticado; [registro de cierre](../validation/pre_g9b_r7_closeout_record.md)), publicado el 2026-10-15 por avance rápido sin forzar `b9bdb1e1` → `372da89f` con la etiqueta anotada `geocedg-pre-g9b-r7-pass` (versión `1.1.0`); la corrección operativa del puente del libro (diseño D1–D9 aprobado por el autor) se publicó sin etiqueta como `main` `48a0775e` el 2026-10-16; el track `PRE-G9B-CU` está **CLOSED — AUTHOR APPROVED WITH EXPLICIT FINAL VERIFICATION EXCEPTION** (2026-11-11, [registro de cierre](../validation/pre_g9b_cu10_closeout_record.md)). Su marco de planificación se aprobó con enmiendas el 2026-10-19, `PRE-G9B-CU0` y `PRE-G9B-CU1` `PASS — AUTHOR APPROVED` (decisiones autorales de 2026-10-20, [registro de cierre de `CU0`](../validation/pre_g9b_cu0_closeout_record.md), [registro de cierre de `CU1`](../validation/pre_g9b_cu1_closeout_record.md)), `PRE-G9B-CU2` `PASS — AUTHOR APPROVED` (decisión autoral de 2026-10-24, con la comprobación manual del autor, [registro de cierre de `CU2`](../validation/pre_g9b_cu2_closeout_record.md)) sobre el candidato `6ff1ddf7`, integrado en `main` con su cierre; `CU3` `PASS — AUTHOR APPROVED` (2026-10-28; [registro global](../validation/pre_g9b_cu3_global_closeout_record.md)), `CU7-D` aprobado (2026-10-29), `M08-S-R2` aprobado (2026-11-02) y cierre reducido `CU7-R5` aprobado e integrado, según la disposición vigente ([plan consolidado](../architecture/pre_g9b_cu_corrective_usability_plan.md)); G11, G12 y G15 están `PENDING — REVISED FUTURE SCOPE`; `TD-R3-CONSTRUCTION-PROTOCOL-MINIMAL-REORDER` queda `OPEN — CORRECTION DEFERRED`. Locus V2 conserva madurez `experimental` y está activada por defecto solo en GeoCeDG desde P1; la semántica espacial sigue experimental y desactivada por defecto. La línea PRE-G9B-MAINT (hasta DXF-BATCH y D-CHK) está cerrada por el autor y publicada en `main` `b834585f`; su estado consolidado para 1.2.3 está en el [registro 1.2.3-P0](../validation/geocedg_1_2_3_consolidated_status_record.md)

### C.2 «Última fase cerrada»

PRE-G9B-MAINT-A-DXF-BATCH, «DXF-BATCH — CLOSED: DOCUMENTARY CLOSEOUT COMPLETED UNDER THE AUTHOR'S AUTHORIZATION OF 2026-12-01», con la corrección D-CHK, publicado en `main` `b834585f` el 2026-12-01. [Registro de cierre](../validation/pre_g9b_maint_a_dxf_batch_closeout_record.md) y [registro D-CHK](../validation/pre_g9b_maint_a_dxf_batch_dchk_corrective_record.md). Anterior: PRE-G9B-MAINT INTEROP + INTEROP-UX-R1 **PASS — AUTHOR APPROVED** (2026-11-29), publicado en `main` `a59f1faf`. [Informe de cierre conjunto](../validation/pre_g9b_maint_interop_joint_closeout_report.md). Anterior: decisiones autorales de la línea PRE-G9B-MAINT previas a INTEROP, publicadas en `main`: primera ola (N1, A-N1 y U2-R1; 2026-11-24), segunda ola (B5a, A-DXF0 con R1 y A2; 2026-11-25) y contratos A-N2 (2026-11-26). [Primera ola](../validation/pre_g9b_maint_first_wave_integration_record.md), [segunda ola](../validation/pre_g9b_maint_second_wave_integration_record.md) y [cierre A-N2](../validation/pre_g9b_maint_a_n2_closeout_record.md). Anterior: PRE-G9B-CU10 **PASS — AUTHOR APPROVED WITH EXPLICIT FINAL VERIFICATION EXCEPTION** (2026-11-11). [Registro de cierre](../validation/pre_g9b_cu10_closeout_record.md). Anterior: PRE-G9B-CU9 **PASS — AUTHOR APPROVED** (2026-11-11), incluidos R1 y R2 sobre `f5356cb1`. [Registro de cierre y traspaso](../validation/pre_g9b_cu9_closeout_record.md). Anterior: PRE-G9B-CU8-I **PASS — AUTHOR APPROVED** (2026-11-10), con R1 y R2 y smoke manual satisfactorio en `5b4f7f712`. [Registro de cierre](../validation/pre_g9b_cu8_i_closeout_record.md). Anterior: Cierre conjunto del 2026-11-09 sobre `547fdee503f837218db06991c6c17be366c10578`, árbol `a22d1fe136fdbcc6dd953527394751c30935a082`, con smoke manual confirmado por el autor. CU5 **PASS — AUTHOR APPROVED** y CU6 **PASS — AUTHOR APPROVED WITH EXPLICIT LIMITATION**. [Cierre conjunto](../validation/pre_g9b_cu5_cu6_closeout_record.md). Anterior: `PRE-G9B-CU4` — `PASS — AUTHOR APPROVED` (2026-11-07) sobre `ba4d16018cf683750a20619d9d59c84428bcbef7`, árbol `6dc9ae9ecdd4dc05f3fb0a5fb23d3320d06ea477`, y su cierre documental controlado. Smoke manual confirmado por el autor. B2 adoptada en su clase certificada. `OBS-CU4-ANGLE-PREFERENCES-REFRESH` queda diferida, abierta y no bloqueante, con fase por determinar. La decisión autoriza publicación por avance rápido exacto bajo las reglas del remoto. [Registro de cierre](../validation/pre_g9b_cu4_closeout_record.md). Anterior: `PRE-G9B-CU3` — `PASS — AUTHOR APPROVED` por la decisión autoral «Autorización autoral condicionada de cierre global» de 2026-10-28 ([registro global](../validation/pre_g9b_cu3_global_closeout_record.md)). Producto `2d13ad4c9b61d6f443b691b8214a8b2361ad0451`, árbol `64dca8e5138050c0e1c5fc6b659dd33ffa430728`; descendientes documentales `0e93ff5d`, `ba246ffc`, `8f5c4f45`, `fa7896f3` y cierre `c75622e5c4cfb6c2d6ad9a05cd5ebe09fedb7bbb` (árbol `ed847a2881aedc6d8d02737003a58c7fe145f136`). CU0–CU3 aprobados; sin certificación universal de tangencias. La autorización de 2026-10-28 permite publicar solo la rama de revisión mediante avance rápido; no permite modificar `main`, crear etiquetas ni releases. Anterior: `PRE-G9B-CU2` — `PASS — AUTHOR APPROVED` (instrucción autoral «PRE-G9B-CU2 — Aprobación autoral, cierre e integración» de 2026-10-24; comprobación manual del autor `PASS`, confirmada expresamente; candidato técnico aprobado `6ff1ddf743bb3ee44a4e9a47f7dc238f30d642cb`, árbol `3dfcc575c45ec9ec660199d86d166d89e32851c9`, con su descendiente documental de verificación `098ec04f7ac72b691a989796637b3ff681e6e3de`, árbol `a1012756d8e1ffa9bd5b74475c5fe10dc60a94f5`, sobre la base autorizada `070af6f9`; clase `INTEGRATED_PHASE`: `STATIC` `verification-b60eca30025f4379b08eafffe518f309`, `INFRA_UNIT` `verification-3d7571b1f9e440d4adc69246bdc05bdc`, `PHASE -Phase PRE-G9B-CU2` `verification-6d0dc9163e5642889799b50f8927ad11`, `PHASE -Phase PRE-G9B-CU1` `verification-e6d45e0ae7b24affbfb14d5477ca9a87`, `PHASE -Phase PRE-G9B-CU0` `verification-e7b66154af944b39aacdac9bda39cbd4` e `INTEGRATION` `verification-a4b0007148a1467ba119058870f024cb`, todas `ACCEPTED / COMPLETE` a la primera; sin `FINAL` ni recibo, que la clase no exige; limitaciones aceptadas y trabajo futuro sin autorizar en el [registro de cierre de `CU2`](../validation/pre_g9b_cu2_closeout_record.md); integración en `main` por avance rápido exacto del commit de cierre, sin etiquetas, releases ni paquetes; `geocedg_book` sin cambios). Anterior: `PRE-G9B-CU1` — `PASS — AUTHOR APPROVED` (instrucción autoral «GeoCeDG — PRE-G9B-CU. CU1 Final Author Approval, Documentary Closeout and CU2 Preparation Authorization» de 2026-10-20; smoke autoral `PASS` declarado en la instrucción; candidato técnico correctivo aprobado `143f5d3793fc645b7c79503d7717997716637be2`, árbol `4de3cd7150fe0ec12607c1ab2a9697134f9de453`, con su descendiente documental de verificación `2fe8ed198e1861a5b0e4558e8088fe20901249e4`, árbol `c9df612e0d55d310a964a397ce0108d63abaf135`, sobre la base autorizada `e66ae4c0`; clase `INTEGRATED_PHASE`: `STATIC` `verification-842a984fd13745b2a401396b55e42a7d`, `INFRA_UNIT` `verification-1bc73db300fe4fd0ba85054d79561554`, `PHASE -Phase PRE-G9B-CU1` `verification-9acf4bcb65254f0389e197dff95cc178`, `PHASE -Phase PRE-G9B-CU0` `verification-53c51a5f709b4d6393706b9721c8b022` e `INTEGRATION` `verification-22c2ccd338434539baa10311565a0d47` 19/19, todas `ACCEPTED / COMPLETE` y autenticadas; `FINAL` y recibo no exigidos por la clase; las dos ejecuciones rechazadas de `INTEGRATION` del candidato anterior `8ee19667` son evidencia histórica; B10.1, H03, H04, H10, H11 y H12 corregidas dentro del contrato de `CU1`; decisiones D-CU1-R1 (aprobada), R2 (§25.12 adoptado), R3 (limitación de traslación aceptada y registrada como deuda), R4 (presupuesto de 16 384 cajas), R5 (rama de revisión publicada) y R6 (corrección de la prueba ISO A); limitaciones registradas con propietario; rama de revisión `phase/pre-g9b-cu1-implementation`; `main` sin cambios; [registro de cierre](../validation/pre_g9b_cu1_closeout_record.md)). Anterior: `PRE-G9B-CU0` — `PASS — AUTHOR APPROVED` (instrucción autoral «GeoCeDG — PRE-G9B-CU0. Aprobación autoral, cierre y autorización de preparación de CU1» de 2026-10-20; sin smoke autoral del producto: `CU0` no introdujo cambios productivos y la revisión se basó en sus entregables y evidencias técnicas; candidato técnico aprobado `636a0070b6f4e32a8f270c25cfa70d9bd3b284b7`, árbol `8fac2cae5c799fe7da215641c2a94ae95044a84d`, con su descendiente documental de verificación `d684e74050988a3051a1692bfcf0651440b1567a`, árbol `6c59bdbfbee7a9dbba1b4d0a0f45e290d500c811`, sobre la base histórica `48a0775e`; clase `INTEGRATED_PHASE`: `STATIC` `verification-3ebfbcdd2be443da830df7036e1f1d84`, `INFRA_UNIT` `verification-0ee52198f76e4633b2405ee4dfb9bb50`, `PHASE -Phase PRE-G9B-CU0` `verification-2567deb5439140978837d7be1b9d6f46` e `INTEGRATION` `verification-439437f91e4a4d358e0825c5ad1880c9` 19/19, todas `ACCEPTED / COMPLETE` y autenticadas; `FINAL` y recibo no exigidos por la clase; decisiones C1-0 a C1-4 aprobadas, C1-2 con la condición de revisar la política métrica A1.2 (aliasing H10) antes de implementar; los diseños candidatos de `CU0` no son normativos; observaciones registradas para `CU3` (existencia de tangencias) y `CU6` (identidad de la selección en diálogos); rama de revisión publicada `phase/pre-g9b-cu0-candidate`; `main` sin cambios; [registro de cierre](../validation/pre_g9b_cu0_closeout_record.md)). Anterior: `PRE-G9B-R7` — `PASS — AUTHOR APPROVED` (instrucción autoral «GeoCeDG — PRE-G9B-R7 FINAL AUTHOR APPROVAL, DECISION ADOPTION AND DOCUMENTARY CLOSEOUT» de 2026-10-15; `AUTHOR SMOKE = PASS`; candidato técnico aprobado `0120cc40c4c49bc159e930dc42d1fe252467c7bf`, árbol `21d563cfc93cea67b0e202957074944f650461c5`, hijo directo de la base publicada `b9bdb1e1`, solo documental; clase `GLOBAL_IMPACT`: `STATIC` `verification-32aafdd48c0e46fbb9b286d75b128baf`, `PHASE -Phase PRE-G9B-R5-A` `verification-67334c3e1a3e40aea8b07a0c60d5a6d6`, `PHASE -Phase PRE-G9B-R6` `verification-20a2060f53184486a6766cf0cee5f61b` y `FINAL` `verification-58826f64bff64fbd991d20df1e480174` 41/41, todas `ACCEPTED / COMPLETE`, recibo `bbef47fa023918cab3684ec164a4814112dd6a01f2d90982cbcc9403fc2af8e4` con identidad confirmada; decisiones `DEC-R7-D1`–`D6` y `DEC-R7-G1`–`G9` adoptadas; toda deuda con disposición terminal o propietario responsable; publicación no autorizada; [registro de cierre](../validation/pre_g9b_r7_closeout_record.md)). Anterior: PRE-G9B-R6-plus-G y cierre global del mini-track `PRE-G9B-R6-plus` — `PASS — AUTHOR APPROVED — PUBLISHED` (decisión autoral de 2026-10-15 sobre el candidato técnico G-R1 `da1a09528a6f97254734400b12256e8fb20a6216`; cierre documental `b9bdb1e119fcc6d8f5bcdf3e1dea43c1a9a64513`, árbol `3aef929b0b5939854d9ccd736a919b496172a30e`, publicado el 2026-10-15 por avance rápido directo sin forzar `ceb5a7e9` → `b9bdb1e1` (11 commits; auditoría posterior PASS, registrada fuera del árbol versionado); el [registro de cierre](../validation/pre_g9b_r6_plus_g_closeout_record.md) conserva su texto anterior a la publicación). Anterior: PRE-G9B-R6-plus-F4 (agregado) — `COMPLETE — AUTHOR APPROVED` (cierre documental agregado autorizado el 2026-10-14, sin implementación adicional: F4-A y F4-D `PASS — AUTHOR APPROVED — PUBLISHED`, F4-B cerrada solo para AutoCAD 2026, F4-C aplazada como `TD-PDF-1`; `OBS-F4P-FREEHEP-XREF-SIZE` abierta; [registro del cierre agregado](../validation/pre_g9b_r6_plus_f4_aggregate_closeout_record.md)); publicación del cierre agregado pendiente de autorización separada en ese momento y completada después: el cierre agregado `19f8f206` y el paquete de preparación de G están en el `main` remoto publicado `abe12893b74f574c248117fbe873633a449e23e0` (verificado el 2026-10-14 por la reconciliación de decisiones autorales de G: `DQ-G-10 = PUBLICATION COMPLETED — EXACT BASE ESTABLISHED`); G no autorizada. Con ello: PRE-G9B-R6-plus-F4-A con su enmienda de alcance 01 — `PASS — AUTHOR APPROVED — PUBLISHED` (decisión autoral de 2026-10-14, `AUTHOR_SMOKE = PASS`; implementación aprobada `6baa66a584ceef1973c854fb63b00aa7070708b4`, árbol `bfc22c5dff6a1dcb7a371030c77f695a1a6b1925`: campo numérico de grosor a la derecha del deslizador del menú de estilo de línea de la barra de estilo GeoCeDG en Gráficos 1 y 2, desplegable ligero sin sombra limitado a ese control, arquitectura A1 sin cambios heredados; `BOUNDED_PHASE` aceptada con `PHASE` + `INFRA_UNIT` + `STATIC` sobre el candidato exacto; limitaciones aceptadas F4-A-L1 (campo desactivado si otra ventana de la aplicación cubre el desplegable), F4-A-L2 (un redibujado tras un tooltip visible) y F4-A-L3 (validado con Temurin 25.0.4 y FlatLaf 3.7); `OBS-POST-E2-R2-COMPACT-STYLEBAR-THICKNESS-INPUT` cerrada; [registro de cierre](../validation/pre_g9b_r6_plus_f4_a_author_closeout_record.md)); publicado el 2026-10-14 por avance rápido directo sin forzar `e968245e` → `07424dee6e5293c6259e84b97ca0ea3e6e5fc72f` (árbol `59d2e022a82f474fc2c2e63ada462800dc43ed81`; omisión de reglas de `main` por el administrador registrada; sin tag; auditoría posterior PASS). Anterior: PRE-G9B-R6-plus-F4-D con su enmienda de alcance 01 — `PASS — AUTHOR APPROVED — PUBLISHED` (decisión autoral de 2026-10-14, `AUTHOR_SMOKE = PASS`; implementación aprobada `6214d15a0bc986cf1d16f178c67fd76bf6e54bc2`, árbol `47b634b1885a9b5650af73369caa97a955bf22f2`: `AbstractCharTable.toName(char)` sin recursión y `0 hmoveto` inicial de desplazamiento nulo en `CharstringEncoder.move()`; `INTEGRATED_PHASE` aceptada con `PHASE` + `INTEGRATION` + `INFRA_UNIT` + `STATIC` sobre el candidato exacto; `TD-PDF-2` y `TD-PDF-3` cerradas; `OBS-F4P-FREEHEP-XREF-SIZE` abierta e independiente; [registro de cierre](../validation/pre_g9b_r6_plus_f4_d_author_closeout_record.md)); publicado el 2026-10-14 por avance rápido directo sin forzar `847bb20a` → `e968245ef329a86108df81a49cbdb05601cefe9e` (árbol `516f28dfe75dd1e35954f1e1e224dcf10edd4d2b`; implementación publicada `6214d15a0bc986cf1d16f178c67fd76bf6e54bc2`; GitHub informó de la omisión, por el administrador, de las reglas de `main`; sin tag; auditoría posterior PASS; el registro de cierre conserva su estado anterior a la publicación); F4-A autorizada para implementación por la instrucción autoral de 2026-10-14, sujeta a su puerta de foco; G no autorizada. Anterior: PRE-G9B-R6-plus-F3 con sus correcciones PRE-G9B-R6-plus-F3-R1 y PRE-G9B-R6-plus-F3-R2 — `PASS — AUTHOR APPROVED — PUBLISHED` (decisión autoral conjunta de 2026-10-13, `PRE-G9B-R6-plus-F3-F3R1-F3R2-AUTHOR-CLOSEOUT`, `AUTHOR_SMOKE = PASS WITH ACCEPTED CONTRACT CLARIFICATION`; superficie Archivo → Insertar con Insertar archivo — inserción nativa restringida R con la matriz `P4`, L1, M1/MU-1, búfer propio con procedencia `D1`, recuperación K1-S / K1-R-H con instantánea nativa verificada, UUID conservado y aislamiento — y Aplicar estilos T0, que copia los estilos predeterminados de construcción del documento origen por tipo de objeto, no los estilos de sus objetos; transferencia por objeto no autorizada): implementación aprobada `2d7b2cae23d5229f889877f22924b3669f98b755`, tree `667308b912c73e63d9b02c9a96b0ab1beab7cd50`; candidatos F3 original `16547115` y F3-R1 `c4dffe60` congelados como evidencia histórica; clase `INTEGRATED_PHASE`, `PHASE` `verification-41757b11983946cd814dd2e5d2a2d3f2` `ACCEPTED / COMPLETE` 3/3 (472 pruebas) e `INTEGRATION` `verification-50b2fb42133c42edacbdce4920ebb86f` `ACCEPTED / COMPLETE` 19/19 sobre ese commit exacto; [especificación](../../geocedg/specs/ui/document-insertion.md) `1.2` `NORMATIVE / AUTHOR APPROVED`; `DEBT-R6PLUS-FILE-INSERT-SURFACE` cerrada (C20-1) y siete deudas `DEFER-F3-*` abiertas, no autorizadas; observaciones no bloqueantes retenidas (`OBS-F3-PROTECTED-LABELS`, `OBS-F3-TEXT-THICKNESS`, `OBS-F3R2-INHERITED-STALE-SELECTION`, `OBS-F3R2-PARTIAL-RESTYLE`); publicado por avance rápido sin forzar `e70718fe` → `847bb20a` (`main` remoto confirmado por `PRE-G9B-R6-plus-F4-PREP`); siguiente: `PRE-G9B-R6-plus-F4` (preparación documental pendiente de revisión autoral; implementación no autorizada); [registro de cierre conjunto](../validation/pre_g9b_r6_plus_f3_f3r1_f3r2_closeout_record.md). Anterior: PRE-G9B-R6-plus-F2 y su corrección PRE-G9B-R6-plus-F2-R1 — `PASS — AUTHOR APPROVED — PUBLISHED` (decisión autoral conjunta de 2026-10-12, `PRE-G9B-R6-plus-F2-F2R1-AUTHOR-CLOSEOUT`, `AUTHOR_SMOKE = PASS`; memorias de referencia de sesión independientes de Paralela y Perpendicular en Gráficos 1 con vigencia por instancia exacta, activación normal sin memoria y activación con Ctrl en la barra de herramientas de Windows con memoria, scripting solo en modo normal con `GgbAPID` y el sandbox de JavaScript sin cambios, indicación localizada en la barra de estado y Ángulo de amplitud dada oculto en la ruta de la herramienta): implementación aprobada `488f1e991fee641b9ec521059edc318df7271bdd`, tree `9673d9afca483dbd8129c92c76639711596cf13b`; candidato F2 original `6af85ee3` congelado como evidencia histórica; clase `BOUNDED_PHASE`, `PHASE` `verification-3a1ac4a636834a32b11baf7d71fbbbd9` `ACCEPTED / COMPLETE` 3/3; [especificación](../../geocedg/specs/ui/authoring-memory.md) `NORMATIVE / AUTHOR APPROVED`; bloqueo histórico `FR-2` `RESOLVED BY AUTHOR-APPROVED O1 REPLACEMENT`; `OBS-R6PLUS-F2R1-FULL-SUITE-MODAL-ERROR-DIALOGS` abierta (no bloqueante, atribución causal no establecida); siguiente: `PRE-G9B-R6-plus-F3` (`PLANNED — AUTHOR APPROVED`, implementación no autorizada); [registro de cierre conjunto](../validation/pre_g9b_r6_plus_f2_f2r1_closeout_record.md). Anterior: PRE-G9B-R6-plus-F1 — `PASS — AUTHOR APPROVED — PUBLISHED` (decisión autoral de 2026-10-11, `AUTHOR_SMOKE = PASS`; indicación de orientación de solo presentación en Gráficos 1 con la orientación del núcleo `GeoLine.getDirection` para las rutas admitidas `A1`–`A17`, sin indicación en las rutas excluidas `X1`–`X10` ni en Gráficos 2, preferencia global `geocedg.view.orientation-cue.v1` desactivada por defecto, acción del menú Vista y casilla sincronizada en Disposición y presentación, catálogo 131, sin efecto en la geometría ni en las exportaciones): candidato aprobado `1cea3c89e34d32ab6321a434e7bb873bc1a33f83`, tree `0901ef120a8f945ff70e94d00f21cdd7eb10b58f`, sobre la preparación F1 publicada `c52f565e`; clase `BOUNDED_PHASE`, `PHASE` `verification-207719610a7042d4bf25814f78354b5a` `ACCEPTED / COMPLETE` 4/4; [especificación](../../geocedg/specs/presentation/orientation-cue.md) `NORMATIVE / AUTHOR APPROVED`; `OBS-R6PLUS-F1-G9U1-SEMANTIC-DRAG-UNDO-INTERMITTENT` abierta (no bloqueante, atribución causal no establecida); siguiente: `PRE-G9B-R6-plus-F2` (requiere preparación; F2 no autorizado); [registro de cierre](../validation/pre_g9b_r6_plus_f1_closeout_record.md). Anterior: POST-E3-E2-PSTRICKS-DIMENSION-ANGLE-C1 — `PASS — AUTHOR APPROVED — PUBLISHED` (decisión autoral de 2026-10-11, `AUTHOR_SMOKE = PASS` con la exportación PSTricks de una cota oblicua compilada sin editar; rotación PSTricks del valor de las cotas E2 con un máximo de seis decimales, `|Δθ| ≤ 5·10⁻⁷°`): candidato aprobado `22a215d8bcf5bf9a43ce881e992e37dbf0eb070b`, tree `2f49c8872d26bfc1b7abf648b47240e8f8dacb20`, sobre la integración POST-E3 publicada `00b525fd`; clase `BOUNDED_PHASE`, `PHASE` `verification-6fc3607353814ce49b22c15e0ed451d2` `ACCEPTED / COMPLETE` 3/3; `OBS-R6PLUS-PSTRICKS-HOST-ROTATION-PRECISION` y `OBS-POST-E3-SCRIPT-LANGUAGE-COMMAND-LOOKUP` abiertas; siguiente: revisión de preparación de `PRE-G9B-R6-plus-F1` (F1 no autorizado); [registro de cierre](../validation/post_e3_e2_pstricks_dimension_angle_c1_closeout_record.md). Anterior: PRE-G9B-R6-plus-E3 con su sucesor correctivo PRE-G9B-R6-plus-E3-R1 — `PASS — AUTHOR APPROVED` (decisión autoral de 2026-10-10, `AUTHOR_SMOKE = PASS WITH ACCEPTED NON-BLOCKING VERIFICATION LIMITATION`; `IsoABorder` nativo e integración con `ExportArea`, contenedor DXF AC1015 completo y exportación LaTeX física de la lámina): candidato aprobado `T_R6PLUS_E3_R1` `7cd501167c856eef356888ca87ed3a0c97cea55c`, tree `3c51c9d3635c22939df6cab60259521f885eff92`, sucesor del candidato original `257c854aa65fe82d316968109b9d084deefd2a49` (evidencia histórica); clase `INTEGRATED_PHASE`, `PHASE` `verification-c4853de46301459bafd4801a98dd6365` `ACCEPTED / COMPLETE` 4/4 e `INTEGRATION` `verification-cf79b0af0a244c5f9bf8f1f4be5d2c0f` `ACCEPTED / COMPLETE` 19/19 sobre ese commit exacto; especificación ISO A `1.0` con la enmienda §14.1a `NORMATIVE / AUTHOR APPROVED`, ADR 0036 `ACCEPTED — AUTHOR APPROVED`, enmienda `E3-R1` del contrato G5 `AUTHOR APPROVED — IMPLEMENTED AND VERIFIED` (la especificación G5 sigue `Experimental`); Asymptote con etiqueta `UNAVAILABLE — NOT CLAIMED PASS` (limitación de verificación aceptada, no bloqueante); publicación no autorizada; [registro de cierre](../validation/pre_g9b_r6_plus_e3_closeout_record.md). Anterior: PRE-G9B-R6-plus-E2 — `PASS — AUTHOR APPROVED — PUBLISHED` (decisión autoral de 2026-10-08, `AUTHOR_SMOKE = PASS WITH ACCEPTED NON-BLOCKING OBSERVATIONS` tras el re-smoke focalizado; herramientas nativas de cota `AlignedDimension` / `LinearDimension`, grosor inicial de línea y política de sufijo de unidad): candidato aprobado `T_R6PLUS_E2` revisado `3a7246614a6ef040d84a1440c4c10b3f93be5776`, tree `00b5230d19debea5598299906f846f52b4d6e9d7`; clase `INTEGRATED_PHASE`, `PHASE` `verification-ca5dd07b67854be5ad2115671a1bc1c9` `ACCEPTED / COMPLETE` 7/7 e `INTEGRATION` `verification-48829d5691c4408f83f6b0dc07f4310f` `ACCEPTED / COMPLETE` 19/19 sobre ese commit exacto; especificación de cotas `1.1` y enmienda `1.1` de la especificación de unidades `NORMATIVE / AUTHOR APPROVED`, ADR 0034 `ACCEPTED — AUTHOR APPROVED`; observaciones no bloqueantes `OBS-E2-1` a `OBS-E2-4` registradas para POST-E2 (implementación no autorizada); [registro de cierre](../validation/pre_g9b_r6_plus_e2_closeout_record.md). Anterior: PRE-G9B-R6-plus-E1-P-X1 — `PASS — AUTHOR APPROVED — PUBLISHED`

### C.3 «Última fase ejecutada»

GeoCeDG 1.2.3 R1–R3 sobre el candidato `503994b6`: `STATIC`, `INFRA_UNIT` (aceptado por primera vez desde D-INFRA), `PHASE PRE-G9B-R6-PLUS-G`, `PHASE PRE-G9B-CU9`, `INTEGRATION` y `PACKAGING` `ACCEPTED / COMPLETE`; paquetes NC, D-PKG-VERIFY, smoke del paquete y actualización desde 1.2.2 en Windows Sandbox. [Registro del candidato](../validation/geocedg_1_2_3_release_candidate_record.md). Anterior: D-CHK de DXF-BATCH sobre `ed35b4e8`: `STATIC`, `PHASE` e `INTEGRATION` `ACCEPTED`; `INFRA_UNIT` `REJECTED` solo por el pin preexistente D-INFRA. [Registro D-CHK](../validation/pre_g9b_maint_a_dxf_batch_dchk_corrective_record.md). Anterior: CU10 sobre `20ae57aa`. FINAL `REJECTED_VERIFICATION_CORE / COMPLETE`, 39/41, sin recibo. [Evidencia integrada](../validation/pre_g9b_cu10_integrated_candidate.md). Anterior: CU9-R2 sobre `f5356cb1`: STATIC, 127 casos focales y smoke bilingüe con el JAR empaquetado. R1 `e2be710c4` pasó PHASE CU9 5/5 e INTEGRATION 19/19. [Evidencia](../validation/pre_g9b_cu9_closeout_record.md#evidencia-y-puerta-documental). Anterior: CU8-I-R2 sobre `5b4f7f712`. STATIC, PHASE CU8-I 6/6 e INTEGRATION 19/19 `ACCEPTED / COMPLETE`. Smoke Computer Use y reapertura documentados. [Cierre CU8-I](../validation/pre_g9b_cu8_i_closeout_record.md). Anterior: CU5/CU6. PHASE CU5, PHASE CU6 e INTEGRATION `ACCEPTED / COMPLETE` sobre `547fdee50`, con 19 contratos integrados satisfechos. Corrección focal de memoria de ejes y comprobación gráfica documentadas. [Cierre conjunto](../validation/pre_g9b_cu5_cu6_closeout_record.md). Anterior: `PRE-G9B-CU4`: corrección técnica R2-TEXT-DIAG con `FINAL` aceptado sobre `ba4d16018` y cierre documental autoral del 2026-11-07. La [revisión P4 y la inserción experta](../architecture/pre_g9b_cu4_p4_expert_insertion_followup_proposal.md) quedan como propuesta separada. Anterior: `PRE-G9B-CU7-R5`: cierre reducido aprobado e integrado ([resolución](../validation/pre_g9b_cu7_r5_author_decision_record.md)). Anterior: cierre global de `PRE-G9B-CU3` (2026-10-28; [registro de cierre global](../validation/pre_g9b_cu3_global_closeout_record.md)): `PRE-G9B-CU3` `PASS — AUTHOR APPROVED` sobre el producto `2d13ad4c`; `INTEGRATION` del árbol documental diferida a `FINAL` de `CU10`; deuda de generalización de tangencias conservada; próxima puerta `CU7-D`, no autorizada; nada publicado. Anterior: expediente de cierre global de `PRE-G9B-CU3` (2026-10-28; [expediente](../validation/pre_g9b_cu3_global_closeout_dossier.md)): `CU3-A`, `CU3-B1` y `CU3-B2` aprobados; `DOC-CU3-CU9-STRUCTURAL-POINTS` resuelto; auditoría de requisitos entregada para la decisión autoral; `CU3` global sin aprobar; nada publicado. Anterior: cierre de `CU3-B2` de `PRE-G9B-CU3` (2026-10-28; [registro de cierre](../validation/pre_g9b_cu3_b2_closeout_record.md)): `CU3-B2` `PASS — AUTHOR APPROVED` sobre `2d13ad4c`, con `AUTHOR SMOKE — PASS`; deuda `DEBT-CU3-EXACT-TANGENCY-GENERALIZATION` registrada; `CU3` global pendiente; nada publicado. Anterior: candidato `CU3-B2` de `PRE-G9B-CU3` (2026-10-28; [registro del candidato](../validation/pre_g9b_cu3_b2_candidate_record.md)): tangencias regulares de clase 1 o 2 ancladas con lado certificado (hoy, `u_1`); corrección K6 de la política durante la carga; candidato `2d13ad4c` verificado con `INTEGRATED_PHASE`; pendiente del smoke autoral G-B2-4; `CU3` global no aprobado; nada publicado. Anterior: caracterización G-B2-1 de `CU3-B2` de `PRE-G9B-CU3` (2026-10-28; [expediente](../validation/pre_g9b_cu3_b2_g1_characterization_record.md)): G-B2-0 aprobado con precisiones P1 y P2; sondas reproducibles sin cambio de producto; la clase 2 de una tangencia regular solo se alcanza en `u_1`; causa de las reservas transitorias del libro localizada en la carga; G-B2-2 no autorizado; nada publicado. Anterior: diseño G-B2-0 de `CU3-B2` de `PRE-G9B-CU3` (2026-10-28; [diseño](../architecture/pre_g9b_cu3_b2_regular_tangent_design.md), [hoja de decisiones](../validation/pre_g9b_cu3_b2_decision_sheet.md)): tangencias regulares con lado por el signo certificado de la curvatura relativa, `CONTACT_SPLIT` sin transferencia de token y libro v6 con entrada `T` recomendado; decisiones D-B2-1 a D-B2-7 pendientes; implementación no autorizada; compromiso documental `DOC-CU3-CU9-STRUCTURAL-POINTS` añadido al cierre global de `CU3`; nada publicado. Anterior: cierre de `CU3-B1` de `PRE-G9B-CU3` (2026-10-28; [registro de cierre](../validation/pre_g9b_cu3_b1_closeout_record.md)): `CU3-B1` `PASS — AUTHOR APPROVED` sobre `dd3a2676` y su descendiente de pruebas `aabfd0b9`, con `AUTHOR SMOKE — PASS`; dos cuestiones no bloqueantes registradas (idempotencia del contador de encarnaciones de la versión 6 y barrera de redefinición del soporte del conductor); `CU3-B2` no autorizado, con [informe de preparación](../architecture/pre_g9b_cu3_b2_preparation_brief.md); `CU3` global no aprobado; nada publicado. Anterior: evidencia focal final de `CU3-B1` de `PRE-G9B-CU3` (2026-10-27; [registro](../validation/pre_g9b_cu3_b1_focal_evidence_record.md)): B1-14 y B1-16 cubiertas, contador de reserva de encarnaciones caracterizado, transición pareja ↔ raíz doble certificada documentada, guía del smoke; descendiente de solo pruebas `aabfd0b9` con `INTEGRATED_PHASE` `ACCEPTED / COMPLETE` (`INTEGRATION` `verification-bf0133909f704f3091c305b4b31c2ee5`); `CU3-B1` pendiente de aceptación autoral definitiva; nada publicado. Anterior: candidato `CU3-B1` de `PRE-G9B-CU3` (2026-10-27; [registro](../validation/pre_g9b_cu3_b1_candidate_record.md)): contactos anclados en los pliegues certificados de `CU2` bajo la autoridad constructiva; candidato `dd3a2676` con `INTEGRATED_PHASE` `ACCEPTED / COMPLETE` (`INTEGRATION` `verification-07c07cc0f5b0419e8b13b1300181e28c`), pendiente de revisión autoral; `CU3-B2` no autorizado; `CU3` global no aprobado; nada publicado. Anterior: cierre de `CU3-A` de `PRE-G9B-CU3` (2026-10-27; [registro de cierre](../validation/pre_g9b_cu3_a_closeout_record.md)): `CU3-A` `PASS — AUTHOR APPROVED` sobre `f61f2954` por decisión autoral, tras la comprobación focal de `OBS-CU3A-SMOKE-01`, cerrada (dos generatrices de perfil dejan indefinido `K_1` desde `rbCone` ≈ 7,5735; construcción por contragiro en planta aprobada; copia corregida en `C:\Temp`, original intacto); `OBS-CU3A-SMOKE-02` cerrada; `OBS-CU3A-XMLEDIT-01` registrada, no bloqueante; `CU3` global no aprobado; verificador para PowerShell 7.6.9 incorporado (`48f0d2ce`) y deuda cerrada; R1–R6 aprobadas y `CU3-B1` autorizado; nada publicado. Anterior: D1-A y candidato definitivo de `CU3-A` de `PRE-G9B-CU3` (2026-10-27; [registro](../validation/pre_g9b_cu3_a_d1a_and_smoke_record.md)): D1-A aprobada e implementada (presupuesto compartido por comprobación, `locus-v2-constructive-authority.md` 1.1); smoke autoral de `9f6f27f2` funcionalmente satisfactorio con dos observaciones, una no reproducida y otra conforme; candidato `f61f2954` sin publicar, con resultados publicados idénticos a `9f6f27f2`, rendimiento equivalente e `INTEGRATED_PHASE` (`verification-ef34ade20c5d44a79a93926dce2c2ee5`) `ACCEPTED / COMPLETE`; `CU3` no aprobado; `selfApproved=false`. Anterior: estabilización de `CU3-A` de `PRE-G9B-CU3` (2026-10-27; [registro de estabilización](../validation/pre_g9b_cu3_a_stabilization_record.md)): T7-a auditada (`SATISFIED WITH RECORDED PRE-EXISTING ASSUMPTIONS`); P1, el presupuesto de la comprobación acelerada, caracterizado como caso C y pendiente de la decisión autoral D1; deuda de PowerShell 7.6.9 corregida en una rama aparte sin incorporar; hoja de decisiones R1–R6 de `CU3-B` preparada; candidato `9f6f27f2` congelado y verificado con la guía del smoke y el expediente de cierre preparados, sin aplicar; `CU3` no aprobado; `selfApproved=false`. Anterior: implementación de T7-a de `CU3-A` de `PRE-G9B-CU3` (2026-10-26; [registro de la Puerta N](../validation/pre_g9b_cu3_t7a_gate_n_record.md), [registro de la implementación](../validation/pre_g9b_cu3_t7a_implementation_record.md)), aprobada como dirección por el autor tras su caracterización: Puerta N con la enmienda 1.5 de `locus-v2-intersections.md` (`cu3-certified-admission/v2`, solo bajo `constructive-authority/v1`) y la validez de la fuente por contención, sin hipótesis de monotonía; candidato `9f6f27f2` sin publicar, con la decisión exacta antes de subdividir el corchete y la v1 como respaldo con el mismo trabajo; certificados iguales a la v1 salvo los 2 de `rbCone = 7,5` que la v1 deja en el límite de trabajo; arrastres de `H` y `B` en unos 43–46 ms en el banco E3 y 67–69 ms en la configuración del smoke; `STATIC`, `INFRA_UNIT` con PowerShell 7.6.6 aislado, las cuatro `PHASE` e `INTEGRATION` (`verification-9e5c794a18fd4f24b809b0439b86caee`) `ACCEPTED / COMPLETE`; `CU3` no aprobado; `selfApproved=false`. Anterior: caracterización científica de T7-a de `CU3-A` de `PRE-G9B-CU3` (2026-10-26; [registro de T7-a](../validation/pre_g9b_cu3_t7a_characterization_record.md)), autorizada sin implementación: sonda externa versionada con una copia sombra del certificado de conteo, sin cambios en el producto, idéntico al de `3f096838`; precondiciones demostradas, salvo la validez en las subcajas, que se apoya en el contrato de la fuente; 857 de 859 certificados y 138 de 140 resultados publicados iguales, con las 2 diferencias donde el procedimiento actual agota su límite de trabajo (`rbCone = 7,5`); arrastres de `H` y `B` en el banco E3 en unos 45–55 ms en lugar de 102–115 ms; recomendación `VIABLE CON REVISIÓN NORMATIVA`, sin cambios normativos aplicados; T7-a no implementada; `CU3` no aprobado; `selfApproved=false`. Anterior: publicación y T6 de `CU3-A` de `PRE-G9B-CU3` (2026-10-26; [registro de T6](../validation/pre_g9b_cu3_enclosure_reuse_record.md)): rama `phase/pre-g9b-cu3-implementation` publicada por avance rápido de `7f1a81ae` a `b1813da1`, sin forzar, sin etiquetas, sin PR y sin cambios en `main`; auditoría independiente favorable comunicada por el autor; T6, la reutilización exacta de los encierros de la fuente, ampliada por decisión autoral a los valores independientes del conductor por revisión, en el candidato `3f096838` sin publicar: arrastres de `H` y `B` en unos 100 y 106 ms en el banco E3 y unos 125 y 132 ms en la configuración del smoke, con las mismas decisiones; `STATIC`, `INFRA_UNIT` con PowerShell 7.6.6 aislado, las cuatro `PHASE` e `INTEGRATION` (`verification-e97d8c11be1d45909f26c3b12fb3dbd4`) `ACCEPTED / COMPLETE`; deuda `DEBT-VERIFIER-PWSH-769-TESTJSON` conservada; T7 valorada y no autorizada; `CU3` no aprobado; `selfApproved=false`. Anterior: optimización focal del rendimiento de `CU3-A` de `PRE-G9B-CU3` (2026-10-26; [registro de la optimización](../validation/pre_g9b_cu3_performance_optimization_record.md)), autorizada por la instrucción autoral «PRE-G9B-CU3 — Autorización de optimización focal del rendimiento de CU3-A» (paso 0 y T1 a T4; T5 a T7 sin autorizar): memoria exacta de las nuevas comprobaciones de cada certificado (margen preparado, especialización exacta de las indeterminadas de caja puntual y derivadas guardadas) con el procedimiento del candidato como respaldo, sin cambios de autoridad, identidad, persistencia ni presupuestos; T4 sin implementar, por lo medido; candidato optimizado `68bfd764` en la rama local `phase/pre-g9b-cu3-implementation`, sin publicar; arrastre de `H` de unos 738 ms a unos 200 ms en el banco E3 y de unos 1 325 ms a unos 228 ms en la configuración del smoke, con las mismas decisiones y sin alcanzar el objetivo orientativo de 100 ms; `STATIC`, las cuatro `PHASE` e `INTEGRATION` `ACCEPTED / COMPLETE` (`INTEGRATION` `verification-c1108292ce724ec183c3cd5837e3038a`, 19/19) e `INFRA_UNIT`, rechazada con PowerShell 7.6.9 (preexistente sobre `3c2ca7e8`, conservada como evidencia histórica) y repetida con PowerShell 7.6.6 aislado por la instrucción autoral «PRE-G9B-CU3 — Resolución de INFRA_UNIT mediante entorno de verificación compatible» con `ACCEPTED / COMPLETE`, 22/22 (`verification-dbee206174f3456a957d20e8df7ef3b6`), mismo plan y misma firma de entorno: clase `INTEGRATED_PHASE` completa y aceptada técnicamente, sin aprobación autoral; `CU3` no aprobado; `selfApproved=false`. Anterior: resultado del smoke autoral de `CU3-A` de `PRE-G9B-CU3` (2026-10-26; [registro del smoke](../validation/pre_g9b_cu3_author_smoke_record.md)): smoke funcional `PASS — AUTHOR REPORTED`, rendimiento interactivo de los arrastres de `H` y `B` `NOT ACCEPTED` y cierre de `CU3-A` pendiente, sin `PASS — AUTHOR APPROVED`; publicados `451c1b50` y `7f1a81ae` en `phase/pre-g9b-cu3-implementation` por push normal y avance rápido, sin forzar, sin etiquetas ni PR y sin cambios en `main`; prioridad autoral para una optimización focal del rendimiento de la autoridad constructiva, con un [plan](../architecture/pre_g9b_cu3_performance_optimization_plan.md) que espera una disposición específica, sin cambios productivos; `CU3-B` sin implementar y su revisión pendiente de una auditoría independiente; commits locales posteriores sin publicar; `selfApproved=false`. Anterior: disposición autoral sobre el candidato publicado de `PRE-G9B-CU3` (2026-10-26; [registro de la disposición](../validation/pre_g9b_cu3_author_disposition_record.md)), tras la publicación de la rama `phase/pre-g9b-cu3-implementation` en `735c55c6` por push normal, sin forzar, sin etiquetas ni PR y sin cambios en `main`: `CU3-A` aceptado provisionalmente, condicionado a la prueba manual del autor y a la conciliación del censo de G-AUT-1, sin `PASS`; `CU3-B` pendiente, con una revisión arquitectónica candidata de su identidad y sin código; censo caracterizado fuera del producto y conciliado; `constructive-identity-certificate-budget/v1` aprobado; rendimiento caracterizado, con propuestas sin código; guía de prueba manual; registro E1 versión 13; commits locales sin publicar; `selfApproved=false`. Anterior: incrementos E3 y E4 de `PRE-G9B-CU3` bajo la autoridad constructiva (2026-10-25), dentro de la misma autorización: la regla de conflicto en `Σ_C` con la forma «una raíz doble en un punto exacto» y el certificado de paridad por simetría exacta, la reclasificación de la costura como contacto en el pliegue y la inversión de `pins.B08_B09` en el modelo adoptado (E3, `06f2bb40`); el registro de la fase `PRE-G9B-CU3` con sus selecciones `pre-g9b-cu3.shared` y `pre-g9b-cu3.desktop` y el inventario JUnit refrescado con evidencia ejecutada (E4); candidato técnico de `CU3` congelado con `CU3-A` completo y `CU3-B` pendiente (`CU3 IMPLEMENTATION CANDIDATE — PENDING AUTHOR REVIEW`; [informe del candidato](../validation/pre_g9b_cu3_implementation_candidate_report.md), [registro de E3](../validation/pre_g9b_cu3_e3_gate_record.md)), en `3c2ca7e8`, verificado con `STATIC`, `INFRA_UNIT`, las cuatro `PHASE` e `INTEGRATION` `ACCEPTED / COMPLETE` a la primera (`INTEGRATION` `verification-24fe4249ab9d4835921623ea1962985c`, 19/19; [registro de verificación](../validation/pre_g9b_cu3_verification_record.md)); sin publicar; `CU3` no aprobado; `selfApproved=false`. Anterior: incremento E2 de `PRE-G9B-CU3` bajo la autoridad constructiva (2026-10-25), dentro de la misma autorización: el certificado de identidad constructiva `constructive-identity-certificate/v1` en el núcleo compartido, con su presupuesto y sus contadores, `P ∈ r` `STRICT` por el certificado en los cinco contactos del modelo, con el orden de contacto y el pliegue de `CU2` transferido por estructura en los estacionarios, y el banco de coste fuera del producto, en la rama local `phase/pre-g9b-cu3-implementation`; candidato `91222e31` con las puertas G-AUT-2, G-AUT-9 y G-AUT-10 y la parte de G-AUT-8 del certificado registradas, con `PHASE` de `CU0`, `CU1` y `CU2` `ACCEPTED / COMPLETE` e `INTEGRATION` `ACCEPTED / COMPLETE`, que cubre también E1 ([registro de las puertas](../validation/pre_g9b_cu3_e2_gate_record.md)); sin publicar; `CU3` no aprobado; `selfApproved=false`. Anterior: incremento E1 de `PRE-G9B-CU3` bajo la autoridad constructiva (2026-10-25), autorizado por la instrucción autoral «PRE-G9B-CU3 — Decisión autoral sobre presupuestos de cálculo y continuación de E1», que aprueba `cu3-exact-evaluation-budget/v1` y fija los techos iniciales del certificado de identidad constructiva ([registro de aprobación](../validation/pre_g9b_cu3_constructive_authority_approval_record.md) §16): integridad de las relaciones, política de documento con adopción explícita, tabla de clase y cono constructivo, evaluación exacta en `Σ_C` con encierros rigurosos de los valores ideales, transferencia de los certificados de `CU2`, `SUBSTITUTE_GENERIC` versión 1, `Point(L, D)` e `Intersect(L, r, D)`, piezas I-1 a I-3 e I-6 de `CU3-A` y la oferta de adopción en el escritorio, en la rama local `phase/pre-g9b-cu3-implementation`; candidato parcial `50ac91c2` con `P ∈ L` `STRICT` por transferencia y `P ∈ r` `RELAXED` en los cinco contactos, y las puertas G-AUT-1, G-AUT-3 a G-AUT-8 y G-A registradas, con `PHASE` de `CU0`, `CU1` y `CU2` `ACCEPTED / COMPLETE` e `INTEGRATION` `REJECTED_VERIFICATION_CORE` por los pins sin renovar de las selecciones ejecutadas `final.shared` y `final.desktop`, sin ninguna comprobación violada ([registro de las puertas](../validation/pre_g9b_cu3_e1_gate_record.md)); sin publicar; `CU3` no aprobado; `selfApproved=false`. Anterior: incremento E0 de `PRE-G9B-CU3` bajo la autoridad constructiva (2026-10-25), autorizado por la instrucción autoral «PRE-G9B-CU3 — Aprobación autoral de la autoridad constructiva e implementación por incrementos», que, tras la revisión favorable de la conciliación publicada en `3cd0f710`, aprueba como arquitectura normativa A2+B2+C+D, las decisiones D-AUT-1 a D-AUT-12 con su §14, el ADR 0040, los textos AUT-1 a AUT-7, la ampliación V-AUT de la matriz y los incrementos E0 a E4 con sus puertas, y reanuda `CU3` desde T2 sobre la base exacta `3cd0f710` ([registro de aprobación](../validation/pre_g9b_cu3_constructive_authority_approval_record.md)): rama local `phase/pre-g9b-cu3-implementation` avanzada por avance rápido de `1a0903aa` a la base; puerta de entrada `PHASE` de `CU0`, `CU1` y `CU2` aceptada sobre la base; especificación nueva [`locus-v2-constructive-authority.md`](../../geocedg/specs/locus/locus-v2-constructive-authority.md), enmiendas 1.4 de los contratos de intersecciones y del modelo certificado, nota de consumidor de las componentes de existencia, ADR 0040 aceptado como arquitectura, prompt canónico actualizado y registro E1 versión 11; sin código productivo; presupuestos versionados pendientes de una decisión autoral; `CU3` no aprobado; `selfApproved=false`. Anterior: conciliación final de la autoridad geométrica constructiva de `PRE-G9B-CU3` previa a la decisión normativa (2026-10-25), autorizada por la instrucción autoral «PRE-G9B-CU3 — Conciliación final previa a la decisión normativa», que, tras la revisión favorable de la consolidación publicada en `18740956`, acepta A2+B2+C+D como dirección arquitectónica de referencia y pide cuatro precisiones (adopción inicial controlada, política `RELAXED`, decisiones numéricas heredadas, e identidad y huella estructural), con la precisión autoral posterior sobre la evolución de la autoridad constructiva y la continuidad editorial, registrada como planificación futura: propuesta normativa candidata conciliada, con una recomendación consolidada única ([propuesta](../architecture/pre_g9b_cu3_constructive_authority_normative_proposal.md) §13 y §14), ampliación candidata V-AUT de la [matriz](../validation/pre_g9b_cu3_validation_matrix.md) y registro E1 versión 10, en la rama `phase/pre-g9b-cu3-authority-study`, publicada en `3cd0f710` por push normal, sin etiquetas ni PR; sin sondeos nuevos ni código productivo; decisiones D-AUT-1 a D-AUT-12 pendientes entonces; `CU3` detenido en T2; `selfApproved=false`. Anterior: consolidación focal de la autoridad geométrica constructiva de `PRE-G9B-CU3` (2026-10-24 y 2026-10-25), autorizada por la instrucción autoral «PRE-G9B-CU3 — Decisión autoral tras la auditoría independiente del estudio de autoridad constructiva», que, tras la revisión favorable del estudio publicado en `da7ca96a`, adopta A2, B2, C y D como dirección de desarrollo normativo, no como contrato aprobado: propuesta normativa candidata única, con el ADR 0040 candidato y las decisiones D-AUT-1 a D-AUT-12 ([propuesta](../architecture/pre_g9b_cu3_constructive_authority_normative_proposal.md)), y prototipo de certificado de identidad constructiva con su evidencia determinista, en la rama `phase/pre-g9b-cu3-authority-study`, publicada en `18740956` por push normal, sin etiquetas ni PR, para su auditoría; sin código productivo; ninguna norma aprobada; `CU3` detenido en T2; `selfApproved=false`. Anterior: estudio arquitectónico de la autoridad geométrica constructiva de `PRE-G9B-CU3` (2026-10-24), autorizado por la instrucción autoral «PRE-G9B-CU3 — Decisión autoral tras la auditoría independiente de G-M3», que confirma G-M3-4 como bloqueo, y precisado por la «Hipótesis arquitectónica adicional para el estudio de autoridad geométrica constructiva»: candidato documental con un sondeo de solo lectura en la rama `phase/pre-g9b-cu3-authority-study`, creada desde `1a0903aa` y publicada en `da7ca96a` por push normal, sin etiquetas ni PR, para su auditoría independiente ([estudio](../architecture/pre_g9b_cu3_constructive_authority_study.md)); sin código productivo; ninguna alternativa adoptada; `CU3` detenido en T2; `selfApproved=false`. Anterior: implementación de `PRE-G9B-CU3`, autorizada por la instrucción autoral «PRE-G9B-CU3 — Aprobación autoral del diseño e implementación por incrementos» (2026-10-24: diseño `AUTHOR APPROVED`, ADR 0039 aceptado; [registro de aprobación](../validation/pre_g9b_cu3_author_design_approval_record.md)) sobre la base exacta `80d72a50557a82a7a9d501a26252d1758ac6d94d`, en dos incrementos (`CU3-A`; `CU3-B` solo tras la puerta G-A) con las puertas bloqueantes G-M3 (con la autoridad del objetivo), G-A, G-B y G-final: pasos T0 a T2 en la rama `phase/pre-g9b-cu3-implementation`, detenida en T2 porque la puerta G-M3 no se supera en la autoridad del objetivo (G-M3-4): los cinco contactos obligatorios se refutan exactamente contra ella ([informe de la puerta](../validation/pre_g9b_cu3_m3_gate_report.md)); rama publicada en `1a0903aa` por push normal, sin etiquetas ni cambios en `main`, para una auditoría independiente autorizada por el autor; `CU3` no aprobado; `selfApproved=false`. Anterior: preparación de `PRE-G9B-CU3` (2026-10-24), autorizada por la instrucción autoral «PRE-G9B-CU3 — Autorización de preparación arquitectónica, científica y normativa» y precisada por «Decisión sobre la planificación de CU3» sobre la base exacta `main` = `e6c908f2203cd8feb5d4938013e16b212e0fe016`: candidato documental en la rama local `phase/pre-g9b-cu3-preparation`, con sondeos de solo lectura deterministas, diseño de las Etapas A y B, propuesta normativa A3.0–A3.5, ADR 0039 `PROPOSED`, matriz, estrategia, hoja de decisiones D-CU3-1 a D-CU3-18 y registro E1 versión 6 ([expediente](../validation/pre_g9b_cu3_preparation_candidate_report.md)); sin código productivo, sin publicación y sin cambios en `main`; diseño no aprobado e implementación no autorizada; `selfApproved=false`. Anterior: cierre autoral de `PRE-G9B-CU2` (2026-10-24): publicación de la rama correctiva en `098ec04f` para una auditoría independiente (autorizada el 2026-10-24, sin etiquetas), decisión autoral `PASS — AUTHOR APPROVED` con la comprobación manual del autor, registro de cierre y espejo JSON ([registro de cierre de `CU2`](../validation/pre_g9b_cu2_closeout_record.md)), conciliación de los estados de las especificaciones de `CU2` y del ADR 0038 sin cambios de semántica, registro E1 versión 5 con el principio de integridad geométrica frente a precisión numérica, e integración en `main` por avance rápido; `selfApproved=false`. Anterior: resolución autoral consolidada de `PRE-G9B-CU2` y preparación del cierre (instrucción autoral «PRE-G9B-CU2 — Resolución autoral consolidada y preparación del cierre» de 2026-10-23), en la rama local `phase/pre-g9b-cu2-corrective`: decisiones de nivel C C-1 a C-12 aprobadas con condiciones y aplicadas (C-9: prueba del fallo forzado de la forma límite con un gancho interno de paquete; C-10: limitación computacional tipada `L-CU2-SQRT-END-LENGTH`; C-11 y C-12: limitaciones documentadas); revisión científica focal con las correcciones H-CU2A-6 a H-CU2A-11, cada una con una prueba adversaria que falla sin ella, y R7-A a R7-D, que solo ensanchan la banda; los doce residuos menores de la revisión de trazabilidad y V-DET-1 cerrados, sin ninguna fila obligatoria con un elemento sin aseverar; candidato final congelado `6ff1ddf743bb3ee44a4e9a47f7dc238f30d642cb` (árbol `3dfcc575c45ec9ec660199d86d166d89e32851c9`): `STATIC`, `INFRA_UNIT`, las tres `PHASE` e `INTEGRATION` `ACCEPTED / COMPLETE` a la primera (`INTEGRATION` `verification-a4b0007148a1467ba119058870f024cb`, 19/19), inventario JUnit regenerado con 0 fallos, bancos de certificación, teselación y referencias iguales hoja a hoja a los de `2856f246` y V-DXF-4 sin errores en AutoCAD Core Console ([paquete de revisión final](../validation/pre_g9b_cu2_final_review_package.md), con la propuesta de cierre); sin publicar; `CU2` no está `PASS`; `selfApproved=false`. Anterior: descendiente correctivo de `PRE-G9B-CU2` en la rama local `phase/pre-g9b-cu2-corrective`, descendiente del candidato de T13 `39741a0b` (decisiones autorales D-CU2-T13-R1, D-CU2-T13-R2, D-CU2-T13-R4 y D-CU2-T13-R6 de 2026-10-22, D-CU2-T13-R7 de 2026-10-23 y mandato autoral «PRE-G9B-CU2 — Mandato autoral de autonomía correctiva controlada» de 2026-10-23, que autoriza el inventario completo de R5 de D-CU2-T13-R5): transición tipada de cambio de dimensión `DIMENSION_CHANGED`, con su enmienda normativa mínima de `locus-v2-semantics.md` y `locus-v2-existence-components.md` §15.4; pruebas propias de V-REV-EXACT-5, V-COINC-6, V-COINC-9, V-DET-1, V-INV-1 y V-INV-2; correcciones H-T13-A y H-T13-B y clasificación de H-T13-C ([registro de R6](../validation/pre_g9b_cu2_r6_correction_record.md), [registro de R7](../validation/pre_g9b_cu2_r7_correction_record.md)); bajo el mandato, cinco defectos de producto de nivel B corregidos (H-CU2A-1 a H-CU2A-5), las 34 entradas de R5 tratadas (24 efectivas, 9 efectivas con una decisión de nivel C pendiente y 1 con residuo, V-POINT-4) y el cierre de bandas de R7 verificado como retirada de certificación local, nunca inexistencia ([registro de la corrección autónoma](../validation/pre_g9b_cu2_corrective_autonomy_record.md)); candidato correctivo congelado `2856f246c61bd51916932262002cdff31e61b565` (árbol `95d9f408e65c3a3cda7181043521a78e30b292ec`): `STATIC`, `INFRA_UNIT`, las tres `PHASE` e `INTEGRATION` `ACCEPTED / COMPLETE` a la primera (`INTEGRATION` `verification-d0679cf451004c2fb43c42be229b9fb3`, 19/19), referencias `preserve` de `CU0` iguales y diferencias de los bancos atribuidas a H-CU2A-3; doce decisiones de nivel C (C-1 a C-12) presentadas en una solicitud consolidada; sin publicar; `CU2` no está `PASS`; `selfApproved=false`. Anterior: aprobación autoral de la arquitectura de `PRE-G9B-CU2` y autorización condicionada de su implementación (instrucción autoral «GeoCeDG — PRE-G9B-CU2. Aprobación autoral de la arquitectura y autorización condicionada de implementación» de 2026-10-21; [registro de aprobación](../validation/pre_g9b_cu2_author_architecture_approval_record.md)): enmiendas A2.1-R a A2.6 aprobadas e incorporadas en el paso T0 (`locus-v2-existence-components.md` 1.1, `locus-v2-certified-construction-model.md` 1.2, `locus-v2-metrics.md` 1.6, `locus-v2-semantics.md` 1.3, `locus-v2-presentation.md` 2, `dxf-curve-fidelity-and-approximation.md` 1.2, nueva `latex-semantic-curve-export.md` 1.0 y notas de alcance de A2.5); ADR 0038 `ACCEPTED — AUTHOR APPROVED` como decisión arquitectónica; decisiones D-CU2-1 a D-CU2-19, D-CU2-20-R (huella exacta y fidelidad de reconstrucción, puerta temprana y bloqueante) y E-1 a E-3 dispuestas; clase `INTEGRATED_PHASE`; base exacta `070af6f902cd0be291247e73efb5629ef2a39eba`, árbol `49a659d8b334aae3f69c4db000cc842204e9a85f`, con las selecciones de entrada `PHASE -Phase PRE-G9B-CU0` `verification-b57e1dccad8f4570b10394be58e60f9d` y `PHASE -Phase PRE-G9B-CU1` `verification-4dca68ed6f484b20a38f83fde3c7eaec` `ACCEPTED / COMPLETE` y autenticadas; corrección registrada de la atribución del hallazgo F-CU2-12; implementación T0–T13 completada en la rama local `phase/pre-g9b-cu2-implementation` como candidato técnico (`CU2 IMPLEMENTATION CANDIDATE`), con la decisión D-CU2-T11-R1 y la resolución autoral previa a T12 (H10, V-CON-6, componente puntual y tokens históricos) aplicadas, la fase `PRE-G9B-CU2` registrada y el candidato congelado en `39741a0b44850a32258c2c73370fdc0842b8c666` (árbol `0bfeb76da3ad3a470b9de61eec0650ea0895b3aa`): `STATIC`, `INFRA_UNIT` y las tres `PHASE` `ACCEPTED / COMPLETE`; de dos `INTEGRATION` sobre el mismo candidato, la primera `REJECTED_SEMANTIC` por una carrera preexistente de una prueba (`OBS-CU2-OFF-EDT-TOOLBAR-RACE`) y la segunda `ACCEPTED / COMPLETE`, 19/19; cuatro filas de la matriz sin prueba y decisiones D-CU2-T13-R1 a D-CU2-T13-R3 pendientes ([informe del candidato](../validation/pre_g9b_cu2_implementation_candidate_report.md), [registro de verificación](../validation/pre_g9b_cu2_verification_record.md)); sin publicar; `CU2` no está `PASS`; `selfApproved=false`. Antes, por instrucciones autorales de 2026-10-20 y 2026-10-21, la rama `phase/pre-g9b-cu2-preparation` se publicó por push normal en el candidato de preparación `60d54644` y avanzó después, sin `--force`, a la revisión focalizada P1–P5 `cbb7ea8c` y al cierre de coherencia C1–C3 con el mandato editorial E1 `070af6f9`; `main` sin cambios en `48a0775e`; sin etiquetas ni releases. Anterior: preparación de `PRE-G9B-CU2` (2026-10-20; [informe del candidato](../validation/pre_g9b_cu2_preparation_candidate_report.md)): candidato documental local en la rama `phase/pre-g9b-cu2-preparation` sobre el cierre exacto de `CU1` `27bf652f176e57ced3807b82afe14fc00b7586a9`, árbol `94b50ab6b2b429a913a31e29c3d73f16175c64e6`; caracterización complementaria del modelo del autor, diseño de la certificación híbrida y de la clase v3, evento estructural de la longitud orientada, reglas de consumo, representación y teselación, propuesta normativa A2.1-R a A2.6 con el ADR 0038 `PROPOSED`, matriz de validación, estrategia de implementación, prompt canónico candidato y hoja de decisiones (D-CU2-1 a D-CU2-15, E-1 a E-3); sin código productivo ni publicación; `selfApproved=false`. Anterior: cierre documental autoral de `PRE-G9B-CU1` (2026-10-20; [registro de cierre](../validation/pre_g9b_cu1_closeout_record.md)): `PASS — AUTHOR APPROVED` con smoke autoral `PASS`, decisiones D-CU1-R1 a D-CU1-R6 adoptadas, limitaciones registradas con propietario, estado de los textos normativos de `CU1` conciliado y preparación de `PRE-G9B-CU2` autorizada sin implementación. Anterior: implementación técnica de `PRE-G9B-CU1` (2026-10-20), autorizada por la instrucción autoral «GeoCeDG — PRE-G9B-CU1 Author Approval of Metric Architecture and Implementation Authorization» sobre la base exacta `e66ae4c06007f9aba47436a0c03f36608f0f4fd5`: integración de A1.1-R, A1.2-R y del ADR 0037 con las precisiones N1–N5, estabilidad de revisiones, composición anidada, política métrica v2 con clases estructural, de envolvente certificada y estimada, inversión controlada de los pines B10.1, H03 y H10/H11 de `CU0` y registro de la fase `PRE-G9B-CU1`; candidato técnico `8ee196679e0a6ab101eee0a4e60682efe3f11be0` (árbol `f3a895843cfc5c7e0ab124b544e4ff845bcef08f`, rama local `phase/pre-g9b-cu1-implementation`, sin publicar) con `STATIC`, `INFRA_UNIT`, `PHASE -Phase PRE-G9B-CU1` y `PHASE -Phase PRE-G9B-CU0` `ACCEPTED / COMPLETE`; las dos ejecuciones de `INTEGRATION` (`verification-eb1ff68a9d5d410ca74b887d2cfebe00` y `verification-c126f174db774b5a9c7ddca1e4382689`) son `REJECTED_SEMANTIC`, 18/19, por la prueba inestable preexistente `PreG9BR6PlusE3IsoABorderDesktopTest.toolCreatesOneSheetWithOneUndoPoint` (observación `OBS-CU1-ISOA-UNDO-STORE-RACE`, reproducida con la misma tasa en la base); verificación incompleta. Decisión autoral D-CU1-R6 (2026-10-20): «FIX TEST, RE-VERIFY»; candidato correctivo descendiente `143f5d3793fc645b7c79503d7717997716637be2` (árbol `4de3cd7150fe0ec12607c1ab2a9697134f9de453`) con la sincronización determinista de la prueba ISO A con el guardado asíncrono del deshacer, sin cambios de producto ([informe correctivo](../validation/pre_g9b_cu1_corrective_candidate_report.md)), con `STATIC`, `INFRA_UNIT`, `PHASE -Phase PRE-G9B-CU1`, `PHASE -Phase PRE-G9B-CU0` e `INTEGRATION` `ACCEPTED / COMPLETE` (`INTEGRATION` `verification-22c2ccd338434539baa10311565a0d47`, 19/19; [registro de verificación correctivo](../validation/pre_g9b_cu1_corrective_verification_record.md)), pendiente de revisión autoral ([informe](../validation/pre_g9b_cu1_implementation_candidate_report.md), [registro de verificación](../validation/pre_g9b_cu1_verification_record.md)); `selfApproved=false`. Anterior: preparación normativa y técnica de `PRE-G9B-CU1` (2026-10-20): candidato documental pendiente de revisión autoral sobre el cierre de `CU0` `df675e9ee42e1a4caac0e3bf2d74ab2d30450581` ([informe](../validation/pre_g9b_cu1_preparation_candidate_report.md), [hoja de decisiones](../validation/pre_g9b_cu1_author_decision_sheet.md)): análisis del aliasing métrico, propuesta normativa revisada (A1.1-R, A1.2-R) con el ADR 0037 candidato, estrategia de corrección, matriz de validación y prompt canónico de implementación; sin cambios de código ni de especificaciones vigentes; `selfApproved=false`. Anterior: cierre documental autoral de `PRE-G9B-CU0` (2026-10-20; [registro de cierre](../validation/pre_g9b_cu0_closeout_record.md)): `PASS — AUTHOR APPROVED`, decisiones C1-0 a C1-4 adoptadas y preparación de `PRE-G9B-CU1` autorizada. Anterior: `PRE-G9B-CU0` — ejecución autorizada por la instrucción autoral «PRE-G9B-CU — Author Plan Approval, Architectural Refinements and CU0 Authorization» de 2026-10-19 sobre el candidato de planificación local `444ad46b1c18a6101dae68a75a8d7a5f92ed83fe` (árbol `1aff549ccf3c0deff5581ee7942d566bd5cc4e19`, hijo de `main` `48a0775e`): corpus de regresión con las copias de los modelos del autor, pruebas de caracterización y selección `PRE-G9B-CU0`, banco y reproducción ventaneada reproducibles, línea base geométrica, matriz de cobertura de la guía, plan consolidado, diseños D–H, enmiendas normativas candidatas y hoja de decisiones; sin cambios de código productivo; candidato técnico `636a0070b6f4e32a8f270c25cfa70d9bd3b284b7` (árbol `8fac2cae5c799fe7da215641c2a94ae95044a84d`, rama local `phase/pre-g9b-cu0-candidate`, sin publicar) con `STATIC`, `INFRA_UNIT`, `PHASE -Phase PRE-G9B-CU0` e `INTEGRATION` `ACCEPTED / COMPLETE` (`INTEGRATION` `verification-439437f91e4a4d358e0825c5ad1880c9`, 19/19), pendiente de revisión autoral ([informe del candidato](../validation/pre_g9b_cu0_baseline_candidate_report.md), [registro de verificación](../validation/pre_g9b_cu0_verification_record.md)); `selfApproved=false`. Anterior: cierre documental autoral de `PRE-G9B-R7` (2026-10-15; [registro de cierre](../validation/pre_g9b_r7_closeout_record.md)): aprobación del candidato exacto `0120cc40`, adopción de las decisiones de deuda y de roadmap, alcance futuro revisado de G11, G12 y G15, conciliación de la política comercial aceptada como solo documental; sin cambios de producto ni nueva campaña `FINAL`; `selfApproved=false`. Anterior: `PRE-G9B-R7` — ejecución y verificación técnica autorizadas por la instrucción autoral «GeoCeDG — PRE-G9B-R7 Integrated PRE-G9B Readiness, Technical-Debt Reconciliation, Roadmap Revision and Final Verification» de 2026-10-15 sobre la base publicada exacta `b9bdb1e1` ([registro de entrada](../validation/pre_g9b_r7_phase_entry_record.md)): contrato de ejecución reconciliado, matriz de predecesores verificada, [conciliación de deuda](../validation/pre_g9b_r7_debt_reconciliation.md) (todo elemento retenido con propietario responsable), [revisión de G11, G12 y G15](../architecture/pre_g9b_r7_g11_g12_g15_roadmap_review.md) propuesta, [informe de preparación](../validation/pre_g9b_r7_readiness_report.md), referencias de estado de distribución y versión reconciliadas, y campaña `STATIC` + `FINAL` sobre su propio candidato inmutable; candidato técnico pendiente de revisión autoral, smoke autoral y decisiones autorales ([hoja de revisión autoral](../validation/pre_g9b_r7_author_review_sheet.md)); `selfApproved=false`. Anterior: cierre autoral de `PRE-G9B-R6-plus-G` y cierre global del mini-track `PRE-G9B-R6-plus` (instrucción autoral «GeoCeDG — PRE-G9B-R6-plus-G Final Author Approval, Global R6-plus Closeout and G11/G12/G15 Roadmap Reconciliation» de 2026-10-15; [registro de cierre](../validation/pre_g9b_r6_plus_g_closeout_record.md)): `AUTHOR SMOKE = PASS`; candidato técnico G-R1 T' `da1a09528a6f97254734400b12256e8fb20a6216`, árbol `6e02685bf2877536ee02f98866352e46ef1ec49e`, `PASS — AUTHOR APPROVED`, con sus siete resultados de aceptación reautenticados; versión `1.1.0` con fecha de versión `2026-10-15` designada por el autor y adoptada; corrección acotada de las rutas de apertura aprobada, sin extender el reinicio de `ExportArea` a los transportes de API sin contrato; `OBS-R6PLUS-TOOL-REPLACE-DOCUMENT-COMMIT` diferida con propietario G11; las 25 filas de cierre global del [registro estructurado](../validation/pre_g9b_r6_plus_g_structured_debt_register.md) dispuestas por el autor (0 pendientes; toda fila retenida tiene propietario); **`PRE-G9B-R6-plus-G = PASS — AUTHOR APPROVED`** y **`PRE-G9B-R6-plus = PASS — AUTHOR APPROVED`**, sin publicar; [reconciliación de G11, G12 y G15](../architecture/pre_g9b_r6_plus_g11_g12_g15_roadmap_reconciliation.md) preparada para la revisión de `PRE-G9B-R7`, sin cambiar su alcance ni su estado; `PRE-G9B-R7` diseñada y no autorizada; G9B, publicación y release no autorizados; `selfApproved=false`

### C.4 «Siguiente puerta»

GeoCeDG 1.2.3: `GEOCEDG 1.2.3 — RELEASE CANDIDATE STAGED AND VERIFIED — PENDING R4/R5 AND AUTHOR PUBLICATION APPROVAL`. Candidato técnico `503994b6` (versión `1.2.3`, fecha de versión provisional `2026-12-01`) y sus paquetes NC congelados. Siguen R4 (roadmap y deudas) y R5 (limpieza), y después la aprobación y la autorización de publicación del autor, que no están dadas; `main` y la versión publicada siguen en `b834585f` y `1.2.2`. [Registro del candidato](../validation/geocedg_1_2_3_release_candidate_record.md) y [expediente de prepublicación](../validation/geocedg_1_2_3_publication_dossier.md). Disposición anterior: `GEOCEDG-1.2.3-P0 — DOCUMENTARY CONSOLIDATION CANDIDATE — READY FOR AUTHOR REVIEW`, con la secuencia entonces planificada y no autorizada y la versión en `1.2.2`. G9B `DESIGNED — NOT AUTHORIZED`. Decisión autoral D-P0-1 (2026-12-01): el endurecimiento adicional de pruebas de DXF-BATCH se aplaza hasta después de la publicación de 1.2.3 y no se inicia automáticamente. [Estado consolidado de 1.2.3](../validation/geocedg_1_2_3_consolidated_status_record.md). Disposición anterior: Ninguna puerta de producto está autorizada. GeoCeDG 1.2.0, 1.2.1 y 1.2.2 están publicadas (secciones del 2026-11-19, del 2026-11-20 y del 2026-11-23; [disposición sucesora](../validation/geocedg_1_2_x_publication_status_disposition.md)). Disposición anterior, conservada con el estado de su fecha: CU10 y el minitrack tienen cierre autoral excepcional. **PUBLICATION — PENDING EXACT-COMMIT AUTHORIZATION**. [Registro de cierre](../validation/pre_g9b_cu10_closeout_record.md). M09/I2a+I2b sigue diferido y conserva sus puertas transaccionales. [Conciliación CU7](../validation/pre_g9b_cu7_status_reconciliation.md). Antecedentes: `PRE-G9B-R3-X1` está `PASS — AUTHOR APPROVED` ([registro de cierre](../validation/pre_g9b_r3_x1_closeout_record.md)) y resuelve `TD-LOCUS-CERTIFIED-CONSTRUCTION-EXPRESSION-POINT`, `TD-LOCUS-EVALUATOR-SEGMENT-DRIVER-UPDATE` y `TD-LOCUS-EVALUATOR-INLINE-LITERAL-DEPENDENCY`; `PRE-G9B-R3-X2` es `NOT NEEDED`. `PRE-G9B-R4` está `PASS — AUTHOR APPROVED` (decisión autoral de 2026-09-30, smoke autoral **PASS**, [registro de cierre](../validation/pre_g9b_r4_closeout_record.md)) sobre su descendiente correctivo `13d1192b573656ab032df5d54f4372c3f32a2849`; el candidato inicial `558c15c9537fdde8c1915fd34e810d7ade969f93` queda técnicamente aceptado y superado. `PRE-G9B-R5-A` (índice, esquema y navegación de la guía bilingüe) está `PASS — AUTHOR APPROVED` (decisión autoral de 2026-09-30, smoke autoral **PASS**, [registro de cierre](../validation/pre_g9b_r5_a_closeout_record.md)) sobre el candidato `4804f5057082f6eb233263bf8635e2754875f3cc`. `PRE-G9B-R5-B` (superficie canónica de comandos en inglés) está `PASS — AUTHOR APPROVED` (decisión autoral de 2026-10-01, smoke autoral **PASS**, [registro de cierre](../validation/pre_g9b_r5_b_closeout_record.md)) sobre su segundo descendiente correctivo `a1d96746a42c5ba7fc83d8909647083f11616009`, tree `61af3ce965cf279924ab44486d93ca87886229e6` (`R5-B-R2`, `INTEGRATION` `verification-c23ef3bd3b8146f6a7ac64517e469dd1` `ACCEPTED / COMPLETE` 19/19), implementado desde la base exacta `504a19f7e655ef50c4bfa8095a07f94c11b27a01` (tree `63e7f0cd79aa9e1cf1259b6466e8ac16dc261704`) con clase `INTEGRATED_PHASE` y aceptación `INTEGRATION`; el candidato inicial `7bc113afb22bb6b97b2ad5e1e3f00117c8022be2` (`INTEGRATION` `verification-cf57f99b1a6f4ebe8398837769747b2f`) y el primer descendiente correctivo `919adc8e442d0143367063f1fb8dedbb02f8e796` (`R5-B-R1`, `INTEGRATION` `verification-34c0b12566c14f54b45352b354c815c5`) quedan técnicamente aceptados, superados y sin aprobación autoral ([informe de candidato](../validation/pre_g9b_r5_b_candidate_report.md), [informe correctivo R1](../validation/pre_g9b_r5_b_r1_corrective_candidate_report.md), [informe correctivo R2](../validation/pre_g9b_r5_b_r2_corrective_candidate_report.md)); su prerrequisito, la corrección publicada del defecto preexistente de serialización XML de `Dot`, quedó satisfecho con la publicación del cierre de ese mantenimiento: `DOT/XML MAINTENANCE` está `PASS — AUTHOR APPROVED` (decisión autoral de 2026-09-30, smoke autoral **PASS**) sobre el candidato exacto `4f9bc94440c772388381bd6970ed689a7502564b`, tree `71bf61504719c034a940a8e81fd90a8454d17ce4`, sobre `e16697d96858639becf2dc72f7c7beaca8fcbd24`; clase `GLOBAL_IMPACT`, FINAL `verification-7e9764bceb534e569510f324d0896ffb` `ACCEPTED / COMPLETE` 41/41 (receipt `d1de410ffd53e4eb3bac86b201d2f68bf024cd3f8effe5ba16679ca3d0ccef63`); la cabecera de `Operation.DOT` se localiza solo en plantillas que localizan comandos, y la deuda `TD-DOT-XML-HISTORICAL-LOCALIZED-HEAD` (documentos históricos con cabecera localizada, sin migración) queda retenida ([registro de cierre](../validation/maintenance_dot_xml_locale_independent_serialization_closeout_record.md)). El ADR de compatibilidad que formaliza `AD-R0-4`, [ADR 0031](../adr/0031-canonical-english-command-surface-compatibility.md), está `ACCEPTED — AUTHOR APPROVED` (decisión autoral de 2026-09-30 sobre el candidato enmendado exacto `c459de9ab66d61fe849abbf9b9b8097c56605c48`, tree `3c8d0943f2be7b990e0e4cc97cd114203dd47a49`; [registro de cierre](../validation/pre_g9b_r5_b_compatibility_adr_closeout_record.md)): alternativa D, identidad interna de comando sin cambios, nombre público canónico inglés tomado del bundle de comandos inglés, nombres localizados solo como alias de compatibilidad, marcadores de sintaxis, funciones matemáticas y leyendas en el idioma de la interfaz, GGBScript canónico inglés/interno y XML/serialización sin cambios por `R5-B`; `selfApproved=false`. La aceptación del ADR no autorizó por sí sola la implementación de `R5-B` (`implementationAuthorized=false`); su base de implementación quedó fijada después por instrucción autoral explícita en el commit publicado posterior al mantenimiento de `Dot`/XML. El commit publicado de ese cierre, `504a19f7e655ef50c4bfa8095a07f94c11b27a01`, fue la base exacta de la implementación de `R5-B`; su cierre registra `authorApproved=true` y `passClaimed=true` solo para el candidato final `a1d96746a42c5ba7fc83d8909647083f11616009`. Dos tracks de mantenimiento independientes parten del cierre publicado de `R3-X1`. `INPUT MAINTENANCE` (`maintenance/desktop-input-redefine-cancel-recovery`) está `PASS — AUTHOR APPROVED` (decisión autoral de 2026-09-29, [registro de cierre](../validation/maintenance_desktop_input_redefine_cancel_recovery_closeout_record.md)) sobre el candidato `a6f5c5fc21e8975794e483ed311abb241b8f9529`, tree `d01cd01e4cc3cd5965a2413ec94c7735b08d5115`, con FINAL `verification-9cce80aa09864ae886687ef88c794ee4` `ACCEPTED / COMPLETE` 40/40 (receipt `e633c952da9814f455ae73ff0e34d544e18bffe2ab7d360d2148fb06e7c5eaec`); `TD-DESKTOP-INPUT-REDEFINE-CANCEL-STRANDS-SUBMISSION` queda `RESOLVED — AUTHOR APPROVED` como reparación del ciclo de vida en la capa Desktop. `HISTORICAL-SUITE MAINTENANCE` (`maintenance/retire-orphaned-historical-verification-suites`, `OBS-ORPHANED-HISTORICAL-VERIFICATION-SUITES`) está `PASS — AUTHOR APPROVED` (decisión autoral de 2026-09-29, [registro de cierre](../validation/maintenance_retire_orphaned_historical_verification_suites_closeout_record.md)) sobre la reproducción lineal `2035131604bcad88207947070afae3815b1339b0`, tree `d37a11ccb697676bac1efa03a0156ff345107699`, del delta neto del candidato fuente aprobado `2f1b091e1427e99c777288015cef43bcfc7face7`, con equivalencia probada; clase `OPERATIONAL_VERIFICATION_INFRASTRUCTURE`, INFRA_UNIT `verification-777ed3c141b44c2985d38bda10ca46e1` 21/21 y STATIC `verification-1b0571a755d24eb283a653d052040cb0` `ACCEPTED / COMPLETE`. `phase-lifecycle.Tests.ps1` queda retirado como histórico. `GENERATED-STATE MAINTENANCE` (`maintenance/final-generated-state-historical-retirement`) está `PASS — AUTHOR APPROVED` (decisión autoral de 2026-09-30, [registro de cierre](../validation/maintenance_final_generated_state_historical_retirement_closeout_record.md)) sobre el candidato `d8a63d49cbe1cf47071639eac2e8abffd44d9537`, tree `ed0be0e7fc1d73ddc32fefa635841fa99537eb54`, con FINAL `verification-8fc55499eb4d4d50b06e57c43275077c` `ACCEPTED / COMPLETE` 41/41 (receipt `69feae5c4e0d07c3e2b24c4735183b83ec3e03e5441dba36cef7d53ed87893fb`): `generated-state.tests.ps1` queda retirado como histórico; `repository-generated-state.ps1` sigue vivo y cubierto por la hoja activa `infra.repository-generated-state` (`INFRA_UNIT`/`FINAL`); `verification-runtime.Tests.ps1` queda desacoplado y sin registrar. `OBS-ORPHANED-HISTORICAL-VERIFICATION-SUITES` queda `RESOLVED — AUTHOR APPROVED`. `PRE-G9B-R3-C1-U1` está `PASS — AUTHOR APPROVED` ([registro de cierre](../validation/pre_g9b_r3_c1_u1_closeout_record.md)). `PRE-G9B-R3-C1` está `PASS — AUTHOR APPROVED` ([registro de cierre](../validation/pre_g9b_r3_c1_closeout_record.md)). `PRE-G9B-R0`, `R1-R1`, `R2`, `R2-E0/E1` y `R3` están `PASS — AUTHOR APPROVED` y `R1` está `AUTHOR APPROVED FOR PROMOTION — RETAINED PRE-EXISTING BASELINE DEFECT`, con sus registros de cierre enlazados en el track `PRE-G9B-R`. Tras el cierre de `R3` ([registro de cierre](../validation/pre_g9b_r3_closeout_record.md)), el orden de ejecución elegido por el autor es `PRE-G9B-R3-C1` (rollback atómico y clausura de predecesores del portapapeles), `PRE-G9B-R3-C1-U1` (clausura constructiva ordinaria del portapapeles), `PRE-G9B-R3-X1` (extensión certificada de puntos de expresión), una eventual `PRE-G9B-R3-X2` (corrección del evaluador; solo planificación condicional) y después `PRE-G9B-R4`; cada fase exige una autorización autoral explícita con commit base exacto y ninguna está autorizada. `R5-A` y `R5-B` están `PASS — AUTHOR APPROVED`; `PRE-G9B-R6` (puerta de compatibilidad GGBScript) está `PASS — AUTHOR APPROVED` (decisión autoral de 2026-10-01, smoke autoral **PASS**, [registro de cierre](../validation/pre_g9b_r6_closeout_record.md)) sobre el candidato técnico `4333d032f2e3b309ef9a22913686609c951b6f52`, tree `a781559e72ce4b56f6d6b3b871689fcf4e893c78`, implementado desde la base exacta `e7401734b4ef76d8f79dd4b0535845304937e4f7` ([informe de candidato](../validation/pre_g9b_r6_candidate_report.md)); su descendiente documental `dd486b594a86b4853575e61e872d65325d05647e` (`D_R6_DOC`) solo reconcilia la redacción de la evidencia y no es un nuevo candidato técnico. `PRE-G9B-R6-plus` es `PLANNING PASS — AUTHOR APPROVED / PRODUCT IMPLEMENTATION NOT AUTHORIZED`: el autor definió su alcance el 2026-10-01 como refinamiento final de esta versión de GeoCeDG (capa de trabajo y barra de estado, superficie de exportación y autoridad única `ExportArea`, unidades de construcción y de presentación, exportadores 2D y de curvas semánticas, biblioteca GGT, cotas nativas, `IsoABorder`, orientación, memoria de autoría y ayuda) y aprobó el [plan del mini-track](../architecture/pre_g9b_r6_plus_minitrack_plan.md) (`PRE-G9B-R6-plus PLANNING = PASS — AUTHOR APPROVED`, [registro de cierre](../validation/pre_g9b_r6_plus_planning_closeout_record.md)) sobre el candidato `147dac8d838df9ee62c0ae9c4fa296b28b9b9b8f` reconciliado por `D_R6PLUS_PLAN` `af2aa1133620e49d68ac469ee8d10d273498cd95`; la aprobación cubre solo la planificación. `PRE-G9B-R6-plus-P0` (caracterización integrada y candidatos de diseño) fue autorizada por el autor el 2026-10-01 solo para caracterización y diseño, con su prompt canónico enmendado como contrato de ejecución y base el cierre de planificación publicado `babf20c7c03d0454e2da6760bf5d1fc3fa546f6b` (tree `3f7abded9163324a3142ad7446fb4e6c85407809`), y está `PASS — AUTHOR APPROVED` (decisión autoral de 2026-10-02 sobre el candidato `T_R6PLUS_P0` `6b7fd5de343b6556b384e71a9345907e7944d1e5`; [informe de candidato](../validation/pre_g9b_r6_plus_p0_characterization_design_candidate_report.md), [registro de cierre](../validation/pre_g9b_r6_plus_p0_closeout_record.md)), sin implementación de producto; sus candidatos de diseño siguen siendo candidatos y sus decisiones autorales abiertas siguen abiertas; por decisión autoral de 2026-10-02 ([registro de decisiones autorales de `A`](../validation/pre_g9b_r6_plus_a_author_decisions_record.md)), `A` queda dividida en `A-1` (espacio de trabajo de capas con estado de sesión; clase `INTEGRATED_PHASE`) y `A-2` (ampliación del dominio a `0..99` y persistencia de las capas ocultas; clase `GLOBAL_IMPACT`); el orden operativo elegido por el autor es `A-1` → `B` → `D0` → `D1` → `A-2` → `C` → `E1` → `E2` → `E3` → `F1` → `F2` → `F3` → `G`, ampliado el 2026-10-03 con `F3` antes de `G` (no es una dependencia: `D0` es técnicamente independiente y puede programarse en paralelo con `A-1` o `B`); la siguiente subfase es `A-1`, con [prompt canónico preparado](../../.github/prompts/tasks/pre-g9b-r6-plus-a1-layer-workspace-session.prompt.md) sobre la base exacta `562e2bb1e77b249b9c97c2e6e06e8b123d6de900`, tree `9f578093f2f3cba481f5630fe827fd3ef08cff61`, cuyo paquete documental de preparación está `PASS — AUTHOR APPROVED` (decisión autoral de 2026-10-02 sobre `T_R6PLUS_A1_PROMPT` `3c5aba19b2efd4b65d6f7b7deba6d3b19611630b`, tree `2b6242d805420fad0c48c7ca8c8f338219e4c78c`; [registro de cierre](../validation/pre_g9b_r6_plus_a1_prompt_closeout_record.md)); `A-1` fue autorizada por el autor el 2026-10-02 para implementación y verificación técnica sobre la base exacta `069c7a03da92f2c30f015815a0aa278e7356b356` (tree `707c0b557ed93de3aaf4fea7d76bb643fb20411a`) y está `PASS — AUTHOR APPROVED` (decisión autoral de 2026-10-02, smoke autoral **PASS**, sobre `T_R6PLUS_A1` `2a71133ad622e18e9963b04a466a92665a784722`, tree `e9bf297f4307b8ab027c64b6e791870ac1d55e93`; [informe de candidato](../validation/pre_g9b_r6_plus_a1_candidate_report.md), [registro de cierre](../validation/pre_g9b_r6_plus_a1_closeout_record.md)); `B` tuvo [prompt canónico preparado](../../.github/prompts/tasks/pre-g9b-r6-plus-b-export-surface-and-export-area.prompt.md) sobre la base exacta `d32ad608ba8821bc18c9d4dc783c1b700a165ff2`, tree `9b123be7ed8c7176b5a7e19f74be5946f0164c8b`, y las decisiones autorales `AQ-X1`–`AQ-X7` de 2026-10-02 en el [registro de decisiones autorales de `B`](../validation/pre_g9b_r6_plus_b_author_decisions_record.md): prompt `AUTHORIZED` (enmendado el 2026-10-02 como contrato de ejecución, con las resoluciones autorales de las paradas de `DQ-B8` y de la caracterización), clase propuesta por el autor `INTEGRATED_PHASE` (`PHASE` registrada + `INTEGRATION`), cuyo paquete documental de preparación `PASS — AUTHOR APPROVED` (decisión autoral de 2026-10-02 sobre `T_R6PLUS_B_PROMPT` `7e00e451167b0d915b061655c478c2faac99e51c`, tree `2f1b535ed593508f3471b8d9944231024652a2b9`, con las disposiciones autorales sobre `DQ-B1`–`DQ-B9`, que prevalecen sobre los defaults del prompt; [registro de cierre](../validation/pre_g9b_r6_plus_b_prompt_closeout_record.md)); la implementación de `PRE-G9B-R6-plus-B` fue autorizada por el autor el 2026-10-02 sobre la base exacta `f6194f09358de9c5f8ac5051c31b3a9dc8a9491b` (tree `9ac09c5371bce7d9b093541f232b43464073118b`) y está `PASS — AUTHOR APPROVED` (decisión autoral de 2026-10-02, smoke autoral **PASS**, sobre `T_R6PLUS_B` `848206c413eb4f78694c9149e153f6e867eb9525`, tree `b611506131b3d751627f87a31e3f3502e7ea6810`; `PHASE` `verification-7f186595655b4640beb14fcaeb9f5c39` e `INTEGRATION` `verification-fea933f1c0344f5f95830aab1bc80f2d` `ACCEPTED / COMPLETE`; [informe de candidato](../validation/pre_g9b_r6_plus_b_candidate_report.md), [registro de cierre](../validation/pre_g9b_r6_plus_b_closeout_record.md)); `D0` (diseño normativo del sistema de unidades) está `PASS — AUTHOR APPROVED` (decisión autoral de 2026-10-02 sobre `T_R6PLUS_D0` `8383a153dc2228fc08b4e00a0c92ef8025608916`, tree `442e27fcafea223af426b4ee65102a8a5d90be8c`; `STATIC` `verification-1e336856b96b41b5b0dd41ae58556af0` `ACCEPTED / COMPLETE`; [registro de cierre](../validation/pre_g9b_r6_plus_d0_closeout_record.md)) y la siguiente subfase operativa es `D1` (implementación de unidades e integración en la barra de estado), `PREPARED — NOT AUTHORIZED` ([prompt canónico](../../.github/prompts/tasks/pre-g9b-r6-plus-d1-unit-system-implementation-and-status.prompt.md) preparado sobre `3268f9b99d20c5d9cf62f25d8066ee0a8e47765c`, tree `83b32b6cb579dc28162f990160c3eef0b1928be6`; decisiones autorales de la instrucción de preparación de 2026-10-02 en el [registro](../validation/pre_g9b_r6_plus_d1_author_decisions_record.md); clase `GLOBAL_IMPACT` congelada por el autor, aceptación futura `FINAL`; implementación no autorizada); historial de `D0`: ([prompt canónico](../../.github/prompts/tasks/pre-g9b-r6-plus-d0-normative-unit-system-design.prompt.md) `AUTHORIZED`, preparado sobre `0ef616bb7bb8efd3e4f19762f38936ff4742d1c3`, tree `be7ef7acbc3503002f3dac2bc33f047795f7a644`; decisiones autorales `AQ-U2`–`AQ-U6` de 2026-10-02 en el [registro](../validation/pre_g9b_r6_plus_d0_author_decisions_record.md); paquete de preparación `PASS — AUTHOR APPROVED` con las disposiciones `DQ-D0-1`–`DQ-D0-13` en el [registro de cierre y autorización](../validation/pre_g9b_r6_plus_d0_prompt_closeout_record.md); ejecución autorizada por el autor el 2026-10-02 sobre el paquete no publicado `8814468101e3caef45d9f6cbad4bf563523c3478`, tree `edbe623604330e62db11ff3d3b05b7d73671dbd0`; [informe de candidato](../validation/pre_g9b_r6_plus_d0_candidate_report.md); [ADR 0032](../adr/0032-unit-system-semantics-and-persistence-ownership.md) `ACCEPTED — AUTHOR APPROVED`; [especificación del sistema de unidades](../../geocedg/specs/units/unit-system.md) `NORMATIVE / AUTHOR APPROVED`); `PRE-G9B-R6-plus-D1` está `PASS — AUTHOR APPROVED — PUBLISHED` (decisión autoral de 2026-10-03, smoke autoral **PASS**, sobre `T_R6PLUS_D1` `6e1d845902f534b9d45b533ac265089cbc01e689`, tree `3eb4ca454f22fb596fc1972552db2ab9e359d24b`; `FINAL` `verification-9cf1a0af85fd42abada05105aacf3d89` `ACCEPTED / COMPLETE`; [registro de cierre](../validation/pre_g9b_r6_plus_d1_closeout_record.md)); la deuda `DEBT-R6PLUS-FILE-INSERT-SURFACE`, registrada en ese cierre, queda asignada por decisión autoral de planificación de 2026-10-03 a la nueva subfase `PRE-G9B-R6-plus-F3` (superficie Archivo → Insertar y compatibilidad de inserción de documentos; [registro de decisiones autorales de `F3`](../validation/pre_g9b_r6_plus_f3_author_decisions_record.md)), `PLANNED — AUTHOR APPROVED — PUBLISHED — IMPLEMENTATION NOT AUTHORIZED` (planificación aprobada por el autor el 2026-10-03 y publicada con la cadena de `A-2`, [registro de cierre y autorización de `A-2`](../validation/pre_g9b_r6_plus_a2_prompt_closeout_record.md)), con clase planificada `INTEGRATED_PHASE` (`PHASE` registrada + `INTEGRATION`), dependencia dura `D1` → `F3` y cierre obligatorio antes del cierre global de `PRE-G9B-R6-plus`; la última subfase cerrada es `A-2`: su [prompt canónico](../../.github/prompts/tasks/pre-g9b-r6-plus-a2-layer-domain-and-hidden-layer-persistence.prompt.md) se preparó sobre el commit local de planificación de `F3` `f467eb4563de7a7eb162da1b74954f9f847fa9d3`, tree `ece51c96117d6cbd55bc200d29c5240686516da9`, sobre `P_R6PLUS_D1` (decisiones autorales de la instrucción de preparación de 2026-10-03 en el [registro](../validation/pre_g9b_r6_plus_a2_author_decisions_record.md); [informe de caracterización](../validation/pre_g9b_r6_plus_a2_preparation_characterization_report.md)); su paquete de preparación está `PASS — AUTHOR APPROVED` (decisión autoral de 2026-10-03 sobre `T_R6PLUS_A2_PROMPT` `0e50626f70107376e691df6dea7bfcfe06de5c0a`, tree `fefc57cece8090941ad0ac16098e58a679a290ec`, con las disposiciones `DQ-A2-1`–`DQ-A2-11`, entre ellas `AQ-L7(3)` como `DQ-A2-1`; [registro de cierre y autorización](../validation/pre_g9b_r6_plus_a2_prompt_closeout_record.md)); `A-2` fue autorizada por el autor el 2026-10-03 para implementación (clase `GLOBAL_IMPACT` congelada, aceptación `FINAL`; prompt `AUTHORIZED FOR IMPLEMENTATION` en `bc7436e8d4eb8c35c9bec7ab107c7fc13f63f67c`) y está `PASS — AUTHOR APPROVED — PUBLISHED` (decisión autoral de 2026-10-04, smoke autoral **PASS**, sobre `T_R6PLUS_A2` `06a2ea6b4523a71f9f84fefca39e7d3b2b717e64`, tree `a05d84fd0e4ddcff27e15b2e09757ae28d36debb`; `FINAL` `verification-814f89fabe834b78ad29f08d78729081` `ACCEPTED / COMPLETE`; [registro de cierre](../validation/pre_g9b_r6_plus_a2_closeout_record.md); revisión 3 sobre `c1c08e9016c7c52446a3b6cd51856cdf7e67e20d`, cuyo `FINAL` `verification-e81bd96094fc47f080a3b234448834a9` queda como evidencia histórica de ese candidato: un `File → New` completado es la línea base guardada, corrección focal autorizada por el autor del defecto preexistente `OBS-R6PLUS-NEW-DOCUMENT-PREFERENCE-NUMERIC-SAVE-PROMPT`, reproducido en `P_R6PLUS_D1` `2941ddf2` y no causado por `A-2`; quedan registradas sin implementar `OBS-R6PLUS-EXPORT-PREVIEW-ABSENT` (no probada como regresión de `A-2`; a caracterizar antes o durante `C`) y la mejora `ENH-R6PLUS-WORKING-LAYER-DIRECT-ENTRY` (propietario preferente `F2`; implementación no autorizada); revisión 2 tras la caracterización focal de las rutas Base64 y URL no nativas sobre `e3cbdc60743b9f91490f7bb6a80f789d87a8f814`, cuyo `FINAL` `verification-b7942a8be41c44728a1a6b6289ecf08a` queda como evidencia histórica de ese candidato: esas sustituciones completas del documento confirman ahora las capas ocultas del documento cargado; la observación `OBS-R6PLUS-NONNATIVE-DOCUMENT-REPLACEMENT-SESSION-RESET` queda registrada, sin corregir y pendiente de disposición antes del cierre global de `PRE-G9B-R6-plus`; [informe de candidato](../validation/pre_g9b_r6_plus_a2_candidate_report.md)); `PRE-G9B-R6-plus-C` está `PASS — AUTHOR APPROVED — PUBLISHED` (decisión autoral de 2026-10-06 sobre `T_R6PLUS_C` `6248bf0fc4208540de09d26a7755d4163055ac76`, revisión 1; smoke autoral `PASS WITH ACCEPTED PRE-EXISTING DEBT`; deuda previa aceptada `OBS-R6PLUS-CLASSIC-PICTURE-DIALOG-OFF-EDT` (diálogo vacío y bloqueo del diagnóstico Classic reproducidos por el autor; previa, no causada por `C`, no bloqueante para `C`, diferida a una actividad posterior a `C` con su propia caracterización y autorización, no autorizada; sin cambios en código Classic ni upstream; la aceptación de `C` no implica que el defecto esté resuelto); [registro de cierre](../validation/pre_g9b_r6_plus_c_closeout_record.md); [informe de candidato](../validation/pre_g9b_r6_plus_c_candidate_report.md)); en el cierre de `C` (2026-10-06), ninguna subfase posterior (`E1`, `E2`, `E3`, `F1`, `F2`, `F3`, `G`) estaba autorizada, ni tampoco la actividad posterior a `C` sobre `OBS-R6PLUS-CLASSIC-PICTURE-DIALOG-OFF-EDT`. `R7` sigue `DESIGNED — NOT AUTHORIZED` y queda bloqueada hasta que `PRE-G9B-R6-plus` esté `PASS — AUTHOR APPROVED`. No se presupone que la siguiente implementación sea G9B. La publicación efectiva, el tag y cualquier release siguen requiriendo una disposición autoral separada. Contactos COMMERCIAL-A/OpenGeoProver, distribución comercial, marca figurativa, G9B, G9C, G9U2, G12 y G10 productivo permanecen no autorizados. Estado actual (reconciliado por G el 2026-10-14): todos los predecesores duros de `G` están cerrados y publicados y `F4` también; la implementación de `PRE-G9B-R6-plus-G` está autorizada sobre la base exacta publicada `ceb5a7e9`; la siguiente puerta es la revisión autoral del candidato técnico de `G` y las disposiciones autorales exigidas antes del cierre global de `PRE-G9B-R6-plus`. Estado actual (reconciliado por `PRE-G9B-R7` el 2026-10-15): `PRE-G9B-R6-plus` está `PASS — AUTHOR APPROVED — PUBLISHED` (`main` `b9bdb1e1`); `PRE-G9B-R7` está `PASS — AUTHOR APPROVED` (cierre documental de 2026-10-15, aún sin publicar; [registro de cierre](../validation/pre_g9b_r7_closeout_record.md)); la siguiente puerta es una decisión autoral separada de priorización y autorización del roadmap, sin fase productiva preseleccionada (posibles: corrección acotada de deudas retenidas, mantenimiento documental normativo, preparación de G11/G12/G15, preparación de G9B o un proceso de release NC decidido aparte; ninguna autorizada); G9B no está autorizada y no sigue automáticamente a `PRE-G9B-R7`. Estado actual (reconciliado por `PRE-G9B-CU0` el 2026-10-19): `PRE-G9B-R7` está publicado (`main` `372da89f`, etiqueta `geocedg-pre-g9b-r7-pass`, 2026-10-15) y `main` = `48a0775e` (corrección del puente del libro, 2026-10-16, sin etiqueta); el autor aprobó el marco del track `PRE-G9B-CU` con enmiendas y autorizó solo `PRE-G9B-CU0`; la siguiente puerta es la revisión autoral del candidato `PRE-G9B-CU0` y las decisiones necesarias para autorizar `PRE-G9B-CU1` ([hoja de decisiones](../validation/pre_g9b_cu0_author_decision_sheet.md)); G9B sigue sin autorizar. Estado actual (reconciliado por el cierre de `PRE-G9B-CU0` el 2026-10-20): `PRE-G9B-CU0` está `PASS — AUTHOR APPROVED` ([registro de cierre](../validation/pre_g9b_cu0_closeout_record.md)); la preparación normativa y técnica de `PRE-G9B-CU1` está autorizada sin implementación productiva; la siguiente puerta es la revisión autoral de esa preparación, la aprobación de la política métrica revisada y la autorización expresa de la implementación de `CU1` sobre un commit base exacto; `CU2`–`CU10` y G9B siguen sin autorizar. Estado actual (reconciliado por la implementación de `PRE-G9B-CU1` el 2026-10-20): la arquitectura métrica de `CU1` está aprobada con las precisiones N1–N5 y su implementación está autorizada sobre la base exacta `e66ae4c0`; la siguiente puerta es la revisión autoral del candidato correctivo de `CU1` `143f5d37`, verificado como `INTEGRATED_PHASE` (decisión D-CU1-R6: corrección de la prueba ISO A); `CU2`–`CU10` y G9B siguen sin autorizar. Estado actual (reconciliado por el cierre de `PRE-G9B-CU1` el 2026-10-20): `PRE-G9B-CU1` está `PASS — AUTHOR APPROVED` ([registro de cierre](../validation/pre_g9b_cu1_closeout_record.md)); la preparación arquitectónica, normativa y técnica de `PRE-G9B-CU2` está autorizada sin implementación; la siguiente puerta es la revisión autoral del candidato de preparación de `CU2` y de sus decisiones arquitectónicas; `CU3`–`CU10`, G9B y la promoción a `main` siguen sin autorizar. Estado actual (preparación de `PRE-G9B-CU2`, 2026-10-20): el candidato de preparación está ejecutado ([informe](../validation/pre_g9b_cu2_preparation_candidate_report.md)); la siguiente puerta es la decisión autoral sobre la arquitectura de `CU2` (D-CU2-1 a D-CU2-11 y E-1 a E-3 de la [hoja de decisiones](../validation/pre_g9b_cu2_author_decision_sheet.md)) y la autorización expresa de su implementación sobre un commit base exacto (D-CU2-12 a D-CU2-15); la implementación de `CU2`, `CU3`–`CU10`, G9B y la promoción a `main` siguen sin autorizar. Estado actual (aprobación de la arquitectura de `PRE-G9B-CU2`, 2026-10-21): la arquitectura de `CU2` está `AUTHOR APPROVED` con la precisión D-CU2-20-R y su implementación está autorizada, condicionada, sobre `070af6f9` ([registro de aprobación](../validation/pre_g9b_cu2_author_architecture_approval_record.md)); la siguiente puerta es la revisión autoral del candidato técnico congelado de `CU2`, con su verificación `INTEGRATED_PHASE`, la prueba manual y las decisiones D-CU2-T13-R1 a D-CU2-T13-R3 del [registro de verificación](../validation/pre_g9b_cu2_verification_record.md); la publicación del candidato, `CU3`–`CU10`, G9B y la promoción a `main` siguen sin autorizar. Estado actual (descendiente correctivo de `PRE-G9B-CU2`, 2026-10-23): las decisiones D-CU2-T13-R1, D-CU2-T13-R2, D-CU2-T13-R4, D-CU2-T13-R6 y D-CU2-T13-R7 y el mandato autoral de autonomía correctiva controlada se han aplicado en la rama local `phase/pre-g9b-cu2-corrective`; la resolución autoral consolidada de 2026-10-23 aprobó las doce decisiones de nivel C (C-1 a C-12). Estado actual (cierre de `PRE-G9B-CU2`, 2026-10-24): `CU2` está `PASS — AUTHOR APPROVED` ([registro de cierre de `CU2`](../validation/pre_g9b_cu2_closeout_record.md)) e integrado en `main` con su cierre; la siguiente puerta es una decisión autoral nueva sobre la fase siguiente; `CU3`–`CU10` y G9B siguen sin autorizar, y no hay releases ni paquetes de redistribución autorizados

## 19. Riesgos principales

### Licencias de activos

**Riesgo:** creer que todo el producto está cubierto por EUPL.
**Control:** matriz por componente y recursos propios.

### Divergencia upstream

**Riesgo:** cambios masivos dificultan fusionar GeoGebra.
**Control:** perfil separado, parches mínimos y sincronización aislada.

### `Locus` convertido en polilínea refinada

**Riesgo:** mejorar solo la densidad de muestras sin corregir semántica.
**Control:** separar definición, evaluator, métrica y render.

### Exactitud declarada indebidamente

**Riesgo:** llamar exacta a una longitud numérica.
**Control:** clasificación y estimación de error.

### Herramientas heredadas permanentes

**Riesgo:** convertir scripts de investigación en API.
**Control:** estados de madurez y laboratorio.

### Lógica geométrica en DXF o workbench

**Riesgo:** duplicar el kernel.
**Control:** DTO de solo lectura y servicios clientes.

### Asociación espacial inferida de forma frágil

**Riesgo:** vincular objetos por etiquetas, orden de creación o proximidad visual.
**Control:** identificadores estables, `ProjectionBinding` tipado y serialización versionada.

### Proyecciones canónicas declaradas sin suficiencia

**Riesgo:** aceptar dos vistas aunque una o ambas pierdan información esencial.
**Control:** esquemas por tipo, predicados de no degeneración y certificado dinámico.

### B-Rep CAD introducida como autoridad

**Riesgo:** perder la construcción CeDG al copiar una representación sólida opaca.
**Control:** frontera proyectiva ligada a primitivas, superficies, caras, proyecciones y dependencias.

### Confusión entre capa, visibilidad y existencia

**Riesgo:** ocultar un objeto y tratarlo como geométricamente inexistente, o usar capas para resolver ocultaciones.
**Control:** estados separados y servicios distintos.

### Optimización de rendimiento sin línea base

**Riesgo:** complejidad y errores sin mejora demostrable.
**Control:** benchmarks desde G0 y perfiles antes de cada cambio de rendimiento.

### Estudio externo que duplica autoridad geométrica

**Riesgo:** reconstruir geometría, validez o dependencias en Python, DSL o
workbench y divergir del `Construction`.
**Control:** evaluación compartida sobre el DAG normal, referencias durables y
clientes sin segundo grafo.

### Garantía de estudio exagerada

**Riesgo:** presentar un candidato factible, una muestra o convergencia local
como prueba de factibilidad continua u óptimo global.
**Control:** ejes separados de validez, factibilidad, terminación, cobertura y
garantía; `GLOBAL_OPTIMUM_ESTABLISHED` solo con evidencia independiente.

### Prompt files divergentes

**Riesgo:** varias copias de las mismas reglas.
**Control:** `.github/prompts` canónico y `tools/agent` como autoridad ejecutable.

---

## 20. Resultados esperados por hitos

### G2, cerrado como `PASS`

GeoCeDG alcanzó en G2:

- arrancar como producto separado;
- mostrar su interfaz CeDG;
- conservar acceso de diagnóstico a Classic;
- usar recursos identificados y controlados;
- cargar funciones experimentales sin hacerlas permanentes;
- compilar y probarse de forma reproducible;
- mantener el kernel geométrico upstream sin cambios semánticos;
- una base preparada para abordar packaging, DXF y Locus V2; packaging y DXF se
  materializaron posteriormente en G4 y G5.

Ese estado constituyó la primera plataforma propia CeDG, todavía sin semántica
espacial nativa. G3–G5 ampliaron la plataforma sin iniciar esa semántica.

### Objetivo pendiente al cerrar G9

GeoCeDG deberá además:

- representar un objeto 3D mediante identidad semántica estable;
- mantener vinculadas sus proyecciones definitorias, derivadas y auxiliares;
- certificar si las proyecciones canónicas son suficientes y no degeneradas;
- reconstruir y reproyectar primitivas;
- representar objetos compuestos mediante primitivas, superficies, caras y relaciones orientadas;
- serializar esas relaciones y mantenerlas en el grafo de dependencias;
- diagnosticar ambigüedad, contradicción y degeneración.

Este es el hito que habilita un DSL verdaderamente 3D.

### Objetivo pendiente al cerrar G16

La plataforma deberá añadir:

- DSL 3D y workbench clientes del kernel;
- estudios geométrico-funcionales con análisis directo, diseño inverso,
  optimización acotada y garantías conservadoras;
- capas técnicas y estados de vista;
- navegación y escalas extendidas;
- visibilidad geométrica en proyecciones;
- representación 3D derivada;
- publicación PDF/SVG con tamaño físico y escala controlados;
- rendimiento medido y mejorado sobre benchmarks canónicos.

## 2026-11-02 — Cierre autoral M08-S-R2 (sucesión de estado)

PRE-G9B-CU7-I1-M08-S-R2 — PASS — AUTHOR APPROVED sobre
86438edabaed06a6509c1be37cf06278941e0e46, árbol 96e90172201440739bfe8afb503059379c70ff70.
Dictamen independiente FAVORABLE y smoke manual autoral FAVORABLE comunicado el 2026-11-02;
no se atribuyen comprobaciones individuales no documentadas al smoke.
Registro canónico: docs/validation/pre_g9b_cu7_i1_m08s_r2_closeout_record.md.
La conciliación normativa se adopta por enmiendas fechadas de ADR 0019/0041 y contrato M08;
las declaraciones anteriores de pendiente/no autorizado conservan su contexto histórico.
CU7 no está cerrado. M08-D y M09 no están implementados por este cierre; M09 sigue bloqueado
por sus puertas transaccionales específicas. I2G/I3, arrastre general y restricción configurable
de ramas/componentes requieren autorización independiente. CU10, deuda científica de tangencias
y obligaciones editoriales se conservan; libro intacto.
Siguiente puerta: decisión autoral de priorización. I2a/I2b es candidato pendiente de demostrar
atomicidad, cierre completo, identidad, vigencia y persistencia; no autorizado para reanudación.
M08-D exige correspondencia dinámica propia; no se inicia automáticamente ningún incremento.
## 2026-11-02 — Nueva dirección autoral CU7; candidato de creación

Se conserva M08-S-R2 como PASS — AUTHOR APPROVED. Se difiere M08-D afín por decisión
expresa y se fija como única ampliación funcional candidata de CU7 la creación de puntos
mediante clic o referencia Q, persistiendo una dirección forward sin Q como padre nuevo.
M09/I2a/I2b, I2G e I3 permanecen diferidos por sus precondiciones registradas; no se
reanuda su implementación ni investigación profunda. El arrastre general sigue como
DEBT-CU7-GENERAL-LOCUS-V2-POINT-DRAG, no bloqueante de la creación salvo dependencia
imprescindible demostrada. CU10, integración de guía/E1 y deuda científica se conservan.

La continuación distingue integrar clic con los criterios aprobados R6/R2/H1 de una
admisión nueva sin C1. La segunda exige decisión normativa, no se habilita mediante
confirmación. El [candidato](../validation/pre_g9b_cu7_general_creation_candidate_report.md)
propone el alcance reducido y su smoke/revisión; no registra PASS global, reducción
adoptada, publicación ni aprobación de la implementación candidata. Las condiciones y
textos exactos de la decisión nueva están en el documento normativo candidato enlazado.

## 2026-11-19 — GeoCeDG 1.2.0 publicada y mantenimiento correctivo posterior

Registro aditivo. No altera fechas, aprobaciones ni resultados de las fases anteriores; las
filas y secciones previas conservan el estado que tenían en su fecha.

GeoCeDG 1.2.0 es una versión pública ya publicada. Su etiqueta anotada `v1.2.0` (objeto
`e7a16a3e23504fb3d7a00989e0b9b3129a989cd4`) apunta al commit
`4f6a0a9e3ae25702c8c43fef287bf5881e0cb24e`, árbol `ab96f99ad2cfe423e40a0229b0b2f415e02fdff0`.
El mensaje de la etiqueta declara la fecha de versión designada por el autor, 2026-11-16,
`PASS — AUTHOR APPROVED` y distribución binaria solo PROFILE NC.

Mantenimiento correctivo posterior a 1.2.0 — interacción con puntos sobre Locus V2 —
**PASS — AUTHOR APPROVED** (decisión autoral de 2026-11-19, smoke manual
`PASS — AUTHOR REPORTED`) sobre `335755b2090871b6c36b100de17a1535f96c6016`, árbol
`c82c0857472c2eccf4ad9b8054fcdfa8d7568046`. No es una fase de producto ni una versión.
El 2026-11-19 se integró en `main` por fast-forward directo desde `4f6a0a9e3`, sin PR y sin
forzar. El autor aprobó también las enmiendas normativas A1–A3 de ese mantenimiento.
[Registro de cierre](../validation/geocedg_1_2_0_post_release_locus_v2_point_interaction_closeout_record.md).

El estado publicado de 1.2.0 y el estado más reciente de `main` son distintos: `v1.2.0`
sigue en `4f6a0a9e3` y `main` contiene además el mantenimiento. No se ha creado ninguna
versión, etiqueta ni release nueva y la aplicación sigue declarando la versión 1.2.0. Las
limitaciones residuales del registro de cierre son no bloqueantes. Este registro no
autoriza ni inicia ninguna fase, y el libro queda intacto.

## 2026-11-20 — GeoCeDG 1.2.1 publicada

Registro aditivo. No altera fechas, aprobaciones ni resultados anteriores; el registro del
2026-11-19 y el expediente de 1.2.0 conservan el estado que tenían en su fecha.

Por autorización expresa del autor del 2026-11-20 se publicó GeoCeDG 1.2.1 — Locus V2
Maintenance Update, versión correctiva de 1.2.0 sin nuevas funcionalidades:

- Candidato: commit `4267cff35129ea743d911a61e97b3d189d66e4d2`, árbol
  `bb7adf0653d7d89a77259d41b8b149c7db4cb407`, hijo directo de `bbeb963e6`. Solo cambia la
  versión en `packaging/windows/package.yml` (1.2.1, fecha 2026-11-20), sus dos pines de
  contrato estático, las cuatro pruebas Desktop que fijan la versión vigente y las
  referencias de versión actual de las guías ES/EN. Sin cambios de geometría, algoritmos,
  serialización, dependencias ni `upgrade_uuid`.
- Verificación del candidato: `STATIC` `verification-b6a49aeebfd34b26a459a6d88ed3fcd4` y
  `PACKAGING` con toolchain y artefactos `verification-8d3387ecfe11445d845c7435ba7c39d4`,
  ambas `ACCEPTED / COMPLETE`. No se ejecutó `FINAL`: el contrato vigente de
  `verification-levels.md` no lo exige para una release.
- Paquetes NC construidos desde el candidato limpio en
  `artifacts/packaging/windows-1.2.1-nc`: ZIP
  `0fbcdbbb920ae2b8f37a01220a829fd17a7403a7338f7be18192802f64ba0cef`, MSI
  `76131c289646c9d21d46c361ae1664b5265c3521fcdd61e2c2f23d3caae62e9d`, EXE
  `f90ea7699f8dd5716901631f01653985b0509d58bce16e38d39488c7a60d2564`.
- `main` avanzó de `bbeb963e6` a `4267cff35` por fast-forward directo sin PR ni forzado;
  GitHub informó del bypass de las reglas «Changes must be made through a pull request» y
  «Cannot change this locked branch».
- Etiqueta anotada `v1.2.1`, objeto `085d71439784512e1ff6011cfeaf51e66be79519`, y
  [release](https://github.com/mpradovelasco/GeoCeDG/releases/tag/v1.2.1) con los tres
  paquetes, sumas SHA-256, manifiesto, SBOM, inventario de componentes y aviso NC; los
  digests publicados coinciden con los locales.

`v1.2.0` y su release no cambian. La existencia de `v1.2.1` no cambia el baseline técnico
del libro, que se decidirá en su propio repositorio. Este registro no autoriza ni inicia
ninguna fase.

## 2026-11-20 — Reconciliación documental 1.2.x y referencias tipadas del puente del libro

Registro aditivo, por instrucción autoral del 2026-11-20 («Autorización autoral de
reconciliación, adopción de baseline 1.2.1 y preparación editorial científica»). No altera
fechas, aprobaciones ni resultados anteriores y no autoriza ni inicia ninguna fase.

- La [disposición sucesora](../validation/geocedg_1_2_x_publication_status_disposition.md)
  reúne la relación entre R13, la continuación correctiva, la publicación de 1.2.0, el
  mantenimiento de Locus V2 y la publicación de 1.2.1, y los datos que siguen sin
  establecerse. R13 conserva su resultado: 265 casos, 262 aprobados y tres fallidos, trece
  rondas consumidas.
- El cierre de `PRE-G9B-CU10` está integrado en `main`: `39f40e7b860bd3758a32a949996d36b10b7fae57`
  es ancestro de `4fc0343a1`, de `v1.2.0` y de `v1.2.1`. La fecha y las condiciones de ese
  avance constan en una auditoría local no versionada y no se reautentican aquí. El
  registro de cierre de CU10 conserva su texto «PUBLICATION — PENDING EXACT-COMMIT
  AUTHORIZATION» como estado de su fecha.
- La fila «Siguiente puerta» de la cabecera declara el estado vigente y conserva a
  continuación la disposición anterior.
- El puente del libro (`tools/book/book-worktree.ps1`) distingue dos tipos de referencia
  técnica: `PHASE_CHECKPOINT` (etiqueta anotada `geocedg-*-pass`) y `PUBLIC_RELEASE`
  (etiqueta anotada `vMAJOR.MINOR.PATCH` con [registro de release](../releases/README.md)).
  Los registros de `v1.2.0` y `v1.2.1` describen cada publicación sin declarar por sí
  mismos un éxito técnico. No se crean etiquetas de aprobación para versiones públicas.
  La aceptación de una referencia como baseline técnico del libro se decide y se registra
  en su propio repositorio.

## 2026-11-20 — Publicación de la reconciliación 1.2.x y del puente con referencias tipadas

Registro aditivo de hechos de publicación. No altera fechas, aprobaciones ni resultados
anteriores, no cambia código, especificaciones ni contratos de verificación, y no autoriza
ni inicia ninguna fase.

- El autor autorizó por SHA exacto, el 2026-11-20, el avance de `main` a
  `2971e75df7b8ef0c34cdc116bdeaf1a519e30601` (tree
  `df7f65b13ab8ab54a3588c2d9fc8402dc501141e`). El avance fue un fast-forward sin forzar
  desde `01aacee074b117f270c05e098d17342b3ad59b35` y publicó dos commits:
  `763cff0931630d96be9cacafb4ddd3c2dc240690` (referencias tipadas del puente y registros
  de release) y `2971e75df7b8ef0c34cdc116bdeaf1a519e30601` (disposición sucesora 1.2.x).
- GitHub informó «Bypassed rule violations for refs/heads/main»: «Changes must be made
  through a pull request» y «Cannot change this locked branch». El avance se aceptó.
- No se creó ni se movió ninguna etiqueta. `v1.2.1` sigue en el objeto
  `085d71439784512e1ff6011cfeaf51e66be79519` y `geocedg-pre-g9b-r7-pass` en
  `a93e4946e296363b02e9190df13534996c8b5437`.
- Evidencia previa sobre `2971e75d`: `STATIC` `ACCEPTED / COMPLETE` y los fixtures del
  puente con código 0. No se ejecutaron `PHASE`, `INTEGRATION`, `FINAL` ni `PACKAGING` para
  esta operación documental y de herramienta.
- Con el puente publicado, `tools/book/book-worktree.ps1 -Action BaselineCandidate
  -ReferenceTag v1.2.1` se ejecutó dos veces. Ambas resolvieron `PUBLIC_RELEASE:v1.2.1` en
  `4267cff35129ea743d911a61e97b3d189d66e4d2`, con huella
  `5498af046a0c84f365368c82c9c1d06fad12cbc5c96987d944866c3a3f0e5da4`, y produjeron una
  candidata idéntica, SHA-256
  `68acc857076ddc1c14a4ce165fec3af9f6d30f671b3b6d814296fc37ac46cb31`. Las candidatas son
  evidencia local no versionada.
- El repositorio del libro registró por decisión autoral GeoCeDG 1.2.1 como baseline
  técnico editorial y publicó ese registro el mismo día, por autorización de SHA exacto,
  en su `main` `7736b71ef0980ccb3fcb1111e27133a7970ee63a`. Desde entonces el puente
  informa `ALIGNED`. La autoridad de ese registro es del repositorio del libro; aquí
  solo se anota el hecho.
- `main` queda tres commits por delante de `v1.2.1`, sin cambios de producto: el registro
  de publicación de 1.2.1 y los dos commits anteriores.

## 2026-11-21 — Requisito registrado para la línea futura de B-splines, representaciones derivadas y DXF

Registro aditivo por decisión autoral de 2026-11-21 (punto P3 de la revisión normativa del
uso condicionado de Locus V2). No altera fechas, aprobaciones ni resultados anteriores, y no
abre, autoriza ni inicia ninguna fase o subfase.

La exportación geométrica semántica de las regiones condicionadas de Locus V2 (evidencia de
naturaleza `NUMERICAL_UNDER_HYPOTHESES`; ADR 0042, propuesto y pendiente de aprobación
autoral) queda fuera del objetivo GeoCeDG 1.2.2: DXF y LaTeX semántico las omiten con
diagnóstico explícito, y las exportaciones de imagen de una vista exportan lo que la vista
muestra. Queda registrada como requisito de la línea futura que reúna B-splines y otras
representaciones derivadas, importación DXF y exportación DXF extendida, es decir, la
«subfase separada» que la nota de `PRE-G9B-S1` reserva para un nuevo contrato de fidelidad o
una entidad DXF `SPLINE`. Condiciones fijadas por el autor para esa línea (decisión D-V4):

- conservación de la calidad, la procedencia y las tolerancias de cada representación
  derivada;
- la importación DXF es de solo lectura;
- una spline, una polilínea u otra representación de intercambio nunca sustituye en
  silencio al objeto CeDG autoritativo.

Esa línea no tiene todavía identificador, alcance ni autorización. `G9X1` y `G9S1` no se
reabren y conservan su estado. Referencias: §10 del
[contrato candidato de uso condicionado](../../geocedg/specs/locus/candidates/post-r1-conditioned-use.md)
y [registro de decisiones autorales](../validation/post_r1_conditioned_use_author_decision_sheet.md).

## 2026-11-22 — Aprobación autoral del ADR 0042 y autorización del bloque 3B del uso condicionado de Locus V2

Registro aditivo por decisión autoral de 2026-11-22 («APROBACIÓN AUTORAL — ADR 0042 Y USO
CONDICIONADO DE LOCUS V2»). No altera fechas, aprobaciones ni resultados anteriores.

- El autor aprueba el ADR 0042, revisión 4, y el contrato `conditioned-use/v4-candidate`,
  texto del commit `9160d67d7586c91dd6ef09f4ebff603bab57036e`, como base normativa del uso
  condicionado de Locus V2, con las decisiones D-V1 a D-V7 y las dos precisiones focales.
  La mención «propuesto y pendiente de aprobación autoral» del registro de 2026-11-21
  describe el estado de aquella fecha.
- Autoriza ejecutar en secuencia los incrementos I0, I1, I2, I3, I4 e I4T en la rama
  `maintenance/geocedg-1.2.2-post-r1` y, al completarlos, preparar el candidato funcional
  GeoCeDG 1.2.2. Las enmiendas del contrato §12 se incorporan a las especificaciones
  vigentes de forma progresiva, con el incremento que implementa cada una.
- No abre ninguna fase ni subfase nueva de la hoja de ruta: es trabajo de mantenimiento de
  la línea 1.2.x posterior a R1.
- No autoriza la publicación en `main`, la etiqueta `v1.2.2`, una release ni la ejecución
  de `FINAL`. Ningún incremento queda aprobado como producto: un resultado automatizado
  aceptado no es aprobación autoral.

Referencias:
[registro de aprobación](../validation/post_r1_conditioned_use_author_approval_record.md),
[ADR 0042](../adr/0042-locus-v2-conditioned-use-under-declared-hypotheses.md) y
[registro de progreso](../validation/post_r1_locus_repairs_progress.md).

## 2026-11-22 — Autorización autoral de las correcciones posteriores a 3B de GeoCeDG 1.2.2

Registro aditivo por decisión autoral de 2026-11-22 («GeoCeDG 1.2.2 — Autorización de
correcciones posteriores a 3B»). No altera fechas, aprobaciones ni resultados anteriores.

- El autor mantiene `2026-11-22` como fecha de versión de GeoCeDG 1.2.2.
- El candidato funcional `b2c5aad355d955d684512f6e08f986c200e25bb3` queda recibido para
  revisión técnica y no se aprueba ni se publica.
- El autor autoriza el plan correctivo C0 a C7 del informe de revisión, con las decisiones
  DN-1 (linaje estructural de componente en la identidad de pares, conforme a E-3), DN-2
  (admisión escalar de una longitud sobre una ruta de una región condicionada, como
  enmienda §28.3 de `locus-v2-metrics.md`) y DN-3 (memoización de evaluaciones anidadas por
  instancia de evaluador), bajo las condiciones de su instrucción, y la preparación de un
  candidato sucesor.
- No abre ninguna fase ni subfase nueva de la hoja de ruta: es trabajo de mantenimiento de
  la línea 1.2.x posterior a R1.
- No autoriza la promoción a `main`, la etiqueta `v1.2.2`, una release, la ejecución de
  `FINAL` ni la declaración `PASS — AUTHOR APPROVED` del candidato. Ningún paso queda
  aprobado como producto: un resultado automatizado aceptado no es aprobación autoral.

Referencias:
[registro de la autorización](../validation/post_r1_1_2_2_corrections_author_authorization_record.md),
[informe de revisión](../validation/post_r1_1_2_2_candidate_review_report.md) y
[registro de progreso](../validation/post_r1_locus_repairs_progress.md).

## 2026-11-22 — Autorización autoral de la intervención correctiva final de GeoCeDG 1.2.2

Registro aditivo por decisión autoral de 2026-11-22 («GeoCeDG 1.2.2 — Autorización de
intervención correctiva final y preparación del cierre»). No altera fechas, aprobaciones ni
resultados anteriores.

- El autor autoriza una última intervención correctiva acotada: resolver el paso C2 con la
  alternativa α (identidad declarativa de las piezas declaradas), en el alcance mínimo
  necesario, y diagnosticar y mejorar el coste de `Intersect` sobre loci condicionados.
- El rendimiento D-V6 alcanzado con el paso C5 se acepta como referencia provisional; no se
  autoriza implementar C6 solo por el objetivo histórico de un segundo.
- Al completarla se prepara un único candidato final de GeoCeDG 1.2.2, con su informe.
- No abre ninguna fase ni subfase nueva de la hoja de ruta: es trabajo de mantenimiento de
  la línea 1.2.x posterior a R1.
- No autoriza la promoción a `main`, la etiqueta `v1.2.2`, una release, la ejecución de
  `FINAL` ni la declaración `PASS — AUTHOR APPROVED`. Ningún paso queda aprobado como
  producto: un resultado automatizado aceptado no es aprobación autoral.

Referencias:
[registro de la autorización](../validation/post_r1_1_2_2_final_intervention_author_authorization_record.md),
[informe final](../validation/post_r1_1_2_2_final_intervention_report.md) y
[registro de progreso](../validation/post_r1_locus_repairs_progress.md).

## 2026-11-22 — Comprobación de cierre de GeoCeDG 1.2.2

Registro aditivo por decisión autoral de 2026-11-22. No altera fechas, aprobaciones ni
resultados anteriores.

- El autor acepta provisionalmente la recomendación de aceptación técnica del candidato
  `bb341874b`, con sus limitaciones documentadas, y pide una única comprobación del ciclo
  de vida de `LocusLength(w_2)` antes del cierre.
- Autoriza únicamente la corrección mínima de un resultado auxiliar huérfano, si existe, y
  sus pruebas. No autoriza optimizaciones geométricas, cambios de la política de
  aislamiento ni ampliaciones funcionales. No abre ninguna fase ni objetivo nuevo.
- No autoriza la ejecución de `FINAL`, la promoción a `main`, la etiqueta `v1.2.2` ni la
  publicación.

Referencias:
[registro de la instrucción](../validation/post_r1_1_2_2_closing_check_author_instruction_record.md),
[evidencia final de cierre](../validation/geocedg_1_2_2_closing_evidence.md) y
[registro de progreso](../validation/post_r1_locus_repairs_progress.md).

## 2026-11-23 — Aprobación autoral del candidato de cierre de GeoCeDG 1.2.2

Registro aditivo por decisión autoral de 2026-11-23. No altera fechas, aprobaciones ni
resultados anteriores.

- El autor aprueba el candidato de cierre `a6562fa30dc7a468b8e62e16843f1ae2f440285b` como
  GeoCeDG 1.2.2 (fecha de versión `2026-11-22`), con la evidencia final de cierre y sus
  limitaciones declaradas: **PASS — AUTHOR APPROVED**. El PASS técnico se refiere a las
  verificaciones ordinarias ejecutadas; `FINAL` no se ejecutó.
- No es una fase ni una subfase de la hoja de ruta: cierra el trabajo de mantenimiento de la
  línea 1.2.x posterior a R1.
- No autoriza la ejecución de `FINAL`, la promoción a `main`, la etiqueta `v1.2.2`, la
  release ni la instalación de los paquetes. Cada una exige una autorización expresa del
  autor.

Referencias:
[registro de la aprobación](../validation/geocedg_1_2_2_author_approval_record.md),
[evidencia final de cierre](../validation/geocedg_1_2_2_closing_evidence.md) y
[registro de progreso](../validation/post_r1_locus_repairs_progress.md).

## 2026-11-23 — Autorización autoral de la publicación de GeoCeDG 1.2.2

Registro aditivo por decisión autoral de 2026-11-23 («GeoCeDG 1.2.2 — Autorización autoral de
publicación definitiva»). No altera fechas, aprobaciones ni resultados anteriores.

- El autor aprueba definitivamente GeoCeDG 1.2.2 (candidato técnico
  `a6562fa30dc7a468b8e62e16843f1ae2f440285b`, fecha de versión `2026-11-22`). Autoriza su
  promoción a `main` por fast-forward, la etiqueta anotada `v1.2.2` y la release de GitHub con
  los paquetes Windows x64 del perfil `NC`.
- `FINAL NOT EXECUTED — EXPLICIT AUTHOR-APPROVED RELEASE EXCEPTION`: por decisión expresa del
  autor no se ejecuta `FINAL`. No hay recibo de `FINAL`, y nada se declara como su sustituto.
- No autoriza funcionalidades, correcciones ni cambios de arquitectura nuevos, ni abre
  ninguna fase. Las limitaciones residuales aprobadas quedan como deuda de mantenimiento.

Referencias:
[registro de la autorización de publicación](../validation/geocedg_1_2_2_publication_authorization_record.md),
[registro de la aprobación](../validation/geocedg_1_2_2_author_approval_record.md) y
[evidencia final de cierre](../validation/geocedg_1_2_2_closing_evidence.md).

## 2026-11-23 — GeoCeDG 1.2.2 publicada

Registro aditivo. No altera fechas, aprobaciones ni resultados anteriores. El commit etiquetado
y sus evidencias no cambian.

Por autorización expresa del autor del 2026-11-23 se publicó GeoCeDG 1.2.2 — Conditioned
Locus V2 Support, con fecha de versión `2026-11-22`:

- **Candidato técnico:** `a6562fa30dc7a468b8e62e16843f1ae2f440285b`, árbol
  `aac4b541b28660233cccd295791bb1a82871d108`. Verificación: `STATIC`, `PHASE POST-R1-LOCUS`,
  `INTEGRATION` y `PACKAGING`, todas `ACCEPTED / COMPLETE`
  ([evidencia final de cierre](../validation/geocedg_1_2_2_closing_evidence.md)).
- **Excepción de `FINAL`:** `FINAL NOT EXECUTED — EXPLICIT AUTHOR-APPROVED RELEASE EXCEPTION`
  ([registro de la autorización de publicación](../validation/geocedg_1_2_2_publication_authorization_record.md)).
  No hay recibo de `FINAL`.
- **Commit publicado:** `1b54ff95dc1d72e3acef29035b2defd1ed8658e1`, árbol
  `76f84c1769799a6b1434e0c60fc6aa12ba613f12`. Es un descendiente exclusivamente documental del
  candidato (`DOCUMENTARY_ONLY`), con `STATIC` `verification-bd48048cc8f94d73a253865de8d3878b`
  aceptado. Contiene la evidencia de cierre, la aprobación y la autorización de publicación.
- **`main`:** avanzó de `9ccefdcfe` a `1b54ff95d` por fast-forward directo, sin PR ni forzado.
  GitHub informó del bypass de las reglas «Changes must be made through a pull request» y
  «Cannot change this locked branch».
- **Etiqueta anotada `v1.2.2`:** objeto `7a8e12b8fb6ea2aa2641597ed5918dd90da99edd`, sobre
  `1b54ff95d`.
- **[Release](https://github.com/mpradovelasco/GeoCeDG/releases/tag/v1.2.2):** publicada el
  2026-11-23T08:35:49Z. Contiene los tres paquetes NC, las sumas SHA-256, el manifiesto, el
  SBOM, el inventario de componentes y el aviso NC. Los digests publicados coinciden con los
  locales: ZIP `d19ba613857d15baa0d5be639df404a488dc324ba4fd1a61a795c13cd1d5086d`, MSI
  `ac2568077698b5b1f5621793095ab63a6c72a717a823e7004b6a2078966319f6`, EXE
  `accb437afb6a7503b88cacf04c473e06994a35fea4a122337e2768e84d567ea1`.
- **[Registro de release](../releases/v1.2.2.release.json).**

`v1.2.0`, `v1.2.1` y sus releases no cambian. Las limitaciones residuales aprobadas quedan como
deuda de mantenimiento posterior. La existencia de `v1.2.2` no cambia el baseline técnico del
libro, que se decide en su propio repositorio. Este registro no autoriza ni inicia ninguna fase.

## 2026-11-23 — Aprobación autoral de la planificación PRE-G9B-MAINT-P0

Registro aditivo por decisión autoral de 2026-11-23 («GeoCeDG — PRE-G9B-MAINT-P0. Resolución
autoral definitiva del expediente de planificación», decisión D-0). No altera fechas,
aprobaciones ni resultados anteriores.

- El autor aprueba el marco de planificación `PRE-G9B-MAINT-P0` sobre el candidato documental
  `f0f41c4bf186944f227d5b38addc719fb701ce07` y autoriza su cierre documental. Se adopta
  `PRE-G9B-MAINT` como programa de mantenimiento independiente de G9B, con tres bloques:
  B-splines, NURBS e interoperabilidad 2D; limitaciones de GeoCeDG 1.2.2; mejoras pendientes de
  PRE-G9B-CU7.
- Expediente conciliado: `d5d183a9662e991f5166572988b5546330509a49`, árbol
  `57b1f61fb0094009428cb29b9600eb73481a9055`, `STATIC`
  `verification-83820232b5db4e90aa1c7bcac05fce82` aceptado.
- Primera ola, aprobada como prioridad de planificación: `MAINT-N1` (B5a y B2), `MAINT-B5a`,
  `MAINT-U2`, `MAINT-I2G0` (caracterización y, previa autorización, barrera) y `MAINT-A-N1`.
- Decisión expresa: no se implementa el barrido de auxiliares ricos al cargar documentos (B2-F2)
  ni migraciones automáticas de documentos antiguos. D-B-1b sigue pendiente.
- No autoriza ningún incremento productivo, la promoción a `main`, etiquetas, releases,
  `FINAL` ni cambios en el libro. G9B sigue `DESIGNED — NOT AUTHORIZED` y ninguna puerta de
  producto queda autorizada.

Referencias:
[registro de la resolución](../validation/pre_g9b_maint_p0_author_resolution_record.md),
[portada del expediente](../validation/pre_g9b_maint_p0_dossier.md),
[hoja de decisiones](../validation/pre_g9b_maint_p0_author_decision_sheet.md) y
[plan del programa](../architecture/pre_g9b_maint_program_plan_candidate.md).

## 2026-11-24 — Cierre autoral coordinado de la primera ola PRE-G9B-MAINT (N1, A-N1, U2-R1)

Registro aditivo por decisión autoral de 2026-11-24 («GeoCeDG — PRE-G9B-MAINT. Cierre autoral
coordinado de N1, A-N1 y U2-R1, integración y promoción a `main`»). No altera fechas,
aprobaciones ni resultados anteriores.

- **`PRE-G9B-MAINT-N1`** (`67663ceeefe9613dc229ba25da43af8e71557b1b`): norma adoptada por el
  autor. §28.3.1 (B5a) y §29.1 (B2-F1) de `locus-v2-metrics.md` quedan adoptadas como norma, no
  implementadas; los parámetros numéricos de B5a siguen siendo candidatos hasta su validación
  focal.
- **`PRE-G9B-MAINT-A-N1` R2** (`8747c731eccc3644cd1da8b74eb3453a68511813`): `bspline-2d/v1`,
  ADR 0043 (aceptado) y `dxf-spline-reference/v1` (revisión 2) aprobados individualmente como
  contratos normativos, con las precisiones del registro. Obligaciones futuras BS-11 y AP-2.
  `MAINT-A-R` sigue diseñada y no autorizada.
- **`PRE-G9B-MAINT-U2-R1`** (`f99a99785ffd5c733a98262888a48a8fad31ec0e`): incremento de producto
  aprobado (U2 con su corrección R1), `AUTHOR_SMOKE = PASS — AUTHOR REPORTED`, condicionado a la
  verificación integrada. Deudas fuera del cierre: Ctrl+clic, F8, mensajes genéricos anteriores
  al panel y encadenamiento automático de la longitud.
- **Integración:** rama `integration/pre-g9b-maint-first-wave` desde `e79ace7d1`, tres merges
  `--no-ff` sin conflictos. `CHANGE_ROUTE = ORDINARY`; verificación integrada
  `STATIC + PHASE PRE-G9B-MAINT-U2 + INTEGRATION` (`CORE + FOCUSED`, no exhaustiva);
  `FINAL = NOT AUTHORIZED`. Los resultados del candidato integrado los informa el artefacto
  siguiente.
- **Dependencias habilitadas normativamente, no autorizadas:** `MAINT-B5a` y `MAINT-B2` (sobre
  la norma N1); `MAINT-A-DXF0`, `MAINT-A2` y `MAINT-A-DXF1` (sobre los contratos de A-N1);
  `MAINT-I2G0` y `MAINT-F8` siguen pendientes de su propia autorización. Cada uno requiere un
  encargo expreso sobre la base publicada.
- No autoriza la promoción de un SHA no nombrado por el autor, etiquetas, releases, paquetes ni
  `FINAL`. G9B sigue `DESIGNED — NOT AUTHORIZED` y ninguna puerta de producto queda abierta.

Referencias:
[registro de integración](../validation/pre_g9b_maint_first_wave_integration_record.md),
[aprobación de N1](../validation/pre_g9b_maint_n1_author_approval_record.md),
[aprobación de A-N1](../validation/pre_g9b_maint_a_n1_author_approval_record.md) y
[aprobación de U2-R1](../validation/pre_g9b_maint_u2_r1_author_approval_record.md).

## 2026-11-25 — Integración técnica de la segunda ola PRE-G9B-MAINT (B5a, A-DXF0-R1, A2)

Registro aditivo por instrucción autoral de 2026-11-25 («GeoCeDG — PRE-G9B-MAINT. Cierre de
segunda ola, consolidación Git y planificación de interoperabilidad DXF ampliada»). No altera
fechas, aprobaciones ni resultados anteriores.

- **`PRE-G9B-MAINT-B5A`** (`65ca487da35d34d500fb12e5d5c815e03eca5754`): el autor aprueba como
  política numérica `ρ_J = 0,90`, `m = 3`, `L = 6`, factor `2^8` y `E_cap = 16 384`; la firma de
  escalado no prueba discontinuidad ni certifica continuidad. Las lecturas L-1 a L-9 no se elevan
  a norma. L-6 queda corregida por la corrección focal autorizada **B5a-R1**
  (`faebbe3aac7cc79556547acef84f1263a7bea106`): un fallo de evaluación de la comprobación es un
  `NUMERICAL_FAILURE` sin valor (§28.1).
- **`PRE-G9B-MAINT-A2`** (`c63b10aade4f2792c855c1bc4ad6278f9a54fcfc`): `AUTHOR_SMOKE = PASS —
  AUTHOR REPORTED`; CD-1 opción A adoptada; cierre `CORE + FOCUSED` sin `FINAL` aceptado;
  `κ_max = 2^16` sigue candidato; BS-24 limitado hasta A-DXF1.
- **`PRE-G9B-MAINT-A-DXF0`** (`177da00f6`) con su corrección focal **R1**
  (`47c1c2e41d6d6bea6be13f3537168e59ed280d6c`): ambos smokes `PASS — AUTHOR REPORTED`; la
  importación pasa a File → Insert, con madurez `stable` acotada a `R-a`; Q-DXF-3 resuelta.
- **Integración:** rama `integration/pre-g9b-maint-second-wave-final-r2`, continuada desde el
  candidato integrado anterior `2a89348d2` (y este desde el ensayo verificado) con merges
  `--no-ff` de R1 de A-DXF0 y de B5a-R1. Verificación integrada `STATIC` + `PHASE`
  (B5A, A-DXF0, A2) + `INTEGRATION` (`CORE + FOCUSED`, no exhaustiva); `FINAL = NOT AUTHORIZED`.
  Los resultados del candidato integrado los informa el artefacto siguiente.
- No autoriza la promoción a `main`, etiquetas, releases, paquetes ni `FINAL`. La publicación
  exige una instrucción autoral que nombre el SHA integrado exacto. `R-c`, la exportación DXF de
  referencias y `MAINT-A-DXF1` siguen sin autorización de implementación; G9B sigue
  `DESIGNED — NOT AUTHORIZED`.

Referencias:
[registro de integración](../validation/pre_g9b_maint_second_wave_integration_record.md),
[B5a](../validation/pre_g9b_maint_b5a_author_decision_record.md),
[A-DXF0 y R1](../validation/pre_g9b_maint_a_dxf0_author_decision_record.md) y
[A2](../validation/pre_g9b_maint_a2_author_decision_record.md).

## 2026-11-26 — Aprobación autoral de los contratos PRE-G9B-MAINT-A-N2 (R-c, exportación DXF de referencias, A-DXF1)

Registro aditivo por instrucción autoral de 2026-11-26 («GeoCeDG — PRE-G9B-MAINT-A-N2.
Aprobación autoral de los tres contratos y ejecución del cierre normativo»). No altera fechas,
aprobaciones ni resultados anteriores.

**2026-11-26 — `PRE-G9B-MAINT-A-N2`: adopción normativa de `R-c`, exportación DXF de
referencias y A-DXF1.**

- **Contratos y ADR.** Quedan aprobados `cedg-reference-store/v1`, `cedg-reference-export/v1`
  y `dxf-spline-approximation/v1`, en revisión R4 y con el candidato
  `9c7e612294a2a0521a2c21d8f9c4580cb3b34efb`. Las ADR 0044 y 0045 quedan aceptadas.
- **Enmiendas.** Los grupos R, X y A se aplican a `dxf-spline-reference.md`, `bspline-2d.md`,
  `dxf-curve-fidelity-and-approximation.md`, `geometry-export-foundation.md` y
  `native-document-identity.md`, y a las líneas de estado de ADR 0014 y ADR 0043.
- **Presupuesto del almacén.** El valor inicial configurable es de 10 000 referencias y
  1 500 000 valores binary64. Es un valor provisional de producto, respaldado por las
  mediciones de R3.
- **Incrementos habilitados normativamente, ninguno autorizado:** `MAINT-A-DXF0-RC-S0`,
  `MAINT-A-DXF0-RC`, `MAINT-A-DXF0-EXP`, `MAINT-A-DXF1-S0` y `MAINT-A-DXF1`.
  `MAINT-A-DXF1b`, `MAINT-A3` y `MAINT-A-R` siguen sin autorizar.
- **Puertas de cierre de `MAINT-A-DXF0-RC`:**
  - C-4: el ciclo completo Open → Save → Reopen sobre la implementación en el presupuesto,
    incluido el caso al 100 % de `maxEntryBytes`;
  - C-5 en el presupuesto: los escáneres, el trabajador experto y la instantánea de
    recuperación deben aceptar el almacén.
- **Dependencias estrictas:**
  - RC, tras RC-S0;
  - EXP, tras el hito RC-M;
  - el servicio A-DXF1, tras RC y DXF1-S0;
  - DXF1b, tras DXF1;
  - EXP y `MAINT-A3`, nunca en paralelo.
- **Orden de integración:** RC → EXP → DXF1 → DXF1b.
- **Deudas separadas**, registradas y no autorizadas:
  - DT-1: exponentes de la exportación ordinaria;
  - DT-2: splines cerradas guardadas de nuevo por AutoCAD con `70 = 15`.
- G9B sigue `DESIGNED — NOT AUTHORIZED`.

Decisiones incluidas:

- **D-R4-1:** presencia individual de los grupos 210, 220 y 230, con una modificación aditiva
  mínima del registro de importación en el alcance futuro de RC.
- La exportación de referencias existe solo en el flujo DXF extendido. El flujo G5 heredado no
  se modifica.
- Las constantes de A-DXF1 y la evidencia de conformidad externa conservan su carácter
  provisional.

El cierre no autoriza:

- implementación;
- push ni promoción a `main`, que exigen una autorización autoral que nombre el candidato de
  cierre exacto (AGENTS §8.1);
- etiquetas, releases, paquetes ni `FINAL`.

Referencias:
[registro de aprobación](../validation/pre_g9b_maint_a_n2_author_approval_record.md),
[registros de adopción](../validation/pre_g9b_maint_a_n2_adoption_records.md) y
[registro de cierre](../validation/pre_g9b_maint_a_n2_closeout_record.md).

## 2026-11-27 — Puerta A del programa GeoCeDG 1.2.3: planificación candidata

Registro aditivo por instrucción autoral de 2026-11-27 («GeoCeDG — PRE-G9B / GeoCeDG 1.2.3.
Encargo A: planificación integral, cierre INTEROP-UX-R1 y diseño de DXF-BATCH»). No altera
fechas, aprobaciones ni resultados anteriores.

- **Autorización.** El autor autoriza la puerta A del programa de preparación de GeoCeDG 1.2.3
  y de continuación hasta G9B, con tres líneas coordinadas: `ROADMAP-1.2.3` (planificación),
  `PRE-G9B-MAINT-INTEROP-UX-R1` (corrección de accesibilidad del gestor de referencias DXF,
  localización y ajustes documentales) y `PRE-G9B-MAINT-A-DXF-BATCH-N0`/`-S0` (diseño
  normativo y caracterización transaccional). No autoriza implementar DXF-BATCH antes de
  aprobar su contrato, `FINAL`, push, promoción a `main`, paquetes, cambio de versión ni
  publicación de releases. Quedan fuera de alcance A-DXF1b, A3, NURBS nativa, DT-1, DT-2, la
  reparación general de Classic API, la optimización global de teselación, G9B, G9C, G9U2,
  `geocedg_book` y el empaquetado comercial.
- **Smokes de INTEROP.** RC, EXP y DXF1: `AUTHOR_SMOKE = PASS — AUTHOR REPORTED` (autor,
  2026-11-27). Observaciones: el gestor de referencias DXF funciona pero carece de acceso
  independiente y visible; la ruta 9 de la guía Classic exige `.ggb`, aunque el guardado como
  `.cedg` conserva correctamente las referencias; se desea una importación DXF automática por
  lotes. El cierre y la publicación de INTEROP (candidato
  `4d5d1cefbcfa3265cc261437d293adbc0410466d`, árbol
  `214e273f77f38a68e8f9d09c2d502690280e0e5b`, con su descendiente documental
  `5a14f806e29244fe68611d87353620731dac27b3`) siguen pendientes de una autorización autoral
  sobre SHA y árbol exactos. `main` sigue en `9547ed7979bb91f1b4eb66a5b7122b5fb59aa35f`.
- **Decisiones para la importación por lotes:** creación atómica de cada construcción;
  continuación ante un fallo individual recuperable; un único paso Undo para toda la
  importación; Redo coherente de todo el lote; rollback completo ante cancelación.
- **Estados esperados al terminar la puerta A:** `PRE-G9B-MAINT-INTEROP-UX-R1`
  `IMPLEMENTED — VERIFIED CANDIDATE — PENDING AUTHOR SMOKE`; `PRE-G9B-MAINT-A-DXF-BATCH-N0/S0`
  `NORMATIVE DESIGN AND CHARACTERIZATION CANDIDATE — PENDING AUTHOR REVIEW`; `ROADMAP-1.2.3`
  `PLANNING CANDIDATE — PENDING AUTHOR APPROVAL`. Las tres líneas parten de `5a14f806e`.
- **Planificación candidata:** [plan integral de GeoCeDG 1.2.3](../architecture/geocedg_1_2_3_program_plan_candidate.md),
  con la secuencia A–E, el backlog previo a G9B reconciliado, el plan de versión, los perfiles
  y la limpieza de worktrees. Los bloques B, C, D y E quedan planificados y no autorizados.
- **Versión y perfiles.** Objetivo: GeoCeDG 1.2.3; el producto sigue declarando 1.2.2.
  `INTERNAL` disponible y no redistribuible; `NC` sujeto a su propia puerta de release;
  `COMMERCIAL` bloqueado, solo con preparación documental y técnica.
- G9B sigue `DESIGNED — NOT AUTHORIZED`. Ninguna otra fase, incremento o puerta queda
  autorizada.

## 2026-11-27 — Resolución focal de la puerta A: secuencia de planificación 1.2.3 aprobada

Registro aditivo por instrucción autoral de 2026-11-27 («GeoCeDG — PRE-G9B / 1.2.3. Resolución
focal de la puerta A — INTEROP-UX-R1 y DXF-BATCH-N0/S0»). No altera fechas, aprobaciones ni
resultados anteriores; el registro anterior del mismo día conserva el estado de su momento.

- **Roadmap 1.2.3 (§9).** «APRUEBO la secuencia general de planificación A–E propuesta para
  GeoCeDG 1.2.3. La aprobación es exclusivamente de planificación. No autoriza los
  incrementos B–E ni G9B.» Estado: `ROADMAP-1.2.3 — PLANNING SEQUENCE — AUTHOR APPROVED`
  (incrementos productivos posteriores siguen sin autorización). Se mantienen: INTEROP-UX-R1
  como cierre funcional inmediato; DXF-BATCH-N0/S0 como diseño y caracterización; DXF-BATCH
  productivo tras adopción normativa; consolidación de producto; documentación, guías,
  licencias y empaquetado; versión 1.2.3; perfiles INTERNAL y NC; perfil COMMERCIAL
  bloqueado con expediente de requisitos pendientes; publicación independiente y autoral;
  G9B diseñado, no autorizado.
- **D-123-0.** Resuelta como preferencia de publicación conjunta de INTEROP y UX-R1, una vez
  aprobados ambos. No se autoriza todavía esa publicación. La rama integrada debe conservar
  la trazabilidad de los candidatos individuales.
- **D-UX-2.** Los tres smokes de RC, EXP y DXF1 fueron ejecutados satisfactoriamente por el
  autor desde el worktree `GeoCeDG-wt-maint-interop-closeout-r1`:
  `RC AUTHOR_SMOKE = PASS — AUTHOR REPORTED`, `EXP AUTHOR_SMOKE = PASS — AUTHOR REPORTED`,
  `DXF1 AUTHOR_SMOKE = PASS — AUTHOR REPORTED`. Procedencia reconstruida: la última
  construcción de ese worktree registra `repository.commit=5a14f806e29244fe68611d87353620731dac27b3`
  y `repository.state=CLEAN` (fichero de procedencia, SHA-256 `7d561a4b…`); `5a14f806e` solo
  difiere de `4d5d1cef` en un informe de validación, por lo que son técnicamente equivalentes;
  no consta qué construcción usó cada smoke.
- **D-UX-3.** Autorizado el cambio focal de `tools/agent/workspace-profile-validation.ps1` para
  reconocer la acción «Gestionar referencias DXF…», sin cambiar reglas generales.
- **DB-10.** «No se acepta una interpretación que haga que el lote deje de ser cancelable
  durante una fase prolongada de creación de construcciones.» Si el usuario cancela durante
  el procesamiento de la importación, se restaura íntegramente el estado documental anterior.
- **Limpieza de worktrees.** Se mantiene el plan: primera limpieza después de que INTEROP y
  UX-R1 se aprueben y publiquen en `main`; segunda, después de la validación de la puerta D.
  No se retira ningún worktree.
- **No autoriza:** implementación productiva de DXF-BATCH, publicación en `main`, etiquetas o
  releases, cambio de versión a 1.2.3, packaging, `FINAL`, limpieza física de worktrees ni el
  inicio de G9B. Ningún incremento queda aprobado ni en `PASS`. G9B sigue
  `DESIGNED — NOT AUTHORIZED`.

Referencias: [plan integral de GeoCeDG 1.2.3](../architecture/geocedg_1_2_3_program_plan_candidate.md), §2.3, §4, §9 y §11.

## 2026-11-29 — Cierre conjunto PRE-G9B-MAINT INTEROP + INTEROP-UX-R1 (RC, EXP, DXF1)

Registro aditivo por resolución autoral de 2026-11-29 («GeoCeDG — Resolución autoral del cierre
conjunto INTEROP + INTEROP-UX-R1»). No altera fechas, aprobaciones ni resultados anteriores.

- **`PRE-G9B-MAINT INTEROP + INTEROP-UX-R1 — PASS — AUTHOR APPROVED`**: cierre técnico conjunto
  de `MAINT-A-DXF0-RC`, `MAINT-A-DXF0-EXP`, `MAINT-A-DXF1` e INTEROP-UX-R1 sobre el candidato
  `03cb9be006be9c795475a2e7eaf2dd5f4d0db671` (árbol `0fae889d26684af54d0618bd2835193345cac712`).
- **Evidencia aceptada:** verificación `CORE + FOCUSED` (`STATIC`, `PHASE` A-DXF0, RC, EXP y
  DXF1, `INTEGRATION`); los cuatro smokes `PASS — AUTHOR REPORTED`; auditoría independiente;
  limitaciones documentadas.
- **Enmiendas aprobadas:** las enmiendas normativas focales y las correcciones documentales del
  informe de cierre conjunto, incluidas D-UX-1b (el sidecar conserva el inglés canónico),
  D-UX-4b (datos experimentales atribuidos al registro RX-A2) y la ratificación de C-4.
- **Se conservan:** `INFRA_UNIT = REJECTED` por el defecto preexistente del pin de
  `assets-manifest.yml`; `FINAL = NOT EXECUTED`; las deudas `DEBT-INTEROP-CLASSIC-API-SAME-XML` y
  `DEBT-INTEROP-TESS-MEM`; las limitaciones de compatibilidad y localización; DXF-BATCH bloqueado
  por DB-25; G9B `DESIGNED — NOT AUTHORIZED`.
- No autoriza push, promoción a `main`, etiquetas, releases, paquetes, cambio de versión (sigue
  `1.2.2`) ni retirada de worktrees o ramas. La publicación y la retirada de los ocho worktrees de
  INTEROP exigen una autorización autoral separada sobre identidades exactas.

Referencias:
[informe de cierre conjunto](../validation/pre_g9b_maint_interop_joint_closeout_report.md) y
[registro de decisiones, AD-10](../validation/pre_g9b_maint_interop_author_decisions.md).

## 2026-11-30 — PRE-G9B-MAINT-A-DXF-BATCH: adopción normativa bajo autorización autoral condicional expresa (N2)

Registro aditivo por la instrucción autoral del 2026-11-29 («GeoCeDG — PRE-G9B-MAINT-A-DXF-BATCH —
Consolidación normativa, adopción condicionada, prueba vertical e implementación»). No altera fechas,
aprobaciones ni resultados anteriores.

- **`DXF-BATCH — NORMATIVE ADOPTION UNDER EXPRESS CONDITIONAL AUTHOR AUTHORIZATION`**:
  `cedg-dxf-batch-import/v1` revisión 11 y ADR 0046 revisión 11, candidato
  `8087c35a25551065c783a52144f9587687537481` (árbol `c55d91228a8ec77dc6dbc88646025c227031746b`,
  STATIC `verification-9409af0f0b814116a23e133a50056334`), con las enmiendas del anexo A aplicadas a
  `cedg-reference-store/v1`, ADR 0044, `dxf-spline-reference/v1`, `dxf-spline-approximation/v1` y
  `cedg-reference-export/v1`; `selfApproved=false`; ningún `PASS — AUTHOR APPROVED`.
- **Decisiones N1 del autor:** DB-25a (A2-I, condicionada a demostrar el aislamiento transaccional),
  DB-32, DB-34, DB-35 (efectos fuera del documento) y la ratificación de DB-33; auditoría
  independiente integral con tres rondas de reverificación, sin hallazgos materiales.
- DXF-BATCH deja de estar bloqueado por DB-25. La implementación `PRE-G9B-MAINT-A-DXF-BATCH` queda
  autorizada de forma condicional: prueba vertical I0 en ventana real y, sólo tras su puerta, I1.
- **Se conservan:** versión `1.2.2`; `FINAL = NOT EXECUTED`; `INFRA_UNIT = REJECTED` por el pin
  preexistente de `assets-manifest.yml`; G9B `DESIGNED — NOT AUTHORIZED`. No autoriza push, promoción a
  `main`, etiquetas, releases ni paquetes.

Referencias:
[registro N1](../validation/pre_g9b_maint_a_dxf_batch_n1_decision_record.md),
[informe de auditoría N2](../validation/pre_g9b_maint_a_dxf_batch_n2_audit_report.md) y
[registro de adopción condicionada](../validation/pre_g9b_maint_a_dxf_batch_n2_conditional_adoption_record.md).

## 2026-11-30 — PRE-G9B-MAINT-A-DXF-BATCH: prueba vertical I0 y bloqueo en la puerta I0 → I1

Registro aditivo por la misma instrucción autoral del 2026-11-29. No altera fechas, aprobaciones ni
resultados anteriores.

- **Prueba vertical I0** en la rama `phase/pre-g9b-maint-a-dxf-batch` (desde `771c45aa`): candidato
  `a81b9cae`, revisado de forma independiente, y correcciones dentro del diseño R1 `75cf70c9` y R2
  `208c4637` (STATIC aceptados). Alcance mínimo y escenarios obligatorios cubiertos con oráculo de
  estado completo, nivel W en ventana real; ningún fichero upstream modificado.
- **`DXF-BATCH — BLOCKED ON DEMONSTRATED TECHNICAL OR NORMATIVE CONDITION`**: el refresco del
  Protocolo de Construcción tras el punto de linealización crece con el lote y no cumple el criterio de
  §12.9 del contrato; acotarlo exige cambiar una vista heredada. Decisión del autor solicitada (S6,
  opciones A–D). I1 no iniciado; las pruebas W aún no están en una selección PHASE registrada.
- **Se conservan:** versión `1.2.2`; `FINAL = NOT EXECUTED`; `INFRA_UNIT = REJECTED` por el pin
  preexistente de `assets-manifest.yml`; G9B `DESIGNED — NOT AUTHORIZED`. Sin push, promoción a
  `main`, etiquetas, releases ni paquetes; `selfApproved=false`.

Referencias:
[informe de la prueba vertical I0](../validation/pre_g9b_maint_a_dxf_batch_i0_pilot_report.md) y
[informe de cierre de la instrucción](../validation/pre_g9b_maint_a_dxf_batch_final_report.md).

## 2026-11-30 — PRE-G9B-MAINT-A-DXF-BATCH: decisión S6 (opción C), diseño y prototipo de investigación

Registro aditivo. No altera fechas, aprobaciones ni resultados anteriores.

- **Decisión del autor S6 (2026-11-30):** opción C, caracterización y diseño focal de una
  actualización incremental del Protocolo de Construcción. La modificación productiva del código
  heredado no está autorizada, e I1 sigue bloqueado hasta demostrar una solución aceptable o adoptar
  otra alternativa.
- **Prototipo de investigación** en la rama `research/pre-g9b-maint-a-dxf-batch-s6` (`8968068f`,
  STATIC aceptado):
  - `ConstructionTableDataD.addRows` y re-medido dividido en `ConstructionProtocolViewD`, único
    fichero heredado (de Desktop; el módulo compartido queda intacto);
  - refresco dividido en porciones.
- **Resultados del prototipo**, en ventana real con el Protocolo visible, hasta 1024 entidades y
  13 601 filas:
  - porciones ≤ 64 ms, frente a un único suceso de 5,35 s;
  - latencia ≤ 135 ms;
  - resultado igual a una actualización completa.

  Dos rondas de revisión independiente, sin hallazgos materiales pendientes.
- **Se piden al autor:**
  - autorización, o no, de la integración productiva del cambio heredado;
  - decisión sobre el archivo de recuperación (3–16 s con documentos de 3 400 a 10 000 objetos);
  - decisión sobre las ediciones posteriores con el Protocolo acoplado.
- **Estado:** `DXF-BATCH — BLOCKED ON DEMONSTRATED TECHNICAL OR NORMATIVE CONDITION`; la rama candidata
  sólo recibe el informe. Se conservan:
  - versión `1.2.2`;
  - `FINAL = NOT EXECUTED`;
  - `INFRA_UNIT = REJECTED` por el pin preexistente de `assets-manifest.yml`;
  - G9B `DESIGNED — NOT AUTHORIZED`.

  Sin push, promoción a `main`, etiquetas, releases ni paquetes; `selfApproved=false`.

Referencia: [informe S6](../validation/pre_g9b_maint_a_dxf_batch_s6_design_report.md).

## 2026-11-30 — PRE-G9B-MAINT-A-DXF-BATCH: integración de S6 (I0-R3), O1 y O9

Registro aditivo por la decisión autoral del 2026-11-30 que aprueba integrar S6. No altera fechas,
aprobaciones ni resultados anteriores.

- **I0-R3** `253ec320` (árbol `9135fb43`, STATIC aceptado): S6 integrado como corrección de I0 desde
  el prototipo `8968068f`, que se conserva con su evidencia.
  - El código de producción es idéntico al del prototipo.
  - Regresión de la suite GeoCeDG de Desktop sobre el SHA: 1755 pruebas, con dos fallos ajenos ya
    conocidos.
  - En ventana real, con el Protocolo visible y hasta 13 601 filas: porciones ≤ 69 ms, latencia
    ≤ 137 ms, y un cambio de ancho de columnas repartido en sucesos acotados.
- **O1, archivo de recuperación:**
  - bloquea la interfaz de 2,6 s (3 201 objetos) a 15,5 s (13 441);
  - el 99 % del coste es la carga de verificación;
  - se propone verificar en un hilo de trabajo, en una fase cancelable, lo que exige enmendar §12.4,
    §12.9 y §12.12 G1. **Decisión del autor solicitada.**
- **O9:** con el Protocolo acoplado, cada edición de un documento grande recalcula todo el
  Protocolo (unos 4,2 s con 13 601 filas, también con el panel cerrado). Se registra aparte, sin
  ampliar S6.
- **Estado:** `DXF-BATCH — BLOCKED ON DEMONSTRATED TECHNICAL OR NORMATIVE CONDITION`; I1 no
  iniciado. Se conservan:
  - versión `1.2.2`;
  - `FINAL = NOT EXECUTED`;
  - `INFRA_UNIT = REJECTED` por el pin preexistente de `assets-manifest.yml`;
  - G9B `DESIGNED — NOT AUTHORIZED`.

  Sin push, promoción a `main`, etiquetas, releases ni paquetes; `selfApproved=false`.

Referencias:
[registro I0-R3](../validation/pre_g9b_maint_a_dxf_batch_i0_r3_s6_integration_record.md),
[propuesta O1](../validation/pre_g9b_maint_a_dxf_batch_o1_recovery_archive_proposal.md) y
[registro O9](../validation/pre_g9b_maint_a_dxf_batch_o9_protocol_edit_cost_record.md).

## 2026-11-30 — PRE-G9B-MAINT-A-DXF-BATCH: O1-B, verificación del archivo de recuperación en una JVM separada (I0-R4)

Registro aditivo por la decisión autoral O1 del 2026-11-30 (opción B). No altera fechas,
aprobaciones ni resultados anteriores.

- **I0-R4** `adb9c8ae` (árbol `9cecff61`, STATIC aceptado sobre árbol limpio), congelado tras tres
  rondas de revisión independiente sin hallazgos materiales (`a69d7722` → `7094cbf4` → `adb9c8ae`).
- **Qué cambia:**
  - el archivo de recuperación se escribe en el proceso vivo y lo verifica la validación nativa
    existente en una JVM separada, lanzada por el punto de entrada del producto (lanzador
    empaquetado o runtime actual);
  - protocolo `geocedg-recovery-verify/1` con operación, SHA-256, proceso vivo y resultado tipado,
    leído estrictamente;
  - la interfaz responde y Cancelar está disponible durante la verificación;
  - todo fallo es un rechazo antes de mutar;
  - el estado global del proceso vivo no cambia;
  - el verificador y su directorio privado no sobreviven a la llamada ni al proceso vivo.
- **Medido** con 640, 3 200 y 13 400 objetos:
  - verificación de 2,4–2,7 s, 5,3–5,8 s y 19,9–21,2 s;
  - verificador de hasta 0,5 GiB de conjunto de trabajo;
  - Cancelar en 15–27 ms;
  - en ventana real, latencia máxima de 69–108 ms.

  Funciona con el lanzador empaquetado sin cambios de empaquetado; las app-images locales son
  `INTERNAL`, no releases.
- **Regresión de la suite GeoCeDG de Desktop sobre el SHA:** 1768 pruebas, con los dos fallos ajenos
  ya conocidos.
- **Reconciliación normativa:** contrato `cedg-dxf-batch-import/v1` revisión 12, ADR 0046, sección
  nueva del contrato de empaquetado y matriz revisión 11 (BT-71 a BT-75).
- **Puerta I0 → I1:** O1-B ya no la bloquea. Quedan, del registro I0, dos pasos dentro de la
  autorización condicional vigente:
  - registrar las pruebas W en la selección PHASE;
  - la confirmación independiente de la puerta.

  I1 no se ha iniciado; O9 sigue como deuda independiente.
- **Se conservan:**
  - versión `1.2.2`;
  - `FINAL = NOT EXECUTED`;
  - `INFRA_UNIT = REJECTED` por el pin preexistente de `assets-manifest.yml`;
  - G9B `DESIGNED — NOT AUTHORIZED`.

  Sin push, promoción a `main`, etiquetas, releases ni paquetes publicados; `selfApproved=false`.

Referencia: [registro O1-B](../validation/pre_g9b_maint_a_dxf_batch_o1b_record.md).

## 2026-11-30 — PRE-G9B-MAINT-A-DXF-BATCH: puerta I0 → I1

Registro aditivo por la autorización del autor del 2026-11-30 («Continuación autorizada de la
puerta I0 → I1»). No altera fechas, aprobaciones ni resultados anteriores.

- **Registro PHASE** `PRE-G9B-MAINT-A-DXF-BATCH` (`bf46c6c2`) con las pruebas de ventana real en la
  selección, e inventario JUnit renovado por los productores oficiales.
- **Primera revisión independiente:** sin defectos de aislamiento, rollback ni Undo, pero la puerta no
  se cumplía (F1 MATERIAL: el nivel W no recorría las rutas reales; F2–F4 SIGNIFICANT).
- **Correcciones I0-R5**, dentro del diseño (`676f4e68`, `2e19e87c`, `df7ca2f7`):
  - toda falla con la guarda abierta llega a un estado terminal, y la restauración certificada
    termina siempre lo que empieza;
  - la frescura entre porciones compara también el recuento de objetos;
  - la ruta de soltar de las vistas Gráficos consulta la guarda central;
  - el Cancelar retirado de la fase final responde a un clic «use Deshacer»;
  - se borra el archivo de Undo del anfitrión auxiliar, que quedaba en disco tras cada lote.

  Pruebas nuevas: `GeoCeDGDxfBatchGateTest` (D) y `GeoCeDGDxfBatchRoutesWindowTest` (W: menú y
  diálogos reales, rutas con el anfitrión vivo y con objetos provisionales, dos ventanas, Cancelar
  por clic real en cinco momentos, Deshacer, Rehacer y Guardar por menú, reapertura en otra ventana).
- **Segunda revisión independiente y seguimiento:** sin hallazgos MATERIAL ni SIGNIFICANT abiertos;
  los menores pasan a I1.
- **Fallos preexistentes:** `PreG9BCu2AuthorModelConsumerTest` falla igual en `main`; el diagnóstico
  Revision3 pasa con el archivo del autor. Ninguno afecta a DXF-BATCH.
- **Candidato** `089ce4cd` (árbol `c3937099`): STATIC, PHASE e INTEGRATION aceptadas; INFRA_UNIT
  rechazada sólo por el pin preexistente de `assets-manifest.yml`. Diagnóstico nuevo: Checkstyle de
  las pruebas Desktop se queda sin memoria en esta rama (en `main` no); pasa a I1.
- **Stash:** las tres entradas `o1b-docs-during-static-*` se conservan, porque contienen líneas que no
  están en ningún commit.
- **Estado de salida:** «DXF-BATCH-I0 — VERTICAL PILOT VERIFIED — IMPLEMENTATION CONTINUATION
  AUTHORIZED»; por la autorización, I1 continúa sin otra aprobación intermedia.
- **Se conservan:**
  - versión `1.2.2`;
  - `FINAL = NOT EXECUTED`;
  - `INFRA_UNIT = REJECTED` por el pin preexistente;
  - G9B `DESIGNED — NOT AUTHORIZED`.

  Sin push, promoción a `main`, etiquetas, releases ni paquetes; `selfApproved=false`.

Referencias: [registro de la puerta](../validation/pre_g9b_maint_a_dxf_batch_i0_i1_gate_record.md),
contrato `cedg-dxf-batch-import/v1` revisión 13 y matriz revisión 12.

## 2026-12-01 — PRE-G9B-MAINT-A-DXF-BATCH: candidato I1

Registro aditivo por la autorización del autor del 2026-11-30 («Continuación autorizada de la
puerta I0 → I1»: superada la puerta, I1 continúa sin otra aprobación intermedia hasta un candidato
listo para el smoke del autor). No altera fechas, aprobaciones ni resultados anteriores.

- **Implementación I1** dentro del diseño aprobado (contrato revisión 13 y matriz revisión 12 sin
  cambios):
  - interfaz definitiva: opciones con vista previa, estimación, progreso con tiempo restante,
    resultado con detalles EN/ES, línea en el informe de la sesión;
  - contenidos de los rechazos (§15.2) con las ofertas «solo referencias» o dividir el archivo;
  - rechazo durante la reproducción del Protocolo (N3, decisión del autor);
  - oráculo §0 con las entradas del archivo nativo: la restauración devuelve los valores por defecto
    de la construcción que una creación altera por un getter heredado;
  - frescura entre porciones por identidades y etiquetas (N5); R3, R5 y N8 cerrados;
  - guías EN/ES y guía de smoke del autor (SMK-1 a SMK-9).
- **Calibración en ventana real** (BT-35, BT-55, BT-59): modelo de duración por pasos, ajustado con
  17 lotes y validado fuera de muestra (medido/modelado 0,956–1,12; el intervalo 0,8–1,3 cubre los
  34 lotes); latencia de Undo/Redo recalibrada; la nueva aceptación compara la duración proyectada del
  lote con el límite superior aceptado (DB-32), con una proyección que sigue la forma del modelo. La
  admisión de memoria mantiene el modelo de S0-R3, comprobado en ventana real con el montón mínimo:
  rechaza todos los casos que no podían terminar.
- **Revisión independiente final:** un hallazgo MATERIAL (el modelo de memoria ajustado no demostraba
  su seguridad) y tres SIGNIFICANT, corregidos en `fc37bfda`; el seguimiento los cierra todos.
- **Candidato** `cea0b1ec` (árbol `ce31610a`): STATIC, PHASE (selección Desktop de 316 identidades,
  sin fallos ni omisiones, con las cuatro clases de ventana real) e INTEGRATION aceptadas; INFRA_UNIT
  rechazada sólo por el pin preexistente de `assets-manifest.yml`. Regresión general de Desktop:
  1 805 pruebas, sólo el fallo preexistente CU2.
- **Evidencia por caso:** 45 casos cubiertos, 28 parciales con su resto declarado y 2 pendientes del
  autor (BT-25, BT-74); nueve decisiones para el autor en el informe.
- **Estado de salida:** «DXF-BATCH — IMPLEMENTED AND VERIFIED CANDIDATE — PENDING AUTHOR SMOKE AND
  APPROVAL». `AUTHOR_SMOKE = PENDING`.
- **Se conservan:**
  - versión `1.2.2`;
  - `FINAL = NOT EXECUTED`;
  - `INFRA_UNIT = REJECTED` por el pin preexistente de `assets-manifest.yml`;
  - G9B `DESIGNED — NOT AUTHORIZED`;
  - las tres entradas del stash `o1b-docs-during-static-*`.

  Sin push, promoción a `main`, etiquetas, releases ni paquetes; `selfApproved=false`.

Referencias: [informe del candidato I1](../validation/pre_g9b_maint_a_dxf_batch_i1_candidate_report.md),
[guía de smoke del autor](../validation/pre_g9b_maint_a_dxf_batch_author_smoke_guide.md).

## 2026-12-01 — PRE-G9B-MAINT-A-DXF-BATCH: cierre preparado para la aprobación del autor

Registro aditivo por la instrucción del autor «GeoCeDG — DXF-BATCH: decisiones autorales y cierre
condicionado» (2026-12-01). No altera fechas, aprobaciones ni resultados anteriores.

- **Smoke del autor:** `AUTHOR_SMOKE = PASS — AUTHOR REPORTED` (SMK-1 a SMK-9) sobre el candidato
  `cea0b1ec`.
- **Decisiones del autor:**
  - el rechazo durante la reproducción del Protocolo, con un mensaje que pide detenerla: aplicado en el
    descendiente correctivo `f4e5de8b`;
  - la ventana inicial de la nueva aceptación: aceptada;
  - las excepciones medidas de capacidad de respuesta: aceptadas;
  - el modelo de duración calibrado: aprobado.
- **Validación focal de la admisión de memoria** (condición del cierre): 70 ejecuciones en ventana
  real. No hubo ninguna admisión insegura, incluidas las del umbral exacto; se rechazaron todos los casos
  que habrían caído o bloqueado la aplicación; el conservadurismo está cuantificado (1,2–3,5 veces el
  montón mínimo). Se recomienda conservar provisionalmente el modelo.
- **Validaciones focales** de los casos parciales críticos (BT-16, 19, 36, 48, 49, 52, 60, 62 y 68) sobre
  el candidato exacto; hoja de los 28 casos parciales, BT-25 y BT-74 y registro individual de deudas.
- **Normativa:** contrato revisión 14, ADR 0046 (estado de cierre), matriz revisión 13, informe final
  §21.
- **Candidato de cierre** `05a091cd` (árbol `785790e1`), con una prueba de ventana real corregida en sus
  precondiciones tras un rechazo de `PHASE` sobre `f4e5de8b`, diagnosticado como ajeno al producto:
  STATIC `verification-f1d8f3acf6734628bed203dcdb4faf87`, PHASE `verification-9b622f33fe044361bd6971f959f5d463` (316 pruebas Desktop y 136 compartidas, sin fallos ni omisiones) e INTEGRATION `verification-9487c06bd5054c1cbf596ed7742e0da7` (18 de 18), aceptadas. Commit documental: el de esta
  entrada.
- **Estado de salida:** «DXF-BATCH — READY FOR AUTHOR-APPROVED CLOSEOUT». `AUTHOR_DECISION = PENDING`.
- **Se conservan:**
  - versión `1.2.2`;
  - `FINAL = NOT EXECUTED`;
  - `INFRA_UNIT = REJECTED` por el pin preexistente de `assets-manifest.yml`;
  - G9B `DESIGNED — NOT AUTHORIZED`;
  - las tres entradas del stash `o1b-docs-during-static-*`.

  Sin push, promoción a `main`, etiquetas, releases ni paquetes; `selfApproved=false`.

Referencias: [registro de cierre](../validation/pre_g9b_maint_a_dxf_batch_closeout_record.md),
[validación de memoria](../validation/pre_g9b_maint_a_dxf_batch_memory_admission_validation.md).

## 2026-12-01 — PRE-G9B-MAINT-A-DXF-BATCH: decisiones finales del autor y registro final de cierre

Registro aditivo por la instrucción «GeoCeDG — Decisiones autorales finales DXF-BATCH» (2026-12-01). No
altera fechas, aprobaciones ni resultados anteriores.

- **BT-25, opción A aprobada:** por el flujo de importación, un archivo sin referencias admitidas termina en
  el informe del lector, sin transacción. La validación compara el estado completo: documento, almacén e
  historial sin cambios.
- **Memoria:** el modelo actual queda aprobado provisionalmente. Sus márgenes no se reducen sin evidencia;
  los falsos rechazos son limitación conocida y D-MEM-PHYS es deuda de caracterización.
- **BT-74:** aceptado provisionalmente; la matriz §5 da la cobertura obligación por obligación. El lanzador
  empaquetado sólo lo cubre la sonda sobre código idéntico (D-PKG-VERIFY).
- **Propuestas 3 y 5:** relacionadas con sus obligaciones y limitaciones exactas. Los valores por defecto
  tras un lote quedan iguales a los de la creación ordinaria (validación focal).
- **BT-27, 41, 42, 46 y 51:** presentados con su obligación literal, evidencia y riesgo; su aplazamiento
  queda a la decisión del autor.
- **D-CHK:** defecto a corregir antes de la promoción a `main`.
- **Normativa:** contrato revisión 15, matriz revisión 14, ADR 0046 y registro de cierre revisión 2.
- **Identidades comprobadas:** candidato de cierre `05a091cde3c4afe3e8b9f68cb3b31d69d8df6a43` (árbol
  `785790e1f5d8c0435ecb67f69c1f881e0f91a17d`) y descendiente documental
  `ea8f740b843db10beec24292340bd778b7cd9c6a` (árbol `7b3d57412c21c3c31c2ba4b5a7a8cfad20244fd8`).
- **Estado de salida:** «DXF-BATCH — READY FOR AUTHOR-APPROVED CLOSEOUT»; `AUTHOR_DECISION = PENDING`.
- Sin push, promoción a `main`, etiquetas, releases, paquetes ni `FINAL`. Versión `1.2.2`; G9B
  `DESIGNED — NOT AUTHORIZED`; `selfApproved=false`.

Referencia: [registro de cierre](../validation/pre_g9b_maint_a_dxf_batch_closeout_record.md).

## 2026-12-01 — PRE-G9B-MAINT-A-DXF-BATCH: cierre documental

Registro aditivo por la instrucción «GeoCeDG — Decisión autoral sobre los casos parciales y el cierre
DXF-BATCH» (2026-12-01). No altera fechas, aprobaciones ni resultados anteriores.

- **Estado de salida:** «DXF-BATCH — CLOSED: DOCUMENTARY CLOSEOUT COMPLETED UNDER THE AUTHOR'S
  AUTHORIZATION OF 2026-12-01», con las condiciones del autor verificadas en el registro de cierre §11.1.
- **Candidato de código:** `05a091cde3c4afe3e8b9f68cb3b31d69d8df6a43` (árbol
  `785790e1f5d8c0435ecb67f69c1f881e0f91a17d`), con `STATIC`, `PHASE` e `INTEGRATION` aceptadas.
- **Commits documentales descendientes:** `ea8f740b`, `191cdf8d` y el de esta entrada, sólo con
  `STATIC` documental.
- **Ratificado:**
  - smoke SMK-1 a SMK-9 satisfactorio;
  - BT-25 opción A;
  - BT-74 para el cierre técnico, con D-PKG-VERIFY obligatoria antes del cierre de packaging de 1.2.3;
  - admisión de memoria aprobada provisionalmente (D-MEM, D-MEM-PHYS);
  - deudas menores según su clasificación.
- **Casos parciales:**
  - aplazamiento aprobado de BT-42, BT-46 y BT-51;
  - aplazamiento aprobado de BT-27 y BT-41 bajo condición, verificada: seis defectos de integridad
    inyectados acaban todos en el rollback completo; para BT-41 se revisaron la contabilidad, la barrera
    y el orden del código;
  - los cinco siguen parciales, con deudas D-BT27 a D-BT51, fase prevista (endurecimiento de pruebas de
    la consolidación 1.2.3) y condiciones de reapertura;
  - ningún caso parcial pasa a `PASS`.
- **Mensaje de reproducción:** comprobado en inglés y en español.
- **D-CHK:** corrección obligatoria antes de promocionar a `main`. Inventario definitivo de deudas en el
  registro §11.3.
- Sin push, promoción a `main`, etiquetas, releases, paquetes ni `FINAL`. Versión `1.2.2`; G9B
  `DESIGNED — NOT AUTHORIZED`; `selfApproved=false`.

Referencia: [registro de cierre](../validation/pre_g9b_maint_a_dxf_batch_closeout_record.md).

## 2026-12-01 — PRE-G9B-MAINT-A-DXF-BATCH: corrección D-CHK

Registro aditivo por las instrucciones «GeoCeDG — Autorización de corrección D-CHK» y «GeoCeDG — Decisión
autoral D-CHK» (2026-12-01). No altera el cierre autoral de DXF-BATCH ni sus deudas aceptadas.

- **Causa:** el `OutOfMemoryError` de `checkstyleTest` se debe a la caché de predicción ANTLR del
  analizador Java de Checkstyle 12.2.0. Se conserva toda la ejecución y retiene 497 MiB en la rama (456 en
  `main`), frente al heap por defecto de 512 MiB del proceso de Gradle. Las pruebas nuevas tienen la misma
  densidad que el resto; los avisos no son la causa.
- **Corrección:**
  - `maxHeapSize = "1g"` sólo en `checkstyleTest` del módulo Desktop;
  - re-fijación del contrato `workspace.profile-authority` y de la identidad del catálogo en el registro,
    por el mecanismo oficial;
  - justificación en `docs/upstream/modified-files.yml`;
  - los 20 avisos de las pruebas de DXF-BATCH y el único aviso nuevo de su código principal
    (`GeoCeDGDocumentInsertion.java:1026`, sólo formato: `javap` sin diferencias en las instrucciones),
    corregidos;
  - ninguna regla desactivada ni fichero excluido.
- **Candidato corregido:** `ed35b4e80380561d6119d46fd324e6ab2892c9d1` (árbol
  `c9f41e15b3ee42263df32890a91c20a05a8c778f`), descendiente de `895aec93` por `d0150ea4` y `96da2b0c`.
  `STATIC`, `PHASE` (316 + 136 pruebas) e `INTEGRATION` (18/18; `checkstyle.desktop-test`
  `DIAGNOSTIC_CLEAR`) aceptadas; `INFRA_UNIT` rechazada sólo por el pin preexistente D-INFRA.
- **Smoke del autor:** conservado, porque no hay modificación semántica.
- **Promoción a `main`:** operación separada; requiere una autorización del autor que nombre el SHA y el
  árbol exactos.
- Sin push, promoción a `main`, etiquetas, releases, paquetes ni `FINAL`. Versión `1.2.2`; G9B
  `DESIGNED — NOT AUTHORIZED`; `selfApproved=false`.

Referencia: [registro correctivo D-CHK](../validation/pre_g9b_maint_a_dxf_batch_dchk_corrective_record.md).

## 2026-12-01 — GeoCeDG 1.2.3-P0: consolidación documental y planificación del release

Registro aditivo por el encargo autoral «GeoCeDG — 1.2.3-P0. Reconciliación final del roadmap,
consolidación documental y preparación de packaging/publicación» (2026-12-01). No altera fechas,
aprobaciones ni resultados anteriores.

- **Publicaciones inscritas:** `main` `9547ed79` → `a59f1faf12f900405c64209f719496c33b41dae1`
  (2026-11-29, INTEROP + INTEROP-UX-R1) y `a59f1faf` → `b834585fef608dcea9273eb2dd82571505656069`
  (árbol `6686c5db8c2c5ebcafd6defc99383f67bf844ac7`, 2026-12-01, DXF-BATCH con su cierre documental y
  D-CHK), por avance rápido no forzado; auditorías ignoradas por Git en el checkout principal.
- **Planificación A–E:** la línea `ROADMAP-1.2.3` y los informes de la puerta A, que sólo existían en
  ramas locales, se incorporan por fusión (`2f858205`); conservan el estado de su fecha.
- **Contenido de 1.2.3:** el producto de `main` `b834585f` sin funciones nuevas, más correcciones de
  guías, versión, pines y empaquetado.
- **Deudas:** D-PKG-VERIFY bloquea el cierre del empaquetado; D-INFRA tiene causa y reparación mínima
  identificadas; el endurecimiento de pruebas de DXF-BATCH queda pendiente de la decisión D-P0-1.
- **Secuencia planificada, no autorizada:** congelación documental, empaquetado y smoke del paquete,
  aprobación del release, publicación, limpieza y traspaso al libro.
- **Estado de salida:** `GEOCEDG-1.2.3-P0 — DOCUMENTARY CONSOLIDATION CANDIDATE — READY FOR AUTHOR
  REVIEW`. Versión `1.2.2`; sin push, etiquetas, releases, paquetes ni `FINAL`. G9B
  `DESIGNED — NOT AUTHORIZED`; `selfApproved=false`.

Referencias: [registro de estado](../validation/geocedg_1_2_3_consolidated_status_record.md) y
[plan operativo](../validation/geocedg_1_2_3_release_operations_plan.md).

## 2026-12-01 — GeoCeDG 1.2.3-P0: decisión autoral D-P0-1

Registro aditivo por la decisión «GeoCeDG 1.2.3 — Decisión autoral D-P0-1» (2026-12-01). No altera
fechas, aprobaciones ni resultados anteriores. Actualiza la viñeta «Deudas» de la entrada anterior del
mismo día, que dejaba el endurecimiento pendiente de D-P0-1.

- **Decisión:** el endurecimiento adicional de pruebas de DXF-BATCH (D-BT27, D-BT41, D-BT42, D-BT46,
  D-BT51, D-PARTIAL, D-FOCAL, D-N6 y D-TOKEN) se aplaza hasta después de la publicación de GeoCeDG
  1.2.3. Modifica expresamente la fase «consolidación 1.2.3» del registro de cierre de DXF-BATCH; el registro
  se conserva sin reescribir.
- **Conservado:** obligaciones, evidencia y condiciones de reapertura; los casos parciales,
  entre ellos BT-27, 41, 42, 46 y 51, siguen parciales. Las pruebas aplazadas se inscriben en el backlog posterior a 1.2.3 y no se inician
  automáticamente: su ejecución exige planificación y autorización según este roadmap.
- **Parada:** un defecto material de atomicidad, identidad, Undo/Redo, cancelación, rollback,
  persistencia, aislamiento o integridad documental observado en el empaquetado o el smoke detiene el
  cierre de 1.2.3 y obliga a reevaluar la obligación afectada. D-PKG-VERIFY y las comprobaciones de que el paquete 1.2.3
  funciona no se aplazan.
- **Estado:** `GEOCEDG-1.2.3-P0 — DOCUMENTARY CONSOLIDATION CANDIDATE — READY FOR AUTHOR REVIEW`, con
  D-P0-2 a D-P0-9 pendientes. Sin empaquetado, publicación, `FINAL`, limpieza ni G9B;
  `selfApproved=false`.

Referencias: [registro de estado](../validation/geocedg_1_2_3_consolidated_status_record.md) §6.2 y
anexo B; [matriz de validación de DXF-BATCH](../validation/pre_g9b_maint_a_dxf_batch_validation_matrix.md),
revisión 16.

## 2026-12-01 — GeoCeDG 1.2.3: R1, R2 y R3 (candidato de release congelado, sin publicar)

Registro aditivo por la instrucción «GeoCeDG 1.2.3 — R1 → R2 → R3» (2026-12-01). No altera fechas,
aprobaciones ni resultados anteriores.

- **Secuencia del autor:** `R1 → R2 → R3 → R4 → R5 → publicación de 1.2.3 → transición al libro`;
  sustituye los nombres de etapas del plan operativo P0, que se conserva sin reescribir.
- **R1:** registro de consolidación (`4a4013db`); correcciones focales de las guías EN/ES, del README,
  del manual de operaciones y del ejemplo de `windows-packaging.md` (`a4c5f749`); candidato técnico
  `T` `503994b68553940b33b800d0281214eedbbfe8e6` (árbol `3408f843952cd2f40f0c071e47de916dc2429521`)
  con la versión `1.2.3`, la fecha de versión provisional `2026-12-01` y la reparación D-INFRA (pin
  obsoleto desde U2-R1, sin cambio de activos). `STATIC`, `INFRA_UNIT`, `PHASE PRE-G9B-R6-PLUS-G`,
  `PHASE PRE-G9B-CU9` e `INTEGRATION` `ACCEPTED / COMPLETE`.
- **R2:** paquetes Windows x64 NC (ZIP, MSI y EXE) construidos desde `T` con la cadena de herramientas
  de 1.2.2; `PACKAGING` `ACCEPTED / COMPLETE`; composición y bloque legal iguales a los de 1.2.2, sin
  delta material de licencias. D-PKG-VERIFY satisfecha dentro del `GeoCeDG.exe` empaquetado y con la
  sonda O1-B; smoke del paquete y actualización desde 1.2.2 en Windows Sandbox correctos. La
  observación OBS-123-1 (carga de arranque) queda para clasificación del autor.
- **R3:** candidato y nueve activos congelados; evidencia en
  `artifacts/agent/geocedg-1.2.3-release-evidence/` del checkout principal; expediente de
  prepublicación con notas EN/ES, inventario, texto de etiqueta y procedimiento.
- **Estado de salida:** `GEOCEDG 1.2.3 — RELEASE CANDIDATE STAGED AND VERIFIED — PENDING R4/R5 AND
  AUTHOR PUBLICATION APPROVAL`. Sin push, promoción a `main`, etiqueta `v1.2.3` ni GitHub Release; sin
  `FINAL`. G9B `DESIGNED — NOT AUTHORIZED`; `selfApproved=false`.

Referencias: [registro de consolidación R1](../validation/geocedg_1_2_3_release_consolidation_record.md),
[registro del candidato](../validation/geocedg_1_2_3_release_candidate_record.md) y
[expediente de prepublicación](../validation/geocedg_1_2_3_publication_dossier.md).

## 2026-12-02 — GeoCeDG 1.2.3: aprobación autoral del candidato y consolidación R4

Registro aditivo. No altera fechas, aprobaciones ni resultados anteriores.

El autor realizó su smoke del paquete portable con resultado satisfactorio y **aprobó expresamente el
candidato técnico congelado de GeoCeDG 1.2.3** y los resultados de R1, R2 y R3: `T` =
`503994b68553940b33b800d0281214eedbbfe8e6` (árbol `3408f843952cd2f40f0c071e47de916dc2429521`), versión
1.2.3, fecha de versión 2026-12-01, PROFILE NC y los nueve artefactos congelados
([registro de aprobación](../validation/geocedg_1_2_3_author_approval_record.md)). En la misma
instrucción autorizó R4 y la parte no destructiva de R5, y excluyó la publicación en GitHub, la
etiqueta `v1.2.3`, la promoción a `main`, la reconstrucción de paquetes, `FINAL`, nuevas fases de
desarrollo y eliminaciones destructivas sin autorización específica. **1.2.3 está aprobada y no
publicada.**

R4, en un descendiente exclusivamente documental de `T`
([registro R4](../validation/geocedg_1_2_3_r4_consolidation_record.md)):

- registro de la aprobación con los textos literales del autor y las decisiones del 2026-12-01
  (fecha de versión, cierre sin `FINAL`, OBS-123-1, D-P0-2, D-P0-9, notas y etiqueta);
- política de releases «la etiqueta nombra el commit fuente construido», formalizada en
  [`docs/releases/README.md`](../releases/README.md), con una propuesta normativa no aplicada para
  `geocedg/specs/packaging/windows-packaging.md`; expediente de publicación revisado con
  `v1.2.3` → `T` y `main` → `P`;
- §0 de este roadmap y reducción de las filas de cabecera a su valor vigente, con su historia en el
  apéndice C;
- [registro de deudas](geocedg_debt_register.md) vivo;
- revisión de la reanudación futura de G9B, que sigue `DESIGNED — NOT AUTHORIZED`;
- [ficha de transición a `geocedg_book`](../validation/geocedg_1_2_3_book_transition_sheet.md).

`T`, los paquetes y la evidencia congelada no cambian. Este registro no autoriza la publicación ni
ninguna fase.

R5, en su alcance no destructivo y en otro descendiente documental de `T`
([registro R5](../validation/geocedg_1_2_3_r5_operational_closure_record.md)): verificación de R4 (`STATIC`
`ACCEPTED / COMPLETE`, `DOCUMENTARY_ONLY`), inventario y clasificación del entorno, copia verificada al
checkout principal de 684 ficheros de evidencia que sólo existían en worktrees retirables, plan de
eliminaciones en cuatro grupos (antes de publicar, después de publicar, conservar y decisión del autor)
y estado de suspensión y reanudación. No se ha eliminado nada.

## 2026-12-02 — GeoCeDG 1.2.3: aprobación de R4 y R5, grupo A y autorización de publicación

Registro aditivo. El autor **aprobó R4 y la parte no destructiva de R5**, mantuvo su aprobación del candidato
`503994b6` y **autorizó la operación de publicación** de GeoCeDG 1.2.3: `main` → `P` y etiqueta anotada `v1.2.3` →
`503994b68553940b33b800d0281214eedbbfe8e6` (árbol `3408f843952cd2f40f0c071e47de916dc2429521`), GitHub Release
titulada `GeoCeDG 1.2.3` con cuerpo bilingüe. Como `P` se crea después de la instrucción, la publicación espera
una confirmación breve del autor que nombre su SHA y su árbol (`AGENTS.md` §8.1)
([autorización de publicación](../validation/geocedg_1_2_3_publication_authorization_record.md)).

- Grupo A de limpieza ejecutado con salvaguardas: unos 1,7 GiB recuperados; conservados los elementos con
  ficheros de sólo lectura y los `GeoGebraUndoInfo` no atribuibles ([registro R5](../validation/geocedg_1_2_3_r5_operational_closure_record.md) §10).
- K15 y DT-2 aceptadas como limitaciones conocidas no bloqueantes y añadidas a las notas.
- Prioridad del autor: investigación específica de DT-2 después de publicar, para decidir si puede resolverse
  en 1.2.4; no ha empezado ([registro de deudas](geocedg_debt_register.md) §13).
- D-MEM-PHYS sigue sin fase definitiva; D-BT74-REG y el endurecimiento de DXF-BATCH, aplazados; G9B
  `DESIGNED — NOT AUTHORIZED`; distribución comercial no autorizada.

1.2.3 sigue sin publicar. Este registro no autoriza ninguna fase.

## 2026-12-02 — GeoCeDG 1.2.3 publicada

Registro aditivo. Con la confirmación exacta del autor de `P`, GeoCeDG 1.2.3 está **publicada** (2026-12-02T13:34:05Z):
`main` = `origin/main` = remoto = `2b1df18ddd62931c09ff44cf788838782e8105c1` (árbol `70488ae8dfd9172f4ca4bd38819537ffed805d63`), por avance
rápido directo sin forzar desde `b834585f`; etiqueta anotada `v1.2.3` (objeto `a5a5329e56cbd92c09de664bc0ce069fc76d397f`) sobre
`503994b68553940b33b800d0281214eedbbfe8e6`, el commit que construyó los paquetes; [GitHub Release](https://github.com/mpradovelasco/GeoCeDG/releases/tag/v1.2.3)
`GeoCeDG 1.2.3`, `latest`, con los nueve activos NC cuyos `digest` coinciden con los SHA-256 congelados.
Fecha de versión 2026-12-01; `FINAL` no ejecutado por decisión del autor. Limpieza posterior y bundles en el
[registro de publicación](../validation/geocedg_1_2_3_publication_record.md); [registro de release](../releases/v1.2.3.release.json).

Este registro no autoriza ninguna fase. La siguiente actuación técnica que el autor desea considerar es la
investigación de DT-2, que no ha empezado.

## 2026-12-02 — Apertura del ciclo de mantenimiento GeoCeDG 1.2.4 (P0)

Registro aditivo. Instrucción del autor del 2026-12-02, «GeoCeDG 1.2.4 — DT-2, recuperación de la verificación y
mantenimiento operativo» (transcripción íntegra sin versionar en `artifacts/agent/geocedg-1.2.4-p0/author-instruction-2026-12-02.md`
del checkout principal, SHA-256 `ee1fd38e456f9189582f41851725da1cc92ddffcb3783f3e30acf852ce012bb4`). Abre un ciclo focal de
investigación y mantenimiento con vistas a una futura GeoCeDG 1.2.4, antes de que el autor suspenda temporalmente el desarrollo para
centrarse en el libro. No es una etapa general de desarrollo del producto.

**Baseline comprobado** (2026-12-02): `main` = `origin/main` = remoto = `Q` `0829c196019c6380e2384273cbc6807ea10628ae` (árbol
`f732c2217eef196099e5e65253e091018021e368`); `v1.2.3` (objeto `a5a5329e56cbd92c09de664bc0ce069fc76d397f`) → `T`
`503994b68553940b33b800d0281214eedbbfe8e6` (árbol `3408f843952cd2f40f0c071e47de916dc2429521`), igual en local y remoto. Rama local de
integración `integration/geocedg-1.2.4` desde `Q`; los deltas de A, B y C van en ramas propias (`research/geocedg-1.2.4-a-dt2`,
`research/geocedg-1.2.4-b-dcu2`, `maintenance/geocedg-1.2.4-c-ops`) que parten del commit de P0. Sin cambios en `main`.

**Reconciliación del cierre de 1.2.3.** La auditoría no versionada `13-final-closure.txt` confirma la promoción de `Q`, la release y la
etiqueta intactas, R1–R5 cerradas y el puente editorial en `PUBLIC_RELEASE:v1.2.3` con `EDITORIAL BASELINE STALE` (esperado mientras el
libro siga en v1.2.2). Las filas de cabecera y el §0 dejan de presentar la promoción de `Q` como pendiente. El registro de publicación §6
conserva su texto histórico. B4/B6, D1, D16, D17 y los seis ejecutables de `%TEMP%\g123s` quedan conservados por sus atributos de sólo
lectura; D8 sigue diferido; la limpieza no se reabre. Las cuatro obligaciones BUNDLE-GEN quedan inscritas como filas distintas del
[registro de deudas](geocedg_debt_register.md) §5; el alcance del ciclo, en su §14.

| Bloque | Ids | Autorizado el 2026-12-02 | No autorizado | Puerta |
|---|---|---|---|---|
| A | DT-2 | investigación completa: evidencia, representación DXF, caracterización matemática, reproducción, alternativas en tres niveles, diseño y validación propuestos | modificar el importador DXF; cambios de semántica geométrica, identidad, persistencia o núcleo | A: expediente con recomendación; aprobación autoral del diseño antes de tocar el producto |
| B | D-CU2, FINAL-INVENTORY-STALE | reproducción, caracterización y diagnóstico causal; auditoría de inventarios y procedimiento de regeneración | cambiar oráculos, tolerancias o modelos; excluir pruebas de las suites `FINAL`; ejecutar `FINAL` | B: causa demostrada o incertidumbre residual, propuesta y plan de recuperación |
| C | BUNDLE-GEN-1…4 (con UPSTREAM-BOUNDARY), ICONS-5-TEXT (D-P0-2 b), BRAND-STATUS-TEXT (sólo caracterización y propuesta), TAG-POLICY; bundles candidatos de validación | correcciones focales inequívocas, compatibles con los contratos y sin cambio funcional, con su verificación focal | nuevas decisiones de licencia, marca o redistribución; relajar la política UTF-8; normalizar los DXF; bundles definitivos | C: candidato local, actuaciones terminadas separadas de las propuestas |

**Dependencias y gates.** La regeneración de `final.desktop` exige evidencia ejecutada y aprobada, y por tanto la corrección de D-CU2; los
inventarios se regeneran una sola vez sobre el candidato integrado, después de cualquier prueba que añadan A o C. ICONS-5-TEXT y
BRAND-STATUS-TEXT mueven la entrada pinada `assets-manifest.yml` (re-fijado en el mismo commit e `INFRA_UNIT`). TAG-POLICY edita
`windows-packaging.md`, entrada de empaquetado (`EXECUTABLE`), no un cambio documental. Los bundles candidatos siguen a BUNDLE-GEN-1…4; los
definitivos se generan sólo sobre el baseline publicado de 1.2.4. A y C sólo comparten el directorio de fixtures DXF (BUNDLE-GEN-2 y las
posibles pruebas de A). Verificación ordinaria `CORE + FOCUSED`, con `STATIC`, `INFRA_UNIT` y `documentary-descendant` según el contrato
activado; ningún `FULL`/`FINAL` sin autorización expresa.

**Perspectiva de integración** (no autorizada): integrar los candidatos compatibles; verificaciones focales e integradas; evaluar un `FINAL`
único sobre un candidato congelado preparado según la regla prospectiva de `verification-levels.md`; versión y metadatos; paquetes Windows
NC, D-PKG-VERIFY, smoke empaquetado y actualización desde 1.2.3; aprobación autoral; publicación con autorización exacta (`AGENTS.md`
§8.1); bundles definitivos. Que 1.2.4 incluya una corrección de DT-2 depende de la investigación y su validación.

**Fuera de alcance**: G9B y sus fases dependientes; NURBS nativas (MAINT-A-R); MAINT-A-DXF1b y MAINT-A3 salvo decisión expresa;
endurecimiento general de DXF-BATCH; D-MEM y D-MEM-PHYS; D-O9; K15; OBS-123-1; DT-1 salvo dependencia inseparable demostrada con DT-2 y
decisión del autor; distribución COMMERCIAL; funcionalidades no justificadas por los tres bloques; `geocedg_book`.

Este registro no autoriza ninguna fase de producto. G9B `DESIGNED — NOT AUTHORIZED`.

## 2026-12-02 — Resolución autoral de las decisiones de 1.2.4 (segunda sesión)

Registro aditivo. Instrucción del autor del 2026-12-02, «GeoCeDG 1.2.4 — Resolución de decisiones, implementación, integración y
validación coordinada», registrada literalmente en la [resolución autoral](../validation/geocedg_1_2_4_author_resolution_record.md) (transcripción sin versionar
`artifacts/agent/geocedg-1.2.4-s2/author-resolution-2026-12-02.md` del checkout principal, SHA-256
`9b8891441aa78fac6092ae44cffa59b418940d52b507281213aefd94fb69f6ba`).

El autor aprueba P0, la investigación de DT-2, el diagnóstico de D-CU2 y las cinco correcciones de C, y resuelve las 18 decisiones:
D-A1 opción R con sus precisiones; D-A2 implementación en el adaptador DXF; D-A3 dos o tres fixtures auténticos de AutoCAD con bytes
preservados; D-A4 comprobación RA-1 por el autor, que no bloquea; D-A5 guías y notas; D-B1 opción B-1 con salvaguardas (B-1.1 a B-1.5);
D-B2 productores `final.*` e inventarios, condicionados; D-B3 renovación de `pre-g9b-cu2.shared` y, si procede, de las otras cuatro;
D-B4 conservación del worktree `GeoCeDG-wt-maint-a-dxf-batch`; D-B5 sondeo acotado del corpus CU; D-C1 representación `hash-only`;
D-C4 nueva política de contenido incorporado y referenciado (presupuestos de 5 M de tokens, 50 MB y 16 000 tokens por trozo como
objetivo; `maximum_files` hasta 3000 y ampliaciones focales hasta 10 M sólo si se justifican; opción (c) para el fixture de huellas);
D-C8 lectura de `UPSTREAM.md` desde el blob; D-C5 revisión focal de 18 entradas; D-C6 esquema y comprobación `static.upstream-boundary`
de aceptación en `STATIC`; D-C2 retirada de la cláusula obsoleta de BRAND-STATUS-TEXT; D-C3 política prospectiva de avisos fechados;
D-C7 integración de C en primer lugar.

Autoriza además una única campaña `FINAL` exhaustiva del candidato técnico integrado, condicionada a sus precondiciones, y la
preparación local de GeoCeDG 1.2.4 (versión, paquetes NC, D-PKG-VERIFY, instalación y actualización desde 1.2.3, expediente local de
publicación). Objetivo de la sesión: `GEOCEDG 1.2.4 — RELEASE CANDIDATE STAGED AND VERIFIED — PENDING AUTHOR APPROVAL AND
PUBLICATION AUTHORIZATION`. No autoriza publicar, promover `main`, crear etiquetas ni GitHub Releases, generar bundles definitivos ni
modificar `geocedg_book`. Fuera de alcance: G9B y dependientes, NURBS nativas, A-DXF1b, A3, DT-1, endurecimiento general de
DXF-BATCH, D-MEM, D-MEM-PHYS, D-O9, K15, OBS-123-1, regularización masiva de avisos históricos y distribución COMMERCIAL.

Este registro no autoriza ninguna fase de producto. G9B `DESIGNED — NOT AUTHORIZED`.

## 2026-12-03 — GeoCeDG 1.2.4: integración, campaña FINAL y candidato local (segunda sesión)

Registro aditivo; detalle en el [registro del candidato](../validation/geocedg_1_2_4_release_candidate_record.md).
C2 (`eefce289`), A (`dcc5ba74`, `d28e539d`) y B (`5315a623`, `51615c66`) integrados en `integration/geocedg-1.2.4`
(`51a6e20c`, `0e6435b3`, `7351a6a6`); registro upstream y avisos D-C3 (`2d9f229c`, `3abdb7f2`); versión 1.2.4 con fecha
2026-12-02 (`05327a61`); inventario JUnit regenerado: candidato técnico `T` = `61aff08c80e82aa8fdd01a045de75ffc432d7385`
(árbol `ff4f1df9ac7a5fcbac70aa0aaa7711e4f586603a`). `STATIC`, `INFRA_UNIT`, `WORKSTATION` y `FINAL -PlanOnly` aceptados
en `T`. La campaña `FINAL` única (`verification-de7ace6f…`) quedó `REJECTED_VERIFICATION_CORE / INCOMPLETE`: 43/43
contratos satisfechos y ninguna prueba fallida, pero 5 identidades exigidas de `Maintenance120ConeInteractionDesktopTest`
se omitieron porque el modelo del autor no está instalado en este equipo. No se relabela ni se repite sin decisión
agrupada del autor. Paquetes NC locales de `T` construidos y validados (`PACKAGING` ACCEPTED, D-PKG-VERIFY en dos
niveles, smoke empaquetado con los casos DT-2, instalación y actualización MSI y EXE desde 1.2.3 en Windows Sandbox);
bundles candidatos v2 (`source`, `knowledge`, `frontend-dxf`, `locus-v2`) generados y verificados sobre `T`. Nada se ha
publicado: sin push, etiqueta, promoción de `main` ni GitHub Release. Ninguna fase de producto está autorizada; G9B
`DESIGNED — NOT AUTHORIZED`.

## 2026-12-03 — GeoCeDG 1.2.4: corrección R1, autosuficiencia de las verificaciones y segunda campaña FINAL

Registro aditivo; detalle en el [registro del candidato](../validation/geocedg_1_2_4_release_candidate_record.md) §22.
Por la autorización del autor de 2026-12-03, su modelo `InterCilConoObliqueFinal.cedg` (SHA-256 `5e057a71…`) es el nuevo
modelo de referencia de `Maintenance120ConeInteractionDesktopTest`, versionado en
`models/regression/maintenance-120-cone-interaction/`; la identidad anterior `de9d494e…` queda histórica. Las cinco
pruebas se ejecutan sin omisiones y pasan, con preparación del escenario y referencias ajustadas focalmente y oráculos,
tolerancias y aserciones sin cambios. Por la regla permanente de autosuficiencia de las verificaciones (misma fecha), la
auditoría de `FINAL` versionó también `InterCilConoOblique_2.cedg` (`4cde946e…`) y `Revision3.cedg` (`35195549…`), la
regla consta en `AGENTS.md` §14 y en `verification-levels.md`, y la comprobación preventiva
`static.verification-input-locality` (con `infra.verification-input-locality`) entra en `STATIC`, `INTEGRATION` y
`FINAL`. Candidato correctivo `T2` = `b1cdd454b44da1214c3e0b370e15b5e5c859fa4e` (árbol
`bbc8b3c8f72ec098cade260d556f58601682e4df`), hijo de `D` `90e98d29`: `STATIC`, `INFRA_UNIT`, `WORKSTATION` y
`FINAL -PlanOnly` aceptados; segunda campaña `FINAL` (`verification-0b5c3418…`) `ACCEPTED / COMPLETE`, 45/45 contratos,
con recibo `22cec0df…`. La primera campaña sobre `T` no se relabela. Paquetes NC reconstruidos desde `T2` y validados
(`PACKAGING` ACCEPTED, D-PKG-VERIFY en dos niveles, smoke empaquetado, instalación y actualización MSI y EXE desde 1.2.3
en Windows Sandbox). Estado: `GEOCEDG 1.2.4 — RELEASE CANDIDATE STAGED AND VERIFIED — PENDING AUTHOR APPROVAL AND
PUBLICATION AUTHORIZATION`. Nada se ha publicado: sin push, etiqueta, promoción de `main` ni GitHub Release. Ninguna
fase de producto está autorizada; G9B `DESIGNED — NOT AUTHORIZED`.

## 2026-12-03 — GeoCeDG 1.2.4: aprobación autoral y preparación de la publicación

Registro aditivo. El autor comunica que el smoke autoral sobre el candidato empaquetado `T2`, incluida RA-1, es
satisfactorio, y aprueba `T2` = `b1cdd454b44da1214c3e0b370e15b5e5c859fa4e` (árbol
`bbc8b3c8f72ec098cade260d556f58601682e4df`) y su alcance; confirma la fecha de versión `2026-12-02` y autoriza el cierre
y la publicación de GeoCeDG 1.2.4, PROFILE NC, bajo confirmación exacta
([registro de la aprobación autoral](../validation/geocedg_1_2_4_author_approval_record.md)). El
[expediente de publicación](../validation/geocedg_1_2_4_publication_dossier.md) fija las notas EN/ES propuestas, los
nueve activos de `windows-1.2.4-nc-candidate-r1`, la etiqueta `v1.2.4` sobre `T2` y el procedimiento de `AGENTS.md`
§8.1. La primera campaña `FINAL` sobre `T` conserva su resultado histórico. Pendientes: confirmación exacta, publicación,
registro canónico de release, bundles definitivos y retirada de worktrees con autorización específica. G9B
`DESIGNED — NOT AUTHORIZED`.

## 2026-12-03 — GeoCeDG 1.2.4 publicada

Registro aditivo. Con la autorización exacta del autor, `main` avanzó sin forzar de `0829c196` a `P` =
`afbfedb834d89d543ab398270cfb82bfc409c848` (árbol `d21cd8bebe50b27d1369452c85570466e09c4b5c`; el servidor registró la
excepción administrativa de la regla de rama); la etiqueta anotada `v1.2.4` (objeto `1f60b55f…`) apunta a `T2` =
`b1cdd454b44da1214c3e0b370e15b5e5c859fa4e`; la GitHub Release «GeoCeDG 1.2.4» se publicó el 2026-12-03T11:27:08Z como
`latest`, con los nueve activos NC de `T2`, contrastados por nombre, tamaño y `digest`, y descargados de forma anónima
con los mismos SHA-256. Las notas publicadas incorporan la precisión del autor sobre la máscara 2 del código de grupo
70. Registro canónico `docs/releases/v1.2.4.release.json`. Bloques A, B y C cerrados; pendientes los bundles
definitivos y la retirada de worktrees con autorización específica
([registro de publicación](../validation/geocedg_1_2_4_publication_record.md)). G9B `DESIGNED — NOT AUTHORIZED`.
