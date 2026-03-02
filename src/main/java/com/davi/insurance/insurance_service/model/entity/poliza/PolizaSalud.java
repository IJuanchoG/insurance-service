package com.davi.insurance.insurance_service.model.entity.poliza;

import java.util.ArrayList;
import java.util.List;

import com.davi.insurance.insurance_service.model.entity.beneficiario.Beneficiario;
import com.davi.insurance.insurance_service.model.enums.TipoCoberturaSalud;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "poliza_salud")
@DiscriminatorValue("SALUD")
@Getter
@Setter
@NoArgsConstructor
public class PolizaSalud extends Poliza {

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_cobertura", nullable = false)
    private TipoCoberturaSalud tipoCobertura;
    @Column(name = "cantidad_padres")
    private Integer cantidadPadres;       
    @Column(name = "cantidad_dependientes")
    private Integer cantidadDependientes;
    @OneToMany(mappedBy = "polizaSalud", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Beneficiario> beneficiarios = new ArrayList<>();
}