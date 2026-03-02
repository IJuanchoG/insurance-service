package com.davi.insurance.insurance_service.mapper;
import com.davi.insurance.insurance_service.dto.cliente.request.ClienteRequestDTO;
import com.davi.insurance.insurance_service.dto.cliente.response.ClienteResponseDTO;
import com.davi.insurance.insurance_service.model.entity.cliente.Cliente;


public class ClienteMapper {

    /**
     * Creates an new Client based on the ClienteRequestDTO.
     *
     * @param dto     the DTO with new values
     */
    public static Cliente toEntity(ClienteRequestDTO dto) {
        Cliente cliente = new Cliente();
        cliente.setTipoDocumento(dto.tipoDocumento());
        cliente.setNumeroDocumento(dto.numeroDocumento());
        cliente.setNombres(dto.nombres());
        cliente.setApellidos(dto.apellidos());
        cliente.setEmail(dto.email());
        cliente.setTelefono(dto.telefono());
        cliente.setFechaNacimiento(dto.fechaNacimiento());
        return cliente;
    }

    /**
     * Updates an existing Cliente entity with values from the DTO.
     *
     * @param cliente the entity to update
     * @param dto     the DTO with new values
     */
    public static void updateEntity(Cliente cliente, ClienteRequestDTO dto) {
        cliente.setTipoDocumento(dto.tipoDocumento());
        cliente.setNumeroDocumento(dto.numeroDocumento());
        cliente.setNombres(dto.nombres());
        cliente.setApellidos(dto.apellidos());
        cliente.setEmail(dto.email());
        cliente.setTelefono(dto.telefono());
        cliente.setFechaNacimiento(dto.fechaNacimiento());
    }

    /**
     * Creates an ClienteResponse DTO based on the entity with values from the Client entity.
     *
     * @param cliente the base Entity
     */
    public static ClienteResponseDTO toResponse(Cliente cliente) {
        return new ClienteResponseDTO(
                cliente.getId(),
                cliente.getTipoDocumento(),
                cliente.getNumeroDocumento(),
                cliente.getNombres(),
                cliente.getApellidos(),
                cliente.getEmail(),
                cliente.getTelefono(),
                cliente.getFechaNacimiento()
        );
    }
}
