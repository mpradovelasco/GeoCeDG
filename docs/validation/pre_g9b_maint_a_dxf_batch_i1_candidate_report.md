# PRE-G9B-MAINT-A-DXF-BATCH — informe del candidato I1

| Campo | Valor |
|---|---|
| Estado | **DXF-BATCH — IMPLEMENTED AND VERIFIED CANDIDATE — PENDING AUTHOR SMOKE AND APPROVAL** (estado de salida máximo de la instrucción §13 para I1). Resultado técnico; **no** es una aprobación del autor (`selfApproved=false`). `AUTHOR_SMOKE = PENDING` |
| Autorización | «Continuación autorizada de la puerta I0 → I1» (2026-11-30, literal en el anexo A del [registro de la puerta](pre_g9b_maint_a_dxf_batch_i0_i1_gate_record.md)): superada la puerta, I1 continúa «sin solicitar otra aprobación intermedia, dentro del alcance productivo ya aprobado», hasta un candidato listo para el smoke del autor |
| Candidato | **`cea0b1ec18209e05948957b5906a8691aab27871`** (árbol **`ce31610a8ac546c655ef892026b225e4d005e578`**): código `fc37bfda124cda5a78fb6d0afe7eca445fc46471` (árbol `bb693c76`) más su inventario JUnit; candidato intermedio `6f2fd7583b09fd4a03351b62939ecd7dc1cfd51a` (árbol `718cb530`), superado tras la revisión final |
| Base | candidato de la puerta `089ce4cdc5925b192554d9cd690f6de407f82013` y su registro `509ff74773`; `main` publicado `a59f1faf12f900405c64209f719496c33b41dae1`; rama `phase/pre-g9b-maint-a-dxf-batch` |
| Contrato | [`cedg-dxf-batch-import/v1`](../../geocedg/specs/import/dxf-batch-import.md) revisión 13 (sin cambios en I1) |
| Verificación | Sobre el candidato, con el árbol limpio y los resultados autenticados: STATIC `verification-35932d9a8a3c4dd2b9a39f7676fc668e` `ACCEPTED`/`COMPLETE`; PHASE `PRE-G9B-MAINT-A-DXF-BATCH` `verification-13fb49d1a56d44a0a0855a456c600e31` `ACCEPTED`/`COMPLETE`; INTEGRATION `verification-48f86b220df84e71ac8c7051f8453c68` `ACCEPTED`/`COMPLETE`; INFRA_UNIT `verification-6a0e14a355794e69876c8c36472fdc58` `REJECTED_VERIFICATION_CORE` sólo por el pin preexistente de `assets-manifest.yml` (§12) |
| Evidencia | `artifacts/agent/dxf-batch-i1-evidence/` de la copia principal (no versionada), 4 870 ficheros, `SHA256SUMS` `2c18b585c566672b2ba86bd9c09ad04b1cc63102ee72f301bd803ff2a68000ba`: autorización literal, resumen de la revisión final, salidas de la calibración (series 1 a 8) con sus ajustes y la sonda, ejecuciones del verificador, evidencia de los productores del inventario y regresión general |

```text
TECHNICAL_CANDIDATE_STATE = FROZEN
AUTHOR_DECISION           = NOT_RECORDED_IN_THIS_ARTIFACT
```

## 1. Encargo y alcance

La autorización del 2026-11-30 pide, superada la puerta I0 → I1, «continuar autónomamente con la
implementación I1 y su verificación, hasta obtener un candidato listo para smoke autoral», sin
publicar en `main`, sin ejecutar `FINAL`, sin modificar la versión 1.2.2, sin iniciar G9B y sin
promover resultados a `PASS — AUTHOR APPROVED`. El alcance es el del prompt de implementación
(`.github/prompts/tasks/pre-g9b-maint-a-dxf-batch-implementation.prompt.md`): el trabajo asignado
a I1 por el informe del piloto (§11), por el registro de la puerta (§7, §8.3) y por la auditoría de
cobertura BT-1 a BT-75 que abrió I1, más los artefactos obligatorios (informe con la evidencia por
caso, inventarios, registro SMK-9, tabla de recursos, calibración, impacto en bootstrap e
infraestructura, guía de smoke, guías EN/ES).

El contrato `cedg-dxf-batch-import/v1` (revisión 13) y la matriz (revisión 12) **no** se modifican
en I1: todo cambio de producto queda dentro del diseño aprobado, y las cuestiones que exceden la
implementación se elevan al autor en §14.

## 2. Commits del candidato

Sobre la rama `phase/pre-g9b-maint-a-dxf-batch`, después del registro de la puerta `509ff74773`
(ninguno publicado; sin push):

| Commit | Árbol | Contenido |
|---|---|---|
| `3ac1618c11` | `9886c05a` | I1-a: rechazo durante la reproducción del Protocolo (N3), motivo y proyección de la nueva aceptación (S5), residuos R3 y R5 de la puerta |
| `10c70cf56c` | `b899e113` | guías de usuario EN/ES (`GUIDE_IMPACT = UPDATE`) |
| `e39bccd8e2` | `765e8a79` | I1-b/c: informe §14, contenidos de los rechazos §15.2, interfaz §16, costuras de prueba, hallazgo de los valores por defecto |
| `df6024bbe9` | `ba89b8f2` | pruebas de historial, identidad y persistencia (`GeoCeDGDxfBatchI1HistoryTest`) |
| `494e08a5c0` | `1964a930` | rutas G, H e I en ventana real (BT-70, SMK-9) y guía de smoke del autor |
| `4f620464fb` | `bde2f3ed` | calibración en ventana real: modelo de duración por pasos, intervalo entre las cotas de las aproximaciones, latencia de Undo/Redo, nueva aceptación contra el límite superior aceptado, frescura N5, textos |
| `cca02131f4` | `ba54a681` | la selección PHASE gana las clases de I1 y las suites de BT-34 |
| `6f2fd7583b` | `718cb530` | inventario JUnit; candidato intermedio, **superado** tras la revisión final (§13) |
| `fc37bfda12` | `bb693c76` | correcciones de la revisión final: modelo de memoria de S0-R3 restaurado, proyección con la forma del modelo, tiempo de ajuste excluido, extremo inferior en la nueva aceptación |
| `cea0b1ec18` | `ce31610a` | inventario JUnit de las pruebas ejecutadas: **candidato** |

## 3. Cambios entregados en I1

### 3.1 Interfaz definitiva (§5.3, §14, §16)

- **Diálogo de modo y opciones** con una vista previa viva de los recuentos, del intervalo de las
  tolerancias `ε_r` y del uso de la política de recursos (cota de objetos, tamaño resultante,
  almacén).
- **Estimación** (DB-32) con los contenidos de §5.3; la duración como intervalo calibrado «estimación,
  no garantía» (§9 de este informe); con aproximaciones sin calcular, la incertidumbre explícita y un
  intervalo ensanchado entre sus dos cotas.
- **Progreso** con el tiempo restante estimado durante `CONFIRMING`.
- **Resultado** con **Detalles…**, **[Importar solo referencias]** (sólo tras un rechazo por memoria),
  **Abrir el gestor de referencias** y **Cerrar**; los detalles en el idioma del documento: estado
  terminal y causa, modo y parámetros, recuentos por resultado y por causa, duración por paso, el
  informe de importación y, por entidad, la referencia (id y nombre), el resultado, la causa, la
  construcción, la operación y, para una aproximación, `ε_r`, `floorDecides`, `q`, `N_A`, rondas,
  puntos de control y medidas como estimaciones (cota certificada `NOT_COMPUTED`).
- **Una línea por lote** en el informe de la sesión de A-DXF1, sólo en memoria
  (`DxfConversionSessionReport.addSummary`; `entries()` sin cambios).
- El aviso `SAME_DATA_AS_REFERENCE` de §7 también para un lote (BT-17).

### 3.2 Rechazos con contenido (§15.2)

Un rechazo por memoria muestra los recuentos (referencias admitidas, objetos CeDG, tamaño del
documento, pico previsto y memoria disponible) y ofrece «solo referencias» (la importación de solo
referencias del mismo archivo) o dividir el archivo; un rechazo por almacén o por cadena muestra el
rechazo con su presupuesto y ofrece dividir el archivo.

### 3.3 Reproducción del Protocolo (N3)

Las barras de navegación del Protocolo de un documento GeoCeDG son
`GeoCeDGConstructionProtocolNavigation` (fábrica de `GuiManagerGeoCeDG`, registrada como la
heredada), cuyo estado de reproducción lee el lote: mientras una reproducción está en marcha, el lote
se rechaza antes de la estimación (`BATCH_DOCUMENT_CHANGED`, «construction protocol playback
running»). El reproductor heredado no se puede pausar desde fuera; la decisión sobre si el rechazo
cumple §5.3 («suspendida desde la aceptación») es del autor (§14, punto 1).

### 3.4 Nueva aceptación durante la confirmación (DB-32)

- **S5**: la nueva aceptación lleva la duración proyectada y el límite aceptado antes, y el diálogo
  da primero el motivo (`DxfBatch.Estimate.Again.*`, EN/ES).
- **Comparación con el límite superior aceptado.** En I0 la proyección proporcional de la
  confirmación se comparaba sólo con la parte de confirmación del intervalo; la calibración en
  ventana real (§9) mostró que eso volvía a preguntar en casi todos los lotes pequeños sin motivo
  (las primeras porciones ejecutan código frío: la proyección tras dos porciones superó hasta 2,7
  veces la confirmación medida) y que, en un lote grande, la proyección proporcional se quedaba muy
  corta (el coste de cada objeto crece con los ya creados: a un quinto de 16 000 objetos proyectaba
  el 38 % de la confirmación). Desde I1, como dice DB-32 («Si una estimación posterior supera el
  límite superior previamente aceptado»), se compara la **duración proyectada del lote** —el tiempo
  trabajado desde la aceptación, la confirmación restante y la fase final modelada— con el **límite
  superior del intervalo aceptado**. La confirmación restante sigue la **forma del modelo** (el coste
  marginal `a + 2·b·n_c·x/N_b + c·n_c·N_0/N_b` con `x` objetos ya creados) **escalada por el coste por
  objeto medido** en las tres últimas porciones, sin las dos primeras (calentamiento): la comparación
  empieza en la quinta porción (unos 0,5 s). El tiempo durante el que se muestra una pregunta no
  cuenta como trabajo, ni tampoco el de los ajustes de las aproximaciones cuando el intervalo aceptado
  decía no incluirlo. Al continuar, el intervalo aceptado pasa a ser la proyección ensanchada como el
  intervalo (extremos inferior y superior). La misma proyección alimenta el tiempo restante mostrado.

### 3.5 Oráculo de la matriz §0 y valores por defecto de la construcción

El oráculo de todas las pruebas de cancelación, rechazo y rollback compara también las **entradas del
archivo nativo** y sus resúmenes (`geocedg_references.xml`, `geogebra_defaults2d.xml`, …). Con él
apareció un efecto heredado: la creación copia el estilo visual de un objeto por defecto, y el getter
perezoso del paso de animación materializa el paso del objeto por defecto (`step="1"` → `"0.1"` en
`geogebra_defaults2d.xml`). La restauración del lote devuelve ahora los objetos de paso de los valores
por defecto capturados en `E_begin`; un lote completado conserva el efecto heredado, como cualquier
creación (también la conversión manual de A-DXF1). La corrección general en `GeoElement` sería un
cambio aguas arriba fuera del alcance (§14, punto 5).

### 3.6 Frescura entre porciones (BT-67, hallazgo N5 de la puerta)

La comprobación entre porciones exige ahora que los objetos de la construcción sean **los mismos
ejemplares con las mismas etiquetas** que en `E_begin`, más las creaciones del lote; antes sólo
comparaba su número, que no ve un cambio que lo conserva (un renombrado, una redefinición que
sustituye un objeto). Prueba: `GeoCeDGDxfBatchGateTest.aChangeBetweenSlicesRollsBackCompletely`,
caso `rename`, con el control negativo (ni la actividad del historial ni el recuento lo ven). Un cambio
de valor que conserva ejemplar y etiqueta queda a cargo del inventario cerrado de rutas (§12.11).

### 3.7 Costuras de prueba (matriz §0)

`Faults` gana ganchos sin efecto en el producto: la creación de la preparación del paso 4 (BT-10,
BT-26), antes de la validación del paso 5 (BT-11, que ahora rechaza también un bloque vacío), la
escritura del archivo de recuperación (BT-33), la memoria disponible de una estimación (BT-28) y la
instalación del historial final (BT-50 c: un fallo del refresco heredado tras `attach()` deja el lote
confirmado y se informa como `BATCH_INTERNAL_ERROR`).

### 3.8 Guías

Guías de usuario EN/ES (§11.12): los dos modos, las opciones y la estimación, el rechazo por memoria,
la copia de recuperación verificada en otro proceso, la visualización provisional y las rutas
rechazadas, Cancelar/Escape/cerrar con su restauración, el aislamiento si la restauración falla, la
nueva pregunta si la importación tarda más de lo estimado, «Finalizando…», los fallos por referencia,
el informe, un solo Deshacer/Rehacer y el rechazo durante la reproducción del Protocolo. Guía de smoke
del autor: [`pre_g9b_maint_a_dxf_batch_author_smoke_guide.md`](pre_g9b_maint_a_dxf_batch_author_smoke_guide.md)
(SMK-1 a SMK-9, `AUTHOR_SMOKE = PENDING`).

## 4. Evidencia por caso (BT-1 a BT-75)

Clases (todas en `source/desktop/desktop/src/test/java/org/geocedg/desktop/` salvo `M`):
`I0` = `GeoCeDGDxfBatchI0Test`, `GT` = `GeoCeDGDxfBatchGateTest`, `I1` = `GeoCeDGDxfBatchI1Test`,
`H` = `GeoCeDGDxfBatchI1HistoryTest`, `RV` = `GeoCeDGRecoveryVerifierTest`, `S6P` =
`GeoCeDGDxfBatchS6ProtocolTest`, `W` = `GeoCeDGDxfBatchWindowTest`, `RW` =
`GeoCeDGDxfBatchRoutesWindowTest`, `O1W` = `GeoCeDGDxfBatchO1WindowTest`, `S6W` =
`GeoCeDGDxfBatchS6WindowTest`, `M` = `DxfBatchModelTest` (shared). Todas las pruebas de
cancelación, rechazo y rollback comparan el oráculo completo de la matriz §0
(`GeoCeDGDxfBatchI0Test.State`, que desde I1 incluye el inventario y los hashes de las entradas
del archivo nativo, `geocedg_references.xml` incluido) y la ausencia de residuos del proceso;
`I1.assertStableAfterLaterActionUndoAndRedo` repite el oráculo tras una acción posterior, un
Deshacer y un Rehacer.

Estado: **C** cubierto por las pruebas citadas con el oráculo de la matriz; **P** parcial, con
el resto declarado; **A** pendiente de decisión del autor.

| BT | Pruebas | Estado | Nota |
|---|---|---|---|
| 1 | I0 vacío, M clasificación, H determinismo | P | grados 2 y 3 del corpus; p = 1..7, nudos múltiples, valores ADV y sustitución de −0.0 cubiertos por las suites A-DXF1/A-N2 de la conversión, no por lotes |
| 2 | M clasificación, I0 vacío, I1 informe | C | `residualMax` y `errorEstimate` ≤ ε_r (U); informe con `ESTIMATED` y cota `NOT_COMPUTED` (D) |
| 3 | I0 recuperables, M tolerancia absoluta | C | fallo del ajuste (RJ100) y ε_abs bajo el suelo (U) |
| 4 | I0 vacío | C | NA200 queda referencia; la exportación de referencias por SMK-7 |
| 5 | I0 rechazo en la aceptación, I0 cancelación en la preparación, M cancelación | C | — |
| 6 | I0 cancelación en la preparación, RV sin mutación | C | — |
| 7 | I0 cerca de la fase final, RW c2/d | C | clic en `FINALIZING` respondido «use Deshacer» (W, eventos reales) |
| 8 | M cancelación | P | latencia de Cancel durante un ajuste costoso solo en U |
| 9 | I0 fallos globales | C | — |
| 10 | I1 fallos por entidad | C | autocomprobación forzada `PERSISTENCE_NOT_EXACT` en la entidad 1; nada suyo en el documento activo; las demás confirmadas |
| 11 | I1 validación global | P | bloque vacío inyectado antes del paso 5: `REFUSED BATCH_VALIDATION_FAILED`, nada publicado; la variante de recuento de objetos no se inyecta |
| 12 | I0 vacío, I0 distribución de controles, W, RW | C | — |
| 13 | H dos ciclos, I0 vacío | C | dos ciclos Deshacer/Rehacer con la misma construcción e ids |
| 14 | GT Rehacer rechazado (conflicto de id), H presupuesto | C | Rehacer por encima del presupuesto rechazado con su causa; nada cambia |
| 15 | H ediciones fuera de Deshacer | C | renombrar y quitar entre el lote y su Deshacer |
| 16 | I0 vacío, H guardar y reabrir | P | tras el lote, tras Deshacer, tras rollback y «Guardar como»; la reapertura no afirma `orphans=0` ni curvas definidas |
| 17 | I0 preexistentes, I1 informe | C | ids nuevos distintos; aviso `SAME_DATA_AS_REFERENCE` exactamente una vez |
| 18 | I0 preexistentes, H dos ciclos | C | XML de `P_1`, `K_1`, `b_1` tras lote, Deshacer, Rehacer y rollback |
| 19 | I0 preexistentes | P | colisión forzada contra un id vivo o retenido no inyectable sin sembrar el generador aleatorio |
| 20 | H estado guardado | C | confirmar, Deshacer y Rehacer: modificado, desde guardado y desde modificado |
| 21 | I1 cadena y presupuesto | C | `STRING_TOO_LONG` y `STORE_BUDGET_EXCEEDED`: lote entero rechazado, sin prefijo, con los recuentos y la oferta de dividir |
| 22 | I0 solo referencias | C | — |
| 23 | M clasificación | C | — |
| 24 | M tolerancias | P | modo relativo sin `D_r` finita no probado |
| 25 | I1 archivo sin referencias admitidas | A | desde el menú no se inicia ningún lote (informe del lector); directo: `NO_ADMITTED_REFERENCES`; decisión autoral sobre la equivalencia |
| 26 | I1 fallos por entidad | C | `CONSTRUCTION_REJECTED` inyectado en la entidad 2 |
| 27 | I0 fallos globales, GT historia desacoplada, GT guarda | P | variantes individuales de integridad no inyectadas una a una |
| 28 | I1 memoria (menú y paso 5), M estimación, calibración §9.3 | C | rechazo antes de mutar con recuentos y oferta «solo referencias», que importa el mismo archivo; el modelo de memoria de S0-R3 comprobado en ventana real con montón limitado (rechaza todos los casos que no podían terminar) |
| 29 | H determinismo | C | — |
| 30 | H separación | C | ninguna referencia en la construcción; `orphans=0` tras lote, Deshacer y Rehacer |
| 31 | I1 informe | C | informe completo EN/ES; `ESTIMATED` nunca «certificado»; línea única en el informe de la sesión, solo en memoria |
| 32 | I0 API y oyentes, I0 Protocolo, W | P | animaciones y temporizadores en marcha: solo la animación se suspende; reproducción del Protocolo rechazada (A, N3) |
| 33 | GT subpasos, I0 último recurso, GT entrada al último recurso, I1 escritura del archivo | P | fallo al escribir el archivo de recuperación: `REFUSED` antes de mutar; falta la regresión negativa de la restauración por `restoreCurrentUndoInfo` heredado (restauraría el estado actual) |
| 34 | selección PHASE | C | RC, EXP, DXF0, DXF1, F3, CU7 (M08S) y distribución de controles en la selección de la fase |
| 35 | calibración §9, `M` calibración | P | la duración real dentro del rango mostrado en los 34 lotes medidos; desglose por paso; montón mínimo y tamaño del estado Undo; JVM, montón y estación en §9. Resto: una composición del documento receptor (puntos y circunferencias), montón mínimo en tres casos P6, nada por encima de 1 600 referencias |
| 36 | I0 distribución de controles | P | otras clases de metadatos y la regresión negativa CU8 no inyectadas |
| 37 | H liberación del compañero | C | liberado con su Rehacer podado; ids no reservados |
| 38 | H lote sin construcciones | C | un paso que solo retira las referencias del lote |
| 39 | I0 almacén pendiente en el punto de linealización | P | regresiones negativas no ejecutadas |
| 40 | I0 cerca de la fase final, I0 fallos globales | C | — |
| 41 | I0 barrera | P | simulado con `degraded` |
| 42 | I0 barrera | P | tarea retenida más allá de la espera acotada no probada |
| 43 | I0 fallos globales | C | — |
| 44 | GT entre porciones | C | — |
| 45 | todas las D, RW | C | — |
| 46 | I0 distribución de controles | P | variante tardía del almacén retenido |
| 47 | I1 fallos por entidad | C | oyente de eventos del documento, del almacén y de la historia: cero altas, cero cambios y ningún comando antes de la confirmación |
| 48 | I0 cancelación en la preparación, RW | P | confinamiento al hilo de eventos instrumentado no medido |
| 49 | RV documento cambiado, I0 segundo lote, I1 reproducción | P | colisión de etiquetas, cambio del almacén y animación en marcha |
| 50 | I0 fallos globales (a), I1 historial temporal (b), I1 refresco tras `attach()` (c) | C | (a) y (b) rollback completo desde la línea base temporal; (c) lote confirmado y fallo informado |
| 51 | — | P | almacén caduco cuyo `createUndoState` falla: no sondeado (riesgo hipotético del contrato §12.7) |
| 52 | I0 segundo lote | P | token caducado no inyectado |
| 53 | I1 historial temporal | C | el rollback restaura la línea base temporal |
| 54 | I0 eventos acotados, W, RW, S6W | C | — |
| 55 | I0 rechazo, I0 nueva aceptación, I1 Cancel en una nueva aceptación, M, calibración §9 | P | nueva aceptación contra el límite superior aceptado (§3.4) con la proyección del modelo; las porciones de calentamiento (las cinco primeras, unos 0,5 s) no se comparan; decisión 7 del autor |
| 56 | I0 almacén pendiente en el punto de linealización | P | regresión negativa |
| 57 | H historiales no triviales | C | prefijo, Rehacer, cursor intermedio e historial lleno de 100 |
| 58 | I0 Cancel en la confirmación, RW | C | — |
| 59 | W, S6W, RW, O1W, calibración §9 | C | sucesos acotados medidos en ventana real (§8) |
| 60 | I0 operaciones del documento, I0 API, I0 inventario, RW | P | exportaciones distintas de la imagen comprobadas como rechazos del registro |
| 61 | I0 inventario, W, RW, GT arrastre | P | control negativo por clase de ruta solo en arrastre (resto de S3/N7) |
| 62 | W | P | comparación con la serialización de una creación ordinaria |
| 63 | cancelaciones, I0 último recurso, GT restauración | C | — |
| 64 | I0 (a), I0 (b), I0 (c), GT (d), GT (e), GT (f), RW | C | — |
| 65 | I0 `assertNoProcessResidue`, RW | C | R3 cerrada en I1-a |
| 66 | I0 nueva aceptación, M, RW, I1 razón y proyección | P | no se detecta un entorno sin calibración fiable: la duración se muestra siempre, con el aviso de que depende del equipo y del documento |
| 67 | GT entre porciones (historial, almacén, construcción, renombrado) | P | renombrado con control negativo en I1 (N5, §3.6); cambio del token entre porciones no inyectado |
| 68 | GT, I0 fallos globales, GT entrada al último recurso | P | falta de memoria en la fase final antes del punto de linealización |
| 69 | I0 almacén pendiente | P | almacén aterrizado en el historial temporal: I1 historial temporal |
| 70 | W (Escape), RW G (cierre del diálogo) y H (Escape desde la ventana principal) | C | — |
| 71 | RV, O1W | C | — |
| 72 | RV | C | — |
| 73 | RV, O1W | C | — |
| 74 | O1W, registro O1-B | A | tamaños y lanzador empaquetado solo en el registro O1-B |
| 75 | RV documento cambiado | C | — |

## 5. Efectos fuera del documento (§12.12, DB-35)

Inventario del contrato completado con lo encontrado por la implementación. Todas las pruebas de
cancelación, rechazo y rollback comparan el oráculo completo de la matriz §0, que incluye el índice de
color, los marcos registrados, los oyentes AWT, la identidad de la cola de eventos, el marco activo,
la lista de recientes y los archivos temporales de Undo, y comprueban la ausencia de residuos del
proceso (`GeoCeDGDxfBatchI0Test.assertNoProcessResidue`).

| Id | Efecto | Regla aplicada | Prueba |
|---|---|---|---|
| G1 | índice global de color automático (`AutoColor`) | **prevención**: el lote no consume color (BT-64 a); **aislamiento** de la única carga nativa del proceso vivo, la de la restauración, con exclusividad afirmada; el preflight del archivo de recuperación corre en una JVM separada (O1-B) y no toca el proceso vivo | BT-64 a–f, BT-71 (I0, GT, RV, O1W) |
| G2 | secuencias globales de fuentes espaciales, ámbitos de Locus, ids de creación | benigno: identificadores opacos cuyos huecos no se observan | — (clasificado) |
| G3 | archivos temporales de Undo del historial temporal | borrados en el punto de linealización y en la restauración; ninguno sobrevive al lote | oráculo `undoFiles` de BT-65 |
| G4 | anfitrión auxiliar: marcos, despachador, oyentes, instancia activa, recientes, preferencias; su estado Undo inicial | liberado por `releaseInsertionHelper` antes de todo estado terminal; sin escritura de preferencias ni recientes; su estado Undo inicial se borra antes de liberarlo | BT-48, BT-65 (I0, RW) |
| G5 | último directorio del selector de archivos; registro de diagnóstico | comportamiento existente de la importación, fuera de la transacción | — |
| G6 | cola de eventos empujada por el detector de despachos anidados | empujada y retirada en un `finally` en torno a cada carga | oráculo `eventQueue` de BT-65 |
| I1-1 (nuevo) | **valores por defecto de la construcción** (`geogebra_defaults2d.xml`): el getter perezoso heredado del paso de animación materializa el paso del objeto por defecto cuya apariencia copia una creación | efecto **en el documento**, no del proceso: la restauración devuelve los objetos de paso capturados en `E_begin` (cancelación y rollback sin cambios en el archivo nativo); un lote completado conserva el efecto heredado, como cualquier creación | oráculo `archive` en todas las cancelaciones y rollbacks (I0, I1, GT) |
| I1-2 (nuevo) | **una línea por lote en el informe de la sesión** de A-DXF1 | efecto diseñado (§14), sólo en memoria de la aplicación, no persistido; no se añade para un lote rechazado antes de la estimación | `GeoCeDGDxfBatchI1Test` (informe EN/ES y línea de sesión) |

Ningún efecto encontrado exige cambiar una clase heredada para prevenirse o aislarse dentro del
alcance del lote; I1-1 se eleva al autor sólo por la corrección general en `GeoElement` (§14, punto 5).

## 6. Inventario de rutas de aislamiento (§12.11, BT-61)

El inventario se produce por **enumeración en tiempo de ejecución** durante `CONFIRMING`, con objetos
provisionales vivos, y también con el anfitrión del paso 4 vivo (`GeoCeDGDxfBatchI0Test.routeInventory`,
compartido por los niveles D y W):

| Clase de ruta | Enumeración | Control | Prueba |
|---|---|---|---|
| acciones registradas (`GeoCeDGActionRegistry`) | 139 identificadores, los 139 rechazados | la guarda central da un motivo visible a cada una | I0 (D), W, RW |
| `KeyEventDispatcher` de la JVM | enumerados en la JVM hija W; uno, `AppGeoCeDG`, inerte; ninguno ajeno | guarda de teclado de toda la JVM | W, RW (atajos desde dos ventanas, Escape) |
| espacio de atajos | 372 combinaciones (letras, cifras, F1–F12, edición y navegación con seis modificadores) | ninguna consumida; construcción sin cambio | I0 (D) |
| oyentes AWT | clasificados: `BasicLookAndFeel$AWTEventHelper`, `DockManagerD`; ninguno sin clasificar | infraestructura de presentación; el diálogo modal intercepta el ratón | I0, W |
| vistas acopladas al núcleo | clasificadas (vista Gráficos, Álgebra, despachador de sucesos del núcleo, datos del Protocolo); ninguna sin clasificar | notificaciones del Protocolo suspendidas; las vistas de sólo presentación dibujan el estilo provisional | I0, S6W |
| despachador de eventos del núcleo, guiones, oyentes JavaScript | — | oyentes desactivados y guiones bloqueados desde `E_begin` | I0 (API y oyentes) |
| API de guiones (`GgbAPI`) | 217 métodos públicos de `GgbAPID` enumerados | inalcanzable: sólo se llega por guiones, oyentes y llamadas externas, todos suspendidos (sin subclase `GgbAPID`) | I0 |
| soltar sobre la vista Gráficos y sobre el marco | — | `GeoCeDGEuclidianViewTransferHandler` consulta la guarda; control negativo con la guarda desactivada | GT (arrastre), RW |
| ciclo de vida de la ventana: cierre, `exit`, `exitFrame` | — | rechazados con motivo; el diálogo nunca se oculta con la transacción abierta | W, RW (C, G) |
| reproducción del Protocolo | estado de las barras de navegación | rechazo antes de la estimación (N3) | I1 |
| hilos vivos | 19 registrados y clasificados por nombre | ningún hilo del lote publica tras un estado terminal | I0, W |

Residuos declarados (BT-61 `P`): la clasificación de hilos es nominal y la API se enumera pero no se
ejerce método a método; el control negativo con la guarda desactivada existe para la ruta de soltar,
no para cada clase (resto de S3, hallazgo N7 de la puerta). Ninguna ruta inventariada carece de control
ni de prueba.

## 7. Registro SMK-9 en ventana real (nivel W)

Smoke técnico de la implementación en el producto real (`GeoCeDG.main`, JVM hija, ajustes aislados,
Gráficos, Álgebra y Protocolo visibles, eventos por la cola real); **no** sustituye SMK-1 a SMK-9 del
autor. Los tiempos son observaciones de esta estación, de la ejecución local del código corregido
`fc37bfda` (las cuatro clases las vuelve a ejecutar el PHASE oficial del candidato, §12); latencias
como «mediana | p99 | máximo» del hilo de eventos muestreado, ms.

| Clase | Escenarios | Observación |
|---|---|---|
| `GeoCeDGDxfBatchWindowTest` | (1) Cancel con Escape durante una confirmación prolongada (80 entidades, retardo inyectado de 25 ms por entidad); (2) completado, Undo, Redo, guardar y reabrir; (3) lote de 64 entidades sobre un documento de 108 objetos con el Protocolo visible | (1) diálogo modal «Import in progress — provisional changes: 17 / 80», objetos provisionales con trazo discontinuo, Ctrl+S y Escape global sin efecto, inventario sin violaciones, `CANCELLED` con `diff=[]`, Protocolo 2/2, índice de color compensado; con la confirmación ralentizada se volvió a preguntar (proyección 8,9 s), como debe; latencia 205 \| 308 \| 370. (2) un paso de Undo, Undo y Redo restauran construcción y referencias, guardado y reabierto con 5 curvas y 7 referencias; latencia 95 \| 604 \| 604. (3) Protocolo 108/108 tras completar; latencia 159 \| 477 \| 508 |
| `GeoCeDGDxfBatchS6WindowTest` | refresco dividido tras el punto de linealización (S6) con 16, 64 y 256 entidades sobre Protocolos de 161 a 3 361 filas | `COMPLETED`; refresco 0,16 / 0,30 / 1,45 s con latencia máxima 81 / 77 / 121 ms; las filas iguales a la actualización completa y a la reconstrucción; el ensanchamiento de la columna «Nº» medido sin bloquear (81 ms) |
| `GeoCeDGDxfBatchO1WindowTest` | verificación del archivo de recuperación en otra JVM sobre un documento de 2 562 objetos: Cancel durante la verificación y verificación completa (BT-71 a BT-74) | Cancel atendido en 15 ms, `CANCELLED` con construcción y estado global sin cambios, latencia 41 \| 69; verificación `VALID` en 4,1 s (pico de montón del verificador 206 MiB) con la interfaz respondiendo, latencia 280 \| 106 (máximo de la muestra), índice de color sin cambios |
| `GeoCeDGDxfBatchRoutesWindowTest` | entrada real por el menú y los diálogos (60 entidades); rutas con el anfitrión vivo y con objetos provisionales; Cancel A/B/C/C2/D; **G** cierre del diálogo de progreso; **H** Escape en la ventana principal; **I** mover y redimensionar la ventana durante `CONFIRMING`, guardar y reabrir por los menús | D: clic en el Cancel retirado de la fase final respondido «use Deshacer», un paso de Undo; E: Undo, Redo, guardar por el menú y reabrir con 60 curvas y 60 referencias, construcción idéntica. G y H: `CANCELLED` en 5,7 s con el oráculo completo y sin residuos, el diálogo visible durante `RESTORING` con «Recuperando el documento…», Escape entregado al diálogo de progreso. I: ventana movida y redimensionada, viaje de ida y vuelta ≤ 140 ms, latencia 51 \| 180 \| 180, `COMPLETED` en 12 s con un paso de Undo y reapertura idéntica |

## 8. Sucesos acotados y tabla de recursos (§12.9, BT-59, BT-35)

Medidos en ventana real (§9: proceso nuevo del producto, montón por defecto de la JVM) en los 34 lotes
de la calibración (`GeoCeDGDxfBatchController.timings()`; máximos por lote; ms salvo indicación):

| Suceso sin Cancel | Rango medido | Crece con | Observación |
|---|---|---|---|
| creación del anfitrión auxiliar | 313–418 | — (coste fijo) | **por encima del objetivo de 100 ms**: se informa al autor, como en I0 |
| porción de preparación (máximo) | 102–156 | — | presupuesto de 100 ms más una entidad; el máximo de 156 ms es la primera porción de un proceso frío |
| escritura del archivo de recuperación | 15–158 | el documento previo | una escritura nativa del documento previo |
| `E_begin` | 3,6–316 | el documento previo | 144 ms con 10 000 objetos previos, 212 ms con 15 000 y 316 ms con 20 000: **por encima del objetivo**, se informa al autor; no crece con el lote |
| porción de confirmación (máximo) | 104–166 | — | presupuesto más una entidad; los máximos (150–166 ms) son entidades aproximadas con muchos puntos de control |
| `E_final` (sección crítica) | 21–210 | el documento resultante | admitido por §12.9 (el registro crece con el documento resultante) |
| porción del refresco tras el LP (S6) | 59–75 | — | acotado por grupos de 32 objetos |
| liberación del anfitrión | 0,6–1,0 | — | — |

La verificación del archivo de recuperación **no** es un suceso sin Cancel: corre en otra JVM con la
interfaz respondiendo (O1-B); midió 1,45–1,55 s con documentos casi vacíos y 2,6 / 4,2 / 7,0 / 10,1 /
14,1 s con 2 000 / 5 000 / 10 000 / 15 000 / 20 000 objetos previos.

**Recursos** (mismos lotes): montón retenido tras la recolección, en la ventana del producto, de
35 MiB con 500 objetos a 207 MiB con 16 000 (unos 11 KiB por objeto del lote, frente a los 4,5 KiB
del arnés sin ventana de S0-R3: las vistas, el Protocolo y el informe retienen más) y 198 MiB con
21 000 (unos 8 KiB por objeto de un documento de puntos y circunferencias); tamaño del estado Undo en
disco de 24 KB (500 objetos) a 748 KB (16 000). Los picos de los grupos de montón (206–696 MiB con el
montón por defecto de 8 152 MiB) dependen del montón configurado y no son la magnitud que importa; la
admisión se comprueba con el montón mínimo (§9.3).

## 9. Calibración de la estimación y de la admisión (BT-35, BT-55, BT-59)

### 9.1 Entorno y método

| Elemento | Valor |
|---|---|
| Estación | estación de referencia del autor: Windows 11 Pro 10.0.26300, 32 GiB de RAM |
| JVM | Corretto 17.0.10 (la del producto en desarrollo), recolector G1 |
| Montón | el del producto: ergonomía por defecto de la JVM, sin `-Xmx` (máximo 8 152 MiB, el 25 % de la RAM); el montón mínimo de §9.3 con `-Xmx` explícito |
| Ventana | producto real en una JVM hija por lote (`GeoCeDG.main`, ajustes aislados, inglés), Gráficos, Álgebra y Protocolo de Construcción visibles; un proceso nuevo por lote, de modo que cada medida incluye el código frío de un primer lote |
| Corpus | referencias polinómicas `P6` (10 objetos CeDG cada una) y mezclas `MIX` (P6, racionales de pesos iguales y racionales aproximadas, con aproximación activada); documentos vacíos y documentos de 2 000 a 20 000 objetos de puntos y circunferencias dependientes, cargados como un documento (la carga objeto a objeto en una ventana visible recalcula todas las filas del Protocolo en cada alta y no es representativa) |
| Medida | duración total desde el inicio del lote hasta su estado terminal; cada paso con `timings()`; Undo y Redo posteriores; montón retenido y tamaño del estado Undo |
| Sonda | fuera del árbol (`I1CalibrationProbeTest` en el espacio temporal de la sesión), conservada con la evidencia |

Ajuste por mínimos cuadrados relativos, paso a paso, sobre 17 lotes de un proceso frío (series 1 a 3);
validación sobre 15 lotes **fuera de muestra** (series 4 y 5, tamaños distintos) y 2 lotes sobre
documentos construidos objeto a objeto (proceso más caliente), no usados en el ajuste.

### 9.2 Modelo de duración y coeficientes

`N_b` objetos del lote, `n_c` curvas, `N_0` objetos del documento receptor; ms.

| Paso | Término | Coeficientes |
|---|---|---|
| fijo (anfitrión auxiliar, escritura del archivo de recuperación, `E_begin`) | `F` | 440 |
| preparación en el anfitrión | `F + A·N_b + B·n_c·N_b` | 260; 0,123; 8,1·10⁻⁴ |
| verificación del archivo de recuperación (otra JVM) | `F + V·N_0` | 1 490; 0,57 |
| confirmación en la ventana (creación y autocomprobación) | `F + a·N_b + b·n_c·N_b + c·n_c·N_0` | 320; 0,349; 8,3·10⁻⁴; 3,3·10⁻⁴ |
| registro Undo (sección crítica) | `F + R·(N_0 + N_b)` | 20; 0,0104 |
| refresco dividido | `F + R·N_b` | 145; 0,30 |
| sucesos entre pasos y porciones | `F + G·(N_0 + N_b)` | 138; 0,067 |
| recarga posterior (cada Undo o Redo) | `N_0·(0,90 + 2,7·10⁻⁵·N_0) + N_b·(0,45 + 9·10⁻⁶·N_b)` | calibrada en documentos de puntos y circunferencias; objetos más simples recargan antes |

**Intervalo mostrado:** de 0,8 a 1,3 veces el total modelado (factores de S0-R3 mantenidos). Medido
sobre modelado: 0,967–1,098 en la muestra de ajuste, **0,956–1,12 fuera de muestra** y 0,938–1,198
con los documentos construidos objeto a objeto; el intervalo cubre todo con margen. Con aproximaciones
aún no calculadas (antes del paso 3), el extremo inferior usa los menos puntos de control posibles de
cada aproximación (grado + 1) y el superior el límite de puntos, y el diálogo dice que el tiempo de las
aproximaciones no se puede predecir. El modelo de S0-R3 (arnés sin ventana) subestimaba un lote pequeño
unas diez veces (0,20–0,33 s frente a 3,17 s medidos con 50 referencias), porque no tenía los costes
fijos (anfitrión, verificación en otro proceso, refresco); con 1 600 referencias acertaba por azar.

| Lote | Medido (s) | Intervalo mostrado (s) | | Lote | Medido (s) | Intervalo mostrado (s) |
|---|---|---|---|---|---|---|
| 50 P6 | 3,24 | 2,62–4,26 | | 1 200 P6 | 36,66 | 29,3–47,6 |
| 150 P6 | 4,99 | 3,57–5,79 | | 300 P6 en 3 000 | 9,49 | 7,26–11,80 |
| 300 P6 | 7,36 | 5,47–8,89 | | 150 P6 en 15 000 | 14,97 | 11,93–19,38 |
| 600 P6 | 14,36 | 11,1–18,0 | | 100 MIX (sin ajustes previos) | 5,69 | 3,17–10,54 |

(Serie completa en la evidencia y en `DxfBatchModelTest.theCalibratedRangeContainsTheRealWindowMeasurements`,
que comprueba los 34 lotes y la latencia de Undo/Redo, medida entre 0,87 y 1,09 veces la predicha.)

**Nueva aceptación** (§3.4): con la comparación de I0 volvían a preguntar todos los lotes de 50 a 400
referencias de las series 1 y 2. Con la de I1 (serie 7, código final): ningún lote de 50 a 1 600
referencias, la mezcla con ajustes ni el documento de 3 000 objetos volvió a preguntar, y todos
terminaron dentro de su intervalo (3,13 s en 2,62–4,26; 59,6 s en 46,7–75,9). El final proyectado de la
confirmación, frente al medido, fue 0,88–1,35 a un quinto, 0,95–1,10 a la mitad y 0,99–1,08 a cuatro
quintos; sobre las trayectorias de las series 3 a 6, 0,85–1,23 desde un quinto, donde la proyección
proporcional bajaba hasta 0,37. Con la confirmación ralentizada a propósito (W, escenario 1; pruebas D
con 150 ms por entidad) sí se vuelve a preguntar.

### 9.3 Admisión de memoria y montón mínimo

La magnitud que fija §15.2 es el **montón mínimo** con el que el lote, su Deshacer y su Rehacer
terminan en la ventana del producto. Para cada escenario se lanzó un proceso por montón (`-Xmx`
explícito), con la admisión desactivada sólo para medir y la memoria disponible que la admisión
habría medido registrada:

| Escenario | No terminó | Terminó (menor montón) | Disponible medido al estimar | Pico previsto (S0-R3) |
|---|---|---|---|---|
| 800 P6 (8 000 objetos) en documento vacío | 96 MiB (sin llegar a la estimación) | 128 MiB (y 160) | 81 MiB (102 con 160) | 160 MiB |
| 1 600 P6 (16 000) en documento vacío | 160 MiB | 224 MiB (y 288) | 151 MiB (226 con 288) | 320 MiB |
| 100 P6 (1 000) en un documento de 20 000 | 160 MiB (el documento no carga); con 224 MiB el lote se completó pero el Rehacer no | 288 MiB | 29 MiB con 224; 42 MiB con 288 | 508 MiB |

Con la **admisión activada** y el montón limitado, en ventana real: 1 600 P6 con `-Xmx224m` se
**rechazan** antes de mutar (`BATCH_MEMORY_LIMIT_EXCEEDED`), y 200 P6 (2 000 objetos) con `-Xmx192m`
se **admiten** (40 MiB previstos frente a 143 disponibles) y se completan.

**Se mantiene el modelo de S0-R3** (4,5 KiB retenidos por objeto × 3,8 de pico de recarga × 1,2 de
margen sobre el documento resultante, más el documento previo). En la ventana rechaza todos los casos
medidos cuyo lote, Deshacer o Rehacer no podía terminar, con un margen amplio: su pico previsto está
entre 2 y 12 veces por encima de la memoria que bastó. Es **conservador**: cuenta de nuevo el documento
receptor, cuya memoria ya está en el montón en uso que la admisión descuenta, y con un montón pequeño
rechazaría lotes que terminarían. Un modelo más ajustado (10 KiB retenidos por objeto del lote y un
transitorio de recarga por objeto) se probó en I1 y se **retiró** tras la revisión final (§13): se
apoyaba en tres casos, en un margen no medido para ese modelo y en lecturas de memoria disponible que
incluyen basura no recogida en cantidad variable, de modo que su seguridad no quedaba demostrada.
Recalibrarlo exige medir la memoria disponible tras una recolección, una rejilla más fina en torno a
cada frontera, otra composición y un margen propio (decisión 9 del autor, §14).
`DxfBatchModelTest.theMemoryAdmissionRefusesWhereTheWindowRanOutOfHeap` fija las comprobaciones de la
tabla: rechazo del caso incompleto, pico previsto por encima de lo que bastó, ningún rechazo con el
montón por defecto.

## 10. Hallazgos de la puerta llevados a I1

| Hallazgo | Severidad | Resolución en I1 |
|---|---|---|
| R3 | MINOR | **cerrado** en `3ac1618c`: la espera acotada del almacén inicial del anfitrión termina también con un almacén fallido (degradado) |
| R5 | MINOR | **cerrado** en `3ac1618c`: el bloque de recuperación del rollback reanuda siempre y entra en el último recurso aunque ocurra un segundo error en él |
| N5 | MINOR | **cerrado** en I1 (§3.6): identidades y etiquetas entre porciones, con prueba y control negativo |
| N8 | MINOR | **cerrado** en `494e08a5`: escenario I de `GeoCeDGDxfBatchRoutesWindowTest` (mover y redimensionar la ventana durante `CONFIRMING`) |
| F10 / N3 | MINOR | implementado como rechazo durante la reproducción del Protocolo (§3.3); **decisión del autor** (§14, punto 1) |
| R2 | MINOR | **no cambiado, declarado**: un error al **presentar** el aislamiento del último recurso deja el documento aislado y protegido (no se puede guardar) pero sin diálogo. El aislamiento es el de Insertar archivo, reutilizado sin cambios como exige el contrato («Insert File isolation only as the last resort»), y el mismo comportamiento lo tiene Insertar archivo; corregirlo es un cambio de `GeoCeDGInsertionIsolation`, del incremento F3, fuera del alcance productivo del lote. Seguro para la persistencia |
| N6 | MINOR | **no cambiado, declarado**: el oráculo de archivos temporales de Undo mira el directorio temporal compartido, de modo que un archivo ajeno creado a la vez podría dar un falso positivo (nunca un falso negativo del lote); deuda de prueba |
| N7 (resto de S3) | MINOR | **parcial, declarado** en §6 (BT-61 `P`) |
| residuo de F2 | MINOR | **no cambiado, declarado**: si fallan los diez intentos de publicar el resultado del cálculo en el hilo de eventos, el lote queda en `PROCESSING` con la guarda abierta; sólo ocurre si la cola de eventos de AWT rechaza `invokeLater`, lo que no sucede con la aplicación viva |
| residuo de F8 | MINOR | **no cambiado, declarado**: `Kernel.redo` heredado emite un suceso `REDO` también cuando el Redo del lote se rechaza; los oyentes de guiones reciben un Redo sin cambio. Evitarlo exige cambiar el núcleo (prohibido) |
| diagnóstico de Checkstyle | — | **declarado**: el Checkstyle de las pruebas Desktop sigue terminando con un `java.lang.Error` en un fichero ajeno al lote (`R3PointInteractionDesktopTest.java`; en la puerta, falta de memoria en `R5ReferenceCreationDesktopTest.java`), diagnóstico de INTEGRATION, no de aceptación; en `main` la tarea termina. No se ha tocado la configuración de build. Avisos de estilo en las pruebas del lote: 10 en `GeoCeDGDxfBatchI0Test` y 7 en `GeoCeDGDxfBatchWindowTest` (de I0), 3 en `GeoCeDGDxfBatchI1Test` (distancia de declaración); deuda de estilo |

## 11. Impacto en bootstrap e infraestructura

- **Bootstrap: `NO_CHANGE`.** I1 no toca `tools/agent/**`, los perfiles del verificador, el
  verificador ni ningún script de arranque; los cambios de infraestructura del incremento son datos
  de verificación.
- **Infraestructura** (desde la adopción): el registro de la fase `PRE-G9B-MAINT-A-DXF-BATCH` y sus
  nodos (puerta, `bf46c6c2`), los literales de `verification-final-coverage.Tests.ps1` (puerta), el
  inventario JUnit regenerado por los productores oficiales (puerta e I1) y la nota O1-B de
  `geocedg/specs/packaging/windows-packaging.md`. En I1 la selección
  `pre-g9b-maint-a-dxf-batch.desktop` gana las dos clases de I1 y las suites de no regresión de BT-34
  que faltaban (`PreG9BMaintADxf0Exp*`, `Cu7M08S*`): 36 filtros y 79 argumentos efectivos; 316 identidades ejecutadas. Sin cambios en el registro ni en
  los pines fuera de los que reescriben los productores.

## 12. Verificación del candidato

Sobre `cea0b1ec18209e05948957b5906a8691aab27871` (árbol `ce31610a8ac546c655ef892026b225e4d005e578`),
con el árbol limpio y los resultados autenticados (`result_hash` recalculado y coincidente):

| Perfil | Ejecución | Resultado | `result_hash` |
|---|---|---|---|
| STATIC | `verification-35932d9a8a3c4dd2b9a39f7676fc668e` | `ACCEPTED`/`COMPLETE`; 3 de 3 contratos; sólo los diagnósticos permanentes (gobernanza `DIAGNOSTIC_FINDING`, consistencia histórica `DIAGNOSTIC_UNAVAILABLE`) | `38d8c02ef25cd180d690f5130278c19c3731b5a3770b6c03a8300a4e0d6ad5f1` |
| PHASE `PRE-G9B-MAINT-A-DXF-BATCH` | `verification-13fb49d1a56d44a0a0855a456c600e31` | `ACCEPTED`/`COMPLETE`; 6 de 6 contratos; selección Desktop de 316 identidades en 36 clases, sin fallos ni omisiones (las cuatro clases W ejecutadas), y compartida de 136 | `cef145ec967867d8da5995083cc728c11608ffa7e2e5ca5f000c89c3e6f7e483` |
| INFRA_UNIT | `verification-6a0e14a355794e69876c8c36472fdc58` | `REJECTED_VERIFICATION_CORE`/`COMPLETE`; 21 de 22: sólo `infra.static-semantic` con «hash differs geocedg/resources/assets-manifest.yml», la deuda preexistente, visible, sin corregir ni dispensar | `d82088778f563d850e523e83fe2e489b45e6fcd412bb7fe6b50b29d6715429a4` |
| INTEGRATION | `verification-48f86b220df84e71ac8c7051f8453c68` | `ACCEPTED`/`COMPLETE`; 18 de 18 contratos; diagnósticos: los dos permanentes y `checkstyle.desktop-test` `DIAGNOSTIC_FINDING` (§10) | `a1c83fa273d96f78c5a6c77db8b5d52ecdd7b9c043ae41cf4a105df71f74f8a7` |

- **Inventario JUnit** por los productores oficiales (todos `COMPLETED`, salida interna 0): sobre
  `cca02131`, descubrimiento compartido 7 359 → 7 362 y Desktop 2 780 → 2 817; selección DXF-BATCH
  Desktop 226 → **316** identidades en 36 clases, 0 fallos, **0 omitidas** (las cuatro clases de
  ventana real y las suites de BT-34 EXP y CU7 M08S ejecutadas en este worktree); sobre `fc37bfda`,
  descubrimiento compartido 7 363 y las selecciones compartidas que cubren `DxfBatchModelTest`:
  DXF-BATCH 136, DXF0 100, DXF0-RC 55, DXF0-EXP 176 y `final.shared` 8 340. `final.desktop` no se
  refresca, como en la puerta (fallo preexistente CU2).
- **Pruebas afectadas** sobre `fc37bfda` antes del inventario: `DxfBatchModelTest` 10,
  `GeoCeDGDxfBatchI0Test` 24, `GeoCeDGDxfBatchGateTest` 12, `GeoCeDGDxfBatchI1Test` 13,
  `GeoCeDGDxfBatchI1HistoryTest` 11, `GeoCeDGDxfBatchS6ProtocolTest` 12 y las cuatro clases W, todas
  sin fallos ni omisiones; Checkstyle de los conjuntos tocados sin avisos nuevos (los dos de
  `DxfBatchModelTest` son anteriores a I1).
- **Regresión general de Desktop** (`org.geocedg.desktop.*`) sobre el candidato: 1 805 pruebas en 232 clases, 1 fallo y ninguna omitida; el único fallo es `PreG9BCu2AuthorModelConsumerTest.theCertificateIsTheSingleClosureAuthority`, con un mensaje idéntico byte a byte (SHA-256 `b69b3ffe…`) al de `main` `a59f1faf` y al del candidato de la puerta: preexistente, ajeno al lote. El diagnóstico Revision3 pasa con el archivo del autor.
- Ejecuciones intermedias, **superadas**: STATIC `verification-1ee3d0101100455f96691600bf85bf48`
  sobre `6f2fd758` (`ACCEPTED`/`COMPLETE`, `a721b79a71fc2c48ae6d6c6e6047975bf45996f7c1a2e8c5f5f9d98b98810849`);
  su PHASE se detuvo al quedar el candidato superado por la revisión final.

## 13. Revisión independiente final

Revisión estática de sólo lectura por un agente nuevo (sin compilar ni ejecutar), sobre el diff
completo de I1 (`509ff747..6f2fd758`), el contrato, la matriz, el prompt, el registro de la puerta, la
tabla por caso y los datos de la calibración:

- **M1 (MATERIAL)**: el modelo de memoria ajustado en `4f620464` no demostraba su seguridad (tres casos
  P6, margen tomado del modelo de duración, memoria disponible con basura no recogida variable) y se
  apartaba del texto de §15.2. **Cerrado** en `fc37bfda`: se restaura el modelo de S0-R3, comprobado en
  ventana real (§9.3), también con la admisión activada.
- **S1 (SIGNIFICANT)**: la proyección proporcional subestimaba una confirmación grande (2,6 veces a un
  quinto de 1 600 referencias) y el umbral del 20 % estrechaba el «siempre» de §5.3/BT-55.
  **Cerrado**: proyección con la forma del modelo escalada por el ritmo medido; la ventana inicial que
  queda (cinco porciones, unos 0,5 s) se declara al autor (§14, punto 7).
- **S2 (SIGNIFICANT)**: seis casos marcados `C` sobrestimaban las pruebas (BT-11, 16, 33, 35, 55, 66).
  **Cerrado**: pasan a `P` con su resto declarado (§4).
- **S3 (SIGNIFICANT)**: artefactos y verificación pendientes sobre el SHA final. Se cierran con este
  informe, el inventario de `cea0b1ec` y las verificaciones de §12.
- Menores: m2 (extremo inferior en la nueva aceptación) y m3 (tiempo de ajuste de las aproximaciones)
  **cerrados**; m6 (propósito de `GeoCeDGDxfBatchI1Test` en `modified-files.yml`) **cerrado**; m5 (el
  intervalo fuera de muestra es 0,956–1,12) corregido en este informe; m1 (recorrido de frescura por
  porción) y m4 (causa del rechazo durante la reproducción) **declarados** (§15).
- Seguimiento sobre `fc37bfda`: los seis puntos cerrados; dos nuevos menores: N1 (la proyección de las
  primeras porciones medidas sobrestima 1,35–1,50 veces, dirección conservadora; declarado, §15) y N2
  (la ejecución rechazada de la serie 7 no registró su estimación; cerrado después: la serie 8 registra el rechazo de 1 600 P6 con `-Xmx224m`, pico previsto 320 MiB frente a 162 MiB disponibles).
- Conclusión literal del revisor: «No MATERIAL or SIGNIFICANT code finding remains open. Once the four
  S3 preconditions are met, the candidate can carry the label. This is a technical review only, not an
  author approval.»

## 14. Decisiones para el autor

Ninguna se aplica como enmienda del contrato; todas son compatibles con el candidato tal como está.

1. **N3 — reproducción del Protocolo (§5.3).** El contrato dice que la reproducción se suspende desde
   la aceptación y se reanuda en todo estado terminal; el reproductor heredado no se puede pausar
   desde fuera. I1 rechaza el lote antes de la estimación mientras una reproducción está en marcha;
   durante el lote los diálogos modales impiden iniciarla. ¿Se acepta el rechazo como cumplimiento o
   se pide la suspensión (que exigiría una ruta no prevista)?
2. **BT-25 — archivo sin referencias admitidas.** Desde el menú el flujo existente muestra el informe
   del lector y no llega a la elección de modo, de modo que `REFUSED NO_ADMITTED_REFERENCES` sólo se
   alcanza llamando al controlador (probado). Se propone aceptar el informe del lector como
   equivalente del rechazo.
3. **§12.11 y BT-62 — «coalesced».** `markProvisional` emite una notificación de estilo por objeto; el
   contrato dice «coalesced». El revisor de I0 cerró S1 sin cambio; texto y código siguen sin coincidir
   literalmente.
4. **BT-74 — evidencia «sonda».** Los tamaños 640 / 3 200 / 13 400 y el lanzador empaquetado constan
   en el registro O1-B; la prueba W registrada cubre un tamaño con el lanzador de desarrollo.
5. **Valores por defecto de la construcción (§3.5).** La restauración los devuelve; un lote completado
   conserva el efecto heredado como cualquier creación. La corrección general (en `GeoElement`) sería
   un cambio aguas arriba fuera del alcance.
6. **Oferta «solo referencias» (§15.2).** Implementada como botón del resultado de un rechazo por
   memoria que ejecuta la importación de solo referencias del mismo archivo; un rechazo por presupuesto
   o por cadena ofrece dividir el archivo (la importación de solo referencias se rechazaría igual).
7. **Nueva aceptación contra el límite superior aceptado (§3.4).** Lectura literal de DB-32 («el
   límite superior previamente aceptado») en lugar de la comparación de I0 con la parte de
   confirmación, con una proyección que sigue la forma del modelo escalada por el ritmo medido. Las
   cinco primeras porciones de la confirmación (unos 0,5 s; las dos primeras son de calentamiento y
   las tres siguientes miden el ritmo) no se comparan: §5.3 y BT-55 dicen «siempre». ¿Se acepta esa
   ventana inicial?
8. **Sucesos sin Cancel por encima del objetivo (§8).** La creación del anfitrión (313–418 ms, fija) y
   `E_begin` (hasta 316 ms con 20 000 objetos previos, crece con el documento previo, no con el lote)
   superan el objetivo de 100 ms de una porción; §12.9 pide informarlos.
9. **Admisión de memoria conservadora (§9.3).** Se mantiene el modelo de S0-R3, seguro en todos los
   casos medidos en ventana real pero entre 2 y 12 veces por encima de lo que bastó; con un montón
   pequeño rechazaría lotes que terminarían, lo que se aparta de «sólo cuando la predicción dice que no
   puede completarse» (DB-12). Un modelo ajustado exige la recalibración descrita en §9.3. ¿Se acepta
   el margen conservador para esta versión?

## 15. Limitaciones y deuda

- **Casos parciales** (`P`, 28): BT-1, 8, 11, 16, 19, 24, 27, 32, 33, 35, 36, 39, 41, 42, 46, 48, 49,
  51, 52, 55, 56, 60, 61, 62, 66, 67, 68 y 69, cada uno con el resto declarado en §4. **Pendientes del
  autor** (`A`): BT-25 y BT-74.
- La comprobación de frescura entre porciones (N5) recorre todos los objetos del documento y del lote
  en cada porción, fuera del presupuesto: su coste crece con el lote (búsquedas por identidad, por
  debajo de un milisegundo con 21 000 objetos), lo que roza el criterio de §12.9 de que ningún suceso
  crezca con el lote.
- Una reproducción del Protocolo en marcha rechaza el lote con la causa `BATCH_DOCUMENT_CHANGED`,
  aunque nada haya cambiado (punto 1 de §14).
- La latencia de Undo/Redo se muestra como una cifra («unos N s»), no como intervalo.
- En las primeras porciones medidas (quinta a séptima) la proyección aún sobrestima el final de la
  confirmación (1,35–1,50 veces en la serie 7, porque las porciones 3 a 5 siguen calentando): es la
  dirección conservadora (puede preguntar de más en un equipo algo más lento que el de referencia,
  nunca de menos); la prueba de la proyección comprueba ventanas en torno a un quinto, no la quinta
  porción. Antes de la quinta porción el tiempo restante mostrado es proporcional y puede sobrestimar
  hasta 4 veces.
- La calibración es de **una estación**; en otro equipo la duración cambia (el texto lo dice) y la
  admisión mide la memoria disponible de ese proceso. Los documentos de la calibración son de puntos y
  circunferencias dependientes; otras composiciones recargan a otro ritmo (§9.2).
- `INFRA_UNIT` sigue `REJECTED` por el pin preexistente de `geocedg/resources/assets-manifest.yml`
  (deuda visible, sin corregir ni dispensar).
- O9 (coste de las ediciones posteriores del Protocolo con documentos grandes) sigue como deuda aparte.
- Las tres entradas del stash `o1b-docs-during-static-*` se conservan (contienen líneas exclusivas;
  registro de la puerta §9).

## 16. Declaración

Ninguna parte de este informe es una aprobación del autor (`selfApproved=false`). No se ha publicado
nada en `main`, no se ha hecho push, ni etiquetas, ni versiones, ni instaladores; la versión sigue en
1.2.2; no se ha ejecutado `FINAL`; no se ha iniciado G9B; `geocedg_book` no se ha modificado. El
candidato queda a la espera del smoke del autor (SMK-1 a SMK-9, [guía](pre_g9b_maint_a_dxf_batch_author_smoke_guide.md))
y de su decisión.
