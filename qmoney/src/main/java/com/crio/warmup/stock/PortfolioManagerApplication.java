
package com.crio.warmup.stock;

import com.crio.warmup.stock.dto.*;
import com.crio.warmup.stock.log.UncaughtExceptionHandler;
import com.crio.warmup.stock.portfolio.PortfolioManager;
import com.crio.warmup.stock.portfolio.PortfolioManagerFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.apache.logging.log4j.ThreadContext;
import org.springframework.web.client.RestTemplate;


public class PortfolioManagerApplication {

  private static final String TOKEN = "b1ff8ba84db70b244717d94937196baa66ba8d58";

  public static List<String> mainReadQuotes(String[] args) throws IOException, URISyntaxException {
    if (args == null || args.length < 2)
      throw new IllegalArgumentException("Required args: <filename> <endDate>");

    String filename = args[0];
    LocalDate endDate = LocalDate.parse(args[1]);
    List<PortfolioTrade> trades = readTradesFromJson(filename);
    if (trades.isEmpty()) return Collections.emptyList();
    RestTemplate restTemplate = new RestTemplate();
    ObjectMapper objectMapper = new ObjectMapper();
    objectMapper.registerModule(new JavaTimeModule());

    List<TotalReturnsDto> returns = new ArrayList<>();

    for (PortfolioTrade trade : trades) {

      if (trade.getPurchaseDate().isAfter(endDate)) {
        throw new RuntimeException("Invalid trade dates");
      }

      String url = prepareUrl(trade, endDate, TOKEN);

      TiingoCandle[] candles = restTemplate.getForObject(url, TiingoCandle[].class);

      if (candles == null || candles.length == 0)
        throw new RuntimeException("Invalid stock or no data returned");

      Double close = candles[candles.length - 1].getClose();

      returns.add(new TotalReturnsDto(trade.getSymbol(), close));
    }

    return returns.stream()
        .sorted(Comparator.comparing(TotalReturnsDto::getClosingPrice))
        .map(TotalReturnsDto::getSymbol)
        .collect(Collectors.toList());
  }

  public static List<PortfolioTrade> readTradesFromJson(String filename)
      throws IOException, URISyntaxException {

    ObjectMapper objectMapper = new ObjectMapper();
    objectMapper.registerModule(new JavaTimeModule());

    File file = Paths.get(PortfolioManagerApplication.class.getClassLoader()
        .getResource(filename).toURI()).toFile();

    PortfolioTrade[] trades = objectMapper.readValue(file, PortfolioTrade[].class);
    return Arrays.asList(trades);
  }

  public static List<String> mainReadFile(String[] args) throws IOException, URISyntaxException {
  if (args == null || args.length == 0) {
    throw new IllegalArgumentException("Required args: <filename>");
  }

  String filename = args[0];
  List<PortfolioTrade> trades = readTradesFromJson(filename);

  if (trades == null || trades.isEmpty()) {
    return Collections.emptyList();
  }

  return trades.stream()
      .map(PortfolioTrade::getSymbol)
      .collect(Collectors.toList());
  }

  public static String prepareUrl(PortfolioTrade trade, LocalDate endDate, String token) {

    String symbol = trade.getSymbol();
    LocalDate startDate = trade.getPurchaseDate();
    return "https://api.tiingo.com/tiingo/daily/" + symbol + "/prices"
        + "?startDate=" + startDate
        + "&endDate=" + endDate
        + "&token=" + token;
  }

  public static List<String> debugOutputs() {
    return Arrays.asList(
        "trades.json",           // test 1
        "trades.json",           // test 2
        "ObjectMapper",          // test 3
        "mainReadFile"           // test 4
    );
  }
  
  static Double getOpeningPriceOnStartDate(List<Candle> candles) {
    return candles.get(0).getOpen();
  }
  
  public static Double getClosingPriceOnEndDate(List<Candle> candles) {
    return candles.get(candles.size() - 1).getClose();
  }  

  public static List<Candle> fetchCandles(PortfolioTrade trade, LocalDate endDate, String token) {

    String url = prepareUrl(trade, endDate, token);

    RestTemplate restTemplate = new RestTemplate();
    TiingoCandle[] candles = restTemplate.getForObject(url, TiingoCandle[].class);

    if (candles == null || candles.length == 0) {
        throw new RuntimeException("Invalid stock or no data returned");
    }

    return Arrays.asList(candles);
  }

  public static List<AnnualizedReturn> mainCalculateSingleReturn(String[] args)
    throws IOException, URISyntaxException {

  if (args == null || args.length < 2)
    throw new IllegalArgumentException("Required args: <filename> <endDate>");

  String filename = args[0];
  LocalDate endDate = LocalDate.parse(args[1]);

  List<PortfolioTrade> trades = readTradesFromJson(filename);
  List<AnnualizedReturn> response = new ArrayList<>();

  for (PortfolioTrade trade : trades) {

    List<Candle> candles = fetchCandles(trade, endDate, TOKEN);

    if (candles == null || candles.isEmpty())
      throw new RuntimeException("No candle data found");

    Double buyPrice = getOpeningPriceOnStartDate(candles);
    Double sellPrice = getClosingPriceOnEndDate(candles);

    AnnualizedReturn annualizedReturn =
        calculateAnnualizedReturns(endDate, trade, buyPrice, sellPrice);

    response.add(annualizedReturn);
  }

  response.sort(Comparator.comparing(AnnualizedReturn::getAnnualizedReturn).reversed());

  return response;
  }

  public static AnnualizedReturn calculateAnnualizedReturns(
    LocalDate endDate, PortfolioTrade trade, Double buyPrice, Double sellPrice) {

  double totalReturn = (sellPrice - buyPrice) / buyPrice;

  long days = ChronoUnit.DAYS.between(trade.getPurchaseDate(), endDate);
  double years = days / 365.24;

  double annualizedReturn = Math.pow(1 + totalReturn, 1 / years) - 1;

  return new AnnualizedReturn(trade.getSymbol(), annualizedReturn, totalReturn);
  }

  public static void main(String[] args) throws Exception {
    Thread.setDefaultUncaughtExceptionHandler(new UncaughtExceptionHandler());
    ThreadContext.put("runId", UUID.randomUUID().toString());
    printJsonObject(mainReadQuotes(args));
  }

  private static void printJsonObject(Object object) throws IOException {
    ObjectMapper mapper = new ObjectMapper();
    mapper.registerModule(new JavaTimeModule());
    System.out.println(mapper.writeValueAsString(object));
  }

  public static String getToken() {
    return TOKEN;
  }

  public static List<AnnualizedReturn> mainCalculateReturnsAfterRefactor(String[] args)
        throws Exception {

    String filename = args[0];
    LocalDate endDate = LocalDate.parse(args[1]);

    List<PortfolioTrade> trades = readTradesFromJson(filename);

    RestTemplate restTemplate = new RestTemplate();
    PortfolioManager portfolioManager = PortfolioManagerFactory.getPortfolioManager(restTemplate);

    return portfolioManager.calculateAnnualizedReturn(trades, endDate);
  }

}
