package br.com.sistemahospitalar.model;

import br.com.sistemahospitalar.enums.SituacaoQuarto;
import br.com.sistemahospitalar.enums.TipoQuarto;
import br.com.sistemahospitalar.exception.QuartoSemVagasException;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "quartos")
public class Quarto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "O número de identificação do quarto é obrigatório.")
    @Column(nullable = false, unique = true)
    private Integer numeroIdentificacao;

    @NotNull(message = "O andar do quarto é obrigatório.")
    @Column(nullable = false)
    private Integer andar;

    @NotNull(message = "A capacidade máxima do quarto é obrigatória.")
    @Column(nullable = false)
    private Integer capacidadeMaxima;

    @Column(nullable = false)
    private Integer ocupacaoAtual = 0;

    @NotNull(message = "O tipo do quarto é obrigatório.")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoQuarto tipoQuarto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SituacaoQuarto situacaoAtual = SituacaoQuarto.DISPONIVEL;

    public Quarto() {
    }

    public Quarto(Integer numeroIdentificacao, Integer andar, Integer capacidadeMaxima, TipoQuarto tipoQuarto) {
        this.numeroIdentificacao = numeroIdentificacao;
        this.andar = andar;
        this.capacidadeMaxima = capacidadeMaxima;
        this.tipoQuarto = tipoQuarto;
        this.ocupacaoAtual = 0;
        this.situacaoAtual = SituacaoQuarto.DISPONIVEL;
    }

    // Regra de negócio: apartamentos e UTIs comportam apenas 1 paciente; enfermarias podem comportar mais
    public void validarTipoECapacidade() {
        if (tipoQuarto == null || capacidadeMaxima == null || capacidadeMaxima <= 0) {
            throw new IllegalArgumentException("Informe um tipo de quarto válido e capacidade máxima maior que zero.");
        }
        if ((tipoQuarto == TipoQuarto.APARTAMENTO || tipoQuarto == TipoQuarto.UTI) && capacidadeMaxima != 1) {
            throw new IllegalArgumentException("Quartos do tipo APARTAMENTO e UTI devem ter capacidade máxima igual a 1.");
        }
    }

    public boolean verificarCapacidade() {
        int ocupacao = ocupacaoAtual == null ? 0 : ocupacaoAtual;
        return capacidadeMaxima != null && ocupacao < capacidadeMaxima;
    }

    public boolean verificarDisponibilidade() {
        return situacaoAtual == SituacaoQuarto.DISPONIVEL && verificarCapacidade();
    }

    public void ocuparLeito() {
        if (!verificarDisponibilidade()) {
            throw new QuartoSemVagasException("O quarto " + numeroIdentificacao + " não possui vagas disponíveis para internação.");
        }
        ocupacaoAtual = (ocupacaoAtual == null ? 0 : ocupacaoAtual) + 1;
        atualizarSituacaoPorOcupacao();
    }

    public void liberarLeito() {
        int atual = ocupacaoAtual == null ? 0 : ocupacaoAtual;
        ocupacaoAtual = Math.max(0, atual - 1);
        atualizarSituacaoPorOcupacao();
    }

    public void atualizarSituacaoPorOcupacao() {
        if (situacaoAtual == SituacaoQuarto.MANUTENCAO) {
            return;
        }
        situacaoAtual = verificarCapacidade() ? SituacaoQuarto.DISPONIVEL : SituacaoQuarto.OCUPADO;
    }

    public void atualizarSituacao(SituacaoQuarto novaSituacao) {
        if (novaSituacao == null) {
            throw new IllegalArgumentException("Informe uma situação válida para o quarto.");
        }
        int ocupacao = ocupacaoAtual == null ? 0 : ocupacaoAtual;
        if (novaSituacao == SituacaoQuarto.MANUTENCAO && ocupacao > 0) {
            throw new IllegalStateException("Não é possível colocar em manutenção um quarto com pacientes internados.");
        }
        if (novaSituacao == SituacaoQuarto.DISPONIVEL && !verificarCapacidade()) {
            throw new IllegalStateException("O quarto está com a capacidade máxima ocupada.");
        }
        this.situacaoAtual = novaSituacao;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getNumeroIdentificacao() {
        return numeroIdentificacao;
    }

    public void setNumeroIdentificacao(Integer numeroIdentificacao) {
        this.numeroIdentificacao = numeroIdentificacao;
    }

    public Integer getAndar() {
        return andar;
    }

    public void setAndar(Integer andar) {
        this.andar = andar;
    }

    public Integer getCapacidadeMaxima() {
        return capacidadeMaxima;
    }

    public void setCapacidadeMaxima(Integer capacidadeMaxima) {
        this.capacidadeMaxima = capacidadeMaxima;
    }

    public Integer getOcupacaoAtual() {
        return ocupacaoAtual;
    }

    public void setOcupacaoAtual(Integer ocupacaoAtual) {
        this.ocupacaoAtual = ocupacaoAtual;
    }

    public TipoQuarto getTipoQuarto() {
        return tipoQuarto;
    }

    public void setTipoQuarto(TipoQuarto tipoQuarto) {
        this.tipoQuarto = tipoQuarto;
    }

    public SituacaoQuarto getSituacaoAtual() {
        return situacaoAtual;
    }

    public void setSituacaoAtual(SituacaoQuarto situacaoAtual) {
        this.situacaoAtual = situacaoAtual;
    }
}
