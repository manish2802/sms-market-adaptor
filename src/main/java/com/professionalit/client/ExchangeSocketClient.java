package com.professionalit.client;


import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.professionalit.dto.StockQuote;
import com.professionalit.producer.StockQuoteProducer;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

@Component
public class ExchangeSocketClient {

    private final StockQuoteProducer producer;
    private final ObjectMapper objectMapper;

    private final String host;
    private final int port;
    private final long reconnectDelay;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    private volatile boolean running = true;

    public ExchangeSocketClient(
            StockQuoteProducer producer,
            ObjectMapper objectMapper,
            @Value("${adapter.exchange.host}") String host,
            @Value("${adapter.exchange.port}") int port,
            @Value("${adapter.exchange.reconnect-delay-ms}") long reconnectDelay) {

        this.producer = producer;
        this.objectMapper = objectMapper;
        this.host = host;
        this.port = port;
        this.reconnectDelay = reconnectDelay;
    }

    @PostConstruct
    public void start() {
        executor.submit(this::connectAndRead);
    }

    private void connectAndRead() {

        while (running) {

            try (Socket socket = new Socket(host, port);
                 BufferedReader reader = new BufferedReader(
                         new InputStreamReader(
                                 socket.getInputStream(),
                                 StandardCharsets.UTF_8))) {

                System.out.println(
                        "Connected to Dummy Exchange: "
                        + host + ":" + port);

                String line;

                while (running && (line = reader.readLine()) != null) {

                    if (line.isBlank()) {
                        continue;
                    }

                    try {
                        StockQuote quote = objectMapper.readValue(
                                line, StockQuote.class);

                        producer.publish(quote);

                    } catch (Exception e) {

                        System.err.println(
                                "Invalid quote message: " + line);

                        e.printStackTrace();
                    }
                }

                System.out.println("Exchange connection closed.");

            } catch (Exception e) {

                if (running) {
                    System.err.println(
                            "Exchange connection failed: "
                            + e.getMessage());
                }
            }

            if (running) {
                try {
                    Thread.sleep(reconnectDelay);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    @PreDestroy
    public void stop() {
        running = false;
        executor.shutdownNow();
    }
}