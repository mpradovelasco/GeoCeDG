# PRE-G9B-MAINT-A-DXF0-EXP — guía de smoke manual del autor

| Campo | Valor |
|---|---|
| Incremento | `PRE-G9B-MAINT-A-DXF0-EXP`, exportación DXF separada de referencias importadas (`cedg-reference-export/v1`, ADR 0045, enmiendas RX-A1 y RX-A2 autorizadas por decisión autoral y pendientes de revisión autoral) |
| Estado | `AUTHOR_SMOKE = PENDING`. `selfApproved=false`. Esta guía prepara la comprobación; no la registra. Conformidad externa: ningún fallo de AutoCAD dentro de la envolvente RX-A2; los dos fallos dentro de la envolvente RX-A1 siguen registrados como evidencia negativa (informe del candidato §4) |
| Informe del candidato | [pre_g9b_maint_a_dxf0_exp_candidate_report.md](pre_g9b_maint_a_dxf0_exp_candidate_report.md) |

## 1. Archivos de prueba

Copie a un directorio de trabajo, anotando su SHA-256 (`Get-FileHash -Algorithm SHA256 *.dxf`):

| Archivo | Para qué |
|---|---|
| `source/shared/common-jre/src/test/resources/org/geocedg/common/importer/dxf/dx1-quarter-circle-Q.dxf` | referencia racional (cuarto de circunferencia) |
| `source/shared/common-jre/src/test/resources/org/geocedg/common/importer/dxf/dx1-polynomial-cubic.dxf` | referencia polinómica |
| `fuera-envolvente.dxf` (créelo con el texto de abajo, finales de línea LF o CRLF) | referencia racional con pesos `1.0E-9`, fuera de la envolvente AutoCAD |
| `riesgo-relativo.dxf` (créelo con el segundo texto de abajo) | referencia polinómica abierta con extremos a `5.0E-9` (C1) y un tramo `[100, 100.5]` (C2), fuera de la envolvente RX-A2 |

```text
0
SECTION
2
HEADER
9
$ACADVER
1
AC1015
0
ENDSEC
0
SECTION
2
ENTITIES
0
SPLINE
5
2C
100
AcDbEntity
8
PLANO
100
AcDbSpline
70
12
71
2
72
6
73
3
74
0
40
0
40
0
40
0
40
1
40
1
40
1
41
1.0E-9
41
0.7071067811865476E-9
41
1.0E-9
10
1
20
0
30
0
10
1
20
1
30
0
10
0
20
1
30
0
0
ENDSEC
0
EOF
```

`riesgo-relativo.dxf`:

```text
0
SECTION
2
HEADER
9
$ACADVER
1
AC1015
0
ENDSEC
0
SECTION
2
ENTITIES
0
SPLINE
5
2D
100
AcDbEntity
8
PLANO
100
AcDbSpline
70
8
71
2
72
8
73
5
74
0
40
0
40
0
40
0
40
100
40
100.5
40
200
40
200
40
200
10
0
20
0
30
0
10
1
20
1
30
0
10
2
20
0
30
0
10
3
20
1
30
0
10
5.0E-9
20
0
30
0
0
ENDSEC
0
EOF
```

Para el recorrido 7 necesita AutoCAD 2026 (o AutoCAD Core Console 2026, `ACADVER` 25.1).
Mientras no exista la operación A-DXF1 en el producto, los estados «Convertida», «Aproximada»
y «Construcción relacionada modificada» no se pueden producir desde la interfaz: las pruebas
automáticas los cubren con bloques de procedencia inyectados.

## 2. Preparación

1. Construya el candidato y abra GeoCeDG desde ese árbol con un dibujo nuevo (exportación DXF
   extendida activa, la opción por omisión).
2. **Archivo → Insertar → Importar referencia DXF…**: importe `dx1-quarter-circle-Q.dxf` y
   `dx1-polynomial-cubic.dxf` con la transformación identidad.

## 3. Recorridos

| # | Pasos | Resultado esperado |
|---|---|---|
| 1 | Cree `s=Segment((0,0),(3,1))`. **Archivo → Exportar geometría 2D como DXF…** con las opciones por omisión (casilla **Include imported DXF references** sin marcar); guarde `sin-referencias.dxf` | Igual que antes del incremento: solo el segmento; ninguna `SPLINE`; no aparece capa `GEOCEDG_REF`; si hay sidecar, dice `"schema_version":3` |
| 2 | Repita con la casilla marcada; observe la línea de resumen y abra **Review…** | «2 will be included · 0 are already represented by constructions and are not duplicated»; **Review…** lista las dos referencias, naturaleza y «No CeDG representation», ambas con **Include** marcado; avisos «References are written as SPLINE…» y «A sidecar file will be created.» |
| 3 | Acepte y guarde `con-referencias.dxf` | El informe final lista el segmento y las dos referencias escritas; junto al DXF aparece `con-referencias.dxf.manifest.json` con `"schema_version":4` y `external_references` con las dos referencias (`fidelity` `reference_definition`, `dxf_handle`, definición, procedencia, `autocad_envelope` con `"inside":true`) |
| 4 | Abra `con-referencias.dxf` en un editor de texto | Después de la entidad del segmento, dos `SPLINE` en la capa `GEOCEDG_REF` con el comentario `999 GeoCeDG imported reference <id> …; not CeDG construction geometry`; la racional con `70 = 12` y códigos `41`; la polinómica con `70 = 8` sin `41`; normal `210/220/230 = 0.0/0.0/1.0` |
| 5 | Borre el segmento (documento sin objetos). Exporte con la casilla marcada; después con la casilla sin marcar; después con **Objetos: Current selection** y nada seleccionado | Con la casilla: se escribe un DXF solo con las dos `SPLINE` y su sidecar. Sin la casilla: «The selected export population is empty.» y el diálogo vuelve a abrirse, sin archivo |
| 6 | **Review…**: desmarque la cúbica; exporte. Después, en la ventana de referencias, **Exportación DXF…** → «No incluir nunca» para la racional y exporte otra vez con la casilla marcada | Primera exportación: solo la racional; el sidecar registra la cúbica en `excluded` con `USER_EXCLUDED`. Segunda: la racional en `excluded` con `PREFERENCE_EXCLUDED`; si no queda nada escribible: mensaje que nombra las dos poblaciones, sin archivo. Exportar nunca marca el documento como modificado |
| 7 | Abra `con-referencias.dxf` en AutoCAD 2026 y ejecute `AUDIT` sin corregir; liste las splines (`LIST`) | Se abre sin reparación; `AUDIT` 0 errores; dos splines (grado 2 racional con pesos, grado 3 polinómica) en la capa `GEOCEDG_REF`, con los puntos de control escritos |
| 8 | Importe `fuera-envolvente.dxf`; exporte con la casilla marcada y abra **Review…** | La fila de la referencia dice «Outside the tested AutoCAD 2026 envelope» y el panel inferior muestra `AUTOCAD_ENVELOPE_EXCEEDED (WEIGHT_BELOW_ENVELOPE WEIGHT[0] = 1.0E-9)` con el aviso «AutoCAD may reject this spline or the whole drawing, stop responding while opening it, or significantly change its geometry»; **Include** sigue marcado; la exportación se completa y el sidecar lleva el aviso para esa referencia escrita; el DXF conserva `41 = 1.0E-9` sin cambios |
| 8b | Importe `riesgo-relativo.dxf`; exporte con la casilla marcada y abra **Review…** | La fila dice «Outside the tested AutoCAD 2026 envelope»; el panel muestra `AUTOCAD_ENVELOPE_EXCEEDED (CLOSURE_GAP_BELOW_ENVELOPE CONTROL_POINT_X[4] = 5.0E-9; RELATIVE_SPAN_BELOW_ENVELOPE KNOT[3] = 0.5)` y, tras el aviso general, «Inferred closure: AutoCAD may treat this open spline as closed.» y «Geometric deviation: …»; **Include** sigue marcado; el sidecar lleva en `autocad_envelope` las dos condiciones con su `risk` (y `knot_magnitude` `100.5` en C2); el DXF conserva los nudos `100` y `100.5`, el extremo `5.0E-9` y `70 = 8` sin cambios |
| 9 | Cierre GeoCeDG y ábralo con `--enableExtendedDxf=false`; abra un documento con referencias y exporte DXF | El diálogo heredado (G5) no ofrece la casilla; con documento vacío muestra «The selected export population is empty.»; nunca escribe referencias |
| 10 | Recalcule el SHA-256 de los DXF de origen | Idéntico al anotado: los archivos de origen nunca se modifican |

## 4. Registro

Anote para cada recorrido `PASS`, `FAIL` u `OBSERVATION` con la versión del candidato. El smoke
del autor es independiente de la aceptación técnica (`STATIC`, `PHASE`, `INTEGRATION`) y de la
puerta de conformidad externa, que no lo sustituyen.
