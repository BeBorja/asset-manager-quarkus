
package it.azienda.asset.resource;

import it.azienda.asset.dto.UserDTO;
import it.azienda.asset.entity.UserEntity;
import it.azienda.asset.service.UserService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;

import java.util.Map;

    @Path("/auth")
    @Produces(MediaType.APPLICATION_JSON)
    @Consumes(MediaType.APPLICATION_JSON)
    @Tag(name = "User Auth", description = "Gestione autenticazione e registrazione utenti")
    public class UserResource {

        @Inject
        UserService userService;

        @POST
        @Path("/register")
        @Operation(summary = "Registra Utente", description = "Crea un nuovo profilo utente nel sistema")
        public Response register(@Valid UserDTO userDTO) {
            // Il service restituisce il DTO con l'ID popolato
            UserDTO createdUser = userService.registerUser(userDTO);

            // COERENZA: Usiamo Map.of con la stessa struttura della AssetResource
            return Response.status(Response.Status.CREATED)
                    .entity(Map.of(
                            "message", "Operazione andata a buon fine: Utente CREATO CON SUCCESSO",
                            "username", createdUser.username
                    ))
                    .build();
        }
    }

