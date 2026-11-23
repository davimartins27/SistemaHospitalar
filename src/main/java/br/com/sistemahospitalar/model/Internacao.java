package br.com.sistemahospitalar.model;

import br.com.sistemahospitalar.enums.SituacaoInternacao;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "internacoes")
public class Internacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "paciente_id")
    private Paciente paciente;

    @ManyToOne(optional = false)
    @JoinColumn(name = "profissional_id")
    private ProfissionalSaude profissionalResponsavel;

    @ManyToOne(optional = false)
    @JoinColumn(name = "quarto_id")
    private Quarto quarto;

    @Column(nullable = false)
    private LocalDate dataEntrada;

    private LocalDate dataPrevistaAlta;

    private LocalDate dataEfetivaAlta;

    @Column(length = 2000)
    private String observacoes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SituacaoInternacao situacao = SituacaoInternacao.ATIVA;

    public Internacao() {
    }

    public Internacao(Paciente paciente, ProfissionalSaude profissionalResponsavel, Quarto quarto,
                      LocalDate dataEntrada, LocalDate dataPrevistaAlta, String observacoes) {
        this.paciente = paciente;
        this.profissionalResponsavel = profissionalResponsavel;
        this.quarto = quarto;
        this.dataEntrada = dataEntrada;
        this.dataPrevistaAlta = dataPrevistaAlta;
        this.observacoes = observacoes;
        this.situacao = SituacaoInternacao.ATIVA;
    }

    // Regra de negócio: valida datas e disponibilidade do quarto antes de ocupar o leito
    public void registrar() {
        if (paciente == null || profissionalResponsavel == null || quarto == null || dataEntrada == null) {
            throw new IllegalArgumentException("Informe paciente, profissional responsável, quarto e data de entrada.");
        }
        if (dataPrevistaAlta != null && dataPrevistaAlta.isBefore(dataEntrada)) {
            throw new IllegalArgumentException("A data prevista de alta não pode ser anterior à data de entrada.");
        }
        quarto.ocuparLeito();
        this.situacao = SituacaoInternacao.ATIVA;
    }

    // Regra de negócio: registra alta médica e libera automaticamente o leito no quarto
    public void registrarAlta() {
        if (this.situacao == SituacaoInternacao.ALTA) {
            throw new IllegalStateException("Esta internação já recebeu alta.");
        }
        this.situacao = SituacaoInternacao.ALTA;
        this.dataEfetivaAlta = LocalDate.now();
        if (this.quarto != null) {
            this.quarto.liberarLeito();
        }
    }

    public void atualizarObservacoes(String novasObservacoes) {
        if (novasObservacoes == null || novasObservacoes.isBlank()) {
            throw new IllegalArgumentException("As observações não podem ser vazias.");
        }
        this.observacoes = novasObservacoes.trim();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Quarto getQuarto() {
        return quarto;
    }

    public void setQuarto(Quarto quarto) {
        this.quarto = quarto;
    }

    public LocalDate getDataEntrada() {
        return dataEntrada;
    }

    public void setDataEntrada(LocalDate dataEntrada) {
        this.dataEntrada = dataEntrada;
    }

    public LocalDate getDataPrevistaAlta() {
        return dataPrevistaAlta;
    }

    public void setDataPrevistaAlta(LocalDate dataPrevistaAlta) {
        this.dataPrevistaAlta = dataPrevistaAlta;
    }

    public LocalDate getDataEfetivaAlta() {
        return dataEfetivaAlta;
    }

    public void setDataEfetivaAlta(LocalDate dataEfetivaAlta) {
        this.dataEfetivaAlta = dataEfetivaAlta;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public SituacaoInternacao getSituacao() {
        return situacao;
    }

    public void setSituacao(SituacaoInternacao situacao) {
        this.situacao = situacao;
    }
}
