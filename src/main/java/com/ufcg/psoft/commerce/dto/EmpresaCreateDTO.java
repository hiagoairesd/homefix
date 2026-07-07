package com.ufcg.psoft.commerce.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmpresaCreateDTO {

    @NotBlank(message = "Nome fantasia obrigatório")
    private String nomeFantasia;

    @NotBlank(message = "CNPJ obrigatório")
    @Pattern(
        regexp = "\\d{14}",
        message = "CNPJ deve conter exatamente 14 dígitos numéricos"
    )
    private String cnpj;

    @NotBlank(message = "Código de acesso obrigatório")
    @Pattern(
        regexp = "\\d{6}",
        message = "Código de acesso deve ter 6 dígitos"
    )
    private String codigoAcesso;
}
