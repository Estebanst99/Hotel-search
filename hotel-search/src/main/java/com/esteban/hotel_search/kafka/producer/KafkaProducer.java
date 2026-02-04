package com.esteban.hotel_search.kafka.producer;

import com.esteban.hotel_search.dto.SearchRequest;

public interface KafkaProducer {

    /**
     * Envia evento al topic: hotel_availability_searches
     * @param searchId
     * @param searchRequest
     */
    void sendSearchEvent(String searchId, SearchRequest searchRequest);
}
