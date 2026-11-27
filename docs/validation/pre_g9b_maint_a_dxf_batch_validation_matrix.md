# PRE-G9B-MAINT-A-DXF-BATCH — matriz de validación candidata

| Campo | Valor |
|---|---|
| Estado | **CANDIDATA — PENDIENTE DE REVISIÓN AUTORAL.** `selfApproved=false`. Plan de pruebas, no evidencia: `PRE-G9B-MAINT-A-DXF-BATCH-N0` no ejecuta ningún caso. La columna «S0» cita la sonda de la [caracterización S0](pre_g9b_maint_a_dxf_batch_s0_characterization_report.md) que ya observó el comportamiento con un prototipo de laboratorio (evidencia, no prueba de producto); «no sondeado» marca los casos que sólo la implementación puede demostrar. Evidencia S0 conservada (ignorada por Git) en `artifacts/agent/dxf-batch-s0-evidence/` del worktree `GeoCeDG-wt-maint-dxf-batch-n0-s0`: 21 archivos verificados contra `SHA256SUMS.txt` (SHA-256 `a1c3094edfa43b818c214d9130a70206be88169758fb7405a247048e104c7764`), 0 discrepancias; `Pnn` remite a `evidence/Pnn-*.txt` |
| Contrato cubierto | [`cedg-dxf-batch-import/v1`](../../geocedg/specs/import/dxf-batch-import.md) (candidato) y [ADR 0046](../adr/0046-single-undo-step-for-dxf-batch-import.md) (propuesto) |
| Incremento ejecutor | `PRE-G9B-MAINT-A-DXF-BATCH` (no autorizado) |
| Base | `5a14f806e29244fe68611d87353620731dac27b3` |
| Identificadores | `BT-n` (casos), `SMK-n` (smoke autoral). Los casos de §8.2 del encargo A se citan entre comillas en la columna «Caso». Las sondas S0 P02 a P08 y P12 se convierten en pruebas Desktop registradas (informe S0 §14), P04b' como regresión negativa de la ruta ingenua |

## 0. Reglas comunes

- Rigen las reglas §0 de la [matriz A-N2](pre_g9b_maint_a_n2_validation_matrix.md): comparación
  binary64 con `Double.doubleToRawLongBits` (cada caso dice si compara el signo del cero),
  referencias independientes de la implementación, determinismo y ninguna publicación tras un
  rechazo tipado.
- **Oráculo de restauración** (rechazo, cancelación, rollback): igualdad respecto de lo capturado
  al empezar el bloque de confirmación (contrato §12.2) del XML de Undo de la construcción, del
  inventario y los hashes de las entradas del archivo nativo (incluidos los bytes de
  `geocedg_references.xml`), del UUID del documento, de la **bandera** de guardado, del estado de
  sesión (archivo actual, capas, vista activa, modo, selección, paso), de la lista de comandos de
  Undo, del cursor y de los estados Redo, y de la instantánea del almacén (ids, orden, registros).
  Además, **sin resurrección**: un Undo y un Redo posteriores no reintroducen objetos ni huérfanos.
- Los casos Desktop esperan la quiescencia del gestor de Undo asíncrono antes de afirmar sobre la
  historia (latch de almacenamiento, `isQuiescent`).
- Las fallas se inyectan con ganchos de prueba de la orquestación y del servicio
  (`CreationHook` existente y uno equivalente del lote); nunca alterando el producto en producción.
- Niveles: **U** prueba unitaria sin interfaz; **D** prueba Desktop real (`AppGeoCeDG`,
  `GeoCeDGUndoManager`, diálogos sustituidos por puertos); **S** smoke del autor.

## 1. Casos

| Id | Invariante | Caso | Oráculo | Nivel | S0 | Evidencia esperada |
|---|---|---|---|---|---|---|
| BT-1 | conversión exacta, Undo único | «Todas las entidades convertibles»: referencias `POLYNOMIAL` y `RATIONAL_EQUAL_WEIGHTS` de `p = 1..7`, nudos múltiples, valores ADV y `-0.0` | cada entidad `CONVERTED`; datos iguales a `data` bajo `==` (bit a bit salvo signo del cero, reemplazo informado); bloque `EXACT_CONVERSION` con `referenceId` del lote; **un** comando Undo nuevo | U, D | P01 (ruta ingenua: N pasos), P02 | recuento de comandos antes/después; digests de bloques |
| BT-2 | clasificación, continuación | «Mezcla de convertibles y aproximables», aproximación activada, `q = 3`, `RELATIVE`, `f = 10^-5` | `CONVERTED`/`APPROXIMATED` según `DxfConversionOffer`; cada aproximación con `residualMax ≤ ε_r`, `errorEstimate ≤ ε_r`, `boundStatus="NOT_COMPUTED"`; un comando Undo | U, D | P02 | tabla por entidad con `ε_r`, rondas, puntos, medidas y grados |
| BT-3 | continuación tras fallo recuperable | «Fallo de tolerancia individual»: `ε_abs` bajo el suelo de una referencia; otra que agota `N_A` | esas entidades `KEPT_AFTER_FAILURE` con `TOLERANCE_BELOW_NUMERICAL_FLOOR` y `TOLERANCE_NOT_REACHED_POINT_LIMIT`; XML idéntico antes y después de cada fallo; el resto creado | U, D | P03 | causas tipadas; recuento de objetos |
| BT-4 | conservación como referencia | «Entidad admitida no aproximable» (oferta `NONE`, p. ej. 1 024 puntos) | `KEPT_NOT_CONVERTIBLE`; referencia en el almacén y exportable | U, D | P03 | estado del resolvedor `NO_CEDG_REPRESENTATION` |
| BT-5 | cancelación | «Cancelación antes de la primera construcción» (fase 1 o 3) | `CANCELLED`; nada que restaurar: oráculo de restauración trivialmente igual; ningún id publicado; sin comando Undo | U, D | P04a | comparación completa |
| BT-6 | rollback con objetos creados | «Cancelación después de varias construcciones creadas»: con la opción A de DB-10 el usuario no puede cancelar dentro del bloque de confirmación (estrechamiento explícito de la decisión 5), así que el caso se ejerce con un **fallo global inyectado tras k creaciones**; en documento sin y **con distribución de controles y estados nativos Locus V2** | `ROLLED_BACK`; objetos de las k creaciones eliminados (retirada inversa; reproceso XML sólo si queda diferencia y nunca con distribución de controles); oráculo de restauración, UUID, sesión (selección, modo, vistas) y bandera incluidos; sin resurrección; si la restauración no es exacta con distribución de controles o estados nativos, el modo con construcciones se rechaza en esos documentos (DB-23) | D | P04b; P04b' (negativa); documentos con distribución de controles o Locus V2 **no sondeados** | comparación completa; instancias preexistentes conservadas cuando no hubo reproceso |
| BT-6b | cancelación tras varias creadas (sólo opción B de DB-10) | «Cancelación después de varias construcciones creadas», literal: Cancel del usuario tras k creaciones con cesión del EDT | `CANCELLED` con el rollback de §12.5; oráculo de restauración; ningún código ajeno mutó ni serializó el documento durante las cesiones (BT-32) | D | **no sondeado** (S0-P7) | comparación completa; registro de eventos |
| BT-7 | cancelación con resultados preparados | «… o preparadas», literal en ambas opciones: Cancel al final de la fase 3 con todos los ajustes calculados = **descarte**, sin rollback porque nada se mutó | `CANCELLED`; resultados puros descartados; oráculo de restauración trivialmente igual | U, D | P04 | comparación completa |
| BT-8 | cancelación durante un ajuste | «Cancelación durante un ajuste prolongado» | el método corta en ≤ una evaluación (`CANCELLED` antes que `WORK_LIMIT_EXHAUSTED`); lote `CANCELLED`; nada creado | U, D | P04c | traza de cancelación; latencia |
| BT-9 | fallo global de confirmación | «Fallo de confirmación»: (a) el cuerpo asíncrono del almacén Undo lanza (gestor `degraded`); (b) la lista gana 0 o 2 comandos; (c) el XML del comando no es el esperado; (d) quiescencia no alcanzada en la espera acotada | `ROLLED_BACK` con `BATCH_CONFIRMATION_FAILED`; almacén pendiente neutralizado antes del rollback (contrato §12.5 paso 0); almacén de referencias nunca publicado; oráculo de restauración | D | P05a (rollback); inyección (a) y (d) **no sondeadas** | inyección registrada; comparación completa |
| BT-10 | atomicidad individual de persistencia | «Fallo de serialización» por entidad: autocomprobación forzada `PERSISTENCE_NOT_EXACT` en la entidad i | i `KEPT_AFTER_FAILURE`; sin rastro en el XML; las demás creadas; un comando Undo | U, D | P03 | XML sin objetos de i |
| BT-11 | fallo global de persistencia | «Fallo de serialización» del documento: el preflight completo con el almacén candidato falla (inyección) | `ROLLED_BACK` con `BATCH_PERSISTENCE_FAILED`; oráculo de restauración | D | P11 (coste) | comparación completa; tiempo del preflight |
| BT-12 | Undo único | «Undo/Redo»: un Undo tras `COMMITTED` | en un solo paso desaparecen construcciones y referencias del lote; preexistentes intactas; almacén igual al previo | D | P02 | XML y almacén antes del lote = tras Undo |
| BT-13 | Redo coherente | Redo tras BT-12, dos ciclos | XML idéntico al confirmado (etiquetas, identidades, bloques, `definitionDigest`); mismos ids de referencia en los índices capturados; ninguna identidad nueva | D | P02 | igualdad de XML e ids |
| BT-14 | Redo rechazado atómicamente | tras Undo: (a) presupuesto rellenado con otra importación; (b) id retenido inyectado en el almacén | Redo rechazado con `STORE_BUDGET_EXCEEDED` o `BATCH_REDO_ID_CONFLICT` antes de cargar; nada cambia, cursor incluido | D | P05d, P07 | historia y cursor iguales antes/después |
| BT-15 | captura en el Undo | entre el lote y su Undo: renombrar, ocultar, cambiar preferencia, quitar una referencia del lote, quitar y renombrar preexistentes (fuera de Undo) | Undo quita las del lote presentes; Redo las reinserta con sus cambios; la quitada no resucita; las preexistentes conservan sus ediciones | D | P06 | registros retenidos y reinsertados |
| BT-16 | persistencia | «Save/reopen antes y después de Undo»; Save As | tras el lote: referencias y construcciones, bloques aplicables, huérfanos 0, ids iguales; tras Undo: ninguna de las dos | D | P06 | hashes de entradas; XML canónico |
| BT-17 | identidad | «Referencias preexistentes», incluida una con los mismos datos | ids nuevos distintos; aviso `SAME_DATA_AS_REFERENCE`; previas intactas tras lote, Undo y Redo | U, D | P06, P07 | conjuntos de ids |
| BT-18 | identidad | «Construcciones preexistentes» con `P_1`, `K_1`, `b_1` ocupadas y objetos dependientes | etiquetas nuevas sin colisión; objetos previos intactos tras lote, Undo, Redo y rollback | D | P06, P07 | XML de objetos previos |
| BT-19 | identidad sin inferencia | «Colisiones de identidad y remapeo»: dos lotes del mismo archivo; acuñación con colisión forzada contra un id vivo y contra un id retenido para Redo | ids distintos entre lotes; redibujo en ambas colisiones; ninguna asociación por datos, coordenadas, handle o capa; Redo nunca reacuña | U, D | P07 | ids y bloques |
| BT-20 | estado guardado | «Cambios de estado de documento guardado»: documento guardado vacío y no vacío, documento modificado; cancelar, rechazo, rollback, confirmar, Undo, Redo | cancelar/rechazo/rollback: bandera igual a la capturada, también tras esperar almacenes tardíos; confirmar, Undo y Redo: modificado | D | P04a, P08 | bandera `isSaved` y campo |
| BT-21 | presupuesto | «Presupuesto R-c superado» por el conjunto admitido; cadena de más de 1 024 bytes | `REFUSED` con `STORE_BUDGET_EXCEEDED` (valores requeridos) o `STRING_TOO_LONG`; nada admitido, sin prefijo | U, D | P05b, P05c | mensaje |
| BT-22 | modo solo referencias | `REFERENCES_ONLY` | idéntico a la importación vigente: sin comando Undo; Undo posterior no toca el almacén | D | P01 | igualdad con la ruta vigente (RC-9) |
| BT-23 | aproximación opcional | modo con construcciones, aproximación desactivada | `APPROXIMATE` → `KEPT_APPROXIMATION_DISABLED` | U | — | tabla por entidad |
| BT-24 | tolerancia por referencia | `RELATIVE` con `f = 10^-5` y editado; `ABSOLUTE` válido y bajo el suelo; `D_r` sin propuesta finita | `ε_r` bit a bit igual a la propuesta AX-D6 con `f = 10^-5`; `floorDecides`; fallos por entidad tipados; `tolerance` del bloque = `ε_r` | U | — | valores binary64 |
| BT-25 | clasificación de entrada | paper space, `BLOCKS`/`INSERT`, predicados rechazados, tipos no `SPLINE`; archivo sin ningún registro admitido en modo con construcciones | `NOT_IMPORTED` con causa; otros tipos contados; sin registros admitidos: `REFUSED` con `NO_ADMITTED_REFERENCES`, sin paso Undo | U, D | S0 §5 | informe agregado |
| BT-26 | atomicidad individual de creación | `CONSTRUCTION_REJECTED` inyectado en la entidad i tras crear sus objetos | objetos de i quitados antes de i+1; lote continúa; un comando Undo sin rastro de i | U, D | P03 | XML; recuento |
| BT-27 | fallo global de integridad | la reversión de una entidad deja rastro, o su restauración XML falla (inyección); una `RuntimeException` inesperada dentro de la creación de una entidad | `ROLLED_BACK` con `BATCH_INTEGRITY_FAILED` (nunca sólo registrado) o `BATCH_INTERNAL_ERROR` (nunca `CONSTRUCTION_REJECTED` por entidad, DB-24); oráculo de restauración | D | — (riesgo R4) | comparación completa |
| BT-28 | límite de objetos | construcciones planificadas (Σ `c + 4`) sobre `BATCH_OBJECTS_MAX` (valor reducido de prueba) | `REFUSED` con `BATCH_OBJECT_LIMIT_EXCEEDED`, recuentos y oferta «solo referencias»; nada creado | U, D | §10 | mensaje |
| BT-29 | determinismo | dos lotes iguales en documentos vacíos | datos, bloques (salvo `referenceId`) y resultados por entidad idénticos byte a byte | U | — | comparación |
| BT-30 | separación semántica | tras lote, Undo y Redo | ninguna referencia es `GeoElement`, nodo del DAG ni dependencia; el XML de construcción no contiene referencias; estados del resolvedor de exportación correctos | U, D | todas (`orphans=0`) | inspección y resolvedor (RX-7) |
| BT-31 | informe | lote mixto con todos los resultados | informe completo; `ESTIMATED` nunca «certificado»; EN/ES; sólo en memoria; una línea en el informe de sesión | D | — | textos; ausencia en el archivo |
| BT-32 | eventos | bloque de confirmación con guiones de actualización, oyentes y temporizadores activos | ningún código ajeno muta ni serializa el documento durante el bloque; supresiones (Protocolo, oyentes, guiones) restauradas en **toda** salida, éxito o fallo | D | C4, C5 (hechos); riesgo R7 | registro de eventos |
| BT-33 | recuperación de último recurso | la reversión global falla (inyección) | instantánea nativa o aislamiento según DB-22; nunca documento parcial silencioso | D | **no sondeado** (S0-P11) | traza de recuperación |
| BT-34 | no regresión | operación manual, pasos Undo ordinarios, gestor de referencias, Classic | sin cambios; un paso ordinario nunca toca el almacén; Classic no ofrece el lote; suites RC, EXP, DXF1, F3 y CU7 en verde | U, D | P01 | suites existentes |
| BT-35 | escala y vistas | 100, 400, 1 000 y 10 000 referencias pequeñas y el `BATCH_OBJECTS_MAX` propuesto, con la notificación del Protocolo suprimida | tiempo lineal; filas del Protocolo coherentes tras confirmar, Undo y Redo; tiempo, heap máximo y tamaño del estado Undo registrados | D | P09, P10, P12 (hasta 400); 1 000 y 10 000 **no sondeados** | tabla de medidas con JVM, heap y estación |
| BT-36 | compañero y documentos especiales | documento **con distribución de controles** y documento **con estados nativos Locus V2**: lote, Undo, Redo, rollback global, poda; el estado Undo del lote es entonces un `ControlLayoutFileState` o un `NativeFileAppState` | el compañero (tabla lateral por `UndoCommand`) funciona con cualquier clase de estado; Undo/Redo de cada estado correcto; rollback exacto sin la ruta XML; si no es exacto, el modo con construcciones se rechaza en esos documentos (DB-23) o parada | D | — (riesgos R6; fixtures S0 sin estos documentos) | historia, XML y almacén |
| BT-37 | liberación del compañero | poda de Redo por acción nueva tras Undo; capacidad 100 superada; línea base (abrir, nuevo) | el compañero se libera con su estado; sus ids dejan de estar reservados; ninguna retención (fuga) | D | P02 (fuga del prototipo) | referencias débiles o recuento de compañeros vivos |
| BT-38 | lote sin construcciones | modo con construcciones donde ninguna se crea (todas `NONE` o fallidas) | un comando Undo que sólo retira las referencias del lote (DB-5) | D | U3 | historia y almacén |
| BT-39 | almacén tardío tras rollback | «Fallo de confirmación» con el almacén Undo de confirmación **retrasado** (cuerpo asíncrono bloqueado, p. ej. reteniendo el monitor del gestor) más allá de la espera acotada, liberado después del rollback; partir de documento guardado y de documento modificado | el almacén liberado se descarta a sí mismo (generación avanzada por la neutralización); ningún comando nuevo, ningún `notifyUnsaved()`; bandera de guardado igual a la capturada; un Undo y un Redo posteriores no reintroducen construcciones ni huérfanos | D | patrón P04b'; **no sondeado** | historia, cursor, bandera y XML tras liberar el almacén |

## 2. Smoke autoral (futuro, con los DXF del autor)

| Id | Ruta | Resultado esperado |
|---|---|---|
| SMK-1 | importar en modo solo referencias | referencias visibles; Undo no las elimina |
| SMK-2 | lote con conversión (archivo con splines polinómicas) | construcciones convertidas; informe; un único Undo elimina referencias y construcciones |
| SMK-3 | lote con aproximación activada, `q = 3`, tolerancia propuesta | construcciones aproximadas con «≤ ε estimado»; referencias no aproximables conservadas |
| SMK-4 | Redo tras SMK-3 | todo restaurado con los mismos nombres y referencias |
| SMK-5 | guardar y reabrir tras el lote y tras Undo | estados conservados sin el DXF |
| SMK-6 | cancelar durante un ajuste largo | documento previo intacto, estado guardado incluido; la confirmación se anuncia como no cancelable |
| SMK-7 | exportar DXF de referencias tras el lote | las referencias representadas se excluyen por defecto (`cedg-reference-export/v1` §7.1) |
| SMK-8 | idioma español e inglés | diálogo, progreso e informe localizados |
