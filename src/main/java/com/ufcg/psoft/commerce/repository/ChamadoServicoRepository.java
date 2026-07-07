package com.ufcg.psoft.commerce.repository;

import com.ufcg.psoft.commerce.model.chamado.Chamado;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChamadoServicoRepository extends JpaRepository<Chamado, Long> {
}
