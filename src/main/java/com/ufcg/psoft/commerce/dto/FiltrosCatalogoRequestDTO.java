package com.ufcg.psoft.commerce.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.model.NivelUrgencia;
import com.ufcg.psoft.commerce.model.TipoServico;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Setter
public class FiltrosCatalogoRequestDTO {

    @JsonProperty("tipo_servico")
    private TipoServico tipoServico;

    @JsonProperty("empresa_nome")
    private String empresaNome;

    @JsonProperty("nivel_urgencia")
    private NivelUrgencia nivelUrgencia;

    @JsonProperty("preco_minimo")
    private Double precoMinimo;

    @JsonProperty("preco_maximo")
    private Double precoMaximo;
}
