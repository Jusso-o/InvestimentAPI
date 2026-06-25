package investimentoAPI.InvestimentAp.controller;

import investimentoAPI.InvestimentAp.dto.AssetInfoDTO;
import investimentoAPI.InvestimentAp.service.TransactionService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Collections;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes para o Portfolio Controller.
 */
@WebMvcTest(PortfolioController.class)
class PortfolioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private TransactionService transactionService;

    @Test
    void testGetPortfolio() throws Exception {
        AssetInfoDTO assetInfo = AssetInfoDTO.builder()
                .ticker("AAPL")
                .averagePrice(BigDecimal.valueOf(100))
                .totalQuantity(BigDecimal.valueOf(100))
                .totalInvested(BigDecimal.valueOf(10000))
                .currentPrice(BigDecimal.valueOf(150))
                .unrealizedPL(BigDecimal.valueOf(5000))
                .build();

        when(transactionService.getPortfolio()).thenReturn(Collections.singletonList(assetInfo));

        mockMvc.perform(get("/api/portfolio"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].ticker").value("AAPL"))
                .andExpect(jsonPath("$[0].unrealizedPL").value(5000));
    }
}
