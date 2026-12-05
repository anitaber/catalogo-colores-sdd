<!--
Borrador de la IA para revisión de Anita (2026-12-05).
Leyenda de marcas (borrarlas al integrar, salvo que Anita quiera dejarlas):
  ✅ igual al profe = mismas reglas que su 06-implement.md (repo CURS-000687).
  ⚠️ distinto al profe = se aparta por la constitución o por una decisión de Anita.
Siglas: US = historia de usuario · FR = requisito funcional · RN = regla de negocio ·
D = decisión de clarify · TDD = desarrollo guiado por pruebas.
-->

# Prompt – Implementación de la feature 001: Registro y aprobación de colores del bien

> Entrada para `/speckit-implement` (Sesión 07).
> Uso en Claude Code (una fase por ejecución):
> `/speckit-implement Ejecuta la fase indicada siguiendo @docs/prompts/features/001-registro-aprobacion-colores/06-implement.md — Fase: <nombre de la fase>`
> La fuente de verdad son `spec.md`, `plan.md`, `research.md`, `data-model.md`, el contrato
> `api/openapi.yaml` y `tasks.md`. Este archivo solo fija **cómo** trabajar.
> **Precedencia**: la constitución (`.specify/memory/constitution.md`) prevalece sobre este prompt.

## Alcance de cada ejecución
<!-- ✅ igual al profe. -->
- Ejecuta **solo la fase indicada** en el mensaje (p. ej. «Fase 1 – Setup y Fase 2 –
  Fundacional», «Fase 3 – US1»). Orden: Setup → Fundacional → US1 → US2 → US3 → Pulido.
- Al llegar al **Checkpoint** de la fase: detente, muestra el resultado de las pruebas y espera
  mi revisión.
- No implementes nada que no esté en `tasks.md` (Principio VII). Si falta una tarea, propónla y
  espera confirmación.
- Antes de escribir código de un endpoint, el contrato `api/openapi.yaml` debe reflejarlo
  (Principio II). Si hay que cambiar el contrato, detente y propón el cambio.
- **Plan B**: si no alcanza el tiempo, la Fase 5 (US3) no se empieza; nunca queda a medias.

## Ciclo Test-First (Principio III, no negociable)
<!-- ✅ igual al profe. -->
- Orden dentro de cada historia: **prueba de contrato → prueba de dominio → prueba de caso de uso
  → prueba de integración → implementación**.
- Para cada tarea de prueba seguida de su implementación:
  1. Escribe la prueba.
  2. Ejecútala y **muéstrame que falla** (Rojo).
  3. Implementa lo mínimo para que pase (Verde).
  4. Refactoriza si hace falta, manteniendo las pruebas en verde.

## Reglas de código
- Respeta los paquetes y nombres del plan: **un solo módulo** con paquete raíz
  `pe.sdd.colorcatalog` y capas `domain`, `application` e `infrastructure` (`rest`,
  `persistence`, `config`), y el glosario de `data-model.md` §1.
  <!-- ⚠️ distinto al profe: él usa multi-módulo (Principio IV). -->
- Código, base de datos, configuración y API en **inglés**; mensajes al usuario en **español**
  (FR-018).
- `domain` en Java puro; reglas de negocio solo en el dominio. `application` **sin Spring**:
  transacciones con `jakarta.transaction.Transactional`; los beans se crean en
  `infrastructure.config` (R-01).
- Fechas: la fecha y hora actuales en la zona `app.time-zone` se pasan al dominio como parámetro
  (`LocalDate` para la vigencia, `OffsetDateTime` para el historial), nunca `now()` dentro del
  dominio (R-08).
  <!-- ⚠️ distinto al profe: sin ClockPort ni Instant (constitución). -->
- Código generado desde el contrato solo en `build/generated`; no se edita a mano ni se versiona.
- Versiones de dependencias y plugins solo en `gradle/libs.versions.toml`.
- Nombres de prueba que citan la regla o el escenario (p. ej.
  `US1_CA04_cmykAbove100_isRejected`, `RN08_comment1001_isRejected`).
- **Sin secretos en el repositorio**: `docker-compose.yml` solo con valores de desarrollo por
  defecto y `.env.example` con valores de ejemplo; `.env` no se versiona.
  <!-- ⚠️ distinto al profe: sin logs JSON, Checkstyle, SpotBugs ni formato automático (R-13, tiempo limitado). -->

## Al terminar cada tarea
<!-- ✅ igual al profe. -->
- Marca la tarea como `[x]` en `tasks.md`.

## Al terminar cada fase
- Ejecuta `./gradlew check` (pruebas unitarias, de contrato y de integración con
  Testcontainers — requiere Docker —, ArchUnit, `openApiValidate` y JaCoCo ≥ 80 %). En las fases
  de historia, valida además los pasos correspondientes de `quickstart.md`.
- Resume: tareas completadas, pruebas ejecutadas (verde/rojo), cobertura, archivos creados o
  modificados y cualquier desviación respecto del plan.
- Propón el mensaje de commit en Conventional Commits con los IDs de tarea, p. ej.
  `feat(catalog): T029-T049 registrar y verificar solicitudes (US1)`. **No hagas el commit**:
  lo hago yo tras revisar.
  <!-- ✅ igual al profe; coincide con nuestra regla de no commitear sin el «sí» de Anita. -->
- Registra la fase en `docs/bitacora-ia.md` (qué se aceptó, corrigió o rechazó).

## Si encuentras una diferencia con la spec, el plan o el contrato
<!-- ✅ igual al profe. -->
No la resuelvas en el código. Detente y repórtala indicando el artefacto y la sección; la
corrección se hace primero en la spec, el plan o el contrato (Principio I). Si es una regla de
negocio, la decide Anita.
