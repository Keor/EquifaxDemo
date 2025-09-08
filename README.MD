## EquifaxDemo - Guía rápida

### Requisitos
- Java 21 (JDK)
  - Descarga: https://www.oracle.com/java/technologies/javase/jdk21-archive-downloads.html
  - Alternativa: Temurin (winget) `winget install -e --id EclipseAdoptium.Temurin.21.JDK`
- Conexión a PostgreSQL vía JDBC (se usa SUPABASE_JDBC desde `.env`)

### Configuración
1) Crea un archivo `.env` en la raíz del proyecto (UTF-8 sin BOM):
```properties
SUPABASE_JDBC=jdbc:postgresql://<host>:5432/postgres?user=<user>&password=<pass>
JWT_SECRET=<secreto-al-menos-32-bytes-o-base64>
JWT_ISSUER=equifax-demo
JWT_EXP_MINUTES=60
```
2) El proyecto lee `.env` automáticamente (Spring `spring.config.import`). No necesitas exportar variables en la sesión.

### Ejecutar
- Compilar y correr (Windows PowerShell):
```powershell
./mvnw.cmd clean package -DskipTests
./mvnw.cmd spring-boot:run
```
- Cambiar puerto:
```powershell
./mvnw.cmd spring-boot:run -Dspring-boot.run.jvmArguments="-Dserver.port=8081"
```

### Autenticación JWT
1) Obtener token:
```bash
curl -sS -X POST http://localhost:8080/auth/token -H "X-Api-Key: super-secret"
# => { "access_token":"<JWT>", "token_type":"Bearer", "expires_in": 3600 }
```
2) Usar token en endpoints protegidos:
```bash
curl -sS http://localhost:8080/api/credit-checks/<ID> \
  -H "Authorization: Bearer <JWT>"
```
- Errores: falta/incorrecto → 401 {"error":"unauthorized"}; sin permisos → 403 {"error":"forbidden"}

### Migraciones (Flyway)
- Los scripts están en `src/main/resources/db/migration`. Se ejecutan al arrancar si `spring.flyway.enabled=true`.

### Endpoints de demo
- `POST /api/applicants` Crea solicitante (requiere Bearer)
- `POST /api/consents` Crea consentimiento (requiere Bearer)
- `POST /api/credit-checks` Ejecuta evaluación (requiere Bearer)
- `GET  /api/credit-checks/{id}` Consulta resultado
- `POST /auth/token` Emite JWT (usa `X-Api-Key: super-secret`)

#### cURL de ejemplo
Primero toma un JWT y guárdalo en una variable de entorno local (opcional):
```bash
TOKEN=$(curl -sS -X POST http://localhost:8080/auth/token -H "X-Api-Key: super-secret" | jq -r .access_token)
```

Crear Applicant:
```bash
curl -sS -X POST http://localhost:8080/api/applicants \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer ${TOKEN}" \
  -d '{
        "rut": "12.345.678-2",
        "firstName": "Ana",
        "lastName": "Pérez",
        "monthlyIncome": 950000
      }'
```

Crear Consent (vigente hasta fecha dada):
```bash
curl -sS -X POST http://localhost:8080/api/consents \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer ${TOKEN}" \
  -d '{
        "applicantId":"<APPLICANT_ID>",
        "expiresAt":"2025-10-07T00:00:00Z",
        "scope":"CREDIT_SCORE"
      }'
```

Crear Credit Check:
```bash
curl -sS -X POST http://localhost:8080/api/credit-checks \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer ${TOKEN}" \
  -d '{
        "applicantId":"<APPLICANT_ID>"
      }'
```

Consultar Credit Check por ID:
```bash
curl -sS http://localhost:8080/api/credit-checks/<CREDIT_CHECK_ID> \
  -H "Authorization: Bearer ${TOKEN}"
```

### Limpieza y mantenimiento (opcional)
- Limpiar build:
```bash
./mvnw.cmd clean
```
- Forzar actualización de dependencias:
```bash
./mvnw.cmd -U clean package -DskipTests
```
- Purgar caché local de dependencias Maven (selectivo):
```bash
./mvnw.cmd dependency:purge-local-repository -DreResolve=false
```
- Purgar caché local y re-resolver todo (más lento):
```bash
./mvnw.cmd dependency:purge-local-repository -DreResolve=true
```
- Limpiar logs:
```bash
Remove-Item -Force -Recurse .\logs\*
```

### Solución de problemas
- Error: `${SUPABASE_JDBC}` literal en logs → revisa `.env` sin BOM y que `spring.config.import` esté presente en `application.properties`.
- Password de seguridad aleatorio en logs → es normal si no hay usuarios configurados; con JWT ya está deshabilitado.
- 404 en `GET /api/credit-checks/{id}` → usa el ID devuelto por `POST /api/credit-checks` (tabla `credit_check`, no `applicant`).

### Ejecutar tests
```bash
./mvnw.cmd test
```

### Construir JAR ejecutable
```bash
./mvnw.cmd -DskipTests package
java -jar target/EquifaxDemo-0.0.1-SNAPSHOT.jar
```

### Docker
```bash
docker build -t equifax-demo:latest .
docker run --rm -p 8080:8080 --env-file .env equifax-demo:latest
```
