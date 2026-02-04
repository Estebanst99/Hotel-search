package com.esteban.hotel_search.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.List;

public record SearchRequest(

    /*
      {
    "hotelId": "1234aBc",
    "checkIn": "29/12/2023",
    "checkOut": "31/12/2023",
    "ages": [30, 29, 1, 3]
       }
     */
        @NotBlank(message = "hotelId no puede estar vacio")
        String hotelId,

        //EST: regex para fecha \d{2}/\d{2}/\d{4}
        @NotBlank(message = "checkIn no puede estar vacio")
        @Pattern(regexp = "\\d{2}/\\d{2}/\\d{4}", message = "checkIn tiene que tener formato dd/MM/yyyy")
        String checkIn,

        @NotBlank(message = "checkOut no puede estar vacío")
        @Pattern(regexp = "\\d{2}/\\d{2}/\\d{4}", message = "checkOut tiene que tener formato dd/MM/yyyy")
        String checkOut,

        @NotNull(message = "ages no puede ser null")
        @NotEmpty(message = "ages tiene que tener al menos un elemento")
        List<Integer> ages
) {

    public SearchRequest {
        ages = List.copyOf(ages);
    }
}
