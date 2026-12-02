# GeoCeDG 1.2.3 — Registro de consolidación de release (R1)

```text
GEOCEDG-1.2.3-R1 — RELEASE CONSOLIDATION RECORD
selfApproved = false      (este registro no aprueba nada; aprobación y publicación son del autor)
version      = 1.2.3 candidata; fecha de versión PROVISIONAL 2026-12-01, pendiente de designación autoral
FINAL        = NOT EXECUTED, NOT AUTHORIZED
publicación  = NO AUTORIZADA (reservada al autor, después de R4 y R5)
G9B          = DESIGNED — NOT AUTHORIZED
```

> **Actualización R4 (2026-12-02).** La fecha provisional `2026-12-01` es la fecha de versión
> designada por el autor. D-P0-2 (b), D-P0-2 (c), D-P0-3, D-P0-4 y D-P0-9 (a, b) están decididas por
> el autor, y el candidato `T` está aprobado
> ([registro de aprobación](geocedg_1_2_3_author_approval_record.md) §5). La publicación sigue sin
> autorizar. El bloque anterior y §3 conservan el estado de R1.

| Campo | Valor |
|---|---|
| Carácter | Registro aditivo de la etapa R1 de 1.2.3. Inscribe la instrucción del autor, la disposición de las decisiones D-P0-2…9 que esa instrucción resuelve o deja reservadas, la reparación D-INFRA, los metadatos de versión y las correcciones documentales. Los resultados de verificación del candidato se inscriben en el registro del candidato (descendiente documental), no aquí |
| Encargo | «GeoCeDG 1.2.3 — R1 → R2 → R3. Consolidación de release, packaging NC y prepublicación local», 2026-12-01, texto literal en el [anexo A](#anexo-a--instrucción-del-autor-texto-literal) |
| Línea | rama `release/geocedg-1.2.3`, worktree `GeoCeDG-wt-1-2-3`, creada desde la cabeza de P0 `9daf427b277ff0a6bedf87a5aae72faa9e3b2a7d` (árbol `77377f808f92a71324f6bd2ddeead1271ecae08b`). La línea P0 (`release/geocedg-1.2.3-p0`) se conserva sin cambios |
| Autoridades | [registro de estado P0](geocedg_1_2_3_consolidated_status_record.md), [plan operativo P0](geocedg_1_2_3_release_operations_plan.md), [contrato de empaquetado](../../geocedg/specs/packaging/windows-packaging.md), [niveles de verificación](../../geocedg/specs/operations/verification-levels.md), `AGENTS.md` §7, §8.1 y §14 |

## 1. Identidades iniciales comprobadas (2026-12-01)

| Identidad | Valor |
|---|---|
| `main` remoto (`git ls-remote`), `origin/main` y `main` local | `b834585fef608dcea9273eb2dd82571505656069`, árbol `6686c5db8c2c5ebcafd6defc99383f67bf844ac7`; versión configurada `1.2.2` |
| Etiqueta `v1.2.2` | objeto `7a8e12b8fb6ea2aa2641597ed5918dd90da99edd` (sin cambios; no existe `v1.2.3` local ni remota) |
| Línea P0 | `400758cf` (árbol `181bf71d`) → `125cfdfa` (árbol `261aa605`) → `ebd6a29e` (árbol `78835f0c`, D-P0-1) → `9daf427b` (árbol `77377f80`, correcciones de la revisión de D-P0-1); `main` es antecesor; worktree limpio |
| `STATIC` de la cabeza de P0 | `verification-a0ba64e6b1074d409aa594b1ca774fbc`, `ACCEPTED / COMPLETE`, sólo los diagnósticos permanentes |
| Diferencia P0 frente a `main` | sólo documentos: plan A–E, informes de la puerta A, registro de estado, plan operativo, roadmap y una fila de la matriz de DXF-BATCH; ningún código, prueba, guía, especificación ni contrato |

`125cfdfa` no es la última cabeza de P0: la decisión D-P0-1 está en `ebd6a29e` y la cabeza vigente es
`9daf427b`. P0 quedó en `READY FOR AUTHOR REVIEW`; la instrucción del anexo A autoriza ejecutar R1–R3
«conforme al P0 reconciliado y a D-P0-1», y este registro no atribuye a P0 ninguna aprobación
distinta de esa.

## 2. Secuencia vigente

El autor fija el orden `R1 → R2 → R3 → R4 → R5 → publicación de 1.2.3 en GitHub → transición al
libro` (anexo A, §7). Sustituye la numeración y el contenido de etapas del plan operativo P0, que se
conserva sin reescribir:

| Etapa vigente | Contenido | Correspondencia en el plan operativo P0 |
|---|---|---|
| R1 RELEASE CONSOLIDATION | reconciliación documental, D-INFRA, versión y metadatos, guías | R1 (registro de decisiones) + commits A y B de §3 |
| R2 PACKAGING AND PACKAGED VALIDATION | paquetes NC, `PACKAGING`, D-PKG-VERIFY, smoke empaquetado, instalación y actualización aisladas | R2 (§4, §5) |
| R3 LOCAL RELEASE STAGING | candidato congelado, expediente, notas, texto de etiqueta y procedimiento; sin publicación remota | parte preparatoria de R3 y R4 |
| R4 | roadmap, deudas, planes restantes y preparación futura de G9B | R5 §8.1 |
| R5 | auditoría y limpieza de ramas, worktrees, stashes y residuos | R5 §8.2–§8.3 |
| publicación | registro de aprobación autoral, `main`, etiqueta `v1.2.3`, GitHub Release, registro posterior | R3 (aprobación) y R4 (§7) |
| transición al libro | ficha del registro de estado §8 | R6 |

Así queda resuelta D-P0-8 (nombres de etapas): rigen los de esta tabla.

## 3. Disposición de las decisiones D-P0-2…D-P0-9

| Id | Disposición tras la instrucción del anexo A | Fuente en el anexo A |
|---|---|---|
| D-P0-2 (a) | reparación de D-INFRA **autorizada**; aplicada en el commit de versión (§4) | §4 R1.2 |
| D-P0-2 (b) | **no decidida**: el texto `redistribution_status` de los cinco iconos («… technical candidate pending author review») no se cambia. Revisión de R1.2: obras propias de GeoCeDG, sin píxeles heredados, con los hashes del manifiesto iguales a los ficheros; los dos iconos de R6-plus-E2 con el mismo texto ya se distribuyeron en los paquetes NC de `v1.2.0`, `v1.2.1` y `v1.2.2`. No se ha encontrado un problema de derechos ni de composición; el texto queda como decisión reservada al autor, no bloqueante | §4 R1.2 («revisar la procedencia y los avisos de redistribución») |
| D-P0-2 (c) | corrección del ejemplo de `windows-packaging.md` (línea 146) **aplicada** como una de las «correcciones documentales previstas por P0»; el ejemplo era rechazado por `verify.ps1` (la autoridad de código prevalece, `AGENTS.md` §2). Interpretación del coordinador, que el autor puede revocar | §4 R1.1 |
| D-P0-3 | fecha de versión **provisional `2026-12-01`** (§5), precedente de 1.2.2; adopción por el autor con la aprobación de la versión verificada (contrato, PM-3). Decisión reservada | §4 R1.3 |
| D-P0-4 | `FINAL` **no autorizado**; regla ordinaria `CORE + FOCUSED` | §4 R1.5, §8 |
| D-P0-5 | sin distribución `COMMERCIAL` ni expediente comercial; G9B `DESIGNED — NOT AUTHORIZED` | §5 R2.1, §8 |
| D-P0-6 | sólo `NC`; `INTERNAL` sólo si una comprobación técnica concreta lo exige; instalación y actualización en Windows Sandbox o máquina virtual aislada, nunca en la instalación del autor; si no hay entorno aislado, la comprobación queda pendiente | §5 R2.1, R2.4 |
| D-P0-7 | D-MEM-PHYS sigue como deuda de caracterización general; observación de fallos de memoria, bloqueos y procesos huérfanos en el smoke empaquetado; ninguna campaña nueva salvo defecto material demostrado | §5 R2.5 |
| D-P0-8 | resuelta por la secuencia del §2 | §7 |
| D-P0-9 (a) | se decide con el resultado de D-PKG-VERIFY de R2 a la vista; reservada | §5 R2.3 |
| D-P0-9 (b) | **no decidida**: las condiciones de reapertura de D-PARTIAL, D-FOCAL, D-N6 y D-TOKEN siguen siendo propuestas del coordinador (registro de estado §6.2) | — |

D-P0-1 sigue como la decidió el autor (registro de estado, anexo B; aplicada en §6.2). Las deudas,
sus clases y sus condiciones no cambian; ninguna se promueve a `PASS`.

## 4. D-INFRA: comprobación y reparación

Comprobaciones previas a modificar el pin (función canónica `Get-VerificationCanonicalTextSha256` de
`tools/agent/verification-io.psm1`):

| Comprobación | Resultado |
|---|---|
| Bytes reales de `geocedg/resources/assets-manifest.yml` en `9daf427b` (= `b834585f`) | `9dd0a986978f6f0d193dca5ebcc0550ee9de9539f1442edd53686fab41d04c9a` |
| Pin vigente en `verification-static-contracts.json` | `5790ba1cb31ea5d9b5c3952f8bfbb96c8c3338460f795eebbc6ddcc7e27cace5` |
| Mismo cálculo sobre el manifiesto anterior a `f99a99785f` (U2-R1) | `5790ba1c…`: el pin es exactamente el del manifiesto anterior a U2-R1 |
| Cambios del manifiesto desde el commit del pin (`e2be710c43`) | sólo `f99a99785f` (2026-11-24, U2-R1): +36 líneas, tres entradas de iconos SVG propios (`mode_geocedg_locuslength_total.svg`, `…_partial.svg`, `mode_geocedg_splinev2_closed.svg`); los SVG no han cambiado después |
| Identidad de los activos inventariados | las 22 entradas con `canonical_lf_sha256` coinciden con sus ficheros |
| Procedencia y avisos | las tres entradas declaran obra propia de GeoCeDG, sin píxeles heredados, clase `geocedg-documentation-or-ordinary-art`, `trademark_role` `none`; el incremento U2-R1 fue aprobado por el autor el 2026-11-24 |

Conclusión: pin obsoleto, no cambio de activos no autorizado. Reparación canónica, en el mismo commit
que el cambio de versión (precedentes `e2be710c`, `902f8d4f`, `4d4418f4`, `ef22025a`,
`96da2b0c` + `ed35b4e8`): sha256 de la entrada del manifiesto y de `package.yml` en
`verification-static-contracts.json` y la identidad `static_contracts` de
`verification-registry.json`, recalculadas sobre el contenido final. No se modifica ningún activo,
el manifiesto ni ninguna regla del verificador.

## 5. Versión y metadatos

| Dato | Valor | Naturaleza |
|---|---|---|
| `application.version` | `1.2.3` | única autoridad de versión (`packaging/windows/package.yml`) |
| `application.version_date` | `2026-12-01` | **provisional**: fecha de la instrucción del autor que autoriza R1–R3. Según el contrato, la fecha de versión la designa el autor y se adopta con su aprobación de la versión verificada; no es la fecha del commit, del build, de la aprobación ni de la publicación. Precedente: `b2c5aad355` fijó `2026-11-22` como provisional y el autor la mantuvo al aprobar 1.2.2. Si el autor designa otra fecha, cambian `package.yml`, sus pines, cuatro pruebas y las guías, y los paquetes se reconstruyen y se vuelven a verificar |
| fecha de congelación del candidato | la del commit técnico `T` verificado | la inscribe el registro del candidato (R2/R3) |
| fecha efectiva de publicación | — | futura; la fija la publicación autorizada |

Ficheros del commit de versión (patrón de `4267cff35` y `b2c5aad355`): `package.yml` (sólo `version`
y `version_date`; sin tocar `upgrade_uuid`, esquema, perfiles, toolchain ni asociación); los pines de
§4; `GeoCeDGProfileTest`, `PreG9BP0PresentationThemeTest`, `PreG9BP1PublicSurfaceTest`,
`PreG9BR6PlusGProductMetadataTest`; líneas de versión vigente de las guías (índice 9; EN 4, 52–53,
89, 3273; ES 4, 52–53, 91, 3438). Las menciones históricas de 1.2.2 que describen lectores
anteriores no cambian (EN 1242–1243, 1440, 2455; ES 1309–1310, 1512, 2582). Los registros y
etiquetas de 1.2.0, 1.2.1 y 1.2.2 no se tocan.

## 6. Correcciones documentales

Commit de guías y documentación (sin cambio de versión), según el plan operativo P0 §3 y la revisión
de solo lectura de las guías hecha en R1:

| Fichero y lugar (líneas en `b834585f`) | Corrección | Origen |
|---|---|---|
| guías EN y ES §1.2 (46–47) | mención de las referencias DXF de solo lectura, con enlace a §11.12 | P0 |
| tabla 1.4, «Semantic curves» / «Curvas semánticas» (EN 67, ES 69) | `BSpline`, con enlace a §7.8 | P0 |
| tabla 1.4, «DXF exchange» / «Intercambio DXF» (EN 77, ES 79) | importación como referencias, gestor y modo por lotes, con enlace a §11.12 | P0 |
| §11.11 (EN 2363–2364, ES 2481–2482) y límites conocidos (EN 2934–2935, ES 3090–3091) | la importación lee referencias de solo lectura; las construcciones sólo las crean **Convertir en B-spline**, **Aproximar…** o el modo por lotes | P0 |
| tabla 16.1 (tras EN 3012 y 3032, ES 3173 y 3193) | filas de `BSpline(...)`, Importar referencia DXF…, Gestionar referencias DXF… y del modo por lotes | P0 |
| §11.12 (EN 2441, ES 2567) | «Undo y Redo nunca cambian las referencias» salvo el único paso de Deshacer de una importación por lotes ([`reference-store.md`](../../geocedg/specs/import/reference-store.md) §7.3; la propia guía lo dice en el punto del modo por lotes) | revisión R1 |
| §11.12 ES 2525 y 2636 | «asociación sin resolver» y «Convertir en B-spline», los textos del producto (`apps/geocedg/application-profile.yml`) | revisión R1 |
| §11.12 (EN 2483, ES 2613) | **Aproximar…** sólo se ofrece cuando la aproximación cabe en el límite de puntos; una referencia que no admite ninguna de las dos operaciones queda como está y sigue siendo exportable ([`dxf-spline-approximation.md`](../../geocedg/specs/import/dxf-spline-approximation.md) §4.1) | revisión R1 |
| §11.1 (EN 2250–2251, ES 2363–2364) | «no se produce ninguna» entidad `SPLINE` exacta: precisado «para las construcciones», porque las referencias sí se exportan como `SPLINE` ([`dxf-reference-export.md`](../../geocedg/specs/export/dxf-reference-export.md)) | revisión R1 |
| `README.md` 258 | ruta real `Archivo → Exportar geometría 2D como DXF…` (no existe un menú «GeoCeDG») | P0 |
| `docs/developer/geocedg_operations_manual.md` 567 y `geocedg/specs/packaging/windows-packaging.md` 146 | ejemplo `verify.ps1 -Profile PACKAGING -VerifyPackagingArtifacts` (sin el perfil, `verify.ps1` lo rechaza) | P0 (D-P0-2 c) |

No aplicado: la retirada opcional del párrafo de estado de la continuación correctora de 1.2.0 (EN
528–531, ES 546–550), porque `PreG9BP1PublicSurfaceTest` exige que las guías contengan «1.2.0» y
retirarlo obligaría a cambiar una prueba. Queda como deuda documental posterior a 1.2.3 el texto de
ayuda del producto `geocedg.action.ImportDxfReference.long_help` (`application-profile.yml`, línea
5005), que repite la afirmación absoluta sobre Deshacer y Rehacer: es una cadena de producto y 1.2.3
no cambia el producto.

No se reescriben capítulos, no se añaden encabezados (EN y ES conservan la misma numeración) y no se
amplía documentación científica.

## 7. Alcance cerrado de 1.2.3

1.2.3 contiene exactamente el producto de `main` `b834585f` (registro de estado §2) más los cambios de
§4–§6. No contiene NURBS semántica nativa, A-DXF1b, exportación DXF `SPLINE` de construcciones
(A3), entidades DXF distintas de `SPLINE` 2D, actualización dinámica de aproximaciones, G9B ni
ninguna distribución comercial. No hay cambio de geometría, DAG, identidad, persistencia, Locus V2,
semántica espacial, contratos aprobados, dependencias ni código Java de producto.

## 8. Verificación prevista del candidato técnico `T`

`CORE + FOCUSED` (niveles de verificación, «Three levels of use»), secuencial y sin `FINAL`:

| Perfil | Motivo |
|---|---|
| `STATIC` | contratos estáticos y documentación |
| `INFRA_UNIT` | cambia el catálogo de contratos estáticos; con D-INFRA reparada debe resultar `ACCEPTED` |
| `PHASE -Phase PRE-G9B-R6-PLUS-G` | pruebas de versión, metadatos y esquema de guías (`packaging.product` en modo estático) |
| `PHASE -Phase PRE-G9B-CU9` | pruebas de ejemplos, navegación, presentación y estructura de guías |
| `INTEGRATION` | CORE de la regla ordinaria, una vez |
| `PACKAGING -CheckToolchain -VerifyPackagingArtifacts` | tras construir los paquetes (R2) |

El código de producto no cambia: se reutiliza la evidencia de `ed35b4e8` y `b834585f` (registro de
estado §1). El manifiesto de activos no cambia, por lo que no aplican las selecciones de U2 ni de
R6-plus-E1-L. Los resultados se inscriben en el registro del candidato.

## Anexo A — Instrucción del autor, texto literal

Instrucción «GeoCeDG 1.2.3 — R1 → R2 → R3», 2026-12-01, tal como se recibió (pegada en la
conversación). SHA-256 del texto (UTF-8, LF, sin salto final):
`41363a178e9047aa83041f8db36c6e672fedfe02b87c65970975ae868bcf9080`.

```text
GeoCeDG 1.2.3 — R1 → R2 → R3
Consolidación de release, packaging NC y prepublicación local
1. Misión y autorización
Esta es una nueva sesión coordinadora del proyecto GeoCeDG.
AUTORIZO ejecutar secuencialmente R1, R2 y R3, con continuación automática entre etapas cuando las condiciones objetivas estén satisfechas.
La finalidad es preparar una release GeoCeDG 1.2.3 completa, construida, comprobada, documentada y congelada, sin publicarla todavía en GitHub.
Etapas:

* R1 — RELEASE CONSOLIDATION: reconciliación documental final, correcciones indispensables, versión y metadatos.
* R2 — PACKAGING AND PACKAGED VALIDATION: generación y comprobación de paquetes Windows x64, perfil NC.
* R3 — LOCAL RELEASE STAGING: expediente de aprobación, hashes, artefactos congelados y preparación íntegra de la futura publicación.

Si R2 es satisfactorio y no existe ninguna nueva decisión autoral material, ejecutar R3 automáticamente.
La autorización cubre construir y validar los artefactos, pero no comprende la publicación remota, la creación de una GitHub Release ni la aprobación autoral definitiva del release.
La publicación se realizará mediante otra instrucción, después de R4 y R5.
2. Reconstrucción del estado
Repositorio:
`https://github.com/mpradovelasco/GeoCeDG`
Último baseline publicado conocido:

* Commit `b834585fef608dcea9273eb2dd82571505656069`
* Tree `6686c5db8c2c5ebcafd6defc99383f67bf844ac7`

GeoCeDG continúa configurado como versión `1.2.2`; el objetivo es `1.2.3`.
El último candidato P0 comunicado:

* Rama `release/geocedg-1.2.3-p0`.
* Worktree `GeoCeDG-wt-1-2-3-p0`.
* Commit `125cfdfa8e12c97ca4ee2045fca5585092a51083`.
* STATIC aceptado.
* Contiene la reconciliación del plan A–E, registros y planificación de packaging.

Después de ese candidato, el autor ha enviado la decisión D-P0-1:
Aplazar el endurecimiento adicional de pruebas DXF-BATCH hasta después de publicar 1.2.3.
Recuperar su resultado y el commit exacto que haya registrado esa decisión.
No asumir que `125cfdfa` sigue siendo el último candidato.
Verificar todas las identidades de Git, revisar el diff respecto de `main` y comprobar el estado de aprobación de P0.
La presente instrucción autoriza la ejecución R1–R3 conforme al P0 reconciliado y a D-P0-1. Si existe una contradicción sustantiva no resuelta, detener la etapa afectada y presentarla al autor.
3. Principios obligatorios
GeoCeDG es una plataforma CeDG, no un CAD genérico.
No modificar geometría, DAG, identidad, persistencia, Locus V2, semántica espacial ni contratos aprobados salvo por un defecto material demostrado e identificado.
DXF-BATCH se considera cerrado y publicado. Su smoke autoral fue satisfactorio.
1.2.3 es una versión de estabilización y distribución, no una etapa de desarrollo de nuevas funcionalidades.
No incorporar G9B, NURBS nativa, A-DXF1b, A3 ni mejoras de funcionalidad aplazadas.
Conservar las deudas y limitaciones previamente aceptadas, sin promover casos parcialmente cubiertos a PASS.
4. R1 — Consolidación final de release
R1.1. Reconciliación documental
Usar el plan P0 y el `main` publicado como autoridades.
Comprobar:

* Estado de PRE-G9B-MAINT, INTEROP y DXF-BATCH.
* Contratos y ADR vigentes.
* Roadmap 1.2.3.
* Guías de usuario EN/ES.
* README y documentación operativa.
* Licencias y perfil NC.
* Deudas de release.
* Evidencia técnica reutilizable.

Aplicar las correcciones documentales previstas por P0, sin reescribir registros históricos.
El endurecimiento adicional de pruebas DXF-BATCH queda aplazado por D-P0-1. Actualizar los plazos documentales afectados y conservar las obligaciones originales.
R1.2. D-INFRA
Autorizo la reparación focal del pin obsoleto de:
`geocedg/resources/assets-manifest.yml`
La caracterización P0 atribuye la discrepancia a tres iconos introducidos previamente, sin actualizar la identidad normativa.
Antes de modificar el pin:

1. Verificar los bytes y contenidos reales del manifiesto.
2. Confirmar que las modificaciones de activos son las ya registradas.
3. Revisar la procedencia y los avisos de redistribución aplicables.
4. Distinguir un pin obsoleto de un cambio de activos no autorizado.

Si la única causa es la identidad obsoleta, actualizarla mediante el procedimiento canónico, incluyendo la identidad del catálogo cuando corresponda.
No modificar activos ni relajar reglas del verificador para conseguir un resultado satisfactorio.
Ejecutar la comprobación focal `infra.static-semantic` y las verificaciones que el clasificador real exija.
Si se descubre un problema de derechos o composición, detener la resolución de ese problema y elevarlo al autor.
R1.3. Versión y metadatos
Preparar el cambio de `application.version` a `1.2.3` y los metadatos de la nueva versión.
Distinguir:

* Fecha de congelación del candidato.
* Fecha indicada en los metadatos de versión.
* Fecha efectiva de publicación en GitHub.

No inventar una fecha autoral ya aprobada. Proponer y registrar la fecha del candidato siguiendo el precedente normativo; si el contrato exige una elección expresa del autor, elevar únicamente esa decisión y continuar el trabajo independiente.
No modificar los registros ni etiquetas de 1.2.0, 1.2.1 o 1.2.2.
R1.4. Guías y localización
Aplicar las correcciones focales EN/ES detectadas en P0.
No reescribir capítulos ni ampliar documentación científica no afectada.
Comprobar:

* Correspondencia entre menús y acciones reales.
* Importación DXF como referencias y construcciones.
* Estimación, progreso y cancelación.
* Undo/Redo y persistencia.
* Limitaciones de aproximación.
* Estado de las funcionalidades.
* Terminología y localización.

Mantener las guías coherentes con el comportamiento ya publicado.
R1.5. Verificación ágil
No repetir campañas extensas de DXF-BATCH.
Para la documentación ejecutar únicamente lo exigido por su clasificación real.
P0 identificó como selecciones focales relevantes, cuando los cambios las activen:

* `PRE-G9B-R6-PLUS-G`.
* `PRE-G9B-CU9`.

Comprobar sus identificadores y alcance actuales antes de ejecutarlas.
Para cambios de versión, activos y contratos estáticos, ejecutar los verificadores estrictamente necesarios.
Reutilizar resultados previos válidos sobre sus commits exactos.
No ejecutar `FINAL` sin nueva autorización.
Puerta R1 → R2
R1 queda completo cuando:

* El alcance de 1.2.3 está cerrado.
* La documentación es coherente.
* La versión y los metadatos candidatos están establecidos.
* D-INFRA está resuelta o cualquier bloqueo material se ha elevado al autor.
* El perfil NC conserva su autoridad legal.
* Las verificaciones exigidas han terminado satisfactoriamente.
* Existe un commit exacto y un worktree limpio.

Si se cumplen estas condiciones, AUTORIZO iniciar R2 automáticamente.
5. R2 — Packaging Windows NC
El objetivo es producir y verificar los artefactos finales candidatos de GeoCeDG 1.2.3.
Utilizar las herramientas existentes de `tools/release/` y los contratos vigentes. No crear un sistema de packaging paralelo.
R2.1. Perfil y composición
Construir para:

* Windows x64.
* `PROFILE NC`.
* Runtime Java y toolchain aprobados.

La configuración vigente utiliza Gradle con JDK 22, Desktop con JDK 25 y WiX 5.0.2. Verificar estos requisitos contra el contrato real.
Construir los artefactos NC aplicables:

* App-image auxiliar.
* ZIP.
* MSI.
* EXE.

No construir una distribución COMMERCIAL.
El perfil INTERNAL solo se utilizará si una comprobación técnica concreta lo requiere. No duplicar toda la campaña de packaging en INTERNAL y NC sin necesidad.
R2.2. Evidencia y reproducibilidad
Registrar:

* Commit y árbol exactos de origen.
* Identidad del perfil.
* Configuración de compilación.
* Versiones de herramientas.
* Manifest y SBOM.
* Avisos y licencias.
* SHA-256 de los artefactos.
* Contenido y consistencia de los paquetes.

Los binarios deben corresponder al commit técnico congelado.
No introducir modificaciones después de construirlos sin evaluar si obligan a regenerar los artefactos.
R2.3. D-PKG-VERIFY
Esta obligación no se aplaza.
Verificar en el `GeoCeDG.exe` empaquetado que el proceso auxiliar O1-B funciona correctamente.
Comprobar al menos:

1. Arranque desde el lanzador real.
2. Verificación nativa correcta del archivo de recuperación.
3. Respuesta válida del protocolo.
4. Cancelación durante la verificación.
5. Tratamiento seguro de fallo del proceso auxiliar y recursos insuficientes.
6. Terminación del árbol de procesos.
7. Ausencia de residuos nuevos inesperados.
8. Ausencia de alteraciones en el documento activo.
9. Coherencia con la composición empaquetada y sus opciones JVM.

Reutilizar la sonda O1-B existente, adaptada únicamente para el paquete 1.2.3.
No sustituir esta comprobación por la prueba desde Gradle.
R2.4. Smoke empaquetado
Ejecutar un smoke focal y representativo:

* Arranque de GeoCeDG.
* Apertura y guardado de `.cedg`.
* Asociación del formato.
* Instalación y desinstalación del paquete, en entorno seguro.
* Actualización desde 1.2.2.
* Importación DXF automática de un conjunto pequeño y uno moderado.
* Cancelación.
* Undo/Redo y reapertura.
* Proceso auxiliar O1-B.
* Textos y perfiles correctos.

Preferir Windows Sandbox o una máquina virtual aislada para instalar MSI/EXE y probar la actualización.
No instalar ni sobrescribir la versión de trabajo en la máquina principal.
Si no hay entorno aislado disponible, declarar pendiente esa comprobación en lugar de simular un PASS.
No repetir SMK-1 a SMK-9 íntegramente si el cambio no afecta a su funcionalidad y el smoke empaquetado aporta la evidencia nueva necesaria.
R2.5. Recursos y memoria
Mantener el modelo conservador de admisión ya aprobado.
D-MEM-PHYS continúa como deuda de caracterización general.
El smoke empaquetado debe comprobar que no aparecen fallos de memoria, bloqueos ni procesos auxiliares huérfanos en los escenarios ensayados.
No abrir una nueva campaña general de memoria física salvo defecto material demostrado.
R2.6. Verificaciones
Priorizar:

* Verificadores canónicos de packaging.
* Integridad de los paquetes.
* Comprobaciones legales y SBOM.
* Smoke sobre binarios reales.
* Verificaciones focales activadas por cambios de código o configuración.

No repetir FULL/FINAL ni la regresión general por mera prudencia.
No rebajar las comprobaciones del paquete para acelerar el cierre.
Puerta R2 → R3
R2 se considera satisfactorio si:

* Los artefactos NC están completos.
* Sus hashes y manifiestos coinciden.
* El paquete contiene los avisos legales y la composición aprobada.
* La instalación, ejecución y actualización ensayadas son correctas.
* D-PKG-VERIFY está satisfecha.
* El smoke empaquetado pasa.
* No hay defectos materiales sin resolver.
* Las verificaciones obligatorias están aceptadas.
* El candidato de producto y sus artefactos están congelados.

Si R2 supera la puerta, AUTORIZO ejecutar R3 automáticamente, sin solicitar una autorización intermedia.
6. R3 — Prepublicación local y expediente de aprobación
En esta instrucción, R3 es la preparación íntegra de la publicación, pero no su ejecución remota.
R3.1. Congelación
Fijar un único candidato de release:

* SHA completo.
* Tree completo.
* Versión y fecha de versión candidata.
* Artefactos Windows NC.
* Hashes.
* Manifiestos.
* SBOM.
* Evidencia de packaging.
* Smoke empaquetado.
* Limitaciones y deudas aceptadas.

El candidato debe permanecer inmutable para la futura publicación.
Los registros documentales posteriores podrán ser descendientes, sin alterar los bytes del candidato de producto.
R3.2. Expediente de release
Preparar:

* Propuesta de registro de aprobación autoral.
* Notas de release EN/ES.
* Inventario exacto de artefactos.
* Contenido previsto de GitHub Release.
* Texto propuesto para la etiqueta anotada `v1.2.3`.
* Relación entre commit de release, árbol, binarios y hashes.
* Registro de verificaciones realizadas y reutilizadas.
* Resumen de deudas aceptadas y pendientes.
* Procedimiento exacto de publicación y comprobación posterior.

Producir una prepublicación local completa, reproducible y auditada.
R3.3. Restricción absoluta de publicación
NO realizar todavía ninguna de las siguientes acciones:

* `git push` hacia `main` o cualquier referencia de publicación.
* Publicar la etiqueta remota `v1.2.3`.
* Crear una GitHub Release, ni siquiera como borrador remoto.
* Subir binarios a GitHub.
* Modificar releases anteriores.
* Declarar la release públicamente publicada.

No crear todavía la etiqueta definitiva si su existencia pudiera generar ambigüedad con el candidato congelado. Preparar su contenido y destino exactos.
La decisión final de publicación queda expresamente reservada al autor.
R3.4. Preparación de R4/R5
Redactar solamente una ficha de continuación con:

* Candidato congelado que debe preservarse.
* Ramas y worktrees que no se podrán eliminar.
* Evidencia que debe conservarse.
* Documentos que deberán actualizarse después de 1.2.3.
* Alcance pendiente de limpieza.
* Estado de G9B y sus dependencias.

No ejecutar R4 ni R5 ahora.
Una vez terminados R4 y R5, la futura instrucción de publicación deberá comprobar que los artefactos de R3 siguen siendo idénticos y que la referencia final de release apunta al mismo candidato.
7. Separación de las futuras R4/R5
El autor ha decidido este orden:
`R1 → R2 → R3 → R4 → R5 → publicación GitHub de 1.2.3 → transición al libro`
En R4 se consolidarán roadmap, deudas, planes restantes y preparación futura de G9B.
En R5 se auditarán y limpiarán ramas, worktrees, stashes y residuos, conservando todo elemento necesario para la publicación pendiente y la futura reactivación del proyecto.
R4/R5 podrán generar commits documentales descendientes, pero no alterar el candidato de release congelado ni sus artefactos.
Si cualquier tarea posterior exige modificar los binarios, el cambio deberá volver a la puerta de verificación correspondiente: no se actualizarán silenciosamente los hashes de R3.
8. Gobierno y estados
Distinguir siempre:

* Implementación verificada.
* Packaging verificado.
* Candidato de release congelado.
* Aprobación autoral de publicación.
* Publicación efectiva.

R3 puede declarar:
`GEOCEDG 1.2.3 — RELEASE CANDIDATE STAGED AND VERIFIED — PENDING R4/R5 AND AUTHOR PUBLICATION APPROVAL`
No declarar:
`RELEASE PUBLISHED`
No atribuir al agente la aprobación del autor.
No ejecutar FINAL sin nueva autorización.
Mantener G9B:
`DESIGNED — NOT AUTHORIZED`
No modificar `geocedg_book`.
9. Método de trabajo
Usar una única sesión coordinadora, con delegaciones especializadas y de solo lectura cuando resulten útiles.
Evitar ejecuciones paralelas de Gradle o packaging que compitan por memoria.
Utilizar ramas y worktrees limpios, con identidad exacta y conservación de la línea P0.
Verificar primero los mecanismos existentes antes de crear herramientas nuevas.
Conservar toda evidencia fuera de worktrees potencialmente temporales mediante el sistema canónico de archivo y hashes.
No detenerse por decisiones menores ya resueltas en contratos aprobados.
Detener únicamente ante:

* Contradicción normativa material.
* Problema legal.
* Defecto de integridad.
* Fallo real de packaging o instalación.
* Imposibilidad de cumplir una verificación obligatoria.
* Necesidad de cambiar el comportamiento funcional o el kernel.
* Nueva decisión autoral sustantiva.

10. Entregables
Presentar un informe ejecutivo único con:

1. Identidad Git inicial y final.
2. Resultado R1.
3. Corrección D-INFRA.
4. Metadatos de versión.
5. Cambios documentales.
6. Verificaciones reutilizadas y nuevas.
7. Resultado R2.
8. Artefactos generados, tamaños y SHA-256.
9. Validación de perfiles, licencias y SBOM.
10. Resultado D-PKG-VERIFY.
11. Smoke del producto empaquetado.
12. Resultado R3.
13. Candidato de release congelado.
14. Texto de publicación preparado.
15. Deudas y riesgos pendientes.
16. Condiciones de R4/R5.
17. Decisiones todavía reservadas al autor.

Ser conciso. Remitir a evidencias y registros detallados en lugar de repetir sus contenidos.
11. Instrucción final
Ejecuta R1, R2 y R3 en secuencia.
Si una etapa cumple sus condiciones de salida, continúa automáticamente con la siguiente.
Evita verificaciones redundantes y trabajo de desarrollo que no sea necesario para 1.2.3.
El objetivo es entregar una release 1.2.3 localmente preparada, verificada y congelada, pero todavía no publicada en GitHub.
Detente al finalizar R3 y entrega el expediente para preparar después R4 y R5.
```
