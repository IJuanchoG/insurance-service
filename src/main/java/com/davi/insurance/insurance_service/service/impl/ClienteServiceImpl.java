package com.davi.insurance.insurance_service.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.davi.insurance.insurance_service.dto.cliente.request.ClienteRequestDTO;
import com.davi.insurance.insurance_service.dto.cliente.response.ClienteResponseDTO;
import com.davi.insurance.insurance_service.exception.BusinessException;
import com.davi.insurance.insurance_service.exception.ResourceNotFoundException;
import com.davi.insurance.insurance_service.mapper.ClienteMapper;
import com.davi.insurance.insurance_service.model.entity.cliente.Cliente;
import com.davi.insurance.insurance_service.repository.ClienteRepository;
import com.davi.insurance.insurance_service.service.ClienteService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;

    @Override
    public ClienteResponseDTO create(ClienteRequestDTO request) {

        clienteRepository
                .findByTipoDocumentoAndNumeroDocumento(
                        request.tipoDocumento(),
                        request.numeroDocumento()
                )
                .ifPresent(c -> {
                    throw new BusinessException("El cliente ya existe con ese documento");
                });

        Cliente cliente = ClienteMapper.toEntity(request);
        Cliente saved = clienteRepository.save(cliente);

        return ClienteMapper.toResponse(saved);
    }

    @Override
    public ClienteResponseDTO getById(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cliente no encontrado con id: " + id)
                );

        return ClienteMapper.toResponse(cliente);
    }

    @Override
    public List<ClienteResponseDTO> getAll() {
        return clienteRepository.findAll()
                .stream()
                .map(ClienteMapper::toResponse)
                .toList();
    }

    @Override
    public void delete(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cliente no encontrado con id: " + id)
                );

        clienteRepository.delete(cliente);
    }
}