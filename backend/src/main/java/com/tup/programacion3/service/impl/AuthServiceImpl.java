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
import com.tup.programacion3.service.AuthService;
import com.tup.programacion3.service.UsuarioService;
import com.tup.programacion3.utils.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UsuarioService usuarioService;
    private final UsuarioRepository usuarioRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    private static final String TOKEN_TYPE = "Bearer";
    private static final String TOKEN_SCOPE = "message:read";

    @Override
    public UsuarioResponseDTO registro(UsuarioRegistroRequestDTO request) throws EntidadExistenteException {
        if (!request.clave().equals(request.confirmarClave())) {
            throw new IllegalArgumentException("Las claves no coinciden");
        }
        return usuarioService.save(new UsuarioRequestDTO(
                request.nombre(),
                request.apellido(),
                request.mail(),
                request.celular(),
                passwordEncoder.encode(request.clave()),
                Rol.USUARIO
        ));
    }

    @Override
    public LoginResponseDTO login(LoginRequestDTO request) throws CredencialesInvalidasException {
        Optional<Usuario> usuario = usuarioRepository.findByMail(request.mail());
        if (usuario.isEmpty() || usuario.get().isEliminado()) {
            throw new CredencialesInvalidasException();
        }
        verificarClave(request, usuario.get());
        String accessToken = jwtUtil.createToken(UsuarioResponseDTO.toDto(usuario.get()));
        return new LoginResponseDTO(
                accessToken,
                jwtUtil.getExpirationTime(),
                TOKEN_TYPE,
                TOKEN_SCOPE
        );
    }

    private void verificarClave(LoginRequestDTO request, Usuario usuario) throws CredencialesInvalidasException {
        if (!passwordEncoder.matches(request.clave(), usuario.getHashClave())) {
            throw new CredencialesInvalidasException();
        }
    }
}
