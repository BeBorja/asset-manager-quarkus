/**
 * Controller REST che espone gli endpoint di autenticazione.
 * * - @Path("/auth"): Definisce il percorso URL base per questo controller.
 * - @POST: Specifica che questo metodo risponde solo a chiamate HTTP di tipo POST
 * (invio dati).
 * - @Valid: Attiva il controllo di tutte le annotazioni (@NotBlank, @Size)
 * presenti nel DTO. Se i dati non passano il controllo, il metodo non viene
 * nemmeno eseguito.
 */
package it.azienda.asset.resource;

import it.azienda.asset.dto.UserDTO;
import it.azienda.asset.entity.UserEntity;
import it.azienda.asset.service.UserService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class UserResource {

    @Inject
    UserService userService;

    /**
     * Endpoint per la registrazione di un nuovo utente.
     * Accesso libero per permettere la creazione del primo Admin.
     */
    @POST
    @Path("/register")
    public Response register(@Valid UserDTO userDTO) {
        // Ora il service restituisce correttamente un UserDTO
        UserDTO createdUser = userService.registerUser(userDTO);

        return Response.status(Response.Status.CREATED)
                .entity(createdUser)
                .build();
    }
}
