package com.ufcg.psoft.commerce.service.empresa;
import com.ufcg.psoft.commerce.dto.EmpresaCreateDTO;
import com.ufcg.psoft.commerce.dto.EmpresaResponseDTO;
import com.ufcg.psoft.commerce.exception.CodigoDeAcessoInvalidoException;
import com.ufcg.psoft.commerce.exception.EmpresaNaoExisteException;
import com.ufcg.psoft.commerce.model.EmpresaPrestadora;
import com.ufcg.psoft.commerce.repository.EmpresaPrestadoraRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmpresaPrestadoraServiceImpl implements EmpresaPrestadoraService {

    @Autowired
    EmpresaPrestadoraRepository empresaRepository;

    @Autowired
    ModelMapper modelMapper;

    @Override
    public EmpresaResponseDTO criar(EmpresaCreateDTO empresaCreateDTO) {
        EmpresaPrestadora empresa =
                modelMapper.map(empresaCreateDTO, EmpresaPrestadora.class);

        empresaRepository.save(empresa);

        return modelMapper.map(empresa, EmpresaResponseDTO.class);
    }

    @Override
    public EmpresaResponseDTO alterar(
            Long id,
            String codigoAcesso,
            EmpresaCreateDTO empresaCreateDTO
    ) {
        EmpresaPrestadora empresa = empresaRepository.findById(id)
                .orElseThrow(EmpresaNaoExisteException::new);

        if (!empresa.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        modelMapper.map(empresaCreateDTO, empresa);
        empresaRepository.save(empresa);

        return modelMapper.map(empresa, EmpresaResponseDTO.class);
    }

    @Override
    public void remover(Long id, String codigoAcesso) {
        EmpresaPrestadora empresa = empresaRepository.findById(id)
                .orElseThrow(EmpresaNaoExisteException::new);

        if (!empresa.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }

        empresaRepository.delete(empresa);
    }

    @Override
    public EmpresaResponseDTO recuperar(Long id) {
        EmpresaPrestadora empresa = empresaRepository.findById(id)
                .orElseThrow(EmpresaNaoExisteException::new);

        return modelMapper.map(empresa, EmpresaResponseDTO.class);
    }

    @Override
    public List<EmpresaResponseDTO> listar() {
        return empresaRepository.findAll()
                .stream()
                .map(empresa -> modelMapper.map(empresa, EmpresaResponseDTO.class))
                .collect(Collectors.toList());
    }
}
