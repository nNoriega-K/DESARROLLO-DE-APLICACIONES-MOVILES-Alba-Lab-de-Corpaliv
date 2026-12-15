package com.example.auth.service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import com.example.auth.model.User;
import com.example.auth.repository.UserRepository;

// Modificar perfil: ver y cambiar nombre y telefono, y cambiar la contrasena.
// El usuario se identifica con el correo que viene dentro del JWT (nunca con un id enviado por la app),
// asi cada persona solo puede ver y cambiar su propio perfil.
// El correo no se puede cambiar: es el "dueno" de las donaciones en donacion-service.
@Service
public class PerfilService {

    public static final int NOMBRE_MIN = 3;
    public static final int NOMBRE_MAX = 60;
    public static final int CLAVE_MIN = 4;
    public static final int CLAVE_MAX = 64;

    // Letras (con tildes y n), espacios, apostrofes y guiones. Mismas reglas que PerfilValidator en la app.
    private static final Pattern NOMBRE = Pattern.compile("^[\\p{L} '\\-]+$");
    // Celular chileno sin +56: 9 digitos que empiezan con 9 (ej. 912345678)
    private static final Pattern TELEFONO = Pattern.compile("^9\\d{8}$");

    private final UserRepository userRepository;
    private final HashService hashService;

    public PerfilService(UserRepository userRepository, HashService hashService) {
        this.userRepository = userRepository;
        this.hashService = hashService;
    }

    // null si el usuario del token ya no existe
    public User buscar(String email) {
        return userRepository.findByEmail(email);
    }

    // Lo que se entrega a la app (nunca la contrasena)
    public Map<String, String> aRespuesta(User user) {
        Map<String, String> resp = new LinkedHashMap<>();
        resp.put("email", user.getEmail());
        resp.put("nombre", user.getNombre());
        resp.put("telefono", user.getTelefono());
        resp.put("role", user.getRole());
        return resp;
    }

    // Devuelve el mensaje de error, o null si los datos estan bien y se guardaron
    public String actualizarDatos(User user, String nombre, String telefono) {
        String limpioNombre = nombre == null ? "" : nombre.trim().replaceAll("\\s+", " ");
        String limpioTelefono = telefono == null ? "" : telefono.replaceAll("[\\s-]", "");

        if (limpioNombre.length() < NOMBRE_MIN) {
            return "El nombre debe tener al menos " + NOMBRE_MIN + " letras";
        }
        if (limpioNombre.length() > NOMBRE_MAX) {
            return "El nombre no puede superar los " + NOMBRE_MAX + " caracteres";
        }
        if (!NOMBRE.matcher(limpioNombre).matches()) {
            return "El nombre solo puede tener letras y espacios";
        }
        if (!limpioTelefono.isEmpty() && !TELEFONO.matcher(limpioTelefono).matches()) {
            return "El teléfono debe tener 9 dígitos y empezar con 9";
        }

        user.setNombre(limpioNombre);
        user.setTelefono(limpioTelefono.isEmpty() ? null : limpioTelefono);
        userRepository.save(user);
        return null;
    }

    // Devuelve el mensaje de error, o null si la contrasena se cambio
    public String cambiarClave(User user, String claveActual, String claveNueva) {
        if (claveActual == null || !hashService.sha1(claveActual).equals(user.getPassword())) {
            return "La contraseña actual no es correcta";
        }
        if (claveNueva == null || claveNueva.length() < CLAVE_MIN) {
            return "La nueva contraseña debe tener al menos " + CLAVE_MIN + " caracteres";
        }
        if (claveNueva.length() > CLAVE_MAX) {
            return "La nueva contraseña no puede superar los " + CLAVE_MAX + " caracteres";
        }
        if (claveNueva.equals(claveActual)) {
            return "La nueva contraseña debe ser distinta de la actual";
        }

        user.setPassword(hashService.sha1(claveNueva));
        userRepository.save(user);
        return null;
    }
}
