# GeoCeDG 1.2.3 — Puerta A: informe coordinado

| Campo | Valor |
|---|---|
| Operación | «GeoCeDG — PRE-G9B / GeoCeDG 1.2.3. Encargo A: planificación integral, cierre INTEROP-UX-R1 y diseño de DXF-BATCH», autorizada por el autor el 2026-11-27 |
| Estado | Documento de evidencia. `selfApproved=false`. No aprueba ningún incremento, contrato, enmienda ni puerta; no declara smokes realizados por el agente |
| Rama | `integration/pre-g9b-maint-gate-a` (integración local de prueba; no es candidato de publicación) |
| Coordinación | una sesión coordinadora; agentes UX, arquitectura (N0), caracterización (S0), planificación y revisor independiente |

## 1. Estado y SHA de partida

| Identidad | Commit | Árbol |
|---|---|---|
| `main` = `origin/main` = remoto vivo (comprobado) | `9547ed7979bb91f1b4eb66a5b7122b5fb59aa35f` | `0244b10ed2d6bd2a27b2b7a6d498565c794fd6f6` |
| Candidato técnico INTEROP-CLOSEOUT-R1 | `4d5d1cefbcfa3265cc261437d293adbc0410466d` | `214e273f77f38a68e8f9d09c2d502690280e0e5b` |
| Descendiente documental (base de la puerta A) | `5a14f806e29244fe68611d87353620731dac27b3` | `8b8c5a21201b1436883ce32c8b1a019c2e396b33` |

`main` es antecesor de `5a14f806e`, y este de `4d5d1cef`; el descendiente solo cambia el
informe R1. Los cuatro recibos de `4d5d1cef` (STATIC `verification-0c2940a4…`, PHASE DXF1
`452e55ef…`, PHASE RC `6e141cc3…`, INTEGRATION `338b28a6…`) se autenticaron: commit y árbol
del candidato, `ACCEPTED / COMPLETE`, `result_hash` recalculado con
`Get-VerificationResultIdentityHash` coincidente. Los ocho worktrees de INTEROP estaban
limpios; no se reejecutó ninguna campaña anterior.

## 2. Roadmap formalizado

Plan: [`geocedg_1_2_3_program_plan_candidate.md`](../architecture/geocedg_1_2_3_program_plan_candidate.md)
(rama `phase/pre-g9b-maint-roadmap-1-2-3`) y entrada aditiva final del
[roadmap](../roadmap/geocedg_roadmap.md) («2026-11-27 — Puerta A …»; ningún byte anterior
cambia). Estado: `ROADMAP-1.2.3 — PLANNING CANDIDATE — PENDING AUTHOR APPROVAL`.

| Bloque | Incrementos (id) | Estado |
|---|---|---|
| A | A.0 `PRE-G9B-MAINT-INTEROP-CLOSEOUT`; A.1 `PRE-G9B-MAINT-INTEROP-UX-R1`; A.2 `PRE-G9B-MAINT-A-DXF-BATCH-N0`; A.3 `PRE-G9B-MAINT-A-DXF-BATCH-S0`; A.4 `ROADMAP-1.2.3` | A.1–A.4 ejecutados como autoriza el encargo; A.0 pendiente de cierre autoral y de autorización de publicación sobre SHA exacto |
| B | B.1 `PRE-G9B-MAINT-A-DXF-BATCH-N0-CLOSEOUT` (adopción normativa); B.2 `PRE-G9B-MAINT-A-DXF-BATCH` (implementación) | planificados, no autorizados |
| C | C.1 `GEOCEDG-1.2.3-C1` (integración y baseline 1.2.3) | planificado, no autorizado |
| D | D.1 guías, ayuda, ejemplos y límites; D.2 revisión legal y de composición; D.3 versión 1.2.3 y fecha; D.4 paquetes INTERNAL y NC (ZIP, MSI, EXE); D.5 smoke empaquetado y actualización desde 1.2.2; D.6 expediente comercial | planificados, no autorizados |
| E | E.1 revisión autoral del release; E.2 publicación `v1.2.3`; E.3 registro de release; E.4 reconciliación del backlog; E.5 `G9B-ENTRY-DOSSIER` | planificados, no autorizados |

Cada incremento tiene los once campos de §5.1 del encargo. Los nombres `GEOCEDG-1.2.3-*`
son una propuesta (D-123-5).

Erratas del plan conocidas tras su último commit: su §11 cita «DB-1 a DB-22» (la hoja
DXF-BATCH tiene ahora DB-1 a DB-24) y resume DB-10 por la recomendación anterior (la hoja
presenta ahora la opción B y recomienda A solo si el autor acepta la restricción); su §10
deja al coordinador el resultado del descendiente `916e555f` (§8 de este informe).

## 3. Decisiones autorales registradas

- **Smokes RC, EXP y DXF1: `AUTHOR_SMOKE = PASS — AUTHOR REPORTED`**, con las tres
  observaciones literales del encargo, en la entrada AD-7 del
  [registro de decisiones INTEROP](pre_g9b_maint_interop_author_decisions.md). El encargo no
  nombra el build sobre el que se ejecutaron; las guías R1 prepararon `4d5d1cef`. Se pide
  confirmación (D-UX-2).
- **Cinco decisiones del procedimiento automático** (atomicidad individual, continuación,
  un único Undo, Redo coherente, rollback completo al cancelar): literales en
  [`dxf-batch-import.md`](../../geocedg/specs/import/dxf-batch-import.md) §1.
- **Autorización de la puerta A** y exclusiones: en la entrada del roadmap.

## 4. INTEROP-UX-R1: cambios y pruebas

Informe: [`pre_g9b_maint_interop_ux_r1_report.md`](pre_g9b_maint_interop_ux_r1_report.md).

- **Acceso al gestor.** Acción `import.dxf-reference-manager` del manifiesto de perfil
  (`apps/geocedg/application-profile.yml`): Archivo → Insertar → «Gestionar referencias
  DXF…» / «Manage DXF References…». Está inmediatamente **antes** de «Importar referencia
  DXF…», porque la decisión R1 de A-DXF0 fija la importación como última entrada del menú.
  Abre la ventana existente (`GeoCeDGDxfReferenceImport.manage()` →
  `GeoCeDGDxfReferenceDialogs.openManager`): no hay segundo gestor ni selección por el
  dibujo. Abrirla solo lee el almacén; no hay `storeUndoInfo`, `setUnsaved` ni escritura.
- **Localización (D2).** 29 claves `DxfReferenceExport.*` y 5 claves de la acción, EN/ES,
  con el mecanismo de textos del perfil. El inglés es idéntico byte a byte; códigos,
  diagnósticos, preferencias y sidecar no cambian.
- **Guía RC ruta 9.** Guardar como `.cedg` es válido; el objetivo sigue siendo comprobar
  que Classic conserva las referencias opacamente.
- **A-4.** Precisión de `cedg-reference-store/v1` §7.2 en el candidato: la lectura y
  reescritura de bytes siguen en `MyXMLioJre`; los descartes se hacen en `AppD`
  (`clearConstruction` y `runApiDocumentReplacement` tras `GgbAPID.setXML`). La redacción
  más exacta (`GuiManagerD.openURL`, `AppD.reset()` sin archivo) queda como corrección
  diferida D-UX-5, para no alterar especificaciones fuera del candidato verificado.
- **Guías de usuario EN/ES** actualizadas.
- **Pruebas.** `PreG9BMaintInteropUxR1ManagerAccessTest` (6, selección RC Desktop) cubre:
  documento vacío, con referencias, guardado y reabierto, acceso sin importar, operaciones
  y ES/EN. Comprueba además que abrir y cerrar no cambia XML de construcción, almacén,
  historial Undo ni estado guardado. `PreG9BMaintInteropUxR1ExportLocalizationTest` (3,
  selección EXP Desktop).
- **Inventario JUnit** regenerado con los productores oficiales: Desktop 2718 → 2727, RC
  235 → 241, EXP 174 → 177; pin `8d71f16a…`.
- **Upstream:** ningún fichero `org/geogebra/**` modificado.

## 5. DXF-BATCH-N0: arquitectura y contrato

Estado: `NORMATIVE DESIGN AND CHARACTERIZATION CANDIDATE — PENDING AUTHOR REVIEW`.
Documentos (rama `phase/pre-g9b-maint-a-dxf-batch-n0-s0`):

- [`cedg-dxf-batch-import/v1`](../../geocedg/specs/import/dxf-batch-import.md) (candidato).
- [ADR 0046](../adr/0046-single-undo-step-for-dxf-batch-import.md) (`PROPOSED`).
- [Matriz](pre_g9b_maint_a_dxf_batch_validation_matrix.md) BT-1…BT-39 y SMK-1…SMK-8.
- [Hoja de decisiones](pre_g9b_maint_a_dxf_batch_n0_author_decision_sheet.md) DB-1…DB-24.
- [Prompt candidato](../../.github/prompts/tasks/pre-g9b-maint-a-dxf-batch-implementation.prompt.md)
  con `implementationAuthorized = false`; contrato de prompt `VALID`.

Arquitectura:

- **Capa.** Orquestación fuera del kernel: modelo de lote puro, controlador Desktop y un
  compañero de Undo propiedad de GeoCeDG.
- **Reutiliza** importador, almacén R-c, clasificación de convertibilidad, servicio A-DXF1,
  biblioteca B-spline y procedencia. No hay evaluadores duplicados ni segundo DAG, ni
  datos persistidos nuevos.
- **Alcance** inicial: entidades `SPLINE` 2D admitidas.
- **Parámetros:** `q = 3`; `ε_r = max(f·D_r, 2·ε_floor)` en unidades del modelo, con
  `f = 10⁻⁵` por defecto, que reproduce exactamente la propuesta AX-D6 reutilizando sus
  funciones; `N_A ≤ 128`. La aproximación está desactivada por defecto y es editable antes
  de ejecutar. No hay garantía certificada para `ESTIMATED`.
- **Identidades:** las referencias conservan su id R-c y las construcciones son objetos
  CeDG ordinarios. Ninguna identidad se infiere de datos ni coordenadas.
- **Contradicción deliberada** con R-c aprobado (§0, §7, §13, §16) para cumplir la decisión
  autoral 3. Las enmiendas propuestas, sin aplicar, están en el anexo A del contrato:
  B-RC-1…6, B-ADR44-1, B-IMP-1/2, B-AX-1, B-EXP-1.

## 6. DXF-BATCH-S0: Undo, rollback y persistencia

Informe: [`pre_g9b_maint_a_dxf_batch_s0_characterization_report.md`](pre_g9b_maint_a_dxf_batch_s0_characterization_report.md).
Evidencia duradera (ignorada por Git) en `artifacts/agent/dxf-batch-s0-evidence/` del
worktree DXF-BATCH: 21 ficheros verificados contra `SHA256SUMS.txt` (SHA-256
`a1c3094edfa43b818c214d9130a70206be88169758fb7405a247048e104c7764`). Las sondas son
temporales, en el scratchpad de la sesión, y no se añadieron pruebas versionadas.

**Hechos clave**

- Componer hoy las conversiones manuales falla:
  - produce N pasos Undo y deja las referencias fuera de Undo;
  - con 100 entidades o más, el límite de 100 estados poda el estado previo al lote;
  - si se cancela con guardados Undo asíncronos pendientes, estos se aplican después:
    reaparecen curvas con procedencia huérfana y el documento queda modificado.
- Crear entidades una a una es O(N²): 137 s para 100. El 99 % del tiempo es la vista de
  Protocolo de Construcción. Con su conmutador existente del kernel pasa a ser lineal:
  4,7 s y 1,4 s de refresco para 400 referencias.

**Diseño recomendado: opción A, operación compuesta.**

1. La preparación (leer, admitir, clasificar, ajustar) ocurre fuera del EDT y sin tocar el
   documento; cancelar en ella descarta el trabajo.
2. Un bloque modal en el EDT, que se espera hasta que no quede ningún guardado pendiente:
   - captura el XML de construcción, el UUID, el estado guardado, la sesión, el almacén y
     el historial;
   - crea cada entidad con el rollback de A-DXF1 y sin guardados por entidad;
   - registra un único punto Undo y comprueba que añade exactamente un comando;
   - intercambia el almacén al final, sin poder fallar.
3. Ante un fallo global, neutraliza primero el guardado de confirmación pendiente
   (historial separado y línea base temporal) y después restaura.
4. El Undo del lote retira sus referencias por id. El Redo rechaza atómicamente ante
   colisión de id o presupuesto superado, y si no, restaura los mismos ids.
5. El compañero de Undo es una tabla lateral en `GeoCeDGUndoManager`, indexada por comando.

**Invariantes:** los ocho de §8.1 se cumplen en las sondas con la opción A.

**Kernel y Undo heredado:** no se espera ningún cambio; tocarlos es condición de parada y
exige `VERIFICATION_ESCALATION_REQUEST`.

**Riesgos residuales**, convertidos en pruebas obligatorias de la implementación:

- guardado asíncrono inyectado que falla (BT-9, BT-39);
- recuperación de último recurso (BT-33);
- escala de 1 000 a 10 000 referencias (BT-35);
- documentos con disposiciones de control o estados nativos de Locus V2, donde el rollback
  por XML no funciona hoy (BT-6, BT-36; decisión DB-23).

## 7. Auditoría de upstream y dependencias

- **UX-R1:** no cambia upstream. Toca `tools/agent/workspace-profile-validation.ps1`, el
  catálogo cerrado de acciones autorizadas, siguiendo el precedente de A-DXF0 `902f8d4f9d`.
  Es una herramienta de verificación: está pendiente de ratificación autoral (D-UX-3).
- **DXF-BATCH:** solo documentos. La implementación futura no prevé tocar ningún fichero
  upstream; usa métodos públicos existentes del kernel, como el conmutador del Protocolo de
  Construcción.
- **Dependencias externas:** sin cambios.
- **Composición desde `v1.2.2`:** `assets-manifest.yml` (tres SVG) y cadenas GeoCeDG en
  ficheros de idioma heredados, que se revisarán en D.2.

## 8. Verificaciones y recibos

Todas con `tools/agent/verify.ps1 -Profile <P> -LogDirectory artifacts\agent\<carpeta>` por
PowerShell, en el worktree limpio de su línea, código de salida 0, `ACCEPTED / COMPLETE` y
`result_hash` recalculado coincidente. Diagnósticos: solo los permanentes
(`diagnostic.governance` FINDING, `diagnostic.historical-consistency` UNAVAILABLE).

**Candidato UX-R1 `6fc56d05`, clase `INTEGRATED_PHASE`**

| Perfil | Ejecución | Pruebas |
|---|---|---|
| STATIC | `verification-68be3100202d42228939465b63221247` | — |
| PHASE PRE-G9B-MAINT-A-DXF0 | `verification-984b307765ed425b87a6fbbfca630804` | shared 90, Desktop 313 |
| PHASE PRE-G9B-MAINT-A-DXF0-RC | `verification-c7af627c5e8f4211aafa59e2188e870d` | shared 45, Desktop 241 |
| PHASE PRE-G9B-MAINT-A-DXF0-EXP | `verification-c8477400fdbb436ca3822c9a96695305` | shared 166, Desktop 177 |
| PHASE PRE-G9B-MAINT-A-DXF1 | `verification-3e729ce61cb04530ac0be4ec668db3c3` | shared 106, Desktop 79 |
| INTEGRATION | `verification-7c8da78cf47d494997cbe5df277de988` | core.shared 453, core.desktop 126 |

**Descendientes documentales de UX-R1**

| Commit | Ejecución STATIC | Comprobación documental |
|---|---|---|
| `32c3e44c` | `verification-a31de20aa3194b5c9de2d0a8b610d2e7` | `DOCUMENTARY_ONLY` |
| `2b423b7f` | `verification-a164d7e3832e4ead89f25e04c305b55c` | `REQUIRES_DECISION`, por tocar una especificación; corregido |
| `0a748fb1` | `verification-dc45fdaaf49947849fded99b27705507` | `DOCUMENTARY_ONLY` |
| `0df278b9` | `verification-ae8cbf437cc94dd5bf20fc00cf494c33` | `DOCUMENTARY_ONLY` |

**Otras líneas**

| Línea | Commit | Ejecución STATIC |
|---|---|---|
| DXF-BATCH | `3529ce96` | `verification-7e62c3efba554193bc02aaa97185801d` |
| DXF-BATCH (revisión 2) | `2743d404` | `verification-c528c7b81ca2460bb37988d63aa89cd0` |
| ROADMAP | `10fa8dcd` | `verification-333744fdea26400d88da0b6bde533062` |
| ROADMAP | `02c94827` | `verification-7b9f57bf8e464de3b89621ac658be48e` |
| ROADMAP | `cbb60224` | `verification-7d34f5a1f68841fdaf6828ccbe8455cd` |
| ROADMAP | `916e555f` | `verification-260e6e0e7607416db71de4385a2aa40f` |
| Integración | `fbf96d14` | `verification-d503aef8b78a48dc9544d688ea74bda4` |

`git diff --check 9547ed7979bb HEAD` sale limpio en todas. `FINAL` no se ejecutó. Respecto
de `6fc56d05`, la integración `fbf96d14` solo cambia documentos: especificación nueva,
ADR, informes, plan, roadmap y prompt candidato. No cambia código, pruebas, herramientas
ni registro.

## 9. Riesgos y puertas pendientes

**Revisión independiente**

- Se aplicaron todas sus correcciones a DXF-BATCH y ROADMAP, incluido un hallazgo
  bloqueante (B1, guardado de confirmación tardío).
- En UX-R1 no encontró nada bloqueante.

**Correcciones diferidas de UX-R1**, para la revisión del candidato tras el smoke focal
(una sola campaña de verificación):

- m1: el texto del aviso duplicado en el controlador para el inglés;
- m3: refuerzo de los oráculos de prueba (UUID, archivo, selección, «Aproximar…», ES con
  referencias);
- redacción del comentario de la herramienta;
- nota del perfil;
- D-UX-5: redacción exacta de A-4.

**Deudas abiertas sin cambio:**

- `DEBT-INTEROP-TESS-MEM`;
- `DEBT-INTEROP-CLASSIC-API-SAME-XML`;
- `final.desktop` no refrescable (bloqueo real solo para `FINAL`);
- pin `INFRA_UNIT` de `assets-manifest.yml`.

**Pendiente del autor (además de §12):** cierre y publicación de INTEROP (A.0) y de UX-R1
(A-1), secuencia D-123-0.

## 10. Candidato UX

```text
PRE-G9B-MAINT-INTEROP-UX-R1 — IMPLEMENTED — VERIFIED CANDIDATE — PENDING AUTHOR SMOKE
CANDIDATE = 6fc56d059681f7be5794230fc7756c3e079c4e40 (tree b5bd537af8139ee0a564ac4103e428d970d09539)
DOCUMENTARY HEAD = 0df278b9c82467a082aee78e3f8a96f0cf8983cf (tree 3ec560644dc3046d64462e1400a82d8e5e51cb60)
BRANCH = closeout/pre-g9b-maint-interop-ux-r1 (worktree GeoCeDG-wt-maint-interop-ux-r1)
```

## 11. Guion de smoke focal

[`pre_g9b_maint_interop_ux_r1_author_smoke_guide.md`](pre_g9b_maint_interop_ux_r1_author_smoke_guide.md):
construir el candidato desde su worktree y recorrer estos casos:

- gestor sin referencias;
- gestor tras importar;
- tras guardar y reabrir;
- operaciones desde la nueva acción;
- textos en ES y EN;
- abrir sin cambiar nada.

Los smokes completos RC, EXP y DXF1 no se repiten (encargo §6.3).

## 12. Propuesta normativa DXF-BATCH para aprobación (A-2)

El autor decide en la hoja DB-1…DB-24. Las decisiones principales son:

- **Adopción y enmiendas:**
  - DB-1, DB-2, DB-17: adopción del contrato, de las enmiendas del anexo A (incluida la de
    R-c) y de ADR 0046.
  - DB-23: el modo con construcciones en documentos con disposiciones de control.
- **Undo:** DB-3…DB-7, el modelo delta y el Redo atómico.
- **Cancelación y fallos:**
  - DB-10: alcance de la cancelación. La opción A restringe la decisión autoral 5 durante
    el bloque de creación; la opción B es cancelable con rollback completo, con su coste.
  - DB-21: la cancelación siempre es global.
  - DB-22: recuperación de último recurso.
  - DB-24: una excepción inesperada es un fallo global.
- **Límite de objetos por lote (DB-12):** se cuenta Σ(c + 4). Se sugiere unos 40 000
  objetos, valor extrapolado de mediciones de hasta 4 000.
- **Parámetros:** DB-8, DB-9, DB-14, DB-19.
- **Clase de verificación de la implementación (DB-18):** `INTEGRATED_PHASE`, congelada por
  declaración autoral.
- **Autorización conjunta de la implementación** sobre una base exacta (DB-20).

Ninguna se ha adoptado. La implementación (B.2) tiene como dependencias estrictas B.1 y el
cierre autoral de INTEROP, o una dispensa expresa.

## 13. Plan de versión y distribución 1.2.3

Plan §7 y §8:

- La única autoridad de versión es `application.version` de `packaging/windows/package.yml`:
  hoy `1.2.2`, con fecha `2026-11-22`.
- Desktop la lee del fichero de procedencia que genera el build.
- Cuatro pruebas y dos pines fijan la versión vigente.
- Puertas futuras:
  - D.3: cambio a 1.2.3 y fecha designada por el autor;
  - D.4: artefactos ZIP, MSI y EXE x64;
  - D.2: revisión legal;
  - D.5: actualización desde 1.2.2 y smoke empaquetado;
  - E.2: publicación de `v1.2.3`;
  - E.3: registro de release.
- `FINAL` no es automático (D-123-3). Las excepciones de 1.2.0, 1.2.1, 1.2.2 y CU10 no se
  heredan.
- No se ha cambiado la versión ni se ha creado ningún paquete.

## 14. Perfiles INTERNAL, NC y COMMERCIAL

| Perfil | Situación |
|---|---|
| `INTERNAL` | disponible, con marcador no redistribuible |
| `NC` | construible; la publicación de 1.2.3 exige revisión fresca de composición (D.2) y su propia puerta (E.1, E.2) |
| `COMMERCIAL` | bloqueado; el constructor falla cerrado |

Matriz de condiciones de COMMERCIAL, en plan §8.2, con hechos y preguntas y sin
conclusiones jurídicas:

- acuerdo de GeoGebra para los Materials retenidos;
- aclaración o permiso de OpenGeoProver;
- licencia de las cadenas GeoCeDG insertas en ficheros de idioma heredados;
- composición de dependencias;
- avisos y acceso a fuentes;
- alternativas COMMERCIAL-A y COMMERCIAL-B.

No se ha contactado a ningún titular.

## 15. Plan e inventario de limpieza de worktrees

Plan §9 y anexo A (inventario de solo lectura del 2026-11-27):

- Los once worktrees inventariados están limpios, sin cambios ni ficheros sin seguimiento.
- Ninguna rama tiene commits exclusivos.
- Ningún proceso legible apunta a ellos. Un `java.exe` (PID 18376) tiene la línea de
  comandos ilegible.
- Hay evidencia ignorada que debe preservarse antes de retirar nada:
  - RC: unos 300 MB, con los conjuntos C-4 y C-4b;
  - A-N2: 59 MB, con la auditoría de publicación sin registro versionado;
  - EXP: 25 MB.
- Se añaden a la puerta A los worktrees `GeoCeDG-wt-maint-interop-ux-r1`,
  `GeoCeDG-wt-maint-dxf-batch-n0-s0`, `GeoCeDG-wt-maint-roadmap-1-2-3` y
  `GeoCeDG-wt-maint-gate-a-integration`, con sus ramas homónimas.

No se ha retirado nada.

- **Limpieza 1:** queda condicionada a la publicación autoral de UX-R1 y a las siete
  condiciones del encargo.
- **Limpieza 2:** tras la puerta D.

## 16. Backlog PRE-G9B

Plan §5: unos 35 elementos clasificados en cinco clases.

| Clase | Elementos |
|---|---|
| Mantenimiento opcional | B2, I2G0, S0, F8, PERF-O2a |
| Deuda conocida | B1a/B1-S0 (pendiente de D-B-1b), DT-1, DT-2, `DEBT-INTEROP-TESS-MEM`, `DEBT-INTEROP-CLASSIC-API-SAME-XML` |
| Función futura | A3, A-DXF1b, NURBS semántica nativa (A-R), S1/S2, DXF-BATCH |
| Bloqueo real | solo para `FINAL`: `PreG9BCu2AuthorModelConsumerTest` y `final.desktop` |

Solo A-4 y D2 entran en 1.2.3 por UX-R1. Ninguno queda autorizado, y ninguno es
dependencia de G9B.

## 17. G9B

**G9B no se ha iniciado y sigue `DESIGNED — NOT AUTHORIZED`.** Su única dependencia
semántica de entrada sigue siendo la del roadmap vigente: el cierre autor-aprobado de G9A3
y el contrato de primitivas. Identificar ese contrato es la pregunta D-123-6.

No se ha ejecutado G9C, G9U2, A3, A-DXF1b, NURBS, DT-1 ni DT-2. Tampoco ninguna
implementación de DXF-BATCH, empaquetado, cambio de versión, `FINAL`, push, promoción a
`main` ni cambio en `geocedg_book`.

## Estados de salida

```text
INTEROP-UX-R1   = IMPLEMENTED — VERIFIED CANDIDATE — PENDING AUTHOR SMOKE
DXF-BATCH-N0/S0 = NORMATIVE DESIGN AND CHARACTERIZATION CANDIDATE — PENDING AUTHOR REVIEW
ROADMAP-1.2.3   = PLANNING CANDIDATE — PENDING AUTHOR APPROVAL
G9B             = DESIGNED — NOT AUTHORIZED
```
