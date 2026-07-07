package com.ufcg.psoft.commerce.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ufcg.psoft.commerce.dto.EmpresaCreateDTO;
import com.ufcg.psoft.commerce.model.EmpresaPrestadora;
import com.ufcg.psoft.commerce.repository.EmpresaPrestadoraRepository;

import jakarta.transaction.Transactional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class EmpresaPrestadoraControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private EmpresaPrestadoraRepository empresaRepository;

    @BeforeEach
    void setup() {
        empresaRepository.deleteAll();
    }

    @Test
    void criarEmpresaComSucesso() throws Exception {
        EmpresaCreateDTO dto = EmpresaCreateDTO.builder()
                .nomeFantasia("Empresa Teste")
                .cnpj("12345678000199")
                .codigoAcesso("123456")
                .build();

        mockMvc.perform(post("/empresas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nomeFantasia").value("Empresa Teste"))
                .andExpect(jsonPath("$.cnpj").value("12345678000199"));
    }

    @Test
    void alterarEmpresaComCodigoIncorretoDeveFalhar() throws Exception {
        EmpresaPrestadora empresa = empresaRepository.save(
                EmpresaPrestadora.builder()
                        .nomeFantasia("Original")
                        .cnpj("11111111000111")
                        .codigoAcesso("999999")
                        .build()
        );

        EmpresaCreateDTO dto = EmpresaCreateDTO.builder()
                .nomeFantasia("Alterada")
                .cnpj("11111111000111")
                .codigoAcesso("000000")
                .build();

        mockMvc.perform(put("/empresas/{id}", empresa.getId())
                        .param("codigoAcesso", "000000")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void removerEmpresaComCodigoCorreto() throws Exception {
        EmpresaPrestadora empresa = empresaRepository.save(
                EmpresaPrestadora.builder()
                        .nomeFantasia("Remover")
                        .cnpj("22222222000122")
                        .codigoAcesso("123456")
                        .build()
        );

        mockMvc.perform(delete("/empresas/{id}", empresa.getId())
                        .param("codigoAcesso", "123456"))
                .andExpect(status().isNoContent());

        assertTrue(
                empresaRepository.findById(empresa.getId()).isEmpty()
        );
    }

    @Test
    void listarEmpresas() throws Exception {
        empresaRepository.save(
                EmpresaPrestadora.builder()
                        .nomeFantasia("Empresa 1")
                        .cnpj("01010101010101")
                        .codigoAcesso("111911")
                        .build()
        );

        mockMvc.perform(get("/empresas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nomeFantasia").value("Empresa 1"));
    }
}
