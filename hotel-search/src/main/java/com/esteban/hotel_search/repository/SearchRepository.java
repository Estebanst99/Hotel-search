package com.esteban.hotel_search.repository;

import com.esteban.hotel_search.entity.Search;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface SearchRepository extends JpaRepository<Search, Long> {

    Optional<Search> findBySearchId(String searchId);

    /**
     * Cuenta busquedas similares (mismos valores)
     * @param hotelId
     * @param checkIn
     * @param checkOut
     * @param agesSorted
     * @return
     */
    @Query("SELECT COUNT(s) FROM Search s WHERE s.hotelId = :hotelId " +
            "AND s.checkIn = :checkIn " +
            "AND s.checkOut = :checkOut " +
            "AND s.agesSorted = :agesSorted")
    long countSimilarSearches(@Param("hotelId") String hotelId, @Param("checkIn") LocalDate checkIn,
                              @Param("checkOut") LocalDate checkOut, @Param("agesSorted") String agesSorted);

    //EST: sustituir por query
    //long countByHotelIdAndCheckInAndCheckOutAndAgesSorted(String hotelId, LocalDate checkIn, LocalDate checkOut, String agesSorted);

}
