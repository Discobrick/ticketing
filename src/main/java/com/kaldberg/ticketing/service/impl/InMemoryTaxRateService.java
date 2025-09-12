package com.kaldberg.ticketing.service.impl;

import com.kaldberg.ticketing.api.DraftPriceResponse;
import com.kaldberg.ticketing.service.TaxRateService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Service
public class InMemoryTaxRateService implements TaxRateService {
    @Override
    public List<DraftPriceResponse.TaxRateDto> getTaxRates(OffsetDateTime dateTime) {
        // Default VAT 21%
        return List.of(new DraftPriceResponse.TaxRateDto("VAT", BigDecimal.valueOf(21)));
    }
}
