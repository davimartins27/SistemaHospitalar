package br.com.sistemahospitalar.service;

import br.com.sistemahospitalar.enums.SituacaoConsulta;
import br.com.sistemahospitalar.enums.StatusProcedimento;
import br.com.sistemahospitalar.exception.RecursoNaoEncontradoException;
import br.com.sistemahospitalar.model.*;
import br.com.sistemahospitalar.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class ConsultaService {

    private final ConsultaRepository consultaRepository;
    private final AtendimentoRepository atendimentoRepository;
    private final PacienteRepository pacienteRepository;
    private final ProfissionalRepository profissionalRepository;
    private final ProcedimentoCirurgicoRepository procedimentoRepository;

    public ConsultaService(ConsultaRepository consultaRepository,
                           AtendimentoRepository atendimentoRepository,
                           PacienteRepository pacienteRepository,
                           ProfissionalRepository profissionalRepository,
                           ProcedimentoCirurgicoRepository procedimentoRepository) {
        this.consultaRepository = consultaRepository;
        this.atendimentoRepository = atendimentoRepository;
        this.pacienteRepository = pacienteRepository;
        this.profissionalRepository = profissionalRepository;
        this.procedimentoRepository = procedimentoRepository;
    }

    public List<Consulta> listar() {
        return consultaRepository.findAll();
    }

    public List<Consulta> listarPorSituacao(SituacaoConsulta situacao) {
        return consultaRepository.findBySituacao(situacao);
    }

    public List<Atendimento> listarTodosAtendimentos() {
        return atendimentoRepository.findAll();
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

        // Aciona a validação polimórfica de Atendimento e ProfissionalSaude
        consulta.validar();
        verificarConflitoHorario(profissional.getId(), data, horario);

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

    // Impede que o mesmo profissional tenha dois atendimentos ativos no mesmo dia e horário
    private void verificarConflitoHorario(Long profissionalId, LocalDate data, LocalTime horario) {
        boolean consultaAtiva = consultaRepository.findAll().stream()
                .anyMatch(c -> c.getProfissionalResponsavel().getId().equals(profissionalId)
                        && c.getData().equals(data)
                        && c.getHorario().equals(horario)
                        && (c.getSituacao() == SituacaoConsulta.AGENDADA
                        || c.getSituacao() == SituacaoConsulta.CONFIRMADA
                        || c.getSituacao() == SituacaoConsulta.EM_ATENDIMENTO));

        boolean cirurgiaAtiva = procedimentoRepository.findAll().stream()
                .anyMatch(p -> p.getProfissionalResponsavel().getId().equals(profissionalId)
                        && p.getData().equals(data)
                        && p.getHorario().equals(horario)
                        && (p.getStatus() == StatusProcedimento.AGENDADO
                        || p.getStatus() == StatusProcedimento.EM_ANDAMENTO));

        if (consultaAtiva || cirurgiaAtiva) {
            throw new IllegalStateException("O profissional já possui um atendimento ativo nesse dia e horário.");
        }
    }
}
