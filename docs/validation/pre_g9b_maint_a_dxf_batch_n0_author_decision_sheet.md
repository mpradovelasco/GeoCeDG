# PRE-G9B-MAINT-A-DXF-BATCH-N0 — hoja de decisiones autorales (revisión 5)

| Campo | Valor |
|---|---|
| Estado | **CANDIDATA — CONTRATO `NORMATIVE CANDIDATE — BLOCKED ON EXPLICIT ARCHITECTURAL DECISION`.** `selfApproved=false`. Esta hoja no decide nada: registra la decisión autoral DB-10 del 2026-11-27, plantea la **decisión mínima DB-25** que desbloquea el contrato y enumera las demás decisiones abiertas. Las que se deducen de decisiones ya aprobadas se marcan **DEDUCIDA** y no se elevan al autor (resolución focal §15) |
| Documentos | contrato [`cedg-dxf-batch-import/v1`](../../geocedg/specs/import/dxf-batch-import.md) (revisión 5); [ADR 0046](../adr/0046-single-undo-step-for-dxf-batch-import.md) (propuesto); [informe S0 con su revisión R2](pre_g9b_maint_a_dxf_batch_s0_characterization_report.md); [matriz de validación](pre_g9b_maint_a_dxf_batch_validation_matrix.md); [prompt candidato](../../.github/prompts/tasks/pre-g9b-maint-a-dxf-batch-implementation.prompt.md) |
| Base | `5a14f806e29244fe68611d87353620731dac27b3` |
| Insumo autoral | encargo A del 2026-11-27 (§3, §7, §8.1, §8.3, §9, §13 A-2) y resolución focal de la puerta A del 2026-11-27 (§5 a §8, §14); citados literalmente en el contrato §1 |
| Evidencia | S0: `artifacts/agent/dxf-batch-s0-evidence/` (21 archivos, `SHA256SUMS.txt` `a1c3094edfa43b818c214d9130a70206be88169758fb7405a247048e104c7764`, más `SHA256SUMS-addendum.txt` `57f6290930470b3c1338cd0b9f4e0fee4597df8828cec67c3bb986114ce91df3` para el registro no listado `logs/cleanup-compile.log`); S0-R2: `artifacts/agent/dxf-batch-s0-r2-evidence/` (30 archivos, `SHA256SUMS.txt` `58b005612d8f9239307cde666894c28f77abda38d1776d51f727792d9cc1b550`); ignoradas por Git en el worktree `GeoCeDG-wt-maint-dxf-batch-n0-s0`. Cifras de una estación y un JVM de pruebas de 512 MiB, sobre modelos de sonda |
| Revisión 5 | tras la revisión focal independiente de `7bbc86615`: las cifras de confirmación a escala son cotas inferiores sobre curvas indefinidas; espera de quiescencia fuera del monitor; orden de empalme probado (S4); DB-6, la acuñación de identidades y el protocolo B1 vuelven a decisiones abiertas |

**Por qué está bloqueado (contrato §12.9).** La ruta exacta de confirmación (recarga de la
construcción completa del documento auxiliar) sólo está demostrada con **una** referencia y su
`E_commit` completo nunca se midió a escala. Las cifras de S0-R2 a escala (0,23 / 0,89 / 5,5 /
20,5 s para 525 / 2 100 / 8 400 / 21 000 objetos) recargan un estado con **curvas indefinidas**
(ruta por fragmentos) y omiten la línea base temporal, el resumen de frescura y el registro Undo
a tamaño de lote: son **cotas inferiores**, no el coste de la confirmación. Por tanto no se conoce
ningún tamaño de lote en el que una confirmación exacta y breve se cumpla.

**Condiciones de parada presentes.** (1) Contradicción deliberada con el R-c aprobado (§0, §7, §13,
§16) para cumplir la decisión 3: requiere DB-2 y DB-17. (2) El estado bloqueado: requiere DB-25.

## 1. Decisión autoral registrada

| Id | Decisión | Texto y efecto |
|---|---|---|
| DB-10 | Cancelación durante el procesamiento | **DECIDIDA POR EL AUTOR (2026-11-27, resolución focal §5):** «No se acepta una interpretación que haga que el lote deje de ser cancelable durante una fase prolongada de creación de construcciones. […] Si el usuario cancela durante el procesamiento de la importación, se restaurará íntegramente el estado documental anterior a esa importación. La operación deberá seguir permitiendo cancelación mientras se presente al usuario como importación en curso, sin simular finalización ni desactivar prematuramente la cancelación.» Efecto: transacción compuesta en ocho pasos, preparación en documento auxiliar, corte de cancelación, frescura y punto de linealización explícitos (contrato §5, §12). **Nota histórica (superada):** la revisión 2 recomendaba un bloque de creación no cancelable (opción A), rechazado; su opción B sobrevive como D-b de DB-25 |

## 2. Decisión mínima para salir del estado bloqueado

| Id | Decisión | Alternativas | Recomendación (no adoptada) |
|---|---|---|---|
| DB-25 | **Arquitectura de la confirmación frente al tamaño del lote, y quién acuña etiquetas e identidades espaciales** | **D-a** presupuesto `T_COMMIT_MAX` y techo de memoria, de los que se deriva `BATCH_OBJECTS_MAX` midiendo en la configuración del producto; lote mayor rechazado **antes de mutar** («solo referencias» o dividir el archivo). La decisión 5 queda íntegra para todo lote admitido, pero **su tamaño admisible es desconocido** (la confirmación exacta no se midió por encima de una referencia) y podría resultar demasiado pequeño. **D-b** confirmación incremental en el documento vivo con registro de rollback completo (la línea base temporal) y Cancel entre tramos: 0,9–3 ms por entidad al principio, 33 ms (800) y 117 ms (1 600) al final, más 0,3–13,8 s de reacople de vistas tras el punto de linealización; desacoplar vistas **vacía** el lienzo, acoplarlas **muestra construcciones parciales** (contra «no publicar parciales»); aislamiento del EDT entre tramos no sondeado. **D-c** caracterización focal S0-R3 antes de adoptar: el **`E_commit` completo de la ruta exacta** (resumen de frescura, línea base temporal, recarga con comprobaciones de exactitud, registro Undo en el orden de empalme S4, intercambio, refresco) a 50–2 000 referencias y en la configuración del producto; quién acuña etiquetas e identidades espaciales y si la acuñación en la copia auxiliar se sostiene a escala con la comprobación de frescura; el empalme del punto de linealización como unidad con fallos inyectados; el confinamiento de hilos de la preparación | **D-c primero**; después el autor elige entre D-a y D-b con sus mediciones. Sin D-c, D-a no puede recomendarse (su tamaño admisible es desconocido); D-b no se recomienda con la evidencia actual |

## 3. Adopción normativa

| Id | Decisión | Opciones | Recomendación |
|---|---|---|---|
| DB-1 | Adoptar `cedg-dxf-batch-import/v1` | A: adoptar tras DB-25 y la evidencia que DB-25 exija; B: adoptar con cambios; C: no adoptar | **A** |
| DB-2 | Aplicar las enmiendas del anexo A (B-RC-1 nuevo R-c §7.3 delimitado a la transacción compuesta, B-RC-2 a B-RC-6, B-ADR44-1, B-IMP-1, B-IMP-2, B-AX-1, B-EXP-1) | A: en el incremento de adopción; B: al cerrar la implementación | **A** (hasta entonces no se editan, resolución §8) |
| DB-17 | Aceptar ADR 0046, **incluido el protocolo B1** (espera de quiescencia fuera del monitor y recomprobación bajo él con rechazo, barrera de generación, comando del lote en el historial temporal y empalme como punto de linealización, línea base de cierre y `attach()` en rollback, bandera tras el cierre) | A: aceptar; B: rechazar | **A**. El protocolo se eligió por comparación (S0-R2 R2.2), no se deduce; está demostrado sobre un modelo de sonda en su forma S4 y en documento simple; exige BT-39 a BT-47 y BT-50 sobre el producto |

## 4. Decisiones abiertas para autorizar la implementación

| Id | Decisión | Opciones | Recomendación |
|---|---|---|---|
| DB-6 | Redo ante id duplicado o presupuesto superado (**excepción** a la decisión 4 «Redo debe restaurar coherentemente todos los elementos del lote») | A: Redo rechazado atómicamente con mensaje, nada cambia; B: Redo parcial; C: Redo que reinserta aunque supere el presupuesto | **A**: B rompe la coherencia de la decisión 4; C rompe el presupuesto de R-c §5.3. El autor debe aceptar que en esos casos Redo no se ejecute |
| DB-12 | Valores de la política de recursos (si D-a) | `T_COMMIT_MAX` y techo de memoria fijados sobre mediciones de la ruta exacta en la configuración del producto; ningún valor se propone (la cifra de 40 000 objetos no está respaldada: 42 000 fallaron por memoria) | fijar tras D-c |
| DB-23 | Clases de documento con metadatos no sondeados (capas ocultas persistidas, unidades, 3D, hoja de cálculo, guiones globales, otras entradas `geocedg_*`) | si la implementación no demuestra la restauración completa para una clase: A rechazar el modo con construcciones en ella; B no ofrecer el lote | **A** (sólo si la demostración falla) |
| DB-4 | Alcance del Undo | A: sólo el modo con construcciones; B: toda importación | **A** |
| DB-8 | Tolerancia en lote | A: `RELATIVE` por defecto (`f = 10^-5` editable, idéntica a AX-D6) y `ABSOLUTE` opcional; B: sólo `RELATIVE`; C: `ε` común | **A** |
| DB-19 | Aproximación por defecto | A: desactivada; B: activada | **A** |
| DB-14 | Ocultar referencias que reciben construcción | A: opción desactivada por defecto; B: no ofrecerla | **A** |
| DB-13 | Punto de entrada | A: elección de modo en el flujo «Importar referencia DXF…»; B: acción separada | **A** |
| DB-15 | Informe del lote | A: sólo en memoria; B: guardarlo | **A** (D-R1-5) |
| DB-16 | Madurez | A: sin indicador de novedad; B: `experimental` | **A** |
| DB-18 | Clase de verificación, congelada por declaración autoral (`verification-levels.md` §12.8) | A: `ORDINARY`, `INTEGRATED_PHASE`, `STATIC + PHASE PRE-G9B-MAINT-A-DXF-BATCH + INTEGRATION` con la cobertura nombrada (F3, CU7, distribución de controles, RC, EXP, DXF1, operación manual), `FINAL` no propuesto, `GUIDE_IMPACT = UPDATE`, SMK-1 a SMK-8; B: `BOUNDED_PHASE` | **A**; tocar clases Undo heredadas o compartidas, `MyXMLio` o el kernel exige `VERIFICATION_ESCALATION_REQUEST` |
| DB-20 | Autorización conjunta de la implementación | autorizar con el prompt candidato y una base exacta que contenga el contrato adoptado, ADR 0046, las enmiendas aplicadas y la evidencia S0, S0-R2 y la que DB-25 exija | tras DB-1, DB-2, DB-17, DB-25, DB-6 y DB-12 |

## 5. Decisiones deducidas (no se elevan)

| Id | Contenido | Deducida de |
|---|---|---|
| DB-3 | Undo único con compañero de delta por ids en una tabla lateral de `GeoCeDGUndoManager` | decisión 3 y R-c vigente (P06, U4); aceptación formal con DB-17 |
| DB-5 | Un lote sin construcciones sigue siendo un paso Undo | «toda la importación constituye un único paso Undo» |
| DB-7 | Reinserción en los índices capturados | decisión 4 |
| DB-9 | Ningún cambio automático de grado | AX-D6 |
| DB-11 | Preflight del resultado preparado en el paso 5 | paso 5 «validación global» del modelo autoral |
| DB-21 | Cancel siempre global | decisión 5 |
| DB-22 | Rollback por la línea base temporal y el lector Undo nativo; aislamiento sólo como último recurso | resolución §7.1 (estado completo) y S0-R2 L1–L2 (el XML genérico no sirve) |
| DB-24 | Excepción inesperada = fallo global | invariante «Fallo global» |
| DB-26 | Frescura: `E_commit` rechaza antes de mutar si el documento vivo, su almacén o su historial cambiaron desde la copia auxiliar, o si hay un almacén Undo pendiente; nunca se absorbe ni se invalida un almacén ajeno | invariante «Fallo global» (integridad) y S0-R2 h2; **no** incluye quién acuña las identidades, que es abierto en DB-25 |

## 6. Demostrado y pendiente

| Punto | Demostrado (modelo de sonda, tamaño) | Pendiente |
|---|---|---|
| Confirmación breve y exacta | ruta exacta sólo con 1 referencia; cifras a escala son cotas inferiores sobre curvas indefinidas | `E_commit` completo de la ruta exacta a escala y en la configuración del producto (D-c) |
| B1 | casos de §6.1 idénticos tras terminar la tarea tardía, en documento simple, protocolo en forma S4; controles negativos resucitan | código de producto (BT-39 a BT-47), empalme con fallos inyectados (BT-50), variante determinista con distribución de controles (BT-46) |
| Estado completo | distribución de controles y Locus V2 nativo por el lector Undo nativo (L2, sin control determinista del almacén tardío) | otros metadatos (BT-36, DB-23) |
| Recursos | preparación hasta 21 000 objetos; 42 000 sin memoria (la copia auxiliar duplica aproximadamente la memoria del documento) | límites en la configuración del producto (DB-12) |
| Mecanismo de coste | Protocolo de construcción ≈ 92 %; sin linealidad | — |
| Anfitrión e identidades | preparación auxiliar sin tocar el vivo (4 tamaños); hilo separado una vez sin fallo | acuñación a escala (DB-25/D-c); seguridad de hilos (BT-48) |
