package it.azienda.asset.exception;

import it.azienda.asset.error.ErrorResponse;
import jakarta.annotation.Priority;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.ForbiddenException;
import jakarta.ws.rs.NotFoundException; // Importante!
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.core.JsonParseException;

import java.util.stream.Collectors;

@Provider
@Priority(Priorities.USER)
public class GlobalExceptionHandler implements ExceptionMapper<Exception> {

    private static final Logger LOG = Logger.getLogger(GlobalExceptionHandler.class);

    @Override
    public Response toResponse(Exception exception) {

        // 1. GESTIONE NOT FOUND (Quello che ti serve per l'ID inesistente)
        if (exception instanceof NotFoundException) {
            LOG.info("Risorsa non trovata: " + exception.getMessage());
            return buildResponse(exception.getMessage(), 404);
        }

        // 2. Errori di Validazione (@NotBlank, etc.)
        if (exception instanceof ConstraintViolationException) {
            ConstraintViolationException cve = (ConstraintViolationException) exception;
            String messaggi = cve.getConstraintViolations().stream()
                    .map(v -> v.getMessage())
                    .collect(Collectors.joining(", "));
            return buildResponse("Dati non validi: " + messaggi, 400);
        }

        // 3. Errore di Formato JSON
        if (exception instanceof JsonMappingException || exception instanceof JsonParseException) {
            return buildResponse("Formato dati non valido: controlla la sintassi del JSON", 400);
        }

        // 4. Gestione specifica per la tua eccezione personalizzata (se la usi)
        if (exception instanceof AssetNotFoundException) {
            return buildResponse(exception.getMessage(), 404);
        }

        // 5. Gestione Accesso Negato (403 Forbidden)
// Usiamo il controllo sul nome della classe per non sbagliare import
        if (exception.getClass().getName().contains("ForbiddenException")) {
            LOG.warn("Tentativo di accesso non autorizzato: " + exception.getMessage());
            return buildResponse("Accesso negato: Utente non autorizzato ad eseguire questa operazione", 403);
        }

        // 5bis. Gestione Autenticazione (401) - Versione Forzata
        if (exception instanceof jakarta.ws.rs.NotAuthorizedException ||
                exception.getClass().getName().contains("UnauthorizedException")) {

            // Logghiamo l'errore reale per debuggare in console
            LOG.error("DEBUG AUTH: Classe eccezione -> " + exception.getClass().getName());
            LOG.error("DEBUG AUTH: Messaggio reale -> " + exception.getMessage());

            // Se l'errore arriva dal nostro AuthService (che lancia NotAuthorizedException)
            // Forziamo il messaggio che desideri
            if (exception instanceof jakarta.ws.rs.NotAuthorizedException) {
                return buildResponse("Operazione non riuscita: username o password errate", 401);
            }

            // Per tutti gli altri casi di 401 (es. manca il token)
            return buildResponse("Autenticazione richiesta: effettua il login per procedere", 401);
        }

        // 6. Catch-all per errori imprevisti (Il paracadute finale)
        LOG.error("Errore imprevisto", exception);
        return buildResponse("Errore interno: " + exception.getMessage(), 500);
    }


    private Response buildResponse(String messaggio, int codice) {
        // Qui ErrorResponse trasformerà tutto in un bel JSON { "message": "...", "code": ... }
        return Response.status(codice)
                .entity(new ErrorResponse(messaggio, codice))
                .build();
    }
}