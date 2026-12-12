package com.tdm.tdm2.event;

import java.time.LocalDateTime;
import java.util.UUID;

public record DatasetEvent(
    UUID eventId,
    String eventType,
    UUID datasetId,
    String datasetName,
    int customerCount,
    boolean masked,
    LocalDateTime occurredAt
){}
