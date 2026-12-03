# GeoCeDG 1.2.4 — Puerta B: expediente de D-CU2 e inventarios `FINAL`

| Campo | Valor |
|---|---|
| Operación | Bloque B del ciclo de mantenimiento GeoCeDG 1.2.4 (instrucción del autor del 2026-12-02; [entrada del plan](../roadmap/geocedg_roadmap.md#2026-12-02--apertura-del-ciclo-de-mantenimiento-geocedg-124-p0)) |
| Estado | Documento de evidencia y diagnóstico. `selfApproved=false`. No modifica el producto, las pruebas, los oráculos, las tolerancias, los modelos, las selecciones ni los inventarios |
| Disposición final (2026-12-03) | Corrección B-1 con salvaguardas e inventarios `FINAL` recuperados (D-B1…D-B5); aprobados por el autor con el candidato técnico `T2` `b1cdd454` ([registro de la aprobación autoral](geocedg_1_2_4_author_approval_record.md)). Este expediente conserva su texto de diagnóstico |
| Rama | `research/geocedg-1.2.4-b-dcu2`, desde P0 `d1b87546558d18e175fe1f2ba7237d78e591195e` (base `Q` `0829c196019c6380e2384273cbc6807ea10628ae`) |
| Evidencia | Directorio no versionado `artifacts/agent/geocedg-1.2.4-b-dcu2/` del checkout principal (§8) |
| Resultado | **Causa demostrada**: regresión numérica de aislamiento de raíces del resolvedor de intersecciones Locus V2, introducida por `daf795dcd`. Corrección mínima propuesta en código de producto: requiere autorización del autor. Inventario: sólo `final.desktop` está desfasado, y no puede regenerarse mientras D-CU2 falle |

## 1. Reproducción sobre `Q`

Se ejecutó sólo la clase de prueba, dos veces, en el checkout principal limpio en `Q`:

```powershell
.\gradlew.bat :desktop:desktop:test --tests org.geocedg.desktop.PreG9BCu2AuthorModelConsumerTest --console=plain --no-problems-report -Dorg.gradle.java.installations.auto-download=false
```

| Ejecución | Salida | Duración | Resultado |
|---|---|---|---|
| Q-run1 | 1 | 96 s | 8 pruebas, 1 fallo: `theCertificateIsTheSingleClosureAuthority` (`PreG9BCu2AuthorModelConsumerTest.java:442`) |
| Q-run2 | 1 | 40 s | idéntico |

El mensaje es idéntico byte a byte en las dos ejecuciones y coincide con el XML existente del 2026-11-30. Sólo difiere el
campo `seam=` de las cuatro filas de `e_2`: se espera `[INTERIOR]` y se obtiene `[]`. Los demás consumidores (certificado,
dibujo, DXF, LaTeX, rutas métricas, cruce, hueco) y los demás lugares (`o`, `v`, `w`, `a_1`, `e_1`, `o_1`) son
conformes. El fallo es determinista.

## 2. Contrato científico de la prueba

- La prueba es V-CON-1 sobre el modelo del autor: todo consumidor toma la decisión de cierre del certificado publicado
  ([matriz de validación CU2](pre_g9b_cu2_validation_matrix.md) l. 208; estado l. 444, «efectiva (mandato correctivo;
  corrección H-CU2A-4)»).
- `seamRoots` (l. 718-746 de la prueba) traza una recta por `F(−π)`, perpendicular a la curva, y llama a
  `Intersect(e_2, recta)`. `[INTERIOR]` significa una raíz a menos de `10⁻⁹` de `±π`, clasificada como interior de un
  arco abierto. El `10⁻⁹` es sólo un filtro de selección: cuando se encuentra, la raíz está exactamente en `−π`.
- Esta fila es la evidencia del hallazgo H-CU2A-4, la pérdida de la raíz de costura, de gravedad «media»: «fallo o
  pérdida de un resultado correcto, sin falsa certificación»
  ([registro de autonomía correctiva](pre_g9b_cu2_corrective_autonomy_record.md) l. 61, 71, §4.3).
- Limitaciones aceptadas relacionadas ([paquete de revisión final](pre_g9b_cu2_final_review_package.md) l. 44-45,
  358-359):
  - C-12 / `L-CU2-CLOSED-PERIODIC-SEAM`: las componentes cerradas periódicas conservan la ventana `[π − 10⁻¹², π)`;
  - C-11 / B-2: la canonicalización lleva `nextDown(π)` a `−π`.
- El modelo `models/regression/pre-g9b-cu/original/InterCilConoOblique.cedg` no ha cambiado desde CU0 (`636a0070b6`).
  `e_2`, el desarrollo de `e_1` a lo largo de la longitud de `o_1`, no depende de excCyl.
- Último paso ejecutado: `final.desktop` de la R8 de 1.2.0 sobre `503a28fad` (2026-11-15). Los XML posteriores de
  `discovery.desktop` son ejecuciones en seco (`time="0.0"`), no pasos. El mantenimiento posterior a 1.2.0 no ejecutó
  `INTEGRATION` ni `FINAL` ([registro del mantenimiento](../architecture/geocedg-1.2.0-point-interaction-maintenance.md)
  §5, l. 200), por eso la rotura pasó inadvertida hasta el sondeo de base del 2026-11-21.

## 3. Primer cambio causal

Horquilla según la evidencia: bueno `503a28fad` (paso ejecutado), malo `9ccefdcf`. Entre ambos hay 33 commits lineales. Los
únicos que tocan el muestreo de intersecciones Locus V2 son `daf795dcd` y `6d0ea2c17`. Los ficheros de intersección no
cambian entre `503a28fad` y `4f6a0a9e` (v1.2.0). Se hicieron dos compilaciones, sobre extracciones `git archive` en el
directorio de trabajo temporal, sin worktree:

| Commit | Compilación | Prueba | Resultado |
|---|---|---|---|
| `4f6a0a9e3` (v1.2.0, padre de `daf795dcd`) | salida 0, 180 s | salida 0, 69 s | **8/8 superadas** |
| `daf795dcd` | salida 0, 172 s | salida 1, 78 s | **1 fallo**, mensaje idéntico byte a byte al de `Q` |

`daf795dcd` («Keep Locus V2 point drags alive…», 2026-11-19, contenido en `v1.2.1`) cambia en
`ExtendedTargetIntersectionCapability2D.isolateComponent` la muestra superior de una componente cuyo extremo superior
está excluido: antes era `Math.nextDown(component.getUpper())` y pasa a ser `context.insideExcludedEnd(…)`. Comprobado
sobre el diff. `6d0ea2c17` reescribió después esa búsqueda, pero para `e_2` devuelve el mismo valor. D-CU2 existe
desde 1.2.1.

## 4. Mecanismo

Una sonda temporal da los mismos resultados en v1.2.0, `daf795dcd` y `Q`, salvo donde se indica.

1. **La raíz existe.** `e_2` es un arco abierto de longitud completa sobre `[0, 2π)` elevado, certificado `COMPLETE`.
   La función de la recta vale exactamente `0` en `−π`, `+2·10⁻⁹` en `−π + 10⁻⁹` y `−2·10⁻⁹` en `π − 10⁻⁹`. La raíz es
   simple, transversal, interior al arco y única. El otro cambio de signo, en `t = 0`, es el salto estructural del arco
   abierto y no una raíz.
2. **La geometría no cambió.** Todas las líneas descriptivas de la sonda coinciden en las tres compilaciones. Sólo
   difiere el resultado de la intersección. En v1.2.0 hay una raíz en `t = −π` exacto, interior y transversal. En
   `daf795dcd` y `Q` no hay ninguna: el resultado es `UNRESOLVED`, con la completitud «not established».
3. **Ventana de evaluación preexistente.** Para `π − 8,9·10⁻¹⁶ ≤ t ≤ π − 10⁻¹²`, `e_2` devuelve `EVALUATION_FAILED`
   («existence is certified at the parameter; evaluator DEPENDENCY_UNDEFINED»). En exactamente la misma ventana, `o_1`
   y `e_1` devuelven `OUT_OF_DOMAIN`. Es la ventana C-12 (`LocusInterval2D.java:55-63` a través de
   `LocusBranch2D.java:327-339` y `LocusDefinition2D.java:211-221`). Que `e_2` falle a través de `o_1`/`e_1` se infiere
   de la identidad de las ventanas; la dependencia exacta no se trazó.
4. **Aislamiento.** El resolvedor muestrea una rejilla uniforme de 256 celdas, `upper·k/256`
   (`ExtendedTargetIntersectionCapability2D.java:313-347`).
   - Antes, con `upper = nextDown(2π)`, la muestra central `k = 128` era `nextDown(π)`, que se canonicaliza a `−π`, es
     válida y tiene residuo `0`: la raíz se acertaba directamente.
   - Ahora, con `upper = 2π − 2 ulp`, la muestra `k = 128` cae en `π − 2 ulp`, dentro de la ventana, y falla.
   - Una muestra inválida se salta (l. 256). Tanto la prueba de cambio de signo (l. 272) como la de mínimo local
     (l. 294) necesitan vecinos válidos. El cambio de signo entre `k = 127` (`h < 0`) y `k = 129` (`h > 0`) no se
     examina nunca.

## 5. Clasificación

**Regresión numérica de aislamiento de raíces del resolvedor de intersecciones Locus V2**, de la clase H-CU2A-4: se
pierde un resultado correcto, pero no hay certificación falsa, porque el resultado queda `UNRESOLVED` /
`NOT_ESTABLISHED`, nunca `EMPTY`. Se combinan tres hechos:

1. un cambio legítimo, el muestreo del extremo excluido del lado de la propia componente, que el mantenimiento declara
   «needs no amendment» por §15.3 (`geocedg-1.2.0-point-interaction-maintenance.md:165-167`);
2. una limitación aceptada preexistente, la ventana C-12, que `e_2` hereda como hueco de evaluación dentro de una
   componente certificada;
3. una propiedad del resolvedor: una muestra inválida es una barrera sin recuperación.

El paso anterior dependía de una coincidencia de canonicalización (C-11). No es un cambio de geometría, ni una regresión
de evaluación, ni un efecto del entorno (misma estación, determinista, el padre pasa y el hijo falla), ni una prueba
incompatible con el contrato: los registros de CU2 califican exactamente esta pérdida como defecto. Un matiz para el autor:
el contrato de esta ruta (`FLOATING_POINT_UNCERTIFIED`, cobertura no establecida) no promete encontrar todas las
raíces, así que la salida actual no hace ninguna afirmación falsa. Lo que se pierde es un resultado correcto que antes se
entregaba y que estaba probado de forma explícita.

**Incertidumbre residual**:
- (i) la dependencia exacta por la que falla `e_2` en la ventana;
- (ii) no se ha estudiado si otros lugares pierden raíces del mismo modo. Es plausible siempre que una muestra de la
  rejilla caiga en una ventana de evaluación.

## 6. Corrección mínima propuesta (no implementada)

Todas las opciones son código de producto del núcleo compartido. Por eso, según la instrucción, no se implementan sin
autorización.

| Opción | Cambio | Valoración |
|---|---|---|
| **B-1 (recomendada)** | En `ExtendedTargetIntersectionCapability2D` (y, por simetría, `EvaluatorOnlyIntersectionCapability2D`), tratar una muestra inválida dentro de una componente certificada: horquillar desde sus vecinos válidos, o reintentar de forma determinista en el parámetro más próximo fuera de la ventana, con diagnósticos tipados | corrige la causa general (la barrera) y cubre otras ventanas; exige una prueba propia del resolvedor y revisar el determinismo |
| B-2 | Añadir la costura de un arco no cerrado como punto de rejilla evaluado en su valor canónico (`−π`) | restaura deliberadamente lo que antes ocurría por coincidencia; no ayuda en otras ventanas |
| B-3 | Opción (b) de C-12: pertenencia exacta hasta la costura también para componentes cerradas periódicas | elimina la ventana, pero revierte una decisión aprobada (C-12 (a)) y toca las referencias de CU0/CU1; necesita decisión expresa del autor |
| — (no recomendada) | Cambiar el oráculo (`OPEN_ARC`), el filtro `10⁻⁹` o la prueba, o excluir la prueba de `final.desktop` | aceptaría la pérdida de un resultado correcto; prohibido por la instrucción (no cambiar oráculos ni excluir pruebas de `FINAL`) y por AGENTS §17 |

Ninguna opción cambia el modelo ni las tolerancias. La validación de B-1 o B-2 debería incluir:
- la prueba V-CON-1 en verde en las cuatro filas de `e_2`;
- una prueba focal del resolvedor con una muestra inválida entre dos válidas con cambio de signo;
- el resto de la clase sin cambios;
- un sondeo de otros lugares del corpus CU para descartar pérdidas análogas;
- las selecciones `PHASE` afectadas, `pre-g9b-cu2.*` y las de intersección Locus V2.

## 7. Inventarios `FINAL` (FINAL-INVENTORY-STALE)

Auditoría de sólo lectura sobre `Q`. No se ejecutó Gradle, el verificador, ningún productor ni ningún actualizador.

1. **Sólo `final.desktop` está desfasado.** `final.shared` (8340), `discovery.shared` (7363), `discovery.desktop` (2817),
   `final.desktop.g9u1-isolated` (5) y `final.desktop.revision3-diagnostic` (1) se reproducen exactamente a partir de la
   evidencia archivada más reciente. `final.desktop` (2634, `5f7c3074…`) es el conjunto de 1.2.0, fijado por `296a0981`
   (2026-11-18), y le faltan unas 251 identidades en 40 clases y un método añadidos del 2026-11-19 al 2026-11-30
   (mantenimiento de 1.2.0, post-R1, U2/U2-R1, A2, B5a, A-DXF0/RC/RC-S0/EXP/R1, A-DXF1/S0/D-INT-1, INTEROP-UX-R1 y
   DXF-BATCH). Estimación del conjunto renovado: unas 2885 identidades (hipótesis), sin ninguna desaparecida.
2. **Sólo `FINAL` usa `final.*`.** Desde la simplificación operativa del 2026-11-20, `INTEGRATION` ejecuta exactamente
   `junit.{shared,desktop}.core.semantic`. Los nodos `final.*` son `required_for_profiles: ["FINAL"]` (registro
   l. 747-758; `verification-levels.md:97-106`; INFRA_UNIT `verification-final-coverage.Tests.ps1:327-357`).
   `core.shared` (453) y `core.desktop` (126) se reproducen.
3. **D-CU2 bloquea la regeneración.** El actualizador exige `COMPLETED`, salida 0 y ningún caso `FAILED`/`ERRORED`
   (`update-verification-junit-inventory.ps1:67-70, 83-85`). Un hash calculado a mano sería una «manually substituted
   count or hash» (`verification-levels.md:939`). Una exclusión adicional rompería la partición que fija INFRA_UNIT
   (`verification-final-coverage.Tests.ps1:240-248`).
4. **Un `FINAL` sobre `Q` sería `REJECTED_VERIFICATION_CORE / UNTRUSTED`.** El nodo `junit.desktop.final.semantic`
   daría `EVIDENCE_UNTRUSTED` («Executed JUnit identities differ from the tracked selection inventory»,
   `verification-junit.psm1:155-160`), causa que enmascara el `CONTRACT_VIOLATED` de D-CU2. No habría recibo.
5. **Deuda aparte.** Cinco selecciones `PHASE` históricas compartidas tienen el hash desfasado por métodos renombrados o
   añadidos dentro de clases filtradas: `pre-g9b-cu2.shared` y `pre-g9b-cu7-general-point-interaction{,-r3,-r4}.shared`
   y `pre-g9b-cu7-r5.shared`. Sus recuentos no cambian. No las usan `FINAL` ni `INTEGRATION`.
6. **Dependencia latente del entorno.** El `source_sha256` de las listas de no aplicables es el de los bytes del árbol de
   trabajo (CRLF con `core.autocrlf=true`). Un checkout sin esa configuración rompería la comprobación aunque el
   inventario estuviera al día.
7. **Procedencia.** Las listas `input_identities` se mantienen a mano y nada las comprueba. Las de `discovery.*` omiten
   `fc37bfda`, cuya evidencia origina sus valores actuales.

### 7.1 Procedimiento canónico de regeneración (no ejecutado)

Precondiciones:
- **P1**: D-CU2 corregido en el candidato.
- **P2**: todos los cambios de pruebas, producto y manifiestos del ciclo integrados antes; el inventario es la última
  edición técnica antes de congelar.
- **P3**: checkout limpio del commit exacto con `core.autocrlf=true`, sin Gradle concurrente ni daemon Kotlin huérfano,
  con el directorio del proceso fijado.

Pasos secuenciales en PowerShell 7:
1. Ejecuciones en seco de los productores de `discovery.shared` y `discovery.desktop` (`-TestDryRun`); son obligatorias
   para los dos módulos.
2. Ejecución real de los productores de `final.shared` y `final.desktop`, que deben terminar `COMPLETED`, con salida 0
   y sin fallos.
3. Opcionalmente, por decisión del autor, las cinco selecciones históricas.
4. Revisión de cada evidencia.
5. `update-verification-junit-inventory.ps1` con las evidencias de descubrimiento y de selección, invocado en la propia
   sesión con `&`.
6. Añadir a mano `{commit, tree}` en las `input_identities` de cada selección renovada.
7. Recalcular el pin `junit_inventory` del registro (l. 6) con `Get-VerificationCanonicalTextSha256` y editarlo de forma
   exacta.
8. Revisión del diff: sólo el inventario y esa línea del registro.

Después, con autorización: `INFRA_UNIT`, `STATIC`, `WORKSTATION` y `FINAL -PlanOnly` (`verification-levels.md:41-46`).
Ninguna de esas cuatro detecta identidades desfasadas; sólo la evidencia ejecutada o un `FINAL` lo hacen.

Duración estimada: unos 65-75 min en secuencia, de los que unos 47-50 corresponden a `final.desktop`. Los productores de
`final.*` ejecutan las suites completas, unas 11 200 identidades. Por las reglas de simplificación operativa
(`verification-levels.md:119-126`), su ejecución necesita autorización expresa del autor aunque no sea un `FINAL`.

### 7.2 Interacciones con los bloques A y C

- El bloque C mueve la línea 7 del registro (pin `static_contracts`), adyacente a la línea 6 (`junit_inventory`): hay
  que regenerar después de integrar C y recalcular los pines sobre el registro integrado.
- `modified-files.yml` alimenta `PreG9BR6CapabilityMatrix` (`PreG9BR6CapabilityMatrix.java:77, 257-325`). Registrar
  nuevos procesadores de comandos puede afectar a `PreG9BR6CapabilityMatrixTest.completenessCoversTheDerivedInventory`.
  El bloque C debe comprobarlo.
- Las pruebas nuevas de A (DT-2) entrarían en `final.shared` y quizá en `final.desktop`, lo que confirma una única
  regeneración sobre el candidato integrado.
- Las pruebas que se añadan al corregir D-CU2 moverían `pre-g9b-cu2.desktop` (72, INFRA_UNIT l. 231-233) si cambian
  métodos de esa clase.

## 8. Evidencia

Directorio no versionado `artifacts/agent/geocedg-1.2.4-b-dcu2/` del checkout principal:
- `b1-dcu2-diagnosis-report.md`: diagnóstico con comandos, salidas, duraciones y rutas;
- `logs/` y `results/`: registros y XML de las ejecuciones en `Q`, v1.2.0 y `daf795dcd`, y salidas de la sonda;
- `probe-src/`, `probe-init.gradle`, `run-test.ps1` y `run-gradle.ps1`: la sonda temporal y sus guiones;
- `model/`: copia extraída del modelo del autor;
- `b2-inventory-audit-report.md` y `b2/`: auditoría de inventarios, guiones y listas de identidades;
- `SHA256SUMS.txt`: hashes de todo lo anterior (61 entradas). El propio manifiesto tiene SHA-256
  `ab2353498d2cc2050bcd8281397d68dcf66f84f141c915e3bd69c8a9a22b6238`.

Las extracciones compiladas de `4f6a0a9e` y `daf795dcd` quedan en el directorio de trabajo temporal de la sesión y no se
conservan.

## 9. Decisiones del autor

| Id | Decisión |
|---|---|
| D-B1 | Elegir la corrección de D-CU2 (B-1 recomendada, B-2 o B-3) y autorizar su implementación y validación en el núcleo compartido |
| D-B2 | Autorizar expresamente, sobre el candidato integrado, las ejecuciones de productores de `final.*` y la regeneración del inventario según §7.1 |
| D-B3 | Renovar o no, sólo en hash, las cinco selecciones `PHASE` históricas desfasadas |
| D-B4 | Conservar el worktree `GeoCeDG-wt-maint-a-dxf-batch`, que guarda los XML de `fc37bfda` de los que derivan los valores actuales de `discovery.*` y `final.shared`, hasta la próxima regeneración |
| D-B5 | Decidir si se estudia la pérdida análoga de raíces en otros lugares (incertidumbre (ii)) |
