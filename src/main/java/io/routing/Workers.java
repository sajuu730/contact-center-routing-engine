package io.routing;
import java.util.*;
import java.util.concurrent.TimeUnit;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import java.time.Duration;
import io.micrometer.core.instrument.MeterRegistry;
@Component
public class Workers {
 private final RoutingService service;private final JdbcTemplate db;private final KafkaTemplate<String,String> kafka;private final StringRedisTemplate redis;
 public Workers(RoutingService service,JdbcTemplate db,KafkaTemplate<String,String> kafka,StringRedisTemplate redis,MeterRegistry metrics){
  this.service=service;this.db=db;this.kafka=kafka;this.redis=redis;
  metrics.gauge("routing.sla.breaches",db,d->d.queryForObject("SELECT count(*) FROM tasks WHERE breached",Long.class));
  metrics.gauge("routing.tasks.waiting",db,d->d.queryForObject("SELECT count(*) FROM tasks WHERE state='WAITING'",Long.class));
  metrics.gauge("routing.tasks.assigned",db,d->d.queryForObject("SELECT count(*) FROM tasks WHERE state='ASSIGNED'",Long.class));
  metrics.gauge("routing.outbox.pending",db,d->d.queryForObject("SELECT count(*) FROM outbox WHERE NOT published",Long.class));
  metrics.gauge("routing.queue.oldest_waiting_seconds",db,d->d.queryForObject("SELECT COALESCE(EXTRACT(EPOCH FROM (now()-MIN(created))),0)::double precision FROM tasks WHERE state='WAITING'",Double.class));
 }
 @Scheduled(fixedDelay=200) public void route(){
  String token=UUID.randomUUID().toString();if(!Boolean.TRUE.equals(redis.opsForValue().setIfAbsent("routing:lock",token,Duration.ofSeconds(5))))return;
  try{
   for(int i=0;i<100;i++){
    if(!service.route())break;
    // Renew only while this worker still owns the lease. If ownership was lost,
    // stop draining; PostgreSQL row locks remain the final assignment guard.
    Long renewed=redis.execute(new DefaultRedisScript<Long>(
      "if redis.call('get',KEYS[1]) == ARGV[1] then return redis.call('pexpire',KEYS[1],ARGV[2]) else return 0 end",Long.class),
      List.of("routing:lock"),token,"5000");
    if(!Long.valueOf(1).equals(renewed))break;
   }
  }finally{redis.execute(new DefaultRedisScript<Long>("if redis.call('get',KEYS[1]) == ARGV[1] then return redis.call('del',KEYS[1]) else return 0 end",Long.class),List.of("routing:lock"),token);}
 }
 @Scheduled(fixedDelay=1000) public void monitor(){service.expire();for(var t:db.queryForList("SELECT id,attempts FROM tasks WHERE state='ASSIGNED' AND assigned_at<now()-interval '30 seconds'"))service.finish((UUID)t.get("id"),((Number)t.get("attempts")).intValue(),false);}
 // One publisher transaction at a time across replicas. A crash after broker acknowledgement
 // can still duplicate an event; consumers must deduplicate by the outbox id.
 @Scheduled(fixedDelay=1000) @Transactional public void publish() {
  if(!Boolean.TRUE.equals(db.queryForObject("SELECT pg_try_advisory_xact_lock(74201931)",Boolean.class)))return;
  for(var e:db.queryForList("SELECT * FROM outbox WHERE NOT published AND next_attempt_at<=now() ORDER BY id LIMIT 100")){
   String type=e.get("event_type").toString();
   try{
    kafka.send(type.equals("DEAD_LETTER")?"routing.dead-letter":"routing.events",e.get("task_id").toString(),e.get("id")+":"+type).get(5,TimeUnit.SECONDS);
    db.update("UPDATE outbox SET published=true,last_error=NULL WHERE id=?",e.get("id"));
   }catch(InterruptedException interrupted){Thread.currentThread().interrupt();break;}
   catch(java.util.concurrent.ExecutionException | java.util.concurrent.TimeoutException | org.springframework.kafka.KafkaException failure){
    // Persist only the underlying exception type, never a broker message or credentials.
    // Exponential retry delay is capped at 60 seconds to avoid hot-looping a failed broker.
    String diagnostic=rootCauseType(failure);
    db.update("UPDATE outbox SET attempts=attempts+1,last_error=?,next_attempt_at=now()+LEAST(60,POWER(2,LEAST(attempts+1,6)))*interval '1 second' WHERE id=?",diagnostic,e.get("id"));
    break;
   }
  }
 }
 static String rootCauseType(Throwable failure){
  Throwable cause=failure;
  Set<Throwable> seen=Collections.newSetFromMap(new IdentityHashMap<>());
  seen.add(cause);
  while(cause.getCause()!=null && seen.add(cause.getCause())) cause=cause.getCause();
  return cause.getClass().getSimpleName();
 }
}
