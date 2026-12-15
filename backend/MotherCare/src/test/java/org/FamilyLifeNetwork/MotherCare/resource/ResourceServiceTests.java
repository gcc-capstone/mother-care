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
        CreateResourceRequest request = new CreateResourceRequest("Synthetic resource",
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
        List<CreateResourceRequest> invalidRequests = List.of(
                new CreateResourceRequest(" ", List.of(category.CLOTHING), List.of(counties.BEAVER),
                        null, null, null, null, null, null),
                new CreateResourceRequest("Demo", List.of(), List.of(counties.BEAVER),
                        null, null, null, null, null, null),
                new CreateResourceRequest("Demo", List.of(category.CLOTHING), null,
                        null, null, null, null, null, null),
                new CreateResourceRequest("Demo", List.of(category.CLOTHING), List.of(counties.BEAVER),
                        null, "1".repeat(13), null, null, null, null),
                new CreateResourceRequest("D".repeat(513), List.of(category.CLOTHING), List.of(counties.BEAVER),
                        null, null, null, null, null, null));

        for (CreateResourceRequest request : invalidRequests) {
            ResponseStatusException error = assertThrows(ResponseStatusException.class,
                    () -> service.createResource(request));
            assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        }
        verifyNoInteractions(repository);
    }
}
