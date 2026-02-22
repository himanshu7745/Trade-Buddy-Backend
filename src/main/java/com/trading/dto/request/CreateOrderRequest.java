package com.trading.dto.request;

import com.trading.utils.OrderType;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class CreateOrderRequest {
    private OrderType orderType;
    private String coinId;
    @JsonProperty("quantity")
    private double Quantity;
}
