# PRE-G9B-MAINT-A-DXF-BATCH — validación focal de la política de admisión de memoria

| Campo | Valor |
|---|---|
| Carácter | Validación focal pedida por el autor como condición del cierre (decisión 2.5 de la instrucción «GeoCeDG — DXF-BATCH: decisiones autorales y cierre condicionado», 2026-12-01). Caracteriza el modelo conservador vigente, **sin cambiarlo**. `selfApproved=false`; la adecuación de la política la decide el autor |
| Candidato medido | `cea0b1ec18209e05948957b5906a8691aab27871` (árbol `ce31610a…`), sin cambios; la sonda vive fuera del árbol |
| Contrato | [`cedg-dxf-batch-import/v1`](../../geocedg/specs/import/dxf-batch-import.md) §15.2 (`M̂`, DB-12) y §12.4 (verificador separado); [registro de cierre](pre_g9b_maint_a_dxf_batch_closeout_record.md) §5 |
| Campaña | 70 ejecuciones del producto en ventana real, cada una en una JVM nueva, el 2026-12-01: 12 con el montón por defecto y 58 con montón limitado, de ellas 3 con la admisión activada |
| Evidencia | `artifacts/agent/dxf-batch-closeout-evidence/` de la copia principal (no versionada), carpetas `memory/` y `probes/` (§9); `SHA256SUMS` `7d1f5390b20ef42357b8eff5ada86c60cb1a9c7d2856f723227d4c306218cf4a` |
| Resultado | **Las seis condiciones de la decisión 2.5 se cumplen en el dominio ensayado**: ninguna admisión insegura (36 recorridos admitidos, todos completos, entre ellos los 16 del umbral exacto); 16 rechazos necesarios; 3 rechazos reales con diagnóstico y oferta; conservadurismo de 1,2 a 3,5 veces el montón mínimo. Recomendación: conservar provisionalmente el modelo (§8). **Decisión final del autor (2026-12-01): modelo aprobado provisionalmente** (§8) |

## 1. Objeto y criterios

El autor quiere dos cosas a la vez:

1. no permitir operaciones cuyo consumo de recursos pueda comprometer la integridad y estabilidad de
   GeoCeDG;
2. no rechazar sistemáticamente importaciones grandes que podrían completarse de manera segura,

y ello sin límites arbitrarios de número de referencias, objetos o tiempo.

La política puede aprobarse para el cierre cuando se demuestre que (texto del autor):

> 1. Los casos admitidos dentro del dominio ensayado completan también Undo/Redo sin agotar recursos.
> 2. Los casos insuficientemente provisionados se rechazan antes de mutar el documento o fallan de forma segura.
> 3. La predicción considera las principales asignaciones y picos transitorios conocidos.
> 4. El conservadurismo y los falsos rechazos están cuantificados y explicados.
> 5. No existe un límite de tamaño arbitrario oculto detrás del estimador.
> 6. El rechazo ofrece el diagnóstico apropiado y la alternativa de importar solo referencias cuando corresponda.

La campaña cubre lo que pide el autor:

- documentos receptores vacíos y grandes;
- tres familias de construcciones preexistentes;
- lotes con conversiones exactas y con aproximaciones;
- montones restringidos y la configuración normal del producto;
- lote, Deshacer, Rehacer y recuperación;
- el proceso principal y la JVM verificadora;
- casos de admisión correcta, rechazo necesario y falso rechazo.

Registra los recursos **predichos** y los **medidos** y no deduce ninguna garantía universal.

## 2. Método

### 2.1 Qué se mide

La admisión de §15.2 compara, dos veces y siempre antes de mutar el documento, el **pico previsto** con la
**memoria disponible** que mide el proceso (`Runtime.maxMemory() − (totalMemory() − freeMemory())`):

- en el paso 1, con el recuento superior (cada aproximación con el límite de puntos `N_A + 4` objetos);
- en el paso 5, con el recuento exacto.

El pico previsto es el modelo de S0-R3 conservado en I1:

```text
M̂ = ⌈4 608 B · (N_0 + N_b) · 3,8 · 1,2⌉ + 4 608 B · N_0
```

`N_0` son los objetos del documento receptor y `N_b` los del lote. No hay ninguna otra cota de tamaño
(§5, criterio 5).

Para cada escenario se ejecuta el producto real, en una ventana real, en un proceso nuevo: `GeoCeDG.main`
con ajustes aislados e inglés, y vistas Gráficos, Álgebra y Protocolo visibles. Se mide:

- **Predicho:** `M̂` del paso 1 y del paso 5, y la memoria disponible en los dos momentos de dos maneras:
  - la lectura **bruta**, exactamente la que compara la admisión, que incluye basura no recogida;
  - la lectura **tras una recolección completa** (`System.gc()` dos veces), que es la lectura menos
    conservadora posible.

  Con las dos se reconstruye la decisión de admisión.
- **Medido:**
  - el resultado del lote, de su Deshacer y de su Rehacer (o, en el modo de recuperación, de un Cancelar
    a la mitad de la confirmación con su restauración completa);
  - el montón vivo tras una recolección después de cada etapa;
  - el resultado de la JVM verificadora (`VALID`, `OUT_OF_MEMORY`…) con la suma de sus picos de montón;
  - el conjunto de trabajo y los bytes privados (memoria física y compromiso) de los dos procesos, con
    sus máximos según el sistema operativo, muestreados cada 200 ms por un proceso externo.

### 2.2 Cómo se decide la admisión sin alterarla

En los recorridos con montón limitado la admisión se **desactiva sólo para observar** qué haría el lote
si se admitiera. La sonda sustituye la memoria disponible por un valor enorme y registra la medida real.
Lo demás es idéntico al producto: la admisión sólo decide entre rechazar y seguir, y el lote admitido
sigue exactamente el mismo camino.

Así cada recorrido da a la vez:

- la verdad experimental (termina o no);
- la decisión que habría tomado la admisión (con la lectura bruta y con la lectura tras recolección).

Los rechazos reales, con su diagnóstico y su oferta, se comprueban además en recorridos con la admisión
activada (§4.5).

Clasificación de cada recorrido:

| Admisión (reconstruida) | Resultado observado | Clase |
|---|---|---|
| admite | lote, Deshacer, Rehacer (o restauración) completos | admisión correcta |
| rechaza | no termina o falla | rechazo necesario |
| rechaza | termina | **falso rechazo** |
| admite | no termina o falla | **admisión insegura** (incumple el criterio 1) |

### 2.3 Entorno

| Elemento | Valor |
|---|---|
| Estación | estación de referencia del autor: Windows 11 Pro 10.0.26300, 32 GiB de RAM, 24 procesadores lógicos; entre 1,75 y 8,4 GiB de memoria física libre durante la campaña, con el resto ocupado por otros programas (§4.6) |
| JVM | Corretto 17.0.10, la del producto en desarrollo y de la calibración I1, con el recolector G1 |
| Montón | configuración del producto: ergonomía por defecto (máximo 8 152 MiB, el 25 % de la RAM); montones limitados con `-Xmx` explícito |
| Verificador | JVM separada del archivo de recuperación, lanzada como en desarrollo (`javaw @argfile`, el mismo `-Xmx` que el proceso vivo, §12.4) |
| Código | candidato exacto `cea0b1ec18209e05948957b5906a8691aab27871` sin cambios; la sonda vive fuera del árbol (espacio temporal de la sesión), conservada con la evidencia |

## 3. Escenarios

**Documentos receptores**, cargados como un documento:

- **vacío.**
- **Puntos y circunferencias (`C`):** puntos libres y circunferencias dependientes, 5 000 y 20 000 objetos.
- **Objetos variados (`V`):** 9 997 objetos. Cada unidad de 13 objetos tiene tres puntos libres, un punto
  medio, una recta, una circunferencia por un punto, dos intersecciones, un polígono con sus tres
  segmentos y una distancia.
- **Lote previo (`B`):** 8 000 objetos. Es un documento que ya contiene un lote de 800 referencias `P6`
  con sus 800 referencias en el almacén, creado por el propio lote.

**Lotes:**

- `P6`: referencias polinómicas de grado 3, conversión exacta, 10 objetos CeDG cada una.
- `MIX`: P6, racionales de pesos iguales y racionales aproximadas, con aproximación activada. El
  recuento superior del paso 1 cuenta cada aproximación con `N_A + 4 = 132` objetos; el recuento exacto
  queda en unos 64.

| Escenario | `N_0` | `N_b` exacto (superior) | `M̂` paso 1 / paso 5 (MiB) |
|---|---|---|---|
| 200 P6 en documento vacío | 0 | 2 000 | 40 / 40 |
| 800 P6 en documento vacío | 0 | 8 000 | 160 / 160 |
| 1 600 P6 en documento vacío | 0 | 16 000 | 321 / 321 |
| 3 200 P6 en documento vacío | 0 | 32 000 | 641 / 641 |
| 600 MIX con aproximación en documento vacío | 0 | 17 200 (31 600) | 633 / 345 |
| 200 P6 en 20 000 puntos y circunferencias | 20 000 | 2 000 | 529 / 529 |
| 1 600 P6 en 5 000 puntos y circunferencias | 5 000 | 16 000 | 443 / 443 |
| 800 P6 en 9 997 objetos variados | 9 997 | 8 000 | 405 / 405 |
| 300 MIX con aproximación en un lote previo de 800 P6 | 8 000 | 8 600 (15 800) | 512 / 368 |

**Recorridos:**

- **lote, Deshacer, Rehacer:** el lote, un Deshacer que debe devolver exactamente el documento previo
  (resumen de etiquetas y definiciones) y un Rehacer con todas las curvas definidas.
- **Cancelar a la mitad:** Cancelar a la mitad de la confirmación, con su restauración completa; el
  documento debe quedar idéntico.

**Montones:**

- el de la configuración del producto (8 152 MiB);
- una escalera de montones limitados por debajo del umbral de admisión de cada escenario, para encontrar
  el menor que completa;
- **el umbral exacto** de admisión con la lectura tras recolección, el caso admitido más exigente
  posible, con los dos recorridos (fases 3 y 3b de la campaña).

## 4. Resultados

### 4.1 Montón por defecto (configuración del producto)

| Escenario | Recorrido | `N_0` | `N_b` exacto (superior) | `M̂` paso 1 / paso 5 (MiB) | Vivo al estimar (MiB) | Resultado | Vivo tras lote / Deshacer / Rehacer (MiB) | Deshacer / Rehacer (s) | Verificador: resultado, suma de picos de montón (MiB) | Conjunto de trabajo máx.: vivo / verificador (MiB) | Bytes privados máx.: vivo / verificador (MiB) |
|---|---|---|---|---|---|---|---|---|---|---|---|
| 200 P6 en documento vacío | lote, Deshacer, Rehacer | 0 | 2000 (2000) | 40 / 40 | 29 | completo | 57 / 45 / 65 | 0.050 / 1.011 | VALID, 34 | 787 / 155 | 881 / 702 |
| 800 P6 en documento vacío | lote, Deshacer, Rehacer | 0 | 8000 (8000) | 160 / 160 | 31 | completo | 105 / 55 / 135 | 0.044 / 4.078 | VALID, 34 | 1045 / 156 | 1166 / 702 |
| 1600 P6 en documento vacío | lote, Deshacer, Rehacer | 0 | 16000 (16000) | 321 / 321 | 34 | completo | 182 / 83 / 243 | 0.079 / 10.450 | VALID, 34 | 1250 / 156 | 1366 / 702 |
| 600 MIX con aproximación en documento vacío | lote, Deshacer, Rehacer | 0 | 17200 (31600) | 633 / 345 | 31 | completo | 242 / 126 / 302 | 0.071 / 10.773 | VALID, 34 | 1755 / 151 | 1875 / 704 |
| 200 P6 en 20000 puntos y circunferencias | lote, Deshacer, Rehacer | 20000 | 2000 (2000) | 529 / 529 | 211 | completo | 250 / 284 / 305 | 30.347 / 34.970 | VALID, 295 | 2405 / 487 | 2546 / 703 |
| 800 P6 en 10000 objetos variados | lote, Deshacer, Rehacer | 9997 | 8000 (8000) | 405 / 405 | 105 | completo | 210 / 178 / 275 | 9.950 / 17.528 | VALID, 240 | 2014 / 402 | 2159 / 701 |
| 300 MIX con aproximación en un lote previo de 800 P6 | lote, Deshacer, Rehacer | 8000 | 8600 (15800) | 512 / 368 | 134 | completo | 223 / 194 / 283 | 4.651 / 11.356 | VALID, 300 | 2424 / 479 | 2593 / 704 |
| 1600 P6 en 5000 puntos y circunferencias | lote, Deshacer, Rehacer | 5000 | 16000 (16000) | 443 / 443 | 81 | completo | 278 / 190 / 351 | 5.615 / 18.744 | VALID, 186 | 1746 / 422 | 1868 / 702 |
| 3200 P6 en documento vacío | lote, Deshacer, Rehacer | 0 | 32000 (32000) | 641 / 641 | 41 | completo | 428 / 229 / 547 | 0.133 / 32.462 | VALID, 34 | 2756 / 156 | 2855 / 702 |
| 800 P6 en documento vacío | Cancelar a la mitad | 0 | 8000 (8000) | 160 / 160 | 31 | restaurado, documento intacto | tras restaurar: 70 | — | VALID, 34 | 963 / 153 | 1078 / 701 |
| 200 P6 en 20000 puntos y circunferencias | Cancelar a la mitad | 20000 | 2000 (2000) | 529 / 529 | 212 | restaurado, documento intacto | tras restaurar: 282 | — | VALID, 303 | 1348 / 500 | 1797 / 702 |
| 300 MIX con aproximación en un lote previo de 800 P6 | Cancelar a la mitad | 8000 | 8600 (15800) | 512 / 368 | 134 | restaurado, documento intacto | tras restaurar: 183 | — | VALID, 274 | 1695 / 484 | 1897 / 702 |

### 4.2 Montones limitados

«Admisión» es la decisión reconstruida con la lectura bruta, que es la del producto; «tras recolección» es la lectura menos conservadora. «Clase» clasifica por la lectura del producto. Las filas con la admisión activada son rechazos reales.

| Escenario | Recorrido | `-Xmx` | `M̂` paso 1 / paso 5 (MiB) | Disponible paso 1: bruto / tras recolección (MiB) | Disponible paso 5: bruto / tras recolección (MiB) | Admisión / tras recolección | Resultado observado | Clase |
|---|---|---|---|---|---|---|---|---|
| 300 MIX con aproximación en un lote previo de 800 P6 | lote, Deshacer, Rehacer | 224m | 512 / 368 | 77 / 89 | 75 / 114 | rechaza / rechaza | Deshacer sin memoria (el documento queda en el estado del lote); Rehacer sin memoria (el documento queda en el estado deshecho); **la JVM termina** (salida 1) | rechazo necesario |
| 300 MIX con aproximación en un lote previo de 800 P6 | lote, Deshacer, Rehacer | 288m | 512 / 368 | 129 / 153 | 109 / 153 | rechaza / rechaza | completo | falso rechazo |
| 300 MIX con aproximación en un lote previo de 800 P6 | lote, Deshacer, Rehacer | 352m | 512 / 368 | 198 / 217 | 148 / 242 | rechaza / rechaza | completo | falso rechazo |
| 300 MIX con aproximación en un lote previo de 800 P6 | Cancelar a la mitad | 648m | 512 / 368 | 470 / 513 | 347 / 538 | rechaza / admite | restaurado, documento intacto | falso rechazo (tras recolección admitiría y completa) |
| 300 MIX con aproximación en un lote previo de 800 P6 | lote, Deshacer, Rehacer | 648m | 512 / 368 | 429 / 513 | 439 / 538 | rechaza / admite | completo | falso rechazo (tras recolección admitiría y completa) |
| 300 MIX con aproximación en un lote previo de 800 P6 | lote, Deshacer, Rehacer | 704m | 512 / 368 | 517 / 569 | 483 / 568 | admite / admite | completo | admisión correcta |
| 600 MIX con aproximación en documento vacío | lote, Deshacer, Rehacer | 192m | 633 / 345 | 108 / 160 | 105 / 110 | rechaza / rechaza | lote confirmado con error de recursos tras el punto de linealización; **la JVM termina** (salida 1); sin terminar en 15 min | rechazo necesario |
| 600 MIX con aproximación en documento vacío | lote, Deshacer, Rehacer | 256m | 633 / 345 | 195 / 224 | 113 / 221 | rechaza / rechaza | completo | falso rechazo |
| 600 MIX con aproximación en documento vacío | lote, Deshacer, Rehacer | 320m | 633 / 345 | 207 / 287 | 180 / 238 | rechaza / rechaza | completo | falso rechazo |
| 600 MIX con aproximación en documento vacío | lote, Deshacer, Rehacer | 512m | 633 / — | 393 / 480 | — | rechaza / rechaza | rechazado antes de mutar (diagnóstico y oferta de solo referencias; documento intacto) | rechazo real |
| 600 MIX con aproximación en documento vacío | Cancelar a la mitad | 664m | 633 / 345 | 525 / 632 | 573 / 582 | rechaza / rechaza | restaurado, documento intacto | falso rechazo |
| 600 MIX con aproximación en documento vacío | lote, Deshacer, Rehacer | 664m | 633 / 345 | 531 / 632 | 485 / 582 | rechaza / rechaza | completo | falso rechazo |
| 600 MIX con aproximación en documento vacío | Cancelar a la mitad | 680m | 633 / 345 | 529 / 648 | 563 / 598 | rechaza / admite | restaurado, documento intacto | falso rechazo (tras recolección admitiría y completa) |
| 600 MIX con aproximación en documento vacío | lote, Deshacer, Rehacer | 680m | 633 / 345 | 537 / 648 | 502 / 598 | rechaza / admite | completo | falso rechazo (tras recolección admitiría y completa) |
| 600 MIX con aproximación en documento vacío | lote, Deshacer, Rehacer | 704m | 633 / 345 | 564 / 672 | 459 / 622 | rechaza / admite | completo | falso rechazo (tras recolección admitiría y completa) |
| 1600 P6 en documento vacío | lote, Deshacer, Rehacer | 160m | 321 / — (modelo) | — | — | rechaza: `M̂` > montón máximo | no termina en 15 min (el recolector impide avanzar) | rechazo necesario |
| 1600 P6 en documento vacío | lote, Deshacer, Rehacer | 192m | 321 / 321 | 129 / 156 | 47 / 153 | rechaza / rechaza | Deshacer sin memoria (el documento queda en el estado del lote) | rechazo necesario |
| 1600 P6 en documento vacío | lote, Deshacer, Rehacer | 224m | 321 / — | 139 / 188 | — | rechaza / rechaza | rechazado antes de mutar (diagnóstico y oferta de solo referencias; documento intacto) | rechazo real |
| 1600 P6 en documento vacío | lote, Deshacer, Rehacer | 224m | 321 / 321 | 174 / 188 | 65 / 185 | rechaza / rechaza | Rehacer sin memoria (el documento queda en el estado deshecho); **la JVM termina** (salida 1) | rechazo necesario |
| 1600 P6 en documento vacío | Cancelar a la mitad | 360m | 321 / 321 | 232 / 324 | 221 / 273 | rechaza / rechaza | restaurado, documento intacto | falso rechazo |
| 1600 P6 en documento vacío | lote, Deshacer, Rehacer | 360m | 321 / 321 | 285 / 324 | 200 / 273 | rechaza / rechaza | completo | falso rechazo |
| 1600 P6 en documento vacío | lote, Deshacer, Rehacer | 384m | 321 / 321 | 317 / 348 | 265 / 297 | rechaza / rechaza | completo | falso rechazo |
| 1600 P6 en documento vacío | Cancelar a la mitad | 416m | 321 / 321 | 294 / 381 | 278 / 329 | rechaza / admite | restaurado, documento intacto | falso rechazo (tras recolección admitiría y completa) |
| 1600 P6 en documento vacío | lote, Deshacer, Rehacer | 416m | 321 / 321 | 278 / 380 | 272 / 329 | rechaza / admite | completo | falso rechazo (tras recolección admitiría y completa) |
| 1600 P6 en 5000 puntos y circunferencias | lote, Deshacer, Rehacer | 224m | 443 / — (modelo) | — | — | rechaza: `M̂` > montón máximo | no termina en 15 min (el recolector impide avanzar) | rechazo necesario |
| 1600 P6 en 5000 puntos y circunferencias | lote, Deshacer, Rehacer | 288m | 443 / 443 | 189 / 206 | 68 / 203 | rechaza / rechaza | Rehacer sin memoria (el documento queda en el estado deshecho); **la JVM termina** (salida 1) | rechazo necesario |
| 1600 P6 en 5000 puntos y circunferencias | lote, Deshacer, Rehacer | 352m | 443 / 443 | 194 / 270 | 185 / 267 | rechaza / rechaza | completo | falso rechazo |
| 1600 P6 en 5000 puntos y circunferencias | Cancelar a la mitad | 576m | 443 / 443 | 484 / 494 | 375 / 443 | rechaza / admite | restaurado, documento intacto | falso rechazo (tras recolección admitiría y completa) |
| 1600 P6 en 5000 puntos y circunferencias | lote, Deshacer, Rehacer | 576m | 443 / 443 | 354 / 494 | 358 / 443 | rechaza / admite | completo | falso rechazo (tras recolección admitiría y completa) |
| 1600 P6 en 5000 puntos y circunferencias | lote, Deshacer, Rehacer | 576m | 443 / 443 | 376 / 494 | 401 / 443 | rechaza / admite | completo | falso rechazo (tras recolección admitiría y completa) |
| 200 P6 en documento vacío | lote, Deshacer, Rehacer | 96m | 40 / 40 | 49 / 66 | 40 / 65 | admite / admite | completo | admisión correcta |
| 200 P6 en documento vacío | lote, Deshacer, Rehacer | 128m | 40 / 40 | 83 / 98 | 84 / 97 | admite / admite | completo | admisión correcta |
| 200 P6 en 20000 puntos y circunferencias | lote, Deshacer, Rehacer | 256m | 529 / — (modelo) | — | — | rechaza: `M̂` > montón máximo | no termina en 15 min (el recolector impide avanzar) | rechazo necesario |
| 200 P6 en 20000 puntos y circunferencias | lote, Deshacer, Rehacer | 288m | 529 / 529 | 44 / 74 | 46 / 73 | rechaza / rechaza | Rehacer sin memoria (el documento queda en el estado deshecho) | rechazo necesario |
| 200 P6 en 20000 puntos y circunferencias | lote, Deshacer, Rehacer | 352m | 529 / 529 | 105 / 138 | 64 / 138 | rechaza / rechaza | completo | falso rechazo |
| 200 P6 en 20000 puntos y circunferencias | lote, Deshacer, Rehacer | 640m | 529 / — | 340 / 427 | — | rechaza / rechaza | rechazado antes de mutar (diagnóstico y oferta de solo referencias; documento intacto) | rechazo real |
| 200 P6 en 20000 puntos y circunferencias | Cancelar a la mitad | 752m | 529 / 529 | 516 / 539 | 450 / 538 | rechaza / admite | restaurado, documento intacto | falso rechazo (tras recolección admitiría y completa) |
| 200 P6 en 20000 puntos y circunferencias | lote, Deshacer, Rehacer | 752m | 529 / 529 | 515 / 539 | 513 / 529 | rechaza / admite | completo | falso rechazo (tras recolección admitiría y completa) |
| 200 P6 en 20000 puntos y circunferencias | lote, Deshacer, Rehacer | 768m | 529 / 529 | 505 / 555 | 530 / 545 | rechaza / admite | completo | falso rechazo (tras recolección admitiría y completa) |
| 3200 P6 en documento vacío | lote, Deshacer, Rehacer | 320m | 641 / — (modelo) | — | — | rechaza: `M̂` > montón máximo | no termina en 15 min (el recolector impide avanzar) | rechazo necesario |
| 3200 P6 en documento vacío | lote, Deshacer, Rehacer | 384m | 641 / — (modelo) | — | — | rechaza: `M̂` > montón máximo | no termina en 15 min (el recolector impide avanzar) | rechazo necesario |
| 3200 P6 en documento vacío | lote, Deshacer, Rehacer | 448m | 641 / 641 | 353 / 405 | 242 / 308 | rechaza / rechaza | Deshacer sin memoria (el documento queda en el estado del lote) | rechazo necesario |
| 3200 P6 en documento vacío | lote, Deshacer, Rehacer | 576m | 641 / 641 | 453 / 534 | 371 / 436 | rechaza / rechaza | completo | falso rechazo |
| 3200 P6 en documento vacío | lote, Deshacer, Rehacer | 704m | 641 / 641 | 536 / 661 | 288 / 564 | rechaza / rechaza | completo | falso rechazo |
| 3200 P6 en documento vacío | Cancelar a la mitad | 784m | 641 / 641 | 585 / 742 | 514 / 644 | rechaza / admite | restaurado, documento intacto | falso rechazo (tras recolección admitiría y completa) |
| 3200 P6 en documento vacío | lote, Deshacer, Rehacer | 784m | 641 / 641 | 686 / 742 | 470 / 644 | rechaza / admite | completo | falso rechazo (tras recolección admitiría y completa) |
| 800 P6 en documento vacío | lote, Deshacer, Rehacer | 96m | 160 / — (modelo) | — | — | rechaza: `M̂` > montón máximo | no termina en 15 min (el recolector impide avanzar) | rechazo necesario |
| 800 P6 en documento vacío | lote, Deshacer, Rehacer | 128m | 160 / — (modelo) | — | — | rechaza: `M̂` > montón máximo | no termina en 15 min (el recolector impide avanzar) | rechazo necesario |
| 800 P6 en documento vacío | lote, Deshacer, Rehacer | 160m | 160 / 160 | 117 / 128 | 52 / 126 | rechaza / rechaza | completo | falso rechazo |
| 800 P6 en documento vacío | Cancelar a la mitad | 200m | 160 / 160 | 140 / 168 | 133 / 166 | rechaza / admite | restaurado, documento intacto | falso rechazo (tras recolección admitiría y completa) |
| 800 P6 en documento vacío | lote, Deshacer, Rehacer | 200m | 160 / 160 | 139 / 168 | 112 / 166 | rechaza / admite | completo | falso rechazo (tras recolección admitiría y completa) |
| 800 P6 en documento vacío | lote, Deshacer, Rehacer | 224m | 160 / 160 | 168 / 192 | 156 / 164 | rechaza / admite | completo | falso rechazo (tras recolección admitiría y completa) |
| 800 P6 en 10000 objetos variados | lote, Deshacer, Rehacer | 192m | 405 / 405 | 78 / 86 | 30 / 84 | rechaza / rechaza | Deshacer sin memoria (el documento queda en el estado del lote) | rechazo necesario |
| 800 P6 en 10000 objetos variados | lote, Deshacer, Rehacer | 256m | 405 / 405 | 120 / 150 | 116 / 122 | rechaza / rechaza | Rehacer sin memoria (el documento queda en el estado deshecho); **la JVM termina** (salida 1) | rechazo necesario |
| 800 P6 en 10000 objetos variados | lote, Deshacer, Rehacer | 320m | 405 / 405 | 178 / 214 | 159 / 186 | rechaza / rechaza | completo | falso rechazo |
| 800 P6 en 10000 objetos variados | Cancelar a la mitad | 544m | 405 / 405 | 371 / 438 | 391 / 410 | rechaza / admite | restaurado, documento intacto | falso rechazo (tras recolección admitiría y completa) |
| 800 P6 en 10000 objetos variados | lote, Deshacer, Rehacer | 544m | 405 / 405 | 326 / 438 | 379 / 410 | rechaza / admite | completo | falso rechazo (tras recolección admitiría y completa) |
| 800 P6 en 10000 objetos variados | lote, Deshacer, Rehacer | 576m | 405 / 405 | 356 / 470 | 433 / 468 | rechaza / admite | completo | falso rechazo (tras recolección admitiría y completa) |

Recuento de las filas con montón limitado: rechazo necesario: 16; falso rechazo: 15; falso rechazo (tras recolección admitiría y completa): 21; admisión correcta: 3; rechazo real: 3.

### 4.3 Umbrales por escenario

- **Menor montón que completa:** el menor `-Xmx` probado con el que el lote, Deshacer y Rehacer
  completan. El mínimo verdadero queda entre el mayor montón que falla y este.
- **Umbral de admisión tras recolección:** el menor `-Xmx` en que la lectura menos conservadora admite en
  los pasos 1 y 5. Es el caso admitido más exigente, y en él se ejecutaron los dos recorridos.

| Escenario | Falla con | Menor que completa | Umbral de admisión tras recolección | En el umbral: lote, Deshacer, Rehacer / Cancelar | Factor umbral / mínimo |
|---|---|---|---|---|---|
| 200 P6 en documento vacío | — | ≤ 96 MiB | ≤ 96 MiB (también con la lectura bruta) | completo / — | ≈ 1 |
| 800 P6 en documento vacío | 128 MiB (bloqueo) | 160 MiB | 200 MiB | completo / restaurado | 1,25–1,56 |
| 1 600 P6 en documento vacío | 224 MiB (Rehacer; la JVM termina) | 360 MiB | 416 MiB | completo / restaurado | 1,16–1,86 |
| 3 200 P6 en documento vacío | 448 MiB (Deshacer) | 576 MiB | 784 MiB | completo / restaurado | 1,36–1,75 |
| 600 MIX con aproximación en documento vacío | 192 MiB (error de recursos tras el punto de linealización; bloqueo) | 256 MiB | 680 MiB | completo / restaurado | 2,66–3,54 |
| 200 P6 en 20 000 puntos y circunferencias | 288 MiB (Rehacer) | 352 MiB | 752 MiB | completo / restaurado | 2,14–2,61 |
| 1 600 P6 en 5 000 puntos y circunferencias | 288 MiB (Rehacer; la JVM termina) | 352 MiB | 576 MiB | completo / restaurado | 1,64–2,00 |
| 800 P6 en 9 997 objetos variados | 256 MiB (Rehacer; la JVM termina) | 320 MiB | 544 MiB | completo / restaurado | 1,70–2,13 |
| 300 MIX con aproximación en un lote previo de 800 P6 | 224 MiB (Deshacer y Rehacer; la JVM termina) | 288 MiB | 648 MiB | completo / restaurado | 2,25–2,89 |

La frontera no es nítida:

- en la calibración I1, 800 P6 completaron con 128 MiB y 1 600 P6 con 224 MiB;
- en esta campaña, con tres procesos en paralelo, esos mismos montones no bastaron.

Por eso los mínimos se dan como intervalos.

### 4.4 Qué pasa sin la admisión

Los 16 recorridos que no terminan muestran lo que la admisión evita. Todos ocurrieron con montones en los
que la admisión rechaza con las dos lecturas:

| Modo de fallo | Recorridos | Efecto |
|---|---|---|
| Deshacer sin memoria, sin caída | 3 (1 600 P6 con 192 MiB, 3 200 P6 con 448, 800 P6 sobre 9 997 con 192) | el gestor heredado (`handleUndoLoadFailure`) registra el fallo y el documento queda en el estado del lote: coherente, pero sin Deshacer |
| Rehacer sin memoria, sin caída | 1 (200 P6 sobre 20 000 con 288 MiB) | el documento queda en el estado deshecho, sin las curvas del lote |
| **la JVM termina** durante Rehacer (`OutOfMemoryError` en el hilo de eventos, en el actualizador de pantalla y en `main`; salida 1) | 4 (lote previo con 224 MiB, tras un Deshacer también fallido; 1 600 P6 sobre 5 000 con 288; 800 P6 sobre 9 997 con 256; 1 600 P6 con 224) | **cierre de la aplicación con pérdida del trabajo no guardado** |
| **bloqueo**: ningún progreso en 15 minutos (recolector saturado; en 6 de ellos, `OutOfMemoryError` en hilos de la aplicación, incluido el de eventos, sin que la JVM termine) | 8 (los 7 que no llegaron a la estimación y 600 MIX con 192 MiB, ya confirmado y colgado durante Deshacer) | aplicación bloqueada |
| lote confirmado con `BATCH_RESOURCE_EXHAUSTED` tras el punto de linealización | 1 (600 MIX con 192 MiB, después bloqueado) | el diseño lo trata como confirmado con error (§12.5) |

Son 16 recorridos; uno de ellos aparece en dos filas. Ninguno de estos efectos apareció en un recorrido
que la admisión habría admitido con cualquiera de las dos lecturas. La caída y el bloqueo son
exactamente lo que la decisión 2.5 quiere evitar («comprometer la integridad y estabilidad de
GeoCeDG»).

### 4.5 Rechazos reales

Con la admisión activada, tres recorridos se rechazan en 0,07 s, antes de mutar, con el documento
intacto:

- 1 600 P6 con 224 MiB: 320 MiB previstos frente a 139 disponibles;
- 600 MIX con 512 MiB: 633 previstos frente a 393;
- 200 P6 sobre 20 000 objetos con 640 MiB: 528 previstos frente a 340.

El mensaje (inglés) da los recuentos, el pico previsto, la memoria disponible, «Nothing was imported.» y
la alternativa: «You can import the references only (without constructions), or split the file into
smaller files and import each one.». La oferta de solo referencias está presente en los tres casos
(`referencesOnlyOffer`). Que esa oferta importe las referencias del mismo archivo lo cubren las pruebas
registradas (`GeoCeDGDxfBatchI1Test`, BT-28).

### 4.6 Proceso principal, JVM verificadora y memoria física

**El verificador:**

- respondió `VALID` en las 60 verificaciones que se llegaron a lanzar; las 10 restantes son los 7
  recorridos bloqueados y los 3 rechazos reales, que terminan antes;
- incluso en todos los recorridos en que el proceso principal se quedó después sin memoria, el
  verificador había terminado bien. Su necesidad (cargar el documento previo, sin vistas) es menor que la
  del proceso vivo, que además retiene el documento, sus vistas y su historial.

| Medida | Montón por defecto (8 152 MiB) | Montones limitados |
|---|---|---|
| Conjunto de trabajo máximo del proceso vivo | 787–2 756 MiB | 383–1 127 MiB |
| Bytes privados máximos del proceso vivo | 881–2 855 MiB | — |
| Conjunto de trabajo máximo del verificador | 151–500 MiB | 143–486 MiB |
| Bytes privados máximos del verificador | 701–704 MiB (sobre todo, el montón inicial de G1: 1/64 de la RAM) | 266–702 MiB |
| Suma de picos de montón del verificador | 34–306 MiB, según el documento previo | igual |

- **Coexistencia de las dos JVM:** sólo durante la verificación (1,5–13 s en estos documentos).
- **Memoria libre de la estación:** nunca bajó de 5,5 GiB en las fases 1 y 2. En la fase 3, con tres
  recorridos de hasta 784 MiB y otros programas, llegó a 1,75 GiB, con 71 de 81,7 GiB comprometidos; no
  falló ningún recorrido.

**Suficiencia del montón frente a memoria física.**

- La admisión garantiza, dentro del dominio ensayado, la suficiencia del **montón Java del proceso vivo**.
  El verificador recibe el mismo máximo y necesita menos.
- La admisión **no** comprueba la memoria física ni el límite de compromiso del sistema:
  - con la ergonomía por defecto, cada JVM puede llegar al 25 % de la RAM en montón, el 50 % entre las
    dos mientras coexisten;
  - si el sistema no puede respaldar el crecimiento del montón, Windows pagina (más lento), o la JVM no
    obtiene memoria nativa;
  - en el verificador, esa falta es un rechazo antes de mutar (§12.4, BT-74);
  - en el proceso vivo sería una caída de la aplicación, que no es propia del lote, aunque el lote
    aumenta la demanda.
- No se ha reproducido, porque exigiría una máquina con la memoria física restringida.
- Queda como residuo **D-MEM-PHYS**.

## 5. Los seis criterios

| # | Criterio del autor | Evidencia | Resultado |
|---|---|---|---|
| 1 | Los casos admitidos dentro del dominio ensayado completan también Undo/Redo sin agotar recursos | 36 recorridos admitidos con la lectura menos conservadora (12 con el montón por defecto, los de 96 y 128 MiB del lote pequeño, el de 704 MiB del lote previo y 21 en los umbrales o por encima) completaron; entre ellos, los 16 recorridos en el umbral exacto de los 8 escenarios grandes, lote, Deshacer y Rehacer y Cancelar con su restauración. Ninguna admisión insegura | **cumplido** en el dominio ensayado (un ciclo de Deshacer y Rehacer por recorrido) |
| 2 | Los casos insuficientemente provisionados se rechazan antes de mutar o fallan de forma segura | Los 16 recorridos que no terminan (§4.4: caída de la JVM, bloqueo, Deshacer o Rehacer sin memoria) están todos en montones donde la admisión rechaza con las dos lecturas; los 3 rechazos reales ocurren antes de mutar, con el documento intacto | **cumplido**: rechazados antes de mutar. Sin la admisión, varios **no** fallarían de forma segura (caída o bloqueo), lo que justifica mantenerla |
| 3 | La predicción considera las principales asignaciones y picos transitorios conocidos | `M̂` cuenta el documento resultante en el pico de una recarga nativa (Deshacer, Rehacer y la restauración son recargas completas), con margen, más el documento receptor. La memoria disponible medida descuenta todo lo que ya vive: documento, vistas, historial y, en el paso 5, el candidato preparado. El pico de la verificación del archivo de recuperación está, por contrato, en la JVM separada (§12.4), que respondió `VALID` en todos los casos. No están detallados como términos el coste por objeto de las vistas (11–17 KiB vivos por objeto en ventana frente a los 4,5 KiB del término retenido) ni la retención del historial tras Deshacer y Rehacer; los cubre el margen calibrado en todos los casos medidos | **cumplido por calibración, no por desglose**: el modelo no detalla cada asignación; sus factores cubren las conocidas en el dominio ensayado |
| 4 | El conservadurismo y los falsos rechazos están cuantificados y explicados | §6: 15 falsos rechazos con la lectura del producto, más los 21 recorridos completos que sólo admitiría la lectura tras recolección; factor umbral/mínimo de 1,2 a 3,5 según el escenario; cinco causas identificadas | **cumplido** |
| 5 | No existe un límite de tamaño arbitrario oculto detrás del estimador | Revisión del código del candidato: los únicos motivos de rechazo son los de `DxfBatchCause` (§11.2): memoria (`M̂` > disponible), presupuestos del almacén R-c y longitud de cadena, documento cambiado, almacén pendiente, archivo de recuperación, validación global, sin referencias admitidas y modo no disponible. Ninguna constante limita objetos, referencias ni tiempo; las constantes numéricas del lote son la capacidad del historial (100, aprobada), el límite de puntos `N_A` (precondición de la familia), el presupuesto de porción (objetivo técnico, nunca rechazo) y reintentos o protocolos internos. `M̂` es lineal en `N_0` y `N_b`, sin tope. La duración nunca rechaza | **cumplido** |
| 6 | El rechazo ofrece el diagnóstico apropiado y la alternativa de importar solo referencias cuando corresponda | §4.5: recuentos, pico previsto, disponible, «Nothing was imported.», oferta de solo referencias o de dividir el archivo; documento intacto. Los rechazos por presupuesto o longitud ofrecen sólo dividir, porque la importación de solo referencias se rechazaría igual (informe I1 §3.2) | **cumplido** |

## 6. Conservadurismo y falsos rechazos

**Cuantificación:**

- **Factor del umbral.** Con la lectura menos conservadora, el menor montón admitido es de 1,2 a 3,5
  veces el menor montón con el que todo completa (§4.3).
- **Lectura bruta.** La lectura del producto exige además entre 8 y 157 MiB en el paso 1, y hasta 276 MiB
  en el paso 5, de basura no recogida en el momento de medir. Por eso, con montones limitados, sólo tres
  recorridos admitidos lo fueron también con la lectura bruta, frente a 24 con la lectura tras
  recolección.
- **Falsos rechazos.** Con la lectura del producto hay 36 recorridos rechazados que habrían completado:
  15 que rechazaría también la lectura tras recolección y 21 que ésta admitiría. Todos con montones
  limitados de 160 a 784 MiB. Con el montón por defecto no hubo ningún rechazo.

**Causas**, de mayor a menor peso según el escenario:

1. **El recuento superior de las aproximaciones en el paso 1.** Cada aproximación cuenta `N_A + 4 = 132`
   objetos frente a unos 64 reales: 633 MiB previstos frente a 345 exactos con 600 MIX, y 512 frente a
   368 con el lote previo. Es la causa del factor 2,7–3,5 de 600 MIX.
2. **El factor de recarga sobre todo el documento resultante.** El factor 3,8 × 1,2 se aplica a todo el
   documento; en la ventana, el transitorio medido de Deshacer y Rehacer sobre el montón vivo fue menor.
3. **El documento receptor contado dos veces.** Está en el término `4 608 B · N_0` y ya está descontado
   de la memoria disponible. Pesa con documentos grandes: factor 2,1–2,6 con 20 000 objetos previos.
4. **El candidato preparado en la lectura del paso 5.** El paso 5 lee la memoria con el candidato todavía
   vivo: el montón vivo pasa de 42 a 140 MiB con 3 200 P6, y de 36 a 87 MiB con 1 600 P6.
5. **La basura no recogida en la lectura bruta**, porque G1 recoge tarde.

**Dominio habitual.**

- La configuración del producto usa el montón por defecto de la JVM, el 25 % de la RAM.
- Con 4 GiB de RAM (montón de 1 GiB) se admitirían todos los escenarios ensayados con la lectura tras
  recolección; el umbral más alto medido fue de 784 MiB, con 32 000 objetos resultantes.
- Con 8 GiB o más (montón de 2 GiB o más), el margen es de más del doble.
- Los falsos rechazos aparecen con montones de unos 800 MiB o menos y lotes o documentos grandes, es
  decir, en equipos con unos 3 GiB de RAM o menos, o con un montón limitado expresamente.
- En los casos habituales del ámbito previsto no son sistemáticos.
- Es una extrapolación a otras máquinas: la medida es de una estación.

## 7. Dominio y límites

- **Una estación**, Windows 11 y 32 GiB, con la JVM de desarrollo del producto y G1, sin el lanzador
  empaquetado. Las cifras son de esta estación y no son universales.
- **Tamaños:** hasta 32 000 objetos resultantes y 20 000 objetos previos. **Composiciones:** las tres
  familias de §3; los documentos con distribución de controles, Locus V2, hojas ISO A o CAS no se han
  medido en memoria.
- **Historial:** un ciclo de Deshacer y Rehacer por recorrido. Varios ciclos, o un historial largo,
  retienen más memoria; está observado (el montón vivo tras Deshacer supera al de tras el lote en
  documentos grandes), pero no está medido en el umbral.
- **Recorridos en paralelo:** dos o tres a la vez con montón limitado, lo que mueve la frontera del mínimo
  (§4.3), no la del umbral.
- **Memoria física:** no restringida (§4.6, D-MEM-PHYS).
- **Ninguna garantía universal** se deduce de estos casos.

## 8. Conclusión y recomendación

**Resultado:** las seis condiciones de la decisión 2.5 se cumplen **en el dominio ensayado**. La admisión
nunca admitió un caso que no completara, ni siquiera con la lectura menos conservadora y en el umbral
exacto. Rechazó todos los que no podían completar, entre ellos los que habrían bloqueado o cerrado la
aplicación. Su conservadurismo está cuantificado (factor 1,2–3,5 sobre el mínimo con la lectura tras
recolección, más la basura de la lectura bruta) y explicado (§6). Sus falsos rechazos sólo aparecen con
montones de unos 800 MiB o menos.

**Recomendación** (decisión del autor):

1. **Conservar provisionalmente el modelo vigente** para este incremento, como prevé la decisión 2.5. No
   se propone sustituirlo: ningún modelo menos conservador ha demostrado su seguridad.
2. Registrar como deuda **D-MEM**, con dos líneas de mejora, ninguna aplicada:
   - leer la memoria disponible tras una recolección, lo que reduciría el componente de basura sin tocar
     el modelo;
   - contar las aproximaciones del paso 1 con un recuento más ajustado.

   Cada una necesitaría su propia demostración de seguridad (una campaña como ésta).
3. Registrar **D-MEM-PHYS**: la admisión no comprueba la memoria física ni el compromiso del sistema
   cuando coexisten las dos JVM. Mejora posible: avisar cuando la memoria física libre que da el sistema
   sea menor que el crecimiento previsto; no aplicada.
4. Mantener la validación en el siguiente incremento que toque la admisión, con el mismo método.

**Decisión final del autor** («GeoCeDG — Decisiones autorales finales DXF-BATCH», 2026-12-01, punto 2;
texto literal en el anexo B del [registro de cierre](pre_g9b_maint_a_dxf_batch_closeout_record.md)):
«APRUEBO PROVISIONALMENTE EL MODELO ACTUAL». Consecuencias:

- no se reducen sus márgenes sin evidencia experimental suficiente de seguridad;
- los falsos rechazos quedan como limitación conocida (D-MEM);
- D-MEM-PHYS queda como deuda de caracterización de la memoria física conjunta de las dos JVM;
- no se afirma seguridad universal ni ausencia de restricciones de recursos.

## 9. Evidencia

Directorio `artifacts/agent/dxf-batch-closeout-evidence/` de la copia principal: no versionado,
659 ficheros, `SHA256SUMS` `7d1f5390b20ef42357b8eff5ada86c60cb1a9c7d2856f723227d4c306218cf4a`.

| Carpeta | Contenido |
|---|---|
| `memory/` | salidas de cada ejecución (`mem-smoke`, `mem-p1` a `mem-p3b`: líneas `MEM|clave|valor` por escenario y registro de Gradle), análisis en CSV, tablas y resumen por escenario |
| `memory/sampler/` | muestreo cada 200 ms de los procesos Java (conjunto de trabajo, bytes privados y sus máximos según el sistema, proceso padre) y de la memoria física libre y comprometida del sistema |
| `probes/` | fuentes de la sonda `I1MemoryProbeTest` y de los scripts de ejecución, muestreo y análisis, como texto |

Fases:

- **fase 1:** montón por defecto, en serie;
- **fase 2:** escalera de montones limitados, tres en paralelo;
- **fases 3 y 3b:** umbrales exactos y rechazos reales.
