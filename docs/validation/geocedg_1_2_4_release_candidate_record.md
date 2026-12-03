# GeoCeDG 1.2.4 — Registro del candidato de release (segunda sesión)

| Campo | Valor |
|---|---|
| Carácter | Registro documental del ciclo 1.2.4, segunda sesión: resolución de las 18 decisiones, implementación, integración, validación coordinada, campaña FINAL, empaquetado local y expediente de publicación. No es una aprobación del autor |
| Autorización | Resolución autoral de 2026-12-02 ([registro](geocedg_1_2_4_author_resolution_record.md); transcripción con SHA-256 `9b889144…`); autorizaciones del autor de 2026-12-03: sustitución del modelo de referencia y continuación de `FINAL`, y regla permanente de autosuficiencia de las verificaciones (§22.1) |
| Estado | `GEOCEDG 1.2.4 — PUBLISHED (2026-12-03T11:27:08Z)`: `v1.2.4` → `T2`, `main` = `P` `afbfedb8` ([registro de publicación](geocedg_1_2_4_publication_record.md), [registro de release](../releases/v1.2.4.release.json)). Estado anterior: `GEOCEDG 1.2.4 — AUTHOR APPROVED (2026-12-03) — PUBLICATION PENDING EXACT CONFIRMATION` ([registro de la aprobación autoral](geocedg_1_2_4_author_approval_record.md), [expediente de publicación](geocedg_1_2_4_publication_dossier.md)). Estado anterior: `GEOCEDG 1.2.4 — RELEASE CANDIDATE STAGED AND VERIFIED — PENDING AUTHOR APPROVAL AND PUBLICATION AUTHORIZATION` (corrección R1, §22). La primera campaña `FINAL`, sobre `T`, sigue rechazada tal como resultó (§16); la segunda, sobre `T2`, fue aceptada con recibo (§22.6). Estado anterior: `RELEASE CANDIDATE STAGED; FINAL REJECTED (INCOMPLETE COVERAGE, ENVIRONMENTAL) — PENDING AUTHOR GROUPED DECISION, APPROVAL AND PUBLICATION AUTHORIZATION` |
| Candidato técnico | `T2` = `b1cdd454b44da1214c3e0b370e15b5e5c859fa4e` (árbol `bbc8b3c8f72ec098cade260d556f58601682e4df`), corrección R1 descendiente de `D` = `90e98d29`. Candidato técnico anterior: `T` = `61aff08c80e82aa8fdd01a045de75ffc432d7385` (árbol `ff4f1df9ac7a5fcbac70aa0aaa7711e4f586603a`), al que se refieren §1–§21 |
| Base | `main` publicado `0829c196` (Q, 1.2.3); rama `integration/geocedg-1.2.4` |
| Destino de la futura etiqueta | `v1.2.4` → `b1cdd454b44da1214c3e0b370e15b5e5c859fa4e` (`T2`; política de etiquetas de `docs/releases/README.md`); antes, `T` |
| Publicación | ninguna: sin push, sin etiqueta, sin avance de `main`, sin GitHub Release |
| `selfApproved` | `false` |

Una verificación técnica PASS no implica la aprobación del autor. Se distinguen en todo el registro: verificación
técnica, aprobación autoral del alcance (ya dada por la resolución), aprobación definitiva (pendiente), publicación
(no realizada) y cobertura no establecida.

## 1. Resolución de las 18 decisiones

Estado técnico de cada decisión del autor (2026-12-02). «Implementada» significa implementada y
verificada técnicamente en el candidato; ninguna fila es una aprobación autoral.

| Decisión | Resolución del autor | Estado en el candidato | Dónde |
|---|---|---|---|
| D-A1 | opción R con precisiones | implementada: bit 2 admitido sólo con nudos anclados y `P₀ = Pₙ` exacto; resto `PERIODIC_UNSUPPORTED` | `DxfSplineReader.java`; `dxf-spline-reference.md`, enmienda A-DT2-1 |
| D-A2 | en el adaptador DXF | implementada sin tocar núcleo, `DxfSplineReference`, almacén, causas ni diagnósticos | ídem; V-8, V-11 |
| D-A3 | 2–3 fixtures auténticos con `-text` | implementada: C1, X3 y G, bytes CRLF conservados, README de procedencia | `acad-2026/`; `.gitattributes` |
| D-A4 | instrucciones RA-1 | preparadas; RA-1 **no realizada** | §20 |
| D-A5 | guías EN/ES y borrador de notas | implementada (guías) y borrador propuesto (notas) | guías; §18 |
| D-B1 | opción B-1 con salvaguardas | implementada: recuperación determinista y acotada dentro de la componente certificada, diagnóstico tipado | `IntersectionCapabilityContext2D`, capacidades; `locus-v2-intersections.md` §1.2.4 |
| D-B2 | productores `final.*` e inventarios, condicionados | ejecutada tras integrar A, B y C2 | §9 |
| D-B3 | renovar `pre-g9b-cu2.shared`; las otras cuatro en la reconciliación final | ejecutada (las cinco) | §9 |
| D-B4 | conservar el worktree DXF-BATCH | conservado, sin tocar | — |
| D-B5 | sondeo CU acotado | ejecutado: sólo cambia `e_2` (2 raíces de costura recuperadas, 52 consultas con el diagnóstico) | §8 |
| D-C1 | opción (b), sólo hash | implementada: única declaración `older-reader-1.2.2.out.txt`, windows-1252 verificado | catálogo de perfiles; `knowledge-bundles.md` §10.3 |
| D-C2 | retirar la cláusula de estado | implementada, pines actualizados | `assets-manifest.yml` |
| D-C3 | regla prospectiva de avisos fechados | registrada por componente y aplicada a los 3 ficheros de idioma modificados en el ciclo | `component-matrix.md`; `menu*.properties` |
| D-C4 | dos niveles de cobertura y presupuestos | implementada: representaciones, cuenta fuera de alcance, presupuestos sobre lo incorporado, `knowledge` con 6 M focal | `knowledge-bundles.md` §10; catálogo v2 |
| D-C5 | revisión focal de 18 entradas | 15 confirmadas, 3 autoridades ajustadas, 2 finalidades corregidas | `modified-files.yml` |
| D-C6 | frontera upstream como aceptación STATIC | implementada: `static.upstream-boundary` e `infra.upstream-boundary` | registro de verificación; `verification-levels.md` |
| D-C7 | integrar C primero | C integrado primero en la sesión 1 (`e9cafb26`) y C2 primero en la sesión 2 | rama de integración |
| D-C8 | `UPSTREAM.md` desde el blob | implementada en generador y verificador, con pruebas LF, CRLF, errónea y ausente | `knowledge-bundle.psm1`, verificador |

## 2. Identidades

| Etapa | Commit | Árbol | Contenido |
|---|---|---|---|
| Base publicada | `0829c19601` | `f732c221` | Q, `main` = `origin/main`, 1.2.3 cerrada |
| Sesión 1 integrada | `96f51dc1b3` | — | registro de la resolución (`ec7e82d0`), C de la sesión 1 (`e9cafb26`), expedientes A y B |
| C2 | `eefce2898f` | `914a3e99` | STATIC e INFRA_UNIT ACCEPTED |
| A | `dcc5ba740b`, `d28e539d94` | `716cfef3` (primero) | DT-2 |
| B | `5315a62397`, `51615c662d` | `4e56ff33` (primero) | D-CU2 B-1 y su contrato |
| Integración | `51a6e20c05` (C2), `0e6435b393` (A), `7351a6a621` (B) | — | merges sin avance rápido |
| Reconciliación | `2d9f229c13`, `3abdb7f2c3` | — | registro upstream y avisos D-C3 |
| Versión | `05327a61be` | — | 1.2.4, fecha 2026-12-02 |
| Inventarios | `61aff08c80` | `ff4f1df9` | candidato técnico `T` (`61aff08c80e82aa8fdd01a045de75ffc432d7385`) |
| Expediente | este registro | — | descendiente documental de `T` |

## 3. Resultado de DT-2

**Resuelta en el candidato** conforme a D-A1/D-A2 (implementación `dcc5ba74`, fixtures `d28e539d`, integración
`0e6435b3`). Las splines que AutoCAD 2026 vuelve a guardar con el bit 2 activo y los datos anclados y exactamente
cerrados se admiten; la importación por lotes las toma y crea sus construcciones.

| Caso | Plan (Gate A §10) | Evidencia | Resultado |
|---|---|---|---|
| V-1 | C1 y C2 guardados por AutoCAD (`70 = 15`) | `GeoCeDG124Dt2PeriodicFlagTest`; fixture auténtico C1 | admitidos; `dataDigest` `5285b774…576945ac`, el de la exportación original |
| V-2 | X3 (`70 = 11`), G3 (`1067`), G5 (`3115`) | ídem; fixtures X3 y G | admitidos, `POLYNOMIAL`, cierre exacto |
| V-3 | X15 no anclado con bit 2 | ídem (sintético) | `PERIODIC_UNSUPPORTED` |
| V-4 | X16 y X17 no anclados sin bit 2 | ídem | `NOT_CLAMPED_UNSUPPORTED`, sin cambios |
| V-5 | cúbica abierta anclada con bit 2; X10 casi cerrada (hueco `10⁻¹²`) | ídem | `PERIODIC_UNSUPPORTED`, sin tolerancia |
| V-6 | matriz de banderas `70 ∈ {8…15}` sobre los mismos datos | ídem | misma admisión y mismo registro salvo `CLOSED_FLAG_CONTRADICTED` |
| V-7 | X5 (`70 = 11`, cerrada con esquina) | ídem | admitida |
| V-8 | almacén escrito por el candidato leído por el códec de 1.2.3 y al revés | sonda `a-dt2/probe` (`v8-*`) | relectura idéntica en ambos sentidos, sin `MALFORMED_STORE` |
| V-9 | importación por lotes real | `GeoCeDG124Dt2BatchDesktopTest`; sonda (`v9-*`) | 1.2.3: C1 y X3 no arrancan (`NO_ADMITTED_REFERENCES`) y G toma 1 de 3; candidato: C1 `APPROXIMATED`, X3 `CONVERTED`, G 3 × `CONVERTED` |
| V-10 | conversión, aproximación, exportación y reimportación | `GeoCeDG124Dt2ExportRoundTripTest` y batería | igual que sin bit 2; exportación con 9 o 13 y mismo `dataDigest` al reimportar |
| V-11 | regresión del lector frente al oráculo de 1.2.3 | sonda: `common.jar` publicado (`afec8494…`) frente al candidato (`a4dd8fa7…`) | el jar publicado reproduce byte a byte el oráculo `repro-1.2.3.txt`; el candidato cambia exactamente los 10 ficheros con bit 2 de la clase y deja iguales los otros 25 |

La reproducción del defecto con el producto publicado (V-9 y V-11 en 1.2.3) y su resolución con el candidato se
obtuvieron ejecutando, no deduciendo del código.

## 4. Clase exacta admitida

Con el bit 2 del grupo 70 activo, una entidad `SPLINE` se admite sólo si se cumplen a la vez:

1. grado `1 ≤ p ≤ 7` (`P_MAX_IMPORT`), `n + 1 ≥ p + 1` puntos de control y recuentos coherentes (`x`, `y`, `z`
   opcional, nudos `= n + p + 2`);
2. nudos anclados en ambos extremos con los predicados existentes: los `p + 1` primeros nudos iguales entre sí y
   los `p + 1` últimos iguales entre sí, por igualdad exacta;
3. `P₀ = Pₙ` exactamente, coordenada a coordenada (`x` e `y`, la convención `isExactlyClosed`);
4. el resto de predicados del lector, sin cambios.

No hay tolerancias nuevas, no depende del programa productor y no exige continuidad C¹. Todo lo demás con el bit 2
sigue siendo `PERIODIC_UNSUPPORTED`: representaciones periódicas no ancladas, curvas casi cerradas y curvas
abiertas. No hay conversión aproximada de representaciones periódicas. Es un cambio de admisión de una clase de
referencias DXF, no de la semántica de las B-splines (`dxf-spline-reference.md`, enmienda A-DT2-1, §4.3 y §4.4).

## 5. Compatibilidad y fidelidad

- **Fidelidad geométrica.** Puntos de control, pesos, nudos, dominio, orientación y evaluación se conservan
  exactamente; el `dataDigest` de una referencia admitida es el de los datos del archivo (C1 = el de la
  exportación original de GeoCeDG).
- **Identidad de bytes.** No se conserva el grupo 70 ni el bit 2 (aceptado en D-A2); el exportador escribe sus
  propias banderas (9, o 13 si es racional). La reexportación no reproduce los bytes de AutoCAD; la reimportación
  reproduce el mismo `dataDigest`.
- **Persistencia.** Sin cambio de formato: un almacén escrito por el candidato se lee con el códec de 1.2.3 y al
  revés (V-8).
- **Lector.** Fuera de la clase, el lector se comporta como en 1.2.3 (V-11).
- **Sin cambios** en el núcleo, `DxfSplineReference`, el almacén, las causas o los diagnósticos.

## 6. Resultado de D-CU2

**Corregida en el candidato** con B-1 (implementación `5315a623`, contrato `51615c66`, integración `7351a6a6`).
La prueba V-CON-1 del consumidor CU2 (`PreG9BCu2AuthorModelConsumerTest`, cuatro filas de `e_2` con
`seam=[INTERIOR]`) pasa 8/8 en la rama B y en el candidato integrado; `theCertificateIsTheSingleClosureAuthority`
y el resto de la clase pasan; la migración CU2 (`PreG9BCu2ConsumerMigrationTest`) pasa 13/13. `daf795dcd`/R3 no se
revierte y C-12 se mantiene.

## 7. B-1: descripción y validación

**Mecanismo.** Una muestra es recuperable sólo si la evaluación del lugar devuelve `EVALUATION_FAILED` en un
parámetro de una componente de búsqueda cuya existencia está certificada. Se sustituye por la primera sonda válida
de `p + d, p − d, p + 2d, p − 2d, …` (`d` = ulp de `p`, que se duplica), dentro del intervalo abierto entre las
muestras vecinas y en el lado propio de la componente, con un máximo de 128 sondas; cada sonda se carga al
presupuesto existente como una subdivisión y una evaluación. Las muestras extremas no se mueven. Una sonda que falla
por otra causa detiene la búsqueda. Se aplica a las muestras interiores de la rejilla y a los puntos medios de
bisección, en las dos capacidades (objetivo extendido y sólo evaluador). Un resultado que usó una sustitución lo
declara con `INVALID_SAMPLE_RECOVERED` (inglés y español), que no se persiste.

**Salvaguardas B-1.1…B-1.5.** Determinista y acotada; nunca cruza discontinuidades, zonas de inexistencia,
singularidades ni límites de componente; un cambio de signo sigue sin certificar nada; identidad por rama,
componente y parámetro, sin deduplicación por coordenadas; al agotarse, se conservan los diagnósticos y la
incompletitud; sin cambio de formato persistente; no conmuta a B-2 ni B-3; no se afirma que la primera sonda sea la
más cercana. Sin cambios de tolerancias, modelos ni oráculos.

**Validación.** `GeoCeDG124Dcu2InvalidSampleRecoveryTest` 9/9 (casos positivos y negativos, guardas, presupuesto,
identidad, diagnóstico); V-CON-1 y la clase CU2 en verde; prueba de localización 4/4; en el candidato integrado, las
selecciones `PHASE` directamente afectadas por ejecución real del productor (`pre-g9b-cu2.shared` y las cuatro
selecciones CU7 de interacción general) y la campaña FINAL (§16). `NOT_ESTABLISHED` se mantiene donde corresponde y
ningún resultado pasa a `EMPTY`.

**Hallazgo (no regresión).** En la capacidad sólo evaluador, la deduplicación existente fusiona intervalos
aislantes que se tocan, de modo que un caso con dos raíces muy próximas da una sola; el control sin ventana muestra
lo mismo, así que es anterior a B-1. La prueba exige que la ruta extendida encuentre las dos y que la de reserva
coincida con su control. Se registra como deuda (§19).

## 8. Sondeo CU (D-B5)

Sondeo acotado sobre el modelo del autor de CU, en `excCyl` = 2,9 y 3,7: para cada Locus V2, 24 parámetros
interiores por componente certificada, la costura y los vecinos a `10⁻⁷` de los extremos (370 consultas por
ejecución), con la misma sonda sobre la base `7ad052a4` y sobre B-1.

- Sólo cambia `e_2`: 52 consultas añaden el diagnóstico y 2 raíces de costura se recuperan. Raíces encontradas:
  360 → 362, sin ninguna perdida.
- Ocho consultas no encuentran la raíz en ninguna de las dos ejecuciones: `e_1` en `t = ±π ∓ 10⁻⁷` (la cuerda de la
  sonda cruza el pliegue) y `o`, `v`, `w` y `a_1` en `excCyl` = 3,7, `t = 1,51170782901268`, sin que se active la
  recuperación. Son anteriores, de otra causa, y se registran como observación (§19); no se corrigen en B-1.

## 9. Inventarios y catálogos (D-B2, D-B3)

Regeneración única sobre el candidato integrado `05327a61` (árbol `202218a7`), en secuencia, en un checkout limpio,
sin Gradle concurrente, con el productor canónico `gradle-test-evidence-producer.ps1` y el actualizador oficial
`update-verification-junit-inventory.ps1`; resultado confirmado en `T` = `61aff08c80` (sólo inventario y la línea
del pin `junit_inventory` del registro).

| Selección | Evidencia | Antes | Después |
|---|---|---|---|
| `discovery.shared` | ejecución en seco | 7363 | 7385 (+22: pruebas nuevas de A y B) |
| `discovery.desktop` | ejecución en seco | 2817 | 2819 (+2: prueba Desktop de A) |
| `final.shared` | ejecutada, 0 fallos | 8340 | 8362 (+22) |
| `final.desktop` | ejecutada, 0 fallos (2.ª ejecución) | 2634 (conjunto de 1.2.0) | 2887 |
| `pre-g9b-cu2.shared` (D-B3) | ejecutada | 243 | 243 (hash renovado) |
| `pre-g9b-cu7-general-point-interaction{,-r3,-r4}.shared`, `pre-g9b-cu7-r5.shared` (D-B3) | ejecutadas | 198 / 250 / 285 / 291 | iguales (hashes renovados) |
| `pre-g9b-maint-a-dxf0.shared` | ejecutada | 100 | 111 (+11 DT-2) |
| `pre-g9b-maint-a-dxf0-rc.shared` | ejecutada | 55 | 66 (+11) |
| `pre-g9b-maint-a-dxf0-exp.shared` | ejecutada | 176 | 189 (+13: DT-2 y exportación) |
| `pre-g9b-maint-a-dxf-batch.shared` | ejecutada | 136 | 147 (+11) |

Cada selección renovada añade `{commit, tree}` de la evidencia a sus `input_identities`. Pin `junit_inventory`:
`3e81dfc8…` → `16d83783…`. No se ha reescrito ninguna evidencia histórica. Las selecciones cuyos filtros cubren
pruebas modificadas pero no nuevas (las cuatro pruebas de versión) conservan sus identidades.

**Primera ejecución de `final.desktop` (conservada).** 2887 pruebas, 5 fallos, 6 omitidas:
- 4 de `GeoCeDG120ConeCertificationTest` y `GeoCeDG120ConePlacementLifecycleTest`: falta el modelo del autor en su
  ruta por omisión `C:\Temp\InterCilConoOblique_2.cedg` (fijado por SHA-256 `4cde946e…`, sin salvaguarda de omisión).
  El fichero exacto está archivado en `artifacts/agent/geocedg-1.2.0/InterCilConoOblique_2-baseline.cedg`; se
  restauró en su ruta (fichero nuevo, nada sobrescrito) y las 4 pruebas pasan. Causa de entorno, anterior al ciclo.
- 1 de `GeoCeDGDxfBatchRoutesWindowTest`: residuo `awtListeners 4 → 5` en las rutas a, b y c. No se reprodujo sola,
  tras la prueba DT-2 Desktop ni con el prefijo exacto de 56 clases de esa ejecución; código de prueba de DXF-BATCH no
  tocado por el ciclo. Intermitente, anterior (FIND-124-8).
La segunda ejecución pasó sin fallos. Las 6 omisiones son 5 casos de `Maintenance120ConeInteractionDesktopTest`
(modelo del autor opcional ausente: cobertura no establecida) y uno de `CasValueExtractor` (upstream).

## 10. Frontera upstream (D-C6)

- **Mecanismo canónico.** `tools/agent/upstream-boundary.ps1` produce ahora un informe estructurado
  (`Get-GeoCeDGUpstreamBoundaryReport`); `Assert-GeoCeDGUpstreamBoundary` lo envuelve para `verify-baseline.ps1`.
- **Aceptación.** `static.upstream-boundary` (hoja `SAFETY`, `STRUCTURED_CONTRACT_V1`), requerida por `STATIC`,
  `INTEGRATION` y `FINAL`, con `tools/agent/checks/upstream-boundary.ps1`. Comprueba el baseline exacto (pin,
  registro y `UPSTREAM.md` nombran el mismo commit, ancestro de `HEAD`), la disponibilidad de los objetos, las
  diferencias efectivas añadidas, modificadas y eliminadas del árbol de trabajo (preparado, sin preparar y sin
  seguimiento), entradas ausentes, espurias, tipo de cambio, duplicados, rutas fuera de la frontera y la validez del
  registro contra su esquema. Un historial superficial o un objeto ausente dan `EVIDENCE_UNTRUSTED`, nunca aceptación.
- **Esquema.** Regularización compatible (`schema_version` 1): rutas Gradle de raíz (`build.gradle.kts`,
  `settings.gradle.kts`, `gradle.properties`, `gradlew`, `gradlew.bat`) y `change: deleted`. El generador y el
  verificador de bundles aceptan las eliminaciones explícitas.
- **Pruebas.** `infra.upstream-boundary` (`tools/agent/tests/upstream-boundary.Tests.ps1`, INFRA_UNIT y FINAL):
  11 casos y 24 aserciones (registro completo con añadido, modificado, eliminado y fichero Gradle de raíz;
  diferencias sin registrar; entrada sin diferencia; tipo erróneo; rutas fuera de la frontera y cambio desconocido;
  cambios sin confirmar y sin seguimiento; pines incoherentes; baseline fuera del historial; objeto ausente;
  historial superficial; registro real contra el esquema).
- **Sonda real.** Sobre la rama A antes de integrar, el informe detectó exactamente los 7 ficheros de A sin
  registrar; sobre el candidato integrado, tras registrar los 8 de A y B: `CONTRACT_SATISFIED` con 1527 añadidos y
  195 modificados.
- **Checkout y CI.** Exige el historial completo que contiene el baseline; los worktrees locales lo cumplen. No hay
  flujo de GitHub Actions activo (retirado); un CI futuro necesitaría `fetch-depth: 0`. Documentado en
  `verification-levels.md`.
- **Regla `text eol=lf`** para los recursos de prueba post-R1 (sus blobs ya eran LF; no cambia ningún byte versionado).

## 11. BUNDLE-GEN-1…4

| Obligación | Estado |
|---|---|
| BUNDLE-GEN-1 (`older-reader-1.2.2.out.txt`, windows-1252, no OEM) | resuelta en el candidato por D-C1: declaración sólo por hash verificada; `knowledge` se genera (§13) |
| BUNDLE-GEN-2 (`.dxf` y `.tokens`) | corregida en la sesión 1 (`95a665b4`) |
| BUNDLE-GEN-3 (`LayerManager.java`) | corregida en la sesión 1 (`8a5874b4`) |
| BUNDLE-GEN-4 (105 añadidos sin registrar) | corregida en la sesión 1 (`0864e320`) |
| Presupuestos y línea de 110 673 bytes | resueltos por D-C4: presupuestos sobre lo incorporado, JSON de huellas referenciado |

## 12. Política de contenido incorporado y referenciado (D-C4)

Contrato `knowledge-bundles.md` §10 (manifiesto y catálogo versión 2):

- cuatro estados para cada ruta incluida: `EMBEDDED`, `REFERENCED` (identidad del blob y hashes, recuperable con
  `git show <commit>:<ruta>`), `HASH_ONLY` (ruta explícita, codificación declarada verificada, procedencia y
  justificación) y fuera de alcance contado por motivo con el SHA-256 del listado;
- los ficheros `UPSTREAM_MODIFIED` se incorporan siempre completos (con sus diffs en `source`);
- reglas deterministas `reference` y excepciones `embed` por perfil, parte de la configuración canónica y de la
  identidad del bundle; cada entrada registra la regla que decidió;
- los referenciados mantienen la decodificación UTF-8 estricta: ninguna otra codificación entra en silencio;
- presupuestos sobre el contenido incorporado; `maximum_files` cuenta todas las entradas; presupuestos focales por
  perfil acotados (3000 ficheros, 10 M de tokens); las opciones por ejecución quedan marcadas
  `DIAGNOSTIC_OVERRIDE`;
- `source` referencia recursos de prueba, pruebas Desktop (en profundidad en `frontend-dxf`), pruebas Locus (en
  profundidad en `locus-v2`) y los verificadores históricos de puertas de fase; `knowledge` referencia la evidencia
  máquina de `geocedg/validation/**` y los prompts de tareas históricos, con presupuesto focal de 6 M justificado
  (unos 4,9 M incorporados ya antes de los registros de 1.2.4); `frontend-dxf` referencia recursos de prueba; el JSON
  de huellas de R5-B no se reformatea ni se trocea (opción c); `maximum_chunk_tokens` sigue en 16 000.

## 13. Comparación cuantitativa de bundles

Candidatos versión 2 generados con el mecanismo canónico sobre `T` (checkout limpio, `core.autocrlf=true`), con los
presupuestos del catálogo (`budget_origin` = `CATALOG`) y verificados por el verificador independiente (salida 0 en
los cuatro). Copia en `artifacts/knowledge/geocedg-1.2.4-candidate-61aff08c/` del checkout principal. No son
definitivos: los definitivos se generarán sobre el baseline publicado de 1.2.4; los bundles históricos no se han
tocado.

| Perfil | Bundle | Entradas: incorporadas / referenciadas / sólo hash | Fuera de alcance | Bytes incorporados | Tokens incorporados (presupuesto) | Tokens referenciados | Trozos | Generación / verificación |
|---|---|---|---|---|---|---|---|---|
| `source` | `kb-v2-633868e4…` | 1830: 1271 / 559 / 0 | 10 007 (2040 restringidos, 7967 upstream sin cambios) | 18 139 233 | 4 535 267 (5 000 000) | 2 730 042 | 1363 | 1025 s / 992 s |
| `knowledge` | `kb-v2-612d280f…` | 1449: 991 / 457 / 1 | 27 restringidos | 19 597 636 | 4 899 777 (6 000 000) | 1 653 162 | 1052 | 185 s / 172 s |
| `frontend-dxf` | `kb-v2-2b2da012…` | 500: 493 / 7 / 0 | 19 restringidos | 7 833 576 | 1 958 581 (5 000 000) | 74 087 | 509 | 120 s / 113 s |
| `locus-v2` | `kb-v2-5bc353e1…` | 710: 710 / 0 / 0 | 3 restringidos | 8 921 815 | 2 230 715 (5 000 000) | 0 | 731 | 128 s / 119 s |

Reproducibilidad: `knowledge` generado dos veces en directorios distintos da el mismo identificador, el mismo
manifiesto (`b85636c7…`) y el mismo archivo (`3713a80b…`). Los cuatro manifiestos registran `baseline.version` =
`5.4.928.0` en este checkout CRLF, donde la versión 1 registraba «unknown» (D-C8).

**Antes y después.**

| Perfil | Versión 1 (última generada o diagnóstica) | Versión 2 sobre `T` |
|---|---|---|
| `source` | `dc49185a`: 790 ficheros, 2 841 877 tokens; sobre `95a665b4` bloqueado (línea de 110 673 bytes y presupuesto); diagnóstico con presupuestos ampliados: 1820 ficheros, 7 109 967 tokens, 1868 trozos | 1830 entradas, 1271 incorporadas, 4 535 267 tokens, 1363 trozos, presupuestos del catálogo |
| `knowledge` | `dc49185a`: 371 ficheros, 1 459 691 tokens; sobre `95a665b4` bloqueado (BUNDLE-GEN-1) | 1449 entradas, 991 incorporadas, 1 sólo hash, 4 899 777 tokens |
| `frontend-dxf` | bloqueado por la línea de 110 673 bytes | 500 entradas, 7 referenciadas (entre ellas el JSON de huellas), 1 958 581 tokens |
| `locus-v2` | `95a665b4`: 709 ficheros, 2 221 211 tokens, 730 trozos | 710 entradas, 2 230 715 tokens, 731 trozos |

Criterios: los de §12. El candidato v1 de `locus-v2` de la sesión 1 sigue siendo evidencia histórica válida de
`95a665b4`, pero no vale para `T` (B cambia código Locus y el esquema es v2); por eso se regeneró.

## 14. D-C8

- `UPSTREAM.md` se lee del blob del commit del snapshot, en el generador y en el verificador; si existe, exige
  exactamente una declaración bien formada; `unknown` queda reservado para su ausencia.
- Pruebas: blob LF, blob CRLF, copia de trabajo modificada que no se lee, declaración duplicada, declaración mal
  formada y documento ausente. La prueba encontró que la propia fixture de G9O1 nunca había llevado una declaración
  bien formada (las comillas invertidas eran escapes de PowerShell), y por eso la versión 1 registraba «unknown»; se
  corrigió la fixture.
- Reproducibilidad independiente del fin de línea: el mismo commit genera manifiesto y archivo idénticos byte a byte
  desde un checkout LF y desde uno CRLF (`core.autocrlf=true`).
- Identidad: los identificadores `kb-v2-` son disjuntos de los `kb-v1-`; el generador nunca sobrescribe un bundle
  existente (sólo acepta una reproducción idéntica, que deja intacta); los bundles históricos v1 siguen siendo
  evidencia válida bajo las herramientas v1 de su propio commit.

## 15. Verificaciones focales e integradas

| Verificación | Commit | Resultado |
|---|---|---|
| Pruebas focales de A (lector, fidelidad, códec, escritor, lote, exportación, DT-2, guías) | rama A | verdes (DT-2 11/11, exportación 2/2, Desktop DT-2 2/2…) |
| Sonda de compatibilidad V-8/V-9/V-11 | rama A y `common.jar` publicado | §3 |
| Pruebas focales de B (B-1 9/9, CU2 consumidor 8/8, localización 4/4) | rama B | verdes |
| Sondeo CU (D-B5) | base `7ad052a4` y B-1 | §8 |
| Suite de bundles (`knowledge-bundle.tests.ps1`) | rama C2 | 3 ejecuciones; la última verde con todas las ampliaciones |
| Suite de frontera (`upstream-boundary.Tests.ps1`) | rama C2 | 11 casos, 24 aserciones, verde |
| `STATIC` | `eefce289` (C2) | ACCEPTED / COMPLETE |
| `INFRA_UNIT` | `eefce289` (C2) | ACCEPTED / COMPLETE, 23 hojas |
| Focales integradas: compartidas (35) y Desktop (107, incluida la matriz de capacidades) | `05327a61` | verdes |
| Selecciones `PHASE` directamente afectadas, por productor real | `05327a61` | §9: todas completas y sin fallos |
| `STATIC` | `T` | ACCEPTED / COMPLETE |
| `INFRA_UNIT` | `T` | ACCEPTED / COMPLETE, 23 hojas |
| `WORKSTATION` | `T` | ACCEPTED / COMPLETE |
| `FINAL -PlanOnly` | `T` | COMPLETE, 70 nodos, plan `8a3ffa88…` |
| `FINAL` (campaña única) | `T` | `REJECTED_VERIFICATION_CORE` / `INCOMPLETE`: 43/43 contratos satisfechos, cobertura incompleta por 5 identidades omitidas (§16) |
| `PACKAGING` | `T` y artefactos | ACCEPTED / COMPLETE (§17) |

No se ejecutó `INTEGRATION` aparte: `FINAL` subsume sus selecciones (`verification-levels.md`, «Three levels of use»).

## 16. Resultado de FINAL

**Campaña única autorizada, ejecutada sobre `T` = `61aff08c80e82aa8fdd01a045de75ffc432d7385` (árbol
`ff4f1df9…`): `REJECTED_VERIFICATION_CORE`, cobertura `INCOMPLETE`.** Ejecución `verification-de7ace6f72fe4734829787e162e9a1eb`,
4125 s, plan `8a3ffa88…` de 70 nodos; `verification-result.json` SHA-256 `b17ea0a6…`; evidencia completa en
`artifacts/agent/geocedg-1.2.4-s2/verification-t-61aff08c/final/`.

- 43/43 contratos de aceptación satisfechos (semánticos, de seguridad y de núcleo), incluidos `static.upstream-boundary`
  e `infra.upstream-boundary`; ningún contrato violado ni no fiable; ninguna prueba fallida: `final.shared` 8362 y
  `final.desktop` 2887 pruebas sin fallos.
- **Causa del rechazo:** `junit.desktop.final.semantic` no alcanza cobertura completa porque 5 identidades exigidas de
  `Maintenance120ConeInteractionDesktopTest` se abortaron por su supuesto «The author's model is not installed:
  `C:\Temp\InterCilConoObliqueFinal.cedg`» (SHA-256 fijado `de9d494e…`). Ese modelo del autor no está en este equipo ni
  en ningún archivo de evidencia; el verificador falla cerrado ante identidades exigidas omitidas, como debe.
- Diagnósticos (no afectan a la aceptación): `junit.desktop.revision3-diagnostic` falla porque falta el fichero de smoke
  del autor `artifacts/smoke-test-g9u1/Revision3.cedg` en este worktree; el diagnóstico de gobernanza permanente.
- No se ha relabelado ni modificado el resultado; no se ha ejecutado una segunda campaña. La prueba intermitente de
  FIND-124-8 pasó en esta campaña.

La resolución exige una decisión agrupada del autor antes de cualquier nueva ejecución exhaustiva (§21). El candidato no
avanza a la aprobación definitiva mientras esta cobertura no se resuelva o el autor no decida sobre ella.

Continuación (2026-12-03): el autor resolvió sustituir el modelo de referencia; la corrección R1 y la segunda campaña,
aceptada sobre `T2`, constan en §22. Este apartado conserva el resultado de la primera campaña tal como se produjo.

## 17. Empaquetado y D-PKG-VERIFY

Construcción con el procedimiento de 1.2.3 R2 (`tools/release/build-windows-package.ps1 -Target All
-DistributionProfile NC` desde una unidad sustituida, checkout limpio en `T`): 145 s, `PACKAGING TECHNICAL BUILD =
PASS`, `HEAD` y estado sin cambios. `PACKAGING` sobre los artefactos: **ACCEPTED / COMPLETE** (`packaging.product`,
`packaging.repository-safety`, `packaging.toolchain-safety`).

| Comprobación | Resultado |
|---|---|
| Correspondencia | `build-manifest.json`: `source_revision` = `T`, versión 1.2.4, fecha 2026-12-02, perfil NC; la procedencia incrustada (`repository.commit` = `T`, `CLEAN`) la confirma el smoke |
| Sumas | `SHA256SUMS.txt`: 7 entradas, todas correctas en la copia del checkout principal |
| ZIP y app-image | 433 ficheros, idénticos a `app-image.SHA256SUMS.txt` |
| SBOM | CycloneDX 1.5, 117 componentes, «GeoCeDG 1.2.4» |
| Avisos | marca NC presente; sin aviso de evaluación interna |
| Licencias | `NO_MATERIAL_LICENSING_DELTA` (2 informativos: jars propios reconstruidos); 56 componentes, como 1.2.3 |
| Diferencia con 1.2.3 | 9 ficheros: `common.jar`, `common-jre.jar`, `desktop.jar`, `GeoCeDG.exe`, `GeoCeDG.cfg`, `.jpackage.xml`, `geocedg-distribution.json`, `legal/assets-manifest.yml` (D-C2), `legal/resolved-runtime-components.json`; ninguno añadido ni retirado |

**D-PKG-VERIFY** (condiciones de D-BT74-REG, agente y sondas conservados de 1.2.3):

| Escenario | Nivel 1: anfitrión = producto empaquetado | Nivel 2: sonda O1-B (`656e0d02…`) | 1.2.3 nivel 1 / nivel 2 |
|---|---|---|---|
| `VALID`, 642 objetos (×3) | 2,19–2,26 s | 2,43–2,45 s | 2,18–2,25 / 2,42–2,46 s |
| `VALID`, 3 202 objetos (×3) | 4,30–4,37 s | 5,30–5,40 s | 4,30–4,35 / 5,33–5,40 s |
| `VALID`, 13 442 objetos (×3) | 15,4–15,5 s; heap 324–373 MiB | 19,9–20,2 s; 296–324 MiB | 15,5–15,7 / 20,2–20,3 s |
| archivo dañado | `INVALID` (XMLParseException), 1,36 s | — | igual |
| Cancel a 1 s (×3) | `CANCELLED` en 1,00–1,02 s | `CANCELLED` en 1,05 s | igual |
| montón insuficiente (`-Xmx96m`) | `OUT_OF_MEMORY`, salida 87 | — | igual |
| proceso auxiliar terminado | `ABNORMAL_EXIT` | — | igual |
| lanzador ausente | `LAUNCH_FAILED` en 1 ms | — | igual |
| ruta del producto | Cancel durante la verificación de recuperación: documento idéntico, referencias 1344 → 1344; segundo intento `COMPLETED` (+640 objetos) | — | igual |

En todas las filas: ningún proceso superviviente, ningún directorio privado nuevo, documento y marca de guardado sin
cambios, árbol de procesos con el lanzador empaquetado.

**Smoke técnico del producto empaquetado** (copia externa verificada 433/433; imagen intacta después; cierre con código 0):

| Comprobación | Resultado |
|---|---|
| Arranque, identidad y versión | runtime y *class path* de la imagen; `GeoCeDG 1.2.4`, fecha 2026-12-02; «Acerca de» EN/ES con condición NC; procedencia `T`, `CLEAN` |
| Casos DT-2, importación individual | C1, X3 y G admitidos (1, 1 y 3 referencias) con los `dataDigest` exactos `5285b774…`, `ee77978d…`, `e3dfaf58…` |
| DT-2 por lotes | C1 `APPROXIMATED`, X3 `CONVERTED`, G 3 × `CONVERTED`; Deshacer y Rehacer de un paso |
| Lote mixto y lotes grandes | `COMPLETED`; conversión, aproximación y referencias conservadas; Deshacer y Rehacer de un paso |
| Cancelación | §D-PKG-VERIFY |
| Guardado y reapertura | guardado por el menú; nuevo arranque con el documento: 14 274 objetos, 1425 referencias; la recarga en proceso es igual a lo guardado (la carga de arranque cambia atributos de presentación de auxiliares ocultos: limitación conocida de 1.2.3) |
| Terminación | sin supervivientes, sin residuos de recuperación, sin volcados |

**Instalación y actualización desde 1.2.3** en Windows Sandbox (sin red; paquetes 1.2.3 publicados con SHA-256
`6fc6f949…` y `52e5cc76…`): MSI 1.2.3 → documento creado con 1.2.3 → MSI 1.2.4 (una sola entrada de desinstalación) →
reapertura del documento en 1.2.4 por la asociación `.cedg` → desinstalación limpia; EXE 1.2.3 → EXE 1.2.4 (una sola
entrada) → reapertura por la asociación → desinstalación limpia. El árbol instalado es la app-image salvo
`app/.jpackage.xml` → `app/.package`. La actualización con el EXE, no ensayada en 1.2.3, queda ensayada. La instalación
de trabajo del autor no se tocó.

## 18. Candidato de release y artefactos congelados

Nota (2026-12-03): estos son los paquetes construidos desde `T`. Para la publicación los sustituyen los reconstruidos
desde `T2` (§22.7); éstos se conservan sin cambios como evidencia de `T`.

| Artefacto | Tamaño | SHA-256 |
|---|---|---|
| `GeoCeDG-1.2.4-windows-x64-nc.zip` | 106 626 260 | `8186d8fb00af5a51fa34b3f40635b9867e704708e4fd6e55a1cc6517abcc1d91` |
| `packages/GeoCeDG-1.2.4-windows-x64-nc.msi` | 99 995 182 | `0abef884d80057ebf7f532f91f78e86e0bee3843004e9cbea24ab037a58b37ea` |
| `packages/GeoCeDG-1.2.4-windows-x64-nc.exe` | 100 568 576 | `01434b7901fbcbd8f0766f1db1a920ebbfec06df079204c6df55d5ee5999a817` |
| `geocedg-windows.cdx.json` | — | `117748f0285454ea0786ed26a016a0c11ac8bc49f9184f45acaa6d09b74f0ce2` |
| `build-manifest.json` | — | `703989fc5ce58b8b33c3fa6e546e8f59d2850ec9f9ba2b6482df66d674d4480f` |
| `resolved-runtime-components.json` | 51 525 | `66cddeb1136478ff810cabd17e6587d24c321e33009cc16ae5763f22772db170` |
| `app-image.SHA256SUMS.txt` | — | `60a4d3c7a8e62bfb24732d8859f83cfbb63868e92501c44de7147dba53b8fa8c` |

Ubicación: `artifacts/packaging/windows-1.2.4-nc-candidate/` del checkout principal (copia de la salida del worktree de
integración, comprobada con `SHA256SUMS.txt`).

**Destino de la futura etiqueta:** `v1.2.4` → `61aff08c80e82aa8fdd01a045de75ffc432d7385` (el commit técnico construido,
política de `docs/releases/README.md`). Los registros documentales residen en descendientes clasificados como
documentales.

**Procedimiento de publicación (no ejecutado; requiere la autorización exacta del autor, AGENTS §8.1):** confirmar el SHA
y el árbol del descendiente documental `P` que se promueva; avance rápido no forzado de `main` a `P`; etiqueta anotada
`v1.2.4` → `T`; GitHub Release «GeoCeDG 1.2.4» con el cuerpo bilingüe del anexo A y los 9 activos (ZIP, MSI, EXE,
`SHA256SUMS.txt`, `app-image.SHA256SUMS.txt`, `build-manifest.json`, SBOM, inventario de componentes y aviso NC) con
sus resúmenes iguales a los congelados; registro de release `docs/releases/v1.2.4.release.json`; después, los bundles
definitivos sobre el baseline publicado y la retirada no destructiva de worktrees.

**Notas:** propuesta completa EN/ES en el anexo A. No modifican las notas de 1.2.3.

## 19. Deudas y hallazgos nuevos

**Resueltas técnicamente en el candidato (pendientes de aprobación del autor):** DT-2; D-CU2; BUNDLE-GEN-1 (D-C1) y los
presupuestos de bundle (D-C4); UPSTREAM-BOUNDARY como aceptación (D-C6); BRAND-STATUS-TEXT (D-C2); el
`baseline.version` dependiente del checkout (D-C8); `final.desktop` y las cinco selecciones `PHASE` históricas
desfasadas (D-B2, D-B3).

**Hallazgos nuevos de este ciclo (ninguno bloquea la release):**

| Id | Hallazgo | Tratamiento propuesto |
|---|---|---|
| FIND-124-1 | En la capacidad sólo evaluador, la deduplicación existente fusiona intervalos aislantes que se tocan: dos raíces muy próximas dan una. El control sin ventana coincide; es anterior a B-1 | deuda de validación; corrección en una tarea propia |
| OBS-124-2 | Sondeo CU: 8 consultas sin raíz antes y después de B-1 (`e_1` junto a `±π`, artefacto de la sonda; `o`, `v`, `w`, `a_1` en `excCyl` = 3,7, `t = 1,5117…`, sin activar la recuperación) | observación; caracterización en una tarea propia |
| FIND-124-3 | `tools/knowledge/tests/knowledge-bundle.tests.ps1` no es una hoja del registro (sólo lo ejecuta el verificador histórico de G9O1): sus 3 ejecuciones de este ciclo son evidencia focal, no INFRA_UNIT | decisión del autor sobre registrarla |
| FIND-124-4 | La fixture `UPSTREAM.md` de G9O1 nunca llevó una declaración bien formada (escapes de PowerShell); por eso v1 registraba «unknown» en las pruebas | corregida en C2 |
| FIND-124-5 | `docs/licensing/freehep-vectorgraphics-provenance.md` y `THIRD_PARTY.md:53` no citan `AbstractCharTable.java` ni `CharstringEncoder.java`, registrados como modificados (F4-D, 2026-10-14) | laguna documental en textos legales; decisión del autor (no se tocan textos legales sin autorización) |
| OBS-124-6 | D-C5: cinco finalidades ligeramente imprecisas y tres autoridades secundarias que el campo único `authority` no admite | se conservan; constan en el informe de revisión |
| OBS-124-7 | D-C3: estado histórico de avisos (195 ficheros modificados: 24 con aviso en cabecera, 13 fechados; ~83 sólo con marcas en el cambio; 87 sin comentario GeoCeDG, entre ellos los 6 de idioma). Es el estado ya publicado con 1.2.1–1.2.3 | regularización histórica: tarea separada, no ejecutada; ninguna implicación material nueva para 1.2.4 |
| FIND-124-8 | `GeoCeDGDxfBatchRoutesWindowTest`: residuo intermitente `awtListeners 4 → 5` (rutas a, b y c, contra la instantánea previa a la ruta a). Falló una vez en la primera ejecución de `final.desktop`; pasó sola, tras la prueba DT-2 Desktop, con el prefijo exacto de 56 clases, en la segunda ejecución y en `FINAL`. Hipótesis no establecida: un oyente AWT registrado por una instancia de aplicación (`DockManagerD`) aparece a veces después de la instantánea | deuda de validación de DXF-BATCH; puede volver a rechazar un `FINAL` por azar |
| FIND-124-9 | Pruebas que dependen de modelos del autor fuera del repositorio en `C:\Temp`: `GeoCeDG120ConeCertificationTest` y `GeoCeDG120ConePlacementLifecycleTest` fallan sin salvaguarda si falta `InterCilConoOblique_2.cedg` (restaurado aquí desde su copia exacta archivada); `Maintenance120ConeInteractionDesktopTest` se omite sin `InterCilConoObliqueFinal.cedg` (sin copia en el equipo), y esa omisión deja incompleta la cobertura de `FINAL` | decisión del autor (§21): proporcionar el modelo, versionarlo como fixture o declararlo no aplicable. **Resuelto en `T2`** (§22.3, §22.4): los dos modelos versionados en `models/regression/` |
| DIAG-124-10 | El diagnóstico `junit.desktop.revision3-diagnostic` falla porque falta el fichero de smoke del autor `artifacts/smoke-test-g9u1/Revision3.cedg` en el worktree de integración | diagnóstico, sin efecto en la aceptación. **Resuelto en `T2`** (§22.4): fichero versionado; diagnóstico `CLEAR` en la segunda campaña |
| OBS-124-11 | (2026-12-03) Entre los runtimes jlink de los paquetes de `T` y de `T2` difieren 71 bytes de `SystemModules$all` y `SystemModules$default`: mismo contenido con otro orden (§22.7). Entre 1.2.3 y `T` coincidieron | observación de reproducibilidad del empaquetado; sin efecto funcional |
| RA-1 | Comprobación autoral en la interfaz gráfica de AutoCAD | **realizada por el autor, satisfactoria** (2026-12-03, §20); antes, no realizada |

Siguen abiertas las deudas del registro vivo no tratadas en este ciclo (G9B, NURBS nativas, A-DXF1b/A3, DT-1,
endurecimiento general de DXF-BATCH, D-MEM, D-MEM-PHYS, D-O9, K15, OBS-123-1 y las demás), fuera del alcance de la
resolución.

## 20. Procedimiento del smoke autoral

Sobre el ZIP portable candidato (no sobre la instalación de trabajo del autor):

1. Descomprimir `GeoCeDG-1.2.4-windows-x64-nc.zip` en una carpeta nueva y comprobar su SHA-256 (§18).
2. *Ayuda → Acerca de GeoCeDG*: versión 1.2.4, fecha de versión 2026-12-02, compilación con el commit técnico, condición
   de distribución NC.
3. Abrir un documento guardado con 1.2.3 y guardarlo de nuevo; reabrirlo.
4. DT-2: *Archivo → Insertar → Importar referencia DXF…* con `dt2-c1-circle9-flag13.acad2026-dxfout.dxf` (copia en
   `artifacts/agent/geocedg-1.2.4-s2/author-smoke/`): una referencia cerrada admitida. Repetir con X3 y G (1 y 3
   referencias). *Gestionar referencias DXF…* → *Inspeccionar*; *Convertir en B-spline* con X3.
5. DT-2 por lotes: el mismo fichero G con el modo *Referencias y construcciones (lote automático, un único paso
   Deshacer)*: tres construcciones; Deshacer y Rehacer en un paso.
6. D-CU2: abrir el modelo CU del autor, intersecar `e_2` con una recta por su costura y comprobar la raíz y el
   diagnóstico *Muestra recuperada* en el inspector de resultados.
7. Guardar, cerrar y reabrir; las referencias y construcciones siguen.
8. RA-1 (opcional, no bloqueante): las instrucciones siguientes.

### Comprobación autoral RA-1 (D-A4): spline cerrada creada en la interfaz gráfica de AutoCAD

**Estado (2026-12-03): REALIZADA POR EL AUTOR — SATISFACTORIA**, tal como lo comunica en su aprobación
([registro de la aprobación autoral](geocedg_1_2_4_author_approval_record.md) §1), sobre el candidato empaquetado `T2`.
El autor no ha comunicado detalles experimentales y este registro no los supone. Estado anterior: no realizada.

**Objetivo.** Comprobar con la interfaz gráfica de AutoCAD (no con la consola, que sólo ofrece el
`SPLINE` clásico) cómo escribe AutoCAD una spline cerrada creada por el usuario, y si GeoCeDG 1.2.4 la
admite según la clase aprobada (D-A1: bit 2 activo, nudos anclados en ambos extremos y `P₀ = Pₙ`
coordenada a coordenada).

**Procedimiento de generación (unos 10 min).**

1. AutoCAD 2026, dibujo nuevo. Escribir `SPLPERIODIC` y anotar su valor (por omisión, 1). No
   cambiarlo.
2. Variante R1-a, método de vértices de control: `SPLINE` → `Método` → `CV` → `Grado` 3 → puntos
   (0,0), (100,0), (100,60), (0,60) → opción `Cerrar`.
3. Variante R1-b, método de ajuste: `SPLINE` → `Método` → `Ajustar` → puntos (0,100), (100,100),
   (100,160), (0,160) → opción `Cerrar`.
4. Variante R1-c (opcional): una spline abierta cualquiera y después `EDITSPLINE` → `Cerrar`.
5. Con cada spline seleccionada, `LIST`, y copiar el texto (en particular las líneas «Closed» y
   «Periodic», si aparecen).
6. Guardar el dibujo (`.dwg`) y después `GUARDARCOMO` → tipo **AutoCAD 2000/LT2000 DXF (\*.dxf)**,
   en *Herramientas → Opciones* del diálogo: formato ASCII, **16** decimales. Es el formato de la
   evidencia de 1.2.4 (`AC1015`).

**Importación en GeoCeDG 1.2.4** (el ZIP portable candidato de este ciclo; no la instalación de
trabajo).

1. *Archivo → Insertar → Importar referencia DXF…*, modo de sólo referencias, sobre el DXF guardado.
2. *Gestionar referencias DXF…* → *Inspeccionar* cada referencia: estado, cerrada o no, grado, número
   de puntos de control, dominio.
3. Para R1-a y R1-b, *Convertir en B-spline* (o *Aproximar…* si la conversión no procede).
4. Opcional: repetir con el modo *Referencias y construcciones (lote automático, un único paso
   Deshacer)*, y comprobar Deshacer y Rehacer.

**Resultado esperado.**

- Si AutoCAD escribe la spline cerrada con nudos anclados y primer y último puntos de control
  idénticos (como hizo la consola con G3 y G5), GeoCeDG 1.2.4 la admite como referencia cerrada, y
  la conversión de una spline polinómica es exacta.
- Si AutoCAD la escribe con una representación periódica no anclada, o con extremos distintos,
  GeoCeDG 1.2.4 la rechaza con la causa `PERIODIC_UNSUPPORTED`. Es lo que fija el contrato y no es
  un defecto, pero conviene comunicarlo: sería una representación fuera de la clase admitida.

**Evidencia que conviene conservar.** El `.dwg` y el `.dxf` tal como salieron de AutoCAD (sin volver a
guardarlos), el valor de `SPLPERIODIC`, el texto de `LIST`, el informe o el mensaje de la importación en
GeoCeDG, la versión y la compilación que muestra *Ayuda → Acerca de GeoCeDG*, y el `.cedg` guardado
tras importar.

**Comunicación del resultado.** Por variante: «admitida» o «rechazada (causa)», y si la conversión
fue exacta.

## 21. Decisiones finales pendientes

Disposición (2026-12-03): el autor aprobó `T2` y su alcance, confirmó la fecha de versión `2026-12-02`, comunicó RA-1
satisfactoria y autorizó la publicación bajo confirmación exacta, incluidas la nota OBS-124-11 como no bloqueante y la
política de bundles ([registro de la aprobación autoral](geocedg_1_2_4_author_approval_record.md)). Quedan: la
confirmación exacta de `T2` y `P` con la ratificación de las notas definitivas
([expediente de publicación](geocedg_1_2_4_publication_dossier.md) §2 y §7), los bundles definitivos tras la
publicación, la disposición de FIND-124-1, FIND-124-3, FIND-124-5, FIND-124-8 y D-C3 histórico, y la retirada de
worktrees con autorización específica. La lista siguiente conserva su redacción anterior.

1. **Decisión agrupada sobre `FINAL`** (la campaña única quedó `REJECTED_VERIFICATION_CORE / INCOMPLETE` sólo por cobertura; §16). Opciones: (a) el autor instala su modelo `C:\Temp\InterCilConoObliqueFinal.cedg` (SHA-256 `de9d494e…`) y autoriza una segunda campaña `FINAL` sobre el mismo `T`, sin cambio de código, que conservaría los paquetes y bundles ya construidos; (b) se versiona ese modelo como fixture del repositorio, lo que cambia `T` y obliga a reconstruir; (c) el autor declara esas 5 identidades no aplicables en el inventario, lo que también cambia `T`; (d) el autor acepta el candidato con la cobertura no establecida documentada. Recomendación: (a). **Resuelta por el autor el 2026-12-03** con la sustitución autorizada del modelo de referencia (variante de (b)); segunda campaña aceptada sobre `T2` (§22).
2. Aprobación del candidato técnico `T2` y de su alcance (A, B, C2, versión y corrección R1, incluidas la regla de autosuficiencia, su formalización en `AGENTS.md` y `verification-levels.md` y la comprobación preventiva `static.verification-input-locality`).
3. Designación de la fecha de versión (`2026-12-02`, provisional, como en el precedente de 1.2.3).
4. Aprobación de las notas EN/ES propuestas.
5. Aprobación de las reglas concretas de representación del catálogo de bundles y del presupuesto focal de 6 M de
   `knowledge` (la política ya está autorizada por D-C4).
6. Resultado de RA-1, si el autor la realiza.
7. Autorización de publicación con el SHA exacto (AGENTS §8.1): avance de `main`, etiqueta `v1.2.4` → `T2`
   (`b1cdd454…`), GitHub Release con los paquetes de §22.7, y después los bundles definitivos sobre el baseline
   publicado.
8. Disposición de los hallazgos FIND-124-1, FIND-124-3, FIND-124-5, FIND-124-8 y OBS-124-11 y de la regularización histórica de avisos (D-C3); FIND-124-9 y DIAG-124-10 quedaron resueltos en `T2`.
9. Retirada posterior de los worktrees A, B, C y DXF-BATCH (D-B4), sin operaciones destructivas sin autorización.

## 22. Corrección R1: modelo de referencia adoptado y autosuficiencia de las verificaciones

### 22.1 Autorizaciones del autor (2026-12-03)

1. **Sustitución autorizada del modelo de referencia y continuación de FINAL.** El autor autoriza adoptar su fichero
   `C:\Temp\InterCilConoObliqueFinal.cedg` (72 360 bytes, SHA-256
   `5e057a71956f37443cadb202917bcb0ac33a999f107d57663776bf726b732104`) como nuevo modelo de referencia autoral de
   `Maintenance120ConeInteractionDesktopTest`. Pide conservar una copia inmutable y verificable, no modificar el
   original, mantener la comprobación SHA-256 y la sustitución por propiedad, y demostrar focalmente las cinco pruebas
   sin omisiones antes de consumir la campaña `FINAL`. Autoriza ajustes focales de referencias a objetos, de preparación
   del escenario o de condiciones iniciales que conserven íntegramente la propiedad evaluada. No autoriza debilitar
   garantías, aumentar tolerancias, eliminar aserciones ni modificar el producto. Pide crear el candidato correctivo
   descendiente de `D` y continuar después con el segundo `FINAL`, sin publicar.
2. **Regla normativa permanente de autosuficiencia de las verificaciones.** Todos los modelos, fixtures, datos,
   referencias y oráculos de las verificaciones canónicas residen en el repositorio versionado. Las pruebas no dependen
   de directorios temporales, carpetas personales, rutas absolutas del equipo, ficheros conservados sólo en
   `artifacts/` ni otros worktrees. La ausencia de un fixture obligatorio no se convierte en una omisión aceptable. El
   autor pide aplicarla al modelo del cono, auditar focalmente las demás verificaciones de `FINAL`, corregir
   autónomamente las dependencias equivalentes cuyos datos estén disponibles, incorporar la regla a `AGENTS.md` y a los
   contratos de verificación, y evaluar una comprobación preventiva focal.

### 22.2 Identidades

| Elemento | Valor |
|---|---|
| Modelo anterior (histórico) | `InterCilConoObliqueFinal.cedg`, SHA-256 `de9d494e2c4883521494dfb4ce8827e2e629e2a2b77972fd5721b41c92c097e8`; nunca versionado y ya no disponible. Su identidad y sus resultados siguen como constan en los registros de 1.2.0 |
| Modelo adoptado | `InterCilConoObliqueFinal.cedg`, 72 360 bytes, SHA-256 `5e057a71956f37443cadb202917bcb0ac33a999f107d57663776bf726b732104`, fecha del fichero 2026-11-20 |
| Copia versionada | `models/regression/maintenance-120-cone-interaction/original/InterCilConoObliqueFinal.cedg`, con `manifest.yml` y `expected-results.yml`; el original de `C:\Temp` no se ha modificado (SHA-256 y fecha comprobados antes y después de copiar) |
| Candidato correctivo `T2` | `b1cdd454b44da1214c3e0b370e15b5e5c859fa4e` (árbol `bbc8b3c8f72ec098cade260d556f58601682e4df`), hijo de `D` = `90e98d29` |

### 22.3 Adaptación focal de `Maintenance120ConeInteractionDesktopTest`

**Contenido del modelo adoptado** (113 comandos; 8 Locus V2: `o`, `v`, `w`, `a_1`, `e_1`, `o_1`, `e_2`, `s_2`). Las
curvas y la cadena métrica que exigen las cinco pruebas existen: `e_1 = LocusV2(J_1, E_1)` es simple (su generador no
lee ninguna longitud); `e_2 = LocusV2(R_1, E_1)` lee la longitud anidada `d_2 = Length(w_1)`,
`w_1 = LocusLength(o_1, N_1, K_1)`; `s_2 = LocusV2(V_1, E_1)` lee longitudes sobre `e_2`; `l_2 = Line(S_1, k)` y el
vértice `S_1` existen. Diferencias con el modelo anterior: no guarda ningún punto sobre `e_1` ni sobre `e_2` (`W_1` es
ahora el punto testigo de `t_2 = Intersect(s_2, l_2)` y no existe `D_2`), y guarda un punto semántico `Z_1` sobre `s_2`.

**Caracterización** (primera ejecución con el nuevo SHA y la ubicación versionada, sin otros cambios): 5 ejecutadas,
0 omitidas, 3 fallos.

| Prueba | Resultado | Causa |
|---|---|---|
| `doublyTracedCurveOffersTwoReadableBranchChoices` | pasa | — |
| `developmentMeetsItsStartingGeneratrixOnce` | pasa | — |
| `savedPointsDragFluidlyAndSurviveUndoRedoAndReopen` | falla | `W_1` no tiene padre semántico (es un punto testigo) y `D_2` no existe |
| `endOfTheVisibleCurveRefusesTheRequestWithAReadableNoticeAndTheGestureContinues` | falla | la misma causa para `W_1` |
| `clickOnTheDevelopmentOffersOnePositionAndThePointDrags` | falla en la línea 202: parámetro −0,0155 en lugar de 1 | la oferta y la etiqueta son correctas; la prueba tomaba el primer punto propio sobre `s_2`, que ahora es `Z_1` (parámetro guardado −0,0155), no el creado |

**Ajustes focales** (oráculos, tolerancias y aserciones sin cambios; producto sin cambios):

1. Preparación del escenario de las pruebas 1 y 3: un punto sobre `e_1` en el parámetro canónico −1 (lado negativo del
   pliegue, como el `W_1` anterior) y otro sobre `e_2` en el parámetro 1 se colocan por la ruta ordinaria de
   colocación (`GeoCeDGReferencePlacement`, la del útil Punto), y el documento se guarda y se reabre. Los puntos bajo
   prueba se leen así de un fichero guardado, que es la propiedad evaluada: puntos guardados sobre un lugar simple y
   sobre un lugar cuyo generador lee una longitud anidada.
2. Referencia del punto creado en la prueba 2: se identifica entre los puntos que no existían antes del clic, y se
   exige que sea exactamente uno.
3. Ubicación y presencia del modelo: por omisión, la copia versionada resuelta desde la raíz del repositorio; la
   propiedad `geocedg.maintenance120.cone.fixture` puede nombrar otra copia, que pasa la misma comprobación SHA-256;
   un fichero ausente o distinto hace fallar la prueba (antes se omitía).

**Resultado focal:** 5 ejecutadas, 0 omitidas, 0 fallos (dos ejecuciones). Mediciones informativas: arrastre sobre
`e_1` 5,9–6,1 ms de media y 9,9–13,1 ms de peor evento; sobre `e_2` 3,0–3,1 ms y 4,6–5,4 ms; creación sobre `s_2` en
238–264 ms con 16 873 fallos semánticos; arrastre sobre `s_2` 10,1–11,5 ms y 30,2–33,6 ms.

### 22.4 Auditoría focal de las entradas de `FINAL`

Revisión estática y acotada de las pruebas GeoCeDG (`source/**/src/test/**/org/geocedg/**`, 598 fuentes), del
registro de verificación (argv y rutas de impacto de sus 295 nodos), del inventario JUnit (selecciones y lista de no
aplicables) y de los scripts de verificación vigentes (`tools/agent/checks`, módulos, pruebas `INFRA_UNIT`).

| Dependencia | Clase | Tratamiento |
|---|---|---|
| `Maintenance120ConeInteractionDesktopTest` → `C:\Temp\InterCilConoObliqueFinal.cedg` | entrada real (omitía 5 identidades) | modelo adoptado versionado (§22.3) |
| `GeoCeDG120ConeCertificationTest` (2 pruebas) y `GeoCeDG120ConePlacementLifecycleTest` (2) → `C:\Temp\InterCilConoOblique_2.cedg` | entrada real de aceptación (fallaban sin el fichero) | original disponible con la identidad fijada `4cde946e…` (70 241 bytes; idéntico a la copia archivada en `artifacts/agent/geocedg-1.2.0/`); versionado en `models/regression/geocedg-120-cone/` con manifiesto; ubicación por omisión desde la raíz del repositorio, misma propiedad y mismo SHA |
| Diagnóstico `junit.desktop.revision3-diagnostic` → `artifacts/smoke-test-g9u1/Revision3.cedg` | entrada real de un nodo de `FINAL`, sólo en `artifacts/` del checkout principal (DIAG-124-10) | original disponible con la identidad fijada `35195549…` (14 110 bytes); versionado en `models/regression/g9u1-author-smoke-revision3/` con manifiesto; constante de la prueba y rutas de impacto de los dos nodos actualizadas; contrato diagnóstico sin cambios |
| Variables de entorno `GEOCEDG_*_OUT`, `*_REPORT`, `*_PDF_DIR`, `GEOCEDG_E1X1_PROBE_DIR` y la propiedad `geocedg.120.view.evidenceDir` | destinos de resultados | sin cambio |
| `GEOCEDG_G6A_RUN_SCIENTIFIC_BENCHMARK` | medición opcional, desactivada por omisión | sin cambio |
| Literales `C:\work\…`, `C:\m\model.ggb`, `C:\Users\a\…` y similares | valores de argumentos o nombres de documento, nunca leídos | sin cambio |
| `EuclidianConstantsTest.allModesShouldHaveHelpPage` → `../../../../manual` | recurso upstream ajeno a GeoCeDG, ya declarado no aplicable en `final.shared` | sin cambio |
| `.gradle` y `.jdks` del perfil de usuario | requisitos de toolchain (`WORKSTATION`) | sin cambio |
| Rutas `artifacts/…` de las pruebas `INFRA_UNIT` | fixtures generadas en repositorios temporales o salidas del propio verificador | sin cambio |

No falta ningún dato de entrada imprescindible y no se ha identificado ninguna restricción de distribución: los tres
documentos son construcciones del autor, sin rutas, nombres de usuario ni direcciones en sus entradas, del mismo tipo
que los modelos del autor ya versionados (`pre-g9b-cu`, `post-r1-locus-on-intersection`); sus manifiestos registran la
licencia como pendiente de la aprobación general del repositorio, como en esos precedentes. Fuera de `FINAL`, los
verificadores históricos de fase cerrados (por ejemplo el de G9U1) conservan su registro de entradas locales como
evidencia histórica; no se han modificado.

### 22.5 Formalización y comprobación preventiva

- `AGENTS.md` §14: la regla, breve, con remisión al contrato operativo.
- `geocedg/specs/operations/verification-levels.md`, subsección «Self-contained verification inputs»: fixtures como
  entradas versionadas, integridad y procedencia comprobables, independencia de la ubicación del checkout, fallo ante
  una entrada ausente, limpieza de temporales o de `artifacts/` sin efecto, excepciones legítimas y aplicación a las
  pruebas nuevas.
- Comprobación preventiva `static.verification-input-locality` (`SAFETY`; `STATIC`, `INTEGRATION`, `FINAL`) y su hoja
  `INFRA_UNIT` `infra.verification-input-locality`. Evaluación: un escaneo general de literales con forma de ruta no es
  fiable (unos 20 falsos positivos en el árbol actual: argumentos de lanzamiento, nombres de documento, escapes de
  expresiones regulares). Se adoptó una regla estrecha que cubre exactamente los patrones de las tres incidencias:
  literales que empiezan por `artifacts/` en pruebas GeoCeDG, valores por omisión de `System.getProperty` con rutas del
  equipo, temporales, personales o de `artifacts/`, y rutas externas en el registro. Validación: sobre el árbol de `D`
  detecta exactamente los 7 hallazgos reales (1 literal, 4 valores por omisión, 2 rutas del registro) y ninguno sobre
  `T2`; 3–6 s; la batería focal tiene 9 casos y 19 aserciones (valores y comentarios no son entradas, fuentes upstream
  fuera de alcance, registro ausente y fuente no decodificable como evidencia no fiable). No prueba que toda entrada
  esté versionada: la revisión conforme a la subsección sigue siendo necesaria.

### 22.6 Verificaciones de `T2` y segunda campaña `FINAL`

| Perfil | Resultado | Ejecución |
|---|---|---|
| `STATIC` | ACCEPTED / COMPLETE (1 diagnóstico permanente de gobernanza); incluye `static.verification-input-locality` | `verification-7e41170f…` |
| `INFRA_UNIT` | ACCEPTED / COMPLETE, 24 hojas (incluida `infra.verification-input-locality`) | `verification-097f486b…` |
| `WORKSTATION` | ACCEPTED / COMPLETE | `verification-9e447bbc…` |
| `FINAL -PlanOnly` | COMPLETE, 72 nodos, plan `a59e4927…` | — |

**Segunda campaña `FINAL`, autorizada el 2026-12-03, sobre `T2` = `b1cdd454b44da1214c3e0b370e15b5e5c859fa4e` (árbol
`bbc8b3c8…`): `ACCEPTED` / `COMPLETE`, con recibo.** Ejecución `verification-0b5c3418747542138314c863a8951399`,
4297 s, plan `a59e49279fe3a74359c42fa031a106afe077afdc31b6c47ffb187848464c9097` de 72 nodos.

- 45/45 contratos de aceptación satisfechos (los 43 de la primera campaña y las dos hojas nuevas); ninguno violado, no
  fiable ni sin ejecutar.
- `final.shared`: 8362 pruebas, 0 fallos, 10 omitidas (todas en su lista de no aplicables). `final.desktop`: 2887
  pruebas, 0 fallos, 1 omitida (en su lista de no aplicables); la primera campaña tuvo 6 omitidas, 5 de ellas las de
  `Maintenance120ConeInteractionDesktopTest`, que ahora pasan. Selección G9U1 aislada: 5 de 5.
- Diagnósticos: `junit.desktop.revision3-diagnostic` **CLEAR** (DIAG-124-10 resuelto); gobernanza, el hallazgo
  permanente; consistencia histórica, `UNAVAILABLE`, como en ejecuciones anteriores; Checkstyle, documentación, estilo
  y espacios, limpios. `GeoCeDGDxfBatchRoutesWindowTest` (FIND-124-8) pasó.
- Recibo `verification-receipt.json`: `receipt_id` `22cec0dfabdc460d1fe69c82a959574b106408d64cca96d68dc1b0f488cebd74`,
  `accepted_report_hash` `441e0e67b2c63b702e2640331b46e925be1df8c50239b0160f606b1b936fcb11`, recalculado sobre la copia
  duradera con las funciones del verificador; SHA-256 del resultado `523e74b0…` y del recibo `d36914a7…`.
- La primera campaña sobre `T` (`verification-de7ace6f…`, `REJECTED_VERIFICATION_CORE / INCOMPLETE`) no se ha
  relabelado ni modificado; sigue registrada en §16 tal como resultó.

### 22.7 Paquetes NC reconstruidos desde `T2`

Un commit técnico nuevo cambia la procedencia incrustada (`repository.commit`), así que los paquetes de `T` ya no
corresponden al candidato. Se reconstruyeron con el mismo procedimiento (unidad sustituida, checkout limpio en `T2`) en
una carpeta nueva; los paquetes de `T` (§18) no se han tocado.

| Artefacto | Tamaño | SHA-256 |
|---|---|---|
| `GeoCeDG-1.2.4-windows-x64-nc.zip` | 106 626 260 | `b6d7bcdcb83f151aa2881ed75b6ab3fd1f2ae2034b6b037ccb74cc5971c58a48` |
| `packages/GeoCeDG-1.2.4-windows-x64-nc.msi` | 99 982 894 | `54c5535b85ff91853ccb26b1ebf764a519a4bf06540deb18846c442e59a3ae59` |
| `packages/GeoCeDG-1.2.4-windows-x64-nc.exe` | 100 556 288 | `c7c9919562eb6f15b9f42fb0b84d64d9088854e02158a300c3e9861a31be0956` |
| `geocedg-windows.cdx.json` | 161 462 | `0949f8a4c7234c66d7224124a9360d3cbff9bd459ed3cb29f9264fa261d81348` |
| `build-manifest.json` | 6 943 | `488d7ff3366a8c8c2c92cf0461dc1d593eaaecdfe7c607b2b8dedde52146ecc8` |
| `resolved-runtime-components.json` | 51 525 | `66cddeb1136478ff810cabd17e6587d24c321e33009cc16ae5763f22772db170` |
| `app-image.SHA256SUMS.txt` | 46 123 | `39864672bbe40b935fa76b0f4af857baaa7c9f8545c652c29fd2c9553bc03223` |

Ubicación: `artifacts/packaging/windows-1.2.4-nc-candidate-r1/` del checkout principal (copia comprobada con
`SHA256SUMS.txt`, 7 de 7).

| Comprobación | Resultado |
|---|---|
| Construcción | 150 s, `PACKAGING TECHNICAL BUILD = PASS`; `HEAD` y estado del worktree sin cambios |
| `PACKAGING` | **ACCEPTED / COMPLETE** con `-VerifyPackagingArtifacts` sobre la carpeta de `T2` (`verification-300ed426…`; 45 subcontratos del producto satisfechos, `require_artifacts = true`). Una ejecución previa sin ese conmutador comprobó la raíz por omisión y no es evidencia de estos paquetes; se conserva anotada |
| Correspondencia | `build-manifest.json`: `source_revision` = `T2`, versión 1.2.4, fecha 2026-12-02, perfil NC; procedencia incrustada `repository.commit` = `T2`, `CLEAN` (smoke); «Acerca de»: compilación `b1cdd454b44d (clean)` |
| ZIP, SBOM, avisos, licencias | 433 ficheros iguales a la app-image; CycloneDX 1.5, 117 componentes; marca NC sin aviso interno; `NO_MATERIAL_LICENSING_DELTA` (2 informativos), 56 componentes como 1.2.3 |
| Diferencia con los paquetes de `T` | 3 de 433 ficheros: `app/desktop.jar` y `app/geocedg-distribution.json` (procedencia del commit) y `runtime/lib/modules`. En este último sólo difieren 71 bytes, dentro de las clases que genera jlink `SystemModules$all` y `SystemModules$default`: mismas entradas, tamaños y desplazamientos de la imagen, y el mismo multiconjunto de instrucciones tras normalizar desplazamientos, índices del pool y variables locales; es orden no determinista de jlink, sin efecto funcional (OBS-124-11) |
| D-PKG-VERIFY nivel 1 | iguales a §17: 642 objetos 2,2 s; 13 442 objetos 15,46–15,48 s; dañado `INVALID`; Cancel `CANCELLED` en 1,0 s; `OUT_OF_MEMORY` salida 87; `ABNORMAL_EXIT`; `LAUNCH_FAILED`; ruta del producto con Cancel y segundo intento `COMPLETED` (13 442 → 14 082 objetos) |
| D-PKG-VERIFY nivel 2 (sonda O1-B `656e0d02…`) | 2,45–2,46 s; 5,21–5,32 s; 20,3–20,7 s; Cancel 1,05–1,07 s sin supervivientes (§17: 2,43–2,45; 5,30–5,40; 19,9–20,2 s) |
| Smoke empaquetado | copia externa 433/433, imagen intacta; DT-2 C1, X3 y G con los mismos `dataDigest`; lotes `APPROXIMATED`, `CONVERTED`, 3 × `CONVERTED`; guardado; reapertura con 14 274 objetos y 1425 referencias, recarga en proceso igual a lo guardado; sin supervivientes ni volcados |
| Instalación y actualización desde 1.2.3 (Windows Sandbox, sin red) | MSI 1.2.3 → documento creado con 1.2.3 → MSI 1.2.4 (una sola entrada) → reapertura por la asociación `.cedg` → desinstalación limpia; EXE 1.2.3 → EXE 1.2.4 (una sola entrada) → reapertura → desinstalación limpia; árbol instalado igual a la app-image salvo `app/.jpackage.xml` → `app/.package` |
| Bundles | los candidatos v2 de §11–§13 se generaron y verificaron sobre `T` como validación de la política (D-C1, D-C4, D-C8) y no se regeneran: `T2` no toca el catálogo ni el generador. Sobre `T2`, la estimación con la propia selección y representación del generador queda dentro de los presupuestos (`source` ~4,54 M incorporados de 5 M y 1832 entradas; `knowledge` ~4,92 M de 6 M; `frontend-dxf` ~1,96 M; `locus-v2` ~2,23 M), sin errores de selección. Los bundles definitivos se generan después de la publicación sobre el baseline publicado |

Evidencia: `artifacts/agent/geocedg-1.2.4-r1/` del checkout principal (`SHA256SUMS`
`c99602ccc3e3b88c51a6d2c0c080636d238c19ee586c34a494c488649161ddae`, 1566 ficheros).

### 22.8 Estado

`GEOCEDG 1.2.4 — RELEASE CANDIDATE STAGED AND VERIFIED — PENDING AUTHOR APPROVAL AND PUBLICATION AUTHORIZATION`.

Verificación técnica, no aprobación del autor (`selfApproved=false`). El candidato técnico es `T2` =
`b1cdd454b44da1214c3e0b370e15b5e5c859fa4e`; el destino de la futura etiqueta pasa a ser `v1.2.4` → `T2`, y los
paquetes que se publicarían son los de §22.7. No se ha publicado nada: sin push, etiqueta, avance de `main`, GitHub
Release ni bundles definitivos; `geocedg_book` sin cambios; GeoCeDG 1.2.3, sus paquetes, etiquetas y evidencias
intactos. G9B sigue `DESIGNED — NOT AUTHORIZED`.

## Anexo A. Notas de release propuestas (EN/ES)

### GeoCeDG 1.2.4

GeoCeDG 1.2.4 is available for Windows x64 under **PROFILE NC (Non-Commercial)**. Its version date is 2026-12-02.

It is a corrective maintenance release of GeoCeDG 1.2.3.

#### New in 1.2.4

- **More closed DXF splines are accepted.** A `SPLINE` that sets the DXF "periodic" flag (bit 2 of group 70) is now imported when its data describe a closed clamped curve: the first and last knots are repeated as the degree requires, and the first and last control points are identical, coordinate by coordinate. This covers closed splines saved again by AutoCAD, such as the combinations `70 = 15` (rational) and `70 = 11` (polynomial), and closed splines that AutoCAD writes in clamped form. The data are kept exactly as they are in the file, and the reference behaves like any other closed reference: management, conversion, approximation, batch import and DXF export.
- **Locus V2 intersections and isolated evaluation failures.** When a Locus V2 cannot be evaluated at one isolated sample inside a part whose existence is certified, the intersection now continues with a nearby valid sample of the same interval instead of stopping there. Roots that 1.2.3 could miss in that situation, for example next to the seam of a closed locus, are found. The result says so with the diagnostic *sample recovered*; this changes neither the certification rules nor any tolerance.

#### Compatibility

- Documents created with GeoCeDG 1.2.3 open in 1.2.4 without conversion, and documents saved by 1.2.4 keep the 1.2.3 format.
- A DXF file that 1.2.3 refused because of the periodic flag can now give references. A document with such references opens in 1.2.3 as well, because the stored reference format does not change.
- The DXF export of a reference writes its own flags (9, or 13 when rational), so an exported reference never carries the periodic flag.
- An intersection result can now contain a root that 1.2.3 omitted.
- The MSI and EXE installers both upgrade an existing 1.2.3 installation, leaving a single installed version; both upgrades were tested in an isolated Windows Sandbox, where a document created with 1.2.3 was then reopened in 1.2.4 through the file association.

#### Known limitations

- DXF splines that set the periodic flag but whose knots are not clamped, or whose first and last control points are not exactly identical, are still rejected as periodic and not supported. Closure is never inferred from nearly equal points.
- Approximation does not keep rational weights: the result is a polynomial B-spline within the declared tolerance. It is not native NURBS.
- Only 2D `SPLINE` entities are imported. Other DXF entities are not imported, and approximations are not updated if the reference changes.
- References are read-only and cannot be selected, snapped to or used by tools.
- A user tool or document macro named `BSpline`, in any combination of upper and lower case, hides the native `BSpline` command (name resolution inherited from GeoGebra).
- The batch import admits a batch only when the estimated memory is clearly available, and its duration estimate was calibrated on one workstation. Its final phase cannot be cancelled; use Undo after it ends. A batch is refused while the Construction Protocol is playing.
- In documents with a very long Construction Protocol (about 13,600 rows), adding, renaming or deleting an object takes about 4 s.
- Some texts of the extended DXF dialog are shown in English.
- Opening certain documents directly from the file explorer can update some presentation attributes of hidden auxiliary objects, without affecting geometry, values or dependencies.
- The limitations of 1.2.2 on conditioned Locus V2 use remain.

#### Windows downloads

The following packages are available for Windows x64 under PROFILE NC: a portable ZIP, an MSI installer and an EXE installer. The release also includes integrity checksums (`SHA256SUMS.txt`, `app-image.SHA256SUMS.txt`), the build manifest, a software bill of materials (SBOM, `geocedg-windows.cdx.json`), the resolved runtime component inventory and the applicable distribution notice.

#### Licensing and distribution

GeoCeDG 1.2.4 is distributed for **non-commercial use**, including education, academic study and research, subject to the applicable component licenses and notices. The distributed application contains components governed by different licenses; the complete binary distribution must not be interpreted as being licensed exclusively under EUPL-1.2. Please consult the [GeoCeDG PROFILE NC licensing information](https://github.com/mpradovelasco/GeoCeDG/blob/v1.2.4/docs/licensing/geocedg_profile_nc.md) and the legal notices included with the distribution. Commercial distribution is not authorized.

GeoCeDG is an independent project based on GeoGebra. It is not an official GeoGebra product and is not endorsed by GeoGebra GmbH.

---

### GeoCeDG 1.2.4 (español)

GeoCeDG 1.2.4 está disponible para Windows x64 bajo **PROFILE NC (no comercial)**. Su fecha de versión es 2026-12-02.

Es una versión de mantenimiento correctivo de GeoCeDG 1.2.3.

#### Novedades de 1.2.4

- **Se admiten más splines DXF cerradas.** Una entidad `SPLINE` que activa el indicador DXF «periódica» (bit 2 del grupo 70) se importa ahora cuando sus datos describen una curva cerrada anclada: los primeros y los últimos nudos se repiten como exige el grado, y el primer y el último punto de control son idénticos, coordenada a coordenada. Esto incluye las splines cerradas que AutoCAD vuelve a guardar, como las combinaciones `70 = 15` (racional) y `70 = 11` (polinómica), y las splines cerradas que AutoCAD escribe en forma anclada. Los datos se conservan exactamente como figuran en el archivo, y la referencia se comporta como cualquier otra referencia cerrada: gestión, conversión, aproximación, importación por lotes y exportación DXF.
- **Intersecciones de Locus V2 y fallos aislados de evaluación.** Cuando un Locus V2 no puede evaluarse en una muestra aislada dentro de una parte cuya existencia está certificada, la intersección continúa ahora con una muestra válida cercana del mismo intervalo, en lugar de detenerse ahí. Se encuentran raíces que 1.2.3 podía omitir en esa situación, por ejemplo junto a la costura de un lugar cerrado. El resultado lo indica con el diagnóstico *muestra recuperada*; no cambian las reglas de certificación ni ninguna tolerancia.

#### Compatibilidad

- Los documentos creados con GeoCeDG 1.2.3 se abren en 1.2.4 sin conversión, y los documentos que guarda 1.2.4 mantienen el formato de 1.2.3.
- Un archivo DXF que 1.2.3 rechazaba por el indicador periódico puede dar ahora referencias. Un documento con esas referencias también se abre en 1.2.3, porque el formato guardado de las referencias no cambia.
- La exportación DXF de una referencia escribe sus propios indicadores (9, o 13 si es racional), de modo que una referencia exportada nunca lleva el indicador periódico.
- Un resultado de intersección puede contener ahora una raíz que 1.2.3 omitía.
- Los instaladores MSI y EXE actualizan una instalación existente de 1.2.3 y dejan una única versión instalada; ambas actualizaciones se ensayaron en un Windows Sandbox aislado, donde un documento creado con 1.2.3 se reabrió después en 1.2.4 mediante la asociación de archivos.

#### Limitaciones conocidas

- Las splines DXF que activan el indicador periódico pero cuyos nudos no están anclados, o cuyo primer y último punto de control no son exactamente idénticos, se siguen rechazando como periódicas no admitidas. El cierre nunca se deduce de puntos casi iguales.
- La aproximación no conserva los pesos racionales: el resultado es una B-spline polinómica dentro de la tolerancia declarada. No es NURBS nativa.
- Solo se importan entidades `SPLINE` 2D. Las demás entidades DXF no se importan, y las aproximaciones no se actualizan si cambia la referencia.
- Las referencias son de solo lectura: no se pueden seleccionar, no admiten atracción y las herramientas no las usan.
- Una herramienta de usuario o una macro de documento llamada `BSpline`, con cualquier combinación de mayúsculas y minúsculas, oculta el comando nativo `BSpline` (resolución de nombres heredada de GeoGebra).
- La importación por lotes solo admite un lote cuando la memoria estimada está claramente disponible, y su estimación de duración se calibró en un único equipo. Su fase final no se puede cancelar; use Deshacer cuando termine. Un lote se rechaza mientras se reproduce el Protocolo de construcción.
- En documentos con un Protocolo de construcción muy largo (unas 13 600 filas), añadir, renombrar o borrar un objeto tarda unos 4 s.
- Algunos textos del diálogo DXF ampliado se muestran en inglés.
- Al abrir determinados documentos directamente desde el explorador de archivos, pueden actualizarse algunos atributos de presentación de objetos auxiliares ocultos, sin afectar a la geometría, los valores ni las dependencias.
- Se mantienen las limitaciones de 1.2.2 sobre el uso condicionado de Locus V2.

#### Descargas para Windows

Para Windows x64 bajo PROFILE NC están disponibles un ZIP portable, un instalador MSI y un instalador EXE. La publicación incluye además sumas de comprobación de integridad (`SHA256SUMS.txt`, `app-image.SHA256SUMS.txt`), el manifiesto de compilación, una lista de materiales de software (SBOM, `geocedg-windows.cdx.json`), el inventario de componentes de ejecución resueltos y el aviso de distribución aplicable.

#### Licencias y distribución

GeoCeDG 1.2.4 se distribuye para **uso no comercial**, incluidos la enseñanza, el estudio académico y la investigación, con sujeción a las licencias y avisos de sus componentes. La aplicación distribuida contiene componentes regidos por licencias distintas; la distribución binaria completa no debe interpretarse como licenciada exclusivamente bajo EUPL-1.2. Consulte la [información de licencias de GeoCeDG PROFILE NC](https://github.com/mpradovelasco/GeoCeDG/blob/v1.2.4/docs/licensing/geocedg_profile_nc.md) y los avisos legales incluidos en la distribución. La distribución comercial no está autorizada.

GeoCeDG es un proyecto independiente basado en GeoGebra. No es un producto oficial de GeoGebra ni está respaldado por GeoGebra GmbH.

## Anexo B. Índice de evidencias (checkout principal, sin versionar)

| Ruta bajo `artifacts/` | Contenido |
|---|---|
| `agent/geocedg-1.2.4-s2/author-resolution-2026-12-02.md` | transcripción de la resolución |
| `agent/geocedg-1.2.4-s2/a-dt2/probe/` | sonda de compatibilidad V-8, V-9 y V-11 |
| `agent/geocedg-1.2.4-s2/b-dcu2/survey/` | sondeo CU (D-B5) |
| `agent/geocedg-1.2.4-s2/c2/` | pruebas de bundles, sondas de frontera, `STATIC` e `INFRA_UNIT` de C2, revisión D-C5/D-C3 |
| `agent/geocedg-1.2.4-s2/integration-focused/` | pruebas focales sobre el candidato integrado |
| `agent/geocedg-1.2.4-s2/inventory/` | evidencias de los productores (incluida la primera ejecución fallida de `final.desktop`) |
| `agent/geocedg-1.2.4-s2/final-desktop-diagnosis/` | diagnóstico de esa ejecución |
| `agent/geocedg-1.2.4-s2/verification-t-61aff08c/` | `STATIC`, `INFRA_UNIT`, `WORKSTATION`, `FINAL -PlanOnly`, `FINAL` y `PACKAGING` sobre `T` |
| `packaging/windows-1.2.4-nc-candidate/` | paquetes NC candidatos |
| `agent/geocedg-1.2.4-s2/build/`, `package-checks/`, `packaged-smoke/`, `o1b-probe/`, `sandbox/` | construcción, comprobaciones, D-PKG-VERIFY, smoke e instalación |
| `knowledge/geocedg-1.2.4-candidate-61aff08c/` | bundles candidatos v2 |
| `agent/geocedg-1.2.4-s2/bundles/` | registros de generación y verificación de los bundles |
| `agent/geocedg-1.2.4-s2/author-smoke/` | fixtures DT-2 para el smoke del autor, instrucciones RA-1 y borrador de notas |
| `agent/geocedg-1.2.4-r1/` | corrección R1 (`SHA256SUMS` `c99602cc…`): pruebas focales, comprobación de localidad, `STATIC`, `INFRA_UNIT`, `WORKSTATION`, `FINAL -PlanOnly`, `FINAL` y `PACKAGING` sobre `T2`, construcción, comprobaciones de paquetes, smoke empaquetado, O1-B, Windows Sandbox, diferencia jlink y estimación de bundles |
| `packaging/windows-1.2.4-nc-candidate-r1/` | paquetes NC candidatos reconstruidos desde `T2` |