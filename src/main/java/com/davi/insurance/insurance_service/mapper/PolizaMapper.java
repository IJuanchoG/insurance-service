package com.davi.insurance.insurance_service.mapper;

import java.util.stream.Collectors;

import org.springframework.stereotype.Component;

import com.davi.insurance.insurance_service.dto.beneficiario.BeneficiarioResponse;
import com.davi.insurance.insurance_service.dto.poliza.request.PolizaSaludRequest;
import com.davi.insurance.insurance_service.dto.poliza.request.PolizaVehiculoRequest;
import com.davi.insurance.insurance_service.dto.poliza.request.PolizaVidaRequest;
import com.davi.insurance.insurance_service.dto.poliza.response.*;
import com.davi.insurance.insurance_service.model.entity.poliza.*;
import com.davi.insurance.insurance_service.model.entity.beneficiario.Beneficiario;
import com.davi.insurance.insurance_service.model.enums.TipoPoliza;

@Component
public class PolizaMapper {

    public PolizaResponse toResponse(Poliza poliza) {

        return switch (poliza) {

            case PolizaVida vida -> new PolizaVidaResponse(
                    vida.getId(),
                    vida.getNumeroPoliza(),
                    vida.getPrima(),
                    TipoPoliza.VIDA,
                    vida.getEstado(),
                    vida.getSumaAsegurada(),
                    vida.getBeneficiarios()
                            .stream()
                            .map(this::toBeneficiarioResponse)
                            .collect(Collectors.toList()));

            case PolizaVehiculo vehiculo -> new PolizaVehiculoResponse(
                    vehiculo.getId(),
                    vehiculo.getNumeroPoliza(),
                    vehiculo.getPrima(),
                    TipoPoliza.VEHICULO,
                    vehiculo.getEstado(),
                    vehiculo.getPlaca(),
                    vehiculo.getModelo(),
                    vehiculo.getValorVehiculo());

            case PolizaSalud salud -> new PolizaSaludResponse(
                    salud.getId(),
                    salud.getNumeroPoliza(),
                    salud.getPrima(),
                    TipoPoliza.SALUD,
                    salud.getEstado(),
                    salud.getTipoCobertura(), salud.getCantidadPadres(), salud.getCantidadDependientes(),
                    salud.getBeneficiarios().stream()
                            .map(this::toBeneficiarioResponse)
                            .toList());
            default -> throw new IllegalStateException("Tipo no soportado: " + poliza.getClass());
        };
    }

    public PolizaVida toEntity(PolizaVidaRequest request) {
        PolizaVida poliza = new PolizaVida();
        poliza.setNumeroPoliza(request.numeroPoliza());
        poliza.setFechaInicio(request.fechaInicio());
        poliza.setFechaFin(request.fechaFin());
        poliza.setSumaAsegurada(request.sumaAsegurada());
        return poliza;
    }

    public PolizaVehiculo toEntity(PolizaVehiculoRequest request) {
        PolizaVehiculo poliza = new PolizaVehiculo();
        poliza.setNumeroPoliza(request.numeroPoliza());
        poliza.setFechaInicio(request.fechaInicio());
        poliza.setFechaFin(request.fechaFin());
        poliza.setPlaca(request.placa());
        poliza.setModelo(request.modelo());
        poliza.setValorVehiculo(request.valorVehiculo());
        return poliza;
    }

    public PolizaSalud toEntity(PolizaSaludRequest request) {
        PolizaSalud poliza = new PolizaSalud();
        poliza.setNumeroPoliza(request.numeroPoliza());
        poliza.setFechaInicio(request.fechaInicio());
        poliza.setFechaFin(request.fechaFin());
        poliza.setTipoCobertura(request.tipoCobertura());
        poliza.setCantidadPadres(request.cantidadPadres());
        poliza.setCantidadDependientes(request.cantidadDependientes());
        return poliza;
    }

    public BeneficiarioResponse toBeneficiarioResponse(Beneficiario b) {
        return new BeneficiarioResponse(
                b.getId(),
                b.getNombres(),
                b.getApellidos(),
                b.getNumeroDocumento(), b.getParentesco());
    }

    public PolizaVidaResponse toVidaResponse(PolizaVida poliza) {
        return new PolizaVidaResponse(
                poliza.getId(),
                poliza.getNumeroPoliza(),
                poliza.getPrima(),
                TipoPoliza.VIDA,
                poliza.getEstado(),
                poliza.getSumaAsegurada(),
                poliza.getBeneficiarios().stream()
                        .map(this::toBeneficiarioResponse)
                        .toList());
    }

    public PolizaVehiculoResponse toVehiculoResponse(PolizaVehiculo poliza) {
        return new PolizaVehiculoResponse(
                poliza.getId(),
                poliza.getNumeroPoliza(),
                poliza.getPrima(),
                TipoPoliza.VEHICULO,
                poliza.getEstado(),
                poliza.getPlaca(),
                poliza.getModelo(),
                poliza.getValorVehiculo());
    }

    public PolizaSaludResponse toSaludResponse(PolizaSalud poliza) {
        return new PolizaSaludResponse(
                poliza.getId(),
                poliza.getNumeroPoliza(),
                poliza.getPrima(),
                TipoPoliza.SALUD,
                poliza.getEstado(),
                poliza.getTipoCobertura(), poliza.getCantidadPadres(), poliza.getCantidadDependientes(),
                poliza.getBeneficiarios().stream()
                        .map(this::toBeneficiarioResponse)
                        .toList());
    }
}