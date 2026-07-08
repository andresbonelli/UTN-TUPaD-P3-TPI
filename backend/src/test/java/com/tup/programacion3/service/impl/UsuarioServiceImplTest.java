package com.tup.programacion3.service.impl;

import com.tup.programacion3.dto.usuario.UsuarioRequestDTO;
import com.tup.programacion3.dto.usuario.UsuarioResponseDTO;
import com.tup.programacion3.exception.EntidadExistenteException;
import com.tup.programacion3.model.entities.Usuario;
import com.tup.programacion3.model.enums.Rol;
import com.tup.programacion3.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceImplTest {

    @Mock
    private UsuarioRepository repository;

    @InjectMocks
    private UsuarioServiceImpl service;

    private Usuario testUsuario;
    private UsuarioResponseDTO testResponse;
    private UsuarioRequestDTO testRequest;

    @BeforeEach
    void setUp() {
        testUsuario = Usuario.builder()
                .id(1L)
                .nombre("Test")
                .apellido("User")
                .mail("test@user.com")
                .celular("1234567890")
                .hashClave("hashedPassword")
                .rol(Rol.USUARIO)
                .createdAt(LocalDateTime.now())
                .eliminado(false)
                .build();

        testResponse = new UsuarioResponseDTO(
                testUsuario.getId(),
                testUsuario.getNombre(),
                testUsuario.getApellido(),
                testUsuario.getMail(),
                testUsuario.getCelular(),
                testUsuario.getRol()
        );

        testRequest = new UsuarioRequestDTO(
                testUsuario.getNombre(),
                testUsuario.getApellido(),
                testUsuario.getMail(),
                testUsuario.getCelular(),
                "plainPassword",
                testUsuario.getRol()
        );
    }

    @Test
    void save() throws EntidadExistenteException {
        // Arrange
        when(repository.findByMailAndEliminadoIsFalse(testRequest.mail())).thenReturn(Optional.empty());
        when(repository.save(any(Usuario.class))).thenReturn(testUsuario);
        // Act
        var result = service.save(testRequest);
        // Assert
        assertNotNull(result);
        assertEquals(testResponse, result);
    }

    @Test
    void save_existente() {
        // Arrange
        when(repository.findByMailAndEliminadoIsFalse(testRequest.mail())).thenReturn(Optional.of(testUsuario));
        // Act & Assert
        assertThrows(EntidadExistenteException.class, () -> service.save(testRequest));
    }

    @Test
    void findById() {
        // Arrange
        when(repository.findById(testUsuario.getId())).thenReturn(Optional.of(testUsuario));
        // Act
        var result = service.findById(testUsuario.getId());
        // Assert
        assertNotNull(result);
        assertEquals(testResponse, result);
    }


    @Test
    void findAll() {
        // Arrange
        when(repository.findAll()).thenReturn(Collections.singletonList(testUsuario));
        // Act
        var result = service.findAll();
        // Assert
        assertNotNull(result);
        assertEquals(testResponse, result.getFirst());
    }

    @Test
    void update() {
        // Arrange
        when(repository.findById(testUsuario.getId())).thenReturn(Optional.of(testUsuario));
        when(repository.save(any(Usuario.class))).thenReturn(testUsuario);
        // Act
        var result = service.update(testRequest, testUsuario.getId());
        // Assert
        assertNotNull(result);
        assertEquals(testResponse, result);
    }

    @Test
    void deleteById() {
        // Arrange
        when(repository.findById(testUsuario.getId())).thenReturn(Optional.of(testUsuario));
        // Act
        service.deleteById(testUsuario.getId());
        // Assert
        assertTrue(testUsuario.isEliminado());
    }

    @Test
    void updateRole() {
        // Arrange
        var request = new UsuarioRequestDTO(null, null, null, null, null, Rol.ADMIN);
        testUsuario.setRol(Rol.ADMIN);
        when(repository.findById(testUsuario.getId())).thenReturn(Optional.of(testUsuario));
        when(repository.save(any(Usuario.class))).thenReturn(testUsuario);
        // Act
        var result = service.updateRole(request, testUsuario.getId());
        // Assert
        assertNotNull(result);
        assertEquals(Rol.ADMIN, result.rol());
    }

    @Test
    void findByEmail() {
        // Arrange
        when(repository.findByMailAndEliminadoIsFalse(testUsuario.getMail())).thenReturn(Optional.of(testUsuario));
        // Act
        var result = service.findByEmail(testUsuario.getMail());
        // Assert
        assertNotNull(result);
        assertEquals(testResponse, result);
    }
}