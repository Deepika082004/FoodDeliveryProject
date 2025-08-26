package com.example.fooddeliveryproject.controller;

import com.example.fooddeliveryproject.RequestBean.CouponRequestBean;
import com.example.fooddeliveryproject.ResponseBean.CouponResponseBean;
import com.example.fooddeliveryproject.service.CouponService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/coupon")
@RequiredArgsConstructor
public class CouponController {

    private final CouponService couponService;

    // CREATE
    @PostMapping("/add")
    public ResponseEntity<CouponResponseBean> createCoupon(@RequestBody CouponRequestBean dto) {
        return ResponseEntity.ok(couponService.createCoupon(dto));
    }

    // READ ALL
    @GetMapping
    public ResponseEntity<List<CouponResponseBean>> getAllCoupons() {
        return ResponseEntity.ok(couponService.getAllCoupons());
    }

    // READ by ID
    @GetMapping("/{id}")
    public ResponseEntity<CouponResponseBean> getCouponById(@PathVariable UUID id) {
        return ResponseEntity.ok(couponService.getCouponById(id));
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<CouponResponseBean> updateCoupon(@PathVariable UUID id, @RequestBody CouponRequestBean dto) {
        return ResponseEntity.ok(couponService.updateCoupon(id, dto));
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCoupon(@PathVariable UUID id) {
        couponService.deleteCoupon(id);
        return ResponseEntity.ok("Coupon deleted successfully with id: " + id);
    }
}
