package br.com.sistemahospitalar.model;

import br.com.sistemahospitalar.enums.PrioridadeEmergencia;
import br.com.sistemahospitalar.enums.StatusEmergencia;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@DiscriminatorValue("ATENDIMENTO_EMERGENCIA")
public class AtendimentoEmergencia extends Atendimento {

    @Enumerated(EnumType.STRING)
    private PrioridadeEmergencia prioridade;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_emergencia")
    private StatusEmergencia status = StatusEmergencia.AGUARDANDO_AVALIACAO;

    @Column(name = "motivo_emergencia")
    private String motivo;

    public AtendimentoEmergencia() {
    }

    public AtendimentoEmergencia(LocalDate data, LocalTime horario, Paciente paciente,
                                 ProfissionalSaude profissionalResponsavel,
                                 PrioridadeEmergencia prioridade, String motivo, String observacoes) {
        super(data, horario, paciente, profissionalResponsavel, observacoes);
        this.prioridade = prioridade;
        this.motivo = motivo;
        this.status = StatusEmergencia.AGUARDANDO_AVALIACAO;
    }

    // Regra de negócio: atendimento de emergência exige prioridade definida e motivo/queixa
    @Override
    public void validarCondicoesRealizacao() {
        if (prioridade == null) {
            throw new IllegalArgumentException("Informe a prioridade do atendimento de emergência.");
        }
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("Informe o motivo do atendimento de emergência.");
        }
    }

    public void iniciarAtendimento() {
        alterarStatus(StatusEmergencia.INICIADO);
    }

    public void concluirAtendimento(String observacoesFinais) {
        alterarStatus(StatusEmergencia.CONCLUIDO);
        if (observacoesFinais != null && !observacoesFinais.isBlank()) {
            registrarObservacoes(observacoesFinais);
        }
    }

    public void alterarStatus(StatusEmergencia novoStatus) {
        if (novoStatus == null || !this.status.podeTransicionarPara(novoStatus)) {
            throw new IllegalStateException(
                    "Não é permitido alterar o atendimento de emergência de " + this.status + " para " + novoStatus + ".");
        }
        this.status = novoStatus;
    }

    @Override
    public boolean estaAtivo() {
        return status == StatusEmergencia.AGUARDANDO_AVALIACAO || status == StatusEmergencia.INICIADO;
    }

    @Override
    public String getSituacaoAtualTexto() {
        return status != null ? status.name() : "";
    }

    public PrioridadeEmergencia getPrioridade() {
        return prioridade;
    }

    public void setPrioridade(PrioridadeEmergencia prioridade) {
        this.prioridade = prioridade;
    }

    public StatusEmergencia getStatus() {
        return status;
    }

    public void setStatus(StatusEmergencia status) {
        this.status = status;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }
}
