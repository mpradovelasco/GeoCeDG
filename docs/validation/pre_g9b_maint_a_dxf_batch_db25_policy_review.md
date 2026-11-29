# PRE-G9B-MAINT-A-DXF-BATCH — revisión conjunta de DB-25a y DB-25b frente a la política autoral de estimación y aceptación

| Campo | Valor |
|---|---|
| Estado | **DETERMINACIÓN CANDIDATA — PENDIENTE DE REVISIÓN AUTORAL.** `selfApproved=false`. No aprueba ni autoriza nada: responde a la solicitud del autor y prepara la revisión 7 de los candidatos normativos |
| Decisión posterior | El mismo día el autor decidió DB-33 («Decisión autoral DB-33», 2026-11-29): **opción A**, visualización progresiva de construcciones provisionales con aislamiento transaccional estricto, demostrado ruta por ruta (no basta bloquear Guardar y Exportar en el menú); cancelación declarada sólo tras restaurar y verificar; nunca se guarda ni exporta un documento parcialmente confirmado; si el aislamiento no puede demostrarse, se presenta una alternativa de visualización, sin degradación silenciosa. Sus condiciones están en el contrato §1.6 y §12.11, la ADR 0046 (decisión 2a), la matriz revisión 6 (BT-59 a BT-63, SMK-9) y el prompt candidato. Las filas de este documento que describen la lectura DB-33 conservan la propuesta anterior a la decisión, más débil en aislamiento; prevalecen los textos citados. DB-33 no autoriza por sí sola la implementación ni la adopción. En la etapa N1 (2026-11-29) el autor decidió además DB-25a (A2-I, condicionada a demostrar el aislamiento), DB-32 y DB-34, ratificó DB-33 y autorizó la adopción condicionada en N2 ([registro N1](pre_g9b_maint_a_dxf_batch_n1_decision_record.md)) |
| Insumo autoral | «GeoCeDG — Revisión de DB-25: política de admisión y duración» (2026-11-29), citado literalmente en §1 |
| Base | rama `phase/pre-g9b-maint-a-dxf-batch-s0-r3`, candidato S0-R3 `80048d93be4b063da10f1119d151d3ad8cbd57b5` |
| Evidencia | S0-R3 (`artifacts/agent/dxf-batch-s0-r3-evidence/`, `SHA256SUMS.txt` `819ba274…53f6`) y su adenda de esta revisión (`SHA256SUMS-addendum-db25.txt`, 8 archivos, SHA-256 `5e2ccd7d2501ea97913bc17453c29bacae775fa307dd67864938113035e7ac34`; misma copia verificada en el checkout principal): sonda de confirmación por porciones con muestreo de la latencia del EDT |
| Documentos afectados | contrato `cedg-dxf-batch-import/v1` revisión 7; ADR 0046 revisión 7; hoja de decisiones revisión 7; matriz revisión 5 (revisión 6 tras DB-33); prompt candidato |

## 1. Política del autor (literal)

> Propongo sustituir el rechazo preventivo basado exclusivamente en un plazo máximo de confirmación por una política de estimación previa y aceptación explícita del usuario.
> La importación DXF automática no tendrá un límite arbitrario de número de referencias, construcciones o tiempo de ejecución adicional a las capacidades y restricciones de seguridad aprobadas.
> Antes de iniciar la operación, GeoCeDG mostrará una estimación de duración basada, al menos, en el número de referencias admitidas, las conversiones exactas, las aproximaciones previstas, los objetos CeDG resultantes y la complejidad del documento receptor.
> La estimación deberá incluir su incertidumbre y no se presentará como una garantía temporal.
> El usuario podrá aceptar o cancelar la operación antes de modificar el documento.
> Se mantienen como obligaciones:
> 1. Los límites de integridad y seguridad de memoria y recursos.
> 2. La atomicidad de cada construcción.
> 3. La continuación tras fallos individuales recuperables.
> 4. Un único Undo/Redo para el lote.
> 5. La cancelación con rollback documental completo.
> 6. La ausencia de estados parciales observables como construcciones confirmadas.
> 7. La comprobación del comportamiento real de Desktop, especialmente durante una confirmación prolongada.
>
> Una duración estimada elevada no será, por sí sola, causa de inadmisión.
> La política no autoriza modificar los presupuestos actuales de R-c ni las precondiciones de las familias geométricas.
> Solicito revisar DB-25a y DB-25b conjuntamente y determinar si la arquitectura A2 satisface esta política o necesita una adaptación focal antes de aprobar su implementación.

## 2. Determinación

**A2, tal como la describe la revisión 6, no satisface la política; necesita una adaptación focal,
no una arquitectura nueva.**

La revisión 6 confirma todo el lote en **un** evento del hilo de eventos (EDT) y acota su duración
rechazando los lotes cuya confirmación prevista supere `T_COMMIT_MAX`. Sin ese rechazo, que la
política suprime, una confirmación aceptada de decenas de segundos bloquea el EDT entero. Medido:
800 referencias confirmadas en un solo evento mantuvieron el EDT bloqueado 9,4 s, con 140
muestras de latencia por encima de 5 s (§4). Durante ese bloqueo no se procesa ningún clic
—Cancel incluido—, la ventana no repinta y Windows la marca «No responde» a los 5 s. Eso
incumple la obligación 5 (la cancelación no puede atenderse mientras dura), la obligación 7 y la
decisión autoral DB-10 («seguir permitiendo cancelación mientras se presente al usuario como
importación en curso»).

**Adaptación focal (A2-I): confirmación incremental por porciones de tiempo.** Todo lo demás de A2
se conserva: preparación fuera del documento, propietarios de identidades, protocolo B1, un único
registro Undo, punto de linealización y rollback por la línea base temporal. Cambian tres cosas:

1. **Estimación y aceptación** antes de modificar el documento, con la incertidumbre del modelo
   calibrado. Ninguna duración es causa de inadmisión.
2. **La confirmación se divide en porciones del EDT** de duración acotada (objetivo 100 ms más una
   entidad). Cancel queda habilitado entre porciones durante toda la confirmación, con rollback
   completo. Sólo la fase final (registro Undo síncrono, recomprobación, empalme, intercambio del
   almacén) es no cancelable, y es breve.
3. **Desaparecen el rechazo por tiempo, el plazo dentro del evento y DB-25b.** Se mantienen los
   límites de memoria y recursos, los presupuestos de R-c y las precondiciones de la familia.

La mecánica por porciones es la alternativa B de S0-R3, que la revisión 6 descartó porque los
estados parciales eran observables. La obligación 6 de la política la hace admisible si los
objetos ya creados durante la confirmación no se presentan **como construcciones confirmadas**.
Esa lectura es del autor y se eleva como **DB-33** (§6).

## 3. Contraste obligación por obligación

| Requisito de la política | A2 revisión 6 | A2-I (adaptada) | Evidencia |
|---|---|---|---|
| sin límite arbitrario de referencias, construcciones o tiempo | **no**: rechazo por `T_COMMIT_MAX`; DB-25b estricto excluía documentos grandes | sí: sólo presupuestos de R-c, límites del lector, precondiciones de la familia y seguridad de memoria | — |
| estimación previa con incertidumbre, sin garantía temporal | no (la predicción servía sólo para rechazar) | sí: diálogo de estimación tras el paso 1, con rango del modelo calibrado; refinado tras el paso 5 | modelo validado fuera de muestra, 0,84–1,20 (S0-R3 §11) |
| aceptar o cancelar antes de modificar el documento | parcial (Cancel durante la preparación) | sí: nada cambia antes de `E_begin`, que sólo corre tras la aceptación | M01–M05 |
| duración elevada no es causa de inadmisión | **no** | sí | — |
| 1. límites de memoria y recursos | sí | sí (admisión por memoria con el heap mínimo calibrado) | `mem1g`, `memdef` |
| 2. atomicidad por construcción | sí | sí: cada entidad se prepara atómicamente y se verifica bit a bit en vivo dentro de su porción | S0 P03; E2X |
| 3. continuación tras fallos recuperables | sí | sí | `MIX` (`RJ`, `NA`) |
| 4. un único Undo/Redo | sí | sí: un registro tras la última porción | M15, M17; sonda de porciones |
| 5. cancelación con rollback completo | sólo hasta el corte; durante la confirmación el EDT está bloqueado | sí: Cancel entre porciones durante toda la confirmación; rollback por la línea base temporal | sonda de porciones (cancelaciones al 50 % y al 90 %), sonda por tramos, M16 |
| 6. sin estados parciales observables como construcciones confirmadas | sí (nada visible hasta el final) | sí con la lectura DB-33: objetos provisionales visibles tras el diálogo modal «importación en curso, no confirmada», fuera del historial Undo, sin Guardar, Exportar, Deshacer ni cerrar, con oyentes y guiones suspendidos | sonda por tramos (objetos visibles a mitad de lote) |
| 7. comportamiento real de Desktop en confirmación prolongada | **no**: bloqueo del EDT de toda la confirmación (9,4 s a 800 referencias) | latencia máxima del EDT 128–301 ms durante confirmaciones de 2,8 a 32 s (anfitrión sin ventana); la ventana real queda como verificación obligatoria (BT-59) | sonda de porciones |
| no modificar presupuestos de R-c ni precondiciones de las familias | sí | sí | — |

## 4. Evidencia nueva: confirmación por porciones (ejecución `slice1`)

`DxfBatchR3SliceProbe`: confirmación de los datos preparados por porciones del EDT con presupuesto
de 100 ms y autocomprobación de persistencia en vivo. Cancelación a una fracción fija con rollback
por la línea base temporal; registro Undo síncrono y empalme tras la última porción. Un hilo
muestreador publica cada 20 ms un evento vacío y mide su latencia de despacho, es decir, la
capacidad de respuesta del EDT. Mismo anfitrión sin ventana que S0-R3 (JVM de 2 GiB).

| Caso | Documento previo | Entidades creadas | Porciones | Porción más larga | Confirmación | Fase final o rollback | Latencia del EDT (p99 / máx.) | Estado |
|---|---|---|---|---|---|---|---|---|
| 800 `P6`, **un solo evento** (control) | 1 objeto | 800 | 1 | 9 381 ms | 9,4 s | final 130 ms | 9 265 / 9 358 ms; 140 muestras > 5 s | confirmado |
| 400 `P6` | 1 | 400 | 27 | 129 ms | 2,8 s | final 77 ms | 128 / 128 ms | confirmado |
| 1 600 `P6` | 1 | 1 600 | 288 | 160 ms | 32,4 s | final 309 ms | 130 / 301 ms | confirmado |
| 1 600 `P6`, Cancel al 90 % | 1 | 1 440 | 211 | 150 ms | 23,3 s | rollback 73 ms | 116 / 127 ms | `diff=[]` |
| 800 `MIX`, Cancel al 50 % | 1 | 340 | 44 | 147 ms | 5,0 s | rollback 39 ms | 132 / 146 ms | `diff=[]` |
| 400 `P6`, Cancel al 50 % | 5 001 | 200 | 25 | 114 ms | 2,7 s | rollback 2 143 ms | 2 087 / 2 118 ms (durante la restauración) | `diff=[]` |
| 200 `P6` | 10 001 | 200 | 45 | 128 ms | 5,2 s | final 187 ms | 152 / 183 ms | confirmado |

Lectura:

- **Capacidad de respuesta.** La porción más larga no supera el presupuesto más una entidad, de
  114 a 160 ms. El EDT atiende eventos en ~50 ms de mediana durante confirmaciones de hasta 32 s.
- **Coste de dividir.** Despreciable: 1 600 referencias tardan 32,4 s con autocomprobación, frente a
  ≈ 27–28 s en un solo evento sin ella (la autocomprobación añade un 10–20 %).
- **Cancelación.** El rollback deja el estado completo en todos los casos cancelados. Lo que dura es
  la recarga del documento **previo**, que bloquea el EDT: 73 ms con un documento casi vacío,
  2,1 s con 5 001 objetos y ≈ 4,3–4,8 s con 10 001 (lo que tarda un Undo de ese documento, S0-R3
  §6.3). Por encima de ≈ 10 000 objetos previos superaría los 5 s: residual R-A (§7).
- **Fase final.** El registro Undo síncrono y el empalme cuestan entre 77 y 309 ms. El refresco
  del Protocolo de construcción en una ventana real no está medido (BT-59).

## 5. Adaptación focal especificada (revisión 7 del contrato)

| Elemento | Revisión 6 | Revisión 7 |
|---|---|---|
| paso 5 | validación global y admisión por tiempo y memoria | validación global, admisión sólo por límites duros y memoria, y **estimación** de duración con incertidumbre |
| aceptación | — | diálogo de estimación tras el paso 1 con el total previsto (preparación + confirmación + fase final, y latencia de Undo/Redo del documento resultante); nueva petición de aceptación sólo si la estimación refinada tras el paso 5 supera el límite superior aceptado (DB-32) |
| paso 6 | `E_cut` + `E_commit` en un evento, con plazo | `E_begin` (token, frescura, barrera, suspensiones), porciones `E_slice` de ≤ 100 ms + una entidad con Cancel entre ellas, `E_final` breve (registro síncrono, recomprobación, punto de linealización, intercambio, reanudación); Cancel → `E_rollback` |
| estados de interfaz | `PROCESSING`, `READY_TO_COMMIT`, `FINALIZING` | `PROCESSING`, `AWAITING_ACCEPTANCE`, `CONFIRMING` (Cancel habilitado), `RESTORING` (tras Cancel o fallo), `FINALIZING` (breve), terminales |
| objetos provisionales | — | visibles tras el diálogo modal «importación en curso — no confirmada»; fuera del historial; Guardar, Exportar, Deshacer, cerrar el documento y API bloqueados; oyentes, guiones, animaciones y Protocolo suspendidos hasta el final (lectura DB-33) |
| frescura | en `E_commit` | en `E_begin`; entre porciones, actividad del historial y almacén sin cambios y token vigente; recomprobación de quiescencia antes del punto de linealización |
| límites | `T_COMMIT_MAX`, plazo, DB-25b | ninguno temporal; presupuesto de porción técnico (100 ms, ajustable en la implementación); memoria (DB-12) |
| causas | `BATCH_COMMIT_BUDGET_EXCEEDED`, `BATCH_RESOURCE_LIMIT_EXCEEDED` por tiempo | se retiran las de tiempo; quedan las de memoria y recursos |
| verificación | BT-35, BT-54, BT-55 | BT-35 (estimación frente a medición), BT-54 (porciones y latencia), BT-55 (aceptación), BT-58 (cancelación a lo largo de toda la confirmación), BT-59 (ventana real), BT-60 (objetos provisionales no confirmables) |

## 6. Decisiones del autor

| Id | Decisión | Opciones | Recomendación |
|---|---|---|---|
| DB-25a | arquitectura | **A2-I** (A2 con confirmación por porciones, §5); A2 en un solo evento sólo con rechazo por tiempo (incompatible con la política) | **A2-I** |
| DB-25b | alcance del límite de «Finalizando» | **superada por la política** (sin rechazo por tiempo; la única fase no cancelable es la final, breve) | cerrar como superada |
| DB-27 | `T_COMMIT_MAX` | **superada**: lo sustituye el presupuesto técnico de porción (100 ms), que no es causa de inadmisión | cerrar como superada |
| DB-32 | momento de la aceptación | A: tras el paso 1 con el total previsto, y nueva petición sólo si la estimación refinada tras el paso 5 supera el límite superior aceptado; B: sólo tras el paso 5 (estimación exacta de la confirmación, pero la preparación ya habrá corrido); C: siempre en ambos | **A** |
| DB-33 | lectura de la obligación 6 | A: objetos provisionales visibles durante la confirmación, no confirmados (tras el diálogo modal, fuera del historial, sin Guardar, Exportar, Deshacer, cerrar ni API, y con oyentes y guiones suspendidos); B: nada visible (vistas desacopladas: lienzo en blanco durante la confirmación y una recarga no cancelable de todas las vistas tras el punto de linealización, de segundos en documentos grandes) | **A**; B reintroduce un bloqueo prolongado al final — **decidida por el autor el 2026-11-29: A con aislamiento estricto** (fila «Decisión posterior») |
| DB-34 | verificación del comportamiento real de Desktop (obligación 7) | A: primera puerta de la implementación (BT-59 en una ventana real, con condición de parada); B: sonda focal previa a la aprobación | **A** |
| DB-28 | aviso sobre el documento resultante | se integra en la estimación: latencia prevista de cada Undo/Redo posterior | integrar |

DB-1, DB-2, DB-17, DB-6, DB-12, DB-23, DB-29 y las de interfaz y verificación siguen como en la
revisión 6 de la hoja.

## 7. Límites y riesgos remanentes

| Id | Contenido |
|---|---|
| R-A | la restauración tras Cancel o fallo es una recarga del documento previo que bloquea el EDT: 2,1 s con 5 001 objetos, ≈ 4,5 s con 10 001, más por encima. Es el mismo coste de un Undo de ese documento. La interfaz debe pasar a «Restaurando el documento…» y repintar **antes** de empezar. Con documentos previos de más de ≈ 10 000 objetos superará los 5 s (Windows marcaría «No responde»). Mitigación posible, no sondeada: retirada inversa por porciones con verificación del XML y recarga nativa como respaldo |
| R-B | todo medido sin ventana: el pintado por porción, el refresco final del Protocolo y la modalidad real (bloqueo del cierre de ventana) deben verificarse en una ventana real (BT-59, DB-34) |
| R-C | la estimación de la preparación depende de cómo se aloje el anfitrión auxiliar (vacío o renovado entre entidades), sin calibrar todavía; la incertidumbre que se muestre debe incluirla |
| R-D | durante una confirmación larga los objetos provisionales están en el documento en memoria; un fallo del proceso los perdería sin tocar el archivo en disco, que no se guarda durante la operación |
| R-E | los riesgos residuales de S0-R3 siguen vigentes (almacén caduco con excepción, campos no comparados, metadatos no sondeados, composición de documentos) |

## 8. Resultado

Con la adaptación A2-I, la arquitectura satisface la política en todos sus puntos verificables con
la evidencia disponible. La única verificación pendiente es la de la obligación 7 en una ventana
real, prevista como primera puerta de la implementación (DB-34). La revisión 7 de los candidatos
normativos incorpora la adaptación. Nada queda adoptado: la adopción sigue requiriendo DB-1, DB-2,
DB-17, DB-25a, DB-32 y DB-34 (DB-33 la decidió el autor después de esta revisión: opción A con aislamiento estricto).
