package org.FamilyLifeNetwork.MotherCare.forms;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/mother-care/api/v1/forms")
public class FormController {
    private final FormService formService;

    public FormController(FormService formService) {
        this.formService = formService;
    }

    // GET /forms: list every form
    @GetMapping
    public List<FormTemplateResponse> getForms() {
        return formService.getForms();
    }

    // GET /forms/12: get one form
    @GetMapping("/{id}")
    public FormTemplateResponse getForm(@PathVariable("id") Long id) {
        return formService.getForm(id);
    }

    // POST /forms: make a new form
    @PostMapping
    public ResponseEntity<FormTemplateResponse> createForm(@RequestBody FormRequest request) {
        FormTemplateResponse saved = formService.createForm(request);
        var location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(saved.id())
                .toUri();
        return ResponseEntity.created(location).body(saved);
    }

    // PUT /forms/12: change an existing form
    @PutMapping("/{id}")
    public FormTemplateResponse updateForm(@PathVariable("id") Long id, @RequestBody FormRequest request) {
        return formService.updateForm(id, request);
    }
}