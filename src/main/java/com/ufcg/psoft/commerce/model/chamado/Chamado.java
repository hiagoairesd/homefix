package com.ufcg.psoft.commerce.model.chamado;

import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.model.EmpresaPrestadora;
import com.ufcg.psoft.commerce.model.MetodoDePagamento;
import com.ufcg.psoft.commerce.model.Servico;
import com.ufcg.psoft.commerce.model.Tecnico;
import com.ufcg.psoft.commerce.model.chamado.state.ChamadoState;
import com.ufcg.psoft.commerce.model.chamado.state.StateFactory;
import com.ufcg.psoft.commerce.model.chamado.observer.ChamadoObserver;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class Chamado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(optional = false)
    private Servico servico;

    @ManyToOne(optional = false)
    private Cliente cliente;

    @ManyToOne(optional = false)
    private EmpresaPrestadora empresa;

    @ManyToOne
    private Tecnico tecnicoResponsavel;

    @Column(nullable = false)
    private String localAtendimento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusDoChamado statusChamado;

    @Enumerated(EnumType.STRING)
    private MetodoDePagamento metodoPagamento;

    @Enumerated(EnumType.STRING)
    private StatusPagamento statusPagamento;

    @Transient
    private ChamadoState state;

    @Transient
    @Builder.Default
    private List<ChamadoObserver> listeners = new ArrayList<>();

    @PostLoad
    public void carregarState() {
        this.state = StateFactory.fromStatus(this.statusChamado);
    }

    public void inicializarState() {
        this.state = StateFactory.fromStatus(this.statusChamado);
    }

    public void alterarStatus(StatusDoChamado novoStatus) {
        this.statusChamado = novoStatus;
        this.state = StateFactory.fromStatus(novoStatus);
        if (novoStatus == StatusDoChamado.EM_ATENDIMENTO) {
            notificarInicioAtendimento();
        }
    }

    public void addListener(ChamadoObserver listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    public void removeListener(ChamadoObserver listener) {
        listeners.remove(listener);
    }

    private void notificarInicioAtendimento() {
        for (ChamadoObserver listener : listeners) {
            listener.onAtendimentoIniciado(this);
        }
        listeners.clear();
    }

    public boolean isPagamentoConfirmado() {
        return statusPagamento == StatusPagamento.CONFIRMADO;
    }

    public void iniciarAnalise() {
        state.iniciarAnalise(this);
    }

    public void aguardarTecnico() {
        state.aguardarTecnico(this);
    }

    public void iniciarAtendimento() {
        state.iniciarAtendimento(this);
    }

    public void concluir() {
        state.concluir(this);
    }

    public void cancelar() {
        state.cancelar(this);
    }

}
