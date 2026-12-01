# PRE-G9B-MAINT-A-DXF-BATCH — registro de cierre

**DXF-BATCH — CLOSED: DOCUMENTARY CLOSEOUT COMPLETED UNDER THE AUTHOR'S AUTHORIZATION OF 2026-12-01**

**Revisión 3** (2026-12-01). Aplica la decisión del autor sobre los casos parciales y el cierre (anexo C):

- aplazamiento aprobado de BT-42, BT-46 y BT-51;
- aplazamiento de BT-27 y BT-41 aprobado bajo condición, verificada en §7.1;
- ratificación de BT-25 (opción A), BT-74 (con D-PKG-VERIFY obligatoria antes del cierre de packaging de
  1.2.3), la admisión de memoria (D-MEM y D-MEM-PHYS), las deudas menores, D-CHK (corrección obligatoria
  antes de promocionar a `main`) y el smoke SMK-1 a SMK-9;
- comprobación del mensaje de reproducción en inglés y en español (§8.1).

El autor autorizó «completar el cierre documental de DXF-BATCH si las condiciones anteriores se cumplen y
no aparece ningún hallazgo material». Las condiciones se cumplen (§11) y no ha aparecido ningún hallazgo
material; este registro completa el cierre documental.

`selfApproved=false`: el agente transcribe y verifica las condiciones que el autor fijó; no aprueba nada
por su cuenta. **Ningún caso parcialmente verificado se declara `PASS`.** Nada se publica.

| Campo | Valor |
|---|---|
| Carácter | Registro de cierre completado con la autorización del autor (anexo C), con las condiciones verificadas en §11. `selfApproved=false`. Transcribe las decisiones del autor y la evidencia |
| Instrucción | «GeoCeDG — DXF-BATCH: decisiones autorales y cierre condicionado», 2026-12-01 (texto literal en el anexo A; SHA-256 del texto `9c613aab157a17a5ddf28d79142a98e005873d41478ac14f5727170b2cd23db8`) |
| Decisiones finales | «GeoCeDG — Decisiones autorales finales DXF-BATCH», 2026-12-01 (texto literal en el anexo B; SHA-256 del texto `2addc381a6045322567510d56784610bda9927ea44a2ede60877c0ad7fef972e`) |
| Decisión de cierre | «GeoCeDG — Decisión autoral sobre los casos parciales y el cierre DXF-BATCH», 2026-12-01 (texto literal en el anexo C; SHA-256 del texto `6052d562a02732bb107f7cc0eb7701737870e2dd660c7aecf25cc744530492f1`) |
| Smoke del autor | `AUTHOR_SMOKE = PASS — AUTHOR REPORTED` (SMK-1 a SMK-9) sobre el candidato `cea0b1ec18209e05948957b5906a8691aab27871` (árbol `ce31610a…`), con su descendiente documental `16bae7223349ae757a77d06c2ff97ae3b5dabeb8` (árbol `71a7eb7d…`). El agente no ejecutó ni verificó el smoke |
| Candidato de código | **`05a091cde3c4afe3e8b9f68cb3b31d69d8df6a43`** (árbol `785790e1f5d8c0435ecb67f69c1f881e0f91a17d`): el único commit con verificación productiva del cierre (`STATIC`, `PHASE`, `INTEGRATION`, §10.1). Encima de `16bae722` hay dos descendientes correctivos (§8.1): `f4e5de8b`, el mensaje del rechazo por reproducción del Protocolo (decisión 2.1), y `05a091cd`, las precondiciones de una prueba de ventana real |
| Commits documentales descendientes | `ea8f740b843db10beec24292340bd778b7cd9c6a` (árbol `7b3d57412c21c3c31c2ba4b5a7a8cfad20244fd8`), primera versión de este registro; `191cdf8dabc4ab0de6c5de4a0a6ebfa178a7bbe1` (árbol `f6453d12d02dd818ff3972a7e77bcc70bdfb8cc1`), revisión 2; y el que contiene esta revisión 3, hijo de `191cdf8d` (§10.2). Ninguno toca `source/` ni `apps/`; sólo tienen `STATIC` documental, ninguna verificación productiva |
| Rama | `phase/pre-g9b-maint-a-dxf-batch`, worktree `GeoCeDG-wt-maint-a-dxf-batch`; nada publicado |
| Clase de verificación | `INTEGRATED_PHASE`: `STATIC` + `PHASE PRE-G9B-MAINT-A-DXF-BATCH` + `INTEGRATION`; `FINAL` no autorizado ni ejecutado |
| Evidencia | `artifacts/agent/dxf-batch-closeout-evidence/` de la copia principal (no versionada), 659 ficheros, `SHA256SUMS` `7d1f5390b20ef42357b8eff5ada86c60cb1a9c7d2856f723227d4c306218cf4a`: texto del autor, campaña de memoria, validaciones focales, diagnóstico de la prueba de ventana, pruebas focales, fuentes de las sondas y ejecuciones del verificador de los dos descendientes. Complementos de la revisión 2 (`dxf-batch-closeout-final-evidence/`) y de la revisión 3 (`dxf-batch-closeout-final-evidence-2/`), cada uno con su `SHA256SUMS` (§10.3) |

## 1. Decisión del autor y alcance

El autor confirma `AUTHOR SMOKE — PASS (SMK-1 a SMK-9)` sobre el candidato presentado y **autoriza
preparar el cierre** de DXF-BATCH. Puede aceptar o aplazar las deudas menores justificadas, con una
condición adicional: verificar la adecuación de la política de admisión de memoria (2.5). La
instrucción no autoriza publicación, cambio de versión, `FINAL` ni el inicio de G9B, y pide no
reabrir el diseño general.

Este registro ejecuta los puntos 2 a 4 de la instrucción:

| Punto | Dónde |
|---|---|
| 2.1 a 2.4 (decisiones sobre las nueve cuestiones del informe I1) | §3 |
| 2.5 (validación focal de la política de memoria) | §5 e [informe de la validación](pre_g9b_maint_a_dxf_batch_memory_admission_validation.md) |
| 2.6 (casos parciales y deudas) | §7 y §9 |
| 2.7 (BT-25 y BT-74) | §6 |
| 3 (hoja final de las nueve decisiones) | §3 |
| 4.1 (registrar el smoke sobre el candidato exacto) | cabecera, §2 |
| 4.2 (contrato, ADR 0046 y matriz) | §8 |
| 4.3 (deudas individuales) | §9 |
| 4.4 (informe final de DXF-BATCH) | [informe final](pre_g9b_maint_a_dxf_batch_final_report.md) §21 |
| 4.5 (verificaciones focales) | §10 |
| 4.6 (commit, árbol, limpieza y trazabilidad) | §2, §10 |
| 4.7 (registro formal de cierre) | §11 |

**Decisiones finales del autor** («GeoCeDG — Decisiones autorales finales DXF-BATCH», anexo B). Dónde se
aplican:

| Punto | Decisión | Dónde |
|---|---|---|
| 1 | BT-25: **opción A** aprobada; actualizar la interpretación normativa y la validación | §3.2, §6.1; contrato revisión 15 §9; matriz revisión 14 BT-25 |
| 2 | Memoria: modelo actual **aprobado provisionalmente**; márgenes no reducidos sin evidencia; falsos rechazos como limitación conocida; D-MEM-PHYS como deuda de caracterización | §3.9, §9 (D-MEM, D-MEM-PHYS); contrato revisión 15 §15.2 |
| 3 | BT-74: suficiencia **aceptada provisionalmente**, si la matriz demuestra la cobertura de todas las obligaciones y no quedan comportamientos críticos sin prueba | §3.4, §6.2; matriz revisión 14 §5 |
| 4 | Casos parciales: aceptar o aplazar deudas menores justificadas; BT-27, 41, 42, 46 y 51 presentados con obligación literal, evidencia y riesgo antes de aprobar su aplazamiento, sin reclasificarlos | §7, §7.1, §9 (D-BT27 a D-BT51) |
| 5 | Reproducción, estimación y excepciones medidas: se mantienen; propuestas 3 y 5 relacionadas con sus obligaciones y limitaciones exactas antes de aceptarlas | §3.1, §3.7, §3.8, §3.10; §3.3 y §3.5 |
| 6 | Registrar el smoke, completar la reconciliación normativa y preparar el cierre sobre `05a091cd` y `ea8f740b` con SHA completos y árboles verificados; D-CHK como defecto antes de la promoción | cabecera, §2, §8.2, §10.2, §9 (D-CHK), §11 |

**Decisión del autor sobre los casos parciales y el cierre** (anexo C). Dónde se aplica:

| Punto | Decisión | Dónde |
|---|---|---|
| Casos | aplazamiento aprobado de BT-42, BT-46 y BT-51; aplazamiento de BT-27 y BT-41 condicionado a que la cobertura pendiente no comprometa ninguna garantía esencial; aceptar un residual no permite declarar `PASS` | §7, §7.1 (revisión de la condición), §9 (D-BT27 a D-BT51) |
| Registro por caso | obligación y evidencia, cobertura pendiente, riesgo residual y su justificación, deuda y fase, condiciones de reapertura | §7.1 |
| Ratificación 1 | BT-25, opción A | §3.2, §6.1 |
| Ratificación 2 | BT-74: evidencia W y O1-B aceptada para el cierre técnico; D-PKG-VERIFY obligatoria antes del cierre de packaging de 1.2.3 | §3.4, §6.2, §9 |
| Ratificación 3 | admisión de memoria aprobada provisionalmente, con D-MEM y D-MEM-PHYS | §3.9, §5, §9 |
| Ratificación 4 | deudas menores aceptadas o aplazadas según su clasificación | §9 |
| Ratificación 5 | D-CHK: corrección obligatoria antes de promocionar a `main` | §9 |
| Ratificación 6 | smoke SMK-1 a SMK-9 satisfactorio | cabecera, §2 |
| Mensaje | comprobar el mensaje de reproducción en inglés y en español | §8.1 |
| Cierre | completar el cierre documental si se cumplen las condiciones y no aparece ningún hallazgo material; identificar el candidato de código y los commits documentales sin atribuirles verificaciones productivas que no les correspondan; entregar el inventario definitivo de deudas | §10, §11 |

## 2. Identidades

| Identidad | Valor |
|---|---|
| Base de la rama (adoptada en N2) | `8087c35a25551065c783a52144f9587687537481` |
| Candidato del smoke | `cea0b1ec18209e05948957b5906a8691aab27871` (árbol `ce31610a…`; código `fc37bfda`) |
| Descendiente documental de I1 | `16bae7223349ae757a77d06c2ff97ae3b5dabeb8` (árbol `71a7eb7d…`) |
| Primer descendiente correctivo | `f4e5de8b11d3b0698ca5c33676e221ebb860258c` (árbol `53e2ae0f026d89e7375a1650f04767adb1299c0e`), hijo de `16bae722` |
| Candidato de cierre | `05a091cde3c4afe3e8b9f68cb3b31d69d8df6a43` (árbol `785790e1f5d8c0435ecb67f69c1f881e0f91a17d`), hijo de `f4e5de8b` |
| Commit documental del cierre | `ea8f740b843db10beec24292340bd778b7cd9c6a` (árbol `7b3d57412c21c3c31c2ba4b5a7a8cfad20244fd8`), hijo de `05a091cd`; `STATIC` `verification-b0d8027bcfed443bb66189049f355c6f` aceptada |
| Revisión 2 del registro | `191cdf8dabc4ab0de6c5de4a0a6ebfa178a7bbe1` (árbol `f6453d12d02dd818ff3972a7e77bcc70bdfb8cc1`), hijo de `ea8f740b`; sólo documentación; `STATIC` `verification-e23deba559b94194b0021f1741e984b6` aceptada |
| Revisión 3 del registro (cierre) | el commit que contiene esta revisión, hijo de `191cdf8d`; sólo documentación |

Identidades comprobadas con `git rev-parse` antes de esta revisión: `05a091cd^{commit}` = `05a091cde3c4afe3e8b9f68cb3b31d69d8df6a43`, `05a091cd^{tree}` = `785790e1f5d8c0435ecb67f69c1f881e0f91a17d`; `ea8f740b^{commit}` = `ea8f740b843db10beec24292340bd778b7cd9c6a`, `ea8f740b^{tree}` = `7b3d57412c21c3c31c2ba4b5a7a8cfad20244fd8`. `ea8f740b` desciende de `05a091cd` y no cambia ningún fichero de `source/` ni de `apps/`.

`AUTHOR_SMOKE = PASS — AUTHOR REPORTED` queda registrado sobre el candidato exacto `cea0b1ec`; el
producto sólo cambia en `f4e5de8b`, con el texto del rechazo por reproducción; `05a091cd` sólo corrige una prueba (§8.1). La cadena completa, la
verificación y la limpieza del worktree están en §10.

## 3. Hoja final de las nueve decisiones del informe I1 (decisión autoral §3)

Fuente: [informe del candidato I1](pre_g9b_maint_a_dxf_batch_i1_candidate_report.md) §14, revisado
completo. Para cada decisión:

- la redacción exacta del informe;
- la autoridad contractual;
- la decisión del autor de 2026-12-01 que le corresponde, si la hay;
- el estado.

Estados:

- **APROBADA** o **ACEPTADA**: el autor la decidió en la instrucción de 2026-12-01.
- **PROPUESTA DEL AGENTE**: el autor no la decidió expresamente; se presenta para su aprobación en el
  registro de cierre y no se trata como decisión suya.
- **PENDIENTE**: requiere una elección del autor antes del cierre.

### 3.1 Decisión 1 — N3, reproducción del Protocolo (§5.3)

> **N3 — reproducción del Protocolo (§5.3).** El contrato dice que la reproducción se suspende desde la aceptación y se reanuda en todo estado terminal; el reproductor heredado no se puede pausar desde fuera. I1 rechaza el lote antes de la estimación mientras una reproducción está en marcha; durante el lote los diálogos modales impiden iniciarla. ¿Se acepta el rechazo como cumplimiento o se pide la suspensión (que exigiría una ruta no prevista)?

- **Autoridad:** contrato §5.3 (estado `AWAITING_ACCEPTANCE` y suspensión desde la aceptación), §5.1 paso 1b,
  §12.5 paso 1, §12.11 (tabla de rutas).
- **Decisión del autor (2.1):** «APRUEBO rechazar la importación automática si está activa la reproducción del
  Protocolo», con tres condiciones:
  - rechazo preventivo antes de modificar el documento;
  - un mensaje que indique que hay que detener la reproducción para volver a intentarlo;
  - actualizar la especificación.
- **Estado: APROBADA POR EL AUTOR.**
- **Cumplimiento de las condiciones:**
  - El rechazo es preventivo: la prueba `I1` lo comprueba antes de la estimación, con el estado completo sin
    cambios.
  - El mensaje no existía en el candidato `cea0b1ec`, que sólo decía «Import refused
    (BATCH_DOCUMENT_CHANGED)». Se añade en el descendiente correctivo (§8): «The Construction Protocol is
    being played back: stop the playback and import the file again.» / «Se está reproduciendo el Protocolo
    de construcción: detenga la reproducción y vuelva a importar el archivo.».
  - La causa sigue siendo `BATCH_DOCUMENT_CHANGED`, de la lista de causas del contrato §11.2, para no añadir
    una causa nueva.
  - Contrato revisión 14: §5.1, §5.3, §12.5 y §12.11.

### 3.2 Decisión 2 — BT-25

> **BT-25 — archivo sin referencias admitidas.** Desde el menú el flujo existente muestra el informe del lector y no llega a la elección de modo, de modo que `REFUSED NO_ADMITTED_REFERENCES` sólo se alcanza llamando al controlador (probado). Se propone aceptar el informe del lector como equivalente del rechazo.

- **Autoridad:** matriz BT-25; contrato §11.2 (`NO_ADMITTED_REFERENCES`), §6.1.
- **Decisión del autor (2.7):** pide reproducir la obligación, explicar qué falta y qué elección requiere, sin
  aprobación implícita.
- **Decisión final del autor (punto 1):** «APRUEBO LA OPCIÓN A» (anexo B).
- **Estado: APROBADA POR EL AUTOR (opción A).** Normativa y validación actualizadas (§6.1): contrato
  revisión 15 §9 y matriz revisión 14 BT-25.

### 3.3 Decisión 3 — §12.11 y BT-62, «coalesced»

> **§12.11 y BT-62 — «coalesced».** `markProvisional` emite una notificación de estilo por objeto; el contrato dice «coalesced». El revisor de I0 cerró S1 sin cambio; texto y código siguen sin coincidir literalmente.

- **Autoridad:** contrato §12.11 y matriz BT-62.
- **Decisión final del autor (punto 5):** las propuestas 3 y 5 «deben quedar relacionadas explícitamente con
  sus obligaciones y limitaciones exactas antes de registrarlas como aceptadas».

**Obligaciones exactas.**

- **Contrato §12.11**, *Visual distinction*:

  > During the slices the provisional curves carry a provisional appearance (for example a distinct line
  > style or opacity), set at creation with view notifications coalesced, or a render-side marker through
  > an existing GeoCeDG-owned rendering hook (a change to upstream drawing code is a stop condition, §19).
  > Before the batch command is stored (§12.5 step 3 a) every provisional object receives its definitive
  > appearance, and the confirmed serialization equals that of an ordinary creation of the same
  > construction (BT-62).

- **Matriz BT-62**:

  > durante las porciones los objetos provisionales se distinguen (estilo u opacidad fijados al crearlos
  > con notificaciones agrupadas, o marca sólo de dibujo mediante un enganche existente de GeoCeDG); antes
  > de almacenar el comando del lote cada uno recibe su apariencia definitiva sin notificación por objeto
  > (duración de la sección crítica medida, BT-59): la serialización confirmada, la de Redo y la reabierta
  > son iguales a las de una creación ordinaria de la misma construcción (estilo provisional ausente del XML
  > confirmado y de toda exportación).

**Limitación exacta.**

- Lo que no coincide es la expresión «with view notifications coalesced» / «con notificaciones agrupadas».
- `GeoCeDGDxfBatchTransaction.markProvisional` fija tipo de línea discontinua y opacidad atenuada al crear
  cada objeto y emite **una** notificación de estilo por objeto (`updateVisualStyle(GProperty.LINE_STYLE)`),
  para que las vistas de sólo presentación redibujen el trazo, en lugar de una notificación agrupada.
- Las notificaciones ocurren dentro de la porción que crea los objetos. Su coste está incluido en las
  porciones medidas en ventana real, de 104 a 166 ms como máximo (informe I1 §8), y por tanto dentro del
  criterio de presupuesto más una entidad.

**Lo que sí se cumple.**

- La apariencia definitiva se restaura **sin** notificación por objeto antes del registro
  (`removeProvisionalAppearance`).
- La serialización confirmada, la de Rehacer y la reabierta son iguales a la de la creación ordinaria en
  todo el elemento de construcción, sin ningún tipo de línea provisional (validación focal BT-62, §4).

**Efecto de la limitación.**

- Las vistas de sólo presentación reciben una notificación de estilo por objeto provisional durante la
  confirmación.
- No afecta al documento, a su serialización ni a ninguna ruta aislada.

**Estado.** Relación cumplida, como pide el punto 5. Se registra como **limitación aceptada** (D-COAL, §9),
como deuda menor aceptada según su clasificación (anexo C, ratificación 4). El texto del contrato no se cambia.

### 3.4 Decisión 4 — BT-74

> **BT-74 — evidencia «sonda».** Los tamaños 640 / 3 200 / 13 400 y el lanzador empaquetado constan en el registro O1-B; la prueba W registrada cubre un tamaño con el lanzador de desarrollo.

- **Autoridad:** matriz BT-74 (nivel «W, sonda»); contrato §12.4 (O1-B).
- **Decisión del autor (2.7):** completar la comprobación focal si sólo falta evidencia de una garantía ya
  aprobada.
- **Decisión final del autor (punto 3):** «Acepto provisionalmente la suficiencia de la evidencia combinada
  de ventana real y O1-B, siempre que la matriz demuestre la cobertura de todas las obligaciones de BT-74 y
  no queden comportamientos críticos sin prueba».
- **Estado: ACEPTADA PROVISIONALMENTE POR EL AUTOR, con su condición** (§6.2). La matriz revisión 14 §5 da
  la cobertura obligación por obligación.
  - **Comportamientos críticos con prueba registrada:** capacidad de respuesta, Cancelar, falta de memoria,
    protocolo y procesos.
  - **Único elemento sin prueba registrada:** el lanzador empaquetado, cubierto por la sonda O1-B sobre
    código idéntico, con el seguimiento D-PKG-VERIFY.

### 3.5 Decisión 5 — valores por defecto de la construcción (§3.5 del informe I1)

> **Valores por defecto de la construcción (§3.5).** La restauración los devuelve; un lote completado conserva el efecto heredado como cualquier creación. La corrección general (en `GeoElement`) sería un cambio aguas arriba fuera del alcance.

- **Autoridad:** contrato §12.8, §12.11 (BT-62) y §12.12; matriz §0 y BT-62; prompt de la tarea.
- **Decisión final del autor (punto 5):** relacionar con las obligaciones y limitaciones exactas antes de
  registrarla como aceptada.

**Obligaciones exactas.**

- **Contrato §12.8:** un Cancelar o un fallo antes del punto de linealización restaura el estado completo
  previo. La matriz §0 incluye en ese oráculo el «inventario y hashes de las entradas del archivo nativo»,
  y por tanto `geogebra_defaults2d.xml` y `geogebra_defaults3d.xml`.
- **Contrato §12.11 y matriz BT-62:** «the confirmed serialization equals that of an ordinary creation of
  the same construction».
- **Prompt de la tarea, ámbito prohibido:** «the kernel», «`Construction`» y las clases heredadas pueden
  llamarse, nunca modificarse.

**Limitación exacta.**

- La creación de cualquier construcción copia el estilo de un objeto por defecto. El *getter* perezoso
  heredado del paso de animación materializa entonces el paso de ese objeto por defecto: `step="1"` pasa a
  `"0.1"` en `geogebra_defaults2d.xml`.
- Un lote **completado** conserva ese efecto, exactamente como la creación ordinaria. Validación focal
  sobre el código del candidato (BT-62/P5, ejecución `focal-p5-05a091cd`): tras el lote,
  `geogebra_defaults2d.xml` es igual al de la conversión ordinaria de las mismas referencias y distinto
  del de un documento sin creaciones; `geogebra_defaults3d.xml` no cambia.
- Corregirlo para toda creación sería un cambio en `GeoElement` (heredado, prohibido).

**Lo que sí se cumple.**

- **Cancelar y rollback:** la restauración devuelve los objetos de paso capturados en `E_begin`. Así lo
  comprueba el oráculo con las entradas del archivo en todas las pruebas de cancelación, rechazo y
  rollback (I1), y la validación focal de BT-36 (§4).
- **Lote completado:** la serialización confirmada iguala a la ordinaria también en esta entrada.

**Estado.** Relación cumplida, como pide el punto 5. Se registra como **limitación aceptada** (D-DEF, §9),
como deuda menor aceptada según su clasificación (anexo C, ratificación 4).

### 3.6 Decisión 6 — oferta «solo referencias» (§15.2)

> **Oferta «solo referencias» (§15.2).** Implementada como botón del resultado de un rechazo por memoria que ejecuta la importación de solo referencias del mismo archivo; un rechazo por presupuesto o por cadena ofrece dividir el archivo (la importación de solo referencias se rechazaría igual).

- **Autoridad:** contrato §15.2 («refused as a whole, with the counts and the offer “references only” or a
  split of the file»).
- **Decisión del autor:** 2.5, criterio 6: «El rechazo ofrece el diagnóstico apropiado y la alternativa de
  importar solo referencias cuando corresponda».
- **Estado:** coincide con el criterio 6 de la decisión 2.5. La campaña de memoria (§5) lo comprueba en
  ventana real. Se somete a la aprobación del cierre junto con la política de memoria.

### 3.7 Decisión 7 — nueva aceptación contra el límite superior aceptado (§3.4)

> **Nueva aceptación contra el límite superior aceptado (§3.4).** Lectura literal de DB-32 («el límite superior previamente aceptado») en lugar de la comparación de I0 con la parte de confirmación, con una proyección que sigue la forma del modelo escalada por el ritmo medido. Las cinco primeras porciones de la confirmación (unos 0,5 s; las dos primeras son de calentamiento y las tres siguientes miden el ritmo) no se comparan: §5.3 y BT-55 dicen «siempre». ¿Se acepta esa ventana inicial?

- **Autoridad:** contrato §5.3 (DB-32), §12.9; matriz BT-55 y BT-66.
- **Decisión del autor (2.2):** «ACEPTO que la nueva comprobación de duración comience después del breve
  intervalo inicial», con cuatro condiciones.
- **Estado: ACEPTADA POR EL AUTOR.**
- **Cumplimiento de las condiciones:**
  1. *Estimación antes de modificar el documento:* el estado `AWAITING_ACCEPTANCE` precede a cualquier
     mutación (BT-55, `I0` rechazo en la aceptación, con el estado completo sin cambios).
  2. *Total proyectado:* la comprobación compara la duración total proyectada desde la aceptación (tiempo
     transcurrido, confirmación restante y lo que queda tras la confirmación) con el límite superior
     aceptado (informe I1 §3.4).
  3. *El intervalo no oculta excesos sistemáticamente:*
     - El intervalo sólo retrasa la primera comparación cinco porciones (unos 0,5 s de los 100 ms de
       objetivo por porción).
     - Desde la sexta porción, cada porción compara el total proyectado, que **incluye** el tiempo ya
       transcurrido de ese intervalo. Un exceso que persista se detecta en la primera porción comparada.
     - Un lote de cinco porciones o menos no tiene ninguna comparación durante la confirmación. Su exceso
       posible está acotado por su propia duración, unos 0,5 s.
     - Con la confirmación ralentizada a propósito, la nueva aceptación sí se pide (W, escenario 1; D, con
       150 ms por entidad).
  4. *Carácter empírico e incertidumbre:* se registran en el contrato revisión 14 (§12.9) y aquí:
     - la duración de la ventana es empírica (dos porciones de calentamiento y tres de medida del ritmo);
     - la proyección medida fue 0,85–1,23 veces el final real desde un quinto de la confirmación;
     - entre la quinta y la séptima porción llega a 1,35–1,50 veces, en la dirección conservadora: puede
       preguntar de más, nunca de menos.

### 3.8 Decisión 8 — sucesos sin Cancel por encima del objetivo (§8)

> **Sucesos sin Cancel por encima del objetivo (§8).** La creación del anfitrión (313–418 ms, fija) y `E_begin` (hasta 316 ms con 20 000 objetos previos, crece con el documento previo, no con el lote) superan el objetivo de 100 ms de una porción; §12.9 pide informarlos.

- **Autoridad:** contrato §12.9 (lista cerrada de sucesos acotados sin Cancel; informar al autor de los que
  superen el objetivo).
- **Decisión del autor (2.3):** «ACEPTO como excepciones medidas los costes actualmente observados», que no
  son cotas universales; se mantienen las pruebas de capacidad de respuesta, se registra cualquier
  crecimiento significativo no explicado y no se toca el código heredado.
- **Estado: ACEPTADA POR EL AUTOR.**
- **Registro:** las cifras y su dependencia se anotan en el contrato revisión 14 (§12.9) y en la deuda
  D-RESP (§9). Las pruebas de capacidad de respuesta siguen en la selección de la fase
  (`I0.theBoundedEventsDoNotGrowWithTheBatch`, `W`, `RW`, `S6W`).

### 3.9 Decisión 9 — admisión de memoria conservadora (§9.3)

> **Admisión de memoria conservadora (§9.3).** Se mantiene el modelo de S0-R3, seguro en todos los casos medidos en ventana real pero entre 2 y 12 veces por encima de lo que bastó; con un montón pequeño rechazaría lotes que terminarían, lo que se aparta de «sólo cuando la predicción dice que no puede completarse» (DB-12). Un modelo ajustado exige la recalibración descrita en §9.3. ¿Se acepta el margen conservador para esta versión?

- **Autoridad:** contrato §15.2 (DB-12), §12.4; prompt de la tarea (`RESERVED`).
- **Decisión del autor (2.5):** «ESTA DECISIÓN QUEDA CONDICIONADA A UNA VALIDACIÓN FOCAL ADICIONAL», con
  seis criterios.
- **Validación focal:** cumplida en el dominio ensayado (§5).
- **Decisión final del autor (punto 2):** «APRUEBO PROVISIONALMENTE EL MODELO ACTUAL».
  - No se reducen sus márgenes sin evidencia experimental suficiente de seguridad.
  - Los falsos rechazos se registran como **limitación conocida** (D-MEM).
  - D-MEM-PHYS se registra como **deuda de caracterización** de la memoria física conjunta de las dos JVM.
  - No se afirma seguridad universal ni ausencia de restricciones de recursos.
- **Estado: APROBADA PROVISIONALMENTE POR EL AUTOR.** Contrato revisión 15 §15.2.

### 3.10 Decisión 2.4 del autor (estimación temporal)

No corresponde a una de las nueve decisiones, pero cierra los casos BT-35 (parte de duración) y BT-66.

- **Decisión del autor:** «APRUEBO conservar el modelo de duración calibrado y sus intervalos de
  incertidumbre».
- **Estado: APROBADA POR EL AUTOR**, informativa y válida dentro del dominio experimental documentado
  (informe I1 §9.1 y §9.2).

## 4. Validaciones focales del cierre

### 4.1 Cómo se hicieron

La sonda `I1CloseoutFocalProbeTest` vive fuera del árbol (espacio temporal de la sesión) y se conserva con
la evidencia. Corre en la JVM de pruebas Desktop con el arnés de las pruebas D del lote: aplicación
GeoCeDG real sin ventana, el oráculo `GeoCeDGDxfBatchI0Test.State` (matriz §0) y sus costuras de fallo.

- **Código medido:** el del candidato exacto `cea0b1ec` sin cambios (ejecuciones `focal-2` a `focal-5`).
- **Repetición:** se repite sobre el descendiente correctivo (§8), cuyo cambio de producto sólo añade el
  texto del rechazo por reproducción.
- **Correcciones de la propia sonda:** dos ejecuciones fallaron sólo por la sonda y se corrigieron.
  - BT-36: los comandos de guion no devuelven objeto.
  - BT-62: el identificador del documento de la cabecera y la numeración de los identificadores opacos.

### 4.2 Resultados

| Caso | Comprobación | Resultado |
|---|---|---|
| BT-16 | lote `SMALL` (7 entidades: conversiones, una aproximación, un ajuste fallido y una no aproximable) sobre un documento con un punto; guardar, reabrir en otra aplicación; Deshacer, guardar, reabrir; Rehacer, guardar, reabrir | tras el lote, 5/5 curvas definidas con el mismo digest de definición, mismos ids de referencia, misma construcción y 0 huérfanos; tras Deshacer, construcción previa, 0 referencias y 0 huérfanos; tras Rehacer, la construcción del lote y 0 huérfanos |
| BT-19 | la fuente de acuñación (`SecureRandom`) del documento vivo se sustituye por otra que ofrece primero el id de una referencia viva y luego el de una referencia retenida para Rehacer | ambos candidatos se ofrecieron (2 servidos) y se descartaron; el lote se completó con un id nuevo, distinto de todos los vivos y retenidos |
| BT-36 | documento con celdas `A1` y `B1 = A1 + 1`, puntos en las capas 3 y 7, objeto oculto en la vista, condición de visibilidad, deslizador, texto, lista, guion global, unidades mm y un punto 3D | Cancelar durante la confirmación → `CANCELLED` y estado completo previo (diferencias `[]`, incluidas las cuatro entradas del archivo nativo: `geogebra.xml`, valores por defecto 2D y 3D y `geogebra_javascript.js`), sin residuos del proceso. El Deshacer del lote deja exactamente las mismas entradas que el Deshacer de una acción ordinaria del mismo documento; Rehacer y un segundo Deshacer dan lo mismo |
| BT-48 | todos los enganches de preparación, creación, entre porciones, escritura del archivo de recuperación y registro comprueban el hilo | 17 llamadas, todas en el hilo de eventos; lote `COMPLETED` |
| BT-49 (a) | durante la preparación se añade al documento vivo un objeto por el núcleo (fuera de toda ruta guardada) | `REFUSED` `BATCH_DOCUMENT_CHANGED` («freshness») antes de mutar; el objeto del usuario intacto (XML igual) y ningún objeto del lote |
| BT-49 (b) | durante la preparación se añade una referencia al almacén por su API | `REFUSED` `BATCH_DOCUMENT_CHANGED` antes de mutar; el cambio del usuario se conserva y no hay ningún objeto del lote |
| BT-49 (c), BT-32 | animación de un deslizador en marcha antes de aceptar; lote completado y lote cancelado | sin rechazo; en todas las porciones de la confirmación la animación está detenida; en el estado terminal vuelve a estar en marcha, al completar y al cancelar |
| BT-52 | tras un lote completado se envía un suceso con el token anterior y otro con el token del lote; luego, durante un segundo lote, otro suceso del primero | los tres se descartan («stale event discarded 8/9», «stale event discarded 9/9»; el tercero no se ejecuta); la construcción no cambia y el segundo lote se completa |
| BT-60 | durante `CONFIRMING`, desde su propio suceso, se invocan por su entrada real (`GeoCeDGActionRegistry.invoke`) las 19 acciones de exportación (imagen, DXF, PSTricks, PGF, Asymptote, áreas de exportación y hoja ISO A), impresión (vista previa), guardado (Guardar, Guardar como), copia de estilo, cierre e importación DXF y gestor de referencias | las 19 rechazadas con un motivo visible (un diálogo cada una), ninguna ventana nueva, ningún archivo; después Cancelar → `CANCELLED` |
| BT-62 | lote `P6, EW12, P6` sin aproximación; la misma lista por la ruta ordinaria (importación de solo referencias y conversión de cada referencia) | la parte de construcción del XML confirmado (elementos, estilos, etiquetas y definiciones) es **igual** a la ordinaria; ningún tipo de línea provisional. Confirmado, tras Deshacer y Rehacer, y reabierto: iguales. La sección de identidades espaciales tiene las mismas entradas en otro orden porque `SpatialRecordXmlCodec` las escribe ordenadas por un identificador aleatorio, lo que también ocurre entre dos creaciones ordinarias |
| BT-68 | falta de memoria inyectada dentro del monitor antes del registro y antes del empalme; y en la carga de restauración tras un Cancelar aceptado | antes del registro y antes del empalme: `ROLLED_BACK` `BATCH_RESOURCE_EXHAUSTED` con el estado completo previo (diferencias `[]`) y sin residuos. En la restauración: `ROLLED_BACK` `BATCH_RESTORATION_FAILED`, el documento aislado por el último recurso, nunca `CANCELLED` |

Las once comprobaciones pasan. Ninguna cambió el código del candidato.

## 5. Validación de la política de admisión de memoria (decisión 2.5)

Informe completo: [validación focal de la admisión de memoria](pre_g9b_maint_a_dxf_batch_memory_admission_validation.md).

**Campaña.** 70 ejecuciones del producto en ventana real, una JVM nueva por ejecución, sobre el
candidato exacto `cea0b1ec`:

- documentos receptores vacíos y de 5 000 a 20 000 objetos de tres familias (puntos y circunferencias,
  objetos variados, documento con un lote previo);
- lotes de 2 000 a 32 000 objetos, con conversiones exactas y con aproximaciones;
- el montón del producto (8 152 MiB) y montones limitados de 96 a 784 MiB;
- lote, Deshacer, Rehacer y Cancelar con su restauración;
- el proceso principal y la JVM verificadora, con su memoria física.

Se registran el pico previsto (`M̂`), la memoria disponible tal como la lee la admisión, la misma lectura
tras una recolección completa y lo realmente medido.

| Clase (lectura tras recolección, la menos conservadora) | Ejecuciones |
|---|---|
| admitidas y completas | 36, entre ellas las 16 del umbral exacto de los 8 escenarios grandes (lote, Deshacer, Rehacer y Cancelar) |
| **admitidas que fallan** | **0** |
| rechazos necesarios (el caso no podía terminar) | 16, entre ellos 4 caídas de la JVM y 8 bloqueos que la admisión evita |
| rechazos reales con la admisión activada | 3, antes de mutar, con diagnóstico y oferta de solo referencias |
| falsos rechazos (con la lectura del producto) | 36, todos con montones limitados de 160 a 784 MiB; ninguno con el montón por defecto |

**Los seis criterios:** se cumplen en el dominio ensayado (§5 del informe).

- **Criterio 3:** se cumple por calibración, no por desglose de cada asignación.
- **Conservadurismo:** el menor montón admitido es de 1,2 a 3,5 veces el menor con el que todo completa,
  más la basura no recogida de la lectura bruta. Las causas son cinco: el recuento superior de las
  aproximaciones, el factor de recarga, el documento receptor contado dos veces, el candidato preparado
  en el paso 5 y la basura.
- **Falsos rechazos:** sólo con montones de unos 800 MiB o menos.
- **Memoria física:** la admisión cubre el montón Java del proceso vivo; el verificador necesita menos y
  respondió `VALID` siempre. No se comprueba la memoria física cuando coexisten las dos JVM (D-MEM-PHYS).

**Recomendación** (decisión del autor): conservar provisionalmente el modelo vigente, como prevé la
decisión 2.5; no sustituirlo por uno menos conservador sin demostración. Deudas D-MEM (dos líneas de
mejora no aplicadas) y D-MEM-PHYS (§9). Ninguna garantía universal.

**Decisión final del autor (punto 2): APRUEBO PROVISIONALMENTE EL MODELO ACTUAL.**

- No se reducen sus márgenes sin evidencia experimental suficiente de seguridad.
- Los falsos rechazos quedan como limitación conocida (D-MEM).
- D-MEM-PHYS queda como deuda de caracterización de la memoria física conjunta de las dos JVM.
- No se afirma seguridad universal ni ausencia de restricciones de recursos.

## 6. BT-25 y BT-74 (decisión autoral 2.7)

### 6.1 BT-25 — clasificación de entrada

Obligación literal (matriz, revisión 12, §1):

> | BT-25 | clasificación de entrada | paper space, `BLOCKS`/`INSERT`, predicados rechazados, otros tipos; archivo sin registros admitidos en modo con construcciones | `NOT_IMPORTED` con causa; sin registros: `REFUSED` `NO_ADMITTED_REFERENCES` | U, D | S0 §5 | informe |

| Parte | Evidencia | Estado |
|---|---|---|
| `NOT_IMPORTED` con causa: espacio papel, `BLOCKS`/`INSERT`, predicados rechazados, otros tipos | el lector es el de DXF0, sin cambios en el lote; `PreG9BMaintADxf0ReaderTest` (`dx2RejectionsFollowThePredicateOrderAndTheRestIsImported`, `dx3ExcludedVariantsAreNotImported`), en la selección `dxf0` de la fase (100 identidades) | cubierta (U) |
| Sin registros admitidos, llamada directa al controlador | `GeoCeDGDxfBatchI1Test.aFileWithoutAdmittedReferencesStartsNoBatch`: `REFUSED` `NO_ADMITTED_REFERENCES`, ninguna estimación, estado completo sin cambios | cubierta (D) |
| Sin registros admitidos, flujo de importación del menú | la misma prueba por `GeoCeDGDxfReferenceImport.importFile`: se muestra el informe del lector (una vez), nunca se pregunta el modo y no se crea ningún lote; estado completo sin cambios | cubierta (D), con otra forma: el usuario ve el informe del lector, no el rechazo `NO_ADMITTED_REFERENCES` |

Qué falta: nada de evidencia. La garantía aprobada —no mutar el documento y explicar por qué no hay nada
que importar— se cumple por las dos rutas. Lo que no coincide literalmente es la forma: el oráculo dice
«`REFUSED` `NO_ADMITTED_REFERENCES`» y la ruta del menú no llega a iniciar un lote.

Elección que requiere el autor (decisión sustantiva, presentada aparte, sin aprobación implícita):

- **A (propuesta).** Aceptar el informe del lector como equivalente del rechazo en la ruta del menú: el
  modo con construcciones no se ofrece cuando no hay nada que importar. Sin cambio de código; la matriz
  anota la equivalencia.
- **B.** Exigir que el diálogo de modo se muestre también sin registros y que el lote termine en
  `REFUSED NO_ADMITTED_REFERENCES`. Cambio de código del flujo de importación, con su prueba y su
  verificación.

**Decisión final del autor (punto 1): «APRUEBO LA OPCIÓN A».**

> Cuando el lector DXF no encuentra referencias admisibles, su informe constituye la salida correcta. No
> debe iniciarse artificialmente una transacción DXF-BATCH.

Aplicación:

- **Interpretación normativa:** contrato revisión 15, §9. Por el flujo de importación, el informe del
  lector es el resultado y no se inicia ninguna transacción. El rechazo `NO_ADMITTED_REFERENCES` queda como
  defensa del controlador para cualquier otro inicio. El comportamiento del lector no cambia.
- **Validación:** matriz revisión 14, oráculo de BT-25. La prueba registrada
  `GeoCeDGDxfBatchI1Test.aFileWithoutAdmittedReferencesStartsNoBatch`, en la selección `PHASE` aceptada
  sobre `05a091cd`, compara el estado completo antes y después por las dos rutas (diferencias `[]`). Así
  demuestra las tres condiciones del autor:
  - **no se modifica el documento:** XML del documento y de la construcción, y entradas del archivo nativo;
  - **no se incorporan referencias:** instantánea y tamaño del almacén;
  - **no se genera Undo:** identidad de los comandos del historial, cursor y estado guardado.
- Sin cambio de código.
- **Estado de BT-25: cubierto** (D y U).

### 6.2 BT-74 — respuesta y recursos de la verificación separada

Obligación literal (matriz, revisión 12, §2):

> | BT-74 | respuesta y recursos de la verificación separada: documentos de unos 640, 3 200 y 13 400 objetos; lanzamiento de desarrollo y lanzador empaquetado | el hilo de eventos responde durante la verificación (latencia máxima medida en ventana real); tiempos de arranque, validación y total, pico de montón y conjunto de trabajo del verificador, montón del proceso vivo y coste de Cancel medidos e informados; sin límite de tiempo | W, sonda | `GeoCeDGDxfBatchO1WindowTest`; registro O1-B |

Es una obligación de **medida e informe** de una garantía ya aprobada (decisión O1-B), y su nivel declarado
es «W, sonda».

| Requisito | Evidencia |
|---|---|
| Latencia del hilo de eventos en ventana real | `GeoCeDGDxfBatchO1WindowTest` (registrada, nivel W, en la selección PHASE): máximo 69 ms con Cancelar durante la verificación y 108 ms hasta el final de un lote (registro O1-B §5.3) |
| Tiempos, pico de montón, conjunto de trabajo, montón vivo, Cancelar, con 640 / 3 200 / 13 400 objetos | sonda O1-B en desarrollo y con el lanzador empaquetado de una app-image local (registro O1-B §5.1, §5.2) |
| Vigencia para el candidato | `git log adb9c8ae..cea0b1ec -- GeoCeDGRecoveryVerifier.java GeoCeDGRecoverySnapshot.java` vacío: el verificador y el archivo de recuperación no cambiaron desde el candidato medido en O1-B |
| Medidas añadidas en el cierre | la campaña de memoria (§5) registra el verificador en desarrollo con documentos de 0 a 20 000 objetos: resultado, suma de picos de montón y conjunto de trabajo, con el montón por defecto y con montones limitados |

Qué falta: nada respecto del nivel «W, sonda» de la matriz. El estado `A` del informe I1 preguntaba si la
evidencia de sonda del registro O1-B bastaba; la propia matriz la admite. No se repite la medición con el
lanzador empaquetado porque exigiría construir otra app-image (empaquetado, fuera de lo autorizado), y el
código medido no ha cambiado. **Decisión que se pide al autor:** confirmar que la evidencia «W + sonda O1-B»
cumple BT-74. No se le asigna aprobación implícita.

**Decisión final del autor (punto 3):** aceptación provisional, «siempre que la matriz demuestre la
cobertura de todas las obligaciones de BT-74 y no queden comportamientos críticos sin prueba».

**Condición:** la matriz revisión 14 §5 descompone BT-74 en sus nueve obligaciones textuales y en los
comportamientos críticos asociados.

- **Pruebas registradas** de la selección `PHASE` aceptada sobre `05a091cd`:
  - la capacidad de respuesta durante la verificación: `GeoCeDGDxfBatchO1WindowTest` afirma una latencia
    máxima por debajo de 250 ms;
  - Cancelar y el fin del árbol de procesos;
  - la falta de memoria del verificador como fallo antes de mutar;
  - el protocolo estricto y que el verificador no sobrevive al proceso vivo (`GeoCeDGRecoveryVerifierTest`).
- **Sonda O1-B y registro del producto:** las obligaciones de medida e informe (tiempos, montón, conjunto de
  trabajo, coste de Cancelar, tamaños).
- **Lanzador empaquetado:** es el **único** elemento sin prueba registrada.
  - Lo cubre la sonda O1-B sobre la app-image de `adb9c8ae`.
  - Todo su camino es idéntico entre `adb9c8ae` y `05a091cd` (`git diff` vacío):
    - `GeoCeDGRecoveryVerifier`, `GeoCeDGRecoverySnapshot`, `GeoCeDG`, `AppGeoCeDG`;
    - `DocumentArchivePreflight`;
    - `tools/release/`.
  - Una prueba registrada exigiría empaquetar.
  - Queda como seguimiento **D-PKG-VERIFY**: comprobarlo en el paquete de 1.2.3 antes de publicarlo.
  - El autor decide si este elemento cuenta como comportamiento crítico; si cuenta, la condición sólo se
    cumpliría con esa comprobación.

**Estado de BT-74: aceptado provisionalmente por el autor**, con la condición demostrada por la matriz §5,
salvo la salvedad anterior.

## 7. Casos parcialmente cubiertos (decisión autoral 2.6)

Los 28 casos que el informe I1 dejó parciales.

- La **obligación** se resume aquí; su texto literal está en la [matriz](pre_g9b_maint_a_dxf_batch_validation_matrix.md).
- La **evidencia** cita las pruebas registradas del informe I1 §4 (`I0`, `GT`, `I1`, `H`, `RV`, `W`, `RW`, `M`).
- Las **validaciones focales del cierre** (§4) se ejecutaron sobre el candidato exacto, sin cambiar su código.
- Columna «Crítica»: la clase de obligación crítica de la decisión 2.6 a la que pertenece, si pertenece a alguna.
- Abreviaturas de la columna «Decisión propuesta»:
  - **CF:** cubierto por validación focal ejecutada; se propone registrarla como prueba en un incremento posterior.
  - **AL:** aceptar como limitación.
  - **AS:** aplazar con seguimiento.

Ninguna fila convierte un caso en `PASS`. La decisión es del autor.

| BT | Obligación | Crítica | Evidencia disponible | Cobertura pendiente | Riesgo de aceptar el residual | Decisión propuesta |
|---|---|---|---|---|---|---|
| 1 | Conversión exacta y un solo comando Undo para todas las entidades convertibles: `p = 1..7`, nudos múltiples, valores ADV, `−0.0` | — | `I0` (P6 y EW12, grados 2 y 3); `M` clasificación; `H` determinismo. Las variantes están en las suites de la conversión A-DXF1, que es la misma función que llama el modo por lotes | ejecución por lotes de las variantes | **bajo**: cada curva confirmada se verifica bit a bit contra sus datos y con la autocomprobación (§12.5); una divergencia acabaría en `BATCH_INTEGRITY_FAILED` con rollback, nunca en un resultado erróneo silencioso | AL; seguimiento opcional: ampliar el corpus del lote |
| 8 | Cancelar durante un ajuste costoso corta en una consulta del monitor; `CANCELLED`, nada publicado | — (antes de mutar) | `M` (U): corte en la consulta del monitor; `I0`: Cancelar en la preparación | latencia de nivel D durante un ajuste costoso | **bajo**: el ajuste es el paso 3, puro y sin mutación; en el peor caso se espera a la siguiente consulta | AL |
| 11 | Fallo de la validación del paso 5 (bloque inválido, recuento) → `REFUSED`, nada publicado | atomicidad (antes de mutar) | `I1`: bloque vacío inyectado → `REFUSED BATCH_VALIDATION_FAILED` con el oráculo completo | variante de recuento: no hay costura, las entidades son inmutables | **bajo**: es la misma condición compuesta y la misma salida antes de mutar | AL |
| 16 | Persistencia: guardar y reabrir tras el lote, tras Deshacer y tras un rollback, y Guardar como. Debe dar curvas definidas y 0 huérfanos | persistencia | `I0`, `H`. **Focal (cierre):** tras el lote, 5/5 curvas definidas con el mismo digest, mismos ids, misma construcción y 0 huérfanos; tras Deshacer, el documento previo, sin referencias y con 0 huérfanos; tras Rehacer, igual al lote | ninguna | nulo en lo comprobado | CF |
| 19 | Identidad: colisión forzada contra un id vivo y contra uno retenido para Rehacer; ids distintos; Rehacer nunca reacuña | identidad | `I0`, `H` (Rehacer con los mismos ids). **Focal:** la fuente de acuñación del documento vivo se sustituyó por otra que ofrece primero un id vivo y después uno retenido. Ambos candidatos se ofrecieron y se descartaron; el id acuñado no es vivo ni retenido | ninguna | nulo en lo comprobado | CF |
| 24 | Tolerancia por referencia: `RELATIVE` con `f = 10^-5` y editado; `ABSOLUTE`; `D_r` sin propuesta finita con fallo tipado | — | `M` (U): los dos modos y la igualdad bit a bit con `proposedTolerance` | caso de `D_r` no finita | **bajo**: el código devuelve `TOLERANCE_INVALID`, que deja la referencia como referencia (fallo por entidad, `DxfBatchTolerance`) | AL; seguimiento opcional: prueba U |
| 27 | Fallo global de integridad tras crear `k` entidades (curva indefinida o no `APPLICABLE`, datos o bloque distintos, autocomprobación inexacta) y `RuntimeException`: `ROLLED_BACK` con el rollback completo | atomicidad, rollback | `I0`: verificación fallida inyectada → `BATCH_INTEGRITY_FAILED` con el rollback completo; `RuntimeException` → `BATCH_INTERNAL_ERROR`; `GT` | cada rama de detección, una a una | **medio-bajo**: el rollback común está demostrado; el residuo es que una rama de detección no dispare. Las 38 500 curvas confirmadas en la campaña de memoria seguían definidas tras Rehacer, y en la calibración I1 todas conservaron su digest | aplazamiento aprobado condicionalmente por el autor, condición verificada (§7.1); sigue `P` |
| 32 | Eventos: guiones, oyentes, animaciones y temporizadores activos, con el Protocolo abierto: nada ajeno muta ni serializa; supresiones restauradas; el Protocolo se refresca después | aislamiento | `I0` (guiones, oyentes, API, Protocolo); `W`. **Focal:** una animación en marcha se suspende durante toda la confirmación y se reanuda al completar y al cancelar. Reproducción del Protocolo: rechazo previo (decisión 2.1) | temporizadores distintos de la animación | **bajo**: los guiones están bloqueados durante la confirmación y el inventario en tiempo de ejecución (`I0`) enumera y clasifica los hilos vivos | AL |
| 33 | Último recurso; regresión negativa con el respaldo heredado (`restoreCurrentUndoInfo`) | rollback | `GT` (fallo en cada subpaso → último recurso), `I0`, `I1` (fallo de escritura del archivo → `REFUSED`). **Focal (BT-68):** falta de memoria en la carga de restauración → `BATCH_RESTORATION_FAILED` con aislamiento, nunca `CANCELLED` | la regresión negativa | **bajo**: el comportamiento exigido está afirmado; la regresión negativa sólo prueba que la prueba discrimina | AL; seguimiento: regresión negativa por mutación |
| 35 | Rendimiento, exactitud y estimación a escala en la configuración del producto; montón mínimo; tamaño del estado Undo | admisión de recursos | calibración I1 (34 lotes) y **campaña de memoria del cierre** (§5) | composiciones, tamaños y estaciones fuera del dominio ensayado | según §5 | AL dentro del dominio ensayado (decisiones 2.4 y 2.5) |
| 36 | Estado documental no trivial (controles, nativos, capas, unidades, 3D, hoja de cálculo, guiones globales, otras entradas `geocedg_*`): lote, Deshacer, Rehacer, rollback; regresión negativa CU8 | rollback | `I0` (controles y nativos). **Focal:** documento con celdas dependientes de hoja de cálculo, capas 3 y 7, objeto oculto, condición de visibilidad, deslizador, texto, lista, guion global, unidades mm y un punto 3D. Cancelar → estado completo previo (todas las entradas del archivo). El Deshacer del lote deja las mismas entradas que el Deshacer de una acción ordinaria; un segundo ciclo da lo mismo. El producto no escribe más entradas `geocedg_*` que `geocedg_references.xml` (búsqueda en el código) | la regresión negativa CU8 | **bajo** | CF; AS para la regresión negativa |
| 39 | Resultado que termina después de cancelar: descartado; regresiones negativas sin barrera y sin línea base de cierre | Undo | `I0`, `H` | regresiones negativas | **bajo** (es sensibilidad, no comportamiento) | AL; seguimiento |
| 41 | Trabajo pendiente al comenzar: espera fuera del monitor, aplazamiento y rechazo antes de mutar; el almacén aterriza en el historial original | Undo | `I0`: barrera con `degraded`, la misma rama `isQuiescent()` falsa (rechazo antes de mutar con el estado completo). Un almacén real en el punto de linealización: `I0` (BT-56, BT-69) | un almacén real retenido justo en la barrera | **bajo-medio** | aplazamiento aprobado condicionalmente por el autor, condición verificada (§7.1); sigue `P` |
| 42 | Espera acotada agotada → rechazo; la tarea aterriza después en el historial original | Undo | `I0` (rechazo con `degraded`) | una tarea retenida más allá de la espera | **bajo** | aplazamiento aprobado por el autor (§7.1); sigue `P` |
| 46 | Restauración en un documento con controles y nativos, con un almacén tardío retenido | rollback | `I0`: restauración completa con controles; almacén tardío en el punto de linealización en un documento simple | la combinación | **bajo** | aplazamiento aprobado por el autor (§7.1); sigue `P` |
| 48 | Confinamiento de la preparación al hilo de eventos | concurrencia (seguridad) | `I0`; `RW` (marco, despachador y título del ayudante). **Focal:** 17 llamadas a los enganches de preparación, creación, entre porciones, escritura del archivo y registro, todas en el hilo de eventos | instrumentación de cada acceso al núcleo | **bajo** | CF (parcial: enganches) y AL |
| 49 | Frescura en `E_begin`: objeto nuevo, cambio del almacén, paso Undo nuevo, animación en marcha | atomicidad, aislamiento | `RV`, `I0`. **Focal:** (a) objeto añadido durante la preparación → `REFUSED BATCH_DOCUMENT_CHANGED` antes de mutar, con el objeto del usuario intacto; (b) almacén cambiado → el mismo rechazo, y el cambio del usuario se conserva; (c) animación suspendida y reanudada, sin rechazo | ninguna | nulo en lo comprobado | CF |
| 51 | Almacén caduco cuyo `createUndoState` falla | Undo | ninguna | todo | **bajo**: riesgo hipotético del contrato §12.7; inyectarlo exige modificar una clase heredada de Undo, ámbito prohibido | aplazamiento aprobado por el autor (§7.1); sigue `P` |
| 52 | Transacción obsoleta y llamada tardía; reutilización; regresión negativa sin guardas | atomicidad | `I0` (segundo lote). **Focal:** un suceso con token caducado y otro posterior al estado terminal se descartan («stale event discarded») sin efecto; un suceso de un lote terminado enviado durante un segundo lote no se ejecuta | reutilización del controlador (el producto crea uno nuevo por importación, `GeoCeDGDxfReferenceImport`) y regresión negativa | **bajo** | CF y AL |
| 55 | Estimación y aceptación; nueva petición siempre que una estimación posterior supere el límite aceptado | — | `I0`, `I1`, `M`, calibración §9 | la ventana inicial (unos 0,5 s) sin comparación | decidido por el autor | aceptado por la decisión 2.2 (§3, punto 7) |
| 56 | Recomprobación de quiescencia en el punto de linealización; regresión negativa | Undo | `I0`: almacén pendiente en el punto de linealización → rollback completo | la regresión negativa | **bajo** (sensibilidad) | AL; seguimiento |
| 60 | Objetos provisionales no confirmables: Guardar, Guardar como, Exportar, imprimir, copiar, cerrar, salir, Deshacer, Rehacer, guion, API | aislamiento | `I0` (guardar, atajos, insertar, salir, Deshacer, API), inventario, `RW`. **Focal:** las 19 acciones del registro de exportación (imagen, DXF, PSTricks, PGF, Asymptote, áreas), impresión, guardado, copia, cierre e importación, invocadas por su entrada real durante `CONFIRMING`: todas rechazadas con un motivo visible, sin ventana nueva ni archivo | ninguna | nulo | CF |
| 61 | Aislamiento ruta por ruta con una regresión negativa por clase de ruta | aislamiento | `I0` (inventario en tiempo de ejecución), `W`, `RW`; control negativo en el arrastre (`GT`) | controles negativos de las demás clases | **bajo** (sensibilidad; el comportamiento por ruta está afirmado) | AL; seguimiento |
| 62 | Distinción visual y apariencia definitiva; serialización confirmada igual a la ordinaria | persistencia | `W`. **Focal:** la parte de construcción confirmada (elementos, estilos, etiquetas, definiciones) es igual a la de la conversión ordinaria de las mismas referencias; ningún tipo de línea provisional; confirmada, Rehacer y reabierta iguales. La sección de identidades espaciales tiene las mismas entradas en otro orden: el códec las ordena por un identificador aleatorio (`SpatialRecordXmlCodec`), lo que también pasa entre dos creaciones ordinarias | ninguna | nulo | CF |
| 66 | Contenido de la estimación; entorno sin calibración fiable | — | `I0`, `M`, `RW`, `I1` | detectar un entorno sin calibración | decidido por el autor | aceptado por la decisión 2.4 |
| 67 | Frescura entre porciones: actividad del historial, almacén o token | atomicidad | `GT` (historial, almacén, construcción, renombrado, con control negativo) | el cambio de token | **bajo**: es inalcanzable mientras la guarda mantenga un solo lote abierto por documento (un segundo lote se rechaza, `I0`). Lectura de código: un cambio forzado haría que el envío descartara la porción siguiente sin estado terminal | AL; seguimiento: que una porción descartada del lote abierto termine en rollback |
| 68 | Errores de recursos o de persistencia en las porciones, en la fase final antes del punto de linealización y en la restauración | admisión de recursos, rollback | `GT` (falta de memoria tras la guarda, en la preparación, entre porciones, tras el empalme, al entrar al último recurso); `I0` (fallo de escritura del registro). **Focal:** falta de memoria antes del registro y antes del empalme → `ROLLED_BACK BATCH_RESOURCE_EXHAUSTED` con el estado completo previo; en la carga de restauración tras Cancelar → `ROLLED_BACK BATCH_RESTORATION_FAILED` con aislamiento, nunca `CANCELLED` | ninguna | nulo | CF |
| 69 | Punto de linealización en una sola retención del monitor; regresión negativa con dos retenciones | Undo | `I0`; `I1` (historial temporal) | la regresión negativa | **bajo** (sensibilidad) | AL; seguimiento |

**Lectura.**

- **Cubiertos por validación focal (11):** BT-16, 19, 36, 48 (parcial), 49, 52, 60, 62 y 68, más las partes de BT-32 y BT-33 que comprueban.
- **Decididos por el autor (3):** BT-35 (2.4 y 2.5), BT-55 (2.2) y BT-66 (2.4).
- **Sólo pendientes de una regresión negativa (8):** BT-33, 36, 39, 56, 61 y 69, y las partes negativas de BT-52 y BT-67. Es la capacidad de la prueba para detectar una regresión, no el comportamiento, que está afirmado.
- **Obligaciones críticas (5):** BT-27, 41, 42, 46 y 51. El autor aprobó el aplazamiento de BT-42, 46 y 51, y el de BT-27 y 41 bajo una condición que la revisión de §7.1 verifica. Los cinco siguen `P`, con deuda propia (D-BT27, D-BT41, D-BT42, D-BT46, D-BT51), fase prevista y condiciones de reapertura; no se reclasifican como menores.

### 7.1 Cinco obligaciones críticas: decisión del autor y registro

Decisión del autor sobre los casos parciales (anexo C):

> APRUEBO el aplazamiento con seguimiento de BT-42, BT-46 y BT-51 […]. APRUEBO CONDICIONALMENTE el
> aplazamiento de BT-27 y BT-41, sujetos a que la revisión de sus obligaciones literales y evidencias
> confirme que la cobertura pendiente no compromete ninguna garantía esencial de atomicidad, identidad,
> Undo/Redo, cancelación, rollback, persistencia, aislamiento o integridad documental. La aceptación de
> un residual significa reconocer una cobertura incompleta; no permite declarar PASS en un caso
> parcialmente verificado.

**Los cinco casos siguen `P`** (parcialmente cubiertos): ninguno se declara `PASS`. Para cada uno se
registra lo que exige el anexo C:

- obligación contractual y evidencia existente;
- cobertura pendiente concreta;
- riesgo residual aceptado y su justificación;
- identificador de deuda y fase prevista;
- condiciones de reapertura.

La fase prevista es la misma para los cinco: **endurecimiento de pruebas de DXF-BATCH dentro de la
consolidación de GeoCeDG 1.2.3**. Es un incremento propuesto y aún no autorizado, que deberá completarse
antes de cerrar la consolidación 1.2.3. Registra además las sondas del cierre como pruebas (D-FOCAL).

Revisión de la condición de BT-27 y BT-41:

- **Fecha:** 2026-12-01.
- **Código:** el de `05a091cde3c4afe3e8b9f68cb3b31d69d8df6a43`. Las sondas corrieron en la rama en
  `191cdf8d`, que sólo añade documentación sobre `05a091cd`.
- **Evidencia:** `artifacts/agent/dxf-batch-closeout-final-evidence-2/`.

#### BT-27 — fallo global de integridad

**Obligación contractual** (matriz §1, literal):

> | BT-27 | fallo global de integridad | verificación de una porción fallida tras crear k entidades (curva indefinida o no `APPLICABLE`, datos o bloque distintos, autocomprobación en vivo inexacta); `RuntimeException` inesperada | `ROLLED_BACK` (`BATCH_INTEGRITY_FAILED` o `BATCH_INTERNAL_ERROR`) con el rollback completo de §12.8; en preparación: descarte global (DB-24) | D | S0-R3 M11, RB | comparación completa |

Contrato §12.5, paso 2 (verificación por curva bit a bit, con la autocomprobación repetida en vivo) y
§12.8 (rollback completo).

**Evidencia existente.**

- **El código.** Una única condición compuesta en `GeoCeDGDxfBatchTransaction.slice` lanza
  `BATCH_INTEGRITY_FAILED` si falla cualquiera de estas comprobaciones:
  - el éxito de `createForBatch`, que repite la autocomprobación de persistencia y compara los datos
    creados con los preparados;
  - que la curva exista;
  - el número de objetos;
  - el digest de definición;
  - el bloque de procedencia;
  - que la curva esté definida;
  - la aplicabilidad `APPLICABLE`.
- **Pruebas registradas:**
  - `I0.globalFailuresRollBackCompletely`, con la verificación fallida inyectada;
  - `GT`: `RuntimeException` → `BATCH_INTERNAL_ERROR` con rollback completo; error en la preparación →
    `REFUSED` con el anfitrión liberado;
  - `I1`, con la autocomprobación forzada en la preparación.
- **Nueva validación focal del cierre** (`I1CloseoutFinalProbeTest.bt27EveryDetectionBranchRollsBackCompletely`).
  Se inyecta un defecto **real** en la segunda de tres entidades:
  - se sustituye el servicio de creación en vivo por uno con un enganche tras crear los objetos, o se
    alteran los valores esperados de la entidad;
  - seis variantes; las seis acaban en `ROLLED_BACK` `BATCH_INTEGRITY_FAILED`, con el estado completo
    previo (diferencias `[]`, oráculo §0) y sin residuos del proceso.

| Variante | Defecto | Detectado por |
|---|---|---|
| autocomprobación en vivo inexacta | la autocomprobación de persistencia de la creación en vivo informa inexactitud | `PERSISTENCE_NOT_EXACT` de `createForBatch` |
| curva indefinida | la curva creada se deja indefinida | operandos de la transacción (curva definida o aplicabilidad) |
| datos distintos | un punto de control movido tras crearlo | `CONSTRUCTION_REJECTED` «control point 0 differs after creation» |
| digest distinto | digest esperado de la entidad alterado | operando del digest de definición |
| bloque distinto | primer valor del bloque esperado alterado | operando del bloque |
| `RuntimeException` | excepción dentro de la creación | `CONSTRUCTION_REJECTED` con la excepción |

**Cobertura pendiente concreta.**

- Ninguna variante aísla los operandos **aplicabilidad `APPLICABLE`** y **número de objetos**. La curva
  indefinida pasa por uno de los dos operandos de la transacción, sin distinguir cuál.
- Las seis variantes no están registradas como pruebas.

**Revisión de la condición.** La cobertura pendiente **no compromete** ninguna garantía esencial:

- Por definición (`BSplineProvenanceApplicability`), `APPLICABLE` significa: bloque interpretable, revisión definida y digest registrado igual al de la definición actual. Si el digest y el
  bloque coinciden con los preparados, ya comprobados en el anfitrión por la misma autocomprobación, una
  curva no `APPLICABLE` exigiría que ambos operandos fallaran a la vez sin detectarse. Los dos están
  probados por separado.
- El número de objetos es una comparación directa con el recuento exacto que admite la memoria. En las 70
  ejecuciones de la campaña, el documento tras Rehacer tenía exactamente `N_0 + N_b` objetos.
- El camino de fallo (excepción, rollback completo, certificado de restauración) es común a todas las
  ramas y está probado con el oráculo completo.

**Riesgo residual aceptado y su justificación.** Bajo. Un operando aislado podría estar mal escrito, pero
los dos no aislados están cubiertos por comprobaciones redundantes (digest y bloque; recuento de la
campaña). Ningún caso observado contradice la verificación: pruebas, calibración, campaña con 38 500
curvas y validaciones focales.

**Deuda y fase prevista:** **D-BT27**. Registrar como pruebas las seis variantes y añadir una costura que
aísle la aplicabilidad y el número de objetos; endurecimiento de pruebas de DXF-BATCH en la consolidación
1.2.3.

**Estado:** **APLAZAMIENTO APROBADO CONDICIONALMENTE POR EL AUTOR. CONDICIÓN VERIFICADA.** Sigue `P`.

**Condiciones de reapertura:**

- cualquier cambio en `GeoCeDGDxfBatchTransaction.slice`, en `DxfReferenceConversionService.createForBatch`,
  en `BSplinePersistenceSelfCheck` o en la aplicabilidad de la procedencia;
- una curva confirmada por un lote que resulte indefinida, no `APPLICABLE`, con datos, digest o bloque
  distintos de su referencia, o con un número de objetos distinto del previsto;
- un fallo de verificación que no termine en el rollback completo.

#### BT-41 — trabajo pendiente al comenzar

**Obligación contractual** (matriz §2, literal):

> | BT-41 | «Trabajo pendiente al comenzar»: almacén de otra acción pendiente al llegar a la barrera | espera fuera del monitor; bajo él `isQuiescent()` falso → aplazamiento (DB-29) y después **rechazo antes de mutar**; el almacén aterriza en el historial **original**; nunca se absorbe ni se invalida | D | S0-R3 M07 |

Contrato §12.5, paso 1 (barrera de generación con rechazo o un aplazamiento, DB-29) y §12.7 (protocolo de
tareas tardías).

**Evidencia existente.**

- **Prueba registrada** `I0.aPendingForeignStoreAtTheBarrierRefusesBeforeMutation`, con la contabilidad
  degradada: la barrera sigue la rama `isQuiescent()` falso, aplaza una vez y rechaza con
  `BATCH_STORE_PENDING` antes de mutar, con el estado completo sin cambios y sin residuos.
- **Prueba registrada** `I0.aStorePendingAtTheLinearizationPointRollsBack`: un almacén **real**,
  programado con `storeUndoInfo`, queda contado como pendiente y lo ve la recomprobación bajo el monitor.
- **El código** (revisión del cierre):
  1. `GeoCeDGUndoManager.storeUndoInfo` incrementa `pending` bajo el monitor **antes** de que el gestor
     heredado arranque el hilo del almacén. Un almacén real en vuelo es siempre visible como
     `pending > 0`, sea cual sea la temporización.
  2. El cuerpo del almacén heredado (`UndoManagerD.doStoreUndoInfo`) es `synchronized` sobre el mismo
     gestor, y su decremento (`onStoreUndo`) ocurre dentro. No puede aterrizar a mitad de la decisión de
     la barrera, que también se toma bajo ese monitor.
  3. `STORE_PENDING` se devuelve **antes** de capturar la sesión, desacoplar el historial o confirmar la
     línea base temporal. El historial original no se toca y la generación no avanza, de modo que el
     almacén aterriza por el camino heredado en el historial **original**, ni absorbido ni invalidado.
  4. Tras el aplazamiento caben dos desenlaces, los dos seguros: el lote empieza con el almacén ya en el
     historial original, o vuelve a rechazarse antes de mutar. Si el aterrizaje mueve el contador de
     actividad, también se rechaza por frescura.

**Cobertura pendiente concreta.** La prueba de extremo a extremo con un almacén **real** retenido justo
en la barrera, y la observación de su aterrizaje en el historial original. Retenerlo sin modificar el
producto no es fiable:

- la barrera y el cuerpo del almacén comparten el monitor;
- un almacén programado tras la aceptación se rechaza por frescura antes de llegar a la barrera.

**Revisión de la condición.** La cobertura pendiente **no compromete** la garantía esencial de Undo/Redo
ni la de rollback. La garantía se apoya en cuatro hechos:

- la contabilidad de un almacén real, probada en el punto de linealización;
- la rama de decisión de la barrera, probada;
- el orden del código, que rechaza antes de desacoplar, verificado en la revisión;
- el camino heredado de aterrizaje, sin cambios.

Lo pendiente es la prueba de la composición, no un mecanismo sin probar.

**Riesgo residual aceptado y su justificación.** Bajo-medio en la clasificación anterior, aceptado como
bajo tras la revisión. Su peor efecto, si los hechos 1 a 3 dejaran de cumplirse, sería la pérdida del paso
de Deshacer de la acción anterior del usuario, no del documento. Los tres hechos son estructurales y
están en el código propio, salvo el cuerpo heredado, que no cambia.

**Deuda y fase prevista:** **D-BT41**. Prueba de extremo a extremo con un almacén real retenido en la
barrera; necesita una costura de prueba en `GeoCeDGUndoManager` (código propio). Endurecimiento de
pruebas de DXF-BATCH en la consolidación 1.2.3.

**Estado:** **APLAZAMIENTO APROBADO CONDICIONALMENTE POR EL AUTOR. CONDICIÓN VERIFICADA.** Sigue `P`.

**Condiciones de reapertura:**

- cualquier cambio en la contabilidad de `GeoCeDGUndoManager` (`storeUndoInfo`, `onStoreUndo`,
  `isQuiescent`);
- un cambio en la sincronización de `UndoManagerD.doStoreUndoInfo` o en el orden de
  `GeoCeDGDxfBatchTransaction.begin` (decisión de la barrera antes del desacoplamiento);
- un paso de Deshacer de una acción anterior perdido, duplicado o absorbido tras un lote, observado en
  cualquier prueba o smoke.

#### BT-42 — espera agotada

**Obligación contractual** (matriz §2, literal):

> | BT-42 | «Espera agotada» de la espera acotada de quiescencia | rechazo antes de mutar; tras liberar la tarea, ésta aterriza en el historial original | D | S2a (300 ms) |

**Evidencia existente.**

- La espera acotada es un único aplazamiento de 300 ms (`STORE_DEFERRAL_MS`), tras el cual se rechaza
  (`BATCH_STORE_PENDING`).
- La prueba de BT-41 comprueba el rechazo antes de mutar.
- El aterrizaje en el historial original sigue los hechos 2 y 3 de BT-41.

**Cobertura pendiente concreta.** Una tarea real retenida más allá del aplazamiento y su aterrizaje
posterior.

**Riesgo residual aceptado y su justificación.** Bajo. El rechazo antes de mutar está probado; el lote no
desacopla el historial al rechazar, y la tarea sigue el camino ordinario heredado.

**Deuda y fase prevista:** **D-BT42**, con la misma costura que D-BT41; endurecimiento de pruebas de
DXF-BATCH en la consolidación 1.2.3.

**Estado:** **APLAZAMIENTO APROBADO POR EL AUTOR.** Sigue `P`.

**Condiciones de reapertura:** las de BT-41, y cualquier cambio de `STORE_DEFERRAL_MS` o del número de
aplazamientos.

#### BT-46 — restauración con controles, estados nativos y almacén tardío

**Obligación contractual** (matriz §2, literal):

> | BT-46 | restauración en documento con distribución de controles y estados nativos, **con variante determinista de almacén tardío retenido** | estado completo previo tras terminar la tarea tardía | D | S0-R3 state (rollback `diff=[]`, nativos exactos); variante tardía en ese documento **no sondeada** |

**Evidencia existente.**

- `I0.aControlLayoutDocumentKeepsItsLayoutAndNativeInputs`: Cancelar con la restauración completa, la
  distribución igual y el estado nativo igual; el lote, Deshacer y Rehacer con la distribución
  conservada.
- `I0.aStorePendingAtTheLinearizationPointRollsBack`: el almacén tardío, en un documento simple.
- Validación focal de BT-36: más clases de metadatos.

**Cobertura pendiente concreta.** El almacén tardío retenido **en** un documento con distribución de
controles y estados nativos.

**Riesgo residual aceptado y su justificación.** Bajo. Las dos mitades, la restauración con estado de
distribución y el protocolo del almacén tardío, son independientes y están probadas.

**Deuda y fase prevista:** **D-BT46**; endurecimiento de pruebas de DXF-BATCH en la consolidación 1.2.3.

**Estado:** **APLAZAMIENTO APROBADO POR EL AUTOR.** Sigue `P`.

**Condiciones de reapertura:**

- cualquier cambio del estado de distribución de controles (`ControlLayoutFileState`) o de la
  restauración (§12.8);
- una restauración incompleta observada en un documento con distribución.

#### BT-51 — almacén caduco cuyo `createUndoState` falla

**Obligación contractual** (matriz §2, literal):

> | BT-51 | almacén caduco cuyo `createUndoState` falla | ningún cambio de historia ni de construcción; `degraded` y bandera de guardado restablecidos o inalterados tras el cierre; con oyentes y guiones suspendidos durante la confirmación | D | **no sondeado** (riesgo hipotético, contrato §12.7) |

**Evidencia existente.**

- Ninguna prueba.
- **El código:**
  - `UndoManagerD.doStoreUndoInfo` captura la excepción de `createUndoState`;
  - `GeoCeDGUndoManager.onStoreUndo` trata toda salida por excepción como «nunca un decremento» y marca
    `degraded = true`;
  - eso dirige el lote al rechazo de la barrera o al rollback del punto de linealización, los dos
    probados.

**Cobertura pendiente concreta.** La inyección del fallo de `createUndoState`, que es heredado y no puede
modificarse, y la comprobación de `degraded` y de la bandera de guardado tras el cierre.

**Riesgo residual aceptado y su justificación.** Bajo. El contrato lo califica de hipotético, y la
contabilidad lleva al camino seguro.

**Deuda y fase prevista:** **D-BT51**. Necesita una costura en `GeoCeDGUndoManager.createUndoState` si la
clase propia lo sobrescribe, o una decisión del autor sobre un cambio heredado. Endurecimiento de pruebas
de DXF-BATCH en la consolidación 1.2.3.

**Estado:** **APLAZAMIENTO APROBADO POR EL AUTOR.** Sigue `P`.

**Condiciones de reapertura:**

- un fallo de `createUndoState` observado en uso;
- un cambio en la contabilidad de `GeoCeDGUndoManager` o en `doStoreUndoInfo`.

## 8. Descendiente correctivo y actualizaciones normativas

### 8.1 Descendiente correctivo `f4e5de8b`

La decisión 2.1 exige un mensaje que indique al usuario que debe detener la reproducción. El candidato
`cea0b1ec` rechazaba bien, antes de mutar, pero sólo decía «Import refused (BATCH_DOCUMENT_CHANGED); the
document is unchanged.».

El descendiente `f4e5de8b11d3b0698ca5c33676e221ebb860258c` (árbol
`53e2ae0f026d89e7375a1650f04767adb1299c0e`, padre `16bae722`) añade sólo eso:

| Fichero | Cambio |
|---|---|
| `GeoCeDGDxfBatchController.java` | registra el rechazo por reproducción (`refusedForPlayback`); la causa sigue siendo `BATCH_DOCUMENT_CHANGED` (lista de causas del contrato §11.2 sin cambios) |
| `GeoCeDGDxfBatchDialogs.java` | el resumen de ese rechazo añade `DxfBatch.Refused.Playback` |
| `apps/geocedg/application-profile.yml` | el texto EN/ES: «The Construction Protocol is being played back: stop the playback and import the file again.» / «Se está reproduciendo el Protocolo de construcción: detenga la reproducción y vuelva a importar el archivo.» |
| `GeoCeDGDxfBatchI1Test.java` | la prueba de N3 comprueba el texto en el rechazo y su ausencia en un lote normal |
| guías EN/ES | la frase del rechazo añade que hay que detener la reproducción y volver a importar |

Diff: 6 ficheros, 27 líneas añadidas y 3 quitadas. Ninguna otra conducta cambia: la campaña de memoria
y las validaciones focales sobre `cea0b1ec` siguen valiendo, y las focales se repitieron sobre
`f4e5de8b` y sobre `05a091cd` con el mismo resultado (11/11).

**Pruebas focales:** `GeoCeDGDxfBatchI1Test` 13/13 y las suites de las guías 74/74.

**Comprobación en inglés y en español** (anexo C). Validación focal `I1CloseoutFinalProbeTest.thePlaybackRefusalMessageInEnglishAndSpanish`, sobre el código de `05a091cd`. Con la reproducción del Protocolo en marcha, un lote se rechaza antes de la estimación (`REFUSED` `BATCH_DOCUMENT_CHANGED`), y el resultado que ve el usuario es:

- **inglés:** «Import refused (BATCH_DOCUMENT_CHANGED); the document is unchanged. The Construction Protocol is being played back: stop the playback and import the file again.»
- **español** (`setLanguage(es)`): «Importación rechazada (BATCH_DOCUMENT_CHANGED); el documento no ha cambiado. Se está reproduciendo el Protocolo de construcción: detenga la reproducción y vuelva a importar el archivo.»

Cada idioma sin el texto del otro y sin `%0` sin sustituir.

### 8.1 bis Segundo descendiente `05a091cd`: precondiciones de la prueba de ventana real

`PHASE` sobre `f4e5de8b` (`verification-08b7fbf1956b4971ae397cf3f99ab344`) quedó `REJECTED_SEMANTIC`
por un único caso: `GeoCeDGDxfBatchRoutesWindowTest`, escenario I, «reopened = committed». Ninguna
prueba falló por el cambio de `f4e5de8b`. El fallo se diagnosticó con una copia de la prueba fuera
del árbol (evidencia `routes-diag-1` a `-3`):

- **Escenario I (y E).**
  - **La causa:** la prueba comparaba el SHA-256 del XML completo del documento, ajustes de la vista
    incluidos. Justo después de abrir el archivo en la segunda ventana, la primera serialización da el
    sistema de coordenadas de la vista gráfica como `xZero="215.00000000000003"
    scale="50.00000000000001"`; asentada la maquetación, da `215` y `50`.
  - **La construcción:** era idéntica. El XML confirmado y el reabierto ya asentado coincidían byte a
    byte (1 024 604 caracteres).
  - **La corrección:** los escenarios E e I comparan ahora sólo el elemento de construcción
    (`constructionDigest`), que es lo que afirman.
- **Escenario H.**
  - **La causa:** falló en las tres ejecuciones de diagnóstico. Con 400 ms por entidad la confirmación
    va más lenta que lo aceptado y se vuelve a preguntar (DB-32). El diálogo respondido conservaba el
    foco, de modo que Escape llegaba a él y no al diálogo modal de progreso.
  - **La corrección:** el escenario vuelve a esperar el foco en el diálogo de progreso justo antes de
    teclear Escape (`h.focusBeforeEscape`).

| Fichero | Cambio |
|---|---|
| `GeoCeDGDxfBatchRoutesWindowTest.java` | `constructionDigest` para E e I; segunda espera del foco en H; 31 líneas añadidas y 5 quitadas |

`05a091cde3c4afe3e8b9f68cb3b31d69d8df6a43` (árbol `785790e1f5d8c0435ecb67f69c1f881e0f91a17d`), hijo de
`f4e5de8b`, sólo cambia esa prueba; el código de producto es el de `f4e5de8b`.

- **Ejecuciones aisladas:** la prueba corregida pasó tres veces seguidas (E e I iguales; H con el foco
  antes de Escape y Escape entregado al diálogo de progreso).
- **Validaciones focales:** se repitieron sobre `05a091cd` (11/11).
- **Rechazo de `f4e5de8b`:** se conserva como evidencia y se explica aquí; no se repitió `PHASE` sobre
  `f4e5de8b`.

**Smoke:** el autor hizo el smoke sobre `cea0b1ec`; el texto nuevo no lo ha visto. Basta con comprobarlo:
iniciar la reproducción del Protocolo e importar un DXF en modo «Referencias y construcciones»; el
resultado debe pedir detenerla.

### 8.2 Contrato, ADR 0046, matriz, informes y guías

**Contrato `cedg-dxf-batch-import/v1`, revisión 14:**

- §1.8: extractos literales de la instrucción.
- §5.1, §5.3, §12.5 y §12.11: la reproducción del Protocolo ya no se suspende; un lote se rechaza antes
  de cambiar nada mientras se reproduce, con el mensaje (2.1).
- §12.9:
  - las excepciones medidas (2.3);
  - el modelo calibrado en I1, informativo y válido en su dominio (2.4);
  - la ventana inicial de la nueva aceptación, con su carácter empírico y su incertidumbre (2.2).
- §15.2: el resultado de la validación de memoria (2.5).

Ninguna otra regla cambia.

**ADR 0046:**

- línea de estado del cierre (revisión 13): la decisión de un único paso de Deshacer no cambia;
- en el riesgo de compatibilidad, las clases de metadatos sondeadas en el cierre (BT-36).

**Matriz, revisión 13:**

- SMK-1 a SMK-9 `PASS — AUTHOR REPORTED` sobre `cea0b1ec`;
- el oráculo de BT-49 para la reproducción;
- los resultados del cierre por caso, remitidos a este registro.

**Otros documentos:**

- **Informe final de DXF-BATCH:** nueva §21 de cierre.
- **Roadmap:** entrada del cierre.
- **Guías:** cambiadas en el descendiente.

## 9. Deudas aceptadas y aplazadas (registro individual)

Cada deuda tiene identificador propio, causa, evidencia y propuesta. Con la aprobación del cierre, las
marcadas **aceptada** quedan como limitación conocida del incremento y las marcadas **aplazada** pasan a
un incremento o una corrección posterior con su seguimiento. La decisión es del autor. Se mantienen
separadas, como pide la decisión 2.6:

- O9 (D-O9);
- los diagnósticos preexistentes de CU2 (D-CU2) y de `INFRA_UNIT` (D-INFRA);
- Checkstyle (D-CHK).

### 9.1 Deudas ajenas al incremento (separadas)

| Id | Deuda | Causa | Evidencia | Propuesta |
|---|---|---|---|---|
| D-O9 | Coste de las ediciones posteriores del Protocolo de construcción en documentos grandes: unos 4,2 s por alta, renombrado o baja con 13 601 filas, incluso con el panel cerrado | la vista heredada recalcula todas las filas en cada notificación; los datos siguen enganchados con las barras de navegación registradas | [registro O9](pre_g9b_maint_a_dxf_batch_o9_protocol_edit_cost_record.md) | **aplazada**, deuda independiente; no la causa ni la empeora el lote (S6 sólo divide el refresco del propio lote) |
| D-CU2 | `PreG9BCu2AuthorModelConsumerTest` falla | raíz del seam `e_2` del modelo del autor; preexistente | el mismo fallo, con el mismo SHA-256 del mensaje (`b69b3ffe…`), sobre `main` `a59f1faf`, sobre el candidato de la puerta y sobre `cea0b1ec` (regresiones completas de Desktop) | **aplazada**, fuera de DXF-BATCH; corrección en un incremento CU propio |
| D-INFRA | `INFRA_UNIT` `REJECTED` sólo por `infra.static-semantic`: «hash differs geocedg/resources/assets-manifest.yml» | el pin de la entrada `assets-manifest.yml` de un contrato estático no coincide con el archivo (preexistente, no tocado por el lote) | `verification-6a0e14a355794e69876c8c36472fdc58` (I1) y las ejecuciones anteriores de la puerta | **aplazada**, visible: corrección de mantenimiento propia (comprobar que el cambio del manifiesto es legítimo y volver a fijar el pin con `Get-VerificationCanonicalTextSha256`), ni corregida ni dispensada aquí |
| D-CHK | Checkstyle de las pruebas Desktop termina con `java.lang.Error` (`R3PointInteractionDesktopTest.java`; en la puerta, `OutOfMemoryError` en `R5ReferenceCreationDesktopTest.java`); 20 avisos de estilo en las pruebas del lote (10 en `GeoCeDGDxfBatchI0Test`, 7 en `GeoCeDGDxfBatchWindowTest` y 3 en `GeoCeDGDxfBatchI1Test`, distancia de declaración) | efecto de la rama: el corpus de pruebas añadido agota la memoria de la tarea; en `main` `a59f1faf` la misma tarea termina | diagnóstico `checkstyle.desktop-test` `DIAGNOSTIC_FINDING` de INTEGRATION (puerta e I1); caracterización en la evidencia de la puerta | **corrección obligatoria antes de promocionar a `main`** (decisiones del autor: anexo B, punto 6, y anexo C, punto 5), porque `main` pasaría a llevar el diagnóstico. Dos vías: más memoria para la tarea (toca la configuración de build y necesita su justificación) o reducir los avisos. No afecta a la aceptación del incremento |

### 9.2 Deudas propias del incremento

| Id | Deuda | Evidencia | Riesgo | Propuesta |
|---|---|---|---|---|
| D-MEM | Admisión de memoria conservadora (modelo de S0-R3): el menor montón admitido es 1,2–3,5 veces el mínimo que completa, más la basura de la lectura bruta | §5; [informe de memoria](pre_g9b_maint_a_dxf_batch_memory_admission_validation.md) | bajo en el dominio ensayado: ninguna admisión insegura; falsos rechazos sólo con montones de unos 800 MiB o menos | **limitación conocida aceptada por el autor** (decisión final, punto 2: modelo aprobado provisionalmente). Los falsos rechazos cuantificados quedan registrados como limitación, y los márgenes no se reducen sin evidencia experimental suficiente de seguridad. Seguimiento, cada línea con su propia demostración de seguridad: leer la memoria disponible tras una recolección, y un recuento más ajustado de las aproximaciones del paso 1 |
| D-MEM-PHYS | La admisión no comprueba la memoria física ni el compromiso del sistema mientras coexisten el proceso vivo y la JVM verificadora (cada una puede llegar al 25 % de la RAM en montón) | informe de memoria §4.6 | bajo en equipos con memoria suficiente. Si el sistema no puede respaldar el montón: rechazo antes de mutar si falla el verificador; caída de la aplicación si falla el proceso vivo (no reproducido) | **deuda de caracterización** de la memoria física conjunta de las dos JVM (decisión final del autor, punto 2), aplazada con seguimiento: caracterizarla con memoria física restringida; mejora posible, un aviso preventivo con la memoria física libre que da el sistema (no aplicado). No se afirma seguridad universal ni ausencia de restricciones de recursos |
| D-RESP | Sucesos sin Cancel por encima del objetivo de 100 ms: creación del anfitrión 313–418 ms (fija) y `E_begin` hasta 316 ms con 20 000 objetos previos (crece con el documento previo) | informe I1 §8; decisión 2.3 | bajo; aceptados como excepciones medidas | **aceptada** por la decisión 2.3; las pruebas de capacidad de respuesta siguen en la selección y se registrará cualquier crecimiento significativo no explicado |
| D-N5 | La frescura entre porciones recorre todos los objetos en cada porción, fuera del presupuesto (menos de 1 ms con 21 000 objetos) | informe I1 §15 | bajo; roza el criterio de §12.9 de que ningún suceso crezca con el lote | **aceptada**; seguimiento si aparece un coste medible |
| D-PROJ | Proyección de la confirmación: hasta 1,35–1,50 veces en las primeras porciones comparadas; antes de la quinta, tiempo restante proporcional (hasta 4 veces) | informe I1 §9.2 y §15 | bajo, dirección conservadora | **aceptada** por la decisión 2.2 |
| D-CAL | Calibración de duración en una estación y con una composición del documento receptor | informe I1 §9 | la duración cambia en otro equipo (el diálogo lo dice) | **aceptada** por la decisión 2.4 |
| D-UNDO-TXT | La latencia de Deshacer/Rehacer se muestra como una cifra, no como intervalo | informe I1 §15 | bajo | **aceptada**; seguimiento opcional |
| D-COAL | Notificación de estilo provisional por objeto frente a «coalesced» del contrato §12.11 | §3.3 | bajo | **limitación aceptada** tras relacionarla con su obligación y su limitación exactas (§3.3), como exige la decisión final del autor, punto 5; aceptada según su clasificación (anexo C, ratificación 4) |
| D-DEF | Valores por defecto de la construcción alterados por un lote completado, como en toda creación | §3.5 | bajo | **limitación aceptada** tras relacionarla con sus obligaciones y su limitación exactas, con la validación focal BT-62/P5 (§3.5), como exige la decisión final del autor, punto 5; aceptada según su clasificación (anexo C, ratificación 4) |
| D-R2 | Un error al **presentar** el aislamiento del último recurso deja el documento aislado y protegido, pero sin diálogo | informe I1 §10 | bajo; el comportamiento es el mismo de Insertar archivo, reutilizado sin cambios | **aceptada**; corregirlo toca Insertar archivo |
| D-N6 | El oráculo de archivos temporales de Undo mira el directorio compartido: un archivo ajeno podría dar un falso positivo en una prueba | informe I1 §10 | sólo pruebas | **aplazada** (deuda de prueba) |
| D-F2 | Si fallan los diez intentos de publicar el resultado del cálculo en el hilo de eventos, el lote queda en `PROCESSING` con la guarda abierta | informe I1 §10 | sólo si AWT rechaza `invokeLater` con la aplicación viva | **aceptada** |
| D-F8 | `Kernel.redo` heredado emite `REDO` también cuando el Redo del lote se rechaza | informe I1 §10 | bajo; evitarlo cambia el núcleo (prohibido) | **aceptada** |
| D-TOKEN | Un cambio forzado del token entre porciones descartaría la porción siguiente sin estado terminal | §7, BT-67 | inalcanzable con la guarda de un lote por documento | **aplazada** con seguimiento: que una porción descartada del lote abierto termine en rollback |
| D-BT27 | BT-27: los operandos de aplicabilidad y de número de objetos no se aíslan; las seis variantes de la validación focal no son pruebas registradas | §7.1 | bajo (condición del autor verificada) | **aplazamiento aprobado condicionalmente por el autor; condición verificada**. Fase: endurecimiento de pruebas de DXF-BATCH en la consolidación 1.2.3. Reapertura: §7.1 |
| D-BT41 | BT-41: falta la prueba de extremo a extremo con un almacén real retenido en la barrera | §7.1 | bajo (condición del autor verificada) | **aplazamiento aprobado condicionalmente por el autor; condición verificada**. Fase: la misma, con una costura de prueba en `GeoCeDGUndoManager`. Reapertura: §7.1 |
| D-BT42 | BT-42: falta una tarea real retenida más allá del aplazamiento y su aterrizaje | §7.1 | bajo | **aplazamiento aprobado por el autor**. Fase: la misma (costura de D-BT41). Reapertura: §7.1 |
| D-BT46 | BT-46: falta la combinación de almacén tardío retenido y documento con distribución de controles | §7.1 | bajo | **aplazamiento aprobado por el autor**. Fase: la misma. Reapertura: §7.1 |
| D-BT51 | BT-51: falta inyectar el fallo de `createUndoState` de un almacén caduco | §7.1 | bajo | **aplazamiento aprobado por el autor**. Fase: la misma (costura propia o decisión del autor sobre un cambio heredado). Reapertura: §7.1 |
| D-PARTIAL | Regresiones negativas (sensibilidad de las pruebas) de BT-33, 36, 39, 52, 56, 61, 67 y 69 | §7 | bajo: el comportamiento está afirmado | **aplazada** con seguimiento (decisión final, punto 4: deuda menor justificada) |
| D-PKG-VERIFY | El lanzador empaquetado de la verificación separada (BT-74) no tiene prueba registrada; lo cubre la sonda O1-B sobre código idéntico | §6.2; matriz §5 | bajo mientras el camino no cambie | **obligatoria antes del cierre de packaging de 1.2.3** (decisión del autor, anexo C, punto 2): comprobar en el paquete de 1.2.3 la verificación separada (respuesta, Cancelar, falta de memoria, árbol de procesos) |
| D-FOCAL | Las validaciones focales del cierre (§4, §7.1, BT-62/P5, el mensaje 2.1 EN/ES) son sondas fuera del árbol | §4, §7.1, §8.1 | ninguno para el candidato; sin protección frente a regresiones futuras | **aplazada**: registrarlas como pruebas en el endurecimiento de pruebas de DXF-BATCH de la consolidación 1.2.3 |
| D-STASH | Tres entradas del stash `o1b-docs-during-static-*` con líneas exclusivas de borradores | registro de la puerta §9 | ninguno funcional | se **conservan**; sólo se eliminarían individualmente con autorización y tras comprobar su contenido |

## 10. Verificación, identidades y limpieza

### 10.1 Verificación

Clase `INTEGRATED_PHASE` del prompt de la tarea: `STATIC` + `PHASE PRE-G9B-MAINT-A-DXF-BATCH` +
`INTEGRATION`, sobre el árbol limpio. Cada recibo se autentica volviendo a calcular su `result_hash`.

**Candidato de cierre `05a091cd`** (árbol `785790e1`):

| Ejecución | Identidad | Resultado | `result_hash` |
|---|---|---|---|
| `STATIC` | `verification-f1d8f3acf6734628bed203dcdb4faf87` | `ACCEPTED`/`COMPLETE`, 3 de 3 contratos | `cac64e3e28f52a25647eae9f024f1fc7c6b47e808161c5696657efb33f5f6f20` |
| `PHASE PRE-G9B-MAINT-A-DXF-BATCH` | `verification-9b622f33fe044361bd6971f959f5d463` | `ACCEPTED`/`COMPLETE`, 6 de 6 contratos; selección Desktop de 316 pruebas (con las cuatro clases de ventana real) y compartida de 136, sin fallos ni omisiones | `d9a3510f36fa103bb02d3f4566d0bf2908a5305b139851c09cef4def3839dc1d` |
| `INTEGRATION` | `verification-9487c06bd5054c1cbf596ed7742e0da7` | `ACCEPTED`/`COMPLETE`, 18 de 18 contratos | `8b2d152d1d0609d13d5f959bb74f4d1fad86bc9d635b6e8c43d207f675d95b8b` |

**Primer descendiente `f4e5de8b`** (árbol `53e2ae0f`), conservado como evidencia:

| Ejecución | Identidad | Resultado | `result_hash` |
|---|---|---|---|
| `STATIC` | `verification-df801d0c8d8d4ea09285c14dca8bc9db` | `ACCEPTED`/`COMPLETE` | `152d38442a930c4118a7c1028416ea31f602023064dfb8b8dee4b1fa679bf57b` |
| `PHASE` | `verification-08b7fbf1956b4971ae397cf3f99ab344` | **`REJECTED_SEMANTIC`**/`COMPLETE`: 5 de 6 contratos; un caso de `GeoCeDGDxfBatchRoutesWindowTest` (escenario I), diagnosticado y corregido en `05a091cd` (§8.1 bis) | `f0786940d6ca675295b360202eaa879eddc48a1b8ffee8755b8696d299467524` |
| `INTEGRATION` | `verification-6797a4369c02436f9164a1525dd14d0e` | `ACCEPTED`/`COMPLETE`, 18 de 18 contratos | `7df611b723bde9d60fb5f183d5389dfc22bf92fdd9350e9c02c8aa44d882981c` |

**Diagnósticos permanentes:** gobernanza `DIAGNOSTIC_FINDING` y consistencia histórica
`DIAGNOSTIC_UNAVAILABLE`, los de todas las ejecuciones de la rama. En `INTEGRATION`, además,
`checkstyle.desktop-test` `DIAGNOSTIC_FINDING` (D-CHK); `checkstyle.desktop-main` sale limpio.

**INFRA_UNIT:** no se repite. Los descendientes no tocan ninguna entrada de infraestructura, y su rechazo
preexistente por el pin de `assets-manifest.yml` (D-INFRA) sigue siendo el de
`verification-6a0e14a355794e69876c8c36472fdc58` sobre `cea0b1ec`.

**Otras comprobaciones:**

- `GeoCeDGDxfBatchI1Test` 13/13 y las suites de las guías 74/74 (§8.1);
- `GeoCeDGDxfBatchRoutesWindowTest` corregida, 3 de 3 ejecuciones aisladas (§8.1 bis);
- validaciones focales 11/11 sobre `cea0b1ec`, `f4e5de8b` y `05a091cd` (§4);
- campaña de memoria sobre `cea0b1ec` (§5); los descendientes no cambian el código de memoria.

### 10.2 Cadena de commits y limpieza

| Commit | Árbol | Contenido |
|---|---|---|
| `cea0b1ec18209e05948957b5906a8691aab27871` | `ce31610a…` | candidato I1 (smoke del autor) |
| `16bae7223349ae757a77d06c2ff97ae3b5dabeb8` | `71a7eb7d…` | informe del candidato I1 y entrada del roadmap |
| `f4e5de8b11d3b0698ca5c33676e221ebb860258c` | `53e2ae0f026d89e7375a1650f04767adb1299c0e` | mensaje del rechazo por reproducción (decisión 2.1, §8.1) |
| `05a091cde3c4afe3e8b9f68cb3b31d69d8df6a43` | `785790e1f5d8c0435ecb67f69c1f881e0f91a17d` | precondiciones de la prueba de ventana real (§8.1 bis): **candidato de cierre** |
| `ea8f740b843db10beec24292340bd778b7cd9c6a` | `7b3d57412c21c3c31c2ba4b5a7a8cfad20244fd8` | contrato revisión 14, ADR 0046, matriz revisión 13, informe de memoria, primera versión de este registro, informe final §21 y roadmap; `STATIC` `verification-b0d8027bcfed443bb66189049f355c6f` aceptada (`e5109c9e309fac4c37afb6ff8f80307eaf2050f5749940ff6cb47f5c44fdeeca`) |
| `191cdf8dabc4ab0de6c5de4a0a6ebfa178a7bbe1` | `f6453d12d02dd818ff3972a7e77bcc70bdfb8cc1` | decisiones finales del autor: contrato revisión 15, matriz revisión 14, ADR 0046, revisión 2 del registro, informe final §21 y roadmap; `STATIC` `verification-e23deba559b94194b0021f1741e984b6` aceptada (`15fdf297fb51b50954b87b68ced2d6d815bd4719d1b5a860f7ff66428f0bde6a`) |
| el que contiene esta revisión 3 | — | cierre: revisión 3 del registro, matriz, ADR 0046, informe final §21 y roadmap; su `STATIC` lo informa la entrega |

**Atribución de las verificaciones** (anexo C: «sin atribuirles verificaciones productivas que no les
correspondan»):

| Commit | Verificación productiva | Verificación documental | Otras comprobaciones sobre su código |
|---|---|---|---|
| `cea0b1ec` (candidato del smoke) | las de I1 (informe I1 §12) | — | smoke del autor; campaña de memoria; validaciones focales de §4 |
| `f4e5de8b` | `STATIC` y `INTEGRATION` aceptadas; `PHASE` **rechazada** (§8.1 bis) | — | validaciones focales de §4 |
| **`05a091cd` (candidato de código)** | **`STATIC`, `PHASE` e `INTEGRATION` aceptadas** (§10.1) | — | validaciones focales de §4; BT-62/P5 |
| `ea8f740b` | ninguna | `STATIC` aceptada | — |
| `191cdf8d` | ninguna | `STATIC` aceptada | las sondas de BT-27 y del mensaje 2.1 (§7.1, §8.1) corrieron en la rama en este commit; su código de producto es el de `05a091cd` (`git diff 05a091cd 191cdf8d -- source apps` vacío) |
| revisión 3 | ninguna | `STATIC` (en la entrega) | — |

Estado del worktree:

- descendencia lineal sobre la rama `phase/pre-g9b-maint-a-dxf-batch`;
- worktree limpio antes de cada verificación (línea `STATUS=[]` de cada consola);
- nada publicado;
- las ramas `phase/pre-g9b-maint-a-dxf-batch-n0-s0` (`b8d969ba`) y `phase/pre-g9b-maint-roadmap-1-2-3`
  (`f2d61a74`) se conservan.

### 10.3 Trazabilidad de la evidencia

Directorio `artifacts/agent/dxf-batch-closeout-evidence/` de la copia principal (no versionado): 659 ficheros, `SHA256SUMS` `7d1f5390b20ef42357b8eff5ada86c60cb1a9c7d2856f723227d4c306218cf4a`. Contiene:

- `author/`: el texto del autor tal como se recibió y extraído;
- `memory/`: la campaña de memoria;
- `focal/`: las validaciones focales sobre los tres commits;
- `window-test-diagnosis/`: el diagnóstico del rechazo de `PHASE` sobre `f4e5de8b`, con la copia de la prueba y las ejecuciones corregidas;
- `focused-tests/`;
- `probes/`: las fuentes de las sondas y de los scripts, como texto;
- `verification/`: los directorios y consolas del verificador de los dos descendientes, con su autenticación.

Los directorios del verificador quedan también en `artifacts/agent/` del worktree.

Complementos, en el mismo `artifacts/agent/` de la copia principal (no versionados):

- `dxf-batch-closeout-final-evidence/` (revisión 2): 36 ficheros, `SHA256SUMS`
  `286b9c88f97f766bd456080c4f436a43c0e1fe11a6365cd362d49960ffa0bc0a`. Contiene el texto del anexo B, el
  `STATIC` de `191cdf8d`, la validación focal de la propuesta 5 sobre `05a091cd` y los scripts de la
  revisión;
- `dxf-batch-closeout-final-evidence-2/` (revisión 3): el texto del anexo C, la ejecución de las sondas
  de BT-27 y del mensaje 2.1 (registro y código de salida), su fuente y los scripts de la revisión. El
  `STATIC` del commit de esta revisión se copia en él después del commit; su `SHA256SUMS` lo informa la
  entrega.

## 11. Cierre

**Estado de salida:** DXF-BATCH — CLOSED: DOCUMENTARY CLOSEOUT COMPLETED UNDER THE AUTHOR'S AUTHORIZATION
OF 2026-12-01.

### 11.1 Condiciones de la autorización y su cumplimiento

| Condición del autor (anexo C) | Cumplimiento |
|---|---|
| BT-27 y BT-41: la cobertura pendiente no compromete ninguna garantía esencial (atomicidad, identidad, Undo/Redo, cancelación, rollback, persistencia, aislamiento o integridad documental) | **cumplida** (§7.1). BT-27: seis defectos inyectados, todos con el rollback completo; los dos operandos no aislados están implicados por operandos probados. BT-41: la garantía descansa en la contabilidad de un almacén real, en la rama de decisión y en el orden del código, cada uno probado o verificado; lo pendiente es la prueba de la composición |
| Para los cinco casos: obligación y evidencia, cobertura pendiente, riesgo residual y su justificación, deuda y fase, condiciones de reapertura | **cumplida** (§7.1; deudas D-BT27 a D-BT51 en §9) |
| Ningún `PASS` en un caso parcialmente verificado | **cumplida**: los cinco y los demás casos parciales siguen `P` (§7) |
| Mensaje de reproducción en inglés y en español | **cumplida** (§8.1) |
| Identificar el candidato de código y los commits documentales sin atribuirles verificaciones productivas que no les correspondan | **cumplida** (cabecera; §10.2, atribución de las verificaciones) |
| Ningún hallazgo material | **cumplida**: las validaciones del cierre no encontraron ningún defecto del producto. El único rechazo (`PHASE` sobre `f4e5de8b`) se debió a la prueba, se diagnosticó y se corrigió en `05a091cd` (§8.1 bis) |
| No publicar en `main`, no ejecutar `FINAL`, no cambiar la versión, no iniciar G9B | **cumplida** (§12) |

### 11.2 Registro de cierre

```text
PRE-G9B-MAINT-A-DXF-BATCH — CIERRE DOCUMENTAL (autorización del autor de 2026-12-01, anexo C)
Candidato de código: 05a091cde3c4afe3e8b9f68cb3b31d69d8df6a43 (árbol 785790e1f5d8c0435ecb67f69c1f881e0f91a17d),
  descendiente del candidato del smoke cea0b1ec18209e05948957b5906a8691aab27871 por f4e5de8b (mensaje
  del rechazo por reproducción del Protocolo, decisión 2.1) y 05a091cd (precondiciones de una prueba).
  Verificación productiva (INTEGRATED_PHASE), sólo de este commit: STATIC verification-f1d8f3acf6734628bed203dcdb4faf87,
  PHASE verification-9b622f33fe044361bd6971f959f5d463, INTEGRATION verification-9487c06bd5054c1cbf596ed7742e0da7,
  ACCEPTED/COMPLETE. FINAL no ejecutado ni requerido. INFRA_UNIT: REJECTED sólo por el pin preexistente
  de assets-manifest.yml (D-INFRA).
Commits documentales descendientes (sin verificación productiva, STATIC documental):
  ea8f740b843db10beec24292340bd778b7cd9c6a (árbol 7b3d57412c21c3c31c2ba4b5a7a8cfad20244fd8),
  191cdf8dabc4ab0de6c5de4a0a6ebfa178a7bbe1 (árbol f6453d12d02dd818ff3972a7e77bcc70bdfb8cc1)
  y el que contiene este registro.
AUTHOR_SMOKE = PASS — AUTHOR REPORTED (SMK-1 a SMK-9, sobre cea0b1ec; ratificado en el anexo C).
Decisiones del autor: 2.1 rechazo durante la reproducción con mensaje (comprobado en EN y ES); 2.2
  ventana inicial; 2.3 excepciones medidas; 2.4 modelo de duración; BT-25 opción A; BT-74 evidencia W y
  O1-B para el cierre técnico, D-PKG-VERIFY obligatoria antes del cierre de packaging de 1.2.3; admisión
  de memoria aprobada provisionalmente (D-MEM, D-MEM-PHYS); propuestas 3 y 5 aceptadas tras su relación
  exacta.
Casos parciales: siguen P (ningún PASS). Aplazamiento aprobado: BT-42, BT-46, BT-51; aprobado bajo
  condición verificada: BT-27, BT-41.
Publicación: ninguna. La promoción a main exige una instrucción del autor que nombre el SHA y el árbol
  exactos, y antes la corrección de D-CHK. Versión 1.2.2; FINAL no ejecutado; G9B DESIGNED — NOT AUTHORIZED.
```

### 11.3 Inventario definitivo de deudas

| Id | Clasificación | Seguimiento o fase |
|---|---|---|
| D-CHK | **defecto: corrección obligatoria antes de promocionar a `main`** | antes de la integración y promoción de DXF-BATCH |
| D-PKG-VERIFY | **obligatoria antes del cierre de packaging de 1.2.3** | consolidación 1.2.3, empaquetado |
| D-BT27 | aplazada (aprobada bajo condición verificada) | endurecimiento de pruebas de DXF-BATCH, consolidación 1.2.3 |
| D-BT41 | aplazada (aprobada bajo condición verificada) | ídem |
| D-BT42 | aplazada (aprobada) | ídem |
| D-BT46 | aplazada (aprobada) | ídem |
| D-BT51 | aplazada (aprobada) | ídem |
| D-PARTIAL | aplazada: regresiones negativas de BT-33, 36, 39, 52, 56, 61, 67 y 69 | ídem |
| D-FOCAL | aplazada: registrar como pruebas las sondas del cierre | ídem |
| D-N6 | aplazada (deuda de prueba) | ídem |
| D-TOKEN | aplazada | ídem |
| D-MEM-PHYS | aplazada: deuda de caracterización de la memoria física conjunta de las dos JVM | próximo incremento que toque la admisión, o antes del empaquetado de 1.2.3 |
| D-INFRA | aplazada, visible | corrección de mantenimiento propia |
| D-CU2 | aplazada, separada | incremento CU propio |
| D-O9 | aplazada, separada | deuda independiente del Protocolo |
| D-MEM | aceptada: limitación conocida (falsos rechazos cuantificados; márgenes no reducidos sin evidencia) | dos líneas de mejora, cada una con su demostración |
| D-RESP | aceptada (excepciones medidas) | pruebas de capacidad de respuesta en la selección |
| D-N5 | aceptada | — |
| D-PROJ | aceptada | — |
| D-CAL | aceptada (dominio de calibración documentado) | — |
| D-UNDO-TXT | aceptada | — |
| D-COAL | aceptada (§3.3) | — |
| D-DEF | aceptada (§3.5) | — |
| D-R2 | aceptada | — |
| D-F2 | aceptada | — |
| D-F8 | aceptada | — |
| D-STASH | conservado | sólo se eliminaría con autorización y tras comprobar su contenido |

El detalle de cada deuda (causa, evidencia, riesgo) está en §9, y el de los casos parciales en §7.

### 11.4 Trazabilidad de las autorizaciones

| Instrucción del autor | Texto | SHA-256 del texto |
|---|---|---|
| «GeoCeDG — DXF-BATCH: decisiones autorales y cierre condicionado» | anexo A | `9c613aab157a17a5ddf28d79142a98e005873d41478ac14f5727170b2cd23db8` |
| «GeoCeDG — Decisiones autorales finales DXF-BATCH» | anexo B | `2addc381a6045322567510d56784610bda9927ea44a2ede60877c0ad7fef972e` |
| «GeoCeDG — Decisión autoral sobre los casos parciales y el cierre DXF-BATCH» | anexo C | `6052d562a02732bb107f7cc0eb7701737870e2dd660c7aecf25cc744530492f1` |

Las instrucciones anteriores del incremento (N1, las decisiones S6 y O1-B y la puerta I0 → I1) están
en sus registros: [N1](pre_g9b_maint_a_dxf_batch_n1_decision_record.md),
[puerta](pre_g9b_maint_a_dxf_batch_i0_i1_gate_record.md) y [O1-B](pre_g9b_maint_a_dxf_batch_o1b_record.md).

## 12. Límites y declaración

Este registro completa el cierre documental con la autorización del autor (anexo C); `selfApproved=false`, y no declara `PASS` ningún caso parcial.

- No se ha publicado nada en `main`, ni push, etiquetas, versiones o instaladores; la versión sigue en
  1.2.2.
- No se ha ejecutado `FINAL`, no se ha iniciado G9B y no se ha modificado `geocedg_book`.
- Las tres entradas del stash `o1b-docs-during-static-*` se conservan.
- Lo siguiente es corregir D-CHK y, después, la integración y la promoción controladas a `main` por una
  instrucción del autor que nombre el SHA y el árbol exactos; luego, la consolidación de GeoCeDG 1.2.3,
  con D-PKG-VERIFY antes de cerrar su empaquetado.

## Anexo A — Instrucción del autor, texto literal

Instrucción «GeoCeDG — DXF-BATCH: decisiones autorales y cierre condicionado», 2026-12-01, tal como se
recibió (SHA-256 del texto `9c613aab157a17a5ddf28d79142a98e005873d41478ac14f5727170b2cd23db8`):

```text
GeoCeDG — DXF-BATCH: decisiones autorales y cierre condicionado
1. Decisión general
El autor confirma:
AUTHOR SMOKE — PASS (SMK-1 a SMK-9)
sobre el candidato presentado de DXF-BATCH, cuyo commit de código comunicado es `cea0b1ec1820` y cuyo descendiente documental es `16bae722`.
AUTORIZO preparar el cierre de DXF-BATCH, aceptando o aplazando las deudas menores justificadas, con una condición adicional: verificar la adecuación de la política de admisión de memoria.
No se exige eliminar todas las deudas técnicas para cerrar el incremento.
Esta decisión no autoriza publicación, cambio de versión, ejecución de FINAL ni inicio de G9B.
2. Decisiones autorales
2.1 Reproducción del Protocolo de Construcción
APRUEBO rechazar la importación automática si está activa la reproducción del Protocolo.
El rechazo será preventivo, antes de modificar el documento, y tendrá un mensaje explicativo que indique al usuario que debe detener la reproducción para volver a intentar la operación.
Actualizar la especificación que actualmente indica que se suspende la reproducción.
No se requiere modificar el mecanismo heredado de reproducción.
2.2 Duración y nueva aceptación
ACEPTO que la nueva comprobación de duración comience después del breve intervalo inicial necesario para disponer de medidas útiles, actualmente aproximadamente 0,5 s de confirmación.
Condiciones:

* La estimación inicial debe presentarse antes de modificar el documento.
* La comprobación posterior debe utilizar el total proyectado de la operación, como establece DB-32.
* El intervalo inicial no debe utilizarse para ocultar sistemáticamente excesos de duración.
* Se registrará su carácter empírico y la incertidumbre de la proyección.

No exigir una predicción temporal exacta ni una nueva aceptación innecesaria cuando las variaciones queden dentro del intervalo aceptado.
2.3 Sucesos breves sin cancelación
ACEPTO como excepciones medidas los costes actualmente observados:

* Creación del anfitrión auxiliar: 313–418 ms.
* Inicio de la confirmación: hasta 316 ms en los casos caracterizados.

Estas cifras no son cotas universales.
Mantener las pruebas de capacidad de respuesta y registrar cualquier crecimiento significativo no explicado.
No modificar el código heredado exclusivamente para reducir esos tiempos antes del cierre.
2.4 Estimación temporal
APRUEBO conservar el modelo de duración calibrado y sus intervalos de incertidumbre.
La estimación es informativa, no una garantía de ejecución.
La calibración actual se acepta dentro del dominio experimental documentado, sin atribuirle validez universal.
2.5 Política de admisión de memoria
ESTA DECISIÓN QUEDA CONDICIONADA A UNA VALIDACIÓN FOCAL ADICIONAL.
Mi objetivo es doble:

1. No permitir operaciones cuyo consumo de recursos pueda comprometer la integridad y estabilidad de GeoCeDG.
2. No rechazar sistemáticamente importaciones grandes que podrían completarse de manera segura.

No quiero introducir límites arbitrarios de número de referencias, objetos o tiempo.
Se respetarán los presupuestos aprobados del almacén R-c y las precondiciones geométricas vigentes.
Validación requerida
Caracterizar el modelo conservador actual con:

* Documentos receptores vacíos y grandes.
* Diferentes familias de construcciones preexistentes.
* Lotes con conversiones exactas y aproximaciones.
* Heaps restringidos y configuración normal del producto.
* Importación completa, Undo, Redo y recuperación.
* Consumo del proceso principal y de la JVM verificadora.
* Casos de admisión correcta, rechazo necesario y falso rechazo.

Registrar tanto los recursos predichos como los realmente medidos.
No deducir una garantía universal a partir de unos pocos casos.
Distinguir la suficiencia del heap Java de la disponibilidad de memoria física cuando coexisten las dos JVM.
Criterios de aceptación
La política podrá aprobarse para el cierre cuando se demuestre que:

1. Los casos admitidos dentro del dominio ensayado completan también Undo/Redo sin agotar recursos.
2. Los casos insuficientemente provisionados se rechazan antes de mutar el documento o fallan de forma segura.
3. La predicción considera las principales asignaciones y picos transitorios conocidos.
4. El conservadurismo y los falsos rechazos están cuantificados y explicados.
5. No existe un límite de tamaño arbitrario oculto detrás del estimador.
6. El rechazo ofrece el diagnóstico apropiado y la alternativa de importar solo referencias cuando corresponda.

El modelo actual puede conservarse provisionalmente si estas condiciones se satisfacen y su conservadurismo resulta aceptable para el ámbito operativo previsto.
Si aparecen falsos rechazos sistemáticos que inutilicen casos habituales, proponer una mejora focal fundamentada. No sustituir automáticamente el modelo por otro menos conservador sin demostrar su seguridad.
Si la evidencia no permite decidir su adecuación, detener el cierre y entregar una recomendación concreta.
2.6 Cobertura parcial y deudas
No bloquear el cierre por casos parciales de riesgo bajo o deudas menores debidamente documentadas.
Para cada uno de los 28 casos declarados parcialmente cubiertos, exigir:

* Obligación concreta.
* Evidencia disponible.
* Cobertura pendiente.
* Riesgo de aceptar el residual.
* Decisión propuesta: aceptar limitación, aplazar con seguimiento o bloquear.

No aplazar sin justificación ninguna obligación crítica relativa a atomicidad, rollback, identidad, Undo/Redo, persistencia, aislamiento, seguridad o admisión de recursos.
No convertir un caso parcialmente cubierto en PASS sin ejecutar la validación correspondiente.
Mantener separadamente la deuda O9, los diagnósticos preexistentes de CU2 e INFRA_UNIT, y los problemas de Checkstyle, con sus respectivas causas, evidencias y propuestas de resolución.
2.7 Decisiones BT-25 y BT-74
Reproducir literalmente ambas obligaciones y explicar qué evidencia falta y qué elección requiere el autor.
No asignarles una aprobación implícita.
Si corresponden a garantías ya aprobadas y solo falta evidencia adicional, completar la comprobación focal aplicable.
Si exigen una nueva decisión sustantiva, presentarla separadamente antes del cierre.
3. Revisión integral de las nueve decisiones del informe I1
Leer el apartado §14 completo de:
`docs/validation/pre_g9b_maint_a_dxf_batch_i1_candidate_report.md`
Preparar una hoja final con sus nueve decisiones, incluyendo identificadores originales y redacción exacta.
Para cada decisión:

* Identificar la autoridad contractual.
* Relacionarla con la decisión autoral de esta instrucción, si existe.
* Determinar si está aprobada, aceptada como limitación, aplazada o pendiente.
* Evitar convertir decisiones derivadas o propuestas del agente en decisiones del autor.

No introducir cambios normativos sustantivos no autorizados.
4. Cierre del incremento
Una vez resuelta la validación focal de memoria y reconciliadas las decisiones:

1. Registrar el smoke autoral satisfactorio sobre el candidato exacto.
2. Actualizar contrato, ADR 0046 y matriz de validación.
3. Registrar individualmente las deudas aceptadas y aplazadas.
4. Actualizar el informe final de DXF-BATCH.
5. Ejecutar las verificaciones focales que exijan los cambios reales.
6. Confirmar commit, árbol, limpieza del worktree y trazabilidad de la evidencia.
7. Preparar el registro formal de cierre para aprobación autoral.

No repetir campañas completas por modificaciones exclusivamente documentales cuando el procedimiento canónico permita conservar los resultados del candidato exacto.
No modificar la versión del producto ni promover a `main`.
Si todas las condiciones quedan satisfechas y no aparecen decisiones sustantivas adicionales, presentar:
DXF-BATCH — READY FOR AUTHOR-APPROVED CLOSEOUT
con el texto exacto del registro de cierre y su relación de deudas aceptadas.
No declarar por cuenta propia un PASS autoral adicional ni publicar el incremento.
5. Continuación
Una vez cerrado DXF-BATCH, la siguiente operación será la integración y promoción controlada hacia `main`, seguida de la consolidación prevista para GeoCeDG 1.2.3.
G9B continúa `DESIGNED — NOT AUTHORIZED`.
Ejecutar ahora la revisión y validación focal indicadas, sin reabrir el diseño general de DXF-BATCH.
```

## Anexo B — Decisiones finales del autor, texto literal

Instrucción «GeoCeDG — Decisiones autorales finales DXF-BATCH», 2026-12-01, tal como se recibió (SHA-256 del
texto `2addc381a6045322567510d56784610bda9927ea44a2ede60877c0ad7fef972e`):

```text
**GeoCeDG — Decisiones autorales finales DXF-BATCH**

**1. BT-25: APRUEBO LA OPCIÓN A.**

Cuando el lector DXF no encuentra referencias admisibles, su informe constituye la salida correcta. No debe iniciarse artificialmente una transacción DXF-BATCH.

Actualizar la interpretación normativa y la validación BT-25 para reflejar que no se modifica el documento, no se incorporan referencias y no se genera Undo. Mantener el comportamiento previo del lector.

**2. Memoria: APRUEBO PROVISIONALMENTE EL MODELO ACTUAL.**

Acepto el modelo conservador respaldado por la campaña de 70 ejecuciones, con sus falsos rechazos cuantificados y su dominio de validación explícito.

No autorizo reducir sus márgenes sin evidencia experimental suficiente de seguridad.

Registrar los falsos rechazos como limitación conocida y `D-MEM-PHYS` como deuda de caracterización de memoria física conjunta de las dos JVM. No afirmar seguridad universal ni ausencia de restricciones de recursos.

**3. BT-74.**

Acepto provisionalmente la suficiencia de la evidencia combinada de ventana real y O1-B, siempre que la matriz demuestre la cobertura de todas las obligaciones de BT-74 y no queden comportamientos críticos sin prueba.

**4. Casos parciales.**

Autorizo aceptar o aplazar deudas menores justificadas. Para BT-27, BT-41, BT-42, BT-46 y BT-51, presentar la obligación literal, evidencia y riesgo residual antes de considerar aprobada su postergación. No reclasificarlos como menores por decisión del agente.

**5. Otras decisiones.**

Se mantienen las decisiones ya comunicadas sobre reproducción del Protocolo, estimación temporal y excepciones medidas de capacidad de respuesta.

Las propuestas 3 y 5 del informe I1 deben quedar relacionadas explícitamente con sus obligaciones y limitaciones exactas antes de registrarlas como aceptadas.

**6. Cierre.**

Registrar el smoke autoral satisfactorio, completar la reconciliación normativa y preparar el cierre sobre el candidato exacto `05a091cd` y su descendiente documental `ea8f740b`, verificando previamente sus SHA completos y árboles.

Si no quedan obligaciones esenciales abiertas ni nuevas decisiones sustantivas, presentar el registro final para aprobación autoral.

No publicar en `main`, ejecutar FINAL, cambiar la versión ni iniciar G9B.

Registrar D-CHK como defecto a corregir antes de la promoción a `main`, y conservar las restantes deudas con su clasificación y seguimiento.
```

## Anexo C — Decisión del autor sobre los casos parciales y el cierre, texto literal

Instrucción «GeoCeDG — Decisión autoral sobre los casos parciales y el cierre DXF-BATCH», 2026-12-01, tal como se
recibió (SHA-256 del texto `6052d562a02732bb107f7cc0eb7701737870e2dd660c7aecf25cc744530492f1`):

```text
GeoCeDG — Decisión autoral sobre los casos parciales y el cierre DXF-BATCH
APRUEBO el aplazamiento con seguimiento de BT-42, BT-46 y BT-51, de acuerdo con los riesgos bajos comunicados, conservando sus obligaciones pendientes y su evidencia.
APRUEBO CONDICIONALMENTE el aplazamiento de BT-27 y BT-41, sujetos a que la revisión de sus obligaciones literales y evidencias confirme que la cobertura pendiente no compromete ninguna garantía esencial de atomicidad, identidad, Undo/Redo, cancelación, rollback, persistencia, aislamiento o integridad documental.
La aceptación de un residual significa reconocer una cobertura incompleta; no permite declarar PASS en un caso parcialmente verificado.
Para los cinco casos, registrar:

* Obligación contractual y evidencia existente.
* Cobertura pendiente concreta.
* Riesgo residual aceptado y su justificación.
* Identificador de deuda y fase prevista para completarla.
* Condiciones que obligarían a reabrir el caso.

Si BT-27 o BT-41 incumplen la condición anterior, mantenerlos pendientes y elevar una decisión específica antes del cierre.
Ratifico también:

1. BT-25: opción A.
2. BT-74: evidencia W y O1-B aceptada para el cierre técnico, con D-PKG-VERIFY obligatorio antes del cierre de packaging de 1.2.3.
3. Admisión de memoria: modelo conservador aprobado provisionalmente, con D-MEM y D-MEM-PHYS documentadas.
4. Deudas menores: aceptadas o aplazadas según su clasificación justificada.
5. D-CHK: corrección obligatoria antes de promocionar a `main`.
6. Smoke autoral SMK-1 a SMK-9: satisfactorio.

Comprobar adicionalmente el nuevo mensaje de rechazo por reproducción del Protocolo en inglés y español.
Autorizo completar el cierre documental de DXF-BATCH si las condiciones anteriores se cumplen y no aparece ningún hallazgo material.
El registro deberá identificar expresamente el candidato de código `05a091cde3c4afe3e8b9f68cb3b31d69d8df6a43` y los commits documentales descendientes, sin atribuirles verificaciones productivas que no les correspondan.
No publicar en `main`, ejecutar FINAL, cambiar la versión ni iniciar G9B.
Entregar el cierre y el inventario definitivo de deudas aceptadas, conservando la trazabilidad de las autorizaciones.
```
