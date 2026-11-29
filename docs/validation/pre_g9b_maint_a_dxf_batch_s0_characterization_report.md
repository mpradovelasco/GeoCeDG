# PRE-G9B-MAINT-A-DXF-BATCH-S0 — caracterización transaccional de la importación DXF por lotes

```text
STATE                     = CHARACTERIZATION CANDIDATE — PENDING AUTHOR REVIEW
selfApproved              = false
AUTHOR_DECISION           = NOT_RECORDED_IN_THIS_ARTIFACT
PHASE_KIND                = CHARACTERIZATION; NO PRODUCT CHANGE; NO VERSIONED TEST
PRODUCT_PHASE_EFFECT      = NONE
GUIDE_IMPACT              = NONE
BOOTSTRAP_IMPACT          = NO CHANGE (scratch probes only; no workstation prerequisite touched)
REVISION                  = 2 (focal resolution of the author, 2026-11-27); see section R2
```

> **Revisión 2.** La resolución focal del autor (2026-11-27, §5 a §8) rechaza una fase de creación
> prolongada y no cancelable, exige demostrar B1 y la restauración del estado documental completo.
> La sección **R2** (al final) responde con sondas nuevas. El texto de la revisión 1 se conserva
> como historia; las afirmaciones que R2 **supera** llevan la marca «[SUPERADO EN R2]». Donde haya
> conflicto, prevalece R2.
>
> **Nota R3 (2026-11-29).** `PRE-G9B-MAINT-A-DXF-BATCH-S0-R3` caracterizó a escala, sobre el
> código de `main` `a59f1faf`, todas las rutas de confirmación con curvas definidas, la
> cancelación y las tareas tardías: [informe S0-R3](pre_g9b_maint_a_dxf_batch_s0_r3_characterization_report.md).
> Donde haya conflicto, prevalece S0-R3. En particular quedan superadas: la recarga de la
> construcción completa de una copia auxiliar como ruta de confirmación (R2.3, R2.5, R2.9 punto 2:
> imposible con disposición de controles, cuesta lo que el documento entero); la acuñación de
> etiquetas e identidades en la copia (R2.5: se acuñan en el documento vivo dentro de la
> confirmación); las cifras de R2.6 como base de la política de recursos (ahora medidas con curvas
> definidas); y el planteamiento de R2.9 punto 1 (DB-25 es ahora decidible con la recomendación
> A2 + C; queda la subdecisión autoral DB-25b sobre el alcance del límite de la fase
> «Finalizando»). Siguen vigentes como evidencia las sondas de B1 (R2.2), del estado completo (R2.4) y del
> mecanismo del coste (R2.7).

| Campo | Valor |
|---|---|
| Línea | `PRE-G9B-MAINT-A-DXF-BATCH-S0` (encargo A del autor, 2026-11-27, §8; caracterización transaccional) |
| Autoridad | `AGENTS.md`; encargo A §3 (decisiones 1 a 5), §7, §8 (8.1 invariantes, 8.2 casos, 8.3 decisión), §9, §14; [`cedg-reference-store/v1`](../../geocedg/specs/import/reference-store.md) R4; [`dxf-spline-approximation/v1`](../../geocedg/specs/import/dxf-spline-approximation.md) R4 con AX-D6, D-INT-1 y KD-1; [`dxf-spline-reference.md`](../../geocedg/specs/import/dxf-spline-reference.md) |
| Evidencia previa leída | [RC-S0](pre_g9b_maint_a_dxf0_rc_s0_characterization_report.md), [DXF1-S0](pre_g9b_maint_a_dxf1_s0_characterization_report.md), [RC](pre_g9b_maint_a_dxf0_rc_candidate_report.md), [DXF1](pre_g9b_maint_a_dxf1_candidate_report.md), [auditoría upstream](pre_g9b_maint_interop_upstream_audit_report.md) |
| Base | `5a14f806e29244fe68611d87353620731dac27b3` (árbol `8b8c5a21201b1436883ce32c8b1a019c2e396b33`), descendiente documental del candidato INTEROP-CLOSEOUT-R1 `4d5d1cef`; contiene RC, EXP y DXF1 integrados. Nada de ello está aprobado ni publicado |
| Rama / worktree | `phase/pre-g9b-maint-a-dxf-batch-n0-s0` / `GeoCeDG-wt-maint-dxf-batch-n0-s0` (compartido con N0, que sólo escribe documentos de diseño) |
| Cambio de producto | **ninguno**. Ningún archivo versionado cambia salvo este informe. Las sondas viven sólo en la carpeta de trabajo de la sesión (§3) |
| Diseño normativo hermano | `PRE-G9B-MAINT-A-DXF-BATCH-N0` (contrato candidato `geocedg/specs/import/dxf-batch-import.md`, ADR propuesta 0046): sus puntos `[S0-Pn]` se responden en §11 |

Este informe es evidencia, no autoridad. Ningún resultado técnico implica aprobación del autor.
Las cifras de tiempo y memoria son mediciones de una estación y de un JVM de pruebas (heap máximo
512 MiB), no garantías de producto.

## 0. Veredicto

1. **Los invariantes del autor (§8.1) son alcanzables** con una operación documental compuesta
   (opción A, §7): preparar fuera del documento, confirmar en un único bloque controlado en el hilo
   de eventos, **un** punto Undo, y un **compañero inmutable de delta del almacén** asociado a ese
   punto Undo en el gestor Undo propio de GeoCeDG (`GeoCeDGUndoManager`). Las sondas P02, P03,
   P04(b), P05, P06 y P08 lo demuestran con un prototipo de laboratorio (no código de producto).
2. **Componer las primitivas de hoy no basta** (P01, P04(b'), P09): llamar N veces a la operación
   manual de A-DXF1 produce N pasos Undo, deja las referencias fuera de Undo, poda el inicio del
   historial a partir de 100 estados (`MAX_CAPACITY`), y una cancelación «por XML» con almacenes
   Undo asíncronos todavía pendientes **resucita** construcciones canceladas con referencias
   huérfanas. Una sola llamada a `storeUndoInfo()` no resuelve el problema: sin delta, Undo quita
   las construcciones pero deja las referencias del lote (P02, P06).
3. **Conflicto normativo real con R-c.** `cedg-reference-store/v1` §0, §7 (filas *Import* y
   *Undo / Redo*), §13 («Unchanged: … the Undo managers») y §16 excluyen las referencias de Undo.
   La decisión autoral 3 («toda la importación constituye un único paso Undo») exige que **ese**
   Undo retire referencias. Hace falta una enmienda focal de R-c (texto PROPUESTO en §8), acotada al
   paso Undo de un lote confirmado; el resto de R-c (renombrar, ocultar, quitar, importar sólo
   referencias, Undo de pasos ajenos) no cambia.
4. **No hace falta cambiar el kernel compartido ni los gestores Undo heredados** (`UndoManager`,
   `UndoManagerD`): el punto mínimo de integración es la clase GeoCeDG `GeoCeDGUndoManager`, que ya
   lleva un compañero inmutable por estado Undo (`NativeFileAppState`) y ya envuelve `undo()`/`redo()`.
   Sí cambia la **semántica observable de Undo en documentos GeoCeDG** para el paso de lote (§9).
5. **[SUPERADO EN R2: la supresión no da coste lineal; R2.7]** **Hallazgo de rendimiento bloqueante para la ruta ingenua, resuelto con un mecanismo heredado.**
   Crear N construcciones con el servicio actual cuesta O(N²): 7,9 s para 25, 31 s para 50 y 137 s
   para 100 referencias (P09). El 99 % del tiempo es la vista Protocolo de construcción, que recalcula
   la altura de **todas** sus filas en cada `notifyAdd` (P10). Suprimiendo esa notificación durante
   el lote (mecanismos upstream existentes) el coste pasa a lineal (P12): con las vistas
   desacopladas (`setNotifyViewsActive(false)`) 100 referencias en 0,45 s y 400 en 3,3 s de creación
   (+ 0,5 s y 1,6 s de reacople); con sólo el conmutador de la vista Protocolo, 1,5 s y 4,7 s de
   creación (+ 0,7 s y 1,4 s de reconstrucción `initView`). Sin esa supresión el lote no es viable ni siquiera en cientos de entidades.
6. **Condiciones de parada §14:** ninguna se dispara para la caracterización. Dos quedan
   **condicionadas** a decisiones del autor: la enmienda de R-c (ampliación normativa no autorizada
   todavía) y el límite de objetos por lote (memoria con 10 000 referencias; §10). No se infiere
   ninguna identidad por datos o coordenadas.

## 1. Método

- **Sondas de laboratorio** (JUnit 5, JVM de pruebas Desktop, Java 17), compiladas contra el
  worktree mediante un *init script* de Gradle que añade la carpeta de sondas al conjunto de fuentes
  de prueba de `:desktop:desktop` (memoria `scratch-probe-via-gradle-init-script`). Usan el host real
  `AppGeoCeDG` (`G9U1TestApp.create()` con `G9U1TestApp.Lifecycle`), el importador real
  (`GeoCeDGDxfReferenceImport.importFile`), el almacén real (`GeoCeDGDxfReferenceSession`), el servicio
  real `DxfReferenceConversionService`, el gestor Undo real asíncrono (`GeoCeDGUndoManager`) y la espera
  de quiescencia del precedente F3 (`PreG9BR6PlusF3Fixtures.awaitQuiescent`).
- **Fixtures DXF.** Generadas en la sonda con la forma de las fixtures RC/DXF1 existentes
  (`PreG9BMaintADxf0RcDesktopTest.dxf()`): splines polinómicas sujetas (grado 2–3, 4–6 puntos),
  el cuarto de círculo racional `Q1` de A-DXF0 desplazado, y una polinómica de 1 024 puntos (admitida,
  ni convertible ni aproximable). Se generan para poder variar N; no se añade ninguna fixture al repo.
- **Prototipo de laboratorio.** Las clases `Batch` (captura previa, suspensión de Undo, rollback,
  confirmación única) y `Delta` (retirada/reinserción por identificador alrededor de `undo()`/`redo()`)
  de `DxfBatchS0Probe` **modelan** la opción A desde fuera del producto. No son una implementación ni
  una propuesta de código; sólo miden si las primitivas existentes la permiten.
- **Prohibiciones respetadas.** Ninguna prueba versionada, ningún archivo de producto, ningún commit;
  ninguna identidad inferida por coordenadas.
- **Limpieza.** Tras las sondas: `:desktop:desktop:compileTestJava` sin el *init script* (salida 0),
  borrado del `TEST-*.xml` de la sonda y de sus copias en `build/tmp/compileTestJava/compileTransaction/stash-dir`.
  `git status` sólo muestra los archivos no versionados de N0 y este informe.

Rutas abreviadas: `SVC` = `source/shared/common/src/main/java/org/geocedg/common/importer/dxf/approximation/DxfReferenceConversionService.java`;
`CONV` = `source/desktop/desktop/src/main/java/org/geocedg/desktop/GeoCeDGDxfConversion.java`;
`SES` = `…/geocedg/desktop/GeoCeDGDxfReferenceSession.java`; `IMP` = `…/geocedg/desktop/GeoCeDGDxfReferenceImport.java`;
`AGC` = `…/geocedg/desktop/AppGeoCeDG.java`; `GUM` = `…/geocedg/desktop/GeoCeDGUndoManager.java`;
`UMD` = `source/desktop/desktop/src/main/java/org/geogebra/desktop/main/undo/UndoManagerD.java`;
`UM` = `source/shared/common/src/main/java/org/geogebra/common/main/undo/UndoManager.java`;
`UC` = `…/common/main/undo/UndoCommand.java`; `FAS` = `…/desktop/main/undo/FileAppState.java`;
`KER` = `…/common/kernel/Kernel.java`; `CONS` = `…/common/kernel/Construction.java`;
`APP` = `…/common/main/App.java`; `XIO` = `…/common/io/MyXMLio.java`; `INS` = `…/geocedg/desktop/GeoCeDGDocumentInsertion.java`.
Números de línea de la base `5a14f806e`.

## 2. Hechos de código

### 2.1 Construcción y confirmación de objetos (operación manual A-DXF1)

| # | Hecho | Lugar |
|---|---|---|
| K1 | La creación es la ruta R2 de DXF1-S0: un `GeoPoint` libre por punto de control con `setLabel(construction.getIndexLabel("P"))` y auxiliar; la lista de nudos por `AlgebraProcessor` con decimales más cortos; `BSpline({…}, p, K)` por `AlgebraProcessor`; las entradas promovidas se marcan auxiliares | `SVC:308-349` (`getIndexLabel` 313, 322, 331; procesador 323-324, 332-335) |
| K2 | Cada `setLabel` notifica a todas las vistas en el acto (`GeoElement.doSetLabel` → `notifyAdd` → `Kernel.notifyAdd`), salvo la vista Protocolo cuando `isNotifyConstructionProtocolViewAboutAddRemoveActive()` es falso | `GeoElement.java:2572-2630`, `3058-3059`; `KER:3950-3960`; `KER:1070-1078` |
| K3 | La vista Protocolo, en cada alta, renumera, inserta la fila y llama `updateAll()`, que recalcula la altura de **todas** las filas (`updateRowHeights` sobre `0..size-1`) | `ConstructionProtocolView.java:775-783`; `ConstructionProtocolViewD.java:266-291`, `1022-1053` |
| K4 | `create` captura antes `getCurrentUndoXML(false)` **completo** y `isSaved()`; tras crear compara los datos bit a bit, adjunta el bloque (`BSplineProvenanceFactory.attach`), ejecuta la autocomprobación en un macro-kernel aislado y, si todo es exacto, llama **`kernel.storeUndoInfo()`** (un paso Undo por entidad) | `SVC:258-301` (captura 263-264; Undo 293) |
| K5 | La autocomprobación serializa sólo los objetos creados (`Macro.buildMacroXML`) y los relee en `kernel.newMacroKernel()` con etiquetas reservadas | `BSplinePersistenceSelfCheck.java:73-122` |
| K6 | Oferta: `CONVERT` si la conversión exacta procede; `APPROXIMATE` si algún grado cabe en `N_A = 128`; si no, `NONE`. El servicio exige además `RuntimeFeatureService.mayCreateLocusV2` | `DxfConversionOffer.java:32-39`; `SVC:235-255` (regla de acceso 250) |
| K7 | El servicio lee el registro del almacén **por identificador** en cada paso (`prepare`), incluido `completeApproximation`: el almacén debe contener la referencia antes de crear su construcción | `SVC:191-203`, `241` |

### 2.2 Transacciones de creación existentes

| # | Hecho | Lugar |
|---|---|---|
| T1 | Rollback por entidad del servicio: quita los objetos creados en orden inverso; si el XML de construcción difiere del capturado, lo restaura con `processXMLString(before, true, false)`; restaura `setSaved()` sólo si estaba guardado; repinta. Un fallo de la restauración XML sólo se registra (`Log.error`), no se propaga | `SVC:383-406` (restauración 393-399; guardado 401-403) |
| T2 | `processXMLString(…, clear, notGgt)` llama `app.resetUniqueId()` antes de procesar | `XIO:216-229`; `AppD.java:4490-4493` |
| T3 | Insertar archivo (F3/CU4): barrera de quiescencia sobre el gestor Undo, instantánea nativa verificada (`GeoCeDGRecoverySnapshot.capture`, archivo completo con preflight), historial apartado (`detach`) con línea base temporal, confirmación, certificado, reinstalación del historial y **un** almacén Undo propio con comprobación de la lista resultante | `INS:1730-1806`; `INS:2055-2065` y `525-540`; `GeoCeDGRecoverySnapshot.java:78` |
| T4 | Aislamiento ante fallo grave de recuperación (sólo guardar copia, reabrir o cerrar) | `GeoCeDGInsertionIsolation.java` |
| T5 | Apertura nativa: captura, preflight, carga, restauración; instalación del almacén por intercambio no lanzador tras el bloque protegido | `AGC:596`, `699-705`; RC-S0 §2 |

### 2.3 Undo y Redo

| # | Hecho | Lugar |
|---|---|---|
| U1 | El Undo heredado es por instantáneas: cada `storeUndoInfo()` captura el XML de construcción completo (`captureUndoXML` → `getCurrentUndoXML(true)`) | `UM:297-305` |
| U2 | En Desktop el almacenamiento es **asíncrono**: `storeUndoInfo` arranca un hilo; `doStoreUndoInfo` escribe un archivo temporal, añade el comando, **poda los estados Redo** y llama `notifyUnsaved()` (que marca el documento modificado) si hay más de un estado; cualquier excepción se traga con `Log.debug` | `UMD:66-109` |
| U3 | `FileAppState.equalsTo` es siempre falso: no hay deduplicación; un lote que no cree construcciones produce igualmente un punto Undo | `FAS:75-77`; `UM:414-424` |
| U4 | `MAX_CAPACITY = 100`: al superarlo se borra el estado más antiguo | `UM:52`, `374-404` |
| U5 | `undo()` llama `undo` sobre el comando del cursor, que carga el *checkpoint* previo; `redo()` carga el estado del comando siguiente; existe el encadenado `stitchToNext`, sólo usado por comandos de acción (`UndoCommandBuilder`) | `UM:158-187`; `UC:110-180`; `UndoCommandBuilder.java:71` |
| U6 | El Undo nativo lee **sólo** la entrada `geogebra.xml` (`readZipFromMemory`): el almacén `geocedg_references.xml` nunca entra ni sale por Undo | `MyXMLioJre.java:434-450`; R-c F5 |
| U7 | `GeoCeDGUndoManager` (propiedad GeoCeDG) ya asocia a un estado Undo un **compañero inmutable** (`NativeFileAppState` con `UndoTemplate`), registrado en `captureUndoXML` por identidad del `StringBuilder` y materializado en `createUndoState`; se mueve y se libera con el `AppState` | `GUM:328-377` |
| U8 | `GeoCeDGUndoManager` envuelve `undo()`/`redo()` (`runOwnedHistoryOperation`), pero **sólo** cuando el historial contiene algún `NativeFileAppState` (Locus V2 nativo) aplica su transacción y, ante fallo, restaura cursor e historial; en cualquier otro historial delega directamente en el Undo heredado (`if (!nativeHistory) { operation.run(); return; }`), sin restauración propia. El compañero del lote necesitará su propia regla de fallo y cursor en ambos casos | `GUM:458-507` (condición 470-473) |
| U9 | Contabilidad conservadora de almacenes pendientes: `pending` sube al programar y baja sólo en el camino de éxito; una excepción del cuerpo marca `degraded`; `isQuiescent() = pending == 0 && !degraded` | `GUM:510-609` |
| U10 | `Kernel.setUndoActive(false)` sólo pone una bandera que convierte `storeUndoInfo()` en no-op (no reinicializa el historial; `App.setUndoActive(true)` sí lo reinicializa) | `KER:4324-4342`; `APP:2818-2832` |
| U11 | Undo de una conversión manual hoy: un Undo quita puntos, lista y curva; el almacén no cambia; Redo restaura el XML idéntico con el bloque | P01; DXF1-S0 NUM-4 |

### 2.4 Instantáneas documentales

| # | Hecho | Lugar |
|---|---|---|
| S1 | El almacén vivo es **una instantánea inmutable** sustituida por intercambio de referencia; `install` no marca el documento modificado; `publish` notifica a los oyentes con protección | `SES:58`, `258-264`, `294-312` |
| S2 | `DxfReferenceStoreSnapshot.of` copia la lista y rechaza identificadores duplicados con `IllegalArgumentException` | `DxfReferenceStoreSnapshot.java:47-60` |
| S3 | Instantánea de recuperación = archivo nativo completo (almacén incluido) + preflight en `AppDNoGui` desechable | `GeoCeDGRecoverySnapshot.java:78-125` |

### 2.5 Identidad de referencias y construcciones

| # | Hecho | Lugar |
|---|---|---|
| I1 | Ids de referencia: 128 bits de `SecureRandom`, redibujados mientras el predicado `inUse` diga colisión; el predicado de `addAll` sólo conoce el almacén **vivo** | `DxfReferenceId.java:47-66`; `SES:166-176` |
| I2 | Etiquetas de construcción: `getIndexLabel(prefix)` devuelve el primer índice libre; no son identidad; el bloque de procedencia nombra la referencia por `referenceId` | `CONS:4114-4130`; `SVC:351-358` |
| I3 | La identidad de documento (UUID) puede cambiar al reprocesar XML (T2); el paso Undo conserva las etiquetas y recrea instancias | `XIO:227`; memoria `paste-undo-store-prunes-redo-and-resets-uuid` |

### 2.6 Estado modificado

| # | Hecho | Lugar |
|---|---|---|
| M1 | `isSaved()` = bandera `isSaved` **o** documento sin contenido relevante para guardar; el almacén no vacío es contenido relevante | `APP:1768-1772`; `AGC:588-592` |
| M2 | Todo cambio de usuario del almacén llama `setUnsaved()`; `install` no | `AGC:975-987` (oyente 981); `SES:294-304` |
| M3 | El servicio sólo restaura «guardado» (nunca restaura «modificado» desde «guardado»); el almacén asíncrono Undo puede marcar «modificado» **después** de un `setSaved()` | `SVC:401-403`; `UMD:100-102` |

### 2.7 Persistencia

| # | Hecho | Lugar |
|---|---|---|
| P1 | El escritor nativo escribe el almacén vivo (`referenceStoreToWrite`) antes de `geogebra.xml` | `MyXMLioJre.java:569-579`; `AGC:727-729` |
| P2 | Los estados Undo no llevan el almacén; un compañero en memoria (como U7) no se persiste | U6, U7 |

### 2.8 Cancelación, hilos y concurrencia

| # | Hecho | Lugar |
|---|---|---|
| C1 | El cálculo de aproximación es puro y cooperativo: `monitor.isCancelled()` se consulta antes de **cada** evaluación y termina con `CANCELLED` | `BSplineParamLsq.java:389-393`; `SVC:176-180` |
| C2 | En Desktop el ajuste corre en un `SwingWorker` con diálogo **modal de aplicación** y botón Cancelar (bandera atómica); el EDT espera con `worker.get()`; la creación vuelve al hilo llamante (EDT) | `CONV:151-171`, `238-297` |
| C3 | La conversión exacta no tiene paso separado: `convert` crea en el acto en el hilo llamante | `SVC:136-149` |
| C4 | Supresiones heredadas disponibles: `setNotifyConstructionProtocolViewAboutAddRemoveActive(false)` (usada por `Construction.setStep`), `setNotifyViewsActive(false/true)` (desacopla y re-añade todo), `EventDispatcher.disableListeners()` (usada por la carga Undo) | `KER:1070-1078`, `3712-3740`; `CONS:3430-3448`; `UMD:312-319` |
| C5 | No hay guardado automático en Desktop; existen temporizadores de presentación (barra de estado, diálogos Locus V2, revisión experta) | búsqueda en `org.geocedg.desktop` |

## 3. Sondas y evidencia

Carpeta de evidencia. **Copia duradera:** `artifacts/agent/dxf-batch-s0-evidence/` dentro del
worktree (ignorada por Git), copiada por el coordinador y reverificada contra `SHA256SUMS.txt`
(21 archivos, 0 discrepancias; SHA-256 de `SHA256SUMS.txt`
`a1c3094edfa43b818c214d9130a70206be88169758fb7405a247048e104c7764`). **Origen:**
`C:\Users\usuario\AppData\Local\Temp\claude\5588964541e2c4bc\9bec40fb-dc4c-41c8-b127-8f4cc31b0532\scratchpad\gate-a\s0\`
(carpeta de trabajo de la sesión, no duradera). Contenido: `evidence/`, `logs/`,
`probe-src/org/geocedg/desktop/`, `probe-init.gradle`, `SHA256SUMS.txt`.

**Órdenes** (PowerShell, directorio de proceso = raíz del worktree):

| Ejecución | Orden | Salida | Registro |
|---|---|---|---|
| run1 | `gradlew.bat :desktop:desktop:test --tests 'org.geocedg.desktop.DxfBatchS0Probe' --init-script <s0>\probe-init.gradle --console=plain` | **detenida a propósito** durante P09 `n=200` tras medir `n=25/50/100` (coste cuadrático, §10); P01–P08 completos | `logs/run1.log` |
| run2 | igual, `--tests 'org.geocedg.desktop.DxfBatchS0ProfileProbe'` | 0 | `logs/run2.log` |
| run3 | igual, `--tests 'org.geocedg.desktop.DxfBatchS0ScaleProbe'` | 0 | `logs/run3.log` |
| limpieza | `gradlew.bat :desktop:desktop:compileTestJava --console=plain` (sin *init script*) | 0 | `logs/cleanup-compile.log` |

Las sondas registran observaciones, no afirman un comportamiento esperado (salvo `assertNotNull` del
informe de importación); por eso «salida 0» no es un veredicto.

| Sonda | Casos §8.2 | Archivo de evidencia | SHA-256 |
|---|---|---|---|
| P01 | todas convertibles (composición ingenua); Undo/Redo de hoy | `evidence/P01-all-convertible-naive.txt` | `f1ee7cf2a329c6db40da777376f5aeb70f2ecc013c2db2781efb816c4403a47c` |
| P02 | mezcla convertible/aproximable; Undo/Redo único con delta; Undo sin delta (R-c actual); poda de Redo | `evidence/P02-composite-single-undo-delta.txt` | `673a07f0dca8df9ed8919edaadc57610f70010e771e11c2d836d27969dc7a907` |
| P03 | fallo de tolerancia individual; admitida no aproximable; fallo de confirmación y de serialización por entidad; continuación | `evidence/P03-mixed-failures-continuation.txt` | `a77618c26cc5fa822717b375c5f7b219bd40a7846b6d7ac3ec4cc4eefdc73795` |
| P04 | cancelación antes de la primera construcción, tras varias (compuesta e ingenua), durante un ajuste | `evidence/P04-cancellation.txt` | `4ada6831425ec0268f1a1f0708c16f654b92506fc861b4969baa173ff5522795` |
| P05 | fallo global de confirmación; límite de cadena; presupuesto R-c superado (importación y Redo) | `evidence/P05-global-failures-budget.txt` | `97c141bec4bea0e59aff7b66ed26381cfdfe61da6c37d138977ebaca34abe769` |
| P06 | save/reopen antes y después de Undo; referencias y construcciones preexistentes; ediciones fuera de Undo | `evidence/P06-save-reopen-preexisting.txt` | `bb5dc2e2b48fc2a9d31c355d9a54d2bf7dcaa4eab160505d780d1cf9f6cf9de2` |
| P07 | colisiones de identidad y remapeo; etiquetas; reimportación | `evidence/P07-identity-collisions.txt` | `9288880a35393d51ccf81b1e79b5ff97277d31e205178a4a331b059c17dbe55e` |
| P08 | cambios de estado de documento guardado | `evidence/P08-saved-state.txt` | `34fb5956b5bdb5f205b2af0e8cedaf4577bb3603b2c8680f3a1eaf26e259f7b8` |
| P09 | escala de la primitiva actual (ingenua y compuesta) | `evidence/P09-scale.txt` | `72121eac458c6d8da5dd332ad25e962dd8557c89d1d321c6dc5ee3f8cc9d07d4` |
| P10 | perfil por muestreo del coste por entidad | `evidence/P10-per-entity-cost-profile.txt` | `0b608f523fa744a682f32d4fe4131bd6ad98364c03013a58974593c92827df5f` |
| P11 | escritura de archivo y preflight con 100/1 000/10 000 referencias | `evidence/P11-archive-preflight-cost.txt` | `633d53cfcb069e50c4eb3a9051256eb289c0a03e8ead9cee3f1f8e82f2f36c80` |
| P12 | supresión de notificación de vistas (100/400 referencias), Undo/Redo del lote | `evidence/P12-view-notification-suppression.txt` | `e984a7f42144c4f4765d40171ee01c5d98200790dcadbde10acee491e8ba0bda` |

Otros archivos con su hash en `SHA256SUMS.txt`: registros `run1.log` (`8986f3ca…`), `run2.log`
(`87d19f86…`), `run3.log` (`02be8705…`); fuentes `DxfBatchS0Probe.java` (`83471aee…`),
`DxfBatchS0ProfileProbe.java` (`3005f4e1…`), `DxfBatchS0ScaleProbe.java` (`ea28c9a4…`),
`probe-init.gradle` (`b2af3775…`).

### 3.1 Resultados

| Caso §8.2 | Observación (extracto literal de la evidencia) | Lectura |
|---|---|---|
| Todas convertibles, primitiva actual ×5 (P01) | tras importar: `history=1`, `isSaved()=false`; tras 5 conversiones `history=6`, `storeSameObject=true`; 1 Undo → `curves=4`; 5 Undo → `curves=0 refs=5 undoPossible=false` | 5 pasos Undo; la importación no tiene paso; Undo nunca retira referencias |
| Mezcla convertible/aproximable, compuesta (P02) | con Undo suspendido: `history=1`, resultados `C1:EXACT_CONVERSION, C2:EXACT_CONVERSION, Q1:APPROXIMATION`; tras confirmar `historyDelta=1 … uuidChanged=false` | un único punto Undo; aproximación incluida |
| Undo/Redo con delta (P02) | un Undo: `removed=3 refs=0 curves=0 … xmlEqualsBefore=true storeEqualsBefore=true`; Redo: `refusal=null … xmlEqualsAfterCommit=true idsEqual=true namedEqual=true`; segundo ciclo idéntico | Undo único y Redo con las mismas identidades y procedencias |
| Undo sin delta = R-c de hoy (P02) | `refs=3 curves=0 … batchRefsStillInStore=true` | rompe el invariante «Undo único» |
| Poda de Redo (P02) | Undo con delta y acción nueva: `redoPossible=false … heldStillReferenced=true` | el compañero debe liberarse con su estado (la sonda lo retiene: fuga a evitar) |
| Fallo individual y continuación (P03) | `C2 … FAIL CONSTRUCTION_REJECTED … xmlUnchanged=true geosDelta=0 preInstanceKept=true`; `C3 … FAIL PERSISTENCE_NOT_EXACT … xmlUnchanged=true`; `Q2 … FAIL TOLERANCE_BELOW_NUMERICAL_FLOOR … xmlUnchanged=true`; `BIG offer=NONE`; `C4 … SUCCESS b_{3}`; al confirmar `historyDelta=1`, `refs=7 curves=3` | atomicidad individual exacta por retirada (sin reproceso XML); continuación correcta |
| Cancelación antes de la primera construcción (P04a) | tras intercambio del almacén `refs=0 … isSaved()=false savedField=false sameSnapshot=true`; tras restaurar la bandera `isSaved()=true` | el intercambio basta para el almacén, no para el estado guardado |
| Cancelación tras varias, compuesta (P04b) | `refs=0 curves=0 geos=1 history=1 … isSaved()=true … xmlEqual=true storeSame=true preInstanceKept=false uuidKept=true`; un Undo posterior no cambia nada | rollback completo; el XML reprocesado recrea las instancias preexistentes (mismas etiquetas) |
| Cancelación tras varias, ingenua (P04b') | `pendingAtCancel=1 savedRightAfterRestore=true`; después `history=4 … isSaved()=false`; un Undo posterior: `refs=0 curves=2 … orphans=2` | **incoherente**: los almacenes asíncronos llegan tras el rollback, marcan modificado y un Undo resucita construcciones huérfanas |
| Cancelación durante un ajuste (P04c) | ajuste sin cancelar `TOLERANCE_NOT_REACHED_POINT_LIMIT polls=6096 ms=4`; cancelado en la consulta 3048 → `CANCELLED pollsAfterCancel=1`; `completeApproximation` → `CANCELLED xmlUnchanged=true` | latencia de cancelación = una evaluación; nada creado |
| Fallo global de confirmación (P05a) | antes `refs=4 curves=4`; tras rollback `refs=0 curves=0 … isSaved()=true … xmlEqual=true storeSame=true` | rollback completo exacto |
| Fallo global por cadena (P05b) | capa de 1 100 bytes: `records=2`, `refs=0`, `isSaved()=true` | la importación se rechaza entera antes de mutar (R-c §5.2 ítem 6) |
| Presupuesto R-c superado (P05c, d) | `maxReferences=3`, importación de 5: `refs=0`; Redo tras importar 3 más con delta: `refusal=STORE_BUDGET_EXCEEDED … history=2 cursor=1` | rechazo entero antes de mutar; Redo debe comprobar el presupuesto **antes** de cargar |
| Save/reopen antes de Undo (P06) | `reopen after batch refs=5 curves=4 orphans=0 idsEqual=true`, mismas procedencias | persistencia y trazabilidad conservadas |
| Save/reopen después de Undo (P06) | con delta: `reopen after undo refs=2 curves=1 orphans=0`; R-c de hoy: `refs=3 curves=0` | con delta el archivo refleja el Undo; sin delta conserva referencias del lote |
| Preexistentes y ediciones fuera de Undo (P06) | modelo «instantánea completa del almacén»: `preexisting name after restore=null (rename outside Undo lost)`; delta: `preexisting name kept=renamed preexisting`; Redo: `hidden batch ref visible=false` | sólo el delta por identificador respeta las ediciones fuera de Undo |
| Etiquetas con preexistentes (P07) | con `P_{1}`, `K_{1}`, `b_{1}` ocupadas: curvas `b_{2}, b_{3}` | colisión de etiquetas resuelta por el generador; no es identidad |
| Colisión de ids (P07) | colisión forzada con un id vivo → `redrawn=true`; tras Undo, colisión forzada con un id retenido para Redo → `reused=true`; Redo → `refusal=DUPLICATE_ID …`; contra vivos + retenidos → `redrawn=true` | el predicado de acuñación debe incluir los ids retenidos por el historial |
| Reimportación (P07) | mismo archivo dos veces: `refs=4 … newIds=2` | identidades nuevas, nunca derivadas de datos |
| Estado guardado (P08) | documento vacío, sólo intercambio: `isSaved()=true savedField=false`; no vacío, sólo intercambio: `isSaved()=false`; rollback con bandera: `isSaved()=true`; documento modificado: sigue `false`; lote confirmado y Undo: `isSaved()=false` | la bandera debe restaurarse explícitamente; Undo no devuelve «guardado» (comportamiento heredado) |
| Escala, primitiva actual (P09) | `n=25 convertMs=7881`; `n=50 convertMs=31249`; `n=100 convertMs=137146` (ingenua) y `128264` (compuesta); `n=100 naive historyCommands=100` | coste cuadrático; la ruta ingenua además pierde el estado previo por `MAX_CAPACITY` |
| Perfil (P10) | con 80 curvas: `convertMs=2083 getCurrentUndoXMLms=1 selfCheckMs=0`; 491+205+78+2+1 de 849 muestras en `ConstructionProtocolViewD…updateRowHeights` desde `Kernel.notifyAdd` | el coste está en la vista Protocolo (K3), no en el XML ni en la autocomprobación |
| Supresión de vistas (P12) | `n=100 cp-suppressed createMs=1468 viewRefreshMs=662`; `n=100 views-detached createMs=445 viewRefreshMs=517`; `n=400 cp-suppressed createMs=4748`; `n=400 views-detached createMs=3287`; Undo 14–30 ms; Redo 0,6–1,9 s; filas del Protocolo coherentes (`cpRowsAfterRedo=4000`) | coste lineal (≈ 8–12 ms por entidad de 6 puntos) |
| Preflight (P11) | 100 referencias + 100 construcciones: archivo 61 KB, escritura 25 ms, preflight 1,2 s; 1 000 + 400: 292 KB, 41 ms, 3,3 s; 10 000 + 400: 1,2 MB, 159 ms, 4,2 s; heap vivo 117 MiB | un preflight completo del documento es asequible para estas composiciones (referencias pequeñas) |

## 4. Factibilidad invariante por invariante (§8.1)

«Hoy» = componer las primitivas actuales sin cambios (N llamadas a la operación manual). «A» = la
opción recomendada (§6, §7).

| Invariante | Hoy | Con A | Evidencia | Condición para A |
|---|---|---|---|---|
| Atomicidad individual | **se cumple** por entidad (retirada inversa; reproceso XML sólo si queda rastro) | se cumple | P03 | conservar el rollback por entidad del servicio, sin el `storeUndoInfo` interno (modo lote aditivo); propagar el fallo de la restauración XML (T1 sólo lo registra) como fallo **global** |
| Continuación tras fallo recuperable | se cumple | se cumple | P03 | clasificación de §5 |
| Undo único | **no**: N pasos, referencias fuera; poda a 100 | se cumple | P01, P02, P09 | un solo `storeUndoInfo` confirmado + compañero delta; enmienda R-c |
| Redo con identidades y procedencias | **no** para referencias (Undo no las quita; si se quitaran, no volverían) | se cumple: mismos ids, mismas etiquetas, mismo XML, mismos resúmenes | P02, P06 | reinserción de los registros retenidos por id; comprobación previa de presupuesto y colisión; acuñación que excluya los ids retenidos |
| Cancelación antes de confirmar | **no** con almacenes Undo asíncronos (resurrección, P04b') | se cumple | P04 | sin almacenes Undo durante el lote; restaurar XML, almacén, bandera de guardado, UUID; o, mejor, no mutar nada hasta la fase de confirmación (§7) |
| Fallo global → rollback completo | no garantizado | se cumple | P05a | detectar el fallo del almacén Undo asíncrono (U2 lo traga) por la contabilidad `degraded` (U9) y la comprobación de la lista (precedente T3) |
| Estado guardado | **no** (intercambio sin bandera; almacenes tardíos) | se cumple | P04a, P08 | capturar y restaurar la bandera, no sólo `isSaved()` |
| Separación semántica | se cumple | se cumple | todas: `orphans=0`, referencias nunca `GeoElement` | el compañero es dato del modelo de documento en el historial, no XML de construcción ni DAG |

## 5. Clasificación de fallos

**Recuperables por entidad** (la entidad queda como referencia; el lote continúa; ningún objeto
parcial; se informan en el resultado por entidad):
`NOT_OFFERED`/oferta `NONE` (admitida no convertible ni aproximable), causas de precondición
(`DEGREE_OUT_OF_RANGE`, `TOLERANCE_INVALID`, `TOLERANCE_BELOW_NUMERICAL_FLOOR`,
`POINT_LIMIT_INVALID`, `INITIAL_KNOTS_EXCEED_POINT_LIMIT`), numéricas (`SAMPLE_DESIGN_DEGENERATE`,
`RANK_DEFICIENT`, `SPAN_NOT_SPLITTABLE`, `NONFINITE_RESULT`), de parada
(`TOLERANCE_NOT_REACHED_*`, `STAGNATION`, `WORK_LIMIT_EXHAUSTED`, `VERIFICATION_NOT_PASSED`),
`CONSTRUCTION_REJECTED` y `PERSISTENCE_NOT_EXACT` **siempre que** el rollback por entidad deje el XML
idéntico (P03 lo mide en cada intento).

**Globales** (invalidan la transacción; rollback completo al estado previo):
rechazo de la importación (`STRING_TOO_LONG`, `STORE_BUDGET_EXCEEDED`, archivo ilegible o sin
registros admitidos si se elige crear construcciones); cancelación del usuario en cualquier fase;
fallo de la restauración XML de un rollback por entidad (hoy sólo registrado, T1); fallo de una
comprobación de integridad del lote (huérfanos ≠ 0, una construcción que nombra un id ajeno al lote,
uso del almacén sobre presupuesto, XML no serializable); fallo o duda del almacén Undo único
(`degraded`, lista inesperada, XML del comando distinto del esperado); fallo del preflight del
documento si se adopta (S0-P8); cambio del documento o del almacén entre preparación y confirmación;
`OutOfMemoryError` (nunca vía de control: se evita con el límite de §10).

`CANCELLED` dentro de un ajuste es global cuando procede del botón del lote; si el diseño permitiera
«omitir esta entidad», sería por entidad. Es una decisión de N0.

## 6. Opciones de diseño (§8.3)

### 6.A Operación documental compuesta con compañero de delta (recomendada)

**Forma.** Fase 1, fuera del documento (trabajador): leer el DXF, admitir registros, clasificar,
calcular conversiones exactas (puras) y ajustes con cancelación cooperativa; ninguna mutación, de
modo que cancelar es descartar. Fase 2, en el EDT bajo diálogo modal: barrera de quiescencia del
gestor Undo (precedente T3), captura (almacén = referencia inmutable, XML de construcción, bandera
de guardado, UUID, archivo, historial y cursor), suspensión de almacenes Undo y de la notificación de
la vista Protocolo, acuñación de ids contra vivos ∪ retenidos, instalación del almacén candidato,
creación por entidad con rollback local, comprobaciones de integridad del lote, reactivación,
**un** `storeUndoInfo` confirmado (espera de quiescencia y comprobación de la lista), y registro del
compañero `{ids añadidos}` en ese estado. Ante cualquier fallo global: reproceso del XML capturado,
reinstalación del almacén capturado, restauración de bandera y UUID; el historial no se tocó.

| Aspecto | Valoración |
|---|---|
| Invariantes | los ocho (§4) |
| Cambios necesarios | servicio: modo lote aditivo sin `storeUndoInfo` y con propagación del fallo de restauración; sesión: retirada/reinserción por ids y conjunto de ids retenidos para la acuñación; `GeoCeDGUndoManager`: compañero de delta y regla de cruce en `undo()`/`redo()`; orquestador nuevo fuera del kernel; Desktop: diálogo |
| ¿Cambia la semántica compartida? | no la del kernel ni la de `UndoManager`/`UndoManagerD`; sí la semántica GeoCeDG de Undo para el paso de lote (§9) y el contrato R-c (§8) |
| Memoria / rendimiento | almacén: el compañero retiene referencias a registros inmutables ya existentes (coste por punto Undo ≈ lista de ids; tras Undo, los registros retirados siguen vivos mientras exista el estado Redo, con sus teselaciones: relación con `DEBT-INTEROP-TESS-MEM`); construcción: el estado Undo es un XML completo como cualquier paso (570 KB para 100 curvas de 6 puntos, P09) |

### 6.B Confirmaciones por entidad envueltas en un rollback de lote con instantáneas

Cada entidad confirma como hoy (un `storeUndoInfo` por entidad), y el lote se envuelve en una
instantánea documental (archivo nativo de recuperación o XML) para cancelar, más un encadenado
posterior de los N comandos (`stitchToNext`) para que Undo los recorra juntos.

| Aspecto | Valoración |
|---|---|
| Invariantes | Undo único sólo para construcciones y sólo si N < 100 (U4); referencias fuera de Undo igual que hoy; cancelación con almacenes asíncronos pendientes incoherente salvo barrera y `detach` (P04b'); el estado guardado lo marcan almacenes tardíos |
| Cambios | encadenado de comandos de instantánea (uso nuevo de `stitchToNext`, hoy sólo para comandos de acción), barreras por entidad, instantánea nativa con preflight por lote, y aun así el delta del almacén |
| Semántica compartida | el encadenado de instantáneas y la capacidad 100 son del `UndoManager` compartido: cambiarlos es upstream |
| Coste | N archivos temporales de XML completo (O(N × documento) en disco y tiempo) además del coste de vistas |

**Rechazada**: no cumple Undo único más allá de 99 entidades sin tocar el gestor compartido, y no
resuelve las referencias.

### 6.C Reutilizar la maquinaria de inserción (T3/T4)

Barrera de quiescencia + instantánea nativa verificada + `detach` del historial + línea base temporal
+ certificado + reinstalación + un almacén propio, y aislamiento ante fallo grave.

| Aspecto | Valoración |
|---|---|
| Invariantes | rollback global y confirmación única robustos; **no** aporta el delta del almacén (Undo/Redo de referencias), que sigue necesitando A |
| Coste | la instantánea nativa con preflight cuesta 1,2–4,2 s y hasta 117 MiB de heap vivo en las composiciones de P11; R-c C-4 midió ≈ 464–480 MiB de heap mínimo para un ciclo completo en el peor caso admisible del presupuesto: hacerlo en **cada** lote es caro y se acerca al margen estrecho de C-4 |
| Uso propuesto | sólo como **último recurso** (S0-P11 de N0): si el reproceso del XML capturado fallara, recuperar desde una instantánea nativa o entrar en aislamiento; nunca como camino normal |

### 6.D Alternativas descartadas por la evidencia

- **Instantánea completa del almacén en cada estado Undo** o en el estado del lote: revierte ediciones
  hechas fuera de Undo (P06: el renombrado de una referencia preexistente se pierde).
- **Inferir qué referencias quitar comparando datos o coordenadas**: prohibido (§14) e innecesario;
  el delta es por identificador acuñado en la propia transacción.

## 7. Recomendación

Adoptar **A** como arquitectura del lote, con estos elementos que la evidencia hace obligatorios:

1. **Fase de preparación sin mutación** (todo lo que puede fallar o durar: lectura, admisión,
   clasificación, ajustes). La cancelación en esta fase no necesita rollback.
2. **[SUPERADO EN R2: el autor rechaza una creación larga no cancelable; R2.3]** **Fase de confirmación en un único bloque EDT** bajo diálogo modal, con Undo suspendido
   (`Kernel.setUndoActive(false)` o, preferible, un modo lote del servicio que no llame
   `storeUndoInfo`) y **notificación de la vista Protocolo suspendida** (`KER:1070`, como
   `Construction.setStep`), seguida de `getData().initView()` o `setNotifyViewsActive(true)`. Sin esta
   supresión la confirmación es cuadrática (P09/P10/P12).
3. **Rollback global** por reproceso del XML capturado + reinstalación del almacén capturado +
   restauración de la bandera de guardado y del UUID; verificación por comparación del XML; último
   recurso: instantánea nativa / aislamiento (C).
4. **Confirmación única verificable**: almacén Undo tras barrera de quiescencia, espera acotada, lista
   con exactamente un comando nuevo cuyo XML público es el esperado (precedente `INS:2060-2065`);
   `degraded` o lista inesperada → fallo global. **Esperar no basta:** si el almacén final falla o
   agota la espera, su hilo puede seguir pendiente y aterrizar **después** del rollback, añadiendo un
   estado con el lote y marcando el documento modificado (el patrón de resurrección de P04b'). El
   protocolo debe **neutralizar** ese almacén antes de dar el rollback por terminado: el único
   mecanismo existente es la barrera de generación de `UndoManagerD` (un almacén programado para una
   generación anterior se borra sin añadirse ni podar ni notificar, `UMD:86-93`), que sólo avanza
   `commitUndoBaseline` (`UMD:209-223`); por eso el rollback tras un almacén final dudoso debe
   apartar el historial y confirmar una línea base dentro del monitor del gestor, como la barrera
   de inserción (`INS:1756-1806`, `GUM:647-681`), y reinstalar después los comandos originales.
   Esto no se sondeó con un fallo inyectado (R2).
5. **Compañero de delta** en `GeoCeDGUndoManager` (patrón U7): Undo, *después* de cargar con éxito el
   XML previo, retira por id las referencias del lote aún presentes y las retiene con su versión
   actual; Redo, *antes* de cargar, comprueba presupuesto e identidad (sin duplicados), y tras cargar
   reinserta los mismos registros; el compañero se libera con su estado (poda, línea base, historial).
6. **Acuñación** contra ids vivos ∪ ids retenidos por estados Redo existentes.
7. **Límite de objetos por lote** fijado por el autor sobre medición (§10).

## 8. Conflicto con R-c y enmienda PROPUESTA

**Conflicto.** R-c dice: «It creates no `GeoElement`, is not part of `Construction`, of its XML, **of
Undo/Redo**» (§0); fila *Import*: «no Undo step» (§7); fila *Undo / Redo*: «never adds, removes or
changes references» (§7); «Unchanged: … the Undo managers» (§13); §16 pide parar si hace falta «a
change to … Undo». La decisión autoral 3 y el invariante «Undo único» exigen que el Undo de un lote
confirmado retire las referencias del lote y que su Redo las restituya. Las dos reglas no pueden
cumplirse a la vez para el lote: la contradicción es directa y requiere decisión del autor. El
resto de R-c es compatible: la separación semántica (no `GeoElement`, no DAG, no XML de construcción)
se conserva, porque el compañero vive en el historial como dato del modelo de documento.

**Texto PROPUESTO** (no aplicado; `reference-store.md` no se edita en esta línea):

> **§7.3 Batch import step (amendment proposed by `PRE-G9B-MAINT-A-DXF-BATCH-S0`, pending author
> decision).** A DXF batch import confirmed by `cedg-dxf-batch-import/v1` (candidate) is the single exception to the
> rows *Import* and *Undo / Redo* of §7. Its confirmation stores exactly one Undo step of the
> construction history, and that step carries an immutable in-memory companion listing, by `id`,
> the references the batch admitted. Undo across that step, after the previous construction state
> has been loaded successfully, removes from the store the listed references still present and
> retains their current records (name, visibility and export preference included); a listed
> reference removed meanwhile by the user is not retained. Redo across that step first refuses,
> changing nothing, when a retained `id` is already in the store or when the store with the
> retained records would exceed the budget of §5.3; otherwise it loads the construction state and
> reinserts the retained records with the same `id`s, never minted again. While a retained record
> can be redone, its `id` counts as in use for minting (§6). The companion is never written to the
> document, to the construction XML, to the clipboard or to the export; it is discarded with its
> Undo step (Redo pruned, history capacity, baseline, document transition). Undo and Redo of any
> other step, and every other store operation (import of references only, show, hide, rename,
> remove, preference), stay outside Undo as §7 states. References remain external data: the
> companion creates no `GeoElement`, no DAG entry and no construction dependency. §13 is read with
> one addition: `GeoCeDGUndoManager` (GeoCeDG-owned) applies the companion; the inherited Undo
> managers are unchanged. The stop condition of §16 on «a change to … Undo» does not apply to this
> GeoCeDG-owned companion.

Consecuencias que el autor debe ver: (i) por primera vez un Undo de usuario cambia el almacén (sólo
el del lote); (ii) un Redo puede **rechazarse** con mensaje (presupuesto o id), algo nuevo para el
usuario; (iii) un lote sin ninguna construcción creada sigue siendo un paso Undo que retira sus
referencias (U3); si el autor prefiere que «importar sólo referencias» siga fuera de Undo, el
contrato del lote debe decirlo y entonces ese modo no usa el compañero.

## 9. Análisis del cambio de semántica Undo (§8.3)

| Punto | Contenido |
|---|---|
| Contrato afectado | `cedg-reference-store/v1` §0, §7, §13, §16 (enmienda §8); ADR 0044 decisión de Undo; la semántica de Undo de documentos GeoCeDG para el paso de lote. **No** afecta a `UndoManager` (compartido), `UndoManagerD` (upstream Desktop), `MyXMLHandler`, `Construction`, `<construction>`, ni al formato de archivo |
| Punto mínimo de integración | `GeoCeDGUndoManager`: (1) registrar el compañero en `captureUndoXML`/`createUndoState` por identidad del XML capturado, como `pendingNativeStates` (`GUM:328-350`), componiendo con `NativeFileAppState` cuando ambos apliquen; (2) en `undo()`/`redo()` (`GUM:458-468`) identificar el comando cruzado (cursor antes de operar) y aplicar el delta tras la carga correcta / comprobar antes de cargar en Redo; (3) liberar en `delete()` del estado. Más: `GeoCeDGDxfReferenceSession` (retirada/reinserción por ids como intercambios no lanzadores; conjunto de retenidos para `mint`), servicio en modo lote |
| Alternativas | gestores Undo con estados multi-entrada (archivo con `geocedg_references.xml` en cada estado): cambia upstream `UndoManagerD`/`MyXMLioJre.readZipFromMemory` y revierte ediciones fuera de Undo; instantánea completa del almacén por estado (P06, rechazada); dejar las referencias fuera de Undo (incumple la decisión 3) |
| Impacto upstream | ninguno previsto: los métodos usados son ganchos `protected` de `UndoManagerD` ya sobrescritos por la clase GeoCeDG. El uso de `setNotifyConstructionProtocolViewAboutAddRemoveActive` y de `Kernel.setUndoActive` es uso de API pública existente, no modificación |
| Persistencia | el compañero no se persiste; un documento guardado tras el lote contiene las referencias y construcciones; tras Undo, no las contiene (P06); reabrir comienza un historial nuevo (sin Redo del lote), como para cualquier paso |
| Riesgos de compatibilidad | usuarios de A-DXF0-RC verán que el Undo del lote quita referencias (sólo ese paso); Redo rechazable; retención de registros (y teselaciones) mientras viva el estado Redo; orden de almacenes asíncronos (resuelto con barrera y confirmación); interacción con `NativeFileAppState` y con estados de distribución de controles (`ControlLayoutFileState`, `UMD:119-150`) que también son subclases de `FileAppState` |
| Pruebas de regresión | §13 |

## 10. Memoria y rendimiento bajo el presupuesto R-c

- **[SUPERADO EN R2: «lineal» retirado; R2.7]** **Coste por entidad.** Con la vista Protocolo notificada por alta: O(N²) (P09: 100 referencias
  ≈ 128–137 s). Con la notificación suprimida: lineal, ≈ 8–12 ms por referencia de 6 puntos
  (P12, 400 referencias: 3,3 s de creación + 1,6 s de reacople con las vistas desacopladas; 4,7 s
  + 1,4 s de `initView` con sólo el conmutador de la vista Protocolo). Extrapolación lineal **no medida**: 10 000 referencias pequeñas ≈ 1,5–2
  minutos de EDT bajo diálogo modal.
- **Objetos.** Cada construcción R2 crea exactamente `c + 4` objetos etiquetados (`SVC:308-349`):
  `c` puntos libres (`SVC:311-317`), la lista de nudos `K` (`SVC:322-330`), y del comando
  `BSpline({P…}, p, K)` la lista de puntos promovida a objeto dependiente y el grado literal promovido
  a número independiente (las entradas que el bucle `SVC:341-346` añade; nombres `l1` y `a` en
  DXF1-S0 §2) más la curva (`SVC:347`). Medido: 10 objetos por referencia de 6 puntos (P09
  `geosPerRef=10.0`, `= 6 + 4`). Con el presupuesto R-c
  (1 500 000 valores), el número de puntos de control admitidos puede llegar a unos 300 000 si todas
  las referencias son convertibles; eso serían ≈ 300 000 `GeoElement` libres, más XML Undo del
  orden de 570 KB por cada 1 000 objetos (P09), es decir ≈ 170 MB de XML por punto Undo, más el
  coste de Redo (P12: 1,9 s para 4 000 objetos). **No medido**; claramente fuera del margen de una
  JVM de 1 GiB con el resto de C-4 (margen estrecho ya registrado; `DEBT-INTEROP-TESS-MEM`).
- **Conclusión.** El presupuesto R-c no es un límite viable para las construcciones del lote. Hace
  falta un límite propio (`BATCH_OBJECTS_MAX`, contado como **Σ(c + 4)** sobre las construcciones planificadas, según el
  recuento anterior; una fórmula Σ(c + 2) subestimaría en 2 objetos por construcción) fijado por el
  autor sobre una medición de memoria con objetos reales (no se midió aquí por encima de 4 000
  objetos). Por encima del límite, el lote debe ofrecer sólo referencias o un subconjunto elegido.
- **Preflight completo del documento** (S0-P8 de N0): 1,2–4,2 s y archivos de 61 KB–1,2 MB en P11
  (referencias pequeñas); el caso a presupuesto completo no se midió aquí y C-4 da su orden de magnitud.
- **Compañero.** Coste propio despreciable (lista de ids); el coste real es retener registros tras
  Undo mientras exista Redo.

## 11. Respuestas a los puntos `[S0-Pn]` del contrato candidato N0

| Punto | Respuesta | Evidencia |
|---|---|---|
| S0-P1 confirmación única | **sí**: barrera de quiescencia, un `storeUndoInfo`, espera acotada, lista con un comando nuevo (`historyDelta=1`); el fallo del cuerpo asíncrono no se propaga (U2) pero se detecta como `degraded` (U9). La inyección de un fallo del almacén Undo **no** se sondeó | P02, P03; `UMD:86-109`; `GUM:510-609`; precedente `INS:2060-2065` |
| S0-P2 compañero inmutable sin upstream | **sí por código** (patrón U7); la sonda lo modeló fuera del gestor por identidad del `UndoCommand` | `GUM:328-377`; P02 |
| S0-P3 cruce y Redo rechazable | **sí**: delta aplicado tras la carga; Redo rechazado antes de cargar con cursor intacto (`history=2 cursor=1`) por presupuesto y por id duplicado | P02, P05d, P07 |
| S0-P4 primitiva de rollback | retirada inversa por entidad (exacta, conserva instancias, P03); para el lote, reproceso del XML capturado (exacto en XML, etiquetas, UUID observado conservado; **recrea instancias**, `preInstanceKept=false`) + almacén + bandera; historial intacto porque no hubo almacenes. La selección y el modo no se midieron: restaurarlos como `INS:355-382`. **No aplicable tal cual** a documentos con distribución de controles (`processXMLString` la rechaza, R8) y no caracterizado con estados nativos Locus V2 | P03, P04b, P05a |
| S0-P5 R2 sin `storeUndoInfo` | **sí** con Undo suspendido: ningún almacén ni poda durante el lote (`history=1`) y rollback por entidad exacto a mitad de lote | P02, P03 |
| S0-P6 estado guardado | restaurable exactamente si se captura la bandera (no `isSaved()`); Undo/Redo heredados no restauran «guardado» | P04a, P08 |
| S0-P7 ceder el EDT entre entidades | **no medido**. Hechos: sin guardado automático; temporizadores de presentación; oyentes de scripts y animación pueden actuar en un EDT libre; la supresión de vistas cambia el coste de forma decisiva. Recomendación: una sola pasada EDT con cancelación sólo en preparación, salvo que la implementación demuestre una cesión segura **[SUPERADO EN R2.3]** | C4, C5; P12 |
| S0-P8 preflight con almacén candidato | **sí** para documentos con 100/1 000/10 000 referencias pequeñas y hasta 400 construcciones (1,2–4,2 s); a presupuesto completo, no medido (C-4) | P11 |
| S0-P9 escala | 100 y 400 medidos; 1 000 y 10 000 construcciones **no** medidos (extrapolación §10) | P09, P10, P12 |
| S0-P10 intercambios del almacén | **sí**: `install` es un intercambio no lanzador sin marcar modificado; retirada y reinserción por ids funcionan como intercambios | P02, P04a, P06; `SES:258-304` |
| S0-P11 último recurso | factible por código (T3/T4); no sondeado | §6.C |
| S0-P12 regla de acceso | la misma del servicio: `RuntimeFeatureService.mayCreateLocusV2` | `SVC:250` |

## 12. Riesgos y condiciones de parada (§14)

| Condición | Estado | Motivo |
|---|---|---|
| Contradicción con una especificación aprobada | **presente, documentada, no bloquea S0** | R-c §0/§7/§13/§16 frente a la decisión autoral 3 (§8). Requiere decisión del autor antes de implementar |
| Ampliación normativa sustantiva no autorizada | **condicionada** | la enmienda de §8 se presenta como texto propuesto; no se aplica |
| Modificar kernel o Undo general | **no se dispara** | integración en `GeoCeDGUndoManager` (propio); kernel y gestores heredados sin cambios |
| Identidades inferidas por datos o coordenadas | **no se dispara** | delta por ids acuñados; P07 confirma ids nuevos en la reimportación |
| Atomicidad del lote imposible | **no se dispara** | P02, P03, P05a con el prototipo A |
| Rollback tras cancelación imposible | **no se dispara** con A; **sí** con la composición ingenua (P04b') | la cancelación ingenua resucita construcciones huérfanas: no debe implementarse así |
| Pérdida de persistencia o trazabilidad | **no se dispara** | P06: ids, procedencias y huérfanos = 0 tras guardar/reabrir antes y después de Undo |
| Verificación obligatoria fallida | no aplica (sin verificación de producto en S0) | — |

Riesgos residuales: (R1) coste y memoria con muchas referencias (§10) — necesita límite del autor;
(R2) el fallo del almacén Undo asíncrono sólo es observable indirectamente (U9) — la implementación
debe probarlo con inyección; (R3) el rollback por reproceso recrea instancias (selección, modo,
vistas): restaurar como la inserción; (R4) T1 traga el fallo de la restauración XML: en modo lote
debe ser fallo global; (R5) retención de registros tras Undo mientras exista Redo
(`DEBT-INTEROP-TESS-MEM`); (R6) composición del compañero con `NativeFileAppState` y
`ControlLayoutFileState`; (R7) scripts globales u oyentes que reaccionen a altas durante la
confirmación (suspender oyentes como la carga Undo, C4); (R8) **documentos con distribución de
controles**: `getCurrentUndoXML` emite el atributo de distribución en `<construction>`
(`CONS:1588-1597`) y `processXMLString` lo rechaza antes de limpiar el documento
(`XIO:216-220` → `rejectControlLayoutInGenericXml`, `XIO:436-441`, `ControlLayoutException`). En un
documento con distribución de controles, el rollback de lote por reproceso del XML capturado **no
es aplicable** tal cual, y el rollback por entidad del servicio, si llegara a su rama de
reproceso (`SVC:393-399`), fallaría y sólo registraría el fallo (T1). La recuperación debe usar la
ruta de instantánea de construcción que admite la distribución (la del Undo nativo, `UMD:162-185`)
o la instantánea nativa (C); las fixtures de este S0 **no** tenían distribuciones de controles ni
estados nativos Locus V2, así que ninguna de las dos situaciones está caracterizada; (R9) almacén
Undo final pendiente tras un fallo o una espera agotada: debe neutralizarse con la barrera de
generación (§7 punto 4), no sólo esperarse; si no, reaparece el patrón de resurrección de P04b'.

## 13. Casos que la implementación futura debe probar

1. Todas convertibles: un punto Undo; Undo quita construcciones y referencias del lote; Redo con los mismos ids, etiquetas, XML y `definitionDigest`.
2. Mezcla convertible/aproximable/no aproximable/fallo de tolerancia: resultado por entidad tipado; continuación; ningún objeto parcial (XML idéntico antes y después de cada fallo).
3. Fallos inyectados por entidad: creación (`CONSTRUCTION_REJECTED`) y autocomprobación (`PERSISTENCE_NOT_EXACT`).
4. Fallo inyectado de la restauración XML por entidad → fallo global con rollback completo.
5. Cancelación: antes de la primera construcción; tras varias preparadas; durante un ajuste (latencia ≤ una evaluación); en la fase de confirmación si se permite.
6. Fallo global inyectado en: integridad del lote, preflight, almacén Undo (cuerpo asíncrono que lanza → `degraded`), lista Undo inesperada.
7. Ninguna resurrección: tras cualquier cancelación o fallo, un Undo y un Redo posteriores no reintroducen objetos ni huérfanos.
8. Estado guardado: documento guardado vacío y no vacío, documento modificado; cancelación, fallo, confirmación, Undo y Redo.
9. UUID del documento, archivo actual, selección y modo tras rollback.
10. Save/reopen tras el lote y tras su Undo; Save As; huérfanos = 0; ids estables.
11. Referencias y construcciones preexistentes intactas por el lote, su Undo y su Redo; etiquetas ocupadas.
12. Ediciones fuera de Undo entre el lote y su Undo (renombrar, ocultar, preferencia, quitar una referencia del lote, quitar una preexistente) y su efecto en Redo.
13. Redo rechazado por presupuesto y por id duplicado: nada cambia, cursor incluido.
14. Acuñación con colisión forzada contra un id vivo y contra un id retenido para Redo.
15. Poda de Redo (acción nueva tras Undo), capacidad del historial y línea base: el compañero se libera y sus ids dejan de estar reservados.
16. Presupuesto R-c superado en la importación del lote: rechazo entero antes de mutar.
17. Lote sin ninguna construcción creada (según la decisión de §8 iii).
18. Escala: 100, 400 y el límite propuesto; tiempo lineal con la vista Protocolo suspendida; filas del Protocolo coherentes tras confirmar, Undo y Redo.
19. Interacción con un historial que contiene `NativeFileAppState` (Locus V2) y estados de distribución de controles.
20. Lote en un documento **con distribución de controles** y en uno con objetos Locus V2 nativos: cancelación, fallo global por entidad y de lote, Undo y Redo; el rollback restaura la distribución exactamente sin pasar por `processXMLString` genérico (R8).
21. Almacén Undo final que falla o agota la espera y aterriza **después** del rollback (hilo retenido, p. ej. reteniendo el monitor del gestor): queda neutralizado por la barrera de generación; ningún estado del lote reaparece, ni en Undo/Redo posteriores ni en el estado guardado (R9).
22. Separación semántica: las referencias nunca son `GeoElement`, el XML de construcción no las contiene, ninguna construcción depende de ellas.

## 14. Pruebas duraderas

No se añadió ninguna prueba versionada (requeriría registro PHASE). Se **propone** que la
implementación `PRE-G9B-MAINT-A-DXF-BATCH` convierta P02, P03, P04 (incluida la resurrección de P04b'
como regresión negativa de la ruta ingenua), P05, P06, P07, P08 y P12 en pruebas Desktop
registradas, con sus fixtures generadas en código como en esta sonda.

## 15. Archivos

| Archivo | Cambio |
|---|---|
| `docs/validation/pre_g9b_maint_a_dxf_batch_s0_characterization_report.md` | nuevo (este informe) |

Ningún archivo de producto, especificación aprobada, `AGENTS.md`, `CLAUDE.md` ni prompt cambia. Sin
commit: el coordinador lo registra.

## R2. Revisión 2 — respuesta a la resolución focal del autor (2026-11-27)

Base de esta revisión: rama en `2743d404` (los cambios de producto siguen siendo **ninguno**).
Autoridad: resolución focal del autor §5 (DB-10), §6 (B1), §7 (atomicidad, disposiciones de
control, presupuesto, rendimiento), §8, §12, §14. Toda cifra es una medición de una estación y de
un JVM de pruebas Desktop (Java 17, heap máximo 512 MiB). Ninguna sonda exploratoria se eleva aquí
a garantía normativa: «demostrado» significa «observado en las sondas citadas, en las condiciones
citadas».

### R2.1 Método y evidencia

Mismo método que §1 (sondas de laboratorio JUnit compiladas contra el worktree por un *init script*
que añade `s0/probe-src` y `s0-r2/probe-src`). Clases nuevas: `DxfBatchR2Support` (estado documental
completo `FullState`; protocolo de transacción `Txn`), `DxfBatchR2UndoProbe` (B1),
`DxfBatchR2LayoutProbe` (disposiciones de control y estado nativo Locus V2),
`DxfBatchR2CommitProbe` (preparar fuera del documento, confirmar), `DxfBatchR2MechanismProbe`
(mecanismo del coste), `DxfBatchR2HostProbe`, `DxfBatchR2DebugProbe` y `DxfBatchR2Debug2Probe`
(anfitrión de preparación, punto R2-6 de N0). `FullState` compara: XML completo del documento (con
disposición de controles, título y vistas), XML de construcción, identidad y entradas del almacén,
UUID, archivo actual, bandera de guardado e `isSaved()`, historial Undo por **identidad** de comando
y cursor, almacenes pendientes, `degraded`, selección, modo, disposición de controles, curvas,
huérfanos y, cuando procede, el estado nativo de los puntos Locus V2.

**Evidencia duradera:** `artifacts/agent/dxf-batch-s0-r2-evidence/` en el worktree (ignorada por
Git; 30 archivos; `SHA256SUMS.txt` con SHA-256
`58b005612d8f9239307cde666894c28f77abda38d1776d51f727792d9cc1b550`; reverificada tras la copia:
30 archivos, 0 discrepancias). Origen: `…\scratchpad\gate-a\s0-r2\`. La evidencia de la revisión 1
en `artifacts/agent/dxf-batch-s0-evidence/` no se tocó y se reverificó (21 archivos, 0
discrepancias; `SHA256SUMS.txt` `a1c3094e…`). Ese conjunto contiene además `logs/cleanup-compile.log`,
que su `SHA256SUMS.txt` no lista; el coordinador lo registró en `SHA256SUMS-addendum.txt` (SHA-256
`57f6290930470b3c1338cd0b9f4e0fee4597df8828cec67c3bb986114ce91df3`) sin modificar `SHA256SUMS.txt`
(`a1c3094e…`).

| Ejecución | Orden (`gradlew.bat :desktop:desktop:test … --init-script <s0-r2>\probe-init.gradle --console=plain`) | Salida | Nota |
|---|---|---|---|
| r2-run1 | `--tests …DxfBatchR2UndoProbe --tests …DxfBatchR2LayoutProbe` | 1 | B1 completo (8 casos PASSED); el fixture de disposición falló al construir el panel (control no elegible); corregido |
| r2-run2 | `--tests …DxfBatchR2LayoutProbe` | 0 | L1 a L3 |
| r2-run3 | `--tests …DxfBatchR2CommitProbe` | 1 | tamaños 50 a 2 000 completos; **4 000 referencias: `Java heap space`** en la preparación (JVM de 512 MiB) |
| r2-run4 | `--tests …CommitProbe.c3CancelDuringPreparation --tests …DxfBatchR2HostProbe --tests …DxfBatchR2MechanismProbe` | 0 | cancelación, anfitrión, mecanismo |
| r2-run5 a r2-run7 | `--tests …DxfBatchR2DebugProbe`, `…Debug2Probe` (dos veces) | 0 | causa de la rematerialización indefinida (R2.5) |
| limpieza | `gradlew.bat :desktop:desktop:compileTestJava` sin *init script* | 0 | y borrado de los `TEST-*` y copias `stash-dir` de las sondas |

| Archivo de evidencia | SHA-256 |
|---|---|
| `evidence/R2-B1-late-undo-store.txt` | `07399fed241825a2946c449a90ea1fd5e5f92d4567d1d00e0015c411cc3eb28e` |
| `evidence/R2-layout-native-state.txt` | `fb91c790f7a114670fc28bcfdd5a4328b050ef9ec17efb4709698e8439ee26c9` |
| `evidence/R2-commit-time.txt` | `167a819912a0ade5ce380d635dc757c88a47bba7435e2fb509cc155006f502af` |
| `evidence/R2-mechanism.txt` | `459ffae16879a4aecaf193de886819b10cbe6bdd54ab47a10cc3bf3432ba24c7` |
| `evidence/R2-6-preparation-host.txt` | `c462d931c924468a2ff84add28531757924158e90d24383bc7b9ce5c304ec86c` |
| `evidence/R2-6b-rematerialization-debug.txt` | `30f05222cfdb354c10625e9702c2c3fbb5aa9a0224aca2bda77cd75653de838c` |
| `evidence/R2-6c-rematerialization-routes.txt` | `3af208d975ea4ae140ada0ce21fd9765ad7eee797947bcfafbdb54ba05cad007` |

### R2.2 (b) B1 — almacén Undo asíncrono tardío

**Hechos de código verificados.** `UndoManagerD.storeUndoInfo` lanza un hilo por almacén
(`UMD:66-78`); el cuerpo `doStoreUndoInfo` es `synchronized` sobre el gestor y comprueba la
**generación** antes de cualquier efecto: si la generación programada ya no es la vigente, borra el
estado y **retorna** sin añadir, podar, `notifyUnsaved` ni `onStoreUndo` (`UMD:86-93`); la generación
sólo avanza en `commitUndoBaseline`, también `synchronized` (`UMD:209-223`); `GeoCeDGUndoManager`
pone a cero su contabilidad en ese mismo punto (`GUM:546-558`) y aparta y reinstala el historial con
los mismos objetos (`detach`/`attach`, `GUM:647-681`); una excepción del cuerpo se traga y marca
`degraded` (`UMD:103-108`, `GUM:573-591`).

**Protocolo probado (`Txn`):** al empezar, bajo el monitor del gestor y tras quiescencia: `detach`
del historial y línea base temporal (generación +1); trabajo con Undo suspendido; en rollback, bajo
el monitor: restauración de la construcción desde la línea base temporal por el lector Undo nativo,
**línea base de cierre** (generación +1 otra vez), `attach` de los comandos originales, y después
almacén, UUID, archivo y bandera de guardado. La espera de quiescencia se hace **fuera** del monitor
(`DxfBatchR2Support.java:218`): `doStoreUndoInfo` es `synchronized` sobre el gestor (`UMD:86`), de
modo que esperar con el monitor tomado impediría terminar al almacén esperado. Un almacén **ajeno**
pendiente al empezar (o `degraded`) debe provocar el **rechazo** de la operación, no su absorción en
el historial temporal, como hace la barrera de Insertar archivo (`INS:1730-1749`); la sonda sólo
esperó la quiescencia y no probó ese rechazo.

| Caso (§6.1 de la resolución) | Observación tras unir el hilo del almacén y esperar | Resultado |
|---|---|---|
| S1 cancelación antes del registro Undo | `declared: diff=[]`, `settled: diff=[]` | rollback completo y estable |
| S2a tarea pendiente + espera agotada (monitor ocupado, 300 ms) + cancelación; documento **guardado** | `quietWithinTimeout=false storeThreads=1`; `declared diff=[]`; `settled diff=[]`, `storeThreadsStillAlive=0`; acción posterior + Undo: `curves=1 orphans=0` | la tarea tardía terminó **descartada**; ninguna mutación tras declarar el rollback |
| S2a' igual, documento **previamente modificado** | `settled diff=[]`, `savedField=false` conservado | idem |
| S2b el almacén aterrizó (carrera con la espera) y luego cancelación | `landed: historySize=2 savedField=false`; `settled diff=[]` | el estado de lote y la marca «modificado» se deshacen |
| S2c **ingenuo** (sin barrera) | `declared diff=[pending]`; `settled diff=[savedField, isSaved, historySize, cursor, historyCommandIdentity]`; acción posterior + Undo: `curves=5 orphans=4` | **resurrección** de construcciones canceladas con huérfanos |
| S2d barrera inicial **sin** línea base de cierre (sólo `attach`) | mismo resultado que S2c (`curves=5 orphans=4`) | `attach` no avanza la generación: no basta |
| S3 error inyectado del almacén Undo (`storeUndoInfo` con XML privado sin compañero, `GUM:341-343`) | `afterFailedStore: degraded=true pending=1 historySize=1`; tras rollback `settled diff=[]`, `degraded=false` | el fallo se detecta por `degraded`; el cierre restablece la contabilidad |
| S4 confirmación (punto de linealización) y Undo/Redo | `historyGrowth=1`; Undo frente a antes: `documentXml` igual (difieren identidad del almacén, bandera de guardado, tamaño e identidad del historial, todos esperados); Redo frente a confirmado: sólo `storeIdentity` (mismas entradas) | un único paso; Redo con las mismas referencias |
| h3 almacén **síncrono** del paso de lote | `ms=1 newThreads=0 historySize=2 pending=0 degraded=false quiescent=true`; Undo y Redo correctos | posible con un método GeoCeDG que usa sólo miembros `protected` heredados (`createUndoState`, `maybeStoreUndoCommand`, `pruneStateList`, `notifyUnsaved`); prototipo de sonda instalado por reflexión |

**Comparación de mecanismos.**

| Mecanismo | Correspondencia con el código | Evidencia | Valoración |
|---|---|---|---|
| Barrera de finalización (esperar quiescencia) | `isQuiescent` (`GUM:607`) | S2c: tras una espera agotada la tarea aterriza más tarde | **insuficiente** sola |
| Invalidación por generación transaccional | `undoHistoryGeneration` (`UMD:86-93`, `209-223`); precedente de Insertar archivo (`INS:785-805`, `2357-2373`) | S2a, S2a', S2b, S3 | **demostrada**; exige la línea base **de cierre** (S2d lo prueba) |
| Serialización de confirmaciones | el cuerpo del almacén y la línea base son `synchronized` sobre el gestor | S2a: el rollback se ejecutó con el monitor tomado; la tarea sólo corrió después y vio la generación nueva | **demostrada** como orden determinista; útil combinada con la anterior |
| Descarte verificado de operaciones caducadas | el retorno temprano de `UMD:91-93` es anterior a todo efecto | S2a: historial por identidad, bandera y contabilidad intactos tras unir el hilo | **demostrado** (es el efecto de la generación) |
| Almacén síncrono del paso de lote | método aditivo en `GeoCeDGUndoManager` (sin upstream) | h3 | **posible**; elimina la tarea tardía **propia** del lote, pero no tareas programadas antes por otras acciones: no sustituye a la barrera inicial |

**Mecanismo recomendado (propuesta, no implementado):** (1) barrera inicial bajo el monitor
(quiescencia acotada, `detach`, línea base temporal: generación +1); (2) almacén **síncrono** del
paso de lote como punto de linealización, bajo el monitor; (3) en cualquier rollback, bajo el
monitor, restauración desde la línea base temporal por el lector Undo nativo, línea base de cierre
(generación +1) y `attach` del historial original; (4) restauración de la bandera de guardado
**después** del cierre; (5) el rollback sólo se declara completo tras (3) y (4). Con este orden, una
tarea programada antes del cierre o bien ya aterrizó en el historial temporal (y se descarta con
él), o bien encuentra una generación caducada y no produce efecto. **Pendiente:** probar el
protocolo sobre el código de producto real (estas pruebas usan un modelo en la sonda) y con
almacenes concurrentes de otras acciones durante la preparación.

**Formas del punto de linealización realmente sondeadas.** S4 (y L3): almacén **asíncrono** dentro
del historial temporal de la barrera, espera de quiescencia y empalme `commitLinearization` (prefijo
original + comando del lote, bajo el monitor). h3: almacén **síncrono** sin barrera, en un documento
de un solo punto, con el gestor sustituido por reflexión por una subclase de sonda. La forma
recomendada «`attach` del historial original y después almacén síncrono» **no** se sondeó como
unidad, ni un fallo entre el `attach` y el almacén. La evidencia determinista del almacén tardío
(monitor retenido) es sólo S2a y S2a', sobre un documento simple.

### R2.3 (a) DB-10 — confirmación breve, punto de linealización y cancelación

**Preparación fuera del documento (medida).** Lectura y admisión del DXF, acuñación de ids contra
el almacén vivo, y creación de las construcciones en un **documento auxiliar** (copia del documento
vivo, vistas desacopladas, Undo suspendido), con `DxfReferenceConversionService` alimentado por el
almacén candidato. El documento vivo no cambia (`liveUntouched=[]` en todos los tamaños). La
cancelación durante la preparación (800 referencias, cancelación a 1,5 s) terminó en **7 ms**, con
112 entidades preparadas y `liveDiff=[]`; la latencia es como mucho una entidad (`maxEntityMs` abajo)
o, dentro de un ajuste, una evaluación (P04c).

El «pico heap» es la **suma de los picos de cada pool** de heap desde el último reinicio (una cota
superior, no el pico global). Durante la preparación conviven el documento vivo y su copia auxiliar,
de modo que la memoria del documento se duplica aproximadamente.

| n refs (objetos) | Preparación total | máx. por entidad | pico heap (suma de picos por pool) | heap vivo tras confirmar |
|---|---|---|---|---|
| 50 (525) | 0,56 s | 5 ms | 85 MiB | 48 MiB |
| 200 (2 100) | 1,7 s | 19 ms | 270 MiB | 80 MiB |
| 800 (8 400) | 20,4 s | 66 ms | 471 MiB | 180 MiB |
| 2 000 (21 000) | 108,8 s | 287 ms | 603 MiB | 416 MiB |
| 4 000 (42 000) | — | — | **`Java heap space`** | — |

**Confirmación por fragmento XML (medida, pero NO exacta).** Importar los elementos preparados en el
documento vivo (`InternalClipboard.evalClipboardXMLAtomically`, modo estricto, vistas desacopladas)
cuesta poco: importación 19 / 67 / 356 / 1 302 ms, almacén 0 ms, registro Undo 7 / 30 / 95 / 252 ms
(n = 50 / 200 / 800 / 2 000); el reacople de vistas posterior cuesta 0,2 / 0,9 / 5,3 / 15,4 s. Con las
vistas acopladas, la importación de 525 objetos tardó 37,3 s. **Pero las curvas quedan indefinidas**
(R2.5): esta ruta no es una confirmación válida y sus tiempos son sólo una cota inferior.

**Confirmación exacta (demostrada sólo en tamaño mínimo, sin tiempo a escala).** Recargar la
construcción completa del documento auxiliar (con su sección `geocedgSpatial`) en el documento vivo
da curvas definidas y `APPLICABLE` (R2.5, n = 1). Esa ruta **no se cronometró** por encima de n = 1.
Las cifras de Redo del paso de lote, 0,23 s (50), 0,89 s (200), 5,5 s (800) y 20,5 s (2 000
referencias, vistas acopladas), recargan el estado guardado **tras la importación del fragmento**, en
el que todas las curvas están indefinidas (`digestMismatch = n` en todos los tamaños de
`R2-commit-time.txt`): son sólo una **cota inferior** del coste de la recarga exacta, medida sobre un
documento con curvas indefinidas. Undo del paso: 10 a 63 ms (recarga del documento previo, pequeño).
Además, el coste de la confirmación exacta incluye pasos **nunca cronometrados a escala**: la
serialización de la línea base temporal del documento previo, el resumen XML de frescura y el almacén
síncrono del paso (el «1 ms» de h3 es un documento de un punto; el almacén asíncrono del paso tardó
252 ms con 2 000 referencias).

**Conclusión (a).**
- El **punto de linealización** es demostrable en las formas sondeadas (R2.2: S4 y h3; la forma
  recomendada no se sondeó como unidad). Antes: cancelación → rollback completo (R2.2, R2.4).
  Después: la operación está confirmada y la reversión es Undo.
- **No** queda demostrada una confirmación atómica breve a ninguna escala salvo n = 1: lo medido es
  sólo una cota inferior (0,9 s a 2 100 objetos, 5,5 s a 8 400, 20,5 s a 21 000, con curvas
  indefinidas). El tiempo de la ruta exacta a escala es objeto de una caracterización adicional
  (D-c / S0-R3). El tiempo de confirmación podría acotarse limitando el lote antes de mutar el
  documento (`N_obj`, R2.6), pero el límite correspondiente a un presupuesto dado aún no puede
  derivarse de estas medidas.
- [Retirado] «confirmación breve demostrada hasta unos 2 000 objetos».
- Con lotes mayores, **ninguna** de las rutas medidas cumple a la vez «cancelable hasta el final» y
  «sin fase larga no cancelable»: el bloqueo se eleva al autor (R2.9).

**Alternativa de confirmación incremental (caracterizada, no implementada).** Crear en el documento
vivo por tramos en el EDT, con Undo suspendido, vistas desacopladas, el almacén candidato fuera de
la sesión viva (el servicio acepta cualquier `DxfReferenceStoreSnapshotProvider`, `SVC:121-128`) y,
como registro de rollback completo, la línea base temporal de la barrera inicial: L2 (R2.4) prueba
que restaurar desde esa línea base devuelve el estado completo, y su coste depende del tamaño del
documento **previo**, no del lote. Costes medidos (vistas desacopladas, por entidad): 0,9 a 3 ms al
principio, 33 ms (800) y 117 ms (1 600) al final del lote: la cancelación entre tramos tiene una
latencia de una entidad como mucho más la recarga de la línea base. Riesgos: (i) desacoplar las
vistas **vacía** el lienzo y las vistas durante el proceso (`Kernel.setNotifyViewsActive(false)` llama
`notifyClearView`, `KER:3735-3737`); la variante que sólo apaga el Protocolo deja ver objetos
parciales en Gráficos y Álgebra, contrario a §5.1 «no publicar construcciones parciales»; (ii) ceder
el EDT entre tramos deja correr repintados, temporizadores, scripts y oyentes: **no sondeado**;
(iii) tras el punto de linealización queda el reacople de vistas (0,3 a 13,8 s medidos para 50 a 1 600
referencias), que es publicación de la interfaz, no transacción: el éxito no debe declararse hasta
que termine, y la cancelación ya no aplica (Undo sí).

### R2.4 (c) Disposiciones de control, estado nativo Locus V2 y metadatos

Documento de prueba: casilla en un panel de disposición de controles (CU8), cadena nativa Locus V2
(`NativeH`, `NativeP`, `AxisP`; la línea base del historial es `NativeFileAppState`), título de
construcción, referencia previa, selección y documento guardado en archivo. (La línea de fixture
`layoutAttributeInXml=false` es un error de la cadena buscada por la sonda; L1 demuestra que el
atributo de disposición sí está en el XML.)

| Caso | Resultado |
|---|---|
| L1 rollback por `processXMLString` genérico | **rechazado** con `ControlLayoutException CU8_LAYOUT_CONTEXT` antes de limpiar la construcción (`XIO:216-220`, `436-441`); el documento queda con los objetos del lote: hace falta otra ruta |
| L2 rollback por la línea base temporal (lector Undo nativo), con almacén final pendiente o aterrizado (no determinista: la sonda almacena sin retener el monitor, `DxfBatchR2LayoutProbe.java:144`) | `declared diff=[]`, `settled diff=[]` sobre **todo** `FullState` (XML completo con disposición y título, selección, archivo, UUID, guardado, historial por identidad); entradas nativas exactas (`NativeH=true NativeP=true AxisP=true`); disposición intacta (1 panel, 1 ranura) |
| L3 confirmación + Undo + Redo | Undo: XML completo igual al previo y entradas nativas exactas; Redo: igual al confirmado salvo la identidad del objeto almacén (mismas entradas); el estado Undo del lote es `NativeFileAppState` |

Conclusión: la restauración completa (no sólo XML geométrico y referencias) se observa cuando la
restauración usa el lector Undo nativo sobre la línea base capturada por la barrera, nunca el
`processXMLString` genérico. Pendiente: otros metadatos no cubiertos por estas sondas (preferencias
del documento fuera de `geogebra.xml`, capas ocultas persistidas, unidades del documento, vista 3D,
hoja de cálculo, scripts globales) y otras entradas `geocedg_*` distintas del almacén.

### R2.5 R2-6 de N0 — anfitrión de preparación y rematerialización

| Pregunta | Resultado |
|---|---|
| ¿Prepara un documento auxiliar (`AppGeoCeDG`, copia del vivo) fuera del EDT? | sí en la sonda: hilo propio `batch-preparation`, sin fallo, 60/60 curvas creadas y `APPLICABLE` en el auxiliar (h1). Es ausencia de fallo en una ejecución, no una prueba de seguridad de hilos; el auxiliar no tiene marco (la memoria `hidden-helper-apps-register-frames` aplicaría si lo tuviera) |
| ¿Se rematerializa en el vivo por fragmentos de elementos? | **no**: por las rutas portapapeles estricta y no estricta, `processXMLString` de adición (con y sin `updateConstruction`) y recarga completa del XML vivo con el fragmento añadido, la curva queda **indefinida** (`captured=null`, `NOT_APPLICABLE_UNDEFINED`) y su elemento `locusv2` desaparece de la reserialización (R2-6b, R2-6c) |
| ¿Por qué? | la recarga completa del XML de construcción **del auxiliar**, que incluye la sección `geocedgSpatial`, da la curva definida y `APPLICABLE` (R2-6c). La familia `BSpline` (salida `GeoLocusV2`) necesita sus registros de identidad espacial, y el fragmento de elementos no los lleva |
| ¿Quién acuña las identidades? | con la ruta exacta (recarga del auxiliar) las identidades espaciales y las etiquetas se acuñan en el auxiliar, copia del vivo en el instante de preparar: sólo son válidas si el vivo **no cambió**. La ruta del portapapeles con cierre de identidad (`CopyPasteD`, prefijo de etiquetas y `handleLabels`) no conserva etiquetas y no se probó |
| ¿Colisión con una edición del usuario durante la preparación? | h2: el usuario creó `P_{1}` (etiqueta que usaba el fragmento) y la importación estricta **aceptó** y **redefinió en silencio** el objeto del usuario (misma instancia, definición cambiada). La confirmación debe comprobar la frescura del documento (por ejemplo, la actividad del historial, `GUM:626-629`, o un resumen del XML capturado) y abortar o repreparar; el diálogo modal reduce el riesgo pero no debe ser la única defensa |
| KD-1 | no interviene (la confirmación no usa la ruta de sustitución) |

### R2.6 (d) Política de recursos por lote

**Recuento.** `N_obj = Σ_i (c_i + 4)` sobre las entidades `i` que producirán una construcción, donde
`c_i` es el número de puntos de control de la construcción creada: para una conversión exacta, el
número de puntos de control transformados del registro (`n_i + 1 ≤ 128`); para una aproximación, el
`m + 1 ≤ N_A` del resultado del ajuste, conocido sólo al terminar la preparación. Los cuatro términos
fijos son la lista de nudos `K`, la lista de puntos promovida, el número de grado promovido y la curva
(`SVC:308-349`; medido `geosPerRef = 10` con `c = 6`, §10). Las entidades que quedan como referencia
suman 0. Como `N_obj` sólo se conoce tras preparar, el rechazo por recursos ocurre **antes de mutar**
el documento vivo pero **después** de la preparación (que es cancelable y no muta nada).

**Medidas (esta estación, JVM de pruebas de 512 MiB).**

| Objetos | Preparación | Redo tras importar el fragmento (cota inferior; curvas indefinidas) | Undo | Heap vivo |
|---|---|---|---|---|
| 525 | 0,56 s | 0,23 s | 10 ms | 48 MiB |
| 2 100 | 1,7 s | 0,89 s | 13 ms | 80 MiB |
| 8 400 | 20,4 s | 5,5 s | 23 ms | 180 MiB |
| 21 000 | 108,8 s | 20,5 s | 63 ms | 416 MiB |
| 42 000 | `Java heap space` | — | — | — |

**Política provisional propuesta (no garantía):** dos límites independientes, evaluados con los
resultados de la preparación y antes de mutar el documento: (1) un **presupuesto de tiempo de
confirmación** que fije el autor, cuyo límite de objetos sólo podrá derivarse cuando se cronometre la
ruta exacta (esta tabla da una cota inferior, no el coste); (2) un **techo de memoria** por debajo del primer tamaño que falló (42 000
objetos fallan con 512 MiB; 21 000 dejan 416 MiB vivos). Con el heap por defecto del producto (un
cuarto de la RAM, R-c F19) hay que medir de nuevo. El umbral de 40 000 objetos **no** queda
respaldado: falló un tamaño equivalente. Ambos límites deben medirse en la configuración del
producto antes de fijarse.

### R2.7 (e) Mecanismo del coste y reproducibilidad

| Modo (creación en el documento vivo por el servicio) | Tiempo total por tamaño | ms por referencia, primer → último decil |
|---|---|---|
| todas las vistas notificadas (n = 25 / 50 / 75 / 100) | 7,9 / 31,3 / 86,5 / 181,8 s (repetición de 50: 36,1 s; R1 midió 137 s en 100) | 60 → 3 953 (n = 100) |
| sólo el conmutador del Protocolo apagado (n = 50 / 200 / 800 / 1 600) | 0,21 / 2,8 / 25,6 / 102,3 s (repetición de 200: 1,7 s) | 4,2 → 137 (n = 1 600) |
| vistas desacopladas (n = 50 / 200 / 800 / 1 600) | 0,08 / 0,95 / 14,7 / 78,8 s (repetición de 200: 1,06 s) | 0,9 → 117 (n = 1 600) |

Reproducibilidad: las repeticiones difieren entre un 6 % y un 40 %; el orden de magnitud y la forma
se reproducen.

**Mecanismo, por muestreo de pila.** (1) Con las vistas notificadas, cerca del 92 % de las muestras
del último decil está en la vista Protocolo: cada alta llama `ConstructionTableData.add`
(`ConstructionProtocolView.java:775-783`) → `updateAll` → `fireTableRowsUpdated(0, size − 1)` →
`updateRowHeights` sobre **todas** las filas (`ConstructionProtocolViewD.java:266-291`, `1022-1053`),
más los iconos de modo de cada fila. Es un término cuadrático en el número de objetos, y apagar sólo
ese conmutador (`KER:1070-1078`, `3955-3960`) lo elimina (factor ≈ 65 en 100 referencias).
(2) **No** queda un coste lineal: con el Protocolo apagado o las vistas desacopladas el coste por
entidad sigue creciendo con el tamaño del documento. Los términos restantes muestreados son la
generación de etiquetas indexadas (`Construction.getIndexLabel`/`buildIndexedLabel`,
`CONS:4114-4160`), la captura del XML **completo** de construcción por entidad en el servicio
(`SVC:263`, que reescribe todos los bloques de procedencia y la sección espacial), la publicación en
el registro de identidad espacial (`SpatialIdentityRegistry.publishBatch` →
`immutableSortedRecords`) y la inserción ordenada de dibujables y en el árbol de Álgebra. (3) El
reacople de vistas tras el lote vuelve a pagar `updateRowHeights` una vez por tanda más la inserción
ordenada en `DrawableList`: 0,3 s (50) a 13,8 s (1 600). La afirmación «lineal» de la revisión 1 se
**retira**.

**Reparto de costes (2 000 referencias, preparación + fragmento):** preparación 108,8 s (lectura
0,17 s; el resto es la creación en el auxiliar, dominada por los términos crecientes anteriores);
creación de objetos y DAG en el vivo 1,3 s (+5 ms de `updateConstruction`); registro Undo 0,25 s;
intercambio del almacén ≈ 0 ms; refresco de la interfaz 15,4 s. Con la ruta exacta, la creación y el
DAG en el vivo son la recarga completa, no cronometrada a escala (el Redo de 20,5 s, con curvas
indefinidas, es sólo una cota inferior).

### R2.8 Garantías: demostradas y pendientes

| Garantía | Estado |
|---|---|
| Atomicidad individual y continuación | demostradas (revisión 1, P03) |
| Undo único y Redo con mismas identidades y procedencias | demostrados con el prototipo de delta (P02, S4, L3) |
| B1: ninguna tarea tardía publica tras un rollback | **demostrado** con el protocolo de generación con línea base de cierre (S2a, S2a', S2b, S3), sobre un modelo en la sonda; pendiente sobre el código de producto |
| Rollback completo con disposición de controles y Locus V2 nativo | demostrado por el lector Undo nativo (L2); el `processXMLString` genérico no sirve (L1) |
| Estado guardado/modificado tras cancelación | demostrado si se restaura la bandera tras el cierre (S2a', S2b) |
| Confirmación breve y atómica | **no demostrada** salvo n = 1 (exactitud); a escala sólo hay una cota inferior medida sobre curvas indefinidas; pendiente de D-c / S0-R3 |
| Preparación fuera del documento y rematerialización exacta | preparación fuera del EDT observada; rematerialización exacta sólo por recarga completa del auxiliar (n = 1); por fragmentos **falla** |
| Frescura frente a ediciones concurrentes | **no** garantizada por la importación (h2); requiere comprobación explícita |
| Cancelación con el EDT cedido entre tramos | no sondeada |
| Límite de recursos | medidas hasta 21 000 objetos; 42 000 falla; política pendiente de decisión |

### R2.9 Bloqueos y decisiones que requieren al autor

1. **DB-10 a escala.** Ninguna ruta medida ofrece, más allá de n = 1, una confirmación atómica exacta
   cronometrada; las cotas inferiores (0,9 s a 2 100 objetos, 20,5 s a 21 000) ya muestran que, en
   lotes grandes, no hay a la vez confirmación breve y cancelación hasta el final sin estado parcial
   visible.
   Opciones para decisión: (a) **limitar el lote** por presupuesto de tiempo de confirmación, con
   rechazo antes de mutar; (b) **confirmación incremental** con registro de rollback (línea base
   nativa), aceptando el lienzo vacío durante el proceso o mostrando objetos parciales; (c) aceptar
   una fase acotada no cancelable de «finalización» tras el punto de linealización, acotada también
   por (a). La decisión mínima es elegir entre (a) sola o (a) + (b).
2. **Ruta de rematerialización.** La confirmación exacta por XML exige la sección de identidad
   espacial: recarga completa del documento auxiliar (identidades acuñadas en la copia, válidas sólo
   si el vivo no cambió) o una ruta de fragmento con cierre de identidad que conserve etiquetas, que
   no existe hoy. Decidir cuál se especifica y quién acuña etiquetas e identidades (recomendación: la
   confirmación verifica la frescura y, si el documento cambió, repreparación o rechazo).
3. **Enmienda R-c** (§8): sigue pendiente.
4. **Límite de recursos** (R2.6): fijar presupuesto de tiempo y techo de memoria tras medir en la
   configuración del producto.

### R2.10 Pruebas adicionales que la implementación debe tener

23. B1: espera agotada con el almacén retenido (monitor ocupado) y cancelación; unión del hilo y
    comparación del estado completo después; variante con el almacén ya aterrizado; error inyectado
    del almacén (`degraded`); documento previamente guardado y modificado; acción posterior + Undo sin
    resurrección; regresión negativa de la ruta sin línea base de cierre.
24. Almacén síncrono del paso de lote: ningún hilo, un comando, contabilidad intacta.
25. Rollback y Undo/Redo de un lote en un documento con disposición de controles y Locus V2 nativo,
    con comparación del estado documental completo.
26. Rematerialización exacta de lo preparado (curvas definidas, `APPLICABLE`, sección espacial) y
    prueba negativa del fragmento sin sección espacial.
27. Edición concurrente durante la preparación: la confirmación detecta el cambio y no redefine
    objetos del usuario.
28. Cancelación durante la preparación: latencia de una entidad o una evaluación como mucho;
    documento vivo intacto.
29. Rechazo por presupuesto de confirmación y por techo de memoria antes de mutar.
30. Escala con perfil: Protocolo apagado, vistas desacopladas, reparto de costes; sin afirmación de
    linealidad.
