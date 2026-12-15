package com.example.recuperacion_service.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.recuperacion_service.model.CodigoRecuperacion;

@Repository
public interface CodigoRecuperacionRepository extends JpaRepository<CodigoRecuperacion, Long> {

    // El codigo vigente de un correo: el ultimo que se pidio y que no se ha usado
    Optional<CodigoRecuperacion> findTopByEmailAndUsadoFalseOrderByIdDesc(String email);

    // Al pedir un codigo nuevo, los anteriores sin usar se anulan
    List<CodigoRecuperacion> findByEmailAndUsadoFalse(String email);
}
