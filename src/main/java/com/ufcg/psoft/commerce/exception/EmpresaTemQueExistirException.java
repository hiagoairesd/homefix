package com.ufcg.psoft.commerce.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(code = HttpStatus.BAD_REQUEST)
public class EmpresaTemQueExistirException extends CommerceException {
    public EmpresaTemQueExistirException(){
        super("Para continuar, é necessário informar a empresa prestadora válida!");
    }
}