# Prompt – Constitución del proyecto

> Entrada para `/speckit-constitution` (Sesión 02).
> Uso en Claude Code: `/speckit-constitution Crea la constitución usando como entrada @docs/prompts/constitution.md`
> Base: la constitución del proyecto modelo del curso (pedidos y aprobaciones), adaptada.
> Indicación del profesor: el proyecto integrador es una **prueba de concepto pequeña**.

Crea la constitución del proyecto "Catálogo de Colores del Bien". Debe ser la fuente de verdad
no negociable para todas las fases posteriores. Redáctala en español, con palabras MUST /
MUST NOT / SHOULD / MAY según RFC 2119 y principios numerados, cada uno con: Declaración,
Reglas obligatorias, Justificación y Forma de verificación. Mantenla acotada a una prueba de
concepto: el diseño más simple que demuestre el flujo completo de SDD.

## 1. Contexto del producto
- Catálogo maestro de colores para describir los bienes que adquiere una entidad pública.
- Cada color: código, denominación, grupo de color, valor según el grupo, color padre
  opcional y vigencia. Grupos: BASICO (Básico), HEXADECIMAL (Específico), RAL, PANTONE, VITA,
  CMYK, INDICE_COLOR, EXCEPCION (Excepción). Solo un BASICO puede ser padre.
- Ningún color entra al catálogo sin una solicitud aprobada.
- Actores: Creador (elabora, verifica, corrige y elimina sus solicitudes) y Aprobador (aprueba,
  observa o rechaza las verificadas). La spec puede agregar otros roles entre la verificación y
  la aprobación sin enmendar la constitución (sin nombrarlos aquí: llegan con un Change Request).
- Tipo de acción de la solicitud: creación (color nuevo) o modificación (cambiar o inactivar un
  color existente); ambas siguen el mismo ciclo de vida.
- Ciclo de vida resumido: ELABORADO, VERIFICADO, OBSERVADO, APROBADO, RECHAZADO, ELIMINADO.
- La constitución contiene principios; las reglas concretas del negocio (comentarios, límites,
  código, vigencia, permisos de cada transición) van en la especificación de cada feature.
- Incluir diagrama del ciclo de vida y glosario base negocio (español) → código (inglés); el
  glosario completo vive en `docs/glossary.md` y se amplía con cada feature o Change Request.
- Fuera de alcance: frontend, nube, notificaciones y seguridad (usuarios ya autenticados).

## 2. Stack
Java 25; Spring Boot 4.x; MySQL 8 con Flyway; un solo proyecto Gradle con wrapper;
docker-compose (levanta sin pasos manuales); JUnit 5, AssertJ, Mockito, Testcontainers,
ArchUnit, JaCoCo y Postman.

## 3. Principios
1. Especificación como fuente de verdad (spec sin tecnología; prompts en `docs/prompts/`).
2. API-First (OpenAPI, `/api/v1`, errores Problem Details en español).
3. Test-First no negociable (unitarias de reglas, integración con MySQL real en Testcontainers,
   Postman, pruebas ArchUnit de los principios 4 y 8; cada criterio de aceptación con su prueba;
   cobertura 80 %).
4. Arquitectura hexagonal en un solo módulo (domain sin frameworks, application con un caso de
   uso por operación, infrastructure con rest, persistence y config); verificada con ArchUnit.
5. Integridad del catálogo: las reglas del negocio se definen en la spec y se implementan como
   invariantes del dominio; nada entra ni cambia sin solicitud aprobada; devolver o rechazar
   exige comentario; el código no cambia; ningún registro se borra (se inactiva por vigencia).
6. Auditoría y trazabilidad: historial de cada transición, commits que citan tareas,
   bitácora de IA.
7. Simplicidad: nada no pedido, código en inglés, Java 25 moderno donde aporte claridad, sin
   secretos versionados. La forma de identificar al usuario y su rol se decide en el plan.
8. Diseño SOLID, como el principio IX de la constitución del curso pero acotado: SRP, ISP y DIP
   obligatorios (un caso de uso y un puerto por operación; acceso a infraestructura por puertos),
   OCP y LSP recomendados; verificado con ArchUnit.

## 4. Flujo, quality gates y gobernanza
Flujo por feature en ramas con PR: specify (genera el checklist de requisitos) → clarify →
plan → checklist → tasks → analyze → implement → converge. Gates de spec (sin dudas abiertas
ni ítems fallidos en el checklist de requisitos), plan (Constitution Check en PASS y checklist
revisado), implementación (analyze sin CRITICAL) y cierre (pruebas, Postman y converge);
tag `vX.Y.Z` y CHANGELOG al integrar; Change Requests por la spec; enmiendas con versionado
semántico.
