package investimentoAPI.InvestimentAp.controller;

import investimentoAPI.InvestimentAp.dto.AssetInfoDTO;
import investimentoAPI.InvestimentAp.dto.TransactionRequestDTO;
import investimentoAPI.InvestimentAp.dto.TransactionResponseDTO;
import investimentoAPI.InvestimentAp.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * REST Controller para gerenciar transações de investimento.
 * Expõe endpoints para execução de transações e consulta de informações.
 */
@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@Tag(name = "Transaction API", description = "API for managing investment transactions")
public class TransactionController {

    private final TransactionService transactionService;

    /**
     * Executa uma nova transação (compra ou venda).
     * 
     * @param request DTO com dados da transação
     * @return Transação criada
     */
    @PostMapping
    @Operation(summary = "Execute a transaction")
    public ResponseEntity<TransactionResponseDTO> executeTransaction(@Valid @RequestBody TransactionRequestDTO request) {
        TransactionResponseDTO transaction = transactionService.executeTransaction(request);
        return ResponseEntity.ok(transaction);
    }

    /**
     * Obtém informações agregadas de um ativo.
     * 
     * @param ticker Ticker do ativo
     * @return Informações do ativo (preço médio, saldo, total investido, preço atual, P/L)
     */
    @GetMapping("/{ticker}/info")
    @Operation(summary = "Get comprehensive asset information")
    public ResponseEntity<AssetInfoDTO> getAssetInfo(@PathVariable String ticker) {
        AssetInfoDTO assetInfo = transactionService.getAssetInfo(ticker);
        return ResponseEntity.ok(assetInfo);
    }

    /**
     * Obtém o preço médio para um ticker.
     * 
     * @param ticker Ticker do ativo
     * @return Preço médio com base em compras
     */
    @GetMapping("/{ticker}/average-price")
    @Operation(summary = "Get average price for a ticker")
    public ResponseEntity<BigDecimal> getAveragePrice(@PathVariable String ticker) {
        AssetInfoDTO assetInfo = transactionService.getAssetInfo(ticker);
        return ResponseEntity.ok(assetInfo.getAveragePrice());
    }

    /**
     * Obtém o saldo total de um ativo.
     * 
     * @param ticker Ticker do ativo
     * @return Saldo total
     */
    @GetMapping("/{ticker}/balance")
    @Operation(summary = "Get total quantity balance for a ticker")
    public ResponseEntity<BigDecimal> getBalance(@PathVariable String ticker) {
        BigDecimal balance = transactionService.getBalance(ticker);
        return ResponseEntity.ok(balance);
    }

    /**
     * Obtém o histórico de transações para um ticker.
     * 
     * @param ticker Ticker do ativo
     * @return Lista de transações
     */
    @GetMapping("/{ticker}/history")
    @Operation(summary = "Get transaction history for a ticker")
    public ResponseEntity<List<TransactionResponseDTO>> getTransactionHistory(@PathVariable String ticker) {
        List<TransactionResponseDTO> history = transactionService.getTransactionHistory(ticker);
        return ResponseEntity.ok(history);
    }

    /**
     * Deleta uma transação (soft delete).
     * 
     * @param id ID da transação
     * @return Resposta vazia
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a transaction (soft delete)")
    public ResponseEntity<Void> deleteTransaction(@PathVariable Long id) {
        transactionService.deleteTransaction(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * Obtém o lucro/prejuízo não realizado para um ticker.
     * 
     * @param ticker Ticker do ativo
     * @return Lucro/prejuízo não realizado
     */
    @GetMapping("/{ticker}/profit-loss")
    @Operation(summary = "Get unrealized profit/loss for a ticker")
    public ResponseEntity<BigDecimal> getProfitLoss(@PathVariable String ticker) {
        AssetInfoDTO assetInfo = transactionService.getAssetInfo(ticker);
        return ResponseEntity.ok(assetInfo.getUnrealizedPL());
    }
}
