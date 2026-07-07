package com.ufcg.psoft.commerce.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus; 

@ResponseStatus(code = HttpStatus.BAD_REQUEST)
public class ServicoDisponivelException extends CommerceException {
    public ServicoDisponivelException() {
        super("Serviço já disponível.");
    }
}
