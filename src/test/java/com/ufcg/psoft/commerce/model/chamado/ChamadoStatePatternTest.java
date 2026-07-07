package com.ufcg.psoft.commerce.model.chamado;

import com.ufcg.psoft.commerce.exception.OperacaoInvalidaException;
import com.ufcg.psoft.commerce.exception.PagamentoNaoConfirmadoException;
import com.ufcg.psoft.commerce.model.*;
import com.ufcg.psoft.commerce.model.chamado.state.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ChamadoStatePatternTest {

    private Chamado chamado;
    private Cliente cliente;
    private Servico servico;
    private EmpresaPrestadora empresa;

    @BeforeEach
    void setUp() {
        empresa = EmpresaPrestadora.builder()
                .id(1L)
                .codigoAcesso("654321")
                .build();

        servico = Servico.builder()
                .id(1L)
                .ativo(true)
                .planoDisponivel(Plano.BASICO)
                .empresa(empresa)
                .build();

        cliente = Cliente.builder()
                .id(1L)
                .nome("Cliente Teste")
                .codigo("123456")
                .endereco("Rua X")
                .plano(Plano.BASICO)
                .build();

        chamado = Chamado.builder()
                .id(1L)
                .cliente(cliente)
                .empresa(empresa)
                .servico(servico)
                .statusChamado(StatusDoChamado.CHAMADO_RECEBIDO)
                .localAtendimento("Rua X")
                .statusPagamento(StatusPagamento.CONFIRMADO)
                .build();
        
        chamado.inicializarState();
    }

    // ChamadoRecebidoState tests
    @Test
    void deveTransicionarDeChamadoRecebidoParaEmAnaliseQuandoPagamentoConfirmado() {
        // Simula o estado inicial
        chamado.alterarStatus(StatusDoChamado.CHAMADO_RECEBIDO);
        ChamadoState state = chamado.getState();

        // Testa transição
        state.iniciarAnalise(chamado);

        assertEquals(StatusDoChamado.EM_ANALISE, chamado.getStatusChamado());
    }

    @Test
    void deveLancarExcecaoQuandoIniciarAnaliseComPagamentoNaoConfirmado() {
        Chamado chamadoSemPagamento = Chamado.builder()
                .id(1L)
                .cliente(cliente)
                .empresa(empresa)
                .servico(servico)
                .statusChamado(StatusDoChamado.CHAMADO_RECEBIDO)
                .localAtendimento("Rua X")
                .statusPagamento(StatusPagamento.PENDENTE)
                .build();
        
        chamadoSemPagamento.inicializarState();
        ChamadoState state = chamadoSemPagamento.getState();

        assertThrows(PagamentoNaoConfirmadoException.class, () -> state.iniciarAnalise(chamadoSemPagamento));
    }

    @Test
    void deveTransicionarDeChamadoRecebidoParaCanceladoQuandoCancelarSolicitado() {
        chamado.alterarStatus(StatusDoChamado.CHAMADO_RECEBIDO);
        ChamadoState state = chamado.getState();

        state.cancelar(chamado);

        assertEquals(StatusDoChamado.CANCELADO, chamado.getStatusChamado());
    }

    @Test
    void deveLancarExcecaoQuandoIniciarAnaliseNaoDisponivel() {
        chamado.alterarStatus(StatusDoChamado.CHAMADO_RECEBIDO);
        ChamadoState state = chamado.getState();

        // Operação não disponível para este estado
        assertThrows(OperacaoInvalidaException.class, () -> state.aguardarTecnico(chamado));
        assertThrows(OperacaoInvalidaException.class, () -> state.iniciarAtendimento(chamado));
        assertThrows(OperacaoInvalidaException.class, () -> state.concluir(chamado));
    }

    @Test
    void deveUsarStateFactoryParaChamadoRecebido() {
        ChamadoState state = StateFactory.fromStatus(StatusDoChamado.CHAMADO_RECEBIDO);
        assertInstanceOf(ChamadoRecebidoState.class, state);
        
        // Valida comportamento
        state.cancelar(chamado);
        assertEquals(StatusDoChamado.CANCELADO, chamado.getStatusChamado());
    }

    @Test
    void deveValidarPagamentoPendenteTornaIniciarAnaliseInvalido() {
        Chamado chamadoPendente = Chamado.builder()
                .id(1L)
                .cliente(cliente)
                .empresa(empresa)
                .servico(servico)
                .statusChamado(StatusDoChamado.CHAMADO_RECEBIDO)
                .localAtendimento("Rua X")
                .statusPagamento(StatusPagamento.PENDENTE)
                .build();
        
        chamadoPendente.inicializarState();
        
        // Valida que a exceção é lançada
        PagamentoNaoConfirmadoException exception = assertThrows(
            PagamentoNaoConfirmadoException.class,
            () -> chamadoPendente.getState().iniciarAnalise(chamadoPendente)
        );
        
        // Status não deve mudar
        assertEquals(StatusDoChamado.CHAMADO_RECEBIDO, chamadoPendente.getStatusChamado());
    }

    @Test
    void deveValidarPagamentoConfirmadoPermiteIniciarAnalise() {
        // Cria chamado com pagamento confirmado
        Chamado chamadoConfirmado = Chamado.builder()
                .id(2L)
                .cliente(cliente)
                .empresa(empresa)
                .servico(servico)
                .statusChamado(StatusDoChamado.CHAMADO_RECEBIDO)
                .localAtendimento("Rua Y")
                .statusPagamento(StatusPagamento.CONFIRMADO)
                .build();
        
        chamadoConfirmado.inicializarState();
        ChamadoState state = chamadoConfirmado.getState();
        
        // Não deve lançar exceção
        assertDoesNotThrow(() -> state.iniciarAnalise(chamadoConfirmado));
        
        // Status deve mudar
        assertEquals(StatusDoChamado.EM_ANALISE, chamadoConfirmado.getStatusChamado());
    }

    @Test
    void devePodeCancelarEmQualquerMomentoNoEstadoRecebido() {
        Chamado chamadoRecebido = Chamado.builder()
                .id(3L)
                .cliente(cliente)
                .empresa(empresa)
                .servico(servico)
                .statusChamado(StatusDoChamado.CHAMADO_RECEBIDO)
                .localAtendimento("Rua Z")
                .statusPagamento(StatusPagamento.PENDENTE)
                .build();
        
        chamadoRecebido.inicializarState();
        
        // Cancelamento deve funcionar mesmo com pagamento pendente
        assertDoesNotThrow(() -> chamadoRecebido.getState().cancelar(chamadoRecebido));
        assertEquals(StatusDoChamado.CANCELADO, chamadoRecebido.getStatusChamado());
    }

    // EmAnaliseState tests
    @Test
    void deveTransicionarDeEmAnaliseParaAguardandoTecnicoQuandoAguardarTecnico() {
        chamado.alterarStatus(StatusDoChamado.EM_ANALISE);
        ChamadoState state = chamado.getState();

        state.aguardarTecnico(chamado);

        assertEquals(StatusDoChamado.AGUARDANDO_TECNICO, chamado.getStatusChamado());
    }

    @Test
    void deveTransicionarDeEmAnaliseParaCanceladoQuandoCancelarSolicitado() {
        chamado.alterarStatus(StatusDoChamado.EM_ANALISE);
        ChamadoState state = chamado.getState();

        state.cancelar(chamado);

        assertEquals(StatusDoChamado.CANCELADO, chamado.getStatusChamado());
    }

    @Test
    void deveLancarExcecaoQuandoOperacoesNaoDisponiveisEmAnalise() {
        chamado.alterarStatus(StatusDoChamado.EM_ANALISE);
        ChamadoState state = chamado.getState();

        // Operações não disponíveis para este estado
        assertThrows(OperacaoInvalidaException.class, () -> state.iniciarAnalise(chamado));
        assertThrows(OperacaoInvalidaException.class, () -> state.iniciarAtendimento(chamado));
        assertThrows(OperacaoInvalidaException.class, () -> state.concluir(chamado));
    }

    // AguardandoTecnicoState tests
    @Test
    void deveTransicionarDeAguardandoTecnicoParaEmAtendimentoQuandoIniciarAtendimento() {
        chamado.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);
        ChamadoState state = chamado.getState();

        state.iniciarAtendimento(chamado);

        assertEquals(StatusDoChamado.EM_ATENDIMENTO, chamado.getStatusChamado());
    }

    @Test
    void deveTransicionarDeAguardandoTecnicoParaCanceladoQuandoCancelarSolicitado() {
        chamado.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);
        ChamadoState state = chamado.getState();

        state.cancelar(chamado);

        assertEquals(StatusDoChamado.CANCELADO, chamado.getStatusChamado());
    }

    @Test
    void deveLancarExcecaoQuandoOperacoesNaoDisponiveisAguardandoTecnico() {
        chamado.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);
        ChamadoState state = chamado.getState();

        // Operações não disponíveis para este estado
        assertThrows(OperacaoInvalidaException.class, () -> state.iniciarAnalise(chamado));
        assertThrows(OperacaoInvalidaException.class, () -> state.aguardarTecnico(chamado));
        assertThrows(OperacaoInvalidaException.class, () -> state.concluir(chamado));
    }

    // EmAtendimentoState tests
    @Test
    void deveTransicionarDeEmAtendimentoParaConcluidoQuandoConcluir() {
        chamado.alterarStatus(StatusDoChamado.EM_ATENDIMENTO);
        ChamadoState state = chamado.getState();

        state.concluir(chamado);

        assertEquals(StatusDoChamado.CONCLUIDO, chamado.getStatusChamado());
    }

    @Test
    void deveLancarExcecaoQuandoOperacoesNaoDisponiveisEmAtendimento() {
        chamado.alterarStatus(StatusDoChamado.EM_ATENDIMENTO);
        ChamadoState state = chamado.getState();

        // Operações não disponíveis para este estado
        assertThrows(OperacaoInvalidaException.class, () -> state.iniciarAnalise(chamado));
        assertThrows(OperacaoInvalidaException.class, () -> state.aguardarTecnico(chamado));
        assertThrows(OperacaoInvalidaException.class, () -> state.iniciarAtendimento(chamado));
        assertThrows(OperacaoInvalidaException.class, () -> state.cancelar(chamado));
    }

    // ConcluidoState tests
    @Test
    void deveLancarExcecaoQuandoQualquerOperacaoNoEstadoConcluido() {
        chamado.alterarStatus(StatusDoChamado.CONCLUIDO);
        ChamadoState state = chamado.getState();

        assertThrows(OperacaoInvalidaException.class, () -> state.iniciarAnalise(chamado));
        assertThrows(OperacaoInvalidaException.class, () -> state.aguardarTecnico(chamado));
        assertThrows(OperacaoInvalidaException.class, () -> state.iniciarAtendimento(chamado));
        assertThrows(OperacaoInvalidaException.class, () -> state.concluir(chamado));
        assertThrows(OperacaoInvalidaException.class, () -> state.cancelar(chamado));
    }

    // CanceladoState tests
    @Test
    void deveLancarExcecaoQuandoQualquerOperacaoNoEstadoCancelado() {
        chamado.alterarStatus(StatusDoChamado.CANCELADO);
        ChamadoState state = chamado.getState();

        assertThrows(OperacaoInvalidaException.class, () -> state.iniciarAnalise(chamado));
        assertThrows(OperacaoInvalidaException.class, () -> state.aguardarTecnico(chamado));
        assertThrows(OperacaoInvalidaException.class, () -> state.iniciarAtendimento(chamado));
        assertThrows(OperacaoInvalidaException.class, () -> state.concluir(chamado));
        assertThrows(OperacaoInvalidaException.class, () -> state.cancelar(chamado));
    }

    // StateFactory tests
    @Test
    void deveRetornarChamadoRecebidoStateParaStatusChamadoRecebido() {
        ChamadoState state = StateFactory.fromStatus(StatusDoChamado.CHAMADO_RECEBIDO);
        assertInstanceOf(ChamadoRecebidoState.class, state);
    }

    @Test
    void deveRetornarEmAnaliseStateParaStatusEmAnalise() {
        ChamadoState state = StateFactory.fromStatus(StatusDoChamado.EM_ANALISE);
        assertInstanceOf(EmAnaliseState.class, state);
    }

    @Test
    void deveRetornarAguardandoTecnicoStateParaStatusAguardandoTecnico() {
        ChamadoState state = StateFactory.fromStatus(StatusDoChamado.AGUARDANDO_TECNICO);
        assertInstanceOf(AguardandoTecnicoState.class, state);
    }

    @Test
    void deveRetornarEmAtendimentoStateParaStatusEmAtendimento() {
        ChamadoState state = StateFactory.fromStatus(StatusDoChamado.EM_ATENDIMENTO);
        assertInstanceOf(EmAtendimentoState.class, state);
    }

    @Test
    void deveRetornarConcluidoStateParaStatusConcluido() {
        ChamadoState state = StateFactory.fromStatus(StatusDoChamado.CONCLUIDO);
        assertInstanceOf(ConcluidoState.class, state);
    }

    @Test
    void deveRetornarCanceladoStateParaStatusCancelado() {
        ChamadoState state = StateFactory.fromStatus(StatusDoChamado.CANCELADO);
        assertInstanceOf(CanceladoState.class, state);
    }

    // Complete state machine flow tests
    @Test
    void deveCompletarFluxoCompletoDoEstado() {
        // CHAMADO_RECEBIDO -> EM_ANALISE -> AGUARDANDO_TECNICO -> EM_ATENDIMENTO -> CONCLUIDO
        
        // Passo 1: De CHAMADO_RECEBIDO para EM_ANALISE
        chamado.alterarStatus(StatusDoChamado.CHAMADO_RECEBIDO);
        assertEquals(StatusDoChamado.CHAMADO_RECEBIDO, chamado.getStatusChamado());
        chamado.getState().iniciarAnalise(chamado);
        assertEquals(StatusDoChamado.EM_ANALISE, chamado.getStatusChamado());
        
        // Passo 2: De EM_ANALISE para AGUARDANDO_TECNICO
        chamado.getState().aguardarTecnico(chamado);
        assertEquals(StatusDoChamado.AGUARDANDO_TECNICO, chamado.getStatusChamado());
        
        // Passo 3: De AGUARDANDO_TECNICO para EM_ATENDIMENTO
        chamado.getState().iniciarAtendimento(chamado);
        assertEquals(StatusDoChamado.EM_ATENDIMENTO, chamado.getStatusChamado());
        
        // Passo 4: De EM_ATENDIMENTO para CONCLUIDO
        chamado.getState().concluir(chamado);
        assertEquals(StatusDoChamado.CONCLUIDO, chamado.getStatusChamado());
    }

    @Test
    void deveCancelarDeQualquerEstadoIntermediario() {
        // Teste cancelamento de cada estado intermediário
        
        // De CHAMADO_RECEBIDO
        chamado.alterarStatus(StatusDoChamado.CHAMADO_RECEBIDO);
        chamado.getState().cancelar(chamado);
        assertEquals(StatusDoChamado.CANCELADO, chamado.getStatusChamado());
        
        // De EM_ANALISE
        chamado.alterarStatus(StatusDoChamado.EM_ANALISE);
        chamado.getState().cancelar(chamado);
        assertEquals(StatusDoChamado.CANCELADO, chamado.getStatusChamado());
        
        // De AGUARDANDO_TECNICO
        chamado.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);
        chamado.getState().cancelar(chamado);
        assertEquals(StatusDoChamado.CANCELADO, chamado.getStatusChamado());
    }

    @Test
    void deveMantenerEstadoQuandoTentarTransicaoInvalida() {
        chamado.alterarStatus(StatusDoChamado.CONCLUIDO);
        StatusDoChamado statusAntes = chamado.getStatusChamado();
        
        try {
            chamado.getState().iniciarAnalise(chamado);
        } catch (OperacaoInvalidaException e) {
            // Esperado
        }
        
        assertEquals(statusAntes, chamado.getStatusChamado());
    }
}
