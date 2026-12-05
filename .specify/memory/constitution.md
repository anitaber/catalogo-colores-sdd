<!--
Sync Impact Report
- Version: 1.0.1 → 1.1.0 (MINOR: ampliación material de una regla, sin principios nuevos)
- Principio modificado: II. API-First — se agregan dos reglas obligatorias: las interfaces y DTOs
  del adaptador REST se generan desde el contrato con `org.openapi.generator` (código generado
  en `build/generated`, no versionado ni editado a mano), y las operaciones que crean o cambian
  de estado una solicitud aceptan `Idempotency-Key` sin efectos duplicados.
- Ajustes derivados: Stack tecnológico (generador de OpenAPI); forma de verificación del
  Principio II (prueba de idempotencia).
- Motivo: decisiones P2 y P4 del plan de la feature 001, tomadas por la dueña del producto para
  seguir el proyecto modelo del curso; pasan de decisión del plan a regla del proyecto.
- Plantillas: plan-template ✅ sin cambios · spec-template ✅ sin cambios · tasks-template ✅ sin
  cambios.
- Artefactos afectados (✅ actualizados): specs/001-registro-aprobacion-colores/spec.md (caso
  límite de acciones repetidas), plan.md (Constitution Check del Principio II; ambos puntos salen
  de Complexity Tracking), research.md (R-03, R-05).
- Enmienda anterior: 1.0.0 → 1.0.1 (PATCH), excepción de los datos iniciales en el Principio V.
-->

# Constitución del Catálogo de Colores del Bien

Esta constitución es la fuente de verdad no negociable para todas las fases de Spec Kit
(`/speckit-specify`, `/speckit-clarify`, `/speckit-plan`, `/speckit-tasks`,
`/speckit-analyze`, `/speckit-implement`, `/speckit-converge`). Las palabras MUST, MUST NOT,
SHOULD y MAY se interpretan según RFC 2119.

El proyecto es una **prueba de concepto pequeña**: demuestra el flujo completo de Spec-Driven
Development sobre un caso real, con el diseño más simple que cumpla estos principios.

## Contexto del producto

Una entidad pública mantiene un **catálogo maestro de colores** para describir los bienes que
adquiere (cartuchos de tinta, mobiliario, uniformes, material dental, etc.). Cada color tiene
código, denominación, **grupo de color**, valor según el grupo, color padre opcional y
vigencia. Ningún color entra al catálogo directamente: se incorpora mediante una **solicitud**
que pasa por un flujo de verificación y aprobación, salvo los datos iniciales que defina la
especificación.

Las solicitudes tienen un **tipo de acción**: **creación** (incorporar un color nuevo al
catálogo) o **modificación** (cambiar los datos de un color existente o inactivarlo). Ambas
siguen el mismo ciclo de vida; las reglas propias de cada una se definen en la especificación
de su feature.

**Actores**:

- **Creador**: elabora, verifica, corrige y elimina sus solicitudes.
- **Aprobador**: decide sobre las solicitudes verificadas: las aprueba, las observa (regresan
  al Creador) o las rechaza.

La especificación de una feature MAY agregar otros roles que actúen entre la verificación y la
aprobación, con sus estados, sin enmendar esta constitución.

**Grupos de color**: BASICO (Básico), HEXADECIMAL (Específico), RAL, PANTONE, VITA, CMYK,
INDICE_COLOR y EXCEPCION (Excepción). Cada grupo define el formato de su valor y si admite o
exige color padre; solo un color BASICO puede ser padre. El detalle de reglas MUST fijarse en
la especificación de cada feature.

**Ciclo de vida de la solicitud** (resumen; las reglas de cada transición se definen en la
especificación de la feature):

```mermaid
stateDiagram-v2
    [*] --> ELABORADO: Registrar
    ELABORADO --> VERIFICADO: Verificar
    ELABORADO --> ELIMINADO: Eliminar
    VERIFICADO --> APROBADO: Aprobar
    VERIFICADO --> OBSERVADO: Observar
    VERIFICADO --> RECHAZADO: Rechazar
    OBSERVADO --> ELABORADO: Corregir
    OBSERVADO --> ELIMINADO: Eliminar
    APROBADO --> [*]
    RECHAZADO --> [*]
    ELIMINADO --> [*]
```

Estados terminales: APROBADO, RECHAZADO y ELIMINADO. Una **solicitud** es un **documento**;
un color aprobado es un **registro** del catálogo.

El diagrama muestra el flujo base. La especificación MAY agregar otros roles y estados entre
VERIFICADO y la decisión final del Aprobador, sin enmendar esta constitución, siempre que se
respeten los principios.

**Glosario** (español del negocio → inglés del código):

| Negocio | Código |
|---------|--------|
| Grupo de color | `ColorGroup` |
| Color padre | `parentColor` |
| Solicitud de color (documento) | `ColorRequest` |
| Tipo de acción: Creación / Modificación | `ActionType`: `CREATION` / `MODIFICATION` |
| Registro (color aprobado del catálogo) | `Color` |
| Vigencia (fecha desde / fecha hasta) | `validFrom` / `validTo` |
| Estado del registro: Activo / Inactivo | `RecordStatus`: `ACTIVE` / `INACTIVE` |
| Comentario (al observar o rechazar) | `Comment` |
| Creador / Aprobador | `Creator` / `Approver` |
| Historial de la solicitud | `RequestHistory` |
| ELABORADO / VERIFICADO / OBSERVADO | `DRAFTED` / `VERIFIED` / `RETURNED` |
| APROBADO / RECHAZADO / ELIMINADO | `APPROVED` / `REJECTED` / `DELETED` |

Este es el glosario base. El glosario completo MUST mantenerse en `docs/glossary.md` y
ampliarse con cada feature o Change Request que introduzca términos nuevos.

**Fuera de alcance**: frontend, despliegue en la nube, notificaciones y seguridad. Los
usuarios ya existen y están autenticados; sus roles se gestionan fuera del sistema.

## Principios fundamentales

### I. Especificación como fuente de verdad

**Declaración**: La especificación gobierna el desarrollo; el código se deriva de ella y se
valida contra ella, nunca al revés.

**Reglas obligatorias**:

- Todo cambio de comportamiento MUST entrar por la especificación y recorrer
  spec → plan → tasks → código.
- El código MUST NOT modificarse sin una tarea en `tasks.md` que lo respalde.
- `spec.md` MUST NOT contener tecnología: lenguajes, frameworks, tablas ni endpoints.
- Cada `spec.md` MUST incluir historias priorizadas (P1, P2…), requisitos funcionales (FR),
  reglas de negocio (RN), criterios de éxito medibles (SC) y la sección Clarifications.
- Los prompts de cada fase MUST versionarse en `docs/prompts/`.

**Justificación**: Garantiza trazabilidad y que cualquier persona pueda continuar el proyecto
leyendo los artefactos.

**Forma de verificación**: `/speckit-analyze` sin hallazgos CRITICAL antes de implementar y
`/speckit-converge` en Converged (o brechas reconocidas) al cerrar cada feature.

### II. API-First

**Declaración**: El contrato de la API se define antes de programar los endpoints.

**Reglas obligatorias**:

- El contrato OpenAPI (`api/openapi.yaml`) MUST existir y estar revisado antes de implementar
  cualquier endpoint, versionado por URL (`/api/v1/...`).
- Los errores MUST devolverse en formato Problem Details (RFC 9457) con un código de error de
  negocio y un mensaje en español.
- Las interfaces y DTOs del adaptador REST MUST generarse desde el contrato con el plugin
  Gradle `org.openapi.generator`, como tarea de la que depende `compileJava`. El código generado
  MUST ubicarse en `build/generated` y MUST NOT editarse a mano ni versionarse.
- Las operaciones que crean o cambian de estado una solicitud MUST aceptar la cabecera
  `Idempotency-Key`; repetir una petición con la misma clave MUST devolver el mismo resultado
  sin efectos duplicados.

**Justificación**: Definir el contrato primero evita retrabajo y permite derivar de él las
pruebas funcionales con Postman.

**Forma de verificación**: La colección Postman (`docs/postman/`) se deriva del contrato y pasa
contra la aplicación levantada; el build falla si un controlador no cumple la interfaz
generada; una prueba de integración repite cada operación con la misma `Idempotency-Key` y
comprueba que no hay efectos duplicados.

### III. Test-First (NO NEGOCIABLE)

**Declaración**: Ninguna regla de negocio se programa sin una prueba que falle primero.

**Reglas obligatorias**:

- Ciclo Red → Green → Refactor.
- Pruebas:
  - Unitarias del dominio (grupos de color, color padre, transiciones), sin Spring ni base de
    datos.
  - Integración de los endpoints contra MySQL 8 real con Testcontainers; H2 u otras bases en
    memoria MUST NOT usarse.
  - Funcionales con Postman, siguiendo los escenarios de `quickstart.md`.
  - Pruebas de arquitectura (ArchUnit) para las reglas de los Principios IV y VIII.
- Cada criterio de aceptación (Dado/Cuando/Entonces) MUST tener al menos una prueba que lo
  cubra.
- Cobertura mínima con JaCoCo: 80 % de líneas. El build MUST fallar si no se cumple.
- Las tareas de `/speckit-tasks` MUST listar cada prueba antes de su implementación.

**Justificación**: Las pruebas escritas desde los criterios de aceptación demuestran que el
código cumple la especificación.

**Forma de verificación**: `./gradlew check` en verde y colección Postman en verde.

### IV. Arquitectura hexagonal en un solo módulo

**Declaración**: El dominio es el centro del sistema y no depende de ningún framework. Se usa
una arquitectura hexagonal (puertos y adaptadores) dentro de un único proyecto, como propone
el material del curso para el plan técnico.

**Reglas obligatorias**:

- Un solo proyecto Gradle (no multi-módulo) con las capas separadas por paquetes:
  - `domain`: reglas del catálogo, agregados, objetos de valor y puertos de salida.
  - `application`: casos de uso (puertos de entrada), uno por operación de negocio.
  - `infrastructure`: adaptadores `rest` (controladores), `persistence` (JPA y MySQL) y
    `config` (Spring).
- El paquete `domain` MUST ser Java puro: MUST NOT importar Spring, JPA, Jackson ni ningún
  otro framework.
- Las reglas de negocio (valor por grupo de color, color padre, transiciones de estado,
  permisos por rol) MUST vivir en `domain`; los casos de uso solo orquestan y los adaptadores
  solo traducen. Una regla de negocio MUST NOT implementarse en un controlador ni en un
  repositorio.
- Las dependencias MUST apuntar hacia el dominio: `infrastructure` → `application` →
  `domain`. Las entidades JPA MUST permanecer en `infrastructure.persistence` y mapearse al
  modelo de dominio.

**Justificación**: Aísla las reglas del catálogo de la tecnología, permite probarlas sin base
de datos y deja la regla de arquitectura verificable en la demo. Se descarta el multi-módulo
del proyecto modelo porque añade complejidad sin aportar valor a una prueba de concepto.

**Forma de verificación**: Prueba ArchUnit que falla si `domain` importa paquetes de framework
o si `domain` o `application` dependen de `infrastructure`.

### V. Integridad del catálogo de colores

**Declaración**: Las reglas del catálogo y del flujo de la solicitud son invariantes del
dominio y no pueden eludirse desde ninguna capa.

**Reglas obligatorias**:

- Las reglas de negocio del catálogo (formato del valor por grupo de color, color padre,
  transiciones de estado y permisos por rol) MUST definirse en la especificación de la
  feature, con sus criterios de aceptación, y MUST implementarse como invariantes del dominio.
- Toda transición de estado MUST validarse en el agregado de la solicitud; una transición no
  definida en la especificación MUST rechazarse con un error de negocio.
- Un color MUST NOT entrar al catálogo, ni cambiar, sin una solicitud aprobada. Única
  excepción: los datos iniciales (semilla) que la especificación de una feature defina de forma
  explícita, que se cargan una sola vez al iniciar el catálogo y no tienen solicitud de origen.
- Toda decisión que devuelve o rechaza una solicitud MUST quedar justificada con un
  comentario.
- La identificación de un registro del catálogo (su código) MUST NOT modificarse una vez
  asignada.
- Un registro del catálogo MUST NOT borrarse: inactivarlo es una modificación de su vigencia;
  el registro pasa a Inactivo, deja de poder seleccionarse, pero conserva sus datos e historial
  y sigue siendo consultable.

**Justificación**: Un color mal clasificado o aprobado sin control contamina el catálogo que
usan otros procesos. Las reglas concretas viven en la especificación para poder cambiarlas
con clarify o con un Change Request sin enmendar esta constitución.

**Forma de verificación**: Cada regla y cada transición inválida de la especificación tiene
su prueba unitaria de dominio.

### VI. Auditoría y trazabilidad

**Declaración**: Todo cambio de estado de una solicitud es reconstruible, y todo cambio de
código se rastrea hasta su requisito.

**Reglas obligatorias**:

- Toda transición MUST registrar en el historial: usuario, rol, fecha y hora, estado anterior,
  estado nuevo y comentario (si aplica). El historial no se modifica ni se borra.
- Los commits MUST ser pequeños, seguir Conventional Commits y citar la tarea
  (`feat: T012 ...`).
- MUST poder recorrerse la cadena FR → historia → tarea → prueba → commit.
- El uso de IA MUST registrarse en `docs/bitacora-ia.md` (qué se aceptó, corrigió o rechazó).

**Justificación**: La auditoría es un requisito del negocio y la trazabilidad es la evidencia
de que el desarrollo siguió la especificación.

**Forma de verificación**: Prueba que verifica una entrada de historial por transición;
matriz de cobertura de `/speckit-analyze`; `git log` con referencias a tareas.

### VII. Simplicidad

**Declaración**: Se construye solo lo especificado, de la forma más simple posible.

**Reglas obligatorias**:

- MUST NOT agregarse funcionalidades, dependencias ni capas no pedidas. Toda complejidad
  adicional MUST justificarse en `research.md` y en Complexity Tracking del plan.
- El código MUST estar en inglés según el glosario; los mensajes al usuario y la
  documentación de negocio, en español.
- Las características de Java 25 (records, sealed interfaces, pattern matching) SHOULD usarse
  donde aporten claridad.
- Los secretos MUST NOT versionarse en el repositorio.

**Justificación**: El alcance debe caber en el tiempo disponible; lo no pedido genera deuda
técnica y código fuera de las tareas.

**Forma de verificación**: `/speckit-converge` marca como "unrequested" el código sin tarea.

### VIII. Diseño SOLID

**Declaración**: Cada pieza del diseño tiene un solo motivo de cambio y depende de
abstracciones, para que las reglas del catálogo se extiendan sin romper lo que ya funciona.

**Reglas obligatorias**:

- **SRP** (Single Responsibility Principle): cada caso de uso MUST exponer exactamente una
  operación de negocio (registrar, verificar, aprobar, observar, rechazar, corregir, eliminar,
  consultar).
- **ISP** (Interface Segregation Principle): cada puerto de entrada MUST tener una sola
  operación; MUST NOT existir interfaces que agrupen varias responsabilidades.
- **DIP** (Dependency Inversion Principle): `application` MUST acceder a la infraestructura
  solo mediante puertos; los adaptadores MUST depender de los puertos, no de clases concretas.
- **OCP** (Open/Closed Principle) y **LSP** (Liskov Substitution Principle) SHOULD aplicarse:
  un grupo de color nuevo se agrega con su propia regla, sin modificar las existentes, y toda
  implementación de un puerto se comporta igual ante el dominio.

**Justificación**: Casos de uso pequeños aíslan el motivo de cambio de cada regla y permiten
aplicar un Change Request (por ejemplo, un nuevo rol antes de la aprobación) sin reabrir el resto del
flujo. Es la corrección que el curso hizo sobre el código generado por IA en el proyecto modelo.

**Forma de verificación**: Reglas ArchUnit en `./gradlew check`: un método público por puerto
de entrada y adaptadores sin dependencias hacia servicios concretos de `application`.

## Stack tecnológico

Sustituir cualquier elemento requiere una enmienda.

- **Lenguaje**: Java 25.
- **Framework**: Spring Boot 4.x (Web MVC, Data JPA, Bean Validation, Actuator).
- **Contrato**: OpenAPI 3.1 con el plugin Gradle `org.openapi.generator`.
- **Base de datos**: MySQL 8 con migraciones Flyway (base liviana recomendada en el curso).
- **Build**: un solo proyecto Gradle (Kotlin DSL) con Gradle Wrapper (`./gradlew`).
- **Contenedores**: `docker-compose.yml` (aplicación + MySQL 8); la aplicación MUST levantar
  con `docker compose up` sin pasos manuales.
- **Pruebas**: JUnit 5, AssertJ, Mockito, Testcontainers, ArchUnit, JaCoCo y Postman.

## Flujo de desarrollo y quality gates

- Flujo por feature: `/speckit-specify` (genera el checklist de calidad de requisitos) →
  `/speckit-clarify` → `/speckit-plan` → `/speckit-checklist` → `/speckit-tasks` →
  `/speckit-analyze` → `/speckit-implement` → `/speckit-converge`.
- Cada feature se desarrolla en su propia rama (`NNN-nombre-feature`) y se integra a `main`
  mediante pull request.
- **Gate de especificación**: no se pasa a `/speckit-plan` con preguntas abiertas en
  Clarifications ni con ítems fallidos en `checklists/requirements.md`.
- **Gate de plan**: el Constitution Check del `plan.md` MUST estar en PASS y el checklist del
  plan MUST estar revisado antes de `/speckit-tasks`.
- **Gate de implementación**: no se ejecuta `/speckit-implement` con hallazgos CRITICAL.
- **Gate de cierre**: `./gradlew check` en verde, Postman en verde y `/speckit-converge` en
  Converged o con brechas reconocidas.
- **Versionado**: al integrar cada feature o Change Request a `main` se crea un tag `vX.Y.Z`
  y se actualiza `CHANGELOG.md`.
- Los cambios de negocio posteriores se gestionan como Change Request: primero la
  especificación, luego plan, tareas y código.
- La persona desarrolladora revisa y aprueba cada artefacto generado por IA; la IA no aprueba
  su propio trabajo.

## Governance

- Esta constitución prevalece sobre cualquier otro artefacto o práctica.
- Las enmiendas MUST documentarse en este archivo con su justificación, fecha e impacto.
- Versionado semántico: MAJOR si se elimina o redefine un principio; MINOR si se agrega un
  principio o se amplía una regla; PATCH para aclaraciones.
- Cada `plan.md` MUST incluir un Constitution Check que recorra los principios I a VIII; las
  excepciones MUST registrarse en Complexity Tracking.

### Historial de enmiendas

| Versión | Fecha | Cambio | Justificación | Impacto |
|---|---|---|---|---|
| 1.1.0 (MINOR) | 2026-12-05 | Principio II: interfaces generadas desde OpenAPI e idempotencia con `Idempotency-Key`; Stack | Decisiones P2 y P4 de la dueña del producto para seguir el proyecto modelo del curso; obligatorias también para futuras features y Change Requests | Spec 001 (caso límite de acciones repetidas), plan 001 (Constitution Check, Complexity Tracking), research R-03 y R-05 |
| 1.0.1 (PATCH) | 2026-12-05 | Principio V y Contexto: excepción explícita para los datos iniciales (semilla) | La spec 001 (FR-017, D8) define 16 colores iniciales sin solicitud de origen, como en el sistema real; sin la aclaración, el principio V los prohibía | Aclaración: no cambia ningún principio. Afecta solo a la spec 001 (FR-017, SC-005) |

**Version**: 1.1.0 | **Ratified**: 2026-12-03 | **Last Amended**: 2026-12-05
