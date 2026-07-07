package com.ufcg.psoft.commerce.dto;

import com.ufcg.psoft.commerce.model.NivelUrgencia;
import com.ufcg.psoft.commerce.model.Plano;
import com.ufcg.psoft.commerce.model.TipoServico;
import jakarta.validation.constraints.Min;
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
public class ServicoCreateDTO {

    @NotBlank(message = "Nome do serviço obrigatório")
    private String nome;

    @NotNull(message = "Tipo do serviço obrigatório")
    private TipoServico tipo;

    @NotNull(message = "Nível de urgência obrigatório")
    private NivelUrgencia nivelUrgencia;

    @NotBlank(message = "Descrição obrigatória")
    private String descricao;

    @NotNull(message = "Preço base obrigatório")
    @Min(value = 0, message = "Preço base deve ser positivo")
    private Double precoBase;

    @NotNull(message = "Plano disponível obrigatório")
    private Plano planoDisponivel;

    @NotNull(message = "Duração estimada obrigatória")
    @Min(value = 1, message = "Duração estimada deve ser de no mínimo 1 minuto")
    private Integer duracaoEstimadaMinutos;

    @NotNull(message = "Empresa obrigatória")
    private Long empresaId;
}