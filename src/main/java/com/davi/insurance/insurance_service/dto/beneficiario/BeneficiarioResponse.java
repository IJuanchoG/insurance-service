package com.davi.insurance.insurance_service.dto.beneficiario;

import com.davi.insurance.insurance_service.model.enums.BeneficiarioParentesco;

public record BeneficiarioResponse(
        Long id,
        String nombres,
        String apellidos,
        String numeroDocumento,
        BeneficiarioParentesco parentesco
) {}