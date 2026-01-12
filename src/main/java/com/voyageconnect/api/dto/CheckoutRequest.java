package com.voyageconnect.api.dto;

import jakarta.validation.constraints.NotNull;
import java.util.List;

public class CheckoutRequest {
    @NotNull
    private Long userId;
    @NotNull
    private List<Long> voyageIds;
    private Object paymentInfo; // placeholder

    public CheckoutRequest() {}
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public List<Long> getVoyageIds() { return voyageIds; }
    public void setVoyageIds(List<Long> voyageIds) { this.voyageIds = voyageIds; }
    public Object getPaymentInfo() { return paymentInfo; }
    public void setPaymentInfo(Object paymentInfo) { this.paymentInfo = paymentInfo; }
}
