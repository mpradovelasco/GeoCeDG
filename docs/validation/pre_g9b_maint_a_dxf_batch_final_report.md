# PRE-G9B-MAINT-A-DXF-BATCH — informe de cierre de la instrucción del 2026-11-29

| Campo | Valor |
|---|---|
| Instrucción | «GeoCeDG — PRE-G9B-MAINT-A-DXF-BATCH — Consolidación normativa, adopción condicionada, prueba vertical e implementación» (autor, 2026-11-29; texto literal en el anexo A del [registro N1](pre_g9b_maint_a_dxf_batch_n1_decision_record.md)) |
| Estado de salida | **DXF-BATCH — BLOCKED ON DEMONSTRATED TECHNICAL OR NORMATIVE CONDITION.** N1 y N2 completados (adopción normativa condicionada registrada); prueba vertical I0 ejecutada, revisada de forma independiente en tres rondas y corregida (R1, R2); la puerta I0 → I1 **no** se supera de forma autónoma porque el criterio de §12.9 del contrato para el refresco tras el punto de linealización no se cumple y sólo el autor puede resolverlo (S6, §12 de este informe). **I1 no se ha iniciado** |
| Aprobación | ninguna aprobación propia: `selfApproved=false`; ningún `PASS — AUTHOR APPROVED` |
| Estado tras el cierre (2026-12-01) | «DXF-BATCH — CLOSED: DOCUMENTARY CLOSEOUT COMPLETED UNDER THE AUTHOR'S AUTHORIZATION OF 2026-12-01»: ver §21 y el [registro de cierre](pre_g9b_maint_a_dxf_batch_closeout_record.md) |
| Informe detallado de I0 | [informe de la prueba vertical I0](pre_g9b_maint_a_dxf_batch_i0_pilot_report.md) |

## 1. Estado Git inicial y final

- **Inicial** (2026-11-29): `main` `a59f1faf12f9` limpio; rama normativa
  `phase/pre-g9b-maint-a-dxf-batch-s0-r3` en `87b00f3c1ed8` (árbol `6a7d5d1854c6`); ramas conservadas
  `phase/pre-g9b-maint-a-dxf-batch-n0-s0` `b8d969bab5ea` y `phase/pre-g9b-maint-roadmap-1-2-3`
  `f2d61a745e9b`.
- **Final**: `main` `a59f1faf12f9` sin cambios; `phase/pre-g9b-maint-a-dxf-batch-s0-r3` en
  `771c45aac9f0` (registro de adopción N2); `phase/pre-g9b-maint-a-dxf-batch` (nueva, desde
  `771c45aa`, en el worktree hermano `GeoCeDG-wt-maint-a-dxf-batch`) en el commit de este informe,
  sobre I0 `a81b9cae`, I0-R1 `75cf70c9` e I0-R2 `208c4637`; ramas conservadas intactas. Ningún push,
  etiqueta ni release.

## 2. Decisiones normativas consolidadas

Registradas en N1 ([registro N1](pre_g9b_maint_a_dxf_batch_n1_decision_record.md)): DB-25a (A2-I,
condicionada a demostrar el aislamiento transaccional, con sus nueve propiedades), DB-32 (estimación
y aceptación, nueva aceptación ante cualquier estimación posterior mayor), DB-33 ratificada
(aislamiento transaccional y semántico, rutas protegidas), DB-34 (prueba vertical en ventana real
como primera puerta), DB-35 (efectos fuera del documento: índice `AutoColor`, sin restauración ciega
de contadores compartidos). Derivaciones de la hoja corregidas en N2 (DB-8, DB-12; DB-14 retirada).

## 3. Auditoría integral del contrato y la ADR

Dos auditores independientes; auditoría integral y tres rondas de reverificación; ningún hallazgo
MATERIAL en ninguna ronda; 22 SIGNIFICANT y 12 MINOR de la primera ronda cerrados en las revisiones
9 a 11 ([informe N2](pre_g9b_maint_a_dxf_batch_n2_audit_report.md)).

## 4. Texto contractual adoptado condicionalmente

`cedg-dxf-batch-import/v1` revisión 11 y ADR 0046 revisión 11, candidato `8087c35a2555` (árbol
`c55d9122`, STATIC `verification-9409af0f…` aceptado), adoptados bajo autorización autoral condicional
expresa por el [registro N2](pre_g9b_maint_a_dxf_batch_n2_conditional_adoption_record.md)
(`771c45aac9f0`, STATIC `verification-d0c12e9b…`), con las nueve condiciones de §4.1 comprobadas una
a una y trazadas a la instrucción.

## 5. Enmiendas a R-c y otros contratos

Anexo A del contrato aplicado en N2: B-RC-1 a B-RC-6 (`cedg-reference-store/v1`, nueva §7.3, limitadas
a la excepción transaccional del Undo único de importación), B-ADR44-1, B-IMP-1, B-IMP-2, B-AX-1 y
B-EXP-1. I0 no ha modificado ningún texto normativo.

## 6. Diseño definitivo de A2-I

Contrato §12 revisión 11: pasos 1–3 puros (trabajador); paso 4 en el ayudante oculto de Insertar
archivo, en porciones del hilo de eventos; validación y archivo de recuperación verificado en su
propio suceso al final del paso 5; `E_begin` (frescura, barrera de generación, línea base temporal,
certificado, suspensiones); porciones de confirmación con objetos provisionales distinguidos;
`E_final` con registro, verificación, recomprobación y empalme en una sola retención del monitor
(punto de linealización); refresco tras el LP; `E_rollback` por el lector Undo nativo con certificado
y último recurso. I0 lo implementa sin cambios de arquitectura; las correcciones de R1 están dentro
del diseño (informe I0 §7.1).

## 7. Resultado de la prueba vertical

Alcance mínimo de §5.1 completo y los 14 escenarios de §5.2 con oráculo de estado completo (informe
I0 §1–§2). Dos defectos encontrados por el propio piloto (Protocolo sin las filas del lote tras
completar; rollback tras el LP) y seis por las revisiones o al corregirlas (vínculo ISO-A no
restaurado; trazo provisional no dibujado; un segundo lote rechazado desbloqueaba el documento; un
Cancel en la última porción no detenía la fase final; un error de recursos tras el LP podía dejar
abierto el diálogo modal; un marco ISO-A vinculado pero indefinido llevaba un Cancel al último
recurso), todos corregidos dentro del diseño y con prueba.

## 8. Evidencia de aislamiento

Inventario de rutas en tiempo de ejecución durante `CONFIRMING`: 139/139 acciones rechazadas; en
ventana real, un único `KeyEventDispatcher` en la JVM (`AppGeoCeDG`), inerte; despachador de eventos,
guiones y Undo del núcleo suspendidos; oyentes AWT de presentación clasificados; guardar, guardar
como, insertar, salir y atajos de esta y de otra ventana rechazados; oyentes JavaScript que escriben
y exportan por la API no reciben nada durante la confirmación y siguen funcionando después (informe
I0 §2, §4). Pendiente para I1: S3 (completar el inventario).

## 9. Evidencia de Undo/Redo y rollback

Un paso Undo por lote; Undo retira construcciones y referencias; Redo las repone con las mismas
identidades; guardar y reabrir; rollback con `diff=[]` del oráculo completo tras Cancel en la
preparación, en la aceptación, durante la confirmación y en la última porción, y tras fallos globales
inyectados; almacén ajeno pendiente en el LP; barrera con un aplazamiento y rechazo; último recurso
con fallos inyectados en la carga y en el certificado (aislamiento con copia verificada igual al
documento previo); documento con disposiciones de control y entrada nativa; marco ISO-A revinculado.

## 10. Evidencia de efectos globales

El lote no consume `AutoColor`; cada carga nativa de la transacción se compensa bajo exclusividad
(`compensated=true` en D y W); marcos, oyentes AWT, guarda, bloqueo, guiones, Undo, vista activa y
aislamiento iguales tras cada estado terminal.

## 11. Resultados de Desktop real

Smoke técnico instrumentado en ventana real (propio de la implementación, no atribuido al autor):
diálogo modal de progreso, Escape = Cancel, Ctrl+S y cierre de ventana rechazados, trazo
discontinuo dibujado durante la confirmación y continuo tras completar, latencia del hilo de eventos
p99 ≈ 0,3 s y máximo ≈ 0,35 s durante una confirmación alargada, restauración `diff=[]`, Protocolo
visible coherente (2/2, 108/108, 748/748 filas), guardar y reabrir (informe I0 §3).

## 12. Implementación completa o bloqueo documentado

**Bloqueo documentado.** I1 no se inicia porque la puerta I0 → I1 exige, entre otras condiciones,
pruebas y verificación satisfactorias, y el contrato §12.9 exige que ningún suceso acotado sin Cancel
crezca con el número de entidades. El refresco del Protocolo de Construcción tras el LP crece con las
filas añadidas (D: 22 → 178 ms de 8 a 64 entidades; W: 53 → 250 ms) porque la vista heredada
recalcula todas sus filas al final de cada adición agrupada; dividirlo no acota ninguna porción, y
acotarlo exige cambiar una vista heredada (§19). El agente no puede dispensar el criterio. **Decisión
solicitada al autor (S6)**, con las opciones A–D del informe I0 §10. Otra condición pendiente de la
puerta: registrar las pruebas W en una selección PHASE y ejecutarla (contrato §18.1). Según la
revisión independiente de R2, las demás condiciones de la puerta se cumplen.

## 13. Pruebas y verificaciones

- I0 `a81b9cae`: D 19/19, W 1/1, modelo compartido 6/6; regresión 86 suites / 445 pruebas;
  Checkstyle sólo avisos; STATIC `verification-3172c6e525a0413b91ca3b2cc40ab78f` aceptado y completo.
- R1 `75cf70c9`: D 22/22, W 1/1; regresión 80 suites de Desktop / 406 pruebas; Checkstyle sólo avisos;
  STATIC `verification-f24c6fbf190b4c2888be920605be7df7` aceptado y completo.
- R2 `208c4637`: D 24/24, W 1/1, suites ISO-A (E3) 19/19; Checkstyle sólo avisos; STATIC
  `verification-01f90784a4e64c07b7ce891f502b2641` aceptado y completo.
- N1/N2: STATIC aceptados sobre cada candidato normativo (informe N2).
- No ejecutados: PHASE e INTEGRATION (I1), FINAL (no autorizado). `INFRA_UNIT` sigue rechazado por el
  pin preexistente de `assets-manifest.yml`, sin corregir ni dispensar.

## 14. Auditoría independiente final

Tres rondas de revisión independiente de la prueba vertical (informe I0 §7.1, §7.2, §10.1):
- I0 `a81b9cae`: no se supera tal cual (M1, S1–S6 y menores).
- R1 `75cf70c9`: todo cerrado o asignado a I1 de forma explícita; dos defectos nuevos (D1, D2).
- R2 `208c4637`: D1 y D2 cerrados, sin defectos nuevos MATERIAL ni SIGNIFICANT; aparte de S6 y del
  registro PHASE de W, las condiciones de la puerta se cumplen.

No hay auditoría final de I1 porque I1 no se ha iniciado.

## 15. Identidades exactas de candidatos

| Candidato | Commit | Árbol | STATIC |
|---|---|---|---|
| N1 | `02a321e926c2` | `51e324a7` | `verification-ea219baa` |
| N2 rev. 11 (adoptado) | `8087c35a25551065c783a52144f9587687537481` | `c55d91228a8ec77dc6dbc88646025c227031746b` | `verification-9409af0f0b814116a23e133a50056334` |
| Registro de adopción N2 | `771c45aac9f05469bce3f4edb410566dce3f25f0` | `a32a0527` | `verification-d0c12e9b` |
| I0 | `a81b9cae2d54c29e61f994bbc668f1b922a8528c` | `8c6c109b6be6ba0f936815c5cef7eedeaa3a3f15` | `verification-3172c6e525a0413b91ca3b2cc40ab78f` |
| I0-R1 | `75cf70c99a850a96ca1fb860a07a93c93f81881f` | `b96eb12e879efa8f086f9755bc7d2b1f5bc498ff` | `verification-f24c6fbf190b4c2888be920605be7df7` |
| I0-R2 | `208c463794eaf95cc5f69748acf7ed664aa190ee` | `d3459436280c25cd9a9a125f63c55306f7a99437` | `verification-01f90784a4e64c07b7ce891f502b2641` |

Las carpetas de evidencia STATIC están copiadas en `artifacts/agent/` del checkout principal.

## 16. Limitaciones y riesgos

S6 (refresco tras el LP proporcional al documento resultante, ≈ 5 s extrapolados a 16 000 objetos con
el Protocolo visible); creación del ayudante 0,2–0,4 s y archivo de recuperación de hasta ≈ 0,34 s
(primera captura) por encima del objetivo de 0,1 s, informados según §12.9; S3, S4, S5 y N3 asignados a
I1; modelo de estimación sin recalibrar en ventana real (DB-32); casos BT pendientes (informe I0 §11);
si el propio refresco tras el LP falla con un error de recursos no se repite (filas del Protocolo y
estilo dibujado sin refrescar hasta la siguiente recarga; resultado `BATCH_RESOURCE_EXHAUSTED`, lote
revertible con Undo); las notas del revisor de §7.2 del informe I0; las cifras son de una estación y
no son garantías.

## 17. Guion de smoke autoral

No aplicable todavía: SMK-1 a SMK-9 corresponden al producto completo de I1. El smoke técnico de I0
(§11) no los sustituye.

## 18. Actualizaciones documentales

Nuevos: [informe I0](pre_g9b_maint_a_dxf_batch_i0_pilot_report.md) y este informe; entrada aditiva en
el roadmap. Las guías de usuario EN/ES y la ayuda integrada no se han preparado (I1).

## 19. Condiciones pendientes de cierre de producto

Decisión del autor sobre S6; después, la continuación de la puerta (pruebas W en una selección PHASE
registrada, revisión independiente), I1 completo con PHASE e INTEGRATION, auditoría final, guías y
SMK-1 a SMK-9 del autor; consolidación 1.2.3 fuera de este encargo.

## 20. Confirmación

No se ha publicado nada en `main`; no se ha hecho push; no hay etiquetas, releases, cambio de versión
ni instaladores; no se ha ejecutado `FINAL`; no se ha iniciado G9B; `geocedg_book` no se ha
modificado; A-DXF1b, A3, NURBS nativa, DT-1/DT-2, G9C, G9U2 y la limpieza de ramas siguen fuera de
alcance.

## 21. Cierre (2026-12-01)

Esta sección se añade al informe; no cambia el estado de salida de 2026-11-30 registrado arriba, que
describía el bloqueo de entonces.

- **Puerta I0 → I1:** superada el 2026-11-30 ([registro de la puerta](pre_g9b_maint_a_dxf_batch_i0_i1_gate_record.md)).
- **I1:** completado en el candidato `cea0b1ec` ([informe del candidato I1](pre_g9b_maint_a_dxf_batch_i1_candidate_report.md)).
- **Smoke del autor:** SMK-1 a SMK-9 `PASS — AUTHOR REPORTED` sobre ese candidato.
- **Instrucción de cierre:** el 2026-12-01, «GeoCeDG — DXF-BATCH: decisiones autorales y cierre
  condicionado», que autoriza preparar el cierre con una condición sobre la memoria.
- **Decisiones:**
  - rechazo durante la reproducción del Protocolo, con un mensaje: aplicado en el descendiente
    `f4e5de8b`; el candidato de cierre es `05a091cd`, que además corrige las precondiciones de una prueba
    de ventana real;
  - ventana inicial de la nueva aceptación y excepciones medidas: aceptadas;
  - modelo de duración: aprobado.
- **Memoria:** validación focal en 70 ejecuciones en ventana real, sin ninguna admisión insegura,
  conservadurismo cuantificado
  ([informe](pre_g9b_maint_a_dxf_batch_memory_admission_validation.md)); se recomienda conservar el
  modelo provisionalmente.
- **Casos parciales:** validaciones focales de BT-16, 19, 36, 48, 49, 52, 60, 62 y 68 sobre el
  candidato exacto. La situación de los 28 casos parciales, BT-25 y BT-74, y el registro individual de
  deudas están en el registro de cierre.
- **Normativa:** contrato revisión 14, ADR 0046 (estado de cierre) y matriz revisión 13.
- **Estado:** «DXF-BATCH — READY FOR AUTHOR-APPROVED CLOSEOUT». Registro de cierre preparado para la aprobación del autor:
  [registro de cierre](pre_g9b_maint_a_dxf_batch_closeout_record.md).
- **Decisiones finales del autor** (mismo día, «GeoCeDG — Decisiones autorales finales DXF-BATCH»):
  - BT-25, opción A;
  - modelo de memoria aprobado provisionalmente;
  - BT-74 aceptado provisionalmente con su condición;
  - propuestas 3 y 5 relacionadas con sus obligaciones;
  - D-CHK, defecto a corregir antes de la promoción.

  Contrato revisión 15 y matriz revisión 14. El registro final, revisión 2, queda para la aprobación del
  autor, incluida su decisión sobre el aplazamiento de BT-27, 41, 42, 46 y 51.
- **Cierre documental** (mismo día, «GeoCeDG — Decisión autoral sobre los casos parciales y el cierre
  DXF-BATCH»): completado con la autorización del autor sobre el candidato de código `05a091cd`.
  - Aplazamiento aprobado de BT-42, 46 y 51.
  - Aplazamiento de BT-27 y 41 aprobado bajo condición, verificada en el registro de cierre §7.1.
  - Ningún caso parcial declarado `PASS`.
  - D-CHK, obligatoria antes de promocionar a `main`; D-PKG-VERIFY, antes del cierre de packaging de
    1.2.3.
  - Inventario definitivo de deudas en el registro de cierre §11.3.
- **Límites:** nada publicado; versión 1.2.2; `FINAL` no ejecutado; G9B `DESIGNED — NOT AUTHORIZED`.
