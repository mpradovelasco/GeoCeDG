# PRE-G9B-MAINT INTEROP — informe consolidado del candidato integrado

| Campo | Valor |
|---|---|
| Estado | **PRE-G9B-MAINT INTEROP — INTEGRATED CANDIDATE — PENDING AUTHOR REVIEW** (candidato integrado verificado: R `002bf8881f31`, §3 y §11). Informe técnico del coordinador; no es aprobación autoral. `selfApproved=false` |
| Autorización | instrucción autoral conjunta de 2026-11-26 («PRE-G9B-MAINT INTEROP. Autorización conjunta de RC-S0, RC, EXP, DXF1-S0 y DXF1») |
| Base autorizada | `main` `9547ed7979bb91f1b4eb66a5b7122b5fb59aa35f`, árbol `0244b10ed2d6bd2a27b2b7a6d498565c794fd6f6` (remoto sin cambios durante toda la operación) |
| Rama de integración | `integration/pre-g9b-maint-interop`, worktree `GeoCeDG-wt-maint-interop-integration` |
| Publicación | **no realizada ni autorizada**: sin push, etiquetas, releases, empaquetado ni `FINAL` |

```text
TECHNICAL_CANDIDATE_STATE = FROZEN (technical content of a185b761e4cb)
AUTHOR_DECISION           = NOT_RECORDED_IN_THIS_ARTIFACT
```

## 1. Estado de los cinco incrementos

| Incremento | Estado técnico | Puntos abiertos para el autor |
|---|---|---|
| `MAINT-A-DXF0-RC-S0` | IMPLEMENTED — VERIFIED CANDIDATE — PENDING AUTHOR REVIEW | ninguno propio; OBS-RC-S0-2 corregida en RC para el almacén |
| `MAINT-A-DXF1-S0` | IMPLEMENTED — VERIFIED CANDIDATE — PENDING AUTHOR REVIEW | ninguno propio (KD-1 cerrado en DXF1) |
| `MAINT-A-DXF0-RC` | IMPLEMENTED — VERIFIED CANDIDATE — PENDING AUTHOR REVIEW | C-4 cumplido con el criterio revisado por AD-1 y la **lectura (a)** del coordinador (§6); desviaciones D1–D3 e interpretaciones I1–I7 del informe RC; smoke autoral pendiente |
| `MAINT-A-DXF0-EXP` | IMPLEMENTED — VERIFIED CANDIDATE — PENDING AUTHOR REVIEW | textos de las enmiendas RX-A1 y RX-A2 pendientes de revisión; AR-1 (C1 absoluta), AR-2 (falsos positivos de C2), D2 (textos de «Review…» en inglés); smoke autoral pendiente |
| `MAINT-A-DXF1` | IMPLEMENTED — VERIFIED CANDIDATE — PENDING AUTHOR REVIEW | texto de la enmienda AX-D6 pendiente de revisión; **D-INT-1** pendiente de decisión (§12); desviación del gancho upstream en `Construction` (§13); smoke autoral pendiente |

Ningún incremento está bloqueado por una verificación. DXF1 no puede declararse plenamente
conforme con `dxf-spline-approximation/v1` §10.3 hasta la decisión D-INT-1.

## 2. Identidades de cada candidato

| Pieza | Commit | Árbol |
|---|---|---|
| Gobernanza (cinco prompts canónicos) | `d601457036a798c1c604e1452f06a7d2ba83c5ac` | `62341c5cf585022903a9b6953ecbf9b418bd6aa9` |
| RC-S0, candidato técnico | `5a07ad6b54af3153c9f5cbe521cd00fa52f586c7` | `cf77e733003d68bc8ce94aa02bb969279d8cf51f` |
| RC-S0, descendiente documental | `83a59c809252407b7102eb2c72d781f113912b0a` | `627b0fa9aa24031ce97ccbe012480afe2ad9241b` |
| DXF1-S0, candidato técnico | `72b4a5194d9734e6f1e58df69321e9fe42cda372` | `905f2470ea58b36de2559571916ef22b4606f8f8` |
| DXF1-S0, descendiente documental | `9959a9a0dc720d9997bb9c02cd9c38a1fb7f4b17` | `68586f108753ab90360b1bd773a350fbaec03a71` |
| Hito RC-M (congelado, P2) | `bb9efe5b419a0b66e97c8ab76056587dbf9f1f1e` | `2894c7c78608c33c5468d08a4fc1dcc59da566a4` |
| Hito DXF1-M (congelado, P2) | `f75e3d6ef5f52b559a6c24387ad265aebdfdf7b4` | `e2b732e1fe2aaedd6c6c43ef83f6f287ea344ea1` |
| RC, candidato técnico | `2dd5a852d044657b1d170cd6ecce9f1f3497fba5` | `b131ea2c5e39378e062707f0f79d1a949183692c` |
| RC, descendientes documentales (ids; AD-1 y C-4) | `6db93cbb4520574853b9ad22b6524bf54ec1b684`, `c2d59b7c42fe71c268a4505214ac0c5b2b82ce12` | `dc014ae6f4b3…`, `1121102798461aa586bed1f577018c343a8a4a4f` |
| EXP, enmienda RX-A1 y corrección de estado | `5108ddc09d6e7743feec909127feab927c9ecd03`, `cef3ae706311fd0c65a6fd2ad9952ac60b0756f6` | `f1f72bd24346…`, `f7cbf806bbb2…` |
| EXP, enmienda RX-A2 (STATIC en `bba9899a7`) | `44f61e337758d246a123302aad0d2c21749b49bb` | `5e15b6a3d8e66ed3221f6172ac7e0eb1152676df` |
| EXP, candidato técnico | `c4de52e56ddaa478637001b171d7434fa1949c16` | `3c1a47c773fc9955badef2e52793706c08a9d67d` |
| EXP, descendiente documental | `3b5f29e19a10512e3ef7c26dbeb353a5e69e7495` | `422ae801ef5a6ea69945b50af9ec87056e90787e` |
| DXF1, enmienda AX-D6 y AD-3 | `4a2a8397ce24b117ff36bf306a618ef461e67891` | `9f89b352e11b146c5fb408d4a0aa538041f318cf` |
| **DXF1, candidato técnico = contenido técnico del candidato integrado** | `a185b761e4cb590cde2fc780a5f640c4d95c543e` | `e77fccf77acd476fb637547b7a12e4fd0968929e` |
| DXF1, descendiente documental | `7b3e4d3ca39375f799697b38aced5f40c3a78aef` | `278f7e782c408552d93b8e06002598948a32fa5f` |

## 3. Candidato integrado

La integración siguió el orden RC → EXP → DXF1 por avances rápidos (`--ff-only`) de
`integration/pre-g9b-maint-interop`: `d6014570` → `c2d59b7c` (P3) → `3b5f29e1` (P4) →
`7b3e4d3c` (P5). Cada rama de incremento fusionó (`--no-ff`) la integración anterior, de modo
que cada avance rápido conserva exactamente la identidad verificada. Los hitos RC-M y DXF1-M
son antecesores de todas las ramas posteriores y nunca se copiaron. Sobre `7b3e4d3c` se añadió
este informe (`03a2cc84a`, primer candidato integrado) y la reconciliación del inventario JUnit
integrado (§11). **El candidato integrado verificado es R
`002bf8881f3100a30527bbc99b67567a14dedcc1` (árbol `a101e0fe2aa4e0f98f85da83161cd79200a9a5e6`)**,
seguido de descendientes solo documentales; su contenido técnico es el de `a185b761e4cb` salvo
el inventario y el pin del registro. Diferencia con la base: 143 ficheros, +29 281/−295 en
`7b3e4d3c`.

## 4. Evidencia de RC-S0 y DXF1-S0 (P1)

- **RC-S0** ([informe](pre_g9b_maint_a_dxf0_rc_s0_characterization_report.md)): C-1 en las doce
  rutas con fallo inyectado tras el análisis (ocho transaccionales hoy; cuatro sin transacción,
  F8, que RC debía encaminar por `AppD`), C-2 (1.2.2 aislada, imagen del candidato `a6562fa30`:
  abre, ignora, registra la imagen vacía y pierde la entrada al guardar, como predice el
  contrato), C-3 (Classic perdía la entrada en todas las rutas de guardado, que usan el mismo
  escritor: preservación opaca viable, sin barrera), C-5 actual (escáneres y trabajador
  rechazaban la entrada; OBS-RC-S0-2). STATIC `verification-6d834570…` y PHASE
  `verification-728903b8…` ACCEPTED/COMPLETE.
- **DXF1-S0** ([informe](pre_g9b_maint_a_dxf1_s0_characterization_report.md)): NUM-1 a NUM-10
  exactos bit a bit; ruta de creación R2 exacta y estable en bytes; KD-1 (pérdida del bloque en
  la redefinición por sustitución) fijado como defecto conocido; primeras mediciones de
  constantes. STATIC `verification-9fe874d9…` y PHASE `verification-52107939…`
  ACCEPTED/COMPLETE.
- Revisión técnica del coordinador en P1: sin contradicción material con los contratos.

## 5. Hitos RC-M y DXF1-M (P2)

- **RC-M** `bb9efe5b4`: tipos puros del almacén (`DxfReferenceId`, `DxfReferenceExportPreference`,
  `DxfReferenceStorePolicy` con 10 000 referencias, 1 500 000 valores y `maxEntryBytes`
  derivado 35 740 000, `DxfStoredReference`, `DxfReferenceLookup`, `DxfReferenceStoreSnapshot`,
  `DxfReferenceStoreSnapshotProvider`). Defecto registrado: sus siete entradas de
  `docs/upstream/modified-files.yml` estaban mal formadas; se repararon en el commit técnico de
  RC sin enmendar RC-M, y EXP y DXF1 recibieron la reparación al fusionar el RC integrado.
- **DXF1-M** `f75e3d6ef`: analizador de solo lectura del bloque `approximationProvenance`
  `version="1"`, aplicabilidad y lecturas informativas, aditivo, sin cambio de geometría ni del
  DAG.

## 6. C-4 y C-5 de RC

- **C-4** sobre la implementación, ciclo completo Open → Save → Reopen con el documento anterior
  retenido (evidencia `artifacts/agent/pre-g9b-maint-a-dxf0-rc-c4-571cd19c/`, SHA256SUMS
  `4f88448221f6…`; y `…-c4b-6db93cbb/`, `747b9d1b3e3d…`, en el worktree RC). El criterio de un
  cuarto de 1 GiB no se cumplía con geometría densa (448–512 MiB): parada y decisión autoral
  **AD-1** (`Keep budget, relax to ½`), registrada en
  [pre_g9b_maint_interop_author_decisions.md](pre_g9b_maint_interop_author_decisions.md).
- **Lectura (a) del coordinador, para revisión del autor:** el contrato §5.3 mide el consumo como
  el heap mínimo del ciclo completo; AD-1 cambió la fracción, no la métrica. Con esa lectura todos
  los corpus completan el ciclo con 512 MiB; el peor caso adversarial (10 000 referencias,
  1,5 M valores, 100 % de `maxEntryBytes`, geometría densa) completa 5/5 con 512 MiB, su heap
  mínimo está entre 464 y 480 MiB y la ocupación tras compactación completa es de unos
  470–472 MiB (margen de unos 40 MiB). Con la lectura (b) (pico antes de GC en la ejecución de
  1 GiB ≤ 512 MiB) fallarían TYP10000 (548,9), REP (621,2) y WORST (748,7). El pico ocurre en
  Reopen, con ambos documentos coexistiendo. El 50 % vale solo para estos corpus, JDK 25.0.4 con
  G1 y esta estación. Deuda independiente `DEBT-INTEROP-TESS-MEM`.
- Casos de seguridad del lector (sobrepresupuesto honesto, subdeclarado, un byte por encima de
  `maxEntryBytes`, bomba de inflado): rechazados con el documento anterior intacto.
- **C-5** en el presupuesto: escáneres de inspección y de modo angular, trabajador experto e
  instantánea de recuperación reconocen y validan la entrada; sin rechazo de 4 MiB;
  OBS-RC-S0-2 corregida para el almacén.

## 7. Resultados de pruebas de RC

RC-1 a RC-26 (RC-25 (f) incluido), SEP-5, regresión C-1 (pines de RC-S0 convertidos al
comportamiento del contrato, cada uno documentado), DX-1 a DX-13 sin regresión, presencia por
grupo de 210/220/230 según D-R4-1. PHASE ejecutó `rc.shared` 45 y `rc.desktop` 235 pruebas;
INTEGRATION `core.shared` 453 y `core.desktop` 126; sin fallos. Detalle en el
[informe RC](pre_g9b_maint_a_dxf0_rc_candidate_report.md).

## 8. Conformidad DXF externa

Lectores: AutoCAD Core Console 2026 (`ACADVER` 25.1, W.164.0.0) y ezdxf 1.4.2 (Python 3.13.9,
directorio local de solo lectura, nunca dependencia del producto). Ficheros escritos por el
exportador implementado.

- **Formato DXF y `REFERENCE_DEFINITION`:** ezdxf lee exactamente todos los valores (0 ulp) en
  todas las fixtures doradas y en las 441 de validación.
- **AutoCAD 2026:** conforme en las fixtures ordinarias (≤ 4 ulp; geometría ≤ 4,7e-16; AUDIT
  limpio). Los barridos adversariales revelaron límites del lector: decisión **D-EXP-1** y
  enmienda **RX-A1** (envolvente experimental: pesos ≥ 1e-8, |coordenadas| ≤ 1e70, tramos ≥ 1e-8;
  aviso no bloqueante `AUTOCAD_ENVELOPE_EXCEEDED`; bit 16 en grado 1 cerrado aceptado solo con
  definición, cierre y evaluación sin cambios). Dos fallos dentro de esa envolvente (cierre
  inferido; desviación en tramos cortos respecto a la magnitud de los nudos): decisión **RX-A2**
  y enmienda con dos condiciones nuevas, validadas de forma independiente (diseño fijado en
  `290b13407` antes de ejecutar AutoCAD; 228/228 conformes dentro; 182 conformes y 31
  limitaciones documentadas fuera; 0 discrepancias de lado). Los dos barridos que fallaron se
  conservan como evidencia negativa.
- **Para revisión del autor:** AR-1, C1 es una distancia absoluta entre extremos (≥ 1e-8), no
  una razón, porque ninguna razón separaba los casos; AR-2, C2 (tramo ≥ 1e-2 × magnitud del
  nudo) dio un falso positivo demostrado en 2/50 splines del corpus (la misma curva de grado 1
  con 705 puntos y nudos enteros uniformes); quedan registradas tres alternativas sin
  implementar.
- Registros: [RX-A1](pre_g9b_maint_a_dxf0_exp_amendment_record.md),
  [RX-A2](pre_g9b_maint_a_dxf0_exp_rx_a2_amendment_record.md),
  [informe EXP](pre_g9b_maint_a_dxf0_exp_candidate_report.md). Evidencia en
  `artifacts/agent/pre-g9b-maint-a-dxf0-exp-conformance/` del worktree EXP.

## 9. Aproximación numérica y constantes

- Constantes `bspline-param-lsq-constants/v1` **fijadas por la decisión autoral AX-D6**: valores
  candidatos del §8 salvo la tolerancia propuesta, que pasa a `max(10^-5·D, 2·ε_floor)`;
  `B_DEPTH_MAX` y `B_WORK_MAX` reservadas a `MAINT-A-DXF1b`. Texto de la enmienda preparado por
  el agente, pendiente de revisión autoral.
- Con la propuesta de AX-D6, AP-2 (cuarto de circunferencia racional, q = 3) converge con
  11 puntos y estimación 9,24e-6; los barridos aleatorios pasan de 36/23/16 a 59/48/30 éxitos de
  60 (razones de pesos 2, 10 y 100). Se exige `residualMax` y `errorEstimate` ≤ ε y se conserva
  `VERIFICATION_NOT_PASSED`. Evidencia de las mediciones con la propuesta anterior conservada
  (`artifacts/agent/pre-g9b-maint-a-dxf1-ax-d6-evidence-827c9ffb/`, SHA256SUMS `fd927c78965…`).
- Interpretaciones I-DXF1-1 a I-DXF1-6 en el [informe DXF1](pre_g9b_maint_a_dxf1_candidate_report.md).

## 10. Persistencia, identidad, Undo/Redo y no regresión

- Referencias fuera de `Construction` y del DAG, con identidad de 128 bits propia; datos fuente y
  transformados persistidos y validados bit a bit; preparación y confirmación en todas las rutas;
  conservación opaca en Classic; pérdida declarada en 1.2.2.
- Construcciones de DXF1 con persistencia binary64 exacta (ruta R2), bloque de procedencia pasivo,
  aplicabilidad por resumen de definición, conservación del bloque en la redefinición compatible
  por sustitución (KD-1 cerrado), Undo/Redo, copiar y pegar, Insert File; un fallo no deja
  construcción parcial, ni paso de Undo, ni cambia la referencia, ni deja historial persistente.
- Exportación ordinaria idéntica en bytes con la opción desactivada; flujo G5 heredado intacto.
- Implementación única de la regla de escape `\u{H…}` en `org.geocedg.common.text.CodePointEscape`,
  sin dependencia de `kernel.bspline` hacia `importer.*`.

## 11. Verificación

Ejecuciones por incremento (todas sobre su candidato congelado y limpio; `git diff --check`
limpio):

| Incremento | STATIC | PHASE | INTEGRATION |
|---|---|---|---|
| RC-S0 `5a07ad6b5` | `verification-6d83457050a349e7b9cd91d3c3b274d3` | `verification-728903b8ef214fa7bc0397f3f2f43976` | — (clase `BOUNDED_PHASE`) |
| DXF1-S0 `72b4a5194` | `verification-9fe874d969594ab1891820ac18808a10` | `verification-5210793948b34603a535a46423ac7d04` | — (clase `BOUNDED_PHASE`) |
| RC `2dd5a852d` | `verification-daaa89e0ebf748979d1a636b01446acd` | `verification-0fdf8785778549c5a1cf0633a48d148f` | `verification-3bd0eaf36fc140de822a09f388c7d636` |
| EXP `c4de52e56` | `verification-16765a5474374a27bef2ad248b750d7c` | `verification-3a063e24f75e4b339066d979b771db05` | `verification-3d785e1bbec64a168016ccb3b3635442` |
| DXF1 `a185b761e` | `verification-8a50973896444ed9bee26a1f23845e43` | `verification-3329bb8bffb949ffa80970f8a3ff474d` | `verification-1b049f544de24e8f8a3fab816fa9a188` |

Todas ACCEPTED/COMPLETE. STATIC de los descendientes documentales: RC-S0
`verification-cdfe03a7…`, DXF1-S0 `verification-e6d603f3…`, RC `verification-9ed62fd3…` y
`verification-009f8a7e…`, EXP `verification-9d1a0ada…` (RX-A1 corregida),
`verification-5f40115a…` (RX-A2, en `bba9899a7`) y `verification-8a5b3629…`, DXF1
`verification-d1bd13b0…` (AX-D6) y `verification-59b15a6c…`. Diagnósticos: solo los permanentes
(`diagnostic.governance` FINDING del protocolo de recuperación; `historical-consistency`
UNAVAILABLE). Registros bajo `artifacts/agent/` de cada worktree.

**Verificación del candidato integrado.** Todas las ejecuciones son secuenciales, con registros
frescos en `artifacts/agent/` del worktree de integración; `FINAL` no se ejecutó ni se propone.

*(i) Primer candidato integrado* `03a2cc84a01aafa8688c25c6d5b5f326a73c4c86` (árbol
`b4752d9079090e32e5f7fe172675c07943209032`), evidencia histórica; `git diff --check d601457036a7
03a2cc84a` limpio:

| Perfil | Run id | Veredicto | JUnit ejecutados | Raíz de registro |
|---|---|---|---|---|
| `STATIC` | `verification-59876e6ea0ac43a39f9d4164ae492cc1` | `ACCEPTED` / `COMPLETE` (3/3) | — | `artifacts/agent/pre-g9b-maint-interop-static-03a2cc84` |
| `PHASE PRE-G9B-MAINT-A-DXF0-RC-S0` | `verification-b0f92b3d775548e4bfca75a724eabcca` | `ACCEPTED` / `COMPLETE` (4/4) | Desktop 39 | `artifacts/agent/pre-g9b-maint-interop-phase-rc-s0-03a2cc84` |
| `PHASE PRE-G9B-MAINT-A-DXF1-S0` | `verification-b6638237edc84d0ca369ca4d4654612e` | `ACCEPTED` / `COMPLETE` (6/6) | shared 35; Desktop 6 | `artifacts/agent/pre-g9b-maint-interop-phase-dxf1-s0-03a2cc84` |
| `PHASE PRE-G9B-MAINT-A-DXF0-RC` | `verification-2ee3bcdddd4940fc8a0f1c8b1e4b2222` | **`REJECTED_VERIFICATION_CORE` / `UNTRUSTED`** (5/6) | shared 54; Desktop 235 | `artifacts/agent/pre-g9b-maint-interop-phase-rc-03a2cc84` |
| `PHASE PRE-G9B-MAINT-A-DXF0-EXP` | `verification-d1e45b761460492bb7cb59988bd51ef0` | **`REJECTED_VERIFICATION_CORE` / `UNTRUSTED`** (5/6) | shared 189; Desktop 174 | `artifacts/agent/pre-g9b-maint-interop-phase-exp-03a2cc84` |
| `PHASE PRE-G9B-MAINT-A-DXF1` | `verification-6de0094179fe4cd1bdc9a97b79d21024` | `ACCEPTED` / `COMPLETE` (6/6) | shared 106; Desktop 75 | `artifacts/agent/pre-g9b-maint-interop-phase-dxf1-03a2cc84` |
| `INTEGRATION` | `verification-d0eee7ce640c498abb4dbd9025667541` | `ACCEPTED` / `COMPLETE` (18/18) | `core.shared` 453; `core.desktop` 126 | `artifacts/agent/pre-g9b-maint-interop-integration-03a2cc84` |

Causa de los dos rechazos: selecciones con comodines obsoletas, sin fallo de producto (ninguna
prueba falló ni se omitió). El nodo `junit.shared.…semantic` de RC y de EXP quedó `UNTRUSTED`
(«Executed JUnit identities differ from the tracked selection inventory») porque los filtros
`org.geocedg.common.importer.dxf.*` y `org.geocedg.common.kernel.bspline.PreG9BMaintADxf1*`
recogían clases de prueba añadidas después por esta operación: RC 45 → 54
(`PreG9BMaintADxf1ServiceTest`); EXP 166 → 189 (`PreG9BMaintADxf1ServiceTest`,
`PreG9BMaintADxf1FamilyProvenanceTest`, `PreG9BMaintADxf1S0NumericPersistenceTest`). Sin esas
clases, las identidades ejecutadas coinciden exactamente con las registradas; ninguna faltaba.

*(ii) Candidato integrado reconciliado R* `002bf8881f3100a30527bbc99b67567a14dedcc1` (árbol
`a101e0fe2aa4e0f98f85da83161cd79200a9a5e6`), commit «PRE-G9B-MAINT INTEROP: reconcile the
integrated JUnit inventory». Su contenido técnico es el de `a185b761e4cb` sin cambios, salvo el
inventario JUnit y el registro de verificación: `excluded_test_filters` con exactamente las clases
ajenas posteriores en `pre-g9b-maint-a-dxf0.shared` (90 identidades), `pre-g9b-maint-a-dxf0-rc.shared`
(45) y `pre-g9b-maint-a-dxf0-exp.shared` (166), cada una con su recuento y huella registrados;
evidencia de descubrimiento y de las tres selecciones ejecutada sobre `b4752d907`; pin
`junit_inventory` `90a43b071541e68f59f9792939c2ab2eafa41aee445ae05fa3032bd26c2b37fa`. `INFRA_UNIT` de
desarrollo `verification-ec01f2d2d5f941f6812e4096f9896cd6`: 21 de 22, con la única violación
conocida de `assets-manifest.yml`. `git diff --check d601457036a7 002bf8881` limpio:

| Perfil | Run id | Veredicto | JUnit ejecutados | Raíz de registro |
|---|---|---|---|---|
| `STATIC` | `verification-b28132f5426f464ead41dd18c8661811` | `ACCEPTED` / `COMPLETE` (3/3) | — | `artifacts/agent/pre-g9b-maint-interop-static-002bf888` |
| `PHASE PRE-G9B-MAINT-A-DXF0-RC-S0` | `verification-6e149ffdf4f545aea93de71a871de54b` | `ACCEPTED` / `COMPLETE` (4/4) | Desktop 39 | `artifacts/agent/pre-g9b-maint-interop-phase-rc-s0-002bf888` |
| `PHASE PRE-G9B-MAINT-A-DXF1-S0` | `verification-f87d67355f0842918fc0b95a0e8ec84e` | `ACCEPTED` / `COMPLETE` (6/6) | shared 35; Desktop 6 | `artifacts/agent/pre-g9b-maint-interop-phase-dxf1-s0-002bf888` |
| `PHASE PRE-G9B-MAINT-A-DXF0-RC` | `verification-40915395464446aaa7b99e54c755d9b4` | `ACCEPTED` / `COMPLETE` (6/6) | shared 45; Desktop 235 | `artifacts/agent/pre-g9b-maint-interop-phase-rc-002bf888` |
| `PHASE PRE-G9B-MAINT-A-DXF0-EXP` | `verification-0e93e1b02fa2467199315af738fc3809` | `ACCEPTED` / `COMPLETE` (6/6) | shared 166; Desktop 174 | `artifacts/agent/pre-g9b-maint-interop-phase-exp-002bf888` |
| `PHASE PRE-G9B-MAINT-A-DXF1` | `verification-28d2beeb671647bbb7022a290662c530` | `ACCEPTED` / `COMPLETE` (6/6) | shared 106; Desktop 75 | `artifacts/agent/pre-g9b-maint-interop-phase-dxf1-002bf888` |
| `PHASE PRE-G9B-MAINT-A-DXF0` | `verification-3d75bf1d56c7403e8a24a2a14d726a07` | `ACCEPTED` / `COMPLETE` (6/6) | shared 90; Desktop 313 | `artifacts/agent/pre-g9b-maint-interop-phase-dxf0-002bf888` |
| `INTEGRATION` | `verification-20817630c52543c38ad8e9f3c9195dfa` | `ACCEPTED` / `COMPLETE` (18/18) | `core.shared` 453; `core.desktop` 126 | `artifacts/agent/pre-g9b-maint-interop-integration-002bf888` |

Todas las pruebas JUnit ejecutadas pasaron (sin fallos, errores ni omisiones). Diagnósticos: en
`STATIC` e `INTEGRATION`, solo los permanentes (`diagnostic.governance` FINDING;
`diagnostic.historical-consistency` UNAVAILABLE); el resto, incluidas las cuatro proyecciones de
Checkstyle de `INTEGRATION`, limpio; los `PHASE` no tienen hojas de diagnóstico. La selección
`PRE-G9B-MAINT-A2` no cambió y no se reejecutó. Son resultados técnicos: no constituyen aprobación
del autor.

## 12. Diagnósticos y deudas diferenciadas

| Id | Tipo | Estado |
|---|---|---|
| D-INT-1 | contradicción código–contrato: el lector A2 rechaza un bloque `version="1"` con atributo duplicado; `dxf-spline-approximation/v1` §10.3 exige cargarlo como `NOT_INTERPRETABLE` y conservarlo byte a byte | **decisión autoral pendiente**; A2 sin cambios, fijado en prueba |
| DEBT-INTEROP-TESS-MEM | memoria de la teselación de referencias | deuda independiente (AD-1) |
| AR-2 | posibles falsos positivos de C2 | alternativas registradas, sin implementar |
| `infra.static-semantic` | pin de `assets-manifest.yml` | preexistente en `main` |
| `final.desktop` | inventario no refrescable por `PreG9BCu2AuthorModelConsumerTest` | preexistente (CU2) |
| OBS-RC-S0-2 (otras entradas) y OBS-RC-S0-3 | escáner de modo angular con entradas grandes distintas del almacén | preexistente |
| DT-1, DT-2 | exponentes de la exportación ordinaria; `70 = 15` | fuera de alcance |
| Observación EXP | etiquetado `b_{1}`/`b_{2}` con un segundo `BSpline` de grado literal | no investigado |

## 13. Modificaciones del código upstream

| Fichero | Cambio | Autoridad |
|---|---|---|
| `MyXMLioJre` | rama de lectura de `geocedg_references.xml`, paso de escritura previo a `geogebra.xml`, bytes opacos de Classic (+96/−2) | `reference-store.md` §13, §7.2 |
| `AppD` | entrada única GeoCeDG que encamina las rutas de bytes de archivo por la transacción nativa; captura y restauración del `setXML` de API; descarte de los bytes opacos de Classic en New y en sustitución por API (+106/−4) | §7.1, §13; los descartes de Classic exceden la lista de §13 pero los exige §7.2 (desviación registrada) |
| `GgbAPID` | `setBase64` usa esa entrada (+19) | §7.1 (desviación de perímetro registrada) |
| `Construction` | gancho de 5 líneas en `replacePrepared` que conserva el bloque de procedencia en la redefinición compatible por sustitución (KD-1, AX-D13) | `dxf-spline-approximation/v1`; **desviación del plan operativo §4.3**, que no preveía rutas upstream para DXF1 |

Todos registrados en `docs/upstream/modified-files.yml`. `MyXMLHandler`, `getFullXML`,
`doParseXML`, Undo e identidad espacial no se modificaron.

## 14. Guiones de smoke (preparados, no ejecutados)

- RC: [pre_g9b_maint_a_dxf0_rc_author_smoke_guide.md](pre_g9b_maint_a_dxf0_rc_author_smoke_guide.md)
- EXP: [pre_g9b_maint_a_dxf0_exp_author_smoke_guide.md](pre_g9b_maint_a_dxf0_exp_author_smoke_guide.md)
- DXF1: [pre_g9b_maint_a_dxf1_author_smoke_guide.md](pre_g9b_maint_a_dxf1_author_smoke_guide.md)

## 15. Riesgos y limitaciones

- El margen de memoria de C-4 en el peor caso es estrecho (unos 40 MiB) y depende del recolector
  y del heap; los picos con 1 GiB superan 512 MiB.
- La conformidad AutoCAD es empírica, de una versión y limitada al dominio caracterizado; fuera de
  la envolvente AutoCAD puede rechazar la spline o el dibujo, bloquearse o alterar la geometría
  (con aviso).
- Las tres enmiendas (RX-A1, RX-A2, AX-D6) tienen el texto pendiente de revisión autoral.
- `CORE + FOCUSED` no es cobertura exhaustiva; `FINAL` no se ha ejecutado.

## 16. Ramas y worktrees

| Worktree | Rama | Cabeza |
|---|---|---|
| `GeoCeDG-wt-maint-a-dxf0-rc-s0` | `phase/pre-g9b-maint-a-dxf0-rc-s0` | `83a59c809` |
| `GeoCeDG-wt-maint-a-dxf1-s0` | `phase/pre-g9b-maint-a-dxf1-s0` | `9959a9a0d` |
| `GeoCeDG-wt-maint-a-dxf0-rc` | `phase/pre-g9b-maint-a-dxf0-rc` | `c2d59b7c4` |
| `GeoCeDG-wt-maint-a-dxf0-exp` | `phase/pre-g9b-maint-a-dxf0-exp` | `3b5f29e19` |
| `GeoCeDG-wt-maint-a-dxf1` | `phase/pre-g9b-maint-a-dxf1` | `7b3e4d3ca` |
| `GeoCeDG-wt-maint-interop-integration` | `integration/pre-g9b-maint-interop` | este informe |

Se conservan, con sus evidencias, hasta la decisión autoral de cierre. Las ramas históricas de
A-N2 no se tocaron. El checkout principal sigue en `main` `9547ed797`.

## 17. Propuesta de cierre y publicación (no ejecutada)

1. Revisión autoral: smokes de RC, EXP y DXF1; textos de RX-A1, RX-A2 y AX-D6; lectura (a) de
   C-4; AR-1 y AR-2; desviaciones de perímetro (§13); decisión D-INT-1.
2. Si el autor aprueba un commit y árbol integrados exactos, un cierre documental registraría la
   aprobación, el estado de la hoja de ruta y la publicación.
3. Publicación por AGENTS §8.1: lectura del `main` remoto, comprobación de antecesor, avance
   rápido no forzado de `main` y un único `git push origin main`, solo con autorización expresa
   sobre ese commit y árbol.
