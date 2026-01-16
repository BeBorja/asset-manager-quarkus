package it.azienda.asset.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import it.azienda.asset.entity.AssetEntity;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public class AssetDTO {
    public Long id;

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

    @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
    public LocalDateTime dataCreazione;

    @JsonFormat(pattern = "dd/MM/yyyy HH:mm:ss")
    public LocalDateTime dataAggiornamento;

    // Metodo statico per mappare l'Entity nel DTO
    public static AssetDTO fromEntity(AssetEntity entity) {
        AssetDTO dto = new AssetDTO();
        dto.id = entity.id;
        dto.nome = entity.nome;
        dto.marca = entity.marca;
        dto.serialNumber = entity.serialNumber;
        dto.tipo = entity.tipo;
        dto.valore = entity.valore;
        // Fondamentale: copiamo le date qui!
        dto.dataCreazione = entity.dataCreazione;
        dto.dataAggiornamento = entity.dataAggiornamento;
        return dto;
    }
}