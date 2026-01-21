package it.azienda.asset.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import it.azienda.asset.entity.AssetEntity;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AssetDTO {

    // Campi tecnici: Sola lettura (non compaiono nel Body della Request in Swagger)
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public Long id;

    // Campi Input: Obbligatori e visibili nella Request
    @NotBlank(message = "Il nome dell'asset è obbligatorio")
    public String nome;

    @NotBlank(message = "La marca deve essere specificata")
    public String marca;

    @NotBlank(message = "Il serial number è obbligatorio")
    public String serialNumber;

    public String tipo;

    @NotNull(message = "Il valore non può essere vuoto")
    @Min(value = 0, message = "Il valore deve essere maggiore di zero")
    public Double valore;

    // Date: Sola lettura per l'utente, gestite dal sistema
    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
    public LocalDateTime dataCreazione;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
    public LocalDateTime dataAggiornamento;

    // Metodo statico per mappare l'Entity nel DTO
    public static AssetDTO fromEntity(AssetEntity entity) {
        if (entity == null) return null;
        AssetDTO dto = new AssetDTO();
        dto.id = entity.id;
        dto.nome = entity.nome;
        dto.marca = entity.marca;
        dto.serialNumber = entity.serialNumber;
        dto.tipo = entity.tipo;
        dto.valore = entity.valore;
        dto.dataCreazione = entity.dataCreazione;
        dto.dataAggiornamento = entity.dataAggiornamento;
        return dto;
    }
}