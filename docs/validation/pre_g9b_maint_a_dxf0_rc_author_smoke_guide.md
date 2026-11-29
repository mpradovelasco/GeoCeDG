# PRE-G9B-MAINT-A-DXF0-RC — guía de smoke manual del autor

| Campo | Valor |
|---|---|
| Incremento | `PRE-G9B-MAINT-A-DXF0-RC`, almacén documental `R-c` de referencias DXF importadas (`cedg-reference-store/v1` R4, ADR 0044, decisión D-R4-1) |
| Estado | `AUTHOR_SMOKE = PENDING`. `selfApproved=false`. Esta guía prepara la comprobación; no la registra |
| Informe del candidato | [pre_g9b_maint_a_dxf0_rc_candidate_report.md](pre_g9b_maint_a_dxf0_rc_candidate_report.md) |
| Corrección (2026-11-27) | `PRE-G9B-MAINT-INTEROP-UX-R1`, instrucción del autor (Encargo A §6.3): el recorrido 9 ya no exige guardar como `.ggb`; Classic permite guardar como `.cedg` y el objetivo es comprobar que conserva las referencias de forma opaca. El resultado del smoke comunicado por el autor está en la entrada AD-7 del [registro de decisiones de INTEROP](pre_g9b_maint_interop_author_decisions.md) |

## 1. Archivos de prueba

Use los archivos DXF ASCII de la carpeta
`source/shared/common-jre/src/test/resources/org/geocedg/common/importer/dxf/` (copiados a un
directorio de trabajo, con su SHA-256 anotado con `Get-FileHash -Algorithm SHA256 *.dxf`):

| Archivo | Para qué |
|---|---|
| `dx1-polynomial-cubic.dxf` | referencia polinómica (cúbica, nudo interior simple) |
| `dx1-quarter-circle-Q.dxf` | referencia racional (cuarto de circunferencia, pesos explícitos) |
| `smoke-mixed.dxf` | varias referencias y una entidad rechazada |

Para el recorrido 11 necesita la imagen aislada de GeoCeDG 1.2.2 (la misma de la
caracterización C-2 de RC-S0) y para el recorrido 9 la sesión de diagnóstico Classic del
candidato (**Archivo → Abrir sesión de diagnóstico Classic**).

## 2. Preparación

1. Construya el candidato y abra GeoCeDG desde ese árbol con un dibujo nuevo.
2. Cree algún objeto de construcción (por ejemplo `A=(0,0)`) y anote el estado de **Deshacer**.

## 3. Recorridos

| # | Pasos | Resultado esperado |
|---|---|---|
| 1 | **Archivo → Insertar → Importar referencia DXF…**: importar `dx1-polynomial-cubic.dxf` y después `dx1-quarter-circle-Q.dxf` con la transformación identidad | Informes de importación; la ventana **Referencias DXF importadas** (sin «(esta sesión)») lista una spline polinómica y una racional con el texto «Referencias de solo lectura que se guardan con el documento». El título de la ventana marca el documento como modificado; **Deshacer** no cambia |
| 2 | Seleccionar la cúbica y **Mostrar/Ocultar**; seleccionar la racional y **Renombrar…** a «Perfil sur»; **Exportación DXF…** → «No incluir nunca» en una de ellas | La cúbica deja de dibujarse; la lista muestra «Perfil sur» y la preferencia; **Deshacer**/**Rehacer** no cambian nada de las referencias |
| 3 | **Detalles…** de cada referencia | «Referencia importada, solo lectura; guardada en el documento», naturaleza, visibilidad, exportación DXF; en detalles: identificador en el documento (32 hexadecimales), grupos de normal 210/220/230 leídos («none / (0.0, 0.0, 1.0)» para estos archivos), uso del almacén y presupuesto (10000 referencias, 1500000 valores, 35740000 bytes) |
| 4 | **Archivo → Guardar** como `rc-smoke.cedg` | No aparece ningún aviso de «solo de sesión»; el título deja de marcar cambios |
| 5 | Mover el archivo DXF original a otra carpeta (o renombrarlo) | — |
| 6 | **Archivo → Nuevo** y **Abrir** `rc-smoke.cedg` | Las dos referencias reaparecen sin el DXF, en el mismo orden, con «Perfil sur», la cúbica oculta y la preferencia guardada; los **Detalles…** coinciden con los del recorrido 3 (mismo identificador); el documento abierto no está modificado |
| 7 | Comprobación de integridad: **Guardar como** `rc-smoke-2.cedg` y comparar con el original la entrada `geocedg_references.xml` de ambos (por ejemplo abriendo los dos `.cedg` como ZIP) | La entrada existe una sola vez, justo antes de `geogebra.xml`, y es idéntica byte a byte en los dos archivos |
| 8 | **Quitar** una referencia | Pide confirmación («¿Quitar la referencia … del documento? No se puede deshacer.»); tras aceptar, la referencia desaparece, la construcción no cambia y el documento queda modificado. Guardar y reabrir: queda una referencia |
| 9 | Abrir `rc-smoke.cedg` en la sesión de diagnóstico Classic, añadir un punto, **Guardar** y después **Guardar como** con otro nombre (Classic propone `.cedg`, que es válido; `.ggb` también lo es: la extensión no es el objeto de este recorrido); cerrar Classic y abrir ambos archivos en GeoCeDG | Classic abre el documento (las referencias no se dibujan allí); los dos archivos guardados por Classic reabren en GeoCeDG con las referencias intactas: Classic las conserva de forma opaca en cualquier ruta de guardado |
| 10 | Copiar `rc-smoke.cedg` a `rc-smoke-v2.cedg`, abrirlo como ZIP y cambiar en `geocedg_references.xml` `contract="cedg-reference-store/v1"` por `contract="cedg-reference-store/v2"`; con `rc-smoke.cedg` abierto en GeoCeDG, **Abrir** `rc-smoke-v2.cedg` | Mensaje que nombra `UNSUPPORTED_STORE_VERSION` y dice que se conserva el documento anterior; el documento abierto, sus referencias, el archivo actual y el estado guardado siguen como estaban; `rc-smoke-v2.cedg` no se modifica |
| 11 | Abrir `rc-smoke.cedg` en GeoCeDG 1.2.2 aislado, guardar como `rc-smoke-122.cedg` y abrir este en el candidato | 1.2.2 abre la construcción e ignora las referencias; el archivo re-guardado por 1.2.2 ya no las contiene (pérdida declarada en el contrato §11 y en la guía) |
| 12 | Importar `smoke-mixed.dxf` dos veces | Seis referencias con identificadores distintos; el segundo informe avisa `SAME_DATA_AS_REFERENCE` sin fusionar nada |
| 13 | **Insertar archivo** `rc-smoke.cedg` en otro dibujo | Los objetos se insertan; las referencias no; un aviso de la barra de estado dice cuántas no se insertaron |
| 14 | Recalcular el SHA-256 de los archivos DXF | Idéntico al anotado: el archivo nunca se modifica |
| 15 | Repetir 1, 3 y 8 con la interfaz en inglés | Textos en inglés («Imported reference, read-only; saved in the document», «Rename…», «DXF export…») |

## 4. Registro

Anote para cada recorrido `PASS`, `FAIL` u `OBSERVATION` con la versión del candidato. El
smoke del autor es independiente de la aceptación técnica (`STATIC`, `PHASE`, `INTEGRATION`),
que no lo sustituye.
