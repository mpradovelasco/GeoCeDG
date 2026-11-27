# PRE-G9B-MAINT-A-DXF-BATCH-N0 — hoja de decisiones autorales

| Campo | Valor |
|---|---|
| Estado | **CANDIDATA — PENDIENTE DE DECISIÓN AUTORAL.** `selfApproved=false`. Esta hoja no decide nada: enumera las decisiones que el autor debe tomar para adoptar el contrato y autorizar conjuntamente la implementación, cada una con opciones, recomendación y evidencia S0 |
| Documentos | contrato [`cedg-dxf-batch-import/v1`](../../geocedg/specs/import/dxf-batch-import.md) (candidato); [ADR 0046](../adr/0046-single-undo-step-for-dxf-batch-import.md) (propuesto); [informe S0](pre_g9b_maint_a_dxf_batch_s0_characterization_report.md); [matriz de validación](pre_g9b_maint_a_dxf_batch_validation_matrix.md); [prompt candidato](../../.github/prompts/tasks/pre-g9b-maint-a-dxf-batch-implementation.prompt.md) |
| Base | `5a14f806e29244fe68611d87353620731dac27b3` |
| Insumo autoral | encargo A del 2026-11-27, §3 (cinco decisiones), §7, §8.1, §8.3, §9, §13 (A-2); citados literalmente en el contrato §1 |
| Evidencia S0 | `artifacts/agent/dxf-batch-s0-evidence/` (ignorada por Git) del worktree `GeoCeDG-wt-maint-dxf-batch-n0-s0`, 21 archivos verificados, `SHA256SUMS.txt` SHA-256 `a1c3094edfa43b818c214d9130a70206be88169758fb7405a247048e104c7764` |
| Revisión | ajustada tras la revisión independiente del candidato `3529ce965` (almacén tardío, forma del compañero, límite de distribución de controles, estrechamiento de la decisión 5, clase de verificación) |

**Condición de parada presente.** El contrato contradice a propósito el R-c aprobado (§0, §7, §13,
§16) para cumplir la decisión autoral 3; no puede implementarse sin las decisiones DB-2 y DB-17. S0
la registra como «presente, documentada, no bloquea N0/S0» (informe S0 §12).

Una respuesta del tipo «apruebo las recomendaciones DB-1 a DB-24, con `BATCH_OBJECTS_MAX`
provisional = X» bastaría para adoptar el diseño y autorizar la implementación sin otro ciclo de
diseño, siempre que nombre la base exacta (DB-20).

## 1. Adopción normativa

| Id | Decisión | Opciones | Recomendación | Evidencia S0 |
|---|---|---|---|---|
| DB-1 | Adoptar `cedg-dxf-batch-import/v1` como contrato normativo | A: adoptar tal cual; B: adoptar con cambios indicados; C: no adoptar | **A** | los ocho invariantes se cumplen con el prototipo de la opción A (P02–P08); ningún supuesto con condición de parada fue refutado (§11) |
| DB-2 | Aplicar las enmiendas del anexo A: B-RC-1 (nuevo R-c §7.3, texto de S0 reconciliado), B-RC-2 a B-RC-6, B-ADR44-1, B-IMP-1, B-IMP-2, B-AX-1, B-EXP-1 | A: aplicarlas en el incremento de adopción, con punteros de estado en los contratos afectados; B: aplicarlas al cerrar la implementación | **A**: sin ellas el contrato contradice R-c y ADR 0044 desde su adopción | conflicto directo R-c ↔ decisión 3 (informe S0 §8) |
| DB-17 | Aceptar ADR 0046 | A: aceptar; B: rechazar (DB-3 queda sin base) | **A** | punto mínimo en `GeoCeDGUndoManager`, sin cambio del kernel ni de `UndoManager`/`UndoManagerD` (§9) |

## 2. Modelo de Undo y transacción

| Id | Decisión | Opciones | Recomendación | Evidencia S0 |
|---|---|---|---|---|
| DB-3 | Modelo del Undo único | A: compañero inmutable de delta por ids, en una tabla lateral de `GeoCeDGUndoManager` asociada al comando Undo del lote; B: instantánea completa del almacén en cada estado; C: instantánea antes/después en el estado del lote; D: Undo sólo de construcciones; E: confirmaciones por entidad encadenadas | **A** | P02 (A cumple); P06 (B/C pierden un renombrado fuera de Undo); P02 «sin delta» (D deja referencias); §6.B y U4 (E falla desde 100 entidades) |
| DB-4 | Alcance del Undo | A: sólo el modo «referencias y construcciones»; «solo referencias» sigue fuera de Undo; B: toda importación es un paso Undo | **A** | S0 §8 (iii) deja la elección al autor; A limita la enmienda de R-c |
| DB-5 | Lote con construcciones que no crea ninguna | A: un paso Undo que sólo retira sus referencias; B: degradar a importación sin Undo | **A** | U3: el gestor almacena el punto aunque nada cambie en la construcción |
| DB-6 | Redo con id duplicado o presupuesto superado | A: rechazo atómico con mensaje antes de cargar; B: Redo parcial | **A** (B rompe la decisión 4) | P05d, P07: rechazo con cursor intacto |
| DB-7 | Posición de las referencias reinsertadas | A: índices capturados, acotados, en orden ascendente; B: al final | **A** | P02: almacén igual al confirmado tras Redo |
| DB-10 | Cancelación una vez empezada la creación. **A estrecha la decisión autoral 5** («si el usuario cancela durante el procesamiento, se ejecuta rollback completo»): el usuario sólo cancela la lectura y la preparación; el bloque que crea las construcciones se trata como «confirmación» y no se cancela | A: **bloque de confirmación único no cancelable**; Cancel sólo en lectura y preparación (descarte sin rollback); coste: un bloque no cancelable de decenas de segundos (≈ 30–50 s con el límite sugerido en DB-12; ≈ 1,5–2 min para 10 000 referencias pequeñas, extrapolado), sin repintado; B: **decisión 5 literal**: creación por entidades con cesión del EDT y Cancel entre ellas, seguida del rollback completo (§12.5, exacto en P03/P04b); coste: demostrar antes del código que ningún otro código muta o serializa el documento mientras el EDT está libre (BT-32, BT-6b), más complejidad de supresiones mantenidas entre cesiones | **A**, pero sólo si el autor **acepta expresamente el estrechamiento** de la decisión 5; si no, **B** con la prueba BT-32 como condición de entrada de la implementación | S0-P7 no medido; temporizadores, guiones y animación podrían actuar en un EDT libre; P04b' muestra el riesgo de estados intermedios; con A el caso literal «cancelación después de varias construcciones **preparadas**» es un descarte (BT-7) y el de «**creadas**» sólo se ejerce por fallo inyectado (BT-6) |
| DB-21 | Semántica de Cancel durante un ajuste | A: Cancel del lote siempre global (descarta todo); B: añadir «omitir esta entidad» | **A** (v1 mínima) | P04c: latencia ≤ una evaluación; S0 §5 deja la elección a N0 |
| DB-11 | Preflight del documento completo antes de confirmar | A: sí, con el almacén candidato, sin teselación; B: sólo autocomprobación por entidad y comprobaciones de integridad | **A**, con medición a presupuesto completo exigida a la implementación | P11: 1,2–4,2 s hasta 10 000 referencias pequeñas y 400 construcciones; presupuesto completo no medido |
| DB-23 | Documentos con distribución de controles o estados nativos Locus V2 | A: el modo con construcciones se ofrece en ellos sólo si la implementación demuestra rollback exacto sin la ruta XML (BT-6, BT-36); si no, se rechaza en esos documentos con causa tipada y queda «solo referencias»; B: ofrecerlo siempre; C: excluirlos de entrada | **A** | `processXMLString` rechaza XML con distribución de controles (`MyXMLio.java:218-219`, `436-440`); fixtures S0 sin estos documentos |
| DB-24 | Excepción inesperada dentro de la creación de una entidad | A: fallo global `BATCH_INTERNAL_ERROR` con rollback completo; sólo las causas tipadas de §11.1 son por entidad; B: conservar el comportamiento manual (captura general → `CONSTRUCTION_REJECTED` por entidad) | **A**: un defecto no previsto no debe confirmarse como resultado recuperable de un lote | `DxfReferenceConversionService.create`, `catch (RuntimeException)` final → `CONSTRUCTION_REJECTED` |
| DB-22 | Último recurso si la reversión global falla | A: aislamiento de Insertar archivo (guardar copia, reabrir, cerrar) sin instantánea por lote; B: capturar una instantánea nativa verificada en cada lote y recargarla | **A**: B cuesta 1,2–4,2 s y hasta 117 MiB por lote junto al margen estrecho de C-4; la reversión principal ya es exacta en las sondas | §6.C; P11; ruta no sondeada (S0-P11) |

## 3. Parámetros y opciones del diálogo

| Id | Decisión | Opciones | Recomendación | Evidencia S0 |
|---|---|---|---|---|
| DB-8 | Tolerancia en lote | A: `RELATIVE` por defecto (`ε_r = max(f · D_r, 2 · ε_floor,r)`, `f = 10^-5` editable, idéntica a la propuesta AX-D6) y `ABSOLUTE` opcional; B: sólo `RELATIVE`; C: un `ε` absoluto común | **A** | P03: `TOLERANCE_BELOW_NUMERICAL_FLOOR` es fallo por entidad recuperable |
| DB-9 | Cambio automático de grado | A: no; B: probar grados menores | **A** (nada se aplica en silencio) | — |
| DB-19 | Aproximación por defecto | A: desactivada; B: activada | **A** | — |
| DB-14 | Ocultar referencias que reciben construcción | A: opción, desactivada por defecto; B: no ofrecerla | **A** | P06: la visibilidad se conserva en Undo/Redo |
| DB-12 | Límite de objetos por lote | A: `BATCH_OBJECTS_MAX` sobre Σ `(c + 4)`, rechazo completo sin prefijo, valor provisional del autor confirmado por la medición de la implementación a 1 000 y 10 000 referencias antes del cierre; sin límite de trabajo total; B: sin límite; C: además límite de trabajo | **A**, con el recuento **Σ (c + 4)** (medido: `geosPerRef = 10` para `c = 6`, P09; se retira Σ (c + 2)); valor provisional sugerido para la discusión: **del orden de 40 000 objetos** (≈ 4 000 referencias de 6 puntos, ≈ 30–50 s de bloque por extrapolación lineal), a confirmar o revisar con la medición | §10: a presupuesto R-c ≈ 300 000 objetos y ≈ 170 MB de XML por estado (extrapolado); medido sólo hasta 4 000 objetos (P12: 4,7 s de creación + 1,4 s de refresco para 400 referencias con el interruptor del Protocolo) |

## 4. Interfaz, informe y madurez

| Id | Decisión | Opciones | Recomendación | Evidencia S0 |
|---|---|---|---|---|
| DB-13 | Punto de entrada | A: el flujo «Importar referencia DXF…» añade la elección de modo, con «solo referencias» preseleccionado; B: una acción de menú separada | **A** | S0-P12: misma regla de acceso que la operación manual |
| DB-15 | Informe del lote | A: sólo en memoria, último lote, con Detalles; una línea en el informe de sesión; B: guardarlo en el documento | **A** (D-R1-5) | — |
| DB-16 | Madurez | A: sin indicador de novedad, sólo en su rama hasta el cierre autoral; B: `experimental` tras indicador | **A** | — |

## 5. Implementación

| Id | Decisión | Opciones | Recomendación | Evidencia S0 |
|---|---|---|---|---|
| DB-18 | Clase de verificación, fase y smokes, **congelada por declaración autoral antes de implementar** (`verification-levels.md` §12.8) | A: `ORDINARY`, `VERIFICATION_CLASS = INTEGRATED_PHASE`, `STATIC + PHASE PRE-G9B-MAINT-A-DXF-BATCH + INTEGRATION` con la cobertura de integración concreta nombrada (el gestor `GeoCeDGUndoManager` sirve a todo documento GeoCeDG: suites F3, CU7 y de distribución de controles, RC, EXP, DXF1 y la operación manual), `FINAL` no propuesto, `GUIDE_IMPACT = UPDATE`, smoke SMK-1 a SMK-8; B: `BOUNDED_PHASE` sin INTEGRATION | **A**. Cualquier necesidad de tocar clases Undo heredadas o compartidas, `MyXMLio` o el kernel es condición de parada y exige un `VERIFICATION_ESCALATION_REQUEST` y decisión autoral antes del código; nunca una escalada silenciosa | riesgos R2–R7: pruebas exigidas BT-6, BT-9, BT-27, BT-33, BT-35 a BT-37, BT-39 |
| DB-20 | Autorización conjunta de la implementación | A: autorizar `PRE-G9B-MAINT-A-DXF-BATCH` con el prompt candidato, nombrando la base exacta (commit y árbol) que contenga el contrato adoptado, ADR 0046 aceptado, las enmiendas aplicadas, este informe S0 y lo que el roadmap fije de INTEROP-UX-R1; B: autorizar más tarde | decisión autoral; el prompt exige base exacta y adopción previa (DB-1, DB-2, DB-17) | — |

## 6. Respuestas S0 a los puntos del diseño

| Punto | Respuesta S0 (informe §11) | Decisiones afectadas |
|---|---|---|
| S0-P1 confirmación única | sí (barrera, un almacén, espera, un comando nuevo); inyección del fallo asíncrono **no sondeada**; revisión N0: un almacén que no llega a tiempo sigue pendiente y se neutraliza antes del rollback (BT-39) | DB-1, DB-3, DB-18 |
| S0-P2 compañero sin upstream | sí por código; fuga si no se libera con su estado; revisión N0: tabla lateral por `UndoCommand` porque `ControlLayoutFileState` es privado; impacto upstream «ninguno previsto» | DB-3, DB-17 |
| S0-P3 cruce y Redo rechazable | sí | DB-3, DB-6 |
| S0-P4 reversión exacta | sí: retirada inversa (conserva instancias) y reproceso XML (recrea instancias); selección y modo no medidos; sin fixtures con distribución de controles ni estados nativos Locus V2 | DB-1, DB-22, DB-23 |
| S0-P5 creación sin almacenes implícitos | sí | DB-1 |
| S0-P6 estado guardado | sí capturando la bandera | DB-1 |
| S0-P7 ceder el EDT | no medido; recomienda una sola pasada | DB-10 |
| S0-P8 preflight | sí hasta 10 000 referencias pequeñas; presupuesto completo no medido | DB-11 |
| S0-P9 escala | cuadrática sin supresión del Protocolo, lineal con ella; 1 000 y 10 000 no medidos | DB-12 |
| S0-P10 intercambios del almacén | sí | DB-3 |
| S0-P11 último recurso | factible por código; no sondeado | DB-22 |
| S0-P12 regla de acceso | `RuntimeFeatureService.mayCreateLocusV2` | DB-13 |
