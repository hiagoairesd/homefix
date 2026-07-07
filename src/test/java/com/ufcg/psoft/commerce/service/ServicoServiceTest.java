package com.ufcg.psoft.commerce.service;

import com.ufcg.psoft.commerce.dto.ServicoCreateDTO;
import com.ufcg.psoft.commerce.dto.ServicoUpdateDTO;
import com.ufcg.psoft.commerce.exception.EmpresaNaoExisteException;
import com.ufcg.psoft.commerce.exception.ServicoNaoExisteException;
import com.ufcg.psoft.commerce.model.*;
import com.ufcg.psoft.commerce.repository.EmpresaPrestadoraRepository;
import com.ufcg.psoft.commerce.repository.ServicoRepository;
import com.ufcg.psoft.commerce.service.servico.ServicoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class ServicoServiceTest {

    @Autowired
    ServicoService servicoService;

    @Autowired
    EmpresaPrestadoraRepository empresaRepository;

    @Autowired
    ServicoRepository servicoRepository;

    @BeforeEach
    void limparBanco() {
        servicoRepository.deleteAll();
        empresaRepository.deleteAll();
    }

    @Test
    void criarServicoComSucesso() {
        EmpresaPrestadora empresa = empresaRepository.save(
                EmpresaPrestadora.builder()
                        .nomeFantasia("Empresa Teste")
                        .cnpj("12345678000199")
                        .codigoAcesso("123456")
                        .build()
        );

        ServicoCreateDTO dto = ServicoCreateDTO.builder()
                .nome("Instalação Elétrica")
                .tipo(TipoServico.ELETRICA)
                .nivelUrgencia(NivelUrgencia.NORMAL)
                .descricao("Instalação residencial")
                .precoBase(150.0)
                .planoDisponivel(Plano.BASICO)
                .duracaoEstimadaMinutos(90)
                .empresaId(empresa.getId())
                .build();

        var response = servicoService.criar(dto);

        assertNotNull(response.getId());
        assertTrue(response.getAtivo());
        assertTrue(response.getDisponivel());
        assertEquals(empresa.getId(), response.getEmpresaId());
    }

    @Test
    void criarServicoComEmpresaInexistenteDeveFalhar() {
        ServicoCreateDTO dto = ServicoCreateDTO.builder()
                .nome("Teste")
                .tipo(TipoServico.PINTURA)
                .nivelUrgencia(NivelUrgencia.NORMAL)
                .descricao("Teste")
                .precoBase(100.0)
                .planoDisponivel(Plano.BASICO)
                .duracaoEstimadaMinutos(60)
                .empresaId(999L)
                .build();

        assertThrows(EmpresaNaoExisteException.class,
                () -> servicoService.criar(dto));
    }

    @Test
    void listarServicosComSucesso() {
        EmpresaPrestadora empresa = empresaRepository.save(
                EmpresaPrestadora.builder()
                        .nomeFantasia("Empresa Listar")
                        .cnpj("42345678000109")
                        .codigoAcesso("423446")
                        .build()
        );

        servicoRepository.save(
                Servico.builder()
                        .nome("Servico 1")
                        .tipo(TipoServico.ELETRICA)
                        .nivelUrgencia(NivelUrgencia.NORMAL)
                        .descricao("Desc 1")
                        .precoBase(100.0)
                        .planoDisponivel(Plano.BASICO)
                        .duracaoEstimadaMinutos(60)
                        .ativo(true)
                        .disponivel(true)
                        .empresa(empresa)
                        .build()
        );

        servicoRepository.save(
                Servico.builder()
                        .nome("Servico 2")
                        .tipo(TipoServico.PINTURA)
                        .nivelUrgencia(NivelUrgencia.URGENTE)
                        .descricao("Desc 2")
                        .precoBase(200.0)
                        .planoDisponivel(Plano.PREMIUM)
                        .duracaoEstimadaMinutos(120)
                        .ativo(true)
                        .disponivel(false)
                        .empresa(empresa)
                        .build()
        );

        var servicos = servicoService.listar();

        assertNotNull(servicos);
        assertEquals(2, servicos.size());
    }

    @Test
    void recuperarServicoComSucesso() {
        EmpresaPrestadora empresa = empresaRepository.save(
                EmpresaPrestadora.builder()
                        .nomeFantasia("Empresa Recuperar")
                        .cnpj("32345678000109")
                        .codigoAcesso("323446")
                        .build()
        );

        Servico servico = servicoRepository.save(
                Servico.builder()
                        .nome("Servico Recuperar")
                        .tipo(TipoServico.ELETRICA)
                        .nivelUrgencia(NivelUrgencia.NORMAL)
                        .descricao("Desc")
                        .precoBase(120.0)
                        .planoDisponivel(Plano.BASICO)
                        .duracaoEstimadaMinutos(60)
                        .ativo(true)
                        .disponivel(true)
                        .empresa(empresa)
                        .build()
        );

        var response = servicoService.recuperar(servico.getId());

        assertNotNull(response);
        assertEquals(servico.getId(), response.getId());
    }

    @Test
    void atualizarServicoComSucesso() {
        EmpresaPrestadora empresa = empresaRepository.save(
                EmpresaPrestadora.builder()
                        .nomeFantasia("Empresa Teste 2")
                        .cnpj("12345678000109")
                        .codigoAcesso("123446")
                        .build()
        );

        var servico = servicoRepository.save(
                Servico.builder()
                        .nome("Antigo")
                        .tipo(TipoServico.LIMPEZA)
                        .nivelUrgencia(NivelUrgencia.NORMAL)
                        .descricao("Desc")
                        .precoBase(80.0)
                        .planoDisponivel(Plano.BASICO)
                        .duracaoEstimadaMinutos(40)
                        .ativo(true)
                        .disponivel(true)
                        .empresa(empresa)
                        .build()
        );

        ServicoUpdateDTO dto = ServicoUpdateDTO.builder()
                .nome("Novo Nome")
                .tipo(TipoServico.PINTURA)
                .nivelUrgencia(NivelUrgencia.URGENTE)
                .descricao("Atualizado")
                .precoBase(200.0)
                .planoDisponivel(Plano.PREMIUM)
                .duracaoEstimadaMinutos(120)
                .build();

        var response = servicoService.alterar(servico.getId(), dto);

        assertEquals("Novo Nome", response.getNome());
        assertEquals(TipoServico.PINTURA, response.getTipo());
    }

    @Test
    void removerServicoComSucesso() {
        EmpresaPrestadora empresa = empresaRepository.save(
                EmpresaPrestadora.builder()
                        .nomeFantasia("Empresa Teste 3")
                        .cnpj("22345678000109")
                        .codigoAcesso("223446")
                        .build()
        );

        var servico = servicoRepository.save(
                Servico.builder()
                        .nome("Remover")
                        .tipo(TipoServico.LIMPEZA)
                        .nivelUrgencia(NivelUrgencia.NORMAL)
                        .descricao("Desc")
                        .precoBase(80.0)
                        .planoDisponivel(Plano.BASICO)
                        .duracaoEstimadaMinutos(40)
                        .ativo(true)
                        .disponivel(true)
                        .empresa(empresa)
                        .build()
        );

        servicoService.remover(servico.getId());

        assertTrue(servicoRepository.findById(servico.getId()).isEmpty());
    }
}