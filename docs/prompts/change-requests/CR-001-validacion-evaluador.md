# Change Request CR-001 – Validación del Evaluador antes de la aprobación

> Sesión 08. Aplicar **después** de cerrar la feature 001 (tag `v0.1.0`).
> El cambio entra por la especificación: actualizar primero `specs/001-.../spec.md` y después
> plan, tareas y código.
> Uso en Claude Code: `/speckit-specify Aplica el Change Request descrito en @docs/prompts/change-requests/CR-001-validacion-evaluador.md sobre la spec de la feature 001`

## Necesidad de negocio
Se agrega un nuevo nivel de autorización: un rol **Evaluador** que valida lo que el Creador
verificó, antes de que llegue al Aprobador.

`ELABORADO → VERIFICADO → VALIDADO → APROBADO | OBSERVADO | RECHAZADO`

- El Evaluador actúa solo sobre solicitudes VERIFICADAS: puede **validar**, **observar** o
  **rechazar**. Observar y rechazar exigen comentario.
- Validar pasa la solicitud a VALIDADO; observar la devuelve al Creador (OBSERVADO); rechazar
  la cierra (RECHAZADO) sin cambiar el catálogo.
- El Aprobador pasa a actuar solo sobre solicitudes VALIDADAS.
- Una solicitud observada por el Evaluador sigue el mismo camino de corrección: el Creador
  la corrige (sin comentario), vuelve a ELABORADO y la verifica de nuevo. El Evaluador sí deja
  comentario obligatorio al observar.
- El historial registra también la validación.

## Impacto en la constitución (paso 1 del CR)
Sin impacto en la constitución v1.0.0: el contexto permite que la especificación agregue otros
roles y estados entre la verificación y la aprobación sin enmendarla. Ningún principio se modifica (igual que el CR-001 del proyecto del curso).

## Origen
El rol Evaluador y el estado VALIDADO existen en el sistema real que sirve de fuente del
negocio (proceso del Plan Anual de Contrataciones).

## Resultado esperado
- Spec, plan, tareas y código actualizados; pruebas en verde; `/speckit-converge` en Converged.
- Tag `v0.2.0` y entrada en `CHANGELOG.md`.
