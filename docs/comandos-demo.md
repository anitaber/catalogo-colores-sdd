# Comandos de la presentación (para copiar y pegar)

Todos los comandos se ejecutan en una terminal **bash**, en la carpeta del repositorio. Si la
terminal abre en zsh, escribe primero `bash`: en zsh, los `curl` con `$C` fallan. El recorrido
de la demo está en `docs/guion-demo.md`.

```bash
bash
cd ~/proyectos/catalogo-colores-sdd
```

## 1. Antes de presentar (15 minutos antes)

Base limpia y aplicación arriba:

```bash
docker compose down -v && docker compose up -d --build
```

Esperar a que responda `"status":"UP"` (puede tardar un minuto):

```bash
until curl -sf http://localhost:8080/actuator/health; do sleep 3; done; echo
```

## 2. Demo: inicio (0:00)

```bash
docker compose ps
curl -s http://localhost:8080/actuator/health; echo
```

Después sigue en Postman, carpeta «Recorrido de la demo».

## 3. Demo: arquitectura (3:20)

Unos 15 segundos:

```bash
./gradlew test --tests '*ArchitectureTest'
```

## 4. Verificación completa (equivale a `mvn verify`)

Tarda varios minutos. Córrela antes de presentar o si el profesor la pide:

```bash
./gradlew check
```

Corre las 297 pruebas: unitarias, de contrato, de integración con MySQL y ArchUnit. Además
comprueba que la cobertura de JaCoCo sea de al menos 80 %. El reporte queda en
`build/reports/jacoco/test/html/index.html`.

## 5. Colección Postman desde la terminal (opcional)

Con la aplicación arriba:

```bash
newman run docs/postman/catalogo-colores.postman_collection.json \
  -e docs/postman/catalogo-colores.postman_environment.json
```

## 6. Plan B: la demo con curl (si Postman falla)

Primero, las variables:

```bash
API=http://localhost:8080/api/v1
C="-H X-Usuario:ana -H X-Rol:CREATOR"
E="-H X-Usuario:eva -H X-Rol:EVALUATOR"
A="-H X-Usuario:luis -H X-Rol:APPROVER"
J="-H Content-Type:application/json"
```

Con la base limpia, la solicitud es la número 1. Si no, cambia el `1` por el `id` que
devuelve el paso 2.

```bash
# 1. Datos iniciales
curl -s "$API/colors?group=BASIC&size=12" $C; echo
# 2. Registrar Turquesa → DRAFTED
curl -s -X POST $API/color-requests $C $J -H "Idempotency-Key: $RANDOM" -d '{"name":"Turquesa","group":"BASIC","value":"#40E0D0"}'; echo
# 3. Verificar → VERIFIED
curl -s -X POST $API/color-requests/1/verification $C -H "Idempotency-Key: $RANDOM"; echo
# 4. Aprobar antes de validar → 409 TRANSITION_NOT_ALLOWED (CR-001)
curl -s -X POST $API/color-requests/1/approval $A -H "Idempotency-Key: $RANDOM"; echo
# 3b. Validar (Evaluador) → VALIDATED
curl -s -X POST $API/color-requests/1/validation $E -H "Idempotency-Key: $RANDOM"; echo
# 4. Aprobar → APPROVED y COL-000001
curl -s -X POST $API/color-requests/1/approval $A -H "Idempotency-Key: $RANDOM"; echo
# 5. Catálogo
curl -s "$API/colors?text=turquesa" $C; echo
# 6. Historial → 4 entradas
curl -s $API/color-requests/1/history $C; echo
# Caso límite: «rojo» ya existe → 422 NAME_ALREADY_EXISTS, RN-04
curl -s -X POST $API/color-requests $C $J -H "Idempotency-Key: $RANDOM" -d '{"name":"rojo","group":"BASIC","value":"#FF0001"}'; echo
```

## 7. Trazabilidad en vivo (si el jurado la pide)

```bash
grep -n "FR-007" specs/001-registro-aprobacion-colores/tasks.md
grep -rn "US2_CA01" src/test
git log --oneline --grep "T050"
grep -rn "RN-13" specs/
grep -rln "RN-13" src/test
git log --oneline --grep "T08"
git tag
```

## 8. Al terminar

```bash
docker compose down -v
```
