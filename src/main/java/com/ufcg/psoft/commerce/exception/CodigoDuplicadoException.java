package com.ufcg.psoft.commerce.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.CONFLICT)
public class CodigoDuplicadoException extends CommerceException {
    public CodigoDuplicadoException() {
        super("O código de acesso informado já está em uso por outro cliente.");
    }
}