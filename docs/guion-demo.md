# Guion de la demo (4 minutos)

Demo en vivo de la presentación: feature 001 con el CR-001 (v0.2.0). Usa la colección Postman
`docs/postman/catalogo-colores.postman_collection.json` (carpeta «Recorrido de la demo») y una
terminal **bash**. Los pasos técnicos están en
`specs/001-registro-aprobacion-colores/quickstart.md`. Los comandos para copiar y pegar, en el
orden de la presentación, están en `docs/comandos-demo.md`.

## Antes de presentar (15 minutos antes)

- [ ] Base limpia y aplicación arriba: `docker compose down -v`, `docker compose up -d --build`.
      Esperar a que `curl -s http://localhost:8080/actuator/health` devuelva `"status":"UP"`
      (comandos en la sección 1 de `docs/comandos-demo.md`).
- [ ] Postman abierto, con la colección y el environment «catalogo-colores» seleccionados y la
      carpeta «Recorrido de la demo» desplegada.
- [ ] Terminal en bash, en la carpeta del repo, con el comando de ArchUnit ya escrito.
- [ ] VS Code abierto con los artefactos que el jurado puede pedir (guía del paso 10):
      `specs/001-registro-aprobacion-colores/spec.md`, `plan.md`, `tasks.md` (en la «Matriz de
      trazabilidad» y la «Trazabilidad del CR-001»), `docs/analyze-report.md` y
      `docs/prompts/change-requests/CR-001-validacion-evaluador.md`.
- [ ] La PPT abierta en la diapositiva de capturas de la demo (plan B).
- [ ] Notificaciones silenciadas y letra grande en Postman y en la terminal.

> La colección se puede repetir sin reiniciar la base: cada corrida usa una «Turquesa» con un
> sufijo distinto. Con la base limpia, el color aprobado es `COL-000001`.

## Recorrido

| Tiempo | En pantalla | Qué digo | Qué se ve |
|---|---|---|---|
| 0:00 | Terminal: `docker compose ps` y el health | «La aplicación se levanta con un solo comando: MySQL 8.4 y la app. Flyway crea el esquema y carga los datos iniciales.» | Los dos contenedores arriba y `"status":"UP"` |
| 0:20 | Postman: **1. Datos iniciales** | «Estos son los 12 colores Básico que trae la base. Son los únicos que pueden ser color padre.» | 200; `BAS-001` a `BAS-012`, Activos |
| 0:40 | **2. Registrar Turquesa** | «Ana, con rol Creador, registra un color con su grupo y su valor. Queda ELABORADO.» | 201; `status: DRAFTED`; número de solicitud |
| 1:00 | **3. Verificar** | «Al verificar, el sistema comprueba el valor según el grupo, el color padre y que el nombre no exista. Si algo falla, informa todos los errores juntos.» | 200; `VERIFIED` |
| 1:20 | **4. Aprobar**, *antes* de validar | «Esto es el CR-001. Luis, con rol Aprobador, intenta aprobar, pero ahora el Aprobador solo decide sobre solicitudes validadas.» | **409** `TRANSITION_NOT_ALLOWED`, `rule: RN-11`: «No se puede pasar la solicitud de VERIFIED a APPROVED.» |
| 1:40 | **3b. Validar** | «Eva, con el rol nuevo Evaluador, la valida. Es el estado nuevo VALIDADO.» | 200; `VALIDATED` |
| 2:00 | **4. Aprobar** otra vez | «Ahora sí: Luis la aprueba. El color entra al catálogo con un código correlativo y vigencia desde hoy.» | 200; `APPROVED`; `COL-000001` Activo, `validFrom` de hoy |
| 2:20 | **5. Consultar el catálogo** | «Ya aparece en el catálogo.» | `COL-000001` «Turquesa …» |
| 2:35 | **6. Historial** | «Cada acción queda en el historial, con quién la hizo, con qué rol y los estados anterior y nuevo. Solo se agregan entradas.» | 4 entradas: REGISTERED, VERIFIED, VALIDATED, APPROVED |
| 2:55 | Carpeta «Casos límite»: **Denominación repetida** | «Un caso límite: el nombre «rojo» ya existe. El error dice qué regla se incumplió (RN-04) y está en español.» | **422** `NAME_ALREADY_EXISTS`, `rule: RN-04` |
| 3:20 | Terminal: `./gradlew test --tests '*ArchitectureTest'` (unos 15 s) | «Mientras corre: la arquitectura es hexagonal. Esta prueba falla si el dominio usa Spring o si un caso de uso tiene más de un método. En total son 297 pruebas en verde, con 96 % de cobertura.» | `BUILD SUCCESSFUL` |
| 3:45 | Cierre | «El cambio del CR-001 se hizo editando la misma spec: está todo trazado desde el requisito hasta el commit.» | — |

> En el paso 1:20, Postman marca en rojo la prueba de «4. Aprobar», porque esa prueba espera
> 200. Es lo esperado: muestra que el CR-001 cambió la regla.

## Si algo falla

| Problema | Qué hago |
|---|---|
| La app no responde | Paso a la diapositiva de capturas y sigo contando con ellas (plan B) |
| «2. Registrar» da 422 por el nombre | Vuelvo a ejecutarlo: el sufijo de «Turquesa» cambia en cada envío |
| Me quedo sin tiempo | Salto la consulta del catálogo (2:20) y voy directo al historial |
| ArchUnit tarda | Muestro la última corrida o el reporte de JaCoCo mientras termina |

## Capturas para el plan B

Una por fila del recorrido, tomadas en el ensayo:

1. `docker compose ps` y el health en `UP`.
2. Datos iniciales (respuesta con los 12 colores).
3. Registrar → `DRAFTED`.
4. Verificar → `VERIFIED`.
5. Aprobar sin validar → 409.
6. Validar → `VALIDATED`.
7. Aprobar → `APPROVED` y `COL-000001`.
8. Catálogo con la Turquesa.
9. Historial con 4 entradas.
10. Denominación repetida → 422 RN-04.
11. ArchUnit en verde (y, si da tiempo, `./gradlew check` con las 297 pruebas).
