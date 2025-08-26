package com.example.fooddeliveryproject.controller;

import com.example.fooddeliveryproject.Entity.Bill;
import com.example.fooddeliveryproject.RequestBean.BillRequestBean;
import com.example.fooddeliveryproject.ResponseBean.BillResponseBean;
import com.example.fooddeliveryproject.repository.BillRepository;
import com.example.fooddeliveryproject.service.BillService;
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
@RequestMapping("/bill")
public class BillController {
    private final BillService billService;
    private final BillRepository billRepository;

    @PostMapping
    public ResponseEntity<BillResponseBean> createBill(
            @Valid @RequestBody BillRequestBean request) {
        return ResponseEntity.ok(billService.createBill(request));
    }

    @GetMapping
    public PageImpl<BillResponseBean> findAllBills(Pageable pageable) {
        return billService.findAllBills(pageable);
    }


    @GetMapping("/{id}")
    public ResponseEntity<BillResponseBean> getBillById(@PathVariable UUID id) {
        return ResponseEntity.ok(billService.getBillById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BillResponseBean> updateBill(
            @PathVariable UUID id,
            @Valid @RequestBody BillRequestBean request) {
        return ResponseEntity.ok(billService.updateBill(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteBill(@PathVariable UUID id) {
        billService.deleteBill(id);
        return ResponseEntity.ok("Bill deleted successfully");
    }

    @GetMapping("/{orderId}/generate-bill")
    public ResponseEntity<BillResponseBean> generateBill(@PathVariable UUID orderId) {
        BillResponseBean bill = billService.generateBillForOrder(orderId);
        return ResponseEntity.ok(bill);
    }

    @GetMapping("/filter")
    public List<BillResponseBean> filterBills(
            @RequestParam(required = false) String customerName,
            @RequestParam(required = false) String customerPhone,
            @RequestParam(required = false) String paymentStatus, // "PAID" or "UNPAID"
            @RequestParam(required = false) String paymentMode,   // "COD", "GPAY", etc.
            @RequestParam(required = false) String hotelName,
            @RequestParam(required = false) UUID orderId
    ) {
        return billService.filterBills(customerName, customerPhone, paymentStatus, paymentMode, hotelName, orderId);
    }
//    @PostMapping("/generate/{orderId}")
//    public ResponseEntity<Bill> generateBill(@PathVariable UUID orderId) {
//        Bill bill = billService.generateBill(orderId);
//        return ResponseEntity.ok(bill);


//    @PostMapping("/apply-discount")
//    public ResponseEntity<Bill> applyDiscount(
//            @RequestParam UUID billId,
//            @RequestParam(required = false) UUID discountId,
//            @RequestParam(required = false) String couponCode) {
//
//        Bill bill = billRepository.findById(billId)
//                .orElseThrow(() -> new RuntimeException("Bill not found"));
//
//        Bill updatedBill = billService.applyDiscountAndCoupon(bill, discountId, couponCode);
//
//        return ResponseEntity.ok(updatedBill);
//    }
//@PostMapping("/{orderId}/bill")
//public Bill generateBill(
//        @PathVariable UUID orderId,
//        @RequestParam(required = false) UUID discountId,
//        @RequestParam(required = false) UUID couponId) {
//    return billService.generateBillWithDiscount(orderId, discountId, couponId);
//}

    @PostMapping("/generate")
    public ResponseEntity<Bill> generateBill(
            @RequestParam UUID orderId,
            @RequestParam(required = false) String couponCode) {

        Bill bill = billService.generateBillWithCoupen(orderId, couponCode);
        return ResponseEntity.ok(bill);
    }

}