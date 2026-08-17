package dev.ramonbianco.jobtracker.exception;

public class EmailAlreadyInUseException extends RuntimeException {

    public EmailAlreadyInUseException(String email) {
        super("Já existe uma conta cadastrada com o email: " + email);
    }
}
