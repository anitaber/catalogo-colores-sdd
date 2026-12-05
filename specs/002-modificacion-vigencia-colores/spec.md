# Feature Specification: Modificación y vigencia de colores

**Feature Branch**: `002-modificacion-vigencia-colores`

**Created**: 2026-12-05

**Status**: Draft — **propuesta**: se especifica para mostrar la evolución del producto; su
implementación queda fuera del alcance del proyecto integrador.

**Input**: User description: "Especifica la feature usando como entrada
@docs/prompts/features/002-modificacion-vigencia-colores/01-specify.md"

**Depende de**: feature 001 (registro y aprobación de colores). Esta feature reutiliza sus roles
(Creador y Aprobador), el ciclo de vida de la solicitud, las reglas de valor y de color padre por
grupo de color, la denominación única, el historial y la consulta del catálogo, y no cambia
ninguna de sus reglas.

**Identificadores**: para no confundirlos con los de la spec 001, los requisitos, reglas y
criterios de esta feature se numeran desde 101 (FR-101, RN-101, SC-101). Las referencias a la
spec 001 se escriben con el sufijo «de la 001» (p. ej., «RN-04 de la 001»).

## Contexto y problema

La feature 001 resolvió la **creación** de colores: ningún color entra al catálogo sin una
solicitud aprobada. Pero los colores ya aprobados (registros del catálogo) también necesitan
mantenimiento: corregir una denominación mal escrita, un valor o un color padre, ajustar su
vigencia o darlos de baja cuando dejan de usarse. Hoy no hay forma de hacerlo con revisión y
rastro, que es el mismo problema 4 de la 001 («altas y cambios sin revisión ni rastro») aplicado
a los cambios.

Esta feature resuelve la **modificación** y la **inactivación** de colores: ningún cambio se
hace directamente sobre el catálogo; se pide con una **solicitud de modificación** (tipo de
acción «Modificación») que sigue el mismo flujo de la 001 y guarda los **datos actuales** del
color y los **datos propuestos**. Al aprobarse, el cambio se aplica al color y queda en el
historial.

### Ciclo de vida

La solicitud de modificación tiene el mismo ciclo de vida que la de creación (ver «Ciclo de vida
de la solicitud» de la 001): ELABORADO → VERIFICADO → APROBADO | OBSERVADO | RECHAZADO, con
corrección (OBSERVADO → ELABORADO) y eliminación (desde ELABORADO u OBSERVADO).

El color del catálogo tiene además su propio estado del registro:

```mermaid
stateDiagram-v2
    [*] --> Activo: Aprobar solicitud de creación (001)
    Activo --> Activo: Aprobar solicitud de modificación
    Activo --> Inactivo: Aprobar solicitud de modificación con vigencia hasta ya vencida
```

Un color Activo con fecha de vigencia hasta futura sigue vigente hasta esa fecha y deja de
estarlo desde el día siguiente (D9 y D16 de la 001), sin cambiar de estado.

## Clarifications

### Session 2026-12-05

- Q: Si se pide inactivar un color BASICO que tiene colores hijos vigentes, ¿qué hace el
  sistema? → A: Se impide: la solicitud se rechaza al verificar mientras tenga hijos vigentes
  (RN-109).
- Q: Al aprobar una solicitud que informa la fecha de vigencia hasta, ¿cuándo pasa el color a
  Inactivo? → A: Cuando vence la fecha: al aprobar sigue Activo y deja de estar vigente desde el
  día siguiente a la fecha hasta (D9 y D16 de la 001); solo pasa a Inactivo al aprobar si esa
  fecha ya pasó (RN-108).
- Q: ¿Se permite más de una solicitud de modificación en curso sobre el mismo color? → A: Sí;
  al aprobar se rechaza la que guardó datos actuales que ya no son los del color porque otra
  modificación se aprobó antes (RN-110).
- Q: Si se aprueba un hijo nuevo de un BASICO entre la verificación y la aprobación de su baja,
  ¿se vuelve a comprobar RN-109 al aprobar? → A: Sí; se comprueba al verificar y otra vez al
  aprobar, como la denominación única de la 001.
- Q: ¿Sobre qué colores se puede registrar una solicitud de modificación? → A: Solo sobre
  colores Activos, vigentes o con la fecha de vigencia hasta vencida; un Inactivo no se modifica
  y reactivarlo queda fuera de alcance (RN-111).
- Q: ¿Qué pasa con una solicitud de modificación que no cambia ningún dato? → A: Se rechaza al
  verificar indicando que no propone ningún cambio (RN-112).
- Q: En la solicitud de modificación, ¿qué fechas de vigencia desde se aceptan? → A: Hoy o una
  fecha pasada; una fecha futura se rechaza al verificar, para no cambiar la definición de
  vigente de la 001 (RN-103).

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Solicitar la modificación de un color vigente y aprobarla (Priority: P1)

El Creador elige un color vigente del catálogo y registra una solicitud de modificación con los
datos que quiere cambiar (denominación, valor, color padre o vigencia). La solicitud guarda los
datos actuales del color y los propuestos. El Creador la verifica y el Aprobador la aprueba,
observa o rechaza como en la 001. Al aprobarse, el color cambia, conserva su código y el cambio
queda en el historial.

**Why this priority**: Es el núcleo de la feature: sin modificar no hay mantenimiento del
catálogo, y la inactivación (historia 2) es un caso particular de esta historia.

**Independent Test**: Registrar, verificar y aprobar modificaciones válidas e inválidas sobre
colores del catálogo y comprobar que solo las válidas cambian el color, que el código no cambia
y que el historial registra cada acción.

**Definition of Ready (DoR)**: feature 001 terminada; datos modificables definidos; preguntas
abiertas de esta historia resueltas en clarify.

**Definition of Done (DoD)**: todos sus criterios de aceptación con su prueba en verde; las
reglas RN-101 a RN-107, RN-110 a RN-112 implementadas en el dominio; el historial registra cada acción.

**Acceptance Scenarios**:

1. **US1-CA01** — **Given** el color vigente `COL-000001` «Verde mar» (HEXADECIMAL `#3CB371`,
   color padre «Verde»), **When** un Creador registra una solicitud de modificación que propone
   la denominación «Verde mar medio» y la fecha de vigencia desde, **Then** se crea una solicitud
   ELABORADO de tipo Modificación que guarda los datos actuales y los propuestos.
2. **US1-CA02** — **Given** esa solicitud aprobada, **When** se consulta el color en el
   catálogo, **Then** se llama «Verde mar medio», conserva el código `COL-000001` y su grupo de
   color, y la fecha de vigencia desde es la propuesta.
3. **US1-CA03** — **Given** una solicitud de modificación que propone para un color RAL el valor
   `RAL 30`, **When** su Creador la verifica, **Then** se rechaza indicando que el valor no
   corresponde al formato del grupo RAL (RN-01 de la 001) y la solicitud sigue en ELABORADO.
4. **US1-CA04** — **Given** una solicitud de modificación sin fecha de vigencia desde, **When**
   su Creador la verifica, **Then** se rechaza indicando que la fecha de vigencia desde es
   obligatoria (RN-103); **And** con una fecha de vigencia desde posterior a hoy también se
   rechaza (RN-103).
5. **US1-CA05** — **Given** otro color Activo llamado «Azul petróleo», **When** se propone esa
   denominación para un color distinto, **Then** se rechaza porque la denominación ya existe
   (RN-04 de la 001); **And** proponer para un color su misma denominación con otras mayúsculas
   (por ejemplo «verde mar») se acepta.
6. **US1-CA06** — **Given** una solicitud de modificación verificada sobre la excepción
   protegida «Transparente» (`EXC-001`), **When** el Aprobador la aprueba, **Then** se rechaza
   indicando que el color está protegido (RN-105, RN-12 de la 001) y el color no cambia.
7. **US1-CA07** — **Given** una solicitud de modificación verificada que no tiene un color del
   catálogo asociado, **When** el Aprobador la aprueba, **Then** se rechaza (RN-106).
8. **US1-CA08** — **Given** una solicitud de modificación verificada, **When** el Aprobador la
   observa con un comentario, el Creador la corrige y la vuelve a verificar, **Then** queda
   VERIFICADO de nuevo y su historial muestra cada paso, como en la 001.
9. **US1-CA09** — **Given** una solicitud de modificación que propone para un color HEXADECIMAL
   quitar el color padre, **When** su Creador la verifica, **Then** se rechaza porque el grupo
   HEXADECIMAL exige color padre (RN-02 de la 001).
10. **US1-CA10** — **Given** dos solicitudes de modificación VERIFICADO sobre el mismo color,
    **When** el Aprobador aprueba la primera y luego intenta aprobar la segunda, **Then** la
    segunda se rechaza porque los datos actuales que guardó ya no son los del color (RN-110) y
    el color queda con los datos de la primera.
11. **US1-CA11** — **Given** un color Inactivo, **When** un Creador intenta registrar una
    solicitud de modificación sobre él, **Then** se rechaza porque solo se modifican colores
    Activos (RN-111); **And** sobre un color Activo con la fecha de vigencia hasta vencida sí se
    puede registrar, por ejemplo para extender su vigencia.
12. **US1-CA12** — **Given** una solicitud de modificación cuyos datos propuestos son iguales a
    los actuales del color, **When** su Creador la verifica, **Then** se rechaza indicando que no
    propone ningún cambio (RN-112) y la solicitud sigue en ELABORADO.

---

### User Story 2 - Inactivar un color (Priority: P2)

El Creador solicita dar de baja un color informando su fecha de vigencia hasta. Al aprobarse, el
color deja de estar vigente cuando vence esa fecha, o pasa a Inactivo en el momento si la fecha
ya pasó: desde entonces no puede elegirse (por ejemplo, como color padre), pero se sigue
pudiendo consultar con su historial. Un BASICO con hijos vigentes no se puede dar de baja.

**Why this priority**: Completa el mantenimiento del catálogo y habilita los escenarios con
colores Inactivos que la 001 dejó para esta feature (D29 de la 001).

**Independent Test**: Inactivar colores BASICO y de otros grupos, con y sin colores hijos, y
comprobar su estado, que siguen consultables y que ya no pueden ser color padre.

**Definition of Ready (DoR)**: historia 1 terminada; reglas RN-108 y RN-109 acordadas.

**Definition of Done (DoD)**: todos sus criterios de aceptación con su prueba en verde; las
reglas RN-104, RN-108 y RN-109 implementadas en el dominio.

**Acceptance Scenarios**:

1. **US2-CA01** — **Given** el color Activo «Rojo tráfico» (RAL 3020), **When** se aprueba una
   solicitud de modificación con fecha de vigencia hasta 31/12 (futura), **Then** el color sigue
   Activo y vigente hasta el 31/12 inclusive, y desde el 1/1 deja de estar vigente (RN-108).
2. **US2-CA02** — **Given** el color Activo «Azul cobalto», **When** se aprueba una solicitud de
   modificación con fecha de vigencia hasta anterior a la fecha de aprobación, **Then** el color
   pasa a Inactivo en ese momento (RN-108).
3. **US2-CA03** — **Given** un color Inactivo o no vigente, **When** se busca en el catálogo o se consulta su
   detalle, **Then** aparece con su estado y su vigencia, y con su historial.
4. **US2-CA04** — **Given** el color BASICO «Rosa» Inactivo, o con su fecha de vigencia hasta
   vencida, **When** un Creador verifica una
   solicitud que lo propone como color padre, **Then** se rechaza porque solo un color BASICO
   vigente puede ser padre (RN-03 de la 001).
5. **US2-CA05** — **Given** el color BASICO «Verde» con colores hijos vigentes, **When** su
   Creador verifica una solicitud que informa su fecha de vigencia hasta, **Then** se rechaza
   indicando que tiene colores hijos vigentes (RN-109); **And** si sus hijos ya no están
   vigentes, la misma solicitud se verifica; **And** si después de verificarla se aprueba un hijo
   nuevo de «Verde», al aprobar la baja se rechaza.
6. **US2-CA06** — *(US2-CA11 de la 001, D29)* **Given** una solicitud de creación VERIFICADO
   cuyo color padre pasó a Inactivo después de la verificación, **When** el Aprobador la
   aprueba, **Then** se aprueba igual, porque al aprobar no se vuelve a comprobar el color padre
   (D1 y FR-007 de la 001).
7. **US2-CA07** — **Given** una solicitud de modificación con fecha de vigencia hasta anterior a
   la fecha de vigencia desde, **When** su Creador la verifica, **Then** se rechaza (RN-104).

---

### User Story 3 - Consultar la evolución de un color (Priority: P3)

Cualquier usuario consulta un color y ve cómo cambió: para cada modificación aprobada, los datos
anteriores y los nuevos, quién la pidió, quién la aprobó y cuándo.

**Why this priority**: Da el rastro de los cambios que pide el problema 4 de la 001; no bloquea
el mantenimiento, por eso va al final.

**Independent Test**: Aprobar varias modificaciones sobre un mismo color y comprobar que su
evolución las muestra en orden, con los datos anteriores y nuevos de cada una.

**Definition of Ready (DoR)**: historias 1 y 2 terminadas.

**Definition of Done (DoD)**: todos sus criterios de aceptación con su prueba en verde.

**Acceptance Scenarios**:

1. **US3-CA01** — **Given** un color con dos modificaciones aprobadas, **When** se consulta su
   evolución, **Then** aparecen las dos, de la más reciente a la más antigua, cada una con los
   datos anteriores, los nuevos, la solicitud que la originó, quién la aprobó y la fecha.
2. **US3-CA02** — **Given** un color sin modificaciones, **When** se consulta su evolución,
   **Then** solo aparece su origen: la solicitud de creación que lo incorporó, o que es un dato
   inicial.
3. **US3-CA03** — **Given** una solicitud de modificación en cualquier estado, **When** se
   consulta su detalle, **Then** muestra los datos actuales del color al registrarla y los
   propuestos.

---

### Edge Cases

- Dos solicitudes de modificación en curso sobre el mismo color: se permiten; al aprobar la
  segunda, se rechaza si los datos actuales que guardó ya no son los del color porque la primera
  se aprobó antes (RN-110). El Creador puede registrar una nueva sobre los datos vigentes.
- Se aprueba un color hijo nuevo de un BASICO después de verificada la solicitud que da de baja
  a ese BASICO: al aprobar la baja se rechaza, porque RN-109 se vuelve a comprobar.
- Una solicitud de modificación cuyos datos propuestos son iguales a los actuales: se rechaza al
  verificar porque no propone ningún cambio (RN-112). Cambiar solo las mayúsculas de la
  denominación sí es un cambio, porque la denominación se guarda tal como se escribe (D21 de la
  001).
- Cambiar el valor de un color BASICO que tiene hijos: los hijos conservan su color padre.
- Modificar un color de los datos iniciales (por ejemplo `BAS-003` «Rojo»), que no tiene fecha
  de vigencia desde (D23 de la 001): la solicitud debe informarla (RN-103).
- Un color con fecha de vigencia hasta igual a hoy sigue vigente (D16 de la 001).
- Proponer como nuevo color padre un color que no es BASICO o no está vigente: se rechaza
  (RN-03 de la 001).
- Proponer para un color BASICO un color padre: se rechaza (RN-02 de la 001).
- Intentar cambiar el código o el grupo de color: no forman parte de los datos que se pueden
  proponer (RN-101, RN-102).
- Solicitar la modificación de un color Inactivo: se rechaza al registrar (RN-111); reactivar un
  color queda fuera de alcance.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-101**: El sistema MUST permitir a un Creador registrar una solicitud de modificación sobre
  un color Activo del catálogo, proponiendo cambios en la denominación, el valor, el color padre
  o la vigencia, y MUST rechazarla sobre un color Inactivo (RN-111).
- **FR-102**: La solicitud de modificación MUST guardar los datos actuales del color al
  registrarla y los datos propuestos, y MUST mostrar ambos en su detalle.
- **FR-103**: La solicitud de modificación MUST seguir el ciclo de vida, los roles y las
  acciones de la solicitud de creación de la 001 (editar, verificar, eliminar, aprobar, observar,
  rechazar y corregir), con las mismas reglas de comentario, idempotencia e historial.
- **FR-104**: Al verificar, el sistema MUST comprobar que los datos propuestos cumplen las
  reglas de valor, de color padre y de denominación única de la 001 (RN-01 a RN-04 de la 001) y
  las reglas RN-103, RN-104, RN-109 y RN-112, y reportar juntas todas las reglas incumplidas.
- **FR-105**: Al aprobar, el sistema MUST rechazar la operación si el color está protegido
  (RN-105), si la solicitud no tiene un color del catálogo asociado (RN-106) o si los datos
  actuales que guardó ya no son los del color (RN-110), y MUST volver a comprobar la denominación única
  como en la 001.
- **FR-106**: Al aprobar, el sistema MUST aplicar los datos propuestos al color sin cambiar su
  código ni su grupo de color, y MUST registrar el cambio en el historial de la solicitud y en la
  evolución del color.
- **FR-107**: Al aprobar una solicitud que informa la fecha de vigencia hasta, el sistema MUST
  aplicar esa fecha y pasar el color a Inactivo solo si ya venció (RN-108). Al verificarla
  y al aprobarla, MUST rechazarla si el color es un BASICO con hijos vigentes (RN-109).
- **FR-108**: Un color Inactivo o no vigente MUST seguir pudiendo consultarse con su historial y
  su evolución, y MUST NOT poder elegirse como color padre.
- **FR-109**: El sistema MUST mostrar la evolución de un color: para cada modificación aprobada,
  los datos anteriores, los nuevos, la solicitud que la originó, quién la aprobó y la fecha, de
  la más reciente a la más antigua.
- **FR-110**: Todos los mensajes MUST estar en español, como en la 001 (FR-018 de la 001).

### Business Rules

- **RN-101 — Código inmutable**: el código del color no se modifica nunca.
- **RN-102 — Datos modificables**: solo se pueden modificar la denominación, el valor, el color
  padre y la vigencia (desde y hasta). El grupo de color no se modifica.
- **RN-103 — Vigencia desde obligatoria y no futura**: en la solicitud de modificación, la fecha
  de vigencia desde es obligatoria, porque el color ya tiene una vigencia real, y no puede ser
  posterior a la fecha en que se verifica.
- **RN-104 — Vigencia coherente**: si se informa la fecha de vigencia hasta, no puede ser
  anterior a la fecha de vigencia desde.
- **RN-105 — Excepciones protegidas**: los colores protegidos (las 4 excepciones del sistema,
  RN-12 de la 001) no se pueden modificar: al aprobar, el sistema rechaza la operación.
- **RN-106 — Color asociado**: una solicitud de modificación sin un color del catálogo asociado
  no se puede aprobar.
- **RN-107 — Mismas reglas que la creación**: los datos propuestos cumplen las reglas por grupo
  de color y de color padre de la 001 (RN-01 a RN-03 de la 001) y la denominación única (RN-04
  de la 001), sin contar el propio color.
- **RN-108 — Inactivación**: inactivar un color es una modificación de su vigencia en la que se
  informa la fecha de vigencia hasta. Al aprobarse, el color sigue Activo y vigente hasta esa
  fecha inclusive y deja de estar vigente desde el día siguiente (D9 y D16 de la 001); si la
  fecha ya pasó al aprobar, el registro pasa de Activo a Inactivo en ese momento. Un color que
  no está vigente no puede seleccionarse y sigue siendo consultable con su historial.
- **RN-109 — BASICO con hijos**: no se puede informar la fecha de vigencia hasta de un color
  BASICO mientras tenga colores hijos vigentes; se comprueba al verificar y otra vez al aprobar.
- **RN-110 — Datos actuales al aprobar**: puede haber varias solicitudes de modificación en curso
  sobre el mismo color; al aprobar, se rechaza la que guardó datos actuales distintos de los que
  el color tiene en ese momento.
- **RN-111 — Solo colores Activos**: la solicitud de modificación se registra sobre un color
  Activo, vigente o con la fecha de vigencia hasta vencida; un color Inactivo no se modifica.
- **RN-112 — Debe cambiar algo**: una solicitud de modificación cuyos datos propuestos son
  iguales a los actuales del color se rechaza al verificar.

### Key Entities

- **Solicitud de modificación**: solicitud de la 001 con tipo de acción Modificación. Además de
  lo que tiene la de creación, lleva el color del catálogo asociado, sus datos actuales al
  registrarla y los datos propuestos.
- **Color (registro del catálogo)**: el de la 001. Con esta feature puede pasar a Inactivo y
  tiene una evolución.
- **Evolución del color**: una entrada por cada modificación aprobada, con los datos anteriores,
  los nuevos, la solicitud de origen, quién la aprobó y la fecha.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-101**: El 100 % de los colores modificados conservan su código y su grupo de color.
- **SC-102**: El 100 % de las modificaciones aprobadas aparecen en la evolución del color con
  sus datos anteriores y nuevos.
- **SC-103**: Ningún color protegido cambia por una solicitud de modificación.
- **SC-104**: El 100 % de los colores Inactivos o no vigentes siguen apareciendo en las consultas
  del catálogo y ninguno se acepta como color padre.
- **SC-105**: Ningún color del catálogo cambia sin una solicitud de modificación aprobada.
- **SC-106**: Ningún color BASICO deja de estar vigente por una solicitud de modificación
  mientras tenga colores hijos vigentes.

## Assumptions

- Al registrar la solicitud no se exige proponer todos los datos: los que no se cambian
  conservan su valor actual.
- Las reglas de identidad, roles, comentarios, idempotencia y mensajes de la 001 se aplican sin
  cambios.

## Out of Scope

- Implementación: la feature es una propuesta; en el proyecto integrador solo se especifica.
- Cambiar el código o el grupo de color de un color.
- Reactivar un color Inactivo.
- Modificar varios colores en una misma solicitud.
- Seguridad, notificaciones y frontend.
