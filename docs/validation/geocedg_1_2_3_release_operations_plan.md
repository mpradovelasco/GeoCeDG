# GeoCeDG 1.2.3 — Plan operativo de empaquetado, publicación y limpieza (P0)

| Campo | Valor |
|---|---|
| Carácter | Plan operativo preparado en `GEOCEDG-1.2.3-P0`. **No autoriza ninguna etapa**: cada una exige la autorización expresa del autor que se indica. Reutiliza los mecanismos oficiales; no crea herramientas |
| Estado consolidado | [registro de estado 1.2.3](geocedg_1_2_3_consolidated_status_record.md) (contenido, deudas, decisiones D-P0-1…6) |
| Autoridades | [`AGENTS.md`](../../AGENTS.md) §7, §8.1 y §14; [niveles de verificación](../../geocedg/specs/operations/verification-levels.md); [contrato de empaquetado](../../geocedg/specs/packaging/windows-packaging.md); [`package.yml`](../../packaging/windows/package.yml); [registros de release](../releases/README.md); [PROFILE NC](../licensing/geocedg_profile_nc.md); [manual de operaciones](../developer/geocedg_operations_manual.md) |
| Precedentes | 1.2.1: cambio de versión `4267cff35`, `STATIC` + `PACKAGING`. 1.2.2: cambio de versión `b2c5aad355`, candidato `a6562fa30` con `STATIC`, `PHASE`, `INTEGRATION` y `PACKAGING`, descendiente documental etiquetado `1b54ff95d`, registro posterior `f80f0e9b0` ([autorización 1.2.2](geocedg_1_2_2_publication_authorization_record.md), [evidencia de cierre](geocedg_1_2_2_closing_evidence.md)) |

## 1. Reglas de la ejecución

1. Una sola sesión coordinadora; ninguna campaña Gradle o de verificador en paralelo sobre el mismo
   checkout.
2. `CORE + FOCUSED` es la regla ordinaria. `FINAL` sólo con autorización expresa (D-P0-4).
3. Se reutiliza la evidencia de `ed35b4e8`/`b834585f` (registro de estado §1) para todo el código de
   producto, que no cambia. Sólo se verifica lo que cambia: guías, metadatos de versión, pines y los
   artefactos.
4. Una verificación aceptada no es aprobación ni permiso de publicación. Se mantienen separados:
   build satisfactorio, empaquetado validado, smoke autoral, aprobación del release y publicación.
5. Paradas: fallo de una verificación obligatoria, discrepancia de digests o de procedencia,
   D-PKG-VERIFY no satisfecha, pérdida de documentos o preferencias del autor, pregunta de licencia
   no resuelta, necesidad de tocar código de producto. Ante una obligación que la cobertura ordinaria
   no pueda demostrar, `VERIFICATION_ESCALATION_REQUEST`.

## 2. R1 — congelación documental (`GEOCEDG-1.2.3-FREEZE`)

- **Entrada:** revisión autoral de P0.
- **Trabajo:** registrar las decisiones D-P0-1…6 (instrucción autoral literal en un registro de
  decisiones, descendiente documental de la cabeza de P0, sólo `STATIC`).
- **Salida:** contenido de 1.2.3 cerrado; base del candidato de release = esa cabeza documental.
- No se publica P0 por separado: la publicación de `v1.2.3` (R4) lleva a `main` toda la línea.

## 3. Candidato de release: cambios preparados

Se aplican en R2, en la rama `release/geocedg-1.2.3` (worktree nuevo desde la cabeza de R1), en dos
commits y con una única verificación sobre el último.

**Commit A — guías, índice y documentación de operaciones** (sin cambio de versión):

| Fichero y líneas (en `b834585f`) | Corrección |
|---|---|
| `docs/user/geocedg_user_guide_en.md` 2363–2364 y `_es.md` 2481–2482 | «DXF import only shows `SPLINE` entities as read-only references…; nothing is imported as a construction object» contradice §11.12: las referencias se leen como sólo lectura y las construcciones sólo se crean con Convertir, Aproximar… o el modo por lotes |
| EN 2934–2935 y ES 3090–3091 (límites conocidos) | la misma precisión |
| EN 77 y ES 79 (tabla 1.4, «DXF exchange») | añadir importación como referencias, gestor y modo por lotes, con enlace a §11.12 |
| EN 67 y ES 69 (tabla 1.4, «Semantic curves») | añadir `BSpline` con enlace a §7.8 |
| EN 46–47 y ES 46–47 (§1.2) | añadir la importación DXF de referencias |
| tabla de referencia §16.1 (EN 3009–3044, ES 3168–3205) | filas de `BSpline(...)`, Importar referencia DXF…, Gestionar referencias DXF… y modo por lotes |
| EN 528–531 y ES 546–549 | párrafo de estado interno de la continuación correctora de 1.2.0: retirarlo (opcional; decisión del coordinador en R2 si las pruebas de guía lo permiten) |
| `README.md` 257–258 | la ruta `GeoCeDG > Export 2D geometry as DXF...` no es la del producto: usar la del menú Archivo que da la guía §11 (EN 2191) |
| `docs/developer/geocedg_operations_manual.md` 566 | `verify.ps1 -VerifyPackagingArtifacts` sin `-Profile PACKAGING` es rechazado por `verify.ps1`; corregir el ejemplo |
| `geocedg/specs/packaging/windows-packaging.md` 146 | el mismo ejemplo; es una especificación: sólo con la autorización de D-P0-2 |

No se cambian las menciones históricas a 1.2.2 que describen lectores anteriores (EN 1242–1243, 1440,
2455; ES 1309–1310, 1512, 2582) ni la estructura de secciones (EN y ES tienen hoy 124 encabezados y la
misma numeración).

**Commit B — versión 1.2.3** (patrón exacto de `4267cff35` y `b2c5aad355`):

| Fichero | Cambio |
|---|---|
| `packaging/windows/package.yml` | `version` `1.2.3`, `version_date` = fecha designada por el autor (D-P0-3). Sin tocar `upgrade_uuid`, esquema, perfiles, toolchain ni asociación |
| `geocedg/specs/operations/verification-static-contracts.json` | pin de `package.yml` (`packaging.source-authority`) y, si D-P0-2 lo autoriza, pin de `assets-manifest.yml` (D-INFRA) |
| `geocedg/specs/operations/verification-registry.json` | identidad `static_contracts`, recalculada sobre el catálogo final |
| `GeoCeDGProfileTest`, `PreG9BP0PresentationThemeTest`, `PreG9BP1PublicSurfaceTest`, `PreG9BR6PlusGProductMetadataTest` | versión y fecha esperadas |
| `docs/user/geocedg_user_guide.md` 9; EN 4, 52–53, 89, 3273; ES 4, 52–53, 91, 3438 | versión y fecha vigentes |
| `geocedg/resources/assets-manifest.yml` | sólo si D-P0-2 lo autoriza: `redistribution_status` de los tres iconos U2-R1 («pending author review» → aprobado el 2026-11-24), sin tocar hashes ni ficheros |

Todos los hashes se calculan con `Get-VerificationCanonicalTextSha256`; se editan sólo los bytes del
valor, conservando los finales de línea (precedente del registro D-CHK §4.2).

## 4. R2 — empaquetado y smoke del producto empaquetado (`GEOCEDG-1.2.3-PKG`)

**Entrada:** R1 registrado; autorización expresa del autor para R2 que nombre la base exacta y la fecha
de versión.

1. **Congelar.** Crear `release/geocedg-1.2.3` desde la cabeza de R1; registrar commit y árbol de la
   base; comprobar `main` = `origin/main` = remoto.
2. **Aplicar** los commits A y B (§3). El último es el candidato técnico `T`.
3. **Verificar `T`** con PowerShell desde la raíz del worktree, secuencialmente, guardando la consola
   fuera de `artifacts/`:

   | Perfil | Motivo |
   |---|---|
   | `STATIC` | contratos estáticos, documentación, estructura de guías |
   | `INFRA_UNIT` | cambia el catálogo de contratos estáticos; con la reparación de D-INFRA debe resultar `ACCEPTED` |
   | `PHASE -Phase PRE-G9B-R6-PLUS-G` | contiene las cuatro pruebas de versión y las de esquema y bilingüismo de las guías (9 clases) |
   | `PHASE -Phase PRE-G9B-CU9` | contiene las pruebas de ejemplos, búsqueda, navegación, presentación y matriz de cobertura de las guías (10 clases) |
   | `INTEGRATION` | CORE de la regla ordinaria, una sola vez sobre `T` |
   | `PACKAGING -CheckToolchain -VerifyPackagingArtifacts -PackagingArtifactRoot <ruta real>` | tras el paso 4 |

   No se ejecutan las `PHASE` de DXF-BATCH, INTEROP ni de las olas: el código que verifican no cambia.
   Si alguna de las dos `PHASE` exige artefactos para `packaging.product`, se ejecuta después del
   paso 4.
4. **Construir** desde un worktree limpio en `T`, mediante una unidad `subst` para acortar la ruta de
   WiX: `tools/release/build-windows-package.ps1 -Target All -DistributionProfile NC -OutputDirectory
   artifacts/packaging/windows-1.2.3-nc-candidate`. `INTERNAL` sólo si el autor lo pide (no tiene ruta
   pública). Toolchain: Java 22 para Gradle, Java 25 (`jpackage`), WiX 5.0.2 con Util y UI 5.0.2.
   Copiar la salida al `artifacts/packaging/` del checkout principal y recomprobar `SHA256SUMS.txt`.
5. **Validar**: `PACKAGING` (paso 3); `SHA256SUMS.txt`, `build-manifest.json` (`source_revision` =
   `T`), SBOM `geocedg-windows.cdx.json`, `resolved-runtime-components.json`, notice NC, bundle
   legal; `tools/release/licensing-impact-delta.ps1` frente a la baseline de licencias aprobada
   (delta esperado: tres iconos propios y cadenas GeoCeDG en ficheros de idioma heredados; registro de
   estado §4, D.2). Sin conclusiones jurídicas.
6. **Smoke del producto empaquetado** (§5).
7. **Expediente:** informe de candidato `docs/validation/geocedg_1_2_3_release_candidate_record.md` en
   un descendiente documental `D` de `T` (`STATIC` y
   `tools/agent/documentary-descendant.ps1 -TechnicalCommit T -DocumentCommit D`); evidencia en
   `artifacts/agent/geocedg-1.2.3-release-evidence/` con `SHA256SUMS`.

**Salida:** `GEOCEDG-1.2.3 — PACKAGED CANDIDATE VERIFIED — PENDING AUTHOR SMOKE AND APPROVAL`.

## 5. Smoke del paquete y prueba focal de D-PKG-VERIFY

**5.1 Smoke técnico del coordinador** sobre el `GeoCeDG.exe` sin modificar de la app-image NC y del
ZIP, con preferencias, `APPDATA`, `LOCALAPPDATA` y temporal aislados: arranque; «Acerca de» y título
con `GeoCeDG 1.2.3` y la fecha designada; apertura de un `.cedg` guardado por 1.2.2 y de un documento
con referencias DXF; importación de referencias, conversión y aproximación; importación por lotes
pequeña con un único Deshacer/Rehacer; guardar y reabrir; cierre limpio.

**5.2 D-PKG-VERIFY** (obligación del autor, anexo C pt. 2 del registro de cierre de DXF-BATCH; contrato
§12.4). Se demuestra sobre el lanzador empaquetado real del paquete NC que se publicará:

| Obligación | Prueba focal | Criterio |
|---|---|---|
| Respuesta | sonda de O1-B (`artifacts/agent/dxf-batch-o1b-evidence/probes/O1BMeasurementProbeTest.java.txt`, ejecutada desde el scratchpad, nunca en el árbol) con `-Ds6.packaged=<GeoCeDG.exe de la app-image NC>`, documentos de 640, 3 200 y 13 400 objetos | `VALID` en los tres; tiempos del mismo orden que O1-B §5.2 (≈2,4 / 5,4 / 20,3 s) |
| Cancelar | la misma sonda, Cancel al segundo de la verificación mayor | estado cancelado sin mutación; ningún proceso del árbol vivo; directorio privado `geocedg-recovery-*` eliminado |
| Falta de memoria | variante de la sonda con el montón de la JVM de prueba reducido hasta que la verificación lo agote (el verificador hereda ese máximo por `JAVA_TOOL_OPTIONS`) | `OUT_OF_MEMORY` antes de cualquier mutación; árbol terminado; directorio eliminado |
| Árbol de procesos y lanzamiento | `ProcessHandle` del lanzador y descendientes; `runtime/bin` sin `java.exe`; `.cfg` sin `-Xmx` | dos procesos (lanzador y JVM) y ninguno superviviente |
| Ruta del producto real | autor (5.3): importación por lotes en el producto instalado, con la fase de comprobación de la copia de recuperación visible y un Cancel durante ella | documento intacto tras Cancel; importación completa en un segundo intento |

Si una fila falla, R2 se detiene y se eleva al autor. Los riesgos residuales del registro O1-B §10
(lanzamiento bloqueado por política, restos si terminan ambos procesos) se anotan si aparecen. La
memoria física conjunta (D-MEM-PHYS) no se caracteriza salvo que esta prueba muestre un defecto.

**5.3 Instalación y actualización** en el entorno que decida el autor (D-P0-6): instalar el MSI o EXE NC
de 1.2.2 publicado; crear y guardar un documento; actualizar con el de 1.2.3 (mismo `upgrade_uuid`);
comprobar una sola instalación, versión, asociación `.cedg`, apertura del documento y conservación de
preferencias. Nunca se desinstala la instalación real del autor sin su decisión.

**5.4 Smoke autoral** del paquete NC instalado; resultado `PASS — AUTHOR REPORTED` o hallazgos.

## 6. R3 — aprobación del release (`GEOCEDG-1.2.3-APPROVAL`)

Registro de aprobación autoral del candidato exacto (`T`, `D`, árboles, recibos, digests, smoke,
límites y la decisión sobre `FINAL`), patrón `geocedg_1_2_2_author_approval_record.md`, en un
descendiente documental (`STATIC` + `documentary-descendant.ps1`). Fecha de versión confirmada.
Notas de release EN/ES (no hay plantilla versionada: el cuerpo se redacta en el registro de
aprobación para que el autor lo apruebe literalmente), con: contenido de §2 del registro de estado,
limitaciones AL/DF, compatibilidad con documentos 1.2.2 y la nota de que 1.2.2 y anteriores no
conservan referencias ni abren `BSpline`.

## 7. R4 — publicación (`GEOCEDG-1.2.3-PUBLISH`)

Requiere una autorización que nombre commit y árbol exactos. Procedimiento de `AGENTS.md` §8.1:

1. Leer el `main` remoto; reconciliar `origin/main`; comprobar que es antecesor del candidato aprobado
   y que los worktrees del candidato y de `main` están limpios.
2. Auditoría previa: recalcular `SHA256SUMS.txt` de los nueve activos NC (precedente 1.2.2:
   `app-image.SHA256SUMS.txt`, `build-manifest.json`, EXE, MSI, ZIP, `geocedg-windows.cdx.json`,
   `NC_DISTRIBUTION_NOTICE.txt`, `resolved-runtime-components.json`, `SHA256SUMS.txt`); procedencia
   del manifiesto = `T`.
3. Avance rápido no forzado de `main` en el checkout principal; volver a leer el remoto;
   `git push origin main`; registrar las líneas de omisión de reglas; comprobar remoto, `origin/main`
   y local (commit y árbol).
4. Etiqueta anotada `v1.2.3` sobre el commit aprobado; `git push origin v1.2.3`.
5. Release de GitHub «GeoCeDG 1.2.3 — …» (título aprobado en R3) como borrador, subir los nueve
   activos, comparar los digests de la API con los locales y publicar.
6. Registro posterior: `docs/releases/v1.2.3.release.json` (esquema
   `tools/book/schemas/release-record.schema.json`, campos de `v1.2.2.release.json`), entrada del
   roadmap y filas de cabecera; `STATIC`; avance rápido de `main` con autorización.
7. Auditoría de publicación en `artifacts/agent/geocedg-1.2.3-publication-audit/`.

## 8. R5 — consolidación del roadmap y limpieza posterior

**8.1 Roadmap restante.** Reconciliar el backlog (plan A–E §5 y registro de estado §6) con el estado
publicado: cerrado, siguiente línea, diferido; sin autorizar incrementos.

**8.2 Inventario a 2026-12-01** (sólo lectura; se rehace completo antes de limpiar):

| Elemento | Estado | Disposición propuesta tras R4 |
|---|---|---|
| Worktree `GeoCeDG-wt-maint-a-dxf-batch` (`phase/pre-g9b-maint-a-dxf-batch` = `b834585f`) | limpio, contenido en `main`; tiene las tres entradas de stash | retirar tras archivar la evidencia ignorada y decidir el stash |
| Worktrees `GeoCeDG-wt-maint-dxf-batch-n0-s0` (`b8d969ba`) y `-s0-r3` (`771c45aa`) | limpios, contenidos en `main` | retirar tras archivar la evidencia ignorada |
| Worktrees `GeoCeDG-wt-maint-roadmap-1-2-3` (`f2d61a74`) y `GeoCeDG-wt-maint-gate-a-integration` (`9970efd4`) | limpios; su contenido exclusivo queda en P0 por fusión y estará en `main` tras R4 | retirar tras R4 |
| Worktree `GeoCeDG-wt-1-2-3-p0` y el de release | activos | retirar tras R4 |
| Ramas locales contenidas en `main` (`phase/pre-g9b-maint-a-dxf-batch*`, `phase/pre-g9b-maint-a-n2-closeout`, `codex/pre-g9b-cu7-general-point-creation`) | sin commits exclusivos | `git branch -d` (no la de CU7, ligada a un worktree de otra herramienta) |
| `research/pre-g9b-maint-a-dxf-batch-s6` (1 commit exclusivo `8968068f`, prototipo de investigación) | exclusivo | conservar o archivar con bundle verificado |
| Ramas CU7 (`codex/pre-g9b-cu7-i2-r3-e-a0`, `phase/pre-g9b-cu7-i2-*`, `research/pre-g9b-cu7-integrated-reassessment`) y worktrees de `Documents\ChatGPT` | trabajo CU7 no publicado | **conservar** |
| `feature/g9u1-*`, `phase/post-e3-*`, `phase/pre-g9b-r6-plus-g-implementation`, `wip/*` | protegidas por pines de evidencia o con trabajo exclusivo | **conservar** |
| Stash `o1b-docs-during-static-*` (3) | borradores de contrato, ADR y matriz de O1-B; difieren de `main`; la parte de `windows-packaging.md` ya es idéntica a `main` | conservar hasta que el autor decida, tras comparar sus líneas exclusivas |
| Ramas remotas `bootstrap/geocedg-baseline`, `feature/ci-final-bootstrap-validation`, `feature/g9u1-*`, `maintenance/post-v1.2.0-locus-v2-point-interaction`, `origin` | sin cambios desde hace tiempo | sólo inventario; nunca se borran sin instrucción expresa |
| `artifacts/agent/interop-evidence-archive/` e `interop-publication-a59f1faf/` | conservación ordenada por el autor | **conservar siempre** |
| `artifacts/agent/global-worktree-cleanup-2026-11-29/` (archivo y bundles) | únicas copias de commits retirados | **conservar** |
| `artifacts/packaging/` (paquetes publicados 1.2.x) y evidencias de verificación de candidatos publicados | evidencia reproducible | **conservar** |
| ~18 000 ficheros `GeoGebraUndoInfo*.ggb` de pruebas en `%TEMP%` | residuos fuera del repositorio | borrar sólo con aprobación |

**8.3 Reglas.** Inventario global actualizado (worktrees, ramas locales y remotas, stashes, directorios
experimentales, artefactos, sesiones de agentes posiblemente activas) inmediatamente antes; por cada
elemento: contenido en `main` o bundle verificado, sin cambios ni ficheros sin seguimiento, no en uso,
evidencia ignorada archivada con `SHA256SUMS` verificado. `git worktree remove` sin `--force` y
`git branch -d`; `-D`, `--force`, borrado de ramas remotas, de etiquetas o del stash sólo con
aprobación expresa por elemento. Nunca se reescribe historia ni se toca `CLAUDE.md` fuera de la
excepción de retirada completa de worktree de `AGENTS.md` §2.1.

## 9. R6 — traspaso al libro

Actualizar la ficha del registro de estado §8 con la identidad publicada de `v1.2.3` y entregarla al
repositorio `geocedg_book` sólo cuando el autor decida su baseline editorial. No se modifica el libro
desde GeoCeDG.

## Anexo A — Instrucción de ejecución propuesta para R1 + R2

Borrador para que el autor lo revise y, si lo aprueba, lo emita. No es un prompt canónico ni
autoriza nada por sí mismo.

```text
GeoCeDG — 1.2.3-R1/R2. Congelación documental, empaquetado y smoke del producto empaquetado

AUTORIZO:
1. Registrar mis decisiones sobre P0 (D-P0-1…D-P0-6) en un descendiente documental de la cabeza
   de P0 <SHA exacto>, con STATIC.
2. Crear release/geocedg-1.2.3 desde ese descendiente y aplicar los commits A y B del plan
   operativo §3, con versión 1.2.3 y fecha de versión <AAAA-MM-DD>, [con / sin] la reparación de
   D-INFRA y la corrección del estado de los iconos U2-R1.
3. Verificar el candidato con STATIC, INFRA_UNIT, PHASE PRE-G9B-R6-PLUS-G, PHASE PRE-G9B-CU9,
   INTEGRATION y PACKAGING, secuencialmente, sin FINAL.
4. Construir el paquete NC (-Target All) [y el INTERNAL], validar hashes, SBOM, licencias y
   composición, y ejecutar el smoke técnico y la prueba focal D-PKG-VERIFY del plan §5.
5. Preparar la instalación y actualización desde 1.2.2 en <entorno> y el expediente del
   candidato para mi smoke.

No autorizo: publicar, crear la etiqueta, cambiar código de producto, ejecutar FINAL, limpiar
ramas o worktrees, modificar el libro ni iniciar G9B.
Detenerse ante cualquier condición de parada del plan §1.5 y elevarla.
Estado de salida esperado:
GEOCEDG-1.2.3 — PACKAGED CANDIDATE VERIFIED — PENDING AUTHOR SMOKE AND APPROVAL
```
