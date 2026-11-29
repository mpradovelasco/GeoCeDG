# PRE-G9B-MAINT-A-DXF-BATCH — matriz de validación candidata (revisión 5)

| Campo | Valor |
|---|---|
| Estado | **CANDIDATA — PENDIENTE DE REVISIÓN AUTORAL; CONTRATO `NORMATIVE CANDIDATE — READY FOR AUTHOR ADOPTION` (revisión 7).** `selfApproved=false`. Plan de pruebas, no evidencia: ningún caso se ejecuta sobre código de producto antes de la implementación autorizada. La columna «Sonda» cita la observación sobre un **modelo de sonda** de S0, S0-R2 o S0-R3 (evidencia, no prueba de producto); «no sondeado» marca lo que sólo la implementación puede demostrar. Evidencia: S0 `artifacts/agent/dxf-batch-s0-evidence/` (`SHA256SUMS.txt` `a1c3094e…7764` + adenda `57f62909…1df3`; `Pnn`), S0-R2 `artifacts/agent/dxf-batch-s0-r2-evidence/` (`58b00561…c550`; `R2-…`, S2a…, L1…, h1…) y S0-R3 `artifacts/agent/dxf-batch-s0-r3-evidence/` (manifiesto en el [informe S0-R3](pre_g9b_maint_a_dxf_batch_s0_r3_characterization_report.md) §20; `Mnn` = sonda de cancelación, `RB`/`E1`/`E2L`/`E2LS`/`E1F` = rutas de la sonda de escala, `state` = sonda de documento con disposición de controles, `chunk` = alternativa B) |
| Revisión 4 | tras S0-R3 (2026-11-29): la confirmación crea lo preparado en el documento vivo dentro de un único evento (contrato §12.5) con corte visible, token de transacción, admisión previa y plazo; casos BT-6, BT-18, BT-27, BT-35, BT-36 y BT-49 rehechos para esa ruta; nuevos BT-51 a BT-57 (BT-56 y BT-57 tras la auditoría independiente) |
| Revisión 5 | tras la política autoral de estimación y aceptación (2026-11-29) y la [revisión conjunta de DB-25](pre_g9b_maint_a_dxf_batch_db25_policy_review.md): confirmación por porciones con Cancel entre ellas (A2-I); BT-35, BT-54 y BT-55 rehechos; nuevos BT-58 (cancelación durante toda la confirmación), BT-59 (ventana real de Desktop, primera puerta, DB-34) y BT-60 (objetos provisionales no confirmables, DB-33); `slice` = sonda de confirmación por porciones |
| Contrato cubierto | [`cedg-dxf-batch-import/v1`](../../geocedg/specs/import/dxf-batch-import.md) (candidato, revisión 6) y [ADR 0046](../adr/0046-single-undo-step-for-dxf-batch-import.md) (propuesta, revisión 6) |
| Incremento ejecutor | `PRE-G9B-MAINT-A-DXF-BATCH` (no autorizado) |
| Base | `a494e1286d2d83bf16ca3c724ac30522abf94f0f` |
| Identificadores | `BT-n` (casos), `SMK-n` (smoke autoral). Los casos de §8.2 del encargo A, de §6.1 de la resolución focal y de §8–§9 de la autorización S0-R3 se citan entre comillas |

## 0. Reglas comunes

- Rigen las reglas §0 de la [matriz A-N2](pre_g9b_maint_a_n2_validation_matrix.md): comparación
  binary64 con `Double.doubleToRawLongBits`, referencias independientes de la implementación,
  determinismo y ninguna publicación tras un rechazo tipado.
- **Oráculo del estado completo** (cancelación, rechazo, rollback): igualdad con el estado previo
  al lote de: XML del documento y de la construcción; distribución de controles y demás metadatos;
  estados nativos de punto sobre camino; inventario y hashes de las entradas del archivo nativo
  (incluidos los bytes de `geocedg_references.xml`); UUID y archivo actual; **bandera** de guardado e
  `isSaved()`; estado de sesión (capas, vista activa, modo, selección, paso, bloqueo de guiones);
  lista de comandos de Undo (por identidad de objeto), cursor y estados Redo; contabilidad del
  gestor (`pending`, `degraded`); instantánea del almacén.
- **Observación tardía obligatoria** (resolución §6.1): todo oráculo de cancelación o rollback se
  evalúa en el estado declarado y **después** de que todas las tareas pendientes hayan terminado
  o hayan quedado inequívocamente invalidadas (unión de hilos, `isQuiescent`, generación), y se
  repite tras una acción posterior, un Undo y un Redo.
- **Nada parcial durante la preparación**: en los pasos 1 a 5 un oyente del documento activo y del
  almacén registra cero altas, cero cambios del almacén y ningún comando Undo.
- **Token**: todo evento del trabajador lleva el token de la transacción; las pruebas registran
  los eventos descartados por token caducado o por estado terminal.
- Las fallas se inyectan con ganchos de prueba de la orquestación, del servicio y del gestor Undo;
  nunca alterando el producto en producción.
- Niveles: **U** prueba unitaria sin interfaz; **D** prueba Desktop real (`AppGeoCeDG`,
  `GeoCeDGUndoManager`, diálogos sustituidos por puertos); **S** smoke del autor.

## 1. Casos funcionales

| Id | Invariante | Caso | Oráculo | Nivel | Sonda | Evidencia esperada |
|---|---|---|---|---|---|---|
| BT-1 | conversión exacta, Undo único | «Todas las entidades convertibles»: `POLYNOMIAL` y `RATIONAL_EQUAL_WEIGHTS` de `p = 1..7`, nudos múltiples, valores ADV y `-0.0` | cada entidad `CONVERTED`; datos iguales a `data` bit a bit (salvo signo del cero, reemplazo informado); bloque con `referenceId` del lote; **un** comando Undo nuevo | U, D | P01, P02; S0-R3 corpus `P`, `EW`, M15 (`historyGrowth=1`) | recuento de comandos; digests de bloques |
| BT-2 | clasificación, continuación | «Mezcla de convertibles y aproximables», aproximación activada, `q = 3`, `RELATIVE`, `f = 10^-5` | `CONVERTED`/`APPROXIMATED` según `DxfConversionOffer`; cada aproximación con `residualMax ≤ ε_r`, `errorEstimate ≤ ε_r`, `boundStatus="NOT_COMPUTED"`; un comando Undo | U, D | P02; S0-R3 `MIX` | tabla por entidad |
| BT-3 | continuación tras fallo recuperable | «Fallo de tolerancia individual»: `ε_abs` bajo el suelo de una referencia; otra que agota `N_A` | esas entidades `KEPT_AFTER_FAILURE` con su causa tipada; nada suyo en el documento activo en ningún momento; el resto confirmado | U, D | P03; S0-R3 `RJ` (`TOLERANCE_NOT_REACHED_POINT_LIMIT`) en `MIX` | causas; registro del oyente |
| BT-4 | conservación como referencia | «Entidad admitida no aproximable» (oferta `NONE`) | `KEPT_NOT_CONVERTIBLE`; referencia en el almacén y exportable | U, D | P03; S0-R3 `NA` | estado del resolvedor |
| BT-5 | cancelación | «Antes de iniciar la preparación» y «durante el cálculo de conversiones» | `CANCELLED`; oráculo del estado completo con observación tardía; nada publicado | U, D | P04a; S0-R3 M01, M02 | comparación completa |
| BT-6 | cancelación con construcciones preparadas | «Después de preparar varias construcciones» y «antes del punto de confirmación» (paso 4 y `READY_TO_COMMIT`) | `CANCELLED`, nada publicado nunca; oráculo del estado completo con observación tardía, también en documentos con distribución de controles y estados nativos | D | S0-R3 M04 (8 ms tras 120 preparadas), M05 | comparación completa; registro del oyente |
| BT-7 | protocolo de cancelación concurrente | Cancel en el diálogo de aceptación, durante `CONFIRMING` (entre porciones) y **en carrera con la fase final**: clic encolado justo antes de `E_final`, justo después y durante ella | en el diálogo: `CANCELLED` sin cambios; entre porciones: rollback completo y `CANCELLED`; tras empezar la fase final: `FINALIZING` visible, luego `COMPLETED` y respuesta «está finalizando / ya terminó; use Deshacer»; nunca se muestra «Importando…» con Cancel activo durante la fase final; ningún éxito antes del intercambio del almacén | D | S0-R3 M05, M06 (clic durante `E_commit` atendido tras él) | traza de estados de la interfaz y del documento |
| BT-8 | cancelación durante un ajuste | «Durante aproximaciones costosas» | el método corta en una consulta del monitor; lote `CANCELLED`; nada publicado | U, D | P04c (una consulta); S0-R3 M03 | latencia |
| BT-9 | fallo global de confirmación | «Error de almacenamiento de Undo» antes del punto de linealización | `ROLLED_BACK` con `BATCH_CONFIRMATION_FAILED`; ningún comando del lote; almacén nunca publicado; oráculo con observación tardía | D | S3; S0-R3 M21 (fallo dentro del almacén síncrono; M10 inyecta justo antes) | inyección registrada |
| BT-10 | atomicidad individual de persistencia | autocomprobación forzada `PERSISTENCE_NOT_EXACT` en la preparación de la entidad i | i `KEPT_AFTER_FAILURE`; nada suyo en el documento activo; las demás confirmadas | U, D | P03 | registro del oyente |
| BT-11 | validación global | fallo de validación del paso 5 (bloque inválido, recuento) | `REFUSED`; nada publicado | D | — | comparación completa |
| BT-12 | Undo único | «Undo/Redo»: un Undo tras `COMPLETED` | en un solo paso desaparecen construcciones y referencias del lote; preexistentes intactas | D | P02; S0-R3 M15, state | estado antes del lote = tras Undo |
| BT-13 | Redo coherente | Redo tras BT-12, dos ciclos | XML idéntico al confirmado; mismas etiquetas e identidades espaciales; mismos ids de referencia en los índices capturados | D | P02; S0-R3 M15 (`sameCurveLabels`), escala (`redoVsCommittedConstruction=true`) | igualdad de XML e ids |
| BT-14 | Redo rechazado atómicamente | tras Undo: presupuesto rellenado; id retenido inyectado | Redo rechazado antes de cargar; nada cambia, cursor incluido | D | P05d, P07 | historia y cursor |
| BT-15 | captura en el Undo | ediciones fuera de Undo entre el lote y su Undo | Undo quita las del lote presentes; Redo las reinserta con sus cambios; la quitada no resucita | D | P06 | registros |
| BT-16 | persistencia | «Persistencia y reapertura»: guardar/reabrir tras el lote, tras Undo y tras un rollback; Save As | tras el lote: mismas etiquetas, digests y `referenceId`, curvas definidas, huérfanos 0; tras Undo: ninguna; tras rollback: documento previo | D | P06; S0-R3 escala `persist` (20 y 200), M11 | hashes; XML canónico |
| BT-17 | identidad | «Documentos con referencias preexistentes», incluida una con los mismos datos | ids nuevos distintos; aviso `SAME_DATA_AS_REFERENCE`; previas intactas | U, D | P06, P07; S0-R3 `pre=` | conjuntos de ids |
| BT-18 | identidad | «Documentos con construcciones preexistentes» con `P_1`, `K_1`, `b_1` ocupadas | etiquetas e identidades espaciales acuñadas por el documento vivo en `E_commit` sin colisión; objetos previos intactos (XML por objeto) tras lote, Undo, Redo y rollback | D | S0-R3 `pre=1000/500` y state | XML de objetos previos |
| BT-19 | identidad sin inferencia | dos lotes del mismo archivo; colisión forzada contra un id vivo y contra uno retenido para Redo | ids distintos; redibujo; ninguna asociación por datos o coordenadas; Redo nunca reacuña | U, D | P07 | ids y bloques |
| BT-20 | estado guardado | confirmar, Undo, Redo, partiendo de guardado y modificado | confirmar, Undo y Redo: modificado; Undo nunca restaura «guardado» | D | P08 | bandera |
| BT-21 | presupuesto | «Presupuesto R-c superado»; cadena de más de 1 024 bytes | `REFUSED`, nada admitido, sin prefijo | U, D | P05b, P05c | mensaje |
| BT-22 | modo solo referencias | `REFERENCES_ONLY` | idéntico a la importación vigente: sin comando Undo | D | P01 | igualdad con la ruta vigente (RC-9) |
| BT-23 | aproximación opcional | aproximación desactivada | `KEPT_APPROXIMATION_DISABLED` | U | — | tabla |
| BT-24 | tolerancia por referencia | `RELATIVE` con `f = 10^-5` y editado; `ABSOLUTE`; `D_r` sin propuesta finita | `ε_r` bit a bit igual a `BSplineParamLsq.proposedTolerance` con `f = 10^-5`; `floorDecides` igual a `floorDecidesProposal`; fallos tipados | U | — | valores binary64 |
| BT-25 | clasificación de entrada | paper space, `BLOCKS`/`INSERT`, predicados rechazados, otros tipos; archivo sin registros admitidos en modo con construcciones | `NOT_IMPORTED` con causa; sin registros: `REFUSED` `NO_ADMITTED_REFERENCES` | U, D | S0 §5 | informe |
| BT-26 | atomicidad individual de creación | `CONSTRUCTION_REJECTED` inyectado al preparar la entidad i | i descartada; nada suyo en el documento activo; el lote continúa | U, D | P03 | registro del oyente |
| BT-27 | fallo global de integridad | verificación de una porción fallida tras crear k entidades (curva indefinida o no `APPLICABLE`, datos o bloque distintos, autocomprobación en vivo inexacta); `RuntimeException` inesperada | `ROLLED_BACK` (`BATCH_INTEGRITY_FAILED` o `BATCH_INTERNAL_ERROR`) con el rollback completo de §12.8; en preparación: descarte global (DB-24) | D | S0-R3 M11, RB | comparación completa |
| BT-28 | política de recursos | cota superior en el paso 1 y recuento exacto en el paso 5 con `N_b = Σ(c_i + 4)` | recuento igual a los objetos creados; rechazo `BATCH_RESOURCE_LIMIT_EXCEEDED` antes de mutar con recuentos, cifras previstas y oferta «solo referencias» | U, D | S0-R3: recuento exacto en todas las clases | mensaje |
| BT-29 | determinismo | dos lotes iguales en documentos vacíos | datos, bloques (salvo `referenceId`) y resultados idénticos | U | — | comparación |
| BT-30 | separación semántica | tras lote, Undo y Redo | ninguna referencia es `GeoElement`, nodo del DAG, dependencia ni objeto de `Construction`; resolvedor de exportación correcto | U, D | `orphans=0` en todas las sondas | inspección (RX-7) |
| BT-31 | informe | lote mixto | informe completo; `ESTIMATED` nunca «certificado»; EN/ES; sólo en memoria | D | — | textos |
| BT-32 | eventos | confirmación con guiones, oyentes, animaciones y temporizadores activos; Protocolo de construcción abierto | durante la confirmación ningún código ajeno muta ni serializa; supresiones restauradas en toda salida; el Protocolo se refresca después | D | S0-R3: 31,9 s con el Protocolo notificado frente a 0,12 s (50 referencias) | registro de eventos; tiempos |
| BT-33 | último recurso | la ruta de rollback falla (inyección) | aislamiento de Insertar archivo (DB-22); nunca documento parcial silencioso | D | **no sondeado** | traza |
| BT-34 | no regresión | operación manual, Undo ordinario, gestor, Classic | sin cambios; suites RC, EXP, DXF1, F3, CU7 y de distribución de controles en verde | U, D | P01 | suites |
| BT-35 | rendimiento, exactitud y estimación a escala | 50, 200, 400, 800, 1 600 referencias y más, documentos casi vacío y preexistentes de composiciones distintas, **en la configuración del producto** | exactitud extremo a extremo a cada tamaño; la duración real queda dentro del rango estimado mostrado (o se documenta la desviación y se recalibra); desglose por paso; heap mínimo y tamaño del estado Undo; ninguna afirmación de complejidad | D | S0-R3 escala, E2X, memoria; modelo validado fuera de muestra 0,84–1,20 | tabla con JVM, heap y estación |
| BT-36 | estado documental no trivial | documento con distribución de controles, con estados nativos y con otros metadatos (capas ocultas persistidas, unidades, 3D, hoja de cálculo, guiones globales, otras entradas `geocedg_*`): lote, Undo, Redo, rollback, poda | compañero válido con cualquier clase de estado; rollback del estado completo por el lector Undo nativo; **regresión negativa**: la recarga completa de una copia se rechaza (`CU8_LAYOUT_CONTEXT`); si no se demuestra para una clase, el modo con construcciones se rechaza en ella (DB-23) | D | S0-R3 state (distribución y nativos demostrados); otros metadatos **no sondeados** | historia, metadatos, XML y almacén |
| BT-37 | liberación del compañero | poda de Redo, capacidad 100, línea base | el compañero se libera; sus ids dejan de estar reservados; sin fuga; prefijo de 100 estados podado al empalmar | D | P02 | recuento de compañeros vivos |
| BT-38 | lote sin construcciones | ninguna construcción preparada | un comando Undo que sólo retira las referencias del lote (DB-5) | D | U3 | historia y almacén |
| BT-48 | confinamiento de la preparación | preparación en el anfitrión auxiliar en un hilo de trabajo, repetida y con el documento vivo activo (repintados, temporizadores) | ningún acceso al núcleo vivo desde el hilo de preparación; resultados idénticos entre repeticiones; el documento vivo intacto; estado global de la JVM (p. ej. el índice de color automático) sin efecto observable en el documento vivo | D | ninguna falla observada en las sondas de cancelación; no prueba de seguridad | instrumentación de hilos |
| BT-49 | frescura | edición concurrente durante la preparación (objeto con una etiqueta que usaría el lote; cambio del almacén; paso Undo nuevo) | cambio de la construcción: la confirmación sigue siendo exacta (etiquetas acuñadas en `E_commit`, sin redefinir objetos del usuario); cambio del almacén: `BATCH_DOCUMENT_CHANGED` antes de mutar | D | h2 (regresión negativa de la importación de fragmentos) | XML del objeto del usuario antes/después |

## 2. Casos de tareas tardías y de transacción (resolución focal §6.1; autorización S0-R3 §9)

Protocolo bajo prueba: contrato §12.7. Cada caso se observa tras unir el hilo de la tarea
tardía y esperar, y se repite tras una acción posterior, un Undo y un Redo.

| Id | Caso | Oráculo | Nivel | Sonda |
|---|---|---|---|---|
| BT-39 | «Resultado que termina después de cancelar»: almacén retenido (monitor ocupado) que se libera tras declarar el rollback | descartado por generación caducada: ningún comando, ningún `notifyUnsaved()`; **regresiones negativas**: sin barrera y sin línea base de cierre, el lote resucita | D | S2a, S2c, S2d; S0-R3 M08a/b, M08c (85 huérfanos sin cierre) |
| BT-40 | cancelación en el corte y fallo inyectado justo antes del punto de linealización | estado completo previo; ningún comando | D | S1; S0-R3 M05, M10 |
| BT-41 | «Trabajo pendiente al comenzar»: almacén de otra acción pendiente al llegar a la barrera | espera fuera del monitor; bajo él `isQuiescent()` falso → aplazamiento (DB-29) y después **rechazo antes de mutar**; el almacén aterriza en el historial **original**; nunca se absorbe ni se invalida | D | S0-R3 M07 |
| BT-42 | «Espera agotada» de la espera acotada de quiescencia | rechazo antes de mutar; tras liberar la tarea, ésta aterriza en el historial original | D | S2a (300 ms) |
| BT-43 | «Fallo de guardado Undo» | igual que BT-9; `degraded` detectado y restablecido por el cierre | D | S3; S0-R3 M10 |
| BT-44 | «Estado previo modificado» (cancelación y rollback) | bandera «modificado» y estado completo iguales tras finalizar las tareas | D | S2a'; S0-R3 M08b, M10 |
| BT-45 | «Estado previo guardado» (cancelación y rollback) | bandera «guardado» conservada; ningún `notifyUnsaved()` ni `informListener` tardío la cambia | D | S2a; S0-R3 M08a, M11 |
| BT-46 | restauración en documento con distribución de controles y estados nativos, **con variante determinista de almacén tardío retenido** | estado completo previo tras terminar la tarea tardía | D | S0-R3 state (rollback `diff=[]`, nativos exactos); variante tardía en ese documento **no sondeada** |
| BT-47 | «Ausencia de mutaciones después de declarar el rollback completo» | un oyente registra cero mutaciones desde la declaración hasta la quiescencia, y tras un Undo y un Redo | D | S0-R3 M08–M11 (`settledDiff=[]`) |
| BT-50 | punto de linealización como unidad: fallos inyectados: (a) al almacenar el comando del lote; (b) historial temporal distinto de `[línea base temporal, comando]`; (c) excepción en el refresco posterior a `attach()` | (a) y (b): rollback completo desde la línea base temporal; (c): el lote queda confirmado y el fallo del refresco se informa | D | S0-R3 M10 (a); (b), (c) **no sondeados** |
| BT-51 | almacén caduco cuyo `createUndoState` falla | ningún cambio de historia ni de construcción; `degraded` y bandera de guardado restablecidos o inalterados tras el cierre; con oyentes y guiones suspendidos durante `E_commit` | D | **no sondeado** (riesgo hipotético, contrato §12.7) |
| BT-52 | «Transacción obsoleta» y «callback tardío» | eventos con token caducado o tras estado terminal descartados; `CANCELLED` declarado al instante sin publicación posterior; controlador o bandera reutilizados entre transacciones; **regresión negativa** sin ninguna guarda: la transacción cancelada publica | D | S0-R3 M12, M14; M13 (negativo, sin token ni comprobación terminal); reutilización **no sondeada** |
| BT-53 | almacén aterrizado en el historial temporal antes de un fallo | el rollback restaura la **línea base temporal** (no el estado actual); estado completo previo | D | S0-R3 M09 |
| BT-54 | porciones y capacidad de respuesta: confirmación larga (decenas de segundos) | ninguna porción supera el presupuesto más una entidad; latencia de un evento del EDT acotada por la porción más larga durante toda la confirmación; **regresión negativa**: confirmación en un solo evento bloquea el EDT todo el tiempo | D | `slice` (porción máx. 114–160 ms; p99 ≤ 152 ms; un solo evento: 9,4 s) |
| BT-55 | estimación y aceptación: lotes pequeños y grandes; documento receptor simple y complejo; aproximaciones previstas | estimación mostrada antes de modificar el documento, con rango e indicación de que no es garantía; Cancelar en el diálogo → `CANCELLED` sin cambios; ninguna duración causa rechazo; nueva petición tras el paso 5 sólo si se supera el límite superior aceptado (DB-32) | U, D | modelo S0-R3 (§11 del informe) |
| BT-56 | recomprobación de quiescencia en el punto de linealización: almacén programado tras la barrera y pendiente al empalmar | bajo el monitor, `isQuiescent()` falso → rollback completo; **regresión negativa** sin recomprobación: el almacén aterriza en el historial final (crece 2) | D | S0-R3 M19, M20 (negativo) |
| BT-57 | historiales no triviales: prefijo de varios estados, estados Redo, cursor intermedio, historial lleno (100) | rollback: comandos, cursor y Redo idénticos; confirmación: objetos del prefijo conservados, Redo eliminado, poda del más antiguo a 100 | D | S0-R3 M16, M17, M18 |
| BT-58 | cancelación durante toda la confirmación: Cancel al principio, a la mitad y al final de las porciones, con documentos previos pequeños y grandes, guardados y modificados | rollback completo (oráculo §0 con observación tardía); «Restaurando el documento…» repintado antes de la restauración; ninguna porción tras la cancelación | D | `slice` (Cancel al 50 % y al 90 % → `diff=[]`; restauración 73 ms – 2,1 s) |
| BT-59 | comportamiento real de Desktop (obligación 7; **primera puerta de la implementación**, DB-34): ventana real con Gráficos, Álgebra y Protocolo visibles, confirmación prolongada | repintado y progreso entre porciones; Cancel atendible; ventana nunca «No responde» durante las porciones; cierre de la ventana y menús bloqueados por la modalidad; coste del refresco final del Protocolo medido y acotado (o dividido); duración de la restauración registrada | D | **no sondeado** (anfitrión sin ventana) |
| BT-60 | objetos provisionales no confirmables (obligación 6, DB-33): durante `CONFIRMING`: intento de Guardar, Exportar, cerrar, Deshacer, guion o API | ninguna acción disponible o todas rechazadas; nada entra en el historial; oyentes y guiones no notificados; diálogo «importación en curso — no confirmada» | D | sonda por tramos (objetos visibles a mitad de lote); bloqueos **no sondeados** |

## 3. Smoke autoral (futuro, con los DXF del autor)

| Id | Ruta | Resultado esperado |
|---|---|---|
| SMK-1 | importar en modo solo referencias | referencias visibles; Undo no las elimina |
| SMK-2 | lote con conversión | construcciones convertidas; informe; un único Undo elimina referencias y construcciones |
| SMK-3 | lote con aproximación activada, `q = 3`, tolerancia propuesta | construcciones aproximadas con «≤ ε estimado»; referencias no aproximables conservadas |
| SMK-4 | Redo tras SMK-3 | todo restaurado con los mismos nombres y referencias |
| SMK-5 | guardar y reabrir tras el lote y tras Undo | estados conservados sin el DXF |
| SMK-6 | estimación, cancelación durante un ajuste, durante la preparación y durante la confirmación | estimación mostrada antes de empezar; documento previo intacto, estado guardado incluido; Cancel disponible mientras se prepara y se confirma; objetos provisionales nunca presentados como confirmados; fase final breve |
| SMK-7 | exportar DXF de referencias tras el lote | las referencias representadas se excluyen por defecto |
| SMK-8 | idioma español e inglés | diálogo, progreso, «Finalizando» e informe localizados |
