package com.ufcg.psoft.commerce.model.chamado.observer;

import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.model.Tecnico;
import com.ufcg.psoft.commerce.model.chamado.Chamado;

public class NotificacaoInicioAtendimentoObserver implements ChamadoObserver {

    @Override
    public void onAtendimentoIniciado(Chamado chamado) {
        if (chamado == null) {
            return;
        }

        Cliente cliente = chamado.getCliente();
        Tecnico tecnico = chamado.getTecnicoResponsavel();

        String clienteInfo = cliente == null
                ? "cliente desconhecido"
                : String.format("%s (id %d)", cliente.getNome(), cliente.getId());

        String tecnicoInfo;
        if (tecnico == null) {
            tecnicoInfo = "técnico não informado";
        } else {
            tecnicoInfo = String.format(
                    "%s - veículo %s %s (%s)",
                    tecnico.getNomeCompleto(),
                    tecnico.getTipoVeiculo(),
                    tecnico.getPlacaVeiculo(),
                    tecnico.getCorVeiculo()
            );
        }

        System.out.printf(
                "Atenção cliente %s: chamado %d em atendimento. Técnico: %s.%n",
                clienteInfo,
                chamado.getId(),
                tecnicoInfo
        );
    }
}
