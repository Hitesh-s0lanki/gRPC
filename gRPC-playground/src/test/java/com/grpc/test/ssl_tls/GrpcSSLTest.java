package com.grpc.test.ssl_tls;

import com.grpc.models.bank_service.BalanceCheckRequest;
import com.grpc.models.bank_service.BankServiceGrpc;
import com.grpc.models.bank_service.Money;
import com.grpc.models.bank_service.WithdrawRequest;
import com.grpc.test.common.ResponseObserver;
import io.grpc.netty.shaded.io.grpc.netty.NettyChannelBuilder;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.Test;

public class GrpcSSLTest extends AbstractTest {

    private static final Logger log = LogManager.getLogger(GrpcSSLTest.class);

    @Test
    public void clientWithSSLTest() {
        var channel = NettyChannelBuilder.forAddress("localhost", 6565)
                .sslContext(clientSslContext())
                .build();
        var stub = BankServiceGrpc.newBlockingStub(channel);
        var request = BalanceCheckRequest.newBuilder()
                .setAccountNumber(1)
                .build();
        var response = stub.getAccountBalance(request);
        log.info("{}", response);
        channel.shutdownNow();
    }

    @Test
    public void streaming() {
        var channel = NettyChannelBuilder.forAddress("localhost", 6565)
                .sslContext(clientSslContext())
                .build();
        var stub = BankServiceGrpc.newStub(channel);
        var request = WithdrawRequest.newBuilder()
                .setAccountNumber(1)
                .setAmount(30)
                .build();
        var observer = ResponseObserver.<Money>create();
        stub.withdraw(request, observer);
        observer.await();

        channel.shutdownNow();
    }
}
