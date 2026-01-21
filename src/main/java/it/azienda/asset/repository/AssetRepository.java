package it.azienda.asset.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import it.azienda.asset.entity.AssetEntity;
import javax.enterprise.context.ApplicationScoped;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class AssetRepository implements PanacheRepository<AssetEntity> {

    /**
     * Cerca un asset tramite il suo numero seriale.
     */
    public AssetEntity findBySerialNumber(String serialNumber) {
        return find("serialNumber", serialNumber).firstResult();
    }

    /**
     * NUOVO: Trova l'asset associato a una specifica istanza di processo BPMN.
     * Fondamentale per recuperare i dati quando l'admin deve approvare un task manuale.
     */
    public Optional<AssetEntity> findByProcessInstanceId(String processInstanceId) {
        return find("processInstanceId", processInstanceId).firstResultOptional();
    }

    /**
     * NUOVO: Recupera tutti gli asset in base allo stato (es. "PENDING", "APPROVED").
     * Utile per le future dashboard del 2026.
     */
    public List<AssetEntity> findByStato(String stato) {
        return list("stato", stato);
    }
}