package com.ufcg.psoft.commerce.dto;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmpresaUpdateDTO {

    @NotBlank(message = "Nome fantasia obrigatório")
    private String nomeFantasia;

    @NotBlank(message = "Código de acesso obrigatório")
    private String codigoAcesso;
}