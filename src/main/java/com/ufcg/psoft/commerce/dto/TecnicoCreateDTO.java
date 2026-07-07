package com.ufcg.psoft.commerce.dto;

import com.ufcg.psoft.commerce.model.TipoVeiculo;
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
public class TecnicoCreateDTO {

    @NotBlank(message = "Nome completo obrigatório")
    private String nomeCompleto;

    @NotBlank(message = "Especialidade obrigatória")
    private String especialidade;

    @NotBlank(message = "Placa do veículo obrigatória")
    private String placaVeiculo;

    @NotNull(message = "Tipo do veículo obrigatório")
    private TipoVeiculo tipoVeiculo;

    @NotBlank(message = "Cor do veículo obrigatório")
    private String corVeiculo;

    @NotBlank(message = "Código de acesso obrigatório")
    @Pattern(
            regexp = "\\d{6}",
            message = "Código de acesso deve ter 6 dígitos"
    )
    private String codigoAcesso;
}
