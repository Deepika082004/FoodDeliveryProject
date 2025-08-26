package com.example.fooddeliveryproject.service;

import com.example.fooddeliveryproject.Entity.*;
import com.example.fooddeliveryproject.ExceptionHandling.ConstraintValidationException;
import com.example.fooddeliveryproject.RequestBean.FoodRatingRequestBean;
import com.example.fooddeliveryproject.RequestBean.HotelRatingRequestBean;
import com.example.fooddeliveryproject.ResponseBean.FoodRatingResponseBean;
import com.example.fooddeliveryproject.ResponseBean.HotelRatingResponseBean;
import com.example.fooddeliveryproject.repository.CustomerRepository;
import com.example.fooddeliveryproject.repository.FoodRatingRepository;
import com.example.fooddeliveryproject.repository.FoodRepository;
import com.example.fooddeliveryproject.repository.HotelRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FoodRatingService {
    private final FoodRatingRepository foodRatingRepository;
    private final FoodRepository foodRepository;
    private final CustomerRepository customerRepository;
    private final HotelRepository hotelRepository;

    // CREATE
    @Transactional
    public FoodRatingResponseBean createRating(FoodRatingRequestBean dto) {
        Food food = foodRepository.findById(dto.getFoodId())
                .orElseThrow(() -> new ConstraintValidationException("Error", "Food not found"));

        FoodCustomer customer = customerRepository.findById(dto.getCustomerId())
                .orElseThrow(() -> new ConstraintValidationException("Error", "Customer not found"));

        // Check if already exists
        foodRatingRepository.findByCustomerAndFood(dto.getCustomerId(), dto.getFoodId())
                .ifPresent(r -> { throw new ConstraintValidationException("Error", "Rating already exists for this customer and food"); });

        FoodRating rating = FoodRating.builder()
                .food(food)
                .customer(customer)
                .rating(dto.getRating())
                .review(dto.getReview())
                .build();

        return convertToDto(foodRatingRepository.save(rating));
    }

    // READ
    public FoodRatingResponseBean getRatingById(UUID id) {
        FoodRating rating = foodRatingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rating not found"));
        return convertToDto(rating);
    }

    public List<FoodRatingResponseBean> getAllRatings() {
        return foodRatingRepository.findAll()
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

//    public List<FoodRatingResponseBean> getRatingsByFood(UUID foodId) {
//        return foodRatingRepository.findByFood_Food_id(foodId)
//                .stream()
//                .map(this::convertToDto)
//                .collect(Collectors.toList());
//    }
//
//    public List<FoodRatingResponseBean> getRatingsByCustomer(UUID customerId) {
//        return foodRatingRepository.findByCustomer_Id(customerId)
//                .stream()
//                .map(this::convertToDto)
//                .collect(Collectors.toList());
//    }

    // UPDATE
    @Transactional
    public FoodRatingResponseBean updateRating(UUID id, FoodRatingRequestBean dto) {
        FoodRating existing = foodRatingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rating not found"));

        existing.setRating(dto.getRating());
        existing.setReview(dto.getReview());
        existing.setRatedAt(LocalDateTime.now());

        return convertToDto(foodRatingRepository.save(existing));
    }

    // DELETE
    @Transactional
    public void deleteRating(UUID id) {
        if (!foodRatingRepository.existsById(id)) {
            throw new RuntimeException("Rating not found");
        }
        foodRatingRepository.deleteById(id);
    }

    // --- Conversion methods ---
    private FoodRating convertToEntity(FoodRatingRequestBean dto) {
        Food food = foodRepository.findById(dto.getFoodId())
                .orElseThrow(() -> new RuntimeException("Food not found"));
        FoodCustomer customer = customerRepository.findById(dto.getCustomerId())
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        return FoodRating.builder()
                .food(food)
                .customer(customer)
                .rating(dto.getRating())
                .review(dto.getReview())
                .build();
    }

    private FoodRatingResponseBean convertToDto(FoodRating rating) {
        return new FoodRatingResponseBean(
                rating.getId(),
                rating.getFood().getFood_id(),
                rating.getCustomer().getId(),
                rating.getRating(),
                rating.getReview()
        );
    }
    @Transactional
    public FoodRatingResponseBean updateRatingByCustomer(FoodRatingRequestBean dto) {
        FoodRating existing = foodRatingRepository
                .findByCustomerAndFood(dto.getCustomerId(), dto.getFoodId())
                .orElseThrow(() -> new ConstraintValidationException("Error", "Rating not found"));

        // Update fields
        existing.setRating(dto.getRating());
        existing.setReview(dto.getReview());

        FoodRating saved = foodRatingRepository.save(existing);
        return convertToDto(saved);
    }

}

