package com.grpc.bank_service.requesthandlers;

import com.grpc.bank_service.BankService;
import com.grpc.bank_service.repository.AccountRepository;
import com.grpc.models.bank_service.AccountBalance;
import com.grpc.models.bank_service.TransferRequest;
import com.grpc.models.bank_service.TransferResponse;
import com.grpc.models.bank_service.TransferStatus;
import io.grpc.stub.StreamObserver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class TransferRequestHandler implements StreamObserver<TransferRequest> {

    private static final Logger log = LogManager.getLogger(TransferRequestHandler.class);

    private final StreamObserver<TransferResponse> responseObserver;

    public TransferRequestHandler(StreamObserver<TransferResponse> responseObserver) {
        this.responseObserver = responseObserver;
    }

    @Override
    public void onNext(TransferRequest transferRequest) {
        var status = this.transfer(transferRequest);

//        if (TransferStatus.COMPLETED.equals(status)){
            var response = TransferResponse.newBuilder()
                    .setFromAccount(this.toAccountBalance(transferRequest.getFromAccount()))
                    .setToAccount(this.toAccountBalance(transferRequest.getToAccount()))
                    .setStatus(status)
                    .build();

            this.responseObserver.onNext(response);
//        }
    }

    @Override
    public void onError(Throwable throwable) {
        log.error("Something went wrong! -> {}", throwable.getMessage());
    }

    @Override
    public void onCompleted() {
        log.info("transfer request stream completed");
        this.responseObserver.onCompleted();
    }

    private TransferStatus transfer(TransferRequest request){
        var amount = request.getAmount();
        var fromAccount = request.getFromAccount();
        var toAccount = request.getToAccount();
        var status = TransferStatus.REJECTED;

        if(AccountRepository.getBalance(fromAccount) >= amount && (fromAccount != toAccount)) {
            AccountRepository.deductAmount(fromAccount, amount);
            AccountRepository.addAmount(toAccount, amount);
            status = TransferStatus.COMPLETED;
        }

        return status;
    }

    private AccountBalance toAccountBalance(int accountNumber){
        return AccountBalance.newBuilder()
                .setAccountNumber(accountNumber)
                .setBalance(AccountRepository.getBalance(accountNumber))
                .build();
    }
}
