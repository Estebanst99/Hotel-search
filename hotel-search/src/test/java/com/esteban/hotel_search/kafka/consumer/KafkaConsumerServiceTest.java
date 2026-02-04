package com.esteban.hotel_search.kafka.consumer;

import com.esteban.hotel_search.dto.SearchRequest;
import com.esteban.hotel_search.dto.kafka.SearchEvent;
import com.esteban.hotel_search.entity.Search;
import com.esteban.hotel_search.repository.SearchRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class KafkaConsumerServiceTest {

    @Mock
    private SearchRepository searchRepository;

    @InjectMocks
    private KafkaConsumerService kafkaConsumerService;

    @Captor
    private ArgumentCaptor<Search> searchCaptor;

    private SearchEvent searchEvent;


    @BeforeEach
    void setUp() {
        SearchRequest searchRequest = new SearchRequest("1234aBc", "29/12/2023","31/12/2023", List.of(3, 29, 30, 1));
        searchEvent = new SearchEvent("xxxxx", searchRequest);
    }

    @Test
    void listenSearchEventShouldSaveEvent() {
        when(searchRepository.save(any(Search.class))).thenAnswer(i -> i.getArgument(0));

        kafkaConsumerService.listenSearchEvent(searchEvent);

        verify(searchRepository, times(1)).save(searchCaptor.capture());

        Search savedSearch = searchCaptor.getValue();
        assertNotNull(savedSearch);
        assertEquals("xxxxx", savedSearch.getSearchId(), "SearchId no se ha guardado correctamente");
        assertEquals("1234aBc", savedSearch.getHotelId(), "HotelId no se ha guardado correctamente");
        assertEquals(LocalDate.of(2023, 12, 29), savedSearch.getCheckIn(), "Fechas no coinciden, no se ha guardado correctamente");
        assertEquals(LocalDate.of(2023, 12, 31), savedSearch.getCheckOut(), "Fechas no coinciden, no se ha guardado correctamenteb");
    }

    @Test
    void listenSearchEventShouldHandleExceptions() {
        when(searchRepository.save(any(Search.class))).thenThrow(new RuntimeException("Hola error"));
        //Se tiene que logear: Error con el mensaje en Kafka (Error lvl)
        assertDoesNotThrow(() -> kafkaConsumerService.listenSearchEvent(searchEvent));
    }
}