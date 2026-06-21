package com.tup.programacion3.service.impl;

import com.tup.programacion3.dto.categoria.CategoriaRequestDTO;
import com.tup.programacion3.dto.categoria.CategoriaResponseDTO;
import com.tup.programacion3.exception.EntidadExistenteException;
import com.tup.programacion3.model.entities.Categoria;
import com.tup.programacion3.repository.CategoriaRepository;
import com.tup.programacion3.repository.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceImplTest {

    @Mock
    private CategoriaRepository repository;

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private CategoriaServiceImpl service;

    private Categoria testCategoria;
    private CategoriaResponseDTO testResponse;
    private CategoriaRequestDTO testRequest;

    @BeforeEach
    void setUp() {
        testCategoria = Categoria.builder()
                .id(1L)
                .nombre("Test")
                .descripcion("Categoria de prueba")
                .createdAt(LocalDateTime.now())
                .eliminado(false)
                .build();

        testResponse = new CategoriaResponseDTO(
                testCategoria.getId(),
                testCategoria.getNombre(),
                testCategoria.getDescripcion()
        );

        testRequest = new CategoriaRequestDTO(
                testCategoria.getNombre(),
                testCategoria.getDescripcion()
        );
    }

    @Test
    void save() throws Exception {
        // Arrange
        when(repository.save(any(Categoria.class))).thenReturn(testCategoria);
        // Act
        var result = service.save(testRequest);
        // Assert
        assertNotNull(result);
        assertEquals(testResponse, result);
    }

    @Test
    void save_existente() {
        // Arrange
        when(repository.findByNombreIgnoreCase(testCategoria.getNombre())).thenReturn(Optional.of(testCategoria));
        // Act & Assert
        assertThrows(EntidadExistenteException.class, () -> service.save(testRequest));
    }

    @Test
    void findById() {
        // Arrange
        when(repository.findById(testCategoria.getId())).thenReturn(java.util.Optional.of(testCategoria));
        // Act
        var result = service.findById(testCategoria.getId());
        // Assert
        assertNotNull(result);
        assertEquals(testResponse, result);
    }

    @Test
    void findAll() {
        // Arrange
        when(repository.findAll()).thenReturn(Collections.singletonList(testCategoria));
        // Act
        var result = service.findAll();
        // Assert
        assertNotNull(result);
        assertEquals(testResponse, result.get(0));
    }

    @Test
    void update() throws Exception {
        // Arrange
        when(repository.findById(testCategoria.getId())).thenReturn(Optional.of(testCategoria));
        when(repository.save(any(Categoria.class))).thenReturn(testCategoria);
        // Act
        var result = service.update(testRequest, testCategoria.getId());
        // Assert
        assertNotNull(result);
        assertEquals(testResponse, result);
    }

    @Test
    void deleteById() {
        // Arrange
        when(repository.findById(testCategoria.getId())).thenReturn(Optional.of(testCategoria));
        when(productoRepository.existsByCategoriaIdAndEliminadoIsFalse(testCategoria.getId())).thenReturn(false);
        // Act
        service.deleteById(testCategoria.getId());
        // Assert
        assertTrue(testCategoria.isEliminado());
    }

    @Test
    void deleteById_conProductos() {
        // Arrange
        when(productoRepository.existsByCategoriaIdAndEliminadoIsFalse(testCategoria.getId())).thenReturn(true);
        // Act & Assert
        assertThrows(IllegalStateException.class, () -> service.deleteById(testCategoria.getId()));
    }
}