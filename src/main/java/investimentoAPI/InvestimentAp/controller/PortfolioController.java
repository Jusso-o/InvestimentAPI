package investimentoAPI.InvestimentAp.controller;

import investimentoAPI.InvestimentAp.dto.AssetInfoDTO;
import investimentoAPI.InvestimentAp.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST Controller para gerenciar o portfólio de investimentos.
 */
@RestController
@RequestMapping("/api/portfolio")
@RequiredArgsConstructor
@Tag(name = "Portfolio API", description = "API for portfolio management")
public class PortfolioController {

    private final TransactionService transactionService;

    /**
     * Obtém o portfólio completo com informações de todos os ativos.
     * 
     * @return Lista de informações de ativos
     */
    @GetMapping
    @Operation(summary = "Get complete portfolio information")
    public ResponseEntity<List<AssetInfoDTO>> getPortfolio() {
        List<AssetInfoDTO> portfolio = transactionService.getPortfolio();
        return ResponseEntity.ok(portfolio);
    }
}
