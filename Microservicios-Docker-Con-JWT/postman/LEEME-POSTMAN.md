# Probar los microservicios con Postman

Con esta colección puedes **ver y demostrar todo el backend**: login, el catálogo (GET) y el CRUD completo de productos y donaciones, con JWT y roles. Cada petición trae **pruebas automáticas** que se ponen verdes o rojas.

## 1. Antes de empezar
1. Backend arriba: `docker compose up -d --build` (ver `README.md`). Comprueba con `docker compose ps` que los 4 servicios estén `running`.
2. Postman instalado (versión de escritorio).

## 2. Importar la colección
1. Postman → **Import** (o *File → Import*).
2. Arrastra `postman/MiApp-Microservicios.postman_collection.json`.
3. Aparece **MiApp - Microservicios (Alba Lab)** con 4 carpetas y 24 peticiones.

No necesitas crear ningún entorno: las variables (`baseUrl`, correos, claves, tokens) viven en la propia colección. Para revisarlas: clic en la colección → pestaña **Variables**. Si tu gateway no está en `http://localhost:9090`, cambia `baseUrl` ahí.

## 3. Orden recomendado
**Carpeta 0 · Auth** (siempre primero)
| # | Petición | Resultado esperado |
|---|---|---|
| 1 | Registrar usuario | 200 · "Usuario creado exitosamente!" (o "Usuario ya existe!") |
| 2 | Login USER | 200 · `status: ok`, `role: USER`. **Guarda el token en `tokenUser`** |
| 3 | Login ADMIN | 200 · `role: ADMIN`. **Guarda el token en `tokenAdmin`** |
| 4 | Login con clave incorrecta | 200 · `status: error` (prueba negativa) |

**Carpeta 1 · Productos (CRUD)**
| # | Petición | Resultado esperado |
|---|---|---|
| 1 | GET Listar catálogo | 200 · lista de productos (pestaña **Visualize**: tabla) |
| 2 | GET Un producto | 200 · la ficha |
| 3 | GET Producto que no existe | 404 |
| 4 | POST Crear producto (ADMIN) | 201 · guarda `productoId` |
| 5 | PUT Actualizar producto (ADMIN) | 200 · precio 5500 |
| 6 | GET Ver el producto actualizado | 200 · cambio guardado |
| 7 | POST Crear producto siendo USER | **403** (solo ADMIN escribe) |
| 8 | POST Crear producto con datos inválidos | **400** con el detalle por campo |
| 9 | DELETE Eliminar producto (ADMIN) | 204 |
| 10 | GET Producto eliminado | 404 |

**Carpeta 2 · Donaciones (CRUD)** — con el token USER
| # | Petición | Resultado esperado |
|---|---|---|
| 1 | POST Crear donación | 201 · estado `RECIBIDA`, guarda `donacionId` |
| 2 | GET Historial | 200 · solo las donaciones de ese usuario (pestaña **Visualize**) |
| 3 | GET Una donación | 200 |
| 4 | PUT Editar donación | 200 · monto 7000, ubicación Valparaiso |
| 5 | POST Donación inválida | **400** (nombre, correo, monto, ubicación) |
| 6 | DELETE Eliminar donación | 204 |
| 7 | GET Donación eliminada | 404 |

**Carpeta 3 · Seguridad** — deben fallar a propósito
| # | Petición | Resultado esperado |
|---|---|---|
| 1 | GET /productos sin token | 401 |
| 2 | GET /donaciones sin token | 401 |
| 3 | GET /productos con token alterado | 401 |

## 4. Cómo ver los resultados
- **Body**: la respuesta JSON del servidor (usa *Pretty*).
- **Test Results**: las pruebas de esa petición (verde = pasó).
- **Visualize** (en los GET de listas): tabla con el catálogo o el historial.
- **Status** arriba a la derecha: el código HTTP y el tiempo.

### Correr todo de una vez
Clic derecho en la colección → **Run collection** → **Run**. Ejecuta las 24 peticiones en orden y muestra cuántas pruebas pasaron. Es lo ideal para mostrarlo al profesor.

## 5. Cómo funciona el JWT en Postman
1. `Login` devuelve `{ "status": "ok", "token": "...", "role": "USER" }` y un script guarda el token en una variable.
2. La colección usa **Authorization → Bearer Token `{{tokenUser}}`**, así que cada petición manda sola `Authorization: Bearer <token>`. Las de administrador usan `{{tokenAdmin}}`.
3. El gateway valida el token en todas las rutas menos `/auth`. Sin token o con uno alterado responde **401**; con un token USER en una ruta de ADMIN responde **403**.
4. El token dura **1 hora**: si empiezas a ver 401, vuelve a ejecutar los logins.

## 6. Si algo falla
| Síntoma | Causa y solución |
|---|---|
| `Could not get any response` / `ECONNREFUSED` | El backend no está arriba o `baseUrl` está mal. Revisa `docker compose ps`. |
| 401 en todo | Falta el login o el token expiró: ejecuta la carpeta 0 de nuevo. |
| 403 en el paso 4 de Productos | Se usó el token USER: vuelve a ejecutar "3. Login ADMIN". |
| 404 en "Un producto" o "Actualizar" | Falta ejecutar antes el paso que guarda el id (`productoCatalogoId`, `productoId` o `donacionId`). |
| 502 / 503 | Un servicio todavía está arrancando: espera 30 segundos. Mira `docker compose logs -f producto-service`. |
| Login ADMIN con `status: error` | auth-service no creó el administrador: revisa `ADMIN_EMAIL` y `ADMIN_PASSWORD` en `docker-compose.yml`. |
