package com.ufcg.psoft.commerce.model;

public enum MetodoDePagamento {

    CARTAO_DE_CREDITO(0.0),
    CARTAO_DE_DEBITO(0.025),
    BOLETO(0.025),
    PIX(0.05);

    private final double percentualDesconto;

    MetodoDePagamento(double percentualDesconto) {
        this.percentualDesconto = percentualDesconto;
    }

    public double getPercentualDesconto() {
        return percentualDesconto;
    }

}
