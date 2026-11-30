# PRE-G9B-MAINT-A-DXF-BATCH — Puerta I0 → I1: registro

| Campo | Valor |
|---|---|
| Estado | Puerta I0 → I1 ejecutada por la autorización del autor del 2026-11-30 («Continuación autorizada de la puerta I0 → I1», texto literal en el anexo A). Resultado técnico; **no** es una aprobación del autor (`selfApproved=false`) |
| Candidato | **`089ce4cdc5925b192554d9cd690f6de407f82013`** (árbol **`c3937099adc5ea9d1b0894ce74d2f8a67e94c3b7`**): código I0-R5 `676f4e6843d2add85c850edd38b7dd3eadd5350e`, `2e19e87cff583b5679f5273d26432cb021d4a428` y `df7ca2f7f5c6ba2162e1f4b371b7a059682572bd` (árbol `cdc4814e734db9515f14a53efdac9c33316ee461`) más su inventario JUnit; candidato intermedio `c1a947462feabf8034343e2de78c3bb0b128933a` (árbol `46349e5b`), superado. Antes, el registro PHASE `bf46c6c2a60d31dc08e4f30d909dd6eb03959823` (árbol `d41ae9778e3fdd0abf02092d3d9034eb6f5e006b`) y su inventario `0f659b7485ff8ebcef49ba33929fa6d7dd804e17` (árbol `a96daad031ffb1bb59bef87340071d3db8a02426`) |
| Base | `9e79b8b12e428ca52e9d8abb41abf81f92280761` (documentos O1-B), rama `phase/pre-g9b-maint-a-dxf-batch`; `main` publicado `a59f1faf12f900405c64209f719496c33b41dae1` |
| Verificación | Sobre el candidato, con el árbol limpio y los resultados autenticados (`result_hash` recalculado y coincidente): STATIC `verification-ef48cb5c1bb34222b16da3710cbe5e2f` `ACCEPTED`/`COMPLETE`; PHASE `PRE-G9B-MAINT-A-DXF-BATCH` `verification-e3aec80262394063a62a07c5a560fcaa` `ACCEPTED`/`COMPLETE`; INTEGRATION `verification-a58e25456ea34acd9e0070e5a8442ca4` `ACCEPTED`/`COMPLETE`; INFRA_UNIT `verification-aaaa5f510e8d4cd88b6e363700f6f967` `REJECTED_VERIFICATION_CORE` sólo por el pin preexistente de `assets-manifest.yml` (§6) |
| Evidencia | `artifacts/agent/dxf-batch-gate-evidence/` de la copia principal (no versionada), 6122 ficheros, `SHA256SUMS` `d944eea86dc28f13b79be4d1de51d300863727474d64614e8909b77d4130e296`: autorización literal, resúmenes de las revisiones, evidencia de los productores del inventario, ejecuciones del verificador, fallos preexistentes, resultados W locales y caracterización de Checkstyle |

## 1. Encargo

La autorización pide, en secuencia: (1) registrar las tres pruebas de ventana real en la selección
PHASE de DXF-BATCH y actualizar el inventario JUnit y los pines por los mecanismos oficiales;
(2) congelar el candidato y ejecutar STATIC, PHASE y las verificaciones que exija la clasificación
real de los cambios; (3) una revisión independiente final de la puerta sobre el candidato integrado;
(4) revisar los dos fallos preexistentes de la regresión general; (5) una evaluación explícita de
todas las condiciones. Si la puerta queda satisfecha, I1 puede continuar sin otra aprobación
intermedia. No se declara I0 superada si faltan pruebas obligatorias, hay un defecto material o la
auditoría no está completa.

## 2. Registro PHASE e inventario (paso 1)

- **Registro** (`bf46c6c2`, tras el precedente de `PRE-G9B-MAINT-A-DXF1`): fase
  `PRE-G9B-MAINT-A-DXF-BATCH` con `repository.boundary-safety`, `compile.shared.semantic`,
  `compile.desktop.semantic`, `workspace-profile.product` y los dos nodos semánticos; cuatro nodos
  `junit.{shared,desktop}.pre-g9b-maint-a-dxf-batch.{producer,semantic}`; literales de
  `verification-final-coverage.Tests.ps1`: 117 selecciones y 99 selecciones PHASE.
- **Selecciones.** `pre-g9b-maint-a-dxf-batch.shared` (`importer.dxf.*`, `math.bspline.*`) y
  `pre-g9b-maint-a-dxf-batch.desktop`: las suites del lote con las **cuatro pruebas de ventana real**
  (`GeoCeDGDxfBatchWindowTest`, `GeoCeDGDxfBatchS6WindowTest`, `GeoCeDGDxfBatchO1WindowTest` y la
  nueva `GeoCeDGDxfBatchRoutesWindowTest`), más las suites de no regresión de las rutas tocadas
  (DXF1, RC, DXF0, Undo y recuperación de F3, Undo nativo de CU7, disposiciones de control, Insertar
  archivo, Protocolo de Construcción, ciclo de vida del documento, registro de acciones, hoja ISO-A,
  inspección viva, perfil).
- **Inventario por los productores oficiales** (todas las ejecuciones `COMPLETED` con salida 0):
  sobre `bf46c6c2`, descubrimiento compartido 7353 → 7359 y Desktop 2729 → 2780; selecciones
  ejecutadas: DXF-BATCH compartida 132, DXF-BATCH Desktop 213, y las tres selecciones con
  `importer.dxf.*` que ya cubrían `DxfBatchModelTest` sin estar renovadas (`dxf0`, `dxf0-rc`,
  `dxf0-exp`, +6 cada una) y `final.shared` (8330 → 8336). Tras I0-R5 la selección Desktop llega a
  226 identidades en 27 clases.
- **`final.desktop` no se renueva**: el actualizador rechaza la evidencia ejecutada con fallos y
  `PreG9BCu2AuthorModelConsumerTest` falla en la base publicada (§5). `FINAL` no está autorizado.

## 3. Primera revisión independiente (sobre `bf46c6c2`)

Revisión estática de solo lectura por un agente independiente. **Ningún defecto de aislamiento, de
rollback ni de Undo** en una ruta normal o probada; **la puerta no se cumplía** tal como está escrita
§18.1:

| Hallazgo | Severidad | Resumen |
|---|---|---|
| F1 | MATERIAL | El nivel W no demostraba el aislamiento, el Undo único, el Redo ni la persistencia y reapertura como define §18.1: Undo, Redo y guardar por API, reapertura sin ventana, sin menús, sin arrastrar y soltar, sin segunda ventana, sin `exit`/`exitFrame`, sin las rutas del paso 4 con el anfitrión vivo, Cancelar sólo en mitad de la confirmación y el lote no se iniciaba por el menú y los diálogos reales |
| F2 | SIGNIFICANT | `start()` sin protección tras abrir la guarda: un `Error` dejaba la guarda abierta para siempre |
| F3 | SIGNIFICANT | BT-64 (d), (e), (f) y BT-65 sin pruebas |
| F4 | SIGNIFICANT | inventario de rutas incompleto; la ruta de soltar de la vista Gráficos creaba objetos sin consultar la guarda central; la frescura entre porciones no veía un cambio de la construcción con el Undo del núcleo inactivo |
| F5 a F9 | MINOR | `begun` tras desacoplar el historial; restauración decidida por el estado de la interfaz; error entre `attach()` y la publicación; aviso de Redo rechazado bajo el monitor de Undo; umbral W débil, texto de progreso y `exitFrame` sin comprobar |
| F10 | MINOR | reproducción del Protocolo no suspendida (N3, asignado a I1) |

## 4. Correcciones I0-R5, dentro del diseño aprobado

| Commit | Contenido |
|---|---|
| `676f4e68` | F2: todo fallo con la guarda abierta llega a un estado terminal; el resultado del cálculo se publica con reintento. F5/F6: la sesión se captura antes de desacoplar, `begun` en cuanto existe la línea base temporal, y la restauración se decide por el historial desacoplado. F4: frescura entre porciones con el recuento de objetos; `GeoCeDGEuclidianViewTransferHandler` (subclase de GeoCeDG) consulta la guarda en las vistas Gráficos 1 y 2. F7: el compañero se registra justo tras el punto de linealización y la publicación y el borrado de comandos temporales se completan si un error interrumpe la fase final. F8: aviso de Redo rechazado fuera del monitor, sin mover la actividad del historial. **Hallazgo del nuevo oráculo BT-65:** cada lote dejaba en disco el archivo del estado Undo inicial del anfitrión auxiliar; ahora se borra antes de liberarlo. Pruebas: `GeoCeDGDxfBatchGateTest` (D) y `GeoCeDGDxfBatchRoutesWindowTest` (W); oráculo e inventario ampliados en `GeoCeDGDxfBatchI0Test` |
| `2e19e87c` | Segunda revisión: N1, el Cancelar retirado de la fase final (botón deshabilitado) responde a un clic «use Deshacer» sin cancelar nunca; N2, un fallo durante `RESTORING` no se declara «sin cambios» y el último recurso captura también errores; N3, el anfitrión se libera siempre; N4, la sesión se captura dentro del monitor, con el historial ya quiescente. W: todos los Cancelar son clics de ratón reales en la cola del sistema; la construcción reabierta es idéntica a la confirmada |
| `df7ca2f7` | Seguimiento: R1, una vez en `RESTORING` la restauración certificada se ejecuta siempre (también si falla su presentación o no puede encolarse); R3 parcial y R4 |

Detalles de diseño de las pruebas W observados y documentados: Escape enviado a cualquier ventana
llega al diálogo modal de progreso, que es el propietario del foco, y cancela el lote; el Cancelar
de la fase final está deshabilitado y su clic se responde; el soltar de texto heredado necesita la
posición real del ratón, así que el control negativo de esa ruta es `canImport`.

**Observación fuera de alcance (lectura de código, no verificada en ejecución):** Insertar archivo
libera sus anfitriones por la misma `releaseInsertionHelper`, que no borra su estado Undo inicial;
no se ha cambiado.

## 5. Fallos preexistentes de la regresión general (paso 4)

| Prueba | Base `main` `a59f1faf` | Candidato | Conclusión |
|---|---|---|---|
| `G9U1Revision3AlgebraEditingDiagnostic.authorRevision3ExercisesEveryOrdinaryAlgebraEditRoute` | pasa (el archivo de humo del autor existe en la copia principal) | falló en la regresión completa porque el archivo de humo del autor no estaba en el worktree (`isRegularFile` falso); con una copia byte a byte (SHA-256 `351955499d47d0407ab11c906da6e9b6d2ab636b0beef4e67c3edfddecccd939`, el sellado por la prueba) en el directorio ignorado del worktree, **pasa** sobre `0f659b74` | fallo de entorno, no de producto |
| `PreG9BCu2AuthorModelConsumerTest.theCertificateIsTheSingleClosureAuthority` | **falla** (8 pruebas, 1 fallo) | falla con un mensaje **idéntico byte a byte** (mismo conjunto de casos) | preexistente: raíz de la costura de `e_2` en el núcleo de lugares; el lote no toca `kernel`, `locus` ni la intersección (diff de producto sólo en el importador DXF, el paquete del lote y Desktop) |

Ninguno afecta a las garantías de DXF-BATCH: el primero es un diagnóstico de edición algebraica
sobre un archivo del autor; el segundo, un certificado de cierre de lugares del núcleo. Evidencia
conservada en ``artifacts/agent/dxf-batch-gate-evidence`/preexisting-failures/`.

## 6. Verificación del candidato

| Perfil | Ejecución | Resultado | `result_hash` |
|---|---|---|---|
| STATIC | `verification-ef48cb5c1bb34222b16da3710cbe5e2f` | `ACCEPTED`/`COMPLETE`; 3 de 3 contratos; sólo los diagnósticos permanentes (gobernanza `DIAGNOSTIC_FINDING`, consistencia histórica `DIAGNOSTIC_UNAVAILABLE`) | `879cbc1aca0830037a2eff3dbd6dc1e55dd90a13dcfa1248a6c9b015fec51655` |
| PHASE `PRE-G9B-MAINT-A-DXF-BATCH` | `verification-e3aec80262394063a62a07c5a560fcaa` | `ACCEPTED`/`COMPLETE`; 6 de 6 contratos; selección compartida 132 y Desktop 226 identidades, con las cuatro pruebas W ejecutadas (ninguna omitida) | `8d10eaaa8d588363f0a2ba792d3f10bb3f00771bc51727faba3e139f4f9c7f97` |
| INFRA_UNIT | `verification-aaaa5f510e8d4cd88b6e363700f6f967` | `REJECTED_VERIFICATION_CORE`/`COMPLETE`; 21 de 22: `infra.final-coverage` satisfecho con el registro nuevo; sólo `infra.static-semantic` falla con «hash differs geocedg/resources/assets-manifest.yml», la deuda preexistente que se mantiene visible sin corregir ni dispensar | `aa15fd3a8e4175b139346fd358a63a11e75ced43b27b7df8ffb78acce2bf9b3c` |
| INTEGRATION | `verification-a58e25456ea34acd9e0070e5a8442ca4` | `ACCEPTED`/`COMPLETE`; 18 de 18 contratos; diagnósticos: los dos permanentes y `checkstyle.desktop-test` `DIAGNOSTIC_FINDING` (ver abajo) | `29b6a226b5daa1cd0d573bfb9aee142ba12d8045448a5619a37c3bdc432e1892` |

- **Diagnóstico nuevo de Checkstyle.** El proceso de Checkstyle de las pruebas Desktop se queda sin
  memoria (`OutOfMemoryError: Java heap space` al procesar `R5ReferenceCreationDesktopTest.java`,
  un fichero ajeno al lote). Se reproduce con la tarea sola sobre el candidato; sobre `main`
  `a59f1faf` la misma tarea termina bien. Es, por tanto, un efecto de esta rama (el corpus de
  pruebas añadido) sobre un diagnóstico que no afecta a la aceptación. Los ficheros nuevos y tocados
  del lote no tienen avisos de Checkstyle. Se lleva a I1 (reducir avisos o ajustar la memoria de la
  tarea, esto último con su propia justificación porque toca la configuración de build).
- **Ejecuciones intermedias, superadas:** sobre `c1a94746` (código `676f4e68`), STATIC
  `verification-56859aa249cb4eb7b94a26ecafe555f2` (`8736f63cfaa296e222e01f9fad90c1f9ccbc64a0943e61347542237c816797d6`)
  y PHASE `verification-6ef44ec23eb9412f8a29985c598003d6`
  (`f8a8b856b9cfa2ae2cd3f9e1f2431007f0a2745ceef7425d0373b705359d7dff`), ambas `ACCEPTED`/`COMPLETE`.
- **Regresión general de Desktop** (`org.geocedg.desktop.*`) sobre el candidato: 1781 pruebas en 230 clases, 1 fallo y ninguna omitida; el único fallo es `PreG9BCu2AuthorModelConsumerTest`, el preexistente de §5 (el diagnóstico Revision3 pasa con el archivo del autor). Evidencia en `artifacts/agent/dxf-batch-gate-full-regression-089ce4cd/` de la copia principal, `SHA256SUMS` `dd1aba150c9a0451da4856110926f74f9c45e688c58e07fe1c4977d1e2a58e39`; durante la ejecución sólo estaban sin confirmar los cinco documentos de este registro

## 7. Segunda revisión independiente y seguimiento

Revisión estática por un agente nuevo sobre `676f4e68`, con verificación de cierre sobre
`2e19e87c` y `df7ca2f7`:

- **Ningún hallazgo MATERIAL.** F1, F2, F5, F7, F8 y F9 cerrados; F3 cerrado con residuo menor
  (el detector (e) se prueba sobre una carga sintética con el mismo envoltorio); F4 parcialmente
  (la clasificación de hilos es nominal y la API sólo se cuenta: S3 sigue en I1); F6 cerrado; F10 en
  I1.
- N1 y N2 (SIGNIFICANT) cerrados en `2e19e87c`; la regresión R1 (SIGNIFICANT) que introdujo la
  corrección de N2 cerrada en `df7ca2f7`; R4 cerrado.
- **Llevados a I1** (MINOR, con acuerdo del revisor): R2 (un error en la presentación del
  aislamiento deja el documento aislado sin diálogo; seguro para la persistencia), R3 (tras un
  almacén inicial fallido del anfitrión, la liberación espera 2 s y borra el archivo después del
  estado terminal), R5 (dos errores consecutivos dentro del propio bloque de recuperación del
  rollback cierran la guarda con el historial desacoplado, informado como fallo de restauración), N5
  (el recuento de objetos no ve cambios que lo conservan), N6 (el oráculo de archivos temporales usa el
  directorio temporal compartido), N7 (resto de S3), N8 (mover la ventana de SMK-9 no se ejerce).
- Conclusión del revisor: «With no MATERIAL or SIGNIFICANT finding open, the integrated candidate
  satisfies conditions 1–9 and 11 of the I0 → I1 gate on static review. Condition 10 still depends
  on the official run of the PHASE selection, including the four W classes».

## 8. Evaluación de la puerta (contrato §18.1)

### 8.1 Condiciones I0 → I1

| # | Condición (§18.1) | Estado | Evidencia |
|---|---|---|---|
| 1 | ningún defecto de aislamiento demostrado | **se cumple** | W: rutas probadas con el anfitrión auxiliar vivo (paso 4) y con objetos provisionales (atajos de dos ventanas, cierre de ventana por la cola y directo, todos los elementos de menú del documento, `exit`, `exitFrame`, soltar sobre la vista y sobre el marco) sin efecto y con motivo visible; D: inventario de 139 acciones rechazadas, barrido del espacio de atajos, vistas y oyentes AWT clasificados, API enumerada, ruta de soltar guardada (I0-R5). Resto de S3 (clasificación de hilos, controles negativos por clase) en I1 |
| 2 | ningún estado parcial persistido o consumible | **se cumple** | W: Guardar, Guardar como, Abrir, Nuevo, Cerrar, Exportar imagen, importar, Deshacer y Rehacer rechazados en preparación y confirmación; archivo intacto; nada publicado durante el paso 4 (resumen de la construcción constante) |
| 3 | Undo/Redo e identidades coherentes | **se cumple** | W: un único paso nuevo; Deshacer y Rehacer por sus elementos de menú restauran construcción y referencias; la construcción reabierta es idéntica a la confirmada. D: Redo rechazado sin cambios ni actividad (F8) |
| 4 | la cancelación restaura el estado previo de forma verificable | **se cumple** | W: oráculo completo (con los campos de BT-65) igual al previo tras Cancelar al principio, en mitad y entre porciones cerca del final. D: BT-58, BT-63, BT-67 (historial, almacén y construcción, con control negativo), BT-33 en cada subpaso de la restauración (último recurso con copia verificada igual al documento previo), fallos con el historial desacoplado (F5/F6), fallo de la presentación de la restauración (R1), error al entrar en el último recurso (N2) |
| 5 | las tareas tardías no pueden modificarlo tras el rollback | **se cumple** | token y generación por documento, línea base de cierre y recomprobación de quiescencia (pruebas I0); resultado del cálculo publicado con reintento (F2); estado Undo del anfitrión borrado antes del estado terminal salvo el residuo menor R3 |
| 6 | efectos fuera del documento resueltos | **se cumple** | BT-64 (a) a (f) en D (segundo documento con su regresión negativa, detector de despacho anidado de dos clases, consumo heredado de «Guardar copia verificada» clasificado como deuda O-23: un paso por objeto de color automático); BT-65 en D y W (archivos temporales de Undo, cola de eventos, recientes, marco activo); fuga del archivo de Undo del anfitrión auxiliar encontrada y corregida; verificación del archivo de recuperación en una JVM separada (O1-B) |
| 7 | interfaz real usable y cancelable | **se cumple** | W: lote iniciado por el menú real con el selector de archivos, la transformación, el modo y la aceptación reales; nueva aceptación real respondida; Cancelar por clic de ratón real al principio, en mitad, cerca del final; un clic durante la última porción o la fase final se responde «use Deshacer» con el botón deshabilitado (BT-7); latencia máxima 490 ms con 400 ms inyectados por entidad (acotada por la porción), < 250 ms en la prueba O1 W |
| 8 | ningún contrato aprobado fuera del alcance alterado | **se cumple** | sólo cambia el contrato propio del lote (revisión 13, dentro del diseño); el aislamiento de Insertar archivo también rechaza ahora soltar sobre las vistas, coherente con su regla |
| 9 | impacto upstream dentro del diseño auditado | **se cumple** | ningún fichero heredado nuevo; la guarda de soltar es una subclase de GeoCeDG instalada por el `setTransferHandler` público; el único cambio upstream sigue siendo el de S6 en `ConstructionProtocolViewD`, aprobado por el autor |
| 10 | pruebas focales y verificación exigible satisfactorias | **se cumple**: STATIC, PHASE e INTEGRATION aceptadas; INFRA_UNIT sólo con la deuda preexistente; pruebas focales verdes | §6 |
| 11 | una revisión independiente confirma que el piloto demuestra el protocolo | **se cumple** | §7: sin hallazgos MATERIAL ni SIGNIFICANT abiertos; menores llevados a I1 con el acuerdo del revisor |

### 8.2 Los nueve puntos de DB-34 en nivel W

| Punto | Demostración en ventana real |
|---|---|
| interfaz con respuesta durante la confirmación | `GeoCeDGDxfBatchWindowTest` (latencia < 1000 ms afirmada; texto de progreso afirmado), `GeoCeDGDxfBatchO1WindowTest` (< 250 ms durante la verificación), `GeoCeDGDxfBatchRoutesWindowTest` (latencia acotada por las porciones) |
| cancelación efectiva | clics de ratón reales sobre Cancelar al principio, en mitad y cerca del final; Escape en el diálogo |
| visualización provisional | trazo discontinuo dibujado durante la confirmación y continuo tras ella; texto «Import in progress — provisional changes» |
| aislamiento de operaciones externas | rutas de §8.1 condición 1, en preparación y en confirmación, con dos ventanas |
| Undo único | un paso nuevo; Deshacer por su elemento de menú |
| Redo | Rehacer por su elemento de menú: construcción y referencias |
| restauración integral | oráculo completo igual al previo (`[]`) en las tres cancelaciones |
| ausencia de efectos globales indebidos | índice de color, archivos temporales de Undo, cola de eventos, recientes y marco activo iguales; marco del anfitrión liberado |
| persistencia y reapertura coherentes | Guardar por su elemento de menú; reapertura por Abrir en una segunda ventana real, con la construcción idéntica |

### 8.3 Resultado

Ninguna condición falla, ninguna prueba obligatoria falta, no hay defectos materiales abiertos y la
auditoría independiente está completa. **Estado de salida: «DXF-BATCH-I0 — VERTICAL PILOT VERIFIED —
IMPLEMENTATION CONTINUATION AUTHORIZED»** (instrucción §13 y prompt de implementación). Por la
autorización del autor, I1 continúa sin otra aprobación intermedia, dentro del alcance productivo
ya aprobado. Esto **no** es una aprobación del autor (`selfApproved=false`).

Llevado a I1, además de su plan (§11 del informe del piloto): R2, R3, R5, N5, N6, N7 (resto de S3),
N8 (mover la ventana en SMK-9), los residuos de F2 y F8, F10/N3 (reproducción del Protocolo) y el
diagnóstico de Checkstyle de §6. Se conservan: versión `1.2.2`; `FINAL = NOT EXECUTED`;
`INFRA_UNIT = REJECTED` por el pin preexistente de `assets-manifest.yml`; G9B
`DESIGNED — NOT AUTHORIZED`. Sin push, promoción a `main`, etiquetas, releases ni paquetes.

## 9. Entradas del stash

Las tres entradas `o1b-docs-during-static-*` se crearon al apartar los documentos de O1-B durante
cada STATIC con el árbol limpio:

| Entrada | Commit | Base | Archivos sin seguimiento | Líneas que no están en ningún commit conservado |
|---|---|---|---|---|
| `stash@{0}` `o1b-docs-during-static-adb9c8ae` | `cbb038fd0b1ec515869c6a12c7e44c3ec3c0c43a` | `adb9c8ae` | `6a6a455fdd0e9070596f16df56abccd5c38d330a` | 16 (borrador del registro O1-B: identidades y cifras de W de un candidato intermedio) |
| `stash@{1}` `o1b-docs-during-static-7094cbf4` | `b34923b258a1b8fd325f0037e0be57093e4f8d3d` | `7094cbf4` | `0d3570ba355fb9f98c7eeeb8d10a3e4a5b20e384` | 41 (contrato y registro: redacciones y cifras previas a la revisión) |
| `stash@{2}` `o1b-docs-during-static-a69d7722` | `d558a63c79b9b59843caf30438f036130c29720f` | `a69d7722` | `a2bb2e3c92f87709b50759775b81a197b83b3832` | 56 (matriz, contrato y registro) |

Comprobación: se comparó cada archivo de cada entrada con el commit documental `9e79b8b1`. Las tres
contienen redacciones y cifras de candidatos intermedios que no están en ningún commit (por ejemplo,
la medición W «Cancelar en 33 ms, 74 muestras, 3,9 s, 211 MiB» del primer candidato). Como la
autorización sólo permite eliminarlas si no contienen datos exclusivos, **no se ha eliminado ninguna**;
se conservan sin cambios.

## Anexo A. Autorización del autor (2026-11-30, literal)

GeoCeDG — Continuación autorizada de la puerta I0 → I1
AUTORIZO continuar y completar la puerta I0 → I1 de DXF-BATCH, conforme al contrato y a la autorización condicional de implementación vigentes.
La resolución O1-B se considera técnicamente satisfactoria como candidato, con las limitaciones y resultados documentados. No requiere otra investigación general.
Ejecutar secuencialmente:

1. Registrar las tres pruebas de ventana real en la selección PHASE DXF-BATCH, actualizar el inventario JUnit y los pines mediante los mecanismos oficiales.
2. Congelar el candidato exacto y ejecutar STATIC, PHASE y las verificaciones adicionales exigidas por el clasificador real de cambios.
3. Encargar una revisión independiente final de la puerta I0 → I1 sobre el candidato integrado, incluyendo O1-B, aislamiento, Undo/Redo, rollback, estado global, procesos auxiliares y compatibilidad.
4. Revisar los dos fallos preexistentes de la regresión general, conservar su evidencia y comprobar que ninguno afecta a las garantías de DXF-BATCH.
5. Emitir una evaluación explícita de todas las condiciones de la puerta I0 → I1.

Si la puerta queda completamente satisfecha, AUTORIZO continuar con I1 sin solicitar otra aprobación intermedia, dentro del alcance productivo ya aprobado.
No declarar I0 superada si faltan pruebas obligatorias, existe un defecto material o no se ha completado la auditoría.
Respecto a las tres entradas `o1b-docs-during-static-*` del stash: autorizo eliminarlas individualmente solo tras verificar que todo su contenido está incorporado en commits conservados, que no contienen datos exclusivos y que ninguna sesión las necesita. Registrar sus identidades y la comprobación realizada.
Mantener las limitaciones:

* No publicar en `main`.
* No ejecutar `FINAL` sin autorización.
* No modificar la versión 1.2.2.
* No iniciar G9B.
* No promover resultados a `PASS — AUTHOR APPROVED`.

Entregar el resultado de la puerta y, si se supera, continuar autónomamente con la implementación I1 y su verificación, hasta obtener un candidato listo para smoke autoral.
