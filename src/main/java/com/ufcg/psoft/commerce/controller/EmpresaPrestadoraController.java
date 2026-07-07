package com.ufcg.psoft.commerce.controller;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import com.ufcg.psoft.commerce.dto.EmpresaCreateDTO;
import com.ufcg.psoft.commerce.dto.EmpresaResponseDTO;
import com.ufcg.psoft.commerce.service.empresa.EmpresaPrestadoraService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

import java.util.List;

@RestController
@RequestMapping("/empresas")
@Tag(name = "Empresas Prestadoras", description = "Gerenciamento de empresas prestadoras de serviço")
public class EmpresaPrestadoraController {

    @Autowired
    private EmpresaPrestadoraService empresaService;


    @Operation(summary = "Criar empresa", description = "Cria uma nova empresa prestadora de serviço")
    @PostMapping
    public ResponseEntity<EmpresaResponseDTO> criar(
        @RequestBody @Valid EmpresaCreateDTO empresaCreateDTO
    ) {
        EmpresaResponseDTO empresaResponseDTO = empresaService.criar(empresaCreateDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(empresaResponseDTO);
    }

    @Operation(summary = "Atualizar empresa", description = "Atualiza as informações de uma empresa prestadora de serviço")
    @PutMapping("/{id}")
    public EmpresaResponseDTO alterar(
            @PathVariable Long id,
            @RequestParam String codigoAcesso,
            @RequestBody @Valid EmpresaCreateDTO empresaCreateDTO
    ) {
        return empresaService.alterar(id, codigoAcesso, empresaCreateDTO);
    }

    @Operation(summary = "Remover empresa", description = "Remove uma empresa prestadora de serviço do sistema")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(
        @PathVariable Long id,
        @RequestParam String codigoAcesso
    ) {
        empresaService.remover(id, codigoAcesso);
    }

    @Operation(summary = "Listar empresas", description = "Lista todas as empresas prestadoras de serviço")
    @GetMapping
    public List<EmpresaResponseDTO> listar() {
        return empresaService.listar();
    }

    @Operation(summary = "Recuperar empresa por ID", description = "Recupera as informações de uma empresa prestadora de serviço pelo ID")
    @GetMapping("/{id}")
    public EmpresaResponseDTO recuperar(@PathVariable Long id) {
        return empresaService.recuperar(id);
    }
}
