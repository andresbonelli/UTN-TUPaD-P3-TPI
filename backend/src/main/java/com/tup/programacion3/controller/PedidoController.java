package com.tup.programacion3.controller;

import com.tup.programacion3.controller.validation.OnCreate;
import com.tup.programacion3.controller.validation.OnUpdate;
import com.tup.programacion3.controller.validation.OnUpdateStatus;
import com.tup.programacion3.dto.pedido.PedidoRequestDTO;
import com.tup.programacion3.dto.pedido.PedidoResponseDTO;
import com.tup.programacion3.service.PedidoService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/pedidos")
@RequiredArgsConstructor
@Tag(name = "Pedidos", description = "Gestión de Pedidos")
@SecurityRequirement(name = "bearerAuth")
public class PedidoController {

    private final PedidoService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<List<PedidoResponseDTO>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @pedidoSecurity.esPropietario(#id, authentication)")
    public ResponseEntity<PedidoResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/usuario")
    @PreAuthorize("hasAnyRole('ADMIN', 'USUARIO')")
    public ResponseEntity<List<PedidoResponseDTO>> findByUsuario(Authentication authentication) {
        long usuarioId = Long.parseLong((String) authentication.getPrincipal());
        return ResponseEntity.ok(service.findByUsuarioId(usuarioId));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USUARIO')")
    public ResponseEntity<PedidoResponseDTO> create(
            @Validated(OnCreate.class) @RequestBody PedidoRequestDTO request,
            Authentication authentication
    ) {
        long usuarioId = Long.parseLong((String) authentication.getPrincipal());
        return ResponseEntity.ok(service.save(request, usuarioId));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @pedidoSecurity.esPropietario(#id, authentication)")
    public ResponseEntity<PedidoResponseDTO> update(@PathVariable Long id, @Validated(OnUpdate.class) @RequestBody PedidoRequestDTO request) {
        return ResponseEntity.ok(service.update(request, id));
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PedidoResponseDTO> updateStatus(@PathVariable Long id, @Validated(OnUpdateStatus.class) @RequestBody PedidoRequestDTO request) {
        return ResponseEntity.ok(service.update(request, id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
