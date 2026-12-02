# GeoCeDG 1.2.4 — Resolución autoral de las decisiones de la primera sesión

| Campo | Valor |
|---|---|
| Fecha | 2026-12-02 |
| Naturaleza | Registro literal de la instrucción del autor «GeoCeDG 1.2.4 — Resolución de decisiones, implementación, integración y validación coordinada». Es la resolución autoral de D-A1…5, D-B1…5 y D-C1…8 y la autorización de la segunda sesión del ciclo. Este registro no la interpreta, no la amplía ni la resume |
| Decisiones resueltas | Planteadas en el [expediente coordinado de la primera sesión](geocedg_1_2_4_session1_coordinated_dossier.md) §1.5 y en la respuesta detallada del coordinador |
| Baseline comprobado | `main` = `origin/main` = remoto = `Q` `0829c196019c6380e2384273cbc6807ea10628ae` (árbol `f732c2217eef196099e5e65253e091018021e368`); `v1.2.3` (objeto `a5a5329e56cbd92c09de664bc0ce069fc76d397f`) → `T` `503994b68553940b33b800d0281214eedbbfe8e6` |
| Candidatos de partida | P0 `d1b87546558d18e175fe1f2ba7237d78e591195e`; A `720964ee3a7dd2ca870949a889fffcf7d5966f13`; B `3dd7cbf539d0469f58c3f432c56e0311dc6b7f17`; C `7ad052a4b78139acca154911ebb038e6e223a510`; expediente coordinado `872e7ffb988a19c2db105abb4212084951b2efdc` |
| Transcripción | `artifacts/agent/geocedg-1.2.4-s2/author-resolution-2026-12-02.md` del checkout principal (no versionada), SHA-256 `9b8891441aa78fac6092ae44cffa59b418940d52b507281213aefd94fb69f6ba`. El bloque siguiente es su contenido íntegro |
| Estado | Decisión del autor. Lo que la sesión produzca bajo esta autorización queda `selfApproved=false` hasta una decisión expresa del autor; un PASS técnico no equivale a aprobación |

## Texto literal

````text
GeoCeDG 1.2.4 — Resolución de decisiones, implementación, integración y validación coordinada
1. Misión y autorización autoral
He revisado los resultados de la primera sesión de GeoCeDG 1.2.4, los expedientes de los bloques A, B y C, y la respuesta detallada relativa a las 18 decisiones autorales.
APRUEBO los resultados de P0, la investigación de DT-2, el diagnóstico de D-CU2 y las actuaciones de mantenimiento ya realizadas en C, conforme a sus evidencias y a las precisiones de esta instrucción.
Autorizo continuar con los tres bloques acordados:

* A — Resolución focal de DT-2.
* B — Corrección de D-CU2 y recuperación de la capacidad de verificación integral.
* C — Recuperación de la generación de bundles, trazabilidad upstream y mantenimiento normativo y operativo.

AUTORIZO su implementación, validación e integración local, así como la continuación automática hacia la preparación de GeoCeDG 1.2.4 cuando se satisfagan las condiciones objetivas y normativas establecidas en este documento.
Deseo conceder al coordinador una autonomía técnica amplia, pero controlada.
No detener el trabajo por decisiones de implementación menores que puedan resolverse mediante los contratos vigentes, evidencia discriminante y criterios de mínima intervención.
Reservar la intervención autoral para cambios sustantivos de semántica, alcance, política científica, licencias, distribución o publicación.
No publicar todavía en GitHub.
2. Reconstrucción del estado
Verificar las identidades reales antes de iniciar las actuaciones.
Baseline publicado:

* `main`: Q `0829c196019c6380e2384273cbc6807ea10628ae`.
* Tree: `f732c2217eef196099e5e65253e091018021e368`.
* `v1.2.3`: etiqueta anotada sobre T `503994b68553940b33b800d0281214eedbbfe8e6`.

Candidatos locales comunicados:

* P0: `d1b87546`.
* Bloque A: `720964ee`.
* Bloque B: `3dd7cbf5`.
* Bloque C: `7ad052a4`.
* Expediente coordinado: `872e7ffb`.

Recuperar sus SHA completos, árboles, ramas, worktrees y evidencias.
Autoridades principales:

* `AGENTS.md`.
* Roadmap y registro de deudas.
* `geocedg/specs/operations/verification-levels.md`.
* Expediente coordinado `docs/validation/geocedg_1_2_4_session1_coordinated_dossier.md`.
* Expedientes de puerta A, B y C.
* Respuesta detallada a D-A1…5, D-B1…5 y D-C1…8.
* Contratos, ADR y evidencias originales citados en esos expedientes.

Registrar literalmente esta instrucción como resolución autoral.
No repetir las investigaciones ya completadas, salvo que una comprobación discriminante resulte necesaria para resolver una incertidumbre concreta.
Preservar GeoCeDG 1.2.3, sus paquetes, etiquetas y evidencias históricas.
3. Resolución del bloque A — DT-2
D-A1 — Enmienda del contrato DXF
APRUEBO la opción R y la enmienda propuesta de `dxf-spline-reference/v1`, con las precisiones siguientes.
Cuando esté activo el bit de periodicidad del código de grupo 70, se podrá admitir una entidad SPLINE exclusivamente cuando:

* El grado pertenezca al intervalo soportado.
* Los recuentos de nudos y puntos de control sean coherentes.
* La representación esté anclada en ambos extremos conforme a los predicados vigentes.
* Los puntos de control extremos coincidan exactamente, coordenada a coordenada.
* Se satisfagan todos los demás predicados de admisión aplicables.

No introducir tolerancias nuevas de cierre ni de anclaje.
Aplicar las convenciones existentes de igualdad numérica y tratamiento de valores binary64, preservando sus invariantes.
La admisión debe determinarse por los datos y no por la identidad del programa que generó el archivo.
El indicador de periodicidad no modifica la función geométrica representada cuando los restantes datos y las convenciones de evaluación permanecen iguales.
Mantener `PERIODIC_UNSUPPORTED` para representaciones con bit 2 activo que no satisfagan el nuevo predicado.
No admitir por esta enmienda representaciones periódicas no ancladas.
No introducir conversiones aproximadas de nudos o puntos de control.
No exigir regularidad C¹ como nueva condición de admisión. La regularidad en la costura no es necesaria para evaluar fielmente una curva cerrada anclada sobre su dominio soportado.
La enmienda modifica la admisión de una clase de referencias DXF, no la semántica matemática de las B-splines ni la definición de periodicidad.
D-A2 — Implementación
AUTORIZO implementar y validar DT-2 conforme a la opción R.
Mantener el cambio en el adaptador DXF, según el diseño aprobado.
Preservar:

* Puntos de control.
* Pesos.
* Vector de nudos.
* Dominio.
* Orientación.
* Evaluación.
* Identidad y procedencia.
* Persistencia.
* Contratos de conversión y aproximación existentes.

No introducir cambios en el kernel, `DxfSplineReference`, formato del almacén, causas o diagnósticos nuevos, salvo que aparezca una necesidad material no prevista que deberá elevarse al autor.
Distinguir fidelidad geométrica de identidad byte a byte del archivo DXF.
Acepto que:

* El código de grupo 70 original completo no constituye actualmente un campo del almacén.
* El bit 2 siga sin almacenarse.
* Los bits informativos se traten conforme al contrato vigente.
* La exportación produzca los indicadores definidos por el exportador actual, sin prometer la reproducción de todos los indicadores originales de AutoCAD.

Conservar la trazabilidad mediante la identidad del archivo fuente y los mecanismos existentes.
No ampliar esta actuación a NURBS nativas, A-DXF1b, DT-1 u otras funcionalidades.
D-A3 — Fixtures auténticos de AutoCAD
Apruebo incorporar los dos o tres fixtures auténticos más discriminantes, según la propuesta del expediente A.
Utilizar un directorio específico con una regla `.gitattributes` adecuada, incluida `-text` cuando corresponda, para preservar exactamente sus bytes CRLF originales.
Registrar:

* Procedencia.
* Versión de AutoCAD.
* Guion de generación o transformación.
* Identidad del archivo.
* SHA-256.
* Finalidad de la prueba.

Seleccionar los casos más pequeños que conserven la evidencia necesaria.
No modificar los archivos originales archivados.
No sustituir toda la evidencia auténtica por fixtures sintéticos. Combinar ambos tipos cuando aporten coberturas diferentes.
D-A4 — Comprobación autoral RA-1
Acepto realizar una comprobación complementaria mediante la interfaz gráfica de AutoCAD.
Preparar unas instrucciones breves y concretas para que pueda ejecutarla, incluyendo:

* Procedimiento de generación.
* Parámetros relevantes.
* Formato DXF.
* Operación de importación en GeoCeDG.
* Resultado esperado.
* Evidencia que conviene conservar.

RA-1 no debe bloquear la implementación ni las verificaciones automatizadas independientes.
Registrar su estado real hasta que proporcione mi resultado. No declararla realizada por inferencia ni sustituirla silenciosamente por G5.
Validación del bloque A
Ejecutar V-1…V-11 conforme al expediente aprobado.
Incluir expresamente:

* Casos auténticos C1, C2, X3 y G3/G5 según la cobertura prevista.
* Casos sintéticos positivos y negativos.
* Representaciones racionales y polinómicas.
* Bit 2 activo en curvas abiertas.
* Curvas casi cerradas.
* Representaciones periódicas no ancladas.
* Conservación exacta de los datos geométricos admitidos.
* Comparación de los `dataDigest` pertinentes.
* Persistencia y reapertura.
* Compatibilidad real de lectura con GeoCeDG 1.2.3, utilizando el códec o producto publicado pertinente.
* Conversión y aproximación mediante las rutas existentes.
* Exportación y reimportación.
* Un caso real de importación automática por lotes que reproduzca y después resuelva DT-2.

No limitar la validación del lote a una deducción por lectura del código.
Mantener todos los casos rechazados que queden fuera del predicado aprobado.
D-A5 — Documentación
Preparar las correcciones focales de las guías EN/ES y el borrador de las notas de 1.2.4.
La mejora debe describirse por la clase de representaciones admitidas, no exclusivamente por `70 = 15`, ya que también cubre casos polinómicos y otros indicadores compatibles.
No afirmar soporte general de splines periódicas.
No modificar retrospectivamente las notas ni el estado de la release 1.2.3.
4. Resolución del bloque B — D-CU2 y FINAL
D-B1 — Corrección del aislamiento de raíces
APRUEBO la opción B-1 del expediente B, con las salvaguardas siguientes.
Autorizo realizar la modificación focal de las capacidades de intersección afectadas, incluido el kernel compartido cuando sea necesario para mantener una semántica coherente.
El objetivo es corregir la pérdida de raíces válidas causada por una muestra computacionalmente inválida dentro del dominio certificado de una componente.
No revertir `daf795dcd` ni el robustecimiento posterior de R3.
No modificar la decisión aprobada C-12.
No cambiar tolerancias, modelos, referencias científicas ni oráculos existentes para conseguir un PASS.
B-1.1. Recuperación determinista de muestras
Implementar la recuperación acotada y determinista de muestras inválidas y el refinamiento de intervalos conforme al diseño B-1.
Todos los reintentos deberán:

* Respetar el dominio elevado de la componente.
* Mantener la pertenencia semántica a rama y componente.
* Respetar la canonicalización y las guardas de pertenencia al intervalo.
* Evitar la evaluación del extremo excluido como si perteneciera al extremo incluido.
* Mantener el presupuesto de trabajo existente, incluyendo los reintentos.
* Ser reproducibles para una misma entrada y política de evaluación.

No afirmar que una búsqueda por distancias crecientes encuentra necesariamente el parámetro válido más próximo, salvo demostración. La elección de muestras debe describirse conforme a su garantía real.
B-1.2. Distinción entre fallo de evaluación y discontinuidad
La recuperación debe aplicarse únicamente cuando exista fundamento semántico para tratar el caso como un fallo computacional recuperable dentro de una componente válida.
No atravesar discontinuidades, zonas de inexistencia, singularidades o límites de componentes sin la evidencia exigida por los contratos.
Un cambio de signo entre dos muestras válidas, separadas por una evaluación inválida, puede justificar una nueva tentativa de aislamiento, pero no constituye por sí solo una certificación de existencia de una raíz.
La existencia, aislamiento, incidencia y admisibilidad de cualquier candidato recuperado deben seguir sometidos a las comprobaciones vigentes.
No debilitar dichas comprobaciones para recuperar CU2.
Si se agota el presupuesto o no puede establecerse la validez, conservar los diagnósticos y estados de incompletitud correspondientes.
B-1.3. Identidad y multiplicidad
Preservar la identidad semántica por rama, componente, parámetro y demás elementos normativos que correspondan.
No deduplicar por coordenadas ni proximidad geométrica.
La recuperación de un intervalo no debe introducir candidatos duplicados respecto de los intervalos adyacentes.
No interpretar «un candidato por intervalo de recuperación» como un teorema de unicidad de la raíz.
Cuando exista la posibilidad de varias raíces, tangencias o raíces múltiples, mantener el tratamiento previsto por los contratos o declarar explícitamente la cobertura no establecida.
No omitir raíces adicionales para satisfacer artificialmente la expectativa de una única intersección.
B-1.4. Diagnósticos
Autorizo incorporar el diagnóstico tipado necesario para la nueva ruta de recuperación, conforme a la propuesta B-1.
Comprobar sus implicaciones en:

* Contratos de resultados.
* Consumidores de intersecciones.
* Identidad.
* Serialización, cuando proceda.
* Compatibilidad.
* Presentación y localización.

Evitar introducir cambios de formato persistente salvo necesidad demostrada y autorización adicional.
B-1.5. Autonomía correctiva
El coordinador puede ajustar los detalles algorítmicos de B-1 durante su implementación si:

* Conserva sus objetivos e invariantes.
* Respeta los contratos vigentes.
* Mantiene una modificación focal.
* Justifica los ajustes mediante pruebas discriminantes.
* No introduce ampliaciones semánticas materiales.

Si B-1 resulta insuficiente o insegura, documentar la causa.
No sustituir automáticamente B-1 por B-2 ni B-3. Elevar cualquier cambio sustantivo de estrategia.
Validación de D-CU2
Ejecutar:

* V-CON-1.
* `PreG9BCu2AuthorModelConsumerTest.theCertificateIsTheSingleClosureAuthority`.
* El resto de la clase afectada.
* Las pruebas originales del defecto D.
* Las pruebas del robustecimiento R3, incluyendo la búsqueda del lado propio del extremo excluido.
* Casos positivos y negativos del nuevo mecanismo.
* Las selecciones PHASE directamente afectadas.

Incluir casos discriminantes de:

* Muestra inválida recuperable.
* Cambio de signo con recuperación válida.
* Cambio de signo sin raíz admisible demostrada.
* Discontinuidad real.
* Tangencia o mínimo local.
* Presupuesto agotado.
* Extremos incluidos y excluidos.
* Costura interior.
* Canonicalización periódica.
* Ausencia de duplicados.
* Posibilidad de más de una raíz cuando la cobertura lo permita.

Conservar `NOT_ESTABLISHED` cuando no pueda afirmarse completitud global.
No transformar un resultado incompleto en `EMPTY` por falta de una raíz localizada.
D-B3 — Selecciones PHASE históricas
Autorizo renovar el hash de `pre-g9b-cu2.shared` cuando corresponda a la validación de B-1.
Para las otras cuatro selecciones históricas identificadas, realizar su renovación durante la reconciliación final del inventario cuando la selección por impacto las active o cuando sea necesaria para restablecer la coherencia del catálogo.
No modificar artificialmente su alcance.
La actualización de hashes debe estar respaldada por la evidencia ejecutada y los procedimientos canónicos.
No reescribir resultados históricos.
D-B4 — Conservación del worktree
Conservar `GeoCeDG-wt-maint-a-dxf-batch` hasta que estén regenerados y verificados los inventarios y se haya demostrado la preservación de la evidencia necesaria.
No retirar atributos de sólo lectura ni ejecutar operaciones destructivas.
D-B5 — Sondeo del corpus CU
Autorizo la opción (a): sondeo acotado del corpus CU dentro de la validación de B-1.
Utilizarlo para detectar pérdidas análogas de raíces, regresiones o cambios de comportamiento directamente relacionados con el mecanismo corregido.
No convertirlo en una campaña general de revisión de Locus V2.
Si aparece otro defecto material de la misma clase y su corrección queda cubierta por B-1, el coordinador podrá resolverlo dentro del alcance autorizado.
Si pertenece a una causa distinta, registrarlo y elevarlo cuando corresponda.
D-B2 — Productores e inventarios FINAL
AUTORIZO condicionalmente ejecutar los productores canónicos de `final.*` y regenerar los inventarios una vez:

1. Corregida y validada D-CU2.
2. Integradas todas las nuevas pruebas de A, B y C.
3. Reconciliados el registro, el catálogo y las selecciones.
4. Establecidos los cambios de versión y configuración que puedan afectar a las pruebas.
5. Disponible un checkout limpio.
6. Ausentes ejecuciones Gradle concurrentes.

Esta autorización comprende las ejecuciones necesarias para producir la evidencia canónica exigida por los inventarios, aunque impliquen suites de alcance amplio.
No confundirlas con una campaña FINAL ni declarar que producen por sí solas un recibo FINAL.
Regenerar los inventarios una sola vez cuando sea razonablemente posible.
Si alguna modificación posterior invalida sus identidades, aplicar estrictamente el contrato de reconciliación correspondiente.
5. Resolución del bloque C — Mantenimiento operativo
D-C7 — Integración inicial
Apruebo las cinco correcciones ya realizadas en el bloque C.
Integrar en primer lugar su candidato en `integration/geocedg-1.2.4`, preservando sus commits y procedencia.
No clasificar el conjunto de C como exclusivamente documental cuando modifica herramientas, contratos o registros de verificación.
Aplicar el clasificador vigente y las verificaciones exigidas.
Preservar los expedientes de A y B al integrarlos o incorporarlos a la nueva base.
D-C1 — Política de evidencias no UTF-8
APRUEBO la opción (b): representación `hash-only`.
Preservar el blob original de:
`geocedg/validation/pre-g9b-maint-a2/bs22-older-reader/older-reader-1.2.2.out.txt`
Su codificación demostrada es Windows-1252, no OEM.
Actualizar esa caracterización en los registros vigentes sin alterar retrospectivamente la evidencia original.
Implementar un mecanismo normativo explícito que permita representar determinados archivos por referencia e identidad, sin incorporar su contenido textual.
La entrada deberá conservar, según corresponda:

* Ruta.
* Commit del snapshot.
* Identidad del blob.
* Procedencia histórica.
* Tamaño en bytes.
* SHA-256 original.
* Tipo de representación.
* Codificación declarada.
* Justificación de la representación elegida.

Mantener la validación estricta UTF-8 para los archivos que se incorporan como texto.
Para la evidencia Windows-1252, verificar su codificación declarada y su identidad conforme a la propuesta.
No transcodificar ni modificar el original.
No admitir silenciosamente otros archivos de codificación desconocida.
D-C4 — Nueva política de alcance y presupuestos de bundles
Modifico parcialmente la recomendación inicial de ampliar globalmente los presupuestos.
Prefiero reducir y organizar el alcance material de los bundles antes que incrementar sistemáticamente su tamaño.
El repositorio Git sigue siendo la autoridad completa. Los bundles son snapshots de referencia y herramientas de consulta, no necesitan duplicar materialmente la totalidad del repositorio.
C4.1. Dos niveles de cobertura
Distinguir explícitamente:

1. Cobertura del inventario.
2. Cobertura del contenido incorporado.

Un perfil general podrá mantener un inventario completo de su universo contractual, incorporando el contenido de los archivos fundamentales y referenciando los restantes.
No denominar «contenido completo» a una representación que sólo incorpora parte del contenido.
Distinguir en el catálogo, manifiesto, documentación y verificador:

* Contenido incorporado.
* Contenido referenciado.
* Archivos fuera del alcance contractual del perfil.

No confundir una referencia trazable con una exclusión silenciosa.
C4.2. Perfiles generales y especializados
Conservar `bundle_knowledge` y `bundle_source` como perfiles generales de referencia.
Para `knowledge`, priorizar:

* Gobernanza.
* Roadmap y estado vigente.
* Contratos y ADR.
* Arquitectura.
* Guías operativas.
* Registros de validación relevantes.
* Decisiones autorales y referencias históricas.
* Documentación necesaria para reconstruir el contexto técnico y científico.

Para `source`, priorizar:

* Código GeoCeDG propio fundamental.
* Modificaciones upstream esenciales.
* Contratos asociados.
* Interfaces y tipos semánticos.
* Persistencia, DAG e identidad.
* Implementaciones geométricas relevantes.
* Verificadores y mecanismos operativos esenciales.
* Tests representativos y discriminantes.
* Provenance y diffs necesarios para comprender las modificaciones.

No eliminar sistemáticamente todos los tests, fixtures o recursos extensos. Evaluar su valor técnico y su relevancia para cada perfil.
Permitir la representación por referencia de archivos que tengan valor de trazabilidad pero no necesiten incorporarse materialmente para las consultas habituales.
Mantener y aprovechar los perfiles especializados existentes, como `locus-v2` y `frontend-dxf`, para proporcionar una cobertura de contenido más profunda en sus dominios.
No crear un catálogo excesivo de perfiles nuevos.
C4.3. Política de selección
Autorizo diseñar e implementar una selección normativa, determinista y revisable.
La selección debe basarse en categorías técnicas, alcance del perfil, criticidad y utilidad para el consumidor, no en eliminar archivos arbitrariamente hasta alcanzar un presupuesto.
Utilizar reglas explícitas del catálogo y excepciones justificadas.
Para las evidencias especiales `hash-only`, utilizar rutas identificadas explícitamente.
Para grupos de archivos referenciados por su función dentro de un perfil, podrán utilizarse reglas deterministas y verificables que produzcan el inventario exacto resultante.
La representación referenciada deberá permitir recuperar inequívocamente el archivo original desde la identidad Git del snapshot, siempre que el repositorio y sus objetos permanezcan accesibles.
No perder la provenance de archivos añadidos, modificados o eliminados respecto de upstream.
Comprobar que los principales consumidores y mecanismos de consulta puedan distinguir contenido materialmente disponible de contenido sólo referenciado.
C4.4. Línea excepcional del fixture de huellas
Apruebo la opción (c) para:
`source/desktop/desktop/src/test/resources/org/geocedg/desktop/pre-g9b-r5-b/pre-g9b-r5-b-base-fingerprints.json`
Representarlo por ruta, identidad, hash y procedencia en aquellos perfiles en los que su contenido no sea necesario.
No reformatear el fixture ni cambiar sus bytes.
No partir su línea de 110 673 bytes para eludir el contrato de troceado.
No elevar el presupuesto global de fragmentos por este caso particular.
Mantener inicialmente `maximum_chunk_tokens = 16000`.
C4.5. Presupuestos
Mantener como objetivo inicial:

* `maximum_tokens = 5000000`.
* `maximum_bytes = 50000000`.
* `maximum_chunk_tokens = 16000`.

Revisar el límite de archivos, distinguiendo cuando proceda los archivos incorporados de las entradas referenciadas del inventario.
Autorizo ampliar justificadamente `maximum_files` hasta 3000 si es necesario para conservar una cobertura de inventario completa.
Si, después de diseñar una selección de contenido razonable, algún perfil requiere un presupuesto superior de tokens, autorizo una ampliación focal y justificada de hasta 10 millones.
No establecer automáticamente 10 millones como nuevo presupuesto común de todos los perfiles.
Cualquier modificación de presupuestos debe quedar incorporada al catálogo normativo, a las identidades y a las verificaciones correspondientes.
Las opciones por ejecución se utilizarán únicamente para diagnóstico o validación explícitamente identificados.
No presentar un bundle diagnóstico como candidato definitivo.
C4.6. Validación de la nueva política
Demostrar:

* Cobertura contractual del inventario.
* Selección determinista del contenido.
* Ausencia de omisiones silenciosas.
* Integridad de las referencias.
* Correspondencia entre representación incorporada y blob original.
* Correcta verificación de los elementos `hash-only`.
* Reproducibilidad.
* Compatibilidad de los esquemas y consumidores.
* Ausencia de degradación de los perfiles especializados.
* Tratamiento seguro de codificaciones no admitidas.
* Cumplimiento de los presupuestos adoptados.

Presentar una comparación compacta de los perfiles anteriores y nuevos:

* Archivos inventariados.
* Archivos incorporados.
* Archivos referenciados.
* Bytes.
* Tokens estimados.
* Fragmentos.
* Cobertura y criterios de selección.

Evitar multiplicar generaciones completas durante el desarrollo. Utilizar fixtures focales y diagnósticos reducidos antes de la validación integral de los perfiles afectados.
La decisión de alcance podrá tomarse autónomamente dentro de estos criterios.
Elevar al autor únicamente una reducción que comprometa el acceso a conocimiento fundamental, una incompatibilidad material o una ampliación que exceda los límites autorizados.
D-C8 — Provenance independiente del checkout
APRUEBO leer `UPSTREAM.md` desde el blob Git correspondiente al commit del snapshot, y no desde su copia de trabajo.
Aplicar el mismo criterio en el generador y el verificador.
Si el documento existe, exigir exactamente una declaración válida de versión.
No degradar silenciosamente una versión mal interpretada a `unknown`.
Mantener `unknown` únicamente en el caso legítimo previsto por el contrato cuando el documento no exista.
Incluir las pruebas propuestas de:

* Checkout LF.
* Checkout CRLF.
* Metadatos de versión incorrectos.
* Ausencia legítima de `UPSTREAM.md`.

Comprobar que dos generaciones del mismo commit, con las mismas entradas y opciones normativas, producen manifiestos e identidades reproducibles independientemente de los finales de línea de la copia de trabajo.
Revisar también las implicaciones de la corrección sobre la identidad del bundle, puesto que la propuesta indica que su identificador podría permanecer igual mientras cambian el manifiesto y el hash del archivo.
No sobrescribir bundles históricos ni permitir que un mismo identificador se use ambiguamente para artefactos incompatibles.
Si la identidad contractual necesita una adaptación, justificarla y mantener la compatibilidad con los formatos históricos conforme a la política vigente.
D-C5 — Revisión del registro upstream
Acepto la regularización de las 106 entradas realizadas por C.
Autorizo una revisión independiente y focal de las 18 entradas cuya autoridad resultaba menos directa.
No exigir que cada documento normativo nombre literalmente cada archivo si su relación de autoridad puede demostrarse por el contenido, la procedencia y el contrato que implementa.
No inventar autoridades ni finalidades.
Si alguna entrada sigue siendo ambigua, conservar la trazabilidad disponible y elevar únicamente la incertidumbre material.
No reauditar innecesariamente las otras 88 entradas.
D-C6 — Esquema y frontera upstream canónica
Apruebo:

* La regla `text eol=lf` para los recursos post-R1 identificados, cuando sea compatible con su contrato y no altere los blobs ni evidencias cuya identidad deba preservarse.
* La regularización del esquema de modificaciones upstream.
* El tratamiento explícito de archivos eliminados.
* La inclusión de las rutas Gradle de raíz pertinentes.
* La validación efectiva del registro contra su esquema.
* La incorporación de la comprobación de frontera upstream a STATIC.

Implementar la comprobación propuesta `static.upstream-boundary` como aceptación, no como simple diagnóstico.
Utilizar los mecanismos canónicos existentes.
Comprobar:

* Baseline upstream exacto.
* Disponibilidad de los objetos Git necesarios.
* Diferencias efectivas.
* Entradas ausentes.
* Entradas espurias.
* Tipo de cambio correcto.
* Adiciones, modificaciones y eliminaciones.
* Validez del esquema.
* Impacto sobre configuraciones de checkout y CI.

No convertir un historial superficial o un objeto upstream ausente en una aceptación sin evidencia.
Añadir las pruebas INFRA_UNIT propuestas.
Comprobar que el nuevo requisito no introduce incompatibilidades operativas injustificadas.
Actualizar pines, registro, catálogos y requisitos operativos afectados de manera coherente.
Incorporar las nuevas entradas que produzcan A, B y C antes de exigir el cumplimiento de la frontera sobre el candidato integrado.
D-C2 — BRAND-STATUS-TEXT
Apruebo retirar la cláusula obsoleta:
`current-package-remains-internal-evaluation`
de los dos activos de marca identificados.
El estado de cada distribución debe determinarse mediante su registro de release y las políticas aplicables, no mediante una declaración histórica incorporada a los metadatos del activo.
No modificar licencias, marcas, titularidades ni derechos de uso.
Actualizar los pines e identidades afectados en el mismo cambio y ejecutar las comprobaciones exigidas.
D-C3 — Avisos de modificación
Adopto como política prospectiva que los archivos upstream que se modifiquen en adelante lleven avisos de modificación visibles y fechados, conforme a la licencia aplicable y a las convenciones aprobadas del proyecto.
Registrar la regla en el documento normativo apropiado.
No atribuir una licencia uniforme a todos los componentes.
No inventar fechas históricas.
La regularización de los archivos anteriormente modificados queda registrada como actuación propia, no autorizada para ejecución masiva dentro de este ciclo.
Caracterizar su alcance y cualquier posible implicación material para la distribución de 1.2.4.
Si se identifica un incumplimiento legal material que impida distribuir la release, elevarlo al autor antes de publicar.
No interpretar la mera ausencia de una fecha en una cabecera como demostración suficiente de incumplimiento global.
6. Organización y continuación automática
Utilizar la sesión coordinadora actual y delegaciones especializadas cuando sean útiles.
Secuencia prevista:

1. Registrar las decisiones autorales.
2. Integrar el bloque C ya realizado.
3. Implementar A y B desde la base adecuada.
4. Completar las políticas de bundles.
5. Completar la frontera upstream y el mantenimiento operativo restante.
6. Validar focalmente cada cambio.
7. Integrar los tres bloques.
8. Reconciliar registros, contratos, pines y documentación.
9. Preparar versión y metadatos de 1.2.4.
10. Regenerar los inventarios finales conforme a D-B2.
11. Completar las comprobaciones de preparación.
12. Congelar el candidato técnico.
13. Ejecutar la campaña FINAL autorizada en la sección siguiente.
14. Construir y validar los paquetes NC.
15. Preparar la release local y su expediente de aprobación.

Ajustar el orden de las operaciones cuando los contratos vigentes establezcan dependencias adicionales. Documentar la razón.
Las preparaciones independientes pueden avanzar en paralelo.
Evitar compilaciones, productores de inventarios, campañas Gradle y packaging concurrentes que compitan por memoria.
No detener todos los bloques por una dificultad aislada de uno de ellos.
No desarrollar herramientas paralelas cuando existan mecanismos canónicos suficientes.
7. Validación e integración
Aplicar la política vigente de verificación.
Ejecutar las comprobaciones focales, STATIC, INFRA_UNIT, PHASE y CORE que correspondan al impacto real.
Aprovechar la cobertura de las ejecuciones canónicas ya realizadas cuando el contrato permita su reutilización.
No ejecutar mecánicamente todas las combinaciones posibles de perfiles.
Mantener los resultados asociados a commits exactos.
El candidato integrado deberá satisfacer, como mínimo:

* DT-2 resuelta conforme al contrato aprobado.
* D-CU2 corregida conforme a B-1.
* Ausencia de regresión del defecto D.
* Inventarios y catálogos reconciliados.
* Frontera upstream aceptada.
* Correcciones de C verificadas.
* Generación de bundles candidatos satisfactoria con la nueva política.
* Guías EN/ES coherentes.
* Deudas y riesgos correctamente registrados.

Si alguna actuación no puede completarse, identificar su impacto real sobre la integración y la release.
No declarar resuelto un bloque por la mera existencia de una implementación.
8. Autorización condicionada de una campaña FINAL
He decidido recuperar y demostrar la capacidad de verificación integral de GeoCeDG en este ciclo.
AUTORIZO UNA ÚNICA CAMPAÑA FINAL exhaustiva para el candidato técnico integrado de GeoCeDG 1.2.4, con el alcance completo que establezca el contrato vigente.
Esta es una autorización específica de la operación y de su alcance, no una modificación de la política general de verificaciones.
La campaña queda condicionada a:

1. Corrección de D-CU2.
2. Integración y validación focal de los tres bloques.
3. Ausencia de fallos materiales conocidos en la campaña prevista.
4. Regeneración y coherencia de los inventarios.
5. Catálogos, registros y pines vigentes.
6. Versión y configuración técnica definitivas del candidato.
7. STATIC e INFRA_UNIT satisfactorios.
8. WORKSTATION y `FINAL -PlanOnly` satisfactorios cuando correspondan.
9. Cumplimiento de los requisitos de entorno y recursos.
10. Congelación e identificación exacta del commit y árbol del candidato.
11. Checkout limpio.
12. Cumplimiento del resto de precondiciones normativas.

Si alguna disposición vigente exige una autorización autoral adicional que nombre el candidato exacto antes de ejecutar FINAL, detenerse en esa puerta y solicitar únicamente dicha confirmación.
En otro caso, continuar automáticamente.
No repetir ejecuciones que el contrato FINAL subsuma o permita reutilizar legítimamente.
Si FINAL resulta rechazado, diagnosticar el fallo y conservar íntegramente las evidencias.
No relabelar un FINAL rechazado ni modificar sus resultados históricos.
La autorización de una única campaña no comprende automáticamente una segunda campaña.
Podrán realizarse diagnósticos focales para identificar su causa. Solicitar una decisión agrupada antes de una eventual nueva ejecución exhaustiva o de una reconciliación que requiera autorización específica.
No avanzar hacia la aprobación definitiva de la release mientras exista un fallo material sin resolver.
9. Preparación y congelación local de GeoCeDG 1.2.4
Cuando las condiciones técnicas anteriores se satisfagan, AUTORIZO preparar, construir y validar localmente GeoCeDG 1.2.4, reutilizando los procedimientos de R1–R3 de 1.2.3.
No repetir la campaña histórica de consolidación y limpieza global.
Fijar la fecha de versión conforme al precedente normativo, utilizando la fecha real del candidato cuando proceda y distinguiéndola de la futura fecha de publicación.
Proponer las notas EN/ES completas.
Construir:

* App-image Windows x64.
* ZIP NC.
* MSI NC.
* EXE NC.

Conservar la correspondencia inequívoca entre:

* Commit técnico.
* Tree.
* `source_revision`.
* Identidad incrustada en el producto.
* Binarios.
* Manifiestos.
* SBOM.
* Hashes.
* Verificaciones aplicables.

No crear una etiqueta definitiva.
No promover `main`.
No realizar push ni crear una GitHub Release.
9.1. Validación empaquetada
Aplicar las obligaciones de packaging vigentes.
Repetir D-PKG-VERIFY, conforme a las condiciones aprobadas de D-BT74-REG, reutilizando el agente y las sondas conservados.
No reabrir el incremento general de endurecimiento DXF-BATCH.
Comprobar el producto empaquetado real:

* Arranque.
* Identidad y versión.
* Apertura y guardado.
* Casos DT-2 representativos.
* Importación individual y por lotes.
* Conversión y aproximación cuando procedan.
* Undo/Redo.
* Persistencia.
* Ausencia de regresiones materiales.
* Funcionamiento del verificador auxiliar.
* Cancelación.
* Terminación limpia.

Verificar la instalación y actualización desde GeoCeDG 1.2.3 en Windows Sandbox o entorno aislado.
No modificar la instalación de trabajo del autor.
9.2. Expediente local de publicación
Preparar:

* Candidato técnico congelado.
* Registros de validación.
* Notas de release EN/ES.
* Inventario de artefactos.
* Hashes.
* Manifiestos y SBOM.
* Expediente de aprobación.
* Destino exacto de la futura etiqueta.
* Procedimiento de publicación.
* Deudas resueltas y pendientes.
* Propuesta de smoke autoral.

Aplicar la nueva política de etiquetas: la futura `v1.2.4` deberá apuntar exactamente al commit técnico construido.
Los registros documentales posteriores podrán residir en descendientes, conforme a sus condiciones de clasificación.
No publicar.
10. Bundles candidatos y definitivos
Durante este ciclo, validar la nueva política de bundles mediante candidatos reproducibles.
Utilizar el mecanismo canónico y el baseline exacto de cada comprobación.
No generar innecesariamente todos los perfiles temáticos sobre cada commit intermedio.
Al final, dejar demostrado que pueden producirse correctamente `knowledge`, `source` y los perfiles especializados directamente afectados.
Conservar el resultado satisfactorio del perfil `locus-v2` obtenido en la primera sesión, reutilizándolo cuando siga siendo válido.
La generación definitiva y sustitución de los bundles del proyecto se realizará sobre el baseline efectivamente publicado de 1.2.4.
No sustituir todavía los bundles históricos ni modificar sus órdenes de retención.
No denominar definitivo a un bundle generado sobre una release aún no publicada.
11. Control de alcance y autonomía
Autorizo realizar correcciones menores no previstas que resulten inseparables del alcance aprobado, siempre que:

* Su necesidad esté demostrada.
* No introduzcan nuevas capacidades.
* No modifiquen un contrato científico sustantivo.
* No debiliten invariantes, tolerancias, oráculos ni verificaciones.
* No alteren las decisiones autorales históricas.
* Sean compatibles con la arquitectura.
* Estén justificadas y verificadas.
* Queden registradas separadamente.

El coordinador podrá decidir autónomamente cuestiones de organización Git, detalles de implementación, estructura de pruebas, correcciones documentales, selección de contenidos de bundles y uso proporcionado de herramientas dentro de estos límites.
No solicitar confirmaciones por preferencias menores.
Elevar únicamente:

* Una necesidad material de modificar el kernel más allá de B-1.
* Una ampliación de la clase DXF admitida más allá de R.
* Una modificación de semántica científica o geométrica.
* Un cambio de política de tolerancias u oráculos.
* Un defecto independiente de alcance significativo.
* Una incompatibilidad material de persistencia.
* Una pérdida de cobertura contractual de bundles.
* Una cuestión legal o de distribución no resuelta.
* Un fallo que impida satisfacer las condiciones de la release.
* Una nueva autorización exhaustiva o exacta exigida por los contratos.

No resolver automáticamente todas las deudas existentes.
Mantener fuera de alcance:

* G9B y sus fases dependientes.
* NURBS nativas.
* A-DXF1b y A3.
* DT-1.
* Endurecimiento general DXF-BATCH.
* D-MEM y D-MEM-PHYS.
* D-O9.
* K15.
* OBS-123-1.
* Regularización masiva de avisos históricos.
* Distribución COMMERCIAL.
* Limpiezas destructivas no autorizadas.

G9B continúa `DESIGNED — NOT AUTHORIZED`.
No modificar `geocedg_book`. Su coordinación editorial sigue siendo independiente.
12. Entregables
Presentar un informe ejecutivo único, con referencias a los expedientes y evidencias detallados, que incluya:

1. Resolución de las 18 decisiones autorales.
2. Identidad inicial y final de los candidatos.
3. Resultado funcional de DT-2.
4. Alcance exacto de las representaciones admitidas.
5. Compatibilidad y fidelidad geométrica verificadas.
6. Resultado de D-CU2.
7. Descripción y validación de la corrección B-1.
8. Resultado del sondeo CU.
9. Estado de inventarios y catálogos.
10. Resultado del mantenimiento de frontera upstream.
11. Resolución individual de BUNDLE-GEN-1…4.
12. Nueva política de contenido incorporado y referenciado.
13. Comparación cuantitativa de bundles.
14. Resultado de D-C8.
15. Verificaciones focales e integradas.
16. Resultado de la campaña FINAL, si fue ejecutada.
17. Resultado de packaging y D-PKG-VERIFY.
18. Candidato de release y artefactos congelados.
19. Deudas resueltas, pendientes y nuevos hallazgos.
20. Procedimiento del smoke autoral, incluida RA-1.
21. Decisiones finales pendientes.

Distinguir claramente verificación técnica, aprobación autoral del alcance, aprobación definitiva del candidato, publicación y cobertura no establecida.
No atribuir al agente la aprobación autoral definitiva del producto.
13. Condición de parada
Continuar automáticamente entre los bloques, integración, recuperación de inventarios, FINAL y preparación local de la release cuando se satisfagan sus respectivas condiciones.
No detener la ejecución para solicitar autorizaciones intermedias ya concedidas en esta instrucción.
Si aparece un bloqueo, continuar con los trabajos independientes que sigan autorizados.
El objetivo final de esta sesión es entregar:
`GEOCEDG 1.2.4 — RELEASE CANDIDATE STAGED AND VERIFIED — PENDING AUTHOR APPROVAL AND PUBLICATION AUTHORIZATION`
Este estado sólo podrá declararse si las obligaciones técnicas correspondientes están realmente satisfechas.
Detenerse antes de la aprobación definitiva del candidato y antes de cualquier publicación remota.
````
