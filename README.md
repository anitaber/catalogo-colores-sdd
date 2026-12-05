# Catálogo de Colores del Bien — Proyecto Integrador SDD

Proyecto final del curso **AI-Spec Driven Development with Java** (Galaxy Training),
desarrollado con **GitHub Spec Kit** siguiendo el flujo:

`constitution → specify → clarify → plan → checklist → tasks → analyze → implement → converge → Change Request`

## Problema

| # | Problema | Ejemplo | Cómo lo resuelve el proyecto |
|---|---|---|---|
| 1 | Catálogo limitado, sin estándares técnicos | No se distingue un «rojo» de un RAL 3020 | 8 grupos de color con su formato |
| 2 | Valores que no respetan su estándar | CMYK `0,120,0,0` | Validación del valor según el grupo |
| 3 | Colores sin jerarquía clara | «Verde mar» sin «verde» | Color padre BASICO |
| 4 | Altas y cambios sin revisión ni rastro | Nadie aprueba, no se sabe quién ni cuándo | Flujo de solicitud e historial |

**Alcance v1:** 1 feature · 3 historias, todas implementadas (US1 y US2 en P1, US3 en P2)
· 2 roles · 8 grupos de color. **Fuera:** login real, frontend, nube, modificar o inactivar
colores (feature 002, propuesta).

## Caso de negocio

Una entidad pública necesita un **catálogo maestro de colores** para describir los bienes
que adquiere (cartuchos de tinta, mobiliario, uniformes, material dental). Cada color
pertenece a un **grupo de color** (Básico, Específico, RAL, PANTONE, VITA, CMYK, Índice de
color, Excepción) que define cómo se valida su valor y si puede o debe tener un **color
padre** Básico.

Ningún color entra al catálogo sin una **solicitud**: el **Creador** la elabora y la verifica
(el sistema valida los datos mínimos), el **Evaluador** la valida, observa o rechaza (CR-001) y
el **Aprobador** la aprueba, observa o rechaza. Al aprobarse, el color entra al catálogo con su
código y vigencia.

| Feature | Estado | Qué resuelve |
|---|---|---|
| `001-registro-aprobacion-colores` | Implementada (US1, US2 y US3; v0.1.0) | Registro de colores con reglas por grupo y color padre, flujo ELABORADO → VERIFICADO → VALIDADO → APROBADO / OBSERVADO / RECHAZADO, y consulta del catálogo |
| `002-modificacion-vigencia-colores` | Planificada como propuesta (solo especificación) | Modificar o inactivar colores aprobados |
| `CR-001` | Implementado sobre la 001 (v0.2.0) | Nuevo rol Evaluador (estado VALIDADO) antes del Aprobador |

## Estado

✅ Feature 001 y CR-001 implementados con Test-First: 296 pruebas (unitarias, de contrato, de
integración con MySQL y de arquitectura) y cobertura de líneas mayor que 80 %. Ver `specs/` y
`docs/bitacora-ia.md`.

| Pieza | Tecnología |
|---|---|
| Lenguaje y framework | Java 25 · Spring Boot 4 |
| API | REST, contrato primero: `api/openapi.yaml` (OpenAPI 3.1, código generado con openapi-generator) |
| Base de datos | MySQL 8.4 con migraciones Flyway |
| Arquitectura | Hexagonal en un solo módulo (`domain`, `application`, `infrastructure`), verificada con ArchUnit |
| Pruebas | JUnit 5 · Testcontainers · MockMvc · JaCoCo (≥ 80 %) · colección Postman con Newman |

## Cómo ejecutar

**Requisitos:** Docker y Docker Compose. Java 25 solo para correr las pruebas fuera de Docker.
Newman (`npm install -g newman`) para la colección Postman.

```bash
docker compose up --build                       # MySQL + aplicación; Flyway crea el esquema y los datos iniciales
curl -s http://localhost:8080/actuator/health   # → "status":"UP"

./gradlew check                                 # pruebas, ArchUnit, validación del contrato y JaCoCo ≥ 80 % (requiere Docker)

newman run docs/postman/catalogo-colores.postman_collection.json \
  -e docs/postman/catalogo-colores.postman_environment.json      # recorrido de la demo y casos límite

docker compose down -v                          # apagar y borrar la base
```

No hay login: cada llamada indica el usuario y su rol en las cabeceras `X-Usuario` y `X-Rol`
(`CREATOR`, `EVALUATOR` o `APPROVER`). Las operaciones que cambian datos piden además `Idempotency-Key`.

### Recorrido de la demo

| # | Paso | Llamada | Resultado |
|---|---|---|---|
| 1 | Datos iniciales | `GET /api/v1/colors?group=BASIC` | 12 colores `BAS-001`…`BAS-012`, Activos |
| 2 | El Creador registra «Turquesa» | `POST /api/v1/color-requests` | 201, `DRAFTED` |
| 3 | El Creador la verifica | `POST /api/v1/color-requests/{id}/verification` | 200, `VERIFIED` |
| 3b | El Evaluador la valida (CR-001) | `POST /api/v1/color-requests/{id}/validation` | 200, `VALIDATED` |
| 4 | El Aprobador la aprueba | `POST /api/v1/color-requests/{id}/approval` | 200, `APPROVED`; color `COL-000001` Activo con vigencia desde hoy |
| 5 | Consultar el catálogo | `GET /api/v1/colors?text=turquesa` | Aparece `COL-000001` |
| 6 | Ver el historial | `GET /api/v1/color-requests/{id}/history` | REGISTERED, VERIFIED, VALIDATED, APPROVED |

Los comandos `curl` de cada paso y los casos límite están en
`specs/001-registro-aprobacion-colores/quickstart.md`.

## Estructura

```
.specify/memory/constitution.md   # principios del proyecto
specs/NNN-<feature>/              # spec, plan, tasks y demás artefactos por feature
docs/prompts/                     # prompts de cada fase, usados con @ en Claude Code
docs/bitacora-ia.md               # qué propuso la IA y qué se aceptó, corrigió o rechazó
docs/analyze-report.md            # resultado de /speckit-analyze
docs/glossary.md                  # glosario negocio → código
docs/postman/                     # colección y entorno para Postman o Newman
api/openapi.yaml                  # contrato de la API (fuente del código generado)
src/main/java/pe/sdd/colorcatalog # domain · application · infrastructure (rest, persistence, config)
src/main/resources/db/migration   # esquema y datos iniciales (Flyway)
src/test/java                     # pruebas unitarias, de contrato, de integración y de arquitectura
```
