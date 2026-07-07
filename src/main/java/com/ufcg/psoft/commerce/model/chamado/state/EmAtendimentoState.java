package com.ufcg.psoft.commerce.model.chamado.state;

import com.ufcg.psoft.commerce.model.chamado.Chamado;
import com.ufcg.psoft.commerce.model.chamado.StatusDoChamado;

public class EmAtendimentoState implements ChamadoState {

    @Override
    public void concluir(Chamado chamado) {
        chamado.alterarStatus(StatusDoChamado.CONCLUIDO);
    }
}