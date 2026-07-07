package com.ufcg.psoft.commerce.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.BAD_REQUEST)
public class PagamentoInvalidoException extends CommerceException {

    public PagamentoInvalidoException(){
        super("Pagamento inválido! Verifique se o método foi informado ou se o chamado já foi pago.");
    }
    
}