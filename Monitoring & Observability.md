Monitoring & Observability - Comprehensive Guide

## 1. **Monitoring vs. Logging vs. Tracing**

**Monitoring** (Metrics)
- Aggregated numerical data over time (CPU, memory, request rate, error rate)
- Answers: "Is something wrong?" and "What is the system state?"
- Examples: Response time averages, throughput, error counts
- Tools: Prometheus, Grafana, CloudWatch

**Logging** (Events)
- Discrete events with contextual information
- Answers: "What happened?" and "Why did it happen?"
- Examples: Error messages, user actions, state changes
- Tools: ELK Stack, Splunk, Loki

**Tracing** (Requests)
- Follows a single request across multiple services
- Answers: "Where is time being spent?" and "What's the request path?"
- Examples: End-to-end latency breakdown, service dependency visualization
- Tools: Jaeger, Zipkin, OpenTelemetry

**Key Difference**: Metrics show aggregated trends, logs show individual events, traces show request flows across services.

---

## 2. **Implementing Distributed Tracing**

**Core Concepts:**
- **Trace**: Complete journey of a request
- **Span**: Single operation within a trace
- **Context Propagation**: Passing trace information between services

**Implementation Steps:**

```python
# Using OpenTelemetry (Python example)
from opentelemetry import trace
from opentelemetry.sdk.trace import TracerProvider
from opentelemetry.sdk.trace.export import BatchSpanProcessor
from opentelemetry.exporter.jaeger.thrift import JaegerExporter
from opentelemetry.instrumentation.requests import RequestsInstrumentor

# Initialize tracer
trace.set_tracer_provider(TracerProvider())
tracer = trace.get_tracer(__name__)

# Configure exporter
jaeger_exporter = JaegerExporter(
    agent_host_name="localhost",
    agent_port=6831,
)
trace.get_tracer_provider().add_span_processor(
    BatchSpanProcessor(jaeger_exporter)
)

# Auto-instrument HTTP requests
RequestsInstrumentor().instrument()

# Manual instrumentation
@app.route('/api/order')
def create_order():
    with tracer.start_as_current_span("create_order") as span:
        span.set_attribute("order.id", order_id)
        span.set_attribute("user.id", user_id)
        
        # Call another service
        with tracer.start_as_current_span("inventory_check"):
            check_inventory(order_id)
        
        # Add events
        span.add_event("Order validated")
        
        return {"status": "success"}
```

**Context Propagation (HTTP Headers)**:
```python
# Service A - Inject trace context
import requests
from opentelemetry.propagate import inject

headers = {}
inject(headers)  # Adds traceparent, tracestate headers
response = requests.get('http://service-b/api', headers=headers)

# Service B - Extract trace context
from opentelemetry.propagate import extract

@app.before_request
def before_request():
    context = extract(request.headers)
    # Continue trace with extracted context
```

---

## 3. **Important Microservices Metrics**

**Service-Level Metrics:**
- **Request Rate**: Requests per second
- **Error Rate**: 4xx/5xx responses per second
- **Latency**: P50, P95, P99 response times
- **Saturation**: CPU, memory, disk usage

**Business Metrics:**
- **Throughput**: Orders/transactions per minute
- **Conversion Rate**: Successful operations / total attempts
- **Active Users**: Current concurrent users

**Infrastructure Metrics:**
- **Container Health**: Restart count, memory limits
- **Network**: Bandwidth, packet loss, connection pool utilization
- **Database**: Query latency, connection pool usage, deadlocks

**Dependency Metrics:**
- **Circuit Breaker State**: Open/closed/half-open
- **External API Latency**: Third-party service response times
- **Message Queue Depth**: Pending messages

---

## 4. **SLA, SLO, and SLI**

**SLI (Service Level Indicator)**
- Quantitative measure of service quality
- Examples: 
  - Request latency < 200ms
  - Availability: % of successful requests
  - Error rate < 0.1%

**SLO (Service Level Objective)**
- Target value or range for an SLI
- Internal promise to users
- Examples:
  - 99.9% of requests complete in < 200ms
  - 99.95% availability over 30 days
  - Error rate < 0.01% per day

**SLA (Service Level Agreement)**
- Business contract with consequences
- External promise with penalties
- Examples:
  - 99.9% uptime or customer receives credit
  - < 500ms response time or discount applied

**Relationship Example:**
```
SLI: Request success rate = (successful requests / total requests)
SLO: 99.95% success rate over 30 days (internal target)
SLA: 99.9% success rate or 10% refund (customer contract)
```

**Error Budget:**
- Allowed downtime = 100% - SLO
- For 99.9% SLO: 43.8 minutes downtime/month allowed
- Used to balance feature velocity vs. reliability

---

## 5. **Setting Up Alerting for Production**

**Alert Design Principles:**
- Alert on **symptoms**, not causes
- Every alert must be **actionable**
- Avoid alert fatigue with proper thresholds

**Implementation Example (Prometheus + Alertmanager):**

```yaml
# prometheus_rules.yml
groups:
  - name: service_alerts
    interval: 30s
    rules:
      # High error rate
      - alert: HighErrorRate
        expr: |
          rate(http_requests_total{status=~"5.."}[5m]) / 
          rate(http_requests_total[5m]) > 0.05
        for: 5m
        labels:
          severity: critical
        annotations:
          summary: "High error rate on {{ $labels.service }}"
          description: "Error rate is {{ $value | humanizePercentage }}"
      
      # High latency
      - alert: HighLatency
        expr: |
          histogram_quantile(0.95, 
            rate(http_request_duration_seconds_bucket[5m])
          ) > 1.0
        for: 10m
        labels:
          severity: warning
        annotations:
          summary: "High P95 latency"
      
      # Service down
      - alert: ServiceDown
        expr: up{job="my-service"} == 0
        for: 2m
        labels:
          severity: critical
        annotations:
          summary: "Service {{ $labels.instance }} is down"
```

**Alerting Tiers:**
```
P0 (Critical): Page on-call immediately
- Complete service outage
- Data loss risk
- Security breach

P1 (High): Notify within 15 minutes
- Degraded performance affecting SLO
- High error rates
- Failed deployments

P2 (Medium): Business hours notification
- Resource utilization warnings
- Non-critical failures

P3 (Low): Daily summary
- Informational alerts
- Capacity planning warnings
```

---

## 6. **Correlation ID**

**Purpose:**
- Tracks a single request across multiple services
- Enables log aggregation and troubleshooting
- Links distributed traces

**Implementation:**

```python
# API Gateway - Generate correlation ID
import uuid
from flask import request, g

@app.before_request
def before_request():
    g.correlation_id = request.headers.get(
        'X-Correlation-ID', 
        str(uuid.uuid4())
    )

# Middleware to propagate
@app.after_request
def after_request(response):
    response.headers['X-Correlation-ID'] = g.correlation_id
    return response

# Include in all downstream requests
def call_service(url):
    headers = {'X-Correlation-ID': g.correlation_id}
    return requests.get(url, headers=headers)

# Structured logging
import logging
logger = logging.getLogger(__name__)

def process_order(order_id):
    logger.info(
        "Processing order",
        extra={
            'correlation_id': g.correlation_id,
            'order_id': order_id
        }
    )
```

**Benefits:**
- Query logs across services: `correlation_id:"abc-123"`
- Debug complex flows
- Track user journeys
- Performance analysis

---

## 7. **Debugging Distributed Systems**

**Step-by-Step Approach:**

**1. Identify the Symptom**
```bash
# Check metrics dashboards
- High error rate? Which service?
- High latency? Which endpoint?
- Service down? Which instances?
```

**2. Correlate with Timeline**
```bash
# What changed?
- Recent deployments
- Infrastructure changes
- Traffic spikes
- Dependency updates
```

**3. Use Distributed Tracing**
```bash
# Find slow spans
- Which service is bottleneck?
- Network delays?
- Database queries?
```

**4. Examine Logs**
```bash
# Query by correlation ID
correlation_id:"xyz-789" AND level:ERROR

# Check error patterns
service:payment AND status:500 | stats count by error_message
```

**5. Check Dependencies**
```bash
# External services healthy?
- API rate limits hit?
- Database connection pool exhausted?
- Circuit breakers open?
```

**Debugging Tools:**
- **Distributed grep**: `kubectl logs -l app=myservice | grep ERROR`
- **Service mesh**: Istio/Linkerd for traffic visualization
- **Chaos engineering**: Intentional failure injection to test resilience

**Common Patterns to Investigate:**
- Cascading failures
- Retry storms
- Resource exhaustion
- Network partitions
- Clock skew issues

---

## 8. **Four Golden Signals**

Originated from Google's SRE book:

**1. Latency**
- Time to serve a request
- Distinguish success vs. error latency
- **Metrics**: P50, P95, P99 response times
- **Why**: User experience directly impacted

**2. Traffic**
- Demand on your system
- **Metrics**: Requests per second, transactions/min
- **Why**: Capacity planning, understanding load patterns

**3. Errors**
- Rate of failed requests
- **Metrics**: 
  - Explicit: HTTP 500s, exceptions
  - Implicit: HTTP 200 with wrong content
- **Why**: Indicates reliability problems

**4. Saturation**
- How "full" your service is
- **Metrics**: CPU %, memory %, disk I/O, queue depth
- **Why**: Predicts degradation before failure

**Monitoring Example:**
```yaml
# Prometheus queries
# Latency
histogram_quantile(0.95, rate(http_duration_seconds_bucket[5m]))

# Traffic
sum(rate(http_requests_total[5m]))

# Errors
sum(rate(http_requests_total{status=~"5.."}[5m])) / 
sum(rate(http_requests_total[5m]))

# Saturation
avg(container_memory_usage_bytes / container_memory_limit_bytes)
```

---

## 9. **APM Tools**

**Commercial Solutions:**

**New Relic**
- Full-stack observability
- Automatic instrumentation
- Business transaction tracking
- Best for: Enterprise environments

**Datadog**
- Infrastructure + APM + logs
- Strong AWS/Azure integration
- Machine learning anomaly detection
- Best for: Cloud-native applications

**Dynatrace**
- AI-powered root cause analysis
- Auto-discovery of dependencies
- Deep code-level insights
- Best for: Complex enterprise systems

**Open Source Solutions:**

**Elastic APM**
- Part of ELK stack
- Language agents available
- Deep Elasticsearch integration
- Best for: Existing ELK users

**Jaeger + Prometheus + Grafana**
- Distributed tracing (Jaeger)
- Metrics (Prometheus)
- Visualization (Grafana)
- Best for: Kubernetes environments

**Selection Criteria:**
- Language support
- Integration with existing tools
- Cost structure
- Learning curve
- Data retention requirements

---

## 10. **Health Checks in Microservices**

**Types of Health Checks:**

**1. Liveness Probe**
- "Is the application running?"
- Restart if fails
- Detects deadlocks, infinite loops

**2. Readiness Probe**
- "Can the application serve traffic?"
- Remove from load balancer if fails
- Checks dependencies ready

**3. Startup Probe**
- "Has the application finished starting?"
- Delays other probes
- For slow-starting applications

**Implementation Examples:**

```python
# Flask application
from flask import Flask, jsonify
import psycopg2

app = Flask(__name__)

@app.route('/health/live')
def liveness():
    """Simple check - process is alive"""
    return jsonify({"status": "ok"}), 200

@app.route('/health/ready')
def readiness():
    """Check dependencies"""
    checks = {
        "database": check_database(),
        "cache": check_redis(),
        "external_api": check_external_service()
    }
    
    all_healthy = all(checks.values())
    status_code = 200 if all_healthy else 503
    
    return jsonify({
        "status": "ready" if all_healthy else "not_ready",
        "checks": checks
    }), status_code

def check_database():
    try:
        conn = psycopg2.connect(DB_URL, connect_timeout=3)
        conn.close()
        return True
    except:
        return False

def check_redis():
    try:
        redis_client.ping()
        return True
    except:
        return False
```

**Kubernetes Configuration:**

```yaml
apiVersion: v1
kind: Pod
metadata:
  name: myapp
spec:
  containers:
  - name: myapp
    image: myapp:1.0
    
    livenessProbe:
      httpGet:
        path: /health/live
        port: 8080
      initialDelaySeconds: 30
      periodSeconds: 10
      timeoutSeconds: 5
      failureThreshold: 3
    
    readinessProbe:
      httpGet:
        path: /health/ready
        port: 8080
      initialDelaySeconds: 10
      periodSeconds: 5
      timeoutSeconds: 3
      failureThreshold: 2
    
    startupProbe:
      httpGet:
        path: /health/live
        port: 8080
      initialDelaySeconds: 0
      periodSeconds: 10
      failureThreshold: 30  # 5 minutes max startup time
```

**Best Practices:**
- Keep health checks **fast** (< 1 second)
- Don't cascade health checks between services
- Include version info in response
- Monitor health check metrics themselves
- Use different endpoints for different probe types
- Cache dependency checks to avoid overload

---

This comprehensive guide covers the essential monitoring and observability concepts for microservices. The key is combining metrics, logs, and traces with proper alerting to maintain reliable, observable systems.