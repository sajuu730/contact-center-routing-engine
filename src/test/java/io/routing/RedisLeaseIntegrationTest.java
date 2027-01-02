package io.routing;

import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.*;

@Testcontainers
class RedisLeaseIntegrationTest {
    @Container
    static final GenericContainer<?> REDIS = new GenericContainer<>("redis:7-alpine")
            .withExposedPorts(6379);

    private static LettuceConnectionFactory connectionFactory;
    private static StringRedisTemplate redis;

    @BeforeAll
    static void connectToRedis() {
        connectionFactory = new LettuceConnectionFactory(REDIS.getHost(), REDIS.getMappedPort(6379));
        connectionFactory.afterPropertiesSet();
        redis = new StringRedisTemplate(connectionFactory);
        redis.afterPropertiesSet();
    }

    @AfterAll
    static void closeRedisConnection() {
        if (connectionFactory != null) {
            connectionFactory.destroy();
        }
    }

    @BeforeEach
    void clearLease() {
        redis.delete("routing:lock");
    }

    @Test
    void expiredOwnerCannotDeleteLeaseAcquiredByAnotherWorker() {
        RoutingService service = mock(RoutingService.class);
        when(service.route()).thenAnswer(invocation -> {
            // Simulate lease expiry and takeover while the old worker is processing.
            redis.opsForValue().set("routing:lock", "replacement-owner", Duration.ofSeconds(30));
            return true;
        });

        Workers worker = new Workers(service, mock(JdbcTemplate.class),
                mock(KafkaTemplate.class), redis, new SimpleMeterRegistry());

        worker.route();

        // Renewal and finally-release both compare the original random token.
        assertEquals("replacement-owner", redis.opsForValue().get("routing:lock"));
        verify(service, times(1)).route();
    }

    @Test
    void normallyDrainedWorkerRenewsThenReleasesItsOwnLease() {
        RoutingService service = mock(RoutingService.class);
        when(service.route()).thenReturn(true, false);

        Workers worker = new Workers(service, mock(JdbcTemplate.class),
                mock(KafkaTemplate.class), redis, new SimpleMeterRegistry());

        worker.route();

        assertNull(redis.opsForValue().get("routing:lock"));
        verify(service, times(2)).route();
    }
    @Test
    void expiredLeaseCanBeTakenOverByIndependentRedisClientAfterWorkerCrash() throws InterruptedException {
        String originalOwner = "worker-process-that-crashed";
        assertEquals(true, redis.opsForValue().setIfAbsent(
                "routing:lock", originalOwner, Duration.ofMillis(250)));

        // A second connection factory models a different worker process, not a shared client.
        LettuceConnectionFactory secondFactory =
                new LettuceConnectionFactory(REDIS.getHost(), REDIS.getMappedPort(6379));
        secondFactory.afterPropertiesSet();
        try {
            StringRedisTemplate secondClient = new StringRedisTemplate(secondFactory);
            secondClient.afterPropertiesSet();

            Thread.sleep(400);
            assertEquals(true, secondClient.opsForValue().setIfAbsent(
                    "routing:lock", "replacement-worker", Duration.ofSeconds(5)));

            // A delayed cleanup from the expired owner must not remove the replacement lease.
            redis.execute(new org.springframework.data.redis.core.script.DefaultRedisScript<Long>(
                    "if redis.call('get',KEYS[1]) == ARGV[1] then return redis.call('del',KEYS[1]) else return 0 end",
                    Long.class), java.util.List.of("routing:lock"), originalOwner);
            assertEquals("replacement-worker", secondClient.opsForValue().get("routing:lock"));
        } finally {
            secondFactory.destroy();
        }
    }

}
