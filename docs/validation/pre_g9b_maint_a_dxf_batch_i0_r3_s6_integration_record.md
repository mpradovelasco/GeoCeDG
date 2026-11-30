# PRE-G9B-MAINT-A-DXF-BATCH — I0-R3: integración de S6

| Campo | Valor |
|---|---|
| Estado | Integración de la solución S6 como corrección de I0, autorizada por el autor el 2026-11-30 (texto literal en el anexo A). Resultado técnico; **no** es una aprobación del autor (`selfApproved=false`). La puerta I0 → I1 sigue cerrada: queda la corrección del archivo de recuperación (O1, [propuesta](pre_g9b_maint_a_dxf_batch_o1_recovery_archive_proposal.md)) |
| Candidato I0-R3 | **`253ec320b921075022e5932fa3d28f3431cd3b82`** (árbol **`9135fb4395e784d3944676e089dc83b9a581fa52`**), rama `phase/pre-g9b-maint-a-dxf-batch`, hijo del informe S6 `03a9dc87` |
| Origen | prototipo `8968068fc45477f0a6656480c440dfe130fb9529` de `research/pre-g9b-maint-a-dxf-batch-s6`, que se conserva con su evidencia (`artifacts/agent/dxf-batch-s6-evidence/`) |
| Verificación | STATIC sobre I0-R3: `verification-c85bd4c6350c4a11a48d3880b5fdde0c`, `ACCEPTED`/`COMPLETE`, `result_hash` `89b8a59481a66d6eecc891c26a5f261b7d64ecb93a250a2bedfd1cb2dd413c89` (sólo los diagnósticos permanentes: gobernanza `FINDING`, consistencia histórica `UNAVAILABLE`); copia en `artifacts/agent/dxf-batch-i0-r3-static-253ec320/` |
| Evidencia | `artifacts/agent/dxf-batch-i0-r3-evidence/` de la copia principal (no versionado), `SHA256SUMS` `0af152adee951b9affd84a2e438966209bf1237ff8aeb753cfefc9f7c4382fff` |

## 1. Condiciones de la autorización

| # | Condición | Resultado | Evidencia |
|---|---|---|---|
| 1 | Ascendencia y diff exacto revisados antes de integrar | el prototipo y el candidato descienden directamente de `c61b183f` y tocan ficheros disjuntos (código, pruebas y registro frente a documentación); el diff del prototipo se revisó completo | §2 |
| 2 | Rama de investigación y evidencia conservadas | `research/pre-g9b-maint-a-dxf-batch-s6` sigue en `8968068f`; `artifacts/agent/dxf-batch-s6-evidence/` intacta | — |
| 3 | Sin cambios experimentales fuera de S6 | las sondas viven en el bloc de notas, no en el árbol; el código de producción es idéntico al del prototipo | §2 |
| 4 | Pruebas focales, ventana real con el Protocolo visible y regresiones | todo verde salvo dos fallos ajenos conocidos | §3, §4 |
| 5 | Lotes crecientes y cambios de ancho de columnas | 16, 64, 256 y 1024 entidades; después se ensancha el Protocolo con 13 601 filas | §4 |
| 6 | Geometría, DAG, identidad, persistencia y Undo sin cambios semánticos | sólo la vista del Protocolo y la división del refresco posterior al LP; I0 24/24 (Undo, Redo, guardar y reabrir), W de I0 | §3 |
| 7 | Cambio upstream registrado y justificado | `docs/upstream/modified-files.yml`: la entrada de `ConstructionProtocolViewD.java` describe el cambio, su justificación ([informe S6](pre_g9b_maint_a_dxf_batch_s6_design_report.md)) y su origen; pruebas registradas | §5 |
| 8 | Nuevo candidato congelado y verificado sobre su SHA y árbol | I0-R3 `253ec320` / `9135fb43`; STATIC, regresión completa y sonda W sobre ese SHA | cabecera, §3, §4 |

## 2. Ascendencia y diff

- `8968068f` (prototipo) y `03a9dc87` (informe S6) tienen el mismo padre, `c61b183f`.
- La integración aplica el prototipo sobre `03a9dc87` sin conflictos.
- **Diferencias con el prototipo:**
  - el registro de `docs/upstream/modified-files.yml`, que ahora dice «correction of I0 integrated by the author decision of 2026-11-30» en lugar de «research prototype, not authorized for production»;
  - en `GeoCeDGDxfBatchS6WindowTest`, la comprobación de la condición 5 en ventana real: se ensancha el Protocolo y se verifica que el re-medido dividido termina, se mantiene acotado y da las alturas de un re-medido completo.
- El código de producción (`ConstructionProtocolViewD.java`, `GeoCeDGDxfBatchTransaction.java`, `GeoCeDGDxfBatchController.java`) es **idéntico byte a byte** al del prototipo: `git diff 8968068f 253ec320 -- source/desktop/desktop/src/main` está vacío.

## 3. Pruebas

| Ejecución | Árbol | Resultado |
|---|---|---|
| Suites focales: lote DXF (I0, S6 D, S6 W, W de I0), CU5, S4, P0, ciclo de vida del documento, registro de acciones, Classic y escáner DXF0, más checkstyle | integración antes de la comprobación W definitiva | 109/109; checkstyle sin avisos en los ficheros S6 |
| `GeoCeDGDxfBatchS6WindowTest` con la comprobación definitiva de columnas | contenido de I0-R3 | pasa |
| **Suite GeoCeDG de Desktop completa** (`org.geocedg.desktop.*`, 226 clases) | **`253ec320`** | 1755 pruebas, 2 fallos ajenos a S6, ya conocidos: `G9U1Revision3AlgebraEditingDiagnostic` (necesita el fichero de humo del autor `artifacts/smoke-test-g9u1/Revision3.cedg`, ausente en esta copia) y `PreG9BCu2AuthorModelConsumerTest` (fallo previo de la costura `e_2`, que también falla en la base) |

## 4. Ventana real, Protocolo visible (visor de 190 × 248 en una ventana de 1400 × 900)

Lotes sucesivos en un mismo documento, sobre `253ec320`:

| Entidades | Filas | Porciones `refresh.slice` | Latencia máx. del hilo de eventos (refresco / 3 s después) | Igual a actualización completa / reconstrucción |
|---|---|---|---|---|
| 16 | 1 → 161 | 2 × ≤ 69 ms | 92 / 81 ms | sí / sí |
| 64 | 161 → 801 | 7 × ≤ 68 ms | 93 / 16 ms | sí / sí |
| 256 | 801 → 3 361 | 15 × ≤ 62 ms | 126 / 63 ms | sí / sí |
| 1024 | 3 361 → 13 601 | 65 × ≤ 63 ms | 137 / 69 ms | sí / sí |

**Cambio de ancho de columnas** con 13 601 filas: se ensancha el Protocolo, como al arrastrar el
divisor, y la tabla pasa de 180 a 340 píxeles. Todas las filas se vuelven a medir en sucesos
acotados durante 3,7 s, con una latencia máxima de 137 ms, y las alturas finales son las de un
re-medido completo. La prueba registrada hace lo mismo con 3 361 filas: 0,94 s y latencia máxima de 86 ms.

## 5. Registro upstream

`docs/upstream/modified-files.yml`:

- **`ConstructionProtocolViewD.java`** («modified», ya registrado por S4, P0 y CU5 B02). Se añade la
  frase S6, que describe:
  - `ConstructionTableDataD.addRows`;
  - `legacyRowHeight`, extraído sin cambio de comportamiento;
  - el re-medido diferido dividido, con su origen y su justificación.
- **Ficheros GeoCeDG y pruebas I0 afectados.** Se amplían sus propósitos con la nota S6.
- **Pruebas nuevas.** Se registran como añadidas.
- **Módulo compartido.** No se toca.

## 6. Estado

- S6 está integrado como corrección de I0 en el candidato I0-R3.
- La puerta I0 → I1 sigue **cerrada**, porque el autor condicionó el paso a I1 a que la preparación
  del archivo de recuperación cumpla las garantías de cancelación y respuesta. Hoy no las cumple:
  15–16 s de bloqueo con 13 441 objetos. La corrección mínima exige modificar el contrato, y se
  propone en el [informe O1](pre_g9b_maint_a_dxf_batch_o1_recovery_archive_proposal.md).
- También queda pendiente el registro de la prueba W en una selección PHASE.
- El coste de las ediciones posteriores con el Protocolo visible se registra aparte, sin ampliar S6
  ([registro O9](pre_g9b_maint_a_dxf_batch_o9_protocol_edit_cost_record.md)).
- Estado de salida: «DXF-BATCH — BLOCKED ON DEMONSTRATED TECHNICAL OR NORMATIVE CONDITION».
  I1 no se inicia.
- Sin `FINAL`, publicación, cambio de versión ni G9B; `selfApproved=false`.

## Anexo A. Decisión del autor (2026-11-30, literal)

> GeoCeDG — Decisión autoral S6
> APRUEBO integrar la solución S6 del prototipo `8968068f` en la rama candidata `phase/pre-g9b-maint-a-dxf-batch`.
> La autorización incluye el cambio mínimo de `ConstructionProtocolViewD.java`, las modificaciones GeoCeDG asociadas, las pruebas y los registros de upstream correspondientes.
> Condiciones:
>
> 1. Comprobar la ascendencia y revisar el diff exacto antes de integrar.
> 2. Preservar la rama de investigación y su evidencia.
> 3. No incorporar cambios experimentales fuera del alcance S6.
> 4. Ejecutar las pruebas focales, la prueba en ventana real con el Protocolo efectivamente visible y las regresiones aplicables.
> 5. Verificar el comportamiento con lotes crecientes y con cambios de ancho de columnas.
> 6. Conservar geometría, DAG, identidad, persistencia y Undo sin cambios semánticos.
> 7. Registrar el cambio upstream y su justificación.
> 8. Congelar un nuevo candidato y verificarlo sobre su SHA y árbol exactos.
>
> La integración S6 queda autorizada como corrección de I0.
> Antes de promover I0 a I1, caracterizar y proponer la corrección mínima del bloqueo de interfaz producido por la preparación del archivo de recuperación, que alcanza entre 9 y 16 segundos en documentos grandes. No se autoriza aceptar silenciosamente ese bloqueo como conforme al contrato.
> Registrar por separado el coste de las ediciones posteriores con el Protocolo visible, sin ampliar automáticamente el alcance S6 a una optimización general de dicha vista.
> Si la revisión integrada de S6 es satisfactoria y la preparación del archivo de recuperación cumple las garantías de cancelación y respuesta, continuar con I1 conforme a la autorización condicional vigente.
> No ejecutar `FINAL`, publicar, cambiar la versión ni iniciar G9B.
