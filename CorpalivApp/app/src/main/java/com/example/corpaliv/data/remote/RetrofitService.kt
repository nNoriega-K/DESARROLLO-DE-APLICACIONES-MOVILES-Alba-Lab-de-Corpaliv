package com.example.corpaliv.data.remote

import com.example.corpaliv.data.local.Sesion
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

// Configuracion de Retrofit: hay DOS clientes separados.
// 1) Microservicios propios: todo por el api-gateway, con el JWT en cada peticion.
// 2) API externa (tipo de cambio): directo a internet, SIN token (nunca se envia a un tercero).
object RetrofitService {

    // Emulador: 10.0.2.2 es el "localhost" del PC donde corre Docker.
    // Telefono real: cambiar por la IP del PC (y agregarla en res/xml/network_security_config.xml).
    const val URL_GATEWAY = "http://10.0.2.2:9090/"
    const val URL_API_EXTERNA = "https://open.er-api.com/"

    // En Logcat (filtro "okhttp") se ve cada llamada: metodo, URL, codigo y tiempo.
    // Nivel BASIC: no muestra el token ni las claves.
    private val registro = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    // ---------- 1) Microservicios (gateway :9090) ----------
    private val clienteGateway: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(TokenInterceptor())
        .addInterceptor(registro)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    private val retrofitGateway: Retrofit = Retrofit.Builder()
        .baseUrl(URL_GATEWAY)
        .client(clienteGateway)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val auth: AuthService by lazy { retrofitGateway.create(AuthService::class.java) }
    val productos: ProductoService by lazy { retrofitGateway.create(ProductoService::class.java) }
    val donaciones: DonacionService by lazy { retrofitGateway.create(DonacionService::class.java) }
    val recuperacion: RecuperacionService by lazy { retrofitGateway.create(RecuperacionService::class.java) }

    // ---------- 2) API externa ----------
    private val clienteExterno: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(registro)
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    private val retrofitExterno: Retrofit = Retrofit.Builder()
        .baseUrl(URL_API_EXTERNA)
        .client(clienteExterno)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val tipoCambio: TipoCambioService by lazy { retrofitExterno.create(TipoCambioService::class.java) }
}

// Agrega "Authorization: Bearer <token>" a cada peticion al gateway (si hay sesion).
// Si el servidor responde 401 (token vencido o invalido), cierra la sesion y la app vuelve al login.
class TokenInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = Sesion.token.value
        val peticion = if (token.isNullOrBlank()) {
            chain.request()
        } else {
            chain.request().newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        }
        val respuesta = chain.proceed(peticion)
        if (respuesta.code == 401) Sesion.cerrar()
        return respuesta
    }
}
