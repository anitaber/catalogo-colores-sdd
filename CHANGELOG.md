# Changelog

Todos los cambios relevantes de este proyecto. Formato basado en
[Keep a Changelog](https://keepachangelog.com/es-ES/1.1.0/); versionado semántico.

## [Unreleased]

## [0.2.0] - 2026-12-05

### Changed — CR-001: validación del Evaluador

Cambio sobre la feature 001: `specs/001-registro-aprobacion-colores/` (sesión de clarificación
CR-001; research R-16 a R-20). Solicitud: `docs/prompts/change-requests/CR-001-validacion-evaluador.md`.

- Nuevo rol **Evaluador** (`EVALUATOR`) y nuevo estado **VALIDADO** (`VALIDATED`). Flujo:
  ELABORADO → VERIFICADO → VALIDADO → APROBADO.
- El Evaluador valida, observa o rechaza las solicitudes verificadas (RN-13); el Aprobador
  aprueba, observa o rechaza solo las validadas (RN-07). Observar y rechazar piden el mismo
  comentario que antes (RN-08).
- Nueva operación `POST /api/v1/color-requests/{id}/validation`, idempotente. Aprobar una
  solicitud verificada responde 409 `TRANSITION_NOT_ALLOWED`; un rol que no corresponde al
  estado responde 403 `ROLE_NOT_ALLOWED` con la regla RN-13 o RN-07.
- El historial registra la validación (acción `VALIDATED`) con el usuario y el rol.
- Contrato `api/openapi.yaml` 1.1.0, compatible y en `/api/v1`. Sin migración de base de datos:
  las solicitudes verificadas que ya existían esperan al Evaluador.
- Regresión: las pruebas del Aprobador ahora parten de una solicitud validada; el resto de la
  001 sigue igual. Colección Postman con el paso «Validar». 296 pruebas y cobertura de líneas de
  96,4 %.

## [0.1.0] - 2026-12-05

### Added — Feature 001: registro y aprobación de colores

Especificación: `specs/001-registro-aprobacion-colores/`. Contrato: `api/openapi.yaml` (`/api/v1`).

- **US1** Registrar, editar, verificar y eliminar una solicitud de color. La verificación valida
  el valor según el grupo (BASICO, HEXADECIMAL, RAL, PANTONE, VITA, CMYK, COLOR_INDEX y
  Excepción), el color padre BASICO y la denominación única entre los colores activos, y reporta
  todas las reglas incumplidas juntas. Si falta el color padre recomendado, avisa sin bloquear.
- **US2** Aprobar, observar o rechazar una solicitud verificada; observar y rechazar piden un
  comentario de hasta 1000 caracteres. Al aprobar se crea el color del catálogo con código
  `COL-000001` en adelante. Una solicitud observada se corrige y se vuelve a verificar.
- **US3** Consultar el catálogo con filtros y paginación, el detalle de un color con sus hijos,
  las solicitudes con filtros y el historial de cada solicitud. Si no hay resultados, la
  respuesta lo indica con un mensaje. Con 1000 colores, la consulta responde en menos de
  2 segundos (SC-006).
- Datos iniciales: los 8 grupos de color, los 12 colores BASICO y los 4 colores de Excepción,
  que están protegidos.
- Historial de solo inserción, escrito en la misma transacción que cada cambio.
- Número de solicitud y código de color sin huecos. Repetir una acción con la misma
  `Idempotency-Key` no la duplica.
- Identidad por las cabeceras `X-Usuario` y `X-Rol` (Creador o Aprobador), sin autenticación.
  Solo el Creador de una solicitud la edita, verifica, corrige o elimina; solo un Aprobador
  decide sobre ella (RN-06, RN-07).
- Errores RFC 9457 (Problem Details), en español y con un código estable, también para una ruta
  inexistente, un método o un tipo de contenido no soportado y los errores inesperados.
- Entorno local con `docker compose` (app + MySQL 8.4), colección Postman para Newman y
  glosario negocio → código en `docs/glossary.md`.
- Calidad: 260 pruebas (unitarias, de contrato, de integración con Testcontainers y de
  arquitectura con ArchUnit) y cobertura de líneas de 96,3 %.

[Unreleased]: https://github.com/anitaber/catalogo-colores-sdd/compare/v0.2.0...HEAD
[0.2.0]: https://github.com/anitaber/catalogo-colores-sdd/compare/v0.1.0...v0.2.0
[0.1.0]: https://github.com/anitaber/catalogo-colores-sdd/releases/tag/v0.1.0
