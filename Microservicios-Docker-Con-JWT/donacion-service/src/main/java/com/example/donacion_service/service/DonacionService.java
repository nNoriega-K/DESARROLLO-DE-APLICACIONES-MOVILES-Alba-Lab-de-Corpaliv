package com.example.donacion_service.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.example.donacion_service.exception.ResourceNotFoundException;
import com.example.donacion_service.model.Donacion;
import com.example.donacion_service.repository.DonacionRepository;

@Service
public class DonacionService {

    public static final String ESTADO_RECIBIDA = "RECIBIDA";

    private final DonacionRepository donacionRepository;

    public DonacionService(DonacionRepository donacionRepository) {
        this.donacionRepository = donacionRepository;
    }

    // Guarda la donacion a nombre del usuario del token. Id, fecha de registro y estado los define el servidor.
    public Donacion crear(Donacion donacion, String usuario) {
        donacion.setId(null);
        donacion.setUsuario(usuario);
        donacion.setNombre(donacion.getNombre().trim());
        donacion.setCorreo(donacion.getCorreo().trim());
        donacion.setCreadaEn(System.currentTimeMillis());
        donacion.setEstado(ESTADO_RECIBIDA);
        return donacionRepository.save(donacion);
    }

    // Cada usuario ve solo sus donaciones
    public List<Donacion> listarDe(String usuario) {
        return donacionRepository.findByUsuarioOrderByCreadaEnDesc(usuario);
    }

    public Donacion obtener(Long id, String usuario) {
        return donacionRepository.findByIdAndUsuario(id, usuario)
                .orElseThrow(() -> new ResourceNotFoundException("Donación no encontrada: " + id));
    }

    // PUT: cambia los datos de la donacion. El id, el usuario dueño, la fecha de registro
    // y el estado no se tocan. 404 si no existe o es de otro usuario.
    public Donacion actualizar(Long id, Donacion datos, String usuario) {
        Donacion actual = obtener(id, usuario);
        actual.setNombre(datos.getNombre().trim());
        actual.setCorreo(datos.getCorreo().trim());
        actual.setMonto(datos.getMonto());
        actual.setUbicacion(datos.getUbicacion().trim());
        actual.setFechaCargo(datos.getFechaCargo());
        return donacionRepository.save(actual);
    }

    public void eliminar(Long id, String usuario) {
        donacionRepository.delete(obtener(id, usuario));
    }
}
