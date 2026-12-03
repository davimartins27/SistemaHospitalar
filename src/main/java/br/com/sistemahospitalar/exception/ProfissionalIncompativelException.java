package br.com.sistemahospitalar.exception;

public class ProfissionalIncompativelException extends RuntimeException {

    public ProfissionalIncompativelException(String mensagem) {
        super(mensagem);
    }
}
