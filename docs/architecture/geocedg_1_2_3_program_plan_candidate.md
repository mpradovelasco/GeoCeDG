# GeoCeDG 1.2.3 — Plan integral del programa (ROADMAP-1.2.3)

```text
ROADMAP-1.2.3 — PLANNING SEQUENCE — AUTHOR APPROVED   (resolución focal del autor, 2026-11-27, §9;
                                                       solo planificación: B–E y G9B no autorizados)
selfApproved              = false   (la aprobación es del autor; este documento solo la transcribe)
implementationAuthorized  = false   (salvo lo que el encargo A autoriza literalmente, §2)
G9B                       = DESIGNED — NOT AUTHORIZED
```

| Campo | Valor |
|---|---|
| Carácter | Plan de programa cuya secuencia A–E el autor aprobó **exclusivamente como planificación** (resolución focal de 2026-11-27, §9; véase §2.3). No es el roadmap normativo, no abre ninguna fase, no aprueba ningún incremento y no autoriza nada más allá de lo que el autor autorizó literalmente en el encargo A y en la resolución focal. Las aprobaciones y autorizaciones solo existen donde Git las registra con decisión autoral |
| Encargo | «GeoCeDG — PRE-G9B / GeoCeDG 1.2.3. Encargo A: planificación integral, cierre INTEROP-UX-R1 y diseño de DXF-BATCH», autorizado por el autor el 2026-11-27 (puerta A); este documento cubre §5, §10, §11 y la puerta de decisión §13 A-3. Resolución focal de la puerta A del mismo día («GeoCeDG — PRE-G9B / 1.2.3. Resolución focal de la puerta A — INTEROP-UX-R1 y DXF-BATCH-N0/S0»), §3, §5, §9, §10, §12 y §14 |
| Línea | `ROADMAP-1.2.3`, rama `phase/pre-g9b-maint-roadmap-1-2-3`, worktree `GeoCeDG-wt-maint-roadmap-1-2-3` |
| Base | `5a14f806e29244fe68611d87353620731dac27b3` (árbol `8b8c5a21201b1436883ce32c8b1a019c2e396b33`), descendiente documental del candidato técnico `4d5d1cefbcfa3265cc261437d293adbc0410466d` (árbol `214e273f77f38a68e8f9d09c2d502690280e0e5b`) de `PRE-G9B-MAINT INTEROP-CLOSEOUT-R1` |
| `main` publicado | `main` = `origin/main` = `9547ed7979bb91f1b4eb66a5b7122b5fb59aa35f` (árbol `0244b10ed2d6bd2a27b2b7a6d498565c794fd6f6`) |
| Autoridades leídas | [`AGENTS.md`](../../AGENTS.md), [roadmap](../roadmap/geocedg_roadmap.md), [plan del programa PRE-G9B-MAINT](pre_g9b_maint_program_plan_candidate.md), [resolución P0](../validation/pre_g9b_maint_p0_author_resolution_record.md), [decisiones INTEROP](../validation/pre_g9b_maint_interop_author_decisions.md), [informe CLOSEOUT-R1](../validation/pre_g9b_maint_interop_closeout_r1_report.md), [informe integrado](../validation/pre_g9b_maint_interop_integrated_candidate_report.md), [contrato de empaquetado](../../geocedg/specs/packaging/windows-packaging.md), [`package.yml`](../../packaging/windows/package.yml), [niveles de verificación](../../geocedg/specs/operations/verification-levels.md), [registros de release](../releases/README.md), documentos de [licencias](../licensing/commercial-policy.md) |
| Sin tocar | código, pruebas, selecciones, especificaciones, ADR, contratos de verificación, `package.yml`, versión, guías, `main`, ramas remotas, etiquetas y releases. Solo se crean este documento y una entrada aditiva al final del roadmap |

## 0. Lectura de este plan

1. **Planificado no es autorizado.** Cada incremento de §3 declara su autorización. Solo
   tienen autorización los tres trabajos de la puerta A que el encargo nombra (§2.2), con
   el alcance literal del encargo. B, C, D y E están planificados y no autorizados.
2. **Estado técnico no es estado autoral.** Una verificación aceptada nunca implica
   aprobación, cierre ni permiso de publicación (AGENTS §14 y §8.1).
3. **Sin dependencias artificiales.** Las dependencias estrictas son técnicas o
   contractuales. Las de calendario y calidad de producto se declaran como convenientes y
   nunca se convierten en dependencias matemáticas de G9B (encargo §5).
4. **Identificadores.** Los incrementos de producto conservan la familia
   `PRE-G9B-MAINT-<id>`. Las puertas de la versión se nombran `GEOCEDG-1.2.3-<puerta>`
   (familia nueva, sin colisión con `PRE-G9B-*`, `G9*` ni con los incrementos); sus ramas
   seguirían la convención `release/geocedg-1.2.3-<puerta>` (precedente
   `release/v1.2.1-prep`). Son propuestas de nombre sujetas a la aprobación de este plan.

## 1. Estado de partida comprobado en Git (2026-11-27)

| Identidad | Commit | Árbol | Estado |
|---|---|---|---|
| `main` = `origin/main` | `9547ed7979bb91f1b4eb66a5b7122b5fb59aa35f` | `0244b10ed2d6bd2a27b2b7a6d498565c794fd6f6` | publicado (cierre normativo `PRE-G9B-MAINT-A-N2`, 2026-11-26); el registro versionado de esa publicación no existe todavía (la auditoría local está en el worktree `GeoCeDG-wt-maint-a-n2`, anexo A) |
| `v1.2.2` | etiqueta `7a8e12b8fb6ea2aa2641597ed5918dd90da99edd` sobre `1b54ff95dc1d72e3acef29035b2defd1ed8658e1` | `76f84c1769799a6b1434e0c60fc6aa12ba613f12` | última versión pública ([registro](../releases/v1.2.2.release.json)) |
| INTEROP, candidato integrado verificado R | `002bf8881f3100a30527bbc99b67567a14dedcc1` | `a101e0fe2aa4e0f98f85da83161cd79200a9a5e6` | evidencia de R; no del candidato final |
| INTEROP-CLOSEOUT-R1, candidato final | `4d5d1cefbcfa3265cc261437d293adbc0410466d` | `214e273f77f38a68e8f9d09c2d502690280e0e5b` | `STATIC` `verification-0c2940a4…`, `PHASE PRE-G9B-MAINT-A-DXF1` `452e55ef…`, `PHASE PRE-G9B-MAINT-A-DXF0-RC` `6e141cc3…`, `INTEGRATION` `338b28a6…`, todos `ACCEPTED / COMPLETE` ([informe §11](../validation/pre_g9b_maint_interop_closeout_r1_report.md)) |
| Descendiente documental | `5a14f806e29244fe68611d87353620731dac27b3` | `8b8c5a21201b1436883ce32c8b1a019c2e396b33` | base común de las tres líneas de la puerta A |

`v1.2.2..5a14f806e` contiene 126 commits. `9547ed797..5a14f806e` contiene 53, todos de
INTEROP y de su cierre R1; ninguno está publicado.

## 2. Decisiones autorales de partida y alcance de la puerta A

### 2.1 Smokes y observaciones (encargo §3, literal en el resumen)

- **Smokes de RC, EXP y DXF1: `PASS — AUTHOR REPORTED`** (autor, 2026-11-27).
- Observaciones conservadas:
  1. el gestor de referencias DXF existe y funciona, pero carece de acceso independiente y
     visible en la aplicación;
  2. la ruta 9 del smoke de Classic exige seleccionar `.ggb`, mientras que el comportamiento
     observado permite guardar como `.cedg`; la preservación de referencias es correcta;
  3. se desea un procedimiento automático de importación DXF por lotes (conversión de lo
     compatible, aproximación opcional del resto, referencias para lo no aproximable).
- Decisiones para el procedimiento automático: construcción individual atómica; un fallo
  individual recuperable no interrumpe el resto; **un único paso Undo** para toda la
  importación; Redo coherente de todo el lote; cancelación con rollback completo.
- El encargo A no nombraba el SHA sobre el que se ejecutaron los smokes. La resolución
  focal lo resuelve con la decisión autoral D-UX-2 (§2.3).

### 2.2 Autorizado por el encargo A (y solo eso)

| Trabajo | Autorizado | No autorizado |
|---|---|---|
| `ROADMAP-1.2.3` | formalizar el plan (este documento y su entrada del roadmap) | marcar estados autorales, cambiar versión, publicar |
| `PRE-G9B-MAINT-INTEROP-UX-R1` | acceso visible al gestor de referencias, localización EN/ES, corrección de la ruta 9 de la guía Classic, registro de los tres smokes, precisión documental A-4, comprobación de RX-A1, RX-A2, AX-D6, D-INT-1 y KD-1, pruebas focales, `STATIC + PHASE + INTEGRATION`, candidato congelado e integración local | `FINAL`, push, promoción, segundo gestor, selección de referencias por hit testing, cambios normativos distintos |
| `PRE-G9B-MAINT-A-DXF-BATCH-N0` y `-S0` | caracterización transaccional, contrato candidato, ADR si procede, matriz, prompt candidato; pruebas de caracterización con `STATIC + PHASE` | implementación de DXF-BATCH, cambios en el kernel o en el Undo general, edición de especificaciones existentes |

Fuera de alcance de todo el encargo (§15): implementación productiva de DXF-BATCH;
A-DXF1b; A3; NURBS nativa; DT-1 o DT-2; reparación general de Classic API; optimización
global de teselación; nuevas funciones de G9B; G9C; G9U2; cambios en `geocedg_book`;
publicación de releases; empaquetado comercial; `FINAL`.

Perfiles (encargo §3): `INTERNAL` disponible y no redistribuible; `NC` disponible para la
distribución no comercial autorizada mediante su propia puerta de release; `COMMERCIAL`
con preparación documental y técnica permitida, sin habilitar su construcción ni
distribución.

### 2.3 Resolución focal de la puerta A (autor, 2026-11-27)

Instrucción autoral «GeoCeDG — PRE-G9B / 1.2.3. Resolución focal de la puerta A —
INTEROP-UX-R1 y DXF-BATCH-N0/S0», posterior a la entrega de la puerta A. Se citan
literalmente las decisiones que afectan a este plan; el resto de la resolución pertenece a
las líneas UX y DXF-BATCH.

**Roadmap 1.2.3 (§9):**

> APRUEBO la secuencia general de planificación A–E propuesta para GeoCeDG 1.2.3.
> La aprobación es exclusivamente de planificación.
> No autoriza los incrementos B–E ni G9B.

Elementos que el autor manda mantener (§9, literal):

> * INTEROP-UX-R1 como cierre funcional inmediato.
> * DXF-BATCH-N0/S0 como diseño y caracterización.
> * DXF-BATCH productivo tras adopción normativa.
> * Consolidación de producto.
> * Documentación, guías, licencias y empaquetado.
> * Versión 1.2.3.
> * Perfiles INTERNAL y NC.
> * Perfil COMMERCIAL bloqueado con expediente de requisitos pendientes.
> * Publicación independiente y autoral.
> * G9B diseñado, no autorizado.

**D-123-0 (§9):** «Registrar que D-123-0 queda resuelta como preferencia de publicación
conjunta de INTEROP y UX-R1, una vez aprobados ambos. No se autoriza todavía esa
publicación. La rama integrada debe conservar la trazabilidad de los candidatos
individuales.»

**D-UX-2 (§3), confirmación autoral de los smokes:** «Los tres smokes de RC, EXP y DXF1
fueron ejecutados satisfactoriamente por el autor desde el worktree:
`GeoCeDG-wt-maint-interop-closeout-r1`», con el registro
`RC AUTHOR_SMOKE = PASS — AUTHOR REPORTED`, `EXP AUTHOR_SMOKE = PASS — AUTHOR REPORTED` y
`DXF1 AUTHOR_SMOKE = PASS — AUTHOR REPORTED`; «No inferir un SHA exacto únicamente a partir
del nombre del worktree.» Procedencia reconstruida por el coordinador (hechos, no inferencia
del nombre):

- reflog de ese worktree: `HEAD` en `4d5d1cef` de 09:59:14 a 10:29:51 del 2026-11-27 y en
  `5a14f806e` desde 10:29:51, sin movimientos posteriores;
- última construcción Desktop allí: `geocedg-build-provenance.properties` (copias en
  `build/generated/resources/geocedgProvenance` y `build/resources/main`, escritas el
  2026-11-27 a las 12:30:07/08), SHA-256
  `7d561a4b1bc90edd954c7cb1cd5bbd984b0794bd1c4bd07ded0289af9d3e6b5b`, con
  `repository.commit=5a14f806e29244fe68611d87353620731dac27b3`, `repository.state=CLEAN`,
  `resolution.source=GIT_HEAD`, `application.version=1.2.2`;
- `git diff 4d5d1cef 5a14f806e` solo cambia
  `docs/validation/pre_g9b_maint_interop_closeout_r1_report.md`: fuentes, recursos y entradas
  de build idénticos, equivalencia técnica entre ambos;
- limitación: el fichero solo registra la última construcción; no consta qué sesión de
  construcción usó cada smoke. Cualquier construcción de ese worktree procede de `4d5d1cef`
  o de `5a14f806e`, técnicamente equivalentes. No se repiten los smokes.

**D-UX-3 (§4.1):** autorizado el cambio focal de `tools/agent/workspace-profile-validation.ps1`
con el único objetivo de reconocer el identificador de la acción «Gestionar referencias
DXF…», sin cambiar reglas generales; registrado como modificación autorizada de
infraestructura de verificación (línea UX).

**DB-10 (§5), decisión autoral:** «No se acepta una interpretación que haga que el lote deje
de ser cancelable durante una fase prolongada de creación de construcciones. La regla
aprobada permanece: Si el usuario cancela durante el procesamiento de la importación, se
restaurará íntegramente el estado documental anterior a esa importación.» Y: «No introducir
una fase no cancelable prolongada bajo el estado «Procesando».» La resolución pide además un
modelo transaccional compuesto con preparación fuera del documento activo, confirmación
atómica con punto de linealización y protocolo frente a cancelación concurrente (§5.1),
alternativas medidas si la confirmación no puede ser breve (§5.2) y la resolución del riesgo
B1 de Undo asíncrono tardío (§6).

**Presupuesto por lote (§7.2):** «No convertir automáticamente el umbral sugerido de 40 000
objetos en garantía o límite definitivo de producto. La extrapolación de medidas obtenidas
sobre lotes de hasta 4 000 objetos no demuestra por sí sola seguridad a 40 000.» Este plan
no cita ningún valor de límite.

**Limpieza (§10):** se mantiene el plan (§9 de este documento); no se retira ningún
worktree; se actualiza el inventario (anexo A).

**Estados de salida (§14):** `ROADMAP-1.2.3`: `PLANNING SEQUENCE — AUTHOR APPROVED`
(incrementos productivos posteriores siguen sin autorización); G9B:
`DESIGNED — NOT AUTHORIZED`. Los estados de UX-R1 y DXF-BATCH-N0/S0 se fijan en §3.

No autoriza (§1): implementación productiva de DXF-BATCH, publicación en `main`, etiquetas o
releases, cambio de versión a 1.2.3, packaging, `FINAL`, limpieza física de worktrees ni el
inicio de G9B. Este plan no marca ningún incremento como aprobado ni `PASS`.

## 3. Secuencia A–E

```text
A  cierre y planificación
   INTEROP-CLOSEOUT (cierre + publicación, pendiente)   INTEROP-UX-R1   DXF-BATCH-N0 ∥ DXF-BATCH-S0   ROADMAP-1.2.3
B  implementación DXF-BATCH
   [DXF-BATCH-S0-R3 (solo si el autor elige D-c en DB-25)]
   DXF-BATCH-N0-CLOSEOUT (adopción, tras DB-25) + INTEROP-CLOSEOUT (o dispensa autoral)
   → DXF-BATCH (implementación, verificación, smoke)
C  consolidación de producto
   GEOCEDG-1.2.3-C1 (integración, defectos bloqueantes, regresión, baseline 1.2.3)
D  documentación, licencias y empaquetado
   D1 documentación ∥ D2 revisión legal ∥ D6 expediente comercial
   → D3 versión 1.2.3 → D4 paquetes INTERNAL/NC → D5 smokes empaquetados y actualización desde 1.2.2
E  publicación y puerta G9B
   E1 revisión autoral del release → E2 publicación v1.2.3 → E3 registro de release
   → E4 reconciliación del backlog → E5 expediente de entrada de G9B (sin ejecución)
```

Las flechas son dependencias estrictas salvo donde la tabla de cada incremento las marca
como convenientes. `∥` indica trabajos independientes que pueden avanzar en paralelo en
ramas separadas y sin compartir ficheros.

Estados esperados al terminar la puerta A (encargo §17), conservados como historia:

| Línea | Estado esperado (encargo A) |
|---|---|
| `PRE-G9B-MAINT-INTEROP-UX-R1` | `IMPLEMENTED — VERIFIED CANDIDATE — PENDING AUTHOR SMOKE` |
| `PRE-G9B-MAINT-A-DXF-BATCH-N0/S0` | `NORMATIVE DESIGN AND CHARACTERIZATION CANDIDATE — PENDING AUTHOR REVIEW` |
| `ROADMAP-1.2.3` | `PLANNING CANDIDATE — PENDING AUTHOR APPROVAL` |
| G9B | `DESIGNED — NOT AUTHORIZED` |

Estados de salida de la resolución focal (§14), vigentes:

| Línea | Estado de salida |
|---|---|
| `PRE-G9B-MAINT-INTEROP-UX-R1` | si las verificaciones resultan aceptadas, `CORRECTED — VERIFIED CANDIDATE — PENDING AUTHOR SMOKE` |
| `PRE-G9B-MAINT-A-DXF-BATCH-N0/S0` | `NORMATIVE CANDIDATE — PENDING AUTHOR ADOPTION` si el contrato cumple las cinco decisiones autorales y la evidencia respalda sus garantías; si DB-10, B1 u otra obligación fundamental sigue sin solución demostrada, `NORMATIVE CANDIDATE — BLOCKED ON EXPLICIT ARCHITECTURAL DECISION`. **Estado registrado por la línea en su revisión 3** (`7bbc86615505b88dbda581cba7a136cb36f9e12d`, árbol `e56476fefeaae13da52a895c7037654621c04e26`, `STATIC` `verification-241946f8dbd24066b6def362083a7051`): **`NORMATIVE CANDIDATE — BLOCKED ON EXPLICIT ARCHITECTURAL DECISION`**, con la decisión mínima DB-25; el candidato vigente es el de la rama `phase/pre-g9b-maint-a-dxf-batch-n0-s0`, donde sigue una revisión 4 de correcciones |
| `ROADMAP-1.2.3` | `PLANNING SEQUENCE — AUTHOR APPROVED` (incrementos productivos posteriores siguen sin autorización) |
| G9B | `DESIGNED — NOT AUTHORIZED` |

La aprobación de la secuencia no aprueba ningún incremento ni lo declara `PASS`: B, C, D y E
siguen planificados y no autorizados.

### 3.A Bloque A — cierre y planificación

#### A.0 `PRE-G9B-MAINT-INTEROP-CLOSEOUT` — cierre autoral y publicación de RC-S0, DXF1-S0, RC, EXP y DXF1

Identificador de la operación de cierre autoral; es distinto de la operación técnica
`PRE-G9B-MAINT INTEROP-CLOSEOUT-R1`, que produjo el candidato `4d5d1cef`.

| Campo | Valor |
|---|---|
| Objetivo y capa | Cerrar los cinco incrementos de interoperabilidad (almacén R-c de referencias en el documento, exportación DXF de referencias, aproximación A-DXF1 y sus dos caracterizaciones) y publicarlos. Capas: adaptador de importación/exportación fuera del kernel, documento nativo Desktop, servicio externo de aproximación, con cuatro puntos upstream registrados (`AppD`, `GgbAPID`, `MyXMLioJre`, `Construction`) |
| Dependencias estrictas | Contratos `cedg-reference-store/v1`, `cedg-reference-export/v1` y `dxf-spline-approximation/v1` aprobados ([registro A-N2](../validation/pre_g9b_maint_a_n2_author_approval_record.md)); candidato final `4d5d1cef` verificado |
| Dependencias convenientes | Resolver en `INTEROP-UX-R1` la precisión A-4 y D2 antes del cierre, para cerrar sin observaciones abiertas propias |
| Estado actual | Candidato `AUTHOR-SMOKE-READY`; **`RC`, `EXP` y `DXF1` `AUTHOR_SMOKE = PASS — AUTHOR REPORTED`** (autor, 2026-11-27), ejecutados desde el worktree `GeoCeDG-wt-maint-interop-closeout-r1` (decisión D-UX-2; procedencia y su limitación en §2.3); decisión de cierre `NOT RECORDED`; publicación pendiente, con preferencia autoral por publicarlo junto con UX-R1 una vez aprobados ambos (D-123-0) |
| Autorización | Ninguna para el cierre ni la publicación. Exige autorización expresa sobre SHA y árbol exactos (AGENTS §8.1; [informe R1 §15](../validation/pre_g9b_maint_interop_closeout_r1_report.md)) |
| Criterios de entrada | Al cierre, condiciones del informe R1 §15: smokes (ya comunicados); revisión autoral de los textos RX-A1, RX-A2 (con AR-1/AR-2), AX-D6, D-INT-1 y KD-1; decisión sobre A-4 y, si procede, sobre los riesgos hipotéticos y lagunas de la auditoría; D2; autorización de cierre y publicación |
| Verificación | Ninguna nueva para el contenido técnico ya verificado. Un registro de cierre es un descendiente exclusivamente documental (`STATIC`; ruta de `tools/agent/documentary-descendant.ps1` cuando se cite el resultado técnico de `4d5d1cef`) |
| Smoke | Hecho: RC, EXP y DXF1 `PASS — AUTHOR REPORTED`. No se repiten si UX-R1 no afecta a sus rutas (encargo §6.3) |
| Condiciones de parada | `main` remoto distinto de la base comprobada; candidato que no desciende de `main`; worktrees sucios; cualquier contradicción entre el SHA autorizado y el verificado |
| Entregable | Registro de cierre autoral (fuera de este plan), entrada aditiva del roadmap, publicación por avance rápido no forzado y registro versionado de la publicación |
| Fuera de alcance | Nuevas funciones, A-DXF1b, A3, DT-1, DT-2, `DEBT-INTEROP-TESS-MEM`, `DEBT-INTEROP-CLASSIC-API-SAME-XML` |

#### A.1 `PRE-G9B-MAINT-INTEROP-UX-R1` — accesibilidad del gestor de referencias, localización y ajustes documentales

| Campo | Valor |
|---|---|
| Objetivo y capa | Acción visible `Archivo → Insertar → Gestionar referencias DXF…` que abre el gestor existente sin importar; textos de «Review…» y relacionados con referencias y exportación DXF a los recursos de localización EN/ES existentes; ruta 9 de la guía Classic ajustada al guardado `.cedg`; registro de los tres smokes; precisión documental A-4 (`cedg-reference-store/v1` §7.2 cita `MyXMLioJre` y también interviene `AppD`). Capa: Desktop/frontend, localización y documentación; sin semántica geométrica |
| Dependencias estrictas | Base `5a14f806e` (contiene INTEROP); decisiones de §2.1 |
| Dependencias convenientes | Ninguna con DXF-BATCH: los alcances están separados por ficheros (reglas comunes de la puerta A) |
| Estado actual | Cierre funcional inmediato del programa (resolución focal §9). Candidato técnico `6fc56d059681f7be5794230fc7756c3e079c4e40` (árbol `b5bd537af8139ee0a564ac4103e428d970d09539`) con cabeza documental `0df278b9c82467a082aee78e3f8a96f0cf8983cf`; en corrección bajo la resolución focal (D-UX-1, D-UX-3, D-UX-4a–4e, D-UX-5, correcciones menores), que producirá un nuevo candidato técnico descendiente; worktree `GeoCeDG-wt-maint-interop-ux-r1` |
| Autorización | **Autorizado** por el encargo A §1 y §6, con el alcance literal de §6.1–§6.5, y por la resolución focal §4 para sus correcciones (incluido el cambio focal D-UX-3 del verificador). No autoriza `FINAL`, push, promoción ni el smoke autoral |
| Criterios de entrada | Caracterización previa de acciones, menús y registros existentes para el cambio mínimo (§6.1) |
| Verificación | `STATIC` + `PHASE` aplicable + `INTEGRATION` (encargo §12), con la selección registrada en el verificador canónico; inventarios y pines regenerados con los productores oficiales cuando proceda |
| Smoke | Smoke focal del autor sobre el acceso al gestor (guion entregado por la línea UX). Los tres smokes completos no se repiten automáticamente |
| Condiciones de parada | Encargo §14; en particular, alterar semántica geométrica, crear Undo al abrir la ventana, cambiar identidades o persistencia, o necesitar un segundo gestor |
| Entregable | Candidato exacto (SHA, árbol, recibos), guion del smoke focal, registros de smokes, enmienda A-4 (decisión A-1 del encargo §13) |
| Fuera de alcance | Hit testing de referencias, nuevo sistema de traducciones, cambios de diagnósticos, preferencias o contratos, DXF-BATCH |

#### A.2 `PRE-G9B-MAINT-A-DXF-BATCH-N0` — diseño normativo del procedimiento de importación por lotes

| Campo | Valor |
|---|---|
| Objetivo y capa | Contrato candidato versionado del procedimiento (modelo de lote, entradas, opciones, identidades, clasificación por capacidad de conversión, garantías de conversión exacta, aproximación opcional con `q = 3`, tolerancia AX-D6 y `N_A ≤ 128`, resultado por entidad, informe agregado, límites, interfaz, pruebas y smokes), ADR si la decisión lo requiere, matriz de validación y prompt candidato de implementación. Alcance inicial: entidades `SPLINE` 2D admitidas por la infraestructura vigente. Capa: orquestación fuera del kernel que reutiliza importador, almacén R-c, clasificación, servicio A-DXF1, biblioteca B-spline y persistencia existentes |
| Dependencias estrictas | Contratos aprobados R-c, exportación y A-DXF1; resultados de S0 para la decisión transaccional |
| Dependencias convenientes | Ninguna con UX-R1 |
| Estado actual | `NORMATIVE CANDIDATE — BLOCKED ON EXPLICIT ARCHITECTURAL DECISION` desde la revisión 3 (`7bbc8661`); el candidato vigente es el de la rama `phase/pre-g9b-maint-a-dxf-batch-n0-s0` (worktree `GeoCeDG-wt-maint-dxf-batch-n0-s0`), donde sigue una revisión 4 con correcciones de la revisión independiente. Desbloqueo: decisión mínima DB-25 (arquitectura de la confirmación frente al tamaño del lote: D-a, presupuesto de confirmación `T_COMMIT_MAX` y techo de memoria con límite de objetos medido en la configuración del producto y rechazo de lotes mayores antes de mutar; D-b, confirmación incremental con registro completo de rollback, en tensión con «No publicar construcciones o referencias parciales durante la preparación»; D-c, caracterización focal S0-R3 de la ruta exacta de confirmación a escala). Abiertas además: DB-26 (acuñación de identidades y ruta de confirmación, integrada en DB-25/D-c), DB-6 (rechazo de Redo por presupuesto, excepción a la decisión 4) y DB-27 (mecanismo B1, en adopción). Documentos: contrato `cedg-dxf-batch-import/v1` (`CANDIDATE`), ADR 0046 (`PROPOSED`), informe S0, matriz de validación, hoja de decisiones vigente y prompt candidato (`implementationAuthorized=false`) |
| Autorización | **Autorizado** como diseño y caracterización (encargo §1, §7, §9; resolución focal §1, §5–§8). **No se autoriza implementar DXF-BATCH antes de aprobar su contrato**, ni alterar R-c o Undo hasta su adopción |
| Criterios de entrada | Lectura de los contratos vigentes; enmiendas necesarias escritas como texto propuesto dentro de sus propios documentos (no edita especificaciones existentes) |
| Verificación | `STATIC` |
| Smoke | No aplica (diseño); el contrato define los smokes futuros |
| Condiciones de parada | Encargo §14: contradicción con especificación aprobada, ampliación normativa sustantiva no autorizada, necesidad de modificar kernel o Undo general, identidades inferidas por datos o coordenadas, atomicidad o rollback no garantizables |
| Entregable | Puerta A-2: contrato candidato, ADR cuando corresponda, matriz, diseño de la transacción, propuesta de implementación, prompt canónico candidato, riesgos y condiciones de parada |
| Fuera de alcance | Código productivo, otras entidades DXF, cambios del kernel |

#### A.3 `PRE-G9B-MAINT-A-DXF-BATCH-S0` — caracterización transaccional

| Campo | Valor |
|---|---|
| Objetivo y capa | Caracterizar construcción y confirmación de objetos, transacciones, Undo/Redo, instantáneas, identidades, estado modificado, persistencia, cancelación, restauración ante fallos y concurrencia frente a los invariantes del encargo §8.1, con los casos discriminantes de §8.2. Capa: pruebas y documentación. Es la tarea técnicamente más importante de la puerta A: el contrato R-c mantiene hoy las referencias fuera del Undo ordinario de `Construction` y el autor exige un único Undo/Redo del lote |
| Dependencias estrictas | Base `5a14f806e` |
| Dependencias convenientes | Ninguna |
| Estado actual | Informe de caracterización S0 en la misma rama que A.2, en revisión bajo la resolución focal (§6: evidencia discriminante del riesgo B1; §7.1–§7.3: restauración del estado documental completo, recursos y rendimiento). Evidencia preservada en `artifacts/agent/dxf-batch-s0-evidence/` y, de la caracterización S0-R2 de la revisión 3, en `artifacts/agent/dxf-batch-s0-r2-evidence/` (anexo A.4) |
| Autorización | **Autorizado** como caracterización (encargo §8); no autoriza cambios en los administradores Undo |
| Criterios de entrada | No asumir que una sola llamada a `storeUndoInfo()` resuelve el problema (§8) |
| Verificación | `STATIC` + `PHASE` de caracterización si incorpora pruebas ejecutables (encargo §12) |
| Smoke | No aplica |
| Condiciones de parada | Encargo §14 |
| Entregable | Informe de caracterización S0, con la distinción entre fallos recuperables por entidad y fallos globales; si se requiere ampliar la semántica compartida: contrato afectado, punto mínimo de integración, alternativas, impacto upstream, persistencia, riesgos y pruebas (§8.3), sin implementarlo |
| Fuera de alcance | Implementación, cambios generales de Undo |

#### A.4 `ROADMAP-1.2.3` — este plan

| Campo | Valor |
|---|---|
| Objetivo y capa | Plan integral hasta GeoCeDG 1.2.3 y la puerta G9B; capa documental |
| Dependencias estrictas | Ninguna |
| Dependencias convenientes | Estados de A.1–A.3 en el momento de cada revisión, para mantener al día §3.A y §11 |
| Estado actual | `PLANNING SEQUENCE — AUTHOR APPROVED` (resolución focal §9 y §14; solo planificación); antes, `PLANNING CANDIDATE — PENDING AUTHOR APPROVAL` |
| Criterios de entrada | Encargo A recibido; base `5a14f806e` comprobada en Git; lectura de las autoridades de la cabecera desde disco |
| Autorización | **Autorizado** como planificación documental (encargo §5, §10, §11) |
| Verificación | `STATIC` sobre el commit exacto (§10) |
| Smoke | No aplica |
| Condiciones de parada | Contradicción entre autoridades no resoluble documentalmente; necesidad de cambiar algo distinto del roadmap y de documentos de planificación nuevos |
| Entregable | Este documento y la entrada aditiva del roadmap del 2026-11-27 (puerta A-3) |
| Fuera de alcance | Cualquier cambio de estado autoral, versión, código o empaquetado |

### 3.B Bloque B — implementación DXF-BATCH

#### B.0 `PRE-G9B-MAINT-A-DXF-BATCH-S0-R3` — caracterización focal de la ruta de confirmación a escala (condicional)

| Campo | Valor |
|---|---|
| Objetivo y capa | Solo si el autor elige D-c en DB-25: caracterizar la ruta exacta de confirmación del lote a escala (`E_commit` completo), la acuñación de etiquetas e identidades y la seguridad de hilos de la preparación, con mediciones en la configuración del producto. Capa: pruebas y documentación, sin código productivo |
| Dependencias estrictas | Decisión autoral DB-25 con la opción D-c; candidato DXF-BATCH-N0/S0 vigente |
| Dependencias convenientes | Revisión 4 de DXF-BATCH-N0/S0 confirmada en la rama de la línea |
| Estado actual | Planificado y condicional; no existe si el autor no elige D-c |
| Autorización | **No autorizado.** Incremento nuevo de caracterización que necesita autorización propia |
| Criterios de entrada | Encargo autoral expreso con base exacta y clase de verificación congelada |
| Verificación | `STATIC` + `PHASE` de caracterización registrada, si incorpora pruebas ejecutables |
| Smoke | No aplica |
| Condiciones de parada | Necesidad de código productivo, de cambios del kernel o del Undo general, o de decidir entre alternativas arquitectónicas no elegidas por el autor |
| Entregable | Informe S0-R3 con evidencia preservada y hashes |
| Fuera de alcance | Implementación de DXF-BATCH, adopción del contrato |

#### B.1 `PRE-G9B-MAINT-A-DXF-BATCH-N0-CLOSEOUT` — cierre normativo (adopción autoral)

Identificador de la operación de adopción; es distinto del diseño `PRE-G9B-MAINT-A-DXF-BATCH-N0`
(A.2), que produce el candidato que aquí se adopta (precedente: rama
`phase/pre-g9b-maint-a-n2-closeout` del cierre normativo de A-N2).

| Campo | Valor |
|---|---|
| Objetivo y capa | Adopción autoral expresa del conjunto normativo de DXF-BATCH y aplicación de sus enmiendas a las especificaciones afectadas como enmiendas fechadas, con el precedente del cierre normativo de A-N2. Capa normativa |
| Dependencias estrictas | Entregables A.2 y A.3 en su versión corregida; revisión del agente revisor independiente (encargo §4). En la medida en que la adopción enmiende o se apoye en textos de `dxf-spline-approximation/v1` que siguen `PENDING AUTHOR REVIEW` (enmiendas AX-D6, D-INT-1 y KD-1, cabecera de la especificación), la revisión autoral de esos textos, normalmente en A.0, o una dispensa autoral expresa. **Decisión autoral DB-25** y, si el autor elige D-c, la evidencia de B.0 (`PRE-G9B-MAINT-A-DXF-BATCH-S0-R3`) |
| Dependencias convenientes | A.0 publicado, para que el cierre normativo parta de un `main` que ya contenga R-c, EXP y A-DXF1 |
| Estado actual | Planificado; bloqueado mientras el candidato siga `BLOCKED ON EXPLICIT ARCHITECTURAL DECISION` |
| Autorización | **No autorizado.** El autor aprobará expresamente la normativa antes del código (§13 A-2) |
| Criterios de entrada | Decisión autoral sobre el conjunto completo de adopción: (1) contrato `cedg-dxf-batch-import/v1` (DB-1); (2) todas las enmiendas del anexo A vigente del contrato (en la revisión inicial: B-RC-1, nuevo §7.3 de `cedg-reference-store/v1` con el paso Undo del lote, y B-RC-2 a B-RC-6, B-ADR44-1, B-IMP-1, B-IMP-2, B-AX-1 y B-EXP-1); la enmienda R-c, delimitada como parte de una transacción documental compuesta (resolución focal §7), es **prerrequisito estricto** de la implementación (B.2), porque R-c §7 mantiene hoy las referencias fuera de Undo/Redo; (3) ADR 0046; (4) las decisiones de la hoja de decisiones vigente, en particular la política provisional de recursos por lote sustentada por mediciones (DB-12, sin convertir umbrales sugeridos en límite de producto, resolución focal §7.2), la cancelación conforme a la decisión autoral DB-10 de la resolución focal (cancelable mientras la importación se presente en curso, con rollback completo) y la clase de verificación congelada (DB-18); (5) la resolución demostrada del riesgo B1 de Undo asíncrono tardío (resolución focal §6; mecanismo DB-27) o, si no se demuestra, la decisión arquitectónica explícita que pida el candidato bloqueado; (6) **criterio estricto: la decisión autoral DB-25** sobre la arquitectura de la confirmación frente al tamaño del lote y, si el autor elige D-c, la evidencia S0-R3 de B.0; (7) las decisiones abiertas DB-26 (acuñación de identidades y ruta de confirmación, integrada en DB-25/D-c) y DB-6 (rechazo de Redo por presupuesto, excepción a la decisión autoral 4). Si S0 hubiera demostrado la necesidad de ampliar la semántica compartida del kernel o del Undo, decisión autoral específica sobre esa ampliación |
| Verificación | `STATIC` (clase `DOCUMENTATION_STATUS_ONLY`) |
| Smoke | No aplica |
| Condiciones de parada | Cambio normativo no cubierto por la decisión autoral; conflicto con R-c §7 o con el Undo ordinario sin decisión; adopción que dependa de textos AX-D6, D-INT-1 o KD-1 no revisados ni dispensados |
| Entregable | Registro de aprobación, especificaciones enmendadas, prompt canónico autorizado en su propio commit, clase de verificación congelada |
| Fuera de alcance | Código |

#### B.2 `PRE-G9B-MAINT-A-DXF-BATCH` — implementación, verificación y smoke

| Campo | Valor |
|---|---|
| Objetivo y capa | Implementar el procedimiento «referencias y construcciones automáticas» manteniendo el procedimiento manual: lectura con el importador vigente, admisión R-c, clasificación, conversión exacta de lo compatible, aproximación opcional parametrizable, conservación como referencia de lo no aproximable, resultado consolidado; transacción del lote con atomicidad individual, continuación ante fallos recuperables, un Undo y un Redo únicos, rollback completo ante cancelación o fallo global. Capa: orquestación y Desktop fuera del kernel; cualquier toque compartido, solo el aprobado en B.1 |
| Dependencias estrictas | B.1 aprobado, incluida la enmienda R-c del anexo A (B-RC-1 a B-RC-6); cierre autoral de A.0 (INTEROP), porque DXF-BATCH se construye sobre código RC, EXP y DXF1 aún no aprobado y compone los textos AX-D6, D-INT-1 y KD-1 pendientes de revisión autoral, o una dispensa autoral expresa de esa dependencia; prompt canónico autorizado; base exacta nombrada por el autor |
| Dependencias convenientes | A.1 integrado (mismo menú Archivo → Insertar y mismo gestor) para evitar conflictos de ficheros; A.0 publicado en `main` |
| Estado actual | Planificado |
| Autorización | **No autorizado** |
| Criterios de entrada | `VERIFICATION_CLASS` congelada por declaración autoral expresa antes de la implementación (`verification-levels.md` §12.8; decisión DB-18, que recomienda `INTEGRATED_PHASE`); selección `PHASE` registrada (inventario JUnit y registro), porque el perfil `DEV` no es evidencia ejecutable |
| Verificación | Según la clase congelada; con la recomendación de DB-18, `INTEGRATED_PHASE` = `STATIC` + `PHASE PRE-G9B-MAINT-A-DXF-BATCH` + `INTEGRATION`, con la cobertura de integración nombrada en el plan congelado (pruebas BT-9, BT-27, BT-33 y BT-35 a BT-37 que DB-18 asocia a los riesgos del gestor de Undo). `FINAL` no se propone y solo cabe con autorización expresa |
| Smoke | Smoke autoral con los guiones del contrato adoptado (DB-18), incluida la cancelación durante el procesamiento con restauración íntegra del estado anterior (decisión autoral DB-10) |
| Condiciones de parada | Las del prompt y del encargo §14; en particular, pérdida de persistencia o trazabilidad, rollback no garantizado, identidades inferidas, segundo DAG o evaluadores duplicados. Cualquier necesidad de tocar ficheros heredados o compartidos de Undo o del kernel no aprobada en B.1 es condición de parada: produce una `VERIFICATION_ESCALATION_REQUEST` y espera al autor |
| Entregable | Candidato verificado, informe, guion de smoke y registro de decisiones; integración posterior en C1 |
| Fuera de alcance | Entidades DXF distintas de `SPLINE` 2D, A-DXF1b, A3, NURBS nativa, actualización dinámica de aproximaciones |

### 3.C Bloque C — consolidación de producto

#### C.1 `GEOCEDG-1.2.3-C1` — integración y baseline de GeoCeDG 1.2.3

| Campo | Valor |
|---|---|
| Objetivo y capa | Integrar en una rama de consolidación los incrementos aprobados por el autor (como mínimo A.0 y A.1; B.2 solo si el autor decide incluirlo en 1.2.3), resolver los defectos bloqueantes que aparezcan, ejecutar la regresión de serialización, persistencia, Undo/Redo y compatibilidad con documentos 1.2.2 y fijar el candidato funcional de 1.2.3. Capa: integración; sin semántica nueva |
| Dependencias estrictas | Cierre autoral de cada incremento que se integre; selección autoral del contenido de 1.2.3 |
| Dependencias convenientes | Publicación previa de A.0 y A.1 en `main`, para que C1 parta de una base publicada |
| Estado actual | Planificado |
| Autorización | **No autorizado** |
| Criterios de entrada | Lista cerrada del contenido de 1.2.3 decidida por el autor (decisión D-123-1, §11) |
| Verificación | `STATIC` + `PHASE` de cada incremento integrado cuyo perímetro cambie (precedente INTEROP: las selecciones con comodines absorben clases posteriores, por lo que el candidato integrado repite todas las `PHASE` afectadas) + `INTEGRATION`. `FINAL` no se ejecuta salvo autorización expresa (§7.4) |
| Smoke | Smoke autoral de regresión del candidato funcional, con los modelos del autor y documentos guardados por 1.2.2 |
| Condiciones de parada | Regresión en documentos 1.2.2; cambio de serialización sin migración; defecto de producto no resuelto en una verificación obligatoria |
| Entregable | Candidato funcional de 1.2.3 (SHA, árbol, recibos) e informe de consolidación |
| Fuera de alcance | Funciones no aprobadas, cambio de versión (D3) |

### 3.D Bloque D — documentación, licencias y empaquetado

#### D.1 `GEOCEDG-1.2.3-D1` — guías oficiales EN/ES, ayuda integrada, ejemplos y límites conocidos

| Campo | Valor |
|---|---|
| Objetivo y capa | Guías [EN](../user/geocedg_user_guide_en.md) y [ES](../user/geocedg_user_guide_es.md) con estructura idéntica, índice [estable](../user/geocedg_user_guide.md), ayuda integrada (Ayuda → Guía de usuario, por idioma) y textos contextuales; sección de límites conocidos de 1.2.3 (al menos: `DEBT-INTEROP-TESS-MEM` y el margen de C-4, lectores 1.2.2 y anteriores que no conservan referencias ni abren `BSpline`, envolvente experimental AutoCAD 2026 de la exportación de referencias, `ESTIMATED` sin garantía certificada). Ejemplos previstos, idénticos en EN y ES: importación de referencias DXF y su gestión desde `Archivo → Insertar → Gestionar referencias DXF…` (renombrar, ocultar, mostrar, eliminar, detalles); guardar y reabrir un documento con referencias; exportación DXF de referencias con sus avisos; conversión exacta y aproximación A-DXF1 con la tolerancia propuesta editable; y, solo si el autor incluye DXF-BATCH en 1.2.3 (D-123-1), la importación por lotes con su informe por entidad y su Undo único. Ayuda integrada prevista: textos contextuales y de diálogo localizados de la acción nueva y de los diálogos DXF, y entradas de la guía enlazadas desde la ayuda. Un archivo DXF de ejemplo distribuido con el producto solo si el autor lo decide, con procedencia y derechos revisados en D.2. Capa: documentación y recursos |
| Dependencias estrictas | C.1 (comportamiento final del producto) |
| Dependencias convenientes | Puede prepararse en paralelo con D.2 y D.6 |
| Estado actual | Planificado. Las guías vigentes declaran 1.2.2 y ya documentan INTEROP en el candidato (`docs/user/*` cambia en `9547ed797..5a14f806e`) |
| Autorización | **No autorizado** |
| Criterios de entrada | `GUIDE_IMPACT` declarado por cada incremento integrado |
| Verificación | `STATIC` (diagnósticos de documentación y estructura de guías); `PHASE` de las pruebas de guía si cambian sus pines |
| Smoke | Revisión autoral de las guías y de la ayuda en el producto |
| Condiciones de parada | Afirmaciones de capacidad no verificadas; divergencia EN/ES |
| Entregable | Guías y ayuda coherentes con el candidato funcional |
| Fuera de alcance | El libro `geocedg_book` |

#### D.2 `GEOCEDG-1.2.3-D2` — revisión legal y de composición de recursos

| Campo | Valor |
|---|---|
| Objetivo y capa | Revisión fresca de la composición del candidato frente a la composición auditada de PROFILE NC (AGENTS §7: la redistribución pública es una puerta de release con auditoría fresca). Hechos: entre `v1.2.2` y `5a14f806e` no cambian ficheros de build ni de dependencias, `LICENSES/`, `NOTICE.md`, `THIRD_PARTY.md`, `packaging/` ni `tools/release/`; sí cambian `assets-manifest.yml` (+36 líneas: tres iconos SVG propios de U2-R1) y los ficheros de idioma heredados `command*.properties` (+2 líneas cada uno) y `menu*.properties` (+5/−1 cada uno) con cadenas escritas por GeoCeDG; UX-R1 añadirá más cadenas a los recursos de localización. Capa: licencias y procedencia; solo hechos y preguntas, sin conclusiones jurídicas |
| Dependencias estrictas | C.1 (composición candidata); SBOM y manifiesto de construcción de D.4 para la confirmación final |
| Dependencias convenientes | En paralelo con D.1 |
| Estado actual | Planificado |
| Autorización | **No autorizado** |
| Criterios de entrada | Composición candidata congelada |
| Verificación | `STATIC` (contratos estáticos de licencias y activos); `PACKAGING` con artefactos en D.4. Antes, reparar o volver a fijar con autorización el pin de `assets-manifest.yml` que rechaza `infra.static-semantic` de `INFRA_UNIT` (deuda preexistente, §5) si se requiere `INFRA_UNIT` |
| Smoke | No aplica |
| Condiciones de parada | Licencia de un componente nuevo o modificado no aclarada (AGENTS §16); clase de licencia de cadenas GeoCeDG en ficheros de idioma heredados sin disposición registrada |
| Entregable | Informe factual de delta de composición y preguntas abiertas para revisión humana o profesional |
| Fuera de alcance | Contacto con titulares, negociación, conclusiones jurídicas, perfil `COMMERCIAL` |

#### D.3 `GEOCEDG-1.2.3-D3` — cambio a la versión 1.2.3 y fecha de versión

| Campo | Valor |
|---|---|
| Objetivo y capa | Cambiar la única autoridad de versión (`application.version` y `application.version_date` de `packaging/windows/package.yml`) y los pines que dependen de ella, con el precedente exacto de `4267cff35` (1.2.1): `package.yml`; pin `packaging.source-authority` de `verification-static-contracts.json` y pin `static_contracts` de `verification-registry.json`; las cuatro pruebas Desktop que fijan la versión vigente (`GeoCeDGProfileTest`, `PreG9BP0PresentationThemeTest`, `PreG9BP1PublicSurfaceTest`, `PreG9BR6PlusGProductMetadataTest`); las referencias de versión vigente del índice y de las guías EN/ES. Capa: metadatos de producto |
| Dependencias estrictas | C.1 congelado; fecha de versión designada por el autor (no se calcula de reloj, commit ni etiqueta) |
| Dependencias convenientes | D.1 cerrado para no reeditar guías dos veces |
| Estado actual | Planificado; versión vigente `1.2.2`, fecha `2026-11-22` |
| Autorización | **No autorizado** (encargo §10 y §12: no cambiar todavía la versión) |
| Criterios de entrada | Decisión autoral de versión y fecha (D-123-2, §11) |
| Verificación | `STATIC` + `PHASE` de las selecciones que contienen las pruebas de versión + `PACKAGING` de contratos |
| Smoke | About y título de ventana muestran `GeoCeDG 1.2.3` y la fecha designada (cubierto por D.5) |
| Condiciones de parada | Mención histórica de 1.2.2 alterada (especificaciones, pruebas `PreG9BMaintADxf0RcS0*`, párrafos de compatibilidad de las guías que describen lectores 1.2.2); `upgrade_uuid`, esquema o perfiles modificados |
| Entregable | Commit de versión con diff mínimo, sin cambios de geometría, algoritmos, serialización ni dependencias |
| Fuera de alcance | Cambiar versiones históricas publicadas o sus registros |

#### D.4 `GEOCEDG-1.2.3-D4` — paquetes INTERNAL y NC y verificación de ZIP, MSI y EXE

| Campo | Valor |
|---|---|
| Objetivo y capa | Construir con `tools/release/build-windows-package.ps1` el conjunto `INTERNAL` (por defecto) y, con `-DistributionProfile NC`, el conjunto NC (app-image, ZIP, MSI y EXE Windows x64, bundle legal, notice del perfil, SBOM, manifiesto, registro de distribución instalado) desde el candidato limpio; verificar artefactos. Capa: empaquetado y release |
| Dependencias estrictas | D.3; D.2 con resultado factual sin preguntas bloqueantes; toolchain de `package.yml` (Java 25 `jpackage`, WiX 5.0.2 con extensiones Util/UI 5.0.2) |
| Dependencias convenientes | Ninguna |
| Estado actual | Planificado |
| Autorización | **No autorizado** (encargo §12: no crear paquetes todavía). Construir un paquete no es publicarlo |
| Criterios de entrada | Worktree limpio en el candidato exacto; ruta corta para WiX (precedente: unidad sustituida `subst`, construcción desde ella y verificación desde la ruta real) |
| Verificación | `PACKAGING` con `-CheckToolchain -VerifyPackagingArtifacts -PackagingArtifactRoot <ruta real>` para cada perfil construido; `STATIC` del candidato |
| Smoke | En D.5 |
| Condiciones de parada | `COMMERCIAL` solicitado (falla cerrado por contrato y es condición de parada del encargo); discrepancia de digest, marcador, notice o registro de distribución |
| Entregable | Conjuntos de artefactos con `SHA256SUMS.txt`, ignorados por Git, e informe de verificación |
| Fuera de alcance | Perfil `COMMERCIAL`, publicación, firma de código |

#### D.5 `GEOCEDG-1.2.3-D5` — smoke de la aplicación empaquetada y actualización desde 1.2.2

| Campo | Valor |
|---|---|
| Objetivo y capa | Smoke técnico del ejecutable empaquetado real (precedente: agente Java por `JAVA_TOOL_OPTIONS` sobre `GeoCeDG.exe` sin modificar) y prueba de actualización desde 1.2.2: instalar el MSI o EXE NC de 1.2.2 publicado, abrir y guardar documentos, actualizar con el de 1.2.3 (mismo `upgrade_uuid`), comprobar versión, asociación `.cedg`, apertura de los documentos 1.2.2 y conservación de preferencias. Capa: release |
| Dependencias estrictas | D.4 |
| Dependencias convenientes | Entorno aislado para la instalación |
| Estado actual | Planificado. Hecho: los instaladores de 1.2.2 no se han instalado en esta estación, y el MSI comparte código de actualización con la instalación del autor (por eso los smokes anteriores no instalaron) |
| Autorización | **No autorizado** |
| Criterios de entrada | Decisión autoral sobre dónde se ejecuta la prueba de actualización (equipo del autor, máquina virtual o sandbox) (D-123-4, §11) |
| Verificación | Evidencia del smoke con hashes de la app-image antes y después; no es un perfil del verificador |
| Smoke | Smoke autoral del paquete NC instalado |
| Condiciones de parada | Pérdida de documentos o preferencias del autor; actualización que deja dos instalaciones; asociación rota |
| Entregable | Informe de smoke empaquetado y de actualización |
| Fuera de alcance | Desinstalación de la instalación real del autor sin su decisión |

#### D.6 `GEOCEDG-1.2.3-D6` — expediente comercial actualizado, sin habilitar el perfil

| Campo | Valor |
|---|---|
| Objetivo y capa | Actualizar la matriz de condiciones pendientes de `COMMERCIAL` (§8.2) con la composición de 1.2.3; capa de licencias, solo hechos y preguntas |
| Dependencias estrictas | D.2 |
| Dependencias convenientes | D.4, para citar el SBOM y el manifiesto de construcción reales de 1.2.3 |
| Estado actual | Planificado; matriz inicial en §8.2 |
| Autorización | Preparación documental permitida por el encargo (§3, §10.3); **sin** contacto con titulares, negociación ni habilitación |
| Criterios de entrada | Informe factual de D.2 disponible; ninguna autorización de contacto implícita |
| Verificación | `STATIC` |
| Smoke | No aplica |
| Condiciones de parada | Cualquier paso que requiera habilitar el perfil comercial (encargo §14); necesidad de formular una conclusión jurídica |
| Entregable | Matriz actualizada |
| Fuera de alcance | Contactos (`templates/` siguen sin enviar), conclusiones jurídicas, empaquetado comercial |

### 3.E Bloque E — publicación y puerta G9B

#### E.1 `GEOCEDG-1.2.3-E1` — revisión y aprobación autoral del release

| Campo | Valor |
|---|---|
| Objetivo y capa | Expediente de revisión del candidato de release (identidades, recibos, paquetes, digests, revisión legal, smokes, límites) y decisión autoral de aprobación; decisión expresa sobre `FINAL` (§7.4). Capa: release y gobernanza |
| Dependencias estrictas | C.1, D.1–D.5 |
| Dependencias convenientes | D.6 cerrado, para que el expediente muestre el estado comercial vigente |
| Estado actual | Planificado |
| Autorización | **No autorizado** |
| Criterios de entrada | Candidato de release exacto (SHA y árbol) con sus verificaciones aceptadas, paquetes verificados y smokes de D.5 informados; decisión autoral sobre `FINAL` (D-123-3) registrada antes de congelar si se autoriza |
| Verificación | Las ya obtenidas sobre los commits exactos; un descendiente documental solo con `STATIC`; `FINAL` solo si el autor lo autoriza |
| Smoke | Revisión autoral del paquete NC instalado (resultado de D.5); no se repiten smokes sin causa |
| Condiciones de parada | Excepción de verificación no decidida expresamente para 1.2.3; discrepancia entre el candidato revisado y el empaquetado |
| Entregable | Registro de aprobación autoral (patrón `geocedg_1_2_2_author_approval_record.md`) |
| Fuera de alcance | Publicación (E.2) |

#### E.2 `GEOCEDG-1.2.3-E2` — publicación de `v1.2.3`

| Campo | Valor |
|---|---|
| Objetivo y capa | Avance rápido no forzado de `main` al commit aprobado, etiqueta anotada `v1.2.3` y release de GitHub con los paquetes NC, sumas, manifiesto, SBOM, inventario y notice NC (procedimiento AGENTS §8.1). Capa: release |
| Dependencias estrictas | E.1 y autorización autoral expresa de publicación que nombre commit y árbol exactos |
| Dependencias convenientes | Limpieza 2 (§9.2) aplazada hasta después de E.2, para conservar candidatos y artefactos |
| Estado actual | Planificado |
| Autorización | **No autorizado** (encargo §15: publicación de releases fuera de alcance) |
| Criterios de entrada | `main` remoto leído y reconciliado; candidato descendiente de `main`; worktrees del candidato y de `main` limpios; paquetes locales con `SHA256SUMS.txt` comprobados |
| Verificación | Lectura del `main` remoto antes y después; comparación de digests publicados con los locales; ningún perfil de aceptación nuevo |
| Smoke | No aplica (el smoke del paquete es D.5) |
| Condiciones de parada | Remoto distinto de la base comprobada; rechazo del servidor (se registra la respuesta exacta y se detiene) |
| Entregable | Publicación y auditoría de publicación |
| Fuera de alcance | Contactos externos, perfil comercial |

#### E.3 `GEOCEDG-1.2.3-E3` — registro de release

| Campo | Valor |
|---|---|
| Objetivo y capa | `docs/releases/v1.2.3.release.json` conforme al esquema del puente del libro, con contraste con GitHub, verificación del commit publicado, evidencia heredada y límites; entrada aditiva del roadmap y filas de cabecera. Capa documental |
| Dependencias estrictas | E.2 (el registro nombra el objeto de la etiqueta) |
| Dependencias convenientes | Ninguna |
| Estado actual | Planificado |
| Autorización | **No autorizado** |
| Criterios de entrada | Etiqueta y release publicadas y contrastadas con GitHub |
| Verificación | `STATIC` |
| Smoke | No aplica |
| Condiciones de parada | Registro que contradiga Git (identidad de etiqueta, commit, árbol o digests) |
| Entregable | Registro de release y entrada del roadmap |
| Fuera de alcance | Editar registros de releases anteriores; decidir la baseline del libro |

#### E.4 `GEOCEDG-1.2.3-E4` — reconciliación del backlog

| Campo | Valor |
|---|---|
| Objetivo y capa | Reconciliar §5 tras la publicación: qué se cerró, qué pasa a la línea siguiente y qué queda diferido, con decisión autoral. Capa documental |
| Dependencias estrictas | E.2 |
| Dependencias convenientes | E.3 |
| Estado actual | Planificado |
| Autorización | **No autorizado** |
| Criterios de entrada | Estado publicado de 1.2.3 y registros de cierre de los incrementos incluidos |
| Verificación | `STATIC` |
| Smoke | No aplica |
| Condiciones de parada | Reclasificar como autorizado un elemento sin decisión autoral |
| Entregable | Tabla de backlog reconciliada y propuesta de la siguiente línea |
| Fuera de alcance | Autorizar incrementos |

#### E.5 `G9B-ENTRY-DOSSIER` — expediente de entrada de G9B (sin ejecución)

| Campo | Valor |
|---|---|
| Objetivo y capa | Expediente documental descrito en §6.1; no es una fase de G9B ni la inicia. Capa documental |
| Dependencias estrictas | Ninguna técnica: la única dependencia semántica de G9B es la del roadmap (§6) y el expediente solo la comprueba |
| Dependencias convenientes | E.4 (orden de ejecución elegible por el autor, no dependencia) |
| Estado actual | Planificado |
| Autorización | **No autorizado** |
| Criterios de entrada | Encargo autoral expreso para preparar el expediente |
| Verificación | `STATIC` |
| Smoke | No aplica |
| Condiciones de parada | Cualquier paso que ejecute G9B, seleccione un slice o cree un prompt autorizado (encargo §14) |
| Entregable | Expediente de entrada con las preguntas para el autor |
| Fuera de alcance | Implementación, selección `PHASE`, G9C, G9U2 |

## 4. Publicación de INTEROP y de UX-R1

**D-123-0 resuelta como preferencia (resolución focal §9):** publicación conjunta de INTEROP
y UX-R1, una vez aprobados ambos. Interpretación del coordinador, no texto del autor: esa
preferencia corresponde a la opción P-2 de la tabla, o a P-3 si el autor añade la
planificación. **La publicación no está autorizada todavía.** La rama integrada debe
conservar la trazabilidad de los candidatos individuales: los commits de cada candidato
(INTEROP `4d5d1cef` y su descendiente `5a14f806e`; el candidato técnico de UX-R1 vigente y
sus descendientes documentales) se incorporan sin reescribir ni rebasar, por avance rápido
o por fusión `--no-ff`, de modo que cada identidad verificada siga siendo un commit
alcanzable del historial publicado. La integración local de prueba de la puerta A
(`integration/pre-g9b-maint-gate-a`, anexo A) sigue ese patrón con fusiones `--no-ff`.

Hechos:

- las tres ramas de la puerta A descienden de `5a14f806e`, que contiene todo INTEROP y su
  cierre R1; publicar cualquiera de ellas publica también INTEROP;
- un avance rápido de `main` exige que `main` sea antecesor del candidato;
- el registro de cierre autoral de INTEROP no existe aún; el de UX-R1 tampoco;
- este plan, el cierre de INTEROP y el de UX-R1 añaden entradas al final del roadmap. Dos
  ramas que añaden al final del mismo fichero chocan al fusionarse: la resolución debe
  conservar los bytes de ambas entradas en orden de fecha (el fichero es `i/mixed`, sin EOL
  final; la cola es LF).

| Opción | Secuencia | Consecuencias |
|---|---|---|
| P-1, secuencial | cierre autoral de INTEROP en un descendiente documental de `5a14f806e` y publicación; después, cierre de UX-R1 sobre una integración que fusione (`--no-ff`) ese cierre con el candidato UX-R1, y segunda publicación | dos autorizaciones de SHA exacto; INTEROP llega antes a `main`; el candidato UX-R1 publicado no es el verificado si la fusión cambia el árbol, por lo que requiere su verificación de integración o un descendiente exclusivamente documental |
| P-2, conjunta | el autor cierra INTEROP y UX-R1 a la vez; un único descendiente documental del candidato UX-R1 registra ambas decisiones; una sola publicación | una autorización; el árbol publicado es el verificado de UX-R1 más documentación; INTEROP espera al smoke focal de UX-R1 |
| P-3, conjunta con planificación | como P-2, añadiendo la fusión de esta rama de planificación en el descendiente documental | una sola publicación con roadmap y plan; requiere resolver la colisión del final del roadmap |

La tabla se conserva como análisis; la preferencia autoral es la publicación conjunta. La
publicación exigirá autorización autoral expresa sobre SHA y árbol exactos. Ninguna opción
autoriza `FINAL`, etiquetas ni releases.

## 5. Backlog previo a G9B: reconciliación (§5.2 del encargo)

Clases: **DC** deuda conocida; **MO** mantenimiento opcional; **DE** dependencia estricta;
**FF** función futura; **BR** bloqueo real. «En 1.2.3» indica si el elemento entra en el
contenido planificado de la versión; **ninguno queda autorizado por este plan**.

| Elemento | Clase | Fuente | En 1.2.3 | Observación |
|---|---|---|---|---|
| `MAINT-B2` (B2-F1, autoridad rica huérfana tras redefinir) | MO | [plan PRE-G9B-MAINT](pre_g9b_maint_program_plan_candidate.md) §2; N1 adoptada (roadmap 2026-11-24) | no | corrige la limitación residual «redefinición deja la autoridad sin lector» de 1.2.2; B2-F2 rechazada por el autor |
| `MAINT-B1-S0` y `MAINT-B1a` (subtotal del total condicionado) | DC | resolución P0 (D-B-1b pendiente) | no | requiere decisión D-B-1b; cubre el coste de ≈4,6–6,5 s de 1.2.2 |
| `MAINT-I2G0` (barrera basada en el riesgo) | MO | resolución P0 (D-I2G: caracterización) | no | precede a S1 |
| `MAINT-S0` (caracterización de sustitución) | MO | plan PRE-G9B-MAINT §2–§4 | no | puerta de S1 y S2 |
| `MAINT-S1`, `MAINT-N3`, `MAINT-S2` (sustitución explícita) | FF | plan PRE-G9B-MAINT §2–§4 | no | S2 es el objetivo funcional principal del bloque C del programa |
| `MAINT-F8` (F8-S0, F8-min) | MO | resolución P0 (D-F8: caracterización) | no | F8-min solo si F8-S0 confirma |
| `MAINT-PERF-O2a` | MO | plan PRE-G9B-MAINT §2 | no | relacionado con D-V6 (≈0,9–1,1 s) y coste de `Intersect` |
| Admisión T-A | FF | resolución P0 (D-B-1c) | no | diferida hasta validar B5a |
| `MAINT-B5b` | FF | resolución P0 (D-B-1d) | no | — |
| Política de aislamiento B3 | DC | plan PRE-G9B-MAINT §2 | no | coste `Intersect` ≈0,55–0,75 s aceptado como límite |
| B4 (pieza de deslizador posicional) | DC | [evidencia de cierre 1.2.2](../validation/geocedg_1_2_2_closing_evidence.md) §5 | no | sin incremento propio; limitación declarada |
| `MAINT-A3` (exportación DXF `SPLINE` de construcciones) | FF | registro A-N2; plan operativo INTEROP | no | nunca en paralelo con EXP (mismos ficheros) |
| `MAINT-A-DXF1b` (cota global certificada; `B_DEPTH_MAX`, `B_WORK_MAX`) | FF | AD-3; registro A-N2 | no | tras DXF1 |
| `MAINT-A-R` (NURBS semántica nativa) | FF | plan PRE-G9B-MAINT §2 y §7 | no | diseñada, no autorizada |
| `MAINT-A4`, `A5`, `A7` | FF | plan PRE-G9B-MAINT §2 | no | — |
| DT-1 (exponentes de la exportación DXF ordinaria) | DC | registro A-N2; roadmap 2026-11-26 | no | — |
| DT-2 (spline cerrada reescrita por AutoCAD con `70 = 15`) | DC | registro A-N2; roadmap 2026-11-26 | no | — |
| `DEBT-INTEROP-TESS-MEM` | DC | AD-1, AD-5 | no (se documenta como límite en D.1) | margen de C-4 de unos 40 MiB; depende de JDK, recolector y corpus |
| `DEBT-INTEROP-CLASSIC-API-SAME-XML` | DC | AD-6 | no | referencias conservadas, nunca perdidas |
| A-4 (`cedg-reference-store/v1` §7.2 omite `AppD`) | DC | informe R1 §10 | sí, en UX-R1 | precisión documental autorizada (encargo §6.4) |
| D2 (cadenas «Review…» y avisos en inglés) | DC | informe R1 §13 | sí, en UX-R1 | encargo §6.2 |
| Riesgos hipotéticos de la auditoría R1 (C-3, M-2, M-3, M-4, A-2, A-3) y lagunas de cobertura | DC | [informe R1 §10](../validation/pre_g9b_maint_interop_closeout_r1_report.md); [auditoría](../validation/pre_g9b_maint_interop_upstream_audit_report.md) | no | sin defecto demostrado; M-4 solo con presupuestos administrativos de unos 2 GiB |
| AR-2 (falsos positivos 2/50 de C2) | DC | AD-5; enmienda RX-A2 | no | alternativas registradas sin implementar |
| Etiquetado `b_{1}`/`b_{2}` observado en EXP | DC | informe integrado §12 | no | no investigado |
| Constantes de A-DXF1 y conformidad externa provisionales; `κ_max = 2^16` candidato; BS-8, BS-11, BS-24, AP-2 | DC | AD-3; roadmap 2026-11-24 y 2026-11-25 | no | — |
| Importación DXF fuera del subconjunto 2D aprobado; otras entidades para el lote | FF | plan PRE-G9B-MAINT §7; encargo §7 | no | requieren contratos propios |
| Persistencia R-b y R-d; actualización dinámica de aproximaciones; migraciones automáticas; barrido B2-F2 | FF | plan PRE-G9B-MAINT §7 | no | R-d no autorizada; B2-F2 rechazada |
| DXF-BATCH (implementación, `PRE-G9B-MAINT-A-DXF-BATCH`) | FF | encargo §1; §3.B | condicional | función futura cuya dependencia estricta propia es B.1 (y el cierre de A.0 o su dispensa); su inclusión en 1.2.3 es decisión autoral D-123-1 |
| M08-D, I3, reconstrucción general, arrastre universal sobre Locus V2 | FF | resolución P0; disposición CU7 | no | — |
| I2G-3, OD-1, OD-2 | DC | plan PRE-G9B-MAINT §7 | no | — |
| Fallo histórico `PreG9BCu2AuthorModelConsumerTest` y `final.desktop` no refrescable | BR | evidencia de cierre 1.2.2 §5; informe R1 §13 | no | bloqueo real **solo** para una campaña `FINAL`: el inventario `final.desktop` no puede refrescarse; no bloquea `CORE + FOCUSED` |
| `INFRA_UNIT` `infra.static-semantic` (pin de `assets-manifest.yml`) y fallo de `INFRA_UNIT` con PowerShell 7.6.9 | DC | informe R1 §13; informe integrado §12 | no | relevante si el autor autoriza `FINAL` (la regla prospectiva exige `INFRA_UNIT` y `STATIC` antes de congelar) |
| `OBS-CU6-M07-GV1-SLIDER-PICK` | DC | roadmap, cabecera CU5/CU6 | no | no bloqueante por decisión autoral |
| `BASELINE-G9U1-BRANDING-EVIDENCE-PIN` | DC | roadmap, fila `PRE-G9B-R1-R1` | no | retenida |
| Mandato editorial E1 (apéndices científicos del libro) | FF | roadmap, track CU | no | pertenece al repositorio del libro |

Ya resueltos y fuera del backlog: el salto en la dirección de la cuerda de 1.2.2 (B5a y
B5a-R1, publicados en `a9ee803bf`); U2 (U2-R1, publicado en `228580e96`);
`G9-R4-PERIODIC-QUARANTINE-NATIVE-ROUNDTRIP` (resuelto por `PRE-G9B-R1-R1`, fila del
roadmap; el párrafo de la puerta global G9 conserva el texto anterior). Las deudas
`TD-P1-*` y `TD-VERIFY-RECEIPT-RECOVERY` se dispusieron en el track `PRE-G9B-R`, cerrado.

Ningún elemento del backlog es bloqueo real de GeoCeDG 1.2.3 en `CORE + FOCUSED`. Ninguno
es dependencia de G9B (§6).

## 6. G9B

**G9B sigue `DESIGNED — NOT AUTHORIZED`.**

Texto vigente del roadmap (sección «G9B - Proyecciones canónicas de primitivas»):

> Su única dependencia semántica de fase es el cierre autor-aprobado de G9A3 y el
> contrato de primitivas. G9U1 es un cliente y no constituye gate de entrada.

Las decisiones de calendario y de calidad de producto (la publicación de 1.2.3, el
programa `PRE-G9B-MAINT`, DXF-BATCH, la limpieza de worktrees, el backlog de §5) no son
dependencias matemáticas de G9B. Que la versión 1.2.3 se planifique antes es un orden de
ejecución, no una dependencia.

### 6.1 Expediente de entrada (`G9B-ENTRY-DOSSIER`), planificado y sin ejecución

| Contenido | Fuente |
|---|---|
| Confirmación del estado de G9A3 (`PASS — AUTHOR APPROVED` en su sección del roadmap) y de sus evidencias | roadmap, «G9A3 - Ciclo de vida y migración»; `docs/validation/g9a3_*` |
| Identificación expresa de «el contrato de primitivas»: el roadmap no enlaza un fichero. Candidatos: [especificación normativa espacial](../../geocedg/specs/spatial/g9-spatial-projection-semantics.md) §6 y [arquitectura de suficiencia y primitivas](g9_projection_sufficiency_and_primitives.md) | pregunta abierta para el autor (D-123-6) |
| Familias de G9B (recta, segmento, rayo, vector, plano, circunferencia, cónica, curva espacial soportada) y el criterio «cada familia con su stage canónico aprobado individualmente» | roadmap, sección G9B |
| Candidatas al primer slice, sin seleccionar: la selección es una decisión autoral | roadmap, sección G9B |
| Perímetro de verificación futuro con los perfiles canónicos y el registro tipado; el roadmap no inventa ahora una selección `PHASE` | roadmap, sección G9B |
| Relación con G9C (dependencia dura de G9B), G9U2 (bloqueado por la puerta global G9) y la puerta global | roadmap, G9C y «Puerta global G9 y G9U2» |
| Estado de `main` y del producto en el momento del expediente, sin convertirlo en dependencia | Git |

El expediente no ejecuta nada, no crea prompts autorizados y no selecciona slices.

## 7. Plan de versión 1.2.3 (encargo §10)

### 7.1 Hechos leídos

| Fuente | Hecho |
|---|---|
| [`packaging/windows/package.yml`](../../packaging/windows/package.yml) | `schema_version` 2; `profile_id` `geocedg-windows-internal`; `application.version` `1.2.2`; `version_date` `2026-11-22`; `upgrade_uuid` `b52d8e6d-3996-4bc5-b9ba-4f51f73c6e44`; `main_class` `org.geocedg.desktop.GeoCeDG`; toolchain `gradle_java` 22, `desktop_java` 25, WiX `5.0.2`; salidas `app-image`, `zip`, `msi`, `exe`; asociación `.cedg` solo en instaladores; `default_profile` `INTERNAL`; perfiles `INTERNAL`, `NC`, `COMMERCIAL` |
| [Contrato de empaquetado](../../geocedg/specs/packaging/windows-packaging.md) | `application.version` es la única autoridad de versión; ninguna fuente de producto contiene la versión literal; pruebas y guías pueden citarla; la fecha la designa el autor; construir un paquete no es publicar; `COMMERCIAL` falla cerrado |
| Desktop | `GeoCeDGProductInfo` lee la versión y la fecha de `geocedg-build-provenance.properties` (esquema 3) que el build de Gradle genera desde `package.yml`; `build.gradle.kts` exige exactamente una versión y una fecha válidas y esquema 2 |
| Pruebas que fijan la versión vigente | `GeoCeDGProfileTest`, `PreG9BP0PresentationThemeTest`, `PreG9BP1PublicSurfaceTest`, `PreG9BR6PlusGProductMetadataTest` |
| Pines de contratos | `verification-static-contracts.json` (entrada `packaging/windows/package.yml`) y pin `static_contracts` de `verification-registry.json` |
| Guías y ayuda | índice, EN y ES declaran 1.2.2 en cabecera, «Acerca de» y título; hay menciones históricas de 1.2.2 que no deben cambiar |
| Registros de release | `v1.2.0` (`FIRST_PUBLIC_NON_COMMERCIAL_RELEASE`), `v1.2.1` (`CORRECTIVE_MAINTENANCE`), `v1.2.2` (`FUNCTIONAL_MAINTENANCE`); un registro por release, inmutable, escrito después de publicar |
| Artefactos 1.2.2 | ZIP 106 118 665 B, MSI 99 483 182 B, EXE 100 056 576 B (registro `v1.2.2`) |
| Composición | `v1.2.2..5a14f806e` no cambia build, dependencias, legal ni empaquetado; cambian `assets-manifest.yml` y ficheros de idioma heredados (§3.D, D.2) |
| Verificador | `verify.ps1` acepta el perfil `PACKAGING` además de los ocho perfiles que enumeran `AGENTS.md` §14 y `verification-levels.md` |

### 7.2 Puertas futuras de la versión

| Puerta | Incremento | Estado |
|---|---|---|
| Cambio a 1.2.3 | D.3 | planificado, no autorizado |
| Versión y fecha designadas por el autor | D.3 (decisión D-123-2) | pendiente |
| Verificación de artefactos ZIP, MSI y EXE Windows x64 | D.4 | planificado, no autorizado |
| Revisión legal | D.2 | planificado, no autorizado |
| Prueba de actualización desde 1.2.2 | D.5 | planificado, no autorizado |
| Smoke de aplicación empaquetada | D.5 | planificado, no autorizado |
| Publicación de `v1.2.3` | E.2 | planificado, no autorizado |
| Registro de release | E.3 | planificado, no autorizado |

### 7.3 Perfiles

`INTERNAL` se conserva disponible con su marcador no redistribuible. `NC` prepara su
proceso de construcción y verificación; su publicación necesitará autorización expresa
posterior. `COMMERCIAL` conserva su bloqueo (§8).

### 7.4 `FINAL` y excepciones no heredadas

`FINAL` no se ejecuta automáticamente: según la regla prospectiva vigente de
`verification-levels.md` («Exhaustive campaigns and the prospective FINAL obligation»), la
verificación ordinaria es `CORE + FOCUSED` y una campaña `FINAL` exige autorización
autoral expresa que nombre la operación y su alcance. Si el autor la autoriza para 1.2.3,
antes de congelar deben resolverse el inventario `final.desktop` (§5, BR) y `INFRA_UNIT`.

Excepciones aprobadas para operaciones anteriores, **no heredadas** por 1.2.3:

| Excepción | Operación | Fuente |
|---|---|---|
| `FINAL NOT EXECUTED — EXPLICIT AUTHOR-APPROVED RELEASE EXCEPTION` | GeoCeDG 1.2.2 | [autorización de publicación 1.2.2](../validation/geocedg_1_2_2_publication_authorization_record.md) §2 |
| `FINAL` no ejecutado porque el contrato vigente no lo exigía para la release | GeoCeDG 1.2.1 | roadmap, entrada del 2026-11-20 |
| Resultado histórico R13 fallido conservado en la disposición de la release | GeoCeDG 1.2.0 | `v1.2.0.release.json`, límite `R13-HISTORICAL-RESULT-FAILED` |
| `AUTHOR APPROVED WITH EXPLICIT FINAL VERIFICATION EXCEPTION` | `PRE-G9B-CU10` | [registro de cierre CU10](../validation/pre_g9b_cu10_closeout_record.md) |
| Excepción procedimental de la simplificación operativa | candidato que la introdujo | `verification-levels.md`, «Operational simplification» |

## 8. Perfiles de distribución

### 8.1 Estado

| Perfil | Estado en `package.yml` | Marcador | Redistribuible | Autoridad | Situación para 1.2.3 |
|---|---|---|---|---|---|
| `INTERNAL` | `internal-evaluation` (perfil por defecto) | `INTERNAL EVALUATION — NOT FOR REDISTRIBUTION` | no | contrato de empaquetado | disponible; no redistribuible |
| `NC` | `public-non-commercial` | `NON-COMMERCIAL DISTRIBUTION — PROFILE NC` | sí (condición de licencia de la copia, no permiso de publicación) | [PROFILE NC](../licensing/geocedg_profile_nc.md), aprobado el 2026-09-16 para la composición auditada | construible; la publicación de 1.2.3 necesita su propia puerta (E.1, E.2) y la revisión fresca de composición (D.2) |
| `COMMERCIAL` | `not-authorized` | `COMMERCIAL DISTRIBUTION — NOT AUTHORIZED` | no | [PROFILE COMMERCIAL](../licensing/geocedg_profile_commercial.md) | bloqueado; el constructor falla cerrado antes de trabajar y nombra los términos pendientes |

### 8.2 Matriz de condiciones pendientes de `COMMERCIAL` (hechos y preguntas)

No contiene conclusiones jurídicas. No se ha contactado a ningún titular.

| Condición | Hechos registrados | Preguntas abiertas | Fuente |
|---|---|---|---|
| Acuerdo o autorización comercial de GeoGebra para los Materials retenidos | El producto retiene Language Files, imágenes y estilos de UI y otros Materials de GeoGebra; `blocking_terms` de `package.yml` nombra el «GeoGebra License and Collaboration Agreement»; el código fuente de GeoGebra está bajo EUPL-1.2 con independencia del acuerdo | alcance de las clases de recursos cubiertas; modificación y localización; avisos; uso de identificadores; términos económicos (preguntas 1–7 del expediente) | [expediente GeoGebra](../licensing/geogebra-commercial-agreement-dossier.md); [política comercial](../licensing/commercial-policy.md) |
| OpenGeoProver | Retenido para NC (`20120725`) con acceso a fuente GPL. Según PROFILE COMMERCIAL, sus metadatos archivados GPLv3 y el aviso no comercial del código fuente «support the approved NC disposition but are not interpreted permissively for commercial use»; la misma fuente indica que GeoGebra no puede conceder ese permiso independiente en nombre de los titulares de OpenGeoProver. La política comercial registra que su retención comercial requiere aclaración o permiso del licenciante. Este plan no extrae conclusiones jurídicas | aclaración o permiso del titular; alternativa de retirada o sustitución | PROFILE COMMERCIAL; `package.yml` `blocking_terms` |
| Derechos de recursos, traducciones y elementos visuales | Desde `v1.2.2`: tres iconos SVG propios añadidos y registrados en `assets-manifest.yml`; cadenas escritas por GeoCeDG añadidas en `command*.properties` y `menu*.properties` heredados (y UX-R1 añadirá más); marca denominativa `GeoCeDG` M4403138 solicitada, registro pendiente; sin evidencia de marca figurativa | clase de licencia y disposición de cadenas GeoCeDG insertas en ficheros de idioma de GeoGebra (CC BY-NC-SA) para COMMERCIAL-A y COMMERCIAL-B; tratamiento de traducciones modificadas | [matriz de componentes](../licensing/component-matrix.md); [`assets-manifest.yml`](../../geocedg/resources/assets-manifest.yml) |
| Composición de dependencias | 39/39 JAR externos y 46/46 tipografías del renderizador trazados para NC; Temurin `25.0.4+7`; carga MS-RL de WiX en MSI/EXE; sin cambios de dependencias entre `v1.2.2` y `5a14f806e` | auditoría fresca obligatoria para cualquier composición comercial y para la composición final de 1.2.3 | [cierre D1](../validation/pre_g9b_d1_closeout_report.md); [`THIRD_PARTY.md`](../../THIRD_PARTY.md) |
| Avisos y acceso a fuentes | Bundle legal neutral de perfil; notice por perfil; `source-access-manifest.json`; obligaciones de fuente correspondiente de Giac/GMP/MPFR y OpenGeoProver; árbol `runtime/legal/**` | contenido de avisos que exigiría un acuerdo comercial; entrega de fuentes en canales comerciales | [`NOTICE.md`](../../NOTICE.md); [`source-access-manifest.json`](../../geocedg/resources/source-access-manifest.json) |
| Alternativa COMMERCIAL-A | Ruta preferida a corto plazo: arquitectura actual más acuerdo con GeoGebra y permiso de OpenGeoProver | autorización autoral para contactar (plantillas sin enviar) | política comercial |
| Alternativa COMMERCIAL-B | Programa futuro de recursos propios (traducciones, iconos, estilos, accesibilidad), con desencadenantes registrados; implementación no autorizada | decisión autoral de convertirlo en programa financiado | política comercial |

Decisiones todavía requeridas (PROFILE COMMERCIAL): autorizar contactos con GeoGebra y con
los titulares de OpenGeoProver, aceptar términos eventuales, decidir sobre COMMERCIAL-B y
revisar de nuevo cualquier composición comercial cambiada.

## 9. Limpieza de worktrees (encargo §11)

El autor mantiene este plan (resolución focal §10): «Primera limpieza: después de que
INTEROP + UX-R1 se aprueben y publiquen en `main`. Segunda limpieza: después de la
validación de la puerta D.» «No retirar todavía ninguno.» «Conservar íntegramente las
evidencias que puedan necesitarse para cierre, revisión o publicación.» No se ha retirado
nada.

### 9.1 Limpieza 1, después de INTEROP + UX-R1

Momento: después de que INTEROP y UX-R1 se aprueben y publiquen en `main`. No se realiza
mientras existan candidatos pendientes de aprobación o evidencias necesarias para la
promoción.

Condiciones literales del encargo (todas deben cumplirse para cada worktree de INTEROP):

1. Sus commits estén contenidos en el `main` publicado.
2. No tengan commits exclusivos.
3. No tengan modificaciones sin seguimiento.
4. No estén siendo utilizados.
5. Su evidencia ignorada esté preservada en una carpeta externa al worktree.
6. Las copias y sus SHA-256 estén verificados.
7. Sus ramas no sean necesarias para una operación todavía abierta.

Procedimiento: `git worktree remove` sin `--force` y `git branch -d` solo para los
elementos autorizados y seguros; sin tocar ramas remotas; si una condición falla, se
conserva el elemento y se informa. Precedente de preservación: manifiesto SHA-256 en
`artifacts/agent/pre-g9b-maint-worktree-cleanup-2/` del checkout principal (2026-11-25).

Lectura del inventario (anexo A) frente a las condiciones, hoy:

- condición 1 solo la cumplen `phase/pre-g9b-maint-a-n2*` y
  `phase/pre-g9b-maint-p0-planning`, ya contenidas en `main`; las demás ramas de INTEROP
  llevan entre 4 y 53 commits sin publicar;
- condición 3 la cumplen todos los worktrees inventariados (ningún cambio con seguimiento
  ni fichero sin seguimiento no ignorado);
- condición 7: el worktree `GeoCeDG-wt-maint-interop-closeout-r1` guarda los recibos del
  candidato `4d5d1cef` citados por el informe R1; `GeoCeDG-wt-maint-a-dxf0-rc` guarda los
  conjuntos de evidencia C-4 (`SHA256SUMS.txt` `4f884482…` y C-4b `747b9d1b…`) citados por
  AD-1 y AD-5; `GeoCeDG-wt-maint-a-n2` guarda la auditoría de publicación de A-N2
  (`publication-audit.json`, SHA-256 `31a61fd7…`), aún sin registro versionado; el mismo
  worktree de cierre R1 contiene además, en salidas de build ignoradas y regenerables, el
  fichero de procedencia de la última construcción (`geocedg-build-provenance.properties`,
  SHA-256 `7d561a4b…`) que sustenta D-UX-2; el coordinador ya lo ha preservado con el
  reflog y el origen en `artifacts/agent/interop-smoke-build-provenance/` del mismo
  worktree (anexo A.4), y esa copia debe conservarse;
- los cuatro worktrees de la puerta A (incluida la integración local de prueba) no entran
  en la limpieza 1 mientras sus líneas estén abiertas; sus conjuntos de evidencia del anexo
  A.4 se conservan.

### 9.2 Limpieza 2, después de la puerta D

Tras validar la composición de 1.2.3 y los artefactos de empaquetado: retirar, con las
mismas siete condiciones, los worktrees de la puerta A, de DXF-BATCH y de C1/D que ya no
sean necesarios. Se conservan siempre candidatos, evidencias y artefactos necesarios para
la aprobación y la publicación de la release (paquetes, sumas, SBOM, recibos `PACKAGING`,
informes legales). Nunca se destruyen evidencias de licencias, verificaciones o
procedencia.

### 9.3 Fuera del alcance de ambas limpiezas

- el checkout principal (`GeoCeDG`, en `main`);
- la baseline anidada `artifacts/agent/post-cu8-i-r3-angle-3d/published-baseline` (HEAD
  separado `811682750f`);
- los doce worktrees de otras sesiones bajo directorios scratchpad (`…/11731db35545ae5d/…`:
  `base-9ccefdcf`, `cand-ab37fb5f`; `…/33411d3469ccf4d0/…`: `wt-c0`, `wt-c13`, `wt-c45`,
  `wt-c7`, `wt-close`, `wt-fin`, `wt-i2`, `wt-i3`, `wt-i4`, `wt-i4t`);
- los dos worktrees de `Documents/ChatGPT` (`cu7-general-creation`,
  `cu7-integrated-study`) y sus ramas;
- otras ramas locales ajenas a INTEROP (`codex/*`, `feature/*`, `wip/*`, `maintenance/*`,
  `docs/*`, `release/v1.2.1-prep`, `phase/post-e3-*`, `phase/pre-g9b-cu7-*`,
  `phase/pre-g9b-r6-plus-g-implementation`), algunas protegidas por pines de evidencia;
- ramas remotas y otros proyectos.

## 10. Verificación de este plan

| Commit | Contenido | Perfil | Resultado |
|---|---|---|---|
| `10fa8dcdfef04e849875b11296eb7af3ba8bf1e1` (árbol `bd65a437d291b2dcbd54edcc544ebe2395c603d4`) | plan y entrada aditiva del roadmap | `STATIC` | `verification-333744fdea26400d88da0b6bde533062`, `ACCEPTED / COMPLETE` (3/3), código de salida 0, `result_hash` `53d77d79648ed32c0f6927f12b8ec96bbe3ac744d30f5343a67de8ec9861d415` (recalculado y coincidente); diagnósticos: solo los permanentes (`diagnostic.governance` `DIAGNOSTIC_FINDING`, `diagnostic.historical-consistency` `DIAGNOSTIC_UNAVAILABLE`); documentación, estructura de guías, estilo y espacios en blanco `DIAGNOSTIC_CLEAR`; registro `artifacts/agent/roadmap-1-2-3-static-10fa8dcd` (ignorado por Git) |
| `02c94827c785625751afaaaabbf52b832b8840b2` (árbol `eb9915659eafa7042becf3a9b28de9caf86de86e`) | descendiente documental: resultado anterior en §10 | `STATIC` | `verification-7b9f57bf8e464de3b89621ac658be48e`, `ACCEPTED / COMPLETE`, código 0, `result_hash` `4621f7f19208fce1fe69fb9725cdffb3356d219bec458b299d852a69b73ecb0f` (recalculado y coincidente); solo los dos diagnósticos permanentes |
| `cbb602249913338c9579cbb5a8ec7fa833e95666` (árbol `2c06a37f255ad407194fa285f25dc8680682502c`), revisión 2 | correcciones de la revisión independiente: los once campos en todos los incrementos, dependencias de B.1 y B.2, clase de verificación de B.2, identificadores sin ambigüedad, OpenGeoProver, DB-10, DB-12 y DB-18 | `STATIC` | `verification-7d34f5a1f68841fdaf6828ccbe8455cd`, `ACCEPTED / COMPLETE` (3/3), código 0, `result_hash` `8ff12db65caf10efc21f99c2573166da15b66445e54feeb739abf4211214d031` (recalculado y coincidente); solo los dos diagnósticos permanentes; registro `artifacts/agent/roadmap-1-2-3-static-cbb60224` |
| `916e555fd70d8b276c4b4662c64e746b65da5a9f` (árbol `ddb3f794029d560e922dd763723b8d3efae96d24`) | descendiente documental de `cbb60224`: resultado anterior en §10 | `STATIC` | `verification-260e6e0e7607416db71de4385a2aa40f`, `ACCEPTED / COMPLETE`, código 0, `result_hash` `2c3127e20258b3fb8516bbe3d345fa09d79670f63d87c11a8139820412568343` (recalculado y coincidente); solo los dos diagnósticos permanentes |
| `b9c227369c82d831caac17476dc971e652fa812d` (árbol `b47fd7b2b404ffd3a9eaaf123d35720dadaaf5e1`), revisión 3 | registro de la resolución focal del autor (§2.3), estados de salida, D-123-0 y DB-10 resueltas, B.1 conciliada con la hoja de decisiones vigente, inventario actualizado (anexo A), entrada aditiva del roadmap | `STATIC` | `verification-9f6826e27ee74b8297264fd4bca817db`, `ACCEPTED / COMPLETE` (3/3), código 0, `result_hash` `c0db588ea3e710943fee4eab53ed0ed614de0d53f0d8e5d3463c25e2d476bc7b` (recalculado y coincidente); solo los dos diagnósticos permanentes; registro `artifacts/agent/roadmap-1-2-3-static-b9c22736` |
| `2681fee65210fb5b763ed5b0462d8351705addb9` (árbol `7ae5180db19c72c890c149526addaa6d5a813f08`) | descendiente documental de `b9c22736`: resultado anterior en §10 | `STATIC` | `verification-7c725dbc27d74d42b6cbdf24af9ef2eb`, `ACCEPTED / COMPLETE`, código 0, `result_hash` `492ff39cc53f436c426ff44367ca28ff478d2e1209a22e52ee39b122e76d2d00` (recalculado y coincidente); solo los dos diagnósticos permanentes |
| `67471687c92cca12b5e4d0faaf5e2bcda7c56b8d` (árbol `56a4df539f680c7b44ecb2682a489956c1351f21`), revisión 4 | conciliación con DXF-BATCH revisión 3 (estado bloqueado, DB-25 estricta en B.1, B.0 S0-R3 condicional, DB-6, DB-26, DB-27), interpretación de §4 marcada como del coordinador, inventario a las 21:47 y evidencias nuevas en A.4 | `STATIC` | `verification-8cd75c7fdc5848a997b007e72e9d2499`, `ACCEPTED / COMPLETE`, código 0, `result_hash` `93799722158ad86a56c107b548314db4dd7802e54f95de1e4483402773983b7c` (recalculado y coincidente); solo los dos diagnósticos permanentes; registro `artifacts/agent/roadmap-1-2-3-static-67471687` |
| descendiente documental de `67471687` | esta fila | `STATIC` | lo informa el coordinador; no se atribuye el resultado de `67471687` |

Comando: `tools/agent/verify.ps1 -Profile STATIC -LogDirectory artifacts\agent\<carpeta>`,
ejecutado con PowerShell desde la raíz del worktree limpio. `FINAL`, `PHASE` e
`INTEGRATION` no aplican a esta línea documental, y ningún resultado productivo se atribuye
a sus commits documentales (resolución focal §12).

## 11. Decisiones del autor: resueltas y pendientes

| Id | Decisión | Estado |
|---|---|---|
| D-123-0 | Secuencia de publicación de INTEROP y UX-R1 (§4) | **resuelta como preferencia** por el autor (resolución focal §9): publicación conjunta una vez aprobados ambos, con trazabilidad de los candidatos individuales; la publicación no está autorizada |
| D-123-1 | Contenido de GeoCeDG 1.2.3: INTEROP y UX-R1; inclusión o no de DXF-BATCH; inclusión o no de algún mantenimiento opcional de §5 | pendiente |
| D-123-2 | Fecha de versión de 1.2.3 (designada por el autor) y momento del cambio de versión | pendiente |
| D-123-3 | Autorización o no de `FINAL` para 1.2.3, con su alcance | pendiente |
| D-123-4 | Entorno de la prueba de actualización desde 1.2.2 | pendiente |
| D-123-5 | Nombres de las puertas `GEOCEDG-1.2.3-*` | pendiente (la secuencia A–E está aprobada como planificación; los nombres siguen siendo propuesta) |
| D-123-6 | Identificación del «contrato de primitivas» para el expediente de entrada de G9B | pendiente |
| D-123-7 | Autorización de la limpieza 1 cuando se cumplan sus condiciones | pendiente; el autor mantiene el plan de limpieza y no autoriza retirar nada (resolución focal §10) |

Decisiones de la hoja de decisiones vigente del candidato DXF-BATCH-N0/S0 (rama
`phase/pre-g9b-maint-a-dxf-batch-n0-s0`, en revisión) que este plan señala por su efecto en
la secuencia; su registro y su detalle viven en esa hoja, no aquí:

| Id | Decisión | Estado y efecto en el plan |
|---|---|---|
| DB-10 | Cancelación una vez empezada la creación de construcciones | **decisión autoral** (resolución focal §5): no se acepta una fase de creación prolongada no cancelable; la cancelación durante el procesamiento restaura íntegramente el estado documental anterior, mientras la operación se presente como importación en curso. La recomendación anterior de la hoja (bloque de confirmación único no cancelable) no se acepta como cumplimiento. Condiciona B.1 (criterio de entrada) y el smoke de B.2 |
| DB-12 | Política de recursos por lote | pendiente; recuento `N_objetos = Σ_i (c_i + 4)` conservado si S0 lo demuestra; el autor no convierte el umbral sugerido en límite de producto (§7.2); política provisional sustentada por mediciones y rechazo antes de mutar el documento. Este plan no cita ningún valor |
| DB-25 | Arquitectura de la confirmación frente al tamaño del lote (decisión mínima que desbloquea el contrato): D-a, D-b o D-c | pendiente; **criterio estricto de entrada de B.1**; si el autor elige D-c, abre B.0 (`PRE-G9B-MAINT-A-DXF-BATCH-S0-R3`), que necesita autorización propia |
| DB-26 | Acuñación de identidades y ruta de confirmación | pendiente; integrada en DB-25/D-c |
| DB-6 | Rechazo de Redo por presupuesto | pendiente; excepción a la decisión autoral 4 (Redo restaura todo el lote) que el autor debe decidir expresamente |
| DB-27 | Mecanismo del riesgo B1 de Undo asíncrono tardío | pendiente, en adopción; parte del criterio (5) de B.1 |
| DB-18 | Clase de verificación, fase y smokes | pendiente; la recomendación registrada en la hoja es `INTEGRATED_PHASE`; clase congelada por declaración autoral antes de B.2 (`verification-levels.md` §12.8) |

## Anexo A. Inventario de solo lectura de worktrees y ramas de INTEROP y de la puerta A (2026-11-27)

Método: `git` con `GIT_OPTIONAL_LOCKS=0` (sin escribir índices de otros worktrees),
`git status --porcelain --ignored`, `git rev-list`, `du -sb` (tamaño aparente) y conteo de
ficheros bajo `artifacts/`; procesos por `Get-CimInstance Win32_Process`. No se ha retirado
ni modificado nada. «Exclusivos» = commits de la rama que no están en `origin/main` ni en
ninguna otra rama del conjunto inventariado.

### A.1 Worktrees

| Worktree | Rama | HEAD | Árbol | Seguimiento / sin seguimiento | Entradas ignoradas | `artifacts/` (bytes / ficheros) |
|---|---|---|---|---|---|---|
| `GeoCeDG-wt-maint-a-dxf0-rc-s0` | `phase/pre-g9b-maint-a-dxf0-rc-s0` | `83a59c809252` | `627b0fa9aa24` | 0 / 0 | 21 | 3 790 793 / 1 275 |
| `GeoCeDG-wt-maint-a-dxf0-rc` | `phase/pre-g9b-maint-a-dxf0-rc` | `c2d59b7c42fe` | `112110279846` | 0 / 0 | 21 | 300 434 285 / 613 |
| `GeoCeDG-wt-maint-a-dxf0-exp` | `phase/pre-g9b-maint-a-dxf0-exp` | `3b5f29e19a10` | `422ae801ef5a` | 0 / 0 | 22 | 24 760 946 / 6 189 |
| `GeoCeDG-wt-maint-a-dxf1-s0` | `phase/pre-g9b-maint-a-dxf1-s0` | `9959a9a0dc72` | `68586f108753` | 0 / 0 | 21 | 241 682 / 94 |
| `GeoCeDG-wt-maint-a-dxf1` | `phase/pre-g9b-maint-a-dxf1` | `7b3e4d3ca393` | `278f7e782c40` | 0 / 0 | 21 | 4 499 570 / 338 |
| `GeoCeDG-wt-maint-interop-integration` | `integration/pre-g9b-maint-interop` | `17179069b70e` | `8e409da23420` | 0 / 0 | 22 | 16 781 443 / 1 022 |
| `GeoCeDG-wt-maint-interop-closeout-r1` | `closeout/pre-g9b-maint-interop-r1` | `5a14f806e292` | `8b8c5a21201b` | 0 / 0 | 22 | 6 889 713 / 337 |
| `GeoCeDG-wt-maint-a-n2` | `phase/pre-g9b-maint-a-n2-closeout` | `9547ed7979bb` | `0244b10ed2d6` | 0 / 0 | 1 | 58 708 362 / 8 548 |
| `GeoCeDG-wt-maint-interop-ux-r1` (puerta A, actualizado 21:47) | `closeout/pre-g9b-maint-interop-ux-r1` | `ec0b9c4aa61a` | `3ba8efb752f0` | 0 / 0 | 21 | 21 867 871 / 3 195 |
| `GeoCeDG-wt-maint-dxf-batch-n0-s0` (puerta A, actualizado 21:47) | `phase/pre-g9b-maint-a-dxf-batch-n0-s0` | `7bbc86615505` | `e56476fefeaa` | 2 cambios locales en curso del agente de la línea (revisión 4; no inspeccionados) / 0 | 21 | 589 837 / 137 |
| `GeoCeDG-wt-maint-gate-a-integration` (puerta A, 21:47, sin cambios desde 20:52) | `integration/pre-g9b-maint-gate-a` | `a1d7d1fc41db` | `0a0bb6795382` | 0 / 0 | 1 | 52 713 / 55 |
| `GeoCeDG-wt-maint-roadmap-1-2-3` (puerta A, 21:47, antes de la revisión 4) | `phase/pre-g9b-maint-roadmap-1-2-3` | `2681fee65210` | `7ae5180db19c` | 0 / 0 | 1 | registros `STATIC` de esta línea |

Las filas de INTEROP reflejan el primer inventario (antes de los commits de esta línea);
a las 20:52 del 2026-11-27 sus ramas seguían en las mismas cabezas y sus worktrees seguían
limpios. Las filas de la puerta A se actualizaron a las 21:47 (antes, a las 20:52): las líneas UX-R1 y
DXF-BATCH se están revisando a la vez por otros agentes bajo la resolución focal, por lo
que sus cabezas pueden haber avanzado después; sus worktrees no se han tocado. Las entradas
ignoradas son `artifacts/agent/` y salidas regenerables de Gradle (`.gradle/`, `build/`);
la evidencia está en `artifacts/agent/`:

| Worktree | Carpetas de evidencia en `artifacts/agent/` |
|---|---|
| `a-dxf0-rc-s0` | `…-c2-probe`, `…-infra-unit-dev`, `…-inventory-evidence`, `…-phase-5a07ad6b`, `…-static-5a07ad6b`, `…-static-83a59c80` |
| `a-dxf0-rc` | `…-c4-571cd19c` y `…-c4b-6db93cbb` (corpus, arneses, ejecuciones, `SHA256SUMS.txt`), `…-infra-unit-dev2`, `…-integration-2dd5a852`, `…-phase-2dd5a852`, `…-static-2dd5a852`, `…-static-6db93cbb`, `…-static-c2d59b7c` |
| `a-dxf0-exp` | `…-conformance`, `…-infra-dev`, `…-integration-c4de52e5`, `…-phase-c4de52e5`, `…-rxa1-static-5108ddc09`, `…-rxa1c-static-cef3ae70`, `…-rxa2-static-pin`, `…-static-3b5f29e1`, `…-static-c4de52e5` |
| `a-dxf1-s0` | `…-phase-72b4a519`, `…-static-72b4a519`, `…-static-9959a9a0` |
| `a-dxf1` | `…-ax-d6-evidence-827c9ffb`, `…-ax-d6-static-4a2a8397`, `…-integration-a185b761`, `…-phase-a185b761`, `…-stage-c-static-4acd3ba6`, `…-static-7b3e4d3c`, `…-static-a185b761` |
| `interop-integration` | `STATIC`, siete `PHASE` e `INTEGRATION` sobre `03a2cc84` y `002bf888`; `STATIC` sobre `8f8f4de0` y `17179069` |
| `interop-closeout-r1` | `…-r1-static-4d5d1cef`, `…-r1-phase-dxf1-4d5d1cef`, `…-r1-phase-rc-4d5d1cef`, `…-r1-integration-4d5d1cef`, `…-r1-static-doc-descendant` |
| `a-n2` | caracterizaciones y `STATIC` de A-N2, R1–R4 y cierre; `pre-g9b-maint-a-n2-publication-audit/publication-audit.json` (SHA-256 `31a61fd719cdf3ed24be809965ae1ea0c741db024fbe592240b0bcc0d8658c4c`) |

### A.2 Ramas

| Rama | HEAD | Árbol | Por delante / detrás de `main` | Contenida en `main` | Exclusivos |
|---|---|---|---|---|---|
| `phase/pre-g9b-maint-a-dxf0-rc-s0` | `83a59c809252` | `627b0fa9aa24` | 4 / 0 | no | 0 |
| `phase/pre-g9b-maint-a-dxf0-rc` | `c2d59b7c42fe` | `112110279846` | 10 / 0 | no | 0 |
| `phase/pre-g9b-maint-a-dxf0-exp` | `3b5f29e19a10` | `422ae801ef5a` | 30 / 0 | no | 0 |
| `phase/pre-g9b-maint-a-dxf1-s0` | `9959a9a0dc72` | `68586f108753` | 4 / 0 | no | 0 |
| `phase/pre-g9b-maint-a-dxf1` | `7b3e4d3ca393` | `278f7e782c40` | 46 / 0 | no | 0 |
| `integration/pre-g9b-maint-interop` | `17179069b70e` | `8e409da23420` | 50 / 0 | no | 0 |
| `closeout/pre-g9b-maint-interop-r1` | `5a14f806e292` | `8b8c5a21201b` | 53 / 0 | no | 0 |
| `phase/pre-g9b-maint-a-n2-closeout` | `9547ed7979bb` | `0244b10ed2d6` | 0 / 0 | sí | 0 |
| `phase/pre-g9b-maint-a-n2` | `e7803badb334` | `2c9d8f8d8140` | 0 / 16 | sí | 0 |
| `phase/pre-g9b-maint-a-n2-r1` | `f76a8f84f9f0` | `845b6e37c84c` | 0 / 13 | sí | 0 |
| `phase/pre-g9b-maint-a-n2-r2` | `ea38a168472b` | `3b5f2f9952f7` | 0 / 11 | sí | 0 |
| `phase/pre-g9b-maint-a-n2-r3` | `476f6976fd07` | `862b3975a840` | 0 / 8 | sí | 0 |
| `phase/pre-g9b-maint-a-n2-r4` | `cadad2b5630e` | `47edc050828b` | 0 / 3 | sí | 0 |
| `phase/pre-g9b-maint-a-n2-adoption` | `ea38a168472b` | `3b5f2f9952f7` | 0 / 11 | sí | 0 |
| `phase/pre-g9b-maint-p0-planning` | `e79ace7d1473` | `9c43dfa5548a` | 0 / 69 | sí | 0 |
| `closeout/pre-g9b-maint-interop-ux-r1` (21:47) | `ec0b9c4aa61a` | `3ba8efb752f0` | 61 / 0 | no | 2 (`ef22025a`, `ec0b9c4a`: resolución focal, aún no fusionados en la integración local) |
| `phase/pre-g9b-maint-a-dxf-batch-n0-s0` (21:47) | `7bbc86615505` | `e56476fefeaa` | 56 / 0 | no | 1 (`7bbc8661`, revisión 3, aún no fusionada en la integración local) |
| `phase/pre-g9b-maint-roadmap-1-2-3` (21:47, antes de la revisión 4) | `2681fee65210` | `7ae5180db19c` | 59 / 0 | no | 2 (`b9c22736`, `2681fee6`, aún no fusionados en la integración local) |
| `integration/pre-g9b-maint-gate-a` (21:47) | `a1d7d1fc41db` | `0a0bb6795382` | 68 / 0 | no | 3 (`cf47b839`, `fbf96d14`, `a1d7d1fc`: fusiones `--no-ff` de DXF-BATCH y de esta planificación sobre la cabeza UX `0df278b9`, e informe coordinado) |

Las cadenas son lineales: cada rama de INTEROP está contenida en la siguiente
(RC-S0 y DXF1-S0 → RC → EXP → DXF1 → integración → cierre R1 → ramas de la puerta A).
Sin contar las ramas de la puerta A, `closeout/pre-g9b-maint-interop-r1` tiene tres commits
propios (`8d340194`, `4d5d1cef`, `5a14f806e`) e `integration/pre-g9b-maint-interop` cuatro
respecto de las ramas de incremento (`03a2cc84`, `002bf888`, `8f8f4de0`, `17179069`).

### A.3 Procesos y dependencias de sesiones

- Ningún proceso con línea de comandos legible referencia un worktree `GeoCeDG-wt-maint-*`.
  Hay un `java.exe` (PID 18376, creado el 2026-11-23 18:17) cuya línea de comandos no es
  legible; 174 de 379 procesos no exponen su línea de comandos y el directorio de trabajo
  de un proceso no es legible por este método.
- Los cuatro worktrees de la puerta A están en uso por sus agentes en esta sesión
  coordinadora; las líneas UX-R1 y DXF-BATCH se revisan a la vez bajo la resolución focal.
- Dependencias de otras operaciones: los recibos de `4d5d1cef` (cierre R1), los conjuntos
  C-4 (RC) y la auditoría de publicación de A-N2 son evidencia citada por registros
  versionados o pendientes de registro (§9.1, condición 7).

### A.4 Conjuntos de evidencia que deben conservarse (resolución focal §10)

| Conjunto | Ubicación | Identidad |
|---|---|---|
| Evidencia S0 de DXF-BATCH | `GeoCeDG-wt-maint-dxf-batch-n0-s0/artifacts/agent/dxf-batch-s0-evidence/` | 21 ficheros listados en `SHA256SUMS.txt` (SHA-256 del manifiesto `a1c3094edfa43b818c214d9130a70206be88169758fb7405a247048e104c7764`); 23 ficheros en la carpeta a las 20:52, manifiesto incluido; 193 585 bytes. Añadido posterior `SHA256SUMS-addendum.txt` (SHA-256 `57f6290930470b3c1338cd0b9f4e0fee4597df8828cec67c3bb986114ce91df3`); `SHA256SUMS.txt` sin cambio |
| Evidencia S0-R2 de DXF-BATCH (revisión 3) | `GeoCeDG-wt-maint-dxf-batch-n0-s0/artifacts/agent/dxf-batch-s0-r2-evidence/` | 30 ficheros listados en `SHA256SUMS.txt` (SHA-256 del manifiesto `58b005612d8f9239307cde666894c28f77abda38d1776d51f727792d9cc1b550`) |
| Recibos de UX-R1 | `GeoCeDG-wt-maint-interop-ux-r1/artifacts/agent/ux-r1-*` | `STATIC` sobre `6fc56d05`, `32c3e44c`, `2b423b7f`, `0a748fb1`, `0df278b9` y `ec0b9c4a`; `PHASE` A-DXF0, RC, EXP y DXF1 e `INTEGRATION` sobre `6fc56d05`; `PHASE` A-DXF0, RC, EXP y DXF1 sobre `ec0b9c4a` (verificación del candidato de la resolución focal en curso a las 21:47); evidencia de inventario de `4d4418f4` y `ef22025a` (17 carpetas a las 21:47); los recibos de candidatos posteriores se añaden al conjunto |
| Procedencia de construcción de los smokes INTEROP (D-UX-2) | preservada por el coordinador en `GeoCeDG-wt-maint-interop-closeout-r1/artifacts/agent/interop-smoke-build-provenance/`: `geocedg-build-provenance.properties` (SHA-256 `7d561a4b1bc90edd954c7cb1cd5bbd984b0794bd1c4bd07ded0289af9d3e6b5b`), `closeout-r1-head-reflog.txt`, `origin.txt` | `SHA256SUMS.txt` con SHA-256 `faa005a3c28dbf46f3a60f0ed372b59fc7a79c9e222cc40743f897f6182c37e1`; las copias originales siguen en las salidas de build ignoradas del worktree |
| Registros de la integración local de prueba | `GeoCeDG-wt-maint-gate-a-integration/artifacts/agent/gate-a-integration-static-*` | `STATIC` sobre `fbf96d14` y `a1d7d1fc` |
| Recibos del cierre R1, conjuntos C-4 y auditoría de publicación de A-N2 | §9.1, condición 7 | sin cambio |
