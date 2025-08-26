package com.example.fooddeliveryproject.service;

import com.example.fooddeliveryproject.Entity.*;
import com.example.fooddeliveryproject.Enum.DeliverymanStatus;
import com.example.fooddeliveryproject.Enum.OrderStatus;
import com.example.fooddeliveryproject.Enum.PaymentStatus;
import com.example.fooddeliveryproject.ExceptionHandling.ConstraintValidationException;
import com.example.fooddeliveryproject.RequestBean.DeliveryRatingRequestBean;
import com.example.fooddeliveryproject.RequestBean.DeliveryRequestBean;
import com.example.RequestBean.DeliverymanRatingDto;
//import com.example.fooddeliveryproject.RequestBean.DistanceUtils;
import com.example.fooddeliveryproject.ResponseBean.*;
import com.example.fooddeliveryproject.repository.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DeliveryService {
    private final DeliveryRepository deliveryRepository;
    private final DeliverymanRatingRepository deliverymanRatingRepository;
    private final DeliverymanDetailsRepository deliverymanDetailsRepository;
    private final OrderRepository orderRepository;
    private final FoodRepository foodRepository;
    private final CustomerRepository customerRepository;
//    public DeliveryRatingResponseBean rateDeliveryMan(UUID customerId, DeliveryRatingRequestBean request) {
//        // Check if deliveryman exists
//        DeliverymanDetail deliveryman = deliverymanDetailsRepository.findById(request.getDeliverymanDetailId())
//                .orElseThrow(() -> new ConstraintValidationException("Error","Deliveryman not found"));
//
//        // Check if customer exists
//        FoodCustomer customer = customerRepository.findById(customerId)
//                .orElseThrow(() -> new ConstraintValidationException("Error","Customer not found"));
//
//        // Save rating
//        DeliverymanRating rating = DeliverymanRating.builder()
//                .deliverymanDetail(deliveryman)
//                .rating(request.getRating())
//                .feedback(request.getFeedback())
//                .build();
//
//        deliverymanRatingRepository.save(rating);
//
//        // Build response
//        return DeliveryRatingResponseBean.builder()
//                //.message("Rating submitted successfully")
//                .deliverymanName(deliveryman.getDeliveryman_name())   // assuming you have `name` in DeliverymanDetail
//                .rating(String.valueOf(rating.getRating()))
//                .feedback(rating.getFeedback())
//                .build();
//    }
        // Fetch ratings matching the given rating
        public DeliveryResponseBean createDelivery(DeliveryRequestBean request) {
            FoodCustomer customer = customerRepository.findById(request.getCustomerId())
                    .orElseThrow(() -> new ConstraintValidationException("Error","Customer not found"));

            Food food = foodRepository.findById(request.getFoodId())
                    .orElseThrow(() -> new ConstraintValidationException("Error","Food not found"));

            DeliverymanDetail deliverymanDetail = null;
            if (request.getDeliverymanDetailId() != null) {
                deliverymanDetail = deliverymanDetailsRepository.findById(request.getDeliverymanDetailId())
                        .orElseThrow(() -> new ConstraintValidationException("Error","Deliveryman not found"));
            }

            Delivery delivery = Delivery.builder()
                    .foodcustomer(customer)
                    .food_name(food.getFoodName())
                    .customer_name(customer.getCustomerName())
                    .email(customer.getEmail())
                    .mobile_phone(customer.getMobile_no())
                    .deliverymanDetail(deliverymanDetail)
                    .build();

            Delivery savedDelivery = deliveryRepository.save(delivery);

            return mapToResponse(savedDelivery, customer, food, deliverymanDetail);
        }

    // ✅ Get all deliveries
    public PageImpl<DeliveryResponseBean> getAllDeliveries(Pageable pageable) {
        Page<Delivery> pageResult = deliveryRepository.findAll(pageable); // fetch paginated data

        List<DeliveryResponseBean> deliveryList = pageResult.getContent().stream()
                .map(d -> mapToResponse(d, d.getFoodcustomer(), d.getFood(), d.getDeliverymanDetail()))
                .collect(Collectors.toList());

        return new PageImpl<>(deliveryList, pageable, pageResult.getTotalElements());
    }

    // ✅ Get delivery by ID
    public Optional<DeliveryResponseBean> getDeliveryById(UUID id) {
        return deliveryRepository.findById(id)
                .map(d -> mapToResponse(d, d.getFoodcustomer(), d.getFood(), d.getDeliverymanDetail()));
    }

    // ✅ Update delivery
    public DeliveryResponseBean updateDelivery(UUID id, DeliveryRequestBean request) {
        Delivery delivery = deliveryRepository.findById(id)
                .orElseThrow(() -> new ConstraintValidationException("Error","Delivery not found with id " + id));

        FoodCustomer customer = customerRepository.findById(request.getCustomerId())
                .orElseThrow(() -> new ConstraintValidationException("Error","Customer not found"));

        Food food = foodRepository.findById(request.getFoodId())
                .orElseThrow(() -> new ConstraintValidationException("Error","Food not found"));

        DeliverymanDetail deliverymanDetail = null;
        if (request.getDeliverymanDetailId() != null) {
            deliverymanDetail = deliverymanDetailsRepository.findById(request.getDeliverymanDetailId())
                    .orElseThrow(() -> new ConstraintValidationException("error","Deliveryman not found"));
        }

        delivery.setFoodcustomer(customer);
        delivery.setFood_name(food.getFoodName());
        delivery.setCustomer_name(customer.getCustomerName());
        delivery.setEmail(customer.getEmail());
        delivery.setMobile_phone(customer.getMobile_no());
        delivery.setDeliverymanDetail(deliverymanDetail);

        Delivery updatedDelivery = deliveryRepository.save(delivery);

        return mapToResponse(updatedDelivery, customer, food, deliverymanDetail);
    }

    // ✅ Delete delivery
    public void deleteDelivery(UUID id) {
        Delivery delivery = deliveryRepository.findById(id)
                .orElseThrow(() -> new ConstraintValidationException("Error","Delivery not found with id " + id));
        deliveryRepository.delete(delivery);
    }

    // ✅ Rate Deliveryman
    public DeliveryRatingResponseBean rateDeliveryMan(UUID customerId, DeliverymanRatingDto dto) {
        FoodCustomer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new ConstraintValidationException("Error","Customer not found"));

        DeliverymanDetail deliverymanDetail = deliverymanDetailsRepository.findById(dto.getId())
                .orElseThrow(() -> new ConstraintValidationException("Error","Deliveryman not found"));

        DeliverymanRating rating = DeliverymanRating.builder()
                .deliverymanDetail(deliverymanDetail)
                .rating(Integer.parseInt(dto.getRating()))
                .feedback(dto.getFeedback())
                .build();

        DeliverymanRating savedRating = deliverymanRatingRepository.save(rating);

        return DeliveryRatingResponseBean.builder()
                .ratingId(savedRating.getId())
                .deliverymanId(deliverymanDetail.getId())
                .deliverymanName(deliverymanDetail.getDeliveryman_name())
                .rating(String.valueOf(savedRating.getRating()))
                .feedback(savedRating.getFeedback())
                .build();
    }

    // ✅ Get deliverymen by rating
    public List<DeliveryResponseBean> getDeliverymenByRating(int ratingValue) {
        return deliverymanRatingRepository.findByRating(ratingValue)
                .stream()
                .map(r -> mapToResponse(r.getDeliverymanDetail().getDelivery(),
                        r.getDeliverymanDetail().getDelivery().getFoodcustomer(),
                        r.getDeliverymanDetail().getDelivery().getFood(),
                        r.getDeliverymanDetail()))
                .toList();
    }

    // ✅ Mapper (Entity → ResponseBean)
    private DeliveryResponseBean mapToResponse(Delivery delivery, FoodCustomer customer, Food food, DeliverymanDetail deliverymanDetail) {
        return DeliveryResponseBean.builder()
                .deliveryId(delivery.getDelivery_id())
                .customerId(customer.getId())
                .customerName(customer.getCustomerName())
                .customerEmail(customer.getEmail())
                .customerPhone(customer.getMobile_no())
                .foodId(food.getFood_id())
                .foodName(food.getFoodName())
                .foodPrice(food.getFoodPrice())
                .deliverymanDetailId(deliverymanDetail != null ? deliverymanDetail.getId() : null)
                .deliverymanName(deliverymanDetail != null ? deliverymanDetail.getDeliveryman_name() : null)
                .deliverymanPhone(deliverymanDetail != null ? deliverymanDetail.getDelivery().getMobile_phone() : null)
                .build();
    }
//    @Transactional
//    public OrderFood markOrderAsDelivered(UUID orderId, UUID deliverymanId) {
//        // Fetch the order
//        OrderFood order = orderRepository.findById(orderId)
//                .orElseThrow(() -> new ConstraintValidationException("Error","Order not found"));
//
//        // Check if order is confirmed
//        if (order.getOrderStatus() != OrderStatus.PICKED) {
//            throw new ConstraintValidationException("Error","Only confirmed orders can be delivered");
//        }
//
//        // Fetch deliveryman (optional validation)
//        DeliverymanDetail deliveryman = deliverymanDetailsRepository.findById(deliverymanId)
//                .orElseThrow(() -> new ConstraintValidationException("error","Deliveryman not found"));
//
//        // Update order status
//        order.setOrderStatus(OrderStatus.DELIVERED);
//
//        // Assign deliveryman (optional)
//        order.setDeliverymanDetail(deliveryman);
//
//
//        // ✅ Update payment status
//        order.setPaymentMode(order.getPaymentMode());
//
//        order.setPaymentStatus(PaymentStatus.PAID);
//
//
//        return orderRepository.save(order);
//    }
@Transactional
public DeliveredOrderResponse markOrderAsDelivered(UUID orderId, UUID deliverymanId) {
    // Fetch the order
    OrderFood order = orderRepository.findById(orderId)
            .orElseThrow(() -> new ConstraintValidationException("Error", "Order not found"));

    if (order.getOrderStatus() != OrderStatus.PICKED) {
        throw new ConstraintValidationException("Error", "Only confirmed orders can be delivered");
    }

    // Fetch deliveryman
    DeliverymanDetail deliveryman = deliverymanDetailsRepository.findById(deliverymanId)
            .orElseThrow(() -> new ConstraintValidationException("error", "Deliveryman not found"));

    // Update order
    order.setOrderStatus(OrderStatus.DELIVERED);
    order.setDeliverymanDetail(deliveryman);
    order.setPayment(order.getPayment());

    order.setPaymentStatus(PaymentStatus.PAID);
    deliveryman.setStatus(DeliverymanStatus.AVAILABLE);
    deliveryman.setAvailable(true);

    // Assign deliveryman to order
    order.setDeliverymanDetail(deliveryman);

    // Save both
    deliverymanDetailsRepository.save(deliveryman);
    orderRepository.save(order);

    orderRepository.save(order);

    return mapToResponseDto(order);
}

    private DeliveredOrderResponse mapToResponseDto(OrderFood order) {
        return DeliveredOrderResponse.builder()
                .orderId(order.getId())
                .customerName(order.getCustomerName())
                .totalPrice(order.getTotal_price())
                .discountAmount(order.getDiscountAmount())
                .finalAmount(order.getFinalAmount())
                .orderStatus(order.getOrderStatus())
                .paymentStatus(order.getPaymentStatus())
                .paymentMode(order.getPaymentMode())

                // Deliveryman
                .deliveryman(order.getDeliverymanDetail() != null ? DeliverymanResponseBean.builder()
                        .id(order.getDeliverymanDetail().getId())
                        .deliveryman_name(order.getDeliverymanDetail().getDeliveryman_name())
                        .deliveryman_phone(order.getDeliverymanDetail().getDeliveryman_phone())
                        .deliveryman_email(order.getDeliverymanDetail().getDeliveryman_email())
                        .deliveryman_address(order.getDeliverymanDetail().getDeliveryman_address())
                        .available(order.getDeliverymanDetail().getAvailable())
                        .build() : null)

                // Foods
                .foods(order.getFoods().stream().map(f -> FoodItemInBillResponse.builder()
                        .FoodName(f.getFoodName())
                        .FoodPrice(f.getFoodPrice())
                        .build()).toList())

                // Bill
                .bill(order.getBill() != null ? BillResponseBean.builder()
                        .billId(order.getBill().getBill_id())
                        .totalAmount(order.getTotal_price())
                        .build() : null)

                // Payment
                .payment(order.getPayment() != null ? PaymentResponseBean.builder()
                        .paymentId(order.getPayment().getId())
                        .paymentStatus(order.getPayment().getPaymentStatus())
                        .paymentMode(order.getPayment().getPaymentMode())
                        .build() : null)
                .build();
    }


}
