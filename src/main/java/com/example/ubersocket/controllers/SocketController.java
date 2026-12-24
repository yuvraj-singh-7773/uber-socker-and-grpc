package com.example.ubersocket.controllers;


import com.example.ubersocket.client.GrpcClient;
import com.example.ubersocket.dtos.RideAcceptanceDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.stereotype.Controller;

@Controller
@Slf4j
@RequiredArgsConstructor
public class SocketController {
    private final GrpcClient grpcClient;
    @MessageMapping("/ride-acceptance")
    public void receiveRideAcceptance(RideAcceptanceDTO rideAcceptanceDTO) {

        try {
            boolean success = grpcClient.acceptRide(rideAcceptanceDTO.getDriverId(), rideAcceptanceDTO.getBookingId());
            if (success) {
                log.info("Ride acceptance successful: driverId={}, bookingId={}",
                        rideAcceptanceDTO.getDriverId(), rideAcceptanceDTO.getBookingId());
            } else {
                log.error("Ride acceptance failed: driverId={}, bookingId={}",
                        rideAcceptanceDTO.getDriverId(), rideAcceptanceDTO.getBookingId());
            }
        } catch (Exception e) {
            log.error("Error processing ride acceptance: driverId={}, bookingId={}",
                    rideAcceptanceDTO.getDriverId(), rideAcceptanceDTO.getBookingId(), e);
        }

    }
}
