package br.com.sistemahospitalar.enums;

public enum StatusEmergencia {
    AGUARDANDO_AVALIACAO,
    INICIADO,
    CONCLUIDO;

    // Controla o fluxo da emergência: aguardando avaliação -> iniciado -> concluído
    public boolean podeTransicionarPara(StatusEmergencia novoStatus) {
        if (novoStatus == null) {
            return false;
        }
        if (novoStatus == this) {
            return true;
        }

        return switch (this) {
            case AGUARDANDO_AVALIACAO -> novoStatus == INICIADO;
            case INICIADO -> novoStatus == CONCLUIDO;
            case CONCLUIDO -> false;
        };
    }
}
