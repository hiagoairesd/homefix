package com.ufcg.psoft.commerce.service;

import com.ufcg.psoft.commerce.model.MetodoDePagamento;
import com.ufcg.psoft.commerce.model.Pagamento;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class PagamentoServiceTest {

    private final PagamentoService pagamentoService = new PagamentoService();

    @Test
    public void deveCalcularPagamentoSemDescontoParaCredito() {
        Pagamento pagamento = pagamentoService.processarPagamento(100.0, MetodoDePagamento.CARTAO_DE_CREDITO);

        assertEquals(100.0, pagamento.getValorFinal(), 0.001);
    }

    @Test
    public void deveCalcularPagamentoComDescontoParaDebito() {
        Pagamento pagamento = pagamentoService.processarPagamento(100.0, MetodoDePagamento.CARTAO_DE_DEBITO);

        assertEquals(97.5, pagamento.getValorFinal(), 0.001);
    }

    @Test
    public void deveCalcularPagamentoComDescontoParaPix() {
        Pagamento pagamento = pagamentoService.processarPagamento(100.0, MetodoDePagamento.PIX);

        assertEquals(95.0, pagamento.getValorFinal(), 0.001);
    }

    @Test
public void deveManterValorZeroIndependentementeDoMeioDePagamento() {
    Pagamento pagamentoCredito = pagamentoService.processarPagamento(0.0, MetodoDePagamento.CARTAO_DE_CREDITO);
    Pagamento pagamentoDebito = pagamentoService.processarPagamento(0.0, MetodoDePagamento.CARTAO_DE_DEBITO);
    Pagamento pagamentoPix = pagamentoService.processarPagamento(0.0, MetodoDePagamento.PIX);

    assertEquals(0.0, pagamentoCredito.getValorFinal(), 0.001);
    assertEquals(0.0, pagamentoDebito.getValorFinal(), 0.001);
    assertEquals(0.0, pagamentoPix.getValorFinal(), 0.001);
}

@Test
public void deveCalcularPagamentoComValorDecimal() {
    Pagamento pagamento = pagamentoService.processarPagamento(199.99, MetodoDePagamento.PIX);

    double valorEsperado = 199.99 - (199.99 * 0.05);
    assertEquals(valorEsperado, pagamento.getValorFinal(), 0.001);
}

@Test
public void deveCalcularPagamentoComValorAlto() {
    Pagamento pagamento = pagamentoService.processarPagamento(10_000.0, MetodoDePagamento.CARTAO_DE_DEBITO);

    double valorEsperado = 10_000.0 - (10_000.0 * 0.025);
    assertEquals(valorEsperado, pagamento.getValorFinal(), 0.001);
}

@Test
public void deveArmazenarCorretamenteOMeioDePagamento() {
    Pagamento pagamento = pagamentoService.processarPagamento(150.0, MetodoDePagamento.PIX);

    assertEquals(MetodoDePagamento.PIX, pagamento.getMetodoDePagamento());
}

@Test
public void deveArmazenarCorretamenteOValorOriginal() {
    Pagamento pagamento = pagamentoService.processarPagamento(250.0, MetodoDePagamento.CARTAO_DE_CREDITO);

    assertEquals(250.0, pagamento.getValorOriginal(), 0.001);
}

@Test
public void descontoAplicadoDeveSerProporcionalAoPercentual() {
    double valor = 400.0;

    Pagamento pagamento = pagamentoService.processarPagamento(valor, MetodoDePagamento.CARTAO_DE_DEBITO);

    double descontoEsperado = valor * MetodoDePagamento.CARTAO_DE_DEBITO.getPercentualDesconto();
    double valorFinalEsperado = valor - descontoEsperado;

    assertEquals(valorFinalEsperado, pagamento.getValorFinal(), 0.001);
}
}

