package com.ufcg.psoft.commerce.exception;

import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;

@ControllerAdvice
public class ErrorHandlingControllerAdvice {

    private CustomErrorType defaultCustomErrorTypeConstruct(String message) {
        return CustomErrorType.builder()
                .timestamp(LocalDateTime.now())
                .errors(new ArrayList<>())
                .message(message)
                .build();
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public CustomErrorType onMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        CustomErrorType customErrorType = defaultCustomErrorTypeConstruct(
                "Erros de validacao encontrados"
        );
        for (FieldError fieldError : e.getBindingResult().getFieldErrors()) {
            customErrorType.getErrors().add(fieldError.getDefaultMessage());
        }
        return customErrorType;
    }

    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public CustomErrorType onConstraintViolation(ConstraintViolationException e) {
        CustomErrorType customErrorType = defaultCustomErrorTypeConstruct(
                "Erros de validacao encontrados"
        );
        for (ConstraintViolation<?> violation : e.getConstraintViolations()) {
            customErrorType.getErrors().add(violation.getMessage());
        }
        return customErrorType;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public CustomErrorType onHttpMessageNotReadable(HttpMessageNotReadableException e) {
        CustomErrorType customErrorType = defaultCustomErrorTypeConstruct(
                "Erros de validacao encontrados"
        );

        Throwable cause = e.getCause();
        if (cause instanceof InvalidFormatException ife) {
            if (ife.getTargetType().isEnum()) {
                customErrorType.getErrors().add(
                        "Valor inválido para enum. Valores permitidos: " +
                                Arrays.toString(ife.getTargetType().getEnumConstants())
                );
                return customErrorType;
            }
        }

        String errorMessage = "JSON mal formatado ou valor inválido";
        if (cause != null && cause.getMessage() != null) {
            String causeMsg = cause.getMessage();
            if (causeMsg.contains("Novo plano inválido") || causeMsg.contains("Valores aceitos")) {
                errorMessage = causeMsg.split(" \\(through reference chain")[0].trim();
            }
        }
        
        customErrorType.getErrors().add(errorMessage);
        return customErrorType;
    }

    @ExceptionHandler({
            ChamadoInexistenteException.class,
            ClienteNaoExisteException.class,
            EmpresaNaoExisteException.class,
            ServicoNaoExisteException.class
    })
    @ResponseBody
    public ResponseEntity<CustomErrorType> handleNaoEncontrado(CommerceException e) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(defaultCustomErrorTypeConstruct(e.getMessage()));
    }

    @ExceptionHandler(ChamadoNaoAutorizadoException.class)
    @ResponseBody
    public ResponseEntity<CustomErrorType> handleProibido(CommerceException e) {
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(defaultCustomErrorTypeConstruct(e.getMessage()));
    }

    @ExceptionHandler(CodigoDuplicadoException.class)
    @ResponseBody
    public ResponseEntity<CustomErrorType> handleConflito(CommerceException e) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(defaultCustomErrorTypeConstruct(e.getMessage()));
    }

    @ExceptionHandler(CommerceException.class)
    @ResponseBody
    public ResponseEntity<CustomErrorType> onCommerceException(CommerceException e) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(defaultCustomErrorTypeConstruct(e.getMessage()));
    }
}