package io.routing;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OutboxFailureDiagnosticsTest {

    @Test
    void reportsDeepestCauseType() {
        var root = new IllegalArgumentException("broker detail must not be persisted");
        var wrapper = new IllegalStateException("wrapper", root);

        assertEquals("IllegalArgumentException", Workers.rootCauseType(wrapper));
    }

    @Test
    void terminatesWhenCauseChainContainsCycle() {
        var wrapper = new IllegalStateException("wrapper");
        var root = new IllegalArgumentException("root");
        wrapper.initCause(root);
        root.initCause(wrapper);

        assertEquals("IllegalArgumentException", Workers.rootCauseType(wrapper));
    }
}
