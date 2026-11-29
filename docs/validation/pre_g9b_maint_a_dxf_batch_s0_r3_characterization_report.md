# PRE-G9B-MAINT-A-DXF-BATCH-S0-R3 — caracterización transaccional y preparación del cierre normativo de DXF-BATCH

| Campo | Valor |
|---|---|
| Estado | **`DXF-BATCH-S0-R3 — CHARACTERIZATION COMPLETE WITH UNRESOLVED GATE`**; **`DXF-BATCH — BLOCKED ON DB-25`**, ahora **decidible** sobre la evidencia S0-R3 (recomendación DB-25a: A2 + C; puerta no resuelta DB-25b: alcance del límite de la fase no cancelable «Finalizando» frente a la restauración del documento previo, §12.9 del contrato). `selfApproved=false`. Ni aprobación ni autorización. Ningún `PASS — AUTHOR APPROVED` |
| Autorización | instrucción autoral «GeoCeDG — PRE-G9B-MAINT-A-DXF-BATCH-S0-R3» (2026-11-29): incremento focal de caracterización, investigación técnica y preparación normativa; sin implementación productiva |
| Rama y worktree | `phase/pre-g9b-maint-a-dxf-batch-s0-r3`, worktree `GeoCeDG-wt-maint-dxf-batch-s0-r3` (nuevo; los demás intactos) |
| Base de caracterización | `a494e1286d2d83bf16ca3c724ac30522abf94f0f` (árbol `83f74bdecd4e1125b4254503a368addb34c93007`): fusión local no publicada de `main` `a59f1faf` en `b8d969ba`; código de producto = `main` |
| Cambios de producto | **ninguno** (sondas sólo en el scratchpad; `git status` del worktree limpio tras cada ejecución) |
| Evidencia | `artifacts/agent/dxf-batch-s0-r3-evidence/` (§20) |
| Documentos revisados | contrato `cedg-dxf-batch-import/v1` revisión 6 (`BLOCKED ON DB-25`, decidible); ADR 0046 revisión 6; hoja DB revisión 6; matriz revisión 4; prompt candidato; informe S0 (nota R3) |

> **Adenda (2026-11-29, posterior a este informe).** La política autoral «Revisión de DB-25: política
> de admisión y duración» sustituye el rechazo por tiempo por una estimación con aceptación
> explícita. La [revisión conjunta de DB-25a y DB-25b](pre_g9b_maint_a_dxf_batch_db25_policy_review.md)
> determina que A2 necesitaba una adaptación focal (confirmación por porciones con Cancel entre
> ellas, A2-I), la caracteriza con una sonda nueva (latencia del EDT p99 ≤ 152 ms durante
> confirmaciones de hasta 32 s, frente a 9,4 s de bloqueo para 800 referencias en un solo evento) y
> lleva el contrato a la revisión 7, `READY FOR AUTHOR ADOPTION`. DB-25b y DB-27 quedan superadas.
> El estado de salida de S0-R3 que figura abajo describe el momento de este informe.

## 0. Resumen

0. **Estado de salida.** La comparación de arquitecturas queda establecida y DB-25 es decidible; la
   adopción sigue bloqueada porque la serialización fija y la restauración del documento previo
   (1,8–1,9 s con 5 001 objetos; 4,3–4,8 s con 10 001) no las acorta el plazo, y si el presupuesto de
   «Finalizando» debe cubrirlas es una elección del autor (DB-25b) que la evidencia mide y no puede
   tomar. La auditoría independiente (§19) llevó a este estado y a cuatro sondas de seguimiento.
1. **La ruta de confirmación de las revisiones 3–5 (recarga de la construcción completa de una
   copia auxiliar) es exacta pero no viable como ruta general**: es imposible en documentos con
   disposición de controles (la copia se rechaza con `ControlLayoutException CU8_LAYOUT_CONTEXT`),
   recrea todos los objetos preexistentes y cuesta lo que el documento entero (2,1–2,8 s para 1–10
   referencias en un documento de 5 001 objetos; 4,7 s en uno de 10 001).
2. **La creación directa de lo preparado en el documento vivo dentro de un único evento EDT es
   exacta**: curvas definidas y `APPLICABLE` de 1 a 2 400 referencias y, extremo a extremo (salida
   del paso 4 frente a los objetos vivos), cero discrepancias de bits de datos, digest y bloque
   hasta 800 `P6`, 400 `MIX` y en un documento preexistente; conserva intactos los objetos previos (también la disposición de controles y
   los estados nativos), y cuesta lo que el lote en ese documento: 0,27 / 0,66 / 2,0 s a 100 / 200 /
   400 referencias `P6` en un documento casi vacío, 0,33 s para 10 referencias en uno de 5 001
   objetos. La autocomprobación de persistencia repetida en los objetos vivos añade un 10–20 %.
3. **La cancelación restaura el estado previo en todos los momentos pedidos**, para los campos que
   compara el oráculo (antes y durante la preparación, durante el cálculo, antes del corte, en la
   frontera, con almacenes Undo pendientes o tardíos, en documentos guardados y modificados), con
   observación tardía tras unir los hilos de almacén, y con **controles negativos** que muestran por
   qué cada pieza del protocolo es necesaria: sin línea base de cierre resucitan 85 huérfanos; sin
   ninguna guarda de eventos caducos una transacción cancelada publica después;
   sin recomprobación de quiescencia justo antes del punto de linealización un almacén pendiente
   aterriza en el historial final (M20); también con historiales de varios estados, Redo y
   capacidad llena (M16–M18).
4. **La confirmación incremental por tramos (B)** acota cada bloque EDT pero hace **observables**
   los estados parciales (curvas dibujadas a mitad de lote, o lienzo en blanco y reacople de 1,3 s)
   y no reduce el trabajo total. **C** sola no es transacción.
5. **Recomendación (DB-25a): A2 + C** — preparación fuera del documento, confirmación por creación
   directa en un evento con corte visible («Finalizando»), token de transacción, admisión previa por
   tiempo y memoria predichos y plazo dentro del evento con rollback completo. La brevedad no es una
   garantía de tiempo real: es un presupuesto `T_COMMIT_MAX` del autor (DB-27) que la admisión y el
   plazo hacen cumplir, con el alcance que fije DB-25b.
6. `N = Σ(c_i + 4)` es **exacta** para todas las clases; el documento retiene ≈ 4,5 KiB de heap por
   objeto y con 1 GiB todas las rutas terminaron hasta 32 000 objetos; el modelo de admisión ajustado
   en dos pasadas predijo la tercera con cociente 0,84–1,20; no hay ninguna afirmación de
   complejidad (pendientes log-log empíricas 1,3 → 2,1 para la confirmación recomendada entre
   1 000 y 24 000 objetos).

## 1. Reconstrucción de Git y de las autoridades

| Elemento | Identidad verificada |
|---|---|
| `main` publicado (local = `origin/main`) | `a59f1faf12f900405c64209f719496c33b41dae1`, árbol `80a929abf034760c3332be54534263c0d984b15e`; worktree principal limpio |
| Candidato DXF-BATCH-N0/S0 revisado | `b8d969bab5eafbf88b11efb0e335d4e7eb6b82d7`, árbol `2bf60e5c5be3b19c296749d48129bf74764ff705`, rama `phase/pre-g9b-maint-a-dxf-batch-n0-s0`, worktree `GeoCeDG-wt-maint-dxf-batch-n0-s0` limpio; base `5a14f806e29244fe68611d87353620731dac27b3`; cuatro commits sobre la base (`3529ce965`, `2743d4040`, `7bbc8661`, `b8d969ba`), seis documentos |
| Rama S0-R3 (nueva) | `phase/pre-g9b-maint-a-dxf-batch-s0-r3` desde `b8d969ba`; fusión local de `main` `a59f1faf` → `a494e1286d2d83bf16ca3c724ac30522abf94f0f` (árbol `83f74bdecd4e1125b4254503a368addb34c93007`), que difiere de `main` exactamente en los seis documentos DXF-BATCH. Motivo: caracterizar el producto publicado (INTEROP + UX-R1, con las enmiendas focales aprobadas de R-c y de `dxf-spline-approximation/v1`); `main` cambió entre `5a14f806` y `a59f1faf` código Desktop de DXF (`AppGeoCeDG`, `GeoCeDGDxfReferenceImport`, `GeoCeDGDxfExportController`) |
| Worktrees tras la limpieza global | principal (`main`), DXF-BATCH N0/S0 (`b8d969ba`), integración de la puerta A (`9970efd4`), roadmap 1.2.3 (`f2d61a74`), dos de CU7 (Codex, `Documents\ChatGPT\…`, no tocados); más el nuevo de S0-R3 |
| Ramas intactas | `phase/pre-g9b-maint-a-dxf-batch-n0-s0`, `integration/pre-g9b-maint-gate-a`, `phase/pre-g9b-maint-roadmap-1-2-3`, CU7; ningún push |
| Producto | versión `1.2.2`; objetivo `1.2.3`; G9B `DESIGNED — NOT AUTHORIZED`; el roadmap de `main` (registro del 2026-11-29) mantiene «DXF-BATCH bloqueado por DB-25» |

Autoridades leídas del disco: `AGENTS.md` completo; `CLAUDE.md`; prompts canónicos de gobernanza y
verificación; roadmap (`main` y rama 1.2.3); contrato candidato rev. 5; ADR 0046 rev. 5; informe S0
con R2; matriz BT-1..50; hoja DB-1..26; `cedg-reference-store/v1` (incluido el registro C-4/AD-5);
código real de `UndoManager`, `UndoManagerD`, `GeoCeDGUndoManager`, `GeoCeDGExpertSaveState`,
`DxfReferenceConversionService`, `DxfConversionOffer`, `BSplineParamLsq`, `MyXMLio`, `Construction`
y de la familia `BSpline`. El informe de resolución focal de la puerta A está en la rama de
integración (`9970efd4`); sus decisiones están citadas en el contrato §1.3.

**Evidencia previa autenticada antes de reutilizarla:** S0 `artifacts/agent/dxf-batch-s0-evidence/`
— `SHA256SUMS.txt` (`a1c3094e…7764`) verifica 21/21 y `SHA256SUMS-addendum.txt` (`57f62909…1df3`)
verifica `logs/cleanup-compile.log`; S0-R2 `artifacts/agent/dxf-batch-s0-r2-evidence/` —
`SHA256SUMS.txt` (`58b00561…c550`) verifica 30/30; cero discrepancias. Se usaron como referencia
de diseño de las sondas y, en un caso, como evidencia citada (S0 P04c: cancelación dentro de un
ajuste en una consulta del monitor); todas las demás cifras de este informe son mediciones S0-R3.

## 2. Estado original de DB-25

En la revisión 5 el contrato estaba `NORMATIVE CANDIDATE — BLOCKED ON EXPLICIT ARCHITECTURAL
DECISION`: la ruta exacta conocida (recarga de la construcción completa de una copia auxiliar del
documento vivo) sólo estaba demostrada con **una** referencia; las cifras a escala de S0-R2
(0,23–20,5 s para 525–21 000 objetos) recargaban un estado con curvas **indefinidas** y omitían la
línea base temporal, la frescura, el registro Undo a tamaño de lote y el refresco: eran cotas
inferiores; el protocolo B1 estaba demostrado sobre un modelo de sonda en documento simple; quién
acuña etiquetas e identidades estaba abierto; la memoria fallaba a 42 000 objetos con 512 MiB. La
decisión mínima ofrecía D-a (presupuesto y límite), D-b (incremental) y D-c (esta caracterización),
con recomendación D-c primero.

## 3. Arquitectura real del ciclo documental (código de `a494e128`)

Mapa leído en el código por dos análisis de sólo lectura y verificado por muestreo por el
coordinador (✓ = cita comprobada en disco). Rutas relativas a `source/`.

### 3.1 Registro Undo (Desktop)

| Paso | Hilo | Código |
|---|---|---|
| `AppD.storeUndoInfo` → `Kernel.storeUndoInfo` (sólo si `undoActive`) → `Construction.storeUndoInfo` | llamador | `AppD:3845-3849`, `Kernel:4338-4342` ✓ |
| captura del XML completo (`captureUndoXML`, con plantilla nativa si la hay) | llamador | `UndoManager:296-305`, `GeoCeDGUndoManager:328-335` |
| contabilidad (`historyActivity++`, `pending++`) y **un hilo nuevo por almacén**, sin número de secuencia | llamador | `GeoCeDGUndoManager:510-526` ✓, `UndoManagerD:66-78` |
| cuerpo `doStoreUndoInfo`, `synchronized`: **primero `createUndoState`** (archivo temporal), **después** la generación; caduco → `delete()` y `return` sin `onStoreUndo`; vigente → alta, poda de Redo, `notifyUnsaved` si hay más de un estado; una excepción se registra y **sí** ejecuta `onStoreUndo` (`GeoCeDGUndoManager`: `degraded=true`) | almacén | `UndoManagerD:86-108` ✓, `GeoCeDGUndoManager:573-591` |
| línea base: `prepareUndoBaseline` (serializa en el llamador) y `commitUndoBaseline` (`synchronized`: vacía la lista sin borrar, añade la línea base, **generación +1**; `pending=0`, `degraded=false`, `epoch++`) | llamador | `UndoManagerD:194-223`, `GeoCeDGUndoManager:546-558` ✓ |
| `detach()`/`attach()`: apartan y reinstalan los objetos de comando originales; **no** avanzan la generación; `attach` dispara `informListener`, que puede marcar «modificado» | llamador | `GeoCeDGUndoManager:647-681` ✓, `GeoCeDGExpertSaveState:101-108` ✓ |
| capacidad 100 estados; la poda quita el Redo y como mucho un estado antiguo; `attach` no poda | — | `UndoManager:49-52`, `374-406` |

**Precedente de producto:** Insertar archivo ya es una transacción compuesta con comprobación de
quiescencia, línea base temporal, almacén propio identificado por XML, empalme «prefijo + propio» y
línea base de cierre antes de `attach` (`GeoCeDGDocumentInsertion:1736-1777`, `2059-2081`,
`2357-2386`).

### 3.2 Carga Undo/Redo y recarga completa

`UndoCommand.undo/redo` → `UndoManagerD.loadUndoInfo` → lector nativo o `readZipFromMemory` →
`doParseXML(clear=true)`: serializa el documento entero para su propio rollback, desacopla vistas,
vacía la construcción y el registro espacial, analiza, `updateConstruction`, reacopla vistas; todas
las instancias son nuevas; todo en el hilo llamador. Restaura etiquetas y tokens espaciales
idénticos (`NATIVE_OR_UNDO_RESTORE`), la selección por nombre y el UUID de la cabecera; **no** toca
la bandera de guardado, el archivo actual ni el almacén de referencias (fuera del estado Undo).

`MyXMLio.processXMLString` (ruta genérica) **rechaza XML con disposición de controles**
(`rejectControlLayoutInGenericXml`) y **reinicia el UUID** (`MyXMLio:214-230` ✓); en modo de
adición, un fragmento con identidad espacial se rechaza (`GENERIC_MERGE_FORBIDDEN`) y uno sin ella
deja la curva indefinida; el portapapeles acepta la identidad pero la **reacuña**.

### 3.3 Estado guardado/modificado

Campo `App.isSaved`; `isSaved()` también es verdadero sin contenido relevante. Undo/Redo no lo
cambian; lo cambian el almacén asíncrono (`notifyUnsaved`), `informListener` vía
`GeoCeDGExpertSaveState`, las operaciones del almacén de referencias (`addAll`, `rename`,
`setVisible`, `remove`; **no** `install`) y el rollback de la operación manual A-DXF1.
`App.setUndoActive(true)` reinicia el historial y marca «guardado»; la transacción usa
`Kernel.setUndoActive`.

### 3.4 Eventos, EDT y tareas diferidas

Sin aserciones de EDT en el núcleo ni en los gestores Undo; Insertar archivo exige el EDT. Un
diálogo modal bombea el EDT: entre preparación y confirmación pueden correr guiones de clic,
temporizadores (animaciones, reproducción del protocolo, zoom animado que llama `storeUndoInfo`) y
oyentes. La única tarea con efecto tardío sobre el historial es el hilo del almacén Undo; los
oyentes `STOREUNDO` corren en ese hilo, bajo el monitor. No hay autoguardado en Desktop; el
registro espacial no publica de forma asíncrona. `Kernel.setNotifyViewsActive(false)` vacía todas
las vistas (lienzo en blanco) y al reactivarlo vuelve a añadir todos los objetos;
`setNotifyConstructionProtocolViewAboutAddRemoveActive` es sólo una bandera.

### 3.5 Creación por la ruta R2 y términos de coste

Por entidad, `DxfReferenceConversionService.create`: captura del **XML completo** de la
construcción (para su rollback), `c` puntos con `getIndexLabel("P")` (búsqueda desde n = 1 en cada
llamada, `Construction:4150-4165` ✓), lista de nudos, comando `BSpline` (promueve la lista de
puntos y el número de grado y crea la curva por `LocusV2PublicOperations.createBSpline`, que
publica la identidad espacial con `publishBatch`, que reconstruye y serializa todos los registros),
bloque, autocomprobación en un `MacroKernel` aislado, `storeUndoInfo`. Los términos que crecen con
el documento son la captura de XML por entidad, la búsqueda de etiquetas y la publicación por curva;
el Protocolo de construcción añade un término dominante si está notificado (§6.4).

## 4. Propietarios de las identidades

| Identidad | Quién la acuña | Cuándo | Cuándo se publica | Cancelación antes / después de acuñarla | Conservación en Redo | Publicación tardía de obsoletos |
|---|---|---|---|---|---|---|
| id de referencia (`DxfReferenceId`, 128 bits aleatorios) | orquestación del lote, `DxfReferenceId.mint` contra el almacén vivo ∪ ids retenidos por compañeros de Redo | paso 2, hilo de trabajo | intercambio del almacén candidato en `E_commit`, tras el punto de linealización | antes: nada; después y antes de publicar: se descarta (nunca estuvo en el almacén vivo) | el compañero retiene registro e índice; Redo reinserta los **mismos** ids; Redo rechazado si un id está ocupado (DB-6) | el almacén candidato sólo se instala en `E_commit`, tras token y corte |
| etiqueta de objeto | `Construction.getIndexLabel` del documento **vivo** (determinista; deriva de la tabla de etiquetas) | dentro de `E_commit` | al etiquetar el objeto | el rollback recarga la línea base temporal | el estado Undo del lote las contiene; Redo las recarga idénticas (M15 `sameCurveLabels=true`) | no depende de la copia ni de la frescura de la construcción |
| identidad espacial (`PersistentGeoId`) | `SpatialIdentityRegistry` del documento vivo (fuente de tokens propia; rechaza tokens ya emitidos) | reservada al crear, publicada por `publishBatch` dentro de `E_commit` | publicación del registro (no asíncrona) | tokens de un intento revertido quedan retirados y no se reemiten | Undo/Redo/reapertura restauran los **mismos** tokens | como la etiqueta |
| `referenceId` del bloque | no se acuña: copia del id de referencia | al adjuntar el bloque en `E_commit` | con la construcción | — | en el XML de la construcción | — |
| UUID del documento | sin cambio por el lote (lo reinicia todo `processXMLString` genérico, que el lote no usa) | — | — | capturado al empezar `E_commit`, restaurado en el rollback | la carga Undo lo toma de la cabecera | — |
| comando Undo del lote | el gestor Undo (objeto Java) | `E_commit`, almacén síncrono en el historial temporal | punto de linealización (empalme bajo el monitor) | antes del LP: se borra con el historial temporal | es el propio comando | el lote no crea ninguna tarea asíncrona propia |

Etiquetas e identidades acuñadas en el anfitrión auxiliar del paso 4 son desechables. Ninguna
identidad se infiere de etiquetas, orden, coordenadas, datos o proximidad. Ninguna autoridad
geométrica se asigna a las referencias.

## 5. Experimentos reproducibles

### 5.1 Método

- **Sondas JUnit de laboratorio** compiladas contra el worktree S0-R3 mediante un *init script*
  que añade el directorio de sondas del scratchpad al conjunto de pruebas Desktop y reenvía las
  propiedades `s0r3.*` y el heap a la JVM de pruebas; ninguna sonda en una ruta versionada.
- **Anfitrión**: `AppGeoCeDG` embebido (`G9U1TestApp`, `JPanel` sin ventana) con sus vistas reales
  (Gráficos, Álgebra, Protocolo de construcción) y el `GeoCeDGUndoManager` **real** sustituido por
  una subclase de sonda que sólo añade `storeSynchronously` (miembros `protected` heredados). Toda
  confirmación, Undo, Redo y rollback corre en el EDT (`invokeAndWait`); la preparación, en el hilo
  de la prueba o en un hilo de trabajo (sondas de cancelación).
- **Rutas**: **E1** (preparación en una copia auxiliar por `processXMLString` del XML completo con
  el servicio A-DXF1 real; confirmación por recarga de la construcción completa del auxiliar);
  **E2L** (preparación pura; confirmación por creación directa de los objetos de la ruta R2 en el
  vivo dentro del evento, sin captura de XML por entidad ni autocomprobación del servicio); **E2LS**
  (E2L con la autocomprobación de persistencia en los objetos vivos); **E2X** (extremo a extremo:
  preparación en el anfitrión auxiliar, creación en vivo con autocomprobación y comparación de la
  huella sin etiquetas —bits de datos, digest, XML del contrato con el bloque— contra la salida del
  paso 4); **E2S** (el servicio A-DXF1
  tal cual en el vivo); **E2D** (E2L con plazo dentro del evento y rollback si se supera); **E1F**
  (control negativo: fragmento por el portapapeles, curvas indefinidas); **RB** (E1 aplicada y
  revertida); **D-b** (E2L por tramos, un evento por tramo, Cancel entre tramos). En toda
  confirmación: corte, frescura, barrera de generación, aplicación, verificación (definida,
  `APPLICABLE`, digest bit a bit cuando hay referencia preparada), comando del lote síncrono en el
  historial temporal verificado `[línea base, lote]`, empalme bajo el monitor, intercambio del
  almacén; Protocolo de construcción suprimido salvo `cp=on`. El total medido del evento incluye la
  instantánea de estado de la propia sonda (+29 a +177 ms) y va precedido de un `System.gc()`
  explícito. En E2L la verificación es «definida y `APPLICABLE`» más la igualdad del XML en Undo y
  Redo; la comparación bit a bit contra lo preparado es la de E1 (digests) y la de E2X (huella).
- **Corpus** determinista (semilla por entidad), clases verificadas por la sonda de corpus:
  `P` polinómica (conversión exacta), `EW` racional de pesos iguales (conversión exacta), `RA`
  racional de pesos distintos (aproximación con éxito, 56–98 puntos de control con `q = 3`), `RJ`
  racional de pesos extremos (aproximación **rechazada por tolerancia**,
  `TOLERANCE_NOT_REACHED_POINT_LIMIT`), `NA` más de 128 puntos y muchos tramos (oferta `NONE`).
  Mezclas: `P6` (todas `P`, grado 3, 6 puntos, comparable con S0-R2) y `MIX` (por cada 20: 10
  `P(3,6)`, 2 `P(5,24)`, 1 `P(3,96)`, 2 `EW(3,12)`, 2 `RA(2,8)`, 1 `RJ(3,100)`, 2 `NA(3,200)`).
  Documentos: casi vacío (un punto); **preexistente** de 5 001 objetos (1 000 referencias + 500
  construcciones) y de 10 001 (2 000 + 1 000); con disposición de controles, cadena nativa de punto
  sobre camino, título y selección (sonda de estado). Ninguna aproximación del corpus fue costosa
  (máximo 18 ms por entidad); la granularidad de cancelación dentro de un ajuste se toma de S0 P04c.
- **Medidas** por experimento: tiempo, recolecciones (recuento/ms) y suma de picos de los pools de
  heap por fase; heap vivo tras dos `System.gc()` entre fases; objetos y curvas; verificación;
  Undo y Redo del lote con igualdad del XML de construcción; persistencia (guardar, reabrir en un
  anfitrión nuevo, comparar etiquetas, digests, `referenceId`, referencias y huérfanos); entorno.
- **Repeticiones**: pasadas A, B y C, cada una en una JVM nueva, con dos experimentos de
  calentamiento descartados, ejecutadas **solas** en la estación (carga previa medida: CPU 3 %).
- **Condiciones de parada**: heap explícito (2 GiB; 1 GiB para el techo; 8 150 MiB = 25 % de la RAM,
  la ergonomía por defecto del producto en esta estación); vigilante del host (memoria física libre
  < 2,5 GiB o *commit* libre < 4 GiB → se mata la JVM de pruebas); el experimento de crecimiento
  rápido `E2L:P6:400:A:cp=on` (el caso de 50 referencias ya medía 31,9 s) se detuvo a mano y se registró
  (`logs/scaleA.stop-note.txt`).

### 5.2 Entorno

Estación Windows 11 Pro, 24 procesadores lógicos, 32 602 MiB de RAM; JVM de pruebas OpenJDK 17.0.10,
G1; Gradle con *init script*; commit `a494e1286d…`. El producto empaquetado usa su propio runtime
(sin `-Xmx` en `packaging/windows/package.yml`: ergonomía por defecto); las cifras de la JVM de
pruebas no son las del producto empaquetado (limitación, §12).

### 5.3 Reproducción

Desde el worktree, con las fuentes de sonda y el *init script* conservados en la evidencia (§20):

```powershell
.\gradlew.bat :desktop:desktop:test --tests org.geocedg.desktop.DxfBatchR3ScaleProbe --init-script <evidencia>\probe-init.gradle --console=plain -Ds0r3.commit=<sha> -Ds0r3.heap=2g -Ds0r3.file=R3-scale-X "-Ds0r3.experiments=E1:P6:200:X#E2L:P6:200:X"
```

Las listas exactas de experimentos de cada pasada están en `passes.ps1` y en la línea `ENV` de cada
archivo de evidencia; el agregado (`aggregate.ps1`) y el ajuste del modelo (`fit-model*.ps1`) se
conservan junto a los datos brutos.

## 6. Datos de tiempo y memoria

### 6.1 Corpus y recuento

| Clase | Oferta y desenlace | Puntos de control del resultado | Coste de cálculo por entidad |
|---|---|---|---|
| `P` (grado 3–7, 6–128 puntos) | `CONVERT` → `CONVERTED` | los del registro | < 1 ms |
| `EW` | `CONVERT` → `CONVERTED` | los del registro | < 1 ms |
| `RA(2,8)`, `RA(3,24)` | `APPROXIMATE` → `APPROXIMATED` (4–5 rondas) | 56 / 98 | 2–18 ms |
| `RJ`, `RA` de muchos tramos | `APPROXIMATE` → `KEPT_AFTER_FAILURE` (`TOLERANCE_NOT_REACHED_POINT_LIMIT`; `INITIAL_KNOTS_EXCEED_POINT_LIMIT` para `RJ(2,120)`) | — | ≤ 5 ms |
| `NA`, `P` de 200 puntos | `NONE` → `KEPT_NOT_CONVERTIBLE` | — | < 1 ms |

`N_b = Σ(c_i + 4)` coincide **exactamente** con los objetos creados en todas las ejecuciones (p. ej.
800 `P6` → 8 000; 20 `MIX` → 408 = 10·10 + 2·28 + 100 + 2·16 + 2·60).

### 6.2 Confirmación en documento casi vacío (medianas; A+B+C)

`E_commit` total del evento (incluye barrera, registro Undo síncrono, empalme e intercambio).
Ejecuciones por celda: tres JVM (A, B, C) para 50–800 referencias de E1 y E2L; dos para 1 600 y para
E2LS; una para 1, 10, 2 400 y E2S.

| Referencias `P6` (objetos) | E1 recarga completa | E2L creación directa | E2LS (+ autocomprobación) | E2S servicio tal cual | Redo del resultado |
|---|---|---|---|---|---|
| 1 (10) | 16 ms | 7 ms | — | 11 ms | 12 ms |
| 10 (100) | 48 ms | 31 ms | — | 36 ms | 42 ms |
| 50 (500) | 0,22 s | 0,12 s | 0,14 s | 0,20 s | 0,17–0,21 s |
| 100 (1 000) | 0,35 s | 0,27 s | — | 0,42 s | 0,33 s |
| 200 (2 000) | 0,69 s | 0,66 s | 0,80 s | 1,2 s | 0,67 s |
| 400 (4 000) | 1,45 s | 2,0–2,1 s | 2,3 s | 4,0 s | 1,4–1,5 s |
| 800 (8 000) | 3,3 s | 7,1 s | — | 14,2 s | 3,2–3,5 s |
| 1 600 (16 000) | 8,5–8,8 s | 27,0–28,0 s | — | — | 8,4–9,3 s |
| 2 400 (24 000) | 16,4 s | 63,8 s | — | — | 16,9–18,3 s |

| Referencias `MIX` (objetos) | E1 | E2L | Redo |
|---|---|---|---|
| 50 (916) | 0,37 s | 0,19 s | 0,29 s |
| 100 (2 040) | 0,66 s | 0,45 s | 0,65 s |
| 200 (4 080) | 1,36 s | 1,25 s | 1,3–1,4 s |
| 400 (8 160) | 3,3 s | 3,9 s | 3,1–3,4 s |
| 800 (16 320) | 8,4 s | 14,8 s | 8,3–9,2 s |
| 1 600 (32 640) | 26,8 s | 65,4 s | 26–31 s |

Dispersión entre JVM: típicamente 1–5 % (p. ej. E1 400 `P6` 1 446–1 458 ms; E2L 400 `P6`
1 977–2 089 ms); los tamaños pequeños tienen dispersión relativa mayor (E1 50 `P6` 171–284 ms).
Recolecciones durante la confirmación ≤ 1,7 % del tiempo (E2L 1 600: 333 recolecciones, 462 ms
de 27 s): el coste es trabajo de CPU, no presión de heap.

### 6.3 Documentos preexistentes

| Documento previo | Referencias | E1 | E2L | Undo del lote | Redo |
|---|---|---|---|---|---|
| 5 001 objetos | 1 | 2,05 s | 0,21 s | 1,8–1,9 s | 1,9–2,1 s |
| 5 001 | 10 | 2,1–2,8 s | 0,33 s | 1,9–2,4 s | 2,0–2,2 s |
| 5 001 | 50 | 2,27 s | 0,76 s | 1,8–2,0 s | 2,2–2,3 s |
| 5 001 | 200 | 2,95–3,04 s | 2,6–2,7 s | 1,8–2,0 s | 2,9–3,2 s |
| 10 001 | 10 | 4,7 s | 0,59 s | 4,4–4,8 s | 4,9–5,1 s |
| 10 001 | 50 | 4,9 s | 1,5 s | 4,3–4,8 s | 5,1–5,5 s |

En el documento de 5 001 objetos, la barrera (línea base temporal) cuesta 72–83 ms y el registro
Undo síncrono 73–108 ms; en el de 10 001, 142–153 ms cada uno: son serializaciones del documento
(≈ 15 µs por objeto). El Undo/Redo de cualquier paso en esos documentos ya cuesta segundos: es la
recarga completa propia de GeoGebra, independiente del lote.

### 6.4 Términos de coste

| Variante | 50 referencias `P6` |
|---|---|
| E2L, Protocolo suprimido | 0,12 s |
| E2L, Protocolo notificado (`cp=on`) | **31,9 s** (un solo tamaño medido; el de 400 se detuvo) |
| E1, Protocolo notificado | 0,18 s (la recarga desacopla las vistas) |

Pendientes log-log empíricas de la confirmación frente a los objetos del documento resultante
(entre tamaños consecutivos, ≥ 1 000 objetos; agregado A+B+C): E1 `P6` 1,00 → 1,57; E1 `MIX`
1,05 → 1,66; E2L `P6` 1,28 → 2,08; E2L `MIX` 1,44 → 2,11; preparación en copia 1,52 → 2,09; Redo
1,02 → 1,76. No se afirma ninguna complejidad.

### 6.4b Extremo a extremo (E2X, ejecución `correct2`)

| Caso | Curvas comparadas | Discrepancias de huella | `E_commit` (con autocomprobación en vivo) |
|---|---|---|---|
| 50 / 200 / 800 `P6` | 50 / 200 / 800 | 0 / 0 / 0 | 0,13 / 0,77 / 7,5 s |
| 50 / 200 / 400 `MIX` (con 4 / 20 / 40 aproximaciones) | 44 / 170 / 340 | 0 / 0 / 0 | 0,19 / 1,28 / 4,04 s |
| 200 `P6` en documento de 5 001 objetos | 200 | 0 | 2,74 s |

Undo y Redo restauraron el XML de construcción previo y confirmado en todos los casos.

### 6.5 Plazo dentro del evento (E2D, pasada C)

| Caso | `T_COMMIT_MAX` | Entidades creadas al vencer | Creación | Rollback | Evento EDT total | Estado completo |
|---|---|---|---|---|---|---|
| 100 `P6`, documento casi vacío | 1 s | 100 (no vence) | 0,23 s | — | 0,27 s | confirmado |
| 1 600 `P6`, casi vacío | 1 s | 268 | 1,006 s | 22 ms | 1,03 s | `declaredDiff=[]`, `settledDiff=[]` |
| 800 `MIX`, casi vacío | 1 s | 152 | 1,009 s | 20 ms | 1,03 s | `[]`, `[]` |
| 400 `P6`, documento de 5 001 objetos | 1 s | 87 | 1,001 s | 1,835 s | 2,93 s | `[]`, `[]` |
| 1 600 `P6`, casi vacío | 2 s | 409 | 2,001 s | 18 ms | 2,02 s | `[]`, `[]` |

El bloque EDT queda acotado por `T_COMMIT_MAX` + una entidad + la restauración del documento
previo, que es el coste de un Undo ordinario de ese documento.

### 6.6 Preparación (pasos 1–4, cancelable)

| Referencias `P6` | lectura | cálculo | copia auxiliar | creación en el auxiliar (servicio) | máx. por entidad |
|---|---|---|---|---|---|
| 50 | < 1 ms | < 1 ms | 0,26–0,52 s | 0,13 s | 5–43 ms |
| 200 | 6–13 ms | < 1 ms | 0,27–0,32 s | 0,86 s | ≈ 20 ms |
| 800 | 26–38 ms | < 1 ms | 0,30–0,33 s | 12,3 s | 34 ms |
| 1 600 | ≈ 70 ms | < 1 ms | 0,26 s | 50,6 s | — |
| 1 600 `MIX` | ≈ 0,1 s | ≈ 0,2 s | 0,26 s | 76,6 s | — |
| 2 400 | ≈ 0,1 s | < 1 ms | ≈ 0,3 s | 116,4 s | — |

### 6.7 Memoria

Heap vivo tras confirmar (dos `System.gc()`), ruta E2L: 29 MiB (1 000 objetos), 33 (2 000), 42
(4 000), 60 (8 000), 95 (16 000), 170 (32 640); ≈ 4,5 KiB por objeto sobre una base de ≈ 25 MiB. En
E1 las cifras incluyen el anfitrión auxiliar retenido hasta el final de cada caso (artefacto de la
sonda: 220 MiB a 16 000 objetos). Techos y ergonomía del producto: §11.

## 7. Caracterización de Undo y Redo

- **Un único paso**: en todas las confirmaciones el historial crece exactamente en uno
  (`historyGrowth=1`, M15) y el comando es el almacenado síncronamente en el historial temporal.
  Con un historial previo de cinco estados y un Redo (M17) se conservan los objetos del prefijo, se
  elimina el estado Redo y Undo/Redo son exactos; con el historial lleno (M18) se poda el estado más
  antiguo y quedan 100.
- **Undo del lote** restaura el XML de construcción previo bit a bit (todas las ejecuciones de
  escala, M06, M15, sonda de estado) y cuesta la recarga del documento **previo** (7–91 ms en
  documentos pequeños; 1,8–2,4 s con 5 001 objetos; 4,3–4,8 s con 10 001).
- **Redo** restaura el XML confirmado bit a bit, las mismas etiquetas y curvas definidas, y cuesta
  la recarga del documento **resultante** (≈ lo mismo que la confirmación E1).
- **Estado del lote** en documentos con cadena nativa: `NativeFileAppState`; Undo y Redo conservan
  exactos los estados nativos y la disposición de controles (sonda de estado).
- **Almacén**: la sonda no implementa el compañero (en M06, tras Undo quedan las 420 referencias);
  el compañero quedó demostrado en S0 P02 y S0-R2 S4 y su prueba de producto es BT-12 a BT-15.

## 8. Caracterización de cancelación y rollback

Sonda de cancelación (controlador de sonda con trabajador, `E_commit` en el EDT y token; documento
guardado en archivo con 20 referencias, 10 construcciones y una selección). «Asentado» = tras unir
los hilos de almacén y esperar 1 s; en RB/E2D la instantánea se toma fuera del EDT. Los campos
comparados son los de `FullState` (§12.8 del contrato); la vista activa, el paso del Protocolo, el
bloqueo de guiones y los bytes de las entradas del archivo **no** se comparan. En estos casos el paso
de aplicación del controlador es la recarga E1; el protocolo de barrera, rollback y empalme no
depende de la ruta de aplicación, y su ejercicio con creación directa está en la sonda de estado
(E2L con rollback) y en las cancelaciones por tramos.

| Momento (autorización §8) | Caso | Resultado | Latencia | Estado completo |
|---|---|---|---|---|
| antes de iniciar la preparación | M01 | `CANCELLED` | 158 ms (frontera de paso) | `declaredDiff=[]`, `settledDiff=[]` |
| durante el cálculo de conversiones | M02 | `CANCELLED` | 3 ms | `[]`, `[]` |
| durante aproximaciones | M03 (ajustes baratos) + S0 P04c | `CANCELLED` | 0 ms; P04c: una consulta | `[]`, `[]` |
| después de preparar varias construcciones | M04 (120 preparadas) | `CANCELLED` | 8 ms | `[]`, `[]` |
| antes del punto de confirmación | M05 (todo preparado, Cancel encolado antes del corte) | `CANCELLED` en el corte | 0 ms | `[]`, `[]` |
| en la frontera / durante la confirmación | M06 (clic durante `E_commit`) | `COMPLETED`; el clic se atiende 103 ms después de publicarse, tras el evento: «ya terminó; use Deshacer» | — | confirmado; Undo restaura la construcción previa |
| con Undo asíncrono pendiente | M07 (almacén ajeno pendiente en la barrera, frescura desactivada para aislarla) | `REFUSED` (`BATCH_DOCUMENT_CHANGED_STORE_PENDING`) | — | sólo cambia lo del almacén ajeno, que aterriza en el historial **original**; el lote no publica nada |
| con una tarea Undo que termina tarde | M08a/M08b (almacén retenido durante el rollback) | `ROLLED_BACK` | — | `[]`, `[]`; acción posterior + Undo sin resurrección |
| — control negativo | M08c (sin línea base de cierre) | `ROLLED_BACK` | — | `settledDiff=[savedField, isSaved, historySize, cursor, historyCommandIdentity]`; acción posterior + Undo: **95 curvas, 85 huérfanos** |
| almacén aterrizado antes del fallo | M09 | `ROLLED_BACK` (restaura la línea base temporal, no el estado actual) | — | `[]`, `[]` |
| fallo justo antes del registro Undo | M10 (documento **modificado**) | `ROLLED_BACK` (`BATCH_CONFIRMATION_FAILED`) | — | `[]`, `[]`; bandera «modificado» conservada |
| fallo **dentro** del almacén síncrono | M21 (documento modificado) | `ROLLED_BACK` | — | `[]`, `[]` |
| historial con prefijo y Redo | M16 (5 estados, cursor 4) | `ROLLED_BACK` | — | `[]`, `[]` incluida la identidad de los comandos y el cursor |
| almacén pendiente en el punto de linealización | M19 (recomprobación) | `ROLLED_BACK` (`BATCH_STORE_PENDING_AT_LP`) | — | `[]`, `[]`; acción posterior + Undo sin resurrección |
| — control negativo | M20 (sin recomprobación) | `COMPLETED` | — | el historial crece **2** en vez de 1: el almacén aterrizó en el historial final |
| fallo de integridad + persistencia | M11 (documento **guardado**) | `ROLLED_BACK` | — | `[]`, `[]`; guardar y reabrir: XML de construcción igual |
| transacción obsoleta | M12 (token) / M13 (sin token) | M12: eventos caducos descartados, ninguna mutación; M13: la transacción cancelada **confirma después** y el lote siguiente se rechaza | — | M12 `[]`; M13 documento mutado |
| callback tardío | M14 (`CANCELLED` declarado al instante; el trabajador publica después) | eventos tras estado terminal descartados | 0 ms | `[]`, `[]` |
| documento con disposición de controles y cadena nativa | sonda de estado, E2L con rollback | revertido | — | `diff=[]`; nativos exactos; disposición 1 panel/1 ranura; selección `[NativeP]` |
| rollback con lote grande | RB 50 / 400 / 1 600 (documento previo de un objeto) | revertido | 11 / 24 / 109 ms | `[]`, `[]` |
| plazo vencido | E2D (§6.5) | revertido | 18 ms … 1,835 s (documento previo de 5 001) | `[]`, `[]` |
| alternativa B, Cancel a mitad | 5 casos (vistas acopladas y desacopladas; documento de 5 001) | revertido | 13 ms … 1,9 s (restauración del previo) | `[]`, `[]` |

Distinción exigida: **cancelación aceptada** = antes del corte (`E_cut`); el documento está por
construcción en su estado previo y puede declararse `CANCELLED` al instante. **Operación ya
confirmada** = tras el punto de linealización; la reversión es Undo. Entre ambos, la fase
«Finalizando» (corte → fin de `E_commit`) es la única no cancelable: visible, delimitada por
admisión y plazo; un fallo en ella es rollback completo.

## 9. Barreras frente a tareas tardías

| Mecanismo | Observado en sonda | Demostrado en prueba integrada | No establecido |
|---|---|---|---|
| rechazo de un almacén ajeno pendiente en la barrera | M07 sobre el `GeoCeDGUndoManager` real | — (BT-41 sobre el producto) | aplazamiento único (DB-29) no sondeado |
| recomprobación de quiescencia justo antes del punto de linealización | M19; control negativo M20 | — (BT-56) | — |
| barrera de generación + línea base de cierre | M08a/b; control negativo M08c | — (BT-39) | variante tardía determinista en documento con disposición de controles (BT-46) |
| restaurar la línea base temporal, no el actual | M09 (sin control negativo: el riesgo se lee del código) | — (BT-53) | — |
| almacén síncrono del lote (sin tarea propia) | cierto por construcción del código de la sonda (ningún `storeUndoInfo` asíncrono en la confirmación); M21 (fallo dentro del almacén) | — (BT-9, BT-50) | inserción de fallos (b) y (c) de BT-50 |
| guardas de eventos caducos (token + estado terminal) | M12, M14; control negativo M13 (sin ninguna guarda) | — (BT-52) | necesidad del token por encima de la comprobación de estado terminal (controlador reutilizado) |
| historiales no triviales | M16–M18 | — (BT-57) | — |
| bandera de guardado tras el cierre | M08a/b, M10, M11 | — (BT-44, BT-45) | — |
| almacén caduco cuyo `createUndoState` falla | no reproducido | — | riesgo hipotético (BT-51) |

Ninguna de estas garantías es todavía de producto: la sonda usa el gestor Undo real, la sesión de
referencias real y el núcleo real, pero el controlador, la transacción y el almacén síncrono son
modelos de sonda.

## 10. Comparación de alternativas

| Criterio | A1 (copia + recarga completa) | **A2 (creación directa en un evento) + C** | B (por tramos) | C sola |
|---|---|---|---|---|
| exactitud | sí, 1–2 400 refs | sí, 1–2 400 refs | sí | — |
| documentos con disposición de controles | **imposible** (`CU8_LAYOUT_CONTEXT`) | sí, nativos y disposición exactos | sí | — |
| objetos previos | recreados todos | intactos | intactos | — |
| coste con documento previo de 5 001 / 10 001 objetos (10 refs) | 2,1–2,8 s / 4,7 s | 0,33 s / 0,59 s | por tramo | — |
| coste en documento casi vacío, 400 refs `P6` | 1,45 s | 2,0 s (2,3 s con autocomprobación) | bloques ≤ 173 ms, total 2,0 s | — |
| identidades | acuñadas en la copia; válidas sólo si el vivo no cambió | acuñadas por el vivo en `E_commit` | como A2 | — |
| estados parciales observables | no | no | **sí** (curvas dibujadas a mitad, o lienzo en blanco + reacople 1,3 s) | — |
| cancelación | hasta el corte | hasta el corte; «Finalizando» acotado | entre tramos; rollback 13 ms–1,9 s | — |
| tareas tardías | protocolo B1 | protocolo B1 | protocolo B1 con EDT cedido entre tramos (no demostrado frente a guiones que almacenan) | — |
| memoria de preparación | duplica el documento | sólo el lote (anfitrión vacío o renovable) | sólo el lote | — |
| impacto upstream | ninguno | ninguno (modo aditivo del servicio, método síncrono en el gestor GeoCeDG) | ninguno | ninguno |
| obligaciones pendientes | — | DB-25b (alcance del límite de «Finalizando»), admisión calibrada en ventana real, plazo, BT-35, BT-51..57 | aislamiento de eventos entre tramos | no es transacción |

La elección no se hace por rendimiento: A1 es más rápida para lotes grandes en documentos
pequeños, pero falla en una clase de documentos ofrecida y toca todo el documento; B cumple la
cancelación a costa de publicar estados parciales. Para A2, la serialización fija y la restauración
ante fallo dependen del documento **previo** y el plazo no las acorta (DB-25b). Las cifras proceden
de un anfitrión sin ventana: en una ventana real A2 paga además el dibujo por objeto en las vistas
acopladas, mientras A1 desacopla las vistas durante la recarga; la elección no cambia (A1 sigue
siendo imposible con disposición de controles), pero los coeficientes deben recalibrarse (BT-35).

## 11. Política provisional de recursos

**Límites duros demostrables**: presupuesto del almacén (R-c §5.3), límites del lector (§4.1 de la
importación), un paso Undo por lote con poda del prefijo a 100 (M18), `N_b = Σ(c_i + 4)` exacta.

**Estimaciones empíricas dependientes del entorno** (calibrables, nunca universales):

- **Tiempo de creación** (ruta A2, sin autocomprobación), un único modelo:
  `T_create ≈ a·N_b + b·n_c·N_b + c·n_c·N_0` (`n_c` = curvas del lote, `N_0` = objetos previos).
  Ajustado sobre las pasadas A y B (22 puntos): `a = 0,168 ms/objeto`,
  `b = 8,9·10⁻⁴ ms/(curva·objeto)`, `c = 1,87·10⁻³ ms/(curva·objeto previo)`. **Validación fuera
  de muestra** sobre la pasada C (JVM nueva, 13 puntos, incluida la extrapolación a 2 400
  referencias): cociente medido/previsto 0,84–1,20 (`analysis/analysis-model-validation.md`).
  Limitación: todos los documentos previos tienen la misma composición (`P6`), así que `c` debe
  medirse con otras composiciones. Factor de seguridad propuesto: ≥ 1,2.
- **Términos fijos y de restauración** (§12.9 del contrato): serialización ≈ 15 µs por objeto del
  documento para cada una de la frescura, la línea base temporal y el registro Undo; autocomprobación
  en vivo +10–20 % de la creación; restauración ≈ un Undo del documento previo (0,33 s con 1 000
  objetos, 1,8–1,9 s con 5 001, 4,3–4,8 s con 10 001).
- **Tamaños orientativos** (interpolación de lo medido, creación sola, esta estación):
  `T_COMMIT_MAX` = 0,5 s → ≈ 160 referencias `P6` con documento casi vacío; 1 s → ≈ 250 (≈ 60–70
  con 5 001 objetos previos); 2 s → ≈ 400. Con DB-25b **estricto**, el modo con construcciones sólo
  queda disponible para documentos previos de hasta ≈ 2 000–2 500 objetos con 1 s, ≈ 4 500 con 2 s,
  ≈ 6 500 con 3 s.
- **Memoria**: el documento retiene ≈ 4,3–4,5 KiB por objeto; la preparación en un anfitrión que
  copia el documento duplica esa cifra (S0-R2: sin memoria a 42 000 objetos con 512 MiB). La magnitud
  calibrable es el **heap mínimo con el que la operación termina**, no la suma de picos por pool,
  que depende del heap configurado (G1 aplaza la recolección). Techo propuesto: el criterio de C-4
  (50 % del heap máximo) sobre el pico transitorio previsto.

**Heap de 1 GiB** (ejecución `mem1g`; vigilante del host: mínimo 4,6 GiB físicos libres):

| Caso | Documento resultante | Heap vivo tras confirmar | Pico (suma por pool) en la confirmación | Pico en el Redo | Resultado |
|---|---|---|---|---|---|
| E1 1 600 `P6` | 16 001 | 237 MiB (incluye la copia retenida) | 432 MiB | 722 MiB | terminó; confirmación 9,45 s (8,5–8,8 s con 2 GiB) |
| E1 2 400 `P6` | 24 001 | 340 MiB | 663 MiB | 943 MiB | terminó |
| E1 3 200 `P6` | 32 001 | 410 MiB | 817 MiB | 1 020 MiB | terminó al límite |
| E2L 2 400 `P6` | 24 001 | 132 MiB | 326 MiB | 470 MiB | terminó |
| E2L 3 200 `P6` | 32 001 | 164 MiB | 422 MiB | 618 MiB | terminó; confirmación 121 s (no admisible por tiempo) |

**Ergonomía por defecto del producto** (ejecución `memdef`, heap 8 150 MiB = 25 % de la RAM):
E1 1 600 `MIX` 27,4 s, E2L 1 600 `MIX` 65,5 s, E1 3 200 `P6` 26,0 s, con el mismo heap retenido
(466 / 176 / 410 MiB) y picos por pool mayores (hasta 2 953 MiB en un Redo) porque G1 recolecta menos:
el tiempo no cambia y el heap disponible no es la restricción.

Conclusiones: el límite efectivo con presupuestos de 0,5–3 s es el **tiempo** (y, con DB-25b
estricto, el tamaño del documento previo), muy por debajo de los 32 000 objetos terminados con
1 GiB; la memoria se vigila igualmente porque el lote agranda la recarga de todo Undo/Redo
posterior.

## 12. Riesgos y límites

| Id | Tipo | Contenido |
|---|---|---|
| L1 | límite de la evidencia | una estación, JVM de pruebas Java 17 con heap explícito; el runtime del producto empaquetado y otras estaciones pueden diferir (BT-35) |
| L2 | límite de la evidencia | anfitrión embebido **sin ventana**: vistas reales pero sin pintado; el coste de dibujo, del refresco del Protocolo y del repintado de «Finalizando» no está medido y favorece a A2 en la comparación de costes |
| L3 | límite de la evidencia | el controlador, la transacción y el almacén síncrono son modelos de sonda; ninguna garantía de producto |
| L4 | límite de la evidencia | el compañero del almacén no se reexaminó (S0 P02, S0-R2 S4) |
| L5 | límite de la evidencia | ninguna aproximación costosa en el corpus (máx. 18 ms); granularidad dentro del ajuste tomada de S0 P04c |
| L6 | límite de la evidencia | campos no comparados por `FullState`: vista activa, paso del Protocolo, bloqueo de guiones, banderas del núcleo y de oyentes, bytes de las entradas del archivo, archivos temporales de Undo; metadatos no sondeados (capas ocultas persistidas, unidades, 3D, hoja de cálculo, otras entradas `geocedg_*`) |
| L7 | límite de la evidencia | la continuación tras fallos del paso 4 sólo se ejerció con fallos de cálculo (`RJ`, `NA`); la inyección en la creación del paso 4 es de S0 P03 |
| L8 | límite de la evidencia | la regla de frescura sondeada incluye el resumen de la construcción; la regla más débil no se sondeó y no se adopta |
| R1 | riesgo demostrado | sin ninguna guarda de eventos caducos, una transacción cancelada publica después (M13); la necesidad del token por encima de la comprobación de estado terminal no se sondeó por separado |
| R2 | riesgo demostrado | sin línea base de cierre, un almacén tardío resucita el lote (M08c) |
| R3 | riesgo demostrado | sin recomprobación de quiescencia antes del punto de linealización, un almacén pendiente aterriza en el historial final (M20; corregido en el contrato) |
| R4 | riesgo leído en el código | un rollback que restaurase el estado actual restauraría el lote si un almacén aterrizó; la sonda restaura la línea base temporal (M09), sin control negativo |
| R5 | riesgo demostrado | con el Protocolo de construcción notificado, la creación de 50 referencias tarda 31,9 s frente a 0,12 s (un solo tamaño medido) |
| R6 | riesgo demostrado | la recarga genérica rechaza documentos con disposición de controles |
| R7 | riesgo leído en el código | la carga nativa fuerza la vista de Gráficos (`UndoManagerD:281`) y reactiva los oyentes (`loadUndoInfo`): el contrato exige restaurar la vista y resuspender los oyentes |
| R8 | riesgo hipotético | almacén caduco cuyo `createUndoState` falla tras el rollback: `degraded` hasta la siguiente línea base (rechaza lotes e Insertar archivo en la sesión), oyentes notificados tarde y posible marca «modificado» (BT-51) |
| R9 | riesgo hipotético | guiones u oyentes que actúan durante `E_commit` (suspendidos; BT-32) |
| R10 | riesgo hipotético | confinamiento de hilos de la preparación y estado global de la JVM (índice de color automático avanzado por la preparación; BT-48). **Corregido por la medición N1** ([registro N1](pre_g9b_maint_a_dxf_batch_n1_decision_record.md) §2): la preparación y la ruta R2 no avanzan el índice; lo avanza la recarga nativa de la restauración (contrato §12.12) |
| R11 | consecuencia | cada Undo/Redo posterior de un documento grande cuesta una recarga completa (8,4 s a 16 000 objetos), independiente del lote |
| R12 | consecuencia | la preparación crece más que linealmente (minutos por encima de ≈ 1 500 referencias en una copia completa), cancelable |

## 13. Propuesta arquitectónica recomendada

**A2 + C con plazo** (contrato rev. 6 §5, §12, §15), sujeta a DB-25b:

1. Pasos 1–3 puros en un trabajador; ids de referencia acuñados en el paso 2.
2. Paso 4 en un anfitrión auxiliar que nunca es el documento activo: ruta R2, bloque y
   autocomprobación por entidad; salida = datos puros.
3. Paso 5: validación global y admisión por tiempo (términos fijos, creación y, según DB-25b,
   restauración) y memoria predichos y calibrados.
4. Token de transacción por documento en todo evento del trabajador; Cancel durante el
   procesamiento = descarte declarado al instante.
5. `E_cut` visible («Finalizando — no se puede cancelar») y `E_commit` en un evento: token y
   frescura (resumen de la construcción, actividad del historial, almacén, unidad, permiso Locus V2);
   barrera (rechazo o un aplazamiento si hay un almacén pendiente; `detach` + línea base temporal);
   suspensión del Undo del núcleo, del Protocolo, de los oyentes y de los guiones; creación directa por
   la ruta R2 con etiquetas e identidades acuñadas por el vivo; plazo de creación; verificación bit a
   bit y autocomprobación en vivo; comando del lote síncrono en el historial temporal; recomprobación
   de quiescencia bajo el monitor; **punto de linealización** = empalme «prefijo original + comando»
   (con poda a 100); intercambio del almacén; reanudación y refresco.
6. Rollback antes del LP: línea base temporal por el lector nativo, oyentes resuspendidos tras la
   carga, línea base de cierre, `attach` del original, después almacén, UUID, archivo, selección,
   modo, vista activa, paso del Protocolo, bloqueo de guiones y bandera.
7. Undo del lote: compañero del almacén (§12.6 del contrato).

## 14. Contrato candidato actualizado

`geocedg/specs/import/dxf-batch-import.md`, revisión 6: estado `BLOCKED ON DB-25 (DECIDABLE ON THE
S0-R3 EVIDENCE)`; §1.4 con la autorización S0-R3 (incluido su §12); hechos de código B4–B15
rehechos; paso 4 en anfitrión auxiliar; máquina de estados con `FINALIZING` y token (§5.3) y la
regla de frescura sondeada más la unidad; identidades (§7) resueltas; transacción (§12) con
creación directa, verificación y autocomprobación en vivo, recomprobación previa al punto de
linealización, protocolo B1 normativo (§12.7) con riesgo residual, rollback completo para los
campos comparados (§12.8), límite de «Finalizando» con DB-25b (§12.9) y alternativas medidas
(§12.10); política de recursos (§15) con recuento verificado, admisión de todos los términos y
memoria por heap mínimo; evidencia (§17); anexo A con B-AX-1 revisada.

## 15. ADR 0046 candidata actualizada

`docs/adr/0046-single-undo-step-for-dxf-batch-import.md`, revisión 6: decisión con confirmación por
creación directa en un evento, plazo, token, recomprobación previa al punto de linealización y
protocolo B1; evidencia S0-R3 (incluido el extremo a extremo); alternativas A1 y B rechazadas con
datos; estado ligado a DB-25a y DB-25b.

## 16. Matriz de validación

`docs/validation/pre_g9b_maint_a_dxf_batch_validation_matrix.md`, revisión 4: oráculo ampliado
(estados nativos, contabilidad, token, vista activa); BT-6, BT-9, BT-18, BT-27, BT-35, BT-36,
BT-48, BT-49, BT-52, BT-54 rehechos; nuevos BT-51 (almacén caduco con excepción), BT-52 (guardas de
eventos caducos), BT-53 (línea base temporal frente a estado actual), BT-54 (plazo), BT-55
(admisión y calibración en ventana real), BT-56 (recomprobación en el punto de linealización) y
BT-57 (historiales no triviales).

## 17. Decisiones pendientes

DB-25a (confirmar A2 + C), **DB-25b** (alcance del límite de «Finalizando»: estricto o camino de
éxito), DB-27 (`T_COMMIT_MAX`), DB-12 (techo de memoria y calibración), DB-28 (aviso sobre el
documento resultante), DB-29 (un aplazamiento ante almacén pendiente), DB-1, DB-2, DB-17, DB-6,
DB-23 y las de interfaz y verificación (DB-4, DB-8, DB-13 a DB-16, DB-18, DB-19, DB-20). Detalle y
recomendaciones en la hoja de decisiones, revisión 6.

## 18. Prompt futuro de implementación

`.github/prompts/tasks/pre-g9b-maint-a-dxf-batch-implementation.prompt.md`: sigue
`implementationAuthorized = false`; objetivo y alcance alineados con A2 + C (anfitrión auxiliar,
modo aditivo del servicio, token, corte visible, plazo, autocomprobación en vivo, recomprobación
previa al punto de linealización, resuspensión de oyentes, vista activa, calibración en ventana
real); casos BT-1 a BT-57; dependencias DB-25a y DB-25b; condiciones de parada nuevas. Validado
contra el perfil `task` del catálogo de contratos de prompt (`execution_safe = true`, sin campos
ausentes, duplicados, desconocidos ni desordenados; `logs/prompt-contract-check.json`). La edición
de este prompt candidato está dentro del encargo S0-R3 §12, citado en el contrato §1.4; no se tocó
ningún prompt canónico.

## 19. Auditoría independiente

Un agente independiente, de sólo lectura, auditó las sondas, los datos brutos, el código de producto
y los documentos revisados (sin ejecutar Gradle). Resultado: **1 hallazgo bloqueante, 10 mayores,
14 menores y 4 notas**; ninguna modificación no autorizada (diff frente a `a59f1faf` = los seis
documentos DXF-BATCH + el informe nuevo; `main` y la rama N0/S0 intactas); manifiestos previos
verificados. Resolución:

| Id | Hallazgo | Resolución |
|---|---|---|
| F1 (bloqueante) | el plazo y la admisión sólo cubrían la creación; la serialización fija y la restauración del documento previo no estaban acotadas y los documentos discrepaban sobre el alcance de `T_COMMIT_MAX` | contrato §12.9 redefine `T_fin` con todos sus términos; §15.2 los predice; **DB-25b** eleva al autor el alcance (estricto o camino de éxito) con sus consecuencias medidas; DB-27, BT-35, BT-54 y el prompt alineados. **Es la puerta no resuelta** que fija el estado de salida |
| F2 | la comprobación bit a bit estaba vacía en E2L | nueva sonda E2X extremo a extremo: cero discrepancias hasta 800 `P6`, 400 `MIX` y documento preexistente; redacción corregida |
| F3 | Undo del núcleo inactivo y quiescencia en el punto de linealización no eran normativos | contrato §12.5 y §12.7; M19 (con recomprobación: rollback completo) y control negativo M20 (sin ella: el almacén aterriza en el historial final); BT-56 |
| F4 | la carga nativa fuerza la vista activa; `FullState` no compara varios campos | §12.7 paso 4 restaura vista, paso del Protocolo y bloqueo de guiones; §12.8 limita lo demostrado a los campos comparados |
| F5 | todas las transacciones partían de un historial de un estado | M16–M18 (prefijo, Redo, capacidad 100, poda en el empalme); BT-57 |
| F6 | M13 desactivaba más que el token | redacción corregida en contrato, ADR, hoja, matriz e informe |
| F7 | la regla de frescura débil nunca se ejerció; la unidad no se comprobaba | se adopta la regla sondeada más la unidad y el permiso Locus V2 (§5.3, DB-26) |
| F8 | la carga nativa reactiva los oyentes en mitad del rollback | resuspensión tras cada carga (§12.7 paso 3); variante en BT-32/BT-51 |
| F9 | anfitrión sin ventana | sesgo declarado (§10, L2); calibración en ventana real exigida (BT-35, prompt) |
| F10 | modelo sin validación y dos modelos mezclados | un único modelo; validación fuera de muestra 0,84–1,20; tabla única (§11, DB-27) |
| F11 | memoria por heap retenido | heap mínimo como magnitud; `mem1g` y `memdef` cerrados (§11) |
| F12–F25 | menores (palabra «cuadrática», celdas de una ejecución, M10 inyectaba antes del almacén, conteo de hilos, R3 sin control negativo, etiqueta de RB, consecuencias de `degraded`, cifras dispares, redacción de la ADR, identidades por ruta, continuación, refresco no medido, observación tardía, instantánea dentro del evento) | corregidos en el texto; M21 inyecta dentro del almacén; RB reetiquetado; consecuencias de R8 añadidas |
| F26–F29 | notas (sin confusores; índice de color automático; ningún cambio no autorizado; evidencia sin archivar) | BT-48 ampliado; §12.1 del encargo citado; evidencia archivada y con hashes (§20) |

Clasificación final tras el seguimiento:

- **Resultados reproducidos**: A1 imposible con disposición de controles; A2 conserva disposición,
  estados nativos y selección; XML idéntico en Undo/Redo en todas las ejecuciones; `N = Σ(c_i + 4)`;
  tablas de tiempo; pasos 1–5 sin efecto observable (campos comparados); controles negativos M08c,
  M13 y M20 genuinos; M07, M09, M14, M16–M19, M21; plazo E2D; B con estados parciales observables;
  extremo a extremo E2X sin discrepancias.
- **Defectos y riesgos demostrados** (corregidos en el texto normativo): F1 (alcance del límite),
  F3 (almacén en el punto de linealización), F4 (vista activa), F8 (oyentes).
- **Riesgos hipotéticos**: almacén caduco con excepción (R8), guiones u oyentes durante `E_commit`,
  confinamiento de hilos y estado global de la JVM.
- **No establecido todavía**: el límite de «Finalizando» para documentos previos grandes (depende de
  DB-25b); la necesidad del token por encima de la comprobación terminal; la restauración de los
  campos no comparados y de otros metadatos; costes y coeficientes en una ventana real del producto;
  `c` con otras composiciones de documento.

## 20. SHA, árbol, verificaciones y worktree final

| Elemento | Valor |
|---|---|
| Rama / worktree | `phase/pre-g9b-maint-a-dxf-batch-s0-r3` / `C:\DesarrolloyDatos\Areas\ProyectosNoFinanciados\CeDG\GeoCeDG-wt-maint-dxf-batch-s0-r3` |
| Base de caracterización | `a494e1286d2d83bf16ca3c724ac30522abf94f0f` (árbol `83f74bdecd4e1125b4254503a368addb34c93007`), padres `b8d969ba` y `a59f1faf` |
| Commit candidato | `f9f5d228c0da4b913b9027fb7c45f1020d2e7e5c` (árbol `8d865cfa4685055568428ad284a2c5aedbc7083e`), padre `a494e128`; este registro es su descendiente documental (sólo esta sección cambia) |
| Cambios frente a `main` `a59f1faf` | sólo los seis documentos DXF-BATCH revisados y este informe; ningún código de producto, núcleo, clase Undo, contrato aprobado, `AGENTS.md`, `CLAUDE.md`, prompt canónico ni `ai-shell/prompts` (confirmado por la auditoría, F28) |
| Evidencia | `artifacts/agent/dxf-batch-s0-r3-evidence/` en el worktree S0-R3 (ignorada por Git), 78 archivos, `SHA256SUMS.txt` SHA-256 `819ba27492e11550b0190a75e635d3c72981aad6e6930dd35344dba2e81053f6`; copia duradera idéntica y verificada (78/78, 0 discrepancias) en `artifacts/agent/dxf-batch-s0-r3-evidence/` del checkout principal, fuera de los worktrees que puedan retirarse; manifiesto `MANIFEST.md` |
| Evidencia previa | S0 (`a1c3094e…` + adenda `57f62909…`) y S0-R2 (`58b00561…`) reverificadas, sin cambios |
| Ejecuciones de sonda | `compile0` 0; `smoke1` 0; `scaleA` 1 (parada intencionada del último experimento; 55/56 superados); `correct1` 0; `scaleB` 0; `scaleC` 0; `mem1g` 0; `memdef` 0; `correct2` 0 (comandos y JVM en la línea `ENV` de cada archivo de evidencia y en `logs/`) |
| Validación del prompt candidato | `Test-PromptContractDocument` perfil `task`: `execution_safe = true`, sin campos ausentes, duplicados, desconocidos ni desordenados |
| `git diff --check` | limpio en el árbol de trabajo antes del commit |
| `STATIC` sobre el candidato | `& .\tools\agent\verify.ps1 -Profile STATIC -LogDirectory artifacts\agent\dxf-batch-s0-r3-static-f9f5d228` (consola en el scratchpad de la sesión), salida 0: `run_id` `verification-335a9f51647f429190cb64cd719ec791`, `candidate_commit` `f9f5d228…`, `candidate_tree` `8d865cfa…`, aceptación `ACCEPTED`, cobertura `COMPLETE` (3 satisfechos, 0 violados, 0 no fiables, 0 no ejecutados), `execution_plan_hash` `25dfacc8b0c53df285a3ac19bbc438c5868d0c94dad7d1021727287ee892cc52`, `result_hash` `85af5de2af416d4606687bfcc388b41cefbd25d35b7be5eaa5e38bbd05492d63`; un hallazgo diagnóstico, el permanente `diagnostic.governance` («Legacy governance remains historical context during the temporary recovery protocol», presente en todas las ejecuciones anteriores), que no afecta a la aceptación |
| `STATIC` sobre este descendiente documental | se ejecuta tras este commit; su identidad se comunica en el cierre de la sesión (no puede figurar en el propio commit) |
| `FINAL` | no ejecutado (no autorizado) |
| Ramas y worktrees intactos | `main` `a59f1faf` (limpio); `phase/pre-g9b-maint-a-dxf-batch-n0-s0` `b8d969ba`; integración de la puerta A `9970efd4`; roadmap 1.2.3 `f2d61a74`; CU7 sin tocar; ningún push, merge de publicación, etiqueta, release ni limpieza de ramas |
