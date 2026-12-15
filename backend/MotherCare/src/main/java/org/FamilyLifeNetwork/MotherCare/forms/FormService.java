package org.FamilyLifeNetwork.MotherCare.forms;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import tools.jackson.databind.json.JsonMapper;

@Service
public class FormService {
    // What gets stored in the form_content JSON column: { "questions": [...] }
    record FormContent(List<FormQuestion> questions) {}

    private final FormRepository formRepository;
    private final JsonMapper jsonMapper;

    public FormService(FormRepository formRepository, JsonMapper jsonMapper) {
        this.formRepository = formRepository;
        this.jsonMapper = jsonMapper;
    }

    // Get every form
    public List<FormTemplateResponse> getForms() {
        return formRepository.findAll().stream().map(this::toResponse).toList();
    }

    // Get one form by its id
    public FormTemplateResponse getForm(Long id) {
        return toResponse(findForm(id));
    }

    // Find a form in the database, or answer "404 Not Found" if there isn't one
    private Form findForm(Long id) {
        return formRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Form not found"));
    }

    // Turn a database row into what the frontend expects
    private FormTemplateResponse toResponse(Form form) {
        FormContent content = jsonMapper.readValue(form.getFormContent(), FormContent.class);
        List<FormQuestion> questions = content.questions() == null ? List.of() : content.questions();
        return new FormTemplateResponse(form.getId().toString(), form.getName(), form.getDescription(), questions);
    }
}