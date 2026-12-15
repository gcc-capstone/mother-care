package org.FamilyLifeNetwork.MotherCare.resource;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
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
}
