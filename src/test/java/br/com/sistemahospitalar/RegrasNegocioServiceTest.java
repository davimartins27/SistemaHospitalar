package br.com.sistemahospitalar;

import br.com.sistemahospitalar.enums.*;
import br.com.sistemahospitalar.exception.AtendimentoIndisponivelException;
import br.com.sistemahospitalar.exception.ProfissionalIncompativelException;
import br.com.sistemahospitalar.exception.QuartoSemVagasException;
import br.com.sistemahospitalar.model.*;
import br.com.sistemahospitalar.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
class RegrasNegocioServiceTest {

    @Autowired
    private PacienteService pacienteService;

    @Autowired
    private ProfissionalService profissionalService;

    @Autowired
    private ConsultaService consultaService;

    @Autowired
    private AtendimentoEmergenciaService emergenciaService;

    @Autowired
    private ProcedimentoCirurgicoService procedimentoService;

    @Autowired
    private QuartoService quartoService;

    @Autowired
    private InternacaoService internacaoService;

    @Autowired
    private IndicadoresService indicadoresService;

    @Test
    void deveBloquearConflitoDeHorarioDoProfissionalEDoPaciente() {
        Paciente p1 = pacienteService.cadastrar(new Paciente("Mariana", "111.111.111-11",
                LocalDate.of(1990, 1, 1), "31999990001", "Rua A", "m@email.com"));
        Paciente p2 = pacienteService.cadastrar(new Paciente("João", "222.222.222-22",
                LocalDate.of(1985, 2, 2), "31999990002", "Rua B", "j@email.com"));

        ProfissionalSaude clinico1 = profissionalService.cadastrar("CLINICO_GERAL", "Dr. Lucas",
                "CRM-101", "31988880001", "lucas@hospital.com", null, null, null);
        ProfissionalSaude clinico2 = profissionalService.cadastrar("CLINICO_GERAL", "Dra. Paula",
                "CRM-102", "31988880002", "paula@hospital.com", null, null, null);

        LocalDate data = LocalDate.of(2026, 12, 10);
        LocalTime hora = LocalTime.of(9, 0);

        // Agendamento válido
        consultaService.agendar("ROTINA", p1.getId(), clinico1.getId(), data, hora, "Check-up", null, null);

        // Conflito de horário do mesmo profissional (com outro paciente)
        assertThrows(AtendimentoIndisponivelException.class, () ->
                consultaService.agendar("ROTINA", p2.getId(), clinico1.getId(), data, hora, "Rotina", null, null));

        // Conflito simultâneo do mesmo paciente (com outro profissional)
        assertThrows(AtendimentoIndisponivelException.class, () ->
                consultaService.agendar("ROTINA", p1.getId(), clinico2.getId(), data, hora, "Outro exame", null, null));

        // Profissional marcado como indisponível também lança AtendimentoIndisponivelException
        profissionalService.atualizar(clinico2.getId(), "Dra. Paula", "31988880002", "paula@hospital.com",
                false, null, null, null);
        assertThrows(AtendimentoIndisponivelException.class, () ->
                consultaService.agendar("ROTINA", p2.getId(), clinico2.getId(), data, LocalTime.of(11, 0), "Rotina", null, null));
    }

    @Test
    void deveBloquearReservaDuplicadaDeSalaCirurgicaEProfissionalNaoHabilitado() {
        Paciente p1 = pacienteService.cadastrar(new Paciente("Carla", "333.333.333-33",
                LocalDate.of(1992, 3, 3), "31999990003", "Rua C", "c@email.com"));
        Paciente p2 = pacienteService.cadastrar(new Paciente("Pedro", "444.444.444-44",
                LocalDate.of(1988, 4, 4), "31999990004", "Rua D", "p@email.com"));

        ProfissionalSaude cirurgiao1 = profissionalService.cadastrar("CIRURGIAO", "Dr. Rafael",
                "CRM-201", "31988880003", "rafael@hospital.com", null, "Geral", "Videolaparoscopia");
        ProfissionalSaude cirurgiao2 = profissionalService.cadastrar("CIRURGIAO", "Dra. Sofia",
                "CRM-202", "31988880004", "sofia@hospital.com", null, "Ortopédica", "Artroscopia");
        ProfissionalSaude especialista = profissionalService.cadastrar("ESPECIALISTA", "Dr. Bruno",
                "CRM-203", "31988880005", "bruno@hospital.com", "Cardiologia", null, null);

        LocalDateTime horario = LocalDateTime.of(2026, 12, 15, 8, 30);

        // Profissional não cirurgião tentando agendar cirurgia -> ProfissionalIncompativelException
        assertThrows(ProfissionalIncompativelException.class, () ->
                procedimentoService.agendar(p1.getId(), especialista.getId(), horario,
                        "Cirurgia cardíaca", "Eletiva", "Sala 01", "Jejum", null));

        // Agendamento válido na Sala 01
        procedimentoService.agendar(p1.getId(), cirurgiao1.getId(), horario,
                "Apendicectomia", "Eletiva", "Sala 01", "Jejum", null);

        // Outro cirurgião e outro paciente tentando reservar a mesma Sala 01 no mesmo horário -> AtendimentoIndisponivelException
        assertThrows(AtendimentoIndisponivelException.class, () ->
                procedimentoService.agendar(p2.getId(), cirurgiao2.getId(), horario,
                        "Artroscopia", "Eletiva", "Sala 01", "Jejum", null));

        // Outra sala no mesmo horário com outro cirurgião e outro paciente deve funcionar
        assertDoesNotThrow(() ->
                procedimentoService.agendar(p2.getId(), cirurgiao2.getId(), horario,
                        "Artroscopia", "Eletiva", "Sala 02", "Jejum", null));
    }

    @Test
    void deveControlarVagasDoQuartoBloquearInternacaoSimultaneaEAtualizarVagaNaAlta() {
        Paciente p1 = pacienteService.cadastrar(new Paciente("Lucas", "555.555.555-55",
                LocalDate.of(1993, 5, 5), "31999990005", "Rua E", "l@email.com"));
        Paciente p2 = pacienteService.cadastrar(new Paciente("Beatriz", "666.666.666-66",
                LocalDate.of(1994, 6, 6), "31999990006", "Rua F", "b@email.com"));
        ProfissionalSaude medico = profissionalService.cadastrar("CLINICO_GERAL", "Dra. Ana",
                "CRM-301", "31988880006", "ana@hospital.com", null, null, null);

        Quarto quarto1 = quartoService.cadastrar(new Quarto(101, 1, 1, TipoQuarto.APARTAMENTO));
        Quarto quarto2 = quartoService.cadastrar(new Quarto(102, 1, 2, TipoQuarto.ENFERMARIA));

        // Internação válida ocupa o quarto 101
        Internacao int1 = internacaoService.registrar(p1.getId(), medico.getId(), quarto1.getId(),
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 4), "Observação");
        assertEquals(SituacaoQuarto.OCUPADO, quartoService.buscar(quarto1.getId()).getSituacaoAtual());

        // Tentar internar p2 no quarto 101 lotado -> QuartoSemVagasException
        assertThrows(QuartoSemVagasException.class, () ->
                internacaoService.registrar(p2.getId(), medico.getId(), quarto1.getId(),
                        LocalDate.of(2026, 12, 2), LocalDate.of(2026, 12, 5), "Sem vaga"));

        // Tentar internar p1 simultaneamente no quarto 102 disponível -> bloqueado
        assertThrows(IllegalStateException.class, () ->
                internacaoService.registrar(p1.getId(), medico.getId(), quarto2.getId(),
                        LocalDate.of(2026, 12, 2), LocalDate.of(2026, 12, 5), "Simultânea"));

        // Registrar alta libera o quarto 101 e registra data de saída
        Internacao alta = internacaoService.registrarAlta(int1.getId());
        assertEquals(SituacaoInternacao.ALTA, alta.getSituacao());
        assertNotNull(alta.getDataEfetivaAlta());
        assertEquals(SituacaoQuarto.DISPONIVEL, quartoService.buscar(quarto1.getId()).getSituacaoAtual());

        // Histórico mantém registro completo
        assertEquals(1, internacaoService.listarHistoricoPorPaciente(p1.getId()).size());
    }

    @Test
    void deveExecutarFiltragensOrdenacaoDePrioridadeEIndicadoresViaInterfacesFuncionais() {
        Paciente p1 = pacienteService.cadastrar(new Paciente("Mariana", "777.777.777-77",
                LocalDate.of(1990, 7, 7), "31999990007", "Rua G", "m7@email.com"));
        Paciente p2 = pacienteService.cadastrar(new Paciente("Carlos", "888.888.888-88",
                LocalDate.of(1980, 8, 8), "31999990008", "Rua H", "c8@email.com"));

        ProfissionalSaude clinico = profissionalService.cadastrar("CLINICO_GERAL", "Dra. Ana",
                "CRM-401", "31988880007", "ana4@hospital.com", null, null, null);
        ProfissionalSaude cardio = profissionalService.cadastrar("ESPECIALISTA", "Dr. Lucas",
                "CRM-402", "31988880008", "lucas4@hospital.com", "Cardiologia", null, null);
        ProfissionalSaude cirurgiao = profissionalService.cadastrar("CIRURGIAO", "Dr. Rafael",
                "CRM-403", "31988880009", "rafael4@hospital.com", null, "Geral", "Geral");

        Quarto q1 = quartoService.cadastrar(new Quarto(401, 4, 1, TipoQuarto.APARTAMENTO));
        quartoService.cadastrar(new Quarto(402, 4, 2, TipoQuarto.ENFERMARIA));
        internacaoService.registrar(p2.getId(), clinico.getId(), q1.getId(),
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 5), "Internado");

        // Consultas (1 concluída no período, 1 agendada)
        Consulta c1 = consultaService.agendar("ROTINA", p1.getId(), clinico.getId(),
                LocalDate.of(2026, 12, 2), LocalTime.of(9, 0), "Rotina", null, null);
        consultaService.alterarSituacao(c1.getId(), SituacaoConsulta.CONFIRMADA);
        consultaService.alterarSituacao(c1.getId(), SituacaoConsulta.EM_ATENDIMENTO);
        consultaService.alterarSituacao(c1.getId(), SituacaoConsulta.CONCLUIDA);

        consultaService.agendar("ESPECIALIZADA", p1.getId(), cardio.getId(),
                LocalDate.of(2026, 12, 3), LocalTime.of(10, 0), "Avaliação", "Cardiologia", null);

        // Emergências fora de ordem de prioridade
        emergenciaService.registrar(p1.getId(), clinico.getId(), LocalDate.of(2026, 12, 4), LocalTime.of(8, 0),
                PrioridadeEmergencia.BAIXA, "Leve", null);
        emergenciaService.registrar(p2.getId(), clinico.getId(), LocalDate.of(2026, 12, 4), LocalTime.of(8, 30),
                PrioridadeEmergencia.CRITICA, "Grave", null);
        emergenciaService.registrar(p2.getId(), cardio.getId(), LocalDate.of(2026, 12, 4), LocalTime.of(9, 0),
                PrioridadeEmergencia.ALTA, "Urgente", null);

        // Cirurgia
        procedimentoService.agendar(p1.getId(), cirurgiao.getId(), LocalDateTime.of(2026, 12, 5, 8, 0),
                "Hérnia", "Eletiva", "Sala 03", "Jejum", null);

        // 1. Filtragens via interfaces funcionais
        assertEquals(4, consultaService.listarAtendimentosPorPaciente(p1.getId()).size());
        assertEquals(1, consultaService.listarPorProfissional(cardio.getId()).size());
        assertEquals(1, consultaService.listarAtendimentosPorSituacao("CONCLUIDA").size());
        assertEquals(1, quartoService.listarDisponiveis().size());

        // 2. Ordenação de emergências por prioridade: CRITICA -> ALTA -> BAIXA
        List<AtendimentoEmergencia> ordenadas = emergenciaService.listarOrdenadasPorPrioridade();
        assertEquals(3, ordenadas.size());
        assertEquals(PrioridadeEmergencia.CRITICA, ordenadas.get(0).getPrioridade());
        assertEquals(PrioridadeEmergencia.ALTA, ordenadas.get(1).getPrioridade());
        assertEquals(PrioridadeEmergencia.BAIXA, ordenadas.get(2).getPrioridade());

        // 3. Indicadores gerenciais
        Map<String, Object> periodo = indicadoresService.consultasNoPeriodo(
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 31));
        assertEquals(1L, periodo.get("quantidadeConsultasRealizadas"));
        assertEquals(2L, periodo.get("totalConsultasNoPeriodo"));

        Map<String, Long> porModalidade = indicadoresService.atendimentosPorModalidade();
        assertEquals(1L, porModalidade.get("ConsultaRotina"));
        assertEquals(1L, porModalidade.get("ConsultaEspecializada"));
        assertEquals(3L, porModalidade.get("AtendimentoEmergencia"));
        assertEquals(1L, porModalidade.get("ProcedimentoCirurgico"));

        Map<String, Long> quartos = indicadoresService.disponibilidadeQuartos();
        assertEquals(1L, quartos.get("disponiveis"));
        assertEquals(1L, quartos.get("ocupados"));

        Map<String, Long> porProfissional = indicadoresService.atendimentosPorProfissional();
        assertEquals(3L, porProfissional.get("Dra. Ana"));
        assertEquals(2L, porProfissional.get("Dr. Lucas"));
        assertEquals(1L, porProfissional.get("Dr. Rafael"));
    }
}
