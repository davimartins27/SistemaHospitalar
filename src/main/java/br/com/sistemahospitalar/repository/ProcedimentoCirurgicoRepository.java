package br.com.sistemahospitalar.repository;

import br.com.sistemahospitalar.enums.StatusProcedimento;
import br.com.sistemahospitalar.model.ProcedimentoCirurgico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProcedimentoCirurgicoRepository extends JpaRepository<ProcedimentoCirurgico, Long> {
    List<ProcedimentoCirurgico> findByStatus(StatusProcedimento status);
    List<ProcedimentoCirurgico> findByPaciente_Id(Long pacienteId);
}
