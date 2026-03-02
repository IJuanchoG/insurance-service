package com.davi.insurance.insurance_service.dto.poliza.response;

import java.math.BigDecimal;

import com.davi.insurance.insurance_service.model.enums.EstadoPoliza;
import com.davi.insurance.insurance_service.model.enums.TipoPoliza;

public sealed interface PolizaResponse
        permits PolizaVidaResponse,
                PolizaVehiculoResponse,
                PolizaSaludResponse {

    Long id();
    String numeroPoliza();
    BigDecimal prima();
    TipoPoliza tipoPoliza();
    EstadoPoliza estado();
}