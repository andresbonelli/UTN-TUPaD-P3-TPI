package com.tup.programacion3.service.impl;

import com.tup.programacion3.dto.pedido.DetallePedidoRequestDTO;
import com.tup.programacion3.dto.pedido.PedidoRequestDTO;
import com.tup.programacion3.dto.pedido.PedidoResponseDTO;
import com.tup.programacion3.model.entities.DetallePedido;
import com.tup.programacion3.model.entities.Pedido;
import com.tup.programacion3.model.entities.Producto;
import com.tup.programacion3.model.entities.Usuario;
import com.tup.programacion3.model.enums.Estado;
import com.tup.programacion3.model.enums.FormaPago;
import com.tup.programacion3.repository.PedidoRepository;
import com.tup.programacion3.repository.ProductoRepository;
import com.tup.programacion3.repository.UsuarioRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PedidoServiceImplTest {

    @Mock
    private PedidoRepository repository;

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private PedidoServiceImpl service;

    private Pedido testPedido;
    private Usuario testUsuario;
    private Producto testProducto;
    private PedidoRequestDTO testRequest;
    private PedidoResponseDTO testResponse;

    @BeforeEach
    void setUp() {
        testUsuario = Usuario.builder()
                .id(1L)
                .nombre("Test User")
                .celular("123456789")
                .build();
        testProducto = Producto.builder().id(1L).nombre("Test Producto").precio(BigDecimal.TEN).stock(10).disponible(true).build();

        testPedido = Pedido.builder()
                .id(1L)
                .usuario(testUsuario)
                .estado(Estado.PENDIENTE)
                .formaPago(FormaPago.EFECTIVO)
                .fecha(LocalDate.now())
                .build();
        DetallePedido detalle = DetallePedido.builder().producto(testProducto).cantidad(2).build();
        testPedido.addDetallePedido(detalle.getCantidad(), detalle.getProducto());


        testRequest = new PedidoRequestDTO(
                Estado.PENDIENTE,
                FormaPago.EFECTIVO,
                testUsuario.getCelular(),
                "Calle Falsa 123",
                Collections.singletonList(new DetallePedidoRequestDTO(1, testProducto.getId()))
        );

        testResponse = PedidoResponseDTO.toDto(testPedido, true);
    }

    @Test
    void save() {
        // Arrange
        when(usuarioRepository.findById(testUsuario.getId())).thenReturn(Optional.of(testUsuario));
        when(productoRepository.findById(testProducto.getId())).thenReturn(Optional.of(testProducto));
        when(repository.save(any(Pedido.class))).thenReturn(testPedido);
        // Act
        var result = service.save(testRequest, testUsuario.getId());
        // Assert
        assertNotNull(result);
        assertEquals(testResponse.id(), result.id());
        assertEquals(testResponse.estado(), result.estado());
        assertEquals(testResponse.formaPago(), result.formaPago());
        assertEquals(testResponse.fecha(), result.fecha());
        // confirmar que se actualizo el stock del producto
        assertEquals(
                testResponse.detalles().getFirst().producto().stock() - testRequest.detalles().getFirst().cantidad(),
                result.detalles().getFirst().producto().stock()
        );
    }

    @Test
    void save_productoInexistente() {
        // Arrange
        when(usuarioRepository.findById(testUsuario.getId())).thenReturn(Optional.of(testUsuario));
        when(productoRepository.findById(testProducto.getId())).thenReturn(Optional.empty());
        // Act
        assertThrows(EntityNotFoundException.class, () -> service.save(testRequest, testUsuario.getId()));
    }

    @Test
    void save_stockInsuficiente() {
        // Arrange
        testProducto.setStock(0);
        when(usuarioRepository.findById(testUsuario.getId())).thenReturn(Optional.of(testUsuario));
        when(productoRepository.findById(testProducto.getId())).thenReturn(Optional.of(testProducto));
        // Act
        assertThrows(IllegalStateException.class, () -> service.save(testRequest, testUsuario.getId()));
    }

    @Test
    void findById() {
        // Arrange
        when(repository.findById(testPedido.getId())).thenReturn(Optional.of(testPedido));
        // Act
        var result = service.findById(testPedido.getId());
        // Assert
        assertNotNull(result);
        assertEquals(testResponse, result);
    }

    @Test
    void findAll() {
        // Arrange
        when(repository.findAllWithDetails()).thenReturn(Collections.singletonList(testPedido));
        // Act
        var result = service.findAll();
        // Assert
        assertNotNull(result);
        assertEquals(testResponse, result.getFirst());
        assertNotNull(result.getFirst().detalles());
    }

    @Test
    void findByUsuarioId() {
        // Arrange
        when(repository.findByUsuarioIdAndEliminadoIsFalse(testUsuario.getId())).thenReturn(Collections.singletonList(testPedido));
        // Act
        var result = service.findByUsuarioId(testUsuario.getId());
        // Assert
        assertNotNull(result);
        assertEquals(testResponse.id(), result.getFirst().id());
        assertEquals(testResponse.estado(), result.getFirst().estado());
        assertEquals(testResponse.formaPago(), result.getFirst().formaPago());
        assertEquals(testResponse.fecha(), result.getFirst().fecha());
        assertEquals(testResponse.detalles(), result.getFirst().detalles());
    }



    @Test
    void update() {
        // Arrange
        when(repository.findById(testPedido.getId())).thenReturn(Optional.of(testPedido));
        when(productoRepository.findById(testProducto.getId())).thenReturn(Optional.of(testProducto));
        when(repository.save(any(Pedido.class))).thenReturn(testPedido);
        // Act
        var result = service.update(testRequest, testPedido.getId());
        // Assert
        assertNotNull(result);
        assertEquals(testResponse.id(), result.id());
        assertEquals(testResponse.estado(), result.estado());
        assertEquals(testResponse.formaPago(), result.formaPago());
        assertEquals(testResponse.fecha(), result.fecha());
        assertEquals(1, result.detalles().getFirst().cantidad());
        assertEquals(BigDecimal.valueOf(10), result.detalles().getFirst().subTotal());
    }

    @Test
    void update_conEstadoTerminado() {
        // Arrange
        testPedido.setEstado(Estado.TERMINADO);
        when(repository.findById(testPedido.getId())).thenReturn(Optional.of(testPedido));
        // Act & Assert
        assertThrows(IllegalStateException.class, () -> service.update(testRequest, testPedido.getId()));
    }

    @Test
    void deleteById() {
        // Arrange
        when(repository.findById(testPedido.getId())).thenReturn(Optional.of(testPedido));
        // Act
        service.deleteById(testPedido.getId());
        // Assert
        assertTrue(testPedido.isEliminado());
        assertTrue(testPedido.getDetallePedidos().isEmpty());
    }
}