package com.example.fooddeliveryproject.ResponseBean;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FoodRatingResponseBean {
    private UUID id;
    private UUID foodId;
    private UUID customerId;
    private Double rating;
    private String review;
}
