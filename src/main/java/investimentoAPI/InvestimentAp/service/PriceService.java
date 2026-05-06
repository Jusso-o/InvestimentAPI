package investimentoAPI.InvestimentAp.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Service para obter preços atuais de ativos.
 * Por enquanto, usa preços mockados. Em produção, integraria com API externa.
 */
@Service
public class PriceService {

    // Mapa de preços mockados para demonstração
    private static final Map<String, BigDecimal> MOCK_PRICES = Map.of(
        "PETR4", new BigDecimal("25.50"),
        "VALE3", new BigDecimal("60.00"),
        "ITUB4", new BigDecimal("30.00"),
        "BBDC4", new BigDecimal("15.00"),
        "WEGE3", new BigDecimal("35.00"),
        "BTC", new BigDecimal("45000.00"),
        "ETH", new BigDecimal("2500.00"),
        "AAPL", new BigDecimal("180.00"),
        "TSLA", new BigDecimal("220.00"),
        "GOOGL", new BigDecimal("140.00")
    );

    /**
     * Obtém o preço atual de um ticker.
     * Se não encontrado, retorna um preço padrão de 100.00
     *
     * @param ticker Ticker do ativo
     * @return Preço atual
     */
    public BigDecimal getCurrentPrice(String ticker) {
        return MOCK_PRICES.getOrDefault(ticker.toUpperCase(), new BigDecimal("100.00"));
    }
}
