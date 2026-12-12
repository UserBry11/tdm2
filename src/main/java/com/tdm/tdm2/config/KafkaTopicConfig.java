package com.tdm.tdm2.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {
    public static final String DATASET_EVENTS_TOPIC = "tdm.dataset.events";
    public static final String DATASET_METRICS_TOPIC = "tdm.dataset.metrics";

    @Bean
    public NewTopic datasetEventsTopic(){
        return TopicBuilder.name(DATASET_EVENTS_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic datasetMetricsTopic(){
        return TopicBuilder.name(DATASET_METRICS_TOPIC)
                .partitions(3)
                .replicas(1)
                .build();
    }
}
