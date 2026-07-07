package com.ufcg.psoft.commerce.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.ufcg.psoft.commerce.dto.AlterarPlanoRequestDTO;
import com.ufcg.psoft.commerce.dto.HistoricoAlteracaoPlanoResponseDTO;
import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.model.Plano;
import com.ufcg.psoft.commerce.repository.ClienteRepository;
import com.ufcg.psoft.commerce.repository.HistoricoAlteracaoPlanoRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Testes da Alteração de Plano (US5)")
public class AlterarPlanoControllerTests {

    final String URI_CLIENTES = "/clientes";
    final String URI_ALTERAR_PLANO = URI_CLIENTES + "/{id}/plano";
    final String URI_HISTORICO = URI_CLIENTES + "/{id}/historico-alteracoes";

    @Autowired
    protected MockMvc driver;

    @Autowired
    protected ClienteRepository clienteRepository;

    @Autowired
    protected HistoricoAlteracaoPlanoRepository historicoRepository;

    protected ObjectMapper objectMapper;
    protected Cliente cliente1;

    @BeforeEach
    public void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        historicoRepository.deleteAll();
        clienteRepository.deleteAll();

        cliente1 = Cliente.builder()
                .nome("Cliente Teste")
                .codigo("123456")
                .endereco("Rua Teste, 123")
                .plano(Plano.BASICO)
                .build();
        clienteRepository.save(cliente1);
    }

    @AfterEach
    public void tearDown() {
        historicoRepository.deleteAll();
        clienteRepository.deleteAll();
    }

    @Nested
    @DisplayName("Testes de Alteração de Plano Bem-Sucedida")
    class AlteracaoBemSucedidaTests {

        @Test
        @DisplayName("Deve alterar plano com sucesso")
        void deveAlterarPlanoComSucesso() throws Exception {
            AlterarPlanoRequestDTO request = AlterarPlanoRequestDTO.builder()
                    .novoPlano(Plano.PREMIUM)
                    .build();

            String responseJsonString = driver.perform(
                    put(URI_ALTERAR_PLANO, cliente1.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .param("codigo", cliente1.getCodigo())
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andDo(print())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            Cliente clienteAtualizado = objectMapper.readValue(responseJsonString, Cliente.class);
            assertEquals(Plano.PREMIUM, clienteAtualizado.getPlano());
        }

        @Test
        @DisplayName("Não deve alterar plano para o mesmo plano atual")
        void naoDeveAlterarPlanoParaMesmoPlano() throws Exception {
            AlterarPlanoRequestDTO request = AlterarPlanoRequestDTO.builder()
                    .novoPlano(Plano.BASICO)  // mesmo plano do cliente
                    .build();

            driver.perform(
                    put(URI_ALTERAR_PLANO, cliente1.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .param("codigo", cliente1.getCodigo())
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andDo(print());

            Cliente clienteVerificacao = clienteRepository.findById(cliente1.getId()).orElse(null);
            assertNotNull(clienteVerificacao);
            assertEquals(Plano.BASICO, clienteVerificacao.getPlano());
        }

        @Test
        @DisplayName("Não deve alterar plano de cliente inexistente")
        void naoDeveAlterarPlanoDeClienteInexistente() throws Exception {
            AlterarPlanoRequestDTO request = AlterarPlanoRequestDTO.builder()
                    .novoPlano(Plano.PREMIUM)
                    .build();

            driver.perform(
                    put(URI_ALTERAR_PLANO, 9999L)  // ID que não existe
                            .contentType(MediaType.APPLICATION_JSON)
                            .param("codigo", cliente1.getCodigo())
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isNotFound())  // Erro 404 quando cliente não existe
                    .andDo(print());
        }
    }

    @Nested
    @DisplayName("Testes de Histórico de Alterações")
    class HistoricoAlteracoesTests {

        @Test
        @DisplayName("Deve retornar histórico vazio para cliente sem alterações")
        void deveRetornarHistoricoVazio() throws Exception {
            String responseJsonString = driver.perform(
                    get(URI_HISTORICO, cliente1.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .param("codigo", cliente1.getCodigo()))
                    .andExpect(status().isOk())
                    .andDo(print())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            List<HistoricoAlteracaoPlanoResponseDTO> historico = objectMapper.readValue(
                    responseJsonString,
                    objectMapper.getTypeFactory().constructCollectionType(List.class, HistoricoAlteracaoPlanoResponseDTO.class));

            assertTrue(historico.isEmpty());
        }

        @Test
        @DisplayName("Deve retornar histórico após alteração de plano")
        void deveRetornarHistoricoAposAlteracao() throws Exception {
            AlterarPlanoRequestDTO request = AlterarPlanoRequestDTO.builder()
                    .novoPlano(Plano.PREMIUM)
                    .build();

            driver.perform(
                    put(URI_ALTERAR_PLANO, cliente1.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .param("codigo", cliente1.getCodigo())
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk());

            String responseJsonString = driver.perform(
                    get(URI_HISTORICO, cliente1.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .param("codigo", cliente1.getCodigo()))
                    .andExpect(status().isOk())
                    .andDo(print())
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            List<HistoricoAlteracaoPlanoResponseDTO> historico = objectMapper.readValue(
                    responseJsonString,
                    objectMapper.getTypeFactory().constructCollectionType(List.class, HistoricoAlteracaoPlanoResponseDTO.class));

            assertEquals(1, historico.size());
            assertEquals(Plano.BASICO, historico.get(0).getPlanoAnterior());
            assertEquals(Plano.PREMIUM, historico.get(0).getPlanoNovo());
        }
    }

    @Nested
    @DisplayName("Testes de Isolamento de Dados")
    class IsolamentoDadosTests {

        @Test
        @DisplayName("Um cliente não deve conseguir alterar plano de outro cliente")
        void umClienteNaoDeveAlterarPlanoDOutroCliente() throws Exception {
            Cliente cliente2 = Cliente.builder()
                    .nome("Cliente 2")
                    .codigo("654321")
                    .endereco("Rua Outra, 456")
                    .plano(Plano.BASICO)
                    .build();
            clienteRepository.save(cliente2);

            AlterarPlanoRequestDTO request = AlterarPlanoRequestDTO.builder()
                    .novoPlano(Plano.PREMIUM)
                    .build();

            driver.perform(
                    put(URI_ALTERAR_PLANO, cliente2.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .param("codigo", cliente1.getCodigo())
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isBadRequest())
                    .andDo(print());

            Cliente clienteNaoAlterado = clienteRepository.findById(cliente2.getId()).orElse(null);
            assertNotNull(clienteNaoAlterado);
            assertEquals(Plano.BASICO, clienteNaoAlterado.getPlano());
        }

        @Test
        @DisplayName("Um cliente não deve ver histórico de outro cliente")
        void umClienteNaoDeveVerHistoricoDeOutroCliente() throws Exception {
            Cliente cliente2 = Cliente.builder()
                    .nome("Cliente 2")
                    .codigo("654321")
                    .endereco("Rua Outra, 456")
                    .plano(Plano.BASICO)
                    .build();
            clienteRepository.save(cliente2);

            AlterarPlanoRequestDTO request = AlterarPlanoRequestDTO.builder()
                    .novoPlano(Plano.PREMIUM)
                    .build();

            driver.perform(
                    put(URI_ALTERAR_PLANO, cliente1.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .param("codigo", cliente1.getCodigo())
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk());

            driver.perform(
                    get(URI_HISTORICO, cliente1.getId())
                            .contentType(MediaType.APPLICATION_JSON)
                            .param("codigo", cliente2.getCodigo()))
                    .andExpect(status().isBadRequest())
                    .andDo(print());
        }
    }
}
