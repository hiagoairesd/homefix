package com.ufcg.psoft.commerce.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegistrarInteresseDTO {

    @JsonProperty("clienteId")
    @NotNull(message = "O ID do cliente é obrigatório para registrar interesse")
    private Long clienteId;

    @JsonProperty("codigoAcessoCliente")
    @NotBlank(message = "O código de acesso do cliente é obrigatório")
    @Pattern(regexp = "\\d{6}", message = "O código de acesso deve conter exatamente 6 dígitos")
    private String codigoAcessoCliente;
}