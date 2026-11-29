package pl.recruitment.devicetracker.position;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Odbiera zgłoszone pozycje z Kafki i zapisuje je do bazy.
 * <p>
 * Kafka gwarantuje dostarczenie „co najmniej raz”, więc ta sama wiadomość może przyjść ponownie
 * (np. po restarcie aplikacji) – zapis jest na to odporny: ta sama pozycja zapisuje się tylko raz.
 */
@Component
class PositionConsumer {

    private final PositionService positionService;

    PositionConsumer(PositionService positionService) {
        this.positionService = positionService;
    }

    @KafkaListener(topics = PositionTopicConfig.TOPIC)
    void onPositionReported(PositionReported event) {
        positionService.save(event);
    }
}
