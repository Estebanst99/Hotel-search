package com.esteban.hotel_search.kafka;

import com.esteban.hotel_search.dto.SearchRequest;
import com.esteban.hotel_search.entity.Search;
import com.esteban.hotel_search.kafka.producer.KafkaProducer;
import com.esteban.hotel_search.repository.SearchRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
@EmbeddedKafka(
        partitions = 1,
        topics = {"hotel_availability_searches"}
)
@TestPropertySource(properties = {
        "spring.kafka.bootstrap-servers=${spring.embedded.kafka.brokers}",
        "spring.kafka.listener.auto-startup=true"
})
class IntegrationTest {

    @Autowired
    private KafkaProducer kafkaProducer;

    @Autowired
    private SearchRepository searchRepository;

    @Test
    void shouldSendAndConsumeSearchEvent() {
        String searchId = "xxxxx";
        SearchRequest searchRequest = new SearchRequest("1234aBc", "29/12/2023", "31/12/2023", List.of(3, 29, 30, 1));

        kafkaProducer.sendSearchEvent(searchId, searchRequest);

        await().atMost(Duration.ofSeconds(10))
                .untilAsserted(() -> {
                    Optional<Search> search = searchRepository.findBySearchId(searchId);
                    assertTrue(search.isPresent());
                    assertEquals("1234aBc", search.get().getHotelId());
                    assertEquals("[1,3,29,30]", search.get().getAgesSorted());
                });
    }
}
