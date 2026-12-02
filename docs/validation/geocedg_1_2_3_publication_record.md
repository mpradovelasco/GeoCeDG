# GeoCeDG 1.2.3 — Registro de publicación

```text
GEOCEDG 1.2.3 — PUBLISHED (2026-12-02T13:34:05Z) — VERIFIED
etiqueta      = v1.2.3 (objeto a5a5329e56cbd92c09de664bc0ce069fc76d397f) → T 503994b68553940b33b800d0281214eedbbfe8e6, árbol 3408f843952cd2f40f0c071e47de916dc2429521
main          = P 2b1df18ddd62931c09ff44cf788838782e8105c1, árbol 70488ae8dfd9172f4ca4bd38819537ffed805d63
release       = https://github.com/mpradovelasco/GeoCeDG/releases/tag/v1.2.3 (latest, PROFILE NC, Windows x64)
fecha de versión 2026-12-01 ≠ fecha de publicación 2026-12-02
FINAL         = NOT EXECUTED (decisión del autor)
```

| Campo | Valor |
|---|---|
| Carácter | Registro aditivo de la operación de publicación de GeoCeDG 1.2.3 y de su cierre local. Distingue `T`, la etiqueta, `P` y este registro, que vive en un descendiente documental posterior de `P` |
| Autorización | instrucción del autor de la [autorización de publicación](geocedg_1_2_3_publication_authorization_record.md) y confirmación exacta de `P` del 2026-12-02 ([anexo A](#anexo-a--confirmación-del-autor-texto-literal)) |
| Registro canónico | [`docs/releases/v1.2.3.release.json`](../releases/v1.2.3.release.json) |
| Auditoría | checkout principal, ignorada por Git: `artifacts/agent/geocedg-1.2.3-publication-audit/` (salida de cada paso, mensaje de la etiqueta, JSON de la release y `SHA256SUMS`) |

## 1. Identidades

| Papel | Commit | Árbol | Notas |
|---|---|---|---|
| `T`, candidato técnico | `503994b68553940b33b800d0281214eedbbfe8e6` | `3408f843952cd2f40f0c071e47de916dc2429521` | fuente de los binarios (`source_revision` del manifiesto y del registro de distribución); destino de `v1.2.3`; las seis verificaciones de la release se aceptaron sobre él |
| Etiqueta `v1.2.3` | objeto `a5a5329e56cbd92c09de664bc0ce069fc76d397f` | — | anotada, sin firma; pelada a `T` en local y en remoto |
| `P`, candidato documental confirmado por el autor | `2b1df18ddd62931c09ff44cf788838782e8105c1` | `70488ae8dfd9172f4ca4bd38819537ffed805d63` | `main` publicado; contiene los registros de aprobación y de autorización; `DOCUMENTARY_ONLY` frente a `T`; `STATIC` `verification-1ce9b287f9f54d7e989b88f1ed85ba54` `ACCEPTED / COMPLETE` |
| `main` anterior | `b834585fef608dcea9273eb2dd82571505656069` | `6686c5db8c2c5ebcafd6defc99383f67bf844ac7` | base remota comprobada antes y justo antes del push |
| Este registro y el registro de release | descendiente documental de `P` | — | su identidad la da la entrega del coordinador; su promoción a `main` requiere la autorización exacta del autor |

## 2. Operación (2026-12-02, hora local +01:00)

| Paso | Hora | Resultado |
|---|---|---|
| Comprobaciones previas | 14:32:20 | `P` y `T` con sus árboles; `T` y el `main` remoto antecesores de `P`; `main` = `origin/main` = remoto = `b834585f`; worktrees limpios; sin `v1.2.3`; los nueve activos con sus SHA-256; `source_revision` = `T`; `package.yml` en `T`: `1.2.3` / `2026-12-01`; `DOCUMENTARY_ONLY` |
| Promoción | 14:32:33 | `git merge --ff-only` de `main` a `P`; base remota leída de nuevo justo antes de `git push origin refs/heads/main:refs/heads/main` (sin forzar): `b834585fef..2b1df18ddd  main -> main`. El servidor informó «Bypassed rule violations for refs/heads/main: Changes must be made through a pull request. Cannot change this locked branch» (excepción administrativa de `AGENTS.md` §8.1). Después: remoto = `origin/main` = local = `P` |
| Etiqueta | 14:32:54 | `git tag -a v1.2.3 503994b6…` con el texto del [expediente](geocedg_1_2_3_publication_dossier.md) §5 (sin líneas `Commit:` ni `Tree:`); `v1.2.3^{commit}` = `T` y `v1.2.3^{tree}` = `3408f843…`; `git push origin refs/tags/v1.2.3:refs/tags/v1.2.3`: `[new tag]`; `git ls-remote`: objeto `a5a5329e…`, pelado `503994b6…` |
| Borrador | 14:33:06–14:33:37 | `gh release create v1.2.3 --draft --verify-tag --title "GeoCeDG 1.2.3"` con el cuerpo bilingüe aprobado (`release-body.md`, SHA-256 `c0069e3d952282f94f0ab95177b3166e7302cfc4604d1401f086ea7ad9e6ce63`) y los nueve activos. API: release 466353567, borrador, no preliminar, título y cuerpo iguales a los aprobados; nueve activos `uploaded` con tamaño y `digest` iguales a los locales |
| Publicación | 14:34:04 | `draft=false`, `make_latest=true`; `published_at` `2026-12-02T13:34:05Z`; `releases/latest` = `v1.2.3` |
| Auditoría anónima | 14:34:19 | página de la release HTTP 200; API anónima: `latest` = `v1.2.3`, nueve activos; cada URL de descarga termina en HTTP 200 con el tamaño esperado y su `digest` de la API coincide con el SHA-256 local. `v1.2.0`, `v1.2.1` y `v1.2.2` y sus releases no cambian |

## 3. Activos publicados

| Activo | Bytes | SHA-256 (local = `digest` de GitHub) |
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

Los paquetes no se reconstruyeron ni se sustituyeron. Los binarios publicados no se volvieron a descargar: la
comparación usa el `digest` que calcula GitHub.

## 4. Limpieza posterior a la publicación

Autorizada por el autor (anexo A, punto 3). Mismas salvaguardas que el grupo A; sin opciones forzadas ni retirada
de atributos de sólo lectura. Detalle en la auditoría (`08-groupB-worktrees.txt`, `09-groupB-temp.txt`).

| # | Elemento | Resultado |
|---|---|---|
| B1 | worktree `GeoCeDG-wt-1-2-3-p0` | retirado con `git worktree remove` (227 MiB): limpio, `HEAD` `9daf427b` en `main`, sus 108 ficheros de evidencia en el principal, sin procesos ni ficheros de sólo lectura |
| B2 | worktree `GeoCeDG-wt-maint-gate-a-integration` | retirado (225 MiB), mismas comprobaciones (81 ficheros de evidencia) |
| B3 | worktree `GeoCeDG-wt-maint-roadmap-1-2-3` | retirado (225 MiB), mismas comprobaciones (216 ficheros) |
| D2 | worktree `GeoCeDG-wt-maint-dxf-batch-n0-s0` | retirado (359 MiB), mismas comprobaciones (163 ficheros) |
| B5 | rama `release/geocedg-1.2.3-p0` | borrada con `-d` (era `9daf427b27`), contenida en `main` |
| B7 y D15 | `%TEMP%\g123s` | 112 ficheros sin copia (105,6 MiB) archivados con verificación en `artifacts/agent/geocedg-1.2.3-g123s-residue/` (`RESIDUE-MANIFEST.tsv`); borrados 2 021 ficheros (1 246 MiB); **conservados 6 ejecutables de sólo lectura** (194 MiB) |
| B8 | `%TEMP%\geocedg-generated-state` | borrado (13 MiB) |
| D1 | worktree `GeoCeDG-wt-maint-a-dxf-batch` | **conservado**: sus app-images O1-B contienen tres `GeoCeDG.exe` de sólo lectura, y `git worktree remove` les quitaría el atributo |
| B4 y B6 | worktree y rama `release/geocedg-1.2.3` | **pendientes**: contienen este registro hasta que el autor autorice su promoción a `main`; después cumplirán las condiciones |

Se conservan D3–D7, D9–D14, D16 y D17; D8 queda diferido. Recuperado tras la publicación: unos 2,3 GiB. Los
paquetes publicados históricos (`artifacts/12n`, `packaging/windows-1.2.1-nc`, `packaging/windows-1.2.2-nc-candidate-4`
y `packaging/windows-1.2.3-nc-candidate`) y las evidencias con orden de retención siguen intactos. La evidencia
original de A-N2-R1 para DT-2 está en el archivo con retención `global-worktree-cleanup-2026-11-29`.

## 5. Bundles de conocimiento y código

Intento con el mecanismo canónico (`tools/knowledge/build-knowledge-bundle.ps1`) sobre el checkout principal
limpio en `P` (`2b1df18d…`, árbol `70488ae8…`), el 2026-12-02. **Ninguno de los dos se pudo generar**; no se
escribió ningún bundle y no se tocó el generador:

| Perfil | Resultado | Causa |
|---|---|---|
| `knowledge` | rechazado | un fichero seleccionado no es UTF-8 válido; al menos `geocedg/validation/pre-g9b-maint-a2/bs22-older-reader/older-reader-1.2.2.out.txt`, salida de consola guardada en la página de códigos OEM |
| `source` | rechazado | «Selected file has no explicit UTF-8 text policy»: los fixtures `.dxf` de `source/shared/common-jre/src/test/resources/org/geocedg/common/importer/dxf/`. Detrás está además `LayerManager.java`, fichero upstream modificado y sin registrar en `docs/upstream/modified-files.yml`, que el generador rechaza cuando lo selecciona |

Se conservan los bundles anteriores con su identidad: `source-kb-v1-517b1472…` y `knowledge-kb-v1-87d647e4…`
(`dc49185a`, 2026-09-11), `knowledge-kb-v1-1d0f0f57…` (`d9667c31`) y los demás de `artifacts/knowledge`.
Actuación focal necesaria, con autorización propia: política de texto para `.dxf` en los perfiles o en el
generador; tratamiento de las salidas de consola no UTF-8 de `geocedg/validation` sin alterar su evidencia; y
registro en `modified-files.yml` de `LayerManager.java` y de los 105 ficheros nuevos bajo `org/geocedg`. Después,
regenerar los bundles sobre el `main` publicado ([registro de deudas](../roadmap/geocedg_debt_register.md),
BUNDLE-GEN).

## 6. Estado de cierre

GeoCeDG 1.2.3 está **publicada y verificada**. Queda:

1. autorización exacta del autor para promover a `main` el descendiente documental que contiene este registro y el
   registro de release; hasta entonces, el puente del libro ve `v1.2.3` como etiqueta sin registro
   (`VERSION_TAG_WITHOUT_RELEASE_RECORD`) y sigue en `v1.2.2`;
2. después de esa promoción, B4 y B6;
3. la actuación focal de los bundles;
4. la siguiente actuación técnica que el autor desea considerar: la investigación de DT-2, con instrucción
   propia ([registro de deudas](../roadmap/geocedg_debt_register.md) §13). No ha empezado.

## Anexo A — confirmación del autor, texto literal

Escrita por el autor en la conversación el 2026-12-02, precedida de «Te respondo:». Copia en
`artifacts/agent/geocedg-1.2.3-publication-audit/author-confirmation-2026-12-02.txt` del checkout principal
(SHA-256 `ed0eea8e4760bf11479f1f37fd8f026137380fbcb4817841c1a8c45fed13030e`).

```text
GeoCeDG 1.2.3 — Autorización definitiva de publicación
1. Autorización expresa
CONFIRMO P Y AUTORIZO EXPRESAMENTE LA PUBLICACIÓN DE GEOCEDG 1.2.3.
De conformidad con AGENTS.md §8.1, apruebo y autorizo la promoción a `main` del siguiente candidato documental exacto P:

* Commit: `2b1df18ddd62931c09ff44cf788838782e8105c1`.
* Tree: `70488ae8dfd9172f4ca4bd38819537ffed805d63`.

La futura etiqueta anotada `v1.2.3` deberá apuntar exactamente al candidato técnico T, previamente aprobado:

* Commit: `503994b68553940b33b800d0281214eedbbfe8e6`.
* Tree: `3408f843952cd2f40f0c071e47de916dc2429521`.

Autorizo:

* La promoción no forzada de `main` a P.
* La creación y publicación de la etiqueta anotada `v1.2.3` sobre T.
* La creación de la GitHub Release.
* La publicación de los artefactos Windows x64 NC congelados.
* La auditoría remota posterior.
* Las operaciones locales de cierre pospublicación previamente definidas.

Mantener el título `GeoCeDG 1.2.3`, el cuerpo bilingüe aprobado, la fecha de versión 2026-12-01 y el perfil NC.
No reconstruir los paquetes, modificar T ni ejecutar FINAL.
2. Ejecución
Ejecutar el procedimiento canónico del expediente de publicación, respetando todas sus comprobaciones de identidad, ascendencia, integridad, licencias y estado remoto.
Verificar especialmente:

* Correspondencia exacta entre la etiqueta, T, `source_revision` y los binarios.
* Identidad de P como candidato autorizado para la promoción de `main`.
* Integridad de los nueve artefactos publicados.
* Coincidencia de hashes y digests locales y remotos.
* Disponibilidad pública de la GitHub Release y sus activos.

No crear un nuevo candidato P antes de publicar el aquí autorizado.
Si aparece un bloqueo material, conservar el estado y la evidencia y comunicarlo. No recurrir a force-push, cambios de protecciones ni operaciones destructivas.
3. Limpieza pospublicación
Acepto los resultados de la limpieza del grupo A.
Tras publicar y verificar satisfactoriamente 1.2.3:

* Ejecutar el grupo B conforme al plan aprobado.
* Autorizo adicionalmente la retirada de los worktrees D1 y D2, correspondientes a DXF-BATCH y `n0-s0`, siempre que se satisfagan las mismas condiciones de preservación, integración y seguridad.
* Conservar D3–D7 y D14.
* Diferir D8 hasta confirmar la historia de distribución de las compilaciones correspondientes.
* Conservar D9–D13.
* Ejecutar D15 conforme a B7.
* Conservar D16 y D17. No autorizo retirar atributos de sólo lectura ni forzar su eliminación.

Preservar los paquetes publicados históricos, evidencias, bundles con órdenes de retención y cualquier trabajo exclusivo.
No ampliar las campañas de limpieza de temporales.
4. Registro de release y bundles
Completar el registro canónico `docs/releases/v1.2.3.release.json`, la auditoría remota y los registros finales de cierre.
Respetar la política de autorización exacta para cualquier posterior promoción documental a `main`. Agrupar todos los registros pospublicación que sea posible en un único candidato documental final, evitando cadenas innecesarias de autorizaciones.
Actualizar los bundles mediante los mecanismos canónicos cuando esté establecido el baseline definitivo.
Si `LayerManager.java` u otra omisión de `modified-files.yml` impide generar correctamente `bundle_source`:

* No modificar las reglas del generador.
* No declarar como completo un bundle que no satisface su contrato.
* Conservar el bundle anterior, con su identidad exacta.
* Registrar el bloqueo y la actuación focal necesaria para resolverlo posteriormente.

No reparar ahora estas deudas ni retrasar la publicación por ellas, salvo que se identifique un defecto material de licencias o integridad de la distribución.
5. Siguiente actuación técnica
Confirmo que, una vez cerrada la publicación de 1.2.3, mi siguiente prioridad técnica será investigar DT-2, con vistas a una posible corrección en GeoCeDG 1.2.4.
Mantener preservada la evidencia original de A-N2-R1, incluyendo sus DXF, informes, manifiestos y referencias normativas.
No iniciar todavía la investigación ni modificar el importador.
No iniciar G9B ni el incremento general de endurecimiento DXF-BATCH.
No modificar `geocedg_book`. La coordinación editorial se realizará mediante otro asistente.
6. Entregable final
Presentar un informe ejecutivo breve con:

1. URL de la GitHub Release publicada.
2. Identidad exacta de la etiqueta y de `main`.
3. Artefactos publicados y verificación de sus hashes.
4. Resultado de la auditoría remota.
5. Registro canónico de release.
6. Limpieza realizada y elementos conservados.
7. Estado de los bundles y eventuales bloqueos.
8. Identidad del candidato documental pospublicación, si necesita autorización adicional.
9. Estado definitivo de cierre de 1.2.3.

Continuar automáticamente con las operaciones autorizadas siempre que se cumplan sus condiciones.
AUTORIZO PUBLICAR GEOCEDG 1.2.3 CON LAS IDENTIDADES EXACTAS INDICADAS.
```
