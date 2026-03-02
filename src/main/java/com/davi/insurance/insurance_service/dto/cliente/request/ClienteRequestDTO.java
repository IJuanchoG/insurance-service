package com.davi.insurance.insurance_service.dto.cliente.request;
import com.davi.insurance.insurance_service.model.enums.TipoDocumento;
import java.time.LocalDate;

public record ClienteRequestDTO(
        TipoDocumento tipoDocumento,
        String numeroDocumento,
        String nombres,
        String apellidos,
        String email,
        String telefono,
        LocalDate fechaNacimiento
) {}