package org.FamilyLifeNetwork.MotherCare.resource;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface ResourceRepository extends JpaRepository<Resource, ResourceID> {

    @Transactional
    @Modifying
    @Query(value = """
            INSERT INTO resources (name, category, countiesServed, address, phone_number, website, prerequisites, hours, notes)
            VALUES (:name, :category, :countiesServed, :address, :phone_number, :website, :prerequisites, :hours, :notes)
            ON CONFLICT (name, category, countiesServed) DO NOTHING
            """, nativeQuery = true)
    void createResourceIfMissing(
            @Param("name") String name,
            @Param("category") String category,
            @Param("countiesServed") String countiesServed,
            @Param("address") String address,
            @Param("phone_number") String phone_number,
            @Param("website") String website,
            @Param("prerequisites") String prerequisites,
            @Param("hours") String hours,
            @Param("notes") String notes
    );

    //TODO: Add a custom search method with postgres

}
