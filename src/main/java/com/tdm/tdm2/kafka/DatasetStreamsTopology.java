package com.tdm.tdm2.kafka;

import com.tdm.tdm2.config.KafkaTopicConfig;
import com.tdm.tdm2.event.DatasetEvent;
import org.apache.kafka.common.serialization.Serdes;
import org.apache.kafka.streams.StreamsBuilder;
import org.apache.kafka.streams.kstream.Consumed;
import org.apache.kafka.streams.kstream.Grouped;
import org.apache.kafka.streams.kstream.KStream;
import org.apache.kafka.streams.kstream.Materialized;
import org.apache.kafka.streams.kstream.Produced;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafkaStreams;
import org.springframework.kafka.support.serializer.JacksonJsonSerde;

@Configuration
@EnableKafkaStreams
public class DatasetStreamsTopology {

    private static final Logger log = LoggerFactory.getLogger(DatasetStreamsTopology.class);

    @Bean
    public KStream<String, DatasetEvent> datasetMetricsStream(StreamsBuilder streamsBuilder) {
        JacksonJsonSerde<DatasetEvent> eventSerde = new JacksonJsonSerde<>(DatasetEvent.class);

        KStream<String, DatasetEvent> eventStream = streamsBuilder.stream(
                KafkaTopicConfig.DATASET_EVENTS_TOPIC,
                Consumed.with(Serdes.String(), eventSerde)
        );

        eventStream
                // Re-key the stream by eventType ("DATASET_GENERATED" or "SUBSET_CREATED")
                .selectKey((datasetId, event) -> event.eventType())
                // Group by eventType and maintain a running count in a state store
                .groupByKey(Grouped.with(Serdes.String(), eventSerde))
                .count(Materialized.as("dataset-event-counts-store"))
                // Convert KTable updates back into a stream of readable metric summaries
                .toStream()
                .mapValues((eventType, count) -> "EventType=" + eventType + " | RunningTotal=" + count)
                .peek((eventType, summary) -> log.info("[KAFKA STREAMS] {}", summary))
                // Publish aggregated metrics to the output topic
                .to(KafkaTopicConfig.DATASET_METRICS_TOPIC, Produced.with(Serdes.String(), Serdes.String()));

        return eventStream;
    }
}
