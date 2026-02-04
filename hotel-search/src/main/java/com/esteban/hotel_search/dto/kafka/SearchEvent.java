package com.esteban.hotel_search.dto.kafka;

import com.esteban.hotel_search.dto.SearchRequest;

public record SearchEvent(String searchId, SearchRequest searchRequest) {
}
