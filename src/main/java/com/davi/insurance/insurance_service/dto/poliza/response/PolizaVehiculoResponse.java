package com.davi.insurance.insurance_service.dto.poliza.response;

import java.math.BigDecimal;

import com.davi.insurance.insurance_service.model.enums.EstadoPoliza;
import com.davi.insurance.insurance_service.model.enums.TipoPoliza;

public record PolizaVehiculoResponse(
        Long id,
        String numeroPoliza,
        BigDecimal prima,
        TipoPoliza tipoPoliza,
        EstadoPoliza estado,
        String placa,
        String modelo,
        BigDecimal valorVehiculo
) implements PolizaResponse {}