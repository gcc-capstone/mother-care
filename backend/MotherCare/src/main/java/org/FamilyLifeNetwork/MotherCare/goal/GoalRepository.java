package org.FamilyLifeNetwork.MotherCare.goal;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface GoalRepository extends JpaRepository<Goal, GoalID> {
    @Transactional
    @Modifying
    @Query(value = """
            INSERT INTO goals (name, category, description, frequency, dueDate, assignedDate, completed)
            VALUES (:name, :category, :description, :frequency, :dueDate, :assignedDate, :completed)
            ON CONFLICT (name, dueDate) DO NOTHING
            """, nativeQuery = true)
    void createGoalIfMissing(
            @Param("name") String name,
            @Param("category") String category,
            @Param("description") String description,
            @Param("frequency") String frequency,
            @Param("dueDate") java.util.Date dueDate,
            @Param("assignedDate") java.util.Date assignedDate,
            @Param("completed") boolean completed
    );

    //TODO: Add custom searches with postgres 

}
