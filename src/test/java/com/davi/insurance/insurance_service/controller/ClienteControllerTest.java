package com.davi.insurance.insurance_service.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.davi.insurance.insurance_service.dto.cliente.request.ClienteRequestDTO;
import com.davi.insurance.insurance_service.dto.cliente.response.ClienteResponseDTO;
import com.davi.insurance.insurance_service.model.enums.TipoDocumento;
import com.davi.insurance.insurance_service.service.ClienteService;
import com.fasterxml.jackson.databind.ObjectMapper;

@WebMvcTest(ClienteController.class)
class ClienteControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClienteService clienteService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateCliente() throws Exception {

        ClienteRequestDTO request = new ClienteRequestDTO(
                TipoDocumento.CC,
                "123",
                "Juan",
                "Perez",
                "juan@mail.com",
                "300123",
                LocalDate.of(1990,1,1)
        );

        ClienteResponseDTO response = new ClienteResponseDTO(
                1L,
                TipoDocumento.CC,
                "123",
                "Juan",
                "Perez",
                "juan@mail.com",
                "300123",
                LocalDate.of(1990,1,1)
        );

        when(clienteService.create(any())).thenReturn(response);

        mockMvc.perform(post("/clientes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated()).andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }
}