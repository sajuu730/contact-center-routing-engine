## Latest verified CI — run #174 (2027-01-02)

[CI #174](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53293706052) verified the current `main` commit [d74ddef2](https://github.com/sajuu730/contact-center-routing-engine/commit/d74ddef29ed9b6e32ed366c1b300721329a17c91). The actual GitHub Actions job completed successfully. Maven reports **71 tests passed, zero failures, zero errors and zero skipped tests**. The suite includes 3 Redis lease integration tests, 5 PostgreSQL inbox integration tests (including concurrent duplicate delivery), 6 offline Twilio adapter tests, 18 routing tests and the remaining API, worker, security and outbox tests. JaCoCo measured instruction coverage **1,099/1,255 (87.57%)**, branch coverage **86/99 (86.87%)**, and line coverage **138/153 (90.20%)**; the 85% instruction gate passed. [Coverage artifact #18463861926](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53293706052).

The 30-second k6 task-intake workload used **10 virtual users** and completed **81,425 HTTP requests at 2,713.95 requests/s**. Mean latency was **3.57 ms**, median **2.55 ms**, and p95 **8.37 ms**. HTTP failures were **0/81,425** and checks passed **81,425/81,425 (100%)**; both configured k6 thresholds passed. GHCR login, image push and logout succeeded. The exact image manifest digest is **sha256:feb143dd3ca63f31a4607bdbd02921787d9409b5743684aca0698be772695f3f**.

**Evidence boundary:** CI #174 verifies d74ddef2. k6 measures task-intake HTTP behavior, not assignment-completion throughput. The concurrent inbox test proves concurrent deliveries create one durable receipt, but does not prove exactly-once external side effects. Hard worker process kill/restart recovery, Kafka broker acknowledgement/database-commit crash-window fault injection, and downstream side-effect idempotency remain outstanding. Live Twilio webhook authentication and TaskRouter reconciliation require genuine account configuration and remain unverified. No `v1.0.0` release is published.

## Latest verified CI — runs #169 and #170 (2027-01-02)

[CI #169](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53268695609) verified implementation commit [517fb780](https://github.com/sajuu730/contact-center-routing-engine/commit/517fb780bd0b3d5d469e636b4e246b33073a9109), which adds a PostgreSQL integration test for two concurrent deliveries of the same Kafka inbox event. The raw Maven log reports **71 tests passed, zero failures, zero errors and zero skipped tests**. JaCoCo measured instruction coverage **1,099/1,255 (87.57%)**, branch coverage **86/99 (86.87%)**, and line coverage **138/153 (90.20%)**; the 85% instruction gate passed. The 30-second, 10-VU k6 task-intake run completed **36,336 requests at 1,211.03 requests/s**, with mean latency **8.13 ms**, median **3.14 ms**, p95 **22.09 ms**, zero failed requests and 100% successful checks. GHCR publication succeeded with manifest digest **sha256:4aaef6e0b654e2be8e864a587640b2735123a5d752b9811b1ba41debd3952518**.

[CI #170](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53268738390) verified documentation commit [047d015e](https://github.com/sajuu730/contact-center-routing-engine/commit/047d015edab658e216f2ed641c3b245413a1ef95), whose parent is the tested implementation commit above. Its raw Maven log also reports **71 tests passed, zero failures, zero errors and zero skipped tests**, with the same measured JaCoCo totals: instruction **1,099/1,255 (87.57%)**, branch **86/99 (86.87%)**, and line **138/153 (90.20%)**. The 30-second, 10-VU k6 run completed **91,402 requests at 3,046.38 requests/s**, with mean latency **3.18 ms**, median **2.37 ms**, p95 **7.33 ms**, zero failed requests and 100% successful checks. GHCR publication succeeded with manifest digest **sha256:9313dc9eac2741c6435680fa70933693ad230098993c708e730212af0f503df0**.

[Assignment benchmark #30](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53268695575) also passed on implementation commit 517fb780. The job log confirms **100 tasks completed** and the PostgreSQL duplicate-active-agent query returned **0**. [Assignment results artifact #18452858878](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53268695575/artifacts/18452858878).

**Evidence boundary:** the new concurrent inbox test proves two concurrent deliveries produce one durable receipt. It does not prove exactly-once external side effects. The consumer inbox documentation correctly requires downstream idempotency keyed by event ID. Hard worker process kill/restart recovery, Kafka broker acknowledgement/database-commit crash-window fault injection, and downstream side-effect idempotency remain outstanding. Live Twilio webhook authentication and TaskRouter reconciliation require genuine account configuration and remain unverified. No `v1.0.0` release is published.

## Verified CI run #168 — 2027-01-02

[CI run #168](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53263052616) verified the exact `main` commit [b8d49f43](https://github.com/sajuu730/contact-center-routing-engine/commit/b8d49f4343228b73e1d21b421f42af7c677f56e5). The verify job completed successfully. The raw Maven log reports **70 tests passed, zero failures, zero errors and zero skipped tests**. JaCoCo measured instruction coverage **1,099/1,255 (87.57%)**, branch coverage **86/99 (86.87%)**, and line coverage **138/153 (90.20%)**; the 85% instruction gate passed. [Coverage artifact #18451138287](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53263052616).

The 30-second k6 task-intake workload used 10 virtual users and completed **36,003 HTTP requests at 1,199.90 requests/s**. Mean latency was **8.19 ms**, median **6.82 ms**, and p95 **17.86 ms**. HTTP failures were **0/36,003** and checks passed **36,003/36,003 (100%)**; both configured k6 thresholds passed. GHCR login, image push and logout succeeded. The exact manifest digest is **sha256:171708116a8aec91c7603e6181f8e77b08d9ec2a4e2ef29438053d71ad786d08**.

**Evidence boundary:** CI #168 verifies commit b8d49f43. k6 measures task-intake HTTP behavior, not assignment-completion throughput. The latest separately verified assignment benchmark remains #29 on an earlier implementation commit. Redis lease expiry/takeover across independent clients and PostgreSQL inbox redelivery are covered by integration tests, but hard worker process kill/restart recovery, the Kafka broker acknowledgement/database-commit crash window, and downstream side-effect idempotency remain release blockers. Live Twilio webhook authentication and TaskRouter reconciliation require genuine account configuration and remain unverified. No `v1.0.0` release is published.

## Latest verified main — CI #166 (2027-01-02)

[CI #166](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53250859830) verified main commit [f0363e8f](https://github.com/sajuu730/contact-center-routing-engine/commit/f0363e8f468780c69f4695e9a786b6f797e21b8c). The verify job completed successfully. Maven reports **70 tests run, zero failures, zero errors and zero skipped tests**. JaCoCo measured instruction coverage **1,099/1,255 (87.57%)**, branch coverage **86/99 (86.87%)**, and line coverage **138/153 (90.20%)**; the 85% instruction gate passed.

The 30-second k6 task-intake workload used 10 virtual users and completed **50,473 HTTP requests at 1,682.21 requests/s**. Mean latency was **5.80 ms**, median **4.96 ms**, and p95 **11.81 ms**. HTTP failures were **0/50,473** and checks passed **50,473/50,473 (100%)**. The workflow's runtime image push succeeded for this commit with manifest digest `sha256:09c444978657ed9c1c5264ff6d34f53869fb78cf35d68d112b86f9c8fe872321`. GHCR login and logout both succeeded.

**Evidence boundary:** CI #166 verifies commit f0363e8, a documentation-only child of 855cb0ce. The underlying implementation commit 0636c7dd was separately verified by CI #162 and assignment benchmark #29. This CI did not run the assignment benchmark. Task-intake k6 throughput is not assignment-completion throughput. Redis lease expiry/takeover across independent clients is covered by integration tests; hard worker-process kill/restart, Kafka broker acknowledgement/database-commit crash-window fault injection, and downstream side-effect idempotency remain outstanding. No `v1.0.0` release is published.

## Latest verified main — CI #163 (2027-01-02)

[CI #163](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53239078767) ran on main commit [c239e9c5](https://github.com/sajuu730/contact-center-routing-engine/commit/c239e9c5a2ce1b1bb34747bbbaae7eeb6ebcae4c). Its verify job completed successfully. The Maven suite reports **70 tests passed, zero failures, zero errors and zero skipped tests**. JaCoCo measured instruction coverage **1,099/1,255 (87.57%)**, branch coverage **86/99 (86.87%)**, and line coverage **138/153 (90.20%)**; the 85% instruction gate passed. [Coverage artifact](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53239078767/artifacts/18440259884).

The 30-second k6 task-intake workload used 10 virtual users and completed **48,434 HTTP requests at 1,614.30 requests/s**. Mean latency was **6.05 ms**, median **5.14 ms**, and p95 **12.36 ms**. HTTP failures were **0/48,434** and checks passed **48,434/48,434 (100%)**. The workflow's runtime image push succeeded for this commit with manifest digest `sha256:3cc224111b6d0ac6c18da21aec39130327525af7e7f7185d7060eb6c9d4b932c`.

The readiness loop observed transient empty/reset connections during startup, then received `{"status":"UP"}` and continued successfully; this was not a failed health check. GHCR authentication, push, and logout completed successfully.

**Evidence boundary:** CI #163 verifies commit c239e9c5, whose parent is implementation commit 0636c7dd; this is a documentation-only commit relative to that tested source. Assignment benchmark #29 remains the most recent separately verified assignment workload, recorded above; CI #163 did not rerun that benchmark. Task-intake k6 throughput is not assignment-completion throughput. Redis lease takeover across independent clients has passed the 70-test suite, but a hard process-kill/restart scenario and the Kafka broker acknowledgement/database-commit crash window remain outstanding, as does downstream side-effect idempotency. No `v1.0.0` release is published.

## Latest verified main — CI #162 and assignment benchmark #29 (2027-01-02)

[CI #162](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53232424778) verified implementation commit [0636c7dd](https://github.com/sajuu730/contact-center-routing-engine/commit/0636c7dd3f3dfc7c9e660a45d1306b3221c50293). Maven reports **70 tests passed**, zero failures, errors or skips. The suite includes three Redis Testcontainers integration tests (including independent-client lease expiry/takeover), four PostgreSQL consumer inbox integration tests, and six offline Twilio adapter tests. JaCoCo measured instruction coverage **1,099/1,255 (87.57%)**, branch coverage **86/99 (86.87%)**, and line coverage **138/153 (90.20%)**. The 85% instruction coverage gate passed. [Coverage artifact](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53232424778/artifacts/18438472896).

The 30-second k6 task-intake workload used 10 virtual users and completed **60,680 HTTP requests at 2,022.41 requests/s**. Mean latency was **4.80 ms**, median **3.88 ms**, and p95 **10.53 ms**. HTTP failures were **0/60,680** and checks passed **60,680/60,680 (100%)**. The runtime image was pushed to GHCR for commit 0636c7dd; registry manifest digest **sha256:515c7d51c1952f0e3cedd0734d29e0120d8d1ac6fa35ce6bd8359345bf4f7e26**. The pinned Node 24-compatible Docker login action completed with “Login Succeeded”, image push succeeded, and logout removed credentials.

[Assignment benchmark #29](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53232424806) also passed on 0636c7dd: **100/100** task lifecycles completed with 20 agents and 10 concurrent workers in **2.4444 seconds** (**40.91 completed lifecycles/s**). Observed assignment p95 was **436.31 ms** and p99 **451.65 ms**; measurements include the benchmark client's 100 ms polling interval. The final PostgreSQL state query showed 100 COMPLETED tasks and the duplicate active-agent assignment invariant query returned **0**. [Assignment artifact](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53232424806/artifacts/18438821599).

**Evidence boundary:** these runs verify the current main implementation commit 0636c7dd. k6 measures task-intake HTTP behavior, while benchmark #29 measures a small completed-lifecycle smoke workload; neither is a production capacity guarantee. Redis lease expiry/takeover is tested across independent clients, but a real worker-process kill/restart scenario remains unverified. Kafka broker acknowledgement/database-commit crash-window fault injection and downstream side-effect idempotency remain outstanding. Live Twilio webhook authentication and TaskRouter reconciliation require genuine account configuration and are not claimed as complete. No `v1.0.0` release is published.

## Verified CI #159 — Node 24 GHCR login and current baseline (2027-01-02)

[CI #159](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53225864919) verified main implementation commit [d6bd2a6b](https://github.com/sajuu730/contact-center-routing-engine/commit/d6bd2a6bdc01386017abaaf6e2f38a52c29e465f). The verify job completed successfully. Maven reports **69 tests passed**, zero failures, errors or skips. This includes two Redis Testcontainers integration tests, four PostgreSQL consumer inbox integration tests, and six offline Twilio adapter tests. JaCoCo measured instruction coverage **1,099/1,255 (87.57%)**, branch coverage **86/99 (86.87%)**, and line coverage **138/153 (90.20%)**; the 85% instruction gate passed.

The 30-second k6 task-intake workload used 10 virtual users and completed **43,500 HTTP requests at 1,449.89 requests/s**. Mean latency was **6.77 ms**, median **3.10 ms**, and p95 **20.92 ms**. HTTP failures were **0/43,500** and checks passed **43,500/43,500 (100%)**. The runtime image was pushed to GHCR for this exact commit; registry manifest digest **sha256:5ccbc7c59c56bda047cad95d401c947d43c2408ac5b20996a64e1716e67c7f06**.

**CI authentication follow-up:** the run executed pinned `docker/login-action` commit `8aa5831fb8d48d8f76594c7ddde61ae58019f550` successfully: “Login Succeeded”, image push completed, and logout removed credentials. No Node 20 deprecation warning appeared in the captured log. This verifies the Node 24-compatible login action change. GitHub's Node 20 removal took effect September 23, 2026 ([official notice](https://blog.github.com/changelog/2026-09-23-node-20-is-no-longer-available-in-github-actions/)).

**Evidence boundary:** CI #159 verifies application source, tests and workflow on d6bd2a6b. k6 measures task-intake HTTP behavior, not completed assignment throughput or failover capacity. The published manifest digest above is the registry push digest, distinct from the intermediate local Docker build digest. Redis independent-process crash recovery, Kafka broker acknowledgement/database-commit crash-window fault injection, downstream side-effect idempotency, and live Twilio webhook authentication/TaskRouter reconciliation remain unverified or unimplemented. No `v1.0.0` release is published.

## Verified CI #151 and assignment benchmark #26 (2027-01-02)

[CI #151](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53198233405) verified implementation commit [902c1128](https://github.com/sajuu730/contact-center-routing-engine/commit/902c1128ab341af79fabc9c2ccaf0c4e04ccfc78), including the PostgreSQL-backed consumer inbox integration tests. Maven reports 68 tests passed, zero failures, errors or skips. JaCoCo measured instruction coverage 1,099/1,255 (87.57%), branch coverage 86/99 (86.87%) and line coverage 138/153 (90.20%); the 85% instruction gate passed. [Coverage artifact](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53198233405).

The 30-second k6 task-intake run used 10 virtual users and completed 39,224 HTTP requests at 1,307.35 requests/s. Mean latency was 7.49 ms, median 6.14 ms and p95 16.41 ms. HTTP failures were 0/39,224 and checks passed 39,224/39,224 (100%). GHCR publication succeeded with manifest digest `sha256:1a51798da688514eb3e698aa503b5ad17a95e753d43bbcd1b2678124a0e856da`.

[Assignment benchmark #26](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53198233420) ran on the same implementation commit: 100/100 tasks completed with 20 agents and 10 concurrent workers in 3.3458 seconds (29.89 completed lifecycles/s). Assignment-observation p95 was 729.69 ms and p99 810.15 ms; the client polling interval was 100 ms. The database invariant query found zero duplicate active-agent assignments. [Assignment artifact](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53198233420/artifacts/18424113315). These are small CI smoke workloads, not production capacity guarantees; k6 measures task intake, while the assignment benchmark measures completed lifecycles.

**Evidence boundary:** CI #151 and benchmark #26 verify implementation commit 902c1128. Kafka inbox receipt deduplication is now covered by PostgreSQL Testcontainers integration tests, but this does not prove exactly-once external side effects. Kafka acknowledgement/database-commit crash-window fault injection, Redis independent-process crash recovery, and downstream side-effect idempotency remain outstanding. Live Twilio webhook authentication and TaskRouter reconciliation are not implemented and require genuine account configuration. No `v1.0.0` release is published.

## Latest CI regression and correction (2027-01-02)

[CI #147](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53184564095) and [CI #148](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53184594865) both exposed a test-fixture cleanup defect introduced with the durable consumer inbox. The raw Maven logs report 65 tests, 18 errors and zero assertion failures. The repeated error is PostgreSQL SQLSTATE `0A000`: `RoutingTest.setup` attempted `TRUNCATE outbox,tasks,agent_skills,agents` while the new `consumer_inbox` foreign key referenced `tasks`. This was a fixture setup error, not a consumer assertion failure; JaCoCo and image publication were skipped.

Corrected the test cleanup to truncate `consumer_inbox` in the same statement before its referenced tables. Fix: [commit cf78688e](https://github.com/sajuu730/contact-center-routing-engine/commit/cf78688e6e5e852f5bf5831a0aef9126ac9871c6). This commit has been pushed to `main`; a successful post-fix CI result has not yet been returned, so no new test, coverage, k6 or image metrics are claimed. Assignment benchmark #24 passed on its own run, but it does not execute the Maven suite and does not clear this failure.

## Latest verification (CI #143, 2027-01-01)

[CI #143](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53169548256) verified main commit [84dee9cb](https://github.com/sajuu730/contact-center-routing-engine/commit/84dee9cbad53f8d57cbe4985ba98c12a19722ffe). The verify job completed successfully. The raw Maven log reports 60 tests passed, zero failures, errors or skips, including two Testcontainers-backed Redis lease integration tests. JaCoCo report generation succeeded and the enforced 85% instruction-coverage gate passed; exact percentages are not repeated here because they were not present in the raw job log. [Coverage artifact](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53169548256/artifacts/18413314381).

The same run executed a 30-second k6 task-intake workload with 10 virtual users: 104,076 HTTP requests at 3,468.78 requests/s, mean latency 2.79 ms, median 2.09 ms and p95 6.63 ms. HTTP failures were 0/104,076 and checks passed 104,076/104,076 (100%). GHCR publication succeeded for commit 84dee9cb with manifest digest `sha256:d29675855dd95cff6bb5b255a211f6eece6420ed81443114ea9e67cf35724441`.

**Evidence boundary:** CI #143 verifies the source and tests associated with 84dee9cb. The most recent separate assignment benchmark remains #21 on ancestor implementation commit 87248f46; its 100-task/20-agent smoke result is documented above and is not a new benchmark of #143. k6 measures task-intake HTTP behavior, not completed assignment throughput or failover capacity. Redis independent-process crash recovery beyond lease takeover, Kafka acknowledgement/database-commit crash-window fault injection, and durable consumer deduplication remain release blockers. The offline Twilio mapper is tested; live webhook authentication and TaskRouter reconciliation are not implemented and require genuine account configuration. No `v1.0.0` release is published.

## Latest verification (CI #142, 2027-01-01)

[CI #142](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53162000021) verified current `main` commit [c8cd930f](https://github.com/sajuu730/contact-center-routing-engine/commit/c8cd930f27174f0f0071902103b1dba09be043c9). The verify job completed successfully: 60 tests passed, zero failures, errors or skips. This includes two Testcontainers-backed Redis lease integration tests. JaCoCo measured instruction coverage 960/1,094 (87.75%), branch coverage 73/81 (90.12%) and line coverage 110/120 (91.67%); the enforced 85% instruction gate passed. [Coverage artifact](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53162000021/artifacts/18410611673).

The same CI run executed a 30-second k6 task-intake workload with 10 virtual users: 70,730 HTTP requests at 2,357.30 requests/s, mean latency 4.12 ms, median 2.91 ms and p95 10.00 ms. HTTP failures were 0/70,730 and checks passed 70,730/70,730 (100%); both configured thresholds passed. GHCR publication succeeded for c8cd930f with manifest digest `sha256:4f515290463b5471e37b18f3f442d663de80442eba8ee1e96bb5904e67f0c347`.

[Assignment benchmark #21](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53155496516) verified implementation commit [87248f46](https://github.com/sajuu730/contact-center-routing-engine/commit/87248f46f2fc067585b1339248f9fe03b7608322), an ancestor of c8cd930f; the subsequent commits only update documentation. It completed 100/100 task lifecycles with 20 agents and 10 concurrent workers in 3.3185 seconds (30.13 completed lifecycles/s). The 100 client-observed assignment samples had p95 915.94 ms and p99 991.06 ms; the polling interval was 100 ms. The persisted database invariant query found zero agents with multiple active assigned tasks. Observation latency includes client polling and is not server-only assignment latency. [Assignment artifact](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53155496516/artifacts/18407193807). This is a small CI smoke workload, not a production capacity guarantee.

**Evidence boundary:** CI #142 verifies the current main commit. Assignment benchmark #21 verifies the ancestor implementation commit 87248f46, not c8cd930f. k6 measures task-intake HTTP behavior, not assignment completion throughput or failover capacity. Redis independent-process crash recovery beyond lease takeover, Kafka acknowledgement/database-commit crash-window fault injection, and durable consumer deduplication remain release blockers. The offline Twilio mapper is tested; live webhook authentication and TaskRouter reconciliation are not implemented and require genuine account configuration. No `v1.0.0` release is published.

## Historical verification (CI #137, 2027-01-01)

[CI #137](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53155068690) verified current main commit [156de122](https://github.com/sajuu730/contact-center-routing-engine/commit/156de12259e0a548698ca1a3a6d2be30e8a418ff). The raw verify-job log reports 58 tests passed, zero failures, errors or skips. JaCoCo measured instruction coverage 960/1,094 (87.75%), branch coverage 73/81 (90.12%) and line coverage 110/120 (91.67%); the enforced 85% instruction gate passed.

The same run executed a 30-second k6 task-intake workload with 10 virtual users: 94,965 HTTP requests at 3,165.38 requests/s, mean latency 3.05 ms, median 2.37 ms and p95 7.05 ms. HTTP failures were 0/94,965 and checks passed 94,965/94,965 (100%); both configured thresholds passed. GHCR publication succeeded for commit 156de122 with manifest digest `sha256:6943b14cb1ecc3337857fa219aff42dee51c1a159425cb8a327a3be8c95cd3de`. The CI log warns that Docker's temporary auth config stores credentials unencrypted; it is removed during job cleanup.

[Assignment benchmark #20](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53154930334) verified commit [60c09519](https://github.com/sajuu730/contact-center-routing-engine/commit/60c09519a23339892bf1e31b9296403f1db71361), including the parameterized Compose database credentials. It completed 100/100 task lifecycles and the persisted invariant query found zero duplicate active-agent assignments. Across 100 client-observed assignment samples, median was 229.59 ms, p95 1,368.63 ms and p99 1,389.33 ms (nearest-rank; includes the benchmark's polling delay). [Benchmark artifact](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53154930334/artifacts/18408375967). This benchmark is not on the exact current main SHA and is not a production capacity guarantee.

Database credentials no longer have fallback values in `application.yml`; non-Compose deployments must supply `DB_USER` and `DB_PASSWORD`. Compose supplies a documented loopback-only local-development default. Changes: [application configuration](https://github.com/sajuu730/contact-center-routing-engine/commit/897b077e7818bacaf274342377ecd96b20f7fd77), [Compose parameterization](https://github.com/sajuu730/contact-center-routing-engine/commit/60c09519a23339892bf1e31b9296403f1db71361), [configuration documentation](https://github.com/sajuu730/contact-center-routing-engine/commit/33dbc8313e6c904b73b9d49b0286f5d95017e4d9).

**Evidence boundary:** CI #137 verifies current main at 156de122. k6 measures task-intake HTTP behavior, not assignment completion throughput or failover capacity. Redis independent-process crash recovery, Kafka acknowledgement/database-commit crash-window fault injection, and durable consumer deduplication remain release blockers. The offline Twilio mapper is tested; live webhook authentication and TaskRouter reconciliation are not implemented and require genuine account configuration. No `v1.0.0` release is published.

## Historical verification (CI #133, 2027-01-01)

[CI #133](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53148180187) verified documentation commit [a4fc24ba](https://github.com/sajuu730/contact-center-routing-engine/commit/a4fc24ba64b6b6a5da4313c600561af0f5ff5663). The raw verify-job log reports 58 tests passed, zero failures, errors or skips. JaCoCo measured instruction coverage 960/1,094 (87.75%), branch coverage 73/81 (90.12%) and line coverage 110/120 (91.67%); the enforced 85% instruction gate passed.

The same run executed a 30-second k6 task-intake workload with 10 virtual users: 33,766 HTTP requests at 1,125.31 requests/s, mean latency 8.71 ms, median 6.96 ms and p95 20.03 ms. HTTP failures were 0/33,766 and checks passed 33,766/33,766 (100%); both configured thresholds passed. GHCR publication succeeded with manifest digest `sha256:3d09ca343fe342d33c38ea92c6a496a62babb1b976b1d656b8f203a199cffc86`. The CI log warns that Docker's temporary auth config stores credentials unencrypted; the workflow removes that temporary directory during cleanup.

[Assignment benchmark #18](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53135141222) verified ancestor implementation commit [117bb3d](https://github.com/sajuu730/contact-center-routing-engine/commit/117bb3d23a6edb869c720dfc4e3af281755ffe06): 100/100 task lifecycles completed with 20 agents and 10 concurrent workers, 29.64 completed lifecycles/s, assignment-observation p95 1,006.90 ms and p99 1,042.64 ms; zero benchmark errors and zero duplicate active-agent assignments. Observation latency includes the 100 ms client polling interval. [Assignment artifact](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53135141222/artifacts/18400450181).

**Evidence boundary:** CI #133 verifies source and tests associated with a4fc24ba. Assignment benchmark #18 is from ancestor implementation commit 117bb3d; it is not a benchmark of CI #133. k6 measures task-intake HTTP behavior, not assignment completion throughput or failover capacity. Redis independent-process crash recovery, Kafka acknowledgement/database-commit crash-window fault injection, and durable consumer deduplication remain release blockers. The offline Twilio mapper is tested; live webhook authentication and TaskRouter reconciliation are not implemented and require genuine account configuration. No `v1.0.0` release is published.

## Historical verification (CI #131, 2027-01-01)

[CI #131](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53141222658) verified main commit [4ae3ff22](https://github.com/sajuu730/contact-center-routing-engine/commit/4ae3ff22026bd127510dc392df853018d22d5a67). The raw verify-job log records 58 tests passed, zero failures, errors or skips. JaCoCo measured instruction coverage 960/1,094 (87.75%), branch coverage 73/81 (90.12%) and line coverage 110/120 (91.67%); the enforced 85% instruction gate passed. [Coverage artifact](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53141222658/artifacts/18402906037).

The same run executed a 30-second k6 task-intake workload with 10 virtual users: 53,044 HTTP requests at 1,767.91 requests/s, mean latency 5.50 ms, median 4.61 ms and p95 11.73 ms. HTTP failures were 0/53,044 and checks passed 53,044/53,044 (100%); both configured thresholds passed. GHCR publication succeeded with digest `sha256:5a0b061de50a7578c6b400e1e8c2ba57766198be145865493fe2a2ac297c29e8`.

[Assignment benchmark #18](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53135141222) verified ancestor implementation commit [117bb3d](https://github.com/sajuu730/contact-center-routing-engine/commit/117bb3d23a6edb869c720dfc4e3af281755ffe06): 100/100 task lifecycles completed with 20 agents and 10 concurrent workers, 29.64 completed lifecycles/s, assignment-observation p95 1,006.90 ms and p99 1,042.64 ms; zero benchmark errors and zero duplicate active-agent assignments. Observation latency includes the 100 ms client polling interval. [Assignment artifact](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53135141222/artifacts/18400450181).

**Evidence boundary:** CI #131 verifies application source and tests associated with 4ae3ff22. Assignment benchmark #18 is from ancestor implementation commit 117bb3d; no new assignment benchmark is claimed for #131. k6 measures task-intake HTTP behavior, not assignment completion throughput or failover capacity. Redis independent-process crash recovery, Kafka acknowledgement/database-commit crash-window fault injection, and durable consumer deduplication remain release blockers. The offline Twilio mapper is tested; live webhook authentication and TaskRouter reconciliation are not implemented and require genuine account configuration. No `v1.0.0` release is published.

## Historical verification (CI #121, 2027-01-01)

[CI #121](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53103074021) on current `main` commit [72897cb9](https://github.com/sajuu730/contact-center-routing-engine/commit/72897cb9daaf9fe2bb3bf5640c991941aaf336da) completed successfully. The verify job log records 57 tests passed, zero failures, errors or skips. JaCoCo measured instruction coverage 907/1010 (89.80%), branch coverage 71/79 (89.87%) and line coverage 99/109 (90.83%); the enforced 85% instruction gate passed and the [coverage artifact](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53103074021/artifacts/18387096854) uploaded.

The same CI run completed a 30-second k6 task-intake workload with 10 virtual users: 57,852 HTTP requests, 1,927.91 requests/s, mean latency 5.04 ms, median 4.15 ms, p90 8.61 ms and p95 10.84 ms. HTTP failures were 0/57,852 and checks passed 57,852/57,852 (100%). Both configured k6 thresholds passed. GHCR publication succeeded for commit 72897cb9 with pushed manifest digest `sha256:c5670e23165cecbc173ed69f7cd916cfdc4da2dbb4904423d5ab17e0e73a8501`.

[Assignment benchmark #13](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53097357976) ran on implementation commit [0815c745](https://github.com/sajuu730/contact-center-routing-engine/commit/0815c74572397a17c9679b748f4e78f99612cb98), which is an ancestor of 72897cb9; the intervening commit only updates documentation. It submitted 100 tasks with 20 agents and 10 concurrent lifecycle workers. All 100 reached `COMPLETED` in 3.0035 seconds (33.29 completed lifecycles/s); observed assignment latency p95 was 965.50 ms and p99 was 972.67 ms. Client polling interval was 100 ms, there were zero benchmark errors, and the database invariant query found zero duplicate active-agent assignments. [Benchmark artifact 18384921117](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53097357976/artifacts/18384921117).

**Evidence boundary:** CI #121 verifies the current main commit 72897cb9, including the cycle-safe exception-chain implementation and regression tests. Assignment benchmark #13 verifies the same application source tree at ancestor commit 0815c745, but not the documentation-only commit itself. k6 measures task-intake HTTP behavior, not completed assignment throughput or failover capacity.

The offline TaskRouter mapper is included; live Twilio calls, webhook signature verification and TaskRouter reconciliation are not implemented. Redis lease recovery after independent-process crashes and the Kafka-acknowledgement/database-commit crash window still require fault-injection verification. No `v1.0.0` release is published.
## Historical release status (CI #69)

[CI #69](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/52579588713) on [commit 9c72792](https://github.com/sajuu730/contact-center-routing-engine/commit/9c7279267bbb4b129da1eb305517e22606e5535e) failed on 2026-12-29: 13 tests passed with no failures, errors or skips; JaCoCo instruction coverage was 473/750 (63.07%), below the enforced 85% gate. [Coverage artifact](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/52579588713/artifacts/18168104025) uploaded. No k6 or image publication result is claimed for this run. v1.0.0 remains blocked.

## Historical release status (CI #68)

[CI #68](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/52557374863) on [commit 748ea23](https://github.com/sajuu730/contact-center-routing-engine/commit/748ea23373be3d3f431f882e7fc9688810e5ee1c) failed on 2026-12-29. The actual verify job log reports 13 tests, zero failures/errors/skips, and 473/750 instructions covered (63.07%) against the 85% gate. [Coverage artifact](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/52557374863/artifacts/18158413932) uploaded. Image build, k6 and GHCR publication were skipped; no new benchmark is claimed. v1.0.0 is not released. End-to-end assignment throughput and live Twilio integration are unverified.

## Historical release status (CI #64)

[CI #64](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/52459759500) on commit [3b34da4](https://github.com/sajuu730/contact-center-routing-engine/commit/3b34da420d6fedc6237ed244517d3a04b4a6b4e9) failed the enforced 85% instruction coverage gate: 461/750 instructions (61.47%). All 11 tests passed. The [coverage artifact](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/52459759500/artifacts/18117999860) uploaded; image build, publication and k6 did not run after the failure. Historical intake results below do not represent the current commit or completed assignments. Release remains blocked.

## CI #61 intake benchmark (not a release verification)

[CI #61](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/52393743648) measured commit [f357ea6](https://github.com/sajuu730/contact-center-routing-engine/commit/f357ea6edbdb0754fb6ddfa6b9efbeb00bc60f59): 46,255 HTTP requests at 1,541.57 requests/s, mean 6.33 ms, p95 14.01 ms, zero HTTP failures. The pushed image digest was `sha256:06b9540c3359de00fecece9de3bd61bd93dcf84d86178c5fffdd9d4632c25c30`. This is task intake only, not completed assignment throughput. It does not establish the 85% coverage release target or concurrency correctness.

## Latest measured intake verification (CI run #45)

[CI run #45](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/52059518432), commit [0f9671bf](https://github.com/sajuu730/contact-center-routing-engine/commit/0f9671bf4597481d7dd5b99240e7dfa70fafc3bf), reported 9 tests passed, 0 failures, errors or skips. k6 recorded 82,294 HTTP requests, 2,742.47 requests/s, mean latency 3.53 ms, p95 7.53 ms and zero HTTP failures. JaCoCo reported instruction 430/724 (59.39%), branch 28/48 (58.33%) and line 36/62 (58.06%). Published GHCR digest: `sha256:ed6a63dd4df29f6c2c395446c3f9f5aadf475ec74b4682cf5a00391061df8f6c`.

These are intake-only measurements, not end-to-end assignment throughput or release verification. The 85% coverage target remains unmet.

## CI verification (run #29, 2026-12-23)

[CI run #29](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/51468117186), commit [1718ee6](https://github.com/sajuu730/contact-center-routing-engine/commit/1718ee6c8b9ec9f2bcfbd0682a28aa735e24da35), completed successfully. The verify job log recorded:

| Metric | Observed |
| --- | ---: |
| HTTP requests | 65,561 |
| Task-intake throughput | 2,185.07 requests/s |
| Mean HTTP latency | 4.44 ms |
| P95 HTTP latency | 9.60 ms |
| HTTP failure rate | 0 / 65,561 (0.00%) |
| Coverage | Not independently verified |

Both k6 thresholds passed. GHCR image publication succeeded with digest `sha256:e74177ad2119b7e3cc45bec9b67d5937f8dc5c6e8f2b66ce20647fa6309ef36a`. These are intake-only results, not end-to-end routing performance or release readiness. The 85% coverage target remains unverified.

## Latest independently checked CI (2026-12-28 UTC)

[CI run #60](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/52321141702), [commit 1d3e6aac](https://github.com/sajuu730/contact-center-routing-engine/commit/1d3e6aac02abaca1b22e997b7f4f3d5eb53c454e). The verify job completed successfully.

| Metric | Observed |
| --- | ---: |
| Tests | 11 passed, 0 failed, 0 skipped |
| JaCoCo instruction coverage | 461/750 (61.47%) |
| JaCoCo branch coverage | 30/52 (57.69%) |
| JaCoCo line coverage | 38/66 (57.58%) |
| HTTP requests | 58,032 |
| Intake throughput | 1,934.17 requests/s |
| Mean HTTP latency | 5.02 ms |
| P95 HTTP latency | 11.79 ms |
| HTTP failures | 0 / 58,032 (0.00%) |

Coverage [artifact](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/52321141702/artifacts/18061780283) uploaded. Published GHCR image digest: `sha256:3979a96a4782237354a88a7f27a97ea259a381574fef251ff766f73a1f04cae1`. These are task-intake measurements, not completed assignments. The 85% coverage target is not enforced by this run and remains unmet; release readiness is not established.

## Verified benchmark

The following results were captured from [CI run #9](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/48712952169) on 2026-12-11, commit [9cae955](https://github.com/sajuu730/contact-center-routing-engine/commit/9cae9555fea9e147f15e0545cbcadac762743d8b).

| Metric | Observed |
| --- | ---: |
| HTTP requests | 99,098 |
| Task-intake throughput | 3,303.07 requests/s |
| Mean HTTP latency | 2.92 ms |
| Median HTTP latency | 2.18 ms |
| P90 HTTP latency | 5.13 ms |
| P95 HTTP latency | 7.08 ms |
| Maximum HTTP latency | 142.52 ms |
| HTTP failure rate | 0 / 99,098 (0.00%) |
| Integration test methods | 3 passed, 0 failed |
| Compose smoke test and image publication | Passed |

**Methodology:** GitHub-hosted Ubuntu runner, Docker Compose stack, k6 1.2.3, 10 virtual users, 30 seconds, closed-loop POST /tasks traffic with unique idempotency keys. Thresholds: p95 below 500 ms and error rate below 1%. Both passed.

**Interpretation:** this is an intake benchmark, not end-to-end routing throughput. The script does not provision a population of agents or measure assignment completion, queue wait percentiles or failover. Results depend on runner resources and workload; they are not a production capacity guarantee. 

### Earlier measured verification (2026-12-13)

[CI run #13](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/49053906483), commit `c1d9a468`, reported the following directly in the verify job logs:

| Metric | Observed |
| --- | ---: |
| HTTP requests | 89,842 |
| Task-intake throughput | 2,994.29 requests/s |
| P95 HTTP latency | 7.33 ms |
| HTTP failure rate | 0 / 89,842 (0.00%) |
| Tests | 4 passed, 0 failed, 0 skipped |
| JaCoCo instruction coverage | 358/708 (50.56%) |
| JaCoCo branch coverage | 22/48 (45.83%) |
| JaCoCo line coverage | 33/63 (52.38%) |

The 85% coverage target is not met. The successful CI run is not evidence of full release readiness. The coverage artifact is available from the linked run.

### Latest measured verification (2026-12-13)

[CI run #15](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/49084775704), commit `37f8c258`, verified the runtime image built from the tested Maven JAR.

| Metric | Observed |
| --- | ---: |
| HTTP requests | 107,030 |
| Task-intake throughput | 3,567.16 requests/s |
| P95 HTTP latency | 6.08 ms |
| HTTP failure rate | 0 / 107,030 (0.00%) |
| Tests | 4 passed, 0 failed, 0 skipped |
| JaCoCo instruction coverage | 50.56% |
| JaCoCo branch coverage | 45.83% |
| JaCoCo line coverage | 52.38% |

Health check, k6 and GHCR push succeeded. Published image digest: `sha256:a07412f52980c9e4531b6d4e5fc8dc4e5455410338457d6dd8d4f54ed46cdb47`. Coverage remains below target; this is not release readiness or end-to-end routing performance.

## Latest CI verification (2026-12-15)

[CI run #20](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/49534412269), commit [74ec76a](https://github.com/sajuu730/contact-center-routing-engine/commit/74ec76a65e8b7e7919055346345f9293f2642c08), reported:

| Metric | Observed |
| --- | ---: |
| HTTP requests | 41,050 |
| Task-intake throughput | 1,367.63 requests/s |
| Mean HTTP latency | 7.19 ms |
| P95 HTTP latency | 16.19 ms |
| HTTP failures | 0 / 41,050 |
| Tests | 6 passed, 0 failed, 0 skipped |
| Instruction coverage | 369/713 (51.75%) |
| Branch coverage | 23/48 (47.92%) |
| Line coverage | 33/63 (52.38%) |

Both k6 thresholds passed. GHCR image digest: `sha256:81b8f49f3a704f17b7c3576dab1ee2fa3a152f91eb78952e1836cf6ad73d4698`. Coverage remains below the 85% target. This workload measures task intake only, not end-to-end assignment or completion. Results are from the linked CI job, not a production deployment.

## Latest CI verification (run #21, 2026-12-15)

[CI run #21](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/49608057586), commit `1b49d59`, verified six tests with no failures, errors or skips. The verify job reported 87,908 HTTP requests, 2,929.73 requests/s, mean latency 3.30 ms, p95 8.17 ms and zero HTTP failures. JaCoCo instruction coverage was 369/713 (51.75%), branch coverage 23/48 (47.92%) and line coverage 33/63 (52.38%). Image publication succeeded with digest `sha256:d96b5bf79be68d062e5ba517740068713ce2de430e0e5ea25a116dc6689fd51d`.

These are task-intake measurements, not end-to-end routing results. Coverage remains below the 85% target.

## Latest CI verification (run #22, 2026-12-17)

[CI run #22](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/50025104842), commit `2254eeb`, reported six tests passed with no failures, errors or skips; 85,160 HTTP requests, 2,838.46 requests/s, mean latency 3.41 ms, p95 8.05 ms and zero HTTP failures. Both k6 thresholds passed. GHCR image digest: `sha256:48c9aa099bb577b14f99146779390ebfd913dbea025c992374c14a86048a64d9`. The coverage artifact was uploaded; the coverage percentage for this run has not been independently extracted. This is an intake-only benchmark, not release verification.

## CI verification (run #23, 2026-12-18)

[CI run #23](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/50235574125), commit `e441b885`, recorded six tests passed with zero failures, errors or skips; 64,583 HTTP requests, 2,152.55 requests/s, mean latency 4.50 ms, p95 12.93 ms and zero HTTP failures. GHCR image digest: `sha256:d03fdfc654fe8f6d38a20197fa5a0f1399c8bb92ce4ea1782be88b091aafeb0e`. The [coverage artifact](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/50235574125/artifacts/17198509945) was uploaded; exact coverage is not asserted here. This is task-intake performance, not end-to-end routing or release readiness.

## CI verification (run #24, 2026-12-19)

[CI run #24](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/50501881507), commit `1b055a728a9ad798053fbbe4d3ffb6f6a663aea2`, recorded six tests passed with zero failures, errors or skips; 82,979 HTTP requests, 2,765.73 requests/s, mean latency 3.49 ms, p95 8.93 ms and zero HTTP failures. GHCR image digest: `sha256:77b5a3d3e3c86a90df87ea97a838d9dbe18e12077932958be466a026f8c44b9f`. The [coverage artifact](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/50501881507/artifacts/17314618895) was uploaded; exact coverage remains unverified. This is task-intake performance, not end-to-end assignment throughput or release readiness.

## CI verification (run #25, 2026-12-20)

[CI run #25](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/50610366190), commit `d985ff83`, recorded six tests passed with zero failures, errors or skips; 51,669 HTTP requests, 1,722.20 requests/s, mean latency 5.68 ms, p95 11.19 ms and zero HTTP failures. GHCR image digest: `sha256:7e4cdb466716090b372520c01b9d30c3dc41b6f04d7254a90f555724b5eb4d3e`. Exact coverage for this run remains unverified. This is task-intake performance, not end-to-end routing or release readiness.

## CI verification (run #26, 2026-12-21)

[CI run #26](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/50739388732), commit `70974c2`, passed six tests with zero failures, errors or skips. k6 recorded 72,226 HTTP requests, 2,407.24 requests/s, mean latency 4.02 ms, p95 10.21 ms and zero HTTP failures. Published GHCR image digest: `sha256:ac06cde6888780f6de2b2d355b1769c1c22ed9dc0d435de10d2e5e4fd85e500d`. The [coverage artifact](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/50739388732/artifacts/17412131230) was uploaded; exact coverage remains unverified. These are task-intake measurements, not end-to-end routing or release readiness.

## CI verification (run #27, 2026-12-21 UTC)

[CI run #27](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/50874832003), commit `d164ca5`, passed six tests with zero failures, errors or skips. The verify job logged 95,502 HTTP requests, 3,183.27 requests/s, mean latency 3.04 ms, p95 7.43 ms and zero HTTP failures. JaCoCo instruction coverage was 369/713 (51.75%), branch coverage 23/48 (47.92%) and line coverage 33/63 (52.38%). [Coverage artifact](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/50874832003/artifacts/17469422348). Published image digest: `sha256:aafe73f4c1540fbc43fe7b6e105e874e5a7351c8080da8ae5eb746ad325aa976`. Coverage is below the 85% target; this is intake-only performance, not release readiness.

## Architecture

```mermaid
flowchart LR
    C[Contact center client] --> API[REST API]
    API --> S[Routing service]
    S --> DB[(PostgreSQL)]
    W[Routing worker] --> L[(Redis lease)]
    W --> S
    T[SLA and timeout worker] --> S
    DB --> O[Outbox publisher]
    O --> K[Kafka routing.events]
    O --> D[Kafka routing.dead-letter]
    API --> M[Actuator / Micrometer]
    M --> P[Prometheus]
    P --> G[Grafana]
```

### Routing policy

1. Identify eligible waiting tasks whose retry delay has elapsed and whose required skill has an available agent.
2. Select by descending priority, ascending creation time and stable task ID.
3. Select an available agent with the required skill by ascending idle timestamp and stable agent ID.
4. Acquire database row locks; skip locked rows instead of blocking competing workers.
5. Mark the agent busy and task assigned, increment its attempt count and insert an outbox event in the same transaction.
6. Publish the event asynchronously and release the scheduling lease.

Priority is best-effort across concurrent transactions because locked candidates may be skipped. A task with no matching agent remains waiting; it does not block unrelated skills.

```mermaid
sequenceDiagram
    participant C as Client
    participant A as API
    participant P as PostgreSQL
    participant W as Worker
    participant R as Redis
    participant K as Kafka
    C->>A: POST /tasks + Idempotency-Key
    A->>P: Insert or retrieve existing task
    A-->>C: Task representation
    W->>R: Acquire short-lived lease
    W->>P: Lock eligible task and agent
    W->>P: Assign + update agent + insert outbox
    W->>R: Release if lease owner
    P-->>W: Pending outbox event
    W->>K: Publish event
    W->>P: Mark event published
```

### State machine

```mermaid
stateDiagram-v2
    [*] --> WAITING
    WAITING --> ASSIGNED: Eligible agent
    ASSIGNED --> COMPLETED: Complete
    ASSIGNED --> WAITING: Timeout / attempts remaining
    ASSIGNED --> DEAD_LETTER: Timeout / attempts exhausted
    COMPLETED --> [*]
    DEAD_LETTER --> [*]
```

## Quick start

Prerequisites: Git, Docker Engine/Desktop and Docker Compose v2. Java and Maven are only required for host-side development.

```bash
git clone https://github.com/sajuu730/contact-center-routing-engine.git
cd contact-center-routing-engine
docker compose up --build -d
curl -fsS http://localhost:8080/actuator/health
```

| Interface | Local address |
| --- | --- |
| REST API | http://localhost:8080 |
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |
| Prometheus metrics | http://localhost:8080/actuator/prometheus |
| Prometheus UI | http://localhost:9090 |
| Grafana | http://localhost:3000 |

Grafana's local account is admin with password local-demo-only unless overridden by GRAFANA_PASSWORD. Published application ports are bound to loopback. The bundled stack is for local development and CI.

## API contract

| Method | Endpoint | Purpose |
| --- | --- | --- |
| POST | /tasks | Create or retrieve a task using an idempotency key |
| GET | /tasks/{id} | Inspect task state, assignment and attempts |
| PUT | /agents/{id} | Register/update agent skills and availability |
| POST | /tasks/{id}/complete | Complete an assigned task and free the agent |

### 1. Register a multi-skilled agent

```bash
curl -X PUT http://localhost:8080/agents/00000000-0000-0000-0000-000000000001 \
  -H 'Content-Type: application/json' \
  -d '{"skill":"sales,support","status":"AVAILABLE"}'
```

Agent status accepts AVAILABLE or OFFLINE. BUSY is managed internally; an update while an assignment is active returns a conflict.

### 2. Submit a task

```bash
curl -X POST http://localhost:8080/tasks \
  -H 'Content-Type: application/json' \
  -H 'Idempotency-Key: demo-chat-001' \
  -d '{"channel":"CHAT","skill":"support","priority":80,"slaSeconds":60}'
```

Copy the returned UUID into TASK_ID. The response contains persisted task attributes including state, agent_id, deadline, attempts and breached.

### 3. Inspect and complete

```bash
export TASK_ID='<returned UUID>'
curl "http://localhost:8080/tasks/$TASK_ID"
# After the task becomes ASSIGNED:
curl -X POST "http://localhost:8080/tasks/$TASK_ID/complete"
```

Repeat the original POST with the same key to retrieve the existing task rather than insert a second row.

### Validation

Channel must be CALL, CHAT or EMAIL; skill must be nonblank, priority 0–100 and SLA at least one second. Unknown task reads return 404. Invalid request bodies return 400. Reusing an idempotency key with a different channel, skill, priority or SLA returns HTTP 409 Conflict.

## Reliability model

| Failure / invariant | Mechanism | Boundary |
| --- | --- | --- |
| Duplicate task creation | Unique idempotency key | Conflicting channel, skill, priority or SLA returns HTTP 409 |
| Double assignment | Transactional task and agent row locks; unique partial index on assigned agent | One active task per agent |
| Redis lease expiration | Database remains authoritative; token-checked Lua release | Lease is coordination, not correctness |
| No answer | 30-second timeout, five-second retry delay, maximum three attempts | Timeout worker captures the attempt number; the locked transition matches state and attempt so stale timeout work cannot release a newer assignment |
| Kafka unavailable | Unpublished outbox rows retained; retry count and bounded exception class are persisted | Publication retries on later worker ticks; successful publication clears the last error |
| Publish succeeds before DB acknowledgement | Event can be replayed | At-least-once delivery, deduplicate by event ID |
| SLA breach | Persisted breach flag and Prometheus gauge | Periodic scan; not a real-time guarantee |

Migration V4 adds durable `attempts` and `last_error` fields to outbox rows. A failed send increments the attempt count and records only the exception class (not the broker message, which could contain sensitive details); successful publication clears the last error. This is diagnostic retry tracking, not a dead-letter retry limit—the event remains pending and is retried on later polls.

The transactional outbox avoids a database/Kafka dual-write gap during assignment. It does not promise exactly-once message delivery. Kafka records are keyed by task ID and currently carry an outbox ID and event type.

## Configuration and security

| Variable | Default / local Compose |
| --- | --- |
| DB_URL | jdbc:postgresql://localhost:5432/routing |
| DB_USER | Required by the application; Compose defaults to `routing` for local development |
| DB_PASSWORD | Required by the application; Compose defaults to `local-demo-only-change-me` for local development |
| REDIS_HOST | localhost |
| KAFKA_BOOTSTRAP | localhost:9092 |
| ROUTING_AUTH_MODE | `required` (secure default); local Compose explicitly sets `development` |
| ROUTING_JWT_SECRET | required unless explicit development mode is selected |
| GRAFANA_PASSWORD | local-demo-only |

**Authentication fails closed by default.** When `ROUTING_AUTH_MODE` is omitted or set to any value other than `development`, startup requires `ROUTING_JWT_SECRET` to be valid Base64 decoding to at least 32 bytes. Protected endpoints require an HS256 bearer token. Token issuance is external. Generate a secret with `openssl rand -base64 32`; keep it in a secret manager and never commit it.

Database credentials have no fallback in `application.yml`; non-Compose deployments must provide `DB_USER` and `DB_PASSWORD` through the environment or a secret manager. Compose supplies loopback-only local-development defaults, which must be overridden for any shared environment. The unauthenticated bypass is available only by explicitly setting `ROUTING_AUTH_MODE=development`. The bundled Compose file sets this for a loopback-bound local demo; do not copy that setting into shared, staging or production environments. Health and metrics are public at the application layer in authenticated mode and should be restricted at the network boundary. Production deployments also need TLS, issuer/audience validation and authorization policies.

## Testing and reproducibility

```bash
mvn -B verify
k6 run -e RUN_ID="$(date +%s)" load/k6.js
```

The PostgreSQL Testcontainers integration suite exercises concurrent assignment, priority and skill matching, idempotent creation and retry exhaustion. Coverage is available at target/site/jacoco/index.html and as a workflow artifact. The target is 85%; the target is not a measured result.

CI performs Maven verification, uploads coverage, starts the Compose stack, checks application health, runs k6 thresholds, publishes a commit-addressed GHCR image on main pushes and tears down the stack.

## Operations

```bash
docker compose ps
docker compose logs --tail=100 app
curl -fsS http://localhost:8080/actuator/prometheus
docker compose exec postgres psql -U routing -d routing
```

Inspect backlog and unpublished events with read-only queries:

```sql
SELECT state, count(*) FROM tasks GROUP BY state;
SELECT count(*) FROM tasks WHERE state = 'WAITING' AND deadline < now();
SELECT count(*) FROM outbox WHERE NOT published;
```

The application exports the following database-backed Micrometer gauges through `/actuator/prometheus`: `routing.sla.breaches` (persisted breached tasks), `routing.tasks.waiting`, `routing.tasks.assigned`, `routing.outbox.pending` (unpublished outbox rows), and `routing.queue.oldest_waiting_seconds` (age of the oldest waiting task, or zero for an empty queue). These gauges execute lightweight aggregate queries when scraped; keep Prometheus scrape intervals reasonable and monitor database load. The provisioned Grafana dashboard currently visualizes persisted SLA breaches and HTTP traffic; the additional gauges are available for dashboard panels and alert rules. Investigate dependency health, queue age and outbox backlog before restarting services. Restore Redis connectivity if routing stalls; restore Kafka to resume event publication. Never delete outstanding tasks to recover the system.

Stop the local stack with `docker compose down`. Adding `-v` deletes associated volumes and should only be used for disposable environments.

## Repository layout

```text
src/main/java/io/routing/      REST API, routing service, workers, security
src/main/resources/           Application configuration and Flyway migrations
src/test/java/io/routing/      PostgreSQL integration tests
monitoring/                   Prometheus and Grafana provisioning
load/                         k6 intake workload
docs/                         Architecture decisions, runbook, Twilio guide
.github/workflows/             CI and image delivery
compose.yaml                  Local dependency stack
Dockerfile                    Multi-stage Java image
```

## Engineering decisions and scope

- PostgreSQL is the durable priority queue and source of truth. Redis is currently a scheduling lease, not a second queue. This avoids dual-write inconsistency.
- Pull-based workers and bounded batches simplify recovery at the cost of polling overhead.
- The implementation targets a single active task per agent, not channel-specific capacity, skill proficiency or tenant isolation.
- Remaining hardening includes multi-process fault-injection for Redis lease expiry and Kafka acknowledgement/commit crash windows, durable deployment volumes, richer queue-age and assignment-latency metrics, full dependency integration tests and a larger repeated assignment benchmark. A 100-task CI lifecycle smoke benchmark is now available; it is not a capacity or production-scale claim.
- Twilio TaskRouter/Flex compatibility is a design inspiration; no live Twilio integration or customer deployment is claimed.

See [architecture decision](docs/adr-001.md), [runbook](docs/runbook.md), [Twilio integration guide](docs/twilio.md), [changelog](CHANGELOG.md) and [contributing](CONTRIBUTING.md).

**How to verify:** For a focused SLA regression, use an isolated assigned task with a past assignment timestamp and deadline, run the timeout transition, then assert both `WAITING` and `breached=true`. Repeat with an unexpired deadline and assert `breached=false`. A passing general CI suite is not proof that these assertions ran.

### CI run #40 — concurrent idempotency regression

[Run #40](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/51867285785), commit `1df85e46bf91270741d97c238c6e66f43fcbbcce`: 8 tests passed, no failures/errors/skips. k6 task intake: 51,034 requests, 1,700.97 req/s, mean 5.73 ms, p95 11.99 ms, 0.00% HTTP failures. GHCR digest `sha256:34e53f1587c9d1ad014722a56ce04ce909c0be66ce111f3b22f9a93cc885a2e7`. [JaCoCo artifact](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/51867285785/artifacts/17880521239) was uploaded; exact coverage was not independently extracted. This measures intake only, not routing completion or release readiness.

### Verified CI run #41 (2026-12-26)

[Workflow logs](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/51880177671) for commit `3d47da214b5aedcc5846e5fabe8d89845d4b8fcb`: 8 tests passed, zero failures, errors or skips. JaCoCo instruction 423/723 (58.51%), branch 27/48 (56.25%), line 35/63 (55.56%). k6 task intake: 104,277 requests, 3,475.67 req/s, mean 2.78 ms, p95 6.22 ms, zero HTTP failures. Published image digest `sha256:42d1b0cf0cf90ecb8d2a27a5dbd182a93899a0bd3da62623d60e140797772939`. These are intake-only results; coverage remains below 85% and end-to-end routing is unverified.

### Verified CI run #52 (2026-12-27)

[Workflow logs](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/52163535543) for commit `1d1a7d872e67c3d94ed7c1ffef43e2e2aedf0cdc`: 9 tests passed, zero failures, errors or skips. JaCoCo instruction 452/734 (61.58%), branch 29/50 (58.00%), line 37/61 (60.66%). k6 task intake: 89,433 requests, 2,980.61 req/s, mean 3.24 ms, p95 7.58 ms, zero HTTP failures. Published image digest `sha256:93a290e4e5f8f04276a33ae02aefcb34d9c50d49f641fbd85061fc4deaf51195`. These are intake-only results; coverage remains below 85% and end-to-end routing is unverified.

### Verified CI run #53 (2026-12-27)

[Workflow logs](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/52170183711) for commit `7ac9051215d7720afb0c5e1af6de8e90f2f033be`: 9 tests passed, zero failures, errors or skips. k6 task intake: 80,370 requests, 2,678.41 req/s, mean 3.62 ms, p95 8.65 ms, zero HTTP failures. Published image digest `sha256:3d5005888288881c0e6ed08a131c59d09b2abcbe68cdc808e16d9ca247c195c4`. Coverage artifact uploaded (ID 18000018518); percentages not independently extracted. Intake only, not assignment throughput.

## CI run #56 — outbox serialization regression (2026-12-28)

[Run #56](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/52235825784) on [6fcecc36](https://github.com/sajuu730/contact-center-routing-engine/commit/6fcecc36e298e3302c85b3a6efe9a97941040610) passed 10 tests (zero failures, errors or skips). JaCoCo: instruction 461/750 (61.47%), branch 30/52 (57.69%), line 38/66 (57.58%). k6 task intake: 45,696 requests, 1,523.04 req/s, mean 6.41 ms, p95 13.90 ms, zero HTTP failures. [Coverage artifact](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/52235825784/artifacts/18025138143). GHCR digest `sha256:e5cf9de543a7c59d5745a8c7ba202e540216f12d89a1e1c431520b5f4785d0de`. These measurements predate this documentation update and do not measure assignment throughput. Coverage remains below the 85% target.

The outbox uses a transaction-scoped PostgreSQL advisory lock to serialize competing publishers. This prevents simultaneous polling by cooperating publishers, not duplicate delivery after a crash between Kafka acknowledgement and database commit. Consumers must deduplicate by stable outbox event ID. The lock is held during publication; configure bounded Kafka send timeouts and monitor lock contention and backlog before scaling publishers.


## Verified CI run — 66017a3f (2026-12-28)

[Workflow logs](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/52310328865) for commit [66017a3f](https://github.com/sajuu730/contact-center-routing-engine/commit/66017a3f05f2b336d95fda7fbe21e9f4a78f491a): 11 tests passed, zero failures, errors or skips. JaCoCo instruction 461/750 (61.47%), branch 30/52 (57.69%), line 38/66 (57.58%). [Coverage artifact](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/52310328865/artifacts/18056007225). k6 task intake: 50,863 requests, 1,695.30 req/s, mean 5.76 ms, p95 16.46 ms, zero HTTP failures. Published GHCR digest `sha256:c9cec9511b273653d14f9ed01b5172ad56b635ddd5123a5a2ec85386d46fac82`. This benchmark measures intake only, not completed assignments. Coverage remains below 85%; the release is withheld. CI also reports deprecated setup-java v4 and unencrypted Docker credential storage on the runner; migrate the action and use a temporary Docker configuration or credential helper.


## Verified assignment lifecycle benchmark — 2026-12-31

[Assignment workflow run #2](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53029795662), commit [a3e6ffd](https://github.com/sajuu730/contact-center-routing-engine/commit/a3e6ffd11aafe276eca382159d3567ad99fee73a), completed successfully. The raw job log and uploaded `routing-assignment-results` artifact (ID `18356437004`) report:

| Measurement | Observed |
|---|---:|
| Tasks submitted | 100 |
| Agents provisioned | 20 |
| Concurrent lifecycle workers | 10 |
| Completed tasks | 100 / 100 |
| Elapsed benchmark time | 3.0165 s |
| Completed lifecycles / second | 33.15 |
| Assignment-observation median | 218.72 ms |
| Assignment-observation p95 | 878.27 ms |
| Assignment-observation p99 | 903.59 ms |
| Errors | 0 |
| Duplicate active-agent rows after run | 0 |

The assignment-observation latency is measured from task submission until the polling client first observes `ASSIGNED`; the client polls every 100 ms. It therefore includes HTTP/database work and polling delay, and is not a server-side assignment-only latency. This is a small single-run CI smoke benchmark (100 tasks, 20 agents), not a production capacity claim. The workflow verifies that all tasks reached `COMPLETED` and that no agent had more than one active assigned task at the end. Artifact: [routing-assignment-results](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53029795662/artifacts/18356437004).

## Verified CI run #96 — 2026-12-31

[CI workflow #96](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53029843885) for commit [7c720de](https://github.com/sajuu730/contact-center-routing-engine/commit/7c720de6a63df531202294843ffd1cffba858c75) completed successfully:

- Maven: 53 tests passed, 0 failures, 0 errors, 0 skipped.
- JaCoCo instruction coverage: 860/963 (89.30%); branch coverage: 67/75 (89.33%).
- k6 task-intake run: 87,255 HTTP requests, 2,908.32 requests/s, mean 3.32 ms, p95 7.79 ms, 0 failed requests and 100% successful checks.
- Runtime image built and published to GHCR; digest `sha256:d98ad3241d7b6a42f558518568b5bb77506cd118eb936c29e97c1e5e97a41ef6`.
- Coverage artifact: [CI #96 coverage](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53029843885/artifacts/18356004078).

The k6 figures measure task-intake HTTP behavior; they must not be conflated with the separate 100-task assignment lifecycle smoke benchmark above. These results are evidence for the stated commit only. Distributed Redis lease expiry and Kafka acknowledgement/database-commit crash-window fault injection remain release blockers.


## Verified CI run #103 and assignment run #3 (2027-01-01)

[CI run #103](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53058903663), commit [27855149](https://github.com/sajuu730/contact-center-routing-engine/commit/2785514946af9ada539dc5684f6d709a4069952e), completed successfully. Its raw verify-job log reports 53 tests passed with zero failures, errors or skips; JaCoCo instruction coverage 879/982 (89.51%), branch coverage 67/75 (89.33%) and line coverage 93/103 (90.29%). k6 task-intake run: 104,750 requests, 3,491.46 requests/s, mean 2.77 ms, p95 6.21 ms, and zero failed HTTP requests. The runtime image was published with digest `sha256:63c64441c4b50816189899ea8b2b50c4d530abcf6943f0c496a1fd09ece4bf5d`. [Coverage artifact](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53058903663/artifacts/18367324877).

[Assignment benchmark run #3](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53058903599), on the same commit, completed 100/100 task lifecycles with 20 agents and 10 concurrent workers in 2.7574 seconds (36.27 completed lifecycles/s). Assignment-observation p95 was 682.52 ms and p99 689.89 ms with a 100 ms polling interval. The persisted-state check found 100 COMPLETED tasks and zero duplicate active-agent assignments. [Assignment results artifact](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53058903599/artifacts/18368956661). These are small CI smoke workloads, not production capacity guarantees; intake and completed lifecycle rates are distinct metrics.

The above evidence is for commit 27855149. Later outbox diagnostic refinements are being verified separately and must not inherit these measurements as if they ran on the later commit.


## Verified CI run #114 — 2027-01-01

[Workflow logs](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53085616254) for commit [202d42b](https://github.com/sajuu730/contact-center-routing-engine/commit/202d42b18fb4f5410e2761b15cf36fc1899c69e5): 54 tests passed, zero failures, errors or skips. The workflow's JaCoCo report and 85% instruction gate passed; exact percentages were not present in the downloaded job log and are intentionally not repeated here. k6 task-intake run: 88,805 requests, 2,959.90 requests/s, mean 3.27 ms, p95 7.42 ms, zero failed HTTP requests and 100% successful checks. Runtime image publication succeeded with digest `sha256:be29728245d28e5fe54c53644dce473ace9e80a3e30816fabf3f41ca4a11b6c8`. These measurements apply to commit 202d42b, before the nested-cause unwrapping regression test in the later commit; they are not evidence for that later commit.

## Verified CI run #130 and assignment benchmark #18 (2027-01-01)

[CI run #130](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53135141193) verified commit [117bb3d](https://github.com/sajuu730/contact-center-routing-engine/commit/117bb3d23a6edb869c720dfc4e3af281755ffe06). The raw Maven job log reports 58 tests passed, zero failures, errors or skips. The downloaded JaCoCo coverage artifact (ID 18400450180) reports instruction coverage 960/1,094 (87.75%), branch coverage 73/81 (90.12%) and line coverage 110/120 (91.67%); the 85% instruction gate passed. k6 task-intake: 50,273 requests, 1,675.62 requests/s, mean latency 5.82 ms, p95 11.82 ms, zero failed HTTP requests and 100% successful checks. The runtime image was published to GHCR with digest `sha256:9417169e86d0271c4268052a6dc6d96066b39ad26c9d0ab7096de8673a380496`. [Coverage artifact](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53135141193/artifacts/18400450180).

[Assignment benchmark #18](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53135141222), on the same commit, completed 100/100 task lifecycles with 20 agents and 10 concurrent workers in 3.3743 seconds (29.64 completed lifecycles/s), with zero benchmark errors. The 100 assignment-observation samples had median 232.23 ms, p95 1,006.90 ms and p99 1,042.64 ms. Observation latency includes the benchmark client's 100 ms polling interval and is not server-only assignment latency. The persisted invariant query found zero agents with multiple active assigned tasks. [Assignment results artifact](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53135141222/artifacts/18400450181). These small CI workloads are smoke benchmarks, not production capacity guarantees; task-intake and completed lifecycle rates are distinct measurements.


## Verified CI run #131 — 2027-01-01

[CI run #131](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53141222658) verified documentation commit [4ae3ff22](https://github.com/sajuu730/contact-center-routing-engine/commit/4ae3ff22026bd127510dc392df853018d22d5a67); its application source is unchanged from the implementation verified by CI #130. The raw verify-job log reports 58 tests passed, zero failures, errors or skips. JaCoCo measured instruction coverage 960/1,094 (87.75%), branch coverage 73/81 (90.12%) and line coverage 110/120 (91.67%); the 85% instruction gate passed. [Coverage artifact](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53141222658/artifacts/18402906037).

The same CI run executed a 30-second k6 task-intake workload with 10 virtual users: 53,044 HTTP requests at 1,767.91 requests/s, mean latency 5.50 ms, median 4.61 ms and p95 11.73 ms. HTTP failures were 0/53,044 and checks passed 53,044/53,044 (100%); both configured thresholds passed. GHCR publication succeeded for commit 4ae3ff22 with manifest digest `sha256:5a0b061de50a7578c6b400e1e8c2ba57766198be145865493fe2a2ac297c29e8`.

**Evidence boundary:** CI #131 verifies the source and tests associated with 4ae3ff22. The separate assignment benchmark #18 ran on ancestor implementation commit 117bb3d; no new assignment benchmark result is claimed for #131. k6 measures task-intake HTTP behavior, not assignment completion throughput or failover capacity. The CI log also emits Docker's warning that the temporary auth config stores credentials unencrypted; the workflow removes that temporary directory during cleanup, but a credential-helper-based solution remains preferable.


## Verified CI run #153 and assignment benchmark #27 — 2027-01-02

[CI run #153](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53205518651) verified commit [23fc76e](https://github.com/sajuu730/contact-center-routing-engine/commit/23fc76e59fcdbbf6c967c1a0ef1ef1fa5fe42745). The raw Maven verify log reports **69 tests passed, zero failures, zero errors and zero skipped tests**. The downloaded JaCoCo artifact (ID 18427957728) reports instruction coverage **1,099/1,255 (87.57%)**, branch coverage **86/99 (86.87%)**, and line coverage **126/153 (82.35%)**. The 85% instruction-coverage release gate passed.

The 30-second k6 task-intake workload used 10 virtual users and completed **70,711 HTTP requests at 2,356.87 requests/s**. Mean latency was **4.13 ms**, median **2.88 ms**, and p95 **9.76 ms**. Failed HTTP requests were **0/70,711** and checks passed **70,711/70,711 (100%)**. The runtime image was published to GHCR with digest `sha256:eef925f92d78db41fb0035dca436f5c6abb0bdc77bce2e089804e983a39f95bf`.

[Assignment benchmark #27](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53205518677), on the same commit, completed **100/100 task lifecycles** with 20 agents and 10 concurrent workers in **2.7918 seconds** (**35.82 completed lifecycles/s**). Observed assignment p95 was **445.72 ms** and p99 **543.01 ms**; these observations include the benchmark client's 100 ms polling interval. The persisted-state query found 100 COMPLETED tasks and zero duplicate active-agent assignments. [Assignment results artifact](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53205518677/artifacts/18428270870).

These CI smoke measurements are not production capacity guarantees. k6 task-intake throughput and completed assignment lifecycle throughput are distinct measures. This evidence applies to commit 23fc76e, including the PostgreSQL inbox rollback/redelivery integration test. Redis lease expiry under independent worker-process crash and the Kafka broker acknowledgement/database-commit crash window remain explicit release blockers.


## Verified CI run #155 — 2027-01-02

[CI run #155](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53213223587) verified the current `main` documentation commit [54316af](https://github.com/sajuu730/contact-center-routing-engine/commit/54316af230c3b543046b47435377d8963f0d64ad). The raw Maven log reports **69 tests passed, zero failures, zero errors and zero skipped tests**. Redis lease and PostgreSQL consumer inbox integration tests both passed. JaCoCo measured instruction coverage **1,099/1,255 (87.57%)**, branch coverage **86/99 (86.87%)**, and line coverage **138/153 (90.20%)**; the 85% instruction gate passed. [Coverage artifact #18430399335](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53213223587/artifacts/18430399335).

The 30-second k6 task-intake workload used 10 virtual users and completed **80,140 HTTP requests at 2,671.12 requests/s**. Mean latency was **3.63 ms**, median **2.65 ms**, and p95 **8.90 ms**. Failed HTTP requests were **0/80,140** and checks passed **80,140/80,140 (100%)**. The runtime image push succeeded for this exact commit with manifest digest `sha256:519573d353c333fcb532177cd277fe5db92c3dc51198b63f2da28746f8f2ddde`.

**Evidence boundary:** this CI run verifies the source and tests at commit 54316af. It is a task-intake smoke workload, not assignment completion throughput or production capacity. The most recent assignment benchmark cited above ran on earlier commit 23fc76e; no new assignment benchmark is claimed for 54316af. Redis lease expiry under independent worker-process crash and the Kafka broker acknowledgement/database-commit crash window remain explicit release blockers. The GHCR login step still emits Docker's temporary unencrypted-config warning; the config is isolated under the runner temporary directory and removed during job cleanup, but replacing it with a supported credential-helper or action-based login is still desirable.


## Verified CI #157 — GHCR authentication and current baseline (2027-01-02)

[CI #157](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53219597787) verified workflow commit [1b9c2053](https://github.com/sajuu730/contact-center-routing-engine/commit/1b9c20533f367d66102a4573ca1709073517c681). Maven reports 69 tests passed, zero failures, errors or skips. JaCoCo measured instruction coverage 1,099/1,255 (87.57%), branch coverage 86/99 (86.87%) and line coverage 138/153 (90.20%); the 85% instruction gate passed. [Coverage artifact](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53219597787/artifacts/18433142724).

The 30-second k6 task-intake run used 10 virtual users and completed 96,617 HTTP requests at 3,220.00 requests/s. Mean latency was 3.01 ms, median 2.29 ms and p95 6.89 ms. HTTP failures were 0/96,617 and checks passed 96,617/96,617 (100%). GHCR login and image publication succeeded; the published image manifest digest was `sha256:6d9ec1aa58b85d7279c4edbcb0c8b72e5bd0ffc6a6f54ca2e5f8aac2f38ea0a3`.

**Action runtime follow-up:** CI #157 succeeded but its log emitted a Node 20 deprecation warning for the previously pinned Docker login action. Updated the workflow to the signed Node 24-compatible docker/login-action v4.8.0 commit pin; that workflow change is [commit 10566684](https://github.com/sajuu730/contact-center-routing-engine/commit/105666843f760f822884bd65008c65e235cbfa1f). The new workflow commit has not yet produced a run at the time this note was written, so compatibility and warning removal remain pending verification.

**Evidence boundary:** CI #157 verifies workflow commit 1b9c2053. It does not close the previously documented Kafka broker acknowledgement/database-commit crash window, Redis independent-process crash recovery, downstream side-effect idempotency or live Twilio webhook authentication/reconciliation. No `v1.0.0` release is published.


## Verified CI #165 — 2027-01-02

[CI #165](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53245382196) verified the exact current main commit [855cb0ce](https://github.com/sajuu730/contact-center-routing-engine/commit/855cb0cec355b8c324c218244485d9aa99b1e89b). The verify job completed successfully. The Maven log reports **70 tests passed, zero failures, zero errors and zero skipped tests**. JaCoCo measured instruction coverage **1,099/1,255 (87.57%)**, branch coverage **86/99 (86.87%)**, and line coverage **138/153 (90.20%)**; the 85% instruction gate passed.

The 30-second k6 task-intake workload used 10 virtual users and completed **41,646 HTTP requests at 1,388.01 requests/s**. Mean latency was **7.04 ms**, median **6.08 ms**, and p95 **14.37 ms**. HTTP failures were **0/41,646** and checks passed **41,646/41,646 (100%)**. GHCR login and push succeeded; the registry manifest digest for this exact commit is **sha256:82ced9b33a4b854f5e9cd3bfa85bae6e155314072b89be2d87384d4ed6877939**. The Node 24-compatible pinned Docker login action ran without a deprecation warning.

**Evidence boundary:** this run verifies commit 855cb0ce. It confirms CI and task-intake performance, not assignment-completion throughput. The independent-client Redis lease expiry/takeover integration test is included in the 70-test suite, but hard worker process kill/restart recovery, the Kafka broker acknowledgement/database-commit crash window, and downstream side-effect idempotency remain release blockers. No live Twilio account credentials were available or fabricated, and no external paid operation was attempted. No `v1.0.0` release is published.

## Verified CI run #167 — 2027-01-02

[CI run #167](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53256653827) verified the exact current `main` commit [07e6d697](https://github.com/sajuu730/contact-center-routing-engine/commit/07e6d69763e92acc9277103c0abfb345422f784e). The verify job completed successfully. The raw Maven log reports **70 tests passed, zero failures, zero errors and zero skipped tests**. The Redis lease integration suite ran 3 tests and the PostgreSQL consumer inbox integration suite ran 4 tests; all passed. JaCoCo measured instruction coverage **1,099/1,255 (87.57%)**, branch coverage **86/99 (86.87%)**, and line coverage **138/153 (90.20%)**. The 85% instruction gate passed. [Coverage artifact #18447574900](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53256653827/artifacts/18447574900).

The 30-second k6 task-intake workload used 10 virtual users and completed **72,819 HTTP requests at 2,426.86 requests/s**. Mean latency was **4.00 ms**, median **3.16 ms**, and p95 **8.71 ms**. HTTP failures were **0/72,819** and checks passed **72,819/72,819 (100%)**; both configured k6 thresholds passed. GHCR login and push succeeded. The exact image manifest digest is **sha256:97f5b696187e6c8af95e09dccef2e3b873ca1048c149e41bfd2d32809b02c195**.

**Evidence boundary:** CI #167 verifies the exact main commit 07e6d697. k6 measures task-intake HTTP behavior, not completed assignment throughput or failover capacity. The most recent separately cited assignment benchmark is #29 on an earlier implementation commit; this run does not claim a new assignment benchmark. The current test suite exercises Redis lease expiry/takeover using independent clients, but hard worker process kill/restart recovery, the Kafka broker acknowledgement/database-commit crash window, and downstream side-effect idempotency remain release blockers. Live Twilio webhook authentication and TaskRouter reconciliation require genuine account configuration and remain unverified. No `v1.0.0` release is published.

## Latest verification — CI #171 (2027-01-02)

GitHub Actions CI #171 completed successfully for main commit `f968a0854701da57a95ba7f1ab8d908ce3d0280a`. The Maven suite ran **71 tests: 0 failures, 0 errors, 0 skipped**. JaCoCo measured instruction coverage **1,099/1,255 (87.57%)**, branch coverage **86/99 (86.87%)**, and line coverage **138/153 (90.20%)**; the 85% instruction gate passed. [Coverage artifact](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53274986527).

The 30-second k6 task-intake workload used 10 virtual users and completed **43,907 HTTP requests at 1,463.35 requests/s**. Mean latency was **6.68 ms**, median **5.72 ms**, and p95 **13.47 ms**. HTTP failures were **0/43,907** and checks passed **43,907/43,907 (100%)**. GHCR publication succeeded; the pushed image digest was **sha256:5c477aab3c30c688bab5fd0a8741ed4e8a963382368421aac4a8acb8c512c2f2**.

**Evidence boundary:** this workflow verifies the commit above, not this subsequent documentation update. The k6 result measures task-intake HTTP behavior, not completed assignment throughput or failover capacity. The concurrent inbox redelivery test is included in the 71-test suite. Hard worker process kill/restart recovery, Kafka broker acknowledgement/database-commit crash-window behavior, and downstream side-effect idempotency remain release blockers. Live Twilio webhook authentication and TaskRouter reconciliation require genuine account configuration and remain unverified. No `v1.0.0` release is published.


## Latest verified CI #172 — 2027-01-02

[CI #172](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53281670436) verified the exact current `main` commit [d152ab36](https://github.com/sajuu730/contact-center-routing-engine/commit/d152ab36b4bf9b0ef7c5ee05258682f2e4ceab26). The complete verify job log reports **71 tests run, zero failures, zero errors and zero skipped tests**. The PostgreSQL consumer inbox integration suite ran **5 tests**, the Redis lease integration suite ran **3 tests**, and all passed. JaCoCo measured instruction coverage **1,099/1,255 (87.57%)**, branch coverage **86/99 (86.87%)**, and line coverage **138/153 (90.20%)**; the 85% instruction gate passed. [Coverage artifact](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53281670436).

The 30-second k6 task-intake workload used 10 virtual users and completed **90,111 HTTP requests at 3,003.50 requests/s**. Mean latency was **3.21 ms**, median **2.49 ms**, and p95 **7.08 ms**. HTTP failures were **0/90,111** and checks passed **90,111/90,111 (100%)**; both configured thresholds passed. GHCR login, image push and logout succeeded. The published manifest digest was **sha256:9be8c97d40f974f6eee6c39410f2db6639ac9408cf6f17b7b6f79bf26ea973e9**.

**Evidence boundary:** this CI verifies commit d152ab36 and the tested application source at that commit. k6 measures task-intake HTTP behavior, not completed assignment throughput or failover capacity. The concurrent inbox redelivery test is included in the 71-test suite, but the inbox remains a durable receipt ledger rather than exactly-once external side-effect delivery. Hard worker process kill/restart recovery, Kafka broker acknowledgement/database-commit crash-window fault injection, and downstream side-effect idempotency remain release blockers. Live Twilio webhook authentication and TaskRouter reconciliation require genuine account configuration and remain unverified. No `v1.0.0` release is published.


## Latest verified CI #173 — 2027-01-02

[CI #173](https://github.com/sajuu730/contact-center-routing-engine/actions/runs/53287391121) verified the exact current main commit [6c610129](https://github.com/sajuu730/contact-center-routing-engine/commit/6c6101299b14f78fe95992a59aee32c2c892e1e8). The complete verify job log reports **71 tests run, zero failures, zero errors and zero skipped tests**. The PostgreSQL consumer inbox integration suite ran **5 tests**, the Redis lease integration suite ran **3 tests**, and both passed. JaCoCo measured instruction coverage **1,099/1,255 (87.57%)**, branch coverage **86/99 (86.87%)**, and line coverage **138/153 (90.20%)**; the 85% instruction gate passed.

The 30-second k6 task-intake workload used 10 virtual users and completed **87,130 HTTP requests at 2,904.01 requests/s**. Mean latency was **3.34 ms**, median **2.61 ms**, and p95 **7.60 ms**. HTTP failures were **0/87,130** and checks passed **87,130/87,130 (100%)**; both configured thresholds passed. GHCR login, image push and logout succeeded. The published image manifest digest was **sha256:0e856365d94992c1e0f22455e5b9bf318b92634629818d3eea087fdfc63c33ba**.

**Evidence boundary:** this CI verifies commit 6c610129 and the tested application source at that commit. k6 measures task-intake HTTP behavior, not completed assignment throughput or failover capacity. The concurrent inbox redelivery test is included in the 71-test suite, but the inbox remains a durable receipt ledger rather than exactly-once external side-effect delivery. Hard worker process kill/restart recovery, Kafka broker acknowledgement/database-commit crash-window fault injection, and downstream side-effect idempotency remain release blockers. Live Twilio webhook authentication and TaskRouter reconciliation require genuine account configuration and remain unverified. No `v1.0.0` release is published.
