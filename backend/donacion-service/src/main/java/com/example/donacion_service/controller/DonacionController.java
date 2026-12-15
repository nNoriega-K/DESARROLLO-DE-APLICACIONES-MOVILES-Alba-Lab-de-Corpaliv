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

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

// Entrada por el gateway: http://localhost:9090/donaciones (requiere JWT).
// El usuario sale del token (subject = correo con el que hizo login).
@RestController
@RequestMapping("/donaciones")
@Tag(name = "Donaciones", description = "Cada usuario ve, edita y borra solo sus donaciones (el usuario sale del token)")
public class DonacionController {

    private final DonacionService donacionService;

    public DonacionController(DonacionService donacionService) {
        this.donacionService = donacionService;
    }

    // Formulario de Donaciones de la app
    @Operation(summary = "Registrar donacion", description = "Queda a nombre del usuario del token, con estado RECIBIDA. No se envia tarjeta ni CVV.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Donacion registrada"),
        @ApiResponse(responseCode = "400", description = "Datos invalidos (el mensaje dice que campo)"),
        @ApiResponse(responseCode = "401", description = "Sin token o token vencido")
    })
    @PostMapping
    public ResponseEntity<DonacionDTO> crearDonacion(@Valid @RequestBody DonacionDTO donacionDto,
                                                     @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        Donacion creada = donacionService.crear(donacionDto.toModel(), jwt.getSubject());
        return ResponseEntity.status(HttpStatus.CREATED).body(DonacionDTO.fromModel(creada));
    }

    // Historial de la app
    @Operation(summary = "Listar mis donaciones", description = "Historial del usuario del token, mas nuevas primero.")
    @ApiResponse(responseCode = "200", description = "Lista de donaciones")
    @GetMapping
    public ResponseEntity<List<DonacionDTO>> listarDonaciones(@Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        List<DonacionDTO> dtos = donacionService.listarDe(jwt.getSubject()).stream()
                .map(DonacionDTO::fromModel)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    @Operation(summary = "Ver una donacion")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "La donacion"),
        @ApiResponse(responseCode = "404", description = "No existe o es de otro usuario")
    })
    @GetMapping("/{id}")
    public ResponseEntity<DonacionDTO> obtenerDonacion(@Parameter(description = "Id de la donacion", example = "1") @PathVariable Long id,
                                                       @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(DonacionDTO.fromModel(donacionService.obtener(id, jwt.getSubject())));
    }

    // Boton "Editar" del Historial de la app -> 200 con la donacion cambiada
    // (400 si los datos no son validos, 404 si no existe o es de otro usuario)
    @Operation(summary = "Editar donacion", description = "Cambia nombre, correo, monto, ubicacion y fecha. Mismas reglas que al registrar.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Donacion actualizada"),
        @ApiResponse(responseCode = "400", description = "Datos invalidos (el mensaje dice que campo)"),
        @ApiResponse(responseCode = "404", description = "No existe o es de otro usuario")
    })
    @PutMapping("/{id}")
    public ResponseEntity<DonacionDTO> actualizarDonacion(@Parameter(description = "Id de la donacion", example = "1") @PathVariable Long id,
                                                         @Valid @RequestBody DonacionDTO donacionDto,
                                                         @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        Donacion cambiada = donacionService.actualizar(id, donacionDto.toModel(), jwt.getSubject());
        return ResponseEntity.ok(DonacionDTO.fromModel(cambiada));
    }

    @Operation(summary = "Eliminar donacion")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Donacion eliminada"),
        @ApiResponse(responseCode = "404", description = "No existe o es de otro usuario")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarDonacion(@Parameter(description = "Id de la donacion", example = "1") @PathVariable Long id,
                                                 @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        donacionService.eliminar(id, jwt.getSubject());
        return ResponseEntity.noContent().build();
    }
}
