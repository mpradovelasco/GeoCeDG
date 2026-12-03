# GeoCeDG 1.2.4 — Expediente de publicación

```text
GEOCEDG 1.2.4 PUBLICADA (2026-12-03T11:27:08Z) — main = P afbfedb8 — v1.2.4 → T2 b1cdd454 — release https://github.com/mpradovelasco/GeoCeDG/releases/tag/v1.2.4
selfApproved = false. Este expediente prepara la publicación; la ejecuta sólo tras la confirmación exacta del autor.
Candidato técnico T2 = b1cdd454b44da1214c3e0b370e15b5e5c859fa4e (árbol bbc8b3c8f72ec098cade260d556f58601682e4df)
Etiqueta futura v1.2.4 → T2. main avanzará a un descendiente documental P de T2.
```

| Campo | Valor |
|---|---|
| Carácter | Preparación local y auditable de la publicación de GeoCeDG 1.2.4, con el mecanismo del cierre de 1.2.3 ([expediente de 1.2.3](geocedg_1_2_3_publication_dossier.md)) |
| Resultados y evidencia | [registro del candidato](geocedg_1_2_4_release_candidate_record.md), §22 para `T2` |
| Aprobación y autorización | [registro de la aprobación autoral](geocedg_1_2_4_author_approval_record.md), 2026-12-03 |
| Publicación | ejecutada el 2026-12-03 tras la confirmación exacta del autor: [registro de publicación](geocedg_1_2_4_publication_record.md) y [registro de release](../releases/v1.2.4.release.json). Las notas publicadas incorporan la precisión terminológica del autor sobre la máscara 2 del código de grupo 70 (registro de publicación §3); §2 conserva el texto ratificado en `P` |

## 1. Registro de aprobación autoral

[Registro de la aprobación autoral](geocedg_1_2_4_author_approval_record.md): aprobación literal del autor, smoke
autoral y RA-1 satisfactorios según el autor, identidades comprobadas y lo que queda pendiente.

## 2. Notas de la versión (propuestas para ratificación conjunta)

Título de la release: `GeoCeDG 1.2.4` (decisión del autor). Cuerpo bilingüe, inglés seguido de español, como en 1.2.3:
§2.1, una línea `---` y §2.2. Copias en `artifacts/agent/geocedg-1.2.4-publication/` del checkout principal:
`release-notes-en.md` (SHA-256 `fdf1091f85846387ac3091f2ced7e272ca8da2b93429dafebe6e3a1a2e6a8d95`), `release-notes-es.md` (`150210a126cefffec892ae0231747c3a3391a6f4ac0e75a6683cf93881ae4174`) y el cuerpo
`release-body.md` (`3389862aa8f9a53dff001374539a41eef11af87a4e049df4b7c2e8e974e5fd0e`). Parten de la propuesta del registro del candidato (anexo A) con estos
cambios: valor 2 del grupo 70 en lugar de «bit 2»; la verificación autosuficiente; la frase explícita de que no se
admiten representaciones periódicas generales no ancladas; formato de encabezados de 1.2.3. Las deudas internas del
proyecto no se trasladan a las notas.

### 2.1 English

```markdown
# GeoCeDG 1.2.4

GeoCeDG 1.2.4 is available for Windows x64 under **PROFILE NC (Non-Commercial)**. Its version date is 2026-12-02.

It is a corrective maintenance release of GeoCeDG 1.2.3.

## New in 1.2.4

- **More closed DXF splines are accepted.** A `SPLINE` that sets the DXF "periodic" flag (value 2 in group 70) is now imported when its data describe a closed clamped curve: the first and last knots are repeated as the degree requires, and the first and last control points are identical, coordinate by coordinate. This covers closed splines saved again by AutoCAD, such as the flag combinations `70 = 15` (rational) and `70 = 11` (polynomial), and closed splines that AutoCAD writes in clamped form. The data are kept exactly as they are in the file, and the reference behaves like any other closed reference: management, conversion, approximation, batch import and DXF export.
- **Locus V2 intersections and isolated evaluation failures.** When a Locus V2 cannot be evaluated at one isolated sample inside a part whose existence is certified, the intersection now continues with a nearby valid sample of the same interval instead of stopping there. Roots that 1.2.3 could miss in that situation, for example next to the seam of a closed locus, are found. The result says so with the diagnostic *sample recovered*; neither the certification rules nor any tolerance change.
- **Self-contained verification.** The reference models used by the automated verification are now part of the source repository, so the published source can be verified without files kept elsewhere.

## Compatibility

- Documents created with GeoCeDG 1.2.3 open in 1.2.4 without conversion, and documents saved by 1.2.4 keep the 1.2.3 format.
- A DXF file that 1.2.3 refused because of the periodic flag can now give references. A document with such references opens in 1.2.3 as well, because the stored reference format does not change.
- The DXF export of a reference writes its own flags (9, or 13 when rational), so an exported reference never carries the periodic flag.
- An intersection result can now contain a root that 1.2.3 omitted.
- The MSI and EXE installers both upgrade an existing 1.2.3 installation and leave a single installed version. Both upgrades were tested in an isolated Windows Sandbox, where a document created with 1.2.3 was then reopened in 1.2.4 through the file association.

## Known limitations

- DXF splines that set the periodic flag but whose knots are not clamped, or whose first and last control points are not exactly identical, are still rejected as unsupported periodic splines. Closure is never inferred from nearly equal points. GeoCeDG does not support general unclamped periodic representations.
- Approximation does not keep rational weights: the result is a polynomial B-spline within the declared tolerance. It is not native NURBS.
- Only 2D `SPLINE` entities are imported. Other DXF entities are not imported, and approximations are not updated if the reference changes.
- References are read-only and cannot be selected, snapped to or used by tools.
- A user tool or document macro named `BSpline`, in any combination of upper and lower case, hides the native `BSpline` command. This follows the name resolution of custom tools inherited from GeoGebra.
- The batch import admits a batch only when the estimated memory is clearly available, and its duration estimate was calibrated on one workstation. Its final phase cannot be cancelled; use Undo after it ends. A batch is refused while the Construction Protocol is playing.
- In documents with a very long Construction Protocol (about 13,600 rows), adding, renaming or deleting an object takes about 4 s.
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

GeoCeDG 1.2.4 is distributed for **non-commercial use**, including education, academic study and research, subject to the applicable component licenses and notices.

The distributed application contains components governed by different licenses. The complete binary distribution must not be interpreted as being licensed exclusively under EUPL-1.2.

Please consult the [GeoCeDG PROFILE NC licensing information](https://github.com/mpradovelasco/GeoCeDG/blob/v1.2.4/docs/licensing/geocedg_profile_nc.md) and the legal notices included with the distribution.

Commercial distribution is not authorized.

GeoCeDG is an independent project based on GeoGebra. It is not an official GeoGebra product and is not endorsed by GeoGebra GmbH.
```

### 2.2 Español

```markdown
# GeoCeDG 1.2.4 (español)

GeoCeDG 1.2.4 está disponible para Windows x64 bajo **PROFILE NC (no comercial)**. Su fecha de versión es 2026-12-02.

Es una versión de mantenimiento correctivo de GeoCeDG 1.2.3.

## Novedades de 1.2.4

- **Se admiten más splines DXF cerradas.** Una entidad `SPLINE` que activa el indicador DXF «periódica» (valor 2 del grupo 70) se importa ahora cuando sus datos describen una curva cerrada anclada: los primeros y los últimos nudos se repiten como exige el grado, y el primer y el último punto de control son idénticos, coordenada a coordenada. Esto incluye las splines cerradas que AutoCAD vuelve a guardar, como las combinaciones de indicadores `70 = 15` (racional) y `70 = 11` (polinómica), y las splines cerradas que AutoCAD escribe en forma anclada. Los datos se conservan exactamente como figuran en el archivo, y la referencia se comporta como cualquier otra referencia cerrada: gestión, conversión, aproximación, importación por lotes y exportación DXF.
- **Intersecciones de Locus V2 y fallos aislados de evaluación.** Cuando un Locus V2 no puede evaluarse en una muestra aislada dentro de una parte cuya existencia está certificada, la intersección continúa ahora con una muestra válida cercana del mismo intervalo, en lugar de detenerse ahí. Se encuentran raíces que 1.2.3 podía omitir en esa situación, por ejemplo junto a la costura de un lugar cerrado. El resultado lo indica con el diagnóstico *muestra recuperada*; no cambian las reglas de certificación ni ninguna tolerancia.
- **Verificación autosuficiente.** Los modelos de referencia que usa la verificación automática forman parte ahora del repositorio fuente, de modo que el código publicado puede verificarse sin archivos conservados en otro lugar.

## Compatibilidad

- Los documentos creados con GeoCeDG 1.2.3 se abren en 1.2.4 sin conversión, y los documentos que guarda 1.2.4 mantienen el formato de 1.2.3.
- Un archivo DXF que 1.2.3 rechazaba por el indicador periódico puede dar ahora referencias. Un documento con esas referencias también se abre en 1.2.3, porque el formato guardado de las referencias no cambia.
- La exportación DXF de una referencia escribe sus propios indicadores (9, o 13 si es racional), de modo que una referencia exportada nunca lleva el indicador periódico.
- Un resultado de intersección puede contener ahora una raíz que 1.2.3 omitía.
- Los instaladores MSI y EXE actualizan una instalación existente de 1.2.3 y dejan una única versión instalada. Ambas actualizaciones se ensayaron en un Windows Sandbox aislado, donde un documento creado con 1.2.3 se reabrió después en 1.2.4 mediante la asociación de archivos.

## Limitaciones conocidas

- Las splines DXF que activan el indicador periódico pero cuyos nudos no están anclados, o cuyo primer y último punto de control no son exactamente idénticos, se siguen rechazando como splines periódicas no admitidas. El cierre nunca se deduce de puntos casi iguales. GeoCeDG no admite representaciones periódicas generales no ancladas.
- La aproximación no conserva los pesos racionales: el resultado es una B-spline polinómica dentro de la tolerancia declarada. No es NURBS nativa.
- Solo se importan entidades `SPLINE` 2D. Las demás entidades DXF no se importan, y las aproximaciones no se actualizan si cambia la referencia.
- Las referencias son de solo lectura: no se pueden seleccionar, no admiten atracción y las herramientas no las usan.
- Una herramienta de usuario o una macro de documento llamada `BSpline`, con cualquier combinación de mayúsculas y minúsculas, oculta el comando nativo `BSpline`. Se debe al mecanismo de resolución de nombres de herramientas personalizadas heredado de GeoGebra.
- La importación por lotes solo admite un lote cuando la memoria estimada está claramente disponible, y su estimación de duración se calibró en un único equipo. Su fase final no se puede cancelar; use Deshacer cuando termine. Un lote se rechaza mientras se reproduce el Protocolo de construcción.
- En documentos con un Protocolo de construcción muy largo (unas 13 600 filas), añadir, renombrar o borrar un objeto tarda unos 4 s.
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

GeoCeDG 1.2.4 se distribuye para **uso no comercial**, incluidos la enseñanza, el estudio académico y la investigación, con sujeción a las licencias y avisos de sus componentes.

La aplicación distribuida contiene componentes regidos por licencias distintas. La distribución binaria completa no debe interpretarse como licenciada exclusivamente bajo EUPL-1.2.

Consulte la [información de licencias de GeoCeDG PROFILE NC](https://github.com/mpradovelasco/GeoCeDG/blob/v1.2.4/docs/licensing/geocedg_profile_nc.md) y los avisos legales incluidos en la distribución.

La distribución comercial no está autorizada.

GeoCeDG es un proyecto independiente basado en GeoGebra. No es un producto oficial de GeoGebra ni está respaldado por GeoGebra GmbH.
```

## 3. Inventario exacto de artefactos

Nueve activos, patrón de 1.2.3, construidos desde `T2` con perfil NC. Origen:
`artifacts/packaging/windows-1.2.4-nc-candidate-r1/` del checkout principal (copia verificada de la salida del
worktree de integración). Recomprobados el 2026-12-03 sin diferencias.

| Activo | Bytes | SHA-256 |
|---|---|---|
| `GeoCeDG-1.2.4-windows-x64-nc.zip` | 106 626 260 | `b6d7bcdcb83f151aa2881ed75b6ab3fd1f2ae2034b6b037ccb74cc5971c58a48` |
| `GeoCeDG-1.2.4-windows-x64-nc.msi` | 99 982 894 | `54c5535b85ff91853ccb26b1ebf764a519a4bf06540deb18846c442e59a3ae59` |
| `GeoCeDG-1.2.4-windows-x64-nc.exe` | 100 556 288 | `c7c9919562eb6f15b9f42fb0b84d64d9088854e02158a300c3e9861a31be0956` |
| `SHA256SUMS.txt` | 689 | `cee1163a35547ed104361e1a156b18dbf2e23e6d6807856db931f26da3556e94` |
| `app-image.SHA256SUMS.txt` | 46 123 | `39864672bbe40b935fa76b0f4af857baaa7c9f8545c652c29fd2c9553bc03223` |
| `build-manifest.json` | 6 943 | `488d7ff3366a8c8c2c92cf0461dc1d593eaaecdfe7c607b2b8dedde52146ecc8` |
| `geocedg-windows.cdx.json` | 161 462 | `0949f8a4c7234c66d7224124a9360d3cbff9bd459ed3cb29f9264fa261d81348` |
| `resolved-runtime-components.json` | 51 525 | `66cddeb1136478ff810cabd17e6587d24c321e33009cc16ae5763f22772db170` |
| `NC_DISTRIBUTION_NOTICE.txt` | 1 847 | `eea919bb716b916b84a8768ec61b0d70068e4fd1bd1cef1b4d5f0b8794856281` |

`NC_DISTRIBUTION_NOTICE.txt` es el aviso de `app-image/GeoCeDG/app/`, idéntico al de 1.2.3. La app-image no se publica
como activo independiente: su contenido está en el ZIP (433 ficheros, verificados contra `app-image.SHA256SUMS.txt`).
Los paquetes de `T` (`windows-1.2.4-nc-candidate/`) no se publican.

## 4. Contenido de la GitHub Release

| Campo | Valor |
|---|---|
| Etiqueta | `v1.2.4`, anotada, sobre `T2` `b1cdd454b44da1214c3e0b370e15b5e5c859fa4e` |
| Título | `GeoCeDG 1.2.4` |
| Cuerpo | `release-body.md` (§2.1, `---`, §2.2) |
| Tipo | release normal, no preliminar, marcada como `latest` |
| Activos | los nueve de §3, con esos nombres exactos |
| Creación | primero como borrador; comparar nombre, tamaño y `digest` SHA-256 de cada activo devuelto por la API con §3; publicar sólo si coinciden todos |

## 5. Texto de la etiqueta anotada `v1.2.4`

Mensaje en inglés, patrón de `v1.2.3`: identifica el perfil NC y el commit documental `P`. `<P>` y `<tree of P>` se
completan en la publicación. Sus líneas no empiezan por `Commit:` ni `Tree:`.

```text
GeoCeDG 1.2.4
Author-designated version date: 2026-12-02
Corrective maintenance release of GeoCeDG 1.2.3 (closed clamped DXF splines that set the periodic flag, Locus V2 intersection recovery of isolated evaluation failures, self-contained verification inputs); candidate approved by the author on 2026-12-03.
Tagged commit: b1cdd454b44da1214c3e0b370e15b5e5c859fa4e (technical candidate T2, source_revision of the published packages)
Tagged tree: bbc8b3c8f72ec098cade260d556f58601682e4df
Candidate verification: FINAL verification-0b5c3418747542138314c863a8951399 ACCEPTED / COMPLETE (45/45 contracts, receipt 22cec0dfabdc460d1fe69c82a959574b106408d64cca96d68dc1b0f488cebd74); STATIC verification-7e41170f19f344649f6fb77fb9de23df, INFRA_UNIT verification-097f486b0da247ebac1710062f972fd6, WORKSTATION verification-9e447bbcabf54622a7fdb229bb9b184b and PACKAGING verification-300ed4264ff34724995d9341040fd30c, ACCEPTED / COMPLETE.
Approval and publication authorization records: documentary-only descendant P = <P> (tree <tree of P>), promoted to main; the release record follows in a later documentary commit.
Binary distribution: Windows x64, PROFILE NC only.
```

## 6. Relación entre commits, árboles, binarios y hashes

| Elemento | Identidad | Regla |
|---|---|---|
| Candidato técnico `T2` | `b1cdd454…` / árbol `bbc8b3c8…` | fuente de los binarios (`source_revision`, procedencia `CLEAN`); recibo `FINAL` aceptado. **Destino de `v1.2.4`** ([política de identidad de release](../releases/README.md)) |
| Candidato técnico anterior `T` | `61aff08c…` | superado por `T2`; sus paquetes y su primera campaña `FINAL` quedan como evidencia histórica |
| Binarios NC | §3 | inmutables; no se reconstruyen (anexo A del registro de aprobación) |
| `D2` y `P` | descendientes documentales de `T2` | `documentary-descendant.ps1 -TechnicalCommit T2` = `DOCUMENTARY_ONLY`; `P` es el destino de `main` y no lleva etiqueta |

## 7. Procedimiento exacto de publicación y comprobación posterior

0. **Confirmación exacta.** El autor confirma `T2` y `P` (SHA y árbol completos) y ratifica las notas de §2.
1. **Comprobación de identidad.** `T2` y su árbol; `T2` antecesor de `P`; `DOCUMENTARY_ONLY`; SHA-256 de los nueve
   activos frente a §3 y `SHA256SUMS.txt`; `build-manifest.json` con `source_revision` = `T2`, versión `1.2.4` y
   fecha `2026-12-02`.
2. **Base remota.** `git ls-remote origin refs/heads/main`; reconciliar `origin/main`; comprobar que es antecesor de `P`
   y que los worktrees de `P` y de `main` están limpios.
3. **Promoción.** Releer el `main` remoto y detenerse si cambió; avance rápido no forzado de `main` local a `P` en el
   checkout principal; confirmar la base justo antes de `git push origin main`; comprobar que remoto, `origin/main` y
   local resuelven a `P` y a su árbol. Si el servidor rechaza el push, registrar la respuesta y detenerse.
4. **Etiqueta sobre `T2`.** `git tag -a v1.2.4 b1cdd454b44da1214c3e0b370e15b5e5c859fa4e` con el texto de §5; comprobar
   `v1.2.4^{commit}` = `T2`, `v1.2.4^{tree}` = `bbc8b3c8…` y que `T2` es antecesor de `main`;
   `git push origin refs/tags/v1.2.4`; comprobar con `git ls-remote` el objeto remoto y su commit pelado.
5. **GitHub Release.** Borrador de §4 sobre `v1.2.4`; subir los nueve activos; comparar nombre, tamaño y `digest` con
   §3; publicar como estable y `latest` sólo si coinciden todos.
6. **Auditoría remota anónima.** Descarga sin credenciales de los activos y comprobación de sus SHA-256; lectura anónima de
   la release, de la etiqueta y de `main`.
7. **Registro posterior** (candidato documental único `Q`, con su autorización exacta): `docs/releases/v1.2.4.release.json`
   (esquema `tools/book/schemas/release-record.schema.json`) con `tag`, `commit` y `tree` de `T2`, objeto de
   etiqueta, verificaciones, activos y fecha real; registro de publicación; roadmap y deudas; comprobación de sólo
   lectura del puente técnico-editorial con `PUBLIC_RELEASE:v1.2.4`.
8. **Bundles definitivos** sobre el `main` pospublicación, con los mecanismos canónicos.

Se preservan todas las etiquetas, releases y activos históricos; sin force-push ni cambios de protección de ramas.

## 8. Decisiones reservadas al autor

Las del [registro de aprobación](geocedg_1_2_4_author_approval_record.md) §4. Para publicar sólo falta la confirmación
exacta de §7, paso 0.