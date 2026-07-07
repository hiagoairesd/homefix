package com.ufcg.psoft.commerce.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.NOT_FOUND)
public class TecnicoNaoExisteException extends CommerceException {
    public TecnicoNaoExisteException() {
        super("O técnico consultado nao existe!");
    }
}
