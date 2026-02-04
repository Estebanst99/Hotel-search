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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SearchServiceImplTest {

    @Mock
    private KafkaProducer kafkaProducer;

    @Mock
    private SearchRepository searchRepository;

    @InjectMocks
    private SearchServiceImpl searchService;

    private SearchRequest searchRequest;
    private Search search;

    @BeforeEach
    void setUp() {
        searchRequest = new SearchRequest("1234aBc","29/12/2023", "31/12/2023", List.of(3, 29, 30, 1));
        search = new Search("xxxxx", "1234aBc", LocalDate.of(2023,12,29), LocalDate.of(2023,12,31), "[1,3,29,30]" );
    }

    @Test
    void searchShouldGenerateSearchIdAndSendToKafka() {
        SearchResponse response = searchService.search(searchRequest);

        assertNotNull(response);
        assertNotNull(response.searchId());
        assertFalse(response.searchId().isEmpty());

        //Checkear que ha sido enviado a kafka
        verify(kafkaProducer, times(1)).sendSearchEvent(anyString(), eq(searchRequest));
    }

    @Test
    void searchShouldGenerateUniqueSearchIds() {
        SearchResponse response1 = searchService.search(searchRequest);
        SearchResponse response2 = searchService.search(searchRequest);

        assertNotEquals(response1.searchId(), response2.searchId());
    }

    @Test
    void countShouldReturnCountResponseWhenSearchExists() throws SearchMapperException {
        String searchId = "xxxxx";

        when(searchRepository.findBySearchId(searchId)).thenReturn(Optional.of(search));
        when(searchRepository.countSimilarSearches("1234aBc", LocalDate.of(2023, 12, 29),
                LocalDate.of(2023, 12, 31), "[1,3,29,30]")).thenReturn(100L);

        CountResponse response = searchService.count(searchId);

        assertNotNull(response);
        assertEquals(searchId, response.searchId());
        assertEquals(100L, response.count());

        SearchInfo searchInfo = response.searchInfo();
        assertNotNull(searchInfo);
        assertEquals("1234aBc", searchInfo.hotelId());
        assertEquals("29/12/2023", searchInfo.checkIn());
        assertEquals("31/12/2023", searchInfo.checkOut());

        assertEquals(List.of(1, 3, 29, 30), searchInfo.ages());
    }

    @Test
    void countShouldThrowExceptionWhenSearchNotFound() {

        String searchId = "hola";
        when(searchRepository.findBySearchId(searchId)).thenReturn(Optional.empty());

        SearchNotFoundException exception = assertThrows(SearchNotFoundException.class, () -> searchService.count(searchId));

        assertTrue(exception.getMessage().contains(searchId));
    }

    @Test
    void countShouldCountZeroWhenNoSimilarSearches() throws SearchMapperException {
        String searchId = "xxxxx";
        when(searchRepository.findBySearchId(searchId)).thenReturn(Optional.of(search));
        when(searchRepository.countSimilarSearches(anyString(), any(), any(), anyString())).thenReturn(0L);

        CountResponse response = searchService.count(searchId);

        assertEquals(0L, response.count());
    }

}