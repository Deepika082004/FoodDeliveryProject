package com.example.fooddeliveryproject.controller;

import com.example.fooddeliveryproject.Entity.Food;
import com.example.fooddeliveryproject.Entity.Hotel;
import com.example.fooddeliveryproject.Enum.CuisineType;
import com.example.fooddeliveryproject.RequestBean.FoodFilterRequest;
import com.example.fooddeliveryproject.RequestBean.FoodRequestBean;
import com.example.RequestBean.PaymentDto;
import com.example.fooddeliveryproject.ResponseBean.FoodResponseBean;
import com.example.fooddeliveryproject.ResponseBean.HotelResponseBean;
import com.example.fooddeliveryproject.service.FoodService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/foods")
@RequiredArgsConstructor
public class FoodController {


        private final FoodService foodService;

    @PostMapping("/hotel/add")
    public ResponseEntity<List<FoodResponseBean>> addFoodInHotel(@Valid
            @RequestBody List<FoodRequestBean> foodDtos) {
        List<FoodResponseBean> savedFoods = foodService.addFoodsInHotel(foodDtos);
        return ResponseEntity.ok(savedFoods);
    }
    @PostMapping("/{hotelId}/foods")
    public ResponseEntity<List<FoodResponseBean>> addFoodsToHotel(
            @PathVariable UUID hotelId,
            @RequestBody List<FoodRequestBean> foodDtos) {

        List<FoodResponseBean> savedFoods = foodService.addFoodsToHotel(hotelId, foodDtos);
        return ResponseEntity.ok(savedFoods);
    }

    // Add foods without specifying hotel (general)
    @PostMapping("/add")
    public ResponseEntity<List<FoodResponseBean>> addFood(@Valid
            @RequestBody List<FoodRequestBean> foodDtos) {
        List<FoodResponseBean> savedFoods = foodService.addFoodsInHotel(foodDtos); // reuse same method
        return ResponseEntity.ok(savedFoods);
    }

    // Get all foods
    @GetMapping("/all")
    public PageImpl<FoodResponseBean> getAllFoods(Pageable pageable) {
        return foodService.getAllFoods(pageable);
    }

    // Get food by ID
    @GetMapping("/{id}")
    public ResponseEntity<FoodResponseBean> getFoodById(@PathVariable UUID id) {
        return ResponseEntity.ok(foodService.getFoodById(id));
    }

    // Get all foods by hotel ID
    @GetMapping("/hotel/{id}")
    public ResponseEntity<List<FoodResponseBean>> getFoodsByHotel(@PathVariable UUID id) {
        return ResponseEntity.ok(foodService.getFoodsByHotel(id));
    }

    // Search foods by name within a hotel
    @GetMapping("/hotel/{id}/search")
    public ResponseEntity<List<FoodResponseBean>> searchFoodsInHotel(
            @PathVariable UUID id,
            @RequestParam String foodName) {
        return ResponseEntity.ok(foodService.searchFoodsInHotel(id, foodName));
    }

    // Update food by ID
    @PutMapping("/{id}")
    public ResponseEntity<FoodResponseBean> updateFood(
            @PathVariable UUID id,
            @RequestBody FoodRequestBean dto) {
        return ResponseEntity.ok(foodService.updateFood(id, dto));
    }

    // Delete food by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteFood(@PathVariable UUID id) {
        return ResponseEntity.ok(foodService.deleteFoodById(id));
    }

    // Delete all foods
    @DeleteMapping("/all")
    public ResponseEntity<String> deleteAllFoods() {
        return ResponseEntity.ok(foodService.deleteAllFood());
    }
    @GetMapping("/List")
    public ResponseEntity<List<Food>> getAllFoods() {
        return ResponseEntity.ok(foodService.getAllFoods());
    }
    @GetMapping("/hotels")
    public ResponseEntity<List<HotelResponseBean>> getHotelsByFoodName(@RequestParam String foodName) {
        return ResponseEntity.ok(foodService.getHotelsByFoodName(foodName));
    }
    @GetMapping("/filter")
    public ResponseEntity<List<FoodResponseBean>> filterFoods(
            @RequestParam(required = false) String foodName,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) String hotel_address,
            @RequestParam(required = false) String hotelName,
            @RequestParam(required=false) Double minRating,
            @RequestParam(required=false) Double maxRating
    ) {
        return ResponseEntity.ok(
                foodService.filterFoods(foodName, minPrice, maxPrice, hotel_address, hotelName,minRating,maxRating)
        );
    }

    @GetMapping("foodList/filter")
    public ResponseEntity<List<Food>> filterFoods(
            @RequestParam(required = false) String foodName,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Boolean bestseller,
            @RequestParam(required = false) CuisineType cuisineType,
            @RequestParam(required = false) Double minDiscountPercent,
            @RequestParam(required = false) Double maxDiscountPercent,
            @RequestParam(required = false) String hotelAddress,
            @RequestParam(required = false) String hotelName
    ) {
        FoodFilterRequest filterRequest = new FoodFilterRequest();
        filterRequest.setFoodName(foodName);
        filterRequest.setMinPrice(minPrice);
        filterRequest.setMaxPrice(maxPrice);
        filterRequest.setCategory(category);
        filterRequest.setBestseller(bestseller);
        filterRequest.setCuisineType(cuisineType);
        filterRequest.setMinDiscountPercent(minDiscountPercent);
        filterRequest.setMaxDiscountPercent(maxDiscountPercent);
        filterRequest.setHotelAddress(hotelAddress);
        filterRequest.setHotelName(hotelName);

        return ResponseEntity.ok(foodService.getFoodsByFilters(filterRequest));
    }

}
