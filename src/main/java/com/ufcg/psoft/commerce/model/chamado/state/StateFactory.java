package com.ufcg.psoft.commerce.model.chamado.state;

import com.ufcg.psoft.commerce.model.chamado.StatusDoChamado;

public class StateFactory {
    public static ChamadoState fromStatus(StatusDoChamado status) {
        return switch (status) {
            case CHAMADO_RECEBIDO -> new ChamadoRecebidoState();
            case EM_ANALISE -> new EmAnaliseState();
            case AGUARDANDO_TECNICO -> new AguardandoTecnicoState();
            case EM_ATENDIMENTO -> new EmAtendimentoState();
            case CONCLUIDO -> new ConcluidoState();
            case CANCELADO -> new CanceladoState();
        };
    }
}
