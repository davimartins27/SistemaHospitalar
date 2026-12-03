package br.com.sistemahospitalar.model;

import br.com.sistemahospitalar.exception.ProfissionalIncompativelException;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@DiscriminatorValue("CLINICO_GERAL")
public class MedicoClinicoGeral extends ProfissionalSaude {

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "encaminhamentos_clinico", joinColumns = @JoinColumn(name = "profissional_id"))
    @Column(name = "descricao_encaminhamento", length = 500)
    private List<String> encaminhamentos = new ArrayList<>();

    public MedicoClinicoGeral() {
    }

    public MedicoClinicoGeral(String nome, String registroProfissional, String telefone, String email) {
        super(nome, registroProfissional, telefone, email);
    }

    // Regra de negócio: clínico geral realiza consultas de rotina e atendimentos de emergência
    @Override
    public void validarAtendimento(Atendimento atendimento) {
        if (!(atendimento instanceof ConsultaRotina) && !(atendimento instanceof AtendimentoEmergencia)) {
            throw new ProfissionalIncompativelException(
                    "Médico clínico geral só pode realizar consultas de rotina ou atendimentos de emergência.");
        }
    }

    // Permite registrar encaminhamento de um paciente para atendimento especializado
    public String registrarEncaminhamento(Paciente paciente, String especialidadeDestino, String motivo) {
        if (paciente == null) {
            throw new IllegalArgumentException("Informe o paciente para o encaminhamento.");
        }
        if (especialidadeDestino == null || especialidadeDestino.isBlank()) {
            throw new IllegalArgumentException("Informe a especialidade de destino do encaminhamento.");
        }
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("Informe o motivo do encaminhamento.");
        }

        String registro = LocalDate.now() + " | Paciente: " + paciente.getNome()
                + " | Especialidade: " + especialidadeDestino.trim()
                + " | Motivo: " + motivo.trim();
        this.encaminhamentos.add(registro);
        return registro;
    }

    public List<String> getEncaminhamentos() {
        return encaminhamentos;
    }

    public void setEncaminhamentos(List<String> encaminhamentos) {
        this.encaminhamentos = encaminhamentos != null ? encaminhamentos : new ArrayList<>();
    }
}
