package com.ufcg.psoft.commerce.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.NOT_FOUND)
public class EmpresaNaoExisteException extends CommerceException {

    public EmpresaNaoExisteException() {
        super("A empresa informada não foi encontrada no nosso sistema!");
    }
}