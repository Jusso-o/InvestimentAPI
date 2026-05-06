package investimentoAPI.InvestimentAp.service;

import investimentoAPI.InvestimentAp.entity.Transaction;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Testes unitários para AssetService.
 * Valida a lógica de cálculos financeiros.
 */
@SpringBootTest
class AssetServiceTest {

    @Autowired
    private AssetService assetService;

    @Test
    void testCalculateAveragePrice() {
        // Create sample transactions
        Transaction buy1 = new Transaction();
        buy1.setType(Transaction.TransactionType.BUY);
        buy1.setQuantity(BigDecimal.valueOf(10));
        buy1.setPrice(BigDecimal.valueOf(100));
        buy1.setTimestamp(LocalDateTime.now());

        Transaction buy2 = new Transaction();
        buy2.setType(Transaction.TransactionType.BUY);
        buy2.setQuantity(BigDecimal.valueOf(5));
        buy2.setPrice(BigDecimal.valueOf(110));
        buy2.setTimestamp(LocalDateTime.now());

        Transaction sell = new Transaction();
        sell.setType(Transaction.TransactionType.SELL);
        sell.setQuantity(BigDecimal.valueOf(3));
        sell.setPrice(BigDecimal.valueOf(120));
        sell.setTimestamp(LocalDateTime.now());

        List<Transaction> transactions = Arrays.asList(buy1, buy2, sell);

        BigDecimal averagePrice = assetService.calculateAveragePrice(transactions);

        // Total cost: 10*100 + 5*110 = 1000 + 550 = 1550
        // Total quantity: 10 + 5 = 15
        // Average: 1550 / 15 = 103.33
        assertEquals(BigDecimal.valueOf(103.33), averagePrice);
    }

    @Test
    void testCalculateAveragePriceNoBuys() {
        List<Transaction> transactions = Collections.emptyList();

        BigDecimal averagePrice = assetService.calculateAveragePrice(transactions);

        assertEquals(BigDecimal.ZERO, averagePrice);
    }

    @Test
    void testCalculateAveragePriceOnlyBuys() {
        Transaction buy1 = new Transaction();
        buy1.setType(Transaction.TransactionType.BUY);
        buy1.setQuantity(BigDecimal.valueOf(100));
        buy1.setPrice(BigDecimal.valueOf(50));

        Transaction buy2 = new Transaction();
        buy2.setType(Transaction.TransactionType.BUY);
        buy2.setQuantity(BigDecimal.valueOf(100));
        buy2.setPrice(BigDecimal.valueOf(60));

        List<Transaction> transactions = Arrays.asList(buy1, buy2);

        BigDecimal averagePrice = assetService.calculateAveragePrice(transactions);
        
        // Total cost: 100*50 + 100*60 = 5000 + 6000 = 11000
        // Total quantity: 100 + 100 = 200
        // Average: 11000 / 200 = 55.00
        assertEquals(BigDecimal.valueOf(55.00), averagePrice);
    }

    @Test
    void testCalculateTotalInvested() {
        Transaction buy1 = new Transaction();
        buy1.setType(Transaction.TransactionType.BUY);
        buy1.setQuantity(BigDecimal.valueOf(10));
        buy1.setPrice(BigDecimal.valueOf(100));

        Transaction buy2 = new Transaction();
        buy2.setType(Transaction.TransactionType.BUY);
        buy2.setQuantity(BigDecimal.valueOf(5));
        buy2.setPrice(BigDecimal.valueOf(110));

        Transaction sell = new Transaction();
        sell.setType(Transaction.TransactionType.SELL);
        sell.setQuantity(BigDecimal.valueOf(3));
        sell.setPrice(BigDecimal.valueOf(120));

        List<Transaction> transactions = Arrays.asList(buy1, buy2, sell);

        BigDecimal totalInvested = assetService.calculateTotalInvested(transactions);

        // Total: 10*100 + 5*110 = 1000 + 550 = 1550
        assertEquals(BigDecimal.valueOf(1550), totalInvested);
    }

    @Test
    void testCalculateTotalBalance() {
        Transaction buy1 = new Transaction();
        buy1.setType(Transaction.TransactionType.BUY);
        buy1.setQuantity(BigDecimal.valueOf(100));

        Transaction buy2 = new Transaction();
        buy2.setType(Transaction.TransactionType.BUY);
        buy2.setQuantity(BigDecimal.valueOf(50));

        Transaction sell = new Transaction();
        sell.setType(Transaction.TransactionType.SELL);
        sell.setQuantity(BigDecimal.valueOf(30));

        List<Transaction> transactions = Arrays.asList(buy1, buy2, sell);

        BigDecimal totalBalance = assetService.calculateTotalBalance(transactions);

        // Balance: 100 + 50 - 30 = 120
        assertEquals(BigDecimal.valueOf(120), totalBalance);
    }

    @Test
    void testCalculateTotalBalanceNegative() {
        Transaction sell = new Transaction();
        sell.setType(Transaction.TransactionType.SELL);
        sell.setQuantity(BigDecimal.valueOf(50));

        List<Transaction> transactions = Collections.singletonList(sell);

        BigDecimal totalBalance = assetService.calculateTotalBalance(transactions);

        // Balance: -50
        assertEquals(BigDecimal.valueOf(-50), totalBalance);
    }

    @Test
    void testCalculateUnrealizedPL() {
        BigDecimal averagePrice = BigDecimal.valueOf(50.00);
        BigDecimal currentPrice = BigDecimal.valueOf(60.00);
        BigDecimal totalQuantity = BigDecimal.valueOf(100);

        BigDecimal unrealizedPL = assetService.calculateUnrealizedPL(averagePrice, currentPrice, totalQuantity);

        // P/L: (60 - 50) * 100 = 1000
        assertEquals(BigDecimal.valueOf(1000.00), unrealizedPL);
    }

    @Test
    void testCalculateUnrealizedPLZeroQuantity() {
        BigDecimal averagePrice = BigDecimal.valueOf(50.00);
        BigDecimal currentPrice = BigDecimal.valueOf(60.00);
        BigDecimal totalQuantity = BigDecimal.ZERO;

        BigDecimal unrealizedPL = assetService.calculateUnrealizedPL(averagePrice, currentPrice, totalQuantity);

        // P/L: 0
        assertEquals(BigDecimal.ZERO, unrealizedPL);
    }
}
