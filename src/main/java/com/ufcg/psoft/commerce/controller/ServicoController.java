package com.ufcg.psoft.commerce.controller;

import com.ufcg.psoft.commerce.dto.AlterarDisponibilidadeDTO;
import com.ufcg.psoft.commerce.dto.RegistrarInteresseDTO;
import com.ufcg.psoft.commerce.dto.ServicoCreateDTO;
import com.ufcg.psoft.commerce.dto.ServicoResponseDTO;
import com.ufcg.psoft.commerce.dto.ServicoUpdateDTO;
import com.ufcg.psoft.commerce.service.servico.ServicoService;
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
        name = "Catálogo de Serviços",
        description = "Operações de cadastro, consulta, atualização e remoção de serviços oferecidos"
)
@RestController
@RequestMapping(
        value = "/servicos",
        produces = MediaType.APPLICATION_JSON_VALUE
)
public class ServicoController {

    @Autowired
    ServicoService servicoService;

    @Operation(
            summary = "Consultar serviço por ID",
            description = "Retorna os dados de um serviço cadastrado pelo seu identificador"
    )
    @GetMapping("/{id}")
    public ResponseEntity<ServicoResponseDTO> recuperarServico(
            @PathVariable Long id) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(servicoService.recuperar(id));
    }

    @Operation(
            summary = "Listar serviços",
            description = "Retorna todos os serviços cadastrados na plataforma"
    )
    @GetMapping("")
    public ResponseEntity<List<ServicoResponseDTO>> listarServicos() {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(servicoService.listar());
    }

    @Operation(
            summary = "Cadastrar serviço",
            description = "Cadastra um novo serviço no catálogo da empresa"
    )
    @PostMapping()
    public ResponseEntity<ServicoResponseDTO> criarServico(
            @RequestBody @Valid ServicoCreateDTO servicoCreateDTO) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(servicoService.criar(servicoCreateDTO));
    }

    @Operation(
            summary = "Atualizar serviço",
            description = "Atualiza os dados de um serviço existente"
    )
    @PutMapping("/{id}")
    public ResponseEntity<ServicoResponseDTO> atualizarServico(
            @PathVariable Long id,
            @RequestBody @Valid ServicoUpdateDTO servicoUpdateDTO) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(servicoService.alterar(id, servicoUpdateDTO));
    }

    @Operation(
            summary = "Alterar disponibilidade do serviço",
            description = "Permite à empresa marcar um serviço como disponível ou indisponível"
    )
    @PatchMapping(value = "/{id}/disponibilidade", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ServicoResponseDTO> alterarDisponibilidade(
            @PathVariable Long id,
            @RequestBody @Valid AlterarDisponibilidadeDTO alterarDisponibilidadeDTO) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(servicoService.alterarDisponibilidade(id, alterarDisponibilidadeDTO));
    }

    @Operation(
            summary = "Registrar interesse em serviço indisponível",
            description = "Permite ao cliente registrar interesse para ser notificado quando o serviço voltar a ficar disponível"
    )
    @PostMapping(value = "/{id}/interesse", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> registrarInteresse(
            @PathVariable Long id,
            @RequestBody @Valid RegistrarInteresseDTO registrarInteresseDTO) {
        servicoService.registrarInteresse(id, registrarInteresseDTO);
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .build();
    }

    @Operation(
            summary = "Remover serviço",
            description = "Remove um serviço do catálogo"
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<String> excluirServico(
            @PathVariable Long id) {
        servicoService.remover(id);
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body("");
    }
}
