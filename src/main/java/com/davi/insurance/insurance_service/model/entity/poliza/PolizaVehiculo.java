package com.davi.insurance.insurance_service.model.entity.poliza;

import java.math.BigDecimal;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "poliza_vehiculo")
@DiscriminatorValue("VEHICULO")
@Getter
@Setter
@NoArgsConstructor
public class PolizaVehiculo extends Poliza {

    @Column(nullable = false)
    private String placa;

    @Column(nullable = false)
    private String modelo;

    @Column(name = "valor_vehiculo", nullable = false)
    private BigDecimal valorVehiculo;
}