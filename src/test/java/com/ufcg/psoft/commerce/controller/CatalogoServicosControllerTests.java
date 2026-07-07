package com.ufcg.psoft.commerce.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufcg.psoft.commerce.dto.FiltrosCatalogoRequestDTO;
import com.ufcg.psoft.commerce.model.*;
import com.ufcg.psoft.commerce.repository.ClienteRepository;
import com.ufcg.psoft.commerce.repository.EmpresaPrestadoraRepository;
import com.ufcg.psoft.commerce.repository.ServicoRepository;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Testes do Catálogo de Serviços por Plano (US7)")
public class CatalogoServicosControllerTests {

    final String URI_CATALOGO = "/catalogo/servicos";

    @Autowired
    protected MockMvc driver;

    @Autowired
    protected ClienteRepository clienteRepository;

    @Autowired
    protected ServicoRepository servicoRepository;

    @Autowired
    protected EmpresaPrestadoraRepository empresaRepository;

    protected ObjectMapper objectMapper;
    protected Cliente clienteBasico;
    protected Cliente clientePremium;
    protected EmpresaPrestadora empresa;
    protected Servico servicoBasico;
    protected Servico servicoPremium;
    protected Servico servicoExclusivo;

    @BeforeEach
    public void setUp() {
        objectMapper = new ObjectMapper();
        servicoRepository.deleteAll();
        empresaRepository.deleteAll();
        clienteRepository.deleteAll();

        // Criar clientes
        clienteBasico = Cliente.builder()
                .nome("Cliente Básico")
                .endereco("Rua A, 100")
                .codigo("basico123")
                .plano(Plano.BASICO)
                .build();

        clientePremium = Cliente.builder()
                .nome("Cliente Premium")
                .endereco("Rua B, 200")
                .codigo("premium456")
                .plano(Plano.PREMIUM)
                .build();

        clienteRepository.saveAll(Arrays.asList(clienteBasico, clientePremium));

        // Criar empresa com CNPJ válido
        empresa = EmpresaPrestadora.builder()
                .nomeFantasia("Empresa Prestadora XYZ")
                .cnpj("12345678000199")
                .codigoAcesso("empresa123")
                .build();

        empresaRepository.save(empresa);

        // Criar serviço básico
        servicoBasico = Servico.builder()
                .nome("Limpeza Básica")
                .tipo(TipoServico.LIMPEZA)
                .nivelUrgencia(NivelUrgencia.NORMAL)
                .descricao("Serviço de limpeza geral")
                .precoBase(100.0)
                .planoDisponivel(Plano.BASICO)
                .duracaoEstimadaMinutos(60)
                .ativo(true)
                .disponivel(true)
                .empresa(empresa)
                .build();

        servicoPremium = Servico.builder()
                .nome("Atendimento 24h")
                .tipo(TipoServico.OUTRO)
                .nivelUrgencia(NivelUrgencia.H24)
                .descricao("Suporte 24 horas")
                .precoBase(500.0)
                .planoDisponivel(Plano.PREMIUM)
                .duracaoEstimadaMinutos(120)
                .ativo(true)
                .disponivel(true)
                .empresa(empresa)
                .build();

        servicoExclusivo = Servico.builder()
                .nome("Visita Prioritária")
                .tipo(TipoServico.MARCENARIA)
                .nivelUrgencia(NivelUrgencia.URGENTE)
                .descricao("Visita com atendimento prioritário")
                .precoBase(800.0)
                .planoDisponivel(Plano.PREMIUM)
                .duracaoEstimadaMinutos(90)
                .ativo(true)
                .disponivel(true)
                .empresa(empresa)
                .build();

        servicoRepository.saveAll(Arrays.asList(servicoBasico, servicoPremium, servicoExclusivo));
    }

    @Test
    @DisplayName("Deve listar catálogo com serviços básicos para cliente com plano básico")
    public void deveListarCatalogoPlanoBsicoParaClienteBasico() throws Exception {
        FiltrosCatalogoRequestDTO filtros = new FiltrosCatalogoRequestDTO();

        driver.perform(post(URI_CATALOGO + "/" + clienteBasico.getId())
                .param("codigo", "basico123")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(filtros)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nome", is("Limpeza Básica")))
                .andExpect(jsonPath("$[0].contratable", is(true)));
    }

    @Test
    @DisplayName("Deve listar catálogo com serviços básicos e premium para cliente premium")
    public void deveListarCatalogoPlanoPremiumParaClientePremium() throws Exception {
        FiltrosCatalogoRequestDTO filtros = new FiltrosCatalogoRequestDTO();

        driver.perform(post(URI_CATALOGO + "/" + clientePremium.getId())
                .param("codigo", "premium456")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(filtros)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[?(@.nome == 'Limpeza Básica')].contratable", hasItem(true)))
                .andExpect(jsonPath("$[?(@.nome == 'Atendimento 24h')].contratable", hasItem(true)))
                .andExpect(jsonPath("$[?(@.nome == 'Visita Prioritária')].contratable", hasItem(true)));
    }

    @Test
    @DisplayName("Deve impedir cliente básico de contratar serviço premium")
    public void deveImpedirClienteBasicoDeContratarServicoPremium() throws Exception {
        FiltrosCatalogoRequestDTO filtros = new FiltrosCatalogoRequestDTO();

        driver.perform(post(URI_CATALOGO + "/" + clienteBasico.getId())
                .param("codigo", "basico123")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(filtros)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.nome == 'Atendimento 24h')].contratable", not(hasItem(true))));
    }

    @Test
    @DisplayName("Deve filtrar serviços por tipo")
    public void devefiltrarServicoPorTipo() throws Exception {
        FiltrosCatalogoRequestDTO filtros = FiltrosCatalogoRequestDTO.builder()
                .tipoServico(TipoServico.LIMPEZA)
                .build();

        driver.perform(post(URI_CATALOGO + "/" + clientePremium.getId())
                .param("codigo", "premium456")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(filtros)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nome", is("Limpeza Básica")));
    }

    @Test
    @DisplayName("Deve filtrar serviços por nível de urgência")
    public void testFiltrarServicoPorNivelUrgencia() throws Exception {
        FiltrosCatalogoRequestDTO filtros = new FiltrosCatalogoRequestDTO();
        filtros.setNivelUrgencia(NivelUrgencia.URGENTE);

        driver.perform(post(URI_CATALOGO + "/" + clientePremium.getId())
                .param("codigo", "premium456")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(filtros)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    @DisplayName("Deve filtrar serviços por faixa de preço")
    public void testFiltrarServicoPorFaixaPreco() throws Exception {
        FiltrosCatalogoRequestDTO filtros = new FiltrosCatalogoRequestDTO();
        filtros.setPrecoMinimo(300.0);
        filtros.setPrecoMaximo(700.0);

        driver.perform(post(URI_CATALOGO + "/" + clientePremium.getId())
                .param("codigo", "premium456")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(filtros)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nome", is("Atendimento 24h")));
    }

    @Test
    @DisplayName("Deve filtrar serviços por empresa")
    public void testFiltrarServicoPorEmpresa() throws Exception {
        FiltrosCatalogoRequestDTO filtros = new FiltrosCatalogoRequestDTO();
        filtros.setEmpresaNome("XYZ");

        driver.perform(post(URI_CATALOGO + "/" + clientePremium.getId())
                .param("codigo", "premium456")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(filtros)))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)));
    }

    @Test
    @DisplayName("Deve rejeitar requisição com código de acesso inválido")
    public void deveRejectarRequisicaoComCodigoInvalido() throws Exception {
        FiltrosCatalogoRequestDTO filtros = new FiltrosCatalogoRequestDTO();

        driver.perform(post(URI_CATALOGO + "/" + clienteBasico.getId())
                .param("codigo", "codigoErrado")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(filtros)))
                .andDo(print())
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Deve retornar 400 para cliente não existente")
    public void deveRetornar400ParaClienteNaoExistente() throws Exception {
        FiltrosCatalogoRequestDTO filtros = new FiltrosCatalogoRequestDTO();

        driver.perform(post(URI_CATALOGO + "/99999")
                .param("codigo", "basico123")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(filtros)))
                .andDo(print())
                .andExpect(status().isNotFound());
    }
}
