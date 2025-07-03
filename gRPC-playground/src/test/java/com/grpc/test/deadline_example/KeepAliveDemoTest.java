package com.grpc.test.deadline_example;

import com.google.common.util.concurrent.Uninterruptibles;
import com.grpc.common.GrpcServer;
import com.grpc.deadline_example.DeadlineBankService;
import com.grpc.test.common.AbstractChannelTest;
import com.proto.models.deadline_example.BalanceCheckRequest;
import com.proto.models.deadline_example.DeadlineBankServiceGrpc;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;

import java.util.concurrent.TimeUnit;

public class KeepAliveDemoTest extends AbstractChannelTest {

    private static final Logger log = LogManager.getLogger(KeepAliveDemoTest.class);
    private final GrpcServer grpcServer = GrpcServer.create(new DeadlineBankService());
    private DeadlineBankServiceGrpc.DeadlineBankServiceBlockingStub bankBlockingStub;

    @BeforeAll
    public void setup() {
        this.grpcServer.start();
        this.bankBlockingStub = DeadlineBankServiceGrpc.newBlockingStub(channel);
    }

    /*
        Configure the server with keep alive
     */
    // @Test
    public void keepAliveDemo() {
        var request = BalanceCheckRequest.newBuilder()
                .setAccountNumber(1)
                .build();
        var response = this.bankBlockingStub.getAccountBalance(request);
        log.info("{}", response);

        // just blocking the thread for 30 seconds
        Uninterruptibles.sleepUninterruptibly(30, TimeUnit.SECONDS);
    }

    @AfterAll
    public void stop() {
        this.grpcServer.stop();
    }
}
