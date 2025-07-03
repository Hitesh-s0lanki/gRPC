package com.grpc.common;

import com.grpc.models.bank_service.AccountBalance;
import com.grpc.models.bank_service.BalanceCheckRequest;
import com.grpc.models.bank_service.BankServiceGrpc;
import io.grpc.ManagedChannelBuilder;
import io.grpc.stub.StreamObserver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.Duration;

public class GrpcClient {

    private static final Logger log = LogManager.getLogger(GrpcClient.class);

    public static void main(String[] args) throws InterruptedException {

        var channel = ManagedChannelBuilder.forAddress("localhost", 6565)
                .usePlaintext()
                .build();

        // Sync blocking stub
//        var stub = BankServiceGrpc.newBlockingStub(channel);
//        var balance = stub.getAccountBalance(BalanceCheckRequest.newBuilder().setAccountNumber(5).build());
//        log.info("{}", balance);

        // Async
        var stub = BankServiceGrpc.newStub(channel);

        stub.getAccountBalance(BalanceCheckRequest.newBuilder().setAccountNumber(6).build(), new StreamObserver<AccountBalance>() {
            @Override
            public void onNext(AccountBalance accountBalance) {
                log.info("{}", accountBalance.getBalance());
            }

            @Override
            public void onError(Throwable throwable) {
                log.error("Something went wrong!");
            }

            @Override
            public void onCompleted() {
                log.info("completed");
            }
        });

        log.info("Function call Done");
        Thread.sleep(Duration.ofSeconds(1));
    }

}
