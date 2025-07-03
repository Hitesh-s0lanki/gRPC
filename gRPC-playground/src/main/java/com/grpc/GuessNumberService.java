package com.grpc;

import com.proto.models.guess_game.GuessNumberGrpc;
import com.proto.models.guess_game.GuessRequest;
import com.proto.models.guess_game.GuessResponse;
import com.proto.models.guess_game.Result;
import io.grpc.stub.StreamObserver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.ThreadLocalRandom;

public class GuessNumberService extends GuessNumberGrpc.GuessNumberImplBase {

    private static final Logger log = LogManager.getLogger(GuessNumberService.class);

    @Override
    public StreamObserver<GuessRequest> makeGuess(StreamObserver<GuessResponse> responseObserver) {
        return super.makeGuess(responseObserver);
    }

    private static class GuessRequestHandler implements  StreamObserver<GuessRequest> {

        private final StreamObserver<GuessResponse> responseObserver;
        private final int secret;
        private int attempt;

        private GuessRequestHandler(StreamObserver<GuessResponse> responseObserver) {
            this.responseObserver = responseObserver;
            this.attempt = 0;
            this.secret = ThreadLocalRandom.current().nextInt(1, 101);
        }

        @Override
        public void onNext(GuessRequest guessRequest) {
            if(guessRequest.getGuess() > secret){
                this.send(Result.TOO_HIGH);
            }else if (guessRequest.getGuess() < secret){
                this.send(Result.TOO_LOW);
            } else {
                log.info("client guess {} is correct", guessRequest.getGuess());
                this.send(Result.CORRECT);
                this.responseObserver.onCompleted();
            }
        }

        @Override
        public void onError(Throwable throwable) {

        }

        @Override
        public void onCompleted() {
            this.responseObserver.onCompleted();
        }

        private void send(Result result){
            attempt++;
            var response = GuessResponse.newBuilder()
                    .setAttempt(attempt)
                    .setResult(result)
                    .build();
            this.responseObserver.onNext(response);
        }
    }
}
