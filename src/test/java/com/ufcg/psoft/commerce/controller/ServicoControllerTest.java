package com.ufcg.psoft.commerce.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufcg.psoft.commerce.dto.AlterarDisponibilidadeDTO;
import com.ufcg.psoft.commerce.dto.RegistrarInteresseDTO;
import com.ufcg.psoft.commerce.dto.ServicoCreateDTO;
import com.ufcg.psoft.commerce.dto.ServicoResponseDTO;
import com.ufcg.psoft.commerce.dto.ServicoUpdateDTO;
import com.ufcg.psoft.commerce.model.*;
import com.ufcg.psoft.commerce.service.servico.ServicoService;
import com.ufcg.psoft.commerce.exception.ServicoNaoExisteException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ServicoController.class)
class ServicoControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockBean
    ServicoService servicoService;

    @Test
    void deveCriarServico() throws Exception {
        ServicoCreateDTO createDTO = ServicoCreateDTO.builder()
                .nome("Instalação")
                .tipo(TipoServico.ELETRICA)
                .nivelUrgencia(NivelUrgencia.NORMAL)
                .descricao("Desc")
                .precoBase(100.0)
                .planoDisponivel(Plano.BASICO)
                .duracaoEstimadaMinutos(60)
                .empresaId(1L)
                .build();

        ServicoResponseDTO responseDTO = ServicoResponseDTO.builder()
                .id(1L)
                .nome("Instalação")
                .tipo(TipoServico.ELETRICA)
                .nivelUrgencia(NivelUrgencia.NORMAL)
                .descricao("Desc")
                .precoBase(100.0)
                .planoDisponivel(Plano.BASICO)
                .duracaoEstimadaMinutos(60)
                .ativo(true)
                .empresaId(1L)
                .build();

        when(servicoService.criar(createDTO)).thenReturn(responseDTO);

        mockMvc.perform(post("/servicos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Instalação"));
    }

    @Test
    void deveFalharAoCriarServicoInvalido() throws Exception {
        ServicoCreateDTO dto = new ServicoCreateDTO();

        mockMvc.perform(post("/servicos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveListarServicos() throws Exception {
        when(servicoService.listar()).thenReturn(List.of());

        mockMvc.perform(get("/servicos"))
                .andExpect(status().isOk());
    }

    @Test
    void deveRecuperarServicoPorId() throws Exception {
        ServicoResponseDTO responseDTO = ServicoResponseDTO.builder()
                .id(1L)
                .nome("Instalação")
                .tipo(TipoServico.ELETRICA)
                .nivelUrgencia(NivelUrgencia.NORMAL)
                .descricao("Desc")
                .precoBase(100.0)
                .planoDisponivel(Plano.BASICO)
                .duracaoEstimadaMinutos(60)
                .ativo(true)
                .empresaId(1L)
                .build();

        when(servicoService.recuperar(1L)).thenReturn(responseDTO);

        mockMvc.perform(get("/servicos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L));
    }

    @Test
    void deveFalharAoRecuperarServicoInvalido() throws Exception {
        when(servicoService.recuperar(eq(99L)))
                .thenThrow(new ServicoNaoExisteException());

        mockMvc.perform(get("/servicos/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveAtualizarServico() throws Exception {
        ServicoUpdateDTO updateDTO = ServicoUpdateDTO.builder()
                .nome("Novo")
                .tipo(TipoServico.PINTURA)
                .nivelUrgencia(NivelUrgencia.URGENTE)
                .descricao("Atualizado")
                .precoBase(200.0)
                .planoDisponivel(Plano.PREMIUM)
                .duracaoEstimadaMinutos(120)
                .build();

        ServicoResponseDTO responseDTO = ServicoResponseDTO.builder()
                .id(1L)
                .nome("Novo")
                .tipo(TipoServico.PINTURA)
                .nivelUrgencia(NivelUrgencia.URGENTE)
                .descricao("Atualizado")
                .precoBase(200.0)
                .planoDisponivel(Plano.PREMIUM)
                .duracaoEstimadaMinutos(120)
                .ativo(true)
                .empresaId(1L)
                .build();

        when(servicoService.alterar(1L, updateDTO)).thenReturn(responseDTO);

        mockMvc.perform(put("/servicos/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Novo"));
    }

    @Test
    void deveFalharAoAtualizarServicoInexistente() throws Exception {
        ServicoUpdateDTO dto = ServicoUpdateDTO.builder()
                .nome("Teste")
                .tipo(TipoServico.PINTURA)
                .nivelUrgencia(NivelUrgencia.NORMAL)
                .descricao("Desc")
                .precoBase(100.0)
                .planoDisponivel(Plano.BASICO)
                .duracaoEstimadaMinutos(60)
                .build();

        when(servicoService.alterar(eq(99L), any(ServicoUpdateDTO.class)))
                .thenThrow(new ServicoNaoExisteException());

        mockMvc.perform(put("/servicos/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveRemoverServico() throws Exception {
        doNothing().when(servicoService).remover(1L);

        mockMvc.perform(delete("/servicos/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Deve alterar disponibilidade")
    void deveAlterarDisponibilidade() throws Exception {
        AlterarDisponibilidadeDTO dto = AlterarDisponibilidadeDTO.builder()
                .disponivel(true)
                .codigoAcessoEmpresa("123456")
                .build();

        ServicoResponseDTO response = ServicoResponseDTO.builder()
                .id(1L)
                .disponivel(true)
                .statusDisponibilidade("DISPONÍVEL")
                .build();

        when(servicoService.alterarDisponibilidade(eq(1L), any(AlterarDisponibilidadeDTO.class)))
                .thenReturn(response);

        mockMvc.perform(patch("/servicos/1/disponibilidade")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.statusDisponibilidade").value("DISPONÍVEL"));
    }

    @Test
    @DisplayName("Deve registrar interesse em serviço indisponível")
    void deveRegistrarInteresse() throws Exception {
        RegistrarInteresseDTO dto = new RegistrarInteresseDTO(10L, "000111");

        doNothing().when(servicoService).registrarInteresse(eq(1L), any(RegistrarInteresseDTO.class));

        mockMvc.perform(post("/servicos/1/interesse")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Deve falhar ao registrar interesse em serviço que já está disponível")
    void deveFalharInteresseEmServicoDisponivel() throws Exception {
        RegistrarInteresseDTO dto = new RegistrarInteresseDTO(10L, "000111");

        doThrow(new com.ufcg.psoft.commerce.exception.ServicoDisponivelException()).when(servicoService).registrarInteresse(any(), any());

        mockMvc.perform(post("/servicos/1/interesse").contentType(MediaType.APPLICATION_JSON).content(objectMapper.writeValueAsString(dto))).andExpect(status().isBadRequest()); 
    }

    @Test
    @DisplayName("Deve falhar ao alterar disponibilidade com código de acesso inválido")
    void deveFalharComCodigoAcessoInvalido() throws Exception {
        AlterarDisponibilidadeDTO dto = new AlterarDisponibilidadeDTO(true, "ERRADO");

        when(servicoService.alterarDisponibilidade(any(), any()))
                .thenThrow(new com.ufcg.psoft.commerce.exception.CodigoDeAcessoInvalidoException());

        mockMvc.perform(patch("/servicos/1/disponibilidade")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }
}
