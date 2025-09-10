package com.kaldberg.ticketing.service;

import java.math.BigDecimal;

public interface BasePriceService {
    BigDecimal getBasePrice(String route);
}
