package com.ufcg.psoft.commerce.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChamadoCreateDTO {

    @NotNull(message = "Cliente obrigatório")
    private Long clienteId;

    @NotNull(message = "Serviço obrigatório")
    private Long servicoId;

    private Long empresaId;

    private String localAtendimento;

    @NotBlank(message = "Código de acesso do cliente obrigatório")
    private String codigoCliente;
}
