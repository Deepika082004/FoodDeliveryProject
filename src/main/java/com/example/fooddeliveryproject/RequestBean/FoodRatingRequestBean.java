package com.example.fooddeliveryproject.RequestBean;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FoodRatingRequestBean {
    private UUID foodId;
    private UUID customerId;
    private Double rating;
    private String review;
}
