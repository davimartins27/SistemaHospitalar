package br.com.sistemahospitalar.service;

import br.com.sistemahospitalar.enums.SituacaoInternacao;
import br.com.sistemahospitalar.exception.RecursoNaoEncontradoException;
import br.com.sistemahospitalar.model.Internacao;
import br.com.sistemahospitalar.model.Paciente;
import br.com.sistemahospitalar.model.ProfissionalSaude;
import br.com.sistemahospitalar.model.Quarto;
import br.com.sistemahospitalar.repository.InternacaoRepository;
import br.com.sistemahospitalar.repository.PacienteRepository;
import br.com.sistemahospitalar.repository.ProfissionalRepository;
import br.com.sistemahospitalar.repository.QuartoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.function.Predicate;

@Service
public class InternacaoService {

    private final InternacaoRepository internacaoRepository;
    private final PacienteRepository pacienteRepository;
    private final ProfissionalRepository profissionalRepository;
    private final QuartoRepository quartoRepository;

    public InternacaoService(InternacaoRepository internacaoRepository,
                             PacienteRepository pacienteRepository,
                             ProfissionalRepository profissionalRepository,
                             QuartoRepository quartoRepository) {
        this.internacaoRepository = internacaoRepository;
        this.pacienteRepository = pacienteRepository;
        this.profissionalRepository = profissionalRepository;
        this.quartoRepository = quartoRepository;
    }

    public List<Internacao> listar() {
        return internacaoRepository.findAll();
    }

    // Método genérico de filtragem de internações usando Interface Funcional Predicate<Internacao>
    public List<Internacao> filtrarInternacoes(Predicate<Internacao> criterio) {
        return internacaoRepository.findAll().stream()
                .filter(criterio)
                .toList();
    }

    public List<Internacao> listarAtivas() {
        return filtrarInternacoes(i -> i.getSituacao() == SituacaoInternacao.ATIVA);
    }

    public List<Internacao> listarHistoricoPorPaciente(Long pacienteId) {
        return filtrarInternacoes(i -> i.getPaciente().getId().equals(pacienteId));
    }

    public Internacao buscar(Long id) {
        return internacaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Internação não encontrada."));
    }

    @Transactional
    public Internacao registrar(Long pacienteId, Long profissionalId, Long quartoId,
                                LocalDate dataEntrada, LocalDate dataPrevistaAlta, String observacoes) {
        Paciente paciente = pacienteRepository.findById(pacienteId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Paciente não encontrado."));
        ProfissionalSaude profissional = profissionalRepository.findById(profissionalId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Profissional de saúde não encontrado."));
        Quarto quarto = quartoRepository.findById(quartoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Quarto não encontrado."));

        // Regra Sprint 3: impede internações simultâneas para um mesmo paciente
        if (internacaoRepository.existsByPaciente_IdAndSituacao(pacienteId, SituacaoInternacao.ATIVA)) {
            throw new IllegalStateException(
                    "O paciente " + paciente.getNome() + " já possui uma internação ativa.");
        }

        // Garante sincronização da ocupação atual antes de validar vagas (lança QuartoSemVagasException)
        long ocupacaoAtiva = internacaoRepository.countByQuarto_IdAndSituacao(quarto.getId(), SituacaoInternacao.ATIVA);
        quarto.setOcupacaoAtual((int) ocupacaoAtiva);
        quarto.atualizarSituacaoPorOcupacao();

        Internacao internacao = new Internacao(
                paciente,
                profissional,
                quarto,
                dataEntrada != null ? dataEntrada : LocalDate.now(),
                dataPrevistaAlta,
                observacoes
        );
        internacao.registrar();

        quartoRepository.save(quarto);
        return internacaoRepository.save(internacao);
    }

    @Transactional
    public Internacao registrarAlta(Long id) {
        Internacao internacao = buscar(id);
        internacao.registrarAlta();
        quartoRepository.save(internacao.getQuarto());
        return internacaoRepository.save(internacao);
    }

    @Transactional
    public Internacao atualizarObservacoes(Long id, String observacoes) {
        Internacao internacao = buscar(id);
        internacao.atualizarObservacoes(observacoes);
        return internacaoRepository.save(internacao);
    }
}
