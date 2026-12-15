package com.example.corpaliv

import com.example.corpaliv.data.remote.AuthApi
import com.example.corpaliv.viewmodel.SesionViewModel
import io.mockk.coVerify
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Test

// Prueba 1 (JUnit + MockK)
// Si el correo esta mal escrito, la pantalla de login muestra el error
// y NO llama al servidor (auth-service).
class SesionViewModelTest {

    @Test
    fun correoInvalidoMuestraErrorYNoLlamaAlServidor() {
        // MockK: un AuthApi falso, asi la prueba no necesita el backend encendido
        val api = mockk<AuthApi>()
        val viewModel = SesionViewModel(api)

        // El usuario escribe un correo sin @ y aprieta "Ingresar"
        viewModel.actualizarCorreo("correo-malo")
        viewModel.actualizarClave("123456")
        viewModel.enviar()

        // Se muestra el mensaje de error...
        assertEquals("Ingresa un correo válido, por ejemplo nombre@correo.cl", viewModel.error.value)
        // ...y nunca se intento hacer login en el servidor
        // (coVerify porque login es una funcion suspend de Retrofit)
        coVerify(exactly = 0) { api.login(any(), any()) }
    }
}
