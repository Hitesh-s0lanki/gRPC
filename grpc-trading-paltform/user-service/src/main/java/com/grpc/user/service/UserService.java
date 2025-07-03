package com.grpc.user.service;

import com.grpc.user.service.handler.StockTradeRequestHandler;
import com.grpc.user.service.handler.UserInformationRequestHandler;
import com.proto.models.user.StockTradeRequest;
import com.proto.models.user.StockTradeResponse;
import com.proto.models.user.TradeAction;
import com.proto.models.user.UserInformation;
import com.proto.models.user.UserInformationRequest;
import com.proto.models.user.UserServiceGrpc;

import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService
public class UserService extends UserServiceGrpc.UserServiceImplBase {

    private final UserInformationRequestHandler userRequestHandler;
    private final StockTradeRequestHandler tradeRequestHandler;

    public UserService(UserInformationRequestHandler userRequestHandler, StockTradeRequestHandler tradeRequestHandler) {
        this.userRequestHandler = userRequestHandler;
        this.tradeRequestHandler = tradeRequestHandler;
    }

    @Override
    public void getUserInformation(UserInformationRequest request, StreamObserver<UserInformation> responseObserver) {
        var userInformation = this.userRequestHandler.getUserInformation(request);
        responseObserver.onNext(userInformation);
        responseObserver.onCompleted();
    }

    @Override
    public void tradeStock(StockTradeRequest request, StreamObserver<StockTradeResponse> responseObserver) {
        // log.info("{}", request);
        var response = TradeAction.SELL.equals(request.getAction()) ? this.tradeRequestHandler.sellStock(request)
                : this.tradeRequestHandler.buyStock(request);
        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

}
