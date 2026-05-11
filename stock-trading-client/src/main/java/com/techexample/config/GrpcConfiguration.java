package com.techexample.config;

import com.techexample.grpc.StockTradingServiceGrpc;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.grpc.client.GrpcChannelFactory;

@Configuration
public class GrpcConfiguration {

    @Bean
    public StockTradingServiceGrpc.StockTradingServiceStub stockTradingServiceStub(GrpcChannelFactory channels){
        return StockTradingServiceGrpc.newStub(channels.createChannel("stock-service"));
    }
}
