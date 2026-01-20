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

import it.azienda.asset.dto.AssetDTO;
import it.azienda.asset.entity.Roles;
import it.azienda.asset.service.AssetService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.enums.SecuritySchemeType;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.security.SecurityScheme;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import java.util.List;
import java.util.Map;

@Path("/assets")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Asset Management")
// Specifica che usiamo la Basic Auth per Swagger
@SecurityScheme(
        securitySchemeName = "basicAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "basic"
)
@SecurityRequirement(name = "basicAuth")
public class AssetResource {

    @Inject
    AssetService assetService;

    @GET
    @RolesAllowed({Roles.ADMIN, Roles.USER})
    @Operation(summary = "Lista completa", description = "Recupera tutti gli asset. Accessibile a USER e ADMIN")
    public List<AssetDTO> getAll() {
        return assetService.listAll();
    }

    @GET
    @Path("/{id}")
    @RolesAllowed({Roles.ADMIN, Roles.USER})
    @Operation(summary = "Dettaglio asset", description = "Recupera un singolo asset tramite ID")
    public AssetDTO getById(@PathParam("id") Long id) {
        return assetService.findById(id);
    }

    @POST
    @RolesAllowed(Roles.ADMIN)
    @Operation(summary = "Crea Asset", description = "Inserisce un nuovo asset. Riservato ad ADMIN")
    public Response create(@Valid AssetDTO dto) {
        assetService.save(dto);
        return Response.status(Response.Status.CREATED)
                .entity(Map.of("message", "Asset creato correttamente"))
                .build();
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed(Roles.ADMIN)
    @Operation(summary = "Aggiorna Asset", description = "Modifica un asset esistente. Riservato ad ADMIN")
    public Response update(@PathParam("id") Long id, @Valid AssetDTO dto) {
        assetService.update(id, dto);
        return Response.ok(Map.of("message", "Asset aggiornato correttamente")).build();
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed(Roles.ADMIN)
    @Operation(summary = "Elimina Asset", description = "Rimuove un asset dal database. Riservato ad ADMIN")
    public Response delete(@PathParam("id") Long id) {
        assetService.delete(id);
        return Response.ok(Map.of("message", "Asset eliminato con successo")).build();
    }
}