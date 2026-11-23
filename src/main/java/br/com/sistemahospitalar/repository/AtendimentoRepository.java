package br.com.sistemahospitalar.repository;

import br.com.sistemahospitalar.model.Atendimento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AtendimentoRepository extends JpaRepository<Atendimento, Long> {
    List<Atendimento> findByPaciente_Id(Long pacienteId);
}
