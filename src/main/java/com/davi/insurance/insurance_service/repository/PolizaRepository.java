package com.davi.insurance.insurance_service.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.davi.insurance.insurance_service.model.entity.poliza.Poliza;

@Repository
public interface PolizaRepository extends JpaRepository<Poliza, Long> {

    Optional<Poliza> findByNumeroPoliza(String numeroPoliza);

    boolean existsByNumeroPoliza(String numeroPoliza);

    List<Poliza> findByClienteId(Long clienteId);

    @Query("SELECT COUNT(p) > 0 FROM Poliza p WHERE p.cliente.id = :clienteId AND TYPE(p) = PolizaVida")
    boolean existsPolizaVidaByClienteId(@Param("clienteId") Long clienteId);

}