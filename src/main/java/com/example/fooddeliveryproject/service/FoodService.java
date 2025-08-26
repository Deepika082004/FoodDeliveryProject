package com.example.fooddeliveryproject.service;

import com.example.fooddeliveryproject.Entity.*;
import com.example.fooddeliveryproject.Enum.OrderStatus;
import com.example.fooddeliveryproject.ExceptionHandling.ConstraintValidationException;
import com.example.fooddeliveryproject.ExceptionHandling.CustomerNotFoundException;
import com.example.fooddeliveryproject.RequestBean.FoodFilterRequest;
import com.example.fooddeliveryproject.RequestBean.FoodRequestBean;
import com.example.RequestBean.PaymentDto;
import com.example.fooddeliveryproject.ResponseBean.FoodResponseBean;
import com.example.fooddeliveryproject.ResponseBean.HotelResponseBean;
import com.example.fooddeliveryproject.repository.*;
import jakarta.persistence.EntityManager;

import jakarta.persistence.PersistenceContext;

import jakarta.persistence.criteria.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;


import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FoodService {
    private final FoodRepository foodRepository;
    private final HotelRepository hotelRepository;
    private final BillRepository billRepository;
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    @PersistenceContext
    private EntityManager entityManager;

    public List<FoodResponseBean> addFoodsInHotel(List<FoodRequestBean> foodDtos) {
        List<Food> foods = foodDtos.stream().map(dto -> {
            Hotel hotel = hotelRepository.findById(dto.getHotelId())
                    .orElseThrow(() -> new ConstraintValidationException("error", "Hotel not found with ID: " + dto.getHotelId()));
            return Food.builder()
                    .foodName(dto.getFoodName())
                    .foodPrice(dto.getFoodPrice())
                    .category(dto.getCategory())
                    .bestseller(dto.getBestseller())
                    .imageUrl(dto.getImageUrl())
                    .discountPercent(dto.getDiscountPercent())
                    .offerDescription(dto.getOfferDescription())
                    .cuisineType(dto.getCuisineType())
                    .hotel(hotel)
                    .build();
        }).collect(Collectors.toList());

        List<Food> savedFoods = foodRepository.saveAll(foods);

        // Use convertToFoodResponse to include rating
        return savedFoods.stream()
                .map(this::convertToFoodResponse)
                .collect(Collectors.toList());
    }

    public List<FoodResponseBean> addFoodsToHotel(UUID hotelId, List<FoodRequestBean> foodDtos) {
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ConstraintValidationException("Error", "Hotel not found with id: " + hotelId));

        // Map DTOs to Food entities
        List<Food> foods = foodDtos.stream().map(dto -> Food.builder()
                .foodName(dto.getFoodName())
                .foodPrice(dto.getFoodPrice())

                .category(dto.getCategory())
                .bestseller(dto.getBestseller())
                .imageUrl(dto.getImageUrl())
                .discountPercent(dto.getDiscountPercent())
                .offerDescription(dto.getOfferDescription())
                .cuisineType(dto.getCuisineType())
                .hotel(hotel)
                .build()).collect(Collectors.toList());

        // Save all foods
        List<Food> savedFoods = foodRepository.saveAll(foods);

        // Convert to Response Beans
        return savedFoods.stream()
                .map(this::convertToFoodResponse)
                .collect(Collectors.toList());
    }

    private FoodResponseBean convertToFoodResponse(Food food) {
        double avgRating = 2.0; // default rating
        if (food.getRatings() != null && !food.getRatings().isEmpty()) {
            avgRating = food.getRatings().stream()
                    .mapToDouble(FoodRating::getRating)
                    .average()
                    .orElse(2.0);
        }
        int ratingCount = (food.getRatings() != null) ? food.getRatings().size() : 0;


        // ✅ Discount price calculation
            Double discountPrice=null;
            if (food.getDiscountPercent() != null && food.getDiscountPercent() > 0) {
                discountPrice = food.getFoodPrice() - (food.getFoodPrice() * food.getDiscountPercent() / 100);
            }
            // ✅ Mock delivery time (later calculate based on distance)
            String deliveryTime = "30-40 mins";

            return FoodResponseBean.builder()
                    .foodId(food.getFood_id())
                    .foodName(food.getFoodName())
                    .foodPrice(food.getFoodPrice())
                    .discountPercent(food.getDiscountPercent())
                    .discountPrice(discountPrice)
                    .offerDescription(food.getOfferDescription())
                    .ratings(avgRating)
                    .ratingCount(ratingCount)
                    .hotelId(food.getHotel() != null ? food.getHotel().getId() : null)
                    .hotelName(food.getHotel() != null ? food.getHotel().getHotel_name() : null)
                    .hotelAddress(food.getHotel() != null ? food.getHotel().getHotel_address() : null)
                    .hotelPhone(food.getHotel() != null ? food.getHotel().getHotel_phone() : null)
                    .category(food.getCategory())
                    .bestseller(food.getBestseller())
                    .estimatedDeliveryTime(deliveryTime)
                    .imageUrl(food.getImageUrl())
                    .cuisineType(food.getCuisineType())
                    .build();

    }

    public PageImpl<FoodResponseBean> getAllFoods(Pageable pageable) {
        Page<Food> pageResult = foodRepository.findAll(pageable);

        List<FoodResponseBean> foodsList = pageResult.getContent().stream()
                .map(this::convertToFoodResponse)  // <-- use helper to include rating
                .collect(Collectors.toList());

        return new PageImpl<>(foodsList, pageable, pageResult.getTotalElements());
    }


    public FoodResponseBean getFoodById(UUID id) {
        Food food = foodRepository.findById(id)
                .orElseThrow(() -> new ConstraintValidationException("error", "Food not found with ID: " + id));
        return convertToFoodResponse(food);  // <-- use helper to include rating
    }


    public FoodResponseBean updateFood(UUID id, FoodRequestBean dto) {
        Food food = foodRepository.findById(id)
                .orElseThrow(() -> new ConstraintValidationException("error", "Food not found with ID: " + id));

        food.setFoodName(dto.getFoodName());
        food.setFoodPrice(dto.getFoodPrice());

        if (dto.getHotelId() != null) {
            Hotel hotel = hotelRepository.findById(dto.getHotelId())
                    .orElseThrow(() -> new ConstraintValidationException("error", "Hotel not found with ID: " + dto.getHotelId()));
            food.setHotel(hotel);
        }

        Food updatedFood = foodRepository.save(food);
        return convertToFoodResponse(updatedFood);  // <-- use helper to include rating
    }


    public void deleteFood(UUID id) {
        foodRepository.deleteById(id);
    }

    public List<FoodResponseBean> getFoodsByHotel(UUID hotelId) {
        Hotel hotel = hotelRepository.findById(hotelId)
                .orElseThrow(() -> new ConstraintValidationException("error", "Hotel not found with ID: " + hotelId));
        return foodRepository.findByHotelId(hotelId).stream()
                .map(this::convertToFoodResponse)  // <-- include rating
                .collect(Collectors.toList());
    }


    public List<FoodResponseBean> searchFoodsInHotel(UUID hotelId, String foodName) {
        return foodRepository.findByHotelIdAndFoodNameContainingIgnoreCase(hotelId, foodName).stream()
                .map(this::convertToFoodResponse)  // <-- include rating
                .collect(Collectors.toList());
    }


    public String deleteFoodById(UUID id) {
        if (foodRepository.existsById(id)) {
            foodRepository.deleteById(id);
        }
        return "Food Deleted Successfully";
    }

    public String deleteAllFood() {
        foodRepository.deleteAll();
        return "Food Deleted Successfully";
    }

    public PaymentDto makePayment(PaymentDto paymentDto) {
        // 1. Find the bill
        Bill bill = billRepository.findById(paymentDto.getBillId())
                .orElseThrow(() -> new ConstraintValidationException("error", "Bill not found"));

        // Safety: make sure bill has a customer
        FoodCustomer customer = bill.getFoodcustomer();
        if (customer == null) {
            throw new CustomerNotFoundException("error", "Bill has no associated customer");
        }

        // 2. Create Payment entity
        Payment payment = Payment.builder()
                .bill(bill)
                .paymentMode(paymentDto.getPaymentMode())
                //.paymentStatus("PAID") // automatically set
                .build();

        Payment savedPayment = paymentRepository.save(payment);

        // 3. Link payment to bill
        bill.setPayment(savedPayment);
        billRepository.save(bill);

        // 4. Get order related to this bill
        OrderFood order = orderRepository.findByBill(bill)
                .orElseThrow(() -> new ConstraintValidationException("error", "Order not found for this bill"));

        // Optional: automatically update order status if needed
        if (!order.getOrderStatus().name().equals("CONFIRMED")) {
            order.setOrderStatus(OrderStatus.CONFIRMED); // Assuming you have OrderStatus enum
        }

        // 5. Build PaymentDto response safely
        PaymentDto response = PaymentDto.builder()
                .billId(bill.getBill_id())
                .paymentMode(savedPayment.getPaymentMode())
                //.paymentStatus(savedPayment.getPaymentStatus()
                .totalAmount(bill.getTotalAmount())
                .gst(bill.getGst())
                .customerName(customer.getCustomerName())
                .orderId(order.getId())
                .orderStatus(order.getOrderStatus().name())
                .orderTotalPrice(order.getTotal_price())
                .deliveryManId(order.getId())
                .build();
        return response;
    }

//    public List<Food> getAvailableFoods() {
//        return foodRepository.findByAvailableTrue();
//    }
//
//    public List<Food> searchFoodsByName(String keyword) {
//        return foodRepository.findByFoodNameContainingIgnoreCase(keyword);
//    }
//
//    public List<Food> getFoodsByPriceRange(BigDecimal min, BigDecimal max) {
//        return foodRepository.findByFoodPriceBetween(min, max);
//    }
//
//    public List<Food> getFoodsByHotel(String hotelName) {
//        return foodRepository.findByHotel_HotelName(hotelName);
//    }

        public List<Food> getAllFoods() {
            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaQuery<Food> cq = cb.createQuery(Food.class);

            Root<Food> food = cq.from(Food.class);
            cq.select(food);

            return entityManager.createQuery(cq).getResultList();
        }
    public List<HotelResponseBean> getHotelsByFoodName(String foodName) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Hotel> cq = cb.createQuery(Hotel.class);

        Root<Food> food = cq.from(Food.class);

        cq.select(food.get("hotel"))
                .where(cb.equal(cb.lower(food.get("foodName")), foodName.toLowerCase()))
                .distinct(true);

            return entityManager.createQuery(cq).getResultList()
                    .stream()
                    .map(hotel -> new HotelResponseBean(
                            hotel.getId(),
                            hotel.getHotel_name(),
                            hotel.getHotel_phone(),
                            hotel.getHotel_address(),
                            hotel.getFood()
                                    .stream()
                                    .map(f -> new FoodResponseBean(
                                            f.getFood_id(),
                                            f.getFoodName(),
                                            f.getFoodPrice()
                                    ))
                                    .toList()
                    ))
                    .toList();
        }
    @Transactional
    public List<FoodResponseBean> filterFoods(String foodName, Double minPrice, Double maxPrice,
                                              String hotel_address, String hotelName, Double minRating,Double maxRating) {

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Food> cq = cb.createQuery(Food.class);
        Root<Food> foodRoot = cq.from(Food.class);

        List<Predicate> predicates = new ArrayList<>();

        if (foodName != null && !foodName.isEmpty()) {
            predicates.add(cb.like(cb.lower(foodRoot.get("foodName")), "%" + foodName.toLowerCase() + "%"));
        }

        if (minPrice != null) {
            predicates.add(cb.greaterThanOrEqualTo(foodRoot.get("foodPrice"), minPrice));
        }

        if (maxPrice != null) {
            predicates.add(cb.lessThanOrEqualTo(foodRoot.get("foodPrice"), maxPrice));
        }

        if (hotel_address != null && !hotel_address.isEmpty()) {
            predicates.add(cb.like(cb.lower(foodRoot.get("hotel").get("hotel_address")),
                    "%" + hotel_address.toLowerCase() + "%"));
        }

        if (hotelName != null && !hotelName.isEmpty()) {
            predicates.add(cb.like(cb.lower(foodRoot.get("hotel").get("hotel_name")),
                    "%" + hotelName.toLowerCase() + "%"));
        }
        if (minRating != null || maxRating != null) {
            Join<Food, FoodRating> ratingJoin = foodRoot.join("ratings", JoinType.LEFT);
            Expression<Double> avgRating = cb.avg(ratingJoin.get("rating")); // field in FoodRating

            cq.groupBy(foodRoot.get("food_id")); // group by food for aggregation

            List<Predicate> havingPredicates = new ArrayList<>();
            if (minRating != null) {
                havingPredicates.add(cb.greaterThanOrEqualTo(avgRating, minRating));
            }

            if (maxRating != null) {
                havingPredicates.add(cb.lessThanOrEqualTo(avgRating, maxRating));
            }
        }

        cq.where(predicates.toArray(new Predicate[0]));

        List<Food> foods = entityManager.createQuery(cq).getResultList();


        // Convert to FoodResponseBean including hotel details and rating
        return foods.stream()
                .map(this::convertToFoodResponse)
                .collect(Collectors.toList());
    }
    public List<Food> getFoodsByFilters(FoodFilterRequest filterRequest) {
            CriteriaBuilder cb = entityManager.getCriteriaBuilder();
            CriteriaQuery<Food> query = cb.createQuery(Food.class);
            Root<Food> foodRoot = query.from(Food.class);

            List<Predicate> predicates = new ArrayList<>();

            // Food Name
            if (filterRequest.getFoodName() != null && !filterRequest.getFoodName().isEmpty()) {
                predicates.add(cb.like(
                        cb.lower(foodRoot.get("foodName")),
                        "%" + filterRequest.getFoodName().toLowerCase() + "%"
                ));
            }

            // Price range
            if (filterRequest.getMinPrice() != null) {
                predicates.add(cb.greaterThanOrEqualTo(foodRoot.get("foodPrice"), filterRequest.getMinPrice()));
            }
            if (filterRequest.getMaxPrice() != null) {
                predicates.add(cb.lessThanOrEqualTo(foodRoot.get("foodPrice"), filterRequest.getMaxPrice()));
            }

            // Category
            if (filterRequest.getCategory() != null && !filterRequest.getCategory().isEmpty()) {
                predicates.add(cb.equal(foodRoot.get("category"), filterRequest.getCategory()));
            }

            // Bestseller
            if (filterRequest.getBestseller() != null) {
                predicates.add(cb.equal(foodRoot.get("bestseller"), filterRequest.getBestseller()));
            }

            // Cuisine Type
            if (filterRequest.getCuisineType() != null) {
                predicates.add(cb.equal(foodRoot.get("cuisineType"), filterRequest.getCuisineType()));
            }

            // Discount range
            if (filterRequest.getMinDiscountPercent() != null) {
                predicates.add(cb.greaterThanOrEqualTo(foodRoot.get("discountPercent"), filterRequest.getMinDiscountPercent()));
            }
            if (filterRequest.getMaxDiscountPercent() != null) {
                predicates.add(cb.lessThanOrEqualTo(foodRoot.get("discountPercent"), filterRequest.getMaxDiscountPercent()));
            }

            // Hotel Address
            if (filterRequest.getHotelAddress() != null && !filterRequest.getHotelAddress().isEmpty()) {
                predicates.add(cb.like(
                        cb.lower(foodRoot.get("hotel").get("hotelAddress")),
                        "%" + filterRequest.getHotelAddress().toLowerCase() + "%"
                ));
            }

            // Hotel Name
            if (filterRequest.getHotelName() != null && !filterRequest.getHotelName().isEmpty()) {
                predicates.add(cb.like(
                        cb.lower(foodRoot.get("hotel").get("hotelName")),
                        "%" + filterRequest.getHotelName().toLowerCase() + "%"
                ));
            }

            query.select(foodRoot).where(cb.and(predicates.toArray(new Predicate[0])));

            return entityManager.createQuery(query).getResultList();
        }
    }

