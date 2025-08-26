package com.example.fooddeliveryproject.ResponseBean;

import com.example.RequestBean.FoodDto;
import com.example.fooddeliveryproject.Enum.OrderStatus;
import com.example.fooddeliveryproject.Enum.PaymentMode;
import com.example.fooddeliveryproject.Enum.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DeliveredOrderResponse {
    private UUID orderId;
    private String customerName;
    private Double totalPrice;
    private double discountAmount;
    private double finalAmount;

    private OrderStatus orderStatus;
    private PaymentStatus paymentStatus;
    private PaymentMode paymentMode;

    private DeliverymanResponseBean deliveryman;
    private List<FoodItemInBillResponse> foods;
    private BillResponseBean bill;
    private PaymentResponseBean payment;
}
