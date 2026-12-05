# Prompt – Clarificación de la feature 001: Registro y aprobación de colores del bien

> Entrada para `/speckit-clarify` (Sesión 04).
> Uso en Claude Code: `/speckit-clarify Clarifica la spec usando como foco y fuente de decisiones @docs/prompts/features/001-registro-aprobacion-colores/02-clarify.md`
> Este archivo es el **registro de decisiones de negocio**: lo redacta y aprueba la dueña del
> producto, no la IA.

## Foco de la clarificación
Reglas del catálogo (unicidad, color padre, vigencia) y del flujo de la solicitud. No abordar
decisiones técnicas (base de datos, API, frameworks): esas van en el plan.

## Decisiones de negocio
Usa estas respuestas cuando la pregunta coincida. Si surge una pregunta que **no** está aquí,
pregúntala y espera mi respuesta; no la decidas por tu cuenta.

| # | Pregunta | Opciones consideradas | Decisión |
|---|---|---|---|
| D1 | Si el color padre deja de estar vigente entre la verificación y la aprobación, ¿qué pasa al aprobar? | A) Se aprueba igual · B) La aprobación se rechaza y el Aprobador debe observar la solicitud para que el Creador elija otro padre | ⏳ Pendiente |
| D2 | Si dos solicitudes con la misma denominación se verifican a la vez, ¿cómo se evita que ambas queden aprobadas? | A) Al aprobar se vuelve a comprobar que la denominación no exista en el catálogo vigente; la segunda aprobación se rechaza · B) Se permite (como el sistema actual) | ⏳ Pendiente |
| D3 | ¿Pueden dos colores del catálogo tener el mismo valor (por ejemplo, dos `#FF0000`)? | A) No: el valor también es único entre los colores vigentes · B) Sí, si la denominación es distinta | ⏳ Pendiente |
| D4 | La denominación única, ¿se compara solo con los colores Activos o también con los Inactivos? | A) Solo Activos (supuesto de la spec) · B) Activos e Inactivos | ⏳ Pendiente |
| D5 | Al crear un color, ¿la fecha de vigencia hasta se puede informar o queda siempre vacía? | A) Opcional (supuesto de la spec) · B) Siempre vacía al crear; solo se informa con una modificación | ⏳ Pendiente |
| D6 | Un Creador, ¿puede ver las solicitudes de otros Creadores? | A) Solo las suyas · B) Todas, en solo lectura | ⏳ Pendiente |
| D7 | Las 4 excepciones (Transparente, Bicolor, Tricolor y Multicolor) vienen cargadas y protegidas: ¿el Creador puede registrar colores del grupo EXCEPCION? | A) No: solo existen las 4 cargadas · B) Sí, otras excepciones distintas | ⏳ Pendiente |

## Resultado esperado
- Sección `## Clarifications` con la sesión de hoy y cada pregunta → respuesta.
- Reglas, escenarios, casos límite y criterios de éxito actualizados con las decisiones (no
  solo listadas al final).
- **Cero** marcadores `[NEEDS CLARIFICATION]` en la spec.
