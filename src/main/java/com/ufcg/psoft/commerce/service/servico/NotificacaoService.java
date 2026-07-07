package com.ufcg.psoft.commerce.service.servico;

import com.ufcg.psoft.commerce.model.Servico;
import com.ufcg.psoft.commerce.model.servico.observer.ServicoDisponibilidadeObserver;
import org.springframework.stereotype.Service;

@Service
public class NotificacaoService implements ServicoDisponibilidadeObserver {
    @Override
    public void notificarDisponibilidade(Servico servico) {
        if (servico.getClientesInteressados() != null) {
            servico.getClientesInteressados().forEach(cliente -> {
                System.out.println("Notificação para: " + cliente.getNome() + 
                    " - Motivo: O serviço " + servico.getNome() + " está disponível");
            });
        }
    }
}