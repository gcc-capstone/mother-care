package org.FamilyLifeNetwork.MotherCare.user;

import org.FamilyLifeNetwork.MotherCare.user.enums.*;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AccessLevel;

import java.util.UUID;
import java.util.Set;
import java.util.HashSet;

@Entity
@Table(name = "users", uniqueConstraints = @UniqueConstraint(columnNames = {"oidc_issuer", "oidc_subject"}))
// @Inheritance(strategy = InheritanceType.JOINED)
@Getter
@NoArgsConstructor //(access = AccessLevel.PROTECTED)
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Setter
    @Column(nullable = false)
    private boolean enabled = true;

    @Setter
    @ElementCollection
    @CollectionTable(
        name = "user_roles",
        joinColumns = @JoinColumn(name = "user_id"),
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "role"})
    )
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Set<UserRole> roles = new HashSet<>();

    @Setter
    @Column(name = "name", length = 20, nullable = false, unique = true)
    private String username;

    @Setter
    @Column(name = "oidc_issuer", length = 512)
    private String oidcIssuer;

    @Setter
    @Column(name = "oidc_subject")
    private String oidcSubject;

    @Setter
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;
}
