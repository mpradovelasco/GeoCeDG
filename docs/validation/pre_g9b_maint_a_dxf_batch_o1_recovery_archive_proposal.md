# PRE-G9B-MAINT-A-DXF-BATCH — O1: bloqueo del archivo de recuperación

| Campo | Valor |
|---|---|
| Estado | Caracterización y propuesta de corrección mínima pedidas por el autor el 2026-11-30 (texto literal en el anexo A del [registro I0-R3](pre_g9b_maint_a_dxf_batch_i0_r3_s6_integration_record.md)). **Propuesta no implementada**: toda variante que haga cancelable y no bloqueante la preparación modifica el contrato adoptado (§12.4, §12.9, §12.12 G1), lo que requiere una decisión del autor. `selfApproved=false` |
| Candidato | I0-R3 `253ec320b921075022e5932fa3d28f3431cd3b82` (el código del archivo de recuperación es el de I0) |
| Evidencia | `artifacts/agent/dxf-batch-i0-r3-evidence/` (`o1-*`), `SHA256SUMS` `0af152adee951b9affd84a2e438966209bf1237ff8aeb753cfefc9f7c4382fff` |

## 1. Qué bloquea

Al final del paso 5, antes de `E_begin` y de cualquier mutación, la transacción captura el archivo de
recuperación del documento previo (contrato §12.4):
`GeoCeDGRecoverySnapshot.capture`, en **un único suceso del hilo de eventos**, escribe el archivo con
el escritor nativo y lo **verifica con la carga nativa** (`DocumentArchivePreflight.validate`: una
aplicación desechable sin interfaz que carga el documento entero). Lo rodea el aislamiento del índice
de color de §12.12 G1, que exige que la carga ocurra en ese suceso. Mientras dura, la interfaz no
responde y Cancel no puede atenderse. Insertar archivo usa la misma captura
(`GeoCeDGDocumentInsertion`).

## 2. Caracterización

Nivel D (`O1RecoveryCharacterizationProbeTest`), documento creciente formado por lotes DXF reales; mediana de tres
repeticiones:

| Objetos del documento previo | XML | Escritura nativa | Aplicación desechable | **Carga de verificación** | Captura completa |
|---|---|---|---|---|---|
| 641 | 2 ms | 10 ms | 4 ms | **0,5 s** | 0,52 s |
| 3 201 | 7 ms | 23 ms | 3 ms | **2,6 s** | 2,64 s |
| 13 441 | 29 ms | 92 ms | 3 ms | **15,1–16,5 s** | 15,5 s |

Nivel W, con la ventana real (`recovery.capture`): 159 ms con 1 objeto previo, 281 ms con 161,
754 ms con 801, 3,1 s con 3 361, y 9,1–15,9 s con 9 985 puntos.

- **La carga de verificación es el 99 % del coste.** Crece algo más que linealmente, de 0,8 a 1,2 ms
  por objeto.
- **La escritura cuesta unos 0,1 s** con 13 000 objetos.
- **Es el mismo coste que cualquier recarga nativa del documento:** la restauración tras un Cancel,
  y cada Undo y Redo de documentos de ese tamaño (§5).

## 3. Viabilidad medida de una verificación fuera del hilo de eventos

`O1ThreadFeasibilityProbeTest`, documento de 2 563 objetos con dos funciones de color automático:

| Dónde | Duración | Resultado | Hilo de eventos mientras tanto | Índice de color global |
|---|---|---|---|---|
| hilo de eventos (actual) | 3,7–4,0 s | válido | bloqueado 3,7 s | avanza 2 colores (las dos funciones) |
| hilo de trabajo | 3,7 s | válido | atiende unos 650 sucesos, sin latencia apreciable | avanza 2 colores |

La verificación es la misma y libera el hilo de eventos. El obstáculo es el índice de color
automático (`AutoColor`): es un `enum` con un índice mutable, global en la JVM y sin sincronizar.
La carga lo avanza siempre (`GeoElement.setColorVisualStyle`, salvo en modo silencioso o durante una
redefinición). No hay ninguna forma pública de evitarlo en la aplicación desechable. Fuera del hilo
de eventos ya no rige la exclusividad en la que se apoya la compensación de §12.12 G1.

## 4. Opciones

### A. Verificación en un hilo de trabajo, cancelable (recomendada)

- **Escritura.** Sigue en el hilo de eventos, en su propio suceso: unos 0,1 s con 13 000 objetos, los
  mismos bytes de hoy.
- **Verificación.** La misma `DocumentArchivePreflight.validate` sobre esos bytes, en un hilo de
  trabajo (como el cálculo de los pasos 1–3). El controlador pasa a un estado de preparación
  cancelable: el diálogo muestra «Preparando la copia de recuperación…» con Cancel activo y el hilo
  de eventos sigue respondiendo.
- **Cancel.** Termina en `CANCELLED` al momento: no se ha mutado nada. El resultado del hilo de
  trabajo se descarta mediante el testigo de la transacción. La carga no se puede interrumpir:
  termina por su cuenta y retiene su memoria hasta entonces, un pico que ya cuenta `M̂`.
- **Frescura.** Sin cambios: el documento sigue congelado desde la aceptación (guarda y diálogo
  modal), y `E_begin` vuelve a comprobar que el archivo coincide con el documento (XML y UUID frente
  al certificado).
- **Índice de color (G1), sin tocar código heredado.**
  - Mientras dura la verificación, una vista detectora temporal de GeoCeDG se acopla a cada documento
    abierto en la JVM y registra cualquier creación de objetos, que son los únicos consumidores del
    índice (B16).
  - Al terminar, ya en el hilo de eventos, y sólo si no hubo ninguna creación, se compensa como
    hoy: se avanza cada esquema hasta el color que era el siguiente antes de la carga.
  - Si hubo alguna creación, no se compensa y el residuo se informa, como prevé G1.
  - La lectura después de que termine el hilo de trabajo es segura, porque la terminación del hilo
    establece el orden necesario.
- **Requisitos antes de implementarla:**
  - una auditoría del estado estático compartido que toca una carga nativa sin interfaz en otro
    hilo: el cambio de registrador de `Log` dentro de `DocumentArchivePreflight`, las cachés de
    localización y de comandos, y `AutoColor`;
  - pruebas de concurrencia, con ediciones en otros documentos durante la verificación;
  - pruebas W de latencia y de Cancel durante la preparación.
- **Cambios de contrato:**
  - §12.4: la verificación ocurre en un hilo de trabajo, en una fase cancelable;
  - §12.9: la captura sale de la lista de sucesos acotados sin Cancel y sólo queda la escritura;
  - §12.12 G1: compensación con un detector de creaciones en lugar de la exclusividad del suceso.
- **Alcance.** Insertar archivo no cambia, salvo que el autor lo extienda.

### B. Verificación en un proceso aparte del lanzador del producto

- **Mecanismo.** `GeoCeDG.exe --preflight-archive <fichero>`, despachado al inicio de `GeoCeDG.main`
  como ya ocurre con `--classic-diagnostic`.
- **Ventajas.** Aislamiento completo: ningún estado estático compartido y ningún efecto sobre el
  índice de color. Cancel mata el proceso y la interfaz sigue respondiendo.
- **Costes:**
  - arranque de una JVM, unos 1–2 s;
  - un segundo montón de memoria, que `M̂` tendría que contar;
  - un fichero temporal;
  - el despacho nuevo en el lanzador y su verificación de empaquetado. El runtime empaquetado no
    tiene `java.exe`, y el empaquetado está fuera del alcance autorizado.

### C. Verificación estructural antes de mutar, carga nativa sólo en el último recurso

- **Mecanismo.** Integridad del ZIP, análisis del XML principal, identidad, e igualdad con el
  certificado de `E_begin`. Cuesta unos 0,1–0,3 s con 13 000 objetos, en un suceso.
- **Coste en garantías.** La garantía es menor: no demuestra, antes de mutar, que el archivo se
  pueda cargar.
- **Antecedente.** Es el diseño de la revisión 10 del contrato, que la auditoría N2 rechazó en su
  segunda ronda (R1).

### D. Mantenerlo como está

No autorizado por el autor.

## 5. Lo que ninguna opción cambia

- **Restauración tras un Cancel.** Es una recarga nativa del documento previo (§12.8), con el mismo
  coste que la carga medida en §2: unos 15 s con 13 000 objetos. §12.9 ya la declara un residuo del
  modelo de recarga de GeoGebra, compartido con cada Undo.
- **Undo y Redo de documentos grandes.** Tienen el mismo coste.

Afectan a la respuesta de la cancelación en documentos grandes. Se informan, pero no forman parte de
la preparación del archivo.

## 6. Decisión que se pide

1. Adoptar A, B o C, o pedir otra variante. La opción elegida implica la enmienda correspondiente
   del contrato.
2. Si se adopta A: autorizar la auditoría y la implementación como corrección I0-R4, con revisión
   independiente y verificación sobre el SHA congelado.

Hasta entonces, la preparación del archivo de recuperación no cumple las garantías de cancelación y
respuesta, la puerta I0 → I1 sigue cerrada e I1 no se inicia.
