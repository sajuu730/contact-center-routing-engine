package io.routing;
import org.junit.jupiter.api.*;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.flywaydb.core.Flyway;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
@Testcontainers
class RoutingTest {
 @Container static PostgreSQLContainer<?> pg=new PostgreSQLContainer<>("postgres:16");
 JdbcTemplate db; RoutingService service; TransactionTemplate tx;
 @BeforeEach void setup(){var ds=new DriverManagerDataSource(pg.getJdbcUrl(),pg.getUsername(),pg.getPassword());Flyway.configure().dataSource(ds).load().migrate();db=new JdbcTemplate(ds);db.execute("TRUNCATE consumer_inbox,outbox,tasks,agent_skills,agents");service=new RoutingService(db);tx=new TransactionTemplate(new DataSourceTransactionManager(ds));}
 @Test void priorityAndSkillSelection() {
 UUID agent=UUID.randomUUID();service.agent(agent,"sales","AVAILABLE");
 service.create("wrong","CALL","other",100,60);
 service.create("low","CALL","sales",1,60);
 service.create("high","CHAT","sales",99,60);
 assertEquals(Boolean.TRUE,tx.execute(s->service.route()));
 assertEquals(1,db.queryForObject("SELECT count(*) FROM tasks WHERE state='ASSIGNED'",Integer.class));
 assertEquals("high",db.queryForObject("SELECT idem FROM tasks WHERE state='ASSIGNED'",String.class));
 }
 @Test void concurrentRoutingPreservesExclusiveAssignment() throws Exception {
 UUID agent=UUID.randomUUID();service.agent(agent,"sales","AVAILABLE");
 service.create("wrong","CALL","other",100,60);
 service.create("low","CALL","sales",1,60);
 service.create("high","CHAT","sales",99,60);
 // SKIP LOCKED makes priority best-effort across competing transactions.
 // Regardless of which eligible task wins, only one assignment may commit.
 int successes=0;
 try(var pool=Executors.newVirtualThreadPerTaskExecutor()){
 var jobs=new ArrayList<Future<Boolean>>();
 for(int i=0;i<20;i++)jobs.add(pool.submit(()->tx.execute(s->service.route())));
 for(var j:jobs)if(j.get())successes++;
 }
 assertEquals(1,successes);
 assertEquals(1,db.queryForObject("SELECT count(*) FROM tasks WHERE state='ASSIGNED'",Integer.class));
 assertEquals("sales",db.queryForObject("SELECT skill FROM tasks WHERE state='ASSIGNED'",String.class));
 assertEquals(agent,db.queryForObject("SELECT agent_id FROM tasks WHERE state='ASSIGNED'",UUID.class));
 assertEquals("BUSY",db.queryForObject("SELECT status FROM agents WHERE id=?",String.class,agent));
 assertEquals(1,db.queryForObject("SELECT count(*) FROM outbox WHERE event_type='ASSIGNED'",Integer.class));
 assertEquals(2,db.queryForObject("SELECT count(*) FROM tasks WHERE state='WAITING'",Integer.class));
 }
 @Test void retriesAndIdempotency(){UUID agent=UUID.randomUUID();service.agent(agent,"sales","AVAILABLE");var t=service.create("key","CALL","sales",1,60);assertEquals(t.get("id"),service.create("key","CALL","sales",1,60).get("id"));UUID id=(UUID)t.get("id");for(int i=0;i<3;i++){db.update("UPDATE tasks SET ready_at=now() WHERE id=?",id);assertEquals(Boolean.TRUE,tx.execute(s->service.route()));db.update("UPDATE tasks SET assigned_at=now()-interval '31 seconds' WHERE id=?",id);tx.executeWithoutResult(s->service.finish(id,((Number)service.task(id).get("attempts")).intValue(),false));}assertEquals("DEAD_LETTER",service.task(id).get("state"));}
 @Test void delayedTimeoutDoesNotReleaseFreshAssignment(){
 UUID agent=UUID.randomUUID();service.agent(agent,"sales","AVAILABLE");
 UUID id=(UUID)service.create("timeout","CALL","sales",1,60).get("id");
 assertEquals(Boolean.TRUE,tx.execute(s->service.route()));
 db.update("UPDATE tasks SET assigned_at=now()-interval '31 seconds' WHERE id=?",id);
 assertTrue(service.timedOut().contains(id));
 tx.executeWithoutResult(s->service.finish(id,1,false));
 db.update("UPDATE tasks SET ready_at=now() WHERE id=?",id);
 assertEquals(Boolean.TRUE,tx.execute(s->service.route()));
 tx.executeWithoutResult(s->service.finish(id,1,false));
 assertEquals("ASSIGNED",service.task(id).get("state"));
 assertEquals("BUSY",db.queryForObject("SELECT status FROM agents WHERE id=?",String.class,agent));
 assertEquals(2,((Number)service.task(id).get("attempts")).intValue());
 var conflict=assertThrows(org.springframework.web.server.ResponseStatusException.class,()->tx.executeWithoutResult(s->new Api(service).complete(id,1)));
 assertEquals(org.springframework.http.HttpStatus.CONFLICT,conflict.getStatusCode());
 assertEquals("ASSIGNED",service.task(id).get("state"));
 tx.executeWithoutResult(s->service.finish(id,2,true));
 assertEquals("COMPLETED",service.task(id).get("state"));
 }

 @Test void monitorUsesAttemptCapturedByTimeoutQuery(){
  var workerDb=org.mockito.Mockito.mock(JdbcTemplate.class);
  UUID id=UUID.randomUUID();
  org.mockito.Mockito.when(workerDb.queryForList(org.mockito.ArgumentMatchers.anyString())).thenReturn(List.of(Map.of("id",id,"attempts",1)));
  var mockService=org.mockito.Mockito.mock(RoutingService.class);
  var workers=new Workers(mockService,workerDb,null,null,new io.micrometer.core.instrument.simple.SimpleMeterRegistry());
  workers.monitor();
  org.mockito.Mockito.verify(mockService).finish(id,1,false);
  org.mockito.Mockito.verify(mockService,org.mockito.Mockito.never()).task(id);
 }
 @Test void timeoutPreservesSlaBreach(){
  for(boolean expired:new boolean[]{true,false}){
   UUID agent=UUID.randomUUID();service.agent(agent,"sla","AVAILABLE");
   UUID id=(UUID)service.create("sla-"+expired,"CHAT","sla",50,60).get("id");
   assertEquals(Boolean.TRUE,tx.execute(s->service.route()));
   db.update("UPDATE tasks SET assigned_at=now()-interval '31 seconds',deadline=now()+?*interval '1 second' WHERE id=?",expired?-1:60,id);
   tx.executeWithoutResult(s->service.finish(id,1,false));
   assertEquals("WAITING",service.task(id).get("state"));
   assertEquals(expired,service.task(id).get("breached"));
   assertEquals("AVAILABLE",db.queryForObject("SELECT status FROM agents WHERE id=?",String.class,agent));
   db.update("UPDATE tasks SET ready_at=now()+interval '1 hour' WHERE id=?",id);
  }
 }
 @Test void conflictingIdempotencyPayloadIsRejected(){
  UUID id=(UUID)service.create("conflict","CHAT","sales",50,60).get("id");
  db.update("UPDATE tasks SET deadline=deadline+interval '1 day' WHERE id=?",id);
  assertEquals(id,service.create("conflict","CHAT","sales",50,60).get("id"));
  assertThrows(org.springframework.web.server.ResponseStatusException.class,()->service.create("conflict","CHAT","sales",50,61));
  var error=assertThrows(org.springframework.web.server.ResponseStatusException.class,()->service.create("conflict","CHAT","sales",51,60));
  assertEquals(409,error.getStatusCode().value());
  assertEquals(1,db.queryForObject("SELECT count(*) FROM tasks WHERE idem='conflict'",Integer.class));
 }

 @Test void concurrentConflictingIdempotencyRequestsCommitOnlyOnePayload() throws Exception {
  try(var pool=Executors.newVirtualThreadPerTaskExecutor()){
   var gate=new CountDownLatch(1);
   var jobs=new ArrayList<Future<Integer>>();
   for(int priority:new int[]{10,20}){
    jobs.add(pool.submit(()->{gate.await();try{tx.executeWithoutResult(s->service.create("concurrent","CHAT","sales",priority,60));return 201;}catch(org.springframework.web.server.ResponseStatusException e){return e.getStatusCode().value();}}));
   }
   gate.countDown();
   var results=new ArrayList<Integer>();
   for(var job:jobs)results.add(job.get(20,TimeUnit.SECONDS));
   Collections.sort(results);
   assertEquals(List.of(201,409),results);
  }
  assertEquals(1,db.queryForObject("SELECT count(*) FROM tasks WHERE idem='concurrent'",Integer.class));
 }

 @Test void expireMarksOverdueAssignedAndWaitingButNotCompleted(){
 UUID agent=UUID.randomUUID();service.agent(agent,"sla","AVAILABLE");
 UUID assigned=(UUID)service.create("assigned-expired","CHAT","sla",10,60).get("id");
 assertEquals(Boolean.TRUE,tx.execute(s->service.route()));
 UUID waiting=(UUID)service.create("waiting-expired","CHAT","sla",9,60).get("id");
 UUID completed=(UUID)service.create("completed-expired","CHAT","sla",8,60).get("id");
 db.update("UPDATE tasks SET state='COMPLETED' WHERE id=?",completed);
 db.update("UPDATE tasks SET deadline=now()-interval '1 second' WHERE id IN (?,?,?)",assigned,waiting,completed);
 tx.executeWithoutResult(s->service.expire());
 assertEquals(true,service.task(assigned).get("breached"));
 assertEquals(true,service.task(waiting).get("breached"));
 assertEquals(false,service.task(completed).get("breached"));
 tx.executeWithoutResult(s->service.finish(assigned,1,true));
 assertEquals(true,service.task(assigned).get("breached"));
 tx.executeWithoutResult(s->service.expire());
 assertEquals(true,service.task(assigned).get("breached"));
 }
 @Test void slaExpiryWaitsForCompletionAndDoesNotMarkTerminalTask() throws Exception {
  UUID agent=UUID.randomUUID();service.agent(agent,"race","AVAILABLE");
  UUID id=(UUID)service.create("sla-race","CHAT","race",50,60).get("id");
  assertEquals(Boolean.TRUE, tx.execute(s->service.route()));
  db.update("UPDATE tasks SET deadline=clock_timestamp()-interval '1 second' WHERE id=?",id);
  var completed=new CountDownLatch(1);
  var release=new CountDownLatch(1);
  var expiryStarted=new CountDownLatch(1);
  try(var pool=Executors.newVirtualThreadPerTaskExecutor()){
   var completion=pool.submit(()->tx.executeWithoutResult(s->{
    assertTrue(service.finish(id,1,true));
    completed.countDown();
    try{if(!release.await(10,TimeUnit.SECONDS))throw new IllegalStateException("timeout");}
    catch(InterruptedException e){Thread.currentThread().interrupt();throw new RuntimeException(e);}
   }));
   assertTrue(completed.await(10,TimeUnit.SECONDS));
   var expiry=pool.submit(()->{expiryStarted.countDown();tx.executeWithoutResult(s->service.expire());});
   try{
    assertTrue(expiryStarted.await(10,TimeUnit.SECONDS));
    assertEquals("ASSIGNED",service.task(id).get("state"));
   } finally {release.countDown();}
   completion.get(10,TimeUnit.SECONDS);
   expiry.get(10,TimeUnit.SECONDS);
  }
  assertEquals("COMPLETED",service.task(id).get("state"));
  assertEquals(true,service.task(id).get("breached"));
  assertEquals(1,db.queryForObject("SELECT count(*) FROM outbox WHERE event_type='COMPLETED'",Integer.class));
  tx.executeWithoutResult(s->service.expire());
  assertEquals(1,db.queryForObject("SELECT count(*) FROM outbox WHERE event_type='COMPLETED'",Integer.class));
 }
 @Test void outboxPublisherSkipsWhenAnotherReplicaOwnsLock(){
 var workerDb=org.mockito.Mockito.mock(JdbcTemplate.class);
 org.mockito.Mockito.when(workerDb.queryForObject(org.mockito.ArgumentMatchers.anyString(),org.mockito.ArgumentMatchers.eq(Boolean.class))).thenReturn(false);
 var kafka=org.mockito.Mockito.mock(org.springframework.kafka.core.KafkaTemplate.class);
 var workers=new Workers(service,workerDb,kafka,null,new io.micrometer.core.instrument.simple.SimpleMeterRegistry());
 workers.publish();
 org.mockito.Mockito.verify(workerDb,org.mockito.Mockito.never()).queryForList(org.mockito.ArgumentMatchers.anyString());
 org.mockito.Mockito.verifyNoInteractions(kafka);
 }

 @Test void unexpiredTimeoutIsNoOpAndDoesNotEmitEvent(){
  UUID agent=UUID.randomUUID();service.agent(agent,"sales","AVAILABLE");
  UUID id=(UUID)service.create("fresh-timeout","CHAT","sales",10,60).get("id");
  assertTrue(Boolean.TRUE.equals(tx.execute(s->service.route())));
  assertFalse(Boolean.TRUE.equals(tx.execute(s->service.finish(id,1,false))));
  assertEquals("ASSIGNED",service.task(id).get("state"));
  assertEquals("BUSY",db.queryForObject("SELECT status FROM agents WHERE id=?",String.class,agent));
  assertEquals(1,db.queryForObject("SELECT count(*) FROM outbox WHERE task_id=?",Integer.class,id));
 }
 @Test void busyAgentCannotBeExternallyResetOrReskilled(){
  UUID agent=UUID.randomUUID();service.agent(agent,"sales","AVAILABLE");
  service.create("busy-agent","CHAT","sales",10,60);
  assertTrue(Boolean.TRUE.equals(tx.execute(s->service.route())));
  var e=assertThrows(org.springframework.web.server.ResponseStatusException.class,()->service.agent(agent,"support","AVAILABLE"));
  assertEquals(409,e.getStatusCode().value());
  assertEquals(1,db.queryForObject("SELECT count(*) FROM agent_skills WHERE agent_id=? AND skill='sales'",Integer.class,agent));
  assertThrows(org.springframework.web.server.ResponseStatusException.class,()->service.agent(agent,"sales","BUSY"));
 }


 @Test void noEligibleAgentLeavesTaskWaitingAndEmitsNothing(){
  UUID id=(UUID)service.create("no-agent","CHAT","support",10,60).get("id");
  service.agent(UUID.randomUUID(),"sales","AVAILABLE");
  assertFalse(Boolean.TRUE.equals(tx.execute(s->service.route())));
  assertEquals("WAITING",service.task(id).get("state"));
  assertEquals(0,db.queryForObject("SELECT count(*) FROM outbox WHERE task_id=?",Integer.class,id));
 }
 @Test void offlineAgentIsNotEligibleAndIdleLongestWins(){
  UUID old=UUID.randomUUID(), fresh=UUID.randomUUID(), offline=UUID.randomUUID();
  service.agent(old,"support","AVAILABLE");
  service.agent(fresh,"support","AVAILABLE");
  service.agent(offline,"support","OFFLINE");
  db.update("UPDATE agents SET idle_since=now()-interval '1 hour' WHERE id=?",old);
  UUID first=(UUID)service.create("idle-first","CHAT","support",10,60).get("id");
  UUID second=(UUID)service.create("idle-second","CHAT","support",9,60).get("id");
  assertTrue(Boolean.TRUE.equals(tx.execute(s->service.route())));
  assertEquals(old,service.task(first).get("agent_id"));
  assertTrue(Boolean.TRUE.equals(tx.execute(s->service.route())));
  assertEquals(fresh,service.task(second).get("agent_id"));
  assertEquals("OFFLINE",db.queryForObject("SELECT status FROM agents WHERE id=?",String.class,offline));
 }
 @Test void reskillingReplacesOldSkillsAndSupportsMultipleNewSkills(){
  UUID agent=UUID.randomUUID();service.agent(agent,"sales","AVAILABLE");
  service.agent(agent,"support, billing","AVAILABLE");
  assertEquals(0,db.queryForObject("SELECT count(*) FROM agent_skills WHERE agent_id=? AND skill='sales'",Integer.class,agent));
  assertEquals(2,db.queryForObject("SELECT count(*) FROM agent_skills WHERE agent_id=?",Integer.class,agent));
  service.create("old-skill","CHAT","sales",100,60);
  UUID id=(UUID)service.create("new-skill","CHAT","billing",10,60).get("id");
  assertTrue(Boolean.TRUE.equals(tx.execute(s->service.route())));
  assertEquals(agent,service.task(id).get("agent_id"));
 }
 @Test void staleCompletionCannotReleaseReassignedAgentOrEmitEvent(){
  UUID agent=UUID.randomUUID();service.agent(agent,"support","AVAILABLE");
  UUID id=(UUID)service.create("fence","CHAT","support",10,60).get("id");
  assertTrue(Boolean.TRUE.equals(tx.execute(s->service.route())));
  db.update("UPDATE tasks SET assigned_at=now()-interval '31 seconds' WHERE id=?",id);
  assertTrue(Boolean.TRUE.equals(tx.execute(s->service.finish(id,1,false))));
  db.update("UPDATE tasks SET ready_at=now() WHERE id=?",id);
  assertTrue(Boolean.TRUE.equals(tx.execute(s->service.route())));
  int events=db.queryForObject("SELECT count(*) FROM outbox WHERE task_id=?",Integer.class,id);
  assertFalse(Boolean.TRUE.equals(tx.execute(s->service.finish(id,1,true))));
  assertEquals(events,db.queryForObject("SELECT count(*) FROM outbox WHERE task_id=?",Integer.class,id));
  assertEquals("BUSY",db.queryForObject("SELECT status FROM agents WHERE id=?",String.class,agent));
  assertTrue(Boolean.TRUE.equals(tx.execute(s->service.finish(id,2,true))));
  assertEquals("AVAILABLE",db.queryForObject("SELECT status FROM agents WHERE id=?",String.class,agent));
 }
 @Test void missingTaskReturns404(){
  var e=assertThrows(org.springframework.web.server.ResponseStatusException.class,()->service.task(UUID.randomUUID()));
  assertEquals(404,e.getStatusCode().value());
 }
}
