# TDM2 — Event-Driven Test Data Management Platform

[![TDM2 Production CI Pipeline](https://github.com)](https://github.com)
[![Quality Gate Status](https://sonarcloud.io)](https://sonarcloud.io)
[![Coverage](https://sonarcloud.io)](https://sonarcloud.io)

An enterprise-grade **Test Data Management (TDM)** microservice built with **Java 21** and **Spring Boot**, engineered to generate synthetic banking datasets, mask PII, subset relational records, stream domain events via **Apache Kafka (KRaft & Kafka Streams)**, accelerate reads with **Redis**, and expose telemetry to **Prometheus & Grafana**.

---

## Architecture Overview

```text
                    +---------------------------------------------------+
                    |              TDM2 Spring Boot App (Java 21)       |
                    |                                                   |
  REST Clients ---->|  DatasetController  --->  DatasetService          |
  (Bruno / curl)    |                             |    |    |           |
                    |        +--------------------+    |    +--------+  |
                    |        v                         v             v  |
                    |  [Redis Cache]            [PostgreSQL]  [@TransactionalEventListener]
                    |  (897ms -> 9ms)           (tdm2_db)     (AFTER_COMMIT)
                    |                                                |  |
                    |                                                v  |
                    |                              DatasetEventProducer |
                    +----------------------------------------|----------+
                                                             |
                                                             v
                                              +-----------------------------+
                                              |  Apache Kafka (KRaft Mode)  |
                                              |  Topic: tdm.dataset.events  |
                                              |  (3 Partitions, Keyed UUID) |
                                              +--------------+--------------+
                                                             |
                                     +-----------------------+-----------------------+
                                     |                                               |
                                     v                                               v
                       +---------------------------+                   +---------------------------+
                       |   DatasetAuditConsumer    |                   |  DatasetStreamsTopology   |
                       | (Group: tdm2-audit-group) |                   | (KStream -> RocksDB Store)|
                       +---------------------------+                   +-------------+-------------+
                                                                                     |
                                                                                     v
                                                                       +---------------------------+
                                                                       | Topic: tdm.dataset.metrics|
                                                                       +---------------------------+

  Observability:  /actuator/health  &  /actuator/prometheus  --->  Prometheus (5s scrape)  --->  Grafana
