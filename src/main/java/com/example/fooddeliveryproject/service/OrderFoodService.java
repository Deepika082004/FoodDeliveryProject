package com.example.fooddeliveryproject.service;


import com.example.fooddeliveryproject.Entity.*;
import com.example.fooddeliveryproject.Enum.DeliverymanStatus;
import com.example.fooddeliveryproject.Enum.OrderStatus;
//import com.example.fooddeliveryproject.RequestBean.DistanceUtils;
import com.example.fooddeliveryproject.Enum.PaymentMode;
import com.example.fooddeliveryproject.Enum.PaymentStatus;
import com.example.fooddeliveryproject.ExceptionHandling.ConstraintValidationException;
import com.example.fooddeliveryproject.RequestBean.CancelOrderDto;
import com.example.fooddeliveryproject.RequestBean.OrderItemRequest;
import com.example.fooddeliveryproject.RequestBean.OrderRequestBean;
import com.example.fooddeliveryproject.RequestBean.PlaceOrderRequest;
import com.example.fooddeliveryproject.ResponseBean.*;
import com.example.fooddeliveryproject.repository.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.*;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderFoodService {
    private final CustomerRepository foodCustomerRepository;
    private final FoodRepository foodRepository;
    private final OrderRepository orderFoodRepository;
    private final BillRepository billRepository;
    private final DeliveryRepository deliveryRepository;
    private final HotelRepository hotelRepository;
    private final CustomerRepository customerRepository;
    private final DeliverymanDetailsRepository deliverymanDetailsRepository;
    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    @PersistenceContext
    private EntityManager entityManager;
    private OrderResponseBean toResponse(OrderFood order) {
        List<String> foodNames = Optional.ofNullable(order.getFoods())
                .orElse(List.of())
                .stream()
                .map(Food::getFoodName)
                .toList();

        DeliverymanDetail deliveryman = order.getDeliverymanDetail();
        double totalPrice = order.getFoods().stream()
                .mapToDouble(Food::getFoodPrice)
                .sum();

        double gst = totalPrice * 0.05; // 5% GST
        double totalWithGst = totalPrice + gst;

        double finalAmount = totalWithGst - order.getDiscountAmount();


        return OrderResponseBean.builder()
                .orderId(order.getId())
                .orderStatus(order.getOrderStatus())
                .customerId(order.getFoodcustomer() != null ? order.getFoodcustomer().getId() : null)
                .customerName(order.getFoodcustomer() != null ? order.getFoodcustomer().getCustomerName() : null)
                .customerPhone(order.getFoodcustomer() != null ? order.getFoodcustomer().getMobile_no() : null)
//                .hotelId(order.getHotel() != null ? order.getHotel().getId() : null)
//                .hotelName(order.getHotel() != null ? order.getHotel().getHotel_name() : null)
//                .hotelAddress(order.getHotel() != null ? order.getHotel().getHotel_address() : null)
                .foodNames(foodNames)
                .totalPrice(order.getTotal_price())
                .billId(order.getBill() != null ? order.getBill().getBill_id() : null)
                .deliveryManId(deliveryman != null ? deliveryman.getId() : null)
                .deliveryManName(deliveryman != null ? deliveryman.getDeliveryman_name() : "Not assigned")
                .deliveryManPhone(deliveryman != null ? deliveryman.getDeliveryman_phone() : "-")
                .build();
    }



    // Get Order by ID
    public OrderResponseBean getOrderById(UUID orderId) {
        OrderFood order = orderFoodRepository.findById(orderId)
                .orElseThrow(() -> new ConstraintValidationException("Error","Order not found"));
        return toResponse(order);
    }

    // Get all orders
    public PageImpl<OrderResponseBean> getAllOrders(Pageable pageable) {
        Page<OrderFood> pageResult = orderFoodRepository.findAll(pageable);

        List<OrderResponseBean> ordersList = pageResult.getContent().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());

        return new PageImpl<>(ordersList, pageable, pageResult.getTotalElements());
    }


    // Update Order Status
    public OrderResponseBean updateOrderStatus(UUID orderId, OrderStatus newStatus) {
        OrderFood order = orderFoodRepository.findById(orderId)
                .orElseThrow(() -> new ConstraintValidationException("Error","Order not found"));
        order.setOrderStatus(newStatus);
        return toResponse(orderFoodRepository.save(order));
    }

    // Delete Order
    public void deleteOrder(UUID orderId) {
        OrderFood order = orderFoodRepository.findById(orderId)
                .orElseThrow(() -> new ConstraintValidationException("Error","Order not found"));
        orderFoodRepository.delete(order);
    }
    public OrderFood createOrderByFoodNames(UUID customerId, UUID hotelId, List<String> foodNames, String orderStatus) {
        // Fetch customer
        FoodCustomer customer = foodCustomerRepository.findById(customerId)
                .orElseThrow(() -> new ConstraintValidationException("Error","Customer not found"));

        // Fetch hotel
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ConstraintValidationException("Error","Hotel not found"));

        // Fetch foods by name and hotel
        List<Food> foods = foodRepository.findByFoodNameInAndHotelId(foodNames, hotelId);

        if (foods.isEmpty()) {
            throw new ConstraintValidationException("Error","No valid food items found in this hotel");
        }

        // Optional: check for missing foods
        List<String> foundFoodNames = foods.stream().map(Food::getFoodName).toList();
        List<String> missingFoods = foodNames.stream()
                .filter(name -> !foundFoodNames.contains(name))
                .toList();
        if (!missingFoods.isEmpty()) {
            throw new ConstraintValidationException("Error","These foods are not available in the selected hotel: " + missingFoods);
        }

        // Calculate total price + GST
        Double totalPrice = foods.stream().mapToDouble(f -> f.getFoodPrice() != null ? f.getFoodPrice() : 0.0).sum();
        Double gst = totalPrice * 0.05;
        Double totalAmountWithGST = totalPrice + gst;

        // Create bill
        Bill bill = new Bill();
        bill.setCustomerPhone(customer.getMobile_no());
        bill.setCustomerName(customer.getCustomerName());
        bill.setTotalAmount(totalAmountWithGST);
        bill.setGst(gst);
        Bill savedBill = billRepository.save(bill);

        // Convert orderStatus String to Enum
        OrderStatus status = OrderStatus.valueOf(orderStatus.toUpperCase());

        // Create order
        OrderFood order = new OrderFood();
        order.setFoodcustomer(customer);
        order.setFoods(foods);
       // order.setHotel(hotel);
        order.setOrderStatus(status);
        order.setTotal_price(totalPrice);
        order.setBill(savedBill);
        order.setCustomerName(customer.getCustomerName());

        return orderFoodRepository.save(order);
    }
    public OrderFood assignDeliverymanToOrder(UUID orderId, UUID id) {
        // Fetch the order
        OrderFood order = orderFoodRepository.findById(orderId)
                .orElseThrow(() -> new ConstraintValidationException("Error","Order not found"));

        // Fetch the deliveryman
        DeliverymanDetail deliveryman = deliverymanDetailsRepository.findById(id)
                .orElseThrow(() -> new ConstraintValidationException("Error","Deliveryman not found"));

        // Check if deliveryman is available
        if (!deliveryman.isAvailable()) {
            throw new ConstraintValidationException("Error","Deliveryman is not available");
        }

        // Assign deliveryman to order
        order.setDeliverymanDetail(deliveryman);
        order.setOrderStatus(OrderStatus.CONFIRMED);

        // Link order in deliveryman entity
        deliveryman.setOrderFood(order);
        deliveryman.setAvailable(false);   // Mark as assigned
        deliveryman.setStatus(DeliverymanStatus.ASSIGNED);

        // Save both entities
        deliverymanDetailsRepository.save(deliveryman);
        return orderFoodRepository.save(order);
    }



    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        // Haversine formula or simple Euclidean distance
        double dx = lat1 - lat2;
        double dy = lon1 - lon2;
        return Math.sqrt(dx * dx + dy * dy);
    }
    public OrderResponseBean createOrder(UUID customerId, OrderRequestBean request) {
        FoodCustomer customer = foodCustomerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        Hotel hotel = hotelRepository.findById(request.getHotelId())
                .orElseThrow(() -> new RuntimeException("Hotel not found"));

        List<Food> foods = foodRepository.findByFoodNameInAndHotelId(request.getFoodNames(), hotel.getId());
        if(foods.isEmpty()){
            throw new RuntimeException("No valid food items found in this hotel");
        }

        List<String> foundFoodNames = foods.stream().map(Food::getFoodName).toList();
        List<String> missingFoods = request.getFoodNames().stream()
                .filter(name -> !foundFoodNames.contains(name)).toList();
        if(!missingFoods.isEmpty()){
            throw new RuntimeException("Foods not available: " + missingFoods);
        }

        // Calculate total price + GST
        double totalPrice = foods.stream().mapToDouble(f -> f.getFoodPrice() != null ? f.getFoodPrice() : 0.0).sum();
        double gst = totalPrice * 0.05;
        double totalAmountWithGST = totalPrice + gst;

        // Create Bill
        Bill bill = new Bill();
        bill.setCustomerName(customer.getCustomerName());
        bill.setCustomerPhone(customer.getMobile_no());
        bill.setTotalAmount(totalAmountWithGST);
        bill.setGst(gst);
        bill.setPaymentMode(request.getPaymentMode());
        bill.setPaid(true); // Payment done immediately
        Bill savedBill = billRepository.save(bill);

        // Create Order
        OrderFood order = new OrderFood();
        order.setFoodcustomer(customer);
        //order.setHotel(hotel);
        order.setFoods(foods);
        order.setOrderStatus(OrderStatus.CONFIRMED);
        order.setTotal_price(totalPrice);
        order.setBill(savedBill);
        order.setCustomerName(customer.getCustomerName());

        // Assign nearest available deliveryman
        List<DeliverymanDetail> availableDeliverymen = deliverymanDetailsRepository.findByStatus(DeliverymanStatus.AVAILABLE);
        DeliverymanDetail assignedDeliveryman = availableDeliverymen.isEmpty() ? null : availableDeliverymen.get(0);
        if(assignedDeliveryman != null){
            order.setDeliverymanDetail(assignedDeliveryman);
            assignedDeliveryman.setStatus(DeliverymanStatus.BUSY);
            deliverymanDetailsRepository.save(assignedDeliveryman);
        }

        OrderFood savedOrder = orderFoodRepository.save(order);

        // Build Response
        OrderResponseBean.OrderResponseBeanBuilder responseBuilder = OrderResponseBean.builder()
                .orderId(savedOrder.getId())
                .orderStatus(savedOrder.getOrderStatus())
                .customerId(customer.getId())
                .customerName(customer.getCustomerName())
                .customerPhone(customer.getMobile_no())
                .hotelId(hotel.getId())
                .hotelName(hotel.getHotel_name())
                .hotelAddress(hotel.getHotel_address())
                .foodNames(foundFoodNames)
                .totalPrice(totalPrice)
                .gst(gst)
                .totalAmountWithGST(totalAmountWithGST)
                .billId(savedBill.getBill_id())
                .paymentMode(savedBill.getPaymentMode());

        if(assignedDeliveryman != null){
            responseBuilder.deliveryManId(assignedDeliveryman.getId())
                    .deliveryManName(assignedDeliveryman.getDeliveryman_name())
                    .deliveryManPhone(assignedDeliveryman.getDeliveryman_phone());
        }

        return responseBuilder.build();
    }

    // Cancel Order

        @Transactional
        public CancelOrderDto cancelOrder(UUID orderId) {
            // 1. Find the order
            OrderFood order = orderFoodRepository.findById(orderId)
                    .orElseThrow(() -> new RuntimeException("Order not found"));

            if (order.getOrderStatus() == OrderStatus.DELIVERED) {
                throw new RuntimeException("Cannot cancel an order that has already been delivered");
            }
            // 2. Update order status
            order.setOrderStatus(OrderStatus.CANCELLED);


            // 4. Update deliveryman status
            DeliverymanDetail deliveryman = order.getDeliverymanDetail();
            if (deliveryman != null) {
                deliveryman.setAvailable(true); // mark as available
                deliveryman.setStatus(DeliverymanStatus.AVAILABLE); // update enum status
                deliverymanDetailsRepository.saveAndFlush(deliveryman);
            }

            // 5. Save the order
            Payment payments = order.getPayment();
            Double refundedAmount = 0.0;
            if (payments != null && payments.getPaymentStatus() == PaymentStatus.PAID) {
                payments.setPaymentStatus(PaymentStatus.REFUNDED);
                refundedAmount = order.getTotal_price();
                // paymentRepository.save(payment); // optional, transactional will handle it
            }
            List<FoodItemInBillResponse> items = order.getFoods().stream()
                    .map(food -> FoodItemInBillResponse.builder()
                            .FoodName(food.getFoodName())
                            // default since quantity is unknown
                            .FoodPrice(food.getFoodPrice())// same as price
                            .build())
                    .toList();
            // 5. Prepare response
            CancelOrderDto response = new CancelOrderDto();
            response.setOrderId(order.getId());
            response.setOrderStatus(order.getOrderStatus());
            response.setRefundedAmount(refundedAmount);
            response.setPaymentStatus(payments.getPaymentStatus());
            response.setCustomerId(order.getId());
            response.setCustomerName(order.getCustomerName());
            response.setDeliverymanId(order.getDeliverymanDetail().getId());
            response.setDeliverymanName(order.getDeliverymanDetail().getDeliveryman_name());
            response.setDeliverymanStatus(order.getDeliverymanDetail().getStatus());
            response.setAvailable(order.getDeliverymanDetail().getAvailable());
            response.setOrderedItems(items);

            return response;

        }
    // Mark Delivered
    public OrderFood markDelivered(UUID orderId){
        OrderFood order = orderFoodRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        order.setOrderStatus(OrderStatus.DELIVERED);

        if(order.getDeliverymanDetail() != null){
            order.getDeliverymanDetail().setStatus(DeliverymanStatus.AVAILABLE);
            deliverymanDetailsRepository.save(order.getDeliverymanDetail());
        }
        if(order.getPayment().getPaymentMode() == PaymentMode.COD) {
            order.getPayment().setPaymentStatus(PaymentStatus.PAID);
        }

        return orderFoodRepository.save(order);
    }
    public List<OrderFood> filterOrders(
            String orderStatus,      // e.g., "PENDING"
            String customerName,     // Customer name
            UUID hotelId,            // Hotel ID
            String foodName,         // Food name
            Double minPrice,         // Minimum total price
            Double maxPrice          // Maximum total price
    ) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<OrderFood> cq = cb.createQuery(OrderFood.class);
        Root<OrderFood> orderRoot = cq.from(OrderFood.class);

        List<Predicate> predicates = new ArrayList<>();

        // Join relations
        Join<OrderFood, FoodCustomer> customerJoin = orderRoot.join("foodcustomer", JoinType.LEFT);
        Join<OrderFood, Hotel> hotelJoin = orderRoot.join("hotel", JoinType.LEFT);
        Join<OrderFood, Food> foodJoin = orderRoot.join("foods", JoinType.LEFT);

        // Filter by orderStatus
        if (orderStatus != null && !orderStatus.isEmpty()) {
            predicates.add(cb.equal(orderRoot.get("orderStatus"), OrderStatus.valueOf(orderStatus.toUpperCase())));
        }

        // Filter by customerName
        if (customerName != null && !customerName.isEmpty()) {
            predicates.add(cb.like(cb.lower(customerJoin.get("customerName")), "%" + customerName.toLowerCase() + "%"));
        }

        // Filter by hotelId
        if (hotelId != null) {
            predicates.add(cb.equal(hotelJoin.get("id"), hotelId));
        }

        // Filter by foodName
        if (foodName != null && !foodName.isEmpty()) {
            predicates.add(cb.like(cb.lower(foodJoin.get("foodName")), "%" + foodName.toLowerCase() + "%"));
        }

        // Filter by price range
        if (minPrice != null) {
            predicates.add(cb.greaterThanOrEqualTo(orderRoot.get("total_price"), minPrice));
        }
        if (maxPrice != null) {
            predicates.add(cb.lessThanOrEqualTo(orderRoot.get("total_price"), maxPrice));
        }

        // Build query
        cq.select(orderRoot).distinct(true); // prevent duplicates due to joins
        cq.where(predicates.toArray(new Predicate[0]));

        return entityManager.createQuery(cq).getResultList();
    }
//    @Transactional
//    public OrderResponseBean placeOrder(PlaceOrderRequest request) {
//        FoodCustomer customer = customerRepository.findById(request.getCustomerId())
//                .orElseThrow(() -> new ConstraintValidationException("Error","Customer not found"));
//
//        List<Food> orderedFoods = new ArrayList<>();
//        double totalPrice = 0.0;
//
//        for (OrderItemRequest item : request.getItems()) {
//            Food food = foodRepository.findById(item.getFoodId())
//                    .orElseThrow(() -> new ConstraintValidationException("Error","Food not found"));
//            orderedFoods.add(food);
//            totalPrice += food.getFoodPrice() * item.getQuantity();
//        }
//
//        OrderFood order = OrderFood.builder()
//                .customerName(customer.getCustomerName())
//                .foodcustomer(customer)
//                .foods(orderedFoods)
//                .total_price(totalPrice)
//                .orderStatus(OrderStatus.PENDING)
//                .locationCal(customer.getLocationCal())
//                .build();
//
//        order = orderFoodRepository.save(order);
//
//        Bill bill = Bill.builder()
//                .CustomerName(customer.getCustomerName())
//                .foodcustomer(customer)
//                .order(order)
//                .build();
//
//        order.setBill(bill);
//        billRepository.save(bill);
//
//        return toResponse(order);
//    }
@Transactional
public OrderResponseBean placeOrder(PlaceOrderRequest request) {
    FoodCustomer customer = customerRepository.findById(request.getCustomerId())
            .orElseThrow(() -> new ConstraintValidationException("Error","Customer not found"));

    // Build the order first (single instance!)
    OrderFood order = OrderFood.builder()
            .foodcustomer(customer)
            .customerName(customer.getCustomerName())
            .orderStatus(OrderStatus.PENDING)
            .locationCal(customer.getLocationCal())
            .orderItems(new ArrayList<>())
            .build();

    double totalPrice = 0.0;
    List<Food> foods = new ArrayList<>();

    for (OrderItemRequest it : request.getItems()) {
        Food food = foodRepository.findById(it.getFoodId())
                .orElseThrow(() -> new ConstraintValidationException("Error","Food not found"));

        OrderFoodItem item = OrderFoodItem.builder()
                .order(order)        // ✅ link to the SAME order
                .food(food)
                .quantity(it.getQuantity())
                .build();

        order.getOrderItems().add(item);
        foods.add(food);
        totalPrice += (food.getFoodPrice() != null ? food.getFoodPrice() : 0.0) * it.getQuantity();
    }

    order.setFoods(foods);
    order.setTotal_price(totalPrice);

    // Persist order + items in one go (cascade)
    OrderFood savedOrder = orderFoodRepository.save(order);

    double gst = totalPrice * 0.05;
    double totalWithGst = totalPrice + gst;

    // Build & link bill (either side of the relation is fine as long as both are set)
    Bill bill = Bill.builder()
            .CustomerName(customer.getCustomerName())
            .CustomerPhone(customer.getMobile_no())
            .gst(gst)
            .TotalAmount(totalWithGst)
            .paid(true)
            .order(savedOrder)
            .build();

    savedOrder.setBill(bill);
    billRepository.save(bill);

    // (Optional) assign a deliveryman
    List<DeliverymanDetail> available = deliverymanDetailsRepository.findByStatus(DeliverymanStatus.AVAILABLE);
    if (!available.isEmpty()) {
        DeliverymanDetail dm = available.get(0);
        dm.setStatus(DeliverymanStatus.BUSY);
        savedOrder.setDeliverymanDetail(dm);
        deliverymanDetailsRepository.save(dm);
    }

    // Build response
    return OrderResponseBean.builder()
            .orderId(savedOrder.getId())
            .orderStatus(savedOrder.getOrderStatus())
            .customerId(customer.getId())
            .customerName(customer.getCustomerName())
            .customerPhone(customer.getMobile_no())
            .foodNames(savedOrder.getOrderItems().stream().map(i -> i.getFood().getFoodName()).toList())
            .totalPrice(totalPrice)
            .gst(gst)
            .totalAmountWithGST(totalWithGst)
            .billId(bill.getBill_id())
            .paymentMode(null)
            .deliveryManId(savedOrder.getDeliverymanDetail() != null ? savedOrder.getDeliverymanDetail().getId() : null)
            .deliveryManName(savedOrder.getDeliverymanDetail() != null ? savedOrder.getDeliverymanDetail().getDeliveryman_name() : "Not assigned")
            .deliveryManPhone(savedOrder.getDeliverymanDetail() != null ? savedOrder.getDeliverymanDetail().getDeliveryman_phone() : "-")
            .build();
}


    @Transactional
    public List<OrderResponseBean> filterOrders(UUID orderId,
                                                    String customerName,
                                                    String customerPhone,
                                                    Double minTotalPrice,
                                                    Double maxTotalPrice,
                                                    OrderStatus orderStatus,
                                                    String foodName,
                                                    Double minFoodPrice,
                                                    Double maxFoodPrice,
                                                    Double minBillAmount,
                                                    Double maxBillAmount,
                                                    PaymentMode paymentMode,
                                                    PaymentStatus paymentStatus,
                                                    String deliverymanName,
                                                    String deliveryStatus) {

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<OrderFood> cq = cb.createQuery(OrderFood.class);
        Root<OrderFood> orderRoot = cq.from(OrderFood.class);

        List<Predicate> predicates = new ArrayList<>();

        // --- Basic OrderFood fields ---
        if (orderId != null) {
            predicates.add(cb.equal(orderRoot.get("id"), orderId));
        }
        if (customerName != null && !customerName.isEmpty()) {
            predicates.add(cb.like(cb.lower(orderRoot.get("customerName")), "%" + customerName.toLowerCase() + "%"));
        }
        if (minTotalPrice != null) {
            predicates.add(cb.greaterThanOrEqualTo(orderRoot.get("total_price"), minTotalPrice));
        }
        if (maxTotalPrice != null) {
            predicates.add(cb.lessThanOrEqualTo(orderRoot.get("total_price"), maxTotalPrice));
        }
        if (orderStatus != null) {
            predicates.add(cb.equal(orderRoot.get("orderStatus"), orderStatus));
        }

        // --- Joins ---
        Join<OrderFood, ?> customerJoin = orderRoot.join("foodcustomer", JoinType.LEFT);
        if (customerPhone != null && !customerPhone.isEmpty()) {
            predicates.add(cb.equal(customerJoin.get("mobile_no"), customerPhone));
        }

        Join<OrderFood, ?> foodJoin = orderRoot.join("foods", JoinType.LEFT);
        if (foodName != null && !foodName.isEmpty()) {
            predicates.add(cb.like(cb.lower(foodJoin.get("foodName")), "%" + foodName.toLowerCase() + "%"));
        }
        if (minFoodPrice != null) {
            predicates.add(cb.greaterThanOrEqualTo(foodJoin.get("foodPrice"), minFoodPrice));
        }
        if (maxFoodPrice != null) {
            predicates.add(cb.lessThanOrEqualTo(foodJoin.get("foodPrice"), maxFoodPrice));
        }

        Join<OrderFood, ?> billJoin = orderRoot.join("bill", JoinType.LEFT);
        if (minBillAmount != null) {
            predicates.add(cb.greaterThanOrEqualTo(billJoin.get("totalAmount"), minBillAmount));
        }
        if (maxBillAmount != null) {
            predicates.add(cb.lessThanOrEqualTo(billJoin.get("totalAmount"), maxBillAmount));
        }

        Join<OrderFood, ?> paymentJoin = orderRoot.join("payment", JoinType.LEFT);
        if (paymentMode != null) {
            predicates.add(cb.equal(paymentJoin.get("paymentMode"), paymentMode));
        }
        if (paymentStatus != null) {
            predicates.add(cb.equal(paymentJoin.get("status"), paymentStatus));
        }

        Join<OrderFood, ?> deliveryJoin = orderRoot.join("deliverymanDetail", JoinType.LEFT);
        if (deliverymanName != null && !deliverymanName.isEmpty()) {
            predicates.add(cb.like(cb.lower(deliveryJoin.get("deliveryman_name")), "%" + deliverymanName.toLowerCase() + "%"));
        }
        if (deliveryStatus != null && !deliveryStatus.isEmpty()) {
            predicates.add(cb.equal(deliveryJoin.get("status"), deliveryStatus));
        }

        cq.distinct(true);
        cq.where(predicates.toArray(new Predicate[0]));

        List<OrderFood> orders = entityManager.createQuery(cq).getResultList();

        // --- Map to DTOs ---
        return orders.stream().map(order -> OrderResponseBean.builder()
                .orderId(order.getId())
                .customerName(order.getCustomerName())
                .customerPhone(order.getFoodcustomer() != null ? order.getFoodcustomer().getMobile_no() : null)
                .totalPrice(order.getTotal_price())
                .orderStatus(order.getOrderStatus() != null ? OrderStatus.valueOf(order.getOrderStatus().name()) : null)
                .foods(order.getFoods().stream().map(f -> FoodResponseBean.builder()
                        .foodId(f.getFood_id())
                        .foodName(f.getFoodName())
                        .foodPrice(f.getFoodPrice())
                        .build()).toList())
                .bill(order.getBill() != null ? BillResponseBean.builder()
                        .billId(order.getBill().getBill_id())
                        .totalAmount(order.getBill().getTotalAmount())
                        .gst(order.getBill().getGst())
                        .build() : null)
                .payment(order.getPayment() != null ? PaymentResponseBean.builder()
                        .paymentId(order.getPayment().getId())
                        .paymentMode(order.getPayment().getPaymentMode() != null ? PaymentMode.valueOf(order.getPayment().getPaymentMode().name()) : null)
                        .paymentStatus(order.getPayment().getPaymentStatus() != null ? PaymentStatus.valueOf(order.getPayment().getPaymentStatus().name()) : null)
                        .build() : null)
                .deliveryman(order.getDeliverymanDetail() != null ? DeliverymanResponseBean.builder()
                        .id(order.getDeliverymanDetail().getId())
                        .deliveryman_name(order.getDeliverymanDetail().getDeliveryman_name())
                        .available(order.getDeliverymanDetail().isAvailable())
                        .build() : null)
                .build()).toList();
    }
    @Transactional
    public OrderResponseBean applyDiscount(UUID orderId, Double discountValue) {
        OrderFood order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ConstraintValidationException("Error", "Order not found"));

        double discount = 0.0;

        // Example rule: 10% discount if order > 500
        if (order.getTotal_price() > 500) {
            discount = order.getTotal_price() * 0.10;
        }

        // If manual discount is given, override
        if (discountValue != null && discountValue > 0) {
            discount = discountValue;
        }

        double finalAmount = order.getTotal_price() - discount;

        order.setDiscountAmount(discount);
        order.setFinalAmount(finalAmount);

        OrderFood savedOrder = orderRepository.save(order);

        return toResponse(savedOrder); // build response with discount + finalAmount
    }

    public OrderResponseBean handleDeliveryResponse(UUID orderId, UUID deliverymanId, boolean accepted) {
        OrderFood order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        DeliverymanDetail deliveryman = deliverymanDetailsRepository.findById(deliverymanId)
                .orElseThrow(() -> new RuntimeException("Deliveryman not found"));

        if (accepted) {
            order.setOrderStatus(OrderStatus.PICKED);
            deliveryman.setAvailable(false);
            deliveryman.setStatus(DeliverymanStatus.BUSY);
            order.setDeliverymanDetail(deliveryman);
        } else {
            order.setOrderStatus(OrderStatus.REJECTED_BY_DELIVERYMAN);
            deliveryman.setAvailable(true);
            deliveryman.setStatus(DeliverymanStatus.AVAILABLE);

            // Try to assign another deliveryman
            DeliverymanDetail newDeliveryman = deliverymanDetailsRepository.findNearestAvailable(order.getCustomerLat(),order.getCustomerLng());
            if (newDeliveryman != null) {
                newDeliveryman.setAvailable(false);
                newDeliveryman.setStatus(DeliverymanStatus.BUSY);
                order.setDeliverymanDetail(newDeliveryman);
                order.setOrderStatus(OrderStatus.PICKED);
            } else {
                order.setDeliverymanDetail(null); // no one available
            }
        }

        deliverymanDetailsRepository.save(deliveryman);
        OrderFood savedOrder = orderRepository.save(order);
        return mapToOrderResponse(savedOrder); // map entity to OrderResponseBean
    }
    private OrderResponseBean mapToOrderResponse(OrderFood order) {
        return OrderResponseBean.builder()
                .orderId(order.getId())
                .orderStatus(order.getOrderStatus())
                .customerId(order.getFoodcustomer() != null ? order.getFoodcustomer().getId() : null)
                .customerName(order.getFoodcustomer() != null ? order.getFoodcustomer().getCustomerName() : null)
               .customerPhone(order.getFoodcustomer() != null ? order.getFoodcustomer().getMobile_no() : null)
                .foodNames(order.getFoods() != null
                        ? order.getFoods().stream().map(f -> f.getFoodName()).toList()
                        : null)
                .totalPrice(order.getTotal_price())
                .gst(order.getTotal_price() != null ? order.getTotal_price(): 0.0)
                .totalAmountWithGST(order.getFinalAmount()) // if you have final amount
                .deliveryManId(order.getDeliverymanDetail() != null ? order.getDeliverymanDetail().getId() : null)
                .deliveryManName(order.getDeliverymanDetail() != null ? order.getDeliverymanDetail().getDeliveryman_name() : "Not assigned")
                .deliveryManPhone(order.getDeliverymanDetail() != null
                        ? order.getDeliverymanDetail().getDeliveryman_phone()
                        : "-")
                .build();
    }

}



