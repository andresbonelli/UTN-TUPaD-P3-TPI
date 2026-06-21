package com.tup.programacion3.service.impl;

import com.tup.programacion3.dto.producto.ProductoRequestDTO;
import com.tup.programacion3.dto.producto.ProductoResponseDTO;
import com.tup.programacion3.exception.EntidadExistenteException;
import com.tup.programacion3.model.entities.Categoria;
import com.tup.programacion3.model.entities.Producto;
import com.tup.programacion3.model.enums.Estado;
import com.tup.programacion3.repository.CategoriaRepository;
import com.tup.programacion3.repository.PedidoRepository;
import com.tup.programacion3.repository.ProductoRepository;
import com.tup.programacion3.service.ProductoService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class ProductoServiceImpl extends AbstractService<Producto> implements ProductoService {

    private final ProductoRepository repository;
    private final CategoriaRepository categoriaRepository;
    private final PedidoRepository pedidoRepository;

    public ProductoServiceImpl(ProductoRepository repository, CategoriaRepository categoriaRepository, PedidoRepository pedidoRepository) {
        super(repository, Producto.class);
        this.repository = repository;
        this.categoriaRepository = categoriaRepository;
        this.pedidoRepository = pedidoRepository;
    }

    @Override
    @Transactional
    public ProductoResponseDTO save(ProductoRequestDTO request) throws EntidadExistenteException {
        Categoria categoria = obtenerCategoria(request.categoriaId());
        verificarExistente(request, null);
        Producto producto = repository.save(request.toEntity(categoria));
        log.info("Producto creado: {}", producto);
        return ProductoResponseDTO.toDto(producto);
    }

    @Override
    public ProductoResponseDTO findById(Long id) {
        Producto producto = obtener(id);
        return ProductoResponseDTO.toDto(producto);
    }

    @Override
    public List<ProductoResponseDTO> findAll() {
        return repository.findAll().stream().filter(p -> !p.isEliminado()).map(ProductoResponseDTO::toDto).toList();
    }

    @Override
    @Transactional
    public ProductoResponseDTO update(ProductoRequestDTO request, Long id) throws EntidadExistenteException {
        Producto producto = obtener(id);
        verificarExistente(request, id);
        Categoria categoria =
                null != request.categoriaId()
                        ? obtenerCategoria(request.categoriaId())
                        : null;
        request.applyTo(producto, categoria);
        repository.save(producto);
        log.info("Producto actualizado: {}", producto);
        return ProductoResponseDTO.toDto(producto);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (pedidoRepository.existsByDetallePedidos_Producto_IdAndEstadoNotIn(id, List.of(Estado.TERMINADO, Estado.CANCELADO))) {
            throw new IllegalStateException("No se puede eliminar un producto que se encuentra en un pedido activo.");
        }
        Producto producto = obtener(id);
        if (producto.getStock() > 0) {
            throw new IllegalStateException("No se puede eliminar un producto con stock mayor a 0.");
        }
        producto.borradoLogico();
        repository.save(producto);
    }

    private Categoria obtenerCategoria(Long categoriaId) {
        return categoriaRepository.findById(categoriaId).orElseThrow(
                () -> new EntityNotFoundException("Categoria inexistente")
        );
    }

    private void verificarExistente(ProductoRequestDTO request, Long id) throws EntidadExistenteException {
        Optional<Producto> existente = repository.findByNombreIgnoreCaseAndCategoriaIdAndEliminadoIsFalse(request.nombre(), request.categoriaId());
        if (existente.isPresent() && !existente.get().getId().equals(id)) {
            throw new EntidadExistenteException("Ya existe un producto con mismo nombre y categoria");
        }
    }
}
