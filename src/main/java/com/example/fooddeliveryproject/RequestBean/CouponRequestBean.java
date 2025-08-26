package com.example.fooddeliveryproject.RequestBean;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.stereotype.Component;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class CouponRequestBean {
    private String code;
    private String description;
    private Double discountPercent;
    private Double maxDiscountAmount;
    private Double minOrderValue;
    private boolean active;
}
