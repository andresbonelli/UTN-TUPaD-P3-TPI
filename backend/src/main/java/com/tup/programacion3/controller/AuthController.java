package com.tup.programacion3.controller;

import com.tup.programacion3.dto.auth.LoginRequestDTO;
import com.tup.programacion3.dto.auth.LoginResponseDTO;
import com.tup.programacion3.dto.usuario.UsuarioRegistroRequestDTO;
import com.tup.programacion3.dto.usuario.UsuarioResponseDTO;
import com.tup.programacion3.exception.CredencialesInvalidasException;
import com.tup.programacion3.exception.EntidadExistenteException;
import com.tup.programacion3.service.AuthService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Login y registro", description = "Gestión de recursos de autorización")
class AuthController {

    private final AuthService service;

    @PostMapping("/registro")
    public ResponseEntity<UsuarioResponseDTO> registro(@Valid @RequestBody UsuarioRegistroRequestDTO request) throws EntidadExistenteException {
        return ResponseEntity.ok(service.registro(request));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) throws CredencialesInvalidasException {
        return ResponseEntity.ok(service.login(request));
    }
}
