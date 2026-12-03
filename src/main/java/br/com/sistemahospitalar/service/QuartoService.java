package br.com.sistemahospitalar.service;

import br.com.sistemahospitalar.enums.SituacaoInternacao;
import br.com.sistemahospitalar.enums.SituacaoQuarto;
import br.com.sistemahospitalar.enums.TipoQuarto;
import br.com.sistemahospitalar.exception.RecursoNaoEncontradoException;
import br.com.sistemahospitalar.model.Quarto;
import br.com.sistemahospitalar.repository.InternacaoRepository;
import br.com.sistemahospitalar.repository.QuartoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.function.Predicate;

@Service
public class QuartoService {

    private final QuartoRepository quartoRepository;
    private final InternacaoRepository internacaoRepository;

    public QuartoService(QuartoRepository quartoRepository, InternacaoRepository internacaoRepository) {
        this.quartoRepository = quartoRepository;
        this.internacaoRepository = internacaoRepository;
    }

    public List<Quarto> listar() {
        return quartoRepository.findAll();
    }

    // Método genérico de filtragem de quartos usando Interface Funcional Predicate<Quarto>
    public List<Quarto> filtrarQuartos(Predicate<Quarto> criterio) {
        return quartoRepository.findAll().stream()
                .filter(criterio)
                .toList();
    }

    // Método genérico de contagem de quartos usando Interface Funcional Predicate<Quarto>
    public long contarQuartos(Predicate<Quarto> criterio) {
        return quartoRepository.findAll().stream()
                .filter(criterio)
                .count();
    }

    public List<Quarto> listarDisponiveis() {
        return filtrarQuartos(Quarto::verificarDisponibilidade);
    }

    public List<Quarto> listarPorTipo(TipoQuarto tipoQuarto) {
        return filtrarQuartos(q -> q.getTipoQuarto() == tipoQuarto);
    }

    public Quarto buscar(Long id) {
        return quartoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Quarto não encontrado."));
    }

    @Transactional
    public Quarto cadastrar(Quarto quarto) {
        if (quartoRepository.findByNumeroIdentificacao(quarto.getNumeroIdentificacao()).isPresent()) {
            throw new IllegalArgumentException("Já existe um quarto cadastrado com esse número.");
        }
        quarto.setId(null);
        quarto.setOcupacaoAtual(0);
        quarto.validarTipoECapacidade();
        if (quarto.getSituacaoAtual() == null) {
            quarto.setSituacaoAtual(SituacaoQuarto.DISPONIVEL);
        }
        return quartoRepository.save(quarto);
    }

    @Transactional
    public Quarto atualizar(Long id, Quarto dados) {
        Quarto quarto = buscar(id);
        long ocupacaoAtiva = internacaoRepository.countByQuarto_IdAndSituacao(id, SituacaoInternacao.ATIVA);

        if (dados.getCapacidadeMaxima() == null || dados.getCapacidadeMaxima() < ocupacaoAtiva) {
            throw new IllegalArgumentException(
                    "A capacidade máxima não pode ser menor que a quantidade de pacientes internados.");
        }

        quartoRepository.findByNumeroIdentificacao(dados.getNumeroIdentificacao()).ifPresent(outro -> {
            if (!outro.getId().equals(id)) {
                throw new IllegalArgumentException("Já existe outro quarto com esse número de identificação.");
            }
        });

        quarto.setNumeroIdentificacao(dados.getNumeroIdentificacao());
        quarto.setAndar(dados.getAndar());
        quarto.setCapacidadeMaxima(dados.getCapacidadeMaxima());
        quarto.setTipoQuarto(dados.getTipoQuarto());
        quarto.setOcupacaoAtual((int) ocupacaoAtiva);
        quarto.validarTipoECapacidade();

        if (dados.getSituacaoAtual() != null) {
            quarto.atualizarSituacao(dados.getSituacaoAtual());
        } else {
            quarto.atualizarSituacaoPorOcupacao();
        }

        return quartoRepository.save(quarto);
    }

    @Transactional
    public Quarto alterarSituacao(Long id, SituacaoQuarto novaSituacao) {
        Quarto quarto = buscar(id);
        quarto.atualizarSituacao(novaSituacao);
        return quartoRepository.save(quarto);
    }

    @Transactional
    public void excluir(Long id) {
        Quarto quarto = buscar(id);
        long ocupacaoAtiva = internacaoRepository.countByQuarto_IdAndSituacao(id, SituacaoInternacao.ATIVA);
        if (ocupacaoAtiva > 0) {
            throw new IllegalStateException("Não é possível excluir um quarto com internação ativa.");
        }
        quartoRepository.delete(quarto);
    }
}
