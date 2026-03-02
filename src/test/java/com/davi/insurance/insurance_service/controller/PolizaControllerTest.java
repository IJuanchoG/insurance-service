package com.davi.insurance.insurance_service.controller;

import com.davi.insurance.insurance_service.dto.poliza.response.PolizaSaludResponse;
import com.davi.insurance.insurance_service.dto.poliza.response.PolizaVehiculoResponse;
import com.davi.insurance.insurance_service.dto.poliza.response.PolizaVidaResponse;
import com.davi.insurance.insurance_service.model.enums.EstadoPoliza;
import com.davi.insurance.insurance_service.model.enums.TipoCoberturaSalud;
import com.davi.insurance.insurance_service.model.enums.TipoPoliza;
import com.davi.insurance.insurance_service.service.PolizaService;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import java.math.BigDecimal;
import java.util.List;

@WebMvcTest(PolizaController.class)
class PolizaControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PolizaService polizaService;

    @Test
    @DisplayName("POST /polizas/vida debe retornar 201")
    void shouldReturnCreated() throws Exception {

        String json = """
                {
                    "clienteId": 1,
                    "numeroPoliza": "PV-001",
                    "fechaInicio": "2025-01-01",
                    "fechaFin": "2026-01-01",
                    "sumaAsegurada": 100000,
                    "beneficiarios": [
                        {
                            "nombres": "Ana",
                            "apellidos": "Pérez",
                            "numeroDocumento": "123456"
                        }
                    ]
                }
                """;

        // Mock del service para que no falle internamente
        when(polizaService.crearPolizaVida(any()))
                .thenReturn(new PolizaVidaResponse(
                        1L, "PV-001", BigDecimal.valueOf(2000),
                        TipoPoliza.VIDA, EstadoPoliza.ACTIVA,
                        BigDecimal.valueOf(100000), List.of()));

        mockMvc.perform(post("/polizas/vida") // 👈 ajusta al endpoint real
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Debe crear póliza de vehículo exitosamente")
    void debeCrearPolizaVehiculo() throws Exception {
        PolizaVehiculoResponse response = new PolizaVehiculoResponse(
                1L, "PVH-001", BigDecimal.valueOf(1500),
                TipoPoliza.VEHICULO, EstadoPoliza.ACTIVA,
                "ABC123", "Toyota Corolla 2022", BigDecimal.valueOf(30000));

        when(polizaService.crearPolizaVehiculo(any())).thenReturn(response);

        mockMvc.perform(post("/polizas/vehiculo")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                            {
                                "clienteId": 1,
                                "numeroPoliza": "PVH-001",
                                "fechaInicio": "2026-01-01",
                                "fechaFin": "2027-01-01",
                                "placa": "ABC123",
                                "modelo": "Toyota Corolla 2022",
                                "valorVehiculo": 30000
                            }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.placa").value("ABC123"));
    }

    @Test
    @DisplayName("Debe crear póliza de salud exitosamente")
    void debeCrearPolizaSalud() throws Exception {
        PolizaSaludResponse response = new PolizaSaludResponse(
                1L, "PS-001", BigDecimal.valueOf(100),
                TipoPoliza.SALUD, EstadoPoliza.ACTIVA,
                TipoCoberturaSalud.SOLO_CLIENTE, 0, 0, List.of());

        when(polizaService.crearPolizaSalud(any())).thenReturn(response);

        mockMvc.perform(post("/polizas/salud")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                            {
                                "clienteId": 1,
                                "numeroPoliza": "PS-001",
                                "fechaInicio": "2026-01-01",
                                "fechaFin": "2027-01-01",
                                "tipoCobertura": "SOLO_CLIENTE",
                                "cantidadPadres": 0,
                                "cantidadDependientes": 0
                            }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipoCobertura").value("SOLO_CLIENTE"));
    }

    @Test
    @DisplayName("Debe listar pólizas de un cliente")
    void debeListarPolizasPorCliente() throws Exception {
        when(polizaService.listarPorCliente(1L)).thenReturn(List.of());

        mockMvc.perform(get("/polizas/cliente/1"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Debe listar beneficiarios de una póliza")
    void debeListarBeneficiarios() throws Exception {
        when(polizaService.listarBeneficiariosPorPoliza(1L)).thenReturn(List.of());

        mockMvc.perform(get("/polizas/1/beneficiarios"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Debe obtener póliza por ID")
    void debeObtenerPolizaPorId() throws Exception {
        PolizaVidaResponse response = new PolizaVidaResponse(
                1L, "PV-001", BigDecimal.valueOf(1000),
                TipoPoliza.VIDA, EstadoPoliza.ACTIVA,
                BigDecimal.valueOf(50000), List.of());

        when(polizaService.obtenerPorId(1L)).thenReturn(response);

        mockMvc.perform(get("/polizas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numeroPoliza").value("PV-001"));
    }
}