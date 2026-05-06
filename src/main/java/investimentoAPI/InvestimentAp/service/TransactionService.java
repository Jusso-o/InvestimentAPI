package investimentoAPI.InvestimentAp.service;

import investimentoAPI.InvestimentAp.dto.AssetInfoDTO;
import investimentoAPI.InvestimentAp.dto.TransactionResponseDTO;
import investimentoAPI.InvestimentAp.dto.TransactionRequestDTO;
import investimentoAPI.InvestimentAp.entity.Transaction;
import investimentoAPI.InvestimentAp.exception.InsufficientBalanceException;
import investimentoAPI.InvestimentAp.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service de transações. Orquestra operações entre Repository e AssetService.
 * Responsável por validação de negócio e coordenação de transações.
 */
@Service
@RequiredArgsConstructor
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final AssetService assetService;

    /**
     * Executa uma transação (compra ou venda).
     * Para SELL, valida se há saldo suficiente.
     * 
     * @param request DTO com dados da transação
     * @return TransactionResponseDTO
     * @throws InsufficientBalanceException se tentar vender mais do que possui
     */
    @Transactional
    public TransactionResponseDTO executeTransaction(TransactionRequestDTO request) {
        // Validate balance for SELL
        if (request.getType() == Transaction.TransactionType.SELL) {
            List<Transaction> allTransactions = transactionRepository.findAllByTickerForAveragePrice(request.getTicker());
            BigDecimal balance = assetService.calculateTotalBalance(allTransactions);
            
            if (balance.compareTo(request.getQuantity()) < 0) {
                throw new InsufficientBalanceException(
                    String.format("Insufficient balance for ticker: %s. Available: %s, Requested: %s", 
                        request.getTicker(), balance, request.getQuantity())
                );
            }
        }

        // Create and save transaction
        Transaction transaction = new Transaction();
        transaction.setTicker(request.getTicker());
        transaction.setQuantity(request.getQuantity());
        transaction.setPrice(request.getPrice());
        transaction.setType(request.getType());
        transaction.setTimestamp(LocalDateTime.now());
        transaction.setDeleted(false);

        Transaction saved = transactionRepository.save(transaction);
        return TransactionResponseDTO.fromEntity(saved);
    }

    /**
     * Obtém histórico de transações para um ticker.
     * 
     * @param ticker Ticker do ativo
     * @return Lista de transações
     */
    public List<Transaction> getTransactionsByTicker(String ticker) {
        return transactionRepository.findAllByTickerForAveragePrice(ticker);
    }

    /**
     * Obtém o saldo atual de um ativo.
     * 
     * @param ticker Ticker do ativo
     * @return Saldo total
     */
    public BigDecimal getBalance(String ticker) {
        List<Transaction> transactions = getTransactionsByTicker(ticker);
        return assetService.calculateTotalBalance(transactions);
    }

    /**
     * Obtém informações agregadas de um ativo.
     * 
     * @param ticker Ticker do ativo
     * @return AssetInfoDTO com informações completas
     */
    public AssetInfoDTO getAssetInfo(String ticker) {
        List<Transaction> transactions = getTransactionsByTicker(ticker);
        return assetService.getAssetInfo(ticker, transactions);
    }

    /**
     * Deleta uma transação (soft delete).
     * 
     * @param id ID da transação
     */
    @Transactional
    public void deleteTransaction(Long id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));
        transaction.setDeleted(true);
        transactionRepository.save(transaction);
    }

    /**
     * Obtém todos os tickers únicos com transações.
     * 
     * @return Lista de tickers
     */
    public List<String> getAllTickers() {
        return transactionRepository.findAllTickers();
    }

    /**
     * Obtém o portfólio completo (todos os ativos com informações).
     * 
     * @return Lista de AssetInfoDTO
     */
    public List<AssetInfoDTO> getPortfolio() {
        List<String> tickers = getAllTickers();
        return tickers.stream()
                .map(this::getAssetInfo)
                .collect(Collectors.toList());
    }

    /**
     * Obtém histórico de transações para um ticker em formato DTO.
     * 
     * @param ticker Ticker do ativo
     * @return Lista de TransactionResponseDTO
     */
    public List<TransactionResponseDTO> getTransactionHistory(String ticker) {
        List<Transaction> transactions = getTransactionsByTicker(ticker);
        return transactions.stream()
                .map(TransactionResponseDTO::fromEntity)
                .collect(Collectors.toList());
    }
}
