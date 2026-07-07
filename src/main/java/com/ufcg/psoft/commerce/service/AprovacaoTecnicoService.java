package com.ufcg.psoft.commerce.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ufcg.psoft.commerce.dto.AprovacaoTecnicoRequestDTO;
import com.ufcg.psoft.commerce.exception.CodigoDeAcessoInvalidoException;
import com.ufcg.psoft.commerce.exception.TecnicoNaoExisteException;
import com.ufcg.psoft.commerce.model.AprovacaoTecnico;
import com.ufcg.psoft.commerce.model.EmpresaPrestadora;
import com.ufcg.psoft.commerce.model.Tecnico;
import com.ufcg.psoft.commerce.repository.AprovacaoTecnicoRepository;
import com.ufcg.psoft.commerce.repository.EmpresaPrestadoraRepository;
import com.ufcg.psoft.commerce.repository.TecnicoRepository;

@Service
public class AprovacaoTecnicoService {

    @Autowired
    private EmpresaPrestadoraRepository empresaRepository;

    @Autowired
    private TecnicoRepository tecnicoRepository;

    @Autowired
    private AprovacaoTecnicoRepository aprovacaoRepository;

    public void aprovarOuRejeitar(AprovacaoTecnicoRequestDTO dto) {

        // busca empresa pelo código de acesso
        EmpresaPrestadora empresa = empresaRepository.findAll()
            .stream()
            .filter(e -> e.getCodigoAcesso().equals(dto.getCodigoAcessoEmpresa()))
            .findFirst()
            .orElseThrow(CodigoDeAcessoInvalidoException::new);

        // busca técnico
        Tecnico tecnico = tecnicoRepository.findById(dto.getTecnicoId())
            .orElseThrow(TecnicoNaoExisteException::new);

        // busca aprovação existente ou cria
        AprovacaoTecnico aprovacao = aprovacaoRepository
            .findByEmpresaAndTecnico(empresa, tecnico)
            .orElse(new AprovacaoTecnico());

        aprovacao.setEmpresa(empresa);
        aprovacao.setTecnico(tecnico);
        aprovacao.setStatus(dto.getStatus());

        aprovacaoRepository.save(aprovacao);
    }
}
