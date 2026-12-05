package org.FamilyLifeNetwork.MotherCare.resource;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import java.util.List;

@Entity
@Table(name = "resources", uniqueConstraints = @UniqueConstraint(columnNames = {"name", "category", "countiesServed"}))
@Getter
@NoArgsConstructor
public class Resource {
    @EmbeddedId
    private ResourceID resourceID;
    // @Column(name = "name", nullable = false, length = 512)
    // private String name;

    // @Column(name = "category", nullable = false, length = 512)
    // private String category;

    // @Column(name = "countiesServed", nullable = false, length = 512)
    // private List<String> county;

    @Column(name = "address", nullable = true, length = 512)
    private String address;

    @Column(name = "phone_number", nullable = true, length = 11)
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