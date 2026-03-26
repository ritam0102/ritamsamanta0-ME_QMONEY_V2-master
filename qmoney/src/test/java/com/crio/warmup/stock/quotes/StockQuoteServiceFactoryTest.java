
package com.crio.warmup.stock.quotes;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestTemplate;

class StockQuoteServiceFactoryTest {

  @Test
  void getServiceTiingo() {
    assertTrue(StockQuoteServiceFactory.getService("tiingo", new RestTemplate())
        instanceof TiingoService);
  }

  @Test
  void getServiceTiingoUpperCase() {
    assertTrue(StockQuoteServiceFactory.getService("Tiingo", new RestTemplate())
        instanceof TiingoService);
  }

  @Test
  void getServiceAlphavantage() {
    assertTrue(StockQuoteServiceFactory.getService("alphavantage", new RestTemplate())
        instanceof AlphavantageService);
  }

  @Test
  void getServiceDefault() {
    assertTrue(StockQuoteServiceFactory.getService("", new RestTemplate())
        instanceof AlphavantageService);
  }
}
