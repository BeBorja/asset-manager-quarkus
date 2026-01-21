package it.azienda.asset.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import javax.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

@Entity
@Table(name = "assets")
public class AssetEntity extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public String nome;

    public String marca;

    @Column(unique = true, nullable = false)
    public String serialNumber;

    public String tipo;

    public Double valore;

    // --- NUOVI CAMPI PER INTEGRAZIONE BPMN ---

    public String stato; // Esempio: PENDING, APPROVED, REJECTED

    @Column(name = "process_instance_id")
    public String processInstanceId; // Per tracciare quale processo sta gestendo questo asset

    @Column(columnDefinition = "TEXT")
    public String note; // Eventuali note dell'approvatore manuale

    // -----------------------------------------

    @CreationTimestamp
    @Column(name = "data_creazione", updatable = false)
    public LocalDateTime dataCreazione;

    @UpdateTimestamp
    @Column(name = "data_aggiornamento")
    public LocalDateTime dataAggiornamento;
}