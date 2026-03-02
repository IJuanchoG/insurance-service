package com.davi.insurance.insurance_service.dto.poliza.request;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.davi.insurance.insurance_service.dto.beneficiario.BeneficiarioRequest;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record PolizaVidaRequest(

                @NotNull Long clienteId,

                @NotBlank String numeroPoliza,

                @NotNull LocalDate fechaInicio,

                @NotNull LocalDate fechaFin,

                @NotNull @Positive BigDecimal sumaAsegurada,

                @NotEmpty @Size(max = 2, message = "Máximo 2 beneficiarios permitidos") List<BeneficiarioRequest> beneficiarios

) {
}