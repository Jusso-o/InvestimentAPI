package investimentoAPI.InvestimentAp.repository;

import investimentoAPI.InvestimentAp.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByTickerAndDeletedFalseOrderByTimestampAsc(String ticker);

    @Query("SELECT SUM(CASE WHEN t.type = 'BUY' THEN t.quantity ELSE -t.quantity END) FROM Transaction t WHERE t.ticker = :ticker AND t.deleted = false")
    BigDecimal getTotalQuantityByTicker(@Param("ticker") String ticker);

    @Query("SELECT t FROM Transaction t WHERE t.ticker = :ticker AND t.deleted = false ORDER BY t.timestamp ASC")
    List<Transaction> findAllByTickerForAveragePrice(@Param("ticker") String ticker);

    @Query("SELECT DISTINCT t.ticker FROM Transaction t WHERE t.deleted = false")
    List<String> findAllTickers();
}
