# Data Model: Registro y aprobación de colores del bien (Fase 1)

**Feature**: `001-registro-aprobacion-colores` | **Fecha**: 2026-12-05
Fuente de las reglas: `spec.md` (FR, RN, D1–D31). Decisiones técnicas: `research.md` (R-xx).
**Revisión CR-001 (2026-12-05)**: rol Evaluador y estado VALIDATED (R-16 a R-19); sin cambios en
el esquema (R-17) ni en el catálogo de errores (R-19).

## 1. Glosario spec → código

Base: glosario de la constitución v1.0.1, ampliado con los términos de esta feature. Se copia a
`docs/glossary.md`.

| Negocio (spec) | Código |
|---|---|
| Solicitud de color (documento) | `ColorRequest` |
| Tipo de acción: Creación | `ActionType.CREATION` |
| Registro del catálogo (color aprobado) | `Color` |
| Grupo de color | `ColorGroup` (`BASIC`, `HEXADECIMAL`, `RAL`, `PANTONE`, `VITA`, `CMYK`, `COLOR_INDEX`, `EXCEPTION`) |
| Denominación / valor / color padre | `name` / `value` / `parentColor` (en la API y en la propuesta se informa su código: `parentCode`) |
| Vigencia desde / hasta | `validFrom` / `validTo` |
| Estado del registro: Activo / Inactivo | `RecordStatus.ACTIVE` / `INACTIVE` |
| Vigente | `Color.isCurrent(today)` (Activo y `validTo` vacía o ≥ hoy, D9, D16) |
| Protegido (excepción del sistema) | `Color.protectedRecord` |
| Estados de la solicitud | `RequestStatus`: `DRAFTED` (ELABORADO), `VERIFIED` (VERIFICADO), `VALIDATED` (VALIDADO, CR-001), `RETURNED` (OBSERVADO), `APPROVED` (APROBADO), `REJECTED` (RECHAZADO), `DELETED` (ELIMINADO) |
| Creador / Evaluador (CR-001) / Aprobador | `Role.CREATOR` / `Role.EVALUATOR` / `Role.APPROVER` |
| Usuario que actúa | `Actor(userId, role)` |
| Comentario | `Comment` |
| Historial de la solicitud | `RequestHistory` (entradas `HistoryEntry`) |
| Acciones del historial | `HistoryAction`: `REGISTERED`, `EDITED`, `VERIFIED`, `VALIDATED` (CR-001), `DELETED`, `APPROVED`, `RETURNED`, `REJECTED` |
| Advertencia (color sin padre, FR-006) | `Warning` `PARENT_RECOMMENDED` |

## 2. Modelo de dominio (`pe.sdd.colorcatalog.domain`)

Java puro (sin Spring, JPA ni Jackson). Records y `sealed interface` donde aporten claridad.

### 2.1 `ColorRequest` (agregado raíz)

| Campo | Tipo | Regla |
|---|---|---|
| `id` | `Long` | Número de la solicitud: único, correlativo y sin huecos (D18, R-06) |
| `actionType` | `ActionType` | Siempre `CREATION` en esta feature |
| `status` | `RequestStatus` | Máquina de estados §3 |
| `creatorId` | `String` | Usuario que registró (RN-06) |
| `proposal` | `ProposedColor` | Un solo color por solicitud (RN-05) |
| `createdAt`, `verifiedAt`, `decidedAt` | `OffsetDateTime` | Fechas de cada acción |
| `approverId` | `String` | Quien decidió (si aplica) |
| `colorCode` | `String` | Código del color creado al aprobar |
| `history` | `List<HistoryEntry>` | Una entrada por acción (D13) |

Operaciones (cada una valida estado, rol y pertenencia, y agrega su entrada de historial):
`register`, `edit`, `verify`, `validate` (CR-001), `delete`, `approve`, `returnWithComment`,
`reject`. Desde el CR-001, `returnWithComment` y `reject` exigen el rol según el estado de origen
(`VERIFIED` → `EVALUATOR`, `VALIDATED` → `APPROVER`) y comprueban primero la transición (R-16,
R-19).

### 2.2 `ProposedColor` (objeto de valor)

`name` (obligatorio, 1–150 caracteres, D15; se guarda tal como la escribe el Creador, D21), `group` (`ColorGroup`), `value` (texto, opcional según
el grupo), `parentCode` (opcional). Al crear **no** se informan fechas de vigencia (D5).

### 2.3 `Color` (registro del catálogo)

| Campo | Tipo | Regla |
|---|---|---|
| `code` | `String` | `COL-000001`… al aprobar; `BAS-…`/`EXC-…` en los datos iniciales (D8). Inmutable |
| `name` | `String` | Única entre los Activos, comparada normalizada: sin mayúsculas, tildes ni espacios sobrantes (RN-04, D4, D14) |
| `group` | `ColorGroup` | |
| `value` | `String` | Formato según el grupo (RN-01), en mayúsculas (D22); puede repetirse (D3) |
| `parentColor` | `String` (código del padre) | Solo un BASICO vigente (RN-03); en la API, `parentCode` |
| `validFrom` | `LocalDate` | Fecha de aprobación (RN-09); vacía en los datos iniciales (D23) |
| `validTo` | `LocalDate` | Vacía al crear (D5) |
| `status` | `RecordStatus` | `ACTIVE` al aprobar |
| `protectedRecord` | `boolean` | Verdadero en las 4 excepciones iniciales (RN-12) |
| `originRequestId` | `Long` | Vacío en los datos iniciales (D8) |

### 2.4 `ColorGroup` y reglas de valor (OCP)

`sealed interface ColorValueRule` con una implementación por grupo (agregar un grupo no
modifica los demás, Principio VIII):

| Grupo | Valor | Formato (RN-01) | Color padre (RN-02) |
|---|---|---|---|
| `BASIC` | Obligatorio | `^#[0-9A-F]{6}$` | No admite |
| `HEXADECIMAL` | Obligatorio | `^#[0-9A-F]{6}$` | Obligatorio |
| `RAL` | Obligatorio | `^RAL \d{4}$` | Opcional (advertencia) |
| `PANTONE` | Obligatorio | `^(PANTONE )?\d{2,4}( [A-Z]{1,3})?$` (D27) | Opcional (advertencia) |
| `VITA` | Obligatorio | `^[A-D][1-4](\.5)?$` | Opcional (advertencia) |
| `CMYK` | Obligatorio | 4 enteros 0–100 separados por comas | Opcional (advertencia) |
| `COLOR_INDEX` | Obligatorio | Texto no vacío (≤ 80) | Opcional (advertencia) |
| `EXCEPTION` | Opcional | `TRANSPARENTE`, `BICOLOR`, `TRICOLOR` o `MULTICOLOR` | No admite |

Antes de comprobar el formato, el valor se convierte a mayúsculas (D22); por eso los patrones
solo usan mayúsculas. CMYK: `^\d{1,3},\d{1,3},\d{1,3},\d{1,3}$` y cada número de 0 a 100, sin
espacios.

### 2.5 `HistoryEntry` (objeto de valor, inmutable)

`action` (`HistoryAction`), `userId`, `role`, `occurredAt`, `fromStatus` (vacío al registrar),
`toStatus`, `comment` (solo al observar o rechazar).

### 2.6 Puertos de salida (`domain.port`, Principio IV)

| Puerto | Operaciones |
|---|---|
| `ColorRequestRepositoryPort` | `save`, `findById`, `search(status, creator, page)` |
| `ColorRepositoryPort` | `findByCode`, `existsActiveName(name)`, `save`, `search(filtros, page)`, `findChildren(code)` |
| `ColorCodeGeneratorPort` | `nextCode()` → `COL-000001`… |
| `RequestNumberGeneratorPort` | `nextNumber()` → 1, 2, 3… sin huecos (D18) |
| `IdempotencyPort` | `find(userId, operation, key)`, `save(record)` |

## 3. Máquina de estados de la solicitud

```mermaid
stateDiagram-v2
    [*] --> DRAFTED: register (CREATOR)
    DRAFTED --> DRAFTED: edit (creator)
    DRAFTED --> VERIFIED: verify (creator)
    DRAFTED --> DELETED: delete (creator)
    VERIFIED --> VALIDATED: validate (EVALUATOR, CR-001)
    VERIFIED --> RETURNED: returnWithComment (EVALUATOR, CR-001)
    VERIFIED --> REJECTED: reject (EVALUATOR, CR-001)
    VALIDATED --> APPROVED: approve (APPROVER)
    VALIDATED --> RETURNED: returnWithComment (APPROVER)
    VALIDATED --> REJECTED: reject (APPROVER)
    RETURNED --> DRAFTED: edit (creator, D12)
    RETURNED --> DELETED: delete (creator)
    APPROVED --> [*]
    REJECTED --> [*]
    DELETED --> [*]
```

`creator` = el Creador **dueño** de la solicitud (RN-06); `CREATOR`/`EVALUATOR`/`APPROVER` = el
rol. Observar y rechazar exigen `EVALUATOR` desde `VERIFIED` (RN-13) y `APPROVER` desde
`VALIDATED` (RN-07); con otro rol → `RoleNotAllowedException` (403, R-19).
Editar una solicitud `RETURNED` es corregirla (D12). Equivalencias en español: glosario §1.

Cualquier otra transición → `TransitionNotAllowedException` (409, RN-11); toda acción sobre
`APPROVED`, `REJECTED` o `DELETED` → `FinalStateException` (409, RN-10).

## 4. Validaciones y su regla de origen

| Momento | Validación | Regla | Error (`code`, HTTP) |
|---|---|---|---|
| Registrar, editar | Denominación obligatoria (1–150) | FR-001, D15 | `REQUIRED_FIELD`, 400 |
| Registrar, editar | Denominación normalizada no usada por un color Activo | RN-04, D4, D10, D14 | `NAME_ALREADY_EXISTS`, 422 |
| Editar, verificar, eliminar | Solo el creador de la solicitud | RN-06 | `NOT_REQUEST_OWNER`, 403 |
| Registrar | Solo rol `CREATOR` | RN-06 | `ROLE_NOT_ALLOWED`, 403 |
| Registrar, editar | Grupo de color obligatorio | FR-001, D24 | `REQUIRED_FIELD`, 400 |
| Verificar | Denominación normalizada no usada por un color Activo | RN-04, D24 | `NAME_ALREADY_EXISTS`, 422 |
| Verificar | Valor según el grupo | RN-01 | `INVALID_VALUE_FORMAT`, 422 |
| Verificar | Color padre según el grupo | RN-02 | `PARENT_NOT_ALLOWED` / `PARENT_REQUIRED`, 422 |
| Verificar | Padre existente, BASICO, vigente (D9, D16), no él mismo, sin ciclos | RN-03 | `INVALID_PARENT`, 422 |
| Verificar | Grupo con padre opcional y sin padre | FR-006 | advertencia `PARENT_RECOMMENDED` (200) |
| Aprobar, observar, rechazar | Solo rol `APPROVER`, solo `VERIFIED` | RN-07 | `ROLE_NOT_ALLOWED` 403 / `TRANSITION_NOT_ALLOWED` 409 |
| Observar, rechazar | Comentario de 1–1000 caracteres contando todo lo escrito; solo espacios se rechaza | RN-08, D26 | `COMMENT_REQUIRED` / `COMMENT_TOO_LONG`, 422 |
| Aprobar | Denominación todavía libre entre los Activos | RN-04, D2 | `NAME_ALREADY_EXISTS`, 422 (la solicitud sigue `VERIFIED`) |
| Aprobar | El padre **no** se vuelve a comprobar | D1 | — |
| Cualquier acción | Estado permitido | RN-10, RN-11 | `FINAL_STATE` / `TRANSITION_NOT_ALLOWED`, 409 |

Al verificar se acumulan **todas** las violaciones (FR-005) en `violations[]`.

## 5. Modelo relacional (MySQL 8.4, `infrastructure.persistence`)

```mermaid
erDiagram
    color_group ||--o{ color : clasifica
    color_group ||--o{ color_request : clasifica
    color ||--o{ color : "es padre de"
    color_request ||--o{ request_history : registra
    color_request |o--o| color : origina

    color_group {
        varchar code PK "BASIC, HEXADECIMAL, ..."
        varchar name "Básico, Específico, ..."
        boolean value_required
        varchar parent_rule "NOT_ALLOWED, REQUIRED, OPTIONAL"
    }
    color {
        bigint id PK
        varchar code UK "COL-000001, BAS-001"
        varchar name "tal como la escribe el Creador (D21)"
        varchar name_key "normalizada: sin espacios sobrantes, ai_ci (D14)"
        varchar group_code FK
        varchar value
        bigint parent_color_id FK
        date valid_from
        date valid_to
        varchar status "ACTIVE, INACTIVE"
        boolean protected_record
        bigint origin_request_id "vacío en los datos iniciales"
        varchar active_name UK "generada: name_key si ACTIVE"
    }
    color_request {
        bigint id PK "número de la solicitud, de sequence_counter (D18)"
        varchar action_type "CREATION"
        varchar status
        varchar creator_id
        varchar name
        varchar group_code FK
        varchar value
        varchar parent_code
        datetime created_at
        datetime verified_at
        datetime decided_at
        varchar approver_id
        varchar color_code
    }
    request_history {
        bigint id PK
        bigint request_id FK
        varchar action
        varchar user_id
        varchar role
        datetime occurred_at
        varchar from_status
        varchar to_status
        varchar comment "hasta 1000"
    }
    sequence_counter {
        varchar name PK "COLOR, REQUEST"
        bigint next_value
    }
    idempotency_record {
        bigint id PK
        varchar user_id
        varchar operation
        varchar idem_key
        char body_hash "SHA-256"
        int response_status
        json response_body
        datetime created_at
    }
```

- Índices: `color(group_code)`, `color(parent_color_id)`, `color(status)`, `color(name)`,
  `color_request(status)`, `color_request(creator_id)`, `request_history(request_id)`;
  únicos `color(code)`, `color(active_name)` (R-07) e
  `idempotency_record(user_id, operation, idem_key)`.
- `request_history` solo recibe `INSERT` (R-09).
- Fechas: `datetime` en la zona `app.time-zone` (R-08).

**CR-001**: sin cambios en el esquema. `status`, `role`, `action`, `from_status` y `to_status`
son `VARCHAR(20)` sin `CHECK` y admiten `VALIDATED` y `EVALUATOR`; quién validó queda en
`request_history` (R-17).

## 6. Migraciones Flyway y datos iniciales

| Migración | Contenido |
|---|---|
| `V1__create_schema.sql` | Tablas, índices y restricciones de §5 |
| `V2__seed_reference_data.sql` | 8 grupos de color; 12 BASICO `BAS-001`…`BAS-012` y 4 EXCEPCION `EXC-001`…`EXC-004` (protegidas), todos `ACTIVE`, sin solicitud de origen; `sequence_counter` con `COLOR` = 1 y `REQUEST` = 1 |

**Cómo encaja con «ningún color sin solicitud aprobada»**: la constitución v1.0.1 (Principio V)
y SC-005 admiten como única excepción los datos iniciales que define la spec (FR-017, D8). Solo
`V2` crea colores sin solicitud; cualquier otro color nace de `approve` y guarda su
`origin_request_id`. Una prueba de integración verifica SC-005: todo color con código `COL-`
tiene solicitud de origen.

## 7. Catálogo de errores (RFC 9457)

| `code` | HTTP | Regla |
|---|---|---|
| `MALFORMED_REQUEST`, `REQUIRED_FIELD` | 400 | Contrato |
| `IDEMPOTENCY_KEY_MISSING` | 400 | R-05 |
| `IDENTITY_MISSING` | 401 | R-04 |
| `ROLE_NOT_ALLOWED`, `NOT_REQUEST_OWNER` | 403 | RN-06, RN-07, RN-13 (CR-001) |
| `REQUEST_NOT_FOUND`, `COLOR_NOT_FOUND` | 404 | — |
| `TRANSITION_NOT_ALLOWED`, `FINAL_STATE` | 409 | RN-10, RN-11 |
| `INVALID_VALUE_FORMAT`, `PARENT_NOT_ALLOWED`, `PARENT_REQUIRED`, `INVALID_PARENT` | 422 | RN-01, RN-02, RN-03 |
| `NAME_ALREADY_EXISTS` | 422 | RN-04 |
| `COMMENT_REQUIRED`, `COMMENT_TOO_LONG` | 422 | RN-08 |
| `IDEMPOTENCY_KEY_REUSED` | 422 | R-05 |
| `ROUTE_NOT_FOUND` | 404 | Constitución II, FR-018 (T081) |
| `METHOD_NOT_ALLOWED` | 405 | Constitución II, FR-018 (T081) |
| `UNSUPPORTED_MEDIA_TYPE` | 415 | Constitución II, FR-018 (T081) |
| `INTERNAL_ERROR` | 500 | Constitución II, FR-018 (T081); no expone detalles internos |
