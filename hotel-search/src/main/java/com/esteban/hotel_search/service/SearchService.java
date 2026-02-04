package com.esteban.hotel_search.service;

import com.esteban.hotel_search.dto.CountResponse;
import com.esteban.hotel_search.dto.SearchRequest;
import com.esteban.hotel_search.dto.SearchResponse;
import com.esteban.hotel_search.exception.SearchMapperException;

public interface SearchService {


    /**
     * Busqueda de un hotel
     * Devuelve searchId (tiene que ser unico) y envia a Kafka
     * @param searchRequest
     * @return
     */
    SearchResponse search(SearchRequest searchRequest);


    /**
     * Devuelve las busquedas similares
     * @param searchId
     * @return
     */
    CountResponse count(String searchId) throws SearchMapperException;
}
