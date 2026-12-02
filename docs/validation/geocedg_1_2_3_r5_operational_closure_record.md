# GeoCeDG 1.2.3 — Registro de cierre operativo (R5, alcance no destructivo)

```text
GEOCEDG 1.2.3 — R5 OPERATIONAL CLOSURE — NON-DESTRUCTIVE SCOPE ONLY
selfApproved  = false     (este registro propone; cada eliminación exige la autorización del autor)
eliminaciones = NINGUNA EJECUTADA (ni ramas, ni worktrees, ni stashes, ni artefactos, ni temporales)
candidato T   = 503994b68553940b33b800d0281214eedbbfe8e6, APROBADO POR EL AUTOR, NO PUBLICADO
publicación   = NO AUTORIZADA; sin etiqueta v1.2.3, sin push, sin GitHub Release
```

> **Actualización (2026-12-02).** El autor aprobó R4 y R5, autorizó el grupo A, ya ejecutado (§10), y el grupo B
> para después de la publicación (§11). El bloque anterior conserva el estado de R5 al confirmarse.

| Campo | Valor |
|---|---|
| Carácter | Registro aditivo de R5: verificación de R4, inventario del entorno GeoCeDG, clasificación, preservación de evidencia, plan concreto de eliminaciones agrupado para autorización y estado de suspensión y reanudación |
| Encargo | instrucción del autor «GeoCeDG 1.2.3 — R4 → R5» (2026-12-02), §5, literal en el anexo A del [registro de aprobación](geocedg_1_2_3_author_approval_record.md) |
| Línea | descendiente exclusivamente documental del commit R4 en `release/geocedg-1.2.3` |
| Evidencia | checkout principal, ignorada por Git: `artifacts/agent/geocedg-1.2.3-r4-r5/` (inventario con sus datos brutos y scripts de sólo lectura, manifiesto de preservación, lista de temporales del grupo A, verificación de R4) |
| Comandos | los de §6 se ejecutan, sólo si el autor los autoriza, desde la raíz del checkout principal en PowerShell; las rutas `..\GeoCeDG-wt-*` son los worktrees hermanos |

## 1. Verificación de R4

| Comprobación | Resultado |
|---|---|
| Commit R4 | `9a98de71c599e9148111cd5fc42bd7408811bcc0`, árbol `fe1c070d971fb0480762980cf33adef8f76e905f`, descendiente de `D` y de `T`; worktree limpio |
| `git diff --check` | sin hallazgos |
| `STATIC` | `verification-3f104d8f1cfd46c0a806e92d698e7a01`, `ACCEPTED / COMPLETE`, `result_hash` `469aef182c75c7d1bee174fb4434ab11107ff9fdeca6a9241fa7cda72a47ed87`; diagnósticos documentación, estructura de guía, estilo y espacios `DIAGNOSTIC_CLEAR`; gobernanza `DIAGNOSTIC_FINDING` e historial `DIAGNOSTIC_UNAVAILABLE` (los permanentes) |
| `documentary-descendant.ps1 -TechnicalCommit T -DocumentCommit 9a98de71` | `DOCUMENTARY_ONLY`; los diez caminos cambiados son `DOCUMENTARY`; resultado de `T` reutilizable |
| Evidencia | `artifacts/agent/geocedg-1.2.3-r4-r5/r4-static-9a98de71/` (copia verificada, 27 ficheros) y `docdesc-r4-9a98de71.json` |

No se ejecutó `INFRA_UNIT`, `PHASE`, `INTEGRATION`, `PACKAGING` ni `FINAL`: el clasificador permite reutilizar
los de `T`.

## 2. Inventario (R5.1)

Inventario de sólo lectura del 2026-12-02 (Git con `--no-optional-locks` y sin descargas; el repositorio
es un clon parcial `blob:none`), hecho por un agente delegado y comprobado por el coordinador en los
puntos de los que depende una eliminación (§4). Detalle: `artifacts/agent/geocedg-1.2.3-r4-r5/r5-inventory/inventory.md`.

| Elemento | Cantidad o tamaño |
|---|---|
| Ramas locales | 25: `main`; 4 de la línea 1.2.3 (`release/geocedg-1.2.3`, `release/geocedg-1.2.3-p0`, `integration/pre-g9b-maint-gate-a`, `phase/pre-g9b-maint-roadmap-1-2-3`); 5 contenidas en `main`; 15 históricas con commits exclusivos o citas que las protegen |
| Ramas remotas | 7 en `origin` (más `HEAD`), idénticas a `git ls-remote origin` |
| Etiquetas | 40, iguales en local y en remoto; no existe `v1.2.3` |
| Refs especiales | 31 `refs/archive/*`, 1 `refs/codex/snapshots/*`, 4 `refs/codex/turn-diffs/*` (árboles), `refs/stash` |
| Stashes | 3, `o1b-docs-during-static-*` (D-STASH) |
| Worktrees | 10 (principal y 9), ninguno bloqueado ni podable; 2 de ellos de Codex en `Documents\ChatGPT\Geometría Descriptiva y CeDG` |
| Disco | checkout principal 18,7 GiB, de ellos `artifacts/` 17,1 GiB; worktrees secundarios 3,95 GiB |
| Temporales | `%TEMP%\g123s` 1,41 GiB; otras 988 entradas GeoCeDG en `%TEMP%` 0,29 GiB; 18 411 `GeoGebraUndoInfo*.ggb` 67 MiB; scratchpads de sesiones de Claude de GeoCeDG unos 5,9 GiB |
| Bundles de conocimiento y código | `artifacts/knowledge`, 238 MiB; los más recientes son de `dc49185a` (2026-09-11), unos 940 commits detrás de `main` |
| Procesos | Codex en ejecución; ningún demonio Gradle o Kotlin; Windows Sandbox activo |

## 3. Clasificación (R5.2)

Equivalencia decidida por ascendencia, `git cherry`, árboles y comparación de contenido; nunca por
nombre, mensaje o fecha.

| Clase | Elementos |
|---|---|
| Activo y necesario | `main` y `origin/main`; checkout principal; su `artifacts/` en lo que tiene orden de retención o congelación |
| Candidato pendiente de publicación | `release/geocedg-1.2.3` y su worktree; `release/geocedg-1.2.3-p0`, `integration/pre-g9b-maint-gate-a` y `phase/pre-g9b-maint-roadmap-1-2-3`, contenidas en ella, y sus worktrees; paquetes y evidencia congelados de 1.2.3; `%TEMP%\g123s` y `%TEMP%\geocedg-generated-state` hasta publicar |
| Integrado y potencialmente redundante | `phase/pre-g9b-maint-a-dxf-batch` (= `main`) y su worktree; `phase/pre-g9b-maint-a-dxf-batch-n0-s0`, `…-s0-r3`, `phase/pre-g9b-maint-a-n2-closeout` (antecesoras de `main`) y los worktrees de las dos primeras; `codex/pre-g9b-cu7-general-point-creation` (en `main`); `origin/maintenance/post-v1.2.0-locus-v2-point-interaction`; `origin/origin` (sin contenido GeoCeDG propio); cuatro `refs/archive/*` y el `refs/codex/snapshots/*` equivalentes a `main` |
| Histórico que debe conservarse | ramas CU7 (`codex/pre-g9b-cu7-i2-r3-e-a0`, `phase/pre-g9b-cu7-i2-*`, `research/pre-g9b-cu7-integrated-reassessment` y su worktree), `phase/post-e3-*`, `phase/pre-g9b-r6-plus-g-implementation`, `research/pre-g9b-maint-a-dxf-batch-s6`, `wip/*`, `feature/g9u1-*` (protegidas por verificadores) y sus remotas, `origin/bootstrap/geocedg-baseline`; etiquetas; 27 `refs/archive/*` con contenido único; los 3 stashes; evidencia con `RETENTION.md`; copias locales de los paquetes publicados de 1.2.0, 1.2.1 y 1.2.2 (§4); evidencia de 1.2.0, CU10, CU7-I2 y DXF-BATCH |
| Trabajo exclusivo no integrado | worktree de Codex `cu7-general-creation`: 3 ficheros modificados y 15 sin seguimiento, 6 de ellos sin copia en ningún ref (dos Java de producción, dos documentos de arquitectura, dos sondas) |
| Temporal potencialmente eliminable | `GeoGebraUndoInfo*.ggb`; entradas antiguas `geocedg-*`/`g9*` de `%TEMP%`; clones auxiliares `artifacts/jumpchar`, `p1s`, `qS`, `p1b0`; compilaciones internas sin citas; app-images O1-B del worktree de DXF-BATCH; directorios de build |
| Indeterminado | `origin/feature/ci-final-bootstrap-validation` (un commit sin cita); `refs/codex/turn-diffs/*`; compilaciones intermedias de 1.2.2 de las que depende el archivo de la limpieza del 2026-11-29; `artifacts/packaging/1.2.0/6f1d357ca222` (§4); unos 3 GiB de evidencia de fases cerradas sin política de conservación; bundles sucios `artifacts/knowledge/book*`; scratchpads de Claude |

## 4. Comprobaciones y correcciones del coordinador

- **Paquetes publicados.** Comparados por SHA-256 con los registros de release: `artifacts/12n` contiene
  los tres paquetes NC publicados de `v1.2.0` y es su **única copia local**; `artifacts/packaging/1.2.0/6f1d357ca222`
  es otra compilación de 1.2.0 que no coincide con lo publicado. `packaging/windows-1.2.1-nc` y
  `packaging/windows-1.2.2-nc-candidate-4` contienen los paquetes publicados de 1.2.1 y 1.2.2; los
  candidatos 1.2.2 `-candidate`, `-2` y `-3` no. El inventario delegado había clasificado `12n` como
  temporal y `packaging/1.2.0` como release publicada; este registro lo corrige.
- **Worktree `GeoCeDG-wt-maint-dxf-batch-s0-r3`.** Sus 339 ficheros de `artifacts/` están en el
  checkout principal con el mismo SHA-256, salvo `artifacts/README.md`, que es un fichero versionado.
- **Citas de preservación.** El [cierre de DXF-BATCH](pre_g9b_maint_a_dxf_batch_closeout_record.md)
  (línea 1059) y la [corrección D-CHK](pre_g9b_maint_a_dxf_batch_dchk_corrective_record.md) (líneas
  326–327) declaran que se conservan las ramas `phase/pre-g9b-maint-a-dxf-batch-n0-s0` y
  `phase/pre-g9b-maint-roadmap-1-2-3` y los tres stashes. `…-s0-r3` y `…-a-n2-closeout` sólo se citan
  como base de registros, por su commit.
- **Compilaciones sin citas.** `git grep` en `main` no encuentra ninguna cita de `e1p-*`,
  `windows-pre-post-cu4-expert-*`, `jumpchar`, `p1s`, `qS`, `p1b0`, `12i` ni `12n`.
- **Scripts de D-PKG-VERIFY y del smoke empaquetado.** Archivados en
  `artifacts/agent/geocedg-1.2.3-release-evidence/` (`build/`, `package-checks/`, `packaged-smoke/harness/`,
  `sandbox/`, `o1b-probe/`, `r1-scripts/`). Los scripts de R2 que quedaban en un scratchpad de la sesión
  tienen allí una copia con el mismo SHA-256.

## 5. Preservación (R5.3)

### 5.1 Copia ejecutada en R5 (no destructiva)

La evidencia que sólo existía en worktrees que el plan propone retirar se ha copiado al
`artifacts/agent/` del checkout principal con su mismo nombre, sin sobrescribir nada (ningún destino
existía) y con el SHA-256 de cada fichero comprobado. Manifiesto:
`artifacts/agent/geocedg-1.2.3-r4-r5/r5-preservation-manifest.tsv` (684 ficheros, ninguna diferencia).

| Origen | Carpetas | Ficheros |
|---|---|---|
| `GeoCeDG-wt-maint-dxf-batch-n0-s0` | `dxf-batch-s0-evidence`, `dxf-batch-s0-r2-evidence` (citadas por documentos de `main`) y `dxf-batch-n0-s0-static-{2743d404,3529ce96,7bbc8661,b8d969ba}` | 163 |
| `GeoCeDG-wt-1-2-3-p0` | `geocedg-1-2-3-p0-static-{125cfdfa,400758cf,9daf427b,ebd6a29e}` | 108 |
| `GeoCeDG-wt-maint-gate-a-integration` | `gate-a-integration-static-{9970efd4,a1d7d1fc,fbf96d14}` | 81 |
| `GeoCeDG-wt-maint-roadmap-1-2-3` | ocho `roadmap-1-2-3-static-*` | 216 |
| `GeoCeDG-wt-maint-a-dxf-batch` | `dxf-batch-dchk-static-probe`, `dxf-batch-gate-docs-static`, `dxf-batch-i1-phase-6f2fd758` | 116 |

Los originales siguen en sus worktrees.

### 5.2 Lo que se conserva hasta la publicación efectiva

`T`; `release/geocedg-1.2.3` con la línea documental R3/R4/R5 y su worktree; `release/geocedg-1.2.3-p0` y
su evidencia; `main` publicado `b834585f`; `artifacts/packaging/windows-1.2.3-nc-candidate/` y las
carpetas de evidencia `geocedg-1.2.3-*`; los scripts de D-PKG-VERIFY y del smoke empaquetado (§4); el
trabajo exclusivo no integrado (CU7); todo lo de la clase «histórico» de §3; y el material de G9B
(especificación, arquitectura, ADR, prompts y la revisión del [registro R4](geocedg_1_2_3_r4_consolidation_record.md) §6),
que está versionado en `main`.

### 5.3 Evidencia en ubicaciones temporales que queda pendiente

- `%TEMP%\g123s`: unos 105 MiB sin copia (volcados XML y clases de las iteraciones del smoke
  empaquetado). La ejecución final y su arnés ya están en la evidencia congelada. Propuesta en §6 (B7).
- App-images O1-B del worktree de DXF-BATCH (546 MiB, perfil `INTERNAL`, regenerables desde `adb9c8ae` y
  `7094cbf4`; sus manifiestos ya están en el principal). Decisión en §6 (D1).
- Worktree `cu7-general-creation`: seis ficheros sin copia en ningún ref. Decisión en §6 (D5).
- Scratchpads de sesiones de Claude: no inventariados por contenido. Decisión en §6 (D11).

## 6. Plan de eliminaciones (R5.4)

**Nada de esta sección se ha ejecutado.** Cada grupo se autoriza de una vez; cada elemento puede
excluirse. Ningún comando usa `--force`, `-D`, `git clean`, `reset`, `gc`, `prune`, expiración de
reflogs ni borrado de remotas, salvo donde se indica y queda en el grupo D. Comprobaciones previas
comunes: worktree afectado limpio (`git -C <wt> status --porcelain` vacío), ninguna aplicación GeoCeDG ni
sesión de agente usándolo, y `main` = `origin/main`.

### Grupo A — puede ejecutarse antes de publicar 1.2.3

| # | Elemento | Tipo e identidad | Motivo y evidencia | Exclusivo | Espacio | Comando | Riesgo y recuperación |
|---|---|---|---|---|---|---|---|
| A1 | `..\GeoCeDG-wt-maint-dxf-batch-s0-r3` | worktree, `phase/pre-g9b-maint-a-dxf-batch-s0-r3` en `771c45aac9f05469bce3f4edb410566dce3f25f0` | `HEAD` antecesor de `main`; limpio; `artifacts/` idéntico en el principal (§4) | ninguno | ~364 MiB | `git worktree remove ..\GeoCeDG-wt-maint-dxf-batch-s0-r3` | bajo; `git worktree add ..\GeoCeDG-wt-maint-dxf-batch-s0-r3 phase/pre-g9b-maint-a-dxf-batch-s0-r3` (la salida de build se regenera) |
| A2 | `phase/pre-g9b-maint-a-dxf-batch-s0-r3` | rama, `771c45aa…` | contenida en `main`; los registros citan sus commits, no la rama | ninguno | — | `git branch -d phase/pre-g9b-maint-a-dxf-batch-s0-r3` | nulo; `git branch phase/pre-g9b-maint-a-dxf-batch-s0-r3 771c45aac9f05469bce3f4edb410566dce3f25f0` |
| A3 | `phase/pre-g9b-maint-a-n2-closeout` | rama, `9547ed7979bb91f1b4eb66a5b7122b5fb59aa35f`, sin worktree | contenida en `main`; el plan operativo P0 §8.2 ya proponía `git branch -d` | ninguno | — | `git branch -d phase/pre-g9b-maint-a-n2-closeout` | nulo; recrear con `git branch <nombre> 9547ed7979bb91f1b4eb66a5b7122b5fb59aa35f` |
| A4 | `%TEMP%\GeoGebraUndoInfo*.ggb` | 18 411 ficheros de deshacer de pruebas (2026-11-24 a 2026-12-01) | residuos de pruebas; también perturban el oráculo de D-N6 | ninguno | 67 MiB | `Get-ChildItem $env:TEMP -Filter 'GeoGebraUndoInfo*.ggb' -File \| Remove-Item` (con GeoCeDG cerrado) | nulo; no recuperables, sin valor |
| A5 | 986 entradas antiguas de `%TEMP%` (`geocedg-*`, `g9*`, `audit-g9*`, `cu3a-*`), 2026-08-14 a 2026-11-30 | directorios y ficheros temporales de verificación y sondas | sin citas como evidencia; excluye `g123s`, `geocedg-generated-state` y todo `codex*` | ninguno conocido | ~274 MiB | `Get-Content artifacts\agent\geocedg-1.2.3-r4-r5\r5-groupA-temp-entries.txt \| ForEach-Object { Remove-Item -LiteralPath (Join-Path $env:TEMP $_) -Recurse -Force }` (lista con SHA-256 `31037f9588747fba237ae20829021d4bc620ce07ab0bc9133305feb76e56133c`) | bajo; no recuperables |
| A6 | `artifacts\jumpchar`, `artifacts\p1s`, `artifacts\qS`, `artifacts\p1b0` | cuatro clones Git auxiliares limpios, con `alternates` hacia los objetos del principal, `HEAD` y ramas en `main` | sin citas; sin contenido propio; el principal no depende de ellos | ninguno | ~1,24 GiB | `'jumpchar','p1s','qS','p1b0' \| ForEach-Object { Remove-Item -LiteralPath "artifacts\$_" -Recurse }` | nulo; `git clone` si se necesitaran |
| A7 | `artifacts\packaging\e1p-dev-internal`, `artifacts\packaging\e1p-t-internal` | compilaciones `INTERNAL` 1.0.0 del 2026-10-07 | sin citas; perfil no redistribuible; regenerables desde su commit | ninguno | ~0,9 GiB | `'e1p-dev-internal','e1p-t-internal' \| ForEach-Object { Remove-Item -LiteralPath "artifacts\packaging\$_" -Recurse }` | bajo; regenerables, no idénticos byte a byte (OBS-123-3) |

Total del grupo A: unos 2,8 GiB. A6 y A7 están en `artifacts/` del checkout principal: no se trasladan,
se eliminan sólo con esta autorización.

### Grupo B — sólo después de publicar y verificar 1.2.3

Condición previa común: publicación completada y comprobada según el [expediente](geocedg_1_2_3_publication_dossier.md)
§7 (`main` = `origin/main` = remoto = `P`, `v1.2.3` → `T`, release pública con los nueve activos y
registro de release confirmado), y evidencia de la publicación archivada en el principal.

| # | Elemento | Tipo e identidad | Motivo y evidencia | Exclusivo | Espacio | Comando | Riesgo y recuperación |
|---|---|---|---|---|---|---|---|
| B1 | `..\GeoCeDG-wt-1-2-3-p0` | worktree, `release/geocedg-1.2.3-p0` `9daf427b…` | rama contenida en `main` tras publicar; STATIC copiados (§5.1) | ninguno | ~227 MiB | `git worktree remove ..\GeoCeDG-wt-1-2-3-p0` | bajo; `git worktree add` |
| B2 | `..\GeoCeDG-wt-maint-gate-a-integration` | worktree, `integration/pre-g9b-maint-gate-a` `9970efd4…` | ídem | ninguno | ~225 MiB | `git worktree remove ..\GeoCeDG-wt-maint-gate-a-integration` | bajo |
| B3 | `..\GeoCeDG-wt-maint-roadmap-1-2-3` | worktree, `phase/pre-g9b-maint-roadmap-1-2-3` `f2d61a74…` | ídem | ninguno | ~225 MiB | `git worktree remove ..\GeoCeDG-wt-maint-roadmap-1-2-3` | bajo |
| B4 | `..\GeoCeDG-wt-1-2-3` | worktree de release | después de copiar al principal sus carpetas `artifacts\agent\geocedg-1.2.3-*` posteriores a R4 (las anteriores ya están copiadas); sus paquetes son idénticos a los del principal | ninguno tras la copia | ~0,97 GiB | `git worktree remove ..\GeoCeDG-wt-1-2-3` | bajo; `git worktree add` |
| B5 | `release/geocedg-1.2.3-p0` | rama, `9daf427b…` | contenida en `main`; la instrucción R5.3 sólo la protege hasta la publicación | ninguno | — | `git branch -d release/geocedg-1.2.3-p0` | nulo; recrear desde el SHA |
| B6 | `release/geocedg-1.2.3` | rama de release | contenida en `main` (= `P`); `T` queda anclado por `v1.2.3` | ninguno | — | `git branch -d release/geocedg-1.2.3` | nulo; recrear desde el SHA de `P` |
| B7 | `%TEMP%\g123s` | sondas y carpetas compartidas de Windows Sandbox del 2026-12-01 | ejecución final y arnés en la evidencia congelada | ~105 MiB sin copia | ~1,41 GiB | primero, copiar los ficheros sin copia a `artifacts\agent\geocedg-1.2.3-g123s-residue\` con manifiesto SHA-256 (lista en `r5-inventory\data\hash-vs-main-g123s.csv`); después `Remove-Item -LiteralPath "$env:TEMP\g123s" -Recurse -Force` | bajo tras la copia; la alternativa de descartar el residuo es D15 |
| B8 | `%TEMP%\geocedg-generated-state` | estado generado del 2026-12-01 | temporal de la verificación de 1.2.3 | ninguno | ~13 MiB | `Remove-Item -LiteralPath "$env:TEMP\geocedg-generated-state" -Recurse -Force` | nulo |

Total del grupo B: unos 3,1 GiB.

### Grupo C — conservar para la futura reanudación

`main`, el checkout principal y su `build` mientras haya sesiones; etiquetas; `feature/g9u1-*` y sus
remotas (verificadores); ramas CU7, `phase/post-e3-*`, `phase/pre-g9b-r6-plus-g-implementation`,
`research/pre-g9b-maint-a-dxf-batch-s6`, `wip/*`; `refs/archive/*`; `origin/bootstrap/geocedg-baseline`;
el worktree `cu7-integrated-study`; las carpetas con `RETENTION.md`; la evidencia congelada de 1.2.3 y de
DXF-BATCH; `artifacts/12n` (paquetes publicados de 1.2.0), `packaging/windows-1.2.1-nc`,
`packaging/windows-1.2.2-nc-candidate-4` y, tras publicar, `packaging/windows-1.2.3-nc-candidate`;
`artifacts/agent/geocedg-1.2.0`, `pre-g9b-cu10`, `pre-g9b-cu7-i2`; los bundles sucios
`artifacts/knowledge/book*`.

### Grupo D — requieren una decisión específica del autor

| # | Elemento | Situación | Recomendación del coordinador | Comando si se autoriza |
|---|---|---|---|---|
| D1 | `..\GeoCeDG-wt-maint-a-dxf-batch` (`phase/pre-g9b-maint-a-dxf-batch` = `main`), 1,16 GiB | evidencia de `agent/` copiada o idéntica en el principal (§5.1); quedan 546 MiB de app-images O1-B `INTERNAL` regenerables | retirar el worktree; borrar la rama con `-d` | `git worktree remove ..\GeoCeDG-wt-maint-a-dxf-batch`; `git branch -d phase/pre-g9b-maint-a-dxf-batch` |
| D2 | `..\GeoCeDG-wt-maint-dxf-batch-n0-s0`, 359 MiB | evidencia única copiada (§5.1); la rama está declarada «se conserva» | retirar el worktree y conservar la rama | `git worktree remove ..\GeoCeDG-wt-maint-dxf-batch-n0-s0` |
| D3 | ramas `phase/pre-g9b-maint-a-dxf-batch-n0-s0`, `phase/pre-g9b-maint-roadmap-1-2-3` e `integration/pre-g9b-maint-gate-a` | contenidas en `main` (las dos últimas, tras publicar); los registros de DXF-BATCH declaran conservadas las dos primeras | conservarlas hasta que el autor levante esa declaración; después, `-d` | `git branch -d <rama>` |
| D4 | stashes `stash@{0..2}` `o1b-docs-during-static-*` | borradores con líneas exclusivas (41 y 56 en dos de ellos), sustituidos por los registros publicados | conservarlos (D-STASH); si el autor quiere retirarlos, anclarlos antes como `refs/archive/dxf-batch-o1b-stash/{0,1,2}` | `git update-ref refs/archive/dxf-batch-o1b-stash/0 stash@{0}` (y 1, 2); después `git stash drop` uno a uno, siempre `stash@{0}` |
| D5 | worktree de Codex `cu7-general-creation` | 6 ficheros sin copia en ningún ref; Codex en ejecución | no tocarlo mientras Codex lo use; decidir el destino del trabajo CU7 (conservar, confirmar en una rama de archivo desde Codex o descartar) | — |
| D6 | `origin/maintenance/post-v1.2.0-locus-v2-point-interaction` | remota contenida en `main` | borrar sólo con autorización expresa | `git push origin --delete maintenance/post-v1.2.0-locus-v2-point-interaction` |
| D7 | `origin/origin` y `origin/feature/ci-final-bootstrap-validation` | sin contenido GeoCeDG propio; un commit sin cita | investigar antes de decidir; no borrar ahora | — |
| D8 | `artifacts/packaging/windows-1.2.2-nc-candidate` (473 MiB), `windows-pre-post-cu4-expert-final` (457), `windows-pre-post-cu4-expert-closeout` (179), `e1p-dev-nc`, `e1p-t-nc` (912), `windows` (179, salida por defecto), `artifacts/12i` (472), `artifacts/e1` (276) | compilaciones no publicadas, `NC` o de perfil no comprobado; `windows-1.2.2-nc-candidate` y `e1` tienen citas históricas | borrarlas si el autor confirma que no distribuyó esas compilaciones fuera de GitHub | `Remove-Item -LiteralPath artifacts\<ruta> -Recurse` por elemento |
| D9 | `artifacts/packaging/windows-1.2.2-nc-candidate-2` y `-3` (946 MiB) | el archivo de la limpieza del 2026-11-29 excluyó binarios porque estas copias existían | conservar | — |
| D10 | `artifacts/packaging/1.2.0/6f1d357ca222` (944 MiB) | compilación de 1.2.0 distinta de la publicada; sin citas | decisión del autor | `Remove-Item -LiteralPath artifacts\packaging\1.2.0 -Recurse` |
| D11 | scratchpads de sesiones de Claude de GeoCeDG (unos 5,9 GiB) | no inventariados por contenido; pueden contener evidencia o sesiones vivas | revisión por sesión, fuera de R5 | — |
| D12 | unos 3 GiB de evidencia de fases cerradas en `artifacts/` sin orden de retención | muchas carpetas sin cita por ruta | definir antes una política de conservación; no borrar nada ahora | — |
| D13 | bundles limpios antiguos de `artifacts/knowledge` (unos 125 MiB) | unos 940 commits detrás de `main` | regenerarlos sobre la versión publicada (§7) y después retirar los antiguos | `Remove-Item -LiteralPath artifacts\knowledge\<bundle> -Recurse` |
| D14 | `refs/codex/*` | referencias internas de Codex, activo | no tocar | — |
| D15 | residuo de `%TEMP%\g123s` (~105 MiB) | alternativa a B7 | descartarlo sin archivar si el autor no lo quiere conservar | — |

## 7. Estado de suspensión y reanudación (R5.6)

| Elemento | Estado previsto tras la publicación y la limpieza autorizada |
|---|---|
| Checkout principal | `C:\DesarrolloyDatos\Areas\ProyectosNoFinanciados\CeDG\GeoCeDG` en `main` (= `P`), limpio |
| Ramas que se mantienen | las del grupo C y las de D3 mientras el autor no decida |
| Documentación de entrada | `AGENTS.md`, `CLAUDE.md`, `.github/prompts/canonical/`, [roadmap](../roadmap/geocedg_roadmap.md) §0, [registro de deudas](../roadmap/geocedg_debt_register.md), `geocedg/specs/operations/verification-levels.md` (contrato vigente), [manual de operaciones](../developer/geocedg_operations_manual.md) y [mapa del repositorio](../developer/repository_map.md) |
| Bootstrap, ejecución y verificación | `.\tools\bootstrap\bootstrap-windows.ps1`; `.\tools\agent\verify.ps1 -Profile WORKSTATION`; `.\gradlew.bat :desktop:desktop:compileJava`; `.\gradlew.bat :desktop:desktop:runGeoCeDG`; `.\tools\agent\verify.ps1 -Profile STATIC` (y `INFRA_UNIT`, `PHASE -Phase <id>`, `INTEGRATION`, `PACKAGING` según el clasificador) |
| Baseline de producto | GeoCeDG 1.2.3: etiqueta `v1.2.3` → `T` `503994b6`; `main` en `P` |
| Evidencia que se mantiene | grupo C; `artifacts/agent/geocedg-1.2.3-*`; los registros de publicación |
| Próxima fase autorizable | ninguna autorizada. Candidatas a elección del autor: incremento de endurecimiento posterior a 1.2.3 (pruebas de DXF-BATCH y D-BT74-REG), expediente E.5 de entrada a G9B o mantenimiento del registro de deudas |
| Deudas y reapertura | [registro de deudas](../roadmap/geocedg_debt_register.md) |

**Bundles `knowledge` y `source`.** Mecanismo vigente: ADR 0015 y
`tools/knowledge/build-knowledge-bundle.ps1 -Profile <source|knowledge|…>`, sobre un checkout limpio,
con verificación por `tools/knowledge/verify-knowledge-bundle.ps1`. Los existentes representan
`dc49185a` (2026-09-11) o anteriores; ninguno representa `main` `b834585f` ni `T`. Propuesta: tras
publicar 1.2.3, generar `source` y `knowledge` sobre un checkout limpio de la versión publicada y retirar
después los antiguos limpios (D13). No se ha generado ningún bundle en R5.

## 8. Tareas que sólo pueden ejecutarse después de la publicación

1. Grupo B de §6 y las decisiones del grupo D que el autor tome.
2. Registro de release `docs/releases/v1.2.3.release.json`, con las precauciones de la
   [ficha de transición](geocedg_1_2_3_book_transition_sheet.md) §3, y filas del roadmap con la
   publicación.
3. Actualización del texto de los cinco iconos en `assets-manifest.yml` (D-P0-2 b), con el re-fijado de
   pines e `INFRA_UNIT`, sin reconstruir 1.2.3.
4. Formalización normativa de la política de etiquetas, si el autor la autoriza (registro R4 §3.3).
5. Regeneración de los bundles de conocimiento y código (§7).
6. Adopción editorial de 1.2.3 en `geocedg_book`, por decisión del autor en el libro.

## 9. Verificación de este registro

Cambio exclusivamente documental sobre `T`: `git diff --check`, `STATIC` sobre el commit de R5 y
`documentary-descendant.ps1` frente a `T`. Resultado del commit R5 `217838fbfc7e09a31a7b6711dc9abb4953d8c879`
(árbol `51278d945f60d19c9de36eb6c5a10a18c9f3b517`): `STATIC` `verification-4b6ee6614ed0438f82f127e16098f4a5`
`ACCEPTED / COMPLETE` (sólo los diagnósticos permanentes) y `DOCUMENTARY_ONLY`.

## 10. Ejecución del grupo A (2026-12-02)

Autorizada por el autor el 2026-12-02 ([autorización de publicación](geocedg_1_2_3_publication_authorization_record.md),
punto 2.1) con salvaguardas: comprobación inmediatamente anterior a cada eliminación, sin opciones forzadas, sin
tocar trabajo exclusivo ni evidencia sin preservar, en `%TEMP%` sólo lo atribuible a GeoCeDG, sin afectar a Codex,
Claude, otros proyectos ni procesos activos, con las reglas de `AGENTS.md` §2.1 y conservando los paquetes
publicados. Detalle por elemento en `artifacts/agent/geocedg-1.2.3-r4-r5/r5-groupA-execution-*`.

| # | Resultado | Comprobaciones previas | Recuperado |
|---|---|---|---|
| A1 | worktree `GeoCeDG-wt-maint-dxf-batch-s0-r3` retirado con `git worktree remove`, sin `--force` | limpio; `HEAD` `771c45aa` antecesor de `main`; 338 ficheros de evidencia idénticos en el principal; ningún proceso lo usaba; su `CLAUDE.md` está en Git (blob `e633b151` de `771c45aa`), excepción de `AGENTS.md` §2.1 | 364,1 MiB |
| A2 | rama `phase/pre-g9b-maint-a-dxf-batch-s0-r3` borrada con `-d` (era `771c45aac9`) | contenida en `main` | — |
| A3 | rama `phase/pre-g9b-maint-a-n2-closeout` borrada con `-d` (era `9547ed7979`) | contenida en `main`, sin worktree | — |
| A4 | 10 732 `GeoGebraUndoInfo*.ggb` borrados; 52 ilegibles conservados | quedaban 10 784 de los 18 411 del inventario. En este equipo hay también GeoGebra 5.4 (5.4.920.0) y GeoGebra 6, así que la pertenencia se acreditó por el contenido: sólo los que declaran `version="5.4.928.0"`, la versión de la línea base de GeoCeDG | 60,2 MiB |
| A5 | 615 entradas de `%TEMP%` borradas; **371 conservadas** | atribución por prefijo de nombre de GeoCeDG (`geocedg-`, `g9a2-`, `g9a3-`, `g9i-`, `g9life-`, `g9s1-`, `g9u1-`, `g9x1-`, `audit-g9u1-`, `cu3a-`), sin `codex*`, `g123s` ni `geocedg-generated-state`. Las 371 conservadas (271,9 MiB) contienen ficheros de sólo lectura, sobre todo almacenes Git temporales: borrarlas exigiría forzar o cambiar atributos | 2,0 MiB |
| A6 | clones `artifacts/jumpchar`, `p1s`, `qS`, `p1b0` borrados | limpios; sin stash, worktrees, objetos propios (usan los del principal), `CLAUDE.md` ni ficheros de sólo lectura; ningún proceso. De sus 16 refs fuera de `main`, 14 existen en el repositorio principal y 2 (`codex/pre-g9b-cu5-integration-fix`, `codex/pre-g9b-cu8-d`) están en los bundles de `global-worktree-cleanup-2026-11-29`, con orden de retención | 1 265,5 MiB |
| A7 | **conservadas** `packaging/e1p-dev-internal` y `e1p-t-internal` | cada una contiene dos ejecutables de sólo lectura (`GeoCeDG.exe` de la app-image y el instalador); borrarlas exigiría forzar | 0 |

Recuperado en total: unos 1 692 MiB. `artifacts/12n` y los demás paquetes publicados siguen intactos.

## 11. Grupos B, C y D tras la instrucción de publicación

- **Grupo B:** autorizado sólo después de que la publicación de 1.2.3 concluya y se verifique. Ejecutado el 2026-12-02 tras publicar, junto con D1, D2 y D15, en el [registro de publicación](geocedg_1_2_3_publication_record.md) §4: B1–B3, B5, B7 (parcial: seis ejecutables de sólo lectura conservados), B8 y D2 hechos; D1 conservado por ficheros de sólo lectura; B4 y B6 pendientes de la promoción del registro de publicación.
- **Grupo C:** se conserva.
- **Grupo D:** el autor no quiere prolongar el cierre por limpiezas diferibles. Criterio aplicado: conservar por
  defecto.

| # | Destino recomendado |
|---|---|
| D1 | conservar ahora; retirar el worktree de DXF-BATCH y su rama con `-d` después de publicar, con autorización expresa |
| D2 | conservar ahora; retirar el worktree `n0-s0` después de publicar (su evidencia ya está copiada) y conservar la rama |
| D3 | conservar las ramas `n0-s0`, `roadmap-1-2-3` y `gate-a` mientras siga la declaración de conservación |
| D4 | conservar los stashes (D-STASH) |
| D5 | conservar el worktree CU7 de Codex; no tocarlo |
| D6, D7 | conservar las ramas remotas; D7 requiere investigación |
| D8 | compilaciones intermedias (unos 3,0 GiB): candidatas a eliminación posterior si el autor confirma que no se distribuyeron |
| D9, D10 | conservar los candidatos 1.2.2 `-2` y `-3` y `packaging/1.2.0` (compilación no publicada) hasta una decisión |
| D11, D12 | conservar scratchpads y evidencia de fases sin política de retención; definir antes la política |
| D13 | conservar los bundles antiguos hasta verificar sus sustitutos |
| D14 | conservar `refs/codex/*` |
| D15 | el residuo de `%TEMP%\g123s` se archiva en B7, salvo que el autor prefiera descartarlo |
| D16 (nuevo) | las 371 entradas de `%TEMP%` con ficheros de sólo lectura (A5): eliminables más adelante con autorización expresa para quitar el atributo de sólo lectura |
| D17 (nuevo) | `e1p-dev-internal` y `e1p-t-internal` (A7, 912 MiB): ídem |
