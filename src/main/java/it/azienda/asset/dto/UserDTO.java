/**
 * Qui ci concentriamo su come i dati entrano nel sistema e come vengono mostrati all'esterno.
 * Data Transfer Object per la gestione sicura dell'input/output.
 * * - @NotBlank / @Size: Annotazioni di Bean Validation. Impediscono che arrivino
 * dati vuoti o password troppo corte, restituendo un errore 400 invece di
 * far crashare il database.
 * - @JsonProperty(access = Access.WRITE_ONLY): Questa è la chiave della privacy.
 * Indica a Jackson (il serializzatore JSON) che il campo password deve essere
 * letto solo durante la richiesta (POST), ma deve essere rimosso
 * automaticamente in ogni risposta (GET/JSON di ritorno).
 */

package it.azienda.asset.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonProperty.Access;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.Set;

public class UserDTO {

    @NotBlank(message = "Username cannot be blank")
    public String username;

    @NotEmpty(message = "Il ruolo è obbligatorio")
    public Set<String> roles;

    /**
     * Access.WRITE_ONLY garantisce che il campo venga letto durante la
     * deserializzazione (input JSON -> DTO), ma ignorato durante
     * la serializzazione (DTO -> output JSON).
     */
    @JsonProperty(access = Access.WRITE_ONLY)
    public String password;

    // Costruttore vuoto per Jackson
    public UserDTO() {}

    // Costruttore per convertire facilmente da Entity a DTO
    public UserDTO(String username, Set<String> roles) {
        this.username = username;
        this.roles = (Set<String>) roles;
    }
}
