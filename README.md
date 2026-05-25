# MicroInternships · Plataforma de Micropasantías

> Aplicación web construida con **Spring Boot 3.3** y **Clean Architecture**
> Universidad de Santander · Programación Web · 2026

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](#)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.4-brightgreen.svg)](#)
[![Architecture](https://img.shields.io/badge/Architecture-Hexagonal-blue.svg)](#)

---

## 🎯 ¿Qué es MicroInternships?

Plataforma para conectar **estudiantes universitarios** con **publicadores** (empresas y personas)
que necesitan trabajos cortos remunerados (micropasantías). Soporta postulaciones,
pagos en escrow, calificaciones bidireccionales, chat por tarea y portafolio público.

Esta entrega cubre:
- **Login / Logout** con Spring Security (formulario + remember-me)
- **Registro público** de usuarios (estudiantes y publicadores)
- **CRUD de Usuarios** y **Roles** (solo ADMIN, desde la UI web)
- **Panel de Notificaciones** in-app (cada login dispara una notificación + email)
- **API REST** documentada con Swagger UI (`/swagger-ui.html`)
- **CORS** configurable para frontends externos
- **Auditoría JPA** automática (createdAt, createdBy, updatedAt, updatedBy)

---

## 📸 Capturas de la aplicación en funcionamiento

### 🔐 Pantalla de Login

Acceso al sistema con email y contraseña. Soporta "Recuérdame" y muestra las cuentas demo para facilitar las pruebas.

![Pantalla de login](docs/screenshots/01-login.png)

### 🏠 Dashboard del Administrador

Vista principal tras iniciar sesión. Muestra resumen de usuarios totales, accesos rápidos a gestión de roles, API REST y panel de notificaciones.

![Dashboard del Admin](docs/screenshots/02-dashboard-admin.png)

### 👥 Gestión de Usuarios

Listado completo de usuarios del sistema con búsqueda, acciones de edición/eliminación y badges de tipo, rol y estado.

![Lista de usuarios](docs/screenshots/03-lista-usuarios.png)

### 🛡️ Gestión de Roles y Permisos

Administración de roles del sistema con sus permisos asociados. Cada rol tiene un conjunto de permisos granulares sobre recursos específicos.

![Lista de roles](docs/screenshots/04-lista-roles.png)

### 🔔 Notificaciones en tiempo real

Bitácora de actividad del usuario. Cada inicio de sesión dispara una notificación de seguridad con IP y fecha, registrando además un audit log.

![Notificaciones](docs/screenshots/05-notificaciones.png)

### 📚 API REST documentada con Swagger UI

Documentación interactiva de todos los endpoints REST de la API. Permite probar los endpoints directamente desde el navegador.

![Swagger UI](docs/screenshots/06-swagger.png)

---

## 🏛 Arquitectura — Clean / Hexagonal

```
src/main/java/co/udes/microinternships/
├── MicroInternshipsApplication.java
│
├── application/                          ← CASOS DE USO (commands + queries)
│   └── command/                          ← DTOs de entrada de operaciones
│
├── domain/                               ← NÚCLEO PURO (sin frameworks)
│   ├── exception/                        ← excepciones de dominio
│   ├── model/                            ← modelos POJO (User, Task, Payment…)
│   ├── port/
│   │   ├── in/                           ← interfaces de casos de uso
│   │   └── out/                          ← interfaces de repositorios
│   ├── service/                          ← implementación de casos de uso
│   └── vo/                               ← value objects (Email, Money…)
│
├── infrastructure/                       ← DETALLES (Spring, JPA, Web…)
│   ├── config/                           ← JpaConfig, CorsConfig, etc.
│   ├── persistence/
│   │   ├── adapter/                      ← implementación de los OUT ports
│   │   ├── entity/                       ← entidades JPA
│   │   └── repository/                   ← Spring Data repositories
│   ├── security/                         ← SecurityConfig, UserDetailsService
│   ├── email/                            ← adapters de envío de correo
│   └── web/
│       ├── advice/                       ← @ControllerAdvice globales
│       ├── mvc/                          ← controllers Thymeleaf
│       └── rest/                         ← controllers REST
│
└── shared/                               ← DTOs y mappers transversales
    ├── dto/
    └── mapper/
```

**Reglas de dependencia** (Clean Architecture):

```
infrastructure  ───▶  application  ───▶  domain
                          ▲                  ▲
                          └──────────────────┘

shared (DTOs)  ───▶  domain
```

El dominio no conoce a Spring, JPA, Servlets, ni nada externo.

---

## 🚀 Cómo ejecutar (modo rápido — H2 en memoria)

**Pre-requisitos:**
- Java 17+ (`java -version`)
- Maven 3.8+ (`mvn -v`) o IntelliJ IDEA con soporte Maven incluido

### Desde IntelliJ

1. **File → Open** → seleccionar la carpeta `microinternships-java` (no el zip).
2. Esperar a que IntelliJ termine de indexar y descargar dependencias.
3. Abrir `MicroInternshipsApplication.java` y darle al botón **▶ Run**.
4. Abrir `http://localhost:8080` en el navegador.

### Desde terminal

```bash
cd microinternships-java
./mvnw spring-boot:run        # Linux / Mac (si tienes wrapper)
mvn spring-boot:run            # alternativa
```

> 💡 Por defecto la app arranca con perfil **`dev`**, que usa **H2 en memoria** —
> no necesitas instalar MySQL para verla funcionando. Los datos se pierden al reiniciar.

### Cuentas demo (sembradas automáticamente)

| Email | Contraseña | Rol |
|---|---|---|
| `admin@demo.com` | `admin123` | ADMIN |
| `student@demo.com` | `student123` | STUDENT |
| `publisher@demo.com` | `publisher123` | PUBLISHER |

### URLs principales

| URL | Descripción |
|---|---|
| `/` | Dashboard (requiere login) |
| `/login` | Pantalla de inicio de sesión |
| `/register` | Registro público |
| `/users` | Gestión de usuarios (ADMIN) |
| `/roles` | Gestión de roles (ADMIN) |
| `/profile` | Editar perfil propio + cambiar contraseña |
| `/notifications` | Bitácora de notificaciones del usuario |
| `/swagger-ui.html` | Documentación interactiva de la API |
| `/h2-console` | Consola de BD (solo perfil `dev`) |
| `/actuator/health` | Health check |

---

## 🐳 Despliegue con Docker

El proyecto incluye un `Dockerfile` **multi-stage** y un `docker-compose.yml` que levanta
la aplicación junto con PostgreSQL.

### Construir y ejecutar con Docker Compose (recomendado)

```bash
# Construir la imagen y levantar el stack (app + postgres)
docker compose up -d --build

# Ver el estado de los servicios
docker compose ps

# Ver los logs en vivo
docker compose logs -f app

# Detener todo
docker compose down
```

Una vez levantado, la app responde en `http://localhost:8080`.
Verificá el healthcheck:

```bash
curl http://localhost:8080/actuator/health
# → {"status":"UP","components":{"db":{"status":"UP",...}}}
```

### Construir solo la imagen (sin compose)

```bash
docker build -t microinternships:local .
docker images | grep microinternships
# Tamaño esperado: < 300 MB gracias al multi-stage
```

---

## ☁️ Desplegar en Railway

Railway detecta automáticamente el `Dockerfile` y construye la imagen en la nube.

### Pasos

1. **Acceder a [railway.app](https://railway.app)** e iniciar sesión con GitHub.
2. **Crear nuevo proyecto** → *Deploy from GitHub repo* → seleccionar este repositorio.
3. Railway detecta el `Dockerfile` y arranca el primer build (3–5 min).
4. **Agregar PostgreSQL**: en el panel del proyecto → *+ New* → *Database* → *Add PostgreSQL*.
   Railway aprovisiona la BD y expone variables `PGHOST`, `PGPORT`, `PGDATABASE`, `PGUSER`, `PGPASSWORD`.
5. **Variables del servicio de la app** (panel → *Variables*):

   | Variable | Valor |
   |---|---|
   | `SPRING_PROFILES_ACTIVE` | `prod` |
   | `PGHOST` | `${{Postgres.PGHOST}}` |
   | `PGPORT` | `${{Postgres.PGPORT}}` |
   | `PGDATABASE` | `${{Postgres.PGDATABASE}}` |
   | `PGUSER` | `${{Postgres.PGUSER}}` |
   | `PGPASSWORD` | `${{Postgres.PGPASSWORD}}` |
   | `APP_SECURITY_REMEMBER_ME_KEY` | *(cualquier string aleatorio largo)* |
   | `APP_MAIL_ENABLED` | `false` |

6. **Generar dominio público**: *Settings* → *Networking* → *Generate Domain*.
   La URL queda en `https://<algo>.up.railway.app`.

### Verificar el despliegue

```bash
# Healthcheck
curl https://TU-APP.up.railway.app/actuator/health
# → {"status":"UP","components":{"db":{"status":"UP",...}}}

# Login con admin demo + listar usuarios vía API
curl -u admin@demo.com:admin123 https://TU-APP.up.railway.app/api/users

# Listar roles
curl -u admin@demo.com:admin123 https://TU-APP.up.railway.app/api/roles

# Documentación Swagger
# Abrir en navegador: https://TU-APP.up.railway.app/swagger-ui.html
```

> 🌐 **Aplicación desplegada en:** `https://<COMPLETAR-DESPUÉS-DEL-DEPLOY>.up.railway.app`

---

## 🐬 Cambiar a MySQL (modo "clase")

### 1. Crear la BD

Conéctate a MySQL como `root`:

```sql
CREATE DATABASE microinternships CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'micro'@'localhost' IDENTIFIED BY 'micro123';
GRANT ALL PRIVILEGES ON microinternships.* TO 'micro'@'localhost';
FLUSH PRIVILEGES;
```

### 2. Activar el perfil `mysql`

Edita `src/main/resources/application.properties`:

```properties
spring.profiles.active=mysql
```

O pásalo por VM options en IntelliJ → **Edit Configurations**:

```
-Dspring.profiles.active=mysql
```

O por variable de entorno:

```bash
SPRING_PROFILES_ACTIVE=mysql mvn spring-boot:run
```

### 3. Variables opcionales

El perfil `mysql` lee estas variables (con valores por defecto razonables):

```bash
DB_HOST=localhost
DB_PORT=3306
DB_NAME=microinternships
DB_USER=micro
DB_PASS=micro123
```

> 💡 Hibernate creará las tablas automáticamente la primera vez
> (`spring.jpa.hibernate.ddl-auto=update`).

---

## 📧 Configurar envío real de correo

Por defecto, el perfil `dev` **NO envía correos reales** — los imprime en la consola
(busca el banner `EMAIL (dev mode)` en los logs). Esto te permite probar sin SMTP.

Para habilitar envío real:

```bash
# Variables de entorno (recomendado para producción)
MAIL_ENABLED=true
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=tu-correo@gmail.com
MAIL_PASSWORD=tu-app-password    # NO la contraseña normal de Gmail
```

> ⚠️ Para Gmail necesitas generar un **App Password** en
> [myaccount.google.com/apppasswords](https://myaccount.google.com/apppasswords)
> después de habilitar 2FA.

---

## 🔒 CORS — Permitir frontends externos

Para que un frontend en otro origen (React, Angular, Vue) pueda llamar a `/api/**`:

Edita `app.cors.allowed-origins` en `application.properties`:

```properties
app.cors.allowed-origins=http://localhost:3000,http://localhost:5173,https://mi-front.com
```

CORS solo se aplica a `/api/**`. La UI Thymeleaf no lo necesita.

---

## 🧪 Pruebas

```bash
mvn test
```

Incluye tests de los Value Objects (Email, Money), del agregado Payment
y un smoke test que valida el arranque del contexto Spring.

---

## 🌐 API REST — Ejemplos con curl

> Autenticación HTTP Basic con un usuario admin demo:

**Listar usuarios:**
```bash
curl -u admin@demo.com:admin123 http://localhost:8080/api/users
```

**Crear un usuario:**
```bash
curl -u admin@demo.com:admin123 \
     -H "Content-Type: application/json" \
     -d '{
       "firstName":"Carlos",
       "lastName":"Ramírez",
       "email":"carlos@udes.co",
       "password":"superSecret123",
       "type":"STUDENT"
     }' \
     http://localhost:8080/api/users
```

**Registro público (sin auth):**
```bash
curl -H "Content-Type: application/json" \
     -d '{
       "firstName":"María",
       "lastName":"Rey",
       "email":"maria@udes.co",
       "password":"clave12345",
       "confirmPassword":"clave12345",
       "type":"STUDENT"
     }' \
     http://localhost:8080/api/auth/register
```

**Ver notificaciones propias:**
```bash
curl -u student@demo.com:student123 http://localhost:8080/api/notifications
```

La documentación completa con esquemas y prueba interactiva está en
[`/swagger-ui.html`](http://localhost:8080/swagger-ui.html).

---

## 🧬 Diagrama de Clases

```mermaid
classDiagram
    direction TB

    class User {
        <<aggregate root>>
        +UUID id
        +FullName name
        +Email email
        +HashedPassword password
        +UserStatus status
        +UserType type
        +Set~Role~ roles
        +rename(FullName)
        +changeEmail(Email)
        +changePassword(HashedPassword)
        +activate()
        +deactivate()
    }

    class Role {
        +UUID id
        +String name
        +String description
        +Set~Permission~ permissions
    }

    class Permission {
        +String resource
        +Action action
        +code() String
    }

    class Task {
        +UUID id
        +String title
        +Money budget
        +LocalDate deadline
        +TaskStatus status
        +UUID publisherId
        +startWork()
        +deliver()
        +finish()
        +cancel()
    }

    class Application {
        +UUID id
        +UUID taskId
        +UUID studentId
        +ApplicationStatus status
        +accept()
        +reject()
        +cancel()
    }

    class Payment {
        +UUID id
        +UUID taskId
        +Money amount
        +PaymentStatus status
        +retainEscrow()
        +release()
        +refund()
    }

    class Notification {
        +UUID id
        +UUID userId
        +NotificationType type
        +String title
        +String message
        +boolean read
        +markAsRead()
    }

    class Review {
        +UUID id
        +UUID taskId
        +UUID senderId
        +UUID receiverId
        +int score
    }

    class Message {
        +UUID id
        +UUID taskId
        +UUID senderId
        +String content
        +boolean read
    }

    class Portfolio {
        +UUID id
        +UUID studentId
        +int completedTasks
        +Money totalEarned
        +Set~UUID~ badgeIds
    }

    class Badge {
        +UUID id
        +String name
        +String description
    }

    class AuditLog {
        +UUID id
        +String action
        +String entityName
        +LocalDateTime timestamp
    }

    User "1" --> "*" Role : has
    Role "1" --> "*" Permission : grants
    User "1" --> "*" Task : publishes
    User "1" --> "*" Application : submits
    Task "1" --> "*" Application : receives
    Task "1" --> "0..1" Payment : has
    Task "1" --> "*" Review : generates
    Task "1" --> "*" Message : has
    User "1" --> "0..1" Portfolio : owns
    Portfolio "*" --> "*" Badge : earns
    User "1" --> "*" Notification : receives
```

### Diagrama de la arquitectura (capas)

```mermaid
graph TB
    subgraph " "
        UI[🌐 Web UI - Thymeleaf]
        REST[🔌 API REST]
    end

    subgraph Infrastructure
        SEC[🔒 Security]
        CTRL[Controllers]
        ADAPT[Persistence Adapters]
        EMAIL[Email Senders]
    end

    subgraph Application
        CMD[Commands / Queries]
    end

    subgraph Domain
        SVC[Domain Services]
        MODEL[Models & VOs]
        PORTS_IN[Ports IN]
        PORTS_OUT[Ports OUT]
    end

    subgraph Externos
        DB[(💾 H2 / MySQL)]
        SMTP[📧 SMTP Server]
    end

    UI --> CTRL
    REST --> CTRL
    CTRL --> CMD
    CMD --> PORTS_IN
    PORTS_IN -.implementa.-> SVC
    SVC --> MODEL
    SVC --> PORTS_OUT
    PORTS_OUT -.implementa.-> ADAPT
    PORTS_OUT -.implementa.-> EMAIL
    ADAPT --> DB
    EMAIL --> SMTP
    SEC -.protege.-> CTRL

    style Domain fill:#fff8e1,stroke:#f59e0b,stroke-width:2px
    style Application fill:#e3f2fd,stroke:#1d4ed8
    style Infrastructure fill:#f3e5f5,stroke:#9c27b0
    style Externos fill:#ffebee,stroke:#c62828
```

---

## 🔁 Flujos de estado clave

### Pago (escrow)

```
PENDIENTE → RETENIDO ──┬─→ LIBERADO    (al aprobar entrega)
                       └─→ REEMBOLSADO (si hay disputa)
```

### Tarea

```
PUBLICADA → EN_CURSO → ENTREGADA → FINALIZADA
    │                                  
    └──────────► CANCELADA              
```

### Postulación

```
PENDIENTE ──┬─→ ACEPTADA
            ├─→ RECHAZADA
            └─→ CANCELADA
```

---

## 📝 Sobre la auditoría y notificaciones de login

Cada vez que un usuario inicia sesión exitosamente, el `LoginSuccessHandler`:

1. Registra un **AuditLog** (`action="LOGIN"`, `performedBy=<email>`, IP)
2. Crea una **Notificación in-app** con el mensaje:
   `"Inicio de sesión desde 192.168.x.x el 12/05/2026 18:45"`
3. Envía un **email** con el mismo aviso (si `app.mail.enabled=true`).

Esto permite al usuario detectar actividad sospechosa en su cuenta.

---

## 👤 Autor

**Gustavo Adolfo Ordoñez Aguilar** — Ingeniería de Sistemas · UDES 2026
Curso de Programación Web

---

## 📜 Licencia

MIT — material académico.
