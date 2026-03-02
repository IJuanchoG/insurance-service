package com.davi.insurance.insurance_service.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import com.davi.insurance.insurance_service.dto.beneficiario.BeneficiarioResponse;
import com.davi.insurance.insurance_service.dto.poliza.request.*;
import com.davi.insurance.insurance_service.dto.poliza.response.*;
import com.davi.insurance.insurance_service.exception.BusinessException;
import com.davi.insurance.insurance_service.exception.ResourceNotFoundException;
import com.davi.insurance.insurance_service.mapper.PolizaMapper;
import com.davi.insurance.insurance_service.model.entity.cliente.Cliente;
import com.davi.insurance.insurance_service.model.entity.poliza.*;
import com.davi.insurance.insurance_service.model.entity.beneficiario.Beneficiario;
import com.davi.insurance.insurance_service.model.enums.EstadoPoliza;
import com.davi.insurance.insurance_service.repository.BeneficiarioRepository;
import com.davi.insurance.insurance_service.repository.ClienteRepository;
import com.davi.insurance.insurance_service.repository.PolizaRepository;
import com.davi.insurance.insurance_service.service.PolizaService;

/**
 * Service implementation for {@code Poliza} (policy) operations.
 * <p>
 * Responsibilities:
 * </p>
 * <ul>
 *   <li>Create specific policies for Life, Vehicle and Health.</li>
 *   <li>Enforce business rules for beneficiaries and policies per client.</li>
 *   <li>Translate persistence entities to/from DTOs via {@link PolizaMapper}.</li>
 *   <li>Provide consistent domain exceptions for API error handling.</li>
 * </ul>
 */
@Service
@RequiredArgsConstructor
@Transactional
public class PolizaServiceImpl implements PolizaService {

    private final PolizaRepository polizaRepository;
    private final BeneficiarioRepository beneficiarioRepository;
    private final ClienteRepository clienteRepository;
    private final PolizaMapper mapper;

    // ========================= LIFE =========================

    /**
     * Creates a life insurance policy for a client.
     * Rules:
     * <ul>
     *   <li>Only one life policy is allowed per client.</li>
     *   <li>Maximum of two beneficiaries.</li>
     * </ul>
     *
     * @param request life policy data
     * @return created life policy
     * @throws BusinessException if the client already has a life policy or exceeds the beneficiary limit
     */
    @Override
    public PolizaVidaResponse crearPolizaVida(PolizaVidaRequest request) {

        if (polizaRepository.existsPolizaVidaByClienteId(request.clienteId())) {
            throw new BusinessException("El cliente ya tiene una póliza de vida activa");
        }

        if (request.beneficiarios().size() > 2) {
            throw new BusinessException("Máximo 2 beneficiarios permitidos en póliza de vida");
        }

        Cliente cliente = buscarCliente(request.clienteId());

        PolizaVida poliza = mapper.toEntity(request);
        poliza.setCliente(cliente);
        poliza.setEstado(EstadoPoliza.ACTIVA);
        poliza.setPrima(calcularPrimaVida(request.sumaAsegurada()));

        List<Beneficiario> beneficiarios = request.beneficiarios().stream()
                .map(b -> {
                    Beneficiario ben = new Beneficiario();
                    ben.setNombres(b.nombres());
                    ben.setApellidos(b.apellidos());
                    ben.setNumeroDocumento(b.numeroDocumento());
                    ben.setParentesco(b.parentesco());
                    ben.setPolizaVida(poliza);
                    return ben;
                })
                .toList();

        poliza.getBeneficiarios().addAll(beneficiarios);

        return mapper.toVidaResponse(polizaRepository.save(poliza));
    }

    // ========================= VEHICLE =========================

    /**
     * Creates a vehicle policy for a client.
     * A client can have multiple vehicle policies (one per insured vehicle).
     *
     * @param request vehicle policy data
     * @return created vehicle policy
     */
    @Override
    public PolizaVehiculoResponse crearPolizaVehiculo(PolizaVehiculoRequest request) {

        Cliente cliente = buscarCliente(request.clienteId());

        PolizaVehiculo poliza = mapper.toEntity(request);
        poliza.setCliente(cliente);
        poliza.setEstado(EstadoPoliza.ACTIVA);
        poliza.setPrima(calcularPrimaVehiculo(request.valorVehiculo()));

        return mapper.toVehiculoResponse(polizaRepository.save(poliza));
    }

    // ========================= HEALTH =========================

    /**
     * Creates a health policy for a client.
     * The premium varies according to the selected coverage type.
     *
     * @param request health policy data
     * @return created health policy
     */
    @Override
    public PolizaSaludResponse crearPolizaSalud(PolizaSaludRequest request) {

        Cliente cliente = buscarCliente(request.clienteId());

        PolizaSalud poliza = mapper.toEntity(request);
        poliza.setCliente(cliente);
        poliza.setEstado(EstadoPoliza.ACTIVA);
        poliza.setPrima(calcularPrimaSalud(request));
        if (request.beneficiarios() != null) {
            List<Beneficiario> beneficiarios = request.beneficiarios().stream()
                    .map(b -> {
                        if (b.parentesco() == null) {
                            throw new BusinessException(
                                    "El parentesco es obligatorio para beneficiarios de póliza de salud");
                        }
                        Beneficiario ben = new Beneficiario();
                        ben.setNombres(b.nombres());
                        ben.setApellidos(b.apellidos());
                        ben.setNumeroDocumento(b.numeroDocumento());
                        ben.setParentesco(b.parentesco());
                        ben.setPolizaSalud(poliza);
                        return ben;
                    })
                    .toList();
            poliza.getBeneficiarios().addAll(beneficiarios);
        }

        return mapper.toSaludResponse(polizaRepository.save(poliza));
    }

    // ========================= QUERIES =========================

    /**
     * Retrieves policy details by id.
     *
     * @param id policy identifier
     * @return policy detail
     * @throws ResourceNotFoundException if the policy does not exist
     */
    @Override
    @Transactional(readOnly = true)
    public PolizaResponse obtenerPorId(Long id) {
        Poliza poliza = polizaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Póliza no encontrada con id: " + id));

        return mapper.toResponse(poliza);
    }

    /**
     * Lists all policies for a client.
     *
     * @param clienteId client identifier
     * @return list of client policies
     * @throws ResourceNotFoundException if the client does not exist
     */
    @Override
    @Transactional(readOnly = true)
    public List<PolizaResponse> listarPorCliente(Long clienteId) {
        buscarCliente(clienteId); // validate that the client exists

        return polizaRepository.findByClienteId(clienteId)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    /**
     * Lists beneficiaries of a policy.
     * <p>
     * Supported types:
     * </p>
     * <ul>
     *   <li>{@link PolizaVida}: payout beneficiaries.</li>
     *   <li>{@link PolizaSalud}: covered relatives.</li>
     * </ul>
     *
     * @param polizaId policy identifier
     * @return beneficiary list
     * @throws ResourceNotFoundException if the policy does not exist
     * @throws BusinessException         if the policy type does not have beneficiaries
     */
    @Override
    @Transactional(readOnly = true)
    public List<BeneficiarioResponse> listarBeneficiariosPorPoliza(Long polizaId) {
        Poliza poliza = polizaRepository.findById(polizaId)
                .orElseThrow(() -> new ResourceNotFoundException("Póliza no encontrada con id: " + polizaId));

        return switch (poliza) {
            case PolizaVida v -> beneficiarioRepository.findByPolizaVida_Id(v.getId())
                    .stream().map(mapper::toBeneficiarioResponse).toList();
            case PolizaSalud s -> beneficiarioRepository.findByPolizaSalud_Id(s.getId())
                    .stream().map(mapper::toBeneficiarioResponse).toList();
            default -> throw new BusinessException(
                    "La póliza tipo " + poliza.getClass().getSimpleName() + " no tiene beneficiarios");
        };
    }

    // ========================= PRIVATE HELPERS =========================

    /**
     * Finds a client by id or throws if it does not exist.
     */
    private Cliente buscarCliente(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con id: " + id));
    }

    /**
     * Life policy premium = 2% of the insured amount.
     */
    private BigDecimal calcularPrimaVida(BigDecimal sumaAsegurada) {
        return sumaAsegurada.multiply(BigDecimal.valueOf(0.02));
    }

    /**
     * Vehicle policy premium = 5% of vehicle value.
     */
    private BigDecimal calcularPrimaVehiculo(BigDecimal valorVehiculo) {
        return valorVehiculo.multiply(BigDecimal.valueOf(0.05));
    }

    /**
     * Health policy premium based on coverage type.
     */
    private BigDecimal calcularPrimaSalud(PolizaSaludRequest request) {
        BigDecimal tarifaAdicional = BigDecimal.valueOf(30); // por cada familiar

        return switch (request.tipoCobertura()) {
            case SOLO_CLIENTE -> BigDecimal.valueOf(100);
            case CON_PADRES -> {
                int padres = request.cantidadPadres() != null ? request.cantidadPadres() : 0;
                yield BigDecimal.valueOf(100)
                        .add(tarifaAdicional.multiply(BigDecimal.valueOf(padres)));
            }
            case CON_FAMILIA -> {
                int dependientes = request.cantidadDependientes() != null ? request.cantidadDependientes() : 0;
                yield BigDecimal.valueOf(100)
                        .add(tarifaAdicional.multiply(BigDecimal.valueOf(dependientes)));
            }
        };
    }
}