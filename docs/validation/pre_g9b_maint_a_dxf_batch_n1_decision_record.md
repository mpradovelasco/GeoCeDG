# PRE-G9B-MAINT-A-DXF-BATCH — registro de decisiones autorales de la etapa N1

| Campo | Valor |
|---|---|
| Estado | **REGISTRO DE DECISIONES AUTORALES (N1).** `selfApproved=false`. Registra las decisiones que la instrucción autoral del 2026-11-29 ordena registrar en N1 y la caracterización de los efectos globales que pide. **No adopta** el contrato, la ADR 0046 ni las enmiendas: la adopción condicionada corresponde a N2 y sólo procede si se cumplen las nueve condiciones de §4.1 de la instrucción. No autoriza ningún código antes de N2 |
| Insumo autoral | «GeoCeDG — PRE-G9B-MAINT-A-DXF-BATCH — Consolidación normativa, adopción condicionada, prueba vertical e implementación», escrito por el autor en la sesión del 2026-11-29; texto literal en el anexo A y copia con hash en la evidencia N1 (`author-instruction-2026-11-29-n1-i1.md`) |
| Base | rama `phase/pre-g9b-maint-a-dxf-batch-s0-r3`, candidato `87b00f3c1ed84e1dad530a51bd8fb1b265d7fcd3` (árbol `6a7d5d1854c66aeec66240ba6f93d8de5c57e030`, STATIC `verification-8c956680e061451f82ab5572f789c504` aceptado); `main` publicado `a59f1faf12f900405c64209f719496c33b41dae1` (árbol `80a929abf034760c3332be54534263c0d984b15e`) sin cambios |
| Evidencia N1 | `artifacts/agent/dxf-batch-n1-evidence/` (`SHA256SUMS.txt` `a095fd934455a55ea77a664de35256b5ee9da7a052e88b9f84659966970f3922`; misma copia en el checkout principal): sonda de scratch `DxfBatchN1ColorProbe` sobre `87b00f3c` |
| Corrección N2 | Tras la auditoría independiente de N2 ([informe](pre_g9b_maint_a_dxf_batch_n2_audit_report.md)), el 2026-11-30 se corrigieron en este registro la etiqueta de una fila de la medición (§2.1), el argumento sobre `isAutoColor` (§2.1), los identificadores y la solución del inventario (§2.2, alineados con el contrato §12.12) y las derivaciones de DB-8, DB-12, DB-14 y DB-18 (§3). Las decisiones del autor (§1 y anexo A) no cambian |
| Documentos afectados | contrato [`cedg-dxf-batch-import/v1`](../../geocedg/specs/import/dxf-batch-import.md) revisión 8; [ADR 0046](../adr/0046-single-undo-step-for-dxf-batch-import.md) revisión 8; [hoja de decisiones](pre_g9b_maint_a_dxf_batch_n0_author_decision_sheet.md) revisión 8; [matriz de validación](pre_g9b_maint_a_dxf_batch_validation_matrix.md) revisión 7; [prompt de implementación](../../.github/prompts/tasks/pre-g9b-maint-a-dxf-batch-implementation.prompt.md) |

## 1. Decisiones registradas

Cada fila resume la decisión; el texto que rige es el literal del anexo A, §3 de la instrucción.

| Id | Decisión del autor | Efecto en los candidatos normativos |
|---|---|---|
| DB-25a | «Se adopta A2-I como arquitectura candidata autorizada para implementación, condicionada a demostrar el aislamiento transaccional», con nueve propiedades obligatorias (preparación fuera del documento activo; estimación previa y aceptación; confirmación por porciones con oportunidad efectiva de cancelar entre ellas; un único resultado documental confirmado; un único paso Undo/Redo; rollback íntegro ante cancelación o fallo global; continuación ante fallos individuales recuperables; referencias DXF fuera del DAG; identidades asignadas y conservadas por las autoridades existentes); sin límite temporal arbitrario; el objetivo temporal de las porciones es experimental y se calibra en el producto, sin presentarlo como cota universal; sección crítica final mínima con punto de linealización explícito | contrato §1.7, §5, §12.5, §12.9, §20; ADR 0046 decisiones 1, 2 y estado |
| DB-32 | Aceptación después de leer y clasificar el DXF y antes de modificar el documento; el usuario ve referencias admitidas y no admitidas, conversiones exactas previstas, aproximaciones previstas, entidades que quedan como referencias, número estimado de objetos CeDG, complejidad relevante, duración estimada con incertidumbre, advertencias de memoria y recursos y garantías de cancelación y Undo; la estimación usa las mediciones disponibles y se recalibra con Desktop real; nueva aceptación si una estimación posterior supera el límite superior aceptado; sin predicción fiable, se comunica la incertidumbre y no se inventa una duración; una duración elevada no es causa de rechazo; se mantienen las precondiciones geométricas y los presupuestos de seguridad | contrato §5.3, §12.9, §16; matriz BT-55, BT-66 |
| DB-33 | **Ratificada**: visualización progresiva de construcciones provisionales sin que puedan consumirse como resultados confirmados; aislamiento «transaccional y semántico, no solo visual»; rutas protegidas: herramientas y selección; scripts y API; CAS y consumidores internos; atajos; arrastrar y soltar; apertura, sustitución y cierre documental; guardado y exportación; Undo/Redo; observadores y callbacks; temporizadores y tareas asíncronas; operaciones externas con efectos duraderos; la garantía vale también con los objetos ya en `Construction`; si no puede garantizarse, se detiene la promoción de la prueba vertical y se presentan F-1/F-2, sin escoger otra semántica en silencio | contrato §12.11 (tabla de clases de ruta alineada con la lista del autor); matriz BT-61; prompt |
| DB-35 | **Efectos globales fuera del documento** (identificador nuevo de esta hoja para la sección «Efectos globales fuera del documento» de la instrucción): una importación cancelada no deja mutaciones globales indebidas que afecten a operaciones posteriores; se caracterizan y se define una solución mínima; se prefiere prevenir la mutación o aislar su consumo dentro de la transacción; no se restaura ciegamente un contador global compartido; la solución cubre cancelación, fallo y confirmación satisfactoria; otros efectos comparables entran en el inventario y en las pruebas | contrato §12.12 (nuevo); ADR 0046 decisión 9; matriz BT-64, BT-65; §2 de este registro |
| DB-34 | Prueba vertical temprana en una ventana real de Desktop como condición obligatoria de la implementación; las sondas sin ventana no bastan; debe demostrar interfaz con respuesta, cancelación efectiva, visualización provisional, aislamiento de operaciones externas, Undo único, Redo, restauración integral, ausencia de efectos globales indebidos y persistencia y reapertura coherentes; antes de ampliar significativamente el tamaño de los lotes o completar la interfaz definitiva | contrato §18.1 (nuevo); matriz §4 (puerta I0); prompt |

## 2. Caracterización de los efectos globales (DB-35)

### 2.1 Medición

Sonda `DxfBatchN1ColorProbe` (evidencia N1, `n1-color.txt`). Índices de los tres esquemas de
`AutoColor` (estado estático privado de la JVM, sin reinicio) leídos por reflexión en la sonda:

| Paso | `CURVES` | Cambió |
|---|---|---|
| inicio (índices puestos a 0) | 0 | — |
| creación de la aplicación viva | 0 | no |
| punto libre y función `f(x)=x^2` (control positivo: una función con color automático) | 1 | sí (+1) |
| preparación pura de 40 referencias `MIX` (pasos 1–3) | 1 | **no** |
| creación de un anfitrión auxiliar | 1 | **no** |
| ruta R2 en el anfitrión auxiliar: 34 construcciones (30 conversiones exactas y 4 aproximaciones), 2 fallos tipados, 4 referencias sin oferta | 1 | **no** |
| ruta R2 en el documento vivo, mismo lote | 1 | **no** |
| Undo + Redo del documento vivo (dos recargas nativas de un documento con una función de color automático) | 3 | sí (+2) |
| recarga por la ruta genérica `GgbAPI.setXML` (no es la ruta de la restauración, que el contrato §12.8 excluye) | 4 | sí (+1) |

La ruta R2 no consume el índice: no cambió tras crear 34 construcciones en el anfitrión y en el
documento vivo (puntos libres, listas, el número del grado y la curva `GeoLocusV2`, que usa los
prototipos V2 y no consulta `AutoColor`). La marca `isAutoColor()` de los objetos creados no es una
prueba (sólo cuenta en los prototipos de los valores por defecto); la prueba es la medición de los
índices. Los consumidores del índice son `GeoElement.setColorVisualStyle`,
`AlgebraProcessor.setEquationLabelAndVisualStyle` (sólo en la aplicación gráfica) y
`AlgoSphereNDPointRadius`, todos mutaciones de una construcción. El índice lo avanza la **recarga**
de un documento que contiene objetos con color automático (funciones, curvas paramétricas
clásicas): una unidad por objeto y recarga. Para la ruta de la restauración (lector nativo de
Undo) la evidencia es la fila Undo + Redo (+2 con un objeto de color automático); la última fila
usó la ruta genérica. La ejecución de la sonda terminó `FAILED` en un paso posterior a estas
mediciones (`g(x)=x^3` tras `setXML`, error de contexto de redefinición ajeno a la medición; ver
`README.txt` de la evidencia). El color serializado de esos objetos no cambia; cambia el color
automático del **siguiente** objeto que se cree en cualquier documento de la JVM.

La observación previa de S0-R3 («crear curvas lo avanza», R10 y nota F27 de la auditoría) era una
hipótesis no medida; esta medición la corrige.

### 2.2 Inventario y solución mínima

| Id | Efecto fuera del documento | Origen | Clasificación | Solución |
|---|---|---|---|---|
| G1 | índices de `AutoColor` | recarga nativa de la restauración (§12.8) tras Cancel o fallo; Undo/Redo ordinarios | **mutación global indebida** si queda tras una cancelación o un fallo | **prevención** en la preparación y la confirmación: la ruta R2 no consume el índice (medido; prueba de regresión); **aislamiento del consumo** de la restauración, aplicado sólo con exclusividad afirmada (contrato §12.12): la recarga en un único evento del hilo de eventos de la transacción, con los diálogos de error desactivados, un contador de eventos despachados durante la recarga y ninguna mutación de construcción fuera del hilo de eventos (todos los consumidores son mutaciones de construcción; el paso 4 en el hilo de eventos); dentro de ese evento la transacción lee el siguiente color de cada esquema sin desplazarlo (`getNext(false)`) y, en un `finally` tras la recarga, avanza el esquema con la API pública hasta que ese color vuelve a ser el siguiente; no restaura nunca un valor capturado antes (el consumo de otros documentos entre porciones se conserva); si hubo un despacho anidado no compensa e informa. Undo y Redo de un lote confirmado conservan el comportamiento heredado (deuda O-23) |
| G2 | secuencia global de fuentes de tokens espaciales (`DefaultSpatialTokenSource`); ámbitos de porción Locus (`LocusEvaluationSession2D`); contador de identificadores de elementos, por aplicación (`App.getNextCeIDcounter`) | anfitrión auxiliar y documento vivo | benignos: identificadores opacos o únicos, comprobados contra colisión donde corresponde; un hueco no es observable | ninguna; documentados |
| G3 | archivos temporales de los estados Undo del historial temporal y sus registros `deleteOnExit` | barrera, registro síncrono, restauración | efecto externo duradero si quedaran | se borran en el punto de linealización y en la restauración; las entradas `deleteOnExit` son el comportamiento heredado de todo almacén Undo (benignas); prueba BT-65 |
| G4 | anfitrión auxiliar: marcos registrados (`GeoGebraFrame`), su `KeyEventDispatcher` y sus oyentes AWT, la instancia activa, la lista de archivos recientes, preferencias, estado de aplicación del proceso | paso 4 | efecto externo si quedara algo de ello | ayudante oculto de Insertar archivo creado, usado y liberado en el hilo de eventos (`newInsertionHelper`/`releaseInsertionHelper`, reglas H-1 a H-3) en toda salida y antes de declarar el estado terminal; prueba BT-65 |
| G5 | último directorio del selector de archivos; registro de diagnóstico (`Log`) | elección del archivo, antes de la transacción; todo el lote | comportamiento existente de la importación; diagnóstico | sin cambio |

La implementación completa el inventario (DB-33, BT-61) y añade todo efecto comparable que
encuentre.

## 3. Resolución de las demás decisiones de la hoja

La adopción condicionada exige que toda regla sustantiva derive de decisiones autorales expresas
o de contratos aprobados y que no queden decisiones arquitectónicas abiertas indispensables
(instrucción §4.1, condiciones 1 y 4). Las decisiones que la hoja dejaba con recomendación se
resuelven así; la auditoría de N2 comprueba cada derivación y, si alguna no se sostiene, N2 se
detiene con una hoja de decisión.

| Id | Resolución | Fuente |
|---|---|---|
| DB-1, DB-2, DB-17 | adopción condicionada del contrato consolidado, de las enmiendas focales y de la ADR 0046 en N2, sólo si se cumplen las nueve condiciones | instrucción §4.1 |
| DB-20 | autorización condicionada de I0 (§5) e I1 (§6) sobre una rama descendiente del SHA adoptado en N2 | instrucción §5, §6, §14 |
| DB-12 | **corregida en N2**: sin fracción fija del heap (la lectura (a) de C-4 es un criterio de aceptación del ciclo del almacén, no un techo de lote) ni límite numérico de objetos; rechazo antes de mutar sólo cuando la predicción calibrada en el producto, con su margen medido, dice que la operación, su rollback o una recarga posterior del documento resultante no pueden completarse en el heap disponible; advertencia de memoria en la estimación | instrucción §6: «Ante recursos insuficientes, fallar de forma segura antes de mutar cuando sea posible»; «sin extrapolar límites numéricos desde corpus insuficientes»; DB-32 «advertencias de memoria y recursos» |
| DB-28 | integrada en la estimación como parte de la «complejidad relevante» | DB-32 |
| DB-29 | elección técnica: un aplazamiento tras la espera acotada y después rechazo antes de mutar; las dos opciones conservan todas las garantías (nunca se absorbe un almacén ajeno) | contrato §12.7 paso 1; instrucción §11 (diseño interno coherente con el contrato) |
| DB-6 | Redo rechazado atómicamente con mensaje ante id duplicado o presupuesto superado | «Se mantienen … los presupuestos de seguridad vigentes» (DB-32); atomicidad y presupuesto de R-c §5.3 |
| DB-23 | si la implementación no demuestra la restauración completa para una clase de documento, el modo con construcciones se rechaza en ella | DB-25a propiedad 6 («rollback íntegro»); instrucción §6 «Recursos y estados documentales anteriores preservados» |
| DB-4 | Undo sólo en el modo con construcciones; la importación sólo de referencias sigue fuera de Undo | instrucción §6: «La excepción de Undo del lote no convierte R-c en parte del Undo ordinario de todas las operaciones» |
| DB-8 | tolerancia por referencia propuesta por AX-D6 (`RELATIVE` con `f = 10^-5` editable) y `ABSOLUTE` opcional; `ε_r` y `ε_abs` en unidades del modelo; **corregida en N2**: la estimación muestra el rango de las `ε_r` en unidades del modelo antes de aceptar (AX-D6: propuesta visible, editable, nunca aplicada en silencio) | instrucción §6: «Tolerancia propuesta AX-D6, editable y expresada en unidades del modelo»; AD-3 |
| DB-19 | aproximación desactivada por defecto | AGENTS §1.8 (ninguna aproximación silenciosa); instrucción §6 «Aproximación opcional» |
| DB-9 | ningún cambio automático de grado | AX-D6 (deducida) |
| DB-13 | elección de modo dentro del flujo «Importar referencia DXF…» | instrucción §6 «Diálogo de importación. Opciones de conversión y aproximación» |
| DB-14 | **retirada en N2**: la opción no se ofrece en v1 | ninguna fuente autoral; `cedg-reference-store/v1` §7 admite los registros importados visibles |
| DB-15 | informe sólo en memoria | D-R1-5 |
| DB-16 | sin indicador de novedad; madurez formal en el cierre del autor | D-R1-10 (precedentes RC-D14 y AX-D10) |
| DB-18 | `ORDINARY`; etiqueta de planificación `INTEGRATED_PHASE` = `STATIC + PHASE PRE-G9B-MAINT-A-DXF-BATCH + INTEGRATION` según el registro ejecutable vigente; `FINAL` no ejecutado; `GUIDE_IMPACT = UPDATE`; smokes SMK-1 a SMK-9 | instrucción §8 («ejecutar las PHASE correspondientes e INTEGRATION según los contratos canónicos»; «No ejecutar FINAL»); no la parte archivada de `verification-levels.md` |
| DB-25b, DB-27 | superadas | política del 2026-11-29 |

## 4. Límites

Este registro no adopta ni aprueba nada, no declara `PASS — AUTHOR APPROVED` y no autoriza código
antes de N2. G9B sigue `DESIGNED — NOT AUTHORIZED`. `main`, las etiquetas, la versión del producto,
el libro y las ramas `phase/pre-g9b-maint-a-dxf-batch-n0-s0` y `phase/pre-g9b-maint-roadmap-1-2-3`
no se tocan.

## Anexo A — Instrucción autoral del 2026-11-29 (literal)

> GeoCeDG — PRE-G9B-MAINT-A-DXF-BATCH
>
> Consolidación normativa, adopción condicionada, prueba vertical e implementación
>
> 1. Autorización autoral
>
> AUTORIZO ejecutar de forma secuencial y coordinada el cierre normativo y, si se cumplen las condiciones objetivas de entrada, la prueba vertical y la implementación productiva de DXF-BATCH.
>
> La autorización comprende cuatro etapas:
>
> - N1 — Consolidación normativa final.
> - N2 — Auditoría integral y adopción condicionada del contrato, ADR y enmiendas.
> - I0 — Prueba vertical pequeña sobre Desktop real.
> - I1 — Implementación completa, integración y verificación.
>
> El coordinador puede delegar, desarrollar, probar y corregir autónomamente dentro del alcance aprobado.
>
> No deberá detenerse entre etapas que hayan superado sus condiciones de entrada. Sí deberá detenerse ante contradicciones materiales, garantías no demostradas, cambios de arquitectura o ampliaciones del alcance autorizado.
>
> Esta instrucción constituye una autorización autoral condicional de ejecución, no una aprobación anticipada de los resultados de la implementación.
>
> No declarar "PASS — AUTHOR APPROVED" para un resultado técnico que todavía no haya sido revisado por el autor.
>
> 2. Estado y autoridad
>
> Repositorio:
>
> "mpradovelasco/GeoCeDG"
>
> Base publicada conocida:
>
> - Commit: "a59f1faf12f900405c64209f719496c33b41dae1"
> - Tree: "80a929abf034760c3332be54534263c0d984b15e"
>
> Interoperabilidad previa:
>
> "PRE-G9B-MAINT INTEROP + INTEROP-UX-R1 — PASS — AUTHOR APPROVED — PUBLISHED"
>
> Rama de trabajo normativo:
>
> "phase/pre-g9b-maint-a-dxf-batch-s0-r3"
>
> Worktree comunicado:
>
> "GeoCeDG-wt-maint-dxf-batch-s0-r3"
>
> Último candidato comunicado:
>
> - Commit abreviado: "87b00f3c"
> - Tree abreviado: "6a7d5d18"
>
> Este candidato incorpora la decisión DB-33 y tiene STATIC aceptado.
>
> Recuperar las identidades completas y verificar todos estos datos directamente mediante Git.
>
> La rama anterior DXF-BATCH-N0/S0 y la de planificación 1.2.3 contienen trabajo propio: conservarlas.
>
> Leer antes de actuar:
>
> - "AGENTS.md" y "CLAUDE.md".
> - Roadmap vigente.
> - Contratos R-c, A-DXF1 y B-spline 2D.
> - Contrato candidato "cedg-dxf-batch-import/v1", revisión 7.
> - ADR 0046 propuesta.
> - Hoja DB-1 a DB-34.
> - Matriz BT-1 a BT-63 y SMK-1 a SMK-9.
> - Caracterizaciones S0, S0-R2 y S0-R3.
> - Revisión conjunta de DB-25.
> - Evidencias de cancelación, rendimiento y memoria.
> - Auditorías independientes.
> - Código real de "Construction", Desktop, almacén R-c y Undo.
>
> No reconstruir las decisiones desde resúmenes conversacionales cuando exista autoridad versionada.
>
> 3. Etapa N1 — Decisiones normativas finales
>
> Registrar las siguientes decisiones del autor.
>
> DB-25a — Arquitectura
>
> Se adopta A2-I como arquitectura candidata autorizada para implementación, condicionada a demostrar el aislamiento transaccional.
>
> Sus propiedades obligatorias son:
>
> 1. Preparación fuera del documento activo.
> 2. Estimación previa y aceptación del usuario.
> 3. Confirmación por porciones, con oportunidad efectiva de cancelar entre ellas.
> 4. Un único resultado documental confirmado.
> 5. Un único paso Undo/Redo para el lote completo.
> 6. Rollback íntegro ante cancelación o fallo global.
> 7. Continuación ante fallos individuales recuperables.
> 8. Referencias DXF fuera del DAG.
> 9. Identidades asignadas y conservadas por las autoridades existentes.
>
> No imponer un límite temporal arbitrario a la importación.
>
> Las porciones deberán mantener la capacidad de respuesta de Desktop. El objetivo temporal experimental debe calibrarse en el producto, sin presentarlo como una cota universal demostrada.
>
> La sección crítica final debe ser mínima, con un punto de linealización explícito.
>
> DB-32 — Estimación y aceptación
>
> Se aprueba solicitar aceptación después de leer y clasificar el DXF y antes de modificar el documento.
>
> El usuario verá:
>
> - Referencias admitidas y no admitidas.
> - Conversiones exactas previstas.
> - Aproximaciones previstas.
> - Entidades que permanecerán solo como referencias.
> - Número estimado de objetos CeDG.
> - Complejidad relevante.
> - Duración estimada, con incertidumbre.
> - Advertencias de memoria y recursos.
> - Garantías de cancelación y Undo.
>
> La estimación utilizará las mediciones disponibles y deberá recalibrarse con Desktop real.
>
> Si una estimación posterior supera el límite superior previamente aceptado, solicitar una nueva aceptación antes de continuar.
>
> Si no existe una predicción fiable, comunicar expresamente la incertidumbre y no inventar una duración.
>
> Una duración elevada no será por sí misma causa de rechazo.
>
> Se mantienen las precondiciones geométricas y los presupuestos de seguridad vigentes.
>
> DB-33 — Provisionalidad visible y aislamiento
>
> Se ratifica la decisión ya registrada:
>
> Mostrar progresivamente las construcciones provisionales, sin permitir que sean consumidas como resultados confirmados.
>
> El aislamiento será transaccional y semántico, no solo visual.
>
> La operación deberá proteger:
>
> - Herramientas y selección.
> - Scripts y API.
> - CAS y consumidores internos pertinentes.
> - Atajos de teclado.
> - Drag and drop.
> - Apertura, sustitución y cierre documental.
> - Guardado y exportación.
> - Undo/Redo.
> - Observadores y callbacks.
> - Temporizadores y tareas asíncronas.
> - Operaciones externas con efectos duraderos.
>
> La garantía debe ser válida también cuando los objetos provisionales ya se encuentran en "Construction".
>
> Si la implementación demuestra que no puede garantizarla con esa representación, detener la promoción de la prueba vertical y presentar las alternativas F-1/F-2. No escoger otra semántica silenciosamente.
>
> Efectos globales fuera del documento
>
> La caracterización ha detectado un efecto sobre el índice global de color de la JVM.
>
> Una importación cancelada no debe dejar mutaciones globales indebidas que afecten a operaciones posteriores.
>
> Caracterizar y definir una solución mínima para estos efectos.
>
> Preferir prevenir la mutación global durante la fase provisional o aislar su consumo dentro de la transacción.
>
> No restaurar ciegamente un contador global compartido si ello puede revertir operaciones legítimas de otros documentos o procesos.
>
> La solución deberá cubrir cancelación, fallo y confirmación satisfactoria.
>
> Si aparecen otros efectos externos comparables, incorporarlos al inventario y a las pruebas.
>
> DB-34 — Primera puerta de Desktop real
>
> Se adopta como condición obligatoria de la implementación la ejecución temprana de una prueba vertical en una ventana real de Desktop.
>
> No bastan las sondas headless.
>
> La prueba debe demostrar:
>
> - Interfaz responsive durante la confirmación.
> - Cancelación efectiva.
> - Visualización provisional.
> - Aislamiento de operaciones externas.
> - Undo único.
> - Redo.
> - Restauración integral.
> - Ausencia de efectos globales indebidos.
> - Persistencia y reapertura coherentes.
>
> La ventana real debe probarse antes de ampliar significativamente el tamaño de los lotes o completar la interfaz definitiva.
>
> 4. Etapa N2 — Auditoría integral del contrato
>
> Una vez consolidadas estas decisiones, realizar una revisión independiente completa, no limitada a las últimas enmiendas, de:
>
> - "cedg-dxf-batch-import/v1".
> - ADR 0046.
> - Enmiendas propuestas a "cedg-reference-store/v1".
> - Contratos afectados de identidad y Undo.
> - Matriz de validación.
> - Hoja de decisiones.
> - Prompt de implementación.
>
> Contrastar el texto íntegro con las decisiones autorales y la implementación existente.
>
> La auditoría debe comprobar expresamente:
>
> Semántica geométrica. Conversión exacta, aproximación estimada, fallos tipados, dominio, parametrización, identidad, procedencia y ausencia de nuevas dependencias sobre el almacén.
>
> Transacción. Atomicidad individual, resultado global, Undo/Redo único, cancelación, rollback, punto de linealización y protección frente a tareas tardías.
>
> Aislamiento. Diferenciación entre presentación provisional y resultados geométricos confirmados, rutas internas y externas y efectos fuera del documento.
>
> Compatibilidad. Documentos preexistentes, Classic, persistencia, serialización, versiones y regeneración dinámica.
>
> Recursos. Memoria, presupuestos configurables, estimación de tiempo, capacidad de respuesta y comportamiento ante agotamiento de recursos.
>
> Interfaz. Localización, consentimiento, progreso, cancelación, recuperación, errores e informe de resultados.
>
> Validación. Correspondencia de cada obligación con una prueba discriminante y evidencia de los controles negativos cuando corresponda.
>
> Upstream. Mínimo impacto, justificación de cada modificación y comparación con soluciones GeoCeDG-owned.
>
> No convertir evidencia de sondas en garantías de implementación.
>
> 4.1 Regla de adopción normativa condicionada
>
> El autor autoriza condicionalmente la adopción de la revisión consolidada de "cedg-dxf-batch-import/v1", la ADR 0046 y las enmiendas focales necesarias, exclusivamente si:
>
> 1. Todas sus reglas sustantivas derivan de decisiones autorales expresas o de contratos ya aprobados.
> 2. DB-25a, DB-32, DB-33 y DB-34 coinciden exactamente con esta instrucción.
> 3. La auditoría independiente no encuentra contradicciones materiales.
> 4. No quedan decisiones arquitectónicas abiertas indispensables para la implementación.
> 5. No se añaden garantías científicas no demostradas.
> 6. Las modificaciones a R-c se limitan a la excepción transaccional del Undo único de importación.
> 7. El impacto upstream está identificado y justificado.
> 8. Las pruebas exigibles están especificadas y son ejecutables.
> 9. El candidato normativo está limpio y tiene la verificación correspondiente aceptada.
>
> El agente podrá registrar esta adopción únicamente como ejecución de esta autorización condicional del autor, vinculada a las decisiones y al SHA exacto del candidato normativo.
>
> No deberá atribuirse autoridad propia ni utilizar "selfApproved=true".
>
> Si la revisión exige una nueva elección sustantiva, o una garantía fundamental no puede especificarse sin contradicción, detenerse y presentar una hoja de decisión. No iniciar I0.
>
> La adopción normativa no declara ninguna implementación "PASS — AUTHOR APPROVED".
>
> 5. Etapa I0 — Prueba vertical pequeña
>
> AUTORIZO condicionalmente implementar y ejecutar una prueba vertical productiva limitada, después de satisfacer N2.
>
> Crear una rama de implementación descendiente del candidato normativo adoptado, conservando la historia y el código publicado.
>
> El objetivo no es producir una interfaz completa, sino demostrar de extremo a extremo el protocolo A2-I.
>
> 5.1 Alcance mínimo
>
> Implementar:
>
> 1. Adquisición de un conjunto pequeño de referencias DXF.
> 2. Preparación y clasificación.
> 3. Conversión exacta de casos compatibles.
> 4. Aproximación de un caso racional admitido.
> 5. Resultado de fallo recuperable de una referencia.
> 6. Estimación y consentimiento básico.
> 7. Confirmación por porciones.
> 8. Visualización provisional distinguible.
> 9. Cancelación con rollback completo.
> 10. Registro Undo único y Redo.
> 11. Persistencia/reapertura.
> 12. Guarda transaccional de las rutas externas relevantes.
> 13. Control de efectos globales, incluido el índice de color.
>
> Mantener la semántica geométrica existente. Reutilizar el servicio A-DXF1 sin duplicar su matemática.
>
> La prueba debe utilizar objetos definidos y referencias con procedencias reales, no solo curvas indefinidas.
>
> 5.2 Escenarios obligatorios
>
> Incluir al menos:
>
> - Documento vacío.
> - Documento con construcción preexistente.
> - Documento con referencias preexistentes.
> - Documento con disposiciones de control.
> - Cancelación temprana.
> - Cancelación durante la confirmación.
> - Cancelación próxima a la confirmación final.
> - Fallo individual recuperable.
> - Fallo global inyectado.
> - Operación Undo pendiente o callback tardío.
> - Intento de guardar/exportar por API durante provisionalidad.
> - Intento de activar otra operación documental.
> - Efecto sobre el índice global de color.
> - Undo/Redo y save/reopen tras éxito.
>
> Las pruebas deben comparar el estado documental completo pertinente, no solo el número de objetos o los datos visibles.
>
> 5.3 Prueba real de Desktop
>
> Ejecutar un smoke técnico instrumentado con ventana real:
>
> - Capacidad de respuesta y repintado.
> - Procesamiento de Cancelar.
> - Bloqueo o aislamiento de rutas de entrada.
> - Provisionalidad visible.
> - Recuperación tras cancelar.
> - Coherencia del estado final.
>
> El agente puede realizar esta prueba técnica en un entorno aislado.
>
> No atribuirla al autor ni sustituir con ella el smoke autoral posterior.
>
> Registrar tiempos observados sin presentar sus máximos como garantías universales.
>
> 5.4 Puerta I0 → I1
>
> La continuación automática a I1 solo está autorizada si:
>
> - No existe un defecto demostrado de aislamiento.
> - No quedan estados parciales persistidos o consumibles.
> - Undo/Redo y las identidades son coherentes.
> - La cancelación restaura el estado previo verificablemente.
> - Las tareas tardías no pueden modificarlo después del rollback.
> - Los efectos globales están resueltos.
> - La interfaz real es usable y permite cancelar.
> - No se ha necesitado alterar contratos aprobados fuera del alcance.
> - El impacto upstream permanece dentro del diseño auditado.
> - Las pruebas focales y verificaciones exigibles son satisfactorias.
> - Una revisión independiente confirma que la prueba vertical demuestra el protocolo previsto.
>
> Si falla una condición, corregir autónomamente solo los defectos dentro del diseño aprobado y repetir la prueba afectada.
>
> Si la corrección exige cambiar la arquitectura, la semántica de Undo o la política de aislamiento, detener I1 y elevar la decisión al autor.
>
> No reducir silenciosamente los requisitos para superar la puerta.
>
> 6. Etapa I1 — Implementación completa
>
> AUTORIZO condicionalmente continuar con la implementación completa de DXF-BATCH si I0 ha superado todas sus condiciones.
>
> Extender el piloto, sin sustituir su protocolo verificado, para cubrir:
>
> Importación y clasificación
>
> - Importación exclusiva como referencias.
> - Importación automática con generación de construcciones.
> - Conversión exacta de todas las referencias compatibles.
> - Aproximación opcional de las no convertibles.
> - Conservación de las no aproximables como referencias.
> - Fallos individuales recuperables sin interrumpir el lote.
> - Resultados tipados por referencia.
>
> El alcance inicial se limita a entidades "SPLINE" 2D admitidas por los contratos vigentes.
>
> Configuración de aproximación
>
> Reutilizar los parámetros y las reglas A-DXF1:
>
> - Grado predeterminado 3.
> - Tolerancia propuesta AX-D6, editable y expresada en unidades del modelo.
> - Límite de puntos de control vigente.
> - Límites de trabajo y diagnósticos tipados.
> - Distinción entre "SAMPLE_RESIDUAL", "ESTIMATED" y cualquier garantía certificada futura.
>
> No prometer cotas certificadas que A-DXF1 no calcula.
>
> Interfaz y progreso
>
> - Diálogo de importación.
> - Opciones de conversión y aproximación.
> - Estimación previa y aceptación.
> - Progreso del lote.
> - Estados provisionales identificables.
> - Cancelación.
> - Recuperación y mensajes de error.
> - Informe agregado.
> - Inspección posterior desde el gestor de referencias.
>
> La duración aceptada no actúa como límite temporal de ejecución.
>
> No introducir un máximo arbitrario de tamaño de lote adicional a los presupuestos de seguridad demostrados y a las precondiciones ya aprobadas.
>
> Transacción
>
> Mantener:
>
> - Preparación fuera del documento.
> - Confirmación por porciones.
> - Aislamiento integral.
> - Punto de linealización.
> - Un único Undo.
> - Redo con identidades restauradas.
> - Rollback completo.
> - Protección de operaciones asíncronas.
> - Recursos y estados documentales anteriores preservados.
>
> La excepción de Undo del lote no convierte R-c en parte del Undo ordinario de todas las operaciones.
>
> Seguridad y recursos
>
> Caracterizar progresivamente lotes mayores.
>
> Utilizar controles preventivos fundamentados, sin extrapolar límites numéricos desde corpus insuficientes.
>
> Ante recursos insuficientes, fallar de forma segura antes de mutar cuando sea posible; si el fallo surge durante la transacción, restaurar el estado anterior.
>
> No ocultar errores de memoria o de persistencia bajo una cancelación aparentemente satisfactoria.
>
> 7. Arquitectura y modificaciones upstream
>
> Antes de escribir o modificar una pieza productiva, decidir su capa:
>
> - Kernel compartido: únicamente semántica básica, identidad/persistencia o integración DAG que lo exija.
> - Capa GeoCeDG externa: orquestación del lote, estimación, progreso, análisis y reportes.
> - Desktop: interfaz, presentación provisional, controles de operación y coordinación con el hilo de eventos.
>
> No crear un segundo DAG ni duplicar el gestor semántico de objetos.
>
> No modificar Undo heredado ni introducir rutas upstream adicionales sin justificar que el contrato no puede satisfacerse mediante el mecanismo existente y el código propio de GeoCeDG.
>
> Si una modificación no prevista del kernel o de una ruta upstream resulta necesaria, detener esa parte y presentar el cambio mínimo, sus alternativas y sus pruebas de compatibilidad para decisión del autor.
>
> 8. Estrategia de verificación
>
> Mantener etapas verificables con commits exactos.
>
> N1/N2: STATIC, validación de contratos y auditoría.
>
> I0: pruebas focales transaccionales, interfaz Desktop real y verificación aplicable.
>
> I1: pruebas por familias, persistencia, identidad, Undo/Redo, cancelación, recursos, compatibilidad y localización; ejecutar las PHASE correspondientes e INTEGRATION según los contratos canónicos.
>
> Utilizar los productores oficiales para inventarios y pines.
>
> No inventar selecciones PHASE ni sustituir el verificador vigente por scripts ad hoc que pretendan otorgar aceptación.
>
> La evidencia experimental puede usar arneses propios, claramente identificados como caracterización.
>
> Registrar siempre:
>
> - Commit.
> - Árbol.
> - Entradas.
> - Entorno.
> - Resultados.
> - Hashes.
> - Garantías establecidas.
> - Limitaciones.
>
> Ejecutar primero pruebas focales, después verificación compuesta.
>
> No ejecutar "FINAL" sin una autorización específica.
>
> El fallo preexistente de "INFRA_UNIT" relativo al pin de "assets-manifest.yml" debe permanecer visible como deuda. No corregirlo fuera de alcance ni otorgar una dispensa implícita.
>
> 9. Auditoría continua
>
> Utilizar revisión independiente en dos momentos obligatorios:
>
> Antes de I0: revisión integral normativa y arquitectónica.
>
> Entre I0 e I1: revisión de la prueba vertical, aislamiento y transacción.
>
> Añadir una auditoría final al terminar I1.
>
> Comprobar especialmente:
>
> - Publicación accidental de estados provisionales.
> - Consumidores internos del DAG.
> - Rutas API y scripts.
> - Mutaciones externas y globales.
> - Identidades.
> - Persistencia.
> - Undo/Redo.
> - Tareas tardías.
> - Regresión de operaciones existentes.
> - Ausencia de ampliación silenciosa de garantías.
>
> Un PASS automatizado no sustituye la aprobación del autor.
>
> 10. Documentación y alcance de producto
>
> Mantener los contratos y guías sincronizados con las capacidades realmente implementadas.
>
> Preparar las actualizaciones de usuario EN/ES y la ayuda integrada para la fase posterior de consolidación 1.2.3.
>
> No cambiar todavía la versión del producto ni producir instaladores.
>
> No modificar el libro "geocedg_book".
>
> Conservar fuera de alcance:
>
> - A-DXF1b.
> - A3.
> - NURBS nativa.
> - DT-1 y DT-2.
> - G9B.
> - G9C.
> - G9U2.
> - Packaging y release 1.2.3.
> - Limpiezas de ramas/worktrees no autorizadas.
>
> G9B continúa:
>
> "DESIGNED — NOT AUTHORIZED"
>
> 11. Autonomía y condiciones de parada
>
> El coordinador debe utilizar su autonomía para evitar consultas intermedias innecesarias.
>
> Puede:
>
> - Crear ramas y worktrees.
> - Delegar tareas.
> - Diseñar internamente interfaces y clases coherentes con el contrato.
> - Implementar.
> - Ejecutar pruebas.
> - Corregir defectos focales.
> - Reconstruir inventarios.
> - Integrar localmente.
> - Preparar informes.
>
> No puede:
>
> - Adoptar nuevas decisiones científicas por cuenta propia.
> - Promover garantías no demostradas.
> - Sustituir una política autoral por otra más sencilla.
> - Cambiar la arquitectura tras una puerta fallida.
> - Aprobar sus propios resultados como "AUTHOR APPROVED".
> - Publicar en "main".
> - Crear releases o etiquetas.
> - Ejecutar "FINAL".
> - Iniciar G9B.
>
> Si N2 o I0 descubre un bloqueo sustantivo, terminar las tareas independientes que sean seguras, conservar la evidencia y entregar una decisión concreta con alternativas.
>
> 12. Entregables de cierre
>
> Entregar un informe único con:
>
> 1. Estado Git inicial y final.
> 2. Decisiones normativas consolidadas.
> 3. Auditoría integral del contrato y la ADR.
> 4. Texto contractual adoptado condicionalmente, con trazabilidad a esta autorización.
> 5. Enmiendas a R-c y otros contratos.
> 6. Diseño definitivo de A2-I.
> 7. Resultado de la prueba vertical.
> 8. Evidencia de aislamiento.
> 9. Evidencia de Undo/Redo y rollback.
> 10. Evidencia de efectos globales.
> 11. Resultados de Desktop real.
> 12. Implementación completa o bloqueo documentado.
> 13. Pruebas y verificaciones.
> 14. Auditoría independiente final.
> 15. Identidades exactas de candidatos.
> 16. Limitaciones y riesgos.
> 17. Guion de smoke autoral.
> 18. Actualizaciones documentales.
> 19. Condiciones pendientes de cierre de producto.
> 20. Confirmación de que no se ha publicado ni iniciado G9B.
>
> 13. Estados de salida
>
> Si N2 se supera:
>
> "DXF-BATCH — NORMATIVE ADOPTION UNDER EXPRESS CONDITIONAL AUTHOR AUTHORIZATION"
>
> Si I0 se supera:
>
> "DXF-BATCH-I0 — VERTICAL PILOT VERIFIED — IMPLEMENTATION CONTINUATION AUTHORIZED"
>
> Si I1 concluye satisfactoriamente:
>
> "DXF-BATCH — IMPLEMENTED AND VERIFIED CANDIDATE — PENDING AUTHOR SMOKE AND APPROVAL"
>
> Si existe un bloqueo:
>
> "DXF-BATCH — BLOCKED ON DEMONSTRATED TECHNICAL OR NORMATIVE CONDITION"
>
> No declarar "PASS — AUTHOR APPROVED" para la implementación.
>
> 14. Instrucción final
>
> Ejecutar secuencialmente N1 → N2 → I0 → I1.
>
> La transición entre etapas está autorizada de antemano únicamente cuando todas las condiciones objetivas de la etapa anterior se cumplen y quedan documentadas.
>
> No detenerse por cuestiones ordinarias que estén dentro del contrato aprobado.
>
> No continuar cuando una garantía fundamental no pueda demostrarse o sea necesario adoptar una nueva decisión autoral.
>
> El resultado esperado es un candidato completo de DXF-BATCH, verificado y listo para el smoke autoral, como paso previo a la consolidación de GeoCeDG 1.2.3.
