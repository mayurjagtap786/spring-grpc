package com.techexample.service;

import com.techexample.entity.Stock;
import com.techexample.grpc.StockReqeust;
import com.techexample.grpc.StockResponse;
import com.techexample.grpc.StockTradingServiceGrpc;
import com.techexample.repository.StockRepository;
import io.grpc.stub.StreamObserver;
import org.springframework.grpc.server.service.GrpcService;

@GrpcService
public class StockTradingServiceImpl extends StockTradingServiceGrpc.StockTradingServiceImplBase {

    private final StockRepository stockRepository;
    public StockTradingServiceImpl(StockRepository stockRepository) {
        this.stockRepository = stockRepository;
    }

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
}
