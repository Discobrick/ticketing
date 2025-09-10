package com.kaldberg.ticketing.service;

import com.kaldberg.ticketing.api.DraftPriceResponse;

import java.time.LocalDate;
import java.util.List;

public interface TaxRateService {
    List<DraftPriceResponse.TaxRateDto> getTaxRates(LocalDate date);
}
