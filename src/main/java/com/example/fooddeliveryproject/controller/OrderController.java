package com.example.fooddeliveryproject.controller;

import com.example.fooddeliveryproject.Entity.DeliverymanDetail;
import com.example.fooddeliveryproject.Entity.OrderFood;
import com.example.fooddeliveryproject.Enum.OrderStatus;
import com.example.fooddeliveryproject.Enum.PaymentMode;
import com.example.fooddeliveryproject.Enum.PaymentStatus;
import com.example.fooddeliveryproject.ExceptionHandling.ConstraintValidationException;
import com.example.fooddeliveryproject.RequestBean.CancelOrderDto;
import com.example.fooddeliveryproject.RequestBean.OrderRequestBean;
import com.example.fooddeliveryproject.RequestBean.PlaceOrderRequest;
import com.example.fooddeliveryproject.ResponseBean.DeliverymanResponseBean;
import com.example.fooddeliveryproject.ResponseBean.OrderResponseBean;
import com.example.fooddeliveryproject.repository.OrderRepository;
import com.example.fooddeliveryproject.service.DeliverymanDetailService;
import com.example.fooddeliveryproject.service.FoodService;
import com.example.fooddeliveryproject.service.OrderFoodService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/order")
public class OrderController {

    private final OrderFoodService orderfoodService;
    private final DeliverymanDetailService deliverymanDetailService;
    private final OrderRepository orderRepository;
    private final FoodService foodService;

    // Get order by ID
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderResponseBean> getOrderById(@PathVariable UUID orderId) {
        OrderResponseBean response = orderfoodService.getOrderById(orderId);
        return ResponseEntity.ok(response);
    }

    // Get all orders
    @GetMapping
    public PageImpl<OrderResponseBean> getAllOrders(Pageable pageable) {
        return orderfoodService.getAllOrders(pageable);
    }

    // Update order status
    @PutMapping("/{orderId}/status")
    public ResponseEntity<OrderResponseBean> updateOrderStatus(
            @PathVariable UUID orderId,
            @RequestParam OrderStatus newStatus) {
        OrderResponseBean response = orderfoodService.updateOrderStatus(orderId, newStatus);
        return ResponseEntity.ok(response);
    }
    @PatchMapping("/{orderId}/assign-deliveryman/{deliverymanId}")
    public ResponseEntity<OrderFood> assignDeliveryman(
            @PathVariable UUID orderId,
            @PathVariable UUID deliverymanId) {

        OrderFood updatedOrder = orderfoodService.assignDeliverymanToOrder(orderId, deliverymanId);
        return ResponseEntity.ok(updatedOrder);
    }

    // Delete order
    @DeleteMapping("/{orderId}")
    public ResponseEntity<String> deleteOrder(@PathVariable UUID orderId) {
        orderfoodService.deleteOrder(orderId);
        return ResponseEntity.ok("Order deleted successfully");
    }
    @PostMapping("/assign/{orderId}")
    public ResponseEntity<OrderFood> assignOrder(@Valid @PathVariable UUID orderId) {
        OrderFood order = deliverymanDetailService.assignOrderToDeliveryman(
                deliverymanDetailService.orderRepository.findById(orderId)
                        .orElseThrow(() -> new ConstraintValidationException("error","Order not found"))
        );
        return ResponseEntity.ok(order);
    }

    // Mark order as delivered
    @PostMapping("/deliver/{orderId}")
    public ResponseEntity<OrderFood> deliverOrder(@Valid @PathVariable UUID orderId) {
        return ResponseEntity.ok(deliverymanDetailService.markOrderAsDelivered(orderId));
    }
@PostMapping("/create/{customerId}")
public ResponseEntity<OrderResponseBean> createOrder(@Valid
        @PathVariable UUID customerId,
        @RequestBody OrderRequestBean request){
    return ResponseEntity.ok(orderfoodService.createOrder(customerId, request));
}

    @PutMapping("/cancel/{orderId}")
    public ResponseEntity<CancelOrderDto> cancelOrder(@PathVariable UUID orderId) {
        try {
            CancelOrderDto response = orderfoodService.cancelOrder(orderId);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new CancelOrderDto());
        }
    }

    @PutMapping("/deliver/{orderId}")
    public ResponseEntity<OrderResponseBean> markDelivered(@PathVariable UUID orderId){
        OrderFood delivered = orderfoodService.markDelivered(orderId);
        return ResponseEntity.ok(OrderResponseBean.builder()
                .orderId(delivered.getId())
                .orderStatus(delivered.getOrderStatus())
                .build());
    }
@PostMapping("/place")
public ResponseEntity<OrderResponseBean> placeOrder(@Valid @RequestBody PlaceOrderRequest request) {
    try {
        OrderResponseBean order = orderfoodService.placeOrder(request);
        return ResponseEntity.ok(order);
    } catch (RuntimeException e) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(null); // or return a custom error response
    }
}
    @GetMapping("/filter-orders")
    public ResponseEntity<List<OrderResponseBean>> filterOrders(
            @RequestParam(required = false) UUID orderId,
            @RequestParam(required = false) String customerName,
            @RequestParam(required = false) String customerPhone,
            @RequestParam(required = false) Double minTotalPrice,
            @RequestParam(required = false) Double maxTotalPrice,
            @RequestParam(required = false) OrderStatus orderStatus,
            @RequestParam(required = false) String foodName,
            @RequestParam(required = false) Double minFoodPrice,
            @RequestParam(required = false) Double maxFoodPrice,
            @RequestParam(required = false) Double minBillAmount,
            @RequestParam(required = false) Double maxBillAmount,
            @RequestParam(required = false) PaymentMode paymentMode,
            @RequestParam(required = false) PaymentStatus paymentStatus,
            @RequestParam(required = false) String deliverymanName,
            @RequestParam(required = false) String deliveryStatus
    ) {
        return ResponseEntity.ok(
                orderfoodService.filterOrders(orderId, customerName, customerPhone, minTotalPrice, maxTotalPrice,
                        orderStatus, foodName, minFoodPrice, maxFoodPrice, minBillAmount, maxBillAmount,
                        paymentMode, paymentStatus, deliverymanName, deliveryStatus)
        );
    }
    @PostMapping("/orders/{orderId}/confirm")
    public ResponseEntity<OrderResponseBean> confirmOrder(@Valid @PathVariable UUID orderId) {
        OrderFood order = deliverymanDetailService.confirmOrder(orderId);

        DeliverymanDetail dm = order.getDeliverymanDetail();

        OrderResponseBean response = OrderResponseBean.builder()
                .orderId(order.getId())
                .customerName(order.getCustomerName())
                .totalPrice(order.getTotal_price())
                .orderStatus(order.getOrderStatus())
                .locationCal(order.getLocationCal())
                .deliveryman(dm != null ? DeliverymanResponseBean.builder()
                        .id(dm.getId())
                        .deliveryman_name(dm.getDeliveryman_name())
                        .deliveryman_phone(dm.getDeliveryman_phone())
                        .deliveryman_email(dm.getDeliveryman_email())
                        .deliveryman_address(dm.getDeliveryman_address())
                        .status(dm.getStatus())
                        .build() : null)
                .build();

        return ResponseEntity.ok(response);
    }
        // Apply discount before payment
        @PutMapping("/{orderId}/discount")
        public ResponseEntity<OrderResponseBean> applyDiscount(
                @PathVariable UUID orderId,
                @RequestParam(required = false) Double discountValue // optional (manual discount)
        ) {
            OrderResponseBean response = orderfoodService.applyDiscount(orderId, discountValue);
            return ResponseEntity.ok(response);

    }



}


