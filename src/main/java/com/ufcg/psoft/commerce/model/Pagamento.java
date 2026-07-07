package com.ufcg.psoft.commerce.model;

public class Pagamento {

    private double valorOriginal;
    private MetodoDePagamento metodoDePagamento;
    private double valorFinal;

    public Pagamento(double valorOriginal, MetodoDePagamento metodoDePagamento) {
        this.valorOriginal = valorOriginal;
        this.metodoDePagamento = metodoDePagamento;
        aplicarDesconto();
    }

    private void aplicarDesconto() {
        double desconto = valorOriginal * metodoDePagamento.getPercentualDesconto();
        this.valorFinal = valorOriginal - desconto;
    }

    public double getValorOriginal() {
        return valorOriginal;
    }

    public MetodoDePagamento getMetodoDePagamento() {
        return metodoDePagamento;
    }

    public double getValorFinal() {
        return valorFinal;
    }
}
