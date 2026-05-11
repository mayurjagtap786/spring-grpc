package com.techexample;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.grpc.client.ImportGrpcClients;

@SpringBootApplication

public class StockTradingServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(StockTradingServerApplication.class, args);
	}

}
