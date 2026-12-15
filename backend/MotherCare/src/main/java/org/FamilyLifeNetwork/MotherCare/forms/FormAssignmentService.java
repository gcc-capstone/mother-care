package org.FamilyLifeNetwork.MotherCare.forms;

import java.time.Instant;
import java.util.List;

import org.FamilyLifeNetwork.MotherCare.parent.Parent;
import org.FamilyLifeNetwork.MotherCare.parent.ParentRepository;
import org.FamilyLifeNetwork.MotherCare.user.User;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class FormAssignmentService {
    private final FormAssignmentRepository assignments;
    private final FormRepository forms;
    private final ParentRepository parents;

    public FormAssignmentService(FormAssignmentRepository assignments, FormRepository forms, ParentRepository parents) {
        this.assignments = assignments;
        this.forms = forms;
        this.parents = parents;
    }

    // Every mother, sorted by name, for the admin's dropdown
    public List<MotherOption> motherOptions() {
        return parents.findAll(Sort.by("name", "id")).stream()
                .map(mother -> new MotherOption(mother.getId().toString(), mother.getName()))
                .toList();
    }

    // Assign one form to one mother with a due date
    @Transactional
    public FormAssignmentResponse assign(Long formId, AssignFormRequest request, User staff) {
        if (request.motherId() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a mother.");
        }
        if (request.dueDate() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a due date.");
        }
        Form form = forms.findById(formId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Form not found"));
        Parent mother = parents.findById(request.motherId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Mother not found"));

        FormAssignment saved = assignments.save(
                new FormAssignment(form, mother, staff, request.dueDate(), Instant.now()));
        return toResponse(saved);
    }

    // Turn a database row into what the admin app expects
    private static FormAssignmentResponse toResponse(FormAssignment assignment) {
        return new FormAssignmentResponse(
                assignment.getId().toString(),
                assignment.getForm().getId().toString(),
                assignment.getParent().getId().toString(),
                assignment.getDueDate().toString(),
                assignment.getStatus()
        );
    }
}