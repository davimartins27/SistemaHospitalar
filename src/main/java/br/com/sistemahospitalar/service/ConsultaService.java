package br.com.sistemahospitalar.service;

import br.com.sistemahospitalar.enums.SituacaoConsulta;
import br.com.sistemahospitalar.exception.AtendimentoIndisponivelException;
import br.com.sistemahospitalar.exception.RecursoNaoEncontradoException;
import br.com.sistemahospitalar.model.*;
import br.com.sistemahospitalar.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.function.Predicate;

@Service
public class ConsultaService {

    private final ConsultaRepository consultaRepository;
    private final AtendimentoRepository atendimentoRepository;
    private final PacienteRepository pacienteRepository;
    private final ProfissionalRepository profissionalRepository;

    public ConsultaService(ConsultaRepository consultaRepository,
                           AtendimentoRepository atendimentoRepository,
                           PacienteRepository pacienteRepository,
                           ProfissionalRepository profissionalRepository) {
        this.consultaRepository = consultaRepository;
        this.atendimentoRepository = atendimentoRepository;
        this.pacienteRepository = pacienteRepository;
        this.profissionalRepository = profissionalRepository;
    }

    public List<Consulta> listar() {
        return consultaRepository.findAll();
    }

    // Método genérico de filtragem de consultas usando Interface Funcional Predicate<Consulta>
    public List<Consulta> filtrarConsultas(Predicate<Consulta> criterio) {
        return consultaRepository.findAll().stream()
                .filter(criterio)
                .toList();
    }

    // Método genérico de filtragem polimórfica de atendimentos usando Predicate<Atendimento>
    public List<Atendimento> filtrarAtendimentos(Predicate<Atendimento> criterio) {
        return atendimentoRepository.findAll().stream()
                .filter(criterio)
                .toList();
    }

    public List<Consulta> listarPorSituacao(SituacaoConsulta situacao) {
        return filtrarConsultas(c -> c.getSituacao() == situacao);
    }

    public List<Consulta> listarPorProfissional(Long profissionalId) {
        return filtrarConsultas(c -> c.getProfissionalResponsavel().getId().equals(profissionalId));
    }

    public List<Consulta> listarPorPaciente(Long pacienteId) {
        return filtrarConsultas(c -> c.getPaciente().getId().equals(pacienteId));
    }

    public List<Atendimento> listarTodosAtendimentos() {
        return filtrarAtendimentos(a -> true);
    }

    public List<Atendimento> listarAtendimentosPorPaciente(Long pacienteId) {
        return filtrarAtendimentos(a -> a.getPaciente().getId().equals(pacienteId));
    }

    public List<Atendimento> listarAtendimentosPorSituacao(String situacao) {
        return filtrarAtendimentos(a -> a.getSituacaoAtualTexto().equalsIgnoreCase(situacao.trim()));
    }

    public Consulta buscar(Long id) {
        return consultaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Consulta não encontrada."));
    }

    @Transactional
    public Consulta agendar(String modalidade, Long pacienteId, Long profissionalId,
                            LocalDate data, LocalTime horario, String motivo,
                            String especialidade, String observacoes) {
        if (modalidade == null || modalidade.isBlank()) {
            throw new IllegalArgumentException("Informe a modalidade da consulta (ROTINA ou ESPECIALIZADA).");
        }

        Paciente paciente = pacienteRepository.findById(pacienteId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Paciente não encontrado."));
        ProfissionalSaude profissional = profissionalRepository.findById(profissionalId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Profissional de saúde não encontrado."));

        Consulta consulta;
        switch (modalidade.trim().toUpperCase()) {
            case "ROTINA" -> consulta = new ConsultaRotina(data, horario, paciente, profissional, motivo, observacoes);
            case "ESPECIALIZADA" -> consulta = new ConsultaEspecializada(
                    data, horario, paciente, profissional, especialidade, motivo, observacoes);
            default -> throw new IllegalArgumentException(
                    "Modalidade de consulta inválida. Utilize ROTINA ou ESPECIALIZADA.");
        }

        // Aciona validação polimórfica (lança ProfissionalIncompativelException se incompatível)
        consulta.validar();
        // Valida disponibilidade do profissional e conflitos simultâneos de profissional/paciente
        validarDisponibilidadeAgendamento(paciente.getId(), profissional, data, horario);

        return consultaRepository.save(consulta);
    }

    @Transactional
    public Consulta alterarSituacao(Long id, SituacaoConsulta novaSituacao) {
        Consulta consulta = buscar(id);
        consulta.alterarSituacao(novaSituacao);
        return consultaRepository.save(consulta);
    }

    @Transactional
    public Consulta registrarObservacoes(Long id, String observacoes) {
        Consulta consulta = buscar(id);
        consulta.registrarObservacoesAposConsulta(observacoes);
        return consultaRepository.save(consulta);
    }

    // Regra de negócio Sprint 3: verifica disponibilidade do profissional e conflitos simultâneos
    public void validarDisponibilidadeAgendamento(Long pacienteId, ProfissionalSaude profissional,
                                                  LocalDate data, LocalTime horario) {
        if (!profissional.verificarDisponibilidade()) {
            throw new AtendimentoIndisponivelException(
                    "O profissional " + profissional.getNome() + " não está disponível para agendamentos.");
        }

        Predicate<Atendimento> conflitoProfissional = a -> a.estaAtivo()
                && a.getProfissionalResponsavel().getId().equals(profissional.getId())
                && a.getData().equals(data)
                && a.getHorario().equals(horario);

        if (!filtrarAtendimentos(conflitoProfissional).isEmpty()) {
            throw new AtendimentoIndisponivelException(
                    "O profissional já possui outro atendimento agendado para " + data + " às " + horario + ".");
        }

        Predicate<Atendimento> conflitoPaciente = a -> a.estaAtivo()
                && a.getPaciente().getId().equals(pacienteId)
                && a.getData().equals(data)
                && a.getHorario().equals(horario);

        if (!filtrarAtendimentos(conflitoPaciente).isEmpty()) {
            throw new AtendimentoIndisponivelException(
                    "O paciente já possui outro atendimento simultâneo agendado para " + data + " às " + horario + ".");
        }
    }
}
