package com.grpc.bank_service.requesthandlers;

import com.grpc.bank_service.BankService;
import com.grpc.bank_service.repository.AccountRepository;
import com.grpc.models.bank_service.AccountBalance;
import com.grpc.models.bank_service.DepositRequest;
import io.grpc.stub.StreamObserver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DepositRequestHandler implements StreamObserver<DepositRequest> {

    private static final Logger log = LogManager.getLogger(DepositRequestHandler.class);

    private final StreamObserver<AccountBalance> responseObserver;
    private int accountNumber;

    public DepositRequestHandler(StreamObserver<AccountBalance> responseObserver) {
        this.responseObserver = responseObserver;
    }

    @Override
    public void onNext(DepositRequest depositRequest) {
        switch (depositRequest.getRequestCase()){
            case ACCOUNT_NUMBER -> this.accountNumber = depositRequest.getAccountNumber();
            case MONEY -> AccountRepository.addAmount(this.accountNumber, depositRequest.getMoney().getAmount());
        }
    }

    @Override
    public void onError(Throwable throwable) {
        // Cancel the request or Something went wrong!
        log.error("client error {}", throwable.getMessage());
    }

    @Override
    public void onCompleted() {

        var accountBalance = AccountBalance.newBuilder()
                .setAccountNumber(this.accountNumber)
                .setBalance(AccountRepository.getBalance(this.accountNumber))
                .build();

        this.responseObserver.onNext(accountBalance);
        this.responseObserver.onCompleted();
    }
}
