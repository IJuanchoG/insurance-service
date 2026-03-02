package com.davi.insurance.insurance_service.service;

import com.davi.insurance.insurance_service.dto.beneficiario.BeneficiarioRequest;
import com.davi.insurance.insurance_service.dto.beneficiario.BeneficiarioResponse;
import com.davi.insurance.insurance_service.dto.poliza.request.PolizaVidaRequest;
import com.davi.insurance.insurance_service.dto.poliza.request.PolizaVehiculoRequest;
import com.davi.insurance.insurance_service.dto.poliza.request.PolizaSaludRequest;
import com.davi.insurance.insurance_service.dto.poliza.response.*;
import com.davi.insurance.insurance_service.exception.BusinessException;
import com.davi.insurance.insurance_service.exception.ResourceNotFoundException;
import com.davi.insurance.insurance_service.mapper.PolizaMapper;
import com.davi.insurance.insurance_service.model.entity.cliente.Cliente;
import com.davi.insurance.insurance_service.model.entity.poliza.*;
import com.davi.insurance.insurance_service.model.enums.BeneficiarioParentesco;
import com.davi.insurance.insurance_service.model.enums.EstadoPoliza;
import com.davi.insurance.insurance_service.model.enums.TipoCoberturaSalud;
import com.davi.insurance.insurance_service.model.enums.TipoPoliza;
import com.davi.insurance.insurance_service.repository.BeneficiarioRepository;
import com.davi.insurance.insurance_service.repository.ClienteRepository;
import com.davi.insurance.insurance_service.repository.PolizaRepository;
import com.davi.insurance.insurance_service.service.impl.PolizaServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("PolizaService - Tests")
class PolizaServiceTest {

    @Mock
    private PolizaRepository polizaRepository;
    @Mock
    private BeneficiarioRepository beneficiarioRepository;
    @Mock
    private ClienteRepository clienteRepository;
    @Mock
    private PolizaMapper mapper;

    @InjectMocks
    private PolizaServiceImpl service; // 👈 Impl, no la interface

    // ========================= FIXTURES =========================

    private Cliente clienteMock;
    private PolizaVidaRequest vidaRequest;
    private PolizaVehiculoRequest vehiculoRequest;
    private PolizaSaludRequest saludRequest;

    @BeforeEach
    void setUp() {
        // Cliente base reutilizable en todos los tests
        clienteMock = new Cliente();
        clienteMock.setId(1L);
        clienteMock.setNombres("Juan");
        clienteMock.setApellidos("Pérez");

        // Request base póliza vida — 1 beneficiario
        vidaRequest = new PolizaVidaRequest(
                1L,
                "PV-001",
                LocalDate.now(),
                LocalDate.now().plusYears(1),
                BigDecimal.valueOf(50_000),
                List.of(new BeneficiarioRequest("Ana", "Pérez", "123456", null)));

        // Request base póliza vehículo
        vehiculoRequest = new PolizaVehiculoRequest(
                1L,
                "PVH-001",
                LocalDate.now(),
                LocalDate.now().plusYears(1),
                "ABC123",
                "Toyota Corolla 2022",
                BigDecimal.valueOf(30_000));

        // Request base póliza salud
        saludRequest = new PolizaSaludRequest(
                1L,
                "PS-001",
                LocalDate.now(),
                LocalDate.now().plusYears(1),
                TipoCoberturaSalud.SOLO_CLIENTE, 0, 0, null);
    }

    // ========================= VIDA =========================

    @Test
    @DisplayName("Debe crear póliza de vida exitosamente")
    void debeCrearPolizaVida() {
        // Arrange
        PolizaVida polizaGuardada = new PolizaVida();
        polizaGuardada.setId(1L);
        polizaGuardada.setNumeroPoliza("PV-001");
        polizaGuardada.setSumaAsegurada(BigDecimal.valueOf(50_000));
        polizaGuardada.setEstado(EstadoPoliza.ACTIVA);

        PolizaVidaResponse responseMock = new PolizaVidaResponse(
                1L, "PV-001", BigDecimal.valueOf(1_000),
                TipoPoliza.VIDA, EstadoPoliza.ACTIVA,
                BigDecimal.valueOf(50_000), List.of());

        when(polizaRepository.existsPolizaVidaByClienteId(1L)).thenReturn(false);
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteMock));
        when(mapper.toEntity(vidaRequest)).thenReturn(new PolizaVida());
        when(polizaRepository.save(any())).thenReturn(polizaGuardada);
        when(mapper.toVidaResponse(any())).thenReturn(responseMock);

        // Act
        PolizaVidaResponse result = service.crearPolizaVida(vidaRequest);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.numeroPoliza()).isEqualTo("PV-001");
        assertThat(result.tipoPoliza()).isEqualTo(TipoPoliza.VIDA);
        assertThat(result.estado()).isEqualTo(EstadoPoliza.ACTIVA);

        verify(polizaRepository).existsPolizaVidaByClienteId(1L);
        verify(polizaRepository).save(any());
        verify(mapper).toVidaResponse(any());
    }

    @Test
    @DisplayName("Debe lanzar excepción si cliente ya tiene póliza de vida")
    void debeLanzarExcepcionSiClienteYaTienePolizaVida() {
        // Arrange
        when(polizaRepository.existsPolizaVidaByClienteId(1L)).thenReturn(true);

        // Act & Assert
        assertThatThrownBy(() -> service.crearPolizaVida(vidaRequest))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("ya tiene una póliza de vida");

        // Verificar que no se intentó guardar nada
        verify(polizaRepository, never()).save(any());
    }

    @Test
    @DisplayName("Debe lanzar excepción si póliza de vida tiene más de 2 beneficiarios")
    void debeLanzarExcepcionConMasDeDeneficiarios() {
        // Arrange — 3 beneficiarios
        PolizaVidaRequest requestInvalido = new PolizaVidaRequest(
                1L, "PV-002",
                LocalDate.now(), LocalDate.now().plusYears(1),
                BigDecimal.valueOf(50_000),
                List.of(
                        new BeneficiarioRequest("Ana", "Pérez", "111", null),
                        new BeneficiarioRequest("Luis", "Pérez", "222", null),
                        new BeneficiarioRequest("Marta", "Pérez", "333", null)));

        when(polizaRepository.existsPolizaVidaByClienteId(1L)).thenReturn(false);

        // Act & Assert
        assertThatThrownBy(() -> service.crearPolizaVida(requestInvalido))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Máximo 2 beneficiarios");

        verify(polizaRepository, never()).save(any());
    }

    // ========================= VEHICULO =========================

    @Test
    @DisplayName("Debe crear póliza de vehículo exitosamente")
    void debeCrearPolizaVehiculo() {
        // Arrange
        PolizaVehiculo polizaGuardada = new PolizaVehiculo();
        polizaGuardada.setId(1L);
        polizaGuardada.setNumeroPoliza("PVH-001");

        PolizaVehiculoResponse responseMock = new PolizaVehiculoResponse(
                1L, "PVH-001", BigDecimal.valueOf(1_500),
                TipoPoliza.VEHICULO, EstadoPoliza.ACTIVA,
                "ABC123", "Toyota Corolla 2022", BigDecimal.valueOf(30_000));

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteMock));
        when(mapper.toEntity(vehiculoRequest)).thenReturn(new PolizaVehiculo());
        when(polizaRepository.save(any())).thenReturn(polizaGuardada);
        when(mapper.toVehiculoResponse(any())).thenReturn(responseMock);

        // Act
        PolizaVehiculoResponse result = service.crearPolizaVehiculo(vehiculoRequest);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.placa()).isEqualTo("ABC123");
        assertThat(result.tipoPoliza()).isEqualTo(TipoPoliza.VEHICULO);

        verify(polizaRepository).save(any());
    }

    // ========================= SALUD =========================

    @Test
    @DisplayName("Debe crear póliza de salud con cobertura SOLO_CLIENTE")
    void debeCrearPolizaSaludSoloCliente() {
        // Arrange
        PolizaSalud polizaGuardada = new PolizaSalud();
        polizaGuardada.setId(1L);
        polizaGuardada.setTipoCobertura(TipoCoberturaSalud.SOLO_CLIENTE);

        PolizaSaludResponse responseMock = new PolizaSaludResponse(
                1L, "PS-001", BigDecimal.valueOf(100),
                TipoPoliza.SALUD, EstadoPoliza.ACTIVA,
                TipoCoberturaSalud.SOLO_CLIENTE, 0, 0, null);

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteMock));
        when(mapper.toEntity(saludRequest)).thenReturn(new PolizaSalud());
        when(polizaRepository.save(any())).thenReturn(polizaGuardada);
        when(mapper.toSaludResponse(any())).thenReturn(responseMock);

        // Act
        PolizaSaludResponse result = service.crearPolizaSalud(saludRequest);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.tipoCobertura()).isEqualTo(TipoCoberturaSalud.SOLO_CLIENTE);
        assertThat(result.prima()).isEqualByComparingTo(BigDecimal.valueOf(100));
    }

    @Test
    @DisplayName("Debe calcular prima correctamente para CON_PADRES con 2 padres")
    void debeCalcularPrimaConPadres() {
        PolizaSaludRequest requestConPadres = new PolizaSaludRequest(
                1L, "PS-002",
                LocalDate.now(), LocalDate.now().plusYears(1),
                TipoCoberturaSalud.CON_PADRES,
                2, // 👈 2 padres → prima = 100 + (30 * 2) = 160
                0,
                List.of(
                        new BeneficiarioRequest("Pedro", "Pérez", "111", BeneficiarioParentesco.PADRE),
                        new BeneficiarioRequest("María", "Pérez", "222", BeneficiarioParentesco.MADRE)));

        PolizaSalud polizaGuardada = new PolizaSalud();
        polizaGuardada.setId(1L);
        polizaGuardada.setTipoCobertura(TipoCoberturaSalud.CON_PADRES);

        PolizaSaludResponse responseMock = new PolizaSaludResponse(
                1L, "PS-002", BigDecimal.valueOf(160), // 👈 prima esperada
                TipoPoliza.SALUD, EstadoPoliza.ACTIVA,
                TipoCoberturaSalud.CON_PADRES, 2, 0, List.of());

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteMock));
        when(mapper.toEntity(requestConPadres)).thenReturn(new PolizaSalud());
        when(polizaRepository.save(any())).thenReturn(polizaGuardada);
        when(mapper.toSaludResponse(any())).thenReturn(responseMock);

        PolizaSaludResponse result = service.crearPolizaSalud(requestConPadres);

        assertThat(result.prima()).isEqualByComparingTo(BigDecimal.valueOf(160));
        assertThat(result.cantidadPadres()).isEqualTo(2);
    }
    // ========================= CONSULTAS =========================

    @Test
    @DisplayName("Debe obtener póliza por ID exitosamente")
    void debeObtenerPolizaPorId() {
        // Arrange
        PolizaVida poliza = new PolizaVida();
        poliza.setId(1L);
        poliza.setNumeroPoliza("PV-001");

        PolizaVidaResponse responseMock = new PolizaVidaResponse(
                1L, "PV-001", BigDecimal.valueOf(1_000),
                TipoPoliza.VIDA, EstadoPoliza.ACTIVA,
                BigDecimal.valueOf(50_000), List.of());

        when(polizaRepository.findById(1L)).thenReturn(Optional.of(poliza));
        when(mapper.toResponse(poliza)).thenReturn(responseMock);

        // Act
        PolizaResponse result = service.obtenerPorId(1L);

        // Assert
        assertThat(result).isNotNull();
        assertThat(result.numeroPoliza()).isEqualTo("PV-001");
        verify(polizaRepository).findById(1L);
    }

    @Test
    @DisplayName("Debe lanzar excepción si póliza no existe")
    void debeLanzarExcepcionSiPolizaNoExiste() {
        when(polizaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtenerPorId(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("no encontrada");

        verify(polizaRepository).findById(99L);
    }

    @Test
    @DisplayName("Debe listar pólizas de un cliente")
    void debeListarPolizasPorCliente() {
        // Arrange
        PolizaVida poliza = new PolizaVida();
        poliza.setId(1L);

        PolizaVidaResponse responseMock = new PolizaVidaResponse(
                1L, "PV-001", BigDecimal.valueOf(1_000),
                TipoPoliza.VIDA, EstadoPoliza.ACTIVA,
                BigDecimal.valueOf(50_000), List.of());

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteMock));
        when(polizaRepository.findByClienteId(1L)).thenReturn(List.of(poliza));
        when(mapper.toResponse(poliza)).thenReturn(responseMock);

        // Act
        List<PolizaResponse> result = service.listarPorCliente(1L);

        // Assert
        assertThat(result).hasSize(1);
        assertThat(result.get(0).numeroPoliza()).isEqualTo("PV-001");
    }

    @Test
    @DisplayName("Debe lanzar excepción si cliente no existe al listar pólizas")
    void debeLanzarExcepcionSiClienteNoExisteAlListar() {
        when(clienteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.listarPorCliente(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("no encontrado");
    }

    @Test
    @DisplayName("Debe lanzar excepción si cliente no existe al crear póliza vida")
    void debeLanzarExcepcionSiClienteNoExisteAlCrearVida() {
        when(polizaRepository.existsPolizaVidaByClienteId(1L)).thenReturn(false);
        when(clienteRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.crearPolizaVida(vidaRequest))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Debe crear póliza de salud con CON_FAMILIA")
    void debeCrearPolizaSaludConFamilia() {
        PolizaSaludRequest requestFamilia = new PolizaSaludRequest(
                1L, "PS-003",
                LocalDate.now(), LocalDate.now().plusYears(1),
                TipoCoberturaSalud.CON_FAMILIA, 0, 3, null);

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteMock));
        when(mapper.toEntity(requestFamilia)).thenReturn(new PolizaSalud());
        when(polizaRepository.save(any())).thenReturn(new PolizaSalud());
        when(mapper.toSaludResponse(any())).thenReturn(
                new PolizaSaludResponse(1L, "PS-003", BigDecimal.valueOf(190),
                        TipoPoliza.SALUD, EstadoPoliza.ACTIVA,
                        TipoCoberturaSalud.CON_FAMILIA, 0, 3, List.of()));

        PolizaSaludResponse result = service.crearPolizaSalud(requestFamilia);
        assertThat(result.tipoCobertura()).isEqualTo(TipoCoberturaSalud.CON_FAMILIA);
    }

    @Test
    @DisplayName("Debe listar beneficiarios de póliza de vida")
    void debeListarBeneficiariosPorPolizaVida() {
        PolizaVida poliza = new PolizaVida();
        poliza.setId(1L);

        when(polizaRepository.findById(1L)).thenReturn(Optional.of(poliza));
        when(beneficiarioRepository.findByPolizaVida_Id(1L)).thenReturn(List.of());

        List<BeneficiarioResponse> result = service.listarBeneficiariosPorPoliza(1L);
        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("Debe lanzar excepción al listar beneficiarios de póliza vehículo")
    void debeLanzarExcepcionBeneficiariosPolizaVehiculo() {
        PolizaVehiculo poliza = new PolizaVehiculo();
        poliza.setId(1L);

        when(polizaRepository.findById(1L)).thenReturn(Optional.of(poliza));

        assertThatThrownBy(() -> service.listarBeneficiariosPorPoliza(1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("no tiene beneficiarios");
    }
}