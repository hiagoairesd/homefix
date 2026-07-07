package com.ufcg.psoft.commerce.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.NOT_FOUND)
public class ChamadoInexistenteException extends CommerceException {
    public ChamadoInexistenteException() {
        super("O chamado consultado não existe!");
    }    
}