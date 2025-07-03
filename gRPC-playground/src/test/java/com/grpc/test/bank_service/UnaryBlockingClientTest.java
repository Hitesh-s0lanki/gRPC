package com.grpc.test.bank_service;

import com.google.protobuf.Empty;
import com.grpc.bank_service.BankService;
import com.grpc.models.bank_service.BalanceCheckRequest;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class UnaryBlockingClientTest extends  AbstractTest{

    private static final Logger log = LogManager.getLogger(UnaryBlockingClientTest.class);

    @Test
    public void getBalanceTest(){
        var request = BalanceCheckRequest.newBuilder()
                .setAccountNumber(1)
                .build();

        var balance = this.bankBlockingStub.getAccountBalance(request);
        log.info("Unary balance received: {}", balance);

        Assertions.assertEquals(100, balance.getBalance());
    }


    @Test
    public void allAccountsTest(){
        var allAccounts = this.bankBlockingStub.getAllAccounts(Empty.getDefaultInstance());
        log.info("All Accounts size: {}", allAccounts.getAccountsCount());

        Assertions.assertEquals(10, allAccounts.getAccountsCount());
    }

}
