package com.ufcg.psoft.commerce.service.empresa;

import com.ufcg.psoft.commerce.dto.EmpresaCreateDTO;
import com.ufcg.psoft.commerce.dto.EmpresaResponseDTO;

import java.util.List;

public interface EmpresaPrestadoraService {

    EmpresaResponseDTO criar(EmpresaCreateDTO empresaCreateDTO);

    EmpresaResponseDTO alterar(
            Long id,
            String codigoAcesso,
            EmpresaCreateDTO empresaCreateDTO
    );

    void remover(Long id, String codigoAcesso);

    EmpresaResponseDTO recuperar(Long id);

    List<EmpresaResponseDTO> listar();
}
