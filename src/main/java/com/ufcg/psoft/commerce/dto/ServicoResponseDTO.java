package com.ufcg.psoft.commerce.dto;


import com.ufcg.psoft.commerce.model.Servico;
import com.ufcg.psoft.commerce.model.NivelUrgencia;
import com.ufcg.psoft.commerce.model.Plano;
import com.ufcg.psoft.commerce.model.TipoServico;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServicoResponseDTO {

    private Long id;
    private String nome;
    private Boolean disponivel;
    private TipoServico tipo;
    private NivelUrgencia nivelUrgencia;
    private String descricao;
    private Double precoBase;
    private Plano planoDisponivel;
    private Integer duracaoEstimadaMinutos;
    private Boolean ativo;
    private String statusDisponibilidade;
    private Long empresaId;

    public ServicoResponseDTO(Servico servico) {
        this.id = servico.getId();
        this.nome = servico.getNome();
        this.disponivel = servico.getDisponivel();
        this.tipo = servico.getTipo();
        this.nivelUrgencia = servico.getNivelUrgencia();
        this.descricao = servico.getDescricao();
        this.precoBase = servico.getPrecoBase();
        this.planoDisponivel = servico.getPlanoDisponivel();
        this.duracaoEstimadaMinutos = servico.getDuracaoEstimadaMinutos();
        this.ativo = servico.getAtivo();
        this.statusDisponibilidade = Boolean.TRUE.equals(servico.getDisponivel()) ? "DISPONÍVEL" : "INDISPONÍVEL";
        this.empresaId = servico.getEmpresa().getId();
    }
}
