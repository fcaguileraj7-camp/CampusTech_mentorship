# Registro de asistencia con IA

## 2026-12-01 · Codex (GPT-6)

**Reparto equitativo de funciones y responsabilidades.** Codex propuso el reparto del equipo a partir del enunciado y el ejemplo TodoList. También revisó la [guía de compilación de Spring Boot](https://docs.spring.io/spring-boot/reference/using/build-systems.html).

> hola Codex espero estes muy bien, tenemos este proyectos de camspuslands de la skill de springboot por desarrollar en la la carpeta esta el .txt con tola la informacion, tenemos un proyecto ejemplo que se hizo en clase que se llama todolist la idea es no incluir tematicas que no se hayan visto en clase a menos que sea necesario, somo 4 integrantes del equipo, Alberth Santiago, Miguel Alejandro, Juan Pablo y yo Fabian Camilo, por el momento la idea es que te contextualices que debemos hacer y posterior mente serapar equitativamente el trabajo

> hay una manera de que redistribuya, para que se pueda avanzar independientemente?

**Preparación de la base.** Codex configuró Gradle y PostgreSQL, creó `User` y `Workshop` con sus repositorios y preparó el cliente estático con `fetch`, `README.md` y la configuración de Git. Se reutilizó el wrapper de TodoList.

> perfecto entonces el siguiente paso en dejar la base minima, solo lo esencial, voy entonces a crear el repositorio la idea es que sigamos al pie de la letra los requerimientos, y tener en cuenta lo que indica la rubrica de evaluacion

**Verificación de la base.** Codex comprobó `bootJar`, el arranque y la creación de tablas en PostgreSQL, la plantilla local, los ejemplos JSON y el manejo de Bearer, `204` y errores con `fetch`.

**Validación del equipo.** Revisión de la base y del contrato de la API pendiente de registrar.

**Indicaciones por integrante.** Codex documentó tareas, ramas y comprobaciones en `README.md` y las comparó con el contrato de la API y el enunciado.

> tenemos un readme donde esten la indicaciones para cada miembro del equipo?para cada miembro del equipo?

**Preparación del primer Pull Request.** Codex vinculó el repositorio, preparó `feat/fabian-frontend` desde el commit inicial de `main` y verificó los archivos de los commits de backend, frontend y documentación.

> [https://github.com/fcaguileraj7-camp/CampusTech_mentorship.git](https://github.com/fcaguileraj7-camp/CampusTech_mentorship.git) estes es el enlace

**Flujo de integración.** Codex documentó en `README.md` los PR de módulos hacia `develop` y el PR de entrega hacia `main`, y comprobó el flujo con el enunciado.

> lo ideal seria desde la rama develop y al final integrar a main cuando sea funcional no? siguiendo las bunas practicas de control de versiones

**Convención de idioma.** Codex documentó el inglés técnico y el español para el usuario en `README.md`, tradujo el comentario de `backend/src/main/resources/application-example.properties` y comprobó los estados de taller del enunciado.

> todo lo tecnico, swagger, metodos, variables en ingles, y lo que sea para vista del usuario en español

**Tramo 1 · Manejo global de errores.** Solicitud aplicada «hacer nuestro avance […] por tramos y […] expliques detalladamente para tener conocimientos para la sustentación». Codex implementó `ApiErrorResponse` y el paquete `exception` y los comprobó con `bootJar` y peticiones locales `200`, `400`, `404`, `405`, `409` y `500`.
