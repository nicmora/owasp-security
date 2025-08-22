package pe.seek.owaspsecurity.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

/**
 * Entidad User para autenticación. Almacena contraseñas con BCrypt y roles para RBAC.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Nombre de usuario único usado para login (podría ser email en un caso real).
     */
    @Column(nullable = false, unique = true, length = 100)
    private String username;

    /**
     * Hash de contraseña con BCrypt. Nunca guardar texto plano.
     */
    @Column(nullable = false, length = 100)
    private String password;

    @Column(nullable = false)
    private boolean enabled = true;

    /**
     * Conjunto de roles del usuario. Se almacena en tabla secundaria users_roles.
     */
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "users_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "role", length = 20, nullable = false)
    @Builder.Default
    private Set<Role> roles = new HashSet<>();
}

