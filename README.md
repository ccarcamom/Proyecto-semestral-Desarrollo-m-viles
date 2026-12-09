<div align="center">
  <img src="docs/readme/banner.svg" alt="Master Martini · Aprende, crea, crece" width="100%" />
  <br />
  <img src="app/src/main/res/drawable/logo_v3.png" alt="Logo original de Master Martini" width="115" />

  # Master Martini

  **Aplicación Android educativa de recetas, cursos y técnicas de pastelería.**

  ![Android](https://img.shields.io/badge/Android-API%2024%2B-3DDC84?style=flat-square&logo=android&logoColor=white)
  ![Kotlin](https://img.shields.io/badge/Kotlin-Mobile-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
  ![Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
  ![MVVM](https://img.shields.io/badge/Arquitectura-MVVM-00574F?style=flat-square)

  [Descripción](#descripción) · [Tecnologías](#tecnologías) · [Capturas](#capturas) · [Arquitectura](#arquitectura) · [Ejecución](#ejecución) · [Pruebas](#pruebas-automatizadas)
</div>

---

## Descripción

Master Martini es una aplicación Android desarrollada como proyecto semestral. Consume los microservicios Spring Boot del proyecto a través de un **API Gateway** y presenta contenido real de recetas, cursos y lecciones.

La app incluye autenticación con JWT, almacenamiento seguro del token, listado paginado de recetas, detalle de recetas y un **panel de administración** para crear contenido.

## Capturas

<div align="center">
  <img src="docs/readme/vista-previa.png" alt="Maqueta ilustrativa de seis pantallas de Master Martini" width="100%" />
</div>

> Vista previa ilustrativa generada a partir de las pantallas reales, con recetas y cursos de ejemplo. No representa una ejecución con el backend conectado ni confirma funciones adicionales como favoritos o inscripción. Las capturas originales tomadas sin conexión están disponibles abajo.

<details>
<summary><b>Ver las siete capturas originales (backend desconectado)</b></summary>
<br/>
<table>
<tr><th>Inicio</th><th>Explorar · carga</th><th>Explorar · reintento</th></tr>
<tr><td align="center"><img src="docs/readme/inicio.png" alt="Inicio" width="210"/></td><td align="center"><img src="docs/readme/explorar-carga.png" alt="Explorar · carga" width="210"/></td><td align="center"><img src="docs/readme/explorar-error.png" alt="Explorar · reintento" width="210"/></td></tr>
<tr><th>Filtro de recetas</th><th>Filtro de cursos</th></tr>
<tr><td align="center"><img src="docs/readme/recetas.png" alt="Filtro de recetas" width="210"/></td><td align="center"><img src="docs/readme/cursos.png" alt="Filtro de cursos" width="210"/></td></tr>
<tr><th>Contacto</th><th>Perfil de invitado</th></tr>
<tr><td align="center"><img src="docs/readme/contacto.png" alt="Contacto" width="210"/></td><td align="center"><img src="docs/readme/perfil.png" alt="Perfil de invitado" width="210"/></td></tr>
</table>
</details>

---

## Tecnologías

<div align="center">
  <img src="docs/readme/tecnologias.png" alt="Presentación ilustrativa del stack tecnológico" width="100%" />
</div>

> Gráfico ilustrativo: la versión de pruebas utilizada es JUnit 4, como se detalla en la tabla. Los símbolos del gráfico no son necesariamente los logotipos oficiales.

| Área | Librerías y componentes |
| :--- | :--- |
| Interfaz | Jetpack Compose, Material 3, Navigation Compose, Android SDK 36 |
| Red | Retrofit 2.11, Gson, OkHttp 4.12 |
| Persistencia y seguridad | DataStore Preferences, Android Keystore, AES/GCM, JWT |
| Multimedia | Coil Compose, android-youtube-player 13.0.0 |
| Pruebas | JUnit 4, MockK, Kotest Assertions, kotlinx-coroutines-test, Compose UI Test |
| Construcción | Gradle con Kotlin DSL |

## Funcionalidades

- Registro e inicio de sesión con JWT.
- Exploración del catálogo como invitado; el inicio de sesión es opcional para recetas y cursos.
- Restauración de sesión y cierre de sesión.
- Inicio con accesos directos a recetas y cursos.
- Inicio con recetas y cursos publicados obtenidos desde sus microservicios.
- Exploración y búsqueda de recetas contra el microservicio de recetas.
- Filtros por recetas o cursos y por categoría.
- Paginación con carga incremental de recetas y cursos.
- Detalle de receta con ingredientes, preparación e insumos.
- Cursos publicados, detalle, objetivos y lecciones obtenidos desde `ms-cursos`.
- Reproducción de los videos reales configurados en cada lección.
- Formulario de contacto conectado con `ms-contacto`.
- **Perfil de usuario** con datos de la cuenta y del negocio, edición del nombre y foto de perfil elegida desde la galería.
- El formulario de contacto solo solicita correo, teléfono y descripción; los datos del negocio se toman del perfil registrado.
- Navegación implementada con Navigation Compose.
- **Panel de administración** para crear, editar y eliminar recetas y cursos, gestionar lecciones, categorías y consultas de contacto.

## Datos de demostración

Puedes descargar y ejecutar en MySQL Workbench el script con cuatro recetas y cuatro cursos publicados. Incluye ingredientes, pasos, objetivos, lecciones y enlaces reales de video; las imágenes quedan vacías para agregarlas posteriormente desde el panel.

[Descargar `inserts_master_martini.txt`](docs/inserts_master_martini.txt)

## Arquitectura

```mermaid
flowchart TD
    A[Android · Jetpack Compose] --> B[ViewModels · MVVM]
    B --> C[Repositorios · Retrofit]
    C --> G[API Gateway :8083]
    G --> R[Recetas :8090]
    G --> U[Cursos :8091]
    G --> T[Contacto :8092]
    G --> H[Auth :8094]
    R --> DB[(MySQL)]
    U --> DB
    T --> DB
    H --> DB
```


La app mantiene el patrón **MVVM** con separación por capas:

```text
ui/          → Pantallas Compose y ViewModels
domain/      → Interfaces de repositorio y excepciones de dominio
data/        → DTOs, Retrofit, DataStore e implementaciones de repositorio
model/       → Modelos de presentación
di/          → Inyección manual de dependencias (AppContainer)
```

Reglas del proyecto:

- Los DTOs viven en `data/dto`.
- Retrofit y DataStore nunca se usan directamente desde `ui`.
- El mapeo DTO → modelo es privado dentro de cada repositorio.

## Conexión con el backend

Toda la app consume únicamente el **API Gateway**:

```text
http://10.0.2.2:8083/     (emulador Android)
```

| Microservicio | Puerto local | Ruta en el Gateway |
|---|---|---|
| `ms-recetas` | 8090 | `/api/v1/recipes/**`, `/api/v1/admin/recipes/**` |
| `ms-cursos` | 8091 | `/api/cursos/**`, `/api/categorias/**`, `/api/v1/admin/cursos/**` |
| `ms-contacto` | 8092 | `/api/contacto/**`, `/api/consultas/**` |
| `ms-auth` | 8094 | `/api/auth/**`, `/imagenes/perfiles/**` |
| `api_gateway` | 8083 | Punto único de entrada |

> `10.0.2.2` solo funciona en el emulador. En un teléfono físico hay que usar la IP LAN del PC y agregarla a `network_security_config.xml`.

## Panel de administración

### Acceso restringido

El panel está restringido a cuentas con rol `ADMIN`. Configura las credenciales de demostración de forma privada.

La validación se hace en dos niveles:

1. **Frontend:** el botón `Panel admin` solo aparece si el usuario autenticado tiene rol `ADMIN`.
2. **Backend:** el Gateway exige `ROLE_ADMIN` en `/api/v1/admin/**` y en las escrituras de cursos y categorías.

Si un usuario normal inicia sesión, no ve ninguna entrada al panel. Si intenta llamar a los endpoints protegidos, recibe `403 Forbidden`.

### Qué permite hacer

**Recetas** (microservicio `ms-recetas`):

- Listar todas las recetas, incluidas las no publicadas.
- Crear una receta con título, descripción, categoría, duración, rendimiento, video, una imagen seleccionada desde la galería, ingredientes y pasos.
- Editar todos los datos de una receta y reemplazar opcionalmente su imagen.
- Decidir si se publica de inmediato.
- Eliminar recetas con confirmación.

**Cursos** (microservicio `ms-cursos`):

- Listar todos los cursos, incluidos los borradores.
- Crear un curso con título, descripción, categoría, una imagen seleccionada desde la galería y objetivos de aprendizaje.
- Editar título, descripción, categoría, imagen, objetivos y estado de publicación.
- Publicar u ocultar un curso.
- Agregar lecciones con título, descripción, orden, URL de video y duración.
- Eliminar cursos y sus lecciones con confirmación.

### Endpoints utilizados por el panel

```text
GET    /api/v1/admin/recipes              Listar todas las recetas
POST   /api/v1/admin/recipes              Crear receta
GET    /api/v1/admin/recipes/{id}         Obtener receta para edición
PUT    /api/v1/admin/recipes/{id}         Editar receta
POST   /api/v1/admin/recipes/{id}/image   Subir imagen desde la galería
DELETE /api/v1/admin/recipes/{id}         Eliminar receta
GET    /api/v1/recipes/categorias         Categorías de recetas

GET    /api/v1/admin/cursos               Listar todos los cursos (incluye borradores)
POST   /api/cursos                        Crear curso
PUT    /api/cursos/{id}                   Editar curso
POST   /api/cursos/{id}/image             Subir imagen del curso desde la galería
PATCH  /api/cursos/{id}/publicacion       Publicar u ocultar curso
DELETE /api/cursos/{id}                   Eliminar curso
POST   /api/cursos/{cursoId}/lecciones    Agregar lección
GET    /api/categorias                    Categorías de cursos

GET    /api/cursos                        Cursos publicados
GET    /api/cursos/{id}                   Detalle, objetivos y lecciones
POST   /api/contacto                      Enviar formulario de contacto
```

### Almacenamiento de imágenes

Las imágenes se envían como `multipart/form-data` y se guardan directamente en MySQL:

- `ms_recetas.imagenes_receta` (receta_id, nombre, tipo de contenido y `datos` en `LONGBLOB`).
- `ms_cursos.imagenes_curso` (curso_id, nombre, tipo de contenido y `datos` en `LONGBLOB`).
- `ms_auth.imagenes_perfil` (usuario_id, nombre, tipo de contenido y `datos` en `LONGBLOB`).

La columna `imagen_url` solo conserva la ruta lógica `/imagenes/recetas/{id}`, `/imagenes/cursos/{id}` o `/imagenes/perfiles/{usuarioId}`. El Gateway resuelve esas rutas leyendo el binario desde la base de datos, por lo que no se usan carpetas de archivos en disco.

### Perfil de usuario

Desde la pestaña **Perfil** de la barra inferior, un usuario autenticado puede:

- Ver su nombre, correo y rol.
- Consultar y editar el nombre del negocio, el tipo de negocio y el tamaño.
- Cambiar la foto de perfil seleccionándola desde la galería del dispositivo.

Los usuarios invitados ven un acceso directo para iniciar sesión. Los datos del negocio capturados en el registro son opcionales y se pueden completar después desde el perfil. El formulario de contacto los reutiliza automáticamente y solo pide correo, teléfono y descripción.

```text
PUT    /api/auth/perfil                   Actualizar nombre y datos del negocio
POST   /api/auth/perfil/foto              Subir foto de perfil (multipart)
GET    /imagenes/perfiles/{usuarioId}     Obtener la foto de perfil
```

### Categorías iniciales

Las bases de datos se crean con Liquibase. Para que los formularios tengan opciones desde el primer arranque, se insertan categorías iniciales:

```text
Recetas:  Cócteles · Postres · Repostería · Técnicas básicas
Cursos:   Coctelería · Repostería · Barismo · Técnicas básicas
```

Si se eliminan todas las categorías de un microservicio, el formulario correspondiente muestra un aviso y no permite guardar hasta que exista al menos una.

### Archivos del panel

```text
data/dto/admin/                 DTOs de creación de recetas y cursos
data/remote/AdminApi.kt         Endpoints administrativos con Retrofit
data/repository/AdminRepositoryImpl.kt
domain/repository/AdminRepository.kt
model/admin/AdminModels.kt
ui/viewmodel/admin/AdminViewModel.kt
ui/screens/admin/AdminScreen.kt
ui/screens/admin/AdminRecipeForm.kt
ui/screens/admin/AdminCourseForm.kt
ui/screens/admin/AdminLessonDialog.kt
ui/screens/admin/AdminFormComponents.kt
```

## Privacidad y almacenamiento

- El token JWT se guarda cifrado con **AES/GCM** en DataStore Preferences; la clave permanece en **Android Keystore**.
- El token se envía automáticamente como `Authorization: Bearer` mediante un interceptor de OkHttp.
- Si el backend responde `401`, la sesión se limpia y la app vuelve al inicio como invitado.
- No se almacenan imágenes del dispositivo ni datos sensibles adicionales; la foto de perfil se envía al backend y se sirve desde `ms-auth`.

## Permisos

Solo se declara `INTERNET`, necesario para consumir el Gateway y reproducir videos de YouTube. La selección de imágenes usa el selector de fotos del sistema, por lo que no requiere acceso general al almacenamiento.

## Estructura principal

```text
app/src/main/java/com/example/proyecto_semestral/
├── data/
│   ├── dto/            # DTOs de auth, recetas y administración
│   ├── local/          # AuthTokenStore con DataStore
│   ├── remote/         # Retrofit, interceptor y APIs
│   └── repository/     # Implementaciones de repositorio
├── domain/repository/  # Contratos de repositorio
├── model/              # Modelos de auth, recetas, admin y contenido
├── di/                 # AppContainer
├── navigation/         # NavHost y rutas con Navigation Compose
├── ui/
│   ├── components/     # Componentes reutilizables
│   ├── screens/        # Auth, inicio, exploración, recetas, cursos, videos, perfil y admin
│   ├── viewmodel/      # ViewModels por feature
│   └── theme/          # Colores, tipografías y formas
└── MainActivity.kt     # Punto de entrada
```

## Requisitos

- Android Studio.
- JDK 11 o superior.
- Android SDK 36.
- Dispositivo o emulador con Android 7.0 (API 24) o superior.
- Los microservicios y el API Gateway en ejecución.

## Ejecución

1. Levanta `ms-auth`, `ms-recetas`, `ms-cursos`, `ms-contacto` y `api_gateway`.
2. Abre el proyecto en Android Studio.
3. Espera a que Gradle sincronice las dependencias.
4. Selecciona un dispositivo o emulador.
5. Ejecuta el módulo `app`.

Para compilar desde Windows:

```powershell
.\gradlew.bat :app:assembleDebug
```

## Pruebas automatizadas

Se agregaron **20 pruebas**, cinco por cada categoría de la pauta. Cada prueba incluye un comentario en español que explica qué verifica.

| Categoría | Archivo | Casos cubiertos |
|---|---|---|
| Lógica de negocio | `app/src/test/java/com/example/proyecto_semestral/business/RecipeListBusinessTest.kt` | Catálogo vacío, resultados con paginación, error de dominio, acumulación de páginas y reintento con filtros. |
| Mocks con MockK | `app/src/test/java/com/example/proyecto_semestral/mocks/ContactRepositoryMockTest.kt` | Normalización de datos, campos opcionales, HTTP 400, HTTP 500 y fallo de conexión. |
| Corrutinas | `app/src/test/java/com/example/proyecto_semestral/coroutines/ContactCoroutinesTest.kt` | Espera con tiempo virtual, secuencia de StateFlow, segundo envío durante una operación, fallo suspendido y reintento tras error inesperado. |
| UI con Compose | `app/src/androidTest/java/com/example/proyecto_semestral/ui/FormComponentsTest.kt` | Etiqueta y estado del botón, clic habilitado, clic deshabilitado, apertura del selector y selección con cierre del menú. |

### Herramientas y aislamiento

- **JUnit 4** ejecuta las pruebas; **Kotest Assertions** aporta las aserciones locales y **MockK** simula los repositorios y la API.
- **kotlinx-coroutines-test** controla las corrutinas sin esperas reales. `MainDispatcherRule` sustituye `Dispatchers.Main` y lo restaura tras cada prueba.
- Las pruebas de Compose usan **androidx.compose.ui:ui-test-junit4**, compatible con el runner AndroidJUnitRunner del proyecto. La referencia a JUnit 5 en la pauta no corresponde al runner de este artefacto.
- Las 15 pruebas locales corren en la JVM. Las cinco pruebas de UI son instrumentadas y requieren un emulador o dispositivo Android conectado.
- Ninguna de estas 20 pruebas necesita los microservicios ni una conexión al backend. Se conservan las dos pruebas de ejemplo originales, por lo que la suite completa contiene 22 pruebas.

### Buenas prácticas aplicadas

- Los componentes bajo prueba se localizan con `onNodeWithTag`: el botón recibe `Modifier.testTag`, y `SelectionField` admite un `testTag` opcional para el campo y etiquetas derivadas para sus opciones. Los textos se comprueban como contenido, no como identificadores.
- Las esperas asíncronas usan `runTest`, `runCurrent`, `advanceTimeBy` y `advanceUntilIdle`, sin `Thread.sleep()`.
- Cada prueba tiene un nombre descriptivo y un comentario que explica su objetivo.
- Los mocks y los estados se crean por prueba; las respuestas son controladas y no requieren red. Compose sincroniza las interacciones y `runOnIdle` permite comprobar los callbacks.
- Se separan las pruebas locales en `src/test` y las instrumentadas en `src/androidTest`.

### Ejecutar desde PowerShell

```powershell
# Pruebas locales: las 15 nuevas y la prueba de ejemplo existente.
.\gradlew.bat :app:testDebugUnitTest

# Pruebas de UI: las 5 nuevas y la prueba instrumentada de ejemplo existente.
.\gradlew.bat :app:connectedDebugAndroidTest

# Compilar las pruebas instrumentadas sin ejecutarlas en un dispositivo.
.\gradlew.bat :app:assembleDebugAndroidTest
```

Reportes HTML:

- Locales: `app/build/reports/tests/testDebugUnitTest/index.html`.
- Instrumentadas: `app/build/reports/androidTests/connected/debug/index.html`.

## Proyecto académico

Desarrollado como parte del proyecto semestral de Desarrollo de Aplicaciones Móviles.

---

<div align="center"><b>Master Martini · Aprende, crea y crece.</b></div>
