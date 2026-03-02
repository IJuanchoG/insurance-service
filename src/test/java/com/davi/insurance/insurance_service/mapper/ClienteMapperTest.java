package com.davi.insurance.insurance_service.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.davi.insurance.insurance_service.dto.cliente.request.ClienteRequestDTO;
import com.davi.insurance.insurance_service.dto.cliente.response.ClienteResponseDTO;
import com.davi.insurance.insurance_service.model.entity.cliente.Cliente;
import com.davi.insurance.insurance_service.model.enums.TipoDocumento;

public class ClienteMapperTest {

    @Test
    void deberiaMapearClienteRequestAToEntity() {

        ClienteRequestDTO dto = new ClienteRequestDTO(
                TipoDocumento.CC,
                "123",
                "Juan",
                "Perez",
                "juan@test.com",
                "3001234567",
                LocalDate.of(1990, 1, 1));

        Cliente cliente = ClienteMapper.toEntity(dto);

        assertThat(cliente.getNombres()).isEqualTo("Juan");
    }

    @Test
    void deberiaMapearClienteAToResponse() {

        Cliente cliente = new Cliente();
        cliente.setId(1L);
        cliente.setNombres("Juan");

        ClienteResponseDTO dto = ClienteMapper.toResponse(cliente);

        assertThat(dto.id()).isEqualTo(1L);
    }
}
