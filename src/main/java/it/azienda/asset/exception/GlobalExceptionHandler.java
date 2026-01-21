package it.azienda.asset.exception;

import it.azienda.asset.error.ErrorResponse;
import javax.annotation.Priority;
import javax.validation.ConstraintViolationException;
import javax.ws.rs.ForbiddenException;
import javax.ws.rs.NotFoundException; // Importante!
import javax.ws.rs.Priorities;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import org.jboss.logging.Logger;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.core.JsonParseException;
import org.kie.kogito.process.ProcessInstanceExecutionException;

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
        if (exception instanceof javax.ws.rs.NotAuthorizedException ||
                exception.getClass().getName().contains("UnauthorizedException")) {

            // Logghiamo l'errore reale per debuggare in console
            LOG.error("DEBUG AUTH: Classe eccezione -> " + exception.getClass().getName());
            LOG.error("DEBUG AUTH: Messaggio reale -> " + exception.getMessage());

            // Se l'errore arriva dal nostro AuthService (che lancia NotAuthorizedException)
            // Forziamo il messaggio che desideri
            if (exception instanceof javax.ws.rs.NotAuthorizedException) {
                return buildResponse("Operazione non riuscita: username o password errate", 401);
            }

            // Per tutti gli altri casi di 401 (es. manca il token)
            return buildResponse("Autenticazione richiesta: effettua il login per procedere", 401);
        }
        if (exception instanceof ProcessInstanceExecutionException && exception.getCause() instanceof WebApplicationException) {
            WebApplicationException wae = (WebApplicationException) exception.getCause();
            int statusCode = wae.getResponse().getStatus(); // Prende il 409 o il codice definito

            // Aggiungi il secondo parametro richiesto dal tuo costruttore (il codice)
            return Response.status(statusCode)
                    .entity(new ErrorResponse(wae.getMessage(), statusCode))
                    .build();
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