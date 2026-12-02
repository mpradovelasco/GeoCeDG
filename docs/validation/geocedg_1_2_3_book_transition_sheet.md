# GeoCeDG 1.2.3 — Ficha técnica de transición a `geocedg_book`

```text
FICHA PREPARATORIA — NO MODIFICA geocedg_book — ADOPCIÓN EDITORIAL NO DECIDIDA
GeoCeDG 1.2.3: candidato aprobado por el autor (2026-12-02), NO PUBLICADO
baseline editorial vigente del libro: PUBLIC_RELEASE:v1.2.2 (1b54ff95…)
```

| Campo | Valor |
|---|---|
| Carácter | Ficha breve de R4.6. Actualiza la [nota de transición P0](geocedg_1_2_3_consolidated_status_record.md) §8, que es el mecanismo de coordinación previsto (etapa «transición al libro» del [registro R1](geocedg_1_2_3_release_consolidation_record.md) §2), con el candidato aprobado y la política de etiquetas. No sustituye al puente técnico-editorial ni al ledger del libro |
| Autoridades del puente | [`docs/developer/book_repository_workflow.md`](../developer/book_repository_workflow.md), `tools/book/book-worktree.ps1` (sin cambios entre `v1.2.2` y `T`), [`docs/releases/README.md`](../releases/README.md) y `tools/book/schemas/release-record.schema.json` |
| Frontera | El libro, su roadmap, su ledger (`editorial/source-mapping/TECHNICAL_BASELINES.json`) y su verificador no se modifican desde GeoCeDG. La adopción de 1.2.3 es una operación editorial propia que el autor autoriza en el libro, después de publicar la release |
| Método | lectura del código del puente y comparación de objetos Git; el puente no se ejecutó |

## 1. Identidad técnica

| Elemento | Valor |
|---|---|
| Candidato técnico `T` | `503994b68553940b33b800d0281214eedbbfe8e6`, árbol `3408f843952cd2f40f0c071e47de916dc2429521`; versión `1.2.3`, fecha `2026-12-01`, PROFILE NC; aprobado por el autor el 2026-12-02 ([registro de aprobación](geocedg_1_2_3_author_approval_record.md)) |
| Etiqueta futura | `v1.2.3`, anotada, sobre `T` (no sobre el commit de `main`) |
| `main` futuro | un descendiente exclusivamente documental `P` de `T`, con los registros de aprobación, publicación y release |
| Verificación sobre la referencia | `STATIC`, `INFRA_UNIT`, `PHASE PRE-G9B-R6-PLUS-G`, `PHASE PRE-G9B-CU9`, `INTEGRATION` y `PACKAGING` aceptados sobre `T` mismo; `FINAL` no ejecutado (`CORE + FOCUSED`). En 1.2.2 la referencia era un descendiente documental del candidato verificado; en 1.2.3 la relación se invierte |
| Baseline editorial vigente | `PUBLIC_RELEASE:v1.2.2` → `1b54ff95…`, aceptada en BOOK-122-REFRESH |

## 2. Cambios funcionales desde `v1.2.2`

1.2.3 contiene el producto de `main` `b834585f` (línea PRE-G9B-MAINT) y no añade funciones después
([registro de estado P0](geocedg_1_2_3_consolidated_status_record.md) §2).

| Área | Cambio | Autoridad |
|---|---|---|
| Comandos | `BSpline[<puntos>]`, `[<puntos>, <grado>]`, `[<puntos>, <grado>, <nudos>]`: grado 1–7, como máximo 128 puntos de control; exige el acceso a Locus V2 y hereda su condición experimental | `geocedg/specs/curves/bspline-2d.md` (`bspline-2d/v1`), ADR 0043 |
| Herramientas y menús | **Archivo → Insertar → Importar referencia DXF…** y **Gestionar referencias DXF…** (detalles, mostrar u ocultar, renombrar, exportación, quitar, **Convertir en B-spline**, **Aproximar…**); importación por lotes con un único paso Deshacer; panel único de Punto (Punto, Punto en objeto, Punto sobre Locus V2 desde referencia) e iconos propios de longitud total, parcial y Spline V2 cerrada | `geocedg/specs/import/*`, `geocedg/specs/export/dxf-reference-export.md`, ADR 0044–0046 |
| Exportación | las referencias importadas se exportan como `SPLINE` en su propia capa; las construcciones siguen sin `SPLINE` exacto | `dxf-reference-export.md`, `geometry-export-foundation.md` (A-GEF-1) |
| Conducta cambiada | una longitud sobre una ruta condicionada de Locus V2 queda indefinida, con diagnóstico, cuando su evaluación muestra una firma de salto (B5a) | `geocedg/specs/locus/locus-v2-metrics.md` §28.3.1 |
| Persistencia | entrada opcional `geocedg_references.xml` en el `.cedg` (`cedg-reference-store/v1`); registro XML de `BSpline` | `geocedg/specs/ui/native-document-identity.md`, ADR 0044 |

## 3. Compatibilidad con el puente técnico-editorial

La topología «etiqueta en `T`, `main` en `P`» es compatible con el puente vigente: sólo exige que la
etiqueta anotada sea alcanzable desde `origin/main` (`T` desciende ya de `b834585f`), lee el registro
de release en `origin/main` y comprueba que el registro y `package.yml` coinciden con el commit
etiquetado. Riesgos que la publicación y la adopción deben cuidar:

| # | Riesgo | Precaución |
|---|---|---|
| 1 | Un `docs/releases/v1.2.3.release.json` incoherente, o una línea `Commit:`/`Tree:` del mensaje de la etiqueta distinta de `T`, hace que el puente falle para todas las referencias, incluida `v1.2.2` | comprobar el registro campo a campo antes de publicarlo: `tag.object` = objeto de `v1.2.3`, `commit` = `T`, `tree` = `3408f843…`, `version` `1.2.3`, `version_date` `2026-12-01`, sólo claves del esquema |
| 2 | El ledger del libro debe fijar `T`, no `P` | registrar `P` produce `TECHNICAL CONTRADICTION` |
| 3 | La evidencia de calidad release exige un checkout limpio exactamente en `T` | exportarla desde un worktree limpio en `T`, no desde `main` |
| 4 | Una etiqueta `geocedg-*-pass` posterior, más cercana a `main`, desplazaría a `v1.2.3` en la selección por defecto | usar `-ReferenceTag v1.2.3`, como en 1.2.1 y 1.2.2 |
| 5 | El estado de fase del candidato se lee del roadmap en `T`, cuya fila «Siguiente puerta» dice que la versión sigue en `1.2.2` | inherente a `T` y no corregible sin cambiarlo; el libro no debe leer esa fila como estado de publicación |
| 6 | Entre la etiqueta y el registro, `v1.2.3` es inelegible y el puente sigue en `v1.2.2` | ventana inocua |

Estado esperado después de publicar y antes de adoptar: `EDITORIAL BASELINE STALE` (cambian 9 de las
10 categorías del fingerprint; sólo `bundle_source_provenance` queda igual). Después de adoptar `T`:
`ALIGNED`, con `MAIN AHEAD OF PUBLISHED REFERENCE` por `P`.

El verificador del libro fija 1.2.2 literalmente (ledger, `evidence_basis`, revisiones y marca del mapa
de evidencias). La operación de adopción tendrá que cambiar en un mismo paso autorizado el ledger, el
verificador y el mapa generado. Esa operación pertenece al libro.

## 4. Documentación de usuario EN/ES

Secciones nuevas: §7.8 (curvas B-spline a partir de puntos de control), §7.9 (qué garantiza una
B-spline) y §11.12 (referencias DXF importadas, sólo lectura). Renombrada y reescrita: §8.1 («Crear un
punto sobre una curva»). Modificadas, entre otras: §6.9 (B5a), §9.3 (extremos), §11.11 (frontera de la
exportación DXF), §16.2 (sintaxis de `BSpline`) y §1.2–§1.3 (versión 1.2.3, fecha 2026-12-01). En `T`,
las líneas de B5a son EN 1243–1244 y ES 1310–1311. La nota P0 §8 citaba 1242–1243 y 1309–1310, que son
las de `b834585f`.

## 5. Compatibilidad de documentos

- Los documentos de 1.2.2 se abren en 1.2.3 sin conversión.
- 1.2.2 y anteriores no abren documentos con `BSpline`. Abren documentos con referencias, pero las
  ignoran y las pierden al guardar (guía EN §11.12, ES §11.12).
- Una longitud que 1.2.2 daba como número puede aparecer indefinida en 1.2.3 (B5a).

## 6. Límites que el libro debe respetar

- Las limitaciones de las [notas aprobadas](geocedg_1_2_3_publication_dossier.md) §2: aproximación
  sin pesos racionales (no es NURBS nativa), sólo `SPLINE` 2D, referencias de sólo lectura, admisión de
  memoria conservadora y duración calibrada en un equipo, fase final no cancelable, lote rechazado
  durante la reproducción del Protocolo, unos 4 s por alta, renombrado o borrado con 13 600 filas,
  textos del diálogo DXF ampliado en inglés, OBS-123-1 y las limitaciones de 1.2.2 sobre Locus V2
  condicionado.
- Las deudas abiertas del [registro de deudas](../roadmap/geocedg_debt_register.md).
- Madurez: `cedg.locus.v2` sigue `experimental` (activada por defecto en GeoCeDG) y `BSpline` depende de
  ella; `cedg.spatial.semantics` sigue `experimental` y desactivada; `geocedg/features` no cambia
  desde 1.2.2.
- Cabeceras de especificaciones que no deben citarse literalmente como estado: `bspline-2d.md` («MAINT-A2
  is not authorized», aunque A2 se aprobó), `dxf-batch-import.md` («NORMATIVE CANDIDATE…», aunque
  DXF-BATCH está cerrado), la frase «It is not in force» del cuerpo de `locus-v2-metrics.md` §28.3.1 y
  la nota «session references R-a only» de `import.dxf-reference` en el perfil. El estado se toma de
  los registros de cierre.

## 7. Capacidades que no pueden presentarse como implementadas

NURBS semánticas nativas y `bspline-2d/v2` racional; exportación `SPLINE` exacta de construcciones;
entidades DXF distintas de `SPLINE` 2D; actualización dinámica de aproximaciones; sustitución explícita
de referencias; la retirada al final de una redefinición (B2-F1, adoptada como norma y no
implementada); semántica espacial por defecto; G9B, G9C, G9U2 y G10 productivo; perfil comercial.

## 8. Correspondencias técnicas que previsiblemente necesitarán actualización editorial

Rutas de GeoCeDG citadas por el libro que cambian entre `1b54ff95` y `T`:
`apps/geocedg/application-profile.yml`, `docs/roadmap/geocedg_roadmap.md`, las guías EN/ES,
`geocedg/specs/locus/locus-v2-metrics.md`, `geocedg/specs/export/dxf-curve-fidelity-and-approximation.md`,
`geocedg/specs/export/geometry-export-foundation.md`, `geocedg/specs/packaging/windows-packaging.md`,
`geocedg/specs/ui/native-document-identity.md` y `geocedg/validation/pre-g9b-r6/ggbscript-capability-matrix.json`.
Las demás rutas citadas no cambian.

| Afirmación del libro (identificador del libro) | Cambio en 1.2.3 | Actualización probable |
|---|---|---|
| Longitud condicionada utilizable con garantía `ESTIMATED` (CL-35, CL-30) | B5a: puede quedar indefinida con diagnóstico | CH05 §5.6 y CH29 §29.5 |
| Citas de la guía §6.9 y puntos por clic | §6.9 modificada; §8.1 renombrada; panel único de Punto | revisar las citas; CH05 |
| «Exact `SPLINE` export still not implemented» (CL-15) | sigue cierto para construcciones; las referencias importadas se exportan como `SPLINE` | matizar en CH07 |
| Importación DXF como línea futura (CH32 §32.6) | importación `SPLINE` 2D implementada y acotada, con conversión y aproximación | separar lo implementado de lo futuro (NURBS, A3, otras entidades) |
| «No new spline family» (CH30) | nueva familia `bspline-2d/v1` sobre `GeoLocusV2`; Spline V2 intacta | decisión editorial sobre dónde presentar `BSpline` |
| Persistencia y compatibilidad (CL-03, CH28) | entrada `geocedg_references.xml`; 1.2.2 no abre `BSpline` y pierde las referencias | CH28 |
| Versión de referencia 1.2.2 (CL-26 y documentos de entrada de BOOK-W1) | 1.2.3 | sólo tras la adopción autorizada |
| La verificación del commit de la release es sólo `STATIC` (CH31) | en 1.2.3 la verificación completa es sobre el commit de referencia | CH31 §31.1 y §31.5 |

Contratos nuevos que el libro puede usar como fuentes: `bspline-2d.md`, `dxf-spline-reference.md`,
`reference-store.md`, `dxf-spline-approximation.md`, `dxf-reference-export.md`, `dxf-batch-import.md` y
ADR 0043–0046. Material reutilizable: guías §6.9, §7.8–§7.9, §8.1, §9.3, §11.11 y §11.12, y las guías de
smoke de RC, EXP, DXF1, UX-R1 y DXF-BATCH. Los DXF del autor usados en los smokes no están en el
repositorio.

## 9. Después de publicar

1. Registrar la release (`docs/releases/v1.2.3.release.json`) con las precauciones del §3.
2. El autor decide en `geocedg_book` si adopta `v1.2.3` y autoriza esa operación editorial.
3. Esta ficha no se actualiza con la identidad publicada salvo que el autor lo pida. La identidad
   publicada consta en el registro de release.
