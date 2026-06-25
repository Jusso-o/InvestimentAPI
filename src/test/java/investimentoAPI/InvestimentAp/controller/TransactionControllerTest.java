package investimentoAPI.InvestimentAp.controller;

import investimentoAPI.InvestimentAp.dto.AssetInfoDTO;
import investimentoAPI.InvestimentAp.dto.TransactionRequestDTO;
import investimentoAPI.InvestimentAp.dto.TransactionResponseDTO;
import investimentoAPI.InvestimentAp.entity.Transaction;
import investimentoAPI.InvestimentAp.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.Collections;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes para o REST Controller.
 * Valida os endpoints da API.
 */
@WebMvcTest(TransactionController.class)
class TransactionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TransactionService transactionService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testExecuteTransactionBuy() throws Exception {
        TransactionRequestDTO request = new TransactionRequestDTO(
                "AAPL",
                BigDecimal.valueOf(10),
                BigDecimal.valueOf(100),
                Transaction.TransactionType.BUY
        );

        TransactionResponseDTO response = TransactionResponseDTO.builder()
                .id(1L)
                .ticker("AAPL")
                .quantity(BigDecimal.valueOf(10))
                .price(BigDecimal.valueOf(100))
                .type(Transaction.TransactionType.BUY)
                .build();

        when(transactionService.executeTransaction(any(TransactionRequestDTO.class))).thenReturn(response);

        mockMvc.perform(post("/api/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ticker").value("AAPL"))
                .andExpect(jsonPath("$.type").value("BUY"));
    }

    @Test
    void testGetAssetInfo() throws Exception {
        AssetInfoDTO assetInfo = AssetInfoDTO.builder()
                .ticker("AAPL")
                .averagePrice(BigDecimal.valueOf(100))
                .totalQuantity(BigDecimal.valueOf(100))
                .totalInvested(BigDecimal.valueOf(10000))
                .currentPrice(BigDecimal.valueOf(150))
                .unrealizedPL(BigDecimal.valueOf(5000))
                .build();

        when(transactionService.getAssetInfo(eq("AAPL"))).thenReturn(assetInfo);

        mockMvc.perform(get("/api/transactions/AAPL/info"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ticker").value("AAPL"))
                .andExpect(jsonPath("$.averagePrice").value(100))
                .andExpect(jsonPath("$.currentPrice").value(150))
                .andExpect(jsonPath("$.unrealizedPL").value(5000));
    }

    @Test
    void testGetBalance() throws Exception {
        when(transactionService.getBalance(eq("AAPL"))).thenReturn(BigDecimal.valueOf(100));

        mockMvc.perform(get("/api/transactions/AAPL/balance"))
                .andExpect(status().isOk())
                .andExpect(content().string("100"));
    }

    @Test
    void testGetTransactionHistory() throws Exception {
        TransactionResponseDTO transaction = TransactionResponseDTO.builder()
                .id(1L)
                .ticker("AAPL")
                .quantity(BigDecimal.valueOf(10))
                .price(BigDecimal.valueOf(100))
                .type(Transaction.TransactionType.BUY)
                .build();

        when(transactionService.getTransactionHistory(eq("AAPL"))).thenReturn(Collections.singletonList(transaction));

        mockMvc.perform(get("/api/transactions/AAPL/history"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].ticker").value("AAPL"))
                .andExpect(jsonPath("$[0].type").value("BUY"));
    }

    @Test
    void testDeleteTransaction() throws Exception {
        doNothing().when(transactionService).deleteTransaction(1L);

        mockMvc.perform(delete("/api/transactions/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void testGetProfitLoss() throws Exception {
        AssetInfoDTO assetInfo = AssetInfoDTO.builder()
                .ticker("AAPL")
                .averagePrice(BigDecimal.valueOf(100))
                .totalQuantity(BigDecimal.valueOf(10))
                .totalInvested(BigDecimal.valueOf(1000))
                .currentPrice(BigDecimal.valueOf(150))
                .unrealizedPL(BigDecimal.valueOf(500))
                .build();

        when(transactionService.getAssetInfo(eq("AAPL"))).thenReturn(assetInfo);

        mockMvc.perform(get("/api/transactions/AAPL/profit-loss"))
                .andExpect(status().isOk())
                .andExpect(content().string("500.00"));
    }
}
