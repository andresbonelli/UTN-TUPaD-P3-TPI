package com.tup.programacion3.service;

import com.tup.programacion3.dto.producto.ProductoRequestDTO;
import com.tup.programacion3.dto.producto.ProductoResponseDTO;
import com.tup.programacion3.exception.EntidadExistenteException;

import java.util.List;

public interface ProductoService {
    ProductoResponseDTO save(ProductoRequestDTO request) throws EntidadExistenteException;
    ProductoResponseDTO findById(Long id);
    List<ProductoResponseDTO> findAll();
    ProductoResponseDTO update(ProductoRequestDTO request, Long id) throws EntidadExistenteException;
    void deleteById(Long id);
}
