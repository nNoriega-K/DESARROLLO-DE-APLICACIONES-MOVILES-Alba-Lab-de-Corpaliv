package com.example.corpaliv

import com.example.corpaliv.data.model.Donacion
import com.example.corpaliv.data.repository.DonacionRepository
import com.example.corpaliv.viewmodel.EstadoCarga
import com.example.corpaliv.viewmodel.HistorialViewModel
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// Prueba 2 (JUnit + MockK + kotlinx-coroutines-test)
// Al abrir el Historial, el ViewModel pide las donaciones al repositorio y las deja listas para mostrar.
@OptIn(ExperimentalCoroutinesApi::class)
class HistorialViewModelTest {

    // coroutines-test: reemplaza el hilo principal de Android por uno de prueba
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun preparar() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    @Test
    fun cargarMuestraLasDonacionesDelServidor() = runTest(dispatcher) {
        // MockK: un repositorio falso que responde una donacion (sin backend ni internet)
        val donacion = Donacion(
            id = 1, nombre = "Ana Perez", correo = "ana@correo.cl", monto = 5000,
            ubicacion = "Santiago", fechaCargo = 1800000000000, creadaEn = 0
        )
        val repositorio = mockk<DonacionRepository>()
        coEvery { repositorio.listar() } returns listOf(donacion)

        val viewModel = HistorialViewModel(repositorio)

        // Se abre la pantalla y se espera a que termine la corrutina
        viewModel.cargar()
        advanceUntilIdle()

        // El estado quedo "Listo" con la donacion del servidor
        val estado = viewModel.estado.value
        assertTrue(estado is EstadoCarga.Listo)
        assertEquals(listOf(donacion), (estado as EstadoCarga.Listo).datos)
        // y el repositorio se consulto una sola vez
        coVerify(exactly = 1) { repositorio.listar() }
    }
}
