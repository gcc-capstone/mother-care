package org.FamilyLifeNetwork.MotherCare.forms;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.json.JsonMapper;

@Service
public class FormService {
    // 4 question types (short, long, yes/no, multiple choice) that the frontend knows how to render
    private static final Set<String> QUESTION_TYPES = Set.of("shortText", "longText", "yesNo", "multipleChoice");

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

    // Make a new form
    @Transactional
    public FormTemplateResponse createForm(FormRequest request) {
        validate(request);
        Form form = new Form();
        applyFields(form, request);
        return toResponse(formRepository.save(form));
    }

    // Change an existing form
    @Transactional
    public FormTemplateResponse updateForm(Long id, FormRequest request) {
        validate(request);
        Form form = findForm(id);
        applyFields(form, request);
        return toResponse(formRepository.save(form));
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
        // Copy what the admin app sent onto the database row
    private void applyFields(Form form, FormRequest request) {
        form.setName(request.title().trim());
        form.setDescription(request.description() == null ? "" : request.description().trim());
        form.setFormContent(jsonMapper.writeValueAsString(new FormContent(request.questions())));
    }

    // Check the form is complete, or answer "400 Bad Request"
    private static void validate(FormRequest request) {
        if (request == null || request.title() == null || request.title().isBlank()) {
            throw badRequest("title is required");
        }
        if (request.title().length() > 512 || (request.description() != null && request.description().length() > 512)) {
            throw badRequest("title and description must be at most 512 characters");
        }
        if (request.questions() == null || request.questions().isEmpty()) {
            throw badRequest("at least one question is required");
        }
        for (FormQuestion question : request.questions()) {
            if (question == null || question.id() == null || question.id().isBlank()) {
                throw badRequest("every question needs an id");
            }
            if (question.label() == null || question.label().isBlank()) {
                throw badRequest("every question needs a label");
            }
            if (!QUESTION_TYPES.contains(question.type())) {
                throw badRequest("question type must be shortText, longText, yesNo, or multipleChoice");
            }
            if (question.type().equals("multipleChoice")
                    && (question.options() == null || question.options().size() < 2)) {
                throw badRequest("multiple choice questions need at least two options");
            }
        }
    }

    // A short way to make a "400 Bad Request" error with a message
    private static ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}