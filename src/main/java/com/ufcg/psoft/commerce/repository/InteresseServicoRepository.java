package com.ufcg.psoft.commerce.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.ufcg.psoft.commerce.model.InteresseServico;
import com.ufcg.psoft.commerce.model.Servico;

import java.util.List;

@Repository
public interface InteresseServicoRepository
        extends JpaRepository<InteresseServico, Long> {

    List<InteresseServico>
        findByServicoOrderByPrioridadeDescDataInteresseAsc(Servico servico);
}