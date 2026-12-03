package br.com.sistemahospitalar;

import br.com.sistemahospitalar.enums.*;
import br.com.sistemahospitalar.exception.ProfissionalIncompativelException;
import br.com.sistemahospitalar.exception.QuartoSemVagasException;
import br.com.sistemahospitalar.model.*;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

class RegrasNegocioDomainTest {

    private Paciente criarPaciente() {
        return new Paciente("Mariana Souza", "123.456.789-00",
                LocalDate.of(1995, 5, 10), "31999990000", "Rua Central, 100", "mariana@email.com");
    }

    @Test
    void consultaDeveRespeitarTransicoesDeSituacao() {
        Paciente paciente = criarPaciente();
        MedicoClinicoGeral medico = new MedicoClinicoGeral("Dr. Lucas", "CRM100", "31988880000", "lucas@hospital.com");
        ConsultaRotina consulta = new ConsultaRotina(
                LocalDate.of(2026, 12, 1), LocalTime.of(9, 0), paciente, medico, "Avaliação anual", null);

        consulta.validar();
        assertEquals(SituacaoConsulta.AGENDADA, consulta.getSituacao());

        consulta.alterarSituacao(SituacaoConsulta.CONFIRMADA);
        consulta.alterarSituacao(SituacaoConsulta.EM_ATENDIMENTO);
        consulta.alterarSituacao(SituacaoConsulta.CONCLUIDA);
        consulta.registrarObservacoesAposConsulta("Paciente saudável.");

        assertEquals(SituacaoConsulta.CONCLUIDA, consulta.getSituacao());
        assertEquals("Paciente saudável.", consulta.getObservacoes());
        assertThrows(IllegalStateException.class, () -> consulta.alterarSituacao(SituacaoConsulta.AGENDADA));
    }

    @Test
    void consultaCanceladaNaoPodeIrParaConcluida() {
        Paciente paciente = criarPaciente();
        MedicoClinicoGeral medico = new MedicoClinicoGeral("Dr. Lucas", "CRM101", "31988880000", "lucas@hospital.com");
        ConsultaRotina consulta = new ConsultaRotina(
                LocalDate.of(2026, 12, 1), LocalTime.of(10, 0), paciente, medico, "Rotina", null);

        consulta.cancelar();
        assertEquals(SituacaoConsulta.CANCELADA, consulta.getSituacao());
        assertThrows(IllegalStateException.class, () -> consulta.alterarSituacao(SituacaoConsulta.CONCLUIDA));
    }

    @Test
    void consultaEspecializadaExigeEspecialidadeCompativelELancaExcecaoPersonalizada() {
        Paciente paciente = criarPaciente();
        MedicoEspecialista cardiologista = new MedicoEspecialista(
                "Dra. Ana", "CRM200", "31977770000", "ana@hospital.com", "Cardiologia");

        ConsultaEspecializada valida = new ConsultaEspecializada(
                LocalDate.of(2026, 12, 2), LocalTime.of(14, 0), paciente, cardiologista,
                "Cardiologia", "Dor no peito", null);
        assertDoesNotThrow(valida::validar);

        ConsultaEspecializada incompativel = new ConsultaEspecializada(
                LocalDate.of(2026, 12, 2), LocalTime.of(15, 0), paciente, cardiologista,
                "Neurologia", "Enxaqueca", null);
        assertThrows(ProfissionalIncompativelException.class, incompativel::validar);
    }

    @Test
    void procedimentoCirurgicoComProfissionalNaoCirurgiaoLancaProfissionalIncompativelException() {
        Paciente paciente = criarPaciente();
        MedicoClinicoGeral clinico = new MedicoClinicoGeral("Dr. Lucas", "CRM105", "31988880000", "lucas@hospital.com");
        ProcedimentoCirurgico cirurgiaInvalida = new ProcedimentoCirurgico(
                paciente, clinico, LocalDateTime.of(2026, 12, 10, 8, 0),
                "Apendicectomia", "Eletiva", "Sala 01", "Jejum", null);

        assertThrows(ProfissionalIncompativelException.class, cirurgiaInvalida::validar);
    }

    @Test
    void medicoClinicoGeralRegistraEncaminhamento() {
        Paciente paciente = criarPaciente();
        MedicoClinicoGeral clinico = new MedicoClinicoGeral("Dr. Lucas", "CRM102", "31988880000", "lucas@hospital.com");

        String registro = clinico.registrarEncaminhamento(paciente, "Cardiologia", "Sopro cardíaco");
        assertTrue(registro.contains("Cardiologia"));
        assertEquals(1, clinico.getEncaminhamentos().size());
    }

    @Test
    void atendimentoEmergenciaControlaPrioridadeEStatus() {
        Paciente paciente = criarPaciente();
        MedicoClinicoGeral clinico = new MedicoClinicoGeral("Dr. Lucas", "CRM103", "31988880000", "lucas@hospital.com");
        AtendimentoEmergencia emergencia = new AtendimentoEmergencia(
                LocalDate.now(), LocalTime.of(11, 30), paciente, clinico,
                PrioridadeEmergencia.CRITICA, "Falta de ar", null);

        emergencia.validar();
        assertEquals(StatusEmergencia.AGUARDANDO_AVALIACAO, emergencia.getStatus());
        assertThrows(IllegalStateException.class, () -> emergencia.concluirAtendimento("Tentativa inválida"));

        emergencia.iniciarAtendimento();
        assertEquals(StatusEmergencia.INICIADO, emergencia.getStatus());

        emergencia.concluirAtendimento("Paciente estabilizado.");
        assertEquals(StatusEmergencia.CONCLUIDO, emergencia.getStatus());
    }

    @Test
    void procedimentoCirurgicoNaoPodeConcluirSemIniciarERegistraNoCirurgiao() {
        Paciente paciente = criarPaciente();
        Cirurgiao cirurgiao = new Cirurgiao(
                "Dr. Rafael", "CRM300", "31966660000", "rafael@hospital.com",
                "Cirurgia Geral", "Especialista em videolaparoscopia");
        ProcedimentoCirurgico cirurgia = new ProcedimentoCirurgico(
                paciente, cirurgiao, LocalDateTime.of(2026, 12, 10, 8, 0),
                "Apendicectomia", "Videolaparoscópica", "Sala 01", "Jejum de 8h", null);

        cirurgia.validar();
        assertEquals(StatusProcedimento.AGENDADO, cirurgia.getStatus());
        assertThrows(IllegalStateException.class, () -> cirurgia.concluirProcedimento("Sem iniciar"));

        cirurgia.iniciarProcedimento();
        assertEquals(StatusProcedimento.EM_ANDAMENTO, cirurgia.getStatus());
        assertNotNull(cirurgia.getDataHoraEfetiva());

        cirurgia.concluirProcedimento("Procedimento sem intercorrências.");
        assertEquals(StatusProcedimento.CONCLUIDO, cirurgia.getStatus());
        assertEquals(1, cirurgiao.getProcedimentosRealizados().size());
        assertTrue(cirurgiao.getProcedimentosRealizados().get(0).contains("Apendicectomia"));
    }

    @Test
    void quartoLotadoLancaQuartoSemVagasExceptionEAltaLiberaLeito() {
        Paciente paciente1 = criarPaciente();
        Paciente paciente2 = new Paciente("João Ferreira", "987.654.321-00",
                LocalDate.of(1985, 3, 20), "31977770000", "Av. Brasil, 20", "joao@email.com");
        MedicoClinicoGeral clinico = new MedicoClinicoGeral("Dr. Lucas", "CRM104", "31988880000", "lucas@hospital.com");

        Quarto utiInvalida = new Quarto(301, 3, 2, TipoQuarto.UTI);
        assertThrows(IllegalArgumentException.class, utiInvalida::validarTipoECapacidade);

        Quarto apartamento = new Quarto(205, 2, 1, TipoQuarto.APARTAMENTO);
        apartamento.validarTipoECapacidade();
        assertTrue(apartamento.verificarDisponibilidade());

        Internacao internacao1 = new Internacao(
                paciente1, clinico, apartamento, LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 5), "Observação pós-operatória");
        internacao1.registrar();

        assertEquals(SituacaoQuarto.OCUPADO, apartamento.getSituacaoAtual());
        assertFalse(apartamento.verificarDisponibilidade());

        // Tentativa de internar segundo paciente em quarto lotado deve lançar QuartoSemVagasException
        Internacao internacao2 = new Internacao(
                paciente2, clinico, apartamento, LocalDate.of(2026, 12, 2),
                LocalDate.of(2026, 12, 6), "Tentativa em quarto cheio");
        assertThrows(QuartoSemVagasException.class, internacao2::registrar);

        // Alta libera vaga e atualiza disponibilidade
        internacao1.registrarAlta();
        assertEquals(SituacaoInternacao.ALTA, internacao1.getSituacao());
        assertNotNull(internacao1.getDataEfetivaAlta());
        assertEquals(SituacaoQuarto.DISPONIVEL, apartamento.getSituacaoAtual());
        assertTrue(apartamento.verificarDisponibilidade());
    }
}
