package com.davi.insurance.insurance_service.dto.cliente.response;
import com.davi.insurance.insurance_service.model.enums.TipoDocumento;
import java.time.LocalDate;

public record ClienteResponseDTO(
        Long id,
        TipoDocumento tipoDocumento,
        String numeroDocumento,
        String nombres,
        String apellidos,
        String email,
        String telefono,
        LocalDate fechaNacimiento
) {}