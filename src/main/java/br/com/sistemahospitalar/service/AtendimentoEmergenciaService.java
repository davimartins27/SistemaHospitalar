package br.com.sistemahospitalar.service;

import br.com.sistemahospitalar.enums.PrioridadeEmergencia;
import br.com.sistemahospitalar.enums.StatusEmergencia;
import br.com.sistemahospitalar.exception.RecursoNaoEncontradoException;
import br.com.sistemahospitalar.model.Atendimento;
import br.com.sistemahospitalar.model.AtendimentoEmergencia;
import br.com.sistemahospitalar.model.Paciente;
import br.com.sistemahospitalar.model.ProfissionalSaude;
import br.com.sistemahospitalar.repository.AtendimentoEmergenciaRepository;
import br.com.sistemahospitalar.repository.PacienteRepository;
import br.com.sistemahospitalar.repository.ProfissionalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

@Service
public class AtendimentoEmergenciaService {

    private final AtendimentoEmergenciaRepository emergenciaRepository;
    private final PacienteRepository pacienteRepository;
    private final ProfissionalRepository profissionalRepository;
    private final ConsultaService consultaService;

    public AtendimentoEmergenciaService(AtendimentoEmergenciaRepository emergenciaRepository,
                                        PacienteRepository pacienteRepository,
                                        ProfissionalRepository profissionalRepository,
                                        ConsultaService consultaService) {
        this.emergenciaRepository = emergenciaRepository;
        this.pacienteRepository = pacienteRepository;
        this.profissionalRepository = profissionalRepository;
        this.consultaService = consultaService;
    }

    public List<AtendimentoEmergencia> listar() {
        return emergenciaRepository.findAll();
    }

    // Método genérico de filtragem de emergências via Predicate<AtendimentoEmergencia>
    public List<AtendimentoEmergencia> filtrarEmergencias(Predicate<AtendimentoEmergencia> criterio) {
        return emergenciaRepository.findAll().stream()
                .filter(criterio)
                .toList();
    }

    // Método genérico de ordenação de emergências via Comparator<AtendimentoEmergencia>
    public List<AtendimentoEmergencia> ordenarEmergencias(Comparator<AtendimentoEmergencia> criterio) {
        return emergenciaRepository.findAll().stream()
                .sorted(criterio)
                .toList();
    }

    // Combina filtragem e ordenação com Interfaces Funcionais sem duplicar código
    public List<AtendimentoEmergencia> filtrarEOrdenarEmergencias(Predicate<AtendimentoEmergencia> filtro,
                                                                  Comparator<AtendimentoEmergencia> ordenacao) {
        return emergenciaRepository.findAll().stream()
                .filter(filtro)
                .sorted(ordenacao)
                .toList();
    }

    public List<AtendimentoEmergencia> listarPorStatus(StatusEmergencia status) {
        return filtrarEmergencias(e -> e.getStatus() == status);
    }

    // Ordena emergências pela prioridade: CRITICA -> ALTA -> MODERADA -> BAIXA (desempate por data/hora)
    public List<AtendimentoEmergencia> listarOrdenadasPorPrioridade() {
        Comparator<AtendimentoEmergencia> porPrioridade = Comparator
                .comparingInt((AtendimentoEmergencia e) -> e.getPrioridade().getNivelPrioridade())
                .reversed()
                .thenComparing(Atendimento::getData)
                .thenComparing(Atendimento::getHorario);
        return ordenarEmergencias(porPrioridade);
    }

    public AtendimentoEmergencia buscar(Long id) {
        return emergenciaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Atendimento de emergência não encontrado."));
    }

    @Transactional
    public AtendimentoEmergencia registrar(Long pacienteId, Long profissionalId,
                                           LocalDate data, LocalTime horario,
                                           PrioridadeEmergencia prioridade, String motivo,
                                           String observacoes) {
        Paciente paciente = pacienteRepository.findById(pacienteId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Paciente não encontrado."));
        ProfissionalSaude profissional = profissionalRepository.findById(profissionalId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Profissional de saúde não encontrado."));

        LocalDate dataEfetiva = data != null ? data : LocalDate.now();
        LocalTime horarioEfetivo = horario != null ? horario : LocalTime.now().withNano(0);

        AtendimentoEmergencia emergencia = new AtendimentoEmergencia(
                dataEfetiva, horarioEfetivo, paciente, profissional, prioridade, motivo, observacoes);
        emergencia.validar();
        consultaService.validarDisponibilidadeAgendamento(paciente.getId(), profissional, dataEfetiva, horarioEfetivo);

        return emergenciaRepository.save(emergencia);
    }

    @Transactional
    public AtendimentoEmergencia iniciar(Long id) {
        AtendimentoEmergencia emergencia = buscar(id);
        emergencia.iniciarAtendimento();
        return emergenciaRepository.save(emergencia);
    }

    @Transactional
    public AtendimentoEmergencia concluir(Long id, String observacoes) {
        AtendimentoEmergencia emergencia = buscar(id);
        emergencia.concluirAtendimento(observacoes);
        return emergenciaRepository.save(emergencia);
    }

    @Transactional
    public AtendimentoEmergencia alterarStatus(Long id, StatusEmergencia novoStatus) {
        AtendimentoEmergencia emergencia = buscar(id);
        emergencia.alterarStatus(novoStatus);
        return emergenciaRepository.save(emergencia);
    }
}
