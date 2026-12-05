package org.FamilyLifeNetwork.MotherCare.user;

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
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "user_type")
@Getter
@NoArgsConstructor //(access = AccessLevel.PROTECTED)
public class User {

    @Id
    private UUID id;

    @Column(name = "oidc_issuer", nullable = false, length = 512)
    private String oidcIssuer;

    @Column(name = "oidc_subject", nullable = false)
    private String oidcSubject;

}
