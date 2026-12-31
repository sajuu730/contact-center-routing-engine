package io.routing;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.springframework.validation.annotation.Validated;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class ApiValidationTest {
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();
    private final Api api = new Api(mock(RoutingService.class));

    @Test
    void controllerIsMethodValidated() {
        assertTrue(Api.class.isAnnotationPresent(Validated.class));
    }

    @Test
    void rejectsBlankIdempotencyKeyAndInvalidNestedTask() throws Exception {
        var method = Api.class.getMethod("create", String.class, Api.Task.class);
        var violations = validator.forExecutables().validateParameters(api, method,
                new Object[]{" ", new Api.Task("SMS", "", 101, 0)});
        assertEquals(5, violations.size());
    }

    @Test
    void rejectsNonPositiveAttemptAndAcceptsPositiveAttempt() throws Exception {
        var method = Api.class.getMethod("complete", UUID.class, int.class);
        assertEquals(1, validator.forExecutables().validateParameters(api, method,
                new Object[]{UUID.randomUUID(), 0}).size());
        assertTrue(validator.forExecutables().validateParameters(api, method,
                new Object[]{UUID.randomUUID(), 1}).isEmpty());
    }

    @Test
    void acceptsValidCreationBoundaries() throws Exception {
        var method = Api.class.getMethod("create", String.class, Api.Task.class);
        assertTrue(validator.forExecutables().validateParameters(api, method,
                new Object[]{"key", new Api.Task("CALL", "support", 100, 1)}).isEmpty());
    }
}
