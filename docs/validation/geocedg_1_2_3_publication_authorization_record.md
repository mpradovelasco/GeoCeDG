# GeoCeDG 1.2.3 — Registro de la autorización de publicación

```text
autorización  = OPERACIÓN DE PUBLICACIÓN AUTORIZADA POR EL AUTOR (2026-12-02), A FALTA DE LA CONFIRMACIÓN EXACTA DE P
selfApproved  = false     (la decisión es del autor; este registro la transcribe)
etiqueta      = v1.2.3, anotada, sobre 503994b68553940b33b800d0281214eedbbfe8e6 (árbol 3408f843952cd2f40f0c071e47de916dc2429521)
main futuro   = P, el descendiente exclusivamente documental de T que contiene este registro
publicación   = NO REALIZADA al confirmar este registro
FINAL         = NOT EXECUTED (no requerido por el autor)
G9B           = DESIGNED — NOT AUTHORIZED
```

> **Actualización (2026-12-02).** El autor confirmó `P` = `2b1df18ddd62931c09ff44cf788838782e8105c1` (árbol
> `70488ae8dfd9172f4ca4bd38819537ffed805d63`) y 1.2.3 se publicó ese día: [registro de publicación](geocedg_1_2_3_publication_record.md). El bloque anterior
> conserva el estado al confirmarse este registro.

| Campo | Valor |
|---|---|
| Carácter | Registro de la instrucción del autor «GeoCeDG 1.2.3 — Aprobación de R4, cierre de R5 y publicación definitiva». Inscribe sus decisiones, la ejecución local previa y la puerta de autorización exacta. Patrón de [1.2.2](geocedg_1_2_2_publication_authorization_record.md) |
| Fecha | 2 de diciembre de 2026 |
| Texto literal | [anexo A](#anexo-a--instrucción-del-autor-texto-literal); copia en `artifacts/agent/geocedg-1.2.3-r4-r5/author-instruction-publication-2026-12-02.txt` del checkout principal |
| Candidato técnico | `T` = `503994b68553940b33b800d0281214eedbbfe8e6`, árbol `3408f843952cd2f40f0c071e47de916dc2429521`, versión `1.2.3`, fecha `2026-12-01`, PROFILE NC, aprobado el 2026-12-02 ([registro de aprobación](geocedg_1_2_3_author_approval_record.md)) |
| Procedimiento | [expediente de publicación](geocedg_1_2_3_publication_dossier.md) §3–§7 |

## 1. Decisiones del autor

| Tema | Decisión | Inscripción |
|---|---|---|
| R4 y R5 | aprobados R4 y la parte no destructiva de R5 (roadmap, registro de deudas, política de etiquetas, preservación de evidencias y preparación de la reanudación); se mantiene la aprobación del candidato y del smoke | [registro de aprobación](geocedg_1_2_3_author_approval_record.md) §8 |
| Limpieza | grupo A autorizado con salvaguardas (ejecutado: [registro R5](geocedg_1_2_3_r5_operational_closure_record.md) §10); grupo B autorizado sólo tras publicar y verificar; grupo C se conserva; para D1–D15, tabla de recomendaciones y conservación por defecto | registro R5 §10–§11 |
| Título y notas | título de la GitHub Release `GeoCeDG 1.2.3`; cuerpo bilingüe, inglés y después español, con las notas aprobadas y sus correcciones | expediente §2 y §4 |
| K15 | limitación conocida no bloqueante, ligada a la resolución heredada de nombres de herramientas personalizadas; en las notas, verificada contra su evidencia; sin cambio funcional | expediente §2; [registro de deudas](../roadmap/geocedg_debt_register.md) |
| DT-2 | limitación conocida no bloqueante de 1.2.3, con el texto del autor; investigación específica después de publicar para decidir si puede resolverse en 1.2.4. Investigación, diseño, autorización de implementación y validación o distribución en 1.2.4 son pasos distintos; ninguno ha empezado | expediente §2; registro de deudas; roadmap |
| Deudas | se mantienen las de R4; D-MEM-PHYS sin fase definitiva; D-BT74-REG y el endurecimiento de DXF-BATCH aplazados; OBS-123-1 limitación conocida; G9B `DESIGNED — NOT AUTHORIZED`; distribución comercial no autorizada | registro de deudas |
| Etiqueta | `v1.2.3` anotada sobre `T`, con mensaje en inglés que identifique el perfil NC y el commit documental `P` | expediente §5 |
| Publicación | operación autorizada una vez satisfechas las condiciones de la instrucción, con la puerta de §2 | expediente §7 |
| Después de publicar | registro `docs/releases/v1.2.3.release.json`, cierre, roadmap, grupo B, bundles; las obligaciones de los iconos y de la especificación normativa quedan para una versión posterior con alcance propio | §4 |
| Libro | sin cambios en `geocedg_book`; la ficha de transición es sólo informativa | [ficha de transición](geocedg_1_2_3_book_transition_sheet.md) |

## 2. Puerta de autorización exacta

`AGENTS.md` §8.1 exige «express author authorization for the exact candidate and the publication operation», y el
prompt canónico de verificación dice que la promoción «requires a separate explicit author instruction naming the
exact candidate SHA». `P` es el commit que contiene este registro y se crea después de la instrucción del autor,
que no puede nombrarlo. Por eso, según el punto 6.1 de la instrucción, el coordinador completa las operaciones
locales autorizadas, entrega el SHA y el árbol completos de `P` y se detiene hasta una confirmación breve del autor
que los nombre. La etiqueta sobre `T`, que el autor ya nombra, se crea después de la promoción de `main`, porque el
procedimiento exige que `T` sea alcanzable desde `main`. La confirmación se inscribirá en el registro posterior a
la publicación.

## 3. Auditoría previa (2026-12-02)

| Comprobación | Resultado |
|---|---|
| `T` | `503994b68553940b33b800d0281214eedbbfe8e6`, árbol `3408f843952cd2f40f0c071e47de916dc2429521` |
| `source_revision` | `T` en `build-manifest.json` y en `app/geocedg-distribution.json` de la app-image; versión `1.2.3`, fecha `2026-12-01`, perfil `NC` |
| Nueve artefactos | SHA-256 iguales a los del expediente §3; app-image conforme con sus 433 entradas |
| Evidencia congelada | `geocedg-1.2.3-release-evidence` (486), `geocedg-1.2.3-release-docs-static-95966281` (29), `geocedg-1.2.3-obs-123-1-evidence` (3), `geocedg-1.2.3-author-decisions` (5): conformes con sus `SHA256SUMS` |
| `main` | local, `origin/main` y remoto en `b834585fef608dcea9273eb2dd82571505656069`, antecesor de `T` |
| Etiqueta | no existe `v1.2.3` local ni remota |
| Línea documental | `D` `959662811b41fb43a1bc06612cccb6990ed62f79` → R4 `9a98de71c599e9148111cd5fc42bd7408811bcc0` → R5 `217838fbfc7e09a31a7b6711dc9abb4953d8c879` (árbol `51278d945f60d19c9de36eb6c5a10a18c9f3b517`) → `P`. R4 y R5: `STATIC` `ACCEPTED / COMPLETE` y `DOCUMENTARY_ONLY` frente a `T` |
| `P` | sus identidades, su `STATIC` y su clasificación frente a `T` constan en la entrega del coordinador y en el registro posterior a la publicación |

## 4. FINAL

No se ejecuta. El autor decidió el 2026-12-01 que no se requiere para esta release y lo excluye de nuevo en esta
instrucción. La verificación de la release es la aceptada sobre `T`: `STATIC`, `INFRA_UNIT`, `PHASE
PRE-G9B-R6-PLUS-G`, `PHASE PRE-G9B-CU9`, `INTEGRATION` y `PACKAGING` (`CORE + FOCUSED`).

## 5. Después de la confirmación

Procedimiento del expediente §7, pasos 1–8. Después, en un descendiente documental de `P` cuya promoción a `main`
seguirá la misma regla de autorización exacta: el registro de release, la actualización del roadmap y de los
registros de cierre, el grupo B y los bundles. Antes de generar los bundles hay que tener en cuenta que
`docs/upstream/modified-files.yml` no registra un fichero upstream modificado (`LayerManager.java`) además de 105
ficheros nuevos bajo `org/geocedg`; el generador de bundles rechaza una ruta upstream modificada sin registrar cuando un perfil la selecciona, y
este registro no relaja esa regla.

## Anexo A — instrucción del autor, texto literal

Recibida en la conversación el 2026-12-02. Copia en
`artifacts/agent/geocedg-1.2.3-r4-r5/author-instruction-publication-2026-12-02.txt` (SHA-256 `a1f5a3d4f6314c0b1020d753462e8164d14a4b2cab7f834d40d9357615307ffc`).

```text
GeoCeDG 1.2.3 — Aprobación de R4, cierre de R5 y publicación definitiva
1. Decisiones y aprobación autoral
APRUEBO R4 y los resultados de la parte no destructiva de R5.
Acepto la consolidación del roadmap, el registro de deudas, la política de etiquetas, la preservación de evidencias y la preparación de la futura reanudación del proyecto.
Mantengo íntegramente mi aprobación del candidato técnico de GeoCeDG 1.2.3 y del smoke autoral satisfactorio.
Identidad técnica T:

* Commit: `503994b68553940b33b800d0281214eedbbfe8e6`.
* Tree: `3408f843952cd2f40f0c071e47de916dc2429521`.
* Versión: 1.2.3.
* Fecha de versión: 2026-12-01.
* Perfil de distribución: NC.

AUTORIZO completar R5, preparar el cierre definitivo y proceder a la publicación de GeoCeDG 1.2.3 conforme a las condiciones de esta instrucción y a la política de publicación vigente.
La autorización no comprende modificaciones del producto, reconstrucción de los paquetes, ejecución de FINAL ni inicio de nuevas fases de desarrollo.
2. R5 — Limpieza definitiva
2.1. Grupo A
Sí, autorizo ejecutar el grupo A de eliminaciones identificado en el registro R5.
Aplicar las siguientes salvaguardas:

* Comprobar inmediatamente antes de cada eliminación que se mantienen las condiciones de redundancia y seguridad acreditadas.
* No utilizar opciones forzadas.
* No eliminar trabajos exclusivos, modificaciones pendientes ni evidencias sin preservar.
* Comprobar la integridad de las copias de evidencia antes de eliminar sus ubicaciones originales.
* En `%TEMP%`, eliminar exclusivamente elementos cuya pertenencia a GeoCeDG esté acreditada. No utilizar la antigüedad como único criterio.
* No afectar a Codex, Claude, otros proyectos ni procesos activos.
* Respetar las restricciones vigentes de AGENTS.md, incluidas las relativas a CLAUDE.md y a la retirada de worktrees completos.
* Preservar todos los paquetes históricos publicados, especialmente `artifacts/12n`.

Si un elemento no satisface las condiciones, conservarlo e identificar el motivo.
Registrar las eliminaciones efectivas, las omitidas y el espacio recuperado.
2.2. Grupo B
Autorizo igualmente ejecutar el grupo B después de que la publicación de 1.2.3 haya concluido y se haya verificado satisfactoriamente.
Antes de eliminar cada rama o worktree, comprobar:

* Que los commits relevantes permanecen accesibles desde referencias durables.
* Que T permanece alcanzable mediante la etiqueta publicada.
* Que los registros documentales permanecen accesibles desde `main`.
* Que no existen trabajos exclusivos ni evidencias necesarias sin preservar.
* Que no se encuentra en uso.

No eliminar prematuramente las ramas P0 o release ni sus worktrees.
2.3. Grupos C y D
Mantener los elementos del grupo C.
Respecto a D1–D15, presentar una tabla compacta con la recomendación de destino de cada elemento.
No deseo prolongar el cierre por decisiones de limpieza que puedan diferirse sin consecuencias.
Como criterio por defecto:

* Conservar los elementos que contengan trabajos exclusivos o información no suficientemente caracterizada.
* Conservar stashes, ramas remotas y referencias especiales cuya eliminación no haya sido expresamente autorizada.
* Identificar las compilaciones intermedias y residuos que podrían eliminarse posteriormente.
* No utilizar operaciones destructivas para conseguir artificialmente un inventario vacío.

La existencia de elementos conservados del grupo D no constituye un bloqueo para publicar 1.2.3, salvo que se identifique un problema material de integridad, licencias o reproducibilidad.
3. Notas de release y decisiones sobre limitaciones
3.1. Título e idioma
El título de la GitHub Release será sencillamente:
GeoCeDG 1.2.3
El cuerpo de la publicación será bilingüe, inglés seguido de español, utilizando las notas EN/ES previamente aprobadas.
El título se refiere exclusivamente a la publicación del software y no al proyecto editorial.
Mantener las correcciones previamente aprobadas sobre compatibilidad, OBS-123-1 y D-O9.
3.2. K15
Acepto K15 como limitación conocida no bloqueante, asociada al mecanismo heredado de resolución de nombres de herramientas personalizadas de GeoGebra.
Debe quedar documentada en las notas de release y en los registros pertinentes.
Verificar su formulación contra la evidencia original.
No considero prioritario modificar actualmente el mecanismo de resolución de comandos o macros. No realizar ninguna modificación funcional relacionada con K15.
3.3. DT-2
Acepto DT-2 como limitación conocida no bloqueante para 1.2.3.
Incluirla en las notas EN/ES con una formulación precisa, comprensible y limitada al comportamiento verificado:
Determinadas entidades SPLINE cerradas guardadas de nuevo por AutoCAD, que presentan la combinación de indicadores `70 = 15`, no son admitidas por el importador DXF actual.
No extender esta limitación a todas las splines cerradas, periódicas o racionales.
No atribuir al archivo DXF una incorrección que no se haya demostrado.
No proponer manipulaciones de los indicadores, pesos o nudos como solución práctica sin evidencia de conservación geométrica.
He decidido abordar DT-2 mediante una investigación específica después de publicar 1.2.3, con el objetivo de determinar si puede resolverse correctamente en una futura versión 1.2.4.
Registrar esta prioridad autoral en el roadmap y en el registro de deudas.
Distinguir:

* La decisión de investigar DT-2 posteriormente.
* El diseño de una posible solución.
* Su futura autorización de implementación.
* Su validación y eventual distribución en 1.2.4.

No iniciar todavía dicha investigación ni implementar ninguna corrección.
4. Consolidación de las restantes deudas
Mantener las deudas y limitaciones reconciliadas en R4.
Sin abrir nuevas campañas de verificación, identificar sucintamente en el informe final:

* La causa conocida de D-CU2 y por qué impediría actualmente una verificación FINAL satisfactoria.
* El alcance de las omisiones o exclusiones de `modified-files.yml` y su posible impacto sobre los bundles.
* El estado de las 13 contradicciones entre fuentes.
* Los indicadores de BT-74 que, en su caso, permanezcan sin cobertura.

No resolver estas deudas ahora.
Mantener:

* D-MEM-PHYS como deuda de caracterización, sin asignarle todavía una fase definitiva.
* D-BT74-REG y el endurecimiento adicional de DXF-BATCH aplazados.
* OBS-123-1 como limitación conocida no bloqueante.
* G9B como `DESIGNED — NOT AUTHORIZED`.
* La distribución comercial como no autorizada.

La investigación futura de DT-2 será una actuación focal, independiente de G9B y del incremento general de endurecimiento, sin prejuzgar dependencias técnicas que puedan identificarse durante su análisis.
5. Preparación del candidato documental definitivo
Incorporar las decisiones de esta instrucción a los registros versionados y al expediente de publicación.
Mantener T y sus artefactos absolutamente inalterados.
Recuperar la identidad completa de la cabeza documental R5 `217838fb` y de los nuevos descendientes que se produzcan.
Obtener el candidato documental definitivo P que se promoverá a `main`.
Comprobar:

* SHA completo y árbol de P.
* Ascendencia de T respecto de P.
* Ascendencia del `main` remoto respecto de P.
* Estado limpio de los worktrees.
* Clasificación `DOCUMENTARY_ONLY` respecto de T.
* STATIC u otras comprobaciones estrictamente exigidas por el clasificador vigente.
* Integridad de los nueve artefactos congelados.
* Integridad de la app-image y de las evidencias preservadas.
* Coherencia del expediente de publicación.

No repetir las verificaciones técnicas aceptadas sobre T.
No ejecutar FINAL.
6. Publicación de GeoCeDG 1.2.3
Autorizo la operación de publicación de GeoCeDG 1.2.3, una vez satisfechas las condiciones anteriores.
La identidad de la etiqueta queda fijada definitivamente:

* Etiqueta anotada: `v1.2.3`.
* Commit etiquetado: `503994b68553940b33b800d0281214eedbbfe8e6`.
* Árbol etiquetado: `3408f843952cd2f40f0c071e47de916dc2429521`.

La identidad del código fuente etiquetado debe coincidir exactamente con `source_revision`, con la identidad técnica incrustada en el producto y con el commit que produjo los binarios.
El mensaje de la etiqueta será en inglés, siguiendo el expediente actualizado, e identificará el perfil NC y el commit documental que contiene los registros de aprobación y autorización.
El futuro `main` apuntará a P, descendiente documental de T.
6.1. Puerta de autorización exacta
Respetar AGENTS.md §8.1 y los contratos vigentes.
Si la política exige que mi autorización nombre literalmente el SHA completo y el árbol del candidato documental P, y estos se generan después de esta instrucción, detenerse exclusivamente en esa puerta.
En tal caso:

* Completar previamente todas las operaciones locales autorizadas.
* Proporcionar el SHA y el árbol completos de P.
* Presentar una única solicitud breve de confirmación de publicación.

No modificar ni relajar la política para interpretar esta autorización como una autorización genérica de candidatos futuros.
Si las condiciones normativas de autorización exacta ya están satisfechas, continuar automáticamente.
6.2. Operación remota
Ejecutar el procedimiento canónico de publicación recogido en el expediente.
En particular:

1. Consultar el estado vivo de `origin/main`.
2. Confirmar que no existen cambios remotos incompatibles.
3. Promover `main` mediante avance rápido no forzado.
4. Verificar la identidad de `main` local y remoto.
5. Crear y publicar la etiqueta anotada `v1.2.3` sobre T.
6. Verificar el commit y árbol de la etiqueta local y remota.
7. Preparar la GitHub Release inicialmente como borrador.
8. Subir exclusivamente los artefactos NC congelados y los documentos auxiliares previstos.
9. Comprobar nombres, tamaños, hashes y digests de los activos.
10. Publicar la GitHub Release cuando todas las comprobaciones sean satisfactorias.
11. Verificar posteriormente su disponibilidad pública y la correspondencia exacta de las referencias y los artefactos.

No reconstruir, sustituir ni modificar los paquetes.
No modificar releases anteriores ni etiquetas históricas.
No realizar force-push ni alterar las protecciones de ramas.
Si existe un fallo material o una publicación parcial, conservar el estado y la evidencia, identificar exactamente qué operaciones se han realizado y detener las actuaciones incompatibles. No improvisar una reparación destructiva.
7. Registro y cierre pospublicación
Una vez publicada y verificada efectivamente la release:

* Crear el registro canónico `docs/releases/v1.2.3.release.json`, conforme al esquema vigente.
* Distinguir T, P, la identidad de la etiqueta y los commits documentales posteriores.
* Registrar la fecha real de publicación, diferenciándola de la fecha de versión 2026-12-01.
* Comprobar la compatibilidad con el puente técnico-editorial.
* Actualizar los registros de cierre y el roadmap.
* Completar el grupo B de limpieza autorizado.
* Registrar las eliminaciones y los elementos conservados.
* Comprobar nuevamente la accesibilidad de las evidencias históricas y del candidato publicado.

Los commits documentales posteriores y su eventual promoción a `main` también deberán respetar la política de autorización vigente. Agrupar las operaciones en la medida permitida por los contratos.
7.1. Metadatos de los iconos y política normativa
Mantener registradas las obligaciones de:

* Actualizar posteriormente el estado textual de los cinco iconos aprobados en `assets-manifest.yml`.
* Incorporar la política de etiquetas a la especificación normativa de packaging, si procede.

No alterar retroactivamente T ni los paquetes de 1.2.3.
No mezclar automáticamente estas modificaciones con el cierre documental si afectan a las entradas de construcción o exigen verificaciones adicionales.
Podrán considerarse en la preparación de la siguiente versión, mediante autorización y alcance explícitos.
7.2. Bundles
Una vez establecido el `main` pospublicación, actualizar `bundle_knowledge` y `bundle_source` mediante los mecanismos canónicos existentes.
Identificar exactamente el commit y árbol representados.
Comprobar su integridad, completitud contractual y trazabilidad.
Si las omisiones de `modified-files.yml` u otra deuda impiden generar un bundle que satisfaga su contrato, no relajar el verificador ni presentar una cobertura incompleta como satisfactoria.
Conservar los bundles anteriores hasta verificar sus sustitutos.
No convertir la regeneración de bundles en una campaña de mantenimiento del producto.
8. Separación del proyecto editorial
No modificar `geocedg_book`.
La ficha de transición editorial tendrá carácter exclusivamente informativo y técnico.
No decidir:

* El título del libro.
* Su estructura.
* Los capítulos que incorporarán las nuevas funcionalidades.
* Sus ejemplos, contenidos o prioridades de redacción.
* La autorización de fases editoriales.

Coordinaré personalmente estas decisiones con otro asistente, en el contexto específico del proyecto editorial.
El objetivo de esta sesión es entregar un baseline técnico publicado, verificable y estable.
9. Preparación de la siguiente actuación: DT-2
Después de publicar 1.2.3, la siguiente actuación técnica que deseo considerar es la investigación específica de DT-2.
Dejar identificadas, mediante referencias a los registros existentes:

* La evidencia original del problema.
* Los archivos DXF utilizados para reproducirlo, si se conservan.
* El incremento donde se identificó.
* Los contratos y ADR relacionados.
* Las pruebas y limitaciones conocidas.

No iniciar nuevos experimentos ni modificar el producto.
La investigación tendrá una instrucción específica posterior y podrá conducir, si sus resultados lo justifican, a una corrección focal para GeoCeDG 1.2.4.
No establecer todavía como hecho que DT-2 tenga una solución determinada.
10. Entregable y condición de parada
Presentar un informe ejecutivo conciso con:

1. Cierre de R4 y R5.
2. Eliminaciones realizadas y elementos conservados.
3. Decisiones restantes D1–D15, con recomendación.
4. Identidades completas de T y P.
5. Verificaciones documentales realizadas.
6. Confirmación de inmutabilidad de los artefactos.
7. Resultado de la publicación y URL de la GitHub Release, si se completó.
8. Registro de release y auditoría remota.
9. Estado de la limpieza pospublicación.
10. Estado e identidad de los bundles.
11. Deudas pendientes y eventuales bloqueos.
12. Referencias de partida para la futura investigación DT-2.

Continuar automáticamente entre las actuaciones expresamente autorizadas, siempre que se satisfagan sus condiciones objetivas y normativas.
Solicitar intervención autoral únicamente ante una autorización exacta obligatoria, una decisión material no resuelta o un defecto que impida continuar.
No iniciar DT-2, G9B ni ninguna nueva fase de desarrollo en esta sesión.
El objetivo es completar la publicación y el cierre operativo de GeoCeDG 1.2.3, dejando preparada la posterior investigación específica de DT-2.
```
