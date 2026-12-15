package com.example.corpaliv

import com.example.corpaliv.data.model.PasoRecuperacion
import com.example.corpaliv.data.model.RecuperarForm
import com.example.corpaliv.data.remote.ApiException
import com.example.corpaliv.data.remote.RecuperacionApi
import com.example.corpaliv.viewmodel.RecuperarClaveValidator
import com.example.corpaliv.viewmodel.RecuperarClaveViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// "Olvide mi contrasena" con un RecuperacionApi falso (MockK): sin backend ni correo
@OptIn(ExperimentalCoroutinesApi::class)
class RecuperarClaveViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val api = mockk<RecuperacionApi>()

    @Before
    fun preparar() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    @Test
    fun correoInvalidoNoPideCodigo() = runTest(dispatcher) {
        val viewModel = RecuperarClaveViewModel(api)

        viewModel.actualizarCorreo("sin-arroba")
        viewModel.solicitarCodigo()
        advanceUntilIdle()

        assertEquals("Ingresa un correo válido, por ejemplo nombre@correo.cl", viewModel.errores.value.correo)
        assertEquals(PasoRecuperacion.Correo, viewModel.paso.value)
        coVerify(exactly = 0) { api.solicitarCodigo(any()) }
    }

    @Test
    fun pedirCodigoPasaAlSegundoPaso() = runTest(dispatcher) {
        coEvery { api.solicitarCodigo("ana@correo.cl") } returns "Te enviamos un código."
        val viewModel = RecuperarClaveViewModel(api)

        viewModel.actualizarCorreo("ana@correo.cl")
        viewModel.solicitarCodigo()
        advanceUntilIdle()

        assertEquals(PasoRecuperacion.Codigo, viewModel.paso.value)
        assertEquals("Te enviamos un código.", viewModel.aviso.value)
    }

    @Test
    fun elCodigoSoloAceptaSeisNumeros() {
        val viewModel = RecuperarClaveViewModel(api)

        viewModel.actualizarCodigo("12a34-5678")

        assertEquals("123456", viewModel.form.value.codigo)
    }

    @Test
    fun codigoIncorrectoMuestraElErrorDelServidorYSigueEnElPaso() = runTest(dispatcher) {
        coEvery { api.solicitarCodigo(any()) } returns "ok"
        coEvery { api.restablecer("ana@correo.cl", "000000", "nueva123") } throws
                ApiException(400, "El código no es correcto. Te quedan 4 intentos.")
        val viewModel = RecuperarClaveViewModel(api)
        llegarAlSegundoPaso(viewModel)

        llenarSegundoPaso(viewModel, codigo = "000000")
        viewModel.restablecer()
        advanceUntilIdle()

        assertEquals("El código no es correcto. Te quedan 4 intentos.", viewModel.error.value)
        assertEquals(PasoRecuperacion.Codigo, viewModel.paso.value)
    }

    @Test
    fun codigoCorrectoTerminaYBorraLasClaves() = runTest(dispatcher) {
        coEvery { api.solicitarCodigo(any()) } returns "ok"
        coEvery { api.restablecer("ana@correo.cl", "123456", "nueva123") } returns "Tu contraseña se cambió."
        val viewModel = RecuperarClaveViewModel(api)
        llegarAlSegundoPaso(viewModel)

        llenarSegundoPaso(viewModel, codigo = "123456")
        viewModel.restablecer()
        advanceUntilIdle()

        assertEquals(PasoRecuperacion.Listo, viewModel.paso.value)
        assertEquals(RecuperarForm(correo = "ana@correo.cl"), viewModel.form.value)
        assertNull(viewModel.error.value)
    }

    @Test
    fun confirmacionDistintaNoLlamaAlServidor() = runTest(dispatcher) {
        coEvery { api.solicitarCodigo(any()) } returns "ok"
        val viewModel = RecuperarClaveViewModel(api)
        llegarAlSegundoPaso(viewModel)

        viewModel.actualizarCodigo("123456")
        viewModel.actualizarNueva("nueva123")
        viewModel.actualizarConfirmacion("otra")
        viewModel.restablecer()
        advanceUntilIdle()

        assertEquals("Las contraseñas no coinciden", viewModel.errores.value.confirmacion)
        coVerify(exactly = 0) { api.restablecer(any(), any(), any()) }
    }

    @Test
    fun validadorRevisaSoloLosCamposDelPaso() {
        val form = RecuperarForm(correo = "ana@correo.cl")

        assertFalse(RecuperarClaveValidator.validar(form, PasoRecuperacion.Correo).hayErrores)
        assertTrue(RecuperarClaveValidator.validar(form, PasoRecuperacion.Codigo).hayErrores)
        assertEquals(
            "El código tiene 6 dígitos",
            RecuperarClaveValidator.validar(form.copy(codigo = "123"), PasoRecuperacion.Codigo).codigo
        )
    }

    private fun TestScope.llegarAlSegundoPaso(viewModel: RecuperarClaveViewModel) {
        viewModel.actualizarCorreo("ana@correo.cl")
        viewModel.solicitarCodigo()
        advanceUntilIdle()
    }

    private fun llenarSegundoPaso(viewModel: RecuperarClaveViewModel, codigo: String) {
        viewModel.actualizarCodigo(codigo)
        viewModel.actualizarNueva("nueva123")
        viewModel.actualizarConfirmacion("nueva123")
    }
}
