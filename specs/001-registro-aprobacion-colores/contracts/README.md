# Contratos de la feature 001

**CR-001**: contrato 1.1.0, compatible y en `/api/v1`: operación `validateColorRequest`, rol
`EVALUATOR` y estado `VALIDATED`; `approval`, `return` y `rejection` cambian de estado de origen
(research R-18).

El contrato de la API es único y vive en la raíz del repositorio: [`api/openapi.yaml`](../../../api/openapi.yaml)
(OpenAPI 3.1, Principio II API-First). Aquí solo se deja esta referencia, como en el proyecto del
profesor, para no mantener dos copias.

| Operación (`operationId`) | Método y ruta | Historia | Requisitos |
|---|---|---|---|
| `registerColorRequest` | `POST /api/v1/color-requests` | US1 | FR-001, FR-002 |
| `editColorRequest` | `PUT /api/v1/color-requests/{id}` | US1, US2 | FR-003, FR-010 (D12) |
| `verifyColorRequest` | `POST /api/v1/color-requests/{id}/verification` | US1 | FR-005, FR-006 |
| `deleteColorRequest` | `POST /api/v1/color-requests/{id}/deletion` | US1, US2 | FR-004 |
| `validateColorRequest` (CR-001) | `POST /api/v1/color-requests/{id}/validation` | US2 | FR-019, RN-13 |
| `approveColorRequest` | `POST /api/v1/color-requests/{id}/approval` | US2 | FR-007 (D1, D2) |
| `returnColorRequest` | `POST /api/v1/color-requests/{id}/return` | US2 | FR-008 |
| `rejectColorRequest` | `POST /api/v1/color-requests/{id}/rejection` | US2 | FR-009 |
| `searchColorRequests` | `GET /api/v1/color-requests` | US3 | FR-015 (D6) |
| `getColorRequest` | `GET /api/v1/color-requests/{id}` | US3 | FR-015 |
| `getColorRequestHistory` | `GET /api/v1/color-requests/{id}/history` | US3 | FR-012, FR-016 (D13) |
| `searchColors` | `GET /api/v1/colors` | US3 | FR-013 |
| `getColorDetail` | `GET /api/v1/colors/{code}` | US3 | FR-014 |

Todas las operaciones exigen `X-Usuario` y `X-Rol` (research R-04); los `POST` exigen además
`Idempotency-Key` (R-05). Los errores siguen RFC 9457 (R-11 y `data-model.md` §7).
