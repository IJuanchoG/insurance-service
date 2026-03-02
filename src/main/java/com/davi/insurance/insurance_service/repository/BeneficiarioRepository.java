package com.davi.insurance.insurance_service.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.davi.insurance.insurance_service.model.entity.beneficiario.Beneficiario;

@Repository
public interface BeneficiarioRepository extends JpaRepository<Beneficiario, Long> {

    List<Beneficiario> findByPolizaVida_Id(Long polizaVidaId);

    List<Beneficiario> findByPolizaSalud_Id(Long polizaSaludId);
}