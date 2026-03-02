package com.davi.insurance.insurance_service.service;

import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import com.davi.insurance.insurance_service.dto.cliente.request.ClienteRequestDTO;
import com.davi.insurance.insurance_service.dto.cliente.response.ClienteResponseDTO;
import com.davi.insurance.insurance_service.exception.BusinessException;
import com.davi.insurance.insurance_service.exception.ResourceNotFoundException;
import com.davi.insurance.insurance_service.model.entity.cliente.Cliente;
import com.davi.insurance.insurance_service.model.enums.TipoDocumento;
import com.davi.insurance.insurance_service.repository.ClienteRepository;
import com.davi.insurance.insurance_service.service.impl.ClienteServiceImpl;



@ExtendWith(MockitoExtension.class)
class ClienteServiceImplTest {

    @Mock
    private ClienteRepository clienteRepository;

    @InjectMocks
    private ClienteServiceImpl clienteService;

    @Test
    void shouldCreateClienteSuccessfully() {

        ClienteRequestDTO request = new ClienteRequestDTO(
                TipoDocumento.CC,
                "123",
                "Juan",
                "Perez",
                "juan@mail.com",
                "300123",
                LocalDate.of(1990,1,1)
        );

        when(clienteRepository.findByTipoDocumentoAndNumeroDocumento(any(), any()))
                .thenReturn(Optional.empty());

        Cliente saved = new Cliente();
        saved.setId(1L);
        saved.setTipoDocumento(TipoDocumento.CC);
        saved.setNumeroDocumento("123");
        saved.setNombres("Juan");

        when(clienteRepository.save(any())).thenReturn(saved);

        ClienteResponseDTO response = clienteService.create(request);

        assertEquals(1L, response.id());
        verify(clienteRepository).save(any());
    }

    @Test
    void shouldThrowExceptionWhenClienteExists() {

        ClienteRequestDTO request = new ClienteRequestDTO(
                TipoDocumento.CC,
                "123",
                "Juan",
                "Perez",
                "juan@mail.com",
                "300123",
                LocalDate.of(1990,1,1)
        );

        when(clienteRepository.findByTipoDocumentoAndNumeroDocumento(any(), any()))
                .thenReturn(Optional.of(new Cliente()));

        assertThrows(BusinessException.class, () -> clienteService.create(request));
    }

    @Test
    void shouldThrowNotFoundWhenClienteDoesNotExist() {

        when(clienteRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> clienteService.getById(1L));
    }
}