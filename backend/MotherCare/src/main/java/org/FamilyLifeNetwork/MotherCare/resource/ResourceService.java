package org.FamilyLifeNetwork.MotherCare.resource;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ResourceService {
    private final ResourceRepository resourceRepository;

    public ResourceService(ResourceRepository resourceRepository) {
        this.resourceRepository = resourceRepository;
    }

    public List<Resource> getResources() {
        return resourceRepository.findAll();
    }

    public Resource getResourceById(Long id) {
        return resourceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Resource not found"));
    }

    @Transactional
    public Resource createResource(ResourceRequest request) {
        validateRequest(request);
        Resource resource = new Resource();
        applyFields(resource, request);
        return resourceRepository.save(resource);
    }

    @Transactional
    public Resource updateResource(Long id, ResourceRequest request) {
        validateRequest(request);
        Resource resource = getResourceById(id);
        applyFields(resource, request);
        return resourceRepository.save(resource);
    }

    private static void validateRequest(ResourceRequest request) {
        if (request == null || request.name() == null || request.name().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "name is required");
        }
        requireValues(request.category(), "category");
        requireValues(request.countiesServed(), "countiesServed");
        validateLength(request.name(), 512, "name");
        validateLength(request.address(), 512, "address");
        validateLength(request.phoneNumber(), 12, "phoneNumber");
        validateLength(request.website(), 512, "website");
        validateLength(request.prerequisites(), 512, "prerequisites");
        validateLength(request.notes(), 512, "notes");
        if (request.hours() != null) {
            for (String hours : request.hours()) {
                if (hours == null) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "hours cannot contain null");
                }
                validateLength(hours, 512, "hours entry");
            }
        }
    }

    private static void applyFields(Resource resource, ResourceRequest request) {
        resource.setName(request.name());
        resource.setCategory(request.category());
        resource.setCountiesServed(request.countiesServed());
        resource.setAddress(request.address());
        resource.setPhoneNumber(request.phoneNumber());
        resource.setWebsite(request.website());
        resource.setPrerequisites(request.prerequisites());
        resource.setHours(request.hours());
        resource.setNotes(request.notes());
    }

    private static void requireValues(List<?> values, String field) {
        if (values == null || values.isEmpty() || values.stream().anyMatch(value -> value == null)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    field + " must contain at least one value and cannot contain null");
        }
    }

    private static void validateLength(String value, int maximum, String field) {
        if (value != null && value.length() > maximum) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    field + " must be at most " + maximum + " characters");
        }
    }
}
