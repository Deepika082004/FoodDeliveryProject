package com.example.fooddeliveryproject.RequestBean;

import com.example.fooddeliveryproject.Enum.DeliverymanStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DeliverymanFilterRequest {
    private Boolean available;
    private DeliverymanStatus status;
    private String name;
    private String phone;
    private String email;
    private String address;
    private String licenceNo;
    private Double latitude;
    private Double longitude;
    private Double radiusInKm;

}
