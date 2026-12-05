<!--
Borrador de la IA para revisión de Anita (2026-12-05).
Leyenda de marcas (borrarlas al integrar, salvo que Anita quiera dejarlas):
  ✅ igual al profe = misma estructura que su 05-tasks.md (repo CURS-000687).
  ⚠️ distinto al profe = se aparta por la constitución o por una decisión de Anita.
  💡 propuesta     = sugerencia de la IA que Anita debe confirmar o cambiar.
Siglas: US = historia de usuario · CA = criterio de aceptación · FR = requisito funcional ·
RN = regla de negocio · SC = criterio de éxito · D = decisión de clarify · MVP = producto mínimo
viable · TDD = desarrollo guiado por pruebas · CI = integración continua.
-->

# Prompt – Tareas de la feature 001: Registro y aprobación de colores del bien

> Entrada para `/speckit-tasks` (Sesión 06).
> Uso en Claude Code: `/speckit-tasks Genera el backlog usando como entrada @docs/prompts/features/001-registro-aprobacion-colores/05-tasks.md`
> Las tareas se derivan de `plan.md`, `spec.md`, `data-model.md`, `research.md`, `quickstart.md`
> y el contrato `api/openapi.yaml`; este archivo solo fija **cómo** organizarlas.
> **Precedencia**: la constitución prevalece sobre este prompt. Ninguna tarea agrega reglas que no
> estén en la spec (D1–D31).

## Organización
<!-- ✅ igual al profe: Setup → Fundacional → una fase por historia → Pulido, con Checkpoints. -->
- Fases: **Setup** → **Fundacional** (bloquea todas las historias) → una fase por historia en orden
  de prioridad → **Pulido**.
- Orden de las historias (decisión de Anita): **US1 → US2 → US3**.
  - P1: **US1** (registrar, editar, verificar y eliminar) y **US2** (aprobar, observar, rechazar y
    corregir). Juntas forman el **MVP**.
  - P2: **US3** (consultar el catálogo, las solicitudes y el historial).
  - **Plan B**: si no alcanza el tiempo, la US3 queda **sin empezar** (nunca a medias) y se
    reconoce como brecha en `/speckit-converge`.
- **Setup** incluye: proyecto Gradle de **un solo módulo** (`settings.gradle.kts`,
  `build.gradle.kts`, `gradle/libs.versions.toml`, Gradle Wrapper), plugins obligatorios
  (openapi-generator, Flyway, JaCoCo), generación desde `api/openapi.yaml` (R-03),
  `docker-compose.yml`, `Dockerfile`, `.env.example` y `application.yml`.
  <!-- ⚠️ distinto al profe: un solo módulo (Principio IV), sin build-logic ni perfiles de seguridad. -->
- **Fundacional** incluye: `RequestStatus` y su máquina de transiciones, `Role`, `Actor`,
  excepciones de dominio con `code` y `rule`, puertos de salida en `domain.port`, migraciones
  `V1` (esquema) y `V2` (datos iniciales, FR-017, D8, D23), identidad por `X-Usuario`/`X-Rol`
  (401), manejo de errores RFC 9457, idempotencia (`Idempotency-Key`), historial de solo
  inserción, contador de códigos `COL-`, base de Testcontainers `mysql:8.4` y la prueba de
  arquitectura.
  <!-- ⚠️ distinto al profe: sin seguridad JWT, sin ClockPort, sin correlation-id, sin trigger de historial (research R-04, R-08, R-09). -->
- Cada historia debe poder implementarse, probarse y demostrarse de forma independiente; cada
  fase termina con un **Checkpoint** verificable (pruebas en verde y, cuando aplique, el paso
  correspondiente de `quickstart.md`).

## Formato de cada tarea
<!-- ✅ igual al profe. -->
`- [ ] T0xx [P] [USx] Descripción con la ruta exacta del archivo`
- `[P]` solo si es paralelizable (archivos distintos y sin dependencias pendientes).
- `[USx]` en toda tarea de una historia; las de Setup, Fundacional y Pulido no llevan historia.
- Cada tarea de prueba cita el criterio o la regla que prueba (p. ej. `US1-CA04`, `RN-01`).
- Rutas reales del plan (un solo módulo, paquete `pe.sdd.colorcatalog`):
  - `src/main/java/pe/sdd/colorcatalog/domain/{model,rule,exception,port}/...`
  - `src/main/java/pe/sdd/colorcatalog/application/{usecase,service,idempotency}/...`
  - `src/main/java/pe/sdd/colorcatalog/infrastructure/{rest,persistence,config}/...`
  - `src/main/resources/db/migration/V*__*.sql` y `src/main/resources/application.yml`
  - `src/test/java/pe/sdd/colorcatalog/{domain,application,integration,architecture}/...`
  - `api/openapi.yaml` y `docs/postman/`

## Reglas obligatorias (Constitución)
- **Test-First (Principio III)**: dentro de cada historia, el orden es **prueba de contrato →
  prueba de dominio → prueba de caso de uso → prueba de integración → implementación**. Cada prueba
  va antes que la implementación que la satisface y debe fallar primero. Ninguna prueba es
  opcional; cada criterio de aceptación (32 en total) tiene al menos una prueba.
  <!-- ✅ igual al profe (decisión de Anita): la prueba de contrato va primero. -->
- Pruebas unitarias de dominio por regla de negocio, incluidos los valores frontera: CMYK 100 /
  101; comentario 1000 / 1001 y solo espacios (D26); denominación 150 / 151 (D15); INDICE_COLOR 80
  / 81 (D27); vigencia hasta igual a hoy / ayer (D16); «Marrón» frente a «  marron » (D14);
  valores en minúsculas convertidos a mayúsculas (D22).
- Pruebas de integración con Testcontainers (`mysql:8.4`, H2 prohibido) por criterio de
  aceptación (`USx-CAyy`).
- Tareas explícitas para:
  - **concurrencia**: dos aprobaciones simultáneas no dejan dos Activos con la misma denominación
    (`active_name`, R-07) ni repiten un código `COL-` (contador, R-06);
  - **idempotencia**: repetir cada POST con la misma `Idempotency-Key` no duplica efectos; otra
    petición con la misma clave → 422 (R-05, caso límite de acciones repetidas);
  - **inmutabilidad del historial** y una entrada por acción (FR-012, D13, D25);
  - **identidad y permisos**: 401 sin identidad, 403 por rol o pertenencia (RN-06, RN-07, D17);
  - **rendimiento** del catálogo: consulta filtrada < 2 s con ≥ 1000 colores (SC-006);
  - **arquitectura** (ArchUnit): `domain` sin frameworks y `application` sin Spring (R-01, R-13);
  - **SC-005**: todo color `COL-` tiene solicitud de origen.
- Cobertura JaCoCo **80 % de líneas** en `check` (el build falla si no se cumple).
  <!-- ⚠️ distinto al profe: él pide 90 % en dominio y aplicación; nuestra constitución fija 80 %. -->
- Ninguna tarea fuera del alcance de la spec (Principio VII). US2-CA11 está en la feature 002
  (D29): no lleva tarea en esta feature.

## Pulido
- Colección Postman/Newman en `docs/postman/` derivada del contrato, con el recorrido de
  `quickstart.md`.
- `docs/glossary.md` (glosario negocio → código, `data-model.md` §1).
- `README.md`: cómo levantar, probar y recorrer la demo.
- Validación final de `quickstart.md` de punta a punta.
<!-- 💡 propuesta: el CHANGELOG.md y el tag v0.1.0 no son tareas: se hacen al integrar a main (constitución, gate de cierre). -->

## Trazabilidad
<!-- ✅ igual al profe. -->
- Al final de `tasks.md`, una **matriz de trazabilidad**: cada FR-xxx, RN-xx y SC-xxx → tareas →
  pruebas (cadena FR → historia → tarea → prueba → commit, Principio VI).
- Sección de **dependencias y orden de ejecución**, indicando qué puede avanzar en paralelo una
  vez terminada la fase Fundacional (US2 depende de US1 para tener solicitudes VERIFICADO; US3
  usa datos de US1 y US2).
- Los commits de implementación citarán la tarea (p. ej. `feat(domain): reglas de valor RN-01
  (T021)`).
