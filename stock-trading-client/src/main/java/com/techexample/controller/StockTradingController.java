package com.techexample.controller;


import com.google.protobuf.DescriptorProtos;
import com.google.protobuf.InvalidProtocolBufferException;
import com.google.protobuf.util.JsonFormat;
import com.techexample.grpc.StockReqeust;
import com.techexample.grpc.StockResponse;
import com.techexample.grpc.StockTradingServiceGrpc;
import io.grpc.stub.StreamObserver;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@RestController
public class StockTradingController {

        private final StockTradingServiceGrpc.StockTradingServiceStub stockTradingServiceStub;
        ExecutorService executorService = Executors.newCachedThreadPool();

    StockTradingController(StockTradingServiceGrpc.StockTradingServiceStub stockTradingServiceStub){
        this.stockTradingServiceStub = stockTradingServiceStub;
    }


    @GetMapping(value = "/stockprice/{symbol}", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter subscribeStockPrice(@PathVariable String symbol){

        SseEmitter emitter = new SseEmitter();

        executorService.execute(() -> {
            StockReqeust stockRequest = StockReqeust.newBuilder().setStockSymbol(symbol).build();
                stockTradingServiceStub.subscribeStockPrice(stockRequest, new StreamObserver<StockResponse>() {
                    @Override
                    public void onNext(StockResponse value) {
                        try {
                            String response = JsonFormat.printer().print(value);
                            emitter.send(response);
                        } catch (IOException e) {
                            emitter.completeWithError(e);
                        }
                    }
                    @Override
                    public void onError(Throwable t) {
                        emitter.completeWithError(t);
                    }

                    @Override
                    public void onCompleted() {
                        emitter.complete();
                    }
                });
        });
        return emitter;
    }
}