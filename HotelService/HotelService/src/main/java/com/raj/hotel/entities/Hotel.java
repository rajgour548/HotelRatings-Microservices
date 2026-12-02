package com.raj.hotel.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name="Hotels")
public class Hotel {
    @Id
    @Column(name = "ID")
    private String hotelId;

    @NotBlank(message = "Hotel name is required")
    @Size(max = 255, message = "Hotel name must not exceed 255 characters")
    @Column(name = "NAME")
    private String hotelName;

    @NotBlank(message = "Hotel location is required")
    @Size(max = 255, message = "Hotel location must not exceed 255 characters")
    @Column(name = "LOCATION")
    private String hotelLocation;

    @Size(max = 255, message = "Hotel about must not exceed 255 characters")
    @Column(name = "ABOUT")
    private String hotelAbout;
}