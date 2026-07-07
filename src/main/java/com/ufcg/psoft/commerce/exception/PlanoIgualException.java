package com.ufcg.psoft.commerce.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.BAD_REQUEST)
public class PlanoIgualException extends CommerceException {
    public PlanoIgualException() {
        super("Novo plano não pode ser igual ao plano atual do cliente");
    }
}