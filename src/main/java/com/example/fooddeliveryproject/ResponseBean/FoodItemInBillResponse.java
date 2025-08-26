package com.example.fooddeliveryproject.ResponseBean;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class FoodItemInBillResponse {
    private String FoodName;
    private double FoodPrice;
    private int quantity;
    private double totalPrice;
}
