package com.ufcg.psoft.commerce.repository;
import com.ufcg.psoft.commerce.model.EmpresaPrestadora;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface EmpresaPrestadoraRepository
        extends JpaRepository<EmpresaPrestadora, Long> {

    Optional<EmpresaPrestadora> findByCnpj(String cnpj);
}