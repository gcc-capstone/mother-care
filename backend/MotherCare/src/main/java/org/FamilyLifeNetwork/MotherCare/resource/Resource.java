package org.FamilyLifeNetwork.MotherCare.resource;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AccessLevel;
import java.util.List;

import java.util.UUID;

@Entity
@Table(name = "resources", uniqueConstraints = @UniqueConstraint(columnNames = {"name", "category"}))
// @Inheritance(strategy = InheritanceType.JOINED)
@Getter
@NoArgsConstructor //(access = AccessLevel.PROTECTED)
public class Resource {

    @Id
    private UUID id;

    @Column(name = "name", nullable = false, length = 512)
    private String name;

    @Column(name = "category", nullable = false, length = 512)
    private String category;

    @Column(name = "county", nullable = false, length = 512)
    private String county;

    @Column(name = "address", nullable = true, length = 512)
    private String address;

    @Column(name = "phoneNumber", nullable = true, length = 11)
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