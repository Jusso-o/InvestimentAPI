package investimentoAPI.InvestimentAp.dto;

import investimentoAPI.InvestimentAp.entity.Transaction;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TransactionResponseDTO {

    private Long id;
    private String ticker;
    private BigDecimal quantity;
    private BigDecimal price;
    private Transaction.TransactionType type;
    private LocalDateTime timestamp;
    private LocalDateTime createdDate;
    private LocalDateTime lastModifiedDate;

    public static TransactionResponseDTO fromEntity(Transaction transaction) {
        return TransactionResponseDTO.builder()
                .id(transaction.getId())
                .ticker(transaction.getTicker())
                .quantity(transaction.getQuantity())
                .price(transaction.getPrice())
                .type(transaction.getType())
                .timestamp(transaction.getTimestamp())
                .createdDate(transaction.getCreatedDate())
                .lastModifiedDate(transaction.getLastModifiedDate())
                .build();
    }
}
