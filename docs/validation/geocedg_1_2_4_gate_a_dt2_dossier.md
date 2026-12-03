# GeoCeDG 1.2.4 — Puerta A: expediente de investigación de DT-2

| Campo | Valor |
|---|---|
| Operación | Bloque A del ciclo de mantenimiento GeoCeDG 1.2.4 (instrucción del autor del 2026-12-02, «GeoCeDG 1.2.4 — DT-2, recuperación de la verificación y mantenimiento operativo»; [entrada del plan](../roadmap/geocedg_roadmap.md#2026-12-02--apertura-del-ciclo-de-mantenimiento-geocedg-124-p0)) |
| Estado | Documento de evidencia e investigación. `selfApproved=false`. No modifica el importador, ningún contrato ni ningún test. No aprueba nada: la decisión sobre el diseño es del autor |
| Disposición final (2026-12-03) | Opción R implementada e integrada (D-A1…D-A5); aprobada por el autor con el candidato técnico `T2` `b1cdd454` ([registro de la aprobación autoral](geocedg_1_2_4_author_approval_record.md)); RA-1 realizada por el autor, satisfactoria. Este expediente conserva su texto de investigación |
| Rama | `research/geocedg-1.2.4-a-dt2`, desde P0 `d1b87546558d18e175fe1f2ba7237d78e591195e` (base `Q` `0829c196019c6380e2384273cbc6807ea10628ae`) |
| Producto observado | GeoCeDG 1.2.3 publicado: activo `GeoCeDG-1.2.3-windows-x64-nc.zip`, SHA-256 `8b5e3de174be03da9357d87a982305a620d899ef880b39f692f417ec28ec8fcb` (igual al del [registro de release](../releases/v1.2.3.release.json)), `source_revision` `503994b68553940b33b800d0281214eedbbfe8e6` (`T`) |
| Evidencia | Directorio no versionado `artifacts/agent/geocedg-1.2.4-a-dt2/` del checkout principal, con `SHA256SUMS.txt` (§13) |
| Recomendación | **VIABLE COMO CORRECCIÓN FOCAL** en el adaptador de importación DXF, con la enmienda contractual del §9, pendiente de la aprobación del autor |

## 1. Resumen

DT-2 consiste en que una referencia SPLINE cerrada, exportada por GeoCeDG y guardada de nuevo por AutoCAD, vuelve con
el bit 2 («periódica») del código 70 y el importador aprobado la rechaza con `PERIODIC_UNSUPPORTED`. La investigación
establece lo siguiente.

1. **Causa.** El predicado de admisión 2 del contrato `dxf-spline-reference/v1` (§4.4) decide sólo con la bandera: «flag 2
   (periodic) is clear». Está implementado en `DxfSplineReader.java:530-532`. El rechazo ocurre antes de examinar los nudos,
   los pesos o el cierre.
2. **Qué significa el bit 2 en los ficheros de AutoCAD 2026.** En 20 casos observados, AutoCAD recalcula los bits 1 y 2 a
   partir de los datos e ignora los que lee. Pone el bit 2 exactamente cuando la curva está cerrada y la costura es
   tangente-continua en sentido paramétrico (C¹). En todos los casos escribe un vector de nudos **anclado** (clamped),
   incluso cuando su propio objeto en memoria es periódico. El bit 2 de AutoCAD es, por tanto, una anotación de
   regularidad de la costura de una curva anclada y cerrada. No indica una representación periódica (§4).
3. **Conservación geométrica.** En todos los casos con entrada anclada, AutoCAD conserva bit a bit los nudos, los puntos de
   control y los pesos. Para datos anclados, la curva depende sólo de `(p, U, P, w)`: ningún bit del código 70 altera su
   evaluación. Admitir esos datos no cambia la curva (§5, proposiciones 1–3).
4. **El alcance es mayor que «`70 = 15`».** Sobre el producto publicado se reproduce el rechazo de C1 y C2 (`70 = 15`),
   pero también de splines polinómicas cerradas con costura C¹ (`70 = 11`) y de splines cerradas creadas por el propio
   AutoCAD (`70 = 1067` y `70 = 3115`, con bits altos no documentados) (§6).
5. **Distinción periódica / cerrada.** Una representación verdaderamente periódica tiene un vector de nudos no anclado.
   El contrato ya la excluye por el predicado 8, y debe seguir rechazándose. Una curva anclada y exactamente cerrada que
   declara periodicidad describe la misma curva que sin la bandera.
6. **Propuesta.** Sustituir el predicado 2 por uno sobre los datos: si el bit 2 está activo, la entidad sólo es admisible
   cuando su vector de nudos está anclado y la curva es exactamente cerrada, `P_0 == P_n`. En otro caso sigue el rechazo
   `PERIODIC_UNSUPPORTED`. Sin tolerancias nuevas, sin causas ni diagnósticos nuevos y sin cambios del almacén, del núcleo,
   de la familia nativa ni de la exportación (§9). Los niveles 2 y 3 no necesitan cambios (§7).

## 2. Evidencia recuperada

| Fuente | Estado comprobado |
|---|---|
| Archivo A-N2-R1 (`artifacts/agent/global-worktree-cleanup-2026-11-29/units/GeoCeDG-wt-maint-a-n2/artifacts/agent/pre-g9b-maint-a-n2-r1-characterization/`) | `SHA256SUMS.txt` = `bcc7e3edb33676a44554aa24026338250b3278a3e439bae3cda6b65a0ff17ef3`; 412 entradas verificadas (412 coincidencias, 0 discrepancias, 0 ausentes) + el propio manifiesto = 413 ficheros; `conformance/fixtures.sha256.txt` 21/21 |
| Registros de A-N2-R1 | [informe r1](pre_g9b_maint_a_n2_r1_report.md) §F (l. 117-130), §K (N-R1-2, l. 215), anexo R2 §R2.2 (l. 294-297); [plan de implementación](../architecture/pre_g9b_maint_interop_implementation_plan_candidate.md) l. 191 (enmienda «sobre los datos, nunca sobre la bandera sola») |
| Contrato de importación | [`dxf-spline-reference.md`](../../geocedg/specs/import/dxf-spline-reference.md): fila del código 70 (l. 133), predicados §4.4 (l. 151-169), cierre (l. 176-180) |
| Contratos relacionados | [`reference-store.md`](../../geocedg/specs/import/reference-store.md): no se guarda el código 70 completo; la relectura revalida los predicados 4-12, no el 2. [`dxf-reference-export.md`](../../geocedg/specs/export/dxf-reference-export.md) l. 87: la exportación nunca escribe el bit 2; l. 492-493 y 523-527: la normalización `70 = 15` de AutoCAD se acepta en la conformidad de exportación; l. 655: el riesgo X-8 remite a DT-2. [`bspline-2d.md`](../../geocedg/specs/curves/bspline-2d.md) l. 28-39: familia nativa polinómica, anclada, sin curvas periódicas. [`dxf-spline-approximation.md`](../../geocedg/specs/import/dxf-spline-approximation.md) l. 98-114 y 164-169 |
| ADR | 0043 (decisión 4: curvas ancladas abiertas y exactamente cerradas C⁰), 0044 (el cierre se recalcula), 0045, 0046: ninguno decide sobre la admisión periódica |
| Código | `DxfSplineReader.java`: predicado 2 en l. 530-532, antes del resto de comprobaciones (orden en l. 523-586); el bit 1 sólo genera el diagnóstico de cierre (l. 640); los bits 8, 16 y superiores no se leen. Escritura de la exportación en `DxfReferenceSplineWriter.flags()` l. 84-87 |
| Pruebas | `PreG9BMaintADxf0ReaderTest.java:89`: cúbica abierta anclada con `70 = 10` → `PERIODIC_UNSUPPORTED`; es la única prueba del bit 2. Ninguna prueba ni fixture usa `70` = 11, 13 o 15 en la lectura |

Las referencias de código y contrato proceden de la lectura estática a `Q` (informe A2) y de la lectura propia de los
pasajes citados. Los informes de los análisis delegados A1 (extracción de evidencia) y A2 (ruta de código) se conservan
completos en el directorio de evidencia. Son evidencia, no autoridad.

## 3. Conceptos que deben mantenerse separados

| Concepto | Dónde se decide | Referencia DXF de Autodesk | Contrato GeoCeDG `v1` |
|---|---|---|---|
| Bit 1 «Closed» | código 70 | sin definición matemática | se contrasta con los datos; nunca decide la admisión |
| Bit 2 «Periodic» | código 70 | sin definición matemática; no relaciona el número de nudos con los puntos de control | decide la admisión (predicado 2) |
| Bit 4 «Rational» | código 70 | — | regla de pesos (§4.6), se registra |
| Bits 8 «Planar» y 16 «Linear» | código 70 | — | informativos |
| Bits 32, 1024, 2048 | código 70 | **no documentados** | no se leen |
| Cierre geométrico | datos: `C(a) = C(b)` | — | exacto: `P_0 == P_n` en binary64 (con nudos anclados equivale a `C(a) = C(b)`, §5) |
| Periodicidad de la representación | datos: vector de nudos no anclado con control «envuelto» | — | excluida por el predicado 8 (`NOT_CLAMPED_UNSUPPORTED`) |
| Regularidad de la costura | datos: `C^{(k)}(a)` frente a `C^{(k)}(b)` | — | no interviene |
| Racionalidad | datos: pesos no todos iguales | bit 4 | naturaleza registrada |
| Planaridad | datos: `z` constante | bit 8, 210/220/230 | predicado 13 |
| Dominio | `[u_p, u_{n+1}]` | — | registrado; anclado obligatorio |
| Nudos y multiplicidades | código 40 | sin regla de recuento | predicados 6-9 |
| Orientación | orden de los puntos de control | — | se conserva |
| Condiciones de extremo | anclaje (multiplicidad `p + 1`) | — | obligatorio |

La página oficial de la referencia DXF de AutoCAD para SPLINE es idéntica en las ediciones 2016, 2020, 2024, 2025 y 2026
(GUID-E1F884F8-AA90-4864-A215-3182D47A9C74). Lista los bits 1 a 16 con su nombre y no define ninguno. La variable
SPLPERIODIC de AutoCAD 2026 (valor inicial 1, guardada en el registro) se describe como la que «genera splines cerradas
periódicas… para la continuidad más suave (C2)» y controla cómo se generan las splines cerradas nuevas y existentes. Su
valor en la estación se leyó (1) y no se modificó.

## 4. Comportamiento observado de AutoCAD 2026

AutoCAD 2026 Core Console (W.164.0.0). Cada caso es una copia en el directorio de evidencia: se abre, se vuelca el estado en
memoria con AutoLISP (`entget`, `vlax-curve-*`), se ejecuta `AUDIT` sin corregir, se exporta con `DXFOUT` R2000 a 16
decimales y se descarta el dibujo. No se cambió ninguna variable de sistema ni la configuración del autor. Los ficheros
de entrada X* se generan con el contenedor AC1015 del fixture C1 archivado; sólo cambia la entidad SPLINE.

| Caso | Datos de entrada | 70 entrada → AutoCAD | `P_0 == P_n` exacto | `C'(a)` frente a `C'(b)` (exacto) | `C''` | `isPeriodic` | Datos de AutoCAD |
|---|---|---|---|---|---|---|---|
| C1 (A-N2-R1) | círculo racional cuadrático de 9 puntos | 13 → **15** | sí | iguales | distintas | nil | idénticos bit a bit |
| C2 (A-N2-R1) | igual que C1 | 12 → **15** | sí | iguales | distintas | nil | idénticos |
| C3 (A-N2-R1) | cuarto de círculo abierto | 13 → 12 | no | — | — | nil | idénticos |
| A, B2 (A-N2-R1) | cúbica abierta; cuarto de círculo | 8 → 8; 12 → 12 | no | — | — | nil | idénticos |
| X1 | cúbica polinómica cerrada con esquina | 9 → 9 | sí | distintas | distintas | nil | idénticos |
| X2 | igual que X1 | 8 → 9 | sí | distintas | — | nil | idénticos |
| X5 | igual que X1 | **11 → 9** | sí | distintas | — | nil | idénticos |
| X3 | cúbica polinómica cerrada, costura C¹ | 9 → **11** | sí | iguales | distintas | nil | idénticos |
| X4 | cuadrática racional cerrada con esquina | 13 → 13 | sí | distintas | distintas | nil | idénticos |
| X9 | círculo de 9 puntos con `w_8 = 2` (G¹, no C¹) | 13 → 13 | sí | paralelas, módulo ×½ | distintas | nil | idénticos |
| X13 | grado 1, cuadrado cerrado | 9 → 9 | sí | distintas | — | nil | idénticos |
| X14 | círculo de 9 puntos | 15 → 15 | sí | iguales | distintas | nil | idénticos |
| X6 | cúbica abierta (la de la prueba `:89`) | **10 → 8** | no | — | — | nil | idénticos |
| X10 | X1 con hueco de `10⁻¹²` | 8 → **9** | **no** | distintas | — | nil | idénticos (el hueco se conserva) |
| X11 | X1 con hueco de `10⁻⁶` | 8 → 8 | no | — | — | nil | idénticos |
| X15, X16, X17 | cúbica uniforme no anclada con control envuelto (representación periódica) | 11, 9, 8 → **11** | — (no anclada) | — | — | nil | **cambiados**: nudos `3,3,3,3,4,5,6,7,7,7,7`, puntos nuevos, `P_0 = P_6 = (10/3, 1/2)` redondeado |
| G3 | creada por `SPLINE` con *Close* (ajuste) | — → **1067** | sí | iguales salvo `8·10⁻¹⁵` | distintas | nil | anclada `0⁴,4,7,11,14⁴` |
| G5 | creada por `SPLINEDIT` *Close* | — → **3115** | sí | iguales salvo `7·10⁻¹⁶` | iguales salvo `7·10⁻¹⁵` | **T** | escrita anclada `0⁴,4,7,11,14⁴` |

Las columnas de derivadas se calculan con aritmética racional exacta sobre los valores binary64 del fichero que escribió
AutoCAD (`math/exact_seam.py`). `isPeriodic` es `vlax-curve-isPeriodic`. Las salidas `DXFOUT` coinciden con el estado en
memoria en todos los casos.

**Regla empírica** (20 casos, una versión de AutoCAD, una estación):

- AutoCAD calcula los bits 1 y 2 a partir de los datos e ignora los que lee (C2, C3, X2, X5, X6, X16, X17).
- Bit 1: los extremos coinciden dentro de una tolerancia propia. Un hueco de `10⁻¹²` cuenta como cerrado y uno de `10⁻⁶`
  como abierto. No se conoce el valor exacto de esa tolerancia.
- Bit 2: la curva está cerrada **y** las primeras derivadas en los extremos coinciden, también con tolerancia (G3). Una
  costura sólo G¹ (X9) o con esquina (X1, X4, X13) no lo recibe. No se exige C² (C1, X3, G3).
- Los datos anclados se conservan bit a bit. Una representación no anclada se convierte al leerla en otra anclada
  equivalente sobre el mismo dominio, mediante inserción de nudos en coma flotante (X15-X17).
- Una spline periódica en memoria (G5, `isPeriodic` T) se escribe anclada, con el bit 2 y el bit alto 2048.

**Contraste independiente con el archivo INTEROP.** Los volcados AutoLISP archivados de la conformidad de exportación
EXP (`interop-evidence-archive/GeoCeDG-wt-maint-a-dxf0-exp/…/pre-g9b-maint-a-dxf0-exp-conformance/`, ACADVER 25.1;
1 053 volcados, 1 109 entidades) se generaron antes de esta investigación y sin relación con DT-2. Su código 70 en
memoria es coherente con la regla:

| Entrada | 70 entrada → memoria | Entidades | Cierre exacto | Costura (exacta, `math/interop_seam.py`) |
|---|---|---|---|---|
| círculo racional completo (`rx2-rational-full-circle`) | 13 → **15** | 1 | sí | `C'(a) = C'(b)` |
| polinómicas cerradas de grado 2 a 7 (`rx2-degree-2…7`) | 9 → 9 | 6 | sí | esquina: derivadas no paralelas en los 6 casos |
| polinómicas cerradas de grado 1 | 9 → 25 (se añade el bit 16) | 7 | sí | esquina en `rx2-degree-1`; los otros 6 no se calcularon |
| abiertas casi cerradas | 8 → 9 (se añade el bit 1) | 59 | no: huecos de `~10⁻¹¹` a `~2.3·10⁻¹⁰` | — |
| resto, abiertas | sin cambio (8, 12) | 1 036 | no | — |

El único bit 2 del archivo es el del círculo exportado por el producto, con costura C¹ exacta. Las 59 curvas abiertas
marcadas como cerradas confirman que el bit 1 de AutoCAD se pone por proximidad: un bit 1 escrito por AutoCAD no
implica `P_0 == P_n`. Por eso la propuesta exige el cierre exacto también cuando el bit 2 está activo (RA-3). En todo el corpus `artifacts/agent` anterior a este ciclo (2 632 ficheros `.dxf`,
3 864 entidades SPLINE) sólo hay dos SPLINE con el bit 2: las salidas `DXFOUT` de C1 y C2 del piloto A-N2-R1 (informe A1,
§4.2 y §4.4).

## 5. Caracterización matemática

Notación: grado `p`, puntos `P_0…P_n`, pesos `w_i > 0`, nudos `U = (u_0…u_{n+p+1})` no decrecientes y dominio
`[a, b] = [u_p, u_{n+1}]`. Curva `C(t) = Σ N_{i,p}(t) w_i P_i / Σ N_{i,p}(t) w_i`. Los valores son los binary64 del
fichero, tomados como racionales exactos.

**Definiciones.**
1. *Anclado*: `u_0 = … = u_p = a` y `u_{n+1} = … = u_{n+p+1} = b` (predicado 8).
2. *Exactamente cerrado*: `P_0 = P_n` (contrato, l. 176-180).
3. *Representación periódica*: vector no anclado tal que la curva sobre `[u_p, u_{n+1}]` se repite al envolver los `p`
   primeros puntos de control. Es la forma que el predicado 8 ya excluye.
4. *Costura C^k*: `C^{(j)}(a) = C^{(j)}(b)` para `j ≤ k`. *Costura G¹*: primeras derivadas paralelas con el mismo sentido.

**Proposición 1 (interpolación de extremos).** Si `U` es anclado y los pesos son positivos, entonces `C(a) = P_0` y
`C(b) = P_n`. Por tanto el cierre geométrico `C(a) = C(b)` equivale al cierre exacto de los datos.
*Prueba.* Con multiplicidad `p + 1` en `a`, `N_{0,p}(a) = 1` y `N_{i,p}(a) = 0` para `i > 0` (partición de la unidad y
soporte local). El denominador vale `w_0 > 0`, luego `C(a) = P_0`. En `b` el argumento es simétrico, con el dominio
cerrado por la derecha. ∎

**Proposición 2 (derivadas en los extremos).** Sean `Q_i = (w_i P_i, w_i)` y las recurrencias
`Q^{(k)}_i = (p−k+1)/(u_{i+p+1} − u_{i+k}) · (Q^{(k−1)}_{i+1} − Q^{(k−1)}_i)` (Piegl y Tiller, *The NURBS Book*, cap. 3
y 4). Con nudos anclados, `A^{(k)}(a) = Q^{(k)}_0` y `A^{(k)}(b) = Q^{(k)}_{n−k}` para la curva homogénea `A`. Las
derivadas cartesianas salen de la regla del cociente. En particular
`C'(a) = p/(u_{p+1} − a) · (w_1/w_0) · (P_1 − P_0)` y `C'(b) = p/(b − u_n) · (w_{n−1}/w_n) · (P_n − P_{n−1})`. La costura
es C¹ si y sólo si ambas coinciden. Es la fórmula del script exacto, aplicada sin muestreo.

**Proposición 3 (irrelevancia de las banderas para la curva).** Para datos anclados que cumplen los predicados 3-13, la
función `C` sobre `[a, b]` queda determinada por `(p, U, P, w)`, con `w` ya reconstruido por la regla de §4.6. El
contrato cuenta el código 70 entre los que determinan la geometría (l. 146-147) sólo por esa regla de pesos, en la que
interviene el bit 4 (fila del código 70, l. 133). El bit 1 sólo produce un diagnóstico, y los bits 2, 8, 16 y
superiores no entran en la evaluación (en el lector, sólo el bit 2 actúa, y únicamente en la admisión). En consecuencia:
- (a) una entidad anclada con el bit 2 describe exactamente la misma curva que con el bit 2 borrado;
- (b) si AutoCAD conserva `(p, U, P, w)` bit a bit, la curva antes y después de guardarla es la misma función, no sólo
  la misma imagen.

En la reproducción (§6), los registros de X1, X2 y X5-reguardado tienen el mismo `dataDigest` que sus originales
(`…6ddd103c`) con banderas 9, 8 y 11 de entrada. ∎

**Proposición 4 (el círculo C1).** Con el peso exacto `√2/2`, cada tramo cumple `x² + y² ≡ 1` (comprobación simbólica).
El peso guardado, `0x1.6a09e667f3bcdp-1`, supera a `√2/2` en `4,83·10⁻¹⁷`. Con él, en cada tramo,
`x² + y² − 1 = c · u²(u − 1)² / D(u)² ≥ 0`, cuyo único punto crítico interior es `u = 1/2`. La curva representada se
separa del círculo unidad, hacia fuera, como máximo `1,17·10⁻¹⁷` en radio. La costura es exactamente C¹,
`C'(0) = C'(1) = (0, 8·w̃)`, y no es C²: `C''(0) = (−32, 13,25…)` frente a `C''(1) = (−32, −13,25…)`. Geométricamente
la costura es tan regular como el círculo. La pérdida de C² es de la parametrización racional, no de la imagen. ∎

**Proposición 5 (imposibilidad del nivel 2 para referencias circulares).** Ningún arco no degenerado de circunferencia
admite una parametrización polinómica, ni siquiera a trozos.
*Prueba.* Si `x, y ∈ ℝ[t]` cumplen `x² + y² = 1` en un intervalo, el polinomio `x² + y² − 1` es idénticamente nulo. Si
`m = max(gr x, gr y) ≥ 1`, el coeficiente de `t^{2m}` en `x² + y²` es una suma de cuadrados positiva, contradicción. En
cada tramo, `x` e `y` son constantes. ∎ La familia nativa es polinómica (`bspline-2d.md` l. 28-29), así que C1 sólo
puede llegar a ella por aproximación (nivel 3). Esto ya está previsto (`dxf-spline-approximation.md` l. 112-114).

**Proposición 6 (representación periódica frente a anclada).** Una representación periódica no anclada tiene, en
aritmética exacta, una representación anclada equivalente sobre el mismo dominio, obtenida insertando nudos en `a` y
`b` hasta multiplicidad `p`. En binary64 esa conversión redondea los nuevos puntos de control. AutoCAD la hace al leer
(X15: `P_0 = (10/3, 1/2)` no es representable). Admitirla en el nivel 1 obligaría a GeoCeDG a cambiar los datos de la
referencia, en contra de la fidelidad del contrato. Debe seguir rechazándose. ∎

**Equivalencia antes y después de AutoCAD.** En los cinco casos del piloto y en todos los experimentos con entrada
anclada, los nudos, los puntos de control y los pesos son idénticos bit a bit (informe A1 §3.2; `acad/summarize.py`).
Por la proposición 3(b), la curva es la misma función. Sólo cambian el código 70, la adición de 42/43 con los valores
propios de AutoCAD, la posición de los 41 y metadatos de la entidad (330, 62 en lugar de 420, 999 eliminado). Con
entrada no anclada, la igualdad sólo es aproximada (proposición 6).

## 6. Reproducción sobre GeoCeDG 1.2.3

Se ejecuta `DxfSplineReader.read` del `common.jar` del activo publicado (§0), con la transformación identidad y los
límites por defecto. La sonda externa está en `repro/src/Dt2Repro.java`, se compila con el JDK 25 de Gradle, no lanza
ninguna ejecución de Gradle y no modifica el repositorio. Salida completa en `repro/repro-1.2.3.txt`.

| Fichero | Resultado en 1.2.3 |
|---|---|
| C1 y C2 exportados por GeoCeDG (`70 = 13`, `12`) | admitidos; mismo `dataDigest` `5285b774…576945ac` |
| **C1 y C2 guardados por AutoCAD (`70 = 15`)** | **rechazados, `PERIODIC_UNSUPPORTED`** |
| **X3 guardado por AutoCAD (`70 = 11`, polinómica)** | **rechazado, `PERIODIC_UNSUPPORTED`** |
| **X15-X17 guardados por AutoCAD (anclados por AutoCAD, `70 = 11`)** | **rechazados, `PERIODIC_UNSUPPORTED`** |
| **G3 y G5 creados por AutoCAD (`70 = 1067`, `3115`)** | **rechazados, `PERIODIC_UNSUPPORTED`** |
| X14 (`70 = 15`, escrito sintéticamente) | rechazado, `PERIODIC_UNSUPPORTED` |
| X5 y X6 tal como se escribieron (`70 = 11`, `10`) | rechazados, `PERIODIC_UNSUPPORTED` |
| X15 tal como se escribió (no anclado, `70 = 11`) | rechazado, `PERIODIC_UNSUPPORTED` |
| X16 y X17 tal como se escribieron (no anclados, sin bit 2) | rechazados, `NOT_CLAMPED_UNSUPPORTED` |
| Cerradas con esquina guardadas por AutoCAD (X1, X2, X4, X5, X13, X9) | admitidas; diagnóstico `TOLERANCES_IGNORED` por los 42/43 añadidos |
| X10 guardado por AutoCAD (bit 1 con hueco de `10⁻¹²`) | admitido como abierta; `CLOSED_FLAG_CONTRADICTED` |

La limitación conocida de 1.2.3, «determinadas entidades SPLINE cerradas guardadas de nuevo por AutoCAD, que presentan la
combinación de indicadores `70 = 15`» ([registro de autorización de publicación](geocedg_1_2_3_publication_authorization_record.md)
l. 154), es correcta pero incompleta: también afecta a `70 = 11` y a splines cerradas creadas por AutoCAD con bits altos.
Este expediente no reescribe ese registro histórico. La nota de una futura 1.2.4 tendría que describir el alcance real.

La afirmación de que el rechazo ocurre «también en el lote»
([registro de consolidación R4](geocedg_1_2_3_r4_consolidation_record.md) l. 131-132;
[registro de deuda](../roadmap/geocedg_debt_register.md) l. 63) no tiene respaldo en ningún registro de ejecución: en
`artifacts/agent`, el literal `PERIODIC_UNSUPPORTED` sólo aparece en cuatro documentos Markdown, nunca en una consola,
un XML JUnit o un resultado JSON (informe A1, §4.2). La lectura del código la sostiene: la importación por lotes recorre
las referencias admitidas por el mismo lector y una entidad rechazada no llega a ella; un fichero sin ninguna referencia
admitida termina con `NO_ADMITTED_REFERENCES` (informe A2). Es una deducción del código, no una observación. La
validación V-9 del §10 la convierte en una prueba.

## 7. Alternativas en tres niveles

| Nivel | Alcance | Resultado |
|---|---|---|
| 1. Referencia fiel | admitir los datos anclados y exactamente cerrados que declaran el bit 2, sin cambiar un solo valor | **viable**; opciones abajo |
| 2. Conversión nativa exacta | la referencia admitida pasa por `BSplineExactConversion` | sin cambios: las referencias polinómicas de pesos iguales (X3, G3, G5) ya son convertibles si cumplen los límites 7/128; las racionales (C1) no lo son por la proposición 5 |
| 3. Aproximación A-DXF1 | la referencia admitida pasa por el ajuste de `dxf-spline-approximation.md` | sin cambios: el ajuste copia `Q_0 = P_0` y `Q_m = P_n` y no tiene condición sobre banderas; una entrada cerrada da una aproximación cerrada C⁰ (l. 164-169) |

Opciones del nivel 1:

| Opción | Regla | Valoración |
|---|---|---|
| **R (recomendada)** | bit 2 activo ⇒ admisible sólo si el vector está anclado y `P_0 == P_n`; en otro caso `PERIODIC_UNSUPPORTED` | admite exactamente la clase que escribe AutoCAD para curvas exactamente cerradas; conserva todos los demás rechazos y sus causas; sin tolerancias, causas, diagnósticos ni campos nuevos; la prueba `:89` sigue siendo válida |
| S | bit 2 informativo siempre que el vector esté anclado (también en curvas abiertas) | simétrica con el tratamiento del bit 1, pero admitiría datos que contradicen la bandera sin ninguna traza persistente: añadir un diagnóstico nuevo rompería la lectura del almacén en 1.2.3 (código desconocido → `MALFORMED_STORE`); cambia la prueba `:89`. No recomendada |
| T | exigir además costura C¹ | sólo es practicable con tolerancia: G3 difiere en `8·10⁻¹⁵`. Introduce una tolerancia nueva sin efecto sobre la curva. No recomendada |
| U | convertir representaciones no ancladas | cambia los datos (proposición 6); ampliación de alcance hacia la «NURBS nativa» y el endurecimiento general excluidos del ciclo. No recomendada |

## 8. Decisión de capa

La regla pertenece al **adaptador externo de importación DXF**: el contrato `dxf-spline-reference/v1` §4.3-§4.4 (capa
declarada «Import adapter outside the geometric kernel») y su única implementación,
`DxfSplineReader.Entity.admissionCause()`.

- El mecanismo de referencias no guarda el bit 2 ni revalida el predicado 2: es agnóstico.
- El núcleo y la biblioteca matemática desconocen las banderas DXF y deciden el cierre por igualdad exacta.
- La exportación nunca escribe el bit 2.
- La familia nativa y las ADR 0043-0046 no cambian.

No hace falta tocar el núcleo, la identidad, la persistencia ni la semántica geométrica.

## 9. Propuesta de diseño (no aplicada)

**Enmienda del contrato `dxf-spline-reference/v1`**, que requiere aprobación del autor por ser un contrato aprobado:

1. Fila del código 70 (l. 133): «2 is contrasted with the data and decides admission only through predicate 2; 4 takes
   part in the weight rule of §4.6 and is recorded; 1 is contrasted with the data; 8, 16 and any higher bit are
   informative».
2. Predicado 2 (l. 158): «when flag 2 (periodic) is set, the entity is a clamped, exactly closed curve: `1 ≤ p ≤ P_MAX_IMPORT`,
   the knot and control-point counts are consistent (predicates 5–6), `u_0 = … = u_p` and `u_{n+1} = … = u_{n+p+1}` by
   exact binary64 equality, and `P_0 == P_n` coordinate by coordinate | `PERIODIC_UNSUPPORTED`». El predicado conserva su
   posición. Si el bit 2 está activo y la entidad no es demostrablemente anclada y exactamente cerrada, la causa sigue
   siendo `PERIODIC_UNSUPPORTED`, como hoy.
3. Párrafo nuevo tras el del cierre: «Flag 2 never changes the curve. A clamped, exactly closed entity with flag 2 has the
   same record as without it; a periodic (unclamped) representation remains outside `v1`. The rule is decided on the data
   alone and uses no tolerance.»

**Implementación prevista** (no autorizada):

- Cambio local de `DxfSplineReader.java:530-532`. La comprobación auxiliar de anclaje y cierre trabaja sobre los valores
  fuente ya analizados y no añade causas al enumerado `DxfCause`.
- Sin cambio de `DxfSplineReference`, del almacén, de los diagnósticos, de la exportación ni del núcleo.
- Documentación: guías de usuario (`docs/user/geocedg_user_guide_en.md:2382`, `…_es.md:2502`) y nota de la release.

**Compatibilidad.** Un documento creado por la versión corregida con una referencia procedente de un fichero con bit 2
guarda un registro sin campos ni códigos nuevos. Se abre en 1.2.3, cuyo códec no revalida el predicado 2. Esto es una
deducción de la lectura estática y debe comprobarse con una prueba (§10, V-8).

## 10. Propuesta de validación

Pruebas que distinguen una curva verdaderamente periódica de una cerrada que declara periodicidad. Todas deciden por
igualdad exacta, sin muestreo como prueba.

| Id | Entrada | Esperado |
|---|---|---|
| V-1 | C1 y C2 guardados por AutoCAD (`70 = 15`, ficheros auténticos) | admitidos; `dataDigest` = el de la exportación original (`5285b774…`); diagnósticos = los del original más `TOLERANCES_IGNORED` |
| V-2 | X3 (`70 = 11`), G3 (`1067`), G5 (`3115`, periódica en AutoCAD, escrita anclada) | admitidos; naturaleza `POLYNOMIAL`; cierre exacto |
| V-3 | X15 tal como se escribió (no anclado, bit 2) | `PERIODIC_UNSUPPORTED` |
| V-4 | X16 y X17 (no anclados, sin bit 2) | `NOT_CLAMPED_UNSUPPORTED` (sin cambios) |
| V-5 | cúbica abierta anclada con bit 2 (prueba existente `:89`) y X10 con bit 2 y hueco de `10⁻¹²` | `PERIODIC_UNSUPPORTED` (sin tolerancia) |
| V-6 | matriz de banderas sobre los mismos datos anclados y cerrados: `70 ∈ {8, 9, 10, 11}` (y `{12, …, 15}` racional) | misma admisión y mismo registro salvo `CLOSED_FLAG_CONTRADICTED`; el bit 2 no altera nada |
| V-7 | X5 (`70 = 11`, cerrada con esquina) | admitida: la curva la definen los datos y la bandera no se usa |
| V-8 | guardar y reabrir un documento con referencias V-1/V-2; leer ese almacén con el códec de 1.2.3 | relectura idéntica; sin `MALFORMED_STORE` |
| V-9 | DXF-BATCH con un fichero V-1 | la referencia entra en el lote; ya no se rechaza el fichero por `NO_ADMITTED_REFERENCES` |
| V-10 | conversión y aproximación de V-1/V-2 | igual que para la misma curva sin bit 2 (C1 no convertible; X3, G3 y G5 según los límites) |
| V-11 | regresión del lector | todos los casos sin bit 2 del corpus devuelven lo mismo que en 1.2.3 (salida `repro-1.2.3.txt` como oráculo) |

Fixtures: dos o tres ficheros auténticos de AutoCAD (C1 reguardado, X3 reguardado y G5), con su procedencia (versión,
guion, hash) y protegidos byte a byte según la política de texto de los `.dxf` que proponga BUNDLE-GEN-2 (bloque C). El
resto, como entidades sintéticas en la propia prueba. Verificación prevista: `CORE + FOCUSED` con las selecciones
`PHASE` de la familia `pre-g9b-maint-a-dxf0*` y DXF-BATCH, cuyas rutas de impacto se fijarán sobre el registro al
implementar, más `STATIC`. Las nuevas pruebas se incorporan a los inventarios en la regeneración única del candidato
integrado (bloque B).

## 11. Riesgos e incertidumbre residual

| Id | Riesgo | Tratamiento |
|---|---|---|
| RA-1 | La consola de AutoCAD sólo ofrece el `SPLINE` clásico. No se observó una spline cerrada creada en la interfaz gráfica con SPLPERIODIC = 1 | G5 (periódica en memoria) también se escribe anclada; una prueba del autor en la interfaz gráfica (crear, cerrar, guardar DXF e importar) cerraría el punto |
| RA-2 | Otros productores (ezdxf, BricsCAD, Rhino…) pueden escribir representaciones no ancladas | siguen rechazadas, como hoy; no es regresión |
| RA-3 | Curvas casi cerradas que AutoCAD marca con los bits 1 y 2. En el archivo INTEROP, 59 curvas abiertas con huecos de hasta `~2.3·10⁻¹⁰` recibieron el bit 1 (§4) | siguen rechazadas (`PERIODIC_UNSUPPORTED`) si llevan el bit 2; el cierre no se infiere por proximidad |
| RA-7 | El efecto sobre la importación por lotes se deduce del código y no se ha observado en un registro (§6) | V-9 lo comprueba |
| RA-4 | Sólo AutoCAD 2026 está instalado | la regla se documenta como observada en 2026 |
| RA-5 | Bits altos no documentados (32, 1024, 2048) | el contrato los declara informativos |
| RA-6 | Compatibilidad del almacén con 1.2.3 | deducida; se prueba en V-8 |

## 12. Recomendación y decisiones del autor

**Recomendación de la puerta A: VIABLE COMO CORRECCIÓN FOCAL.** La causa está demostrada. La conservación geométrica se
sostiene con proposiciones exactas y con la identidad bit a bit de los datos. La propuesta (opción R) toca un único
predicado del adaptador DXF y su contrato, sin cambiar el núcleo, la persistencia, la identidad ni la semántica
geométrica.

Decisiones que corresponden al autor:

| Id | Decisión |
|---|---|
| D-A1 | Aprobar o no la enmienda de `dxf-spline-reference/v1` del §9 (opción R) o elegir otra |
| D-A2 | Autorizar la implementación y la validación del §10 en el ciclo 1.2.4 |
| D-A3 | Admitir como fixtures versionados ficheros auténticos de AutoCAD con su procedencia (depende de la política de BUNDLE-GEN-2) |
| D-A4 | Hacer o no la comprobación RA-1 en la interfaz gráfica de AutoCAD |
| D-A5 | Redactar la limitación corregida de 1.2.3 y el texto de la nota de 1.2.4 |

## 13. Evidencia

Directorio no versionado del checkout principal: `artifacts/agent/geocedg-1.2.4-a-dt2/`, con estos contenidos.

- `acad/`: generador `gen_fixtures.py`, guion `run-acad.ps1`, comparador `summarize.py`, entradas `fixtures/`, guiones
  `run/*.scr`, volcados, consolas y salidas `DXFOUT` en `out/`.
- `math/`: `exact_seam.py` y `exact_seam.json`, derivadas exactas; `interop_seam.py` y `interop_seam.json`, las mismas
  derivadas sobre las entradas cerradas del archivo INTEROP; `circle_exact.py` y `circle_exact.out.txt`,
  caracterización simbólica.
- `repro/`: `src/Dt2Repro.java` y `repro-1.2.3.txt`.
- `a1-evidence-extraction-report.md` y `a2-codepath-report.md`: informes de los análisis delegados; `a1/`, guiones y
  salidas del análisis A1 (barrido del corpus, volcados INTEROP, comparaciones).
- `SHA256SUMS.txt`: hashes de todo lo anterior (118 entradas). El propio manifiesto tiene SHA-256
  `0f8e16671d5dcb9c4ae075a200c3ceeaa97efc78c506d88d163237a93050c8ca`.

Herramientas: AutoCAD 2026 Core Console W.164.0.0, Python 3.13.9 con sympy, ezdxf 1.4.2 de sólo lectura y Eclipse
Adoptium JDK 25.
