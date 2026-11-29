# PRE-G9B-MAINT-A-DXF-BATCH — auditoría integral N2 del candidato normativo

| Campo | Valor |
|---|---|
| Estado | **INFORME DE AUDITORÍA INDEPENDIENTE (N2).** `selfApproved=false`. Registra la auditoría integral que la instrucción autoral del 2026-11-29 exige antes de la adopción condicionada (§4 y §4.1; texto literal en el anexo A del [registro N1](pre_g9b_maint_a_dxf_batch_n1_decision_record.md)), la disposición de cada hallazgo y la reverificación. No adopta ni aprueba nada |
| Candidato auditado | `02a321e926c232dafc46416ed19566bc70a8e50f` (árbol `51e324a7bce7c90b6e598105f5a27e0c3ff266cc`, STATIC `verification-ea219baad2064d19a51b7b0ee7db72e2` aceptado), rama `phase/pre-g9b-maint-a-dxf-batch-s0-r3` |
| Método | dos auditores independientes con contexto nuevo, sólo lectura, sin las conclusiones del coordinador: **A** (semántica geométrica, trazabilidad de cada regla a decisiones autorales o contratos aprobados, coincidencia literal de DB-25a/32/33/34/35, decisiones abiertas, garantías no demostradas, enmiendas a R-c, compatibilidad, upstream, coherencia) y **B** (transacción, aislamiento, efectos fuera del documento, recursos, interfaz, validación y discriminación de las pruebas); ambos leyeron el texto íntegro del contrato, la ADR, la hoja, la matriz y el prompt, los contratos compuestos y el código real (`UndoManagerD`, `GeoCeDGUndoManager`, `GeoCeDGDocumentInsertion`, `AppD`, `AppGeoCeDG`, `GgbAPI`, `FileDropTargetListener`, `AutoColor`, `GeoElement`, `DxfReferenceConversionService`, `GeoCeDGDxfReferenceSession`) |
| Resultado | **ningún hallazgo MATERIAL** en ninguna ronda; primera auditoría: 22 hallazgos SIGNIFICANT y 12 MINOR, corregidos en la revisión 9; primera reverificación: 2 residuales parciales por auditor y hallazgos nuevos introducidos por las correcciones, corregidos en la revisión 10 (§3); todos dentro de las decisiones autorales existentes |

## 1. Hallazgos y disposición

Severidades: MATERIAL = contradicción o garantía que no puede especificarse sin contradicción, o
que exige una nueva decisión autoral; SIGNIFICANT = debe corregirse antes de la adopción, dentro de
las decisiones existentes; MINOR = editorial.

### 1.1 Auditoría A (trazabilidad normativa, semántica y compatibilidad)

| Id | Sev. | Hallazgo | Disposición (revisión 9) |
|---|---|---|---|
| A1 | SIGNIFICANT | la nueva aceptación de DB-32 se limitaba a las estimaciones tras los pasos 3 y 5 | cualquier estimación posterior por encima del límite superior aceptado, también la de tiempo restante durante la confirmación (pausa entre porciones; Cancel → rollback): contrato §5.3, §16; ADR decisión 2; hoja DB-32; BT-55, BT-66 |
| A2 | SIGNIFICANT | la puerta de ventana real cubría sólo una parte de DB-34; faltaba «no reducir silenciosamente los requisitos» | los nueve puntos de DB-34 en el nivel W nuevo (secuencia SMK-9 técnica, BT-59, BT-64, BT-70): contrato §18.1; matriz §0, §4 |
| A3 | SIGNIFICANT | frases de la ADR contrarias a las decisiones (admisión por tiempo, «crear curvas avanza el índice», plazo) | corregidas: ADR decisión 1 y riesgos de compatibilidad |
| A4 | SIGNIFICANT | la derivación de DB-12 (50 % del heap desde C-4) no se sostenía | sin fracción fija ni límite numérico; rechazo antes de mutar sólo cuando la predicción calibrada dice que la operación, su rollback o una recarga posterior no caben en el heap disponible: contrato §15.2; registro N1 §3; hoja DB-12; prompt |
| A5 | SIGNIFICANT | la opción «ocultar referencias convertidas» contradecía R-c §7 y ensanchaba B-RC-1 | opción retirada de v1 (contrato §6.2, §16; hoja DB-14); B-RC-1 y B-RC-3 limitados a las cláusulas de Undo de la fila *Import* y a la fila *Undo / Redo* |
| A6 | SIGNIFICANT | autoridad de acuñación de ids de referencia incoherente | `GeoCeDGDxfReferenceSession` (autoridad existente) mediante un método de instantánea candidata: contrato §7; hoja DB-30; prompt |
| A7 | SIGNIFICANT | la regla de frescura contradecía BT-49 y una animación en marcha la rompía | BT-49 alineado con el contrato; animaciones, reproducción del Protocolo y temporizadores suspendidos desde la aceptación: contrato §5.1, §5.3; hoja DB-26 |
| A8 | SIGNIFICANT | la compensación del índice de color suponía una exclusividad no demostrada | exclusividad afirmada (hilo de eventos, diálogos de error desactivados, contador de despachos, ninguna mutación de construcción fuera del hilo de eventos; si no, no se compensa y se informa): contrato §12.12 G1, R12; BT-64 |
| A9 | SIGNIFICANT | la preparación en un hilo de trabajo chocaba con A-DXF1 §13 y no tenía alternativa | paso 4 en un ayudante oculto creado, usado y liberado en el hilo de eventos, por porciones: contrato §5.1, §12.3, B-AX-1; BT-48 en I0 |
| A10 | SIGNIFICANT | el contrato no se detenía ante rutas upstream no previstas | parada genérica en §4 y §19 (instrucción §7) |
| A11 | MINOR | F-1/F-2 «por ejemplo»; faltaba detener la promoción de la prueba vertical | contrato §12.11 |
| A12 | MINOR | bloqueo de API atribuido al diálogo modal | guarda central: contrato §12.5 paso 1 |
| A13 | MINOR | cifras de la fase final anteriores al reinicio de apariencia y al refresco | sección crítica mínima por contenido; refresco fuera de ella, medido (BT-59): contrato §12.5, §12.9 |
| A14 | MINOR | el argumento `isAutoColor()=false` no discrimina | retirado; la prueba es la medición de índices: registro N1 §2.1; contrato B16 |
| A15 | MINOR | identificadores del inventario distintos entre registro y contrato | alineados G1–G5 |
| A16 | MINOR | causa `BATCH_RESOURCE_LIMIT_EXCEEDED` inexistente | `BATCH_MEMORY_LIMIT_EXCEEDED` en BT-28 |
| A17 | MINOR | nombres y revisiones obsoletos (`E_commit`, `READY_TO_COMMIT`, revisiones de la hoja, SMK-8, encabezados, R-c §6, B13, estado de la ADR) | corregidos; B13 marcado «no usado» |
| A18 | MINOR | clase de verificación atribuida a una declaración autoral y a la parte archivada de `verification-levels.md` | prompt y registro N1: etiqueta de planificación desde la instrucción §8 y el registro ejecutable |
| A19 | MINOR | DB-8 sólo en parte: `ε_r` no visibles antes de aceptar | la estimación muestra el rango de las `ε_r` en unidades del modelo: contrato §5.3, §16; BT-66 |

### 1.2 Auditoría B (transacción, aislamiento, efectos, recursos, validación)

| Id | Sev. | Hallazgo | Disposición (revisión 9) |
|---|---|---|---|
| B1 | SIGNIFICANT | carrera en el punto de linealización: verificación del historial temporal y recomprobación en retenciones distintas; comando ajeno perdido | registro, verificación, recomprobación y empalme en **una** retención del monitor (patrón `attachBlock`); se borra todo comando temporal fuera del historial final: contrato §12.5, §12.7, §19; BT-69 |
| B2 | SIGNIFICANT | el respaldo heredado de carga fallida restaura el estado actual; último recurso sin instantánea | cursor en la línea base, toda carga fallida informada (la sustitución de GeoCeDG lanza para toda clase de estado), instantánea de recuperación en `E_begin`, todo subpaso fallido → `BATCH_RESTORATION_FAILED`: contrato §11.3, §12.5, §12.7, §12.8; BT-33 |
| B3 | SIGNIFICANT | verificación previa a declarar más débil que el certificado de Insertar archivo | certificado de restauración (certificado de Insertar archivo + almacén + historial + sesión con la capa más alta usada): contrato §12.8; BT-63 |
| B4 | SIGNIFICANT | Escape desde cualquier `AppD` oculta cualquier `JDialog`; `exit()` llega a `exitFrame()` sin guardar | guarda de teclado de toda la JVM; descarte = Cancel; `exit`/`exitFrame` guardados: contrato §5.3, §12.11; BT-70 |
| B5 | SIGNIFICANT | sin método de completitud del inventario; ningún nivel de ventana real | enumeración en tiempo de ejecución sembrada con `isInsertionIsolated()`, una regresión negativa por clase, nivel W: contrato §12.11; matriz §0, BT-61 |
| B6 | SIGNIFICANT | el anfitrión auxiliar deja estado global y se declaraba Cancel antes de liberarlo | ayudante de Insertar archivo en el hilo de eventos (H-1 a H-3), liberado antes del estado terminal; inventario G4 ampliado: contrato §5.3, §12.3, §12.12; BT-48, BT-65 |
| B7 | SIGNIFICANT | compensación de color: exclusividad, rama muerta, oráculo no discriminante | exclusividad afirmada, `finally`, rama muerta retirada; BT-64 con consumo de otro documento entre porciones, control negativo de restauración desde `E_begin` y despacho anidado inyectado |
| B8 | SIGNIFICANT | nueva aceptación de DB-32 restringida | igual que A1 |
| B9 | SIGNIFICANT | «fase final mínima» sin definir | mínima por contenido (lista cerrada de operaciones), marca de dibujo o reinicio sin notificación por objeto, refresco tras la sección crítica y medido: contrato §12.5, §12.9, §12.11; BT-62, BT-59 |
| B10 | SIGNIFICANT | sin prueba de errores de recursos presentados como cancelación | BT-68; causas alineadas (§11.3) |
| B11 | SIGNIFICANT | BT-49 contradecía §5.3; sin prueba de frescura entre porciones | BT-49 reescrito; BT-67 |
| B12 | SIGNIFICANT | texto obsoleto de la ADR | igual que A3 |
| B13 | MINOR | fila de la sonda N1 etiquetada como recarga nativa cuando usó `GgbAPI.setXML`; ejecución `FAILED` no declarada | reetiquetada y declarada; la ruta de restauración se mide por `loadUndoInfo` en BT-64: registro N1 §2.1; contrato B16 |
| B14 | MINOR | almacenes que ignoran la bandera del núcleo; bloqueo atribuido al diálogo modal | contrato §12.7 (riesgo residual: guarda central o rollback por las comprobaciones de la fase final), §12.5 paso 1 |
| B15 | MINOR | inconsistencias editoriales (`E_commit`, identificadores G, clases de §11.3, DB-18, animaciones, configurabilidad) | corregidas; parámetros técnicos configurables declarados en §12.9 |

## 2. Condiciones de adopción (instrucción §4.1) tras las correcciones

| # | Condición | Veredicto de los auditores sobre `02a321e9` | Tras la revisión 9 |
|---|---|---|---|
| 1 | reglas sustantivas derivadas de decisiones autorales o contratos aprobados | se cumple tras correcciones (A4, A5, A6, A19) | DB-12 rederivada, DB-14 retirada, autoridad de ids nombrada, `ε_r` visibles |
| 2 | DB-25a, DB-32, DB-33 y DB-34 coinciden con la instrucción | se cumple tras correcciones (A1, A2, A3, A11, B8) | corregidas |
| 3 | sin contradicciones materiales | se cumple tras correcciones (ningún MATERIAL) | corregidas |
| 4 | sin decisiones arquitectónicas abiertas indispensables | se cumple tras correcciones (A4, A6, A9) | corregidas |
| 5 | sin garantías científicas no demostradas | se cumple (menores A13, A14, B7, B13, B14) | corregidas |
| 6 | enmiendas de R-c limitadas a la excepción transaccional del Undo único | se cumple tras correcciones (A5) | B-RC-1 y B-RC-3 acotados |
| 7 | impacto upstream identificado y justificado | se cumple tras correcciones (A9, A10) | parada genérica; controles por enganches propios de GeoCeDG |
| 8 | pruebas exigibles especificadas y ejecutables | se cumple tras correcciones (B2, B5, B6, B7, B10, B11) | nivel W, BT-33, BT-48, BT-61, BT-64, BT-65, BT-67 a BT-70 |
| 9 | candidato limpio con verificación aceptada | se cumple para `02a321e9` | se restablece sobre el candidato corregido (§3) |

## 3. Reverificación

### 3.1 Primera ronda (candidato `b742146947447f721a1ee45739bb4564b94080b5`, árbol `121f4e0750957324e507c86b359bb94cd02d44c2`, STATIC `verification-f3eb28c7587b4d77ab2875b0d79c2a24` aceptado)

Los mismos dos auditores comprobaron cada disposición contra el texto nuevo y el código, y
buscaron problemas introducidos por las correcciones. **Ningún hallazgo MATERIAL.**

- Auditoría A: A1–A6, A8–A17 y A19 cerrados; A7 y A18 parcialmente cerrados.
- Auditoría B: B1, B2, B4–B6 y B8–B15 cerrados, con comprobación en el código de B1 (registro
  síncrono dentro del monitor sin interbloqueo), B2 (`handleUndoLoadFailure` sobrescribible,
  `loadUndoInfo` protegido final), B4 (toda instancia es `AppGeoCeDG`) y B6 (`releaseInsertionHelper`
  retira el despachador y el oyente de acoplamiento); B3 y B7 parcialmente cerrados.

Hallazgos nuevos o residuales y su disposición en la revisión 10 del contrato (revisión 9 de la
matriz, revisión 10 de la hoja):

| Id | Sev. | Hallazgo | Disposición |
|---|---|---|---|
| A7 (residual) | SIGNIFICANT | los valores de frescura se tomaban al empezar el lote, antes de suspender la animación | resumen, historial y almacén tomados en la aceptación tras la suspensión; unidad y permiso Locus V2 del paso 1: contrato §5.3 |
| A18 (residual) | MINOR | la fila DB-18 de la hoja citaba la parte archivada | corregida |
| A-N1 / B-N1 | SIGNIFICANT | la instantánea verificada en `E_begin` hace una carga de preflight que consume el índice de color también en el éxito | el archivo de recuperación se escribe sin preflight; el preflight sólo en el último recurso, con el aislamiento G1: contrato §12.5, §12.8, §12.12; BT-64 (a), (f) |
| A-N2 / B-N2 | SIGNIFICANT | `E_begin` y la creación del ayudante eran bloqueos sin Cancel no contabilizados, contra §12.9 y §19 | lista cerrada de sucesos acotados sin Cancel (cada porción, creación y liberación del ayudante, `E_begin` sin carga), mostrados, contados en la estimación y en `M̂`, medidos en ventana real; §12.4, §12.9, §15.2, §19 alineados; BT-59 |
| A-N3 | SIGNIFICANT | el punto de estrangulamiento «objeto API» no puede ser una subclase de `GgbAPID` (el sandbox sólo admite esa clase) | la API queda inalcanzable al bloquear todos los guiones y suspender todos los oyentes; ninguna subclase; un cambio del sandbox o de `GgbAPID` es upstream para el autor: contrato §12.11 |
| A-N4 | MINOR | la ausencia de mutaciones fuera del hilo de eventos se afirmaba como hecho | premisa que la implementación establece por su inventario: §12.12 G1 |
| A-N5 | MINOR | el ayudante vive entre eventos con su marco, despachador y oyente registrados | instancia activa devuelta al documento vivo al crearlo; neutralizados por modalidad y guarda de teclado; BT-48, BT-70 |
| B3 (residual) / B-N3 | SIGNIFICANT | el certificado usaba `sameInstances`, que no puede cumplirse tras una recarga; la capa más alta usada y la memoria de líneas no se restauraban | comprobaciones serializables y por etiqueta; `restoreMaxLayerUsed` y re-resolución por etiqueta en §12.7 paso 4; §12.11 remite al certificado; BT-63 con capa más alta |
| B7 (residual) | SIGNIFICANT | el detector de despacho anidado no veía los eventos de invocación | detector que observa todo despacho, eventos de invocación incluidos; BT-64 (e) inyecta un diálogo modal y un bucle secundario de tareas |
| B-N4 | MINOR | sin definir dónde corre el nivel W | pruebas Desktop registradas en la selección de la fase, con ventanas reales, que fallan sin pantalla: matriz §0, contrato §18.1, prompt |

### 3.2 Segunda ronda (candidato `7891ac3facf9df5bd4c6cf7d08ae14612c9db1bf`, árbol `810ee47d8d922b8481f1d078ecdc144395af100d`, STATIC `verification-3646655e2eac4dd39db4157f8b8ec321` aceptado)

- Auditoría A: A7, A18 y A-N1 a A-N5 cerrados; condiciones 1, 2, 5, 6 y 7 se cumplen; condición 4
  tras corregir R1.
- Auditoría B: B3, B7 y B-N1 a B-N4 cerrados, con comprobación en el código (cola de eventos
  empujada que ve los eventos de invocación y los bucles secundarios; `serializableDifferences`
  utilizable sola; `restoreMaxLayerUsed` existe y puede bajar el valor; el aislamiento sólo exige que
  la instantánea no esté liberada); condiciones 3, 5, 8 y 9 **se cumplen** para `7891ac3f`.

| Id | Sev. | Hallazgo | Disposición (revisión 11 del contrato) |
|---|---|---|---|
| R1 | SIGNIFICANT | diferir la verificación del archivo de recuperación quitaba la garantía «verificada antes de mutar» que el contrato aprobado de Insertar archivo exige a su aislamiento | el archivo se escribe **y se verifica** en su propio suceso al final del paso 5, antes de toda mutación, con el aislamiento del índice de color alrededor del preflight; un fallo rechaza antes de mutar (`BATCH_RECOVERY_SNAPSHOT_FAILED`): contrato §11.2, §12.4, §12.5, §12.8, §12.12; BT-33, BT-64 |
| R2 | MINOR | sin criterio de aceptación para los sucesos acotados; faltaba el refresco posterior al punto de linealización | refresco añadido a la lista cerrada; criterio: ninguno crece con el número de entidades y todo el que supere el objetivo de respuesta de una porción se informa al autor: contrato §12.9; BT-59 |
| NB1 | MINOR | la cola de eventos empujada es un cambio global del proceso | fila G6 del inventario; BT-65 |
| NB2 | MINOR | fallo del preflight en el último recurso y consumo de «Guardar copia» sin especificar | la verificación ya no se difiere; «Guardar copia verificada» reverifica cada copia; su consumo es una acción del usuario clasificada como O-23: §12.8, §12.12 G1; BT-64 (f) |
| NB3 | MINOR | efectos transitorios del ayudante vivo en la lista de ventanas | §12.12 G4; BT-48 |

### 3.3 Tercera ronda

Registrada en el [registro de adopción condicionada](pre_g9b_maint_a_dxf_batch_n2_conditional_adoption_record.md),
que sólo existe si las nueve condiciones se cumplen sobre el candidato final.