# Quickstart: Registro y aprobación de colores del bien

Guía para levantar la aplicación y validar la feature 001 de punta a punta. Es el guion de la
**demo de 4 minutos** y la base de la colección Postman (`docs/postman/`). Contrato:
[`api/openapi.yaml`](../../api/openapi.yaml); reglas y errores: [`data-model.md`](data-model.md).

## 1. Requisitos

- Docker y Docker Compose.
- Java 25 (solo para ejecutar las pruebas fuera de Docker).
- `curl` y, opcionalmente, Postman o Newman.

## 2. Levantar

```bash
docker compose up --build     # sin pasos previos: MySQL 8.4 + aplicación; Flyway crea el esquema y los datos iniciales
curl -s http://localhost:8080/actuator/health        # → "status":"UP"
```

## 3. Pruebas automáticas

```bash
./gradlew check     # unitarias, integración con Testcontainers (mysql:8.4), ArchUnit y JaCoCo ≥ 80 %
newman run docs/postman/catalogo-colores.postman_collection.json   # con la app levantada
```

## 4. Recorrido de la demo (curl)

Variables de apoyo:

```bash
API=http://localhost:8080/api/v1
C='-H X-Usuario:ana -H X-Rol:CREATOR'        # Creador
E='-H X-Usuario:eva -H X-Rol:EVALUATOR'      # Evaluador (CR-001)
A='-H X-Usuario:luis -H X-Rol:APPROVER'      # Aprobador
J='-H Content-Type:application/json'
```

| # | Paso | Comando | Resultado esperado | Criterio |
|---|---|---|---|---|
| 1 | Datos iniciales | `curl -s "$API/colors?group=BASIC" $C` | 12 colores `BAS-001`…`BAS-012`, Activos | FR-017 |
| 2 | Registrar | `curl -s -X POST $API/color-requests $C $J -H 'Idempotency-Key: demo-1' -d '{"name":"Turquesa","group":"BASIC","value":"#40E0D0"}'` | 201, `status: DRAFTED` (anotar `id`) | US1-CA01 |
| 3 | Verificar | `curl -s -X POST $API/color-requests/{id}/verification $C -H 'Idempotency-Key: demo-2'` | 200, `status: VERIFIED` | US1-CA02 |
| 3b | Validar (CR-001) | `curl -s -X POST $API/color-requests/{id}/validation $E -H 'Idempotency-Key: demo-2b'` | 200, `status: VALIDATED` | US2-CA13 |
| 4 | Aprobar | `curl -s -X POST $API/color-requests/{id}/approval $A -H 'Idempotency-Key: demo-3'` | 200, `status: APPROVED`, color `COL-000001` Activo, `validFrom` = hoy | US2-CA01 |
| 5 | Consultar el catálogo | `curl -s "$API/colors?text=turquesa" $C` | Aparece `COL-000001` «Turquesa» | US3-CA03 |
| 6 | Historial | `curl -s $API/color-requests/{id}/history $C` | 4 entradas en orden: REGISTERED, VERIFIED, VALIDATED, APPROVED (CR-001) | US3-CA07, US2-CA13 |

### Casos límite para la demo

| Paso | Comando | Resultado esperado | Criterio |
|---|---|---|---|
| Denominación repetida | `POST /color-requests` con `"name":"rojo"` | 422 `NAME_ALREADY_EXISTS` (`rule: RN-04`) | US1-CA09 |
| CMYK fuera de rango | registrar `"group":"CMYK","value":"0,101,0,0"` y verificar | 422 `INVALID_VALUE_FORMAT` (`rule: RN-01`), sigue `DRAFTED` | US1-CA04 |
| Observar sin comentario | `POST /{id}/return` con `{"comment":""}` | 422 `COMMENT_REQUIRED` (`rule: RN-08`) | US2-CA03 |
| Rol equivocado | aprobar una solicitud `VALIDATED` con `X-Rol: CREATOR` (con una `VERIFIED` responde 409, CR-001, R-19) | 403 `ROLE_NOT_ALLOWED` (`rule: RN-07`) | US2-CA09 |
| Reintento idempotente | repetir el paso 2 con la misma `Idempotency-Key` | misma respuesta 201, sin una segunda solicitud | R-05 |
| Sin identidad | cualquier llamada sin `X-Usuario` | 401 `IDENTITY_MISSING` | R-04 |
| Aprobar sin validar (CR-001) | aprobar una solicitud `VERIFIED` | 409 `TRANSITION_NOT_ALLOWED` | US2-CA08, US2-CA19 |
| Validar con otro rol (CR-001) | validar con `X-Rol: APPROVER` | 403 `ROLE_NOT_ALLOWED` (`rule: RN-13`) | US2-CA18 |

## 5. Regla de arquitectura en vivo

```bash
./gradlew test --tests '*ArchitectureTest'   # domain sin frameworks; un método por puerto de entrada
```

Para cambiar las credenciales de desarrollo, copiar `.env.example` a `.env` (opcional).

## 6. Apagar

```bash
docker compose down -v
```
