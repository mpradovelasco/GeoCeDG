# GeoCeDG 1.2.3 — registro de la aprobación autoral del candidato de release

**GeoCeDG 1.2.3 — CANDIDATO `503994b6` — APROBADO POR EL AUTOR — NO PUBLICADO — PUBLICACIÓN NO AUTORIZADA**

```text
aprobación    = CANDIDATO APROBADO POR EL AUTOR (2026-12-02), con smoke autoral satisfactorio
selfApproved  = false     (la decisión es del autor; este registro sólo la transcribe)
candidato T   = 503994b68553940b33b800d0281214eedbbfe8e6 (árbol 3408f843952cd2f40f0c071e47de916dc2429521)
versión       = 1.2.3; fecha de versión 2026-12-01 (designada por el autor); perfil NC
FINAL         = NOT EXECUTED (no requerido por decisión del autor)
publicación   = NO AUTORIZADA y NO REALIZADA: sin promoción a main, sin etiqueta v1.2.3, sin GitHub Release
G9B           = DESIGNED — NOT AUTHORIZED
```

> **Actualización (2026-12-02, instrucción de publicación).** El autor aprobó R4 y R5 y autorizó la operación de
> publicación, a falta de la confirmación exacta del commit `P` ([autorización de publicación](geocedg_1_2_3_publication_authorization_record.md); §8 de
> este registro). El bloque anterior conserva el estado de la aprobación del candidato.

| Campo | Valor |
|---|---|
| Carácter | Registro de la decisión autoral. Es la única autoridad del estado de aprobación de GeoCeDG 1.2.3. `selfApproved=false`: la decisión es del autor y este registro solo la transcribe. Patrón de [1.2.2](geocedg_1_2_2_author_approval_record.md) |
| Fecha de la decisión | 2 de diciembre de 2026 |
| Encargo | instrucción del autor «GeoCeDG 1.2.3 — R4 → R5», texto literal en el [anexo A](#anexo-a--instrucción-r4--r5-del-autor-texto-literal) |
| Rama | `release/geocedg-1.2.3`, local y sin publicar; este registro vive en un descendiente exclusivamente documental de `T` |
| Candidato aprobado | `503994b68553940b33b800d0281214eedbbfe8e6`, árbol `3408f843952cd2f40f0c071e47de916dc2429521` |
| Versión, fecha y perfil | GeoCeDG `1.2.3`, `2026-12-01`, PROFILE NC |
| Evidencia presentada | [registro del candidato](geocedg_1_2_3_release_candidate_record.md) y [expediente de prepublicación](geocedg_1_2_3_publication_dossier.md), commit `959662811b41fb43a1bc06612cccb6990ed62f79` (árbol `8f8162470028878795aa301db7d21460ea30d876`); evidencia congelada del checkout principal, ignorada por Git: `artifacts/agent/geocedg-1.2.3-release-evidence/` (`SHA256SUMS` `38c1b7ae17b43fe35bd8e5fefd37b6a5f98e5043f7e7c301e4e04d5e61cc3e60`) y `artifacts/agent/geocedg-1.2.3-obs-123-1-evidence/` (`SHA256SUMS` `383eb719…`) |
| `main` | local, `origin/main` y remoto en `b834585fef608dcea9273eb2dd82571505656069` (árbol `6686c5db8c2c5ebcafd6defc99383f67bf844ac7`), sin tocar; etiquetas de versión `v1.2.0`, `v1.2.1` y `v1.2.2`; no existe `v1.2.3` local ni remota (comprobado el 2026-12-02) |

## 1. Decisión

Texto del autor, del apartado 1 de la instrucción del anexo A:

> He realizado satisfactoriamente el smoke autoral del paquete portable GeoCeDG 1.2.3.
> APRUEBO expresamente el candidato técnico congelado de GeoCeDG 1.2.3 y los resultados de R1, R2 y R3.

> El smoke autoral ha sido satisfactorio. No se requiere repetirlo.

La identidad que el autor aprueba, con sus propias palabras: commit
`503994b68553940b33b800d0281214eedbbfe8e6`, tree `3408f843952cd2f40f0c071e47de916dc2429521`, versión
1.2.3, fecha de versión 2026-12-01, perfil de distribución NC y «los construidos, verificados y
congelados en R2/R3» como artefactos.

El autor aprueba así el candidato `T` y sus nueve artefactos NC como GeoCeDG 1.2.3, con las
limitaciones declaradas en el registro del candidato §8, en las notas aprobadas (expediente §2) y en
el [registro de deudas](../roadmap/geocedg_debt_register.md). Esas limitaciones quedan aceptadas como
límites declarados de 1.2.3, no como defectos resueltos.

«PASS» o `ACCEPTED / COMPLETE` designa el resultado técnico de `STATIC`, `INFRA_UNIT`, `PHASE
PRE-G9B-R6-PLUS-G`, `PHASE PRE-G9B-CU9`, `INTEGRATION` y `PACKAGING` sobre `T`, y nada más. `FINAL` no
se ejecutó. «APROBADO POR EL AUTOR» es la decisión transcrita en este apartado. Son hechos
independientes.

## 2. Seis estados que este registro distingue

| Estado | Situación el 2026-12-02 | Fuente |
|---|---|---|
| Verificación técnica | **cumplida**: seis perfiles `ACCEPTED / COMPLETE` sobre `T` (§4) | registro del candidato §2–§3 |
| Validación del producto empaquetado | **cumplida**: D-PKG-VERIFY satisfecha en el `GeoCeDG.exe` NC, smoke del paquete, actualización MSI desde 1.2.2 e instalación y desinstalación EXE en Windows Sandbox; **smoke autoral del ZIP portable satisfactorio** | registro del candidato §4–§5; §1 de este registro |
| Congelación del candidato | **cumplida**: `T` y sus nueve artefactos, congelados el 2026-12-01; hashes recomprobados el 2026-12-02 sin diferencias (§4) | registro del candidato §7 |
| Aprobación autoral del candidato | **otorgada** el 2026-12-02 | §1 |
| Autorización de publicación | **no otorgada**: «La publicación tendrá su propia instrucción posterior» | anexo A, apartado 1 |
| Publicación efectiva | **no realizada**: `main`, `origin/main` y remoto en `b834585f`; sin etiqueta `v1.2.3`; sin GitHub Release | `git ls-remote origin` del 2026-12-02 |

## 3. Qué no decide

La aprobación no autoriza ninguna de estas acciones, que el autor excluye expresamente (anexo A,
apartado 1) y que exigen una autorización posterior para el commit y el árbol exactos:

- la publicación en GitHub;
- la creación de la etiqueta definitiva `v1.2.3`;
- la promoción de la rama de release a `main`;
- la reconstrucción de los paquetes;
- la ejecución de `FINAL`;
- el inicio de nuevas fases de desarrollo;
- eliminaciones destructivas de ramas, worktrees, stashes o evidencias sin autorización específica.

El fallo histórico de Desktop `PreG9BCu2AuthorModelConsumerTest` (D-CU2) sigue visible y fuera de
esta aprobación.

## 4. Identidad aprobada

| Papel | Identidad |
|---|---|
| Candidato técnico `T` | `503994b68553940b33b800d0281214eedbbfe8e6`, árbol `3408f843952cd2f40f0c071e47de916dc2429521` |
| `STATIC` | `verification-598eed3db8414b618b04473cdde0529b`, `ACCEPTED / COMPLETE` |
| `INFRA_UNIT` | `verification-944d1391aa2649908cbfb95f67943da8`, `ACCEPTED / COMPLETE` |
| `PHASE -Phase PRE-G9B-R6-PLUS-G` | `verification-61d4d2401f134f05931c23279a797514`, `ACCEPTED / COMPLETE` |
| `PHASE -Phase PRE-G9B-CU9` | `verification-a6147e4cf2cc4c1c9b1dd8082c09073b`, `ACCEPTED / COMPLETE` |
| `INTEGRATION` | `verification-674e4fb830274439a6bc134a291f5676`, `ACCEPTED / COMPLETE` |
| `PACKAGING` | `verification-534e1e6ca4a543b495556fee0ab96a6e`, `ACCEPTED / COMPLETE` |
| Descendiente documental de R3 (`D`) | `959662811b41fb43a1bc06612cccb6990ed62f79`: `STATIC` `verification-6f3544d13d784b61bf2156484fe484c7` `ACCEPTED / COMPLETE`; `documentary-descendant` frente a `T`: `DOCUMENTARY_ONLY` |

| Artefacto NC | Bytes | SHA-256 |
|---|---|---|
| `GeoCeDG-1.2.3-windows-x64-nc.zip` | 106 622 682 | `8b5e3de174be03da9357d87a982305a620d899ef880b39f692f417ec28ec8fcb` |
| `GeoCeDG-1.2.3-windows-x64-nc.msi` | 99 986 990 | `6fc6f949d1f7ef3c74f78abb2795d97322b4f7ff0daabbcc8b3230133fa951c0` |
| `GeoCeDG-1.2.3-windows-x64-nc.exe` | 100 560 384 | `52e5cc76ac98d3e4d7930a4da98f5e71454bbea4ea96b4ceee2d1e3c92c94b2a` |
| `SHA256SUMS.txt` | 689 | `60fe0213cfe99e1e17c3c4a2008b3b6c3b72771708a7a1ad946656c913bddefb` |
| `app-image.SHA256SUMS.txt` | 46 123 | `074b815735e239c5ddb34385b8bb119848efbf236fb3fc61cf3008962d8f3285` |
| `build-manifest.json` | 6 943 | `130e8bf38a0ed0be7c04b1aa949730d8d2ebaa4ef410618a6bed3f3e251a8831` |
| `geocedg-windows.cdx.json` | 161 462 | `48c7b6615f78ddecd6224dd40ad93f798bceb2f988253b0d549ec226c32d5c24` |
| `resolved-runtime-components.json` | 51 525 | `7b000ef2e5b104a83a3d8d70cf7c3c41efd6ac0ae495df2b9ade346865fffb91` |
| `NC_DISTRIBUTION_NOTICE.txt` | 1 847 | `eea919bb716b916b84a8768ec61b0d70068e4fd1bd1cef1b4d5f0b8794856281` |

Los paquetes están en `artifacts/packaging/windows-1.2.3-nc-candidate/` del checkout principal, una
carpeta ignorada por Git. Comprobación del 2026-12-02, antes de cualquier cambio de R4: los tres
paquetes y los seis ficheros de acompañamiento tienen los SHA-256 de la tabla, la app-image coincide
con sus 433 entradas de `app-image.SHA256SUMS.txt`, y las cuatro carpetas de evidencia de 1.2.3
(`geocedg-1.2.3-release-evidence`, `geocedg-1.2.3-release-docs-static-95966281`,
`geocedg-1.2.3-obs-123-1-evidence`, `geocedg-1.2.3-author-decisions`) coinciden con sus `SHA256SUMS`
(486, 29, 3 y 5 entradas, ninguna diferencia).

## 5. Decisiones autorales previas, incorporadas literalmente

Los textos completos están en los anexos B y C, tal como el autor los escribió en la conversación del
2026-12-01. Ninguna de estas decisiones se infiere: cada una cita su texto.

| Id | Decisión del autor | Texto (anexo) |
|---|---|---|
| D-P0-1 | endurecimiento adicional de pruebas de DXF-BATCH aplazado hasta después de la publicación de 1.2.3, con seis condiciones | registro de estado P0, anexo B |
| D-P0-2 (a) | «Acepto la resolución técnica de D-INFRA» | C, apartado 2 (a) |
| D-P0-2 (b) | «Apruebo la redistribución en PROFILE NC, como obra propia bajo la clase CC-BY-4.0, de los cinco iconos de U2-R1 y R6-plus-E2; el texto de "assets-manifest.yml" se actualizará después de 1.2.3 sin reconstruir 1.2.3.» Distinguir la licencia individual de los activos de las condiciones de distribución del paquete binario completo | C, apartado 2 (b) |
| D-P0-2 (c) | «Ratifico la corrección del ejemplo de ejecución del verificador de packaging» | C, apartado 2 (c) |
| D-P0-3, fecha de versión | «Confirmo 2026-12-01 como fecha de versión de GeoCeDG 1.2.3»; confirmada de nuevo en C, apartado 5, y en el anexo A | B; C, apartado 5; A, apartado 1 |
| D-P0-4, cierre sin `FINAL` | «Confirmo asimismo que no se requiere ejecutar FINAL para el cierre de esta release» | B; C, apartado 5 |
| D-P0-9 (a) | D-PKG-VERIFY satisfecha para 1.2.3; deuda D-BT74-REG en el incremento de endurecimiento posterior a 1.2.3; la cobertura no medida de BT-74 se conserva como pendiente sin pruebas nuevas | C, apartado 3 (a) |
| D-P0-9 (b) | «Apruebo las condiciones de reapertura propuestas para D-PARTIAL, D-FOCAL, D-N6 y D-TOKEN, incluida la condición común asociada a defectos materiales observados» | C, apartado 3 (b) |
| OBS-123-1 | limitación conocida no bloqueante, aceptada provisionalmente y diferida hasta después de 1.2.3; conservar la evidencia y la justificación de no regresión; no modificar el producto | B; C, apartado 5 |
| Notas de la versión | notas EN/ES aprobadas con tres retoques: actualización MSI frente a instalación limpia EXE, descripción sencilla de OBS-123-1 y alcance de D-O9 | C, apartado 4 |
| Destino de la etiqueta | `v1.2.3` sobre `T`; política general «etiqueta = commit fuente construido» | C, apartado 1; A, R4.2 |
| G9B | `DESIGNED — NOT AUTHORIZED` | C, apartado 5; A, R4.5 |

Las decisiones D-P0-5, D-P0-6, D-P0-7 y D-P0-8 se resolvieron con la instrucción R1 → R3 del autor
([registro R1](geocedg_1_2_3_release_consolidation_record.md) §2–§3). Sus textos no se repiten aquí.

## 6. Decisiones que siguen pendientes

Constan sólo como propuestas del coordinador o no se han planteado al autor. Este registro no las da
por aprobadas.

| # | Decisión pendiente | Propuesta que existe | Cuándo se necesita |
|---|---|---|---|
| 1 | Idioma del cuerpo de la GitHub Release: sólo inglés, como 1.2.2, o inglés y español | inglés, con la versión española disponible (registro del candidato §9, n.º 5). El autor aprobó el texto de las notas EN/ES, no el idioma de la release | autorización de publicación |
| 2 | Título de la GitHub Release y texto de la etiqueta anotada | expediente §4 y §5 | autorización de publicación |
| 3 | Autorización de publicación: commit `P` al que avanza `main` y su árbol; etiqueta sobre `T` | expediente §7 | siguiente instrucción del autor |
| 4 | Formalización normativa de la política de etiquetas en `geocedg/specs/packaging/windows-packaging.md` | propuesta del [registro R4](geocedg_1_2_3_r4_consolidation_record.md) §3.3; un cambio de especificación no es documental para los descendientes de `T` | después de publicar 1.2.3 |
| 5 | Fase de D-MEM-PHYS | el próximo incremento que toque la admisión (propuesta P0 §10, D-P0-7); la instrucción R1 → R3 sólo la mantuvo como deuda de caracterización general | al planificar ese incremento |
| 6 | Riesgos residuales del registro O1-B §10 | registrados, sin decisión autoral localizada | al planificar el endurecimiento posterior a 1.2.3 |
| 7 | Deudas de la ola anterior sin decisión (§25 a coordenadas ≥ 1e11, orden de pares SplineV2) | sólo inventariadas | al reanudar el desarrollo |
| 8 | Cada eliminación de la limpieza R5 | plan del registro R5 | antes de ejecutar cualquier eliminación |
| 9 | Regeneración de los bundles de conocimiento y de código fuente | propuesta del registro R5 | después de publicar 1.2.3 |
| 10 | Adopción editorial de 1.2.3 en `geocedg_book` | [ficha de transición](geocedg_1_2_3_book_transition_sheet.md) | decisión editorial, después de publicar |

## 7. Verificación de este registro

Cambio exclusivamente documental sobre `T`: `git diff --check`, `STATIC` sobre el descendiente y
`tools/agent/documentary-descendant.ps1 -TechnicalCommit 503994b68553940b33b800d0281214eedbbfe8e6
-DocumentCommit <descendiente>`. Los resultados figuran en el [registro R4](geocedg_1_2_3_r4_consolidation_record.md)
§9 y en la entrega del coordinador. Ningún resultado de `T` se atribuye al descendiente como ejecución
nueva.

## 8. Decisiones posteriores del 2026-12-02 (aprobación de R4 y R5 y autorización de publicación)

Texto literal en el anexo A de la [autorización de publicación](geocedg_1_2_3_publication_authorization_record.md).
El autor escribió:

> APRUEBO R4 y los resultados de la parte no destructiva de R5.

> Mantengo íntegramente mi aprobación del candidato técnico de GeoCeDG 1.2.3 y del smoke autoral satisfactorio.

Estado de las decisiones de §6 tras esa instrucción:

| # de §6 | Estado |
|---|---|
| 1 | decidida: cuerpo bilingüe, inglés y después español |
| 2 | decidida: título `GeoCeDG 1.2.3`; el texto de la etiqueta sigue el expediente §5, en inglés |
| 3 | operación de publicación autorizada; `main` → `P`, etiqueta → `T`, a falta de la confirmación exacta del SHA y el árbol de `P` |
| 4 | sigue pendiente; la formalización normativa queda para una versión posterior con alcance propio |
| 5 | decidida: D-MEM-PHYS sigue como deuda de caracterización, sin fase definitiva |
| 6, 7 | siguen pendientes |
| 8 | grupo A autorizado y ejecutado; grupo B autorizado tras publicar; D1–D15 con recomendación y conservación por defecto |
| 9 | autorizada después de publicar, con los mecanismos canónicos y sin relajar sus contratos |
| 10 | sigue siendo una decisión editorial del autor, fuera de esta sesión |

Además: K15 y DT-2 son limitaciones conocidas no bloqueantes que figuran en las notas; DT-2 se investigará
después de publicar, con vistas a una posible corrección en 1.2.4.

## Anexo A — instrucción R4 → R5 del autor, texto literal

Recibida en la conversación el 2026-12-02. Copia en `artifacts/agent/geocedg-1.2.3-r4-r5/author-instruction-r4-r5-2026-12-02.txt`
del checkout principal (SHA-256 `c45b28e9c116614a0347ba6f493b09dd682c6e6b6c7f0bd724bf299a558ec488`). El bloque siguiente reproduce ese fichero.

```text
GeoCeDG 1.2.3 — R4 → R5
Consolidación definitiva del proyecto y cierre operativo previo a publicación
1. Decisión autoral y autorización
He realizado satisfactoriamente el smoke autoral del paquete portable GeoCeDG 1.2.3.
APRUEBO expresamente el candidato técnico congelado de GeoCeDG 1.2.3 y los resultados de R1, R2 y R3.
Identidad del candidato T:

* Commit: `503994b68553940b33b800d0281214eedbbfe8e6`.
* Tree: `3408f843952cd2f40f0c071e47de916dc2429521`.
* Versión: 1.2.3.
* Fecha de versión: 2026-12-01.
* Perfil de distribución: NC.
* Artefactos: los construidos, verificados y congelados en R2/R3.

El smoke autoral ha sido satisfactorio. No se requiere repetirlo.
AUTORIZO ejecutar R4 y continuar automáticamente con las operaciones no destructivas de R5 cuando se cumplan las condiciones de salida de R4.
Esta autorización no incluye:

* Publicación en GitHub.
* Creación de la etiqueta definitiva `v1.2.3`.
* Promoción de la rama de release a `main`.
* Reconstrucción de los paquetes.
* Ejecución de FINAL.
* Inicio de nuevas fases de desarrollo.
* Eliminaciones destructivas de ramas, worktrees, stashes o evidencias sin autorización específica.

La publicación tendrá su propia instrucción posterior.
2. Objetivo general
Finalizar la consolidación de GeoCeDG como proyecto científico-técnico estable, reproducible y documentalmente coherente.
Después de publicar 1.2.3, el autor centrará su trabajo en `geocedg_book`, quedando GeoCeDG en un estado que permita una futura reanudación ordenada del desarrollo.
R4 y R5 son etapas de consolidación y cierre operativo, no de desarrollo de producto.
3. Reconstrucción inicial y protección del candidato
Recuperar las identidades exactas y comprobar:

* `main` local, `origin/main` y remoto.
* Rama y worktree de P0.
* Rama `release/geocedg-1.2.3`.
* Candidato T.
* Descendiente documental D (`959662811b41…`).
* Evidencias congeladas de R1–R3.
* Evidencia suplementaria de OBS-123-1.
* Decisiones autorales registradas durante esta sesión.

Comprobar el estado limpio de los worktrees implicados y la ascendencia de los commits.
Preservar íntegramente:

* `artifacts/packaging/windows-1.2.3-nc-candidate/`.
* `artifacts/agent/geocedg-1.2.3-release-evidence/`.
* `artifacts/agent/geocedg-1.2.3-obs-123-1-evidence/`.
* Los hashes, manifiestos, SBOM, scripts de comprobación y registros originales.

No modificar el contenido de los archivos congelados ni regenerar sus manifiestos de integridad para acomodar cambios.
4. R4 — Consolidación definitiva
R4.1. Registro de aprobación autoral
Registrar literalmente la aprobación comunicada en esta instrucción y el resultado satisfactorio del smoke autoral.
Conservar la distinción entre:

* Verificación técnica.
* Validación del producto empaquetado.
* Congelación del candidato.
* Aprobación autoral del candidato.
* Autorización de publicación.
* Publicación efectiva.

Actualizar los registros R1–R3 de manera trazable, sin alterar retrospectivamente las evidencias históricas.
El estado resultante deberá expresar inequívocamente que el candidato está aprobado por el autor, pero todavía no publicado ni autorizado para publicación remota.
Recuperar e incorporar las decisiones autorales previas relativas a D-P0-2, D-P0-9, OBS-123-1, fecha de versión, notas de release y cierre sin FINAL.
Si alguna decisión anterior consta únicamente como propuesta del agente y no como aprobación expresa del autor, no inferir su aprobación. Identificarla como decisión pendiente.
R4.2. Identidad de la release y política de publicación
Fijo como destino definitivo de la futura etiqueta anotada `v1.2.3` el candidato técnico T.
La identidad del commit etiquetado deberá coincidir exactamente con:

* `source_revision` del manifiesto de compilación.
* Identidad del código fuente utilizado para construir los binarios.
* Identidad técnica incrustada en el producto.
* Candidato al que corresponden las verificaciones.

El futuro `main` podrá contener descendientes documentales de T.
Corregir el expediente de publicación para sustituir cualquier referencia al último descendiente documental como destino de la etiqueta.
Formalizar este principio como política para futuras releases de GeoCeDG, empleando los documentos normativos existentes y comprobando su compatibilidad con los contratos vigentes.
No modificar etiquetas ni registros históricos.
Si la formalización normativa exige cambios fuera del alcance documental permitido para los descendientes de T, preparar la propuesta correspondiente sin alterar el candidato ni comprometer su publicación.
R4.3. Consolidación del roadmap
Revisar integralmente `docs/roadmap/geocedg_roadmap.md` y sus documentos subordinados relevantes.
No limitarse a añadir una entrada de cierre.
El roadmap deberá permitir identificar con claridad:

1. Capacidades actualmente implementadas y aprobadas.
2. Fases cerradas y sus baselines.
3. Funcionalidades diseñadas pero no autorizadas.
4. Fases bloqueadas y sus dependencias.
5. Deudas técnicas y de validación.
6. Líneas de investigación y desarrollo futuro.
7. Dependencias entre fases restantes.
8. Condiciones de reanudación del desarrollo.

Mantener las identidades y estados históricos.
Distinguir la aprobación del candidato 1.2.3 de su publicación efectiva, todavía pendiente.
No promover estados ni modificar el alcance de fases futuras por mera consolidación documental.
Cuando existan planes parciales, prompts históricos o documentos supersedidos, establecer explícitamente su relación con la autoridad vigente. No eliminarlos si conservan valor histórico, normativo o técnico.
Evitar duplicar información mantenida de forma canónica en otros documentos.
R4.4. Consolidación de deudas
Reconciliar todas las deudas y limitaciones abiertas procedentes de las fases anteriores, con especial atención a:

* D-MEM.
* D-MEM-PHYS.
* D-O9.
* D-PARTIAL.
* D-FOCAL.
* D-N6.
* D-TOKEN.
* D-BT74-REG.
* OBS-123-1.
* Endurecimiento adicional de pruebas DXF-BATCH aplazado por D-P0-1.
* Actualización posterior del estado textual de los cinco iconos en `assets-manifest.yml`.
* Discrepancias de textos o localización diferidas.
* Limitaciones de Locus V2 que permanezcan vigentes.
* Restricciones de licencias y distribución comercial.

Esta enumeración no es exhaustiva. Recuperar las demás obligaciones de los registros canónicos.
Para cada deuda, mantener o establecer, según corresponda:

* Identificador estable.
* Origen.
* Naturaleza y alcance.
* Evidencia disponible.
* Estado.
* Impacto y riesgo.
* Condiciones de reapertura.
* Dependencias.
* Propuesta de ubicación en el roadmap futuro.

Distinguir una deuda funcional, una deuda de validación, una limitación conocida, una mejora futura y una restricción de distribución.
D-INFRA y D-CHK deberán quedar correctamente reflejadas como resueltas cuando proceda según sus evidencias y aprobaciones.
D-PKG-VERIFY queda satisfecha para el candidato 1.2.3. No confundirla con la obligación pendiente de registrar una prueba canónica BT-74.
No completar ninguna prueba pendiente ni desarrollar ninguna corrección como parte de R4.
R4.5. Preparación de la futura reanudación de G9B
Mantener expresamente:
`G9B — DESIGNED — NOT AUTHORIZED`
Revisar, sin implementar:

* Diseño y contratos vigentes.
* ADR aplicables.
* Dependencias de G9A, G9U y otras fases pertinentes.
* Prerrequisitos satisfechos y pendientes.
* Baseline de partida.
* Prompts canónicos.
* Riesgos e incógnitas aún abiertos.
* Condiciones necesarias para una futura autorización.

Identificar cuál sería la primera actuación razonable cuando el autor decida reanudar G9B.
No generar un nuevo diseño si el existente es suficiente. No adelantar G9B ni sus fases dependientes.
No convertir el cierre de 1.2.3 en una autorización implícita de G9B.
R4.6. Preparación de la transición editorial
Preparar desde GeoCeDG una ficha técnica breve de transición a `geocedg_book`, reutilizando los mecanismos de coordinación ya existentes.
Incluir:

* Identidad técnica del candidato 1.2.3.
* Futuro tag.
* Cambios funcionales relevantes desde el baseline editorial anterior.
* Documentación de usuario EN/ES.
* Cambios de comandos y herramientas.
* Compatibilidad de documentos.
* Limitaciones que el libro debe respetar.
* Capacidades que todavía no pueden presentarse como implementadas.
* Mapeos técnicos que previsiblemente necesitarán actualización editorial.

Comprobar la coherencia con el puente técnico-editorial vigente.
No modificar `geocedg_book`, su roadmap ni sus estados de autorización.
La adopción editorial efectiva de 1.2.3 se realizará después de publicar la release.
R4.7. Verificación y puerta de salida
Realizar los cambios autorizados en la línea descendiente de T.
Aplicar las verificaciones exigidas por el clasificador vigente, priorizando STATIC y el control de descendiente documental.
No repetir INTEGRATION, PACKAGING, FULL o FINAL por cambios exclusivamente documentales cuando el contrato permita reutilizar la evidencia existente.
Si una modificación considerada inicialmente documental afecta a la identidad técnica del producto o a sus artefactos, no incorporarla silenciosamente. Aplazarla o elevarla al autor.
R4 queda completada técnicamente cuando:

* La aprobación autoral del candidato está registrada.
* El expediente identifica T como destino de la futura etiqueta.
* El roadmap restante es coherente.
* Las deudas están reconciliadas.
* G9B permanece no autorizado.
* Existe una ficha de transición editorial.
* Las verificaciones exigidas son satisfactorias.
* El candidato y sus artefactos permanecen inalterados.
* Existe un commit documental exacto y limpio.

Si se cumplen estas condiciones, continuar automáticamente con R5 en su alcance no destructivo.
5. R5 — Limpieza global y cierre operativo
R5.1. Inventario completo
Realizar un inventario del entorno GeoCeDG, incluyendo:

* Ramas locales.
* Ramas remotas.
* Worktrees registrados.
* Worktrees y checkouts auxiliares.
* Stashes.
* Referencias especiales relevantes.
* Directorios temporales asociados al desarrollo.
* Artefactos de compilación y packaging.
* Evidencias de validación.
* Bundles de conocimiento y código fuente que existan en el entorno.

Limitar el análisis a elementos atribuibles al proyecto GeoCeDG.
No inspeccionar ni modificar otros proyectos del autor salvo las comprobaciones de coordinación expresamente autorizadas.
R5.2. Clasificación de ramas y trabajos
Clasificar cada rama o worktree relevante en alguna de estas categorías:

* Activo y necesario.
* Integrado y potencialmente redundante.
* Histórico que debe conservarse.
* Trabajo exclusivo no integrado.
* Candidato pendiente de publicación.
* Elemento temporal potencialmente eliminable.
* Estado indeterminado que requiere investigación.

No considerar dos ramas equivalentes únicamente por compartir nombres, mensajes de commit o fechas.
Comprobar, según proceda:

* Ascendencia.
* Commits exclusivos.
* Equivalencia de cambios.
* Identidad de árboles.
* Modificaciones sin commit.
* Archivos no versionados.
* Archivos ignorados con valor operativo.
* Evidencias almacenadas localmente.
* Referencias desde contratos, registros y prompts.

La ausencia de commits exclusivos no implica por sí sola que un worktree sea eliminable.
R5.3. Preservación obligatoria
Conservar durante R5 y hasta la publicación efectiva:

* Candidato T.
* Rama `release/geocedg-1.2.3`.
* Línea documental de R3/R4/R5.
* Rama P0 y sus evidencias.
* Baseline `main` publicado.
* Artefactos congelados.
* Evidencias originales y suplementarias.
* Scripts utilizados en D-PKG-VERIFY y smoke empaquetado.
* Trabajos exclusivos no integrados.
* Material necesario para una futura reanudación de G9B.

Identificar cualquier evidencia cuyo almacenamiento actual dependa de un worktree potencialmente temporal.
Preparar su preservación mediante los mecanismos existentes, sin sobrescribir evidencias originales y comprobando la identidad de las copias.
R5.4. Plan de limpieza
Preparar una propuesta de limpieza concreta, no una recomendación genérica.
Para cada eliminación propuesta, indicar:

* Elemento exacto y ruta.
* Tipo de elemento.
* Identidad Git cuando proceda.
* Motivo de redundancia.
* Evidencia de integración o preservación.
* Existencia de contenido exclusivo.
* Espacio recuperable, cuando pueda determinarse.
* Comando exacto propuesto.
* Riesgo y posibilidad de recuperación.

Separar:
A. Elementos que pueden eliminarse antes de publicar 1.2.3.
B. Elementos que solo pueden eliminarse después de publicar y verificar 1.2.3.
C. Elementos que deben conservarse para la futura reanudación.
D. Elementos que requieren una decisión específica del autor.
Agrupar las propuestas de eliminación segura para que el autor pueda autorizarlas conjuntamente.
No ejecutar todavía dichas eliminaciones.
R5.5. Restricciones operativas
No ejecutar sin autorización específica:

* `git branch -D`.
* `git push --delete`.
* `git worktree remove --force`.
* `git clean`.
* Eliminaciones de stashes.
* Resets destructivos.
* Expiración de reflogs.
* Garbage collection agresiva.
* Borrado masivo de directorios.
* Eliminación de artefactos o evidencias.

No trasladar ni eliminar silenciosamente archivos ignorados del checkout principal.
No cambiar las configuraciones globales de Git, credenciales, herramientas ni entornos del autor.
No convertir la limpieza en una reestructuración de la capa operativa.
R5.6. Preparación del estado de suspensión y reanudación
Comprobar que, después de la futura publicación y limpieza autorizada, GeoCeDG pueda quedar en un estado operativo fácilmente recuperable.
Identificar:

* Checkout principal que se conservará.
* Ramas de trabajo que deban mantenerse.
* Documentación canónica de entrada para una nueva sesión.
* Comandos y procedimientos existentes de bootstrap, ejecución y verificación.
* Baseline de producto.
* Evidencias que deberán mantenerse.
* Próxima fase autorizable.
* Deudas pendientes y condiciones de reapertura.

Revisar la vigencia de `bundle_knowledge` y `bundle_source` respecto al futuro baseline publicado.
Proponer su eventual actualización después de publicar 1.2.3 si procede conforme a los mecanismos existentes. No generar ahora bundles que se presenten como representativos de una release todavía no publicada.
6. Agilidad y control de alcance
Usar la misma sesión coordinadora.
Delegar revisiones de solo lectura cuando resulten útiles.
No repetir auditorías técnicas ya completadas si no existen cambios que invaliden sus resultados.
No ampliar la funcionalidad del producto.
No introducir refactorizaciones.
No ejecutar nuevas campañas de rendimiento, memoria, regresión o endurecimiento.
No resolver deudas por iniciativa propia.
No ejecutar FINAL.
Mantener el enfoque de GeoCeDG como plataforma CeDG, preservando todos los contratos geométricos y arquitectónicos vigentes.
7. Entregables
Presentar un único informe ejecutivo, con referencias a los registros detallados, que incluya:

1. Identidades Git inicial y final.
2. Registro de aprobación autoral de 1.2.3.
3. Resultado de R4.
4. Cambios realizados en roadmap y documentos normativos.
5. Catálogo consolidado de deudas y principales riesgos.
6. Estado y condiciones de reanudación de G9B.
7. Preparación de la transición editorial.
8. Verificaciones nuevas y reutilizadas.
9. Confirmación de inmutabilidad de T y de los artefactos.
10. Resultado del inventario R5.
11. Plan concreto de eliminaciones propuestas, agrupadas para autorización.
12. Elementos que deberán preservarse.
13. Tareas que solo podrán ejecutarse después de la publicación.
14. Decisiones pendientes del autor.
15. Procedimiento final de publicación actualizado y preparado.

Incluir una síntesis del roadmap restante que permita al autor comprender las futuras líneas de trabajo sin consultar toda la documentación histórica.
8. Condición de parada
Detenerse después de completar R4 y el alcance no destructivo de R5.
Presentar al autor el plan de eliminaciones concretas para su aprobación conjunta.
No crear todavía la etiqueta `v1.2.3`, no promover a `main`, no realizar push y no crear ninguna GitHub Release.
El objetivo es dejar GeoCeDG 1.2.3 aprobado, con el proyecto consolidado documentalmente y preparado para completar su limpieza y publicación mediante las siguientes autorizaciones expresas.
```

## Anexo B — decisiones del autor del 2026-12-01 (fecha, FINAL, OBS-123-1), texto literal

Escritas por el autor en la conversación el 2026-12-01. Copia en
`artifacts/agent/geocedg-1.2.3-obs-123-1-evidence/author-decisions-2026-12-01.txt` (SHA-256
`430708806bc4398c93d3dbbf244154126568c12497d4c3e9deff24c9922e3ca8`).

```text
Confirmo 2026-12-01 como fecha de versión de GeoCeDG 1.2.3. Mantener el candidato T y todos los artefactos congelados, sin reconstruirlos.

Confirmo asimismo que no se requiere ejecutar FINAL para el cierre de esta release.

Respecto a OBS-123-1, acepto provisionalmente su tratamiento como limitación conocida no bloqueante, diferida hasta después de 1.2.3. Conservar la evidencia reproducible, incluyendo la justificación de que no constituye una regresión introducida por el candidato T. No modificar el producto por esta observación.

Antes de preparar la autorización de R4/R5, proporciona:

1. Contenido literal y propuesta de resolución de las decisiones pendientes D-P0-2 (b y c) y D-P0-9, incluyendo BT-74.
2. Notas de release completas EN/ES.
3. Ruta exacta del paquete NC recomendado para mi smoke autoral y procedimiento breve para realizarlo sin afectar a mi instalación de trabajo.
4. Confirmación del destino exacto previsto para la etiqueta v1.2.3. El criterio establecido es preservar la correspondencia inequívoca entre la etiqueta, el candidato técnico T y los binarios congelados, distinguiendo T de sus descendientes exclusivamente documentales.

Mantener R1–R3 cerradas técnicamente, pendientes de aprobación autoral definitiva del candidato.

No iniciar R4/R5, no publicar, no crear la etiqueta y no ejecutar nuevas campañas de verificación.
```

## Anexo C — resolución del autor previa a R4/R5, texto literal

Escrita por el autor en la conversación el 2026-12-01. Copia en
`artifacts/agent/geocedg-1.2.3-author-decisions/author-decisions-pre-r4-r5-2026-12-01.txt` (SHA-256
`7b199ff9a4abf086652852d5cd0f238e0c12def91f2dd1edf81c234dbf3131d5`).

```text
GeoCeDG 1.2.3 — Resolución de decisiones autorales previas a R4/R5

Acepto los resultados comunicados y adopto las siguientes decisiones.

1. Identidad de la release

Fijo como destino definitivo de la futura etiqueta anotada "v1.2.3" el candidato técnico T:

- Commit: "503994b68553940b33b800d0281214eedbbfe8e6".
- Tree: "3408f843952cd2f40f0c071e47de916dc2429521".

La etiqueta deberá coincidir exactamente con la identidad del código fuente utilizado para construir los binarios congelados.

El futuro "main" podrá avanzar hasta el último descendiente documental aprobado P.

Adoptar este criterio como política general de futuras releases, mediante su formalización durante R4 y respetando los contratos vigentes. No modificar etiquetas históricas.

Actualizar posteriormente el expediente de publicación para reflejar esta decisión.

2. D-P0-2

(a) Acepto la resolución técnica de D-INFRA.

(b) Apruebo la redistribución en PROFILE NC, como obra propia bajo la clase CC-BY-4.0, de los cinco iconos de U2-R1 y R6-plus-E2; el texto de "assets-manifest.yml" se actualizará después de 1.2.3 sin reconstruir 1.2.3.

Distinguir la licencia individual de los activos de las condiciones de distribución del paquete binario completo.

(c) Ratifico la corrección del ejemplo de ejecución del verificador de packaging.

3. D-P0-9

(a) Acepto D-PKG-VERIFY como satisfecha para el candidato 1.2.3 y la creación de la deuda D-BT74-REG, con las condiciones de reapertura y repetición de la comprobación propuestas.

Incluir esta deuda en el incremento de endurecimiento posterior a 1.2.3.

Identificar en la evidencia existente la cobertura de cada requisito de BT-74, incluyendo latencia máxima del hilo de eventos, tiempos y consumo de memoria. Si algún indicador no fue medido, conservarlo explícitamente como cobertura pendiente. No ejecutar nuevas pruebas para completar estos indicadores ahora.

(b) Apruebo las condiciones de reapertura propuestas para D-PARTIAL, D-FOCAL, D-N6 y D-TOKEN, incluida la condición común asociada a defectos materiales observados.

4. Notas de release

Apruebo las notas EN/ES presentadas, con tres retoques:

- Distinguir la actualización desde 1.2.2 ensayada con MSI de la instalación limpia y desinstalación ensayadas con EXE, sin atribuir al segundo una comprobación experimental de actualización no realizada.
- Simplificar la descripción de OBS-123-1 para el usuario final: «Al abrir determinados documentos directamente desde el explorador de archivos, pueden actualizarse algunos atributos de presentación de objetos auxiliares ocultos. Esto no afecta a la geometría, los valores ni las relaciones de dependencia del modelo».
- Precisar el alcance de D-O9, distinguiendo la edición ordinaria del modelo con el Protocolo de Construcción activo de las operaciones propias del Protocolo de Construcción.

Mantener la descripción técnica completa de OBS-123-1 en los registros de validación.

5. Confirmaciones adicionales

Mantener las decisiones anteriores:

- Fecha de versión: 2026-12-01.
- Cierre sin FINAL.
- OBS-123-1: limitación conocida no bloqueante, diferida.
- G9B: DESIGNED — NOT AUTHORIZED.

Conservar estas decisiones para su incorporación literal a los registros versionados durante la próxima etapa autorizada.

No reconstruir paquetes, modificar T, alterar evidencias congeladas ni ejecutar nuevas verificaciones.

No iniciar todavía R4/R5, no crear la etiqueta y no realizar ninguna publicación remota.

Realizaré el smoke autoral del paquete portable antes de emitir la aprobación definitiva del candidato y la autorización de las siguientes etapas.
```
