package br.com.sistemahospitalar.enums;

public enum StatusProcedimento {
    AGENDADO,
    EM_ANDAMENTO,
    CONCLUIDO,
    CANCELADO;

    // Regra obrigatória: só permite concluir se o procedimento tiver sido iniciado (EM_ANDAMENTO)
    public boolean podeTransicionarPara(StatusProcedimento novoStatus) {
        if (novoStatus == null) {
            return false;
        }
        if (novoStatus == this) {
            return true;
        }

        return switch (this) {
            case AGENDADO -> novoStatus == EM_ANDAMENTO || novoStatus == CANCELADO;
            case EM_ANDAMENTO -> novoStatus == CONCLUIDO || novoStatus == CANCELADO;
            case CONCLUIDO, CANCELADO -> false;
        };
    }
}
