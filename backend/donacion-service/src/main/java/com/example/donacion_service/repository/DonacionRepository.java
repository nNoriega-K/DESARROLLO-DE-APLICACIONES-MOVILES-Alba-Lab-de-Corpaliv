package com.example.donacion_service.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.donacion_service.model.Donacion;

@Repository
public interface DonacionRepository extends JpaRepository<Donacion, Long> {

    // Las mas nuevas primero (como el Historial de la app)
    List<Donacion> findByUsuarioOrderByCreadaEnDesc(String usuario);

    Optional<Donacion> findByIdAndUsuario(Long id, String usuario);
}
