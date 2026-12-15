package org.FamilyLifeNetwork.MotherCare.forms;

import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import tools.jackson.databind.json.JsonMapper;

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
    private final FormResponseRepository responses;
    private final FormService formService;
    private final JsonMapper jsonMapper;

    // What gets saved in form_responses.form_content: the questions she saw, plus her answers
    record SubmittedContent(List<FormQuestion> questions, Map<String, String> answers) {}

    public FormAssignmentService(FormAssignmentRepository assignments, FormRepository forms, ParentRepository parents,
                                 FormResponseRepository responses, FormService formService, JsonMapper jsonMapper) {
        this.assignments = assignments;
        this.forms = forms;
        this.parents = parents;
        this.responses = responses;
        this.formService = formService;
        this.jsonMapper = jsonMapper;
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

        // Mother: all of her assigned forms, soonest due first
    public List<AssignedFormResponse> formsFor(UUID motherId) {
        return assignments.findAllByParent_IdOrderByDueDateAsc(motherId).stream()
                .map(this::toAssignedForm)
                .toList();
    }

    // Mother: one of her assigned forms
    public AssignedFormResponse formFor(Long assignmentId, UUID motherId) {
        return toAssignedForm(findMine(assignmentId, motherId));
    }

    // Mother: save her answers and mark the form as completed
    @Transactional
    public AssignedFormResponse submit(Long assignmentId, UUID motherId, SubmitFormRequest request) {
        FormAssignment assignment = findMine(assignmentId, motherId);
        if (assignment.getStatus().equals("Completed")) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This form was already submitted.");
        }

        FormTemplateResponse form = formService.toResponse(assignment.getForm());
        Map<String, String> answers = request.answers() == null ? Map.of() : request.answers();
        for (FormQuestion question : form.questions()) {
            String answer = answers.get(question.id());
            if (question.required() && (answer == null || answer.isBlank())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Please answer all required questions.");
            }
        }

        FormResponse response = new FormResponse();
        response.setName(form.title());
        response.setForm(assignment.getForm());
        response.setParent(assignment.getParent());
        response.setFormContent(jsonMapper.writeValueAsString(new SubmittedContent(form.questions(), answers)));
        response.setSubmittedDate(new Date());
        responses.save(response);

        assignment.markCompleted();
        return toAssignedForm(assignments.save(assignment));
    }

    // Only finds the assignment if it belongs to this mother; anyone else gets "not found"
    private FormAssignment findMine(Long assignmentId, UUID motherId) {
        return assignments.findByIdAndParent_Id(assignmentId, motherId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Form not found"));
    }

    // Turn a database row into what the mother app expects
    private AssignedFormResponse toAssignedForm(FormAssignment assignment) {
        return new AssignedFormResponse(
                assignment.getId().toString(),
                formService.toResponse(assignment.getForm()),
                assignment.getDueDate().toString(),
                assignment.getStatus()
        );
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