package com.davi.insurance.insurance_service.repository;

import com.davi.insurance.insurance_service.model.entity.cliente.Cliente;
import com.davi.insurance.insurance_service.model.entity.poliza.PolizaVida;
import com.davi.insurance.insurance_service.model.enums.EstadoPoliza;
import com.davi.insurance.insurance_service.model.enums.TipoDocumento;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class PolizaRepositoryTest {

    @Autowired
    private TestEntityManager em;

    @Autowired
    private PolizaRepository polizaRepository;

    @Test
    @DisplayName("Debe guardar una póliza de vida con cliente")
    void shouldSavePolizaVida() {
        // 1. Crear y persistir cliente primero
        Cliente cliente = new Cliente();
        cliente.setNombres("Juan");
        cliente.setApellidos("Pérez");
        cliente.setEmail("juan@test.com");
        cliente.setTipoDocumento(TipoDocumento.CC);
        cliente.setNumeroDocumento("123456789");
        cliente.setTelefono("3001234567");
        cliente.setFechaNacimiento(LocalDate.of(1990, 1, 15));
        em.persist(cliente);
        em.flush();

        // 2. Crear póliza con cliente asignado
        PolizaVida poliza = new PolizaVida();
        poliza.setNumeroPoliza("PZ-001");
        poliza.setSumaAsegurada(BigDecimal.valueOf(100000));
        poliza.setCliente(cliente);
        poliza.setEstado(EstadoPoliza.ACTIVA);
        poliza.setFechaInicio(LocalDate.now());
        poliza.setFechaFin(LocalDate.now().plusYears(1));
        poliza.setPrima(BigDecimal.valueOf(2000));

        PolizaVida saved = (PolizaVida) polizaRepository.save(poliza);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getNumeroPoliza()).isEqualTo("PZ-001");
        assertThat(saved.getCliente().getId()).isEqualTo(cliente.getId());
    }

    @Test
    @DisplayName("Debe detectar póliza de vida existente para un cliente")
    void shouldDetectExistingPolizaVida() {
        Cliente cliente = new Cliente();
        cliente.setNombres("Ana");
        cliente.setApellidos("López");
        cliente.setEmail("ana@test.com");
        cliente.setTipoDocumento(TipoDocumento.CC);
        cliente.setNumeroDocumento("987654321");
        cliente.setTelefono("3001234567");
        cliente.setFechaNacimiento(LocalDate.of(1985, 1, 15));
        em.persist(cliente);

        PolizaVida poliza = new PolizaVida();
        poliza.setNumeroPoliza("PZ-002");
        poliza.setCliente(cliente);
        poliza.setEstado(EstadoPoliza.ACTIVA);
        poliza.setFechaInicio(LocalDate.now());
        poliza.setFechaFin(LocalDate.now().plusYears(1));
        poliza.setPrima(BigDecimal.valueOf(2000));
        poliza.setSumaAsegurada(BigDecimal.valueOf(100000));
        em.persist(poliza);
        em.flush();

        boolean existe = polizaRepository.existsPolizaVidaByClienteId(cliente.getId());

        assertThat(existe).isTrue();
    }
}