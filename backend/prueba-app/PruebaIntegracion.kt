import com.example.miapp.data.remote.ApiClient
import com.example.miapp.data.remote.ApiException
import com.example.miapp.data.remote.AuthApi
import com.example.miapp.data.remote.DonacionApi
import com.example.miapp.data.remote.ProductoApi
import com.example.miapp.data.remote.ProductoRemoto
import com.example.miapp.data.remote.SesionExpiradaException
import com.example.miapp.data.remote.SinConexionException
import com.example.miapp.data.remote.donacionDesdeJson
import com.example.miapp.data.remote.productoDesdeJson
import org.json.JSONObject

// Ejecuta el mismo flujo que hace la app: registro -> login -> catalogo -> donar -> editar -> historial -> eliminar,
// y la administracion de productos con la cuenta ADMIN (crear, editar, borrar).
// Uso: java -jar probar-backend.jar [url] [correo admin] [clave admin]
var fallas = 0
fun revisar(nombre: String, ok: Boolean, detalle: Any? = "") {
    println((if (ok) "  OK   " else "  FALLA ") + nombre + (if (detalle != "") "  -> $detalle" else ""))
    if (!ok) fallas++
}

fun main(args: Array<String>) {
    val url = args.getOrElse(0) { "http://localhost:9090" }
    val correoAdmin = args.getOrElse(1) { "admin@albalab.cl" }
    val claveAdmin = args.getOrElse(2) { "admin123" }
    var token: String? = null
    var expiro = false
    val cliente = ApiClient(url, token = { token }, alExpirar = { expiro = true; token = null })
    val auth = AuthApi(cliente)
    val productos = ProductoApi(cliente)
    val donaciones = DonacionApi(cliente)
    val correo = "prueba${System.currentTimeMillis()}@correo.cl"

    println("== JSON (igual que ApiJsonTest) ==")
    val p = productoDesdeJson(JSONObject("""{"id":1,"sku":"B-024","nombre":"Bolsa","precio":4000,"descripcion":"x","categoria":"Otros","imagen":"bolsa_alba_lab","disponibles":5,"tipoOpcion":null,"opciones":[]}"""))
    revisar("tipoOpcion null no queda como texto \"null\"", p.tipoOpcion == null, p.tipoOpcion)
    val d0 = donacionDesdeJson(JSONObject("""{"id":7,"nombre":"Ana","correo":"a@b.cl","monto":5000,"ubicacion":"Santiago","fechaCargo":1800000000000,"creadaEn":1,"estado":"RECIBIDA"}"""))
    revisar("donacion se lee completa", d0.id == 7L && d0.fechaCargo == 1800000000000L && d0.estado == "RECIBIDA")

    println("== Sin sesion ==")
    try { productos.listar(); revisar("GET /productos sin token da 401", false) }
    catch (e: SesionExpiradaException) { revisar("GET /productos sin token da 401", true, e.message) }

    println("== auth-service ==")
    try { auth.login(correo, "1234"); revisar("login de usuario inexistente falla", false) }
    catch (e: ApiException) { revisar("login de usuario inexistente falla", e.codigo == 401, e.message) }
    auth.registrar(correo, "1234")
    revisar("registro", true, correo)
    try { auth.registrar(correo, "1234"); revisar("registro repetido avisa", false) }
    catch (e: ApiException) { revisar("registro repetido avisa", e.codigo == 409, e.message) }
    try { auth.login(correo, "mala"); revisar("contraseña incorrecta falla", false) }
    catch (e: ApiException) { revisar("contraseña incorrecta falla", true, e.message) }
    val ingreso = auth.login(correo, "1234")
    token = ingreso.token
    revisar("login entrega JWT", token!!.count { it == '.' } == 2, token!!.take(25) + "...")
    revisar("cuenta nueva tiene rol USER", ingreso.rol == "USER" && !ingreso.esAdmin, ingreso.rol)

    println("== producto-service ==")
    val catalogo = productos.listar()
    revisar("catalogo trae Bolsa y Difusor", catalogo.map { it.nombre }.containsAll(listOf("Bolsa Alba Lab", "Difusor Colgante")), catalogo.map { it.nombre })
    val difusor = catalogo.first { it.nombre == "Difusor Colgante" }
    revisar("difusor: sin stock y 4 aromas", difusor.disponibles == null && difusor.opciones.size == 4, difusor.opciones)
    revisar("imagen por nombre de drawable", difusor.imagen == "difusor_colgante", difusor.imagen)

    println("== donacion-service ==")
    val creada = donaciones.crear("Ana Pérez", "ana@correo.cl", 5000, "Ñuñoa", 1800000000000)
    revisar("POST /donaciones -> 201", creada.id > 0 && creada.estado == "RECIBIDA", creada)
    revisar("tildes y ñ llegan bien (UTF-8)", creada.nombre == "Ana Pérez" && creada.ubicacion == "Ñuñoa")
    try { donaciones.crear("An", "malo", 500, "Santiago", 1800000000000); revisar("datos invalidos -> 400", false) }
    catch (e: ApiException) { revisar("datos invalidos -> 400 con detalle", e.codigo == 400, e.message) }
    val editada = donaciones.actualizar(creada.copy(monto = 7500, ubicacion = "Santiago"))
    revisar("PUT /donaciones/{id} cambia monto y comuna", editada.id == creada.id && editada.monto == 7500 && editada.ubicacion == "Santiago", editada)
    try { donaciones.crear("Ana", "ana@correo.cl", 5000, "Santiago", 1800000000000).let { donaciones.eliminar(it.id) }; donaciones.actualizar(creada.copy(id = 999999)); revisar("editar donacion inexistente -> 404", false) }
    catch (e: ApiException) { revisar("editar donacion inexistente -> 404", e.codigo == 404, e.message) }
    try { donaciones.actualizar(creada.copy(monto = 10)); revisar("editar con monto invalido -> 400", false) }
    catch (e: ApiException) { revisar("editar con monto invalido -> 400", e.codigo == 400, e.message) }
    donaciones.crear("Luis Soto", "luis@correo.cl", 20000, "Valparaíso", 1800000000000)
    val lista = donaciones.listar()
    revisar("historial del usuario (mas nueva primero)", lista.size == 2 && lista[0].nombre == "Luis Soto", lista.map { it.monto })
    donaciones.eliminar(creada.id)
    revisar("DELETE /donaciones/{id} -> 204", donaciones.listar().size == 1)
    try { donaciones.eliminar(creada.id); revisar("eliminar de nuevo -> 404", false) }
    catch (e: ApiException) { revisar("eliminar de nuevo -> 404", e.codigo == 404, e.message) }

    println("== Administracion de productos ==")
    val taza = ProductoRemoto(0, "T-001", "Taza de prueba", 6000, "Ceramica", "Hogar", "bolsa_alba_lab", 10, null, emptyList())
    try { productos.crear(taza); revisar("usuario normal no puede crear -> 403", false) }
    catch (e: ApiException) { revisar("usuario normal no puede crear -> 403", e.codigo == 403, e.message) }
    val tokenUsuario = token
    val admin = auth.login(correoAdmin, claveAdmin)
    revisar("login admin con rol ADMIN", admin.esAdmin, admin.rol)
    token = admin.token
    val nueva = productos.crear(taza)
    revisar("POST /productos crea", nueva.id > 0 && nueva.nombre == "Taza de prueba", nueva.id)
    val cambiada = productos.actualizar(nueva.copy(precio = 6500, tipoOpcion = "Color", opciones = listOf("Azul", "Rojo")))
    revisar("PUT /productos/{id} actualiza", cambiada.precio == 6500 && cambiada.opciones == listOf("Azul", "Rojo"), cambiada.opciones)
    try { productos.actualizar(nueva.copy(precio = 0)); revisar("precio 0 -> 400", false) }
    catch (e: ApiException) { revisar("precio 0 -> 400", e.codigo == 400, e.message) }
    try { productos.actualizar(nueva.copy(id = 999999)); revisar("editar producto inexistente -> 404", false) }
    catch (e: ApiException) { revisar("editar producto inexistente -> 404", e.codigo == 404, e.message) }
    revisar("el catalogo muestra el cambio", productos.listar().any { it.id == nueva.id && it.precio == 6500 })
    productos.eliminar(nueva.id)
    revisar("DELETE /productos/{id} borra", productos.listar().none { it.id == nueva.id })
    try { productos.eliminar(nueva.id); revisar("borrar de nuevo -> 404", false) }
    catch (e: ApiException) { revisar("borrar de nuevo -> 404", e.codigo == 404, e.message) }
    token = tokenUsuario

    println("== Token invalido / vencido ==")
    token = token!!.dropLast(3) + "abc"
    try { donaciones.listar(); revisar("token alterado -> 401 y cierra sesion", false) }
    catch (e: SesionExpiradaException) { revisar("token alterado -> 401 y cierra sesion", expiro && token == null, e.message) }

    println("== Backend apagado ==")
    val apagado = ApiClient("http://localhost:9", token = { "x" })
    try { ProductoApi(apagado).listar(); revisar("sin servidor -> mensaje de conexion", false) }
    catch (e: SinConexionException) { revisar("sin servidor -> mensaje de conexion", true, e.message) }

    println(if (fallas == 0) "\nTODO OK" else "\n$fallas FALLAS")
    if (fallas > 0) kotlin.system.exitProcess(1)
}
