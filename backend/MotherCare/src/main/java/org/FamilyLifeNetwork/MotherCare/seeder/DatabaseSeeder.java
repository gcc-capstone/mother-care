package org.FamilyLifeNetwork.MotherCare.seeder;

import org.FamilyLifeNetwork.MotherCare.followUp.*;
import org.FamilyLifeNetwork.MotherCare.parent.*;
import org.FamilyLifeNetwork.MotherCare.goal.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.FamilyLifeNetwork.MotherCare.resource.*;
import org.FamilyLifeNetwork.MotherCare.user.*;
import org.FamilyLifeNetwork.MotherCare.forms.*;
import java.util.List;
import java.util.UUID;

@Component
public class DatabaseSeeder implements CommandLineRunner {

    private final ResourceRepository resourceRepository;
    private final FollowUpRepository followUpRepository;
    private final GoalRepository goalRepository;
    private final UserRepository userRepository;
    private final JdbcTemplate jdbc;
    private final FormRepository formRepository;
    private final FormResponseRepository formResponseRepository;

    public DatabaseSeeder(UserRepository userRepository, 
        ResourceRepository resourceRepository, 
        FollowUpRepository followUpRepository, 
        GoalRepository goalRepository, 
        FormRepository formRepository,
        FormResponseRepository formResponceRepository,
        JdbcTemplate jdbc) {
        this.userRepository = userRepository;
        this.resourceRepository = resourceRepository;
        this.followUpRepository = followUpRepository;
        this.goalRepository = goalRepository;
        this.formRepository = formRepository;
        this.formResponseRepository = formResponceRepository;
        this.jdbc = jdbc;
    }

    @Override
    public void run(String... args) throws Exception {
        if(!userRepository.findByOidcIssuerAndOidcSubject("https://fixtures.invalid/realms/mothercare", "seed-parent-1").isPresent()) {
            // getting around the keycloak restrictions
            jdbc.update("""
                INSERT INTO users (
                    id, oidc_issuer, oidc_subject, user_type,
                    name, phone_number, household_size, email
                )
                VALUES (?, ?, ?, 'PARENT', ?, ?, ?, ?)
                """,
                UUID.randomUUID(),
                "https://fixtures.invalid/realms/mothercare",
                "seed-parent-1",
                "Demo Parent",
                "202-555-0101",
                3,
                "demo.parent@example.invalid");
        }

        if (resourceRepository.count() == 0) {
            Resource theSparrowsNest = new Resource();
            theSparrowsNest.setName("The Sparrow's Nest");
            theSparrowsNest.setCategory(List.of(category.CLOTHING));
            theSparrowsNest.setCountiesServed(List.of(counties.ALLEGHANY));
            theSparrowsNest.setWebsite("https://www.avaoc.org/programs/sparrowsnest/");
            theSparrowsNest.setPhoneNumber("7242260606");
            theSparrowsNest.setHours(List.of("Wednesday: 1-4pm"));
            theSparrowsNest.setAddress("1917 Freeport Road, Natrona Heights, PA 15065");
            resourceRepository.save(theSparrowsNest);

            Resource westmorlandIntermediateUnit7 = new Resource();
            westmorlandIntermediateUnit7.setName("Westmoreland Intermediate Unit 7 - Early Childhood");
            westmorlandIntermediateUnit7.setCategory(List.of(category.CHILD_BEHAVIOR));
            westmorlandIntermediateUnit7.setCountiesServed(List.of(counties.WESTMORELAND));
            westmorlandIntermediateUnit7.setWebsite("https://www.westmoreland.k12.pa.us/");
            westmorlandIntermediateUnit7.setPhoneNumber("7248362460");
            westmorlandIntermediateUnit7.setAddress("102 Equity Drive, Greensburg, PA 15601");
            resourceRepository.save(westmorlandIntermediateUnit7);
        }

        if (goalRepository.count() == 0) {
            Goal multivitaminGoal = new Goal();
            multivitaminGoal.setName("Take a daily multivitamin");
            multivitaminGoal.setDescription("Take a daily multivitamin to ensure you are getting the necessary nutrients for your health and your baby's development.");
            multivitaminGoal.setCategory(GoalCategories.HEALTH);
            multivitaminGoal.setFrequency("Daily");
            multivitaminGoal.setDueDate(java.sql.Date.valueOf("2027-01-01"));
            multivitaminGoal.setAssignedDate(java.sql.Date.valueOf("2026-12-01"));
            multivitaminGoal.setCompleted(false);
            multivitaminGoal.setReminderFrequency("Daily");
            goalRepository.save(multivitaminGoal);

            Goal visitSparrowsNestGoal = new Goal();
            visitSparrowsNestGoal.setName("Visit The Sparrow's Nest");
            visitSparrowsNestGoal.setDescription("Visit The Sparrow's Nest to access clothing for your upcoming job interview");
            visitSparrowsNestGoal.setCategory(GoalCategories.EMPLOYMENT);
            visitSparrowsNestGoal.setFrequency("Once");
            visitSparrowsNestGoal.setDueDate(java.sql.Date.valueOf("2027-01-01"));
            visitSparrowsNestGoal.setAssignedDate(java.sql.Date.valueOf("2026-12-01"));
            visitSparrowsNestGoal.setCompleted(false);
            visitSparrowsNestGoal.setReminderFrequency("Weekly");
            goalRepository.save(visitSparrowsNestGoal);
        }

        if (followUpRepository.count() == 0) {
            FollowUp sparrowsNestFollowUp = new FollowUp();
            sparrowsNestFollowUp.setName("The Sparrow's Nest Follow-Up");
            sparrowsNestFollowUp.setDueDate(java.sql.Date.valueOf("2027-01-01"));
            sparrowsNestFollowUp.setWouldRecommend(true);
            sparrowsNestFollowUp.setParent((Parent) userRepository.findByOidcIssuerAndOidcSubject("https://fixtures.invalid/realms/mothercare", "seed-parent-1").orElseThrow(() -> new RuntimeException("Parent not found")));
            sparrowsNestFollowUp.setAssignedDate(java.sql.Date.valueOf("2026-12-01"));
            sparrowsNestFollowUp.setFrequencyOfReminders("Weekly");
            sparrowsNestFollowUp.setMessage("How was your experience with The Sparrow's Nest? Please provide feedback.");
            followUpRepository.save(sparrowsNestFollowUp);

            FollowUp westmorelandFollowUp = new FollowUp();
            westmorelandFollowUp.setName("Westmoreland Intermediate Unit 7 Follow-Up");
            westmorelandFollowUp.setDueDate(java.sql.Date.valueOf("2027-01-01"));
            westmorelandFollowUp.setWouldRecommend(true);
            westmorelandFollowUp.setParent((Parent) userRepository.findByOidcIssuerAndOidcSubject("https://fixtures.invalid/realms/mothercare", "seed-parent-1").orElseThrow(() -> new RuntimeException("Parent not found")));
            westmorelandFollowUp.setAssignedDate(java.sql.Date.valueOf("2026-12-01"));
            westmorelandFollowUp.setFrequencyOfReminders("Weekly");
            westmorelandFollowUp.setMessage("How was your experience with Westmoreland Intermediate Unit 7? Please provide feedback.");
            followUpRepository.save(westmorelandFollowUp);
        }

        if (formRepository.count() == 0) {
            Form form = new Form();
            form.setName("Sample Form");
            form.setDescription("A sample form for testing purposes.");
            form.setFormContent("{\"question1\": \"answer1\", \"question2\": \"answer2\"}");
            formRepository.save(form);

            Form form2 = new Form();
            form2.setName("Another Sample Form");
            form2.setDescription("Another sample form for testing purposes.");
            form2.setFormContent("{\"question1\": \"answer1\", \"question2\": \"answer2\"}");
            formRepository.save(form2);
            
        }
        if(formResponseRepository.count() == 0) {
            FormResponse formResponse = new FormResponse();
            formResponse.setName("Sample Form Response");
            formResponse.setForm(formRepository.findById(1L).orElseThrow(() -> new RuntimeException("Form not found")));
            formResponse.setFormContent("{\"question1\": \"answer1\", \"question2\": \"answer2\"}");
            formResponse.setParent((Parent) userRepository.findByOidcIssuerAndOidcSubject("https://fixtures.invalid/realms/mothercare", "seed-parent-1").orElseThrow(() -> new RuntimeException("Parent not found")));
            formResponse.setSubmittedDate(java.sql.Date.valueOf("2026-12-01"));
            formResponseRepository.save(formResponse);

            FormResponse formResponse2 = new FormResponse();
            formResponse2.setName("Another Sample Form Response");
            formResponse2.setForm(formRepository.findById(2L).orElseThrow(() -> new RuntimeException("Form not found")));
            formResponse2.setFormContent("{\"question1\": \"answer1\", \"question2\": \"answer2\"}");
            formResponse2.setParent((Parent) userRepository.findByOidcIssuerAndOidcSubject("https://fixtures.invalid/realms/mothercare", "seed-parent-1").orElseThrow(() -> new RuntimeException("Parent not found")));
            formResponse2.setSubmittedDate(java.sql.Date.valueOf("2026-12-01"));
            formResponseRepository.save(formResponse2);
        }

        
    }
}
