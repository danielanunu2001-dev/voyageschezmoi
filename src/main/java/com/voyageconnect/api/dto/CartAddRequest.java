package com.voyageconnect.api.dto;

import jakarta.validation.constraints.NotNull;

public class CartAddRequest {
    @NotNull
    private Long voyageId;
    public CartAddRequest() {}
    public Long getVoyageId() { return voyageId; }
    public void setVoyageId(Long voyageId) { this.voyageId = voyageId; }
}
