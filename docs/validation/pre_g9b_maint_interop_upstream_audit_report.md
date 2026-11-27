# Auditoría arquitectónica independiente de las modificaciones upstream del candidato integrado PRE-G9B-MAINT-INTEROP (R `002bf8881f31`)

Auditoría de solo lectura. Este informe es evidencia, no autoridad. No aprueba, no marca PASS y no sustituye la revisión autoral.

## 0. Identidad, alcance y método

| Campo | Valor |
|---|---|
| Checkout leído | `GeoCeDG-wt-maint-interop-closeout-r1`, rama `closeout/pre-g9b-maint-interop-r1`, HEAD `17179069b70efd4db597a496ca9f81ab15869220` |
| Candidato auditado | R `002bf8881f3100a30527bbc99b67567a14dedcc1`. Comprobado: `git diff --quiet 002bf8881f31 HEAD -- source` termina con 0 (el árbol `source/` de HEAD es idéntico al de R; los dos commits posteriores solo cambian documentación) |
| Base publicada | `9547ed7979bb91f1b4eb66a5b7122b5fb59aa35f` |
| Diff auditado | `git diff 9547ed7979bb 002bf8881f31 -- <ruta>` |
| Método | Lectura del diff, de los métodos que lo rodean y de los contratos; rutas trazadas a mano por el código; cobertura juzgada leyendo las pruebas. **No** se ejecutaron Gradle, pruebas, verificadores ni JVM (otro proceso usa el mismo checkout) |
| Autoridades leídas | `AGENTS.md` §3.1, §4, §16, §17; `geocedg/specs/import/reference-store.md` (§2, §4, §5.3, §7, §7.1, §7.2, §10, §13); `geocedg/specs/import/dxf-spline-approximation.md` (§2, §10, §11, §13.1, §18, §19, §20 AX-D13); `geocedg/specs/curves/bspline-2d.md` (§8.2, §8.5, §10, §10.5); `geocedg/specs/export/dxf-reference-export.md` §10; plan operativo `docs/architecture/pre_g9b_maint_interop_implementation_plan_candidate.md` §4.1–§4.3; informes RC, EXP, DXF1 e integrado; `docs/upstream/modified-files.yml` |

Convenciones: las citas `ruta:línea` se refieren al árbol R. Cada hallazgo indica si está **DEMOSTRADO** (escenario concreto trazado en el código o en el texto) o si es **HIPOTÉTICO**. Clases: (A) sin defecto material, (B) defecto documental, (C) defecto de código, (D) requiere un cambio de arquitectura o de contrato.

---

## 1. `Construction.java`: gancho KD-1 en `replacePrepared` (prioridad)

### 1.1 Ficheros y líneas examinados

- `source/shared/common/src/main/java/org/geogebra/common/kernel/Construction.java:46` (import) y `:2063-2066` (la llamada). Contexto completo: `replace(...)` `:1990-2054` (preparación espacial, autorización y rollback en `:2031-2048`) y `replacePrepared` `:2056-2296` (todas las rutas posteriores al gancho).
- `source/shared/common/src/main/java/org/geocedg/common/kernel/bspline/BSplineProvenancePreservation.java:34-50`.
- `source/shared/common/src/main/java/org/geocedg/common/kernel/algos/AlgoBSpline.java:153-172` (`getV2RedefineContractId`, `getCmdExtensionXML`, `restorePersistedContract`, `getPersistedContract`; sin cambios respecto a la base).
- `source/shared/common/src/main/java/org/geocedg/common/kernel/bspline/BSplineContractXml.java:55-115` (`PersistedContract`; lo único añadido es `withApproximationProvenance`, `:91-99`).
- `source/shared/common/src/main/java/org/geogebra/common/io/MyXMLHandler.java:3889-3896` (restauración del bloque al cargar; sin cambios).
- `source/shared/common/src/main/java/org/geocedg/common/kernel/spatial/identity/ConstructionGeoRedefineProvider.java:177-189, 360-382` (el mismo predicado de contrato V2 que usa el proveedor de identidad).
- `Construction.java:2523-2530` (`softRedefine`; `AlgoElement.setFrom` devuelve false por defecto y ni `AlgoLocusV2` ni `AlgoBSpline` lo sobrescriben).

### 1.2 Cláusulas que lo justifican

- `bspline-2d.md` §10.5, viñeta «Compatible redefinition: the block is kept and its applicability recomputed; replacement by another family removes it», y §8.5 (la redefinición compatible es la que «keeps the family»; la identidad se decide aparte, por ADR 0026).
- `dxf-spline-approximation.md` §2 hecho 7 (KD-1: la ruta de sustitución perdía el bloque), §13.1 (obligación de `MAINT-A-DXF1`) y §20 AX-D13.
- `dxf-spline-approximation.md` §11: la aplicabilidad se recalcula por digest y no se almacena.

### 1.3 Análisis de las obligaciones

| Obligación | Resultado (por lectura) |
|---|---|
| Conserva el bloque **solo** en una redefinición compatible permitida | Sí. El gancho corre dentro de `replacePrepared`, que solo se alcanza después de `prepareSpatialRedefine` y `authorizeRedefineHostMutation` (`:2013-2018`): un `REJECT` del proveedor lanza antes y el gancho no se ejecuta. Exige que ambos padres sean `AlgoBSpline` y que tengan el mismo `getV2RedefineContractId()` (`BSplineProvenancePreservation.java:35-43`) |
| Compatibilidad decidida por contrato y predicado, no por etiquetas ni por coincidencia visual | Sí. Usa el identificador de contrato de familia (`bspline-2d/v1`, `AlgoBSpline.java:153-155`), el mismo predicado que `ConstructionGeoRedefineProvider.sameV2RedefineContract` (`:360-365`). No consulta etiquetas, coordenadas ni definiciones textuales. Hoy el predicado es tautológico entre dos `AlgoBSpline` (un único contrato), pero deja preparado un futuro `v2` racional |
| Nunca transfiere procedencia a una sustitución incompatible | Sí. Otra familia, por ejemplo `AlgoSplineV2` o `AlgoLocusSimilarityTransform2D` (imagen R5), o un padre nulo (objeto independiente, `v=?`): devuelve false sin efecto |
| No reutiliza identidades indebidamente | Sí. Solo copia la lista pasiva de atributos (`PersistedContract`); no toca `geocedgId`, `persistentLocusId` ni el registro espacial. `referenceId` es un puntero al almacén y su copia es lo que §10.5 pide («Copy… the same provenance») |
| No cambia el criterio de sustitución ni el comportamiento de algoritmos ajenos | Sí. El gancho no devuelve nada que `replacePrepared` consuma; para padres que no son `AlgoBSpline` solo ejecuta dos `getParentAlgorithm()` y un `instanceof` |
| No añade rutas de dependencia | Sí. No crea entradas ni aristas del DAG. Desde el punto de vista de los paquetes, `Construction` ya importa varios paquetes `org.geocedg.*` (`:43-50`); se añade uno más |
| No altera orden, atomicidad ni rollback | **Demostrado seguro.** (1) El gancho no puede lanzar: `getPersistedContract()` y `withKnotRule(to.getKnotRule())` solo reciben las dos constantes válidas de regla de nudos. (2) Solo muta el algoritmo **candidato** (`to.restorePersistedContract`); el algoritmo antiguo solo se lee. (3) Si la sustitución falla después del gancho (por ejemplo `CircularDefinitionException` en `:2148-2172`, el `REJECT` recolectado de `:2174-2180`, `ReplaceFailed` en `:2273-2276` o un fallo de reconstrucción), el candidato se descarta y el rollback de `replace` (`:2031-2048`) restaura desde el XML de entrada, que contiene el bloque antiguo. El estado anterior queda intacto |
| Cobertura de todas las rutas de `replacePrepared` | Ruta de definición idéntica (`:2079-2098`), `softRedefine` y `v=?`: se conserva el algoritmo antiguo, que ya tiene su bloque; la mutación del candidato es irrelevante. Instalación directa sin hijos (`:2112-2145`): se instala el candidato, que ya lleva el bloque. Reconstrucción XML con hijos (`:2199-2272`): `doReplaceInXML` escribe el XML del comando del candidato, y `getCmdExtensionXML` (`AlgoBSpline.java:158-160`) incluye el bloque. Ruta recolectada (`redefineMap`, `:2193-2202`): el XML se escribe más tarde a partir del mismo candidato |
| Undo/Redo y guardar/reabrir | El bloque forma parte del XML del comando (§8.5, §10.5). El punto de Undo que sigue a la redefinición captura el XML del candidato con el bloque; Undo restaura el XML anterior con el bloque antiguo. La recarga lo restaura a través de `MyXMLHandler.restoreBSplineContract` |
| Invalidez temporal | Un candidato con datos inválidos conserva el bloque y la aplicabilidad pasa a `NOT_APPLICABLE_UNDEFINED` (§11). Un bloque `NOT_INTERPRETABLE` se copia tal cual, porque `hasApproximationProvenance()` es true para cualquier bloque leído y la lista de atributos se copia sin reinterpretarla: conserva los bytes, como pide §10.3 |
| Redefiniciones ordinarias de GeoGebra | Sin cambio: el gancho no hace nada fuera de BSpline→BSpline |

### 1.4 ¿Es el cambio mínimo? ¿Existe un punto GeoCeDG menos invasivo?

Se valoraron tres alternativas dentro de código GeoCeDG:

1. **Que `AlgoBSpline` o `LocusV2PublicOperations` lean el objeto antiguo.** El algoritmo nuevo no conoce el objeto que sustituye. La única pista es el `SpatialRedefineContext` de `EvalInfo`, que solo existe cuando el objeto antiguo participa en el registro espacial, que no siempre llega al procesador de comandos y que obligaría a acoplar la creación de comandos con la redefinición.
2. **Una mutación dentro de `ConstructionGeoRedefineProvider` o `prepareRedefine`.** Pondría un efecto lateral en una función de decisión, se ejecutaría también ante un `REJECT` posterior y no cubriría los objetos que no participan.
3. **Que `MyXMLHandler` o la ruta XML conserven el bloque.** No cubre la instalación directa sin hijos y además tocaría otro fichero upstream que §18 protege expresamente.

**Conclusión:** una única llamada estática, que no lanza, situada en el punto común de todas las rutas de sustitución, es la intervención mínima y acotada que cumple §10.5 exactamente. La alternativa 1 o la 2 exigirían más acoplamiento sin ningún beneficio contractual. No se recomienda refactorizar.

### 1.5 Hallazgos

**C-1. DEMOSTRADO (texto). Clase (D): enmienda contractual o decisión autoral, sin cambio de código.** El gancho contradice el texto normativo del contrato que lo origina:
- `dxf-spline-approximation.md` §13.1 dice que la conservación «Both stay inside the GeoCeDG family code (`org.geocedg.common.kernel.bspline`, `AlgoBSpline`)».
- `dxf-spline-approximation.md` §18, tabla y párrafo final: «No change to kernel identity, … `MyXMLHandler`, the XML string template **or any upstream path**».
- §20 AX-D13 dice «(additive, family code)».
- Además, `reference-store.md` §13 enumera `Construction` como «Unchanged». Esa frase es de RC, pero el candidato integrado la incumple.

El informe integrado (`docs/validation/pre_g9b_maint_interop_integrated_candidate_report.md` §13) y el informe DXF1 §2 registran el gancho solo como «desviación del plan operativo §4.3». No dicen que contradice el contrato §13.1, §18 y AX-D13. AGENTS §3.1 exige que un cambio upstream esté justificado por una especificación aprobada, y la especificación aprobada dice hoy lo contrario. El código es correcto (§1.3): lo que falta es que la cadena de justificación quede cerrada. **Mínimo recomendado:** una decisión autoral registrada o una enmienda focal de §13.1, §18 y AX-D13 de `dxf-spline-approximation/v1` que admita «una llamada en `Construction.replacePrepared` hacia `BSplineProvenancePreservation`». Además, corregir en el informe integrado §13 el alcance de la desviación: es una desviación del contrato, no solo del plan.

**C-2. DEMOSTRADO. Clase (B).** En `docs/upstream/modified-files.yml:2049`, la cláusula «PRE-G9B-MAINT-A-DXF1 (AX-D13): one call at the start of replacePrepared…» no lleva puntero `Authority:`. Las cláusulas recientes de los demás ficheros sí lo llevan, por ejemplo la de RC en `MyXMLioJre` («Authority: geocedg/specs/import/reference-store.md»). El campo `authority` de la entrada (`:2050`) sigue apuntando a `docs/architecture/geocedg-1.2.0-native-memory-repair.md`. **Mínimo:** añadir «Authority: geocedg/specs/import/dxf-spline-approximation.md §13.1 (AX-D13)», junto con la referencia a la decisión que resuelva C-1.

**C-3. HIPOTÉTICO. Clase (A).** El gancho sobrescribe sin condición cualquier bloque que ya llevara el candidato (`BSplineProvenancePreservation.java:48`). Hoy ninguna ruta de `replace` recibe un candidato con bloque propio: los procesadores de comandos crean algoritmos nuevos sin bloque, el servicio DXF1 crea objetos nuevos y no sustituye, y solo `MyXMLHandler` y la fábrica añaden bloques. Si en el futuro existiera, por ejemplo, un «reajustar y sustituir», la regla «gana el bloque antiguo» habría que revisarla. **Recomendación (opcional):** dejar escrita esta precondición en el Javadoc del gancho.

### 1.6 Pruebas que cubren las obligaciones

| Obligación | Prueba |
|---|---|
| Ruta de sustitución compatible, valores iguales: bloque conservado y `APPLICABLE`; identidad nueva; guardar y reabrir | `source/shared/common-jre/src/test/java/org/geocedg/common/kernel/bspline/PreG9BMaintADxf1FamilyProvenanceTest#kd1ReplacementRouteKeepsTheBlockAndAnotherFamilyDropsIt` |
| Sustitución compatible con 1 ulp de cambio: bloque conservado, `NOT_APPLICABLE_DEFINITION_CHANGED` | idem |
| Otra familia (`SplineV2`) elimina el bloque | idem; `MaintA2BSplinePersistenceTest#redefinitionKeepsTheFamilyElementAndReplacementRemovesIt` |
| Ruta ordinaria: definición idéntica, mismo algoritmo, bloque conservado; cambio de entrada por redefinición del nudo; rechazo de una lista cambiada con restauración del bloque; sustitución no-op rechazada; sustitución con grado literal y bloque conservado tras reabrir | `.../PreG9BMaintADxf1S0NumericPersistenceTest#routeR2IsExactAndByteStableThroughEveryPersistenceRoute` (sección NUM-6) |
| Paridad de rutas con SplineV2 (la ruta ordinaria rechaza un cambio de grado; la de sustitución lo aplica con identidad nueva) | `MaintA2BSplinePersistenceTest#compatibleRedefinitionHasTheSplineV2OutcomeOnBothRoutes` |
| Undo y copia del bloque, edición de un punto | `MaintA2BSplinePersistenceTest#bs24ProvenanceSurvivesUndoAndCopy`; `PreG9BMaintADxf1FamilyProvenanceTest#approximationBlockIsAttachedReadAndSelfChecked` |
| Redefinición hacia otra familia en el resolvedor de exportación | `source/desktop/desktop/src/test/java/org/geocedg/desktop/PreG9BMaintADxf1ExportTransitionsTest#rx7…` |

### 1.7 Lagunas de cobertura

1. **Ruta de reconstrucción XML** (BSpline antiguo con dependientes, `Construction.java:2199-2272`): ninguna prueba sustituye un BSpline **con hijos** y con bloque. Todas las sustituciones probadas usan la instalación directa. El Javadoc del gancho afirma que cubre «every route below».
2. **Ruta recolectada** (`collectRedefineCalls`, `redefineMap`): sin prueba con bloque.
3. **Undo y Redo de la sustitución compatible**: se prueba guardar y reabrir, pero no `undo()` y `redo()` justo después de la sustitución.
4. **Bloque `NOT_INTERPRETABLE` a través de una sustitución** (conservación byte a byte, §10.3): sin prueba.
5. **Sustitución que produce una revisión indefinida** (`NOT_APPLICABLE_UNDEFINED` tras la sustitución): sin prueba.
6. **Fallo después del gancho** (circularidad o `REJECT` recolectado): la seguridad se deduce por construcción, pero ninguna prueba la fija.
7. **Prueba débil en kd1**: en `kd1…` (`PreG9BMaintADxf1FamilyProvenanceTest.java:296-301`), la redefinición ordinaria idéntica **no afirma** que se aplicó (`ordinaryErrors` solo se imprime), así que la aserción que sigue también pasaría si la redefinición hubiera fallado. La evidencia sólida de esa ruta está en la prueba NUM-6 de S0, que sí afirma que no hubo errores y que el algoritmo es el mismo. El informe DXF1 §5 («Redefinition… both routes») cita kd1 y `MaintA2…`; convendría citar también la prueba NUM-6.

**Cambios mínimos recomendados:** C-1 (decisión o enmienda) y C-2 (registro). Opcionalmente, añadir pruebas para las lagunas 1 y 3, que son las más relevantes. No se requiere ningún cambio de código.

**Veredicto: ACEPTABLE CON OBSERVACIONES.** El gancho es correcto, acotado y mínimo. Queda pendiente cerrar su justificación contractual (C-1, D) y su registro (C-2, B).

---

## 2. `MyXMLioJre.java` (+96/−2)

### 2.1 Ficheros y líneas examinados

- `source/shared/common-jre/src/main/java/org/geogebra/common/jre/io/MyXMLioJre.java:43-49` (imports), `:79` (`GEOCEDG_ENTRY_PREFIX`), `:82` (`classicReferenceStore`), `:177-188` (preparación), `:201-230` (rama del bucle ZIP), `:357-366` (entrega tras una lectura correcta), `:369-386` (rechazo tipado, `discardOpaqueReferenceStore`, `hasOpaqueReferenceStore`), `:552` (paso del escritor antes de `geogebra.xml`), `:567-583` (`writeReferenceStore`), `:588` (cambio cosmético).
- Contexto: `readZipFromInputStream` y `readNativeZipFromInputStream` (`:115-133`, ambos con try-with-resources), `readZipFromMemory` (`:434-450`, la ruta de Undo, que no toca el almacén), el resto de `readZip` (`:231-356`).
- Códec (GeoCeDG, contexto): `source/shared/common/src/main/java/org/geocedg/common/importer/dxf/DxfReferenceStoreCodec.java:235-256` (`write`, no cierra el flujo), `:480-521` (`load`, `validate`, `readOpaque`, que leen hasta el final de la entrada sin cerrarla), `:572-612` (`run`), `:1309-1336` (`fill`, contador de bytes `maxEntryBytes + 1`).

### 2.2 Cláusulas que lo justifican

`reference-store.md` §4 (entrada ZIP fija, RC-D8 para `geocedg_*` desconocidas o duplicadas), §5.3 tipo 3 (lectura incremental acotada) y tipo 4 (presupuesto), §5.4 (almacén vacío, sin entrada), §7.1 punto 1 (preparar sin tocar el documento y entregar solo tras el éxito), §7.2 (Classic opaco), §9 y §10 (causas tipadas) y §13 (`MyXMLioJre.readZip` y `writeGeoGebraFile`).

### 2.3 Análisis

| Obligación | Resultado |
|---|---|
| Preservación de datos | GeoCeDG: `load` con validación completa y entrega en una ranura pendiente (`referenceStorePrepared`); el escritor escribe `referenceStoreToWrite()`. Classic: bytes opacos conservados y reescritos sin cambios |
| Versión desconocida y entradas mal formadas | Las detecta el códec (§9 y §10); `DxfReferenceStoreException` se convierte en `XMLParseException` (`:369-372`) **dentro del bucle**, es decir, antes de procesar macros o construcción (`:296` y siguientes). El documento vivo no se toca por un almacén inválido. Las `geocedg_*` desconocidas y la entrada duplicada se rechazan con `UNKNOWN_GEOCEDG_ENTRY` (`:201-207`). Las únicas entradas `geocedg_*` del producto son `geocedg_references.xml` y `geocedg_defaults_v2.xml`, y esta última queda excluida (`:202`) |
| Protección de recursos | La lectura es incremental y se detiene en `maxEntryBytes + 1` (códec, `fill`). No se cierra el `ZipInputStream` (el bucle sigue con `closeEntry`); los llamantes lo cierran con try-with-resources. Las rutas `.ggt` y de núcleo de macros quedan excluidas (`documentRead`, `:183`) |
| Sin cambio en el XML de construcción | Sí. `getFullXML` no cambia; el almacén es una entrada aparte escrita antes de `geogebra.xml` (`:552`) y solo si no está vacío (§5.4) |
| Preservación opaca en Classic | `readOpaque` con la política por defecto y la propiedad administrativa (`:217-219`, §7.2). La asignación a `classicReferenceStore` se hace solo al final de una lectura correcta (`:364`) |
| Guardar y reabrir | Undo usa `readZipFromMemory` (una única entrada `geogebra.xml`, F5) y no toca el almacén. El rollback de una apertura nativa relee el archivo capturado, que el mismo escritor generó con el almacén |

### 2.4 Hallazgos

**M-1. DEMOSTRADO. Clase (C), menor, no funcional.** En `MyXMLioJre.java:588`, la línea Javadoc `\t * ` (con espacio final) pasa a `\t *` dentro de `writeGeoGebraFile(File, List<Macro>)`, un método que el incremento no toca. Es una reescritura cosmética en una ruta upstream, contraria a AGENTS §3.1 («Do not perform … cosmetic rewrites in upstream-owned paths») y §17. No cambia ningún comportamiento. **Mínimo:** revertirla en el próximo cambio legítimo de este fichero, o mencionarla en el registro. No justifica reabrir la verificación por sí sola.

**M-2. HIPOTÉTICO. Clase (A).** Si una aplicación con configuración GeoCeDG que **no** implemente `DxfReferenceStoreHost` guarda un documento, la lectura solo valida (`:213-215`) y la escritura no escribe nada (`:568-576`): las referencias se perderían en silencio. Hoy el único host es `AppGeoCeDG`; `AppDNoGui` (preflight) y los escáneres no guardan documentos del usuario, y las escrituras GeoCeDG (`GeoCeDGRecoverySnapshot`, `GeoCeDGDocumentInsertion`, `GeoCeDGExpertIntegrity`) salen de la app viva, que sí es host. **Opcional:** en el escritor, rechazar el guardado de una app GeoCeDG que no sea host si leyó una entrada, o dejar escrito ese invariante.

**M-3. HIPOTÉTICO. Clase (A), límite de Classic.** En las rutas de bytes de archivo de Classic (`setBase64`, `base64://`, HTML embebido), que siguen la ruta upstream `loadXML(ZipFile)` sin transacción (F8), un fallo de parseo del XML **posterior** al bucle deja la construcción parcialmente sustituida mientras `classicReferenceStore` conserva los bytes del documento anterior (la asignación solo ocurre en caso de éxito). Un guardado posterior escribiría referencias antiguas junto a una construcción distinta. El defecto de raíz (sustitución parcial) es upstream, y §7.1 solo obliga a los productos. **Opcional:** descartar los bytes opacos cuando una lectura de documento de Classic falla después de tocar la construcción, o documentarlo como límite de Classic.

**M-4. HIPOTÉTICO. Clase (A), fuera de los ficheros auditados.** En `DxfReferenceStoreCodec.fill` (modo OPAQUE), el crecimiento de `copy` usa `(int) Math.min(policy.maxEntryBytes(), …)`. Con un presupuesto administrativo por encima de unos 2 GiB, el cast desborda y se lanzaría `NegativeArraySizeException`, que no está tipada. Solo ocurre con configuraciones extremas. Se recomienda acotar `maxEntryBytes` por debajo de `Integer.MAX_VALUE` en la política.

### 2.5 Pruebas

| Obligación | Prueba |
|---|---|
| Guardar y reabrir con bytes de entrada idénticos | `source/desktop/desktop/src/test/java/org/geocedg/desktop/PreG9BMaintADxf0RcDesktopTest#rc01AndRc02SaveAndReopenKeepEveryReferenceAndTheEntryBytes` |
| Almacén vacío sin entrada (§5.4) | `…RcDesktopTest#rc03AnEmptyStoreWritesNoEntry` |
| Documentos existentes: inventario y construcción sin cambio | `…RcDesktopTest#rc04ExistingDocumentsKeepTheirInventoryAndConstruction` |
| Versión futura, `geocedg_*` desconocida y entrada duplicada: fallo cerrado, documento anterior intacto | `…RcDesktopTest#rc05FutureVersionsAndUnknownEntriesFailClosedAndKeepThePreviousDocument` |
| Preflight de guardado | `…RcDesktopTest#rc08ASaveWithAnInvalidStoreIsRejectedByThePreflight` |
| Fuera de Undo | `…RcDesktopTest#rc09StoreOperationsStayOutsideUndo` |
| Rutas API (`getGGBfile`, `getBase64`, `setBase64`, `setXML`) | `…RcDesktopTest#rc18TheApiArchiveRoutesRoundTripTheStore` |
| Instantáneas de recuperación | `…RcDesktopTest#rc20RecoverySnapshotsCarryTheStoreDeterministically`; `…RcS0ClassicAndScannerTest#recoverySnapshotCarriesAndValidatesTheStore` |
| Presupuesto (rechazo, aumento explícito, escáneres) | `…PreG9BMaintADxf0RcBudgetTest#rc23OneValueAboveTheBudgetIsRejectedAndAcceptedAfterAnIncrease`, `#c5AStoreAtTheBudgetOpensAndEveryScannerValidatesIt` |
| Classic opaco en todas las rutas de guardado; New lo descarta | `…PreG9BMaintADxf0RcS0ClassicAndScannerTest#classicPreservesTheEntryOpaquelyOnEverySaveRoute` |
| Captura y restauración de una apertura nativa en Classic | `…RcS0ClassicAndScannerTest#classicNativeOpenCaptureUsesTheSameWriterAndRestoresOnFailure` |
| Classic rechaza almacenes por encima del presupuesto o de un límite de seguridad | `…RcS0ClassicAndScannerTest#classicRefusesAnEntryAboveTheBudgetOrASafetyLimit` |
| Fallo inyectado después de leer la entrada, en todas las rutas | `…PreG9BMaintADxf0RcS0OpenRoutesTest#aFailureAfterTheEntryWasReadNeverReachesTheSessionReset`, `#aSuccessfulRouteReplacesTheDocumentTogetherWithItsStore`, `#aRestoreOrRecoveryRereadReportsAParseThatNoCommitConsumes` |
| Códec (lectura acotada, opaca, causas) | `source/shared/common-jre/src/test/java/org/geocedg/common/importer/dxf/PreG9BMaintADxf0RcCodecTest` |

### 2.6 Lagunas

1. Classic ante una `geocedg_*` desconocida o una entrada duplicada (la guarda también se aplica a Classic, porque `documentRead` no exige GeoCeDG): solo está probado en GeoCeDG (`rc05`).
2. Classic con un `.ggt` que contenga la entrada (cae en `loadBitmap`, como antes): sin prueba.
3. M-3: no hay prueba de un fallo parcial en Classic.

**Veredicto: ACEPTABLE CON OBSERVACIONES** (M-1 cosmético; M-2 y M-3 hipotéticos).

---

## 3. `AppD.java` (+106/−4) y `GgbAPID.java` (+19)

### 3.1 Ficheros y líneas examinados

- `source/desktop/desktop/src/main/java/org/geogebra/desktop/main/AppD.java:278-280` (campos), `:1278` (`base64://`), `:1389` (HTML con Base64 embebido), `:1983-1989` (`runApiDocumentReplacement` con descarte en Classic), `:2004-2030` (`loadArchiveBytes`), `:2038-2040` (`loadsArchiveBytesNatively`), `:2051-2078` (`runCapturedDocumentReplacement`), `:3074-3082` (`clearConstruction` con descarte en Classic), `:3441-3507` (`loadNativeArchive`, incluida la supresión de `:3493-3497`), `:3554-3579` (`restoreNativeDocumentLoadState`).
- `source/desktop/desktop/src/main/java/org/geogebra/desktop/plugin/GgbAPID.java:116-132` (`setBase64`).
- Lado GeoCeDG de la frontera: `source/desktop/desktop/src/main/java/org/geocedg/desktop/AppGeoCeDG.java:546-570` (instalación en el arranque), `:674-705` (`resetDocumentSession`, instalación sin excepciones), `:720-751` (ranura pendiente, `loadArchiveBytes`, `loadsArchiveBytesNatively`), `:775-858` (`runOpenRoute`, `setXML`, `runApiDocumentReplacement` con captura).
- Upstream de referencia: `GgbAPIJre.java:102-112` (`setBase64` original), `App.java:4330-4367` (`loadXML(byte[])` equivale a `loadXML(new ByteArrayZipFile(...))`), `App.java:5226-5251` (`setXML` captura `MyError` y `Exception`), `GuiManagerD.java:1839-1843` (`openURL` llama a `clearConstruction`).

### 3.2 Cláusulas que lo justifican

`reference-store.md` §7.1 fila 3 (rutas F8 a través de una única entrada GeoCeDG con transacción nativa), §7.1 fila 4 (`setXML` API con borrado, envuelto en captura y restauración), §7.2 (Classic descarta los bytes opacos en New, `openURL` y sustitución por API) y §13 (`AppD`: «one GeoCeDG-owned entry…; capture and restore around the API clearing `setXML`»).

### 3.3 Análisis

| Obligación | Resultado |
|---|---|
| Apertura nativa y rutas de bytes de archivo | GeoCeDG (`loadsArchiveBytesNatively()` true): preflight desechable con `allowControlLayout=false`, luego `loadNativeArchive` (captura, carga, línea base de Undo preparada y confirmada, restauración ante un fallo y confirmación después del bloque protegido). Classic: `loadXML(archive)`, que equivale exactamente al `app.loadXML(new ByteArrayZipFile(...))` upstream. **Sin regresión en Classic** |
| `setBase64` | `GgbAPID.java:123-132` reproduce la decodificación upstream y la envía a `loadArchiveBytes`. Es necesario porque `App.loadXML(ZipFile)` es `final` y `GgbAPIJre` está en `common-jre`, compartido: el override de Desktop es el punto mínimo |
| Preparación y confirmación sin mutar antes de tiempo el almacén actual | El almacén preparado va a una ranura pendiente (`AppGeoCeDG.java:722-724`) y solo se instala en `resetDocumentSession` (confirmación) o en el arranque. La ranura se vacía al principio y al final de cada ruta (`:740-746`, `:783-795`, `:810`, `:837-855`). Una relectura de rollback deja la ranura llena, pero ninguna confirmación la consume |
| Restauración tras un fallo | `restoreNativeDocumentLoadState` relee el archivo capturado y restaura archivo actual, ruta, estado guardado y recientes. Si la restauración falla, lanza `NativeDocumentRollbackException` (invariante) |
| `setXML` API | GeoCeDG: `runCapturedDocumentReplacement` restaura cuando el parseo del documento no se completó (`apiDocumentParseCompleted`) o cuando hubo una `RuntimeException`. Si tiene éxito, `resetDocumentSession(false)` instala un almacén vacío (§7.1 fila 4) |
| Sin pérdida silenciosa de referencias en GeoCeDG | Demostrado para todas las rutas de §7.1 en la matriz de pruebas (§3.5) |
| Descarte de bytes opacos de Classic en New y en sustitución por API | New y `openURL`: `clearConstruction` (`:3080`) tras la pregunta de guardado. API: `runApiDocumentReplacement` (`:1983-1989`), con la heurística descrita en A-1 |
| Compatibilidad con el ciclo de vida anterior | `runApiDocumentReplacement` mantiene la semántica R6-plus-C; el marcador lo consume `AppGeoCeDG`. `quietNativeFailure` se restaura en `finally` y no afecta a las aperturas nativas de Classic |

### 3.4 Hallazgos

**A-1. DEMOSTRADO como desviación del texto (trazado, no ejecutado). Clase (B). Con un riesgo HIPOTÉTICO asociado (C).** `AppD.runApiDocumentReplacement` (`:1983-1989`) decide que hubo una sustitución comparando `getXML()` antes y después, no mediante una señal positiva de sustitución. Escenario: GeoCeDG Classic abre un documento con almacén y una llamada API hace `ggbApplet.setXML(ggbApplet.getXML())`. El XML posterior es igual al anterior, así que los bytes opacos **se conservan**. Sin embargo:
- §7.2 dice que se descartan «by … API document replacement, like the rest of the document»;
- GeoCeDG, ante la misma llamada, **descarta** su almacén (`PreG9BMaintADxf0RcDesktopTest#rc18…`, `:539-541`).

El impacto es una retención, no una pérdida. El informe RC lo menciona como «an API replacement that changed the document», pero no lo marca como interpretación frente a §7.2. El riesgo hipotético inverso es un falso positivo: si el XML cambia sin que haya habido sustitución, se descartarían los bytes sin aviso. Por ejemplo, `GgbAPI.setXML` llama a `app.updateViewSizes()` incluso cuando `App.setXML` sale pronto por `rejectControlLayoutInGenericXml`. No se demostró que eso altere el XML. **Mínimo recomendado:** usar una señal positiva, como hace `AppGeoCeDG` con `apiDocumentParseCompleted`, por ejemplo una marca que pone la lectura del documento con `clearAll`; o, como mínimo, registrar la interpretación «API replacement = el documento cambió» como decisión pendiente de revisión autoral.

**A-2. HIPOTÉTICO. Clase (C), menor.** `quietNativeFailure` solo silencia el diálogo de fallo de carga (`:3495`). El fallo de **captura** previo (`:3446-3449`) muestra `showError(Errors.LoadFileFailed, …)` sin mirar el indicador. En GeoCeDG, un `setBase64` o un `base64://` cuya captura del documento actual falle (`IOException` al escribir el archivo vivo) abriría un diálogo modal, en contra de la interpretación I6 del informe RC («API routes never opened dialogs»). **Mínimo:** aplicar también `quietNativeFailure` a esa rama.

**A-3. HIPOTÉTICO. Clase (A).** `runCapturedDocumentReplacement` solo captura `RuntimeException`. Un `Error` que no sea `MyError` (`OutOfMemoryError`, `StackOverflowError`) saltaría la restauración. `App.setXML` ya captura `MyError` y `Exception`. Es aceptable.

**A-4. DEMOSTRADO (texto). Clase (B), menor.** `reference-store.md` §7.2 termina con «The change stays in `MyXMLioJre`, already modified by CU4». La implementación necesita además dos descartes en `AppD` (New y API), y el propio §7.2 exige esos descartes. El informe RC registra D1 frente a la tabla de §13, pero no frente a esa frase de §7.2. **Mínimo:** incluir la frase en la misma decisión o enmienda que resuelva C-1, o en una nota del registro de desviaciones.

**A-5. Clase (A).** `GgbAPID.setBase64` añade `synchronized`, que el upstream `GgbAPIJre.setBase64` no tiene. Es coherente con `setXML` y con el resto de métodos de `GgbAPID`. Sin riesgo identificado.

### 3.5 Pruebas

| Obligación | Prueba |
|---|---|
| Las 12 rutas de §7.1, incluidas las cuatro F8 y el `setXML` API: fallo inyectado después de leer la entrada, con construcción, archivo, estado guardado y almacén restaurados y sin imagen fantasma | `source/desktop/desktop/src/test/java/org/geocedg/desktop/PreG9BMaintADxf0RcS0OpenRoutesTest#aFailureAfterTheEntryWasReadNeverReachesTheSessionReset` (parametrizada, `Route`) |
| Las mismas rutas con éxito: almacén nuevo, o vacío en la ruta XML | `…RcS0OpenRoutesTest#aSuccessfulRouteReplacesTheDocumentTogetherWithItsStore` |
| `setXML` sin API (herramienta, preferencias) no toca el almacén | `…RcS0OpenRoutesTest#aNonApiClearingSetXmlCommitsTheDocumentButLeavesTheReferences`; `…RcDesktopTest#rc18…` |
| `base64://` en el arranque: un fallo termina en documento en blanco | `…RcS0OpenRoutesTest#startupReadsTheEntryBeforeTheSessionExistsAndAFailedStartupEndsBlank` |
| New, Reset y Close | `…RcS0OpenRoutesTest#newResetAndCloseClearTheStoreWithoutAPromptWhenTheDocumentIsSaved` |
| La confirmación ocurre después del bloque protegido | `…RcS0OpenRoutesTest#hooksAfterTheWholeParseOrderTheCommitAfterTheProtectedBlock` |
| `setBase64` con almacén mal formado: documento y almacén intactos | `…RcDesktopTest#rc18TheApiArchiveRoutesRoundTripTheStore` |
| Classic: New descarta los bytes opacos | `…RcS0ClassicAndScannerTest#classicPreservesTheEntryOpaquelyOnEverySaveRoute` (final) |
| Regresión de los marcadores R6-plus-C y A-2 | `PreG9BR6PlusCBaseIdentityTest`, `PreG9BR6PlusCDrawingScaleTest`, `PreG9BR6PlusA2HiddenLayerPersistenceTest`, `PreG9BR6PlusGR1OpenRouteSessionTest` (usan `setBase64` o `base64://`) |

### 3.6 Lagunas

1. **Descarte por API en Classic** (`runApiDocumentReplacement` con bytes opacos): sin prueba, ni en el caso de XML distinto ni en el de XML idéntico (A-1).
2. **`openURL` en Classic**: el descarte se deduce de la lectura (`clearConstruction`), pero no está probado.
3. **Rutas `setBase64`, `base64://` y HTML embebido en Classic con almacén** (lectura opaca por `loadXML(ZipFile)`): sin prueba en Classic.
4. **Silencio de las rutas API**: ninguna prueba afirma que no aparece un diálogo, ni la rama de fallo de captura (A-2).

**Veredicto `AppD`: ACEPTABLE CON OBSERVACIONES** (A-1 B/C, A-2 C hipotético, A-4 B).
**Veredicto `GgbAPID`: ACEPTABLE** (mínimo, necesario y equivalente al upstream en Classic).

---

## 4. Desviaciones de perímetro en ficheros GeoCeDG

### 4.1 `AppConfigGeoCeDG.java`

- **Líneas:** `source/shared/common/src/main/java/org/geocedg/common/main/settings/config/AppConfigGeoCeDG.java:8-10, 49, 81-97` (un campo `referenceStorePolicy` con valor inicial `INITIAL`, un getter y un setter que exige un valor no nulo).
- **Justificación:** `reference-store.md` §5.3 tipo 4 (presupuesto de estación) y la regla «the disposable save and open preflights validate completely» con la misma política. `MyXMLioJre` solo ve `app.getConfig()`, y la app desechable de preflight (`AppDNoGui`) no es host, así que la configuración es el portador natural. Está registrado como D3 del informe RC. La propagación se hace en `AppGeoCeDG.createDocumentPreflightConfig` (`AppGeoCeDG.java:2756-2764`) y la resolución una vez por proceso en `:2784`.
- **Riesgos:** campo mutable en un objeto de configuración. Se fija una sola vez al construir la app, así que el riesgo es nulo en la práctica (A).
- **Pruebas:** `PreG9BMaintADxf0RcBudgetTest#rc23OneValueAboveTheBudgetIsRejectedAndAcceptedAfterAnIncrease` (la app con presupuesto elevado abre por la ruta nativa, preflight incluido, lo que demuestra la propagación); `#c5AStoreAtTheBudgetOpensAndEveryScannerValidatesIt`; `PreG9BMaintADxf0RcS0ClassicAndScannerTest#geoCeDGOpensTheEntryIntoTheStoreAndWritesItBack` (usa `createDocumentPreflightConfig`).
- **Lagunas:** ninguna material.
- **Veredicto: ACEPTABLE.**

### 4.2 `GeoCeDGStatusBar.java`

- **Líneas:** `source/desktop/desktop/src/main/java/org/geocedg/desktop/GeoCeDGStatusBar.java:404-408`: un getter de paquete `pasteNoticeText()` que devuelve el texto del aviso de pegado si está visible.
- **Justificación:** `reference-store.md` §7, fila Insert File: «an informative notice says how many were not inserted» (RC-D6). Su único uso es `AppGeoCeDG.referencesNotInsertedNotice` (`AppGeoCeDG.java:504-512`), que encadena el aviso con uno de pegado ya visible. Está registrado como D3 del informe RC.
- **Riesgos:** ninguno; solo lectura y visibilidad de paquete.
- **Pruebas:** `PreG9BMaintADxf0RcS0OpenRoutesTest#insertFileNeverTouchesTheReceiverReferences` (`:302-303`).
- **Veredicto: ACEPTABLE.**

### 4.3 `DxfManifestEncoding.java`

- **Líneas:** `source/desktop/desktop/src/main/java/org/geocedg/desktop/export/DxfManifestEncoding.java:23-27, 58-61` (+8/−1): acepta la cabecera `schema_version` 4 solo si existe la sección `external_references`.
- **Justificación:** `dxf-reference-export.md` §10 («`schema_version` (4…; version 3 keeps its meaning). New section `external_references`»). Está registrado como D1 del informe EXP (el validador del sidecar rechazaba la cabecera 4). La escritura en `DxfFidelityManifestWriter.java:140` emite la versión 4 solo cuando hay referencias.
- **Riesgos HIPOTÉTICOS (A):** la presencia de la sección se comprueba por subcadena (`contains`). Una cabecera `schema_version` 3 acompañada de `external_references` no se rechaza, y §10 dice que la versión 3 conserva su significado. El codificador solo valida manifiestos que genera el propio escritor, así que no es explotable hoy.
- **Pruebas:** `source/desktop/desktop/src/test/java/org/geocedg/desktop/export/PreG9BMaintADxf0ExpSidecarTest` (versión 4 con referencias en `:97` y `:192`, versión 3 sin opción en `:247`); `G9X1PairedOutputTest` (`:126`, `:385-388`, versión 3 y rechazos).
- **Lagunas:** falta una prueba negativa de «versión 4 sin `external_references`» y de «versión 3 con `external_references`».
- **Veredicto: ACEPTABLE** (las observaciones no son materiales).

---

## 5. Defectos demostrados frente a riesgos hipotéticos

**Demostrados:**

| Id | Fichero | Clase | Naturaleza |
|---|---|---|---|
| C-1 | `Construction.java:2063-2066` frente a `dxf-spline-approximation.md` §13.1, §18 y AX-D13 (y `reference-store.md` §13 «Unchanged: Construction») | D | Contrato normativo contradicho; el informe integrado §13 lo registra solo como desviación del plan |
| C-2 | `docs/upstream/modified-files.yml:2049-2050` | B | La cláusula DXF1 no tiene `Authority:` y el campo `authority` apunta a un documento de 1.2.0 |
| M-1 | `MyXMLioJre.java:588` | C (menor, no funcional) | Cambio cosmético de espacio en blanco en una ruta upstream |
| A-1 | `AppD.java:1983-1989` | B (+ riesgo C hipotético) | La heurística por igualdad de XML conserva los bytes opacos de Classic ante un `setXML` API idéntico, en contra de §7.2 y de forma incoherente con GeoCeDG |
| A-4 | `reference-store.md` §7.2 frente a `AppD.java:1983-1989, 3080` | B | La frase «The change stays in `MyXMLioJre`» no se cumple; la desviación D1 no la cita |

**Hipotéticos:** C-3, M-2, M-3, M-4, A-2, A-3 y las observaciones de `DxfManifestEncoding`.

**No se encontró ningún defecto de código con efecto funcional demostrado** en las modificaciones upstream auditadas. Un STATIC o INTEGRATION en verde no sustituye esta revisión, y esta revisión tampoco sustituye la decisión autoral sobre C-1.

## 6. Tabla resumen

| Fichero | Cláusula principal | Hallazgos (clase) | Lagunas principales | Veredicto |
|---|---|---|---|---|
| `Construction.java` (+ `BSplineProvenancePreservation`) | `bspline-2d.md` §10.5; `dxf-spline-approximation.md` §13.1 y AX-D13 | C-1 (D), C-2 (B), C-3 (A, hipotético) | reconstrucción XML con hijos; ruta recolectada; Undo y Redo de la sustitución; `NOT_INTERPRETABLE` y revisión indefinida tras la sustitución; aserción débil en kd1 | **ACEPTABLE CON OBSERVACIONES** |
| `MyXMLioJre.java` | `reference-store.md` §4, §5.3, §7.1, §7.2, §13 | M-1 (C menor), M-2 (A, hipotético), M-3 (A, hipotético), M-4 (A, hipotético, en el códec) | `geocedg_*` y duplicados en Classic; `.ggt` con entrada; fallo parcial en Classic | **ACEPTABLE CON OBSERVACIONES** |
| `AppD.java` | `reference-store.md` §7.1 filas 3–4, §7.2, §13 | A-1 (B + C hipotético), A-2 (C, hipotético), A-3 (A), A-4 (B) | descarte API en Classic; `openURL` en Classic; rutas Base64 en Classic; silencio de las rutas API | **ACEPTABLE CON OBSERVACIONES** |
| `GgbAPID.java` | `reference-store.md` §7.1 fila 3 (D2) | A-5 (A) | ruta `setBase64` en Classic | **ACEPTABLE** |
| `AppConfigGeoCeDG.java` | `reference-store.md` §5.3 (D3) | ninguno material (A) | — | **ACEPTABLE** |
| `GeoCeDGStatusBar.java` | `reference-store.md` §7, Insert File, RC-D6 (D3) | ninguno (A) | — | **ACEPTABLE** |
| `DxfManifestEncoding.java` | `dxf-reference-export.md` §10 (EXP D1) | validación permisiva (A, hipotético) | pruebas negativas de versión 4 y 3 | **ACEPTABLE** |

Recomendaciones mínimas, por orden de prioridad:
1. Decisión autoral o enmienda focal de `dxf-spline-approximation/v1` §13.1, §18 y AX-D13, y de la frase final de `reference-store.md` §7.2, que admita el gancho de `Construction` y los descartes de Classic en `AppD`. Corregir también el alcance de la desviación en el informe integrado §13 (C-1, A-4).
2. Completar el registro de `Construction.java` en `modified-files.yml` con el puntero `Authority:` (C-2).
3. Sustituir la heurística de A-1 por una señal positiva, o registrarla como interpretación para revisión autoral.
4. Aplicar `quietNativeFailure` también a la rama de fallo de captura (A-2).
5. Revertir o registrar el cambio cosmético de `MyXMLioJre.java:588` (M-1).
6. Pruebas opcionales: sustitución compatible de un BSpline con dependientes; Undo y Redo de la sustitución; descarte API en Classic.
