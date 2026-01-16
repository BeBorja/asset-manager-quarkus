package it.azienda.asset.error;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public class ErrorResponse {
    // Il nome del campo qui determina la "chiave" nel JSON
    public String messaggio;   // Deve chiamarsi messaggio, non errore
    public int codice;

    // Definiamo il pattern italiano: giorno/mese/anno ora:minuti:secondi
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy HH:mm:ss")
    public LocalDateTime timestamp;

    public ErrorResponse(String messaggio, int codice) {
        this.messaggio = messaggio;
        this.codice = codice;
        this.timestamp = LocalDateTime.now();
    }
}