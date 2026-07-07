package com.ufcg.psoft.commerce.controller;

import com.ufcg.psoft.commerce.dto.*;
import com.ufcg.psoft.commerce.exception.*;
import com.ufcg.psoft.commerce.service.chamado.ChamadoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "Chamados", description = "Abrir, consultar, editar, remover e gerenciar status dos chamados")
@RestController
@RequestMapping(value = "/chamados", produces = MediaType.APPLICATION_JSON_VALUE)
public class ChamadoController {

    @Autowired
    private ChamadoService chamadoService;

    @Operation(summary = "Criar chamado")
    @PostMapping
    public ResponseEntity<ChamadoResponseDTO> criarChamado(
            @RequestBody @Valid ChamadoCreateDTO novoChamado) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(chamadoService.criar(novoChamado));
    }

    @Operation(summary = "Listar chamados")
    @GetMapping
    public ResponseEntity<List<ChamadoResponseDTO>> listarChamados() {
        return ResponseEntity.ok(chamadoService.listar());
    }

    @Operation(summary = "Buscar chamado por cliente")
    @GetMapping("/{chamadoId}/cliente/{clienteId}")
    public ResponseEntity<ChamadoResponseDTO> buscarChamadoPorCliente(
            @PathVariable Long chamadoId,
            @PathVariable Long clienteId,
            @RequestParam String codigo) {

        return ResponseEntity.ok(
                chamadoService.recuperarComoCliente(chamadoId, clienteId, codigo)
        );
    }

    @Operation(summary = "Buscar chamado por empresa")
    @GetMapping("/{chamadoId}/empresa/{empresaId}")
    public ResponseEntity<ChamadoResponseDTO> buscarChamadoPorEmpresa(
            @PathVariable Long chamadoId,
            @PathVariable Long empresaId,
            @RequestParam String codigo) {

        return ResponseEntity.ok(
                chamadoService.recuperarComoEmpresa(chamadoId, empresaId, codigo)
        );
    }

    @Operation(summary = "Excluir chamado por cliente")
    @DeleteMapping("/{chamadoId}/cliente/{clienteId}")
    public ResponseEntity<Void> excluirChamadoPorCliente(
            @PathVariable Long chamadoId,
            @PathVariable Long clienteId,
            @RequestParam String codigo) {

        chamadoService.removerComoCliente(chamadoId, clienteId, codigo);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Excluir chamado por empresa")
    @DeleteMapping("/{chamadoId}/empresa/{empresaId}")
    public ResponseEntity<Void> excluirChamadoPorEmpresa(
            @PathVariable Long chamadoId,
            @PathVariable Long empresaId,
            @RequestParam String codigo) {

        chamadoService.removerComoEmpresa(chamadoId, empresaId, codigo);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Confirmar pagamento")
    @PostMapping("/{chamadoId}/pagamento")
    public ResponseEntity<ChamadoResponseDTO> confirmarPagamento(
            @PathVariable Long chamadoId,
            @RequestBody @Valid ConfirmarPagamentoDTO pagamento) {

        return ResponseEntity.ok(
                chamadoService.confirmarPagamento(chamadoId, pagamento)
        );
    }


    @Operation(summary = "Iniciar análise do chamado")
    @PostMapping("/{chamadoId}/iniciar-analise/empresa/{empresaId}")
    public ResponseEntity<ChamadoResponseDTO> iniciarAnalise(
            @PathVariable Long chamadoId,
            @PathVariable Long empresaId,
            @RequestParam String codigo) {

        return ResponseEntity.ok(
                chamadoService.iniciarAnalise(chamadoId, empresaId, codigo)
        );
    }

    @Operation(summary = "Mover chamado para aguardando técnico")
    @PostMapping("/{chamadoId}/aguardar-tecnico/empresa/{empresaId}")
    public ResponseEntity<ChamadoResponseDTO> aguardarTecnico(
            @PathVariable Long chamadoId,
            @PathVariable Long empresaId,
            @RequestParam String codigo) {

        return ResponseEntity.ok(
                chamadoService.aguardarTecnico(chamadoId, empresaId, codigo)
        );
    }

    @Operation(summary = "Iniciar atendimento")
    @PostMapping("/{chamadoId}/iniciar-atendimento/tecnico/{tecnicoId}")
    public ResponseEntity<ChamadoResponseDTO> iniciarAtendimento(
            @PathVariable Long chamadoId,
            @PathVariable Long tecnicoId,
            @RequestParam String codigo) {

        return ResponseEntity.ok(
                chamadoService.iniciarAtendimento(chamadoId, tecnicoId, codigo)
        );
    }

    @Operation(summary = "Concluir chamado")
    @PostMapping("/{chamadoId}/concluir/tecnico/{tecnicoId}")
    public ResponseEntity<ChamadoResponseDTO> concluirChamado(
            @PathVariable Long chamadoId,
            @PathVariable Long tecnicoId,
            @RequestParam String codigo) {

        return ResponseEntity.ok(
                chamadoService.concluir(chamadoId, tecnicoId, codigo)
        );
    }

    @Operation(summary = "Cancelar chamado (cliente)")
    @PostMapping("/{chamadoId}/cancelar/cliente/{clienteId}")
    public ResponseEntity<ChamadoResponseDTO> cancelarComoCliente(
            @PathVariable Long chamadoId,
            @PathVariable Long clienteId,
            @RequestParam String codigo) {

        return ResponseEntity.ok(
                chamadoService.cancelarComoCliente(chamadoId, clienteId, codigo)
        );
    }

    @Operation(summary = "Cancelar chamado (empresa)")
    @PostMapping("/{chamadoId}/cancelar/empresa/{empresaId}")
    public ResponseEntity<ChamadoResponseDTO> cancelarComoEmpresa(
            @PathVariable Long chamadoId,
            @PathVariable Long empresaId,
            @RequestParam String codigo) {

        return ResponseEntity.ok(
                chamadoService.cancelarComoEmpresa(chamadoId, empresaId, codigo)
        );
    }
}