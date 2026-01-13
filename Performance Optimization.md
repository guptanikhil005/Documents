Nice — I’ll answer each item with a systems-design perspective, giving practical techniques, trade-offs, and concrete examples you can use when designing or reviewing real systems.

# 1. How do you identify performance bottlenecks?

**Goal:** Find the parts of the system that limit end-to-end performance so you can optimize effectively.

**Key signals to collect**

* Client-facing metrics: latency (p50/p95/p99), error rates, throughput (requests/sec), timeouts.
* System metrics: CPU, memory, disk I/O, network I/O, socket counts, file descriptors.
* Application traces: distributed tracing (span durations, service dependency graph).
* DB metrics: slow queries, locks, connection pool usage, read/write latencies.
* Infra metrics: load balancer queue length, container/VM resource pressure, GC pause times.
* Business metrics: rate of concurrent users, request mix, payload sizes.

**Tools & approaches**

* **Observability stack:** Prometheus/Grafana for metrics, Jaeger/Zipkin/OpenTelemetry for traces, ELK/Opensearch for logs.
* **APM:** New Relic / Datadog / Dynatrace for correlated traces, slow SQL detection, code-level hotspots.
* **Load testing:** Synthetic tests (k6, JMeter) to reproduce bottlenecks and find breaking points.
* **Profiling:** CPU/profiler (async-profiler, perf) and memory heap analyzers to find hot functions and allocations.
* **Flame graphs & allocation traces:** Visualize where time and memory are spent.
* **Database EXPLAIN / query plan analysis:** See why queries are slow (full table scans, missing indexes).
* **Dependency-level experiments:** Disable caches or throttle components to test impact (chaos engineering).

**Practical diagnostic flow**

1. Measure: collect baseline p50/p95/p99 and throughput.
2. Trace: find slow traces and the services/spans that dominate time.
3. Drill: instrument the suspicious service, profile CPU/memory, inspect DB queries for those traces.
4. Hypothesize: identify probable causes: DB, network serialization, GC, I/O.
5. Validate: run targeted load tests and micro-benchmarks to confirm.
6. Fix & iterate: implement change → retest → measure.

**Design guidance**

* Prioritize fixes that affect p95/p99 (user perception) rather than p50 only.
* Focus on high-volume code paths (hot paths) first.
* Use canary rollouts for risky changes.

# 2. Explain lazy loading vs eager loading

**Definition**

* **Eager loading:** fetch all required related data upfront (single larger query or a set of joins) when the parent is loaded.
* **Lazy loading:** fetch related data on demand the first time it’s accessed (additional separate queries).

**System-design tradeoffs**

* **Eager loading**

  * Pros: avoids many round trips (prevents N+1), predictable number of queries, better for read-heavy flows where you need related data.
  * Cons: may fetch unnecessary data (wasted bandwidth/CPU), heavier query complexity, potential for large payloads causing memory pressure.
  * Usage: list pages where you always need related objects (e.g., product + main image + price).
* **Lazy loading**

  * Pros: fetch only what you need, smaller initial load, lower latency for operations that don’t need related data.
  * Cons: risk of N+1 queries if many parents iterate and fetch children individually, harder to reason about query count.
  * Usage: admin screens or rare fields, background tasks, or when data access is unpredictable.

**Design patterns & mitigations**

* **Selective prefetching / explicit eager:** API or ORM options like `JOIN FETCH`/`prefetch_related` allow explicit control per use case.
* **Projections / DTOs / GraphQL:** return only specific fields needed by the client.
* **Batch fetchers:** use batched queries for lazy requests (fetch children for many parents in single query).
* **Cache frequently needed aggregates:** reduce cost of repeated loads.
* **Use read models:** CQRS to provide denormalized views optimized for specific read patterns.

**Example**

* Listing 100 orders each with a customer: eager-load customer to avoid 100 additional queries (or use a single join). If customers are rarely examined, lazy load on demand.

# 3. What is database query optimization?

**Goal:** Reduce latency and resource usage of DB operations while preserving correctness and scalability.

**Techniques**

* **Indexes**

  * Single column, composite, covering indexes. Ensure queries use indexes (check `EXPLAIN`).
  * Tradeoff: faster reads, slower writes and extra storage.
* **Query rewriting**

  * Avoid `SELECT *`, prefer projections.
  * Replace subqueries with joins or use window functions appropriately.
  * Remove unnecessary sorts or groupings.
* **Schema design**

  * Normalize to avoid update anomalies; denormalize (materialized views) for read performance when necessary.
  * Choose correct data types, avoid overwide rows.
* **Partitioning & sharding**

  * Horizontal partitioning/partition pruning reduces scanned rows for large tables.
  * Sharding for write scalability; careful routing by shard key.
* **Caching**

  * Query results or object caches (Redis, Memcached) with invalidation strategy.
  * Use materialized views for expensive aggregations; refresh strategies (incremental/on write).
* **Execution plan analysis**

  * Use `EXPLAIN`/`EXPLAIN ANALYZE`, analyze long-running plans, missing index scans, temp table usage.
* **Connection & concurrency controls**

  * Tune connection pool; avoid long transactions which block vacuum/compaction.
* **Batching & bulk operations**

  * Use bulk inserts/updates to reduce transactional overhead.
* **Read replicas**

  * Offload read traffic, but deal with replication lag for strong-consistency needs.
* **Database tuning**

  * Adjust memory allocations (buffer pool/innoDB buffer), work_mem, effective_cache_size, checkpoint frequency.

**When to choose what**

* Hot read path → indexing + caches + read replicas.
* Heavy write path → denormalization, sharding, and asynchronous processing.
* Large analytical queries → columnar store / OLAP (ClickHouse, Redshift) or materialized snapshots.

# 4. How do you optimize API response times?

**Measure first**

* p50/p95/p99 latencies, request size, serialization time, backend dependency times from traces.

**Client-side optimizations**

* Request compression (gzip, brotli).
* Reduce payloads (fields selection, pagination, binary formats like protobuf).
* Client caching and validation (ETags, If-Modified-Since).
* Use HTTP/2 or HTTP/3 for multiplexing & latency improvements.

**Server-side optimizations**

* **Edge caching / CDN:** cache static or semi-static responses at CDN (including API edge cache for public read APIs).
* **Application caching:** in-memory caches (Redis, local LRU) for frequently used or computed results.
* **Asynchronous processing:** return early (202 Accepted) and complete work in background for long-running tasks.
* **Avoid blocking I/O:** use async frameworks (Netty, Node.js, asyncio, reactive Spring) for high concurrency.
* **Connection pooling:** DB and downstream connection pools reduce connection setup latency.
* **Efficient serialization:** use binary formats (protobuf/MessagePack) when payload heavy; minimize JSON nesting.
* **Horizontal scaling & autoscaling:** scale stateless app servers behind LB, with graceful scaling strategies.
* **Circuit breakers & timeouts:** fail fast on slow dependencies to protect tail latency.
* **Optimized database access:** prepared statements, batched queries, optimized indexes.
* **Pre-computation & denormalization:** cached computed fields or read models for expensive joins.
* **Request coalescing:** combine duplicate requests into one to reduce backend load.
* **Keep cold starts low:** warm containers or use provisioned concurrency for serverless.

**Operational practices**

* Use tracing to identify slow external calls.
* Roll out perf changes via canary; monitor p99.
* SLOs and budgets: e.g., keep p99 < X ms; prioritize fixes for SLO breaches.

# 5. Explain batching and bulk operations

**Definitions**

* **Batching:** grouping multiple small operations at runtime into a single request/operation to reduce per-op overhead (e.g., group 100 writes and send in one network call).
* **Bulk operations:** DB/queue/storage features that accept multiple items at once (e.g., `INSERT ... VALUES (...), (...)` or Kafka `produce` batch).

**Why they matter**

* Reduce round trips, reduce protocol overhead, improve throughput and lower CPU per item.
* Amortize transaction and lock costs.
* Improves disk and network utilization.

**Design considerations**

* **Latency vs throughput tradeoff:** batching increases throughput but may increase tail latency due to waiting to fill batch. Solve with dual thresholds (time or size limits).
* **Batch sizing:** choose based on payload size, latency constraints, memory limits; dynamic batching adaptive to traffic.
* **Idempotency:** ensure retries don’t duplicate work. Use idempotent keys or de-duplication.
* **Failure handling:** partial failures inside batches — use atomic bulk ops if available, or provide per-item error reporting.
* **Ordering:** batching may reorder operations; account for strict ordering requirements.
* **Backpressure:** batchers should apply backpressure or shed load when downstream is slow.
* **Concurrency:** parallelize batch processing across partitions/keys to increase throughput.

**Examples**

* Database: bulk insert via multi-row `INSERT` or DB-specific bulk APIs.
* Message brokers: produce messages in batches (Kafka does this).
* Remote APIs: combine multiple user checks into a single bulk endpoint.
* Batching windows: flush every N items or every T ms (whichever comes first).

# 6. What is the N+1 query problem?

**Explanation**

* Occurs when code fetches N parent rows, then for each parent triggers an additional query to fetch related children → 1 (initial) + N (per parent) queries, which is inefficient.

**Example**

* `SELECT * FROM orders LIMIT 100` (1 query)
  For each order: `SELECT * FROM order_items WHERE order_id = ?` (100 queries) → total 101 queries.

**Why it’s bad**

* High DB round trips, high latency, poor CPU and network utilization, quickly becomes catastrophic at scale.

**Detection**

* Observe DB query counts in traces or logs.
* Look for patterns where service time grows linearly with N.
* Profilers or ORM logging often reveal repeated queries.

**Fixes**

* **Eager fetch / JOIN:** `SELECT o.*, oi.* FROM orders o LEFT JOIN order_items oi WHERE o.id IN (...)` and map rows appropriately.
* **IN / batch fetch:** `SELECT * FROM order_items WHERE order_id IN (list of ids)` then map to parents.
* **ORM prefetch options:** e.g., `select_related`, `prefetch_related`, `JOIN FETCH`.
* **GraphQL DataLoader pattern:** batch and cache per-request loads.
* **Cache children per parent key** when acceptable.

**Design caveats**

* JOINs can produce row explosion (many child rows per parent) — use streaming or projection to avoid huge memory usage.
* For very large N, do paginated fetches and still batch children per page.

# 7. How do you optimize memory usage?

**At system design level**

* **Right-size data models:** choose compact representations (avoid wide objects), use primitive types rather than heavy objects when possible.
* **Streaming & pagination:** process large datasets as streams to avoid loading entire datasets in memory.
* **Use efficient data structures:** e.g., arrays vs linked lists, try memory-efficient collections (primitive collections).
* **Object pooling / reuse:** reuse buffers and expensive objects to reduce GC churn.
* **Avoid unnecessary copies / serialization overhead:** use zero-copy where possible (memory-mapped files, streaming decompression).
* **Control concurrency:** limit the number of concurrent workers to bound memory usage.
* **Backpressure:** in message processing, apply backpressure when downstream can't keep up to avoid unbounded queue growth.
* **Compression for in-memory caches:** use compressed caches if CPU tradeoff is acceptable.
* **Memory quotas for containers:** set limits and request values in Kubernetes to avoid noisy neighbors; use oom-killer metrics to tune.
* **GC tuning & selection:** tune JVM GC (G1, Shenandoah) or choose languages with predictable memory (Rust, Go) for tight memory constraints.
* **Eviction policies in caches:** LRU, LFU with bounded size to avoid memory blow-up.
* **Profiling and leak detection:** heap dumps, memory profilers, detect leaked listeners, static collections.

**Application-level practices**

* Avoid retaining references longer than needed (close streams, remove listeners).
* Use streaming parsers (SAX, Jackson streaming).
* Use pagination for APIs and lazy-loading for large nested objects.

# 8. Explain connection pooling benefits

**What it is**

* A pool maintains a set of open connections (DB, HTTP, gRPC, etc.) that are reused for requests rather than opening/closing for each request.

**Benefits**

* **Lower latency:** avoid expensive TCP/TLS handshake and DB auth for each request.
* **Resource control:** bound number of concurrent connections to a shared resource (prevents DB overload).
* **Throughput improvement:** reusing connections reduces per-request overhead and increases effective throughput.
* **Better resource utilization:** amortize per-connection memory and OS resources.
* **Configuration flexibility:** tune pool size, max wait time, eviction policy.

**Design considerations**

* **Pool sizing:** depends on DB capacity, app concurrency, CPU. Oversized pools can overload DB; undersized pools cause request queuing and high latency.
* **Timeouts:** set reasonable max wait times and fail fast policies.
* **Health checks:** validate connections before use to avoid using stale/broken connections.
* **Transaction scope:** ensure connections are returned even in error paths (use try/finally or language constructs).
* **Per-tenant / per-service pools:** consider separate pools by tenant or workload to avoid cross-noise.
* **Pooling at multiple layers:** avoid over-pooling (e.g., too many app servers each with large DB pools saturates DB). Coordinate global concurrency.

**Monitoring**

* Active vs idle connections, wait times, pool exhaustion events; use metrics to adjust.

# 9. What is the difference between latency and throughput?

**Definitions**

* **Latency:** time taken to complete a single operation (end-to-end response time). Often measured at p50/p95/p99.
* **Throughput:** number of operations completed per unit time (requests/sec, msgs/sec).

**Tradeoffs**

* Systems tuned for high throughput sometimes increase individual request latency (batching, windowing).
* Systems optimized for low latency may reduce throughput because of less batching or less parallelism.
* Resources (CPU, disk, network) and concurrency strategy determine both.

**Design implications**

* **SLO choice:** define whether you target low latency or high throughput based on user needs (interactive UI needs low latency; analytics often needs high throughput).
* **Autoscaling decisions:** scale horizontally when throughput grows; optimize code/caches for latency improvement.
* **Queuing latency:** queuing increases end-to-end latency even if throughput remains high.
* **Backpressure:** control throughput to protect latency guarantees by rejecting/shedding load when overloaded.

**Example**

* A bulk inserter that batches 1000 records may have high throughput (thousands/sec) but an individual write could be delayed (higher latency). A real-time API may accept lower throughput to keep latency sub-100ms.

# 10. How do you optimize for mobile clients?

**Constraints of mobile**

* Unreliable networks (high latency, variable bandwidth).
* Battery and CPU constraints.
* Data cost for users.
* Intermittent connectivity and app background restrictions.

**Design principles**

* **Minimize payloads:** compress, use concise formats (protobuf), strip unnecessary fields. Support field selection (partial responses).
* **Efficient caching & offline:** use local caches, SQLite, or persistence layers; support cache validation (ETags) and offline mode.
* **Adaptive behavior:** detect network quality (RTT, bandwidth) and adjust payload size or image resolution.
* **Delta sync & sync protocols:** send only diffs (patches) rather than full objects. Use sync tokens or change sequences.
* **Background sync & batching:** coalesce background network activity and schedule during good connectivity or charging.
* **Retries & exponential backoff:** be network friendly with backoff and jitter to avoid synchronized storms.
* **Push vs pull:** use push (APNs/FCM) for timely small notifications and avoid constant polling.
* **Graceful degradation:** low-bandwidth mode, progressively enhance features.
* **Prioritize perceived performance:** show cached/stale content quickly, then update in background.
* **Connection types:** support HTTP/2 or QUIC for better mobile performance; consider persistent connections to reduce handshake overhead.
* **Security and privacy:** minimize authentication overhead (use tokens), rotate tokens securely, and limit sensitive data stored on device.
* **Testing across networks:** test on 2G/3G/4G/5G and spotty Wi-Fi. Use network throttling in dev.

**API design suggestions**

* Provide separate endpoints for mobile-friendly payloads, e.g., `/v1/resource?mobile=true&fields=id,name,small_image`.
* Use pagination and lazy loading for lists; prefetch only a few items.
* Support resumable uploads/downloads for large media via chunked APIs.
* Provide server-driven UI configuration to change behavior without client updates.

**Example flow**

* App launches → show cached UI immediately → fire background refresh (with conditional GET) → on poor network, fetch only critical resources and defer non-essential sync until Wi-Fi or charging.

---

If you want, I can:

* Convert these into an architecture checklist for reviews.
* Produce a one-page cheat sheet with actionable rules (e.g., "When to denormalize", "When to add a cache", "Batching defaults").
* Walk through a concrete case (e.g., an orders service experiencing p99 spikes) and produce a prioritized remediation plan.

Which follow-up would you like?
