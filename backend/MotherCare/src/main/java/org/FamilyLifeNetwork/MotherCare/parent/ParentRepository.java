package org.FamilyLifeNetwork.MotherCare.parent;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;
import java.util.UUID;

public interface ParentRepository extends JpaRepository<Parent, UUID> {
    // prevents duplicates
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Parent> findForAssignmentById(UUID id);
}
