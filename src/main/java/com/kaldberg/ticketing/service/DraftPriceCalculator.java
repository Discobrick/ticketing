package com.kaldberg.ticketing.service;

import com.kaldberg.ticketing.api.DraftPriceRequest;
import com.kaldberg.ticketing.api.DraftPriceResponse;
import com.kaldberg.ticketing.model.PassengerType;
import org.springframework.stereotype.Service;
import org.springframework.cache.annotation.Cacheable;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class DraftPriceCalculator {

    private static final String CURRENCY_EUR = "EUR";
    private static final BigDecimal HUNDRED = new BigDecimal("100");
    private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;

    private final BasePriceService basePriceService;
    private final TaxRateService taxRateService;

    public DraftPriceCalculator(BasePriceService basePriceService, TaxRateService taxRateService) {
        this.basePriceService = basePriceService;
        this.taxRateService = taxRateService;
    }

    @Cacheable("draftPrice")
    public DraftPriceResponse calculate(DraftPriceRequest request) {
        if (request == null || request.route() == null || request.route().isBlank()) {
            throw new IllegalArgumentException("Route must be provided");
        }
        if (request.passengers() == null || request.passengers().isEmpty()) {
            throw new IllegalArgumentException("At least one passenger must be provided");
        }

        BigDecimal basePrice = basePriceService.getBasePrice(request.route());
        
        OffsetDateTime purchaseDateTime = OffsetDateTime.now();
        List<DraftPriceResponse.TaxRateDto> taxRates = taxRateService.getTaxRates(purchaseDateTime);

        BigDecimal taxRateSum = taxRates.stream()
                .map(DraftPriceResponse.TaxRateDto::rate)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal taxMultiplier = taxRateSum.divide(HUNDRED, 6, ROUNDING); // precision for intermediate

        List<DraftPriceResponse.ItemBreakdown> items = new ArrayList<>();

        for (DraftPriceRequest.Passenger p : request.passengers()) {
            if (p == null || p.type() == null) {
                throw new IllegalArgumentException("Passenger type must be provided");
            }
            // Passenger fare
            BigDecimal passengerNet;
            String category;
            if (p.type() == PassengerType.ADULT) {
                category = "ADULT";
                passengerNet = basePrice;
            } else {
                category = "CHILD";
                passengerNet = basePrice.multiply(new BigDecimal("0.5"));
            }
            passengerNet = passengerNet.setScale(2, ROUNDING);
            BigDecimal passengerTax = passengerNet.multiply(taxMultiplier).setScale(2, ROUNDING);
            BigDecimal passengerTotal = passengerNet.add(passengerTax).setScale(2, ROUNDING);
            items.add(new DraftPriceResponse.ItemBreakdown(
                    category,
                    1,
                    passengerNet,
                    passengerTax,
                    passengerTotal
            ));

            // Luggage for this passenger
            int bagCount = p.luggage() == null ? 0 : p.luggage().size();
            if (bagCount > 0) {
                BigDecimal bagUnitNet = basePrice.multiply(new BigDecimal("0.3")).setScale(2, ROUNDING);
                BigDecimal netTotalBags = bagUnitNet.multiply(BigDecimal.valueOf(bagCount));
                BigDecimal bagTax = netTotalBags.multiply(taxMultiplier).setScale(2, ROUNDING);
                BigDecimal bagTotal = netTotalBags.add(bagTax).setScale(2, ROUNDING);
                items.add(new DraftPriceResponse.ItemBreakdown(
                        "LUGGAGE",
                        bagCount,
                        bagUnitNet,
                        bagTax,
                        bagTotal
                ));
            }
        }

        BigDecimal grandTotal = items.stream()
                .map(DraftPriceResponse.ItemBreakdown::total)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, ROUNDING);

        return new DraftPriceResponse(
                CURRENCY_EUR,
                request.route(),
                purchaseDateTime,
                basePrice.setScale(2, ROUNDING),
                taxRates,
                items,
                grandTotal
        );
    }
}
