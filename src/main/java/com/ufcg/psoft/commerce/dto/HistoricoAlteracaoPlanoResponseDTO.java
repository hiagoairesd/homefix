package com.ufcg.psoft.commerce.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.model.HistoricoAlteracaoPlano;
import com.ufcg.psoft.commerce.model.Plano;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HistoricoAlteracaoPlanoResponseDTO {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("clienteId")
    private Long clienteId;

    @JsonProperty("planoAnterior")
    private Plano planoAnterior;

    @JsonProperty("planoNovo")
    private Plano planoNovo;

    @JsonProperty("dataAlteracao")
    private LocalDateTime dataAlteracao;

    @JsonProperty("dataVigencia")
    private LocalDateTime dataVigencia;

    public HistoricoAlteracaoPlanoResponseDTO(HistoricoAlteracaoPlano historico) {
        this.id = historico.getId();
        this.clienteId = historico.getClienteId();
        this.planoAnterior = historico.getPlanoAnterior();
        this.planoNovo = historico.getPlanoNovo();
        this.dataAlteracao = historico.getDataAlteracao();
        this.dataVigencia = historico.getDataVigencia();
    }
}
