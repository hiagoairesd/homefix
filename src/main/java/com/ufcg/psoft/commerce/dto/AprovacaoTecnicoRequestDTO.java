package com.ufcg.psoft.commerce.dto;

import com.ufcg.psoft.commerce.model.StatusAprovacao;

public class AprovacaoTecnicoRequestDTO {

    private Long tecnicoId;
    private String codigoAcessoEmpresa;
    private StatusAprovacao status;

    public Long getTecnicoId() {
        return tecnicoId;
    }

    public void setTecnicoId(Long tecnicoId) {
        this.tecnicoId = tecnicoId;
    }

    public String getCodigoAcessoEmpresa() {
        return codigoAcessoEmpresa;
    }

    public void setCodigoAcessoEmpresa(String codigoAcessoEmpresa) {
        this.codigoAcessoEmpresa = codigoAcessoEmpresa;
    }

    public StatusAprovacao getStatus() {
        return status;
    }

    public void setStatus(StatusAprovacao status) {
        this.status = status;
    }
}
