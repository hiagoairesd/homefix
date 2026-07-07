package com.ufcg.psoft.commerce.service;

import com.ufcg.psoft.commerce.dto.TecnicoCreateDTO;
import com.ufcg.psoft.commerce.dto.TecnicoResponseDTO;
import com.ufcg.psoft.commerce.dto.TecnicoUpdateDTO;
import com.ufcg.psoft.commerce.exception.CodigoDeAcessoInvalidoException;
import com.ufcg.psoft.commerce.model.Tecnico;
import com.ufcg.psoft.commerce.model.TipoVeiculo;
import com.ufcg.psoft.commerce.repository.TecnicoRepository;
import com.ufcg.psoft.commerce.service.tecnico.TecnicoService;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class TecnicoServiceTest {

    @Autowired
    TecnicoService tecnicoService;

    @Autowired
    TecnicoRepository tecnicoRepository;

    @Test
    void criarTecnicoComSucesso() {
        TecnicoCreateDTO dto = TecnicoCreateDTO.builder()
                .nomeCompleto("João da Silva")
                .especialidade("Elétrica")
                .placaVeiculo("ABC-1234")
                .tipoVeiculo(TipoVeiculo.CARRO)
                .corVeiculo("Branco")
                .codigoAcesso("123456")
                .build();

        TecnicoResponseDTO response = tecnicoService.criar(dto);

        assertNotNull(response.getId());
        assertEquals("João da Silva", response.getNomeCompleto());
        assertEquals("Elétrica", response.getEspecialidade());
    }

    @Test
    void alterarTecnicoComCodigoCorreto() {
        Tecnico tecnico = tecnicoRepository.save(
                Tecnico.builder()
                        .nomeCompleto("Original")
                        .especialidade("Hidráulica")
                        .placaVeiculo("DEF-5678")
                        .tipoVeiculo(TipoVeiculo.MOTO)
                        .corVeiculo("Preta")
                        .codigoAcesso("999999")
                        .build()
        );

        TecnicoUpdateDTO dto = TecnicoUpdateDTO.builder()
                .nomeCompleto("Alterado")
                .especialidade("Elétrica")
                .placaVeiculo("DEF-5678")
                .tipoVeiculo(TipoVeiculo.MOTO)
                .corVeiculo("Vermelha")
                .build();

        TecnicoResponseDTO response = tecnicoService.alterar(
                tecnico.getId(),
                "999999",
                dto
        );

        assertEquals("Alterado", response.getNomeCompleto());
        assertEquals("Elétrica", response.getEspecialidade());
    }

    @Test
    void alterarTecnicoComCodigoIncorretoDeveFalhar() {
        Tecnico tecnico = tecnicoRepository.save(
                Tecnico.builder()
                        .nomeCompleto("Teste")
                        .especialidade("Ar-condicionado")
                        .placaVeiculo("GHI-9012")
                        .tipoVeiculo(TipoVeiculo.CARRO)
                        .corVeiculo("Azul")
                        .codigoAcesso("123456")
                        .build()
        );

        TecnicoUpdateDTO dto = TecnicoUpdateDTO.builder()
                .nomeCompleto("Novo")
                .especialidade("Elétrica")
                .placaVeiculo("GHI-9012")
                .tipoVeiculo(TipoVeiculo.CARRO)
                .corVeiculo("Cinza")
                .build();

        assertThrows(
                CodigoDeAcessoInvalidoException.class,
                () -> tecnicoService.alterar(
                        tecnico.getId(),
                        "000000",
                        dto
                )
        );
    }

    @Test
    void removerTecnicoComCodigoCorreto() {
        Tecnico tecnico = tecnicoRepository.save(
                Tecnico.builder()
                        .nomeCompleto("Remover")
                        .especialidade("Rede")
                        .placaVeiculo("JKL-3456")
                        .tipoVeiculo(TipoVeiculo.MOTO)
                        .corVeiculo("Verde")
                        .codigoAcesso("555555")
                        .build()
        );

        tecnicoService.remover(tecnico.getId(), "555555");

        assertTrue(tecnicoRepository.findById(tecnico.getId()).isEmpty());
    }

    @Test
    void removerTecnicoComCodigoIncorretoDeveFalhar() {
        Tecnico tecnico = tecnicoRepository.save(
                Tecnico.builder()
                        .nomeCompleto("Erro")
                        .especialidade("Fibra Óptica")
                        .placaVeiculo("MNO-7890")
                        .tipoVeiculo(TipoVeiculo.CARRO)
                        .corVeiculo("Preto")
                        .codigoAcesso("888888")
                        .build()
        );

        assertThrows(
                CodigoDeAcessoInvalidoException.class,
                () -> tecnicoService.remover(tecnico.getId(), "000000")
        );
    }
}
