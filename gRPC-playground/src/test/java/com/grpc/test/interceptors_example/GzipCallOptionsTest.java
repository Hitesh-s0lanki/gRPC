package com.grpc.test.interceptors_example;

import com.grpc.models.bank_service.BalanceCheckRequest;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.Test;

public class GzipCallOptionsTest extends AbstractTest{
    private static final Logger log = LogManager.getLogger(GzipCallOptionsTest.class);

    @Test
    public void gzipDemo() {
        var request = BalanceCheckRequest.newBuilder()
                .setAccountNumber(1)
                .build();
        var response = this.bankBlockingStub.withCompression("gzip")
                .getAccountBalance(request);
        log.info("{}", response);
    }
}
