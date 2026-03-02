package com.davi.insurance.insurance_service.dto.poliza.request;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PolizaVehiculoRequest(
                Long clienteId,
                String numeroPoliza,
                LocalDate fechaInicio,
                LocalDate fechaFin,
                String placa,
                String modelo,
                BigDecimal valorVehiculo) {
}