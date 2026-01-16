package it.azienda.asset.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import it.azienda.asset.entity.UserEntity;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.Optional;

@ApplicationScoped
public class UserRepository implements PanacheRepository<UserEntity> {

    /**
     * Trova un utente tramite il suo username.
     */
    public Optional<UserEntity> findByUsername(String username) {
        return find("username", username).firstResultOptional();
    }

    /**
     * Verifica se un username esiste già nel database.
     */
    public boolean existsByUsername(final String username) {
        return count("username", username) > 0;
    }
}