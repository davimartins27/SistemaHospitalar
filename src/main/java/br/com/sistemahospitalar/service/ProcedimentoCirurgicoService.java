package br.com.sistemahospitalar.service;

import br.com.sistemahospitalar.enums.SituacaoConsulta;
import br.com.sistemahospitalar.enums.StatusProcedimento;
import br.com.sistemahospitalar.exception.RecursoNaoEncontradoException;
import br.com.sistemahospitalar.model.*;
import br.com.sistemahospitalar.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class ProcedimentoCirurgicoService {

    private final ProcedimentoCirurgicoRepository procedimentoRepository;
    private final PacienteRepository pacienteRepository;
    private final ProfissionalRepository profissionalRepository;
    private final ConsultaRepository consultaRepository;

    public ProcedimentoCirurgicoService(ProcedimentoCirurgicoRepository procedimentoRepository,
                                        PacienteRepository pacienteRepository,
                                        ProfissionalRepository profissionalRepository,
                                        ConsultaRepository consultaRepository) {
        this.procedimentoRepository = procedimentoRepository;
        this.pacienteRepository = pacienteRepository;
        this.profissionalRepository = profissionalRepository;
        this.consultaRepository = consultaRepository;
    }

    public List<ProcedimentoCirurgico> listar() {
        return procedimentoRepository.findAll();
    }

    public List<ProcedimentoCirurgico> listarPorStatus(StatusProcedimento status) {
        return procedimentoRepository.findByStatus(status);
    }

    public ProcedimentoCirurgico buscar(Long id) {
        return procedimentoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Procedimento cirúrgico não encontrado."));
    }

    @Transactional
    public ProcedimentoCirurgico agendar(Long pacienteId, Long cirurgiaoId, LocalDateTime dataHoraPrevista,
                                         String descricao, String tipoCirurgia,
                                         String observacoesPreOperatorias, String observacoes) {
        Paciente paciente = pacienteRepository.findById(pacienteId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Paciente não encontrado."));
        ProfissionalSaude profissional = profissionalRepository.findById(cirurgiaoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cirurgião não encontrado."));

        ProcedimentoCirurgico procedimento = new ProcedimentoCirurgico();
        procedimento.setPaciente(paciente);
        procedimento.setProfissionalResponsavel(profissional);
        procedimento.setDataHoraPrevista(dataHoraPrevista);
        procedimento.setDescricao(descricao);
        procedimento.setTipoCirurgia(tipoCirurgia);
        procedimento.setObservacoesPreOperatorias(observacoesPreOperatorias);
        procedimento.setObservacoes(observacoes);

        procedimento.validar();
        verificarConflitoHorario(profissional.getId(), procedimento.getData(), procedimento.getHorario());

        return procedimentoRepository.save(procedimento);
    }

    @Transactional
    public ProcedimentoCirurgico iniciar(Long id) {
        ProcedimentoCirurgico procedimento = buscar(id);
        procedimento.iniciarProcedimento();
        return procedimentoRepository.save(procedimento);
    }

    @Transactional
    public ProcedimentoCirurgico concluir(Long id, String observacoesPosOperatorias) {
        ProcedimentoCirurgico procedimento = buscar(id);
        procedimento.concluirProcedimento(observacoesPosOperatorias);
        if (procedimento.getProfissionalResponsavel() instanceof Cirurgiao cirurgiao) {
            profissionalRepository.save(cirurgiao);
        }
        return procedimentoRepository.save(procedimento);
    }

    @Transactional
    public ProcedimentoCirurgico cancelar(Long id) {
        ProcedimentoCirurgico procedimento = buscar(id);
        procedimento.cancelarProcedimento();
        return procedimentoRepository.save(procedimento);
    }

    @Transactional
    public ProcedimentoCirurgico alterarStatus(Long id, StatusProcedimento novoStatus) {
        ProcedimentoCirurgico procedimento = buscar(id);
        procedimento.alterarStatus(novoStatus);
        if (novoStatus == StatusProcedimento.CONCLUIDO
                && procedimento.getProfissionalResponsavel() instanceof Cirurgiao cirurgiao) {
            profissionalRepository.save(cirurgiao);
        }
        return procedimentoRepository.save(procedimento);
    }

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
