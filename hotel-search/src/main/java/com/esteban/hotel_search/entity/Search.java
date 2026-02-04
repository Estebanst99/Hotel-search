package com.esteban.hotel_search.entity;


import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;

@Entity
@Table(name = "searches", indexes = {
        @Index(name = "idx_search_id", columnList = "search_id"),
        @Index(name = "idx_search_similar", columnList = "hotel_id, check_in, check_out, ages_sorted")
})
public class Search {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "search_id", nullable = false, unique = true)
    private String searchId;

    @Column(name = "hotel_id", nullable = false, length = 100)
    private String hotelId;

    @Column(name = "check_in", nullable = false)
    private LocalDate checkIn;

    @Column(name = "check_out", nullable = false)
    private LocalDate checkOut;

    @Column(name = "ages_sorted", nullable = false, length = 500)
    private String agesSorted;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Search() {
    }

    public Search(String searchId, String hotelId, LocalDate checkIn, LocalDate checkOut, String agesSorted ) {
        this.searchId = searchId;
        this.hotelId = hotelId;
        this.checkIn = checkIn;
        this.agesSorted = agesSorted;
        this.checkOut = checkOut;
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSearchId() {
        return searchId;
    }

    public String getHotelId() {
        return hotelId;
    }


    public LocalDate getCheckIn() {
        return checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public String getAgesSorted() {
        return agesSorted;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Search search = (Search) o;
        return Objects.equals(searchId, search.searchId);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(searchId);
    }
}
