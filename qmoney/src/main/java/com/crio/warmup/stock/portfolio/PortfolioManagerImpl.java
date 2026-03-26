
package com.crio.warmup.stock.portfolio;

import com.crio.warmup.stock.dto.*;
import com.crio.warmup.stock.exception.StockQuoteServiceException;
import com.crio.warmup.stock.quotes.StockQuotesService;
import com.crio.warmup.stock.quotes.TiingoService;
import com.fasterxml.jackson.core.JsonProcessingException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.web.client.RestTemplate;

public class PortfolioManagerImpl implements PortfolioManager {
  
  public final StockQuotesService stockQuotesService;

  @Deprecated
  protected PortfolioManagerImpl(RestTemplate restTemplate) {
    this.stockQuotesService = new TiingoService(restTemplate);
  }

  public PortfolioManagerImpl(StockQuotesService stockQuotesService) {
    this.stockQuotesService = stockQuotesService;
  }

  private Comparator<AnnualizedReturn> getComparator() {
    return Comparator.comparing(AnnualizedReturn::getAnnualizedReturn).reversed();
  }

  public List<Candle> getStockQuote(String symbol, LocalDate from, LocalDate to)
    throws JsonProcessingException, StockQuoteServiceException {
      return stockQuotesService.getStockQuote(symbol, from, to);
  }

  @Override
  public List<AnnualizedReturn> calculateAnnualizedReturn(
      List<PortfolioTrade> portfolioTrades, LocalDate endDate) {

    List<AnnualizedReturn> results = new ArrayList<>();

    for (PortfolioTrade trade : portfolioTrades) {

      try {
        List<Candle> candles =
            getStockQuote(trade.getSymbol(), trade.getPurchaseDate(), endDate);

        if (candles == null || candles.isEmpty()) {
          continue;
        }

        double buyPrice = candles.get(0).getOpen();
        double sellPrice = candles.get(candles.size() - 1).getClose();

        double totalReturn = (sellPrice - buyPrice) / buyPrice;
        long days = ChronoUnit.DAYS.between(trade.getPurchaseDate(), endDate);
        double years = days / 365.24;

        double annualizedReturn = Math.pow(1 + totalReturn, 1 / years) - 1;

        results.add(
            new AnnualizedReturn(trade.getSymbol(), annualizedReturn, totalReturn));

      } catch (Exception e) {
        e.printStackTrace();
      }
    }

    return results.stream()
        .sorted(getComparator())
        .collect(Collectors.toList());
  }
}
