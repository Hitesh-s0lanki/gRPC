package com.grpc.test.interceptors_example;

import com.grpc.models.bank_service.Money;
import com.grpc.models.bank_service.WithdrawRequest;
import com.grpc.test.common.ResponseObserver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.Test;

import java.util.concurrent.Executors;

public class ExecutorCallOptionsTest extends AbstractTest {

    private static final Logger log = LogManager.getLogger(ExecutorCallOptionsTest.class);

    @Test
    public void executorDemo() {
        var observer = ResponseObserver.<Money>create();
        var request = WithdrawRequest.newBuilder()
                .setAccountNumber(1)
                .setAmount(30)
                .build();
        this.bankStub
                .withExecutor(Executors.newVirtualThreadPerTaskExecutor())
                .withdraw(request, observer);
        observer.await();
    }
}
