package com.example.donacion_service.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.donacion_service.dto.DonacionDTO;
import com.example.donacion_service.model.Donacion;
import com.example.donacion_service.service.DonacionService;

import jakarta.validation.Valid;

// Entrada por el gateway: http://localhost:9090/donaciones (requiere JWT).
// El usuario sale del token (subject = correo con el que hizo login).
@RestController
@RequestMapping("/donaciones")
public class DonacionController {

    private final DonacionService donacionService;

    public DonacionController(DonacionService donacionService) {
        this.donacionService = donacionService;
    }

    // Formulario de Donaciones de la app
    @PostMapping
    public ResponseEntity<DonacionDTO> crearDonacion(@Valid @RequestBody DonacionDTO donacionDto,
                                                     @AuthenticationPrincipal Jwt jwt) {
        Donacion creada = donacionService.crear(donacionDto.toModel(), jwt.getSubject());
        return ResponseEntity.status(HttpStatus.CREATED).body(DonacionDTO.fromModel(creada));
    }

    // Historial de la app
    @GetMapping
    public ResponseEntity<List<DonacionDTO>> listarDonaciones(@AuthenticationPrincipal Jwt jwt) {
        List<DonacionDTO> dtos = donacionService.listarDe(jwt.getSubject()).stream()
                .map(DonacionDTO::fromModel)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DonacionDTO> obtenerDonacion(@PathVariable Long id,
                                                       @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(DonacionDTO.fromModel(donacionService.obtener(id, jwt.getSubject())));
    }

    // Boton "Editar" del Historial de la app -> 200 con la donacion cambiada
    // (400 si los datos no son validos, 404 si no existe o es de otro usuario)
    @PutMapping("/{id}")
    public ResponseEntity<DonacionDTO> actualizarDonacion(@PathVariable Long id,
                                                         @Valid @RequestBody DonacionDTO donacionDto,
                                                         @AuthenticationPrincipal Jwt jwt) {
        Donacion cambiada = donacionService.actualizar(id, donacionDto.toModel(), jwt.getSubject());
        return ResponseEntity.ok(DonacionDTO.fromModel(cambiada));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarDonacion(@PathVariable Long id,
                                                 @AuthenticationPrincipal Jwt jwt) {
        donacionService.eliminar(id, jwt.getSubject());
        return ResponseEntity.noContent().build();
    }
}
