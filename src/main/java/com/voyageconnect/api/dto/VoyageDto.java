package com.voyageconnect.api.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class VoyageDto {
    private Long id;
    private String title;
    private String type;
    private BigDecimal price;
    private LocalDate startDate;
    private LocalDate endDate;
    private Integer seatsAvailable;
    private DestinationDto destination;

    public VoyageDto() {}

    // Getters / setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public Integer getSeatsAvailable() { return seatsAvailable; }
    public void setSeatsAvailable(Integer seatsAvailable) { this.seatsAvailable = seatsAvailable; }
    public DestinationDto getDestination() { return destination; }
    public void setDestination(DestinationDto destination) { this.destination = destination; }
}
