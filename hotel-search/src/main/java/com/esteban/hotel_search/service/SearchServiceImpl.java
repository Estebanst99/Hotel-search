package com.esteban.hotel_search.service;

import com.esteban.hotel_search.dto.CountResponse;
import com.esteban.hotel_search.dto.SearchInfo;
import com.esteban.hotel_search.dto.SearchRequest;
import com.esteban.hotel_search.dto.SearchResponse;
import com.esteban.hotel_search.entity.Search;
import com.esteban.hotel_search.exception.SearchMapperException;
import com.esteban.hotel_search.exception.SearchNotFoundException;
import com.esteban.hotel_search.kafka.producer.KafkaProducer;
import com.esteban.hotel_search.repository.SearchRepository;
import com.esteban.hotel_search.util.SearchMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;


@Service
public class SearchServiceImpl implements SearchService {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Logger LOGGER = LoggerFactory.getLogger(SearchServiceImpl.class);


    private final KafkaProducer kafkaProducer;
    private final SearchRepository searchRepository;


    public SearchServiceImpl(KafkaProducer kafkaProducer, SearchRepository searchRepository) {
        this.kafkaProducer = kafkaProducer;
        this.searchRepository = searchRepository;
    }

    @Override
    public SearchResponse search(SearchRequest searchRequest) {
        LOGGER.info("Busqueda comenzada");
        //EST: Pasos enunciado
        //1. Crear searchId
        //2. Mandar a Kafka
        //3. Devolver el searchId

        String searchId = UUID.randomUUID().toString();
        LOGGER.debug("Busqeuda con searchId: {}", searchId);

        kafkaProducer.sendSearchEvent(searchId, searchRequest);
        LOGGER.info("Busqueda enviadad a Kafka correctamente");

        return new SearchResponse(searchId);
    }

    @Override
    public CountResponse count(String searchId) throws SearchMapperException {
        LOGGER.info("Busqueda comenzada para count de busquedas similares");
        //EST: Pasos enunciado
        //1. Buscar por searchId y guardar la busqueda
        //2. Contar cuantas busquedas hay iguales (hotelId, checkin, checkout, agesSorted)
        //3. Crear respuesta (searchId, searchInfo, count)

        Search search = searchRepository.findBySearchId(searchId).orElseThrow(
                () -> new SearchNotFoundException("No se ha enconttrado la busqueda, searchId: " + searchId));

        LOGGER.debug("Busqueda count: {}", search.getSearchId());

        long count = searchRepository.countSimilarSearches(search.getHotelId(), search.getCheckIn(), search.getCheckOut(), search.getAgesSorted());
        LOGGER.debug("Numero de busquedas similares: {}", count);

        List<Integer> ages = SearchMapper.deserializeSortedAges(search.getAgesSorted());
        SearchInfo searchInfo = new SearchInfo(search.getHotelId(), search.getCheckIn().format(DATE_FORMATTER), search.getCheckOut().format(DATE_FORMATTER), ages);

        return new CountResponse(searchId, searchInfo, count);
    }
}
