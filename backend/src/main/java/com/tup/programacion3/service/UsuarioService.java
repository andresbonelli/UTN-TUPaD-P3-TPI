package com.tup.programacion3.service;

import com.tup.programacion3.dto.usuario.UsuarioRequestDTO;
import com.tup.programacion3.dto.usuario.UsuarioResponseDTO;
import com.tup.programacion3.exception.EntidadExistenteException;

import java.util.List;

public interface UsuarioService {
    UsuarioResponseDTO save(UsuarioRequestDTO request) throws EntidadExistenteException;
    UsuarioResponseDTO findById(Long id);
    List<UsuarioResponseDTO> findAll();
    UsuarioResponseDTO update(UsuarioRequestDTO request, Long id);
    UsuarioResponseDTO updateRole(UsuarioRequestDTO request, Long id);
    void deleteById(Long id);
    UsuarioResponseDTO findByEmail(String email);
}
