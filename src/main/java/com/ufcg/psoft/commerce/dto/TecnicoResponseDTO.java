package com.ufcg.psoft.commerce.dto;

import com.ufcg.psoft.commerce.model.Tecnico;
import com.ufcg.psoft.commerce.model.TipoVeiculo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TecnicoResponseDTO {

    private Long id;
    private String nomeCompleto;
    private String especialidade;
    private String placaVeiculo;
    private TipoVeiculo tipoVeiculo;
    private String corVeiculo;

    public TecnicoResponseDTO(Tecnico tecnico) {
        this.id = tecnico.getId();
        this.nomeCompleto = tecnico.getNomeCompleto();
        this.especialidade = tecnico.getEspecialidade();
        this.placaVeiculo = tecnico.getPlacaVeiculo();
        this.tipoVeiculo = tecnico.getTipoVeiculo();
        this.corVeiculo = tecnico.getCorVeiculo();
    }
}
