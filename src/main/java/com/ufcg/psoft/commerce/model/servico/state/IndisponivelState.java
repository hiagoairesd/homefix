package com.ufcg.psoft.commerce.model.servico.state;

import com.ufcg.psoft.commerce.exception.ServicoIndisponivelException;
import com.ufcg.psoft.commerce.model.Servico;

public class IndisponivelState implements ServicoDisponibilidadeState {
    @Override
    public void contratar(Servico servico) {
        throw new ServicoIndisponivelException(servico.getNome());
    }
}