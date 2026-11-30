# PRE-G9B-MAINT-A-DXF-BATCH — informe de la prueba vertical I0

| Campo | Valor |
|---|---|
| Estado | Prueba vertical I0 ejecutada por el agente bajo la autorización condicional del autor del 2026-11-29 (§5; texto literal en el anexo A del [registro N1](pre_g9b_maint_a_dxf_batch_n1_decision_record.md)). Resultado técnico de la implementación; **no** es una aprobación del autor ni sustituye su smoke (`selfApproved=false`). El estado de salida de I0 se fija en §10 tras la revisión independiente |
| Contrato | [`cedg-dxf-batch-import/v1`](../../geocedg/specs/import/dxf-batch-import.md) revisión 11, adoptado condicionalmente ([registro N2](pre_g9b_maint_a_dxf_batch_n2_conditional_adoption_record.md)); [matriz de validación](pre_g9b_maint_a_dxf_batch_validation_matrix.md) §4 |
| Rama | `phase/pre-g9b-maint-a-dxf-batch`, descendiente del registro de adopción `771c45aac9f05469bce3f4edb410566dce3f25f0` |
| Candidato I0 | `a81b9cae2d54c29e61f994bbc668f1b922a8528c` (árbol `8c6c109b6be6ba0f936815c5cef7eedeaa3a3f15`), revisado de forma independiente (§7.1) |
| Candidato I0-R1 | `75cf70c99a850a96ca1fb860a07a93c93f81881f` (árbol `b96eb12e879efa8f086f9755bc7d2b1f5bc498ff`): correcciones de la revisión |
| Candidato I0-R2 | **`208c463794eaf95cc5f69748acf7ed664aa190ee`** (árbol **`d3459436280c25cd9a9a125f63c55306f7a99437`**): correcciones de la revisión de R1 |
| Verificación | STATIC sobre I0: `verification-3172c6e525a0413b91ca3b2cc40ab78f`, `ACCEPTED`/`COMPLETE`, `result_hash` `dae1b072116ae2f4b4f242a01d1fb2a4a754120b9c74c60057f35c3c21d23682`; STATIC sobre R1 y pruebas en §9 |
| Entorno | Windows 11 Pro 10.0.26300, una pantalla; cadena de herramientas Java 17 de Gradle; JUnit 5; nivel D en el anfitrión embebido de pruebas (`G9U1TestApp`), nivel W en una ventana real de GeoCeDG (`GeoCeDG.main`) en una JVM hija |

## 1. Alcance mínimo (instrucción §5.1)

| # | Elemento | Implementación | Evidencia |
|---|---|---|---|
| 1 | Adquisición de un conjunto pequeño de referencias DXF | lectura existente `DxfSplineReader` (A-DXF0) sobre un corpus determinista de 7 entidades `SPLINE` (`GeoCeDGDxfBatchTestCorpus`: polinómicas, racionales de pesos iguales, racional admitida para aproximación, racional que falla por tolerancia, más de 128 puntos) | todas las pruebas D y W |
| 2 | Preparación y clasificación | pasos 1–3 puros en un hilo de trabajo (`DxfBatchComputation`), paso 4 en el ayudante oculto de Insertar archivo en porciones del hilo de eventos (`GeoCeDGDxfBatchPreparation`) | `DxfBatchModelTest`; I0 `completesUndoesRedoesAndReopensOnAnEmptyDocument` |
| 3 | Conversión exacta de los casos compatibles | `DxfReferenceConversionService.createForBatch` reutiliza el servicio A-DXF1 sin duplicar su matemática | resumen de definición igual al preparado; procedencia `APPLICABLE` |
| 4 | Aproximación de un caso racional admitido | tolerancia AX-D6 con el factor editado (`DxfBatchTolerance`, bit a bit igual a la propuesta) | `DxfBatchModelTest`; resultado `APPROXIMATED` |
| 5 | Fallo recuperable de una referencia | la referencia se conserva (`KEPT_AFTER_FAILURE`, causa `STOP`) y el lote continúa | `recoverableFailuresKeepTheReferenceAndContinue` |
| 6 | Estimación y consentimiento básico | estimación con incertidumbre y admisión de memoria (`DxfBatchEstimate`); aceptación antes de mutar; nueva aceptación ante una estimación posterior mayor (DB-32) | `refusalAtTheAcceptanceChangesNothing`, `aLaterEstimateAboveTheAcceptedBoundAsksAgain`; W `accept`/`acceptAgain` |
| 7 | Confirmación por porciones | porciones de 100 ms más una entidad, Cancel entre porciones | W: 17 porciones antes del Cancel; tiempos §6 |
| 8 | Visualización provisional distinguible | trazo discontinuo y opacidad reducida al crear; apariencia definitiva antes del registro | W `provisionalStyle=true`, `framePainted=true` |
| 9 | Cancelación con rollback completo | restauración por el lector Undo nativo, certificado de restauración, compensación del índice de color | cancelaciones D y W con `diff=[]` del oráculo completo |
| 10 | Registro Undo único y Redo | un comando, compañero del almacén con regla de cruce | D y W: un paso; Undo y Redo restauran construcción, referencias e identidades |
| 11 | Persistencia/reapertura | guardar y reabrir | D y W: 5 curvas definidas y 7 referencias tras reabrir |
| 12 | Guarda transaccional de las rutas externas pertinentes | bloqueo central `isDocumentLocked`, guarda de teclado de toda la JVM, `exit`/`exitFrame`, guardar, insertar, acciones del registro | §4 |
| 13 | Control de efectos globales, incluido el índice de color | prevención (ruta R2 sin consumo) y compensación bajo exclusividad | §5 |

## 2. Escenarios obligatorios (instrucción §5.2)

Cada escenario compara el estado documental completo del oráculo de la matriz §0 (XML del documento
normalizado, XML de la construcción, identidad y tamaño del almacén, UUID, archivo, bandera de
guardado, cursor, almacenes pendientes, historial degradado, identidad de cada comando del
historial, selección, modo, paso de construcción, capa más alta, número de objetos, índice de color
de cada esquema, marcos, oyentes AWT, guarda y bloqueo), no sólo recuentos.

| Escenario | Prueba (nivel D salvo indicación) | Resultado |
|---|---|---|
| documento vacío | `completesUndoesRedoesAndReopensOnAnEmptyDocument` | pasa |
| documento con construcción preexistente | `keepsPreexistingConstructionAndReferences`; W (`f(x)=x^2`, `A`) | pasa |
| documento con referencias preexistentes | `keepsPreexistingConstructionAndReferences` (ids previos intactos, nuevos distintos) | pasa |
| documento con disposiciones de control | `aControlLayoutDocumentKeepsItsLayoutAndNativeInputs` (panel, ranura e identidades de la disposición, entrada nativa de punto sobre camino; Cancel, completado, Undo, Redo) | pasa |
| cancelación temprana | `cancelDuringPreparationLeavesNothing`, `refusalAtTheAcceptanceChangesNothing` | pasa |
| cancelación durante la confirmación | `cancelDuringConfirmationRestoresAndCompensatesTheColourIndex`; W (Escape en el diálogo) | pasa |
| cancelación próxima a la confirmación final | `cancelNearTheFinalPhase` (última porción: rollback; durante `FINALIZING`: aviso «use Deshacer») | pasa |
| fallo individual recuperable | `recoverableFailuresKeepTheReferenceAndContinue` | pasa |
| fallo global inyectado | `globalFailuresRollBackCompletely` (verificación de integridad, registro) | pasa |
| operación Undo pendiente o callback tardío | `aStorePendingAtTheLinearizationPointRollsBack` (almacén ajeno pendiente en el LP, aterriza tras el rollback y no lo altera), `aPendingForeignStoreAtTheBarrierRefusesBeforeMutation` (un aplazamiento y rechazo, DB-29) | pasa |
| intento de guardar/exportar por API durante la provisionalidad | `scriptsListenersAndTheApiDoNotReachTheProvisionalState` (oyentes JavaScript de alta y clic que escriben y exportan por `ggbApplet`, oyente Java del despachador: nada llega durante la confirmación; ambos siguen funcionando tras el rollback); `documentOperationsAreRefusedWhileProvisionalObjectsExist` (guardar, guardar como, sin archivo parcial) | pasa |
| intento de activar otra operación documental | `documentOperationsAreRefusedWhileProvisionalObjectsExist` (insertar, salir, atajos de esta y de otra ventana), `runtimeInventoryOfTheRoutesWhileTheBatchIsOpen` | pasa |
| efecto sobre el índice global de color | `cancelDuringConfirmationRestoresAndCompensatesTheColourIndex`, `completesUndoesRedoesAndReopensOnAnEmptyDocument` (BT-64 a); W `colourCompensated`, `colourAfterCompletion` | pasa |
| Undo/Redo y guardar/reabrir tras el éxito | `completesUndoesRedoesAndReopensOnAnEmptyDocument`; W escenario 2 | pasa |

Pruebas añadidas por hallazgos del piloto (§7): `theConstructionProtocolFollowsTheRollbackAndTheCompletion`,
`aFailureAfterTheLinearizationPointNeverRollsBack`, `theBoundedEventsDoNotGrowWithTheBatch`.

## 3. Prueba real de Desktop (instrucción §5.3) y nivel W (DB-34)

`GeoCeDGDxfBatchWindowTest` arranca el producto real (`GeoCeDG.main`, ajustes aislados, inglés) en
una JVM hija, con Gráficos, Álgebra y el Protocolo de Construcción visibles, y conduce la ventana con
eventos despachados por la cola real; falla, nunca se omite, sin pantalla. Smoke técnico propio de la
implementación: **no** se atribuye al autor ni sustituye SMK-1 a SMK-9. Los tiempos son
observaciones de esta estación, no garantías.

| Punto de DB-34 | Observación en ventana real |
|---|---|
| interfaz con respuesta durante la confirmación | latencia del hilo de eventos muestreada durante 80 entidades a ≈25 ms cada una (retardo inyectado para alargar la confirmación): en R1, 154 muestras, p99 326 ms, máximo 351 ms (en I0: p99 303, máximo 315); ventana nunca «no responde». En el escenario 2 (completado, Undo, Redo, guardar y reabrir en la misma ventana; la reapertura crea una segunda aplicación en el hilo de eventos) el máximo fue 603 ms |
| cancelación efectiva | Escape con el foco en el diálogo de progreso → `cancel requested` (afirmado en R1); `CANCELLED/CANCELLED` |
| visualización provisional | la vista Gráficos dibuja los objetos provisionales con trazo discontinuo (trazo del `Drawable`, R1) y los confirmados con trazo continuo; diálogo modal «Import in progress — provisional changes: 17 / 80» |
| aislamiento de operaciones externas | Ctrl+S y cierre de ventana despachados por la cola real: ventana abierta, sin archivo; despachador global inerte; Escape global no oculta el diálogo; inventario §4 sin violaciones |
| Undo único | un paso nuevo en el historial |
| Redo | Redo restaura construcción y referencias |
| restauración integral | `diff=[]` del oráculo completo tras el Cancel; Protocolo con las mismas filas (2/2) |
| ausencia de efectos globales indebidos | índice de color compensado en cada carga; sin cambio tras el completado |
| persistencia y reapertura coherentes | guardado y reabierto: 5 curvas definidas, 7 referencias |

Escenario 3 (64 entidades sobre el documento de 108 objetos, Protocolo visible): `COMPLETED`;
Protocolo 748/748 filas igual a su reconstrucción; latencia máxima 518 ms. En este escenario la
proyección del tiempo restante superó la parte de confirmación aceptada y se volvió a preguntar
(DB-32), mostrando el mismo total (0,53 s): véase §11.

## 4. Inventario de rutas en tiempo de ejecución (§12.11, BT-61)

Tomado durante `CONFIRMING`, con objetos provisionales vivos (`routeInventory`, compartido por D y W):

| Ruta | Nivel D | Nivel W |
|---|---|---|
| acciones registradas (`GeoCeDGActionRegistry.ids()`) | 139, las 139 rechazadas con motivo | 139, las 139 rechazadas |
| `KeyEventDispatcher` de la JVM | no enumerables en el anfitrión D (`java.awt` cerrado al módulo sin nombre): se ejerce el del documento, inerte | **enumerados** (JVM hija con `--add-opens java.desktop/java.awt`): 1, `AppGeoCeDG`, inerte; ninguno ajeno |
| oyentes AWT | `BasicLookAndFeel$AWTEventHelper`, `DockManagerD` | además `LightweightDispatcher` ×2 |
| despachador de eventos del núcleo | oyentes desactivados | desactivados |
| guiones | bloqueados | bloqueados |
| Undo del núcleo | inactivo | inactivo |
| hilos vivos | registrados (18) | registrados (19) |

Los oyentes AWT son infraestructura de presentación: `DockManagerD` sólo enfoca paneles ante un
`MOUSE_CLICKED` en un panel acoplado, `AWTEventHelper` gestiona menús emergentes y
`LightweightDispatcher` reparte eventos de componentes ligeros; ninguno muta el documento, y con el
diálogo de progreso modal ningún evento de ratón alcanza la ventana principal (`busyMessages=0`).
Scripts, oyentes JavaScript y API: §2, escenario de API.

## 5. Efectos fuera del documento (§12.12)

- La creación del lote no consume el índice `AutoColor` (BT-64 a: igual antes y después del completado, D y W).
- Cada carga nativa de la transacción (preflight del archivo de recuperación, restauración) se
  aísla con exclusividad afirmada y se compensa: todas las salidas `compensated=true` en D y W.
- Undo y Redo del lote confirmado conservan el comportamiento heredado (deuda O-23).

> Nota (2026-11-30, puerta I0 → I1): desde O1-B (contrato revisión 12) el preflight del archivo de
> recuperación se ejecuta en una JVM separada y no toca el índice de color del proceso vivo; la única
> carga nativa compensada es la de la restauración. Los casos BT-64 (d), (e), (f) y BT-65 tienen ya
> pruebas registradas: véase el [registro de la puerta](pre_g9b_maint_a_dxf_batch_i0_i1_gate_record.md).

## 6. Sucesos acotados sin Cancel (§12.9, BT-59)

`GeoCeDGDxfBatchController.timings()` mide cada suceso (recuento | máximo ms | total ms).

| Suceso | D, 8 entidades | D, 64 entidades | W esc. 1 (Cancel, 80) | W esc. 2 (7) | W esc. 3 (64, doc. 108) |
|---|---|---|---|---|---|
| creación del ayudante | 199 | 204 | 309 | 299 | 300 |
| porción de preparación | 1 × 6 | 1 × 74 | 4 × ≤103 | 1 × 16 | 2 × ≤101 |
| liberación del ayudante | 0,0 | 0,0 | 0,2 | 0,1 | 0,0 |
| archivo de recuperación | 21 | 20 | 320 | 32 | 107 |
| `E_begin` | 1,5 | 1,5 | 6,1 | 2,9 | 6,7 |
| porción de confirmación | 1 × 18 | 3 × ≤102 | 17 × ≤133 | 1 × 35 | 3 × ≤102 |
| `E_final` (sección crítica) | 3,2 | 11,4 | — | 5,1 | 14,3 |
| refresco tras el LP | 21 | 183 | — | 51 | 246 |
| `E_rollback` | — | — | 30 | — | — |

Las porciones de confirmación del escenario W 1 incluyen el retardo inyectado de 25 ms por entidad.
Cifras de la tabla: candidato I0. En R1 (que añade una notificación de estilo por objeto en las
porciones y el redibujado tras el LP) las mismas mediciones dieron: creación del ayudante 218–343 ms;
archivo de recuperación 23–340 ms; `E_begin` 1,7–6,4 ms; porciones ≤ 103 ms sin retardo inyectado;
`E_final` 3,3 → 21,5 ms (D, 8 → 64 entidades) y 6,0 → 25,6 ms (W, escenarios 2 → 3); refresco tras
el LP 22,5 → 177,8 ms (D) y 53,2 → 249,5 ms (W); `E_rollback` 34 ms.

Criterio de aceptación de §12.9 («ninguno crece con el número de entidades; todo el que supere el
objetivo de respuesta de una porción se informa al autor»). **Se informa al autor**:

1. **Creación del ayudante**: 199–309 ms, por encima del objetivo de 100 ms; coste fijo, no crece con
   el lote (199 → 204 ms de 8 a 64 entidades).
2. **Archivo de recuperación**: 20–320 ms; crece con el documento previo (una escritura y una carga
   nativa, como un Undo ordinario de ese documento), no con el lote; los 320 ms corresponden a la
   primera captura de la JVM (escenario 1, documento previo de 2 objetos), 107 ms con 108 objetos.
3. **Refresco tras el LP**: 21 → 183 ms (D) y 51 → 246 ms (W) — **crece con las filas que el lote
   añade al Protocolo de Construcción y con el documento resultante**. Sólo existe cuando la vista
   del Protocolo se ha creado. Se examinó su división en porciones («o dividido», BT-59): la tabla de
   Desktop recalcula todas sus filas al final de cada adición agrupada
   (`ConstructionProtocolViewD.updateAll`, upstream), de modo que cada porción costaría lo mismo que
   el documento entero y la división multiplicaría el total sin acotar ninguna porción. Acotarlo de
   verdad exigiría cambiar esa vista heredada (fuera del alcance, §19). La revisión independiente
   confirmó el mecanismo y precisó que **no** es asimilable al registro de `E_final`: §12.9 acepta
   expresamente que el registro crezca con el documento resultante, pero enumera el refresco entre
   los sucesos acotados, y BT-59 lo pide «medido y acotado (o dividido)». Es un **criterio
   incumplido que sólo el autor puede resolver** (§10).
4. `E_final` crece con el documento resultante (3 → 14 ms), como declara el contrato.
5. Porciones: acotadas por el presupuesto de 100 ms más una entidad (máximo 103 ms sin retardo
   inyectado); su número crece con el lote, como prevé el diseño.

## 7. Defectos encontrados por el piloto y corregidos dentro del diseño

1. **Protocolo de Construcción sin las filas del lote tras el completado.** Las notificaciones de
   alta al Protocolo se suspenden durante la transacción (B8), y nada lo refrescaba tras el LP (la
   restauración sí lo repoblaba, por la carga nativa). Corregido con el refresco previsto en §12.5
   paso 3 como suceso propio tras la sección crítica, antes de declarar `COMPLETED`
   (`refreshProtocol`; `GuiManagerGeoCeDG.existingConstructionProtocolView` no crea la vista). Prueba
   negativa previa: `theConstructionProtocolFollowsTheRollbackAndTheCompletion` fallaba («the batch
   objects are in the protocol»).
2. **Fallo inesperado después del LP tratado como fallo previo.** Una excepción no tipada posterior
   al LP iba a `restore()`. §12.5 paso 3 (e): después del LP nada hace fallar la transacción. Ahora
   el controlador reanuda las suspensiones pendientes, libera el archivo y declara `COMPLETED` con el
   detalle (`isLinearized`, `completeAfterLinearization`); prueba con inyección
   `Faults.afterLinearization`.
3. **Medición de los sucesos acotados.** El contrato exige medirlos y contarlos; el controlador no lo
   hacía. Añadido `timings()`.

Observación sin defecto: una excepción lanzada por el puerto de interfaz durante `CONFIRMING` llevó a
`ROLLED_BACK` con restauración completa (vista al depurar el arnés del inventario).

### 7.1 Revisión independiente de I0 y ronda correctiva R1

Un revisor independiente, de sólo lectura, examinó el candidato `a81b9cae` frente a la puerta §5.4.
Veredicto: **la puerta no se supera tal como está**; puede superarse con condiciones. Hallazgos y
tratamiento:

| Hallazgo | Clase | Tratamiento en R1 |
|---|---|---|
| M1: la restauración no revinculaba el marco ISO-A (el vínculo quedaba obsoleto tras la recarga nativa) y el certificado no comprobaba ni ese vínculo ni la vista activa; la comprobación del bloqueo de guiones era tautológica | MATERIAL | etiqueta del papel capturada en `E_begin`, revinculación por etiqueta sin avisos (`relinkSheet`), certificado con vínculo ISO-A y vista activa; comprobación tautológica retirada (el bloqueo de guiones lo cubre el XML del documento, que lleva su elemento `scripting`, por eso el certificado se toma tras reanudar). Prueba `theRestorationRelinksTheIsoASheetAndKeepsTheActiveView`; el oráculo añade vista activa, bloqueo de guiones, Undo activo, vínculo ISO-A y aislamiento |
| S1: el estilo discontinuo no se dibujaba (los dibujables guardan su trazo) y W sólo comprobaba el atributo | SIGNIFICANT | una notificación de estilo por objeto al crearlo (vistas de presentación) y otra tras el LP, con repintado; W comprueba el trazo del `Drawable`: `dashed` durante la confirmación y `solid` tras completar |
| S2: último recurso sin probar | SIGNIFICANT | `anUncertifiableRestorationEntersTheLastResort`: fallos inyectados antes de la carga y en el certificado → `ROLLED_BACK`/`BATCH_RESTORATION_FAILED`, nunca `CANCELLED`; aislamiento de Insertar archivo con el archivo de recuperación; copia verificada igual al documento previo; las suspensiones se levantan antes de entrar en el aislamiento (que captura y restaura las suyas) |
| N1: camino tras el LP sin refresco del Protocolo y sin causa | MINOR | el camino refresca vistas y Protocolo y declara `COMPLETED` con la causa (`BATCH_INTERNAL_ERROR` o `BATCH_RESOURCE_EXHAUSTED`) y el texto «Importación completada, pero tras la confirmación se produjo un error…» (BT-50 c) |
| N2: token por controlador; el descarte por generación nunca podía actuar | MINOR | el guard es un registro por documento con el token del lote abierto; cada suceso se descarta si no es la generación actual del documento. Al corregirlo apareció un **defecto real**: un segundo lote rechazado sobre el mismo documento cerraba en su estado terminal el guard del lote abierto, desbloqueando el documento; ahora sólo el token propietario lo cierra (`aSecondBatchOnTheSameDocumentIsRefusedAndNeverUnlocksIt`) |
| N4: Escape no afirmado en W | MINOR | afirmado |
| N5: comprobación del número de objetos que nunca podía fallar; reanudación que forzaba Undo y notificaciones del Protocolo | MINOR | cada creación se compara con su recuento exacto `c + 4`; la reanudación restaura los valores capturados en `E_begin` |
| N6 y Cancel en la última porción | MINOR | la prueba cancela ahora durante la última porción; al hacerlo apareció un **defecto real**: un Cancel pedido durante la última porción no impedía la fase final y el lote se confirmaba. Ahora la fase final comprueba el Cancel pendiente y hace el rollback (§12.9: un Cancel pedido durante un suceso anterior al LP se procesa justo después) |
| S6: el refresco tras el LP crece con el lote | SIGNIFICANT | **decisión del autor**, §10 |
| S3, S4, S5, N3 | SIGNIFICANT / MINOR | **asignados a I1 de forma explícita**, §11 |

El arnés D inyecta ahora una presentación del aislamiento sin diálogo modal (como las pruebas F3),
para que una restauración no certificada termine en `ROLLED_BACK` con su detalle en lugar de colgar
la JVM de pruebas.

### 7.2 Revisión de R1 y ronda correctiva R2

La revisión de R1 dio por cerrados M1, S1, S2, N1, N2, N4, N5 y N6 (los dos defectos reales de N2 y
N6 confirmados y discriminados por sus pruebas) y encontró dos defectos nuevos en el delta de R1,
corregidos en R2 (`208c4637`):

| Hallazgo | Clase | Tratamiento en R2 |
|---|---|---|
| D1: un error de recursos tras el LP (en la fase final o en el refresco) podía escapar antes del estado terminal, dejando abiertos el guard y el diálogo modal de progreso: aplicación inutilizable | SIGNIFICANT | el camino tras el LP alcanza siempre el estado terminal (`finally`), no repite un refresco que ya falló e informa la causa; prueba `aResourceErrorAfterTheLinearizationPointStillReachesTheTerminalState` con `OutOfMemoryError` inyectado en ambos puntos |
| D2: un marco ISO-A vinculado pero indefinido (vínculo vivo) no podía revincularse, porque la activación explícita exige límites; un Cancel ordinario acababa en el último recurso | SIGNIFICANT | `ExportAreaSession.relinkIsoABorder` (código de GeoCeDG): revinculación de restauración sin consentimiento ni comprobación de límites, con la vista de origen capturada en `E_begin`; prueba `theRestorationKeepsTheLinkOfAnUndefinedSheet` |
| observación del revisor sobre N6 | — | un Cancel en la última porción se procesa antes de mostrar «Finalizando» |

Notas del revisor que se registran sin cambio de código en I0: si la restauración falla antes de la
carga, las suspensiones se levantan mientras los objetos provisionales siguen en la construcción y
la contención descansa en la modalidad del aislamiento de Insertar archivo (el mismo patrón que F3);
`publishBatch` podría lanzar después del LP y el punto de inyección está tras el intercambio del
almacén; la comprobación de recuento del paso 5 sigue siendo tautológica (la real está en cada
creación); `enableListeners` es incondicional; ninguna prueba fija una vista activa distinta de la
predeterminada (la carga nativa fuerza la vista Gráficos). Se tratarán en I1.

## 8. Impacto upstream

Ningún fichero `org/geogebra/**` modificado. Los enganches son de GeoCeDG (`AppGeoCeDG`,
`GuiManagerGeoCeDG`, `GeoCeDGUndoManager`, `GeoCeDGDxfReferenceSession`, `GeoCeDGActionRegistry`,
`GeoCeDGDocumentInsertion` y los demás sitios del bloqueo central). Ningún cambio de clases Undo
heredadas, `Construction`, `MyXMLio`, el núcleo o `GgbAPID`. Los 18 ficheros nuevos están registrados
en `docs/upstream/modified-files.yml` con la autoridad del contrato.

## 9. Verificación

Ejecutada sobre el contenido del candidato `a81b9cae` (las pruebas se ejecutaron sobre el árbol de
trabajo idéntico inmediatamente antes del commit; STATIC sobre el commit).

| Verificación | Resultado |
|---|---|
| `GeoCeDGDxfBatchI0Test` (nivel D) | 19/19 |
| `GeoCeDGDxfBatchWindowTest` (nivel W, ventana real) | 1/1 (tres escenarios) |
| `DxfBatchModelTest` y pruebas compartidas `org.geocedg.common.importer.dxf.*` | todas pasan |
| Regresión de las familias que tocan las clases modificadas: A-DXF0/A-DXF1, INTEROP, F3 (aislamiento de Insertar archivo, recuperación, ventana), Undo nativo y contabilidad, portapapeles e imagen 1.2.0, CU4/CU7/CU8 (inserción, disposiciones de control), G9U1 (registro de acciones, superficie, ciclo nativo) | 86 suites, 445 pruebas, 0 fallos, 0 omitidas |
| Checkstyle `desktop` (main, test), `shared:common` (main), `shared:common-jre` (test) | correcto, sólo avisos; en código nuevo, un aviso menor (distancia de declaración). Una ejecución conjunta con las pruebas terminó con un `java.lang.Error` interno de Checkstyle al procesar `ToolCreationDialogD.java` (fichero no modificado); la repetición aislada fue correcta |
| `git diff --check` | limpio |
| STATIC | `ACCEPTED`/`COMPLETE`; `prompt.execution-safety`, `repository.boundary-safety`, `static.scientific-inputs.semantic`: `CONTRACT_SATISFIED`; diagnósticos: el hallazgo permanente de gobernanza y `historical-consistency` no disponible, como en las ejecuciones anteriores |

**R1** (`75cf70c9`): `GeoCeDGDxfBatchI0Test` 22/22 y `GeoCeDGDxfBatchWindowTest` 1/1 sobre el
contenido de R1; regresión de las mismas familias más E3 (ISO-A): 80 suites de Desktop, 406 pruebas,
0 fallos (las pruebas compartidas, sin cambios desde la ejecución anterior, al día); Checkstyle de
Desktop correcto, sólo avisos; `git diff --cached --check` limpio; STATIC
**`verification-f24c6fbf190b4c2888be920605be7df7`**: `ACCEPTED`/`COMPLETE`, `result_hash`
`27b6d15c417c7038e567dcb3d80b57e47ff395777b92be8c47b3edfac88ad55d`, los mismos diagnósticos
permanentes.

**R2** (`208c4637`): `GeoCeDGDxfBatchI0Test` 24/24, `GeoCeDGDxfBatchWindowTest` 1/1,
`PreG9BR6PlusE3IsoABorderDesktopTest` 13/13 y `PreG9BR6PlusE3R1ExportInteroperabilityTest` 6/6 sobre
el contenido de R2; Checkstyle de Desktop correcto, sólo avisos; STATIC
**`verification-01f90784a4e64c07b7ce891f502b2641`**: `ACCEPTED`/`COMPLETE`, `result_hash`
`5bb33ab0f553e681637575a959c3630af9b3585f2655297b0add923c37138d61`, los mismos diagnósticos
permanentes. El delta de R2 sólo toca clases de DXF-BATCH y `ExportAreaSession` (método nuevo, sin
cambio de los existentes); no se repitió la regresión completa.

No se ejecutaron PHASE, INTEGRATION ni FINAL (I0; PHASE e INTEGRATION corresponden a I1, FINAL no
está autorizado). El fallo preexistente de `INFRA_UNIT` (pin de `assets-manifest.yml`) sigue visible
como deuda.

## 10. Puerta I0 → I1 (instrucción §5.4)

| Condición | Estado tras R1 | Evidencia |
|---|---|---|
| ningún defecto de aislamiento demostrado | se cumple | inventario §4 (W enumera los despachadores de la JVM); defecto del guard corregido (§7.1, N2); guiones, oyentes y API (§2) |
| ningún estado parcial persistido o consumible | se cumple | guardar, guardar como, salir, insertar y atajos rechazados; ningún archivo parcial |
| Undo/Redo e identidades coherentes | se cumple | un paso; Undo y Redo con las mismas identidades; reapertura |
| la cancelación restaura el estado previo verificablemente | se cumple tras R1 y R2 | M1 y D2 corregidos; oráculo ampliado; último recurso probado (S2) |
| las tareas tardías no pueden modificarlo tras el rollback | se cumple | almacén pendiente en el LP; generación por documento (N2) |
| efectos globales resueltos | se cumple | §5 |
| interfaz real usable y cancelable | se cumple, con S5 asignado a I1 | W; Escape afirmado; trazo provisional dibujado; D1 corregido (ningún error tras el LP deja el diálogo abierto) |
| ningún contrato aprobado fuera del alcance alterado | se cumple | ningún texto normativo modificado |
| impacto upstream dentro del diseño auditado | se cumple | ningún fichero `org/geogebra/**` |
| pruebas focales y verificación exigible satisfactorias | **pendiente** en parte | pruebas y STATIC de R1 y R2 satisfactorios (§9); las pruebas W todavía no están en una selección PHASE registrada, como pide §18.1 para el nivel W |
| una revisión independiente confirma que el piloto demuestra el protocolo | se cumple salvo S6 y el registro PHASE de W | primera revisión: no se supera tal cual; revisiones de R1 y R2 en §10.1 |
| criterio de §12.9 para el refresco tras el LP | **no se cumple — decisión del autor** | §6 punto 3 |

**Estado de I0: la puerta no se supera de forma autónoma.** El agente no puede dar por cumplido ni
dispensar el criterio de §12.9 para el refresco tras el LP (instrucción §5.4: «no reducir
silenciosamente los requisitos»; contrato §18.1), y acotarlo exige un cambio de una vista heredada
(§19). Por tanto I1 **no se inicia**: estado de salida **«DXF-BATCH — BLOCKED ON DEMONSTRATED
TECHNICAL OR NORMATIVE CONDITION»**, a la espera de la decisión del autor sobre S6.

**Decisión que se solicita al autor (S6).** Hechos: el refresco del Protocolo de Construcción tras
el LP sólo ocurre si la vista del Protocolo existe; cuesta del orden de 0,3 ms por fila del
documento resultante (≈ 2,5 s con 8 000 objetos y ≈ 5 s con 16 000, extrapolado, no medido); es
el mismo coste que la creación de un único objeto ordinario en ese documento con el Protocolo
visible, y menor que un Redo de ese documento; el lote ya está confirmado (`FINALIZING`) y Undo lo
revierte. Opciones:

- **A.** Aceptar el refresco tras el LP como excepción medida a §12.9, proporcional al documento
  resultante como el registro de `E_final`, mediante una enmienda autoral del contrato; I1
  caracterizaría su duración a tamaños mayores en ventana real y la mostraría en la estimación.
- **B.** Igual que A, y además omitir el refresco cuando el panel del Protocolo está oculto de forma
  permanente (la vista se desacopla y se reconstruye al mostrarse); no resuelve el caso visible.
- **C.** Autorizar un cambio mínimo de la vista heredada (`ConstructionProtocolViewD`) que permita
  actualizar sólo las filas nuevas, de modo que el refresco pueda dividirse en porciones acotadas;
  según §19, con su cambio mínimo, alternativas y pruebas de compatibilidad presentados antes.
- **D.** Mantener el criterio tal como está: DXF-BATCH queda bloqueado mientras el Protocolo esté
  visible, lo que no es aplicable sin C.

### 10.1 Revisiones independientes de R1 y R2

- **R1** (`75cf70c9`): cerrados o asignados de forma explícita todos los hallazgos de la primera
  revisión; dos defectos nuevos del delta, D1 y D2 (SIGNIFICANT), corregidos en R2 (§7.2).
- **R2** (`208c4637`): D1 y D2 **cerrados**; el delta no añade ningún defecto MATERIAL ni SIGNIFICANT.
  Nota MINOR: si el propio refresco falla con un error de recursos no se repite, de modo que las filas
  del Protocolo y el estilo definitivo dibujado no se refrescan hasta la siguiente recarga; el
  resultado se informa como `BATCH_RESOURCE_EXHAUSTED` y el lote está en el documento y se revierte
  con Undo. Según el revisor, **aparte de S6 y del registro PHASE de las pruebas W, las condiciones 1
  a 9 y 11 de la puerta se cumplen** (1 y 11 con las asignaciones explícitas a I1 de S3, S4, S5 y N3)
  y la 10 se cumple para las pruebas focales y el STATIC de R2.

Conclusión: la puerta I0 → I1 queda pendiente sólo de la decisión del autor sobre S6 y, después, del
registro de las pruebas W en una selección PHASE con su ejecución. El agente no la declara superada.

## 11. Limitaciones y trabajo de I1

> Nota (2026-11-30, puerta I0 → I1): BT-33, BT-67 y BT-70 y el registro PHASE de las pruebas W ya no
> son trabajo pendiente; los cerró la corrección I0-R5 y los recoge el
> [registro de la puerta](pre_g9b_maint_a_dxf_batch_i0_i1_gate_record.md). El resto de esta sección sigue
> asignado a I1.

Asignados a I1 de forma explícita por la revisión de I0:

- **S3** (inventario de rutas, §12.11, BT-61): enumerar también las vistas acopladas al núcleo, los
  atajos de `GlobalKeyDispatcherD` y los métodos públicos de `GgbAPI`; clasificar hilos y oyentes
  AWT; controles negativos por clase de ruta (con la guarda desactivada la ruta actúa); inventario
  con el ayudante del paso 4 vivo; arrastrar y soltar.
- **S4** (oráculo de la matriz §0): entradas del archivo nativo y sus resúmenes, identidad de la cola
  de eventos (G6), instancia del marco activo, lista de recientes, archivos temporales de Undo (G3);
  repetir el oráculo tras una acción posterior, un Undo y un Redo.
- **S5** (ruta de entrada real): `askOptions`, el diálogo real de aceptación y el cableado
  `setBatchPorts`; la nueva aceptación debe mostrar el motivo y la proyección (en W se volvió a
  preguntar con el mismo total mostrado, efecto de `withAcceptedConfirmation`).
- **N3**: la reproducción automática del Protocolo de Construcción no se suspende (sólo el
  `AnimationManager`); el reproductor heredado es privado, así que suspenderlo exige una ruta no
  prevista: se presentará al autor en I1 (alternativa dentro del diseño: rechazar el lote si la
  reproducción está en marcha al aceptar).

Además:

- Casos de la matriz no cubiertos por el piloto, para I1: BT-33 (último recurso con fallos en cada
  subpaso), BT-36 (otros metadatos: capas ocultas, unidades, 3D, hoja de cálculo, guiones globales),
  BT-48 (instrumentación del confinamiento al hilo de eventos), BT-62 (serialización y exportación
  sin estilo provisional), BT-67 (frescura entre porciones inyectada), BT-19 (colisión forzada de
  ids), BT-20 (bandera de guardado), BT-52 (reutilización del controlador), variante tardía de BT-46.
- Interfaz definitiva (diálogo de opciones, informe agregado, acceso desde el gestor de referencias);
  la nueva aceptación durante la confirmación debe mostrar el motivo y la proyección (en W se volvió
  a preguntar con el mismo total mostrado); recalibración del modelo de estimación en ventana real
  (DB-32, BT-35).
- Las pruebas W deben entrar en la selección PHASE registrada (I1).
- El fallo preexistente de `INFRA_UNIT` (pin de `assets-manifest.yml`) sigue visible como deuda, sin
  corregir ni dispensar.

## 12. Declaración

Ninguna parte de este informe es una aprobación del autor. No se ha publicado nada en `main`, no se ha
hecho push, ni etiquetas, ni versiones, ni instaladores; no se ha ejecutado `FINAL`; no se ha
iniciado G9B; `geocedg_book` no se ha modificado.
