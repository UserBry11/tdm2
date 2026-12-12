package com.tdm.tdm2.kafka;

import com.tdm.tdm2.config.KafkaTopicConfig;
import com.tdm.tdm2.event.DatasetEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class DatasetEventProducer {
    private static final Logger log = LoggerFactory.getLogger(DatasetEventProducer.class);
    private final KafkaTemplate<String, DatasetEvent> kafkaTemplate;

    public DatasetEventProducer(KafkaTemplate<String, DatasetEvent> kafkaTemplate){
        this.kafkaTemplate = kafkaTemplate;
    }

    @TransactionalEventListener(phase= TransactionPhase.AFTER_COMMIT)
    public void handleDatasetEvent(DatasetEvent event){
        String partitionKey = event.datasetId().toString();

        kafkaTemplate.send(KafkaTopicConfig.DATASET_EVENTS_TOPIC, partitionKey, event)
                .whenComplete((result, ex) -> {
                    if(ex != null){
                        log.error("Failed to publish DatasetEvent [{}] to Kafka", event.eventId(), ex);
                    } else {
                        log.info("Published {} for dataset '{}' to topic={} parition={} offset={}",
                                event.eventType(),
                                event.datasetName(),
                                result.getRecordMetadata().topic(),
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    }
                });
    }
}
