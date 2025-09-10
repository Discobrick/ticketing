package com.kaldberg.ticketing.api;

import com.kaldberg.ticketing.service.BasePriceService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@RestController
@RequestMapping(path = "/mock", produces = MediaType.APPLICATION_JSON_VALUE)
public class BasePriceMockController {

    private static final String CURRENCY_EUR = "EUR";

    private final BasePriceService basePriceService;

    public BasePriceMockController(BasePriceService basePriceService) {
        this.basePriceService = basePriceService;
    }

    @GetMapping("/base-price")
    public BasePriceDto getBasePrice(@RequestParam("route") String route) {
        if (route == null || route.isBlank()) {
            throw new IllegalArgumentException("Route must be provided");
        }
        BigDecimal price = basePriceService.getBasePrice(route);
        return new BasePriceDto(CURRENCY_EUR, route, price);
    }

    public record BasePriceDto(String currency, String route, BigDecimal basePrice) {
    }
}
