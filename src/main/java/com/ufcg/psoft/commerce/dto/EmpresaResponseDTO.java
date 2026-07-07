package com.ufcg.psoft.commerce.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor 
@AllArgsConstructor
public class EmpresaResponseDTO {

    private Long id;
    private String nomeFantasia;
    private String cnpj;
}
