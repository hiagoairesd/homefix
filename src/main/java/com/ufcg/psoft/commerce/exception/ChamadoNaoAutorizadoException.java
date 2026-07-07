package com.ufcg.psoft.commerce.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.FORBIDDEN)
public class ChamadoNaoAutorizadoException extends CommerceException {
    public ChamadoNaoAutorizadoException() {
        super("Permissão negada: Este chamado não pertence ao cliente informado.");
    }
}