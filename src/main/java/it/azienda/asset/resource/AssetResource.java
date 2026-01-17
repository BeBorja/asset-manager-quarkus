/**
 * RESOURCE: LA PORTA D'INGRESSO (REST CONTROLLER)
 * * PERCHÉ QUESTA CLASSE?
 * 1. Esposizione API: Definisce gli URL (es. /assets) che il frontend o Swagger possono chiamare.
 * 2. Sicurezza (RBAC): Utilizza @RolesAllowed per decidere chi può accedere ai dati.
 * - Un "USER" può solo vedere la lista (GET).
 * - Un "ADMIN" può creare nuovi asset (POST).
 * 3. Validazione: Tramite @Valid, controlla che i dati inviati rispettino i vincoli
 * impostati nel DTO (es. nome non vuoto) prima di procedere.
 */
package it.azienda.asset.resource;

import io.quarkus.security.identity.SecurityIdentity;
import it.azienda.asset.dto.AssetDTO;
import it.azienda.asset.service.AssetService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

// Import per far apparire il tasto Authorize in Swagger
import org.eclipse.microprofile.openapi.annotations.enums.SecuritySchemeType;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.security.SecurityScheme;
import org.jboss.logging.Logger;

@Path("/assets")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
// 1. Definiamo lo schema di sicurezza per Swagger
@SecurityScheme(
        securitySchemeName = "basicAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "basic"
)
// 2. Diciamo a Swagger che questa risorsa richiede il lucchetto
@SecurityRequirement(name = "basicAuth")
// 3. Specifichiamo i ruoli (Questo include già l'autenticazione!)
@RolesAllowed({"USER", "ADMIN"})
public class AssetResource {

    private static final Logger LOG = Logger.getLogger(AssetResource.class);

    @Inject
    AssetService assetService;

    @Inject
    SecurityIdentity identity; // Questo ci permette di "spiare" chi sei per Quarkus

    //    @RolesAllowed({"USER", "ADMIN"}) // Questo è già specificato a livello di classe (riga 41) quindi non serve ripeterlo qui
    @GET
    public Response list() { //Cambiato il tipo di ritorno per avere una coerenza con gli altri endpoint
        // Ritornare gli elementi direttamente è più semplice, ma si usano le response per avere controllo su status e header della risposta HTTP

        return Response.ok(assetService.getAllAssets()).build();
    }

    @GET
    @Path("/{id}") // Questo crea l'endpoint /assets/{id}
    public Response getAssetById(@PathParam("id") Long id) {
        // Chiamiamo il service che abbiamo sistemato prima
        AssetDTO asset = assetService.getAssetById(id);
        return Response.ok(asset).build();
    }

    @POST
    @RolesAllowed("ADMIN")
    public Response create(@Valid AssetDTO assetDTO) {
        // LOG DI EMERGENZA: apparirà nel tuo terminale (quello dove gira quarkus:dev)

        /* Usare il logger al posto di System.out permette di gestire
           i log in modo coerente tra dev e prod.*/
        LOG.debugf(
                "Utente autenticato: %s | Ruoli: %s",
                identity.getPrincipal().getName(),
                identity.getRoles()
        );

        AssetDTO created = assetService.createAsset(assetDTO);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed({"ADMIN"})
    public Response update(@PathParam("id") Long id, @Valid AssetDTO dto) {
        AssetDTO updated = assetService.updateAsset(id, dto);
        return Response.ok(updated).build();
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed("ADMIN") // Solo l'admin può eliminare asset
    public Response delete(@PathParam("id") Long id) {
        assetService.deleteAsset(id);
        return Response.noContent().build(); // Restituisce 204 No Content
    }
}