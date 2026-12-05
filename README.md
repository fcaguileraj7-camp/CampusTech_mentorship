# CampusTech_mentorship

Plataforma de talleres y mentorías técnicas. El backend es una API REST con Java 21, Spring Boot, Gradle, Spring Data JPA y PostgreSQL. El frontend se sirve por separado y usa HTML, CSS y JavaScript con `fetch`.

Esta base contiene la configuración de arranque, los modelos `User` y `Workshop` con sus repositorios y la estructura inicial del frontend. Las rutas de este documento son el contrato para los módulos que trabajará el equipo.

## Arranque local

1. Instala un JDK 21 y arranca PostgreSQL. Desde un cliente de PostgreSQL, crea la base `campustech_mentorship` con tu cuenta de desarrollo.
2. Desde la raíz, configura la conexión. Copia la plantilla y reemplaza `${DB_USER}` y `${DB_PASSWORD}` por los valores locales. Ajusta el puerto si tu instalación usa uno distinto de `5432`.

   ```powershell
   cd backend
   Copy-Item .\src\main\resources\application-example.properties .\application-local.properties
   ```

   También puedes configurar las variables `DB_URL`, `DB_USER` y `DB_PASSWORD` en tu entorno. `DB_URL` tiene el formato `jdbc:postgresql://localhost:5432/campustech_mentorship`.

3. En `backend/`, ejecuta `.\gradlew.bat bootRun` en Windows o `bash ./gradlew bootRun` en Linux o macOS. Spring Boot inicia en el puerto `8080` y JPA crea las tablas iniciales en la base de desarrollo.
4. Sirve `frontend/` con Live Server en el puerto `5500` y abre `index.html`. El módulo `api.js` centraliza las peticiones y recibe el token cuando la ruta lo requiere.

## Contrato inicial de la API

Las peticiones con cuerpo usan JSON. Las rutas protegidas reciben `Authorization: Bearer <token>`. Los roles en las respuestas son `ADMIN` y `USER`. Spring Security aplicará las autoridades `ROLE_ADMIN` y `ROLE_USER`.

| Método y ruta | Acceso | Respuesta exitosa |
|---|---|---|
| `POST /api/auth/login` | Público | `200`, sesión con JWT y datos de usuario |
| `POST /api/users` | `ADMIN` | `201`, usuario creado |
| `GET /api/workshops` | `ADMIN`, `USER` | `200`, lista de talleres. Admite los filtros opcionales `status` y `category` |
| `GET /api/workshops/{id}` | `ADMIN`, `USER` | `200`, detalle del taller |
| `POST /api/workshops` | `ADMIN` | `201`, taller creado |
| `PUT /api/workshops/{id}` | `ADMIN` | `200`, taller actualizado |
| `PATCH /api/workshops/{id}/status` | `ADMIN` | `200`, taller con el estado actualizado |
| `POST /api/workshops/{workshopId}/enroll` | `USER` | `201`, inscripción creada |
| `DELETE /api/workshops/{workshopId}/enroll` | `USER` | `204`, cancelación confirmada |
| `GET /api/enrollments/my` | `USER` | `200`, lista de inscripciones del usuario autenticado |
| `GET /api/workshops/{workshopId}/enrollments` | `ADMIN` | `200`, lista de asistentes del taller |

### Usuarios y sesión

El login recibe `email` y `password`. Ejemplo de respuesta para integrar la vista de inicio de sesión:

```json
{
  "token": "jwt-de-ejemplo",
  "tokenType": "Bearer",
  "email": "participante@example.com",
  "name": "Participante de ejemplo",
  "role": "USER"
}
```

La creación de usuarios recibe `name`, `email`, `password` y `role`. Devuelve `id`, `name`, `email` y `role`. El módulo de seguridad inicializará el primer administrador al arrancar.

**Administrador inicial.** Si la base no tiene ningún `ADMIN`, el backend crea uno al arrancar con `admin@campustech.local` y la contraseña `Admin12345*`. Puedes cambiarlos con las variables `ADMIN_EMAIL`, `ADMIN_PASSWORD` y `ADMIN_NAME`. El JWT dura 120 minutos. Define `JWT_SECRET`, de al menos 32 caracteres, para que los tokens sigan siendo válidos después de reiniciar el backend; sin ella, el backend genera una clave temporal en cada arranque.

El frontend guarda el token y los datos del usuario en `localStorage` mediante `frontend/session.js`. Para llamar una ruta protegida, importa `readSession()` y pasa `readSession()?.token` a `apiRequest` en la opción `token`. Un `401` para el token de la sesión activa devuelve al usuario al login. Un `403` conserva la sesión y devuelve el mensaje de permisos al módulo que hizo la petición.

### Navegación del frontend

`frontend/navigation.js` muestra las secciones disponibles para el rol de la sesión. El catálogo es la vista inicial. Cada módulo del equipo coloca su contenido dentro del contenedor de su sección en `frontend/index.html`.

| Sección | Roles | Contenedor |
|---|---|---|
| Catálogo de talleres | `ADMIN`, `USER` | `#workshops-content` |
| Mis inscripciones | `USER` | `#enrollments-content` |
| Gestión de usuarios | `ADMIN` | `#users-content` |

La navegación controla qué opciones se muestran en pantalla. El backend valida el JWT y el permiso de cada petición.

### Talleres e inscripciones

Para crear o editar un taller se envían `title`, `description`, `mentorName`, `category`, `scheduledAt` y `maxCapacity`. La fecha del taller se representa en hora local de Colombia, por ejemplo `2027-02-18T15:30:00`. Ejemplo de respuesta del catálogo:

```json
{
  "id": 1,
  "title": "Introducción a Spring Boot",
  "description": "Práctica de una API REST con JPA",
  "mentorName": "Mentor de ejemplo",
  "category": "Spring Boot",
  "scheduledAt": "2027-02-18T15:30:00",
  "maxCapacity": 12,
  "availableSpots": 3,
  "status": "PROGRAMADO"
}
```

El taller nace en `PROGRAMADO`. El cambio de estado recibe `status`, con uno de los valores `PROGRAMADO`, `EN_CURSO`, `FINALIZADO` o `CANCELADO`. Inscripción y cancelación requieren `PROGRAMADO`. La inscripción obtiene el usuario del JWT y el taller de la ruta. El backend debe confirmar la inscripción y actualizar la disponibilidad de forma atómica.

La creación de una inscripción y cada elemento de «Mis inscripciones» comparten esta estructura:

```json
{
  "id": 7,
  "enrolledAt": "2027-02-17T08:30:00",
  "workshop": {
    "id": 1,
    "title": "Introducción a Spring Boot",
    "scheduledAt": "2027-02-18T15:30:00",
    "status": "PROGRAMADO"
  }
}
```

El listado de asistentes devuelve `enrollmentId`, `userId`, `name`, `email` y `enrolledAt` por fila.

### Errores y documentación interactiva

El frontend muestra el `message` del backend. Los códigos acordados son `400` para datos inválidos, `401` para fallo de acceso por credenciales o token, `403` para permisos insuficientes, `404` para recursos inexistentes, `409` para conflictos de negocio y `500` para errores inesperados. Ejemplo para un taller lleno:

```json
{
  "timestamp": "2027-02-17T13:30:00Z",
  "status": 409,
  "error": "Conflict",
  "message": "El taller ya no tiene cupos disponibles.",
  "path": "/api/workshops/1/enroll"
}
```

Abre [Swagger UI](http://localhost:8080/swagger-ui.html) y usa **Authorize** con el JWT obtenido en el login. OpenAPI aplica el esquema `bearerAuth` por defecto. En el método de `POST /api/auth/login`, agrega `@SecurityRequirements` sin argumentos para documentar que esa operación es pública. Cada responsable documentará sus controladores y los códigos de respuesta de sus endpoints.

Para conservar el formato común de errores en la cadena de seguridad, conecta `AuthenticationEntryPoint` y `AccessDeniedHandler` al `HandlerExceptionResolver` de MVC. Inyecta el bean con `@Qualifier("handlerExceptionResolver")` y llama a `exceptionResolver.resolveException(request, response, null, exception)`. El manejador global devuelve `401` para `AuthenticationException` y `403` para `AccessDeniedException`. Si el login lanza `BadCredentialsException`, el manejador también devuelve `401` con el mensaje de credenciales incorrectas.

## Convención de idioma

- **Código y API en inglés.** Usa nombres en inglés para paquetes, clases, métodos, variables, comentarios del código, rutas y claves JSON. Por ejemplo, `WorkshopController`, `findAvailableSpots`, `maxCapacity` y `/api/workshops`.
- **Swagger en inglés.** Redacta en inglés los nombres de las etiquetas y los resúmenes y descripciones de operaciones y respuestas. Por ejemplo, `Workshops`, `List workshops` y `Workshop not found`.
- **Textos para el usuario en español.** Escribe en español los títulos, etiquetas, botones, formularios, validaciones, confirmaciones y mensajes de error que se muestran en la aplicación. También va en español el valor del campo `message` que el frontend muestra al usuario.
- **Estados del taller según el enunciado.** Usa `PROGRAMADO`, `EN_CURSO`, `FINALIZADO` y `CANCELADO` como valores del contrato de la API.

## Equipo y ramas propuestas

| Integrante | Módulo | Rama |
|---|---|---|
| [Alberth Santiago](#alberth-santiago) | Talleres y catálogo | `feat/alberth-talleres` |
| [Miguel Alejandro](#miguel-alejandro) | Usuarios y seguridad | `feat/miguel-usuarios` |
| [Juan Pablo](#juan-pablo) | Inscripciones, asistentes y cupos | `feat/juan-inscripciones` |
| [Fabian Camilo](#fabian-camilo) | Base común, login, sesión e integración | `feat/fabian-frontend` |

### Flujo de trabajo con Git

1. Integramos la base inicial en `develop` mediante el primer Pull Request.
2. Una vez integrada la base, cada integrante parte de `develop` actualizado y trabaja en la rama indicada en la tabla. Cada integrante publica avances con commits pequeños y descriptivos.
3. Los Pull Requests de los módulos apuntan a `develop`. Allí revisamos los cambios y probamos cómo funcionan juntos.
4. Cuando el sistema completo esté validado, abrimos el Pull Request de `develop` a `main` para entregar la versión funcional. Las cuatro ramas individuales deben seguir visibles en GitHub al momento de la entrega.

El registro de asistencia con IA está en [AI_USAGE.md](AI_USAGE.md).

## Indicaciones por integrante

Usen el [contrato de la API](#contrato-inicial-de-la-api) para programar y probar cada módulo. En el backend, cada responsable valida sus entradas con Bean Validation, usa DTOs e inyección por constructor y documenta sus rutas con `@Tag`, `@Operation` y `@ApiResponses`. En el frontend, cada funcionalidad usa su propio módulo JavaScript e importa `apiRequest` de `frontend/api.js`.

### Alberth Santiago

- **Empieza por** `Workshop` y `WorkshopRepository`. Implementa la creación, consulta, filtros, edición y cambio de estado de los talleres. Valida los campos requeridos, la fecha futura y la capacidad positiva en los DTOs de entrada.
- **En el frontend**, implementa el catálogo y el detalle de talleres, los filtros y los formularios de creación y edición para `ADMIN`. Acuerda con Juan cómo consultar `availableSpots` y cómo integrar las acciones de inscripción en el catálogo.
- **Comprueba tu entrega** creando un taller como `ADMIN`, editándolo, cambiando su estado y consultándolo con ambos roles. El catálogo debe filtrar por estado o categoría y mostrar capacidad total y cupos disponibles.

### Miguel Alejandro

- **Empieza por** `User`, `Role` y `UserRepository`. Implementa `POST /api/auth/login` y el registro interno `POST /api/users`. Configura los beans de BCrypt, autenticación y CORS, el filtro JWT, el acceso por ruta y rol y la creación automática del primer `ADMIN`.
- **En el frontend**, implementa el formulario de creación de usuarios del panel `ADMIN`. Acuerda con Fabian la respuesta del login y el formato de los errores de seguridad. Deja habilitadas las rutas públicas de login y documentación según el enunciado.
- **Comprueba tu entrega** iniciando sesión con el administrador inicial, creando una cuenta y verificando `401` ante credenciales o token inválidos y `403` cuando un `USER` intenta crear una cuenta. Prueba una petición desde el frontend servido en el origen configurado en CORS.

### Juan Pablo

- **Empieza por** la entidad `Enrollment` relacionándola con `User` y `Workshop`. Implementa las rutas para inscribirse, cancelar, consultar «Mis inscripciones» y listar asistentes. Usa el usuario autenticado y asegura que las operaciones de cupos sean transaccionales, incluso con solicitudes simultáneas.
- **En el frontend**, implementa las acciones «Inscribirme» y «Cancelar», la vista «Mis inscripciones» y el listado de asistentes para `ADMIN`. Coordina con Alberth la actualización del catálogo tras una inscripción o cancelación.
- **Comprueba tu entrega** intentando una inscripción duplicada, una en un taller con cupo lleno y una en un taller que ya salió de `PROGRAMADO`. Prueba también que cancelar libera el cupo, que el listado de asistentes refleja el cambio y que dos solicitudes simultáneas por el último cupo producen una sola inscripción.

### Fabian Camilo

- **Empieza por** `frontend/index.html` y `frontend/api.js`. Implementa el login, el almacenamiento de la sesión en `localStorage`, el cierre de sesión y la navegación por rol. Acuerda con los demás cómo conectar sus módulos a las vistas y muestra los mensajes de error del backend.
- **En el backend**, configura el bean de OpenAPI con el esquema Bearer JWT y el manejo global de errores con `@RestControllerAdvice`. Coordina con Miguel para que los errores del filtro de seguridad sigan el mismo formato JSON.
- **Comprueba tu entrega** recorriendo los flujos de `ADMIN` y `USER` desde el navegador y verificando las rutas protegidas en Swagger. Consolida las instrucciones definitivas de arranque y el acceso de prueba del administrador inicial en el README.

## Verificación para la entrega

- Explicar el flujo de cada módulo y mostrar las capas exigidas, la inyección por constructor y los beans de configuración.
- Demostrar la persistencia de usuarios, talleres e inscripciones, incluida la prueba de dos solicitudes simultáneas por el último cupo.
- Probar en Swagger los DTOs, los estados HTTP, los errores uniformes y los permisos de ambos roles con JWT.
- Ejecutar los flujos de `ADMIN` y `USER` en el navegador con CORS, documentar el acceso del administrador inicial de evaluación y verificar el historial de GitHub y `AI_USAGE.md`.
