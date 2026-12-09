package org.FamilyLifeNetwork.MotherCare.resource;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.util.List;
import lombok.Setter;



@Entity
@Table(name = "resources", uniqueConstraints = {@UniqueConstraint(columnNames = {"name", "category", "countiesServed"})})
@Getter
@Setter
@NoArgsConstructor
public class Resource {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    
    @Column(name = "name", nullable = false, length = 512)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 512)
    private List<category> category;

    @Enumerated(EnumType.STRING)
    @Column(name = "countiesServed", nullable = false, length = 512)
    private List<counties> countiesServed;

    @Column(name = "address", nullable = true, length = 512)
    private String address;

    @Column(name = "phone_number", nullable = true, length = 12)
    private String phoneNumber;

    @Column(name = "website", nullable = true, length = 512)
    private String website;

    @Column(name = "prerequisites", nullable = true, length = 512)
    private String prerequisites;

    @Column(name = "hours", nullable = true, length = 512)
    private List<String> hours;

    @Column(name = "notes", nullable = true, length = 512)
    private String notes;
    

}