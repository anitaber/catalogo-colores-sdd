<!--
Borrador de la IA para revisión de Anita (2026-12-05).
Leyenda de marcas (borrarlas al integrar, salvo que Anita quiera dejarlas):
  ✅ igual al profe = mismo formato y dimensiones que su 04-checklist.md (repo CURS-000687).
  💡 propuesta     = sugerencia de la IA que Anita debe confirmar o cambiar.
Siglas: CHK = ítem del checklist · FR = requisito funcional · RN = regla de negocio ·
SC = criterio de éxito · US = historia de usuario · CA = criterio de aceptación ·
D = decisión de negocio de clarify.
-->

# Prompt – Checklist de calidad de la feature 001: Registro y aprobación de colores del bien

> Entrada para `/speckit-checklist` (Sesión 04).
> Uso en Claude Code: `/speckit-checklist Genera el checklist de calidad de requisitos usando como entrada @docs/prompts/features/001-registro-aprobacion-colores/04-checklist.md`
> Un checklist de Spec Kit son "pruebas unitarias para los requisitos": evalúa si la **spec** está
> bien escrita, no si el código funciona.
> Va **después del plan**, como manda la constitución (gate de plan, antes de `/speckit-tasks`).
> <!-- ✅ igual al profe: en su rama 002 renumeró los prompts a 03-plan y 04-checklist. -->
> Si un ítem falla, la corrección va en la spec y la decide Anita, como dueña del negocio; la IA
> **no inventa** reglas para cerrar un hueco.

## Dominio del checklist
Calidad de requisitos del flujo de la solicitud de color y de la integridad del catálogo: grupos
de color y formato del valor, color padre, denominación única, estados, roles y comentarios,
aprobación, historial y datos iniciales.

## Dimensiones a evaluar
<!-- ✅ igual al profe: las mismas 6 dimensiones; los ejemplos son de nuestro dominio. -->
1. **Completitud**: formato del valor definido para los 8 grupos de color; reglas del color padre
   por grupo; qué ocurre al aprobar si la denominación ya se usó (D2) o si el padre dejó de estar
   vigente (D1); quién puede editar, verificar y eliminar, y en qué estados; datos mínimos de cada
   entrada del historial; qué ve el Creador de las solicitudes ajenas (D6).
2. **Claridad**: «vigente» definido sin ambigüedad (D9), incluida la fecha límite; la unicidad de
   la denominación dice si distingue mayúsculas, tildes y espacios; longitudes cuantificadas
   (comentario 1–1000 y denominación); formato del código del color y de los datos iniciales (D8);
   criterios de éxito con números.
3. **Consistencia**: la máquina de estados del ciclo de vida coincide con RN-10, RN-11 y los
   escenarios; roles y nombres iguales en historias, reglas y entidades; los mismos límites en
   reglas, casos límite y escenarios (p. ej. 1000 caracteres, porcentajes CMYK 0–100); D12 y D13
   reflejadas en FR y en el historial.
4. **Cobertura de escenarios**: valores frontera (CMYK 100 / 101, comentario 1000 / 1001, fecha
   de fin de vigencia igual a hoy); denominación repetida al registrar, al editar y al aprobar;
   acciones sobre estados finales; acción del rol equivocado o de un Creador que no es el dueño;
   acciones repetidas por doble clic o reintento; grupo EXCEPCION con y sin valor (D7).
5. **Separación negocio / técnica**: la spec no nombra tecnologías (ni cabeceras, ni códigos HTTP,
   ni tablas); los supuestos técnicos están marcados como supuestos.
6. **Cierre de clarificaciones**: no quedan `[NEEDS CLARIFICATION]`; D1–D16 están integradas en
   las secciones que afectan, sin contradicciones con el texto anterior.

## Formato esperado
<!-- ✅ igual al profe. -->
- Ítems `CHK001`, `CHK002`… redactados como **preguntas** sobre la spec, con la dimensión y la
  referencia a la sección (p. ej. `[Claridad, Spec §RN-04]`); `[Gap]` cuando la spec no lo aborda.
- Archivo en `specs/001-registro-aprobacion-colores/checklists/`.
  <!-- 💡 propuesta: nombre `catalogo.md` (el profe usó `aprobacion.md` por su dominio). -->
- Los ítems quedan **sin marcar**: los marca Anita al revisarlos. En «Notes» se registran las
  evaluaciones (cuántos pasan y cuáles fallan) y las correcciones hechas en la spec.
- Cuando todos los ítems pasen y Anita lo apruebe, se marcan `[x]` y se registra en Notes
  (`/speckit-implement` se detiene si un checklist tiene ítems sin marcar).
  <!-- ✅ igual al profe: él registró «Evaluación 1: 30/40» y «Evaluación 2: 40/40». -->
