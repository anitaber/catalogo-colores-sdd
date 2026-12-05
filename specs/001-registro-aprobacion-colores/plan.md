# Implementation Plan: Registro y aprobación de colores del bien

**Branch**: `001-registro-aprobacion-colores` | **Date**: 2026-12-05 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `specs/001-registro-aprobacion-colores/spec.md` (clarificada,
D1–D31) y prompt `docs/prompts/features/001-registro-aprobacion-colores/03-plan.md`.

**Revisión 2026-12-05: CR-001** (rama `cr/001-validacion-evaluador`): rol Evaluador
(`EVALUATOR`) y estado VALIDADO (`VALIDATED`) entre la verificación y la decisión del Aprobador,
que pasa a decidir solo sobre solicitudes VALIDADO. **Sí cambia el comportamiento**: se modifican
`spec.md` (sesión CR-001, commit `baa49fd`) y `api/openapi.yaml` (1.1.0, compatible, `/api/v1`).
El cambio entra por los enums del dominio, la tabla de transiciones, un caso de uso nuevo
(`ValidateColorRequestUseCase`) y la operación `validateColorRequest`, **sin migración** (R-16 a
R-20). Análisis de impacto al final de este plan.

## Summary

API REST para incorporar colores al catálogo mediante solicitudes: el Creador registra, edita
(en ELABORADO u OBSERVADO; editar una OBSERVADO es corregirla), verifica y elimina; el Aprobador
aprueba, observa o rechaza; al aprobar, el color entra al catálogo como Activo con código
`COL-000001`… Se consultan el catálogo, las solicitudes y su historial. **Alcance: US1, US2 y
US3, en ese orden.** Plan B: si no alcanza el tiempo, la US3 queda sin empezar (nunca a medias) y
se reconoce como brecha en converge.

Enfoque técnico: Java 25 + Spring Boot 4, hexagonal en un solo módulo (`pe.sdd.colorcatalog`),
MySQL 8.4 con Flyway, contrato OpenAPI primero con interfaces generadas, identidad por cabeceras
`X-Usuario`/`X-Rol` e idempotencia con `Idempotency-Key` (detalle en [research.md](research.md)).

## Technical Context

**Language/Version**: Java 25 (toolchain de Gradle)

**Primary Dependencies**: Spring Boot 4.0.x (Web MVC, Data JPA, Validation, Actuator), Flyway 11,
plugin `org.openapi.generator` 7.14 (R-03)

**Storage**: MySQL 8.4 (`mysql:8.4`), migraciones Flyway, `ddl-auto=validate`

**Testing**: JUnit 5, AssertJ, Mockito, Testcontainers (`mysql:8.4`; H2 prohibido), ArchUnit,
JaCoCo (≥ 80 % de líneas), Postman/Newman y `curl`

**Target Platform**: contenedor Linux (`eclipse-temurin:25-jre`) con `docker compose up`

**Project Type**: servicio web (API REST), un solo proyecto Gradle (Kotlin DSL)

**Performance Goals**: SC-006 consulta filtrada en
< 2 s con ≥ 1000 colores (índices, R-12)

**Constraints**: sin seguridad (identidad por cabeceras, R-04), sin bloqueo optimista ni
`ClockPort`, sin observabilidad más allá de Actuator health, mensajes en español

**Scale/Scope**: 1 feature, 3 historias (32 criterios de aceptación: 14 + 11 + 7; US2-CA11 pasó a la feature 002, D29), 12 operaciones REST
(13 con el CR-001, que agrega 8 escenarios, US2-CA13 a CA20, y 3 roles),
~1000 colores

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principio | Cómo lo cumple el plan | Antes | Después del diseño |
|---|---|---|---|
| I. Especificación como fuente de verdad | El plan solo toma reglas de `spec.md` (D1–D31); no la modifica; prompt versionado en `docs/prompts/`; toda tarea citará FR/RN | ✅ PASS | ✅ PASS |
| II. API-First (v1.1.0) | `api/openapi.yaml` escrito antes del código, versionado `/api/v1`; interfaces y DTOs generados con `org.openapi.generator` en `build/generated` (R-03); `Idempotency-Key` en los POST que crean o cambian de estado (R-05); errores RFC 9457 con `code` y mensaje en español (R-11); Postman derivado del contrato | ✅ PASS | ✅ PASS — contrato con 12 operaciones validado |
| III. Test-First | Pruebas de dominio, integración con Testcontainers MySQL, ArchUnit, Postman; ≥ 1 prueba por criterio; JaCoCo 80 % (R-13); `tasks.md` listará cada prueba antes de su implementación | ✅ PASS | ✅ PASS |
| IV. Hexagonal en un solo módulo | Un proyecto Gradle; `domain` Java puro con agregados, objetos de valor y **puertos de salida**; `application` con un caso de uso por operación y **sin Spring** (`jakarta.transaction.Transactional`, beans en `infrastructure.config`); `infrastructure` rest/persistence/config (R-01); ArchUnit lo verifica | ✅ PASS | ✅ PASS — estructura abajo |
| V. Integridad del catálogo | Reglas RN-01 a RN-12 como invariantes del dominio; transiciones validadas en `ColorRequest`; datos iniciales como única excepción (v1.0.1); código inmutable; sin borrado de registros | ✅ PASS | ✅ PASS — `data-model.md` §3–§6 |
| VI. Auditoría y trazabilidad | Historial de solo inserción, una entrada por acción (D13, R-09); tabla operación → FR/RN abajo; commits citarán tareas; bitácora de IA | ✅ PASS | ✅ PASS |
| VII. Simplicidad | Sin multi-módulo, sin seguridad, sin `@Version`, sin `ClockPort`, sin observabilidad; código en inglés según glosario. El generador y la idempotencia los exige el Principio II; las demás complejidades, en Complexity Tracking | ✅ PASS (con justificación) | ✅ PASS (con justificación) |
| VIII. SOLID | SRP/ISP: 12 casos de uso de una operación; DIP: `application` solo usa puertos; OCP: una regla de valor por grupo de color (`sealed interface`); ArchUnit lo verifica | ✅ PASS | ✅ PASS |

**Resultado del gate**: PASS. Las excepciones a la simplicidad están en Complexity Tracking.

**Re-evaluación CR-001 (2026-12-05)**, antes y después del diseño:

| Principio | Resultado | Evidencia |
|---|---|---|
| I. Especificación como fuente de verdad | ✅ | Spec enmendada, clarificada y confirmada (`baa49fd`) antes del plan, en la rama propia del CR |
| II. API-First | ✅ | El contrato cambia primero (`api/openapi.yaml` 1.1.0): operación nueva con `Idempotency-Key` y enums ampliados; compatible, se mantiene `/api/v1` (R-18) |
| III. Test-First | ✅ | Una prueba por escenario nuevo (US2-CA13 a CA20) antes del código; las pruebas de los escenarios modificados cambian de forma intencional; el resto es regresión (R-20) |
| IV. Hexagonal en un solo módulo | ✅ | Sin paquetes ni puertos nuevos: la regla queda en `ColorRequest` y `RequestStatus`, un caso de uso más en `application` y una operación más en el controlador |
| V. Integridad del catálogo | ✅ | Transiciones y roles por estado validados en el dominio (RN-07, RN-13); la aprobación sigue comprobando la denominación única (D2) |
| VI. Auditoría y trazabilidad | ✅ | La validación deja una entrada `VALIDATED` en el historial de solo inserción, con usuario, rol, fecha y estados |
| VII. Simplicidad | ✅ | Sin migración ni columnas nuevas (R-17), sin códigos de error nuevos (R-19); observar y rechazar se reutilizan (R-16) |
| VIII. SOLID | ✅ | SRP/ISP: un caso de uso nuevo de una operación; OCP: los estados y roles se agregan en los enums sin tocar los otros casos de uso |

### Trazabilidad operación → caso de uso → requisitos

| Operación REST | Caso de uso (`application.usecase`) | Historia | FR | RN / D |
|---|---|---|---|---|
| `POST /color-requests` | `RegisterColorRequestUseCase` | US1 | FR-001, FR-002 | RN-04, RN-05, RN-06 |
| `PUT /color-requests/{id}` | `EditColorRequestUseCase` | US1, US2 | FR-003, FR-010 | RN-04, RN-06, D10, D12, D13 |
| `POST …/verification` | `VerifyColorRequestUseCase` | US1 | FR-005, FR-006 | RN-01, RN-02, RN-03, D9 |
| `POST …/deletion` | `DeleteColorRequestUseCase` | US1, US2 | FR-004 | RN-06, RN-10 |
| `POST …/validation` (CR-001) | `ValidateColorRequestUseCase` | US2 | FR-019 | RN-13 |
| `POST …/approval` | `ApproveColorRequestUseCase` | US2 | FR-007 | RN-04, RN-07, RN-09, D1, D2, D8 |
| `POST …/return` | `ReturnColorRequestUseCase` | US2 | FR-008 | RN-07, RN-08 |
| `POST …/rejection` | `RejectColorRequestUseCase` | US2 | FR-009 | RN-07, RN-08 |
| `GET /color-requests` | `SearchColorRequestsUseCase` | US3 | FR-015 | D6 |
| `GET /color-requests/{id}` | `GetColorRequestUseCase` | US3 | FR-015 | D6 |
| `GET …/history` | `GetRequestHistoryUseCase` | US3 | FR-012, FR-016 | D13 |
| `GET /colors` | `SearchColorsUseCase` | US3 | FR-013 | — |
| `GET /colors/{code}` | `GetColorDetailUseCase` | US3 | FR-014 | — |
| (todas) | — | — | FR-011, FR-018 | RN-10, RN-11 |
| Migración `V2` | — | — | FR-017 | RN-12, D8 |

## Project Structure

### Documentation (this feature)

```text
specs/001-registro-aprobacion-colores/
├── spec.md              # Especificación clarificada (D1–D31)
├── plan.md              # Este archivo
├── research.md          # Fase 0: decisiones R-01 a R-15
├── data-model.md        # Fase 1: glosario, dominio, estados, validaciones, modelo relacional
├── quickstart.md        # Fase 1: levantar y recorrido de la demo
├── contracts/README.md  # Referencia a api/openapi.yaml
├── checklists/          # requirements.md (+ el de /speckit-checklist)
└── tasks.md             # Fase 2 (/speckit-tasks; no lo crea este comando)
```

### Source Code (repository root)

```text
api/
└── openapi.yaml                                  # Contrato (Principio II)

src/main/java/pe/sdd/colorcatalog/
├── domain/
│   ├── model/        # ColorRequest, ProposedColor, Color, ColorGroup, RequestStatus,
│   │                 # RecordStatus, HistoryEntry, HistoryAction, Actor, Role, Warning
│   ├── rule/         # ColorValueRule (sealed) y una regla por grupo de color
│   ├── exception/    # Excepciones de dominio con code y rule
│   └── port/         # ColorRequestRepositoryPort, ColorRepositoryPort,
│                     # ColorCodeGeneratorPort, RequestNumberGeneratorPort, IdempotencyPort
├── application/
│   ├── usecase/      # 12 puertos de entrada <Verbo>…UseCase (una operación cada uno)
│   ├── service/      # Implementaciones de los casos de uso (jakarta.transaction.Transactional,
│   │                 # sin @Service ni nada de Spring)
│   └── idempotency/  # IdempotentExecution (R-05)
└── infrastructure/
    ├── rest/         # Controladores que implementan las interfaces generadas, ActorResolver
    │                 # (X-Usuario/X-Rol), mapeadores, ProblemDetailsHandler
    ├── persistence/  # Entidades JPA, repositorios Spring Data, adaptadores de los puertos
    └── config/       # Configuración de Spring; crea los beans de los casos de uso

src/main/resources/
├── application.yml
└── db/migration/     # V1__create_schema.sql, V2__seed_reference_data.sql

src/test/java/pe/sdd/colorcatalog/
├── contract/         # @WebMvcTest por controlador contra api/openapi.yaml
├── domain/           # Unitarias por regla (RN-01…RN-12) y transición
├── application/      # Casos de uso con dobles de los puertos
├── integration/      # MockMvc + Testcontainers mysql:8.4, una por criterio (USx-CAyy)
└── architecture/     # ArchitectureTest (ArchUnit)

docs/postman/         # Colección derivada del contrato (Newman)
build.gradle.kts · settings.gradle.kts · gradle/libs.versions.toml · gradlew
Dockerfile · docker-compose.yml · .env.example
```

**Structure Decision**: un solo proyecto Gradle con capas por paquete bajo
`pe.sdd.colorcatalog` (Principio IV). Los puertos de salida van en `domain.port` porque así lo
fija la constitución (el prompt los ubicaba en `application`; prevalece la constitución). El
código generado desde el contrato queda en `build/generated/openapi` y no se versiona.
`application` no depende de Spring (como el profesor): transacciones con
`jakarta.transaction.Transactional` y beans creados en `infrastructure.config`.

## Complexity Tracking

El generador de OpenAPI y la idempotencia no figuran aquí: desde la constitución v1.1.0 los
exige el Principio II.

| Complejidad agregada | Por qué se necesita | Alternativa más simple rechazada porque |
|---|---|---|
| Tabla contador `sequence_counter` con `SELECT … FOR UPDATE` para `COL-000001` y para el número de la solicitud | Correlativos sin huecos ni duplicados (RN-09, US2-CA10, D18) | `MAX(code)+1`: duplica en operaciones simultáneas; `AUTO_INCREMENT`: deja huecos cuando una transacción se revierte y no admite el formato de los datos iniciales |
| Columna generada `active_name` con índice único | Garantiza RN-04 aunque dos aprobaciones sean simultáneas, sin bloqueo optimista (R-07) | Solo la comprobación del dominio: no protege la carrera entre dos aprobaciones |

## Análisis de impacto del CR-001

| Elemento | Antes | Después | Tipo de impacto |
|---|---|---|---|
| Flujo | VERIFICADO → decisión del Aprobador | VERIFICADO → VALIDADO (Evaluador) → decisión del Aprobador | Modificado |
| RN-07, RN-08, FR-007 a FR-009, FR-015, SC-001 | Aprobador sobre VERIFICADO | Aprobador sobre VALIDADO; el Evaluador observa o rechaza VERIFICADO | Modificado |
| RN-13, FR-019, SC-007, US2-CA13 a CA20 | — | Acciones del Evaluador | Nuevo |
| US2-CA01 a CA05, CA08, CA09, CA12 | Dado VERIFICADO | Dado VALIDADO | Modificado |
| US1, US3, RN-01 a RN-06, RN-09 a RN-12, semilla | — | Sin cambios | Regresión |

- **Archivos que cambian**: `domain/model/Role`, `RequestStatus`, `HistoryAction` y
  `ColorRequest`; un caso de uso y un servicio nuevos (`ValidateColorRequestUseCase`,
  `ValidateColorRequestService`) con su bean en `UseCaseConfig`; `ColorRequestController`;
  `api/openapi.yaml`; pruebas de dominio, de contrato y de integración de US2;
  `AbstractIntegrationTest` (helper de validar); colección Postman; `docs/glossary.md`;
  `CHANGELOG.md`; README.
- **Archivos que NO deben cambiar**: `V1__create_schema.sql` y `V2__seed_reference_data.sql`;
  los casos de uso de US1 y US3; los adaptadores de persistencia, salvo que una prueba demuestre
  lo contrario; `ProblemDetailsHandler`.
- **Migración de BD**: sin migración (R-17).
- **Contrato**: 1.1.0, compatible, `/api/v1` (R-18).
- **Datos existentes**: las solicitudes en `VERIFIED` siguen igual y esperan al Evaluador; las
  que ya terminaron no cambian.
- **Riesgos y reversión**: un cliente que aprobaba directamente una `VERIFIED` recibe 409 (es el
  cambio que pide el CR). Para revertir, se vuelve al tag `v0.1.0`. Como no hay migración, la
  base no necesita reversión; solo habría que resolver las solicitudes que hayan quedado en
  `VALIDATED`.
