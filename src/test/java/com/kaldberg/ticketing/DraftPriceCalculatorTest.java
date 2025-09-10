package com.kaldberg.ticketing;

import com.kaldberg.ticketing.api.DraftPriceRequest;
import com.kaldberg.ticketing.api.DraftPriceResponse;
import com.kaldberg.ticketing.model.PassengerType;
import com.kaldberg.ticketing.service.DraftPriceCalculator;
import com.kaldberg.ticketing.service.impl.FileBasedBasePriceService;
import com.kaldberg.ticketing.service.impl.InMemoryTaxRateService;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class DraftPriceCalculatorTest {

    @Test
    void acceptanceCriteria_shouldMatchExpectedTotals() {
        var calculator = new DraftPriceCalculator(new FileBasedBasePriceService(), new InMemoryTaxRateService());

        DraftPriceRequest request = new DraftPriceRequest(
                "Vilnius, Lithuania",
                List.of(
                        new DraftPriceRequest.Passenger(PassengerType.ADULT, List.of("bag-1", "bag-2")),
                        new DraftPriceRequest.Passenger(PassengerType.CHILD, List.of("bag-1"))
                )
        );

        DraftPriceResponse resp = calculator.calculate(request);

        assertEquals(new BigDecimal("10.00"), resp.basePrice());
        assertEquals(new BigDecimal("29.04"), resp.grandTotal());

        // Validate items contain expected amounts
        assertEquals(4, resp.items().size());
        assertEquals(new BigDecimal("12.10"), resp.items().get(0).total());
        assertEquals(new BigDecimal("7.26"), resp.items().get(1).total());
        assertEquals(new BigDecimal("6.05"), resp.items().get(2).total());
        assertEquals(new BigDecimal("3.63"), resp.items().get(3).total());
    }

    @Test
    void calculate_shouldThrowForUnknownRoute() {
        var calculator = new DraftPriceCalculator(new FileBasedBasePriceService(), new InMemoryTaxRateService());
        DraftPriceRequest request = new DraftPriceRequest(
                "Unknown City",
                List.of(new DraftPriceRequest.Passenger(PassengerType.ADULT, List.of()))
        );
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(request));
    }

    @Test
    void calculate_shouldThrowForEmptyPassengers() {
        var calculator = new DraftPriceCalculator(new FileBasedBasePriceService(), new InMemoryTaxRateService());
        DraftPriceRequest request = new DraftPriceRequest(
                "Vilnius, Lithuania",
                List.of()
        );
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(request));
    }

    @Test
    void calculate_shouldThrowForNullPassengerType() {
        var calculator = new DraftPriceCalculator(new FileBasedBasePriceService(), new InMemoryTaxRateService());
        DraftPriceRequest request = new DraftPriceRequest(
                "Vilnius, Lithuania",
                List.of(new DraftPriceRequest.Passenger(null, List.of("bag")))
        );
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(request));
    }
}
