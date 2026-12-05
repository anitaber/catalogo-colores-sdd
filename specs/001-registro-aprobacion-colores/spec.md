# Feature Specification: Registro y aprobación de colores del bien

**Feature Branch**: `001-registro-aprobacion-colores`

**Created**: 2026-12-03

**Status**: Implemented (T001–T081; v0.1.0) · Enmendada por CR-001 (2026-12-05, pendiente de
clarify, plan, tareas e implementación)

**Input**: User description: "Especifica la feature usando como entrada el archivo
docs/prompts/features/001-registro-aprobacion-colores/01-specify.md (nombre corto:
registro-aprobacion-colores). Redacta la spec en español, solo necesidad de negocio, sin
tecnología."

## Contexto y problema

Una entidad pública necesita un **catálogo maestro de colores** para describir los bienes que
adquiere (cartuchos de tinta, mobiliario, uniformes, material dental, etc.). Hoy los colores de
los bienes no tienen un catálogo controlado ni estándares técnicos:

1. **Catálogo limitado** a nombres o colores básicos: no se distingue un «rojo» genérico de un
   rojo RAL 3020 o un Pantone 286 C, aunque cada tipo de bien usa su propio estándar (tintas y
   tóneres CMYK, material dental VITA, pigmentos con índice de color).
2. **Valores que no respetan su estándar**, por ejemplo un CMYK registrado como `0,120,0,0`.
3. **Colores sin una jerarquía clara**: colores específicos que no se agrupan bajo un color
   básico.
4. **Altas y cambios sin revisión ni rastro**: colores que entran o cambian sin aprobación y sin
   saber quién ni cuándo.

Esta feature resuelve la **creación** de colores: ningún color entra al catálogo directamente;
se incorpora mediante una **solicitud** (documento) que elabora y verifica un **Creador** y
decide un **Aprobador**. Cada solicitud propone **un solo color**. Al aprobarse, el color pasa
a ser un **registro** del catálogo. Desde el CR-001, un **Evaluador** valida la solicitud
verificada antes de que llegue al Aprobador.

### Ciclo de vida de la solicitud

```mermaid
stateDiagram-v2
    [*] --> ELABORADO: Registrar (Creador)
    ELABORADO --> ELABORADO: Editar (Creador)
    ELABORADO --> VERIFICADO: Verificar (Creador)
    ELABORADO --> ELIMINADO: Eliminar (Creador)
    VERIFICADO --> VALIDADO: Validar (Evaluador, CR-001)
    VERIFICADO --> OBSERVADO: Observar (Evaluador, CR-001)
    VERIFICADO --> RECHAZADO: Rechazar (Evaluador, CR-001)
    VALIDADO --> APROBADO: Aprobar (Aprobador)
    VALIDADO --> OBSERVADO: Observar (Aprobador)
    VALIDADO --> RECHAZADO: Rechazar (Aprobador)
    OBSERVADO --> ELABORADO: Corregir = editar (Creador)
    OBSERVADO --> ELIMINADO: Eliminar (Creador)
    APROBADO --> [*]
    RECHAZADO --> [*]
    ELIMINADO --> [*]
```

## Clarifications

### Session 2026-12-05

Decisiones de la dueña del producto, tomadas de la documentación del sistema real
(`docs/prompts/features/001-registro-aprobacion-colores/02-clarify.md`, D1–D31):

- Q: Si el color padre deja de estar vigente entre la verificación y la aprobación, ¿qué pasa al aprobar? → A: Se aprueba igual; el color padre no se vuelve a comprobar al aprobar (D1).
- Q: Si dos solicitudes con la misma denominación se verifican a la vez, ¿cómo se evita que ambas queden aprobadas? → A: Al aprobar se vuelve a comprobar la denominación única; si ya existe un color Activo con esa denominación, la aprobación se rechaza y la solicitud sigue en VERIFICADO (D2, corregida el 2026-12-05 por chocar con RN-04).
- Q: ¿Pueden dos colores del catálogo tener el mismo valor? → A: Sí; solo la denominación es única (D3).
- Q: La denominación única, ¿se compara solo con los colores Activos o también con los Inactivos? → A: Solo con los Activos (D4).
- Q: Al crear un color, ¿la fecha de vigencia hasta se puede informar? → A: No; las fechas de vigencia quedan vacías al crear y la vigencia desde se asigna al aprobar (D5).
- Q: Un Creador, ¿puede ver las solicitudes de otros Creadores? → A: Sí, todas en solo lectura; solo actúa sobre las suyas (D6).
- Q: ¿El Creador puede registrar colores del grupo EXCEPCION? → A: Sí, con el valor de la lista cerrada o sin valor; la protección de las 4 excepciones iniciales impide modificarlas y se aplica en la feature 002 (D7).
- Q: ¿Cómo encajan los datos iniciales con «ningún color sin solicitud aprobada» y qué código llevan? → A: Los datos iniciales no tienen solicitud de origen y llevan códigos propios (`BAS-001`…`BAS-012`, `EXC-001`…`EXC-004`); los colores aprobados reciben el correlativo `COL-000001`, `COL-000002`… (D8).
- Q: «Vigente» y «Activo», ¿son lo mismo? → A: No; vigente es Activo y con la fecha de vigencia hasta vacía o no vencida (D9).
- Q: Si el Creador edita la denominación, ¿se vuelve a comprobar que sea única? → A: Sí, al registrar y al editar (D10).
- Q: Editar una solicitud, ¿deja una entrada en el historial? → A: Sí (D11).
- Q: ¿El Creador puede editar una solicitud OBSERVADO? → A: Sí; editarla es corregirla: cambia sus datos y la solicitud vuelve a ELABORADO (D12).
- Q: Editar una solicitud OBSERVADO (edición y cambio de estado a la vez), ¿deja una o dos entradas en el historial? → A: Una sola entrada, con estado anterior OBSERVADO y estado nuevo ELABORADO (D13).
- Q: Para comprobar que la denominación es única, ¿cómo se compara con las existentes? → A: Normalizada: sin distinguir mayúsculas ni tildes y sin contar los espacios a los lados ni los espacios repetidos; «  marron » coincide con «Marrón» (D14).
- Q: ¿Cuál es el largo máximo de la denominación? → A: 150 caracteres (D15).
- Q: Un color cuya fecha de vigencia hasta es hoy, ¿sigue vigente? → A: Sí; deja de estar vigente desde el día siguiente (D16).
- Q: Un usuario con los roles Creador y Aprobador, ¿puede aprobar una solicitud que él mismo registró? → A: Sí (D17).
- Q: ¿Cómo se identifica el número de la solicitud? → A: Es único, correlativo y sin huecos (D18).
- Q: ¿En qué orden se muestran los resultados? → A: El catálogo, por fecha de aprobación descendente, con los datos iniciales al final ordenados por código; las solicitudes, por fecha de registro descendente (D19).
- Q: El detalle de un color, ¿lista solo los hijos Activos? → A: No; lista los hijos Activos e Inactivos (D20).
- Q: ¿La denominación se guarda normalizada? → A: No; se guarda tal como la escribe el Creador; la normalización solo sirve para compararla con las existentes (D21).
- Q: ¿Cómo se escriben los valores? → A: En mayúsculas: si el Creador los escribe en minúsculas, el sistema los convierte; «RAL» lleva un espacio antes de los dígitos y CMYK va sin espacios tras las comas (D22).
- Q: ¿Qué fecha de vigencia desde tienen los datos iniciales? → A: Ninguna; queda vacía porque no se aprobaron (D23).
- Q: ¿Cuáles son los datos mínimos y qué se comprueba al verificar? → A: La denominación y el grupo de color son obligatorios desde el registro; al verificar se comprueban el valor y el color padre según el grupo y, otra vez, que la denominación no exista en un color Activo (D24).
- Q: Al registrar, ¿qué estado anterior queda en el historial? → A: Ninguno; queda vacío (D25).
- Q: En el límite de 1000 caracteres del comentario, ¿cuentan los espacios a los lados? → A: Sí, cuenta todo lo escrito; un comentario solo con espacios se rechaza igual (D26).
- Q: ¿Qué valor admite INDICE_COLOR y cómo se escribe PANTONE? → A: INDICE_COLOR admite cualquier texto no vacío de hasta 80 caracteres; en PANTONE, las letras van separadas de los dígitos por un espacio (D27).
- Q: La búsqueda por texto del catálogo, ¿ignora las tildes? → A: Sí; usa la misma normalización que la denominación única (D28).
- Q: Si en esta feature no se puede inactivar un color, ¿cómo se prueban los escenarios con colores Inactivos? → A: En esta feature solo se prueba con colores Activos; el escenario del padre que pasa a Inactivo antes de aprobar se prueba en la feature 002 (D29).
- Q: ¿Qué se muestra si una búsqueda no encuentra nada? → A: Un mensaje de que no hay coincidencias con la búsqueda (D30).
- Q: SC-001 pedía completar el flujo en menos de 3 minutos: ¿es un requisito del negocio? → A: No; era un error y se quita el tiempo (D31).

### CR-001 (2026-12-05): validación del Evaluador antes de la aprobación

Fuente: solicitud de cambio `docs/prompts/change-requests/CR-001-validacion-evaluador.md`. Sin
impacto en la constitución v1.1.0: su contexto permite que la especificación agregue roles y
estados entre la verificación y la decisión del Aprobador sin enmendarla.

- Q: ¿Qué cambia en el flujo? → A: Se agrega el rol Evaluador y el estado VALIDADO:
  ELABORADO → VERIFICADO → VALIDADO → APROBADO | OBSERVADO | RECHAZADO.
- Q: ¿Qué hace el Evaluador? → A: Actúa solo sobre solicitudes VERIFICADO: las valida (pasan a
  VALIDADO, sin comentario), las observa (regresan al Creador) o las rechaza (se cierran sin
  cambiar el catálogo); observar y rechazar exigen comentario (RN-13).
- Q: ¿Sobre qué solicitudes decide ahora el Aprobador? → A: Solo sobre solicitudes VALIDADO
  (RN-07 modificada).
- Q: ¿Cómo se corrige una solicitud observada por el Evaluador? → A: Igual que una observada por
  el Aprobador: el Creador la corrige sin comentario, vuelve a ELABORADO y se verifica de nuevo.
- Q: Las solicitudes que ya están en VERIFICADO cuando entra el cambio, ¿necesitan la validación
  del Evaluador? → A: Sí; todas pasan por el Evaluador: el Aprobador solo decide sobre VALIDADO,
  sin distinguir solicitudes anteriores o posteriores al cambio.
- Q: ¿Un mismo usuario puede actuar en dos pasos de la misma solicitud (Creador y Evaluador, o
  Evaluador y Aprobador)? → A: Sí; los permisos dependen solo del rol que exige cada acción, como
  D17.
- Q: Al validar, ¿se vuelve a comprobar la denominación única (RN-04)? → A: No; validar no cambia
  datos y la denominación se comprueba otra vez al aprobar (D2).

**Lo que no cambia con el CR-001** (regresión): la US1 completa; la US3, salvo US3-CA06; las
reglas RN-01 a RN-06 y RN-09 a RN-12; los datos iniciales; la idempotencia de las acciones
repetidas; los mensajes en español; y la feature 002.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Registrar y verificar una solicitud de color (Priority: P1)

El Creador registra una solicitud con un color nuevo (denominación, grupo de color, valor y
color padre cuando corresponde), la puede editar mientras está
ELABORADO u OBSERVADO y, cuando está lista, la verifica. Al verificar, se comprueba que el color cumpla las
reglas de su grupo de color y de color padre; si cumple, la solicitud pasa a VERIFICADO y queda
lista para el Evaluador (CR-001). El Creador también puede eliminar una solicitud que todavía no fue
verificada.

**Why this priority**: Es la entrada al flujo. Sin solicitudes verificadas no hay nada que
aprobar ni colores que incorporar al catálogo. Junto con la historia 2 forma el flujo mínimo.

**Independent Test**: Registrar solicitudes con colores de distintos grupos (válidos e
inválidos), verificarlas y comprobar que solo las válidas pasan a VERIFICADO, con su historial.

**Definition of Ready (DoR)**: reglas de valor y de color padre de los 8 grupos definidas;
grupos de color y colores BASICO iniciales disponibles; criterios de aceptación escritos; sin
preguntas abiertas que afecten esta historia.

**Definition of Done (DoD)**: todos sus criterios de aceptación con su prueba en verde; las
reglas RN-01 a RN-06 y RN-12 implementadas en el dominio; el historial registra registrar, editar,
verificar y eliminar; tareas marcadas y commits que las citan.

**Acceptance Scenarios**:

1. **US1-CA01** — **Given** un Creador, **When** registra un color del grupo BASICO «Turquesa»
   con valor `#40E0D0` y sin color padre, **Then** se crea una solicitud en estado ELABORADO con el color
   propuesto.
2. **US1-CA02** — **Given** una solicitud ELABORADO con un color HEXADECIMAL `#3CB371` y color
   padre BASICO vigente «Verde», **When** su Creador la verifica, **Then** pasa a VERIFICADO.
3. **US1-CA03** — **Given** una solicitud con un color BASICO de valor `FF0000` (sin `#`),
   **When** su Creador la verifica, **Then** se rechaza indicando que el valor no corresponde al
   formato del grupo BASICO y la solicitud sigue en ELABORADO.
4. **US1-CA04** — **Given** una solicitud con un color CMYK de valor `0,100,100,0`, **When** se
   verifica, **Then** pasa a VERIFICADO; y con valor `0,101,0,0` se rechaza porque un porcentaje
   supera 100.
5. **US1-CA05** — **Given** una solicitud con un color HEXADECIMAL sin color padre, **When** se
   verifica, **Then** se rechaza indicando que el color padre BASICO es obligatorio.
6. **US1-CA06** — **Given** una solicitud con un color RAL `RAL 3020` sin color padre, **When**
   se verifica, **Then** pasa a VERIFICADO y se muestra la advertencia de que se recomienda
   asociarlo a un color BASICO.
7. **US1-CA07** — **Given** una solicitud con un color cuyo color padre no es BASICO o no está
   vigente, **When** se verifica, **Then** se rechaza indicando que solo un BASICO vigente puede
   ser padre.
8. **US1-CA08** — **Given** un color BASICO o EXCEPCION con color padre informado, **When** se
   verifica, **Then** se rechaza indicando que ese grupo no admite color padre.
9. **US1-CA09** — **Given** que ya existe en el catálogo un color Activo con la denominación
   «Rojo» (datos iniciales), **When** el Creador registra una solicitud con la denominación
   «rojo», o edita la suya y le pone esa denominación, **Then** se rechaza indicando que la
   denominación ya existe en el catálogo.
10. **US1-CA10** — **Given** una solicitud ELABORADO de otro Creador, **When** un Creador
    distinto intenta verificarla, editarla o eliminarla, **Then** se rechaza.
11. **US1-CA11** — **Given** una solicitud ELABORADO, **When** su Creador la elimina, **Then**
    pasa a ELIMINADO y deja de admitir acciones.
12. **US1-CA12** — **Given** una solicitud VERIFICADO, **When** su Creador intenta editarla o
    eliminarla, **Then** se rechaza porque la transición no está permitida.
13. **US1-CA13** — **Given** un Creador, **When** registra y verifica un color del grupo
    EXCEPCION «Bicolor rojo y blanco» con valor `BICOLOR` y sin color padre, **Then** la
    solicitud pasa a VERIFICADO.
14. **US1-CA14** — **Given** un usuario que solo tiene el rol Aprobador, **When** intenta
    registrar una solicitud, **Then** se rechaza porque solo un Creador puede registrar.

---

### User Story 2 - Validar y aprobar, observar o rechazar una solicitud verificada (Priority: P1)

*(Modificada por CR-001.)* El Evaluador revisa las solicitudes VERIFICADAS y las **valida** (sin
comentario), con lo que pasan a VALIDADO y llegan al Aprobador, o las **observa** o **rechaza**
con un comentario, igual que el Aprobador. El Aprobador revisa las solicitudes VALIDADAS y
decide: **aprobar** (sin comentario), con lo
que el color pasa al catálogo como registro Activo con su código y vigencia; **observar** con un
comentario, con lo que la solicitud regresa al Creador para corregirla; o **rechazar** con un
comentario, con lo que la solicitud se cierra sin cambiar el catálogo. El Creador corrige una
solicitud observada editando sus datos (sin comentario), con lo que vuelve a ELABORADO y debe
verificarse de nuevo, o la elimina.

**Why this priority**: Es la única forma de que un color entre al catálogo. Sin esta historia
la historia 1 no entrega valor al negocio; juntas forman el MVP.

**Independent Test**: Partiendo de solicitudes VERIFICADAS, validarlas, observarlas o
rechazarlas como Evaluador; partiendo de solicitudes VALIDADAS, aprobar una, observar otra y
rechazar una tercera; comprobar el estado de cada solicitud, el catálogo y el historial.

**Definition of Ready (DoR)**: historia 1 disponible (solicitudes VERIFICADAS); reglas de
comentario, código correlativo y vigencia definidas; criterios de aceptación escritos.

**Definition of Done (DoD)**: todos sus criterios de aceptación con su prueba en verde; las
reglas RN-07 a RN-11 y RN-13 implementadas en el dominio; el historial registra validar,
aprobar, observar, rechazar y corregir; tareas marcadas y commits que las citan.

**Acceptance Scenarios**:

1. **US2-CA01** — *(modificado por CR-001)* **Given** una solicitud VALIDADO con el color
   «Turquesa» BASICO `#40E0D0`,
   **When** el Aprobador la aprueba, **Then** la solicitud pasa a APROBADO y el color queda en
   el catálogo como registro **Activo**, con un código correlativo asignado (por ejemplo
   `COL-000001`), fecha de vigencia desde igual a la fecha de aprobación, fecha de vigencia
   hasta vacía y la referencia al documento que lo originó.
2. **US2-CA02** — *(modificado por CR-001)* **Given** una solicitud VALIDADO, **When** el
   Aprobador la observa con el
   comentario «Corregir el valor del color», **Then** pasa a OBSERVADO, regresa al Creador y el
   comentario queda en el historial.
3. **US2-CA03** — *(modificado por CR-001)* **Given** una solicitud VALIDADO, **When** el
   Aprobador intenta observarla o
   rechazarla sin comentario, **Then** se rechaza indicando que el comentario es obligatorio.
4. **US2-CA04** — *(modificado por CR-001)* **Given** una solicitud VALIDADO, **When** el
   Aprobador la observa con un
   comentario de 1000 caracteres, **Then** se acepta; y con 1001 caracteres se rechaza.
5. **US2-CA05** — *(modificado por CR-001)* **Given** una solicitud VALIDADO, **When** el
   Aprobador la rechaza con un
   comentario, **Then** pasa a RECHAZADO, el catálogo no cambia y la solicitud deja de admitir
   acciones.
6. **US2-CA06** — *(modificado por CR-001)* **Given** una solicitud OBSERVADO con el comentario «Corregir el valor del
   color», **When** su Creador la edita y cambia el valor, **Then** vuelve a ELABORADO con el
   valor nuevo y debe verificarse y validarse de nuevo antes de llegar al Aprobador.
7. **US2-CA07** — **Given** una solicitud OBSERVADO, **When** su Creador la elimina, **Then**
   pasa a ELIMINADO.
8. **US2-CA08** — *(modificado por CR-001)* **Given** una solicitud ELABORADO o VERIFICADO,
   **When** el Aprobador intenta aprobarla, **Then** se rechaza porque el Aprobador solo decide
   sobre solicitudes VALIDADAS.
9. **US2-CA09** — *(modificado por CR-001)* **Given** una solicitud VALIDADO, **When** un usuario
   sin rol Aprobador
   intenta aprobarla, observarla o rechazarla, **Then** se rechaza.
10. **US2-CA10** — **Given** dos solicitudes aprobadas una después de otra, **When** se
    consultan sus colores en el catálogo, **Then** tienen códigos correlativos distintos y
    consecutivos (por ejemplo `COL-000001` y `COL-000002`).
11. **US2-CA11** — *Pasado a la feature 002 (D29)*: aprobar una solicitud cuyo color padre pasó
    a Inactivo después de la verificación requiere poder inactivar colores. La regla D1 sigue
    vigente en esta feature: al aprobar no se vuelve a comprobar el color padre (FR-007).
12. **US2-CA12** — *(modificado por CR-001)* **Given** dos solicitudes VALIDADO con la
    denominación «Turquesa», **When**
    el Aprobador aprueba la primera y luego intenta aprobar la segunda, **Then** la segunda
    aprobación se rechaza indicando que la denominación ya existe en el catálogo, y esa
    solicitud sigue en VALIDADO para que el Aprobador la observe o la rechace.
13. **US2-CA13** — *(CR-001)* **Given** una solicitud VERIFICADO, **When** el Evaluador la valida,
    **Then** pasa a VALIDADO sin comentario, llega al Aprobador y la validación queda en el
    historial con el usuario, el rol, la fecha y hora y los estados anterior y nuevo.
14. **US2-CA14** — *(CR-001)* **Given** una solicitud VERIFICADO, **When** el Evaluador la observa
    con el comentario «Falta el color padre recomendado», **Then** pasa a OBSERVADO, regresa al
    Creador y el comentario queda en el historial; **And** al corregirla vuelve a ELABORADO y debe
    verificarse y validarse de nuevo.
15. **US2-CA15** — *(CR-001)* **Given** una solicitud VERIFICADO, **When** el Evaluador la rechaza
    con un comentario, **Then** pasa a RECHAZADO y el catálogo no cambia.
16. **US2-CA16** — *(CR-001)* **Given** una solicitud VERIFICADO, **When** el Evaluador intenta
    observarla o rechazarla sin comentario, o con 1001 caracteres, **Then** se rechaza; con 1000
    caracteres se acepta (RN-08).
17. **US2-CA17** — *(CR-001)* **Given** una solicitud ELABORADO o VALIDADO, **When** el Evaluador
    intenta validarla, observarla o rechazarla, **Then** se rechaza porque el Evaluador solo
    actúa sobre solicitudes VERIFICADAS.
18. **US2-CA18** — *(CR-001)* **Given** una solicitud VERIFICADO, **When** un usuario sin rol
    Evaluador intenta validarla, **Then** se rechaza (RN-13).
19. **US2-CA19** — *(CR-001)* **Given** una solicitud que ya estaba VERIFICADO antes del cambio,
    **When** el Aprobador intenta aprobarla, **Then** se rechaza porque el Aprobador solo decide
    sobre solicitudes VALIDADAS; **And** el Evaluador sí puede validarla.
20. **US2-CA20** — *(CR-001)* **Given** un usuario con los roles Creador, Evaluador y Aprobador,
    **When** registra, verifica, valida y aprueba su propia solicitud, actuando cada vez con el
    rol que exige la acción, **Then** la solicitud llega a APROBADO (D17).

---

### User Story 3 - Consultar el catálogo y el historial de una solicitud (Priority: P2)

Los usuarios consultan los registros del catálogo filtrando por grupo de color, color padre,
estado del registro (Activo / Inactivo) y texto (código o denominación), y ven el detalle de un
color con sus colores hijos. El Creador consulta las solicitudes por estado (las de otros Creadores en solo
lectura), el Evaluador ve las solicitudes VERIFICADAS pendientes de validación y el Aprobador
las VALIDADAS pendientes de decisión (modificado por CR-001), y cualquiera de ellos puede ver el historial de
una solicitud.

**Why this priority**: Permite usar el catálogo y auditar el flujo, pero el valor principal
(incorporar colores controlados) ya lo entregan las historias 1 y 2.

**Independent Test**: Con colores ya aprobados de distintos grupos y solicitudes en distintos
estados, aplicar cada filtro y comprobar resultados, detalle con hijos e historial.

**Definition of Ready (DoR)**: historias 1 y 2 disponibles; filtros y datos visibles definidos.

**Definition of Done (DoD)**: todos sus criterios de aceptación con su prueba en verde; consultas
paginadas; tareas marcadas y commits que las citan.

**Acceptance Scenarios**:

1. **US3-CA01** — **Given** registros de los grupos BASICO, HEXADECIMAL y RAL, **When** se
   filtra por grupo RAL, **Then** solo se muestran los registros del grupo RAL.
2. **US3-CA02** — **Given** registros con color padre «Verde», **When** se filtra por ese color
   padre, **Then** se muestran sus colores hijos.
3. **US3-CA03** — **Given** registros cuyo código o denominación contiene «rojo», **When** se
   busca por el texto «rojo», **Then** se muestran esos registros, sin importar mayúsculas ni
   tildes (D28); y si se busca un texto que no coincide con ningún registro, se informa que no
   hay coincidencias con la búsqueda (D30).
4. **US3-CA04** — **Given** un color BASICO con colores hijos, **When** se consulta su detalle,
   **Then** se muestran sus datos, su estado y la lista de sus colores hijos.
5. **US3-CA05** — **Given** solicitudes de dos Creadores en distintos estados, **When** uno de
   ellos filtra por OBSERVADO, **Then** ve todas las solicitudes OBSERVADO, y solo sobre las
   suyas puede actuar (RN-06).
6. **US3-CA06** — *(modificado por CR-001)* **Given** solicitudes en distintos estados, **When**
   el Evaluador consulta las pendientes, **Then** solo ve las VERIFICADAS; **And** cuando el
   Aprobador consulta las pendientes, solo ve las VALIDADAS.
7. **US3-CA07** — **Given** una solicitud que pasó por ELABORADO, VERIFICADO, OBSERVADO,
   ELABORADO (al editarla), VERIFICADO y APROBADO, **When** se consulta su historial, **Then** se
   muestran las entradas en orden, una por acción (la edición de la OBSERVADO es una sola entrada
   OBSERVADO → ELABORADO), cada una con usuario, rol, fecha y hora, estado anterior, estado nuevo
   y comentario cuando corresponde.

---

### Edge Cases

- Valor con formato inválido para su grupo de color: BASICO o HEXADECIMAL sin `#`, con menos o
  más de 6 caracteres o con caracteres no hexadecimales; RAL sin «RAL» o sin 4 dígitos; VITA
  con letra fuera de A–D o dígito fuera de 1–4; CMYK con menos de cuatro valores o un valor
  mayor a 100 o con espacios tras las comas; EXCEPCION con un valor distinto de TRANSPARENTE,
  BICOLOR, TRICOLOR o MULTICOLOR.
- Valor escrito en minúsculas (por ejemplo `#40e0d0` o `ral 3020`): se acepta y se guarda en
  mayúsculas (D22).
- Valor vacío en un grupo distinto de EXCEPCION.
- Color padre que no es BASICO, que no está vigente o que no existe.
- Color padre informado en un color BASICO o EXCEPCION.
- Color que se intenta poner como padre de sí mismo o que formaría una relación circular.
- Denominación igual a la de un color Activo del catálogo una vez normalizada (sin distinguir
  mayúsculas ni tildes, sin contar espacios a los lados ni repetidos: «  marron » = «Marrón»), al
  registrar o al editar (D14).
- Denominación de 150 caracteres: se acepta; de 151: se rechaza (D15).
- Color padre con fecha de vigencia hasta igual a hoy: sigue vigente y puede ser padre (D16).
- Verificar una solicitud a la que le faltan datos mínimos.
- Actuar sobre una solicitud en un estado que no corresponde: aprobar una ELABORADO o VERIFICADO
  (CR-001), validar una ELABORADO o VALIDADO (CR-001), editar o eliminar una VERIFICADO o
  VALIDADO, cualquier acción sobre una APROBADO, RECHAZADO o ELIMINADO.
- Verificar, editar, corregir o eliminar la solicitud de otro Creador.
- Comentario vacío, solo con espacios o de más de 1000 caracteres al observar o rechazar, sea
  el Evaluador o el Aprobador (CR-001).
- El mismo usuario repite una acción por doble clic o reintento (registrar, verificar, eliminar,
  validar, aprobar, observar o rechazar): la acción se aplica una sola vez y la repetición recibe el mismo
  resultado; no se crean dos solicitudes ni dos colores, ni se consumen dos códigos.
- El color padre deja de estar vigente entre la verificación y la aprobación: la aprobación
  procede igual (D1). Su escenario se prueba en la feature 002 (D29).
- Dos solicitudes con la misma denominación verificadas a la vez: se aprueba la primera; la
  aprobación de la segunda se rechaza porque la denominación ya existe en un color Activo
  (D2, US2-CA12).
- Dos colores con el mismo valor y distinta denominación (por ejemplo, dos `#FF0000`): se
  permite (D3).
- *(CR-001)* Solicitudes que ya están en VERIFICADO cuando entra en vigor el cambio: necesitan
  la validación del Evaluador como las nuevas; el Aprobador ya no puede decidirlas (US2-CA19).
- *(CR-001)* El mismo usuario con los roles Creador, Evaluador y Aprobador registra, verifica,
  valida y aprueba su propia solicitud: se permite, porque los permisos dependen del rol que
  exige cada acción (D17, US2-CA20).
- *(CR-001)* Dos solicitudes VERIFICADO con la misma denominación: el Evaluador puede validar las
  dos; la aprobación de la segunda se rechaza como en US2-CA12, porque la denominación única no se
  comprueba al validar sino otra vez al aprobar (D2).

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: El sistema MUST permitir al Creador registrar una solicitud de creación con un solo
  color: denominación, grupo de color, valor y color padre (según el grupo). Las fechas de
  vigencia no se informan al crear. La denominación (de hasta 150 caracteres, D15) y el grupo
  de color son obligatorios desde el registro (D24). La solicitud queda en estado ELABORADO.
- **FR-002**: El sistema MUST rechazar el registro de una solicitud cuya denominación ya exista
  en un color Activo del catálogo (RN-04, D4).
- **FR-003**: El sistema MUST permitir al Creador de la solicitud editarla solo mientras está en
  ELABORADO u OBSERVADO; al editar se vuelve a comprobar la denominación única (RN-04). Editar
  una solicitud OBSERVADO es corregirla (FR-010).
- **FR-004**: El sistema MUST permitir al Creador de la solicitud eliminarla solo en estado
  ELABORADO u OBSERVADO; la solicitud queda en ELIMINADO.
- **FR-005**: El sistema MUST permitir al Creador de la solicitud verificarla solo en estado
  ELABORADO, comprobando los datos mínimos (denominación y grupo de color), las reglas RN-01,
  RN-02 y RN-03 y, otra vez, la denominación única (RN-04, D24); si no se cumplen,
  la solicitud sigue en ELABORADO y se informa cada incumplimiento.
- **FR-006**: El sistema MUST mostrar una advertencia, sin impedir la verificación, cuando un
  color de los grupos RAL, PANTONE, VITA, CMYK o INDICE_COLOR no tiene color padre.
- **FR-007**: *(modificado por CR-001)* El sistema MUST permitir al Aprobador aprobar una
  solicitud VALIDADO sin
  comentario; al aprobar, el color se incorpora al catálogo como registro Activo con un código
  correlativo (`COL-` y 6 dígitos), fecha de vigencia desde igual a la fecha de aprobación,
  fecha de vigencia hasta vacía y la referencia a la solicitud que lo originó (RN-09). Al
  aprobar se vuelve a comprobar la denominación única (RN-04, D2), pero no el color padre (D1).
- **FR-008**: *(modificado por CR-001)* El sistema MUST permitir al Evaluador observar una
  solicitud VERIFICADO, y al Aprobador una VALIDADO, con un comentario obligatorio; la solicitud
  pasa a OBSERVADO y regresa al Creador.
- **FR-009**: *(modificado por CR-001)* El sistema MUST permitir al Evaluador rechazar una
  solicitud VERIFICADO, y al Aprobador una VALIDADO, con un comentario obligatorio; la solicitud
  pasa a RECHAZADO y el catálogo no cambia.
- **FR-010**: El sistema MUST permitir al Creador corregir su solicitud OBSERVADO editando sus
  datos, sin comentario; la solicitud vuelve a ELABORADO y debe verificarse de nuevo.
- **FR-011**: *(modificado por CR-001)* El sistema MUST rechazar con un mensaje de negocio toda acción que no corresponda
  al estado de la solicitud o al rol y la identidad del usuario (RN-06, RN-07, RN-10, RN-11 y
  RN-13).
- **FR-012**: El sistema MUST registrar en el historial cada cambio de estado y cada edición de
  una solicitud: usuario, rol, fecha y hora, estado anterior, estado nuevo y comentario cuando
  corresponda; al registrar, el estado anterior queda vacío (D25). Cada acción del usuario deja
  una sola entrada: editar una solicitud OBSERVADO deja
  una entrada «Editado» con estado anterior OBSERVADO y estado nuevo ELABORADO (D13). El
  historial no se modifica ni se borra.
- **FR-013**: El sistema MUST permitir consultar los registros del catálogo filtrando por grupo
  de color, color padre, estado del registro y texto (código o denominación, comparado con la
  normalización de RN-04, D28), con resultados
  paginados y ordenados por fecha de aprobación descendente; los datos iniciales, que no tienen
  fecha de aprobación, van al final ordenados por código (D19). Si no hay resultados, se informa
  que no hay coincidencias con la búsqueda (D30).
- **FR-014**: El sistema MUST permitir consultar el detalle de un registro del catálogo con su
  lista de colores hijos, Activos e Inactivos (D20).
- **FR-015**: El sistema MUST permitir al Creador consultar las solicitudes filtradas por estado
  (las de otros Creadores en solo lectura), al Evaluador consultar las solicitudes VERIFICADAS
  pendientes de validación y al Aprobador las VALIDADAS pendientes de decisión (modificado por
  CR-001), ordenadas por fecha de registro descendente (D19); si no hay
  resultados, se informa que no hay coincidencias con la búsqueda (D30).
- **FR-016**: El sistema MUST permitir consultar el historial de una solicitud en orden
  cronológico.
- **FR-017**: El catálogo MUST iniciar con los datos de la sección «Datos iniciales
  (semilla)», todos Activos, con sus códigos propios, sin solicitud de origen y con la fecha de
  vigencia desde vacía (D23).
- **FR-018**: Todos los mensajes al usuario MUST estar en español.
- **FR-019**: *(CR-001)* El sistema MUST permitir al Evaluador validar una solicitud VERIFICADO
  sin comentario; la solicitud pasa a VALIDADO y queda lista para el Aprobador.

### Business Rules

- **RN-01 — Valor por grupo de color**:

  | Grupo de color | Valor | Formato | Ejemplo válido |
  |---|---|---|---|
  | BASICO (Básico) | Obligatorio | `#` y 6 caracteres hexadecimales | `#FF0000` |
  | HEXADECIMAL (Específico) | Obligatorio | `#` y 6 caracteres hexadecimales | `#3CB371` |
  | RAL | Obligatorio | «RAL», un espacio y 4 dígitos | `RAL 3020` |
  | PANTONE | Obligatorio | 2 a 4 dígitos y, opcionalmente, un espacio y hasta 3 letras, con o sin «PANTONE» | `PANTONE 286 C` |
  | VITA | Obligatorio | Letra A–D, dígito 1–4 y opcional «.5» | `A3.5` |
  | CMYK | Obligatorio | Cuatro porcentajes de 0 a 100 separados por comas, sin espacios | `0,100,100,0` |
  | INDICE_COLOR | Obligatorio | Texto del índice de color, no vacío, de hasta 80 caracteres | `CI PIGMENT BLUE 15:3` |
  | EXCEPCION (Excepción) | Opcional | TRANSPARENTE, BICOLOR, TRICOLOR o MULTICOLOR | `TRANSPARENTE` |

  Los valores se guardan en mayúsculas: si el Creador los escribe en minúsculas, el sistema los
  convierte antes de comprobar el formato (D22).

- **RN-02 — Color padre por grupo de color**: BASICO y EXCEPCION no admiten color padre;
  HEXADECIMAL exige un color padre; RAL, PANTONE, VITA, CMYK e INDICE_COLOR lo admiten de forma
  opcional (con advertencia si falta).
- **RN-03 — Quién puede ser padre**: solo un color BASICO vigente puede ser color padre; un color
  no puede ser padre de sí mismo ni formar relaciones circulares.
- **RN-04 — Denominación única**: la denominación no puede repetirse entre los colores Activos
  del catálogo. Se compara normalizada: sin distinguir mayúsculas ni tildes y sin contar los
  espacios a los lados ni los espacios repetidos (D14); la denominación se guarda tal como la
  escribe el Creador (D21). Se comprueba al registrar y al editar la
  solicitud, al verificarla (D24) y otra vez al aprobar. El valor sí puede repetirse.
- **RN-05 — Un color por solicitud**: cada solicitud de creación propone exactamente un color.
- **RN-06 — Acciones del Creador**: solo el Creador de una solicitud puede editarla, verificarla,
  corregirla o eliminarla.
- **RN-07 — Acciones del Aprobador** *(modificada por CR-001)*: solo un usuario con rol Aprobador
  puede aprobar, observar o rechazar, y solo sobre solicitudes VALIDADO. Un usuario con los roles Creador y Aprobador
  puede decidir también sobre las solicitudes que él mismo registró (D17).
- **RN-08 — Comentarios**: observar y rechazar, por el Evaluador o el Aprobador (CR-001), exigen un comentario de 1 a 1000 caracteres,
  contando todo lo escrito, incluidos los espacios a los lados; un comentario solo con espacios
  se rechaza (D26); validar y aprobar no llevan comentario; el Creador no deja comentarios.
- **RN-09 — Consolidación al aprobar**: al aprobar se asignan el código correlativo
  (`COL-000001`, `COL-000002`…) y la fecha de vigencia desde (la de aprobación); la fecha de
  vigencia hasta queda vacía y el registro queda Activo; el código no se modifica después.
- **RN-10 — Estados finales**: APROBADO, RECHAZADO y ELIMINADO no admiten ninguna acción.
- **RN-11 — Transiciones permitidas**: solo las del ciclo de vida de esta spec; cualquier otra se
  rechaza.
- **RN-12 — Excepciones protegidas**: las 4 excepciones de los datos iniciales (Transparente,
  Bicolor, Tricolor y Multicolor) son del sistema y quedan marcadas como protegidas; impedir su
  modificación se aplica en la feature 002. El Creador sí puede registrar otros colores del grupo
  EXCEPCION (US1-CA13).
- **RN-13 — Acciones del Evaluador** *(CR-001)*: solo un usuario con rol Evaluador puede validar,
  observar o rechazar, y solo sobre solicitudes VERIFICADO; el Evaluador no aprueba. Al validar
  no se vuelve a comprobar la denominación única, que se comprueba otra vez al aprobar (D2). Un
  usuario con varios roles actúa con el rol que exige cada acción, también sobre las solicitudes
  que él mismo registró (D17). Las solicitudes VERIFICADO anteriores al cambio también pasan por
  el Evaluador.

### Datos iniciales (semilla)

Datos con los que el catálogo empieza (FR-017), todos Activos. No provienen de una solicitud y
llevan códigos propios, distintos del correlativo de los colores aprobados (D8):

- **Grupos de color**: los 8 de RN-01.
- **Colores** (12 BASICO y 4 excepciones protegidas):

  | Código | Grupo de color | Denominación | Valor | Puede ser padre | Protegido |
  |---|---|---|---|---|---|
  | `BAS-001` | BASICO | Negro | `#000000` | Sí | No |
  | `BAS-002` | BASICO | Blanco | `#FFFFFF` | Sí | No |
  | `BAS-003` | BASICO | Rojo | `#FF0000` | Sí | No |
  | `BAS-004` | BASICO | Verde | `#008000` | Sí | No |
  | `BAS-005` | BASICO | Azul | `#0000FF` | Sí | No |
  | `BAS-006` | BASICO | Amarillo | `#FFFF00` | Sí | No |
  | `BAS-007` | BASICO | Naranja | `#FFA500` | Sí | No |
  | `BAS-008` | BASICO | Morado | `#800080` | Sí | No |
  | `BAS-009` | BASICO | Marrón | `#A52A2A` | Sí | No |
  | `BAS-010` | BASICO | Gris | `#808080` | Sí | No |
  | `BAS-011` | BASICO | Rosa | `#FFC0CB` | Sí | No |
  | `BAS-012` | BASICO | Cian | `#00FFFF` | Sí | No |
  | `EXC-001` | EXCEPCION | Transparente | — | No | Sí (RN-12) |
  | `EXC-002` | EXCEPCION | Bicolor | — | No | Sí (RN-12) |
  | `EXC-003` | EXCEPCION | Tricolor | — | No | Sí (RN-12) |
  | `EXC-004` | EXCEPCION | Multicolor | — | No | Sí (RN-12) |

### Key Entities *(include if feature involves data)*

- **Solicitud de color (documento)**: propuesta de un color para incorporar al catálogo. Tiene
  número (único, correlativo y sin huecos, D18), tipo de acción (Creación), estado, Creador, fechas de cada acción, el color propuesto y
  su historial.
- **Color (registro del catálogo)**: color aprobado. Tiene código, denominación, grupo de color,
  valor, color padre opcional, vigencia (desde y hasta), estado del registro (Activo / Inactivo)
  y la referencia a la solicitud que lo originó (vacía en los datos iniciales). Un color está
  **vigente** cuando está Activo y su fecha de vigencia hasta está vacía o es igual o posterior
  a la fecha actual (D9, D16).
- **Grupo de color**: clasificación que define el formato del valor y la regla de color padre
  (8 grupos fijos).
- **Historial de la solicitud**: una entrada por cada acción (cambio de estado o edición), con
  usuario, rol, fecha y hora, estado anterior, estado nuevo y comentario.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: *(modificado por CR-001)* Un Creador, un Evaluador y un Aprobador completan el flujo
  registrar → verificar → validar → aprobar de un color y lo encuentran en el catálogo como registro Activo (D31).
- **SC-002**: El 100 % de los valores con formato inválido para su grupo de color y de las
  combinaciones de color padre no permitidas se rechazan antes de llegar al Aprobador.
- **SC-003**: El 100 % de las acciones no permitidas por estado, rol o identidad se rechazan con
  un mensaje que explica el motivo.
- **SC-004**: El 100 % de los cambios de estado y de las ediciones quedan en el historial con
  todos sus datos.
- **SC-005**: Salvo los datos iniciales, no existe ningún color en el catálogo que no provenga
  de una solicitud aprobada.
- **SC-006**: Una consulta del catálogo con filtros muestra resultados en menos de 2 segundos con
  al menos 1000 colores registrados.
- **SC-007**: *(CR-001)* El 100 % de las solicitudes registradas después del cambio que llegan a
  APROBADO pasaron antes por VALIDADO.

## Assumptions

- Los usuarios ya existen y están autenticados; su rol (Creador, Evaluador o Aprobador, CR-001)
  lo determina un sistema externo. La seguridad está fuera de alcance.
- Una solicitud de creación no informa fechas de vigencia: la vigencia desde se asigna al aprobar
  y la vigencia hasta queda vacía (solo se informa con una modificación, feature 002).
- Los 12 colores BASICO y las 4 excepciones de la semilla inicial son los del catálogo de
  colores del sistema real que sirve de fuente del negocio.
- Las solicitudes eliminadas, rechazadas o aprobadas se conservan y se pueden consultar.

## Out of Scope

- Modificar o inactivar colores ya aprobados (feature 002, propuesta). En esta feature todos los
  colores del catálogo están Activos; los escenarios con colores Inactivos se prueban en la 002
  (D29).
- Varios colores en una misma solicitud.
- Seguridad (autenticación y gestión de usuarios y roles), notificaciones y frontend.
