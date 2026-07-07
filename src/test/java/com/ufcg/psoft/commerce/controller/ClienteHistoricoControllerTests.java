package com.ufcg.psoft.commerce.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufcg.psoft.commerce.dto.ClientePostPutRequestDTO;
import com.ufcg.psoft.commerce.model.Plano;
import com.ufcg.psoft.commerce.repository.ClienteRepository;
import com.ufcg.psoft.commerce.repository.HistoricoAlteracaoPlanoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Testes do histórico de alterações de plano")
class ClienteHistoricoControllerTests {

    @Autowired
    private MockMvc driver;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private HistoricoAlteracaoPlanoRepository historicoRepository;

    private static final String URI_CLIENTES = "/clientes";
    private ClientePostPutRequestDTO clienteRequest;

    @BeforeEach
    void setup() {
        // Limpa os repositórios
        historicoRepository.deleteAll();
        clienteRepository.deleteAll();

        // Cria um cliente para testes
        clienteRequest = new ClientePostPutRequestDTO();
        clienteRequest.setNome("João Silva");
        clienteRequest.setEndereco("Rua A, 123");
        clienteRequest.setCodigo("123456");
        clienteRequest.setPlano(Plano.BASICO);
    }

    @Test
    @DisplayName("Deve listar histórico vazio quando cliente não teve alterações de plano")
    void deveListarHistoricoVazio() throws Exception {
        // Arrange
        String responseJson = driver.perform(post(URI_CLIENTES)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(clienteRequest)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        // Extrai o ID do cliente da resposta
        Long clienteId = objectMapper.readTree(responseJson).get("id").asLong();

        // Act & Assert
        driver.perform(get(URI_CLIENTES + "/" + clienteId + "/historico-alteracoes?codigo=123456")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)))
                .andDo(print());
    }

    @Test
    @DisplayName("Deve registrar histórico quando plano é alterado via PUT")
    void deveRegistrarHistoricoAoAlterarPlano() throws Exception {
        // Arrange
        String responseJson = driver.perform(post(URI_CLIENTES)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(clienteRequest)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long clienteId = objectMapper.readTree(responseJson).get("id").asLong();

        // Altera o plano
        ClientePostPutRequestDTO clienteAlterado = new ClientePostPutRequestDTO();
        clienteAlterado.setNome("João Silva");
        clienteAlterado.setEndereco("Rua A, 123");
        clienteAlterado.setCodigo("123456");
        clienteAlterado.setPlano(Plano.PREMIUM);

        driver.perform(put(URI_CLIENTES + "/" + clienteId + "?codigo=123456")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(clienteAlterado)))
                .andExpect(status().isOk());

        // Act & Assert - verifica se o histórico foi registrado
        driver.perform(get(URI_CLIENTES + "/" + clienteId + "/historico-alteracoes?codigo=123456")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].planoAnterior").value("BASICO"))
                .andExpect(jsonPath("$[0].planoNovo").value("PREMIUM"))
                .andDo(print());
    }

    @Test
    @DisplayName("Deve registrar múltiplas alterações no histórico")
    void deveRegistrarMultiplasAlteracoes() throws Exception {
        // Arrange
        String responseJson = driver.perform(post(URI_CLIENTES)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(clienteRequest)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        Long clienteId = objectMapper.readTree(responseJson).get("id").asLong();

        // Primeira alteração: BASICO -> PREMIUM
        ClientePostPutRequestDTO clientePremium = new ClientePostPutRequestDTO();
        clientePremium.setNome("João Silva");
        clientePremium.setEndereco("Rua A, 123");
        clientePremium.setCodigo("123456");
        clientePremium.setPlano(Plano.PREMIUM);

        driver.perform(put(URI_CLIENTES + "/" + clienteId + "?codigo=123456")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(clientePremium)))
                .andExpect(status().isOk());

        // Segunda alteração: PREMIUM -> BASICO
        ClientePostPutRequestDTO clienteBasico = new ClientePostPutRequestDTO();
        clienteBasico.setNome("João Silva");
        clienteBasico.setEndereco("Rua A, 123");
        clienteBasico.setCodigo("123456");
        clienteBasico.setPlano(Plano.BASICO);

        driver.perform(put(URI_CLIENTES + "/" + clienteId + "?codigo=123456")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(clienteBasico)))
                .andExpect(status().isOk());

        // Act & Assert - verifica se ambas as alterações foram registradas
        driver.perform(get(URI_CLIENTES + "/" + clienteId + "/historico-alteracoes?codigo=123456")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                // A mais recente deve ser PREMIUM -> BASICO
                .andExpect(jsonPath("$[0].planoAnterior").value("PREMIUM"))
                .andExpect(jsonPath("$[0].planoNovo").value("BASICO"))
                // A primeira deve ser BASICO -> PREMIUM
                .andExpect(jsonPath("$[1].planoAnterior").value("BASICO"))
                .andExpect(jsonPath("$[1].planoNovo").value("PREMIUM"))
                .andDo(print());
    }

    @Test
    @DisplayName("Deve rejeitar acesso com código inválido")
    void deveRejeitar_AcessoComCodigoInvalido() throws Exception {
        // Arrange
        driver.perform(post(URI_CLIENTES)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(clienteRequest)))
                .andExpect(status().isCreated());

        // Act & Assert
        driver.perform(get(URI_CLIENTES + "/1/historico-alteracoes?codigo=INVALIDO")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andDo(print());
    }

    @Test
    @DisplayName("Deve rejeitar acesso para cliente não existente")
    void deveRejeitar_ClienteNaoExiste() throws Exception {
        // Act & Assert
        driver.perform(get(URI_CLIENTES + "/999/historico-alteracoes?codigo=123456")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andDo(print());
    }
}
