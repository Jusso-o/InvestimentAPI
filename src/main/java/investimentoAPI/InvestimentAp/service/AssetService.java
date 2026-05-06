package investimentoAPI.InvestimentAp.service;

import investimentoAPI.InvestimentAp.dto.AssetInfoDTO;
import investimentoAPI.InvestimentAp.entity.Transaction;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Service puro para cálculos de ativos. Sem dependências de banco de dados.
 * Responsável apenas por lógica de negócio de cálculos financeiros.
 */
@Service
@RequiredArgsConstructor
public class AssetService {

    private final PriceService priceService;

    /**
     * Calcula o preço médio baseado em transações de compra.
     * 
     * @param transactions Lista de transações
     * @return Preço médio com 2 casas decimais
     */
    public BigDecimal calculateAveragePrice(List<Transaction> transactions) {
        BigDecimal totalCost = BigDecimal.ZERO;
        BigDecimal totalQuantity = BigDecimal.ZERO;

        for (Transaction t : transactions) {
            if (t.getType() == Transaction.TransactionType.BUY) {
                totalCost = totalCost.add(t.getPrice().multiply(t.getQuantity()));
                totalQuantity = totalQuantity.add(t.getQuantity());
            }
        }

        if (totalQuantity.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }

        return totalCost.divide(totalQuantity, 2, RoundingMode.HALF_UP);
    }

    /**
     * Calcula o total investido em um ativo (apenas compras).
     * 
     * @param transactions Lista de transações
     * @return Total investido
     */
    public BigDecimal calculateTotalInvested(List<Transaction> transactions) {
        return transactions.stream()
                .filter(t -> t.getType() == Transaction.TransactionType.BUY)
                .map(t -> t.getPrice().multiply(t.getQuantity()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Calcula o saldo total (quantidade de ativos após todas as transações).
     * 
     * @param transactions Lista de transações
     * @return Saldo total
     */
    public BigDecimal calculateTotalBalance(List<Transaction> transactions) {
        BigDecimal balance = BigDecimal.ZERO;

        for (Transaction t : transactions) {
            if (t.getType() == Transaction.TransactionType.BUY) {
                balance = balance.add(t.getQuantity());
            } else if (t.getType() == Transaction.TransactionType.SELL) {
                balance = balance.subtract(t.getQuantity());
            }
        }

        return balance;
    }

    /**
     * Calcula o lucro/prejuízo não realizado.
     * 
     * @param averagePrice Preço médio
     * @param currentPrice Preço atual
     * @param totalQuantity Quantidade total
     * @return Lucro/prejuízo não realizado
     */
    public BigDecimal calculateUnrealizedPL(BigDecimal averagePrice, BigDecimal currentPrice, BigDecimal totalQuantity) {
        if (totalQuantity.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal priceDifference = currentPrice.subtract(averagePrice);
        return priceDifference.multiply(totalQuantity).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Agrega informações sobre um ativo.
     * 
     * @param ticker Ticker do ativo
     * @param transactions Lista de transações
     * @return AssetInfoDTO contendo informações agregadas
     */
    public AssetInfoDTO getAssetInfo(String ticker, List<Transaction> transactions) {
        BigDecimal averagePrice = calculateAveragePrice(transactions);
        BigDecimal totalQuantity = calculateTotalBalance(transactions);
        BigDecimal totalInvested = calculateTotalInvested(transactions);
        BigDecimal currentPrice = priceService.getCurrentPrice(ticker);
        BigDecimal unrealizedPL = calculateUnrealizedPL(averagePrice, currentPrice, totalQuantity);

        return AssetInfoDTO.builder()
                .ticker(ticker)
                .averagePrice(averagePrice)
                .totalQuantity(totalQuantity)
                .totalInvested(totalInvested)
                .currentPrice(currentPrice)
                .unrealizedPL(unrealizedPL)
                .build();
    }
}
