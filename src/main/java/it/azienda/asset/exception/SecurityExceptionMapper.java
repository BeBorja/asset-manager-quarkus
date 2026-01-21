package it.azienda.asset.exception;

import it.azienda.asset.error.ErrorResponse;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import io.quarkus.security.ForbiddenException;

@Provider
public class SecurityExceptionMapper implements ExceptionMapper<ForbiddenException> {

    @Override
    public Response toResponse(ForbiddenException exception) {
        return Response.status(403)
                .entity(new ErrorResponse("Accesso negato: Utente non autorizzato", 403))
                .build();
    }
}