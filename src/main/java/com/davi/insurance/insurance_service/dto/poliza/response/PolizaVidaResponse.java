package com.davi.insurance.insurance_service.dto.poliza.response;

import java.math.BigDecimal;
import java.util.List;

import com.davi.insurance.insurance_service.dto.beneficiario.BeneficiarioResponse;
import com.davi.insurance.insurance_service.model.enums.EstadoPoliza;
import com.davi.insurance.insurance_service.model.enums.TipoPoliza;

public record PolizaVidaResponse(
        Long id,
        String numeroPoliza,
        BigDecimal prima,
        TipoPoliza tipoPoliza,
        EstadoPoliza estado,
        BigDecimal sumaAsegurada,
        List<BeneficiarioResponse> beneficiarios
) implements PolizaResponse {}