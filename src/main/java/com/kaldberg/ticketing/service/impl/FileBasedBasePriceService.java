package com.kaldberg.ticketing.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kaldberg.ticketing.service.BasePriceService;
import org.springframework.context.annotation.Primary;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.Map;

@Primary
@Service
public class FileBasedBasePriceService implements BasePriceService {

    private final Map<String, BigDecimal> prices;

    public FileBasedBasePriceService() {
        this.prices = loadPrices();
    }

    @Override
    public BigDecimal getBasePrice(String route) {
        BigDecimal price = prices.get(route);
        if (price == null) {
            throw new IllegalArgumentException("Unknown route: " + route);
        }
        return price;
    }

    private Map<String, BigDecimal> loadPrices() {
        try {
            ClassPathResource resource = new ClassPathResource("base-prices.json");
            if (!resource.exists()) {
                throw new IllegalStateException("Base prices file not found: base-prices.json");
            }
            try (InputStream is = resource.getInputStream()) {
                ObjectMapper mapper = new ObjectMapper();
                return mapper.readValue(is, new TypeReference<Map<String, BigDecimal>>() {
                });
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load base prices", e);
        }
    }
}
