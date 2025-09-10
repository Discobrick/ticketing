package com.kaldberg.ticketing.api;

import com.kaldberg.ticketing.service.DraftPriceCalculator;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
public class DraftPriceController {

    private final DraftPriceCalculator calculator;

    public DraftPriceController(DraftPriceCalculator calculator) {
        this.calculator = calculator;
    }

    @PostMapping(path = "/draft-price", consumes = MediaType.APPLICATION_JSON_VALUE)
    public DraftPriceResponse calculate(@RequestBody DraftPriceRequest request) {
        return calculator.calculate(request);
    }
}
