package com.ufcg.psoft.commerce.model.chamado.state;

import com.ufcg.psoft.commerce.exception.OperacaoInvalidaException;
import com.ufcg.psoft.commerce.model.chamado.Chamado;

public interface ChamadoState {

    default void iniciarAnalise(Chamado chamado) {
        throw new OperacaoInvalidaException();
    }

    default void aguardarTecnico(Chamado chamado) {
        throw new OperacaoInvalidaException();
    }

    default void iniciarAtendimento(Chamado chamado) {
        throw new OperacaoInvalidaException();
    }

    default void concluir(Chamado chamado) {
        throw new OperacaoInvalidaException();
    }

    default void cancelar(Chamado chamado) {
        throw new OperacaoInvalidaException();
    }
}
