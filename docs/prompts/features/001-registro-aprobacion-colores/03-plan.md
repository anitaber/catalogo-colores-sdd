<!--
Revisado por Anita el 2026-12-05: decisiones P1–P5 tomadas.
Leyenda de marcas (borrarlas al integrar, salvo que Anita quiera dejarlas):
  ✅ decidido   = ya está en la constitución v1.0.1 o lo decidió Anita.
  💡 propuesta  = sugerencia de la IA, técnica, que Anita debe confirmar o cambiar.
  ⏳ decide Anita = decisión abierta: la IA no la toma.
  ⚠️ distinto al profe = se aparta del 04-plan.md del profesor (repo CURS-000687, rama master).
Siglas: FR = requisito funcional · RN = regla de negocio · SC = criterio de éxito ·
US = historia de usuario · CA = criterio de aceptación · D = decisión de negocio de clarify ·
API = interfaz de programación de aplicaciones · REST = estilo de API sobre HTTP ·
DTO = objeto de transferencia de datos · JPA = persistencia de Java · MVP = producto mínimo viable.
-->

# Prompt – Plan técnico de la feature 001: Registro y aprobación de colores del bien

> Entrada para `/speckit-plan` (Sesión 05).
> Uso en Claude Code: `/speckit-plan Genera el plan técnico usando como entrada @docs/prompts/features/001-registro-aprobacion-colores/03-plan.md`
> Aquí sí va la **tecnología** (el *cómo*). El *qué* ya está en `spec.md` (clarificada) y no
> debe cambiar en este paso.
> **Precedencia**: la constitución (`.specify/memory/constitution.md`) prevalece sobre este
> prompt. Si encuentras un conflicto, aplica la constitución y repórtalo.
> Son decisiones técnicas del equipo: documéntalas; **no inventes** decisiones nuevas. Si falta
> una, pregúntala.

<!-- ✅ igual al profe: en su rama más reciente (002-delegacion-aprobaciones) renumeró sus prompts a
03-plan y 04-checklist, con el checklist DESPUÉS del plan, como manda nuestra constitución v1.0.1. -->

## Stack (constitución v1.0.1) ✅
- Java 25 (toolchain de Gradle) y Spring Boot 4.x: Web MVC, Data JPA, Bean Validation y Actuator.
  <!-- ⚠️ distinto al profe: sin Spring Security / OAuth2 Resource Server (la seguridad está fuera de alcance). -->
- MySQL 8.4 con migraciones Flyway (`ddl-auto=validate`).
  <!-- ⚠️ distinto al profe: él usa PostgreSQL 16; aquí MySQL, base liviana que recomendó el profe para los proyectos de los alumnos. -->
- Contrato OpenAPI 3.1 en `api/openapi.yaml`, escrito **antes** del código (Principio II, API-First).
  - ✅ Decisión de Anita (P2, como el profe): interfaces y DTOs **generados** con el plugin
    `org.openapi.generator` (generador `spring`, `interfaceOnly=true`, `useJakartaEe=true`) en
    `build/generated` (no versionado); los controladores implementan esas interfaces. Verificar
    en `research.md` la compatibilidad del generador con Spring Boot 4.
- Build: **un solo proyecto** Gradle con Kotlin DSL y Gradle Wrapper versionado.
  - 💡 propuesta: Version Catalog `gradle/libs.versions.toml` sí; sin `build-logic/` ni
    convention plugins. <!-- ⚠️ distinto al profe: él usa convention plugins, Build Cache y Configuration Cache para su multi-módulo; aquí sobran con un solo módulo. -->
- Docker:
  - `docker-compose.yml` con app + `mysql:8.4`; `docker compose up` levanta todo y aplica Flyway
    sin pasos manuales.
  - Dockerfile multi-stage: compilación con `eclipse-temurin:25-jdk` y ejecución con
    `eclipse-temurin:25-jre`, usuario no root.
  <!-- ⚠️ distinto al profe: él nombra el archivo compose.yaml; la constitución y el S09 dicen docker-compose.yml. -->
- Pruebas: JUnit 5, AssertJ, Mockito, Testcontainers con `mysql:8.4` (**H2 prohibido**), ArchUnit,
  JaCoCo (80 % de líneas, el build falla si no se cumple), Postman/Newman y `curl`.

## Arquitectura ✅ (Principio IV)
Hexagonal en **un solo módulo**, con capas separadas por paquete. Paquete raíz: ✅ `pe.sdd.colorcatalog`
(decisión de Anita, P3; sigue el formato del profe `pe.<organización>.<dominio>` y no usa el
nombre de la entidad real).
<!-- ⚠️ distinto al profe: él usa multi-módulo (:domain, :application, :adapters:in-rest, :adapters:out-persistence, :bootstrap). La constitución lo descartó por complejidad (prueba de concepto). -->

- `domain` (Java puro, **sin** Spring, JPA ni Jackson): agregado de la solicitud de color, el
  registro del catálogo, los grupos de color con su regla de valor y de color padre, la máquina de
  estados, la entrada de historial y las excepciones de dominio con `code` y `rule` (la RN de origen).
  Glosario de nombres: el de la constitución (`ColorRequest`, `Color`, `ColorGroup`,
  `RequestHistory`, `RecordStatus`…).
  - 💡 propuesta (OCP, abierto/cerrado): una regla de valor por grupo de color, para agregar un
    grupo sin modificar los demás.
- `application`:
  - **Puertos de entrada**: **un caso de uso por operación**, con una sola operación cada uno
    (Principio VIII: SRP = responsabilidad única, ISP = segregación de interfaces): registrar,
    editar (en ELABORADO u OBSERVADO; editar una OBSERVADO es corregirla, D12), verificar,
    eliminar, aprobar, observar, rechazar y las consultas de la US3.
    <!-- ⚠️ distinto al profe: él agrupa los puertos por actor (ManageOrderUseCase, ApproveOrderUseCase, QueryOrderUseCase); la constitución v1.0.1 exige uno por operación. -->
  - **Puertos de salida** (DIP = inversión de dependencias): repositorio de solicitudes,
    repositorio del catálogo, generador del código correlativo e idempotencia
    (`IdempotencyPort`). **Sin** `ClockPort`.
  - `@Transactional` solo en `application`, justificado en el plan.
- `infrastructure`:
  - `rest`: controladores que dependen **solo** de los puertos de entrada; manejo de errores
    RFC 9457 (Problem Details), con mensajes en español.
  - `persistence`: entidades JPA, repositorios Spring Data, adaptadores de los puertos de salida,
    mapeo dominio ↔ entidad y migraciones Flyway.
  - `config`: configuración de Spring y wiring.
- Convención de nombres (como el profe): puertos de entrada con sufijo `UseCase`, puertos de
  salida con sufijo `Port`, implementaciones con sufijo `Adapter`.
- Las reglas de negocio viven **solo** en `domain`; nunca en un controlador ni en un repositorio.

## Decisiones de diseño
- **Identidad del usuario** — ✅ Decisión de Anita (P1): **opción A, cabeceras `X-Usuario` y
  `X-Rol`**. La constitución dice que los usuarios ya están autenticados por un sistema externo y
  que la seguridad está fuera de alcance: las cabeceras simulan esa identidad ya autenticada.
  Documentar en `research.md` las tres opciones y el riesgo aceptado (el cliente puede
  falsificarlas):
  - A) Cabeceras simples `X-Usuario` y `X-Rol` (CREADOR / APROBADOR) en cada petición. Es lo más
    simple para la demo con Postman, pero el cliente puede falsificarlas (aceptable en una prueba
    de concepto sin seguridad).
  - B) JWT (token firmado) con OAuth2 Resource Server, como el profe: más realista, pero
    agrega Spring Security, generación de tokens y más pasos en la demo.
    <!-- ⚠️ distinto al profe: él usa JWT porque su constitución lo exige; la nuestra deja la seguridad fuera de alcance. -->
  - C) Usuarios y roles fijos en la configuración (por ejemplo, `creador1`, `aprobador1`), y
    la petición solo envía el usuario.
  - En cualquier opción, la falta o la invalidez de la identidad devuelve un error definido en
    el contrato.
- **Concurrencia**: **sin** bloqueo optimista (decisión de la constitución para la prueba de
  concepto). Documentar el riesgo conocido en `research.md`. Si clarify pide comprobar algo de
  nuevo al aprobar (D2), indicarlo como regla del dominio, no como bloqueo.
  <!-- ⚠️ distinto al profe: él usa @Version → HTTP 409. -->
- **Fechas**: **sin** `ClockPort`. 💡 propuesta: `application` toma la fecha actual y se la
  pasa al dominio, para que las pruebas del dominio no dependan del reloj.
  <!-- ⚠️ distinto al profe: él usa Instant UTC + ClockPort. -->
- **Idempotencia** — ✅ Decisión de Anita (P4, como el profe): cabecera `Idempotency-Key`
  (obligatoria) en todas las operaciones POST que crean o cambian de estado una solicitud;
  se guarda `(usuario, operación, clave) → (huella del cuerpo, respuesta)` en la misma
  transacción que la operación. Repetir la misma clave con el mismo cuerpo devuelve la respuesta
  original; con otro cuerpo, error de negocio `IDEMPOTENCY_KEY_REUSED`. Sin clave, error 400.
- **Código correlativo del registro y número de la solicitud**: el formato sale de la spec
  clarificada. El plan solo decide **cómo** se genera (💡 propuesta: tabla contador en la misma
  transacción de la aprobación, para que no queden huecos).
- **Historial**: solo inserción, en la misma transacción que el cambio de estado.
  💡 propuesta: sin trigger de base de datos (más simple); la inmutabilidad se prueba desde el
  dominio y la persistencia. <!-- ⚠️ distinto al profe: él usa un trigger que impide UPDATE/DELETE. -->
- **Semilla inicial** (FR-017): migración Flyway versionada (por ejemplo, `V2__seed_*.sql`)
  con los 8 grupos de color, los 12 BASICO y las 4 excepciones protegidas, todos Activos.
  Documentar en `data-model.md` cómo encaja la semilla con la regla «ningún color sin solicitud
  aprobada» (según cómo quedó la spec clarificada).

## Convención de idioma ✅ (Principio VII)
Código, base de datos, configuración y API en **inglés**; mensajes al usuario y documentación de
negocio en **español**. En `data-model.md`, el **glosario spec → código**, alineado con el de la
constitución y con `docs/glossary.md`, ampliado con los términos nuevos (acciones del historial,
códigos de error).

## API REST (Principio II, API-First)
💡 propuesta de rutas, siguiendo la convención del profe. Todo bajo `/api/v1`; confirmar nombres:
- Solicitudes: `POST /api/v1/color-requests` (registrar), `PUT /{id}` (editar),
  `GET /{id}`, `GET ?status=` (mis solicitudes), `POST /{id}/verification`,
  `POST /{id}/approval`, `POST /{id}/return` (observar), `POST /{id}/rejection`,
  `POST /{id}/deletion` (eliminar lógico; corregir una OBSERVADO es el mismo `PUT /{id}`, D12), `GET /{id}/history`,
  `GET /pending` (pendientes del Aprobador).
- Catálogo: `GET /api/v1/colors?group=&parent=&status=&text=` y `GET /api/v1/colors/{code}`
  (detalle con colores hijos).
- Colecciones paginadas con `page` y `size` (💡 máximo 100, como el profe).
- Errores RFC 9457 (`application/problem+json`) con `code` (código de negocio estable) y `rule`
  (por ejemplo, `RN-04`). 💡 Códigos HTTP como el profe: 400 validación, 403 rol o pertenencia,
  404 no encontrado, 409 transición inválida o estado final, 422 regla de negocio.
  💡 Faltan las cabeceras de identidad (`X-Usuario`, `X-Rol`) → 401, como el profe sin token.
- La advertencia de FR-006 (color sin padre) se devuelve en la respuesta exitosa de verificar,
  no como error.

## Persistencia
💡 propuesta: tablas `color_request`, `color`, `color_group`, `request_history`, un contador
para el correlativo e `idempotency_record`. Índices para los filtros de la US3 y para «mis solicitudes» y «pendientes».
El detalle lo decide el plan en `data-model.md` (modelo relacional en Mermaid).

## Fuera de alcance ✅
Frontend, nube, seguridad, observabilidad (solo Actuator health para el `docker compose`) y
mensajería. Sin bloqueo optimista y sin puerto de reloj.
<!-- ⚠️ distinto al profe: él incluye Micrometer, OpenTelemetry y logs JSON. -->

## Estrategia de pruebas ✅ (Principio III, Test-First)
- **Unitarias de dominio** (JUnit 5 + AssertJ, sin Spring ni mocks), por regla de negocio,
  incluidos los valores frontera (CMYK 100/101, comentario de 1000/1001 caracteres).
- **Casos de uso** con dobles de los puertos de salida (Mockito o un adaptador en memoria).
- **Integración**: `@SpringBootTest` + MockMvc + Testcontainers `mysql:8.4`, **una prueba por
  criterio de aceptación** (US1-CA01…, US2-CA01…).
- **Arquitectura** (ArchUnit): `domain` sin frameworks; `domain` y `application` sin
  dependencias hacia `infrastructure`; el controlador solo usa puertos de entrada; un método
  público por puerto de entrada.
- **Funcionales**: colección Postman en `docs/postman/`, derivada del contrato, ejecutable con
  Newman; `curl` en `quickstart.md`.
- Cobertura JaCoCo: 80 % de líneas global; el build falla si no se cumple.
  <!-- ⚠️ distinto al profe: él exige 90 % en domain/application y agrega Checkstyle, SpotBugs y Spotless. -->
- Nombres de prueba que citan el criterio o la regla (por ejemplo,
  `US1_CA04_cmykAbove100_isRejected`, `RN08_commentOver1000Chars_isRejected`; los números de CA se ajustan a la spec clarificada).

## Reglas de negocio
**No** las define este prompt: el plan las toma de la `spec.md` ya clarificada (FR, RN y
D1–D13). Si encuentras un vacío de negocio, **repórtalo** en lugar de decidirlo.

## Resultado esperado
- **Alcance**: el plan cubre las **tres historias, US1, US2 y US3**, en ese orden, con sus
  pruebas (incluidas FR-013 a FR-016 y US3-CA01 a US3-CA07). Plan B, solo si no alcanza el
  tiempo: la US3 queda sin empezar, nunca a medias, y se reconoce como brecha en converge.
- `plan.md` con **Constitution Check** (revisión contra la constitución) que recorra los
  **8 principios**, antes y después del diseño, tabla de trazabilidad operación → FR/RN y
  **Complexity Tracking** (registro de complejidad justificada) para toda complejidad o
  desviación.
- `research.md`: cada decisión en formato *Decisión / Razón / Alternativas*, incluidas:
  - la identidad del usuario (con la opción que elija Anita);
  - MySQL + Testcontainers frente a H2;
  - hexagonal en un módulo frente a multi-módulo y frente a capas simples;
  - sin bloqueo optimista ni reloj (riesgo aceptado);
  - **por qué Spec Kit, y qué se tomaría de Kiro, OpenSpec o BMAD** (opinión de Anita, P5):
    Spec Kit, porque es el del curso, se integra con Claude Code y su flujo por fases
    (specify → clarify → plan → tasks → implement) deja trazabilidad en el repositorio. De Kiro
    tomaría los requisitos en formato EARS y los *hooks* que automatizan revisiones; de OpenSpec,
    el manejo de cambios como propuestas con delta, útil para el Change Request; de BMAD, los
    agentes con roles separados (analista, arquitecto, scrum master);
  - la idempotencia con `Idempotency-Key` y la generación de código desde OpenAPI, como el profe;
- `data-model.md`: glosario, modelo de dominio, máquina de estados, validaciones con su RN de
  origen, modelo relacional (Mermaid), catálogo de errores y **cómo se carga la semilla con Flyway**.
- Contrato en `api/openapi.yaml`; `contracts/` solo con una referencia a él (como el profe).
- `quickstart.md`: `docker compose up` y un recorrido con `curl` y Postman de punta a punta
  (registrar → verificar → aprobar → consultar el catálogo), más un caso límite, para la demo de
  4 minutos.
- No modificar `spec.md`.
