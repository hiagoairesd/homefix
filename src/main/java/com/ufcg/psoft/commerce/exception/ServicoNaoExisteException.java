package com.ufcg.psoft.commerce.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class ServicoNaoExisteException extends CommerceException {
    public ServicoNaoExisteException() {
        super("Esse serviço nao existe!");
    }
}
