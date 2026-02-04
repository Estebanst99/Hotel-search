package com.esteban.hotel_search.dto;

import java.util.List;

public record SearchInfo(String hotelId, String checkIn, String checkOut, List<Integer> ages) {
    /*
    "search": {
        "hotelId": "1234aBc",
        "checkIn": "29/12/2023",
        "checkOut": "31/12/2023",
        "ages": [3, 29, 30, 1]
        }
     */

    public SearchInfo {
        ages = List.copyOf(ages);
    }
}
