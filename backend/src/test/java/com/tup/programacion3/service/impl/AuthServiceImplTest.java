package com.tup.programacion3.service.impl;

import com.tup.programacion3.dto.auth.LoginRequestDTO;
import com.tup.programacion3.dto.auth.LoginResponseDTO;
import com.tup.programacion3.dto.usuario.UsuarioRegistroRequestDTO;
import com.tup.programacion3.dto.usuario.UsuarioRequestDTO;
import com.tup.programacion3.dto.usuario.UsuarioResponseDTO;
import com.tup.programacion3.exception.CredencialesInvalidasException;
import com.tup.programacion3.exception.EntidadExistenteException;
import com.tup.programacion3.model.entities.Usuario;
import com.tup.programacion3.model.enums.Rol;
import com.tup.programacion3.repository.UsuarioRepository;
import com.tup.programacion3.service.UsuarioService;
import com.tup.programacion3.utils.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AuthServiceImplTest {

    @Mock
    private UsuarioService usuarioService;

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthServiceImpl service;

    private Usuario testUsuario;
    private UsuarioRegistroRequestDTO registroRequest;
    private LoginRequestDTO loginRequest;
    private UsuarioResponseDTO usuarioResponse;

    @BeforeEach
    void setUp() {
        testUsuario = Usuario.builder()
                .id(1L)
                .nombre("Test")
                .apellido("User")
                .mail("test@test.com")
                .celular("1234567890")
                .hashClave("hashedPassword")
                .rol(Rol.USUARIO)
                .eliminado(false)
                .build();

        registroRequest = new UsuarioRegistroRequestDTO(
                "Test",
                "User",
                "test@test.com",
                "1234567890",
                "password",
                "password"
        );

        loginRequest = new LoginRequestDTO(
                "test@test.com",
                "password"
        );

        usuarioResponse = new UsuarioResponseDTO(
                1L, "Test", "User", "test@test.com", "1234567890", Rol.USUARIO
        );
    }

    @Test
    void registro_Exito() throws EntidadExistenteException {
        // Arrange
        when(passwordEncoder.encode(registroRequest.clave())).thenReturn("hashedPassword");
        when(usuarioService.save(any(UsuarioRequestDTO.class))).thenReturn(usuarioResponse);
        // Act
        UsuarioResponseDTO result = service.registro(registroRequest);
        // Assert
        assertNotNull(result);
        assertEquals(usuarioResponse, result);
    }

    @Test
    void registro_ClavesNoCoinciden() {
        // Arrange
        UsuarioRegistroRequestDTO requestConError = new UsuarioRegistroRequestDTO(
                "Test", "User", "test@test.com", "1234567890", "password", "wrongPassword"
        );
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> service.registro(requestConError));
    }

    @Test
    void registro_UsuarioExistente() throws EntidadExistenteException {
        // Arrange
        when(passwordEncoder.encode(registroRequest.clave())).thenReturn("hashedPassword");
        when(usuarioService.save(any(UsuarioRequestDTO.class))).thenThrow(new EntidadExistenteException("Email ya en uso"));
        // Act & Assert
        assertThrows(EntidadExistenteException.class, () -> service.registro(registroRequest));
    }

    @Test
    void login_Exito() throws CredencialesInvalidasException {
        // Arrange
        when(usuarioRepository.findByMailAndEliminadoIsFalse(loginRequest.mail())).thenReturn(Optional.of(testUsuario));
        when(passwordEncoder.matches(loginRequest.clave(), testUsuario.getHashClave())).thenReturn(true);
        when(jwtUtil.createToken(any(UsuarioResponseDTO.class))).thenReturn("mockedToken");
        when(jwtUtil.getExpirationTime()).thenReturn(3600000L);
        // Act
        LoginResponseDTO result = service.login(loginRequest);
        // Assert
        assertNotNull(result);
        assertEquals("mockedToken", result.access_token());
        assertEquals("Bearer", result.token_type());
        assertEquals(3600000L, result.expires_in());
    }

    @Test
    void login_UsuarioNoEncontrado() {
        // Arrange
        when(usuarioRepository.findByMailAndEliminadoIsFalse(loginRequest.mail())).thenReturn(Optional.empty());
        // Act & Assert
        assertThrows(CredencialesInvalidasException.class, () -> service.login(loginRequest));
    }

    @Test
    void login_UsuarioEliminado() {
        // Arrange
        testUsuario.borradoLogico();
        when(usuarioRepository.findByMailAndEliminadoIsFalse(loginRequest.mail())).thenReturn(Optional.of(testUsuario));
        // Act & Assert
        assertThrows(CredencialesInvalidasException.class, () -> service.login(loginRequest));
    }

    @Test
    void login_ClaveIncorrecta() {
        // Arrange
        when(usuarioRepository.findByMailAndEliminadoIsFalse(loginRequest.mail())).thenReturn(Optional.of(testUsuario));
        when(passwordEncoder.matches(loginRequest.clave(), testUsuario.getHashClave())).thenReturn(false);
        // Act & Assert
        assertThrows(CredencialesInvalidasException.class, () -> service.login(loginRequest));
    }
}
