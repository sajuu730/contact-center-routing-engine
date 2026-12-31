package io.routing;

import java.util.Locale;
import java.util.Objects;

/**
 * Offline boundary mapper for Twilio TaskRouter payloads.
 *
 * This class deliberately has no Twilio SDK, network client, account SID or auth token.
 * A webhook/controller must authenticate the provider request before invoking it.
 */
public final class TwilioTaskRouterAdapter {
    public record TaskPayload(String taskSid, String channel, String requiredSkill,
                              int priority, int slaSeconds) {}

    public record WorkerPayload(String workerSid, String skills, String activity) {}

    public record MappedTask(String idempotencyKey, Api.Task task) {}

    public record MappedAgent(String externalWorkerId, Api.Agent agent) {}

    public MappedTask mapTask(TaskPayload payload) {
        Objects.requireNonNull(payload, "payload");
        String sid = required(payload.taskSid(), "taskSid");
        String channel = required(payload.channel(), "channel").toUpperCase(Locale.ROOT);
        String skill = required(payload.requiredSkill(), "requiredSkill");
        if (!channel.equals("CALL") && !channel.equals("CHAT") && !channel.equals("EMAIL")) {
            throw new IllegalArgumentException("Unsupported channel: " + channel);
        }
        if (payload.priority() < 0 || payload.priority() > 100) {
            throw new IllegalArgumentException("priority must be between 0 and 100");
        }
        if (payload.slaSeconds() < 1) {
            throw new IllegalArgumentException("slaSeconds must be positive");
        }
        return new MappedTask(sid,
                new Api.Task(channel, skill, payload.priority(), payload.slaSeconds()));
    }

    public MappedAgent mapWorker(WorkerPayload payload) {
        Objects.requireNonNull(payload, "payload");
        String sid = required(payload.workerSid(), "workerSid");
        String skills = required(payload.skills(), "skills");
        String activity = required(payload.activity(), "activity");
        String status = switch (activity.toLowerCase(Locale.ROOT)) {
            case "available" -> "AVAILABLE";
            case "offline", "unavailable" -> "OFFLINE";
            default -> throw new IllegalArgumentException("Unsupported worker activity: " + activity);
        };
        return new MappedAgent(sid, new Api.Agent(skills, status));
    }

    private static String required(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
        return value.trim();
    }
}
