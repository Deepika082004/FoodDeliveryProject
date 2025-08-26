package com.example.fooddeliveryproject.Entity;

import com.example.fooddeliveryproject.Enum.PaymentMode;
import com.example.fooddeliveryproject.Enum.PaymentStatus;
import com.example.fooddeliveryproject.ResponseBean.FoodItemInBillResponse;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import jakarta.persistence.criteria.Order;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Bill {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID Bill_id;
    @OneToOne(cascade = CascadeType.ALL)
    @JsonIgnore
    @JoinColumn(name="Bill_id_pkey",referencedColumnName = "id")
    private Payment payment;
    private String CustomerName;
    private String CustomerPhone;
    private Double gst;
    private Double TotalAmount;
    private Double DiscountAmount;
    private boolean paid;
    private Double subTotal;           // food total before any discount// delivery charge// packaging charge
    private Double finalAmount;
    @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name="customer_id")
    @JsonBackReference
    private FoodCustomer foodcustomer;
    @ManyToOne(cascade=CascadeType.ALL,fetch = FetchType.LAZY)
    @JsonIgnore
    @JoinColumn(name="hotel_bill",referencedColumnName = "id")
    private Hotel hotel;


    @OneToOne(mappedBy = "bill", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JsonIgnore
    private OrderFood order;

    @Enumerated(EnumType.STRING)
    private PaymentMode paymentMode;

    @Enumerated(EnumType.STRING)
    @Column(name="payment_status")
    private PaymentStatus paymentStatus;
    @ElementCollection(fetch = FetchType.LAZY)
    private List<String> foodDetails;
 //true if payment done

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    @JoinColumn(name = "coupon_id")
    private Coupon coupon;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnore
    @JoinColumn(name = "discount_id")
    private Discount discount;

    @Transient  // important: JPA will ignore this field
    private List<FoodItemInBillResponse> orderedFoods;


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Bill bill = (Bill) o;
        return Bill_id != null && Bill_id.equals(bill.Bill_id);
    }
    @Override
    public int hashCode() {
        return Bill_id != null ? Bill_id.hashCode() : 0;
    }

}
