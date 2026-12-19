# Stok_API

**English** | [Español](#español)

A REST API built with Java and Spring Boot as a **personal project to learn and practice the Java ecosystem**. It is an inventory API (products, categories, users) used to explore Spring features and common REST API concepts. It is not a production system.

## Features

- Product and category management (CRUD).
- Product search and filtering.
- User management and roles (`ADMIN`, `MANAGER`, `SALES`, `USER`).
- JWT authentication with refresh tokens (rotation and reuse detection).
- Role-based authorization.
- Input validation and centralized exception handling (`ProblemDetail`).
- Optimistic locking for concurrent product updates.
- Database versioning with Flyway (includes sample data: 6 categories, 180 products).

## Technologies

- Java 21
- Spring Boot 4.2.0 (Web MVC, Security with OAuth2 Resource Server, Data JPA / Hibernate, Validation, Actuator)
- PostgreSQL 17 (Docker Compose)
- Flyway
- Maven (wrapper included)

## Getting Started

### Requirements

- Java 21
- Docker

### Steps

1. Clone the repository:

   ```bash
   git clone https://github.com/AleVarona09/Stok_API.git
   cd Stok_API
   ```

2. Create your local configuration file from the example (`.env` is git-ignored):

   ```bash
   cp .env.example .env        # Windows: copy .env.example .env
   ```

   Edit `.env` and set at least `JWT_SECRET` (**required**, minimum 32 characters). Also change `ADMIN_EMAIL` and `ADMIN_PASSWORD`.

3. Start the database:

   ```bash
   docker compose up -d
   ```

4. Run the application:

   ```bash
   ./mvnw spring-boot:run      # Windows: .\mvnw.cmd spring-boot:run
   ```

On startup, if there is no active `ADMIN` user, one is created from `ADMIN_EMAIL` and `ADMIN_PASSWORD`.

### Quick try

```bash
# 1. Log in
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@stok.local","password":"your-admin-password"}'

# 2. Use the accessToken from the response
curl http://localhost:8080/api/products \
  -H "Authorization: Bearer <accessToken>"
```

The login response contains `accessToken`, `refreshToken`, `tokenType` and `expiresIn` (seconds).

## Configuration

Configuration is read from environment variables, or from a local `.env` file. See `.env.example`.

| Variable | Required | Default | Description |
|---|---|---|---|
| `JWT_SECRET` | Yes | – | Secret used to sign tokens (HS256), at least 32 characters. |
| `JWT_ACCESS_TTL` | No | `30m` | Access token lifetime. |
| `JWT_REFRESH_TTL` | No | `7d` | Refresh token lifetime. |
| `ADMIN_EMAIL` | No | empty | Email of the initial administrator. |
| `ADMIN_PASSWORD` | No | empty | Password of the initial administrator (minimum 8 characters). |
| `DB_URL` | No | `jdbc:postgresql://localhost:5432/stockDb` | JDBC URL. |
| `DB_USER` | No | `stock` | Database user. |
| `DB_PASSWORD` | No | `stock` | Database password. |

The database defaults match `docker-compose.yml`.

## Roles and permissions

| Operation | Roles |
|---|---|
| Log in, refresh, log out; `/actuator/health` | Public |
| Read products and categories | Any authenticated user |
| Create, update, delete products and categories | `ADMIN`, `MANAGER` |
| Create / list users, change a user's role | `ADMIN` |
| Change own password | Any authenticated user |

`SALES` and `USER` currently have the same permissions (read only).

## Endpoints

All endpoints except those marked public require the header `Authorization: Bearer <accessToken>`.

| Method | Path | Notes |
|---|---|---|
| POST | `/api/auth/login` | Public. Body: `email`, `password`. |
| POST | `/api/auth/refresh` | Public. Body: `refreshToken`. Rotates the refresh token. |
| POST | `/api/auth/logout` | Public. Body: `refreshToken`. |
| GET | `/api/products` | List all products. |
| GET | `/api/products/sku/{sku}` | Find by SKU. |
| GET | `/api/products/by-category?categoryId=` | Filter by category. |
| GET | `/api/products/search` | Optional params: `sku`, `name`, `categoryId`, `minPrice`, `maxPrice`. |
| GET | `/api/products/price-bigger?comparativePrice=` | Products above a price. |
| GET | `/api/products/low-stock` | Products with `stock <= minStock`. |
| POST | `/api/products` | `ADMIN`, `MANAGER`. Body: `sku`, `name`, `description`, `price`, `stock`, `minStock`, `categoryId`. |
| PUT | `/api/products/{sku}` | `ADMIN`, `MANAGER`. Body requires the current `version`. |
| DELETE | `/api/products/{sku}` | `ADMIN`, `MANAGER`. |
| GET | `/api/categories` | List categories. |
| POST | `/api/categories` | `ADMIN`, `MANAGER`. Body: `name`, `description`. |
| PUT | `/api/categories/{id}` | `ADMIN`, `MANAGER`. |
| DELETE | `/api/categories/{id}` | `ADMIN`, `MANAGER`. Fails if the category has products. |
| POST | `/api/user` | `ADMIN`. Body: `email`, `password`, `role`. |
| GET | `/api/user` | `ADMIN`. |
| PUT | `/api/user/{id}/role` | `ADMIN`. Body: `role`. Revokes the user's refresh tokens. |
| PUT | `/api/user/change-password` | Any authenticated user. Revokes all your refresh tokens. |

Errors use the `ProblemDetail` format (RFC 9457). Updating a product with an outdated `version` returns `409 Conflict`.

## Project structure

```
auth/       Login, refresh and logout; refresh token persistence
category/   Category CRUD
common/     Custom exceptions and global exception handler
product/    Product CRUD, search and filters
security/   JWT creation/validation and security properties
user/       Users, roles and password change
```

Database migrations are in `src/main/resources/db/migration`.

## Notes

- Some product queries (`search`, `price-bigger`, `low-stock`) filter in memory with Java Streams. This is intentional, to practice streams.
- Not implemented yet: pagination, stock movement history, login rate limiting, OpenAPI documentation, CI.

## Tests

```bash
./mvnw test
```

Integration tests use Testcontainers, so **Docker must be running**.

## Purpose

This project is part of my learning process with Java and Spring Boot. It is a practical way to explore framework features, work with relational databases and apply backend development concepts.

---

# Español

[English](#stok_api) | **Español**

Una API REST desarrollada con Java y Spring Boot como **proyecto personal para aprender y practicar el ecosistema Java**. Es una API de inventario (productos, categorías, usuarios) que sirve para explorar funcionalidades de Spring y conceptos habituales en APIs REST. No es un sistema para producción.

## Características

- Gestión de productos y categorías (CRUD).
- Búsqueda y filtrado de productos.
- Gestión de usuarios y roles (`ADMIN`, `MANAGER`, `SALES`, `USER`).
- Autenticación JWT con refresh tokens (rotación y detección de reutilización).
- Autorización basada en roles.
- Validación de datos y gestión centralizada de excepciones (`ProblemDetail`).
- Control de concurrencia con Optimistic Locking al actualizar productos.
- Versionado de la base de datos con Flyway (incluye datos de ejemplo: 6 categorías, 180 productos).

## Tecnologías

- Java 21
- Spring Boot 4.2.0 (Web MVC, Security con OAuth2 Resource Server, Data JPA / Hibernate, Validation, Actuator)
- PostgreSQL 17 (Docker Compose)
- Flyway
- Maven (wrapper incluido)

## Primeros pasos

### Requisitos

- Java 21
- Docker

### Pasos

1. Clonar el repositorio:

   ```bash
   git clone https://github.com/AleVarona09/Stok_API.git
   cd Stok_API
   ```

2. Crear tu archivo de configuración local a partir del ejemplo (`.env` está en `.gitignore`):

   ```bash
   cp .env.example .env        # Windows: copy .env.example .env
   ```

   Edita `.env` y define al menos `JWT_SECRET` (**obligatoria**, mínimo 32 caracteres). Cambia también `ADMIN_EMAIL` y `ADMIN_PASSWORD`.

3. Iniciar la base de datos:

   ```bash
   docker compose up -d
   ```

4. Ejecutar la aplicación:

   ```bash
   ./mvnw spring-boot:run      # Windows: .\mvnw.cmd spring-boot:run
   ```

Al arrancar, si no existe ningún usuario `ADMIN` activo, se crea uno con `ADMIN_EMAIL` y `ADMIN_PASSWORD`.

### Prueba rápida

```bash
# 1. Iniciar sesión
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@stok.local","password":"tu-clave-de-admin"}'

# 2. Usar el accessToken de la respuesta
curl http://localhost:8080/api/products \
  -H "Authorization: Bearer <accessToken>"
```

La respuesta del login contiene `accessToken`, `refreshToken`, `tokenType` y `expiresIn` (segundos).

## Configuración

La configuración se lee de variables de entorno o de un archivo `.env` local. Consulta `.env.example`.

| Variable | Obligatoria | Por defecto | Descripción |
|---|---|---|---|
| `JWT_SECRET` | Sí | – | Secreto para firmar los tokens (HS256), mínimo 32 caracteres. |
| `JWT_ACCESS_TTL` | No | `30m` | Duración del access token. |
| `JWT_REFRESH_TTL` | No | `7d` | Duración del refresh token. |
| `ADMIN_EMAIL` | No | vacío | Email del administrador inicial. |
| `ADMIN_PASSWORD` | No | vacío | Contraseña del administrador inicial (mínimo 8 caracteres). |
| `DB_URL` | No | `jdbc:postgresql://localhost:5432/stockDb` | URL JDBC. |
| `DB_USER` | No | `stock` | Usuario de la base de datos. |
| `DB_PASSWORD` | No | `stock` | Contraseña de la base de datos. |

Los valores por defecto de la base de datos coinciden con `docker-compose.yml`.

## Roles y permisos

| Operación | Roles |
|---|---|
| Login, refresh, logout; `/actuator/health` | Público |
| Consultar productos y categorías | Cualquier usuario autenticado |
| Crear, actualizar y borrar productos y categorías | `ADMIN`, `MANAGER` |
| Crear / listar usuarios, cambiar el rol de un usuario | `ADMIN` |
| Cambiar la propia contraseña | Cualquier usuario autenticado |

`SALES` y `USER` tienen hoy los mismos permisos (solo lectura).

## Endpoints

Todos los endpoints, salvo los marcados como públicos, requieren la cabecera `Authorization: Bearer <accessToken>`.

| Método | Ruta | Notas |
|---|---|---|
| POST | `/api/auth/login` | Público. Body: `email`, `password`. |
| POST | `/api/auth/refresh` | Público. Body: `refreshToken`. Rota el refresh token. |
| POST | `/api/auth/logout` | Público. Body: `refreshToken`. |
| GET | `/api/products` | Lista todos los productos. |
| GET | `/api/products/sku/{sku}` | Buscar por SKU. |
| GET | `/api/products/by-category?categoryId=` | Filtrar por categoría. |
| GET | `/api/products/search` | Parámetros opcionales: `sku`, `name`, `categoryId`, `minPrice`, `maxPrice`. |
| GET | `/api/products/price-bigger?comparativePrice=` | Productos con precio mayor al indicado. |
| GET | `/api/products/low-stock` | Productos con `stock <= minStock`. |
| POST | `/api/products` | `ADMIN`, `MANAGER`. Body: `sku`, `name`, `description`, `price`, `stock`, `minStock`, `categoryId`. |
| PUT | `/api/products/{sku}` | `ADMIN`, `MANAGER`. El body requiere la `version` actual. |
| DELETE | `/api/products/{sku}` | `ADMIN`, `MANAGER`. |
| GET | `/api/categories` | Lista las categorías. |
| POST | `/api/categories` | `ADMIN`, `MANAGER`. Body: `name`, `description`. |
| PUT | `/api/categories/{id}` | `ADMIN`, `MANAGER`. |
| DELETE | `/api/categories/{id}` | `ADMIN`, `MANAGER`. Falla si la categoría tiene productos. |
| POST | `/api/user` | `ADMIN`. Body: `email`, `password`, `role`. |
| GET | `/api/user` | `ADMIN`. |
| PUT | `/api/user/{id}/role` | `ADMIN`. Body: `role`. Revoca los refresh tokens del usuario. |
| PUT | `/api/user/change-password` | Cualquier usuario autenticado. Revoca todos tus refresh tokens. |

Los errores usan el formato `ProblemDetail` (RFC 9457). Actualizar un producto con una `version` desactualizada devuelve `409 Conflict`.

## Estructura del proyecto

```
auth/       Login, refresh y logout; persistencia de refresh tokens
category/   CRUD de categorías
common/     Excepciones propias y manejador global de excepciones
product/    CRUD de productos, búsqueda y filtros
security/   Creación/validación de JWT y propiedades de seguridad
user/       Usuarios, roles y cambio de contraseña
```

Las migraciones de la base de datos están en `src/main/resources/db/migration`.

## Notas

- Algunas consultas de productos (`search`, `price-bigger`, `low-stock`) filtran en memoria con Java Streams. Es intencional, para practicar streams.
- Aún no implementado: paginación, historial de movimientos de stock, límite de intentos en el login, documentación OpenAPI, CI.

## Tests

```bash
./mvnw test
```

Los tests de integración usan Testcontainers, por lo que **Docker debe estar en ejecución**.

## Propósito

Este proyecto forma parte de mi proceso de aprendizaje de Java y Spring Boot. Es una forma práctica de explorar funcionalidades del framework, trabajar con bases de datos relacionales y aplicar conceptos de desarrollo backend.
