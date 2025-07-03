package com.grpc.test.interceptors_example;

import com.grpc.bank_service.BankService;
import com.grpc.common.GrpcServer;
import com.grpc.models.bank_service.BalanceCheckRequest;
import com.grpc.models.bank_service.Money;
import com.grpc.models.bank_service.WithdrawRequest;
import com.grpc.server_interceptors.Constants;
import com.grpc.server_interceptors.interceptors.UserTokenInterceptor;
import com.grpc.test.common.ResponseObserver;
import io.grpc.*;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executor;

public class UserSessionTokenInterceptorTest extends AbstractInterceptorTest {

    private static final Logger log = LogManager.getLogger(UserSessionTokenInterceptorTest.class);

    @Override
    protected List<ClientInterceptor> getClientInterceptors() {
        return Collections.emptyList();
    }

    @Override
    protected GrpcServer createServer() {
        return GrpcServer.create(6565,builder -> {
            builder.addService(new BankService())
                    .intercept(new UserTokenInterceptor());
        } );
    }

    @Test
    public void userCredentialsDemo(){
        for(int i = 1; i <= 5; i++){
            var request = BalanceCheckRequest.newBuilder()
                    .setAccountNumber(1)
                    .build();

            var response = this.bankBlockingStub
                    .withCallCredentials(new UserSessionToken("user-token-" + i))
                    .getAccountBalance(request);
            log.info("{}", response);
        }
    }

    @Test
    public void unaryUserInvalidCredentialsDemo(){
        var ex = Assertions.assertThrows(StatusRuntimeException.class, () -> {
            var request = BalanceCheckRequest.newBuilder()
                    .setAccountNumber(1)
                    .build();
            var response = this.bankBlockingStub
                    .withCallCredentials(new UserSessionToken("user-token-5"))
                    .getAccountBalance(request);
            log.info("{}", response);
        });
        Assertions.assertEquals(Status.Code.UNAUTHENTICATED, ex.getStatus().getCode());
    }


    @Test
    public void streamingUserCredentialsDemo(){
        for (int i = 1; i <= 5 ; i++) {
            var observer = ResponseObserver.<Money>create();
            var request = WithdrawRequest.newBuilder()
                    .setAccountNumber(i)
                    .setAmount(30)
                    .build();
            this.bankStub
                    .withCallCredentials(new UserSessionToken("user-token-" + i))
                    .withdraw(request, observer);
            observer.await();
        }
    }

    private static class UserSessionToken extends CallCredentials {

        private static final String TOKEN_FORMAT = "%s %s";
        private final String jwt;

        private UserSessionToken(String jwt) {
            this.jwt = jwt;
        }

        @Override
        public void applyRequestMetadata(RequestInfo requestInfo, Executor executor, MetadataApplier metadataApplier) {
            executor.execute(() -> {
                var metadata = new Metadata();
                metadata.put(Constants.USER_TOKEN_KEY, TOKEN_FORMAT.formatted(Constants.BEARER, this.jwt));
                metadataApplier.apply(metadata);
            });
        }
    }
}
