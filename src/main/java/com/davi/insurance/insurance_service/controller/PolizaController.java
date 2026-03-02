package com.davi.insurance.insurance_service.controller;

import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import com.davi.insurance.insurance_service.dto.beneficiario.BeneficiarioResponse;
import com.davi.insurance.insurance_service.dto.poliza.request.*;
import com.davi.insurance.insurance_service.dto.poliza.response.PolizaResponse;
import com.davi.insurance.insurance_service.service.PolizaService;

@RestController
@RequestMapping("/polizas")
@RequiredArgsConstructor
public class PolizaController {

    private final PolizaService polizaService;

    // ================= VIDA =================

    @PostMapping("/vida")
    public ResponseEntity<PolizaResponse> crearVida(
            @Valid @RequestBody PolizaVidaRequest request) {

        PolizaResponse response = polizaService.crearPolizaVida(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ================= VEHICULO =================

    @PostMapping("/vehiculo")
    public ResponseEntity<PolizaResponse> crearVehiculo(
            @Valid @RequestBody PolizaVehiculoRequest request) {

        PolizaResponse response = polizaService.crearPolizaVehiculo(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ================= SALUD =================

    @PostMapping("/salud")
    public ResponseEntity<PolizaResponse> crearSalud(
            @Valid @RequestBody PolizaSaludRequest request) {

        PolizaResponse response = polizaService.crearPolizaSalud(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ================= GET =================

    @GetMapping("/{id}")
    public ResponseEntity<PolizaResponse> obtenerPorId(@PathVariable Long id) {

        PolizaResponse response = polizaService.obtenerPorId(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/beneficiarios")
    public ResponseEntity<List<BeneficiarioResponse>> obtenerBeneficiariosPorId(@PathVariable Long id) {

        List<BeneficiarioResponse> response = polizaService.listarBeneficiariosPorPoliza(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/cliente/{id}")
    public ResponseEntity<List<PolizaResponse>> obtenerPolizasPorId(@PathVariable Long id) {

        List<PolizaResponse> response = polizaService.listarPorCliente(id);
        return ResponseEntity.ok(response);
    }
}