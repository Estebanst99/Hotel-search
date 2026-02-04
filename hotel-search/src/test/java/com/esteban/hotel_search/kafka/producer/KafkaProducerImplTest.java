package com.esteban.hotel_search.kafka.producer;

import com.esteban.hotel_search.dto.SearchRequest;
import com.esteban.hotel_search.dto.kafka.SearchEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KafkaProducerImplTest {
    @Mock
    private KafkaTemplate<String, SearchEvent> kafkaTemplate;

    @InjectMocks
    private KafkaProducerImpl kafkaProducer;

    @Captor
    private ArgumentCaptor<SearchEvent> eventCaptor;

    private SearchRequest searchRequest;
    private String searchId;

    @BeforeEach
    void setUp() {
        searchId = "xxxxx";
        searchRequest = new SearchRequest("1234aBc", "29/12/2023", "31/12/2023", List.of(3, 29, 30, 1));
    }



    @Test
    void sendSearchEventShouldSendEvent() {
        CompletableFuture<SendResult<String, SearchEvent>> future = new CompletableFuture<>();
        when(kafkaTemplate.send(eq("hotel_availability_searches"), eq(searchId), any(SearchEvent.class))).thenReturn(future);

        kafkaProducer.sendSearchEvent(searchId, searchRequest);
        verify(kafkaTemplate, times(1)).send(eq("hotel_availability_searches"), eq(searchId), eventCaptor.capture());

        SearchEvent event = eventCaptor.getValue();
        assertNotNull(event);
        assertEquals(searchId, event.searchId(), "SearchId no coincide con el valor esperado ");
    }

    @Test
    void sendSearchEventShouldNotThrowException() {
        CompletableFuture<SendResult<String, SearchEvent>> future = new CompletableFuture<>();
        future.completeExceptionally(new RuntimeException("Error"));
        when(kafkaTemplate.send(anyString(), anyString(), any(SearchEvent.class))).thenReturn(future);

        assertDoesNotThrow(() -> kafkaProducer.sendSearchEvent(searchId, searchRequest));
    }
}