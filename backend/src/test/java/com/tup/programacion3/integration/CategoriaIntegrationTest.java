package com.tup.programacion3.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tup.programacion3.dto.categoria.CategoriaRequestDTO;
import com.tup.programacion3.dto.categoria.CategoriaResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Test de integracion End-to-end
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser(username = "admin", roles = "ADMIN")
public class CategoriaIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private final String baseUrl = "/categorias";
    private CategoriaRequestDTO requestDTO;
    private CategoriaResponseDTO responseDTO;

    @BeforeEach
    void setUp() {
        requestDTO = new CategoriaRequestDTO(
                "test-categoria",
                "test-descripcion"
        );
        responseDTO = new CategoriaResponseDTO(
                1L,
                "test-categoria",
                "test-descripcion"
        );
    }

    @Test
    void completeFlow() throws Exception {
        //1. crear nueva
        MvcResult createResult = mockMvc.perform(post(baseUrl)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nombre").value(responseDTO.nombre()))
                .andExpect(jsonPath("$.descripcion").value(responseDTO.descripcion()))
                .andReturn();

        // 2. buscar por ID
        mockMvc.perform(get(baseUrl + "/" + responseDTO.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(responseDTO.id()))
                .andExpect(jsonPath("$.nombre").value(responseDTO.nombre()))
                .andExpect(jsonPath("$.descripcion").value(responseDTO.descripcion()));

        // 3. Modificar
        CategoriaRequestDTO updateRequest = new CategoriaRequestDTO(
                "test-categoria-update",
                "test-descripcion-update"
        );
        mockMvc.perform(put(baseUrl + "/" + responseDTO.id())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(responseDTO.id()))
                .andExpect(jsonPath("$.nombre").value(updateRequest.nombre()))
                .andExpect(jsonPath("$.descripcion").value(updateRequest.descripcion()));

        // 4. Buscar todas (encontrar 1)
        mockMvc.perform(get(baseUrl))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1));

        // 5. Eliminar
        mockMvc.perform(delete(baseUrl + "/" + responseDTO.id()))
                .andExpect(status().isNoContent());

        // 6. Buscar Por ID y no encontrar
        mockMvc.perform(get(baseUrl + "/" + responseDTO.id()))
                .andExpect(status().isNotFound());
    }
}
