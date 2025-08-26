package com.example.fooddeliveryproject.Entity;

import jakarta.persistence.*;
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
@Entity
public class Coupon {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID couponId;
    private String code; // e.g. "SWIGGY50"
    private String description; // e.g. "Flat 50 off on orders above 199"
    private Double discountPercent; // or fixed discount
    private Double maxDiscountAmount;
    private Double minOrderValue;
    private boolean active;

    private java.time.LocalDate expiryDate;

    // If coupon is hotel-specific
    @ManyToOne
    @JoinColumn(name = "hotel_id")
    private Hotel hotel;

    @OneToMany(mappedBy = "coupon")
    private List<Bill> bills;

}
