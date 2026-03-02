package com.davi.insurance.insurance_service.service;

import java.util.List;

import com.davi.insurance.insurance_service.dto.ClienteRequestDTO;
import com.davi.insurance.insurance_service.dto.ClienteResponseDTO;

public interface ClienteService {

    ClienteResponseDTO create(ClienteRequestDTO request);

    ClienteResponseDTO getById(Long id);

    List<ClienteResponseDTO> getAll();

    void delete(Long id);
}