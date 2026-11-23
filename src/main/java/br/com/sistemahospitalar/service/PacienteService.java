package br.com.sistemahospitalar.service;

import br.com.sistemahospitalar.exception.RecursoNaoEncontradoException;
import br.com.sistemahospitalar.model.HistoricoMedico;
import br.com.sistemahospitalar.model.Paciente;
import br.com.sistemahospitalar.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class PacienteService {

    private final PacienteRepository pacienteRepository;
    private final HistoricoMedicoRepository historicoMedicoRepository;
    private final ConsultaRepository consultaRepository;
    private final AtendimentoEmergenciaRepository emergenciaRepository;
    private final ProcedimentoCirurgicoRepository procedimentoRepository;
    private final InternacaoRepository internacaoRepository;

    public PacienteService(PacienteRepository pacienteRepository,
                           HistoricoMedicoRepository historicoMedicoRepository,
                           ConsultaRepository consultaRepository,
                           AtendimentoEmergenciaRepository emergenciaRepository,
                           ProcedimentoCirurgicoRepository procedimentoRepository,
                           InternacaoRepository internacaoRepository) {
        this.pacienteRepository = pacienteRepository;
        this.historicoMedicoRepository = historicoMedicoRepository;
        this.consultaRepository = consultaRepository;
        this.emergenciaRepository = emergenciaRepository;
        this.procedimentoRepository = procedimentoRepository;
        this.internacaoRepository = internacaoRepository;
    }

    public List<Paciente> listar() {
        return pacienteRepository.findAll();
    }

    public Paciente buscar(Long id) {
        return pacienteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Paciente não encontrado."));
    }

    @Transactional
    public Paciente cadastrar(Paciente paciente) {
        if (pacienteRepository.findByCpf(paciente.getCpf()).isPresent()) {
            throw new IllegalArgumentException("Já existe um paciente cadastrado com esse CPF.");
        }
        paciente.setId(null);
        Paciente salvo = pacienteRepository.save(paciente);
        historicoMedicoRepository.save(new HistoricoMedico(salvo));
        return salvo;
    }

    @Transactional
    public Paciente atualizar(Long id, Paciente dados) {
        Paciente paciente = buscar(id);
        pacienteRepository.findByCpf(dados.getCpf()).ifPresent(outro -> {
            if (!outro.getId().equals(id)) {
                throw new IllegalArgumentException("Esse CPF já pertence a outro paciente.");
            }
        });
        paciente.atualizarDados(
                dados.getNome(),
                dados.getCpf(),
                dados.getDataNascimento(),
                dados.getTelefone(),
                dados.getEndereco(),
                dados.getEmail()
        );
        return pacienteRepository.save(paciente);
    }

    @Transactional
    public void excluir(Long id) {
        Paciente paciente = buscar(id);
        historicoMedicoRepository.findByPaciente_Id(id).ifPresent(historicoMedicoRepository::delete);
        pacienteRepository.delete(paciente);
    }

    public Map<String, Object> consultarHistorico(Long id) {
        Paciente paciente = buscar(id);
        HistoricoMedico historico = historicoMedicoRepository.findByPaciente_Id(id)
                .orElseGet(() -> historicoMedicoRepository.save(new HistoricoMedico(paciente)));

        Map<String, Object> resposta = new LinkedHashMap<>();
        resposta.put("paciente", paciente);
        resposta.put("informacoesRelevantes", historico.getInformacoesRelevantes());
        resposta.put("consultasRealizadas", consultaRepository.findByPaciente_Id(id));
        resposta.put("emergencias", emergenciaRepository.findByPaciente_Id(id));
        resposta.put("procedimentosCirurgicos", procedimentoRepository.findByPaciente_Id(id));
        resposta.put("internacoesRealizadas", internacaoRepository.findByPaciente_Id(id));
        return resposta;
    }

    @Transactional
    public HistoricoMedico adicionarInformacaoHistorico(Long pacienteId, String informacao) {
        Paciente paciente = buscar(pacienteId);
        HistoricoMedico historico = historicoMedicoRepository.findByPaciente_Id(pacienteId)
                .orElseGet(() -> new HistoricoMedico(paciente));
        historico.adicionarInformacao(informacao);
        return historicoMedicoRepository.save(historico);
    }
}
