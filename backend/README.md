# Microservicios de CORPALIV (Alba Lab)

Backend de la app **CORPALIV**: usuarios, catálogo de productos, donaciones y recuperación de contraseña, con **JWT**, **Docker** y el **mirror de Maven** (Google).

```
App Android ──► api-gateway :9090 ──► auth-service      :9094  /auth/**        (registro y login, entrega el JWT)
                 (valida el JWT)  ├─► producto-service  :9093  /productos/**
                                  ├─► donacion-service  :9095  /donaciones/**
                                  └─► recuperacion-service :9096 /recuperacion/** ──► auth-service (rutas internas)
                                                                                 └─► Mailpit :1025 (correo de prueba)
```

Los servicios `cliente`, `compra` y `pago` del proyecto original se quitaron: la app no los usa (la compra del carrito sigue simulada).

## Cómo levantarlo
1. Tener **MySQL** corriendo en tu PC (puerto 3306, usuario `root` sin clave). Las bases `bd_alba_producto`, `bd_alba_donacion` y `bd_alba_recuperacion` se crean solas; `bd_users` es la de auth-service.
2. `actualizar-maven.bat` (copia la configuración del mirror a cada servicio; ya viene aplicada).
3. `build-all.bat` (compila con el mirror y genera los `.jar`). Revisa que cada `.jar` pese más de 1 MB: si Maven falla o un `.jar` queda vacío, reintenta una vez y, si sigue mal, **se detiene** y explica qué hacer. Antes seguía de largo y el contenedor se caía con `Invalid or corrupt jarfile`.
4. `docker compose up -d --build` (la primera vez también descarga la imagen de **Mailpit**, el buzón de correo de prueba).

## Mirror de Maven
Maven baja todo desde `https://maven-central.storage-download.googleapis.com/maven2` en vez de Maven Central:
- `configuracion-maven/settings.xml`: el mirror que usan los `.bat` con `-s`.
- `configuracion-maven/maven-wrapper.properties` → `.mvn/wrapper/` de cada servicio: baja el propio Maven desde el mirror.
- Docker no usa Maven: copia el `.jar` que ya compilaste en tu PC. Si ese `.jar` está vacío, la imagen no se construye y muestra el motivo.

## JWT
1. `POST /auth/register` y `POST /auth/login` (`{"email": "...", "password": "..."}`) → `{"status":"ok","token":"...","role":"USER"}`. El token lleva el rol en el claim `role`.
2. Todo lo demás exige `Authorization: Bearer <token>`. El gateway valida el token y cada servicio lo vuelve a validar con la clave `SECRET` (variable de entorno del compose).
3. El token dura 1 hora. En `donacion-service` el correo del token es el dueño de las donaciones.
4. **Roles:** las cuentas que se registran son `USER`. Al arrancar, `auth-service` crea el administrador **`admin@albalab.cl` / `admin123`** (se cambia con `ADMIN_EMAIL` y `ADMIN_PASSWORD` en el compose). Solo `ADMIN` puede crear, editar y borrar productos; un `USER` recibe **403**.

## Endpoints (siempre por el gateway: `http://localhost:9090`)
| Método | Ruta | Qué hace |
|---|---|---|
| GET | `/auth/perfil` | Ver mi perfil: correo, nombre, teléfono y rol (pide token) |
| PUT | `/auth/perfil` | Modificar nombre y teléfono → 200 (400 si no son válidos) |
| PUT | `/auth/perfil/clave` | Cambiar contraseña `{"claveActual","claveNueva"}` → 200 (400 si la actual no es correcta) |
| POST | `/recuperacion/solicitar` | Pedir el código de recuperación → 200 siempre (**sin token**) |
| POST | `/recuperacion/restablecer` | Código + contraseña nueva → 200 (400 si el código está mal, venció, ya se usó o se bloqueó) |
| GET | `/productos` | Catálogo completo (cualquier usuario) |
| GET | `/productos/{id}` | Un producto → 404 si no existe |
| POST | `/productos` | Crear producto → 201 (**solo ADMIN**, 400 si los datos no son válidos) |
| PUT | `/productos/{id}` | Actualizar producto → 200 (**solo ADMIN**, 400 / 404) |
| DELETE | `/productos/{id}` | Eliminar producto → 204 (**solo ADMIN**, 404) |
| POST | `/donaciones` | Guardar una donación (estado `RECIBIDA`) → 201 |
| GET | `/donaciones` | Historial del usuario del token (más nuevas primero) |
| GET | `/donaciones/{id}` | Una donación del usuario |
| PUT | `/donaciones/{id}` | Editar nombre, correo, monto, ubicación y fecha → 200 (400 / 404) |
| DELETE | `/donaciones/{id}` | Eliminarla → 204 |

Reglas del perfil: nombre de 3 a 60 letras (se aceptan tildes y espacios), teléfono opcional de 9 dígitos que empieza con 9, nueva contraseña de al menos 4 caracteres y distinta de la actual. El correo **no se puede cambiar** porque es el dueño de las donaciones. El gateway deja pasar `/auth/**` sin revisar el token, así que `auth-service` valida el JWT de `/auth/perfil` por su cuenta (`PerfilController`) y responde **401** sin token.

## Recuperar contraseña (recuperacion-service)
1. `POST /recuperacion/solicitar` `{"email": "..."}`: si el correo existe, se envía un **código de 6 dígitos** que vence en **10 minutos**. Responde lo mismo exista o no el correo, para no revelar qué cuentas están registradas.
2. El correo llega a **Mailpit**, un buzón de prueba que corre en Docker: se ve en **http://localhost:8025**. Los correos no salen a internet.
3. `POST /recuperacion/restablecer` `{"email", "codigo", "claveNueva"}`: si el código está bien, `recuperacion-service` le pide a `auth-service` que cambie la contraseña.

Seguridad:
- Se guarda el **hash SHA-256** del código, nunca el código.
- Cada código sirve **una sola vez**. Al pedir uno nuevo, los anteriores dejan de servir.
- Se bloquea después de **5 intentos** fallidos.
- `recuperacion-service` habla con `auth-service` por **rutas internas** (`/interno/usuarios/existe` y `/interno/usuarios/clave`). El gateway no las publica, porque solo enruta `/auth/**`, y además piden el encabezado `X-Clave-Interna` con la clave `CLAVE_INTERNA` del compose.
- Si Mailpit no está encendido, el código queda en el log: `docker compose logs recuperacion-service` (solo para pruebas locales).

Reglas del producto: nombre de 3 a 255 caracteres, precio entre 1 y 10.000.000, categoría obligatoria, disponibles ≥ 0 (o `null` = sin control de stock), y si hay `tipoOpcion` debe haber al menos una opción.

**Producto** (mismos campos que `Producto` en la app; `imagen` es el nombre del drawable):
```json
{ "id": 2, "sku": "N/D", "nombre": "Difusor Colgante", "precio": 7500,
  "descripcion": "...", "categoria": "Bienestar", "imagen": "difusor_colgante",
  "disponibles": null, "tipoOpcion": "Aroma",
  "opciones": ["Verbena limón", "Coco lavanda", "Alba", "Vainilla"] }
```
`disponibles: null` = sin control de stock (la app usa un tope de 10 por compra).

**Donación** (reglas iguales a `DonacionValidator` de la app: nombre ≥ 3 letras, correo válido, monto $1.000–$1.000.000):
```json
{ "nombre": "Ana Pérez", "correo": "ana@correo.cl", "monto": 5000,
  "ubicacion": "Santiago", "fechaCargo": 1800000000000 }
```
`fechaCargo` va en milisegundos UTC, como en la app. Si hay datos inválidos responde **400** con el detalle por campo. **No se envía ni se guarda tarjeta ni CVV.**

## Conectar la app Android
- Desde el emulador la dirección es `http://10.0.2.2:9090` (en un teléfono real, la IP de tu PC).
- Como es `http` y no `https`, la app trae `res/xml/network_security_config.xml`, que permite http **solo** hacia `10.0.2.2` / `localhost`. En un teléfono real agrega ahí la IP de tu PC y cámbiala en `RetrofitService.URL_GATEWAY` (`data/remote/RetrofitService.kt`).
- Las imágenes siguen en la app: se asocian por el campo `imagen`.

## Documentación Swagger (en el navegador)
Con el backend arriba, abre **http://localhost:9090/swagger-ui.html**. Es un solo Swagger para los cuatro microservicios: arriba a la derecha, en **Select a definition**, eliges *Usuarios y perfil (auth-service)*, *Productos (producto-service)*, *Donaciones (donacion-service)* o *Recuperacion de contrasena (recuperacion-service)*.

- Cada endpoint tiene su descripción, los códigos de respuesta y un ejemplo de body listo.
- Para probar un endpoint con **Try it out**: primero haz login en *Usuarios y perfil* (`POST /auth/login`), copia el `token`, ve a Productos o Donaciones, toca **Authorize** y pégalo (sin la palabra Bearer). Para crear, editar o borrar productos usa el token de `admin@albalab.cl`.
- Las pruebas salen por el gateway (`http://localhost:9090`), igual que la app y Postman.
- Cada servicio también tiene su Swagger propio: `http://localhost:9094/swagger-ui.html` (auth), `:9093` (productos), `:9095` (donaciones) y `:9096` (recuperación). El JSON OpenAPI está en `/v3/api-docs`.

Cómo está armado: cada microservicio usa `springdoc-openapi-starter-webmvc-ui` 3.0.3 (para Spring Boot 4) y genera su documentación desde los controladores (`@Tag`, `@Operation`, `@Schema`). El gateway usa `springdoc-openapi-starter-webflux-ui` 2.6.0 (Spring Boot 3.3) y junta las tres: las rutas `/doc/auth`, `/doc/productos` y `/doc/donaciones` llevan al `/v3/api-docs` de cada servicio.

## Probar con Postman
En la carpeta `postman/` hay una colección lista con **40 requests** y sus pruebas automáticas:

| Carpeta | Qué hace |
|---|---|
| 1. Usuarios (registro y login) | Registrar, registro repetido, login usuario, login admin, clave incorrecta |
| 2. Productos (CRUD) | Crear (admin) → listar → ver → actualizar (admin) → eliminar (admin) → ver eliminado (404) |
| 3. Donaciones (CRUD) | Crear → listar → ver → actualizar → eliminar → ver eliminada (404) |
| 4. Seguridad y validaciones | 401 sin token y con token alterado, 403 usuario normal, 400 datos inválidos, 404 |
| 5. Perfil (modificar perfil) | Ver perfil, modificar nombre y teléfono, nombre inválido (400), clave actual incorrecta (400), cambiar contraseña, login con la nueva y con la antigua, perfil sin token (401) |
| 6. Recuperar contraseña | Pedir código, **leer el código en Mailpit** (lo guarda solo), código incorrecto (400), formato inválido (400), restablecer, login con la nueva, reusar el código (400), correo no registrado (200 igual) |

1. En Postman: **Import** → arrastra los dos archivos de `postman/` (la colección y el environment `CORPALIV Local`).
2. Arriba a la derecha elige el environment **CORPALIV Local**.
3. Con el backend arriba, ejecuta las carpetas en orden, o toda la colección con **Run collection**.

Los logins guardan los tokens (`tokenUsuario`, `tokenAdmin`) y los "Crear" guardan los ids (`productoId`, `donacionId`) en el environment: no hay que copiar nada a mano. "Registrar usuario" crea un correo nuevo en cada envío, así se puede correr las veces que quieras.

Por línea de comandos (opcional, con Node instalado): `npx newman run postman/Corpaliv-AlbaLab.postman_collection.json -e postman/Corpaliv-Local.postman_environment.json`

## Probar que la app se conecta (sin abrir Android Studio)
`prueba-app/probar-backend.jar` es un probador por línea de comandos (hecho en Kotlin, sin Retrofit; la app ahora usa Retrofit) que llama a los mismos endpoints que la app y hace el recorrido completo: registro → login → catálogo → donar → editar → historial → eliminar, la administración de productos con la cuenta ADMIN (crear, editar, borrar) y los casos de error (sin token, 403 para un USER, 404, datos inválidos, token alterado, backend apagado).

```
docker compose up -d --build
java -jar prueba-app/probar-backend.jar http://localhost:9090
```
Debe terminar con `TODO OK`. Si algo falla, la línea `FALLA` dice qué endpoint respondió distinto.

## Notas
- Las claves (`SECRET`, usuario `root` de MySQL) están escritas en los archivos: sirve para clases, no para producción.
- `build-all.bat` ahora hace `docker compose down --rmi local` (solo este proyecto). Antes borraba **todos** los contenedores e imágenes de Docker.
