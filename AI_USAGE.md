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

**Convención de idioma.** Se documentó en `README.md` el uso de inglés para el código y Swagger y de español para los textos visibles al usuario. Se tradujo el comentario de `backend/src/main/resources/application-example.properties` y se revisaron los estados de taller exigidos por el enunciado.

> todo lo tecnico, swagger, metodos, variables en ingles, y lo que sea para vista del usuario en español
