package com.ufcg.psoft.commerce.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.BAD_REQUEST)
public class ServicoIndisponivelException extends CommerceException {
    public ServicoIndisponivelException(String nomeServico) {
        super("O serviço " + nomeServico + " está indisponível.");
    }
}
