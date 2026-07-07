package com.ufcg.psoft.commerce.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlterarDisponibilidadeDTO {
    
    @JsonProperty("disponivel")
    @NotNull(message = "É obrigatório informar o status de disponibilidade")
    private Boolean disponivel;

    @JsonProperty("codigoAcessoEmpresa")
    @NotBlank(message = "È obrigatório o código de acesso da empresa")
    private String codigoAcessoEmpresa;
}
