# PRE-G9B-MAINT-A-DXF-BATCH-N0 — hoja de decisiones autorales (revisión 4)

| Campo | Valor |
|---|---|
| Estado | **CANDIDATA — CONTRATO `NORMATIVE CANDIDATE — BLOCKED ON EXPLICIT ARCHITECTURAL DECISION`.** `selfApproved=false`. Esta hoja no decide nada: registra la decisión autoral DB-10 del 2026-11-27, plantea la **decisión mínima DB-25** que desbloquea el contrato y enumera las demás decisiones abiertas. Las que se deducen de decisiones ya aprobadas se marcan **DEDUCIDA** y no se elevan al autor (resolución focal §15) |
| Documentos | contrato [`cedg-dxf-batch-import/v1`](../../geocedg/specs/import/dxf-batch-import.md) (revisión 4); [ADR 0046](../adr/0046-single-undo-step-for-dxf-batch-import.md) (propuesto); [informe S0 con su revisión R2](pre_g9b_maint_a_dxf_batch_s0_characterization_report.md); [matriz de validación](pre_g9b_maint_a_dxf_batch_validation_matrix.md); [prompt candidato](../../.github/prompts/tasks/pre-g9b-maint-a-dxf-batch-implementation.prompt.md) |
| Base | `5a14f806e29244fe68611d87353620731dac27b3` |
| Insumo autoral | encargo A del 2026-11-27 (§3, §7, §8.1, §8.3, §9, §13 A-2) y resolución focal de la puerta A del 2026-11-27 (§5 a §8, §14); citados literalmente en el contrato §1 |
| Evidencia | S0: `artifacts/agent/dxf-batch-s0-evidence/` (21 archivos, `SHA256SUMS.txt` `a1c3094edfa43b818c214d9130a70206be88169758fb7405a247048e104c7764`); S0-R2: `artifacts/agent/dxf-batch-s0-r2-evidence/` (30 archivos, `SHA256SUMS.txt` `58b005612d8f9239307cde666894c28f77abda38d1776d51f727792d9cc1b550`); ignoradas por Git en el worktree `GeoCeDG-wt-maint-dxf-batch-n0-s0`. Cifras de una estación y un JVM de pruebas de 512 MiB, sobre modelos de sonda |

**Por qué está bloqueado (contrato §12.9).** La regla de cancelación del autor se cumple con una
confirmación atómica breve sólo dentro de un presupuesto de tiempo: con la ruta exacta, `E_commit`
cuesta ≈ 0,9 s a 2 100 objetos, 5,5 s a 8 400 y 20,5 s a 21 000 (≈ 2 000 objetos ≈ 200 referencias
de 6 puntos caben en un segundo en esta estación). La ruta exacta (recarga de la construcción
completa del documento auxiliar) sólo está demostrada con **una** referencia; la importación por
fragmentos deja las curvas indefinidas. Por encima de ese tamaño ninguna ruta medida ofrece a la
vez cancelación hasta el final y ninguna fase larga no cancelable.

**Condiciones de parada presentes.** (1) Contradicción deliberada con el R-c aprobado (§0, §7, §13,
§16) para cumplir la decisión 3: requiere DB-2 y DB-17. (2) El estado bloqueado: requiere DB-25.

## 1. Decisión autoral registrada

| Id | Decisión | Texto y efecto |
|---|---|---|
| DB-10 | Cancelación durante el procesamiento | **DECIDIDA POR EL AUTOR (2026-11-27, resolución focal §5):** «No se acepta una interpretación que haga que el lote deje de ser cancelable durante una fase prolongada de creación de construcciones. […] Si el usuario cancela durante el procesamiento de la importación, se restaurará íntegramente el estado documental anterior a esa importación. La operación deberá seguir permitiendo cancelación mientras se presente al usuario como importación en curso, sin simular finalización ni desactivar prematuramente la cancelación.» Efecto: transacción compuesta en ocho pasos, preparación en documento auxiliar, corte de cancelación, frescura y punto de linealización explícitos (contrato §5, §12). **Nota histórica (superada):** la revisión 2 recomendaba un bloque de creación no cancelable (opción A), rechazado; su opción B sobrevive como D-b de DB-25 |

## 2. Decisión mínima para salir del estado bloqueado

| Id | Decisión | Alternativas (costes medidos en S0-R2, JVM de pruebas) | Recomendación (no adoptada) |
|---|---|---|---|
| DB-25 | **Arquitectura de la confirmación frente al tamaño del lote** | **D-a** presupuesto de confirmación `T_COMMIT_MAX` (por ejemplo 1 s en la estación de referencia) y techo de memoria, de los que se deriva `BATCH_OBJECTS_MAX` midiendo en la configuración del producto; lote mayor rechazado **antes de mutar**, con la oferta «solo referencias» o dividir el archivo. Coste: `E_commit` ≤ ≈ 0,9 s hasta ≈ 2 000 objetos; la decisión 5 queda íntegra para todo lote admitido; los archivos grandes no se convierten en un solo lote. **D-b** confirmación incremental en el documento vivo con registro de rollback completo (la línea base temporal; su coste depende del documento previo, no del lote) y Cancel entre tramos. Coste: 0,9–3 ms por entidad al principio, 33 ms (800) y 117 ms (1 600) al final, más 0,3–13,8 s de reacople de vistas tras el punto de linealización. Conflicto: desacoplar vistas **vacía** el lienzo; acoplarlas **muestra construcciones parciales**, contra «no publicar construcciones o referencias parciales»; aislamiento del EDT entre tramos no sondeado. **D-c** caracterización focal S0-R3 antes de adoptar: la ruta exacta a 50–2 000 referencias y en la configuración del producto, la acuñación de etiquetas e identidades a escala, la comprobación de frescura y el confinamiento de hilos de la preparación | **D-a**, condicionada a la evidencia focal de **D-c** para la ruta exacta en los tamaños que D-a admita; D-b no se recomienda (contradice §5.1 de la resolución o vacía el lienzo) |

## 3. Adopción normativa

| Id | Decisión | Opciones | Recomendación |
|---|---|---|---|
| DB-1 | Adoptar `cedg-dxf-batch-import/v1` | A: adoptar tras DB-25 y, con D-a, tras la evidencia de D-c; B: adoptar con cambios; C: no adoptar | **A** |
| DB-2 | Aplicar las enmiendas del anexo A (B-RC-1 nuevo R-c §7.3 delimitado a la transacción compuesta, B-RC-2 a B-RC-6, B-ADR44-1, B-IMP-1, B-IMP-2, B-AX-1, B-EXP-1) | A: en el incremento de adopción; B: al cerrar la implementación | **A** (hasta entonces no se editan, resolución §8) |
| DB-17 | Aceptar ADR 0046 | A: aceptar; B: rechazar | **A** |

## 4. Decisiones abiertas para autorizar la implementación

| Id | Decisión | Opciones | Recomendación |
|---|---|---|---|
| DB-12 | Valores de la política de recursos (con D-a) | `T_COMMIT_MAX` y techo de memoria fijados por el autor sobre mediciones en la configuración del producto; ningún valor se propone aquí (la cifra de 40 000 objetos no está respaldada: 42 000 fallaron) | fijar tras medir; ejemplo de partida de S0-R2: 1 s |
| DB-23 | Clases de documento con metadatos no sondeados (capas ocultas persistidas, unidades, 3D, hoja de cálculo, guiones globales, otras entradas `geocedg_*`) | si la implementación no demuestra la restauración completa para una clase: A rechazar el modo con construcciones en ella con causa tipada; B no ofrecer el lote | **A** (sólo si la demostración falla) |
| DB-4 | Alcance del Undo | A: sólo el modo con construcciones; «solo referencias» fuera de Undo; B: toda importación | **A** |
| DB-8 | Tolerancia en lote | A: `RELATIVE` por defecto (`f = 10^-5` editable, idéntica a AX-D6 con los auxiliares existentes) y `ABSOLUTE` opcional; B: sólo `RELATIVE`; C: `ε` común | **A** |
| DB-19 | Aproximación por defecto | A: desactivada; B: activada | **A** |
| DB-14 | Ocultar referencias que reciben construcción | A: opción desactivada por defecto; B: no ofrecerla | **A** |
| DB-13 | Punto de entrada | A: elección de modo en el flujo «Importar referencia DXF…», «solo referencias» preseleccionado; B: acción separada | **A** |
| DB-15 | Informe del lote | A: sólo en memoria; B: guardarlo | **A** (D-R1-5) |
| DB-16 | Madurez | A: sin indicador de novedad hasta el cierre autoral; B: `experimental` | **A** |
| DB-18 | Clase de verificación, congelada por declaración autoral (`verification-levels.md` §12.8) | A: `ORDINARY`, `INTEGRATED_PHASE`, `STATIC + PHASE PRE-G9B-MAINT-A-DXF-BATCH + INTEGRATION` con la cobertura nombrada (F3, CU7, distribución de controles, RC, EXP, DXF1, operación manual), `FINAL` no propuesto, `GUIDE_IMPACT = UPDATE`, SMK-1 a SMK-8; B: `BOUNDED_PHASE` | **A**; tocar clases Undo heredadas o compartidas, `MyXMLio` o el kernel exige `VERIFICATION_ESCALATION_REQUEST` |
| DB-20 | Autorización conjunta de la implementación | autorizar con el prompt candidato y una base exacta que contenga el contrato adoptado, ADR 0046, las enmiendas aplicadas y la evidencia S0, S0-R2 (y S0-R3 si D-c) | tras DB-1, DB-2, DB-17, DB-25 y DB-12 |

## 5. Decisiones deducidas (no se elevan)

| Id | Contenido | Deducida de |
|---|---|---|
| DB-3 | Undo único con compañero de delta por ids en una tabla lateral de `GeoCeDGUndoManager` | decisión 3 y R-c vigente (P06, U4); aceptación formal con DB-17 |
| DB-5 | Un lote sin construcciones sigue siendo un paso Undo | «toda la importación constituye un único paso Undo» |
| DB-6 | Redo rechazado atómicamente ante id duplicado o presupuesto | decisión 4 |
| DB-7 | Reinserción en los índices capturados | decisión 4 |
| DB-9 | Ningún cambio automático de grado | AX-D6 |
| DB-11 | Preflight del resultado preparado en el paso 5 | paso 5 «validación global» del modelo autoral |
| DB-21 | Cancel siempre global | decisión 5 |
| DB-22 | Rollback por la línea base temporal y el lector Undo nativo; aislamiento sólo como último recurso | resolución §7.1 (estado completo) y S0-R2 L1–L2 (el XML genérico no sirve) |
| DB-24 | Excepción inesperada = fallo global | invariante «Fallo global» |
| DB-26 | Frescura: `E_commit` aborta antes de mutar si el documento vivo, su almacén o su historial cambiaron desde la copia auxiliar; etiquetas e identidades acuñadas en el auxiliar y válidas sólo con esa comprobación | invariante «Fallo global» (integridad) y S0-R2 h2 (redefinición silenciosa sin comprobación) |
| DB-27 | Protocolo B1: barrera de generación, almacén síncrono como punto de linealización, línea base de cierre y `attach()` en rollback, bandera tras el cierre | resolución §6 (impedir publicación tardía) y comparación S0-R2 R2.2; demostrado sobre modelo de sonda, pruebas de producto BT-39 a BT-47 exigidas |

## 6. Demostrado y pendiente (S0-R2)

| Punto | Demostrado (modelo de sonda, tamaño) | Pendiente |
|---|---|---|
| R2-1 confirmación breve | ≈ 0,23 / 0,89 / 5,5 / 20,5 s a 525 / 2 100 / 8 400 / 21 000 objetos; almacén síncrono ≈ 1 ms | configuración del producto; tamaños > ≈ 2 000 objetos (DB-25) |
| R2-2 B1 | todos los casos de §6.1 idénticos tras terminar la tarea tardía; controles negativos resucitan | código de producto (BT-39 a BT-47) |
| R2-3 estado completo | distribución de controles y Locus V2 nativo por el lector Undo nativo | otros metadatos (BT-36, DB-23) |
| R2-4 recursos | hasta 21 000 objetos; 42 000 sin memoria | límites en la configuración del producto (DB-12) |
| R2-5 mecanismo | Protocolo de construcción ≈ 92 %; sin linealidad | — |
| R2-6 anfitrión e identidades | preparación auxiliar sin tocar el vivo (4 tamaños); hilo separado una vez sin fallo; ruta exacta con 1 referencia | ruta exacta a escala y seguridad de hilos (D-c, BT-35, BT-48) |
