# Glosario negocio → código

Vocabulario único entre la especificación, el contrato y el código (constitución, «Glosario»: el
glosario completo se mantiene aquí y se amplía con cada feature o Change Request). Fuente:
`specs/001-registro-aprobacion-colores/data-model.md` §1, verificado contra el código de la
feature 001. Los términos marcados con ★ los introdujo la feature 001; los demás vienen de la
constitución.

## Solicitud y catálogo

| Negocio (spec) | Código | Notas |
|---|---|---|
| Solicitud de color (documento) | `ColorRequest` | Agregado raíz (`domain.model`); tabla `color_request` |
| Tipo de acción: Creación / Modificación | `ActionType`: `CREATION` / `MODIFICATION` | La feature 001 solo usa `CREATION`; `MODIFICATION` llega con la 002 |
| Propuesta de color ★ | `ProposedColor` | Denominación, grupo, valor y color padre que el Creador propone |
| Registro del catálogo (color aprobado) | `Color` | Tabla `color`; código `COL-000001` al aprobarse (RN-09) |
| Grupo de color | `ColorGroup` | `BASIC`, `HEXADECIMAL`, `RAL`, `PANTONE`, `VITA`, `CMYK`, `COLOR_INDEX`, `EXCEPTION` |
| Denominación ★ | `name` / `ColorName` | `ColorName.key()` normaliza para la unicidad y la búsqueda (D14, D28) |
| Valor ★ | `value` | Se valida según el grupo con `ColorValueRule` (RN-01) |
| Color padre | `parentColor` | En la API, la propuesta y `Color` se informa su código: `parentCode`; en la base, `parent_color_id` |
| Vigencia (fecha desde / fecha hasta) | `validFrom` / `validTo` | Vacías en los datos iniciales (D23) |
| Vigente ★ | `Color.isCurrent(today)` | Activo y `validTo` vacía o mayor o igual que hoy (D9, D16) |
| Estado del registro: Activo / Inactivo | `RecordStatus`: `ACTIVE` / `INACTIVE` | |
| Protegido (excepción del sistema) ★ | `Color.protectedRecord` | Los 4 colores del grupo Excepción (RN-12) |

## Estados, roles e historial

| Negocio (spec) | Código | Notas |
|---|---|---|
| ELABORADO / VERIFICADO / OBSERVADO | `DRAFTED` / `VERIFIED` / `RETURNED` | `RequestStatus` |
| VALIDADO (CR-001) | `VALIDATED` | `RequestStatus`: el Evaluador la validó y espera al Aprobador (FR-019) |
| APROBADO / RECHAZADO / ELIMINADO | `APPROVED` / `REJECTED` / `DELETED` | `RequestStatus`; los tres son finales (RN-10) |
| Creador / Evaluador (CR-001) / Aprobador | `Creator` / `Evaluator` / `Approver` | En el código, `Role.CREATOR` / `Role.EVALUATOR` / `Role.APPROVER`; cabecera `X-Rol`. El Evaluador decide sobre VERIFICADO (RN-13) y el Aprobador sobre VALIDADO (RN-07) |
| Usuario que actúa ★ | `Actor(userId, role)` | Sale de las cabeceras `X-Usuario` y `X-Rol` (R-04) |
| Comentario (al observar o rechazar) | `Comment` | En el código es el campo `comment` (texto) de `HistoryEntry` y de `DecisionComment` en la API; lo valida `ColorRequest` (RN-08, D26) |
| Historial de la solicitud | `RequestHistory` | En el código, `ColorRequest.history()` con entradas `HistoryEntry`; tabla `request_history` (`RequestHistoryEntity`), solo inserción (FR-012) |
| Acciones del historial ★ | `HistoryAction` | `REGISTERED`, `EDITED`, `VERIFIED`, `VALIDATED` (CR-001), `DELETED`, `APPROVED`, `RETURNED`, `REJECTED` |
| Advertencia ★ | `Warning` | `PARENT_RECOMMENDED`: el color no tiene color padre BASICO (FR-006) |

## Consultas ★

| Negocio (spec) | Código | Notas |
|---|---|---|
| Página de resultados | `ResultPage` | Lleva «No hay coincidencias con la búsqueda.» cuando está vacía (D30) |
| Filtros del catálogo / de solicitudes | `ColorFilter` / `RequestFilter` | Los vacíos no filtran (FR-013, FR-015) |
| Detalle de un color | `ColorDetail` | Con sus hijos Activos e Inactivos (D20) |
