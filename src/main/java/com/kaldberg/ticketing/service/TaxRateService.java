package com.kaldberg.ticketing.service;

import com.kaldberg.ticketing.api.DraftPriceResponse;

import java.time.OffsetDateTime;
import java.util.List;

public interface TaxRateService {
    List<DraftPriceResponse.TaxRateDto> getTaxRates(OffsetDateTime dateTime);
}
