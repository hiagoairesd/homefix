package com.ufcg.psoft.commerce.service.tecnico;

import com.ufcg.psoft.commerce.dto.ClienteResponseDTO;
import com.ufcg.psoft.commerce.dto.TecnicoCreateDTO;
import com.ufcg.psoft.commerce.dto.TecnicoResponseDTO;
import com.ufcg.psoft.commerce.dto.TecnicoUpdateDTO;
import com.ufcg.psoft.commerce.exception.CodigoDeAcessoInvalidoException;
import com.ufcg.psoft.commerce.exception.TecnicoNaoExisteException;
import com.ufcg.psoft.commerce.model.Tecnico;
import com.ufcg.psoft.commerce.repository.TecnicoRepository;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class TecnicoServiceImpl implements TecnicoService{

    @Autowired
    TecnicoRepository tecnicoRepository;

    @Autowired
    ModelMapper modelMapper;

    @Override
    public TecnicoResponseDTO criar(TecnicoCreateDTO tecnicoCreateDTO) {

        Tecnico tecnico = modelMapper.map(tecnicoCreateDTO, Tecnico.class);
        tecnicoRepository.save(tecnico);
        return modelMapper.map(tecnico, TecnicoResponseDTO.class);
    }

    @Override
    public TecnicoResponseDTO alterar(Long id, String codigoAcesso, TecnicoUpdateDTO tecnicoUpdateDTO) {

        Tecnico tecnico = tecnicoRepository.findById(id).orElseThrow(TecnicoNaoExisteException::new);
        if (!tecnico.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }
        modelMapper.map(tecnicoUpdateDTO, tecnico);
        tecnicoRepository.save(tecnico);
        return modelMapper.map(tecnico, TecnicoResponseDTO.class);
    }

    @Override
    public void remover(Long id, String codigoAcesso) {
        Tecnico tecnico = tecnicoRepository.findById(id).orElseThrow(TecnicoNaoExisteException::new);
        if (!tecnico.getCodigoAcesso().equals(codigoAcesso)) {
            throw new CodigoDeAcessoInvalidoException();
        }
        tecnicoRepository.delete(tecnico);

    }

    @Override
    public List<TecnicoResponseDTO> listar() {
        List<Tecnico> tecnicos = tecnicoRepository.findAll();
        return tecnicos.stream()
                .map(TecnicoResponseDTO::new)
                .collect(Collectors.toList());
    }

    @Override
    public TecnicoResponseDTO recuperar(Long id) {
        Tecnico tecnico = tecnicoRepository.findById(id).orElseThrow(TecnicoNaoExisteException::new);
        return new TecnicoResponseDTO(tecnico);
    }
}
