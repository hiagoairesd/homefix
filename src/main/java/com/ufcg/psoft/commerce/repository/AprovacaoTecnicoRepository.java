package com.ufcg.psoft.commerce.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ufcg.psoft.commerce.model.AprovacaoTecnico;
import com.ufcg.psoft.commerce.model.EmpresaPrestadora;
import com.ufcg.psoft.commerce.model.StatusAprovacao;
import com.ufcg.psoft.commerce.model.Tecnico;

public interface AprovacaoTecnicoRepository
        extends JpaRepository<AprovacaoTecnico, Long> {

    Optional<AprovacaoTecnico> 
    findByEmpresaAndTecnico(EmpresaPrestadora empresa, Tecnico tecnico);

    boolean existsByTecnicoAndStatus(
        Tecnico tecnico,
        StatusAprovacao status
    );
}


