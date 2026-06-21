package com.tup.programacion3.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tup.programacion3.dto.auth.LoginRequestDTO;
import com.tup.programacion3.dto.usuario.UsuarioRegistroRequestDTO;
import com.tup.programacion3.dto.usuario.UsuarioRequestDTO;
import com.tup.programacion3.dto.usuario.UsuarioResponseDTO;
import com.tup.programacion3.model.entities.Usuario;
import com.tup.programacion3.model.enums.Rol;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class UsuarioIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private final String baseUrl = "/usuarios";
    private UsuarioRegistroRequestDTO requestDTO;
    private UsuarioResponseDTO responseDTO;
    private Usuario administrador;
    private String adminToken;

    private static final String MAIL_VALIDO = "mail@test.com";
    private static final String CLAVE_VALIDA = "123456";

    @BeforeEach
    void setUp() throws Exception {
        // Limpiar repositorio
        usuarioRepository.deleteAll();

        administrador = Usuario.builder()
                .nombre("test-admin")
                .apellido("test-admin-apellido")
                .mail("admin@test.com")
                .hashClave(passwordEncoder.encode(CLAVE_VALIDA))
                .rol(Rol.ADMIN)
                .build();
        administrador = usuarioRepository.save(administrador);

        adminToken = login("admin@test.com", CLAVE_VALIDA);

        requestDTO = new UsuarioRegistroRequestDTO(
                "test-nombre",
                "test-apellido",
                MAIL_VALIDO,
                "1122223333",
                "test-clave",
                "test-clave"
        );
        responseDTO = new UsuarioResponseDTO(
                2L,
                "test-nombre",
                "test-apellido",
                MAIL_VALIDO,
                "1122223333",
                Rol.USUARIO
        );
    }

    @Test
    void completeFlow() throws Exception {
        // 1. Crear nuevo
        MvcResult result = mockMvc.perform(post("/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requestDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nombre").value(responseDTO.nombre()))
                .andExpect(jsonPath("$.apellido").value(responseDTO.apellido()))
                .andExpect(jsonPath("$.mail").value(responseDTO.mail()))
                .andExpect(jsonPath("$.celular").value(responseDTO.celular()))
                .andExpect(jsonPath("$.rol").value(responseDTO.rol().name()))
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        UsuarioResponseDTO created = objectMapper.readValue(responseBody, UsuarioResponseDTO.class);
        Long nuevoId = created.id();


        // 2. Buscar por ID
        mockMvc.perform(get(baseUrl + "/" + nuevoId).header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(nuevoId))
                .andExpect(jsonPath("$.nombre").value(responseDTO.nombre()));

        // 3. Cambiar Rol
        UsuarioRequestDTO updateRequest = new UsuarioRequestDTO(
                null,
                null,
                null,
                null,
                null,
                Rol.ADMIN
        );
        mockMvc.perform(put(baseUrl + "/" + nuevoId + "/cambiar-rol")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + adminToken)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(nuevoId))
                .andExpect(jsonPath("$.rol").value(updateRequest.rol().name()));

        // 4. Buscar todas (encontrar 2, incluyendo al ADMIN)
        mockMvc.perform(get(baseUrl).header("Authorization", "Bearer " + adminToken))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$").isArray())
                    .andExpect(jsonPath("$.length()").value(2));

        // 5. Eliminar
        mockMvc.perform(delete(baseUrl + "/" + nuevoId).header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());

        // 6. Buscar por ID y no encontrar
        mockMvc.perform(get(baseUrl + "/" + nuevoId).header("Authorization", "Bearer " + adminToken))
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
