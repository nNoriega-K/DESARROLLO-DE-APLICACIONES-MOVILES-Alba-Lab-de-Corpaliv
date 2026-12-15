<<<<<<< HEAD
# CORPALIV

Aplicación móvil Android desarrollada para la asignatura **DSY1105 Desarrollo de Aplicaciones Móviles**, en el contexto de CORPALIV y su Red Sociolaboral Alba Lab.

El proyecto presenta información institucional, productos y servicios, y un flujo de donaciones simuladas. Integra formularios validados, navegación, almacenamiento local, cámara, galería y animaciones mediante Kotlin y Jetpack Compose.

## Integrantes

- Benjamín Mora.
- Eydan Pérez.

## Funcionalidades implementadas

- Navegación mediante menú lateral entre Inicio, Nosotros, Productos, Donaciones, Historial y Notas.
- Pantallas informativas de CORPALIV y ejemplos de productos y servicios de Alba Lab.
- Formulario de donaciones con nombre, correo, comuna, monto, fecha, datos de tarjeta de prueba y aceptación de términos.
- Validaciones de campos obligatorios, formato de correo, comuna, rango del monto, fecha, número de tarjeta, vencimiento y CVV.
- Búsqueda de comunas con sugerencias que ignoran mayúsculas y tildes.
- Mensajes e iconos de error, indicador de procesamiento y confirmación del registro.
- Persistencia local de donaciones e historial con cantidad, total y eliminación de registros.
- Notas con título y contenido, validación, almacenamiento local, búsqueda y eliminación con confirmación.
- Foto de perfil seleccionada desde la galería o capturada con la cámara, conservada en almacenamiento interno.
- Gestión del permiso de cámara y uso de FileProvider para compartir el destino temporal de la captura.
- Adaptación del contenido al ancho disponible, con una o dos columnas en el formulario de donaciones.
- Transiciones entre pantallas, animaciones del menú y retroalimentación al presionar botones.

Las donaciones son una **simulación académica**: no se realizan cobros ni se envían comprobantes por correo. El número de tarjeta, el vencimiento y el CVV no se guardan en la tabla de donaciones. Se deben utilizar datos de prueba ficticios.

## Tecnologías

| Tecnología | Uso |
|---|---|
| Kotlin | Lenguaje de programación |
| Jetpack Compose y Material 3 | Interfaz y componentes visuales |
| ViewModel y StateFlow | Gestión del estado y actualización de la interfaz |
| Corrutinas | Operaciones asíncronas |
| Room y SQLite | Persistencia de donaciones y notas |
| KSP | Generación del código de Room |
| Activity Result API | Cámara, selector de imágenes y permisos |
| FileProvider | Acceso al archivo temporal de la cámara |
| Gradle | Configuración y compilación |

## Organización del código

El paquete principal se encuentra en `app/src/main/java/com/example/miapp`.

| Ubicación | Responsabilidad |
|---|---|
| `MainActivity.kt` | Entrada de la aplicación y carga de Compose |
| `ui/App.kt` y `ui/Pantalla.kt` | Navegación y pantallas disponibles |
| `ui/screens` | Pantallas de la aplicación |
| `ui/components` | Campos, menú, foto de perfil y componentes reutilizables |
| `ui/theme` | Colores y tipografía |
| `viewmodel` | Estados, acciones y validadores |
| `data/model` | Formularios, errores y entidades |
| `data/repository` | Acceso y preparación de datos |
| `data/local` | Room, DAO, migraciones y catálogo de comunas |
| `util` | Formatos de fechas y montos |

La aplicación sigue una organización MVVM. Las pantallas observan el estado de los ViewModels, los validadores aplican las reglas y los repositorios acceden al almacenamiento. Room conserva donaciones y notas en `miapp.db`; la foto de perfil se guarda como archivo interno.

## Requisitos para ejecutar

- Android Studio compatible con la configuración Kotlin, Compose y Gradle del proyecto.
- Android SDK Platform 36 instalado desde SDK Manager.
- JDK de Gradle compatible con los plugins del proyecto, configurado en Android Studio.
- Emulador o dispositivo Android con API 24 o superior.
- Conexión a internet para descargar Gradle y las dependencias durante la primera sincronización.
- Para probar la captura, un dispositivo o emulador con cámara configurada y una aplicación capaz de atenderla.

La configuración utiliza Gradle 8.13, Android Gradle Plugin 8.12.3, Kotlin 2.0.21 y Room 2.6.1. El SDK mínimo es 24 y los SDK de compilación y destino son 36.
=======
# CORPALIV – App Alba Lab

Aplicación móvil Android para **CORPALIV** y su Red Sociolaboral **Alba Lab**, desarrollada en la asignatura **DSY1105 Desarrollo de Aplicaciones Móviles** (Duoc UC).

La app muestra información de la organización, el catálogo de productos de Alba Lab con carrito de compras, donaciones con historial, notas personales y el perfil del usuario. Se conecta a un **backend propio de microservicios** (Spring Boot, JWT y Docker) y consume una **API externa** de tipo de cambio.

> La compra del carrito y las donaciones son una **simulación académica**: no se realizan cobros y no se guardan datos de tarjeta.

## Integrantes

- Benjamín Mora
- Eydan Pérez

## Funcionalidades

**Cuenta de usuario**
- Registro e inicio de sesión con JWT. La sesión se mantiene al cerrar la app y se cierra sola cuando el token vence (1 hora).
- **Recuperar contraseña**: código de 6 dígitos enviado por correo, que vence en 10 minutos, sirve una sola vez y se bloquea tras 5 intentos fallidos.
- **Mi perfil**: foto (cámara o galería), nombre, teléfono y cambio de contraseña.
- Dos roles: **USER** (usuario) y **ADMIN** (administrador). Solo el administrador ve la pantalla "Administrar productos".

**Pantallas**

| Pantalla | Qué hace | Pide sesión |
|---|---|---|
| Inicio | Presentación de CORPALIV y Alba Lab | No |
| Nosotros | Información institucional | No |
| Productos | Catálogo descargado de `producto-service`, con opciones (por ejemplo, aroma) y cantidad | Sí |
| Carrito | Cantidades, total y compra simulada. Muestra el total en dólares y euros (API externa) | No |
| Donaciones | Formulario de donación con comuna, monto, fecha y tarjeta de prueba. Muestra el monto en dólares y euros (API externa) | Sí |
| Historial | Donaciones del usuario: ver, editar y eliminar (`donacion-service`) | Sí |
| Notas | Notas guardadas en el teléfono con Room: crear, buscar y eliminar | No |
| Mi perfil | Foto, datos personales y contraseña (`auth-service`) | Sí |
| Administrar productos | Crear, editar y eliminar productos (solo ADMIN) | Sí |
| Iniciar sesión / Recuperar contraseña | Login, registro y "¿Olvidaste tu contraseña?" (`recuperacion-service`) | — |

**Calidad de la interfaz**
- Formularios con ícono y mensaje de error en cada campo. Las reglas están en clases validadoras separadas de la interfaz (`DonacionValidator`, `NotaValidator`, `ProductoValidator`, `PerfilValidator` y `RecuperarClaveValidator`).
- Animaciones: transición entre pantallas, entre los pasos de la recuperación de contraseña, en el menú lateral y al presionar los botones.
- Diseño adaptable: una o dos columnas según el ancho de la pantalla.

**Recursos nativos del teléfono**
- **Cámara**: tomar la foto de perfil, con permiso en tiempo de ejecución y `FileProvider`.
- **Galería**: elegir la foto de perfil desde las imágenes del teléfono.

## Arquitectura

```
                         ┌──────────────────────────── Backend (Docker) ────────────────────────────┐
App Android  ──JWT──►  api-gateway :9090 ──► auth-service          :9094  /auth/**          bd_users
(Kotlin, Compose,      (valida el JWT)   ├─► producto-service      :9093  /productos/**     bd_alba_producto
 MVVM, Retrofit)                         ├─► donacion-service      :9095  /donaciones/**    bd_alba_donacion
     │                                   └─► recuperacion-service  :9096  /recuperacion/**  bd_alba_recuperacion
     │                                              │   ├──► auth-service (rutas internas)
     │                                              │   └──► Mailpit :1025 (correo de prueba, bandeja en :8025)
     └──sin token──► ExchangeRate-API (open.er-api.com)   API externa
```

- **App**: MVVM. Las pantallas (Compose) observan el estado de los ViewModels (`StateFlow`), los validadores aplican las reglas y los repositorios acceden a Room, a los archivos o a la red (Retrofit).
- **Backend**: un microservicio por responsabilidad, cada uno con su base de datos MySQL. Todo entra por el `api-gateway`.

### Almacenamiento local y externo

| Dónde | Qué guarda | Por qué ahí |
|---|---|---|
| Room (`corpaliv.db`) | Notas | Son personales y del teléfono; funcionan sin internet |
| SharedPreferences | Token, correo y rol de la sesión | Para no pedir login cada vez que se abre la app |
| Archivo interno | Foto de perfil | Es una imagen del teléfono |
| MySQL (microservicios) | Usuarios, productos, donaciones y códigos de recuperación | Son datos compartidos que debe ver el servidor o el administrador |

## Tecnologías

| App Android | Backend |
|---|---|
| Kotlin 2.0, Jetpack Compose y Material 3 | Java 21 y Spring Boot 4 |
| ViewModel, StateFlow y corrutinas | Spring Cloud Gateway y Spring Security (JWT) |
| Room y KSP | Spring Data JPA, MySQL y Liquibase |
| Retrofit, OkHttp y Gson | Spring Mail y Mailpit |
| Activity Result API y FileProvider | Swagger (springdoc-openapi) |
| JUnit, MockK, coroutines-test y JaCoCo | JUnit 5 y Mockito, Postman |
| Gradle 8.13 y AGP 8.12.3 (SDK mínimo 24, destino 36) | Docker y Docker Compose |

## Estructura del repositorio

```
CorpalivApp/                        App Android (abrir esta carpeta en Android Studio)
└── app/src/
    ├── main/java/com/example/corpaliv/
    │   ├── MainActivity.kt
    │   ├── ui/                     Navegación, pantallas (screens), componentes y tema
    │   ├── viewmodel/              ViewModels y validadores
    │   ├── data/model/             Formularios, errores y modelos
    │   ├── data/local/             Room, sesión y catálogo de comunas
    │   ├── data/remote/            Retrofit: clientes de los microservicios y de la API externa
    │   ├── data/repository/        Repositorios
    │   └── util/                   Formatos de fechas y montos
    └── test/java/com/example/corpaliv/   Pruebas unitarias
backend/                            Microservicios (ver backend/README.md)
├── api-gateway/  auth-service/  producto-service/  donacion-service/  recuperacion-service/
├── docker-compose.yml  build-all.bat  clean-all.bat  actualizar-maven.bat
└── postman/                        Colección (40 requests) y environment
```

## Endpoints

### Propios (siempre por el gateway: `http://localhost:9090`)

Desde el emulador Android la dirección es `http://10.0.2.2:9090`.

| Servicio | Método | Ruta | Token | Qué hace |
|---|---|---|---|---|
| auth | POST | `/auth/register` | No | Crear cuenta (rol USER) |
| auth | POST | `/auth/login` | No | Iniciar sesión: entrega el JWT y el rol |
| auth | GET | `/auth/perfil` | Sí | Ver mi perfil (correo, nombre, teléfono y rol) |
| auth | PUT | `/auth/perfil` | Sí | Modificar nombre y teléfono |
| auth | PUT | `/auth/perfil/clave` | Sí | Cambiar contraseña (pide la actual) |
| recuperacion | POST | `/recuperacion/solicitar` | No | Enviar el código de recuperación al correo |
| recuperacion | POST | `/recuperacion/restablecer` | No | Código + contraseña nueva |
| producto | GET | `/productos` | Sí | Catálogo completo |
| producto | GET | `/productos/{id}` | Sí | Un producto |
| producto | POST | `/productos` | ADMIN | Crear producto |
| producto | PUT | `/productos/{id}` | ADMIN | Actualizar producto |
| producto | DELETE | `/productos/{id}` | ADMIN | Eliminar producto |
| donacion | POST | `/donaciones` | Sí | Registrar una donación |
| donacion | GET | `/donaciones` | Sí | Mis donaciones (las más nuevas primero) |
| donacion | GET | `/donaciones/{id}` | Sí | Una donación mía |
| donacion | PUT | `/donaciones/{id}` | Sí | Editar una donación mía |
| donacion | DELETE | `/donaciones/{id}` | Sí | Eliminar una donación mía |

Respuestas de error: **400** datos inválidos (con el detalle del campo), **401** sin token o token vencido, **403** sin permiso (por ejemplo, un USER que intenta crear un producto), **404** no existe y **503** servicio no disponible.

`auth-service` también tiene dos rutas internas (`/interno/usuarios/existe` y `/interno/usuarios/clave`), que solo usa `recuperacion-service`. No pasan por el gateway y piden una clave compartida, así que la app no puede llamarlas.

El detalle de cada endpoint, con ejemplos de body y reglas de validación, está en Swagger y en [`backend/README.md`](backend/README.md).

### Externos

| API | Método | URL | Uso en la app |
|---|---|---|---|
| [ExchangeRate-API](https://www.exchangerate-api.com) (acceso abierto, sin clave) | GET | `https://open.er-api.com/v6/latest/CLP` | Muestra el equivalente en dólares (USD) y euros (EUR) del total del carrito y del monto de la donación |

- Se consume con Retrofit en un cliente separado (`RetrofitService.tipoCambio`), directo a internet y **sin enviar el JWT**: el token de los microservicios nunca sale hacia un tercero.
- No interfiere con los microservicios ni con los datos locales: si la API falla, la app sigue funcionando y solo no muestra la equivalencia.
- Condiciones del servicio: mostrar "Tasas por ExchangeRate-API" (la app lo muestra bajo cada equivalencia) y no consultar más de una vez por hora (la app guarda la respuesta 1 hora en memoria).

## Instrucciones de ejecución

### Requisitos

- **Docker Desktop** encendido.
- **MySQL** en el PC: puerto 3306, usuario `root` sin contraseña (por ejemplo, el de XAMPP o Laragon). Las bases de datos se crean solas.
- **JDK 21**, para compilar los microservicios. Maven no hace falta: cada servicio trae `mvnw`.
- **Android Studio** con Android SDK Platform 36 y un emulador o teléfono con Android 7.0 (API 24) o superior.
- Conexión a internet la primera vez, para descargar las dependencias y las imágenes de Docker.

### 1. Levantar el backend

En una terminal, desde la carpeta `backend`:

```bat
build-all.bat
docker compose up -d --build
```

- `build-all.bat` compila los 5 proyectos (gateway y 4 microservicios) y revisa que cada `.jar` haya quedado bien.
- `docker compose up` levanta los servicios y **Mailpit**, el buzón de correo de prueba.
- Para comprobarlo, abre http://localhost:9090/swagger-ui.html: deben aparecer los 4 servicios en **Select a definition**.

Para apagarlo: `docker compose down`.

### 2. Ejecutar la app

1. En Android Studio: **File > Open** y elige la carpeta **`CorpalivApp`**.
2. Espera a que termine **Gradle Sync**.
3. Elige un emulador y presiona **Run**.

La app usa `http://10.0.2.2:9090`, que en el emulador apunta al PC. **En un teléfono real**:
1. Cambia `URL_GATEWAY` en `data/remote/RetrofitService.kt` por la IP del PC, por ejemplo `http://192.168.1.20:9090/`.
2. Agrega esa IP en `res/xml/network_security_config.xml`.
3. El teléfono y el PC deben estar en la misma red Wi-Fi.

### 3. Probar

| Qué | Cómo |
|---|---|
| Cuenta de administrador | `admin@albalab.cl` / `admin123` (se crea sola al iniciar `auth-service`) |
| Cuenta de usuario | Créala desde la app en "¿No tienes cuenta? Créala aquí" |
| Recuperar contraseña | En el login: "¿Olvidaste tu contraseña?". El correo con el código llega a **http://localhost:8025** (Mailpit) |
| Documentación de la API | **http://localhost:9090/swagger-ui.html** (un solo Swagger para los 4 servicios) |
| Postman | Importa los dos archivos de `backend/postman/`, elige el environment **CORPALIV Local** y ejecuta la colección completa |

### Problemas frecuentes

| Problema | Solución |
|---|---|
| "No se pudo conectar con el servidor" | Revisa que Docker esté encendido (`docker compose ps`) y que MySQL esté corriendo |
| Un contenedor se cae al iniciar | Mira el motivo con `docker compose logs nombre-del-servicio`. Casi siempre es que MySQL está apagado |
| `build-all.bat` falla | Borra la carpeta `%USERPROFILE%\.m2\repository`, vuelve a ejecutarlo y usa una ruta sin espacios, por ejemplo `C:\proyectos\` |
| No llega el correo de recuperación | Revisa http://localhost:8025. Si Mailpit está apagado, el código queda en `docker compose logs recuperacion-service` |
| "Tu sesión expiró" | El token dura 1 hora: vuelve a iniciar sesión |

## Pruebas unitarias y cobertura (JaCoCo)

**App** (`CorpalivApp/app/src/test/java/com/example/corpaliv`): JUnit, MockK y kotlinx-coroutines-test. Prueban los validadores, los ViewModels (sesión, perfil, recuperación de contraseña e historial), el carrito, la lectura del JSON y el tipo de cambio.

Desde la carpeta `CorpalivApp`:

| Comando | Qué hace |
|---|---|
| `gradlew testDebugUnitTest` | Ejecuta las pruebas unitarias |
| `gradlew reporteCobertura` | Ejecuta las pruebas y genera el reporte de cobertura en `app/build/reports/jacoco/reporteCobertura/html/index.html` |
| `gradlew verificarCobertura` | Falla si la cobertura de líneas de la lógica es menor al 80% |

En Android Studio también se encuentran en el panel **Gradle** > `app` > `Tasks` > `verification`.

Se mide la lógica: ViewModels, validadores, repositorios, clientes de las API y utilidades. No se mide (ver `exclusionesCobertura` en `app/build.gradle.kts`):
- el código generado por Android, Room y Compose;
- la interfaz en Compose (`ui/**` y `MainActivity`), que se prueba en el dispositivo;
- la infraestructura de Android (Room y SharedPreferences);
- la configuración de Retrofit y los DTO, que no tienen lógica.

**Backend**: `recuperacion-service` tiene pruebas con JUnit 5 y Mockito (`RecuperacionServiceTest`). La colección de Postman tiene 40 requests con pruebas automáticas (CRUD, seguridad, perfil y recuperación de contraseña).

## Seguridad

- JWT firmado con HS256. Lo valida el gateway, y lo vuelven a validar los servicios que lo usan (productos, donaciones y perfil).
- Cada usuario solo ve y modifica sus propias donaciones y su perfil: el dueño sale del token, no de lo que envía la app.
- Las contraseñas se guardan con hash. Los códigos de recuperación se guardan con hash SHA-256, vencen y sirven una sola vez.
- "¿Olvidaste tu contraseña?" responde lo mismo exista o no el correo, para no revelar qué cuentas están registradas.
- La app solo permite `http` hacia la dirección local del backend (`network_security_config.xml`), y nunca envía el token a la API externa.
- No se envían ni se guardan números de tarjeta ni CVV.

## Trabajo colaborativo

- Repositorio: https://github.com/nNoriega-K/DESARROLLO-DE-APLICACIONES-MOVILES-Alba-Lab-de-Corpaliv
- Cada integrante trabaja en su rama (`Benjamin` y `eydan`). El historial de commits por persona está en **Insights > Contributors** del repositorio.
>>>>>>> eydan
