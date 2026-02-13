# 🔐 Auth Service

Microservicio de autenticación desarrollado con Spring Boot 3, PostgreSQL, Flyway y JWT (Access + Refresh Tokens).  
Contenerizado con Docker y orquestado mediante Docker Compose.

---

## 🚀 Stack Tecnológico

- Java 21
- Spring Boot 3.5
- Spring Security
- PostgreSQL 16
- Flyway
- JWT (HS256)
- MapStruct
- Docker & Docker Compose
- Gradle (Kotlin DSL)

---

## 🏗️ Arquitectura

El proyecto sigue un enfoque inspirado en Clean Architecture / Hexagonal Architecture:

api (controllers)  
application (use cases / ports in)  
domain (model)  
infrastructure (persistence, security, jwt)

- Los controladores dependen de UseCases
- El dominio está desacoplado del framework
- Persistencia y seguridad están en la capa de infraestructura

---

## 🐳 Ejecutar con Docker

Levantar el sistema:

```bash
docker compose up -d --build
```

Detener el sistema:

```bash
docker compose down -v
```

La aplicación quedará disponible en:

```
http://localhost:8080
```

---

## 📌 Endpoints Disponibles

### 1️⃣ Register

POST `/auth/register`

```json
{
  "email": "user@test.com",
  "password": "123456"
}
```

Respuesta 201:

```json
{
  "id": "uuid",
  "email": "user@test.com",
  "roles": ["USER"],
  "createdAt": "2026-01-01T00:00:00Z"
}
```

---

### 2️⃣ Login

POST `/auth/login`

```json
{
  "email": "user@test.com",
  "password": "123456"
}
```

Respuesta 200:

```json
{
  "accessToken": "jwt-token",
  "refreshToken": "refresh-token",
  "tokenType": "Bearer",
  "expiresIn": 900
}
```

---

### 3️⃣ Refresh Token

POST `/auth/refresh`

```json
{
  "refreshToken": "refresh-token"
}
```

Respuesta 200:

```json
{
  "accessToken": "nuevo-jwt-token",
  "tokenType": "Bearer",
  "expiresIn": 900
}
```

---

## 🔐 Tipo de Seguridad Implementada

Se utiliza JWT firmado con algoritmo HS256 (HMAC + Secret compartido).

- Access Token (corto, 15 minutos)
- Refresh Token (largo, 30 días)
- Validación de firma, issuer y expiración
- Passwords almacenados con BCrypt

---

## 🗄️ Base de Datos

PostgreSQL ejecutándose en Docker.

Migraciones manejadas con Flyway.

Tabla principal:
- users

---

## 📂 Estructura Simplificada

```
com.banca.auth
 ├── api
 ├── application
 ├── domain
 └── infrastructure
```

---

## 📌 Próximos Pasos

- Integración con ledger-service como Resource Server
- Implementar JWT con clave pública/privada (RS256)
- Agregar roles ADMIN
- Implementar logout y revocación de refresh tokens

---

## 👨‍💻 Autor

Proyecto desarrollado como práctica profesional de arquitectura backend con Spring Boot y microservicios.
