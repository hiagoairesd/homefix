package com.ufcg.psoft.commerce.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "historico_alteracao_plano")
public class HistoricoAlteracaoPlano {

    @JsonProperty("id")
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonProperty("clienteId")
    @Column(nullable = false)
    private Long clienteId;

    @JsonProperty("planoAnterior")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Plano planoAnterior;

    @JsonProperty("planoNovo")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Plano planoNovo;

    @JsonProperty("dataAlteracao")
    @Column(nullable = false)
    private LocalDateTime dataAlteracao;

    @JsonProperty("dataVigencia")
    @Column(nullable = false)
    private LocalDateTime dataVigencia;
}
