# RestauraSiempre – Backend (Arquitectura de Microservicios)

Backend distribuido en **3 microservicios Spring Boot 3 (Java 17)** independientes, con persistencia JPA/MySQL (patrón *Database per Service*), seguridad **JWT** compartida, comunicación HTTP entre servicios mediante **`RestClient`** y documentación interactiva **Swagger / OpenAPI** en cada microservicio.

## Arquitectura de Microservicios

| Microservicio | Puerto | Base de datos (MySQL `3307`) | Responsabilidad | Swagger UI |
|---|---|---|---|---|
| `ms-usuarios` | `8081` | `restaura_usuarios_db` | Registro, login, `BCrypt`, emisión/renovación JWT y precarga de roles | http://localhost:8081/swagger-ui/index.html |
| `ms-servicios` | `8082` | `restaura_servicios_db` | Catálogo CRUD de servicios técnicos y precarga inicial | http://localhost:8082/swagger-ui/index.html |
| `ms-pedidos` | `8083` | `restaura_pedidos_db` | Creación y consulta de pedidos/órdenes y cálculo real de totales | http://localhost:8083/swagger-ui/index.html |

### Comunicación entre microservicios (`RestClient`) y seguridad JWT
- **`ms-usuarios` (`8081`)** valida credenciales (`BCrypt`) y firma el JWT (`subject=correo`, claims `nombre` y `rol`).
- **`ms-servicios` (`8082`)** y **`ms-pedidos` (`8083`)** validan el JWT localmente con la misma clave secreta (`jwt.secret`) sin acoplarse a la base de datos de usuarios.
- **`ms-pedidos` → `ms-servicios`:** al crear un pedido (`POST /api/v1/pedidos`), `Pedidos` consulta por HTTP (`ServiciosClient` con `RestClient`) a `GET http://localhost:8082/api/v1/servicios/{id}` para verificar existencia y obtener el precio oficial del catálogo.
- **`ms-servicios` → `ms-pedidos`:** al eliminar un servicio (`DELETE /api/v1/servicios/{id}`), `Servicios` propaga el token del `ADMIN` (`PedidosClient` con `RestClient`) a `GET http://localhost:8083/api/v1/pedidos/servicios/{id}/en-uso` para devolver `409 Conflict` si el servicio tiene pedidos asociados.
- Si un microservicio dependiente no responde, el llamador responde **`503 Service Unavailable`** de forma controlada.

## Requisitos
- JDK 17 o superior (para compilar/testear localmente se recomienda JDK 17/21)
- Maven 3.9+
- Docker (para MySQL en puerto `3307`)

## Cómo ejecutarlo

### Opción A — Todo con Docker (recomendado para entrega EFT)
1. Para levantar **MySQL (`3307`) y los 3 microservicios (`8081`, `8082`, `8083`)** en contenedores:
   ```powershell
   docker compose up --build -d
   ```
   *(El script [db/init.sql](db/init.sql) crea automáticamente las 3 bases de datos al iniciar MySQL).*
2. Para levantar **toda la solución Fullstack (BD + 3 microservicios + Frontend en `5173`)**, ejecuta desde la carpeta padre (`fullstack_miau`):
   ```powershell
   docker compose up --build -d
   docker compose ps
   ```
3. Para detener los contenedores:
   ```powershell
   docker compose down
   ```

### Opción B — Desarrollo local (solo BD en Docker + Maven en host)
1. Levantar solo la base de datos MySQL en el puerto **3307**:
   ```powershell
   docker compose up -d db
   ```
2. Iniciar los 3 microservicios en paralelo (PowerShell):
   ```powershell
   .\iniciar-todo.ps1
   ```
   O manualmente en 3 terminales con `mvn spring-boot:run` dentro de `ms-usuarios`, `ms-servicios` y `ms-pedidos`.

Al iniciar por primera vez se crean las 3 bases de datos y se precargan 10 servicios y 3 usuarios de prueba:

| Rol | Correo | Contraseña |
|---|---|---|
| `ADMIN` | `admin@duoc.cl` | `admin1234` |
| `VENDEDOR` | `vendedor@duoc.cl` | `vende1234` |
| `CLIENTE` | `cliente@duoc.cl` | `cliente123` |

## Endpoints por Microservicio (`/api/v1`)

### `ms-usuarios` (`http://localhost:8081`)
| Método | Ruta | Acceso |
|---|---|---|
| `POST` | `/api/v1/auth/registro` | Público (`201`, `400`, `409`) |
| `POST` | `/api/v1/auth/login` | Público (`200`, `400`, `401`) |
| `POST` | `/api/v1/auth/refresh` | Autenticado (`200`, `401`) |

### `ms-servicios` (`http://localhost:8082`)
| Método | Ruta | Acceso |
|---|---|---|
| `GET` | `/api/v1/servicios` | Público (`200`) |
| `GET` | `/api/v1/servicios/{id}` | Público (`200`, `404`) |
| `POST` | `/api/v1/servicios` | `ADMIN` (`201`, `400`, `401`, `403`) |
| `PUT` | `/api/v1/servicios/{id}` | `ADMIN` (`200`, `400`, `401`, `403`, `404`) |
| `DELETE` | `/api/v1/servicios/{id}` | `ADMIN` (`204`, `401`, `403`, `404`, `409`, `503`) |

### `ms-pedidos` (`http://localhost:8083`)
| Método | Ruta | Acceso |
|---|---|---|
| `POST` | `/api/v1/pedidos` | Autenticado (`201`, `400`, `401`, `503`) |
| `GET` | `/api/v1/pedidos/mios` | Autenticado (`200`, `401`) |
| `GET` | `/api/v1/pedidos` | `ADMIN` / `VENDEDOR` (`200`, `401`, `403`) |
| `GET` | `/api/v1/pedidos/{id}` | Dueño / `ADMIN` / `VENDEDOR` (`200`, `401`, `403`, `404`) |
| `GET` | `/api/v1/pedidos/servicios/{servicioId}/en-uso` | `ADMIN` (`200`, `401`, `403`) |

## Pruebas Unitarias (JUnit 5 + Mockito)
Ejecutar `mvn clean test` dentro de cada microservicio:
- `ms-usuarios`: `AuthServiceTest` (registro, duplicado `409`, validaciones `400`, login `200`/`401`).
- `ms-servicios`: `ServicioServiceTest` (creación `201`, validación `400`, no encontrado `404`, eliminación `204` y conflicto `409` por uso en pedidos).
- `ms-pedidos`: `PedidoServiceTest` (cálculo de total desde `ms-servicios`, validación `400`, detalle `200`/`403`/`404` según dueño o rol `VENDEDOR`/`ADMIN`).

## Variables de entorno (opcionales)
`DB_URL`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET` (mínimo 32 caracteres, debe coincidir en los 3 microservicios), `JWT_EXPIRACION_MS`, `CORS_ALLOWED_ORIGINS`, `MS_SERVICIOS_URL`, `MS_PEDIDOS_URL`.
