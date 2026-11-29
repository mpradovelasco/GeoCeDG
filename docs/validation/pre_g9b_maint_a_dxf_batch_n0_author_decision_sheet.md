# PRE-G9B-MAINT-A-DXF-BATCH-N0 — hoja de decisiones autorales (revisión 7)

| Campo | Valor |
|---|---|
| Estado | **CANDIDATA — CONTRATO `NORMATIVE CANDIDATE — READY FOR AUTHOR ADOPTION`** (revisión 7, 2026-11-29, tras la política autoral de estimación y aceptación y la [revisión conjunta de DB-25a y DB-25b](pre_g9b_maint_a_dxf_batch_db25_policy_review.md)). `selfApproved=false`. Esta hoja no decide nada: registra DB-10, la política del 2026-11-29 y la decisión autoral DB-33, presenta DB-25a con la adaptación A2-I y las decisiones abiertas DB-32 y DB-34, y enumera las de adopción. Las deducidas se marcan **DEDUCIDA** y no se elevan |
| Documentos | contrato [`cedg-dxf-batch-import/v1`](../../geocedg/specs/import/dxf-batch-import.md) (revisión 6); [ADR 0046](../adr/0046-single-undo-step-for-dxf-batch-import.md) (propuesta, revisión 6); [informe S0-R3](pre_g9b_maint_a_dxf_batch_s0_r3_characterization_report.md); [informe S0 con su revisión R2](pre_g9b_maint_a_dxf_batch_s0_characterization_report.md); [matriz de validación](pre_g9b_maint_a_dxf_batch_validation_matrix.md) (revisión 4); [prompt candidato](../../.github/prompts/tasks/pre-g9b-maint-a-dxf-batch-implementation.prompt.md) |
| Base | `a494e1286d2d83bf16ca3c724ac30522abf94f0f` (árbol `83f74bdecd4e1125b4254503a368addb34c93007`): fusión local no publicada de `main` `a59f1faf` en el candidato N0/S0 `b8d969ba` |
| Insumo autoral | encargo A (2026-11-27), resolución focal de la puerta A (2026-11-27) y autorización de S0-R3 (2026-11-29); citados literalmente en el contrato §1 |
| Evidencia | S0 (`SHA256SUMS.txt` `a1c3094e…7764` + adenda `57f62909…1df3`), S0-R2 (`58b00561…c550`) y **S0-R3** `artifacts/agent/dxf-batch-s0-r3-evidence/` (manifiesto en el informe S0-R3 §20). Cifras de una estación (24 procesadores lógicos, 32 GiB) y una JVM de pruebas Java 17 con heap explícito, sobre modelos de sonda |

**Qué cambia con S0-R3.** La ruta de confirmación de las revisiones 3–5 (recarga de la
construcción completa de una copia auxiliar) es exacta a todos los tamaños medidos, pero
**imposible** en documentos con disposición de controles (la copia por XML genérico se rechaza:
`CU8_LAYOUT_CONTEXT`), recrea todos los objetos preexistentes y cuesta lo que el documento entero
(2,77 s para 10 referencias en un documento de 5 001 objetos). La creación directa de lo preparado
en el documento vivo dentro de un único evento es exacta, conserva intactos los objetos previos
(estados nativos y disposición de controles incluidos) y cuesta lo que el lote en ese documento
(0,33 s para las mismas 10 referencias). Con una admisión previa y un plazo dentro del evento, la
creación queda acotada y la fase no cancelable es visible. Pero la serialización fija y, ante un
fallo o un plazo vencido, la restauración del documento previo crecen con el documento **previo**
(1,8–1,9 s con 5 001 objetos; 4,3–4,8 s con 10 001) y el plazo no puede acortarlas: si el presupuesto
de «Finalizando» debe cubrir también ese peor caso es una elección del autor (DB-25b) que la
evidencia mide pero no puede tomar. Por eso la revisión 6 dejó el contrato bloqueado en DB-25.

**Qué cambia con la revisión 7.** La política del autor del 2026-11-29 sustituye el rechazo por
tiempo por una estimación con aceptación explícita. Sin ese rechazo, A2 en un solo evento bloquearía
el EDT toda la confirmación aceptada (9,4 s para 800 referencias): sin Cancel, sin repintado, «No
responde». La adaptación focal A2-I divide la confirmación en porciones con Cancel entre ellas y
mantiene todo lo demás. DB-25b y DB-27 quedan superadas y el contrato pasa a `READY FOR AUTHOR
ADOPTION`, pendiente de DB-25a, DB-32 y DB-34; DB-33 quedó decidida por el autor el mismo día (opción A con aislamiento estricto) ([revisión conjunta](pre_g9b_maint_a_dxf_batch_db25_policy_review.md)).

## 1. Decisión autoral registrada

| Id | Decisión | Texto y efecto |
|---|---|---|
| DB-10 | Cancelación durante el procesamiento | **DECIDIDA POR EL AUTOR (2026-11-27, resolución focal §5):** «No se acepta una interpretación que haga que el lote deje de ser cancelable durante una fase prolongada de creación de construcciones. […] Si el usuario cancela durante el procesamiento de la importación, se restaurará íntegramente el estado documental anterior a esa importación. La operación deberá seguir permitiendo cancelación mientras se presente al usuario como importación en curso, sin simular finalización ni desactivar prematuramente la cancelación.» Efecto: transacción compuesta en ocho pasos; preparación fuera del documento activo; corte visible («Finalizando») y punto de linealización explícitos (contrato §5, §12) |
| Política 2026-11-29 | Admisión y duración | **PROPUESTA POR EL AUTOR (2026-11-29), «Revisión de DB-25: política de admisión y duración»:** estimación previa con incertidumbre y aceptación explícita; sin límite arbitrario de referencias, construcciones ni tiempo más allá de las capacidades y restricciones de seguridad aprobadas; una duración elevada no es causa de inadmisión; se mantienen memoria y recursos, atomicidad, continuación, Undo/Redo único, cancelación con rollback completo, ausencia de estados parciales observables como construcciones confirmadas y comprobación del comportamiento real de Desktop. Efecto en la revisión 7: confirmación por porciones (A2-I), sin rechazo por tiempo; DB-25b y DB-27 superadas |
| DB-33 | Lectura de la obligación 6: visualización durante la confirmación | **DECIDIDA POR EL AUTOR (2026-11-29, «Decisión autoral DB-33»): opción A** — «visualización progresiva de construcciones provisionales durante la importación automática DXF, con aislamiento transaccional estricto»; los objetos provisionales se distinguen visualmente y quedan bajo control exclusivo de la transacción; ninguna herramienta, script, API, operación documental, mecanismo externo de observación ni otro consumidor puede usarlos como confirmados; sin cambios duraderos en objetos preexistentes; confirmación única con un solo Undo/Redo; cancelación declarada sólo tras restaurar y verificar; nunca se guarda ni exporta un documento parcialmente confirmado; «Importación en curso — cambios provisionales»; aislamiento **demostrado** (no basta bloquear menús); pruebas automáticas y smoke en ventana real; si el aislamiento no puede demostrarse, se presenta una alternativa que no exponga estado parcialmente confirmado, sin degradación silenciosa. No autoriza por sí sola la implementación ni la adopción. Efecto: contrato §1.6, §12.11; ADR 0046; matriz BT-59 a BT-63, SMK-9; prompt |

## 2. Decisión arquitectónica con recomendación de la evidencia

| Id | Decisión | Alternativas medidas (S0-R3) | Recomendación (no adoptada) |
|---|---|---|---|
| DB-25a | **Arquitectura de la confirmación y propietario de las identidades** | **A2-I** (recomendada): A2 con la confirmación en porciones del EDT de ≤ 100 ms + una entidad, Cancel entre porciones con rollback completo por la línea base temporal y una fase final breve (registro Undo síncrono, recomprobación, punto de linealización); estimación y aceptación antes de modificar el documento. Medido: 1 600 referencias en 288 porciones con latencia del EDT p99 130 ms y máx. 301 ms, frente a 9,4 s de bloqueo para 800 referencias en un solo evento; Cancel al 90 % → `diff=[]`. **A2 en un solo evento**: sólo compatible con un rechazo por tiempo, que la política suprime. **A1**: imposible con disposición de controles. **B con nada visible**: bloqueo largo al final | **A2-I**. La elección es del autor |
| DB-25b | Alcance del límite de la fase «Finalizando» | **SUPERADA** por la política del 2026-11-29: ninguna duración es causa de inadmisión; con A2-I la única fase no cancelable tras la aceptación, además de la restauración de una cancelación aceptada, es la fase final, breve (77–309 ms medidos hasta 16 000 objetos) | cerrar como superada |

## 3. Adopción normativa

| Id | Decisión | Opciones | Recomendación |
|---|---|---|---|
| DB-1 | Adoptar `cedg-dxf-batch-import/v1` (revisión 7, con DB-33 incorporada) | A: adoptar tras DB-25a, DB-32 y DB-34; B: adoptar con cambios; C: no adoptar | **A** |
| DB-2 | Aplicar las enmiendas del anexo A (B-RC-1 nuevo R-c §7.3 delimitado a la transacción compuesta, B-RC-2 a B-RC-6, B-ADR44-1, B-IMP-1, B-IMP-2, B-AX-1 revisada, B-EXP-1) | A: en el incremento de adopción; B: al cerrar la implementación | **A** (hasta entonces no se editan) |
| DB-17 | Aceptar ADR 0046 (revisión 6), **incluido el protocolo B1 normativo** (contrato §12.7): ninguna tarea asíncrona propia del lote (almacén síncrono) y Undo del núcleo inactivo desde la barrera hasta el registro; token de transacción en todo evento del trabajador; rechazo, nunca absorción, de un almacén ajeno pendiente; barrera de generación; **recomprobación de quiescencia bajo el monitor justo antes del punto de linealización**; rollback que restaura la **línea base temporal** (nunca el estado actual), resuspende los oyentes tras cada carga nativa, línea base de cierre, `attach()` y después vista activa, sesión y bandera de guardado | A: aceptar; B: rechazar | **A**. Demostrado sobre el gestor Undo real del producto con un método de almacén síncrono de sonda (S0-R3 M07–M21) con controles negativos: sin línea base de cierre resucitan 85 huérfanos (M08c); sin recomprobación previa al punto de linealización un almacén pendiente aterriza en el historial final (M20); sin ninguna guarda de eventos caducos una transacción cancelada publica después (M13; la necesidad del token por encima de la comprobación de estado terminal no se sondeó por separado) |

## 4. Decisiones abiertas para autorizar la implementación

| Id | Decisión | Opciones | Recomendación |
|---|---|---|---|
| DB-27 | `T_COMMIT_MAX` | **SUPERADA** por la política: lo sustituye un presupuesto técnico de porción (100 ms, ajustable en la implementación), que nunca es causa de inadmisión | cerrar como superada |
| DB-12 | Techo de memoria y calibración del modelo de admisión | A: techo = 50 % del heap máximo (lectura (a) de C-4) sobre el **pico transitorio** previsto (heap mínimo con el que la operación termina), coeficientes del modelo medidos en la estación de referencia por BT-35 con un factor de seguridad no menor que el mayor cociente medido/previsto fuera de muestra (S0-R3: 1,20); B: límite fijo de objetos | **A**; ningún valor fijo de objetos (la cifra de 40 000 sigue retirada) |
| DB-28 | Aviso sobre el documento resultante | **integrado en la estimación**: el diálogo muestra la latencia prevista de cada Undo/Redo posterior del documento resultante (8,4 s a 16 000 objetos) | integrar |
| DB-29 | Almacén ajeno pendiente al llegar a la barrera | A: un aplazamiento tras la espera acotada y después rechazo; B: rechazo inmediato | **A** |
| DB-32 | Momento de la aceptación | A: tras el paso 1 con el total previsto (preparación + confirmación + fase final), y nueva petición sólo si la estimación refinada tras el paso 5 supera el límite superior aceptado; B: sólo tras el paso 5 (estimación exacta de la confirmación, pero la preparación ya habrá corrido); C: siempre en ambos | **A** |
| DB-34 | Verificación del comportamiento real de Desktop (obligación 7) | A: primera puerta de la implementación (BT-59 en una ventana real: repintado por porción, latencia, modalidad y bloqueo del cierre, refresco final del Protocolo, restauración), con condición de parada; B: sonda focal previa a la aprobación de la implementación | **A** |
| DB-6 | Redo ante id duplicado o presupuesto superado (**excepción** a la decisión 4) | A: Redo rechazado atómicamente con mensaje, nada cambia; B: Redo parcial; C: Redo que reinserta aunque supere el presupuesto | **A** |
| DB-23 | Clases de documento con metadatos no sondeados (capas ocultas persistidas, unidades, 3D, hoja de cálculo, guiones globales, otras entradas `geocedg_*`) | si la implementación no demuestra la restauración completa para una clase: A rechazar el modo con construcciones en ella; B no ofrecer el lote | **A** (sólo si la demostración falla). Disposición de controles y estados nativos: demostrados en S0-R3 |
| DB-4 | Alcance del Undo | A: sólo el modo con construcciones; B: toda importación | **A** |
| DB-8 | Tolerancia en lote | A: `RELATIVE` por defecto (`f = 10^-5` editable, idéntica a AX-D6) y `ABSOLUTE` opcional; B: sólo `RELATIVE`; C: `ε` común | **A** |
| DB-19 | Aproximación por defecto | A: desactivada; B: activada | **A** |
| DB-14 | Ocultar referencias que reciben construcción | A: opción desactivada por defecto; B: no ofrecerla | **A** |
| DB-13 | Punto de entrada | A: elección de modo en el flujo «Importar referencia DXF…»; B: acción separada | **A** |
| DB-15 | Informe del lote | A: sólo en memoria; B: guardarlo | **A** (D-R1-5) |
| DB-16 | Madurez | A: sin indicador de novedad; B: `experimental` | **A** |
| DB-18 | Clase de verificación, congelada por declaración autoral (`verification-levels.md` §12.8) | A: `ORDINARY`, `INTEGRATED_PHASE`, `STATIC + PHASE PRE-G9B-MAINT-A-DXF-BATCH + INTEGRATION` con la cobertura nombrada (F3, CU7, distribución de controles, RC, EXP, DXF1, operación manual), `FINAL` no propuesto, `GUIDE_IMPACT = UPDATE`, SMK-1 a SMK-8; B: `BOUNDED_PHASE` | **A**; tocar clases Undo heredadas o compartidas, `MyXMLio`, el registro espacial o el núcleo exige `VERIFICATION_ESCALATION_REQUEST` |
| DB-20 | Autorización conjunta de la implementación | autorizar con el prompt candidato y una base exacta que contenga el contrato adoptado, ADR 0046, las enmiendas aplicadas, la evidencia S0, S0-R2 y S0-R3 y la revisión conjunta de DB-25 | tras DB-1, DB-2, DB-17, DB-25a, DB-32, DB-34, DB-12 y DB-6 (DB-33 ya decidida) |

## 5. Decisiones deducidas (no se elevan)

| Id | Contenido | Deducida de |
|---|---|---|
| DB-3 | Undo único con compañero de delta por ids en una tabla lateral de `GeoCeDGUndoManager` | decisión 3 y R-c vigente; aceptación formal con DB-17 |
| DB-5 | Un lote sin construcciones sigue siendo un paso Undo | «toda la importación constituye un único paso Undo» |
| DB-7 | Reinserción en los índices capturados | decisión 4 |
| DB-9 | Ningún cambio automático de grado | AX-D6 |
| DB-11 | Validación global del paso 5 sin preflight del archivo completo: cada curva se verifica en la confirmación y el registro Undo serializa el resultado | paso 5 «validación global» y S0-R3 (verificación por curva a todos los tamaños) |
| DB-21 | Cancel siempre global | decisión 5 |
| DB-22 | Rollback por la línea base temporal y el lector Undo nativo; aislamiento sólo como último recurso | resolución §7.1 y S0-R2/S0-R3 (el XML genérico rechaza la disposición de controles) |
| DB-24 | Excepción inesperada = fallo global | invariante «Fallo global» |
| DB-26 | Frescura en `E_begin` (y, entre porciones, actividad del historial, almacén y token sin cambios): token vigente y, frente a lo capturado al empezar, el mismo resumen del XML de construcción, la misma actividad del historial, la misma instantánea del almacén, la misma unidad de construcción del documento y la creación Locus V2 permitida; si algo cambió, `BATCH_DOCUMENT_CHANGED` antes de mutar | invariante «Fallo global» y la regla que ejercieron las sondas S0-R3 (la regla más débil «la construcción puede cambiar» no se sondeó) |
| DB-30 | Propietarios de identidades: ids de referencia por la orquestación (paso 2); etiquetas e identidades espaciales por el documento vivo dentro de `E_commit`; Redo nunca reacuña | DB-25 (A2) y S0-R3 §4 |
| DB-31 | Notificaciones al Protocolo de construcción, oyentes, guiones y animaciones suspendidos durante toda la confirmación | S0-R3: 31,9 s frente a 0,12 s con 50 referencias; requisito B1 (§12.7, riesgo residual) |

## 6. Demostrado y pendiente

| Punto | Demostrado (modelo de sonda) | Pendiente |
|---|---|---|
| Confirmación exacta a escala | recarga completa: digests iguales de 1 a 2 400 referencias; creación directa: curvas definidas y `APPLICABLE` a todos los tamaños y, **extremo a extremo**, cero discrepancias de bits, digest y bloque entre la salida del paso 4 y los objetos vivos (hasta 800 `P6`, 400 `MIX`, documento preexistente); Undo y Redo con XML idéntico | pruebas de producto (BT-35) |
| Duración y capacidad de respuesta | sin límite temporal; porciones de 114–160 ms como máximo, latencia del EDT p99 ≤ 152 ms en confirmaciones de 2,8 a 32 s; Cancel durante la confirmación con rollback completo; fase final 77–309 ms; restauración 73 ms – 2,1 s con documentos previos de hasta 5 001 objetos | ventana real (BT-59, DB-34); restauración de más de 5 s con documentos previos de más de ≈ 10 000 objetos (residual); calibración de la estimación (DB-12, BT-35) |
| Cancelación | M01–M06 y cancelaciones por tramos: estado completo previo, declarado y asentado | pruebas de producto BT-5 a BT-8, BT-40 |
| B1 y transacciones tardías | M07–M14 y M19–M21 con controles negativos (M08c, M13, M20); historiales no triviales M16–M18 | pruebas de producto BT-39 a BT-47, BT-50 a BT-57; riesgo residual BT-51 |
| Estado completo | para los campos comparados (XML del documento y de la construcción, almacén, UUID, archivo, bandera e `isSaved()`, historial por identidad y cursor, contabilidad, selección, modo, objetos, huérfanos): documento simple, preexistente y con disposición de controles y cadena nativa; guardado y modificado; historial con prefijo y Redo; persistencia tras rollback | vista activa (la carga nativa la fuerza), paso del Protocolo, bloqueo de guiones, bytes de las entradas del archivo y otros metadatos (BT-36, DB-23) |
| Aislamiento de los objetos provisionales (DB-33) | visibles entre porciones (sonda por tramos); rollback del estado comparado | inventario de rutas con pruebas (BT-61), distinción visual y apariencia definitiva (BT-62), restauración verificada antes de declarar la cancelación (BT-63), smoke en ventana real (SMK-9); si no se demuestra, alternativa de visualización para el autor |
| Recursos | `N = Σ(c_i + 4)` exacta; ≈ 4,5 KiB vivos por objeto del documento; con 1 GiB de heap todas las rutas terminaron hasta 32 000 objetos; modelo de creación validado fuera de muestra (0,84–1,20) | heap mínimo y coeficientes en la configuración del producto y en una ventana real; composición de los documentos previos (DB-12) |
| Compañero del almacén | S0 P02, S0-R2 S4 (no reexaminado en S0-R3) | BT-12 a BT-15 |
| Confinamiento de hilos de la preparación | ninguna falla observada | BT-48 |
