# Prompt – Especificación de la feature 001: Registro y aprobación de colores del bien

> Entrada para `/speckit-specify` (Sesión 03).
> Uso en Claude Code: `/speckit-specify Especifica la feature usando como entrada @docs/prompts/features/001-registro-aprobacion-colores/01-specify.md`
> Solo **necesidad de negocio**: no incluir tecnologías, endpoints, tablas ni nombres de clases.
> Fuente del negocio: catálogo de colores del bien de un sistema real de gestión de bienes.

## Nombre corto de la feature
registro-aprobacion-colores

## Problema
Hoy los colores de los bienes no tienen un catálogo controlado ni estándares técnicos:
1. **Catálogo limitado** a nombres o colores básicos: no se distingue un «rojo» genérico de un
   rojo RAL 3020 o un Pantone 286 C, aunque cada tipo de bien usa su propio estándar (tintas y
   tóneres CMYK, material dental VITA, pigmentos con índice de color).
2. **Valores que no respetan su estándar**, por ejemplo un CMYK registrado como `0,120,0,0`.
3. **Colores sin una jerarquía clara**: colores específicos que no se agrupan bajo un color
   básico.
4. **Altas y cambios sin revisión ni rastro**: colores que entran o cambian sin aprobación y sin
   saber quién ni cuándo.

## Necesidad de negocio
Una entidad pública necesita un **catálogo maestro de colores** para describir los bienes que
adquiere (cartuchos de tinta, mobiliario, uniformes, material dental, etc.). Ningún color entra
al catálogo directamente: se incorpora mediante una **solicitud** que elabora un **Creador** y
decide un **Aprobador**. Cada solicitud propone **un solo color**.

### Datos del color
Código, denominación, grupo de color, valor, color padre opcional y vigencia (desde y hasta opcional).
El **código** y la **fecha de vigencia desde** los asigna el sistema recién cuando la solicitud
se aprueba. La denominación no puede repetirse entre colores vigentes del catálogo.

### Reglas por grupo de color

El negocio llama **grupo de color** a esta clasificación (Básico, Específico, Excepción y
otros estándares). Usar ese término en la spec.

| Grupo de color | Valor | Formato y ejemplo | Color padre |
|---|---|---|---|
| BASICO (Básico) | Obligatorio | Numeral y 6 caracteres hexadecimales. Ej.: #FF0000 | No permitido |
| HEXADECIMAL (Específico) | Obligatorio | Igual que BASICO. Ej.: #3CB371 | Obligatorio, debe ser un BASICO vigente |
| RAL | Obligatorio | "RAL" y 4 dígitos. Ej.: RAL 3020 | Opcional (se advierte si falta) |
| PANTONE | Obligatorio | 2 a 4 dígitos y hasta 3 letras. Ej.: Pantone 286 C | Opcional (se advierte si falta) |
| VITA (dental) | Obligatorio | Letra A–D, dígito 1–4 y opcional ".5". Ej.: A3.5 | Opcional (se advierte si falta) |
| CMYK | Obligatorio | Cuatro porcentajes 0–100 separados por comas. Ej.: 0,100,100,0 | Opcional (se advierte si falta) |
| INDICE_COLOR | Obligatorio | Texto del índice de color. Ej.: CI Pigment Blue 15:3 | Opcional (se advierte si falta) |
| EXCEPCION (Excepción) | Opcional | Transparente, Bicolor, Tricolor o Multicolor | No permitido |

Solo los colores BASICO pueden ser padres. Un color no puede ser padre de sí mismo ni formar
relaciones circulares en la jerarquía.

Semilla inicial (datos cargados desde el inicio, todos Activos): los 8 grupos de color; 12
colores BASICO (Negro, Blanco, Rojo, Verde, Azul, Amarillo, Naranja, Morado, Marrón, Gris,
Rosa y Cian); y 4 excepciones protegidas (Transparente, Bicolor, Tricolor y Multicolor).

### Flujo de la solicitud

| # | Estado actual | Acción | Quién | Estado nuevo | Reglas |
|---|---|---|---|---|---|
| 1 | — | Registrar | Creador | ELABORADO | Denominación no repetida en el catálogo vigente |
| 2 | ELABORADO | Editar | Creador | ELABORADO | — |
| 3 | ELABORADO | Verificar | Creador (el de la solicitud) | VERIFICADO | El sistema valida datos mínimos, formato del grupo y color padre |
| 4 | ELABORADO | Eliminar | Creador | ELIMINADO | — |
| 5 | VERIFICADO | Aprobar | Aprobador | APROBADO | Sin comentario; código correlativo; vigencia desde = fecha de aprobación; el registro queda Activo |
| 6 | VERIFICADO | Observar | Aprobador | OBSERVADO | Comentario obligatorio (hasta 1000 caracteres); regresa al Creador |
| 7 | VERIFICADO | Rechazar | Aprobador | RECHAZADO | Comentario obligatorio (hasta 1000 caracteres); el catálogo no cambia |
| 8 | OBSERVADO | Corregir | Creador | ELABORADO | Sin comentario; se debe verificar de nuevo |
| 9 | OBSERVADO | Eliminar | Creador | ELIMINADO | — |

Cualquier otra transición se rechaza. APROBADO, RECHAZADO y ELIMINADO son estados finales.

`ELABORADO → VERIFICADO → APROBADO | OBSERVADO | RECHAZADO`; `OBSERVADO → ELABORADO` (al
corregir); y `ELABORADO | OBSERVADO → ELIMINADO`.

- **Creador**: registra la solicitud (queda ELABORADO), la edita mientras está ELABORADO, la
  **elimina** si está ELABORADO u OBSERVADO, y la **verifica** él mismo cuando está lista. Solo el Creador de la solicitud puede
  verificarla.
- Al verificar, el sistema **valida que estén los datos mínimos** (denominación, grupo de color y
  las reglas de valor y color padre de su grupo). Si falta algo, la solicitud no pasa a VERIFICADO.
- **Aprobador**: solo actúa sobre solicitudes VERIFICADAS y necesita el rol Aprobador. Puede
  **aprobar** (sin comentario), **observar** o **rechazar**. Observar y rechazar exigen un
  comentario de hasta 1000 caracteres. Rechazar no modifica el catálogo.
- Al **aprobar**, el sistema asigna un código correlativo y la fecha de vigencia desde (la de
  aprobación), y el color pasa a **Registros** con estado **Activo**, guardando el número del
  documento (solicitud) que lo originó. Aprobar no vuelve a validar los datos del color: eso
  ocurre al registrar y al verificar.
- Al **observar**, la solicitud regresa al Creador con el comentario del Aprobador. Una
  solicitud **OBSERVADA** la corrige el Creador (sin dejar comentario); vuelve a ELABORADO y debe
  verificarse de nuevo. También puede eliminarla.
- Solo el Aprobador deja comentarios: obligatorio al observar y al rechazar. El Creador no deja
  comentarios en ninguna acción.
- RECHAZADO, APROBADO y ELIMINADO son estados finales.
- Cada cambio de estado queda en el historial: quién, con qué rol, cuándo, estado anterior,
  estado nuevo y comentario.

### Vocabulario del negocio
- **Documento**: la solicitud y su flujo de estados (pestaña Documentos).
- **Registro**: el color ya aprobado en el catálogo (pestaña Registros).

### Preguntas abiertas para clarify
- Si el color padre se da de baja entre la verificación y la aprobación, ¿se aprueba igual?
- Si dos solicitudes con la misma denominación se verifican a la vez, ¿cómo se evita que ambas
  queden aprobadas?
- ¿Pueden dos colores del catálogo tener el mismo valor (por ejemplo, dos #FF0000)?

## Necesidades de consulta
- Consultar el catálogo filtrando por grupo de color, por color padre, por vigencia y por texto (código o
  denominación), y ver el detalle de un color con sus colores hijos.
- El Creador consulta sus solicitudes; el Aprobador ve las solicitudes VERIFICADAS pendientes.
- Ver el historial de una solicitud.

## Historias sugeridas
- El Creador registra una solicitud de color aplicando las reglas por grupo de color y de
  color padre, y la verifica (el sistema valida los datos mínimos).
- El Aprobador aprueba, observa o rechaza la solicitud verificada; al aprobar, el color entra
  al catálogo. El Creador corrige y vuelve a verificar una solicitud observada.
- Consultar y filtrar el catálogo y el historial de una solicitud.

Propón la prioridad de cada historia según la lógica del negocio (qué necesita qué para
funcionar). Varias historias pueden compartir prioridad. El flujo mínimo del catálogo es
registrar, verificar y aprobar.

## Fuera de alcance
- Modificar o inactivar colores ya aprobados (feature 002, propuesta).
- Seguridad: los usuarios ya existen y están autenticados; sus roles se gestionan fuera.
- Notificaciones y frontend.

## Indicaciones para la spec
- Historias de usuario priorizadas, cada una con prueba independiente y escenarios
  Dado / Cuando / Entonces (caso principal, alternativo y límite).
- Cada historia con su **DoR** (lista para empezar) y su **DoD** (terminada).
- Criterios de aceptación codificados por historia (US1-CA01, US1-CA02…) para trazarlos a
  tareas y pruebas.
- Requisitos FR-xxx, reglas de negocio RN-xx y criterios de éxito SC-xxx medibles y sin
  tecnología.
- Diagrama Mermaid `stateDiagram-v2` con los estados de la solicitud.
- Casos límite explícitos: formatos inválidos por grupo de color, padre no BASICO o no vigente, color
  padre en un BASICO o EXCEPCION, color padre de sí mismo o relación circular, denominación duplicada, verificar sin datos mínimos, actuar
  sobre una solicitud en un estado que no corresponde, verificar una solicitud de otro Creador, eliminar una solicitud VERIFICADA o
  APROBADA.
