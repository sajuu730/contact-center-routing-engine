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
 @BeforeEach void setup(){var ds=new DriverManagerDataSource(pg.getJdbcUrl(),pg.getUsername(),pg.getPassword());Flyway.configure().dataSource(ds).load().migrate();db=new JdbcTemplate(ds);db.execute("TRUNCATE outbox,tasks,agent_skills,agents");service=new RoutingService(db);tx=new TransactionTemplate(new DataSourceTransactionManager(ds));}
 @Test void prioritySkillAndConcurrency() throws Exception {
 UUID agent=UUID.randomUUID();service.agent(agent,"sales","AVAILABLE");
 service.create("wrong","CALL","other",100,60);
 service.create("low","CALL","sales",1,60);
 service.create("high","CHAT","sales",99,60);
 try(var pool=Executors.newVirtualThreadPerTaskExecutor()){var jobs=new ArrayList<Future<Boolean>>();for(int i=0;i<20;i++)jobs.add(pool.submit(()->tx.execute(s->service.route())));for(var j:jobs)j.get();}
 assertEquals(1,db.queryForObject("SELECT count(*) FROM tasks WHERE state='ASSIGNED'",Integer.class));
 assertEquals("high",db.queryForObject("SELECT idem FROM tasks WHERE state='ASSIGNED'",String.class));
 }
 @Test void retriesAndIdempotency(){UUID agent=UUID.randomUUID();service.agent(agent,"sales","AVAILABLE");var t=service.create("key","CALL","sales",1,60);assertEquals(t.get("id"),service.create("key","CALL","sales",1,60).get("id"));UUID id=(UUID)t.get("id");for(int i=0;i<3;i++){db.update("UPDATE tasks SET ready_at=now() WHERE id=?",id);assertEquals(Boolean.TRUE,tx.execute(s->service.route()));tx.executeWithoutResult(s->service.finish(id,false));}assertEquals("DEAD_LETTER",service.task(id).get("state"));}
}