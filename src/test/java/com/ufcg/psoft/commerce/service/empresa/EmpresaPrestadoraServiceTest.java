package com.ufcg.psoft.commerce.service.empresa;

import com.ufcg.psoft.commerce.dto.EmpresaCreateDTO;
import com.ufcg.psoft.commerce.exception.CodigoDeAcessoInvalidoException;
import com.ufcg.psoft.commerce.model.EmpresaPrestadora;
import com.ufcg.psoft.commerce.repository.EmpresaPrestadoraRepository;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class EmpresaPrestadoraServiceTest {

    @Autowired
    EmpresaPrestadoraService empresaService;

    @Autowired
    EmpresaPrestadoraRepository empresaRepository;

    @Autowired
    ModelMapper modelMapper;

    @Test
    void criarEmpresaComSucesso() {
        EmpresaCreateDTO dto = EmpresaCreateDTO.builder()
                .nomeFantasia("Empresa Teste")
                .cnpj("12345678000199")
                .codigoAcesso("123456")
                .build();

        var response = empresaService.criar(dto);

        assertNotNull(response.getId());
        assertEquals("Empresa Teste", response.getNomeFantasia());
    }

    @Test
    void alterarEmpresaComCodigoCorreto() {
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
                .codigoAcesso("999999")
                .build();

        var response = empresaService.alterar(
                empresa.getId(),
                "999999",
                dto
        );

        assertEquals("Alterada", response.getNomeFantasia());
    }

    @Test
    void alterarEmpresaComCodigoIncorretoDeveFalhar() {
        EmpresaPrestadora empresa = empresaRepository.save(
                EmpresaPrestadora.builder()
                        .nomeFantasia("Teste")
                        .cnpj("22222222000122")
                        .codigoAcesso("123456")
                        .build()
        );

        EmpresaCreateDTO dto = EmpresaCreateDTO.builder()
                .nomeFantasia("Nova")
                .cnpj("22222222000122")
                .codigoAcesso("000000")
                .build();

        assertThrows(
                CodigoDeAcessoInvalidoException.class,
                () -> empresaService.alterar(
                        empresa.getId(),
                        "000000",
                        dto
                )
        );
    }

    @Test
    void removerEmpresaComCodigoCorreto() {
        EmpresaPrestadora empresa = empresaRepository.save(
                EmpresaPrestadora.builder()
                        .nomeFantasia("Remover")
                        .cnpj("33333333000133")
                        .codigoAcesso("555555")
                        .build()
        );

        empresaService.remover(empresa.getId(), "555555");

        assertTrue(empresaRepository.findById(empresa.getId()).isEmpty());
    }

    @Test
    void removerEmpresaComCodigoIncorretoDeveFalhar() {
        EmpresaPrestadora empresa = empresaRepository.save(
                EmpresaPrestadora.builder()
                        .nomeFantasia("Erro")
                        .cnpj("44444444000144")
                        .codigoAcesso("888888")
                        .build()
        );

        assertThrows(
                CodigoDeAcessoInvalidoException.class,
                () -> empresaService.remover(empresa.getId(), "000000")
        );
    }
}
