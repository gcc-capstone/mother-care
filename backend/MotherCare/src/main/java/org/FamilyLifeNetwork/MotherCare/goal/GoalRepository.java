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
            INSERT INTO goals (name, dueDate, category, parent, message)
            VALUES (:name, :dueDate, :category, :parent, :message)
            ON CONFLICT (name, dueDate) DO NOTHING
            """, nativeQuery = true)
    void createGoalIfMissing(
            @Param("name") String name,
            @Param("dueDate") java.util.Date dueDate,
            @Param("category") String category,
            @Param("parent") String parent,
            @Param("message") String message
    );

    //TODO: Add custom searches with postgres

}
