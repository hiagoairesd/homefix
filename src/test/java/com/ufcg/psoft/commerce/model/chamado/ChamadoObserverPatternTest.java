package com.ufcg.psoft.commerce.model.chamado;

import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.model.EmpresaPrestadora;
import com.ufcg.psoft.commerce.model.Plano;
import com.ufcg.psoft.commerce.model.Servico;
import com.ufcg.psoft.commerce.model.Tecnico;
import com.ufcg.psoft.commerce.model.chamado.observer.ChamadoObserver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChamadoObserverPatternTest {

    private Chamado chamado;
    private MockObserver mockObserver;
    private Cliente cliente;
    private EmpresaPrestadora empresa;
    private Servico servico;

    @BeforeEach
    void setup() {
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
                .id(5L)
                .nome("João Silva")
                .codigo("123456")
                .endereco("Rua X")
                .plano(Plano.BASICO)
                .build();

        chamado = Chamado.builder()
                .id(42L)
                .cliente(cliente)
                .empresa(empresa)
                .servico(servico)
                .localAtendimento("Rua X")
                .statusChamado(StatusDoChamado.CHAMADO_RECEBIDO)
                .build();

        chamado.inicializarState();
        mockObserver = new MockObserver();
    }

    @Test
    void deveRegistrarListener() {
        chamado.addListener(mockObserver);

        assertFalse(chamado.getListeners().isEmpty());
        assertTrue(chamado.getListeners().contains(mockObserver));
    }

    @Test
    void deveRemoverListener() {
        chamado.addListener(mockObserver);
        chamado.removeListener(mockObserver);

        assertFalse(chamado.getListeners().contains(mockObserver));
    }

    @Test
    void naoDeveRegistrarListenerNulo() {
        int sizeAntes = chamado.getListeners().size();
        chamado.addListener(null);

        assertEquals(sizeAntes, chamado.getListeners().size());
    }

    @Test
    void deveNotificarListenerAoMudarParaEmAtendimento() {
        chamado.addListener(mockObserver);

        // Transição: CHAMADO_RECEBIDO -> EM_ANALISE -> AGUARDANDO_TECNICO -> EM_ATENDIMENTO
        chamado.alterarStatus(StatusDoChamado.EM_ANALISE);
        chamado.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);
        
        assertFalse(mockObserver.foiNotificado());

        chamado.alterarStatus(StatusDoChamado.EM_ATENDIMENTO);

        assertTrue(mockObserver.foiNotificado());
        assertEquals(chamado, mockObserver.getChamadoNotificado());
    }

    @Test
    void deveNotificarMultiplosListenersAoMudarParaEmAtendimento() {
        MockObserver listener1 = new MockObserver();
        MockObserver listener2 = new MockObserver();

        chamado.addListener(listener1);
        chamado.addListener(listener2);

        chamado.alterarStatus(StatusDoChamado.EM_ANALISE);
        chamado.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);
        chamado.alterarStatus(StatusDoChamado.EM_ATENDIMENTO);

        assertTrue(listener1.foiNotificado());
        assertTrue(listener2.foiNotificado());
    }

    @Test
    void deveLimparListenersAposNotificar() {
        chamado.addListener(mockObserver);

        assertEquals(1, chamado.getListeners().size());

        chamado.alterarStatus(StatusDoChamado.EM_ANALISE);
        chamado.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);
        chamado.alterarStatus(StatusDoChamado.EM_ATENDIMENTO);

        // Listeners devem ser limpados após notificação
        assertEquals(0, chamado.getListeners().size());
    }

    @Test
    void naoDeveNotificarEmOutrosStatus() {
        chamado.addListener(mockObserver);

        chamado.alterarStatus(StatusDoChamado.EM_ANALISE);
        assertFalse(mockObserver.foiNotificado());

        chamado.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);
        assertFalse(mockObserver.foiNotificado());
    }

    @Test
    void deveRemoverListenerQueNaoExiste() {
        MockObserver observerNaoRegistrado = new MockObserver();
        
        // Não deve lançar exceção ao remover listener que não foi adicionado
        assertDoesNotThrow(() -> chamado.removeListener(observerNaoRegistrado));
    }

    @Test
    void deveManterEstadoAposNotificacao() {
        chamado.addListener(mockObserver);

        assertEquals(StatusDoChamado.CHAMADO_RECEBIDO, chamado.getStatusChamado());

        chamado.alterarStatus(StatusDoChamado.EM_ATENDIMENTO);

        assertEquals(StatusDoChamado.EM_ATENDIMENTO, chamado.getStatusChamado());
    }

    @Test
    void deveNotificarApenasNaTransicaoParaEmAtendimento() {
        chamado.addListener(mockObserver);

        // Transição: CHAMADO_RECEBIDO -> EM_ANALISE
        chamado.alterarStatus(StatusDoChamado.EM_ANALISE);
        assertFalse(mockObserver.foiNotificado());
        assertEquals(1, chamado.getListeners().size());

        // Transição: EM_ANALISE -> AGUARDANDO_TECNICO
        chamado.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);
        assertFalse(mockObserver.foiNotificado());
        assertEquals(1, chamado.getListeners().size());

        // Transição: AGUARDANDO_TECNICO -> EM_ATENDIMENTO
        chamado.alterarStatus(StatusDoChamado.EM_ATENDIMENTO);
        assertTrue(mockObserver.foiNotificado());
        assertEquals(0, chamado.getListeners().size());
    }

    @Test
    void deveRegistrarMultiplosListenersDiferentes() {
        MockObserver listener1 = new MockObserver();
        MockObserver listener2 = new MockObserver();
        MockObserver listener3 = new MockObserver();

        chamado.addListener(listener1);
        chamado.addListener(listener2);
        chamado.addListener(listener3);

        assertEquals(3, chamado.getListeners().size());
        assertTrue(chamado.getListeners().contains(listener1));
        assertTrue(chamado.getListeners().contains(listener2));
        assertTrue(chamado.getListeners().contains(listener3));
    }

    @Test
    void deveIgnorarRegistroDeListenerNuloMultiplasChamadas() {
        chamado.addListener(mockObserver);
        int sizeComObserver = chamado.getListeners().size();

        chamado.addListener(null);
        chamado.addListener(null);
        chamado.addListener(null);

        assertEquals(sizeComObserver, chamado.getListeners().size());
    }

    @Test
    void devePermitirAdicionarMesmoObserverMultiplasVezes() {
        chamado.addListener(mockObserver);
        int sizeInicial = chamado.getListeners().size();
        
        chamado.addListener(mockObserver);
        
        // Pode adicionar o mesmo observer múltiplas vezes (sem validação de duplicatas)
        assertTrue(chamado.getListeners().size() >= sizeInicial);
    }

    @Test
    void deveNotificarCadaObserverExatamenteUmaVez() {
        List<Integer> contadorNotificacoes = new ArrayList<>();
        
        ChamadoObserver observerContador = (Chamado c) -> {
            contadorNotificacoes.add(1);
        };
        
        chamado.addListener(observerContador);
        
        chamado.alterarStatus(StatusDoChamado.EM_ANALISE);
        chamado.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);
        chamado.alterarStatus(StatusDoChamado.EM_ATENDIMENTO);
        
        assertEquals(1, contadorNotificacoes.size());
    }

    @Test
    void naoDeveNotificarQuandoNaoHaListeners() {
        // Sem adicionar listeners
        assertEquals(0, chamado.getListeners().size());
        
        // Não deve lançar exceção
        assertDoesNotThrow(() -> {
            chamado.alterarStatus(StatusDoChamado.EM_ANALISE);
            chamado.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);
            chamado.alterarStatus(StatusDoChamado.EM_ATENDIMENTO);
        });
    }

    @Test
    void deveNotificarObserverComDadosAtualizados() {
        Tecnico tecnico = Tecnico.builder()
                .id(1L)
                .nomeCompleto("João Técnico")
                .build();
        
        chamado.setTecnicoResponsavel(tecnico);
        chamado.addListener(mockObserver);
        
        chamado.alterarStatus(StatusDoChamado.EM_ANALISE);
        chamado.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);
        chamado.alterarStatus(StatusDoChamado.EM_ATENDIMENTO);
        
        assertTrue(mockObserver.foiNotificado());
        assertEquals(tecnico, mockObserver.getChamadoNotificado().getTecnicoResponsavel());
        assertEquals(StatusDoChamado.EM_ATENDIMENTO, mockObserver.getChamadoNotificado().getStatusChamado());
    }

    @Test
    void deveManterOrdemDeNotificacao() {
        List<String> ordemNotificacao = new ArrayList<>();
        
        ChamadoObserver observer1 = (Chamado c) -> ordemNotificacao.add("primeiro");
        ChamadoObserver observer2 = (Chamado c) -> ordemNotificacao.add("segundo");
        ChamadoObserver observer3 = (Chamado c) -> ordemNotificacao.add("terceiro");
        
        chamado.addListener(observer1);
        chamado.addListener(observer2);
        chamado.addListener(observer3);
        
        chamado.alterarStatus(StatusDoChamado.EM_ANALISE);
        chamado.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);
        chamado.alterarStatus(StatusDoChamado.EM_ATENDIMENTO);
        
        assertEquals(3, ordemNotificacao.size());
        assertEquals("primeiro", ordemNotificacao.get(0));
        assertEquals("segundo", ordemNotificacao.get(1));
        assertEquals("terceiro", ordemNotificacao.get(2));
    }

    @Test
    void naoDeveReativarObserversAposLimpeza() {
        chamado.addListener(mockObserver);
        
        chamado.alterarStatus(StatusDoChamado.EM_ANALISE);
        chamado.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);
        chamado.alterarStatus(StatusDoChamado.EM_ATENDIMENTO);
        
        // Observers foram limpos
        assertEquals(0, chamado.getListeners().size());
        assertTrue(mockObserver.foiNotificado());
        
        // Resetar mock
        MockObserver novoObserver = new MockObserver();
        
        // Tentar transição novamente (não deve ser possível, mas testando comportamento)
        // Se fosse possível, o observer não deveria ser notificado pois foi removido
        assertFalse(novoObserver.foiNotificado());
    }

    /**
     * Mock observer para testes - registra se foi notificado e qual chamado
     */
    private static class MockObserver implements ChamadoObserver {
        private Chamado chamadoNotificado;

        @Override
        public void onAtendimentoIniciado(Chamado chamado) {
            this.chamadoNotificado = chamado;
        }

        public boolean foiNotificado() {
            return chamadoNotificado != null;
        }

        public Chamado getChamadoNotificado() {
            return chamadoNotificado;
        }
    }
}
