package org.FamilyLifeNetwork.MotherCare.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByOidcIssuerAndOidcSubjectAndEnabledTrue(String issuer, String subject);

    @Transactional
    @Modifying
    @Query(value = """
            INSERT INTO users (id, oidc_issuer, oidc_subject)
            VALUES (:id, :issuer, :subject)
            ON CONFLICT (oidc_issuer, oidc_subject) DO NOTHING
            """, nativeQuery = true)
    void createProfileIfMissing(
            @Param("id") UUID id,
            @Param("issuer") String issuer,
            @Param("subject") String subject
    );
}
