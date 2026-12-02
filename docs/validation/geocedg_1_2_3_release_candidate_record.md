# GeoCeDG 1.2.3 — Registro del candidato de release (R1–R3)

```text
GEOCEDG 1.2.3 — RELEASE CANDIDATE STAGED AND VERIFIED — PENDING R4/R5 AND AUTHOR PUBLICATION APPROVAL
selfApproved  = false     (ni este registro ni ninguna verificación aprueban el release)
candidato T   = 503994b68553940b33b800d0281214eedbbfe8e6 (árbol 3408f843952cd2f40f0c071e47de916dc2429521)
versión       = 1.2.3; fecha de versión 2026-12-01 PROVISIONAL, pendiente de designación autoral
FINAL         = NOT EXECUTED, NOT AUTHORIZED
publicación   = NO REALIZADA, NO AUTORIZADA (sin push, sin etiqueta v1.2.3, sin GitHub Release)
G9B           = DESIGNED — NOT AUTHORIZED
```

> **Actualización R4 (2026-12-02).** El autor decidió el 2026-12-01 la fecha de versión `2026-12-01`, el
> cierre sin `FINAL`, OBS-123-1, D-P0-2, D-P0-9, las notas y la etiqueta `v1.2.3` sobre `T`, y el
> 2026-12-02, tras su smoke del paquete portable, **aprobó el candidato `T`**
> ([registro de aprobación](geocedg_1_2_3_author_approval_record.md)). Estado vigente: **candidato
> aprobado por el autor — publicación no autorizada — no publicado**. El bloque anterior y el resto de
> este registro conservan el estado de R3. Las decisiones de §9 ya tomadas están en el registro de
> aprobación §5, y las que siguen pendientes, en su §6. La disposición vigente de las deudas de §8 está
> en el [registro de deudas](../roadmap/geocedg_debt_register.md).

| Campo | Valor |
|---|---|
| Carácter | Registro aditivo de los resultados de R1, R2 y R3 de GeoCeDG 1.2.3. Distingue implementación verificada, empaquetado verificado, candidato congelado, aprobación autoral y publicación: sólo los tres primeros se alcanzan aquí |
| Encargo | instrucción del autor del 2026-12-01 «GeoCeDG 1.2.3 — R1 → R2 → R3», literal en el anexo A del [registro de consolidación R1](geocedg_1_2_3_release_consolidation_record.md) |
| Expediente de publicación | [expediente de prepublicación](geocedg_1_2_3_publication_dossier.md): propuesta de aprobación, notas EN/ES, inventario, contenido de la release, etiqueta, procedimiento y ficha R4/R5 |
| Línea | rama `release/geocedg-1.2.3`, worktree `GeoCeDG-wt-1-2-3`; P0 conservada en `release/geocedg-1.2.3-p0` (`9daf427b`) |
| Evidencia | checkout principal, ignorada por Git: `artifacts/agent/geocedg-1.2.3-release-evidence/` (486 ficheros, `SHA256SUMS` `38c1b7ae17b43fe35bd8e5fefd37b6a5f98e5043f7e7c301e4e04d5e61cc3e60`) y paquetes en `artifacts/packaging/windows-1.2.3-nc-candidate/` |

## 1. Identidades

| Papel | Commit | Árbol |
|---|---|---|
| `main` publicado = `origin/main` = remoto (inicio y fin de R1–R3) | `b834585fef608dcea9273eb2dd82571505656069` | `6686c5db8c2c5ebcafd6defc99383f67bf844ac7` |
| cabeza de P0 (base de la línea) | `9daf427b277ff0a6bedf87a5aae72faa9e3b2a7d` | `77377f808f92a71324f6bd2ddeead1271ecae08b` |
| registro de consolidación R1 | `4a4013dba98d6d920fa59f1133a5de4045c3eb98` | `4c6b6211e39934b627bab8913a652986f00ad2b3` |
| correcciones de guías y documentación | `a4c5f74922e8c0d62faa9662d7e6e49f35077129` | `a9464c7a980fad3a948b4b4654071f587126305a` |
| **candidato técnico `T`**: versión 1.2.3, pines, D-INFRA | `503994b68553940b33b800d0281214eedbbfe8e6` | `3408f843952cd2f40f0c071e47de916dc2429521` |

`T` se congeló el 2026-12-01 a las 21:30 (+01:00). Este registro y el expediente viven en un
descendiente exclusivamente documental de `T`; su identidad la da la entrega del coordinador (un
documento no puede citar su propio commit).

## 2. R1 — consolidación

Cambios y disposición de decisiones: [registro R1](geocedg_1_2_3_release_consolidation_record.md)
§3–§6. Resultado de la verificación de `T` (`CORE + FOCUSED`, secuencial, PowerShell, sin `FINAL`):

| Perfil | Ejecución | Resultado | `result_hash` |
|---|---|---|---|
| `STATIC` | `verification-598eed3db8414b618b04473cdde0529b` | `ACCEPTED / COMPLETE`, 3/0/0/0; 4 diagnósticos `DIAGNOSTIC_CLEAR`, gobernanza `DIAGNOSTIC_FINDING` e historial `DIAGNOSTIC_UNAVAILABLE` (permanentes) | `895ca144…` |
| `INFRA_UNIT` | `verification-944d1391aa2649908cbfb95f67943da8` | `ACCEPTED / COMPLETE`, 22/0/0/0 | `5c67f266…` |
| `PHASE -Phase PRE-G9B-R6-PLUS-G` | `verification-61d4d2401f134f05931c23279a797514` | `ACCEPTED / COMPLETE`, 5/0/0/0 | `616bafce…` |
| `PHASE -Phase PRE-G9B-CU9` | `verification-a6147e4cf2cc4c1c9b1dd8082c09073b` | `ACCEPTED / COMPLETE`, 5/0/0/0 | `cfd3e18d…` |
| `INTEGRATION` | `verification-674e4fb830274439a6bc134a291f5676` | `ACCEPTED / COMPLETE`, 18/0/0/0; Checkstyle, documentación, estilo y espacios `DIAGNOSTIC_CLEAR`; gobernanza `DIAGNOSTIC_FINDING` e historial `DIAGNOSTIC_UNAVAILABLE` (permanentes) | `a92fe7fa…` |
| `PACKAGING -CheckToolchain -VerifyPackagingArtifacts -PackagingArtifactRoot <raíz real de los paquetes>` | `verification-534e1e6ca4a543b495556fee0ab96a6e` | `ACCEPTED / COMPLETE`, 3/0/0/0; `packaging.product` con `require_artifacts = true`: 45/45 subcontratos | `6c5cff3b…` |

- **D-INFRA resuelta:** `INFRA_UNIT` es `ACCEPTED` por primera vez desde `f99a9978` (2026-11-24); la
  reparación sólo volvió a fijar el pin del manifiesto (registro R1 §4).
- **Reutilizado sin repetir:** la evidencia de producto de `ed35b4e8` y `b834585f` (registro de estado
  P0 §1): el código de producto de `T` es idéntico al de `main` (cambian `package.yml`, dos ficheros de
  pines, cuatro pruebas de versión, guías, README, manual de operaciones, una línea de
  `windows-packaging.md`, el registro R1 y los documentos de P0).
- **Puerta R1 → R2:** alcance cerrado, documentación coherente, versión y metadatos candidatos fijados,
  D-INFRA resuelta, perfil NC sin cambios, verificaciones exigidas aceptadas, commit exacto y worktree
  limpio. Se cumplió y R2 continuó automáticamente.

## 3. R2 — empaquetado NC

**Construcción.** Desde el worktree limpio en `T`, montado con `subst W:` por la longitud de ruta de
WiX: `tools/release/build-windows-package.ps1 -Target All -DistributionProfile NC -OutputDirectory
artifacts/packaging/windows-1.2.3-nc-candidate`; 245 s, `PACKAGING TECHNICAL BUILD = PASS`. Cadena
de herramientas idéntica a la de `v1.2.2`: Gradle con JDK 22; Temurin 25.0.4+7 y `jpackage` 25.0.4;
WiX 5.0.2 (Util y UI 5.0.2); .NET SDK 8.0.303. No se construyó `INTERNAL` ni `COMMERCIAL`.

**Artefactos** (los nueve activos previstos para la release; `SHA256SUMS.txt` recalculado y conforme):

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

**Procedencia y composición.**

- `build-manifest.json`: `source_revision` = `T`, versión `1.2.3`, fecha `2026-12-01`, perfil `NC`
  (`public-non-commercial`, redistribuible), marca `NON-COMMERCIAL DISTRIBUTION — PROFILE NC`,
  asociación `.cedg` sólo en MSI/EXE; la procedencia incrustada en `desktop.jar` declara el commit `T`
  en estado `CLEAN`.
- SBOM CycloneDX 1.5 con 117 componentes (`GeoCeDG 1.2.3`); 56 componentes de ejecución resueltos,
  como en 1.2.2; 51 JAR incluidos, 39 externos.
- Aviso `NC_DISTRIBUTION_NOTICE.txt` con su marca; ningún aviso `INTERNAL`; bloque legal sin cambios
  (`LICENSES/manifest.json`, manifiesto de acceso al código fuente y disposición de componentes con las
  mismas identidades que 1.2.2).
- `tools/release/licensing-impact-delta.ps1` frente a la línea base D1 aprobada:
  `NO_MATERIAL_LICENSING_DELTA`, 0 hallazgos materiales, 2 informativos (`common.jar` y
  `common-jre.jar` reconstruidos: producto propio).
- Frente a la app-image publicada de 1.2.2: 433 ficheros en ambas, 10 distintos y ninguno añadido ni
  quitado: los tres JAR propios, el lanzador y su `.cfg` (sólo `-Djpackage.app-version`),
  `.jpackage.xml`, el registro de distribución instalado, `legal/assets-manifest.yml` (los tres iconos
  de U2-R1), `legal/resolved-runtime-components.json` y la imagen `runtime/lib/modules` (mismo tamaño y
  misma lista de módulos; su contenido cambia en cada construcción, también entre los candidatos de
  1.2.2).
- El ZIP contiene exactamente los 433 ficheros de la app-image con sus SHA-256.
- El manifiesto de construcción conserva el mensaje heredado «FINAL AUTHOR/LEGAL REVIEW REQUIRED»; se
  registra como hecho. No se extraen conclusiones jurídicas.

## 4. D-PKG-VERIFY

Obligación del autor (registro de cierre de DXF-BATCH, anexo C pt. 2), no aplazada por D-P0-1. Se
comprobó en dos niveles, sin modificar el paquete:

1. **En el producto empaquetado.** Un agente Java de prueba (`-javaagent` por `JAVA_TOOL_OPTIONS`,
   fuera del árbol) se ejecuta dentro del `GeoCeDG.exe` sin modificar de una copia externa de la
   app-image, verificada fichero a fichero contra `app-image.SHA256SUMS.txt` y comprobada intacta
   después. El anfitrión es el producto empaquetado y el código del producto lanza el verificador O1-B
   con el lanzador empaquetado real.
2. **Sonda O1-B reutilizada** (`O1BMeasurementProbeTest`, idéntica byte a byte a la archivada,
   SHA-256 `656e0d02…`), con `-Ds6.packaged=<GeoCeDG.exe de la app-image NC 1.2.3>`: anfitrión de
   desarrollo y verificador del paquete.

| Escenario | Nivel 1: anfitrión = producto empaquetado | Nivel 2: sonda O1-B reutilizada | O1-B §5.2 |
|---|---|---|---|
| `VALID`, 642 objetos (×3) | 2,18–2,25 s | 2,42–2,46 s | ≈2,4 s |
| `VALID`, 3 202 objetos (×3) | 4,30–4,35 s | 5,33–5,40 s | ≈5,4 s |
| `VALID`, 13 442 objetos (×3) | 15,5–15,7 s; pico de heap del verificador 324–374 MiB; working set 513–592 MiB | 20,2–20,3 s; 323–325 MiB; 492–516 MiB | ≈20,3 s |
| archivo dañado (`geogebra.xml` truncado, petición coherente) | `INVALID` (XMLParseException), 1,35 s | — | — |
| Cancel al segundo de la verificación mayor (×3) | `CANCELLED` en 1,02–1,03 s; coste 35–38 ms | `CANCELLED` en 1,05–1,09 s; coste 15–19 ms | — |
| montón insuficiente: el lanzador real con `-Xmx96m` | `OUT_OF_MEMORY`, salida 87, 15,7 s | — | — |
| fallo del proceso auxiliar: su proceso terminado a 1,5 s | `ABNORMAL_EXIT` («no response, exit 1») | — | — |
| lanzador ausente | `LAUNCH_FAILED` en 2 ms | — | — |
| ruta del producto: Cancel mientras un lote de 64 entidades sobre 13 442 objetos verifica su copia de recuperación | `CANCELLED` (causa `CANCELLED`, «during the recovery verification»), documento idéntico, referencias 1 344 → 1 344, disponibilidad de Deshacer sin cambios; segundo intento `COMPLETED` (+640 objetos, verificación de recuperación 15,1 s) | — | — |

En cada fila del nivel 1: ningún proceso del árbol vivo después, ningún directorio privado
`geocedg-recovery-*` nuevo, construcción del documento activo y su marca de guardado sin cambios, y
todos los procesos del árbol con el ejecutable del lanzador empaquetado. Lanzado desde el producto, el
lanzador ejecuta la JVM del verificador en su propio proceso (árbol de 1); lanzado desde la JVM de
pruebas, el árbol fue de 2 procesos. En ambos casos no sobrevivió ninguno.

| # | Comprobación exigida (instrucción, R2.3) | Resultado |
|---|---|---|
| 1 | arranque desde el lanzador real | **cumplida**: el anfitrión es el `GeoCeDG.exe` empaquetado y cada verificación arranca el mismo lanzador con `--recovery-archive-verifier` |
| 2 | verificación nativa correcta del archivo de recuperación | **cumplida**: `VALID` en los tres tamaños, `INVALID` para el archivo dañado |
| 3 | respuesta válida del protocolo | **cumplida**: respuestas leídas por el lector estricto y ligadas a su petición (`VALID`, `INVALID`, `OUT_OF_MEMORY` con salida 87). `PROTOCOL_ERROR` no se puede provocar con el lanzador real sin alterarlo; lo cubren las pruebas registradas del verificador |
| 4 | cancelación durante la verificación | **cumplida**: directa (×3 en cada nivel) y en la ruta del producto |
| 5 | fallo del proceso auxiliar y recursos insuficientes | **cumplida**: `ABNORMAL_EXIT`, `OUT_OF_MEMORY` y `LAUNCH_FAILED`, todos sin mutación |
| 6 | terminación del árbol de procesos | **cumplida**: ningún superviviente en ninguna fila ni tras cerrar la aplicación |
| 7 | ausencia de residuos nuevos inesperados | **cumplida**: ningún directorio privado; tras el cierre, el temporal aislado sólo contiene entradas estándar de la JVM, FlatLaf y JNA |
| 8 | ningún cambio en el documento activo | **cumplida**: construcción y marca de guardado idénticas antes y después de cada verificación y de cada Cancel |
| 9 | coherencia con la composición empaquetada y sus opciones JVM | **cumplida**: `runtime/bin` sin ejecutables, `GeoCeDG.cfg` sin `-Xmx` (heap máximo del anfitrión 8 152 MiB, la cuarta parte de la memoria), clases cargadas desde `app/desktop.jar`, runtime de la imagen; el verificador hereda el heap máximo del anfitrión por `JAVA_TOOL_OPTIONS` y lo respeta (prueba de `-Xmx96m`) |

La «ruta del producto real» del plan P0 §5.2 (importación por lotes con Cancel durante la comprobación
de la copia de recuperación y segundo intento completo) se ejecutó dentro del producto empaquetado con
los puertos de interfaz del lote; los diálogos Swing reales los cubren las pruebas W registradas y el
smoke del autor.

Residual: ninguna de las dos comprobaciones es una prueba registrada. La carencia «sin prueba
registrada» de BT-74 sigue abierta y su destino es la decisión reservada D-P0-9 (a).

## 5. Smoke del producto empaquetado

Smoke técnico del coordinador sobre binarios reales. No sustituye el smoke del autor, que sigue siendo
suyo. SMK-1 a SMK-9 de DXF-BATCH no se repiten: el código de producto no cambia y este smoke aporta la
evidencia nueva que exige el empaquetado (R2.4).

| Comprobación | Evidencia | Resultado |
|---|---|---|
| Arranque | `GeoCeDG.exe` sin modificar de una copia de la app-image igual fichero a fichero al paquete; runtime de la imagen; *class path* dentro de `app/`; título `GeoCeDG 1.2.3`; cierre ordinario de la ventana con código de salida 0 | PASS |
| Textos y perfil | «Acerca de» en inglés y español: `GeoCeDG 1.2.3`, fecha de versión `2026-12-01`, condición de distribución NC; procedencia `CLEAN` en `T` | PASS |
| Importación DXF automática | lotes de 64, 256 («moderado») y 1 024 entidades `P6`, y uno pequeño mixto de 7 entidades (4 convertidas, 1 aproximada, 1 conservada tras fallar la aproximación y 1 no convertible); todos `COMPLETED` | PASS |
| Cancelación | §4: Cancel directo y en la ruta del producto, sin cambios en el documento | PASS |
| Undo/Redo | un Deshacer restaura documento y referencias (1 408 → 1 344 y 1 415 → 1 408); un Rehacer devuelve el lote completo | PASS |
| Guardar y reabrir `.cedg` | guardado nativo (830 126 bytes, 14 188 objetos, 1 415 referencias); reapertura en un proceso nuevo con `GeoCeDG.exe <archivo>`: mismos objetos, etiquetas y referencias, y título con el nombre del archivo. Recarga del mismo archivo en la aplicación abierta (`loadFile`): construcción idéntica a la guardada. Con la carga de arranque, véase OBS-123-1 (§8) | PASS con observación |
| Proceso auxiliar O1-B | §4 | PASS |
| Integridad del paquete durante el uso | los 433 ficheros de la app-image iguales antes y después de cada ejecución; ningún proceso superviviente; temporal sin `geocedg-recovery-*` ni archivos de Deshacer tras el cierre | PASS |
| Instalación, asociación, actualización y desinstalación | Windows Sandbox sin red (Windows 10.0.26100), nunca en la máquina del autor: MSI publicado de 1.2.2 (código 0) → documento creado y guardado por 1.2.2 instalado → MSI de 1.2.3 (código 0) | PASS |
| — tras la actualización | una sola entrada instalada, 1.2.3, con código de producto nuevo; ficheros instalados iguales a la app-image salvo el marcador de jpackage (`.jpackage.xml` → `.package`); asociación `.cedg` al `GeoCeDG.exe` instalado; preferencias idénticas byte a byte; documento intacto | PASS |
| — apertura por doble clic | el documento de 1.2.2 se abre con 1.2.3 por la asociación: 5 objetos, construcción idéntica, título correcto | PASS |
| — desinstalación MSI | sin entrada, asociación ni accesos directos; el documento y las preferencias del usuario se conservan | PASS |
| — instalador EXE | `/qn` instala la misma imagen y su desinstalación deja el mismo estado | PASS |

El primer intento en Windows Sandbox no llegó a ejecutar nada: la sesión de usuario no existía hasta
conectar un cliente (`wsb connect`); la evidencia lo conserva.

## 6. Recursos y memoria

- Se mantiene el modelo conservador de admisión aprobado. Todos los lotes ensayados se admitieron; el
  de 1 024 entidades pidió una segunda aceptación por la reestimación, como prevé el contrato.
- Heap máximo del anfitrión empaquetado: 8 152 MiB (la cuarta parte de la memoria física, sin `-Xmx` en
  el `.cfg`); el verificador recibe el mismo máximo y su pico fue de 324–374 MiB con 13 442 objetos.
- En ningún escenario hubo fallos de memoria no provocados, bloqueos ni procesos auxiliares huérfanos.
  El único `OUT_OF_MEMORY` es el inducido con `-Xmx96m`, que terminó antes de mutar nada.
- D-MEM-PHYS sigue como deuda de caracterización general; no se abrió ninguna campaña de memoria física.

## 7. R3 — candidato congelado

| Elemento | Valor congelado |
|---|---|
| Candidato técnico | `503994b68553940b33b800d0281214eedbbfe8e6`, árbol `3408f843952cd2f40f0c071e47de916dc2429521`, congelado el 2026-12-01 |
| Versión y fecha de versión candidata | `1.2.3`, `2026-12-01` (provisional; §9) |
| Artefactos Windows NC | §3; originales en `artifacts/packaging/windows-1.2.3-nc-candidate/` del worktree de release y copia verificada (todas las sumas de `SHA256SUMS.txt` y de `app-image.SHA256SUMS.txt`) en la misma ruta del checkout principal |
| Manifiesto y SBOM | `build-manifest.json` `130e8bf3…`, `geocedg-windows.cdx.json` `48c7b661…` |
| Evidencia de empaquetado y smoke | `artifacts/agent/geocedg-1.2.3-release-evidence/` del checkout principal: verificaciones, construcción, comprobaciones del paquete, sonda O1-B, agente y ejecuciones dentro del producto (incluidas las de caracterización), Windows Sandbox, borradores de R3 y la instrucción literal; 486 ficheros, `SHA256SUMS` `38c1b7ae17b43fe35bd8e5fefd37b6a5f98e5043f7e7c301e4e04d5e61cc3e60` |
| Limitaciones y deudas aceptadas | §8 |

El candidato y sus artefactos son inmutables para la futura publicación. Los registros posteriores
(R3, R4, R5, aprobación y autorización) son descendientes exclusivamente documentales de `T`. Si
alguna tarea posterior exige modificar los binarios, vuelve a la puerta de R2 y los hashes de §3 no se
actualizan en silencio.

## 8. Deudas, observaciones y riesgos

**Sin cambios.** Las deudas y limitaciones del [registro de estado P0](geocedg_1_2_3_consolidated_status_record.md)
§6, con el aplazamiento D-P0-1 de §6.2, siguen vigentes con sus clases y condiciones. Ningún caso
parcial pasa a `PASS`. En resumen: backlog de endurecimiento de pruebas de DXF-BATCH (D-BT27, D-BT41,
D-BT42, D-BT46, D-BT51, D-PARTIAL, D-FOCAL, D-N6, D-TOKEN) posterior a la publicación; D-MEM-PHYS (DF);
D-MEM, D-O9 y las limitaciones aceptadas de DXF-BATCH, INTEROP y 1.2.2 (AL); D-CU2 (DF, sólo impide un
`FINAL`); `DEBT-INTEROP-TESS-MEM` y `DEBT-INTEROP-CLASSIC-API-SAME-XML` (DF); deudas de la ola anterior
sin decisión; texto de redistribución de los cinco iconos (D-P0-2 b); stash D-STASH.

**Cambios de estado en R1–R2.**

- D-INFRA: **resuelta** (registro R1 §4; `INFRA_UNIT` `ACCEPTED`).
- D-PKG-VERIFY: **satisfecha para el paquete 1.2.3** (§4). Queda la carencia «sin prueba registrada» de
  BT-74, cuyo destino decide el autor (D-P0-9 a).

**Observaciones nuevas, sin defecto material demostrado:**

| Id | Observación | Alcance | Propuesta |
|---|---|---|---|
| OBS-123-1 | Al abrir un documento en el arranque (`GeoCeDG.exe <archivo>`, que es también la apertura por doble clic), cada número auxiliar oculto que fija el grado de un `BSpline` creado por conversión o aproximación queda marcado como dibujable, y su XML gana `<labelMode val="2"/>`: 1 413 etiquetas en un documento con 1 413 `BSpline`. No cambian geometría, valores, definiciones, etiquetas, identidades `geocedgId`, dependencias, visibilidad ni referencias. El mismo archivo cargado en la aplicación ya abierta (`loadFile`) reproduce la construcción guardada sin ninguna diferencia, y es estable tras volver a guardar y cargar. La prueba W registrada, que reabre por el menú Abrir documentos con `BSpline` convertidas, exige esa igualdad y pasó en la `PHASE` aceptada de `ed35b4e8`. Un documento de 1.2.2 sin `BSpline`, abierto por doble clic con 1.2.3, no presenta diferencias | código de producto sin cambios desde `main` (ruta de conversión de A-DXF1 y DXF-BATCH, publicada desde `a59f1faf`); no es una regresión de 1.2.3 | clasificación por el autor: limitación aceptada con deuda posterior a 1.2.3 (corrección y prueba de la carga de arranque), o corrección antes de publicar, lo que crearía un candidato nuevo y repetiría R1–R3 |
| OBS-123-2 | El texto de ayuda `geocedg.action.ImportDxfReference.long_help` afirma que Deshacer y Rehacer nunca cambian las referencias, sin la excepción del lote que la guía ya corrige | cadena de producto; 1.2.3 no cambia el producto | deuda documental posterior a 1.2.3 |
| OBS-123-3 | La imagen `runtime/lib/modules` cambia de bytes en cada construcción con la misma cadena de herramientas (también entre los candidatos de 1.2.2), con el mismo tamaño y la misma lista de módulos | informativa | ninguna |

**Riesgos residuales.**

- Una fecha de versión distinta de `2026-12-01` obliga a reconstruir los paquetes y a repetir la
  puerta de R2.
- La instalación y la actualización se ensayaron sólo en Windows Sandbox (Windows 10.0.26100), no en
  el equipo del autor ni en otras versiones de Windows.
- Los riesgos residuales del registro O1-B §10 no se observaron: lanzamiento bloqueado por política y
  restos si terminan ambos procesos.
- La operación de publicación en GitHub no se ha ensayado; sigue el procedimiento del expediente §7.

## 9. Decisiones reservadas al autor

| # | Decisión | Propuesta del coordinador |
|---|---|---|
| 1 | Fecha de versión de 1.2.3 (D-P0-3) | confirmar `2026-12-01`; otra fecha exige reconstruir y repetir R2 |
| 2 | Aprobación del candidato `T` y de sus nueve artefactos NC como GeoCeDG 1.2.3 | registro de aprobación según el expediente §1, con el texto literal del autor |
| 3 | Clasificación de OBS-123-1 (carga de arranque) | aceptarla como limitación con deuda posterior a 1.2.3; si el autor exige corregirla antes de publicar, nuevo candidato y repetición de R1–R3 |
| 4 | Cierre sin `FINAL` (D-P0-4) | confirmar `CORE + FOCUSED` (ejecutado y aceptado); `FINAL` exige además autorización expresa y hoy no podría refrescar `final.desktop` (D-CU2) |
| 5 | Título y notas EN/ES; idioma del cuerpo de la GitHub Release | expediente §2 y §4; inglés en la release, como en 1.2.2, salvo que el autor quiera ambos |
| 6 | D-P0-9 (a): destino de la carencia de prueba registrada de BT-74 | inscribirla en el backlog posterior a 1.2.3 junto al endurecimiento de DXF-BATCH, reutilizando el agente de §4 como base de una prueba de empaquetado registrada |
| 7 | D-P0-9 (b): condiciones de reapertura de D-PARTIAL, D-FOCAL, D-N6 y D-TOKEN | aceptar las propuestas del registro de estado P0 §6.2 o fijar otras |
| 8 | D-P0-2 (b): texto `redistribution_status` de los cinco iconos | decisión literal del autor o dejarlo como está (precedente: 1.2.0–1.2.2) |
| 9 | D-P0-2 (c): corrección aplicada del ejemplo de `windows-packaging.md` | ratificarla |
| 10 | Smoke autoral del paquete (plan P0 §5.4) | recomendado antes de aprobar: ZIP o instalador en un entorno a elección del autor, nunca sobre su instalación de trabajo sin decidirlo |
| 11 | Autorización de publicación, después de R4 y R5 | instrucción separada que nombre `P` y su árbol (expediente §7) |

## 10. Verificación de este registro

Cambio exclusivamente documental sobre `T`: `git diff --check`, `STATIC` sobre el descendiente y
`tools/agent/documentary-descendant.ps1 -TechnicalCommit 503994b68553940b33b800d0281214eedbbfe8e6
-DocumentCommit <descendiente>`. Ningún resultado de `T` se atribuye al descendiente como ejecución
nueva.
