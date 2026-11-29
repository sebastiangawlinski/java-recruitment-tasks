package pl.recruitment.devicetracker.position;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
class PositionTopicConfig {

    static final String TOPIC = "device-positions";

    @Bean
    NewTopic devicePositionsTopic() {
        return TopicBuilder.name(TOPIC)
                .partitions(6)
                .replicas(1)
                .build();
    }
}