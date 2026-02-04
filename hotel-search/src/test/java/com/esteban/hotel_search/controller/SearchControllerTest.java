package com.esteban.hotel_search.controller;

import com.esteban.hotel_search.dto.CountResponse;
import com.esteban.hotel_search.dto.SearchInfo;
import com.esteban.hotel_search.dto.SearchRequest;
import com.esteban.hotel_search.dto.SearchResponse;
import com.esteban.hotel_search.exception.SearchExceptionHandler;
import com.esteban.hotel_search.exception.SearchNotFoundException;
import com.esteban.hotel_search.exception.SearchRequestValidatorException;
import com.esteban.hotel_search.service.SearchService;
import com.esteban.hotel_search.validator.SearchRequestValidator;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(SearchController.class)
@Import(SearchExceptionHandler.class)
class SearchControllerTest {

    @Autowired
    MockMvc mockMvc;

    @Autowired
    ObjectMapper objectMapper;

    @MockitoBean
    SearchService searchService;

    @MockitoBean
    SearchRequestValidator searchRequestValidator;


    @Test
    void searchShouldReturn200() throws Exception {
        SearchRequest req = new SearchRequest("1234aBc", "29/12/2023", "31/12/2023", List.of(30, 29, 1, 3));

        doNothing().when(searchRequestValidator).validate(any(SearchRequest.class));
        when(searchService.search(any(SearchRequest.class))).thenReturn(new SearchResponse("xxxxx"));

        mockMvc.perform(post("/api/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.searchId").value("xxxxx"));

        verify(searchRequestValidator).validate(any(SearchRequest.class));
        verify(searchService).search(any(SearchRequest.class));
    }

    @Test
    void searchCustomValidatorThrowsExceptionShouldReturn400() throws Exception {
        SearchRequest req = new SearchRequest("1234aBc", "31/12/2023", "29/12/2023", List.of(30));

        doThrow(new SearchRequestValidatorException("checkOut tiene que ser despues de checkIn")).when(searchRequestValidator).validate(any(SearchRequest.class));

        mockMvc.perform(post("/api/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("checkOut tiene que ser despues de checkIn"))
                .andExpect(jsonPath("$.timestamp", notNullValue()));

        verify(searchRequestValidator).validate(any(SearchRequest.class));
    }

    @Test
    void searchBeanValidationFailShouldReturn400() throws Exception {
        //EST: Validaciones:
        //1. hotelId NotBlank
        //2. checkIn Pattern dd/MM/yyyy
        //3. ages NotEmpty
        String invalidJson = """
                {
                  "hotelId": "",
                  "checkIn": "2023-12-29",
                  "checkOut": "31/12/2023",
                  "ages": []
                }
                """;

        mockMvc.perform(post("/api/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Validacion failed"))
                .andExpect(jsonPath("$.timestamp", notNullValue()));
    }

    @Test
    void countShouldReturn200() throws Exception {
        SearchInfo search = new SearchInfo("1234aBc", "29/12/2023", "31/12/2023", List.of(3, 29, 30, 1));
        CountResponse resp = new CountResponse("xxxxx", search, 100);

        when(searchService.count("xxxxx")).thenReturn(resp);

        mockMvc.perform(get("/api/count").param("searchId", "xxxxx"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.searchId").value("xxxxx"))
                .andExpect(jsonPath("$.count").value(100))
                .andExpect(jsonPath("$.search", notNullValue()))
                .andExpect(jsonPath("$.search.hotelId").value("1234aBc"))
                .andExpect(jsonPath("$.search.checkIn").value("29/12/2023"))
                .andExpect(jsonPath("$.search.checkOut").value("31/12/2023"))
                .andExpect(jsonPath("$.search.ages[0]").value(3))
                .andExpect(jsonPath("$.search.ages[1]").value(29))
                .andExpect(jsonPath("$.search.ages[2]").value(30))
                .andExpect(jsonPath("$.search.ages[3]").value(1));

        verify(searchService).count("xxxxx");
    }

    @Test
    void countNotFoundShouldReturn404() throws Exception {
        when(searchService.count("hola")).thenThrow(new SearchNotFoundException("No se ha enconttrado la busqueda, searchId: hola"));

        mockMvc.perform(get("/api/count").param("searchId", "hola"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("No se ha enconttrado la busqueda, searchId: hola"))
                .andExpect(jsonPath("$.timestamp", notNullValue()));

        verify(searchService).count("hola");
    }
}
