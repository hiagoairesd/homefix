package com.ufcg.psoft.commerce.dto;

import com.ufcg.psoft.commerce.model.chamado.Chamado;
import com.ufcg.psoft.commerce.model.MetodoDePagamento;
import com.ufcg.psoft.commerce.model.chamado.StatusDoChamado;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChamadoResponseDTO {

    private Long id;
    private Long clienteId;
    private Long servicoId;
    private Long empresaId;
    private String localAtendimento;
    private StatusDoChamado statusChamado;
    private MetodoDePagamento metodoPagamento;

    public ChamadoResponseDTO(Chamado c) {
        this.id = c.getId();
        this.clienteId = c.getCliente().getId();
        this.servicoId = c.getServico().getId();
        this.empresaId = c.getEmpresa().getId();
        this.localAtendimento = c.getLocalAtendimento();
        this.statusChamado = c.getStatusChamado();
        this.metodoPagamento = c.getMetodoPagamento();
    }
}
