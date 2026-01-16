package it.azienda.asset.exception;

public class UserAlreadyExistsException extends RuntimeException {
    public UserAlreadyExistsException(String username) {
        super("L'utente con username '" + username + "' esiste già.");
    }
}
