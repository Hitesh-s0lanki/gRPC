package com.grpc.test;

import com.google.common.util.concurrent.Uninterruptibles;
import com.grpc.FlowControlService;
import com.grpc.common.GrpcServer;
import com.grpc.test.common.AbstractChannelTest;
import com.proto.models.flow_control.FlowControlServiceGrpc;
import com.proto.models.flow_control.Output;
import com.proto.models.flow_control.RequestSize;
import io.grpc.stub.StreamObserver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class FlowControlTest extends AbstractChannelTest {

    private final GrpcServer server = GrpcServer.create(new FlowControlService());
    private FlowControlServiceGrpc.FlowControlServiceStub stub;

    @BeforeAll
    public void setup(){
        this.server.start();
        this.stub = FlowControlServiceGrpc.newStub(channel);
    }

    @Test
    public void flowControlDemo(){
        var responseObserver = new ResponseHandler();
        var requestObserver = this.stub.getMessages(responseObserver);
        responseObserver.setRequestObserver(requestObserver);
        responseObserver.start();
        responseObserver.await();
    }

    @AfterAll
    public void stop(){
        this.server.stop();
    }

    private static class ResponseHandler implements StreamObserver<Output> {

        private static final Logger log = LogManager.getLogger(ResponseHandler.class);

        private final CountDownLatch latch = new CountDownLatch(1);
        private StreamObserver<RequestSize> requestObserver;
        private int size;

        @Override
        public void onNext(Output output) {
            this.size--;
            this.process(output);
            if(this.size == 0){
                log.info("---------------");
                this.request(ThreadLocalRandom.current().nextInt(1, 6));
            }
        }

        @Override
        public void onError(Throwable throwable) {
            latch.countDown();
        }

        @Override
        public void onCompleted() {
            this.requestObserver.onCompleted();
            log.info("completed");
            latch.countDown();
        }

        public void setRequestObserver(StreamObserver<RequestSize> requestObserver) {
            this.requestObserver = requestObserver;
        }

        private void request(int size){
            log.info("requesting size {}", size);
            this.size = size;
            this.requestObserver.onNext(RequestSize.newBuilder().setSize(size).build());
        }

        private void process(Output output){
            log.info("received {}", output);
            Uninterruptibles.sleepUninterruptibly(
                    ThreadLocalRandom.current().nextInt(50, 200),
                    TimeUnit.MILLISECONDS
            );
        }

        public void await(){
            try {
                this.latch.await();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

        public void start(){
            this.request(3);
        }

    }

}
