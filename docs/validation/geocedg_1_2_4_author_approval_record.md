# GeoCeDG 1.2.4 — Registro de la aprobación autoral del candidato de release

| Campo | Valor |
|---|---|
| Fecha | 2026-12-03 |
| Naturaleza | Registro literal de la instrucción del autor «GeoCeDG 1.2.4 — Aprobación autoral definitiva, publicación y cierre operativo» (anexo A) y de las comprobaciones previas que exige. `selfApproved=false`: la aprobación es del autor; este registro no añade ninguna |
| Candidato aprobado | `T2` = `b1cdd454b44da1214c3e0b370e15b5e5c859fa4e` (árbol `bbc8b3c8f72ec098cade260d556f58601682e4df`) |
| Transcripción | `artifacts/agent/geocedg-1.2.4-publication/author-approval-2026-12-03.md` del checkout principal (no versionada), SHA-256 `b801458f6bd0b6bb11b4d897ef91a74b201121e605c366cf09718458a441089b`; el anexo A es su contenido íntegro |
| Expedientes | [registro del candidato](geocedg_1_2_4_release_candidate_record.md) (§22 para la corrección R1) y [expediente de publicación](geocedg_1_2_4_publication_dossier.md) |
| Continuación | publicación ejecutada el 2026-12-03 tras la autorización exacta del autor: [registro de publicación](geocedg_1_2_4_publication_record.md) |

## 1. Decisión

El autor comunica que ha realizado satisfactoriamente el smoke autoral de GeoCeDG 1.2.4 sobre el candidato empaquetado
`T2`, incluida la comprobación RA-1 de interoperabilidad con AutoCAD, y aprueba expresamente el candidato técnico `T2`
y su alcance funcional, científico, normativo y operativo, con las aceptaciones enumeradas en el anexo A (DT-2 opción R,
D-CU2 con B-1, recuperación de inventarios y de la verificación integral, bloque C, política de bundles, nuevo modelo de
referencia, los tres modelos versionados, regla de autosuficiencia y su comprobación preventiva, segundo `FINAL`,
`PACKAGING`, D-PKG-VERIFY, smoke empaquetado, instalación y actualización desde 1.2.3, y OBS-124-11 como observación no
bloqueante). Confirma la fecha de versión `2026-12-02`, distinta de la fecha efectiva de publicación. Autoriza preparar y
ejecutar el cierre y la publicación de GeoCeDG 1.2.4, PROFILE NC, bajo la política de autorización exacta. No autoriza
reconstruir los paquetes, modificar `T2` ni otra campaña `FINAL`.

**Smoke autoral y RA-1:** resultado **satisfactorio**, tal como lo comunica el autor. El autor no ha comunicado
detalles experimentales (variantes de RA-1, valor de `SPLPERIODIC`, texto de `LIST`, ficheros); este registro no los
supone ni los completa. RA-1 pasa de «no realizada» a «realizada por el autor, satisfactoria».

## 2. Estados que este registro distingue

| Estado | Situación |
|---|---|
| Verificación técnica de `T2` | completa: segunda campaña `FINAL` `ACCEPTED / COMPLETE` con recibo, `PACKAGING`, D-PKG-VERIFY, smoke, Sandbox (registro del candidato §22) |
| Aprobación autoral del candidato | **dada** el 2026-12-03 (anexo A) |
| Autorización de publicación | dada para la operación, condicionada a la confirmación exacta de `T2` y de `P` (anexo A, §6.1; `AGENTS.md` §8.1) |
| Publicación | no realizada en la fecha de este registro |
| Bundles definitivos | autorizados después de la publicación; **no generados**. No se declaran resueltos hasta generarlos y verificarlos sobre el baseline publicado |
| Primera campaña `FINAL` (sobre `T`) | `REJECTED_VERIFICATION_CORE / INCOMPLETE`, resultado histórico sin reinterpretar (registro del candidato §16) |

## 3. Identidades comprobadas (2026-12-03)

| Elemento | Identidad | Comprobación |
|---|---|---|
| `T2` | `b1cdd454b44da1214c3e0b370e15b5e5c859fa4e`, árbol `bbc8b3c8f72ec098cade260d556f58601682e4df` | coincide con `candidate_commit`/`candidate_tree` del recibo `FINAL` `22cec0dfabdc460d1fe69c82a959574b106408d64cca96d68dc1b0f488cebd74` (ejecución `verification-0b5c3418747542138314c863a8951399`; `accepted_report_hash` `441e0e67…`, recalculado) |
| `D2` | `fcccfaa07ae38c02035b1726782d46bd35bb820d`, árbol `a9694f61169eadfe66860e8f2d50c694af5bb134` | hijo de `T2`; `documentary-descendant.ps1` = `DOCUMENTARY_ONLY`; `STATIC` `verification-658c3fb9…` ACCEPTED / COMPLETE |
| Baseline publicado `Q` (1.2.3) | `0829c196019c6380e2384273cbc6807ea10628ae`, árbol `f732c2217eef196099e5e65253e091018021e368` | `main` local = `origin/main` = remoto (`git ls-remote`); antecesor de `T2`; `v1.2.3` → objeto `a5a5329e…` sin cambios |
| Paquetes definitivos | `artifacts/packaging/windows-1.2.4-nc-candidate-r1/` | `SHA256SUMS.txt` 7/7 correctos; `build-manifest.json` `source_revision` = `T2`; procedencia incrustada `T2`, `CLEAN` (smoke) |
| Evidencias selladas | `geocedg-1.2.4-r1` (`SHA256SUMS` `c99602cc…`, 1566 ficheros), `geocedg-1.2.4-r1-d2-fcccfaa0` (`a89723a3…`, 36), `geocedg-1.2.4-s2` (`03a20317…`, 4583) | todas las entradas recomputadas sin diferencias |

El candidato documental `P` que se promoverá a `main` es el descendiente de `D2` que añade este registro y el expediente
de publicación; su identidad se comunica en la solicitud de autorización exacta y se registra después de la publicación.

## 4. Qué no decide y qué sigue pendiente

- La confirmación exacta de `T2` y de `P` antes de cualquier operación remota (anexo A, §6.1).
- El registro canónico `docs/releases/v1.2.4.release.json`, el registro de publicación y la actualización posterior del
  roadmap y de las deudas, en un único candidato documental posterior (anexo A, §7), con su propia autorización exacta.
- La generación y verificación de los bundles definitivos sobre el `main` pospublicación (anexo A, §8).
- La retirada de ramas y worktrees de 1.2.4: sólo se identifican; cualquier eliminación requiere autorización específica.
- Siguen abiertos, sin cambio: FIND-124-1, OBS-124-2, FIND-124-3, FIND-124-5, FIND-124-8, OBS-124-6, OBS-124-7
  (regularización histórica de avisos, D-C3), OBS-124-11 (no bloqueante) y las deudas del registro vivo fuera de este
  ciclo. G9B sigue `DESIGNED — NOT AUTHORIZED`. `geocedg_book` no se modifica.

## Anexo A — instrucción del autor, texto literal

```textGeoCeDG 1.2.4 — Aprobación autoral definitiva, publicación y cierre operativo
1. Aprobación autoral
He realizado satisfactoriamente el smoke autoral de GeoCeDG 1.2.4 sobre el candidato empaquetado T2, incluyendo la comprobación RA-1 de interoperabilidad con AutoCAD.
APRUEBO EXPRESAMENTE EL CANDIDATO TÉCNICO T2 (`b1cdd454`, árbol `bbc8b3c8`) DE GEOCEDG 1.2.4 Y SU ALCANCE FUNCIONAL, CIENTÍFICO, NORMATIVO Y OPERATIVO.
Acepto:

* La resolución de DT-2 conforme a la opción R.
* La corrección de D-CU2 conforme al diseño B-1 y sus salvaguardas.
* La recuperación de los inventarios y de la capacidad de verificación integral.
* Las actuaciones de mantenimiento operativo del bloque C.
* La nueva política de bundles, distinguiendo contenido incorporado y contenido referenciado.
* La adopción del nuevo modelo autoral de referencia.
* La incorporación al repositorio de los tres modelos de validación anteriormente dependientes de ubicaciones externas.
* La regla normativa de autosuficiencia de las verificaciones y su comprobación preventiva.
* Los resultados del segundo FINAL sobre T2: `ACCEPTED / COMPLETE`, 45/45 contratos y recibo autenticado.
* Los resultados de PACKAGING, D-PKG-VERIFY, smoke empaquetado e instalación y actualización desde 1.2.3.
* La caracterización de OBS-124-11 como observación no bloqueante, conforme a la evidencia presentada.

Confirmo la fecha de versión 2026-12-02, diferenciándola de la fecha efectiva de publicación.
AUTORIZO preparar y ejecutar el cierre y publicación de GeoCeDG 1.2.4, PROFILE NC, conforme a esta instrucción y a la política vigente de autorización exacta.
No autorizo reconstruir los paquetes, modificar el candidato técnico T2 ni ejecutar otra campaña FINAL.
2. Identidad y aprobación del candidato
Recuperar y comprobar las identidades completas de:

* T2: `b1cdd454`, árbol `bbc8b3c8`.
* D2: `fcccfaa0`, árbol `a9694f61`.
* Baseline publicado Q de GeoCeDG 1.2.3: `0829c196019c6380e2384273cbc6807ea10628ae`.

Comprobar:

* Que T2 corresponde exactamente al candidato que obtuvo el recibo FINAL aceptado.
* Que D2 es un descendiente `DOCUMENTARY_ONLY` de T2.
* Que las identidades `source_revision` de los paquetes definitivos corresponden exactamente a T2.
* Que los paquetes congelados de `artifacts/packaging/windows-1.2.4-nc-candidate-r1/` permanecen íntegros.
* Que la evidencia sellada de R1 y las evidencias anteriores conservan sus identidades.

Registrar literalmente mi aprobación y el resultado satisfactorio del smoke autoral y RA-1.
No inventar detalles experimentales de mi comprobación que no haya comunicado.
Mantener la primera campaña FINAL con su resultado histórico original, sin reinterpretarla.
3. Consolidación documental
Preparar el registro definitivo de aprobación autoral y el expediente de publicación, reutilizando los mecanismos establecidos durante el cierre de 1.2.3.
Actualizar:

* Roadmap.
* Registro de deudas.
* Registros de los bloques A, B y C.
* Registro del candidato.
* Registros de validación y aprobación.
* Estado de RA-1.
* Expediente de publicación.

Distinguir las obligaciones resueltas de las limitaciones o deudas todavía pendientes.
En particular, no declarar resuelta la generación de los bundles definitivos hasta que se hayan generado y verificado efectivamente sobre el baseline publicado.
No repetir la campaña global de consolidación documental realizada para 1.2.3.
G9B debe permanecer `DESIGNED — NOT AUTHORIZED`.
4. Notas de release
El título de la GitHub Release será:
GeoCeDG 1.2.4
El cuerpo será bilingüe, inglés seguido de español, siguiendo el precedente de 1.2.3.
Las notas deberán reflejar fielmente:

* La resolución de DT-2 y el alcance exacto de las representaciones DXF SPLINE ahora admitidas.
* La corrección de la regresión de aislamiento de raíces de Locus V2.
* Las mejoras operativas y de reproducibilidad que resulte pertinente comunicar al usuario.
* La compatibilidad comprobada con documentos y versiones anteriores.
* Las limitaciones conocidas que permanezcan vigentes.

No afirmar que GeoCeDG ofrece soporte general para representaciones periódicas no ancladas o NURBS nativas.
No trasladar indiscriminadamente todas las deudas internas del proyecto a las notas destinadas al usuario.
Presentar las notas definitivas EN/ES junto con la solicitud de autorización exacta de publicación, para que pueda ratificarlas conjuntamente.
5. Preparación del candidato documental P
Incorporar esta aprobación a un descendiente documental de T2.
Obtener el candidato definitivo P que se promoverá a `main`.
Comprobar:

* SHA completo y árbol de P.
* Ascendencia de T2 respecto de P.
* Ascendencia del `main` remoto respecto de P.
* Estado limpio de los worktrees pertinentes.
* Clasificación `DOCUMENTARY_ONLY`.
* STATIC y las comprobaciones documentales estrictamente exigidas.
* Integridad de los paquetes y evidencias congeladas.
* Coherencia del expediente de publicación.

Reutilizar íntegramente la evidencia técnica aceptada sobre T2 cuando el contrato lo permita.
No repetir FINAL, INTEGRATION, PACKAGING ni los smoke automatizados por cambios exclusivamente documentales.
6. Autorización y procedimiento de publicación
La futura etiqueta anotada `v1.2.4` deberá apuntar exactamente a T2, es decir, al commit que produjo los paquetes definitivos y obtuvo el recibo FINAL aceptado.
No etiquetar P ni otros descendientes documentales.
El mensaje de la etiqueta será en inglés y seguirá la política normativa aprobada durante el bloque C.
6.1. Puerta de autorización exacta
Respetar AGENTS.md §8.1.
Una vez completado P, y antes de cualquier operación remota, proporcionar en una única solicitud de autorización:

* SHA completo y árbol de T2.
* SHA completo y árbol de P.
* Notas definitivas EN/ES.
* Identidad y ubicación de los paquetes congelados.
* Confirmación de las comprobaciones previas.

No solicitar otras confirmaciones intermedias que ya estén cubiertas por esta instrucción.
6.2. Publicación tras la confirmación exacta
Una vez obtenida mi autorización exacta:

1. Consultar el estado vivo de `origin/main`.
2. Promover `main` a P mediante avance rápido no forzado.
3. Verificar la coincidencia entre `main` local, `origin/main` y remoto.
4. Crear y publicar la etiqueta anotada `v1.2.4` sobre T2.
5. Verificar las identidades local y remota de la etiqueta.
6. Crear la GitHub Release inicialmente como borrador.
7. Subir exclusivamente los artefactos NC definitivos correspondientes a T2 y sus documentos auxiliares.
8. Comparar nombres, tamaños, hashes y digests locales y remotos.
9. Publicar la release como versión estable y marcarla como `latest`.
10. Realizar la auditoría remota anónima.

Preservar todas las etiquetas, releases y activos históricos.
No realizar force-push, modificar protecciones de ramas ni reconstruir paquetes.
Si aparece un bloqueo material, conservar el estado y las evidencias y comunicar exactamente qué operaciones se han completado.
7. Registro canónico y cierre pospublicación
Tras verificar la publicación:

* Crear `docs/releases/v1.2.4.release.json` conforme al esquema vigente.
* Vincularlo al commit y árbol de T2, objeto de etiqueta, verificaciones y artefactos publicados.
* Registrar la fecha real de publicación.
* Completar los registros de publicación y cierre.
* Actualizar el roadmap y el registro de deudas.
* Comprobar el puente técnico-editorial en modo de sólo lectura.

Agrupar las actualizaciones pospublicación en un único candidato documental Q, cuando sea necesario.
Su promoción deberá respetar igualmente la autorización exacta exigida por AGENTS.md.
Evitar cadenas innecesarias de commits y autorizaciones de cierre.
8. Generación definitiva de bundles
Una vez establecido el `main` definitivo pospublicación, AUTORIZO generar, verificar y preparar para su entrega los nuevos bundles de GeoCeDG.
Esta actuación constituye una parte importante del cierre de 1.2.4.
Utilizar la nueva política aprobada de cobertura selectiva:

* `bundle_knowledge` como snapshot general de conocimiento.
* `bundle_source` como snapshot general de código y trazabilidad.
* Perfiles especializados existentes conforme a su alcance contractual.

Mantener la distinción entre archivos incorporados, referenciados y fuera de alcance.
Generar mediante los mecanismos canónicos, utilizando la identidad exacta del baseline publicado.
Comprobar:

* Commit y árbol representados.
* Versión y procedencia upstream.
* Integridad de los manifiestos.
* Cobertura contractual.
* Resolución de las referencias.
* Representación `hash-only`.
* Presupuestos.
* Codificaciones.
* Verificación independiente.
* Reproducibilidad conforme a los contratos vigentes.

No considerar suficiente la estimación de presupuestos realizada sobre T2: deben generarse y verificarse los bundles definitivos.
No relajar los verificadores ni omitir contenido fundamental para conseguir una generación satisfactoria.
Conservar los bundles históricos hasta verificar sus sustitutos y respetar sus órdenes de retención.
Proporcionar las rutas exactas, tamaños, SHA-256 e identidades de los nuevos bundles, de forma que pueda incorporarlos al contexto del proyecto ChatGPT.
9. Cierre operativo
Realizar una revisión focal del estado final del entorno de desarrollo.
Preservar:

* T2 y sus paquetes congelados.
* Candidatos documentales.
* Evidencias FINAL, packaging y smoke.
* Modelos de referencia versionados.
* Bundles y manifiestos.
* Trabajos exclusivos de otras ramas o agentes.

Identificar ramas y worktrees de 1.2.4 que puedan retirarse una vez publicada y consolidada la versión.
No ejecutar eliminaciones destructivas nuevas sin autorización específica.
No reabrir la campaña global de limpieza de 1.2.3.
No iniciar nuevas fases de desarrollo ni resolver otras deudas históricas.
10. Separación del proyecto editorial
No modificar `geocedg_book`.
Comprobar únicamente que la nueva referencia `PUBLIC_RELEASE:v1.2.4` y su registro canónico pueden ser consumidos correctamente por el puente técnico-editorial.
La adopción de GeoCeDG 1.2.4 como baseline del libro, su estructura y la incorporación de las funcionalidades nuevas serán coordinadas independientemente mediante el asistente del proyecto editorial.
11. Entregable final
Presentar un informe ejecutivo conciso con:

1. Registro de aprobación autoral, incluido RA-1.
2. Identidades completas de los candidatos.
3. Resultado de la publicación y URL de la release.
4. Identidad exacta de la etiqueta y de `main`.
5. Auditoría de los activos publicados.
6. Registro canónico de release.
7. Estado del puente editorial.
8. Estado y ubicación de los nuevos bundles.
9. Deudas resueltas y pendientes.
10. Estado operativo final y actuaciones de limpieza diferidas.

Continuar automáticamente con todas las operaciones autorizadas cuando se satisfagan sus condiciones objetivas y normativas.
Solicitar mi intervención exclusivamente ante las puertas de autorización exacta obligatorias o ante un bloqueo material.
El objetivo es concluir definitivamente GeoCeDG 1.2.4, dejando un baseline técnico, científico y operativo estable, publicado, reproducible y preparado para su futura reanudación.
```
