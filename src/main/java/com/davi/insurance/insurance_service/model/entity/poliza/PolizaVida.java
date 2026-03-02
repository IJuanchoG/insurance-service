package com.davi.insurance.insurance_service.model.entity.poliza;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.davi.insurance.insurance_service.model.entity.beneficiario.Beneficiario;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "poliza_vida")
@DiscriminatorValue("VIDA")
@Getter
@Setter
@NoArgsConstructor
public class PolizaVida extends Poliza {

    @Column(name = "suma_asegurada", nullable = false)
    private BigDecimal sumaAsegurada;

    @OneToMany(mappedBy = "polizaVida", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Beneficiario> beneficiarios = new ArrayList<>();
}