# Informe de entrega — API REST Gestión de Eventos

## Repositorio
https://github.com/indadominguez/Gestion_de_eventos.git

## Decisiones de diseño

- **Framework**: Spring Boot 4.0.5 con Java 25.
- **Arquitectura por capas**: Controlador (`web`) → Servicio (`servicio`) → Repositorio JPA (`repo`) → Entidad (`dominio`).
- **DTOs**: Se usan DTOs específicos para entrada y salida (`EventoRequestDTO`, `EventoResponseDTO`, `UsuarioDTO`, etc.) para no exponer entidades JPA directamente al cliente.
- **Mapper**: `EventoMapper` convierte entre entidad y DTO.
- **Base de datos**: H2 en memoria en perfil `dev` (con datos ficticios mediante `DataInitializer`). PostgreSQL configurado en `application-prod.properties` (comentado, listo para activar).
- **Migraciones**: Flyway con `V1__Esquema_inicial.sql` que crea tablas `organizador`, `evento`, `participante` y sus secuencias. Perfiles `dev` y `test` usan `spring.jpa.hibernate.ddl-auto=validate` para que Hibernate valide el esquema creado por Flyway en lugar de crearlo/borrarlo.
- **Manejo de errores**: `ApiExceptionHandler` (`@RestControllerAdvice`) captura `EventoNoEncontradoException`, `EventoDuplicadoException`, `OrganizadorNotFoundException` y devuelve respuestas JSON con `ApiError` (timestamp, status, error, message, path).
- **Patrón de desarrollo**: contrato → tests que fijan el comportamiento → implementación mínima que los hace pasar (TDD incremental).
- **Seguridad**: Spring Security con JWT (filtro personalizado), autenticación (`/auth/login`, `/auth/register`, `/auth/me`, `/auth/logout`), autorización por roles (`PARTICIPANTE`, `ORGANIZADOR`) y CORS para el frontend Angular.

## Endpoints implementados

### Eventos (públicos para consultas, protegidos para escritura)

| Método | Ruta | Descripción | Rol requerido |
|--------|------|-------------|---------------|
| GET | `/api/v1/eventos` | Listar eventos paginados (`page`, `size`, `sort`) | Autenticado |
| GET | `/api/v1/eventos/id/{id}` | Obtener un evento por su ID | Autenticado |
| GET | `/api/v1/eventos/nombre/{nombre}` | Obtener un evento por su nombre exacto | Autenticado |
| POST | `/api/v1/eventos` | Crear un nuevo evento | `ORGANIZADOR` |
| PUT | `/api/v1/eventos/{id}` | Editar un evento existente | `ORGANIZADOR` |
| DELETE | `/api/v1/eventos/{id}` | Cancelar/eliminar un evento | `ORGANIZADOR` |

### Autenticación y autorización (públicos salvo `/auth/me` y `/auth/logout`)

| Método | Ruta | Descripción | Rol requerido |
|--------|------|-------------|---------------|
| POST | `/auth/register` | Alta de nuevo usuario (rol por defecto `PARTICIPANTE`) | Ninguno |
| POST | `/auth/login` | Autenticación y devolución de JWT firmado | Ninguno |
| GET | `/auth/me` | Datos del usuario autenticado (sin contraseña) | Cualquier rol autenticado |
| POST | `/auth/logout` | Invalidar el token (jti añadido a la lista negra en memoria) | Cualquier rol autenticado |

## Seguridad aplicada

- **JWT**: tokens firmados con HS256 que contienen `sub` (username), `roles`, `exp` y `jti`.
- **Filtro JWT**: valida firma, expiración y `jti` en cada petición protegida y construye el `Authentication` a partir de `UserDetailsService`.
- **Contraseñas**: hasheadas con BCrypt (`BCryptPasswordEncoder`).
- **Roles**: `PARTICIPANTE` y `ORGANIZADOR`. Solo `ORGANIZADOR` puede crear, editar o eliminar eventos.
- **CORS**: configurado para permitir peticiones desde el cliente Angular (orígenes, métodos y headers incluyendo `Authorization` y `Content-Type`).
- **Blacklist en memoria**: los `jti` de tokens cerrados con `/auth/logout` se invalidan hasta que expiren.
- **Seguridad condicional**: activada con `security.enabled=true` en `application.properties` o como argumento de arranque.

### Cómo usar los endpoints de autenticación

**Registro de usuario (público):**
```powershell
curl.exe -X POST "http://127.0.0.1:8080/auth/register" `
  -H "Content-Type: application/json" `
  -d "{\"username\":\"ana\",\"email\":\"ana@email.com\",\"password\":\"password123\"}"
```

**Login (público):**
```powershell
curl.exe -X POST "http://127.0.0.1:8080/auth/login" `
  -H "Content-Type: application/json" `
  -d "{\"username\":\"ana\",\"password\":\"password123\"}"
```

Respuesta (ejemplo):
```json
{"token":"eyJhbG...","username":"ana","rol":"PARTICIPANTE"}
```

**Obtener datos del usuario autenticado (requiere token):**
```powershell
curl.exe -X GET "http://127.0.0.1:8080/auth/me" `
  -H "Authorization: Bearer <token>"
```

**Cerrar sesión (invalidar token):**
```powershell
curl.exe -X POST "http://127.0.0.1:8080/auth/logout" `
  -H "Authorization: Bearer <token>"
```

**Llamar a un endpoint protegido con el token:**
```powershell
curl.exe -X GET "http://127.0.0.1:8080/api/v1/eventos/id/1" `
  -H "Authorization: Bearer <token>"
```

**Rutas públicas:** `/auth/register`, `/auth/login`.
**Rutas protegidas:** todo lo demás. Consultas de eventos (`GET`) requieren cualquier rol autenticado; creación/edición/borrado (`POST`, `PUT`, `DELETE`) solo `ORGANIZADOR`.

## Evidencia de pruebas ejecutadas

### Pruebas unitarias y de integración

```
.\gradlew test
BUILD SUCCESSFUL
```

23 tests pasando, entre ellos:
- `GestionEventosApplicationTests > contextLoads` — el contexto de Spring carga correctamente con seguridad.
- `EventoControladorTest` — comprueba que `GET /api/v1/eventos` devuelve `200 OK` y el JSON esperado.
- `EventoServicioTest` — comprueba listado, obtención por id, creación (duplicado y éxito), actualización y eliminación.
- `EventoRepoTest` — comprueba `findByNombreContainingIgnoreCase`.
- `OrganizadorControladorTest`, `OrganizadorServiceTest`, `OrganizadorRepoTest`.
- `ParticipanteControladorTest`, `ParticipanteServiceTest`, `ParticipanteRepoTest`.
- `FlywayLabTest` — comprueba que Flyway aplica migración V1, aplica V2 sin perder datos, no reaplica migraciones ya ejecutadas y rechaza cambios por *checksum*.

### Evidencia de endpoint (manual)

Mientras el servidor está en marcha (`.\gradlew.bat bootRun --args='--spring.profiles.active=dev --server.address=127.0.0.1'`):

```powershell
curl.exe "http://127.0.0.1:8080/api/v1/eventos?page=0&size=2&sort=id,asc"
```

Respuesta esperada (ejemplo):
```json
{
  "content": [
    {"id":1,"nombre":"An Instant In The Wind #1","fechaInicio":"2027-01-25T13:00:02.093549","fechaFin":"2027-01-25T21:00:02.093549","organizadorId":2},
    {"id":2,"nombre":"After Many a Summer Dies the Swan #2","fechaInicio":"2027-02-05T12:00:02.096554","fechaFin":"2027-02-05T16:00:02.096554","organizadorId":8}
  ],
  "totalElements": 16,
  "totalPages": 8,
  "number": 0,
  "size": 2
}
```

## Cómo arrancar la aplicación

Requisitos: JDK 25.

```powershell
.\gradlew.bat bootRun --args='--spring.profiles.active=dev --server.address=127.0.0.1'
```

Para activar la seguridad JWT, añade `security.enabled=true` en `application.properties` o pásalo como argumento:

```powershell
.\gradlew.bat bootRun --args='--spring.profiles.active=dev --server.address=127.0.0.1 --security.enabled=true'
```

La API queda disponible en `http://127.0.0.1:8080`.
Consola H2: `http://127.0.0.1:8080/h2-console` (JDBC: `jdbc:h2:mem:gestioneventos_dev`, usuario `sa`, contraseña `sa`).

## Archivos del repositorio relevantes

- `src/main/java/daw2a/gestioneventos/` — código fuente principal (controladores, servicios, repositorios, entidades, DTOs, mappers, excepciones, seguridad).
- `src/main/resources/db/migration/V1__Esquema_inicial.sql` — migración inicial de Flyway.
- `src/main/resources/application-dev.properties` — perfil de desarrollo.
- `src/main/resources/application-prod.properties` — perfil de producción.
- `src/test/java/daw2a/gestioneventos/` — pruebas unitarias y de integración.
- `build.gradle` — dependencias y configuración de Gradle.
