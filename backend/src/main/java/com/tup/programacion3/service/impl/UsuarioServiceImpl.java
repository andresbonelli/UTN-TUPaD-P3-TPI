package com.tup.programacion3.service.impl;

import com.tup.programacion3.dto.usuario.UsuarioRequestDTO;
import com.tup.programacion3.dto.usuario.UsuarioResponseDTO;
import com.tup.programacion3.exception.EntidadExistenteException;
import com.tup.programacion3.model.entities.Usuario;
import com.tup.programacion3.repository.UsuarioRepository;
import com.tup.programacion3.service.UsuarioService;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class UsuarioServiceImpl extends AbstractService<Usuario> implements UsuarioService {

    private final UsuarioRepository repository;

    public UsuarioServiceImpl(UsuarioRepository repository) {
        super(repository, Usuario.class);
        this.repository = repository;
    }

    @Override
    @Transactional
    public UsuarioResponseDTO save(UsuarioRequestDTO request) throws EntidadExistenteException {
        Optional<Usuario> existente = repository.findByMail(request.mail().toLowerCase());
        if (existente.isPresent()) {
            throw new EntidadExistenteException("Ya existe un usuario registrado con ese mail");
        }
        Usuario usuario = repository.save(request.toEntity());
        log.info("Usuario creado: {}", usuario);
        return UsuarioResponseDTO.toDto(usuario);
    }

    @Override
    public UsuarioResponseDTO findById(Long id) {
        Usuario usuario = obtener(id);
        return UsuarioResponseDTO.toDto(usuario);
    }

    @Override
    public List<UsuarioResponseDTO> findAll() {
        return repository.findAll().stream().filter(u -> !u.isEliminado()).map(UsuarioResponseDTO::toDto).toList();
    }

    @Override
    @Transactional
    public UsuarioResponseDTO update(UsuarioRequestDTO request, Long id) {
        Usuario usuario = obtener(id);
        request.applyTo(usuario);
        repository.save(usuario);
        log.info("Usuario modificado: {}", usuario);
        return UsuarioResponseDTO.toDto(usuario);
    }

    @Override
    @Transactional
    public UsuarioResponseDTO updateRole(UsuarioRequestDTO request, Long id) {
        Usuario usuario = obtener(id);
        usuario.setRol(request.rol());
        repository.save(usuario);
        log.info("Rol de usuario modificado: {}", usuario);
        return UsuarioResponseDTO.toDto(usuario);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        delete(id);
    }

    @Override
    public UsuarioResponseDTO findByEmail(String email) {
        return repository.findByMail(email.toLowerCase())
                .filter(usuario -> !usuario.isEliminado())
                .map(UsuarioResponseDTO::toDto)
                .orElse(null);
    }

}
