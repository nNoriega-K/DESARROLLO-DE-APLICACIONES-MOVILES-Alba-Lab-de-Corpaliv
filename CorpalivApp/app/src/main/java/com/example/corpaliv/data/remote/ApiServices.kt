package com.example.corpaliv.data.remote

import com.example.corpaliv.data.remote.dto.DonacionDto
import com.example.corpaliv.data.remote.dto.LoginRequest
import com.example.corpaliv.data.remote.dto.LoginResponse
import com.example.corpaliv.data.remote.dto.ActualizarPerfilRequest
import com.example.corpaliv.data.remote.dto.CambiarClaveRequest
import com.example.corpaliv.data.remote.dto.MensajeResponse
import com.example.corpaliv.data.remote.dto.PerfilDto
import com.example.corpaliv.data.remote.dto.ProductoDto
import com.example.corpaliv.data.remote.dto.RestablecerClaveRequest
import com.example.corpaliv.data.remote.dto.SolicitarCodigoRequest
import com.example.corpaliv.data.remote.dto.TipoCambioResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Interfaces de Retrofit: cada funcion es un endpoint. Retrofit escribe el codigo HTTP por nosotros.
// Las rutas son relativas a la URL base de RetrofitService (el gateway o la API externa).
// "suspend": se llaman desde corrutinas y no congelan la pantalla.

// auth-service (por el gateway). Login y registro no piden token; el perfil si.
interface AuthService {
    @POST("auth/register")
    suspend fun registrar(@Body datos: LoginRequest): MensajeResponse

    @POST("auth/login")
    suspend fun login(@Body datos: LoginRequest): LoginResponse

    // Mi perfil: estas tres SI llevan el token (lo agrega TokenInterceptor)
    @GET("auth/perfil")
    suspend fun verPerfil(): PerfilDto

    @PUT("auth/perfil")
    suspend fun actualizarPerfil(@Body datos: ActualizarPerfilRequest): PerfilDto

    @PUT("auth/perfil/clave")
    suspend fun cambiarClave(@Body datos: CambiarClaveRequest): MensajeResponse
}

// recuperacion-service (por el gateway). No piden token: el usuario olvido su contrasena.
interface RecuperacionService {
    @POST("recuperacion/solicitar")
    suspend fun solicitar(@Body datos: SolicitarCodigoRequest): MensajeResponse

    @POST("recuperacion/restablecer")
    suspend fun restablecer(@Body datos: RestablecerClaveRequest): MensajeResponse
}

// producto-service (por el gateway). GET: cualquier usuario; POST/PUT/DELETE: solo ADMIN.
interface ProductoService {
    @GET("productos")
    suspend fun listar(): List<ProductoDto>

    @GET("productos/{id}")
    suspend fun obtener(@Path("id") id: Long): ProductoDto

    @POST("productos")
    suspend fun crear(@Body producto: ProductoDto): ProductoDto

    @PUT("productos/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body producto: ProductoDto): ProductoDto

    @DELETE("productos/{id}")
    suspend fun eliminar(@Path("id") id: Long)
}

// donacion-service (por el gateway). Cada usuario ve, edita y borra solo las suyas.
interface DonacionService {
    @GET("donaciones")
    suspend fun listar(): List<DonacionDto>

    @GET("donaciones/{id}")
    suspend fun obtener(@Path("id") id: Long): DonacionDto

    @POST("donaciones")
    suspend fun crear(@Body donacion: DonacionDto): DonacionDto

    @PUT("donaciones/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body donacion: DonacionDto): DonacionDto

    @DELETE("donaciones/{id}")
    suspend fun eliminar(@Path("id") id: Long)
}

// API EXTERNA: ExchangeRate-API. Va directo a internet, sin gateway y sin token.
interface TipoCambioService {
    @GET("v6/latest/{moneda}")
    suspend fun ultimasTasas(@Path("moneda") moneda: String): TipoCambioResponse
}
