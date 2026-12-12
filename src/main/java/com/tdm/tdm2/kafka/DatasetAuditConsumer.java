package com.tdm.tdm2.kafka;

import com.tdm.tdm2.config.KafkaTopicConfig;
import com.tdm.tdm2.event.DatasetEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
public class DatasetAuditConsumer {
    private static final Logger log = LoggerFactory.getLogger(DatasetAuditConsumer.class);

    @KafkaListener(
            topics= KafkaTopicConfig.DATASET_EVENTS_TOPIC,
            groupId="tdm2-audit-group"
    )
    public void consumeDatasetEvent(
            @Payload DatasetEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset
    ){
        log.info("[AUDIT CONSUMER] Received {} |  Dataset='{}' (ID={}) | Customers={} | Masked={} | Parition={} Offset={}",
                event.eventType(),
                event.datasetName(),
                event.datasetId(),
                event.customerCount(),
                event.masked(),
                partition,
                offset);
    }
}
