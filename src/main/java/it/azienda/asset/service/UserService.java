/**
 * Questa classe gestisce il passaggio dei dati dal DTO all'Entity.
 * Service che incapsula la logica di business.
 * * - @ApplicationScoped: Rende la classe un "Singleton" gestito da Quarkus (CDI).
 * Viene creata una sola volta e iniettata dove serve.
 * - @Transactional: Fondamentale. Apre una transazione sul DB. Se il salvataggio
 * fallisce (es. per username duplicato), fa il rollback automatico per evitare
 * dati corrotti.
 * - BcryptUtil.bcryptHash(password): Applica un algoritmo di "hashing" (non cifratura).
 * L'hashing è a senso unico: trasforma la password in una stringa irriconoscibile
 * che non può essere decriptata nemmeno da noi.
 */

package it.azienda.asset.service;

import io.quarkus.elytron.security.common.BcryptUtil;
import it.azienda.asset.dto.UserDTO;
import it.azienda.asset.entity.UserEntity;
import it.azienda.asset.exception.UserAlreadyExistsException;
import it.azienda.asset.mapper.UserMapper;
import it.azienda.asset.repository.UserRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class UserService {

    @Inject
    UserRepository userRepository;

    @Inject
    UserMapper userMapper;

    @Transactional
    public UserDTO registerUser(UserDTO dto) {
        // 1. Validazione unicità
        if (userRepository.existsByUsername(dto.username)) {
            throw new UserAlreadyExistsException(dto.username);
        }

        // 2. Usiamo il mapper per creare l'entità dal DTO
        UserEntity user = userMapper.toEntity(dto);

        // 3. Hashing della password
        user.setPassword(BcryptUtil.bcryptHash(dto.password));

        // 4. Persistenza
        userRepository.persist(user);

        // 5. Ritorniamo il DTO
        return userMapper.toDTO(user);
    }
}