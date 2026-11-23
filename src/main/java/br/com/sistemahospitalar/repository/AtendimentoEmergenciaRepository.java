package br.com.sistemahospitalar.repository;

import br.com.sistemahospitalar.enums.StatusEmergencia;
import br.com.sistemahospitalar.model.AtendimentoEmergencia;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AtendimentoEmergenciaRepository extends JpaRepository<AtendimentoEmergencia, Long> {
    List<AtendimentoEmergencia> findByStatus(StatusEmergencia status);
    List<AtendimentoEmergencia> findByPaciente_Id(Long pacienteId);
}
