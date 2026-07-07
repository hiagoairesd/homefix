package com.ufcg.psoft.commerce.model.chamado.observer;

import com.ufcg.psoft.commerce.model.chamado.Chamado;

public interface ChamadoObserver {
    void onAtendimentoIniciado(Chamado chamado);
}
