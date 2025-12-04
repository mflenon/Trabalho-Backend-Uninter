package br.com.vidaplus.sghss.repository;

import br.com.vidaplus.sghss.model.Professional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ProfessionalRepository extends JpaRepository<Professional, UUID> {
    
    // AGORA SIM: Declaramos o método com o nome novo
    boolean existsByRegisterNumber(String registerNumber);
}