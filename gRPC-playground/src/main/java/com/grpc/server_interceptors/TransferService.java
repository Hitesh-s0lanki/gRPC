package com.grpc.server_interceptors;

import com.grpc.server_interceptors.requesthandlers.TransferRequestHandler;
import com.grpc.models.bank_service.TransferRequest;
import com.grpc.models.bank_service.TransferResponse;
import com.grpc.models.bank_service.TransferServiceGrpc;
import io.grpc.stub.StreamObserver;

public class TransferService extends TransferServiceGrpc.TransferServiceImplBase {

    @Override
    public StreamObserver<TransferRequest> transfer(StreamObserver<TransferResponse> responseObserver) {
        return new TransferRequestHandler(responseObserver);
    }

}
