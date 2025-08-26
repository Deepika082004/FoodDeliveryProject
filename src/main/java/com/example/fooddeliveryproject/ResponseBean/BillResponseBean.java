package com.example.fooddeliveryproject.ResponseBean;

import com.example.fooddeliveryproject.Entity.Coupon;
import com.example.fooddeliveryproject.Entity.Discount;
import com.example.fooddeliveryproject.Entity.Payment;
import com.example.fooddeliveryproject.Enum.PaymentMode;
import com.example.fooddeliveryproject.Enum.PaymentStatus;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class                                                                                                                                                                       BillResponseBean {
    private UUID billId;

    private String customerName;
    private String customerPhone;
    private Double gst;
    private Double totalAmount;
    private Double totalAmountWithGst;
    private UUID orderId;
    private PaymentStatus paymentStatus;
    private PaymentMode paymentMode;
    private Double discountAmount;
    private List<FoodItemInBillResponse> orderedFoods;
    private Double subTotal;

    private Double finalAmount;
    private Boolean paid;


    private List<String> foodDetails; // store food names or name-price

    private UUID bill_id;
    private Coupon coupon;
    private Discount discount;


}
