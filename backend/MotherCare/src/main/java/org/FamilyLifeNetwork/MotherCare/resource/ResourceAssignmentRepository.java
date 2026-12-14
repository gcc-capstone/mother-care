package org.FamilyLifeNetwork.MotherCare.resource;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ResourceAssignmentRepository extends JpaRepository<ResourceAssignment, Long> {
    List<ResourceAssignment> findAllByParent_Id(UUID parentId);

    Optional<ResourceAssignment> findByParent_IdAndResource_Id(UUID parentId, Long resourceId);
}
