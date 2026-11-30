# PRE-G9B-MAINT-A-DXF-BATCH — guía de smoke manual del autor (SMK-1 a SMK-9)

| Campo | Valor |
|---|---|
| Incremento | `PRE-G9B-MAINT-A-DXF-BATCH`, importación DXF por lotes con conversión y aproximación opcional (`cedg-dxf-batch-import/v1`, revisión 13) |
| Estado | `AUTHOR_SMOKE = PENDING`. `selfApproved=false`. Esta guía prepara la comprobación; no la registra ni la aprueba |
| Contrato | [`dxf-batch-import.md`](../../geocedg/specs/import/dxf-batch-import.md) §5.3, §11, §12.11, §14 a §16 |
| Matriz | [matriz de validación](pre_g9b_maint_a_dxf_batch_validation_matrix.md) §3 (SMK-1 a SMK-9) |
| Candidato | el que fije el informe de candidato I1; la guía no lo sustituye |

## 1. Archivos de prueba

La matriz prevé el smoke con **los DXF del autor**. Para los casos pequeños sirven además los
archivos ASCII de `source/shared/common-jre/src/test/resources/org/geocedg/common/importer/dxf/`,
copiados a un directorio de trabajo (anote su SHA-256 con `Get-FileHash -Algorithm SHA256 *.dxf`):

| Archivo | Para qué |
|---|---|
| `dx1-polynomial-cubic.dxf` | una referencia polinómica: conversión exacta |
| `dx1-quarter-circle-Q.dxf` | una referencia racional: aproximación |
| `smoke-mixed.dxf` | entidades admitidas, una rechazada por el lector y una `LINE` |
| un DXF del autor con **muchas** splines (cientos) | lote prolongado de SMK-6 y SMK-9 |

## 2. Preparación

1. Construya el candidato y abra GeoCeDG desde ese árbol con un dibujo nuevo y otro con
   construcciones previas (puntos, una circunferencia, una lista), guardado.
2. La acción es la existente **Archivo → Importar referencia DXF…**: tras las unidades y la
   transformación aparece el diálogo **Importación DXF: modo y opciones** con **Solo referencias**
   preseleccionado y, debajo, una vista previa que cambia al cambiar las opciones.

## 3. Recorridos

| Id | Acción | Resultado esperado y señal de defecto |
|---|---|---|
| SMK-1 | Importar `dx1-polynomial-cubic.dxf` con **Solo referencias** | exactamente la importación anterior: referencia visible, informe del lector; no se crea ninguna construcción; Deshacer **no** la elimina. Defecto: cualquier objeto nuevo en Álgebra |
| SMK-2 | Importar un DXF con splines convertibles en **Referencias y construcciones** (aproximación desactivada) | antes de cambiar nada, la **estimación** (referencias admitidas y no admitidas, conversiones, objetos CeDG, intervalo de duración «estimación, no garantía», coste de Deshacer/Rehacer, garantías); **Importar** la acepta. Después, el informe final («Importación completada.», convertidas/aproximadas/conservadas) con **Detalles…**, **Abrir el gestor de referencias** y **Cerrar**; en **Detalles…** cada entidad con su referencia (id y nombre), operación, parámetros y causas; un único **Deshacer** retira juntas referencias y construcciones |
| SMK-3 | Repetir con aproximación activada, `q = 3`, tolerancia propuesta | construcciones aproximadas; en **Detalles…** «Tolerancia eps_r … las medidas siguientes son estimaciones, nunca certificadas», `SAMPLE_RESIDUAL`, `ESTIMATED` y «Cota certificada: NOT_COMPUTED»; las referencias no aproximables quedan como referencias con su causa |
| SMK-4 | **Rehacer** tras deshacer SMK-3 | todo vuelve con los mismos nombres de curvas y las mismas referencias (mismos identificadores en el gestor) |
| SMK-5 | Guardar y reabrir tras el lote y tras su Deshacer | tras el lote: referencias, curvas y procedencia iguales sin el DXF; tras Deshacer: el documento previo, sin referencias del lote |
| SMK-6 | Con el DXF grande: (a) cancelar en la estimación; (b) cancelar mientras dice «Preparando… n / N entidades»; (c) cancelar durante «Importación en curso — cambios provisionales: k / N — quedan unos … s (estimación)»; (d) con aproximación, cancelar durante un ajuste | (a) sin ningún cambio; (b) «Importación cancelada; el documento no ha cambiado.»; (c) mientras se confirma, los objetos nuevos se dibujan **discontinuos y atenuados**; tras Cancelar aparece «Recuperando el documento…» y solo después el mensaje de cancelación; el documento previo intacto, incluido su estado guardado (sin asterisco si estaba guardado); (d) igual. Defecto: objetos provisionales presentados como definitivos, documento modificado tras cancelar, diálogo que desaparece antes de terminar |
| SMK-7 | Tras SMK-2, la exportación DXF de referencias existente | las referencias representadas por construcciones del lote se excluyen por defecto |
| SMK-8 | Repetir SMK-2 y SMK-6 (c) con el idioma en español y en inglés | diálogo de modo y vista previa, estimación, progreso («Importación en curso — cambios provisionales», «Recuperando el documento…», «Finalizando…») e informe con **Detalles…** localizados; ningún `%0` sin sustituir |
| SMK-9 | Ventana real con el documento con construcciones previas y el DXF grande. Durante la confirmación: mover la ventana, abrir menús, atajos (Ctrl+S, Ctrl+Z, Ctrl+C, Supr), arrastrar un archivo a la vista, pulsar el botón de cierre de la ventana principal y del diálogo de progreso, Escape. Cancelar al principio, a la mitad y al final de las porciones; pulsar **Cancelar** durante «Finalizando…». Después: Deshacer, Rehacer, guardar y reabrir | la ventana responde; cada ruta del documento se rechaza con su motivo y ninguna usa, guarda ni exporta el estado provisional; Escape y el cierre del diálogo cancelan y restauran tras «Recuperando el documento…»; el clic durante «Finalizando…» responde «La importación está finalizando; use Deshacer para revertirla.»; un único Deshacer y un Rehacer coherente; la reapertura igual al estado confirmado |

## 4. Comprobaciones adicionales del incremento I1

- **Rechazo por recursos (§15.2).** Un lote cuya memoria prevista no está disponible se rechaza
  antes de cualquier cambio con los recuentos y la oferta **Importar solo referencias**, que
  importa las referencias del mismo archivo; un lote que supera el presupuesto del almacén o el
  límite de 1 024 bytes de un texto se rechaza entero y propone dividir el archivo. En una
  estación normal el primer caso no se reproduce sin un DXF enorme; el comportamiento está
  cubierto por pruebas D.
- **Reproducción del Protocolo de construcción.** Con la reproducción en marcha el lote se
  rechaza antes de mostrar nada (decisión I1 pendiente de revisión autoral: el contrato dice
  «suspendida»; ver el informe de candidato).
- **Informe de la sesión.** Tras un lote, **Informe de la sesión** contiene una línea
  «Importación DXF por lotes de …» con el resultado y los recuentos; se descarta con el documento.

## 5. Registro

Anote para cada recorrido: identidad del candidato (commit y árbol), archivo y SHA-256, idioma,
resultado observado y, si lo hay, la señal de defecto. El resultado autoral se registra en un
documento propio; esta guía no lo presupone.
