package com.ufcg.psoft.commerce.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Tecnico {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    private Long id;

    @JsonProperty("nome_completo")
    @Column(nullable = false)
    private String nomeCompleto;

    @JsonProperty("especialidade")
    @Column(nullable = false)
    private String especialidade;

    @JsonProperty("placa_veiculo")
    @Column(nullable = false)
    private String placaVeiculo;

    @JsonProperty("tipo_veiculo")
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private TipoVeiculo tipoVeiculo;

    @JsonProperty("cor_veiculo")
    @Column(nullable = false)
    private String corVeiculo;

    @JsonIgnore
    @Column(nullable = false)
    private String codigoAcesso;
}
