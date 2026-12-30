package com.stayconnect.api.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "stay_hotel_types")
public class HotelType extends BaseEntity {

    @Column(name = "type_name", unique = true, nullable = false)
    private String typeName;

    public HotelType() {
    }

    public HotelType(String typeName) {
        this.typeName = typeName;
    }

    public String getTypeName() {
        return typeName;
    }

    public void setTypeName(String typeName) {
        this.typeName = typeName;
    }
}
