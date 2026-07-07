package com.ufcg.psoft.commerce.service;

import com.ufcg.psoft.commerce.model.MetodoDePagamento;
import com.ufcg.psoft.commerce.model.Pagamento;

public class PagamentoService {

    public Pagamento processarPagamento(double valorTotal, MetodoDePagamento metodoDePagamento) {
        return new Pagamento(valorTotal, metodoDePagamento);
    }
}

