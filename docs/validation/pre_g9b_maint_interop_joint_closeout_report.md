# PRE-G9B-MAINT INTEROP + INTEROP-UX-R1 — informe de cierre conjunto

| Campo | Valor |
|---|---|
| Operación | «GeoCeDG — PRE-G9B-MAINT INTEROP. Cierre conjunto de RC, EXP, DXF1 e INTEROP-UX-R1. Resolución final, consolidación y preparación para publicación», autorizada por el autor el 2026-11-29 |
| Estado de entrega | `PRE-G9B-MAINT INTEROP + INTEROP-UX-R1 — FINAL TECHNICAL CANDIDATE — PENDING AUTHOR CLOSEOUT AND PUBLICATION AUTHORIZATION`. `selfApproved=false`. La aceptación técnica no es aprobación autoral |
| Resolución autoral | 2026-11-29: `PRE-G9B-MAINT INTEROP + INTEROP-UX-R1 — PASS — AUTHOR APPROVED` sobre `03cb9be0` ([AD-10](pre_g9b_maint_interop_author_decisions.md#ad-10--author-closeout-of-interop--interop-ux-r1); adenda al final). Publicación y retirada de worktrees pendientes de autorización separada |
| Candidato técnico final | `03cb9be006be9c795475a2e7eaf2dd5f4d0db671` (árbol `0fae889d26684af54d0618bd2835193345cac712`) |
| Rama y worktree | `closeout/pre-g9b-maint-interop-final`, worktree `GeoCeDG-wt-maint-interop-ux-r1` |
| Registro de decisiones | [`pre_g9b_maint_interop_author_decisions.md`](pre_g9b_maint_interop_author_decisions.md), AD-1 a AD-10 |
| Clase de verificación | `INTEGRATED_PHASE` (`STATIC` + `PHASE` A-DXF0, RC, EXP y DXF1 + `INTEGRATION`, nivel `CORE + FOCUSED`) más evidencia operacional focal de la prueba de la herramienta del perfil (`OPERATIONAL_VERIFICATION_INFRASTRUCTURE`, `verification-levels.md` §12.8). `FINAL` no autorizado ni ejecutado |
| `GUIDE_IMPACT` | `UPDATED`: `docs/user/geocedg_user_guide_es.md` (opción de referencias de la exportación DXF: nombres españoles de la interfaz; el sidecar conserva su texto canónico en inglés) |
| Impacto de bootstrap | `BOOTSTRAP IMPACT — NO CHANGE REQUIRED`: no cambian requisitos de la estación, toolchain, entradas de verificación ni supuestos del bootstrap de Windows |

## 1. Identidades de entrada

Leídas de Git el 2026-11-29 antes de actuar (`git fetch origin`; `main`, `origin/main` y
`git ls-remote origin refs/heads/main` coinciden):

| Identidad | Commit | Árbol |
|---|---|---|
| Base publicada (`main`) | `9547ed7979bb91f1b4eb66a5b7122b5fb59aa35f` | `0244b10ed2d6bd2a27b2b7a6d498565c794fd6f6` |
| Candidato INTEROP-CLOSEOUT-R1 | `4d5d1cefbcfa3265cc261437d293adbc0410466d` | `214e273f77f38a68e8f9d09c2d502690280e0e5b` |
| Descendiente documental de R1 | `5a14f806e29244fe68611d87353620731dac27b3` | `8b8c5a21201b1436883ce32c8b1a019c2e396b33` |
| Candidato INTEROP-UX-R1 verificado | `ec0b9c4aa61a2ca1b0b9a77f974fa9927b3cae31` | `3ba8efb752f0c633711aa9baeee3f5b68553dd45` |
| Cabeza documental UX-R1 | `f8ef8a74bb6da15e96db3dc9c16a0297b7d66734` | `0bd744840b9d787867ae71b799dd0335254b5989` |
| Integración de la puerta A (solo referencia, no es base) | `9970efd49199c6ab0293f0406dee99d084edac82` | `23953fa27b59ece89d41960f2caa7e17c841edb8` |

Recibos existentes autenticados (recálculo de `result_hash` con
`Get-VerificationResultIdentityHash -Report`, coincidencia en todos): R1 sobre `4d5d1cef`
(`STATIC` `verification-0c2940a4…`, `PHASE` DXF1 `452e55ef…`, `PHASE` RC `6e141cc3…`,
`INTEGRATION` `338b28a6…`) y su descendiente `5a14f806e` (`STATIC` `14391027…`); UX-R1 sobre
`ec0b9c4a` (`STATIC` `0890b5f0…`, `PHASE` A-DXF0 `911782c8…`, RC `64238c4b…`, EXP `e21c0570…`,
DXF1 `99e5cb94…`, `INTEGRATION` `9316fc8b…`, `INFRA_UNIT` `f1528a00…` rechazado) y sus
descendientes documentales (`0fa7e0bd`, `5466ef41`, `23a60000`, `f8ef8a74`, todos `STATIC`
aceptados). Son evidencia de esas revisiones, no del candidato final (§10).

Estado de partida: todos los worktrees de INTEROP limpios; un proceso Gradle del autor (daemon
JDK 22, arrancado a las 11:37:17) sin relación con esta operación, que no se tocó.

## 2. Cadena de candidatos y ascendencia

`9547ed79` → … → `4d5d1cef` (R1) → `5a14f806e` (documental) → `4d4418f4` → `6fc56d05`
(UX-R1, primer candidato) → … → `ec0b9c4a` (UX-R1, resolución focal) → `0fa7e0bd` → `5466ef41`
→ `23a60000` → `f8ef8a74` (documentales) → `8cb258ab` (conjunto de cambios de este cierre) →
**`03cb9be0`** (inventario; candidato final) → descendiente documental con este informe.

- `main` es ascendiente de `03cb9be0` (`git merge-base --is-ancestor`, salida 0); 66 commits por
  encima de `main` (35 en la línea de primeros padres). No se ha rebasado, reescrito ni eliminado
  ningún commit.
- Todas las ramas de INTEROP están contenidas en el candidato (0 commits exclusivos):
  `phase/pre-g9b-maint-a-dxf0-rc-s0`, `phase/pre-g9b-maint-a-dxf1-s0`,
  `phase/pre-g9b-maint-a-dxf0-rc`, `phase/pre-g9b-maint-a-dxf0-exp`,
  `phase/pre-g9b-maint-a-dxf1`, `integration/pre-g9b-maint-interop`,
  `closeout/pre-g9b-maint-interop-r1`, `closeout/pre-g9b-maint-interop-ux-r1`.
- No se ha usado `integration/pre-g9b-maint-gate-a` como base: tiene 19 commits que el candidato
  no contiene (diseño DXF-BATCH, planificación 1.2.3, informes de la puerta A).
  `phase/pre-g9b-maint-a-dxf-batch-n0-s0` (4) y `phase/pre-g9b-maint-roadmap-1-2-3` (8) tampoco
  están incluidas.
- Delta `ec0b9c4a..03cb9be0`: 11 archivos, +400/−42; `git diff ec0b9c4a 03cb9be0 -- 'source/**/main'`
  vacío: **ningún código de producto cambia respecto del candidato UX-R1**.

## 3. Registro de los cuatro smokes autorales

| Smoke | Resultado | Worktree confirmado por el autor | Procedencia reconstruida del build |
|---|---|---|---|
| RC | `PASS — AUTHOR REPORTED` | `GeoCeDG-wt-maint-interop-closeout-r1` | último build 2026-11-27 12:30, `repository.commit=5a14f806e…`, `CLEAN`; `4d5d1cef` ≡ `5a14f806e` (AD-7) |
| EXP | `PASS — AUTHOR REPORTED` | idem | idem |
| DXF1 | `PASS — AUTHOR REPORTED` | idem | idem |
| INTEROP-UX-R1 | `PASS — AUTHOR REPORTED` | `GeoCeDG-wt-maint-interop-ux-r1`; candidato indicado `ec0b9c4a` | último build 2026-11-29 11:37:33/34, `repository.commit=f8ef8a74…`, `CLEAN`, `GIT_HEAD` (SHA-256 del archivo `5320d249…`); `ec0b9c4a` ≡ `f8ef8a74` (AD-9) |

Se distinguen tres hechos: la confirmación autoral (las cuatro líneas, AD-7 y AD-9), la
procedencia reconstruida (archivo de procedencia y reflog, que registran solo el último build; no
consta qué sesión de compilación usó cada smoke) y los recibos automáticos (§10). Evidencia de
procedencia conservada (ignorada): `GeoCeDG-wt-maint-interop-closeout-r1/artifacts/agent/interop-smoke-build-provenance/`
(`SHA256SUMS.txt` `faa005a3…`) y `GeoCeDG-wt-maint-interop-ux-r1/artifacts/agent/ux-r1-smoke-build-provenance/`
(`SHA256SUMS.txt` `36c15aa4…`). Ningún smoke se ha repetido ni ejecutado por un agente.

**Conducta visible cambiada después de los smokes.** Ninguna del producto: el código de
producto de `03cb9be0` es el de `ec0b9c4a`. Solo cambia el texto de la guía de usuario española
mostrada en la ventana de ayuda (§4, consolidación): «Incluir las referencias DXF importadas»,
«Revisar…», «Incluir» y la precisión del sidecar. Comprobación focal adicional propuesta, no
ejecutada: con la interfaz en español, **Ayuda → Guía**, apartado «Exportación DXF de
referencias»; esperado: esos tres nombres en negrita y la frase «el sidecar (este, con su texto
canónico en inglés)». La cubren las pruebas de la guía (§9), no un smoke.

## 4. Correcciones menores aplazadas por la auditoría de UX-R1

Las tres observaciones del informe UX-R1 §12.8, más la de la guía detectada en la
consolidación:

| Id | Archivo y líneas | Hallazgo | Corrección mínima | Efecto funcional | Prueba | Clase |
|---|---|---|---|---|---|---|
| D-UX-4c (remisión) | `geocedg/specs/export/dxf-reference-export.md` §12.1 (línea 472) | la remisión al párrafo RX-A1 de §14 omitía su acotación («on an adversarial fixture … recorded with its fixtures, versions, limits and results») | la remisión reproduce esa acotación | ninguno (texto normativo; ninguna condición se amplía ni reduce) | — | documental, normativa por transcripción |
| D-UX-4b (corpus) | idem §12.4 punto 2 | «50 admissible references»; el registro RX-A2 dice «admissible-like» | «admissible-like» | ninguno | — | documental |
| D-UX-3 (oráculo) | `tools/agent/tests/workspace-profile-validation.Tests.ps1` (`Run-ProfileCase` y los seis casos del gestor) | los seis casos negativos no comprobaban la causa del rechazo | parámetro opcional `ExpectedMessage`; los seis casos exigen el mensaje exacto del validador (lista cerrada de identificadores para «ausente» y «renombrada»; identidad de la acción para los otros cuatro). Los demás casos no cambian | ninguno sobre el producto ni sobre el validador | 49/49; prueba de mutación: con un mensaje esperado alterado la prueba falla («rejected for another cause») | refuerzo de oráculo de una prueba de infraestructura de verificación |
| guía ES | `docs/user/geocedg_user_guide_es.md` (apartado de referencias, §11) | la guía española nombraba **Include imported DXF references**, **Review…** e **Include**, textos ingleses con traducción aprobada | nombres españoles del perfil; precisión del texto canónico del sidecar | texto de ayuda en español | pruebas de guía (§9) | documental de producto |

Ninguna corrección altera garantías geométricas, persistencia, identidad, Undo ni la semántica de
exportación. La precisión A-4 (`MyXMLioJre`, `AppD`) no tenía discrepancia residual (§6, punto 8).

## 5. Decisiones D-UX-1b y D-UX-4b

**D-UX-1b — el sidecar conserva el inglés canónico** (AD-9). El código ya cumplía la decisión
(`DxfReferenceManifestSection` escribe `DxfReferenceAutoCadEnvelope.message`, sin idioma); se
enmienda el contrato para separar representación persistida y presentación localizada (§6) y se
añade la prueba focal `PreG9BMaintInteropUxR1ExportLocalizationTest.theProductLanguageDoesNotChangeTheWrittenDxfOrSidecarBytes`:
la misma solicitud sobre el mismo documento se exporta por el controlador real con el producto
en inglés y en español; los bytes del DXF y del sidecar escritos se comparan sin normalización
(`Arrays.equals`), el informe visible contiene el aviso del idioma correspondiente, el sidecar
contiene el texto canónico inglés y no el español. Sin cambio de esquema del sidecar, datos DXF,
criterios de fidelidad, hashes de emparejamiento ni garantías numéricas.

**D-UX-4b — atribución de la evidencia RX-A2** (AD-9). §12.4 punto 2 cita el registro RX-A2 como
fuente de las mediciones (228 casos conformes dentro de la envolvente y 31 no conformes fuera, §5
del registro; falsos positivos de C2, 2 de 50 referencias «admissible-like») y AD-5 solo como
ratificación de C1 y C2; añade que la conformidad no se extiende a otras versiones de AutoCAD ni
a corpus no ensayados. AD-9 incluye la nota sobre AD-5. C1 sigue siendo separación absoluta y C2
criterio experimental provisional; ningún umbral, cifra ni tolerancia cambia.

## 6. Enmiendas normativas reconciliadas

Revisión conjunta de `cedg-reference-store/v1`, `cedg-reference-export/v1`,
`dxf-spline-approximation/v1`, `bspline-2d/v1`, ADR 0043–0045, RX-A1, RX-A2, AX-D6, D-INT-1,
KD-1, AD-1 a AD-9 y la auditoría upstream (auditor independiente de consistencia, solo lectura):

| # | Punto | Resultado | Cambio exacto y autoridad |
|---|---|---|---|
| 1 | Interpretación ratificada de C-4 | contradicción residual: el contrato del almacén (§5.3, §14) y el ADR 0044 solo enuncian el criterio de un cuarto de heap | fila de cabecera «C-4 result (record)» en `reference-store.md` y viñeta de estado en ADR 0044: C-4 decidido en AD-1 y ratificado con la lectura (a) en AD-5 (presupuesto 10 000 / 1 500 000 sin cambio; 50 % de un heap de referencia de 1 GiB como heap mínimo que completa el ciclo en las condiciones ensayadas; 512 MiB; no es cota universal; `DEBT-INTEROP-TESS-MEM` abierta). El texto de §5.3 y §14 no se edita; queda como texto de diseño R3/R4 superado solo en esa fracción. Autoridad: AD-1, AD-5 |
| 2 | D-INT-1, tres niveles | consistente (`dxf-spline-approximation.md` §10.3, AX-D4, `bspline-2d.md`, AD-4) | ninguno |
| 3 | Excepción upstream KD-1 | consistente en cabecera, §13.1, §18, AX-D13, AD-6, auditoría y código (`Construction.java` +5/−0: un import y una llamada) | ninguno |
| 4 | Restauración cosmética M-1 | consistente (`MyXMLioJre` +95/−1 respecto de la base; las cifras +96/−2 de los informes anteriores describen el candidato R previo) | ninguno |
| 5 | Localización de avisos | contradicción residual: §11 decía «the same text is … in the sidecar» y §10 «the warning text of §12.4 item 4» | §10: «the canonical English warning text of §12.4 item 4, whatever the product language (decision D-UX-1b)»; §11: el informe muestra el mismo aviso y el sidecar registra su texto canónico inglés; §12.4 punto 4: el sidecar es un registro técnico determinista, no una interfaz localizada; el idioma nunca cambia sus bytes para la misma revisión geométrica y solicitud; solo se localiza lo que se muestra. Fila de cabecera «Decisions D-UX-1b and D-UX-4b». Autoridad: D-UX-1b (AD-9) |
| 6 | Determinación canónica del sidecar | consistente (`dxf-curve-fidelity-and-approximation.md` §8 no tiene el idioma entre sus entradas; código sin dependencia de idioma) | ninguno |
| 7 | Atribución de la evidencia AutoCAD | contradicción residual (frases 228/31 bajo «Precision AR-1/AR-2, author decision AD-5») | §12.4 punto 2 según D-UX-4b (§5). Autoridad: D-UX-4b (AD-9) |
| 8 | Precisión A-4 (`MyXMLioJre`, `AppD`) | consistente con el código (`AppD.clearConstruction`, `AppD.reset()`, `GuiManagerD.openURL`, `AppD.runApiDocumentReplacement`) y con la deuda | ninguno |

Observaciones estilísticas no aplicadas (no son contradicciones): `bspline-2d.md` menciona solo
la versión desconocida y no la ausente; «one call» de KD-1 no nombra su import; ADR 0044 no remite
a los puntos de descarte de `AppD`; ADR 0045 línea 32 dice «two relative conditions» y su párrafo
siguiente lo precisa; las cifras históricas de informes anteriores se conservan. Ninguna enmienda
nueva se aprueba por iniciativa del agente: todos los textos llevan `PENDING AUTHOR REVIEW`.

## 7. Deuda de la API Classic

`DEBT-INTEROP-CLASSIC-API-SAME-XML` sigue **abierta**: Classic conserva los bytes opacos ante un
`setXML` de la API con XML idéntico (`AppD.runApiDocumentReplacement` solo descarta si el XML
difiere). Ningún texto del candidato afirma que Classic cumpla íntegramente `setXML(getXML())`.
`DEBT-INTEROP-TESS-MEM` sigue abierta.

## 8. Fallo preexistente de `INFRA_UNIT`

| Paso | Resultado |
|---|---|
| Reproducción y causa | `INFRA_UNIT` sobre `03cb9be0` (`verification-dc22d1cdd84b4877956b94a9e9b27ba9`, salida 3): `REJECTED_VERIFICATION_CORE` / `COMPLETE`, 21/22 hojas; única hoja violada `infra.static-semantic` («TEST FAILURE: hash differs geocedg/resources/assets-manifest.yml»): el pin del contrato estático de `assets-manifest.yml` (fijado en `5cb2e6b3`, 2026-09-09) no corresponde al archivo cambiado en `f99a9978` (2026-11-24, ya en `main`) |
| No introducido por el cierre | la misma prueba falla igual sobre un `git archive` de la base publicada `9547ed79` (salida 1, mismo mensaje; evidencia `artifacts/agent/closeout-infra-static-semantic-base-9547ed79/`, `SHA256SUMS.txt` `633606e1…`) y sobre `0df278b9` (UX-R1 §12.6); `git diff 9547ed79 03cb9be0 -- geocedg/resources/assets-manifest.yml` vacío |
| Resultado | se mantiene `REJECTED`; no se modificó `assets-manifest.yml`, ninguna herramienta ni ningún pin |
| Obligación del cierre | no afectada: `verification-levels.md` exige `INFRA_UNIT` y `STATIC` aceptados solo antes de congelar un candidato para una campaña `FINAL`; este cierre es `CORE + FOCUSED` sin `FINAL`. La prueba de la herramienta modificada (no incluida en `INFRA_UNIT`) tiene su evidencia propia (§10) |
| Deuda | preexistente; **bloqueará el próximo `FINAL`** (p. ej., el de una versión 1.2.3) hasta que el autor decida su tratamiento (re-fijar el pin con autorización expresa o aprobar otra vía). No se concede dispensa |

## 9. Inventarios y pruebas

Productores oficiales sobre `8cb258ab` (evidencia `artifacts/agent/closeout-inventory-8cb258ab/`):
`discovery.shared` 7 353 sin cambio (cambia solo el hash del archivo de evidencia, ligado al
commit; identidades iguales); `discovery.desktop` 2 728 → 2 729; `pre-g9b-maint-a-dxf0-exp.desktop`
ejecutada, 178 → 179; `8cb258ab` añadido como identidad de entrada de esa selección. Pin
`junit_inventory` `288ca4f0…` → `70a287621392cfb33d8c6cac839ef35af6616ce1df906f8da0d7745e0bfc5aed`
(valor anterior reproducido con `Get-VerificationCanonicalTextSha256` antes de cambiarlo). La
selección RC no cambia.

Pruebas añadidas o reforzadas: la prueba D-UX-1b (§5) y los seis casos del gestor (§4). Pruebas
focales ejecutadas durante la preparación: clases UX-R1 (5 + 6) y de la guía
(`PostP1BilingualUserGuideTest` 16, `PostP1GuideRenderingTest` 17, `PreG9BR5AGuideOutlineTest`
20, `PreG9BCu9GuideSearchTest` 6, `PreG9BCu0GuideCoverageMatrixTest` 3), sin fallos; las de la
guía y la de exportación están también en las selecciones de §10.

## 10. Recibos canónicos autenticados del candidato final

Sobre `03cb9be0`, worktree limpio. Comando `pwsh -NoProfile -File tools\agent\verify.ps1 <perfil>
-LogDirectory artifacts\agent\closeout-<perfil>-03cb9be0`. Todos los recibos tienen
`candidate_commit` `03cb9be0…` y `candidate_tree` `0fae889d…`, y su `result_hash` recalculado
coincide:

| Perfil | Ejecución | Salida | Veredicto | Pruebas (0 fallos, 0 omitidas) | `result_hash` |
|---|---|---|---|---|---|
| `STATIC` | `verification-bdfece8b89ee4867af52efa33e73c53f` | 0 | `ACCEPTED` / `COMPLETE` | — | `9f4d5747f405e79dd81fc22da23123f96195419b15e5831a98242b97e9a13ac2` |
| `PHASE PRE-G9B-MAINT-A-DXF0` | `verification-05c9e461f85c4a3994c19a184b88273b` | 0 | `ACCEPTED` / `COMPLETE` | shared 90; Desktop 313 | `d7b8cf9a866219ef2146efd20c15f70643c8deddaafd73d79990bac99a3182fc` |
| `PHASE PRE-G9B-MAINT-A-DXF0-RC` | `verification-a96fba3cd6ba49ccaf77f989a5701e79` | 0 | `ACCEPTED` / `COMPLETE` | shared 45; Desktop 241 | `59541be206349d8a0d6f6b93f8e487309f540845c86e1ecdddc30bc3d420f2e1` |
| `PHASE PRE-G9B-MAINT-A-DXF0-EXP` | `verification-6606061feecb4e56ad536563b2bb75f1` | 0 | `ACCEPTED` / `COMPLETE` | shared 166; Desktop 179 | `eed23e7d5d3e4f69fc328fa3bad66c011e164da57d67de5e60ca3ff2b30b80b5` |
| `PHASE PRE-G9B-MAINT-A-DXF1` | `verification-0f2cde040dd447feb9a036d34cd4f3ef` | 0 | `ACCEPTED` / `COMPLETE` | shared 106; Desktop 79 | `072866f7064914f4f208149f4c0ee317f852caf6cee0fb1cbdb26892cf33d490` |
| `INTEGRATION` | `verification-bf806113b73d4b71819b8b72eed7622e` | 0 | `ACCEPTED` / `COMPLETE` (18/18) | `core.shared` 453; `core.desktop` 126 | `d14fa88a4fb6dd3bb308d3df3b13d7a0826131ae929e5c060c183e5265efc1a0` |
| `INFRA_UNIT` | `verification-dc22d1cdd84b4877956b94a9e9b27ba9` | 3 | `REJECTED_VERIFICATION_CORE` / `COMPLETE` (21/22) | — | `92209be4b49dac621706ec1c306e19688fa361e9a8d9b893813bae523f6022f2` |

Diagnósticos: solo los permanentes (`diagnostic.governance` FINDING,
`diagnostic.historical-consistency` UNAVAILABLE); `diagnostic.guide-structure`, Checkstyle y
espacios en blanco limpios.

Evidencia operacional focal de la herramienta del perfil (no incluida en `INFRA_UNIT`):
`artifacts/agent/closeout-workspace-tool-03cb9be0/` (`run-record.json` con commit y árbol del
candidato, worktree limpio, salida 0, «G9U1 profile validation: 49/49 PASS»; `SHA256SUMS.txt`
`5d2856b6b38437fee5b24318e14f1442bc86851da7616eecd194751881676670`).

La cobertura es `CORE + FOCUSED`: no se declara completitud exhaustiva. Las selecciones de fase
`PRE-G9B-MAINT-A-DXF0-RC-S0` y `-DXF1-S0` (caracterizaciones) no forman parte de la clase fijada
para esta línea, igual que en R1 y UX-R1; se aceptaron por última vez sobre el candidato
integrado R `002bf888`. Ningún resultado de `ec0b9c4a`,
`4d5d1cef` o anteriores se atribuye al candidato final.

## 11. Auditoría independiente

Revisor independiente sin contexto previo, solo lectura, sobre `03cb9be0` (delta desde
`ec0b9c4a` en profundidad y perímetro desde `9547ed79`). **Ningún defecto demostrado.**

| Id | Clase | Severidad | Contenido | Tratamiento |
|---|---|---|---|---|
| — | perímetro | — | cuatro archivos upstream (`Construction` KD-1, `AppD`, `GgbAPID`, `MyXMLioJre`), todos registrados en `docs/upstream/modified-files.yml` con autoridad; nada inesperado | — |
| H1 | riesgo hipotético | baja | la prueba D-UX-1b cambia el idioma del producto pero no `Locale.setDefault`; el caso es solo de referencias | inspección: el escritor no usa localización ni formato dependiente de configuración regional; sin cambio |
| H2 | riesgo hipotético | baja | `ManagerAccessTest` sustituye el puerto del gestor por la misma referencia que el valor de producción; un cambio de ese valor no se detectaría | identidad comprobada por inspección; sin cambio |
| D1 | observación documental | baja | en el informe de exportación en español quedan textos ingleses sin traducción aprobada: mensajes libres de diagnóstico (`DxfReferenceExportAdapter`), nombres de enumeraciones y el resto del diálogo G9X1 heredado | fuera de alcance; no contradice D-UX-1b (no hay traducción aprobada); limitación conocida que ya indica la guía de smoke UX-R1 (recorrido 7) |
| D2 | observación documental | baja | AD-9 enlaza este informe, inexistente en `03cb9be0` | resuelta por el descendiente documental que añade este informe |
| D3 | observación documental | info | cambia el hash del archivo de evidencia `discovery.shared` con 7 353 identidades iguales | explicado en §9 |
| D4 | observación documental | info | ADR 0045 línea 32 «two relative conditions», precisado en el párrafo siguiente | §6, sin cambio |

Comprobado además: localización EN/ES de la opción y de la entrada de menú; determinismo del
sidecar y calidad de la prueba nueva; identidad del gestor y ausencia de efectos al abrirlo; los
seis oráculos de mensaje; persistencia R-c sin cambio; consistencia de las enmiendas con AD-1,
AD-5, AD-9; inventario; ausencia de DXF-BATCH; deudas conservadas.

## 12. Candidato final

```text
CANDIDATE = 03cb9be006be9c795475a2e7eaf2dd5f4d0db671
TREE      = 0fae889d26684af54d0618bd2835193345cac712
BRANCH    = closeout/pre-g9b-maint-interop-final
```

La cabeza de la rama es el descendiente exclusivamente documental que añade este informe; su
identidad, su clasificación `documentary-descendant.ps1` y su `STATIC` se comunican con la
entrega.

## 13. Estado de los worktrees

Inventario de 2026-11-29 (`git worktree list --porcelain`; commits exclusivos medidos frente a
`03cb9be0`; «evidencia» = `artifacts/agent`, ignorada por Git):

| Worktree | Rama | HEAD | Árbol | Estado | Excl. | Evidencia | Retirada |
|---|---|---|---|---|---|---|---|
| `GeoCeDG` (principal) | `main` | `9547ed7979` | `0244b10ed2` | limpio | 0 | 612 dirs, 4,6 GiB | **nunca** |
| `GeoCeDG-wt-maint-a-dxf0-rc-s0` | `phase/pre-g9b-maint-a-dxf0-rc-s0` | `83a59c8092` | `627b0fa9aa` | limpio | 0 | 1 274 arch., 3,6 MiB | A, tras publicar |
| `GeoCeDG-wt-maint-a-dxf1-s0` | `phase/pre-g9b-maint-a-dxf1-s0` | `9959a9a0dc` | `68586f1087` | limpio | 0 | 93 arch., 0,2 MiB | A, tras publicar |
| `GeoCeDG-wt-maint-a-dxf0-rc` | `phase/pre-g9b-maint-a-dxf0-rc` | `c2d59b7c42` | `1121102798` | limpio | 0 | 612 arch., 286,5 MiB (C-4) | A, tras publicar y copiar evidencia |
| `GeoCeDG-wt-maint-a-dxf0-exp` | `phase/pre-g9b-maint-a-dxf0-exp` | `3b5f29e19a` | `422ae801ef` | limpio | 0 | 6 188 arch., 23,6 MiB (RX-A1/RX-A2) | A, tras publicar y copiar evidencia |
| `GeoCeDG-wt-maint-a-dxf1` | `phase/pre-g9b-maint-a-dxf1` | `7b3e4d3ca3` | `278f7e782c` | limpio | 0 | 337 arch., 4,3 MiB | A, tras publicar |
| `GeoCeDG-wt-maint-interop-integration` | `integration/pre-g9b-maint-interop` | `17179069b7` | `8e409da234` | limpio | 0 | 1 021 arch., 16,0 MiB | A, tras publicar |
| `GeoCeDG-wt-maint-interop-closeout-r1` | `closeout/pre-g9b-maint-interop-r1` | `5a14f806e2` | `8b8c5a2120` | limpio | 0 | 340 arch., 6,6 MiB (procedencia smokes) | A, tras publicar y copiar evidencia |
| `GeoCeDG-wt-maint-interop-ux-r1` | `closeout/pre-g9b-maint-interop-final` | cabeza documental | — | limpio tras el commit | 0 | 5 254 arch., 35,8 MiB (recibos finales) | A, tras publicar y copiar evidencia |
| `GeoCeDG-wt-maint-dxf-batch-n0-s0` | `phase/pre-g9b-maint-a-dxf-batch-n0-s0` | `b8d969bab5` | `2bf60e5c5b` | limpio | 4 | S0, S0-R2 | **B: conservar** (DXF-BATCH bloqueado, DB-25) |
| `GeoCeDG-wt-maint-gate-a-integration` | `integration/pre-g9b-maint-gate-a` | `9970efd491` | `23953fa27b` | limpio | 19 | 0,1 MiB | **B: conservar** (puerta A 1.2.3 pendiente) |
| `GeoCeDG-wt-maint-roadmap-1-2-3` | `phase/pre-g9b-maint-roadmap-1-2-3` | `f2d61a745e` | `c73186be0f` | limpio | 8 | 0,2 MiB | **B: conservar** (planificación 1.2.3 no publicada) |
| `GeoCeDG-wt-maint-a-n2` | `phase/pre-g9b-maint-a-n2-closeout` | `9547ed7979` | `0244b10ed2` | limpio | 0 | 12 dirs, 56 MiB | fuera de INTEROP: A-N2 ya publicado; retirable con su propia autorización |
| `GeoCeDG/artifacts/agent/post-cu8-i-r3-angle-3d/published-baseline` | separado | `811682750f` | `0bee17315e` | limpio | 0 | — | **B**: otra línea (CU8) |
| 12 worktrees separados bajo `…/Temp/claude/…/scratchpad/` (`base-9ccefdcf` con 12 091 entradas modificadas, `cand-ab37fb5f`, `wt-c0`, `wt-c13`, `wt-c45`, `wt-c7`, `wt-close`, `wt-fin`, `wt-i2`, `wt-i3`, `wt-i4`, `wt-i4t`) | separados | — | — | — | 0 | — | **B**: de otras sesiones; no se tocan |
| `…/Geometría Descriptiva y CeDG/cu7-general-creation`, `cu7-integrated-study` | `codex/…`, `research/…` | — | — | 18 cambios / limpio | 0 / 1 | — | **B**: de otras sesiones y con cambios o commits exclusivos |

## 14. Worktrees y ramas potencialmente retirables (grupo A)

Solo después de verificar la publicación de `main` y la conservación de la evidencia, y con
autorización expresa de limpieza:

| Worktree | Rama local (contenida en el candidato) |
|---|---|
| `GeoCeDG-wt-maint-a-dxf0-rc-s0` | `phase/pre-g9b-maint-a-dxf0-rc-s0` |
| `GeoCeDG-wt-maint-a-dxf1-s0` | `phase/pre-g9b-maint-a-dxf1-s0` |
| `GeoCeDG-wt-maint-a-dxf0-rc` | `phase/pre-g9b-maint-a-dxf0-rc` |
| `GeoCeDG-wt-maint-a-dxf0-exp` | `phase/pre-g9b-maint-a-dxf0-exp` |
| `GeoCeDG-wt-maint-a-dxf1` | `phase/pre-g9b-maint-a-dxf1` |
| `GeoCeDG-wt-maint-interop-integration` | `integration/pre-g9b-maint-interop` |
| `GeoCeDG-wt-maint-interop-closeout-r1` | `closeout/pre-g9b-maint-interop-r1` |
| `GeoCeDG-wt-maint-interop-ux-r1` | `closeout/pre-g9b-maint-interop-ux-r1`, `closeout/pre-g9b-maint-interop-final` |

Ninguna de estas ramas existe en el remoto; no se borra ninguna rama remota. La retirada usaría
`git worktree remove` (sin `--force`) tras comprobar `git status` limpio y, para cada rama,
`git branch -d` (que rechaza ramas no fusionadas). Las ramas `phase/pre-g9b-maint-a-n2*` y
`phase/pre-g9b-maint-p0-planning` pertenecen a líneas ya publicadas y quedan fuera de esta lista.

**Evidencia externa preparada, no copiada.** Manifiestos SHA-256 de `artifacts/agent` de los ocho
worktrees del grupo A en `GeoCeDG/artifacts/agent/interop-closeout-evidence-manifests/`
(`summary.json` `d03188449a4ac870dbf7b0b1dcdd50d47a491f4683d5d871998c9dab2e3ba867`; 15 119
archivos, 376,6 MiB, medidos después de la campaña de §10; el `STATIC` del descendiente
documental añade después su carpeta, así que los manifiestos se regeneran justo antes de copiar). Procedimiento propuesto: copiar cada carpeta a
`GeoCeDG/artifacts/agent/interop-evidence-archive/<worktree>/` (el checkout principal no se
retira), verificar cada archivo contra su manifiesto y solo entonces retirar el worktree. Los
originales no se eliminan en esta operación.

## 15. Procedimiento de publicación propuesto (`AGENTS.md` §8.1)

Publicación conjunta `PRE-G9B-MAINT INTEROP + INTEROP-UX-R1`: promoción por avance rápido no
forzado de `main` al **SHA exacto que el autor apruebe**: la cabeza documental de
`closeout/pre-g9b-maint-interop-final` (descendiente exclusivamente documental de `03cb9be0`,
que incluye este informe), sin etiqueta, sin release y sin cambiar `application.version`
(sigue `1.2.2`).

1. `git fetch origin`; leer `git ls-remote origin refs/heads/main` y conciliar `origin/main`;
   registrar la base remota (hoy `9547ed79`).
2. Verificar commit y árbol aprobados (`git rev-parse <sha>` y `<sha>^{tree}`) y que su
   diferencia técnica con `03cb9be0` es solo documental.
3. Comprobar `git merge-base --is-ancestor origin/main <sha>`.
4. Comprobar limpios el worktree del candidato y el checkout principal (`main`).
5. Volver a leer el `main` remoto y detenerse si difiere de la base registrada.
6. Avanzar `main` local por avance rápido (`git merge --ff-only <sha>` en el checkout principal).
7. Confirmar de nuevo la base remota y ejecutar `git push origin main` (sin `--force`); registrar
   literalmente la salida, incluidas las líneas «Bypassed rule violations» si aparecen.
8. Leer el `main` remoto después del push y verificar que remoto, `main` local y `origin/main`
   resuelven al commit y árbol aprobados.

Si el servidor rechaza el push, se registra la respuesta exacta y se detiene la publicación. No
se ha ejecutado ningún push ni promoción.

## 16. Riesgos y condiciones pendientes de aceptación autoral

- Textos normativos `PENDING AUTHOR REVIEW`: RX-A1, RX-A2, precisión AR-1/AR-2, correcciones
  D-UX-1 y D-UX-4a–4e, D-UX-5/A-4, las filas nuevas «Decisions D-UX-1b and D-UX-4b» y «C-4 result
  (record)» y la viñeta de ADR 0044.
- `INFRA_UNIT` rechazado por la deuda preexistente de `assets-manifest.yml` (§8): bloquea un
  `FINAL` futuro.
- Cobertura `CORE + FOCUSED`; `final.desktop` no refrescable (CU2, preexistente).
- C-4 válido solo para los corpus y condiciones medidos, con margen estrecho.
- Deudas abiertas: `DEBT-INTEROP-TESS-MEM`, `DEBT-INTEROP-CLASSIC-API-SAME-XML`; DT-1, DT-2,
  A-DXF1b, A3 y NURBS nativa fuera de alcance.
- Textos ingleses sin traducción aprobada en el diálogo DXF extendido (observación D1).
- Comprobación focal opcional del texto de la guía española (§3).
- Procedencia de los smokes reconstruida (último build), no registrada por sesión.

## 17. Alcance productivo excluido

Confirmado en `9547ed79..03cb9be0`: no hay contrato `cedg-dxf-batch-import`, ADR 0046, extensión
de Undo del lote ni código DXF-BATCH; no hay cambio de versión (las únicas menciones de «1.2.3»
son títulos citados de instrucciones del autor), empaquetado, planificación 1.2.3 ni
implementación G9B. DXF-BATCH sigue `NORMATIVE CANDIDATE — BLOCKED ON EXPLICIT ARCHITECTURAL
DECISION` en su propia rama; G9B sigue `DESIGNED — NOT AUTHORIZED`.

## Estado de salida

```text
PRE-G9B-MAINT INTEROP + INTEROP-UX-R1 — FINAL TECHNICAL CANDIDATE — PENDING AUTHOR CLOSEOUT AND PUBLICATION AUTHORIZATION
CANDIDATE = 03cb9be006be9c795475a2e7eaf2dd5f4d0db671 (tree 0fae889d26684af54d0618bd2835193345cac712)
AUTHOR_SMOKE = RC, EXP, DXF1, INTEROP-UX-R1: PASS — AUTHOR REPORTED
AUTHOR_DECISION (closeout, publication, cleanup) = NOT RECORDED
selfApproved = false
```

No se ha hecho push, promoción de `main`, etiqueta, release, cambio de versión, empaquetado,
`FINAL` ni limpieza de worktrees o ramas.

## Adenda — resolución autoral de 2026-11-29

El autor aprueba el cierre técnico conjunto sobre `03cb9be0` (texto literal en
[AD-10](pre_g9b_maint_interop_author_decisions.md#ad-10--author-closeout-of-interop--interop-ux-r1)).
Acepta la evidencia `CORE + FOCUSED`, los cuatro smokes, la auditoría independiente y las
limitaciones documentadas. Aprueba las enmiendas normativas focales y las correcciones
documentales de este informe, incluidas D-UX-1b, D-UX-4b y la ratificación de C-4, dentro de sus
alcances y evidencias. Las líneas `PENDING AUTHOR REVIEW` de esos textos quedan resueltas por AD-10
y no se editan en su sitio, para que esta adenda siga siendo exclusivamente documental.

Antes de preparar la publicación se comunicaron al autor la cabeza documental `2e8b1f9f39…`
(árbol `e668d7ac…`, `DOCUMENTARY_ONLY` respecto de `03cb9be0`), la base remota `9547ed79` y el
estado limpio y la ascendencia de los worktrees. Por decisión del autor, la aprobación se registra
en un commit documental descendiente de `2e8b1f9f` antes de publicar; la identidad propuesta para
la publicación (§15) pasa a ser ese commit y se comunica al autor fuera de este archivo.

```text
PRE-G9B-MAINT INTEROP + INTEROP-UX-R1 — PASS — AUTHOR APPROVED
CANDIDATE = 03cb9be006be9c795475a2e7eaf2dd5f4d0db671 (tree 0fae889d26684af54d0618bd2835193345cac712)
AUTHOR_SMOKE = RC, EXP, DXF1, INTEROP-UX-R1: PASS — AUTHOR REPORTED
INFRA_UNIT = REJECTED (preexistente)   FINAL = NOT EXECUTED
PUBLICATION, WORKTREE CLEANUP = PENDING SEPARATE AUTHOR AUTHORIZATION
```

Se conservan `DEBT-INTEROP-CLASSIC-API-SAME-XML`, `DEBT-INTEROP-TESS-MEM`, las limitaciones de
compatibilidad y localización, DXF-BATCH bloqueado por DB-25 y G9B `DESIGNED — NOT AUTHORIZED`.
