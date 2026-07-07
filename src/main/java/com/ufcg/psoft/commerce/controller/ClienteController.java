package com.ufcg.psoft.commerce.controller;

import com.ufcg.psoft.commerce.dto.AlterarPlanoRequestDTO;
import com.ufcg.psoft.commerce.dto.ClientePostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.HistoricoAlteracaoPlanoResponseDTO;
import com.ufcg.psoft.commerce.service.cliente.ClienteService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(
    name = "Clientes",
    description = "Operações de cadastro, consulta, atualização e remoção de clientes"
)
@RestController
@RequestMapping(
        value = "/clientes",
        produces = MediaType.APPLICATION_JSON_VALUE
)
public class ClienteController {

    @Autowired
    ClienteService clienteService;

    @Operation(summary = "Recuperar cliente por ID",
    description = "Busca e retorna os dados de um cliente pelo ID, sem retornar o código"

    )
    @GetMapping("/{id}")
    public ResponseEntity<?> recuperarCliente(
            @PathVariable Long id) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(clienteService.recuperar(id));
    }

    @Operation(summary = "Listar clientes",
    description = "Lista todos os clientes ou filtra e lista por nome"
    )
    @GetMapping("")
    public ResponseEntity<?> listarClientes(
            @RequestParam(required = false, defaultValue = "") String nome) {

        if (nome != null && !nome.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(clienteService.listarPorNome(nome));
        }
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(clienteService.listar());
    }

    @Operation(summary = "Cadastra cliente",
    description = "Cria um novo cliente"
    )
    @PostMapping()
    public ResponseEntity<?> criarCliente(
            @RequestBody @Valid ClientePostPutRequestDTO clientePostPutRequestDto) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(clienteService.criar(clientePostPutRequestDto));
    }

    @Operation(summary = "Atualiza cliente",
    description = "Atualiza os dados de um cliente, incluindo nome, endereço e plano. É exigido o código de acesso para autenticação."
    )
    @PutMapping("/{id}")
    public ResponseEntity<?> atualizarCliente(
            @PathVariable Long id,
            @RequestParam String codigo,
            @RequestBody @Valid ClientePostPutRequestDTO clientePostPutRequestDto) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(clienteService.alterar(id, codigo, clientePostPutRequestDto));
    }

    @Operation(summary = "Alterar plano do cliente",
    description = "Altera o plano de um cliente (BASICO para PREMIUM ou vice-versa). É exigido o código de acesso para autenticação."
    )
    @PutMapping("/{id}/plano")
    public ResponseEntity<?> alterarPlano(
            @PathVariable Long id,
            @RequestParam String codigo,
            @RequestBody @Valid AlterarPlanoRequestDTO alterarPlanoRequestDTO) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(clienteService.alterarPlano(id, codigo, alterarPlanoRequestDTO));
    }

    @Operation(summary = "Deletar cliente",
    description = "Remove um cliente do sistema, é exigido o código"
    )
    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluirCliente(
            @PathVariable Long id,
            @RequestParam String codigo) {
        clienteService.remover(id, codigo);
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body("");
    }

    @Operation(summary = "Listar histórico de alterações de plano",
    description = "Lista todas as alterações de plano de um cliente, ordenadas pela data mais recente. É exigido o código de acesso para autenticação."
    )
    @GetMapping("/{id}/historico-alteracoes")
    public ResponseEntity<?> listarHistoricoAlteracoes(
            @PathVariable Long id,
            @RequestParam String codigo) {
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(clienteService.listarHistoricoAlteracoes(id, codigo));
    }
}