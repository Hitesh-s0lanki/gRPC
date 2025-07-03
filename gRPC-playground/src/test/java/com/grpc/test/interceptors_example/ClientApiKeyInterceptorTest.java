package com.grpc.test.interceptors_example;

import com.grpc.bank_service.BankService;
import com.grpc.common.GrpcServer;
import com.grpc.models.bank_service.BalanceCheckRequest;
import com.grpc.server_interceptors.Constants;
import com.grpc.server_interceptors.interceptors.ApiKeyValidationInterceptor;
import io.grpc.ClientInterceptor;
import io.grpc.Metadata;
import io.grpc.stub.MetadataUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.Test;

import java.util.List;

public class ClientApiKeyInterceptorTest  extends AbstractInterceptorTest {

    private static final Logger log = LogManager.getLogger(ClientApiKeyInterceptorTest.class);

    @Override
    protected List<ClientInterceptor> getClientInterceptors() {
        return List.of(
                MetadataUtils.newAttachHeadersInterceptor(getApiKey())
        );
    }

    @Override
    protected GrpcServer createServer() {
        return GrpcServer.create(6565,builder -> {
            builder.addService(new BankService())
                    .intercept(new ApiKeyValidationInterceptor());
        } );
    }

    @Test
    public void clientApiKeyDemo(){
        var request = BalanceCheckRequest.newBuilder()
                .setAccountNumber(1)
                .build();

        var response = this.bankBlockingStub.getAccountBalance(request);
        log.info("{}", response);
    }

    private Metadata getApiKey(){
        var metadata = new Metadata();
        metadata.put(Constants.API_KEY, "bank-client-secret");
        return metadata;
    }
}
