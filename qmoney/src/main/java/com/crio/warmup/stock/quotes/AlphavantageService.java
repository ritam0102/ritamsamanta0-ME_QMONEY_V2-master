
package com.crio.warmup.stock.quotes;

import com.crio.warmup.stock.dto.AlphavantageCandle;
import com.crio.warmup.stock.dto.AlphavantageDailyResponse;
import com.crio.warmup.stock.dto.Candle;
import com.crio.warmup.stock.exception.StockQuoteServiceException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.web.client.RestTemplate;

public class AlphavantageService implements StockQuotesService {

  private static final String API_KEY = "24ZW8RM3O67VHB8A";
  private final RestTemplate restTemplate;

  public AlphavantageService(RestTemplate restTemplate) {
    this.restTemplate = restTemplate;
  }

  private String buildUrl(String symbol) {
    return String.format(
        "https://www.alphavantage.co/query?function=TIME_SERIES_DAILY_ADJUSTED&symbol=%s&outputsize=full&apikey=%s",
        symbol,
        API_KEY
    );
  }

  @Override
public List<Candle> getStockQuote(String symbol, LocalDate from, LocalDate to)
    throws StockQuoteServiceException {

  try {
    String url = buildUrl(symbol);

    String json = restTemplate.getForObject(url, String.class);

    if (json == null || json.isEmpty()) {
      throw new StockQuoteServiceException("Empty Alphavantage API response");
    }

    ObjectMapper mapper = new ObjectMapper();
    mapper.registerModule(new JavaTimeModule());

    AlphavantageDailyResponse response =
        mapper.readValue(json, AlphavantageDailyResponse.class);

    Map<LocalDate, AlphavantageCandle> dailyData = response.getCandles();

    if (dailyData == null || dailyData.isEmpty()) {
      throw new StockQuoteServiceException("No data returned by Alphavantage for symbol: " + symbol);
    }

    List<Candle> candles = dailyData.entrySet().stream()
        .filter(e -> isWithinRange(e.getKey(), from, to))
        .map(e -> {
          AlphavantageCandle t = e.getValue();
          t.setDate(e.getKey());
          return (Candle) t;
        })
        .sorted(Comparator.comparing(Candle::getDate))
        .collect(Collectors.toList());

    if (candles.isEmpty()) {
      throw new StockQuoteServiceException(
          "No candles found in the given date range for " + symbol);
    }

    return candles;

  } catch (JsonProcessingException e) {
    throw new StockQuoteServiceException("Error parsing Alphavantage JSON", e);

  } catch (RuntimeException e) {
    throw new StockQuoteServiceException("Runtime error while calling Alphavantage", e);
  }
}

private boolean isWithinRange(LocalDate date, LocalDate start, LocalDate end) {
  return (date.isEqual(start) || date.isAfter(start)) &&
         (date.isEqual(end) || date.isBefore(end));
}


}

