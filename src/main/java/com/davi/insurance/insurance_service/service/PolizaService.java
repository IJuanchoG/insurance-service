package com.davi.insurance.insurance_service.service;

import java.util.List;

import com.davi.insurance.insurance_service.dto.beneficiario.BeneficiarioResponse;
import com.davi.insurance.insurance_service.dto.poliza.request.*;
import com.davi.insurance.insurance_service.dto.poliza.response.PolizaResponse;

public interface PolizaService {

    PolizaResponse crearPolizaVida(PolizaVidaRequest request);

    PolizaResponse crearPolizaVehiculo(PolizaVehiculoRequest request);

    PolizaResponse crearPolizaSalud(PolizaSaludRequest request);

    PolizaResponse obtenerPorId(Long id);

    List<PolizaResponse> listarPorCliente(Long clienteId);

    List<BeneficiarioResponse> listarBeneficiariosPorPoliza(Long polizaId);
}