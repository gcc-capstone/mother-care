package org.FamilyLifeNetwork.MotherCare.followUp;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.UUID;

@Repository 
public interface FollowUpRepository extends JpaRepository<FollowUp, Long> {

    @Transactional
    @Modifying
    @Query(value = """
            INSERT INTO follow_ups (name, dueDate, wouldRecommend, parent_id, message, frequencyOfReminders, assigned_date, feedback)
            VALUES (:name, :dueDate, :wouldRecommend, :parentId, :message, :frequencyOfReminders, :assignedDate, :feedback)
            """, nativeQuery = true)
    void createFollowUpIfMissing(
            @Param("name") String name,
            @Param("dueDate") Date dueDate,
            @Param("wouldRecommend") boolean wouldRecommend,
            @Param("parentId") UUID parentId,
            @Param("message") String message,
            @Param("frequencyOfReminders") String frequencyOfReminders,
            @Param("assignedDate") Date assignedDate,
            @Param("feedback") String feedback
    );

}
