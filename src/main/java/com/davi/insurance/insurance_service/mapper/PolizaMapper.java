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
/**
 * Mapper responsible for translating between {@link Poliza} entities and their DTO representations.
 * <p>
 * This mapper handles the polymorphic hierarchy of policies (Vida, Vehículo, Salud) and maps
 * beneficiaries where applicable:
 * </p>
 * <ul>
 *   <li><b>PolizaSalud</b>: beneficiaries represent the covered family members (e.g. padres, cónyuge, hijos).</li>
 *   <li><b>PolizaVida</b>: beneficiaries represent the people designated to receive the payout.</li>
 * </ul>
 * <p>
 * Note: the {@code cliente} relationship is typically set in the service layer; request-to-entity methods
 * here focus on policy-specific fields.
 * </p>
 */
public class PolizaMapper {

    /**
     * Maps any {@link Poliza} subtype into the corresponding {@link PolizaResponse}.
     *
     * @param poliza the policy entity (Vida/Vehículo/Salud)
     * @return a subtype-specific response DTO
     * @throws IllegalStateException if the policy subtype is not supported
     */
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

    /**
     * Builds a {@link PolizaVida} entity from the request DTO.
     *
     * @param request request payload
     * @return policy entity with Vida-specific fields populated
     */
    public PolizaVida toEntity(PolizaVidaRequest request) {
        PolizaVida poliza = new PolizaVida();
        poliza.setNumeroPoliza(request.numeroPoliza());
        poliza.setFechaInicio(request.fechaInicio());
        poliza.setFechaFin(request.fechaFin());
        poliza.setSumaAsegurada(request.sumaAsegurada());
        return poliza;
    }

    /**
     * Builds a {@link PolizaVehiculo} entity from the request DTO.
     *
     * @param request request payload
     * @return policy entity with Vehículo-specific fields populated
     */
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

    /**
     * Builds a {@link PolizaSalud} entity from the request DTO.
     *
     * @param request request payload
     * @return policy entity with Salud-specific fields populated
     */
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

    /**
     * Maps a {@link Beneficiario} entity into a response DTO.
     *
     * @param b beneficiary entity
     * @return beneficiary response
     */
    public BeneficiarioResponse toBeneficiarioResponse(Beneficiario b) {
        return new BeneficiarioResponse(
                b.getId(),
                b.getNombres(),
                b.getApellidos(),
                b.getNumeroDocumento(), b.getParentesco());
    }

    /**
     * Convenience mapper for Vida responses.
     *
     * @param poliza vida policy entity
     * @return vida response including beneficiary list
     */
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

    /**
     * Convenience mapper for Vehículo responses.
     *
     * @param poliza vehicle policy entity
     * @return vehicle response
     */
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

    /**
     * Convenience mapper for Salud responses.
     *
     * @param poliza health policy entity
     * @return health response including beneficiary list
     */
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