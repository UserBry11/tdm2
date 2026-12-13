# TDM2 — Event-Driven Test Data Platform

[![CI Status](https://github.com)](https://github.com)
[![Quality Gate](https://sonarcloud.io)](https://sonarcloud.io)
[![Coverage](https://sonarcloud.io)](https://sonarcloud.io)

A **Java 21** and **Spring Boot** microservice for generating synthetic banking test data, masking PII, subsetting relational records, streaming events through **Apache Kafka (KRaft & Kafka Streams)**, caching reads with **Redis**, and exporting metrics to **Prometheus & Grafana**.

## System Architecture

```text
REST Client ---> DatasetController ---> DatasetService
                                           |    |    |
                    +----------------------+    |    +-----------------------+
                    v                           v                            v
              [Redis Cache]               [PostgreSQL]           [@TransactionalEventListener]
             (897ms -> 9ms)                (tdm2_db)                    (AFTER_COMMIT)
                                                                             |
                                                                             v
                                                                   DatasetEventProducer
                                                                             |
                                                                             v
                                                              Apache Kafka (KRaft Mode)
                                                            Topic: tdm.dataset.events (3p)
                                                                   /                 \
                                                                  v                   v
                                                     DatasetAuditConsumer    DatasetStreamsTopology
                                                      (tdm2-audit-group)     (KStream -> RocksDB)
                                                                                      |
                                                                                      v
                                                                           Topic: tdm.dataset.metrics

Telemetry: /actuator/health & /actuator/prometheus ---> Prometheus (5s scrape) ---> Grafana
```

## Core Features

* **Synthetic Data & PII Masking:** Builds normalized `Dataset -> Customer -> Account` hierarchies using `BigDecimal` balances, `UUID` keys, and deterministic masking for SSNs and account numbers.
* **Transactional Kafka Events:** Publishes domain events via `@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)` so messages only emit after PostgreSQL commits.
* **Kafka Streams Analytics:** Groups events by type inside an embedded `KStream` backed by **RocksDB**, writing live totals to `tdm.dataset.metrics`.
* **Redis Cache-Aside:** Caches dataset lookups (`GET /api/datasets/{id}`) with Jackson JSON serialization and a 10-minute TTL, cutting latency from **897ms to 9ms**.
* **Observability:** Exposes `/actuator/health` probes and custom Micrometer counters (`tdm_datasets_generated_total`) for **Prometheus** and **Grafana**.
* **DevSecOps CI/CD:** GitHub Actions runs JUnit 5/Mockito tests, **JaCoCo** coverage, **SonarCloud** quality gates, **Trivy** CVE scans, multi-container `/actuator/health` smoke tests, and pushes signed images to **GHCR**.

## Tech Stack

* **Backend:** Java 21, Spring Boot, Spring Data JPA, Spring Kafka, Kafka Streams, Spring Cache, Spring Actuator
* **Data & Streaming:** PostgreSQL 17, Apache Kafka 3.9 (KRaft), Redis 7, RocksDB
* **Monitoring:** Micrometer, Prometheus, Grafana
* **Quality & CI/CD:** JUnit 5, Mockito, JaCoCo, SonarCloud, Trivy, Multi-Stage Docker, GitHub Actions, GHCR

## Quick Start

1. Clone the repository:
   ```bash
   git clone https://github.com
   cd tdm2
   ```
2. Start all containers (ensure local PostgreSQL has `tdm2_db` ready):
   ```bash
   docker compose up --build -d
   ```
3. Verify endpoints:
   * **Health Probes:** `http://localhost:8080/actuator/health`
   * **Prometheus Metrics:** `http://localhost:8080/actuator/prometheus`
   * **Prometheus UI:** `http://localhost:9090`
   * **Grafana UI:** `http://localhost:3000` (`admin` / `admin`)

## API Endpoints

* **Generate Dataset:**
  ```bash
  curl -X POST http://localhost:8080/api/datasets \
    -H "Content-Type: application/json" \
    -d '{"name":"QA_Batch","description":"Masked banking data","customerCount":5,"accountsPerCustomer":2,"maskSensitiveData":true}'
  ```
* **Get Dataset (Cached):** `curl http://localhost:8080/api/datasets/{datasetId}`
* **List Datasets:** `curl http://localhost:8080/api/datasets`
* **Create Subset:** `curl -X POST "http://localhost:8080/api/datasets/{datasetId}/subset?name=OH_Subset&state=OH&minCreditScore=700&mask=true"`
