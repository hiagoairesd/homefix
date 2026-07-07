package com.ufcg.psoft.commerce.exception;

public class PagamentoNaoConfirmadoException extends RuntimeException {
    public PagamentoNaoConfirmadoException() {
        super("Pagamento ainda não foi confirmado");
    }
}
