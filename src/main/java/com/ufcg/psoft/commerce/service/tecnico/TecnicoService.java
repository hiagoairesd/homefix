package com.ufcg.psoft.commerce.service.tecnico;

import com.ufcg.psoft.commerce.dto.TecnicoCreateDTO;
import com.ufcg.psoft.commerce.dto.TecnicoResponseDTO;
import com.ufcg.psoft.commerce.dto.TecnicoUpdateDTO;
import com.ufcg.psoft.commerce.model.Tecnico;

import java.util.List;

public interface TecnicoService {

    TecnicoResponseDTO criar(TecnicoCreateDTO tecnicoCreateDTO);

    TecnicoResponseDTO alterar(Long id, String codigoAcesso, TecnicoUpdateDTO tecnicoUpdateDTO);

    void remover(Long id, String codigoAcesso);

    List<TecnicoResponseDTO> listar();

    TecnicoResponseDTO recuperar(Long id);


}
