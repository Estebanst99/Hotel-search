package com.esteban.hotel_search.validator;

import com.esteban.hotel_search.dto.SearchRequest;
import com.esteban.hotel_search.exception.SearchRequestValidatorException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class SearchRequestValidator {

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Logger LOGGER = LoggerFactory.getLogger(SearchRequestValidator.class);

    /**
     * Validacion del request object (fechas y edades)
     * @param searchRequest
     * @throws SearchRequestValidatorException
     */
    public void validate(SearchRequest searchRequest) throws SearchRequestValidatorException {
        LOGGER.info("Validando Search Request");
        validateDates(searchRequest.checkIn(), searchRequest.checkOut());
        validateAges(searchRequest.ages());
        LOGGER.info("Validacion terminada");
    }

    private void validateDates(String checkIn, String checkOut) throws SearchRequestValidatorException {
        LOGGER.debug("Validando fechas");
        LocalDate checkInDate = LocalDate.parse(checkIn, DATE_FORMATTER);
        LocalDate checkOutDate = LocalDate.parse(checkOut, DATE_FORMATTER);
        if (!checkOutDate.isAfter(checkInDate)) {
            throw new SearchRequestValidatorException("CheckOut debe ser despues que CheckIn");
        }
        LOGGER.debug("Fechas validadas");
    }

    private void validateAges(List<Integer> ages) throws SearchRequestValidatorException {
        LOGGER.debug("Validando edades");
        for (Integer age : ages) {
            if (age == null || age < 0) {
                throw new SearchRequestValidatorException("Age no puede ser nulo ni negativo");
            }
        }
        LOGGER.debug("Edades validadas");
    }
}
