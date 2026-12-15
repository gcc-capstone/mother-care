package org.FamilyLifeNetwork.MotherCare.goal;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Repository
public interface GoalRepository extends JpaRepository<Goal, Long> {
    List<Goal> findAllByParent_IdOrderByDueDateAscIdAsc(UUID parentId);

    @Transactional
    @Modifying
    @Query(value = """
            INSERT INTO goals (name, category, description, frequency, reminder_frequency, due_date, assigned_date, completed)
            VALUES (:name, :category, :description, :frequency, :reminderFrequency, :dueDate, :assignedDate, :completed)
            """, nativeQuery = true)
    void createGoalIfMissing(
            @Param("name") String name,
            @Param("category") String category,
            @Param("description") String description,
            @Param("frequency") String frequency,
            @Param("reminder_frequency") String reminderFrequency,
            @Param("due_date") java.util.Date dueDate,
            @Param("assigned_date") java.util.Date assignedDate,
            @Param("completed") boolean completed
    );

    //TODO: Add custom searches with postgres 

}
