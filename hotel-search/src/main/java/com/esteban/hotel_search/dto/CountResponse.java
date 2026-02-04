package com.esteban.hotel_search.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record CountResponse(String searchId, @JsonProperty("search") SearchInfo searchInfo, long count) {
    /*
    {
        "searchId": "xxxxx",
        "search": {
            "hotelId": "1234aBc",
            "checkIn": "29/12/2023",
            "checkOut": "31/12/2023",
            "ages": [3, 29, 30, 1]
        }
        "count": 100
    }
     */
}
