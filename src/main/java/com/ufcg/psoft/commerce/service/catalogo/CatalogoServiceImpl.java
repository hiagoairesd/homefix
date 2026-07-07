package com.ufcg.psoft.commerce.service.catalogo;

import com.ufcg.psoft.commerce.dto.CatalogoCatalogagemResponseDTO;
import com.ufcg.psoft.commerce.dto.FiltrosCatalogoRequestDTO;
import com.ufcg.psoft.commerce.exception.ClienteNaoExisteException;
import com.ufcg.psoft.commerce.exception.CodigoDeAcessoInvalidoException;
import com.ufcg.psoft.commerce.model.Cliente;
import com.ufcg.psoft.commerce.model.Plano;
import com.ufcg.psoft.commerce.model.Servico;
import com.ufcg.psoft.commerce.repository.ClienteRepository;
import com.ufcg.psoft.commerce.repository.ServicoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CatalogoServiceImpl implements CatalogoService {

    @Autowired
    private ClienteRepository clienteRepository;

    @Autowired
    private ServicoRepository servicoRepository;

    @Override
    public List<CatalogoCatalogagemResponseDTO> listarCatalogoPorPlano(
            Long clienteId,
            String codigoAcesso,
            FiltrosCatalogoRequestDTO filtros) {

        // Validar cliente e código de acesso
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(ClienteNaoExisteException::new);

        if (codigoAcesso == null || !cliente.getCodigo().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        Plano planoCliente = cliente.getPlano();

        // Obter todos os serviços ativos
        List<Servico> servicos = servicoRepository.findAllByOrderByDisponivelDescNomeAsc().stream().filter(Servico::getAtivo).collect(Collectors.toList());

        List<Servico> servicosFiltrados = aplicarFiltros(servicos, filtros);

        return servicosFiltrados.stream()
                .filter(servico -> ehContravel(servico, planoCliente))
                .map(servico -> {
                    boolean contratable = ehContravel(servico, planoCliente);
                    return new CatalogoCatalogagemResponseDTO(servico, contratable);
                })
                .collect(Collectors.toList());
    }


    private boolean ehContravel(Servico servico, Plano planoCliente) {
        if (!Boolean.TRUE.equals(servico.getDisponivel())) {
            return false;
        }

        Plano planoServico = servico.getPlanoDisponivel();
        if (planoServico == Plano.BASICO) {
            return true; // Disponível para todos
        }

        if (planoServico == Plano.PREMIUM) {
            return planoCliente == Plano.PREMIUM;
        }

        return false;
    }


    private List<Servico> aplicarFiltros(List<Servico> servicos, FiltrosCatalogoRequestDTO filtros) {
        return servicos.stream()
                .filter(servico -> filtroTipoServico(servico, filtros.getTipoServico()))
                .filter(servico -> filtroEmpresa(servico, filtros.getEmpresaNome()))
                .filter(servico -> filtroNivelUrgencia(servico, filtros.getNivelUrgencia()))
                .filter(servico -> filtroPreco(servico, filtros.getPrecoMinimo(), filtros.getPrecoMaximo()))
                .collect(Collectors.toList());
    }

    private boolean filtroTipoServico(Servico servico, Object tipoServico) {
        return tipoServico == null || servico.getTipo().equals(tipoServico);
    }

    private boolean filtroEmpresa(Servico servico, String empresaNome) {
        return empresaNome == null || empresaNome.isEmpty() ||
                servico.getEmpresa().getNomeFantasia().toLowerCase()
                        .contains(empresaNome.toLowerCase());
    }

    private boolean filtroNivelUrgencia(Servico servico, Object nivelUrgencia) {
        return nivelUrgencia == null || servico.getNivelUrgencia().equals(nivelUrgencia);
    }

    private boolean filtroPreco(Servico servico, Double precoMinimo, Double precoMaximo) {
        Double precoServico = servico.getPrecoBase();

        if (precoMinimo != null && precoServico < precoMinimo) {
            return false;
        }

        if (precoMaximo != null && precoServico > precoMaximo) {
            return false;
        }

        return true;
    }
}
