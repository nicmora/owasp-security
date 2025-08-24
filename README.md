# OWASP Security API

Aplicación demo Spring Boot para exponer un CRUD de productos con seguridad moderna para APIs REST (JWT, RBAC, validación, cabeceras seguras y CORS).


## 1) Cómo ejecutar

Requisitos: Java 17 y Maven Wrapper (incluido).

- Ejecutar tests

```bash
# Windows
mvnw.cmd -q -DskipTests=false test
# Linux/Mac
./mvnw -q -DskipTests=false test
```

- Levantar la app en local (puerto 8080)

```bash
# Windows
mvnw.cmd spring-boot:run
# Linux/Mac
./mvnw spring-boot:run
```

Datos de ejemplo: se inicializan usuarios y productos en H2 en memoria (perfil por defecto).
- Usuarios:
  - admin / admin123  (ROLE_ADMIN)
  - user / user123    (ROLE_USER)

Swagger UI: http://localhost:8080/swagger-ui/index.html

Actuator health: http://localhost:8080/actuator/health


## 2) Autenticación (JWT)

La API usa autenticación Bearer JWT (stateless). Flujo básico:
1) Login: POST /api/auth/login con JSON {"username","password"}
2) Usar el token devuelto como Authorization: Bearer <token> en las demás requests.

Ejemplos cURL:

```bash
# Login (USER)
curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user","password":"user123"}'

# Guardar token en una variable de shell (Linux/Mac)
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"user","password":"user123"}' | jq -r .token)

# Listar productos (con token)
curl -s http://localhost:8080/api/products -H "Authorization: Bearer $TOKEN"

# Crear producto (ADMIN)
ADM=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' | jq -r .token)

curl -i -X POST http://localhost:8080/api/products \
  -H "Authorization: Bearer $ADM" -H "Content-Type: application/json" \
  -d '{"name":"Silla","description":"Ergonómica","price":350.00}'
```

Notas:
- El token expira según app.jwt.expiration-seconds (por defecto 3600s). Al expirar, vuelva a hacer login.
- No hay endpoint de refresh en este demo.


## 3) Postman: cómo usar la colección

En la carpeta postman/ encontrarás:
- OWASP Security.postman_collection.json
- OWASP Security.postman_environment.json

Pasos:
1) Importar la colección y el environment “OWASP Security - Local”.
2) Seleccionar el environment (arriba a la derecha en Postman).
3) Ejecutar uno de:
   - Auth - Login as USER (JWT)
   - Auth - Login as ADMIN (JWT)
   Estos guardan el token en el environment como authToken.
4) Ejecutar los requests de Products (List/Get/Create/Update/Delete). La cabecera Authorization se envía como Bearer {{authToken}} automáticamente.

Variables del environment:
- baseUrl: http://localhost:8080
- userUser/userPass, adminUser/adminPass
- authToken (se llena desde el login)
- tokenExpiresIn (informativo)


## 4) Endpoints principales

- POST /api/auth/login  (público)
- GET  /api/products    (ROLE_USER o ROLE_ADMIN)
- GET  /api/products/{id} (ROLE_USER o ROLE_ADMIN)
- POST /api/products    (ROLE_ADMIN)
- PUT  /api/products/{id} (ROLE_ADMIN)
- DELETE /api/products/{id} (ROLE_ADMIN)
- GET  /actuator/health (público)
- Swagger UI público (solo lectura de docs)


## 5) Seguridad implementada (qué y por qué)

Resumen técnico:
- Autenticación y autorización:
  - JWT Bearer (stateless) con Spring Security OAuth2 Resource Server.
  - Claims incluyen roles (p.ej. ROLE_ADMIN) para RBAC por endpoint.
  - Sesiones STATELESS; CSRF deshabilitado (válido para APIs sin cookies/sesiones).
- Contraseñas: BCrypt mediante PasswordEncoder.
- Validación: Jakarta Bean Validation (anotaciones en DTOs) y manejador global de errores.
- CORS: orígenes permitidos configurables (app.cors.allowed-origins), preflights habilitados.
- Cabeceras de seguridad: Content-Security-Policy, X-Frame-Options (sameOrigin), Referrer-Policy.
- Configuración sensible por variables/properties: secreto y expiración del JWT parametrizables.
- Documentación: OpenAPI/Swagger con esquema de seguridad Bearer.
- Datos de ejemplo solo en dev/default: inicializa usuarios y productos en H2 (no usar en prod).

Detalles clave y buenas prácticas:
- JWT HS256 con clave simétrica configurable (app.jwt.secret); se firma con header JWS explícito.
- RBAC granular por método HTTP y ruta.
- Manejo de errores consistente: GlobalExceptionHandler evita filtrar detalles internos y retorna códigos adecuados (400, 403, 404, 500).
- Validación de entrada: ProductRequest usa @NotBlank, @Size, @Positive para prevenir datos inválidos.
- CORS: evita "*" cuando hay credenciales; define lista blanca por propiedad.
- H2 Console solo para desarrollo; en producción deshabilitar o proteger adecuadamente.


## 6) Variables de entorno y configuración

Usa application.properties o variables de entorno equivalentes. Recomendado inyectar por entorno (no commitear secretos):

- JWT
  - app.jwt.secret               (requerido; use un valor fuerte, preferentemente Base64)
  - app.jwt.expiration-seconds   (por defecto 3600)
  - app.jwt.issuer               (por defecto owasp-security)
- CORS
  - app.cors.allowed-origins     (lista separada por coma)

Ejemplos (Windows PowerShell):
```powershell
$env:APP_JWT_SECRET="cambie-esta-clave-super-secreta"
$env:APP_JWT_EXPIRATION_SECONDS="3600"
$env:APP_JWT_ISSUER="owasp-security"
# Luego ejecutar
mvnw.cmd spring-boot:run
```

Sugerencias para producción:
- No guardar secretos en el repo; usar variables de entorno, vault o gestor de secretos.
- Rotar el secreto JWT periódicamente y usar claves largas/aleatorias.
- Considerar cifrado de properties (por ejemplo, Jasypt) si se requiere almacenar algo en repositorios privados.
- Forzar HTTPS y habilitar HSTS a nivel de gateway/proxy.


## 7) Relación con OWASP Top 10 (2021)

- A01: Broken Access Control
  - RBAC por endpoint con roles (USER/ADMIN) y reglas explícitas por método/ruta.
  - Endpoints sensibles (POST/PUT/DELETE) restringidos a ADMIN.

- A02: Cryptographic Failures
  - Contraseñas con BCrypt.
  - JWT firmado HS256 con secreto fuerte y expiración.
  - Recomendación de HTTPS en tránsito y rotación de claves.

- A03: Injection
  - Uso de JPA y parámetros, sin concatenación manual en consultas.
  - Validación de entrada (Bean Validation) para acotar vectores.

- A04: Insecure Design
  - API stateless sin sesión/CSRF; autenticación robusta con JWT.
  - Validación, manejo de errores y cabeceras de seguridad desde el diseño.

- A05: Security Misconfiguration
  - Cabeceras de seguridad activas (CSP, X-Frame-Options, Referrer-Policy).
  - CORS con orígenes configurables, no comodines inseguros.
  - Actuator limitado (solo /health expuesto) y H2 solo en dev.

- A06: Vulnerable and Outdated Components
  - Dependencias gestionadas por Spring Boot; actualizar periódicamente.
  - Sugerido usar escáneres SCA en CI.

- A07: Identification and Authentication Failures
  - Autenticación JWT, expiración, y almacenamiento seguro de contraseñas.
  - Recomendado: bloqueo de cuenta y MFA fuera del alcance de este demo.

- A08: Software and Data Integrity Failures
  - Build reproducible con Maven Wrapper.
  - Sugerido: firmar artefactos/containers y políticas de supply chain en CI/CD.

- A09: Security Logging and Monitoring Failures
  - Actuator health para observabilidad básica.
  - Sugerido: agregar auditoría y alertas en producción.

- A10: Server-Side Request Forgery (SSRF)
  - La app no realiza llamadas salientes en este demo; si se agregan, validar/limitar destinos.


## 8) Estructura del proyecto (capas)

```
src/main/java/pe/seek/owaspsecurity/
  config/       -> CORS, JWT beans, OpenAPI
  controller/   -> REST controllers (AuthController, ProductController)
  dto/          -> DTOs de entrada/salida (records)
  exception/    -> NotFoundException y GlobalExceptionHandler
  model/        -> Entidades JPA (User, Product)
  repository/   -> Repositorios Spring Data JPA
  security/     -> SecurityConfig, JwtTokenService, UserDetailsService
  service/      -> Lógica de negocio (interfaces e implementaciones)
```


## 9) Troubleshooting rápido

- 401 Unauthorized: asegúrate de enviar Authorization: Bearer <token> y que el token no esté expirado.
- 403 Forbidden: el usuario no tiene el rol requerido (usa admin para mutaciones).
- 500 en /api/auth/login: revisa que app.jwt.secret esté configurado (en dev hay un valor por defecto en application.properties).
- H2 Console: solo para dev; URL jdbc:h2:mem:securitydb, usuario sa, sin password.


## 10) Próximos pasos sugeridos

- Endpoint de refresh token y revocación.
- Rotación y gestión de claves (KMS/Vault) y firma asimétrica (RSA/ECDSA).
- Más logs de seguridad y auditoría.
- Tests adicionales E2E y de seguridad (CSRF no aplica aquí por ser JWT stateless).

## Autor y contacto

Proyecto creado y mantenido por:
- Nicolas Morales — nmorales@seek.pe — https://seek.pe
