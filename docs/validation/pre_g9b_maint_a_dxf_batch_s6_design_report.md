# PRE-G9B-MAINT-A-DXF-BATCH — S6: actualización incremental del Protocolo de Construcción

| Campo | Valor |
|---|---|
| Estado | Caracterización, diseño y prueba focal de la opción C de S6, ejecutados por el agente bajo la decisión del autor del 2026-11-30 (texto literal en el anexo A). Resultado técnico; **no** es una aprobación del autor (`selfApproved=false`). La modificación productiva del código heredado **no está autorizada**: el cambio heredado mínimo se presenta aquí (§5.1) y sólo existe en una rama de investigación. DXF-BATCH-I1 sigue bloqueado por S6 |
| Punto de partida | candidato `phase/pre-g9b-maint-a-dxf-batch` en `c61b183f548a59c75bbd67438bb5b98228d14e81` (informes de I0); este documento es lo único que se le añade |
| Prototipo | rama `research/pre-g9b-maint-a-dxf-batch-s6` (AGENTS §8, experimento no productivo), commit `8968068fc45477f0a6656480c440dfe130fb9529` (árbol `7b1d68350f9a29b8eda7afe63f1a13e35f9484aa`) |
| Verificación | STATIC sobre el commit de investigación: `verification-8901d735825741398559e507079c16f4`, `ACCEPTED`/`COMPLETE`, `result_hash` `4430f61b04e4ac2829361f54f1aa3de9228d7d91303ccc307750444f63c47c57` (sólo los diagnósticos permanentes: gobernanza `FINDING`, consistencia histórica `UNAVAILABLE`); copia en `artifacts/agent/dxf-batch-s6-research-static-8968068f/` |
| Evidencia | `artifacts/agent/dxf-batch-s6-evidence/` de la copia principal (no versionado), `SHA256SUMS` `ffc9de0333171ee6e7e601308c804bc24b3a6dfaa587184b8a33b0d9d71f447a` (475 ficheros: informes W `w-1` a `w-6`, sondas, resultados JUnit de las regresiones, diff propuesto, decisión literal) |
| Entorno | Windows 11 Pro 10.0.26300, una pantalla; Java 17 de Gradle; JUnit 5; nivel D en el anfitrión embebido (`G9U1TestApp`), nivel W en una ventana real de GeoCeDG (`GeoCeDG.main`, 800 × 600) en una JVM hija, con el Protocolo visible |

## 1. Problema y alcance

En I0, el refresco del Protocolo tras el punto de linealización (LP) era un único suceso del hilo
de eventos: una adición agrupada de los objetos creados (`startBatchUpdate`, `add` por objeto,
`endBatchUpdate`). El `endBatchUpdate` heredado termina con `updateAll()`, que en Desktop
recalcula el contenido y la altura de **todas** las filas del documento, y cada `add` busca su
posición recorriendo la lista de filas. El suceso crecía con el lote y con el documento resultante
e incumplía el criterio de §12.9 (S6, [informe I0 §6 y §10](pre_g9b_maint_a_dxf_batch_i0_pilot_report.md)).

El autor eligió la opción C con ocho condiciones (anexo A). Este incremento estudia los mecanismos
existentes, mide, diseña, prototipa, somete el prototipo a una revisión independiente y verifica
en ventana real. No cambia la arquitectura transaccional de I0: sólo divide el suceso de refresco
posterior al LP y adapta las pruebas de I0 a esa división (§7.1).

## 2. Mecanismos existentes y posibilidades de extensión (condición 1)

### 2.1 Lote heredado del Protocolo

- `ConstructionTableData.add` (módulo común): filtra (etiqueta, celdas CAS y gemelas, filtro de
  puntos de ruptura), busca la posición con un **recorrido lineal** de las filas, crea la fila y,
  fuera de un lote, renumera, notifica la inserción y llama a `updateAll()`; dentro de un lote sólo
  anota la posición.
- `startBatchUpdate`/`endBatchUpdate`: el final renumera desde la primera posición, notifica una
  inserción por posición y llama a **`updateAll()`** sobre todas las filas.
- `ConstructionTableDataD.updateAll` (Desktop): recalcula cada fila (`RowData.updateAll`) y notifica
  la actualización de la tabla entera. Con el dimensionado GeoCeDG (CU5 B02),
  `fireTableRowsUpdated(a, b)` mide la altura HTML de las filas `a..b`: la medición **ya está
  acotada por intervalo**. Lo que falta es una adición que sólo actualice las filas añadidas.

### 2.2 Otros mecanismos de lote

| Mecanismo | Uso | ¿Acota el refresco? |
|---|---|---|
| `Kernel.notifyAddAll` | reconstrucción de una vista (`initView`) | no: añade todas las filas y termina con `updateAll` |
| `Kernel.notifyBatchUpdate`/`notifyEndBatchUpdate` | animación, actualizaciones en cascada | no: sólo encierra notificaciones; el final del Protocolo es el mismo `endBatchUpdate` |
| `BatchedUpdateWrapper` (común) | vistas web envolvibles | no: agrupa sucesos con un temporizador de 80 ms; no reduce el coste de cada actualización ni se usa en Desktop |
| lotes de `TableValuesModel` | vista de tabla de valores | no aplicable |

Ninguno evita recalcular todas las filas del Protocolo al final de una adición.

### 2.3 Extensión propia de GeoCeDG sin tocar código heredado

| Vía | Obstáculo concreto |
|---|---|
| Subclase GeoCeDG de `ConstructionProtocolViewD` | `GuiManagerD.getConstructionProtocolView` crea la vista en un campo **privado** que otros cuatro métodos usan directamente; el constructor de la vista crea sus datos (`new ConstructionTableDataD(this)`) y los conecta a la tabla y a un oyente de columnas de clase **privada**; sustituirlos exigiría reflexión y recablear el constructor |
| Ayudante GeoCeDG con la API pública | `getrowList()` y el constructor de `RowData` son públicos, pero `geoMap` es protegido (sin él, `remove` y `update` posteriores no encuentran las filas) y la única forma pública de añadir es `add`, cuyo lote termina siempre en `updateAll()` |
| Ayudante GeoCeDG por reflexión | acoplamiento oculto a miembros privados (`updateRowNumbers`, `updateIndices`, `batchAddPositions`, `updateRowHeights`), que se rompería en silencio con cualquier cambio heredado |
| Clase GeoCeDG añadida en el paquete heredado | no edita ficheros heredados pero añade código al área heredada y tendría que **duplicar** la lógica privada |

**Conclusión:** sin tocar el código heredado sólo caben vías frágiles. El cambio heredado es
imprescindible (condición 2) y se limita a un método aditivo en un fichero que GeoCeDG ya modifica
(§5.1).

### 2.4 Hallazgo: la vista no se desacopla en la ventana de GeoCeDG

`detachView()` sólo desacopla los datos si no hay barras de navegación registradas, y la ventana de
GeoCeDG las registra: los datos del Protocolo siguen acoplados aunque el panel esté oculto. La
opción B de S6 («omitir el refresco si el panel está oculto de forma permanente») apenas tendría
efecto. El diseño no la necesita: con la vista desacoplada no se hace nada, porque acoplarla
reconstruye sus filas.

## 3. Caracterización (ruta heredada de I0, ventana real, Protocolo visible)

Cuatro lotes reales sucesivos en un mismo documento (`GeoCeDGDxfBatchController`, entidades P6):

| Lote (entidades) | 16 | 64 | 256 | 1024 |
|---|---|---|---|---|
| Filas del Protocolo tras el lote | 161 | 801 | 3 361 | 13 601 |
| Filas añadidas | 160 | 640 | 2 560 | 10 240 |
| **Refresco tras el LP (un suceso)** | **141 ms** | **397 ms** | **1 137 ms** | **5 350 ms** |
| Contenido de todas las filas | 10 ms | 45 ms | 204 ms | 728 ms |
| Alturas de todas las filas | 89 ms | 251 ms | 820 ms | 3 377 ms |
| `updateAll` heredado completo | 101 ms | 278 ms | 1 045 ms | 4 187 ms |
| Alturas sólo de las filas añadidas | 89 ms | 189 ms | 632 ms | 2 674 ms |
| Recorridos lineales de inserción | 0,6 ms | 11 ms | 30 ms | 501 ms |

- **La altura de cada fila domina**: unos 0,25 ms por fila (disposición HTML de sus celdas
  visibles). El contenido cuesta unos 0,05 ms por fila, casi todo el icono de herramienta.
- **La ruta heredada repite el trabajo de las filas previas** en cada lote (≈ 1 s con 3 361 filas
  previas) y añade recorridos lineales O(lote × documento) (0,5 s).
- **El trabajo imprescindible del lote** (≈ 0,3 ms por fila añadida) es proporcional al lote y
  divisible sin límite de tamaño.

## 4. Alternativas

| Alternativa | Decisión |
|---|---|
| A. Aceptar el refresco como excepción medida | no elegida por el autor |
| B. Omitir el refresco con el panel oculto | sin efecto real (§2.4) |
| Vías GeoCeDG sin tocar código heredado (§2.3) | frágiles; no recomendadas |
| Alturas perezosas (sólo filas visibles) | cambia el algoritmo de presentación y la extensión del desplazamiento; el resultado no sería idéntico a una actualización completa |
| Mantener suprimidas las notificaciones y reconstruir al mostrar | O(documento); no acota nada |
| Gancho de fábrica heredado y subclase GeoCeDG | dos ficheros heredados (gestor y vista) y duplicación de lógica privada |
| Método aditivo en la clase común heredada `ConstructionTableData` (primer prototipo) | reutiliza la lógica privada, pero toca un fichero heredado intacto del módulo compartido, que también compila la versión web |
| **Método aditivo en `ConstructionTableDataD` (elegida, sugerida por la revisión)** | un solo fichero heredado, de Desktop, que GeoCeDG ya modifica y registra (S4, P0, CU5 B02); el módulo compartido y la versión web quedan intactos; a cambio repite dos bucles de numeración triviales (filas y pasos) |

## 5. Diseño

### 5.1 Cambio heredado mínimo propuesto (NO autorizado para producción)

Un fichero, `ConstructionProtocolViewD.java` (194 líneas añadidas y 9 sustituidas o retiradas; ningún fichero del módulo compartido), en dos partes:

1. **`ConstructionTableDataD.addRows`** (aditivo): la adición incremental. `updateAll` sólo extrae su
   altura Classic a `legacyRowHeight`, sin cambiar el resultado.
2. **Re-medido diferido dividido** (cambia el momento, no el resultado, de código GeoCeDG de CU5 B02
   dentro de ese fichero): tras un cambio de columna, `scheduleRowHeightUpdate` ya no mide todas las
   filas en un suceso, sino en sucesos de unos 50 ms (`continueRowHeightUpdate`), y vuelve a empezar
   si cambia otra columna mientras tanto. Sin esta parte, cuando el último número de paso gana un
   dígito durante el refresco, la columna «No.» se ensancha y un solo suceso vuelve a medir todo el
   Protocolo (revisión M2, §7.2).

Diff completo respecto del candidato `c61b183f`, con los tabuladores expandidos para su lectura (el diff exacto es `git diff c61b183f 8968068f -- source/desktop/desktop/src/main/java/org/geogebra/desktop/gui/view/consprotocol/ConstructionProtocolViewD.java`, también en la evidencia como `proposed-inherited-diff-ConstructionProtocolViewD.patch`):

```diff
diff --git a/source/desktop/desktop/src/main/java/org/geogebra/desktop/gui/view/consprotocol/ConstructionProtocolViewD.java b/source/desktop/desktop/src/main/java/org/geogebra/desktop/gui/view/consprotocol/ConstructionProtocolViewD.java
index aa72e7e365..62d9595594 100644
--- a/source/desktop/desktop/src/main/java/org/geogebra/desktop/gui/view/consprotocol/ConstructionProtocolViewD.java
+++ b/source/desktop/desktop/src/main/java/org/geogebra/desktop/gui/view/consprotocol/ConstructionProtocolViewD.java
@@ -38,6 +38,9 @@ import java.io.ByteArrayOutputStream;
 import java.io.IOException;
 import java.text.MessageFormat;
 import java.util.ArrayList;
+import java.util.Comparator;
+import java.util.IdentityHashMap;
+import java.util.List;

 import javax.swing.AbstractAction;
 import javax.swing.AbstractCellEditor;
@@ -75,6 +78,7 @@ import org.geogebra.common.jre.util.Base64;
 import org.geogebra.common.kernel.Construction;
 import org.geogebra.common.kernel.StringTemplate;
 import org.geogebra.common.kernel.algos.ConstructionElement;
+import org.geogebra.common.kernel.cas.AlgoDependentCasCell;
 import org.geogebra.common.kernel.geos.GProperty;
 import org.geogebra.common.kernel.geos.GeoElement;
 import org.geogebra.common.kernel.kernelND.GeoElementND;
@@ -103,6 +107,9 @@ public class ConstructionProtocolViewD extends ConstructionProtocolView
     static Color COLOR_STEP_HIGHLIGHT = AppD.COLOR_SELECTION;
     private static final Color COLOR_DRAG_HIGHLIGHT = new Color(250, 250, 200);
     private static final Color COLOR_DROP_HIGHLIGHT = Color.lightGray;
+    /** Event budget and group of the divided measurement of every row (GeoCeDG S6). */
+    private static final long ROW_HEIGHT_SLICE_MILLIS = 50;
+    private static final int ROW_HEIGHT_GROUP = 32;

     /**
      * Presentation role of the protocol content surface. A product preset may define
@@ -122,6 +129,8 @@ public class ConstructionProtocolViewD extends ConstructionProtocolView
     private final TableColumn[] tableColumns;
     private final boolean sizeRowsToContent;
     private boolean rowHeightUpdatePending;
+    /** Next row of a pending measurement of every row (GeoCeDG DXF-BATCH S6). */
+    private int rowHeightUpdateNext;

     // private AbstractAction printPreviewAction, exportHtmlAction;

@@ -295,13 +304,46 @@ public class ConstructionProtocolViewD extends ConstructionProtocolView
     }

     private void scheduleRowHeightUpdate() {
-        // A Swing layout pass can change several column widths in succession.
-        if (sizeRowsToContent && !rowHeightUpdatePending) {
-            rowHeightUpdatePending = true;
-            SwingUtilities.invokeLater(() -> {
+        // A Swing layout pass can change several column widths in succession; a change while
+        // the rows are being measured again restarts the measurement from the first row.
+        if (sizeRowsToContent) {
+            rowHeightUpdateNext = 0;
+            if (!rowHeightUpdatePending) {
+                rowHeightUpdatePending = true;
+                SwingUtilities.invokeLater(this::continueRowHeightUpdate);
+            }
+        }
+    }
+
+    /**
+     * GeoCeDG DXF-BATCH S6: the measurement of every row after a column change is divided into
+     * events of about {@value #ROW_HEIGHT_SLICE_MILLIS} ms, so that a long protocol (for
+     * instance when the step numbers gain a digit and widen the first column) never blocks the
+     * event thread for long; the final heights are those of one complete measurement. Rows
+     * added meanwhile are measured when added; a removal meanwhile updates every row
+     * (inherited {@code remove}).
+     */
+    private void continueRowHeightUpdate() {
+        long end = System.nanoTime() + ROW_HEIGHT_SLICE_MILLIS * 1_000_000L;
+        boolean again = false;
+        try {
+            int count = table.getRowCount();
+            while (rowHeightUpdateNext < count) {
+                int last = Math.min(count - 1, rowHeightUpdateNext + ROW_HEIGHT_GROUP - 1);
+                updateRowHeights(rowHeightUpdateNext, last);
+                rowHeightUpdateNext = last + 1;
+                if (System.nanoTime() >= end) {
+                    break;
+                }
+            }
+            again = rowHeightUpdateNext < table.getRowCount();
+        } finally {
+            // a failed measurement ends the chain, so that the next column change starts one
+            if (again) {
+                SwingUtilities.invokeLater(this::continueRowHeightUpdate);
+            } else {
                 rowHeightUpdatePending = false;
-                updateRowHeights(0, table.getRowCount() - 1);
-            });
+            }
         }
     }

@@ -1030,14 +1072,157 @@ public class ConstructionProtocolViewD extends ConstructionProtocolView
                 RowData row = rowList.get(i);
                 row.updateAll();
                 if (!sizeRowsToContent) {
-                    int legacyTextHeight = table.getFont().getSize() * 2
-                            + (row.getIncludesIndex() ? 16 : 12);
-                    table.setRowHeight(i, Math.max(legacyTextHeight, legacyIconHeight));
+                    table.setRowHeight(i, legacyRowHeight(row, legacyIconHeight));
                 }
             }
             fireTableRowsUpdated(0, size - 1);
         }

+        /**
+         * GeoCeDG (DXF-BATCH, decision S6): adds the rows of construction elements this view
+         * was not notified about and updates only the rows it adds, so that a large addition
+         * can be divided into bounded calls (the inherited {@link #endBatchUpdate()} updates
+         * every row). Rows are placed as by {@link #add(GeoElement)}, before the first row whose
+         * construction index is greater; the elements are sorted by construction index, so one
+         * forward pass over the rows finds every place, whether the rows are ordered or not
+         * (CAS twin rows are placed by an adjusted index). Each run of added rows is inserted
+         * and announced to the table at once; row and step numbers are then renumbered from the
+         * first added row, and the added rows are updated and sized as {@link #updateAll()}
+         * does, together with the row after each run, whose toolbar icon depends on its
+         * predecessor. No other row is recomputed. Elements already shown, without label, no
+         * longer in the construction or hidden by the breakpoint filter are skipped; an element
+         * that is a CAS cell or tied to one makes the call one inherited batched addition. A
+         * detached view, or one being rebuilt, is left unchanged: attaching or rebuilding gives
+         * it every row. The inherited batch state is not used: kernel batches are synchronous,
+         * so none is open while this is called from its own event.
+         *
+         * @param geos elements, in construction order
+         * @return number of rows added
+         */
+        public int addRows(List<GeoElement> geos) {
+            if (!isViewAttached || isNotifyUpdateCalled()) {
+                return 0;
+            }
+            boolean onlyBreakpoints = kernel.getConstruction().showOnlyBreakpoints();
+            IdentityHashMap<GeoElement, Boolean> seen = new IdentityHashMap<>();
+            List<RowData> rows = new ArrayList<>();
+            for (GeoElement geo : geos) {
+                if (geo.isGeoCasCell() || geo.getCorrespondingCasCell() != null
+                        || geo.getParentAlgorithm() instanceof AlgoDependentCasCell) {
+                    return addThroughBatch(geos);
+                }
+                if (geo.isLabelSet() && geo.getConstructionIndex() >= 0
+                        && !geoMap.containsKey(geo) && seen.put(geo, Boolean.TRUE) == null
+                        && !(onlyBreakpoints && !geo.isConsProtocolBreakpoint())) {
+                    // content before any change of the table
+                    rows.add(new RowData(geo, !app.isHTML5Applet()));
+                }
+            }
+            if (rows.isEmpty()) {
+                return 0;
+            }
+            // stable: equal construction indices keep the order of the elements
+            rows.sort(Comparator.comparingInt(row -> row.getGeo().getConstructionIndex()));
+            // the linear scan of add for each element, in one pass: rows before the place of an
+            // element have an index not greater than it, hence than the next elements
+            int count = rows.size();
+            int[] positions = new int[count];
+            int pos = 0;
+            int existing = rowList.size();
+            for (int k = 0; k < count; k++) {
+                int index = rows.get(k).getGeo().getConstructionIndex();
+                while (pos < existing
+                        && index >= rowList.get(pos).getGeo().getConstructionIndex()) {
+                    pos++;
+                }
+                positions[k] = pos;
+            }
+            // each run, in ascending order, at its position plus the rows added before it
+            int start = 0;
+            while (start < count) {
+                int stop = runEnd(positions, start);
+                int from = positions[start] + start;
+                List<RowData> run = rows.subList(start, stop);
+                rowList.addAll(from, run);
+                for (RowData row : run) {
+                    geoMap.put(row.getGeo(), row);
+                }
+                fireTableRowsInserted(from, from + run.size() - 1);
+                start = stop;
+            }
+            int size = rowList.size();
+            for (int i = positions[0]; i < size; i++) {
+                rowList.get(i).setRowNumber(i);
+            }
+            numberStepsFrom(positions[0]);
+            int legacyIconHeight = !sizeRowsToContent && isColumnInModel(tableColumns[1]) ? 33 : 0;
+            start = 0;
+            while (start < count) {
+                int stop = runEnd(positions, start);
+                int from = positions[start] + start;
+                int last = Math.min(positions[start] + stop, size - 1);
+                for (int i = from; i <= last; i++) {
+                    RowData row = rowList.get(i);
+                    row.updateAll();
+                    if (!sizeRowsToContent) {
+                        table.setRowHeight(i, legacyRowHeight(row, legacyIconHeight));
+                    }
+                }
+                fireTableRowsUpdated(from, last);
+                start = stop;
+            }
+            updateNavBarsAndRepaint();
+            return count;
+        }
+
+        private int addThroughBatch(List<GeoElement> geos) {
+            int before = rowList.size();
+            startBatchUpdate();
+            try {
+                for (GeoElement geo : geos) {
+                    add(geo);
+                }
+            } finally {
+                endBatchUpdate();
+            }
+            return rowList.size() - before;
+        }
+
+        private int runEnd(int[] positions, int start) {
+            int stop = start + 1;
+            while (stop < positions.length && positions[stop] == positions[start]) {
+                stop++;
+            }
+            return stop;
+        }
+
+        /** Step numbers from {@code first}, continuing those of the rows before it. */
+        private void numberStepsFrom(int first) {
+            int lastIndex = -1;
+            int step = 0;
+            if (first > 0) {
+                RowData previous = rowList.get(first - 1);
+                lastIndex = previous.getGeo().getConstructionIndex();
+                step = previous.getIndex();
+            }
+            int size = rowList.size();
+            for (int i = first; i < size; i++) {
+                RowData row = rowList.get(i);
+                int index = row.getGeo().getConstructionIndex();
+                if (index != lastIndex) {
+                    lastIndex = index;
+                    step++;
+                }
+                row.setIndex(step);
+            }
+        }
+
+        private int legacyRowHeight(RowData row, int legacyIconHeight) {
+            int legacyTextHeight = table.getFont().getSize() * 2
+                    + (row.getIncludesIndex() ? 16 : 12);
+            return Math.max(legacyTextHeight, legacyIconHeight);
+        }
+
         @Override
         protected void fireTableRowsUpdated(int rowNumber, int rowNumber2) {
             if (!sizeRowsToContent) {
```

### 5.2 Por qué el resultado es el de una actualización completa (condiciones 5 y 7)

- **Posición.** `add` coloca cada fila antes de la primera fila de índice de construcción mayor,
  recorriendo la lista desde el principio. `addRows` ordena los elementos por índice y hace **un
  único recorrido hacia delante**: las filas anteriores al lugar de un elemento tienen índice no
  mayor que el suyo, y por tanto que el de los siguientes, así que cada lugar es exactamente el del
  recorrido de `add`, **esté la lista ordenada o no** (celdas CAS gemelas, o el estado que deja la
  conversión de cota, §9 O6).
- **Varios elementos.** La ordenación estable por índice reproduce el orden de llamadas sucesivas a
  `add` entre índices iguales. Cada tramo se inserta, en orden ascendente, en su lugar más las filas
  añadidas antes: el mismo resultado que las inserciones sucesivas.
- **Numeración.** Números de fila desde la primera fila añadida y números de paso que continúan los
  de la fila anterior: los mismos que `updateRowNumbers` y `updateIndices`.
- **Contenido.** El contenido de una fila depende de su objeto, salvo el icono de herramienta, que
  depende del índice de construcción de la fila anterior. Se actualizan las filas añadidas, ya
  numeradas, y la fila que sigue a cada tramo; ninguna otra fila cambia.
- **Alturas.** Las mismas rutinas que `updateAll`: `fireTableRowsUpdated(a, b)` (dimensionado
  GeoCeDG) o `legacyRowHeight` (Classic).
- **Tabla Swing.** Cada tramo se inserta en la lista y en el índice de objetos y se anuncia a la
  tabla en seguida, de modo que la tabla nunca mide una fila que no conoce; la selección se
  desplaza igual que con las inserciones heredadas.
- **Casos omitidos.** Filas ya mostradas, objetos sin etiqueta o fuera de la construcción
  (quitados entre porciones), filtro de puntos de ruptura (el de `add`), vista desacoplada o en
  reconstrucción. Un elemento que sea celda CAS o esté ligado a una (nunca en un lote DXF) hace de
  la llamada una adición agrupada heredada.

### 5.3 Coste por llamada (condición 4)

| Trabajo | Coste |
|---|---|
| contenido y altura | sólo las filas añadidas y la fila siguiente a cada tramo |
| posición | un recorrido hacia delante por llamada: una lectura entera (índice de construcción) por fila, una sola vez, aunque la llamada añada muchas filas (la ruta heredada recorre la lista una vez **por fila añadida**) |
| inserción en la lista | una copia de bloque por tramo |
| numeración | enteros desde la primera fila añadida: nada al añadir al final; la cola posterior al insertar en medio |
| tabla Swing | un suceso por tramo; la copia interna de alturas de `JTable` es lineal en enteros |
| barras de navegación | el paso actual se busca en las filas (enteros), como en la ruta heredada |

Ninguna llamada recalcula el contenido ni la altura de filas no afectadas. Lo que queda lineal en el
documento son lecturas y escrituras enteras: decenas de microsegundos por llamada con 13 600 filas,
frente a unos 0,3 ms **por fila añadida** de contenido y altura. Cuando un cambio de
columna obliga a volver a medir todas las filas (la columna «No.» al ganar un dígito, la aparición de
la barra de desplazamiento), ese re-medido se reparte en sucesos de unos 50 ms (§5.1, parte 2).

### 5.4 Lado GeoCeDG (sin código heredado)

- `GeoCeDGDxfBatchTransaction.refreshSlice(presupuesto)`: grupos de 32 objetos en orden de
  creación; por grupo, la notificación del estilo definitivo y `addRows`; grupos mientras dure el
  presupuesto, al menos uno por porción; **sin límite de tamaño del lote** (condición 8).
- `GeoCeDGDxfBatchController`: cada porción es un suceso con el testigo de la transacción, medido
  como `refresh.slice`; presupuesto igual a la mitad del de confirmación (50 ms), para que una
  porción con su último grupo quede por debajo de 100 ms; el diálogo muestra «Finalizando…» con el
  avance en objetos desde 0; Cancel sigue respondiendo «use Deshacer».
- Fallo tras el LP (también entre porciones): el lote queda confirmado y la causa se informa, como en
  I0; una sola vez, los objetos pendientes reciben su estilo y el Protocolo se **reconstruye**
  (`initView`, reinicio del estado de la tabla, `updateAll`, selección del paso), lo que también
  repara una adición interrumpida; el estado terminal se alcanza siempre.
- Sin cambios en geometría, DAG, identidad, persistencia ni Undo (condición 3).

## 6. Compatibilidad

- **Comportamiento existente.** Ningún método heredado de GeoGebra cambia de comportamiento;
  `updateAll` sólo extrae su altura Classic a `legacyRowHeight`. Cambia el **momento** del re-medido
  diferido que GeoCeDG añadió en CU5 B02: tras un cambio de columna, las alturas se completan en
  varios sucesos de unos 50 ms en lugar de uno. Las alturas finales son las mismas (prueba
  `aColumnChangeMeasuresEveryRowAgainInBoundedEvents`; CU5, S4 y P0 pasan sin cambios).
- **Alcance de `addRows`.** Sólo lo llama GeoCeDG.
- **Módulo compartido, versión web, GWT y J2ObjC.** No se tocan.
- **Dimensionado Classic.** Con `sizeRowsToContent == false`, las filas añadidas reciben la altura de
  `updateAll`.
- **Persistencia.** El Protocolo no se serializa, así que no hay ningún cambio.
- **Registro.** El fichero heredado y las pruebas nuevas figuran en `docs/upstream/modified-files.yml`
  de la rama de investigación como «research prototype, not authorized for production».

## 7. Pruebas y resultados

### 7.1 Nivel D — `GeoCeDGDxfBatchS6ProtocolTest` (11/11)

| Prueba | Qué demuestra |
|---|---|
| `appendedRowsEqualTheInheritedCompleteUpdate` | condiciones 5 y 7: filas añadidas al final en grupos de 1, 4 y todas, comparadas A/B con la ruta heredada completa en un documento idéntico (orden, números de fila y de paso, nombre, valor, descripción, definición, rótulo, índice, punto de ruptura, icono, altura, extensión de la tabla, selección y pasos de navegación), con dos objetos que comparten paso (`Intersect`) y la columna de iconos visible; después, ni una actualización completa ni una reconstrucción cambian nada |
| `aMiddleInsertionEqualsTheInheritedCompleteUpdate` | condición 5 con el paso de construcción en medio y una fila seleccionada: inserción entre filas existentes y renumeración de las siguientes; igual a la ruta heredada |
| `twoRunsInOneCallEqualTheInheritedCompleteUpdate` | una llamada con dos tramos (uno en medio, otro al final): dos inserciones de tabla e igualdad con la ruta heredada |
| `onlyTheAddedRowsAndTheRowAfterThemAreUpdated` | condición 4: los únicos sucesos de la tabla son la inserción y la actualización del tramo (y de la fila siguiente); una fila existente desfasada a propósito sigue desfasada tras `addRows` y sólo `updateAll` la recalcula |
| `shownRemovedFilteredAndDetachedCases` | filas ya mostradas, objeto quitado antes de su porción, filtro de puntos de ruptura, vista desacoplada (reconstruida al acoplarse) |
| `classicSizingOfTheAddedRowsEqualsTheInheritedUpdate` | dimensionado Classic (`sizeRowsToContent == false`): alturas iguales a la ruta heredada |
| `withACasCellTheRowsArePlacedByTheInheritedScan` | con una celda CAS en la construcción, una inserción en medio colocada por el recorrido heredado e igual a la ruta heredada |
| `aColumnChangeMeasuresEveryRowAgainInBoundedEvents` | M2: tras dos cambios de anchura de columna seguidos (el segundo reinicia la medición), las alturas finales del re-medido dividido son las de un re-medido completo |
| `theRepairRebuildRestoresAnInterruptedAddition` | S1: una fila insertada sin índice ni aviso a la tabla queda reparada por la reconstrucción de la ruta de fallo |
| `theDividedRefreshIsCoherentBetweenSlices` | condiciones 5 y 8 con un lote real dividido en un grupo por porción: entre porciones el Protocolo muestra un prefijo coherente (orden, números consecutivos, pasos, alturas positivas); al final, igual a una actualización completa y a una reconstrucción |
| `aFailureBetweenSlicesCompletesTheProtocolOnce` | fallo inyectado en el tercer grupo: lote confirmado, causa `BATCH_INTERNAL_ERROR`, Protocolo igual a una reconstrucción |

Pruebas de I0 adaptadas: `GeoCeDGDxfBatchI0Test` 24/24 (el refresco es un suceso dividido medido como
`refresh.slice`; `cancelNearTheFinalPhase` cancela una sola vez, porque «Finalizando…» se muestra en
cada porción).

### 7.2 Nivel W — ventana real, Protocolo visible, tamaños progresivos (condiciones 6 y 7)

**Corrección de una premisa de I0.** En la ventana de 800 × 600 de las pruebas W, el panel acoplado
del Protocolo recibe 192 × 45 píxeles y su visor **altura 0**: estaba abierto, pero sus filas no se
veían. Las afirmaciones «Protocolo visible» del nivel W de I0 lo eran sólo en la disposición. Las
pruebas W de S6 agrandan la ventana a 1400 × 900 (visor de 190 × 248, la misma anchura de tabla,
190 píxeles, de modo que el coste de las alturas medido en §3 es comparable) y lo comprueban.

`GeoCeDGDxfBatchS6WindowTest` (registrada: 16, 64 y 256 entidades) y la misma sonda con 1024
entidades, en un mismo documento creciente; latencia: máximo de las muestras del hilo de eventos
(cada 10 ms) durante el refresco y en los 3 s siguientes:

| Entidades | Filas | Antes: un suceso | Ahora: porciones `refresh.slice` | Latencia máx. refresco / después | Anchura de «No.» | Igual a actualización completa y a reconstrucción |
|---|---|---|---|---|---|---|
| 16 | 1 → 161 | 141 ms | 3 × ≤ 59 ms | 115 / 18 ms | 25 | sí / sí |
| 64 | 161 → 801 | 397 ms | 5 × ≤ 61 ms | 80 / 6 ms | 29 | sí / sí |
| 256 | 801 → 3 361 | 1 137 ms | 17 × ≤ 64 ms | 130 / 76 ms | 29 → 36 | sí / sí |
| 1024 | 3 361 → 13 601 | **5 350 ms** | **64 × ≤ 61 ms** | **135** / 61 ms | 36 → 43 | sí / sí |

- Ninguna porción del refresco supera 65 ms ni crece con el lote o el documento.
- Las latencias de 100–136 ms son dos sucesos acotados seguidos en la cola (una porción y una porción del
  re-medido), no un suceso largo.
- Antes de corregir M2, con el Protocolo visible, el cruce de 1000 y de 10 000 pasos dio sucesos de
  444 ms y 2 687 ms.
- El total del refresco con 1024 entidades es de 5,6 s de reloj (3,5 s de porciones y el re-medido dividido), repartidos y con la interfaz
  respondiendo.

Cifras de la sonda final sobre el contenido del commit de investigación (evidencia `w-6`). La ejecución registrada de la misma prueba dio cifras equivalentes (porciones ≤ 70 ms; latencia ≤ 121 ms).
`GeoCeDGDxfBatchWindowTest` de I0 también pasa.

### 7.3 Regresión

- **Suite GeoCeDG de Desktop completa** (`org.geocedg.desktop.*`, 226 clases, 1749 pruebas), sobre el
  primer prototipo: 1747 pasan. Los 2 fallos son ajenos a S6:
  - `G9U1Revision3AlgebraEditingDiagnostic` necesita el fichero de humo del autor
    `artifacts/smoke-test-g9u1/Revision3.cedg`, que sólo existe en la copia principal.
  - `PreG9BCu2AuthorModelConsumerTest` es el fallo previo conocido de la costura `e_2`, que también
    falla en la base.
- **Sobre la variante final**, las 10 clases que tocan el lote o el Protocolo (lote DXF, I0, S6 D y
  W, W de I0, CU5, S4, P0, ciclo de vida del documento, registro de acciones, Classic y escáner
  DXF0): 108/108.
- Las rutas existentes del Protocolo son idénticas en ambas variantes, salvo el re-medido diferido,
  que cubren CU5, S4, P0 y la prueba nueva.

### 7.4 Condiciones del autor

| # | Condición | Resultado técnico | Evidencia |
|---|---|---|---|
| 1 | Estudiar antes los mecanismos de lote y la extensión propia | ninguno acota el refresco; sin tocar código heredado sólo caben vías frágiles | §2 |
| 2 | Justificar el cambio heredado mínimo y su compatibilidad | un fichero de Desktop ya modificado por GeoCeDG; módulo compartido intacto; ningún método heredado de GeoGebra cambia; sólo cambia el momento del re-medido de CU5 B02 | §2.3, §4, §5.1, §6 |
| 3 | No tocar geometría, DAG, identidad, persistencia ni Undo | sólo la vista del Protocolo y la división del refresco posterior al LP | I0 24/24 (Undo, Redo, guardar y reabrir), W de I0 |
| 4 | Ninguna porción reprocesa todas las filas | contenido y altura sólo de las filas añadidas; queda trabajo entero lineal (µs) | §5.3; `onlyTheAddedRowsAndTheRowAfterThemAreUpdated`; porciones W ≤ 64 ms |
| 5 | Coherencia de numeración, orden, selección, navegación y presentación | igualdad A/B con la ruta heredada y prefijo coherente entre porciones | §7.1 |
| 6 | Ventana real, tamaños progresivos, Protocolo visible | 16, 64, 256 y 1024 entidades (hasta 13 601 filas) con el visor del Protocolo en pantalla (corrección de la premisa de I0) | §7.2 |
| 7 | Sin bloqueos prolongados; resultado idéntico a una actualización completa | latencia máxima del hilo de eventos 135 ms durante el refresco y 76 ms después; igual a una actualización completa y a una reconstrucción en los cuatro tamaños | §7.2 |
| 8 | Sin límite arbitrario de tamaño | porciones por tiempo; ningún límite al número de entidades | §5.4 |
| — | Conservar I0 sin rehacer la arquitectura transaccional | sólo se divide el suceso de refresco; dos aserciones de I0 adaptadas a la división | §7.1 |

## 8. Revisión independiente

Un revisor independiente (agente de sólo lectura, sin ejecutar nada) revisó el primer prototipo
(método en la clase común) con el código, sin las conclusiones del agente. Encontró 2 hallazgos
MATERIALES, 3 SIGNIFICATIVOS y 8 MENORES, y confirmó como correctos la colocación al final y en un
tramo intermedio, los objetos que comparten paso, duplicados, entradas desordenadas, objetos
quitados, el filtro de puntos de ruptura, la numeración, la anchura de «No.» al final, la
compatibilidad del `updateAll` refactorizado y la ruta de fallo hasta el estado terminal.

| Hallazgo | Disposición |
|---|---|
| **M1** Con una celda CAS en la construcción, el retroceso elemento a elemento a `add` hacía una actualización completa por objeto: refresco cuadrático | **corregido**: con celdas CAS se coloca con el recorrido lineal heredado (exacto, lecturas enteras) sin actualizar otras filas; sólo un elemento CAS o ligado a una celda (nunca en un lote DXF) da una adición agrupada heredada por llamada. Prueba `withACasCellTheRowsArePlacedByTheInheritedScan` |
| **M2** Al ganar un dígito el último número de paso, la columna «No.» se ensancha y el oyente de columnas de CU5 B02 programa un recálculo de las alturas de todas las filas en un solo suceso | **confirmado y corregido**: no se veía en la ventana de 800 × 600 porque el Protocolo no tenía visor (§7.2); con el Protocolo visible, sucesos de 444 ms (cruce de 1000 pasos) y 2 687 ms (cruce de 10 000). El re-medido diferido de CU5 B02 se divide en sucesos de unos 50 ms, se reinicia ante un nuevo cambio de columna y termina con las alturas de un re-medido completo. Prueba `aColumnChangeMeasuresEveryRowAgainInBoundedEvents` y latencias de §7.2 |
| **S1** Un `addRows` interrumpido entre la lista, el índice de objetos y el aviso a la tabla dejaba filas duplicadas o desconocidas para la tabla, que la ruta de fallo no reparaba | **corregido**: cada tramo se inserta, se indexa y se anuncia en seguida; la ruta de fallo reconstruye el Protocolo (`initView`, reinicio del estado de la tabla, `updateAll`). Prueba `theRepairRebuildRestoresAnInterruptedAddition` |
| **S2** La búsqueda binaria supone filas ordenadas; la conversión de cota de GeoCeDG mueve un número en la construcción sin recolocar su fila | **corregido en la segunda ronda** con la propuesta del revisor: un único recorrido hacia delante por llamada, exacto con cualquier lista (§5.2), que también sustituye el recorrido por fila con celdas CAS. Prueba `unorderedRowsReceiveTheRowsWhereTheInheritedScanPutsThem`. El defecto de la conversión se informa (§9 O6) |
| **S3** Pruebas insuficientes (Classic, dos tramos, retrocesos, recuento de tabla tautológico, «ninguna otra fila» sólo por sucesos) | **completado**: `classicSizingOfTheAddedRowsEqualsTheInheritedUpdate`, `twoRunsInOneCallEqualTheInheritedCompleteUpdate`, prueba CAS, extensión de la tabla en la instantánea y una fila existente desfasada a propósito que `addRows` no recalcula y `updateAll` sí |
| m1 Modelo adelantado a los avisos con varios tramos | corregido con S1 |
| m2 Trabajo entero restante lineal en el documento | cuantificado (§5.3) |
| m3 Contenido de las filas añadidas calculado dos veces | igual que la ruta heredada; se mantiene |
| m4 El icono de la fila siguiente no puede cambiar con filas ordenadas | documentado; la actualización de esa fila se conserva por si las filas no están ordenadas |
| m5 Ruta de fallo con dos actualizaciones completas y filas en una vista desacoplada | aceptado: sólo en fallo; una vista desacoplada se reconstruye al acoplarse |
| m6 `addRows` no usa el estado del lote heredado | documentado (los lotes del núcleo son síncronos) |
| m7 La barra de progreso pasaba de entidades a objetos | corregido: «Finalizando…» cuenta objetos desde 0 |
| m8 Una excepción dentro de `finish` llama a `finish` dos veces | defecto previo de I0; informado, no corregido (§9) |
| G Alojar `addRows` en `ConstructionTableDataD` | **adoptado** (§4): el módulo compartido queda intacto |

**Segunda ronda** (sobre la variante sólo Desktop con M1, M2 y S1 corregidos). El revisor no encontró
nada MATERIAL y dio por resueltos M1, M2, S1 y casi todo S3. Comprobó la colocación por tramos y sus
desplazamientos, incluso sobre listas desordenadas, el reinicio y la terminación del re-medido
dividido, y la reconstrucción de reparación.

| Hallazgo | Disposición |
|---|---|
| S2 seguía abierto con la búsqueda binaria | corregido con el recorrido hacia delante (arriba) |
| **Nuevo, SIGNIFICATIVO, fuera de S6**: con el Protocolo acoplado, toda edición posterior (`add`, `remove`, `rename` heredados) recalcula el contenido y la altura de todas las filas en un suceso; tras importar 13 600 filas, cada edición ordinaria tardaría unos 5 s | informado al autor (§9 O9): es el comportamiento heredado con cualquier documento grande, que el lote hace alcanzable deprisa |
| Menor: una excepción dentro de una medición dejaba marcado el re-medido como pendiente y desactivado para la sesión | corregido (`finally`) |
| Menor: filas aún no medidas se pintan un momento con su altura anterior durante el re-medido | aceptado y documentado (§10) |
| Menor: un borrado durante el re-medido depende de que el `remove` heredado actualice todas las filas | documentado en el código |
| Menor: la reconstrucción de reparación llena una vista desacoplada (inalcanzable en la ventana de GeoCeDG) y sustituye la selección por la del paso actual | aceptado y documentado (§10) |
| Menor: la prueba CAS no tenía filas desordenadas; la del re-medido no demostraba la división ni el reinicio | completado: prueba de filas desordenadas y prueba del re-medido con 2000 filas que comprueba que sigue pendiente tras su primer suceso y se reinicia |

## 9. Hallazgos fuera de S6

Se informan sin tratarlos aquí (criterio de §12.9: todo suceso por encima de 100 ms se informa al
autor):

| # | Hallazgo | Medida | Naturaleza |
|---|---|---|---|
| O1 | **Archivo de recuperación** (`recovery.capture`, un suceso del hilo de eventos antes de mutar) | 157–417 ms con documentos previos pequeños; 0,8 s con 801 objetos; 3,1 s con 3 361; **9,1–15,9 s con 9 985** | crece con el documento previo; I0 lo informó con documentos de hasta 108 objetos (≤ 340 ms). Con documentos grandes congela la interfaz segundos antes de empezar el lote: **necesita una decisión del autor**, como S6 |
| O2 | `E_final` (sección crítica) | 220 ms con 13 601 objetos | crece con el documento resultante; aceptado por §12.9 |
| O3 | `E_begin` | 88 ms con 3 361 objetos previos; 132 ms con 9 985 | crece con el documento previo |
| O4 | Porciones de confirmación y de preparación | máximos de 127 ms y 143 ms | presupuesto de 100 ms más una entidad |
| O5 | Creación del ayudante | 226–417 ms | coste fijo, ya informado en I0 |
| O6 | Conversión de cota de GeoCeDG (`GeoCeDGDimensionOffsetConversion`) | mueve el número creado dentro de la construcción (`moveInConstructionList`) sin recolocar su fila del Protocolo | defecto previo: el Protocolo muestra esa fila fuera de orden hasta una reconstrucción, y rompe la ordenación que suponen `add` y `addRows` |
| O7 | Protocolo acoplado en una ventana de 800 × 600 | panel de 192 × 45 y visor de altura 0 | presentación previa: el Protocolo abierto no muestra filas; las pruebas W de I0 no lo detectaron |
| O8 | `finish` del controlador | una excepción dentro de `finish` lo invoca dos veces desde la ruta de fallo | defecto menor previo (I0), señalado por la revisión |
| O9 | **Ediciones posteriores con el Protocolo acoplado** | cada `add`, `remove` o `rename` heredado recalcula contenido y altura de todas las filas en un suceso: ≈ 4–5 s con 13 600 filas (medida de `updateAll` en §3) | comportamiento heredado con cualquier documento grande; un lote DXF lo hace alcanzable en una sola operación. Resolverlo exigiría extender el mismo enfoque incremental a esas rutas heredadas, fuera del alcance autorizado |

## 10. Riesgos residuales

- **Trabajo con enteros.** Sigue siendo lineal en el documento (un recorrido de colocación por
  llamada, numeración de la cola, copia de alturas de `JTable`): decenas de microsegundos con 13 600
  filas, sin contenido ni alturas.
- **Re-medido dividido.** Tras un cambio de columna, las filas aún no medidas conservan su altura
  anterior durante el re-medido (≈ 3 s de trabajo repartido con 13 600 filas); el resultado final es
  el de un re-medido completo. Los cambios de letra o de aspecto (`updateUI`, oyente de fuente)
  siguen midiendo todas las filas en un suceso, como antes; no los provoca el lote.
- **Ruta de fallo.** No está dividida: reconstruye todo el Protocolo una vez (dos pasadas completas)
  y deja la selección en el paso actual, como al acoplar la vista. Sólo se usa tras un fallo después
  del LP. Con una vista desacoplada (inalcanzable en la ventana de GeoCeDG, §2.4) la llena sin
  conectarla; se reconstruye al acoplarse.
- **Ediciones posteriores** (O9): fuera de S6, siguen recalculando todo el Protocolo.
- **Lote heredado abierto.** `addRows` no consulta el estado privado del lote heredado. Los lotes del
  núcleo son síncronos, de modo que ninguno está abierto mientras se ejecuta un suceso propio.

## 11. Decisión que se pide al autor

La solución cumple las ocho condiciones en las pruebas descritas, pero exige modificar código
heredado. La rama de investigación contiene el cambio, que no está autorizado para producción.
Opciones:

1. **Autorizar la integración productiva** del cambio heredado de §5.1, con su lado GeoCeDG, en la
   rama `phase/pre-g9b-maint-a-dxf-batch`: una réplica exacta del commit de investigación, con su
   verificación. S6 quedaría resuelto y la puerta I0 → I1 sólo dependería del registro de la prueba W
   en una selección PHASE (y de lo que el autor decida sobre O1).
2. Pedir cambios al diseño antes de integrarlo.
3. Adoptar expresamente otra alternativa (A, B o D de S6).

Hasta esa decisión, DXF-BATCH sigue en «DXF-BATCH — BLOCKED ON DEMONSTRATED TECHNICAL OR NORMATIVE
CONDITION» e I1 no se inicia.

Además se piden dos decisiones que el agente no puede tomar por su cuenta:

- **O1, archivo de recuperación.** Bloquea la interfaz de 3 a 16 s con documentos previos de 3 400 a
  10 000 objetos. Es un suceso de §12.9: ¿se trata como S6 (caracterización y diseño focal) antes
  de I1?
- **O9, ediciones con el Protocolo acoplado.** Con documentos grandes, cada edición posterior al lote
  recalcula todo el Protocolo. No es un suceso del lote, pero el lote hace fácil llegar a ese
  tamaño: ¿queda fuera de DXF-BATCH o se incorpora?

## 12. Declaración

El agente no declara aprobada ninguna puerta ni ninguna decisión (`selfApproved=false`), no publica
nada (sin push, `main`, etiquetas ni paquetes), no cambia la versión 1.2.2 ni el libro, no inicia
I1 ni G9B, conserva las ramas `phase/pre-g9b-maint-a-dxf-batch-n0-s0` y
`phase/pre-g9b-maint-roadmap-1-2-3`, y deja visible la deuda de `INFRA_UNIT` (pin de
`assets-manifest.yml`).

## Anexo A. Decisión del autor (2026-11-30, literal)

> GeoCeDG — Decisión autoral S6
> ELIJO LA OPCIÓN C.
> Autorizo una caracterización y diseño focal de una actualización incremental del Protocolo de Construcción para evitar bloqueos prolongados del EDT después del punto de linealización de DXF-BATCH.
> Condiciones:
>
> 1. Estudiar primero mecanismos existentes de actualización por lotes y las posibilidades de extensión propias de GeoCeDG.
> 2. Si resulta imprescindible modificar `ConstructionProtocolViewD` o código heredado, justificar el cambio mínimo y su compatibilidad.
> 3. No modificar geometría, DAG, identidad, persistencia ni Undo.
> 4. Evitar que cada porción vuelva a procesar todas las filas.
> 5. Mantener la coherencia de numeración, orden, selección, navegación y presentación.
> 6. Verificar el comportamiento en una ventana real, con tamaños progresivos y el Protocolo visible.
> 7. Comprobar que el refresco no bloquea prolongadamente la interfaz y que el resultado final es idéntico al de una actualización completa.
> 8. No introducir un límite arbitrario al tamaño del lote para resolver S6.
>
> Se autoriza diseñar y probar la solución en un incremento focal. Si la solución requiere modificar código upstream, presentar primero el diff mínimo propuesto, su justificación y las pruebas de regresión.
> No se autoriza todavía la modificación upstream productiva.
> DXF-BATCH-I1 permanecerá bloqueado por S6 hasta demostrar una solución aceptable o adoptar expresamente otra alternativa.
> Conservar las pruebas y correcciones ya verificadas en I0 sin rehacer la arquitectura transaccional.
