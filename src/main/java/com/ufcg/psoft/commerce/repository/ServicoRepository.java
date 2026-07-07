package com.ufcg.psoft.commerce.repository;

import com.ufcg.psoft.commerce.model.Servico;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ServicoRepository extends JpaRepository<Servico, Long> {
    List<Servico> findAllByOrderByDisponivelDescNomeAsc();
}