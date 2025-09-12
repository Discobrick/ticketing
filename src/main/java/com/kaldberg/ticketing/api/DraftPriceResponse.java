package com.kaldberg.ticketing.api;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record DraftPriceResponse(
        String currency,
        String route,
        OffsetDateTime purchaseDate,
        BigDecimal basePrice,
        List<TaxRateDto> taxRates,
        List<ItemBreakdown> items,
        BigDecimal grandTotal
) {
    public record TaxRateDto(String name, BigDecimal rate) {
    }

    public record ItemBreakdown(String category,
                                int quantity,
                                BigDecimal unitNet,
                                BigDecimal tax,
                                BigDecimal total) {
    }
}
