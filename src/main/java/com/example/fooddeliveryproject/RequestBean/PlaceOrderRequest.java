package com.example.fooddeliveryproject.RequestBean;

import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class PlaceOrderRequest {
    private UUID customerId;
    private List<OrderItemRequest> items;
}
