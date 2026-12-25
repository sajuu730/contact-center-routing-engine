package io.routing;
import java.util.*;
import java.util.concurrent.TimeUnit;
import org.springframework.stereotype.Component;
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
 public Workers(RoutingService service,JdbcTemplate db,KafkaTemplate<String,String> kafka,StringRedisTemplate redis,MeterRegistry metrics){this.service=service;this.db=db;this.kafka=kafka;this.redis=redis;metrics.gauge("routing.sla.breaches",db,d->d.queryForObject("SELECT count(*) FROM tasks WHERE breached",Long.class));}
 @Scheduled(fixedDelay=200) public void route(){
 String token=UUID.randomUUID().toString();if(!Boolean.TRUE.equals(redis.opsForValue().setIfAbsent("routing:lock",token,Duration.ofSeconds(5))))return;
 try{for(int i=0;i<100&&service.route();i++){}}
 finally{redis.execute(new DefaultRedisScript<Long>("if redis.call('get',KEYS[1]) == ARGV[1] then return redis.call('del',KEYS[1]) else return 0 end",Long.class),List.of("routing:lock"),token);}
 }
 @Scheduled(fixedDelay=1000) public void monitor(){service.expire();for(var t:db.queryForList("SELECT id,attempts FROM tasks WHERE state='ASSIGNED' AND assigned_at<now()-interval '30 seconds'"))service.finish((UUID)t.get("id"),((Number)t.get("attempts")).intValue(),false);}
 @Scheduled(fixedDelay=1000) public void publish() throws Exception {
 for(var e:db.queryForList("SELECT * FROM outbox WHERE NOT published ORDER BY id LIMIT 100")){
 String type=e.get("event_type").toString();
 kafka.send(type.equals("DEAD_LETTER")?"routing.dead-letter":"routing.events",e.get("task_id").toString(),e.get("id")+":"+type).get(5,TimeUnit.SECONDS);
 db.update("UPDATE outbox SET published=true WHERE id=?",e.get("id"));
 }
 }
}