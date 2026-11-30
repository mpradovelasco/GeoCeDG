# PRE-G9B-MAINT-A-DXF-BATCH — O1-B: verificación del archivo de recuperación en una JVM separada

| Campo | Valor |
|---|---|
| Estado | Incremento focal O1-B autorizado por el autor el 2026-11-30 (texto literal en el anexo A), implementado como corrección de I0 (I0-R4). Resultado técnico; **no** es una aprobación del autor (`selfApproved=false`) |
| Candidato I0-R4 | **`adb9c8ae9f79af8a20aec21921f94172d2b89258`** (árbol **`9cecff611b39931672a522bd7629fa25d3c9bb6d`**): código, pruebas y registro upstream tras tres rondas de revisión. Congelaciones sucesivas: `a69d7722` (árbol `bf8724d4`), primera; `7094cbf4` (árbol `1d8ff527`), segunda ronda; `adb9c8ae`, tercera. Este registro y la reconciliación normativa van en el commit siguiente |
| Base | `9d78e3521e7ab5c9c55b9b1168b84d81542d3777` (registro I0-R3, propuesta O1 y registro O9), rama `phase/pre-g9b-maint-a-dxf-batch` |
| Verificación | STATIC con el árbol limpio sobre cada congelación, todas `ACCEPTED`/`COMPLETE` con sólo los diagnósticos permanentes (gobernanza `FINDING`, consistencia histórica `UNAVAILABLE`) y `result_hash` recalculado y coincidente: **`adb9c8ae`: `verification-1e717b10fc504e03bc5aceec7aa018ee`, `41b1a15f0f03d7f4431f82ba53dabb61b291e240c1f0c77fb32ddbaaea4ec7e9`**; `7094cbf4`: `verification-77728fcdc4b343c994c3ee3a31ba2bdf`, `18dd5acb313161bc3824fb07886b4b8f586b84f9fb2697fcd42e5461c6ffcaa6`; `a69d7722`: `verification-46684c01bfb8472d9c0278bd0f5cbe18`, `2814a9575847c56beb20f2e657218669d887aa34b007d43f1da24f1553209527`. Copias en `artifacts/agent/dxf-batch-i0-r4-static-<sha>/` || Evidencia | `artifacts/agent/dxf-batch-o1b-evidence/` de la copia principal (no versionada), 721 ficheros, `SHA256SUMS` `231775f18d398d8d2d28cc45876e5817bc944aaff8d308335d6c36732b9d7179`: decisión literal, mediciones, resultados de las regresiones, sondas y manifiestos de las app-images |

## 1. Alcance autorizado y resultado

| # | Punto de la decisión | Resultado | § |
|---|---|---|---|
| 1 | Ejecutor auxiliar que reutiliza el lector y la validación nativa existentes | `GeoCeDGRecoveryVerifier` ejecuta `DocumentArchivePreflight.validate` —la misma validación que Insertar archivo y la versión anterior— con la configuración de verificación construida por el mismo método que en el proceso vivo (`AppGeoCeDG.documentPreflightConfig`). No hay un segundo lector ni una comprobación estructural | 2 |
| 2 | Captura en el proceso principal, verificación en la JVM auxiliar antes de mutar | el archivo se escribe con el escritor nativo en un suceso del hilo de eventos (`recovery.write`) y la JVM separada lo verifica antes de `E_begin` | 2.3 |
| 3 | Protocolo con identificador de operación, digest, resultado tipado y validación estricta | `geocedg-recovery-verify/1`: solicitud y respuesta JSON con conjunto exacto de claves, operación, SHA-256 y resultado tipado coherente con el código de salida | 2.2 |
| 4 | Interfaz responsive y Cancelar durante la verificación | el hilo de eventos queda libre; el diálogo muestra «Preparing the recovery copy…» con Cancelar activo; en ventana real, sobre `adb9c8ae`, la latencia máxima fue de 69 ms y Cancelar terminó la verificación en 18 ms | 4, 5.3 |
| 5 | Terminación anormal, error de protocolo, memoria insuficiente y cancelación como fallos seguros | todos rechazan (`BATCH_RECOVERY_SNAPSHOT_FAILED`) o cancelan el lote antes de toda mutación; el árbol de procesos y el directorio privado no sobreviven a la verificación | 4 |
| 6 | Ningún estado global del proceso principal cambia | comprobado en nivel D y W, con un control que demuestra que la misma carga en el proceso vivo sí avanza el índice de color | 3 |
| 7 | Memoria agregada, arranque, validación y coste de Cancelar medidos | en desarrollo y con el lanzador empaquetado, con documentos de unos 640, 3 200 y 13 400 objetos | 5 |
| 8 | Demostración en desarrollo y caracterización en el runtime empaquetado de Windows | funciona en los dos; el empaquetado no necesita ningún cambio | 5, 6 |
| 9 | Impacto mínimo en el contrato, la ADR 0046 y el empaquetado | contrato revisión 12, ADR 0046 decisiones 1 y 9, nueva sección del contrato de empaquetado, BT-71…BT-74 | 7 |
| 10 | Pruebas focales, prueba real de Desktop y revisión independiente | `GeoCeDGRecoveryVerifierTest` (D, 12 pruebas), `GeoCeDGDxfBatchO1WindowTest` (W), I0 y W de I0, regresión completa; tres rondas de revisión independiente, sin hallazgos materiales | 8, 9 |

Las condiciones de detención (aislamiento, integridad del protocolo, cancelación segura, viabilidad
con los recursos disponibles) se han demostrado; no se ha detenido el incremento.

## 2. Diseño

### 2.1 Lanzamiento

- **Punto de entrada.** `GeoCeDG.main` despacha el primer argumento interno
  `--recovery-archive-verifier` antes que cualquier otro, antes de que existan preferencias,
  perfiles o marcos. Es el mismo patrón que el trabajador de inspección experta y el diagnóstico
  Classic.
- **Empaquetado.** El proceso vivo arranca el lanzador indicado por `jpackage.app-path` con el
  despacho y el directorio privado. El montón máximo y el directorio temporal van en
  `JAVA_TOOL_OPTIONS`; las variables Java heredadas se eliminan. El runtime empaquetado no tiene
  `java.exe`.
- **Desarrollo.** Arranca `javaw.exe` del runtime actual con un fichero de argumentos, porque la
  ruta de clases supera la longitud de la línea de órdenes de Windows. El fichero se escribe en la
  codificación nativa con la que lo lee el lanzador; una ruta que no se pueda codificar es un fallo
  de arranque. La clase principal es `GeoCeDG`, con el mismo despacho.
- **Montón.** El de la JVM separada es el montón máximo del proceso vivo; sin límite si el del
  proceso vivo no lo tiene.

### 2.2 Protocolo `geocedg-recovery-verify/1`

- **Directorio privado.** `geocedg-recovery-*`, creado en el temporal del usuario; contiene
  `archive.cedg`, `request.json` y, al final, `response.json`. Los dos primeros se escriben con
  `CREATE_NEW`.
- **Solicitud.** Claves exactas:
  - `protocol`, `operationId` (`[A-Za-z0-9._-]{1,128}`; el lote usa su testigo más un UUID);
  - `archiveSha256` (64 hexadecimales en minúscula);
  - `archiveBytes` (positivo, sin otro límite que el de un vector de bytes);
  - `locusV2CreationEnabled`, `extendedDxfEnabled`, `maxReferences` y `maxValues` (la
    configuración de verificación del proceso vivo);
  - `ownerPid` y `ownerStartMillis`: el proceso vivo, con su instante de arranque para no
    confundirlo con otro proceso que reutilice el identificador.
- **Comprobación en la JVM separada.** Compara el tamaño del archivo y su SHA-256 con la solicitud.
  Si no coinciden, responde `ARCHIVE_MISMATCH` sin cargarlo; el digest de la solicitud va en la
  respuesta y lo leído va en `detail`.
- **Respuesta.** Claves exactas:
  - `protocol`, `operationId` y `archiveSha256` (los de la solicitud);
  - `result`: `VALID`, `INVALID`, `OUT_OF_MEMORY` o `ARCHIVE_MISMATCH`;
  - `documentId`;
  - `detail`: ASCII imprimible, ≤ 512 caracteres;
  - `startupMillis`, `verifyMillis` y `heapPeakBytes`.

  Se escribe aparte y se mueve de forma atómica: o está completa o no existe.
- **Códigos de salida:**
  - 0 si respondió;
  - 87 si se quedó sin memoria, con o sin respuesta, lo que equivale a `OUT_OF_MEMORY`. Es un
    código distinto de los del lanzador de Java y del `abort()` nativo, que es 3;
  - 2 si no pudo responder, o si terminó con el proceso vivo o con su anfitrión (§2.4).

  La JVM separada termina con `halt`: ningún gancho de cierre ni hilo pendiente la mantiene viva.
  Ante un fallo nativo no hay volcado de memoria (`-XX:-CreateCoredumpOnCrash`), que contendría el
  documento. Los registros de fallo y de reproducción (`-XX:ErrorFile`, `-XX:ReplayDataFile`)
  quedan en el directorio privado, no en el directorio de trabajo del usuario.
- **Lectura estricta en ambos lados.** Un lector propio de objetos JSON planos sustituye al
  analizador heredado, que admitía claves duplicadas, valores sin comillas y otros separadores.
  Exige:
  - UTF-8 válido y un tamaño máximo de 64 KiB;
  - sólo valores de cadena, entero no negativo sin cero inicial, booleano y nulo;
  - sin claves duplicadas y sin más separadores que `:` y `,`;
  - sin caracteres de control (escapados o no) ni sustitutos sin pareja en las cadenas, y sólo
    escapes válidos;
  - el `detail` de la respuesta, en ASCII imprimible;
  - nada tras el objeto, incluido un NUL;
  - el conjunto exacto de claves y los tipos exactos.
- **Comprobaciones del proceso vivo.** La respuesta debe repetir protocolo, operación y digest, y su
  resultado debe ser coherente con el código de salida.

### 2.3 Integración en la transacción

1. Al final del paso 5, en un suceso del hilo de eventos, `writeRecovery` escribe el archivo con el
   escritor nativo y fija la identidad viva, el fichero y el estado guardado (`recovery.write`).
2. El controlador muestra el progreso «Preparing the recovery copy…» con Cancelar activo y lanza la
   verificación en un hilo de trabajo (`dxf-batch-recovery-verification`). `verify` se niega a
   ejecutarse en el hilo de eventos.
3. El resultado vuelve al hilo de eventos con el testigo de la transacción (`recovery.verify`):
   - **Cancelar** termina el lote como `CANCELLED`;
   - **`VALID`** sólo se acepta (`acceptRecovery`) si la identidad del documento que informa la JVM
     separada es la identidad viva y los bytes siguen teniendo el digest de la solicitud; ese digest
     se recalcula en el hilo de trabajo, sólo para un `VALID`, para no retrasar Cancelar. Entonces
     el archivo pasa a ser la instantánea de recuperación verificada;
   - **cualquier otro resultado** rechaza el lote con `BATCH_RECOVERY_SNAPSHOT_FAILED`.

   El resultado se atiende una sola vez, aunque llegue dos veces.
4. **Errores del propio hilo de trabajo:**
   - una excepción del hilo de trabajo cuenta como fallo de arranque;
   - un error de la JVM viva rechaza el lote antes de mutar: `BATCH_RESOURCE_EXHAUSTED` si es falta
     de recursos, `BATCH_INTERNAL_ERROR` en otro caso;
   - si publicar el resultado en el hilo de eventos falla, se reintenta, para que el lote llegue a
     su estado final y libere la guarda;
   - si el hilo terminó sin publicar nada, Cancelar termina el lote como `CANCELLED`, sin mutar.
     Si el hilo aún vive al pulsar Cancelar, la comprobación se repite cada 250 ms hasta que llega
     el resultado o el hilo termina.
5. `E_begin` sigue comprobando la frescura: el archivo debe coincidir aún con el documento. Un
   cambio del documento durante la verificación, que ahora dura segundos, se rechaza ahí con
   `BATCH_DOCUMENT_CHANGED`.

### 2.4 Vida del verificador y del directorio privado

- **Con la llamada.** Cancelar o cualquier fin de la espera termina el árbol de procesos: primero
  los descendientes, después el proceso lanzado. El directorio se borra al volver, con hasta cinco
  intentos separados 100 ms (un antivirus o un indexador puede retener un fichero un instante). Si
  el proceso no terminó aún, se borra en cuanto termine.
- **Sin el proceso vivo.** Al arrancar, el verificador comprueba que el proceso vivo de la
  solicitud existe y es el mismo (identificador e instante de arranque), y vigila su fin. Si el
  proceso vivo ya no existe o termina, el verificador borra el directorio privado, que ya nadie más
  borraría, y termina sin responder.
- **Sin su anfitrión.** El verificador vigila también a su proceso padre. Con el lanzador
  empaquetado es el proceso que aloja la JVM. Si el padre termina, o ya había terminado al
  arrancar, el verificador termina; borra el directorio sólo si tampoco vive el proceso vivo. Esto
  cierra la carrera de un descendiente creado justo después de que `endTree` enumerara el árbol.
- **Directorios abandonados.** El nombre del directorio privado lleva el proceso vivo:
  `geocedg-recovery-<pid>-<arranque>-…`. Un barrido en un hilo aparte, al arrancar GeoCeDG y al
  empezar cada verificación, borra:
  - los directorios simples cuyo nombre designa un proceso que ya no vive. El instante de
    arranque se compara con 1 s de tolerancia;
  - los directorios simples de este mismo proceso que ya no están en uso, es decir, los que no se
    pudieron borrar al terminar su verificación. El directorio se crea y se registra como en uso
    bajo un mismo cerrojo, que el barrido también toma;
  - los directorios simples sin proceso designado, si tienen más de un día.

  Nunca toca un fichero, un enlace, una unión (*junction*) ni el directorio de un GeoCeDG vivo,
  sea cual sea su versión. El borrado recorre el árbol sin entrar en enlaces ni uniones: los
  elimina como tales, también si están rotos o no se pueden listar. El barrido no retrasa Cancelar.

Insertar archivo mantiene su captura en el proceso vivo, sin cambios (`GeoCeDGRecoverySnapshot.capture`).
La restauración tras un Cancel o un fallo sigue siendo la recarga nativa del documento previo con el
aislamiento de G1 (§12.8, §12.12): O1-B no la cambia.

## 3. Aislamiento del proceso principal (punto 6)

`GeoCeDGRecoveryVerifierTest.globalState()` captura el estado global del proceso vivo:

- el siguiente color automático de cada esquema;
- la identidad del registrador;
- el archivo de preferencias (`PROPERTY_FILEPATH`);
- las propiedades del sistema;
- los marcos visualizables y el número de `GeoGebraFrame`.

| Prueba | Resultado |
|---|---|
| D: verificación separada de un documento con dos funciones de color automático | `VALID` con el digest y la identidad del archivo; estado global idéntico antes y después |
| D: control con la misma carga en el proceso vivo | el índice de color avanza (se restaura después); demuestra que la comprobación detecta el efecto |
| D: lote completo y lotes rechazados o cancelados | estado global idéntico en todos |
| W: ventana real, lote cancelado durante la verificación y lote completado | estado global idéntico tras el Cancel; índice de color sin cambios tras el lote completo |

La compensación del índice de color de §12.12 G1 ya no se aplica a la verificación: la carga no ocurre
en el proceso vivo.

## 4. Fallos seguros y Cancelar (punto 5)

Entradas falsas de la JVM separada (`GeoCeDGRecoveryVerifierFakes`), cada una con el lanzamiento real
por el runtime actual:

| Desviación | Resultado en el proceso vivo |
|---|---|
| sin respuesta, salida 0 | `PROTOCOL_ERROR` |
| terminación anormal (salida distinta de 0 y de 87, sin respuesta) | `ABNORMAL_EXIT` |
| respuesta que no es JSON | `PROTOCOL_ERROR` |
| otra operación | `PROTOCOL_ERROR` |
| otro digest | `PROTOCOL_ERROR` |
| clave fuera del protocolo | `PROTOCOL_ERROR` |
| datos tras el objeto | `PROTOCOL_ERROR` |
| `result` repetido: `INVALID` y después `VALID` | `PROTOCOL_ERROR` |
| `VALID` sin comillas | `PROTOCOL_ERROR` |
| NUL y otro objeto tras la respuesta | `PROTOCOL_ERROR` |
| número escrito como cadena | `PROTOCOL_ERROR` |
| `detail` fuera del ASCII imprimible | `PROTOCOL_ERROR` |
| `VALID` con código de salida de error | `PROTOCOL_ERROR` |
| archivo rechazado por la carga nativa | `INVALID` |
| carga sin memoria en el verificador del producto (respuesta y salida 87) | `OUT_OF_MEMORY` |
| salida 87 sin respuesta | `OUT_OF_MEMORY` |
| no se puede arrancar | `LAUNCH_FAILED` |
| JVM con 8 MiB de montón, que no llega a arrancar | `ABNORMAL_EXIT` u `OUT_OF_MEMORY`; nunca `VALID` |

- **Otros bytes que los de la solicitud.** El verificador del producto recibe otro digest u otra
  longitud; responde `ARCHIVE_MISMATCH` sin cargar, y el proceso vivo lo clasifica como
  `PROTOCOL_ERROR`.
- **Lector estricto** (`theProtocolIsReadStrictly`): una solicitud correcta se lee igual que se
  escribió; se rechazan 28 variantes incorrectas y un mensaje con UTF-8 inválido, entre ellas:
  - clave duplicada, valor sin comillas, `=` o `;` como separador;
  - comillas simples, comentario, objeto o lista anidados;
  - números con cero inicial, negativos, decimales, exponentes o fuera de rango;
  - tipo distinto, clave ausente o sobrante;
  - carácter de control, escape inválido;
  - en lectura directa, un control escapado (`\u0001`), un sustituto sin pareja o un DEL; un par
    sustituto escapado sí se acepta;
  - otro protocolo, identificador de proceso 0;
  - mensaje incompleto o vacío, datos tras el objeto, UTF-8 inválido.
- **En el lote** (`theBatchNeverMutatesWithoutAVerifiedArchive`) acaban en `REFUSED` con
  `BATCH_RECOVERY_SNAPSHOT_FAILED`:
  - terminación anormal;
  - otro digest;
  - archivo rechazado;
  - `VALID` de otro documento;
  - carga sin memoria;
  - fallo de arranque;
  - una excepción del hilo de trabajo (fallo de arranque);
  - un error del hilo de trabajo, que se rechaza con `BATCH_RESOURCE_EXHAUSTED`.
- **Cancelar** se pulsa cuando el verificador ya está en marcha, y el lote termina en `CANCELLED`.
- **En todos los casos del lote:**
  - el estado documental completo es el previo (diferencia vacía);
  - el estado global no cambia;
  - ningún proceso verificador sigue vivo;
  - no queda ningún directorio `geocedg-recovery-*` nuevo.
- **Árbol de procesos.** Cancelar termina el árbol completo. Un verificador que aloja su JVM en un
  segundo proceso, como el lanzador empaquetado, deja el proceso alojado muerto al volver.
- **Fin del verificador sin Cancelar** (`theVerifierNeverOutlivesTheLiveProcessOrItsHost`):
  - el verificador del producto, con un proceso vivo ya terminado, borra el directorio y sale con
    el código 2;
  - un verificador que vigila como el del producto y cuyo proceso vivo termina durante la espera
    hace lo mismo;
  - si se termina sólo su anfitrión, el verificador alojado termina por sí solo y deja el directorio
    al proceso vivo, que sigue existiendo.
- **Barrido de directorios abandonados** (`theSweepRemovesOnlyAbandonedDirectories`). Borra:
  - el directorio de un proceso terminado;
  - un directorio sin proceso nombrado de 25 horas.

  Conserva:
  - los de otro proceso vivo y de este proceso;
  - uno sin proceso nombrado reciente;
  - un fichero con nombre de directorio abandonado;
  - una unión con ese nombre.

  Al borrar un directorio con una unión dentro, el destino de la unión queda intacto.
- **Frescura** (`aDocumentChangedDuringTheVerificationIsRefusedAtTheBegin`): si el documento cambia
  durante la verificación, el archivo previo se verifica (`VALID`) pero `E_begin` rechaza el lote con
  `BATCH_DOCUMENT_CHANGED` y no muta nada.
- **Sin límite de tiempo.** Cancelar es la forma de terminar la espera.

## 5. Mediciones (punto 7)

`O1BMeasurementProbeTest` (sonda del bloc de notas):

- documento formado por lotes DXF reales;
- proceso vivo con montón máximo de 3 GiB, que la JVM separada hereda;
- tres repeticiones de cada tamaño; se da la mediana y, entre paréntesis, el intervalo;
- código del candidato `7094cbf4` y app-image construida desde él (§6). Una primera serie con el
  código anterior a la segunda revisión dio las mismas verificaciones, con 0,2–0,35 s menos de
  sobrecoste total (ver la columna «Total»).

Columnas:

- **Arranque**: desde el inicio de la JVM separada hasta su entrada.
- **Verificación**: la carga nativa.
- **Total**: desde el lanzamiento hasta la lectura de la respuesta. Lo que no es arranque ni
  verificación, 0,55–0,74 s, se reparte así:
  - la creación del proceso y la inicialización de la JVM;
  - la consulta del proceso vivo y del anfitrión (§2.4), unos 0,2–0,35 s;
  - la lectura del archivo, la respuesta y la salida.
- **Montón**: suma de los picos de los pools de montón que informa la JVM separada. Con G1 crece con
  el montón máximo, así que no mide la memoria que necesita la carga, sino lo que ocupó con ese
  máximo.
- **Conjunto de trabajo**: pico de la suma de los conjuntos de trabajo del proceso lanzado y de sus
  descendientes, muestreados con `tasklist` cada 100 ms; es una cota inferior del pico real.
- **Montón vivo**: el usado por el proceso vivo.

### 5.1 Desarrollo (runtime actual)

| Objetos | Archivo | Total | Arranque | Verificación | Pico de montón | Conjunto de trabajo | Montón vivo |
|---|---|---|---|---|---|---|---|
| 642 | 39 KiB | 2,68 s (2,66–2,71) | 59 ms (56–59) | 1,92 s (1,88–1,95) | 59 MiB (47–63) | 257 MiB (236–259) | 35 MiB |
| 3 202 | 182 KiB | 5,74 s (5,72–5,77) | 56 ms (55–57) | 4,95 s (4,95–4,95) | 213 MiB (211–214) | 452 MiB (450–467) | 62 MiB |
| 13 442 | 750 KiB | 20,6 s (20,6–20,6) | 57 ms (55–57) | 19,8 s (19,8–19,9) | 316 MiB (312–316) | 504 MiB (502–505) | 171 MiB |

Cancelar al cabo de 1 s: 15–16 ms desde que se observa hasta que termina el árbol (un proceso);
ningún proceso vivo después.

### 5.2 Lanzador empaquetado (`GeoCeDG.exe` de una app-image local, §6)

| Objetos | Archivo | Total | Arranque | Verificación | Pico de montón | Conjunto de trabajo | Montón vivo |
|---|---|---|---|---|---|---|---|
| 642 | 40 KiB | 2,45 s (2,43–2,54) | 67 ms (66–71) | 1,83 s (1,81–1,89) | 55 MiB (55–98) | 237 MiB (227–265) | 35 MiB |
| 3 202 | 182 KiB | 5,43 s (5,35–5,47) | 64 ms (64–67) | 4,82 s (4,72–4,84) | 210 MiB (207–216) | 395 MiB (386–409) | 62 MiB |
| 13 442 | 750 KiB | 20,3 s (19,9–20,4) | 66 ms (64–67) | 19,7 s (19,2–19,7) | 325 MiB (324–328) | 494 MiB (489–514) | 171 MiB |

Cancelar al cabo de 1 s: 15–21 ms; el árbol tiene dos procesos (el lanzador y su JVM) y ninguno
sigue vivo después.

Con el candidato final `adb9c8ae`, que añade las opciones de fallo de la tercera ronda a
`JAVA_TOOL_OPTIONS`, la misma medición empaquetada da los mismos valores:

- total 2,42–2,48 s, 5,38–5,42 s y 20,3–20,4 s;
- verificación 1,81–1,84 s, 4,76–4,79 s y 19,6–19,8 s;
- Cancelar en 24–27 ms, con un árbol de dos procesos y nada vivo después.
### 5.3 Ventana real (`GeoCeDGDxfBatchO1WindowTest`, desarrollo, regresión completa sobre `adb9c8ae`)

Ventana real en un proceso hijo, documento previo de 2 562 objetos (un lote previo de 256 entidades).
Las latencias se miden desde justo antes de escribir el archivo de recuperación.

| Escenario | Resultado |
|---|---|
| Lote cancelado con el botón Cancelar del diálogo real, 300 ms después de que exista el proceso verificador | `CANCELLED` «during the verification»; Cancelar terminó el árbol en 18 ms; 32 muestras de latencia del hilo de eventos, máximo 69 ms; construcción y estado global sin cambios |
| Lote completado (16 entidades) | `VALID`; total 4,1 s, arranque 57 ms, verificación 3,4 s, suma de picos de montón 206 MiB; `recovery.write` 22,5 ms; 401 muestras de latencia hasta el final del lote, máximo 108 ms; índice de color sin cambios |

Las ejecuciones anteriores dieron valores del mismo orden:

- `a69d7722`: Cancelar 16 ms, latencias máximas 62 y 107 ms;
- `7094cbf4`: Cancelar 17 ms, latencias máximas 56 y 104 ms.
### 5.4 Lectura

- **Arranque.** Es pequeño: 55–70 ms hasta la entrada y 0,55–0,75 s de sobrecoste total, frente a
  los 1–2 s que estimaba la propuesta.
- **Verificación.** Es más lenta que en el proceso vivo, porque la JVM separada empieza en frío: con
  13 400 objetos tarda unos 20 s, frente a 15,1–16,5 s en la caracterización O1 §2; con 640 objetos,
  1,8–1,9 s frente a 0,5 s.
- **Efecto en la interfaz.** Ese tiempo ya no bloquea la interfaz: es cancelable en todo momento y
  la latencia del hilo de eventos se mantiene por debajo del criterio de 250 ms.
- **Memoria agregada.** La verificación de 13 400 objetos suma unos 0,5 GiB de conjunto de trabajo
  del verificador al proceso vivo, cuyo montón usado era de 171 MiB. El pico de la carga, que antes
  ocurría en el montón vivo, ahora está en el verificador (§7, `M̂`).
- **Montón del verificador en el producto.** El lanzador empaquetado no fija `-Xmx`, así que el
  montón máximo del proceso vivo es el predeterminado de la JVM, y el verificador recibe el mismo.

## 6. Empaquetado (punto 8)

- **App-image.** `tools/release/build-windows-package.ps1 -Target AppImage` construyó, con salida 0,
  una app-image local `INTERNAL`:
  - del candidato final `adb9c8ae`, en `artifacts/packaging/o1b-appimage-adb9c8ae/` de la copia de
    trabajo;
  - de `7094cbf4`, en `artifacts/packaging/o1b-appimage-7094cbf4/`;
  - antes, del árbol de trabajo previo a la segunda revisión, en `artifacts/packaging/o1b-appimage/`.

  Ninguna está versionada ni es una release, y no se publican. Con la del candidato final funcionan
  dentro de `JAVA_TOOL_OPTIONS` las opciones `-XX:-CreateCoredumpOnCrash`, `-XX:ErrorFile` y
  `-XX:ReplayDataFile`.
- **Sin cambios de empaquetado.** No se necesita ningún ejecutable, `.cfg`, lanzador, módulo `jlink`,
  opción JVM ni entrada nueva.
- **Comprobaciones:**
  - `runtime/bin` no tiene `java.exe`, por eso se usa el lanzador;
  - el `.cfg` no fija `-Xmx`, y `JAVA_TOOL_OPTIONS` aplica el montón y el temporal a la JVM del
    lanzador;
  - el despacho llega a `GeoCeDG.main`;
  - el lanzador aloja la JVM en un segundo proceso, por eso Cancelar termina el árbol completo.
- **Medición.** Con `-Ds6.packaged=<GeoCeDG.exe>` la sonda usa el lanzamiento del producto tal como
  lo haría el proceso empaquetado (§5.2).

## 7. Impacto en el contrato, la ADR y el empaquetado (punto 9)

- **Contrato `cedg-dxf-batch-import/v1`, revisión 12.** Cambia sólo:
  - §11, la causa de `BATCH_RECOVERY_SNAPSHOT_FAILED`;
  - §12.4, el archivo de recuperación: lanzamiento, protocolo, fallos, Cancelar y coste medido;
  - §12.5 paso 1;
  - §12.9: la escritura sigue siendo un suceso acotado sin Cancelar; la verificación es cancelable;
    el refresco posterior al LP es una serie de porciones (S6);
  - §12.12 G1: la verificación ya no es una carga del proceso vivo;
  - §15.2 `M̂`: el pico de la verificación pertenece al verificador.
  La misma revisión recoge en la cabecera e historia la decisión S6 ya integrada en I0-R3.
- **ADR 0046.** Decisiones 1 y 9 y nota de la revisión 12; la decisión de un único paso de Undo no
  cambia.
- **`geocedg/specs/packaging/windows-packaging.md`.** Nueva sección «Separate JVMs started by the
  runtime»: los tres despachos internos y el hecho de que no requieren cambios de empaquetado.
- **Matriz de validación** (revisión 11):
  - BT-71, aislamiento;
  - BT-72, protocolo;
  - BT-73, Cancelar, fin del verificador y directorios abandonados;
  - BT-74, respuesta y recursos;
  - BT-75, frescura en `E_begin` tras la verificación.
- **`docs/upstream/modified-files.yml`.**
  - Nuevos: `GeoCeDGRecoveryVerifier.java` y sus tres ficheros de prueba.
  - Propósitos ampliados: `GeoCeDG.java`, `AppGeoCeDG.java`, `GeoCeDGRecoverySnapshot.java`, la
    transacción, el controlador y las dos pruebas I0 con el evento renombrado.

## 8. Pruebas

| Ejecución | Árbol | Resultado |
|---|---|---|
| `GeoCeDGRecoveryVerifierTest` (D, 12 pruebas), `GeoCeDGDxfBatchI0Test` (24), `GeoCeDGDxfBatchO1WindowTest` (W) y checkstyle | contenido de `adb9c8ae`, antes de congelarlo | 12/12, 24/24, W pasa; ningún aviso en los ficheros O1-B (los de `AppGeoCeDG.java`, la transacción y la prueba I0 son anteriores) |
| Suites focales amplias: lote DXF (I0, S6 D y W, W de I0, O1 W), Protocolo, presentación, ciclo de vida del documento, registro de acciones, Classic y escáner DXF0, Insertar archivo, portapapeles, transporte de disposiciones, inspección experta (18 clases) | árbol de trabajo antes de `a69d7722` | 236 pruebas, 0 fallos |
| **Suite GeoCeDG de Desktop completa** (`org.geocedg.desktop.*`, 228 clases) y checkstyle | **`adb9c8ae`** | **1768 pruebas, 2 fallos ajenos a O1-B y ya conocidos** (ver el detalle bajo la tabla) |
| Ídem | `7094cbf4` | 1768 pruebas, los mismos 2 fallos |
| Ídem | `a69d7722` | 1767 pruebas, los mismos 2 fallos |
| Mediciones de desarrollo y empaquetadas | `7094cbf4` y `adb9c8ae` (empaquetada) | §5 |

Los dos fallos ajenos:

- `G9U1Revision3AlgebraEditingDiagnostic` necesita el fichero de humo del autor
  `artifacts/smoke-test-g9u1/Revision3.cedg`, que no está en esta copia;
- `PreG9BCu2AuthorModelConsumerTest` es el fallo previo de la costura `e_2`, que también falla en la
  base.

En todas las ejecuciones completas, los únicos ficheros sin confirmar eran los cinco documentos
Markdown del commit de documentación.
## 9. Revisión independiente

**Primera ronda.** Revisor independiente: un agente nuevo, sólo lectura, que no ejecutó nada,
sobre el árbol de trabajo O1-B antes de congelarlo. Resultado: ningún hallazgo material, 3
significativos y 9 menores. Confirmó como correctos:

- el despacho;
- la misma configuración en los dos procesos y la ausencia de un segundo lector;
- la aceptación;
- Cancelar;
- el reparto entre hilos;
- el entorno de la JVM separada;
- Insertar archivo sin cambios;
- las pruebas de aislamiento del color.

| Hallazgo | Corrección | Prueba |
|---|---|---|
| S1. El analizador JSON heredado no es estricto: admite claves duplicadas, valores sin comillas, `=` y `;`, y un NUL pasa por fin de mensaje | lector propio de objetos JSON planos (§2.2) y escritor propio | `theProtocolIsReadStrictly`; fakes `DuplicateKey`, `Unquoted`, `NulTrailing`, `QuotedNumber` |
| S2. El verificador y el directorio pueden sobrevivir: si muere el proceso vivo, si falla el borrado, o por la carrera de un descendiente | vigilancia del proceso vivo y del anfitrión, barrido de directorios abandonados, reintentos de borrado (§2.4) | `theVerifierNeverOutlivesTheLiveProcessOrItsHost`; en el lote, ningún proceso ni directorio restante |
| S3. Sin prueba de la frescura de `E_begin`, cuyo hueco ahora dura segundos | — (el código ya era correcto) | `aDocumentChangedDuringTheVerificationIsRefusedAtTheBegin` |
| M1. Resultados tipados inalcanzables o sin probar | ver el desglose bajo la tabla | `otherBytesThanTheRequestAreNeverVerified`; fakes `OutOfMemory` y `UnansweredOutOfMemory` |
| M2. Errores que escapan de `main` en la JVM separada | todo `Exception` o `Error` termina con un código; salida con `halt` | — |
| M3. El truncado del detalle puede partir un par sustituto | detalle en ASCII imprimible ≤ 512; el `.tmp` previo se borra | — |
| M4. Errores de la JVM viva en el hilo de trabajo; un fallo al publicar deja el lote sin terminar | `Error` → rechazo antes de mutar (`BATCH_RESOURCE_EXHAUSTED` si es de recursos); publicación con reintentos (§2.3) | — |
| M5. `heapPeakBytes` es la suma de picos de pools y crece con `-Xmx` | documentado en el Javadoc, el contrato y §5, junto con el método del conjunto de trabajo | — |
| M6. El fichero de argumentos se escribe en UTF-8, pero el lanzador lo lee en la codificación nativa | escrito en la codificación nativa | el defecto igual del trabajador experto se registra en §10, sin corregir |
| M7. La vinculación con el digest no se comprueba, y el identificador de operación no es único entre procesos | `acceptRecovery` recalcula el digest; identificador con un UUID | — |
| M8. Lagunas de prueba | ver el desglose bajo la tabla | ver el desglose |
| M9. Una interrupción se informa como `CANCELLED`, y el registro O1-B no existía | se mantiene (nada interrumpe el hilo de trabajo); el registro es este documento | — |

**M1, desglose de la corrección:**

- `REQUEST_REJECTED` se elimina;
- `ARCHIVE_MISMATCH` lleva el digest de la solicitud, y el tamaño se compara antes de leer;
- la salida 3 sin respuesta se clasifica como `OUT_OF_MEMORY`, y también la falta de memoria al
  leer la solicitud.

**M8, lagunas y coberturas:**

- **Lote.** Comprueba procesos y directorios, y añade otro documento, falta de memoria y fallo de
  arranque.
- **W.** La ventana de latencia empieza antes de la escritura, y Cancelar se pulsa cuando el
  verificador ya existe como proceso hijo (`verifierRunning`), no tras 1 s.
- **Preferencias del usuario.** Se argumenta sin prueba dedicada: el verificador fija un fichero de
  preferencias portátil y privado antes de cualquier lectura, y con fichero
  `GeoGebraPreferencesD` no usa `java.util.prefs`.

**Segunda ronda.** Otro revisor independiente, nuevo y de sólo lectura, revisó las correcciones
de la primera ronda.

- **Sin hallazgos materiales.** Confirmó como correctos:
  - el lector estricto (claves duplicadas también tras escapes, separadores, literales, números,
    datos tras el objeto, NUL, UTF-8 estricto, conjunto exacto de claves);
  - que la salida del escritor siempre se lee;
  - que los fakes fallan por la razón buscada;
  - la clasificación de cada combinación de respuesta y código de salida;
  - que no se muta sin archivo verificado;
  - la frescura de `E_begin`;
  - que `unexpected()` es seguro antes de `E_begin`;
  - la identidad de procesos en Windows;
  - la carrera entre los dos vigilantes.
- **Un hallazgo significativo y 13 menores**, todos atendidos.

| Hallazgo | Corrección | Prueba |
|---|---|---|
| S1. El barrido de directorios abandonados no tiene prueba | — | `theSweepRemovesOnlyAbandonedDirectories` |
| M2. Si el anfitrión ya había terminado al arrancar, no se vigila | el verificador termina sin responder | — |
| M3. Las uniones (*junctions*) de Windows se recorren al borrar | el barrido ignora enlaces y uniones; el borrado (`walkFileTree`) los elimina sin entrar | prueba del barrido, con uniones |
| M4. Una verificación de otra versión que dure más de 10 minutos pierde su directorio | el nombre del directorio lleva el proceso vivo; sin proceso nombrado, el umbral es de un día | prueba del barrido |
| M5. La salida 3 coincide con el `abort()` nativo, y una falta de memoria fuera de `run` sale con 2 | código 87; `OutOfMemoryError` en `main` también da 87 | fakes de memoria |
| M6. Los registros `hs_err` caen en el directorio de trabajo del usuario | `-XX:ErrorFile` en el directorio privado, en los dos lanzamientos | — |
| M7. Una copia del documento puede quedar en el temporal hasta el siguiente lote | barrido también al arrancar GeoCeDG (`GeoCeDG.main`), en un hilo aparte | — |
| M8. El barrido retrasa Cancelar | el barrido corre en un hilo aparte | — |
| M9. `deliver` puede publicar dos veces | el resultado se atiende una sola vez | — |
| M10. El lote puede quedar colgado si el hilo de trabajo muere sin publicar | Cancelar termina el lote si el hilo ya no vive y no hubo resultado | — |
| M11. El digest se recalcula en el hilo de eventos | se recalcula en el hilo de trabajo | — |
| M12. Pruebas más débiles que lo afirmado | ver el desglose bajo la tabla | ver el desglose |
| M13. El lector es más laxo que el escritor | rechaza controles escapados, sustitutos sin pareja y un `detail` no ASCII | `theProtocolIsReadStrictly`, fake `NonAsciiDetail` |
| M14. La interrupción se restaura antes del `finally`, y el arranque se compara sin tolerancia | la bandera se restaura tras terminar el árbol; tolerancia de 1 s | — |

**M12, desglose:**

- **W.** Exige que Cancelar ocurra «during the verification».
- **Residuos.** Sólo cuentan los directorios de este proceso, ya que otras JVM de prueba comparten
  el temporal.
- **Lote.** Prueba la excepción y el error del hilo de trabajo.
- **PID.** La posible reutilización de PID en las comprobaciones de fin de proceso sólo podría
  dar falsos fallos, no falsos aciertos; se mantiene.

**Tercera ronda.** Un tercer revisor independiente, de sólo lectura, revisó el delta
`a69d7722..7094cbf4`. Resultado: ningún hallazgo material, ningún camino nuevo hacia una mutación
sin archivo verificado, un hallazgo significativo y seis menores. Confirmó como correctos:

- las comillas de `JAVA_TOOL_OPTIONS`;
- el lugar del barrido al arrancar, después de los tres despachos;
- la clasificación del barrido;
- `TreeRemoval` en los casos básicos;
- que no hay camino de mutación;
- la bandera de interrupción;
- el código 87;
- el lector estricto;
- que la prueba del barrido no es vacía.

| Hallazgo | Corrección | Prueba |
|---|---|---|
| S1. Los directorios propios que no se pudieron borrar nunca se barren mientras el proceso vive | registro en uso bajo cerrojo; el barrido borra los propios que no están en uso | prueba del barrido: un sobrante propio se borra; el de una verificación en curso se conserva |
| M1. Una unión rota o que no se puede listar bloquea el borrado | se elimina como enlace en `visitFileFailed` | — |
| M2. La comprobación de Cancelar es demasiado amplia: también salta con el resultado ya en cola | sólo si el hilo no publicó; se repite cada 250 ms mientras vive | — |
| M3. El digest retrasa Cancelar | sólo se calcula para `VALID` | — |
| M4. Restos de un fallo nativo: el volcado en servidores y el fichero de reproducción | `-XX:-CreateCoredumpOnCrash` y `-XX:ReplayDataFile` en el directorio privado | medición empaquetada con estas opciones |
| M5. Pruebas: sin caso del anfitrión ya terminado, una sola tentativa de borrado en el barrido, `waitFor` ausente y nombres no productivos | caso (d) del anfitrión ya terminado; el barrido usa las cinco tentativas; `waitFor`; nombre productivo comprobado en la prueba principal | `theVerifierNeverOutlivesTheLiveProcessOrItsHost` (d), `theSeparateJvmVerifiesTheExactArchiveAndLeavesThisJvmUntouched` |
| M6. Un propietario que el barrido no puede abrir (temporal compartido entre usuarios) se toma por terminado | no se corrige: es un fallo seguro, porque esa verificación falla sin mutar | §10 |

## 10. Riesgos residuales

- **Tiempo total del lote.** El tiempo hasta la confirmación crece con la verificación en frío
  (≈ 20 s con 13 400 objetos). Es cancelable y no bloquea la interfaz.
- **Memoria física.** Mientras dura la verificación conviven dos JVM; el verificador puede usar
  hasta el montón máximo del proceso vivo. `M̂` sigue modelando el montón vivo. La falta de memoria
  del verificador es un rechazo antes de mutar, pero la presión sobre la memoria física del equipo
  no se admite ni se predice.
- **Arranque bloqueado.** Si una política del sistema o un antivirus impide arrancar el lanzador,
  el lote se rechaza (`LAUNCH_FAILED`). Es un fallo seguro, pero impide el lote.
- **Temporal compartido entre usuarios.** Si otro usuario comparte la carpeta temporal y el
  barrido no puede abrir su proceso, borra el directorio de esa verificación. Esa verificación
  falla y no muta nada. El temporal de Windows es por usuario.
- **Diagnóstico de un fallo nativo.** El registro `hs_err` se borra con el directorio privado; un
  `ABNORMAL_EXIT` sólo informa del código de salida.
- **Terminación simultánea.** Si el proceso vivo y el verificador terminan a la vez (apagado del
  equipo, fin del árbol desde el sistema), el directorio privado, con la copia del documento, queda
  en el temporal del usuario hasta la siguiente verificación, que lo borra (§2.4).
- **Observación fuera de alcance.** La ruta de desarrollo del trabajador de inspección experta
  (`GeoCeDGExpertWorker`) escribe su fichero de argumentos en UTF-8, que el lanzador de Windows lee
  en la codificación nativa. Es el mismo defecto que la revisión señaló aquí y que O1-B corrige
  sólo para su verificador. Se registra, sin corregirlo.
- **Lo que O1-B no cambia:**
  - la restauración tras un Cancel o un fallo, y cada Undo y Redo de documentos grandes, siguen
    siendo recargas nativas en el proceso vivo (propuesta O1 §5);
  - O9, el coste de las ediciones con el Protocolo visible, sigue siendo una deuda independiente
    ([registro O9](pre_g9b_maint_a_dxf_batch_o9_protocol_edit_cost_record.md)).

## 11. Estado

- **O1-B está verificado.** Los diez puntos de la decisión se cumplen (§1). El incremento no se
  detuvo: se demostraron el aislamiento, la integridad del protocolo, la cancelación segura y la
  viabilidad con los recursos disponibles. El contrato está reconciliado en su revisión 12, junto
  con la ADR 0046, el contrato de empaquetado y la matriz. No hizo falta ningún cambio de
  empaquetado, y no se creó ni publicó ninguna release.
- **Puerta I0 → I1** (contrato §18.1). Se reevaluó con O1-B y S6 integrados:
  - **cumplidas:**
    - sin defecto de aislamiento demostrado; nada parcial persistido ni consumible;
    - Undo, Redo e identidades coherentes (I0 24/24);
    - la cancelación restaura el estado previo, y las tareas tardías no lo cambian;
    - los efectos fuera del documento están resueltos: la verificación ya no toca el índice de
      color, y la restauración conserva su aislamiento;
    - la interfaz real es usable y cancelable, también durante la verificación;
    - ningún contrato aprobado fuera del alcance tuvo que cambiar: el de empaquetado sólo registra
      un despacho más, como autorizó el autor;
    - el impacto upstream sigue dentro del diseño auditado: O1-B no toca ningún fichero heredado;
    - pruebas focales, STATIC y regresión completa en verde, salvo los dos fallos ajenos;
  - **pendientes**, del registro I0 y no de O1-B:
    - registrar las pruebas de nivel W (`GeoCeDGDxfBatchWindowTest`,
      `GeoCeDGDxfBatchS6WindowTest`, `GeoCeDGDxfBatchO1WindowTest`) en la selección PHASE de
      `PRE-G9B-MAINT-A-DXF-BATCH`, como exige §18.1;
    - la confirmación independiente de que el piloto demuestra el protocolo, sobre ese estado.

  Los dos pasos entran en la autorización condicional vigente.
- **Estado de salida.** I0-R4 está verificado y la puerta I0 → I1 sigue abierta a esos dos pasos.
  **I1 no se ha iniciado.**
- **Se conservan:**
  - O9, como deuda independiente (no se amplió O1-B);
  - versión `1.2.2`;
  - `FINAL = NOT EXECUTED`;
  - `INFRA_UNIT = REJECTED` por el pin preexistente de `assets-manifest.yml`;
  - G9B `DESIGNED — NOT AUTHORIZED`.

  Sin push, promoción a `main`, etiquetas, releases ni paquetes publicados; `selfApproved=false`.
## Anexo A. Decisión del autor (2026-11-30, literal)

> GeoCeDG — Decisión autoral O1
> ADOPTO LA OPCIÓN B: verificación nativa del archivo de recuperación mediante un proceso JVM independiente.
> La motivación es garantizar el aislamiento del estado global del proceso principal, evitando carreras o compensaciones no demostradas sobre `AutoColor` y otros estados compartidos.
> Autorizo un incremento focal O1-B con el siguiente alcance:
>
> 1. Diseñar e implementar un ejecutor auxiliar GeoCeDG que reutilice el lector y la validación nativa existentes, sin duplicar su semántica.
> 2. Capturar el archivo en el proceso principal y verificarlo en la JVM auxiliar antes de cualquier mutación del documento.
> 3. Establecer un protocolo de solicitud y respuesta con identificador de operación, digest del archivo, resultado tipado y validación estricta.
> 4. Mantener la interfaz principal responsive y permitir Cancelar durante la verificación.
> 5. Tratar terminación anormal, error de protocolo, memoria insuficiente y cancelación como fallos seguros, sin modificar el documento.
> 6. Verificar que ningún estado global del proceso principal cambia como consecuencia de la validación auxiliar.
> 7. Medir memoria agregada, tiempo de arranque, tiempo de validación y coste de cancelación.
> 8. Demostrar el funcionamiento en desarrollo y caracterizar la integración necesaria en el runtime empaquetado de Windows.
> 9. Registrar el impacto mínimo sobre el contrato O1, la ADR 0046 y los contratos de packaging afectados.
> 10. Ejecutar pruebas focales y una prueba real de Desktop, con revisión independiente.
>
> No se autoriza rebajar la verificación a una comprobación estructural ni introducir un segundo lector documental.
> Si el ejecutor requiere cambios de packaging, se autorizan los estrictamente necesarios para probar su viabilidad, pero no crear ni publicar una release.
> El incremento debe detenerse si no puede demostrar aislamiento, integridad del protocolo, cancelación segura o viabilidad con los recursos disponibles.
> Una vez verificado O1-B y reconciliado el contrato, continuar con la puerta I0 → I1 conforme a la autorización condicional vigente, siempre que no aparezcan otros bloqueos materiales.
> O9, relativo al coste de las ediciones ordinarias con el Protocolo visible, permanece como deuda independiente. No ampliar O1-B para corregirlo.
> No ejecutar `FINAL`, publicar, cambiar la versión ni iniciar G9B.
