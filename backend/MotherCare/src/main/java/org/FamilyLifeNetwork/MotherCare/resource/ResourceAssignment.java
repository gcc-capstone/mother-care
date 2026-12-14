package org.FamilyLifeNetwork.MotherCare.resource;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Getter;
import org.FamilyLifeNetwork.MotherCare.parent.Parent;
import org.FamilyLifeNetwork.MotherCare.user.User;

import java.time.Instant;

@Entity
@Table(name = "resource_assignments", uniqueConstraints = @UniqueConstraint(columnNames = {"parent_id", "resource_id"}))
public class ResourceAssignment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter(AccessLevel.PACKAGE)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "parent_id", nullable = false)
    private Parent parent;

    @ManyToOne(optional = false)
    @JoinColumn(name = "resource_id", nullable = false)
    @Getter(AccessLevel.PACKAGE)
    private Resource resource;

    // made explicit table rather than letting @ManyToMany handle all because of the following link data we want to store
    @ManyToOne(optional = false)
    @JoinColumn(name = "assigned_by_user_id", nullable = false)
    private User assignedBy;

    @Column(name = "assigned_at", nullable = false)
    @Getter(AccessLevel.PACKAGE)
    private Instant assignedAt;


    protected ResourceAssignment() {
    }

    ResourceAssignment(Parent parent, Resource resource, User assignedBy, Instant assignedAt) {
        this.parent = parent;
        this.resource = resource;
        this.assignedBy = assignedBy;
        this.assignedAt = assignedAt;
    }
}
