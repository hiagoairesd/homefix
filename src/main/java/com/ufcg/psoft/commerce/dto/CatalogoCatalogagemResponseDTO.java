package com.ufcg.psoft.commerce.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.model.NivelUrgencia;
import com.ufcg.psoft.commerce.model.Plano;
import com.ufcg.psoft.commerce.model.Servico;
import com.ufcg.psoft.commerce.model.TipoServico;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CatalogoCatalogagemResponseDTO {

    @JsonProperty("id")
    private Long id;

    @JsonProperty("nome")
    private String nome;

    @JsonProperty("tipo")
    private TipoServico tipo;

    @JsonProperty("nivel_urgencia")
    private NivelUrgencia nivelUrgencia;

    @JsonProperty("descricao")
    private String descricao;

    @JsonProperty("preco_base")
    private Double precoBase;

    @JsonProperty("plano_disponivel")
    private Plano planoDisponivel;

    @JsonProperty("duracao_estimada_minutos")
    private Integer duracaoEstimadaMinutos;

    @JsonProperty("empresa_nome")
    private String empresaNome;

    @JsonProperty("contratable")
    private Boolean contratable;

    public CatalogoCatalogagemResponseDTO(Servico servico, Boolean contratable) {
        this.id = servico.getId();
        this.nome = servico.getNome();
        this.tipo = servico.getTipo();
        this.nivelUrgencia = servico.getNivelUrgencia();
        this.descricao = servico.getDescricao();
        this.precoBase = servico.getPrecoBase();
        this.planoDisponivel = servico.getPlanoDisponivel();
        this.duracaoEstimadaMinutos = servico.getDuracaoEstimadaMinutos();
        this.empresaNome = servico.getEmpresa().getNomeFantasia();
        this.contratable = contratable;
    }
}
