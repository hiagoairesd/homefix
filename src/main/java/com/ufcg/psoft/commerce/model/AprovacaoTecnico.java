package com.ufcg.psoft.commerce.model;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class AprovacaoTecnico<Empresa> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private EmpresaPrestadora empresa;

    @ManyToOne
    private Tecnico tecnico;

    @Enumerated(EnumType.STRING)
    private StatusAprovacao status;

    public Long getId() {
        return id;
    }
    public EmpresaPrestadora getEmpresa() {
        return empresa;
    }

    public void setEmpresa(EmpresaPrestadora empresa) {
        this.empresa = empresa;
    }
    public Tecnico getTecnico(){
        return tecnico;
    }
    public void setTecnico(Tecnico tecnico) {
        this.tecnico = tecnico;
    }

    public StatusAprovacao getStatus() {
        return status;
    }

    public void setStatus(StatusAprovacao status) {
        this.status = status;
    }
}

    



