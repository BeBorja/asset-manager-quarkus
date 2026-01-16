/**
 * REPOSITORY: L'ACCESSO DIRETTO AI DATI (DATA ACCESS LAYER)
 * * PERCHÉ QUESTA CLASSE?
 * 1. Astrazione SQL: Grazie a PanacheRepository, non dobbiamo scrivere query SQL 
 * manuali (come "SELECT * FROM assets"). Quarkus le genera per noi.
 * 2. Metodi Standard: Ereditiamo automaticamente metodi pronti all'uso come:
 * - persist(): per salvare un'entità.
 * - listAll(): per recuperare tutti i record.
 * - findById(): per cercare un asset specifico tramite ID.
 * - deleteById(): per rimuovere un asset.
 * 3. Incapsulamento: Se in futuro dovessimo scrivere query complesse (es. "trova 
 * tutti i laptop Apple più costosi di 1000€"), il posto giusto dove scriverle è qui.
 */
package it.azienda.asset.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import it.azienda.asset.entity.AssetEntity;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class AssetRepository implements PanacheRepository<AssetEntity> {

    // Al momento è vuoto perché i metodi di Panache bastano per le operazioni base.
    // Qui aggiungeremo metodi custom come 'findBySerialNumber' se necessario.
}