package com.empresa.seguros.integration;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.util.Map;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Integration test real (Fase 7): recorre el flujo completo (Admin crea Cliente y Poliza ->
 * Cliente envia una denuncia -> Empleado la gestiona) a traves de los controllers reales contra
 * una base H2 en memoria, sin mockear ninguna capa. Confirma que las reglas de acceso por rol y
 * el workflow de la Fase 2 funcionan integradas de punta a punta, no solo unidad por unidad.
 */
@SpringBootTest
@AutoConfigureMockMvc
class SiniestroWorkflowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;

    private String login(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("email", email, "password", password))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("accessToken").asText();
    }

    @Test
    void flujoCompletoClienteEnviaDenunciaYEmpleadoLaGestiona() throws Exception {
        String adminToken = login("admin@productora.com", "Admin1234!");

        MvcResult clienteResult = mockMvc.perform(post("/api/clientes")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "email", "integracion@test.com", "password", "Test1234!",
                                "tipoCliente", "PERSONA", "nombre", "Test", "apellido", "Integracion", "dni", "11111111"))))
                .andExpect(status().isCreated())
                .andReturn();
        long clienteId = readId(clienteResult);

        mockMvc.perform(post("/api/polizas")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "clienteId", clienteId, "numeroPoliza", "IT-001", "tipoPoliza", "INCENDIO",
                                "fechaInicio", LocalDate.now().minusMonths(1).toString(),
                                "fechaFin", LocalDate.now().plusYears(1).toString()))))
                .andExpect(status().isCreated());

        String clienteToken = login("integracion@test.com", "Test1234!");

        MvcResult formResult = mockMvc.perform(post("/api/formularios")
                        .header("Authorization", "Bearer " + clienteToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "tipoFormulario", "INCENDIO", "clienteId", clienteId,
                                "fechaSiniestro", LocalDate.now().toString(), "detalleHecho", "Prueba de integracion"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estadoOperativo").value("NUEVO"))
                .andExpect(jsonPath("$.estadoLectura").value("NO_LEIDO"))
                .andReturn();
        long formularioId = readId(formResult);

        // El cliente no puede acceder a la bandeja de staff.
        mockMvc.perform(get("/api/formularios/bandeja").header("Authorization", "Bearer " + clienteToken))
                .andExpect(status().isForbidden());

        // El admin la ve en la bandeja principal (paginada).
        mockMvc.perform(get("/api/formularios/bandeja").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(formularioId));

        // El admin la pasa a "en analisis"; el historial queda registrado.
        mockMvc.perform(put("/api/formularios/" + formularioId + "/estado")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"estadoOperativo\":\"EN_ANALISIS\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estadoOperativo").value("EN_ANALISIS"));

        mockMvc.perform(get("/api/formularios/" + formularioId + "/historial")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(greaterThanOrEqualTo(2)));
    }

    private long readId(MvcResult result) throws Exception {
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        return json.get("id").asLong();
    }
}
