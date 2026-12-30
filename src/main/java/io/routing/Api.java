package io.routing;
import java.util.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;
@RestController
@Validated
public class Api {
 private final RoutingService service;
 public Api(RoutingService service){this.service=service;}
 public record Task(@Pattern(regexp="CALL|CHAT|EMAIL") @NotNull String channel,@NotBlank String skill,@Min(0) @Max(100) int priority,@Min(1) int slaSeconds){}
 public record Agent(@NotBlank String skill,@Pattern(regexp="AVAILABLE|OFFLINE") @NotNull String status){}
 @PostMapping("/tasks") public Map<String,Object> create(@RequestHeader("Idempotency-Key") @NotBlank String key,@Valid @RequestBody Task task){return service.create(key,task.channel(),task.skill(),task.priority(),task.slaSeconds());}
 @GetMapping("/tasks/{id}") public Map<String,Object> get(@PathVariable UUID id){return service.task(id);}
 @PutMapping("/agents/{id}") public void agent(@PathVariable UUID id,@Valid @RequestBody Agent agent){service.agent(id,agent.skill(),agent.status());}
 @PostMapping("/tasks/{id}/complete") public void complete(@PathVariable UUID id,@RequestHeader("Assignment-Attempt") @Min(1) int attempt){if(!service.finish(id,attempt,true))throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT,"Assignment attempt is stale or task is not assigned");}
}