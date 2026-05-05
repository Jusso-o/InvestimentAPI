package investimentoAPI.InvestimentAp.service;

import investimentoAPI.InvestimentAp.dto.TransactionRequestDTO;
import investimentoAPI.InvestimentAp.dto.TransactionResponseDTO;
import investimentoAPI.InvestimentAp.entity.Transaction;
import investimentoAPI.InvestimentAp.exception.InsufficientBalanceException;
import investimentoAPI.InvestimentAp.repository.TransactionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/**
 * Testes unitários para TransactionService.
 * Valida a lógica de execução de transações e validações.
 */
@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private AssetService assetService;

    @InjectMocks
    private TransactionService transactionService;

    @Test
    void testExecuteTransactionBuy() {
        TransactionRequestDTO request = new TransactionRequestDTO(
                "AAPL", 
                BigDecimal.valueOf(10), 
                BigDecimal.valueOf(100), 
                Transaction.TransactionType.BUY
        );

        Transaction savedTransaction = new Transaction();
        savedTransaction.setId(1L);
        savedTransaction.setTicker("AAPL");
        savedTransaction.setQuantity(BigDecimal.valueOf(10));
        savedTransaction.setPrice(BigDecimal.valueOf(100));
        savedTransaction.setType(Transaction.TransactionType.BUY);
        savedTransaction.setTimestamp(LocalDateTime.now());

        when(transactionRepository.save(any(Transaction.class))).thenReturn(savedTransaction);

        TransactionResponseDTO result = transactionService.executeTransaction(request);

        assertNotNull(result);
        assertEquals("AAPL", result.getTicker());
        assertEquals(Transaction.TransactionType.BUY, result.getType());
    }

    @Test
    void testExecuteTransactionSellInsufficientBalance() {
        TransactionRequestDTO request = new TransactionRequestDTO(
                "AAPL", 
                BigDecimal.valueOf(10), 
                BigDecimal.valueOf(100), 
                Transaction.TransactionType.SELL
        );

        List<Transaction> emptyList = new ArrayList<>();
        when(transactionRepository.findAllByTickerForAveragePrice("AAPL")).thenReturn(emptyList);
        when(assetService.calculateTotalBalance(emptyList)).thenReturn(BigDecimal.ZERO);

        InsufficientBalanceException exception = assertThrows(InsufficientBalanceException.class, () -> {
            transactionService.executeTransaction(request);
        });

        assertTrue(exception.getMessage().contains("Insufficient balance"));
    }

    @Test
    void testExecuteTransactionSellSufficientBalance() {
        TransactionRequestDTO request = new TransactionRequestDTO(
                "AAPL", 
                BigDecimal.valueOf(10), 
                BigDecimal.valueOf(100), 
                Transaction.TransactionType.SELL
        );

        Transaction buy = new Transaction();
        buy.setType(Transaction.TransactionType.BUY);
        buy.setQuantity(BigDecimal.valueOf(20));
        buy.setPrice(BigDecimal.valueOf(90));

        List<Transaction> transactions = Arrays.asList(buy);
        
        when(transactionRepository.findAllByTickerForAveragePrice("AAPL")).thenReturn(transactions);
        when(assetService.calculateTotalBalance(transactions)).thenReturn(BigDecimal.valueOf(20));

        Transaction savedTransaction = new Transaction();
        savedTransaction.setId(2L);
        savedTransaction.setTicker("AAPL");
        savedTransaction.setQuantity(BigDecimal.valueOf(10));
        savedTransaction.setPrice(BigDecimal.valueOf(100));
        savedTransaction.setType(Transaction.TransactionType.SELL);

        when(transactionRepository.save(any(Transaction.class))).thenReturn(savedTransaction);

        TransactionResponseDTO result = transactionService.executeTransaction(request);

        assertNotNull(result);
        assertEquals(Transaction.TransactionType.SELL, result.getType());
    }

    @Test
    void testGetBalance() {
        Transaction buy1 = new Transaction();
        buy1.setType(Transaction.TransactionType.BUY);
        buy1.setQuantity(BigDecimal.valueOf(100));

        Transaction sell = new Transaction();
        sell.setType(Transaction.TransactionType.SELL);
        sell.setQuantity(BigDecimal.valueOf(30));

        List<Transaction> transactions = Arrays.asList(buy1, sell);

        when(transactionRepository.findAllByTickerForAveragePrice("AAPL")).thenReturn(transactions);
        when(assetService.calculateTotalBalance(transactions)).thenReturn(BigDecimal.valueOf(70));

        BigDecimal balance = transactionService.getBalance("AAPL");

        assertEquals(BigDecimal.valueOf(70), balance);
    }

    @Test
    void testExecuteTransactionValidation() {
        TransactionRequestDTO request = new TransactionRequestDTO(
                "AAPL", 
                BigDecimal.valueOf(50), 
                BigDecimal.valueOf(100), 
                Transaction.TransactionType.SELL
        );

        Transaction buy = new Transaction();
        buy.setType(Transaction.TransactionType.BUY);
        buy.setQuantity(BigDecimal.valueOf(30));

        List<Transaction> transactions = Arrays.asList(buy);

        when(transactionRepository.findAllByTickerForAveragePrice("AAPL")).thenReturn(transactions);
        when(assetService.calculateTotalBalance(transactions)).thenReturn(BigDecimal.valueOf(30));

        InsufficientBalanceException exception = assertThrows(InsufficientBalanceException.class, () -> {
            transactionService.executeTransaction(request);
        });

        assertTrue(exception.getMessage().contains("Available: 30, Requested: 50"));
    }
}

