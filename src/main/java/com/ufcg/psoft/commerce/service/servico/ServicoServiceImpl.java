package com.ufcg.psoft.commerce.service.servico;

import com.ufcg.psoft.commerce.dto.AlterarDisponibilidadeDTO;
import com.ufcg.psoft.commerce.dto.RegistrarInteresseDTO;
import com.ufcg.psoft.commerce.dto.ServicoCreateDTO;
import com.ufcg.psoft.commerce.dto.ServicoResponseDTO;
import com.ufcg.psoft.commerce.dto.ServicoUpdateDTO;
import com.ufcg.psoft.commerce.exception.ClienteNaoExisteException;
import com.ufcg.psoft.commerce.exception.CodigoDeAcessoInvalidoException;
import com.ufcg.psoft.commerce.exception.EmpresaNaoExisteException;
import com.ufcg.psoft.commerce.exception.ServicoDisponivelException;
import com.ufcg.psoft.commerce.exception.ServicoNaoExisteException;
import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.model.EmpresaPrestadora;
import com.ufcg.psoft.commerce.model.Servico;
import com.ufcg.psoft.commerce.model.servico.observer.ServicoDisponibilidadeObserver;
import com.ufcg.psoft.commerce.repository.ClienteRepository;
import com.ufcg.psoft.commerce.repository.EmpresaPrestadoraRepository;
import com.ufcg.psoft.commerce.repository.ServicoRepository;

import jakarta.annotation.PostConstruct;
import jakarta.transaction.Transactional;

import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ServicoServiceImpl implements ServicoService {

    @Autowired
    private ServicoRepository servicoRepository;

    @Autowired
    private EmpresaPrestadoraRepository empresaRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private NotificacaoService notificacaoService;


    private List<ServicoDisponibilidadeObserver> observers = new ArrayList<>();

    @PostConstruct
    public void init() {
        this.observers.add(notificacaoService);
    }

    @Override
    @Transactional
    public ServicoResponseDTO criar(ServicoCreateDTO dto) {

        EmpresaPrestadora empresa = empresaRepository.findById(dto.getEmpresaId())
                .orElseThrow(EmpresaNaoExisteException::new);

        Servico servico = Servico.builder()
                .nome(dto.getNome())
                .tipo(dto.getTipo())
                .nivelUrgencia(dto.getNivelUrgencia())
                .descricao(dto.getDescricao())
                .precoBase(dto.getPrecoBase())
                .planoDisponivel(dto.getPlanoDisponivel())
                .duracaoEstimadaMinutos(dto.getDuracaoEstimadaMinutos())
                .ativo(true)
                .disponivel(true)
                .empresa(empresa)
                .build();

        servicoRepository.save(servico);

        return new ServicoResponseDTO(servico);
    }

    @Override
    @Transactional
    public ServicoResponseDTO alterarDisponibilidade(Long id, AlterarDisponibilidadeDTO alterarDisponibilidadeDTO) {
        Servico servico = servicoRepository.findById(id).orElseThrow(ServicoNaoExisteException::new);
        validarCodigoEmpresa(alterarDisponibilidadeDTO.getCodigoAcessoEmpresa(), servico.getEmpresa());

        boolean estavaDisponivel = Boolean.TRUE.equals(servico.getDisponivel());
        boolean novoEstado = Boolean.TRUE.equals(alterarDisponibilidadeDTO.getDisponivel());

        if (estavaDisponivel == novoEstado) {
            return new ServicoResponseDTO(servico);
        }

        servico.setDisponivel(novoEstado);
        servicoRepository.save(servico);

        if (!estavaDisponivel && novoEstado) {
            observers.forEach(o -> o.notificarDisponibilidade(servico));
            servico.getClientesInteressados().clear();
            servicoRepository.save(servico);
        }
        return new ServicoResponseDTO(servico);
    }

    @Override
    @Transactional
    public void registrarInteresse(Long id, RegistrarInteresseDTO dto) {
        Servico servico = servicoRepository.findById(id).orElseThrow(ServicoNaoExisteException::new);
        Cliente cliente = clienteRepository.findById(dto.getClienteId())
                .orElseThrow(ClienteNaoExisteException::new);

        validarCodigoAcessoCliente(dto.getCodigoAcessoCliente(), cliente);

        if (Boolean.TRUE.equals(servico.getDisponivel())) {
            throw new ServicoDisponivelException();
        }
        servico.getClientesInteressados().add(cliente);
        servicoRepository.save(servico);
    }

    @Override
    @Transactional
    public ServicoResponseDTO alterar(Long id, ServicoUpdateDTO dto) {

        Servico servico = servicoRepository.findById(id)
                .orElseThrow(ServicoNaoExisteException::new);

        servico.setNome(dto.getNome());
        servico.setTipo(dto.getTipo());
        servico.setNivelUrgencia(dto.getNivelUrgencia());
        servico.setDescricao(dto.getDescricao());
        servico.setPrecoBase(dto.getPrecoBase());
        servico.setPlanoDisponivel(dto.getPlanoDisponivel());
        servico.setDuracaoEstimadaMinutos(dto.getDuracaoEstimadaMinutos());

        servicoRepository.save(servico);

        return new ServicoResponseDTO(servico);
    }

    @Override
    @Transactional
    public void remover(Long id) {
        Servico servico = servicoRepository.findById(id).orElseThrow(ServicoNaoExisteException::new);
        servicoRepository.delete(servico);
    }

    @Override
    public List<ServicoResponseDTO> listar() {
        return servicoRepository.findAllByOrderByDisponivelDescNomeAsc().stream()
                .map(ServicoResponseDTO::new)
                .collect(Collectors.toList());
    }

    @Override
    public ServicoResponseDTO recuperar(Long id) {
        Servico servico = servicoRepository.findById(id).orElseThrow(ServicoNaoExisteException::new);
        return new ServicoResponseDTO(servico);
    }

    private void validarCodigoEmpresa(String codigo, EmpresaPrestadora empresa) {
        if (codigo == null || !codigo.equals(empresa.getCodigoAcesso())) {
            throw new CodigoDeAcessoInvalidoException();
        }
    }

    private void validarCodigoAcessoCliente(String codigo, Cliente cliente) {
        if (codigo == null || !codigo.equals(cliente.getCodigo())) {
            throw new CodigoDeAcessoInvalidoException();
        }
    }
}