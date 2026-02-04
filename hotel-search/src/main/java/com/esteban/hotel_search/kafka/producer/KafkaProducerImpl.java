package com.esteban.hotel_search.kafka.producer;

import com.esteban.hotel_search.dto.SearchRequest;
import com.esteban.hotel_search.dto.kafka.SearchEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Component
public class KafkaProducerImpl implements KafkaProducer {


    private static final Logger LOGGER = LoggerFactory.getLogger(KafkaProducerImpl.class);
    private static final String TOPIC = "hotel_availability_searches";

    private final KafkaTemplate<String, SearchEvent> kafkaTemplate;

    public KafkaProducerImpl(KafkaTemplate<String, SearchEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void sendSearchEvent(String searchId, SearchRequest searchRequest) {

        //EST: Pasos
        //1. Crear el evento para mandarlo
        //2. Enviar el evento
        //3. Loggear el envio
        SearchEvent event = new SearchEvent(searchId, searchRequest);
        LOGGER.debug("Enviando evento a Kafka, searchId: {}", searchId);
        CompletableFuture<SendResult<String, SearchEvent>> future = kafkaTemplate.send(TOPIC, searchId, event);

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                LOGGER.info("Evento enviado correctamente, searchId: {}", searchId);
            } else {
                LOGGER.error("Error enviando evento a Kafka, searchId: {}", searchId, ex);
            }
        });
    }

}
