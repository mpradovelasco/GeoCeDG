# PRE-G9B-MAINT-INTEROP-UX-R1 — informe del candidato

| Campo | Valor |
|---|---|
| Operación | «GeoCeDG — PRE-G9B / GeoCeDG 1.2.3 — Encargo A», línea `PRE-G9B-MAINT-INTEROP-UX-R1` (§6, §12, §13 A-1), autorizada por el autor el 2026-11-27 |
| Estado | `PRE-G9B-MAINT-INTEROP-UX-R1 — CORRECTED — VERIFIED CANDIDATE — PENDING AUTHOR SMOKE` (resolución focal, §12; candidato `ec0b9c4a`). Antes: `IMPLEMENTED — VERIFIED CANDIDATE` sobre `6fc56d05`. `selfApproved=false`. No aprueba ningún incremento, enmienda ni puerta |
| Rama | `closeout/pre-g9b-maint-interop-ux-r1`, worktree `GeoCeDG-wt-maint-interop-ux-r1` |
| Registro de decisiones | [`pre_g9b_maint_interop_author_decisions.md`](pre_g9b_maint_interop_author_decisions.md), entradas AD-7 y AD-8 (nuevas) |
| Guía de smoke focal | [`pre_g9b_maint_interop_ux_r1_author_smoke_guide.md`](pre_g9b_maint_interop_ux_r1_author_smoke_guide.md) |
| Clase de verificación | `INTEGRATED_PHASE`, fijada al empezar la línea: `STATIC` + `PHASE` `PRE-G9B-MAINT-A-DXF0`, `PRE-G9B-MAINT-A-DXF0-RC`, `PRE-G9B-MAINT-A-DXF0-EXP` y `PRE-G9B-MAINT-A-DXF1` + `INTEGRATION` (`CORE + FOCUSED`; motivos en §8). `FINAL = NOT AUTHORIZED`, no ejecutado |
| `GUIDE_IMPACT` | `UPDATED`: `docs/user/geocedg_user_guide_en.md`, `docs/user/geocedg_user_guide_es.md` (fila **Archivo** de 3.2, «Inspection»/«Inspección» de 11.12, límites conocidos) |
| Impacto de bootstrap | `BOOTSTRAP IMPACT — NO CHANGE REQUIRED`: no cambian requisitos de la estación, toolchain, entradas de verificación ni supuestos del bootstrap de Windows; el validador del perfil solo admite un identificador de acción más |

## 1. Base y candidato

| Identidad | Commit | Árbol |
|---|---|---|
| Base publicada (`main`) | `9547ed7979bb91f1b4eb66a5b7122b5fb59aa35f` | `0244b10ed2d6bd2a27b2b7a6d498565c794fd6f6` |
| Candidato INTEROP-CLOSEOUT-R1 | `4d5d1cefbcfa3265cc261437d293adbc0410466d` | `214e273f77f38a68e8f9d09c2d502690280e0e5b` |
| Punto de partida (descendiente documental de R1) | `5a14f806e29244fe68611d87353620731dac27b3` | `8b8c5a21201b1436883ce32c8b1a019c2e396b33` |
| Conjunto de cambios | `4d4418f437292f4e399cbfa58c43e2108b76d0e5` | `36147179044f2d1ca630820ad250bc050e350492` |
| **Candidato congelado y verificado** (inventario) | `6fc56d059681f7be5794230fc7756c3e079c4e40` | `b5bd537af8139ee0a564ac4103e428d970d09539` |
| Descendiente documental | el commit que añade este informe y la guía de smoke | — |

## 2. Acceso al gestor de referencias DXF (§6.1)

**Caracterización.** El menú de GeoCeDG se genera desde el manifiesto del perfil
`apps/geocedg/application-profile.yml` (AGENTS §5): `GeoCeDGMenuBar` proyecta `menu_sections`
y `presentation_groups`, `GeoCeDGProfile` valida catálogo, clústeres y grupos (recuento fijo de
acciones), `GeoCeDGActionRegistry` enlaza cada `target.symbol` con su adaptador, y
`tools/agent/workspace-profile-validation.ps1` (contrato `workspace-profile.product`) admite
solo identificadores aprobados. El gestor existente es `GeoCeDGDxfReferenceDialogs.openManager`,
que hasta ahora solo abría la acción de importación cuando había referencias.

**Diseño.** Acción nueva del catálogo `import.dxf-reference-manager` (`product-action`,
`stable`, sin bandera, `read-only`, símbolo `geocedg.import.dxf-reference-manager`, textos
`geocedg.action.ManageDxfReferences.*`), en **Archivo → Insertar**, inmediatamente **antes** de
**Importar referencia DXF…**. Se descartó colocarla después: la decisión autoral R1 (registro
A-DXF0, §2) fija la importación como última entrada de Archivo → Insertar, y la prueba
`PreG9BMaintADxf0R1DesktopTest.r11ActionIsTheLastEntryOfFileInsertWithItsNames` lo comprueba; así
ambas instrucciones se cumplen y las dos entradas DXF quedan juntas. Nombres: «Manage DXF
References…» / «Gestionar referencias DXF…».

La acción llama a `AppGeoCeDG.manageDxfReferencesAction()` → `GeoCeDGDxfReferenceImport.manage()`
→ el mismo puerto `Manager` (`openManager`): no hay segundo gestor ni selección por el dibujo.
Abrir la ventana solo lee el almacén y la construcción (`entries()`, estado del resolvedor): no
toca `Construction`, no crea Undo, no cambia identidades, persistencia ni estado guardado. El
estado vacío existente («No DXF reference in this document.» / «No hay referencias DXF en este
documento.») se conserva. Todas las operaciones de la ventana (Detalles, Mostrar/Ocultar,
Renombrar, Exportación DXF, Quitar, Convertir, Aproximar, Informe de la sesión, Importar)
quedan sin cambio.

Consecuencias necesarias, con precedente A-DXF0: catálogo 138 → 139 en `GeoCeDGProfile` y en
trece literales de diez clases de prueba; las listas de Archivo → Insertar de
`PreG9BMaintADxf0R1DesktopTest` y `PreG9BR6PlusF3SurfaceAndStylesTest`; el validador del perfil
admite la acción (y comprueba que sigue `stable`, sin bandera, `read-only`); su entrada en
`verification-static-contracts.json` y el pin `static_contracts` del registro se re-fijan con
`Get-VerificationCanonicalTextSha256` (método validado reproduciendo el pin de la base
`91ac3db1…`; nuevo `9c5a841f…`, catálogo `8790dfdc…`); entrada nueva en la matriz de cobertura
de la guía (COVERED 284 → 285).

**Modificación de una herramienta de verificación, pendiente de ratificación (D-UX-3).** El
cambio de `tools/agent/workspace-profile-validation.ps1` es una modificación de herramienta de
verificación exigida por la acción autorizada en §6.1: el validador mantiene un catálogo cerrado
de identificadores de acción autorizados, y sin la entrada nueva el contrato
`workspace-profile.product` rechaza el perfil (precedente A-DXF0, `902f8d4f9d`). El Encargo A
§12 exige autorización para modificar herramientas de verificación; esta modificación queda
**PENDIENTE DE RATIFICACIÓN AUTORAL** (decisión D-UX-3: ratificar / retirar la acción). El
comentario del `.ps1` («authorized by the author on 2026-11-27 (Encargo A section 6.1)»)
exagera esa autorización; su corrección se difiere (§11).

## 3. Localización (§6.2, deuda D2)

Mecanismo existente: `localized_text` del perfil (EN/ES), leído con `GeoCeDGProfile.getText`.
`GeoCeDGDxfExportController` toma de ahí todos los textos visibles de la opción de referencias
importadas de la exportación DXF: casilla, etiqueta, línea de resumen, **Review…**/**Revisar…**,
título y columnas de la ventana, estados (reutiliza `DxfConversion.State.*` del gestor), notas
«Same data as» y «Outside the tested AutoCAD 2026 envelope», avisos, nota de elecciones, mensaje
de población vacía con referencias y la parte de referencias del informe. Son 29 claves
`DxfReferenceExport.*` más las cinco de la acción. El inglés es idéntico byte a byte al anterior
(las constantes que usan las pruebas se derivan ahora del perfil). Códigos, condiciones,
recuentos, identificadores, disposiciones, la naturaleza (`RATIONAL`…) y los mensajes de los
diagnósticos compartidos no se traducen.

El aviso de §12.4 punto 4 de `cedg-reference-export/v1` está citado normativamente en inglés:
**la especificación no se modifica**. Solo su representación en la interfaz se localiza; en
inglés es exactamente `DxfReferenceAutoCadEnvelope.message(...)`, y el sidecar sigue escribiendo
el texto inglés del contrato.

**Decisión autoral D-UX-1.** `cedg-reference-export/v1` §11 dice que el aviso es «the same text
… in the report and, for a written reference, in the sidecar»; tras D2 eso solo se cumple en
inglés. La especificación no se ha editado. Opciones:

- (a) **Aceptar una precisión** de §11 (texto propuesto): «Review… and the report show the same
  warning (code and exceeded conditions) in the product language; the sidecar keeps the English
  text of §12.4 item 4.»
- (b) **Mantener el inglés en todas partes**: la ventana y el informe vuelven a mostrar el texto
  inglés del aviso también con la interfaz en español (cambio de producto en un candidato
  nuevo).

Alcance no cubierto, por decisión de mínimo cambio: el resto del diálogo DXF heredado
(G5/G9X1, `DxfExportPreflightPresentation`, mensajes de validación) sigue en inglés, limitación
ya declarada en ambas guías y ahora acotada en ellas.

## 4. Smoke Classic y registro de smokes (§6.3)

- Guía RC, recorrido 9: Guardar como admite `.cedg` (o `.ggb`); el objetivo sigue siendo la
  conservación opaca de las referencias. Fila «Corrección» en la cabecera.
- AD-7 (nueva): `AUTHOR_SMOKE = PASS — AUTHOR REPORTED` para RC, EXP y DXF1, con las palabras
  del autor y las tres observaciones literales; las decisiones de DXF-BATCH no se registran ahí.
  Las guías de R1 prepararon los smokes para el candidato `4d5d1cef`, pero la instrucción del
  autor de 2026-11-27 no nombra la compilación sobre la que se ejecutaron: **decisión D-UX-2**,
  se pide al autor que confirme el SHA (o indique cuál fue). Ninguna entrada anterior se
  reescribe.

## 5. Precisión A-4 y revisión de enmiendas (§6.4)

`cedg-reference-store/v1` §7.2, frase final sustituida en el candidato `6fc56d05` (fila
«Precision A-4» en la cabecera, pendiente de revisión autoral): leer, conservar y reescribir los
bytes siguen en `MyXMLioJre`; los descartes se hacen desde `AppD` (`clearConstruction` para New
y `openURL`; `runApiDocumentReplacement` para el reemplazo API, `GgbAPID.setXML`), con remisión
a `DEBT-INTEROP-CLASSIC-API-SAME-XML`. Ninguna regla cambia. Esa primera redacción, verificada
con el candidato, es imprecisa en dos puntos (atribuye `openURL` a `AppD` y omite
`AppD.reset()` sin archivo); su corrección es D-UX-5 (§11), diferida. Observación sin cambio: la
fila `AppD` de §13 tampoco menciona esos descartes.

Revisión de solo lectura de RX-A1, RX-A2 (con AR-1/AR-2), AX-D6, D-INT-1 y KD-1 frente a sus
registros. **Nada se ha aplicado**; cada hallazgo es una decisión del autor con la opción «sin
cambio». D-INT-1 es coherente (el nivel 1 se enuncia más amplio que el comportamiento fuera de
`<geocedgBSpline>`, igual que la propia decisión AD-4).

| Decisión | Hallazgo | Texto correctivo propuesto | Opciones |
|---|---|---|---|
| D-UX-4a | RX-A2, transcripción: `dxf-reference-export.md` §12.4 punto 2 (líneas 568-571) dice «up to `2e-5` of it» y «a margin of more than 40 (C1) and 500 (C2) over the largest failing value observed»; el registro RX-A2 §4 (línea 157) da para C2 100 sobre el mayor fallo del descubrimiento (`9.999e-5`) y 500 sobre el mayor de la validación (`1.99e-5`) | «… (up to `9.999e-5` of it in discovery and `1.99e-5` in validation) … The thresholds keep a margin of more than 40 (C1) and 100 (C2, 500 over the validation maximum) over the largest failing value observed.» | aplicar / sin cambio |
| D-UX-4b | RX-A2 y AD-5, atribución: «2 of the 50 references of the conformance corpus» (línea 577) procede del corpus de falsos positivos del registro RX-A2; las frases de los 228 y 31 casos (579-581) figuran bajo «Precision AR-1/AR-2, author decision AD-5» sin estar en AD-5; AD-5 dice que no edita contratos y se cita como autoridad del texto | «… on 2 of the 50 references of the false-positive corpus of the RX-A2 record …»; mover las frases 228/31 fuera del párrafo AR-1/AR-2 con la cita «(RX-A2 record)»; añadir a AD-5 una nota de que el texto de la precisión lo preparó el coordinador de R1, pendiente de revisión autoral | aplicar / sin cambio |
| D-UX-4c | RX-A1: §14 (línea 634) y §12.1 (línea 468) mantienen que un lector que rechaza la `SPLINE` es condición de parada, sin la acotación de la envolvente del párrafo RX-A1 (640-644) | §14: «Stop if: a conformance reader rejects the rational `SPLINE` inside the experimental envelope of §12.4 (amendment RX-A1) …»; §12.1: «… is a stop condition (§14) when the reference is inside the envelope of §12.4; outside it is a documented reader limitation.» | aplicar / sin cambio |
| D-UX-4d | KD-1: `dxf-spline-approximation.md` §13.1 (líneas 663-664) conserva «Both stay inside the GeoCeDG family code (`org.geocedg.common.kernel.bspline`, `AlgoBSpline`)» y la fila de la tabla de §18 (línea 755) no se enmendó, aunque AD-6 autoriza §13.1, §18 y AX-D13 | §13.1: «Both stay inside the GeoCeDG family code …, except the one-call hook of amendment KD-1 in `Construction.replacePrepared`, and change no grammar (decision AX-D13).»; fila de §18: añadir «; one call in `org.geogebra.common.kernel.Construction.replacePrepared` (amendment KD-1)» | aplicar / sin cambio |
| D-UX-4e | AX-D6: la cabecera dice que la enmienda cambia «the paragraph that froze the label as a closeout gate»; ese párrafo («All constants are `PENDING_VALIDATION_IN_MAINT_A_DXF1` …», líneas 431-437) sigue intacto y se añadió otro después | cabecera: «… §8 (table, proposal and a paragraph added after the one that froze the label, which stays as historical text superseded by it) …», o marcar el párrafo antiguo como «(historical, superseded by amendment AX-D6)» | aplicar / sin cambio |

## 6. Pruebas focales (§6.5)

| Clase (Desktop, aplicación real) | Pruebas | Selección |
|---|---|---|
| `PreG9BMaintInteropUxR1ManagerAccessTest` | 6: posición y nombres EN/ES en Archivo → Insertar; documento sin referencias (estado vacío, operaciones sin efecto); referencias importadas, dos aperturas; guardado y reapertura sin el DXF; Detalles, Renombrar, Mostrar/Ocultar, Quitar con confirmación y Convertir desde la ventana abierta por la acción nueva; ventana en español. La ventana modal y sus `JOptionPane` son los reales; el selector de archivos falla la prueba si se invoca. Abrir y cerrar no cambia la sección `<construction>`, el snapshot del almacén (misma instancia), el tamaño del historial de Undo, Undo/Redo posibles ni el estado guardado | `pre-g9b-maint-a-dxf0-rc.desktop` |
| `PreG9BMaintInteropUxR1ExportLocalizationTest` | 3: inglés idéntico y igual al aviso compartido del sidecar, estados EN/ES, 29 claves con español propio; opción y ventana **Revisar…** en español con aviso de envolvente; mensaje de solo referencias e informe en español con códigos sin cambio | `pre-g9b-maint-a-dxf0-exp.desktop` |

Bucle de desarrollo (Gradle directo, no evidencia de aceptación): unión de las selecciones
Desktop de A-DXF0, RC, EXP, DXF1 y `core.desktop` más las dos clases: 66 clases, 636 pruebas, 0
fallos. Ambas clases registradas en `docs/upstream/modified-files.yml`, con frases de propósito
añadidas a `AppGeoCeDG`, `GeoCeDGActionRegistry`, `GeoCeDGDxfExportController` y
`GeoCeDGDxfReferenceImport`.

## 7. Inventario y pines

Productores oficiales sobre el commit limpio `4d4418f4`
(`tools/agent/checks/gradle-test-evidence-producer.ps1`, evidencia en
`artifacts/agent/ux-r1-inventory-4d4418f4/`) y `tools/agent/update-verification-junit-inventory.ps1`:

| Evidencia | Resultado | SHA-256 |
|---|---|---|
| `discovery.shared` (dry run) | `COMPLETED`, 7 353 sin cambio | `b90f6a6de5939cb9ce099ba6af953c10ccab2f3a5c421752a497657aa23d75b7` |
| `discovery.desktop` (dry run) | `COMPLETED`, 2 718 → 2 727 | `269561097d515f9c11f6254dec770e118b4c0b1d05776bb6b3a2be7971be31f8` |
| `pre-g9b-maint-a-dxf0-rc.desktop` (ejecutada) | `COMPLETED`, salida 0, 235 → 241 | `b84ada80fe664e195c48b4fcbc0c487e0e997b4787fe39bbe154bcb63d777e33` |
| `pre-g9b-maint-a-dxf0-exp.desktop` (ejecutada) | `COMPLETED`, salida 0, 174 → 177 | `e7f4b9f8e062ae8ae021aace9d1f9f6f7975e5e508daa5763b8814d9e5883e0e` |

`4d4418f4` se añadió como identidad de entrada de las dos selecciones. Pin del inventario:
`1f0c0d17…` → `8d71f16a64241d024dd33b23002a5e7384d382f6c7393c4701b55c0bcfa061e1` (método
validado reproduciendo el pin de la base). `final.*` no se refresca (deuda CU2, como en R1).

## 8. Verificaciones del candidato exacto

Sobre `6fc56d05`, worktree limpio, `git diff --check 9547ed7979bb HEAD` sin salida (código 0).
Cada recibo tiene `candidate_commit` `6fc56d05…` y `candidate_tree` `b5bd537a…`, y su
`result_hash` recalculado con `Get-VerificationResultHash` coincide. Comando:
`pwsh -NoProfile -File tools\agent\verify.ps1 <perfil> -LogDirectory artifacts\agent\<registro>`,
salida 0 en todos.

| Perfil | Ejecución | Veredicto | Pruebas | Registro |
|---|---|---|---|---|
| `STATIC` | `verification-68be3100202d42228939465b63221247` | `ACCEPTED` / `COMPLETE` (3/3) | — | `artifacts/agent/ux-r1-static-6fc56d05` |
| `PHASE PRE-G9B-MAINT-A-DXF0` | `verification-984b307765ed425b87a6fbbfca630804` | `ACCEPTED` / `COMPLETE` (6/6) | shared 90; Desktop 313; 0 fallos | `artifacts/agent/ux-r1-phase-a-dxf0-6fc56d05` |
| `PHASE PRE-G9B-MAINT-A-DXF0-RC` | `verification-c7af627c5e8f4211aafa59e2188e870d` | `ACCEPTED` / `COMPLETE` (6/6) | shared 45; Desktop 241; 0 fallos | `artifacts/agent/ux-r1-phase-rc-6fc56d05` |
| `PHASE PRE-G9B-MAINT-A-DXF0-EXP` | `verification-c8477400fdbb436ca3822c9a96695305` | `ACCEPTED` / `COMPLETE` (6/6) | shared 166; Desktop 177; 0 fallos | `artifacts/agent/ux-r1-phase-exp-6fc56d05` |
| `PHASE PRE-G9B-MAINT-A-DXF1` | `verification-3e729ce61cb04530ac0be4ec668db3c3` | `ACCEPTED` / `COMPLETE` (6/6) | shared 106; Desktop 79; 0 fallos | `artifacts/agent/ux-r1-phase-dxf1-6fc56d05` |
| `INTEGRATION` | `verification-7c8da78cf47d494997cbe5df277de988` | `ACCEPTED` / `COMPLETE` (18/18) | `core.shared` 453; `core.desktop` 126; 0 fallos | `artifacts/agent/ux-r1-integration-6fc56d05` |

Diagnósticos: solo los permanentes (`diagnostic.governance` FINDING,
`diagnostic.historical-consistency` UNAVAILABLE); documentación, estructura de guías, estilo,
Checkstyle y `repository.whitespace-diagnostic`, CLEAR.

Clase aplicada: `INTEGRATED_PHASE`, fijada antes de congelar el candidato. A-DXF0 porque cambian
el perfil, el registro de acciones, el validador del perfil, la matriz de la guía y las pruebas
de recuento, todas en su selección Desktop; RC por la acción del gestor y su prueba; EXP por el
controlador de exportación y su prueba; DXF1 porque su selección ejecuta el controlador y las
pruebas del perfil y de las guías. Las demás fases con literales de recuento (G9U1, R6-plus…) no
se repitieron: esas clases están en la selección A-DXF0.

`INFRA_UNIT` no se ejecutó. Ejecuciones de desarrollo (no son evidencia de aceptación), en el
worktree antes del primer commit, desde la raíz del repositorio:
`pwsh -NoProfile -File tools\agent\tests\workspace-profile-validation.Tests.ps1` → salida 0,
«G9U1 profile validation: 43/43 PASS»;
`pwsh -NoProfile -File tools\agent\tests\verification-static-semantic.Tests.ps1` → salida 1 en
el pin preexistente de `geocedg/resources/assets-manifest.yml` (deuda ya registrada en R1 §13,
ajena a este cambio).

### 8.1 Descendientes documentales

| Commit | Árbol | Contenido | Comprobación |
|---|---|---|---|
| `32c3e44c760963d4bc8b31844635b89730ba4b10` | `ba2d545fed3ad6a9bb53eb8c50a30d9b04a9aeb0` | este informe y la guía de smoke focal | `documentary-descendant.ps1 -TechnicalCommit 6fc56d05… -DocumentCommit 32c3e44c…` → `DOCUMENTARY_ONLY`, salida 0; `STATIC` `verification-a31de20aa3194b5c9de2d0a8b610d2e7`, `ACCEPTED` / `COMPLETE` (3/3), registro `artifacts/agent/ux-r1-static-32c3e44c` |
| `2b423b7f055f81d8bda4ccc1a5b8bbb30847c0ad` | `c9597ea6965b0e587ed34c231c50390e3deb012d` | revisión independiente: decisiones D-UX-1 a D-UX-4, AD-7 sin SHA afirmado, §11, y la precisión A-4 corregida en `reference-store.md` | `documentary-descendant.ps1` → `REQUIRES_DECISION`, salida 5: la herramienta clasifica `geocedg/specs/**` como `NORMATIVE`. `STATIC` `verification-a164d7e3832e4ead89f25e04c305b55c`, `ACCEPTED` / `COMPLETE` (3/3), registro `artifacts/agent/ux-r1-static-2b423b7f`. Se conserva como historia; decisión del coordinador: opción 2 |
| `0a748fb1b3cc163d87653e829f36bde44a6ae755` | `4ac5844a9cd88f5daf7abe5999f7792d957342c6` | `reference-store.md` restaurado byte a byte al contenido de `6fc56d05` (`git diff 6fc56d05 0a748fb1 -- geocedg/specs` vacío); la corrección A-4 pasa a D-UX-5 (§11) | `documentary-descendant.ps1 -TechnicalCommit 6fc56d05… -DocumentCommit 0a748fb1…` → `DOCUMENTARY_ONLY`, salida 0 (tres rutas `DOCUMENTARY`); `STATIC` `verification-dc45fdaaf49947849fded99b27705507`, `ACCEPTED` / `COMPLETE` (3/3), registro `artifacts/agent/ux-r1-static-0a748fb1` |
| descendiente siguiente | — | solo esta fila de registro | `STATIC` sobre él, comunicado al coordinador |

## 9. Impacto upstream

Ningún archivo upstream modificado. Archivos cambiados: perfil, cinco fuentes GeoCeDG de
Desktop (`AppGeoCeDG`, `GeoCeDGActionRegistry`, `GeoCeDGDxfExportController`,
`GeoCeDGDxfReferenceImport`, `GeoCeDGProfile`), diez pruebas existentes (literales), dos pruebas
nuevas, validador del perfil, catálogos de verificación (contratos estáticos, registro,
inventario), matriz de la guía, guías EN/ES, `modified-files.yml`, guía de smoke RC, registro de
decisiones, `reference-store.md`. No se tocaron `AGENTS.md`, `CLAUDE.md`, `.github/prompts/**`,
`ai-shell/prompts/**`, el roadmap, el kernel, Undo, la serialización ni algoritmos geométricos.

## 10. Deudas y riesgos

| Deuda o riesgo | Estado |
|---|---|
| Resto del diálogo DXF en inglés | preexistente, declarado en las guías; fuera de este mínimo cambio |
| Texto español del aviso §12.4 frente a «same text» de §11 | decisión D-UX-1 (§3); especificación sin cambio |
| SHA de los smokes de AD-7 | decisión D-UX-2 (§4) |
| Modificación del validador del perfil | decisión D-UX-3 (§2), pendiente de ratificación |
| Hallazgos de la revisión de enmiendas (§5) | decisiones D-UX-4a a D-UX-4e; nada aplicado |
| `DEBT-INTEROP-TESS-MEM`, `DEBT-INTEROP-CLASSIC-API-SAME-XML` | abiertas, sin cambio |
| `final.desktop` no refrescable; pin de `assets-manifest.yml` en INFRA_UNIT | preexistentes |
| Guías de smoke EXP y DXF1 | no se reescriben; con la interfaz en español «Review…» aparece ahora como «Revisar…» y el gestor tiene acceso directo |

## 11. Correcciones diferidas a la revisión del candidato tras el smoke focal

La revisión independiente no encontró defectos bloqueantes. Las correcciones siguientes tocan
fuentes, pruebas, el perfil o herramientas; cada una obligaría a repetir `PHASE` A-DXF0, RC, EXP
y DXF1 e `INTEGRATION` sobre un candidato nuevo, así que se difieren a la revisión del candidato
tras el smoke focal del autor, para agruparlas con lo que el smoke encuentre:

| Id | Corrección | Motivo |
|---|---|---|
| m1 | `GeoCeDGDxfExportController.envelopeMessage` duplica en inglés `DxfReferenceAutoCadEnvelope.message`: delegar en el método compartido para `"en"` y probar también la condición de coordenada (`COORDINATE_ABOVE_ENVELOPE`) | una sola fuente del texto inglés del contrato; hoy la igualdad la vigila una prueba, no la construcción |
| m3 | reforzar las pruebas: añadir al oráculo de «nada cambia» el UUID del documento, el archivo actual, la selección y el modo; un clic en **Aproximar…** desde la ventana abierta por la acción nueva; la ventana en español con un documento que tenga referencias | cobertura más estricta de las garantías de §6.1 y §6.5 |
| — | reescribir el comentario de `tools/agent/workspace-profile-validation.ps1` como «required by the action authorized in §6.1; tool change pending author ratification» | el texto actual exagera la autorización (D-UX-3); cambiar la herramienta exige re-fijar su contrato estático y el pin del registro |
| D-UX-5 | corregir la frase A-4 de `cedg-reference-store/v1` §7.2 (y su fila de cabecera) así: «… the drops are made from `AppD` (upstream Desktop file, minimal GeoCeDG additions): `AppD.clearConstruction` drops them when it clears the document, that is for New, for `openURL` (`GuiManagerD.openURL` calls `app.clearConstruction()` before asking for the address) and for `AppD.reset()` of a document without a file, and `AppD.runApiDocumentReplacement` drops them after an API document replacement (`GgbAPID.setXML`).» Comprobado en `GuiManagerD.java:1839-1840` y `AppD.java:574-578` | `6fc56d05` lleva la primera redacción, verificada con el candidato; aplicada en `2b423b7f`, un descendiente con un cambio bajo `geocedg/specs/` deja de ser documental para `documentary-descendant.ps1` (`REQUIRES_DECISION`), así que se retiró y se aplicará con la revisión del candidato tras el smoke |
| m5 | anotar en `notes` del perfil que el efecto `read-only` de `import.dxf-reference-manager` describe abrir la ventana, que aloja operaciones que sí modifican (renombrar, quitar, convertir…) | evitar que `read-only` se lea como propiedad de toda la ventana |

## 12. Resolución focal de la puerta A (2026-11-27)

Instrucción del autor «Resolución focal de la puerta A — INTEROP-UX-R1 y DXF-BATCH-N0/S0»
(§3, §4, §12, §14 y §15), registrada en la entrada AD-8 del registro de decisiones. Los
apartados 1 a 11 anteriores son historia del candidato `6fc56d05` y no se reescriben; donde
dicen «pendiente», este apartado los sustituye.

### 12.1 Identidades

| Identidad | Commit | Árbol |
|---|---|---|
| Candidato anterior (historia, sus recibos no se atribuyen al nuevo) | `6fc56d059681f7be5794230fc7756c3e079c4e40` | `b5bd537af8139ee0a564ac4103e428d970d09539` |
| Cabeza documental previa | `0df278b9c82467a082aee78e3f8a96f0cf8983cf` | `3ec560644dc3046d64462e1400a82d8e5e51cb60` |
| Conjunto de cambios de la resolución | `ef22025a3e6fe7fd4b0acedeb7661341c00c9e5c` | `d5396dad974826c4244f38b51beecddf022bb679` |
| **Nuevo candidato congelado y verificado** (inventario) | `ec0b9c4aa61a2ca1b0b9a77f974fa9927b3cae31` | `3ba8efb752f0c633711aa9baeee3f5b68553dd45` |

### 12.2 Diff clasificado `6fc56d05` → `ec0b9c4a`

| Capa | Archivos | Contenido |
|---|---|---|
| Producto | `GeoCeDGDxfExportController.java` (+5/−1); `apps/geocedg/application-profile.yml` (nota de la acción) | m1: el mensaje inglés de la envolvente delega en `DxfReferenceAutoCadEnvelope.message`; m5: la nota del perfil precisa que `read-only` describe abrir la ventana |
| Pruebas | `PreG9BMaintInteropUxR1ManagerAccessTest`, `PreG9BMaintInteropUxR1ExportLocalizationTest` | m3 y D-UX-1 (§12.4) |
| Herramienta de verificación | `tools/agent/workspace-profile-validation.ps1` (solo el comentario), `tools/agent/tests/workspace-profile-validation.Tests.ps1` (seis casos nuevos) | D-UX-3 |
| Especificaciones | `dxf-reference-export.md`, `dxf-spline-approximation.md`, `reference-store.md` | D-UX-1, D-UX-4a–4e, D-UX-5 |
| Registros | `pre_g9b_maint_interop_author_decisions.md` (AD-7 con D-UX-2); informe y guía focal (descendientes documentales de `6fc56d05`) | D-UX-2 |
| Inventario y pines | `verification-junit-inventory.json`, `verification-registry.json` (pines `junit_inventory` y `static_contracts`), `verification-static-contracts.json` | productores oficiales |

### 12.3 Cierre de las decisiones D-UX

| Decisión | Resultado | Detalle |
|---|---|---|
| D-UX-2 | **resuelta** | AD-7 registra literalmente la confirmación del autor (worktree `GeoCeDG-wt-maint-interop-closeout-r1`) y las tres líneas `AUTHOR_SMOKE = PASS — AUTHOR REPORTED`, con la procedencia reconstruida por el coordinador: reflog (`4d5d1cef` 09:59:14–10:29:51, `5a14f806e` desde 10:29:51), última compilación 12:30:07 con `repository.commit=5a14f806e…`, `CLEAN`, `GIT_HEAD` (SHA-256 del archivo de procedencia `7d561a4b…`), equivalencia técnica `4d5d1cef` ≡ `5a14f806e` (solo cambia el informe R1) y la limitación (no consta qué compilación usó cada smoke). No se infiere un SHA del nombre del worktree; no se pregunta de nuevo al autor |
| D-UX-3 | **resuelta**, modificación autorizada de infraestructura de verificación | Se conserva la entrada del catálogo cerrado; el comentario cita la autoridad real (acción: Encargo A §6.1; cambio del catálogo: D-UX-3). La comprobación de identidad exacta (id, símbolo, madurez `stable`, efecto `read-only`, sin bandera) ya estaba; no cambia ninguna regla general. Seis casos negativos nuevos en la prueba focal (49/49). Revisión independiente del diff: sin defecto; observa que `Run-ProfileCase` no comprueba el mensaje de rechazo (laguna de prueba común a todos sus casos, §12.6) |
| D-UX-1 | **resuelta para «Review…» y el informe; el sidecar queda como decisión D-UX-1b** | Texto canónico inglés (§12.4 punto 4) y su equivalente canónico español en la especificación; «Review…» y el informe muestran el mismo texto dentro de cada idioma (prueba en EN y ES); códigos, condiciones y valores sin traducir; diagnósticos tipados, reglas y límites sin cambio, coherente con RX-A1/RX-A2. Caracterización del sidecar: el campo `autocad_envelope.warning` es una cadena libre (el esquema no cambiaría), pero el escritor (`DxfReferenceManifestSection`, `DxfFidelityManifestWriter.prepare`) no recibe idioma y el sidecar es un registro determinista (`dxf-curve-fidelity-and-approximation.md` §8) emparejado por hash con el DXF: hacerlo depender del idioma de la interfaz cambia su contrato. Se detiene ese subpunto: **D-UX-1b**, opciones (a) el sidecar conserva el texto canónico inglés (lo actual, ya escrito en la precisión) o (b) sigue el idioma del producto, con enmienda del contrato del sidecar |
| D-UX-4a | **corregida** (transcripción) | §12.4 punto 2: «up to `2e-5`» → «up to `9.999e-5` … in discovery and `1.99e-5` in validation»; margen C2 «500» → «100 (C2; 500 over the largest failing value of the validation)». Texto vigente: líneas 568–571; decisión: registro RX-A2 §4 (línea 157); contradicción: el mayor fallo observado de C2 es `9.999e-5` (margen 100), no `1.99e-5`; cambio mínimo; ningún umbral cambia (`1.0E-2` y `1.0E-8` intactos); sin garantía nueva |
| D-UX-4b | **corregida en parte; resto elevado** | Corregido: el 2/50 se atribuye al corpus de medición de falsos positivos del registro RX-A2 (AR-2), no al «conformance corpus». Elevado al autor: que las frases de los 228/31 casos figuren bajo «Precision AR-1/AR-2, author decision AD-5» y que AD-5 diga no editar contratos mientras la cabecera y el ADR 0045 lo citan como autoridad exige elegir la atribución (RX-A2 frente a AD-5): no es transcripción pura |
| D-UX-4c | **corregida** (referencia cruzada) | §12.1 y §14 remiten al párrafo RX-A1 de §14 para AutoCAD fuera de la envolvente. Decisión D-EXP-1: «La condición de parada del §14 deberá precisarse en consecuencia»; el párrafo RX-A1 ya lo dice; la remisión no amplía ni reduce ninguna condición |
| D-UX-4d | **corregida** (referencia cruzada) | `dxf-spline-approximation.md` §13.1 («Both stay inside the GeoCeDG family code …, except the one call of amendment KD-1 below») y la fila de la tabla de §18 nombran la única llamada upstream de KD-1; AD-6 autorizó enmendar §13.1, §18 y AX-D13; fila de cabecera KD-1 completada; sin cambio de código ni de garantías |
| D-UX-4e | **corregida** (transcripción) | Cabecera AX-D6: el párrafo que fijaba la etiqueta no se cambió, se añadió otro; ese párrafo queda marcado «Historical R4 text, superseded by the amendment AX-D6 paragraph below»; valores de AD-3 sin cambio |
| D-UX-5 | **resuelta** | `reference-store.md` §7.2: `MyXMLioJre` lee, conserva y reescribe los bytes; descartes en `AppD.clearConstruction` (usado por New, por `GuiManagerD.openURL` y por `AppD.reset()` sin archivo) y en `AppD.runApiDocumentReplacement` tras `GgbAPID.setXML`; fila `AppD` de §13 y cabecera A-4 completadas. Sin cambio de comportamiento; `DEBT-INTEROP-CLASSIC-API-SAME-XML` sigue abierta |
| m1, m3, m5 | **corregidas** | m1: duplicación eliminada (inglés = fuente compartida; condición de coordenada probada). m3: oráculo «nada cambia» con identificador único del documento, archivo actual, selección y modo; un clic en **Aproximar…** desde la ventana de la acción nueva; ventana en español con referencias. m5: nota del perfil. El comentario del `.ps1` va con D-UX-3 |

### 12.4 Pruebas añadidas o reforzadas

| Clase | Pruebas | Cambio |
|---|---|---|
| `PreG9BMaintInteropUxR1ManagerAccessTest` (RC) | 6 | oráculo ampliado; documento abierto desde archivo con selección; **Aproximar…**; ventana española con tres referencias |
| `PreG9BMaintInteropUxR1ExportLocalizationTest` (EXP) | 3 → 4 | caso de coordenada `1.0E71`; prueba nueva de identidad del aviso entre «Review…» y el informe en EN y ES, e igualdad inglesa con el texto del sidecar |
| `workspace-profile-validation.Tests.ps1` | 43 → 49 casos | acción ausente, renombrada, otro símbolo, bandera, `experimental`, efecto no `read-only` |

### 12.5 Inventario

Productores oficiales sobre `ef22025a` (evidencia en `artifacts/agent/ux-r1-inventory-ef22025a/`):
`discovery.shared` 7 353 sin cambio (`e5ee64b7…`); `discovery.desktop` 2 727 → 2 728
(`595b071a…`); `pre-g9b-maint-a-dxf0-rc.desktop` ejecutada, 241 sin cambio (`c972e258…`);
`pre-g9b-maint-a-dxf0-exp.desktop` ejecutada, 177 → 178 (`c4479937…`). `ef22025a` añadido como
identidad de entrada de la selección EXP. Pines: `junit_inventory` `8d71f16a…` →
`288ca4f0271c01a4ba83b72e1bf8860bd6b3b9ff4216635187d8e5dbacf4f1a7`; contrato estático del
validador `9c5a841f…` → `e6c57fa49b77549e79212b223a3f9f7833c608b64879899bbf9dcf4f59ea03e6`;
`static_contracts` `8790dfdc…` → `0435a1e768f76e45e1a62b48ac55f684d8b8e78f2ba153df15e86e984d1b5b9b`.

### 12.6 Verificaciones del nuevo candidato

Clase: `INTEGRATED_PHASE` para el producto y las pruebas (sin cambio respecto del candidato
anterior) más `OPERATIONAL_VERIFICATION_INFRASTRUCTURE` para el cambio autorizado de
`tools/agent` (`verification-levels.md` §12.8: evidencia operacional focal; `FINAL` solo si
cambiara infraestructura global de verificación, que no es el caso). Evidencia focal: la prueba
de la herramienta y el perfil `INFRA_UNIT`.

Sobre `ec0b9c4a`, worktree limpio, `git diff --check 9547ed7979bb HEAD` sin salida. Comando
`pwsh -NoProfile -File tools\agent\verify.ps1 <perfil> -LogDirectory artifacts\agent\<registro>`.
Todos los recibos tienen `candidate_commit` `ec0b9c4a…` y `candidate_tree` `3ba8efb7…`, y su
`result_hash` recalculado coincide:

| Perfil | Ejecución | Salida | Veredicto | Pruebas (0 fallos) | Registro |
|---|---|---|---|---|---|
| `STATIC` | `verification-0890b5f0b7e447a58702954780397f48` | 0 | `ACCEPTED` / `COMPLETE` (3/3) | — | `ux-r1-static-ec0b9c4a` |
| `PHASE PRE-G9B-MAINT-A-DXF0` | `verification-911782c8420e4088946937bb487b5940` | 0 | `ACCEPTED` / `COMPLETE` (6/6) | shared 90; Desktop 313 | `ux-r1-phase-a-dxf0-ec0b9c4a` |
| `PHASE PRE-G9B-MAINT-A-DXF0-RC` | `verification-64238c4b9dff4108aff34715b8ed3262` | 0 | `ACCEPTED` / `COMPLETE` (6/6) | shared 45; Desktop 241 | `ux-r1-phase-rc-ec0b9c4a` |
| `PHASE PRE-G9B-MAINT-A-DXF0-EXP` | `verification-e21c057094154a7d97d86f717e87de0f` | 0 | `ACCEPTED` / `COMPLETE` (6/6) | shared 166; Desktop 178 | `ux-r1-phase-exp-ec0b9c4a` |
| `PHASE PRE-G9B-MAINT-A-DXF1` | `verification-99e5cb94720f4d5fb3a514de33997055` | 0 | `ACCEPTED` / `COMPLETE` (6/6) | shared 106; Desktop 79 | `ux-r1-phase-dxf1-ec0b9c4a` |
| `INTEGRATION` | `verification-9316fc8b96dc42bba9f3a8970147e9bf` | 0 | `ACCEPTED` / `COMPLETE` (18/18) | `core.shared` 453; `core.desktop` 126 | `ux-r1-integration-ec0b9c4a` |
| `INFRA_UNIT` | `verification-f1528a0053e4472fae3fe2ae738bfee7` | 3 | `REJECTED_VERIFICATION_CORE` / `COMPLETE` (21/22) | — | `ux-r1-infra-unit-ec0b9c4a` |

`INFRA_UNIT`: la única hoja violada es `infra.static-semantic` («TEST FAILURE: hash differs
geocedg/resources/assets-manifest.yml»). **Preexistente**: el mismo conjunto de pruebas
(`tools/agent/tests/verification-static-semantic.Tests.ps1`) falla igual sobre un `git archive` de
la base `0df278b9` (salida 1, mismo mensaje); evidencia conservada en
`artifacts/agent/ux-r1-infra-static-semantic-base-0df278b9/` (`SHA256SUMS.txt` SHA-256
`d8bea36fe2674f8784aefdf3b85f72bf1235e142829d18ced82257ac5aece79c`). El pin se fijó en
`5cb2e6b3` (2026-09-09); `assets-manifest.yml` cambió por última vez en `f99a9978` (2026-11-24),
ya en `main`, y esta rama no lo toca; ya figura en R1 §13. Como esa prueba se detiene en el
primer fallo, se recalcularon todas las entradas de los contratos estáticos con
`Get-VerificationCanonicalTextSha256`: 19 coinciden y solo difiere `assets-manifest.yml`
(incluida la entrada nueva del validador). Con PowerShell 7.6.10 las suites de registro e informe
ya no fallan.

**`INFRA_UNIT` no contiene la prueba focal de la herramienta**
(`workspace-profile-validation.Tests.ps1`; solo la invoca el verificador histórico de G9U1). Su
evidencia ligada al candidato se conserva aparte, en
`artifacts/agent/ux-r1-workspace-tool-ec0b9c4a/` (`SHA256SUMS.txt` SHA-256
`6f4e3865df9fdad1cdbb3892054ba90edce1f94d8997fb7f3c1d6c6cad2dfe32`): ejecución sobre la cabeza
documental `5466ef41` con `git diff ec0b9c4a HEAD -- tools geocedg/specs/operations apps` vacío
(registrado en `run-record.json`, con commit y árbol de la cabeza y del candidato, comando,
versión de PowerShell y de Pester; la prueba usa sus propias aserciones, no Pester), salida 0,
«G9U1 profile validation: 49/49 PASS», stdout, stderr y el registro de la prueba. Una sonda de
scratchpad (copiada en la misma carpeta, `negative-cases-probe-script.ps1`, salida en
`negative-cases-probe.json`) ejecuta los seis casos nuevos y registra el mensaje de cada rechazo:
el perfil vivo se acepta; «otro símbolo», «bandera», «no estable» y «no `read-only`» los rechaza la
comprobación de identidad de la acción (validador, líneas 170-176: «The DXF reference manager
access must stay a read-only stable action without a feature flag.»); «ausente» y «renombrada»
los rechaza antes la lista cerrada de identificadores («Live action IDs differ from the G9U1
catalog plus its approved amendments and the authorized Desktop actions.»), que es el mecanismo
propio de esos dos casos. Ninguno se rechaza por una causa ajena.

Diagnósticos de `STATIC` e `INTEGRATION`: solo los permanentes (`diagnostic.governance` FINDING,
`diagnostic.historical-consistency` UNAVAILABLE). `FINAL` no se ejecutó. Los recibos de
`6fc56d05` (§8) siguen siendo evidencia de `6fc56d05`, no del nuevo candidato.

### 12.7 Decisiones que quedan para el autor

| Id | Pregunta |
|---|---|
| D-UX-1b | ¿El aviso del sidecar sigue el idioma del producto? La letra de la resolución §4.2 («las tres representaciones de cada idioma») apunta a la opción **(b)**: el sidecar sigue el idioma, lo que exige enmendar su contrato (hoy un registro determinista, `dxf-curve-fidelity-and-approximation.md` §8, sin el idioma de la interfaz entre sus entradas). La opción **(a)** conserva ese contrato: el sidecar lleva siempre el texto canónico inglés (lo actual). La detención se debió a que (b) altera el contrato del sidecar, y §4.2 no autoriza esa enmienda |
| D-UX-4b (resto) | Atribución de las frases de los 228/31 casos y del texto AR-1/AR-2: ¿registro RX-A2, decisión AD-5, o ambos con nota en AD-5? |
| D-UX-3 (laguna) | Opcional: que `Run-ProfileCase` compruebe también el mensaje de rechazo (afecta a todos sus casos; no autorizado ahora) |
| Cierre | Smoke focal del autor sobre `ec0b9c4a` y decisión de cierre y publicación sobre SHA y árbol exactos |

### 12.8 Observaciones menores para la revisión tras el smoke focal

Sin cambio ahora (el candidato está congelado):

- D-UX-4c: las remisiones de `dxf-reference-export.md` §12.1 (línea 471) y §14 (línea 650)
  omiten la acotación del párrafo RX-A1 («on an adversarial fixture outside the envelope … recorded
  with its fixtures, versions, limits and results»); deberían citarla o ser remisiones puras.
- D-UX-4b: la línea 580 dice «50 admissible references»; el registro RX-A2 dice «admissible-like».
- D-UX-3: los seis casos negativos deberían comprobar el mensaje esperado (cambio de la prueba de
  la herramienta, no autorizado ahora).

### 12.9 Descendientes documentales del nuevo candidato

| Commit | Árbol | Contenido | Comprobación |
|---|---|---|---|
| `0fa7e0bd2ea41cc7ab866a20a72885b8dcad4137` | `1588235ad5f0c7f1549cbea4dcc1e6df91c64e58` | este §12, AD-8 y la guía focal | `documentary-descendant.ps1 -TechnicalCommit ec0b9c4a… -DocumentCommit 0fa7e0bd…` → `DOCUMENTARY_ONLY`, salida 0 (tres rutas `DOCUMENTARY`); `STATIC` `verification-fe78cabfa978432ea117d01ad6e01973`, `ACCEPTED` / `COMPLETE` (3/3), registro `artifacts/agent/ux-r1-static-0fa7e0bd` |
| `5466ef41823d3f2518374bafaa22a76883082bdf` | `7a814e1ad9e1a1f20492d74f9c38125047e765a7` | registro de la fila anterior | `DOCUMENTARY_ONLY`, salida 0; `STATIC` `verification-22ef9c00f04a4718a93e29fc01c985ce`, `ACCEPTED` / `COMPLETE` (3/3), registro `artifacts/agent/ux-r1-static-5466ef41` |
| `23a60000d7701d6b0fcfa3287b1802fe00d98231` | `d4e21f0c9a6dcce9b8785245b77355decbb74fb2` | evidencia U1 de la herramienta, preguntas y observaciones de §12.6–§12.8, orden de secciones | `DOCUMENTARY_ONLY`, salida 0; `STATIC` `verification-90715a8d3c3e427ba8da208444b62034`, `ACCEPTED` / `COMPLETE` (3/3), registro `artifacts/agent/ux-r1-static-23a60000` |
| descendiente siguiente | — | solo esta fila | `STATIC` sobre él, comunicado al coordinador |

## Estado de salida

```text
PRE-G9B-MAINT-INTEROP-UX-R1 — CORRECTED — VERIFIED CANDIDATE — PENDING AUTHOR SMOKE
CANDIDATE = ec0b9c4aa61a2ca1b0b9a77f974fa9927b3cae31 (tree 3ba8efb752f0c633711aa9baeee3f5b68553dd45)
PREVIOUS CANDIDATE (history) = 6fc56d059681f7be5794230fc7756c3e079c4e40
AUTHOR_SMOKE (focal) = NOT RUN
AUTHOR_DECISION (closeout) = NOT RECORDED
OPEN AUTHOR DECISIONS = D-UX-1b, D-UX-4b (attribution), optional D-UX-3 test message check
```

No se ha hecho push, merge, etiqueta, release, empaquetado ni `FINAL`. El cierre y la
publicación requieren la decisión expresa del autor sobre un SHA y un árbol exactos.
