package it.azienda.asset.mapper;

import it.azienda.asset.dto.UserDTO; // <--- AGGIUNGI QUESTO
import it.azienda.asset.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "jakarta")
public interface UserMapper { // Ti consiglio di chiamarla solo UserMapper

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "password", ignore = true)
    UserEntity toEntity(UserDTO dto);

    UserDTO toDTO(UserEntity entity);
}