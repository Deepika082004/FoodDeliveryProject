package com.example.fooddeliveryproject.controller;

import com.example.RequestBean.DeliverymanRatingDto;
import com.example.fooddeliveryproject.Entity.OrderFood;
import com.example.fooddeliveryproject.RequestBean.DeliveryRatingRequestBean;
import com.example.fooddeliveryproject.RequestBean.DeliveryRequestBean;
import com.example.fooddeliveryproject.ResponseBean.DeliveredOrderResponse;
import com.example.fooddeliveryproject.ResponseBean.DeliveryRatingResponseBean;
import com.example.fooddeliveryproject.ResponseBean.DeliveryResponseBean;
import com.example.fooddeliveryproject.service.DeliveryRatingService;
import com.example.fooddeliveryproject.service.DeliveryService;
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
@RequestMapping("/delivery")
public class DeliveryController {
    private final OrderFoodService orderFoodService;
    private final DeliveryService deliveryService;
    private final DeliveryRatingService deliveryRatingService;

    @PostMapping
    public ResponseEntity<DeliveryResponseBean> createDelivery(@Valid @RequestBody DeliveryRequestBean request) {
        DeliveryResponseBean response = deliveryService.createDelivery(request);
        return ResponseEntity.ok(response);
    }

    // ✅ Get all deliveries
    @GetMapping
    public PageImpl<DeliveryResponseBean> getAllDeliveries(Pageable pageable) {
        return deliveryService.getAllDeliveries(pageable);
    }


    // ✅ Get delivery by ID
    @GetMapping("/{id}")
    public ResponseEntity<DeliveryResponseBean> getDeliveryById(@PathVariable UUID id) {
        return deliveryService.getDeliveryById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // ✅ Update delivery
    @PutMapping("/{id}")
    public ResponseEntity<DeliveryResponseBean> updateDelivery(
            @PathVariable UUID id,
            @RequestBody DeliveryRequestBean request) {
        DeliveryResponseBean response = deliveryService.updateDelivery(id, request);
        return ResponseEntity.ok(response);
    }

    // ✅ Delete delivery
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteDelivery(@PathVariable UUID id) {
        deliveryService.deleteDelivery(id);
        return ResponseEntity.ok("Delivery deleted successfully");
    }

    // ✅ Rate Deliveryman
    @PostMapping("/rate/{id}")
    public ResponseEntity<DeliveryRatingResponseBean> rateDeliveryMan(@Valid
            @PathVariable UUID id,
            @RequestBody DeliverymanRatingDto dto) {

        DeliveryRatingResponseBean response = deliveryService.rateDeliveryMan(id, dto);
        return ResponseEntity.ok(response);
    }

    // ✅ Get top-rated deliverymen
    @GetMapping("/top-rated")
    public ResponseEntity<List<DeliveryResponseBean>> getTopRatedDeliverymen(@RequestParam int rating) {
        return ResponseEntity.ok(deliveryService.getDeliverymenByRating(rating));
    }
    @GetMapping("/rating")
    public ResponseEntity<List<DeliveryResponseBean>> getDeliverymenByRating(
            @RequestParam int rating) {
        List<DeliveryResponseBean> deliverymen = deliveryService.getDeliverymenByRating(rating);
        return ResponseEntity.ok(deliverymen);
    }
    @PutMapping("/{orderId}/deliver")
    public ResponseEntity<DeliveredOrderResponse> deliverOrder(
            @PathVariable UUID orderId,
            @RequestParam UUID deliverymanId) {
        return ResponseEntity.ok(deliveryService.markOrderAsDelivered(orderId, deliverymanId));
    }


}
