# PRE-G9B-MAINT-A-DXF-BATCH-N0 — hoja de decisiones autorales (revisión 6)

| Campo | Valor |
|---|---|
| Estado | **CANDIDATA — CONTRATO `NORMATIVE CANDIDATE — BLOCKED ON DB-25 (DECIDABLE ON THE S0-R3 EVIDENCE)`** (revisión 6, 2026-11-29, tras `PRE-G9B-MAINT-A-DXF-BATCH-S0-R3` y su auditoría independiente). `selfApproved=false`. Esta hoja no decide nada: registra la decisión autoral DB-10 del 2026-11-27, presenta **DB-25 con la recomendación que la evidencia S0-R3 permite (DB-25a) y la subdecisión que la evidencia no puede tomar (DB-25b)**, y enumera las decisiones de adopción. Las que se deducen de decisiones ya aprobadas o de la evidencia se marcan **DEDUCIDA** y no se elevan al autor |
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
evidencia mide pero no puede tomar. Por eso el contrato sigue bloqueado en DB-25, ahora decidible.

## 1. Decisión autoral registrada

| Id | Decisión | Texto y efecto |
|---|---|---|
| DB-10 | Cancelación durante el procesamiento | **DECIDIDA POR EL AUTOR (2026-11-27, resolución focal §5):** «No se acepta una interpretación que haga que el lote deje de ser cancelable durante una fase prolongada de creación de construcciones. […] Si el usuario cancela durante el procesamiento de la importación, se restaurará íntegramente el estado documental anterior a esa importación. La operación deberá seguir permitiendo cancelación mientras se presente al usuario como importación en curso, sin simular finalización ni desactivar prematuramente la cancelación.» Efecto: transacción compuesta en ocho pasos; preparación fuera del documento activo; corte visible («Finalizando») y punto de linealización explícitos (contrato §5, §12) |

## 2. Decisión arquitectónica con recomendación de la evidencia

| Id | Decisión | Alternativas medidas (S0-R3) | Recomendación (no adoptada) |
|---|---|---|---|
| DB-25a | **Arquitectura de la confirmación y propietario de las identidades** | **A2 + C** (recomendada): preparación y autocomprobación en un anfitrión auxiliar que nunca es el documento activo; confirmación en **un** evento EDT que crea lo preparado en el documento vivo por la ruta R2 (etiquetas e identidades espaciales acuñadas por el documento vivo en ese evento), verificación bit a bit, registro Undo síncrono y empalme como punto de linealización; admisión previa por tiempo y memoria predichos y **plazo** dentro del evento con rollback completo si se supera. Medido: exacta de 1 a 2 400 referencias; 0,27 / 0,66 / 2,0 s a 100 / 200 / 400 referencias `P6` en documento casi vacío; 0,33 s (10) y 2,6 s (200) en un documento de 5 001 objetos; correcta en documento con disposición de controles y cadena nativa. **A1** (revisiones 3–5, recarga completa de una copia): exacta, más barata para lotes grandes en documentos pequeños (1,46 s a 400), pero imposible con disposición de controles, recrea todos los objetos y cuesta lo que el documento entero. **B** (por tramos): bloques EDT acotados por tramo y Cancel entre tramos, pero estados parciales **observables** (hasta 220 curvas dibujadas a mitad de lote, o lienzo en blanco y 1,3 s de reacople tras el punto de linealización), mismo trabajo total y rollback de 1,9 s en un documento de 5 001 objetos. **C** sola no es transacción | **A2 + C**. A1 se retira (no aplicable a una clase de documentos ofrecida); B no se recomienda (no cumple «estados parciales sin autoridad observable»). Extremo a extremo (salida del paso 4 frente a objetos vivos): cero discrepancias de bits, digest y bloque hasta 800 `P6`, 400 `MIX` y en documento preexistente. La elección es del autor |
| DB-25b | **Alcance del límite de la fase «Finalizando»** (contrato §12.9) | **Estricto**: `T_COMMIT_MAX` cubre el peor caso completo (serialización fija + creación + restauración del documento previo); la admisión reserva la restauración prevista y el plazo de creación es el resto; el modo con construcciones se rechaza («solo referencias») cuando el documento previo es tan grande que su propia recarga agota el presupuesto: en esta estación, más allá de ≈ 2 000–2 500 objetos con 1 s, ≈ 4 500 con 2 s, ≈ 6 500 con 3 s. **Camino de éxito**: `T_COMMIT_MAX` cubre serialización fija + creación; ante un fallo inesperado o un plazo vencido, la restauración añade lo que dura un Undo ordinario del documento previo (segundos en documentos grandes); todo documento puede usar el modo | **Estricto** si el autor quiere que la decisión 5 («sin fase no cancelable prolongada») se cumpla también en el camino de fallo; **camino de éxito** si prefiere no excluir documentos grandes y acepta que el rollback dure como un Undo del documento. La evidencia mide ambas; no puede elegir |

## 3. Adopción normativa

| Id | Decisión | Opciones | Recomendación |
|---|---|---|---|
| DB-1 | Adoptar `cedg-dxf-batch-import/v1` (revisión 6) | A: adoptar tras DB-25a, DB-25b y DB-27; B: adoptar con cambios; C: no adoptar | **A** |
| DB-2 | Aplicar las enmiendas del anexo A (B-RC-1 nuevo R-c §7.3 delimitado a la transacción compuesta, B-RC-2 a B-RC-6, B-ADR44-1, B-IMP-1, B-IMP-2, B-AX-1 revisada, B-EXP-1) | A: en el incremento de adopción; B: al cerrar la implementación | **A** (hasta entonces no se editan) |
| DB-17 | Aceptar ADR 0046 (revisión 6), **incluido el protocolo B1 normativo** (contrato §12.7): ninguna tarea asíncrona propia del lote (almacén síncrono) y Undo del núcleo inactivo desde la barrera hasta el registro; token de transacción en todo evento del trabajador; rechazo, nunca absorción, de un almacén ajeno pendiente; barrera de generación; **recomprobación de quiescencia bajo el monitor justo antes del punto de linealización**; rollback que restaura la **línea base temporal** (nunca el estado actual), resuspende los oyentes tras cada carga nativa, línea base de cierre, `attach()` y después vista activa, sesión y bandera de guardado | A: aceptar; B: rechazar | **A**. Demostrado sobre el gestor Undo real del producto con un método de almacén síncrono de sonda (S0-R3 M07–M21) con controles negativos: sin línea base de cierre resucitan 85 huérfanos (M08c); sin recomprobación previa al punto de linealización un almacén pendiente aterriza en el historial final (M20); sin ninguna guarda de eventos caducos una transacción cancelada publica después (M13; la necesidad del token por encima de la comprobación de estado terminal no se sondeó por separado) |

## 4. Decisiones abiertas para autorizar la implementación

| Id | Decisión | Opciones | Recomendación |
|---|---|---|---|
| DB-27 | **Presupuesto `T_COMMIT_MAX`** de la fase visible «Finalizando», con el alcance que fije DB-25b | A: 0,5 s (≈ 160 referencias `P6` en documento casi vacío); B: **1 s** (≈ 250; ≈ 60–70 con 5 001 objetos previos); C: 2 s (≈ 400); D: 3 s. Interpolación de lo medido en esta estación para la creación sola; la autocomprobación en vivo añade un 10–20 % y la serialización fija ≈ 15 µs por objeto del documento; con DB-25b estricto, además, la restauración prevista del documento previo (contrato §12.9) | **B** con DB-25b estricto, o **C** si el autor quiere admitir documentos previos de hasta ≈ 4 500 objetos en modo estricto |
| DB-12 | Techo de memoria y calibración del modelo de admisión | A: techo = 50 % del heap máximo (lectura (a) de C-4) sobre el **pico transitorio** previsto (heap mínimo con el que la operación termina), coeficientes del modelo medidos en la estación de referencia por BT-35 con un factor de seguridad no menor que el mayor cociente medido/previsto fuera de muestra (S0-R3: 1,20); B: límite fijo de objetos | **A**; ningún valor fijo de objetos (la cifra de 40 000 sigue retirada) |
| DB-28 | Aviso sobre el documento resultante | A: sin aviso; B: aviso, sin rechazo, cuando la recarga prevista del documento resultante (latencia de cada Undo/Redo posterior: 8,4 s a 16 000 objetos) supere un umbral | **B** (independiente de DB-25b, que rige la fase «Finalizando») |
| DB-29 | Almacén ajeno pendiente al llegar a la barrera | A: un aplazamiento tras la espera acotada y después rechazo; B: rechazo inmediato | **A** |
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
| DB-20 | Autorización conjunta de la implementación | autorizar con el prompt candidato y una base exacta que contenga el contrato adoptado, ADR 0046, las enmiendas aplicadas y la evidencia S0, S0-R2 y S0-R3 | tras DB-1, DB-2, DB-17, DB-25a, DB-25b, DB-27, DB-12 y DB-6 |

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
| DB-26 | Frescura en `E_commit`: token vigente y, frente a lo capturado al empezar, el mismo resumen del XML de construcción, la misma actividad del historial, la misma instantánea del almacén, la misma unidad de construcción del documento y la creación Locus V2 permitida; si algo cambió, `BATCH_DOCUMENT_CHANGED` antes de mutar | invariante «Fallo global» y la regla que ejercieron las sondas S0-R3 (la regla más débil «la construcción puede cambiar» no se sondeó) |
| DB-30 | Propietarios de identidades: ids de referencia por la orquestación (paso 2); etiquetas e identidades espaciales por el documento vivo dentro de `E_commit`; Redo nunca reacuña | DB-25 (A2) y S0-R3 §4 |
| DB-31 | Notificaciones al Protocolo de construcción, oyentes y guiones suspendidos durante `E_commit` | S0-R3: 31,9 s frente a 0,12 s con 50 referencias; requisito B1 (§12.7, riesgo residual) |

## 6. Demostrado y pendiente

| Punto | Demostrado (modelo de sonda) | Pendiente |
|---|---|---|
| Confirmación exacta a escala | recarga completa: digests iguales de 1 a 2 400 referencias; creación directa: curvas definidas y `APPLICABLE` a todos los tamaños y, **extremo a extremo**, cero discrepancias de bits, digest y bloque entre la salida del paso 4 y los objetos vivos (hasta 800 `P6`, 400 `MIX`, documento preexistente); Undo y Redo con XML idéntico | pruebas de producto (BT-35) |
| Brevedad | creación acotada por el plazo (E2D: 1,03 s con presupuesto de 1 s); serialización fija y restauración medidas | alcance del límite (DB-25b), `T_COMMIT_MAX` (DB-27); calibración en la estación de referencia (DB-12, BT-35, BT-55); costes en una ventana real (no medidos) |
| Cancelación | M01–M06 y cancelaciones por tramos: estado completo previo, declarado y asentado | pruebas de producto BT-5 a BT-8, BT-40 |
| B1 y transacciones tardías | M07–M14 y M19–M21 con controles negativos (M08c, M13, M20); historiales no triviales M16–M18 | pruebas de producto BT-39 a BT-47, BT-50 a BT-57; riesgo residual BT-51 |
| Estado completo | para los campos comparados (XML del documento y de la construcción, almacén, UUID, archivo, bandera e `isSaved()`, historial por identidad y cursor, contabilidad, selección, modo, objetos, huérfanos): documento simple, preexistente y con disposición de controles y cadena nativa; guardado y modificado; historial con prefijo y Redo; persistencia tras rollback | vista activa (la carga nativa la fuerza), paso del Protocolo, bloqueo de guiones, bytes de las entradas del archivo y otros metadatos (BT-36, DB-23) |
| Recursos | `N = Σ(c_i + 4)` exacta; ≈ 4,5 KiB vivos por objeto del documento; con 1 GiB de heap todas las rutas terminaron hasta 32 000 objetos; modelo de creación validado fuera de muestra (0,84–1,20) | heap mínimo y coeficientes en la configuración del producto y en una ventana real; composición de los documentos previos (DB-12) |
| Compañero del almacén | S0 P02, S0-R2 S4 (no reexaminado en S0-R3) | BT-12 a BT-15 |
| Confinamiento de hilos de la preparación | ninguna falla observada | BT-48 |
