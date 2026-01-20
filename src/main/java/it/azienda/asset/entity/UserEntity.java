/**
 * Questa classe è la più complessa perché deve parlare contemporaneamente con Hibernate (Database) e Quarkus Security.
 * Entità JPA che mappa l'utente e i suoi permessi sul database.
 * * --- ANNOTAZIONI JPA (Database) ---
 * - @Entity & @Table: Definiscono questa classe come una tabella SQL chiamata 'users'.
 * - @ElementCollection: Fondamentale. Indica a Hibernate che il campo 'roles' non è una
 * semplice colonna, ma una collezione di elementi (stringhe) che verranno salvati
 * in una tabella separata.
 * - @CollectionTable: Specifica i dettagli della tabella secondaria (user_roles) e
 * la colonna di collegamento (user_id) tramite JoinColumn.
 * - @FetchType.EAGER: Forza il caricamento dei ruoli insieme all'utente. Senza questo,
 * Quarkus non saprebbe i permessi dell'utente al momento del login.
 * * --- ANNOTAZIONI QUARKUS SECURITY ---
 * - @Username: Indica che la colonna 'username' è l'identificativo per il login.
 * - @Password: Indica dove risiede l'hash della password per il confronto di sicurezza.
 * - @RolesValue: Dice a Quarkus che la collezione 'roles' contiene i nomi dei permessi
 * (es. "ADMIN") da usare con @RolesAllowed.
 */

package it.azienda.asset.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import io.quarkus.security.jpa.Password;
import io.quarkus.security.jpa.Roles;
import io.quarkus.security.jpa.UserDefinition;
import io.quarkus.security.jpa.Username;
import jakarta.persistence.*;
import java.util.Set;

@Entity
@Table(name = "users")
@UserDefinition
public class UserEntity extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Username
    @Column(nullable = false, unique = true)
    private String username;

    @Password
    @Column(nullable = false)
    private String password;

    @Roles // Indica a Quarkus: "Queste stringhe sono i ruoli per la sicurezza"
    @ElementCollection(fetch = FetchType.EAGER) // <--- QUESTA È LA CHIAVE
    @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "role")
    private Set<String> roles;

    // Costruttore vuoto (necessario per JPA)
    public UserEntity() {}

    // Costruttore completo
    public UserEntity(String username, String password, Set<String> roles) {
        this.username = username;
        this.password = password;
        this.roles = roles;
    }

    // Getters e Setters
    public Long getId() {
        return id;
    }
    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }
    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }

    public Set<String> getRoles() {
        return roles;
    }
    public void setRoles(Set<String> roles) {
        this.roles = roles;
    }
}