package br.com.sistemahospitalar.repository;

import br.com.sistemahospitalar.model.HistoricoMedico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface HistoricoMedicoRepository extends JpaRepository<HistoricoMedico, Long> {
    Optional<HistoricoMedico> findByPaciente_Id(Long pacienteId);
}
