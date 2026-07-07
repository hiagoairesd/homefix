package com.ufcg.psoft.commerce.model.chamado.state;

import com.ufcg.psoft.commerce.exception.PagamentoNaoConfirmadoException;
import com.ufcg.psoft.commerce.model.chamado.Chamado;
import com.ufcg.psoft.commerce.model.chamado.StatusDoChamado;

public class ChamadoRecebidoState implements ChamadoState {

    @Override
    public void iniciarAnalise(Chamado chamado) {

        if (!chamado.isPagamentoConfirmado()) {
            throw new PagamentoNaoConfirmadoException();
        }

        chamado.alterarStatus(StatusDoChamado.EM_ANALISE);
    }

    @Override
    public void cancelar(Chamado chamado) {
        chamado.alterarStatus(StatusDoChamado.CANCELADO);
    }
}
