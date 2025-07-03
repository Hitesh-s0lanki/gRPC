package com.grpc.test.bank_service;

import com.grpc.models.bank_service.Money;
import com.grpc.models.bank_service.WithdrawRequest;
import com.grpc.test.common.ResponseObserver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class ServerStreamingClientTest extends AbstractTest{
    private static final Logger log = LogManager.getLogger(ServerStreamingClientTest.class);

    @Test
    public void blockingClientWithdrawTest(){
        var request = WithdrawRequest.newBuilder()
                .setAccountNumber(2)
                .setAmount(20)
                .build();

        var iterator = this.bankBlockingStub.withdraw(request);
        int count = 0;

        while(iterator.hasNext()){
            log.info("received money: {}", iterator.next());
            count++;
        }

        Assertions.assertEquals(2, count);
    }

    @Test
    public void asyncClientWithdrawTest(){
        var request = WithdrawRequest.newBuilder()
                .setAccountNumber(2)
                .setAmount(20)
                .build();

        var observer = ResponseObserver.<Money>create();
        this.bankStub.withdraw(request, observer);
        observer.await();

        Assertions.assertEquals(2, observer.getItems().size());
        Assertions.assertEquals(10, observer.getItems().getFirst().getAmount());
        Assertions.assertNull(observer.getThrowable());
    }

}
