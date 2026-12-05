# Research: Registro y aprobación de colores del bien (Fase 0)

**Feature**: `001-registro-aprobacion-colores` | **Fecha**: 2026-12-05
**Entrada**: `docs/prompts/features/001-registro-aprobacion-colores/03-plan.md`, `spec.md`
(clarificada, D1–D31) y constitución v1.1.0.

Formato de cada decisión: **Decisión / Razón / Alternativas**. Las decisiones marcadas
«decisión de Anita» las tomó la dueña del producto (P1–P5 del prompt); la IA solo las documenta.

---

## R-01. Estructura del proyecto: hexagonal en un solo módulo

- **Decisión**: Un solo proyecto Gradle (Kotlin DSL, Gradle Wrapper) con paquete raíz
  `pe.sdd.colorcatalog` (decisión de Anita, P3) y capas por paquete: `domain`, `application`,
  `infrastructure` (`rest`, `persistence`, `config`). Los **puertos de salida viven en
  `domain.port`** y los **puertos de entrada** (un caso de uso por operación) en
  `application.usecase`. **`application` tampoco depende de Spring**: las transacciones usan
  `jakarta.transaction.Transactional` (estándar de Jakarta EE, que Spring respeta), sin
  `@Service`; los casos de uso se crean como beans en `infrastructure.config`.
- **Razón**: Principio IV de la constitución («`domain`: reglas, agregados, objetos de valor y
  puertos de salida»; «`application`: casos de uso, uno por operación»). El prompt proponía los
  puertos de salida en `application`; prevalece la constitución. Lo de Spring sigue al profesor
  (clase del 22/11: poner anotaciones de Spring en `application` «rompe la flecha» de
  dependencias; su `OrderService` usa `jakarta.transaction.Transactional`).
- **Alternativas**: multi-módulo como el profesor (`:domain`, `:application`, `:adapters:*`) —
  rechazada por la constitución (complejidad sin valor en una prueba de concepto); capas
  simples sin puertos — rechazada: no permite probar el dominio sin Spring ni verificar la
  regla de dependencias con ArchUnit.

## R-02. Versiones del stack

- **Decisión**: Java 25 (toolchain fijada), Spring Boot 4.0.x (Web MVC, Data JPA, Validation,
  Actuator), MySQL 8.4 (imagen `mysql:8.4`, LTS), Flyway 11.x con `ddl-auto=validate`, Gradle
  Version Catalog (`gradle/libs.versions.toml`). Versiones de referencia (las del proyecto del
  profesor, que compila con Java 25 y Spring Boot 4): Spring Boot 4.0.9, openapi-generator
  7.14.0, Flyway 11.14.1, Testcontainers 2.0.5, ArchUnit 1.5.1, JaCoCo 0.8.16.
- **Razón**: stack obligatorio de la constitución. `mysql:8.4` es la versión LTS de MySQL 8 y
  queda fija (no el tag flotante `mysql:8`) para que la demo y Testcontainers usen la misma.
- **Alternativas**: PostgreSQL 16 (profesor) — rechazada: la constitución fija MySQL 8, base
  liviana recomendada en clase; Spring Boot 3.5 — rechazada: la constitución fija 4.x.

## R-03. Contrato API-First y generación de código

- **Decisión** (decisión de Anita, P2, como el profesor): contrato OpenAPI 3.1 en
  `api/openapi.yaml`, escrito y revisado antes del código. El plugin `org.openapi.generator`
  (generador `spring`) genera interfaces y DTOs en `build/generated/openapi` (no versionado)
  con `interfaceOnly=true`, `useSpringBoot3=true`, `useJakartaEe=true`,
  `useBeanValidation=true`, `openApiNullable=false`, `documentationProvider=none`,
  `useTags=true`. `compileJava` depende de `openApiGenerate`; `openApiValidate` corre en
  `check`. Los controladores de `infrastructure.rest` implementan las interfaces generadas.
- **Compatibilidad con Spring Boot 4**: el generador no tiene una opción específica para
  Spring Boot 4; con `interfaceOnly=true` solo produce interfaces con anotaciones de Spring Web y
  Jakarta Validation, que Spring Framework 7 mantiene. Es la misma configuración que usa el
  proyecto del profesor con Spring Boot 4.0.9 y openapi-generator 7.14.0. El código generado no
  cumple `-Werror`: se compila con advertencias visibles. **Riesgo**: si una versión nueva
  del generador rompe la compilación, se fija la 7.14.0.
- **Razón**: Principio II (API-First, constitución v1.1.0, que lo exige desde la decisión P2): el
  contrato manda y el compilador obliga a que los controladores lo cumplan. La colección Postman se deriva del mismo contrato.
- **Alternativas**: controladores escritos a mano contra el contrato — más simple (Principio
  VII), pero el contrato y el código pueden divergir sin que nada falle; rechazada por decisión
  de Anita. springdoc (code-first) — rechazada: invierte el sentido contrato → código.

## R-04. Identidad del usuario

- **Decisión** (decisión de Anita, P1): cabeceras **`X-Usuario`** (identificador del usuario) y
  **`X-Rol`** (`CREATOR` o `APPROVER`, según el glosario de la constitución) en cada petición.
  Un adaptador de `infrastructure.rest` las convierte en un objeto `Actor(userId, role)` que
  recibe cada caso de uso. Si falta alguna o el rol no es válido → **401** con código
  `IDENTITY_MISSING`. Los permisos (RN-06 pertenencia, RN-07 rol) los decide el **dominio**.
- **Razón**: la constitución deja la seguridad fuera de alcance y dice que los usuarios «ya
  existen y están autenticados; sus roles se gestionan fuera del sistema». Las cabeceras simulan
  la identidad que entregaría ese sistema externo (por ejemplo, una pasarela de API). Es lo más
  simple para la demo con Postman.
- **Riesgo aceptado**: el cliente puede falsificar las cabeceras. Aceptable en una prueba de
  concepto sin seguridad; en producción, la pasarela o un JWT las reemplazaría sin tocar el
  dominio (solo cambia el adaptador).
- **Nombres**: las cabeceras están en español por decisión de Anita, aunque la API va en inglés
  (Principio VII); los valores del rol sí siguen el glosario (`CREATOR`, `APPROVER`).
- **Alternativas**: B) JWT con OAuth2 Resource Server (profesor) — rechazada: agrega Spring
  Security y emisión de tokens, que la constitución deja fuera de alcance; C) usuarios fijos en la
  configuración — rechazada: igual de insegura que A y menos flexible para la demo.

## R-05. Idempotencia

- **Decisión** (decisión de Anita, P4, como el profesor): cabecera **`Idempotency-Key`**
  (obligatoria, 1–100 caracteres) en todos los `POST` que crean o cambian de estado una
  solicitud: registrar, verificar, aprobar, observar, rechazar y eliminar. Un servicio de
  `application` (`IdempotentExecution`) consulta el puerto `IdempotencyPort` y guarda
  `(usuario, operación, clave) → (huella SHA-256 del cuerpo, estado HTTP, cuerpo de respuesta)`
  **en la misma transacción** que la operación.
  - Misma clave y mismo cuerpo → devuelve la respuesta guardada, sin repetir la operación.
  - Misma clave y otro cuerpo → **422** `IDEMPOTENCY_KEY_REUSED`.
  - Sin la cabecera → **400** `IDEMPOTENCY_KEY_MISSING`.
  - `PUT` (editar) es idempotente por naturaleza y no lleva la cabecera.
- **Razón**: decisión de Anita para seguir al profesor; evita registrar dos veces la misma
  solicitud o aprobar dos veces por un reintento de red.
- **Constitución**: desde la v1.1.0 el Principio II la exige; la spec la expresa como caso límite
  de negocio (acciones repetidas por doble clic o reintento).
- **Alternativas**: sin idempotencia (más simple, Principio VII) — rechazada por decisión de
  Anita; idempotencia solo en registrar — rechazada: los reintentos de aprobar también duplican
  efectos (dos códigos `COL-`).

## R-06. Código correlativo del catálogo y número de la solicitud

- **Decisión**:
  - **Código del color aprobado** (D8, RN-09): `COL-` + 6 dígitos (`COL-000001`…). Se genera
    al aprobar con la tabla contador `sequence_counter` (fila `COLOR`), que se lee con `SELECT … FOR UPDATE`
    y se incrementa **en la misma transacción** de la aprobación (puerto `ColorCodeGeneratorPort`).
    Índice único sobre `color.code`.
  - **Datos iniciales**: códigos propios `BAS-001`…`BAS-012` y `EXC-001`…`EXC-004` (D8), que no
    usan el contador.
  - **Número de la solicitud** (D18: único, correlativo y sin huecos): se toma de la misma
    tabla `sequence_counter` (fila `REQUEST`) con `SELECT … FOR UPDATE` en la transacción del
    registro (puerto `RequestNumberGeneratorPort`); si el registro falla, el número no se consume.
    No se usa `AUTO_INCREMENT`, que deja huecos cuando una transacción se revierte.
- **Razón**: sin huecos ni duplicados aunque haya dos aprobaciones simultáneas (US2-CA10).
- **Alternativas**: `AUTO_INCREMENT` del color — rechazada: los datos iniciales tienen otro
  formato y quedarían huecos si una aprobación falla; `MAX(code)+1` — rechazada: dos
  aprobaciones simultáneas obtendrían el mismo número.

## R-07. Concurrencia y unicidad de la denominación

- **Decisión**: **sin bloqueo optimista** (`@Version`), decisión de la constitución para la
  prueba de concepto. La denominación única (RN-04) se comprueba en el dominio al registrar, al
  editar y al aprobar (D2, D10). Como defensa adicional, la tabla `color` tiene una columna
  `name_key` con la denominación normalizada por el dominio (sin espacios a los lados ni
  repetidos) y collation `utf8mb4_0900_ai_ci`, que compara sin mayúsculas ni tildes (D14); la
  denominación original se guarda aparte, tal como la escribe el Creador (D21). La columna
  generada `active_name` (`name_key` si el registro está Activo, `NULL` si no) tiene índice
  único: dos aprobaciones simultáneas con la misma denominación no pueden dejar dos Activos; la
  segunda falla y se traduce al mismo error `NAME_ALREADY_EXISTS` (422).
- **Riesgo aceptado**: dos acciones simultáneas sobre la **misma solicitud** (por ejemplo,
  aprobar y observar a la vez) pueden pisarse; con un Creador y un Aprobador por solicitud el
  riesgo es bajo. La idempotencia (R-05) cubre los reintentos del mismo usuario.
- **Alternativas**: `@Version` → 409 (profesor) — rechazada por la constitución; solo la
  comprobación del dominio — rechazada: no protege la carrera entre dos aprobaciones.

## R-08. Fechas y reloj

- **Decisión**: **sin `ClockPort`** (constitución). Cada caso de uso toma la fecha y hora
  actuales con la zona configurada (`app.time-zone`, por defecto `America/Lima`) y se las pasa
  al dominio como parámetro (`LocalDate` para la vigencia, `OffsetDateTime` para el historial).
  Las pruebas del dominio usan fechas fijas.
- **Razón**: las reglas de vigencia (D9 y D16: vigente = Activo y `validTo` vacía o igual o posterior a hoy) se
  prueban sin depender del reloj, sin agregar un puerto.
- **Alternativas**: `ClockPort` con `Instant` UTC (profesor) — rechazada por la constitución.

## R-09. Historial

- **Decisión**: tabla `request_history` de solo inserción. **Una entrada por acción** del
  usuario (D13): registrar, editar, verificar, eliminar, aprobar, observar y rechazar. Editar una
  solicitud OBSERVADO deja una sola entrada `EDITED` con `RETURNED → DRAFTED`. Se inserta en la
  misma transacción que el cambio. Sin trigger de base de datos: el dominio no expone operaciones
  para modificar o borrar entradas y el adaptador solo inserta; una prueba de integración lo
  verifica.
- **Alternativas**: trigger que impide `UPDATE`/`DELETE` (profesor) — rechazada por simplicidad
  (Principio VII); dos entradas al editar una OBSERVADO — rechazada por D13.

## R-10. Datos iniciales (semilla)

- **Decisión**: migración Flyway `V2__seed_reference_data.sql` con los 8 grupos de color, los
  12 BASICO (`BAS-001`…`BAS-012`) y las 4 excepciones protegidas (`EXC-001`…`EXC-004`), todos
  Activos, con `validFrom` vacía (D23), `origin_request_id` vacío y `protected` en
  verdadero para las excepciones. Se aplica una sola vez al arrancar.
- **Razón**: FR-017 y D8; la constitución v1.0.1 (Principio V) admite los datos iniciales sin
  solicitud de origen.
- **Alternativas**: `CommandLineRunner` de Spring — rechazada: Flyway ya versiona el esquema y
  aplica cada migración una sola vez.

## R-11. Errores (RFC 9457)

- **Decisión**: `application/problem+json` con `type`, `title`, `status`, `detail` (en español),
  `code` (código de negocio estable) y `rule` (RN de origen, si aplica). Al verificar, la lista
  `violations` informa **cada** incumplimiento (FR-005). Códigos HTTP:
  - 400 — cuerpo mal formado, campos obligatorios ausentes, `Idempotency-Key` ausente.
  - 401 — faltan `X-Usuario` o `X-Rol` (R-04).
  - 403 — rol o pertenencia (RN-06, RN-07).
  - 404 — solicitud o color inexistente.
  - 409 — transición no permitida o estado final (RN-10, RN-11).
  - 422 — regla de negocio (RN-01 a RN-04, RN-08) y `IDEMPOTENCY_KEY_REUSED`.
  - La advertencia de FR-006 viaja en la respuesta **exitosa** de verificar (`warnings`).
- **Alternativas**: 400 para todo error de negocio — rechazada: no distingue un cuerpo mal
  formado de una regla incumplida.

## R-12. Consultas y paginación

- **Decisión**: `page` (desde 0) y `size` (por defecto 20, máximo 100), respuesta
  `{ content, page, size, totalElements, totalPages }`. Filtros del catálogo: `group`,
  `parentCode`, `status`, `text` (código o denominación, sin distinguir mayúsculas). Filtros de
  solicitudes: `status` y `creator` (opcional). El Creador ve todas las solicitudes en solo
  lectura (D6); las «pendientes» del Aprobador son `status=VERIFIED`. Índices en
  `color(group_code)`, `color(parent_color_id)`, `color(status)`, `color(name)` y
  `color_request(status)` para SC-006 (< 2 s con 1000 colores). Orden (D19): catálogo por
  `valid_from` descendente con los datos iniciales (sin fecha) al final por código; solicitudes
  por fecha de registro descendente. La búsqueda por `text` usa la misma comparación sin
  mayúsculas ni tildes (D28). Sin resultados (D30): `200` con `content` vacío y `message`
  «No hay coincidencias con la búsqueda.»
- **Alternativas**: un endpoint `/pending` aparte — rechazada: es el mismo filtro por estado
  (Principio VII).

## R-13. Pruebas

- **Decisión**:
  - **Dominio** (JUnit 5 + AssertJ, sin Spring ni mocks): una regla de valor por grupo de color
    con valores frontera (CMYK 100/101, comentario 1000/1001), color padre, vigencia, transiciones
    válidas e inválidas, permisos.
  - **Contrato** (primero en cada historia, como el profesor): `@WebMvcTest` de cada controlador
    con los casos de uso simulados; comprueba rutas, cabeceras, cuerpos y errores de
    `api/openapi.yaml`.
  - **Casos de uso**: dobles en memoria de los puertos de salida (o Mockito).
  - **Integración**: `@SpringBootTest` + MockMvc + Testcontainers `mysql:8.4` (**H2 prohibido**),
    al menos una prueba por criterio de aceptación (US1-CA01…US3-CA07).
  - **Arquitectura** (ArchUnit): `domain` sin frameworks; `application` sin
    `org.springframework..` (R-01); dependencias hacia el dominio; un
    método público por puerto de entrada; adaptadores sin dependencias a implementaciones de
    `application`.
  - **Funcionales**: colección Postman `docs/postman/` derivada del contrato, ejecutable con
    Newman; recorrido `curl` en `quickstart.md`.
  - **Cobertura**: JaCoCo 80 % de líneas; el build falla si no se cumple (el código generado
    queda excluido).
  - Nombres que citan el criterio o la regla: `US1_CA04_cmykAbove100_isRejected`.
- **Alternativas**: 90 % por capa, Checkstyle, SpotBugs y Spotless (profesor) — rechazadas: la
  constitución fija 80 % y el tiempo es limitado.

## R-14. Contenedores

- **Decisión**: `docker-compose.yml` con `mysql:8.4` (con healthcheck) y la aplicación
  (`depends_on: condition: service_healthy`); Dockerfile multi-stage
  (`eclipse-temurin:25-jdk` → `eclipse-temurin:25-jre`, usuario no root). Credenciales por
  variables de entorno con **valores de desarrollo por defecto** en el propio
  `docker-compose.yml` (`${DB_PASSWORD:-…}`), de modo que `docker compose up` funciona **sin
  pasos manuales** (constitución, Stack); `.env.example` documenta cómo cambiarlos con un `.env`
  opcional (sin secretos versionados).
  Actuator expone solo `health`.
- **Alternativas**: `compose.yaml` (profesor) — rechazada: la constitución y el S09 nombran
  `docker-compose.yml`.

## R-15. Por qué Spec Kit, y qué se tomaría de Kiro, OpenSpec o BMAD

- **Decisión** (opinión de Anita, P5): **GitHub Spec Kit**, porque es el del curso, se integra con
  Claude Code y su flujo por fases (specify → clarify → plan → tasks → implement) deja
  trazabilidad en el repositorio.
- **Qué tomaría de otras herramientas**:
  - **Kiro**: los requisitos en formato EARS y los *hooks* que automatizan revisiones.
  - **OpenSpec**: el manejo de cambios como propuestas con delta, útil para el Change Request.
  - **BMAD**: los agentes con roles separados (analista, arquitecto, scrum master).
- **Alternativas**: adoptar Kiro, OpenSpec o BMAD como herramienta principal — rechazada: el
  curso y la evaluación se basan en Spec Kit.

---

# CR-001 (2026-12-05): validación del Evaluador

Decisiones técnicas del Change Request. Las de negocio están en la sesión «CR-001» de
`spec.md`. Se adapta el diseño de la feature 001 sin rediseñarlo: mismo stack, misma
arquitectura y los mismos casos de uso de una operación.

## R-16. Rol `EVALUATOR`, estado `VALIDATED` y acción de historial `VALIDATED`

- **Decisión**: se agregan `Role.EVALUATOR`, `RequestStatus.VALIDATED` y
  `HistoryAction.VALIDATED`. La tabla de transiciones de `RequestStatus` queda así: `VERIFIED`
  pasa a `VALIDATED`, `RETURNED` o `REJECTED`; `VALIDATED` pasa a `APPROVED`, `RETURNED` o
  `REJECTED`. `ColorRequest` gana `validate(actor, now)`. Observar y rechazar siguen siendo
  `returnWithComment` y `reject`: el rol exigido depende del estado de origen (`VERIFIED` →
  `EVALUATOR`, RN-13; `VALIDATED` → `APPROVER`, RN-07).
- **Razón**: las reglas viven en el dominio (Principio IV). Observar y rechazar tienen el mismo
  efecto sea quien sea el que decide, así que una sola operación con el rol según el estado evita
  duplicar casos de uso (SRP).
- **Alternativas**: operaciones separadas para el Evaluador (`…/evaluator-return`) — rechazada:
  duplica dos casos de uso, dos rutas y sus pruebas sin cambiar el comportamiento.

## R-17. Sin migración de base de datos

- **Decisión**: no se agrega una migración V3. `color_request.status`, `request_history.role`,
  `request_history.action` y `from_status`/`to_status` son `VARCHAR(20)` sin `CHECK`, así que
  admiten `VALIDATED` y `EVALUATOR` tal como están. Quién validó y cuándo queda en el historial
  (FR-012), sin columnas nuevas en `color_request`. Las solicitudes `VERIFIED` existentes no se
  tocan: siguen en `VERIFIED` y esperan al Evaluador (decisión de la sesión CR-001).
- **Razón**: Simplicidad (Principio VII): no hay ninguna consulta ni requisito que necesite
  `validated_at` o `validator_id` en la solicitud.
- **Alternativas**: V3 con `validated_at` y `validator_id`, como `verified_at` — rechazada por
  YAGNI; se puede agregar con otra migración aditiva si una consulta lo necesita.
  `approver_id` y `decided_at` mantienen su significado de la 001: quién decidió y cuándo. Si
  el Evaluador observa o rechaza, ahí queda el Evaluador.

## R-18. Contrato 1.1.0, compatible y en `/api/v1`

- **Decisión**: `api/openapi.yaml` pasa a la versión 1.1.0. Se agrega la operación
  `validateColorRequest`, `POST /api/v1/color-requests/{id}/validation`, con `X-Usuario`,
  `X-Rol` e `Idempotency-Key`, sin cuerpo, que responde 200 con `ColorRequest`. Los enums `Role`,
  `RequestStatus` y `HistoryAction` agregan `EVALUATOR`, `VALIDATED` y `VALIDATED`. Se actualizan
  los resúmenes de `approval`, `return` y `rejection`.
- **Razón**: API-First (Principio II): el contrato cambia antes que el código. Agregar una
  operación y valores de enum no quita nada, así que se mantiene `/api/v1`.
- **Riesgo conocido**: un cliente que valide los enums de forma estricta vería valores nuevos, y
  aprobar una solicitud `VERIFIED` pasa de 200 a 409. Es el cambio de comportamiento que pide el
  CR, no un error.
- **Alternativas**: `/api/v2` — rechazada: no se elimina ni se renombra nada.

## R-19. Errores sin códigos nuevos

- **Decisión**: se reutilizan los códigos del catálogo de la 001. Una acción que el estado no
  admite responde 409 `TRANSITION_NOT_ALLOWED` (RN-11). Un rol que no corresponde al estado
  responde 403 `ROLE_NOT_ALLOWED`, con `rule` RN-13 si se esperaba un Evaluador o RN-07 si se
  esperaba un Aprobador. Ejemplos: el Aprobador aprueba una `VERIFIED` → 409, porque
  `VERIFIED` → `APPROVED` ya no existe; el Evaluador observa una `VALIDATED` → 403 RN-07; el
  Creador valida → 403 RN-13.
- **Razón**: mantener estable el catálogo de errores; `rule` ya distingue qué regla se incumplió.
- **Alternativas**: un código nuevo `NOT_VALIDATED` — rechazada: es un caso de
  `TRANSITION_NOT_ALLOWED`.

## R-20. Pruebas de regresión del CR

- **Decisión**: las pruebas de integración que hoy aprueban, observan o rechazan una solicitud
  `VERIFIED` pasan antes por la validación: el helper de `AbstractIntegrationTest` agrega el paso
  `validate`. Son cambios intencionales que corresponden a los escenarios marcados «modificado
  por CR-001». Las pruebas de US1, US3, la semilla, la idempotencia y la arquitectura siguen sin
  cambios como regresión. La colección Postman agrega el paso de validar antes de aprobar.
- **Razón**: Test-First (Principio III); cada escenario nuevo (US2-CA13 a CA20) tiene su prueba,
  y las que cambian lo hacen por un escenario modificado, no para que pasen.
