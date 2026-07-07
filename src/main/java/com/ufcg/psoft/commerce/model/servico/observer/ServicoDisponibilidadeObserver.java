package com.ufcg.psoft.commerce.model.servico.observer;

import com.ufcg.psoft.commerce.model.Servico;

public interface ServicoDisponibilidadeObserver {
    void notificarDisponibilidade(Servico servico);
}