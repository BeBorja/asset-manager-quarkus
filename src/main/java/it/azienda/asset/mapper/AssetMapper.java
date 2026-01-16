package it.azienda.asset.mapper;

import it.azienda.asset.dto.AssetDTO;
import it.azienda.asset.entity.AssetEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "jakarta") // Fondamentale per Quarkus
public interface AssetMapper {

    // Questo genererà automaticamente la copia di dataCreazione e dataAggiornamento
    AssetDTO toDTO(AssetEntity entity);

    AssetEntity toEntity(AssetDTO dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dataCreazione", ignore = true)
    @Mapping(target = "dataAggiornamento", ignore = true)
    void updateEntityFromDTO(AssetDTO dto, @MappingTarget AssetEntity entity);
}