package com.techexample.service;


import com.techexample.grpc.*;
import io.grpc.stub.StreamObserver;
import org.springframework.stereotype.Service;

@Service
public class StockClientService   {


    //private final StockTradingServiceGrpc.StockTradingServiceBlockingStub stockTradingServiceBlockingStub;

    private final StockTradingServiceGrpc.StockTradingServiceStub stockTradingServiceStub;

     public StockClientService(StockTradingServiceGrpc.StockTradingServiceStub stockTradingServiceStub) {

        this.stockTradingServiceStub = stockTradingServiceStub;

    }

//    public StockResponse getStockPrice(StockReqeust stockReqeust) {
//        return stockTradingServiceBlockingStub.getStockPrice(stockReqeust);
//    }
//    public StockResponse getStockPrice(String stockSymbol) {
//        StockReqeust stockReqeust = StockReqeust.newBuilder().setStockSymbol(stockSymbol).build();
//        return stockTradingServiceBlockingStub.getStockPrice(stockReqeust);
//    }

    public void subScribeStockPrice(String stockSymbol){
        StockReqeust stockReqeust = StockReqeust.newBuilder().setStockSymbol(stockSymbol).build();
         stockTradingServiceStub.subscribeStockPrice(stockReqeust,new StreamObserver<StockResponse>(){
            @Override
            public void onNext(StockResponse stockResponse) {
                System.out.println("Stock Price Update :"+stockResponse);
            }


            @Override
            public void onError(Throwable t) {
                System.out.println("Error :"+ t.getMessage());
            }

            @Override
            public void onCompleted() {
                System.out.println("Stock price update completed");
            }
        });
    }

    public void placeBulkOrder(){
         StreamObserver<OrderSummary> responseObserver = new StreamObserver<OrderSummary>() {
             @Override
             public void onNext(OrderSummary orderSummary) {
                 System.out.println("Order summary received from server:");
                 System.out.println("Total Order"+ orderSummary.getTotalOrder());
                 System.out.println("Successful Order"+ orderSummary.getSuccessCount());
                 System.out.println("Total Amount:"+orderSummary.getTotalAmount());
             }

             @Override
             public void onError(Throwable t) {
                 System.out.println("Exception occured :"+t.getMessage());
             }

             @Override
             public void onCompleted() {
                 System.out.println("Streming completed, Server is done sending summary!");
             }
         };
        StreamObserver<StockOrder> requestStockOrderObserver = stockTradingServiceStub.bulkStockOrder(responseObserver);

        //send multiple stream of stock order

        try{
            requestStockOrderObserver.onNext(StockOrder.newBuilder()
                            .setOrderId("1")
                            .setPrice(200)
                            .setStockSymbol("AMZN")
                            .setOrderType("BUY")
                            .setQuantity(2)
                    .build());
            requestStockOrderObserver.onNext(StockOrder.newBuilder()
                    .setOrderId("2")
                    .setPrice(250)
                    .setStockSymbol("GOOGL")
                    .setOrderType("BUY")
                    .setQuantity(5)
                    .build());
            requestStockOrderObserver.onNext(StockOrder.newBuilder()
                    .setOrderId("3")
                    .setPrice(1000)
                    .setStockSymbol("TSLA")
                    .setOrderType("SELL")
                    .setQuantity(5)
                    .build());

            // done sending orders
            requestStockOrderObserver.onCompleted();
        }catch (Exception e){
            requestStockOrderObserver.onError(e);
        }

    }
}
