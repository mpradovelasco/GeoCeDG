# PRE-G9B-MAINT-A-DXF-BATCH — registro de adopción normativa condicionada (N2)

| Campo | Valor |
|---|---|
| Estado | **DXF-BATCH — NORMATIVE ADOPTION UNDER EXPRESS CONDITIONAL AUTHOR AUTHORIZATION.** Este registro ejecuta la autorización condicional del autor de §4.1 de su instrucción del 2026-11-29 («GeoCeDG — PRE-G9B-MAINT-A-DXF-BATCH — Consolidación normativa, adopción condicionada, prueba vertical e implementación»; texto literal en el anexo A del [registro N1](pre_g9b_maint_a_dxf_batch_n1_decision_record.md)). No es una aprobación propia: `selfApproved=false`; el agente no se atribuye autoridad. No declara `PASS — AUTHOR APPROVED` para nada, ni para ninguna implementación |
| Candidato normativo adoptado | **`8087c35a25551065c783a52144f9587687537481`** (árbol **`c55d91228a8ec77dc6dbc88646025c227031746b`**), rama `phase/pre-g9b-maint-a-dxf-batch-s0-r3`; STATIC **`verification-9409af0f0b814116a23e133a50056334`** aceptado y completo, `result_hash` `b365fa48ef119aa82641f85af0df41d2239eb84235e0fbd155088106527e8692` |
| Textos adoptados | [`cedg-dxf-batch-import/v1`](../../geocedg/specs/import/dxf-batch-import.md) revisión 11 tal como está en el candidato; [ADR 0046](../adr/0046-single-undo-step-for-dxf-batch-import.md) revisión 11; las enmiendas focales del anexo A del contrato (B-RC-1 a B-RC-6, B-ADR44-1, B-IMP-1, B-IMP-2, B-AX-1, B-EXP-1), aplicadas por este registro a `cedg-reference-store/v1`, ADR 0044, `dxf-spline-reference/v1`, `dxf-spline-approximation/v1` y `cedg-reference-export/v1` |
| Auditoría | [informe de auditoría N2](pre_g9b_maint_a_dxf_batch_n2_audit_report.md): dos auditores independientes, auditoría integral y tres rondas de reverificación |
| Implementación | autorizada condicionalmente por la misma instrucción (§5, I0; §6, I1) sobre una rama descendiente de este registro; el [prompt de implementación](../../.github/prompts/tasks/pre-g9b-maint-a-dxf-batch-implementation.prompt.md) queda efectivo para I0 |

## 1. Las nueve condiciones de §4.1

| # | Condición (literal) | Comprobación | Resultado |
|---|---|---|---|
| 1 | «Todas sus reglas sustantivas derivan de decisiones autorales expresas o de contratos ya aprobados.» | auditoría A, rondas 1 a 3; derivaciones del registro N1 §3 corregidas (DB-8, DB-12; DB-14 retirada) | se cumple |
| 2 | «DB-25a, DB-32, DB-33 y DB-34 coinciden exactamente con esta instrucción.» | auditoría A: contrato §1.7 literal; DB-32 (nueva aceptación ante cualquier estimación posterior) y DB-34 (los nueve puntos en ventana real) corregidas en la revisión 9 | se cumple |
| 3 | «La auditoría independiente no encuentra contradicciones materiales.» | ningún hallazgo MATERIAL en ninguna ronda de ninguno de los dos auditores; todos los SIGNIFICANT cerrados | se cumple |
| 4 | «No quedan decisiones arquitectónicas abiertas indispensables para la implementación.» | auditoría A: memoria (DB-12), autoridad de ids, paso 4 en el hilo de eventos y archivo de recuperación verificado antes de mutar resueltos | se cumple |
| 5 | «No se añaden garantías científicas no demostradas.» | ambos auditores: la evidencia de sondas se etiqueta como tal; la premisa de G1 se declara como premisa | se cumple |
| 6 | «Las modificaciones a R-c se limitan a la excepción transaccional del Undo único de importación.» | auditoría A: B-RC-1 y B-RC-3 acotados a las cláusulas de Undo; opción de ocultar retirada | se cumple |
| 7 | «El impacto upstream está identificado y justificado.» | auditoría A: ningún cambio de clases Undo heredadas, `Construction`, `MyXMLio`, núcleo o registro espacial; las rutas upstream se controlan con enganches de GeoCeDG; sin subclase de `GgbAPID`; parada genérica ante rutas no previstas (§19) | se cumple |
| 8 | «Las pruebas exigibles están especificadas y son ejecutables.» | auditoría B: BT-1 a BT-70 y SMK-1 a SMK-9, con controles negativos; nivel W registrado que falla sin pantalla | se cumple |
| 9 | «El candidato normativo está limpio y tiene la verificación correspondiente aceptada.» | candidato limpio; STATIC aceptado y completo, ligado a su commit y árbol | se cumple |

## 2. Tercera ronda de reverificación

Candidato `8087c35a25551065c783a52144f9587687537481` (revisión 11 del contrato), los mismos dos
auditores independientes, sólo lectura:

- Auditoría A: R1 (archivo de recuperación verificado antes de mutar, conforme a
  `document-insertion.md` §5.3, §5.5, §6.1 y §7.2) y R2 (criterio de aceptación de los sucesos
  acotados; refresco posterior al punto de linealización en la lista) **cerrados**; ningún hallazgo
  nuevo MATERIAL o SIGNIFICANT; el suceso del final del paso 5 es coherente con DB-10 y con la
  resolución focal; condiciones 1, 2, 4, 5, 6 y 7: **se cumplen**. Advertencia registrada: la captura
  del archivo cuesta del orden de 1,2–4,2 s en los documentos mayores medidos (S0 P11), por encima del
  objetivo de una porción; por el criterio de §12.9 se informará siempre al autor en el informe de I0
  con cifras de ventana real.
- Auditoría B: NB1 a NB3 **cerrados**; el preflight de `GeoCeDGRecoverySnapshot.capture` corre de forma
  síncrona en el hilo llamante, sin despacho anidado (comprobado en el código); BT-33, BT-59, BT-64 y
  BT-65 discriminan; condiciones 3, 5, 8 y 9: **se cumplen**.

Notas menores sin cambio del texto adoptado, que I0 incorpora como comprobaciones de la
implementación (refuerzan reglas existentes, no añaden reglas):

- la frescura de `E_begin` compara resumen, historial y almacén; la implementación compara además el
  XML del documento y el UUID del archivo de recuperación con el certificado capturado en `E_begin`;
- el preflight cambia temporalmente el registrador global (`Log`) y lo restaura en un `finally`;
  clasificado en G5 (diagnóstico).

## 3. Efectos del registro

- `cedg-dxf-batch-import/v1` (revisión 11) y la ADR 0046 (revisión 11) quedan **adoptados bajo
  autorización autoral condicional expresa**, ligados al candidato `8087c35a25551065c783a52144f9587687537481`; sus líneas de
  estado lo indican en el commit de este registro.
- Las enmiendas del anexo A se aplican literalmente a los contratos aprobados, cada uno con una fila
  de estado que remite a este registro (DB-2, opción A).
- DB-1, DB-2 y DB-17 quedan resueltas por ejecución de la autorización condicional; DB-20 queda
  resuelta: la base exacta de la implementación es este registro, descendiente del candidato.
- El roadmap recibe una entrada aditiva.

## 4. Límites

No autoriza push, promoción a `main`, etiquetas, releases, paquetes, cambio de versión ni `FINAL`.
No aprueba ningún resultado técnico. G9B sigue `DESIGNED — NOT AUTHORIZED`. La deuda preexistente
`INFRA_UNIT` del pin de `assets-manifest.yml` sigue visible. I0 e I1 siguen sujetos a sus puertas
(contrato §18.1) y a las condiciones de parada de la instrucción.
