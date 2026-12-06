# Bitácora de IA

Registro del uso de IA en cada fase: prompt clave, qué se aceptó, qué se corrigió o
rechazó y por qué. Esta es la evidencia de criterio humano del proyecto.

## 2026-11-29 · Preparación del caso y `specify init`

- Comando: `specify init catalogo-colores-sdd --integration claude --script sh`.
- Fuente del negocio: catálogo de colores del bien de un sistema real que conozco por mi
  trabajo. Se toman solo las reglas de negocio; el proyecto se especifica y programa desde
  cero en Java siguiendo el flujo del curso.
- Corregido: la IA propuso un flujo con estados BORRADOR → ENVIADA y un rol Verificador.
  Lo contrasté con el sistema real: el Creador elabora y **verifica él mismo** su solicitud
  (el sistema valida los datos mínimos) y el Aprobador solo actúa sobre solicitudes
  VERIFICADAS. Estados reales: ELABORADO, VERIFICADO, OBSERVADO, APROBADO, RECHAZADO y
  ELIMINADO.
- Rechazado: un rol Supervisor para el Change Request, un límite de 2 observaciones y la
  regla de no aprobar solicitudes propias; ninguno existe en el negocio real.
- Corregido: se usa el término del negocio «grupo de color» en lugar de «tipo».
- Decisión: alcance de 1 feature implementada (registro y aprobación, 3 historias, un color
  por solicitud) y 1 feature propuesta (modificación y vigencia); Change Request con el rol
  Evaluador, que existe en el sistema real en otro proceso.
- Decisión: seguridad fuera de alcance y pruebas funcionales con Postman, como en el caso de
  clase; cobertura 80 % global, estándar indicado por el profesor.
- Aprendí: contrastar cada flujo que propone la IA con el sistema real antes de especificar.

## 2026-11-29 al 2026-12-03 · /speckit-constitution

- Prompt: `docs/prompts/constitution.md` (estructura basada en la constitución del proyecto
  modelo del curso).
- Estado: ratificada como v1.0.0 el 2026-12-03, después de revisarla completa. Se empezó un
  repositorio nuevo para que el primer commit fuera la constitución ya revisada.
- Corregido: la IA propuso una constitución extensa como la del proyecto modelo (hexagonal,
  SOLID con ArchUnit, bloqueo optimista, puerto de reloj). Por indicación del profesor
  (el proyecto integrador es una prueba de concepto pequeña) se simplificó a 7 principios (luego 8, con SOLID),
  manteniendo intactas las reglas de negocio del catálogo.
- Decisión: arquitectura hexagonal en un solo módulo (domain / application / infrastructure),
  como propone el PDF S05 del curso; se descartó el multi-módulo del proyecto modelo por su
  complejidad y las capas simples para conservar el dominio independiente que verifica ArchUnit.
- Corregido (por mí, como dueña del negocio): el borrador solo permitía eliminar en
  ELABORADO. En el catálogo real el Creador también elimina en OBSERVADO; al corregir una
  observada vuelve a ELABORADO y se verifica de nuevo; al observar, la solicitud regresa al
  Creador. Se ajustó el diagrama y el Principio V.
- Corregido (por mí): la IA describió «aprobar» de forma incompleta y con comentario opcional.
  Según mi diseño en Figma y el sistema real: aprobar no lleva comentario, solo exige rol
  Aprobador y estado VERIFICADO, asigna el código correlativo y la vigencia, y el color pasa a
  Registros como Activo. Observar y rechazar exigen comentario (hasta 1000 caracteres).
- Corregido (por mí): la IA había puesto en la constitución reglas detalladas del negocio
  (comentarios, 1000 caracteres, código correlativo, registro Activo, tabla de transiciones).
  Las moví a la spec: la constitución queda con principios, como en el S08 del curso, donde un
  Change Request de reglas de aprobación no modifica la constitución.
- Decisión: MySQL 8 (recomendado por el profesor) con pruebas de integración contra MySQL real
  en Testcontainers.
- Decisión (propuesta de la IA, aceptada por mí): no incluir bloqueo optimista ni puerto de
  reloj, que sí están en la constitución y el PDF S05 del curso. El profesor no pidió quitarlos,
  pero indicó que el proyecto de los alumnos sea una prueba de concepto pequeña y de término
  medio; su proyecto es el ejemplo robusto. Queda como mejora futura.
- Corregido: la IA había escrito como regla «no se puede dar de baja un BASICO con hijos
  vigentes», pero en el sistema real solo aparece como caso límite sin comportamiento definido.
  Quedó como pregunta abierta para clarify de la feature 002.
- Agregado: principio de que ningún registro del catálogo se borra; la baja es por vigencia.
- Corregido: la identidad por cabeceras (propuesta de la IA) salió de la constitución; es una
  decisión técnica que se toma en el plan (research.md), como hace el profesor.
- Agregado: recomendación (SHOULD) de usar características de Java 25, como en la constitución
  del curso.
- Decisión: el Change Request será el rol Evaluador (estado VALIDADO). Para que no obligue a
  enmendar la constitución, el contexto nombra solo al Creador y al Aprobador y deja escrito que la
  especificación puede agregar otros roles entre la verificación y la aprobación (como el
  «Aprobador (N niveles)» de la constitución del curso, cuyo CR no la modificó).
- Decisión: agregar el Principio VIII «Diseño SOLID», como el principio IX de la constitución
  del curso, acotado a SRP, ISP y DIP obligatorios (OCP y LSP recomendados). El profesor
  corrigió en clase el código de la IA justamente por SOLID.
- Decisión: un solo /speckit-checklist después del plan, como el orden más reciente de los
  prompts del profesor (29/11: «el plan tiene que pasar por su checklist»); el checklist de
  requisitos lo genera /speckit-specify y se revisa antes del plan.
- Decisión: usar solo el término «color padre», el que usa el sistema real en la spec, el
  Anexo 14 y el formulario.
- Corregido (por mí, como dueña del negocio): el estado del registro es Activo / Inactivo (la
  solicitud de modificación puede inactivar un color actualizando su vigencia), no «dar de
  baja».
- Corregido (por mí): el Creador no deja comentario al corregir una solicitud observada; solo el
  Aprobador comenta, al observar y al rechazar. (El sistema real exige un comentario de
  subsanación; en mi proyecto se define sin comentario.)
- Corregido: el glosario tenía dos nombres para el mismo concepto (Color y ColorRecord); quedó
  uno solo, y se agregaron vigencia, estado del registro y comentario.
- Corregido (por mí): la IA había inventado el término «roles de revisión», que no existe en el
  negocio. Los roles son Creador y Aprobador; el Evaluador (valida, observa o rechaza) solo se
  describe en el Change Request.
- Agregado: el tipo de acción de la solicitud (creación / modificación) en el contexto, para que
  la constitución cubra también la feature 002 propuesta sin necesidad de enmendarla.
- Aceptado: la estructura de la constitución del curso (contexto, principios con declaración,
  reglas, justificación y verificación, stack, quality gates y gobernanza), los principios
  API-First, Test-First, Auditoría y trazabilidad y Simplicidad, y el principio propuesto por la
  IA «Especificación como fuente de verdad», porque resume la regla central de SDD.
- Rechazado: el rol Supervisor, el término «roles de revisión», el límite de 2 observaciones,
  la regla de no aprobar solicitudes propias y el comentario de subsanación del Creador: ninguno
  existe en mi negocio.
- Aprendí: la IA tiende a completar el negocio con supuestos y a meter reglas de negocio en la
  constitución. Hay que contrastar cada propuesta con el sistema real y con lo que pide el
  profesor, y separar principios (constitución) de reglas (spec).

## 2026-12-03 · /speckit-specify (feature 001)

- Prompt: `docs/prompts/features/001-registro-aprobacion-colores/01-specify.md` (formato del
  profesor, contenido del catálogo de colores). Se agregó el problema y, por indicación del
  profesor en clase, DoR/DoD por historia y criterios de aceptación codificados.
- Generado: `specs/001-registro-aprobacion-colores/spec.md` (3 historias, 18 FR, 12 RN, 6 SC,
  13 casos límite) y `checklists/requirements.md` (todo en verde salvo 3 preguntas abiertas).
- Prioridades propuestas por la IA: US1 y US2 en P1 (juntas forman el MVP, como en el proyecto
  del profesor) y US3 en P2.
- Aceptado: la spec completa (aprobada por mí el 2026-12-05), con la semilla como requisito
  (FR-017) y sus datos en una tabla de referencia, y las prioridades propuestas.
- Corregido: lo que se detalla abajo, tras la revisión del segundo revisor:
  - 2026-12-05, tras la revisión de una segunda sesión de IA como segundo revisor (aprobado por
    mí): la semilla pasa de una lista dentro de FR-017 a la sección «Datos iniciales (semilla)»
    con tabla; los ejemplos de US1-CA01 y US2-CA01 usan «Turquesa» `#40E0D0` porque «Rojo» ya
    está en la semilla; RN-12 queda marcada para clarify (ligada a D7). El revisor también
    detectó vacíos de negocio (semilla frente a SC-005, vigente frente a Activo, unicidad al
    editar e historial de la edición) que paso a clarify como D8–D11.
- Preguntas abiertas para clarify: padre no vigente al aprobar, denominaciones iguales
  verificadas a la vez y valor repetido.

## 2026-12-05 · /speckit-clarify (feature 001)

- Prompt: `docs/prompts/features/001-registro-aprobacion-colores/02-clarify.md` (D1–D11).
- Propuesto por la IA: D1 B, D2 A, D7 A y D10 A como «sugerencias»; D8–D11 surgieron de la
  revisión del segundo revisor (semilla frente a SC-005, vigente frente a Activo, unicidad al
  editar, historial de la edición).
- Corregido: primero elegí D1 B, D2 A y D3 A; luego pedí revisar la documentación y el código del
  sistema real y quedaron D1 A, D2 B y D3 B. Todas las decisiones salen del sistema real, con su
  fuente anotada en el prompt.
- Resultado: sección Clarifications con 11 decisiones; cero `[NEEDS CLARIFICATION]`; criterios
  nuevos US1-CA13 (registrar EXCEPCION) y US2-CA11 (padre Inactivo al aprobar); códigos de los
  datos iniciales `BAS-…`/`EXC-…` y correlativo `COL-000001`; checklist de requisitos 16/16.
- Aprendí: las sugerencias de la IA no reemplazan al negocio real; contrastar con la
  documentación y el código del sistema fuente evitó inventar reglas más estrictas que las reales.
  Spec Kit limita clarify a 5 preguntas interactivas; al traer las decisiones ya tomadas en el
  prompt se aplicaron las 11 sin preguntas.

## 2026-12-05 · /speckit-analyze (feature 001)

- Ejecutado sin prompt, como el profesor; informe guardado en `docs/analyze-report.md`.
- Resultado: 1 CRITICAL (el quickstart pedía copiar `.env` antes de `docker compose up`, contra
  la constitución), 4 MEDIUM y 4 LOW; cobertura del 100 %.
- Mi decisión: el número de la solicitud es correlativo **sin huecos** (precisa D18); se genera
  con la tabla contador, no con `AUTO_INCREMENT`.
- Aceptado: corregir todos los hallazgos (compose con valores por defecto, `parentColor` del
  glosario, contador del número de solicitud, pruebas de filtro por estado, valor vacío, padre
  inexistente y valor repetido, D16 en el data-model).

## 2026-12-05 · /speckit-tasks (feature 001)

- Prompt: `docs/prompts/features/001-registro-aprobacion-colores/05-tasks.md` (estructura del
  profesor; desviaciones marcadas: un solo módulo, sin seguridad, 80 % de cobertura, sin
  ClockPort).
- Generado: `tasks.md` con 80 tareas (Setup 9, Fundacional 19, US1 21, US2 14, US3 12, Pulido 5),
  pruebas antes de la implementación en cada historia, Checkpoints, dependencias y matriz de
  trazabilidad FR/RN/SC → tareas → pruebas. Los 32 criterios de aceptación de la 001 tienen prueba
  (US2-CA11 pasó a la 002).
- Propuesto por la IA: el detalle de cada tarea. La IA proponía empezar por la prueba de dominio;
  corregido por mí: el orden es el del profesor (contrato → dominio → caso de uso → integración →
  implementación), con una prueba de contrato por historia.
- Aceptado: las 80 tareas, sus fases, Checkpoints, el plan B de la US3 y la matriz de
  trazabilidad.

## 2026-12-05 · Evaluación 1 del checklist y decisiones D24–D30

- La IA hizo una pre-evaluación de los 40 ítems (30/40 pasan) que yo revisé; marcar las casillas
  me corresponde a mí.
- Correcciones: redacción de D2 y D4 en `02-clarify.md` («Activos» en lugar de «vigentes»);
  nuevo escenario US1-CA14.
- Mis decisiones: D24 denominación y grupo obligatorios desde el registro, y al verificar se
  vuelve a comprobar la denominación única; D25 al registrar el estado anterior queda vacío; D26
  los espacios del comentario cuentan; D27 INDICE_COLOR texto no vacío de hasta 80 y PANTONE con
  espacio antes de las letras; D28 la búsqueda ignora tildes; D29 en la 001 solo se prueba con
  colores Activos y US2-CA11 pasa a la 002; D30 mensaje «no hay coincidencias con la búsqueda»; D31 se quitan los 3 minutos de SC-001, que eran un
  error (la IA los había puesto en el borrador de la spec).
- Donde mi respuesta dejaba dudas, la IA me preguntó con opciones; no lo decidió.

## 2026-12-05 · /speckit-checklist y decisiones D17–D23

- Prompt: `docs/prompts/features/001-registro-aprobacion-colores/04-checklist.md`. Generado
  `checklists/catalogo.md` con 40 preguntas sin marcar (las 6 dimensiones del profesor).
- La IA señaló los huecos; las decisiones son mías: D17 un usuario con los dos roles puede aprobar
  su propia solicitud; D18 número de solicitud único y correlativo; D19 catálogo por fecha de
  aprobación descendente (datos iniciales al final) y solicitudes por fecha de registro
  descendente; D20 el detalle lista hijos Activos e Inactivos; D21 la denominación se guarda como
  la escribe el Creador (la normalización solo compara); D22 valores en mayúsculas, convertidos
  por el sistema, «RAL» con espacio y CMYK sin espacios; D23 los datos iniciales sin fecha de
  vigencia desde.
- La IA me preguntó lo que mi respuesta dejaba abierto (cómo aplicar «mayúsculas», el orden de
  las solicitudes y la fecha de los datos iniciales); no lo decidió.
- Ajustes en el plan: columna `name_key` normalizada además de la denominación original (D21),
  patrones en mayúsculas (D22), `validFrom` vacía en la semilla (D23), orden en R-12.

## 2026-12-05 · Decisiones D14–D16 (antes del checklist)

- Detectado por la IA (las dos sesiones) al preparar el prompt del checklist: la spec no definía
  cómo se compara la denominación única, su largo máximo ni si la vigencia hasta igual a hoy
  cuenta como vigente. La IA preguntó; no lo decidió.
- Mis decisiones: D14 se compara normalizada (sin mayúsculas, tildes ni espacios sobrantes); D15
  máximo 150 caracteres; D16 la vigencia hasta igual a hoy sigue vigente.
- Cambios: spec (Clarifications, FR-001, RN-04, casos límite, entidad Color), `02-clarify.md`
  (filas D14–D16) y plan (`data-model.md` y `research.md` R-07: collation sin tildes en lugar de
  la que la IA había supuesto, que sí las distinguía).
- Corregido también: FR-002 decía «color vigente» y RN-04/D4 dicen «Activo»; queda «Activo».

## 2026-12-05 · Corrección del plan: `application` sin Spring

- Detectado por la segunda sesión de IA (revisora) y aprobado por mí: el plan ponía
  `@Transactional` en `application` sin decir de qué librería; con la de Spring, `application`
  dependería del framework, lo que el profesor advirtió en clase (22/11).
- Cambio: `jakarta.transaction.Transactional` en `application`, sin `@Service`; beans de los casos
  de uso en `infrastructure.config`; regla ArchUnit «`application` no depende de Spring». Sin
  enmienda: el Principio IV solo prohíbe frameworks en `domain`.

## 2026-12-05 · Enmienda de la constitución v1.1.0

- Decisión mía: la generación de interfaces desde OpenAPI (P2) y la idempotencia (P4) pasan de
  decisión del plan a regla de la constitución (Principio II), como en el proyecto del profesor.
- Cambios: constitución v1.1.0 (MINOR, con Sync Impact Report e historial de enmiendas); spec 001
  con un caso límite en lenguaje de negocio (acciones repetidas por doble clic o reintento); el
  plan los cita en el Constitution Check y salen de Complexity Tracking.

## 2026-12-05 · /speckit-plan (feature 001)

- Prompt: `docs/prompts/features/001-registro-aprobacion-colores/03-plan.md` (borrador de una
  segunda sesión de IA a partir del prompt del profesor; mejorado y completado con mis decisiones
  P1–P5).
- Mis decisiones: P1 identidad por cabeceras `X-Usuario`/`X-Rol`; P2 interfaces generadas desde
  OpenAPI, como el profesor; P3 paquete `pe.sdd.colorcatalog`; P4 idempotencia con
  `Idempotency-Key`, como el profesor; P5 mi opinión sobre Spec Kit, Kiro, OpenSpec y BMAD.
  Además, la US3 se implementa (no «si alcanza el tiempo»).
- Generado: `plan.md` (Constitution Check 8/8 PASS, trazabilidad operación → FR/RN, Complexity
  Tracking), `research.md` (R-01 a R-15), `data-model.md`, `api/openapi.yaml` (12 operaciones),
  `contracts/README.md` y `quickstart.md` (guion de la demo).
- Propuesto por la IA: tabla contador para `COL-000001`, columna
  generada con índice único para la denominación, rutas y códigos HTTP, zona horaria
  `America/Lima`, nombres de las acciones del historial.
- Corregido por la constitución: el prompt ponía los puertos de salida en `application`; la
  constitución (Principio IV) los pone en `domain`, y prevalece.
- Aceptado: revisé el plan y acepto todas las propuestas de la IA: tabla contador para
  `COL-000001`, columna generada con índice único para la denominación, rutas y códigos HTTP
  (400, 401, 403, 404, 409, 422), zona horaria `America/Lima` y nombres de las acciones del
  historial. También acepto las correcciones posteriores: generación desde OpenAPI e
  idempotencia en la constitución v1.1.0, diagrama de estados en inglés y `application` sin
  Spring.

## 2026-12-05 · Corrección de clarify: editar en OBSERVADO

- Detectado por: el segundo revisor señaló que D11 hablaba de editar en OBSERVADO y FR-003 solo
  lo permitía en ELABORADO.
- Decidido por mí (D12 y D13): sí se edita en OBSERVADO, y esa edición deja una sola entrada en
  el historial (OBSERVADO → ELABORADO); editarla es corregirla y vuelve a ELABORADO (como el
  sistema real). Corregidos FR-003, FR-010, US2-CA06, la US1, la US2, el diagrama y el texto de D11.
- Aprendí: el segundo revisor propuso corregir el prompt, pero la regla correcta era la del
  negocio; la decisión final es de la dueña del producto.

## 2026-12-05 · Corrección de clarify: D2 frente a RN-04

- Detectado por: la segunda sesión de IA (segundo revisor), después del commit de clarify.
- Problema: D2 B (no comprobar la denominación al aprobar) permitía dos colores Activos con la
  misma denominación, lo que rompe RN-04 y el principio V de la constitución.
- Causa: la IA tomó D2 del código del sistema real, no de su documentación. La documentación
  dice que la denominación es única para registros vigentes; el código no lo cumple al aprobar
  (brecha de implementación, no regla de negocio).
- Corregido: D2 = A. RN-04 se comprueba al registrar, al editar y al aprobar; nuevo criterio
  US2-CA12.
- Aprendí: distinguir lo que el sistema real **hace** (código) de lo que **debe hacer**
  (documentación); y usar un segundo revisor encuentra contradicciones entre decisiones y reglas.

## 2026-12-05 · Enmienda de la constitución v1.0.1

- Problema: el principio V decía que ningún color entra al catálogo sin solicitud aprobada, sin
  excepción, pero la spec 001 define 16 colores iniciales sin solicitud (FR-017, D8).
  `/speckit-analyze` lo habría marcado como CRITICAL, porque la constitución prevalece.
- Corregido: enmienda PATCH (aclaración) que agrega la excepción de los datos iniciales en el
  principio V y en el Contexto, con su fila en el historial de enmiendas. El profesor también
  enmendó su constitución a v1.0.1.

## 2026-12-05 · Corrección de orden: prompt del CR-001

- Rechazado: la IA había subido el prompt del CR-001 (Change Request: rol Evaluador) junto con
  los prompts de specify (commit b16567f), adelantando una fase. El CR va al final, en su propia
  rama, después de cerrar la feature 001.
- Corregido: commit 68f5eff lo retira sin reescribir el historial; se volverá a agregar en la
  rama del CR.
- Aprendí: la IA tiende a adelantar artefactos; hay que seguir el orden de fases de Spec Kit y
  revisar qué entra en cada commit.

<!-- Plantilla para las siguientes entradas:

## AAAA-MM-DD · /speckit-<fase>

- Prompt: `docs/prompts/...`
- Aceptado: ...
- Corregido: ...
- Rechazado: ...
- Aprendí: ...
-->

## 2026-12-05 · /speckit-implement — Fase 1 (Setup) y Fase 2 (Fundacional)

- Prompt: `docs/prompts/features/001-registro-aprobacion-colores/06-implement.md`.
- Generado: proyecto Gradle de un solo módulo (wrapper Gradle 9.1.0 tomado del proyecto del
  profesor), generación de interfaces desde `api/openapi.yaml`, `Dockerfile`,
  `docker-compose.yml`, `.env.example`; dominio base (estados y transiciones, roles, grupos,
  `Actor`, historial, excepciones, puertos), migraciones `V1` (esquema) y `V2` (datos
  iniciales), identidad por cabeceras, errores RFC 9457, idempotencia, entidades JPA y contador
  sin huecos.
- Test-First: las pruebas T010–T016 se escribieron primero. Rojo 1: no compilaban (no existía el
  código). Rojo 2: `SeedDataIT` fallaba porque no existían las tablas. Verde: 43 pruebas.
- Desviaciones propuestas por la IA (pendientes de mi revisión): `ColorRequestRepositoryPort`,
  `ColorRepositoryPort` y sus adaptadores (parte de T020 y T026) necesitan el agregado
  `ColorRequest` y el `Color` de la US1, así que se dejan para la US1; `IdentityIT` usa un
  controlador de prueba; la base de datos no publica el puerto 3306 en el equipo (chocaba con un
  MySQL local); JaCoCo queda en 30,6 % hasta que las historias usen la persistencia.
- Aceptado: las fases 1 y 2 y sus desviaciones. Los dos puertos y sus adaptadores pasan a la
  US1 (T045 y T047, `tasks.md` ajustado); la cobertura del 80 % se comprueba al cerrar la US1,
  sin agregar pruebas fuera de `tasks.md`.

## 2026-12-05 · /speckit-implement — Fase 3 (US1: registrar, editar, verificar y eliminar)

- Generado: prueba de contrato (`@WebMvcTest`), pruebas de dominio (reglas de valor por grupo,
  color padre, denominación, agregado), de casos de uso (con dobles en memoria) y de integración
  contra MySQL; luego `ColorName`, `ProposedColor`, `Color`, `ColorValueRule` (una por grupo),
  `ParentRule`, el agregado `ColorRequest`, los 4 casos de uso con sus servicios, los adaptadores
  de solicitudes y colores, el controlador y su mapeador.
- Test-First: Rojo (las pruebas no compilaban: 200 errores) → Verde: 167 pruebas;
  `./gradlew check` en verde con 91,5 % de cobertura. Quickstart pasos 2 y 3 y casos límite
  probados con `docker compose up`.
- Ajustes propuestos por la IA (pendientes de mi revisión): `skipDefaultInterface=false` como el
  profesor (las operaciones de US2 y US3 responden 501 hasta implementarse); fechas de la API en
  la zona de Lima; `SeedDataIT` ahora comprueba que los contadores no tienen huecos (antes
  esperaba 1 y fallaba al compartir la base); `search`, `findChildren` y `save` de colores se
  dejan para la US2 y la US3, que los usan.
- Aceptado: la US1 completa y los cuatro ajustes propuestos.

## 2026-12-05 · /speckit-implement — Fase 4 (US2: aprobar, observar, rechazar y corregir)

- Diferencia encontrada antes de programar: el contrato limitaba el comentario con
  `maxLength: 1000` (respuesta 400), pero el data-model, T055 y el quickstart esperan 422
  `COMMENT_TOO_LONG` con `rule: RN-08`. Decidí quitar el `maxLength` del contrato; el límite lo
  valida el dominio.
- Generado: prueba de contrato de la US2, pruebas del agregado (aprobar, observar, rechazar,
  corregir), de casos de uso y de integración con MySQL (aprobación, observación y rechazo,
  corrección, aprobaciones simultáneas, idempotencia en todos los POST e integridad del
  catálogo); luego `approve`, `returnWithComment` y `reject` en `ColorRequest`, los tres casos de
  uso con sus servicios, el guardado del color y las tres operaciones del controlador.
- Test-First: Rojo (82 errores de compilación) → Verde: 219 pruebas; `./gradlew check` en verde
  con 95,8 % de cobertura. Quickstart paso 4 (aprobar → `COL-000001`) y casos límite probados
  con `docker compose up`.
- Ajustes propuestos por la IA (pendientes de mi revisión): la violación del índice único
  `active_name` se traduce en el adaptador de colores, no en el servicio, porque `application`
  no usa Spring; las pruebas de integración comprueban códigos consecutivos en lugar de
  `COL-000001` exacto, porque comparten la base; un cuerpo sin el campo `comment` responde 400
  `REQUIRED_FIELD` como manda el contrato; `SeedDataIT` cuenta solo los datos iniciales.
- Aceptado: la US2 completa y los cuatro ajustes propuestos.

## 2026-12-05 · /speckit-implement — Fase 5 (US3: consultar el catálogo y el historial)

- Generado: prueba de contrato de las consultas, pruebas de casos de uso (con dobles en memoria)
  y de integración con MySQL (filtros del catálogo, detalle con hijos, solicitudes por estado,
  historial completo y rendimiento con 1000 colores); luego `ResultPage`, `ColorFilter`,
  `RequestFilter`, `ColorDetail`, los cinco casos de uso con sus servicios, las búsquedas
  paginadas de los adaptadores, `ColorController` y las tres consultas del controlador de
  solicitudes.
- Test-First: Rojo (148 errores de compilación) → Verde: 256 pruebas; `./gradlew check` en verde
  con 96,7 % de cobertura. Quickstart pasos 1, 5 y 6 probados con `docker compose up`.
- Ajustes propuestos por la IA (pendientes de mi revisión): `page` o `size` fuera de rango
  responden 400 `REQUIRED_FIELD`, como los demás datos no válidos; a igual fecha de aprobación el
  catálogo ordena por código ascendente, y a igual fecha de registro las solicitudes por número
  descendente; la prueba de rendimiento carga los 1000 colores en una transacción que se deshace
  al terminar; el mensaje de D30 lo arma `ResultPage` en el dominio.
- Aceptado: la US3 completa y los cinco ajustes propuestos. Queda para el Pulido revisar por qué,
  en una corrida, el número de dos solicitudes no siguió el orden de su fecha de registro.

## 2026-12-05 · /speckit-implement — Fase 6 (Pulido)

- Generado: colección y entorno de Postman (`docs/postman/`) con el recorrido de la demo y los
  casos límite del quickstart, `docs/glossary.md` verificado contra el código y el README con
  requisitos, cómo ejecutar y el recorrido de la demo.
- Validación: `./gradlew check` en verde (256 pruebas, 96,7 % de cobertura); Newman 16/16 con la
  base limpia y al repetirla sobre la base usada; todos los comandos del quickstart ejecutados tal
  como están escritos.
- Corregido por la IA en la colección: el paso 1 contaba todos los colores BASICO y fallaba al
  repetirla; ahora comprueba los 12 iniciales. La colección trae `baseUrl` para que el comando del
  quickstart funcione sin el entorno.
- Investigado (pendiente de la US3): el número de dos solicitudes no siguió el orden de su fecha
  de registro porque el reloj del sistema (WSL2) retrocedió cerca de un segundo entre dos clases
  de prueba. No es un error de la aplicación; el número sí refleja el orden real.
- Diferencias con el glosario de la constitución: «Comentario» es el campo `comment` (no una
  clase `Comment`) e «Historial» es `ColorRequest.history()` con `HistoryEntry` (no una clase
  `RequestHistory`); quedan explicadas en la columna Notas, como en el glosario del profesor.
- Aceptado: el Pulido completo, el ajuste del quickstart (el health responde `"status":"UP"`
  junto con `groups`) y las notas del glosario sobre `comment` y `HistoryEntry`.


## 2026-12-05 · /speckit-converge — feature 001

- Revisado contra el código: 18 FR, SC-002 a SC-006, RN-01 a RN-12, los 32 criterios de
  aceptación (cada uno con su prueba), las decisiones del plan y los principios de la
  constitución.
- Hallazgo único (F1, CRITICAL): una ruta inexistente (404), un método no soportado (405), un
  tipo de contenido no soportado (415) y un error inesperado (500) responden con el formato por
  defecto de Spring y en inglés, no en Problem Details en español (Constitución II, FR-018). Se
  agregó la tarea T081 en la fase 7 (Convergence) de `tasks.md`.
- Aceptado: el hallazgo F1 y la tarea T081 en la fase 7 (Convergence).

## 2026-12-05 · /speckit-implement — Fase 7 (Convergence): T081

- Decisión mía: un código por caso: `ROUTE_NOT_FOUND` (404), `METHOD_NOT_ALLOWED` (405),
  `UNSUPPORTED_MEDIA_TYPE` (415) e `INTERNAL_ERROR` (500). Se agregaron al catálogo de errores de
  `data-model.md` §7.
- Rojo → verde: `GenericErrorsContractTest` (4 pruebas) falló primero; luego se agregaron los
  manejadores en `ProblemDetailsHandler`. El 500 se registra en el log y no muestra detalles
  internos.
- Los demás errores de Spring con estado 4xx propio (por ejemplo el 406 por un `Accept` no
  soportado) conservan su estado y salen en Problem Details con `MALFORMED_REQUEST`.
- `./gradlew check` en verde: 260 pruebas, cobertura de líneas 96,3 %. Newman 16/16. Probado con
  `docker compose`.
- Aceptado: T081 con los cuatro códigos nuevos; el 406 y los demás 4xx de Spring quedan con
  `MALFORMED_REQUEST`.

## 2026-12-05 · /speckit-converge (segunda vez) — feature 001

- Resultado: ✅ Converged. Las 81 tareas están [x] y T081 se cumple: con `docker compose`, los
  errores 404, 405 y 415 responden en Problem Details, en español y con su código. No hay
  hallazgos nuevos y `tasks.md` no cambió.
- Aceptado: el resultado ✅ Converged.

## 2026-12-05 · Cierre de la feature 001: CHANGELOG

- Borrador de `CHANGELOG.md` con el formato del profesor (Keep a Changelog), con la versión
  `[0.1.0]` en lugar de `[Unreleased]` porque esta feature se etiqueta. README: 260 pruebas.
- Corrección propia antes de mostrarlo: el borrador decía «nadie aprueba lo que registró», pero
  RN-07 y D17 permiten que un usuario con los dos roles decida sobre sus solicitudes; se
  reescribió según RN-06 y RN-07.
- Aceptado: el CHANGELOG `[0.1.0]` con la corrección de RN-07, y el README con 260 pruebas.

## 2026-12-05 · CR-001 (validación del Evaluador) — pasos 1 y 2: constitución y especificación

- Rama `cr/001-validacion-evaluador` desde `main` (v0.1.0), con el mismo formato de nombre que
  la rama del CR del profesor (`cr/001-nivel-gerente-general`). Recuperé el prompt del CR en
  `docs/prompts/change-requests/` desde la copia guardada, que es idéntica a la versión
  retirada.
- Paso 1 (constitución): sin impacto en la v1.1.0, porque el contexto permite agregar roles y
  estados entre VERIFICADO y la decisión del Aprobador.
- Paso 2 (spec viva, como el profesor): edité `specs/001-.../spec.md` sin renumerar nada. Lo
  nuevo lleva «(CR-001)» (FR-019, RN-13, SC-007, US2-CA13 a CA20) y lo cambiado lleva
  «(modificado por CR-001)» (RN-07, RN-08, FR-007 a FR-009, FR-015, SC-001, US2-CA01 a CA05,
  CA08, CA09 y CA12). Agregué una subsección «CR-001» en Clarifications y la línea de estado
  dice que la spec fue enmendada.
- No usé `/speckit-specify` tal cual porque crearía una carpeta de feature nueva; el profesor
  también editó la spec existente.
- Decisiones mías sobre los 3 puntos abiertos: las VERIFICADO anteriores al cambio también pasan
  por el Evaluador (el profesor, en su CR, dejó las reglas anteriores para los pedidos ya
  enviados); un mismo usuario actúa según sus roles, como D17; al validar no se comprueba la
  denominación única, que se comprueba otra vez al aprobar.
- Aceptado: el delta del CR-001 en la spec 001 con las 3 decisiones.

## 2026-12-05 · CR-001 — paso 3: /speckit-clarify

- Revisé solo lo que cambió con el CR. Resultado: «No critical ambiguities detected worth formal
  clarification»; las 3 dudas que tenía el CR ya se resolvieron en la especificación.
- Sin cambios en la spec. El checklist de calidad de la 001 sigue en 16/16.
- Aceptado: sin preguntas; se sigue con el plan.

## 2026-12-05 · CR-001 — paso 4: plan

- Seguí el formato del commit de plan del CR del profesor: la revisión del CR en `plan.md`, la
  constitución evaluada de nuevo, decisiones R-xx en `research.md`, `data-model.md`, el contrato
  1.1.0, `contracts/README.md` y `quickstart.md`. Lo adapté sin rediseñar nada.
- Decisiones técnicas propuestas: R-16 (enums y rol exigido según el estado; observar y rechazar
  se reutilizan), R-17 (sin migración: las columnas son VARCHAR sin CHECK), R-18 (contrato 1.1.0
  compatible en `/api/v1` con `validateColorRequest`), R-19 (sin códigos de error nuevos), R-20
  (pruebas de regresión y helper de validar).
- Análisis de impacto al final de `plan.md`: qué cambia, qué no, datos existentes y reversión.
- `./gradlew check` en verde con el contrato 1.1.0. Mientras no se implemente el CR, la
  operación nueva usa la implementación por defecto del código generado y responde 501.
- Aceptado: el plan del CR-001 con R-16 a R-20 y el contrato 1.1.0.

## 2026-12-05 · CR-001 — paso 5: /speckit-checklist

- Agregué al checklist `catalogo.md` la sección 7 «CR-001» (CHK041 a CHK055), con las dimensiones
  del paso 5 del flujo de CR: completitud del delta, claridad, consistencia, datos existentes,
  compatibilidad, regresión y criterios medibles. Los 40 ítems de la 001 no se tocaron.
- Mi pre-evaluación: 11/15. Fallaron CHK041, CHK042, CHK050 y CHK051 por marcas faltantes, la
  bandeja de US3 sin actualizar, una coma faltante en FR-015 y la falta de una lista de «lo que
  no cambia» en la spec.
- Correcciones aprobadas y aplicadas en la spec, sin reglas nuevas: marcas en US2-CA06 y FR-011,
  US3 y US3-CA06 con la bandeja del Evaluador y del Aprobador, la coma de FR-015 y el párrafo
  «Lo que no cambia con el CR-001».
- Evaluación 2: 15/15.
- Aceptado: los 15 ítems marcados [x] y las 3 correcciones.

## 2026-12-05 · CR-001 — paso 6: tareas

- Agregué al final de `tasks.md` de la 001 la «Phase 8: CR-001», con T082 a T103 y cinco
  bloques: fundacional, dominio, caso de uso y API, integración y regresión, y pulido y cierre.
  Igual que el profesor (Phase 13, T213–T246), no regeneré el archivo: correr `/speckit-tasks`
  tal cual habría perdido T001–T081.
- Primera tarea: línea base de regresión (T082). Test-first: cada prueba antes de su código, con
  el ROJO esperado. Las pruebas que cambian lo hacen solo por un escenario «modificado por
  CR-001» (R-20). Al final, una tabla de trazabilidad del CR.
- Aceptado: la Phase 8 con T082 a T103.

## 2026-12-05 · CR-001 — paso 7: /speckit-analyze

- Analicé solo el CR (Phase 8). Resultado: 0 CRITICAL, 0 HIGH, 2 MEDIUM y 3 LOW; cobertura del
  100 % (11 requisitos del CR, 22 tareas).
- Correcciones aprobadas y aplicadas, como en el commit de análisis del CR del profesor:
  - I1: el caso «Rol equivocado» del quickstart ahora dice que se aprueba una solicitud
    VALIDATED, porque con R-19 una VERIFIED responde 409.
  - U1: `validate` agregado a las operaciones de `ColorRequest` en `data-model.md` §2.1.
  - A1: T082 corre la línea base en la rama del CR, antes de T083.
- C1 (el motivo del rechazo en US2-CA17) y T1 (el glosario base de la constitución) quedan sin
  cambios, con su justificación.
- Aceptado: las correcciones de I1, U1 y A1.

## 2026-12-05 · CR-001 — paso 8: /speckit-implement (T082 a T098)

- T082, línea base: 260 pruebas en verde, con cobertura de 96,3 % en líneas y 88,9 % en ramas.
- Test-first, con el ROJO de cada prueba visto antes de su código:
  - T083: no compila (falta `VALIDATED`).
  - T086 y T089: no compilan (faltan `validate` y el servicio).
  - T092: responde 501.
- Código:
  - T084: `Role.EVALUATOR`, `RequestStatus.VALIDATED`, `HistoryAction.VALIDATED` y la tabla de
    transiciones.
  - T088: `ColorRequest.validate` y el rol según el estado de origen; primero la transición
    (409) y después el rol (403).
  - T091: `ValidateColorRequestService`.
  - T093: `validateColorRequest` en el controlador.
  - Sin migración.
- Desvíos respecto de las tareas (anotados en `tasks.md`):
  - El checkpoint 8.1 no pudo quedar en verde, porque 23 pruebas aprueban desde `VERIFIED`.
    Por eso un solo commit para T082 a T098.
  - Dos pruebas no listadas cambian: `ActorTest` y `ColorRequestsUS2ContractTest`.
  - T085 usa el controlador de prueba de `IdentityIT`.
- Resultado: 296 pruebas en verde (36 nuevas), con cobertura de 96,4 % en líneas y 89,1 % en
  ramas.
- Aceptado: T082 a T098 y los desvíos anotados, en un solo commit.

## 2026-12-05 · CR-001 — paso 8: /speckit-implement (T099 a T103, pulido y cierre)

- T099, Postman: paso «3b. Validar» en la demo y en la preparación de los casos del Aprobador.
  Dos casos nuevos: aprobar sin validar (409) y validar con otro rol (403 RN-13). Newman: 22/22.
- T100: el glosario incluye el Evaluador, VALIDADO y la acción `VALIDATED`. El README incluye el
  flujo, los roles y el paso 3b.
- T101, quickstart con `docker compose` y la base limpia: todos los pasos y casos límite salen
  como se espera. Mi primer intento falló por usar zsh; lo corrí con bash.
- T102: CHANGELOG `[0.2.0]` con «Changed — CR-001». El tag `v0.2.0` se crea al integrar a `main`.
- T103, regresión: 296 pruebas en verde contra 260 de la línea base, con cobertura de 96,4 %.
- Aceptado: T099 a T103.

## 2026-12-05 · CR-001 — paso 9: /speckit-converge e implementación de la Phase 9

- Converge: 0 CRITICAL, 0 HIGH, 0 MEDIUM y 2 LOW, ambos `partial`. F1: Javadoc de los puertos
  de aprobar, observar y rechazar con el flujo anterior. F2: faltaba la prueba del Evaluador
  observando o rechazando una ELABORADO (US2-CA17). Agregué la Phase 9 con T104 y T105, sin
  tocar nada más.
- T104: Javadoc actualizado. T105: prueba nueva, que pasa sin cambiar código.
- `check` en verde: 297 pruebas. Al volver a revisar el converge, no quedan brechas.
- Aceptado: T104 y T105; el CR-001 queda cerrado.

## 2026-12-05 · Presentación — guion de la demo

- Propuse `docs/guion-demo.md`: preparación previa, recorrido de 4 minutos con tiempos y lo que
  se dice en cada paso, qué hacer si algo falla y la lista de capturas para el plan B. Sigue las
  indicaciones del profesor: demo con Postman, un caso límite y las pruebas en verde con ArchUnit.
- Cambio respecto del quickstart: el momento del CR-001 se muestra intentando aprobar antes de
  validar (409), y después se valida y se aprueba. Probé con la app arriba las respuestas 409 y
  422 que aparecen en el guion.
- Corrección mía: había dicho que la colección fallaba si se corría dos veces. No es así: cada
  corrida usa una «Turquesa» con un sufijo distinto.
- Aceptado: el guion de la demo de 4 minutos, con el plan B.

## 2026-12-05 · Presentación — diapositivas con notas del orador

- Propuse `docs/presentacion/catalogo-colores-presentacion.pptx`: 14 diapositivas para los
  12 minutos (problema, flujo de Spec Kit, constitución, especificación, clarificaciones, plan,
  demo, pruebas, trazabilidad, CR-001, uso de IA, lecciones y cierre) y un anexo con los criterios
  de las dos rúbricas del curso (sesión 09 y paso 10) y 3 diapositivas de plan B.
- Cada diapositiva tiene en las notas del orador el texto que puedo decir y su tiempo. La demo
  sigue `docs/guion-demo.md`.
- Las cifras se tomaron del repositorio, no de memoria: 297 pruebas por capa (`./gradlew test`),
  44 commits y los ejemplos de corrección de la IA, contrastados con esta bitácora.
- El plan B usa respuestas reales de la API, tomadas con la base limpia; se pueden reemplazar por
  las capturas de Postman del ensayo.
- Corrección mía: el primer borrador decía que la IA escribió en el CHANGELOG «nadie aprueba lo
  que registró». Ese error lo corregí yo antes de mostrarlo, así que no era un ejemplo válido de
  corrección a la IA. Lo cambié por el flujo BORRADOR → ENVIADA, que sí está en la bitácora.
- Aceptado: la presentación con notas del orador y el anexo de criterios y plan B.

## 2026-12-05 · Presentación — hoja de preguntas y respuestas

- Completé todos los ⏳ COMPLETAR de mi hoja de preguntas (fuera de este repositorio, en la
  carpeta del curso) con datos tomados del repositorio: spec, research, tasks, informe de analyze,
  pruebas y esta bitácora. Agregué 4 preguntas sobre el CR-001, de la guía del paso 10.
- Dato honesto que dejé en la hoja: hice un commit por fase (prueba y código juntos); la
  evidencia de Test-First es el ROJO registrado en esta bitácora y el orden de `tasks.md`.
- Aceptado: la hoja de preguntas completa, con las 4 preguntas del CR-001.

## 2026-12-05 · Presentación — comandos para copiar y notas sin `mvn`

- Corregido a pedido mío: dos notas del orador nombraban `mvn verify`, que no existe en este
  proyecto (usa Gradle, R-01). Ahora dicen solo `./gradlew check`.
- Propuse `docs/comandos-demo.md`, con todos los comandos en el orden de la presentación:
  preparación, inicio de la demo, ArchUnit, `./gradlew check`, Newman, el plan B con `curl`,
  la trazabilidad en vivo y el cierre. El guion lo enlaza. Probé el plan B con la base limpia:
  12 Básicos, DRAFTED, VERIFIED, 409, VALIDATED, COL-000001, 4 entradas de historial y 422 RN-04.
- Aceptado: `docs/comandos-demo.md` y las notas del orador solo con `./gradlew check`.

## 2026-12-05 · Presentación — diapositiva 2: problema y solución

- Corregido a pedido mío: el título decía «El problema», pero la diapositiva mostraba el flujo
  que lo resuelve. Ahora tiene dos columnas: el problema, con las 4 causas de la sección
  «Contexto y problema» de `spec.md`, y la solución, con el flujo y quién hace cada paso.
- Corregido a pedido mío: «La demo es la API REST con Postman» estaba en la tarjeta «Fuera de
  alcance» y se leía como si Postman no se hubiera hecho. Ahora dice que, sin pantallas, el
  sistema se usa por su API REST y por eso la demo es con Postman. Ajusté las notas del orador.
- Aceptado: la diapositiva 2 con el problema y la solución, y Postman fuera de «Fuera de alcance».

## 2026-12-05 · Presentación — diapositiva 3: el flujo del CR-001

- Corregido a pedido mío: el CR-001 solo aparecía como una línea de texto bajo el flujo. Ahora
  tiene su propia fila de fases (de specify a converge; la constitución no cambió con el CR),
  con la rama, los 8 commits y el merge con el tag v0.2.0. Agregué el commit del merge a la
  lista y cambié «44 commits en main» por «44 commits hasta v0.2.0», porque main ya tiene más
  commits de documentación.
- Aceptado: la fila del CR-001 en la diapositiva 3, el commit del merge y «44 commits hasta v0.2.0».

## 2026-12-05 · Presentación — notas de la diapositiva 4: las enmiendas

- Corregido a pedido mío: la nota decía que la v1.1.0 «fue la que más me costó», sin explicar
  ninguna enmienda (y esa valoración la había puesto la IA, no yo). Ahora explica las dos, con
  los datos del historial de enmiendas de la constitución: la 1.0.1 (PATCH, excepción de los 16
  colores iniciales en el principio V) y la 1.1.0 (MINOR, interfaces generadas desde OpenAPI e
  `Idempotency-Key` en el principio II, para que rijan también en la 002 y en los CR).
- Aceptado: las notas de la diapositiva 4 con las dos enmiendas explicadas.

## 2026-12-05 · Presentación — revisión de datos y consistencia con el guion

- Contrasté las cifras de las diapositivas con el repositorio: 105 tareas en [x], 19 FR, 13 RN,
  7 SC, 38 clarificaciones, 0 NEEDS CLARIFICATION, checklists 16/16 y 55/55, 20 decisiones de
  research, 8 principios, 44 commits hasta v0.2.0, línea base 260 → 297 y 23 clases sin cambios
  (T103). Coinciden.
- Corregido: la diapositiva 11 tomaba el impacto de la tabla del plan, que quedó atrás de la
  spec. Ahora sigue las marcas de la spec: modificados RN-07, RN-08, FR-007 a FR-009, FR-011,
  FR-015, SC-001, US2-CA01 a CA06, CA08, CA09, CA12 y US3-CA06.
- Corregido: «36 entradas» de la bitácora (diapositivas 12 y anexo) pasa a «más de 40».
- Consistencia con el guion: las notas de la demo ahora dicen la cifra de 297 pruebas en el paso
  de ArchUnit y el cierre de 3:45, como el guion; el guion prepara la base con `--build`, como
  `docs/comandos-demo.md`; la diapositiva 10 usa el mismo `grep` de RN-13 que los comandos.
- Pendiente de mi decisión: la tabla «Análisis de impacto del CR-001» de `plan.md` no lista
  FR-011, US2-CA06 ni US3-CA06, que la spec marca como modificados.
- Aceptado: las correcciones de las diapositivas 8, 10, 11, 12 y el anexo, y el guion con `--build`. La tabla de impacto del plan queda como está: la spec es la fuente de verdad.

## 2026-12-05 · Presentación — contraste con lo que pide el profesor

- Contrasté la PPT con la clase S09 (29/11) y la guía del paso 10. Cumple problema, principios
  verificables, spec y decisiones, R-01 con alternativas, demo, trazabilidad, CR y lecciones.
- Corregido: el profesor pidió decir qué principios había, cuál agregué y cuál me costó. Las
  notas de la diapositiva 4 ahora lo dicen, según esta bitácora: del curso API-First,
  Test-First, Auditoría y Simplicidad; hexagonal del S05; agregados Especificación como fuente
  de verdad, Integridad del catálogo y SOLID. El que más me costó lo elegí yo: el V.
- Agregado al guion: tener abiertos en VS Code spec, plan, tasks (matrices), el informe de
  analyze y el documento del CR-001, como pide el paso 10.
- Pendiente de mi decisión: el plan B tiene respuestas de la API en texto, sin capturas de
  Postman ni video; el bloque del plan dura 1:30 en lugar de 2′.
- Aceptado: las notas de la diapositiva 4 con los principios del curso, los agregados y el V como el que más me costó; el guion con los archivos abiertos en VS Code.

## 2026-12-05 · Presentación — pasada de diseño

- A pedido mío, mejoras de diseño en todo el deck, sin cambiar datos ni notas: portada con el
  título a la izquierda y un muestrario de los colores del catálogo; títulos alineados a la
  izquierda, como el contenido; letra más grande en las tarjetas (se leía chica en Zoom y
  dejaba espacio vacío); margen interno en la lista de principios; código más legible en el
  plan B.
- Mis ediciones hechas en PowerPoint (mi nombre en la portada y notas de las diapositivas 1,
  2 y 3) se pasaron al generador para no perderlas.
- Agregado a pedido mío: los escenarios de aceptación (CA) por historia, contados en la spec:
  41 en total (US1 14, US2 20 con 8 del CR-001, US3 7), en la diapositiva 5, sus notas y el anexo.
- Corregido a pedido mío: no quedaba claro cuál era la feature 001 y cuál la 002. Ahora cada una
  aparece con número, nombre y estado: alcance (diapositiva 2), una tercera fila «Feature 002»
  en el flujo (specify y clarify; el resto pendiente), el título de la spec (diapositiva 5), el
  cierre y el anexo. Datos de la 002 tomados de su rama: 3 historias, 22 escenarios, clarify sin
  pendientes. Sigue lo que pidió el profesor: una feature terminada y otra en proceso.
- Diapositiva 2, a pedido mío: rótulos cortos para las 4 causas del problema (Sin estándar,
  Valores inválidos, Sin jerarquía, Sin control ni rastro). El título se volvió a «El problema y
  cómo lo resuelve el catálogo», porque el paso 10 llama «Problema» a este bloque. Se mantienen
  los actores y el alcance, que pide el paso 10.
- Corregido a pedido mío (diapositiva 4): «3 que se verifican solos» exageraba (el ROJO de
  Test-First queda en la bitácora, no lo verifica una herramienta). Ahora dice «3 clave y cómo se
  verifican», como pide el paso 10, y cada principio muestra su «Forma de verificación» de la
  constitución. La tarjeta «Versionada» parecía un principio más: las enmiendas pasan a una línea
  de tiempo aparte (v1.0.0 → v1.0.1 PATCH → v1.1.0 MINOR).
- Agregado a pedido mío: versión oscura de todo el deck,
  `docs/presentacion/catalogo-colores-presentacion-dark.pptx`, generada desde el mismo código
  que la clara (mismo texto y mismas notas; solo cambian la paleta y los fondos).
- Diapositiva 12, a pedido mío: una de las cuatro correcciones a la IA se cambió por «Reglas en
  la constitución» (reglas del negocio movidas a la spec), que se relaciona con el principio V.
- Diapositiva 4: los tres principios clave de la lista llevan el color de su tarjeta.
- Diapositiva 3, a pedido mío (idea tomada de la presentación de un compañero): un número por
  fase bajo su flecha, todos sacados del repo (8 principios, 41 CA, 38 decisiones de clarify,
  20 decisiones R-01 a R-20, checklist 71/71, 105 tareas, 0 CRITICAL pendientes, 297 pruebas y
  3 brechas cerradas en converge: T081, T104 y T105). Debajo, en grande, lo que deja cada fase
  (artefacto, prompt, commit con el ID de tarea y entrada en la bitácora) y el resumen de git
  (44 commits y tags v0.1.0 y v0.2.0; se quitó «105 tareas» porque se repetía con la tarjeta).
  A pedido mío, cada tarjeta muestra en pequeño lo que aportó el CR-001 (8 CA, 7 decisiones,
  R-16 a R-20, CHK041 a CHK055, T082 a T105, 0 CRITICAL, 260 → 297 pruebas, T104 y T105) y la
  constitución sus 2 enmiendas (v1.0.1 y v1.1.0).
- Diapositiva 2, a pedido mío: la solución no mostraba cómo se resolvían los problemas 1 a 3.
  Ahora cada problema tiene su solución en la misma fila (grupo de color, RN-01, RN-02 y RN-03,
  aprobación por roles e historial) y el flujo queda en una línea con flechas. OBSERVADO y
  RECHAZADO pasan a las notas.
- Notas de la diapositiva 2, a pedido mío: el problema también se cuenta en cuatro puntos
  numerados, igual que la solución; se corrigió la puntuación («negocio;» y «0,120,0,0.;»).
- Corregido a pedido mío (diapositiva 2): el CR-001 no va en el alcance, porque el alcance se
  definió al inicio y el Evaluador llegó después. El alcance queda con la feature 001, la 002 en
  proceso y los actores iniciales (Creador y Aprobador), que pide el paso 10.
- Diapositiva 6, a pedido mío: la cuarta tarjeta no es una decisión (D) sino la forma de trabajar
  el clarify; ahora se distingue con fondo de color y el título «Cómo trabajé el clarify».
- Corregido a pedido mío (diapositiva 2 y notas): el ejemplo «Pantone 286 C» es un azul, no un
  rojo; se cambió por «rojo Pantone 485 C». La misma frase está en la spec (línea 22).
- Corregido a pedido mío (diapositiva 2): «opcional en los demás» no era exacto según RN-02;
  ahora dice que Hexadecimal exige color padre, Básico y Excepción no lo llevan y el resto es
  opcional (con advertencia, en las notas).
- Decisión mía: en el repositorio queda solo la versión oscura
  (`docs/presentacion/catalogo-colores-presentacion-dark.pptx`); la clara se retira. La versión
  que se sube incluye mis ediciones hechas en PowerPoint (títulos «Specify:» y «Clarify:», notas
  de las diapositivas 2 y 4, «Denominación repetida» en la demo y «Gracias» en el cierre).
- Aceptado: la presentación en versión oscura, con mis ediciones, para la sustentación del
  2026-12-06.
