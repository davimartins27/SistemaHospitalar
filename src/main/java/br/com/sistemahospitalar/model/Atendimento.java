package br.com.sistemahospitalar.model;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "atendimentos")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "modalidade_atendimento")
public abstract class Atendimento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate data;

    @Column(nullable = false)
    private LocalTime horario;

    @ManyToOne(optional = false)
    @JoinColumn(name = "paciente_id")
    private Paciente paciente;

    @ManyToOne(optional = false)
    @JoinColumn(name = "profissional_id")
    private ProfissionalSaude profissionalResponsavel;

    @Column(length = 2000)
    private String observacoes;

    public Atendimento() {
    }

    public Atendimento(LocalDate data, LocalTime horario, Paciente paciente,
                       ProfissionalSaude profissionalResponsavel, String observacoes) {
        this.data = data;
        this.horario = horario;
        this.paciente = paciente;
        this.profissionalResponsavel = profissionalResponsavel;
        this.observacoes = observacoes;
    }

    // Validação polimórfica: cada modalidade implementa suas próprias condições de realização
    public abstract void validarCondicoesRealizacao();

    // Indica se o atendimento ocupa horário ativo (não concluído/cancelado)
    public abstract boolean estaAtivo();

    // Retorna a situação/status atual do atendimento em texto padronizado para filtragens
    public abstract String getSituacaoAtualTexto();

    public void validar() {
        if (data == null || horario == null || paciente == null || profissionalResponsavel == null) {
            throw new IllegalArgumentException(
                    "Informe data, horário, paciente e profissional responsável para o atendimento.");
        }
        validarCondicoesRealizacao();
        profissionalResponsavel.validarAtendimento(this);
    }

    public void registrarObservacoes(String novasObservacoes) {
        if (novasObservacoes == null || novasObservacoes.isBlank()) {
            throw new IllegalArgumentException("As observações não podem ser vazias.");
        }
        if (this.observacoes == null || this.observacoes.isBlank()) {
            this.observacoes = novasObservacoes.trim();
        } else {
            this.observacoes = this.observacoes + "\n" + novasObservacoes.trim();
        }
    }

    public String getModalidade() {
        return getClass().getSimpleName();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = data;
    }

    public LocalTime getHorario() {
        return horario;
    }

    public void setHorario(LocalTime horario) {
        this.horario = horario;
    }

    public Paciente getPaciente() {
        return paciente;
    }

    public void setPaciente(Paciente paciente) {
        this.paciente = paciente;
    }

    public ProfissionalSaude getProfissionalResponsavel() {
        return profissionalResponsavel;
    }

    public void setProfissionalResponsavel(ProfissionalSaude profissionalResponsavel) {
        this.profissionalResponsavel = profissionalResponsavel;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }
}
