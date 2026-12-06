package org.FamilyLifeNetwork.MotherCare.seeder;

import org.FamilyLifeNetwork.MotherCare.goal.GoalRepository;
import org.FamilyLifeNetwork.MotherCare.followUp.FollowUpRepository;
import org.FamilyLifeNetwork.MotherCare.resource.ResourceRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    public DatabaseSeeder(ResourceRepository resourceRepository, FollowUpRepository followUpRepository, GoalRepository goalRepository) {
        // Constructor
    }

    @Override
    public void run(String... args) throws Exception {
        // Seed the database here
    }

}
