package com.ufcg.psoft.commerce.model.chamado.state;

import com.ufcg.psoft.commerce.model.chamado.Chamado;
import com.ufcg.psoft.commerce.model.chamado.StatusDoChamado;

public class EmAnaliseState implements ChamadoState {

    @Override
    public void aguardarTecnico(Chamado chamado) {
        chamado.alterarStatus(StatusDoChamado.AGUARDANDO_TECNICO);
    }

    @Override
    public void cancelar(Chamado chamado) {
        chamado.alterarStatus(StatusDoChamado.CANCELADO);
    }
}
