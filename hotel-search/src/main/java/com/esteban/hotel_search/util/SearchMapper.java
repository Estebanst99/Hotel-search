package com.esteban.hotel_search.util;

import com.esteban.hotel_search.exception.SearchMapperException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class SearchMapper {

    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final Logger LOGGER = LoggerFactory.getLogger(SearchMapper.class);

    private SearchMapper() {

    }

    /**
     * Ordena las edades y convierte a JSON (pa guardar en db)
     * @param ages
     * @return
     * @throws SearchMapperException
     */
    public static String serializeSortedAges(List<Integer> ages) throws SearchMapperException {
        LOGGER.debug("Serializando sorted ages");
        List<Integer> sortedAges = ages.stream().sorted().toList();

        try {
            return objectMapper.writeValueAsString(sortedAges);
        }catch (Exception e){
            throw new SearchMapperException("Error serializando edades", e);
        }

    }


    /**
     * Covierte Json a lista (desde la db)
     * @param json
     * @return
     * @throws SearchMapperException
     */
    public static List<Integer> deserializeSortedAges(String json) throws SearchMapperException {
        LOGGER.debug("Deserializando sorted ages");

        try {
            return objectMapper.readValue(json, new TypeReference<>() {});
        } catch (JsonProcessingException e) {
            throw new SearchMapperException("Errorr deserilizando",e);
        }
    }
}
