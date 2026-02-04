package com.esteban.hotel_search.kafka.consumer;

import com.esteban.hotel_search.dto.SearchRequest;
import com.esteban.hotel_search.dto.kafka.SearchEvent;
import com.esteban.hotel_search.entity.Search;
import com.esteban.hotel_search.repository.SearchRepository;
import com.esteban.hotel_search.util.SearchMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
public class KafkaConsumerService {

    private static final Logger LOGGER = LoggerFactory.getLogger(KafkaConsumerService.class);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private final SearchRepository searchRepository;

    public KafkaConsumerService(SearchRepository searchRepository) {
        this.searchRepository = searchRepository;
    }

    @KafkaListener(
            topics = "hotel_availability_searches",
            groupId = "hotel-search-consumer-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void listenSearchEvent(SearchEvent searchEvent) {
        //EST: PAsos
        //1. Crear entity (Pasar fechas a localDate y ordenar edades)
        //2. Guardar en base de datos.
        LOGGER.info("Mensaje recibido, searchId: {}",searchEvent.searchId());
        try{
            SearchRequest searchRequest = searchEvent.searchRequest();
            LocalDate checkIn = LocalDate.parse(searchRequest.checkIn(), DATE_FORMATTER);
            LocalDate checkOut = LocalDate.parse(searchRequest.checkOut(), DATE_FORMATTER);
            String agesSorted = SearchMapper.serializeSortedAges(searchRequest.ages());

            Search search = new Search(searchEvent.searchId(), searchRequest.hotelId(), checkIn, checkOut, agesSorted);

            searchRepository.save(search);
            LOGGER.info("Busqqueda guardada correctamente");
        } catch (Exception e) {
            LOGGER.error("Error con el mensaje en Kafka", e);
        }
    }
}
