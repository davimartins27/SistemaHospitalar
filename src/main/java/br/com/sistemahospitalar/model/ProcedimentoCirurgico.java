package br.com.sistemahospitalar.model;

import br.com.sistemahospitalar.enums.StatusProcedimento;
import br.com.sistemahospitalar.exception.ProfissionalIncompativelException;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@DiscriminatorValue("PROCEDIMENTO_CIRURGICO")
public class ProcedimentoCirurgico extends Atendimento {

    private String descricao;

    private String tipoCirurgia;

    private String salaCirurgica;

    @Column(length = 2000)
    private String observacoesPreOperatorias;

    @Column(length = 2000)
    private String observacoesPosOperatorias;

    private LocalDateTime dataHoraPrevista;

    private LocalDateTime dataHoraEfetiva;

    @Enumerated(EnumType.STRING)
    @Column(name = "status_procedimento")
    private StatusProcedimento status = StatusProcedimento.AGENDADO;

    public ProcedimentoCirurgico() {
    }

    public ProcedimentoCirurgico(Paciente paciente, ProfissionalSaude profissionalResponsavel,
                                 LocalDateTime dataHoraPrevista, String descricao,
                                 String tipoCirurgia, String salaCirurgica,
                                 String observacoesPreOperatorias, String observacoes) {
        super(dataHoraPrevista != null ? dataHoraPrevista.toLocalDate() : null,
                dataHoraPrevista != null ? dataHoraPrevista.toLocalTime() : null,
                paciente, profissionalResponsavel, observacoes);
        this.dataHoraPrevista = dataHoraPrevista;
        this.descricao = descricao;
        this.tipoCirurgia = tipoCirurgia;
        this.salaCirurgica = salaCirurgica;
        this.observacoesPreOperatorias = observacoesPreOperatorias;
        this.status = StatusProcedimento.AGENDADO;
    }

    // Regra de negócio: procedimento cirúrgico exige descrição, tipo, sala cirúrgica, data prevista e cirurgião
    @Override
    public void validarCondicoesRealizacao() {
        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("Informe a descrição do procedimento cirúrgico.");
        }
        if (tipoCirurgia == null || tipoCirurgia.isBlank()) {
            throw new IllegalArgumentException("Informe o tipo da cirurgia.");
        }
        if (salaCirurgica == null || salaCirurgica.isBlank()) {
            throw new IllegalArgumentException("Informe a sala cirúrgica do procedimento.");
        }
        if (dataHoraPrevista == null) {
            throw new IllegalArgumentException("Informe a data e hora previstas para o procedimento cirúrgico.");
        }
        if (!(getProfissionalResponsavel() instanceof Cirurgiao)) {
            throw new ProfissionalIncompativelException(
                    "O procedimento cirúrgico só pode ser associado a um profissional habilitado (Cirurgião).");
        }
    }

    @Override
    public boolean estaAtivo() {
        return status == StatusProcedimento.AGENDADO || status == StatusProcedimento.EM_ANDAMENTO;
    }

    @Override
    public String getSituacaoAtualTexto() {
        return status != null ? status.name() : "";
    }

    public void iniciarProcedimento() {
        alterarStatus(StatusProcedimento.EM_ANDAMENTO);
    }

    public void concluirProcedimento(String observacoesPosOperatorias) {
        alterarStatus(StatusProcedimento.CONCLUIDO);
        if (observacoesPosOperatorias != null && !observacoesPosOperatorias.isBlank()) {
            this.observacoesPosOperatorias = observacoesPosOperatorias.trim();
        }
    }

    public void cancelarProcedimento() {
        alterarStatus(StatusProcedimento.CANCELADO);
    }

    // Regra obrigatória: não permite concluir um procedimento se ele não tiver sido iniciado (EM_ANDAMENTO)
    public void alterarStatus(StatusProcedimento novoStatus) {
        if (novoStatus == StatusProcedimento.CONCLUIDO && this.status != StatusProcedimento.EM_ANDAMENTO) {
            throw new IllegalStateException(
                    "Não é permitido registrar um procedimento cirúrgico como CONCLUIDO sem antes tê-lo iniciado (EM_ANDAMENTO).");
        }
        if (novoStatus == null || !this.status.podeTransicionarPara(novoStatus)) {
            throw new IllegalStateException(
                    "Transição de status inválida para o procedimento cirúrgico: " + this.status + " -> " + novoStatus + ".");
        }

        this.status = novoStatus;

        if (novoStatus == StatusProcedimento.EM_ANDAMENTO && this.dataHoraEfetiva == null) {
            this.dataHoraEfetiva = LocalDateTime.now();
        }

        if (novoStatus == StatusProcedimento.CONCLUIDO) {
            if (this.dataHoraEfetiva == null) {
                this.dataHoraEfetiva = LocalDateTime.now();
            }
            if (getProfissionalResponsavel() instanceof Cirurgiao cirurgiao) {
                LocalDate dataRealizacao = this.dataHoraEfetiva.toLocalDate();
                cirurgiao.registrarProcedimentoRealizado(dataRealizacao, getPaciente(), this.descricao);
            }
        }
    }

    @JsonIgnore
    public Cirurgiao getCirurgiao() {
        return getProfissionalResponsavel() instanceof Cirurgiao c ? c : null;
    }

    public void setCirurgiao(Cirurgiao cirurgiao) {
        setProfissionalResponsavel(cirurgiao);
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getTipoCirurgia() {
        return tipoCirurgia;
    }

    public void setTipoCirurgia(String tipoCirurgia) {
        this.tipoCirurgia = tipoCirurgia;
    }

    public String getSalaCirurgica() {
        return salaCirurgica;
    }

    public void setSalaCirurgica(String salaCirurgica) {
        this.salaCirurgica = salaCirurgica;
    }

    public String getObservacoesPreOperatorias() {
        return observacoesPreOperatorias;
    }

    public void setObservacoesPreOperatorias(String observacoesPreOperatorias) {
        this.observacoesPreOperatorias = observacoesPreOperatorias;
    }

    public String getObservacoesPosOperatorias() {
        return observacoesPosOperatorias;
    }

    public void setObservacoesPosOperatorias(String observacoesPosOperatorias) {
        this.observacoesPosOperatorias = observacoesPosOperatorias;
    }

    public LocalDateTime getDataHoraPrevista() {
        return dataHoraPrevista;
    }

    public void setDataHoraPrevista(LocalDateTime dataHoraPrevista) {
        this.dataHoraPrevista = dataHoraPrevista;
        if (dataHoraPrevista != null) {
            setData(dataHoraPrevista.toLocalDate());
            setHorario(dataHoraPrevista.toLocalTime());
        }
    }

    public LocalDateTime getDataHoraEfetiva() {
        return dataHoraEfetiva;
    }

    public void setDataHoraEfetiva(LocalDateTime dataHoraEfetiva) {
        this.dataHoraEfetiva = dataHoraEfetiva;
    }

    public StatusProcedimento getStatus() {
        return status;
    }

    public void setStatus(StatusProcedimento status) {
        this.status = status;
    }
}
