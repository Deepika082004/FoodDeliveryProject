package com.example.fooddeliveryproject.ResponseBean;

import com.example.fooddeliveryproject.Enum.CuisineType;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class    FoodResponseBean {
    private UUID foodId;
    private String foodName;
    private Double foodPrice;

    // Hotel details (from Hotel mapping)
    private UUID hotelId;
    private String hotelName;
    private String hotelAddress;
    private  String hotelPhone;


    private Double discountPercent;
    private Double discountPrice;
    private String offerDescription;


    private String category;
    private Boolean bestseller;
    private String estimatedDeliveryTime; // e.g., "30-40 mins"
    private String imageUrl;


    private Double  ratings;
    private int  ratingCount;

    private CuisineType cuisineType;

    public FoodResponseBean(UUID foodId, String foodName, Double foodPrice) {
        this.foodId = foodId;
        this.foodName = foodName;
        this.foodPrice = foodPrice;
    }
}
