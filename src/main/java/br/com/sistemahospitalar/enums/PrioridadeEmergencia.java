package br.com.sistemahospitalar.enums;

public enum PrioridadeEmergencia {
    BAIXA(1),
    MODERADA(2),
    ALTA(3),
    CRITICA(4);

    private final int nivelPrioridade;

    PrioridadeEmergencia(int nivelPrioridade) {
        this.nivelPrioridade = nivelPrioridade;
    }

    public int getNivelPrioridade() {
        return nivelPrioridade;
    }
}
