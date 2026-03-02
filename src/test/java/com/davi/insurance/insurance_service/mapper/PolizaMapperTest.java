package com.davi.insurance.insurance_service.mapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.davi.insurance.insurance_service.dto.poliza.request.PolizaSaludRequest;
import com.davi.insurance.insurance_service.dto.poliza.request.PolizaVehiculoRequest;
import com.davi.insurance.insurance_service.dto.poliza.request.PolizaVidaRequest;
import com.davi.insurance.insurance_service.dto.poliza.response.PolizaResponse;
import com.davi.insurance.insurance_service.dto.poliza.response.PolizaSaludResponse;
import com.davi.insurance.insurance_service.dto.poliza.response.PolizaVehiculoResponse;
import com.davi.insurance.insurance_service.dto.poliza.response.PolizaVidaResponse;
import com.davi.insurance.insurance_service.model.entity.beneficiario.Beneficiario;
import com.davi.insurance.insurance_service.model.entity.cliente.Cliente;
import com.davi.insurance.insurance_service.model.entity.poliza.Poliza;
import com.davi.insurance.insurance_service.model.entity.poliza.PolizaSalud;
import com.davi.insurance.insurance_service.model.entity.poliza.PolizaVehiculo;
import com.davi.insurance.insurance_service.model.entity.poliza.PolizaVida;
import com.davi.insurance.insurance_service.model.enums.BeneficiarioParentesco;
import com.davi.insurance.insurance_service.model.enums.EstadoPoliza;
import com.davi.insurance.insurance_service.model.enums.TipoCoberturaSalud;
import com.davi.insurance.insurance_service.model.enums.TipoPoliza;

class PolizaMapperTest {

    private final PolizaMapper mapper = new PolizaMapper();
    private Cliente clienteMock;

    class PolizaFake extends Poliza {
    }

    @BeforeEach
    void setUp() {
        // Cliente base reutilizable en todos los tests
        clienteMock = new Cliente();
        clienteMock.setId(1L);
        clienteMock.setNombres("Juan");
        clienteMock.setApellidos("Pérez");
    }

    @Test
    void deberiaMapearPolizaVidaEnToResponse() {

        PolizaVida poliza = new PolizaVida();
        poliza.setId(1L);
        poliza.setNumeroPoliza("VID-001");
        poliza.setPrima(BigDecimal.valueOf(100));
        poliza.setEstado(EstadoPoliza.ACTIVA);
        poliza.setSumaAsegurada(BigDecimal.valueOf(10000));

        Beneficiario b = new Beneficiario();
        b.setId(10L);
        b.setNombres("Ana");
        b.setApellidos("Lopez");
        b.setNumeroDocumento("123");
        b.setParentesco(BeneficiarioParentesco.HIJO);

        poliza.setBeneficiarios(List.of(b));

        PolizaResponse response = mapper.toResponse(poliza);

        assertThat(response).isInstanceOf(PolizaVidaResponse.class);

        PolizaVidaResponse vidaResponse = (PolizaVidaResponse) response;

        assertThat(vidaResponse.numeroPoliza()).isEqualTo("VID-001");
        assertThat(vidaResponse.beneficiarios()).hasSize(1);
    }

    @Test
    void deberiaMapearPolizaVehiculoEnToResponse() {

        PolizaVehiculo poliza = new PolizaVehiculo();
        poliza.setId(2L);
        poliza.setNumeroPoliza("VEH-001");
        poliza.setPrima(BigDecimal.valueOf(300));
        poliza.setEstado(EstadoPoliza.ACTIVA);
        poliza.setPlaca("ABC123");
        poliza.setModelo("Mazda");
        poliza.setValorVehiculo(BigDecimal.valueOf(50000));

        PolizaResponse response = mapper.toResponse(poliza);

        assertThat(response).isInstanceOf(PolizaVehiculoResponse.class);
    }

    @Test
    void deberiaLanzarExcepcionCuandoTipoNoSoportado() {

        Poliza poliza = new PolizaFake();

        assertThatThrownBy(() -> mapper.toResponse(poliza))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Tipo no soportado");
    }

    @Test
    void deberiaMapearPolizaVidaRequestAToEntity() {

        PolizaVidaRequest request = new PolizaVidaRequest(clienteMock.getId(), "VID-1",
                LocalDate.now(),
                LocalDate.now().plusYears(1),
                BigDecimal.valueOf(20000), null);

        PolizaVida entity = mapper.toEntity(request);

        assertThat(entity.getNumeroPoliza()).isEqualTo("VID-1");
        assertThat(entity.getSumaAsegurada()).isEqualByComparingTo("20000");
    }

     @Test
    void deberiaMapearPolizaSaludRequestAToEntity() {

        PolizaSaludRequest request = new PolizaSaludRequest(clienteMock.getId(), "VID-1",
                LocalDate.now(),
                LocalDate.now().plusYears(1), TipoCoberturaSalud.SOLO_CLIENTE, 0, 0, null);

        PolizaSalud entity = mapper.toEntity(request);

        assertThat(entity.getNumeroPoliza()).isEqualTo("VID-1");
        assertThat(entity.getTipoCobertura()).isEqualTo(TipoCoberturaSalud.SOLO_CLIENTE);
    }

     @Test
    void deberiaMapearPolizaVehiculoRequestAToEntity() {

        PolizaVehiculoRequest request = new PolizaVehiculoRequest(clienteMock.getId(), "VID-1",
                LocalDate.now(),
                LocalDate.now().plusYears(1),
                "ABC123", "Toyota Corolla 2022", BigDecimal.valueOf(20000));

        PolizaVehiculo entity = mapper.toEntity(request);

        assertThat(entity.getNumeroPoliza()).isEqualTo("VID-1");
        assertThat(entity.getPlaca()).isEqualTo("ABC123");
    }

    @Test
    void deberiaMapearConMetodoDirectoToVidaResponse() {

        PolizaVida poliza = new PolizaVida();
        poliza.setNumeroPoliza("VID-99");
        poliza.setBeneficiarios(List.of());

        PolizaVidaResponse response = mapper.toVidaResponse(poliza);

        assertThat(response.numeroPoliza()).isEqualTo("VID-99");
    }

    @Test
    void debeMapearPolizaVehiculoAResponse() {
        PolizaVehiculo poliza = new PolizaVehiculo();
        poliza.setId(1L);
        poliza.setNumeroPoliza("PVH-001");
        poliza.setPrima(BigDecimal.valueOf(1500));
        poliza.setEstado(EstadoPoliza.ACTIVA);
        poliza.setPlaca("ABC123");
        poliza.setModelo("Toyota");
        poliza.setValorVehiculo(BigDecimal.valueOf(30000));

        PolizaVehiculoResponse response = mapper.toVehiculoResponse(poliza);

        assertThat(response.placa()).isEqualTo("ABC123");
        assertThat(response.tipoPoliza()).isEqualTo(TipoPoliza.VEHICULO);
    }

    @Test
    void debeMapearPolizaSaludAResponse() {
        PolizaSalud poliza = new PolizaSalud();
        poliza.setId(1L);
        poliza.setNumeroPoliza("PS-001");
        poliza.setPrima(BigDecimal.valueOf(100));
        poliza.setEstado(EstadoPoliza.ACTIVA);
        poliza.setTipoCobertura(TipoCoberturaSalud.SOLO_CLIENTE);

        PolizaSaludResponse response = mapper.toSaludResponse(poliza);

        assertThat(response.tipoCobertura()).isEqualTo(TipoCoberturaSalud.SOLO_CLIENTE);
        assertThat(response.tipoPoliza()).isEqualTo(TipoPoliza.SALUD);
    }
}
