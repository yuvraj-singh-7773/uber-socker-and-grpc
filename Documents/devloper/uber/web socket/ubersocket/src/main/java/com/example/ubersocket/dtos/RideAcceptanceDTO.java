package com.example.ubersocket.dtos;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RideAcceptanceDTO {
    private Integer driverId;
    private Integer bookingId;
}