package com.ufcg.psoft.commerce.controller;

import com.ufcg.psoft.commerce.dto.CatalogoCatalogagemResponseDTO;
import com.ufcg.psoft.commerce.dto.FiltrosCatalogoRequestDTO;
import com.ufcg.psoft.commerce.service.catalogo.CatalogoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(
        name = "Catálogo de Serviços",
        description = "Operações para consultar serviços contratáveis por cliente"
)
@RestController
@RequestMapping(
        value = "/catalogo",
        produces = MediaType.APPLICATION_JSON_VALUE
)
public class CatalogoController {

    @Autowired
    private CatalogoService catalogoService;

    @Operation(
            summary = "Listar catálogo de serviços por plano",
            description = "Retorna o catálogo de serviços contratáveis baseado no plano do cliente"
    )
    @PostMapping("/servicos/{clienteId}")
    public ResponseEntity<List<CatalogoCatalogagemResponseDTO>> listarCatalogoPorPlano(
            @PathVariable Long clienteId,
            @RequestParam String codigo,
            @RequestBody(required = false) FiltrosCatalogoRequestDTO filtros) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(catalogoService.listarCatalogoPorPlano(clienteId, codigo, filtros));
    }
}
