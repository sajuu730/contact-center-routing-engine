package io.routing;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@Service
public class RoutingService {
 private final JdbcTemplate db;
 public RoutingService(JdbcTemplate db){this.db=db;}
 @Transactional public Map<String,Object> create(String key,String channel,String skill,int priority,int sla){
 UUID id=UUID.randomUUID();
 db.update("INSERT INTO tasks(id,idem,channel,skill,priority,deadline) VALUES (?,?,?,?,?,now()+?*interval '1 second') ON CONFLICT(idem) DO NOTHING",id,key,channel,skill,priority,sla);
 var task=db.queryForMap("SELECT *, extract(epoch from deadline-created)::int AS original_sla FROM tasks WHERE idem=?",key);
 if(!channel.equals(task.get("channel"))||!skill.equals(task.get("skill"))||priority!=((Number)task.get("priority")).intValue()||sla!=((Number)task.get("original_sla")).intValue())throw new ResponseStatusException(HttpStatus.CONFLICT,"Idempotency key reused with different payload");
 task.remove("original_sla");
 return task;
 }
 @Transactional public void agent(UUID id,String skill,String status){
 if(status.equals("BUSY")) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"BUSY is managed by routing");
 int n=db.update("INSERT INTO agents(id,skill,status) VALUES (?,?,?) ON CONFLICT(id) DO UPDATE SET skill=excluded.skill,status=excluded.status,idle_since=now() WHERE agents.status <> 'BUSY'",id,skill,status);
 if(n==0)throw new ResponseStatusException(HttpStatus.CONFLICT,"Agent has an active assignment");
 db.update("DELETE FROM agent_skills WHERE agent_id=?",id);
 for(String item:skill.split(",")){String clean=item.trim();if(!clean.isEmpty())db.update("INSERT INTO agent_skills VALUES (?,?) ON CONFLICT DO NOTHING",id,clean);}

 }
 @Transactional public boolean route(){
 var rows=db.queryForList("SELECT t.id,t.skill FROM tasks t WHERE state='WAITING' AND ready_at<=now() AND EXISTS(SELECT 1 FROM agents a WHERE a.status='AVAILABLE' AND EXISTS(SELECT 1 FROM agent_skills sk WHERE sk.agent_id=a.id AND sk.skill=t.skill)) ORDER BY priority DESC,created,id LIMIT 1 FOR UPDATE OF t SKIP LOCKED");
 if(rows.isEmpty())return false;
 var task=rows.getFirst();
 var agents=db.queryForList("SELECT id FROM agents WHERE status='AVAILABLE' AND EXISTS(SELECT 1 FROM agent_skills sk WHERE sk.agent_id=agents.id AND sk.skill=?) ORDER BY idle_since,id LIMIT 1 FOR UPDATE SKIP LOCKED",task.get("skill"));
 if(agents.isEmpty())return false;
 Object agent=agents.getFirst().get("id"),id=task.get("id");
 db.update("UPDATE agents SET status='BUSY' WHERE id=?",agent);
 db.update("UPDATE tasks SET state='ASSIGNED',agent_id=?,assigned_at=now(),breached=breached OR deadline<clock_timestamp(),attempts=attempts+1 WHERE id=?",agent,id);
 event(id,"ASSIGNED");return true;
 }
 @Transactional public void finish(UUID id,int attempt,boolean answered){
 var rows=db.queryForList("SELECT * FROM tasks WHERE id=? AND state='ASSIGNED' AND attempts=? AND (? OR assigned_at<now()-interval '30 seconds') FOR UPDATE",id,attempt,answered);
 if(rows.isEmpty())return;
 var t=rows.getFirst(); boolean dead=!answered&&((Number)t.get("attempts")).intValue()>=3;
 String state=answered?"COMPLETED":dead?"DEAD_LETTER":"WAITING";
 db.update("UPDATE tasks SET state=?,agent_id=NULL,breached=breached OR deadline<clock_timestamp(),ready_at=now()+interval '5 seconds' WHERE id=?",state,id);
 db.update("UPDATE agents SET status='AVAILABLE',idle_since=now() WHERE id=?",t.get("agent_id"));
 event(id,state);
 }
 @Transactional public void expire(){
 db.update("UPDATE tasks SET breached=true WHERE state IN ('WAITING','ASSIGNED') AND deadline<clock_timestamp() AND NOT breached");
 }
 public List<UUID> timedOut(){return db.query("SELECT id FROM tasks WHERE state='ASSIGNED' AND assigned_at<now()-interval '30 seconds'",(r,n)->r.getObject(1,UUID.class));}
 public Map<String,Object> task(UUID id){var r=db.queryForList("SELECT * FROM tasks WHERE id=?",id);if(r.isEmpty())throw new ResponseStatusException(HttpStatus.NOT_FOUND);return r.getFirst();}
 private void event(Object id,String type){db.update("INSERT INTO outbox(task_id,event_type) VALUES (?,?)",id,type);}
}