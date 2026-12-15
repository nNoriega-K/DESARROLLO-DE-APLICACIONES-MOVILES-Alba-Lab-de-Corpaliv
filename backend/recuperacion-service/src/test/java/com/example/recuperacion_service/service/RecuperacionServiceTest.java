package com.example.recuperacion_service.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.example.recuperacion_service.exception.CodigoInvalidoException;
import com.example.recuperacion_service.model.CodigoRecuperacion;
import com.example.recuperacion_service.repository.CodigoRecuperacionRepository;

// Pruebas de la logica de recuperacion con Mockito (sin MySQL, sin auth-service y sin correo)
class RecuperacionServiceTest {

    private static final String CORREO = "ana@correo.cl";
    private static final long AHORA = 1_800_000_000_000L;

    private CodigoRecuperacionRepository repositorio;
    private AuthClient authClient;
    private CorreoService correoService;
    private RecuperacionService servicio;

    @BeforeEach
    void preparar() {
        repositorio = mock(CodigoRecuperacionRepository.class);
        authClient = mock(AuthClient.class);
        correoService = mock(CorreoService.class);
        Clock reloj = Clock.fixed(Instant.ofEpochMilli(AHORA), ZoneOffset.UTC);
        servicio = new RecuperacionService(repositorio, authClient, correoService, reloj, 10, 5);
        when(repositorio.findByEmailAndUsadoFalse(anyString())).thenReturn(List.of());
    }

    @Test
    void correoNoRegistradoRespondeIgualPeroNoEnviaNada() {
        when(authClient.existe(CORREO)).thenReturn(false);

        assertEquals(RecuperacionService.MENSAJE_SOLICITUD, servicio.solicitar(CORREO));
        verify(correoService, never()).enviarCodigo(anyString(), anyString(), anyInt());
        verify(repositorio, never()).save(any());
    }

    @Test
    void correoRegistradoGuardaElHashYEnviaUnCodigoDeSeisDigitos() {
        when(authClient.existe(CORREO)).thenReturn(true);
        when(correoService.enviarCodigo(anyString(), anyString(), anyInt())).thenReturn(true);

        servicio.solicitar(CORREO);

        ArgumentCaptor<String> codigo = ArgumentCaptor.forClass(String.class);
        verify(correoService).enviarCodigo(eq(CORREO), codigo.capture(), eq(10));
        assertTrue(codigo.getValue().matches("\\d{6}"));

        ArgumentCaptor<CodigoRecuperacion> guardado = ArgumentCaptor.forClass(CodigoRecuperacion.class);
        verify(repositorio).save(guardado.capture());
        // Se guarda el hash, nunca el codigo
        assertEquals(RecuperacionService.hash(codigo.getValue()), guardado.getValue().getCodigoHash());
        assertEquals(AHORA + 10 * 60_000L, guardado.getValue().getExpiraEn());
    }

    @Test
    void codigoCorrectoCambiaLaClaveYQuedaUsado() {
        CodigoRecuperacion vigente = new CodigoRecuperacion(CORREO, RecuperacionService.hash("123456"), AHORA, AHORA + 60_000);
        when(repositorio.findTopByEmailAndUsadoFalseOrderByIdDesc(CORREO)).thenReturn(Optional.of(vigente));
        when(authClient.cambiarClave(CORREO, "nueva123")).thenReturn(true);

        assertEquals(RecuperacionService.MENSAJE_LISTO, servicio.restablecer(CORREO, "123456", "nueva123"));
        verify(authClient).cambiarClave(CORREO, "nueva123");
        assertTrue(vigente.isUsado());
    }

    @Test
    void codigoIncorrectoSumaUnIntentoYNoCambiaLaClave() {
        CodigoRecuperacion vigente = new CodigoRecuperacion(CORREO, RecuperacionService.hash("123456"), AHORA, AHORA + 60_000);
        when(repositorio.findTopByEmailAndUsadoFalseOrderByIdDesc(CORREO)).thenReturn(Optional.of(vigente));

        CodigoInvalidoException error = assertThrows(CodigoInvalidoException.class,
                () -> servicio.restablecer(CORREO, "000000", "nueva123"));

        assertEquals("El código no es correcto. Te quedan 4 intentos.", error.getMessage());
        assertEquals(1, vigente.getIntentos());
        verify(authClient, never()).cambiarClave(anyString(), anyString());
    }

    @Test
    void codigoVencidoSeRechaza() {
        CodigoRecuperacion vencido = new CodigoRecuperacion(CORREO, RecuperacionService.hash("123456"), AHORA - 700_000, AHORA - 1);
        when(repositorio.findTopByEmailAndUsadoFalseOrderByIdDesc(CORREO)).thenReturn(Optional.of(vencido));

        CodigoInvalidoException error = assertThrows(CodigoInvalidoException.class,
                () -> servicio.restablecer(CORREO, "123456", "nueva123"));

        assertEquals(RecuperacionService.CODIGO_VENCIDO, error.getMessage());
        verify(authClient, never()).cambiarClave(anyString(), anyString());
    }

    @Test
    void sinCodigoPedidoSeRechaza() {
        when(repositorio.findTopByEmailAndUsadoFalseOrderByIdDesc(CORREO)).thenReturn(Optional.empty());

        assertThrows(CodigoInvalidoException.class, () -> servicio.restablecer(CORREO, "123456", "nueva123"));
    }

    @Test
    void despuesDeCincoErroresElCodigoQuedaBloqueado() {
        CodigoRecuperacion vigente = new CodigoRecuperacion(CORREO, RecuperacionService.hash("123456"), AHORA, AHORA + 60_000);
        when(repositorio.findTopByEmailAndUsadoFalseOrderByIdDesc(CORREO)).thenReturn(Optional.of(vigente));
        for (int i = 0; i < 5; i++) {
            assertThrows(CodigoInvalidoException.class, () -> servicio.restablecer(CORREO, "000000", "nueva123"));
        }

        // Aunque ahora se escriba el codigo correcto, ya no sirve
        CodigoInvalidoException error = assertThrows(CodigoInvalidoException.class,
                () -> servicio.restablecer(CORREO, "123456", "nueva123"));
        assertEquals(RecuperacionService.CODIGO_BLOQUEADO, error.getMessage());
        verify(authClient, never()).cambiarClave(anyString(), anyString());
    }
}
