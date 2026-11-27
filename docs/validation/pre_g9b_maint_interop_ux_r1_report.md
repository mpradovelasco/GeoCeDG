# PRE-G9B-MAINT-INTEROP-UX-R1 — informe del candidato

| Campo | Valor |
|---|---|
| Operación | «GeoCeDG — PRE-G9B / GeoCeDG 1.2.3 — Encargo A», línea `PRE-G9B-MAINT-INTEROP-UX-R1` (§6, §12, §13 A-1), autorizada por el autor el 2026-11-27 |
| Estado | `PRE-G9B-MAINT-INTEROP-UX-R1 — IMPLEMENTED — VERIFIED CANDIDATE — PENDING AUTHOR SMOKE`. `selfApproved=false`. No aprueba ningún incremento, enmienda ni puerta |
| Rama | `closeout/pre-g9b-maint-interop-ux-r1`, worktree `GeoCeDG-wt-maint-interop-ux-r1` |
| Registro de decisiones | [`pre_g9b_maint_interop_author_decisions.md`](pre_g9b_maint_interop_author_decisions.md), entrada AD-7 (nueva) |
| Guía de smoke focal | [`pre_g9b_maint_interop_ux_r1_author_smoke_guide.md`](pre_g9b_maint_interop_ux_r1_author_smoke_guide.md) |
| Clase de verificación | `STATIC` + `PHASE` A-DXF0, RC, EXP y DXF1 + `INTEGRATION` (`CORE + FOCUSED`). `FINAL = NOT AUTHORIZED`, no ejecutado |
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
de la guía (COVERED 284 → 285). Se declara como desviación de perímetro (archivo de
`tools/agent`, datos de admisión, no lógica del verificador).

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
el texto inglés del contrato. Observación para el autor: §11 dice que el mismo texto aparece en
«Review…», el informe y el sidecar; en español la ventana y el informe muestran su traducción.

Alcance no cubierto, por decisión de mínimo cambio: el resto del diálogo DXF heredado
(G5/G9X1, `DxfExportPreflightPresentation`, mensajes de validación) sigue en inglés, limitación
ya declarada en ambas guías y ahora acotada en ellas.

## 4. Smoke Classic y registro de smokes (§6.3)

- Guía RC, recorrido 9: Guardar como admite `.cedg` (o `.ggb`); el objetivo sigue siendo la
  conservación opaca de las referencias. Fila «Corrección» en la cabecera.
- AD-7 (nueva): `AUTHOR_SMOKE = PASS — AUTHOR REPORTED` para RC, EXP y DXF1 sobre `4d5d1cef`, con
  las palabras del autor y las tres observaciones literales; las decisiones de DXF-BATCH no se
  registran ahí. Ninguna entrada anterior se reescribe.

## 5. Precisión A-4 y revisión de enmiendas (§6.4)

`cedg-reference-store/v1` §7.2, frase final sustituida (fila «Precision A-4» en la cabecera,
pendiente de revisión autoral): leer, conservar y reescribir los bytes siguen en `MyXMLioJre`;
los descartes se hacen desde `AppD`: `clearConstruction` (New y `openURL`, que lo llama) y
`runApiDocumentReplacement` (reemplazo API, `GgbAPID.setXML`), con remisión a
`DEBT-INTEROP-CLASSIC-API-SAME-XML`. Comprobado en el código antes de escribir. Ninguna regla
cambia. Observación sin cambio: la fila `AppD` de §13 tampoco menciona esos descartes.

Revisión de solo lectura de RX-A1, RX-A2 (con AR-1/AR-2), AX-D6, D-INT-1 y KD-1 frente a sus
registros (comunicada al coordinador; **no se corrigió nada**):

| Enmienda | Hallazgo |
|---|---|
| RX-A2 | `dxf-reference-export.md` §12.4 punto 2: «margin of more than 40 (C1) and 500 (C2) over the largest failing value observed»; el registro RX-A2 §4 da 100 sobre el mayor fallo (descubrimiento `9.999e-5`) y 500 solo sobre la validación; también «up to `2e-5`» frente a `9.999e-5`. Defectos de transcripción, verificados |
| RX-A2 / AD-5 | «2 of the 50 references of the conformance corpus»: el 2/50 es del corpus de falsos positivos; frases de 228/31 atribuidas a AD-5 sin estar en él; AD-5 dice «no contract edited» y se cita como autoridad de texto normativo |
| RX-A1 | §14 y §12.1 conservan «a reader that rejects … is a stop condition» sin la acotación de la envolvente que añade el párrafo RX-A1 |
| AX-D6 | la cabecera dice que cambia «the paragraph that froze the label»; ese párrafo (`PENDING_VALIDATION_IN_MAINT_A_DXF1`) sigue intacto y se añadió otro |
| KD-1 | §13.1 conserva la frase «Both stay inside the GeoCeDG family code» y la fila de la tabla de §18 no se enmendó, aunque AD-6 autoriza §18 entero |
| D-INT-1 | coherente; el nivel 1 se enuncia más amplio que el comportamiento fuera de `<geocedgBSpline>` |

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

Clase aplicada: A-DXF0 porque cambian el perfil, el registro de acciones, el validador del
perfil, la matriz de la guía y las pruebas de recuento, todas en su selección Desktop; RC por la
acción del gestor y su prueba; EXP por el controlador de exportación y su prueba; DXF1 porque su
selección ejecuta el controlador y las pruebas del perfil y de las guías. Las demás fases con
literales de recuento (G9U1, R6-plus…) no se repitieron: esas clases están en la selección
A-DXF0. `INFRA_UNIT` no se ejecutó; en desarrollo, `workspace-profile-validation.Tests.ps1` pasa
(43/43) y `verification-static-semantic.Tests.ps1` sigue fallando en el pin preexistente de
`geocedg/resources/assets-manifest.yml` (deuda ya registrada en R1 §13, ajena a este cambio).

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
| Texto español del aviso §12.4 frente a «same text» de §11 | observación para el autor; especificación sin cambio |
| Hallazgos de la revisión de enmiendas (§5) | pendientes de decisión del coordinador/autor |
| `DEBT-INTEROP-TESS-MEM`, `DEBT-INTEROP-CLASSIC-API-SAME-XML` | abiertas, sin cambio |
| `final.desktop` no refrescable; pin de `assets-manifest.yml` en INFRA_UNIT | preexistentes |
| Guías de smoke EXP y DXF1 | no se reescriben; con la interfaz en español «Review…» aparece ahora como «Revisar…» y el gestor tiene acceso directo |

## Estado de salida

```text
PRE-G9B-MAINT-INTEROP-UX-R1 — IMPLEMENTED — VERIFIED CANDIDATE — PENDING AUTHOR SMOKE
CANDIDATE = 6fc56d059681f7be5794230fc7756c3e079c4e40 (tree b5bd537af8139ee0a564ac4103e428d970d09539)
AUTHOR_SMOKE (focal) = NOT RUN
AUTHOR_DECISION (closeout) = NOT RECORDED
```

No se ha hecho push, merge, etiqueta, release, empaquetado ni `FINAL`. El cierre y la
publicación requieren la decisión expresa del autor sobre un SHA y un árbol exactos.
