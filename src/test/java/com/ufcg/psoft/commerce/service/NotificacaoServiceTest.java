package com.ufcg.psoft.commerce.service;

import com.ufcg.psoft.commerce.dto.AlterarDisponibilidadeDTO;
import com.ufcg.psoft.commerce.dto.RegistrarInteresseDTO;
import com.ufcg.psoft.commerce.model.*;
import com.ufcg.psoft.commerce.repository.ClienteRepository;
import com.ufcg.psoft.commerce.repository.EmpresaPrestadoraRepository;
import com.ufcg.psoft.commerce.repository.ServicoRepository;
import com.ufcg.psoft.commerce.service.servico.ServicoService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class NotificacaoServiceTest {

    @Autowired
    private ServicoService servicoService;

    @Autowired
    private ServicoRepository servicoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private EmpresaPrestadoraRepository empresaRepository;

    private Cliente cliente;
    private Servico servico;
    private EmpresaPrestadora empresa;

    @BeforeEach
    void setup() {

        empresa = EmpresaPrestadora.builder()
                .nomeFantasia("Empresa Teste")
                .cnpj("12345678000199")
                .codigoAcesso("654321")
                .build();
        empresa = empresaRepository.save(empresa);

        cliente = Cliente.builder()
                .nome("Cliente Teste")
                .endereco("Rua Teste")
                .codigo("123456")
                .plano(Plano.BASICO)
                .build();
        cliente = clienteRepository.save(cliente);

        servico = Servico.builder()
                .nome("Servico Teste")
                .tipo(TipoServico.ELETRICA)
                .nivelUrgencia(NivelUrgencia.NORMAL)
                .descricao("Descricao teste")
                .precoBase(100.0)
                .planoDisponivel(Plano.BASICO)
                .duracaoEstimadaMinutos(60)
                .ativo(true)
                .disponivel(false)
                .empresa(empresa)
                .build();

        servico = servicoRepository.save(servico);
    }

    @Test
    void registrarInteresseComServicoIndisponivel() {

        RegistrarInteresseDTO dto =
                new RegistrarInteresseDTO(cliente.getId(), "123456");

        servicoService.registrarInteresse(servico.getId(), dto);

        Servico atualizado = servicoRepository.findById(servico.getId()).get();

        assertTrue(atualizado.getClientesInteressados().contains(cliente));
    }

    @Test
    void registrarInteresseServicoDisponivelDeveFalhar() {

        servico.setDisponivel(true);
        servicoRepository.save(servico);

        RegistrarInteresseDTO dto =
                new RegistrarInteresseDTO(cliente.getId(), "123456");

        assertThrows(RuntimeException.class, () ->
                servicoService.registrarInteresse(servico.getId(), dto)
        );
    }

    @Test
    void alterarDisponibilidadeComCodigoCorreto() {

        AlterarDisponibilidadeDTO dto =
                new AlterarDisponibilidadeDTO(true, "654321");

        servicoService.alterarDisponibilidade(servico.getId(), dto);

        Servico atualizado = servicoRepository.findById(servico.getId()).get();

        assertTrue(atualizado.getDisponivel());
    }

    @Test
    void alterarDisponibilidadeComCodigoIncorretoDeveFalhar() {

        AlterarDisponibilidadeDTO dto =
                new AlterarDisponibilidadeDTO(true, "000000");

        assertThrows(RuntimeException.class, () ->
                servicoService.alterarDisponibilidade(servico.getId(), dto)
        );
    }

    @Test
    void voltarParaDisponivelLimpaListaInteressados() {

        RegistrarInteresseDTO dtoInteresse =
                new RegistrarInteresseDTO(cliente.getId(), "123456");

        servicoService.registrarInteresse(servico.getId(), dtoInteresse);

        AlterarDisponibilidadeDTO dtoDisponibilidade =
                new AlterarDisponibilidadeDTO(true, "654321");

        servicoService.alterarDisponibilidade(servico.getId(), dtoDisponibilidade);

        Servico atualizado = servicoRepository.findById(servico.getId()).get();

        assertTrue(atualizado.getDisponivel());
        assertTrue(atualizado.getClientesInteressados().isEmpty());
    }
}