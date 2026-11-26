# PRE-G9B-MAINT-A-DXF1 — guía de smoke manual del autor

| Campo | Valor |
|---|---|
| Incremento | `PRE-G9B-MAINT-A-DXF1`, conversión exacta y aproximación de referencias DXF (`dxf-spline-approximation/v1` R4 con la enmienda AX-D6; constantes `bspline-param-lsq-constants/v1` fijadas por la decisión autoral AX-D6) |
| Estado | `AUTHOR_SMOKE = PENDING`. `selfApproved=false`. Esta guía prepara la comprobación; no la registra |
| Contrato | [`dxf-spline-approximation.md`](../../geocedg/specs/import/dxf-spline-approximation.md) §14 y §17 |

## 1. Archivos de prueba

Use los archivos DXF ASCII de
`source/shared/common-jre/src/test/resources/org/geocedg/common/importer/dxf/`, copiados a un
directorio de trabajo (anote su SHA-256 con `Get-FileHash -Algorithm SHA256 *.dxf`):

| Archivo | Para qué |
|---|---|
| `dx1-polynomial-cubic.dxf` | referencia polinómica convertible |
| `dx1-quarter-circle-Q.dxf` | referencia racional (cuarto de circunferencia) para aproximar |
| `dx1-semicircle-H.dxf` | referencia racional con nudo doble (esquina `C^0`) |

## 2. Preparación

1. Construya el candidato y abra GeoCeDG desde ese árbol con un dibujo nuevo.
2. **Archivo → Importar referencia DXF…** con `dx1-polynomial-cubic.dxf` y después con
   `dx1-quarter-circle-Q.dxf` (identidad, sin escala). Vuelva a ejecutar la acción para abrir la
   ventana **Referencias DXF importadas**: cada línea termina con **Sin representación CeDG**.

## 3. Recorridos

| # | Acción | Resultado esperado |
|---|---|---|
| 1 | Seleccione la cúbica y pulse **Convertir en B-spline** | mensaje «Se ha creado la conversión exacta …»; **Detalles…** con operación `EXACT_CONVERSION`, identificador de la referencia y ninguna medida; la línea pasa a **Convertida**; en la vista Algebra (mostrando objetos auxiliares) aparecen los puntos de control libres, una lista de nudos y la curva `b_…` |
| 2 | Seleccione el cuarto de circunferencia y pulse **Convertir en B-spline** | no se crea nada: «No se ha creado nada (NOT_OFFERED)»; una referencia racional nunca se convierte |
| 3 | Con el cuarto de circunferencia, pulse **Aproximar…** | diálogo con grado 3, tolerancia propuesta `1.4142135623730952E-5` (= 10⁻⁵ × diagonal) visible y editable, límite de puntos 128; ningún aviso de suelo |
| 4 | Acepte | progreso con **Cancelar**; mensaje «Se ha creado la aproximación … error ≤ … estimado sobre un conjunto de verificación retenido (no es una cota certificada)»; **Detalles…** con grado, puntos de control, rondas, tolerancia, residuo máximo y RMS (`SAMPLE_RESIDUAL`), estimación retenida (`ESTIMATED`) ≤ ε, estimación del condicionamiento y cota certificada `NOT_COMPUTED`; la línea pasa a **Aproximada** |
| 5 | Inspeccione la curva aproximante (propiedades / inspección de la definición) | «Aproximación de una referencia DXF (≤ ε, estimado).», el aviso «Las medidas se refieren a la aproximación, no a la referencia.» y el **Informe avanzado** con aplicabilidad «aplicable», procedencia (archivo, entidad, capa, resúmenes) y reglas |
| 6 | Mueva un punto de control de esa curva | la curva sigue definida; la inspección dice «No aplicable a la definición actual: derivada de la referencia … en su definición original» y el informe avanzado marca las medidas como historia; la línea de la referencia pasa a **Construcción relacionada modificada** |
| 7 | **Deshacer** | la inspección vuelve a «aplicable» y la línea a **Aproximada** |
| 8 | **Deshacer** otra vez | desaparecen la curva, sus puntos y su lista de nudos (un solo paso); la línea vuelve a **Sin representación CeDG**; **Rehacer** la restituye con la misma procedencia |
| 9 | Guarde, cierre y vuelva a abrir el documento | las referencias, la curva y su procedencia vuelven igual (inspección «aplicable», mismos valores en **Detalles…**); el **Informe de la sesión** está vacío |
| 10 | **Aproximar…** con tolerancia `1e-14` | «No se ha creado nada (TOLERANCE_BELOW_NUMERICAL_FLOOR)»; nada cambia en la construcción, el documento no queda modificado y no hay paso de deshacer nuevo |
| 11 | **Aproximar…** con tolerancia `1e-12` y pulse **Cancelar** durante el progreso | «No se ha creado nada (CANCELLED)» (o el fallo tipado alcanzado antes); nada queda |
| 12 | **Informe de la sesión** | los intentos de esta sesión con su causa, mejor indicador, puntos y rondas; se descarta al cerrar o abrir otro documento |
| 13 | Seleccione la cúbica convertida y pulse **Quitar** | la confirmación indica que se conservará 1 construcción derivada; tras quitarla la curva sigue intacta |
| 14 | Importe `dx1-semicircle-H.dxf` y aproxímela con grado 3 | éxito; la curva conserva la esquina en el nudo doble |

## 4. Qué no debe ocurrir

- Que una aproximación fallida deje puntos, listas o curvas, añada un paso de deshacer o marque
  el documento como modificado.
- Que la tolerancia se aplique sin mostrarse o que la estimación se presente como cota certificada.
- Que una referencia cambie, se mueva al quitar la curva o pase a ser un objeto de la construcción.

## 5. Registro

Anote para cada recorrido: correcto / incorrecto y observaciones. El resultado del smoke lo
registra el autor; esta guía no implica aprobación.
