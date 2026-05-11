package com.techexample.service;

import com.techexample.entity.Stock;
import com.techexample.grpc.*;
import com.techexample.repository.StockRepository;
import io.grpc.stub.StreamObserver;
import org.springframework.grpc.server.service.GrpcService;

import java.time.Instant;
import java.util.Random;
import java.util.concurrent.TimeUnit;

@GrpcService
public class StockTradingServiceImpl extends StockTradingServiceGrpc.StockTradingServiceImplBase {

    private final StockRepository stockRepository;
    public StockTradingServiceImpl(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

    // UNARY Request Response where client will ask for the stock price and server will respond to it.
    @Override
    public void getStockPrice(StockReqeust request, StreamObserver<StockResponse> responseObserver) {

        Stock stockEntity = stockRepository.findByStockSymbol(request.getStockSymbol());
        StockResponse stockResponse = StockResponse.newBuilder()
                .setStockSymbol(stockEntity.getStockSymbol())
                .setPrice(stockEntity.getPrice())
                .setTimestamp(stockEntity.getLastUpdated().toString()).build();
        responseObserver.onNext(stockResponse);
        responseObserver.onCompleted();
    }

    // Server Streaming Example
    // where client send the one request to check the stock price & server will send the multiple response for it
    @Override
    public void subscribeStockPrice(StockReqeust request, StreamObserver<StockResponse> responseObserver) {
            Stock stockEntity= stockRepository.findByStockSymbol(request.getStockSymbol());

            try{
                for (int i =0; i<=10; i++) {
                    responseObserver.onNext(StockResponse.newBuilder()
                            .setStockSymbol(stockEntity.getStockSymbol())
                            .setPrice(new Random().nextDouble(200))
                            .setTimestamp(Instant.now().toString())
                            .build());

                    TimeUnit.SECONDS.sleep(1);
                }
                responseObserver.onCompleted();
            }catch (Exception e){
                responseObserver.onError(e);
            }
    }

    // Client Streaming Example
    // where client will send the multiple request and server will send with the summary response
    @Override
    public StreamObserver<StockOrder> bulkStockOrder(StreamObserver<OrderSummary> responseObserver) {
        return new StreamObserver<StockOrder>() {
            private int totalOrder;
            private double totalAmount;
            private int successCount;
            @Override
            public void onNext(StockOrder stockOrder) {
                totalOrder++;
                totalAmount+=stockOrder.getPrice() * stockOrder.getQuantity();
                successCount++;
                System.out.println("Received this order" + stockOrder);
            }

            @Override
            public void onError(Throwable t) {
                System.out.println("Server unable to process the request" + t.getMessage());
            }
            @Override
            public void onCompleted() {
                OrderSummary orderSummary = OrderSummary.newBuilder()
                        .setTotalOrder(totalOrder)
                        .setTotalAmount(totalAmount)
                        .setSuccessCount(successCount).build();
                responseObserver.onNext(orderSummary);
                responseObserver.onCompleted();
            }
        };
    }
}

