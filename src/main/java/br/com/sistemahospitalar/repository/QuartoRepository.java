package br.com.sistemahospitalar.repository;

import br.com.sistemahospitalar.enums.SituacaoQuarto;
import br.com.sistemahospitalar.enums.TipoQuarto;
import br.com.sistemahospitalar.model.Quarto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface QuartoRepository extends JpaRepository<Quarto, Long> {
    Optional<Quarto> findByNumeroIdentificacao(Integer numeroIdentificacao);
    List<Quarto> findBySituacaoAtual(SituacaoQuarto situacaoAtual);
    List<Quarto> findByTipoQuarto(TipoQuarto tipoQuarto);
}
