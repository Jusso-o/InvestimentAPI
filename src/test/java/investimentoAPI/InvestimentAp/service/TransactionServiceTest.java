package investimentoAPI.InvestimentAp.service;

import investimentoAPI.InvestimentAp.dto.AssetInfoDTO;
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
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.verify;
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

    @Test
    void testDeleteTransaction() {
        Transaction transaction = new Transaction();
        transaction.setId(1L);
        transaction.setDeleted(false);

        when(transactionRepository.findById(1L)).thenReturn(java.util.Optional.of(transaction));
        doNothing().when(transactionRepository).save(any(Transaction.class));

        assertDoesNotThrow(() -> transactionService.deleteTransaction(1L));

        verify(transactionRepository).save(transaction);
        assertTrue(transaction.isDeleted());
    }

    @Test
    void testDeleteTransactionNotFound() {
        when(transactionRepository.findById(1L)).thenReturn(java.util.Optional.empty());

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            transactionService.deleteTransaction(1L);
        });

        assertEquals("Transaction not found", exception.getMessage());
    }

    @Test
    void testGetAllTickers() {
        List<String> tickers = Arrays.asList("AAPL", "PETR4");
        when(transactionRepository.findAllTickers()).thenReturn(tickers);

        List<String> result = transactionService.getAllTickers();

        assertEquals(tickers, result);
    }

    @Test
    void testGetPortfolio() {
        List<String> tickers = Arrays.asList("AAPL");
        when(transactionRepository.findAllTickers()).thenReturn(tickers);

        AssetInfoDTO assetInfo = AssetInfoDTO.builder()
                .ticker("AAPL")
                .averagePrice(BigDecimal.valueOf(100))
                .totalQuantity(BigDecimal.valueOf(10))
                .totalInvested(BigDecimal.valueOf(1000))
                .currentPrice(BigDecimal.valueOf(150))
                .unrealizedPL(BigDecimal.valueOf(500))
                .build();

        when(assetService.getAssetInfo("AAPL", Collections.emptyList())).thenReturn(assetInfo);

        List<AssetInfoDTO> portfolio = transactionService.getPortfolio();

        assertEquals(1, portfolio.size());
        assertEquals("AAPL", portfolio.get(0).getTicker());
    }

    @Test
    void testGetTransactionHistory() {
        Transaction transaction = new Transaction();
        transaction.setId(1L);
        transaction.setTicker("AAPL");
        transaction.setType(Transaction.TransactionType.BUY);

        List<Transaction> transactions = Collections.singletonList(transaction);
        when(transactionRepository.findAllByTickerForAveragePrice("AAPL")).thenReturn(transactions);

        List<TransactionResponseDTO> history = transactionService.getTransactionHistory("AAPL");

        assertEquals(1, history.size());
        assertEquals("AAPL", history.get(0).getTicker());
    }
}
