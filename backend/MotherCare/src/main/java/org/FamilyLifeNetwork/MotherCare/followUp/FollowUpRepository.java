package org.FamilyLifeNetwork.MotherCare.followUp;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Repository 
public interface FollowUpRepository extends JpaRepository<FollowUp, UUID> {

    @Transactional
    @Modifying
    @Query(value = """
            INSERT INTO follow_ups (id, name, wouldRecommend, parent, message, frequencyOfReminders)
            VALUES (:id, :name, :wouldRecommend, :parent, :message, :frequencyOfReminders)
            ON CONFLICT (id) DO NOTHING
            """, nativeQuery = true)
    void createFollowUpIfMissing(
            @Param("id") UUID id,
            @Param("name") String name,
            @Param("wouldRecommend") boolean wouldRecommend,
            @Param("parentID") String parent,
            @Param("message") String message,
            @Param("frequencyOfReminders") String frequencyOfReminders
    );

}
