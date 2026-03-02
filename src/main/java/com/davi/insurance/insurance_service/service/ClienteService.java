package com.davi.insurance.insurance_service.service;

import java.util.List;

import com.davi.insurance.insurance_service.dto.cliente.request.ClienteRequestDTO;
import com.davi.insurance.insurance_service.dto.cliente.response.ClienteResponseDTO;

public interface ClienteService {

    ClienteResponseDTO create(ClienteRequestDTO request);

    ClienteResponseDTO update(Long id, ClienteRequestDTO request);

    ClienteResponseDTO getById(Long id);

    List<ClienteResponseDTO> getAll();

    void delete(Long id);
}