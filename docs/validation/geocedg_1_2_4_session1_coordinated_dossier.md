# GeoCeDG 1.2.4 — Expediente coordinado de la primera sesión (P0 y bloques A, B y C)

| Campo | Valor |
|---|---|
| Operación | Primera sesión del ciclo de mantenimiento GeoCeDG 1.2.4 (instrucción del autor del 2026-12-02, «GeoCeDG 1.2.4 — DT-2, recuperación de la verificación y mantenimiento operativo», §12; [entrada del plan](../roadmap/geocedg_roadmap.md#2026-12-02--apertura-del-ciclo-de-mantenimiento-geocedg-124-p0)) |
| Estado | Expediente de coordinación. `selfApproved=false`. No aprueba, no integra, no publica, no etiqueta, no cambia la versión de producto y no construye paquetes. Un PASS técnico no equivale a aprobación del autor |
| Rama | `integration/geocedg-1.2.4`, sobre P0 `d1b87546558d18e175fe1f2ba7237d78e591195e`. Las ramas de A, B y C no se han integrado (la integración es una actuación posterior no autorizada, §1.6) |
| Expedientes de puerta | A: `research/geocedg-1.2.4-a-dt2` @ `720964ee`, `docs/validation/geocedg_1_2_4_gate_a_dt2_dossier.md`. B: `research/geocedg-1.2.4-b-dcu2` @ `3dd7cbf5`, `docs/validation/geocedg_1_2_4_gate_b_dcu2_dossier.md`. C: `maintenance/geocedg-1.2.4-c-ops` @ `7ad052a4`, `docs/validation/geocedg_1_2_4_gate_c_operational_dossier.md` |
| Evidencia | Directorios no versionados del checkout principal: `artifacts/agent/geocedg-1.2.4-p0/`, `…-a-dt2/`, `…-b-dcu2/`, `…-c/` y `…-coordination/` (§6) |

Los enlaces a los expedientes de puerta se dan como rama, commit y ruta porque esos ficheros no están en esta rama
hasta que se integren.

## 1. Informe ejecutivo final

### 1.1 Resultado de cada bloque

| Bloque | Resultado | Estado |
|---|---|---|
| P0 | Baseline comprobado (`main` = `Q` `0829c196`, `v1.2.3` → `T` `503994b6`), cierre de 1.2.3 reconciliado, plan del ciclo y deudas inscritas en el plan y el registro de deudas | Terminado (`d1b87546`) |
| A — DT-2 | **Causa demostrada.** El predicado 2 de `dxf-spline-reference/v1` rechaza sólo por la bandera periódica. AutoCAD 2026 recalcula el bit 2 como anotación de costura C¹ de una curva cerrada **anclada** y conserva bit a bit nudos, puntos de control y pesos, de modo que admitir esos datos no cambia la curva. El alcance real es mayor que `70 = 15` (también `70 = 11` y splines creadas por AutoCAD). **Recomendación: viable como corrección focal** en el adaptador DXF, con una enmienda del contrato; sin cambios de núcleo, persistencia, identidad ni semántica | Expediente terminado; diseño pendiente del autor (D-A1, D-A2) |
| B — D-CU2 | **Causa demostrada.** Regresión numérica de aislamiento de raíces del resolvedor de intersecciones Locus V2, introducida por `daf795dcd` (en 1.2.1): una muestra de la rejilla cae en la ventana de evaluación C-12 y actúa como barrera; se pierde una raíz correcta sin certificación falsa. **FINAL-INVENTORY-STALE**: sólo `final.desktop` está desfasado, y no puede regenerarse mientras D-CU2 falle | Expediente terminado; corrección pendiente del autor (D-B1, D-B2) |
| C — operativo | Cinco correcciones focales terminadas en un candidato local: ICONS-5-TEXT, política de etiquetas, registro de `LayerManager`, registro de los 105 añadidos y política de texto `.dxf`/`.tokens`. BUNDLE-GEN-1 queda bloqueado por una decisión normativa. Bundles: candidato de validación `locus-v2` generado, verificado y reproducible; `bundle_source` bloqueado sólo por los presupuestos del catálogo (una generación diagnóstica con presupuestos explícitos se genera y verifica); `bundle_knowledge` bloqueado por BUNDLE-GEN-1 | Candidato local; propuestas pendientes (D-C1…D-C8) |

### 1.2 Cambios e identidades exactas

| Rama | Commit | Árbol | Contenido |
|---|---|---|---|
| `integration/geocedg-1.2.4` | `d1b87546558d18e175fe1f2ba7237d78e591195e` | `5aeb42044e1e5f64f5372335326d188287eb222e` | P0: plan y registro de deudas (documental) |
| `integration/geocedg-1.2.4` | este commit | — | Este expediente (documental) |
| `research/geocedg-1.2.4-a-dt2` | `49e498ba643c962ad7ced0b9a48fd1a0ff3d44ea` | `e7e3b98de7d19247b89340e742a9fcc16be3f5bd` | Expediente A |
| `research/geocedg-1.2.4-a-dt2` | `720964ee3a7dd2ca870949a889fffcf7d5966f13` | `102d5f7d506c8b112843ff95eb1f9967362c289b` | Expediente A: corroboración INTEROP y estado de la afirmación del lote |
| `research/geocedg-1.2.4-b-dcu2` | `3dd7cbf539d0469f58c3f432c56e0311dc6b7f17` | `1b6c01b48044f9759ff6eb6f97ace79ab308fb12` | Expediente B |
| `maintenance/geocedg-1.2.4-c-ops` | `fe73d20694e8fdbcc7384c26f4503fecc42f77bd` | `4505e3f35145de93ba36bb312db12c1fd721c723` | C6: estado de redistribución de los cinco iconos y pines |
| `maintenance/geocedg-1.2.4-c-ops` | `ba2981b1f6060d02a7f8d16015cdf09587ffb3e4` | `cd1a599f7e42e232d8de5db7167b845f51523014` | C7: política de etiquetas en `windows-packaging.md` |
| `maintenance/geocedg-1.2.4-c-ops` | `8a5874b46f520f6e6ce0cb81e3562820c9e68068` | `2317ea0b6fe1e6c6b6d6f656e27cf10cdf7f4d43` | C3: entrada de `LayerManager` en el registro upstream |
| `maintenance/geocedg-1.2.4-c-ops` | `0864e32040baaa6b3620c1072f0875757d449850` | `413610e263e4cfe07f610e8dcd714f2078e921b1` | C4: 105 entradas en el registro upstream |
| `maintenance/geocedg-1.2.4-c-ops` | `95a665b4513e5d8c9aeb46d15aacff21b3096ae3` | `f714120637c8ba1151e498bced6fa476705a7816` | C2: política de texto `.dxf`/`.tokens` en generador y verificador, con pruebas |
| `maintenance/geocedg-1.2.4-c-ops` | `792162b87c10dc0729cd10b33d6d3878aedcd78e` | `9cc4d77a29aab5be32d676206d04b16d19db7193` | Expediente C (documental) |
| `maintenance/geocedg-1.2.4-c-ops` | `7ad052a4b78139acca154911ebb038e6e223a510` | `7b309fc7b7130c752ddce605c3d77c5a9d089f2b` | Expediente C: alcance exacto de los pines de verificación (documental; cabeza de la rama) |

No se ha tocado `main`, ninguna etiqueta, ninguna release de GitHub, `T`, los paquetes de 1.2.3 ni sus evidencias, ni
`geocedg_book`. No se ha cambiado el código de producto, ninguna prueba Java, ningún oráculo, tolerancia, modelo,
catálogo de verificación ni inventario.

### 1.3 Verificaciones ejecutadas y reutilizadas

| Objeto | Verificación | Resultado | Registro |
|---|---|---|---|
| P0 `d1b87546` | `documentary-descendant` frente a `Q` | `DOCUMENTARY_ONLY`; resultado técnico reutilizable de `Q` | evidencia de coordinación |
| P0 `d1b87546` | STATIC | `ACCEPTED`/`COMPLETE`, `verification-f71a15d2b7094440959b46ead10ab0df` | `artifacts/agent/geocedg-1.2.4-p0-static-d1b87546/` (worktree de integración) |
| A `49e498ba` | `documentary-descendant` frente a P0 | `DOCUMENTARY_ONLY`; reutilizable de `d1b87546` | evidencia de coordinación |
| A `49e498ba` | STATIC | `ACCEPTED`/`COMPLETE`, `verification-d41ed5ab5e0142a7b72fe6ded836abf0` | `artifacts/agent/geocedg-1.2.4-a-static-49e498ba/` (worktree A) |
| A `720964ee` | `documentary-descendant` frente a P0 | `DOCUMENTARY_ONLY`; reutilizable de `d1b87546` | evidencia de coordinación |
| A `720964ee` | STATIC | `ACCEPTED`/`COMPLETE`, `verification-87c10e3cbe8642758801ac5868e20b99` | `artifacts/agent/geocedg-1.2.4-a-static-720964ee/` (worktree A) |
| B `3dd7cbf5` | `documentary-descendant` frente a P0 | `DOCUMENTARY_ONLY`; reutilizable de `d1b87546` | evidencia de coordinación |
| B `3dd7cbf5` | STATIC | `ACCEPTED`/`COMPLETE`, `verification-a7c469d489694e6bba33bcb307cf4c88` | `artifacts/agent/geocedg-1.2.4-b-static-3dd7cbf5/` (worktree B) |
| C `ba2981b1` | STATIC | `ACCEPTED`/`COMPLETE`, `verification-e5131af7c9324ee3bfc9a433f73ae197` | `artifacts/agent/geocedg-1.2.4-c-static-ba2981b1/` (worktree C) |
| C `ba2981b1` | INFRA_UNIT | `ACCEPTED`/`COMPLETE`, `verification-36386e88cb5f46aa99f1b7386b32a87c` | `artifacts/agent/geocedg-1.2.4-c-infra-unit-ba2981b1/` (worktree C) |
| C `0864e320` | Aserción de frontera upstream, esquema del registro | 1714 registradas; válido | evidencia C |
| C `0864e320` | `PreG9BR6CapabilityMatrixTest.completeness*` (Gradle, una clase) | 2 pruebas, 0 fallos | evidencia C |
| C `95a665b4` | `knowledge-bundle.tests.ps1` | pasa | evidencia C |
| C `95a665b4` | Generadores canónicos `source`, `knowledge`, `locus-v2` | salidas 1 (presupuesto de troceado), 1 (BUNDLE-GEN-1) y 0; candidato `locus-v2` verificado por el verificador independiente e idéntico byte a byte en una segunda generación; generación diagnóstica de `source` con presupuestos explícitos generada y verificada | evidencia C |
| C `792162b8` | `documentary-descendant` frente a `95a665b4` | `DOCUMENTARY_ONLY`; reutilizable de `95a665b4` | evidencia de coordinación |
| C `792162b8` | `documentary-descendant` frente a P0 | `REQUIRES_DECISION`: C cambia entradas ejecutables y normativas (esperado; por eso se ejecutan STATIC e INFRA_UNIT sobre la cabeza) | evidencia de coordinación |
| C `792162b8` | STATIC | `ACCEPTED`/`COMPLETE`, `verification-53cefa67c2bf4491a4d040ebc935dc37` | `artifacts/agent/geocedg-1.2.4-c-static-792162b8/` (worktree C) |
| C `792162b8` | INFRA_UNIT | `ACCEPTED`/`COMPLETE`, `verification-2717ba24f7cd4dd7bd585a853c88299c` | `artifacts/agent/geocedg-1.2.4-c-infra-unit-792162b8/` (worktree C) |
| C `7ad052a4` | `documentary-descendant` frente a `792162b8` | `DOCUMENTARY_ONLY`; reutilizable de `792162b8` (INFRA_UNIT incluido) | evidencia de coordinación |
| C `7ad052a4` | STATIC | `ACCEPTED`/`COMPLETE`, `verification-9c8ebea2e77944f1a3a72a6c75a4be8f` | `artifacts/agent/geocedg-1.2.4-c-static-7ad052a4/` (worktree C) |

Ejecuciones de investigación (no son verificaciones de aceptación):
- **A:** AutoCAD 2026 Core Console sobre fixtures sintéticos y entidades creadas por AutoCAD; una sonda externa sobre el
  `common.jar` del paquete 1.2.3 publicado; cálculo exacto con sympy.
- **B:** la clase `PreG9BCu2AuthorModelConsumerTest` dos veces en el checkout principal limpio en `Q`, una sonda
  temporal, y compilaciones y pruebas sobre extracciones `git archive` de `4f6a0a9e3` y `daf795dcd`, fuera de los
  worktrees; todo en secuencia.

**Reutilización.** Los expedientes y este documento son descendientes sólo documentales según la clasificación
canónica. Sobre ellos sólo se ejecutó STATIC; INFRA_UNIT y las pruebas no se repitieron por cambios documentales. En C,
STATIC e INFRA_UNIT se ejecutaron sobre `792162b8`, que contiene todos los cambios técnicos de C; la corrección
documental `7ad052a4` reutiliza ese resultado y tiene su propio STATIC.

**No ejecutado.** FULL, FINAL, los productores de `final.*` y la regeneración de inventarios. No hubo Gradle ni
empaquetado en paralelo.

### 1.4 Riesgos y bloqueos

| Id | Bloqueo o riesgo | Naturaleza | Detalle |
|---|---|---|---|
| K-1 | DT-2 sigue sin corregir en el producto | decisión del autor sobre una enmienda contractual (D-A1) | A §9, §12 |
| K-2 | D-CU2 bloquea la regeneración de `final.desktop` y, por tanto, cualquier `FINAL` útil | decisión del autor sobre código del núcleo (D-B1) | B §6, §7 |
| K-3 | BUNDLE-GEN-1 bloquea el bundle `knowledge` | política normativa de evidencias (D-C1) | C §4 |
| K-4 | Presupuestos de tokens y una línea de 110 673 bytes bloquean el bundle `source` (y el perfil `frontend-dxf`) | catálogo normativo de bundles (D-C4) | C §5, §6.4 |
| R-1 | El bit 2 en curvas casi cerradas y productores distintos de AutoCAD | siguen rechazados; no es regresión | A §11 |
| R-2 | Posibles pérdidas análogas de raíces en otros lugares | incertidumbre residual (D-B5) | B §5 |
| R-3 | Pines contiguos del registro de verificación tocados por B y C | integración | B §7.2, C §3.1 |
| R-4 | La aserción de frontera upstream no está en ningún perfil de verificación | deuda de verificación | C §6.5 |
| R-5 | Las 18 autoridades del registro upstream establecidas por lectura del código | revisión del autor (D-C5) | C §3.4 |
| R-6 | La versión del baseline en los manifiestos de bundle depende del fin de línea del checkout | defecto latente de la herramienta (D-C8) | C §5.5 |

### 1.5 Decisiones autorales agrupadas

**Científicas y geométricas**

| Id | Decisión |
|---|---|
| D-A1 | Aprobar o no la enmienda de `dxf-spline-reference/v1` (opción R) o elegir otra |
| D-A4 | Hacer o no la comprobación RA-1 en la interfaz gráfica de AutoCAD |
| D-B1 | Elegir la corrección de D-CU2 (B-1 recomendada, B-2 o B-3) |
| D-B5 | Estudiar o no la pérdida análoga de raíces en otros lugares |

**Autorizaciones de implementación y verificación**

| Id | Decisión |
|---|---|
| D-A2 | Autorizar la implementación y la validación de la corrección de DT-2 en 1.2.4 |
| D-B2 | Autorizar, sobre el candidato integrado, los productores de `final.*` y la regeneración del inventario |
| D-B3 | Renovar o no, sólo en hash, las cinco selecciones `PHASE` históricas desfasadas |
| D-C7 | Integrar o no los commits de C en `integration/geocedg-1.2.4` |

**Normativas (catálogos, políticas, contratos operativos)**

| Id | Decisión |
|---|---|
| D-A3 | Admitir fixtures auténticos de AutoCAD (con la condición de bytes de C §6.7) |
| D-C1 | Política de evidencias no UTF-8 para BUNDLE-GEN-1 ((b) recomendada) |
| D-C4 | Presupuestos de bundle y línea demasiado larga |
| D-C6 | Regla `eol=lf` opcional para recursos post-R1; tarea propia para los defectos latentes del registro upstream |
| D-C8 | Corregir la lectura de la versión del baseline en el generador y el verificador de bundles, que hoy depende del fin de línea del checkout |

**Legales, de licencia y de marca**

| Id | Decisión |
|---|---|
| D-C2 | Texto de BRAND-STATUS-TEXT |
| D-C3 | Avisos de modificación fechados de la EUPL 1.2 (art. 5) |
| D-C5 | Revisión de finalidades y autoridades de las 106 entradas nuevas del registro upstream |

**Documentales**

| Id | Decisión |
|---|---|
| D-A5 | Texto de la limitación corregida de 1.2.3 y de la nota de 1.2.4 |
| D-B4 | Conservar el worktree `GeoCeDG-wt-maint-a-dxf-batch` hasta la próxima regeneración |

### 1.6 Secuencia propuesta (no autorizada)

1. **Revisión del autor** de los tres expedientes y decisiones D-A1, D-B1 y D-C1/D-C4. Son independientes y pueden
   tomarse por separado.
2. **Integración de C** en `integration/geocedg-1.2.4` (D-C7), con `documentary-descendant`, STATIC e INFRA_UNIT
   sobre el resultado. C no depende de A ni de B.
3. **Corrección de D-CU2** (si se autoriza) en una rama desde la integración: código del resolvedor, prueba focal, la
   clase V-CON-1, sondeo del corpus CU y las selecciones `PHASE` afectadas.
4. **Corrección de DT-2** (si se autoriza) en otra rama: enmienda del contrato, predicado 2, pruebas V-1…V-11, fixtures
   auténticos según D-A3 y C §6.7, selecciones `pre-g9b-maint-a-dxf0*` y DXF-BATCH, STATIC. 3 y 4 no comparten ficheros
   y pueden prepararse en paralelo, pero sus ejecuciones Gradle deben ir en secuencia.
5. **Políticas de bundle** según D-C1, D-C4 y D-C8, si se autorizan: generador, verificador, catálogo y pruebas.
6. **Integración** de 3, 4 y 5; selección por impacto (CORE + FOCUSED); recálculo de pines sobre el registro integrado.
7. **Regeneración única de inventarios** (B §7.1) como última edición técnica, con D-B2.
8. **Evaluación de un FINAL único** sobre el candidato congelado, con autorización expresa.
9. **Versión 1.2.4, paquetes NC, D-PKG-VERIFY, smoke empaquetado y actualización desde 1.2.3**, aprobación del autor y
   publicación según `AGENTS.md` §8.1, cada paso con su autorización.
10. **Bundles definitivos** sobre el baseline publicado de 1.2.4.

## 2. P0

- **Identidad del baseline** (comprobada el 2026-12-02): `main` = `origin/main` = remoto = `Q`
  `0829c196019c6380e2384273cbc6807ea10628ae` (árbol `f732c2217eef196099e5e65253e091018021e368`); `v1.2.3` (objeto
  `a5a5329e56cbd92c09de664bc0ce069fc76d397f`) → `T` `503994b68553940b33b800d0281214eedbbfe8e6` (árbol
  `3408f843952cd2f40f0c071e47de916dc2429521`), igual en local y remoto.
- **Reconciliación documental.** El plan deja de presentar la promoción de `Q` como pendiente. El cierre de 1.2.3 queda
  confirmado: promoción de `Q`, release y etiqueta intactas, R1–R5 cerradas, puente editorial en `PUBLIC_RELEASE:v1.2.3`
  con `EDITORIAL BASELINE STALE` (esperado mientras el libro siga en v1.2.2). Los elementos de sólo lectura (B4/B6, D1,
  D16, D17, los seis ejecutables de `%TEMP%\g123s`) siguen conservados, D8 sigue diferido y la limpieza no se reabre. Los
  registros históricos no se reescriben.
- **Plan de 1.2.4 y alcance autorizado.** Entrada del plan del 2026-12-02 y registro de deudas §14: bloques A, B y C,
  autorizaciones, exclusiones, dependencias y puertas. Las cuatro obligaciones BUNDLE-GEN quedan como filas distintas
  del registro de deudas §5.
- **Dependencias.** La regeneración de `final.desktop` exige corregir D-CU2. Los inventarios se regeneran una sola vez
  sobre el candidato integrado. ICONS-5-TEXT y BRAND-STATUS-TEXT mueven el pin de `assets-manifest.yml`. TAG-POLICY es
  una entrada de empaquetado. A y C sólo comparten el directorio de fixtures DXF.
- **Identidad y verificación:** §1.2 y §1.3. G9B sigue `DESIGNED — NOT AUTHORIZED`.

## 3. Bloque A — DT-2

Expediente: `research/geocedg-1.2.4-a-dt2` @ `720964ee`, `docs/validation/geocedg_1_2_4_gate_a_dt2_dossier.md`.

| Entregable | Dónde | Síntesis |
|---|---|---|
| Evidencia original recuperada | A §2 | Evidencia INTEROP y de 1.2.3 localizada y sellada por hash; la afirmación «también en el lote» no tiene respaldo en ningún registro de ejecución y se deduce del código |
| Caracterización DXF | A §3, §4 | Semántica del código 70; AutoCAD 2026 recalcula los bits 1 y 2 y escribe siempre nudos anclados; corroborado sobre 1109 entidades del archivo INTEROP |
| Análisis matemático | A §5 | Proposiciones exactas: para datos anclados, la curva depende sólo de `(p, U, P, w)`; el bit 2 no altera su evaluación |
| Causa del rechazo | A §1, §6 | Predicado 2 (`DxfSplineReader.java:530-532`) decide sólo por la bandera; reproducido sobre el `common.jar` publicado |
| Alternativas | A §7 | Tres niveles; los niveles 2 y 3 no necesitan cambios |
| Diseño recomendado | A §9 | Opción R: con bit 2, admitir sólo si el vector de nudos está anclado y `P_0 == P_n` exactos; sin tolerancias nuevas |
| Impacto núcleo / capa externa | A §8 | Capa externa (adaptador DXF y su contrato); sin cambios de núcleo, almacén, identidad ni exportación |
| Validación propuesta | A §10 | V-1…V-11, por igualdad exacta |
| Decisiones | A §12 | D-A1…D-A5 |

Interacción con C: los fixtures auténticos de AutoCAD conservados son DXF AC1015 ASCII y UTF-8 válido, así que pasan la
política de C.2, pero llevan CRLF. La regla `.gitattributes:59` (`text eol=lf`) del directorio de fixtures DXF los
normalizaría al versionarlos. Deben ir en un directorio con `-text` (C §6.7).

## 4. Bloque B — D-CU2 e inventarios `FINAL`

Expediente: `research/geocedg-1.2.4-b-dcu2` @ `3dd7cbf5`, `docs/validation/geocedg_1_2_4_gate_b_dcu2_dossier.md`.

| Entregable | Dónde | Síntesis |
|---|---|---|
| Reproducción | B §1 | Determinista sobre `Q`: 8 pruebas, 1 fallo (`theCertificateIsTheSingleClosureAuthority`), campo `seam=` de las cuatro filas de `e_2` |
| Contrato científico | B §2 | V-CON-1; evidencia del hallazgo H-CU2A-4 (pérdida de la raíz de costura, gravedad media) |
| Causa | B §3–§5 | Primer cambio causal `daf795dcd` (v1.2.0 pasa, `daf795dcd` falla); muestra de rejilla en la ventana C-12 como barrera sin recuperación |
| Incertidumbre residual | B §5 | La dependencia exacta en la ventana; posibles pérdidas análogas |
| Propuesta de corrección | B §6 | B-1 recomendada (tratar muestras inválidas en componentes certificadas), B-2 o B-3; ninguna cambia oráculos, modelos ni tolerancias |
| Inventarios `FINAL` | B §7 | Sólo `final.desktop` desfasado (unas 251 identidades); procedimiento canónico de regeneración, no ejecutado |
| Decisiones | B §9 | D-B1…D-B5 |

## 5. Bloque C — mantenimiento operativo

Expediente: `maintenance/geocedg-1.2.4-c-ops` @ `7ad052a4`, `docs/validation/geocedg_1_2_4_gate_c_operational_dossier.md`.

| Entregable | Dónde | Síntesis |
|---|---|---|
| Correcciones realizadas | C §3 | C.2, C.3, C.4, C.6 (ICONS-5-TEXT), C.7 |
| Correcciones pendientes | C §4, §6 | C.1 (BUNDLE-GEN-1), BRAND-STATUS-TEXT, avisos EUPL, presupuestos, defectos latentes del registro |
| Estado de BUNDLE-GEN-1…4 | C §7 | 1 abierta (decisión normativa); 2, 3 y 4 corregidas |
| Trazabilidad upstream | C §3.3, §3.4, §8 | 1714 entradas, iguales al conjunto real de diferencias; aserción de frontera correcta |
| Metadatos de activos | C §3.1, §6.1 | Cinco iconos con su estado aprobado; BRAND-STATUS-TEXT como propuesta |
| Política de etiquetas | C §3.2 | Incorporada a `windows-packaging.md`; sin cambios de comportamiento ni de etiquetas |
| Bundles candidatos | C §5 | candidato de validación `locus-v2` generado, verificado y reproducible; `bundle_source` bloqueado sólo por los presupuestos del catálogo (una generación diagnóstica con presupuestos explícitos se genera y verifica); `bundle_knowledge` bloqueado por BUNDLE-GEN-1 |
| Identidades y verificaciones | C §2, §9 | §1.2 y §1.3 de este documento |

## 6. Evidencia

| Directorio (checkout principal, no versionado) | Contenido | Manifiesto |
|---|---|---|
| `artifacts/agent/geocedg-1.2.4-p0/` | Transcripción de la instrucción del autor (SHA-256 `ee1fd38e456f9189582f41851725da1cc92ddffcb3783f3e30acf852ce012bb4`) | — |
| `artifacts/agent/geocedg-1.2.4-a-dt2/` | Evidencia del bloque A | `SHA256SUMS.txt`, 118 entradas, SHA-256 `0f8e16671d5dcb9c4ae075a200c3ceeaa97efc78c506d88d163237a93050c8ca` |
| `artifacts/agent/geocedg-1.2.4-b-dcu2/` | Evidencia del bloque B | `SHA256SUMS.txt`, 61 entradas, SHA-256 `ab2353498d2cc2050bcd8281397d68dcf66f84f141c915e3bd69c8a9a22b6238` |
| `artifacts/agent/geocedg-1.2.4-c/` | Evidencia del bloque C | `SHA256SUMS.txt`, 71 entradas, SHA-256 `3d86e50616d18dc7426eb9ed22cf5d74d0c8a837cb71397f19de794bb82b4361` |
| `artifacts/agent/geocedg-1.2.4-coordination/` | Salidas de `documentary-descendant`, consolas de las verificaciones de P0, A, B y C y copias de sus directorios de ejecución (`verification-runs/`) | `SHA256SUMS.txt`, que se cierra después de verificar este commit |

Los registros de cada ejecución de `verify.ps1` están en el `artifacts/agent/` del worktree donde se ejecutó (§1.3), con
copia en la evidencia de coordinación.
Los bundles antiguos (`dc49185a`) y sus órdenes de retención no se han tocado y no se han usado como autoridad.

## 7. Lo que esta sesión no ha hecho

- No ha modificado el importador DXF, el núcleo, la persistencia, la identidad ni la semántica geométrica.
- No ha cambiado oráculos, tolerancias, modelos, catálogos, criterios de aceptación ni diagnósticos, ni ha excluido
  pruebas de `FINAL`.
- No ha ejecutado FULL ni FINAL, ni ha iniciado G9B ni el endurecimiento general de DXF-BATCH.
- No ha cambiado la versión de producto, no ha construido paquetes, no ha publicado en `main`, no ha creado etiquetas ni
  releases y no ha modificado `geocedg_book`.
- No ha tocado `T`, la etiqueta `v1.2.3`, los paquetes publicados ni sus evidencias, ni los elementos de sólo lectura de
  la limpieza de 1.2.3.
- No ha presentado ningún bundle como definitivo.
