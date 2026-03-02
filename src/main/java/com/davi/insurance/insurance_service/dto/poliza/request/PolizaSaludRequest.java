package com.davi.insurance.insurance_service.dto.poliza.request;

import java.time.LocalDate;
import java.util.List;

import com.davi.insurance.insurance_service.dto.beneficiario.BeneficiarioRequest;
import com.davi.insurance.insurance_service.model.enums.TipoCoberturaSalud;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record PolizaSaludRequest(
        Long clienteId,
        String numeroPoliza,
        LocalDate fechaInicio,
        LocalDate fechaFin,
        TipoCoberturaSalud tipoCobertura,
        @Min(0) @Max(2) Integer cantidadPadres,
        @Min(0) Integer cantidadDependientes,
        List<BeneficiarioRequest> beneficiarios) {
}