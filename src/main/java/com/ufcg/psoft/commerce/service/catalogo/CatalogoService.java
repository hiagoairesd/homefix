package com.ufcg.psoft.commerce.service.catalogo;

import com.ufcg.psoft.commerce.dto.CatalogoCatalogagemResponseDTO;
import com.ufcg.psoft.commerce.dto.FiltrosCatalogoRequestDTO;
import com.ufcg.psoft.commerce.model.Plano;

import java.util.List;

public interface CatalogoService {

    List<CatalogoCatalogagemResponseDTO> listarCatalogoPorPlano(Long clienteId, String codigoAcesso, FiltrosCatalogoRequestDTO filtros);
}
