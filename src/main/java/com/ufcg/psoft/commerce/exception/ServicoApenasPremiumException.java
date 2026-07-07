package com.ufcg.psoft.commerce.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.BAD_REQUEST)
public class ServicoApenasPremiumException extends CommerceException {
    public ServicoApenasPremiumException() {
        super("Serviço apenas para clientes premium. Atualize seu plano!");
    }
}