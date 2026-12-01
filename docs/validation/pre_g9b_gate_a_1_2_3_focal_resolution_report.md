# GeoCeDG 1.2.3 — Puerta A: informe de resolución focal

| Campo | Valor |
|---|---|
| Operación | «GeoCeDG — PRE-G9B / 1.2.3. Resolución focal de la puerta A — INTEROP-UX-R1 y DXF-BATCH-N0/S0», autorizada por el autor el 2026-11-27 |
| Estado | Documento de evidencia. `selfApproved=false`. No aprueba ningún incremento, contrato ni enmienda; no realiza el smoke autoral |
| Rama | `integration/pre-g9b-maint-gate-a`: integración local con fusiones `--no-ff` que conservan los candidatos individuales; no es candidato de publicación |
| Precedente | [informe coordinado de la puerta A](pre_g9b_gate_a_1_2_3_coordinated_report.md) (histórico, no se reescribe) |

## 1. Base Git y candidatos

| Identidad | Commit | Árbol |
|---|---|---|
| `main` = `origin/main` = remoto vivo (comprobado de nuevo) | `9547ed7979bb91f1b4eb66a5b7122b5fb59aa35f` | `0244b10ed2d6bd2a27b2b7a6d498565c794fd6f6` |
| Candidato INTEROP-CLOSEOUT-R1 | `4d5d1cefbcfa3265cc261437d293adbc0410466d` | `214e273f77f38a68e8f9d09c2d502690280e0e5b` |
| Descendiente documental | `5a14f806e29244fe68611d87353620731dac27b3` | `8b8c5a21201b1436883ce32c8b1a019c2e396b33` |
| UX-R1 anterior (histórico) | `6fc56d059681f7be5794230fc7756c3e079c4e40` | `b5bd537af8139ee0a564ac4103e428d970d09539` |
| **UX-R1 nuevo candidato técnico** | `ec0b9c4aa61a2ca1b0b9a77f974fa9927b3cae31` | `3ba8efb752f0c633711aa9baeee3f5b68553dd45` |
| UX-R1 cabeza documental | `f8ef8a74bb6da15e96db3dc9c16a0297b7d66734` | `0bd744840b9d787867ae71b799dd0335254b5989` |
| DXF-BATCH-N0/S0, revisión 4 de la rama | `b8d969bab5eafbf88b11efb0e335d4e7eb6b82d7` | `2bf60e5c5be3b19c296749d48129bf74764ff705` |
| ROADMAP-1.2.3, cabeza | `f2d61a745e9b34b5c74ee6bcbf43af054a6e1798` | `c73186be0f9c956bb652bb27f6e491ae15306ff1` |
| Integración (fusiones) | `cf7c6fb2eab3d297a5a1080673b12fde8efdc588` | `3e77ea9199121b82e4d37eef3d2edb86c1364c12` |

Comprobaciones previas:

- Las ascendencias son correctas y no se reescribió ningún candidato.
- Todos los worktrees estaban limpios.
- El único proceso Gradle vivo era un daemon.
- Se autenticaron los recibos existentes: diez de UX-R1 y los de las demás líneas.

## 2. Smokes RC, EXP y DXF1 (D-UX-2)

Registrado en AD-7 de [`pre_g9b_maint_interop_author_decisions.md`](pre_g9b_maint_interop_author_decisions.md):
`RC/EXP/DXF1 AUTHOR_SMOKE = PASS — AUTHOR REPORTED`. El autor confirmó expresamente que se
ejecutaron desde el worktree `GeoCeDG-wt-maint-interop-closeout-r1`.

Procedencia reconstruida, sin inferir el SHA del nombre del worktree:

- **Reflog:** HEAD estuvo en `4d5d1cef` entre las 09:59:14 y las 10:29:51 del 2026-11-27, y
  en `5a14f806e` desde entonces.
- **Último build Desktop:** 12:30:07. Su `geocedg-build-provenance.properties` (SHA-256
  `7d561a4b1bc90edd954c7cb1cd5bbd984b0794bd1c4bd07ded0289af9d3e6b5b`) registra
  `repository.commit=5a14f806e…`, `CLEAN`, `GIT_HEAD`.
- **Preservación:** el fichero, el reflog y su origen se copiaron en
  `GeoCeDG-wt-maint-interop-closeout-r1/artifacts/agent/interop-smoke-build-provenance/`
  (`SHA256SUMS.txt` `faa005a3c28dbf46f3a60f0ed372b59fc7a79c9e222cc40743f897f6182c37e1`).
- **Equivalencia técnica:** `4d5d1cef` ≡ `5a14f806e`; solo difiere el informe R1.
- **Límite:** no queda registrado qué sesión de build usó cada smoke.

## 3. Decisiones D-UX cerradas

| Id | Resultado |
|---|---|
| D-UX-1 | **Cerrada para «Revisar…» y el informe.** La especificación fija el texto canónico EN y su equivalente ES, idénticos dentro de cada idioma; no cambian códigos ni condiciones. **D-UX-1b elevada** (ver §18) |
| D-UX-2 | Cerrada (§2) |
| D-UX-3 | Cerrada. Es una modificación autorizada de infraestructura de verificación: solo el comentario y seis casos nuevos en su prueba; la comprobación de identidad exacta ya existía y no hay reglas generales ni excepciones nuevas. Clase `OPERATIONAL_VERIFICATION_INFRASTRUCTURE` |
| D-UX-4a, 4c, 4d, 4e | Corregidas como transcripción. 4a: márgenes de RX-A2, 100 sobre `9.999e-5` y 500 sobre `1.99e-5`. 4c: referencias cruzadas RX-A1. 4d: KD-1 en §13.1 y §18. 4e: encabezado AX-D6. Sin cambio de umbrales, condiciones ni garantías |
| D-UX-4b | Parcial: corregido el nombre del corpus. **La atribución RX-A2/AD-5 queda elevada** (§18) |
| D-UX-5 | Cerrada. R-c §7.2 y la fila `AppD` de §13 nombran `AppD.clearConstruction` (Nuevo, `GuiManagerD.openURL`, `AppD.reset()` sin archivo) y `runApiDocumentReplacement` tras `GgbAPID.setXML`. `DEBT-INTEROP-CLASSIC-API-SAME-XML` sigue abierta |
| m1, m3, m5 | Cerradas: aviso inglés con fuente única; oráculos ampliados (UUID, archivo, selección, modo, «Aproximar…», ES con referencias); nota del perfil |

## 4. Nuevo candidato INTEROP-UX-R1

```text
PRE-G9B-MAINT-INTEROP-UX-R1 — CORRECTED — VERIFIED CANDIDATE — PENDING AUTHOR SMOKE
CANDIDATE = ec0b9c4aa61a2ca1b0b9a77f974fa9927b3cae31 (tree 3ba8efb752f0c633711aa9baeee3f5b68553dd45)
DOCUMENTARY HEAD = f8ef8a74bb6da15e96db3dc9c16a0297b7d66734
BRANCH = closeout/pre-g9b-maint-interop-ux-r1 (worktree GeoCeDG-wt-maint-interop-ux-r1, limpio)
```

Diff clasificado `6fc56d05..ec0b9c4a`, 15 ficheros, detallado en
[informe UX-R1](pre_g9b_maint_interop_ux_r1_report.md) §12:

| Capa | Contenido |
|---|---|
| Producto | aviso inglés desde `DxfReferenceAutoCadEnvelope.message`; nota del perfil |
| Pruebas | dos clases UX |
| Herramienta de verificación | comentario de `workspace-profile-validation.ps1` y seis casos en su prueba |
| Especificaciones | `dxf-reference-export.md`, `dxf-spline-approximation.md`, `reference-store.md` |
| Registros | AD-7 |
| Inventario y pines | discovery Desktop 2727 → 2728; EXP Desktop 177 → 178; pin del inventario `288ca4f0…`; pin de contratos estáticos `0435a1e7…` |

## 5. Verificaciones y recibos

Todos autenticados por el coordinador, con `result_hash` recalculado y coincidente y ligados a
`ec0b9c4a`/`3ba8efb7`. Pruebas con 0 fallos. `FINAL` no se ejecutó.

| Perfil | Ejecución | Resultado |
|---|---|---|
| STATIC | `verification-0890b5f0b7e447a58702954780397f48` | ACCEPTED/COMPLETE |
| PHASE A-DXF0 | `verification-911782c8420e4088946937bb487b5940` | ACCEPTED/COMPLETE (shared 90, Desktop 313) |
| PHASE RC | `verification-64238c4b9dff4108aff34715b8ed3262` | ACCEPTED/COMPLETE (shared 45, Desktop 241) |
| PHASE EXP | `verification-e21c057094154a7d97d86f717e87de0f` | ACCEPTED/COMPLETE (shared 166, Desktop 178) |
| PHASE DXF1 | `verification-99e5cb94720f4d5fb3a514de33997055` | ACCEPTED/COMPLETE (shared 106, Desktop 79) |
| INTEGRATION | `verification-9316fc8b96dc42bba9f3a8970147e9bf` | ACCEPTED/COMPLETE (core 453 + 126) |
| INFRA_UNIT | `verification-f1528a0053e4472fae3fe2ae738bfee7` | **REJECTED_VERIFICATION_CORE**, 21/22. Solo falla `infra.static-semantic` por el hash de `assets-manifest.yml`, y falla igual sobre `0df278b9` (evidencia `ux-r1-infra-static-semantic-base-0df278b9/`). El pin se fijó en `5cb2e6b3` y el fichero cambió por última vez en `f99a9978`, ya en `main` |

**Prueba focal de la herramienta modificada.** No es una hoja de INFRA_UNIT. Resultado
`workspace-profile-validation.Tests.ps1` 49/49, salida 0, en un árbol cuyo `tools/` es
idéntico a `ec0b9c4a`. Los seis casos negativos se rechazan por el motivo previsto: cuatro por
la comprobación de identidad de la acción y dos por el catálogo cerrado. Evidencia en
`artifacts/agent/ux-r1-workspace-tool-ec0b9c4a/` (`SHA256SUMS.txt` `6f4e3865…`).

**Descendientes documentales**

| Commit | STATIC | Comprobación documental |
|---|---|---|
| `0fa7e0bd` | `verification-fe78cabf…` | `DOCUMENTARY_ONLY` |
| `5466ef41` | `verification-22ef9c00…` | `DOCUMENTARY_ONLY` |
| `23a60000` | `verification-90715a8d…` | `DOCUMENTARY_ONLY` |
| `f8ef8a74` | `verification-d11f9aae…` | `DOCUMENTARY_ONLY` |

**Otras líneas**

| Línea | Commit | STATIC |
|---|---|---|
| DXF-BATCH | `7bbc8661` | `verification-241946f8…` |
| DXF-BATCH | `b8d969ba` | `verification-5e6f1357fa5943afa6f7cccf494abf3a` |
| ROADMAP | `b9c22736` | `verification-9f6826e2…` |
| ROADMAP | `2681fee6` | `verification-7c725dbc…` |
| ROADMAP | `67471687` | `verification-8cd75c7f…` |
| ROADMAP | `f2d61a74` | `verification-596c736e…` |

Todas `ACCEPTED/COMPLETE`, con solo los dos diagnósticos permanentes.

## 6. Auditoría independiente

Un único revisor sin autoría revisó la puerta A y después, por separado, cada revisión.

**DXF-BATCH, revisión 3**

| Hallazgo | Clase | Resultado |
|---|---|---|
| A1: las cifras de confirmación no eran la ruta exacta | defecto demostrado | corregido |
| A2: espera de quiescencia bajo el monitor | defecto demostrado | corregido |
| A3: protocolo de linealización no probado como unidad | laguna de pruebas | corregido |
| A4: DB-26 y DB-6 no deducibles | contradicción normativa | corregido |

Los puntos menores también se corrigieron.

**Roadmap:** el plan no reflejaba el bloqueo (contradicción normativa); corregido.

**UX-R1 `ec0b9c4a`:** sin hallazgos bloqueantes. La única laguna material (U1, evidencia de
la prueba de la herramienta) quedó resuelta sin alterar el candidato. Quedan observaciones
menores para la revisión posterior al smoke:

- los punteros de D-UX-4c omiten el calificativo de RX-A1;
- «admissible» frente a «admissible-like» en D-UX-4b;
- los casos negativos no comprueban el mensaje de rechazo (ahora demostrado por la sonda
  preservada).

**Diff del verificador:** revisado de forma independiente, sin defectos.

## 7. Guion de smoke focal

[`pre_g9b_maint_interop_ux_r1_author_smoke_guide.md`](pre_g9b_maint_interop_ux_r1_author_smoke_guide.md):
construir `ec0b9c4a` desde el worktree `GeoCeDG-wt-maint-interop-ux-r1` y recorrer estos casos:

- gestor sin referencias;
- gestor tras importar;
- tras guardar y reabrir;
- operaciones, incluida «Aproximar…»;
- textos en ES y EN, incluido el aviso de exportación en «Revisar…» y en el informe;
- abrir sin cambiar nada.

Los smokes completos RC, EXP y DXF1 no se repiten.

## 8. Revisión de DB-10

Se registra literalmente la decisión del autor: no hay fase prolongada no cancelable; si se
cancela durante el procesamiento, se restaura íntegramente el estado anterior. El diseño que
la restringía queda solo como historia superada.

El contrato aplica el modelo autoral en ocho pasos:

1. Los pasos 1 a 5 se ejecutan fuera del documento activo, no publican nada y se pueden
   cancelar siempre; cancelar descarta el trabajo.
2. La confirmación es un único evento en el EDT, con el corte de cancelación al inicio.
3. Punto de linealización: el empalme del comando del lote en el historial, en la forma S4
   probada.
4. El éxito solo se declara con el estado estable.

## 9. B1: Undo asíncrono tardío

**Protocolo propuesto:**

1. Espera de quiescencia fuera del monitor; recomprobación bajo él, con rechazo antes de
   mutar si hay un guardado pendiente.
2. Barrera de generación al inicio.
3. Comando del lote en el historial temporal y empalme como punto de linealización.
4. En el rollback, línea base de cierre, reenganche del historial original y restauración del
   estado guardado en último lugar.
5. Nunca se absorbe un guardado ajeno.

**Evidencia:** S0-R2, casos de §6.1 de la resolución, observados después de que la tarea
tardía terminara.

- El estado queda idéntico en documentos guardados y en documentos previamente modificados.
- Un error de guardado inyectado se detecta.
- Los controles negativos sin barrera, o sin línea base de cierre, resucitan el lote.

**Alcance de la demostración:** solo sobre el modelo de sonda, en forma S4 y en un documento
simple. **Sigue pendiente en código de producto:** BT-39 a BT-47, BT-50 y la variante
determinista con disposición de controles.

## 10. Modelo transaccional propuesto

[`cedg-dxf-batch-import/v1`](../../geocedg/specs/import/dxf-batch-import.md) (revisión 5 del
documento) §5 y §12:

- operación compuesta con preparación en un documento auxiliar;
- comprobación de frescura antes de mutar: se rechaza si el documento vivo, su almacén o su
  historial cambiaron;
- confirmación atómica y un único Undo, cuyo compañero es una tabla lateral de
  `GeoCeDGUndoManager`;
- extensión de Undo de R-c delimitada a esta transacción compuesta, como enmienda propuesta
  en el anexo A, sin aplicar;
- las referencias no entran en el DAG.

**Estado completo:** la restauración usa la línea base temporal y el lector Undo nativo; la
reproducción genérica del XML se excluye. Está demostrada con disposición de controles y con
Locus V2 nativo; los demás metadatos están pendientes (DB-23).

## 11. Política y evidencia de límites por lote

`N = Σ(c_i + 4)`:

- `c_i`: puntos de control de la curva creada;
- `+4`: lista de nudos, lista de puntos promovida, grado promovido y curva;
- una referencia no convertida cuenta 0.

El recuento se conoce tras preparar, de modo que el rechazo ocurre antes de mutar. La cifra de
40 000 se retira: con 42 000 objetos la preparación se quedó sin memoria, porque la copia
auxiliar duplica aproximadamente la del documento.

No se propone ningún valor (DB-12). Las cifras de 0,23 / 0,89 / 5,5 / 20,5 s para 525 / 2 100 /
8 400 / 21 000 objetos son **cotas inferiores** medidas sobre curvas indefinidas. El 92 % del
coste por entidad es el Protocolo de Construcción, que tiene un conmutador propio. No se afirma
linealidad.

Evidencia:

- `artifacts/agent/dxf-batch-s0-evidence/` (21 ficheros, `a1c3094e…`, más la adenda
  `57f62909…`);
- `artifacts/agent/dxf-batch-s0-r2-evidence/` (30 ficheros, `58b005612d8f9239307cde666894c28f77abda38d1776d51f727792d9cc1b550`);

ambas en el worktree DXF-BATCH, verificadas.

## 12–15. Documentos DXF-BATCH revisados

Rama `phase/pre-g9b-maint-a-dxf-batch-n0-s0`, `b8d969ba`:

- [contrato](../../geocedg/specs/import/dxf-batch-import.md);
- [ADR 0046](../adr/0046-single-undo-step-for-dxf-batch-import.md) (`PROPOSED`);
- [matriz](pre_g9b_maint_a_dxf_batch_validation_matrix.md) BT-1 a BT-50;
- [hoja de decisiones](pre_g9b_maint_a_dxf_batch_n0_author_decision_sheet.md);
- [informe S0 con R2](pre_g9b_maint_a_dxf_batch_s0_characterization_report.md);
- [prompt candidato](../../.github/prompts/tasks/pre-g9b-maint-a-dxf-batch-implementation.prompt.md),
  con `implementationAuthorized = false` y contrato de prompt `VALID`.

No se editó ninguna especificación aprobada de R-c ni de Undo, y no hay código productivo.

```text
DXF-BATCH-N0/S0 = NORMATIVE CANDIDATE — BLOCKED ON EXPLICIT ARCHITECTURAL DECISION
```

**Motivo:** la ruta exacta de confirmación solo está demostrada con una referencia, y su
`E_commit` completo no se ha medido a escala. No se conoce ningún tamaño de lote en el que una
confirmación exacta y breve cumpla DB-10.

**Decisión mínima:** DB-25 (§18).

## 16. Roadmap 1.2.3 reconciliado

[Plan](../architecture/geocedg_1_2_3_program_plan_candidate.md) y
[roadmap](../roadmap/geocedg_roadmap.md), cabeza `f2d61a74`. Estado:
`ROADMAP-1.2.3 — PLANNING SEQUENCE — AUTHOR APPROVED` (solo planificación).

- B a E y G9B siguen sin autorizar.
- D-123-0 queda registrada como preferencia de publicación conjunta de INTEROP y UX-R1 una vez
  aprobados ambos; la publicación no está autorizada.
- DB-25 es criterio estricto de B.1.
- Tarjeta condicional B.0 `PRE-G9B-MAINT-A-DXF-BATCH-S0-R3`, no autorizada.
- La entrada del roadmap se añadió por bytes, sin cambiar ningún byte anterior.

## 17. Inventario de worktrees

Plan, anexo A, refrescado:

- se añade `GeoCeDG-wt-maint-gate-a-integration` (`integration/pre-g9b-maint-gate-a`);
- todos los worktrees están limpios;
- no se ha retirado nada.

Evidencias que deben preservarse (plan A.4):

- los conjuntos S0 y S0-R2 y la adenda;
- los recibos de UX-R1 y la evidencia de la herramienta;
- la procedencia de los smokes;
- los conjuntos C-4 y C-4b de RC;
- la auditoría de publicación A-N2.

Limpieza 1: tras aprobar y publicar INTEROP y UX-R1. Limpieza 2: tras la puerta D.

## 18. Decisiones que siguen correspondiendo al autor

| Id | Decisión |
|---|---|
| Smoke focal UX-R1 | sobre `ec0b9c4a`, y después cierre de INTEROP y UX-R1 y autorización de publicación conjunta sobre SHA y árbol exactos |
| D-UX-1b | aviso del sidecar: (b) seguir el idioma del producto, que es a lo que apunta la letra de la resolución §4.2 y requiere enmendar el contrato del sidecar determinista; o (a) mantener el inglés canónico |
| D-UX-4b | registro al que se atribuyen las frases 228/31 y el párrafo de precisión (RX-A2 o AD-5) |
| DB-25 | decisión mínima DXF-BATCH. D-a: presupuesto de tiempo y memoria con rechazo antes de mutar. D-b: confirmación incremental; publica parciales. D-c: caracterización focal S0-R3 de la ruta exacta a escala y de la acuñación de identidades. Recomendación no adoptada: **D-c primero** |
| DB-1, DB-2, DB-17 | adopción del contrato, de las enmiendas del anexo A (incluida R-c §7.3) y de ADR 0046 con el protocolo B1 |
| DB-6, DB-12, DB-18, DB-20, DB-23 | Redo ante presupuesto (excepción a la decisión 4), valores de recursos, clase de verificación, autorización conjunta y metadatos no sondeados |
| Bloque de parámetros e interfaz | DB-4, 8, 13–16 y 19; se pueden aprobar en bloque |
| D-123-2…7 | fecha de versión, `FINAL`, entorno de actualización, nombres de puertas, contrato de primitivas para G9B, limpieza 1 |

Correcciones menores diferidas a la revisión posterior al smoke: punteros D-UX-4c,
«admissible-like» y aserción del mensaje en los casos negativos.

## Estados de salida

```text
INTEROP-UX-R1   = CORRECTED — VERIFIED CANDIDATE — PENDING AUTHOR SMOKE
DXF-BATCH-N0/S0 = NORMATIVE CANDIDATE — BLOCKED ON EXPLICIT ARCHITECTURAL DECISION
ROADMAP-1.2.3   = PLANNING SEQUENCE — AUTHOR APPROVED
G9B             = DESIGNED — NOT AUTHORIZED
```

No se ha realizado el smoke autoral, ni se ha implementado DXF-BATCH, cambiado la versión,
publicado, empaquetado, ejecutado `FINAL` ni retirado ningún worktree. G9B no se ha iniciado.
