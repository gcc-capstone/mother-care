package org.FamilyLifeNetwork.MotherCare.followUp;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Repository 
public interface FollowUpRepository extends JpaRepository<FollowUp, Long> {

    @Transactional
    @Modifying
    @Query(value = """
            INSERT INTO follow_ups (id, name, dueDate, wouldRecommend, parent, message, frequencyOfReminders, assigned_date, feedback)
            VALUES (:id, :name, :dueDate, :wouldRecommend, :parent, :message, :frequencyOfReminders, :assignedDate, :feedback)
            ON CONFLICT (id) DO NOTHING
            """, nativeQuery = true)
    void createFollowUpIfMissing(
            @Param("id") Long id,
            @Param("name") String name,
            @Param("dueDate") Date dueDate,
            @Param("wouldRecommend") boolean wouldRecommend,
            @Param("parentID") String parent,
            @Param("message") String message,
            @Param("frequencyOfReminders") String frequencyOfReminders,
            @Param("assignedDate") Date assignedDate,
            @Param("feedback") String feedback
    );

}
