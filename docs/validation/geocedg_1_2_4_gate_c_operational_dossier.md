# GeoCeDG 1.2.4 — Puerta C: expediente de mantenimiento operativo

| Campo | Valor |
|---|---|
| Operación | Bloque C del ciclo de mantenimiento GeoCeDG 1.2.4 (instrucción del autor del 2026-12-02, «GeoCeDG 1.2.4 — DT-2, recuperación de la verificación y mantenimiento operativo»; [entrada del plan](../roadmap/geocedg_roadmap.md#2026-12-02--apertura-del-ciclo-de-mantenimiento-geocedg-124-p0)) |
| Estado | Candidato local. `selfApproved=false`. No publica, no etiqueta, no cambia la versión de producto y no construye paquetes. Un resultado técnico no equivale a aprobación del autor |
| Disposición final (2026-12-03) | Mantenimiento operativo (D-C1…D-C8) y política de bundles aprobados por el autor con el candidato técnico `T2` `b1cdd454` ([registro de la aprobación autoral](geocedg_1_2_4_author_approval_record.md)); los bundles definitivos se generan después de la publicación y no están resueltos todavía. Este expediente conserva su texto de candidato |
| Rama | `maintenance/geocedg-1.2.4-c-ops`, desde P0 `d1b87546558d18e175fe1f2ba7237d78e591195e` (base `Q` `0829c196019c6380e2384273cbc6807ea10628ae`) |
| Cabeza técnica | `95a665b4513e5d8c9aeb46d15aacff21b3096ae3` (árbol `f714120637c8ba1151e498bced6fa476705a7816`). Este expediente se añade encima como descendiente sólo documental |
| Evidencia | Directorio no versionado `artifacts/agent/geocedg-1.2.4-c/` del checkout principal, con `SHA256SUMS.txt` (§13) |
| Resultado | Cinco correcciones focales terminadas (C.2, C.3, C.4, C.6, C.7). C.1 queda bloqueada por una decisión normativa. C.5: candidato de validación `locus-v2` generado, verificado y reproducible; `bundle_source` queda bloqueado sólo por los presupuestos del catálogo (una generación diagnóstica con presupuestos explícitos pasa la verificación) y `bundle_knowledge` por BUNDLE-GEN-1 |

## 1. Resumen por acción

«Terminado» significa: cambio técnico hecho en el candidato local, con su verificación aplicable. No significa aprobado.

| Acción | Deuda | Estado | Identidad |
|---|---|---|---|
| C.1 | BUNDLE-GEN-1, evidencia `older-reader-1.2.2.out.txt` | **Bloqueada**: exige una política normativa de evidencias (§4). Propuesta presentada; no se ha cambiado nada | — |
| C.2 | BUNDLE-GEN-2, `.dxf`, y el bloqueo no registrado de tres `.tokens` | **Terminado** | `95a665b4` |
| C.3 | BUNDLE-GEN-3, `LayerManager.java` | **Terminado**: origen y autorización determinados; sólo registro | `8a5874b4` |
| C.4 | BUNDLE-GEN-4, 105 ficheros sin registrar | **Terminado** | `0864e320` |
| C.5 | Candidatos `bundle_source` y `bundle_knowledge` | **Parcial**: candidato `locus-v2` verificado y reproducible; `source` bloqueado por presupuestos (D-C4); `knowledge` por BUNDLE-GEN-1 (D-C1) (§5) | — (artefactos ignorados) |
| C.6 | ICONS-5-TEXT | **Terminado** | `fe73d206` |
| C.6 | BRAND-STATUS-TEXT | **Propuesta** (§6.1); no se ha cambiado nada | — |
| C.7 | TAG-POLICY | **Terminado** | `ba2981b1` |

## 2. Identidad del candidato

| Orden | Commit | Árbol | Ficheros (+/−) |
|---|---|---|---|
| 1 | `fe73d20694e8fdbcc7384c26f4503fecc42f77bd` C6 | `4505e3f35145de93ba36bb312db12c1fd721c723` | `assets-manifest.yml` (5/5), `verification-static-contracts.json` (1/1), `verification-registry.json` (1/1) |
| 2 | `ba2981b1f6060d02a7f8d16015cdf09587ffb3e4` C7 | `cd1a599f7e42e232d8de5db7167b845f51523014` | `geocedg/specs/packaging/windows-packaging.md` (9/0) |
| 3 | `8a5874b46f520f6e6ce0cb81e3562820c9e68068` C3 | `2317ea0b6fe1e6c6b6d6f656e27cf10cdf7f4d43` | `docs/upstream/modified-files.yml` (2/1) |
| 4 | `0864e32040baaa6b3620c1072f0875757d449850` C4 | `413610e263e4cfe07f610e8dcd714f2078e921b1` | `docs/upstream/modified-files.yml` (106/1) |
| 5 | `95a665b4513e5d8c9aeb46d15aacff21b3096ae3` C2 | `f714120637c8ba1151e498bced6fa476705a7816` | `tools/knowledge/knowledge-bundle.psm1` (3/1), `tools/knowledge/verify-knowledge-bundle.ps1` (3/1), `tools/knowledge/tests/knowledge-bundle.tests.ps1` (39/0) |

Diferencia total desde P0: 8 ficheros, 168 inserciones, 10 eliminaciones. No hay cambios en el código de producto, en las
pruebas Java, en los oráculos, en las tolerancias, en el catálogo de bundles, en las selecciones o inventarios de
verificación ni en `.gitattributes`. En el registro de verificación y en los contratos estáticos sólo cambian los dos pines
que C6 recalcula por el procedimiento canónico. Las 10 líneas
eliminadas de la diferencia acumulada son líneas sustituidas: siete en C6 (cinco valores y dos pines), la última entrada
previa del registro upstream, que gana una coma, y la última línea de cada tabla de extensiones de C2.

## 3. Cambios terminados

### 3.1 C.6 — ICONS-5-TEXT (`fe73d206`)

- **Autoridad.** El autor aprobó, en el [registro de aprobación de 1.2.3](geocedg_1_2_3_author_approval_record.md)
  (anexo C 2(b)), la redistribución en el perfil NC de los cinco iconos de U2-R1 y R6-plus-E2 como obra propia de clase
  CC-BY-4.0, y que el texto del manifiesto se actualizara después de 1.2.3 sin reconstruir 1.2.3.
- **Diferencia focal.** En `geocedg/resources/assets-manifest.yml`, los cinco valores de `redistribution_status` que
  decían «technical candidate pending author review» pasan a usar la fórmula de los demás iconos propios aprobados:
  «author-approved CC-BY-4.0 ordinary artwork». No cambia ningún otro campo. Se recalculan los pines:
  `verification-static-contracts.json` (manifiesto `9dd0a986` → `bf477877`, SHA-256 del texto canónico LF; el pin antiguo
  se reprodujo desde el blob base) y `verification-registry.json` (`static_contracts` `4885ac0e` → `6fe7198a`).
- **Verificación.** STATIC `verification-e5131af7c9324ee3bfc9a433f73ae197` y INFRA_UNIT
  `verification-36386e88cb5f46aa99f1b7386b32a87c`, ambas sobre `ba2981b1` (que contiene C6), `ACCEPTED`/`COMPLETE`.
- **Impacto.** Ningún código lee `redistribution_status`. El paquete legal del instalador copia el manifiesto, así que el
  texto nuevo aparecerá en los paquetes futuros. Los paquetes y evidencias de 1.2.3 no cambian. No se introduce ninguna
  decisión de licencia, marca ni distribución, y la licencia del activo sigue siendo distinta de las condiciones de
  distribución del paquete binario completo.
- **Interacción.** El pin `static_contracts` está en la línea 7 del registro, junto a la línea 6 (`junit_inventory`) que
  el bloque B propone regenerar: los pines deben recalcularse sobre el registro integrado
  ([expediente B](geocedg_1_2_4_gate_b_dcu2_dossier.md) §7.2).

### 3.2 C.7 — política de etiquetas (`ba2981b1`)

- **Autoridad.** Decisión del autor del 2026-12-01; texto normativo propuesto en el
  [registro de consolidación R4](geocedg_1_2_3_r4_consolidation_record.md) §3.3 y ya recogido en `docs/releases/README.md`.
- **Diferencia focal.** `geocedg/specs/packaging/windows-packaging.md`, «Release gate»: se añade el párrafo «Release
  identity» (la etiqueta apunta al commit técnico de release `T`, igual a `source_revision`, al commit embebido `CLEAN` y
  al commit de verificación aceptado; `main` puede avanzar a un descendiente sólo documental; las etiquetas nunca se
  mueven) y su aplicabilidad desde v1.2.3.
- **Compatibilidad.** `AGENTS.md` §8.1 rige sólo la promoción de `main` y no se toca. `release-record.schema.json` ya
  identifica `T` por etiqueta, commit y árbol. `build-windows-package.ps1` ya liga `source_revision` al `HEAD` de la
  construcción. ADR 0004 y 0025 no se ven afectados. v1.2.2 conserva su convención anterior.
- **Clasificación.** Entrada normativa de empaquetado (fichero requerido de `packaging-product.ps1` y ruta de impacto de
  `PHASE pre-g9b-r6-plus-e1-p-x1`), no un cambio sólo documental. No cambia ningún comportamiento de empaquetado ni
  ninguna cláusula comprobada por `PreG9BR6PlusE1LCuratedLibraryTest`.
- **Verificación.** Las mismas STATIC e INFRA_UNIT sobre `ba2981b1`, `ACCEPTED`.

### 3.3 C.3 — `LayerManager.java` (`8a5874b4`)

- **Hechos.** El fichero difiere del baseline en 6 líneas añadidas en `replace()`. Lo introdujo un único commit,
  `350b9d1152ae279d4bdc2aa391c0e203b74a3348` (2026-11-21, «Keep the load of a slice copy away from the live view (F8)»),
  que también añadió `PostR1SliceCopyViewIsolationTest` y `PostR1SliceCopyViewIsolationDesktopTest` y editó
  [`post_r1_locus_repairs.md`](../architecture/post_r1_locus_repairs.md) §1.6, donde consta la autorización del autor del
  2026-11-21. Finalidad: cuando `replace()` se ejecuta dentro de un núcleo de macro (la carga de una copia de tramo de
  Locus V2), vuelve antes de invalidar la lista de dibujables de la vista activa, de modo que la vista viva ni se reordena
  ni se repinta. El commit está contenido en `main`, `integration/geocedg-1.2.4` y `release/geocedg-1.2.3`.
- **Conclusión.** La modificación está autorizada y su origen está determinado. No hay hallazgo de modificación no
  autorizada que elevar. La única omisión era el registro.
- **Diferencia focal.** Una entrada `modified` en `docs/upstream/modified-files.yml`, con la autoridad
  `docs/architecture/post_r1_locus_repairs.md` y una finalidad tomada del comentario del código y de §1.6. El fichero
  `LayerManager.java` no se modifica.
- **Observación de licencia (no resuelta aquí).** El aviso de modificación del fichero es el comentario en línea de la
  l. 609, sin fecha. El artículo 5 de la EUPL 1.2 pide avisos de modificación visibles y fechados. La práctica del
  proyecto no es uniforme: 73 de los 186 ficheros Java upstream modificados mencionan GeoCeDG en sus 40 primeras líneas,
  y sólo unos 55 tienen en algún punto una línea GeoCeDG con un año (recuento heurístico). Es un patrón del proyecto, no
  un defecto de este fichero, y se presenta como decisión (§6.2).

### 3.4 C.4 — 105 ficheros sin registrar (`0864e320`)

- **Criterio.** El contrato del registro (`UPSTREAM.md` l. 25-28) y su validador (`tools/agent/upstream-boundary.ps1`)
  exigen que toda diferencia respecto del baseline `9b93256b7df401ff056c37b502d82df4d72b1522` dentro de la frontera
  controlada (`source`, `gradle`, `doc/dev` y los ficheros Gradle de la raíz) esté registrada con finalidad y autoridad.
  Las 1414 entradas `added` anteriores siguen esa regla. Los 105 ficheros están dentro de la frontera, así que el
  contrato sí exige inscribirlos. El generador de bundles no los necesitaba (son `GEOCEDG_NATIVE` por patrón); el
  bloqueo era la aserción de frontera.
- **Conjunto.** 105 ficheros `added` bajo `source/**/org/geocedg/**`: 39 fuentes principales, 60 pruebas y 6 recursos de
  prueba, introducidos por PRE-G9B-CU4 (11), CU5 (1), CU6 (6), GeoCeDG 1.2.0 (27) y la línea post-R1 de 1.2.2 (60). Lista
  completa y fase introductora de cada uno en la evidencia (`c1/unregistered-paths.tsv`).
- **Autoridades.** Cada autoridad es un documento existente. En 88 casos es el documento que nombra el fichero, el
  documento temático del commit introductor o la autoridad ya usada por los hermanos registrados. En los otros 18 se
  estableció leyendo el Javadoc del fichero frente a la sección de diseño que lo rige. Ejemplos: el diseño CU6, DF-4, para
  la barra de búsqueda del Álgebra; el §F2 de `geocedg-1.2.0-locus-design.md` para la asistencia de extremos; el punto 4
  de `geocedg-1.2.0-compositional-certification.md` para la evidencia de caja métrica. No se ha versionado ninguna
  autoridad de relleno. Las finalidades describen el cambio introductor sin inferir nada más allá de la historia y el
  código. No se ha refactorizado nada.
- **Técnica.** Anexo que conserva los bytes, en la disposición de una línea del final reciente del fichero. El prefijo del
  blob es idéntico byte a byte. El blob sigue siendo LF.
- **Verificación.**
  - `Assert-GeoCeDGUpstreamBoundary -ExpectedBaseline 9b93256b…` sobre `0864e320`:
    «Controlled upstream boundary: 1714 registered file(s).» Antes del cambio fallaba con 106 rutas sin registrar.
  - Esquema `upstream-modifications.schema.json`: válido.
  - `PreG9BR6CapabilityMatrixTest.completeness*` (comprobación que pedía el bloque B, porque la matriz deriva su
    inventario del registro): 2 pruebas, 0 fallos, salida 0, 132 s, sobre `0864e320`. No se ejecutó ninguna otra prueba
    Gradle.
- **Impacto.** El registro figura 62 veces en las `impact_paths` del registro de verificación, así que la selección por
  impacto de la integración elegirá esas comprobaciones. `verify-baseline.ps1`, único consumidor de la aserción, no está
  en el registro de verificación (§6.5).

### 3.5 C.2 — política de texto para `.dxf` y `.tokens` (`95a665b4`)

- **Hechos.** El bundle `source` se detenía en «Selected file has no explicit UTF-8 text policy» con los cinco fixtures
  `.dxf` versionados (`source/shared/common-jre/src/test/resources/org/geocedg/common/importer/dxf/`). Tras ellos se
  habría detenido en tres `.tokens` post-R1, bloqueo no registrado en los registros de 1.2.3 que también afecta al perfil
  `locus-v2`. Los ocho son ASCII, LF en el índice, sin BOM ni NUL, UTF-8 válido. Los DXF son DXF ASCII AC1015, ya fijados
  a LF por `.gitattributes:59` (`text eol=lf`) para la prueba de identidad byte a byte del constructor.
- **Adecuación a la tipología.** Antes de 2007 (AC1021), DXF es texto en la página de códigos ANSI del dibujo
  (`$DWGCODEPAGE`); desde AC1021 es UTF-8. La política no supone que todo DXF sea UTF-8: decodifica en UTF-8 estricto, y
  un DXF ANSI con bytes no ASCII o un DXF binario sigue deteniendo la generación. Nunca se transcodifica ni se normaliza.
  `.tokens` es una lista de tokens ASCII que leen `PostR1DeclaredPieceIdentityTest.java:298, 332, 355`.
- **Diferencia focal.** Siguiendo el precedente `001f7920` (`.py`, `.sha256`), `.dxf` y `.tokens` entran en las extensiones
  de texto explícitas, con los lenguajes «DXF» y «Token list», en las dos copias de la tabla: el generador
  (`tools/knowledge/knowledge-bundle.psm1`) y el verificador independiente (`tools/knowledge/verify-knowledge-bundle.ps1`).
  No cambia nada más: la decodificación UTF-8 estricta, la retirada del BOM y la canonicalización CRLF/CR → LF se aplican
  como antes, y se registran los hashes crudo y canónico. No cambia ningún byte de fixture, atributo ni perfil.
- **Pruebas** (`tools/knowledge/tests/knowledge-bundle.tests.ps1`):
  - un DXF ASCII se selecciona como texto UTF-8 con hashes crudo y canónico iguales;
  - una lista de tokens se selecciona como texto UTF-8;
  - un DXF con el byte `A5` detiene la generación con el error de decodificación estricta (patrón «translate bytes»,
    que no coincide con el mensaje de política de texto).

  El guion completo pasa («G9O1 knowledge-bundle tests passed»: reejecución determinista, verificación independiente,
  pertenencia/propiedad/hashes/exclusiones, modo sucio/recorrido/enlaces/presupuestos/frescura).
- **Hipótesis refutada.** Se sospechaba que los `.tokens`, sin atributo `eol`, saldrían CRLF en un checkout nuevo bajo
  `core.autocrlf=true` y romperían `split("\n")`. Se comprobó que en un worktree nuevo sí salen CRLF (también sus `.xml`
  hermanos), pero la prueba recorta cada línea, así que su corrección no depende de ello. Un atributo `eol=lf` queda como
  propuesta (§6.3).
- **Impacto en bundles.** El perfil `source` supera ahora la fase de selección sin errores de propiedad, política de texto
  ni UTF-8. El perfil `locus-v2` deja de detenerse en los `.tokens`. Véase §5.

## 4. C.1 — BUNDLE-GEN-1: propuesta (bloqueada)

### 4.1 Hechos

- Ruta: `geocedg/validation/pre-g9b-maint-a2/bs22-older-reader/older-reader-1.2.2.out.txt`. Blob
  `cd53cfa3b8eddbc1f8d206ecc4499ed6707c4945`, 1265 bytes, SHA-256
  `2340c2435b9d6d55853d7744b8e0bdb980b9981ff9e04e5fccc7995675c2cdf2`, 24 LF. Lo introdujo un único commit,
  `ddd702eaece6c36071f89e66ba2afad294d7db89` (2026-11-25, PRE-G9B-MAINT-A2), y no ha cambiado desde entonces.
- Contiene exactamente seis bytes no ASCII, `A5 A6 A7 A8 A9 AA`, en los desplazamientos 798-803 del blob (línea 18). Son
  la representación **windows-1252** de `LabelManager.HIDDEN_PREFIX` (`"\u00A5\u00A6\u00A7\u00A8\u00A9\u00AA"`,
  `LabelManager.java:35`, idéntico al baseline) seguida de `_{1}`: la etiqueta oculta de un `locusmetricresult` del
  fixture `bspline-fixture.cedg`. Leída en cp1252, la línea 18 es `Illegal argument: Number ¥¦§¨©ª_{1}`. Leída en una
  página OEM (cp850, cp437) es mojibake.
- **No es OEM.** El registro de publicación de 1.2.3 (l. 87), el registro de deudas (l. 197, «página de códigos OEM») y
  `13-final-closure.txt` (l. 15) lo describen como OEM. Es ANSI (windows-1252). Corrección pendiente (§6.6).
- Es el **único** fichero no UTF-8 que selecciona algún perfil (los registros decían «al menos» uno). Los otros 26
  ficheros versionados con extensión de texto y bytes no UTF-8 son ficheros upstream sin cambios que ningún perfil
  selecciona.
- No hay ningún pin de hash del fichero en el árbol ni en los manifiestos de `artifacts/`. Ninguna regla de
  `.gitattributes` se le aplica. Su sellado es la identidad del blob Git. Lo citan por nombre el `README.md` de su
  directorio (l. 16, 69), el informe del candidato A2 §6, el registro de publicación de 1.2.3 y el registro de deudas.

### 4.2 Pruebas realizadas (sólo lectura, en el directorio temporal)

- **Reproducción del error.** Decodificar el blob con `UTF8Encoding($false, $true)` da exactamente
  «Unable to translate bytes [A5] at index 798 from specified code page to Unicode.», el mensaje registrado en
  `10-bundle-knowledge.console.txt`.
- **Lectura sin pérdida.** Decodificar en windows-1252 con excepciones en lugar de sustituciones no produce ningún
  carácter de reemplazo. El texto derivado (1271 bytes UTF-8, SHA-256
  `b1f9400c978ea0d7b31e194b7ef4be4c3ba201e67c1be33ed25710978e91848a`) vuelve a codificarse en windows-1252 **idéntico byte
  a byte** al original. La línea 18 contiene `HIDDEN_PREFIX + "_{1}"`.
- **Mecanismo.** En esta máquina, JDK 25.0.4 informa `stdout.encoding=Cp1252` y `native.encoding=Cp1252`. Una sonda mínima
  que imprime la línea de la sonda A2 con la salida redirigida escribe exactamente `… 4E 75 6D 62 65 72 20 A5 A6 A7 A8 A9
  AA 5F 7B 31 7D 0D 0A`. El fichero es, por tanto, una captura de consola de Java en la página ANSI del sistema.

### 4.3 Por qué se detiene esta acción

La especificación de bundles (`knowledge-bundles.md` §5 y §9) exige texto UTF-8 y ordena detenerse ante «non-UTF-8 text
without an explicit binary policy». La arquitectura dice que una política binaria requiere autorización separada, y el
esquema fija `encoding` como la constante «UTF-8». La instrucción prohíbe relajar la validación UTF-8 y modificar
evidencias selladas. Cualquier solución es una política normativa de evidencias. Se presenta la propuesta y se continúa
con lo demás.

### 4.4 Opciones (todas dejan el blob intacto)

| Opción | Qué cambia | Coste |
|---|---|---|
| (a) Excluir la ruta, o un patrón de capturas de consola, del perfil `knowledge` | Catálogo `knowledge-bundle-profiles.json` (`NORMATIVE_AUTHOR_APPROVED`) | Mínimo; la evidencia deja de estar en el bundle, ni siquiera por hash |
| (b) **Recomendada.** Política explícita de evidencia por hash para capturas no UTF-8, como los PDF científicos: ruta, procedencia, hash crudo y una nota de codificación declarada (`windows-1252`), sin copiar el contenido | Especificación, catálogo, generador, verificador y esquema (nuevo tipo de representación) | Medio; requiere la autorización separada que ya prevé la arquitectura |
| (c) Codificación heredada declarada por ruta, con transcodificación a UTF-8 en el bundle | Esquema (`encoding` deja de ser constante), generador y verificador | Alto; introduce transcodificación, que la especificación hoy no admite |

Un atributo `-text` en `.gitattributes` sólo evitaría la reescritura CRLF del working copy; no afecta al generador, que
lee blobs.

## 5. C.5 — candidatos de bundle

### 5.1 Ejecución con los generadores canónicos

En el worktree C, sobre `95a665b4` con el árbol limpio, en secuencia y con los presupuestos por defecto del catálogo:

```powershell
pwsh -NoProfile -File tools/knowledge/build-knowledge-bundle.ps1 -Profile <perfil> -OutputDirectory artifacts/knowledge/geocedg-1.2.4-c-95a665b4
```

| Perfil | Salida | Duración | Resultado |
|---|---|---|---|
| `source` (`bundle_source`) | 1 | 1039,5 s | Supera la selección: ningún error de propiedad, de política de texto ni de UTF-8. Se detiene al trocear: «Chunk budget cannot be satisfied without splitting source line 4016: source/desktop/desktop/src/test/resources/org/geocedg/desktop/pre-g9b-r5-b/pre-g9b-r5-b-base-fingerprints.json» |
| `knowledge` (`bundle_knowledge`) | 1 | 344,2 s | «Unable to translate bytes [A5] at index 798 from specified code page to Unicode.»: BUNDLE-GEN-1, idéntico al mensaje registrado en 1.2.3 |
| `locus-v2` | 0 | 142,4 s | Bundle generado: `kb-v1-48eb5e75…`, 709 ficheros, 730 trozos (§5.3) |

Los generadores limpian sus directorios temporales al fallar. No queda ningún bundle parcial de `source` ni de
`knowledge`.

### 5.2 Naturaleza de los bloqueos

- **`source`.** Desaparecen los tres bloqueos de selección anteriores: `.dxf`, `.tokens` y `LayerManager`. El bloqueo
  nuevo es un presupuesto del catálogo normativo, no un defecto de contenido ni de propiedad. Está fuera del alcance de
  C (§6.4, D-C4).
- **`knowledge`.** Sólo BUNDLE-GEN-1 (§4, D-C1). Detrás vendría el presupuesto de tokens (§6.4).
- Ninguno se ha sorteado: no se han cambiado presupuestos, catálogos, exclusiones ni bytes.

### 5.3 Candidato de validación `locus-v2`

`locus-v2` no es uno de los dos bundles que nombra C.5, pero estaba bloqueado por los `.tokens` (C.2) y es el único
perfil afectado que el contrato permite generar ya. Bundle `kb-v1-48eb5e752ce4d0cd6807e860dcac87454fd7b31650f9f8d5b1664b59670f4683`.

| Comprobación de C.5 | Resultado |
|---|---|
| Identidad del commit y del árbol | `repository.commit` = `95a665b4513e5d8c9aeb46d15aacff21b3096ae3` (árbol `f714120637c8ba1151e498bced6fa476705a7816`), `dirty` = false, rama `maintenance/geocedg-1.2.4-c-ops`; baseline `9b93256b7df401ff056c37b502d82df4d72b1522` |
| Inventarios y esquemas | El manifiesto cumple `knowledge-bundle.schema.json`; el verificador independiente recalcula pertenencia, propiedad, orden, hashes, identificador, metadatos del archivo, presupuestos, exclusiones y frescura: **pasa** (salida 0, 123,7 s) |
| Cobertura contractual | 709 ficheros, todos `GEOCEDG_NATIVE`/`ADDED`, con sus pruebas relacionadas; 8 883 800 bytes canónicos, 2 221 211 tokens estimados, 730 trozos; dentro de los presupuestos por defecto |
| Procedencia | `license_provenance` en 709/709 entradas. `baseline.version` = «unknown»: véase §5.5 |
| Diffs respecto del upstream | No aplica: el perfil no selecciona ningún fichero upstream modificado y no incluye diffs (`include_diffs` = false) |
| Integridad | `bundle.zip` SHA-256 `98ae806075faeb1414d7d45f5935350426ddafc73956550683aa328a85297209`; `manifest.json` SHA-256 `0609c893e4b838e956c9463755b03d7fd14f9b9ea8d4500f88d535ebf6756aef` |
| Codificaciones | 709 entradas UTF-8 (622 Java, 38 Markdown, 16 JSON, 11 manifiestos SHA-256, 10 XML, 6 YAML, 3 Python, 3 `Token list`). En 13 ficheros, cuyo blob contiene CR, el hash canónico difiere del crudo por la canonicalización a LF |
| Hashes | Recalculados por el verificador independiente |
| Reproducibilidad | Segunda generación en otro directorio (salida 0, 127 s): mismo identificador; los 1441 ficheros, incluidos manifiesto y archivo, son idénticos byte a byte |

### 5.4 Generación diagnóstica de `source` con presupuestos explícitos

Para distinguir la naturaleza del bloqueo de `source`, se generó una vez con presupuestos explícitos por línea de órdenes
(`-MaximumTokens 12000000 -MaximumChunkTokens 28000`), en un directorio aparte. **No es un candidato**: sus
presupuestos no son los del catálogo, y su adopción depende de D-C4.

| Comprobación | Resultado |
|---|---|
| Generación | Salida 0, 986 s. `kb-v1-84557c9595f29a6c337969d449e3bc050b461c732389979e97a04ccc5c437fa4`: 1820 ficheros (1610 `GEOCEDG_NATIVE`; 210 `UPSTREAM_MODIFIED`, de ellos 194 modificados y 16 añadidos en rutas upstream), 1868 trozos, 28 437 194 bytes canónicos, **7 109 967 tokens estimados** frente a los 5 000 000 del catálogo |
| Verificación independiente | **Pasa** (salida 0, 969,3 s) |
| Diffs respecto del upstream | 210 diffs unificados. Los 194 modificados llevan el blob del baseline. `LayerManager.java` figura como `UPSTREAM_MODIFIED`/`MODIFIED`, blob base `dc1695e5e29082ce96f469e0ec4b1b3f8200bac2`. La única entrada `modified` del registro que no entra es `gradle/libs.versions.toml`, fuera de los patrones del perfil |
| Codificaciones | 1820 entradas UTF-8. Los cinco DXF, con lenguaje «DXF» y hashes crudo y canónico iguales; los tres `.tokens`, «Token list» |
| Integridad | `bundle.zip` SHA-256 `b7582e7b20ef9da7008451e1e890a3e8f436a98f4fec7e625ca4bbaaf8402f1b`; `manifest.json` SHA-256 `523f4432b274296a3dd79de5f487f2150a5f61534c86c78f9d3805a2c4a4c7a0` |

Conclusión: con los presupuestos como única variable, `source` se genera y supera la verificación independiente. No
queda ningún bloqueo de contenido, propiedad, codificación ni procedencia. El hallazgo del §5.5 no bloquea.

### 5.5 Hallazgo: la versión del baseline depende del checkout

El generador y el verificador leen la versión de GeoGebra de `UPSTREAM.md` en el árbol de trabajo con la expresión
`(?m)^\| GeoGebra version \| `…` \|$`. Con `core.autocrlf=true` la copia de trabajo es CRLF y `$` no casa antes de `\r`,
así que el manifiesto registra «unknown» en lugar de `5.4.928.0`. Los dos lados coinciden y la verificación pasa en la
misma máquina, pero el manifiesto depende de la configuración de fin de línea del checkout: en `dc49185a`, el bundle
`source` guardado registra `5.4.928.0` y el `knowledge` del mismo commit registra «unknown». Un bundle generado en un
checkout CRLF fallaría la comprobación de procedencia en uno LF, y al revés. No bloquea ningún bundle y no se corrige
aquí, porque la implementación G9O1 está aprobada por el autor y el defecto excede las obligaciones BUNDLE-GEN.
Propuesta: leer `UPSTREAM.md` del blob de `HEAD` (como el resto del contenido), o admitir `\r?$`, en el generador y en
el verificador, con una prueba CRLF (D-C8).

### 5.6 Candidatos: lo que son y lo que no son

El bundle `locus-v2` `kb-v1-48eb5e75…` es un candidato de validación sobre el commit local `95a665b4`, no un bundle de
release. No existe ningún candidato `bundle_source` ni `bundle_knowledge` conforme al contrato: el primero espera D-C4;
el segundo, D-C1 y D-C4. La generación diagnóstica de §5.4 no es un candidato. Los bundles antiguos (`dc49185a`) y sus
órdenes de retención no se han tocado ni usado como autoridad. Los bundles definitivos se regenerarán sobre el baseline
publicado de 1.2.4.

## 6. Propuestas pendientes de decisión (no aplicadas)

### 6.1 BRAND-STATUS-TEXT

- **Hechos.** En `assets-manifest.yml`, `geocedg.brand.topbar` (l. 326) y `geocedg.brand.startup` (l. 387) tienen
  `redistribution_status`: «author-approved-public-copyright-license; trademark-policy-author-approved;
  profile-nc-deployability-approved; current-package-remains-internal-evaluation». La última cláusula mezcla la licencia
  del activo con el estado de un paquete. Era cierta cuando se escribió (2026-09). Hoy el perfil por defecto `INTERNAL`
  sigue siendo evaluación interna, pero los paquetes NC están aprobados y publicados (1.2.1, 1.2.2, 1.2.3).
- **Propuesta.** Retirar la cláusula `current-package-remains-internal-evaluation` y dejar que el estado de cada paquete
  lo digan sus registros de release, por perfil. Alternativa: sustituirla por una referencia neutra, por ejemplo
  `package-status-per-release-record`. El cambio necesita las mismas actualizaciones de pines que C6 y debe hacerse a la
  vez que cualquier otra edición del manifiesto.
- **Por qué no se aplica.** El texto sobre la marca y el estado de distribución es del autor. La instrucción autoriza sólo
  la propuesta.

### 6.2 Avisos de modificación fechados (EUPL 1.2, art. 5)

`LayerManager.java` sólo lleva un comentario en línea sin fecha. De los 186 ficheros Java upstream modificados, 73
mencionan GeoCeDG en su cabecera y sólo unos 55 tienen alguna línea GeoCeDG con año. Opciones: (a) aceptar la práctica
actual, con la fecha y el autor que dan el registro y la historia Git; (b) fijar una regla para las modificaciones
futuras; (c) además, regularizar los avisos existentes en una tarea propia. Cualquier cambio de código fuente upstream está fuera del alcance de C.

### 6.3 Atributo de fin de línea para recursos de prueba post-R1

Los tres `.tokens` y sus tres `.xml` no tienen atributo `eol`. En un worktree nuevo bajo `core.autocrlf=true` salen CRLF.
Hoy no rompe ninguna prueba (§3.5). Propuesta opcional: una regla `text eol=lf` para
`source/shared/common-jre/src/test/resources/org/geocedg/common/locus/post-r1/*`, como la de los DXF. No cambia los
blobs.

### 6.4 Presupuestos de bundle y línea demasiado larga

- **Hechos.** Con las correcciones de C, el perfil `source` llega a la fase de troceado y se detiene en la línea 4016 de
  `source/desktop/desktop/src/test/resources/org/geocedg/desktop/pre-g9b-r5-b/pre-g9b-r5-b-base-fingerprints.json`
  (110 673 bytes, unos 27 669 tokens estimados frente a un máximo de 16 000 por trozo). La especificación dice que «a single
  source line that cannot fit fails closed rather than being split» (`knowledge-bundles.md` §6). El fichero es un recurso
  de prueba registrado de R5-B (`7bc113afb2`, 2026-09-30). El mismo fichero bloquearía el perfil `frontend-dxf`. Detrás,
  `source` (7 109 967 tokens estimados, §5.4) y `knowledge` (unos 6,5 M según el sondeo de la auditoría) superan el
  presupuesto de 5 M. Los últimos bundles generados (`dc49185a`) tenían 2,84 M y 1,46 M de tokens; el contenido
  seleccionado ha crecido entre 2,5 y 4,5 veces desde entonces.
- **Naturaleza.** Los presupuestos son `default_budgets` del catálogo `knowledge-bundle-profiles.json`
  (`NORMATIVE_AUTHOR_APPROVED`) y son globales, no por perfil. El generador admite presupuestos explícitos por línea de
  órdenes (`-MaximumTokens`, `-MaximumChunkTokens`), que quedan registrados en el manifiesto y cambian el identificador
  del bundle. Reformatear el JSON alteraría un recurso de prueba. Ninguna de las salidas está dentro del alcance
  autorizado de C.
- **Opciones.**

  | Opción | Qué cambia |
  |---|---|
  | (a) Subir `maximum_tokens` en el catálogo (por ejemplo, a 10 M) | Catálogo normativo |
  | (b) Subir `maximum_chunk_tokens` por encima de 27 669 | Catálogo normativo; cambia el troceado de todos los ficheros |
  | (c) Representar el JSON de huellas por ruta y hash, como los PDF científicos, en lugar de copiarlo | Catálogo normativo (exclusión con procedencia) |
  | (d) Presupuestos por perfil | Esquema del catálogo, generador y verificador |
  | (e) Presupuestos explícitos en cada ejecución, documentados en el procedimiento de release | Ningún catálogo; cada bundle lleva presupuestos distintos de los por defecto |

  Propuesta: (a) para el volumen y (c) para la línea, que no aporta nada a la lectura y evita cambiar el troceado de todo
  el corpus. (e) sirve como solución inmediata para candidatos, si el autor la admite.

### 6.5 Defectos latentes del registro upstream (no bloquean hoy)

- El validador exige que cada ruta registrada sea un fichero actual: una eliminación de un fichero upstream no puede
  registrarse.
- El patrón del esquema `^(source|gradle|doc/dev)/` rechazaría `gradle.properties`, `settings.gradle.kts`, `gradlew` y
  `gradlew.bat`, que el validador sí trata como frontera. Hoy no han cambiado.
- Ninguna herramienta valida el registro contra su esquema.
- `verify-baseline.ps1`, el único que llama a la aserción de frontera, no está en `verification-registry.json`. Por eso
  la deuda de 106 rutas pasó inadvertida desde CU4 (2026-11-05) sin que fallara ningún perfil de verificación.

Se proponen como deuda para una tarea propia; no se corrigen aquí.

### 6.6 Correcciones de los registros

Los registros históricos no se reescriben. El registro de deudas, documento vivo, debe actualizarse al integrar:
1. «OEM» → windows-1252 (ANSI) (§4.1);
2. «al menos un» fichero no UTF-8 → exactamente uno;
3. el orden de los bloqueos del bundle `source`: tras los `.dxf` venían los `.tokens`, no `LayerManager`;
4. la deuda de frontera era 106 rutas (105 añadidas más `LayerManager`);
5. el estado de BUNDLE-GEN-1…4 según §7.

### 6.7 Impacto en D-A3 (fixtures auténticos de AutoCAD)

Los 29 DXF de AutoCAD 2026 conservados en la evidencia del bloque A son DXF AC1015, ASCII puro y UTF-8 válido, así que
pasarían la política de C.2. Pero AutoCAD los escribe con **CRLF**, y la regla `.gitattributes:59` (`text eol=lf`) del
directorio de fixtures DXF los normalizaría a LF al versionarlos, cambiando sus bytes y rompiendo su procedencia por
hash. Si el autor admite fixtures auténticos (D-A3), deben ir en un directorio propio con una regla `-text` que conserve
los bytes. El generador registraría entonces hashes crudo y canónico distintos, lo que la especificación admite.

## 7. Estado individual de BUNDLE-GEN-1…4

| Id | Deuda | Estado en el candidato | Bloquea hoy |
|---|---|---|---|
| BUNDLE-GEN-1 | `older-reader-1.2.2.out.txt` no es UTF-8 (windows-1252, no OEM) | **Abierta**: decisión normativa D-C1 | Perfil `knowledge` |
| BUNDLE-GEN-2 | `.dxf` sin política de texto (y `.tokens`, no registrado) | **Corregida** en `95a665b4` | Nada |
| BUNDLE-GEN-3 | `LayerManager.java` sin registrar | **Corregida** en `8a5874b4` | Nada |
| BUNDLE-GEN-4 | 105 añadidos sin registrar | **Corregida** en `0864e320` | Nada |
| (nuevo) | Presupuestos de tokens y línea de 110 673 bytes | **Abierta**: decisión D-C4 | Perfil `source` (línea y tokens), `knowledge` (tokens, detrás de BUNDLE-GEN-1) y `frontend-dxf` (línea) |

## 8. Trazabilidad upstream y metadatos de activos

- Registro upstream: 1714 entradas (195 `modified`, 1519 `added`), igual al conjunto real de diferencias respecto del
  baseline; ninguna ruta sin registrar y ninguna registrada sin diferencia. Prefijo del blob intacto.
- Metadatos de activos: los cinco iconos de ICONS-5-TEXT tienen ya su estado aprobado. Queda BRAND-STATUS-TEXT (§6.1).
  No queda en el manifiesto ningún `redistribution_status` pendiente de revisión técnica (el `registration_status`
  «pending» de la marca es el estado de la solicitud ante la OEPM, fuera de este alcance).
- Política de etiquetas: incorporada a la especificación de empaquetado (§3.2). No se ha creado, movido ni borrado
  ninguna etiqueta.

## 9. Verificaciones

| Comprobación | Objeto | Resultado | Registro |
|---|---|---|---|
| STATIC | `ba2981b1` (C6+C7) | `ACCEPTED`/`COMPLETE`, `verification-e5131af7c9324ee3bfc9a433f73ae197` | `artifacts/agent/geocedg-1.2.4-c-static-ba2981b1/` (worktree C) |
| INFRA_UNIT | `ba2981b1` | `ACCEPTED`/`COMPLETE`, `verification-36386e88cb5f46aa99f1b7386b32a87c` | `artifacts/agent/geocedg-1.2.4-c-infra-unit-ba2981b1/` (worktree C) |
| Aserción de frontera upstream | `0864e320` | «Controlled upstream boundary: 1714 registered file(s).» | evidencia `c3-c4-register/boundary-c4.txt` |
| Esquema del registro upstream | `0864e320` | válido | — |
| `PreG9BR6CapabilityMatrixTest.completeness*` | `0864e320` | 2 pruebas, 0 fallos, salida 0 | evidencia `matrix-test/` |
| `knowledge-bundle.tests.ps1` | `95a665b4` | pasa | evidencia `c2-text-policy/` |
| Generadores canónicos `source`, `knowledge`, `locus-v2` | `95a665b4` | salidas 1, 1 y 0 (§5.1) | evidencia `bundles/` |
| `verify-knowledge-bundle.ps1` sobre el candidato `locus-v2` | `95a665b4` | pasa | evidencia `bundles/` |
| Segunda generación de `locus-v2` | `95a665b4` | idéntica byte a byte (1441 ficheros) | evidencia `bundles/compare-reruns.txt` |
| Generación diagnóstica de `source` y su verificación | `95a665b4` | salida 0; verificación pasa | evidencia `bundles/` |
| Clasificación documental, STATIC e INFRA_UNIT de la cabeza con este expediente | cabeza de la rama | se registran en el expediente coordinado | — |

No se ejecutaron FULL, FINAL ni pruebas Gradle fuera de la clase indicada. No hubo ejecuciones Gradle en paralelo.

## 10. Impacto en paquetes y bundles futuros

- Paquetes: sólo C6 cambia el contenido que se empaqueta (texto del manifiesto de activos en el paquete legal). C7 fija
  la regla de identidad de la próxima release y no cambia ningún comportamiento. Ningún cambio exige reconstruir 1.2.3.
- Bundles: C2, C3 y C4 eliminan los tres bloqueos de selección del perfil `source` y el de `.tokens` de `locus-v2`. El
  perfil `knowledge` sigue bloqueado por BUNDLE-GEN-1. Los bundles definitivos de 1.2.4 se generarán sobre el
  baseline publicado de 1.2.4, después de las decisiones D-C1 y D-C4 (y de D-C8 para la procedencia).
- Inventarios y pines: el registro de verificación se toca en C6; la regeneración de `junit_inventory` del bloque B debe
  hacerse después de integrar C.

## 11. Riesgos

| Id | Riesgo | Tratamiento |
|---|---|---|
| RC-1 | Las 18 autoridades establecidas por lectura del Javadoc pueden no ser las que el autor elegiría | Lista y fuentes en la evidencia (`c3-c4-register/overrides.json`, `c1/draft-entries.tsv`); revisión del autor (D-C5) |
| RC-2 | Un DXF ANSI con bytes no ASCII futuro detendrá los bundles | Comportamiento deseado (fallo cerrado); política aparte si llega a ocurrir |
| RC-3 | La integración de C con B toca líneas contiguas del registro de verificación | Recalcular los pines sobre el registro integrado |
| RC-4 | La aserción de frontera no está en ningún perfil de verificación, así que la deuda puede reaparecer | §6.5; propuesta de tarea propia |
| RC-5 | La versión del baseline en los manifiestos depende del fin de línea del checkout | §5.5; D-C8. Generar los bundles definitivos siempre en el mismo tipo de checkout mientras no se corrija |

## 12. Decisiones del autor

| Id | Decisión |
|---|---|
| D-C1 | BUNDLE-GEN-1: elegir (a), (b) recomendada o (c) de §4.4, y autorizar la política normativa correspondiente |
| D-C2 | BRAND-STATUS-TEXT: aprobar o no el texto de §6.1 |
| D-C3 | Avisos de modificación fechados de la EUPL: elegir (a), (b) o (c) de §6.2 |
| D-C4 | Presupuestos y línea demasiado larga: elegir la opción de §6.4 |
| D-C5 | Revisar las finalidades y autoridades de las 106 entradas nuevas del registro upstream (C3 y C4) |
| D-C6 | Regla `eol=lf` opcional para los recursos post-R1 (§6.3) y tarea propia para los defectos latentes del registro (§6.5) |
| D-C7 | Integrar o no los commits de C en `integration/geocedg-1.2.4` |
| D-C8 | Corregir o no la lectura de la versión del baseline en el generador y el verificador de bundles (§5.5) |

## 13. Evidencia

Directorio no versionado `artifacts/agent/geocedg-1.2.4-c/` del checkout principal:
- `c1-bundle-gen-audit-report.md`: auditoría de sólo lectura de BUNDLE-GEN-1…4 sobre `Q`, con método, comandos, hechos
  y borradores; `c1/`, sus guiones y salidas (las 106 rutas sin registrar, borradores de entradas, emulación de los
  bundles, sondeo de presupuestos, simulación de la aserción de frontera);
- `bundle-gen-1-proof/`: blob de `older-reader-1.2.2.out.txt`, prueba de ida y vuelta windows-1252 (`roundtrip.ps1`,
  `roundtrip.json`), texto UTF-8 derivado y sonda Java del mecanismo con su salida;
- `c3-c4-register/`: autoridades establecidas por lectura del código (`overrides.json`), guion del anexo y salida de la
  aserción de frontera;
- `matrix-test/`: guion, registro y XML de `PreG9BR6CapabilityMatrixTest.completeness*`;
- `c2-text-policy/`: consola de `knowledge-bundle.tests.ps1`;
- `a3-dxf-fixture-admissibility/`: comprobación de los 29 DXF de AutoCAD del bloque A (§6.7);
- `bundles/`: órdenes, consolas de las generaciones y verificaciones, comparación de las dos generaciones de
  `locus-v2` y manifiestos del candidato y de la generación diagnóstica;
- `commit-messages/`: mensajes de C2, C3 y C4;
- `SHA256SUMS.txt`: hashes de todo lo anterior (71 entradas). El propio manifiesto tiene SHA-256
  `3d86e50616d18dc7426eb9ed22cf5d74d0c8a837cb71397f19de794bb82b4361`.

Los directorios de los bundles quedan en `artifacts/knowledge/` del worktree C, ignorado por Git:
`geocedg-1.2.4-c-95a665b4/` (candidato), `…-rerun/` (segunda generación) y `…-diagnostic-budgets/` (diagnóstico). Los
registros de las ejecuciones de `verify.ps1` están en `artifacts/agent/` del worktree C y copiados en la evidencia de
coordinación.
