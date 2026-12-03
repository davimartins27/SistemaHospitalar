package br.com.sistemahospitalar.service;

import br.com.sistemahospitalar.enums.StatusProcedimento;
import br.com.sistemahospitalar.exception.AtendimentoIndisponivelException;
import br.com.sistemahospitalar.exception.RecursoNaoEncontradoException;
import br.com.sistemahospitalar.model.*;
import br.com.sistemahospitalar.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.function.Predicate;

@Service
public class ProcedimentoCirurgicoService {

    private final ProcedimentoCirurgicoRepository procedimentoRepository;
    private final PacienteRepository pacienteRepository;
    private final ProfissionalRepository profissionalRepository;
    private final ConsultaService consultaService;

    public ProcedimentoCirurgicoService(ProcedimentoCirurgicoRepository procedimentoRepository,
                                        PacienteRepository pacienteRepository,
                                        ProfissionalRepository profissionalRepository,
                                        ConsultaService consultaService) {
        this.procedimentoRepository = procedimentoRepository;
        this.pacienteRepository = pacienteRepository;
        this.profissionalRepository = profissionalRepository;
        this.consultaService = consultaService;
    }

    public List<ProcedimentoCirurgico> listar() {
        return procedimentoRepository.findAll();
    }

    public List<ProcedimentoCirurgico> filtrarProcedimentos(Predicate<ProcedimentoCirurgico> criterio) {
        return procedimentoRepository.findAll().stream()
                .filter(criterio)
                .toList();
    }

    public List<ProcedimentoCirurgico> listarPorStatus(StatusProcedimento status) {
        return filtrarProcedimentos(p -> p.getStatus() == status);
    }

    public ProcedimentoCirurgico buscar(Long id) {
        return procedimentoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Procedimento cirúrgico não encontrado."));
    }

    @Transactional
    public ProcedimentoCirurgico agendar(Long pacienteId, Long cirurgiaoId, LocalDateTime dataHoraPrevista,
                                         String descricao, String tipoCirurgia, String salaCirurgica,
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
        procedimento.setSalaCirurgica(salaCirurgica != null ? salaCirurgica.trim() : null);
        procedimento.setObservacoesPreOperatorias(observacoesPreOperatorias);
        procedimento.setObservacoes(observacoes);

        // Valida regras do domínio e compatibilidade do cirurgião (ProfissionalIncompativelException)
        procedimento.validar();

        // Valida conflitos de profissional e paciente (AtendimentoIndisponivelException)
        consultaService.validarDisponibilidadeAgendamento(
                paciente.getId(), profissional, procedimento.getData(), procedimento.getHorario());

        // Valida reserva da sala cirúrgica no mesmo período (AtendimentoIndisponivelException)
        validarReservaSalaCirurgica(procedimento.getSalaCirurgica(), procedimento.getData(), procedimento.getHorario());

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

    // Regra Sprint 3: impede reservar a mesma sala cirúrgica para dois procedimentos ativos no mesmo período
    private void validarReservaSalaCirurgica(String salaCirurgica, LocalDate data, LocalTime horario) {
        Predicate<ProcedimentoCirurgico> salaOcupada = p -> p.estaAtivo()
                && p.getSalaCirurgica() != null
                && p.getSalaCirurgica().equalsIgnoreCase(salaCirurgica)
                && p.getData().equals(data)
                && p.getHorario().equals(horario);

        if (!filtrarProcedimentos(salaOcupada).isEmpty()) {
            throw new AtendimentoIndisponivelException(
                    "A sala cirúrgica '" + salaCirurgica + "' já está reservada para outro procedimento em "
                            + data + " às " + horario + ".");
        }
    }
}
