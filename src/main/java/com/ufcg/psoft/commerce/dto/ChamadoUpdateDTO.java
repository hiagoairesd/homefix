package com.ufcg.psoft.commerce.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChamadoUpdateDTO {

    private String localAtendimento;

    @NotBlank(message = "Código de acesso obrigatório")
    private String codigoAcesso;
}
