package org.FamilyLifeNetwork.MotherCare.resource;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class ResourceServiceTests {
    private final ResourceRepository repository = mock(ResourceRepository.class);
    private final ResourceService service = new ResourceService(repository);

    @Test
    void returnsAvailableResources() {
        Resource resource = new Resource();
        resource.setName("Synthetic resource");
        when(repository.findAll()).thenReturn(List.of(resource));

        assertEquals(List.of(resource), service.getResources());
    }

    @Test
    void returnsEmptyListWhenNoResourcesExist() {
        when(repository.findAll()).thenReturn(List.of());

        assertEquals(List.of(), service.getResources());
    }

    @Test
    void returnsRequestedResource() {
        Resource resource = new Resource();
        when(repository.findById(42L)).thenReturn(Optional.of(resource));

        assertSame(resource, service.getResourceById(42L));
    }

    @Test
    void missingResourceReturnsNotFound() {
        when(repository.findById(42L)).thenReturn(Optional.empty());

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.getResourceById(42L));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
    }

    @Test
    void createsResourceWithBackendFieldsAndDatabaseGeneratedId() {
        ResourceRequest request = new ResourceRequest("Synthetic resource",
                List.of(category.CLOTHING), List.of(counties.WESTMORELAND), "123 Example Street",
                "2025550101", "https://example.invalid", "Call first", List.of("Monday: 9-5"), "Demo");
        when(repository.save(any(Resource.class))).thenAnswer(invocation -> {
            Resource resource = invocation.getArgument(0);
            assertNull(resource.getId());
            resource.setId(42L);
            return resource;
        });

        Resource result = service.createResource(request);

        assertEquals(42L, result.getId());
        assertEquals(request.name(), result.getName());
        assertEquals(request.category(), result.getCategory());
        assertEquals(request.countiesServed(), result.getCountiesServed());
        assertEquals(request.address(), result.getAddress());
        assertEquals(request.phoneNumber(), result.getPhoneNumber());
        assertEquals(request.website(), result.getWebsite());
        assertEquals(request.prerequisites(), result.getPrerequisites());
        assertEquals(request.hours(), result.getHours());
        assertEquals(request.notes(), result.getNotes());
    }

    @Test
    void rejectsInvalidInputBeforeSaving() {
        List<ResourceRequest> invalidRequests = List.of(
                new ResourceRequest(" ", List.of(category.CLOTHING), List.of(counties.BEAVER),
                        null, null, null, null, null, null),
                new ResourceRequest("Demo", List.of(), List.of(counties.BEAVER),
                        null, null, null, null, null, null),
                new ResourceRequest("Demo", List.of(category.CLOTHING), null,
                        null, null, null, null, null, null),
                new ResourceRequest("Demo", List.of(category.CLOTHING), List.of(counties.BEAVER),
                        null, "1".repeat(13), null, null, null, null),
                new ResourceRequest("D".repeat(513), List.of(category.CLOTHING), List.of(counties.BEAVER),
                        null, null, null, null, null, null));

        for (ResourceRequest request : invalidRequests) {
            ResponseStatusException error = assertThrows(ResponseStatusException.class,
                    () -> service.createResource(request));
            assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        }
        verifyNoInteractions(repository);
    }

    @Test
    void updatesAllFieldsWhilePreservingExistingId() {
        Resource existing = new Resource();
        existing.setId(42L);
        existing.setName("Original synthetic resource");
        ResourceRequest request = new ResourceRequest("Updated synthetic resource",
                List.of(category.FOOD), List.of(counties.BEAVER), "456 Example Street",
                "2025550102", "https://updated.example.invalid", "Appointment required",
                List.of("Tuesday: 10-4"), "Updated demo notes");
        when(repository.findById(42L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Resource result = service.updateResource(42L, request);

        assertSame(existing, result);
        assertEquals(42L, result.getId());
        assertEquals(request.name(), result.getName());
        assertEquals(request.category(), result.getCategory());
        assertEquals(request.countiesServed(), result.getCountiesServed());
        assertEquals(request.address(), result.getAddress());
        assertEquals(request.phoneNumber(), result.getPhoneNumber());
        assertEquals(request.website(), result.getWebsite());
        assertEquals(request.prerequisites(), result.getPrerequisites());
        assertEquals(request.hours(), result.getHours());
        assertEquals(request.notes(), result.getNotes());
        verify(repository).save(existing);
    }

    @Test
    void fullUpdateClearsOmittedOptionalFields() {
        Resource existing = new Resource();
        existing.setId(42L);
        existing.setAddress("Old address");
        existing.setPhoneNumber("2025550101");
        existing.setWebsite("https://example.invalid");
        existing.setPrerequisites("Old prerequisites");
        existing.setHours(List.of("Monday: 9-5"));
        existing.setNotes("Old notes");
        when(repository.findById(42L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        Resource result = service.updateResource(42L, new ResourceRequest("Demo",
                List.of(category.FOOD), List.of(counties.BEAVER), null, null, null, null, null, null));

        assertNull(result.getAddress());
        assertNull(result.getPhoneNumber());
        assertNull(result.getWebsite());
        assertNull(result.getPrerequisites());
        assertNull(result.getHours());
        assertNull(result.getNotes());
        assertEquals(42L, result.getId());
    }

    @Test
    void updatingMissingResourceReturnsNotFoundWithoutCreatingOne() {
        when(repository.findById(42L)).thenReturn(Optional.empty());
        ResourceRequest request = new ResourceRequest("Demo", List.of(category.FOOD),
                List.of(counties.BEAVER), null, null, null, null, null, null);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.updateResource(42L, request));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
        verify(repository, never()).save(any(Resource.class));
    }

    @Test
    void invalidUpdateDoesNotLoadOrChangeExistingResource() {
        ResourceRequest request = new ResourceRequest(" ", List.of(category.FOOD),
                List.of(counties.BEAVER), null, null, null, null, null, null);

        ResponseStatusException error = assertThrows(ResponseStatusException.class,
                () -> service.updateResource(42L, request));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verifyNoInteractions(repository);
    }
}
