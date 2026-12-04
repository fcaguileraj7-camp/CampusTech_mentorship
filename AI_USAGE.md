# Registro de asistencia con IA

## 2026-12-01 · Codex (GPT-6)

**Análisis y reparto.** Se contrastó `Requerimientos_proyecto.txt` con el ejemplo de clase TodoList y se propuso un reparto de módulos. También se revisó la [guía de sistemas de compilación de Spring Boot](https://docs.spring.io/spring-boot/reference/using/build-systems.html) compartida por el usuario.

> hola Codex espero estes muy bien, tenemos este proyectos de camspuslands de la skill de springboot por desarrollar en la la carpeta esta el .txt con tola la informacion, tenemos un proyecto ejemplo que se hizo en clase que se llama todolist la idea es no incluir tematicas que no se hayan visto en clase a menos que sea necesario, somo 4 integrantes del equipo, Alberth Santiago, Miguel Alejandro, Juan Pablo y yo Fabian Camilo, por el momento la idea es que te contextualices que debemos hacer y posterior mente serapar equitativamente el trabajo

> hay una manera de que redistribuya, para que se pueda avanzar independientemente?

**Preparación de la base.** Se crearon el proyecto Gradle y la configuración de PostgreSQL en `backend/`, los modelos compartidos `User` y `Workshop` con sus repositorios, la estructura estática y el módulo de peticiones en `frontend/`, el `README.md` y los archivos de configuración de Git. El wrapper de Gradle procede del ejemplo de clase.

> perfecto entonces el siguiente paso en dejar la base minima, solo lo esencial, voy entonces a crear el repositorio la idea es que sigamos al pie de la letra los requerimientos, y tener en cuenta lo que indica la rubrica de evaluacion

**Verificación de Codex.** Se compiló y empaquetó el backend con Java 21 y Gradle 9.8.2. El JAR arrancó con PostgreSQL 17 en un contenedor temporal y JPA creó las tablas `users` y `workshops`. Se comprobó además que Spring Boot lee la plantilla copiada a `application-local.properties`, que los ejemplos del contrato son JSON válido y que `api.js` envía JSON y Bearer, procesa `204` y conserva los mensajes de error del backend ante respuestas simuladas.

**Validación del equipo.** Pendiente de registrar cuando el equipo revise la base y confirme el contrato de la API.

**Indicaciones para el equipo.** Se amplió `README.md` con tareas, coordinaciones y comprobaciones para cada integrante. Se revisaron las asignaciones y las ramas del reparto acordado y se compararon las indicaciones con el contrato de la API y el enunciado. La revisión se limitó a documentación.

> tenemos un readme donde esten la indicaciones para cada miembro del equipo?para cada miembro del equipo?

**Preparación del primer Pull Request.** Se vinculó el repositorio de GitHub indicado por Fabian y se preparó la base en `feat/fabian-frontend`, a partir del commit inicial de `main`. Se revisó la lista de archivos de los commits de backend, frontend y documentación.

> [https://github.com/fcaguileraj7-camp/CampusTech_mentorship.git](https://github.com/fcaguileraj7-camp/CampusTech_mentorship.git) estes es el enlace

**Flujo de integración.** Se actualizó el README para que las ramas individuales partan de `develop` y sus Pull Requests se integren allí. El Pull Request final a `main` llevará la versión integrada y verificada. Se contrastó este flujo con la sección de control de versiones del enunciado.

> lo ideal seria desde la rama develop y al final integrar a main cuando sea funcional no? siguiendo las bunas practicas de control de versiones

---

## 2025-07-14 · Amazon Q Developer (feat/alberth-talleres)

**Módulo:** Talleres y Catálogo — Alberth Santiago Leal

**Objetivo:** Implementación completa del módulo Workshop en backend (Spring Boot) y frontend (JavaScript Vanilla), sobre la arquitectura base existente, sin modificar módulos de otros integrantes.

### Prompts utilizados

Se proporcionó un prompt estructurado con 9 fases que solicitaba:
- Análisis obligatorio de la arquitectura existente antes de modificar archivos.
- Implementación de `WorkshopController`, `WorkshopService`, DTOs de entrada/salida y cambio de estado.
- Integración con Spring Security y documentación Swagger con SpringDoc.
- Módulo frontend `workshops.js` con catálogo, filtros, detalle, formularios ADMIN y cambio de estado.
- Coordinación explícita con el módulo de inscripciones (Juan Pablo) para `availableSpots`.
- Actualización de `AI_USAGE.md`.

### Archivos creados

| Archivo | Descripción |
|---|---|
| `backend/src/main/java/cp/campus/campustech/dto/WorkshopRequest.java` | DTO de entrada con Bean Validation |
| `backend/src/main/java/cp/campus/campustech/dto/WorkshopStatusRequest.java` | DTO para cambio de estado |
| `backend/src/main/java/cp/campus/campustech/dto/WorkshopResponse.java` | DTO de respuesta con `availableSpots` |
| `backend/src/main/java/cp/campus/campustech/service/WorkshopService.java` | Lógica de negocio y punto de integración con inscripciones |
| `backend/src/main/java/cp/campus/campustech/controller/WorkshopController.java` | Endpoints REST con Swagger y `@PreAuthorize` |
| `backend/src/main/java/cp/campus/campustech/config/SecurityConfig.java` | Spring Security provisional con CORS |
| `backend/src/main/java/cp/campus/campustech/config/OpenApiConfig.java` | Bean OpenAPI con esquema Bearer JWT |
| `frontend/workshops.js` | Módulo JS: catálogo, filtros, detalle, formularios, cambio de estado |

### Archivos modificados

| Archivo | Cambio |
|---|---|
| `backend/build.gradle` | Se agregaron `spring-boot-starter-security` y `springdoc-openapi-starter-webmvc-ui:2.8.9` |
| `backend/src/main/java/cp/campus/campustech/model/Workshop.java` | Se agregaron setters para los campos editables |
| `backend/src/main/java/cp/campus/campustech/repository/WorkshopRepository.java` | Se agregaron `findByStatus`, `findByCategory` y `findByStatusAndCategory` |
| `backend/src/main/resources/application.properties` | Se agregaron propiedades de SpringDoc |
| `frontend/index.html` | Se integró carga de `workshops.js` como módulo ES |
| `frontend/styles.css` | Se agregaron estilos para navbar, catálogo, tarjetas, modales y formularios |

### Asistencia de IA

- Análisis de la arquitectura existente (entidades, repositorios, `api.js`, `application.properties`).
- Generación de DTOs con Bean Validation.
- Implementación de `WorkshopService` con patrón de integración para `availableSpots` (Function inyectable).
- Implementación de `WorkshopController` con `@PreAuthorize`, `@Tag`, `@Operation` y `@ApiResponses`.
- Configuración provisional de Spring Security con CORS para Live Server en puerto 5500.
- Configuración de OpenAPI con esquema Bearer JWT.
- Módulo `workshops.js` con delegación de eventos, manejo de errores del backend y función `refreshWorkshops()` exportada.
- Estilos CSS responsivos para el catálogo.

### Validaciones realizadas

- Revisión manual de coherencia entre los campos reales de `Workshop.java` y los DTOs generados.
- Verificación de que `WorkshopRepository` extiende `JpaRepository<Workshop, Long>` antes de agregar métodos.
- Verificación de que `api.js` exporta `apiRequest` y `ApiError` con la firma `(path, { method, body, token })` antes de usarla en `workshops.js`.
- Intento de compilación con `gradlew compileJava`: no ejecutable en el entorno del agente por ausencia de JAVA_HOME. **Pendiente de verificación humana.**

### Revisión humana pendiente

1. **Compilar el backend** con `cd backend && .\gradlew.bat compileJava` y corregir cualquier error de importación.
2. **SecurityConfig provisional**: Miguel debe reemplazarla o extenderla con el filtro JWT. Mientras tanto, todos los endpoints de talleres requieren autenticación HTTP Basic (comportamiento por defecto de Spring Security sin JWT).
3. **availableSpots**: el valor provisional devuelve `maxCapacity` (asume 0 inscripciones). Juan Pablo debe registrar un bean que implemente `Function<Long, Integer>` con el conteo real de inscripciones, o usar el constructor alternativo de `WorkshopService`.
4. **OpenApiConfig**: si Fabian crea su propio bean `OpenAPI`, debe consolidarlo con este para evitar conflicto.
5. **index.html**: Fabian debe integrar `initWorkshops()` dentro de su sistema de navegación por rol en lugar del script provisional.
6. Probar los filtros `?status=` y `?category=` desde Swagger UI en `http://localhost:8080/swagger-ui.html`.

