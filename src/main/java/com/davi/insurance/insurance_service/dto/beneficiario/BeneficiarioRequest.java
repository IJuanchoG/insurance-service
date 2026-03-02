package com.davi.insurance.insurance_service.dto.beneficiario;

import com.davi.insurance.insurance_service.model.enums.BeneficiarioParentesco;

import jakarta.validation.constraints.NotBlank;

public record BeneficiarioRequest(

        @NotBlank String nombres,
        @NotBlank String apellidos,
        @NotBlank String numeroDocumento,
        @NotBlank BeneficiarioParentesco parentesco
) {}