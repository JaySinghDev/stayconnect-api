package com.stayconnect.api.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "stay_hotels")
public class Hotel extends BaseEntity {

    @Column(name = "hotel_name", nullable = false)
    private String hotelName;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "hotel_type_id", nullable = false)
    private HotelType hotelType;

    public Hotel() {
    }

    public Hotel(String hotelName, HotelType hotelType) {
        this.hotelName = hotelName;
        this.hotelType = hotelType;
    }

    public String getHotelName() {
        return hotelName;
    }

    public void setHotelName(String hotelName) {
        this.hotelName = hotelName;
    }

    public HotelType getHotelType() {
        return hotelType;
    }

    public void setHotelType(HotelType hotelType) {
        this.hotelType = hotelType;
    }
}
