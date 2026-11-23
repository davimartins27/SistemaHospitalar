package br.com.sistemahospitalar.repository;

import br.com.sistemahospitalar.enums.SituacaoConsulta;
import br.com.sistemahospitalar.model.Consulta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {
    List<Consulta> findByPaciente_Id(Long pacienteId);
    List<Consulta> findBySituacao(SituacaoConsulta situacao);
}
