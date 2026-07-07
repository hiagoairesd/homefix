package com.ufcg.psoft.commerce.repository;

import com.ufcg.psoft.commerce.model.HistoricoAlteracaoPlano;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistoricoAlteracaoPlanoRepository extends JpaRepository<HistoricoAlteracaoPlano, Long> {

    List<HistoricoAlteracaoPlano> findByClienteIdOrderByDataAlteracaoDesc(Long clienteId);
}
