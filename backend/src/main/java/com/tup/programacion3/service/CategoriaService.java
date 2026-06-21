package com.tup.programacion3.service;

import com.tup.programacion3.dto.categoria.CategoriaRequestDTO;
import com.tup.programacion3.dto.categoria.CategoriaResponseDTO;
import com.tup.programacion3.exception.EntidadExistenteException;

import java.util.List;

public interface CategoriaService {
    CategoriaResponseDTO save(CategoriaRequestDTO request) throws EntidadExistenteException;
    CategoriaResponseDTO findById(Long id);
    List<CategoriaResponseDTO> findAll();
    CategoriaResponseDTO update(CategoriaRequestDTO request, Long id) throws EntidadExistenteException;
    void deleteById(Long id);
}
