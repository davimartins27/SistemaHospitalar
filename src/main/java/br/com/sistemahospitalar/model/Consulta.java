package br.com.sistemahospitalar.model;

import br.com.sistemahospitalar.enums.SituacaoConsulta;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@DiscriminatorValue("CONSULTA")
public abstract class Consulta extends Atendimento {

    private String motivo;

    @Enumerated(EnumType.STRING)
    @Column(name = "situacao_consulta")
    private SituacaoConsulta situacao = SituacaoConsulta.AGENDADA;

    public Consulta() {
    }

    public Consulta(LocalDate data, LocalTime horario, Paciente paciente,
                    ProfissionalSaude profissionalResponsavel, String motivo, String observacoes) {
        super(data, horario, paciente, profissionalResponsavel, observacoes);
        this.motivo = motivo;
        this.situacao = SituacaoConsulta.AGENDADA;
    }

    // Regra de negócio: valida a transição entre estados da consulta
    public void alterarSituacao(SituacaoConsulta novaSituacao) {
        if (novaSituacao == null || !this.situacao.podeTransicionarPara(novaSituacao)) {
            throw new IllegalStateException(
                    "Transição de situação inválida: não é permitido alterar uma consulta de "
                            + this.situacao + " para " + novaSituacao + ".");
        }
        this.situacao = novaSituacao;
    }

    public void cancelar() {
        alterarSituacao(SituacaoConsulta.CANCELADA);
    }

    public void registrarObservacoesAposConsulta(String novasObservacoes) {
        if (this.situacao == SituacaoConsulta.CANCELADA || this.situacao == SituacaoConsulta.NAO_COMPARECEU) {
            throw new IllegalStateException(
                    "Não é possível registrar observações em uma consulta com situação " + this.situacao + ".");
        }
        registrarObservacoes(novasObservacoes);
    }

    @Override
    public boolean estaAtivo() {
        return situacao == SituacaoConsulta.AGENDADA
                || situacao == SituacaoConsulta.CONFIRMADA
                || situacao == SituacaoConsulta.EM_ATENDIMENTO;
    }

    @Override
    public String getSituacaoAtualTexto() {
        return situacao != null ? situacao.name() : "";
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public SituacaoConsulta getSituacao() {
        return situacao;
    }

    public void setSituacao(SituacaoConsulta situacao) {
        this.situacao = situacao;
    }
}
