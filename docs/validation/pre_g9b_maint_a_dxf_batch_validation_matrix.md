# PRE-G9B-MAINT-A-DXF-BATCH — matriz de validación candidata (revisión 3)

| Campo | Valor |
|---|---|
| Estado | **CANDIDATA — PENDIENTE DE REVISIÓN AUTORAL; CONTRATO BLOQUEADO EN DB-25.** `selfApproved=false`. Plan de pruebas, no evidencia: `PRE-G9B-MAINT-A-DXF-BATCH-N0` no ejecuta ningún caso. La columna «S0» cita la sonda de la [caracterización S0](pre_g9b_maint_a_dxf_batch_s0_characterization_report.md) (revisiones 1 y R2) que observó el comportamiento con un **modelo de sonda** (evidencia, no prueba de producto); «no sondeado» marca lo que sólo la implementación puede demostrar. Evidencia conservada (ignorada por Git) en el worktree `GeoCeDG-wt-maint-dxf-batch-n0-s0`: S0 en `artifacts/agent/dxf-batch-s0-evidence/` (21 archivos, `SHA256SUMS.txt` `a1c3094edfa43b818c214d9130a70206be88169758fb7405a247048e104c7764`, más `SHA256SUMS-addendum.txt` `57f6290930470b3c1338cd0b9f4e0fee4597df8828cec67c3bb986114ce91df3` para el registro no listado `logs/cleanup-compile.log`; `Pnn` remite a `evidence/Pnn-*.txt`); S0-R2 en `artifacts/agent/dxf-batch-s0-r2-evidence/` (30 archivos, `SHA256SUMS.txt` `58b005612d8f9239307cde666894c28f77abda38d1776d51f727792d9cc1b550`; `R2-…`, S2a…, L1…, h1… remiten a `evidence/R2-*.txt`) |
| Revisiones 3 y 4 | resolución focal del autor (2026-11-27): transacción compuesta en ocho pasos, preparación en un documento auxiliar, confirmación por recarga de la construcción auxiliar con corte de cancelación, frescura y punto de linealización (contrato §5, §12); protocolo B1 (§12.7) y casos discriminantes de la resolución §6.1 (BT-39 a BT-47); restauración del estado completo por el lector Undo nativo (§12.8); BT-48 y BT-49 añadidos con S0-R2; revisión 5 tras la revisión independiente de `7bbc86615`: BT-41 (rechazo, nunca absorción), BT-46 (variante determinista con distribución de controles), BT-50 (empalme del punto de linealización con fallos inyectados), BT-35 (cifras a escala sólo como cotas inferiores) |
| Contrato cubierto | [`cedg-dxf-batch-import/v1`](../../geocedg/specs/import/dxf-batch-import.md) (candidato) y [ADR 0046](../adr/0046-single-undo-step-for-dxf-batch-import.md) (propuesto) |
| Incremento ejecutor | `PRE-G9B-MAINT-A-DXF-BATCH` (no autorizado) |
| Base | `5a14f806e29244fe68611d87353620731dac27b3` |
| Identificadores | `BT-n` (casos), `SMK-n` (smoke autoral). Los casos de §8.2 del encargo A y de §6.1 de la resolución focal se citan entre comillas |

## 0. Reglas comunes

- Rigen las reglas §0 de la [matriz A-N2](pre_g9b_maint_a_n2_validation_matrix.md): comparación
  binary64 con `Double.doubleToRawLongBits`, referencias independientes de la implementación,
  determinismo y ninguna publicación tras un rechazo tipado.
- **Oráculo del estado completo** (cancelación, rechazo, rollback): igualdad con el estado previo
  al lote (cancelación y rechazo) o con lo capturado al empezar `E_commit` (rollback, contrato
  §12.8) de: XML de Undo de la construcción; distribución de controles y demás metadatos del
  documento; inventario y hashes de las entradas del archivo nativo (incluidos los bytes de
  `geocedg_references.xml`); UUID y archivo actual; **bandera** de guardado y presentación
  relevante para guardar; estado de sesión (capas, vista activa, modo, selección, paso, bloqueo de
  guiones); lista de comandos de Undo (objetos), cursor y estados Redo; instantánea del almacén.
- **Observación tardía obligatoria** (resolución §6.1): todo oráculo de cancelación o rollback se
  evalúa **después** de que todas las tareas pendientes hayan terminado o hayan quedado
  inequívocamente invalidadas (latch de almacenamiento, `isQuiescent`, generación), y se repite tras
  un Undo y un Redo posteriores. Un estado correcto que puede cambiar después no es rollback
  demostrado.
- **Nada parcial durante la preparación**: en los pasos 1 a 5 un oyente del documento activo y del
  almacén registra cero altas, cero cambios del almacén y ningún comando Undo.
- Las fallas se inyectan con ganchos de prueba de la orquestación, del servicio y del gestor Undo;
  nunca alterando el producto en producción.
- Niveles: **U** prueba unitaria sin interfaz; **D** prueba Desktop real (`AppGeoCeDG`,
  `GeoCeDGUndoManager`, diálogos sustituidos por puertos); **S** smoke del autor.

## 1. Casos funcionales

| Id | Invariante | Caso | Oráculo | Nivel | S0 | Evidencia esperada |
|---|---|---|---|---|---|---|
| BT-1 | conversión exacta, Undo único | «Todas las entidades convertibles»: `POLYNOMIAL` y `RATIONAL_EQUAL_WEIGHTS` de `p = 1..7`, nudos múltiples, valores ADV y `-0.0` | cada entidad `CONVERTED`; datos iguales a `data` bajo `==` (bit a bit salvo signo del cero, reemplazo informado); bloque con `referenceId` del lote; **un** comando Undo nuevo | U, D | P01 (ruta ingenua: N pasos), P02 | recuento de comandos; digests de bloques |
| BT-2 | clasificación, continuación | «Mezcla de convertibles y aproximables», aproximación activada, `q = 3`, `RELATIVE`, `f = 10^-5` | `CONVERTED`/`APPROXIMATED` según `DxfConversionOffer`; cada aproximación con `residualMax ≤ ε_r`, `errorEstimate ≤ ε_r`, `boundStatus="NOT_COMPUTED"`; un comando Undo | U, D | P02 | tabla por entidad |
| BT-3 | continuación tras fallo recuperable | «Fallo de tolerancia individual»: `ε_abs` bajo el suelo de una referencia; otra que agota `N_A` | esas entidades `KEPT_AFTER_FAILURE` con su causa tipada; nada suyo en el documento activo en ningún momento; el resto confirmado | U, D | P03 | causas; registro del oyente |
| BT-4 | conservación como referencia | «Entidad admitida no aproximable» (oferta `NONE`) | `KEPT_NOT_CONVERTIBLE`; referencia en el almacén y exportable | U, D | P03 | estado del resolvedor |
| BT-5 | cancelación | «Cancelación antes de la primera construcción» (pasos 1 a 3) | `CANCELLED`; oráculo del estado completo con observación tardía; nada publicado | U, D | P04a | comparación completa |
| BT-6 | cancelación con construcciones preparadas o creadas | «Cancelación después de varias construcciones creadas o preparadas»: (a) Cancel tras k construcciones **preparadas fuera del documento** (paso 4) = descarte; (b) las construcciones sólo entran en el documento activo dentro de `E_commit`, que no puede intercalar un Cancel (eventos serializados): el caso «creadas» se ejerce con un **fallo global inyectado tras k inserciones** | (a) `CANCELLED`, nada publicado nunca; (b) `ROLLED_BACK` con el rollback completo de §12.8 (línea base temporal por el lector Undo nativo); en ambos, oráculo del estado completo con observación tardía, también en documentos con distribución de controles y estados nativos Locus V2 | D | R2.3 (cancelación en preparación, 7 ms, `liveDiff=[]`); L2 (rollback completo, modelo de sonda) | comparación completa; registro del oyente |
| BT-7 | protocolo de cancelación concurrente | Cancel durante el paso 5, en `READY_TO_COMMIT` y **en carrera con el corte**: clic encolado justo antes de `E_commit` y justo después | antes del corte: `CANCELLED`, nada publicado; después: `COMPLETED` y respuesta «ya terminó; use Deshacer»; nunca se muestra «Importando…» con Cancel activo mientras se confirma; ningún éxito antes del intercambio del almacén | D | — | traza de estados de la interfaz y del documento |
| BT-8 | cancelación durante un ajuste | «Cancelación durante un ajuste prolongado» | el método corta en ≤ una evaluación; lote `CANCELLED`; nada publicado | U, D | P04c | latencia |
| BT-9 | fallo global de confirmación | «Error de almacenamiento de Undo» antes del punto de linealización (inyección en la creación del estado del almacén síncrono o en su inserción) | `ROLLED_BACK` con `BATCH_CONFIRMATION_FAILED`; ningún comando del lote; almacén nunca publicado; oráculo con observación tardía | D | S3 (error inyectado, `degraded` detectado y restablecido por el cierre) | inyección registrada |
| BT-10 | atomicidad individual de persistencia | «Fallo de serialización» por entidad: autocomprobación forzada `PERSISTENCE_NOT_EXACT` en la preparación de la entidad i | i `KEPT_AFTER_FAILURE`; nada suyo en el documento activo; las demás confirmadas | U, D | P03 | registro del oyente |
| BT-11 | validación global | «Fallo de serialización» del documento: el preflight del resultado preparado falla (paso 5) | `REFUSED` con `BATCH_PERSISTENCE_FAILED`; nada publicado | D | P11 (coste) | comparación completa; tiempo |
| BT-12 | Undo único | «Undo/Redo»: un Undo tras `COMPLETED` | en un solo paso desaparecen construcciones y referencias del lote; preexistentes intactas | D | P02 | estado antes del lote = tras Undo |
| BT-13 | Redo coherente | Redo tras BT-12, dos ciclos | XML idéntico al confirmado; mismos ids en los índices capturados; ninguna identidad nueva | D | P02 | igualdad de XML e ids |
| BT-14 | Redo rechazado atómicamente | tras Undo: presupuesto rellenado; id retenido inyectado | Redo rechazado antes de cargar; nada cambia, cursor incluido | D | P05d, P07 | historia y cursor |
| BT-15 | captura en el Undo | ediciones fuera de Undo entre el lote y su Undo | Undo quita las del lote presentes; Redo las reinserta con sus cambios; la quitada no resucita | D | P06 | registros |
| BT-16 | persistencia | «Save/reopen antes y después de Undo»; Save As | tras el lote: referencias y construcciones, huérfanos 0; tras Undo: ninguna | D | P06 | hashes; XML canónico |
| BT-17 | identidad | «Referencias preexistentes», incluida una con los mismos datos | ids nuevos distintos; aviso `SAME_DATA_AS_REFERENCE`; previas intactas | U, D | P06, P07 | conjuntos de ids |
| BT-18 | identidad | «Construcciones preexistentes» con `P_1`, `K_1`, `b_1` ocupadas | etiquetas acuñadas en el documento auxiliar sin colisión y válidas porque la frescura se comprueba en el corte (BT-49); objetos previos intactos tras lote, Undo, Redo y rollback | D | P06, P07; R2.5 | XML de objetos previos |
| BT-19 | identidad sin inferencia | «Colisiones de identidad y remapeo»: dos lotes del mismo archivo; colisión forzada contra un id vivo y contra uno retenido para Redo | ids distintos; redibujo; ninguna asociación por datos o coordenadas; Redo nunca reacuña | U, D | P07 | ids y bloques |
| BT-20 | estado guardado | «Cambios de estado de documento guardado»: confirmar, Undo, Redo, partiendo de guardado y modificado | confirmar, Undo y Redo: modificado; Undo nunca restaura «guardado» | D | P08 | bandera |
| BT-21 | presupuesto | «Presupuesto R-c superado»; cadena de más de 1 024 bytes | `REFUSED`, nada admitido, sin prefijo | U, D | P05b, P05c | mensaje |
| BT-22 | modo solo referencias | `REFERENCES_ONLY` | idéntico a la importación vigente: sin comando Undo | D | P01 | igualdad con la ruta vigente (RC-9) |
| BT-23 | aproximación opcional | aproximación desactivada | `KEPT_APPROXIMATION_DISABLED` | U | — | tabla |
| BT-24 | tolerancia por referencia | `RELATIVE` con `f = 10^-5` y editado; `ABSOLUTE`; `D_r` sin propuesta finita | `ε_r` bit a bit igual a `BSplineParamLsq.proposedTolerance` con `f = 10^-5`; `floorDecides` igual a `floorDecidesProposal`; fallos tipados | U | — | valores binary64 |
| BT-25 | clasificación de entrada | paper space, `BLOCKS`/`INSERT`, predicados rechazados, otros tipos; archivo sin registros admitidos en modo con construcciones | `NOT_IMPORTED` con causa; sin registros: `REFUSED` `NO_ADMITTED_REFERENCES` | U, D | S0 §5 | informe |
| BT-26 | atomicidad individual de creación | `CONSTRUCTION_REJECTED` inyectado al preparar la entidad i | i descartada; nada suyo en el documento activo; el lote continúa | U, D | P03 | registro del oyente |
| BT-27 | fallo global de integridad | comprobación de `E_commit` fallida tras recargar (curva indefinida o no `APPLICABLE`, datos no idénticos); `RuntimeException` inesperada al preparar o recargar | recarga: `ROLLED_BACK` (`BATCH_INTEGRITY_FAILED` o `BATCH_INTERNAL_ERROR`); preparación: descarte global, nunca `CONSTRUCTION_REJECTED` (DB-24) | D | — | comparación completa |
| BT-28 | política de recursos | `N = Σ (c_i + 4)` sobre el límite (valor de prueba), con la cota superior en el paso 1 y el recuento exacto en el paso 5 | `REFUSED` `BATCH_OBJECT_LIMIT_EXCEEDED` antes de mutar, con recuentos y oferta «solo referencias» | U, D | §10 | mensaje |
| BT-29 | determinismo | dos lotes iguales en documentos vacíos | datos, bloques (salvo `referenceId`) y resultados idénticos | U | — | comparación |
| BT-30 | separación semántica | tras lote, Undo y Redo | ninguna referencia es `GeoElement`, nodo del DAG, dependencia ni objeto de `Construction`; resolvedor de exportación correcto | U, D | `orphans=0` | inspección (RX-7) |
| BT-31 | informe | lote mixto | informe completo; `ESTIMATED` nunca «certificado»; EN/ES; sólo en memoria | D | — | textos |
| BT-32 | eventos | `E_commit` con guiones, oyentes y temporizadores activos; documento cambiado por otro código durante la preparación | durante `E_commit` ningún código ajeno muta ni serializa; supresiones restauradas en toda salida; cambio durante la preparación: `BATCH_DOCUMENT_CHANGED` en el corte, nada publicado | D | C4, C5; riesgo R7 | registro de eventos |
| BT-33 | último recurso | la ruta de rollback elegida falla (inyección) | aislamiento de Insertar archivo o instantánea nativa (DB-22); nunca documento parcial silencioso | D | **no sondeado** | traza |
| BT-34 | no regresión | operación manual, Undo ordinario, gestor, Classic | sin cambios; suites RC, EXP, DXF1, F3, CU7 y de distribución de controles en verde | U, D | P01 | suites |
| BT-35 | rendimiento, brevedad y exactitud a escala | 50, 200, 800 y 2 000 referencias y el límite que fije el autor, **en la configuración del producto** | ruta exacta (recarga de la construcción auxiliar) a **cada** tamaño admitido: curvas definidas y `APPLICABLE`, datos bit a bit; duración de `E_commit` ≤ `T_COMMIT_MAX`; coste desglosado por paso (§15.2); heap máximo y tamaño del estado Undo; ninguna afirmación de linealidad; regresión negativa: la importación por fragmentos deja curvas indefinidas | D | R2.3, R2.6, R2.7 (JVM de pruebas; las cifras a escala recargan curvas indefinidas y son sólo cotas inferiores; exactitud sólo n = 1, R2-6c; `E_commit` completo de la ruta exacta **no medido**) | tabla con JVM, heap y estación; duración de cada paso de `E_commit` (frescura, línea base temporal, recarga, registro Undo, intercambio, refresco) |
| BT-36 | estado documental no trivial | documento **con distribución de controles**, con **estados nativos Locus V2** y con otros metadatos (capas ocultas persistidas, unidades del documento, vista 3D, hoja de cálculo, guiones globales, otras entradas `geocedg_*`): lote, Undo, Redo, rollback, poda | compañero válido con cualquier clase de estado; rollback del estado completo por el lector Undo nativo, nunca por `processXMLString`; si no se demuestra para una clase, el modo con construcciones se rechaza en ella (DB-23) | D | L1–L3 (distribución y Locus V2, modelo de sonda); otros metadatos **no sondeados** | historia, metadatos, XML y almacén |
| BT-37 | liberación del compañero | poda de Redo, capacidad 100, línea base | el compañero se libera; sus ids dejan de estar reservados; sin fuga | D | P02 | recuento de compañeros vivos |
| BT-38 | lote sin construcciones | ninguna construcción preparada | un comando Undo que sólo retira las referencias del lote (DB-5) | D | U3 | historia y almacén |
| BT-48 | confinamiento de la preparación | preparación en el documento auxiliar en un hilo de trabajo, repetida y con el documento vivo activo (repintados, temporizadores) | ningún acceso al núcleo vivo desde el hilo de preparación; resultados idénticos entre repeticiones; el documento vivo intacto | D | h1 (una ejecución sin fallo; no prueba de seguridad) | instrumentación de hilos; comparación |
| BT-49 | frescura | edición concurrente durante la preparación (objeto con una etiqueta que usará el lote; cambio del almacén; paso Undo nuevo) | `E_commit` detecta el cambio y rechaza con `BATCH_DOCUMENT_CHANGED` antes de mutar; ningún objeto del usuario redefinido; repreparación posible | D | h2 (regresión negativa: la importación sin comprobación redefinió el objeto del usuario) | XML del objeto del usuario antes/después |

## 2. Casos discriminantes de B1 (resolución focal §6.1)

Protocolo bajo prueba (contrato §12.7): espera de quiescencia fuera del monitor y recomprobación
bajo él (rechazo si hay un almacén pendiente), barrera de generación, comando del lote en el
historial temporal y empalme del prefijo original más el comando como punto de linealización, y
en rollback línea base de cierre, `attach()` del historial original y bandera de guardado
restaurada después del cierre. Demostrado sobre un modelo de sonda en su forma S4, en documento
simple (S0-R2 R2.2); estos casos lo exigen sobre el código de producto. Cada caso se
observa tras unir el hilo de la tarea tardía y esperar, y se repite tras una acción posterior,
un Undo y un Redo.

| Id | Caso (§6.1) | Oráculo | Nivel | S0-R2 |
|---|---|---|---|---|
| BT-39 | «Finalización tardía después del rollback»: tarea de almacenamiento retenida (monitor del gestor ocupado) que se libera tras declarar el rollback | se descarta por generación caducada: ningún comando, ningún `notifyUnsaved()`, almacén y objetos intactos; el lote no creó ninguna tarea asíncrona propia; **regresiones negativas**: sin barrera y con barrera sin línea base de cierre, el lote resucita | D | S2a, S2c, S2d |
| BT-40 | «Cancelación antes de iniciar el registro Undo» (en el corte y por fallo inyectado justo antes del punto de linealización) | estado completo previo; ningún comando | D | S1 |
| BT-41 | «Cancelación con una tarea Undo pendiente»: tarea de otra acción del usuario pendiente al llegar al corte | la espera de quiescencia ocurre fuera del monitor; bajo el monitor `isQuiescent()` es falso → **rechazo antes de mutar** (`BATCH_DOCUMENT_CHANGED`); la tarea del usuario aterriza en el historial **original** como un paso normal; nunca se absorbe ni se invalida un almacén ajeno | D | — (S2a/S2b ensayaban el almacén del propio lote) |
| BT-42 | «Agotamiento de espera» de la espera acotada de quiescencia (en el hilo de trabajo, fuera del monitor y fuera de `E_commit`) | rechazo antes de mutar; tras liberar la tarea, ésta aterriza en el historial original y el lote no deja ningún efecto | D | S2a (300 ms, fuera del monitor) |
| BT-43 | «Error de almacenamiento de Undo» | igual que BT-9; `degraded` detectado y restablecido por el cierre | D | S3 |
| BT-44 | «Cancelación con documento previamente modificado» (y rollback) | bandera «modificado» y estado completo iguales tras finalizar las tareas | D | S2a' |
| BT-45 | «Cancelación con documento previamente guardado» (y rollback), vacío y no vacío | bandera «guardado» conservada; ningún `notifyUnsaved()` tardío | D | S2a |
| BT-46 | «Restauración de referencias y construcciones», en documento simple y con distribución de controles y Locus V2 nativo, **incluida una variante determinista de S2a en el documento con distribución de controles** (almacén tardío retenido con el monitor del gestor, liberado tras el rollback) | almacén, construcciones, metadatos y estado completo iguales a los previos tras terminar la tarea tardía | D | L2 (sin control determinista del almacén tardío); S2a/S2a' sólo en documento simple |
| BT-47 | «Ausencia de mutaciones después de declarar el rollback completo» | un oyente registra cero mutaciones de documento, almacén e historia desde la declaración hasta la quiescencia, y tras un Undo y un Redo | D | S2a (`settled diff=[]`, `orphans=0`) |
| BT-50 | punto de linealización como unidad | el empalme de §12.5 paso 5 sobre el código de producto, con fallos inyectados: (a) al almacenar el comando del lote en el historial temporal; (b) historial temporal distinto de `[línea base temporal, comando]`; (c) excepción en el refresco posterior a `attach()` | (a) y (b): rollback completo desde la línea base temporal, que sigue en su sitio; (c): el lote queda confirmado (el historial ya está instalado) y el fallo del refresco se informa sin deshacer; en todos, observación tardía | D | S4 (empalme sin inyección de fallos) |

## 3. Smoke autoral (futuro, con los DXF del autor)

| Id | Ruta | Resultado esperado |
|---|---|---|
| SMK-1 | importar en modo solo referencias | referencias visibles; Undo no las elimina |
| SMK-2 | lote con conversión | construcciones convertidas; informe; un único Undo elimina referencias y construcciones |
| SMK-3 | lote con aproximación activada, `q = 3`, tolerancia propuesta | construcciones aproximadas con «≤ ε estimado»; referencias no aproximables conservadas |
| SMK-4 | Redo tras SMK-3 | todo restaurado con los mismos nombres y referencias |
| SMK-5 | guardar y reabrir tras el lote y tras Undo | estados conservados sin el DXF |
| SMK-6 | cancelar durante un ajuste largo y durante la preparación de construcciones | documento previo intacto, estado guardado incluido; Cancel disponible mientras se muestra «Importando…»; ninguna fase prolongada no cancelable |
| SMK-7 | exportar DXF de referencias tras el lote | las referencias representadas se excluyen por defecto |
| SMK-8 | idioma español e inglés | diálogo, progreso e informe localizados |
