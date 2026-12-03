package br.com.sistemahospitalar.repository;

import br.com.sistemahospitalar.enums.SituacaoInternacao;
import br.com.sistemahospitalar.model.Internacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InternacaoRepository extends JpaRepository<Internacao, Long> {
    long countByQuarto_IdAndSituacao(Long quartoId, SituacaoInternacao situacao);
    boolean existsByPaciente_IdAndSituacao(Long pacienteId, SituacaoInternacao situacao);
    List<Internacao> findByPaciente_Id(Long pacienteId);
    List<Internacao> findBySituacao(SituacaoInternacao situacao);
}
