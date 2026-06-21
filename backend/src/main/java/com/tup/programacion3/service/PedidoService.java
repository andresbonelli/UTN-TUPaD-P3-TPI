package com.tup.programacion3.service;

import com.tup.programacion3.dto.pedido.PedidoRequestDTO;
import com.tup.programacion3.dto.pedido.PedidoResponseDTO;

import java.util.List;

public interface PedidoService {
    PedidoResponseDTO save(PedidoRequestDTO request, long usuarioId);
    PedidoResponseDTO findById(Long id);
    List<PedidoResponseDTO> findAll();
    List<PedidoResponseDTO> findByUsuarioId(long usuarioId);
    PedidoResponseDTO update(PedidoRequestDTO request, Long id);
    void deleteById(Long id);
}
