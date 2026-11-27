# PRE-G9B-MAINT-INTEROP-UX-R1 — guía de smoke focal del autor

| Campo | Valor |
|---|---|
| Línea | `PRE-G9B-MAINT-INTEROP-UX-R1`, instrucción del autor de 2026-11-27 («Encargo A», §6 y §13 A-1) |
| Estado | `AUTHOR_SMOKE = PENDING`. `selfApproved=false`. Esta guía prepara la comprobación; no la registra |
| Informe | [pre_g9b_maint_interop_ux_r1_report.md](pre_g9b_maint_interop_ux_r1_report.md) (candidato exacto, recibos y alcance) |
| Alcance | acceso al gestor de referencias DXF existente, textos de la opción de referencias de la exportación DXF en español e inglés. Los smokes completos de RC, EXP y DXF1 no se repiten (instrucción del autor, Encargo A §6.3) |

## 1. Construir y abrir el candidato

Desde el worktree `C:\DesarrolloyDatos\Areas\ProyectosNoFinanciados\CeDG\GeoCeDG-wt-maint-interop-ux-r1`
con la rama `closeout/pre-g9b-maint-interop-ux-r1`; el candidato técnico es `ec0b9c4aa61a2ca1b0b9a77f974fa9927b3cae31` (árbol `3ba8efb752f0c633711aa9baeee3f5b68553dd45`, resolución focal; el anterior `6fc56d05` queda como historia) y la cabeza de la rama es su descendiente documental (solo el informe, el registro de decisiones y esta guía), con el mismo producto:

```powershell
git -C C:\DesarrolloyDatos\Areas\ProyectosNoFinanciados\CeDG\GeoCeDG-wt-maint-interop-ux-r1 status --short
Set-Location C:\DesarrolloyDatos\Areas\ProyectosNoFinanciados\CeDG\GeoCeDG-wt-maint-interop-ux-r1
.\gradlew.bat :desktop:desktop:runGeoCeDG
```

`git status --short` no debe mostrar nada. Use los archivos DXF de
`source/shared/common-jre/src/test/resources/org/geocedg/common/importer/dxf/`
(`dx1-polynomial-cubic.dxf`, `dx1-quarter-circle-Q.dxf`) copiados a una carpeta de trabajo, y
`fuera-envolvente.dxf` de la [guía EXP](pre_g9b_maint_a_dxf0_exp_author_smoke_guide.md) §1.

## 2. Recorridos

| # | Pasos | Resultado esperado |
|---|---|---|
| 1 | Dibujo nuevo; cree `A=(0,0)` y guarde como `ux-r1.cedg`. Abra **Archivo → Insertar** | La penúltima entrada es **Gestionar referencias DXF…** y la última **Importar referencia DXF…** |
| 2 | **Archivo → Insertar → Gestionar referencias DXF…** sin haber importado nada | Se abre la ventana **Referencias DXF importadas** con la línea «No hay referencias DXF en este documento.» y sus botones; no se pide ningún archivo. Cierre: el título sigue sin marcar cambios y **Deshacer** no ofrece nada nuevo |
| 3 | **Importar referencia DXF…** con las dos splines (identidad); cierre la ventana que aparece. Después **Gestionar referencias DXF…** | La ventana lista las dos referencias con «Sin representación CeDG», sin importar de nuevo |
| 4 | Guarde, abra un dibujo nuevo y abra `ux-r1.cedg` (con los DXF movidos a otra carpeta). **Gestionar referencias DXF…** | Las dos referencias aparecen igual; tras cerrar la ventana el documento sigue sin cambios (título sin marca) |
| 5 | Desde esa ventana: **Detalles…**, **Mostrar/Ocultar**, **Renombrar…**, **Exportación DXF…**, **Quitar** (con confirmación), **Convertir en B-spline** (cúbica), **Aproximar…** (cuarto de circunferencia) | Cada operación se comporta como en los smokes de RC y DXF1; solo las operaciones que cambian algo marcan el documento como modificado, y solo convertir y aproximar crean un paso de **Deshacer** |
| 6 | Abrir y cerrar la ventana varias veces sin tocar nada | Ni la construcción, ni **Deshacer**/**Rehacer**, ni el estado guardado cambian |
| 7 | Con referencias, **Archivo → Exportar geometría 2D como DXF…** en español; marque la casilla de referencias y pulse **Revisar…**; importe antes `fuera-envolvente.dxf` | La casilla dice «Incluir las referencias DXF importadas», la línea «Se incluirán … · … ya están representadas por construcciones y no se duplican», el botón «Revisar…»; la ventana «Revisar las referencias DXF importadas» tiene columnas Nombre, Naturaleza, Estado, Incluir, Notas, la nota «Fuera de la envolvente ensayada con AutoCAD 2026» y el aviso en español tras `AUTOCAD_ENVELOPE_EXCEEDED (WEIGHT_BELOW_ENVELOPE …)`. El resto del diálogo DXF sigue en inglés (limitación conocida de la guía) |
| 8 | Con la interfaz en español, exporte con `fuera-envolvente.dxf` incluida: compare el aviso de la ventana **Revisar…**, el del informe de la exportación (diálogo de preflight y mensaje final) y el campo `autocad_envelope.warning` del sidecar `.manifest.json` | **Revisar…** y el informe muestran el mismo texto español, con `AUTOCAD_ENVELOPE_EXCEEDED` y las condiciones sin traducir; el sidecar lleva el texto canónico inglés de §12.4, igual que antes. Si debe seguir el idioma del producto es la decisión abierta D-UX-1b: anote lo que observe sin darlo por aceptado |
| 9 | Repita 1, 2 y 7 con la interfaz en inglés (acción **Idioma del producto…**) | «Manage DXF References…», «No DXF reference in this document.», «Include imported DXF references», «Review…», «Review imported DXF references», como antes del cambio |

## 3. Qué no debe ocurrir

- Que abrir la ventana cree un paso de **Deshacer**, marque el documento como modificado o
  cambie la construcción o las referencias.
- Que exista una segunda ventana de referencias distinta de la de importación.
- Que se pueda seleccionar una referencia pulsando sobre el dibujo.

## 4. Registro

Anote para cada recorrido `PASS`, `FAIL` u `OBSERVATION` con el commit del candidato. El smoke
del autor es independiente de la aceptación técnica (`STATIC`, `PHASE`, `INTEGRATION`), que no
lo sustituye.
