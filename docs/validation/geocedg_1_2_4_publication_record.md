# GeoCeDG 1.2.4 — Registro de publicación

```text
GEOCEDG 1.2.4 — PUBLISHED (2026-12-03T11:27:08Z) — VERIFIED
etiqueta      = v1.2.4 (objeto 1f60b55f0141599abcbbc801c11fe148cbe3d31c) → T2 b1cdd454b44da1214c3e0b370e15b5e5c859fa4e, árbol bbc8b3c8f72ec098cade260d556f58601682e4df
main          = P afbfedb834d89d543ab398270cfb82bfc409c848, árbol d21cd8bebe50b27d1369452c85570466e09c4b5c
release       = https://github.com/mpradovelasco/GeoCeDG/releases/tag/v1.2.4 (latest, PROFILE NC, Windows x64)
fecha de versión 2026-12-02 ≠ fecha de publicación 2026-12-03
FINAL         = ACCEPTED / COMPLETE sobre T2 (verification-0b5c3418…, recibo 22cec0df…)
```

| Campo | Valor |
|---|---|
| Carácter | Registro aditivo de la operación de publicación de GeoCeDG 1.2.4 y de su cierre. Distingue `T2`, la etiqueta, `P` y este registro, que vive en el descendiente documental `Q` de `P` |
| Autorización | [registro de la aprobación autoral](geocedg_1_2_4_author_approval_record.md) (2026-12-03) y autorización exacta de publicación del mismo día ([anexo A](#anexo-a--autorización-exacta-del-autor-texto-literal)) |
| Registro canónico | [`docs/releases/v1.2.4.release.json`](../releases/v1.2.4.release.json) |
| Auditoría | checkout principal, ignorada por Git: `artifacts/agent/geocedg-1.2.4-publication/` (registro de pasos `publication-log.txt`, mensaje de la etiqueta, JSON de la release en borrador y publicada, auditoría anónima, estado del puente, `SHA256SUMS`) |

## 1. Identidades

| Papel | Commit | Árbol | Notas |
|---|---|---|---|
| `T2`, candidato técnico | `b1cdd454b44da1214c3e0b370e15b5e5c859fa4e` | `bbc8b3c8f72ec098cade260d556f58601682e4df` | fuente de los binarios (`source_revision`, procedencia `CLEAN`); destino de `v1.2.4`; segunda campaña `FINAL` aceptada con recibo y `STATIC`, `INFRA_UNIT`, `WORKSTATION` y `PACKAGING` aceptados sobre él |
| Etiqueta `v1.2.4` | objeto `1f60b55f0141599abcbbc801c11fe148cbe3d31c` | — | anotada, sin firma; pelada a `T2` en local, en remoto (`git ls-remote`) y en la API anónima |
| `P`, candidato documental confirmado por el autor | `afbfedb834d89d543ab398270cfb82bfc409c848` | `d21cd8bebe50b27d1369452c85570466e09c4b5c` | `main` publicado; registro de aprobación y expediente de publicación; `DOCUMENTARY_ONLY` frente a `T2`; `STATIC` `verification-f1885be6e30c4b7cab54e7828f31f579` `ACCEPTED / COMPLETE` |
| `D2` | `fcccfaa07ae38c02035b1726782d46bd35bb820d` | `a9694f61169eadfe66860e8f2d50c694af5bb134` | registro de la corrección R1; `DOCUMENTARY_ONLY` |
| `main` anterior | `0829c196019c6380e2384273cbc6807ea10628ae` | `f732c2217eef196099e5e65253e091018021e368` | base remota (1.2.3) comprobada antes y justo antes del push |
| Este registro y el registro de release | descendiente documental `Q` de `P` | — | su promoción a `main` requiere la autorización exacta del autor |

## 2. Operación (2026-12-03, hora local +01:00)

| Paso | Hora | Resultado |
|---|---|---|
| Comprobaciones previas | 12:25:18 | `P` y `T2` con sus árboles; `T2` y el `main` remoto antecesores de `P`; `main` = `origin/main` = remoto = `0829c196`; checkout principal y worktree de integración limpios; sin `v1.2.4` local ni release; `SHA256SUMS.txt` de los paquetes 7/7 |
| Promoción | 12:25:29 | `git merge --ff-only` de `main` a `P`; base remota leída de nuevo justo antes de `git push origin afbfedb8…:refs/heads/main` (sin forzar): `0829c19601..afbfedb834`. El servidor informó «Bypassed rule violations for refs/heads/main: Changes must be made through a pull request. Cannot change this locked branch» (excepción administrativa de `AGENTS.md` §8.1). Después: remoto = `origin/main` = local = `P`, árbol `d21cd8be…` |
| Etiqueta | 12:25:53 | `git tag -a v1.2.4 b1cdd454…` con el texto del [expediente](geocedg_1_2_4_publication_dossier.md) §5 completado con `P` (`tag-message-v1.2.4.txt`, SHA-256 `71e7514a3b439f61c0c7a25ecaff629c1287de34527358b9bdf9458adfc573ea`); `v1.2.4^{commit}` = `T2`, `^{tree}` = `bbc8b3c8…`; `T2` antecesor de `main`; `git push origin refs/tags/v1.2.4`: `[new tag]`; remoto: objeto `1f60b55f…`, pelado `b1cdd454…`; `v1.2.2` y `v1.2.3` sin cambios |
| Borrador | 12:26:06 | `gh release create v1.2.4 --draft --verify-tag --title "GeoCeDG 1.2.4"` con `release-body.md` y los nueve activos. API: release 467641920, borrador, no preliminar, título y cuerpo iguales al aprobado; nueve activos `uploaded` con nombre, tamaño y `digest` SHA-256 iguales a los locales |
| Publicación | 12:27:07 | `draft=false`, `latest`; `published_at` `2026-12-03T11:27:08Z`; `releases/latest` = `v1.2.4`; las releases `v1.2.0`–`v1.2.3` siguen publicadas con sus nueve activos |
| Auditoría anónima | 12:27–12:30 | sin credenciales: las nueve URL de descarga responden HTTP 200; tamaños y SHA-256 recalculados sobre las descargas iguales a §3; API anónima: release publicada, no borrador ni preliminar, `latest` = `v1.2.4`; referencia `refs/tags/v1.2.4` → objeto `1f60b55f…` → commit `b1cdd454…`; `main` = `afbfedb8…` |

## 3. Notas publicadas y precisión terminológica

El cuerpo publicado es `release-body.md` (SHA-256 `e51ecfb4b282b8a62dda2e87b5882a50189234bd53901a84a4f2a123d2d9ea79`): inglés, `---` y español; copias
`release-notes-en.md` (`987abc36dd471418485801afe27daed083b2a655ae231bfc7870b56e5ed20cb6`) y `release-notes-es.md` (`7339c14f92fbf4b63a999f14d4492040916d8c7b92ecff4aaac18b3d0b09cecf`) en la carpeta de auditoría.
Coincide con las notas del [expediente](geocedg_1_2_4_publication_dossier.md) §2, salvo la precisión terminológica
que el autor pidió al autorizar la publicación: el indicador DXF se describe como «periodicity flag (bit mask 2 of group
code 70)» y «indicador de periodicidad DXF (máscara 2 del código de grupo 70)», en lugar de «value 2 in group 70» y
«valor 2 del grupo 70», para no confundir la máscara con el valor completo del grupo. Por decisión del autor no se generó
un nuevo `P`: el expediente versionado conserva su texto y esta sección registra la aclaración. Las limitaciones
conocidas de 1.2.4 son las de esas notas. El mensaje de la etiqueta no describe el indicador por su valor y no cambia.

| Activo publicado | Bytes | SHA-256 |
|---|---|---|
| `GeoCeDG-1.2.4-windows-x64-nc.zip` | 106 626 260 | `b6d7bcdcb83f151aa2881ed75b6ab3fd1f2ae2034b6b037ccb74cc5971c58a48` |
| `GeoCeDG-1.2.4-windows-x64-nc.msi` | 99 982 894 | `54c5535b85ff91853ccb26b1ebf764a519a4bf06540deb18846c442e59a3ae59` |
| `GeoCeDG-1.2.4-windows-x64-nc.exe` | 100 556 288 | `c7c9919562eb6f15b9f42fb0b84d64d9088854e02158a300c3e9861a31be0956` |
| `SHA256SUMS.txt` | 689 | `cee1163a35547ed104361e1a156b18dbf2e23e6d6807856db931f26da3556e94` |
| `app-image.SHA256SUMS.txt` | 46 123 | `39864672bbe40b935fa76b0f4af857baaa7c9f8545c652c29fd2c9553bc03223` |
| `build-manifest.json` | 6 943 | `488d7ff3366a8c8c2c92cf0461dc1d593eaaecdfe7c607b2b8dedde52146ecc8` |
| `geocedg-windows.cdx.json` | 161 462 | `0949f8a4c7234c66d7224124a9360d3cbff9bd459ed3cb29f9264fa261d81348` |
| `resolved-runtime-components.json` | 51 525 | `66cddeb1136478ff810cabd17e6587d24c321e33009cc16ae5763f22772db170` |
| `NC_DISTRIBUTION_NOTICE.txt` | 1 847 | `eea919bb716b916b84a8768ec61b0d70068e4fd1bd1cef1b4d5f0b8794856281` |

Los paquetes no se reconstruyeron: son los congelados de `artifacts/packaging/windows-1.2.4-nc-candidate-r1/`.

## 4. Cierre de los bloques A, B y C

| Bloque | Estado |
|---|---|
| A — DT-2 | opción R implementada, verificada, aprobada por el autor y publicada en 1.2.4; RA-1 realizada por el autor, satisfactoria. **Cerrado** |
| B — D-CU2 e inventarios | corrección B-1 con salvaguardas e inventarios `FINAL` recuperados; verificación integral restablecida (segunda campaña `FINAL` aceptada); aprobados y publicados. **Cerrado** |
| C — mantenimiento operativo | D-C1…D-C8, política de bundles, frontera upstream como aceptación, regla de autosuficiencia y comprobación preventiva aprobados y publicados. **Cerrado**, salvo la obligación de generar y verificar los bundles definitivos sobre el baseline publicado, que sigue pendiente (§5) |

## 5. Obligaciones operativas restantes

1. **Promoción de `Q`** con la autorización exacta del autor (`AGENTS.md` §8.1). Hasta entonces el puente técnico-editorial
   ve `v1.2.4` como etiqueta sin registro (`VERSION_TAG_WITHOUT_RELEASE_RECORD`) y mantiene `PUBLIC_RELEASE:v1.2.3`.
2. **Bundles definitivos** (`bundle_knowledge`, `bundle_source` y los perfiles especializados) sobre el `main` publicado
   tras `Q`, con los mecanismos canónicos. **No generados todavía; no resueltos.** Los bundles anteriores se conservan.
3. **Puente técnico-editorial**, sólo lectura. Antes de `Q` (`bridge-status-before-q.txt`): GeoCeDG y libro limpios y
   sincronizados; referencia publicada `PUBLIC_RELEASE:v1.2.3`; `v1.2.4` inelegible por falta de registro; alineación
   del libro `EDITORIAL BASELINE STALE`, como se esperaba. El registro de release cumple el esquema y coincide con el
   objeto de etiqueta, `T2`, su árbol y `package.yml` en `T2` (`1.2.4` / `2026-12-02`). La comprobación con
   `PUBLIC_RELEASE:v1.2.4` se repite después de promover `Q`. `geocedg_book` no se modifica; su adopción de 1.2.4 es una
   decisión editorial separada.
4. **Revisión operativa focal (sólo identificación; ninguna eliminación ejecutada):**

   | Elemento | Estado | Disposición propuesta |
   |---|---|---|
   | Worktree `GeoCeDG-wt-1-2-4` (`integration/geocedg-1.2.4`) | limpio, en `P`; contiene `Q` | conservar hasta promover `Q` y generar los bundles |
   | Worktrees `GeoCeDG-wt-1-2-4-a`, `-b`, `-c` (`feature/geocedg-1.2.4-a-dt2`, `-b-dcu2`, `-c2-ops`) | limpios; ramas integradas en `main`; carpetas `artifacts` locales (`-c`: unos 206 MB) | retirables con autorización específica, tras copiar o verificar que su evidencia está en el checkout principal |
   | Ramas `research/geocedg-1.2.4-a-dt2`, `research/geocedg-1.2.4-b-dcu2`, `maintenance/geocedg-1.2.4-c-ops` | integradas en `main` | retirables con autorización específica |
   | Worktree DXF-BATCH (`phase/pre-g9b-maint-a-dxf-batch`) | conservado por D-B4 | sin cambio |
   | Worktree `GeoCeDG-wt-1-2-3` y demás ramas históricas | fuera de este ciclo | sin cambio (no se reabre la limpieza de 1.2.3) |
   | Evidencias `artifacts/agent/geocedg-1.2.4-*`, paquetes `windows-1.2.4-nc-candidate` y `-r1`, modelos versionados | selladas | conservar |

## 6. Estado de cierre

GeoCeDG 1.2.4 está **publicada y verificada**. Quedan la autorización exacta de `Q`, los bundles definitivos y, con
autorización específica, la retirada de los worktrees y ramas identificados. G9B sigue `DESIGNED — NOT AUTHORIZED`.

## Anexo A — autorización exacta del autor, texto literal

Transcripción no versionada `artifacts/agent/geocedg-1.2.4-publication/author-publication-authorization-2026-12-03.md`,
SHA-256 `7554452121a933913059ab63fb9d646b085cc93cd06b007e123c3ee9e8f61a44`.

```textGeoCeDG 1.2.4 — Autorización exacta de publicación
CONFIRMO Y AUTORIZO EXPRESAMENTE LA PUBLICACIÓN DE GEOCEDG 1.2.4.
De conformidad con AGENTS.md §8.1, autorizo las siguientes operaciones e identidades exactas:
Candidato técnico T2 — destino de la etiqueta anotada `v1.2.4`:

* Commit: `b1cdd454b44da1214c3e0b370e15b5e5c859fa4e`.
* Tree: `bbc8b3c8f72ec098cade260d556f58601682e4df`.

Candidato documental P — destino de `main`:

* Commit: `afbfedb834d89d543ab398270cfb82bfc409c848`.
* Tree: `d21cd8bebe50b27d1369452c85570466e09c4b5c`.

Ratifico mi aprobación definitiva del candidato, incluido el smoke autoral satisfactorio y RA-1.
Apruebo las notas EN/ES preparadas y el mensaje de la etiqueta, con una única precisión terminológica: cuando se describa el indicador de periodicidad DXF, utilizar una expresión equivalente a «indicador de periodicidad (máscara 2) del código de grupo 70», evitando confundir la máscara con el valor completo del grupo.
Si la formulación existente ya es inequívoca, mantenerla.
No generar un nuevo candidato P por esta precisión. Si fuera necesario modificar el expediente versionado, incorporar la aclaración al registro pospublicación.
Confirmo:

* Título: `GeoCeDG 1.2.4`.
* Fecha de versión: 2026-12-02.
* Perfil de distribución: NC.
* Publicación como versión estable y `latest`.
* Cuerpo bilingüe, inglés seguido de español.
* Publicación exclusiva de los nueve activos definitivos construidos desde T2 y conservados en `artifacts/packaging/windows-1.2.4-nc-candidate-r1/`.

1. Publicación
Ejecutar el procedimiento canónico del expediente de publicación:

1. Comprobar el estado vivo del remoto y las identidades autorizadas.
2. Promover `main` a P mediante avance rápido no forzado.
3. Crear y publicar la etiqueta anotada `v1.2.4` sobre T2.
4. Crear la GitHub Release como borrador.
5. Subir los nueve activos congelados.
6. Verificar nombres, tamaños, hashes y digests.
7. Publicar la release como `latest`.
8. Realizar la auditoría remota anónima.

Preservar las releases, etiquetas y paquetes anteriores.
No reconstruir paquetes, modificar T2 ni ejecutar otra campaña FINAL.
2. Cierre documental
Después de verificar la publicación, preparar el candidato documental pospublicación Q, incluyendo:

* `docs/releases/v1.2.4.release.json`.
* Registro de publicación y auditoría.
* Actualización definitiva del roadmap y del registro de deudas.
* Confirmación de cierre de los bloques A, B y C.
* Estado de las obligaciones operativas restantes.
* Comprobación del puente técnico-editorial en modo de sólo lectura.

Agrupar las actualizaciones en un único candidato documental.
Solicitar mi autorización exacta para promover Q conforme a AGENTS.md §8.1.
3. Bundles definitivos
Una vez promovido Q, continuar automáticamente con la generación y verificación de los bundles definitivos sobre el `main` publicado.
Aplicar la nueva política aprobada de inventario completo, contenido selectivo y referencias trazables, conservando los perfiles especializados.
Generar y verificar los perfiles canónicos correspondientes.
Proporcionar las rutas exactas, tamaños, SHA-256, commit, árbol e identidad de cada bundle, así como una descripción concisa de su cobertura.
Identificar expresamente los dos bundles generales que debo incorporar al contexto de mi proyecto ChatGPT:

* `bundle_knowledge`.
* `bundle_source`.

Conservar los bundles anteriores hasta verificar sus sustitutos y respetar sus órdenes de retención.
No modificar el código o relajar los contratos para conseguir una generación satisfactoria.
4. Cierre operativo
Realizar la revisión focal de ramas, worktrees y evidencias de 1.2.4 conforme a las autorizaciones anteriores.
Identificar los elementos que puedan retirarse de forma segura, sin ejecutar nuevas eliminaciones destructivas no autorizadas.
No repetir la campaña global de limpieza de 1.2.3.
No iniciar nuevas fases de desarrollo.
G9B permanece `DESIGNED — NOT AUTHORIZED`.
No modificar `geocedg_book`.
5. Condición de parada
Continuar automáticamente con las operaciones autorizadas, solicitando mi intervención únicamente ante la autorización exacta de Q o un bloqueo material.
El objetivo es concluir definitivamente GeoCeDG 1.2.4, publicar su registro canónico, recuperar los bundles actualizados y dejar el proyecto preparado para una suspensión temporal del desarrollo.
AUTORIZO PUBLICAR GEOCEDG 1.2.4 CON LAS IDENTIDADES EXACTAS INDICADAS.
```
