# Spring Boot In-Memory Stream Broker Skeleton

This is a **Phase 1** starter for a Kafka-like, in-memory event streaming platform built with **Java + Spring Boot**.

It includes:
- topic creation and deletion
- configurable partition count per topic
- single-event publish
- batch publish
- key-based partition routing
- in-memory segmented append-only log
- consumer groups with simple round-robin assignment
- fetch from earliest/latest/committed/absolute offset
- durable committed offsets using JDBC + file-backed H2
- retention by time and topic size
- basic backpressure hooks
- Actuator + Micrometer metrics hooks

## Project layout

```text
src/main/java/com/example/streambroker
├── api
├── config
├── core
├── exception
├── group
├── metrics
├── offset
├── retention
└── service
```

## Requirements

- Java 17+
- Maven 3.6+

## Run

```bash
mvn spring-boot:run
```

## Useful endpoints

Create topic:

```bash
curl -X POST http://localhost:8080/v1/topics           -H 'Content-Type: application/json'           -d '{
    "name": "orders",
    "partitionCount": 4,
    "retentionMs": 3600000,
    "retentionBytes": 536870912,
    "segmentBytes": 1048576
  }'
```

Publish:

```bash
curl -X POST http://localhost:8080/v1/events/publish           -H 'Content-Type: application/json'           -d '{
    "topic": "orders",
    "key": "user-42",
    "payload": "SGVsbG8=",
    "headers": {"type": "created"}
  }'
```

Join group:

```bash
curl -X POST http://localhost:8080/v1/groups/join           -H 'Content-Type: application/json'           -d '{
    "groupId": "billing-workers",
    "consumerId": "consumer-a",
    "topics": ["orders"],
    "sessionTimeoutMs": 15000,
    "autoCommit": false
  }'
```

Fetch from committed:

```bash
curl -X POST http://localhost:8080/v1/consume/fetch           -H 'Content-Type: application/json'           -d '{
    "groupId": "billing-workers",
    "consumerId": "consumer-a",
    "topic": "orders",
    "partition": 0,
    "startType": "COMMITTED",
    "maxRecords": 100,
    "maxBytes": 1048576
  }'
```

Commit:

```bash
curl -X POST http://localhost:8080/v1/consume/commit           -H 'Content-Type: application/json'           -d '{
    "groupId": "billing-workers",
    "consumerId": "consumer-a",
    "topic": "orders",
    "partition": 0,
    "offset": 10,
    "metadata": "processed"
  }'
```

Lag:

```bash
curl http://localhost:8080/v1/groups/billing-workers/lag
```

Actuator:

```bash
curl http://localhost:8080/actuator/health
curl http://localhost:8080/actuator/metrics
curl http://localhost:8080/actuator/prometheus
```

## Notes

- Event payloads live in memory.
- Committed offsets are persisted to a local H2 database so consumer restart can resume from last commit.
- Partition ordering is maintained within each partition.
- This is intentionally **single-node**. Replication and leader failover are Phase 2.
