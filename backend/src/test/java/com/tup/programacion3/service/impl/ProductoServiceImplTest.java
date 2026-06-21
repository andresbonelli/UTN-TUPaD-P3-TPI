package com.tup.programacion3.service.impl;

import com.tup.programacion3.dto.categoria.CategoriaResponseDTO;
import com.tup.programacion3.dto.producto.ProductoRequestDTO;
import com.tup.programacion3.dto.producto.ProductoResponseDTO;
import com.tup.programacion3.exception.EntidadExistenteException;
import com.tup.programacion3.model.entities.Categoria;
import com.tup.programacion3.model.entities.Producto;
import com.tup.programacion3.model.enums.Estado;
import com.tup.programacion3.repository.CategoriaRepository;
import com.tup.programacion3.repository.PedidoRepository;
import com.tup.programacion3.repository.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductoServiceImplTest {

    @Mock
    private ProductoRepository repository;

    @Mock
    private CategoriaRepository categoriaRepository;

    @Mock
    private PedidoRepository pedidoRepository;

    @InjectMocks
    private ProductoServiceImpl service;

    private Producto testProducto;
    private Categoria testCategoria;
    private CategoriaResponseDTO testCategoriaDto;
    private ProductoResponseDTO testResponse;
    private ProductoRequestDTO testRequest;

    @BeforeEach
    void setUp() {
        testCategoria = Categoria.builder()
                .id(1L)
                .nombre("Test Categoria")
                .descripcion("Categoria de prueba")
                .build();

        testCategoriaDto = new CategoriaResponseDTO(
                testCategoria.getId(),
                testCategoria.getNombre(),
                testCategoria.getDescripcion()
        );

        testProducto = Producto.builder()
                .id(1L)
                .nombre("Test Producto")
                .precio(BigDecimal.valueOf(100.0))
                .descripcion("Producto de prueba")
                .stock(10)
                .imagen("test.jpg")
                .disponible(true)
                .categoria(testCategoria)
                .createdAt(LocalDateTime.now())
                .eliminado(false)
                .build();

        testResponse = new ProductoResponseDTO(
                testProducto.getId(),
                testProducto.getNombre(),
                testProducto.getPrecio(),
                testProducto.getDescripcion(),
                testProducto.getStock(),
                testProducto.getImagen(),
                testProducto.isDisponible(),
                testCategoriaDto
        );

        testRequest = new ProductoRequestDTO(
                testProducto.getNombre(),
                testProducto.getPrecio(),
                testProducto.getDescripcion(),
                testProducto.getStock(),
                testProducto.getImagen(),
                testProducto.isDisponible(),
                testProducto.getCategoria().getId()
        );
    }

    @Test
    void save() throws Exception {
        // Arrange
        when(categoriaRepository.findById(testRequest.categoriaId())).thenReturn(Optional.of(testCategoria));
        when(repository.save(any(Producto.class))).thenReturn(testProducto);
        // Act
        var result = service.save(testRequest);
        // Assert
        assertNotNull(result);
        assertEquals(testResponse, result);
    }

    @Test
    void save_existente() {
        // Arrange
        when(categoriaRepository.findById(testRequest.categoriaId())).thenReturn(Optional.of(testCategoria));
        when(repository.findByNombreIgnoreCaseAndCategoriaIdAndEliminadoIsFalse(testRequest.nombre(), testRequest.categoriaId()))
                .thenReturn(Optional.of(testProducto));
        // Act & Assert
        assertThrows(EntidadExistenteException.class, () -> service.save(testRequest));
    }

    @Test
    void findById() {
        // Arrange
        when(repository.findById(testProducto.getId())).thenReturn(Optional.of(testProducto));
        // Act
        var result = service.findById(testProducto.getId());
        // Assert
        assertNotNull(result);
        assertEquals(testResponse, result);
    }

    @Test
    void findAll() {
        // Arrange
        when(repository.findAll()).thenReturn(Collections.singletonList(testProducto));
        // Act
        var result = service.findAll();
        // Assert
        assertNotNull(result);
        assertEquals(testResponse, result.get(0));
    }

    @Test
    void update() throws Exception {
        // Arrange
        when(repository.findById(testProducto.getId())).thenReturn(Optional.of(testProducto));
        when(categoriaRepository.findById(testRequest.categoriaId())).thenReturn(Optional.of(testCategoria));
        when(repository.save(any(Producto.class))).thenReturn(testProducto);
        // Act
        var result = service.update(testRequest, testProducto.getId());
        // Assert
        assertNotNull(result);
        assertEquals(testResponse, result);
    }

    @Test
    void deleteById() {
        // Arrange
        testProducto.setStock(0);
        when(repository.findById(testProducto.getId())).thenReturn(Optional.of(testProducto));
        when(pedidoRepository.existsByDetallePedidos_Producto_IdAndEstadoNotIn(testProducto.getId(), List.of(Estado.TERMINADO, Estado.CANCELADO))).thenReturn(false);
        // Act
        service.deleteById(testProducto.getId());
        // Assert
        assertTrue(testProducto.isEliminado());
    }

    @Test
    void deleteById_conPedidosActivos() {
        // Arrange
        when(pedidoRepository.existsByDetallePedidos_Producto_IdAndEstadoNotIn(testProducto.getId(), List.of(Estado.TERMINADO, Estado.CANCELADO))).thenReturn(true);
        // Act & Assert
        assertThrows(IllegalStateException.class, () -> service.deleteById(testProducto.getId()));
    }

    @Test
    void deleteById_conStock() {
        // Arrange
        when(repository.findById(testProducto.getId())).thenReturn(Optional.of(testProducto));
        when(pedidoRepository.existsByDetallePedidos_Producto_IdAndEstadoNotIn(testProducto.getId(), List.of(Estado.TERMINADO, Estado.CANCELADO))).thenReturn(false);
        // Act & Assert
        assertThrows(IllegalStateException.class, () -> service.deleteById(testProducto.getId()));
    }
}
