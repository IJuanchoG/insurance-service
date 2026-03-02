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
import com.davi.insurance.insurance_service.model.enums.TipoCoberturaSalud;
import com.davi.insurance.insurance_service.repository.BeneficiarioRepository;
import com.davi.insurance.insurance_service.repository.ClienteRepository;
import com.davi.insurance.insurance_service.repository.PolizaRepository;
import com.davi.insurance.insurance_service.service.PolizaService;

/**
 * Implementación del servicio de gestión de pólizas.
 * Maneja la lógica de negocio para Vida, Vehículo y Salud.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class PolizaServiceImpl implements PolizaService {

    private final PolizaRepository polizaRepository;
    private final BeneficiarioRepository beneficiarioRepository;
    private final ClienteRepository clienteRepository;
    private final PolizaMapper mapper;

    // ========================= VIDA =========================

    /**
     * Crea una póliza de vida para un cliente.
     * Reglas:
     * - Solo puede existir 1 póliza de vida por cliente.
     * - Máximo 2 beneficiarios.
     *
     * @param request datos de la póliza de vida
     * @return respuesta con la póliza creada
     * @throws BusinessException si el cliente ya tiene póliza de vida o supera el
     *                           límite de beneficiarios
     */
    @Override
    public PolizaVidaResponse crearPolizaVida(PolizaVidaRequest request) {

        // Regla: solo 1 póliza de vida por cliente
        if (polizaRepository.existsPolizaVidaByClienteId(request.clienteId())) {
            throw new BusinessException("El cliente ya tiene una póliza de vida activa");
        }

        // Regla: máximo 2 beneficiarios
        if (request.beneficiarios().size() > 2) {
            throw new BusinessException("Máximo 2 beneficiarios permitidos en póliza de vida");
        }

        Cliente cliente = buscarCliente(request.clienteId());

        // Usar mapper para construir la entidad
        PolizaVida poliza = mapper.toEntity(request);
        poliza.setCliente(cliente);
        poliza.setEstado(EstadoPoliza.ACTIVA);
        poliza.setPrima(calcularPrimaVida(request.sumaAsegurada()));

        // Mapear y asociar beneficiarios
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

    // ========================= VEHICULO =========================

    /**
     * Crea una póliza de vehículo para un cliente.
     * Un cliente puede tener múltiples pólizas de vehículo.
     *
     * @param request datos de la póliza de vehículo
     * @return respuesta con la póliza creada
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

    // ========================= SALUD =========================

    /**
     * Crea una póliza de salud para un cliente.
     * La prima varía según el tipo de cobertura.
     *
     * @param request datos de la póliza de salud
     * @return respuesta con la póliza creada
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

    // ========================= CONSULTAS =========================

    /**
     * Obtiene el detalle de una póliza por su ID.
     *
     * @param id identificador de la póliza
     * @return respuesta con el detalle de la póliza
     * @throws ResourceNotFoundException si no existe la póliza
     */
    @Override
    @Transactional(readOnly = true)
    public PolizaResponse obtenerPorId(Long id) {
        Poliza poliza = polizaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Póliza no encontrada con id: " + id));

        return mapper.toResponse(poliza);
    }

    /**
     * Lista todas las pólizas de un cliente.
     *
     * @param clienteId identificador del cliente
     * @return lista de pólizas del cliente
     * @throws ResourceNotFoundException si el cliente no existe
     */
    @Override
    @Transactional(readOnly = true)
    public List<PolizaResponse> listarPorCliente(Long clienteId) {
        buscarCliente(clienteId); // valida que el cliente exista

        return polizaRepository.findByClienteId(clienteId)
                .stream()
                .map(mapper::toResponse)
                .toList();
    }

    /**
     * Lista los beneficiarios de una póliza de vida.
     *
     * @param polizaId identificador de la póliza de vida
     * @return lista de beneficiarios
     * @throws ResourceNotFoundException si la póliza no existe
     * @throws BusinessException         si la póliza no es de tipo vida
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

    // ========================= HELPERS PRIVADOS =========================

    /**
     * Busca un cliente por ID o lanza excepción si no existe.
     */
    private Cliente buscarCliente(Long id) {
        return clienteRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Cliente no encontrado con id: " + id));
    }

    /**
     * Prima de vida = 2% de la suma asegurada.
     */
    private BigDecimal calcularPrimaVida(BigDecimal sumaAsegurada) {
        return sumaAsegurada.multiply(BigDecimal.valueOf(0.02));
    }

    /**
     * Prima de vehículo = 5% del valor del vehículo.
     */
    private BigDecimal calcularPrimaVehiculo(BigDecimal valorVehiculo) {
        return valorVehiculo.multiply(BigDecimal.valueOf(0.05));
    }

    /**
     * Prima de salud según tipo de cobertura.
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