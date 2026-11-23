package br.com.sistemahospitalar.service;

import br.com.sistemahospitalar.exception.RecursoNaoEncontradoException;
import br.com.sistemahospitalar.model.*;
import br.com.sistemahospitalar.repository.PacienteRepository;
import br.com.sistemahospitalar.repository.ProfissionalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ProfissionalService {

    private final ProfissionalRepository profissionalRepository;
    private final PacienteRepository pacienteRepository;

    public ProfissionalService(ProfissionalRepository profissionalRepository,
                               PacienteRepository pacienteRepository) {
        this.profissionalRepository = profissionalRepository;
        this.pacienteRepository = pacienteRepository;
    }

    public List<ProfissionalSaude> listar() {
        return profissionalRepository.findAll();
    }

    public ProfissionalSaude buscar(Long id) {
        return profissionalRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Profissional de saúde não encontrado."));
    }

    // Consulta médicos especialistas disponíveis (ou todos, se somenteDisponiveis = false) por especialidade
    public List<MedicoEspecialista> listarPorEspecialidade(String especialidade, boolean somenteDisponiveis) {
        return profissionalRepository.findAll().stream()
                .filter(p -> p instanceof MedicoEspecialista)
                .map(p -> (MedicoEspecialista) p)
                .filter(e -> e.atuaNaEspecialidade(especialidade))
                .filter(e -> !somenteDisponiveis || e.verificarDisponibilidade())
                .toList();
    }

    @Transactional
    public ProfissionalSaude cadastrar(String categoria, String nome, String registroProfissional,
                                       String telefone, String email, String especialidade,
                                       String areaAtuacaoCirurgica, String informacoesAtuacaoCirurgica) {
        if (categoria == null || categoria.isBlank()) {
            throw new IllegalArgumentException("Informe a categoria do profissional (CLINICO_GERAL, ESPECIALISTA ou CIRURGIAO).");
        }
        if (profissionalRepository.findByRegistroProfissional(registroProfissional).isPresent()) {
            throw new IllegalArgumentException("Já existe um profissional cadastrado com esse registro profissional.");
        }

        ProfissionalSaude profissional;
        switch (categoria.trim().toUpperCase()) {
            case "CLINICO_GERAL" -> profissional = new MedicoClinicoGeral(nome, registroProfissional, telefone, email);
            case "ESPECIALISTA" -> {
                if (especialidade == null || especialidade.isBlank()) {
                    throw new IllegalArgumentException("Informe a especialidade do médico especialista.");
                }
                profissional = new MedicoEspecialista(nome, registroProfissional, telefone, email, especialidade.trim());
            }
            case "CIRURGIAO" -> {
                if (areaAtuacaoCirurgica == null || areaAtuacaoCirurgica.isBlank()) {
                    throw new IllegalArgumentException("Informe a área de atuação cirúrgica do cirurgião.");
                }
                profissional = new Cirurgiao(
                        nome,
                        registroProfissional,
                        telefone,
                        email,
                        areaAtuacaoCirurgica.trim(),
                        informacoesAtuacaoCirurgica
                );
            }
            default -> throw new IllegalArgumentException(
                    "Categoria inválida. Utilize CLINICO_GERAL, ESPECIALISTA ou CIRURGIAO.");
        }

        return profissionalRepository.save(profissional);
    }

    @Transactional
    public ProfissionalSaude atualizar(Long id, String nome, String telefone, String email,
                                       Boolean disponivel, String especialidade,
                                       String areaAtuacaoCirurgica, String informacoesAtuacaoCirurgica) {
        ProfissionalSaude profissional = buscar(id);
        boolean statusDisponivel = disponivel != null ? disponivel : profissional.isDisponivel();
        profissional.atualizarDados(nome, telefone, email, statusDisponivel);

        if (profissional instanceof MedicoEspecialista especialista && especialidade != null && !especialidade.isBlank()) {
            especialista.setEspecialidade(especialidade.trim());
        }
        if (profissional instanceof Cirurgiao cirurgiao) {
            if (areaAtuacaoCirurgica != null && !areaAtuacaoCirurgica.isBlank()) {
                cirurgiao.setAreaAtuacaoCirurgica(areaAtuacaoCirurgica.trim());
            }
            if (informacoesAtuacaoCirurgica != null) {
                cirurgiao.setInformacoesAtuacaoCirurgica(informacoesAtuacaoCirurgica);
            }
        }

        return profissionalRepository.save(profissional);
    }

    @Transactional
    public void excluir(Long id) {
        profissionalRepository.delete(buscar(id));
    }

    // Regra do Médico Clínico Geral: registrar encaminhamento para atendimento especializado
    @Transactional
    public MedicoClinicoGeral registrarEncaminhamento(Long profissionalId, Long pacienteId,
                                                      String especialidadeDestino, String motivo) {
        ProfissionalSaude profissional = buscar(profissionalId);
        if (!(profissional instanceof MedicoClinicoGeral clinicoGeral)) {
            throw new IllegalArgumentException(
                    "Apenas médicos clínicos gerais podem registrar encaminhamentos para especialistas.");
        }
        Paciente paciente = pacienteRepository.findById(pacienteId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Paciente não encontrado."));

        clinicoGeral.registrarEncaminhamento(paciente, especialidadeDestino, motivo);
        return profissionalRepository.save(clinicoGeral);
    }

    // Regra do Cirurgião: registrar procedimento realizado (data, paciente e descrição)
    @Transactional
    public Cirurgiao registrarProcedimentoRealizado(Long cirurgiaoId, Long pacienteId,
                                                    LocalDate data, String descricao) {
        ProfissionalSaude profissional = buscar(cirurgiaoId);
        if (!(profissional instanceof Cirurgiao cirurgiao)) {
            throw new IllegalArgumentException("Apenas cirurgiões podem registrar procedimentos realizados.");
        }
        Paciente paciente = pacienteRepository.findById(pacienteId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Paciente não encontrado."));

        cirurgiao.registrarProcedimentoRealizado(data != null ? data : LocalDate.now(), paciente, descricao);
        return profissionalRepository.save(cirurgiao);
    }
}
