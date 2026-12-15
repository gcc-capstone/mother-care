package org.FamilyLifeNetwork.MotherCare.resource;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/mother-care/api/v1/resources")
public class ResourceController {
    private final ResourceService resourceService;

    public ResourceController(ResourceService resourceService) {
        this.resourceService = resourceService;
    }

    @GetMapping
    public List<Resource> getResources() {
        return resourceService.getResources();
    }

    @GetMapping("/{id}")
    public Resource getResourceById(@PathVariable("id") Long id) {
        return resourceService.getResourceById(id);
    }

    @PostMapping
    public ResponseEntity<Resource> createResource(@RequestBody ResourceRequest request) {
        Resource resource = resourceService.createResource(request);
        var location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(resource.getId())
                .toUri();
        return ResponseEntity.created(location).body(resource);
    }

    @PutMapping("/{id}")
    public Resource updateResource(@PathVariable("id") Long id, @RequestBody ResourceRequest request) {
        return resourceService.updateResource(id, request);
    }
}
