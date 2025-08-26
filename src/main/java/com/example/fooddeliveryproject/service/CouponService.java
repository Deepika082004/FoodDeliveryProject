package com.example.fooddeliveryproject.service;

import com.example.fooddeliveryproject.Entity.Coupon;
import com.example.fooddeliveryproject.RequestBean.CouponRequestBean;
import com.example.fooddeliveryproject.ResponseBean.CouponResponseBean;
import com.example.fooddeliveryproject.repository.CouponRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CouponService {


    private final CouponRepository couponRepository;

    // CREATE
    public CouponResponseBean createCoupon(CouponRequestBean dto) {
        Coupon coupon = Coupon.builder()
                .code(dto.getCode())
                .description(dto.getDescription())
                .discountPercent(dto.getDiscountPercent())
                .maxDiscountAmount(dto.getMaxDiscountAmount())
                .minOrderValue(dto.getMinOrderValue())
                .active(dto.isActive())
                .build();
        Coupon saved = couponRepository.save(coupon);
        return mapToDto(saved);
    }

    // READ ALL
    public List<CouponResponseBean> getAllCoupons() {
        return couponRepository.findAll()
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    // READ by ID
    public CouponResponseBean getCouponById(UUID couponId) {
        Coupon coupon = couponRepository.findById(couponId)
                .orElseThrow(() -> new RuntimeException("Coupon not found with id " + couponId));
        return mapToDto(coupon);
    }

    // UPDATE
    public CouponResponseBean updateCoupon(UUID couponId, CouponRequestBean dto) {
        Coupon coupon = couponRepository.findById(couponId)
                .orElseThrow(() -> new RuntimeException("Coupon not found with id " + couponId));

        coupon.setCode(dto.getCode());
        coupon.setDescription(dto.getDescription());
        coupon.setDiscountPercent(dto.getDiscountPercent());
        coupon.setMaxDiscountAmount(dto.getMaxDiscountAmount());
        coupon.setMinOrderValue(dto.getMinOrderValue());
        coupon.setActive(dto.isActive());

        Coupon updated = couponRepository.save(coupon);
        return mapToDto(updated);
    }

    // DELETE
    public void deleteCoupon(UUID couponId) {
        if (!couponRepository.existsById(couponId)) {
            throw new RuntimeException("Coupon not found with id " + couponId);
        }
        couponRepository.deleteById(couponId);
    }

    // Utility Mapper
    private CouponResponseBean mapToDto(Coupon coupon) {
        return CouponResponseBean.builder()
                .couponId(coupon.getCouponId())
                .code(coupon.getCode())
                .description(coupon.getDescription())
                .discountPercent(coupon.getDiscountPercent())
                .maxDiscountAmount(coupon.getMaxDiscountAmount())
                .minOrderValue(coupon.getMinOrderValue())
                .active(coupon.isActive())
                .build();
    }
}
