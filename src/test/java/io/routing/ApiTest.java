package io.routing;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ApiTest {
    private final RoutingService service = mock(RoutingService.class);
    private final Api api = new Api(service);

    @Test
    void createForwardsEveryRequestFieldAndReturnsPersistedTask() {
        var request = new Api.Task("CHAT", "billing", 80, 45);
        var response = Map.<String, Object>of("id", UUID.randomUUID(), "state", "WAITING");
        when(service.create("request-1", "CHAT", "billing", 80, 45)).thenReturn(response);

        assertSame(response, api.create("request-1", request));

        verify(service).create("request-1", "CHAT", "billing", 80, 45);
        verifyNoMoreInteractions(service);
    }

    @Test
    void getReturnsTaskFromService() {
        UUID id = UUID.randomUUID();
        var response = Map.<String, Object>of("id", id, "state", "ASSIGNED");
        when(service.task(id)).thenReturn(response);

        assertSame(response, api.get(id));

        verify(service).task(id);
    }

    @Test
    void agentUpdateForwardsSkillsAndAvailability() {
        UUID id = UUID.randomUUID();

        assertDoesNotThrow(() -> api.agent(id, new Api.Agent("billing,support", "AVAILABLE")));

        verify(service).agent(id, "billing,support", "AVAILABLE");
    }

    @Test
    void completionUsesTheSuppliedAssignmentAttempt() {
        UUID id = UUID.randomUUID();
        when(service.finish(id, 3, true)).thenReturn(true);

        assertDoesNotThrow(() -> api.complete(id, 3));

        verify(service).finish(id, 3, true);
    }

    @Test
    void staleCompletionIsReportedAsConflict() {
        UUID id = UUID.randomUUID();
        when(service.finish(id, 2, true)).thenReturn(false);

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class, () -> api.complete(id, 2));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        assertTrue(error.getReason().contains("stale"));
        verify(service).finish(id, 2, true);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 4, 99})
    void rejectedCompletionAttemptsNeverReportSuccess(int attempt) {
        UUID id = UUID.randomUUID();
        when(service.finish(id, attempt, true)).thenReturn(false);

        ResponseStatusException error = assertThrows(
                ResponseStatusException.class, () -> api.complete(id, attempt));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        verify(service).finish(id, attempt, true);
        verifyNoMoreInteractions(service);
    }

    @Test
    void creationPropagatesIdempotencyConflictWithoutRetrying() {
        var request = new Api.Task("CHAT", "billing", 80, 45);
        var conflict = new ResponseStatusException(HttpStatus.CONFLICT, "Idempotency mismatch");
        when(service.create("same-key", "CHAT", "billing", 80, 45)).thenThrow(conflict);

        assertSame(conflict, assertThrows(ResponseStatusException.class,
                () -> api.create("same-key", request)));
        verify(service).create("same-key", "CHAT", "billing", 80, 45);
        verifyNoMoreInteractions(service);
    }

    @Test
    void completionDoesNotHideServiceFailures() {
        UUID id = UUID.randomUUID();
        var failure = new IllegalStateException("database unavailable");
        when(service.finish(id, 1, true)).thenThrow(failure);

        assertSame(failure, assertThrows(IllegalStateException.class, () -> api.complete(id, 1)));
    }

    @Test
    void requestRecordsPreserveTheirValues() {
        var task = new Api.Task("EMAIL", "returns", 0, 1);
        var agent = new Api.Agent("returns,priority", "OFFLINE");

        assertAll(
                () -> assertEquals("EMAIL", task.channel()),
                () -> assertEquals("returns", task.skill()),
                () -> assertEquals(0, task.priority()),
                () -> assertEquals(1, task.slaSeconds()),
                () -> assertEquals("returns,priority", agent.skill()),
                () -> assertEquals("OFFLINE", agent.status())
        );
    }
}
