package org.FamilyLifeNetwork.MotherCare.forms;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FormAssignmentRepository extends JpaRepository<FormAssignment, Long> {
    // All of one mother's assigned forms, soonest due first
    List<FormAssignment> findAllByParent_IdOrderByDueDateAsc(UUID parentId);

    // One assignment, but only if it belongs to this mother
    Optional<FormAssignment> findByIdAndParent_Id(Long id, UUID parentId);
}