package com.grpc.aggregator.service;

import com.proto.models.stock.StockPriceRequest;
import com.proto.models.stock.StockServiceGrpc;
import com.proto.models.user.StockTradeRequest;
import com.proto.models.user.StockTradeResponse;
import com.proto.models.user.UserServiceGrpc;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;

@Service
public class TradeService {

    @GrpcClient("user-service")
    private UserServiceGrpc.UserServiceBlockingStub userClient;

    @GrpcClient("stock-service")
    private StockServiceGrpc.StockServiceBlockingStub stockClient;

    public StockTradeResponse trade(StockTradeRequest request){
        // Create price request for the Stock
        var priceRequest = StockPriceRequest.newBuilder().setTicker(request.getTicker()).build();

        // get the actual price of the stock using the stock-service
        var priceResponse = this.stockClient.getStockPrice(priceRequest);

        // build the proto for trading
        var tradeRequest = request.toBuilder().setPrice(priceResponse.getPrice()).build();

        return this.userClient.tradeStock(tradeRequest);
    }

}
