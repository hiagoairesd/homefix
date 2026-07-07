package com.ufcg.psoft.commerce.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.ufcg.psoft.commerce.model.servico.state.DisponivelState;
import com.ufcg.psoft.commerce.model.servico.state.IndisponivelState;
import com.ufcg.psoft.commerce.model.servico.state.ServicoDisponibilidadeState;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Servico {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @JsonProperty("nome")
    @Column(nullable = false)
    private String nome;

    @JsonProperty("tipo")
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private TipoServico tipo;

    @JsonProperty("nivel_urgencia")
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private NivelUrgencia nivelUrgencia;

    @JsonProperty("descricao")
    @Column(nullable = false, length = 500)
    private String descricao;

    @JsonProperty("preco_base")
    @Column(nullable = false)
    private Double precoBase;

    @JsonProperty("plano_disponivel")
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Plano planoDisponivel;

    @JsonProperty("duracao_estimada_minutos")
    @Column(nullable = false)
    private Integer duracaoEstimadaMinutos;

    @JsonProperty("ativo")
    @Column(nullable = false)
    private Boolean ativo;

    @JsonProperty("disponivel")
    @Column(nullable = false)
    private Boolean disponivel;

    @ManyToOne(optional = false)
    @JoinColumn(name = "empresa_id")
    @JsonIgnore
    private EmpresaPrestadora empresa;

    @ManyToMany
    @JoinTable(
        name = "servicos_interessados",
        joinColumns = @JoinColumn(name = "servico_id"),
        inverseJoinColumns = @JoinColumn(name = "cliente_id")
    )
    @JsonIgnore
    @Builder.Default
    private Set<Cliente> clientesInteressados = new HashSet<>(); 

    @Transient
    private ServicoDisponibilidadeState estadoComportamental;

    @PostLoad
    private void initEstado() {
        this.estadoComportamental = Boolean.TRUE.equals(this.disponivel) ? 
            new DisponivelState() : new IndisponivelState();
    }

    public void validarContratacao() {
        if (this.estadoComportamental == null) initEstado();
        this.estadoComportamental.contratar(this);
    }
}