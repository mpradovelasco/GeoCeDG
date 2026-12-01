# GeoCeDG 1.2.3 — Registro consolidado de estado (P0)

```text
GEOCEDG-1.2.3-P0 — DOCUMENTARY CONSOLIDATION CANDIDATE — READY FOR AUTHOR REVIEW
selfApproved = false      (este registro no aprueba nada; las aprobaciones son del autor y viven donde se citan)
version      = 1.2.2      (sin cambio; el cambio a 1.2.3 pertenece a la etapa de empaquetado)
FINAL        = NOT EXECUTED, NOT AUTHORIZED
G9B          = DESIGNED — NOT AUTHORIZED
D-P0-1       = DECIDIDA POR EL AUTOR (2026-12-01, anexo B); D-P0-2…D-P0-9 pendientes
```

| Campo | Valor |
|---|---|
| Carácter | Registro aditivo de estado. Reúne, con enlaces a sus autoridades, qué contiene GeoCeDG 1.2.3, qué falta, qué deudas quedan y en qué orden se cierra la versión. No sustituye especificaciones, ADR, registros de cierre ni el roadmap; cuando discrepa de ellos, prevalecen ellos y la discrepancia se corrige aquí |
| Encargo | «GeoCeDG — 1.2.3-P0. Reconciliación final del roadmap, consolidación documental y preparación de packaging/publicación», autorizado por el autor el 2026-12-01 |
| Línea | rama `release/geocedg-1.2.3-p0`, worktree `GeoCeDG-wt-1-2-3-p0`, creada desde `main` publicado |
| Base | `main` = `origin/main` = remoto `b834585fef608dcea9273eb2dd82571505656069` (árbol `6686c5db8c2c5ebcafd6defc99383f67bf844ac7`), comprobado el 2026-12-01 |
| Plan operativo | [plan de empaquetado, publicación y limpieza](geocedg_1_2_3_release_operations_plan.md) |
| Planificación previa | [plan A–E del programa 1.2.3](../architecture/geocedg_1_2_3_program_plan_candidate.md), `PLANNING SEQUENCE — AUTHOR APPROVED` (2026-11-27, sólo planificación), incorporado a esta línea por fusión (§9) |

## 1. Baseline publicado

| Identidad | Commit | Árbol | Hecho |
|---|---|---|---|
| Última versión publicada | `v1.2.2`: objeto de etiqueta `7a8e12b8fb6ea2aa2641597ed5918dd90da99edd` sobre `1b54ff95dc1d72e3acef29035b2defd1ed8658e1` | `76f84c1769799a6b1434e0c60fc6aa12ba613f12` | publicada el 2026-11-23, Windows x64 sólo PROFILE NC ([registro](../releases/v1.2.2.release.json)) |
| `main` publicado | `b834585fef608dcea9273eb2dd82571505656069` | `6686c5db8c2c5ebcafd6defc99383f67bf844ac7` | 195 commits sobre `v1.2.2`; versión configurada `1.2.2` (`packaging/windows/package.yml`) |

Publicaciones de `main` posteriores a `v1.2.2` que este registro inscribe (avance rápido no forzado,
con las dos líneas de omisión de reglas habituales del servidor):

| Fecha | `main` anterior → publicado | Contenido | Evidencia (ignorada por Git, checkout principal) |
|---|---|---|---|
| 2026-11-23 a 2026-11-26 | `v1.2.2` → … → `9547ed7979bb91f1b4eb66a5b7122b5fb59aa35f` | registro de 1.2.2, planificación PRE-G9B-MAINT-P0, primera y segunda ola y cierre normativo A-N2 | antecesores comprobados de `main`; detalle en sus registros ([primera ola](pre_g9b_maint_first_wave_integration_record.md), [segunda ola](pre_g9b_maint_second_wave_integration_record.md)); este registro no reconstruye sus auditorías |
| 2026-11-29 | `9547ed79` → `a59f1faf12f900405c64209f719496c33b41dae1` | INTEROP + INTEROP-UX-R1 | `artifacts/agent/interop-publication-a59f1faf/` (`SHA256SUMS.txt` `ec3274fe…`, conservación ordenada por el autor) |
| 2026-12-01 | `a59f1faf` → `b834585fef60` (53 commits) | DXF-BATCH, cierre documental y D-CHK | `artifacts/agent/dxf-batch-publication-audit/` (`publication-audit.json` `f80cafe9…`, `SHA256SUMS` `ae6c306c…`); remoto, `origin/main` y `main` local con el mismo commit y árbol |

Evidencia técnica vigente de ese `main` (se reutiliza; no se repite):

| Commit | Perfil | Resultado |
|---|---|---|
| `ed35b4e80380561d6119d46fd324e6ab2892c9d1` (árbol `c9f41e15…`), candidato técnico | `STATIC` | `verification-e3497733d1ce4fa79f4cd486250033c8`, `ACCEPTED` |
| ídem | `PHASE PRE-G9B-MAINT-A-DXF-BATCH` | `verification-f255a56d7b5f4a8da78fbcf7bbf2a7a0`, `ACCEPTED` (316 Desktop + 136 compartidas) |
| ídem | `INTEGRATION` | `verification-e9cc39bd776046b895da6da033a94fe4`, `ACCEPTED` 18/18, `checkstyle.desktop-test` `DIAGNOSTIC_CLEAR` |
| ídem | `INFRA_UNIT` | `verification-c80ea9373d78491bbd35e77aa839c355`, `REJECTED` sólo por D-INFRA (§6) |
| `b834585f`, descendiente documental de `ed35b4e8` | `STATIC` | `verification-0179440428d14c0ab570eeb6056fdcc0`, `ACCEPTED` |

Fuente: [registro D-CHK](pre_g9b_maint_a_dxf_batch_dchk_corrective_record.md). Los resultados de
INTEROP y de las olas anteriores están en sus registros de cierre.

## 2. Contenido de GeoCeDG 1.2.3

1.2.3 es una versión de consolidación y distribución: **contiene exactamente el producto de `main`
`b834585f`**, más las correcciones documentales y de metadatos de §3. No añade funciones.

Capacidades nuevas respecto de 1.2.2, todas cerradas por el autor y publicadas:

| Incremento | Capacidad observable | Autoridad |
|---|---|---|
| `PRE-G9B-MAINT-N1`, `B5a`, `B5a-R1` | política numérica de detección de saltos en la dirección de la cuerda de Locus V2 (`locus-v2-metrics.md` §28) | [decisión B5a](pre_g9b_maint_b5a_author_decision_record.md) |
| `PRE-G9B-MAINT-U2-R1` | incremento de interfaz Desktop U2 con su corrección R1 (tres iconos SVG propios) | [aprobación U2-R1](pre_g9b_maint_u2_r1_author_approval_record.md) |
| `PRE-G9B-MAINT-A-N1`, `A2` | comando `BSpline` (`bspline-2d/v1`, ADR 0043) | [decisión A2](pre_g9b_maint_a2_author_decision_record.md) |
| `PRE-G9B-MAINT-A-DXF0` y R1 | importación de entidades DXF `SPLINE` como referencias de sólo lectura (Archivo → Insertar) | [decisión A-DXF0](pre_g9b_maint_a_dxf0_author_decision_record.md) |
| INTEROP (RC, EXP, DXF1) e INTEROP-UX-R1 | almacén de referencias en el documento `.cedg`, exportación DXF de referencias, conversión exacta y aproximación A-DXF1, gestor «Gestionar referencias DXF…» | [cierre conjunto](pre_g9b_maint_interop_joint_closeout_report.md), [decisiones AD-1…AD-10](pre_g9b_maint_interop_author_decisions.md) |
| DXF-BATCH (S6, O1-B, D-CHK) | importación DXF por lotes en un único paso de Deshacer/Rehacer, con estimación, admisión de memoria, cancelación con restauración completa, verificación del archivo de recuperación en una JVM separada y refresco incremental del Protocolo de construcción | [registro de cierre](pre_g9b_maint_a_dxf_batch_closeout_record.md), [contrato](../../geocedg/specs/import/dxf-batch-import.md), ADR 0046 |

Lo que 1.2.3 **no** contiene y no debe describirse como implementado: NURBS semántica nativa
(`MAINT-A-R`), A-DXF1b, exportación DXF `SPLINE` de construcciones (`MAINT-A3`), entidades DXF
distintas de `SPLINE` 2D, actualización dinámica de aproximaciones, sustitución explícita
(`MAINT-S1/S2`), semántica espacial por defecto, G9B, G9C, G9U2 y cualquier perfil comercial.

## 3. Qué falta para publicar 1.2.3

| # | Pendiente | Tipo | Etapa (§5) |
|---|---|---|---|
| 1 | Revisión autoral de este paquete P0 y decisiones D-P0-2…D-P0-9 (§10; D-P0-1 decidida el 2026-12-01) | decisión | R1 |
| 2 | Correcciones de guías EN/ES, índice, README y manual de operaciones ([plan §3](geocedg_1_2_3_release_operations_plan.md#3-candidato-de-release-cambios-preparados)); no se aplican en P0 porque esos ficheros son rutas de impacto de selecciones `PHASE` y se verificarán una sola vez junto con el cambio de versión | documentación ejecutable | R2 |
| 3 | Versión `1.2.3` y fecha designada por el autor en `package.yml` y sus pines | metadatos | R2 |
| 4 | Reparación de D-INFRA (dos líneas de pines), si el autor la autoriza (D-P0-2) | infraestructura | R2 |
| 5 | Paquete `NC` (e `INTERNAL` sólo si el autor lo pide, D-P0-6), `PACKAGING`, revisión de composición y licencias | empaquetado | R2 |
| 6 | Smoke del producto empaquetado, incluida D-PKG-VERIFY y la actualización desde 1.2.2 | smoke | R2 |
| 7 | Aprobación del release, notas EN/ES, publicación y registro | release | R3, R4 |

## 4. Reconciliación del plan A–E con el estado publicado

| Elemento del plan A–E (2026-11-27) | Estado entonces | Estado verificado en Git (2026-12-01) | Clase |
|---|---|---|---|
| A.0 INTEROP-CLOSEOUT | smokes `PASS — AUTHOR REPORTED`, cierre pendiente | `PASS — AUTHOR APPROVED` (2026-11-29, candidato `03cb9be0`), publicado en `a59f1faf` | completado y publicado |
| A.1 INTEROP-UX-R1 | candidato en verificación | cerrado con INTEROP, publicado en `a59f1faf` | completado y publicado |
| A.2/A.3 DXF-BATCH-N0/S0 | candidato bloqueado en DB-25 | superado por S0-R3, N1 y la adopción N2 (`771c45aa`), antecesores de `main` | completado y publicado |
| A.4 ROADMAP-1.2.3 | `PLANNING SEQUENCE — AUTHOR APPROVED` | sólo en ramas locales; incorporado a esta línea por fusión (§9) | aprobado como planificación; publicación pendiente con P0 |
| B.0 S0-R3, B.1 adopción, B.2 implementación | planificados | DXF-BATCH `CLOSED: DOCUMENTARY CLOSEOUT COMPLETED UNDER THE AUTHOR'S AUTHORIZATION OF 2026-12-01`, D-CHK corregido, publicado en `b834585f` | completado y publicado |
| C.1 integración y baseline | planificado | satisfecho por `main` publicado: todos los incrementos aprobados están integrados y verificados sobre `ed35b4e8`; no se repite ninguna campaña. De D-123-1 (= D-P0-1), el autor decidió el 2026-12-01 aplazar el endurecimiento de pruebas de DXF-BATCH a después de 1.2.3 (§6.2); el contenido es el de §2 y se cierra en R1 | necesario: sólo el cierre del contenido (R1) |
| D.1 guías y ayuda | planificado | guías ya documentan RC, EXP, DXF1, UX-R1 y DXF-BATCH; quedan cuatro clases de afirmaciones obsoletas (plan §3) | necesario (R2) |
| D.2 revisión legal y de composición | planificado | delta `v1.2.2..b834585f`: sin cambios de dependencias, `LICENSES/`, `NOTICE.md`, `THIRD_PARTY.md`, `packaging/` ni `tools/release/`; cambian `assets-manifest.yml` (tres iconos U2-R1), seis ficheros de idioma heredados (+21/−3 líneas de cadenas GeoCeDG) y `build.gradle.kts` de Desktop (heap de `checkstyleTest`, sólo pruebas) | necesario (R2), ligero |
| D.3 versión 1.2.3 | planificado | sin hacer; versión `1.2.2`, fecha `2026-11-22` | necesario (R2) |
| D.4 paquetes INTERNAL y NC | planificado | sin hacer | necesario (R2) |
| D.5 smoke empaquetado y actualización | planificado | sin hacer; incorpora D-PKG-VERIFY | necesario (R2) |
| D.6 expediente comercial | planificado | no necesario para 1.2.3 (sólo NC es pública) | aplazado (D-P0-5) |
| E.1–E.3 aprobación, publicación, registro | planificados | sin hacer | necesario (R3, R4) |
| E.4 reconciliación del backlog | planificado | se ejecuta como R5 | necesario después del release |
| E.5 expediente de entrada de G9B | planificado | fuera de la secuencia 1.2.3; el autor prioriza el libro | aplazado, no autorizado |
| Limpiezas 1 y 2 (§9 del plan A–E) | planificadas | limpieza global ejecutada el 2026-11-29 (20 → 6 worktrees); queda una limpieza tras 1.2.3 (R5) | necesario después del release |

Decisiones abiertas del plan A–E y su estado: D-123-0 resuelta y ejecutada (publicación conjunta de
INTEROP y UX-R1 en `a59f1faf`); D-123-1 → D-P0-1; D-123-2 (fecha de versión) → D-P0-3; D-123-3
(`FINAL`) → D-P0-4; D-123-4 (entorno de la prueba de actualización) → D-P0-6; D-123-5 (nombres) →
D-P0-8; D-123-6 (contrato de primitivas de G9B) queda con
E.5, fuera de 1.2.3; D-123-7 (limpieza 1) quedó superada por la limpieza global del 2026-11-29.

## 5. Secuencia restante

`R1 documentation freeze → R2 packaging and packaged smoke → R3 release approval → R4 publication →
R5 roadmap and worktree cleanup → R6 book handoff`. **Planificada; ninguna etapa está autorizada por
este registro.** El detalle operativo está en el [plan](geocedg_1_2_3_release_operations_plan.md).

| Etapa | Entrada | Salida | Responsable |
|---|---|---|---|
| R1 `GEOCEDG-1.2.3-FREEZE` | este paquete P0 revisado | decisiones D-P0-2…9 registradas (D-P0-1 ya lo está, anexo B); contenido de 1.2.3 cerrado | autor (decisión); coordinador (registro) |
| R2 `GEOCEDG-1.2.3-PKG` | R1; autorización expresa de empaquetado | candidato de release congelado y verificado; artefactos NC (e INTERNAL) verificados con `PACKAGING`; smoke empaquetado y D-PKG-VERIFY informados | coordinador (ejecución); autor (smoke) |
| R3 `GEOCEDG-1.2.3-APPROVAL` | R2 | registro de aprobación autoral del candidato exacto (descendiente documental) | autor |
| R4 `GEOCEDG-1.2.3-PUBLISH` | R3; autorización expresa que nombre commit y árbol | `main`, etiqueta `v1.2.3`, release de GitHub, `docs/releases/v1.2.3.release.json` | coordinador, bajo autorización |
| R5 `GEOCEDG-1.2.3-CLEANUP` | R4 | roadmap restante consolidado; inventario y limpieza aprobada de ramas y worktrees | coordinador; autor (cada eliminación destructiva) |
| R6 `GEOCEDG-1.2.3-BOOK-HANDOFF` | R4 (y R5 si el autor lo prefiere) | ficha de traspaso (§8) actualizada con la identidad publicada | coordinador; baseline editorial decidida por el autor en `geocedg_book` |

## 6. Deudas: disposición para 1.2.3

Clases: **RB** release-blocking, **PB** packaging-blocking, **AL** limitación aceptada, **DF**
aplazada con seguimiento, **H** histórica. La decisión vigente es la del documento citado; donde no
hay decisión autoral se dice.

| Deuda | Impacto en 1.2.3 | Decisión vigente | Verificación pendiente | Responsable / fase |
|---|---|---|---|---|
| D-PKG-VERIFY: lanzador empaquetado del verificador O1-B sin prueba registrada | **PB** | «obligatoria antes del cierre de packaging de 1.2.3» (autor, anexo C pt. 2 del [registro de cierre](pre_g9b_maint_a_dxf_batch_closeout_record.md)); D-P0-1 no la aplaza (condición 6) | sí: prueba focal del plan §5 sobre el `GeoCeDG.exe` NC real; destino de la carencia de prueba registrada que quede: D-P0-9 | R2 |
| D-INFRA: pin obsoleto de `assets-manifest.yml` | **PB condicional**: el cambio de versión modifica el mismo catálogo de contratos estáticos, cuyo cambio exige `INFRA_UNIT`; sin reparación, `INFRA_UNIT` seguirá `REJECTED` | «aplazada, visible; corrección de mantenimiento propia» (registro de cierre §9.1); sin decisión sobre la reparación | sí: `INFRA_UNIT` tras la reparación | R2, si el autor la autoriza (D-P0-2) |
| Endurecimiento de pruebas de DXF-BATCH: D-BT27, D-BT41, D-BT42, D-BT46, D-BT51, D-PARTIAL, D-FOCAL, D-N6, D-TOKEN | **DF, posterior a la publicación de 1.2.3**; no bloquea el release salvo por la condición de parada de §6.2 | **decisión autoral D-P0-1 (2026-12-01, [anexo B](#anexo-b--decisión-autoral-d-p0-1-texto-literal))**: aplazamiento hasta después de la publicación de 1.2.3. Modifica expresamente la fase «consolidación 1.2.3» que fija el registro de cierre en §7.1, §9.2 y §11.3; el registro se conserva sin reescribir. Los aplazamientos y condiciones del anexo C siguen vigentes; los cinco casos críticos siguen `P` | sí, en el incremento posterior: pruebas registradas (§6.2) | backlog posterior a 1.2.3 (§6.2); no se inicia automáticamente |
| D-MEM-PHYS: memoria física conjunta de las dos JVM sin caracterizar | DF | deuda de caracterización (anexo B pt. 2); fase registrada «próximo incremento que toque la admisión, o antes del empaquetado de 1.2.3» (§11.3); el encargo P0 §7 dice «No reabrir la caracterización salvo que el packaging real identifique un defecto material» | observación en el smoke empaquetado (OOM del verificador) | elección de fase: decisión D-P0-7 |
| D-MEM: admisión conservadora (falsos rechazos ≤ ~800 MiB) | AL | modelo aprobado provisionalmente (anexo B pt. 2) | no | notas del release |
| D-O9: ~4,2 s por edición del Protocolo con 13 601 filas | AL de hecho, DF formal | aplazada, deuda independiente ([registro O9](pre_g9b_maint_a_dxf_batch_o9_protocol_edit_cost_record.md)) | no | notas del release |
| D-CU2: `PreG9BCu2AuthorModelConsumerTest` falla; `final.desktop` no refrescable | DF; bloquea sólo un `FINAL` | aplazada, incremento CU propio | sí, sólo para un `FINAL` | futuro incremento CU |
| D-RESP, D-PROJ, D-CAL, D-N5, D-UNDO-TXT, D-R2, D-F2, D-F8, D-COAL, D-DEF | AL | aceptadas (decisiones 2.2–2.4; anexo C ratificación 4) | no | notas del release |
| Riesgos residuales O1-B (§10 del [registro O1-B](pre_g9b_maint_a_dxf_batch_o1b_record.md): lanzamiento bloqueado por política, restos si terminan ambos procesos) | AL de hecho; sin decisión autoral localizada | registrados, no decididos | se observan en D-PKG-VERIFY | R2 (observación) |
| `DEBT-INTEROP-TESS-MEM`, `DEBT-INTEROP-CLASSIC-API-SAME-XML` | DF | sin implementación; autorización futura propia (AD-1, AD-6, conservadas por AD-10) | no | notas del release |
| Margen C-4 y textos en inglés del diálogo DXF ampliado | AL | limitaciones de compatibilidad y localización aceptadas (AD-10) | no | notas del release |
| Residuales de 1.2.2 (longitud total condicionada 4,6–6,5 s, autoridad huérfana tras redefinir, `Intersect` +0,55–0,75 s, pieza de deslizador posicional, D-V6) | AL | deuda de mantenimiento posterior ([autorización 1.2.2](geocedg_1_2_2_publication_authorization_record.md) §1) | no | notas del release |
| Deudas de la ola anterior sin decisión (§25 a coordenadas ≥ 1e11, orden de pares SplineV2) | DF, sin decisión autoral | sólo inventariadas | no | backlog R5 |
| Texto `redistribution_status` de cinco iconos en `assets-manifest.yml` (tres de U2-R1, líneas 118, 130 y 142; dos de R6-plus-E2, líneas 154 y 166: «technical candidate pending author review») | PB menor (composición NC) | sin decisión autoral localizada sobre la redistribución de esas obras; la aprobación de U2-R1 (2026-11-24) es la del incremento de producto y no las menciona | revisión de composición R2 | D-P0-2 |
| D-CHK, DB-25, BT-25, BT-74, D-UX-1…5 | H | corregidas o resueltas y publicadas | no | — |
| D-STASH: tres entradas `o1b-docs-during-static-*` | H | conservar; borrar sólo con autorización tras comprobar | R5 (inventario) | R5 |

Ninguna deuda descubre un defecto de producto demostrado en `b834585f`.

### 6.1 D-INFRA: causa exacta y reparación mínima

- **Fallo:** `tools/agent/tests/verification-static-semantic.Tests.ps1` recalcula cada entrada del
  catálogo de contratos estáticos con `Get-VerificationCanonicalTextSha256`
  (`tools/agent/verification-io.psm1`: UTF-8, LF, sin BOM) y rechaza
  `geocedg/resources/assets-manifest.yml`.
- **Valores:** pin en `geocedg/specs/operations/verification-static-contracts.json`
  `5790ba1cb31ea5d9b5c3952f8bfbb96c8c3338460f795eebbc6ddcc7e27cace5`; fichero real en `b834585f`
  `9dd0a986978f6f0d193dca5ebcc0550ee9de9539f1442edd53686fab41d04c9a`.
- **Origen:** `f99a99785f` (U2-R1, 2026-11-24) añadió los tres iconos al manifiesto (+36 líneas) sin
  volver a fijar el pin; el pin vigente procede de `e2be710c43` (2026-11-11). Todo `main` desde la
  fusión `c558af8ede` (2026-11-24) hereda el fallo. Los `canonical_lf_sha256` de los tres SVG coinciden con los
  ficheros: el cambio del manifiesto es legítimo.
- **Reparación mínima** (precedentes `e2be710c`, `902f8d4f`, `4d4418f4`, `ef22025a`, `96da2b0c` +
  `ed35b4e8`): en un mismo commit, el sha256 de la entrada del manifiesto en
  `verification-static-contracts.json` y la identidad `static_contracts` de
  `verification-registry.json` (si se cambia sólo la primera, el verificador no arranca). Sin tocar
  el manifiesto ni ninguna regla. Si en R2 se corrige además el texto de los iconos (D-P0-2) o se
  vuelve a fijar `package.yml` por la versión, los valores se recalculan sobre el contenido final
  con la función canónica en ese mismo commit.
- **Verificación:** ambos ficheros son entradas ejecutables del catálogo (no aplica la ruta
  documental); mínimo `STATIC` + `INFRA_UNIT`, que debería pasar a `ACCEPTED` por primera vez desde
  `f99a9978`. No se ha ejecutado ninguna campaña para esta deuda.

### 6.2 Backlog posterior a 1.2.3: endurecimiento de pruebas de DXF-BATCH (D-P0-1)

Decisión del autor del 2026-12-01 ([anexo B](#anexo-b--decisión-autoral-d-p0-1-texto-literal)): el
endurecimiento adicional de pruebas de DXF-BATCH se aplaza hasta después de la publicación de GeoCeDG
1.2.3. Esa decisión sustituye la condición temporal de la fase «endurecimiento de pruebas de
DXF-BATCH en la consolidación 1.2.3» que fija el [registro de cierre](pre_g9b_maint_a_dxf_batch_closeout_record.md)
(§7.1, §9.2 y §11.3), y nada más. El registro de cierre no se reescribe y sus decisiones originales
no cambian. Desde esta decisión, la fase vigente es la de esta sección.

Aplicación de sus condiciones:

1. **Obligaciones y evidencia:** se conservan íntegras en el registro de cierre (obligación literal,
   evidencia, cobertura pendiente, riesgo y condiciones de reapertura completas en §7.1; deuda en
   §9.2). Los 28 casos parciales del registro de cierre §7 conservan su estado en la
   [matriz de validación](pre_g9b_maint_a_dxf_batch_validation_matrix.md); entre ellos, las cinco
   obligaciones críticas BT-27, 41, 42, 46 y 51 y los ocho pendientes de regresión negativa de
   D-PARTIAL siguen parciales. Ninguno se declara `PASS`.
2. **Documentos normativos:** este registro, el [plan operativo](geocedg_1_2_3_release_operations_plan.md),
   una fila de revisión de la matriz de validación, una frase de la fila «Siguiente puerta» del
   roadmap y una entrada aditiva del roadmap. Los registros históricos no se tocan.
3. **Backlog:** la tabla siguiente.
4. **Sin arranque automático:** publicar 1.2.3 no inicia este incremento. Su identificador, alcance y
   verificación se fijarán al planificarlo, y su ejecución exige la autorización del autor según el
   roadmap vigente.
5. **Parada:** si durante el empaquetado o el smoke de 1.2.3 aparece un defecto material de
   atomicidad, identidad, Undo/Redo, cancelación, rollback, persistencia, aislamiento o integridad
   documental, se detiene el cierre de la versión y se reevalúa con el autor la obligación afectada
   ([plan](geocedg_1_2_3_release_operations_plan.md) §1.5).
6. **Lo que no se aplaza:** D-PKG-VERIFY y las comprobaciones que demuestran que el paquete 1.2.3
   funciona (plan §5).

| Deuda | Prueba aplazada | Riesgo residual (registro de cierre) | Condiciones de reapertura (texto completo en el registro de cierre) |
|---|---|---|---|
| D-BT27 | registrar como pruebas las seis variantes de la validación focal de BT-27 y una costura que aísle los operandos de aplicabilidad y de número de objetos | bajo; condición del autor verificada (seis defectos inyectados, todos con el rollback completo) | cambio en `GeoCeDGDxfBatchTransaction.slice`, `DxfReferenceConversionService.createForBatch`, `BSplinePersistenceSelfCheck` o la aplicabilidad de la procedencia; curva confirmada indefinida, no `APPLICABLE`, con datos, digest, bloque o número de objetos distintos de los previstos; fallo de verificación sin rollback completo (§7.1) |
| D-BT41 | prueba de extremo a extremo con un almacén real retenido en la barrera, con una costura de prueba en `GeoCeDGUndoManager` | bajo-medio en la clasificación anterior, aceptado como bajo tras la revisión; peor efecto: perder el paso de Deshacer de la acción anterior, no el documento | cambio en la contabilidad de `GeoCeDGUndoManager` (`storeUndoInfo`, `onStoreUndo`, `isQuiescent`), en la sincronización de `UndoManagerD.doStoreUndoInfo` o en el orden de `GeoCeDGDxfBatchTransaction.begin` (decisión de la barrera antes del desacoplamiento); un paso de Deshacer de una acción anterior perdido, duplicado o absorbido tras un lote, observado en cualquier prueba o smoke (§7.1) |
| D-BT42 | tarea real retenida más allá del aplazamiento y su aterrizaje (costura de D-BT41) | bajo; el rechazo antes de mutar está probado | las de D-BT41; cambio de `STORE_DEFERRAL_MS` o del número de aplazamientos (§7.1) |
| D-BT46 | almacén tardío retenido en un documento con distribución de controles y estados nativos | bajo; las dos mitades están probadas por separado | cambio de `ControlLayoutFileState` o de la restauración (contrato §12.8); restauración incompleta observada en un documento con distribución (§7.1) |
| D-BT51 | inyección del fallo de `createUndoState` de un almacén caduco y comprobación de `degraded` y de la bandera de guardado (costura propia o decisión del autor sobre un cambio heredado) | bajo; el contrato lo califica de hipotético y la contabilidad lleva al camino seguro | fallo de `createUndoState` observado en uso; cambio en la contabilidad de `GeoCeDGUndoManager` o en `doStoreUndoInfo` (§7.1) |
| D-PARTIAL | regresiones negativas (sensibilidad) de BT-33, 36, 39, 56, 61 y 69 y de las partes negativas de BT-52 y BT-67 | bajo; el comportamiento está afirmado | *propuesta del coordinador*: cambio en el código que ejerce cualquiera de esos casos; regresión observada en uno de ellos |
| D-FOCAL | registrar como pruebas las sondas del cierre (§4, §7.1, BT-62/P5, mensaje 2.1 EN/ES) | ninguno para el candidato; sin protección frente a regresiones futuras | *propuesta del coordinador*: cambio en el código que validaron esas sondas |
| D-N6 | deuda de prueba sin remedio fijado: el oráculo de archivos temporales de Undo mira el directorio compartido | sólo pruebas: un archivo ajeno podría dar un falso positivo | *propuesta del coordinador*: un falso positivo o negativo del oráculo observado en una ejecución de pruebas |
| D-TOKEN | que una porción descartada del lote abierto tras un cambio forzado del token termine en rollback | inalcanzable con la guarda de un lote por documento (§7, BT-67) | *propuesta del coordinador*: cualquier cambio de la guarda de un lote abierto por documento o del manejo del token entre porciones |

El registro de cierre no fija condiciones de reapertura propias para D-PARTIAL, D-FOCAL, D-N6 y
D-TOKEN. Las de la tabla son una propuesta que el autor revisa con este paquete; la parada del punto 5
rige además para todas durante el empaquetado y el smoke. Para las nueve, también reabre la deuda
cualquier defecto de las clases del punto 5 observado en uso después de la publicación (propuesta del
coordinador).

La carencia «sin prueba registrada» de BT-74 no es una de estas nueve deudas: forma parte de
D-PKG-VERIFY (registro de cierre §9.2), que D-P0-1 no aplaza. Si tras la prueba focal de R2 queda
esa carencia, su destino lo decide el autor (D-P0-9).

## 7. Riesgos de release

| Riesgo | Mitigación prevista |
|---|---|
| D-PKG-VERIFY revela que el lanzador empaquetado no ejecuta el verificador como en la sonda O1-B | parada de R2 y decisión autoral; no se publica |
| La actualización sobre una instalación 1.2.2 (mismo `upgrade_uuid`) afecta a la instalación del autor | entorno decidido por el autor (D-P0-6); nunca se desinstala la instalación real sin decisión |
| Ruta larga del worktree para WiX | precedente: unidad `subst` para construir; `PACKAGING` desde la ruta real |
| Correcciones de guías rompen pines de pruebas de guía | se verifican una vez con el cambio de versión (selecciones que contienen `docs/user`) |
| Con el endurecimiento de pruebas aplazado (D-P0-1), el empaquetado o el smoke revelan un defecto material de atomicidad, identidad, Undo/Redo, cancelación, rollback, persistencia, aislamiento o integridad documental | parada del cierre de 1.2.3 y reevaluación con el autor de la obligación afectada (§6.2, condición 5) |
| Composición NC: cadenas GeoCeDG en ficheros de idioma heredados y texto de estado de los iconos | revisión factual en R2 con `tools/release/licensing-impact-delta.ps1`; sin conclusiones jurídicas |
| Mensajes del manifiesto de construcción heredados («FINAL AUTHOR/LEGAL REVIEW REQUIRED», baseline fija) | se registran como hechos; no se cambia `tools/release/` sin autorización |

## 8. Nota de transición al libro

Ficha preparatoria. No modifica `geocedg_book`; su roadmap editorial es una autoridad independiente y
la baseline editorial la decide el autor.

- **Versión de referencia:** GeoCeDG 1.2.3 cuando se publique (etiqueta `v1.2.3`, commit y árbol del
  registro `docs/releases/v1.2.3.release.json`). Hasta entonces, la versión publicada es 1.2.2 y
  `main` es `b834585f`.
- **Capacidades CeDG disponibles para los capítulos:** las de 1.2.2 (Locus V2 condicionado, métricas,
  intersecciones, exportación DXF/PDF/SVG, perfil GeoCeDG) más las de §2: `BSpline`, referencias
  DXF `SPLINE` en el documento, conversión y aproximación con tolerancia explícita, exportación DXF de
  referencias, importación por lotes con un único Deshacer.
- **Limitaciones que el texto debe respetar:** las de §6 marcadas AL y DF, en particular la
  aproximación A-DXF1 sin pesos (no es NURBS nativa), referencias de sólo lectura, lectores 1.2.2 y
  anteriores que no conservan referencias ni abren `BSpline`, documentos de 1.2.2 que ahora pueden
  mostrar como indefinida una longitud que 1.2.2 daba como número (B5a; guía EN 1242–1243, ES
  1309–1310), admisión de memoria conservadora y duración calibrada en una estación.
- **Contratos relevantes:** `geocedg/specs/curves/bspline-2d.md`,
  `geocedg/specs/import/dxf-spline-reference.md`, `geocedg/specs/import/reference-store.md`,
  `geocedg/specs/import/dxf-spline-approximation.md`, `geocedg/specs/export/dxf-reference-export.md`,
  `geocedg/specs/import/dxf-batch-import.md` y los contratos de Locus V2 ya citados por el puente del
  libro.
- **Material reutilizable:** guías EN/ES (§7.8–7.9 y §11.12), guías de smoke de RC, EXP, DXF1, UX-R1 y
  DXF-BATCH (`docs/validation/*_author_smoke_guide.md`), registro de figuras de las guías. Los DXF del
  autor usados en smokes no están en el repositorio y su uso requiere su decisión.
- **No describir como implementado:** la lista final de §2.
- **Esquema del registro de release:** `tools/book/schemas/release-record.schema.json`, el mismo que
  consume el puente del libro.

## 9. Consolidación documental realizada en P0

| Commit | Cambio |
|---|---|
| `2f8582055549ddfa4ef0874d2bccae644c54dff2` (árbol `a3cc8200e34527af942c239f54cfc7b820d49462`) | fusión `--no-ff` de `integration/pre-g9b-maint-gate-a` (`9970efd4`): incorpora el [plan A–E](../architecture/geocedg_1_2_3_program_plan_candidate.md), los informes [coordinado](pre_g9b_gate_a_1_2_3_coordinated_report.md) y de [resolución focal](pre_g9b_gate_a_1_2_3_focal_resolution_report.md) de la puerta A y sus dos entradas del roadmap del 2026-11-27, únicos contenidos exclusivos de esas ramas (el mensaje del commit dice por error «four»). Conflicto del final del roadmap resuelto en orden de fecha: las 79 líneas de las entradas son idénticas byte a byte a las de `f2d61a745e`; se añadió sólo el salto de línea que faltaba a su última línea (fin de fichero en el origen) y la línea en blanco separadora. Los documentos conservan el estado de su fecha |
| `400758cf1b27d15ee38dabec349234a155d003c7` y su descendiente `125cfdfa8e12c97ca4ee2045fca5585092a51083` (correcciones de la revisión independiente) | este registro; el [plan operativo](geocedg_1_2_3_release_operations_plan.md); filas de cabecera del roadmap (versión documental, fecha, `main` publicado, última fase cerrada y ejecutada, estado actual, siguiente puerta) con el patrón «Anterior:»; entrada aditiva del roadmap del 2026-12-01 que inscribe las publicaciones de `a59f1faf` y `b834585f` |
| descendientes de `125cfdfa` con la decisión D-P0-1 y las correcciones de su revisión independiente | anexo B (texto literal); bloque de estado, §3, §4, §5, §6, §6.2, §7, §9, §10 y §11 de este registro; plan operativo §1.5, §2, §5.2, §8.1 y anexo A; fila «Revisión 16» de la [matriz de validación de DXF-BATCH](pre_g9b_maint_a_dxf_batch_validation_matrix.md), que no cambia ningún caso; fila «Siguiente puerta» del roadmap y entrada aditiva del 2026-12-01 sobre D-P0-1 |

No se tocan código, pruebas, guías, especificaciones, ADR, contratos de verificación, `package.yml`,
la versión, registros históricos ni el libro. La matriz de validación es un documento vivo con su
propia tabla de revisiones, y sólo recibe una fila nueva.

`GUIDE_IMPACT` heredado: RC, EXP, DXF1, UX-R1 e I1 de DXF-BATCH declararon `UPDATE`; O1-B queda
cubierto por I1 (guía §11.12); S6 y D-CHK no tienen efecto visible (`NONE`). P0 no reescribe esos
registros.

## 10. Decisiones del autor

D-P0-1 está decidida; D-P0-2…D-P0-9 siguen pendientes.

| Id | Decisión | Recomendación del coordinador o decisión del autor |
|---|---|---|
| D-P0-1 | Contenido de 1.2.3 y endurecimiento de pruebas de DXF-BATCH: (a) completarlo antes del release, como dice el registro de cierre §7.1; (b) reasignarlo a un incremento posterior a 1.2.3, conservando las deudas y sus condiciones de reapertura | **Decidida por el autor el 2026-12-01: (b), con seis condiciones** ([anexo B](#anexo-b--decisión-autoral-d-p0-1-texto-literal)); aplicada en §6 y §6.2 |
| D-P0-2 | En el commit del cambio de versión (R2): (a) reparación de D-INFRA (dos líneas de pines); (b) estado de redistribución de los cinco iconos «pending author review» de `assets-manifest.yml` (tres de U2-R1, dos de R6-plus-E2), con el texto literal que el autor decida, sin fecha inferida; (c) corrección del ejemplo de orden de `geocedg/specs/packaging/windows-packaging.md` línea 146 (especificación) | autorizar (a) y (c); (b) sólo con decisión autoral expresa sobre esas obras |
| D-P0-3 | Fecha de versión de 1.2.3 | la designa el autor al congelar el candidato |
| D-P0-4 | `FINAL` para 1.2.3 | no autorizar: `CORE + FOCUSED` es la regla ordinaria y D-CU2 impide hoy refrescar `final.desktop` |
| D-P0-5 | Expediente comercial (D.6) y expediente de G9B (E.5) | aplazarlos fuera de la secuencia 1.2.3 |
| D-P0-6 | Entorno de la prueba de actualización desde 1.2.2 (equipo del autor, máquina virtual o Windows Sandbox) y construcción o no del perfil `INTERNAL` | Windows Sandbox o máquina virtual, no la instalación del autor; sólo `NC` |
| D-P0-7 | Fase de D-MEM-PHYS: «antes del empaquetado de 1.2.3» (§11.3) o el próximo incremento que toque la admisión | el próximo incremento de admisión, con observación en D-PKG-VERIFY, conforme al encargo P0 §7 |
| D-P0-8 | Nombres de las etapas `GEOCEDG-1.2.3-FREEZE`, `-PKG`, `-APPROVAL`, `-PUBLISH`, `-CLEANUP`, `-BOOK-HANDOFF` (antes D-123-5) | confirmarlos |
| D-P0-9 | (a) Destino de la carencia «sin prueba registrada» de BT-74 que quede tras la prueba focal D-PKG-VERIFY de R2, que no es una de las deudas aplazadas por D-P0-1; (b) condiciones de reapertura de D-PARTIAL, D-FOCAL, D-N6 y D-TOKEN, que el registro de cierre no fija (§6.2) | (a) decidirlo al cerrar D-PKG-VERIFY con el resultado de R2 a la vista; (b) aceptar las propuestas de §6.2 o fijar otras |

## 11. Verificación de este registro

Cambio exclusivamente documental sobre `b834585f`. Comprobaciones: `git diff --check`, `STATIC`
sobre cada commit candidato y
`tools/agent/documentary-descendant.ps1 -TechnicalCommit ed35b4e80380561d6119d46fd324e6ab2892c9d1
-DocumentCommit <candidato P0>`. No aplican `PHASE`, `INTEGRATION`, `INFRA_UNIT` ni `PACKAGING`, y
ningún resultado productivo se atribuye a los commits de P0.

| Commit | Resultado |
|---|---|
| `400758cf1b27d15ee38dabec349234a155d003c7` (árbol `181bf71d6748b43816611563ae114f6bf5bbb956`), primera versión de este registro | `STATIC` `verification-80ad7f0af14b451b86d23fa8024a5052` `ACCEPTED / COMPLETE`, `result_hash` `d4cf1629…`, sólo los diagnósticos permanentes (`diagnostic.governance` `DIAGNOSTIC_FINDING`, `diagnostic.historical-consistency` `DIAGNOSTIC_UNAVAILABLE`); `documentary-descendant` frente a `ed35b4e8`: `DOCUMENTARY_ONLY` |
| Revisión independiente de `400758cf` (agente nuevo, sólo lectura) | ninguna violación de autoridad ni aprobación atribuida; un error de hecho (número de entradas del roadmap fusionadas) y quince correcciones de precisión, todas aplicadas en `125cfdfa` |
| `125cfdfa8e12c97ca4ee2045fca5585092a51083` (árbol `261aa60571939095ec910a7794befdd95643ae7b`), descendiente con las correcciones | `STATIC` `verification-a9f0063a50564db8be1e5c0a9dac2fbf` `ACCEPTED / COMPLETE`, `result_hash` `f626726f…`, sólo los diagnósticos permanentes; `documentary-descendant` frente a `ed35b4e8`: `DOCUMENTARY_ONLY` |
| `ebd6a29e53c70cd70c009eb8713731d408905149` (árbol `78835f0c4a01cf8110c0cc248a3432ea84fea468`), descendiente con la decisión D-P0-1 | `STATIC` `verification-7117bcecaeb24eababe18e87587a43d9` `ACCEPTED / COMPLETE`, `result_hash` `e9117aae…`, sólo los diagnósticos permanentes; `documentary-descendant` frente a `ed35b4e8`: `DOCUMENTARY_ONLY` |
| Revisión independiente de `ebd6a29e` (agente nuevo, sólo lectura) | ningún registro histórico reescrito ni aprobación atribuida; hash del anexo B recalculado y conforme; un error (la carencia de prueba registrada de BT-74 se había llevado al backlog aplazado, aunque pertenece a D-PKG-VERIFY) y correcciones de precisión (condiciones de reapertura sin fuente, D-BT41 resumido de más, condición 6 truncada, texto obsoleto), todas aplicadas en el descendiente siguiente |
| descendiente con las correcciones de esa revisión | lo informa la entrega del coordinador; este registro no cita su propia identidad |

## Anexo A — Encargo P0 del autor, texto literal

Instrucción «GeoCeDG — 1.2.3-P0», 2026-12-01, tal como se recibió (pegada en la conversación).
SHA-256 del texto (UTF-8, LF, sin salto final):
`c23323de88fb6a3522e52964d5a061bec77cd2990b7d63b7ce0d4d6da321f5a1`.

```text
GeoCeDG — 1.2.3-P0
Reconciliación final del roadmap, consolidación documental y preparación de packaging/publicación
1. Misión
Actúas como coordinador técnico del proyecto GeoCeDG en una nueva sesión.
AUTORIZO iniciar `GeoCeDG-1.2.3-P0`: planificación operativa, reconciliación del roadmap y consolidación documental de la futura versión 1.2.3.
El objetivo es alcanzar GeoCeDG 1.2.3 con rapidez y rigor, aprovechando la base funcional ya publicada y las verificaciones recientemente completadas.
La prioridad del autor es:

1. Consolidar documentalmente la versión 1.2.3.
2. Preparar una ejecución breve de packaging, verificación del producto empaquetado y publicación.
3. Tras publicar 1.2.3, consolidar el roadmap restante y realizar una limpieza adicional de ramas, worktrees y otros residuos operativos.
4. Después, centrar el trabajo en el libro `geocedg_book`.

No iniciar nuevos desarrollos geométricos ni reabrir funcionalidades ya aprobadas salvo ante un defecto material demostrado.
2. Estado inicial y autoridad
Repositorio:
`https://github.com/mpradovelasco/GeoCeDG`
Último `main` publicado conocido:

* Commit: `b834585fef608dcea9273eb2dd82571505656069`
* Tree: `6686c5db8c2c5ebcafd6defc99383f67bf844ac7`

Corresponde a PRE-G9B-MAINT-A-DXF-BATCH, aprobado y publicado por avance rápido desde `a59f1faf`.
La versión configurada sigue siendo `1.2.2`; el objetivo es `1.2.3`.
Verificar de nuevo las identidades de `main`, `origin/main` y el remoto antes de actuar.
Fuentes normativas, en este orden:

* Código, pruebas, build y serialización.
* `AGENTS.md` y `CLAUDE.md`.
* Contratos aprobados y ADR.
* Roadmap y registros de decisiones autorales.
* Contratos de verificación y packaging.
* Registros de publicación, licencias y perfiles.
* Evidencias de los últimos incrementos.

No utilizar resúmenes conversacionales como autoridad frente al repositorio.
3. Recuperar la planificación existente
Existe trabajo local previo sobre 1.2.3 que debe localizarse antes de redactar un plan nuevo.
Identificadores comunicados:

* Rama: `phase/pre-g9b-maint-roadmap-1-2-3`.
* Worktree: `GeoCeDG-wt-maint-roadmap-1-2-3`.
* Worktree de integración anterior: `GeoCeDG-wt-maint-gate-a-integration`.

Verificar cuáles siguen registrados, sus commits y árboles, y si contienen información exclusiva.
No recrear el roadmap desde cero.
Comparar la propuesta A–E anterior con el estado publicado, incorporando los cierres de INTEROP, INTEROP-UX-R1, DXF-BATCH, S6, O1-B y D-CHK.
Distinguir:

* Completado y publicado.
* Aprobado y pendiente de integración.
* Necesario para publicar 1.2.3.
* Deuda aceptada o aplazada.
* Diseñado, no autorizado.
* Fuera de alcance.

Los candidatos y worktrees antiguos son fuentes que deben auditarse, no autoridades superiores al `main` publicado.
4. Perímetro de GeoCeDG 1.2.3
1.2.3 será una versión de consolidación y distribución, no una nueva fase de ampliación geométrica.
Debe comprender lo ya aprobado y publicado, incluido DXF-BATCH, y las correcciones estrictamente indispensables para producir un paquete válido.
Dentro del alcance de planificación:

* Reconciliación de roadmap, estados y registros de publicación.
* Coherencia entre contrato, comportamiento y documentación.
* Guías de usuario EN/ES.
* Documentación de funcionalidades DXF y B-spline existentes.
* Inventario de limitaciones conocidas y deudas.
* Versionado y metadatos de release.
* Packaging Windows x64.
* Perfiles INTERNAL y NC.
* Licencias, avisos y SBOM.
* Smoke del producto empaquetado.
* Preparación de la publicación de 1.2.3.

Quedan fuera:

* Nuevas familias geométricas.
* NURBS nativa y extensiones aplazadas A-DXF1b/A3.
* G9B, G9C y otras fases no autorizadas.
* Nuevas capacidades espaciales.
* Distribución comercial.
* Redacción del libro.
* Limpieza destructiva de ramas y worktrees.

El estado de G9B continuará siendo:
`DESIGNED — NOT AUTHORIZED`
5. Política de verificación: agilidad obligatoria
Esta tarea debe ser deliberadamente ligera en verificaciones.
GeoCeDG acaba de superar numerosas pruebas focales, PHASE, INTEGRATION, regresiones extensas y smoke autoral durante DXF-BATCH.
No repetir esas campañas por el mero hecho de planificar 1.2.3 o editar documentos.
Aplicar rigurosamente `geocedg/specs/operations/verification-levels.md`.
Reglas:
A. Cambios exclusivamente documentales

* Reutilizar resultados válidos sobre los commits exactos que acreditan.
* Ejecutar únicamente STATIC, validadores documentales o comprobaciones de enlaces y coherencia que correspondan a los cambios.
* No ejecutar PHASE, INTEGRATION, INFRA_UNIT ni regresiones extensas si el clasificador real no las exige.
* No reconstruir paquetes.

B. Cambios pequeños de metadatos

* Identificar el clasificador real.
* Ejecutar únicamente las selecciones obligatorias.
* Reutilizar evidencias previas cuando la norma lo permita.
* Evitar verificaciones duplicadas sobre contenido idéntico.

C. Packaging posterior

* Priorizar los verificadores de packaging y el smoke del artefacto real.
* Reutilizar pruebas funcionales ya aceptadas.
* No ejecutar suites completas simplemente por cambiar el número de versión.

D. FINAL
No ejecutar `FINAL` sin autorización expresa del autor.
Si aparece una obligación de verificación que no pueda satisfacerse mediante la cobertura ordinaria, entregar una solicitud de escalado con su justificación concreta.
No interpretar la agilidad como permiso para omitir una comprobación exigida, ocultar un fallo o atribuir PASS a pruebas no ejecutadas.
El objetivo es eliminar redundancia, no garantías.
6. Reconciliación documental
Preparar y ejecutar la consolidación documental autorizada.
Revisar de manera focal:

* `docs/roadmap/geocedg_roadmap.md`.
* Documentación de PRE-G9B-MAINT.
* Contratos y ADR relacionados con DXF-BATCH.
* Registros de cierre y publicación.
* `docs/user/geocedg_user_guide_en.md`.
* `docs/user/geocedg_user_guide_es.md`.
* Índice de guías.
* Documentación de licencias.
* Contratos de packaging.
* Registros de deudas.

Evitar reescribir documentación histórica.
Utilizar registros aditivos, enlaces a las autoridades existentes y correcciones mínimas de afirmaciones obsoletas.
La consolidación debe permitir saber, sin recorrer decenas de informes, qué funciones tiene GeoCeDG 1.2.3, cuáles son sus limitaciones y qué queda pendiente.
Crear preferentemente un registro consolidado de estado de 1.2.3, con referencias al material normativo, en vez de duplicar el contenido de todas las especificaciones.
Mantener trazabilidad de decisiones y de identidad Git.
7. Deudas: clasificación final orientada a release
No convertir toda deuda técnica en bloqueante.
Clasificar cada deuda como:

* Release-blocking: impide demostrar una obligación imprescindible de 1.2.3.
* Packaging-blocking: impide cerrar o distribuir un paquete concreto.
* Accepted limitation: limitación aceptada por el autor.
* Deferred: mejora posterior con seguimiento.
* Historical: diagnóstico anterior sin efecto material vigente demostrado.

Tratar especialmente:
D-INFRA
`INFRA_UNIT` sigue rechazado por el pin preexistente de `geocedg/resources/assets-manifest.yml`.
Determinar la causa exacta y proponer la reparación mínima, siguiendo el procedimiento canónico de identidades de contratos.
No alterar activos, fuentes de licencia o reglas de verificación para hacer desaparecer un diagnóstico.
No ejecutar todavía una campaña exhaustiva por esta deuda.
D-PKG-VERIFY
Obligación de comprobar el verificador separado O1-B en el paquete real de 1.2.3.
Será una condición de cierre de packaging; diseñar ahora su prueba focal.
D-MEM y D-MEM-PHYS
Conservar el modelo conservador de admisión aprobado provisionalmente y sus limitaciones. No reabrir la caracterización salvo que el packaging real identifique un defecto material.
O9 y pruebas parcialmente cubiertas
Conservar sus disposiciones ya aprobadas. No ampliar la versión con mantenimiento no imprescindible.
El resultado debe ser una matriz concisa:
`deuda → impacto en 1.2.3 → decisión vigente → verificación pendiente → responsable/fase futura`.
8. Preparación de packaging 1.2.3
Planificar una ejecución corta, reutilizando la infraestructura de versiones anteriores.
Examinar:

* `packaging/windows/package.yml`.
* Scripts oficiales de build y packaging.
* Perfiles INTERNAL y NC.
* Contratos de integridad del repositorio y de paquetes.
* Documentación de licencias y avisos.
* Registros de release 1.2.2.
* Toolchain vigente: JDK 22 para Gradle, JDK 25 para Desktop, WiX 5.0.2.
* ZIP, MSI, EXE y app-image.
* Asociación `.cedg`.
* Verificación de O1-B mediante el lanzador empaquetado.
* Actualización y coexistencia con 1.2.2.

No inventar nuevas herramientas ni sustituir mecanismos de publicación que ya funcionan.
Preparar un procedimiento operativo breve:

1. Congelar el candidato 1.2.3.
2. Actualizar versión y metadatos aprobados.
3. Ejecutar verificaciones estrictamente necesarias.
4. Construir los artefactos INTERNAL y NC aplicables.
5. Validar hashes, contenidos, licencias y SBOM.
6. Ejecutar smoke de instalación, apertura, asociación, DXF-BATCH y verificación O1-B en el producto empaquetado.
7. Preparar el expediente de publicación.

La composición NC aprobada sigue siendo la única vía pública prevista.
No presuponer autorización para una distribución comercial.
P0 no ejecuta todavía el packaging ni cambia la versión del producto. Prepara la siguiente etapa de forma que pueda arrancar sin nueva investigación general.
9. Publicación de 1.2.3
Preparar un plan de publicación comparable al utilizado para 1.2.2:

* Commit técnico exacto.
* Descendiente documental, cuando corresponda.
* Registro de decisiones y verificaciones.
* Identidad del árbol.
* Artefactos Windows y SHA-256.
* Evidencias legales y de perfil.
* Fecha de versión que apruebe el autor.
* Notas de release EN/ES.
* Etiqueta anotada `v1.2.3`.
* GitHub Release, su contenido y artefactos.
* Auditoría posterior de publicación.

Mantener separados:

* Build satisfactorio.
* Packaging validado.
* Smoke autoral.
* Aprobación de release.
* Publicación efectiva.

No publicar ni crear la etiqueta en P0.
La fecha de versión y el commit exacto de publicación se fijarán al cerrar el candidato, no por anticipación.
10. Consolidación posterior y limpieza
Dejar definido, pero no ejecutar ahora, el protocolo de limpieza posterior a la publicación.
La limpieza deberá realizarse sobre inventario global actualizado de:

* Ramas locales.
* Ramas remotas.
* Worktrees.
* Stashes.
* Directorios experimentales.
* Artefactos y evidencias.
* Sesiones de agentes potencialmente activas.

Conservar:

* Baselines publicados.
* Candidatos no integrados con trabajo exclusivo.
* Evidencia reproducible.
* Ramas necesarias para fases futuras autorizables.
* Trabajo CU7 no publicado.
* Stashes que contengan información exclusiva.

Eliminar únicamente elementos con recuperabilidad comprobada y aprobación expresa cuando la eliminación sea destructiva.
La limpieza debe dejar un repositorio operativo sencillo, sin borrar historia ni evidencia útil.
11. Preparación de la transición al libro
El autor pretende concentrarse en el libro una vez publicada 1.2.3 y completada la limpieza.
Preparar una ficha breve para el futuro traspaso técnico:

* Versión y commit publicado.
* Capacidades CeDG realmente disponibles.
* Limitaciones documentadas.
* Contratos relevantes para los capítulos.
* Material de ejemplos e imágenes reutilizable.
* Funcionalidades futuras que no deben describirse como implementadas.

No modificar todavía `geocedg_book`.
Su roadmap editorial es autoridad independiente. La preparación de la redacción y cualquier cambio de baseline editorial requerirán decisiones específicas del autor.
12. Organización y ejecución
Trabajar preferentemente en una única sesión coordinadora con subagentes de solo lectura cuando resulten útiles.
Evitar campañas paralelas de Gradle o verificadores que compitan por memoria o distorsionen mediciones.
Crear un worktree limpio de planificación desde el `main` publicado, salvo que la auditoría demuestre que puede reutilizarse con seguridad el worktree de roadmap anterior.
No borrar ni modificar ramas existentes sin necesidad.
El coordinador puede:

* Inspeccionar repositorios.
* Comparar roadmap y contratos.
* Preparar documentos.
* Corregir inconsistencias documentales focales.
* Ejecutar STATIC y comprobaciones documentales aplicables.
* Crear commits candidatos.
* Encargar auditoría independiente documental.

No puede:

* Iniciar una fase funcional nueva.
* Cambiar todavía la versión 1.2.2.
* Construir paquetes de release en P0.
* Publicar.
* Ejecutar FINAL.
* Limpiar worktrees o ramas.
* Iniciar G9B.
* Modificar el libro.

No solicitar decisiones intermedias para cuestiones editoriales menores que puedan resolverse por la autoridad vigente.
Elevar solo contradicciones materiales, nuevas decisiones normativas o ampliaciones de alcance.
13. Entregables de P0
Entregar un paquete pequeño, directamente revisable:
A. Informe ejecutivo de estado 1.2.3
Máximo recomendado: unas 4–6 páginas equivalentes de Markdown.
Debe contener:

* Baseline publicado.
* Qué está terminado.
* Qué falta para 1.2.3.
* Bloqueos reales.
* Deudas aceptadas.
* Riesgos de release.

B. Roadmap A–E reconciliado
Con etapas, condiciones de entrada/salida y responsables.
Debe distinguir planificación aprobada de ejecución aún no autorizada.
C. Consolidación documental realizada
Identificar los ficheros actualizados y los cambios relevantes, sin reproducir toda la documentación.
D. Plan de packaging y publicación
Una secuencia operativa concisa que reutilice scripts oficiales, verificaciones y perfiles existentes.
Incluir un prompt de ejecución para la siguiente etapa.
E. Plan de limpieza posterior a 1.2.3
Solo inventario y reglas de preservación; ninguna eliminación.
F. Nota de transición al libro
Máximo una página, limitada a preparar el futuro baseline.
G. Auditoría y verificación

* Commit y árbol del candidato documental.
* Diff.
* Comprobaciones documentales.
* STATIC, si corresponde.
* Evidencia previa reutilizada.
* Resultado de una revisión independiente.
* Decisiones pendientes del autor.

14. Criterio de éxito
P0 termina cuando:

1. La planificación previa A–E está reconciliada con el `main` publicado.
2. El alcance 1.2.3 está cerrado y no contiene nuevas funcionalidades encubiertas.
3. Las deudas tienen disposición explícita.
4. Las guías y el roadmap tienen estados coherentes.
5. El packaging y la publicación pueden ejecutarse mediante procedimientos existentes.
6. Las verificaciones exigidas para P0 están completas, sin duplicar campañas innecesarias.
7. El paquete documental está listo para revisión del autor.
8. No se ha modificado la versión, publicado ni iniciado ninguna fase futura.

Estado esperado:
`GEOCEDG-1.2.3-P0 — DOCUMENTARY CONSOLIDATION CANDIDATE — READY FOR AUTHOR REVIEW`
No utilizar `PASS — AUTHOR APPROVED` sin aprobación expresa.
15. Continuación prevista
Después de revisar P0, el autor prevé autorizar una ejecución secuencial:
`1.2.3 documentation freeze → packaging and packaged smoke → release approval → publication → roadmap and worktree cleanup → book handoff`
Preparar esta secuencia para que sea breve y no requiera reabrir el diseño del producto.
Ejecuta ahora P0 y la consolidación documental autorizada. Prioriza el cierre de la versión frente a la ampliación del proyecto.
```

## Anexo B — Decisión autoral D-P0-1, texto literal

Decisión «GeoCeDG 1.2.3 — Decisión autoral D-P0-1», 2026-12-01, tal como se recibió (pegada en la
conversación). SHA-256 del texto (UTF-8, LF, sin salto final):
`003d90b8ce13de1b67d72f5f945603c22ed8b3c18b9a63b4f9b5f8641c2198d0`.

```text
GeoCeDG 1.2.3 — Decisión autoral D-P0-1
APRUEBO aplazar el endurecimiento adicional de pruebas de DXF-BATCH hasta después de la publicación de GeoCeDG 1.2.3.
Esta decisión modifica expresamente la condición temporal de las deudas de validación que exigían completarse antes de cerrar la consolidación 1.2.3.
Condiciones:

1. Conservar íntegramente las obligaciones y la evidencia ya registrada. Los casos parcialmente cubiertos siguen siendo parciales.
2. Actualizar los documentos normativos afectados para eliminar la contradicción, sin reescribir los registros históricos ni alterar sus decisiones originales.
3. Registrar las pruebas aplazadas en el backlog posterior a 1.2.3, con su riesgo residual y sus condiciones de reapertura.
4. No iniciar automáticamente ese endurecimiento tras publicar 1.2.3: su ejecución requerirá planificación y autorización según el roadmap vigente.
5. Si durante packaging o smoke aparece un defecto material de atomicidad, identidad, Undo/Redo, cancelación, rollback, persistencia, aislamiento o integridad documental, detener el cierre y reevaluar la obligación afectada.
6. Esta decisión no aplaza D-PKG-VERIFY ni las comprobaciones necesarias para demostrar que el paquete 1.2.3 funciona correctamente.

AUTORIZO incorporar D-P0-1 a la consolidación documental P0, ejecutar exclusivamente las verificaciones que correspondan a esos cambios y preparar el cierre de P0 para revisión autoral.
No autoriza todavía packaging, publicación, FINAL, limpieza de worktrees ni G9B.
Mantener como siguiente objetivo la ejecución ágil de packaging y publicación de 1.2.3, sin ampliaciones funcionales.
```
