package org.FamilyLifeNetwork.MotherCare.seeder;

import org.FamilyLifeNetwork.MotherCare.goal.GoalRepository;
import org.FamilyLifeNetwork.MotherCare.followUp.FollowUpRepository;
import org.FamilyLifeNetwork.MotherCare.followUp.FollowUp;
import org.FamilyLifeNetwork.MotherCare.goal.Goal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.FamilyLifeNetwork.MotherCare.resource.*;
import java.util.List;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    private final ResourceRepository resourceRepository;
    private final FollowUpRepository followUpRepository;
    private final GoalRepository goalRepository;

    public DatabaseSeeder(ResourceRepository resourceRepository, FollowUpRepository followUpRepository, GoalRepository goalRepository) {
        this.resourceRepository = resourceRepository;
        this.followUpRepository = followUpRepository;
        this.goalRepository = goalRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // Add resources from actual documents
        Resource theSparrowsNest = new Resource();
        theSparrowsNest.setResourceID(new ResourceID("The Sparrow's Nest", category.CLOTHING, List.of(counties.ALLEGHANY)));
        theSparrowsNest.setWebsite("https://www.avaoc.org/programs/sparrowsnest/");
        theSparrowsNest.setPhoneNumber("(724) 226-0606");
        theSparrowsNest.setHours(List.of("Wednesday: 1-4pm"));
        resourceRepository.save(theSparrowsNest);
        
        Resource westmorlandIntermediateUnit7 = new Resource();
        westmorlandIntermediateUnit7.setResourceID(new ResourceID("Westmoreland Intermediate Unit 7 - Early Childhood", category.CHILD_BEHAVIOR, List.of(counties.WESTMORELAND)));
        westmorlandIntermediateUnit7.setWebsite("https://www.westmoreland.k12.pa.us/");
        westmorlandIntermediateUnit7.setPhoneNumber("724-836-2460");
        westmorlandIntermediateUnit7.setAddress("102 Equity Drive, Greensburg, PA 15601");
        resourceRepository.save(westmorlandIntermediateUnit7);
        // Add follow-ups 
        
        // Add goals
    }

}
