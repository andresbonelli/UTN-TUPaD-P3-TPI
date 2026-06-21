package com.tup.programacion3.controller;

import com.tup.programacion3.controller.validation.OnCreate;
import com.tup.programacion3.controller.validation.OnUpdate;
import com.tup.programacion3.dto.categoria.CategoriaRequestDTO;
import com.tup.programacion3.dto.categoria.CategoriaResponseDTO;
import com.tup.programacion3.exception.EntidadExistenteException;
import com.tup.programacion3.service.CategoriaService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categorias")
@RequiredArgsConstructor
@Tag(name = "Categorías", description = "Gestión de categorías")
@SecurityRequirement(name = "bearerAuth")
public class CategoriaController {

    private final CategoriaService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USUARIO')")
    public ResponseEntity<List<CategoriaResponseDTO>> findAll() {
        return ResponseEntity.ok(service.findAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USUARIO')")
    public ResponseEntity<CategoriaResponseDTO> findById(@PathVariable Long id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CategoriaResponseDTO> create(@Validated(OnCreate.class) @RequestBody CategoriaRequestDTO request) throws EntidadExistenteException {
        return ResponseEntity.ok(service.save(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<CategoriaResponseDTO> update(@PathVariable Long id, @Validated(OnUpdate.class) @RequestBody CategoriaRequestDTO request) throws EntidadExistenteException {
        return ResponseEntity.ok(service.update(request, id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }

}
