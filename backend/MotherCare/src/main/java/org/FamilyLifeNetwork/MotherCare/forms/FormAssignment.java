package org.FamilyLifeNetwork.MotherCare.forms;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import org.FamilyLifeNetwork.MotherCare.parent.Parent;
import org.FamilyLifeNetwork.MotherCare.user.User;

import java.time.Instant;
import java.time.LocalDate;

// One form assigned to one mother, with a due date (the form_assignments table)
@Entity
@Table(name = "form_assignments")
@Getter
public class FormAssignment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // which form
    @ManyToOne(optional = false)
    @JoinColumn(name = "form_id", nullable = false)
    private Form form;

    // which mother
    @ManyToOne(optional = false)
    @JoinColumn(name = "parent_id", nullable = false)
    private Parent parent;

    // which staff member assigned it
    @ManyToOne(optional = false)
    @JoinColumn(name = "assigned_by_user_id", nullable = false)
    private User assignedBy;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    // "Assigned" until the mother submits, then "Completed"
    @Column(name = "status", nullable = false, length = 31)
    private String status;

    @Column(name = "assigned_at", nullable = false)
    private Instant assignedAt;

    // Hibernate needs an empty constructor to load rows from the database
    protected FormAssignment() {
    }

    public FormAssignment(Form form, Parent parent, User assignedBy, LocalDate dueDate, Instant assignedAt) {
        this.form = form;
        this.parent = parent;
        this.assignedBy = assignedBy;
        this.dueDate = dueDate;
        this.status = "Assigned";
        this.assignedAt = assignedAt;
    }

    // Called when the mother submits her answers
    void markCompleted() {
        this.status = "Completed";
    }
}