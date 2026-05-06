package investimentoAPI.InvestimentAp.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Testes unitários para PriceService.
 */
@SpringBootTest
class PriceServiceTest {

    @Autowired
    private PriceService priceService;

    @Test
    void testGetCurrentPriceKnownTicker() {
        BigDecimal price = priceService.getCurrentPrice("PETR4");
        assertEquals(BigDecimal.valueOf(25.50), price);
    }

    @Test
    void testGetCurrentPriceUnknownTicker() {
        BigDecimal price = priceService.getCurrentPrice("UNKNOWN");
        assertEquals(BigDecimal.valueOf(100.00), price);
    }

    @Test
    void testGetCurrentPriceCaseInsensitive() {
        BigDecimal price = priceService.getCurrentPrice("petr4");
        assertEquals(BigDecimal.valueOf(25.50), price);
    }
}
