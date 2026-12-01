# PRE-G9B-MAINT-A-DXF-BATCH — registro correctivo D-CHK

**D-CHK — CORRECTED IN CANDIDATE `ed35b4e8`; STATIC, PHASE AND INTEGRATION ACCEPTED; PROMOTION TO `main` PENDING A SEPARATE AUTHOR AUTHORIZATION**

Registro correctivo posterior al cierre documental de DXF-BATCH. Lo ordenan dos instrucciones del autor
de 2026-12-01:

- «GeoCeDG — Autorización de corrección D-CHK» (anexo A);
- «GeoCeDG — Decisión autoral D-CHK» (anexo B).

No reescribe el [registro de cierre](pre_g9b_maint_a_dxf_batch_closeout_record.md) ni altera el cierre
autoral de DXF-BATCH ni sus deudas aceptadas. Sólo documenta la corrección de D-CHK, que aquel registro
dejaba como «corrección obligatoria antes de promocionar a `main`».

`selfApproved=false`. Este registro informa de una corrección técnica verificada; no declara ninguna
aprobación del autor. La promoción a `main` es una operación posterior y separada (§10).

| Campo | Valor |
|---|---|
| Autorización | «GeoCeDG — Autorización de corrección D-CHK», 2026-12-01 (anexo A; SHA-256 del texto `dc2ce8239c4f367540c69d2fe21dddacb75dd993b33a64e1ce9bfaf310e5a9d1`) |
| Decisión | «GeoCeDG — Decisión autoral D-CHK», 2026-12-01 (anexo B; SHA-256 del texto `22c056e8b2005499c333164ae5e20aecc46aa1025ff2ba5a700a3c5353e61436`): las dos correcciones propuestas, opción (a) para la línea 1026 |
| Punto de partida | cierre documental `895aec93920039e23ee5e6e5df682e61bae5c067` (árbol `f604bd7baac3aaf96ba6e786220b5e968e7b6c8e`), identidad verificada; historial conservado |
| Candidato corregido | **`ed35b4e80380561d6119d46fd324e6ab2892c9d1`** (árbol `c9f41e15b3ee42263df32890a91c20a05a8c778f`) |
| Commits del incremento | `d0150ea4` (avisos de las pruebas), `96da2b0c` (heap, pin, registro upstream, línea 1026), `ed35b4e8` (identidad del catálogo) y el documental que contiene este registro (§9) |
| Verificación | `STATIC`, `PHASE PRE-G9B-MAINT-A-DXF-BATCH` e `INTEGRATION` aceptadas sobre `ed35b4e8`; `checkstyle.desktop-test` pasa de `DIAGNOSTIC_FINDING` a `DIAGNOSTIC_CLEAR`; `INFRA_UNIT` rechazada sólo por el pin preexistente D-INFRA (§7) |
| Evidencia | `artifacts/agent/dxf-batch-dchk-diagnosis-evidence/` (59 ficheros, `SHA256SUMS` `f6976c63bd76c226242573b7abe97489f35347f3a538148e8b8d5ae9c55405ea`) y `artifacts/agent/dxf-batch-dchk-correction-evidence/` de la copia principal (no versionadas; §11) |

## 1. Alcance

La autorización (anexo A) pide:

1. reproducir y diagnosticar el `OutOfMemoryError` de Checkstyle de las pruebas Desktop, comparándolo con
   `main` en condiciones equivalentes;
2. localizar la causa: memoria, configuración de la tarea, pruebas nuevas o un problema concreto de
   análisis;
3. aplicar la corrección mínima demostrada, sin desactivar Checkstyle ni ocultar diagnósticos;
4. corregir los avisos de estilo nuevos de DXF-BATCH, sin limpiezas masivas de fuentes ajenas;
5. mantener separados los errores funcionales, los fallos de infraestructura y los avisos de estilo;
6. ejecutar Checkstyle, las pruebas focales y las verificaciones canónicas aplicables;
7. documentar causa, cambio, pruebas e identidad Git.

La corrección mínima exigía tocar un fichero fijado por un contrato estático. Conforme a la autorización,
el agente se detuvo y presentó el cambio; el autor lo aprobó (anexo B).

## 2. Reproducción y comparación con `main`

Las dos ejecuciones usan el productor canónico del verificador
(`tools/agent/checks/gradle-command-evidence-producer.ps1`, tarea `:desktop:desktop:checkstyleTest`, con
`--rerun-tasks --no-build-cache --no-daemon`), cada una sobre su propia copia limpia.

| Commit | Ficheros de prueba | Resultado |
|---|---|---|
| `main` `a59f1faf` | 295 | `BUILD SUCCESSFUL`, 5 602 avisos |
| rama `895aec93` | 307 | `BUILD FAILED`: `java.lang.Error` al procesar `R3PointInteractionDesktopTest.java` |

Con `--stacktrace`, la causa raíz es `java.lang.OutOfMemoryError: Java heap space` dentro del proceso de
Gradle que ejecuta Checkstyle. Ese proceso arranca con `-Xmx512m`, el valor por defecto de Gradle: la
tarea no fija `maxHeapSize` (`DaemonForkOptions{... maxHeapSize=null ...}`). El fichero en que falla
varía entre ejecuciones (`R5ReferenceCreationDesktopTest.java` en la puerta, `R3PointInteractionDesktopTest.java`
ahora): es el que procesa Checkstyle cuando se agota la memoria.

## 3. Causa

Una sonda de diagnóstico ejecutó Checkstyle 12.2.0 con la configuración del proyecto sobre las fuentes de
prueba Desktop, fichero a fichero en una sola JVM, como hace la tarea. Tras cada 10 ficheros midió la
memoria viva después de una recolección completa y el tamaño de las cachés ANTLR que los analizadores
generados de Checkstyle guardan en campos estáticos.

| | `main` `a59f1faf` | rama `895aec93` |
|---|---|---|
| Ficheros / bytes | 295 / 5 361 428 | 307 / 5 753 381 |
| Memoria viva al final | 456 MiB | 497 MiB |
| Estados DFA del analizador Java | 128 396 | 140 817 |
| Contextos en su `PredictionContextCache` | 972 252 | 1 049 578 |
| Memoria viva tras vaciar las cachés ANTLR | 21 MiB | 21 MiB |

El histograma de clases al final de la ejecución de la rama lo confirma: dominan
`org.antlr.v4.runtime.atn.ATNConfig` (218 MB), las tablas `DFAState[]` (135 MB) y los
`PredictionContext` de la caché.

Respuesta a las cuatro hipótesis del encargo:

- **Consumo de memoria: sí.** Checkstyle conserva durante toda la ejecución la caché de predicción ANTLR
  de su analizador Java, y esa caché crece con cada fichero analizado.
- **Configuración de la tarea: sí.** El límite efectivo es el heap por defecto del proceso de Gradle,
  512 MiB. `main` ya ocupaba el 89 % con la memoria viva; la rama lo supera.
- **Pruebas nuevas: no son anómalas.** Las 12 pruebas que añade DXF-BATCH (383 KB) suman 41 MiB, unos
  0,11 MiB por KB. Es la misma densidad que el resto de pruebas GeoCeDG (unos 490 MiB por 4,5 MB). Las
  pruebas heredadas de GeoGebra (1,2 MB) apenas añaden 3 MiB porque reutilizan las predicciones ya
  almacenadas.
- **Problema concreto de análisis: no.** No hay ningún fichero patológico: el fallo se produce en el
  fichero que toque al agotarse la memoria.

Los avisos no son la causa: vaciar la caché devuelve la memoria viva a 21 MiB con todos los avisos ya
emitidos. Queda descartada la vía «reducir los avisos» que el registro de cierre (§9.1, D-CHK) mencionaba
como alternativa.

## 4. Corrección de la tarea Checkstyle

### 4.1 Cambio

Commit `96da2b0ca754d8d523d87ec9ece6d1ec2dff503d` (árbol `25d61a42c30bd32d15fb9143f4603ed222841f3c`):

- `source/desktop/desktop/build.gradle.kts`: 7 líneas que fijan `maxHeapSize = "1g"` sólo en la tarea
  `checkstyleTest` del módulo Desktop, con un comentario que explica la causa. No cambian las reglas de
  Checkstyle, `checkstyle.xml`, las exclusiones, los informes ni los demás módulos.
- `docs/upstream/modified-files.yml`: la justificación D-CHK, añadida al propósito de la entrada
  existente de ese fichero.

### 4.2 Re-fijación del contrato estático

El fichero de build es una entrada del contrato `workspace.profile-authority` del catálogo
`verification-static-contracts.json`. El mecanismo oficial de re-fijación tiene dos pasos. Son los mismos
dos ficheros que cambiaron las re-fijaciones anteriores `ef22025a`, `4d4418f4` y `902f8d4f`, y el diseño
R6-plus-G lo describe como «re-pin through the official catalog mechanism».

| Paso | Fichero | Identidad canónica (`Get-VerificationCanonicalTextSha256`) | Commit |
|---|---|---|---|
| entrada `source/desktop/desktop/build.gradle.kts` del contrato | `geocedg/specs/operations/verification-static-contracts.json` | `3a59919354f3c633cb67fd6d7a5adf08cd43d64d610cdaf31565e3ef21b4dcdf` → `f9e0ea2c303713dd7a6fb90c48fbdf7dba9554495eafc06ead516a8018fca5e8` | `96da2b0c` |
| fila `static_contracts` del registro | `geocedg/specs/operations/verification-registry.json` | `0435a1e768f76e45e1a62b48ac55f684d8b8e78f2ba153df15e86e984d1b5b9b` → `90fbac9c258c025ddadde073a18beccacc4cfa2e92ed4e36fd9e90b568badd2d` | `ed35b4e8` |

El segundo paso no figuraba en la propuesta presentada al autor. Apareció al ejecutar el verificador
sobre `96da2b0c`, que se negó a arrancar: «Verification catalog identity mismatch: static_contracts». No
añade ni cambia ningún nodo, perfil, selección o comprobación: sólo vincula la identidad del catálogo
modificado. Por eso se aplica como parte del «procedimiento canónico» que autoriza el anexo B. `96da2b0c`
queda en el historial como paso intermedio, sin verificación propia.

La coherencia del nuevo pin la comprueban:

- el nuevo pin coincide con el de la propuesta aprobada (calculado sobre el fichero de la propuesta);
- `STATIC`, que carga el registro y el catálogo sin desajustes;
- el nodo `infra.static-semantic` de `INFRA_UNIT`, que recalcula las entradas fijadas (§7).

### 4.3 Demostración

Antes de tocar el repositorio, un init script de scratch aplicó el mismo `maxHeapSize` a la tarea sobre
`d0150ea4`:

| Heap del proceso de Checkstyle | Resultado | Avisos |
|---|---|---|
| 512 MiB (por defecto) | `OutOfMemoryError` | — |
| 640 MiB | `BUILD SUCCESSFUL` | 5 602 |
| 768 MiB | `BUILD SUCCESSFUL` | 5 602 |
| 1 GiB, productor canónico | `BUILD SUCCESSFUL` | 5 602 |

El umbral está entre 512 y 640 MiB. 1 GiB deja unos 527 MiB de margen sobre la memoria viva medida: al
ritmo observado (0,11 MiB por KB), unos 4,8 MB más de pruebas, aproximadamente el doble del corpus actual
de pruebas GeoCeDG.

Ya en el repositorio, el productor canónico sobre `96da2b0c`, sin init script, termina con
`BUILD SUCCESSFUL` en 1 min 48 s: 5 602 avisos, los mismos que `main`, y ninguno en las pruebas de
DXF-BATCH. `INTEGRATION` sobre el candidato lo confirma (§7).

## 5. Avisos de estilo

### 5.1 Los 20 avisos de las pruebas

El registro de cierre los describía como avisos de distancia de declaración. En realidad son 11 de
`LineLength` y 9 de `VariableDeclarationUsageDistance`:

| Prueba | `LineLength` | `VariableDeclarationUsageDistance` |
|---|---|---|
| `GeoCeDGDxfBatchI0Test` | 7 | 3 |
| `GeoCeDGDxfBatchI1Test` | 0 | 3 |
| `GeoCeDGDxfBatchWindowTest` | 4 | 3 |

Corregidos en `d0150ea42f3ed12e60bfccd7ec9934283166d8d6` (árbol `847a1ddb81e8b78d839cd61e47772222dc416900`),
sólo en pruebas:

- las líneas largas se parten;
- las variables cuyo valor se captura antes de operar pasan a `final`, sin moverlas: cada estado se sigue
  tomando en el mismo punto. La regla exime las variables `final` porque su valor no puede cambiar.

No cambia ninguna aserción, orden ni valor. Checkstyle da 0 avisos en los 12 ficheros de prueba de
DXF-BATCH; antes daba 20. Pruebas focales: `GeoCeDGDxfBatchI0Test` 24/24, `GeoCeDGDxfBatchI1Test` 13/13 y
`GeoCeDGDxfBatchWindowTest` 1/1. La tarea completa da 5 602 avisos, exactamente los de `main`.

### 5.2 Código principal

La comparación por fichero y regla de los 40 ficheros principales que DXF-BATCH añade o modifica, contra
su versión de `main`, da:

- **un aviso nuevo**: `GeoCeDGDocumentInsertion.java:1026`, `LineLength` (110 caracteres);
- **ninguno** en los 17 ficheros nuevos;
- 340 avisos preexistentes en los 23 ficheros modificados, que no se tocan.

En `GeoCeDGDocumentInsertion.java:235` hay además un `LeftCurly` que ya existía en `main` en esa misma
línea. DXF-BATCH cambió la condición y por eso cambió la columna; no es un aviso nuevo y no se toca.

Opción (a) del autor: en `96da2b0c` la línea 1026 se parte en dos, sin cambiar la expresión. Después:

- `GeoCeDGDocumentInsertion.java` ya no tiene avisos nuevos (340 = 340);
- `javap -v -p -c` de las 29 clases de `GeoCeDGDocumentInsertion`, antes y después, con la
  `LineNumberTable` y la cabecera del fichero aparte, no muestra **ninguna diferencia**: pool de
  constantes, campos, métodos, instrucciones, stack maps y tablas de excepciones son idénticos;
- la `LineNumberTable` difiere sólo en dos cosas:
  - las líneas fuente a partir de la 1026 se desplazan +1;
  - el método `insert(File, Predicate)` gana dos entradas, en los offsets 60 y 66, para la expresión que
    ahora ocupa dos líneas.

  Son metadatos de depuración, no instrucciones ejecutables.

## 6. Separación de clases de fallo

| Clase | Hallazgo | Tratamiento |
|---|---|---|
| Funcional | ninguno: las pruebas focales y `PHASE` pasan | — |
| Infraestructura | `OutOfMemoryError` del proceso de Checkstyle | configuración focal de la tarea (§4) |
| Estilo (diagnóstico) | 20 avisos en pruebas y 1 en código principal | corregidos (§5); los 5 602 preexistentes, ajenos, no se tocan |

Ninguna regla se desactiva y ningún fichero se excluye. Los diagnósticos siguen visibles con el mismo
recuento que en `main`.

## 7. Verificación del candidato `ed35b4e8`

| Perfil | Identidad | Resultado | `result_hash` |
|---|---|---|---|
| `STATIC` | `verification-e3497733d1ce4fa79f4cd486250033c8` | `ACCEPTED`, cobertura `COMPLETE`, 3/3; diagnósticos permanentes: `diagnostic.governance` `FINDING` e `historical-consistency` `UNAVAILABLE` | `f5d6a5ecc1d54b1203e2c50af0b31f415e04a6b679df3901c1d6e784eb3f3fa4` |
| `PHASE PRE-G9B-MAINT-A-DXF-BATCH` | `verification-f255a56d7b5f4a8da78fbcf7bbf2a7a0` | `ACCEPTED`, `COMPLETE`, 6/6: 316 pruebas Desktop y 136 compartidas, 0 fallos y 0 omitidas (los mismos recuentos que en `05a091cd`) | `f0036e7003c3b278ba0da1a82f012b71dad5042a13352172dd7759c5fa91f69e` |
| `INTEGRATION` | `verification-e9cc39bd776046b895da6da033a94fe4` | `ACCEPTED`, `COMPLETE`, 18/18. **`checkstyle.desktop-test.diagnostic` `DIAGNOSTIC_CLEAR`**; en `05a091cd` (`verification-9487c06bd5054c1cbf596ed7742e0da7`) era `DIAGNOSTIC_FINDING`. Los otros tres Checkstyle siguen `CLEAR` | `f404ef7545ced2a18c0d22c51aa5493f5549f6539b20429250cf138078ff5087` |
| `INFRA_UNIT` | `verification-c80ea9373d78491bbd35e77aa839c355` | `REJECTED_VERIFICATION_CORE`, `COMPLETE`, 21/22. Sólo falla `infra.static-semantic`, con «hash differs geocedg/resources/assets-manifest.yml»: es D-INFRA, preexistente y presente igual en `main` | `e8b214e5bdb395bf648cce253f2a8f62d3739d5e17f21f4763362755eb872a4e` |

`INFRA_UNIT` se ejecuta porque el clasificador real del registro asigna
`verification-static-contracts.json` al nodo `infra.static-semantic`, de ese perfil. Ese nodo se detiene
en la primera discrepancia, que es D-INFRA. Para comprobar el resto, una auditoría independiente
recalcula las 20 entradas fijadas del catálogo y las 2 identidades de catálogo del registro, con la misma
función canónica que usa la prueba.

| Checkout | Identidades | Discrepancias |
|---|---|---|
| candidato `ed35b4e8` | 22 | 1: `assets-manifest.yml` (D-INFRA) |
| `main` `a59f1faf` | 22 | 1: la misma, con el mismo valor |

En el candidato coinciden:

- `build.gradle.kts`: `f9e0ea2c…`;
- catálogo `static_contracts`: `90fbac9c…`;
- catálogo `junit_inventory`.

El nuevo pin es coherente y la corrección no añade ninguna discrepancia. D-INFRA sigue aplazada y
visible, sin corregir ni dispensar.

El commit documental que contiene este registro tiene su propia `STATIC` (lo informa la entrega).

## 8. Smoke del autor

No hay modificación semántica:

- las pruebas cambian sólo de formato y de `final`;
- el código principal sólo de formato, con instrucciones ejecutables idénticas (§5.2);
- lo demás es configuración de la tarea Checkstyle y metadatos de verificación.

Conforme al anexo B, el smoke del autor (SMK-1 a SMK-9) no se reabre.

## 9. Identidades Git y atribución

| Commit | Árbol | Contenido | Verificación |
|---|---|---|---|
| `895aec93920039e23ee5e6e5df682e61bae5c067` | `f604bd7b…` | cierre documental (punto de partida) | `STATIC` documental |
| `d0150ea42f3ed12e60bfccd7ec9934283166d8d6` | `847a1ddb…` | 20 avisos de pruebas | pruebas focales; Checkstyle de los 12 ficheros |
| `96da2b0ca754d8d523d87ec9ece6d1ec2dff503d` | `25d61a42…` | heap, pin del contrato, registro upstream, línea 1026 | `checkstyleTest` canónico; `javap` |
| **`ed35b4e80380561d6119d46fd324e6ab2892c9d1`** | **`c9f41e15b3ee42263df32890a91c20a05a8c778f`** | identidad del catálogo: **candidato corregido** | `STATIC`, `PHASE` e `INTEGRATION` aceptadas; `INFRA_UNIT` rechazada sólo por D-INFRA |
| el que contiene este registro | — | registro correctivo y entrada del roadmap | sólo `STATIC` documental |

El candidato de código del cierre, `05a091cde3c4afe3e8b9f68cb3b31d69d8df6a43`, conserva sus
verificaciones; las de este registro corresponden sólo a `ed35b4e8`.

## 10. Plan de promoción controlada a `main` (operación separada; requiere autorización)

Estado:

- `main` está en `a59f1faf12f900405c64209f719496c33b41dae1` y es antecesor de la rama: la promoción es
  un avance rápido, sin fusión;
- se promovería el commit documental de este registro, descendiente del candidato `ed35b4e8`, y con él
  todo el incremento DXF-BATCH.

Pasos, sólo tras una instrucción del autor que nombre el SHA y el árbol exactos:

1. `git fetch origin` y comprobar que `main` local, `origin/main` y `git ls-remote origin refs/heads/main`
   coinciden en `a59f1faf` y son antecesores del SHA autorizado.
2. Comprobar el árbol del SHA autorizado y que el worktree está limpio.
3. Avanzar `main` sin forzar: `git merge --ff-only <sha>` en la copia principal y
   `git push origin <sha>:refs/heads/main`.
4. Registrar literalmente la salida del push. Las promociones anteriores muestran el aviso de que se
   omiten las reglas de protección de la rama; se registra como hecho.
5. Auditoría de solo lectura: las tres referencias y el árbol coinciden con el SHA autorizado.

No forman parte de la promoción, salvo que el autor lo decida:

- `FINAL` (la clase `INTEGRATED_PHASE` no lo exige);
- etiquetas, versiones (sigue 1.2.2), paquetes y G9B;
- repetir verificaciones de un candidato aceptado sin cambios.

Siguen abiertas tras la promoción:

- D-PKG-VERIFY, obligatoria antes del cierre de packaging de 1.2.3;
- D-INFRA, visible;
- el resto del inventario de deudas del registro de cierre (§11.3).

## 11. Evidencia

- `artifacts/agent/dxf-batch-dchk-diagnosis-evidence/` (59 ficheros, `SHA256SUMS`
  `f6976c63bd76c226242573b7abe97489f35347f3a538148e8b8d5ae9c55405ea`). Contiene:
  - los textos del autor;
  - la reproducción;
  - las ejecuciones del productor canónico sobre `main` y la rama;
  - la serie de heap;
  - la sonda de memoria con su fuente y su histograma;
  - la comparación de estilo;
  - las pruebas focales;
  - la propuesta.
- `artifacts/agent/dxf-batch-dchk-correction-evidence/` (su recuento y su `SHA256SUMS` los informa la entrega). Contiene:
  - el anexo B;
  - la comparación `javap` con las clases antes y después;
  - el `checkstyleTest` canónico sobre `96da2b0c`;
  - la negativa del verificador sobre `96da2b0c`;
  - las ejecuciones del verificador sobre `ed35b4e8` y su autenticación;
  - los scripts.

## 12. Límites

- No se ha publicado nada: ni push ni promoción a `main`, que sigue en `a59f1faf`; ni etiquetas,
  versiones ni paquetes. La versión sigue en 1.2.2.
- No se ha ejecutado `FINAL` ni se ha iniciado G9B; G9B sigue `DESIGNED — NOT AUTHORIZED`.
- Este registro no altera el cierre autoral de DXF-BATCH ni sus deudas aceptadas.
- Las tres entradas del stash `o1b-docs-during-static-*` y las ramas `phase/pre-g9b-maint-a-dxf-batch-n0-s0`
  y `phase/pre-g9b-maint-roadmap-1-2-3` se conservan.

## Anexo A — Autorización de corrección D-CHK, texto literal

Instrucción «GeoCeDG — Autorización de corrección D-CHK», 2026-12-01, tal como se recibió (SHA-256 del texto `dc2ce8239c4f367540c69d2fe21dddacb75dd993b33a64e1ce9bfaf310e5a9d1`):

```text
GeoCeDG — Autorización de corrección D-CHK
APRUEBO corregir D-CHK ahora en la rama `phase/pre-g9b-maint-a-dxf-batch`, como incremento correctivo focal posterior al cierre documental.
Tomar como punto de partida el commit de cierre `895aec93920039e23ee5e6e5df682e61bae5c067`, verificando su identidad y conservando íntegramente su historial.
Objetivo:

1. Reproducir y diagnosticar el `OutOfMemoryError` de Checkstyle de las pruebas Desktop, comparándolo con `main` bajo condiciones equivalentes.
2. Identificar si la causa reside en el consumo de memoria, la configuración de la tarea, los nuevos tests o algún problema concreto de análisis.
3. Aplicar la corrección mínima demostrada, sin desactivar Checkstyle ni ocultar diagnósticos.
4. Revisar los 20 avisos de estilo de DXF-BATCH y corregir los nuevos que correspondan a su código, sin realizar limpiezas masivas de fuentes ajenas.
5. Conservar la separación entre errores funcionales, fallos de infraestructura y avisos de estilo.
6. Ejecutar la tarea Checkstyle afectada, los tests focales y las verificaciones canónicas aplicables al commit correctivo.
7. Documentar la causa, el cambio, las pruebas y la nueva identidad Git.

Se autoriza actuar sobre las pruebas y configuraciones focales necesarias dentro del alcance del incremento.
Si fuera imprescindible modificar infraestructura de verificación compartida, contratos aprobados o código upstream no previsto, detener esa parte y presentar el cambio propuesto antes de ejecutarlo.
No reescribir el cierre documental: añadir un registro correctivo con trazabilidad al candidato anterior.
Si no cambia código productivo ni comportamiento observable, conservar el smoke autoral ya satisfactorio.
La corrección se considerará terminada cuando Checkstyle complete correctamente, sin `OutOfMemoryError`, y los diagnósticos nuevos de DXF-BATCH queden corregidos o expresamente justificados.
No ejecutar `FINAL`, publicar en `main`, crear etiquetas, modificar la versión ni iniciar G9B.
Entregar el candidato corregido y la propuesta de promoción controlada a `main` como operación posterior y separada.
```

## Anexo B — Decisión autoral D-CHK, texto literal

Instrucción «GeoCeDG — Decisión autoral D-CHK», 2026-12-01, tal como se recibió (SHA-256 del texto `22c056e8b2005499c333164ae5e20aecc46aa1025ff2ba5a700a3c5353e61436`):

```text
GeoCeDG — Decisión autoral D-CHK
APRUEBO LAS DOS CORRECCIONES PROPUESTAS.
1. Infraestructura Checkstyle
Autorizo aumentar a `1g` el `maxHeapSize` de `checkstyleTest`, exclusivamente en `source/desktop/desktop/build.gradle.kts`.
Autorizo actualizar el pin correspondiente de `workspace.profile-authority` en `geocedg/specs/operations/verification-static-contracts.json`, utilizando la identidad real del fichero modificado y el procedimiento canónico.
Actualizar también `docs/upstream/modified-files.yml` con la justificación D-CHK.
No modificar las reglas Checkstyle, excluir ficheros ni alterar los demás módulos.
2. Aviso de estilo en código productivo
Elijo la opción (a): dividir la línea 1026 de `GeoCeDGDocumentInsertion.java`, conservando exactamente la expresión, su evaluación y su comportamiento.
Verificar que el cambio es exclusivamente de formato. Si `javap` presenta diferencias de números de línea, distinguirlas de cualquier cambio en las instrucciones ejecutables.
No reabrir el smoke autoral si no hay modificación semántica.
3. Verificación y cierre correctivo

* Conservar el commit `d0150ea42f3ed12e60bfccd7ec9934283166d8d6`, que corrige los 20 avisos de las pruebas.
* Aplicar los cambios mínimos autorizados en un descendiente de la rama actual.
* Ejecutar `checkstyleTest` con el productor canónico, comprobando que finaliza sin `OutOfMemoryError`.
* Ejecutar STATIC, PHASE e INTEGRATION sobre el candidato corregido y las verificaciones adicionales exigibles por el clasificador real.
* Comprobar que el nuevo pin es coherente y que no se han ocultado diagnósticos.
* Registrar causa, solución, evidencias, commit y árbol en un documento correctivo posterior al cierre DXF-BATCH.

Si aparece otro problema material, detenerse y documentarlo; no introducir correcciones adicionales ajenas a D-CHK.
4. Límites
No ejecutar FINAL, realizar push, promocionar a `main`, modificar la versión 1.2.2 ni iniciar G9B.
Una vez completada D-CHK, entregar el candidato exacto y el plan de promoción controlada a `main`, como operación separada que requerirá autorización.
Esta decisión no altera el cierre autoral de DXF-BATCH ni sus deudas aceptadas.
```
