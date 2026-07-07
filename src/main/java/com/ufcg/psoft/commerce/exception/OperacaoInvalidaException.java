package com.ufcg.psoft.commerce.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.BAD_REQUEST)
public class OperacaoInvalidaException extends CommerceException {

    public OperacaoInvalidaException() {
        super("Operação inválida para o estado atual do chamado!");
    }
}
