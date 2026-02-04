package com.esteban.hotel_search.validator;

import com.esteban.hotel_search.dto.SearchRequest;
import com.esteban.hotel_search.exception.SearchRequestValidatorException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SearchRequestValidatorTest {

    private final SearchRequestValidator validator = new SearchRequestValidator();

    @Test
     void shouldPassValidation() {

        SearchRequest searchRequest = new SearchRequest("1234aBc","29/12/2023", "31/12/2023", List.of(30, 29, 1, 3));

        assertDoesNotThrow(() -> validator.validate(searchRequest));
    }

    @Test
    void shouldFailValidationInDates() {
        SearchRequest searchRequest = new SearchRequest("1234aBc","29/12/2024", "31/12/2023", List.of(30, 29, 1, 3));

        assertThrows(SearchRequestValidatorException.class, () -> validator.validate(searchRequest));
    }

    @Test
    void shouldFailValidationInAgesWhenNegative() {
        SearchRequest searchRequest = new SearchRequest("1234aBc","29/12/2020", "31/12/2023", List.of(-1, 29, 1, 3));

        assertThrows(SearchRequestValidatorException.class, () -> validator.validate(searchRequest));
    }

}