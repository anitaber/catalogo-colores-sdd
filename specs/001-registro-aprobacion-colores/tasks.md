---
description: "Tareas de la feature 001: registro y aprobación de colores del bien"
---

# Tasks: Registro y aprobación de colores del bien

**Input**: `specs/001-registro-aprobacion-colores/` (spec.md con D1–D31, plan.md, research.md,
data-model.md, quickstart.md) y el contrato `api/openapi.yaml`. Organización según
`docs/prompts/features/001-registro-aprobacion-colores/05-tasks.md`.

**Tests**: obligatorios (constitución, Principio III Test-First). En cada historia el orden es,
como en el proyecto del profesor, **prueba de contrato → prueba de dominio → prueba de caso de uso
→ prueba de integración (MySQL) → implementación**; cada prueba se escribe antes que el código que la satisface y debe fallar
primero. Los nombres de las pruebas citan el criterio o la regla (p. ej.
`US1_CA04_cmykAbove100_isRejected`).

**Organization**: Setup → Fundacional → US1 → US2 → US3 → Pulido. Plan B: si no alcanza el
tiempo, la US3 queda sin empezar (nunca a medias) y se reconoce como brecha en
`/speckit-converge`. US2-CA11 pasó a la feature 002 (D29) y no lleva tarea.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: se puede hacer en paralelo (archivos distintos, sin dependencias pendientes)
- **[Story]**: historia a la que pertenece (US1, US2, US3)
- Abreviaturas de ruta: `main/` = `src/main/java/pe/sdd/colorcatalog/`,
  `test/` = `src/test/java/pe/sdd/colorcatalog/`, `db/` = `src/main/resources/db/migration/`

---

## Phase 1: Setup (infraestructura compartida)

**Purpose**: proyecto Gradle de un solo módulo que compila, genera el código del contrato y
levanta con Docker Compose (Principio IV, R-02, R-03, R-14).

- [x] T001 Crear `settings.gradle.kts` (proyecto `catalogo-colores`) y el Gradle Wrapper (`gradlew`, `gradlew.bat`, `gradle/wrapper/`)
- [x] T002 Crear `gradle/libs.versions.toml` con las versiones de R-02: Spring Boot 4.0.9, openapi-generator 7.14.0, Flyway 11.14.1, Testcontainers 2.0.5, ArchUnit 1.5.1, JaCoCo 0.8.16, conector MySQL
- [x] T003 Crear `build.gradle.kts`: toolchain Java 25; Spring Boot (Web MVC, Data JPA, Validation, Actuator); Flyway con `flyway-mysql`; pruebas JUnit 5, AssertJ, Mockito, Testcontainers `mysql`, ArchUnit; JaCoCo con verificación **80 % de líneas** en `check` excluyendo `build/generated/**`
- [x] T004 Configurar en `build.gradle.kts` la tarea `openApiGenerate` (generador `spring`, entrada `api/openapi.yaml`, salida `build/generated/openapi`, `interfaceOnly=true`, `useSpringBoot3=true`, `useJakartaEe=true`, `useBeanValidation=true`, `openApiNullable=false`, `documentationProvider=none`, `useTags=true`, paquetes `pe.sdd.colorcatalog.infrastructure.rest.api` y `.model`), `compileJava` dependiente de ella y `openApiValidate` en `check` (R-03)
- [x] T005 [P] Crear `src/main/resources/application.yml`: datasource por variables de entorno, `spring.jpa.hibernate.ddl-auto=validate`, Flyway activo, `app.time-zone=America/Lima` (R-08), Actuator solo `health` (R-14)
- [x] T006 [P] Crear `Dockerfile` multi-stage (`eclipse-temurin:25-jdk` → `eclipse-temurin:25-jre`, usuario no root) (R-14)
- [x] T007 [P] Crear `docker-compose.yml` con `mysql:8.4` (healthcheck) y la aplicación (`depends_on: condition: service_healthy`, puerto 8080), con valores de desarrollo por defecto en las variables (`${DB_PASSWORD:-…}`) para que `docker compose up` funcione sin pasos manuales (constitución, R-14)
- [x] T008 [P] Crear `.env.example` que documenta cómo cambiar las credenciales de desarrollo con un `.env` opcional (sin secretos reales) y agregar `.env` y `build/` a `.gitignore`
- [x] T009 Crear la clase de arranque `main/ColorCatalogApplication.java` y comprobar que `./gradlew compileJava` genera las interfaces de `api/openapi.yaml`

**Checkpoint**: `./gradlew compileJava` en verde y `docker compose config` válido.

---

## Phase 2: Foundational (bloquea todas las historias)

**Purpose**: modelo base, puertos, esquema, datos iniciales, identidad, errores, idempotencia,
historial y reglas de arquitectura que usan las tres historias.

**⚠️ CRITICAL**: ninguna historia empieza antes de terminar esta fase.

### Pruebas fundacionales (primero, deben fallar)

- [x] T010 [P] Prueba de arquitectura en `test/architecture/ArchitectureTest.java`: `domain` no depende de Spring, JPA, Jackson ni otro framework; `application` no depende de `org.springframework..` (R-01); dependencias `infrastructure → application → domain`; entidades JPA solo en `infrastructure.persistence`; cada puerto de entrada `*UseCase` tiene un solo método público; sufijos `UseCase`, `Port`, `Adapter` (R-13)
- [x] T011 [P] Prueba de dominio de transiciones en `test/domain/model/RequestStatusTest.java`: permitidas solo las del ciclo de vida (DRAFTED→DRAFTED/VERIFIED/DELETED, VERIFIED→APPROVED/RETURNED/REJECTED, RETURNED→DRAFTED/DELETED) y cualquier otra rechazada (RN-11); APPROVED, REJECTED y DELETED no admiten acciones (RN-10)
- [x] T012 [P] Prueba de dominio en `test/domain/model/ActorTest.java`: `Actor(userId, role)` exige usuario no vacío y rol `CREATOR` o `APPROVER`
- [x] T013 [P] Prueba de integración base en `test/integration/AbstractIntegrationTest.java`: `@SpringBootTest` + MockMvc + Testcontainers `mysql:8.4` compartido (H2 prohibido)
- [x] T014 Prueba de integración de datos iniciales en `test/integration/SeedDataIT.java`: tras Flyway hay 8 grupos de color, 12 BASICO `BAS-001`…`BAS-012` y 4 EXCEPCION `EXC-001`…`EXC-004` protegidas, todos `ACTIVE`, sin solicitud de origen y con `valid_from` vacía; valores de la tabla de la spec (FR-017, D8, D23, RN-12)
- [x] T015 Prueba de integración de identidad en `test/integration/IdentityIT.java`: sin `X-Usuario`, sin `X-Rol` o con un rol distinto de `CREATOR`/`APPROVER` → 401 `IDENTITY_MISSING` en problem+json (R-04, FR-011)
- [x] T016 Prueba de caso de uso de idempotencia en `test/application/idempotency/IdempotentExecutionTest.java`: misma clave y mismo cuerpo → respuesta guardada sin repetir la operación; misma clave y otro cuerpo → `IDEMPOTENCY_KEY_REUSED`; la clave se registra por usuario y operación (R-05)

### Implementación fundacional

- [x] T017 [P] Crear en `main/domain/model/` los enums `RequestStatus` (con su tabla de transiciones), `Role` (`CREATOR`, `APPROVER`), `RecordStatus` (`ACTIVE`, `INACTIVE`), `ActionType` (`CREATION`), `HistoryAction` (`REGISTERED`, `EDITED`, `VERIFIED`, `DELETED`, `APPROVED`, `RETURNED`, `REJECTED`) y `ColorGroup` (`BASIC`, `HEXADECIMAL`, `RAL`, `PANTONE`, `VITA`, `CMYK`, `COLOR_INDEX`, `EXCEPTION`, cada uno con su regla de color padre de RN-02)
- [x] T018 [P] Crear `main/domain/model/Actor.java` (record) y `main/domain/model/HistoryEntry.java` (record inmutable: `action`, `userId`, `role`, `occurredAt`, `fromStatus` vacío al registrar (D25), `toStatus`, `comment`)
- [x] T019 [P] Crear en `main/domain/exception/` `DomainException` (con `code` y `rule`) y sus subclases: `TransitionNotAllowedException` (`TRANSITION_NOT_ALLOWED`), `FinalStateException` (`FINAL_STATE`), `RoleNotAllowedException` (`ROLE_NOT_ALLOWED`), `NotRequestOwnerException` (`NOT_REQUEST_OWNER`), `BusinessRuleException` (con lista de `Violation`), `RequestNotFoundException`, `ColorNotFoundException` (data-model §7)
- [x] T020 [P] Crear los puertos de salida en `main/domain/port/`: `ColorCodeGeneratorPort` (`nextCode`), `RequestNumberGeneratorPort` (`nextNumber`, D18), `IdempotencyPort` (`find`, `save`) e `IdempotencyRecord` (data-model §2.6)
- [x] T021 Crear `db/V1__create_schema.sql` según data-model §5: tablas `color_group`, `color`, `color_request`, `request_history`, `sequence_counter`, `idempotency_record`; `color_request.id` sin `AUTO_INCREMENT` (D18); `color.name` tal como se escribe (D21), `color.name_key` normalizada con collation `utf8mb4_0900_ai_ci` (D14), columna generada `active_name` (`name_key` si `ACTIVE`, si no `NULL`) con índice único (R-07); `valid_from` admite vacío (D23); índices y únicos de data-model §5
- [x] T022 Crear `db/V2__seed_reference_data.sql`: 8 grupos, 12 BASICO y 4 EXCEPCION de la tabla «Datos iniciales» de la spec (excepciones sin valor y `protected_record` verdadero), todos `ACTIVE`, `valid_from` vacía, sin `origin_request_id`; `sequence_counter` con las filas `COLOR` y `REQUEST` en `next_value = 1` (FR-017, D8, D23)
- [x] T023 [P] Crear `main/infrastructure/rest/ActorResolver.java`: convierte `X-Usuario` y `X-Rol` en `Actor`; si faltan o el rol no es válido lanza la excepción que se traduce a 401 `IDENTITY_MISSING` (R-04)
- [x] T024 [P] Crear `main/infrastructure/rest/ProblemDetailsHandler.java` (`@RestControllerAdvice`): traduce excepciones a `application/problem+json` con `title`, `status`, `detail` en español, `code`, `rule` y `violations`; 400 mal formado o `IDEMPOTENCY_KEY_MISSING`, 401, 403, 404, 409, 422 (R-11, FR-018)
- [x] T025 Crear `main/application/idempotency/IdempotentExecution.java` (sin Spring): consulta `IdempotencyPort` por (usuario, operación = método + ruta, clave), compara la huella SHA-256 del cuerpo y guarda estado y respuesta en la misma transacción (R-05)
- [x] T026 Crear la persistencia base en `main/infrastructure/persistence/`: entidades JPA y repositorios Spring Data de las 6 tablas, y el adaptador `IdempotencyAdapter` (mapeo entidad ↔ dominio; el historial solo inserta, R-09)
- [x] T027 Crear `main/infrastructure/persistence/SequenceCounterAdapter.java` (implementa `ColorCodeGeneratorPort` y `RequestNumberGeneratorPort`): lee la fila de `sequence_counter` con `SELECT … FOR UPDATE`, devuelve `COL-` + 6 dígitos o el número de solicitud y lo incrementa en la misma transacción (R-06, D18)
- [x] T028 Crear `main/infrastructure/config/UseCaseConfig.java` (beans de los casos de uso y de `IdempotentExecution`) y `main/infrastructure/config/TimeConfig.java` (zona `app.time-zone`, R-08)

**Checkpoint**: T010–T016 en verde; `docker compose up` levanta y `GET /actuator/health` responde `UP`; quickstart paso 1 (datos iniciales) se puede consultar a nivel de base de datos.

---

## Phase 3: User Story 1 - Registrar y verificar una solicitud de color (Priority: P1) 🎯 MVP

**Goal**: el Creador registra, edita, verifica y elimina sus solicitudes; al verificar se
aplican RN-01 a RN-04 y la advertencia de FR-006.

**Independent Test**: registrar solicitudes de distintos grupos (válidas e inválidas),
verificarlas y comprobar que solo las válidas pasan a VERIFIED, con su historial (quickstart
pasos 2 y 3).

### Pruebas de contrato US1 (primero, deben fallar)

- [x] T029 [P] [US1] Prueba de contrato en `test/contract/ColorRequestsUS1ContractTest.java` (`@WebMvcTest` del `ColorRequestController` con los casos de uso simulados): `registerColorRequest` 201, `editColorRequest` 200, `verifyColorRequest` 200 con `VerificationResult` y `warnings`, `deleteColorRequest` 200; cabeceras obligatorias `X-Usuario`, `X-Rol` e `Idempotency-Key` (no en `PUT`); cuerpos y errores problem+json con `code`, `rule` y `violations` según `api/openapi.yaml`

### Pruebas de dominio US1

- [x] T030 [P] [US1] Pruebas de reglas de valor en `test/domain/rule/ColorValueRuleTest.java`, una por grupo (RN-01): BASIC y HEXADECIMAL `#` + 6 hexadecimales (`FF0000` sin `#` se rechaza, US1-CA03); RAL «RAL», un espacio y 4 dígitos; PANTONE 2–4 dígitos y opcionalmente un espacio y hasta 3 letras (D27); VITA letra A–D, dígito 1–4 y «.5» opcional; CMYK `0,100,100,0` válido, `0,101,0,0` inválido (US1-CA04) y con espacios tras las comas inválido (D22); COLOR_INDEX no vacío, 80 válido y 81 inválido (D27); EXCEPTION vacío o `TRANSPARENTE`/`BICOLOR`/`TRICOLOR`/`MULTICOLOR`; valor en minúsculas (`#40e0d0`, `ral 3020`) se convierte a mayúsculas antes de validar (D22); valor vacío en BASIC, HEXADECIMAL, RAL, PANTONE, VITA, CMYK o COLOR_INDEX → inválido (caso límite)
- [x] T031 [P] [US1] Pruebas de color padre en `test/domain/rule/ParentRuleTest.java`: BASIC y EXCEPTION no admiten padre (US1-CA08); HEXADECIMAL lo exige (US1-CA05); RAL, PANTONE, VITA, CMYK y COLOR_INDEX sin padre generan la advertencia `PARENT_RECOMMENDED` (US1-CA06, FR-006); el padre debe ser BASIC vigente: no BASIC o no vigente se rechaza (US1-CA07, RN-03); vigente con `validTo` igual a hoy, no vigente con `validTo` ayer (D9, D16)
- [x] T032 [P] [US1] Pruebas de denominación en `test/domain/model/ColorNameTest.java`: obligatoria, 150 caracteres válido y 151 inválido (D15); la clave normalizada ignora mayúsculas, tildes, espacios a los lados y repetidos («  marron » = «Marrón», D14); la denominación original se conserva (D21)
- [x] T033 [P] [US1] Pruebas del agregado en `test/domain/model/ColorRequestUS1Test.java`: `register` crea DRAFTED con entrada `REGISTERED` y estado anterior vacío (US1-CA01, D25); grupo obligatorio al registrar (D24); `edit` solo en DRAFTED o RETURNED y solo por el creador, deja una entrada `EDITED` (FR-003, D11); `verify` acumula **todas** las violaciones (FR-005) y deja `VERIFIED` con entrada `VERIFIED` (US1-CA02); `delete` en DRAFTED deja DELETED (US1-CA11); otro creador → `NOT_REQUEST_OWNER` (US1-CA10); editar o eliminar una VERIFIED → `TRANSITION_NOT_ALLOWED` (US1-CA12); EXCEPTION «Bicolor rojo y blanco» con `BICOLOR` se verifica (US1-CA13); solo `CREATOR` registra (US1-CA14)

### Pruebas de caso de uso US1

- [x] T034 [P] [US1] Pruebas en `test/application/service/RegisterColorRequestServiceTest.java` con dobles de los puertos: denominación ya usada por un color Activo (normalizada) → `NAME_ALREADY_EXISTS` (RN-04, D4, D14, US1-CA09); rol `APPROVER` sin `CREATOR` → `ROLE_NOT_ALLOWED` (US1-CA14)
- [x] T035 [P] [US1] Pruebas en `test/application/service/EditColorRequestServiceTest.java`: vuelve a comprobar la denominación única al editar (D10, US1-CA09)
- [x] T036 [P] [US1] Pruebas en `test/application/service/VerifyColorRequestServiceTest.java`: carga el padre por código, vuelve a comprobar la denominación única (D24) y devuelve las advertencias (FR-006)
- [x] T037 [P] [US1] Pruebas en `test/application/service/DeleteColorRequestServiceTest.java`: solo el creador, solo en DRAFTED o RETURNED (FR-004)

### Pruebas de integración US1 (MySQL)

- [x] T038 [P] [US1] `test/integration/RegisterColorRequestIT.java`: `POST /api/v1/color-requests` → 201 DRAFTED (US1-CA01); «rojo» y «  ROJO » → 422 `NAME_ALREADY_EXISTS` `rule: RN-04` (US1-CA09, D14); 151 caracteres → 400 (D15); sin grupo → 400 (D24); `X-Rol: APPROVER` → 403 (US1-CA14); sin `Idempotency-Key` → 400 `IDEMPOTENCY_KEY_MISSING`; tres registros con uno rechazado en medio reciben números seguidos sin huecos (D18)
- [x] T039 [P] [US1] `test/integration/EditColorRequestIT.java`: `PUT /api/v1/color-requests/{id}` en DRAFTED → 200 con entrada `EDITED`; poner «Rojo» → 422 (US1-CA09); otro creador → 403 (US1-CA10); en VERIFIED → 409 (US1-CA12)
- [x] T040 [P] [US1] `test/integration/VerifyColorRequestIT.java`: `POST …/verification` HEXADECIMAL `#3CB371` con padre `BAS-004` → 200 VERIFIED (US1-CA02); BASIC `FF0000` → 422 `INVALID_VALUE_FORMAT` y sigue DRAFTED (US1-CA03); CMYK 100/101 (US1-CA04); HEXADECIMAL sin padre → 422 `PARENT_REQUIRED` (US1-CA05); RAL sin padre → 200 con `warnings[PARENT_RECOMMENDED]` (US1-CA06); padre no BASIC o inexistente → 422 `INVALID_PARENT` (US1-CA07, caso límite); BASIC con padre → 422 `PARENT_NOT_ALLOWED` (US1-CA08); varias violaciones juntas en `violations` (FR-005); EXCEPTION `bicolor` → 200 y valor guardado `BICOLOR` (US1-CA13, D22); otro creador → 403 (US1-CA10)
- [x] T041 [P] [US1] `test/integration/DeleteColorRequestIT.java`: `POST …/deletion` en DRAFTED → 200 DELETED y luego cualquier acción → 409 `FINAL_STATE` (US1-CA11, RN-10); en VERIFIED → 409 (US1-CA12); otro creador → 403 (US1-CA10)

### Implementación US1

- [x] T042 [P] [US1] Crear `main/domain/model/ColorName.java` (valor original hasta 150 caracteres y clave normalizada sin mayúsculas, tildes ni espacios sobrantes; D14, D15, D21) y `main/domain/model/ProposedColor.java` (`name`, `group` obligatorio, `value`, `parentCode`)
- [x] T043 [P] [US1] Crear `main/domain/rule/ColorValueRule.java` (`sealed interface`) con una implementación por grupo en `main/domain/rule/` y la conversión a mayúsculas previa (RN-01, D22, D27)
- [x] T044 [P] [US1] Crear `main/domain/rule/ParentRule.java` (RN-02, RN-03, FR-006) y `main/domain/model/Color.java` con `isCurrent(today)` (Activo y `validTo` vacía o ≥ hoy, D9, D16) y `Warning`
- [x] T045 [US1] Crear `main/domain/model/ColorRequest.java` (agregado) con `register`, `edit`, `verify` y `delete`, permisos RN-06, transiciones de `RequestStatus` y una entrada de historial por acción (D11, D13, D25); y los puertos de salida `ColorRequestRepositoryPort` (`save`, `findById`, `search`) y `ColorRepositoryPort` (`findByCode`, `existsActiveName`, `save`, `search`, `findChildren`) en `main/domain/port/` (movidos desde T020: necesitan este agregado)
- [x] T046 [P] [US1] Crear los puertos de entrada `RegisterColorRequestUseCase`, `EditColorRequestUseCase`, `VerifyColorRequestUseCase`, `DeleteColorRequestUseCase` en `main/application/usecase/`
- [x] T047 [US1] Crear los servicios `RegisterColorRequestService`, `EditColorRequestService`, `VerifyColorRequestService`, `DeleteColorRequestService` en `main/application/service/` con `jakarta.transaction.Transactional` (sin Spring), fecha y hora de `app.time-zone` pasadas al dominio (R-08) e `IdempotentExecution` en los POST; `RegisterColorRequestService` toma el número de `RequestNumberGeneratorPort` (D18); y los adaptadores `ColorRequestRepositoryAdapter` y `ColorRepositoryAdapter` en `main/infrastructure/persistence/` (movidos desde T026)
- [x] T048 [US1] Crear `main/infrastructure/rest/ColorRequestController.java` (implementa la interfaz generada `ColorRequestsApi`) con las operaciones `registerColorRequest`, `editColorRequest`, `verifyColorRequest`, `deleteColorRequest` y su mapeador `main/infrastructure/rest/ColorRequestMapper.java`
- [x] T049 [US1] Registrar los beans de los casos de uso de US1 en `main/infrastructure/config/UseCaseConfig.java`

**Checkpoint**: T029–T041 en verde; quickstart pasos 2 y 3 (registrar y verificar «Turquesa»)
y los casos límite «denominación repetida» y «CMYK fuera de rango».

---

## Phase 4: User Story 2 - Aprobar, observar o rechazar una solicitud verificada (Priority: P1)

**Goal**: el Aprobador decide sobre las VERIFIED; al aprobar, el color entra al catálogo con
código `COL-` y vigencia; el Creador corrige una RETURNED editándola.

**Independent Test**: partiendo de solicitudes VERIFIED, aprobar una, observar otra y rechazar
una tercera; comprobar estados, catálogo e historial (quickstart paso 4).

### Pruebas de contrato US2 (primero, deben fallar)

- [x] T050 [P] [US2] Prueba de contrato en `test/contract/ColorRequestsUS2ContractTest.java` (`@WebMvcTest` con los casos de uso simulados): `approveColorRequest` 200 con `ApprovalResult` (solicitud y color), `returnColorRequest` y `rejectColorRequest` con cuerpo `DecisionComment` y respuesta 200; `Idempotency-Key` obligatoria; errores 403, 409 y 422 en problem+json según `api/openapi.yaml`

### Pruebas de dominio US2

- [x] T051 [P] [US2] Pruebas en `test/domain/model/ColorRequestUS2Test.java`: `approve` solo por `APPROVER` y solo en VERIFIED, sin comentario (RN-07, US2-CA08, US2-CA09); crea el `Color` Activo con código recibido, `validFrom` = fecha de aprobación, `validTo` vacía y solicitud de origen (US2-CA01, RN-09); el padre **no** se vuelve a comprobar (D1); un usuario con ambos roles puede aprobar su propia solicitud (D17); `returnWithComment` y `reject` exigen comentario de 1 a 1000 caracteres contando todo lo escrito, 1000 válido, 1001 inválido, vacío o solo espacios inválido (RN-08, D26, US2-CA03, US2-CA04); RETURNED (US2-CA02) y REJECTED final (US2-CA05); `edit` sobre RETURNED la deja DRAFTED con **una** entrada `EDITED` RETURNED→DRAFTED (US2-CA06, D12, D13); `delete` sobre RETURNED → DELETED (US2-CA07)

### Pruebas de caso de uso US2

- [x] T052 [P] [US2] Pruebas en `test/application/service/ApproveColorRequestServiceTest.java`: vuelve a comprobar la denominación única al aprobar; si ya existe un Activo → `NAME_ALREADY_EXISTS` y la solicitud sigue VERIFIED (D2, US2-CA12); pide el código a `ColorCodeGeneratorPort`
- [x] T053 [P] [US2] Pruebas en `test/application/service/ReturnColorRequestServiceTest.java` y `test/application/service/RejectColorRequestServiceTest.java`: guardan el comentario en el historial y no cambian el catálogo (FR-008, FR-009)

### Pruebas de integración US2 (MySQL)

- [x] T054 [P] [US2] `test/integration/ApproveColorRequestIT.java`: `POST …/approval` → 200 APPROVED con color `COL-000001` Activo, `validFrom` = hoy y `validTo` vacía (US2-CA01); dos aprobaciones seguidas → `COL-000001` y `COL-000002` (US2-CA10); aprobar una DRAFTED → 409 (US2-CA08); `X-Rol: CREATOR` → 403 (US2-CA09); dos «Turquesa» VERIFIED: la segunda → 422 y sigue VERIFIED (US2-CA12); mismo usuario con ambos roles aprueba la suya → 200 (D17); un color con el mismo valor que otro y distinta denominación se aprueba (D3)
- [x] T055 [P] [US2] `test/integration/ReturnRejectColorRequestIT.java`: `POST …/return` con comentario → RETURNED y comentario en el historial (US2-CA02); sin comentario o solo espacios → 422 `COMMENT_REQUIRED` (US2-CA03); 1000 → 200 y 1001 → 422 `COMMENT_TOO_LONG` (US2-CA04); `POST …/rejection` → REJECTED, catálogo sin cambios y luego cualquier acción → 409 (US2-CA05); `X-Rol: CREATOR` → 403 (US2-CA09)
- [x] T056 [P] [US2] `test/integration/CorrectReturnedRequestIT.java`: `PUT` sobre RETURNED cambia el valor y la deja DRAFTED con una sola entrada `EDITED` RETURNED→DRAFTED; para llegar al Aprobador debe verificarse de nuevo (US2-CA06, D12, D13); `POST …/deletion` sobre RETURNED → DELETED (US2-CA07)
- [x] T057 [US2] `test/integration/ConcurrentApprovalIT.java`: dos aprobaciones simultáneas de solicitudes con la misma denominación dejan un solo Activo (índice único `active_name`, R-07) y dos aprobaciones simultáneas distintas reciben códigos `COL-` distintos y consecutivos (contador, R-06)
- [x] T058 [US2] `test/integration/IdempotencyIT.java`: repetir con la misma `Idempotency-Key` registrar, verificar, eliminar, aprobar, observar y rechazar devuelve la misma respuesta sin duplicar solicitudes, colores ni códigos; misma clave con otro cuerpo → 422 `IDEMPOTENCY_KEY_REUSED` (R-05, caso límite de acciones repetidas)
- [x] T059 [US2] `test/integration/CatalogIntegrityIT.java`: todo color con código `COL-` tiene solicitud de origen APPROVED (SC-005) y el historial no admite modificaciones ni borrados desde la aplicación (FR-012, R-09)

### Implementación US2

- [x] T060 [US2] Agregar a `main/domain/model/ColorRequest.java` `approve`, `returnWithComment` y `reject`, y la corrección de RETURNED en `edit` (RN-07 a RN-11, D1, D12, D13, D17, D26)
- [x] T061 [P] [US2] Crear los puertos de entrada `ApproveColorRequestUseCase`, `ReturnColorRequestUseCase`, `RejectColorRequestUseCase` en `main/application/usecase/`
- [x] T062 [US2] Crear `ApproveColorRequestService` (comprueba la denominación, pide el código y guarda el `Color` y la solicitud en la misma transacción; traduce la violación del índice `active_name` a `NAME_ALREADY_EXISTS`), `ReturnColorRequestService` y `RejectColorRequestService` en `main/application/service/` con `jakarta.transaction.Transactional` e `IdempotentExecution`
- [x] T063 [US2] Agregar al `ColorRequestController` las operaciones `approveColorRequest`, `returnColorRequest`, `rejectColorRequest` (respuesta `ApprovalResult` con la solicitud y el color) y registrar sus beans en `UseCaseConfig`

**Checkpoint**: T050–T059 en verde; quickstart paso 4 (aprobar → `COL-000001`) y los casos
límite «observar sin comentario», «rol equivocado» y «reintento idempotente».

---

## Phase 5: User Story 3 - Consultar el catálogo y el historial de una solicitud (Priority: P2)

**Goal**: consultar el catálogo con filtros y detalle con hijos, las solicitudes por estado y el
historial de una solicitud.

**Independent Test**: con colores aprobados de varios grupos y solicitudes en distintos estados,
aplicar cada filtro y comprobar resultados, orden, detalle con hijos e historial (quickstart
pasos 1, 5 y 6).

### Pruebas de contrato US3 (primero, deben fallar)

- [x] T064 [P] [US3] Prueba de contrato en `test/contract/QueriesUS3ContractTest.java` (`@WebMvcTest` de `ColorController` y `ColorRequestController` con los casos de uso simulados): `searchColors` y `searchColorRequests` devuelven páginas `{content, page, size, totalElements, totalPages, message}`, `getColorDetail` con `children`, `getColorRequest`, `getColorRequestHistory` como lista de `HistoryEntry`; parámetros `page` (≥ 0) y `size` (1–100); 404 en problem+json según `api/openapi.yaml`

### Pruebas de caso de uso US3

- [x] T065 [P] [US3] Pruebas en `test/application/service/SearchColorsServiceTest.java` y `test/application/service/GetColorDetailServiceTest.java`: filtros combinados; sin resultados → página vacía con el mensaje de D30; detalle con hijos Activos e Inactivos (D20); código inexistente → `ColorNotFoundException`
- [x] T066 [P] [US3] Pruebas en `test/application/service/SearchColorRequestsServiceTest.java`, `GetColorRequestServiceTest.java` y `GetRequestHistoryServiceTest.java`: el Creador ve todas las solicitudes (D6); orden por fecha de registro descendente (D19); historial en orden cronológico (FR-016)

### Pruebas de integración US3 (MySQL)

- [x] T067 [P] [US3] `test/integration/SearchColorsIT.java`: `GET /api/v1/colors?group=RAL` solo RAL (US3-CA01); `?parentCode=BAS-004` sus hijos (US3-CA02); `?status=ACTIVE` todos Activos (FR-013, D29); `?text=rojo` y `?text=marron` sin importar mayúsculas ni tildes (US3-CA03, D28); orden por fecha de aprobación descendente con los datos iniciales al final por código (D19); sin coincidencias → 200 con `content` vacío y `message` «No hay coincidencias con la búsqueda.» (D30); paginación `page`/`size` (FR-013)
- [x] T068 [P] [US3] `test/integration/ColorDetailIT.java`: `GET /api/v1/colors/BAS-004` con sus hijos (US3-CA04, FR-014); código inexistente → 404 `COLOR_NOT_FOUND`
- [x] T069 [P] [US3] `test/integration/SearchColorRequestsIT.java`: `GET /api/v1/color-requests?status=RETURNED` muestra las de todos los Creadores y sobre las ajenas las acciones → 403 (US3-CA05, RN-06); `?status=VERIFIED` para el Aprobador solo VERIFIED (US3-CA06); orden por fecha de registro descendente (D19); sin coincidencias → mensaje de D30; `GET /api/v1/color-requests/{id}` inexistente → 404
- [x] T070 [P] [US3] `test/integration/RequestHistoryIT.java`: solicitud DRAFTED→VERIFIED→RETURNED→DRAFTED (editar)→VERIFIED→APPROVED muestra 6 entradas en orden, una por acción, con usuario, rol, fecha y hora, estado anterior (vacío al registrar), estado nuevo y comentario cuando corresponde (US3-CA07, FR-012, D13, D25)
- [x] T071 [US3] `test/integration/CatalogPerformanceIT.java`: con ≥ 1000 colores cargados, una consulta filtrada responde en menos de 2 segundos (SC-006)

### Implementación US3

- [x] T072 [P] [US3] Crear los puertos de entrada `SearchColorsUseCase`, `GetColorDetailUseCase`, `SearchColorRequestsUseCase`, `GetColorRequestUseCase`, `GetRequestHistoryUseCase` en `main/application/usecase/`
- [x] T073 [US3] Agregar a los adaptadores de persistencia las búsquedas paginadas: colores por `group_code`, `parent_color_id`, `status` y texto sobre código o `name_key` (D28), orden `valid_from` descendente con nulos al final y luego código (D19); solicitudes por estado y creador, orden por fecha de registro descendente; hijos de un color
- [x] T074 [US3] Crear los servicios `SearchColorsService`, `GetColorDetailService`, `SearchColorRequestsService`, `GetColorRequestService`, `GetRequestHistoryService` en `main/application/service/` (mensaje de D30 cuando no hay resultados)
- [x] T075 [US3] Crear `main/infrastructure/rest/ColorController.java` (implementa la interfaz generada `ColorsApi`: `searchColors`, `getColorDetail`), agregar `searchColorRequests`, `getColorRequest` y `getColorRequestHistory` al `ColorRequestController` y registrar los beans en `UseCaseConfig`

**Checkpoint**: T064–T071 en verde; quickstart pasos 1, 5 y 6.

---

## Phase 6: Polish & Cross-Cutting Concerns

- [x] T076 [P] Crear la colección `docs/postman/catalogo-colores.postman_collection.json` y su entorno, derivados de `api/openapi.yaml`, con el recorrido y los casos límite de `quickstart.md`, ejecutable con Newman
- [x] T077 [P] Crear `docs/glossary.md` con el glosario negocio → código de `data-model.md` §1
- [x] T078 [P] Actualizar `README.md`: requisitos, `docker compose up`, `./gradlew check`, Newman y el recorrido de la demo
- [x] T079 Ejecutar `./gradlew check` (pruebas, ArchUnit, `openApiValidate` y JaCoCo ≥ 80 %) y corregir lo que falle
- [x] T080 Validar `quickstart.md` de punta a punta con `docker compose up` y Newman, y ajustar el quickstart si algo no coincide (con el OK de Anita)

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Fase 1)**: sin dependencias.
- **Fundacional (Fase 2)**: depende de Setup; **bloquea** todas las historias.
- **US1 (Fase 3)**: depende de la Fundacional.
- **US2 (Fase 4)**: depende de US1 (necesita solicitudes VERIFIED y el agregado `ColorRequest`).
- **US3 (Fase 5)**: depende de la Fundacional; sus pruebas usan datos creados con US1 y US2, por
  eso se hace después (orden decidido por Anita: US1 → US2 → US3).
- **Pulido (Fase 6)**: depende de las historias terminadas.

### Within Each User Story

- Pruebas de contrato → de dominio → de caso de uso → de integración → implementación.
- Dominio antes que servicios; servicios antes que controladores; beans al final.
- La historia está terminada cuando sus pruebas están en verde y pasa su Checkpoint.

### Parallel Opportunities

- Setup: T005–T008 en paralelo.
- Fundacional: T010–T013 en paralelo; luego T017–T020 y T023–T024 en paralelo.
- US1: T029–T033 en paralelo; T034–T037 en paralelo; T038–T041 en paralelo; T042–T044 y T046 en paralelo.
- US2: T050 y T052–T056 en paralelo.
- US3: T064–T070 en paralelo.
- Pulido: T076–T078 en paralelo.

### Parallel Example: User Story 1

```text
# Pruebas de dominio de US1 a la vez:
T030 ColorValueRuleTest · T031 ParentRuleTest · T032 ColorNameTest · T033 ColorRequestUS1Test

# Pruebas de integración de US1 a la vez:
T038 RegisterColorRequestIT · T039 EditColorRequestIT · T040 VerifyColorRequestIT · T041 DeleteColorRequestIT
```

---

## Implementation Strategy

### MVP First (US1 + US2)

1. Fase 1 Setup y Fase 2 Fundacional.
2. Fase 3 US1 → Checkpoint (registrar y verificar).
3. Fase 4 US2 → Checkpoint (aprobar y ver el color en la base): **MVP**, el único camino por el
   que un color entra al catálogo.

### Incremental Delivery

4. Fase 5 US3 → Checkpoint (consultas e historial).
5. Fase 6 Pulido → `./gradlew check` y Newman en verde.
6. **Plan B**: si no alcanza el tiempo, la Fase 5 queda sin empezar y `/speckit-converge` la
   reconoce como brecha; el Pulido se hace igual sobre US1 y US2.

### Commits

- Pequeños, Conventional Commits y citando la tarea, p. ej.
  `test(domain): reglas de valor por grupo RN-01 (T030)` o
  `feat(domain): reglas de valor por grupo RN-01 (T043)` (Principio VI).

---

## Matriz de trazabilidad

| Requisito | Historia | Pruebas | Implementación |
|---|---|---|---|
| FR-001 | US1 | T032, T033, T038 | T042, T045, T047, T048 |
| FR-002 / RN-04 | US1, US2 | T032, T034, T035, T036, T038, T039, T052, T054, T057 | T021, T042, T047, T062 |
| FR-003 | US1, US2 | T033, T035, T039, T056 | T045, T047, T060 |
| FR-004 | US1, US2 | T033, T037, T041, T056 | T045, T047 |
| FR-005 | US1 | T030, T031, T033, T036, T040 | T043, T044, T045, T047 |
| FR-006 | US1 | T031, T040 | T044 |
| FR-007 / RN-09 | US2 | T051, T052, T054 | T027, T060, T062 |
| FR-008 | US2 | T051, T053, T055 | T060, T062 |
| FR-009 | US2 | T051, T053, T055 | T060, T062 |
| FR-010 | US2 | T051, T056 | T060 |
| FR-011 | Todas | T011, T015, T033, T041, T054, T055 | T019, T023, T024 |
| FR-012 | Todas | T033, T051, T059, T070 | T018, T026, T045, T060 |
| FR-013 | US3 | T065, T067, T071 | T073, T074, T075 |
| FR-014 | US3 | T065, T068 | T073, T074, T075 |
| FR-015 | US3 | T066, T069 | T073, T074, T075 |
| FR-016 | US3 | T066, T070 | T074, T075 |
| FR-017 | Fundacional | T014 | T022 |
| FR-018 | Todas | T015, T038–T041, T054–T055 | T024 |
| RN-01 | US1 | T030, T040 | T043 |
| RN-02 / RN-03 | US1 | T031, T040 | T044 |
| RN-05 | US1 | T033 | T042 |
| RN-06 | US1, US2, US3 | T033, T037, T039, T040, T041, T069 | T045 |
| RN-07 | US2 | T051, T054, T055 | T060 |
| RN-08 | US2 | T051, T055 | T060 |
| RN-10 / RN-11 | Todas | T011, T041, T054, T055 | T017, T045, T060 |
| RN-12 | Fundacional | T014 | T022 |
| SC-001 | US1, US2, US3 | T080 (quickstart de punta a punta) | — |
| SC-002 | US1 | T030, T031, T040 | T043, T044 |
| SC-003 | Todas | T015, T038–T041, T054–T055, T069 | T024 |
| SC-004 | Todas | T059, T070 | T026 |
| SC-005 | US2 | T059 | T062 |
| SC-006 | US3 | T071 | T021, T073 |
| Número de solicitud sin huecos (D18) | US1 | T038 | T021, T027, T047 |
| Acciones repetidas (R-05) | US1, US2 | T016, T038, T058 | T025, T026 |
| Contrato `api/openapi.yaml` (Principio II) | Todas | T029, T050, T064 | T004, T048, T063, T075 |
| Arquitectura (Principio IV, R-01) | Todas | T010 | T017–T028 |

---

## Phase 7: Convergence

- [x] T081 CRITICAL: Devolver en Problem Details (RFC 9457), en español y con código de error, las respuestas de ruta inexistente (404), método no soportado (405), tipo de contenido no soportado (415) y error inesperado (500), que hoy salen con el formato por defecto de Spring y en inglés; agregar antes sus códigos al catálogo de errores de `data-model.md` y una prueba en `test/contract/` por cada caso, per Constitution II, FR-018 (contradicts)

---

## Phase 8: CR-001 – Validación del Evaluador

**Origen**: spec, sesión CR-001 (commits `baa49fd` y `b844a14`); plan, revisión CR-001, y
research R-16 a R-20 (commit `50bbee0`); checklist `catalogo.md` CHK041 a CHK055 en 15/15. Rama
`cr/001-validacion-evaluador`.

**Cambio de comportamiento**: el Evaluador (`EVALUATOR`) valida, observa o rechaza las solicitudes
`VERIFIED`; el Aprobador decide solo sobre `VALIDATED` (RN-07, RN-13, FR-019). Las solicitudes
`VERIFIED` existentes también pasan por el Evaluador (sesión CR-001). `api/openapi.yaml` 1.1.0
ya está actualizado (R-18) y **no se modifica** en esta fase. **Sin migración** (R-17): nunca se
editan V1 ni V2.

**Reglas**: Test-First (Principio III): cada prueba se escribe y se ejecuta en ROJO antes de su
implementación. Las pruebas existentes que cambian lo hacen solo por un escenario marcado
«modificado por CR-001» (R-20) y la tarea lo indica. `./gradlew check` en verde en cada
Checkpoint. Usuarios de las pruebas: `ana` (CREATOR), `eva` (EVALUATOR), `luis` (APPROVER).

### 8.1 Fundacional (bloquea el resto del CR)

- [x] T082 Línea base de regresión: en la rama del CR, antes de T083 (sin cambios de código
  respecto de `v0.1.0`; solo documentos y el contrato 1.1.0), `./gradlew check` en verde; anotar
  aquí el número de pruebas y la cobertura per R-20
  - **Línea base (2026-12-05)**: 260 pruebas en verde; cobertura JaCoCo 96,3 % de líneas y
    88,9 % de ramas.
- [x] T083 [Prueba] En `src/test/java/pe/sdd/colorcatalog/domain/model/RequestStatusTest.java`
  actualizar las transiciones permitidas de `RN11_lifecycleTransitions_areAllowed`: `VERIFIED` →
  `VALIDATED`, `RETURNED`, `REJECTED`; `VALIDATED` → `APPROVED`, `RETURNED`, `REJECTED`; y agregar a
  `RN11_anyOtherTransition_isRejected` que `VERIFIED` → `APPROVED` ya no se permite. ROJO
  esperado: no compila (falta `VALIDATED`) per RN-11, R-16
- [x] T084 Agregar `EVALUATOR` a `domain/model/Role.java` (Javadoc «Evaluador: valida, CR-001»,
  entre `CREATOR` y `APPROVER`), `VALIDATED` a `domain/model/RequestStatus.java` (Javadoc
  «VALIDADO», después de `VERIFIED`) con la tabla de transiciones de T083, y `VALIDATED` a
  `domain/model/HistoryAction.java`, en `src/main/java/pe/sdd/colorcatalog/` — satisface T083
  per R-16
- [x] T085 [Prueba] Agregar a `src/test/java/pe/sdd/colorcatalog/integration/IdentityIT.java` que
  `X-Rol: EVALUATOR` es una identidad válida (`GET /api/v1/colors` → 200). *Caracterización*:
  `ActorResolver` convierte el rol por nombre, así que debe pasar tras T084; también confirma que
  el contrato 1.1.0 genera `Role.EVALUATOR` per R-04, R-18
  - Hecho con el controlador de prueba de `IdentityIT` (como las demás pruebas de la clase), que
    muestra el rol resuelto, en lugar de `GET /api/v1/colors`.

**Checkpoint 8.1**: `check` en verde. Commit `feat(catalog): T082-T085 rol Evaluador y estado
VALIDATED (CR-001)`.

> **Nota de implementación**: el checkpoint 8.1 no pudo quedar en verde. Al cambiar la tabla de
> transiciones (T084), 23 pruebas que aprueban desde `VERIFIED` fallan hasta T087, T090, T094 y
> T096; ni las tareas ni el análisis lo previeron. Además falló `ActorTest.roles_areOnlyCreatorAndApprover`,
> que ninguna tarea listaba: pasa a `CR001_roles_areCreatorEvaluatorAndApprover`. Se unen los
> commits de 8.1 a 8.4 en uno solo, al cerrar 8.4.

---

### 8.2 Dominio: validar y decidir según el estado (US2, CR-001) 🎯

**Goal**: el agregado `ColorRequest` valida, y observar, rechazar y aprobar exigen el rol que
corresponde al estado (RN-07, RN-13).

- [x] T086 [P] [Prueba] [US2] Crear
  `src/test/java/pe/sdd/colorcatalog/domain/model/ColorRequestCR001Test.java`:
  `US2_CA13_validate_leavesValidated_withHistoryEntry` (sin comentario; entrada `VALIDATED` con
  usuario, rol `EVALUATOR`, estados `VERIFIED` → `VALIDATED`);
  `US2_CA14_evaluatorReturnsVerified_withComment`; `US2_CA15_evaluatorRejectsVerified_isFinal`;
  `US2_CA16_evaluatorComment_requiredAnd1000Limit` (vacío y 1001 → 422 `COMMENT_REQUIRED` /
  `COMMENT_TOO_LONG`; 1000 se acepta); `US2_CA17_evaluatorOnDraftedOrValidated_isNotAllowed`
  (validar `DRAFTED` o `VALIDATED` → `TransitionNotAllowedException`; observar o rechazar
  `VALIDATED` con `EVALUATOR` → `RoleNotAllowedException` regla RN-07);
  `US2_CA18_RN13_onlyEvaluator_validates` (`CREATOR` y `APPROVER` → `RoleNotAllowedException`
  regla RN-13); `US2_CA08_CA19_approveVerified_isNotAllowed` (`APPROVER` sobre `VERIFIED` →
  `TransitionNotAllowedException`); `US2_CA20_D17_userWithThreeRoles_validatesAndApprovesOwnRequest`;
  `D2_validate_doesNotCheckTheName` (validar con la denominación ya tomada se acepta). ROJO
  esperado: no compila (falta `validate`) per FR-019, RN-07, RN-08, RN-13, R-16, R-19
- [x] T087 [P] [Prueba] [US2] Modificar `src/test/java/pe/sdd/colorcatalog/domain/model/ColorRequestUS2Test.java`
  (escenarios «modificado por CR-001»): agregar el helper `validated()` (verificada y validada por
  `eva`) y usarlo en lugar de `verified()` en los casos del Aprobador (US2-CA01 a CA05, CA09,
  CA12, D1, D17 y el helper `returned()`); `US2_CA12_…_andStaysVerified` pasa a `…_andStaysValidated`.
  ROJO esperado per US2-CA01 a CA05, CA09, CA12, R-20
- [x] T088 [US2] En `src/main/java/pe/sdd/colorcatalog/domain/model/ColorRequest.java`: agregar
  `validate(Actor actor, OffsetDateTime now)` (rol `EVALUATOR` con RN-13, transición a
  `VALIDATED`, entrada de historial `VALIDATED`, sin tocar `approverId` ni `decidedAt`, sin
  comprobar la denominación); en `decide` y `approve`, exigir el rol según el estado de origen
  (`VERIFIED` → `EVALUATOR`, RN-13; `VALIDATED` → `APPROVER`, RN-07), comprobando primero la
  transición (409) y después el rol (403); el estado anterior del historial es el de origen
  real, ya no `VERIFIED` fijo; Javadoc con FR-019, RN-07, RN-13 — satisface T086 y T087 per R-16,
  R-19

**Checkpoint 8.2**: `check` en verde (puede fallar en 8.3: los servicios y las IT aún aprueban
desde `VERIFIED`; en ese caso el checkpoint es el de 8.3).

---

### 8.3 Caso de uso, contrato y API (US2, CR-001)

- [x] T089 [P] [Prueba] [US2] Crear
  `src/test/java/pe/sdd/colorcatalog/application/service/ValidateColorRequestServiceTest.java`
  con `InMemoryPorts`: valida y guarda la solicitud; solicitud inexistente →
  `RequestNotFoundException`. ROJO esperado: no compila per FR-019
- [x] T090 [P] [Prueba] [US2] Modificar `ApproveColorRequestServiceTest`,
  `ReturnColorRequestServiceTest` y `RejectColorRequestServiceTest` en
  `src/test/java/pe/sdd/colorcatalog/application/service/`: las solicitudes de partida del
  Aprobador pasan por `validate`; `US2_CA12_…_andStaysVerified` pasa a `…_andStaysValidated`
  per R-20
- [x] T091 [US2] Crear `application/usecase/ValidateColorRequestUseCase.java` (una operación:
  `ColorRequest validate(Actor actor, long id)`) y `application/service/ValidateColorRequestService.java`
  (sin Spring, `jakarta.transaction.Transactional`, como `VerifyColorRequestService`), y su
  `@Bean` en `infrastructure/config/UseCaseConfig.java` — satisface T089 y T090 per R-16,
  Constitution IV, VIII
- [x] T092 [P] [Prueba] [US2] Crear
  `src/test/java/pe/sdd/colorcatalog/contract/ValidationCR001ContractTest.java` (`@WebMvcTest`
  como `ColorRequestsUS2ContractTest`): `POST /api/v1/color-requests/{id}/validation` con
  `X-Rol: EVALUATOR` e `Idempotency-Key` → 200 `ColorRequest` con `status: VALIDATED`; sin
  `Idempotency-Key` → 400 `IDEMPOTENCY_KEY_MISSING`; `RoleNotAllowedException` → 403. Agregar
  `@MockitoBean ValidateColorRequestUseCase` a `ColorRequestsUS1ContractTest`,
  `ColorRequestsUS2ContractTest`, `QueriesUS3ContractTest` y `GenericErrorsContractTest`. ROJO
  esperado: 501 (implementación por defecto del código generado) per R-18, Constitution II
  - ROJO observado: 501. Además, `ColorRequestsUS2ContractTest` arma sus solicitudes con
    `validated()` (el Aprobador decide sobre `VALIDATED`); no estaba listado en T090.
- [x] T093 [US2] Implementar `validateColorRequest` en
  `infrastructure/rest/ColorRequestController.java` con `IdempotentExecution` (operación
  `"POST /api/v1/color-requests/{id}/validation"`), como `verifyColorRequest` — satisface T092 per R-05, R-18

**Checkpoint 8.3**: pruebas de dominio, servicio y contrato en verde.

---

### 8.4 Integración con MySQL y regresión (US2, US3, CR-001)

- [x] T094 [Prueba] [US2] En `src/test/java/pe/sdd/colorcatalog/integration/AbstractIntegrationTest.java`
  agregar `validate(String user, long id)` (rol `EVALUATOR`) y `validatedId(String user, String
  body)` (registra y verifica con `user`, valida con `eva`); `approvedCode` pasa por
  `validatedId` per R-20
- [x] T095 [P] [Prueba] [US2] Crear `src/test/java/pe/sdd/colorcatalog/integration/ValidateColorRequestIT.java`:
  US2-CA13 (200 `VALIDATED`, historial con la entrada `VALIDATED`), US2-CA14 (observa con
  comentario, el Creador corrige, verifica y valida de nuevo), US2-CA15, US2-CA16 (límites 1000 /
  1001), US2-CA17 (validar `DRAFTED` → 409; observar `VALIDATED` como Evaluador → 403 `rule:
  RN-07`), US2-CA18 (validar como `APPROVER` → 403 `rule: RN-13`), US2-CA19 (aprobar una
  `VERIFIED` → 409 `TRANSITION_NOT_ALLOWED`; el Evaluador la valida y luego se aprueba), US2-CA20
  (un usuario con los tres roles recorre el flujo) per FR-019, RN-07, RN-13, SC-007
- [x] T096 [US2] Modificar las IT que aprueban, observan o rechazan como Aprobador
  (`ApproveColorRequestIT`, `CatalogIntegrityIT`, `ConcurrentApprovalIT`,
  `CorrectReturnedRequestIT`, `IdempotencyIT`, `ReturnRejectColorRequestIT`): parten de
  `validatedId` y, tras corregir, validan de nuevo; `…andStaysVerified` pasa a
  `…andStaysValidated` per US2-CA01 a CA06, CA08, CA09, CA12, R-20
- [x] T097 [P] [US3] En `src/test/java/pe/sdd/colorcatalog/integration/SearchColorRequestsIT.java`
  reemplazar `US3_CA06_approverSeesOnlyVerified` por
  `US3_CA06_evaluatorSeesVerified_approverSeesValidated` (`eva` con `status=VERIFIED`, `luis` con
  `status=VALIDATED`); en `RequestHistoryIT.US3_CA07_…` la secuencia pasa a `REGISTERED,
  VERIFIED, VALIDATED, RETURNED, EDITED, VERIFIED, VALIDATED, APPROVED` (8 entradas) per
  US3-CA06, US3-CA07, FR-015, FR-012
- [x] T098 Si T095–T097 fallan por una causa distinta de las ya cubiertas, corregir el código sin
  tocar V1/V2 ni los casos de uso de US1 y US3, y anotar aquí la causa; si pasan, anotar «sin
  cambios de código» per R-17, R-20
  - **Sin cambios de código** además de T084, T088, T091 y T093. Resultado: 296 pruebas en verde
    (260 de la línea base + 36), cobertura 96,4 % de líneas y 89,1 % de ramas. Las IT de US3
    `ColorDetailIT` y `SearchColorsIT` pasan sin tocarlas gracias a `approvedCode` (T094).

**Checkpoint 8.4**: `check` en verde (unitarias, contrato, integración y arquitectura). Commit
`feat(catalog): T086-T098 validación del Evaluador (US2, CR-001)`.

---

### 8.5 Pulido y cierre del CR-001

- [x] T099 [P] Agregar a `docs/postman/catalogo-colores.postman_collection.json` el paso
  «Validar» (`X-Rol: EVALUATOR`) antes de cada aprobación y de cada decisión del Aprobador, con
  su prueba de `status: VALIDATED`; Newman en verde contra `docker compose up` per R-18, R-20
  - Pasos nuevos: «3b. Validar» en la demo; «Observar sin comentario: validar»; y «Aprobar sin
    validar» (409) y «Validar con otro rol» (403 RN-13) en los casos límite. El historial
    espera 4 entradas. Newman: 22/22 aserciones, con la base existente y con la base limpia.
- [x] T100 [P] Actualizar `docs/glossary.md` (Evaluador, VALIDADO, acción `VALIDATED`, con la
  nota «CR-001») y el README (flujo y paso «Validar» en la tabla de la demo) per Constitution
  (glosario)
- [x] T101 Ejecutar el quickstart con `docker compose up` (pasos 1 a 6 con el 3b y los dos casos
  límite del CR-001) y anotar el resultado per quickstart §4
  - Con la base limpia: pasos 1 a 6 correctos (`COL-000001` Activo con vigencia de hoy; historial
    REGISTERED, VERIFIED, VALIDATED, APPROVED). Casos límite: aprobar sin validar → 409
    `TRANSITION_NOT_ALLOWED`; validar como Aprobador → 403 RN-13; aprobar una `VALIDATED` como
    Creador → 403 RN-07; observar sin comentario → 422 RN-08. Nota: los `curl` del quickstart
    necesitan bash (en zsh, `$C` no se separa en cabeceras).
- [x] T102 Agregar a `CHANGELOG.md` la versión `[0.2.0]` con `### Changed — CR-001: validación
  del Evaluador` (rol, estado, operación, contrato 1.1.0, sin migración, regresión); el tag
  `v0.2.0` se crea al integrar a `main` per Constitution (versionado)
- [x] T103 Regresión completa: `./gradlew check` en verde, cobertura ≥ 80 % y comparación con la
  línea base de T082 (pruebas nuevas, modificadas por el CR y sin cambios) per R-20, SC-007
  - `./gradlew clean check` en verde: 296 pruebas (línea base: 260), cobertura de líneas 96,4 %
    (antes 96,3 %) y de ramas 89,1 % (antes 88,9 %). Nuevas: 30 en 4 clases nuevas y 6 en
    clases existentes. Modificadas por escenarios «modificado por CR-001»: 19 clases de prueba
    y el helper `AbstractIntegrationTest`. Sin cambios: las otras 23 clases (US1, US3, semilla,
    rendimiento, idempotencia de eliminación y arquitectura) siguen en verde.

**Checkpoint 8.5**: commit `docs: T099-T103 Postman, glosario, quickstart y CHANGELOG del CR-001`.
Después: `/speckit-analyze` y `/speckit-converge`.

### Trazabilidad del CR-001

| Requisito | Tareas de prueba | Tareas de código |
|---|---|---|
| FR-019, RN-13 (validar) | T086, T089, T092, T095 | T088, T091, T093 |
| RN-07 modificada, FR-007 (Aprobador solo sobre VALIDADO) | T083, T086, T087, T095 | T084, T088 |
| FR-008, FR-009, RN-08 (Evaluador observa o rechaza) | T086, T095 | T088 |
| FR-015, US3-CA06 (bandejas) | T097 | — (filtro por estado existente) |
| FR-012, US3-CA07 (historial) | T086, T097 | T088 |
| Datos existentes (US2-CA19) | T095 | — (sin migración, R-17) |
| D17 con tres roles (US2-CA20) | T086, T095 | T088 |
| SC-007 | T095, T103 | — |
| Regresión (lo que no cambia) | T082, T103 | — |

## Phase 9: Convergence

- [x] T104 Actualizar el Javadoc de los puertos de entrada al flujo del CR-001: `ApproveColorRequestUseCase` «Aprobar una solicitud validada (FR-007, RN-07)»; `ReturnColorRequestUseCase` y `RejectColorRequestUseCase` «… una solicitud verificada (Evaluador, RN-13) o validada (Aprobador, RN-07)», en `src/main/java/pe/sdd/colorcatalog/application/usecase/` per FR-007, FR-008, FR-009 (partial)
- [x] T105 [Prueba] Agregar a `src/test/java/pe/sdd/colorcatalog/domain/model/ColorRequestCR001Test.java` el caso del Evaluador que intenta observar o rechazar una solicitud ELABORADO → `TransitionNotAllowedException` (hoy solo se prueba validar sobre ELABORADO) per US2-CA17 (partial)
  - Pasa sin cambiar código (la transición ya no existe), como se esperaba. `check` en verde:
    297 pruebas.
