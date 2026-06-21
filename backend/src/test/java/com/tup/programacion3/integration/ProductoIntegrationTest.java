package com.tup.programacion3.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tup.programacion3.dto.categoria.CategoriaResponseDTO;
import com.tup.programacion3.dto.producto.ProductoRequestDTO;
import com.tup.programacion3.dto.producto.ProductoResponseDTO;
import com.tup.programacion3.model.entities.Categoria;
import com.tup.programacion3.repository.CategoriaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser(username = "admin", roles = "ADMIN")
public class ProductoIntegrationTest {

    @Autowired
    private CategoriaRepository categoriaRepository;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private final String baseUrl = "/productos";
    private ProductoRequestDTO requestDTO;
    private ProductoResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        // crear categoria
        Categoria nuevaCategoria = categoriaRepository.save(Categoria.builder().nombre("test-categoria").descripcion("test-descripcion").build());

        requestDTO = new ProductoRequestDTO(
                "test-producto",
                BigDecimal.valueOf(10000.0),
                "test-descripcion",
                10,
                "test-imagen",
                true,
                nuevaCategoria.getId()
        );
        var categoriaResponseDTO = new CategoriaResponseDTO(
                nuevaCategoria.getId(),
                "test-categoria",
                "test-descripcion"
        );
        responseDTO = new ProductoResponseDTO(
                1L,
                "test-producto",
                BigDecimal.valueOf(10000.0),
                "test-descripcion",
                10,
                "test-imagen",
                true,
                categoriaResponseDTO
        );
    }

    @Test
    void completeFlow() throws Exception {
        // 1. Crear producto
        mockMvc.perform(post(baseUrl)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nombre").value(responseDTO.nombre()))
                .andExpect(jsonPath("$.precio").value(responseDTO.precio()))
                .andExpect(jsonPath("$.descripcion").value(responseDTO.descripcion()))
                .andExpect(jsonPath("$.stock").value(responseDTO.stock()))
                .andExpect(jsonPath("$.imagen").value(responseDTO.imagen()))
                .andExpect(jsonPath("$.disponible").value(responseDTO.disponible()))
                .andExpect(jsonPath("$.categoria.id").value(responseDTO.categoria().id()));

        // 2. Buscar por ID
        mockMvc.perform(get(baseUrl + "/" + responseDTO.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(responseDTO.id()))
                .andExpect(jsonPath("$.nombre").value(responseDTO.nombre()));

        // 3. Modificar
        ProductoRequestDTO updateRequest = new ProductoRequestDTO(
                "test-producto-update",
                null,
                null,
                null,
                null,
                null,
                null
        );

        mockMvc.perform(put(baseUrl + "/" + responseDTO.id())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(responseDTO.id()))
                .andExpect(jsonPath("$.nombre").value(updateRequest.nombre()));

        // 4. Buscar todas (encontrar 1)
        mockMvc.perform(get(baseUrl))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(responseDTO.id()))
                .andExpect(jsonPath("$[0].nombre").value(updateRequest.nombre()));

        // 5.1 Eliminar fallido (No se puede eliminar un producto con stock mayor a 0.)
        mockMvc.perform(delete(baseUrl + "/" + responseDTO.id()))
                .andExpect(status().is4xxClientError());

        // 5.2 Actualizar Stock y eliminar OK
        ProductoRequestDTO updateStockRequest = new ProductoRequestDTO(
                null,
                null,
                null,
                0,
                null,
                null,
                null
        );
        mockMvc.perform(put(baseUrl + "/" + responseDTO.id())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateStockRequest)));

        mockMvc.perform(delete(baseUrl + "/" + responseDTO.id()))
                .andExpect(status().isNoContent());

        // 6. Buscar por ID y no encontrar
        mockMvc.perform(get(baseUrl + "/" + responseDTO.id()))
                .andExpect(status().isNotFound());

    }
}
