package br.com.sistemahospitalar.enums;

public enum SituacaoConsulta {
    AGENDADA,
    CONFIRMADA,
    EM_ATENDIMENTO,
    CONCLUIDA,
    CANCELADA,
    NAO_COMPARECEU;

    // Regra de transição de estados: impede alterações incompatíveis com o fluxo da consulta
    public boolean podeTransicionarPara(SituacaoConsulta novaSituacao) {
        if (novaSituacao == null) {
            return false;
        }
        if (novaSituacao == this) {
            return true;
        }

        return switch (this) {
            case AGENDADA -> novaSituacao == CONFIRMADA
                    || novaSituacao == CANCELADA
                    || novaSituacao == NAO_COMPARECEU;
            case CONFIRMADA -> novaSituacao == EM_ATENDIMENTO
                    || novaSituacao == CANCELADA
                    || novaSituacao == NAO_COMPARECEU;
            case EM_ATENDIMENTO -> novaSituacao == CONCLUIDA;
            case CONCLUIDA, CANCELADA, NAO_COMPARECEU -> false;
        };
    }
}
