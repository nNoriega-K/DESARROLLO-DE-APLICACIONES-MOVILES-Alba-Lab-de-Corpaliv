package com.example.corpaliv

import com.example.corpaliv.data.remote.ApiException
import com.example.corpaliv.data.remote.AuthApi
import com.example.corpaliv.data.remote.Perfil
import com.example.corpaliv.viewmodel.EstadoCarga
import com.example.corpaliv.viewmodel.PerfilViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// PerfilViewModel con un AuthApi falso (MockK): no se necesita el backend encendido
@OptIn(ExperimentalCoroutinesApi::class)
class PerfilViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val api = mockk<AuthApi>()
    private val perfil = Perfil(correo = "ana@correo.cl", nombre = "Ana Pérez", telefono = "912345678", rol = "USER")

    @Before
    fun preparar() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    @Test
    fun cargarMuestraElPerfilYLlenaElFormulario() = runTest(dispatcher) {
        coEvery { api.verPerfil() } returns perfil
        val viewModel = PerfilViewModel(api)

        viewModel.cargar()
        advanceUntilIdle()

        assertEquals(EstadoCarga.Listo(perfil), viewModel.estado.value)
        assertEquals("Ana Pérez", viewModel.form.value.nombre)
        assertEquals("912345678", viewModel.form.value.telefono)
    }

    @Test
    fun errorAlCargarDejaElEstadoEnError() = runTest(dispatcher) {
        coEvery { api.verPerfil() } throws ApiException(500, "El servidor tuvo un problema (500).")
        val viewModel = PerfilViewModel(api)

        viewModel.cargar()
        advanceUntilIdle()

        assertEquals(EstadoCarga.Error("El servidor tuvo un problema (500)."), viewModel.estado.value)
    }

    @Test
    fun guardarConNombreInvalidoNoLlamaAlServidor() = runTest(dispatcher) {
        val viewModel = PerfilViewModel(api)

        viewModel.actualizarNombre("A1")
        viewModel.guardarDatos()
        advanceUntilIdle()

        assertEquals("El nombre debe tener al menos 3 letras", viewModel.errores.value.nombre)
        coVerify(exactly = 0) { api.actualizarPerfil(any(), any()) }
    }

    @Test
    fun guardarEnviaLosDatosLimpiosYMuestraMensaje() = runTest(dispatcher) {
        coEvery { api.actualizarPerfil("Ana Pérez", "912345678") } returns perfil
        val viewModel = PerfilViewModel(api)

        viewModel.actualizarNombre("  Ana   Pérez ")
        viewModel.actualizarTelefono("9 1234-5678")
        viewModel.guardarDatos()
        advanceUntilIdle()

        coVerify(exactly = 1) { api.actualizarPerfil("Ana Pérez", "912345678") }
        assertEquals("Tus datos se guardaron correctamente.", viewModel.mensaje.value)
        assertEquals(EstadoCarga.Listo(perfil), viewModel.estado.value)
        assertNull(viewModel.errorDatos.value)
    }

    @Test
    fun cambiarClaveConConfirmacionDistintaNoLlamaAlServidor() = runTest(dispatcher) {
        val viewModel = PerfilViewModel(api)

        viewModel.actualizarClaveActual("1234")
        viewModel.actualizarClaveNueva("nueva123")
        viewModel.actualizarConfirmacion("otra123")
        viewModel.cambiarClave()
        advanceUntilIdle()

        assertEquals("Las contraseñas no coinciden", viewModel.erroresClave.value.confirmacion)
        coVerify(exactly = 0) { api.cambiarClave(any(), any()) }
    }

    @Test
    fun claveActualIncorrectaMuestraElErrorDelServidor() = runTest(dispatcher) {
        coEvery { api.cambiarClave("mala", "nueva123") } throws
                ApiException(400, "La contraseña actual no es correcta")
        val viewModel = PerfilViewModel(api)

        viewModel.actualizarClaveActual("mala")
        viewModel.actualizarClaveNueva("nueva123")
        viewModel.actualizarConfirmacion("nueva123")
        viewModel.cambiarClave()
        advanceUntilIdle()

        assertEquals("La contraseña actual no es correcta", viewModel.errorClave.value)
        // El formulario no se borra, para que el usuario corrija la clave actual
        assertEquals("mala", viewModel.claveForm.value.actual)
    }

    @Test
    fun cambiarClaveCorrectaLimpiaElFormulario() = runTest(dispatcher) {
        coEvery { api.cambiarClave("1234", "nueva123") } returns Unit
        val viewModel = PerfilViewModel(api)

        viewModel.actualizarClaveActual("1234")
        viewModel.actualizarClaveNueva("nueva123")
        viewModel.actualizarConfirmacion("nueva123")
        viewModel.cambiarClave()
        advanceUntilIdle()

        coVerify(exactly = 1) { api.cambiarClave("1234", "nueva123") }
        assertEquals("", viewModel.claveForm.value.actual)
        assertTrue(viewModel.mensaje.value!!.contains("contraseña"))
    }
}
