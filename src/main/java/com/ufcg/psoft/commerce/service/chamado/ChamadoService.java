package com.ufcg.psoft.commerce.service.chamado;

import com.ufcg.psoft.commerce.dto.*;

import java.util.List;

public interface ChamadoService {

    ChamadoResponseDTO criar(ChamadoCreateDTO dto);

    ChamadoResponseDTO recuperarComoCliente(Long chamadoId, Long clienteId, String codigoCliente);

    ChamadoResponseDTO recuperarComoEmpresa(Long chamadoId, Long empresaId, String codigoEmpresa);

    void removerComoCliente(Long chamadoId, Long clienteId, String codigoCliente);

    void removerComoEmpresa(Long chamadoId, Long empresaId, String codigoEmpresa);

    ChamadoResponseDTO confirmarPagamento(Long chamadoId, ConfirmarPagamentoDTO dto);

    List<ChamadoResponseDTO> listar();

    ChamadoResponseDTO iniciarAnalise(Long chamadoId, Long empresaId, String codigoEmpresa);

    ChamadoResponseDTO aguardarTecnico(Long chamadoId, Long empresaId, String codigoEmpresa);

    ChamadoResponseDTO iniciarAtendimento(Long chamadoId, Long tecnicoId, String codigoTecnico);

    ChamadoResponseDTO concluir(Long chamadoId, Long tecnicoId, String codigoTecnico);

    ChamadoResponseDTO cancelarComoCliente(Long chamadoId, Long clienteId, String codigoCliente);

    ChamadoResponseDTO cancelarComoEmpresa(Long chamadoId, Long empresaId, String codigoEmpresa);
}
