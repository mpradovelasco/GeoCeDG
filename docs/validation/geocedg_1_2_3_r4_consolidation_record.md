# GeoCeDG 1.2.3 — Registro de consolidación definitiva (R4)

```text
GEOCEDG 1.2.3 — R4 CONSOLIDATION — DOCUMENTARY ONLY
selfApproved  = false     (este registro no aprueba nada; aprobación y publicación son del autor)
candidato T   = 503994b68553940b33b800d0281214eedbbfe8e6 (árbol 3408f843952cd2f40f0c071e47de916dc2429521), APROBADO POR EL AUTOR el 2026-12-02
publicación   = NO AUTORIZADA, NO REALIZADA
FINAL         = NOT EXECUTED (no requerido por el autor)
G9B           = DESIGNED — NOT AUTHORIZED
```

| Campo | Valor |
|---|---|
| Carácter | Registro aditivo de la etapa R4 de 1.2.3: consolidación documental del proyecto. No cambia código, pruebas, especificaciones, ADR, contratos de verificación, `package.yml`, los paquetes ni la evidencia congelada |
| Encargo | instrucción del autor «GeoCeDG 1.2.3 — R4 → R5» (2026-12-02), literal en el anexo A del [registro de aprobación](geocedg_1_2_3_author_approval_record.md) |
| Línea | rama `release/geocedg-1.2.3`, worktree `GeoCeDG-wt-1-2-3`; descendiente exclusivamente documental de `D` `959662811b41fb43a1bc06612cccb6990ed62f79` |

## 1. Identidades al inicio de R4 (2026-12-02)

| Identidad | Valor |
|---|---|
| `main` local, `origin/main` y remoto (`git ls-remote`) | `b834585fef608dcea9273eb2dd82571505656069`, árbol `6686c5db8c2c5ebcafd6defc99383f67bf844ac7`; checkout principal limpio |
| Etiquetas de versión | `v1.2.0` (objeto `e7a16a3e…`) → `4f6a0a9e…`; `v1.2.1` (`085d7143…`) → `4267cff3…`; `v1.2.2` (`7a8e12b8…`) → `1b54ff95…`; no existe `v1.2.3` local ni remota |
| Línea P0 | `release/geocedg-1.2.3-p0` en `9daf427b277ff0a6bedf87a5aae72faa9e3b2a7d` (árbol `77377f80…`), worktree `GeoCeDG-wt-1-2-3-p0` limpio |
| Línea de release | `release/geocedg-1.2.3`: `4a4013db` → `a4c5f749` → `T` `503994b68553940b33b800d0281214eedbbfe8e6` (árbol `3408f843…`) → `D` `959662811b41fb43a1bc06612cccb6990ed62f79` (árbol `8f816247…`); worktree `GeoCeDG-wt-1-2-3` limpio |
| Ascendencia | `b834585f` ⊂ `9daf427b` ⊂ `T` ⊂ `D` (`git merge-base --is-ancestor`) |
| Paquetes y evidencia | nueve artefactos con los SHA-256 del [expediente](geocedg_1_2_3_publication_dossier.md) §3; app-image 433/433; evidencias `geocedg-1.2.3-release-evidence` (486), `geocedg-1.2.3-release-docs-static-95966281` (29), `geocedg-1.2.3-obs-123-1-evidence` (3) y `geocedg-1.2.3-author-decisions` (5) conformes con sus `SHA256SUMS` |
| Decisiones del autor de esta sesión | textos en `artifacts/agent/geocedg-1.2.3-obs-123-1-evidence/author-decisions-2026-12-01.txt`, `artifacts/agent/geocedg-1.2.3-author-decisions/author-decisions-pre-r4-r5-2026-12-01.txt` y `artifacts/agent/geocedg-1.2.3-r4-r5/author-instruction-r4-r5-2026-12-02.txt` (checkout principal), transcritos en los anexos del registro de aprobación |

## 2. Aprobación autoral (R4.1)

[Registro de la aprobación autoral](geocedg_1_2_3_author_approval_record.md): texto literal de la
aprobación y del smoke autoral, seis estados distinguidos (verificación, validación empaquetada,
congelación, aprobación, autorización de publicación y publicación efectiva), decisiones previas
incorporadas con su texto (§5) y decisiones que siguen pendientes (§6). Los registros R1 y R3 llevan
una nota «Actualización R4» al principio; su contenido de fecha no cambia.

## 3. Identidad de la release y política de publicación (R4.2)

### 3.1 Decisión

El autor fijó `v1.2.3` → `T` y adoptó «etiqueta = commit fuente construido» como política general
(registro de aprobación, anexos A y C). El [expediente](geocedg_1_2_3_publication_dossier.md) ya no
cita el último descendiente documental como destino de la etiqueta: §4–§7 ponen la etiqueta sobre `T`
y `main` sobre `P`.

### 3.2 Formalización documental y compatibilidad

La política queda formalizada en el documento que gobierna los registros de release,
[`docs/releases/README.md`](../releases/README.md), sección «Release identity: the tag names the built
source commit». Es un documento de la clase `DOCUMENTARY` para `documentary-descendant.ps1` (§9), por
lo que no cambia ninguna entrada ejecutable ni normativa de `T`.

| Contrato vigente | Qué dice | Compatibilidad con «etiqueta = `T`» |
|---|---|---|
| `geocedg/specs/packaging/windows-packaging.md`, «Product metadata and the installed distribution record» (PM-4, PM-5) | el builder rechaza empaquetar salvo que el commit incrustado en `desktop.jar` sea el `HEAD` del repositorio; `source_revision` del registro de distribución es ese commit; la fecha de versión nunca se calcula a partir de una etiqueta | compatible y coherente: la etiqueta nombra el mismo commit que ya ligan los paquetes. En 1.2.3, `source_revision` = `T` (registro del candidato §3) |
| Misma especificación, «Release gate» | construir no es publicar; una release, una etiqueta o la distribución de binarios son una decisión autoral separada | compatible: la política no autoriza nada; la etiqueta sigue exigiendo la autorización de publicación |
| `AGENTS.md` §8.1 | promoción de `main` al candidato aprobado por avance rápido no forzado, con la secuencia de comprobaciones de la base remota | compatible: §8.1 no regula etiquetas. `main` avanza a `P`, que el autor nombrará en la autorización de publicación; `origin/main` `b834585f` es antecesor de `T` y de `P` |
| ADR 0025 (cierres de fase) | la etiqueta anotada de fase apunta al destino que fija la política de cada fase | sin conflicto: rige etiquetas de fase, no de versión |
| `docs/releases/README.md` (reglas previas) | un registro describe un commit antecesor y se confirma después de la release; versión y fecha iguales a `package.yml` en el commit de la release | compatible: en `T`, `package.yml` declara `1.2.3` y `2026-12-01`; el registro se confirmará en un descendiente de `T` en `main` |
| Puente del libro (`tools/book/book-worktree.ps1`) | exige una etiqueta anotada alcanzable desde `origin/main`, lee `docs/releases/<etiqueta>.release.json` en `origin/main` y comprueba que su `commit`, su `tree` y `package.yml` en el commit etiquetado coinciden (`tools/book/book-worktree.ps1`, líneas 903–994 y 1025–1059; sin cambios desde `v1.2.2`) | compatible: `T` desciende de `b834585f` y será antecesor de `main`; el registro de release irá en `main` con `commit` = `T`. Precauciones en la [ficha de transición](geocedg_1_2_3_book_transition_sheet.md) §3 |

Las etiquetas históricas no cambian: `v1.2.2` sigue sobre `1b54ff95`, descendiente documental de su
commit construido `a6562fa30`, conforme a la convención entonces vigente.

### 3.3 Propuesta normativa (no aplicada)

El autor pidió formalizar la política «empleando los documentos normativos existentes». La autoridad
normativa de la publicación de binarios es `geocedg/specs/packaging/windows-packaging.md`
(«Release gate»). Un cambio bajo `geocedg/specs/` es de la clase `NORMATIVE` para
`documentary-descendant.ps1`; además, `tools/agent/checks/packaging-product.ps1` (línea 297) lo cita
como entrada obligatoria, lo que lo hace `EXECUTABLE`. En un descendiente de `T` daría
`REQUIRES_DECISION` y comprometería la reutilización de la verificación de `T` para `P`. Por eso, conforme a la instrucción (R4.2, último
párrafo), la especificación **no se modifica** en la línea de 1.2.3 y se prepara esta propuesta:

```markdown
**Release identity.** A public release tag `v<MAJOR>.<MINOR>.<PATCH>` is an annotated tag that
peels to the technical release commit: the commit whose clean tree built the published packages.
It equals the `source_revision` of `build-manifest.json` and of the installed distribution record,
the commit embedded in `desktop.jar` with state `CLEAN`, and the commit on which the release
verification was accepted. `main` may advance to a later commit that is a documentary-only
descendant of it, as classified by `tools/agent/documentary-descendant.ps1`; the tag never moves to
that descendant. Historical tags are not moved. Release records follow `docs/releases/README.md`.
```

| Aspecto | Propuesta |
|---|---|
| Ubicación | párrafo nuevo al final de «Release gate» de `geocedg/specs/packaging/windows-packaging.md` |
| Momento | después de publicar 1.2.3, en un commit de mantenimiento sobre `main`, con autorización del autor |
| Verificación prevista | la que fije el clasificador vigente para una entrada citada por `packaging-product.ps1`: como mínimo `STATIC` y `PACKAGING` (comprobación del producto, sin construir paquetes nuevos); el texto no cambia ninguna regla ejecutable |
| Alternativa | dejar la política sólo en `docs/releases/README.md`, que ya la recoge |
| `AGENTS.md` | no se toca: su cambio es una tarea propia de gobierno del autor (`CLAUDE.md`). Si el autor la quiere también en §8.1, la frase anterior sirve de base |

## 4. Roadmap (R4.3)

[`docs/roadmap/geocedg_roadmap.md`](../roadmap/geocedg_roadmap.md), versión documental 5.115 → 5.116. Cambios, todos
aditivos o de navegación, con ediciones que conservan los bytes y los finales de línea del resto del
fichero:

| Cambio | Contenido |
|---|---|
| §0 nuevo, «Estado consolidado del proyecto tras GeoCeDG 1.2.3 (R4)» | los ocho elementos pedidos: capacidades implementadas y aprobadas (§0.2), fases cerradas y baselines (§0.3 y §15), diseñado y no autorizado (§0.4), bloqueado y dependencias (§0.5), deudas (§0.6 y [registro de deudas](../roadmap/geocedg_debt_register.md)), investigación y desarrollo futuro (§0.7), dependencias entre fases restantes (§0.8) y condiciones de reanudación (§0.9); además, la relación de los documentos parciales, históricos o supersedidos con la autoridad vigente (§0.10) |
| Filas de cabecera | «Versión publicada y `main`» lleva delante el estado del candidato 1.2.3 (aprobado, no publicado); «Estado actual», «Última fase cerrada», «Última fase ejecutada» y «Siguiente puerta» se reducen a su valor vigente. Su texto completo hasta 5.115 (unos 92 000 caracteres) se conserva sin cambios en el apéndice C |
| §15 | filas G4 y G4/G4R: el bloqueo de redistribución de su cierre se completa con la aprobación posterior de PROFILE NC; fila G9 del panorama: «extensión pre-G9B en diseño» pasa a «tracks pre-G9B cerrados»; cinco filas nuevas en «Estado consolidado» (PRE-G9B-R y R6-plus, PRE-G9B-CU, PRE-G9B-MAINT, versiones publicadas y 1.2.3) |
| G9B | nota de la revisión de reanudación (§6 de este registro), sin cambio de estado |
| Entrada del 2026-12-02 | aprobación autoral del candidato y consolidación R4 |

No cambia ningún estado de fase ni el alcance de ninguna fase futura. Las identidades y estados
históricos permanecen. La deriva del riesgo G9-R4 en el párrafo de la puerta global G9 no se corrige:
su corrección es la tarea documental separada que decidió el autor (DEC-R7-D6); §0.5 remite a su
estado vigente. `tools/agent/repository-state.ps1` sigue leyendo una sola vez cada etiqueta de la
cabecera y el identificador de la última fase cerrada (`PRE-G9B-MAINT-A-DXF-BATCH`).

## 5. Deudas (R4.4)

[Registro de deudas y limitaciones](../roadmap/geocedg_debt_register.md), documento vivo subordinado al
roadmap. Reconciliación de sólo lectura sobre los registros canónicos (cierres de DXF-BATCH, O1-B, O9,
INTEROP, A-N2, segunda ola, B5a, U2-R1, 1.2.0–1.2.2, CU10, R6-plus, R7 y los registros de 1.2.3), hecha
por un agente delegado y revisada por el coordinador.

- **Contenido:** 133 entradas abiertas en siete grupos (DXF-BATCH y verificador O1-B; interoperabilidad,
  DXF, B-spline y referencias; Locus V2 y métricas; interfaz, localización y textos; infraestructura de
  verificación; licencias y distribución; investigación y puerta G9) y 20 resueltas o históricas. Cada
  entrada tiene identificador (los propuestos se marcan `(prop.)`), origen, naturaleza (deuda funcional,
  deuda de validación, limitación conocida, mejora futura o restricción de distribución), evidencia,
  estado con su fuente decisoria, impacto, reapertura, dependencias y ubicación propuesta.
- **Resueltas:** D-INFRA (resolución aceptada por el autor; `INFRA_UNIT` aceptado sobre `T`; llega a
  `main` con la publicación) y D-CHK (publicada en `b834585f`), entre otras.
- **D-PKG-VERIFY:** satisfecha para 1.2.3. La obligación de registrar una prueba canónica de BT-74 es
  la deuda separada D-BT74-REG, con las condiciones de reapertura y repetición que el autor aceptó.
- **Hallazgos no recogidos en la tabla P0 §6:** DT-2 (splines cerradas guardadas por AutoCAD con
  `70 = 15` rechazadas, también en el lote) y DT-1; `Assert-GeoCeDGUpstreamBoundary` falla en la base
  con unos 100 ficheros GeoCeDG sin registrar en `docs/upstream/modified-files.yml`; el fichero de
  argumentos de `GeoCeDGExpertWorker` (O1-B §10); OBS-123-2; P-4 (aviso de guardado especificado y no
  cableado); y los registros heredados que P0 §6 no cubría (CU10 §5, R6-plus, R7, 1.2.0–1.2.x, plan A–E
  §5, segunda ola §H), que el registro referencia.
- **Discrepancias e identificadores ambiguos:** §9 y §10 del registro. Las que creaban las decisiones
  del autor del 2026-12-01 y 2026-12-02 quedan resueltas por el registro de aprobación §5.

Ninguna prueba pendiente se ha completado y ninguna corrección se ha desarrollado.

## 6. Reanudación futura de G9B (R4.5)

**Estado sin cambio: `G9B — DESIGNED — NOT AUTHORIZED`.** Revisión de sólo lectura: no genera diseño,
no selecciona familias, no registra perfiles ni edita prompts, especificaciones o ADR. El cierre de
1.2.3 no autoriza G9B.

### 6.1 Diseño, contratos y ADR vigentes

| Autoridad | Contenido para G9B |
|---|---|
| `AGENTS.md` §12, §14 y §17 | identidad espacial, roles de proyección, suficiencia canónica por tipo («the number of views alone is never a sufficiency test»), estados dinámicos, serialización bajo `cedg.spatial.semantics`, vista 3D derivada; suite espacial de invariantes |
| `geocedg/specs/spatial/g9-spatial-projection-semantics.md` (`NORMATIVE / AUTHOR APPROVED`, G9P) | §6: requisitos de suficiencia de punto, recta, segmento y rayo, vector, plano, circunferencia, cónica y curva espacial; §9: todo queda tras el flag; §10: G9B puede implementar esquemas canónicos aprobados uno a uno tras G9A3 |
| `docs/architecture/g9_projection_sufficiency_and_primitives.md` | política numérica, esquemas por tipo, obligaciones de reproyección, trazas dinámicas y frontera de promoción: cada familia necesita esquema aprobado, fixtures analíticos, degeneraciones dinámicas, pruebas de XML y ciclo de vida y reproyección determinista |
| `docs/validation/g9_spatial_validation_and_benchmark_plan.md` | diseño de validación aprobado y no ejecutado, con la matriz por familia de §7 |
| ADR 0010, 0011, 0012, 0016, 0026, 0029 y 0039 | autoridad por rol e identidad durable; ciclo de vida y cadena `G9A1 → G9A2 → G9A3 → G9B → G9C` sin dependencia de G9U1; workspaces; documento nativo; redefinición avanzada; registros de identidad de construcción; ejes reservados. No existe un ADR propio de G9B ni de una familia |

El diseño aprobado es suficiente como punto de partida. No hace falta un diseño nuevo antes de la
decisión de entrada.

### 6.2 Dependencias y baseline

| Elemento | Clase | Estado |
|---|---|---|
| Cierre de G9A3 | dependencia semántica dura | **satisfecha**: `PASS — AUTHOR APPROVED`, etiqueta `geocedg-g9a3-pass`, antecesora de `main` |
| «El contrato de primitivas» | dependencia semántica dura | **pendiente de identificación** (D-123-6): tres fuentes lo nombran de forma distinta (roadmap, «approved primitive proposal» del plan G9P y el prompt); los candidatos son la especificación §6 y la arquitectura de suficiencia |
| G9U0, G9U1, A1–A7, tracks PRE-G9B (S/D/P, R, CU, MAINT), publicación de 1.2.3, trabajo CU7, prioridad del libro | orden de ejecución o calendario | no son dependencias |
| Riesgo `G9-R4-PERIODIC-QUARANTINE-NATIVE-ROUNDTRIP` | puerta del cierre global de G9, no de entrada | `RESOLVED` en `PRE-G9B-R1-R1`; la sección «Puerta global G9» aún lo describe como pendiente (deriva conocida `OBS-R7-G9R4-LIVING-DOC-DRIFT`, corrección decidida como tarea aparte en DEC-R7-D6) |
| D-CU2 | deuda | sólo impediría un `FINAL` |
| Baseline de partida | — | `main` publicado vigente al reanudar (hoy `b834585f`; después, el que contenga `v1.2.3` → `T`). Entre `b834585f` y `T` no cambia nada espacial. El piloto G9A sólo cubre el punto; `cedg.spatial.semantics` es `experimental` y está desactivado, ningún código de producción lo lee y no existe superficie pública de creación espacial. No hay `PHASE G9B` en el registro de verificación |

### 6.3 Prompt canónico

`.github/prompts/tasks/g9b-canonical-primitive-projections.prompt.md` («PROPOSED FUTURE PROMPT —
UNEXECUTED AND NOT AUTHORIZED», 2026-08-16) es anterior a las autoridades vigentes. Se registran sus
desajustes sin editarlo (`CLAUDE.md` prohíbe editar prompts como efecto de otra tarea):

| Id | Desajuste |
|---|---|
| F1 | habla de verificación «composed» (alias heredado de `INTEGRATION`); no existe `PHASE G9B`, y el roadmap deja el perímetro para el momento de la selección |
| F2 | su hash está fijado en `geocedg/validation/g9p/g9p-prompt-catalog.json` y lo comprueba el verificador histórico `verify-g9p-design.ps1`: editarlo rompería esa comprobación histórica |
| F3 | «Start as soon as G9A3 is approved», superado por el orden de ejecución elegido por el autor |
| F4–F5 | redacción distinta del contrato de primitivas; sin campo para el primer slice elegido ni para la base exacta |
| F6 | no sigue la plantilla vigente (`task-template.prompt.md`); `STATIC` no valida prompts de tarea |
| F7–F9 | no menciona el flag ni la madurez, las enmiendas posteriores (ADR 0026, 0029, 0039; §8.2–§8.3) ni la regla de `FINAL` |

Los prompts de G9C y G9U2 comparten F1, F2 y F6. Reconciliarlos es una tarea de la capa de gobierno con
autorización propia.

### 6.4 Riesgos e incógnitas

- D-123-6 sin resolver.
- Cabeceras de estado desfasadas en la especificación espacial (estado del producto, §8.2, §8.3) y en
  `g9_spatial_semantic_model.md`: un expediente que las cite podría describir mal la madurez.
- El orden de familias, los nombres XML y Java, los umbrales numéricos, la interfaz de migración y los
  techos de benchmark siguen abiertos en las fuentes. El modo spatial-defined está diferido; la cónica
  necesita homografías de plano o primitivas equivalentes; la curva espacial, un parámetro común
  genuino.
- El flag no lo lee ningún código: una superficie G9B protegida tendrá que definir cómo se aplica.

### 6.5 Condiciones para una futura autorización (según las fuentes)

1. Decisión explícita del autor, con base exacta.
2. «El contrato de primitivas» identificado y, en su caso, aprobado.
3. Primer slice elegido por decisión autoral separada; el stage de cada familia, aprobado uno a uno.
4. Evidencia de promoción por familia (esquema, fixtures, degeneraciones, XML y ciclo de vida,
   reproyección determinista) y la suite espacial de `AGENTS.md` §14.
5. Diseño antes que código (`AGENTS.md` §9).
6. Perímetro de verificación fijado en la selección (`CORE + FOCUSED`; `FINAL` sólo con autorización).
7. Invocación explícita de un prompt canónico versionado; que deba reconciliarse antes es una
   inferencia, no un requisito escrito.
8. Protección por flag y madurez experimental.

### 6.6 Primera actuación razonable al reanudar

Sólo con encargo expreso del autor: el expediente documental **E.5 `G9B-ENTRY-DOSSIER`** del
[plan A–E](../architecture/geocedg_1_2_3_program_plan_candidate.md), planificado y aplazado fuera de
1.2.3 (D-P0-5), sobre el `main` publicado en ese momento y verificado sólo con `STATIC`. Plantearía
D-123-6 como pregunta cerrada, con los candidatos y su estado de aprobación, y una tabla de hechos y
preguntas (evidencia de G9A3, F1–F10, cabeceras desfasadas, deriva G9-R4). No seleccionaría slice, no
registraría `PHASE` y no editaría prompts, especificaciones ni el roadmap.

El expediente R3 enumeraba como «dependencias registradas» de G9B el trabajo CU7 y la prioridad del
libro; su revisión R4 ya no lo hace, porque son calendario y no dependencias.

## 7. Transición editorial (R4.6)

[Ficha técnica de transición a `geocedg_book`](geocedg_1_2_3_book_transition_sheet.md). Actualiza la nota
de transición P0 §8 con el candidato aprobado y la etiqueta sobre `T`, y comprueba la coherencia con
el puente vigente por lectura de su código (sin ejecutarlo): la topología «etiqueta en `T`, `main` en
`P`» es compatible, porque el puente exige que la etiqueta sea alcanzable desde `origin/main`, lee el
registro de release en `origin/main` y comprueba el registro y `package.yml` contra el commit
etiquetado. La ficha registra seis precauciones para la publicación y la adopción; la principal es que
un registro `v1.2.3.release.json` incoherente haría fallar el puente para todas las referencias.

`geocedg_book`, su roadmap, su ledger y su verificador no se han modificado. La adopción editorial de
1.2.3 queda para después de la publicación y es una operación propia del libro.

## 8. Inmutabilidad de `T` y de los artefactos

- `T` = `503994b68553940b33b800d0281214eedbbfe8e6`, árbol `3408f843952cd2f40f0c071e47de916dc2429521`,
  sin cambios: R4 sólo añade descendientes de `D`, y la diferencia `T..` es exclusivamente documental
  (§9).
- Los nueve artefactos, la app-image y las cuatro carpetas de evidencia de 1.2.3 se recomprobaron el
  2026-12-02 antes de cualquier cambio (§1). Ningún fichero congelado ni ningún `SHA256SUMS` se ha
  modificado ni regenerado. La evidencia nueva de R4 y R5 va en una carpeta distinta,
  `artifacts/agent/geocedg-1.2.3-r4-r5/`.
- Ningún cambio de R4 afecta a la identidad técnica del producto: no se tocan código, pruebas,
  `package.yml`, especificaciones, ADR, contratos ni recursos. La formalización normativa que sí lo
  haría se deja como propuesta (§3.3).

## 9. Verificación (R4.7)

Clasificador vigente: `tools/agent/documentary-descendant.ps1`. Los cambios de R4 son exclusivamente
documentales:

- `docs/validation/geocedg_1_2_3_author_approval_record.md`,
  `geocedg_1_2_3_book_transition_sheet.md` y este registro (nuevos);
- `geocedg_1_2_3_publication_dossier.md`, `geocedg_1_2_3_release_candidate_record.md` y
  `geocedg_1_2_3_release_consolidation_record.md` (revisión o nota de actualización);
- `docs/roadmap/geocedg_roadmap.md` y `docs/roadmap/geocedg_debt_register.md` (nuevo);
- `docs/releases/README.md`.

Comprobaciones previstas para el commit de R4: `git diff --check`, `STATIC` sobre el commit y
`documentary-descendant.ps1 -TechnicalCommit 503994b68553940b33b800d0281214eedbbfe8e6
-DocumentCommit <commit R4>`, que debe dar `DOCUMENTARY_ONLY`. Con ese resultado, la verificación de
`T` se reutiliza sin repetir `INFRA_UNIT`, `PHASE`, `INTEGRATION`, `PACKAGING` ni `FINAL`. Sus
resultados constan en el registro de R5 y en la entrega del coordinador (un documento no puede citar su
propio commit).
