package br.com.sistemahospitalar.exception;

public class AtendimentoIndisponivelException extends RuntimeException {

    public AtendimentoIndisponivelException(String mensagem) {
        super(mensagem);
    }
}
