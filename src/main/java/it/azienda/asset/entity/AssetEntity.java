package it.azienda.asset.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Entità che rappresenta un bene aziendale (Asset).
 * Utilizza PanacheEntity per avere l'ID autoincrementante e i metodi di accesso al DB pronti.
 */
@Entity
@Table(name = "assets")
public class AssetEntity extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // <--- Questa è la chiave per MySQL AUTO_INCREMENT
    public Long id;

    @Column(nullable = false)
    public String nome; // Es: MacBook Pro 16

    public String marca; // Es: Apple

    @Column(unique = true, nullable = false)
    public String serialNumber; // Codice univoco dell'asset

    public String tipo; // Es: Laptop, Smartphone, Monitor

    public Double valore; // Prezzo di acquisto

    @CreationTimestamp
    @Column(name = "data_creazione", updatable = false) // updatable = false impedisce modifiche future
    public LocalDateTime dataCreazione;

    @UpdateTimestamp
    @Column(name = "data_aggiornamento")
    public LocalDateTime dataAggiornamento;

}