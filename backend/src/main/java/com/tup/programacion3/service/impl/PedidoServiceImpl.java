package com.tup.programacion3.service.impl;

import com.tup.programacion3.dto.pedido.PedidoRequestDTO;
import com.tup.programacion3.dto.pedido.PedidoResponseDTO;
import com.tup.programacion3.model.entities.Base;
import com.tup.programacion3.model.entities.DetallePedido;
import com.tup.programacion3.model.entities.Pedido;
import com.tup.programacion3.model.entities.Producto;
import com.tup.programacion3.model.entities.Usuario;
import com.tup.programacion3.model.enums.Estado;
import com.tup.programacion3.repository.PedidoRepository;
import com.tup.programacion3.repository.ProductoRepository;
import com.tup.programacion3.repository.UsuarioRepository;
import com.tup.programacion3.service.PedidoService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class PedidoServiceImpl extends AbstractService<Pedido> implements PedidoService {

    private final PedidoRepository repository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;

    public PedidoServiceImpl(PedidoRepository repository, ProductoRepository productoRepository, UsuarioRepository usuarioRepository) {
        super(repository, Pedido.class);
        this.repository = repository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    @Transactional
    public PedidoResponseDTO save(PedidoRequestDTO request, long usuarioId) {
        Usuario usuario = obtenerUsuario(usuarioId);
        var detalles = request.detalles() == null
                ? Collections.<DetallePedido>emptyList()
                : request.detalles().stream()
                .map(d -> d.toEntity(obtenerProductoYActualizarStock(d.productoId(), d.cantidad())))
                .toList();
        Pedido pedido = repository.save(request.toEntity(usuario, detalles));
        log.info("Pedido creado: {}", pedido);
        return PedidoResponseDTO.toDto(pedido, false);
    }

    @Override
    public PedidoResponseDTO findById(Long id) {
        Pedido pedido = obtener(id);
        return PedidoResponseDTO.toDto(pedido, true);
    }

    @Override
    public List<PedidoResponseDTO> findAll() {
        return repository.findAllWithDetails().stream()
                .filter(p -> !p.isEliminado())
                .map(p -> PedidoResponseDTO.toDto(p, true))
                .toList();
    }

    @Override
    public List<PedidoResponseDTO> findByUsuarioId(long usuarioId) {
        return repository.findByUsuarioId(usuarioId).stream()
                .filter(p -> !p.isEliminado())
                .map(p -> PedidoResponseDTO.toDto(p, false))
                .toList();
    }

    @Override
    @Transactional
    public PedidoResponseDTO update(PedidoRequestDTO request, Long id) {
        Pedido pedido = obtener(id);
        if (Estado.TERMINADO.equals(pedido.getEstado())) {
            throw new IllegalStateException(String.format("No es posible modificar el pedido %d con estado %s", id, pedido.getEstado()));
        }
        var detalles = Optional.ofNullable(request.detalles())
                .map(list -> list.stream()
                        .map(d -> d.toEntity(obtenerProducto(d.productoId())))
                        .toList());

        request.applyTo(pedido, detalles);
        repository.save(pedido);
        log.info("Pedido actualizado: {}", pedido);
        return PedidoResponseDTO.toDto(pedido, false);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        Pedido pedido = obtener(id);
        pedido.getDetallePedidos().forEach(Base::borradoLogico);
        pedido.getDetallePedidos().clear();
        pedido.borradoLogico();
        repository.save(pedido);
    }

    private Producto obtenerProducto(Long productoId) {
        return productoRepository.findById(productoId).filter(p -> !p.isEliminado()).orElseThrow(
                () -> new EntityNotFoundException("Producto inexistente")
        );
    }

    private Producto obtenerProductoYActualizarStock(Long productoId, Integer cantidad) {
        Producto producto = obtenerProducto(productoId);
        if (producto.getStock() - cantidad < 0) {
            throw new IllegalStateException("El producto solicitado no cuenta con stock suficiente");
        }
        producto.setStock(producto.getStock() - cantidad);
        productoRepository.save(producto);
        return producto;
    }

    private Usuario obtenerUsuario(long usuarioId) {
        return usuarioRepository.findById(usuarioId).filter(u -> !u.isEliminado()).orElseThrow(
                () -> new EntityNotFoundException("Usuario inexistente o desactivado")
        );
    }

}
