
package com.crio.warmup.stock.quotes;

import com.crio.warmup.stock.dto.Candle;
import com.crio.warmup.stock.dto.TiingoCandle;
import com.crio.warmup.stock.exception.StockQuoteServiceException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import org.springframework.web.client.RestTemplate;

public class TiingoService implements StockQuotesService {

  private final RestTemplate restTemplate;
  private static final String TOKEN = "b1ff8ba84db70b244717d94937196baa66ba8d58";

  public TiingoService(RestTemplate restTemplate) {
    this.restTemplate = restTemplate;
  }

  @Override
  public List<Candle> getStockQuote(String symbol, LocalDate from, LocalDate to)
      throws StockQuoteServiceException {

    try {
      String url = buildUri(symbol, from, to);
      String response = restTemplate.getForObject(url, String.class);

      if (response == null || response.isEmpty()) {
        throw new StockQuoteServiceException("Empty response from Tiingo API");
      }

      ObjectMapper mapper = new ObjectMapper();
      mapper.registerModule(new JavaTimeModule());

      TiingoCandle[] candles = mapper.readValue(response, TiingoCandle[].class);

      if (candles == null || candles.length == 0) {
        throw new StockQuoteServiceException("No candles returned by Tiingo for symbol: " + symbol);
      }

      return Arrays.asList(candles);

    } catch (JsonProcessingException e) {
      throw new StockQuoteServiceException("Error parsing Tiingo JSON response", e);

    } catch (RuntimeException e) {
      throw new StockQuoteServiceException("Runtime error while calling Tiingo", e);
    }
  }

  private String buildUri(String symbol, LocalDate from, LocalDate to) {
    return String.format(
        "https://api.tiingo.com/tiingo/daily/%s/prices?startDate=%s&endDate=%s&token=%s",
        symbol, from, to, TOKEN
    );
  }
}



