package org.FamilyLifeNetwork.MotherCare.parent;

import org.FamilyLifeNetwork.MotherCare.user.User;

import jakarta.persistence.*;
import lombok.Getter;


@Entity
@Table(name = "parents", uniqueConstraints = @UniqueConstraint(columnNames = {"name", "category"}))
// @Inheritance(strategy = InheritanceType.JOINED)
@Getter
public class Parent extends User{
    //Parent now has UUID, oidcIssuer, and oidcSubject from User class

    @Column(name = "name", nullable = false, length = 512)
    private String name;

    @Column(name = "phoneNumber", nullable = false, length = 512)
    private String phoneNumber;

    @Column(name = "household_size", nullable = false)
    private int householdSize;

    @Column(name = "email", nullable = true, length = 512)
    private String email;

    @Column(name = "address", nullable = true, length = 512)
    private String address;
    
    @Column(name = "needs", nullable = true, length = 512)
    private String needs;

    @Column(name = "parent_role", nullable = true)
    private String parentRole;




}
