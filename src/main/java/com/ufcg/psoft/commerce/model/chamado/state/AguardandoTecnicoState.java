package com.ufcg.psoft.commerce.model.chamado.state;

import com.ufcg.psoft.commerce.model.chamado.Chamado;
import com.ufcg.psoft.commerce.model.chamado.StatusDoChamado;

public class AguardandoTecnicoState implements ChamadoState {

    @Override
    public void iniciarAtendimento(Chamado chamado) {
        chamado.alterarStatus(StatusDoChamado.EM_ATENDIMENTO);
    }

    @Override
    public void cancelar(Chamado chamado) {
        chamado.alterarStatus(StatusDoChamado.CANCELADO);
    }
}
