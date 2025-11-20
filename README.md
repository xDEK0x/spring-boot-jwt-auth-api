# 🚀 API REST Profesional con Spring Boot y JWT

## 📋 Descripción General

Este proyecto es una API REST completa y robusta, construida con Spring Boot. Nació como un proyecto base de un curso de desarrollo y ha sido sistemáticamente optimizado y mejorado para alcanzar un estándar profesional, con un fuerte enfoque en la seguridad y las buenas prácticas de desarrollo.

El objetivo ha sido transformar una aplicación básica en un backend seguro, escalable y mantenible, listo para ser consumido por cualquier tipo de cliente moderno.

## ⚙️ Características del Backend

- **Framework**: Spring Boot 3
- **Seguridad**: Spring Security 6, con una configuración detallada para un entorno sin estado (stateless)
- **Autenticación**: Sistema avanzado basado en JSON Web Tokens (JWT) con Refresh Tokens para una experiencia de usuario fluida y segura
- **Hashing de Contraseñas**: Implementación de Argon2, el algoritmo recomendado por OWASP, para el almacenamiento seguro de contraseñas
- **Base de Datos**: Spring Data JPA con Hibernate para el mapeo objeto-relacional
- **Validación**: Uso de Spring Validation para asegurar la integridad de los datos de entrada
- **Construcción y Dependencias**: Gestionado con Apache Maven

## 🌐 Interfaz de Frontend (SB Admin 2 - Adaptada)

El proyecto incluye una interfaz de frontend para interactuar con la API, basada en la plantilla gratuita y de código abierto **SB Admin 2**.

Esta plantilla, inspirada en los principios de Material Design, ha sido adaptada para consumir los endpoints de esta API, sirviendo como un ejemplo práctico de integración.

- **Tecnología**: HTML, CSS, JavaScript
- **Framework Base**: Bootstrap 4
- **Características**: Diseño moderno, componentes reutilizables, gráficos interactivos con Chart.js y uso de Font Awesome 5

## 📦 Requisitos Previos

- ☕ Java 17 o superior
- 🔧 Apache Maven 3.6 o superior
- 🗄️ Una instancia de base de datos MySQL en ejecución

## ⚙️ Configuración

### 1. 🗄️ Base de Datos

1. Asegúrate de tener una base de datos MySQL creada. El nombre por defecto esperado es `cursojava`.
2. La configuración de la conexión se encuentra en `src/main/resources/application.properties`. Puedes ajustar la URL si es necesario.

### 2. 🔐 Variables de Entorno

Este proyecto utiliza variables de entorno para manejar configuraciones sensibles, siguiendo las mejores prácticas de seguridad. Para ejecutar la aplicación localmente, debes configurar las siguientes variables en tu entorno o en la configuración de ejecución de tu IDE:

| Variable | Descripción | Ejemplo de Valor |
| :--- | :--- |:--- |
| `DB_USER` | El nombre de usuario para la base de datos | `root` |
| `DB_PASSWORD` | La contraseña para la base de datos | `12345678` |
| `JWT_SECRET` | Clave secreta para firmar los JWT. Debe ser una cadena larga y segura codificada en Base64 | `XKZFYcTFUkidelq7abw+4OJUKAy82iWJSHzqQ1t+9qs=` |

> **⚠️ Nota:** El archivo `application.properties` contiene valores por defecto para facilitar el primer arranque, pero la práctica recomendada es siempre usar variables de entorno, que tendrán prioridad sobre los valores por defecto.

## 🚀 Cómo Ejecutar la Aplicación

Una vez que la base de datos y las variables de entorno estén configuradas, puedes ejecutar la aplicación utilizando Maven:

```bash
mvn spring-boot:run
```

La API estará disponible en `http://localhost:8080`.

## 🔌 Endpoints Principales

### 🔐 Autenticación y Autorización

| Método | Endpoint | Descripción | Acceso |
|--------|----------|-------------|--------|
| `POST` | `/api/v1/registro` | Registra un nuevo usuario en el sistema | 🌐 Público |
| `POST` | `/api/v1/login` | Autentica a un usuario y devuelve JWT + Refresh Token | 🌐 Público |
| `POST` | `/api/v1/refresh-token` | Obtiene un nuevo JWT usando un Refresh Token válido | 🌐 Público |
| `POST` | `/api/v1/logout` | Cierra la sesión del usuario revocando su Refresh Token | 🌐 Público |
| `POST` | `/api/v1/validar-token` | Valida si un JWT es válido y no ha expirado | 🌐 Público |
| `GET` | `/api/v1/health` | Endpoint de health check del servidor | 🌐 Público |

### 👥 Gestión de Usuarios

| Método | Endpoint | Descripción | Acceso |
|--------|----------|-------------|--------|
| `GET` | `/api/v1/usuario/{id}` | Obtiene un usuario específico por su ID | 🔒 Protegido |
| `GET` | `/api/v1/usuarios` | Obtiene la lista completa de todos los usuarios | 🔒 Protegido |
| `PUT` | `/api/v1/usuarios/{id}` | Actualiza los datos de un usuario existente | 🔒 Protegido |
| `DELETE` | `/api/v1/usuarios/{id}` | Elimina un usuario por su ID | 🔒 Protegido |
| `GET` | `/api/v1/usuarios/search?name={nombre}` | Busca usuarios por su nombre (búsqueda parcial) | 🔒 Protegido |
| `POST` | `/api/v1/usuarios/search-advanced` | Búsqueda avanzada con múltiples criterios | 🔒 Protegido |

### 📝 Ejemplos de Uso

#### Registro de Usuario
```bash
POST /api/v1/registro
Content-Type: application/json

{
  "nombre": "Juan",
  "apellido": "Pérez",
  "email": "juan.perez@example.com",
  "password": "MiPassword123!"
}
```

#### Login
```bash
POST /api/v1/login
Content-Type: application/json

{
  "email": "juan.perez@example.com",
  "password": "MiPassword123!"
}
```

#### Búsqueda Avanzada de Usuarios
```bash
POST /api/v1/usuarios/search-advanced
Authorization: Bearer {tu-jwt-token}
Content-Type: application/json

{
  "nombre": "juan",
  "email": "example.com"
}
```

## 🧪 Herramientas de Prueba

Para probar los endpoints, puedes usar:

- 🌐 Las páginas HTML incluidas en la carpeta `static`
- 📮 Postman o cualquier cliente REST
- 🔧 cURL desde la línea de comandos
- 🦊 Thunder Client (extensión de VS Code)

## 🛡️ Seguridad Implementada

- ✅ Autenticación JWT con tokens de acceso y renovación
- ✅ Hashing de contraseñas con Argon2 (recomendado por OWASP)
- ✅ Validación de datos de entrada con Spring Validation
- ✅ Protección CSRF deshabilitada para API stateless
- ✅ Registro de auditoría (IP, User-Agent) en login y registro
- ✅ Variables de entorno para información sensible

## 📚 Estructura del Proyecto

```
src/
├── main/
│   ├── java/
│   │   └── com/cursojava/curso/
│   │       ├── controllers/         # 🎮 Controladores REST (AuthController, UsuarioController)
│   │       ├── dto/                 # 📦 Data Transfer Objects (Request/Response)
│   │       ├── entity/              # 🗃️ Entidades JPA (Usuario, RefreshToken, etc)
│   │       ├── exception/           # ⚠️ Manejo de excepciones personalizadas
│   │       ├── filters/             # 🔍 Filtros de seguridad (JWT Filter)
│   │       ├── repository/          # 💾 Repositorios JPA para acceso a datos
│   │       ├── security/            # 🛡️ Configuración de Spring Security
│   │       ├── service/             # 💼 Lógica de negocio (AuthService, UsuarioService)
│   │       ├── utils/               # 🔧 Utilidades (JWT Utils, Validators)
│   │       ├── CursoApplication.java      # 🚀 Clase principal de Spring Boot
│   │       └── ServletInitializer.java    # 📡 Inicializador para despliegue
│   └── resources/
│       ├── static/                  # 🌐 Frontend (HTML, CSS, JS)
│       │   └── templates/           # 📄 Plantillas HTML
│       └── application.properties   # ⚙️ Configuración de la aplicación
└── test/
    └── java/
        └── com/cursojava/curso/
            ├── controllers/         # 🧪 Tests de controladores
            ├── service/             # 🧪 Tests de servicios
            ├── utils/               # 🧪 Tests de utilidades
            └── CursoApplicationTests.java  # 🧪 Tests de integración
```

## 👨‍💻 Autor

**Rodrigo Quintana**

## 📄 Licencia

Este proyecto es de código abierto y está disponible para fines educativos.

---

⭐ Si te ha sido útil este proyecto, ¡no dudes en darle una estrella!