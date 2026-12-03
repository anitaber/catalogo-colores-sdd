# Catálogo de Colores del Bien — Proyecto Integrador SDD

Proyecto final del curso **AI-Spec Driven Development with Java** (Galaxy Training),
desarrollado con **GitHub Spec Kit** siguiendo el flujo:

`constitution → specify → clarify → plan → checklist → tasks → analyze → implement → converge → Change Request`

## Caso de negocio

Una entidad pública necesita un **catálogo maestro de colores** para describir los bienes
que adquiere (cartuchos de tinta, mobiliario, uniformes, material dental). Cada color
pertenece a un **grupo de color** (Básico, Específico, RAL, PANTONE, VITA, CMYK, Índice de
color, Excepción) que define cómo se valida su valor y si puede o debe tener un **color
padre** Básico.

Ningún color entra al catálogo sin una **solicitud**: el **Creador** la elabora y la verifica
(el sistema valida los datos mínimos) y el **Aprobador** la aprueba, observa o rechaza. Al
aprobarse, el color entra al catálogo con su código y vigencia.

| Feature | Estado | Qué resuelve |
|---|---|---|
| `001-registro-aprobacion-colores` | Se implementa | Registro de colores con reglas por grupo y color padre, flujo ELABORADO → VERIFICADO → APROBADO / OBSERVADO / RECHAZADO, y consulta del catálogo |
| `002-modificacion-vigencia-colores` | Propuesta (solo especificada) | Modificar o inactivar colores aprobados |
| `CR-001` | Change Request | Nuevo rol Evaluador (estado VALIDADO) antes del Aprobador |

## Estado

🚧 En especificación. Ver `specs/` y `docs/bitacora-ia.md`.

## Cómo ejecutar

> Se completará en la fase de implementación (Docker Compose + `./gradlew`).

## Estructura

```
.specify/memory/constitution.md   # principios del proyecto
specs/NNN-<feature>/              # spec, plan, tasks y demás artefactos por feature
docs/prompts/                     # prompts de cada fase, usados con @ en Claude Code
docs/bitacora-ia.md               # qué propuso la IA y qué se aceptó, corrigió o rechazó
docs/analyze-report.md            # resultado de /speckit-analyze
```
