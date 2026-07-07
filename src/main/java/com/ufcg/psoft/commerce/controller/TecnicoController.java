package com.ufcg.psoft.commerce.controller;

import com.ufcg.psoft.commerce.dto.TecnicoCreateDTO;
import com.ufcg.psoft.commerce.dto.TecnicoResponseDTO;
import com.ufcg.psoft.commerce.dto.TecnicoUpdateDTO;
import com.ufcg.psoft.commerce.service.tecnico.TecnicoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(
        name = "Técnicos de Campo",
        description = "Operações de cadastro, consulta, atualização e remoção de técnicos de campo"
)
@RestController
@RequestMapping(
        value = "/tecnicos",
        produces = MediaType.APPLICATION_JSON_VALUE
)
public class TecnicoController {

    @Autowired
    TecnicoService tecnicoService;

    @Operation(
            summary = "Consultar técnico por ID",
            description = "Retorna os dados de um técnico cadastrado pelo seu identificador"
    )
    @GetMapping("/{id}")
    public ResponseEntity<TecnicoResponseDTO> recuperarTecnico(
            @PathVariable Long id) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(tecnicoService.recuperar(id));
    }

    @Operation(
            summary = "Listar técnicos",
            description = "Retorna todos os técnicos cadastrados na plataforma"
    )
    @GetMapping("")
    public ResponseEntity<List<TecnicoResponseDTO>> listarTecnicos() {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(tecnicoService.listar());
    }

    @Operation(
            summary = "Cadastrar técnico",
            description = "Cadastra um novo técnico na plataforma"
    )
    @PostMapping()
    public ResponseEntity<TecnicoResponseDTO> criarTecnico(
            @RequestBody @Valid TecnicoCreateDTO tecnicoCreateDto) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(tecnicoService.criar(tecnicoCreateDto));
    }

    @Operation(
            summary = "Atualizar técnico",
            description = "Atualiza os dados de um técnico existente. É necessário informar o código de acesso."
    )
    @PutMapping("/{id}")
    public ResponseEntity<TecnicoResponseDTO> atualizarTecnico(
            @PathVariable Long id,
            @RequestParam String codigoAcesso,
            @RequestBody @Valid TecnicoUpdateDTO tecnicoUpdateDto) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(tecnicoService.alterar(id, codigoAcesso, tecnicoUpdateDto));
    }

    @Operation(
            summary = "Remover técnico",
            description = "Remove um técnico da plataforma. É necessário informar o código de acesso."
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<String> excluirTecnico(
            @PathVariable Long id,
            @RequestParam String codigoAcesso) {
        tecnicoService.remover(id, codigoAcesso);
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body("");
    }
}
