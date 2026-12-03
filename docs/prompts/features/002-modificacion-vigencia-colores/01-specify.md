# Prompt – Especificación de la feature 002 (PROPUESTA): Modificación y vigencia de colores

> Entrada para `/speckit-specify` (Sesión 03).
> Uso en Claude Code: `/speckit-specify Especifica la feature usando como entrada @docs/prompts/features/002-modificacion-vigencia-colores/01-specify.md`
> Solo **necesidad de negocio**: no incluir tecnologías, endpoints, tablas ni nombres de clases.
> **Estado: propuesta.** Se especifica para mostrar la evolución del producto; su
> implementación queda fuera del alcance del proyecto integrador.
> Depende de la feature 001 (catálogo, solicitudes y flujo de aprobación).

## Nombre corto de la feature
modificacion-vigencia-colores

## Necesidad de negocio
Los colores ya aprobados del catálogo (registros) necesitan mantenimiento: corregir su
denominación, valor, color padre o vigencia, o darlos de baja. Ningún cambio se hace
directamente sobre el catálogo: se solicita con una **solicitud de modificación** (tipo de
acción «Modificación») que sigue el **mismo flujo de la feature 001**
(ELABORADO → VERIFICADO → APROBADO | OBSERVADO | RECHAZADO, con corrección y eliminación).

Reglas del sistema real:
- El Creador registra la solicitud de modificación sobre un color existente del catálogo. La
  solicitud guarda los **datos actuales** y los **datos propuestos**.
- Se pueden modificar: denominación, valor, color padre y vigencia.
- El **código** del color no se modifica nunca.
- Los datos propuestos deben cumplir las mismas reglas por grupo de color y de color padre de
  la feature 001.
- En la modificación, la **fecha de vigencia desde es obligatoria** (el color ya tiene una
  vigencia real).
- **Inactivar** un color es una modificación de su vigencia (se informa la fecha hasta): el
  registro pasa de **Activo** a **Inactivo**, deja de poder seleccionarse, pero sigue siendo
  consultable con su historial.
- Los colores de **Excepción del sistema (protegidos)** no se pueden modificar: al aprobar, el
  sistema rechaza la operación.
- Si la solicitud no tiene un color del catálogo asociado, no se puede aprobar.
- Al aprobarse, el cambio se aplica al color y queda en el historial.

### Preguntas abiertas para clarify
- Si se quiere inactivar un color BASICO que tiene colores hijos vigentes, ¿se impide, se
  permite dejando a los hijos sin padre vigente, o se permite con una advertencia?

## Historias sugeridas
- P1: Solicitar la modificación de un color vigente y aprobarla.
- P2: Inactivar un color, resolviendo qué pasa con los BASICO que tienen hijos vigentes.
- P3: Consultar la evolución de un color (datos anteriores y nuevos de cada modificación).

## Fuera de alcance
- Seguridad, notificaciones y frontend.

## Indicaciones para la spec
- Historias priorizadas con escenarios Dado / Cuando / Entonces, FR-xxx, RN-xx y SC-xxx sin
  tecnología.
