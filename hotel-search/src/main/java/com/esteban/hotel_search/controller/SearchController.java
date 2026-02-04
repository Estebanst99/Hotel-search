package com.esteban.hotel_search.controller;

import com.esteban.hotel_search.dto.CountResponse;
import com.esteban.hotel_search.dto.SearchRequest;
import com.esteban.hotel_search.dto.SearchResponse;
import com.esteban.hotel_search.exception.SearchMapperException;
import com.esteban.hotel_search.exception.SearchRequestValidatorException;
import com.esteban.hotel_search.service.SearchService;
import com.esteban.hotel_search.validator.SearchRequestValidator;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class SearchController {

    private static final Logger LOGGER = LoggerFactory.getLogger(SearchController.class);


    private final SearchService searchService;
    private final SearchRequestValidator searchRequestValidator;

    public SearchController(SearchService searchService, SearchRequestValidator searchRequestValidator) {
        this.searchService = searchService;
        this.searchRequestValidator = searchRequestValidator;
    }


    /**
     * Llamada POST /search realiza las siguientes acciones:
     * - Validar el payload remitido
     * - El payload debe ser recibido en un objeto inmutable
     * - Debe enviarse ese payload al topic de Kafka
     * hotel_availability_searches
     * - Se debe agregar un consumidor del topic de Kafka
     * hotel_availability_searches dónde recoja los mensajes y los persista
     * en una base de datos (Mongo o Postgresql)
     * @param searchRequest
     * @return
     * @throws SearchRequestValidatorException
     */
    @PostMapping("/search")
    public ResponseEntity<SearchResponse> search(@Valid @RequestBody SearchRequest searchRequest) throws SearchRequestValidatorException {
        //EST: Pasos
        //1. Validar request
        //2. Crear searchID y que envie a kafka
        //3. Devolver searchId (SearchResponse)
        LOGGER.info("Search endpoint comenzado con hotelId: {}", searchRequest.hotelId());
        searchRequestValidator.validate(searchRequest);

        SearchResponse searchResponse = searchService.search(searchRequest);
        LOGGER.debug("SearchId generado: {}", searchResponse.searchId());

        return ResponseEntity.status(HttpStatus.OK).body(searchResponse);
    }


    /**
     * Llamada GET al path /count con un único parámetro llamado
     * searchId. Este parámetro contendrá el valor devuelto por la petición
     * POST /search anterior y nos devolverá el número de búsquedas
     * similares
     * @param searchId
     * @return
     * @throws SearchMapperException
     */
    @GetMapping("/count")
    public ResponseEntity<CountResponse> count(@RequestParam String searchId) throws SearchMapperException {
        //EST: Pasos
        //1. Llamar al service y devolver el valor
        LOGGER.info("Count endpoint comenzado con searchId: {}", searchId);
        CountResponse countResponse = searchService.count(searchId);

        LOGGER.debug("Count generado: {}", countResponse.count());
        return ResponseEntity.status(HttpStatus.OK).body(countResponse);
    }
}
