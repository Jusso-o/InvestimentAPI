package investimentoAPI.InvestimentAp.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AssetInfoDTO {

    private String ticker;
    private BigDecimal averagePrice;
    private BigDecimal totalQuantity;
    private BigDecimal totalInvested;
    private BigDecimal currentPrice;
    private BigDecimal unrealizedPL;
}
