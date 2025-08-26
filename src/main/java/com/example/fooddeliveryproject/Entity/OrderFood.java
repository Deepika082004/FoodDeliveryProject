package com.example.fooddeliveryproject.Entity;

import com.example.fooddeliveryproject.Enum.OrderStatus;
import com.example.fooddeliveryproject.Enum.PaymentMode;
import com.example.fooddeliveryproject.Enum.PaymentStatus;
import com.example.fooddeliveryproject.RequestBean.LocationCal;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.action.internal.OrphanRemovalAction;

import java.util.*;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderFood {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private String customerName;
    private Double total_price;
    private double discountAmount;
    private double finalAmount; // after discount

    @Embedded
    private LocationCal locationCal;

    @Enumerated(EnumType.STRING)
    private OrderStatus orderStatus;
    @ManyToOne()
    @JoinColumn(name="food_customer_id")
    @JsonManagedReference
    private FoodCustomer foodcustomer;

    @OneToOne(mappedBy = "order", cascade = CascadeType.ALL)
    @JsonBackReference
    private Payment payment;

    @Enumerated(EnumType.STRING)
    private PaymentStatus paymentStatus;

    @Enumerated(EnumType.STRING)
    private PaymentMode paymentMode;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="hotel_id")
    @JsonManagedReference
    private Hotel hotel;


    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name="orders_food",
            joinColumns = @JoinColumn(name="orderfood_id",referencedColumnName = "id"),
            inverseJoinColumns = @JoinColumn(name="food_id",referencedColumnName = "food_id")
    )
    @JsonManagedReference
    private List<Food> foods=new ArrayList<>();

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<OrderFoodItem> orderItems = new ArrayList<>();

    @OneToOne(cascade = CascadeType.ALL)
    @JoinColumn(name="bill_id", referencedColumnName = "Bill_id")
    @JsonManagedReference
    private Bill bill;

//    @OneToOne(mappedBy = "order", cascade = CascadeType.ALL)
//    private Payment payment;

    @OneToOne(mappedBy = "orderFood")
    @JsonManagedReference
    private DeliverymanDetail deliverymanDetail;


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OrderFood orderFood = (OrderFood) o;
        return id != null && id.equals(orderFood.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;

    }

    public double getCustomerLat() {
        return locationCal.getLatitude();
    }

    public double getCustomerLng() {
        return locationCal.getLongitude();
    }
}
