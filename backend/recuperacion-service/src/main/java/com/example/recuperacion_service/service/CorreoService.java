package com.example.recuperacion_service.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

// Envia el codigo por correo. En Docker el servidor de correo es Mailpit (un buzon de prueba):
// los correos NO salen a internet, se ven en http://localhost:8025.
@Service
public class CorreoService {

    private static final Logger log = LoggerFactory.getLogger(CorreoService.class);

    private final JavaMailSender mailSender;
    private final String remitente;

    public CorreoService(JavaMailSender mailSender,
                         @Value("${recuperacion.correo-remitente}") String remitente) {
        this.mailSender = mailSender;
        this.remitente = remitente;
    }

    // Devuelve false si no se pudo enviar (el codigo igual queda guardado)
    public boolean enviarCodigo(String email, String codigo, int minutosValidez) {
        SimpleMailMessage mensaje = new SimpleMailMessage();
        mensaje.setFrom(remitente);
        mensaje.setTo(email);
        mensaje.setSubject("Alba Lab - Código para recuperar tu contraseña");
        mensaje.setText(
                "Hola,\n\n"
                + "Recibimos una solicitud para cambiar la contraseña de tu cuenta de Alba Lab.\n\n"
                + "Tu código es: " + codigo + "\n\n"
                + "Escríbelo en la app junto con tu nueva contraseña. Vence en " + minutosValidez + " minutos "
                + "y sirve una sola vez.\n\n"
                + "Si no fuiste tú, ignora este correo: tu contraseña no cambiará.\n\n"
                + "CORPALIV - Red Sociolaboral Alba Lab");
        try {
            mailSender.send(mensaje);
            log.info("Codigo de recuperacion enviado a {}", email);
            return true;
        } catch (MailException e) {
            log.error("No se pudo enviar el correo a {}: {}", email, e.getMessage());
            return false;
        }
    }
}
