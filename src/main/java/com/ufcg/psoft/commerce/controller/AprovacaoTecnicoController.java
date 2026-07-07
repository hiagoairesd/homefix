package com.ufcg.psoft.commerce.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.ufcg.psoft.commerce.dto.AprovacaoTecnicoRequestDTO;
import com.ufcg.psoft.commerce.service.AprovacaoTecnicoService;

@RestController
@RequestMapping("/aprovacoes-tecnicos")
public class AprovacaoTecnicoController {

    @Autowired
    private AprovacaoTecnicoService aprovacaoService;

    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void aprovarOuRejeitar(@RequestBody AprovacaoTecnicoRequestDTO dto) {
        aprovacaoService.aprovarOuRejeitar(dto);
    }
}
