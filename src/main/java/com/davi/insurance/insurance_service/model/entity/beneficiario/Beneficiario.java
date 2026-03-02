package com.davi.insurance.insurance_service.model.entity.beneficiario;

import com.davi.insurance.insurance_service.model.entity.poliza.PolizaSalud;
import com.davi.insurance.insurance_service.model.entity.poliza.PolizaVida;
import com.davi.insurance.insurance_service.model.enums.BeneficiarioParentesco;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "beneficiario")
@Getter
@Setter
@NoArgsConstructor
public class Beneficiario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombres;

    @Column(nullable = false)
    private String apellidos;

    @Column(nullable = false)
    private String numeroDocumento;

    @Enumerated(EnumType.STRING)
    @Column(name = "parentesco", nullable = true)
    private BeneficiarioParentesco parentesco;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "poliza_vida_id", nullable = true)
    private PolizaVida polizaVida;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "poliza_salud_id", nullable = true)
    private PolizaSalud polizaSalud;
}