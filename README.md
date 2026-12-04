# ReparaTec2

Sistema backend para la gestión de un taller de soporte y reparación de equipos tecnológicos, construido con arquitectura REST en **Java** y **Spring Boot**, conectado a **PostgreSQL (Neon)** con autenticación basada en **Bearer Token (JWT)** y manejo centralizado de excepciones.

## Descripción

- Digitaliza y organiza el control operativo de un taller de reparación técnica: autenticación de usuarios, recepción y consulta de equipos/donaciones, catálogos y componentes, órdenes de reparación y flujo operativo completo.
- Mantiene una arquitectura por capas (`controllers`, `services`, `models`, `dto`, `structures`), combinando la persistencia en base de datos relacional (**PostgreSQL / Neon**) con estructuras de datos propias (`CustomLinkedList` y `CustomStack`) y DTOs para validación y respuestas.

## Tecnologías Utilizadas

- Java 17+
- Spring Boot
- Gradle (`./gradlew` / `.\gradlew.bat`)
- PostgreSQL (**Neon**)
- Seguridad con **Bearer Token / JWT** y `GlobalExceptionHandler`
- Postman (Collection v2.1)
- Git Flow y SonarCloud

## Requisitos Previos

- JDK 17 o superior instalado
- IDE compatible con Java y Gradle (recomendamos IntelliJ IDEA)
- Base de datos PostgreSQL activa (por ejemplo, en Neon)
- Postman para importar y probar la colección de endpoints

## Instalación

1. Clona este repositorio:

- `git clone https://github.com/mila09-c/ReparaTec2.git`

2. Navega a la carpeta del proyecto:

- `cd ReparaTec2`

3. Configura las variables de entorno copiando `.env.example` a `.env` en la raíz del proyecto y completa tus valores:

- `cp .env.example .env`
- Variables habituales: `DB_URL`, `DB_USER`, `DB_PASSWORD`, `JWT_SECRET`, `CORS_ORIGENES`

4. Ejecuta el servidor backend desde IntelliJ (`ReparaTec2Application`) o en terminal:

- Linux / macOS: `./gradlew bootRun`
- Windows: `.\gradlew.bat bootRun`

## Uso

1. Levanta el servidor en `http://localhost:8080`.
2. Obtén tu token mediante el endpoint de inicio de sesión (`POST /api/auth/login`) usando el correo (`"email"`) y contraseña de un usuario válido.
3. Importa la colección `postman/ReparaTec2.postman_collection.json` en Postman, verifica que `baseUrl` sea `http://localhost:8080` y configura **Authorization -> Bearer Token** en las peticiones protegidas.
4. Ejecuta los endpoints principales por módulo:
- **Autenticación (`/api/auth`):** registro, login (`POST /api/auth/login`) y consulta de usuario autenticado
- **Usuarios:** gestión, consulta y actualización de usuarios
- **Catálogos y Componentes:** categorías, donadores, beneficiarios, técnicos y componentes (`/api/componentes` y consulta en `GET /api/componentes/detalles`)
- **Equipos y Donaciones:** registro y consulta de equipos y donaciones
- **Operación:** solicitudes, diagnósticos, reparaciones, asignaciones, evaluaciones e historial de equipos

## Características

- Arquitectura REST organizada por capas con manejo global de errores (`GlobalExceptionHandler`)
- Autenticación con **Bearer Token** en rutas protegidas
- Persistencia en **PostgreSQL (Neon)** y estructuras de datos propias (`CustomLinkedList` con `.toList()` y `CustomStack`)
- Validaciones de entrada y respuestas HTTP estándar (`200 OK`, `201 Created`, `400 Bad Request`, `404 Not Found`, `409 Conflict`)
- Manejo de variables de entorno mediante `.env` y `.env.example`
- Colección completa de pruebas exportada en Postman Collection v2.1

## Estructura del Proyecto

- `src/main/java/com/example/reparatec2/controllers/`: Controladores REST (`AuthController`, `ComponenteController`, etc.)
- `src/main/java/com/example/reparatec2/services/`: Lógica de negocio y reglas de operación
- `src/main/java/com/example/reparatec2/models/`: Modelos de dominio
- `src/main/java/com/example/reparatec2/dto/`: Objetos de transferencia de datos (`Records` y clases DTO)
- `src/main/java/com/example/reparatec2/structures/`: Implementación de `CustomLinkedList` y `CustomStack`
- `postman/`: Colección exportada de Postman v2.1

## Autores

Jessica Cuahutle Romano
jessica.cuahutle.r@gmail.com

Ilde Rayón Cid
ilray930@gmail.com