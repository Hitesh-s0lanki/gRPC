package com.grpc.test.deadline_example;

import com.grpc.common.GrpcServer;
import com.grpc.deadline_example.DeadlineBankService;
import com.grpc.test.common.AbstractChannelTest;

import com.proto.models.deadline_example.DeadlineBankServiceGrpc;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;

public class AbstractTest extends AbstractChannelTest {

    private final GrpcServer grpcServer = GrpcServer.create(new DeadlineBankService());
    protected DeadlineBankServiceGrpc.DeadlineBankServiceStub bankStub;
    protected DeadlineBankServiceGrpc.DeadlineBankServiceBlockingStub bankBlockingStub;

    @BeforeAll
    public void setup(){
        this.grpcServer.start();
        this.bankStub = DeadlineBankServiceGrpc.newStub(channel);
        this.bankBlockingStub = DeadlineBankServiceGrpc.newBlockingStub(channel);
    }

    @AfterAll
    public void stop(){
        this.grpcServer.stop();
    }

}
