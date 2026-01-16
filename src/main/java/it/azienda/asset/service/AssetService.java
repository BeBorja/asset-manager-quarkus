/**
 * SERVICE: IL CERVELLO DELLA LOGICA DI BUSINESS
 * * PERCHÉ QUESTA CLASSE?
 * 1. Separazione delle responsabilità: Non scriviamo logica nel Controller (Resource). 
 * Il Service fa da "ponte" tra il web e il database.
 * 2. Transazionalità: Grazie a @Transactional, se qualcosa fallisce durante il salvataggio, 
 * il database annulla tutto automaticamente (Rollback), evitando dati corrotti.
 * 3. Data Mapping: Qui trasformiamo gli oggetti AssetDTO (che viaggiano sul web) 
 * in AssetEntity (che vengono salvati su MySQL).
 */
package it.azienda.asset.service;

import it.azienda.asset.dto.AssetDTO;
import it.azienda.asset.entity.AssetEntity;
import it.azienda.asset.exception.AssetNotFoundException;
import it.azienda.asset.mapper.AssetMapper;
import it.azienda.asset.repository.AssetRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.PersistenceException;
import jakarta.transaction.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class AssetService {

    @Inject
    AssetRepository assetRepository;

    @Inject
    AssetMapper assetMapper; // Deve esserci @Inject sopra!

    @Transactional
    public AssetDTO createAsset(AssetDTO dto) {
        AssetEntity entity = new AssetEntity();
        entity.nome = dto.nome;
        entity.marca = dto.marca;
        entity.serialNumber = dto.serialNumber;
        entity.tipo = dto.tipo;
        entity.valore = dto.valore;

        // Persistenza sul database tramite Panache
        assetRepository.persist(entity);

        dto.id = entity.id; // Aggiorniamo il DTO con l'ID generato dal DB
        return AssetDTO.fromEntity(entity);
    }

    public List<AssetDTO> getAllAssets() {
        return assetRepository.listAll().stream()
                .map(assetMapper::toDTO) // Usa il mapper ufficiale iniettato
                .collect(Collectors.toList());
    }

    public AssetDTO getAssetById(Long id) {
        // 1. Cerchiamo l'entità o lanciamo l'eccezione se manca
        AssetEntity entity = assetRepository.findByIdOptional(id)
                .orElseThrow(() -> new AssetNotFoundException("Asset con ID " + id + " non trovato"));

        // 2. Passiamo l'entità (che ora siamo certi esista) al mapper
        return assetMapper.toDTO(entity);
    }

    @Transactional
    public AssetDTO updateAsset(Long id, AssetDTO dto) {
        // 1. Recuperi l'entità dal DB tramite ID
        AssetEntity entity = assetRepository.findByIdOptional(id)
                .orElseThrow(() -> new AssetNotFoundException("Asset non trovato"));

        // 2. Aggiorni l'entità TROVATA con i dati del DTO
        // IMPORTANTE: MapStruct deve usare @MappingTarget per NON creare un nuovo oggetto
        assetMapper.updateEntityFromDTO(dto, entity);

        // 3. Ritorna il DTO
        return assetMapper.toDTO(entity);
    }

    @Transactional
    public void deleteAsset(Long id) {
        // Verifico se esiste prima di cancellare per lanciare l'eccezione corretta
        if (!assetRepository.deleteById(id)) {
            throw new AssetNotFoundException("Impossibile eliminare: Asset " + id + " non trovato");
        }
    }


}