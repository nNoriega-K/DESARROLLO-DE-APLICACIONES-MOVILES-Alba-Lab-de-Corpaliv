# Microservicios de MiApp (Alba Lab)

Backend de la app **MiApp**: catálogo de productos y donaciones, con **JWT**, **Docker** y el **mirror de Maven** (Google).

```
App Android ──► api-gateway :9090 ──► auth-service      :9094  /auth/**        (registro y login, entrega el JWT)
                 (valida el JWT)  ├─► producto-service  :9093  /productos/**
                                  └─► donacion-service  :9095  /donaciones/**
```

Los servicios `cliente`, `compra` y `pago` del proyecto original se quitaron: la app no los usa (la compra del carrito sigue simulada).

## Cómo levantarlo
1. Tener **MySQL** corriendo en tu PC (puerto 3306, usuario `root` sin clave). Las bases `bd_alba_producto` y `bd_alba_donacion` se crean solas; `bd_users` es la de auth-service.
2. `actualizar-maven.bat` (copia la configuración del mirror a cada servicio; ya viene aplicada).
3. `build-all.bat` (compila con el mirror y genera los `.jar`). Revisa que cada `.jar` pese más de 1 MB: si Maven falla o un `.jar` queda vacío, reintenta una vez y, si sigue mal, **se detiene** y explica qué hacer. Antes seguía de largo y el contenedor se caía con `Invalid or corrupt jarfile`.
4. `docker compose up -d --build`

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

## Probar con Postman
En `postman/` está la colección **`MiApp-Microservicios.postman_collection.json`** (24 peticiones con pruebas automáticas y tablas en la pestaña *Visualize*): login USER y ADMIN, CRUD de productos y de donaciones, y los casos de error (400, 401, 403, 404). Importa el archivo en Postman, ejecuta primero la carpeta *0. Auth* y sigue el orden. La guía completa está en `postman/LEEME-POSTMAN.md`.

## Conectar la app Android
- Desde el emulador la dirección es `http://10.0.2.2:9090` (en un teléfono real, la IP de tu PC).
- Como es `http` y no `https`, la app trae `res/xml/network_security_config.xml`, que permite http **solo** hacia `10.0.2.2` / `localhost`. En un teléfono real agrega ahí la IP de tu PC y cámbiala en `ApiConfig.URL_BASE` (`data/remote/ApiClient.kt`).
- Las imágenes siguen en la app: se asocian por el campo `imagen`.

## Probar que la app se conecta (sin abrir Android Studio)
`prueba-app/probar-backend.jar` usa **el mismo código de red de la app** (`data/remote` de MiApp) y hace el recorrido completo: registro → login → catálogo → donar → editar → historial → eliminar, la administración de productos con la cuenta ADMIN (crear, editar, borrar) y los casos de error (sin token, 403 para un USER, 404, datos inválidos, token alterado, backend apagado).

```
docker compose up -d --build
java -jar prueba-app/probar-backend.jar http://localhost:9090
```
Debe terminar con `TODO OK`. Si algo falla, la línea `FALLA` dice qué endpoint respondió distinto.

## Notas
- Las claves (`SECRET`, usuario `root` de MySQL) están escritas en los archivos: sirve para clases, no para producción.
- `build-all.bat` ahora hace `docker compose down --rmi local` (solo este proyecto). Antes borraba **todos** los contenedores e imágenes de Docker.
