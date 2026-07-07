package com.ufcg.psoft.commerce.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufcg.psoft.commerce.dto.TecnicoCreateDTO;
import com.ufcg.psoft.commerce.dto.TecnicoResponseDTO;
import com.ufcg.psoft.commerce.dto.TecnicoUpdateDTO;
import com.ufcg.psoft.commerce.exception.CodigoDeAcessoInvalidoException;
import com.ufcg.psoft.commerce.model.TipoVeiculo;
import com.ufcg.psoft.commerce.service.tecnico.TecnicoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(TecnicoController.class)
public class TecnicoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TecnicoService tecnicoService;

    @Test
    void recuperarTecnicoComSucesso() throws Exception {
        TecnicoResponseDTO response = TecnicoResponseDTO.builder()
                .id(1L)
                .nomeCompleto("João")
                .especialidade("Elétrica")
                .build();

        when(tecnicoService.recuperar(1L)).thenReturn(response);

        mockMvc.perform(get("/tecnicos/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nomeCompleto").value("João"))
                .andExpect(jsonPath("$.especialidade").value("Elétrica"));
    }

    @Test
    void listarTecnicosComSucesso() throws Exception {
        when(tecnicoService.listar()).thenReturn(List.of(
                TecnicoResponseDTO.builder().id(1L).nomeCompleto("João").build(),
                TecnicoResponseDTO.builder().id(2L).nomeCompleto("Maria").build()
        ));

        mockMvc.perform(get("/tecnicos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void criarTecnicoComSucesso() throws Exception {
        TecnicoCreateDTO dto = TecnicoCreateDTO.builder()
                .nomeCompleto("Carlos")
                .especialidade("Hidráulica")
                .placaVeiculo("ABC-1234")
                .tipoVeiculo(TipoVeiculo.CARRO)
                .corVeiculo("Preto")
                .codigoAcesso("123456")
                .build();

        TecnicoResponseDTO response = TecnicoResponseDTO.builder()
                .id(1L)
                .nomeCompleto("Carlos")
                .build();

        when(tecnicoService.criar(any())).thenReturn(response);

        mockMvc.perform(post("/tecnicos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nomeCompleto").value("Carlos"));
    }

    @Test
    void criarTecnicoComDadosInvalidosDeveFalhar() throws Exception {
        TecnicoCreateDTO dto = new TecnicoCreateDTO();

        mockMvc.perform(post("/tecnicos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void atualizarTecnicoComCodigoCorreto() throws Exception {
        TecnicoUpdateDTO dto = TecnicoUpdateDTO.builder()
                .nomeCompleto("Novo Nome")
                .especialidade("Hidráulica")
                .placaVeiculo("ABC-1234")
                .tipoVeiculo(TipoVeiculo.CARRO)
                .corVeiculo("Preto")
                .build();

        TecnicoResponseDTO response = TecnicoResponseDTO.builder()
                .id(1L)
                .nomeCompleto("Novo Nome")
                .build();

        when(tecnicoService.alterar(eq(1L), eq("123456"), any()))
                .thenReturn(response);

        mockMvc.perform(put("/tecnicos/1")
                        .param("codigoAcesso", "123456")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nomeCompleto").value("Novo Nome"));
    }

    @Test
    void removerTecnicoComCodigoCorreto() throws Exception {
        doNothing().when(tecnicoService).remover(1L, "123456");

        mockMvc.perform(delete("/tecnicos/1")
                        .param("codigoAcesso", "123456"))
                .andExpect(status().isNoContent());
    }

    @Test
    void removerTecnicoComCodigoIncorretoDeveRetornarBadRequest() throws Exception {
        doThrow(new CodigoDeAcessoInvalidoException())
                .when(tecnicoService)
                .remover(1L, "000000");

        mockMvc.perform(delete("/tecnicos/1")
                        .param("codigoAcesso", "000000"))
                .andExpect(status().isBadRequest());
    }
}