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
/**
 * Service implementation for {@code Cliente} operations.
 * <p>
 * Responsibilities:
 * </p>
 * <ul>
 *   <li>Enforce uniqueness for (tipoDocumento, numeroDocumento)</li>
 *   <li>Translate persistence entities to/from DTOs via {@link ClienteMapper}</li>
 *   <li>Provide consistent domain exceptions for API error handling</li>
 * </ul>
 */
public class ClienteServiceImpl implements ClienteService {

    private final ClienteRepository clienteRepository;

    @Override
    /**
     * Creates a new client if the document is not already used.
     *
     * @param request client data
     * @return created client response
     * @throws BusinessException if another client already exists with the same document
     */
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
    /**
     * Updates an existing client. Document uniqueness is validated excluding the current client id.
     *
     * @param id      target client id
     * @param request new client data
     * @return updated client response
     * @throws ResourceNotFoundException if the client does not exist
     * @throws BusinessException         if another client already exists with the same document
     */
    public ClienteResponseDTO update(Long id, ClienteRequestDTO request) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cliente no encontrado con id: " + id)
                );

        clienteRepository
                .findByTipoDocumentoAndNumeroDocumentoAndIdNot(
                        request.tipoDocumento(),
                        request.numeroDocumento(),
                        id
                )
                .ifPresent(c -> {
                    throw new BusinessException("Otro cliente ya existe con ese documento");
                });

        ClienteMapper.updateEntity(cliente, request);
        Cliente saved = clienteRepository.save(cliente);

        return ClienteMapper.toResponse(saved);
    }

    @Override
    /**
     * Retrieves a client by id.
     *
     * @param id client id
     * @return client response
     * @throws ResourceNotFoundException if the client does not exist
     */
    public ClienteResponseDTO getById(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cliente no encontrado con id: " + id)
                );

        return ClienteMapper.toResponse(cliente);
    }

    @Override
    /**
     * Retrieves all clients.
     *
     * @return list of clients
     */
    public List<ClienteResponseDTO> getAll() {
        return clienteRepository.findAll()
                .stream()
                .map(ClienteMapper::toResponse)
                .toList();
    }

    @Override
    /**
     * Deletes a client by id.
     *
     * @param id client id
     * @throws ResourceNotFoundException if the client does not exist
     */
    public void delete(Long id) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cliente no encontrado con id: " + id)
                );

        clienteRepository.delete(cliente);
    }
}