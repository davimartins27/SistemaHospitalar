package br.com.sistemahospitalar.service;

import br.com.sistemahospitalar.enums.PrioridadeEmergencia;
import br.com.sistemahospitalar.enums.StatusEmergencia;
import br.com.sistemahospitalar.exception.RecursoNaoEncontradoException;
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
import java.util.List;

@Service
public class AtendimentoEmergenciaService {

    private final AtendimentoEmergenciaRepository emergenciaRepository;
    private final PacienteRepository pacienteRepository;
    private final ProfissionalRepository profissionalRepository;

    public AtendimentoEmergenciaService(AtendimentoEmergenciaRepository emergenciaRepository,
                                        PacienteRepository pacienteRepository,
                                        ProfissionalRepository profissionalRepository) {
        this.emergenciaRepository = emergenciaRepository;
        this.pacienteRepository = pacienteRepository;
        this.profissionalRepository = profissionalRepository;
    }

    public List<AtendimentoEmergencia> listar() {
        return emergenciaRepository.findAll();
    }

    public List<AtendimentoEmergencia> listarPorStatus(StatusEmergencia status) {
        return emergenciaRepository.findByStatus(status);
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
