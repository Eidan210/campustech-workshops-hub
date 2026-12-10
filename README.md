<p align="center">
  <img src="docs/img/banner.svg" alt="CampusTech Hub: talleres y mentorías técnicas para tu campus" width="100%">
</p>

# CampusTech Hub

Plataforma web para **administrar, publicar e inscribirse a talleres prácticos y mentorías técnicas** dentro de un entorno académico. Proyecto #1 del curso de Spring Boot (Campuslands).

Un administrador publica talleres y crea las cuentas de la plataforma; los participantes consultan el catálogo, se inscriben mientras haya cupos y cancelan su asistencia antes de que el taller empiece.

## Contenido

1. [Funcionalidades](#funcionalidades)
2. [Arquitectura](#arquitectura)
3. [Puesta en marcha](#puesta-en-marcha)
4. [Usuario ADMIN inicial](#usuario-admin-inicial)
5. [Cómo funciona](#cómo-funciona) (autenticación, inscripción, estados, roles)
6. [Modelo de datos](#modelo-de-datos)
7. [API y Swagger](#api-y-swagger)
8. [Manejo de errores](#manejo-de-errores)
9. [Frontend](#frontend)
10. [Estructura del repositorio](#estructura-del-repositorio)
11. [Pruebas](#pruebas)
12. [Problemas frecuentes](#problemas-frecuentes)
13. [Equipo, ramas y flujo de Git](#equipo-ramas-y-flujo-de-git)
14. [Uso de inteligencia artificial](#uso-de-inteligencia-artificial)

## Funcionalidades

| Rol | Qué puede hacer |
|---|---|
| **ADMIN** | Crear y editar talleres, cambiar su estado, ver quiénes están inscritos en cada uno y registrar nuevos usuarios (participantes o administradores). |
| **USER** | Ver el catálogo con cupos disponibles en tiempo real, filtrar por estado o categoría, inscribirse, cancelar su inscripción y revisar el historial en «Mis inscripciones». |
| **Visitante** | Solo puede iniciar sesión. **No existe registro público**: las cuentas las crea un ADMIN desde la propia aplicación. |

## Arquitectura

Aplicación full-stack desacoplada: una API REST y un cliente web estático que se comunican por HTTP. El cliente guarda el token JWT en el navegador y lo envía en cada petición.

<p align="center">
  <img src="docs/img/architecture.svg" alt="Diagrama de arquitectura: cliente web, API REST con sus capas y base de datos PostgreSQL" width="100%">
</p>

| Capa | Tecnología |
|---|---|
| Backend | Java 21, Spring Boot 4, Spring Web, Spring Data JPA, Spring Security + JWT (jjwt), Bean Validation, SpringDoc OpenAPI, Gradle |
| Base de datos | PostgreSQL (MySQL como alternativa, ver `application-example.properties`) |
| Frontend | HTML5, CSS3 y JavaScript puro con `fetch`, sin frameworks |

**Paquetes del backend** (`com.campustech.hub`):

| Paquete | Responsabilidad |
|---|---|
| `config` | Beans de configuración: OpenAPI, reloj, seguridad y creación del ADMIN inicial |
| `controller` | Endpoints REST. Reciben y devuelven solo DTOs |
| `dto` | Objetos de entrada y salida (`record`) y `ErrorResponse` |
| `exception` | Excepciones de negocio y `GlobalExceptionHandler` |
| `model` | Entidades JPA y enums (`User`, `Workshop`, `Enrollment`…) |
| `repository` | Repositorios Spring Data JPA |
| `security` | Servicio y filtro JWT, usuarios de seguridad, handlers de 401 y 403 |
| `service` | Reglas de negocio y transacciones |

La inyección de dependencias se hace siempre por constructor.

## Puesta en marcha

### Requisitos

- JDK 21
- PostgreSQL 14 o superior
- Un servidor estático para el frontend (por ejemplo, la extensión Live Server de VS Code)

### 1. Base de datos

Crea la base de datos y un usuario con acceso:

```sql
CREATE DATABASE campustech_hub;
CREATE USER campustech_app WITH PASSWORD 'tu_contraseña';
GRANT ALL PRIVILEGES ON DATABASE campustech_hub TO campustech_app;
```

Las tablas (`users`, `workshops`, `enrollments`) las genera JPA al arrancar (`ddl-auto=update`). Como referencia, el esquema está en `database/schema.sql`.

### 2. Variables de entorno

Las credenciales nunca van en el repositorio. Define estas variables antes de ejecutar el backend. El archivo `backend/src/main/resources/application-example.properties` sirve de plantilla.

| Variable | Obligatoria | Valor por defecto | Descripción |
|---|---|---|---|
| `DB_URL` | No | `jdbc:postgresql://localhost:5432/campustech_hub` | URL de conexión |
| `DB_USER` | No | `admin` | Usuario de la base de datos |
| `DB_PASSWORD` | **Sí** | — | Contraseña de la base de datos |
| `JWT_SECRET` | **Sí** | — | Clave secreta JWT codificada en Base64, generada a partir de al menos 32 bytes aleatorios. |
| `JWT_EXPIRATION_MS` | **Sí** | — | Duración del token en milisegundos (por ejemplo `3600000` = 1 hora) |
| `ADMIN_PASSWORD` | **Sí** | — | Contraseña del ADMIN inicial (mínimo 12 caracteres) |
| `ADMIN_EMAIL` | No | `admin@campustech.com` | Correo del ADMIN inicial |
| `ADMIN_NAME` | No | `Administrator` | Nombre del ADMIN inicial |
| `SERVER_PORT` | No | `8080` | Puerto del backend |

Ejemplo en PowerShell (Windows):

```powershell
$env:DB_USER = "campustech_app"
$env:DB_PASSWORD = "tu_contraseña"
$env:JWT_SECRET = "una-clave-secreta-de-al-menos-32-caracteres"
$env:JWT_EXPIRATION_MS = "3600000"
$env:ADMIN_PASSWORD = "admin-password-123"
```

Ejemplo en Bash (Linux o macOS):

```bash
export DB_USER=campustech_app
export DB_PASSWORD=tu_contraseña
export JWT_SECRET=una-clave-secreta-de-al-menos-32-caracteres
export JWT_EXPIRATION_MS=3600000
export ADMIN_PASSWORD=admin-password-123
```

### 3. Ejecutar el backend

```bash
cd backend
./gradlew bootRun
```

La API queda en `http://localhost:8080`.

### 4. Abrir el frontend

Abre la carpeta `frontend/` con Live Server (clic derecho en `index.html` → *Open with Live Server*) y entra a **http://127.0.0.1:5500**. El backend permite CORS desde los puertos 5500 y 3000.

| Servicio | URL |
|---|---|
| Frontend | http://127.0.0.1:5500 |
| API | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui.html |

## Usuario ADMIN inicial

Al arrancar, si no existe, el backend crea un administrador con los valores de las variables de entorno:

| Campo | Valor |
|---|---|
| Correo | `admin@campustech.com` (o el valor de `ADMIN_EMAIL`) |
| Contraseña | la que definas en `ADMIN_PASSWORD` |

> **Solo para uso local:** con los ejemplos de arriba, las credenciales de prueba son `admin@campustech.com` / `admin-password-123`. Cámbialas en cualquier entorno que no sea tu equipo.

Entra con esta cuenta y ve a **Gestión de usuarios** para crear los participantes y administradores que necesites.

## 3 COMMITS para el examen 

<p align="center">
  <img src="docs/img/Commits.png" alt="Flujo de autenticación: login, token JWT, filtro de seguridad y comprobación de rol" width="100%">
</p>

<p align="center">
  <img src="docs/img/Commits-examen.png" alt="Flujo de autenticación: login, token JWT, filtro de seguridad y comprobación de rol" width="100%">
</p>

## Cómo funciona

### Autenticación con JWT

La sesión es **sin estado**: el servidor no guarda sesiones, solo valida el token en cada petición. Las respuestas 401 y 403 salen en el mismo formato JSON que el resto de errores.

<p align="center">
  <img src="docs/img/auth-flow.svg" alt="Flujo de autenticación: login, token JWT, filtro de seguridad y comprobación de rol" width="100%">
</p>

### Permisos por rol

<p align="center">
  <img src="docs/img/roles.svg" alt="Matriz de permisos entre visitante, USER y ADMIN" width="100%">
</p>

### Inscripción a un taller

La inscripción valida varias reglas y descuenta el cupo en una sola transacción. El taller se bloquea durante la operación, así dos personas no pueden ocupar el último cupo a la vez.

<p align="center">
  <img src="docs/img/enrollment-flow.svg" alt="Reglas que se validan al inscribirse a un taller y códigos de error posibles" width="100%">
</p>

Cancelar una inscripción solo es posible mientras el taller siga **PROGRAMADO**. Al cancelar se libera el cupo y la inscripción queda como `CANCELLED`; si la persona vuelve a inscribirse, se reactiva.

### Estados de un taller

<p align="center">
  <img src="docs/img/workshop-states.svg" alt="Estados de un taller y transiciones permitidas" width="100%">
</p>

| Estado en la API | Se muestra como | Transiciones permitidas |
|---|---|---|
| `SCHEDULED` | Programado | `IN_PROGRESS`, `CANCELLED` |
| `IN_PROGRESS` | En curso | `FINISHED` |
| `FINISHED` | Finalizado | ninguna |
| `CANCELLED` | Cancelado | ninguna |

## Modelo de datos

<p align="center">
  <img src="docs/img/er-diagram.svg" alt="Diagrama entidad-relación de users, workshops y enrollments" width="100%">
</p>

- Un usuario tiene muchas inscripciones y un taller tiene muchas inscripciones.
- La restricción única `(user_id, workshop_id)` impide inscripciones duplicadas.
- Los cupos disponibles no se guardan: se calculan como `max_capacity − occupied_seats`.
- La columna `version` de `workshops` es un bloqueo optimista de JPA (`@Version`).
- El mismo diagrama en PNG está en [database/diagrama-er.png](database/diagrama-er.png), junto al script [database/schema.sql](database/schema.sql).

## API y Swagger

Con el backend corriendo, la documentación interactiva está en **http://localhost:8080/swagger-ui.html**.

1. Haz `POST /api/auth/login` desde Swagger y copia el `token` de la respuesta.
2. Pulsa **Authorize** y pega el token.
3. Prueba cualquier endpoint protegido sin herramientas externas.

### Endpoints principales

| Método | Ruta | Rol | Respuesta | Descripción |
|---|---|---|---|---|
| POST | `/api/auth/login` | Público | 200 | Inicia sesión y devuelve el token JWT |
| POST | `/api/users` | ADMIN | 201 | Registra un usuario |
| GET | `/api/users` | ADMIN | 200 | Lista los usuarios |
| PUT | `/api/users/{id}` | ADMIN | 200 | Edita nombre, correo y rol (la contraseña solo si se envía) |
| DELETE | `/api/users/{id}` | ADMIN | 204 | Elimina un usuario sin inscripciones; un ADMIN no puede borrarse a sí mismo (409) |
| POST | `/api/workshops` | ADMIN | 201 | Crea un taller |
| GET | `/api/workshops?status=&category=` | ADMIN, USER | 200 | Lista talleres con filtros opcionales |
| GET | `/api/workshops/{id}` | ADMIN, USER | 200 | Detalle de un taller |
| PUT | `/api/workshops/{id}` | ADMIN | 200 | Actualiza un taller |
| PATCH | `/api/workshops/{id}/status` | ADMIN | 200 | Cambia el estado de un taller |
| POST | `/api/workshops/{id}/enroll` | USER | 201 | Inscribirse a un taller |
| DELETE | `/api/workshops/{id}/enroll` | USER | 204 | Cancelar la inscripción |
| GET | `/api/enrollments/my` | USER | 200 | Mis inscripciones |
| GET | `/api/workshops/{id}/enrollments` | ADMIN | 200 | Asistentes de un taller |

También hay una [colección de Postman](postman/CampusTech-Hub.postman_collection.json) con pruebas automatizadas de autenticación, gestión de usuarios y permisos por roles.
## Manejo de errores

Todos los errores, incluidos los 401 y 403 del filtro de seguridad, usan el mismo formato:

```json
{
  "timestamp": "2026-12-03T10:15:30.123",
  "status": 400,
  "error": "Bad Request",
  "message": "Los datos enviados no son válidos",
  "path": "/api/users",
  "errors": { "email": "must be a well-formed email address" }
}
```

El campo `errors` solo aparece en los 400 por validación e indica qué campo falló.

| Código | Cuándo ocurre |
|---|---|
| 400 | Datos inválidos, JSON mal formado o parámetro con valor incorrecto |
| 401 | Sin token, token inválido o vencido, o credenciales incorrectas |
| 403 | El rol del usuario no tiene permiso para esa acción |
| 404 | El recurso no existe |
| 409 | Regla de negocio violada: cupo lleno, inscripción duplicada, correo repetido, estado no permitido |
| 500 | Error interno. El detalle va al log del servidor, nunca al cliente |

## Frontend

Una sola página (`frontend/index.html`) con HTML5, CSS3 y JavaScript puro. Muestra u oculta cada sección según el rol del usuario:

- **USER:** Catálogo y Mis inscripciones.
- **ADMIN:** Catálogo, Gestión de talleres (con el modal de inscritos) y Gestión de usuarios.

| Archivo | Responsabilidad |
|---|---|
| `js/api.js` | `apiFetch`: agrega `Content-Type` y `Authorization: Bearer`, y cierra la sesión ante un 401 |
| `js/ui.js` | Alertas con el mensaje del servidor, barra superior con nombre y rol, navegación por rol y cierre de sesión |
| `js/auth.js` | Pantalla de inicio de sesión |
| `js/workshops.js`, `js/enrollments.js` | Catálogo con filtros, inscripción, y Mis inscripciones |
| `js/admin-workshops.js`, `js/admin-users.js` | Paneles de administración |

Cada sección del HTML tiene ids en inglés (`#catalog-section`, `#workshop-list`, `#user-form`…) que usan los scripts; los textos visibles están en español.

## Estructura del repositorio

```
campustech-workshops-hub/
├── backend/               API REST (Spring Boot, Gradle)
│   └── src/main/java/com/campustech/hub/
│       ├── config/  controller/  dto/  exception/
│       └── model/   repository/  security/  service/
├── frontend/              Cliente web estático
│   ├── index.html  styles.css
│   ├── css/  assets/  js/
├── database/              schema.sql y diagrama entidad-relación
├── docs/                  Imágenes y diagramas del README
├── postman/               Colección de pruebas automatizadas
├── AI_USAGE.md            Registro del uso de inteligencia artificial
└── README.md
```

## Pruebas

El proyecto cuenta con pruebas automatizadas de backend
mediante JUnit y MockMvc, además de una colección de Postman
para verificar la autenticación, la gestión de usuarios y
las reglas de seguridad de la API REST.

### Pruebas automatizadas del backend

#### Configuración de la base de datos de pruebas

Crear una base de datos independiente en PostgreSQL:

```sql
CREATE DATABASE campustech_hub_test;
```

Las pruebas de seguridad utilizan el perfil `test`,
configurado en:

`backend/src/test/resources/application-test.properties`

Este perfil utiliza el puerto 5432 y la base de datos
`campustech_hub_test`.

> **Importante:** El perfil de pruebas utiliza
> `spring.jpa.hibernate.ddl-auto=create-drop`.
> Nunca debe apuntar a la base de datos principal,
> ya que las tablas de pruebas se crean y eliminan
> automáticamente.

#### Variables de entorno para las pruebas

| Variable | Descripción |
|---|---|
| `DB_USER` | Usuario de PostgreSQL. Por defecto, admin. |
| `DB_PASSWORD` | Contraseña del usuario de PostgreSQL. |
| `TEST_JWT_SECRET` | Clave JWT de pruebas en Base64, con al menos 32 bytes antes de codificar. |
| `TEST_ADMIN_PASSWORD` | Contraseña del administrador de pruebas. |

Las variables deben configurarse localmente y no deben
subirse al repositorio.

#### Ejecutar las pruebas

Desde Windows:

```powershell
cd backend
.\gradlew.bat test
```

Desde Linux o macOS:

```bash
cd backend
./gradlew test
```

Para ejecutar únicamente las pruebas de seguridad en Windows:

```powershell
.\gradlew.bat test --tests "com.campustech.hub.security.SecurityRulesTest"
```

También pueden ejecutarse directamente desde IntelliJ IDEA,
configurando las variables de entorno en la configuración
de ejecución de `SecurityRulesTest`.

#### Pruebas de seguridad

| Prueba | Resultado esperado |
|---|---|
| Acceso sin autenticación | 401 Unauthorized |
| USER intentando crear un taller | 403 Forbidden |
| ADMIN intentando inscribirse en un taller | 403 Forbidden |

Las demás pruebas del backend cubren las reglas de cupos
y estados, el servicio de usuarios y el formato de los errores.

### Pruebas de integración con Postman

La colección está disponible en:

[CampusTech-Hub.postman_collection.json](postman/CampusTech-Hub.postman_collection.json)

#### Configuración

1. Importar la colección JSON en Postman.
2. Ejecutar `CampusTechHubApplication`.
3. Verificar que el backend esté disponible en
   `http://localhost:8080`.
4. Verificar que existan las cuentas de prueba ADMIN y USER.
5. Configurar las variables locales de la colección.

| Variable | Valor o descripción |
|---|---|
| `baseUrl` | http://localhost:8080 |
| `adminPassword` | Contraseña del administrador local. |
| `userPassword` | Contraseña del usuario local. |
| `adminToken` | Generado automáticamente durante el login. |
| `userToken` | Generado automáticamente durante el login. |

Las peticiones utilizan por defecto los correos
`admin@campustech.com` y `user@gmail.com`.
Si las cuentas locales utilizan otros correos,
se deben actualizar los respectivos Body de login.

Los tokens JWT y las contraseñas no se incluyen en
la colección exportada como credenciales de acceso.

#### Peticiones incluidas

| Carpeta | Petición | HTTP esperado | Pruebas |
|---|---|---|---:|
| Authentication | Login ADMIN | 200 | 3 |
| Authentication | Login USER | 200 | 3 |
| Authentication | Invalid credentials | 401 | 3 |
| Users | List users | 200 | 4 |
| Users | Create User | 201 | 5 |
| Security Rules | Without authentication | 401 | 3 |
| Security Rules | Invalid JWT | 401 | 3 |
| Security Rules | USER listing users | 403 | 3 |
| Security Rules | USER creating workshop | 403 | 3 |
| Security Rules | ADMIN enrolling | 403 | 3 |
| **Total** | **10 peticiones** | | **33** |

#### Ejecutar la colección completa

1. Seleccionar la colección `CampusTech Hub API`.
2. Abrir Collection Runner mediante la opción Run.
3. Seleccionar las 10 peticiones.
4. Elegir ejecución Functional y Local.
5. Configurar una iteración.
6. Mantener los logins al inicio de la ejecución.
7. Ejecutar la colección mediante Start run.

La petición Create User genera un nuevo usuario de prueba,
por lo que se recomienda utilizar una base de datos local
de desarrollo con datos ficticios.

Los códigos 401 y 403 son resultados esperados en las
pruebas de autenticación y autorización.

### Resultados verificados

| Herramienta | Resultado |
|---|---|
| JUnit - SecurityRulesTest | 3/3 pruebas superadas |
| Postman Collection Runner | 33/33 comprobaciones superadas |
| Peticiones Postman | 10/10 ejecutadas correctamente |
| Fallos en Postman | 0 |
## Problemas frecuentes

| Síntoma | Causa probable | Solución |
|---|---|---|
| El backend no arranca y menciona `JWT_SECRET`, `JWT_EXPIRATION_MS` o `ADMIN_PASSWORD` | Falta una variable obligatoria | Defínela (ver la tabla de variables) |
| `password authentication failed` | `DB_USER` o `DB_PASSWORD` no coinciden con PostgreSQL | Revisa el usuario y la contraseña de la base de datos |
| `Connection refused` a la base de datos | PostgreSQL no está activo o usa otro puerto | Inicia PostgreSQL o ajusta `DB_URL` |
| El navegador muestra un error de CORS | El frontend se sirve desde un origen no permitido | Usa `127.0.0.1:5500`, `localhost:5500` o `localhost:3000` |
| Swagger responde 401 al probar un endpoint | No se pegó el token en **Authorize** | Inicia sesión y pega el token |
| `JAVA_HOME is not set` | No hay JDK 21 instalado o configurado | Instala el JDK 21 y configura `JAVA_HOME` |

## Equipo, ramas y flujo de Git

| Integrante | Rama | Responsabilidad |
|---|---|---|
| Eidan Alexander Carreño Cuadros | `feat/eidan` | Talleres e inscripciones, esqueleto del repositorio y esquema SQL |
| Adriana Marcela Reatigui | `feat/adriana` | Usuarios, login, registro interno y ADMIN inicial |
| Santiago Becerra Vasquez | `feat/santiago` | JWT, `SecurityConfig`, CORS y colección de Postman |
| Sergio Daniel Florez Lopez | `feat/sergio` | Manejo global de errores, Swagger, HTML/CSS, `ui.js` y documentación |

- Nadie trabaja directamente sobre `main`. Cada integrante tiene su rama y la integra a `develop` con un Pull Request; la revisión por un compañero es la práctica acordada.
- Los commits son pequeños y siguen la convención `feat:`, `fix:`, `refactor:`, `docs:` y `test:`.
- Al final, `develop` se integra a `main` con un Pull Request.

## Uso de inteligencia artificial

Cada uso de IA durante el proyecto (herramienta, prompt, archivos intervenidos y validaciones) está registrado en [AI_USAGE.md](AI_USAGE.md).
