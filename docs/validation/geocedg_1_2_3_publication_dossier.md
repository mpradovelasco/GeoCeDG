# GeoCeDG 1.2.3 — Expediente de prepublicación (R3)

```text
PROPUESTA — NO APROBADA — NO PUBLICADA
selfApproved = false. Este expediente prepara la publicación; no la autoriza ni la ejecuta.
Candidato técnico T = 503994b68553940b33b800d0281214eedbbfe8e6 (árbol 3408f843952cd2f40f0c071e47de916dc2429521)
```

| Campo | Valor |
|---|---|
| Carácter | Preparación íntegra, local y auditable de la futura publicación de GeoCeDG 1.2.3 (R3.2 de la instrucción del 2026-12-01). Los textos de este documento son propuestas para el autor |
| Resultados y evidencia | [registro del candidato](geocedg_1_2_3_release_candidate_record.md) |
| Orden fijado por el autor | `R1 → R2 → R3 → R4 → R5 → publicación de 1.2.3 en GitHub → transición al libro` |

## 1. Propuesta de registro de aprobación autoral

Se creará, con la decisión literal del autor, como `docs/validation/geocedg_1_2_3_author_approval_record.md`
en un descendiente documental, siguiendo el patrón de `geocedg_1_2_2_author_approval_record.md`:

```text
# GeoCeDG 1.2.3 — registro de la aprobación autoral del candidato de release

**GeoCeDG 1.2.3 — CANDIDATO 503994b6 — <estado que el autor decida, con sus palabras>**

| Campo | Valor |
|---|---|
| Carácter | Registro de la decisión autoral; selfApproved=false: la decisión es del autor y este registro solo la transcribe |
| Fecha de la decisión | <fecha> |
| Candidato aprobado | 503994b68553940b33b800d0281214eedbbfe8e6, árbol 3408f843952cd2f40f0c071e47de916dc2429521 |
| Versión y fecha de versión | GeoCeDG 1.2.3, <2026-12-01 u otra fecha designada por el autor> |
| Evidencia presentada | registro del candidato y este expediente, commit <descendiente documental> |
| main | b834585fef608dcea9273eb2dd82571505656069, sin tocar; etiquetas v1.2.0, v1.2.1, v1.2.2 |

## 1. Decisión
Pregunta presentada al autor: «¿Aprueba el candidato 503994b6, con sus nueve artefactos NC,
como GeoCeDG 1.2.3?». Respuesta literal del autor: <texto>.
Limitaciones aceptadas como límites declarados de 1.2.3: las del registro del candidato §8.
«PASS» designa el resultado técnico de STATIC, INFRA_UNIT, PHASE PRE-G9B-R6-PLUS-G,
PHASE PRE-G9B-CU9, INTEGRATION y PACKAGING, y nada más; FINAL no se ejecutó.

## 2. Qué no decide
La promoción a main, la etiqueta v1.2.3, la GitHub Release y la publicación de los paquetes
exigen una autorización expresa separada para el commit y el árbol exactos.

## 3. Identidad aprobada
<tabla de §3 y §5 de este expediente>
```

## 2. Notas de la versión

Título propuesto: **GeoCeDG 1.2.3 — DXF References, B-splines and Batch Import** (ES: «Referencias DXF,
B-splines e importación por lotes»). La fecha que figura es la provisional `2026-12-01`; se sustituye por la que el autor
designe. Precedente 1.2.2: el cuerpo de la GitHub Release se publicó sólo en inglés; se
proponen ambas versiones para que el autor decida si la release lleva una o las dos.

### 2.1 English

```markdown
# GeoCeDG 1.2.3 — DXF References, B-splines and Batch Import

GeoCeDG 1.2.3 is available for Windows x64 under **PROFILE NC (Non-Commercial)**. Its version date is 2026-12-01.

It is a stabilization and distribution release. It brings to an installable version the maintenance line published after 1.2.2: B-spline curves defined by control points, DXF `SPLINE` curves kept as read-only references in the document, their conversion or approximation into constructions, and an automatic batch import that is undone in a single step.

## New in 1.2.3

- **B-spline curves from control points.** The `BSpline` command creates a semantic curve from control points, with degree 1 to 7 and at most 128 control points, optionally with explicit knots.
- **DXF references.** **File → Insert → Import DXF Reference…** reads the `SPLINE` entities of a DXF file as read-only references. They are saved with the native `.cedg` document and reopen without the DXF file. They are not construction objects.
- **Managing references.** **Manage DXF References…** lists the references of the document and lets you show or hide, rename, include in the DXF export, remove, and inspect them.
- **From references to constructions.** **Convert to B-spline** creates an exact `BSpline` construction from a polynomial reference, or from one with equal weights, within the B-spline limits. **Approximate…** creates a polynomial `BSpline` construction within an explicit tolerance in model units. The reference itself never changes.
- **Batch import.** The mode **References and constructions (automatic batch, one Undo step)** imports a DXF file and creates the constructions of all admissible references:
  - An estimate is shown before any change.
  - Progress is visible, and Cancel restores the document completely until the final phase («Finalizing…»).
  - Before anything changes, the recovery copy of the document is checked by GeoCeDG in a separate process.
  - The whole import is reverted by one **Undo** and restored by one **Redo**.
- **DXF export of references.** References can be included in the DXF export as `SPLINE` entities on their own layer.
- **One Point panel.** **Point**, **Point on object** and **Point on Locus V2 from reference** open the same panel, whose origin is either a click or an existing reference point `Q`. When an endpoint of a semantic length needs assistance, the position is chosen explicitly; nothing is preselected. The total length, partial length and closed Spline V2 tools have their own icons.
- **Stricter length check on conditioned loci.** A length along a conditioned Locus V2 route stays undefined, with a diagnostic, when its evaluation shows a signature compatible with a jump along the direction of the chord.

## Compatibility

- Documents created with GeoCeDG 1.2.2 open in 1.2.3 without conversion. The MSI and EXE installers upgrade an existing 1.2.2 installation.
- A length that 1.2.2 showed as a number can now appear as undefined, when the stricter jump detection no longer certifies it.
- GeoCeDG 1.2.2 and earlier versions do not keep DXF references and cannot open documents that contain `BSpline` curves.

## Known limitations

- Approximation does not keep rational weights: the result is a polynomial B-spline within the declared tolerance. It is not native NURBS.
- Only 2D `SPLINE` entities are imported. Other DXF entities are not imported, and approximations are not updated if the reference changes.
- References are read-only and cannot be selected, snapped to or used by tools.
- The batch import admits a batch only when the estimated memory is clearly available. On some workstations it can refuse batches that would have fitted. Its duration estimate was calibrated on one workstation.
- The final phase of a batch cannot be cancelled. Use Undo after it ends.
- A batch is refused while the Construction Protocol is playing.
- With very large documents, each edit of the Construction Protocol can take several seconds (about 4 s with 13,600 rows).
- Some texts of the extended DXF dialog are shown in English.
- The limitations of 1.2.2 on conditioned Locus V2 use remain.

## Windows downloads

The following packages are available for Windows x64 under PROFILE NC:

- **Portable ZIP:** run GeoCeDG without installation.
- **MSI installer:** standard Windows installation.
- **EXE installer:** alternative Windows installation package.

The release also includes:

- integrity checksums (`SHA256SUMS.txt`, `app-image.SHA256SUMS.txt`);
- the build manifest;
- a software bill of materials (SBOM, `geocedg-windows.cdx.json`);
- the resolved runtime component inventory;
- the applicable distribution notice.

## Licensing and distribution

GeoCeDG 1.2.3 is distributed for **non-commercial use**, including education, academic study and research, subject to the applicable component licenses and notices.

The distributed application contains components governed by different licenses. The complete binary distribution must not be interpreted as being licensed exclusively under EUPL-1.2.

Please consult the [GeoCeDG PROFILE NC licensing information](https://github.com/mpradovelasco/GeoCeDG/blob/v1.2.3/docs/licensing/geocedg_profile_nc.md) and the legal notices included with the distribution.

Commercial distribution is not authorized.

GeoCeDG is an independent project based on GeoGebra. It is not an official GeoGebra product and is not endorsed by GeoGebra GmbH.
```

### 2.2 Español

```markdown
# GeoCeDG 1.2.3 — Referencias DXF, B-splines e importación por lotes

GeoCeDG 1.2.3 está disponible para Windows x64 bajo **PROFILE NC (no comercial)**. Su fecha de versión es 2026-12-01.

Es una versión de estabilización y distribución. Lleva a una versión instalable la línea de mantenimiento publicada después de 1.2.2: curvas B-spline definidas por puntos de control, curvas `SPLINE` de DXF conservadas como referencias de solo lectura en el documento, su conversión o aproximación en construcciones y una importación automática por lotes que se deshace en un único paso.

## Novedades de 1.2.3

- **Curvas B-spline a partir de puntos de control.** El comando `BSpline` crea una curva semántica a partir de puntos de control, con grado de 1 a 7 y como máximo 128 puntos de control, y opcionalmente con nudos explícitos.
- **Referencias DXF.** **Archivo → Insertar → Importar referencia DXF…** lee las entidades `SPLINE` de un archivo DXF como referencias de solo lectura. Se guardan con el documento nativo `.cedg` y se vuelven a abrir sin el archivo DXF. No son objetos de la construcción.
- **Gestión de referencias.** **Gestionar referencias DXF…** muestra las referencias del documento y permite mostrarlas u ocultarlas, renombrarlas, incluirlas en la exportación DXF, quitarlas y examinarlas.
- **De las referencias a las construcciones.** **Convertir en B-spline** crea una construcción `BSpline` exacta a partir de una referencia polinómica, o con todos los pesos iguales, dentro de los límites de B-spline. **Aproximar…** crea una construcción `BSpline` polinómica dentro de una tolerancia explícita en unidades del modelo. La referencia nunca cambia.
- **Importación por lotes.** El modo **Referencias y construcciones (lote automático, un único paso Deshacer)** importa un archivo DXF y crea las construcciones de todas las referencias admitidas:
  - Antes de cualquier cambio se muestra una estimación.
  - El progreso es visible, y Cancelar restaura por completo el documento hasta la fase final («Finalizando…»).
  - Antes de modificar nada, GeoCeDG comprueba en un proceso separado la copia de recuperación del documento.
  - Un único **Deshacer** revierte toda la importación y un único **Rehacer** la restaura.
- **Exportación DXF de referencias.** Las referencias pueden incluirse en la exportación DXF como entidades `SPLINE` en su propia capa.
- **Un único panel de Punto.** **Punto**, **Punto en objeto** y **Punto sobre Locus V2 desde referencia** abren el mismo panel, cuyo origen es un clic o un punto de referencia `Q` existente. Cuando un extremo de una longitud semántica necesita asistencia, la posición se elige explícitamente; no hay nada preseleccionado. Las herramientas de longitud total, longitud parcial y Spline V2 cerrada tienen iconos propios.
- **Comprobación más estricta de longitudes en lugares condicionados.** Una longitud a lo largo de una ruta condicionada de Locus V2 queda sin definir, con un diagnóstico, cuando su evaluación muestra una firma compatible con un salto en la dirección de la cuerda.

## Compatibilidad

- Los documentos creados con GeoCeDG 1.2.2 se abren en 1.2.3 sin conversión. Los instaladores MSI y EXE actualizan una instalación existente de 1.2.2.
- Una longitud que 1.2.2 mostraba como número puede aparecer ahora sin definir, cuando la detección de saltos más estricta ya no la certifica.
- GeoCeDG 1.2.2 y las versiones anteriores no conservan las referencias DXF y no pueden abrir documentos que contengan curvas `BSpline`.

## Limitaciones conocidas

- La aproximación no conserva los pesos racionales: el resultado es una B-spline polinómica dentro de la tolerancia declarada. No es NURBS nativa.
- Solo se importan entidades `SPLINE` 2D. Las demás entidades DXF no se importan, y las aproximaciones no se actualizan si cambia la referencia.
- Las referencias son de solo lectura: no se pueden seleccionar, no admiten atracción y las herramientas no las usan.
- La importación por lotes solo admite un lote cuando la memoria estimada está claramente disponible. En algunos equipos puede rechazar lotes que habrían cabido. Su estimación de duración se calibró en un único equipo.
- La fase final de un lote no se puede cancelar. Use Deshacer cuando termine.
- Un lote se rechaza mientras se reproduce el Protocolo de construcción.
- Con documentos muy grandes, cada edición del Protocolo de construcción puede tardar varios segundos (unos 4 s con 13 600 filas).
- Algunos textos del diálogo DXF ampliado se muestran en inglés.
- Se mantienen las limitaciones de 1.2.2 sobre el uso condicionado de Locus V2.

## Descargas para Windows

Los siguientes paquetes están disponibles para Windows x64 bajo PROFILE NC:

- **ZIP portable:** ejecuta GeoCeDG sin instalación.
- **Instalador MSI:** instalación estándar de Windows.
- **Instalador EXE:** paquete de instalación alternativo de Windows.

La publicación incluye además:

- sumas de comprobación de integridad (`SHA256SUMS.txt`, `app-image.SHA256SUMS.txt`);
- el manifiesto de compilación;
- una lista de materiales de software (SBOM, `geocedg-windows.cdx.json`);
- el inventario de componentes de ejecución resueltos;
- el aviso de distribución aplicable.

## Licencias y distribución

GeoCeDG 1.2.3 se distribuye para **uso no comercial**, incluidos la enseñanza, el estudio académico y la investigación, con sujeción a las licencias y avisos de sus componentes.

La aplicación distribuida contiene componentes regidos por licencias distintas. La distribución binaria completa no debe interpretarse como licenciada exclusivamente bajo EUPL-1.2.

Consulte la [información de licencias de GeoCeDG PROFILE NC](https://github.com/mpradovelasco/GeoCeDG/blob/v1.2.3/docs/licensing/geocedg_profile_nc.md) y los avisos legales incluidos en la distribución.

La distribución comercial no está autorizada.

GeoCeDG es un proyecto independiente basado en GeoGebra. No es un producto oficial de GeoGebra ni está respaldado por GeoGebra GmbH.
```

## 3. Inventario exacto de artefactos

Los nueve activos de la release (patrón de 1.2.2), construidos desde `T` con perfil NC. Origen:
`artifacts/packaging/windows-1.2.3-nc-candidate/` del checkout principal (copia verificada de la
salida del worktree de release).

| Activo | Bytes | SHA-256 |
|---|---|---|
| `GeoCeDG-1.2.3-windows-x64-nc.zip` | 106 622 682 | `8b5e3de174be03da9357d87a982305a620d899ef880b39f692f417ec28ec8fcb` |
| `GeoCeDG-1.2.3-windows-x64-nc.msi` | 99 986 990 | `6fc6f949d1f7ef3c74f78abb2795d97322b4f7ff0daabbcc8b3230133fa951c0` |
| `GeoCeDG-1.2.3-windows-x64-nc.exe` | 100 560 384 | `52e5cc76ac98d3e4d7930a4da98f5e71454bbea4ea96b4ceee2d1e3c92c94b2a` |
| `SHA256SUMS.txt` | 689 | `60fe0213cfe99e1e17c3c4a2008b3b6c3b72771708a7a1ad946656c913bddefb` |
| `app-image.SHA256SUMS.txt` | 46 123 | `074b815735e239c5ddb34385b8bb119848efbf236fb3fc61cf3008962d8f3285` |
| `build-manifest.json` | 6 943 | `130e8bf38a0ed0be7c04b1aa949730d8d2ebaa4ef410618a6bed3f3e251a8831` |
| `geocedg-windows.cdx.json` | 161 462 | `48c7b6615f78ddecd6224dd40ad93f798bceb2f988253b0d549ec226c32d5c24` |
| `resolved-runtime-components.json` | 51 525 | `7b000ef2e5b104a83a3d8d70cf7c3c41efd6ac0ae495df2b9ade346865fffb91` |
| `NC_DISTRIBUTION_NOTICE.txt` | 1 847 | `eea919bb716b916b84a8768ec61b0d70068e4fd1bd1cef1b4d5f0b8794856281` |

`NC_DISTRIBUTION_NOTICE.txt` es el aviso de `app-image/GeoCeDG/app/`, idéntico al de 1.2.2. La app-image
no se publica como activo independiente: su contenido está en el ZIP (433 ficheros, verificados contra
`app-image.SHA256SUMS.txt`).

## 4. Contenido de la GitHub Release

| Campo | Propuesta |
|---|---|
| Etiqueta | `v1.2.3`, anotada, sobre el commit publicado `P` (§6) |
| Título | `GeoCeDG 1.2.3 — DXF References, B-splines and Batch Import` |
| Cuerpo | §2.1 (y §2.2 si el autor lo decide) con la fecha de versión designada |
| Tipo | release normal, no preliminar, marcada como `latest` |
| Activos | los nueve de §3, con esos nombres exactos |
| Creación | primero como borrador; comparar el tamaño y el `digest` SHA-256 de cada activo devuelto por la API con §3; publicar sólo si coinciden todos |

## 5. Texto propuesto de la etiqueta anotada `v1.2.3`

Patrón de `v1.2.2`. Los campos entre `<…>` se completan en la operación de publicación:

```text
GeoCeDG 1.2.3 — DXF References, B-splines and Batch Import
Author-designated version date: <2026-12-01 or the date the author designates>
Stabilization and distribution release of the published maintenance line (BSpline, DXF references, exact conversion and approximation, batch import with one Undo step); approved by the author on <date>.
Technical candidate: 503994b68553940b33b800d0281214eedbbfe8e6
Technical tree: 3408f843952cd2f40f0c071e47de916dc2429521
Published commit: <P> (documentary-only descendant of the candidate, with the release records, the approval record and the publication authorization record)
Published tree: <tree of P>
Candidate verification: STATIC verification-598eed3db8414b618b04473cdde0529b, INFRA_UNIT verification-944d1391aa2649908cbfb95f67943da8, PHASE PRE-G9B-R6-PLUS-G verification-61d4d2401f134f05931c23279a797514, PHASE PRE-G9B-CU9 verification-a6147e4cf2cc4c1c9b1dd8082c09073b, INTEGRATION verification-674e4fb830274439a6bc134a291f5676 and PACKAGING verification-534e1e6ca4a543b495556fee0ab96a6e, ACCEPTED / COMPLETE. Published commit: STATIC <run> ACCEPTED / COMPLETE; documentary-descendant DOCUMENTARY_ONLY.
FINAL NOT EXECUTED — CORE + FOCUSED (verification-levels.md); <author decision record>.
Binary distribution: Windows x64, PROFILE NC only.
```

No se crea la etiqueta en R3: su destino `P` todavía no existe y crearla sobre `T` o sobre este
descendiente generaría ambigüedad con el commit que se publicará.

## 6. Relación entre commits, árboles, binarios y hashes

| Elemento | Identidad | Regla |
|---|---|---|
| Candidato técnico `T` | `503994b6…` / árbol `3408f843…` | fuente de los binarios: `build-manifest.json` `source_revision` = `T`; procedencia `CLEAN` en `desktop.jar` |
| Binarios NC | §3 | inmutables. Cualquier cambio de código, configuración, versión, fecha o toolchain obliga a reconstruir y a volver a la puerta de R2; los hashes de §3 nunca se actualizan en silencio |
| Descendientes documentales (R3, R4, R5, aprobación, autorización) | posteriores a `T` | sólo documentos; `documentary-descendant.ps1 -TechnicalCommit T` debe dar `DOCUMENTARY_ONLY` para cada uno |
| Commit publicado `P` | último descendiente documental, con la autorización de publicación | destino de `main` y de la etiqueta `v1.2.3`; su árbol difiere del de `T` sólo en documentos |

## 7. Procedimiento exacto de publicación y comprobación posterior

Requiere la autorización expresa del autor, después de R4 y R5, que nombre `P` y su árbol.
Procedimiento de `AGENTS.md` §8.1 y precedente 1.2.2:

1. **Comprobación de identidad R3.** `T` = `503994b6…` y árbol `3408f843…`; `T` es antecesor de `P`;
   `documentary-descendant.ps1 -TechnicalCommit T -DocumentCommit P` = `DOCUMENTARY_ONLY`. Recalcular
   el SHA-256 de los nueve activos de §3 en `artifacts/packaging/windows-1.2.3-nc-candidate/` y
   comprobar que coinciden con §3 y con `SHA256SUMS.txt`; `build-manifest.json` con `source_revision` =
   `T`, versión 1.2.3 y la fecha de versión designada. Si la fecha designada no es `2026-12-01`, el
   procedimiento se detiene: hay que reconstruir y volver a R2.
2. **Registros.** Registro de aprobación (§1) y registro de autorización de publicación con la
   instrucción literal y la auditoría previa, en descendientes documentales; el último es `P`. `STATIC`
   sobre `P`.
3. **Base remota.** `git ls-remote origin refs/heads/main`; reconciliar `origin/main`; registrar la base;
   comprobar que `origin/main` es antecesor de `P` y que los worktrees de `P` y de `main` están limpios.
4. **Promoción.** Volver a leer el `main` remoto y detenerse si cambió; avance rápido no forzado de
   `main` local a `P` en el checkout principal; confirmar la base justo antes de `git push origin main`;
   registrar las líneas de omisión de reglas; comprobar que remoto, `origin/main` y local resuelven a
   `P` y a su árbol. Si el servidor rechaza el push, registrar la respuesta y detenerse.
5. **Etiqueta.** `git tag -a v1.2.3 P` con el texto de §5; `git push origin v1.2.3`; comprobar el
   objeto de etiqueta remoto y su destino.
6. **GitHub Release.** Crear el borrador de §4 sobre `v1.2.3`, subir los nueve activos, leer de la API
   tamaño y `digest` de cada uno y compararlos con §3; publicar sólo si coinciden todos.
7. **Registro posterior.** `docs/releases/v1.2.3.release.json` (esquema
   `tools/book/schemas/release-record.schema.json`, campos de `v1.2.2.release.json`), entrada y filas de
   cabecera del roadmap; `STATIC`; avance rápido de `main` con autorización.
8. **Auditoría.** `artifacts/agent/geocedg-1.2.3-publication-audit/` con las salidas de cada paso y
   `SHA256SUMS`.

Comprobación posterior: la release es pública y `latest`; los nueve activos descargados de GitHub
tienen los SHA-256 de §3; `v1.2.3` resuelve a `P`; `main` = `origin/main` = remoto = `P` (o su
registro posterior).

## 8. Ficha de continuación para R4 y R5

| Tema | Contenido |
|---|---|
| Candidato que se conserva | `T` `503994b6…` y la línea `release/geocedg-1.2.3` (R1: `4a4013db`, `a4c5f749`, `T`; R3: el descendiente documental con este expediente). Nada se reescribe |
| Ramas y worktrees que no se pueden eliminar antes de publicar | `release/geocedg-1.2.3` y su worktree `GeoCeDG-wt-1-2-3`; `release/geocedg-1.2.3-p0` (`9daf427b`), contenida en la anterior; `main` intacto en `b834585f`; además las conservaciones del plan operativo P0 §8.2 (CU7, `feature/g9u1-*`, `phase/post-e3-*`, `wip/*`, investigación S6) |
| Evidencia que se conserva | checkout principal: `artifacts/packaging/windows-1.2.3-nc-candidate/` (los binarios congelados) y `artifacts/agent/geocedg-1.2.3-release-evidence/`; los directorios `artifacts/agent/geocedg-1.2.3-*-503994b6` del worktree de release (copiados en la evidencia); las conservaciones permanentes ya ordenadas (`interop-evidence-archive`, `interop-publication-a59f1faf`, `global-worktree-cleanup-2026-11-29`, paquetes 1.2.x publicados) |
| Documentos que actualizar después de 1.2.3 | `docs/releases/v1.2.3.release.json`; filas de cabecera del roadmap («Versión publicada y `main`», «Última fase cerrada», «Siguiente puerta»); ficha de traspaso al libro (registro de estado P0 §8) con la identidad publicada; inventario de deudas con las observaciones de este expediente; nombres de etapas del plan operativo P0 (sustituidos por la secuencia del autor, registro R1 §2) |
| R4 (roadmap) | consolidar el backlog: endurecimiento de pruebas de DXF-BATCH (D-P0-1), D-PKG-VERIFY residual (BT-74, D-P0-9), observación de la carga de arranque (registro del candidato §8), texto de ayuda de Importar referencia DXF…, D-MEM-PHYS, D-O9, D-CU2, deudas de la ola anterior; sin autorizar incrementos |
| R5 (limpieza) | inventario completo inmediatamente antes; además de lo previsto en el plan operativo P0 §8.2: carpetas temporales de las sondas de este release (`%TEMP%\g123s\*`, carpetas de Windows Sandbox en el scratchpad), los `GeoGebraUndoInfo*.ggb` de pruebas en `%TEMP%`, el stash `o1b-docs-during-static-*`; nunca borrar evidencia, ramas contenidas ni worktrees sin la regla de `AGENTS.md` §2.1 y la aprobación por elemento |
| G9B | `DESIGNED — NOT AUTHORIZED`. Dependencias registradas: expediente de entrada E.5 (aplazado, D-P0-5), contrato de primitivas D-123-6, trabajo CU7 no publicado y la prioridad del autor por el libro |
| Condición de reanudación | la instrucción de publicación debe comprobar que los artefactos de R3 siguen siendo idénticos (§3) y que la referencia final apunta a un descendiente documental de `T` |

## 9. Decisiones reservadas al autor

Las del [registro del candidato](geocedg_1_2_3_release_candidate_record.md) §9, que este expediente no duplica. La publicación en sí (§7) exige además una autorización separada que nombre `P` y su árbol.
