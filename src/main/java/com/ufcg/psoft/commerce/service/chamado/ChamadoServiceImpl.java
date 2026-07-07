package com.ufcg.psoft.commerce.service.chamado;

import com.ufcg.psoft.commerce.dto.*;
import com.ufcg.psoft.commerce.exception.*;
import com.ufcg.psoft.commerce.model.*;
import com.ufcg.psoft.commerce.model.chamado.Chamado;
import com.ufcg.psoft.commerce.model.chamado.StatusDoChamado;
import com.ufcg.psoft.commerce.model.chamado.StatusPagamento;
import com.ufcg.psoft.commerce.model.chamado.observer.NotificacaoInicioAtendimentoObserver;
import com.ufcg.psoft.commerce.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ChamadoServiceImpl implements ChamadoService {

    @Autowired
    private ChamadoServicoRepository chamadoRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ServicoRepository servicoRepository;

    @Autowired
    private EmpresaPrestadoraRepository empresaRepository;

    @Autowired
    private TecnicoRepository tecnicoRepository;

    @Autowired
    private AprovacaoTecnicoRepository aprovacaoTecnicoRepository;

    @Override
    public ChamadoResponseDTO criar(ChamadoCreateDTO dto) {

        Cliente cliente = clienteRepository.findById(dto.getClienteId())
                .orElseThrow(ClienteNaoExisteException::new);

        validarCodigoCliente(cliente, dto.getCodigoCliente());

        Servico servico = servicoRepository.findById(dto.getServicoId())
                .orElseThrow(ServicoNaoExisteException::new);
                
        servico.validarContratacao();

        if (!Boolean.TRUE.equals(servico.getAtivo())) {
            throw new ServicoNaoExisteException();
        }

        validarPlano(cliente.getPlano(), servico.getPlanoDisponivel());

        EmpresaPrestadora empresaSelecionada = resolverEmpresaParaServico(dto.getEmpresaId(), servico);

        String localAtendimento =
                (dto.getLocalAtendimento() == null || dto.getLocalAtendimento().isBlank())
                        ? cliente.getEndereco()
                        : dto.getLocalAtendimento();

        Chamado chamado = Chamado.builder()
                .cliente(cliente)
                .servico(servico)
                .empresa(empresaSelecionada)
                .localAtendimento(localAtendimento)
                .statusChamado(StatusDoChamado.CHAMADO_RECEBIDO)
                .statusPagamento(StatusPagamento.PENDENTE)
                .build();

        chamadoRepository.save(chamado);

        return new ChamadoResponseDTO(chamado);
    }

    @Override
    public ChamadoResponseDTO recuperarComoCliente(Long chamadoId, Long clienteId, String codigoCliente) {

        Chamado chamado = buscarChamadoOuErro(chamadoId);

        if (!chamado.getCliente().getId().equals(clienteId)) {
            throw new ChamadoNaoAutorizadoException();
        }

        validarCodigoCliente(chamado.getCliente(), codigoCliente);

        return new ChamadoResponseDTO(chamado);
    }

    @Override
    public ChamadoResponseDTO recuperarComoEmpresa(Long chamadoId, Long empresaId, String codigoEmpresa) {

        Chamado chamado = buscarChamadoOuErro(chamadoId);

        if (!chamado.getEmpresa().getId().equals(empresaId)) {
            throw new ChamadoNaoAutorizadoException();
        }

        validarCodigoEmpresa(chamado.getEmpresa(), codigoEmpresa);

        return new ChamadoResponseDTO(chamado);
    }

    @Override
    public ChamadoResponseDTO confirmarPagamento(Long chamadoId, ConfirmarPagamentoDTO dto) {

        Chamado chamado = buscarChamadoOuErro(chamadoId);

        validarCodigoCliente(chamado.getCliente(), dto.getCodigoCliente());

        if (dto.getMetodoPagamento() == null) {
            throw new PagamentoInvalidoException();
        }

        chamado.setMetodoPagamento(dto.getMetodoPagamento());
        chamado.setStatusPagamento(StatusPagamento.CONFIRMADO);

        chamadoRepository.save(chamado);

        return new ChamadoResponseDTO(chamado);
    }

    @Override
    public void removerComoCliente(Long chamadoId, Long clienteId, String codigoCliente) {
        Chamado chamado = buscarChamadoOuErro(chamadoId);

        if (!chamado.getCliente().getId().equals(clienteId)) {
            throw new ChamadoNaoAutorizadoException();
        }

        validarCodigoCliente(chamado.getCliente(), codigoCliente);
        chamadoRepository.delete(chamado);
    }

    @Override
    public void removerComoEmpresa(Long chamadoId, Long empresaId, String codigoEmpresa) {
        Chamado chamado = buscarChamadoOuErro(chamadoId);

        if (!chamado.getEmpresa().getId().equals(empresaId)) {
            throw new ChamadoNaoAutorizadoException();
        }

        validarCodigoEmpresa(chamado.getEmpresa(), codigoEmpresa);
        chamadoRepository.delete(chamado);
    }

    @Override
    public List<ChamadoResponseDTO> listar() {
        return chamadoRepository.findAll().stream()
                .map(ChamadoResponseDTO::new)
                .collect(Collectors.toList());
    }

    @Override
    public ChamadoResponseDTO iniciarAnalise(Long chamadoId, Long empresaId, String codigoEmpresa) {

        Chamado chamado = buscarChamadoOuErro(chamadoId);

        validarEmpresa(chamado, empresaId, codigoEmpresa);

        chamado.iniciarAnalise();

        chamadoRepository.save(chamado);

        return new ChamadoResponseDTO(chamado);
    }

    @Override
    public ChamadoResponseDTO aguardarTecnico(Long chamadoId, Long empresaId, String codigoEmpresa) {

        Chamado chamado = buscarChamadoOuErro(chamadoId);

        validarEmpresa(chamado, empresaId, codigoEmpresa);

        chamado.aguardarTecnico();

        chamadoRepository.save(chamado);

        return new ChamadoResponseDTO(chamado);
    }

    @Override
    public ChamadoResponseDTO iniciarAtendimento(Long chamadoId, Long tecnicoId, String codigoTecnico) {

        Chamado chamado = buscarChamadoOuErro(chamadoId);

        Tecnico tecnico = tecnicoRepository.findById(tecnicoId)
                .orElseThrow(TecnicoNaoExisteException::new);

        validarCodigoTecnico(tecnico, codigoTecnico);

        chamado.addListener(new NotificacaoInicioAtendimentoObserver());

        chamado.iniciarAtendimento();

        chamadoRepository.save(chamado);

        return new ChamadoResponseDTO(chamado);
    }

    @Override
    public ChamadoResponseDTO concluir(Long chamadoId, Long tecnicoId, String codigoTecnico) {

        Chamado chamado = buscarChamadoOuErro(chamadoId);

        Tecnico tecnico = tecnicoRepository.findById(tecnicoId)
                .orElseThrow(TecnicoNaoExisteException::new);

        validarCodigoTecnico(tecnico, codigoTecnico);

        chamado.concluir();

        chamadoRepository.save(chamado);

        return new ChamadoResponseDTO(chamado);
    }

    @Override
    public ChamadoResponseDTO cancelarComoCliente(Long chamadoId, Long clienteId, String codigoCliente) {

        Chamado chamado = buscarChamadoOuErro(chamadoId);

        if (!chamado.getCliente().getId().equals(clienteId)) {
            throw new ChamadoNaoAutorizadoException();
        }

        validarCodigoCliente(chamado.getCliente(), codigoCliente);

        chamado.cancelar();

        chamadoRepository.save(chamado);

        return new ChamadoResponseDTO(chamado);
    }

    @Override
    public ChamadoResponseDTO cancelarComoEmpresa(Long chamadoId, Long empresaId, String codigoEmpresa) {

        Chamado chamado = buscarChamadoOuErro(chamadoId);

        validarEmpresa(chamado, empresaId, codigoEmpresa);

        chamado.cancelar();

        chamadoRepository.save(chamado);

        return new ChamadoResponseDTO(chamado);
    }

    private Chamado buscarChamadoOuErro(Long chamadoId) {
        return chamadoRepository.findById(chamadoId)
                .orElseThrow(ChamadoInexistenteException::new);
    }

    private void validarEmpresa(Chamado chamado, Long empresaId, String codigoEmpresa) {

        if (!chamado.getEmpresa().getId().equals(empresaId)) {
            throw new ChamadoNaoAutorizadoException();
        }

        validarCodigoEmpresa(chamado.getEmpresa(), codigoEmpresa);
    }

    private void validarCodigoTecnico(Tecnico tecnico, String codigo) {
        if (codigo == null || !codigo.equals(tecnico.getCodigoAcesso())) {
            throw new CodigoDeAcessoInvalidoException();
        }
    }

    private void validarCodigoCliente(Cliente cliente, String codigo) {
        if (codigo == null || !codigo.equals(cliente.getCodigo())) {
            throw new CodigoDeAcessoInvalidoException();
        }
    }

    private void validarCodigoEmpresa(EmpresaPrestadora empresa, String codigo) {
        if (codigo == null || !codigo.equals(empresa.getCodigoAcesso())) {
            throw new CodigoDeAcessoInvalidoException();
        }
    }

    private void validarPlano(Plano planoCliente, Plano planoServico) {
        if (planoServico == Plano.PREMIUM && planoCliente != Plano.PREMIUM) {
            throw new ServicoApenasPremiumException();
        }
    }

    private EmpresaPrestadora resolverEmpresaParaServico(Long empresaId, Servico servico) {

        EmpresaPrestadora empresaDoServico = servico.getEmpresa();

        if (empresaDoServico == null) {
            throw new EmpresaNaoExisteException();
        }

        if (empresaId == null) {
            return empresaDoServico;
        }

        EmpresaPrestadora empresaInformada = empresaRepository.findById(empresaId)
                .orElseThrow(EmpresaNaoExisteException::new);

        if (!empresaDoServico.getId().equals(empresaInformada.getId())) {
            throw new EmpresaTemQueExistirException();
        }

        return empresaInformada;
    }
}