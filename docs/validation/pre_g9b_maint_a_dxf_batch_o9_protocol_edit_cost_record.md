# PRE-G9B-MAINT-A-DXF-BATCH — O9: coste de las ediciones con el Protocolo visible

| Campo | Valor |
|---|---|
| Estado | Registro separado pedido por el autor el 2026-11-30 («sin ampliar automáticamente el alcance S6 a una optimización general de dicha vista»). Sólo medición; no se propone ni se implementa ningún cambio. `selfApproved=false` |
| Candidato | I0-R3 `253ec320b921075022e5932fa3d28f3431cd3b82` |
| Evidencia | `artifacts/agent/dxf-batch-i0-r3-evidence/o9-protocol-edit-cost-w.txt` y la sonda `probes/O9ProtocolEditCostProbeTest.java.txt`, `SHA256SUMS` `0af152adee951b9affd84a2e438966209bf1237ff8aeb753cfefc9f7c4382fff` |

## Medición

Ventana real de GeoCeDG de 1400 × 900, con el Protocolo de Construcción en pantalla. Tras cada lote
DXF de un documento creciente, se mide en el hilo de eventos la duración de una edición ordinaria
aislada:

| Filas del Protocolo | Añadir un punto | Renombrarlo | Moverlo (actualizar) | Borrarlo |
|---|---|---|---|---|
| 161 | 104 ms | 66 ms | 1 ms | 78 ms |
| 801 | 278 ms | 276 ms | 1 ms | 242 ms |
| 3 361 | 1,00 s | 1,05 s | 0 ms | 1,06 s |
| 13 601 | **4,21 s** | **4,17 s** | 1 ms | **4,27 s** |
| 13 601, panel del Protocolo cerrado | 4,20 s | 4,15 s | 1 ms | 4,16 s |

## Causa

- **Añadir, borrar y renombrar.** Las rutas heredadas `add`, `remove` y `rename` de la tabla del
  Protocolo terminan en `updateAll()`, que recalcula el contenido y la altura de todas las filas. Es
  el mismo mecanismo que S6 evitó para el lote.
- **Actualizar.** Sólo actualiza su fila.
- **Panel cerrado.** No ayuda, porque los datos del Protocolo siguen acoplados mientras haya barras
  de navegación registradas, como ocurre en la ventana de GeoCeDG (informe S6 §2.4).

## Alcance

- Es comportamiento heredado y afecta a **cualquier** documento de ese tamaño, se haya creado con un
  lote DXF o no. Un lote DXF sólo permite llegar a ese tamaño en una operación.
- No es un suceso del lote ni de §12.9.
- No se ha cambiado nada: corregirlo exigiría extender a esas rutas heredadas el enfoque incremental
  de S6 o cambiar la política de acoplamiento de la vista. Queda a decisión del autor, fuera de S6 y
  de DXF-BATCH salvo que el autor indique lo contrario.
