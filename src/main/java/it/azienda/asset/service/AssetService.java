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
import it.azienda.asset.mapper.AssetMapper;
import it.azienda.asset.repository.AssetRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class AssetService {

    @Inject
    AssetRepository assetRepository;

    @Inject
    AssetMapper assetMapper; // Assumendo che tu abbia un mapper, altrimenti facciamo a mano

    public List<AssetDTO> listAll() {
        return assetRepository.listAll().stream()
                .map(assetMapper::toDTO)
                .collect(Collectors.toList());
    }

    public AssetDTO findById(Long id) {
        AssetEntity entity = assetRepository.findById(id);

        // Se l'entity è null, lanciamo l'eccezione con il tuo messaggio personalizzato
        if (entity == null) {
            throw new NotFoundException("Impossibile trovare l'asset: non è presente un asset con ID " + id + " nel sistema");
        }

        return assetMapper.toDTO(entity);
    }

    @Transactional
    public void save(AssetDTO dto) {
        // Controllo unicità
        if (assetRepository.findBySerialNumber(dto.serialNumber) != null) {
            throw new BadRequestException("Operazione non riuscita: il serial Number '" + dto.serialNumber + "' è già presente nel sistema");
        }

        AssetEntity entity = assetMapper.toEntity(dto);
        assetRepository.persist(entity);
    }

    @Transactional
    public AssetDTO update(Long id, AssetDTO dto) {
        AssetEntity entity = assetRepository.findById(id);
        if (entity == null) {
            throw new NotFoundException("Impossibile aggiornare: Asset non trovato");
        }

        // Controllo unicità: se il serial cambia, verifichiamo che il nuovo non sia già usato
        AssetEntity existingWithSameSerial = assetRepository.findBySerialNumber(dto.serialNumber);
        if (existingWithSameSerial != null && !existingWithSameSerial.id.equals(id)) {
            throw new BadRequestException("Operazione non riuscita: il serial Number '" + dto.serialNumber + "' è già presente nel sistema");
        }

        assetMapper.updateEntityFromDTO(dto, entity);
        return assetMapper.toDTO(entity);
    }

    @Transactional
    public void delete(Long id) {
        // Cerchiamo l'asset prima di eliminarlo per poter dare un messaggio preciso
        AssetEntity entity = assetRepository.findById(id);

        if (entity == null) {
            throw new NotFoundException("Impossibile eliminare: non è presente un asset con ID " + id + " nel sistema");
        }

        assetRepository.deleteById(id);
    }
}