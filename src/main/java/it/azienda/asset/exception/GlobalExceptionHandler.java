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
import java.util.stream.Collectors;

@Provider
@Priority(Priorities.USER)
public class GlobalExceptionHandler implements ExceptionMapper<Throwable> {

    @Override
    public Response toResponse(Throwable exception) {

        // 1. Errori di Validazione (@NotBlank, @Min, etc.)
        if (exception instanceof ConstraintViolationException) {
            ConstraintViolationException cve = (ConstraintViolationException) exception;
            String messaggi = cve.getConstraintViolations().stream()
                    .map(v -> v.getMessage())
                    .collect(Collectors.joining(", "));
            return buildResponse("Dati non validi: " + messaggi, 400);
        }

        // 2. Errore di Formato JSON (quello dello screenshot!)
        if (exception instanceof JsonMappingException || exception instanceof JsonParseException) {
            return buildResponse("Formato dati non valido: controlla le date o i numeri inseriti", 400);
        }

        // 3. Asset Non Trovato
        if (exception instanceof AssetNotFoundException) {
            return buildResponse(exception.getMessage(), 404);
        }

        // 4. Catch-all per errori imprevisti
        return buildResponse("Errore imprevisto del sistema", 500);
    }

    // Metodo di utilità per non ripetere codice
    private Response buildResponse(String messaggio, int codice) {
        return Response.status(codice)
                .entity(new ErrorResponse(messaggio, codice))
                .build();
    }
}