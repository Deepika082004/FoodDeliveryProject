package com.example.fooddeliveryproject.RequestBean;

import com.example.fooddeliveryproject.Enum.DeliverymanStatus;
import com.example.fooddeliveryproject.Enum.OrderStatus;
import com.example.fooddeliveryproject.Enum.PaymentStatus;
import com.example.fooddeliveryproject.ResponseBean.FoodItemInBillResponse;
import lombok.Data;

import java.util.List;
import java.util.UUID;

@Data
public class CancelOrderDto {
    private UUID orderId;
    private OrderStatus orderStatus;
    private Double refundedAmount;
    private PaymentStatus paymentStatus;

    // Customer info
    private UUID customerId;
    private String customerName;
    private String customerAddress;

    // Deliveryman info (if assigned)
    private UUID deliverymanId;
    private String deliverymanName;
    private DeliverymanStatus deliverymanStatus;
    private boolean available;

    // Ordered food items
    private List<FoodItemInBillResponse> orderedItems;

}
