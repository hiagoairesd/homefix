package com.ufcg.psoft.commerce.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.NOT_FOUND)
public class ClienteNaoExisteException extends CommerceException {
    public ClienteNaoExisteException() {
        super("O cliente consultado não existe!");
    }
}