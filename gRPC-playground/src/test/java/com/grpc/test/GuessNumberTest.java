package com.grpc.test;

import com.grpc.GuessNumberService;
import com.grpc.common.GrpcServer;
import com.grpc.test.common.AbstractChannelTest;
import com.proto.models.guess_game.GuessNumberGrpc;
import com.proto.models.guess_game.GuessRequest;
import com.proto.models.guess_game.GuessResponse;
import io.grpc.stub.StreamObserver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.TestInstance;

import java.util.concurrent.CountDownLatch;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class GuessNumberTest extends AbstractChannelTest {

    private static final Logger log = LogManager.getLogger(GuessNumberTest.class);

    private final GrpcServer server = GrpcServer.create(new GuessNumberService());
    private GuessNumberGrpc.GuessNumberStub stub;

    @BeforeAll
    public void setup(){
        this.server.start();
        this.stub = GuessNumberGrpc.newStub(channel);
    }

    @RepeatedTest(5)
    public void guessANumberGame(){
        var responseObserver = new GuessResponseHandler();
        var requestObserver = this.stub.makeGuess(responseObserver);
        responseObserver.setRequestObserver(requestObserver);
        responseObserver.start();
        responseObserver.await();
        log.info("--------------");
    }

    private static class GuessResponseHandler implements StreamObserver<GuessResponse> {

        private final CountDownLatch latch = new CountDownLatch(1);
        private StreamObserver<GuessRequest> requestObserver;
        private int lower;
        private int upper;
        private int middle;

        @Override
        public void onNext(GuessResponse guessResponse) {
            log.info("attempt: {}, result: {}", guessResponse.getAttempt(), guessResponse.getResult());
            switch (guessResponse.getResult()){
                case TOO_LOW -> this.send(this.middle, this.upper);
                case TOO_HIGH -> this.send(this.lower, this.middle);
                // we can ignore correct. as the game is over.
            }
        }

        @Override
        public void onError(Throwable throwable) {
            latch.countDown();
        }

        @Override
        public void onCompleted() {
            requestObserver.onCompleted();
            latch.countDown();
        }

        private void send(int low, int high){
            this.lower = low;
            this.upper = high;
            this.middle = low + (high - low) / 2;
            log.info("client guessed {}", this.middle);
            this.requestObserver.onNext(GuessRequest.newBuilder().setGuess(this.middle).build());
        }

        public void start(){
            this.send(0, 100);
        }

        public void await(){
            try {
                latch.await();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }

        public void setRequestObserver(StreamObserver<GuessRequest> requestObserver) {
            this.requestObserver = requestObserver;
        }
    }

    @AfterAll
    public void stop(){
        this.server.stop();
    }

}
