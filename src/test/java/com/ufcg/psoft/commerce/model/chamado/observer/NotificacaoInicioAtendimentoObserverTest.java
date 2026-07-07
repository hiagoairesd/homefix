package com.ufcg.psoft.commerce.model.chamado.observer;

import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.model.EmpresaPrestadora;
import com.ufcg.psoft.commerce.model.Plano;
import com.ufcg.psoft.commerce.model.Servico;
import com.ufcg.psoft.commerce.model.Tecnico;
import com.ufcg.psoft.commerce.model.chamado.Chamado;
import com.ufcg.psoft.commerce.model.chamado.StatusDoChamado;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

class NotificacaoInicioAtendimentoObserverTest {

    private NotificacaoInicioAtendimentoObserver observer;
    private ByteArrayOutputStream outContent;
    private PrintStream originalOut;
    private Chamado chamado;
    private Cliente cliente;
    private Tecnico tecnico;

    @BeforeEach
    void setup() {
        observer = new NotificacaoInicioAtendimentoObserver();
        
        // Capturar saída do System.out
        outContent = new ByteArrayOutputStream();
        originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        // Criar dados de teste
        EmpresaPrestadora empresa = EmpresaPrestadora.builder()
                .id(1L)
                .codigoAcesso("654321")
                .build();

        Servico servico = Servico.builder()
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
    }

    @org.junit.jupiter.api.AfterEach
    void restoreSystemOut() {
        System.setOut(originalOut);
    }

    @Test
    void deveNotificarClienteComTecnico() {
        tecnico = Tecnico.builder()
                .id(1L)
                .nomeCompleto("Carlos Santos")
                .tipoVeiculo(com.ufcg.psoft.commerce.model.TipoVeiculo.MOTO)
                .placaVeiculo("ABC-1234")
                .corVeiculo("Branca")
                .build();

        chamado.setTecnicoResponsavel(tecnico);

        observer.onAtendimentoIniciado(chamado);

        String output = outContent.toString();
        
        assertEquals("Atenção cliente João Silva (id 5): chamado 42 em atendimento. Técnico: Carlos Santos - veículo MOTO ABC-1234 (Branca).\n", output);
    }

    @Test
    void deveNotificarClienteSemTecnico() {
        observer.onAtendimentoIniciado(chamado);

        String output = outContent.toString();
        
        assertEquals("Atenção cliente João Silva (id 5): chamado 42 em atendimento. Técnico: técnico não informado.\n", output);
    }

    @Test
    void deveNotificarClienteDesconhecidoQuandoClienteNulo() {
        chamado.setCliente(null);

        observer.onAtendimentoIniciado(chamado);

        String output = outContent.toString();

        assertTrue(output.contains("cliente desconhecido"));
        assertTrue(output.contains("chamado 42"));
    }

    @Test
    void naoDeveNotificarComChamadoNulo() {
        observer.onAtendimentoIniciado(null);

        String output = outContent.toString();
        
        assertTrue(output.isEmpty());
    }

    @Test
    void deveFormatarMensagemCorretamente() {
        tecnico = Tecnico.builder()
                .id(2L)
                .nomeCompleto("Maria Oliveira")
                .tipoVeiculo(com.ufcg.psoft.commerce.model.TipoVeiculo.CARRO)
                .placaVeiculo("XYZ-9876")
                .corVeiculo("Preta")
                .build();

        chamado.setTecnicoResponsavel(tecnico);
        chamado.setId(123L);

        observer.onAtendimentoIniciado(chamado);

        String output = outContent.toString();
        
        assertTrue(output.contains("Atenção cliente"));
        assertTrue(output.contains("chamado 123"));
        assertTrue(output.contains("em atendimento"));
        assertTrue(output.contains("Maria Oliveira"));
        assertTrue(output.contains("CARRO"));
        assertTrue(output.contains("XYZ-9876"));
        assertTrue(output.contains("Preta"));
    }

    @Test
    void deveFormataClienteComIdCorretamente() {
        observer.onAtendimentoIniciado(chamado);

        String output = outContent.toString();
        
        assertTrue(output.contains("(id 5)"));
        assertTrue(output.contains("João Silva"));
    }

    @Test
    void deveNotificarComTecnicoComNomeCompleto() {
        tecnico = Tecnico.builder()
                .id(3L)
                .nomeCompleto("Técnico com nome muito comprido e especial")
                .tipoVeiculo(com.ufcg.psoft.commerce.model.TipoVeiculo.MOTO)
                .placaVeiculo("ABC-1111")
                .corVeiculo("Vermelha")
                .build();

        chamado.setTecnicoResponsavel(tecnico);

        observer.onAtendimentoIniciado(chamado);

        String output = outContent.toString();
        
        assertTrue(output.contains("Técnico com nome muito comprido e especial"));
    }

    @Test
    void deveIncluirTodosDadosTecnicoEmAtendimento() {
        tecnico = Tecnico.builder()
                .id(10L)
                .nomeCompleto("Pedro Costa")
                .tipoVeiculo(com.ufcg.psoft.commerce.model.TipoVeiculo.CARRO)
                .placaVeiculo("DEF-5678")
                .corVeiculo("Branco")
                .build();

        chamado.setTecnicoResponsavel(tecnico);

        observer.onAtendimentoIniciado(chamado);

        String output = outContent.toString();
        
        // Verificar formato completo: nome - tipo placa (cor)
        assertTrue(output.contains("Pedro Costa - veículo CARRO DEF-5678 (Branco)"));
    }

    @Test
    void deveNotificarComClienteNuloETecnicoNulo() {
        chamado.setCliente(null);
        chamado.setTecnicoResponsavel(null);

        observer.onAtendimentoIniciado(chamado);

        String output = outContent.toString();
        
        assertTrue(output.contains("cliente desconhecido"));
        assertTrue(output.contains("técnico não informado"));
        assertTrue(output.contains("chamado 42"));
    }

    @Test
    void deveNotificarComClientePresenciarETecnicoNulo() {
        chamado.setTecnicoResponsavel(null);

        observer.onAtendimentoIniciado(chamado);

        String output = outContent.toString();
        
        assertTrue(output.contains("João Silva (id 5)"));
        assertTrue(output.contains("técnico não informado"));
    }
}
