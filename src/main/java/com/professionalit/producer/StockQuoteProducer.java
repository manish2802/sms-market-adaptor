package com.professionalit.producer;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.professionalit.dto.StockQuote;

@Service
public class StockQuoteProducer {

	private final KafkaTemplate<String, StockQuote> kafkaTemplate;

	public StockQuoteProducer(KafkaTemplate<String, StockQuote> kafkaTemplate) {
		this.kafkaTemplate = kafkaTemplate;

	}

	public void publish(StockQuote quote) {

//    	kafkaTemplate.send(
//    		    "stock-topic",
//    		    quote.symbol().toUpperCase(),
//    		    quote
//    		);

		kafkaTemplate.send("stock-topic", quote.symbol().toUpperCase(), quote).whenComplete((result, exception) -> {

			if (exception != null) {
				System.err.println("Kafka publish failed: " + exception.getMessage());
			} else {
				System.out.println("Published: " + quote.symbol() + " | " + quote.exchange() + " | " + quote.price()
						+ " | Partition: " + result.getRecordMetadata().partition());
			}
		});
	}
}