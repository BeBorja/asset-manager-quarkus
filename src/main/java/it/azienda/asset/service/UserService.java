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
import jakarta.ws.rs.BadRequestException; // Importante per l'errore 400

import java.util.Collection;
import java.util.List;

@ApplicationScoped
public class UserService {

    @Inject
    UserRepository userRepository;

    @Inject
    UserMapper userMapper;

    // Definiamo i ruoli permessi come costante
    private static final List<String> ALLOWED_ROLES = List.of("USER", "ADMIN");

    @Transactional
    public UserDTO registerUser(UserDTO dto) {
        // 1. Validazione unicità
        if (userRepository.existsByUsername(dto.username)) {
            throw new UserAlreadyExistsException(dto.username);
        }

        // 2. NUOVO: Validazione Ruoli (Evita l'errore 500)
        validateRoles(dto.roles);

        // 3. Usiamo il mapper per creare l'entità dal DTO
        UserEntity user = userMapper.toEntity(dto);

        // 4. Hashing della password (Fondamentale per la sicurezza)
        user.setPassword(BcryptUtil.bcryptHash(dto.password));

        // 5. Persistenza
        userRepository.persist(user);

        // 6. Ritorniamo il DTO (il mapper dovrebbe ignorare la password nel ritorno per sicurezza)
        return userMapper.toDTO(user);
    }

    /**
     * Metodo privato di supporto per validare i ruoli.
     * Se trova un ruolo non valido, lancia un BadRequestException (Errore 400).
     */
    private void validateRoles(Collection<String> roles) {
        if (roles == null || roles.isEmpty()) {
            throw new BadRequestException("L'utente deve avere almeno un ruolo (USER o ADMIN).");
        }

        for (String role : roles) {
            if (!ALLOWED_ROLES.contains(role.toUpperCase())) {
                throw new BadRequestException("Ruolo non valido: '" + role + "'. I valori ammessi sono solo USER o ADMIN.");
            }
        }
    }
}