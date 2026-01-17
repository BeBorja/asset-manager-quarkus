package it.azienda.asset.exception;

import com.fasterxml.jackson.databind.JsonMappingException; // Importante
import com.fasterxml.jackson.core.JsonParseException;      // Importante
import it.azienda.asset.error.ErrorResponse;
import jakarta.annotation.Priority;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;

import java.util.stream.Collectors;

@Provider
@Priority(Priorities.USER)
/**
 * Si utilizza Exception (e non Throwable) per evitare di intercettare
 * anche gli Error della JVM (es. OutOfMemoryError, StackOverflowError),
 * che indicano problemi critici del runtime e non dovrebbero essere
 * gestiti a livello applicativo né trasformati in response HTTP.
 */
public class GlobalExceptionHandler implements ExceptionMapper<Exception> {

    /**
     * Logger Quarkus (JBoss Logging).
     * In Quarkus le eccezioni gestite NON vengono loggate automaticamente,
     * quindi è responsabilità dello sviluppatore decidere cosa e come loggare.
     */
    private static final Logger LOG = Logger.getLogger(GlobalExceptionHandler.class);

    @Override
    public Response toResponse(Exception exception) {

        // 1. Errori di Validazione (@NotBlank, @Min, etc.)
        if (exception instanceof ConstraintViolationException) {
            ConstraintViolationException cve = (ConstraintViolationException) exception;
            String messaggi = cve.getConstraintViolations().stream()
                    .map(v -> v.getMessage())
                    .collect(Collectors.joining(", "));

            // Errori di validazione dei dati (input dell'utente), di solito si usa il livello DEBUG
            LOG.debug("Errore di validazione", exception);

            return buildResponse("Dati non validi: " + messaggi, 400);
        }

        // 2. Errore di Formato JSON (quello dello screenshot!)
        if (exception instanceof JsonMappingException || exception instanceof JsonParseException) {

            // Tipico errore di input: log WARN per aiutare il debug
            LOG.warn("JSON non valido", exception);

            return buildResponse("Formato dati non valido: controlla le date o i numeri inseriti", 400);
        }

        // 3. Asset Non Trovato
        if (exception instanceof AssetNotFoundException) {

            // Caso previsto dall'applicazione: log informativo
            LOG.info("Asset non trovato", exception);

            return buildResponse(exception.getMessage(), 404);
        }

        // 4. Catch-all per errori imprevisti
        // Questo È un vero errore di sistema: va sempre loggato con stacktrace
        LOG.error("Errore imprevisto del sistema", exception);
        return buildResponse("Errore imprevisto del sistema", 500);
    }

    // Metodo di utilità per non ripetere codice
    private Response buildResponse(String messaggio, int codice) {
        return Response.status(codice)
                .entity(new ErrorResponse(messaggio, codice))
                .build();
    }
}