# GeoCeDG 1.2.3 — Expediente de prepublicación (R3, revisado en R4)

```text
GEOCEDG 1.2.3 PUBLICADA (2026-12-02T13:34:05Z) — main = P 2b1df18d — v1.2.3 → T 503994b6 — release https://github.com/mpradovelasco/GeoCeDG/releases/tag/v1.2.3
selfApproved = false. Este expediente prepara la publicación; no la autoriza ni la ejecuta.
Candidato técnico T = 503994b68553940b33b800d0281214eedbbfe8e6 (árbol 3408f843952cd2f40f0c071e47de916dc2429521)
Etiqueta futura v1.2.3 → T (decisión del autor, 2026-12-01). main podrá avanzar a un descendiente documental P de T.
```

| Campo | Valor |
|---|---|
| Carácter | Preparación íntegra, local y auditable de la futura publicación de GeoCeDG 1.2.3 (R3.2 de la instrucción del 2026-12-01), revisada en R4 con las decisiones del autor. Las propuestas que quedan se marcan como tales |
| Resultados y evidencia | [registro del candidato](geocedg_1_2_3_release_candidate_record.md) |
| Aprobación | [registro de la aprobación autoral](geocedg_1_2_3_author_approval_record.md), 2026-12-02 |
| Publicación | [registro de publicación](geocedg_1_2_3_publication_record.md) y [registro de release](../releases/v1.2.3.release.json): ejecutada con el procedimiento de §7 el 2026-12-02 |
| Orden fijado por el autor | `R1 → R2 → R3 → R4 → R5 → publicación de 1.2.3 en GitHub → transición al libro` |

| Revisión | Commit | Cambio |
|---|---|---|
| R3 | `959662811b41fb43a1bc06612cccb6990ed62f79` | expediente original: propuesta de aprobación, notas propuestas, inventario, release, etiqueta sobre el último descendiente documental `P`, procedimiento, ficha R4/R5 |
| R4 (2026-12-02) | `9a98de71c599e9148111cd5fc42bd7408811bcc0` | §1 remite al registro de aprobación; §2 lleva las notas aprobadas por el autor; §4–§7 ponen la etiqueta sobre `T` y `main` sobre `P`; §8 y §9 remiten a los registros R4 y R5 y a las decisiones pendientes. El texto R3 sigue en `D` y en la evidencia `geocedg-1.2.3-release-docs-static-95966281` |
| Publicación (2026-12-02) | descendiente documental de R5 `217838fb` (lo informa la entrega del coordinador) | decisiones de la [autorización de publicación](geocedg_1_2_3_publication_authorization_record.md): título `GeoCeDG 1.2.3`, cuerpo bilingüe (inglés y después español), K15 y DT-2 en las limitaciones; §5 y §7 con la puerta de confirmación del SHA exacto de `P` |

## 1. Registro de aprobación autoral

Creado en R4: [registro de la aprobación autoral](geocedg_1_2_3_author_approval_record.md), con el
texto literal del autor (aprobación del 2026-12-02 y decisiones del 2026-12-01). La propuesta de R3 que
ocupaba esta sección queda sustituida por ese registro.

## 2. Notas de la versión (aprobadas por el autor)

El autor aprobó el 2026-12-01 las notas EN/ES con tres retoques: actualización desde 1.2.2 ensayada con
MSI frente a instalación limpia y desinstalación con EXE, descripción sencilla de OBS-123-1 y alcance de
D-O9 ([registro de aprobación](geocedg_1_2_3_author_approval_record.md), anexo C, apartado 4). Los textos
siguientes son los aprobados, idénticos a `artifacts/agent/geocedg-1.2.3-author-decisions/release-notes-en.md`
(SHA-256 `eeabe0e8fb7e81aa87cc9d94b916ab269e89f852ac79035b40e8934c7ec97e56`) y `release-notes-es.md` (SHA-256 `f24eead59ccd0e989d3cc69595d64ca8b616949d6546ac81cba95f21e4ab561a`) del checkout
principal. La descripción técnica completa de OBS-123-1 sigue en el registro del candidato §8.

El 2026-12-02 el autor decidió el título `GeoCeDG 1.2.3` y un cuerpo bilingüe, inglés seguido de español, y
aceptó K15 y DT-2 como limitaciones conocidas que deben figurar en las notas
([autorización de publicación](geocedg_1_2_3_publication_authorization_record.md)). Los textos siguientes son las
notas aprobadas con esos cambios: el encabezado pasa a `GeoCeDG 1.2.3` y se añaden dos limitaciones. K15 se ha
verificado contra su evidencia original ([candidato A2](pre_g9b_maint_a2_candidate_report.md) §5 y
[decisión A2](pre_g9b_maint_a2_author_decision_record.md) §2), y DT-2 reproduce el texto del autor. Copias en
`artifacts/agent/geocedg-1.2.3-r4-r5/release-notes-en-final.md` (SHA-256 `c519016b610782160476a14f8772aaac3a1a7ecd9a936ec495e081c85163e335`) y
`release-notes-es-final.md` (`14c50fedd2a26bf4912ef633e0af489654e062701e439e5dbf8dc92c21a96128`). El cuerpo de la release es
`release-body.md` (`c0069e3d952282f94f0ab95177b3166e7302cfc4604d1401f086ea7ad9e6ce63`): §2.1, una línea `---` y §2.2 con el
encabezado `GeoCeDG 1.2.3 (español)`.

### 2.1 English

```markdown
# GeoCeDG 1.2.3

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

- Documents created with GeoCeDG 1.2.2 open in 1.2.3 without conversion.
- The MSI installer upgrades an existing 1.2.2 installation; this upgrade was tested. The EXE installer was tested for a new installation and its uninstallation; an upgrade with the EXE was not tested.
- A length that 1.2.2 showed as a number can now appear as undefined, when the stricter jump detection no longer certifies it.
- GeoCeDG 1.2.2 and earlier versions do not keep DXF references and cannot open documents that contain `BSpline` curves.

## Known limitations

- Approximation does not keep rational weights: the result is a polynomial B-spline within the declared tolerance. It is not native NURBS.
- Only 2D `SPLINE` entities are imported. Other DXF entities are not imported, and approximations are not updated if the reference changes.
- Certain closed `SPLINE` entities saved again by AutoCAD, which carry the flag combination `70 = 15`, are not accepted by the current DXF importer.
- References are read-only and cannot be selected, snapped to or used by tools.
- A user tool or document macro named `BSpline`, in any combination of upper and lower case, hides the new native `BSpline` command. This follows the name resolution of custom tools inherited from GeoGebra. A saved tool library that contains such a tool can no longer be read, although its stored data do not change. Documents that already contain such a macro open as before.
- The batch import admits a batch only when the estimated memory is clearly available. On some workstations it can refuse batches that would have fitted. Its duration estimate was calibrated on one workstation.
- The final phase of a batch cannot be cancelled. Use Undo after it ends.
- A batch is refused while the Construction Protocol is playing.
- In documents with a very long Construction Protocol (about 13,600 rows), adding, renaming or deleting an object takes about 4 s, even with the Construction Protocol panel closed. Moving objects is not affected. The operations of the Construction Protocol itself were not measured.
- Some texts of the extended DXF dialog are shown in English.
- Opening certain documents directly from the file explorer can update some presentation attributes of hidden auxiliary objects. This does not affect the geometry, the values or the dependency relations of the model.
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
# GeoCeDG 1.2.3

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

- Los documentos creados con GeoCeDG 1.2.2 se abren en 1.2.3 sin conversión.
- El instalador MSI actualiza una instalación existente de 1.2.2; esa actualización se ha ensayado. El instalador EXE se ha ensayado en una instalación nueva y en su desinstalación; la actualización con el EXE no se ha ensayado.
- Una longitud que 1.2.2 mostraba como número puede aparecer ahora sin definir, cuando la detección de saltos más estricta ya no la certifica.
- GeoCeDG 1.2.2 y las versiones anteriores no conservan las referencias DXF y no pueden abrir documentos que contengan curvas `BSpline`.

## Limitaciones conocidas

- La aproximación no conserva los pesos racionales: el resultado es una B-spline polinómica dentro de la tolerancia declarada. No es NURBS nativa.
- Solo se importan entidades `SPLINE` 2D. Las demás entidades DXF no se importan, y las aproximaciones no se actualizan si cambia la referencia.
- Determinadas entidades `SPLINE` cerradas guardadas de nuevo por AutoCAD, que presentan la combinación de indicadores `70 = 15`, no son admitidas por el importador DXF actual.
- Las referencias son de solo lectura: no se pueden seleccionar, no admiten atracción y las herramientas no las usan.
- Una herramienta de usuario o una macro de documento llamada `BSpline`, con cualquier combinación de mayúsculas y minúsculas, oculta el nuevo comando nativo `BSpline`. Se debe al mecanismo de resolución de nombres de herramientas personalizadas heredado de GeoGebra. Una biblioteca de herramientas guardada que contenga una herramienta así deja de poder leerse, aunque sus datos guardados no cambian. Los documentos que ya contienen una macro así se abren como antes.
- La importación por lotes solo admite un lote cuando la memoria estimada está claramente disponible. En algunos equipos puede rechazar lotes que habrían cabido. Su estimación de duración se calibró en un único equipo.
- La fase final de un lote no se puede cancelar. Use Deshacer cuando termine.
- Un lote se rechaza mientras se reproduce el Protocolo de construcción.
- En documentos con un Protocolo de construcción muy largo (unas 13 600 filas), añadir, renombrar o borrar un objeto tarda unos 4 s, aunque el panel del Protocolo esté cerrado. Mover objetos no se ve afectado. Las operaciones propias del Protocolo de construcción no se han medido.
- Algunos textos del diálogo DXF ampliado se muestran en inglés.
- Al abrir determinados documentos directamente desde el explorador de archivos, pueden actualizarse algunos atributos de presentación de objetos auxiliares ocultos. Esto no afecta a la geometría, los valores ni las relaciones de dependencia del modelo.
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
salida del worktree de release). Recomprobados el 2026-12-02 sin diferencias.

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
| Etiqueta | `v1.2.3`, anotada, sobre el candidato técnico `T` `503994b68553940b33b800d0281214eedbbfe8e6` (decisión del autor; §6) |
| Título | `GeoCeDG 1.2.3` (decisión del autor, 2026-12-02) |
| Cuerpo | bilingüe: §2.1, `---` y §2.2 (`release-body.md`) |
| Tipo | release normal, no preliminar, marcada como `latest` |
| Activos | los nueve de §3, con esos nombres exactos |
| Creación | primero como borrador; comparar el tamaño y el `digest` SHA-256 de cada activo devuelto por la API con §3; publicar sólo si coinciden todos |

## 5. Texto propuesto de la etiqueta anotada `v1.2.3`

Patrón de `v1.2.2`, adaptado a la etiqueta sobre `T`. Los campos entre `<…>` se completan en la
operación de publicación:

```text
GeoCeDG 1.2.3
Author-designated version date: 2026-12-01
Stabilization and distribution release of the published maintenance line (BSpline, DXF references, exact conversion and approximation, batch import with one Undo step); candidate approved by the author on 2026-12-02.
Tagged commit: 503994b68553940b33b800d0281214eedbbfe8e6 (technical candidate T, source_revision of the published packages)
Tagged tree: 3408f843952cd2f40f0c071e47de916dc2429521
Candidate verification: STATIC verification-598eed3db8414b618b04473cdde0529b, INFRA_UNIT verification-944d1391aa2649908cbfb95f67943da8, PHASE PRE-G9B-R6-PLUS-G verification-61d4d2401f134f05931c23279a797514, PHASE PRE-G9B-CU9 verification-a6147e4cf2cc4c1c9b1dd8082c09073b, INTEGRATION verification-674e4fb830274439a6bc134a291f5676 and PACKAGING verification-534e1e6ca4a543b495556fee0ab96a6e, ACCEPTED / COMPLETE.
FINAL NOT EXECUTED — CORE + FOCUSED (verification-levels.md); not required by the author's decision of 2026-12-01.
Approval and publication authorization records: documentary-only descendant P = <P> (tree <tree of P>), promoted to main; the release record follows in a later documentary commit.
Binary distribution: Windows x64, PROFILE NC only.
```

La etiqueta se crea en el paso 5 de §7, después de la confirmación exacta de `P` y de la promoción de `main`.
Sus líneas no empiezan por `Commit:` ni `Tree:`, que el puente del libro contrastaría con el commit etiquetado.

## 6. Relación entre commits, árboles, binarios y hashes

| Elemento | Identidad | Regla |
|---|---|---|
| Candidato técnico `T` | `503994b6…` / árbol `3408f843…` | fuente de los binarios: `build-manifest.json` y `app/geocedg-distribution.json` con `source_revision` = `T`; procedencia `CLEAN` en `desktop.jar`; verificaciones aceptadas sobre `T`. **Destino de la etiqueta `v1.2.3`** ([política de identidad de release](../releases/README.md)) |
| Binarios NC | §3 | inmutables. Cualquier cambio de código, configuración, versión, fecha o toolchain obliga a reconstruir y a volver a la puerta de R2; los hashes de §3 nunca se actualizan en silencio |
| Descendientes documentales (R3, R4, R5, autorización de publicación) | posteriores a `T` | sólo documentos; `documentary-descendant.ps1 -TechnicalCommit T` debe dar `DOCUMENTARY_ONLY` para cada uno |
| Commit publicado `P` | último descendiente documental aprobado, con la autorización de publicación | destino de `main`; no lleva la etiqueta. `T` es antecesor de `P`, y su árbol difiere del de `T` sólo en documentos |

## 7. Procedimiento exacto de publicación y comprobación posterior

La instrucción del autor del 2026-12-02 autoriza la operación de publicación. `AGENTS.md` §8.1 y el prompt
canónico de verificación exigen que la promoción nombre el SHA exacto del candidato; como `P` se genera después
de esa instrucción, el paso 0 es una confirmación breve del autor que nombre el SHA y el árbol completos de `P`.

Procedimiento de `AGENTS.md` §8.1, precedente 1.2.2 y política de identidad de release:

0. **Confirmación exacta.** El autor confirma `P` (SHA y árbol completos) tras recibirlos del coordinador.

1. **Comprobación de identidad.** `T` = `503994b6…` y árbol `3408f843…`; `T` es antecesor de `P`;
   `documentary-descendant.ps1 -TechnicalCommit T -DocumentCommit P` = `DOCUMENTARY_ONLY`. Recalcular
   el SHA-256 de los nueve activos de §3 en `artifacts/packaging/windows-1.2.3-nc-candidate/` y
   comprobar que coinciden con §3 y con `SHA256SUMS.txt`; `build-manifest.json` con `source_revision` =
   `T`, versión `1.2.3` y fecha `2026-12-01`.
2. **Registros.** Registro de autorización de publicación con la instrucción literal y la auditoría
   previa, en un descendiente documental; el último es `P`. `STATIC` sobre `P` y
   `documentary-descendant` frente a `T`.
3. **Base remota.** `git ls-remote origin refs/heads/main`; reconciliar `origin/main`; registrar la base;
   comprobar que `origin/main` es antecesor de `P` y que los worktrees de `P` y de `main` están limpios.
4. **Promoción.** Volver a leer el `main` remoto y detenerse si cambió; avance rápido no forzado de
   `main` local a `P` en el checkout principal; confirmar la base justo antes de `git push origin main`;
   registrar las líneas de omisión de reglas; comprobar que remoto, `origin/main` y local resuelven a
   `P` y a su árbol. Si el servidor rechaza el push, registrar la respuesta y detenerse.
5. **Etiqueta sobre `T`.** `git tag -a v1.2.3 503994b68553940b33b800d0281214eedbbfe8e6` con el texto de
   §5; comprobar `git rev-parse v1.2.3^{commit}` = `T` y `v1.2.3^{tree}` = `3408f843…`, y que `T` es
   antecesor de `main`; `git push origin refs/tags/v1.2.3`; comprobar con `git ls-remote` el objeto de
   etiqueta remoto y su commit pelado.
6. **GitHub Release.** Crear el borrador de §4 sobre `v1.2.3`, subir los nueve activos, leer de la API
   tamaño y `digest` de cada uno y compararlos con §3; publicar sólo si coinciden todos.
7. **Registro posterior.** `docs/releases/v1.2.3.release.json` (esquema
   `tools/book/schemas/release-record.schema.json`, campos de `v1.2.2.release.json`) con `tag`, `commit`
   y `tree` de `T` y las seis verificaciones aceptadas sobre `T`; filas de cabecera y entrada del
   roadmap; `STATIC`; avance rápido de `main` con autorización. Antes de redactarlo, comprobar el
   registro contra el puente del libro ([ficha de transición](geocedg_1_2_3_book_transition_sheet.md) §3).
8. **Auditoría.** `artifacts/agent/geocedg-1.2.3-publication-audit/` con las salidas de cada paso y
   `SHA256SUMS`.

Comprobación posterior: la release es pública y `latest`; los nueve activos de GitHub tienen los
SHA-256 de §3; `v1.2.3` resuelve a `T` y a su árbol; `T` es antecesor de `main`; `main` = `origin/main`
= remoto = `P` (o su registro posterior).

## 8. Continuación de R4 y R5

R4 ejecutada: [registro R4](geocedg_1_2_3_r4_consolidation_record.md) (roadmap, deudas, política de
etiquetas, G9B, transición editorial). R5, en su alcance no destructivo:
[registro R5](geocedg_1_2_3_r5_operational_closure_record.md) (inventario, preservación, plan de
eliminaciones agrupado para autorización y estado de suspensión). La ficha R4/R5 que ocupaba esta sección en R3 sigue en `D`.

## 9. Decisiones reservadas al autor

Las del [registro de aprobación](geocedg_1_2_3_author_approval_record.md) §6 y §8 y las de la
[autorización de publicación](geocedg_1_2_3_publication_authorization_record.md), que este expediente no duplica.
Para publicar sólo falta la confirmación exacta de `P` (§7, paso 0).
