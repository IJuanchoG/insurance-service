package com.davi.insurance.insurance_service.repository;

import com.davi.insurance.insurance_service.model.entity.cliente.Cliente;
import com.davi.insurance.insurance_service.model.enums.TipoDocumento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByTipoDocumentoAndNumeroDocumento(TipoDocumento tipoDocumento, String numeroDocumento);

    Optional<Cliente> findByTipoDocumentoAndNumeroDocumentoAndIdNot(TipoDocumento tipoDocumento, String numeroDocumento, Long id);
}