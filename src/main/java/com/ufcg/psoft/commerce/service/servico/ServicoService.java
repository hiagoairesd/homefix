package com.ufcg.psoft.commerce.service.servico;

import com.ufcg.psoft.commerce.dto.AlterarDisponibilidadeDTO;
import com.ufcg.psoft.commerce.dto.ServicoCreateDTO;
import com.ufcg.psoft.commerce.dto.ServicoResponseDTO;
import com.ufcg.psoft.commerce.dto.ServicoUpdateDTO;
import com.ufcg.psoft.commerce.dto.RegistrarInteresseDTO;

import java.util.List;

public interface ServicoService {

    ServicoResponseDTO criar(ServicoCreateDTO servicoCreateDTO);

    ServicoResponseDTO alterar(Long id, ServicoUpdateDTO servicoUpdateDTO);

    void remover(Long id);

    List<ServicoResponseDTO> listar();

    ServicoResponseDTO recuperar(Long id);

    ServicoResponseDTO alterarDisponibilidade(Long id, AlterarDisponibilidadeDTO alterarDisponibilidadeDTO);

    void registrarInteresse(Long id, RegistrarInteresseDTO registrarInteresseDTO);
}
