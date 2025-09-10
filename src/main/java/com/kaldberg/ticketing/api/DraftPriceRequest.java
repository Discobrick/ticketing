package com.kaldberg.ticketing.api;

import com.kaldberg.ticketing.model.PassengerType;

import java.util.List;

public record DraftPriceRequest(
        String route,
        List<Passenger> passengers
) {
    public record Passenger(PassengerType type, List<String> luggage) {
    }
}
