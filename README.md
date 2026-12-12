
# MPAZ NEB | Nivelación Educativa Básica

![Android](https://img.shields.io/badge/Android-API%2028%2B-3DDC84?logo=android)
![Kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?logo=kotlin)
![Spring Boot](https://img.shields.io/badge/Backend-Spring%20Boot-6DB33F?logo=springboot)
![Coverage](https://img.shields.io/badge/Cobertura%20JaCoCo-97%25-brightgreen)
![Version](https://img.shields.io/badge/Versión-1.0-blue)

## Información del proyecto

| Información | Detalle |
|---|---|
| Proyecto | MPAZ NEB |
| Estudiante | Ítalo Pino |
| Institución | Duoc UC |
| Asignatura | Desarrollo de Aplicaciones Móviles |
| Código | DSY1105 |
| Versión | 1.0 |
| Año | 2026 |
| Plataforma | Android |

---

## 1. Descripción del proyecto

MPAZ NEB es una aplicación móvil educativa desarrollada para la Escuela Escritora Marcela Paz, cuyo propósito es apoyar la nivelación académica en las áreas de Lectura y Matemática de estudiantes de primero a cuarto básico.

La aplicación permite gestionar actividades pedagógicas, asignarlas según curso y sección, resolver ejercicios, consultar resultados y realizar evaluaciones con retroalimentación docente.

El sistema integra una aplicación Android desarrollada en Kotlin con Jetpack Compose y un servicio REST desarrollado en Java con Spring Boot.

Este proyecto corresponde a un prototipo académico que utiliza datos ficticios para demostrar su funcionamiento.

---

## 2. Objetivos

### Objetivo general

Desarrollar una aplicación móvil que facilite la nivelación educativa de estudiantes de enseñanza básica mediante actividades interactivas, seguimiento del aprendizaje y evaluación de resultados.

### Objetivos específicos

- Facilitar la creación y administración de actividades pedagógicas.
- Organizar las actividades según curso y sección.
- Diferenciar las funcionalidades según el rol del usuario.
- Permitir la resolución de preguntas de alternativa y desarrollo.
- Automatizar la corrección de preguntas de alternativa.
- Facilitar la evaluación docente y la retroalimentación.
- Incorporar recursos educativos mediante una API externa.
- Aplicar buenas prácticas de desarrollo, arquitectura y pruebas unitarias.

---

## 3. Roles del sistema

La aplicación contempla cuatro perfiles de usuario, cada uno con funcionalidades diferenciadas.

| Funcionalidad | Administrador | Docente | Asistente | Estudiante |
|---|:---:|:---:|:---:|:---:|
| Iniciar sesión | Sí | Sí | Sí | Sí |
| Consultar perfil | Sí | Sí | Sí | Sí |
| Registrar personal educativo | Sí | No | No | No |
| Crear actividades | No | Sí | No | No |
| Gestionar preguntas | No | Sí | No | No |
| Cerrar actividades | No | Sí | Sí | No |
| Consultar resultados de estudiantes | No | Sí | Sí | No |
| Evaluar preguntas de desarrollo | No | Sí | No | No |
| Entregar retroalimentación | No | Sí | No | No |
| Resolver actividades asignadas | No | No | No | Sí |
| Consultar resultados propios | No | No | No | Sí |
| Consultar lecturas sugeridas | No | No | No | Sí |

Los permisos descritos corresponden al flujo funcional implementado en la aplicación.

---

## 4. Funcionalidades principales

### Administrador

- Inicio de sesión.
- Registro de usuarios administrativos.
- Registro de docentes y asistentes.
- Acceso a su perfil de usuario.

### Docente

- Creación de actividades de Lectura y Matemática.
- Configuración de curso, sección y dificultad.
- Incorporación de instrucciones y material educativo.
- Creación, edición y eliminación de preguntas.
- Gestión de preguntas de alternativa y desarrollo.
- Cierre de actividades.
- Consulta de resultados individuales.
- Evaluación manual de preguntas de desarrollo.
- Entrega de retroalimentación.
- Consulta de estadísticas de rendimiento.

### Asistente

- Consulta de actividades disponibles.
- Consulta de actividades cerradas.
- Cierre de actividades.
- Revisión de respuestas de los estudiantes.
- Consulta de puntajes y estadísticas.
- Seguimiento del progreso académico.

### Estudiante

- Registro e inicio de sesión.
- Identificación mediante curso y sección.
- Acceso a actividades correspondientes a su curso.
- Resolución de actividades de Lectura y Matemática.
- Entrega de respuestas.
- Consulta del puntaje obtenido.
- Consulta del historial de actividades realizadas.
- Revisión de retroalimentación docente.
- Acceso a lecturas sugeridas mediante Google Books.

---

## 5. Gestión de actividades pedagógicas

Las actividades se organizan según los siguientes criterios:

- Nombre.
- Módulo educativo.
- Curso.
- Sección.
- Nivel de dificultad.
- Instrucciones.
- Estado.
- Material educativo adjunto.
- Preguntas asociadas.

### Estados de una actividad

| Estado | Descripción |
|---|---|
| BORRADOR | Actividad en preparación que todavía no está disponible para estudiantes. |
| DISPONIBLE | Actividad habilitada para los estudiantes correspondientes. |
| CERRADA | Actividad que ya no admite nuevas entregas. |

La asignación se realiza automáticamente según el curso y la sección del estudiante.

Por ejemplo, una actividad creada para primero básico A estará disponible para los estudiantes pertenecientes a dicho curso y sección.

Una vez cerrada la actividad, los estudiantes que ya la realizaron pueden consultar sus resultados, pero no volver a entregarla.

---

## 6. Sistema de evaluación

El sistema admite dos tipos de preguntas:

### Preguntas de alternativa

- Corrección automática.
- Comparación con la respuesta correcta.
- Asignación automática de puntaje.
- Retroalimentación asociada a la pregunta.

### Preguntas de desarrollo

- Revisión manual por parte del docente.
- Asignación de puntaje.
- Incorporación de observaciones.
- Actualización del resultado final.

Cada pregunta tiene un puntaje máximo de un punto.

### Estados de evaluación

| Estado | Descripción |
|---|---|
| PENDIENTE | Existen preguntas de desarrollo que todavía no han sido revisadas. |
| EVALUADA | Todas las preguntas han sido corregidas. |

El docente y el asistente pueden consultar los resultados, mientras que únicamente el docente dispone de la funcionalidad de evaluación manual.

---

## 7. Arquitectura del sistema

El proyecto utiliza una arquitectura desacoplada entre la aplicación móvil y el backend.

```mermaid
flowchart TD
    A[Usuario] --> B[Android - Jetpack Compose]
    B --> C[ViewModel]
    C --> D[Repository]
    D --> E[Retrofit]
    E --> F[API REST - Spring Boot]
    F --> G[Spring Data JPA]
    G --> H[(Base de datos H2)]
    E --> I[Google Books API]
    C --> J[DataStore Preferences]
```

### Arquitectura Android

Se implementa el patrón MVVM, Model-View-ViewModel, para separar la interfaz gráfica, la lógica de negocio y el acceso a los datos.

- Model: representa las entidades y estructuras de datos.
- View: contiene las interfaces desarrolladas con Jetpack Compose.
- ViewModel: administra los estados y la lógica de presentación.
- Repository: centraliza el acceso a los servicios.
- Retrofit: permite la comunicación con las API REST.
- DataStore: permite almacenar localmente los datos de sesión.

### Arquitectura backend

El servicio Spring Boot utiliza una estructura organizada en capas:

- Controller: recepción y procesamiento de solicitudes HTTP.
- Repository: acceso a la base de datos.
- Entity: representación de las entidades persistentes.
- Config: configuración e inicialización de datos.

---

## 8. Tecnologías utilizadas

### Aplicación móvil

| Tecnología | Uso |
|---|---|
| Kotlin | Lenguaje de programación |
| Jetpack Compose | Desarrollo de interfaces |
| Material 3 | Componentes visuales |
| Navigation Compose | Navegación entre pantallas |
| MVVM | Arquitectura de la aplicación |
| StateFlow | Administración de estados |
| Coroutines | Operaciones asíncronas |
| Retrofit | Consumo de servicios REST |
| Gson | Procesamiento de JSON |
| DataStore Preferences | Persistencia de sesión |
| Coil | Carga de imágenes |
| Gradle | Compilación y dependencias |

### Backend

| Tecnología | Uso |
|---|---|
| Java 17 | Lenguaje de programación |
| Spring Boot | Desarrollo del servicio REST |
| Spring Web MVC | Controladores y solicitudes HTTP |
| Spring Data JPA | Persistencia de datos |
| Hibernate | Mapeo objeto-relacional |
| H2 Database | Base de datos |
| Maven | Gestión de dependencias |

### Pruebas y gestión

| Tecnología | Uso |
|---|---|
| JUnit 5 | Ejecución de pruebas unitarias |
| Kotest | Definición y validación de pruebas |
| MockK | Simulación de dependencias |
| Coroutines Test | Pruebas de operaciones asíncronas |
| JaCoCo | Medición de cobertura |
| Git | Control de versiones |
| GitHub | Repositorio de código |
| Trello | Organización de tareas |

---

## 9. Recursos nativos de Android

La aplicación incorpora funcionalidades propias del dispositivo:

### Vibración

Se utiliza el servicio de vibración de Android para proporcionar retroalimentación háptica ante errores de validación durante el registro.

### Selector de archivos

Permite seleccionar documentos o imágenes almacenados en el dispositivo para incorporarlos como material educativo en las actividades.

El prototipo no requiere acceso a la cámara, micrófono, ubicación, contactos ni información biométrica.

---

## 10. Integración con API externa

La aplicación integra Google Books API para consultar información pública sobre libros y recursos de lectura.

Endpoint utilizado:

```text
https://www.googleapis.com/books/v1/volumes
```

Esta integración permite complementar las actividades de Lectura con recursos bibliográficos.

La comunicación con la API se realiza mediante Retrofit y operaciones asíncronas con Kotlin Coroutines.

En caso de utilizar una clave de Google Books, esta debe configurarse localmente en el archivo `local.properties`:

```properties
GOOGLE_BOOKS_API_KEY=TU_API_KEY
```

No se deben publicar claves privadas en el repositorio.

---

## 11. Principales endpoints REST

### Autenticación

| Método | Endpoint | Descripción |
|---|---|---|
| POST | /api/auth/login | Inicio de sesión |
| POST | /api/auth/registro | Registro de usuarios |

### Actividades

| Método | Endpoint | Descripción |
|---|---|---|
| GET | /api/actividades | Consultar actividades |
| GET | /api/actividades/{id} | Consultar actividad |
| POST | /api/actividades | Crear actividad |
| PUT | /api/actividades/{id} | Actualizar actividad |
| DELETE | /api/actividades/{id} | Eliminar actividad |
| GET | /api/actividades/asignadas | Consultar actividades asignadas |
| PUT | /api/actividades/{id}/cerrar | Cerrar actividad |
| POST | /api/actividades/{id}/archivo | Subir material educativo |

### Preguntas

| Método | Endpoint | Descripción |
|---|---|---|
| GET | /api/actividades/{id}/preguntas | Consultar preguntas |
| POST | /api/actividades/{id}/preguntas | Crear pregunta |
| PUT | /api/preguntas/{id} | Actualizar pregunta |
| DELETE | /api/preguntas/{id} | Eliminar pregunta |
| GET | /api/actividades/{id}/preguntas-estudiante | Consultar preguntas para estudiantes |

### Resultados y evaluaciones

| Método | Endpoint | Descripción |
|---|---|---|
| POST | /api/resultados/entregar | Entregar actividad |
| GET | /api/resultados/estudiante/{usuarioId} | Consultar historial |
| GET | /api/resultados/{resultadoId}/detalle | Consultar resultado individual |
| GET | /api/resultados/actividad/{actividadId} | Consultar resultados de una actividad |
| GET | /api/resultados/actividad/{actividadId}/resumen | Consultar estadísticas |
| GET | /api/resultados/{resultadoId}/detalle-personal | Consultar respuestas |
| PUT | /api/evaluaciones/{resultadoId}/preguntas/{preguntaId} | Evaluar respuesta de desarrollo |

---

## 12. Requisitos de instalación

Para ejecutar el proyecto se requiere:

- Android Studio.
- JDK 17 o compatible con las herramientas de compilación.
- Android SDK 36.
- Emulador Android con API 28 o superior.
- Git.
- Conexión a Internet para descargar dependencias y consultar Google Books.
- Gradle Wrapper y Maven Wrapper incluidos en el proyecto.

---

## 13. Ejecución del proyecto

### Paso 1: obtener el proyecto

Descargar o clonar el repositorio y abrir su carpeta principal en Android Studio.

Esperar a que finalice la sincronización de Gradle.

### Paso 2: iniciar el backend

Desde PowerShell, ingresar a la carpeta del servicio:

```powershell
cd mpazneb-api
```

Ejecutar:

```powershell
.\mvnw.cmd spring-boot:run
```

En Linux o macOS:

```bash
./mvnw spring-boot:run
```

El servidor estará disponible en:

```text
http://localhost:8080
```

### Paso 3: iniciar la aplicación Android

1. Mantener el backend en ejecución.
2. Abrir el proyecto en Android Studio.
3. Seleccionar un emulador Android.
4. Ejecutar el módulo `app`.
5. Iniciar sesión con un usuario de demostración.

La aplicación utiliza la siguiente dirección para comunicarse con el backend desde el emulador:

```text
http://10.0.2.2:8080/
```

Para utilizar un dispositivo físico será necesario configurar una dirección del servidor accesible desde dicho dispositivo.

---

## 14. Usuarios de demostración

El componente `DataInitializer` genera automáticamente usuarios ficticios para facilitar las pruebas funcionales.

| Rol | Usuario | Contraseña | Curso |
|---|---|---|---|
| Administrador | admin | admin123 | No aplica |
| Docente | docente | docente123 | No aplica |
| Asistente | asistente | asist123 | No aplica |
| Estudiante | estudiante | estu123 | 1° A |
| Estudiante | estudiante1b | estu123 | 1° B |
| Estudiante | estudiante2a | estu123 | 2° A |
| Estudiante | estudiante3a | estu123 | 3° A |
| Estudiante | estudiante4a | estu123 | 4° A |

Estas credenciales son exclusivamente para el entorno académico de demostración.

### Actividad de demostración

Al iniciar el backend se genera una actividad inicial con las siguientes características:

- Nombre: Sumas y restas básicas.
- Módulo: Matemática.
- Curso: primero básico A.
- Estado inicial: disponible.
- Cantidad de preguntas: cinco.
- Cuatro preguntas de alternativa.
- Una pregunta de desarrollo.

Esta actividad permite demostrar el flujo de resolución, entrega, evaluación y consulta de resultados.

---

## 15. Pruebas unitarias

El proyecto incorpora pruebas unitarias para validar el comportamiento de los ViewModels y repositorios.

Las pruebas utilizan dependencias simuladas mediante MockK, permitiendo comprobar la lógica sin depender de un servidor activo.

### Componentes evaluados

- LoginViewModel.
- RegistroViewModel.
- ActividadViewModel.
- PreguntaViewModel.
- ResolverActividadViewModel.
- HistorialViewModel.
- ResultadosPersonalViewModel.
- Repositorios asociados.

### Casos de prueba

- Validación de campos obligatorios.
- Inicio de sesión.
- Registro de usuarios.
- Validación de curso y sección.
- Creación y cierre de actividades.
- Creación, edición y eliminación de preguntas.
- Resolución y entrega de actividades.
- Prevención de entregas duplicadas desde el ViewModel.
- Consulta del historial.
- Evaluación docente.
- Validación de puntajes.
- Manejo de errores HTTP.
- Manejo de errores de conexión.
- Cancelación de consultas simultáneas.

### Ejecutar pruebas unitarias

Desde la carpeta principal del proyecto:

```powershell
.\gradlew.bat testDebugUnitTest
```

En Linux o macOS:

```bash
./gradlew testDebugUnitTest
```

El informe de ejecución se encuentra en:

```text
app/build/reports/tests/testDebugUnitTest/index.html
```

---

## 16. Cobertura de código con JaCoCo

Durante el desarrollo se ampliaron progresivamente las pruebas unitarias para superar el requisito académico del 80 % de cobertura.

| Etapa | Cobertura general |
|---|---:|
| Medición inicial | 31 % |
| Pruebas de resultados docentes | 53 % |
| Pruebas de resolución de actividades | 66 % |
| Pruebas de historial | 75 % |
| Pruebas de actividades | 88 % |
| Pruebas de preguntas | 97 % |

### Resultado final

| Indicador | Resultado |
|---|---:|
| Cobertura mínima requerida | 80 % |
| Cobertura de instrucciones obtenida | 97 % |
| Diferencia sobre el requisito | 17 puntos porcentuales |
| Incremento respecto a la medición inicial | 66 puntos porcentuales |

El porcentaje corresponde al alcance de código configurado en el informe JaCoCo de Android. No representa la cobertura de la totalidad del sistema ni del backend Spring Boot.

### Generar informe

```powershell
.\gradlew.bat jacocoTestReport
```

### Abrir informe

```powershell
start .\app\build\reports\jacoco\jacocoTestReport\html\index.html
```

Ubicación:

```text
app/build/reports/jacoco/jacocoTestReport/html/index.html
```

---

## 17. Generación del APK firmado

El proyecto contempla la generación de un APK firmado para su distribución y evaluación académica.

Para generar un APK firmado desde Android Studio:

1. Seleccionar Build.
2. Seleccionar Generate Signed Bundle / APK.
3. Seleccionar APK.
4. Seleccionar o crear un almacén de claves.
5. Introducir las credenciales de firma.
6. Seleccionar la variante release.
7. Generar el APK.

El archivo APK permite instalar la aplicación en dispositivos Android compatibles.

Para utilizar las funcionalidades que dependen del backend, el dispositivo debe tener acceso al servidor Spring Boot.

Por seguridad, los archivos JKS y las contraseñas de firma deben mantenerse fuera del repositorio público.

---

## 18. Estructura del proyecto

```text
MPAZ-NEB/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   └── java/com/example/mpaz_neb/
│   │   │       ├── data/
│   │   │       │   ├── model/
│   │   │       │   └── remote/
│   │   │       ├── navigation/
│   │   │       ├── repository/
│   │   │       ├── sesion/
│   │   │       ├── ui/
│   │   │       └── viewmodels/
│   │   ├── test/
│   │   └── androidTest/
│   └── build.gradle.kts
├── mpazneb-api/
│   ├── src/main/
│   │   ├── java/com/mpazneb/mpazneb_api/
│   │   │   ├── config/
│   │   │   ├── controller/
│   │   │   ├── entity/
│   │   │   └── repository/
│   │   └── resources/
│   └── pom.xml
├── apk/
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

---

## 19. Metodología de desarrollo

El proyecto se desarrolló de manera incremental, organizando las funcionalidades en distintas etapas.

- Análisis de requerimientos.
- Diseño de interfaces.
- Implementación de arquitectura MVVM.
- Desarrollo del backend.
- Integración de servicios REST.
- Implementación de roles.
- Desarrollo de actividades pedagógicas.
- Implementación del sistema de evaluación.
- Pruebas unitarias.
- Medición y mejora de cobertura.
- Generación del APK firmado.
- Documentación del proyecto.

Git y GitHub permiten mantener el control de versiones del código, mientras que Trello se utiliza como herramienta de organización y seguimiento de tareas.

---

## 20. Seguridad y limitaciones

MPAZ NEB corresponde a un prototipo académico y no está destinado a un entorno productivo.

El sistema incorpora validaciones de credenciales, roles, estados de usuario y asignación de actividades.

Sin embargo, antes de utilizarlo con información real se requiere fortalecer los siguientes aspectos:

- Autenticación y autorización de endpoints.
- Protección de credenciales y sesiones.
- Comunicación mediante HTTPS.
- Validación de permisos desde el servidor.
- Protección de datos personales.
- Gestión segura de claves y archivos.
- Configuración de un backend accesible fuera del emulador.

Las credenciales y los datos incluidos corresponden exclusivamente a demostraciones académicas.

---

## 21. Conclusión

MPAZ NEB integra el desarrollo de aplicaciones móviles, servicios REST, persistencia de datos, recursos nativos, consumo de API externas y pruebas unitarias en una solución orientada al ámbito educativo.

El proyecto permite demostrar un flujo de aprendizaje que comprende la creación de actividades, su asignación a estudiantes, la resolución de ejercicios, la evaluación y la consulta de resultados.

La implementación de pruebas unitarias permitió alcanzar un 97 % de cobertura de instrucciones en el alcance configurado de JaCoCo, superando el requisito académico establecido.

---

## Autor

**Ítalo Pino**

Duoc UC — 2026

Desarrollo de Aplicaciones Móviles — DSY1105

Proyecto desarrollado con fines académicos.
