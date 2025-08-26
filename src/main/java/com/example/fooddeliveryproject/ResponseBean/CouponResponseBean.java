package com.example.fooddeliveryproject.ResponseBean;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CouponResponseBean {
    private UUID couponId;
    private String code;
    private String description;
    private Double discountPercent;
    private Double maxDiscountAmount;
    private Double minOrderValue;
    private boolean active;
}
