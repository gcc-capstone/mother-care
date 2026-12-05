// package org.FamilyLifeNetwork.MotherCare.parent;

// import org.springframework.data.jpa.repository.JpaRepository;
// import org.springframework.data.jpa.repository.Modifying;
// import org.springframework.data.jpa.repository.Query;
// import org.springframework.data.repository.query.Param;
// import org.springframework.stereotype.Repository;
// import org.springframework.transaction.annotation.Transactional;

// import java.util.Optional;
// import java.util.UUID;

// @Repository 
// public interface ParentRepository extends JpaRepository<Parent, UUID>  {
//     //TODO: Ask Josh about how he wants to handle seperating the parents and the users in the database
//     Optional<Parent> findByOidcIssuerAndOidcSubject(String issuer, String subject);

//     @Transactional
//     @Modifying
//     @Query(value = """
//             INSERT INTO parents (id, oidc_issuer, oidc_subject)
//             VALUES (:id, :issuer, :subject)
//             ON CONFLICT (oidc_issuer, oidc_subject) DO NOTHING
//             """, nativeQuery = true)
//     void createProfileIfMissing(
//             @Param("id") UUID id,
//             @Param("issuer") String issuer,
//             @Param("subject") String subject
//     );
    
// }
