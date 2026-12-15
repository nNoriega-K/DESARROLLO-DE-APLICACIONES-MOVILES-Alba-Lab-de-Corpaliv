package com.example.recuperacion_service.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.util.HexFormat;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.example.recuperacion_service.exception.CodigoInvalidoException;
import com.example.recuperacion_service.model.CodigoRecuperacion;
import com.example.recuperacion_service.repository.CodigoRecuperacionRepository;

// Logica de la recuperacion de contrasena.
//
// Paso 1 - solicitar(email):
//   si el correo existe en auth-service, se crea un codigo de 6 digitos, se guarda su hash
//   (vence en 10 minutos) y se envia por correo. La respuesta es SIEMPRE la misma, exista o no
//   el correo, para que nadie pueda averiguar que correos estan registrados.
//
// Paso 2 - restablecer(email, codigo, claveNueva):
//   se revisa el ultimo codigo del correo (que exista, no este usado, no haya vencido y no este
//   bloqueado por intentos). Si esta bien, se pide a auth-service que cambie la contrasena
//   y el codigo queda usado (sirve una sola vez).
@Service
public class RecuperacionService {

    private static final Logger log = LoggerFactory.getLogger(RecuperacionService.class);

    public static final String MENSAJE_SOLICITUD =
            "Si el correo está registrado, te enviamos un código. Revisa tu bandeja de entrada.";
    public static final String MENSAJE_LISTO =
            "Tu contraseña se cambió. Ya puedes iniciar sesión con la nueva.";
    static final String CODIGO_NO_VALIDO = "El código no es válido o ya se usó. Pide uno nuevo.";
    static final String CODIGO_VENCIDO = "El código venció. Pide uno nuevo.";
    static final String CODIGO_BLOQUEADO = "Escribiste mal el código demasiadas veces. Pide uno nuevo.";

    private final CodigoRecuperacionRepository repositorio;
    private final AuthClient authClient;
    private final CorreoService correoService;
    private final Clock reloj;
    private final int minutosValidez;
    private final int intentosMaximos;
    private final SecureRandom azar = new SecureRandom();

    public RecuperacionService(CodigoRecuperacionRepository repositorio,
                               AuthClient authClient,
                               CorreoService correoService,
                               Clock reloj,
                               @Value("${recuperacion.minutos-validez:10}") int minutosValidez,
                               @Value("${recuperacion.intentos-maximos:5}") int intentosMaximos) {
        this.repositorio = repositorio;
        this.authClient = authClient;
        this.correoService = correoService;
        this.reloj = reloj;
        this.minutosValidez = minutosValidez;
        this.intentosMaximos = intentosMaximos;
    }

    public String solicitar(String email) {
        String correo = email.trim();
        if (!authClient.existe(correo)) {
            log.info("Solicitud de recuperacion para un correo no registrado");
            return MENSAJE_SOLICITUD;
        }

        // Los codigos anteriores que no se usaron dejan de servir
        repositorio.findByEmailAndUsadoFalse(correo).forEach(anterior -> {
            anterior.marcarUsado();
            repositorio.save(anterior);
        });

        String codigo = String.format("%06d", azar.nextInt(1_000_000));
        long ahora = reloj.millis();
        repositorio.save(new CodigoRecuperacion(correo, hash(codigo), ahora, ahora + minutosValidez * 60_000L));

        if (!correoService.enviarCodigo(correo, codigo, minutosValidez)) {
            // Solo para pruebas locales: si el buzon (Mailpit) no esta encendido, el codigo queda en el log
            // (docker compose logs recuperacion-service). En un sistema real esto no se haria.
            log.warn("Correo no enviado. Codigo de prueba para {}: {}", correo, codigo);
        }
        return MENSAJE_SOLICITUD;
    }

    // Sin @Transactional a proposito: si el codigo esta mal, el intento fallido debe quedar
    // guardado aunque despues se lance la excepcion.
    public String restablecer(String email, String codigo, String claveNueva) {
        String correo = email.trim();
        CodigoRecuperacion vigente = repositorio.findTopByEmailAndUsadoFalseOrderByIdDesc(correo)
                .orElseThrow(() -> new CodigoInvalidoException(CODIGO_NO_VALIDO));

        if (vigente.vencido(reloj.millis())) {
            throw new CodigoInvalidoException(CODIGO_VENCIDO);
        }
        if (vigente.getIntentos() >= intentosMaximos) {
            throw new CodigoInvalidoException(CODIGO_BLOQUEADO);
        }
        if (!mismoHash(hash(codigo.trim()), vigente.getCodigoHash())) {
            vigente.sumarIntento();
            repositorio.save(vigente);
            int quedan = intentosMaximos - vigente.getIntentos();
            if (quedan <= 0) {
                throw new CodigoInvalidoException(CODIGO_BLOQUEADO);
            }
            throw new CodigoInvalidoException("El código no es correcto. Te quedan " + quedan
                    + (quedan == 1 ? " intento." : " intentos."));
        }

        // Codigo correcto: se cambia la contrasena en auth-service y el codigo queda usado
        boolean cambiada = authClient.cambiarClave(correo, claveNueva);
        vigente.marcarUsado();
        repositorio.save(vigente);
        if (!cambiada) {
            throw new CodigoInvalidoException(CODIGO_NO_VALIDO);
        }
        log.info("Contrasena restablecida para {}", correo);
        return MENSAJE_LISTO;
    }

    static String hash(String texto) {
        try {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(sha.digest(texto.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }

    // Comparacion en tiempo constante (no revela cuantos caracteres coinciden)
    private static boolean mismoHash(String a, String b) {
        return MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
    }
}
