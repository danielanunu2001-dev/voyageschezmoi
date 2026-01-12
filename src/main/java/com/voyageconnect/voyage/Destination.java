package com.voyageconnect.voyage;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Destination (country/city) with optional images and description.
 */
@Entity
@Table(name = "destinations", indexes = {
        @Index(name = "idx_dest_city", columnList = "city")
})
public class Destination {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String country;

    @Column(nullable = false)
    private String city;

    @Column(length = 2000)
    private String description;

    @ElementCollection
    @CollectionTable(name = "destination_images", joinColumns = @JoinColumn(name = "destination_id"))
    @Column(name = "image_url")
    private List<String> images = new ArrayList<>();

    public Destination() {}

    public Destination(String country, String city) {
        this.country = country;
        this.city = city;
    }

    // Getters / setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<String> getImages() {
        return images;
    }

    public void setImages(List<String> images) {
        this.images = images;
    }
}