package com.ufcg.psoft.commerce.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufcg.psoft.commerce.dto.*;
import com.ufcg.psoft.commerce.exception.*;
import com.ufcg.psoft.commerce.model.chamado.StatusDoChamado;
import com.ufcg.psoft.commerce.service.chamado.ChamadoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ChamadoController.class)
class ChamadoControllerTest {

    @Autowired
    private MockMvc driver;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private ChamadoService chamadoService;

    @Test
    void quandoCriarChamadoValido() throws Exception {
        ChamadoCreateDTO dto = ChamadoCreateDTO.builder()
                .clienteId(1L)
                .servicoId(1L)
                .codigoCliente("123456")
                .localAtendimento("Rua X")
                .build();

        ChamadoResponseDTO response = ChamadoResponseDTO.builder()
                .id(10L)
                .statusChamado(StatusDoChamado.CHAMADO_RECEBIDO)
                .build();

        when(chamadoService.criar(dto)).thenReturn(response);

        driver.perform(post("/chamados")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10L));
    }

    @Test
    void quandoListarChamados() throws Exception {
        ChamadoResponseDTO chamado = ChamadoResponseDTO.builder()
                .id(1L)
                .statusChamado(StatusDoChamado.EM_ANALISE)
                .build();

        when(chamadoService.listar()).thenReturn(List.of(chamado));

        driver.perform(get("/chamados"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1L));
    }

    @Test
    void quandoIniciarAnalise() throws Exception {
        ChamadoResponseDTO response = ChamadoResponseDTO.builder()
                .id(1L)
                .statusChamado(StatusDoChamado.EM_ANALISE)
                .build();

        when(chamadoService.iniciarAnalise(1L, 1L, "123456"))
                .thenReturn(response);

        driver.perform(post("/chamados/1/iniciar-analise/empresa/1")
                        .param("codigo", "123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusChamado").value("EM_ANALISE"));
    }

    @Test
    void quandoAguardarTecnico() throws Exception {
        ChamadoResponseDTO response = ChamadoResponseDTO.builder()
                .id(1L)
                .statusChamado(StatusDoChamado.AGUARDANDO_TECNICO)
                .build();

        when(chamadoService.aguardarTecnico(1L, 1L, "123456"))
                .thenReturn(response);

        driver.perform(post("/chamados/1/aguardar-tecnico/empresa/1")
                        .param("codigo", "123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusChamado").value("AGUARDANDO_TECNICO"));
    }

    @Test
    void quandoIniciarAtendimento() throws Exception {
        ChamadoResponseDTO response = ChamadoResponseDTO.builder()
                .id(1L)
                .statusChamado(StatusDoChamado.EM_ATENDIMENTO)
                .build();

        when(chamadoService.iniciarAtendimento(1L, 1L, "45123"))
                .thenReturn(response);

        driver.perform(post("/chamados/1/iniciar-atendimento/tecnico/1")
                        .param("codigo", "45123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusChamado").value("EM_ATENDIMENTO"));
    }

    @Test
    void deveRetornarErroQuandoCodigoEmpresaInvalido() throws Exception {
        when(chamadoService.iniciarAtendimento(1L, 1L, "000000"))
                .thenThrow(new CodigoDeAcessoInvalidoException());

        driver.perform(post("/chamados/1/iniciar-atendimento/tecnico/1")
                        .param("codigo", "000000"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRetornarErroQuandoChamadoNaoExiste() throws Exception {
        when(chamadoService.iniciarAtendimento(999L, 1L, "45123"))
                .thenThrow(new ChamadoInexistenteException());

        driver.perform(post("/chamados/999/iniciar-atendimento/tecnico/1")
                        .param("codigo", "45123"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveRetornarRespostaComStatusEmAtendimento() throws Exception {
        ChamadoResponseDTO response = ChamadoResponseDTO.builder()
                .id(1L)
                .statusChamado(StatusDoChamado.EM_ATENDIMENTO)
                .build();

        when(chamadoService.iniciarAtendimento(1L, 1L, "45123"))
                .thenReturn(response);

        driver.perform(post("/chamados/1/iniciar-atendimento/tecnico/1")
                        .param("codigo", "45123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.statusChamado").value("EM_ATENDIMENTO"));
    }

    @Test
    void devePassarParametroCodigoCoretoParaService() throws Exception {
        ChamadoResponseDTO response = ChamadoResponseDTO.builder()
                .id(1L)
                .statusChamado(StatusDoChamado.EM_ATENDIMENTO)
                .build();

        when(chamadoService.iniciarAtendimento(1L, 1L, "45123"))
                .thenReturn(response);

        driver.perform(post("/chamados/1/iniciar-atendimento/tecnico/1")
                        .param("codigo", "45123"))
                .andExpect(status().isOk());

        verify(chamadoService, times(1)).iniciarAtendimento(1L, 1L, "45123");
    }

    @Test
    void deveRetornarErroAoFalharValidacaoDeEmpresa() throws Exception {
        when(chamadoService.iniciarAtendimento(1L, 1L, "000000"))
                .thenThrow(new CodigoDeAcessoInvalidoException());

        driver.perform(post("/chamados/1/iniciar-atendimento/tecnico/1")
                        .param("codigo", "000000"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRetornarIdChamadoNaResposta() throws Exception {
        ChamadoResponseDTO response = ChamadoResponseDTO.builder()
                .id(42L)
                .statusChamado(StatusDoChamado.EM_ATENDIMENTO)
                .build();

        when(chamadoService.iniciarAtendimento(42L, 1L, "45123"))
                .thenReturn(response);

        driver.perform(post("/chamados/42/iniciar-atendimento/tecnico/1")
                        .param("codigo", "45123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(42L));
    }

    @Test
    void quandoConcluirChamado() throws Exception {
        ChamadoResponseDTO response = ChamadoResponseDTO.builder()
                .id(1L)
                .statusChamado(StatusDoChamado.CONCLUIDO)
                .build();

        when(chamadoService.concluir(1L, 1L, "123456"))
                .thenReturn(response);

        driver.perform(post("/chamados/1/concluir/tecnico/1")
                        .param("codigo", "123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusChamado").value("CONCLUIDO"));
    }

    @Test
    void quandoCancelarComoCliente() throws Exception {
        ChamadoResponseDTO response = ChamadoResponseDTO.builder()
                .id(1L)
                .statusChamado(StatusDoChamado.CANCELADO)
                .build();

        when(chamadoService.cancelarComoCliente(1L, 1L, "123456"))
                .thenReturn(response);

        driver.perform(post("/chamados/1/cancelar/cliente/1")
                        .param("codigo", "123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusChamado").value("CANCELADO"));
    }

    @Test
    void quandoCancelarComoEmpresa() throws Exception {
        ChamadoResponseDTO response = ChamadoResponseDTO.builder()
                .id(1L)
                .statusChamado(StatusDoChamado.CANCELADO)
                .build();

        when(chamadoService.cancelarComoEmpresa(1L, 1L, "123456"))
                .thenReturn(response);

        driver.perform(post("/chamados/1/cancelar/empresa/1")
                        .param("codigo", "123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusChamado").value("CANCELADO"));
    }

    @Test
    void deveRetornarBadRequestQuandoOperacaoInvalida() throws Exception {
        when(chamadoService.concluir(1L, 1L, "123456"))
                .thenThrow(new OperacaoInvalidaException());

        driver.perform(post("/chamados/1/concluir/tecnico/1")
                        .param("codigo", "123456"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRetornarNotFoundQuandoChamadoNaoExisteAoCancelar() throws Exception {
        when(chamadoService.cancelarComoCliente(999L, 1L, "123456"))
                .thenThrow(new ChamadoInexistenteException());

        driver.perform(post("/chamados/999/cancelar/cliente/1")
                        .param("codigo", "123456"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveRetornarBadRequestQuandoCodigoClienteInvalidoAoCancelar() throws Exception {
        when(chamadoService.cancelarComoCliente(1L, 1L, "000000"))
                .thenThrow(new CodigoDeAcessoInvalidoException());

        driver.perform(post("/chamados/1/cancelar/cliente/1")
                        .param("codigo", "000000"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRetornarBadRequestQuandoConcluirEmEstadoInvalido() throws Exception {
        when(chamadoService.concluir(1L, 1L, "45123"))
                .thenThrow(new OperacaoInvalidaException());

        driver.perform(post("/chamados/1/concluir/tecnico/1")
                        .param("codigo", "45123"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRetornarStatusOkAoIniciarAnaliseComSucesso() throws Exception {
        ChamadoResponseDTO response = ChamadoResponseDTO.builder()
                .id(10L)
                .statusChamado(StatusDoChamado.EM_ANALISE)
                .build();

        when(chamadoService.iniciarAnalise(10L, 5L, "emp123"))
                .thenReturn(response);

        driver.perform(post("/chamados/10/iniciar-analise/empresa/5")
                        .param("codigo", "emp123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.statusChamado").value("EM_ANALISE"));

        verify(chamadoService, times(1)).iniciarAnalise(10L, 5L, "emp123");
    }

    @Test
    void deveRetornarStatusOkAoAguardarTecnicoComSucesso() throws Exception {
        ChamadoResponseDTO response = ChamadoResponseDTO.builder()
                .id(15L)
                .statusChamado(StatusDoChamado.AGUARDANDO_TECNICO)
                .build();

        when(chamadoService.aguardarTecnico(15L, 3L, "emp456"))
                .thenReturn(response);

        driver.perform(post("/chamados/15/aguardar-tecnico/empresa/3")
                        .param("codigo", "emp456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(15))
                .andExpect(jsonPath("$.statusChamado").value("AGUARDANDO_TECNICO"));

        verify(chamadoService, times(1)).aguardarTecnico(15L, 3L, "emp456");
    }

    @Test
    void deveValidarParametroCodigoNaoNulo() throws Exception {
        driver.perform(post("/chamados/1/iniciar-atendimento/tecnico/1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRetornarListaVaziaQuandoNaoHaChamados() throws Exception {
        when(chamadoService.listar()).thenReturn(List.of());

        driver.perform(get("/chamados"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void deveRetornarListaComMultiplosChamados() throws Exception {
        ChamadoResponseDTO chamado1 = ChamadoResponseDTO.builder()
                .id(1L)
                .statusChamado(StatusDoChamado.EM_ANALISE)
                .build();

        ChamadoResponseDTO chamado2 = ChamadoResponseDTO.builder()
                .id(2L)
                .statusChamado(StatusDoChamado.EM_ATENDIMENTO)
                .build();

        when(chamadoService.listar()).thenReturn(List.of(chamado1, chamado2));

        driver.perform(get("/chamados"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].id").value(2));
    }

    @Test
    void deveChamarServiceComParametrosCorretos() throws Exception {
        ChamadoResponseDTO response = ChamadoResponseDTO.builder()
                .id(10L)
                .statusChamado(StatusDoChamado.EM_ATENDIMENTO)
                .build();

        when(chamadoService.iniciarAtendimento(10L, 5L, "tech789"))
                .thenReturn(response);

        driver.perform(post("/chamados/10/iniciar-atendimento/tecnico/5")
                        .param("codigo", "tech789"))
                .andExpect(status().isOk());

        verify(chamadoService).iniciarAtendimento(10L, 5L, "tech789");
        verifyNoMoreInteractions(chamadoService);
    }

    @Test
    void deveRetornarBadRequestQuandoEmpresaNaoAutorizadaIniciarAnalise() throws Exception {
        when(chamadoService.iniciarAnalise(1L, 1L, "wrong"))
                .thenThrow(new CodigoDeAcessoInvalidoException());

        driver.perform(post("/chamados/1/iniciar-analise/empresa/1")
                        .param("codigo", "wrong"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRetornarBadRequestQuandoEmpresaNaoAutorizadaAguardarTecnico() throws Exception {
        when(chamadoService.aguardarTecnico(1L, 1L, "wrong"))
                .thenThrow(new CodigoDeAcessoInvalidoException());

        driver.perform(post("/chamados/1/aguardar-tecnico/empresa/1")
                        .param("codigo", "wrong"))
                .andExpect(status().isBadRequest());
    }
}