# GeoCeDG — Registro de deudas y limitaciones

| Campo | Valor |
|---|---|
| Carácter | Registro vivo subordinado al [roadmap](geocedg_roadmap.md). Reúne el estado vigente de las deudas y limitaciones abiertas, con su ubicación futura propuesta. No sustituye los registros de cierre: la obligación literal, la evidencia completa y las condiciones de reapertura de cada deuda siguen en su registro de origen, que prevalece en caso de discrepancia |
| Creación | R4 de GeoCeDG 1.2.3, 2 de diciembre de 2026 ([registro R4](../validation/geocedg_1_2_3_r4_consolidation_record.md) §5). Sustituye como tabla viva al [registro de estado P0](../validation/geocedg_1_2_3_consolidated_status_record.md) §6, que se conserva |
| Base | Creación: `main` publicado `b834585f`; candidato 1.2.3 `503994b6`, aprobado por el autor y no publicado. Revisión P0 del ciclo 1.2.4 (2026-12-02): 1.2.3 publicada (`v1.2.3` → `503994b6`), `main` publicado `Q` `0829c196`; filas afectadas por el ciclo actualizadas y §14 añadido |
| Mantenimiento | se actualiza cuando una deuda cambia de estado, cuando el autor decide sobre ella o cuando una fase la cierra; cada cambio cita su fuente. Ninguna deuda se resuelve por consolidación documental |

## Naturaleza

| Clave | Naturaleza | Significado |
|---|---|---|
| **DFN** | deuda funcional | el comportamiento del producto difiere del contrato o de lo esperado y requiere una corrección |
| **DVA** | deuda de validación | el comportamiento está afirmado o se supone correcto, pero falta la prueba registrada, la medición o la caracterización exigida |
| **LIM** | limitación conocida | límite declarado y aceptado de una versión; no es un defecto |
| **MEJ** | mejora futura | capacidad o refinamiento no comprometido |
| **DIS** | restricción de distribución | condición legal o de licencia de la distribución |

Las clases de release del registro P0 (RB, PB, AL, DF, H) siguen siendo válidas para la historia de
1.2.3. «Sin decisión autoral» significa que el estado o la condición sólo constan como propuesta del
coordinador o como inventario; este registro no la da por aprobada.

## Fuentes

Cada fila cita su fuente por alias. Los ids marcados `(prop.)` los propone este registro porque la
fuente no da ninguno.

| Alias | Documento |
|---|---|
| [APR] | [registro de la aprobación autoral de 1.2.3](../validation/geocedg_1_2_3_author_approval_record.md) |
| [PUB] | [autorización de publicación de 1.2.3](../validation/geocedg_1_2_3_publication_authorization_record.md) |
| [R4] | [registro R4 de 1.2.3](../validation/geocedg_1_2_3_r4_consolidation_record.md) |
| [P0] / [OPS] | [registro de estado P0](../validation/geocedg_1_2_3_consolidated_status_record.md) / [plan operativo P0](../validation/geocedg_1_2_3_release_operations_plan.md) |
| [R1] / [RC] / [DOS] | [registro R1](../validation/geocedg_1_2_3_release_consolidation_record.md) / [registro del candidato](../validation/geocedg_1_2_3_release_candidate_record.md) / [expediente de publicación](../validation/geocedg_1_2_3_publication_dossier.md) |
| [CIE] / [MAT] / [DCHK] / [N1D] | [cierre de DXF-BATCH](../validation/pre_g9b_maint_a_dxf_batch_closeout_record.md) / [matriz de validación](../validation/pre_g9b_maint_a_dxf_batch_validation_matrix.md) / [corrección D-CHK](../validation/pre_g9b_maint_a_dxf_batch_dchk_corrective_record.md) / [decisión N1](../validation/pre_g9b_maint_a_dxf_batch_n1_decision_record.md) |
| [O1B] / [O9] / [MEMV] | [registro O1-B](../validation/pre_g9b_maint_a_dxf_batch_o1b_record.md) / [registro O9](../validation/pre_g9b_maint_a_dxf_batch_o9_protocol_edit_cost_record.md) / [validación de la admisión de memoria](../validation/pre_g9b_maint_a_dxf_batch_memory_admission_validation.md) |
| [AD] / [JCR] / [IR1] / [IIC] | [decisiones INTEROP](../validation/pre_g9b_maint_interop_author_decisions.md) / [cierre conjunto INTEROP](../validation/pre_g9b_maint_interop_joint_closeout_report.md) / [informe CLOSEOUT-R1](../validation/pre_g9b_maint_interop_closeout_r1_report.md) / [candidato integrado INTEROP](../validation/pre_g9b_maint_interop_integrated_candidate_report.md) |
| [AN2] / [AN1] | [informe A-N2-R1](../validation/pre_g9b_maint_a_n2_r1_report.md) y [registros de adopción](../validation/pre_g9b_maint_a_n2_adoption_records.md) / [aprobación A-N1](../validation/pre_g9b_maint_a_n1_author_approval_record.md) |
| [W2] / [A2D] / [A2R] / [B5aD] / [DXF0D] | [segunda ola](../validation/pre_g9b_maint_second_wave_consolidated_report.md) / [decisión A2](../validation/pre_g9b_maint_a2_author_decision_record.md) / [candidato A2](../validation/pre_g9b_maint_a2_candidate_report.md) / [decisión B5a](../validation/pre_g9b_maint_b5a_author_decision_record.md) / [decisión A-DXF0](../validation/pre_g9b_maint_a_dxf0_author_decision_record.md) |
| [U2A] / [U2R] / [U2R1] | [aprobación U2-R1](../validation/pre_g9b_maint_u2_r1_author_approval_record.md) / [candidato U2](../validation/pre_g9b_maint_u2_candidate_report.md) / [candidato U2-R1](../validation/pre_g9b_maint_u2_r1_candidate_report.md) |
| [MP0] / [MPP] / [AE] | [hoja de decisiones MAINT-P0](../validation/pre_g9b_maint_p0_author_decision_sheet.md) / [plan del programa MAINT](../architecture/pre_g9b_maint_program_plan_candidate.md) / [plan A–E de 1.2.3](../architecture/geocedg_1_2_3_program_plan_candidate.md) |
| [122A] / [122E] / [12x] / [120M] | [autorización de 1.2.2](../validation/geocedg_1_2_2_publication_authorization_record.md) / [evidencia de cierre de 1.2.2](../validation/geocedg_1_2_2_closing_evidence.md) / [disposición 1.2.x](../validation/geocedg_1_2_x_publication_status_disposition.md) / [mantenimiento posterior a 1.2.0](../validation/geocedg_1_2_0_post_release_locus_v2_point_interaction_closeout_record.md) |
| [CU10] / [CU10M] | [cierre CU10](../validation/pre_g9b_cu10_closeout_record.md) / [compromisos y deudas CU10](../validation/pre_g9b_cu10_commitments_and_debt.md) §5 |
| [R6G] / [R6REG] / [R7] / [R7REC] | [cierre R6-plus-G](../validation/pre_g9b_r6_plus_g_closeout_record.md) / [registro estructurado de deudas R6-plus](../validation/pre_g9b_r6_plus_g_structured_debt_register.md) / [cierre R7](../validation/pre_g9b_r7_closeout_record.md) / [reconciliación de deudas R7](../validation/pre_g9b_r7_debt_reconciliation.md) |
| [RM] / [CUSE] / [GUIA] | [roadmap](geocedg_roadmap.md) / [uso condicionado de Locus V2](../../geocedg/specs/locus/candidates/post-r1-conditioned-use.md) / [guía de usuario EN](../user/geocedg_user_guide_en.md) §15 |
| [AMAN] / [WPK] / [NC] / [COM] | [`assets-manifest.yml`](../../geocedg/resources/assets-manifest.yml) / [contrato de empaquetado](../../geocedg/specs/packaging/windows-packaging.md) / [PROFILE NC](../licensing/geocedg_profile_nc.md) / [PROFILE COMMERCIAL](../licensing/geocedg_profile_commercial.md) |

Ubicaciones: `ENDUR-DXFB` = incremento de endurecimiento de pruebas de DXF-BATCH posterior a 1.2.3
(sin arranque automático, D-P0-1 condición 4); `ADM` = próximo incremento que toque la admisión de
memoria; `MAINT-*` = incremento del programa PRE-G9B-MAINT ([MPP]); `CU` = incremento CU propio;
`NOTAS` = sólo notas de versión o guía; `G9` = puerta global G9; `G11/G12/G15` = sus propietarios;
`MV` = mantenimiento de verificación, sin identificador; `R5` = limpieza operativa.

## Riesgos principales

| Riesgo | Ids | Ubicación propuesta |
|---|---|---|
| Endurecimiento de pruebas de DXF-BATCH aplazado: 28 casos parciales, cinco obligaciones críticas, ninguno `PASS` | D-BT27, D-BT41, D-BT42, D-BT46, D-BT51, D-PARTIAL, D-FOCAL, D-N6, D-TOKEN | `ENDUR-DXFB` |
| Lanzador empaquetado del verificador O1-B sin prueba registrada | D-BT74-REG | `ENDUR-DXFB` |
| Memoria física conjunta de las dos JVM sin caracterizar | D-MEM-PHYS | `ADM` (fase sin decisión autoral) |
| Un `FINAL` futuro fallaría: prueba Desktop rota e inventarios `final.*` desfasados | D-CU2, FINAL-INVENTORY-STALE | ciclo 1.2.4, bloque B (diagnóstico autorizado; corrección a la puerta B) |
| DXF de AutoCAD con splines cerradas `70 = 15` rechazados, también en el lote; exponentes de tres cifras en la exportación ordinaria | DT-2, DT-1 | DT-2: ciclo 1.2.4, bloque A (investigación autorizada; diseño a la puerta A). DT-1: fuera del ciclo salvo dependencia inseparable y decisión del autor. Ambas en las notas de 1.2.3 ([PUB] §1) |
| Trazabilidad upstream incompleta: unos 100 ficheros GeoCeDG sin registrar en `docs/upstream/modified-files.yml` | UPSTREAM-BOUNDARY, BUNDLE-GEN-3, BUNDLE-GEN-4 | ciclo 1.2.4, bloque C (regularización focal autorizada) |
| Apertura en el arranque que cambia atributos de presentación de auxiliares ocultos | OBS-123-1 | después de 1.2.3 |
| Distribución comercial no autorizada; textos de estado de activos desfasados | PROFILE-COMMERCIAL, ICONS-5-TEXT, BRAND-STATUS-TEXT | términos externos; ICONS-5-TEXT en el bloque C del ciclo 1.2.4; BRAND-STATUS-TEXT sólo caracterización y propuesta |

## 1. DXF-BATCH, empaquetado y verificador de recuperación (O1-B)

| Id | Nat. | Origen y evidencia | Alcance | Estado (fuente decisoria) | Impacto / riesgo | Reapertura | Dependencias → ubicación propuesta |
|---|---|---|---|---|---|---|---|
| D-BT27 | DVA | [CIE] §7 (BT-27), §7.1, §9.2; DXF-BATCH cierre; [CIE] §7.1; `artifacts/agent/dxf-batch-closeout-final-evidence-2/` | Registrar como pruebas las seis variantes focales de BT-27 y una costura que aísle aplicabilidad y nº de objetos | Aplazamiento aprobado bajo condición, verificada (autor, [CIE] anexo C); fase movida a post-1.2.3 por D-P0-1 (autor, [P0] anexo B). Caso sigue `P` | Medio-bajo según [CIE] §7; bajo tras la condición | [CIE] §7.1; resumen [P0] §6.2; + cond. 5 de D-P0-1 | D-FOCAL (sondas) → ENDUR-DXFB |
| D-BT41 | DVA | ídem (BT-41); [CIE] §7.1 | Prueba E2E con un almacén real retenido en la barrera (costura en `GeoCeDGUndoManager`) | Ídem (aprobado bajo condición verificada) | Bajo; peor efecto: perder el paso de Deshacer previo | [CIE] §7.1 | Costura compartida con D-BT42 → ENDUR-DXFB |
| D-BT42 | DVA | ídem (BT-42); [CIE] §7.1 | Tarea real retenida más allá del aplazamiento y su aterrizaje | Aplazamiento aprobado (autor, anexo C); post-1.2.3 (D-P0-1) | Bajo | [CIE] §7.1 (+ cambio de `STORE_DEFERRAL_MS`) | D-BT41 → ENDUR-DXFB |
| D-BT46 | DVA | ídem (BT-46); [CIE] §7.1 | Almacén tardío retenido + documento con distribución de controles y nativos | Ídem | Bajo | [CIE] §7.1 (`ControlLayoutFileState`, contrato §12.8) | → ENDUR-DXFB |
| D-BT51 | DVA | ídem (BT-51); ninguna ([CIE] §7) | Inyectar el fallo de `createUndoState` de un almacén caduco | Ídem | Bajo (hipotético, contrato §12.7) | [CIE] §7.1 | Costura propia o decisión autoral sobre clase heredada de Undo (ámbito prohibido) → ENDUR-DXFB |
| D-PARTIAL | DVA | [CIE] §7 «Lectura», §9.2; [MAT]; [CIE] §7 | Regresiones negativas de BT-33, 36, 39, 56, 61, 69 y partes negativas de BT-52 y BT-67 | Aplazada (autor: «deudas menores justificadas», [CIE] anexo B pt 4); post-1.2.3 (D-P0-1). **Condiciones de reapertura aprobadas por el autor** ([APR] anexo C pt 3 b) | Bajo (sensibilidad de la prueba) | [P0] §6.2 tabla + condición común (defecto material observado en uso) | → ENDUR-DXFB |
| D-FOCAL | DVA | [CIE] §9.2; [CIE] §4, §7.1, §8.1 | Registrar como pruebas las sondas del cierre (§4, §7.1, BT-62/P5, mensaje 2.1 EN/ES) | Aplazada; post-1.2.3; reapertura aprobada (D-P0-9 b, [APR]) | Ninguno para el candidato; sin protección ante regresiones | [P0] §6.2 | → ENDUR-DXFB |
| D-N6 | DVA | [CIE] §9.2 (informe I1 §10); informe I1 §10 | El oráculo de temporales de Undo mira el directorio compartido | Aplazada (deuda de prueba); reapertura aprobada (D-P0-9 b) | Sólo pruebas (falso positivo) | [P0] §6.2 | Relación con OBS-CU1-UNDO-TEMP-FILES y los ~18 000 `GeoGebraUndoInfo*.ggb` ([OPS] §8.2) → ENDUR-DXFB |
| D-TOKEN | DFN (la fuente la agrupa en el endurecimiento de pruebas) | [CIE] §7 (BT-67), §9.2; lectura de código, [CIE] §7 | Que una porción descartada tras un cambio forzado del token termine en rollback | Aplazada con seguimiento; reapertura aprobada (D-P0-9 b) | Inalcanzable con la guarda de un lote por documento | [P0] §6.2 | Guarda de un lote abierto por documento → ENDUR-DXFB |
| D-BT74-REG | DVA | [APR] anexo C pt 3 (a), autor 2026-12-01; origen BT-74 [MAT] §5 (74.8); [RC] §4 (agente `-javaagent` en `GeoCeDG.exe` NC y sonda O1-B reutilizada); cobertura por requisito en `artifacts/agent/geocedg-1.2.3-author-decisions/bt74-coverage-1.2.3.md` (checkout principal) | Prueba registrada del lanzador empaquetado del verificador O1-B; cobertura no medida conservada: 74.1 latencia EDT con el producto empaquetado como anfitrión, 74.4 heap usado del anfitrión empaquetado, 74.8 prueba registrada | **Creada por el autor** al aceptar D-PKG-VERIFY como satisfecha; «no ejecutar nuevas pruebas ahora» ([APR] anexo C 3 a) | Bajo mientras el camino de lanzamiento no cambie | aceptadas por el autor ([APR] anexo C, 3 a): se reabre con cualquier cambio en `GeoCeDGRecoveryVerifier`, en su lanzamiento de producto, en el arranque de `GeoCeDG.main`, en la toolchain o en las opciones JVM de `package.yml`, o con cualquier fallo observado. Mientras no exista la prueba, cada paquete NC futuro repite la comprobación D-PKG-VERIFY antes de cerrar su empaquetado | Requiere app-image empaquetada en la prueba; base: agente de [RC] §4 → ENDUR-DXFB |
| BT-AL-PARCIALES (prop.) | LIM | [CIE] §7 tabla; [CIE] §7 | Casos parciales aceptados como limitación: BT-1 (variantes p=1..7 por lotes), BT-8 (latencia en ajuste costoso), BT-11 (variante de recuento), BT-24 (`D_r` no finita), BT-32 (temporizadores ≠ animación), BT-48 (instrumentación completa); BT-35/55/66 decididos (2.2, 2.4, 2.5) | Aceptados por delegación autoral («aceptar o aplazar deudas menores justificadas», anexo B pt 4; anexo C ratif. 4). Siguen `P` | Bajo | No fijadas en la fuente | Seguimientos opcionales: corpus por lotes (BT-1), prueba U (BT-24) → Opcional, sin fase |
| D-MEM | LIM | [CIE] §9.2, §3.9; [MEMV]; [CIE] §5 (70 recorridos) | Admisión de memoria conservadora: falsos rechazos con montones ≲ 800 MiB | Limitación aceptada; modelo aprobado provisionalmente (autor, [CIE] anexo B pt 2) | Bajo en el dominio ensayado | No fijadas; márgenes no se reducen sin evidencia experimental (anexo B pt 2) | Dos líneas de mejora, cada una con demostración ([CIE] §9.2) → NOTAS (ya en [DOS]) |
| D-MEM-PHYS | DVA | [CIE] §9.2, §11.3; [MEMV] §4.6; [RC] §6 (pico del verificador 324–374 MiB, sin OOM no inducido) | Memoria física conjunta de la JVM viva y la verificadora sin caracterizar | Deuda de caracterización (autor, anexo B pt 2); la instrucción R1→R3 la mantuvo general sin campaña ([R1] §3, D-P0-7). **Sin fase definitiva por decisión del autor** (2026-12-02, [PUB] §1) | Bajo con memoria suficiente; caída posible si el SO no respalda el montón vivo (no reproducido) | «Defecto material demostrado» (instrucción R1→R3 R2.5) | Aviso preventivo posible, no aplicado → ADM (propuesta [P0] §10) |
| D-O9 | LIM (fuente: «aplazada, deuda independiente»; [P0]: «AL de hecho, DF formal») | [O9]; [CIE] §9.1, §11.3; [O9] (`dxf-batch-i0-r3-evidence/o9-…`) | ≈4,2 s por alta/renombrado/baja con 13 601 filas del Protocolo, incluso con el panel cerrado; conducta heredada (`updateAll`) | Registro separado pedido por el autor (2026-11-30); fase sin decisión expresa. El autor pidió precisar en las notas su alcance: edición ordinaria con el Protocolo activo frente a operaciones propias del Protocolo ([APR] anexo C pt 4) | Rendimiento en documentos grandes | No fijadas | Extender el enfoque incremental de S6 o la política de acoplamiento de la vista → Deuda independiente del Protocolo; NOTAS |
| D-RESP | LIM | [CIE] §3.8, §9.2; informe I1 §8 | Sucesos sin Cancel > 100 ms: anfitrión 313–418 ms; `E_begin` ≤ 316 ms con 20 000 objetos | Aceptada (autor, decisión 2.3) | Bajo | Crecimiento significativo no explicado (2.3) | Pruebas de respuesta en la selección → NOTAS |
| D-PROJ | LIM | [CIE] §3.7, §9.2; informe I1 §9.2 | Proyección 1,35–1,50× en las primeras porciones; hasta 4× antes de la quinta | Aceptada (autor, 2.2) | Bajo, conservadora | No fijadas | → NOTAS |
| D-CAL | LIM | [CIE] §3.10, §9.2; informe I1 §9 | Duración calibrada en una estación y una composición | Aceptada (autor, 2.4) | La duración cambia en otro equipo | No fijadas | → NOTAS (en [DOS]) |
| D-N5 | LIM | [CIE] §9.2; informe I1 §15 | Frescura entre porciones recorre todos los objetos (< 1 ms con 21 000) | Aceptada (clasificación [CIE]; anexo C ratif. 4) | Bajo; roza §12.9 | «Coste medible» ([CIE] §9.2) | → — |
| D-UNDO-TXT | LIM | [CIE] §9.2; informe I1 §15 | Latencia de Deshacer/Rehacer mostrada como cifra, no intervalo | Aceptada; seguimiento opcional | Bajo | No fijadas | → — |
| D-R2 | LIM | [CIE] §9.2; informe I1 §10 | Error al presentar el aislamiento del último recurso: documento aislado sin diálogo | Aceptada | Bajo | No fijadas | Corregirlo toca Insertar archivo (contrato de inserción R6-plus F3) → — |
| D-F2 | LIM | [CIE] §9.2; informe I1 §10 | Si fallan los 10 `invokeLater`, el lote queda en `PROCESSING` con la guarda abierta | Aceptada | Sólo si AWT rechaza con la app viva | No fijadas | → — |
| D-F8 | LIM | [CIE] §9.2; informe I1 §10 | `Kernel.redo` heredado emite `REDO` aunque el Redo del lote se rechace | Aceptada (corregir exige tocar el núcleo, prohibido) | Bajo | No fijadas | → — |
| D-COAL | LIM | [CIE] §3.3, §9.2; [CIE] §3.3 | Notificación de estilo provisional por objeto frente a «coalesced» (§12.11) | Limitación aceptada (anexo B pt 5; anexo C ratif. 4) | Bajo, sólo vistas de presentación | No fijadas | → — |
| D-DEF | LIM | [CIE] §3.5, §9.2; focal BT-62/P5 | Lote completado altera `geogebra_defaults2d.xml` (`step` 1→0.1) como toda creación | Limitación aceptada (ídem) | Bajo | No fijadas | Corrección general en `GeoElement` (heredado) → — |
| O1B-R-LAUNCH (prop.) | LIM | [O1B] §10; [O1B] §10; [RC] §4 (`LAUNCH_FAILED` en 2 ms) | Política o antivirus impide arrancar el lanzador → `LAUNCH_FAILED` (seguro, pero impide el lote) | Registrado, **sin decisión autoral** ([P0] §6; [APR] §6 n.º 6). No observado en R2 ([RC] §8) | Impide lotes en equipos restringidos | No fijadas | → Al planificar ENDUR-DXFB |
| O1B-R-TERM (prop.) | LIM | [O1B] §10; [O1B] §2.4, §10 | Terminación simultánea de ambos procesos deja el directorio privado (copia del documento) en el temporal hasta la siguiente verificación | Ídem | Copia del documento en `%TEMP%` | No fijadas | → Ídem |
| O1B-R-TEMP-SHARED (prop.) | LIM | [O1B] §10; [O1B] §10 | Temporal compartido entre usuarios: el barrido puede borrar el directorio de otra verificación (falla sin mutar) | Registrado, sin decisión | Bajo (temporal de Windows es por usuario) | No fijadas | → — |
| O1B-R-HSERR (prop.) | LIM | [O1B] §10; [O1B] §10 | `hs_err` se borra con el directorio privado; `ABNORMAL_EXIT` sólo da el código de salida | Registrado, sin decisión | Diagnóstico pobre de fallos nativos | No fijadas | → — |
| O1B-R-TIME (prop.) | LIM | [O1B] §10; [RC] §4; [O1B] §5; [RC] §4 | El tiempo hasta la confirmación crece con la verificación en frío (≈20 s con 13 400 objetos en desarrollo; 15,5–15,7 s en el producto 1.2.3) | Registrado; cancelable | Espera larga en documentos grandes | No fijadas | → NOTAS |
| O1B-OBS-EXPERTWORKER-ARGFILE (prop.) | DFN | [O1B] §10 «Observación fuera de alcance»; [O1B] §10 | `GeoCeDGExpertWorker` (ruta de desarrollo) escribe su fichero de argumentos en UTF-8 y el lanzador de Windows lo lee en la codificación nativa; O1-B lo corrigió sólo para su verificador | Registrado, **sin corregir ni decidir** | La fuente no lo cuantifica | No fijadas | → Sin ubicación |
| O1-NATIVE-RELOAD (prop.) | MEJ | [O1B] §10; `pre_g9b_maint_a_dxf_batch_o1_recovery_archive_proposal.md` §5; [O1B] §10 | Restauración tras Cancel/fallo y cada Undo/Redo de documentos grandes siguen siendo recargas nativas en el proceso vivo | Propuesta no autorizada | Coste en documentos grandes | No fijadas | → Sin ubicación |
| DXFB-NOCANCEL-FINAL (prop.) | LIM | [MAT] rev. 12; contrato `dxf-batch-import.md` rev. 13; [MAT] rev. 12; SMK-9 | La fase final del lote no es cancelable (Cancel retirado; «use Deshacer») | Comportamiento del contrato cerrado por el autor | UX | No fijadas | → NOTAS (en [DOS]) |
| DXFB-PROTOCOL-PLAYBACK (prop.) | LIM | [CIE] §3.1 (decisión 2.1); [CIE] §3.1, §8 | Lote rechazado antes de mutar mientras se reproduce el Protocolo, con mensaje EN/ES | Aprobada por el autor (2.1) | UX | No fijadas | → NOTAS (en [DOS]) |
| OBS-123-1 | LIM (con corrección y prueba diferidas) | [RC] §5, §8; [APR] anexos B y C pt 5; [RC] §5, §8; `artifacts/agent/geocedg-1.2.3-obs-123-1-evidence/` | Al abrir en el arranque (`GeoCeDG.exe <archivo>`, doble clic), cada número auxiliar oculto que fija el grado de un `BSpline` convertido/aproximado queda dibujable y gana `<labelMode val="2"/>` (1 413 en un documento con 1 413 `BSpline`); `loadFile` no lo reproduce | **Aceptada provisionalmente por el autor** como limitación no bloqueante, diferida a después de 1.2.3; no modificar el producto ([APR] anexo B) | Presentación; sin cambio de geometría, valores, identidades ni DAG. La cond. 5 de D-P0-1 nombra «persistencia/integridad documental»: no material según el coordinador, aceptada por el autor | No fijadas en la fuente | Ruta de conversión A-DXF1/DXF-BATCH; la prueba W de reapertura por el menú no cubre la carga de arranque → Corrección + prueba de la carga de arranque post-1.2.3 (propuesta [RC] §9 n.º 3); NOTAS con el texto simplificado aprobado ([APR] anexo C pt 4) |
| OBS-123-3 | LIM | [RC] §8; [RC] §3, §8 | `runtime/lib/modules` cambia de bytes en cada construcción (mismo tamaño y módulos) | Informativa; ninguna propuesta | Reproducibilidad binaria | No fijadas | Cadena jpackage/jlink → Ninguna |
| PKG-123-INSTALL-SCOPE (prop.) | DVA | [RC] §5, §8; [APR] anexo C pt 4; [RC] §5 | Actualización desde 1.2.2 ensayada sólo con MSI y en Windows Sandbox 10.0.26100; EXE sólo instalación limpia y desinstalación; ni otras versiones de Windows ni el equipo del autor | Riesgo residual registrado; el autor pidió distinguir MSI/EXE en las notas | Bajo | No fijadas | → NOTAS |

## 2. Interoperabilidad, DXF, B-spline y referencias

| Id | Nat. | Origen y evidencia | Alcance | Estado (fuente decisoria) | Impacto / riesgo | Reapertura | Dependencias → ubicación propuesta |
|---|---|---|---|---|---|---|---|
| DEBT-INTEROP-TESS-MEM | DFN | [AD] AD-1 (cond. 9), AD-5, AD-10; [AD] AD-1 (conjuntos C-4 y C-4b) | El presupuesto del almacén acota valores serializados, no la teselación construida al cargar | Abierta, sin implementar; exige autorización futura propia (autor, AD-1/AD-5/AD-10) | Polígonos densos dominan la memoria del ciclo completo | No fijadas | C-4 → Backlog MAINT sin id; NOTAS |
| DEBT-INTEROP-CLASSIC-API-SAME-XML | DFN | [AD] AD-6, AD-10; [IR1] §10 (A-1); [IR1] §10 | Classic conserva bytes opacos tras `setXML(getXML())` idéntico, contra `reference-store.md` §7.2 | Abierta; «Registrar como deuda» (autor AD-6); conservada AD-10 | Referencias conservadas, nunca perdidas | No fijadas | Arreglo propuesto: señal positiva de reemplazo + prueba Classic → Autorización futura |
| C-4 (margen) | LIM | [AD] AD-1, AD-5; [AD] AD-1 | Ciclo completo en 512 MiB (50 % de 1 GiB) sólo para los corpus y condiciones medidos; margen estrecho (≈40 MiB según [AE] §5); no es cota universal | Ratificado por el autor (AD-5 lectura (a); AD-10) | Agotamiento posible con corpus más densos o heap menor | No fijadas | DEBT-INTEROP-TESS-MEM → NOTAS |
| AR-1 (C1) | LIM | [AD] AD-5; AD-5 | C1 (separación de extremos ≥ 1e-8) es condición de envolvente para AutoCAD 2026 y los fixtures, no criterio universal de cierre | Ratificado por el autor | — | No fijadas | → Contrato EXP |
| AR-2 (C2) | LIM | [AD] AD-5; [AE] §5; AD-5; enmienda RX-A2 | C2 `Δu ≥ 1e-2·M_u` con falso positivo en 2/50 referencias (una curva de grado 1); aviso no bloqueante | Autor: mantener provisionalmente; no rebajar ni excepcionar | Avisos espurios | «Sin nueva evidencia y autorización» (AD-5) | → — |
| DT-1 | DFN | [AN2] anexo R2 §R2.2; [RM] 2026-11-26; [AN2] R2.2 | Exponentes de tres cifras en la exportación DXF **ordinaria** aprobada (silencioso, infrecuente) | Registrada, no autorizada (cierre A-N2 aprobado por el autor). Prioridad propuesta 2 | Portabilidad silenciosa a otros lectores | No fijadas | `MAINT-DXF-EXPORT-EXPONENT-PORTABILITY` → Mantenimiento propio |
| DT-2 | LIM (con investigación decidida) | ídem; [AN2] R2.2; §13 de este registro | Determinadas entidades `SPLINE` cerradas guardadas de nuevo por AutoCAD, con la combinación de indicadores `70 = 15`, no son admitidas por el importador actual (`PERIODIC_UNSUPPORTED`, fallo explícito); afecta también al lote. No se extiende a todas las splines cerradas, periódicas o racionales | **Limitación conocida no bloqueante de 1.2.3, en las notas** (autor, 2026-12-02, [PUB] §1). **Prioridad del autor:** investigación específica después de publicar 1.2.3 para decidir si puede resolverse en 1.2.4. Son pasos distintos: (1) investigación, decidida; (2) diseño de una posible solución; (3) autorización de implementación; (4) validación y eventual distribución en 1.2.4. No se da por hecho que exista una solución. **2026-12-02 (ciclo 1.2.4, bloque A):** el autor autoriza (1) y la preparación de (2) para la puerta A; no autoriza modificar el importador (§14) | Referencias cerradas que pasan por AutoCAD no se pueden reimportar | La investigación la abre una instrucción específica del autor | Actuación focal, independiente de G9B y del endurecimiento general, sin prejuzgar dependencias técnicas → investigación DT-2 posterior a 1.2.3; posible corrección en 1.2.4 |
| DXF-CONFORMANCE (prop.) | LIM | [AN2] adopción; [R6REG] O-11; [GUIA] §15; [AN2]; G9X1/F4-B | Conformidad declarada sólo para AutoCAD 2026 (`ACADVER` 25.1, ≤ 4 ulp + estructura) y ezdxf 1.4.2; otras versiones de AutoCAD no comprobadas (O-11, «coverage gap») | Aceptada (autor, RX-D18; O-11 retenida con el autor) | Lectores no ensayados | O-11: validación opcional (autor) | → NOTAS (guía) |
| RX-D19 | LIM | [AN2] R2.1; [AN2] | Valores con exponente de tres cifras en la exportación de referencias → `NOT_WRITABLE`/`EXPONENT_NOT_PORTABLE` | Fijada por el autor | Referencias no exportables en esos rangos | «Escritura sin exponente sólo como mejora probada» | DT-1 (análogo en la exportación ordinaria) → — |
| REF-EXPORT-FLOW (prop.) | LIM | [AN2] adopción; [DXF0D] §3; `apps/geocedg/application-profile.yml`; [DXF0D] §3 | Exportación de referencias sólo en el flujo DXF extendido; con `cedg.export.dxf.extended` desactivada no se exporta ninguna; `export.dxf-2d` sigue `experimental` con su bandera | Aprobado así (A-N2; A-DXF0) | — | No fijadas | → — |
| REF-READONLY (prop.) | LIM | `geocedg/specs/import/dxf-spline-reference.md`; [W2] §H; [DOS]; spec §; [DXF0D] §3 | Referencias de sólo lectura, no seleccionables ni imantables, sin uso por herramientas; visibles sólo en Gráficos 1 (Gráficos 2 diferido) | Contrato aprobado | — | No fijadas | → NOTAS (en [DOS], salvo Gráficos 2) |
| DXF-SUBSET (prop.) | MEJ | [MP0] §0; [AE] §5; [P0] §2; [MP0] §0 | Sólo `SPLINE` 2D; otras entidades (también para el lote), actualización dinámica de aproximaciones, persistencias R-b/R-d, migraciones automáticas: fuera | Fuera del programa inmediato (autor); R-d no autorizada | — | No fijadas | Contratos propios → Futuro |
| APPROX-NO-WEIGHTS (prop.) | LIM | [P0] §8; [GUIA] §15; D-A-9 ([MP0]); [GUIA] §15 | Aproximación A-DXF1 polinómica sin pesos (no NURBS); publica residuo en muestras y estimación, no cota global certificada | Aprobado así (D-A-8, D-A-9) | — | No fijadas | MAINT-A-DXF1b, MAINT-A-R → NOTAS (en [DOS]) |
| BS-22 (compat.) | LIM | [A2R] §7.2; [DOS] «Compatibility»; [A2R] | Lectores 1.2.2 y anteriores rechazan documentos con `BSpline` y no conservan referencias | Aceptado (notas de la ola, [A2D] §2) | Intercambio con versiones antiguas | No fijadas | → NOTAS (en [DOS]) |
| K15 | LIM | [A2D] §2; [W2] §H.6; [A2R] §5 | Una herramienta de usuario o macro de documento llamada `BSpline` (cualquier combinación de mayúsculas) oculta el comando nativo; una biblioteca de herramientas guardada que la contenga deja de poder leerse, sin que cambien sus bytes; los documentos existentes con esa macro cargan como antes | **Limitación conocida no bloqueante, en las notas de 1.2.3**, asociada a la resolución heredada de nombres de herramientas personalizadas (autor, 2026-12-02, [PUB] §1); sin cambio funcional | Confusión de comandos | No fijadas | P-16 (colisiones de biblioteca de usuario) → NOTAS (en [DOS] §2); sin prioridad de corrección |
| BSPLINE-64 (prop.) | LIM | [A2D] §2; [A2R] §7.3; [A2R] §7.3 | Más de 64 tramos: responde la ruta adaptativa del evaluador sin motivo propio; sin certificados (A4) | Aceptado (autor, [A2D]) | — | No fijadas | MAINT-A4 → — |
| κ_max = 2^16 | LIM | [A2D] §1; [A2R] §4.1 | Umbral candidato; la regla residual está inactiva en producción | Mantenido como candidato (autor) | Ninguno en producción | No fijadas | → — |
| BS-8 / BS-11 / BS-24 / AP-2 | MEJ | [AN1] §2; [A2D] §1; [AE] §5; [AN1]; [A2R] §4.2 | Obligaciones para incrementos futuros: BS-11 soporte local frente a cambios de grado/nudos; AP-2 no ordenar residuos y estimaciones sin justificación; BS-24 aplicabilidad de la procedencia (delegada a A-DXF1); BS-8 longitud frente a referencia | Registradas como obligaciones futuras (autor, A-N1); cierre de BS-24 tras A-DXF1 **no localizado** | — | No fijadas | MAINT-A3/A4 → Incremento B-spline futuro |
| INTEROP-AUDIT-HYP (prop.) | DVA | [IR1] §10; [IR1] §10 | Riesgos hipotéticos C-3, M-2, M-3, M-4 (desbordamiento `int` en `DxfReferenceStoreCodec.fill` con presupuestos ≳ 2 GiB), A-2, A-3 y lagunas de cobertura (reemplazo de `BSpline` con dependientes, Undo/Redo del reemplazo, `NOT_INTERPRETABLE` por reemplazo; Classic: descarte API, `openURL`, Base64) | Observaciones para el autor, sin defecto demostrado; DC en [AE] §5 | Bajo | No fijadas | → Sin ubicación |
| OBS-EXP-BSPLINE-LABEL (prop.) | DVA | [IIC] §12; [IIC] §12 | Etiquetado `b_{1}`/`b_{2}` observado con un segundo `BSpline` de grado literal | No investigado | Desconocido | No fijadas | → — |
| OBS-RC-S0-2 / OBS-RC-S0-3 | DFN | `pre_g9b_maint_a_dxf0_rc_candidate_report.md`; [IIC] §12; informe RC | Escáner de modo angular con entradas grandes distintas del almacén (S0-2, resto); `loadURL` devuelve `true` para cualquier carga `UEs` (S0-3) | Preexistentes; pines conservados | Bajo | No fijadas | → — |
| MAINT-A3 | MEJ | [MPP]; [GUIA] §15; [MPP] | Exportación DXF `SPLINE` de construcciones (Spline V2 sale como `LWPOLYLINE` aproximada) | Propuesto, no autorizado | — | — | Nunca en paralelo con EXP → MAINT |
| MAINT-A-DXF1b | MEJ | [MPP]; AD-3; AD-3 | Cota global certificada del error de aproximación (`B_DEPTH_MAX`, `B_WORK_MAX`) | Opcional, no autorizado | — | — | Tras DXF1 → MAINT |
| MAINT-A-R | MEJ | [MPP]; [MP0] D-A-1…5; [MPP] §7 | NURBS semántica nativa | Diseñado, no autorizado | — | — | A2 → MAINT |
| MAINT-A4 / A5 / A7 | MEJ | [MPP]; [MPP] | Modelo certificado; `SPLINE` derivada de SplineV2; periódica/no anclada y afinidades exactas | Diferidos | — | — | → MAINT |

## 3. Locus V2 y métricas

| Id | Nat. | Origen y evidencia | Alcance | Estado (fuente decisoria) | Impacto / riesgo | Reapertura | Dependencias → ubicación propuesta |
|---|---|---|---|---|---|---|---|
| L122-TOTAL (prop.) | LIM | [122E] §5; [122A] §1; [MP0] D-B-1b; [122E] | Longitud total condicionada = subtotal indefinido; ≈4,6–6,5 s por cambio real en el modelo del autor mientras exista | Aceptada como deuda de mantenimiento (autor, [122A] §1). **D-B-1b (O1/O2/O3) pendiente de decisión autoral** | Coste | No fijadas | `MAINT-B1-S0` → D-B-1b → `MAINT-B1a` → MAINT bloque B |
| L122-ORPHAN-AUTH (prop.) | DFN | [122E] §2, §5; [MP0] D-B-2; [122E] §2 | Redefinir un número de longitud deja su autoridad anterior sin lector | Aceptada 1.2.2; D-B-2 aprobada sólo B2-F1 (B2-F2 rechazada); N1 (§29) adoptada; implementación no autorizada | Autoridad huérfana | No fijadas | `MAINT-B2` → MAINT |
| L122-INTERSECT (prop.) | LIM | [122E] §5; [MP0] D-B-3; [122E] | `Intersect` sobre lugar condicionado +0,55–0,75 s por cambio real | Aceptada como limitación cuantificada (autor, D-B-3) | Coste | No fijadas | Política B3; `MAINT-PERF-O2a` opcional → NOTAS |
| L122-SLIDER-PIECE (B4) | LIM | [122E] §5; [MP0] D-B-4; [122E] | Pieza de dominio gobernada por deslizadores = ranura posicional | Aprobada (D-B-4: semántica posicional mantenida + prueba de regresión) | — | No fijadas | → NOTAS |
| D-V6 | LIM | [122E] §5; [MP0] D-B-3; [122E] | ≈0,9–1,1 s por cambio real frente al objetivo histórico de 1 s | Aceptada (D-B-3); no reoptimizar sin autorización ([122A] §4) | Coste | No fijadas | `MAINT-PERF-O2a` → NOTAS |
| B5a-LIMITS (prop.) | LIM | [B5aD] §1; `locus-v2-metrics.md` §28.3.1; [W2] §H; [B5aD] | Negativas conservadoras; límites 1–6 de §28.3.1 no detectables por muestreo finito; +60–80 % de coste por ruta; rango mostrado ≤ 1e5 (decisiones ≤ 1e6); la firma no prueba discontinuidad | Aceptadas por el autor ([B5aD] §1) | Indefinidos conservadores | No fijadas | → NOTAS |
| B5a-COMPAT (prop.) | LIM | [DOS] «Compatibility»; guía EN 1242–1243; [DOS] | Una longitud que 1.2.2 daba como número puede aparecer indefinida en 1.2.3 | Consecuencia aceptada de B5a | Documentos 1.2.2 | No fijadas | → NOTAS (en [DOS]) |
| EST25-1E11 (prop.; [P0] lo llama «§25 a coordenadas ≥ 1e11») | DFN | [W2] §H.3; `pre_g9b_maint_b5a_candidate_report.md` §6; informe B5a §6 | El estimador §25 admite valores erróneos desde `T ≈ 1e11` (0,1186 en lugar de 0,0894; 0 en 1e16) | **Sólo inventariada; sin decisión autoral** ([APR] §6 n.º 7) | Valores métricos erróneos sin aviso a coordenadas enormes | No fijadas | → «Al reanudar el desarrollo» |
| SPV2-PAIR-ORDER (prop.) | DFN | [W2] §H.4; [A2R] §7.3; [A2R] §7.3 | Orden no determinista de resultados públicos de pares SplineV2 (ids durables aleatorios): orden, lado evaluado y contadores varían | Sólo inventariada; sin decisión autoral | Reproducibilidad | No fijadas | → Ídem |
| CU-COND-EXPORT (prop.) | MEJ | [CUSE] §10.3; [RM] 2026-11-21 (D-V4); [CUSE] §10 | Exportación semántica (DXF, LaTeX) de regiones condicionadas: hoy se omiten con `EXISTENCE_NOT_ESTABLISHED` | Requisito de una línea futura sin id ni autorización (autor, D-V4) | Exportaciones incompletas con diagnóstico | No fijadas | Línea B-splines/representaciones derivadas → Futuro |
| CU-PROMOTION-K1-K2 (prop.) | MEJ | [CUSE] §11; [CUSE] §11 | Promoción por prueba de regiones condicionadas: K2 (reparametrización certificada), K1 (familia de raíces) | Capacidades separadas con aprobación propia | — | — | → Futuro |
| MAINT-B5b / T-A / raíz en salto alineado | MEJ | [MP0] D-B-1c, D-B-1d; [W2] §H; [MP0] | `conditioned-traversal/v2`; admisión T-A; descubrimiento de raíces de `Intersect` a través de un salto alineado | Diferidas (autor) | — | D-B-1c: tras validar B5a | B5a → MAINT |
| MAINT-I2G0 (I2G, I2G-3, OD-1, OD-2) | MEJ | [MP0] D-I2G; [AE] §5; [CU10M]; [MP0] | Barrera basada en riesgo para redefinición de salidas múltiples | D-I2G aprobada para caracterización y diseño; sin ejecutar | — | — | → MAINT |
| MAINT-S0/S1/N3/S2 (M09/I2) | MEJ | [MP0] D-M09; [CU10M]; [MP0] | Sustitución explícita `P → P'` | Dirección aprobada; S0 obligatoria; sin autorización | — | — | B2, I2G0 → MAINT |
| MAINT-F8 (F8) | MEJ | [MP0] D-F8; [RM] fila 9; [CU10M]; [CU10M] | `LOCAL_COMPONENT_FORWARD_ADDRESS_CREATION`; F8 desactivado | D-F8 aprobada sólo para caracterización (`MAINT-F8-S0`) | — | F8-min sólo con evidencia discriminante | U2 cerrado → MAINT |
| M08-D / I3 / DEBT-CU7-GENERAL-LOCUS-V2-POINT-DRAG | MEJ | [CU10M]; [MP0] §0; [CU10M] | Correspondencia dinámica, transición de soporte, reconstrucción y arrastre universal sobre Locus V2 | Fuera del programa inmediato (autor) | — | — | → Futuro |
| L120-POINT-INTERACTION (prop.) | LIM | [120M] §F; [12x] §4; [120M] §F | Primer clic sobre `s_2` ≈1 s; `s_2` inválida en `u = -π/6` sin investigar; extremo de arco abierto de longitud completa y rutas de carta certificada no revisados; continuación `FLOATING_POINT_UNCERTIFIED` | Aceptadas por el autor como no bloqueantes | La evaluación inválida queda sin caracterizar | No fijadas | → Caracterización independiente (sin fase) |
| CU-L (agrupado) | LIM | [CU10M] §5; [CU10M] §5 | L-CU1-TRANSLATION-RESOLUTION, L-CU1-CLASS2-REACH, L-CU1-AFFINE-FORMS, L-CU1-REVERSAL-DENSITY, L-CU1-IMPROPER-EVALUATOR, L-CU1-E2-LENGTH, TD-CU1-W1, L-CU2-SQRT-END-LENGTH, L-CU2-PERIODIC-CANONICALIZATION, L-CU2-CLOSED-PERIODIC-SEAM, L-CU2-INDEPENDENT-EXPRESSION-STATE, F-CU2-1/H-CU2A-8, R7-E, clase v3/V-CON-6/C09/C51/C70, H02 a gran traslación | Conservadas por el cierre CU10 (autor) | Fallos explícitos o clases limitadas | No fijadas | → Paquete métrico/científico futuro |
| CU-F (agrupado) | MEJ | [CU10M] §5; [CU10M] | O-CU2A-7/8/9, C22/C23/C40, H-d, OBS-CU3B1-DRIVER-SUPPORT-REDEFINITION-BARRIER, OBS-CU3B2-SILENT-DRIVER-REDEFINITION-REFUSAL | Diferidas | — | OBS-CU3B1: si se autoriza una ruta que cambie el soporte del conductor | I3, M09 → Futuro |
| OBS-CU3A-XMLEDIT-01 | LIM | [CU10M] §5; CU3-A §5 | El `consStep` persistido puede ocultar pasos tras insertar objetos editando el XML externamente | Abierta, no bloqueante | Fuera de mutaciones nativas | No fijadas | → — |
| LV2-SURFACE-LIMITS (prop.) | LIM | [GUIA] §15; [GUIA] §15 | Locus V2/SplineV2 madurez `experimental`; Locus V2 no es `Path` genérico; `Length(S,P,Q)` sólo con extremos de procedencia explícita; raíces materializables sólo con modelo certificado; ejes integrados no válidos como objetivo/espejo | Documentadas | — | — | → NOTAS/guía |
| R7-FAILCLOSED-AL (agrupado) | LIM | [R7REC] §8.3; [R7REC] §4 | CLIPBOARD-COPY-POINT-DRIVEN-LOCUS-SLICE, A3-PAIR-SOURCE-COMPATIBLE-STRUCTURAL-REDEFINE, LOCUS-PARTICIPANT-AXIS-NOT-SERIALIZABLE (límites fail-closed) | Limitaciones aceptadas (autor, DEC-R7-D3) | — | — | → — |

## 4. Interfaz, localización y textos

| Id | Nat. | Origen y evidencia | Alcance | Estado (fuente decisoria) | Impacto / riesgo | Reapertura | Dependencias → ubicación propuesta |
|---|---|---|---|---|---|---|---|
| OBS-123-2 | DFN (fuente: «deuda documental») | [RC] §8; [R1] §6; [R1] §6 | `geocedg.action.ImportDxfReference.long_help` (`application-profile.yml` l. 5005) afirma que Undo/Redo nunca cambian las referencias, sin la excepción del lote | Propuesta del coordinador; **sin decisión autoral explícita localizada** | Ayuda contradictoria con la guía corregida | No fijadas | Cadena de producto: exige candidato nuevo → Post-1.2.3 |
| GUIDE-120-PARA (prop.) | MEJ | [R1] §6; [R1] §6 | Retirada opcional del párrafo de estado de la continuación 1.2.0 (EN 528–531, ES 546–550) | No aplicada (decisión del coordinador): `PreG9BP1PublicSurfaceTest` exige «1.2.0» | Ninguno | — | Cambiar la prueba → Opcional |
| DXF-EN-TEXTS (D1 de la auditoría INTEROP) | LIM | [JCR] §11 (D1), §16; [AD] AD-10; [GUIA] §15; [JCR] §11 | Diálogo DXF extendido y su informe con textos en inglés (mensajes de `DxfReferenceExportAdapter`, enumeraciones, diálogo G9X1 heredado); sidecar en inglés canónico (D-UX-1b) | Aceptada por el autor («limitaciones de compatibilidad y localización», AD-10) | Localización | Sin traducción aprobada | → NOTAS (en [DOS]) |
| U2-RES (prop.) | DFN | [U2A] §3; [U2R1] §8; [U2R] §7; [U2R], [U2R1] | Ctrl+clic de Punto sobre Locus V2 por ruta heredada sin prueba; rechazo genérico de `GeoCeDGLocusV2Dialogs` antes del panel; código tipado entre corchetes al rechazar la confirmación; encadenamiento automático de la longitud (requiere decisión autoral); botón **Aceptar** en idioma de Swing | «Deudas fuera del cierre» en la aprobación autoral de U2-R1 | UX menor | No fijadas | F8 → MAINT-F8 → Sin fase |
| OBS-CU6-M07-GV1-SLIDER-PICK | LIM | [RM] fila 8; [CU10M]; CU5/CU6 cierre | Con captura activa, el clic sobre un deslizador de Gráficos 1 no introduce su nombre en M07 | Abierta, no bloqueante por decisión autoral | UX | No fijadas | → Interfaz futura |
| OBS-CU4-ANGLE-PREFERENCES-REFRESH | DFN | [CU10M]; CU4 cierre | El selector de modo angular puede quedar desfasado tras abrir otro modo | Abierta, no bloqueante, prioritaria cuando se autorice la siguiente actuación | UX | No fijadas | → Desktop, fase por determinar |
| OBS-CU2-OFF-EDT-TOOLBAR-RACE / OBS-DESKTOP-OFF-EDT-TOOLBAR-MAXSIZE-RACE | DFN | [CU10M]; CU2 §2; CU3-B2 §2 | Carrera Swing al leer tamaños fuera del EDT | `P`; sin cierre expreso | Rechazos intermitentes | No fijadas | → Mantenimiento Desktop |
| CU-UI-L (agrupado) | LIM | [CU10M] §5; [CU10M] | F3 (instantánea Undo sin macros en `InterCilConoOblique.cedg`); CU8 v1 con lectores anteriores e inserción; CU9 destinos internos y capturas; P4/B2/ARC-01; OBS-CU1-UNDO-ASYNC-STORE-WINDOW; H08 (renombrado con subíndices, D); ayuda `Point.Syntax`/`Intersect.Syntax` (P) | Conservadas por CU10 | Menores | No fijadas | → — |
| P-4 OBS-R6P-SAVE-WARNING | DFN | [R6G] §4 (D); [R7REC] §5.2; [R6REG] | Discrepancia especificación/implementación: `locus-v2-public-surface.md` §609-612 frente a `confirmSave` no cableado | `OPEN — SPECIFICATION / IMPLEMENTATION DISCREPANCY` (autor); requisito no dispensado | Aviso de guardado ausente | No fijadas | Resolución acotada autorizada (enmienda o cableado) → Sin fase |
| P-16 OBS-R6PLUS-E2-USER-LIBRARY-LOCALE-DEPENDENT-NATIVE-COLLISION | DFN | [R6G] §4; [R7REC] §5.2; [R6REG] | Colisión de nombres de biblioteca de usuario dependiente del idioma | `OPEN — RETAINED WITH OWNER` (autor) | Comandos ocultados | No fijadas | K15 → Política futura |
| B-1 residue OBS-R6PLUS-NONNATIVE-DOCUMENT-REPLACEMENT-SESSION-RESET | DFN | [R6G] §4; [R6REG] | SC-03…05, SC-16, SC-23, SC-26: residuo no contratado del reinicio de sesión al reemplazar documento no nativo | `OPEN — RETAINED WITH OWNER — NON-BLOCKING` (autor) | — | No fijadas | Contrato de ciclo de vida de sesión → Futuro |
| TD-R3-CONSTRUCTION-PROTOCOL-MINIMAL-REORDER | DFN | [R7] DEC-R7-D1; R3 §4 | Reordenación mínima del Protocolo, preservando dependencias, identidad, DAG, persistencia, Undo/Redo | `OPEN — CORRECTION DEFERRED — AUTHOR DECIDED`; sin fase | — | No fijadas | → Corrección autorizada aparte |
| TD-DOT-XML-HISTORICAL-LOCALIZED-HEAD | DFN | [R7] DEC-R7-D3; mantenimiento Dot/XML | Documentos guardados antes de la corrección conservan cabeza `Dot` localizada | `OPEN — RETAINED WITH OWNER — FUTURE MIGRATION DECISION` (autor) | Compatibilidad | No fijadas | Migración con diseño propio → — |
| R6P-GATE-OWNERS (agrupado) | MEJ | [R6G] §5; [R7] DEC-R7-D5; [R6REG] | G11: B-2 (OBS-R6PLUS-TOOL-REPLACE-DOCUMENT-COMMIT), P-2, P-5, P-6, P-8; G12: D-10; G15: P-3 (ENH-B-MANUAL-EXPORT-AREA-DRAG), D-8 = TD-PDF-1, O-4, O-10 (OBS-F4P-FREEHEP-XREF-SIZE), O-22, O-25, L-7 | `DEFERRED — RETAINED WITH OWNER` (autor); implementación no autorizada | PDF: tamaño físico de texto (TD-PDF-1) | No fijadas | G11/G12/G15 `PENDING — REVISED FUTURE SCOPE` → G11/G12/G15 |
| DEFER-F3-* (D-1…D-7) + O-6, O-8 | MEJ | [R6G] §5; [RM] F3; [R6REG] | Siete deudas de inserción y estilos; OBS-F3-PROTECTED-LABELS, OBS-F3R2-PARTIAL-RESTYLE | Abiertas, no autorizadas | — | No fijadas | → Actividad futura de inserción y estilos |
| R6P-AUTHOR-ROWS (agrupado) | MEJ | [R7REC] §5.2, §8.5; [R6REG] | P-7 (modos GeoCeDG en Gráficos 2, AL), P-10 (discrepancia documental ADR 0035), D-9 (opción B de POST-E2-P1), O-3, O-5, O-7, O-9, O-12…O-18 | Retenidas con el autor; no bloqueantes | Menores | No fijadas | → Autor |
| R7-RETAINED-OWNER (agrupado) | MEJ | [R7REC] §8.3; [R7REC] | OBS-R6-PLACEHOLDER-REGEX-REPLACEMENT, OBS-R5B-CAS-TABLE-VERBATIM-HEADS, OBS-R5B-HARDCODED-SYNTAX-HEADS, OBS-R5B-PROVER-DETAILS-CAPTIONS, OBS-R5B-INPUT-BAR-INSERTED-TEXT, OBS-R4C-PROFILE-TOOLBAR-MENU-ONLY-MODE-KEEPS-SELECTION, OBS-R5B-R1-NATIVE-AWT-CRASH-UNATTRIBUTED (vigilancia) | `OPEN — RETAINED WITH OWNER` (autor, DEC-R7-D3) | Menores | No fijadas | → Pulido futuro |
| R7-ACCEPTED-AL (agrupado) | LIM | [R7REC] §8.3; [R6G] §5; [R7REC]; [R6REG] | Lista de `ACCEPTED LIMITATION` de DEC-R7-D3 (OBS-R6-*, HZ-R5B-*, OBS-R5B-R1/R2-*, `CSolve`/`CSolutions`, OBS-C1-*, OBS-U1-*, OBS-X1-*, OBS-R4-*) y L-1…L-31 del registro R6-plus | Aceptadas (autor) | — | — | → — |

## 5. Infraestructura de verificación

| Id | Nat. | Origen y evidencia | Alcance | Estado (fuente decisoria) | Impacto / riesgo | Reapertura | Dependencias → ubicación propuesta |
|---|---|---|---|---|---|---|---|
| D-CU2 | DVA | [CIE] §9.1; [122E] §5; [W2] §H.2; mismo SHA del mensaje (`b69b3ffe…`) en `a59f1faf`, `cea0b1ec` | `PreG9BCu2AuthorModelConsumerTest.theCertificateIsTheSingleClosureAuthority` falla desde `9ccefdcf` (raíz del seam `e_2`); `final.desktop` no refrescable | Aplazada, separada (clasificación [CIE]). FINAL no requerido para 1.2.3 (autor, D-P0-4, [APR]); esa decisión no resuelve D-CU2. **2026-12-02:** reproducción, caracterización y diagnóstico autorizados en el bloque B del ciclo 1.2.4; corrección no autorizada si toca producto, oráculo, tolerancias o modelo (§14) | Bloquea sólo un `FINAL` | No fijadas | Regla prospectiva de preparación de `FINAL` ([CU10]: `INFRA_UNIT`+`STATIC`+`WORKSTATION`+`FINAL -PlanOnly`) → ciclo 1.2.4, bloque B |
| FINAL-INVENTORY-STALE (prop.) | DVA | [120M] §F; [U2R1] §8.4; [W2] §H.5; [W2] §H; [A2R] §7.4 | Selecciones `final.*` sin regenerar (tres clases del mantenimiento 1.2.0, U2/U2-R1); selecciones históricas desfasadas por filtros de método | Regeneración exige evidencia ejecutada de `final.shared`/`final.desktop`. **2026-12-02:** auditoría y procedimiento de regeneración autorizados en el bloque B del ciclo 1.2.4; no se excluyen pruebas ni se introducen conteos a mano (§14) | Un `FINAL` futuro fallaría | No fijadas | D-CU2 → ciclo 1.2.4, bloque B, antes de un `FINAL` |
| CU10-FINAL-INFRA (prop.) | DVA | [CU10]; [CU10M] §5; `pre_g9b_cu10_integrated_candidate.md` | Dos hojas de infraestructura rechazaron el `FINAL` de CU10 (39/41, sin recibo); correcciones aplicadas en fuente sin reverificación | `L` en el cierre autoral CU10 (dispensa expresa) | Sin reverificar | No fijadas | → `MV` |
| UPSTREAM-BOUNDARY (prop.) | DVA | [U2R] §7.5; `pre_g9b_maint_a_dxf1_candidate_report.md`; [U2R] §7.5 | `Assert-GeoCeDGUpstreamBoundary` falla en la base: ≈100+ ficheros GeoCeDG sin registrar en `docs/upstream/modified-files.yml` | **2026-12-02:** regularización focal autorizada en el bloque C del ciclo 1.2.4 (BUNDLE-GEN-3 y BUNDLE-GEN-4), sin refactorizar código (§14). Bloque C, sesión 1: 106 rutas regularizadas (105 añadidas bajo `org/geocedg` más `LayerManager.java`; los registros anteriores decían ≈100+) en `8a5874b4` y `0864e320`. Candidato 1.2.4-C2 (D-C6): aceptación STATIC `static.upstream-boundary` (también en INTEGRATION y FINAL) sobre el mecanismo canónico `tools/agent/upstream-boundary.ps1`, esquema regularizado (rutas Gradle de raíz y eliminaciones explícitas, validado de forma efectiva) y pruebas INFRA_UNIT `infra.upstream-boundary`; pendiente de aprobación del autor | Trazabilidad upstream (AGENTS §3.1) | No fijadas | → ciclo 1.2.4, bloque C |
| BUNDLE-GEN (prop.) | DVA | [publicación de 1.2.3](../validation/geocedg_1_2_3_publication_record.md) §5; `artifacts/agent/geocedg-1.2.3-publication-audit/10-bundle-*.console.txt` | Los bundles `knowledge` y `source` no se pueden generar sobre el `main` publicado `2b1df18d`: `knowledge` rechaza un fichero no UTF-8 (`geocedg/validation/pre-g9b-maint-a2/bs22-older-reader/older-reader-1.2.2.out.txt`, salida de consola en windows-1252, no en una página OEM como decían los registros anteriores); `source` rechaza los fixtures `.dxf` sin política de texto explícita, después los tres `.tokens` post-R1 y sólo entonces `LayerManager.java` sin registrar en `modified-files.yml` | Bloqueo registrado (2026-12-02); generador sin cambios; se conservan los bundles anteriores (`dc49185a` y anteriores). Desglosado en BUNDLE-GEN-1…4 (cierre operativo de 1.2.3, auditoría no versionada `artifacts/agent/geocedg-1.2.3-publication-audit/13-final-closure.txt`); actuación focal autorizada en el bloque C del ciclo 1.2.4 (§14). Candidato 1.2.4-C2 (D-C1, D-C4, D-C8): modelo de representación versión 2 de `knowledge-bundles.md` §10 (contenido incorporado, referenciado, sólo hash y cuenta de lo que queda fuera del alcance), presupuestos sobre el contenido incorporado y lectura de `UPSTREAM.md` desde el blob del commit; pendiente de aprobación del autor y de los bundles candidatos sobre el candidato integrado | Los bundles vigentes van unos 960 commits por detrás de `main` | Al autorizar la actuación focal | UPSTREAM-BOUNDARY → ciclo 1.2.4, bloque C: BUNDLE-GEN-1…4; después, bundles candidatos de validación; los definitivos, sobre el baseline publicado de 1.2.4 |
| BUNDLE-GEN-1 | DVA | ídem; `13-final-closure.txt` | Tratar la salida de consola en windows-1252 (ANSI; los registros anteriores decían OEM) `geocedg/validation/pre-g9b-maint-a2/bs22-older-reader/older-reader-1.2.2.out.txt` (y cualquier otra de su clase) sin alterar la evidencia ni relajar la validación UTF-8 de `knowledge`. Es exactamente el único fichero no UTF-8 que selecciona un perfil (los registros decían «al menos» uno) | Obligación diferenciada (cierre de 1.2.3); bloque C del ciclo 1.2.4. Decidida el 2026-12-02 (D-C1, opción b). Candidato 1.2.4-C2: declaración explícita sólo por hash en el catálogo de perfiles, con codificación declarada verificada, procedencia `ddd702ea` y sin copia ni transcodificación; pendiente de aprobación del autor | Bloquea el bundle `knowledge` | — | → ciclo 1.2.4, bloque C |
| BUNDLE-GEN-2 | DVA | ídem; `13-final-closure.txt` | Política explícita de texto para los fixtures `source/shared/common-jre/src/test/resources/org/geocedg/common/importer/dxf/*.dxf`, sin normalizar ni alterar sus bytes | Corregida en el bloque C del ciclo 1.2.4, sesión 1 (`95a665b4`), con la política de texto de `.dxf` y `.tokens` | Bloquea el bundle `source` | — | → ciclo 1.2.4, bloque C |
| BUNDLE-GEN-3 | DVA | ídem; `13-final-closure.txt` | Registrar en `docs/upstream/modified-files.yml` la modificación upstream de `source/shared/common/src/main/java/org/geogebra/common/euclidian/LayerManager.java`, con su procedencia y finalidad demostradas; sin tocar el fichero | Corregida en el bloque C del ciclo 1.2.4, sesión 1 (`8a5874b4`): origen y autorización demostrados; sólo registro | Bloquea el bundle `source` (tras BUNDLE-GEN-2); trazabilidad AGENTS §7 | — | UPSTREAM-BOUNDARY → ciclo 1.2.4, bloque C |
| BUNDLE-GEN-4 | DVA | ídem; `13-final-closure.txt` | Reconciliar los 105 ficheros añadidos bajo `org/geocedg` en `T` sin registrar, y otras omisiones, según los criterios reales de `modified-files.yml` | Corregida en el bloque C del ciclo 1.2.4, sesión 1 (`0864e320`) | Trazabilidad upstream; posible bloqueo de perfiles de `source` | — | UPSTREAM-BOUNDARY → ciclo 1.2.4, bloque C |
| VERIFIER-STANDING-DIAG (O-26) | DVA | [R7REC] §5.2; [RC] §2; [RC] §2 | Diagnósticos permanentes `diagnostic.governance` `DIAGNOSTIC_FINDING` y `historical-consistency` `DIAGNOSTIC_UNAVAILABLE` | `OPEN — standing` (autor); neutros para el veredicto | Ruido permanente | No fijadas | → `MV` |
| OBS-R7-UNREGISTERED-HISTORICAL-SUITES | DVA | [R7] DEC-R7-D6; [R7REC] §4 | Suites `.Tests.ps1` históricas no registradas (p. ej. `verification-runtime.Tests.ps1`) | `OPEN — RETAINED WITH OWNER` (autor) | Cobertura no registrada | No fijadas | → `MV` |
| BASELINE-G9U1-BRANDING-EVIDENCE-PIN | DVA | [R7REC] §3; R1-R1; R1-R1 | Pin de verificador histórico G9U1 | Retenida con el autor; re-pin requiere autorización | — | No fijadas | → `MV` |
| O-24 (escaneo G9X1) | DVA | [R7REC] §5.2; [R6REG] | El escaneo histórico de autoridad G9X1 falla de forma independiente | `OPEN — NON-BLOCKING` (autor) | — | No fijadas | P-12 → `MV` |
| TEST-HYGIENE (agrupado) | DVA | [R7REC] §5.2 (O-19, O-20, O-21, O-23); [CU10M] (OBS-CU1-UNDO-TEMP-FILES); [OPS] §8.2; [R6REG]; [OPS] | Preferencias instaladas en pruebas, logger headless heredado, retención de documentos animados, estado global `AutoColor` (digests), escenarios con `Runtime.halt` y ~18 000 `GeoGebraUndoInfo*.ggb` en `%TEMP%` | Abiertas (autor); el borrado de temporales requiere aprobación (R5) | Falsos resultados | No fijadas | D-N6 → `MV`; R5 |
| INTERMITTENT-SUITE-OBS (O-1, O-2, O-27) | DVA | [R6G] §4; [R7REC] §5.1; [R6REG] | Diálogos modales en suite completa; Undo intermitente de arrastre semántico G9U1; carrera off-EDT `exportImageRows` | Vigilancia; atribución causal abierta | Fallos intermitentes | «Sólo si se repite» | → `MV` |
| OBS-R5A-GUIDE-STRUCTURE-CHECKS-OUTSIDE-FINAL | DVA | [R7REC] §3; R5-A | Comprobaciones de estructura de guía fuera de `FINAL` | Retenida con el autor | — | No fijadas | → `MV` |
| 12X-NOT-ESTABLISHED (prop.) | DVA | [12x] §3; [12x] §3 | Sin verificación establecida sobre el commit de 1.2.0; smoke selectivo 1.2.0 sin detalle; causas de ocho fallos Shared `NOT_ESTABLISHED` | Límite abierto de 1.2.x | Histórico | No fijadas | → Ninguna |
| CU10-SMOKE (prop.) | DVA | [CU10]; [CU10M]; [CU10] | Smoke autoral de CU10 pendiente de comunicación; Ctrl+clic de memoria de referencia sólo con evidencia automatizada | `P` | — | — | → — |
| TAG-POLICY (prop.) | MEJ | [APR] anexo C pt 1, §6 n.º 4; [APR] | Formalizar «etiqueta = commit fuente construido» en `windows-packaging.md` | política adoptada por el autor; formalizada en `docs/releases/README.md` en R4; formalización normativa pendiente ([R4] §3.3); **2026-12-02:** incorporación a la especificación de empaquetado autorizada en el bloque C del ciclo 1.2.4 (§14) | — | — | Cambio de especificación (entrada de empaquetado, `EXECUTABLE`; no documental para descendientes de `T`) → ciclo 1.2.4, bloque C |

## 6. Licencias y distribución

| Id | Nat. | Origen y evidencia | Alcance | Estado (fuente decisoria) | Impacto / riesgo | Reapertura | Dependencias → ubicación propuesta |
|---|---|---|---|---|---|---|---|
| PROFILE-COMMERCIAL | DIS | [WPK] «Release gate»; [COM]; `packaging/windows/package.yml`; [COM]; D1 | `PENDING EXTERNAL TERMS / NOT AUTHORIZED`, fail-closed. Bloqueos: acuerdo con GeoGebra (Materials) y aclaración de OpenGeoProver; COMMERCIAL-B (sustituir Materials NC) futura | No autorizado (autor, D1/R7 §5); expediente comercial aplazado (D-P0-5, instrucción R1→R3) | Sin distribución comercial | Términos externos + nueva decisión | Plantillas de contacto no enviadas → Fuera de 1.2.3 |
| PROFILE-NC-SCOPE | DIS | [NC]; [NC]; D1 | Uso no comercial (docencia, estudio, investigación); binario compuesto, no describirlo como sólo EUPL/Open Source; avisos y acceso a fuentes (Giac, OpenGeoProver, Temurin…) | `APPROVED` 2026-09-16 (autor) | Re-auditar si cambia la composición | Cambio de composición | `licensing-impact-delta.ps1` → Vigente |
| PROFILE-INTERNAL | DIS | [WPK]; `package.yml`; [WPK] | Perfil por defecto `INTERNAL EVALUATION — NOT FOR REDISTRIBUTION` | Vigente | Circulación restringida | — | → Vigente |
| TRADEMARK | DIS | [NC]; `docs/licensing/trademark-policy.md`; [NC] | Marca denominativa OEPM `M4403138` pendiente de registro; sin solicitud figurativa; logo e iconos sólo como obras de copyright | Política aprobada (2026-09-15); registro pendiente | — | — | → — |
| ICONS-5-TEXT (D-P0-2 b) | DIS (fuente: «PB menor») | [P0] §6, §10; [AMAN] l. 118, 130, 142, 154, 166; [R1] §3 (revisión de procedencia) | Texto `redistribution_status` de cinco iconos (U2-R1 ×3, R6-plus-E2 ×2) dice «technical candidate pending author review» | **Aprobada por el autor la redistribución en NC como obra propia CC-BY-4.0; el texto se actualizará después de 1.2.3 sin reconstruir; distinguir licencia del activo y términos del paquete** ([APR] anexo C pt 2 b) | El paquete 1.2.3 conserva el texto antiguo en `legal/assets-manifest.yml` | — | Editar el manifiesto exige re-fijar en el mismo commit su sha256 en `verification-static-contracts.json` y la identidad `static_contracts` del registro, más `INFRA_UNIT` ([P0] §6.1) → ciclo 1.2.4, bloque C (autorizado el 2026-12-02, §14) |
| BRAND-STATUS-TEXT (prop.) | DIS | [AMAN] l. 326, 387; [AMAN] | `geocedg.brand.topbar` y `geocedg.brand.startup` declaran «current-package-remains-internal-evaluation» pese a releases NC públicas desde 1.2.0 | Fuera del alcance de D-P0-2 (b). 2026-12-02: caracterización y propuesta en el bloque C del ciclo 1.2.4, sin nuevas decisiones de licencia, marca o redistribución (§14). Decidida el 2026-12-02 (D-C2). Candidato 1.2.4-C2: cláusula retirada de los dos activos, sin cambios de licencia ni de marca, con sus pines actualizados en el mismo cambio; pendiente de aprobación del autor | Texto obsoleto en el bundle legal | — | Misma dependencia de pines que ICONS-5-TEXT → decisión del autor a la puerta C |
| BUILD-MANIFEST-MSG (prop.) | DIS | [RC] §3; [P0] §7; [RC] §3 | `build-manifest.json` conserva «FINAL AUTHOR/LEGAL REVIEW REQUIRED»; `package.yml` mantiene en el nivel superior `public_redistribution: blocked-pending-license-and-asset-approval` (perfil por defecto) | Registrado como hecho; no tocar `tools/release/` sin autorización | Mensaje heredado confuso | — | → Sin ubicación |
| WINDOWS-ONLY (prop.) | DIS | [GUIA] §15; [WPK]; [GUIA] | Sólo Windows x64 validado y empaquetado | Vigente | — | — | → — |
| CURATED-GGT (prop.) | DIS | `docs/licensing/component-matrix.md`; registro de derechos v1 | Biblioteca GGT curada: sólo INTERNAL/NC, excluida de COMMERCIAL; el resto de `Templatev7.ggb` no está cubierto | Vigente (autor) | — | — | → — |
| AUTHOR-DXF-FILES (prop.) | DIS | [P0] §8; [P0] §8 | Los DXF del autor usados en smokes no están en el repositorio; su uso requiere su decisión | Vigente | Material editorial | — | → Libro (R6) |

## 7. Investigación científica y riesgos de la puerta G9

| Id | Nat. | Origen y evidencia | Alcance | Estado (fuente decisoria) | Impacto / riesgo | Reapertura | Dependencias → ubicación propuesta |
|---|---|---|---|---|---|---|---|
| G9B | MEJ | [RM] «G9B»; [AE] §6; [DOS] §8; [RM] | Proyecciones canónicas de primitivas | `DESIGNED — NOT AUTHORIZED` (autor, [APR] anexo C pt 5). Expediente E.5 aplazado (D-P0-5); «contrato de primitivas» sin fichero enlazado (D-123-6 abierta) | — | — | G9A3 cerrada; «contrato de primitivas» (D-123-6). El trabajo CU7 y la prioridad del libro son calendario, no dependencias ([R4] §6) → Futuro |
| G9C / G9U2 / G10–G16 | MEJ | [RM]; [RM] | Objetos compuestos; workspace `CeDG Dihedral Procedures`; DSL/estudios; capas, escalas, hojas, rendimiento | G9C/G10* no autorizadas; G9U2 `BLOCKED ON GLOBAL G9 APPROVAL`; G11/G12/G15 `PENDING — REVISED FUTURE SCOPE` | — | — | Puerta global G9 → Futuro |
| G9-GLOBAL-GATE (prop.) | DVA | [RM] «Puerta global G9 y G9U2»; [RM] | Round-trip proyección–objeto–proyección, serialización/migración, casos canónicos/dinámicos/degenerados, tracks B/C/U, G9O1, aceptación y aprobación autoral | Pendiente | Bloquea G9U2 | — | G9B, G9C → G9 |
| OBS-R7-G9R4-LIVING-DOC-DRIFT | DVA | [R7REC] §4; [R7] DEC-R7-D6; [RM] l. ~117, 192, 2675, 2878, 3237, 3769 | Documentos vivos (`geocedg/specs/README.md`, `cedg-workspaces.md`, `docs/developer/locus_v2_api.md`, guía de desarrollo, script G9S1-R1) y párrafos del roadmap siguen diciendo que G9-R4 está abierto | Tarea documental acotada separada (autor, DEC-R7-D6); sin ejecutar | Confusión de estado en la puerta G9 | — | P-18, DEC-R7-G9 → Tarea documental |
| P-18 + DEC-R7-G4/G5/G9 | MEJ | [R7] §4; [R7REC] §8.5; [R7] | Enmiendas C y E3 sin disponer en especificaciones aprobadas; independencia de escalas de dibujo/impresión/viewport; semántica persistente de hojas (G15, ADR); texto A7 de `cedg-workspaces.md` | Decisiones normativas futuras (autor) | — | — | G12, G15 → Autor |
| DEBT-CU3-EXACT-TANGENCY-GENERALIZATION | MEJ | [CU10M] §5; CU3-B2 §4 | Procedencia constructiva y decisión exacta para nuevas familias (K1/K2, clase 3 libre, cónicas no circulares) | `D` no bloqueante | — | — | Trabajo editorial del libro → Planificación científica posterior a CU10 |
| E1 (SCIENTIFIC_METHODS_EDITORIAL_HANDOFF) | MEJ | [CU10]; [RM] track CU; `SCIENTIFIC_METHODS_EDITORIAL_HANDOFF.md` | Transferir los métodos científicos a apéndices del libro | Recibido por el autor; fase editorial no autorizada | — | — | Repositorio `geocedg_book` → Libro |
| BOOK-HANDOFF-1.2.3 (R6) | MEJ | [P0] §8; [OPS] §9; [APR] §6 n.º 10; `geocedg_1_2_3_book_transition_sheet.md` | Ficha de transición con la identidad publicada de `v1.2.3` | Decisión editorial del autor tras publicar | — | — | Publicación R4 → Libro |

## 8. Resueltas o históricas

Resueltas con su evidencia; no se reabren por consolidación documental.

| Id | Resolución y fuente | Evidencia | Estado de publicación |
|---|---|---|---|
| D-INFRA | Pin del manifiesto (y `package.yml`) re-fijado con la identidad `static_contracts`, bajo D-P0-2 (a) ([R1] §3–§4); el autor «acepta la resolución técnica» ([APR] anexo C 2 a) | `INFRA_UNIT` `verification-944d1391aa2649908cbfb95f67943da8` `ACCEPTED` 22/0/0/0 ([RC] §2) | Sólo en `T` `503994b6`; **`main` `b834585f` conserva el pin obsoleto hasta publicar** |
| D-PKG-VERIFY | Satisfecha para el paquete 1.2.3: nueve comprobaciones de R2.3 cumplidas ([RC] §4); aceptada por el autor ([APR] anexo C 3 a) | `artifacts/agent/geocedg-1.2.3-release-evidence/` | Residual → D-BT74-REG |
| BT-74 | Aceptado provisionalmente con la condición de [MAT] §5 ([CIE] anexo B pt 3) | [MAT] §5 | Residual → D-BT74-REG (ver contradicción 6) |
| D-CHK | Corregido en `ed35b4e8` (avisos, heap de `checkstyleTest`); `STATIC`/`PHASE`/`INTEGRATION` aceptadas, `checkstyle.desktop-test` `DIAGNOSTIC_CLEAR` ([DCHK]) | [DCHK]; [P0] §1 | Publicado en `b834585f` |
| DB-25 | Superado por N1: DB-25a (A2-I) adoptada el 2026-11-29 ([N1D]); S0-R3 y adopción N2 `771c45aa` | [N1D]; [P0] §4 | Publicado (`b834585f`) |
| BT-25 | Opción A (autor, [CIE] anexo B pt 1); contrato rev. 15 §9; matriz rev. 14 | `GeoCeDGDxfBatchI1Test.aFileWithoutAdmittedReferencesStartsNoBatch` | Publicado |
| D-UX-1…5, D-UX-1b, D-UX-4b | AD-7, AD-8, AD-9; aprobadas en AD-10 ([AD]) | [JCR] §4–§5 | Publicado en `a59f1faf` |
| D-INT-1, C-1 (KD-1), M-1, C-2, A-4, D2 (INTEROP) | AD-4; AD-6 + AD-10; espacio restaurado; puntero añadido; D-UX-5; UX-R1 | [IR1] §10; [JCR] | Publicado en `a59f1faf` |
| Salto de dirección de cuerda (residual 1.2.2) y B5a L-6 | B5a y B5a-R1 ([B5aD]) | [W2] §4 | Publicado (`a9ee803bf`) |
| U2 de CU7 (simplificación de entradas de Punto) | MAINT-U2-R1 ([U2A]) | [AE] §5 | Publicado (`228580e96`); residuos en U2-RES |
| A-DXF0 diferidos (R-c, exportación de referencias, A-DXF1, exportaciones de imagen) | INTEROP RC/EXP/DXF1 (AD-10) y A-DXF0-R1 (Q-DXF-3) | [DXF0D]; [JCR] | Publicado; queda Gráficos 2 (REF-READONLY) |
| G9-R4-PERIODIC-QUARANTINE-NATIVE-ROUNDTRIP | `RESOLVED` por decisión autoral en el cierre de PRE-G9B-R1-R1 | [RM] fila 12; [R7REC] §2 | Publicado; deriva documental abierta (OBS-R7-G9R4-LIVING-DOC-DRIFT) |
| TD-P1-SEMANTIC-LENGTH-INTERSECTION; TD-P1-PACKAGING-SUMMARY; TD-VERIFY-RECEIPT-RECOVERY; TD-G9X1-HISTORICAL-PIN; TD-R0-G9U1-Q02-BINDING; TD-R0-SPLINEV2-TOOLTIP-INVALID-SYNTAX; TD-R0-REDEFINE-AMBIGUOUS-VOCABULARY; TD-R0-GGBSCRIPT-STRATEGY-RESTORE; BASELINE-GUIDE-RESOURCE-LF-MATERIALIZATION; GUIDE-A1-SECTION-9.3-STALE | R2; R1; R1; R1; R1-R1; R4; R3 (DEC-R7-D2); R6; `eab5a7937`; R2-E0/E1 | [R7REC] §2, §4; [R7] DEC-R7-D2 | Publicados (track R cerrado) |
| TD-LOCUS-EVALUATOR-* y TD-LOCUS-CERTIFIED-CONSTRUCTION-EXPRESSION-POINT; TD-CLIPBOARD-* | R3-X1 («R3-X2 NOT NEEDED»); R3-C1/R3-C1-U1 | [RM] track R | Publicados |
| DEBT-VERIFIER-PWSH-769-TESTJSON | `48f0d2ce`; `INFRA_UNIT` 22/22 en PowerShell 7.6.9 y 7.6.6; no se reproduce (2026-11-20) | [CU10M]; `operational_simplification_candidate_report.md` | Publicado (ver contradicción 7) |
| OBS-ORPHANED-HISTORICAL-VERIFICATION-SUITES | `RESOLVED — AUTHOR APPROVED` (2026-09-29) | `maintenance_retire_orphaned_historical_verification_suites_closeout_record.md` | Publicado |
| DEBT-R6PLUS-FILE-INSERT-SURFACE; TD-PDF-2; TD-PDF-3; OBS-R6PLUS-PACKAGED-CLASSIC-DIAGNOSTIC-LAUNCHER; OBS-R6PLUS-E1L-STALE-NO-PACKAGING-ASSERTION; DEBT-CU3B1-LEDGER-V6-HIGHWATER-IDEMPOTENCE | F3 (C20-1); F4-D; E1-X1; E1-P-X1; CU3-B2 K6 | [RM]; [CU10M] | Publicados |
| D-123-0…D-123-7 | D-123-0 ejecutada; 1→D-P0-1; 2→D-P0-3; 3→D-P0-4; 4→D-P0-6; 5→D-P0-8; 6 queda con E.5 (abierta, ver G9B); 7 superada | [P0] §4 | — |
| D-P0-1…D-P0-9 | D-P0-1 (autor, [P0] anexo B); D-P0-2 a/b/c, D-P0-3 (fecha 2026-12-01), D-P0-4 (sin `FINAL`), D-P0-9 a/b ([APR] anexos B y C); D-P0-5…8 (instrucción R1→R3, [R1] §2–§3), salvo la **fase** de D-MEM-PHYS ([APR] §6 n.º 5) | [APR] §5 | Inscritas en R4 ([APR] §5) |
| D-STASH | Clase `H`: tres entradas `o1b-docs-during-static-*`; conservar; borrar sólo con autorización por elemento tras comparar | [CIE] §9.2; [OPS] §8.2 | Acción R5 pendiente ([APR] §6 n.º 8) |

## 9. Estado de las trece discrepancias entre fuentes detectadas en R4

Estado a 2026-12-02, después de las decisiones del autor. «Documentada» significa que la fuente antigua no se
reescribe y que este registro o el roadmap fijan la autoridad vigente.

| # | Discrepancia | Estado |
|---|---|---|
| 1 | D-P0-9 (b): reapertura de D-PARTIAL, D-FOCAL, D-N6 y D-TOKEN constaba como propuesta | resuelta: aprobada e inscrita ([APR] §5) |
| 2 | D-P0-2 (b): cinco iconos «pending author review» | decisión inscrita ([APR] §5); queda la obligación de actualizar el texto del manifiesto después de 1.2.3 (§12) |
| 3 | OBS-123-1: clasificación reservada y ausente de las notas | resuelta: limitación aceptada, en las notas |
| 4 | D-P0-9 (a) y D-BT74-REG reservadas | resuelta: inscritas |
| 5 | fase del endurecimiento de DXF-BATCH: [CIE] §7.1, §9.2 y §11.3 dicen «consolidación de 1.2.3» | documentada: rige D-P0-1 ([P0] anexo B); [CIE] no se reescribe |
| 6 | BT-74 clasificada como histórica en [P0] §6 | documentada: su residual es D-BT74-REG |
| 7 | PowerShell 7.6.9 listada como deuda en [AE] §5 | documentada: cerrada (`48f0d2ce`) y no reproducida desde el 2026-11-20 |
| 8 | G9-R4 `RESOLVED` frente a «abierto» en la puerta global G9 y otros textos (OBS-R7-G9R4-LIVING-DOC-DRIFT) | abierta: corrección documental separada (DEC-R7-D6); el roadmap §0.5 indica el estado vigente |
| 9 | cabecera de [MAT] desfasada («revisión 12», «CANDIDATA») | abierta: deriva documental sin efecto en la evidencia |
| 10 | D-MEM-PHYS: la alternativa «antes del empaquetado de 1.2.3» venció sin decisión | resuelta: sin fase definitiva por decisión del autor ([PUB] §1) |
| 11 | D-PARTIAL: [CIE] §9.2 cita BT-52 y BT-67 enteros; [P0] §6.2, sólo sus partes negativas | documentada: este registro usa las partes negativas |
| 12 | K15 y DT-2 ausentes de las notas | resuelta: ambas en las notas ([PUB] §1) |
| 13 | dos activos de marca con «current-package-remains-internal-evaluation» ([AMAN] líneas 326 y 387) | decidida el 2026-12-02 (D-C2); cláusula retirada en el candidato 1.2.4-C2, pendiente de aprobación del autor |

Además, las cabeceras de estado de `bspline-2d.md`, `dxf-batch-import.md` y del cuerpo de `locus-v2-metrics.md`
§28.3.1 conservan textos anteriores a su aprobación (deriva documental; ver la
[ficha de transición](../validation/geocedg_1_2_3_book_transition_sheet.md) §6).
## 10. Identificadores ambiguos

Mismo identificador para cosas distintas; citar siempre con su fuente:

- **D-F8**: deuda de DXF-BATCH (`Kernel.redo` emite `REDO`), decisión D-F8 de MAINT-P0 (caracterización
  `MAINT-F8-S0`) y F8 de CU7 (`LOCAL_COMPONENT_FORWARD_ADDRESS_CREATION`).
- **DT-1**: exponentes de la exportación DXF ordinaria ([AN2]) y puertas de aceptación de CU0.
- **P-4 / P4**, **B2 / B-2 / MAINT-B2**, **F3**, **D1 / D2**, **O1/O2/O3**, **L-n**.
- **R1…R6**: etapas de la release 1.2.3 (numeración del autor, [R1] §2), fases PRE-G9B-R1…R7 y
  descendientes como B5a-R1, U2-R1 o A-DXF0-R1.

## 11. Decisiones del autor que condicionan este registro

Siguen pendientes: riesgos residuales O1-B; EST25-1E11 y SPV2-PAIR-ORDER; OBS-123-2; UPSTREAM-BOUNDARY
(en `T`, 105 ficheros nuevos bajo `org/geocedg` y un fichero upstream modificado, `LayerManager.java`, sin
registrar en `docs/upstream/modified-files.yml`; el generador de bundles rechaza una ruta upstream modificada sin
registrar cuando un perfil la selecciona); BRAND-STATUS-TEXT; O1B-OBS-EXPERTWORKER-ARGFILE; D-B-1b; formalización
normativa de la política de etiquetas; fase de D-CU2. Decididas el 2026-12-02: D-MEM-PHYS sin fase definitiva y
K15 y DT-2 en las notas ([PUB] §1). Decidido el 2026-12-02 (instrucción del ciclo 1.2.4, §14): fase de D-CU2 (diagnóstico, bloque B),
regularización de UPSTREAM-BOUNDARY y BUNDLE-GEN-1…4, texto de ICONS-5-TEXT y formalización normativa de la política de
etiquetas (bloque C); BRAND-STATUS-TEXT sigue sin decisión (sólo caracterización y propuesta).
Decididas el 2026-12-02 en la resolución autoral de la segunda sesión
([registro](../validation/geocedg_1_2_4_author_resolution_record.md)): las 18 decisiones D-A1…D-C8, entre ellas
BRAND-STATUS-TEXT (D-C2), la política de evidencias y bundles (D-C1, D-C4, D-C8), la frontera upstream (D-C6) y la
regla prospectiva de avisos de modificación (D-C3, en `docs/licensing/component-matrix.md`); la regularización
histórica de avisos queda como tarea separada no ejecutada.

## 12. Inscripción posterior a la publicación

GeoCeDG 1.2.3 se publicó el 2026-12-02 ([publicación](../validation/geocedg_1_2_3_publication_record.md)): D-INFRA está en `main` con `T`. Quedan: el texto de los cinco iconos (y, si el autor
lo decide, el de los activos de marca) se actualiza en un commit de mantenimiento con el re-fijado de su
pin en `verification-static-contracts.json`, la identidad `static_contracts` del registro e
`INFRA_UNIT`, sin reconstruir 1.2.3; la formalización normativa de la política de etiquetas sigue la
propuesta de [R4] §3.3.

## 13. Prioridad autoral: investigación de DT-2

Decisión del autor del 2026-12-02 ([PUB] §1): después de publicar 1.2.3, la siguiente actuación técnica que
desea considerar es una investigación específica de DT-2, para determinar si puede resolverse correctamente en
1.2.4. La abrió la instrucción específica del autor del 2026-12-02 (ciclo 1.2.4, bloque A, §14), que autoriza la investigación y
la propuesta de diseño, pero no la modificación del importador; no se da por hecho que DT-2 tenga una solución determinada.
Referencias de partida:

| Elemento | Referencia |
|---|---|
| Incremento donde se identificó | PRE-G9B-MAINT-A-N2-R1, piloto de conformidad con AutoCAD Core Console 2026 (`ACADVER` 25.1) y ezdxf 1.4.2, 2026-11-26 ([AN2], resultados de AutoCAD y anexo R2 §R2.2; entrada del roadmap del 2026-11-26) |
| Evidencia original | [AN2]: AutoCAD «deduce el cierre de los datos (devuelve `70 = 15` sin tratar la curva como periódica)»; tabla de deudas R2.2 (DT-2, prioridad propuesta 1, `MAINT-DXF-IMPORT-CLOSED-FLAG`) |
| Ficheros DXF | conservados en el archivo con orden de retención `artifacts/agent/global-worktree-cleanup-2026-11-29/units/GeoCeDG-wt-maint-a-n2/artifacts/agent/pre-g9b-maint-a-n2-r1-characterization/` (413 ficheros; `SHA256SUMS.txt` `bcc7e3ed…`, igual al del informe): fixtures y salidas de AutoCAD de `conformance/acad/out/`, entre ellas casos cerrados como `C1_circle9_flag13.acad-dxfout-2000.dxf` |
| Alcance propuesto entonces | [plan de implementación INTEROP](../architecture/pre_g9b_maint_interop_implementation_plan_candidate.md), tabla de prioridades: caracterizar qué datos acompañan a `70 = 15` y decidir, mediante una enmienda del contrato de importación, si se admite como no periódica con una regla explícita sobre los datos, nunca sobre la bandera sola |
| Contrato | `geocedg/specs/import/dxf-spline-reference.md`: código 70 (líneas 133 y 158, la bandera 2 decide la admisión; si está activa, `PERIODIC_UNSUPPORTED`). Relacionados: `reference-store.md`, `dxf-batch-import.md`, `dxf-reference-export.md` |
| ADR | 0043 (familia B-spline), 0044 (almacén de referencias), 0045 (exportación de referencias), 0046 (lote con un único Deshacer) |
| Pruebas | `source/shared/common-jre/src/test/java/org/geocedg/common/importer/dxf/PreG9BMaintADxf0ReaderTest.java` (una bandera periódica da `PERIODIC_UNSUPPORTED`) |
| Limitaciones conocidas | notas de 1.2.3 (expediente §2); DT-1 y RX-D19 (exponentes), DXF-CONFORMANCE (sólo AutoCAD 2026 y ezdxf) |

## 14. Ciclo de mantenimiento GeoCeDG 1.2.4 (P0, 2026-12-02)

Instrucción del autor del 2026-12-02 ([entrada del roadmap](geocedg_roadmap.md#2026-12-02--apertura-del-ciclo-de-mantenimiento-geocedg-124-p0)).
Las letras A, B y C son operativas del ciclo; las deudas conservan sus identificadores. El ciclo no autoriza fases de producto,
`FINAL`, la versión 1.2.4, paquetes definitivos, publicación, etiquetas ni cambios en `geocedg_book`.

| Bloque | Ids | Autorización (2026-12-02) | Requiere decisión del autor | Puerta |
|---|---|---|---|---|
| A | DT-2 | investigación, caracterización, reproducción, alternativas y diseño propuesto | cualquier cambio del importador DXF, de la semántica geométrica, identidad, persistencia o núcleo | A |
| B | D-CU2, FINAL-INVENTORY-STALE | reproducción, caracterización, diagnóstico, auditoría de inventarios y procedimiento de regeneración | correcciones que toquen producto, oráculo, tolerancias o modelo aprobado; ejecución de `FINAL` | B |
| C | BUNDLE-GEN-1…4, UPSTREAM-BOUNDARY, ICONS-5-TEXT, TAG-POLICY | correcciones focales inequívocas sin cambio funcional y bundles candidatos de validación | nueva política normativa de evidencias no UTF-8, si se necesita; BRAND-STATUS-TEXT; cualquier decisión de licencia o marca | C |

Fuera del ciclo, con su ubicación de §1–§7: G9B y dependientes, MAINT-A-R, MAINT-A-DXF1b, MAINT-A3, el endurecimiento de DXF-BATCH
(`ENDUR-DXFB`), D-MEM, D-MEM-PHYS, D-O9, K15, OBS-123-1, DT-1 (salvo dependencia inseparable con DT-2 y decisión del autor) y
PROFILE-COMMERCIAL.

## 15. Ciclo GeoCeDG 1.2.4, segunda sesión (2026-12-02/03)

Fuente: [registro del candidato](../validation/geocedg_1_2_4_release_candidate_record.md). Candidato técnico `T` =
`61aff08c80e82aa8fdd01a045de75ffc432d7385`; desde la corrección R1 (2026-12-03, §22 del registro), `T2` =
`b1cdd454b44da1214c3e0b370e15b5e5c859fa4e`. Estados técnicos; el 2026-12-03 el autor aprobó `T2` y su alcance
([registro de la aprobación autoral](../validation/geocedg_1_2_4_author_approval_record.md)): DT-2, D-CU2, inventarios,
bloque C, política de bundles, modelos versionados y regla de autosuficiencia quedan aprobados; las filas abiertas
siguen abiertas. Los bundles definitivos no están resueltos hasta generarlos y verificarlos sobre el baseline
publicado.

| Id | Nat. | Estado |
|---|---|---|
| DT-2 | DFN | implementada e integrada (opción R, enmienda A-DT2-1); casos auténticos y sintéticos, V-1…V-11 |
| D-CU2 | DFN | corregida con B-1; V-CON-1 en verde |
| `final.desktop` desfasado y cinco selecciones `PHASE` históricas (D-B2, D-B3) | DVA | regenerados con evidencia ejecutada en `T` |
| FINAL de 1.2.4 | DVA | primera campaña, sobre `T`, `REJECTED_VERIFICATION_CORE / INCOMPLETE` por cobertura (5 identidades de `Maintenance120ConeInteractionDesktopTest` omitidas sin el modelo del autor; 43/43 contratos satisfechos), conservada tal como resultó; segunda campaña, autorizada el 2026-12-03, sobre `T2`: `ACCEPTED / COMPLETE` con recibo (`verification-0b5c3418…`, 45/45 contratos) |
| Autosuficiencia de las verificaciones | DVA | regla autoral permanente de 2026-12-03 incorporada a `AGENTS.md` §14 y a `verification-levels.md`; comprobación preventiva `static.verification-input-locality` en `T2`. Fuera de `FINAL`, los verificadores históricos de fase conservan su registro de entradas locales como evidencia histórica |
| FIND-124-1 | DVA | deduplicación de la capacidad sólo evaluador fusiona intervalos que se tocan (anterior a B-1) |
| OBS-124-2 | DVA | sondeo CU: 8 consultas sin raíz antes y después de B-1, de otra causa |
| FIND-124-3 | DVA | `knowledge-bundle.tests.ps1` no es hoja del registro de verificación |
| FIND-124-5 | DIS | `freehep-vectorgraphics-provenance.md` y `THIRD_PARTY.md:53` no citan `AbstractCharTable.java` ni `CharstringEncoder.java` |
| FIND-124-8 | DVA | `GeoCeDGDxfBatchRoutesWindowTest`: residuo intermitente `awtListeners 4 → 5` |
| FIND-124-9 | DVA | pruebas dependientes de modelos del autor en `C:\Temp` (fallo sin salvaguarda u omisión que deja incompleto `FINAL`): resuelto técnicamente en `T2` (modelos versionados en `models/regression/`) |
| DIAG-124-10 | DVA | diagnóstico Revision3 sin el fichero de smoke del autor: resuelto técnicamente en `T2` (fichero versionado; diagnóstico `CLEAR`) |
| OBS-124-11 | DVA | orden no determinista de jlink en `SystemModules$all` y `SystemModules$default` entre construcciones con las mismas entradas; sin efecto funcional |
| RA-1 | DVA | comprobación autoral en la interfaz gráfica de AutoCAD: realizada por el autor, satisfactoria (2026-12-03); cerrada |
| Bundles definitivos de 1.2.4 | DVA | autorizados tras la publicación; pendientes de generación y verificación sobre el baseline publicado |
| Publicación de 1.2.4 | — | publicada el 2026-12-03 (`v1.2.4` → `T2`, `main` = `P` `afbfedb8`, release `latest`); [registro de publicación](../validation/geocedg_1_2_4_publication_record.md). Bloques A, B y C cerrados salvo los bundles definitivos |
| Retirada de worktrees y ramas de 1.2.4 | DIS | identificados en el registro de publicación §5; requiere autorización específica |
| D-C3 histórico | DIS | regularización de avisos en los ficheros upstream ya modificados: tarea separada, no ejecutada |