package com.davi.insurance.insurance_service.controller;

import lombok.RequiredArgsConstructor;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

import com.davi.insurance.insurance_service.dto.beneficiario.BeneficiarioResponse;
import com.davi.insurance.insurance_service.dto.poliza.request.*;
import com.davi.insurance.insurance_service.dto.poliza.response.PolizaResponse;
import com.davi.insurance.insurance_service.service.PolizaService;

@RestController
@RequestMapping("/polizas")
@RequiredArgsConstructor
@Tag(name = "Pólizas", description = "API de gestión de pólizas (Vida, Vehículo, Salud)")
public class PolizaController {

    private final PolizaService polizaService;

    @PostMapping("/vida")
    @Operation(summary = "Crear póliza de vida", description = "Crea una póliza de vida (máx. 1 por cliente, máx. 2 beneficiarios)")
    public ResponseEntity<PolizaResponse> crearVida(
            @Valid @RequestBody PolizaVidaRequest request) {

        PolizaResponse response = polizaService.crearPolizaVida(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/vehiculo")
    @Operation(summary = "Crear póliza de vehículo", description = "Crea una póliza para un vehículo (N vehículos por cliente)")
    public ResponseEntity<PolizaResponse> crearVehiculo(
            @Valid @RequestBody PolizaVehiculoRequest request) {

        PolizaResponse response = polizaService.crearPolizaVehiculo(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/salud")
    @Operation(summary = "Crear póliza de salud", description = "Crea póliza de salud (solo cliente, con padres o con familia; cargos adicionales aplicados)")
    public ResponseEntity<PolizaResponse> crearSalud(
            @Valid @RequestBody PolizaSaludRequest request) {

        PolizaResponse response = polizaService.crearPolizaSalud(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalle de póliza")
    public ResponseEntity<PolizaResponse> obtenerPorId(@PathVariable Long id) {

        PolizaResponse response = polizaService.obtenerPorId(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/beneficiarios")
    @Operation(summary = "Detalle de beneficiarios", description = "Lista beneficiarios de una póliza de vida o salud")
    public ResponseEntity<List<BeneficiarioResponse>> obtenerBeneficiariosPorId(@PathVariable Long id) {

        List<BeneficiarioResponse> response = polizaService.listarBeneficiariosPorPoliza(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/cliente/{id}")
    @Operation(summary = "Listar pólizas por cliente")
    public ResponseEntity<List<PolizaResponse>> obtenerPolizasPorId(@PathVariable Long id) {

        List<PolizaResponse> response = polizaService.listarPorCliente(id);
        return ResponseEntity.ok(response);
    }
}