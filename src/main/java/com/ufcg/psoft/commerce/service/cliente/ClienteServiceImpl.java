package com.ufcg.psoft.commerce.service.cliente;

import com.ufcg.psoft.commerce.exception.ClienteNaoExisteException;
import com.ufcg.psoft.commerce.exception.CodigoDeAcessoInvalidoException;
import com.ufcg.psoft.commerce.exception.CodigoDuplicadoException;
import com.ufcg.psoft.commerce.exception.PlanoIgualException;
import com.ufcg.psoft.commerce.repository.ClienteRepository;
import com.ufcg.psoft.commerce.repository.HistoricoAlteracaoPlanoRepository;
import com.ufcg.psoft.commerce.dto.AlterarPlanoRequestDTO;
import com.ufcg.psoft.commerce.dto.ClientePostPutRequestDTO;
import com.ufcg.psoft.commerce.dto.ClienteResponseDTO;
import com.ufcg.psoft.commerce.dto.HistoricoAlteracaoPlanoResponseDTO;
import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.model.HistoricoAlteracaoPlano;
import com.ufcg.psoft.commerce.model.Plano;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ClienteServiceImpl implements ClienteService {

    @Autowired
    ClienteRepository clienteRepository;
    
    @Autowired
    HistoricoAlteracaoPlanoRepository historicoRepository;
    
    @Autowired
    ModelMapper modelMapper;

    @Override
    public ClienteResponseDTO alterar(Long id, String codigoAcesso, ClientePostPutRequestDTO clientePostPutRequestDTO) {
        Cliente cliente = clienteRepository.findById(id).orElseThrow(ClienteNaoExisteException::new);
        if (codigoAcesso == null || !cliente.getCodigo().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }
        
        // Verifica se o plano está sendo alterado
        Plano planoAnterior = cliente.getPlano();
        Plano novoPlano = clientePostPutRequestDTO.getPlano();
        
        // Se o plano está sendo alterado, registra no histórico
        if (planoAnterior != null && novoPlano != null && !planoAnterior.equals(novoPlano)) {
            HistoricoAlteracaoPlano historico = HistoricoAlteracaoPlano.builder()
                    .clienteId(id)
                    .planoAnterior(planoAnterior)
                    .planoNovo(novoPlano)
                    .dataAlteracao(LocalDateTime.now())
                    .dataVigencia(LocalDateTime.now().plusMonths(1))
                    .build();
            historicoRepository.save(historico);
        }
        
        modelMapper.map(clientePostPutRequestDTO, cliente);
        clienteRepository.save(cliente);
        return modelMapper.map(cliente, ClienteResponseDTO.class);
    }

    @Override
    public ClienteResponseDTO criar(ClientePostPutRequestDTO clientePostPutRequestDTO) {
        if (clienteRepository.findByCodigo(clientePostPutRequestDTO.getCodigo()).isPresent()) {
            throw new CodigoDuplicadoException();
        }
        
        Cliente cliente = modelMapper.map(clientePostPutRequestDTO, Cliente.class);
        clienteRepository.save(cliente);
        return modelMapper.map(cliente, ClienteResponseDTO.class);
    }

    @Override
    public void remover(Long id, String codigoAcesso) {
        Cliente cliente = clienteRepository.findById(id).orElseThrow(ClienteNaoExisteException::new);
        if (codigoAcesso == null || !cliente.getCodigo().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }
        clienteRepository.delete(cliente);
    }

    @Override
    public List<ClienteResponseDTO> listarPorNome(String nome) {
        List<Cliente> clientes = clienteRepository.findByNomeContaining(nome);
        return clientes.stream()
                .map(ClienteResponseDTO::new)
                .collect(Collectors.toList());
    }

    @Override
    public List<ClienteResponseDTO> listar() {
        List<Cliente> clientes = clienteRepository.findAll();
        return clientes.stream()
                .map(ClienteResponseDTO::new)
                .collect(Collectors.toList());
    }

    @Override
    public ClienteResponseDTO recuperar(Long id) {
        Cliente cliente = clienteRepository.findById(id).orElseThrow(ClienteNaoExisteException::new);
        return new ClienteResponseDTO(cliente);
    }

    @Override
    public ClienteResponseDTO alterarPlano(Long id, String codigoAcesso, AlterarPlanoRequestDTO alterarPlanoRequestDTO) {
        Cliente cliente = clienteRepository.findById(id).orElseThrow(ClienteNaoExisteException::new);
        
        if (codigoAcesso == null || !cliente.getCodigo().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }
        
        Plano novoPlano = alterarPlanoRequestDTO.getNovoPlano();
        Plano planoAtual = cliente.getPlano();
        
        if (planoAtual.equals(novoPlano)) {
            throw new PlanoIgualException();
        }
        
        // registra o histórico da alteração
        HistoricoAlteracaoPlano historico = HistoricoAlteracaoPlano.builder()
                .clienteId(id)
                .planoAnterior(planoAtual)
                .planoNovo(novoPlano)
                .dataAlteracao(LocalDateTime.now())
                .dataVigencia(LocalDateTime.now().plusMonths(1))
                .build();
        
        historicoRepository.save(historico);
        
        // altera o plano do cliente (entra em vigor no próximo ciclo)
        cliente.setPlano(novoPlano);
        clienteRepository.save(cliente);
        
        return modelMapper.map(cliente, ClienteResponseDTO.class);
    }

    @Override
    public List<HistoricoAlteracaoPlanoResponseDTO> listarHistoricoAlteracoes(Long clienteId, String codigoAcesso) {
        Cliente cliente = clienteRepository.findById(clienteId).orElseThrow(ClienteNaoExisteException::new);
        
        if (codigoAcesso == null || !cliente.getCodigo().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }
        
        List<HistoricoAlteracaoPlano> historicos = historicoRepository.findByClienteIdOrderByDataAlteracaoDesc(clienteId);
        return historicos.stream()
                .map(HistoricoAlteracaoPlanoResponseDTO::new)
                .collect(Collectors.toList());
    }
}
