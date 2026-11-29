# PRE-G9B-MAINT-A-DXF-BATCH — auditoría integral N2 del candidato normativo

| Campo | Valor |
|---|---|
| Estado | **INFORME DE AUDITORÍA INDEPENDIENTE (N2).** `selfApproved=false`. Registra la auditoría integral que la instrucción autoral del 2026-11-29 exige antes de la adopción condicionada (§4 y §4.1; texto literal en el anexo A del [registro N1](pre_g9b_maint_a_dxf_batch_n1_decision_record.md)), la disposición de cada hallazgo y la reverificación. No adopta ni aprueba nada |
| Candidato auditado | `02a321e926c232dafc46416ed19566bc70a8e50f` (árbol `51e324a7bce7c90b6e598105f5a27e0c3ff266cc`, STATIC `verification-ea219baad2064d19a51b7b0ee7db72e2` aceptado), rama `phase/pre-g9b-maint-a-dxf-batch-s0-r3` |
| Método | dos auditores independientes con contexto nuevo, sólo lectura, sin las conclusiones del coordinador: **A** (semántica geométrica, trazabilidad de cada regla a decisiones autorales o contratos aprobados, coincidencia literal de DB-25a/32/33/34/35, decisiones abiertas, garantías no demostradas, enmiendas a R-c, compatibilidad, upstream, coherencia) y **B** (transacción, aislamiento, efectos fuera del documento, recursos, interfaz, validación y discriminación de las pruebas); ambos leyeron el texto íntegro del contrato, la ADR, la hoja, la matriz y el prompt, los contratos compuestos y el código real (`UndoManagerD`, `GeoCeDGUndoManager`, `GeoCeDGDocumentInsertion`, `AppD`, `AppGeoCeDG`, `GgbAPI`, `FileDropTargetListener`, `AutoColor`, `GeoElement`, `DxfReferenceConversionService`, `GeoCeDGDxfReferenceSession`) |
| Resultado | **ningún hallazgo MATERIAL** en ninguno de los dos alcances; 22 hallazgos SIGNIFICANT y 12 MINOR, todos corregibles dentro de las decisiones autorales existentes; corregidos en la revisión 9 del contrato, la revisión 9 de la ADR y de la hoja, la revisión 8 de la matriz, el registro N1 y el prompt |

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

La reverificación independiente de las correcciones sobre el candidato corregido y su STATIC se
registran en el [registro de adopción condicionada](pre_g9b_maint_a_dxf_batch_n2_conditional_adoption_record.md),
que sólo existe si las nueve condiciones se cumplen.
