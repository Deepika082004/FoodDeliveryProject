package com.example.fooddeliveryproject.controller;

import com.example.fooddeliveryproject.Entity.DeliverymanDetail;
import com.example.fooddeliveryproject.Entity.FoodCustomer;
import com.example.fooddeliveryproject.Enum.DeliverymanStatus;
import com.example.fooddeliveryproject.ExceptionHandling.ConstraintValidationException;
import com.example.fooddeliveryproject.RequestBean.DeliverymanDetailsRequestBean;
import com.example.fooddeliveryproject.RequestBean.DeliverymanFilterRequest;
import com.example.fooddeliveryproject.ResponseBean.DeliverymanResponseBean;
import com.example.fooddeliveryproject.ResponseBean.OrderResponseBean;
import com.example.fooddeliveryproject.repository.CustomerRepository;
import com.example.fooddeliveryproject.repository.DeliverymanDetailsRepository;
import com.example.fooddeliveryproject.repository.OrderRepository;
import com.example.fooddeliveryproject.service.DeliverymanDetailService;
import com.example.fooddeliveryproject.service.FoodDeliveryService;
import com.example.fooddeliveryproject.service.OrderFoodService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/deliverymanDetails")
public class DeliverymanDetailController {
    private final DeliverymanDetailService deliverymanService;
    private final DeliverymanDetailsRepository deliverymanDetailsRepository;
    private final FoodDeliveryService foodDeliveryService;
    private final OrderFoodService orderFoodService;

    @PostMapping
    public ResponseEntity<DeliverymanResponseBean> createDeliveryman(
            @Valid @RequestBody DeliverymanDetailsRequestBean request) {
        return ResponseEntity.ok(deliverymanService.createDeliveryman(request));
    }

    @GetMapping
    public PageImpl<DeliverymanResponseBean> getAllDeliverymen(Pageable pageable) {
        return deliverymanService.getAllDeliverymen(pageable);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeliverymanResponseBean> getDeliverymanById(@PathVariable UUID id) {
        return ResponseEntity.ok(deliverymanService.getDeliverymanById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DeliverymanResponseBean> updateDeliveryman(
            @PathVariable UUID id,
            @Valid @RequestBody DeliverymanDetailsRequestBean request) {
        return ResponseEntity.ok(deliverymanService.updateDeliveryman(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteDeliveryman(@PathVariable UUID id) {
        deliverymanService.deleteDeliveryman(id);
        return ResponseEntity.ok("Deliveryman deleted successfully");
    }
    @GetMapping("/available-high-rated")
    public List<DeliverymanResponseBean> getAvailableHighRatedDeliverymen(
            @RequestParam(defaultValue = "4.0") double minRating,
            @RequestParam(required = false) Boolean available,   // ✅ take available from request
            @RequestParam(required = false) DeliverymanStatus status) {

        return deliverymanService.getAvailableHighRatedDeliverymen(minRating, available, status);
    }

    @GetMapping("/{deliverymanId}/nearby-customers")
    public ResponseEntity<List<FoodCustomer>> getNearbyCustomers(
            @PathVariable UUID deliverymanId,
            @RequestParam(defaultValue = "5") double maxDistanceKm) {
        DeliverymanDetail deliveryman = deliverymanDetailsRepository.findById(deliverymanId)
                .orElseThrow(() -> new ConstraintValidationException("Error", "Deliveryman not found"));
        return ResponseEntity.ok(foodDeliveryService.getNearbyCustomers(deliveryman, maxDistanceKm));
    }
    @PutMapping("/{orderId}/delivery-response")
    public ResponseEntity<OrderResponseBean> deliveryResponse(
            @PathVariable UUID orderId,
            @RequestParam UUID deliverymanId,
            @RequestParam boolean accepted) {

        OrderResponseBean response = orderFoodService.handleDeliveryResponse(orderId, deliverymanId, accepted);
        return ResponseEntity.ok(response);
    }
    @GetMapping("/filter")
    public ResponseEntity<List<DeliverymanDetail>> filterDeliverymenGet(
            @RequestParam(required = false) Boolean available,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String deliveryman_name,
            @RequestParam(required = false) String deliveryman_phone,
            @RequestParam(required = false) String deliveryman_email,
            @RequestParam(required = false) String deliveryman_address,
            @RequestParam(required = false) String licenceNo,
            @RequestParam(required = false) Double latitude,
            @RequestParam(required = false) Double longitude,
            @RequestParam(required = false) Double radiusInKm
    ) {
        DeliverymanFilterRequest filter = DeliverymanFilterRequest.builder()
                .available(available)
                .status(status != null ? Enum.valueOf(com.example.fooddeliveryproject.Enum.DeliverymanStatus.class, status) : null)
                .name(deliveryman_name)
                .phone(deliveryman_phone)
                .email(deliveryman_email)
                .address(deliveryman_address)
                .licenceNo(licenceNo)
                .latitude(latitude)
                .longitude(longitude)
                .radiusInKm(radiusInKm)
                .build();

        List<DeliverymanDetail> result = deliverymanService.filterDeliverymen(filter);
        return ResponseEntity.ok(result);
    }
}
