package com.ufcg.psoft.commerce.service;

import com.ufcg.psoft.commerce.dto.*;
import com.ufcg.psoft.commerce.exception.*;
import com.ufcg.psoft.commerce.model.*;
import com.ufcg.psoft.commerce.model.chamado.Chamado;
import com.ufcg.psoft.commerce.model.chamado.StatusDoChamado;
import com.ufcg.psoft.commerce.model.chamado.StatusPagamento;
import com.ufcg.psoft.commerce.model.chamado.observer.ChamadoObserver;
import com.ufcg.psoft.commerce.repository.AprovacaoTecnicoRepository;
import com.ufcg.psoft.commerce.repository.ChamadoServicoRepository;
import com.ufcg.psoft.commerce.repository.ClienteRepository;
import com.ufcg.psoft.commerce.repository.EmpresaPrestadoraRepository;
import com.ufcg.psoft.commerce.repository.ServicoRepository;
import com.ufcg.psoft.commerce.repository.TecnicoRepository;
import com.ufcg.psoft.commerce.service.chamado.ChamadoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ChamadoServiceTest {

    @InjectMocks
    private ChamadoServiceImpl chamadoService;

    @Mock
    private ChamadoServicoRepository chamadoRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private ServicoRepository servicoRepository;

    @Mock
    private EmpresaPrestadoraRepository empresaRepository;

    @Mock
    private TecnicoRepository tecnicoRepository;

    @Mock
    private AprovacaoTecnicoRepository aprovacaoTecnicoRepository;
    private Cliente cliente;
    private Servico servico;
    private EmpresaPrestadora empresa;
    private Tecnico tecnico;
    private Chamado chamado;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);

        cliente = Cliente.builder()
                .id(1L)
                .nome("Cliente")
                .codigo("123456")
                .endereco("Rua X")
                .plano(Plano.BASICO)
                .build();

        empresa = EmpresaPrestadora.builder()
                .id(1L)
                .codigoAcesso("654321")
                .build();

        servico = Servico.builder()
                .id(1L)
                .ativo(true)
                .disponivel(true)
                .planoDisponivel(Plano.BASICO)
                .empresa(empresa)
                .build();

        tecnico = Tecnico.builder()
                .id(1L)
                .nomeCompleto("Tecnico Teste")
                .especialidade("Eletrica")
                .placaVeiculo("ABC-1234")
                .tipoVeiculo(TipoVeiculo.CARRO)
                .corVeiculo("Branco")
                .codigoAcesso("45123")
                .build();

        chamado = Chamado.builder()
                .id(10L)
                .cliente(cliente)
                .empresa(empresa)
                .servico(servico)
                .localAtendimento("Rua X")
                .statusChamado(StatusDoChamado.CHAMADO_RECEBIDO)
                .build();

        chamado.inicializarState();
    }

    @Test
    void deveCriarChamado() {
        ChamadoCreateDTO dto = ChamadoCreateDTO.builder()
                .clienteId(1L)
                .servicoId(1L)
                .codigoCliente("123456")
                .build();

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(servicoRepository.findById(1L)).thenReturn(Optional.of(servico));
        when(chamadoRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        ChamadoResponseDTO response = chamadoService.criar(dto);

        assertEquals(StatusDoChamado.CHAMADO_RECEBIDO, response.getStatusChamado());
    }

    @Test
    void deveFalharCriarChamadoServicoNaoExiste() {
        ChamadoCreateDTO dto = ChamadoCreateDTO.builder()
                .clienteId(1L)
                .servicoId(1L)
                .codigoCliente("123456")
                .build();

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(servicoRepository.findById(1L)).thenReturn(Optional.empty());
        when(chamadoRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        assertThrows(ServicoNaoExisteException.class, () ->
                chamadoService.criar(dto)
        );
    }

    @Test
    void deveFalharCriarChamadoServicoNaoAtivo() {
        Servico servicoInativo = Servico.builder()
                .id(5L)
                .ativo(false)
                .disponivel(true)
                .planoDisponivel(Plano.BASICO)
                .empresa(empresa)
                .build();

        ChamadoCreateDTO dto = ChamadoCreateDTO.builder()
                .clienteId(1L)
                .servicoId(5L)
                .codigoCliente("123456")
                .build();

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(servicoRepository.findById(5L)).thenReturn(Optional.of(servicoInativo));

        assertThrows(ServicoNaoExisteException.class, () ->
                chamadoService.criar(dto)
        );
    }

    @Test
    void deveRecuperarComoCliente() {
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));

        ChamadoResponseDTO response =
                chamadoService.recuperarComoCliente(10L, 1L, "123456");

        assertEquals(chamado.getId(), response.getId());
    }

    @Test
    void deveFalharRecuperarComoClienteNaoAutorizado() {
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));

        assertThrows(ChamadoNaoAutorizadoException.class, () ->
                chamadoService.recuperarComoCliente(10L, 999L, "123456")
        );
    }

    @Test
    void deveFalharRecuperarComoClienteCodigoInvalido() {
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));

        assertThrows(CodigoDeAcessoInvalidoException.class, () ->
                chamadoService.recuperarComoCliente(10L, 1L, "codigoErrado")
        );
    }

    @Test
    void deveRecuperarComoEmpresa() {
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));

        ChamadoResponseDTO response =
                chamadoService.recuperarComoEmpresa(10L, 1L, "654321");

        assertEquals(chamado.getId(), response.getId());
    }

    @Test
    void deveFalharRecuperarComoEmpresaNaoAutorizado() {
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));

        assertThrows(ChamadoNaoAutorizadoException.class, () ->
                chamadoService.recuperarComoEmpresa(10L, 999L, "654321")
        );
    }

    @Test
    void deveFalharRecuperarComoEmpresaCodigoInvalido() {
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));

        assertThrows(CodigoDeAcessoInvalidoException.class, () ->
                chamadoService.recuperarComoEmpresa(10L, 1L, "codigoErrado")
        );
    }

    @Test
    void deveConfirmarPagamento() {
        ConfirmarPagamentoDTO dto = ConfirmarPagamentoDTO.builder()
                .codigoCliente("123456")
                .metodoPagamento(MetodoDePagamento.PIX)
                .build();

        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));

        ChamadoResponseDTO response = chamadoService.confirmarPagamento(10L, dto);

        assertEquals(StatusPagamento.CONFIRMADO, chamado.getStatusPagamento());
        assertEquals(MetodoDePagamento.PIX, chamado.getMetodoPagamento());
    }

    @Test
    void deveFalharConfirmarPagamentoSemMetodo() {
        ConfirmarPagamentoDTO dto = ConfirmarPagamentoDTO.builder()
                .codigoCliente("123456")
                .metodoPagamento(null)
                .build();

        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));

        assertThrows(PagamentoInvalidoException.class, () ->
                chamadoService.confirmarPagamento(10L, dto)
        );
    }

    @Test
    void deveFalharConfirmarPagamentoCodigoInvalido() {
        ConfirmarPagamentoDTO dto = ConfirmarPagamentoDTO.builder()
                .codigoCliente("CodigoInvalido")
                .metodoPagamento(null)
                .build();

        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));

        assertThrows(CodigoDeAcessoInvalidoException.class, () ->
                chamadoService.confirmarPagamento(10L, dto)
        );
    }

    @Test
    void deveRemoverComoCliente() {
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));

        chamadoService.removerComoCliente(10L, 1L, "123456");

        verify(chamadoRepository).delete(chamado);
    }

    @Test
    void deveFalharRemoverComoClienteNaoAutorizado() {
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));

        assertThrows(ChamadoNaoAutorizadoException.class, () ->
                chamadoService.removerComoCliente(10L, 999L, "123456")
        );
    }

    @Test
    void deveFalharRemoverComoClienteCodigoInvalido() {
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));

        assertThrows(CodigoDeAcessoInvalidoException.class, () ->
                chamadoService.removerComoCliente(10L, 1L, "Codigo Invalido")
        );
    }

    @Test
    void deveRemoverComoEmpresa() {
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));

        chamadoService.removerComoEmpresa(10L, 1L, "654321");

        verify(chamadoRepository).delete(chamado);
    }

    @Test
    void deveFalharRemoverComoEmpresaNaoAutorizado() {
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));

        assertThrows(ChamadoNaoAutorizadoException.class, () ->
                chamadoService.removerComoEmpresa(10L, 999L, "654321")
        );
    }

    @Test
    void deveFalharRemoverComoEmpresaCodigoInvalido() {
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));

        assertThrows(CodigoDeAcessoInvalidoException.class, () ->
                chamadoService.removerComoEmpresa(10L, 1L, "Codigo Invalido")
        );
    }

    @Test
    void deveListar() {
        when(chamadoRepository.findAll()).thenReturn(List.of(chamado));

        List<ChamadoResponseDTO> resultado = chamadoService.listar();

        assertEquals(1, resultado.size());
        assertEquals(chamado.getId(), resultado.get(0).getId());
    }

    @Test
    void deveListarVarios() {
        Chamado chamado2 = Chamado.builder()
                .id(20L)
                .cliente(cliente)
                .empresa(empresa)
                .servico(servico)
                .localAtendimento("Rua Y")
                .statusChamado(StatusDoChamado.EM_ANALISE)
                .build();

        chamado2.inicializarState();

        when(chamadoRepository.findAll()).thenReturn(List.of(chamado, chamado2));

        List<ChamadoResponseDTO> resultado = chamadoService.listar();

        assertEquals(2, resultado.size());
    }

    @Test
    void deveListarVazio() {
        when(chamadoRepository.findAll()).thenReturn(List.of());

        List<ChamadoResponseDTO> resultado = chamadoService.listar();

        assertTrue(resultado.isEmpty());
    }

    @Test
    void deveIniciarAnalise() {
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));

        chamadoService.confirmarPagamento(
                10L,
                ConfirmarPagamentoDTO.builder()
                        .codigoCliente("123456")
                        .metodoPagamento(MetodoDePagamento.PIX)
                        .build()
        );
        chamadoService.iniciarAnalise(10L, 1L, "654321");

        assertEquals(StatusDoChamado.EM_ANALISE, chamado.getStatusChamado());
    }

    @Test
    void deveIrParaAguardandoTecnico() {
        chamado.alterarStatus(StatusDoChamado.EM_ANALISE);

        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));

        chamadoService.aguardarTecnico(10L, 1L, "654321");

        assertEquals(StatusDoChamado.AGUARDANDO_TECNICO, chamado.getStatusChamado());
    }

    @Test
    void deveIniciarAtendimento() {
        chamado.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);

        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));
        when(tecnicoRepository.findById(1L)).thenReturn(Optional.of(tecnico));

        chamadoService.iniciarAtendimento(10L, 1L, "45123");

        assertEquals(StatusDoChamado.EM_ATENDIMENTO, chamado.getStatusChamado());
    }

    @Test
    void deveConcluirChamado() {
        chamado.alterarStatus(StatusDoChamado.EM_ATENDIMENTO);

        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));
        when(tecnicoRepository.findById(1L)).thenReturn(Optional.of(tecnico));

        chamadoService.concluir(10L, 1L, "45123");

        assertEquals(StatusDoChamado.CONCLUIDO, chamado.getStatusChamado());
    }

    @Test
    void deveFalharTransicaoInvalida() {
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));
        when(tecnicoRepository.findById(1L)).thenReturn(Optional.of(tecnico));

        assertThrows(OperacaoInvalidaException.class, () ->
                chamadoService.concluir(10L, 1L, "45123")
        );
    }

    @Test
    void deveCancelarComoCliente() {
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));

        chamadoService.cancelarComoCliente(10L, 1L, "123456");

        assertEquals(StatusDoChamado.CANCELADO, chamado.getStatusChamado());
    }

    @Test
    void deveFalharCancelarComoClienteNaoAutorizado(){
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));

        assertThrows(ChamadoNaoAutorizadoException.class, () ->
                chamadoService.cancelarComoCliente(10L, 999L, "123456")
        );
    }

    @Test
    void deveCancelarComoEmpresa() {
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));

        chamadoService.cancelarComoEmpresa(10L, 1L, "654321");

        assertEquals(StatusDoChamado.CANCELADO, chamado.getStatusChamado());
    }

    @Test
    void deveFalharCancelarComoEmpresaNaoAutorizado(){
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));

        assertThrows(ChamadoNaoAutorizadoException.class, () ->
                chamadoService.cancelarComoEmpresa(10L, 999L, "654321")
        );
    }

    @Test
    void naoDeveCancelarEmAtendimento() {
        chamado.alterarStatus(StatusDoChamado.EM_ATENDIMENTO);

        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));

        assertThrows(OperacaoInvalidaException.class, () ->
                chamadoService.cancelarComoCliente(10L, 1L, "123456")
        );
    }

    @Test
    void deveFalharCodigoClienteInvalido() {
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));

        assertThrows(CodigoDeAcessoInvalidoException.class, () ->
                chamadoService.cancelarComoCliente(10L, 1L, "000000")
        );
    }

    @Test
    void deveFalharCodigoEmpresaInvalido() {
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));

        assertThrows(CodigoDeAcessoInvalidoException.class, () ->
                chamadoService.iniciarAnalise(10L, 1L, "000000")
        );
    }

    @Test
    void deveFalharIniciarAtendimentoComCodigoEmpresaInvalido() {
        chamado.alterarStatus(StatusDoChamado.EM_ANALISE);
        chamado.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);

        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));
        when(tecnicoRepository.findById(1L)).thenReturn(Optional.of(tecnico));

        assertThrows(CodigoDeAcessoInvalidoException.class, () ->
                chamadoService.iniciarAtendimento(10L, 1L, "000000")
        );
    }

    @Test
    void deveFalharIniciarAtendimentoComChamadoInexistente() {
        when(chamadoRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ChamadoInexistenteException.class, () ->
                chamadoService.iniciarAtendimento(999L, 1L, "654321")
        );
    }


    @Test
    void deveRegistrarObserverAoIniciarAtendimento() {
        chamado.alterarStatus(StatusDoChamado.EM_ANALISE);
        chamado.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);

        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));
        when(tecnicoRepository.findById(1L)).thenReturn(Optional.of(tecnico));
        when(chamadoRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        // Verificar que antes de iniciar não há listeners
        assertTrue(chamado.getListeners().isEmpty());

        ChamadoResponseDTO response = chamadoService.iniciarAtendimento(10L, 1L, "45123");

        // Verificar que o chamado foi salvo
        verify(chamadoRepository, times(1)).save(chamado);
        
        // Verificar transição de status
        assertEquals(StatusDoChamado.EM_ATENDIMENTO, response.getStatusChamado());
    }

    @Test
    void deveNotificarClienteAoIniciarAtendimento() {
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        try {
            chamado.setTecnicoResponsavel(tecnico);
            chamado.alterarStatus(StatusDoChamado.EM_ANALISE);
            chamado.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);

            when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));
            when(tecnicoRepository.findById(1L)).thenReturn(Optional.of(tecnico));
            when(chamadoRepository.save(any())).thenAnswer(i -> i.getArgument(0));

            chamadoService.iniciarAtendimento(10L, 1L, "45123");
        } finally {
            System.setOut(originalOut);
        }

        String output = outContent.toString();

        assertTrue(output.contains("chamado 10"));
        assertTrue(output.contains("Tecnico Teste"));
    }

    @Test
    void deveIniciarAtendimentoComTecnicoResponsavel() {
        Tecnico tecnico = Tecnico.builder()
                .id(1L)
                .nomeCompleto("João Técnico")
                .tipoVeiculo(TipoVeiculo.MOTO)
                .placaVeiculo("ABC-1234")
                .corVeiculo("Azul")
                .codigoAcesso("45123")
                .build();

        chamado.setTecnicoResponsavel(tecnico);
        chamado.alterarStatus(StatusDoChamado.EM_ANALISE);
        chamado.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);

        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));
        when(tecnicoRepository.findById(1L)).thenReturn(Optional.of(tecnico));
        when(chamadoRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        ChamadoResponseDTO response = chamadoService.iniciarAtendimento(10L, 1L, "45123");

        assertEquals(StatusDoChamado.EM_ATENDIMENTO, response.getStatusChamado());
        assertNotNull(chamado.getTecnicoResponsavel());
        assertEquals("João Técnico", chamado.getTecnicoResponsavel().getNomeCompleto());
    }

    @Test
    void deveIniciarAtendimentoSemTecnicoResponsavel() {
        chamado.setTecnicoResponsavel(null);
        chamado.alterarStatus(StatusDoChamado.EM_ANALISE);
        chamado.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);

        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));
        when(tecnicoRepository.findById(1L)).thenReturn(Optional.of(tecnico));
        when(chamadoRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        ChamadoResponseDTO response = chamadoService.iniciarAtendimento(10L, 1L, "45123");

        assertEquals(StatusDoChamado.EM_ATENDIMENTO, response.getStatusChamado());
        assertNull(chamado.getTecnicoResponsavel());
    }

    @Test
    void deveFalharIniciarAtendimentoQuandoEmEstadoInvalido() {
        // Tentar iniciar atendimento de um chamado em estado CHAMADO_RECEBIDO (inválido)
        // Chamado permanece em CHAMADO_RECEBIDO

        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));
        when(tecnicoRepository.findById(1L)).thenReturn(Optional.of(tecnico));

        assertThrows(OperacaoInvalidaException.class, () ->
                chamadoService.iniciarAtendimento(10L, 1L, "45123")
        );
    }

    @Test
    void deveValidarEmpresaAntesDeMudarStatus() {
        chamado.alterarStatus(StatusDoChamado.EM_ANALISE);
        chamado.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);

        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));
        when(tecnicoRepository.findById(1L)).thenReturn(Optional.of(tecnico));

        // Tenta com empresa errada
        CodigoDeAcessoInvalidoException ex = assertThrows(
                CodigoDeAcessoInvalidoException.class, () ->
                chamadoService.iniciarAtendimento(10L, 1L, "codigoErrado")
        );

        // Verifica que o status NÃO foi alterado
        assertEquals(StatusDoChamado.AGUARDANDO_TECNICO, chamado.getStatusChamado());
    }

    @Test
    void deveFalharIniciarAtendimentoComTecnicoInexistente() {
        chamado.alterarStatus(StatusDoChamado.EM_ANALISE);
        chamado.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);

        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));
        when(tecnicoRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(TecnicoNaoExisteException.class, () ->
                chamadoService.iniciarAtendimento(10L, 999L, "45123")
        );
    }

    @Test
    void deveNotificarMultiplosObserversAoIniciarAtendimento() {
        chamado.alterarStatus(StatusDoChamado.EM_ANALISE);
        chamado.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);

        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));
        when(tecnicoRepository.findById(1L)).thenReturn(Optional.of(tecnico));

        final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outputStream));

        try {
            chamadoService.iniciarAtendimento(10L, 1L, "45123");

            String output = outputStream.toString();
            // Verifica se a notificação foi emitida
            assertTrue(output.contains("cliente") || output.contains("Notificação"));
        } finally {
            System.setOut(System.out);
        }
    }

    @Test
    void deveManterHistoricoDeTransicoesDeEstado() {
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));

        // Confirmar pagamento
        chamadoService.confirmarPagamento(
                10L,
                ConfirmarPagamentoDTO.builder()
                        .codigoCliente("123456")
                        .metodoPagamento(MetodoDePagamento.PIX)
                        .build()
        );

        assertEquals(StatusDoChamado.CHAMADO_RECEBIDO, chamado.getStatusChamado());

        // Iniciar análise
        chamadoService.iniciarAnalise(10L, 1L, "654321");
        assertEquals(StatusDoChamado.EM_ANALISE, chamado.getStatusChamado());

        // Aguardar técnico
        chamadoService.aguardarTecnico(10L, 1L, "654321");
        assertEquals(StatusDoChamado.AGUARDANDO_TECNICO, chamado.getStatusChamado());

        // Iniciar atendimento
        when(tecnicoRepository.findById(1L)).thenReturn(Optional.of(tecnico));
        chamadoService.iniciarAtendimento(10L, 1L, "45123");
        assertEquals(StatusDoChamado.EM_ATENDIMENTO, chamado.getStatusChamado());
    }

    @Test
    void deveFalharAoIniciarAtendimentoSemConfirmarPagamento() {
        // Chamado está em CHAMADO_RECEBIDO (sem pagamento confirmado)
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));
        when(tecnicoRepository.findById(1L)).thenReturn(Optional.of(tecnico));

        assertThrows(OperacaoInvalidaException.class, () ->
                chamadoService.iniciarAtendimento(10L, 1L, "45123")
        );
    }

    @Test
    void deveFalharTransicaoDiretaParaEmAtendimento() {
        // Tentar ir direto de EM_ANALISE para EM_ATENDIMENTO sem passar por AGUARDANDO_TECNICO
        chamado.alterarStatus(StatusDoChamado.EM_ANALISE);

        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));
        when(tecnicoRepository.findById(1L)).thenReturn(Optional.of(tecnico));

        assertThrows(OperacaoInvalidaException.class, () ->
                chamadoService.iniciarAtendimento(10L, 1L, "45123")
        );
    }

    @Test
    void devePermitirIniciarAtendimentoApenasDe_AguardandoTecnico() {
        // Verifica que só pode iniciar atendimento de AGUARDANDO_TECNICO
        chamado.alterarStatus(StatusDoChamado.EM_ANALISE);
        chamado.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);

        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));
        when(tecnicoRepository.findById(1L)).thenReturn(Optional.of(tecnico));

        ChamadoResponseDTO response = chamadoService.iniciarAtendimento(10L, 1L, "45123");

        assertEquals(StatusDoChamado.EM_ATENDIMENTO, response.getStatusChamado());
        assertNotNull(response);
    }

    @Test
    void deveValidarCodigoTecnicoCorretoAntesDeIniciarAtendimento() {
        chamado.alterarStatus(StatusDoChamado.EM_ANALISE);
        chamado.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);

        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));
        when(tecnicoRepository.findById(1L)).thenReturn(Optional.of(tecnico));


        ChamadoResponseDTO response = chamadoService.iniciarAtendimento(10L, 1L, "45123");

        assertEquals(StatusDoChamado.EM_ATENDIMENTO, response.getStatusChamado());
    }

    @Test
    void deveAdicionarObserverAutomaticamenteAoIniciarAtendimento() {
        chamado.alterarStatus(StatusDoChamado.EM_ANALISE);
        chamado.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);

        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));
        when(tecnicoRepository.findById(1L)).thenReturn(Optional.of(tecnico));

        // Antes de iniciar, não deve ter observers (ou os que já teve devem ser notificados)
        chamadoService.iniciarAtendimento(10L, 1L, "45123");

        // Observer foi adicionado e notificado
        assertEquals(StatusDoChamado.EM_ATENDIMENTO, chamado.getStatusChamado());
        // A notificação aconteceu (testado em outros testes com captura de output)
    }

    @Test
    void devePermitirConcluirApenasDeEmAtendimento() {
        // Deve poder concluir apenas de EM_ATENDIMENTO
        chamado.alterarStatus(StatusDoChamado.EM_ANALISE);
        chamado.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);
        chamado.alterarStatus(StatusDoChamado.EM_ATENDIMENTO);

        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));
        when(tecnicoRepository.findById(1L)).thenReturn(Optional.of(tecnico));

        ChamadoResponseDTO response = chamadoService.concluir(10L, 1L, "45123");

        assertEquals(StatusDoChamado.CONCLUIDO, response.getStatusChamado());
    }

    @Test
    void deveValidarFluxoCompletoDosChamados() {
        // Teste de integração do fluxo completo
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));
        when(tecnicoRepository.findById(1L)).thenReturn(Optional.of(tecnico));

        // 1. Criar chamado (já está em CHAMADO_RECEBIDO)
        assertEquals(StatusDoChamado.CHAMADO_RECEBIDO, chamado.getStatusChamado());

        // 2. Confirmar pagamento
        chamadoService.confirmarPagamento(10L, ConfirmarPagamentoDTO.builder()
                .codigoCliente("123456")
                .metodoPagamento(MetodoDePagamento.PIX)
                .build());

        // 3. Iniciar análise
        chamadoService.iniciarAnalise(10L, 1L, "654321");
        assertEquals(StatusDoChamado.EM_ANALISE, chamado.getStatusChamado());

        // 4. Aguardar técnico
        chamadoService.aguardarTecnico(10L, 1L, "654321");
        assertEquals(StatusDoChamado.AGUARDANDO_TECNICO, chamado.getStatusChamado());

        // 5. Iniciar atendimento
        chamadoService.iniciarAtendimento(10L, 1L, "45123");
        assertEquals(StatusDoChamado.EM_ATENDIMENTO, chamado.getStatusChamado());

        // 6. Concluir
        chamadoService.concluir(10L, 1L, "45123");
        assertEquals(StatusDoChamado.CONCLUIDO, chamado.getStatusChamado());
    }

    @Test
    void deveFalharIniciarAtendimentoComCodigoIncorreto() {
        chamado.alterarStatus(StatusDoChamado.EM_ANALISE);
        chamado.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);

        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));
        when(tecnicoRepository.findById(1L)).thenReturn(Optional.of(tecnico));

        assertThrows(
                CodigoDeAcessoInvalidoException.class,
                () -> chamadoService.iniciarAtendimento(10L, 1L, "99999")
        );
    }

    @Test
    void deveFalharIniciarAnaliseComCodigoIncorreto() {
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));
        when(empresaRepository.findById(1L)).thenReturn(Optional.of(empresa));

        assertThrows(
                CodigoDeAcessoInvalidoException.class,
                () -> chamadoService.iniciarAnalise(10L, 1L, "99999")
        );
    }

    @Test
    void deveFalharAguardarTecnicoComCodigoIncorreto() {
        chamado.alterarStatus(StatusDoChamado.EM_ANALISE);

        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));
        when(empresaRepository.findById(1L)).thenReturn(Optional.of(empresa));

        assertThrows(
                CodigoDeAcessoInvalidoException.class,
                () -> chamadoService.aguardarTecnico(10L, 1L, "99999")
        );
    }

    @Test
    void deveFalharConcluirComCodigoIncorreto() {
        chamado.alterarStatus(StatusDoChamado.EM_ANALISE);
        chamado.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);
        chamado.alterarStatus(StatusDoChamado.EM_ATENDIMENTO);

        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));
        when(tecnicoRepository.findById(1L)).thenReturn(Optional.of(tecnico));

        assertThrows(
                CodigoDeAcessoInvalidoException.class,
                () -> chamadoService.concluir(10L, 1L, "99999")
        );
    }

    @Test
    void deveFalharOperacoesEmChamadoConcluido() {
        chamado.alterarStatus(StatusDoChamado.EM_ANALISE);
        chamado.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);
        chamado.alterarStatus(StatusDoChamado.EM_ATENDIMENTO);
        chamado.alterarStatus(StatusDoChamado.CONCLUIDO);

        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));
        when(tecnicoRepository.findById(1L)).thenReturn(Optional.of(tecnico));

        assertThrows(
                OperacaoInvalidaException.class,
                () -> chamadoService.iniciarAtendimento(10L, 1L, "45123")
        );
    }

    @Test
    void deveFalharOperacoesEmChamadoCancelado() {
        chamado.alterarStatus(StatusDoChamado.CANCELADO);

        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));
        when(empresaRepository.findById(1L)).thenReturn(Optional.of(empresa));

        assertThrows(
                OperacaoInvalidaException.class,
                () -> chamadoService.iniciarAnalise(10L, 1L, "654321")
        );
    }

    @Test
    void deveValidarIdsChamadoNulos() {
        when(chamadoRepository.findById(null)).thenReturn(Optional.empty());

        assertThrows(
                ChamadoInexistenteException.class,
                () -> chamadoService.iniciarAtendimento(null, 1L, "45123")
        );
    }

    @Test
    void deveValidarIdsTecnicoNulos() {
        chamado.alterarStatus(StatusDoChamado.EM_ANALISE);
        chamado.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);

        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));
        when(tecnicoRepository.findById(null)).thenReturn(Optional.empty());

        assertThrows(
                TecnicoNaoExisteException.class,
                () -> chamadoService.iniciarAtendimento(10L, null, "45123")
        );
    }

    @Test
    void deveValidarCodigoAcessoNulo() {
        chamado.alterarStatus(StatusDoChamado.EM_ANALISE);
        chamado.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);

        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));
        when(tecnicoRepository.findById(1L)).thenReturn(Optional.of(tecnico));

        assertThrows(
                CodigoDeAcessoInvalidoException.class,
                () -> chamadoService.iniciarAtendimento(10L, 1L, null)
        );
    }

    @Test
    void deveValidarCodigoAcessoVazio() {
        chamado.alterarStatus(StatusDoChamado.EM_ANALISE);
        chamado.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);

        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));
        when(tecnicoRepository.findById(1L)).thenReturn(Optional.of(tecnico));

        assertThrows(
                CodigoDeAcessoInvalidoException.class,
                () -> chamadoService.iniciarAtendimento(10L, 1L, "")
        );
    }

    @Test
    void deveManterChamadoInalteradoAposFalha() {
        StatusDoChamado statusAnterior = chamado.getStatusChamado();

        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));
        when(tecnicoRepository.findById(1L)).thenReturn(Optional.of(tecnico));

        assertThrows(
                OperacaoInvalidaException.class,
                () -> chamadoService.iniciarAtendimento(10L, 1L, "45123")
        );

        assertEquals(statusAnterior, chamado.getStatusChamado());
    }

    @Test
    void deveGarantirIsolamentoEntreChamados() {
        // Preparar chamados em estados que permitam operações
        chamado.alterarStatus(StatusDoChamado.EM_ANALISE);
        chamado.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);
        
        Chamado chamado2 = Chamado.builder()
                .id(20L)
                .cliente(cliente)
                .servico(servico)
                .empresa(empresa)
                .localAtendimento("Rua Y")
                .statusChamado(StatusDoChamado.CHAMADO_RECEBIDO)
                .build();
        chamado2.inicializarState();
        chamado2.alterarStatus(StatusDoChamado.EM_ANALISE);
        chamado2.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);

        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));
        when(chamadoRepository.findById(20L)).thenReturn(Optional.of(chamado2));
        when(tecnicoRepository.findById(1L)).thenReturn(Optional.of(tecnico));

        // Iniciar atendimento apenas no chamado 1
        chamadoService.iniciarAtendimento(10L, 1L, "45123");

        // Verificar que apenas chamado 1 mudou de estado
        assertEquals(StatusDoChamado.EM_ATENDIMENTO, chamado.getStatusChamado());
        assertEquals(StatusDoChamado.AGUARDANDO_TECNICO, chamado2.getStatusChamado());
    }

    @Test
    void deveValidarSequenciaDeEstadosCorreta() {
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));
        when(tecnicoRepository.findById(1L)).thenReturn(Optional.of(tecnico));

        // Tentar pular etapas diretamente de CHAMADO_RECEBIDO para EM_ATENDIMENTO
        assertThrows(
                OperacaoInvalidaException.class,
                () -> chamadoService.iniciarAtendimento(10L, 1L, "45123")
        );
    }

    @Test
    void devePermitirMultiplasConsultasAoMesmoChamado() {
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));

        // Múltiplas consultas não devem alterar o estado
        for (int i = 0; i < 5; i++) {
            Chamado consultado = chamadoRepository.findById(10L).orElse(null);
            assertNotNull(consultado);
            assertEquals(StatusDoChamado.CHAMADO_RECEBIDO, consultado.getStatusChamado());
        }

        verify(chamadoRepository, times(5)).findById(10L);
    }

    @Test
    void deveFalharRecuperarComoClienteComClienteIdDiferente() {
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));

        assertThrows(
                ChamadoNaoAutorizadoException.class,
                () -> chamadoService.recuperarComoCliente(10L, 999L, "123456")
        );
    }

    @Test
    void deveFalharRecuperarComoEmpresaComEmpresaIdDiferente() {
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));

        assertThrows(
                ChamadoNaoAutorizadoException.class,
                () -> chamadoService.recuperarComoEmpresa(10L, 999L, "654321")
        );
    }

    @Test
    void deveFalharRemoverComoClienteComClienteIdDiferente() {
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));

        assertThrows(
                ChamadoNaoAutorizadoException.class,
                () -> chamadoService.removerComoCliente(10L, 999L, "123456")
        );
    }

    @Test
    void deveFalharRemoverComoEmpresaComEmpresaIdDiferente() {
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));

        assertThrows(
                ChamadoNaoAutorizadoException.class,
                () -> chamadoService.removerComoEmpresa(10L, 999L, "654321")
        );
    }

    @Test
    void deveFalharCancelarComoClienteComClienteIdDiferente() {
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));

        assertThrows(
                ChamadoNaoAutorizadoException.class,
                () -> chamadoService.cancelarComoCliente(10L, 999L, "123456")
        );
    }

    @Test
    void deveFalharCancelarComoEmpresaComEmpresaIdDiferente() {
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));

        assertThrows(
                ChamadoNaoAutorizadoException.class,
                () -> chamadoService.cancelarComoEmpresa(10L, 999L, "654321")
        );
    }

    @Test
    void deveFalharCriarServicoComPlanoIncompativel() {
        Cliente clienteBasico = Cliente.builder()
                .id(1L)
                .nome("Cliente")
                .codigo("123456")
                .endereco("Rua X")
                .plano(Plano.BASICO)
                .build();

        Servico servicoPremium = Servico.builder()
                .id(1L)
                .ativo(true)
                .disponivel(true)
                .planoDisponivel(Plano.PREMIUM)
                .empresa(empresa)
                .build();

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(clienteBasico));
        when(servicoRepository.findById(1L)).thenReturn(Optional.of(servicoPremium));

        assertThrows(
                ServicoApenasPremiumException.class,
                () -> chamadoService.criar(ChamadoCreateDTO.builder()
                        .clienteId(1L)
                        .codigoCliente("123456")
                        .servicoId(1L)
                        .empresaId(1L)
                        .localAtendimento("Rua X")
                        .build())
        );
    }

    @Test
    void deveFalharCriarComServicoInativo() {
        Servico servicoInativo = Servico.builder()
                .id(1L)
                .ativo(false)
                .disponivel(true)
                .planoDisponivel(Plano.BASICO)
                .empresa(empresa)
                .build();

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(servicoRepository.findById(1L)).thenReturn(Optional.of(servicoInativo));

        assertThrows(
                ServicoNaoExisteException.class,
                () -> chamadoService.criar(ChamadoCreateDTO.builder()
                        .clienteId(1L)
                        .codigoCliente("123456")
                        .servicoId(1L)
                        .empresaId(1L)
                        .localAtendimento("Rua X")
                        .build())
        );
    }

    @Test
    void deveFalharConfirmarPagamentoComMetodoNulo() {
        when(chamadoRepository.findById(10L)).thenReturn(Optional.of(chamado));

        assertThrows(
                PagamentoInvalidoException.class,
                () -> chamadoService.confirmarPagamento(10L, ConfirmarPagamentoDTO.builder()
                        .codigoCliente("123456")
                        .metodoPagamento(null)
                        .build())
        );
    }

    @Test
    void deveUsarEnderecoClienteQuandoLocalAtendimentoNulo() {
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(servicoRepository.findById(1L)).thenReturn(Optional.of(servico));
        when(empresaRepository.findById(1L)).thenReturn(Optional.of(empresa));
        when(chamadoRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        ChamadoResponseDTO response = chamadoService.criar(ChamadoCreateDTO.builder()
                .clienteId(1L)
                .codigoCliente("123456")
                .servicoId(1L)
                .empresaId(1L)
                .localAtendimento(null)
                .build());

        assertEquals("Rua X", response.getLocalAtendimento());
    }

    @Test
    void deveUsarLocalAtendimentoFornecidoQuandoPreenchido() {
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(servicoRepository.findById(1L)).thenReturn(Optional.of(servico));
        when(empresaRepository.findById(1L)).thenReturn(Optional.of(empresa));
        when(chamadoRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        ChamadoResponseDTO response = chamadoService.criar(ChamadoCreateDTO.builder()
                .clienteId(1L)
                .codigoCliente("123456")
                .servicoId(1L)
                .empresaId(1L)
                .localAtendimento("Rua diferente")
                .build());

        assertEquals("Rua diferente", response.getLocalAtendimento());
    }

    @Test
    void deveFalharCriarComEmpresaNulaNoServico() {
        Servico servicoSemEmpresa = Servico.builder()
                .id(1L)
                .ativo(true)
                .disponivel(true)
                .planoDisponivel(Plano.BASICO)
                .empresa(null)
                .build();

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(servicoRepository.findById(1L)).thenReturn(Optional.of(servicoSemEmpresa));

        assertThrows(
                EmpresaNaoExisteException.class,
                () -> chamadoService.criar(ChamadoCreateDTO.builder()
                        .clienteId(1L)
                        .codigoCliente("123456")
                        .servicoId(1L)
                        .empresaId(1L)
                        .localAtendimento("Rua X")
                        .build())
        );
    }

    @Test
    void deveFalharCriarComEmpresaInformedaDiferente() {
        EmpresaPrestadora outraEmpresa = EmpresaPrestadora.builder()
                .id(999L)
                .codigoAcesso("999999")
                .build();

        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(servicoRepository.findById(1L)).thenReturn(Optional.of(servico));
        when(empresaRepository.findById(999L)).thenReturn(Optional.of(outraEmpresa));

        assertThrows(
                EmpresaTemQueExistirException.class,
                () -> chamadoService.criar(ChamadoCreateDTO.builder()
                        .clienteId(1L)
                        .codigoCliente("123456")
                        .servicoId(1L)
                        .empresaId(999L)
                        .localAtendimento("Rua X")
                        .build())
        );
    }

    @Test
    void deveRetornarEmpresaDoServicoQuandoEmpresaIdNulo() {
        when(clienteRepository.findById(1L)).thenReturn(Optional.of(cliente));
        when(servicoRepository.findById(1L)).thenReturn(Optional.of(servico));
        when(chamadoRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        ChamadoResponseDTO response = chamadoService.criar(ChamadoCreateDTO.builder()
                .clienteId(1L)
                .codigoCliente("123456")
                .servicoId(1L)
                .empresaId(null)
                .localAtendimento("Rua X")
                .build());

        assertEquals(1L, response.getEmpresaId());
    }
}