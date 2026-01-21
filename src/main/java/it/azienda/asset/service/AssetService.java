package it.azienda.asset.service;

import it.azienda.asset.dto.AssetDTO;
import it.azienda.asset.entity.AssetEntity;
import it.azienda.asset.mapper.AssetMapper;
import it.azienda.asset.repository.AssetRepository;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.transaction.Transactional;
import javax.ws.rs.BadRequestException;
import javax.ws.rs.NotFoundException;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;

import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class AssetService {

    @Inject
    AssetRepository assetRepository;

    @Inject
    AssetMapper assetMapper;

    // --- METODI ESISTENTI ---

    public List<AssetDTO> listAll() {
        return assetRepository.listAll().stream()
                .map(assetMapper::toDTO)
                .collect(Collectors.toList());
    }

    public AssetDTO findById(Long id) {
        AssetEntity entity = assetRepository.findById(id);
        if (entity == null) {
            throw new NotFoundException("Impossibile trovare l'asset: non è presente un asset con ID " + id + " nel sistema");
        }
        return assetMapper.toDTO(entity);
    }

    @Transactional
    public AssetDTO save(AssetDTO dto) {
        // 1. Controllo se esiste già
        boolean exists = AssetEntity.find("serialNumber", dto.serialNumber).count() > 0;

        if (exists) {
            // Lanciamo una WebApplicationException che Quarkus/Kogito intercetta
            throw new WebApplicationException(
                    "L'asset con Serial Number " + dto.serialNumber + " esiste già a sistema.",
                    Response.Status.CONFLICT // Errore 409
            );
        }

        // 2. Se non esiste, procedi al salvataggio
        AssetEntity entity = new AssetEntity();
        // ... mappatura campi ...
        entity.persist();
        return AssetDTO.fromEntity(entity);
    }

    // --- NUOVI METODI PER INTEGRAZIONE BPMN (KOGITO) ---

    /**
     * Metodo chiamato dal BPMN all'inizio del processo o dopo l'approvazione automatica.
     * Salva l'asset nel DB collegandolo all'ID del processo.
     */
    @Transactional
    public void persistit(AssetDTO dto, String processInstanceId, String esitoDmn) {
        // 1. Verifichiamo se esiste già
        AssetEntity existing = assetRepository.findBySerialNumber(dto.serialNumber);

        if (existing != null) {
            // Lanciamo l'eccezione: Kogito la intercetta e restituisce un errore al chiamante (POST)
            throw new WebApplicationException(
                    "Blocco Processo: L'asset con Serial Number " + dto.serialNumber + " è già censito a sistema.",
                    Response.Status.CONFLICT // Restituisce un HTTP 409
            );
        }

        // 2. Se non esiste, creiamo la nuova entity
        AssetEntity entity = assetMapper.toEntity(dto);
        entity.processInstanceId = processInstanceId;
        entity.stato = (esitoDmn != null) ? esitoDmn : "PENDING";

        assetRepository.persist(entity);
        System.out.println(">>> BPMN LOG: Nuovo Asset creato con successo: " + entity.nome);
    }

    /**
     * Metodo chiamato dopo un Task Manuale per aggiornare l'esito finale.
     */
    @Transactional
    public void updateFinalState(String processInstanceId, String statoFinale, String note) {
        assetRepository.findByProcessInstanceId(processInstanceId).ifPresent(entity -> {
            entity.stato = statoFinale;
            entity.note = note;
            assetRepository.persist(entity);
            System.out.println(">>> BPMN LOG: Stato finale aggiornato a " + statoFinale + " per l'asset " + entity.nome);
        });
    }

    // --- RESTANTI METODI ESISTENTI ---

    @Transactional
    public AssetDTO update(Long id, AssetDTO dto) {
        AssetEntity entity = assetRepository.findById(id);
        if (entity == null) throw new NotFoundException("Impossibile aggiornare: Asset non trovato");

        AssetEntity existingWithSameSerial = assetRepository.findBySerialNumber(dto.serialNumber);
        if (existingWithSameSerial != null && !existingWithSameSerial.id.equals(id)) {
            throw new BadRequestException("Operazione non riuscita: il serial Number '" + dto.serialNumber + "' è già presente nel sistema");
        }

        assetMapper.updateEntityFromDTO(dto, entity);
        return assetMapper.toDTO(entity);
    }

    @Transactional
    public void delete(Long id) {
        AssetEntity entity = assetRepository.findById(id);
        if (entity == null) throw new NotFoundException("Impossibile eliminare: non è presente un asset con ID " + id + " nel sistema");
        assetRepository.deleteById(id);
    }
}