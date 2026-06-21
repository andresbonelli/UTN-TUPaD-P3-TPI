package com.tup.programacion3.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tup.programacion3.dto.auth.LoginRequestDTO;
import com.tup.programacion3.dto.categoria.CategoriaResponseDTO;
import com.tup.programacion3.dto.pedido.DetallePedidoRequestDTO;
import com.tup.programacion3.dto.pedido.DetallePedidoResponseDTO;
import com.tup.programacion3.dto.pedido.PedidoRequestDTO;
import com.tup.programacion3.dto.pedido.PedidoResponseDTO;
import com.tup.programacion3.dto.producto.ProductoResponseDTO;
import com.tup.programacion3.model.entities.Categoria;
import com.tup.programacion3.model.entities.Producto;
import com.tup.programacion3.model.entities.Usuario;
import com.tup.programacion3.model.enums.Estado;
import com.tup.programacion3.model.enums.FormaPago;
import com.tup.programacion3.model.enums.Rol;
import com.tup.programacion3.repository.CategoriaRepository;
import com.tup.programacion3.repository.ProductoRepository;
import com.tup.programacion3.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class PedidoIntegrationTest {

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String userToken;
    private Usuario cliente;
    private Usuario administrador;
    private Producto testProducto;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private final static String baseUrl = "/pedidos";
    private PedidoRequestDTO requestDTO;
    private PedidoResponseDTO responseDTO;

    private final static String CLAVE_VALIDA = "123456";
    private final static String MAIL_CLIENTE = "cliente@test.com";
    private final static String MAIL_ADMIN = "admin@test.com";

    @BeforeEach
    void setUp() throws Exception {
        productoRepository.deleteAll();
        categoriaRepository.deleteAll();
        usuarioRepository.deleteAll();

        cliente = Usuario.builder()
                .nombre("test-nombre")
                .apellido("test-apellido")
                .mail(MAIL_CLIENTE)
                .hashClave(passwordEncoder.encode(CLAVE_VALIDA))
                .rol(Rol.USUARIO)
                .build();
        cliente = usuarioRepository.save(cliente);

        administrador = Usuario.builder()
                .nombre("test-admin")
                .apellido("test-admin-apellido")
                .mail(MAIL_ADMIN)
                .hashClave(passwordEncoder.encode(CLAVE_VALIDA))
                .rol(Rol.ADMIN)
                .build();
        administrador = usuarioRepository.save(administrador);

        Categoria testCategoria = Categoria.builder().nombre("test-categoria").descripcion("test-descripcion").build();
        testCategoria = categoriaRepository.save(testCategoria);

        testProducto = Producto.builder()
                .nombre("test-producto")
                .precio(BigDecimal.valueOf(500))
                .categoria(testCategoria)
                .stock(10)
                .disponible(true)
                .build();
        testProducto = productoRepository.save(testProducto);

        // Obtener un token JWT real para el usuario
        userToken = login(MAIL_CLIENTE, CLAVE_VALIDA);

        DetallePedidoRequestDTO detallesRequest = new DetallePedidoRequestDTO(
                1,
                1L
        );
        requestDTO = new PedidoRequestDTO(
                null,
                FormaPago.EFECTIVO,
                "1122223333",
                "test-direccion",
                Collections.singletonList(detallesRequest)
        );
        DetallePedidoResponseDTO detallesResponse = new DetallePedidoResponseDTO(
                "test-producto",
                BigDecimal.valueOf(10000.0),
                1,
                BigDecimal.valueOf(10000.0),
                new ProductoResponseDTO(
                        1L,
                        "test-producto",
                        BigDecimal.valueOf(10000.0),
                        "test-descripcion",
                        10,
                        "test-imagen",
                        true,
                        new CategoriaResponseDTO(
                                1L,
                                "test-categoria",
                                "test-descripcion"
                        )
                )
        );
        responseDTO = new PedidoResponseDTO(
                1L,
                LocalDate.now(),
                Estado.PENDIENTE,
                BigDecimal.valueOf(10000.0),
                FormaPago.EFECTIVO,
                Collections.singletonList(detallesResponse),
                null,
                "1122223333",
                "test-direccion"
        );
    }

    @Test
    void completeFlow() throws Exception{
        // 1. Crear pedido
        mockMvc.perform(post(baseUrl)
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + userToken)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists());

        // 2. Buscar por ID
        mockMvc.perform(get(baseUrl + "/" + responseDTO.id()).header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(responseDTO.id()))
                .andExpect(jsonPath("$.estado").value(responseDTO.estado().name()))
                .andExpect(jsonPath("$.detalles[0].producto.nombre").value(responseDTO.detalles().get(0).producto().nombre()));

        // 3. Buscar por Usuario
        mockMvc.perform(get(baseUrl + "/usuario").header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(responseDTO.id()))
                .andExpect(jsonPath("$[0].estado").value(responseDTO.estado().name()));

        // 4. Cambiar Estado (admin)
        String adminToken = login(MAIL_ADMIN,CLAVE_VALIDA);

        var actualizarEstadoDTO = new PedidoRequestDTO(
                Estado.TERMINADO,null,null,null,null
        );

        mockMvc.perform(patch(baseUrl + "/" + responseDTO.id() + "/estado")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + adminToken)
                        .content(objectMapper.writeValueAsString(actualizarEstadoDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(responseDTO.id()))
                .andExpect(jsonPath("$.estado").value(actualizarEstadoDTO.estado().name()));

        // 5. Eliminar (como ADMIN)
        mockMvc.perform(delete(baseUrl + "/" + responseDTO.id()).header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        // 6. Buscar por ID (como USUARIO) y no encontrar
        mockMvc.perform(get(baseUrl + "/" + responseDTO.id()).header("Authorization", "Bearer " + userToken))
                .andExpect(status().isNotFound());

    }

    private String login(String username, String password) throws Exception {
        LoginRequestDTO loginRequest = new LoginRequestDTO(username, password);
        MvcResult result = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn();
        String response = result.getResponse().getContentAsString();
        return objectMapper.readTree(response).get("access_token").asText();
    }
}
