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
| D1 | Si el color padre deja de estar vigente entre la verificación y la aprobación, ¿qué pasa al aprobar? | A) Se aprueba igual · B) La aprobación se rechaza y el Aprobador debe observar la solicitud para que el Creador elija otro padre | **A** — Se aprueba igual: el color padre solo se valida al registrar/editar. *(Fuente: sistema real.)* |
| D2 | Si dos solicitudes con la misma denominación se verifican a la vez, ¿cómo se evita que ambas queden aprobadas? | A) Al aprobar se vuelve a comprobar que la denominación no exista en el catálogo vigente; la segunda aprobación se rechaza · B) Se permite (como el sistema actual) | **A** — Al aprobar se vuelve a comprobar que la denominación no exista en un color Activo; si existe, la aprobación se rechaza y la solicitud sigue VERIFICADO. *(Fuente: documentación del sistema real, que exige la denominación única entre los colores vigentes. Corregida el 2026-12-05: antes decía B y chocaba con RN-04.)* |
| D3 | ¿Pueden dos colores del catálogo tener el mismo valor (por ejemplo, dos `#FF0000`)? | A) No: el valor también es único entre los colores vigentes · B) Sí, si la denominación es distinta | **B** — Sí: solo la denominación es única; el valor puede repetirse. *(Fuente: sistema real; no existe regla de unicidad del valor.)* |
| D4 | La denominación única, ¿se compara solo con los colores Activos o también con los Inactivos? | A) Solo Activos (supuesto de la spec) · B) Activos e Inactivos | **A** — Solo contra colores vigentes (Activos). *(Fuente: sistema real: la denominación es única entre los registros vigentes.)* |
| D5 | Al crear un color, ¿la fecha de vigencia hasta se puede informar o queda siempre vacía? | A) Opcional (supuesto de la spec) · B) Siempre vacía al crear; solo se informa con una modificación | **B** — Siempre vacía al crear; las fechas de vigencia se asignan al aprobar (desde = fecha de aprobación). *(Fuente: sistema real: al crear, las fechas de vigencia quedan vacías y se asignan al aprobar.)* |
| D6 | Un Creador, ¿puede ver las solicitudes de otros Creadores? | A) Solo las suyas · B) Todas, en solo lectura | **B** — Todas, en solo lectura; solo actúa sobre las suyas (RN-06). *(Fuente: sistema real: la bandeja lista todas las solicitudes; las acciones dependen del rol y del estado.)* |
| D7 | Las 4 excepciones (Transparente, Bicolor, Tricolor y Multicolor) vienen cargadas y protegidas: ¿el Creador puede registrar colores del grupo EXCEPCION? | A) No: solo existen las 4 cargadas · B) Sí, otras excepciones distintas | **B** — Sí: el Creador puede registrar colores del grupo EXCEPCION, con el valor de la lista cerrada (Transparente, Bicolor, Tricolor, Multicolor) u opcional. La protección de las 4 excepciones de la semilla impide **modificarlas**, lo que pertenece a la feature 002; en la 001 solo se marcan como protegidas en los datos iniciales. *(Fuente: sistema real.)* |
| D8 | Los colores de los datos iniciales no provienen de una solicitud: ¿cómo encajan con SC-005 («ningún color sin solicitud aprobada») y qué código llevan? | A) Códigos 1–16 y los aprobados siguen desde 17 · B) La semilla no tiene solicitud de origen y lleva códigos propios; los aprobados usan otro correlativo | **B** — SC-005 aplica «salvo los datos iniciales»; la semilla lleva los códigos `BAS-001`…`BAS-012` y `EXC-001`…`EXC-004` y no tiene solicitud de origen; los colores aprobados reciben un código correlativo automático `COL-000001`, `COL-000002`… *(Fuente: sistema real: los datos iniciales tienen códigos propios y los aprobados reciben un correlativo automático.)* |
| D9 | «Vigente» y «Activo», ¿son lo mismo? | A) Sí · B) Vigente = Activo y con la fecha de vigencia hasta vacía o no vencida | **B** *(Fuente: sistema real: un color Inactivo o con la fecha de vigencia vencida no se puede seleccionar.)* |
| D10 | Si el Creador edita la denominación, ¿se vuelve a comprobar que sea única? | A) Sí, al registrar y al editar · B) Solo al registrar | **A** *(Fuente: sistema real: la edición aplica las mismas reglas que el registro.)* |
| D11 | Editar una solicitud (en ELABORADO u OBSERVADO), ¿deja una entrada en el historial? | A) Sí · B) No, solo los cambios de estado | **A** *(Fuente: sistema real: cada guardado queda registrado.)* |
| D12 | ¿El Creador puede editar una solicitud OBSERVADO? | A) Sí: editarla es corregirla y vuelve a ELABORADO · B) No: solo puede corregirla (volver a ELABORADO) y luego editarla | **A** *(Fuente: decisión de la dueña del producto, igual que el sistema real.)* |
| D13 | Editar una solicitud OBSERVADO es a la vez una edición y un cambio de estado: ¿deja una o dos entradas en el historial? | A) Una sola entrada, con estado anterior OBSERVADO y nuevo ELABORADO · B) Dos entradas: «Editado» y «Corregido» | **A** *(Fuente: decisión de la dueña del producto, igual que el sistema real: una acción, una entrada.)* |
| D14 | Para comprobar que la denominación es única, ¿cómo se compara con las existentes? | A) Solo sin distinguir mayúsculas · B) Sin mayúsculas y sin espacios sobrantes · C) Normalizada: sin mayúsculas, sin tildes y sin espacios sobrantes | **C** — «  marron » coincide con «Marrón». *(Fuente: decisión de la dueña del producto, 2026-12-05, al preparar el checklist.)* |
| D15 | ¿Cuál es el largo máximo de la denominación? | Respuesta corta | **150 caracteres.** *(Fuente: decisión de la dueña del producto, 2026-12-05, al preparar el checklist.)* |
| D16 | Un color cuya fecha de vigencia hasta es hoy, ¿sigue vigente? | A) Sí, hasta el final del día · B) No, deja de estar vigente ese día | **A** — Sigue vigente; deja de estarlo desde el día siguiente. *(Fuente: decisión de la dueña del producto, 2026-12-05, al preparar el checklist.)* |
| D17 | Un usuario con los roles Creador y Aprobador, ¿puede aprobar una solicitud que él mismo registró? | A) Sí · B) No | **A** *(Fuente: decisión de la dueña del producto, 2026-12-05, al revisar el checklist.)* |
| D18 | ¿Cómo se identifica el número de la solicitud? | A) Único y correlativo · B) Sin regla | **A** *(Fuente: decisión de la dueña del producto, 2026-12-05, al revisar el checklist.)* |
| D19 | ¿En qué orden se muestran los resultados? | Respuesta corta | **Catálogo por fecha de aprobación descendente (datos iniciales al final, por código); solicitudes por fecha de registro descendente.** *(Fuente: decisión de la dueña del producto, 2026-12-05, al revisar el checklist.)* |
| D20 | El detalle de un color, ¿lista solo los hijos Activos? | A) Solo Activos · B) Activos e Inactivos | **B** *(Fuente: decisión de la dueña del producto, 2026-12-05, al revisar el checklist.)* |
| D21 | ¿La denominación se guarda normalizada? | A) Sí · B) No: se guarda como la escribe el Creador; la normalización solo sirve para comparar | **B** *(Fuente: decisión de la dueña del producto, 2026-12-05, al revisar el checklist.)* |
| D22 | ¿Cómo se escriben los valores? | A) Se convierten a mayúsculas · B) Se rechazan si no están en mayúsculas | **A** — En mayúsculas, convertidos por el sistema; «RAL» con un espacio antes de los dígitos; CMYK sin espacios tras las comas. *(Fuente: decisión de la dueña del producto, 2026-12-05, al revisar el checklist.)* |
| D23 | ¿Qué fecha de vigencia desde tienen los datos iniciales? | A) La de carga · B) Ninguna | **B** — Vacía, y en el catálogo van al final. *(Fuente: decisión de la dueña del producto, 2026-12-05, al revisar el checklist.)* |

## Resultado esperado
- Sección `## Clarifications` con la sesión de hoy y cada pregunta → respuesta.
- Reglas, escenarios, casos límite y criterios de éxito actualizados con las decisiones (no
  solo listadas al final).
- **Cero** marcadores `[NEEDS CLARIFICATION]` en la spec.
