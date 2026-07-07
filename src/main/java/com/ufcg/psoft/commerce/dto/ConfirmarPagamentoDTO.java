package com.ufcg.psoft.commerce.dto;

import com.ufcg.psoft.commerce.model.MetodoDePagamento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConfirmarPagamentoDTO {

    @NotNull(message = "Método de pagamento obrigatório")
    private MetodoDePagamento metodoPagamento;

    @NotBlank(message = "Código de acesso do cliente obrigatório")
    private String codigoCliente;
}
